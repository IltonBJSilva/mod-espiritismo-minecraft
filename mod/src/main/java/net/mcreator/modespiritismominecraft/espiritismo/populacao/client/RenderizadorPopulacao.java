package net.mcreator.modespiritismominecraft.espiritismo.populacao.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.minecraft.network.chat.Component;

import net.mcreator.modespiritismominecraft.espiritismo.populacao.RegistroPopulacao;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Dialogos;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Cidadao;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Censo;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.client.RenderizadorPessoa;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.client.EstadoPessoa;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;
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

	public static class MoradorRenderer extends RenderizadorPessoa<MoradorEntity, EstadoPessoa> {
		public MoradorRenderer(EntityRendererProvider.Context context) {
			super(context);
		}

		@Override
		public EstadoPessoa createRenderState() {
			return new EstadoPessoa();
		}

		/** Moradores registrados têm skin composta; personagens e moradores escritos à mão usam o PNG do perfil. */
		@Override
		protected Aparencia aparencia(MoradorEntity entity) {
			Cidadao c = Censo.porPerfil(entity.perfilId());
			return c == null ? null : c.aparencia();
		}

		@Override
		protected Postura postura(MoradorEntity entity) {
			return entity.postura();
		}

		@Override
		public void extractRenderState(MoradorEntity entity, EstadoPessoa state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			Perfil p = entity.perfil();
			if (Censo.porPerfil(entity.perfilId()) == null)
				state.textura = Identifier.fromNamespaceAndPath(RegistroPopulacao.MODID, "textures/populacao/" + (p == null ? "morador_padrao" : p.id()) + ".png");
			NomesNpc.completar(state, p == null ? null : Dialogos.rotulo(p));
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
	}
}
