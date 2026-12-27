package net.mcreator.modespiritismominecraft.espiritismo.npc.client;

import net.minecraft.util.Mth;
import net.minecraft.util.ARGB;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

/**
 * Espírito desencarnado: modelo de jogador translúcido, tingido e com a transparência "respirando".
 * Espíritos bons (mentor, socorrista) usam a variante emissiva (brilham no escuro).
 * <p>
 * Percepção individual (PROMPT V3 §8.4): só é desenhado (com sombra e nome) se o jogador LOCAL o percebe
 * ({@link Mediunidade#percebe}). Para o vidente encarnado, a nitidez diminui na borda do alcance. A entidade é a mesma
 * no servidor para todos; nada é duplicado.
 */
public class EspiritoRenderer extends HumanoidMobRenderer<EspiritoEntity, EspiritoRenderer.Estado, HumanoidModel<EspiritoRenderer.Estado>> {
	private final Identifier textura;
	private final int rgb;
	private final float alfa;
	private final boolean luminoso;
	/** Socorrista: veste a capa branca e mostra o que leva na mão. */
	private final boolean equipe;

	public static class Estado extends HumanoidRenderState {
		public float nitidez = 1F;
	}

	public EspiritoRenderer(EntityRendererProvider.Context context, Identifier textura, int rgb, float alfa, boolean luminoso, boolean equipe) {
		super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0F);
		this.textura = textura;
		this.rgb = rgb;
		this.alfa = alfa;
		this.luminoso = luminoso;
		this.equipe = equipe;
		if (equipe)
			addLayer(new CamadaCapa(this));
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public boolean shouldRender(EspiritoEntity entity, Frustum culler, double camX, double camY, double camZ) {
		return Mediunidade.PERCEBIDO_LOCALMENTE.test(entity) && super.shouldRender(entity, culler, camX, camY, camZ);
	}

	@Override
	public void extractRenderState(EspiritoEntity entity, Estado state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		var p = Minecraft.getInstance().player;
		state.nitidez = p == null ? 1F : Mediunidade.nitidez(p, entity);
		NomesNpc.completar(state, entity.tipo() == EspiritoEntity.Tipo.MENTOR ? "Espírito protetor" : "Equipe de socorro");
	}

	/** Só benfeitores têm placa de nome; quem sofre não é rotulado (§6.1). */
	@Override
	protected boolean shouldShowName(EspiritoEntity entity, double distanceToCameraSq) {
		// Só de ver, o médium não sabe de quem se trata; no plano espiritual, as pessoas se conhecem.
		var p = Minecraft.getInstance().player;
		return entity.tipo().benfeitor() && p != null && (Mediunidade.emEspirito(p) || Mediunidade.verTodos(p)) && NomesNpc.mostrar(entity, distanceToCameraSq, true);
	}

	@Override
	protected Component getNameTag(EspiritoEntity entity) {
		String nome = entity.hasCustomName() ? entity.getCustomName().getString() : entity.tipo() == EspiritoEntity.Tipo.MENTOR ? "Mentor" : "Socorrista";
		return NomesNpc.nome(nome, NomesNpc.Categoria.BENFEITOR);
	}

	@Override
	public Identifier getTextureLocation(Estado state) {
		return textura;
	}

	@Override
	protected RenderType getRenderType(Estado state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing) {
		return luminoso ? RenderTypes.entityTranslucentEmissive(textura) : RenderTypes.entityTranslucent(textura);
	}

	@Override
	protected int getModelTint(Estado state) {
		float a = Mth.clamp((alfa + 0.08F * Mth.sin(state.ageInTicks * 0.1F)) * state.nitidez, 0.08F, 1F);
		return ARGB.color(a, rgb);
	}

	@Override
	protected boolean shouldRenderLayers(Estado state) {
		return equipe;
	}
}
