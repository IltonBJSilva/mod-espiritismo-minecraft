package net.mcreator.modespiritismominecraft.espiritismo.colonia.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.AerobusEntity;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.som.client.Laco;

/** O zumbido suave do aeróbus acompanha o carro enquanto ele existir para este jogador. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class SomAerobus {
	private SomAerobus() {
	}

	@SubscribeEvent
	public static void aoSurgir(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() && event.getEntity() instanceof AerobusEntity a)
			Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().play(Laco.seguir(a, Sons.AEROBUS_CRUZEIRO.get(), 0.6F)));
	}
}
