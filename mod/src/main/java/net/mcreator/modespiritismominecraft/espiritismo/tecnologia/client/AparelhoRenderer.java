package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.client.SkinsCompostas;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Agenda;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Aparelho;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Musicas;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Noticias;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.RegistroTecnologia;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Volitacao;

import java.util.List;

import org.jspecify.annotations.Nullable;

/** As partes de luz dos aparelhos: globo, telas, anéis, água e notas. Medidas em blocos, com a frente ao norte (-z). */
public final class AparelhoRenderer implements BlockEntityRenderer<AparelhoEntity, AparelhoRenderer.Estado> {
	static final class Estado extends BlockEntityRenderState {
		Aparelho tipo = Aparelho.GLOBO;
		Direction frente = Direction.NORTH;
		boolean uso, tocando, prece, tanque;
		int faixa, hora;
		float t;
		long paciente;
		@Nullable
		Identifier pessoa;
		List<Vec3> aneis = List.of();
		/** Próximo anel do jogador, ou -1 fora do treino; {@code perto}: mostra o percurso apagado. */
		int proximo;
		boolean perto;
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	public static final class Registro {
		@SubscribeEvent
		public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
			event.registerBlockEntityRenderer(RegistroTecnologia.ENTIDADE.get(), AparelhoRenderer::new);
		}
	}

	private static final int LUZ = 0xF000F0;
	private final HumanoidModel<HumanoidRenderState> corpo;
	private final Font fonte;

