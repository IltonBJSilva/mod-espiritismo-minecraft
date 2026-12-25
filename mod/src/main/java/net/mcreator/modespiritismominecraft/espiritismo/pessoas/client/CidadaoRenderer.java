package net.mcreator.modespiritismominecraft.espiritismo.pessoas.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;
import net.mcreator.modespiritismominecraft.espiritismo.npc.client.NomesNpc;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.CidadaoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.RegistroPessoas;

/** Morador da Terra: modelo de jogador com as duas camadas da skin. */
public class CidadaoRenderer extends HumanoidMobRenderer<CidadaoEntity, CidadaoRenderer.Estado, HumanoidModel<CidadaoRenderer.Estado>> {
	public static class Estado extends HumanoidRenderState {
		public String visual = "";
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	public static final class Registro {
		@SubscribeEvent
		public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
			event.registerEntityRenderer(RegistroPessoas.CIDADAO.get(), CidadaoRenderer::new);
		}
	}

	public CidadaoRenderer(EntityRendererProvider.Context context) {
		super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(CidadaoEntity e, Estado s, float parcial) {
		super.extractRenderState(e, s, parcial);
		s.visual = e.visual();
		NomesNpc.completar(s, null);
	}

	/** Criança: o mesmo corpo, em escala menor (skins 64x64 não servem no modelo infantil). */
	@Override
	protected void scale(Estado s, PoseStack pilha) {
		float f = s.isBaby ? 0.55F : 0.9375F;
		pilha.scale(f, f, f);
	}

	@Override
	protected boolean shouldShowName(CidadaoEntity e, double distSq) {
		return e.hasCustomName() && NomesNpc.mostrar(e, distSq, e.getData(RegistroMundo.PAPEL).startsWith("mansao:"));
	}

	@Override
	protected Component getNameTag(CidadaoEntity e) {
		return NomesNpc.nome(e.getName().getString(), NomesNpc.Categoria.COMUM);
	}

	@Override
	public Identifier getTextureLocation(Estado s) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/cidadaos/" + (s.visual.isEmpty() ? "morador_m_0" : s.visual) + ".png");
	}
}
