package net.mcreator.modespiritismominecraft.espiritismo.npc.client;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;

import net.mcreator.modespiritismominecraft.espiritismo.npc.RegistroNpc;

/** Capa branca luminosa dos socorristas (visual inspirado no trailer de Nosso Lar 3): balança de leve com o passo. */
public class CamadaCapa extends RenderLayer<EspiritoRenderer.Estado, HumanoidModel<EspiritoRenderer.Estado>> {
	private static final Identifier TEXTURA = Identifier.fromNamespaceAndPath(RegistroNpc.MODID, "textures/npc/capa_socorrista.png");
	private static final int LUZ_TOTAL = 15728880;
	private final ModelPart capa;

	public CamadaCapa(RenderLayerParent<EspiritoRenderer.Estado, HumanoidModel<EspiritoRenderer.Estado>> pai) {
		super(pai);
		MeshDefinition malha = new MeshDefinition();
		PartDefinition raiz = malha.getRoot();
		raiz.addOrReplaceChild("capa", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, 0F, 0F, 10F, 20F, 1F), PartPose.ZERO);
		this.capa = LayerDefinition.create(malha, 32, 32).bakeRoot();
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector collector, int luz, EspiritoRenderer.Estado state, float yRot, float xRot) {
		if (state.isInvisible)
			return;
		pose.pushPose();
		getParentModel().body.translateAndRotate(pose);
		pose.translate(0F, 0F, 2.3F / 16F);
		float passo = Mth.clamp(state.walkAnimationSpeed, 0F, 1F);
		pose.mulPose(Axis.XP.rotationDegrees(5F + 16F * passo + 2F * Mth.sin(state.ageInTicks * 0.09F)));
		collector.submitModelPart(capa, pose, RenderTypes.entityTranslucentEmissive(TEXTURA), LUZ_TOTAL, OverlayTexture.NO_OVERLAY, null);
		pose.popPose();
	}
}
