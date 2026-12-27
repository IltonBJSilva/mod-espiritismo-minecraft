package net.mcreator.modespiritismominecraft.espiritismo.viagem.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.mcreator.modespiritismominecraft.espiritismo.transito.client.CarroRenderer;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.RegistroViagem;

@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteViagem {
	private ClienteViagem() {
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers e) {
		e.registerEntityRenderer(RegistroViagem.RODOVIARIO.get(), CarroRenderer::new);
	}
}
