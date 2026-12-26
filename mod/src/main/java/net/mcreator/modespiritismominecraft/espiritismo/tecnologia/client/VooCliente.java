package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;

import org.jspecify.annotations.Nullable;

/** O treino de volitação visto pelo jogador: qual é o próximo anel e um cartão pequeno no alto. */
public final class VooCliente {
	@Nullable
	private static BlockPos marco;
	private static int proximo, total;
	private static String aviso = "";
	private static long avisoAte;

	private VooCliente() {
	}

	/** Próximo anel do percurso deste marco, ou -1 se o jogador não está nele. */
	public static int proximo(BlockPos p) {
		return p.equals(marco) ? proximo : -1;
	}

	static void receber(Pacotes.Mostrar m) {
		var d = m.dados();
		marco = d.getBooleanOr("fim", false) ? null : m.pos();
		proximo = d.getIntOr("proximo", 0);
		total = d.getIntOr("total", 1);
		String a = d.getStringOr("aviso", "");
		if (!a.isEmpty() || marco == null) {
			aviso = a;
			avisoAte = Util.getMillis() + 5000;
		}
		if (marco != null && Minecraft.getInstance().screen instanceof TelaAparelho t)
			t.onClose();
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	public static final class Eventos {
		@SubscribeEvent
		public static void camadas(RegisterGuiLayersEvent event) {
			event.registerAbove(VanillaGuiLayers.HOTBAR, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "treino_volitacao"), VooCliente::desenhar);
		}

		@SubscribeEvent
		public static void saiu(ClientPlayerNetworkEvent.LoggingOut event) {
			marco = null;
			avisoAte = 0;
		}
	}

	private static void desenhar(GuiGraphicsExtractor g, DeltaTracker d) {
		Minecraft mc = Minecraft.getInstance();
		boolean avisa = Util.getMillis() < avisoAte && !aviso.isEmpty();
		if (mc.player == null || mc.options.hideGui || marco == null && !avisa)
			return;
		String s = avisa ? aviso : "Anel " + Math.min(total, proximo + 1) + " de " + total;
		int w = Math.max(112, mc.font.width(s) + 20), x = (g.guiWidth() - w) / 2, y = 10;
		g.fillGradient(x, y, x + w, y + 25, 0xD01A2440, 0xD00C1222);
		g.outline(x, y, w, 25, 0xA09FE6FF);
		g.text(mc.font, s, x + (w - mc.font.width(s)) / 2, y + 5, 0xFFF6F1E4, true);
		g.fill(x + 8, y + 17, x + w - 8, y + 20, 0x60FFFFFF);
		g.fill(x + 8, y + 17, x + 8 + (w - 16) * proximo / Math.max(1, total), y + 20, 0xFFFFE08A);
	}
}
