package net.mcreator.modespiritismominecraft.espiritismo.aparencia.client;

import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HumanoidModel;

/**
 * Corpo clássico de jogador (braços de 4 pixels) COM a segunda camada da skin (chapéu, jaqueta, mangas e calças), que
 * dá o relevo das roupas, e com as posturas de {@link net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura}.
 * Usar com {@code context.bakeLayer(ModelLayers.PLAYER)}. Serve a qualquer NPC cujo estado seja um {@link EstadoPessoa}.
 */
public class ModeloPessoa<S extends EstadoPessoa> extends HumanoidModel<S> {
	public final ModelPart jaqueta, mangaDireita, mangaEsquerda, calcaDireita, calcaEsquerda;

	public ModeloPessoa(ModelPart raiz) {
		super(raiz);
		this.jaqueta = body.getChild("jacket");
		this.mangaDireita = rightArm.getChild("right_sleeve");
		this.mangaEsquerda = leftArm.getChild("left_sleeve");
		this.calcaDireita = rightLeg.getChild("right_pants");
		this.calcaEsquerda = leftLeg.getChild("left_pants");
	}

	/** Liga ou desliga o relevo (2ª camada) de uma vez. */
	public void relevo(boolean visivel) {
		hat.visible = jaqueta.visible = mangaDireita.visible = mangaEsquerda.visible = calcaDireita.visible = calcaEsquerda.visible = visivel;
	}

	@Override
	public void setupAnim(S s) {
		super.setupAnim(s);
		float t = s.ageInTicks;
		switch (s.postura) {
			case LENDO, SENTADO_LENDO -> {
				rightArm.xRot = leftArm.xRot = -1.05F + Mth.sin(t * 0.05F) * 0.02F;
				rightArm.yRot = -0.35F;
				leftArm.yRot = 0.35F;
				head.xRot = Math.max(head.xRot, 0.45F);
			}
			case VARRENDO -> {
				float v = Mth.sin(t * 0.18F);
				rightArm.xRot = -0.85F + v * 0.12F;
				leftArm.xRot = -0.6F + v * 0.12F;
				rightArm.yRot = -0.3F + v * 0.35F;
				leftArm.yRot = 0.45F + v * 0.35F;
				body.yRot = v * 0.12F;
				head.xRot = Math.max(head.xRot, 0.35F);
			}
			case CUIDANDO -> {
				float v = Mth.sin(t * 0.12F);
				rightArm.xRot = -0.9F + v * 0.18F;
				leftArm.xRot = -0.75F - v * 0.14F;
				head.xRot = Math.max(head.xRot, 0.4F);
			}
			case PRECE -> {
				rightArm.xRot = leftArm.xRot = -0.95F;
				rightArm.yRot = -0.55F;
				leftArm.yRot = 0.55F;
				head.xRot = 0.4F + Mth.sin(t * 0.04F) * 0.02F;
			}
			case GESTO -> {
				rightArm.xRot = -0.75F + Mth.sin(t * 0.16F) * 0.3F;
				rightArm.yRot = -0.15F + Mth.sin(t * 0.11F) * 0.2F;
			}
			case ACENO -> {
				rightArm.xRot = -2.7F;
				rightArm.zRot = 0.2F + Mth.sin(t * 0.45F) * 0.28F;
			}
			case BEBENDO, SENTADO_BEBENDO -> {
				float v = Math.max(0, Mth.sin(t * 0.05F));
				rightArm.xRot = -0.95F - v * 0.6F;
				rightArm.yRot = -0.35F;
			}
			default -> {
			}
		}
	}
}
