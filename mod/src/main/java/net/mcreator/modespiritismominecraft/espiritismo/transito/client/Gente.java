package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Pessoas da cidade desenhadas com o modelo de jogador e as skins de textures/cidadaos. */
final class Gente {
	private final HumanoidModel<HumanoidRenderState> modelo;

	Gente(EntityRendererProvider.Context c) {
		modelo = new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER));
	}

	static Identifier textura(String visual) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/cidadaos/" + (visual.isEmpty() ? "morador_m_0" : visual.indexOf(':') > 0 ? visual.substring(0, visual.indexOf(':')) : visual) + ".png");
	}

	/** Dentro do carro (pose já no espaço do modelo, frente para -z); os pés ficam em (x, y, z). */
	void sentada(String visual, double x, double y, double z, float idade, boolean motorista, boolean emPe, int luz, PoseStack pose, SubmitNodeCollector saida) {
		HumanoidRenderState e = new HumanoidRenderState();
		e.isPassenger = !emPe;
		e.ageInTicks = idade;
		e.yRot = Mth.sin(idade * 0.021F) * (motorista ? 9F : 24F);
		e.xRot = Mth.sin(idade * 0.034F) * 4F;
		pose.pushPose();
		pose.translate(x, y, z);
		desenhar(e, visual, luz, pose, saida);
		pose.popPose();
	}

	/** Criança: o tamanho vem na aparência ("crianca_f_2:56" = 56%). */
	private static void tamanho(String visual, PoseStack pose) {
		int i = visual.indexOf(':');
		if (i > 0) {
			float k = Integer.parseInt(visual.substring(i + 1)) / 100F;
			pose.scale(k, k, k);
		}
	}

	void desenhar(HumanoidRenderState e, String visual, int luz, PoseStack pose, SubmitNodeCollector saida) {
		tamanho(visual, pose);
		pose.scale(-0.9375F, -0.9375F, 0.9375F);
		pose.translate(0F, -1.501F, 0F);
		saida.submitModel(modelo, e, pose, RenderTypes.entityCutout(textura(visual)), luz, OverlayTexture.NO_OVERLAY, e.outlineColor, null);
	}

	/** Um Espírito: luz própria, azul bem claro e translúcido. */
	void espirito(HumanoidRenderState e, String visual, float alfa, PoseStack pose, SubmitNodeCollector saida) {
		tamanho(visual, pose);
		pose.scale(-0.9375F, -0.9375F, 0.9375F);
		pose.translate(0F, -1.501F, 0F);
		saida.order(1).submitModel(modelo, e, pose, RenderTypes.entityTranslucentEmissive(textura(visual)), 0xF000F0, OverlayTexture.NO_OVERLAY, net.minecraft.util.ARGB.color(Mth.clamp(alfa, 0.08F, 1F), 0xD6EEFF), null,
				e.outlineColor, null);
	}
}
