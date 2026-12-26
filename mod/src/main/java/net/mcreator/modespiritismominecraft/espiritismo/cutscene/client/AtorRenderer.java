package net.mcreator.modespiritismominecraft.espiritismo.cutscene.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.aparencia.client.EstadoPessoa;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.client.ModeloPessoa;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.AtorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.RegistroCutscene;

/** Atores das cenas: corpo de jogador, com posturas e gestos que passam suavemente de um para o outro. */
public final class AtorRenderer extends EntityRenderer<AtorEntity, AtorRenderer.Estado> {
	static final class Estado extends EstadoPessoa {
		boolean finos, espirito;
		float alfa = 1;
		AtorEntity.Pose pose = AtorEntity.Pose.EM_PE, poseAntes = AtorEntity.Pose.EM_PE;
		AtorEntity.Gesto gesto = AtorEntity.Gesto.NENHUM, gestoAntes = AtorEntity.Gesto.NENHUM;
		float poseT = 1, gestoT = 1;
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	public static final class Registro {
		@SubscribeEvent
		public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
			event.registerEntityRenderer(RegistroCutscene.ATOR.get(), AtorRenderer::new);
		}
	}

	/** {braço direito x, y, z; braço esquerdo x, y, z; cabeça x}, em radianos. */
	private static float[] gesto(AtorEntity.Gesto g, float t) {
		return switch (g) {
			case NENHUM -> null;
			case FALA -> new float[]{-0.75F + Mth.sin(t * 0.16F) * 0.22F, -0.15F + Mth.sin(t * 0.11F) * 0.2F, 0, -0.35F + Mth.sin(t * 0.13F + 2) * 0.12F, 0.2F, 0, 0};
			case ACENO -> new float[]{-2.7F, 0, 0.2F + Mth.sin(t * 0.4F) * 0.26F, 0, 0, 0, -0.05F};
			case PRECE -> new float[]{-0.95F, -0.55F, 0, -0.95F, 0.55F, 0, 0.4F};
			case ESTENDER -> new float[]{-1.3F + Mth.sin(t * 0.06F) * 0.03F, -0.12F, 0, 0, 0, 0, 0.12F};
			case ABRACO -> new float[]{-1.35F, -0.5F, 0, -1.2F, 0.5F, 0, 0.1F};
			case CUIDAR -> new float[]{-0.95F + Mth.sin(t * 0.1F) * 0.12F, -0.2F, 0, -0.8F - Mth.sin(t * 0.1F) * 0.1F, 0.25F, 0, 0.45F};
			case AMPARAR -> new float[]{-0.55F, 0.1F, 0.75F, -0.5F, -0.1F, -0.75F, 0.1F};
			case CABISBAIXO -> new float[]{-0.2F, 0, 0, -0.2F, 0, 0, 0.62F + Mth.sin(t * 0.05F) * 0.03F};
			case OLHAR_ALTO -> new float[]{0.05F, 0, 0.06F, 0.05F, 0, -0.06F, -0.55F};
		};
	}

	/** {altura, recuo, tombo em graus, pernas x, abertura das pernas}. */
	private static float[] corpo(AtorEntity.Pose p) {
		return switch (p) {
			case EM_PE -> new float[]{0, 0, 0, 0, 0};
			case DEITADO -> new float[]{0.13F, -0.9F, 90, 0, 0};
			case SENTADO -> new float[]{-0.6F, -0.1F, 0, -1.41F, 0.16F};
			case AJOELHADO -> new float[]{-0.58F, 0.1F, 0, 1.5F, 0.04F};
		};
	}

	private static float[] corpo(Estado e) {
		float[] a = corpo(e.poseAntes), b = corpo(e.pose), r = new float[5];
		for (int i = 0; i < 5; i++)
			r[i] = Mth.lerp(e.poseT, a[i], b[i]);
		return r;
	}

	private static final class Modelo extends ModeloPessoa<Estado> {
		Modelo(ModelPart raiz) {
			super(raiz);
		}

