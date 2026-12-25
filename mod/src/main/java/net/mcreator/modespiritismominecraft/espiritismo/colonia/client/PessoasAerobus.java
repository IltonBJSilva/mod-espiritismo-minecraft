package net.mcreator.modespiritismominecraft.espiritismo.colonia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.client.SkinsCompostas;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.PassageirosAerobus;

import java.util.List;

/** Desenha os passageiros leves (modelo de jogador com as skins dos moradores), sentados ou em pé. */
final class PessoasAerobus {
	/** Uma pessoa a desenhar: posição dos pés relativa à entidade, giro no mundo, sentada?, opacidade. */
	record Pessoa(String aparencia, double x, double y, double z, float giro, boolean sentada, float alfa, float idade, int luz) {
	}

	private final HumanoidModel<HumanoidRenderState> modelo;

	PessoasAerobus(EntityRendererProvider.Context c) {
		modelo = new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER));
	}

	static Identifier textura(String aparencia) {
		if (!PassageirosAerobus.valida(aparencia))
			aparencia = "morador_padrao";
		if (aparencia.startsWith(PassageirosAerobus.CIDADAO)) {
			Aparencia a = Aparencia.ler(aparencia.substring(PassageirosAerobus.CIDADAO.length()));
			if (a != null)
				return SkinsCompostas.textura(a);
			aparencia = "morador_padrao";
		}
		return aparencia.contains(":") ? Identifier.parse(aparencia) : Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/populacao/" + aparencia + ".png");
	}

	void desenhar(List<Pessoa> pessoas, PoseStack pose, SubmitNodeCollector saida) {
		for (Pessoa p : pessoas) {
			// O desenho é adiado: cada pessoa precisa do seu próprio estado.
			HumanoidRenderState e = new HumanoidRenderState();
			e.isPassenger = p.sentada();
			e.ageInTicks = p.idade();
			e.yRot = Mth.sin(p.idade() * 0.021F) * 22F; // olha em volta, devagar
			e.xRot = Mth.sin(p.idade() * 0.034F) * 5F;
			pose.pushPose();
			pose.translate(p.x(), p.y(), p.z());
			pose.mulPose(Axis.YP.rotationDegrees(180F - p.giro()));
			pose.scale(-0.9375F, -0.9375F, 0.9375F);
			pose.translate(0F, -1.501F, 0F);
			Identifier t = textura(p.aparencia());
			boolean opaca = p.alfa() >= 0.99F;
			saida.submitModel(modelo, e, pose, opaca ? RenderTypes.entityCutout(t) : RenderTypes.entityTranslucent(t), p.luz(), OverlayTexture.NO_OVERLAY,
					opaca ? -1 : ARGB.white(Mth.clamp(p.alfa(), 0.02F, 1F)), null, 0, null);
			pose.popPose();
		}
	}
}
