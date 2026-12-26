package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.BichoEntity;

/** Cães e gatos montados em partes: corpo, cabeça, rabo e quatro pernas que andam. */
final class DesenhoBicho extends EntityRenderer<BichoEntity, DesenhoBicho.Estado> {
	static final class Estado extends EntityRenderState {
		final ItemStackRenderState corpo = new ItemStackRenderState(), cabeca = new ItemStackRenderState(), perna = new ItemStackRenderState(), rabo = new ItemStackRenderState(), coleira = new ItemStackRenderState();
		float yaw, olhaY, olhaX, passo, forca, afeto;
		boolean gato, senta;
	}

	private final ItemModelResolver modelos;

	DesenhoBicho(EntityRendererProvider.Context c) {
		super(c);
		modelos = c.getItemModelResolver();
		shadowRadius = 0.35F;
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	private void por(ItemStackRenderState s, String modelo, BichoEntity b) {
		modelos.updateForNonLiving(s, AderecoEntity.pilha(modelo), ItemDisplayContext.NONE, b);
	}

	@Override
	public void extractRenderState(BichoEntity b, Estado e, float parcial) {
		super.extractRenderState(b, e, parcial);
		String t = b.tipo();
		e.gato = b.gato();
		e.senta = b.isInSittingPose();
		e.afeto = b.afeto() / 100F;
		e.yaw = Mth.rotLerp(parcial, b.yBodyRotO, b.yBodyRot);
		e.olhaY = Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(parcial, b.yHeadRotO, b.yHeadRot) - e.yaw), -60F, 60F);
		e.olhaX = b.getXRot(parcial);
		e.passo = b.walkAnimation.position(parcial);
		e.forca = Math.min(1F, b.walkAnimation.speed(parcial));
		por(e.corpo, t + "_corpo", b);
		por(e.cabeca, t + "_cabeca", b);
		por(e.perna, t + "_perna", b);
		por(e.rabo, t + "_rabo", b);
		if (b.coleira())
			por(e.coleira, "coleira", b);
		else
			e.coleira.clear();
	}

	/** Uma parte com o encaixe em (x, y, z), em dezesseis avos de bloco a partir do chão. */
	private static void parte(ItemStackRenderState s, Estado e, PoseStack pose, SubmitNodeCollector saida, float x, float y, float z, float rx, float ry, float rz) {
		pose.pushPose();
		pose.translate(x / 16F, y / 16F, z / 16F);
		pose.mulPose(Axis.YP.rotationDegrees(ry));
		pose.mulPose(Axis.XP.rotationDegrees(rx));
		pose.mulPose(Axis.ZP.rotationDegrees(rz));
		s.submit(pose, saida, e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor);
		pose.popPose();
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(-e.yaw));
		float k = e.gato ? 0.82F : 1F, t = e.ageInTicks, lx = e.gato ? 1.5F : 1.9F;
		pose.scale(k, k, k);
		float abana = Mth.sin(t * (e.gato ? 0.08F : 0.35F + e.afeto * 0.4F)) * (e.gato ? 14F : 12F + e.afeto * 22F), respira = Mth.sin(t * 0.1F) * 0.08F;
		if (e.senta) {
			parte(e.corpo, e, pose, saida, 0, 7.2F + respira, 0, -32F, 0, 0);
			parte(e.rabo, e, pose, saida, 0, 4.6F, -5.6F, -70F, 0, abana);
			for (int s = -1; s <= 1; s += 2) {
				parte(e.perna, e, pose, saida, s * lx, 6F, 4.2F, 0, 0, 0);
				parte(e.perna, e, pose, saida, s * (lx + 0.6F), 1.6F, -3.4F, -84F, s * 12F, 0);
			}
		} else {
			parte(e.corpo, e, pose, saida, 0, 8F + respira, 0, 0, 0, 0);
			parte(e.rabo, e, pose, saida, 0, 9.6F, -6F, 0, 0, abana);
			for (int i = 0; i < 4; i++)
				parte(e.perna, e, pose, saida, i % 2 == 0 ? -lx : lx, 6F, i < 2 ? 4.4F : -4.4F, Mth.cos(e.passo * 1.1F + (i == 0 || i == 3 ? 0 : Mth.PI)) * 42F * e.forca, 0, 0);
		}
		float cy = (e.gato ? 10F : 11F) + (e.senta ? 2.6F : 0), cz = e.senta ? 3.6F : 5.4F;
		parte(e.cabeca, e, pose, saida, 0, cy + respira, cz, e.olhaX, -e.olhaY, e.gato ? 0 : Mth.sin(t * 0.05F) * 5F);
		if (!e.coleira.isEmpty())
			parte(e.coleira, e, pose, saida, 0, cy - 0.4F, cz - 0.8F, e.senta ? -16F : 0, 0, 0);
		pose.popPose();
	}
}
