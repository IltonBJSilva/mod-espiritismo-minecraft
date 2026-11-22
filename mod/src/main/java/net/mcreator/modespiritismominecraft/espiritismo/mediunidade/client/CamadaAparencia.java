package net.mcreator.modespiritismominecraft.espiritismo.mediunidade.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.world.entity.Entity;
import net.minecraft.util.ARGB;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.RegistroMediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Aparencia;

/**
 * Camada de renderização da aparência espiritual do jogador (PROMPT V3 §5.4). NÃO altera a skin: desenha por cima,
 * só nos cubos internos do corpo (sem chapéu/jaqueta/mangas, para não criar "caixas" onde a skin é transparente),
 * levemente inflados:
 * <ul>
 * <li>véu acinzentado translúcido (palidez controlada, a skin continua reconhecível);</li>
 * <li>ou brilho sereno emissivo de baixa intensidade.</li>
 * </ul>
 * O nível vem do attachment sincronizado {@code aparencia_espiritual} (calculado no servidor), então todos veem o mesmo.
 * Ao voltar a NORMAL, nada é desenhado: não há resíduos. Respeita {@link ConfigMediunidade} (acessibilidade).
 */
public class CamadaAparencia extends RenderLayer<AvatarRenderState, PlayerModel> {
	public static final Identifier VEU = RegistroMediunidade.id("textures/mediunidade/veu.png");
	private static final int LUZ_TOTAL = 15728880;
	private static final int COR_VEU = 0xA2A6AE;
	private static final int COR_BRILHO = 0xFFF4DC;

	private final PlayerModel interno;

	public CamadaAparencia(RenderLayerParent<AvatarRenderState, PlayerModel> pai, boolean slim) {
		super(pai);
		this.interno = new ModeloInterno(LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(0.035F), slim), 64, 64).bakeRoot(), slim);
	}

	/** Só os cubos internos: as camadas externas ficam ocultas. */
	static class ModeloInterno extends PlayerModel {
		ModeloInterno(net.minecraft.client.model.geom.ModelPart raiz, boolean slim) {
			super(raiz, slim);
		}

		@Override
		public void setupAnim(AvatarRenderState state) {
			super.setupAnim(state);
			hat.visible = false;
			jacket.visible = false;
			leftSleeve.visible = false;
			rightSleeve.visible = false;
			leftPants.visible = false;
			rightPants.visible = false;
		}
	}

	public static Aparencia aparenciaDe(int idEntidade) {
		var level = Minecraft.getInstance().level;
		if (level == null)
			return Aparencia.NORMAL;
		Entity e = level.getEntity(idEntidade);
		return e == null ? Aparencia.NORMAL : Aparencia.porIndice(e.getData(RegistroMediunidade.APARENCIA));
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int luz, AvatarRenderState state, float yRot, float xRot) {
		if (state.isInvisible || state.isSpectator)
			return;
		Aparencia a = aparenciaDe(state.id);
		float fator = ConfigMediunidade.fator();
		if (a == Aparencia.NORMAL || fator <= 0F)
			return;
		int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
		if (a.veu > 0F)
			collector.order(1).submitModel(interno, state, poseStack, RenderTypes.entityTranslucent(VEU), luz, overlay, ARGB.color(a.veu * fator, COR_VEU), null, state.outlineColor, null);
		if (a.brilho > 0F) {
			float pulso = 0.85F + 0.15F * (float) Math.sin(state.ageInTicks * 0.05F);
			collector.order(1).submitModel(interno, state, poseStack, RenderTypes.entityTranslucentEmissive(VEU), LUZ_TOTAL, overlay, ARGB.color(a.brilho * fator * pulso, COR_BRILHO), null,
					state.outlineColor, null);
		}
	}
}
