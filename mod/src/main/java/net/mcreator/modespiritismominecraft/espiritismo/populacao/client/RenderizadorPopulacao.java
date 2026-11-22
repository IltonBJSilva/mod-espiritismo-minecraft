package net.mcreator.modespiritismominecraft.espiritismo.populacao.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.HumanoidModel;

import net.minecraft.network.chat.Component;

import net.mcreator.modespiritismominecraft.espiritismo.populacao.RegistroPopulacao;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.npc.client.NomesNpc;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.MoradorEntity;

/** Renderizador dos moradores/personagens: modelo de jogador (skin 64x64) escolhida pelo perfil (textures/populacao/<perfil>.png). */
@EventBusSubscriber(value = Dist.CLIENT)
public final class RenderizadorPopulacao {
	private RenderizadorPopulacao() {
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(RegistroPopulacao.MORADOR.get(), MoradorRenderer::new);
		event.registerEntityRenderer(RegistroPopulacao.PERSONAGEM.get(), MoradorRenderer::new);
		event.registerEntityRenderer(RegistroPopulacao.AMELIE.get(), MoradorRenderer::new);
	}

	public static class Estado extends HumanoidRenderState {
		public String perfil = "";
	}

	public static class MoradorRenderer extends HumanoidMobRenderer<MoradorEntity, Estado, HumanoidModel<Estado>> {
		public MoradorRenderer(EntityRendererProvider.Context context) {
			super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
		}

		@Override
		public Estado createRenderState() {
			return new Estado();
		}

		@Override
		public void extractRenderState(MoradorEntity entity, Estado state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.perfil = entity.perfilId();
			Perfil p = entity.perfil();
			NomesNpc.completar(state, p == null ? null : p.tipo().rotulo);
		}

		/** Nomes (V3 §18): personagens nomeados são "importantes"; moradores genéricos só com a opção "todos". */
		@Override
		protected boolean shouldShowName(MoradorEntity entity, double distanceToCameraSq) {
			return entity.perfil() != null && NomesNpc.mostrar(entity, distanceToCameraSq, entity.nomeado());
		}

		@Override
		protected Component getNameTag(MoradorEntity entity) {
			Perfil p = entity.perfil();
			if (p == null)
				return entity.getDisplayName();
			NomesNpc.Categoria cat = switch (p.categoria()) {
				case HISTORICO -> NomesNpc.Categoria.HISTORICO;
				case LITERARIO -> NomesNpc.Categoria.BENFEITOR;
				case GENERICO -> NomesNpc.Categoria.COMUM;
			};
			return NomesNpc.nome(p.nome(), cat);
		}

		@Override
		public Identifier getTextureLocation(Estado state) {
			String id = state.perfil == null || state.perfil.isEmpty() ? "morador_padrao" : state.perfil;
			return Identifier.fromNamespaceAndPath(RegistroPopulacao.MODID, "textures/populacao/" + id + ".png");
		}
	}
}
