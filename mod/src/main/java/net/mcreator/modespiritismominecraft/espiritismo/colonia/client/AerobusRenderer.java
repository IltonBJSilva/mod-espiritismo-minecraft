package net.mcreator.modespiritismominecraft.espiritismo.colonia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AerobusEntity;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.RegistroColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.VooAerobus;

import java.util.ArrayList;
import java.util.List;

/** Desenha o aeróbus: casco, luzes acesas, passageiros e, por último, os vidros translúcidos. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class AerobusRenderer extends EntityRenderer<AerobusEntity, AerobusRenderer.Estado> {
	static final ModelLayerLocation CASCO = camada("casco"), VIDRO = camada("vidro"), LUZ = camada("luz");
	private static final Identifier T_CASCO = textura("aerobus"), T_VIDRO = textura("aerobus_vidro"), T_LUZ = textura("aerobus_luz");
	/** Ticks que alguém leva para subir ou descer. */
	private static final float TROCA = 45F;

	public static final class Estado extends EntityRenderState {
		public float yaw, inclinacao;
		final List<PessoasAerobus.Pessoa> pessoas = new ArrayList<>();
	}

	private final AerobusModel casco, vidro, luz;
	private final PessoasAerobus pessoas;

	public AerobusRenderer(EntityRendererProvider.Context c) {
		super(c);
		casco = new AerobusModel(c.bakeLayer(CASCO));
		vidro = new AerobusModel(c.bakeLayer(VIDRO));
		luz = new AerobusModel(c.bakeLayer(LUZ));
		pessoas = new PessoasAerobus(c);
		shadowRadius = 0F;
	}

	private static ModelLayerLocation camada(String nome) {
		return new ModelLayerLocation(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "aerobus"), nome);
	}

	private static Identifier textura(String nome) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/entity/" + nome + ".png");
	}

	@SubscribeEvent
	public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(CASCO, AerobusModel::casco);
		event.registerLayerDefinition(VIDRO, AerobusModel::vidro);
		event.registerLayerDefinition(LUZ, AerobusModel::luz);
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(RegistroColonia.AEROBUS.get(), AerobusRenderer::new);
		event.registerEntityRenderer(RegistroColonia.PONTO_AEROBUS.get(), PontoAerobusRenderer::new);
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(AerobusEntity bus, Estado e, float parcial) {
		super.extractRenderState(bus, e, parcial);
		e.yaw = bus.getYRot(parcial);
		e.inclinacao = Mth.lerp(parcial, bus.inclinacaoAnterior, bus.inclinacao);
		e.pessoas.clear();
		int dentro = LightCoordsUtil.pack(Math.max(12, LightCoordsUtil.block(e.lightCoords)), LightCoordsUtil.sky(e.lightCoords));
		// A porta usada é a do lado norte, junto da plataforma de embarque.
		double lado = Mth.wrapDegrees(e.yaw) > 0 ? 1 : -1;
		for (int i = 0; i < AerobusEntity.LUGARES; i++) {
			float t = (bus.tickCount - bus.troca[i] + parcial) / TROCA;
			if (!bus.agora[i].isEmpty())
				e.pessoas.add(pessoa(bus.agora[i], i, Math.min(1F, t - 0.6F), lado, e, dentro));
			if (!bus.antes[i].isEmpty() && t < 1F)
				e.pessoas.add(pessoa(bus.antes[i], i, 1F - t, lado, e, dentro));
		}
	}

	/** {@code t}: 1 = sentada; 0 = na plataforma; no meio, passa pela porta e é levada como num elevador. */
	private static PessoasAerobus.Pessoa pessoa(String quem, int i, float t, double lado, Estado e, int luz) {
		float idade = e.ageInTicks + i * 97;
		float r = (180F - e.yaw) * Mth.DEG_TO_RAD;
		Vec3 assento = AerobusEntity.assento(i, e.yaw).subtract(0, 0.62, 0);
		if (t >= 1F)
			return new PessoasAerobus.Pessoa(quem, assento.x, assento.y, assento.z, AerobusEntity.olhaParaTras(i) ? e.yaw + 180F : e.yaw, true, 1F, idade, luz);
		t = Math.max(0F, t);
		Vec3 porta = new Vec3(lado * 1.2, 0.62, 0).yRot(r), chao = new Vec3(lado * 3.1, 3 - VooAerobus.ALTURA_PARADO, 0).yRot(r);
		Vec3 p = t < 0.55F ? chao.lerp(porta, Mth.smoothstep(t / 0.55F)) : porta.lerp(assento.add(0, 0.1, 0), Mth.smoothstep((t - 0.55F) / 0.45F));
		return new PessoasAerobus.Pessoa(quem, p.x, p.y, p.z, e.yaw, false, Math.min(1F, t * 5F), idade, luz);
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		// Balanço leve e inclinação nas curvas, em torno do centro do casco (os assentos quase não saem do lugar).
		pose.translate(0F, 1.6F, 0F);
		pose.mulPose(Axis.YP.rotationDegrees(180F - e.yaw));
		pose.mulPose(Axis.ZP.rotationDegrees(-e.inclinacao));
		pose.mulPose(Axis.YP.rotationDegrees(e.yaw - 180F));
		pose.translate(0F, -1.6F, 0F);
		pessoas.desenhar(e.pessoas, pose, saida);
		pose.mulPose(Axis.YP.rotationDegrees(180F - e.yaw));
		saida.submitModel(casco, e, pose, RenderTypes.entityCutout(T_CASCO), e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor, null);
		saida.submitModel(luz, e, pose, RenderTypes.eyes(T_LUZ), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0, null);
		saida.order(1).submitModel(vidro, e, pose, RenderTypes.entityTranslucent(T_VIDRO), e.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
		pose.popPose();
	}

	@Override
	protected AABB getBoundingBoxForCulling(AerobusEntity bus) {
		return bus.getBoundingBox().inflate(2.5);
	}
}
