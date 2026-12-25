package net.mcreator.modespiritismominecraft.espiritismo.colonia.client;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuBuffer;

import org.joml.Vector4f;
import org.joml.Vector3f;
import org.joml.Matrix4f;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.FogType;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.Commands;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.RegistroColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ConfigCeu;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.OptionalInt;
import java.util.OptionalDouble;

/**
 * O céu de Nosso Lar (só no cliente): a Terra, grande e quadrada, atrás do horizonte ao sul, girando devagar; e, de longe,
 * o feixe de luz da Governadoria. (Terra vista da colônia: filme. Terra em forma de cubo: pedido do usuário, por ser
 * Minecraft. As estrelas vêm do dimension_type.)
 * <p>
 * Custo: três malhas fixas, feitas uma vez, e no máximo 11 chamadas de desenho por quadro, sem luz nem blocos envolvidos.
 * Desliga-se em config/mod_espiritismo_minecraft-client.toml ou com o comando {@code /ceu_nosso_lar terra|feixe}.
 */
@EventBusSubscriber(value = Dist.CLIENT)
public final class CeuNossoLar {
	private CeuNossoLar() {
	}

	private static final Identifier ATLAS = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/environment/terra_quadrada.png");
	// Os mesmos números de arte_fonte/cidade/terra.py, que desenha a prévia.
	private static final float MEIO = 29F, DIST = 100F, ELEVACAO = 15F, INCLINA_X = -42F, INCLINA_Z = 14F;
	private static final float VOLTA = 48_000F; // ticks por volta: 40 minutos
	private static final Vector3f SOL = new Vector3f(-.5F, .62F, -.6F).normalize();
	/** Normal, direção de u e direção de v (para baixo na textura) de cada face; a ordem é a do atlas. */
	private static final int[][] FACES = {{1, 0, 0, 0, 0, -1, 0, -1, 0}, {-1, 0, 0, 0, 0, 1, 0, -1, 0}, {0, 1, 0, 1, 0, 0, 0, 0, 1}, {0, -1, 0, 1, 0, 0, 0, 0, -1}, {0, 0, 1, 1, 0, 0, 0, -1, 0},
			{0, 0, -1, -1, 0, 0, 0, -1, 0}};
	private static final int GOMOS = 32;

	private static GpuBuffer malha;
	private static int quadHalo, quadNevoa, quadFeixe, quads;

