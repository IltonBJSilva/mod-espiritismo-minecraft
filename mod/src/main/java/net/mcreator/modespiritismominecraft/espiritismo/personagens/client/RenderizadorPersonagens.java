package net.mcreator.modespiritismominecraft.espiritismo.personagens.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.vertex.PoseStack;

import net.mcreator.modespiritismominecraft.espiritismo.npc.client.NomesNpc;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.PersonagemEntity;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagens;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.RegistroPersonagens;

/** Modelo de jogador com a skin textures/personagens/&lt;id&gt;.png; na 2ª linha do nome, o livro de onde vem. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class RenderizadorPersonagens {
	private RenderizadorPersonagens() {
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(RegistroPersonagens.PERSONAGEM.get(), Renderizador::new);
	}

	public static class Estado extends HumanoidRenderState {
		public String id = "";
	}

	public static class Renderizador extends HumanoidMobRenderer<PersonagemEntity, Estado, HumanoidModel<Estado>> {
		public Renderizador(EntityRendererProvider.Context c) {
			super(c, new HumanoidModel<>(c.bakeLayer(ModelLayers.PLAYER)), 0.5F);
		}

		@Override
		public Estado createRenderState() {
			return new Estado();
		}

		@Override
		public void extractRenderState(PersonagemEntity e, Estado s, float parcial) {
			super.extractRenderState(e, s, parcial);
			s.id = e.personagem() == null ? "" : e.personagemId();
			Personagem p = e.personagem();
			NomesNpc.completar(s, p == null ? null : "do livro " + Personagens.titulo(p.obra()));
		}

		/** Orzil é descrito como muito alto; todos recebem a proporção de 1,8 bloco dos jogadores. */
		@Override
		protected void scale(Estado s, PoseStack pose) {
			float f = "orzil".equals(s.id) ? 1.04F : 0.9375F;
			pose.scale(f, f, f);
		}

		@Override
		protected boolean shouldShowName(PersonagemEntity e, double distSq) {
			return e.personagem() != null && NomesNpc.mostrar(e, distSq, true);
		}

		@Override
		protected Component getNameTag(PersonagemEntity e) {
			Personagem p = e.personagem();
			return p == null ? e.getDisplayName() : NomesNpc.nome(p.nome(), NomesNpc.Categoria.BENFEITOR);
		}

		@Override
		public Identifier getTextureLocation(Estado s) {
			return Identifier.fromNamespaceAndPath(RegistroPersonagens.MODID, s.id.isEmpty() ? "textures/populacao/morador_padrao.png" : "textures/personagens/" + s.id + ".png");
		}
	}
}
