package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.BolaEntity;

import org.joml.Quaternionf;

/** A bola gira na direção em que rola. */
final class DesenhoBola extends EntityRenderer<BolaEntity, DesenhoBola.Estado> {
	static final class Estado extends EntityRenderState {
		final ItemStackRenderState item = new ItemStackRenderState();
		final Quaternionf giro = new Quaternionf();
	}

	private final ItemModelResolver modelos;

	DesenhoBola(EntityRendererProvider.Context c) {
		super(c);
		modelos = c.getItemModelResolver();
		shadowRadius = 0.2F;
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(BolaEntity b, Estado e, float parcial) {
		super.extractRenderState(b, e, parcial);
		b.giroAntes.slerp(b.giro, parcial, e.giro);
		modelos.updateForNonLiving(e.item, AderecoEntity.pilha("bola"), ItemDisplayContext.NONE, b);
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		pose.translate(0F, 0.21F, 0F);
		pose.mulPose(e.giro);
		pose.scale(0.86F, 0.86F, 0.86F);
		e.item.submit(pose, saida, e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor);
		pose.popPose();
	}
}
