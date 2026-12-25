package net.mcreator.modespiritismominecraft.espiritismo.itens.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.minecraft.client.renderer.entity.NoopRenderer;

import net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroMoveis;

/** O assento é invisível: usa o renderizador vazio do Minecraft. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class RenderizadoresItens {
	private RenderizadoresItens() {
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(RegistroMoveis.ASSENTO.get(), NoopRenderer::new);
	}
}
