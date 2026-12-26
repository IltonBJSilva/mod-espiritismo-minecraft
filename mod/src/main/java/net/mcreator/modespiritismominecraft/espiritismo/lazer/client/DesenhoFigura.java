package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.Pose;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.FiguraLazer;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.FiguraLazer.Gesto;

/** Gente das cenas de lazer: o corpo de sempre, com gestos, colete e o que estiver nas mãos. */
final class DesenhoFigura extends EntityRenderer<FiguraLazer, DesenhoFigura.Estado> {
	static final class Estado extends HumanoidRenderState {
		String visual = "";
		Pose postura = Pose.EM_PE;
		Gesto gesto = Gesto.NADA;
		final ItemStackRenderState mao = new ItemStackRenderState(), colete = new ItemStackRenderState();
	}

	private static final class Corpo extends HumanoidModel<Estado> {
		Corpo(ModelPart raiz) {
			super(raiz);
		}

		private void bracos(float x, float y, float z) {
			rightArm.xRot = leftArm.xRot = x;
			rightArm.yRot = y;
			leftArm.yRot = -y;
			rightArm.zRot = z;
			leftArm.zRot = -z;
		}

		@Override
		public void setupAnim(Estado e) {
			super.setupAnim(e);
			float t = e.ageInTicks;
			switch (e.gesto) {
				case PALMAS -> bracos(-1.35F, -0.42F + 0.22F * Math.abs(Mth.sin(t * 0.42F)), 0F);
				case TORCER -> bracos(-2.7F + Mth.sin(t * 0.5F) * 0.3F, 0F, 0.25F);
				case VIOLAO -> {
					rightArm.xRot = -0.75F + Mth.sin(t * 0.55F) * 0.14F;
					rightArm.yRot = -0.5F;
					rightArm.zRot = 0F;
					leftArm.xRot = -1.15F;
					leftArm.yRot = 0.35F;
					leftArm.zRot = -0.25F;
					head.xRot += 0.2F;
				}
				case PANDEIRO -> {
					bracos(-1.3F, -0.35F, 0F);
					rightArm.xRot += Mth.sin(t * 0.6F) * 0.22F;
				}
				case LER -> {
					bracos(-1.05F, -0.3F, 0F);
					head.xRot = 0.45F;
				}
				case BEBER -> rightArm.xRot = -1.2F - 0.5F * Math.max(0F, Mth.sin(t * 0.03F));
				case ENTREGAR -> bracos(-1.2F, -0.25F, 0F);
				case ACENAR -> {
					rightArm.xRot = -2.8F;
					rightArm.zRot = Mth.sin(t * 0.3F) * 0.35F;
				}
				default -> {
				}
			}
		}
	}

	private final Corpo corpo;
	private final ItemModelResolver modelos;

	DesenhoFigura(EntityRendererProvider.Context c) {
		super(c);
		corpo = new Corpo(c.bakeLayer(ModelLayers.PLAYER));
		modelos = c.getItemModelResolver();
		shadowRadius = 0.4F;
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(FiguraLazer f, Estado e, float parcial) {
		super.extractRenderState(f, e, parcial);
		e.visual = f.visual();
		e.postura = f.pose();
		e.gesto = f.gesto();
		e.bodyRot = f.getYRot(parcial);
		e.walkAnimationPos = f.andar.position(parcial);
		e.walkAnimationSpeed = f.andar.speed(parcial);
		e.isPassenger = e.postura == Pose.SENTADA;
		e.isCrouching = e.postura == Pose.AJOELHADA;
		float t = e.ageInTicks + f.getId() * 31;
		e.yRot = Mth.sin(t * 0.03F) * 12F;
		if (e.postura == Pose.FESTA) {
			e.walkAnimationPos = t * 0.55F;
			e.walkAnimationSpeed = 0.65F;
			e.bodyRot += Mth.sin(t * 0.11F) * 55F;
			e.y += Math.abs(Mth.sin(t * 0.22F)) * 0.12;
		} else if (e.gesto == Gesto.TORCER)
			e.y += Math.abs(Mth.sin(t * 0.25F)) * 0.18;
		por(e.mao, e.gesto.objeto, f);
		por(e.colete, f.colete(), f);
	}

	private void por(ItemStackRenderState s, String modelo, FiguraLazer f) {
		if (modelo.isEmpty())
			s.clear();
		else
			modelos.updateForNonLiving(s, AderecoEntity.pilha(modelo), ItemDisplayContext.NONE, f);
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(-e.bodyRot)); // frente para +z, como as peças
		pose.translate(0F, e.postura == Pose.SENTADA ? -0.62F : e.postura == Pose.AJOELHADA ? -0.12F : 0F, 0F);
		if (!e.colete.isEmpty()) {
			pose.pushPose();
			pose.translate(0F, 1.03F, 0F);
			pose.scale(0.96F, 1F, 1.02F);
			e.colete.submit(pose, saida, e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor);
			pose.popPose();
		}
		if (!e.mao.isEmpty()) {
			pose.pushPose();
			switch (e.gesto) {
				case VIOLAO -> {
					pose.translate(0F, 0.98F, 0.24F);
					pose.mulPose(Axis.ZP.rotationDegrees(18F));
					pose.scale(0.8F, 0.8F, 0.8F);
				}
				case LER -> {
					pose.translate(0F, 1.06F, 0.42F);
					pose.mulPose(Axis.XP.rotationDegrees(38F));
					pose.scale(0.72F, 0.72F, 0.72F);
				}
				case BEBER -> {
					pose.translate(-0.3F, 1.12F + 0.22F * Math.max(0F, Mth.sin(e.ageInTicks * 0.03F)), 0.52F);
					pose.scale(0.7F, 0.7F, 0.7F);
				}
				case PANDEIRO -> {
					pose.translate(0F, 1.12F, 0.56F);
					pose.scale(0.6F, 0.6F, 0.6F);
				}
				default -> {
					pose.translate(0F, 1.02F, 0.5F);
					pose.scale(0.72F, 0.72F, 0.72F);
				}
			}
			e.mao.submit(pose, saida, e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor);
			pose.popPose();
		}
		pose.mulPose(Axis.YP.rotationDegrees(180F));
		pose.scale(-0.9375F, -0.9375F, 0.9375F);
		pose.translate(0F, -1.501F, 0F);
		saida.submitModel(corpo, e, pose, RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/cidadaos/" + (e.visual.isEmpty() ? "morador_m_0" : e.visual) + ".png")), e.lightCoords,
				OverlayTexture.NO_OVERLAY, e.outlineColor, null);
		pose.popPose();
	}
}