	@SubscribeEvent
	public static void depoisDoCeu(RenderLevelStageEvent.AfterSky event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.level.dimension() != Planos.NOSSO_LAR)
			return;
		var camera = event.getLevelRenderState().cameraRenderState;
		if (camera.fogType != FogType.NONE)
			return;
		boolean terra = ConfigCeu.terra(), feixe = ConfigCeu.feixe();
		if (!terra && !feixe)
			return;
		if (malha == null)
			montar();
		var textura = mc.getTextureManager().getTexture(ATLAS);
		Matrix4f vista = new Matrix4f(event.getModelViewMatrix());
		if (terra) {
			float elev = (float) Math.toRadians(ELEVACAO);
			Matrix4f centro = new Matrix4f(vista).translate(0, DIST * (float) Math.sin(elev), DIST * (float) Math.cos(elev));
			desenhar(textura, new Matrix4f(centro).rotateX(-elev), quadHalo, 1, new Vector4f(.62F, .84F, 1F, .45F));
			float giro = (mc.level.getGameTime() % (long) VOLTA + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)) / VOLTA * (float) (Math.PI * 2);
			Matrix4f pose = new Matrix4f().rotateX((float) Math.toRadians(INCLINA_X)).rotateZ((float) Math.toRadians(INCLINA_Z)).rotateY(giro);
			Vector3f olho = new Vector3f(0, -DIST * (float) Math.sin(elev), -DIST * (float) Math.cos(elev)), n = new Vector3f();
			for (int camada = 0; camada < 2; camada++)
				for (int i = 0; i < 6; i++) {
					pose.transformDirection(n.set(FACES[i][0], FACES[i][1], FACES[i][2]));
					if (n.dot(olho) <= MEIO)
						continue; // de costas para quem olha
					float luz = Math.min(1F, .76F + .42F * Math.max(0, n.dot(SOL)));
					desenhar(textura, new Matrix4f(centro).mul(pose), camada * 6 + i, 1, new Vector4f(luz, luz, luz, 1F));
				}
			Vector4f fog = camera.fogData.color;
			desenhar(textura, vista, quadNevoa, quadFeixe - quadNevoa, new Vector4f(fog.x, fog.y, fog.z, 1F));
		}
		BlockPos o = feixe ? mc.level.getData(RegistroColonia.CENTRO) : BlockPos.ZERO;
		if (feixe && o.getY() > 0) {
			Vec3 c = camera.pos;
			double dx = o.getX() + .5 - c.x, dz = o.getZ() + .5 - c.z, d = Math.sqrt(dx * dx + dz * dz);
			// De perto quem aparece é o farol de verdade; o do céu surge aos poucos quando ele sai da distância de visão.
			float perto = Math.max(96, mc.options.getEffectiveRenderDistance() * 16 - 48);
			float a = (float) Math.clamp((d - perto) / 48, 0, 1) * .55F;
			if (a > 0) {
				float base = (float) ((o.getY() + Pecas.Y_FAROL - c.y) / d) * DIST, larg = (float) Math.max(.35, 2.2 / d * DIST);
				Matrix4f m = new Matrix4f(vista).rotateY((float) Math.atan2(dx, dz)).translate(0, base, DIST).scale(larg, DIST * 2.2F, 1);
				desenhar(textura, m, quadFeixe, quads - quadFeixe, new Vector4f(.80F, .95F, 1F, a));
			}
		}
	}

	private static void desenhar(net.minecraft.client.renderer.texture.AbstractTexture textura, Matrix4f m, int primeiro, int quantos, Vector4f cor) {
		GpuBufferSlice t = RenderSystem.getDynamicUniforms().writeTransform(m, cor, new Vector3f(), new Matrix4f());
		var alvo = Minecraft.getInstance().getMainRenderTarget();
		GpuTextureView c = alvo.getColorTextureView(), z = alvo.getDepthTextureView();
		var indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
		GpuBuffer ib = indices.getBuffer(quads * 6);
		try (RenderPass p = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Ceu de Nosso Lar", c, OptionalInt.empty(), z, OptionalDouble.empty())) {
			p.setPipeline(RenderPipelines.END_SKY);
			RenderSystem.bindDefaultUniforms(p);
			p.setUniform("DynamicTransforms", t);
			p.bindTexture("Sampler0", textura.getTextureView(), textura.getSampler());
			p.setVertexBuffer(0, malha);
			p.setIndexBuffer(ib, indices.type());
			p.drawIndexed(0, primeiro * 6, quantos * 6, 1);
		}
	}

	// ================================================================ Malhas (uma vez só)

	private static void montar() {
		try (ByteBufferBuilder bytes = new ByteBufferBuilder(16_384)) {
			BufferBuilder b = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			int n = 0;
			for (int camada = 0; camada < 2; camada++)
				for (int i = 0; i < 6; i++, n++) {
					float r = camada == 0 ? MEIO : MEIO * 1.025F, u0 = i % 4 * .25F, v0 = i / 4 * .25F + camada * .5F;
					int[] f = FACES[i];
					// Sentido anti-horário visto de fora: (u,v) = (0,1) (1,1) (1,0) (0,0).
					for (int[] k : new int[][]{{0, 1}, {1, 1}, {1, 0}, {0, 0}}) {
						int s = k[0] * 2 - 1, t = k[1] * 2 - 1;
						b.addVertex((f[0] + s * f[3] + t * f[6]) * r, (f[1] + s * f[4] + t * f[7]) * r, (f[2] + s * f[5] + t * f[8]) * r).setUv(u0 + k[0] * .25F, v0 + k[1] * .25F).setColor(-1);
					}
				}
			quadHalo = n++;
			float h = MEIO * 2.45F;
			quad(b, new float[][]{{h, -h, 0}, {-h, -h, 0}, {-h, h, 0}, {h, h, 0}}, new float[][]{{.75F, .5F}, {1, .5F}, {1, .25F}, {.75F, .25F}}, new int[]{-1, -1, -1, -1});
			// Névoa do horizonte: esconde a base do cubo, como no filme.
			quadNevoa = n;
			float[] el = {-60, -6, 0, 9};
			int[] al = {255, 255, 191, 0};
			for (int i = 0; i < GOMOS; i++) {
				double a0 = Math.toRadians(-75 + 150.0 * i / GOMOS), a1 = Math.toRadians(-75 + 150.0 * (i + 1) / GOMOS);
				for (int k = 0; k < 3; k++, n++)
					quad(b, new float[][]{esfera(a1, el[k]), esfera(a0, el[k]), esfera(a0, el[k + 1]), esfera(a1, el[k + 1])}, BRANCO,
							new int[]{al[k] << 24 | 0xFFFFFF, al[k] << 24 | 0xFFFFFF, al[k + 1] << 24 | 0xFFFFFF, al[k + 1] << 24 | 0xFFFFFF});
			}
			// Feixe: miolo e véu, sumindo para cima.
			quadFeixe = n;
			for (float l : new float[]{.5F, 1.6F}) {
				int c = (l < 1 ? 0xFF : 0x50) << 24 | 0xFFFFFF;
				quad(b, new float[][]{{l, 0, 0}, {-l, 0, 0}, {-l, 1, 0}, {l, 1, 0}}, BRANCO, new int[]{c, c, 0xFFFFFF, 0xFFFFFF});
				n++;
			}
			quads = n;
			try (MeshData m = b.buildOrThrow()) {
				malha = RenderSystem.getDevice().createBuffer(() -> "Ceu de Nosso Lar", GpuBuffer.USAGE_VERTEX, m.vertexBuffer());
			}
		}
	}

	private static final float[][] BRANCO = {{.6F, .35F}, {.65F, .35F}, {.65F, .4F}, {.6F, .4F}};

	private static float[] esfera(double azimute, double elevacao) {
		double e = Math.toRadians(elevacao);
		return new float[]{(float) (Math.sin(azimute) * Math.cos(e) * 60), (float) (Math.sin(e) * 60), (float) (Math.cos(azimute) * Math.cos(e) * 60)};
	}

	private static void quad(BufferBuilder b, float[][] p, float[][] uv, int[] cor) {
		for (int i = 0; i < 4; i++)
			b.addVertex(p[i][0], p[i][1], p[i][2]).setUv(uv[i][0], uv[i][1]).setColor(cor[i]);
	}

	// ================================================================ Ligar e desligar

	@SubscribeEvent
	public static void comandos(RegisterClientCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("ceu_nosso_lar").then(Commands.literal("terra").executes(c -> alternar(c.getSource(), ConfigCeu.TERRA, "Terra no céu de Nosso Lar")))
				.then(Commands.literal("feixe").executes(c -> alternar(c.getSource(), ConfigCeu.FEIXE, "Feixe de luz da Governadoria visto de longe"))));
	}

	private static int alternar(net.minecraft.commands.CommandSourceStack s, ModConfigSpec.BooleanValue v, String nome) {
		boolean novo = !v.get();
		v.set(novo);
		v.save();
		s.sendSuccess(() -> Component.literal(nome + (novo ? ": ligado." : ": desligado.")), false);
		return 1;
	}
}
