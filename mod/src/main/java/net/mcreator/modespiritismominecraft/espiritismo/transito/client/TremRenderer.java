package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.Estacao;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.RegistroViagem;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.TremEntity;

/** O trem do metrô: dois carros de costas um para o outro, gente nos bancos e, para quem está dentro, as paredes do túnel passando. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class TremRenderer extends EntityRenderer<TremEntity, TremRenderer.Estado> {
	private static final Identifier TUNEL = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/entity/carros/metro_tunel.png");
	private static final int LUZ = LightCoordsUtil.pack(13, 0), PENUMBRA = LightCoordsUtil.pack(6, 0);

	public static final class Estado extends EntityRenderState {
		final CarroRenderer.Estado frente = new CarroRenderer.Estado(), fundo = new CarroRenderer.Estado();
		float yaw, rolagem;
		double aoLongo;
		boolean dentro;
		TremEntity.Fase fase = TremEntity.Fase.PARADO;
		String[] gente = {};
		int ocupados;
	}

	private final CarroRenderer.Partes carro;
	private final Gente gente;

	public TremRenderer(EntityRendererProvider.Context c) {
		super(c);
		carro = CarroRenderer.Partes.de(c, "metro_ponta");
		gente = new Gente(c);
		shadowRadius = 0F;
	}

	@SubscribeEvent
	public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions e) {
		CarroRenderer.camadas(e, "metro_ponta", VeiculosPecas.camadas("metro_ponta"));
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers e) {
		e.registerEntityRenderer(RegistroViagem.TREM.get(), TremRenderer::new);
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(TremEntity t, Estado e, float parcial) {
		super.extractRenderState(t, e, parcial);
		e.yaw = t.rumo().toYRot();
		e.rolagem = t.rolagem(parcial);
		e.fase = t.fase();
		e.aoLongo = t.aoLongo(t.getPosition(parcial));
		e.dentro = Minecraft.getInstance().getCameraEntity() != null && Minecraft.getInstance().getCameraEntity().getVehicle() == t;
		e.gente = t.ocupantes();
		e.ocupados = t.getPassengers().size();
		e.lightCoords = LUZ;
		// A plataforma fica à direita quando a linha corre para o leste e à esquerda quando corre para o sul.
		float porta = t.portas(parcial), direita = t.vertical() ? 0F : porta, esquerda = t.vertical() ? porta : 0F;
		for (CarroRenderer.Estado c : new CarroRenderer.Estado[]{e.frente, e.fundo}) {
			c.lightCoords = LUZ;
			c.outlineColor = e.outlineColor;
			c.ageInTicks = e.ageInTicks;
			c.cor = 0xFF265CA8;
			c.portaDireita = c == e.frente ? direita : esquerda;
			c.portaEsquerda = c == e.frente ? esquerda : direita;
		}
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(180F - e.yaw)); // frente do trem para -z
		if (e.dentro)
			tunel(e, pose, saida);
		for (int i = e.ocupados; i < e.gente.length; i++) {
			if (e.gente[i].isEmpty())
				continue;
			double[] a = TremEntity.assento(i);
			pose.pushPose();
			pose.translate(a[0], 0.26, -a[1]);
			pose.mulPose(Axis.YP.rotationDegrees(a[0] > 0 ? 90F : -90F)); // de costas para a janela
			gente.sentada(e.gente[i], 0, 0, 0, e.ageInTicks + i * 97, false, false, LUZ, pose, saida);
			pose.popPose();
		}
		pose.pushPose();
		pose.translate(0F, 0F, -5F);
		carro.desenhar(e.frente, pose, saida);
		pose.popPose();
		pose.mulPose(Axis.YP.rotationDegrees(180F));
		pose.translate(0F, 0F, -5F);
		carro.desenhar(e.fundo, pose, saida);
		pose.popPose();
	}

	/** Paredes com luminárias do lado de fora das janelas; só a partir da boca do túnel, para não tapar a estação. */
	private static void tunel(Estado e, PoseStack pose, SubmitNodeCollector saida) {
		saida.submitCustomGeometry(pose, RenderTypes.entityCutout(TUNEL), (p, v) -> {
			for (int n = -40; n <= 40; n++) {
				double s; // começo do segmento ao longo da linha, a partir do meio do trem
				if (e.fase == TremEntity.Fase.TUNEL)
					s = n * 4 - e.rolagem % 4;
				else {
					double lugar = n >= 0 ? Estacao.BOCA + n * 4 : -Estacao.BOCA + n * 4;
					s = lugar - e.aoLongo;
				}
				if (s < -44 || s > 40)
					continue;
				segmento(p, v, (float) -s, (float) -(s + 4));
			}
		});
	}

	private static void segmento(PoseStack.Pose p, VertexConsumer v, float z0, float z1) {
		float x = 2.15F, b = -0.7F, t = 3.6F;
		for (int lado = -1; lado <= 1; lado += 2) {
			quad(p, v, PENUMBRA, x * lado, b, z0, 0F, 0.5F, x * lado, b, z1, 1F, 0.5F, x * lado, t, z1, 1F, 0F, x * lado, t, z0, 0F, 0F, -lado, 0);
			float d = (x - 0.04F) * lado, m = (z0 + z1) / 2; // luminária
			quad(p, v, LightCoordsUtil.FULL_BRIGHT, d, 2.3F, m + 0.5F, 0.02F, 0.98F, d, 2.3F, m - 0.5F, 0.23F, 0.98F, d, 2.5F, m - 0.5F, 0.23F, 0.9F, d, 2.5F, m + 0.5F, 0.02F, 0.9F, -lado, 0);
		}
		quad(p, v, PENUMBRA, -x, t, z0, 0F, 0.5F, -x, t, z1, 1F, 0.5F, x, t, z1, 1F, 0.86F, x, t, z0, 0F, 0.86F, 0, -1);
		quad(p, v, PENUMBRA, -x, b, z0, 0F, 0.5F, -x, b, z1, 1F, 0.5F, x, b, z1, 1F, 0.86F, x, b, z0, 0F, 0.86F, 0, 1);
	}

	private static void quad(PoseStack.Pose p, VertexConsumer v, int luz, float x0, float y0, float z0, float u0, float w0, float x1, float y1, float z1, float u1, float w1, float x2, float y2, float z2, float u2, float w2, float x3, float y3,
			float z3, float u3, float w3, float nx, float ny) {
		float[][] c = {{x0, y0, z0, u0, w0}, {x1, y1, z1, u1, w1}, {x2, y2, z2, u2, w2}, {x3, y3, z3, u3, w3}};
		for (float[] q : c)
			v.addVertex(p, q[0], q[1], q[2]).setColor(-1).setUv(q[3], q[4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, nx, ny, 0F);
	}

	@Override
	protected AABB getBoundingBoxForCulling(TremEntity e) {
		return e.getBoundingBox().inflate(e.isVehicle() ? 40 : 1);
	}
}
