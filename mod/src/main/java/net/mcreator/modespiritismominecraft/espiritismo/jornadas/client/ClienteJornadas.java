package net.mcreator.modespiritismominecraft.espiritismo.jornadas.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

import net.mcreator.modespiritismominecraft.espiritismo.client.TeclasEspirituais;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Central;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.PacotesJornadas;

/** Tecla K e botão "Jornadas" no inventário. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteJornadas {
	public static final KeyMapping JORNADAS = new KeyMapping("key.mod_espiritismo_minecraft.jornadas", InputConstants.KEY_K, TeclasEspirituais.CATEGORIA);
	/** Título da missão seguida (vem do servidor); mostrado pelo HUD. */
	public static String seguindo = "";

	private ClienteJornadas() {
	}

	public static void pedir(int acao, String id) {
		ClientPacketDistributor.sendToServer(new PacotesJornadas.Acao(acao, id));
	}

	@SubscribeEvent
	public static void registrar(RegisterKeyMappingsEvent event) {
		event.register(JORNADAS);
	}

	@SubscribeEvent
	public static void aoTick(ClientTickEvent.Post event) {
		while (JORNADAS.consumeClick())
			if (Minecraft.getInstance().player != null)
				pedir(Central.ABRIR, "");
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
		seguindo = "";
	}

	@SubscribeEvent
	public static void inventario(ScreenEvent.Init.Post event) {
		if (event.getScreen() instanceof InventoryScreen s)
			// Canto superior da tela: não cobre o inventário nem o livro de receitas.
			event.addListener(Button.builder(Component.literal("✦ Jornadas"), b -> pedir(Central.ABRIR, "")).bounds(s.width - 86, 6, 80, 20)
					.tooltip(Tooltip.create(Component.literal("Lugares, missões e o que aprender em cada um"))).build());
	}
}