	public AparelhoRenderer(BlockEntityRendererProvider.Context c) {
		corpo = new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER));
		fonte = c.font();
	}

	static Identifier tex(String nome) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/lar/" + nome + ".png");
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public int getViewDistance() {
		return 96;
	}

	@Override
	public AABB getRenderBoundingBox(AparelhoEntity e) {
		return e.tipo() == Aparelho.VOLITACAO ? AABB.INFINITE : new AABB(e.getBlockPos()).inflate(e.tipo() == Aparelho.MAGNETIZADOR ? 12 : 4);
	}

	@Override
	public void extractRenderState(AparelhoEntity e, Estado s, float parcial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay quebra) {
		BlockEntityRenderer.super.extractRenderState(e, s, parcial, camera, quebra);
		BlockState b = e.getBlockState();
		s.tipo = e.tipo();
		s.frente = b.hasProperty(HorizontalDirectionalBlock.FACING) ? b.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
		s.uso = e.emUso();
		s.tocando = e.tocando();
		s.faixa = e.faixa;
		var l = e.getLevel();
		if (l == null)
			return;
		BlockPos p = e.getBlockPos();
		s.t = Math.floorMod(l.getGameTime(), 240000L) + parcial;
		long relogio = l.getOverworldClockTime();
		s.hora = Agenda.horaDoDia(relogio);
		Agenda.Evento ev = Agenda.atual(relogio);
		s.prece = ev != null && ev.tipo() == Agenda.Tipo.PRECE;
		s.paciente = s.tipo == Aparelho.LEITO ? Tecnologia.paciente(l, p) : 0;
		s.pessoa = s.tipo == Aparelho.GLOBO ? TelaGlobo.noGlobo(p) : null;
		s.tanque = s.tipo == Aparelho.MAGNETIZADOR && l.getFluidState(p.relative(s.frente.getOpposite(), 6).below()).is(net.minecraft.tags.FluidTags.WATER);
		if (s.tipo == Aparelho.VOLITACAO) {
			s.proximo = VooCliente.proximo(p);
			s.perto = s.proximo >= 0 || camera.distanceToSqr(p.getCenter()) < 32 * 32;
			s.aneis = s.perto ? Volitacao.percurso(p, s.frente).stream().map(v -> v.subtract(p.getX(), p.getY(), p.getZ())).toList() : List.of();
		}
	}

	// ================================================================ Peças de luz

	private static int cor(int rgb, float alfa) {
		return Mth.clamp((int) (alfa * 255), 0, 255) << 24 | rgb & 0xFFFFFF;
	}

	private static void ponto(PoseStack.Pose p, VertexConsumer b, float x, float y, float z, float u, float v, int cor) {
		b.addVertex(p, x, y, z).setColor(cor).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LUZ).setNormal(p, 0, 1, 0);
	}

	/** Retângulo visto dos dois lados; cantos em sentido horário a partir do alto à esquerda. */
	private static void quadro(PoseStack.Pose p, VertexConsumer b, float[][] c, float u0, float v0, float u1, float v1, int cor) {
		float[][] uv = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
		for (int i = 0; i < 4; i++)
			ponto(p, b, c[i][0], c[i][1], c[i][2], uv[i][0], uv[i][1], cor);
		for (int i = 3; i >= 0; i--)
			ponto(p, b, c[i][0], c[i][1], c[i][2], uv[i][0], uv[i][1], cor);
	}

	private static void luz(PoseStack pose, SubmitNodeCollector s, String tex, SubmitNodeCollector.CustomGeometryRenderer f) {
		luz(pose, s, 1, RenderTypes.eyes(tex(tex)), f);
	}

	private static void luz(PoseStack pose, SubmitNodeCollector s, int ordem, RenderType tipo, SubmitNodeCollector.CustomGeometryRenderer f) {
		s.order(ordem).submitCustomGeometry(pose, tipo, f);
	}

	/** Placa de luz em pé, centrada, virada para -z. */
	private static void placa(PoseStack pose, SubmitNodeCollector s, String tex, float w, float h, int cor) {
		float x = w / 2, y = h / 2;
		luz(pose, s, tex, (p, b) -> quadro(p, b, new float[][]{{x, y, 0}, {-x, y, 0}, {-x, -y, 0}, {x, -y, 0}}, 0, 0, 1, 1, cor));
	}

	/** Anel deitado. */
	private static void anel(PoseStack pose, SubmitNodeCollector s, float x, float y, float z, float raio, int cor) {
		float r = raio / .82F;
		luz(pose, s, "anel", (p, b) -> quadro(p, b, new float[][]{{x - r, y, z - r}, {x + r, y, z - r}, {x + r, y, z + r}, {x - r, y, z + r}}, 0, 0, 1, 1, cor));
	}

	/** Halo sempre virado para a câmera. */
	private static void halo(PoseStack pose, SubmitNodeCollector s, CameraRenderState cam, float giro, float x, float y, float z, float raio, int cor) {
		pose.pushPose();
		pose.translate(x, y, z);
		pose.mulPose(Axis.YP.rotationDegrees(-giro));
		pose.mulPose(cam.orientation);
		placa(pose, s, "halo", raio * 2, raio * 2, cor);
		pose.popPose();
	}

	private static void esfera(PoseStack pose, SubmitNodeCollector s, int ordem, String tex, float x, float y, float z, float raio, float giro, float onda, float t, int cor) {
		int n = 18, m = 10;
		float[][][] v = new float[m + 1][n + 1][];
		for (int i = 0; i <= m; i++)
			for (int k = 0; k <= n; k++) {
				double a = Math.PI * i / m, g = Math.PI * 2 * k / n;
				float r = raio * (1 + onda * Mth.sin((float) (g * 3 + a * 4 + t * .12F)));
				v[i][k] = new float[]{x + (float) (Math.sin(a) * Math.cos(g)) * r, y + (float) Math.cos(a) * r, z + (float) (Math.sin(a) * Math.sin(g)) * r};
			}
		luz(pose, s, ordem, RenderTypes.eyes(tex(tex)), (p, b) -> {
			for (int i = 0; i < m; i++)
				for (int k = 0; k < n; k++) {
					// Mais clara em cima, para dar volume.
					float f = .72F + .28F * (1 - (float) i / m);
					int c = cor & 0xFF000000 | (int) ((cor >> 16 & 255) * f) << 16 | (int) ((cor >> 8 & 255) * f) << 8 | (int) ((cor & 255) * f);
					quadro(p, b, new float[][]{v[i][k], v[i][k + 1], v[i + 1][k + 1], v[i + 1][k]}, (float) k / n + giro, (float) i / m, (float) (k + 1) / n + giro, (float) (i + 1) / m, c);
				}
		});
	}

	private void pessoa(PoseStack pose, SubmitNodeCollector s, Identifier skin, float t, int cor) {
		HumanoidRenderState e = new HumanoidRenderState();
		e.ageInTicks = t;
		e.yRot = Mth.sin(t * .021F) * 14F;
		s.submitModel(corpo, e, pose, RenderTypes.entityTranslucent(skin), LUZ, OverlayTexture.NO_OVERLAY, cor, null, 0, null);
	}

	private void texto(PoseStack pose, SubmitNodeCollector s, String texto, float x, float y, float z, float escala, int cor) {
		pose.pushPose();
		pose.translate(x, y, z);
		pose.scale(-escala, -escala, escala);
		s.order(2).submitText(pose, -fonte.width(texto) / 2F, 0, Component.literal(texto).getVisualOrderText(), false, Font.DisplayMode.NORMAL, LUZ, cor, 0, 0);
		pose.popPose();
	}

	// ================================================================ Cada aparelho

	@Override
	public void submit(Estado s, PoseStack pose, SubmitNodeCollector c, CameraRenderState cam) {
		if (s.tipo == Aparelho.VOLITACAO)
			aneis(s, pose, c);
		pose.pushPose();
		pose.translate(.5F, 0, .5F);
		float giro = 180 - s.frente.toYRot(), t = s.t, pulso = .5F + .5F * Mth.sin(t * .07F);
		pose.mulPose(Axis.YP.rotationDegrees(giro));
		switch (s.tipo) {
			case GLOBO -> {
				float y = 1.55F;
				halo(pose, c, cam, giro, 0, y, 0, 1.5F, cor(s.uso ? 0xBFEFFF : 0x86C8F0, (s.uso ? .55F : .3F) + pulso * .1F));
				if (s.pessoa != null) {
					pose.pushPose();
					pose.translate(0, y - .72F, 0);
					pose.scale(-.74F, -.74F, .74F);
					pose.translate(0, -1.501F, 0);
					pessoa(pose, c, s.pessoa, t, cor(0xFFFFFF, .92F));
					pose.popPose();
				} else
					esfera(pose, c, 1, "terra_volta", 0, y, 0, .52F, t * .0012F, 0, t, cor(0xFFFFFF, 1));
				esfera(pose, c, 2, "nevoa", 0, y, 0, .92F, t * .002F, .006F, t, cor(0xFFFFFF, s.uso ? .20F : .15F));
				anel(pose, c, 0, .62F, 0, .55F + pulso * .08F, cor(0x9FE6FF, .8F));
			}
			case RECEPTOR -> {
				Noticias.Canal n = Noticias.canal((int) (t / 160));
				float troca = t % 160, a = Math.min(1, Math.min(troca, 160 - troca) / 14F);
				luz(pose, c, "feixe", (p, b) -> quadro(p, b, new float[][]{{1.9F, 2.35F, .3F}, {-1.9F, 2.35F, .3F}, {-.12F, .78F, .16F}, {.12F, .78F, .16F}}, 0, 0, 1, 1, cor(n.cor(), .16F + pulso * .05F)));
				pose.pushPose();
				pose.translate(0, 3.5F, .3F);
				placa(pose, c, "halo", 6.4F, 4.2F, cor(s.prece ? 0x7FB4FF : n.cor(), .28F));
				pose.translate(0, 0, -.02F);
				if (s.prece) {
					placa(pose, c, "branco", 4, 2.25F, cor(0x0C1A38, .8F));
					pose.translate(0, 0, -.02F);
					float k = 2F + pulso * .16F;
					placa(pose, c, "coracao", k, k, cor(0xFFFFFF, 1));
				} else
					placa(pose, c, "cena_" + n.cena(), 4, 2.25F, cor(0xFFFFFF, .25F + .75F * a));
				for (float[] m : new float[][]{{0, 1.16F, 4.06F, .04F}, {0, -1.16F, 4.06F, .04F}, {2.02F, 0, .04F, 2.32F}, {-2.02F, 0, .04F, 2.32F}}) {
					pose.pushPose();
					pose.translate(m[0], m[1], -.01F);
					placa(pose, c, "branco", m[2], m[3], cor(0xFFE7A8, .85F));
					pose.popPose();
				}
				pose.popPose();
				texto(pose, c, s.prece ? "Prece do crepúsculo" : n.nome(), 0, 2.3F, .22F, .022F, cor(0xFFF3D0, Math.max(.1F, s.prece ? 1 : a)));
			}
			case PAINEL -> {
				pose.pushPose();
				pose.translate(0, 1.2F, -.1F);
				placa(pose, c, "anel", .66F, .66F, cor(0xFFE09A, .95F));
				float h = s.hora / 24000F * 360 + 90;
				for (int k = 0; k < 12; k++) {
					pose.pushPose();
					pose.mulPose(Axis.ZP.rotationDegrees(k * 30));
					pose.translate(0, .215F, -.004F);
					placa(pose, c, "branco", k % 3 == 0 ? .03F : .015F, .035F, cor(0xCFF4FF, .9F));
					pose.popPose();
				}
				// O dia começa às seis: o ponteiro das horas dá duas voltas por dia, como nos relógios da Terra.
				for (float[] m : new float[][]{{h * 2, .13F, .035F}, {s.hora % 1000 * .36F, .2F, .02F}}) {
					pose.pushPose();
					pose.mulPose(Axis.ZP.rotationDegrees(m[0]));
					pose.translate(0, m[1] / 2, -.008F);
					placa(pose, c, "branco", m[2], m[1], cor(0xFFF3D0, 1));
					pose.popPose();
				}
				pose.popPose();
				texto(pose, c, Agenda.hora(s.hora), 0, .84F, -.105F, .0085F, 0xFFBFEFFF);
				halo(pose, c, cam, giro, 0, 1.86F, 0, .5F + pulso * .1F, cor(0xFFE09A, .6F));
				if (s.uso)
					for (int k = 0; k < 5; k++) { // as horas sobem como pequenas luzes
						float f = (t * .012F + k * .2F) % 1;
						halo(pose, c, cam, giro, Mth.sin(k * 2.4F) * .4F, .5F + f * 1.6F, -.25F, .09F, cor(0xFFE9B0, 1 - f));
					}
			}
			case LEITO -> leito(s, pose, c, cam, giro, t, pulso);
			case MAGNETIZADOR -> {
				float y = 1.16F + pulso * .07F;
				halo(pose, c, cam, giro, 0, y, 0, s.uso ? .95F : .7F, cor(0x7FD8FF, s.uso ? .7F : .42F));
				esfera(pose, c, 1, "nevoa", 0, y, 0, .27F, t * .006F, .07F, t, cor(0xBFF0FF, .72F));
				for (int k = 0; k < 3; k++) {
					float f = (t * (s.uso ? .02F : .008F) + k / 3F) % 1;
					anel(pose, c, 0, .62F + f * 1.1F, 0, .3F + f * .3F, cor(0x9FE6FF, (1 - f) * .8F));
				}
				if (s.tanque) { // sobre o reservatório, seis blocos atrás
					int n = s.uso ? 6 : 4;
					for (int k = 0; k < n; k++) {
						float f = (t * (s.uso ? .009F : .004F) + (float) k / n) % 1;
						anel(pose, c, 0, .1F + f * 5.5F, 6, 3.7F * (1 - f * f * .8F), cor(k % 2 == 0 ? 0x8FE0FF : 0xFFE9B0, Mth.sin(f * Mth.PI) * (s.uso ? .8F : .4F)));
					}
					halo(pose, c, cam, giro, 0, 5.6F, 6, 1.6F, cor(0xBFEFFF, .3F + pulso * .15F));
				}
			}
			case MUSICA -> {
				int rgb = s.tocando ? Musicas.TODAS.get(s.faixa).cor() : 0xCFFFE6;
				halo(pose, c, cam, giro, 0, 1.1F, 0, s.tocando ? 1F : .5F, cor(rgb, s.tocando ? .4F + pulso * .12F : .2F));
				if (s.tocando) {
					for (int k = 0; k < 6; k++) { // as cordas vibram
						float x = (3.95F + k * 1.6F) / 16 - .5F + Mth.sin(t * (1.1F + k * .23F)) * .012F;
						pose.pushPose();
						pose.translate(x, 1.12F, 0);
						placa(pose, c, "branco", .03F, .86F, cor(rgb, .8F));
						pose.popPose();
					}
					for (int k = 0; k < 7; k++) {
						float f = (t * .008F + k / 7F) % 1, g = k * 2.4F + t * .02F;
						pose.pushPose();
						pose.translate(Mth.cos(g) * (.5F + f), 1.5F + f * 1.9F, Mth.sin(g) * (.5F + f));
						pose.mulPose(Axis.YP.rotationDegrees(-giro));
						pose.mulPose(cam.orientation);
						placa(pose, c, "nota", -.26F, .26F, cor(rgb, Mth.sin(f * Mth.PI)));
						pose.popPose();
					}
					for (int k = 0; k < 3; k++) {
						float f = (t * .012F + k / 3F) % 1;
						anel(pose, c, 0, .06F, 0, .5F + f * 2.2F, cor(rgb, (1 - f) * .55F));
					}
				}
			}
			case ARQUIVO -> {
				halo(pose, c, cam, giro, 0, 1.4F, 0, 1.1F, cor(0xCDB8FF, .24F + pulso * .06F));
				String[] cenas = {"terra", "bosque", "nosso_lar", "alvorada", "moradia"};
				for (int k = 0; k < 5; k++) { // lembranças que giram devagar
					float g = t * (s.uso ? .02F : .008F) + k * Mth.TWO_PI / 5;
					pose.pushPose();
					pose.translate(Mth.sin(g) * .62F, 1.42F + Mth.sin(t * .05F + k) * .06F, -Mth.cos(g) * .62F);
					pose.mulPose(Axis.YP.rotation(-g));
					placa(pose, c, "cena_" + cenas[k], .56F, .32F, cor(0xFFFFFF, .9F));
					pose.popPose();
				}
				anel(pose, c, 0, 1.15F, 0, .62F, cor(0xD9C8FF, .5F));
			}
			case VOLITACAO -> {
				halo(pose, c, cam, giro, 0, .95F, 0, .8F + pulso * .15F, cor(0xBFF0FF, .6F));
				for (int k = 0; k < 3; k++) {
					float f = (t * .01F + k / 3F) % 1;
					anel(pose, c, 0, .25F + f * 1.8F, 0, .5F - f * .3F, cor(0xCFF6FF, (1 - f) * .7F));
				}
			}
		}
		pose.popPose();
	}

	private void leito(Estado s, PoseStack pose, SubmitNodeCollector c, CameraRenderState cam, float giro, float t, float pulso) {
		if (s.paciente != 0) {
			pose.pushPose();
			// Deitado de costas, com a cabeça na cabeceira (+z).
			pose.translate(0, .66F, -.32F);
			pose.mulPose(Axis.XP.rotationDegrees(90));
			pose.scale(.9F, .9F, .9F);
			pose.mulPose(Axis.YP.rotationDegrees(180));
			pose.scale(-1, -1, 1);
			pose.translate(0, -1.501F, 0);
			boolean mulher = (s.paciente >> 8 & 1) == 0;
			pessoa(pose, c, SkinsCompostas.textura(Aparencia.de(s.paciente, "tunica", mulher, 30 + (int) Math.floorMod(s.paciente >> 12, 40L))), 0, -1);
			pose.popPose();
		}
		// Arco de luz que percorre o leito.
		float f = .5F + .5F * Mth.sin(t * (s.uso ? .045F : .02F)), z = -.35F + f * 1.7F;
		int[] cores = {0x9FE0FF, 0xB9FFD9, 0xFFE9B0, 0xD6C4FF};
		int rgb = cores[(int) (t / 220) % 4];
		float a = s.paciente != 0 || s.uso ? .95F : .45F;
		for (int k = 0; k < 3; k++) {
			pose.pushPose();
			pose.translate(0, .62F, z + (k - 1) * .13F);
			placa(pose, c, "anel", 2F, 2F, cor(rgb, a * (k == 1 ? 1 : .35F)));
			pose.popPose();
		}
		luz(pose, c, "halo", (p, b) -> quadro(p, b, new float[][]{{-.8F, .74F, z - .8F}, {.8F, .74F, z - .8F}, {.8F, .74F, z + .8F}, {-.8F, .74F, z + .8F}}, 0, 0, 1, 1, cor(rgb, a * .55F)));
		halo(pose, c, cam, giro, 0, 1.45F, z, .35F + pulso * .06F, cor(rgb, a * .8F));
	}

	/** O percurso do treino: o próximo anel em ouro, os outros em azul. */
	private static void aneis(Estado s, PoseStack pose, SubmitNodeCollector c) {
		Vec3 antes = new Vec3(.5, .5, .5);
		for (int i = 0; i < s.aneis.size(); i++) {
			Vec3 v = s.aneis.get(i), depois = i + 1 < s.aneis.size() ? s.aneis.get(i + 1) : v.add(v.subtract(antes)), d = depois.subtract(antes);
			boolean este = i == s.proximo;
			if (i >= s.proximo) {
				pose.pushPose();
				pose.translate(v.x, v.y, v.z);
				pose.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z)));
				float r = 5.2F * (este ? 1.04F + .06F * Mth.sin(s.t * .2F) : 1);
				placa(pose, c, "anel", r, r, este ? cor(0xFFE08A, 1) : cor(0x9FE6FF, s.proximo >= 0 ? .5F : .22F));
				if (este)
					placa(pose, c, "halo", r, r, cor(0xFFE9B0, .3F));
				pose.popPose();
			}
			antes = v;
		}
	}
}