		@Override
		public void setupAnim(Estado s) {
			super.setupAnim(s);
			float[] c = corpo(s);
			float quanto = Math.min(1, Math.abs(c[3]) / 1.4F);
			rightLeg.xRot = Mth.lerp(quanto, rightLeg.xRot, c[3]);
			leftLeg.xRot = Mth.lerp(quanto, leftLeg.xRot, c[3]);
			rightLeg.yRot += c[4];
			leftLeg.yRot -= c[4];
			float[] base = {rightArm.xRot, rightArm.yRot, rightArm.zRot, leftArm.xRot, leftArm.yRot, leftArm.zRot, head.xRot};
			float[] a = gesto(s.gestoAntes, s.ageInTicks), b = gesto(s.gesto, s.ageInTicks);
			for (int i = 0; i < 7; i++)
				base[i] = Mth.lerp(s.gestoT, a == null ? base[i] : a[i], b == null ? base[i] : b[i]);
			rightArm.xRot = base[0];
			rightArm.yRot = base[1];
			rightArm.zRot = base[2];
			leftArm.xRot = base[3];
			leftArm.yRot = base[4];
			leftArm.zRot = base[5];
			head.xRot = base[6];
		}
	}

	private final Modelo comum, fino;

	AtorRenderer(EntityRendererProvider.Context c) {
		super(c);
		comum = new Modelo(c.bakeLayer(ModelLayers.PLAYER));
		fino = new Modelo(c.bakeLayer(ModelLayers.PLAYER_SLIM));
		shadowRadius = 0.4F;
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public boolean shouldRender(AtorEntity a, Frustum culler, double x, double y, double z) {
		return a.textura != null && a.opacidade(1) > 0.01F && super.shouldRender(a, culler, x, y, z);
	}

	@Override
	protected float getShadowRadius(Estado e) {
		return e.espirito || e.pose == AtorEntity.Pose.DEITADO ? 0F : super.getShadowRadius(e) * e.alfa;
	}

	@Override
	public void extractRenderState(AtorEntity a, Estado e, float parcial) {
		super.extractRenderState(a, e, parcial);
		e.textura = a.textura;
		e.finos = a.bracosFinos;
		e.espirito = a.espirito;
		e.alfa = a.opacidade(parcial);
		e.pose = a.pose();
		e.poseAntes = a.poseAntes();
		e.gesto = a.gesto();
		e.gestoAntes = a.gestoAntes();
		e.poseT = a.poseT(parcial);
		e.gestoT = a.gestoT(parcial);
		e.bodyRot = a.getYRot(parcial);
		e.walkAnimationPos = a.andar.position(parcial);
		e.walkAnimationSpeed = a.andar.speed(parcial);
		e.yRot = Mth.sin((e.ageInTicks + a.getId() * 37) * 0.028F) * 5F;
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		if (e.textura == null)
			return;
		float[] c = corpo(e);
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(180F - e.bodyRot));
		pose.translate(0F, c[0], c[1]);
		pose.mulPose(Axis.XP.rotationDegrees(c[2]));
		pose.scale(-0.9375F, -0.9375F, 0.9375F);
		pose.translate(0F, -1.501F, 0F);
		Modelo m = e.finos ? fino : comum;
		if (e.espirito)
			saida.order(1).submitModel(m, e, pose, RenderTypes.entityTranslucentEmissive(e.textura), 0xF000F0, OverlayTexture.NO_OVERLAY, ARGB.color(Mth.clamp(e.alfa * (0.74F + 0.06F * Mth.sin(e.ageInTicks * 0.08F)), 0.02F, 1F), 0xE4F2FF), null,
					e.outlineColor, null);
		else
			saida.submitModel(m, e, pose, e.alfa > 0.98F ? RenderTypes.entityCutout(e.textura) : RenderTypes.entityTranslucent(e.textura), e.lightCoords, OverlayTexture.NO_OVERLAY, ARGB.color(Mth.clamp(e.alfa, 0.02F, 1F), 0xFFFFFF), null,
					e.outlineColor, null);
		pose.popPose();
	}
}
