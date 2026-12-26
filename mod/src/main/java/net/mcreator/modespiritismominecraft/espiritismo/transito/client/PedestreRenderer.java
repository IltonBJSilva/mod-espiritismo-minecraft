package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.transito.PedestreEntity;

/** Quem passa pela calçada, com a animação de andar do jogador. */
final class PedestreRenderer extends EntityRenderer<PedestreEntity, PedestreRenderer.Estado> {
	static final class Estado extends HumanoidRenderState {
		String visual = "";
	}

	private final Gente gente;

	PedestreRenderer(EntityRendererProvider.Context c) {
		super(c);
		gente = new Gente(c);
		shadowRadius = 0.45F;
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(PedestreEntity p, Estado e, float parcial) {
		super.extractRenderState(p, e, parcial);
		e.visual = p.visual();
		e.bodyRot = p.getYRot(parcial);
		e.walkAnimationPos = p.andar.position(parcial);
		e.walkAnimationSpeed = p.andar.speed(parcial);
		e.yRot = Mth.sin((e.ageInTicks + p.getId() * 31) * 0.03F) * 14F;
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(180F - e.bodyRot));
		gente.desenhar(e, e.visual, e.lightCoords, pose, saida);
		pose.popPose();
	}
}
