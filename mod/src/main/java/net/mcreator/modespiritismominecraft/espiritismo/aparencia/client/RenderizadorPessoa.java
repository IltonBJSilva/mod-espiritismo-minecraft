package net.mcreator.modespiritismominecraft.espiritismo.aparencia.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Mob;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayers;

import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;

import javax.annotation.Nullable;

/**
 * Base para desenhar qualquer NPC como pessoa: proporção do jogador, segunda camada da skin, posturas e skin composta.
 * A subclasse diz só a {@link #aparencia} e a {@link #postura} (ou define {@code state.textura} para skin pronta).
 */
public abstract class RenderizadorPessoa<T extends Mob, S extends EstadoPessoa> extends HumanoidMobRenderer<T, S, ModeloPessoa<S>> {
	/** O jogador é desenhado a 15/16 do tamanho do modelo. */
	private static final float JOGADOR = 0.9375F;

	protected RenderizadorPessoa(EntityRendererProvider.Context context) {
		super(context, new ModeloPessoa<>(context.bakeLayer(ModelLayers.PLAYER)), 0.45F);
	}

	/** Aparência a compor; null = a subclasse define {@code state.textura} por conta própria. */
	@Nullable
	protected abstract Aparencia aparencia(T entidade);

	protected Postura postura(T entidade) {
		return Postura.NORMAL;
	}

	@Override
	public void extractRenderState(T entidade, S state, float partialTicks) {
		super.extractRenderState(entidade, state, partialTicks);
		state.postura = postura(entidade);
		Aparencia a = aparencia(entidade);
		if (a != null)
			state.textura = SkinsCompostas.textura(a);
		state.altura = a == null ? 1F : a.escala();
		if (state.postura.sentado())
			state.isPassenger = true; // pernas dobradas, como quem monta
	}

	@Override
	protected void scale(S state, PoseStack pose) {
		float e = JOGADOR * state.altura;
		pose.scale(e, e, e);
	}

	/** Quem está sentado desce a altura das pernas: o quadril encosta no assento (ou no chão). */
	@Override
	public Vec3 getRenderOffset(S state) {
		Vec3 v = super.getRenderOffset(state);
		return state.postura.sentado() ? v.add(0, -0.58 * state.altura, 0) : v;
	}

	@Override
	public Identifier getTextureLocation(S state) {
		return state.textura != null ? state.textura : SkinsCompostas.textura(null);
	}
}
