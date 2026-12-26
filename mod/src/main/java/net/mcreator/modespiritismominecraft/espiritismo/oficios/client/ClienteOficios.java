package net.mcreator.modespiritismominecraft.espiritismo.oficios.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.client.TeclasEspirituais;
import net.mcreator.modespiritismominecraft.espiritismo.oficios.Canal;

import java.util.List;

/** O que aparece por cima do jogo: cartão da tarefa, avisos curtos, flash da câmera e a viagem de táxi. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteOficios {
	public static final KeyMapping CELULAR = new KeyMapping("key.mod_espiritismo_minecraft.celular", InputConstants.KEY_U, TeclasEspirituais.CATEGORIA);
	private static final int DURA = 130, VIAGEM = 75;
	private static CompoundTag tarefa = new CompoundTag(), aviso = new CompoundTag();
	private static int tAviso = DURA, flash, tViagem = VIAGEM, foto = -1;
	private static String viagem = "";

	private ClienteOficios() {
	}

	@SubscribeEvent
	public static void teclas(RegisterKeyMappingsEvent e) {
		e.register(CELULAR);
	}

	@SubscribeEvent
	public static void camadas(RegisterGuiLayersEvent e) {
		e.registerAbove(VanillaGuiLayers.EFFECTS, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "oficios"), ClienteOficios::desenhar);
	}

	public static void pedir(String acao, String qual, int n) {
		ClientPacketDistributor.sendToServer(new Canal.Pedir(acao, qual, n));
	}

	public static void receber(String tela, CompoundTag d) {
		Minecraft mc = Minecraft.getInstance();
		switch (tela) {
			case "folha" -> TelaFolha.abrir(d);
			case "fechar" -> {
				if (mc.screen instanceof TelaFolha)
					mc.setScreen(null);
			}
			case "hud" -> tarefa = d;
			case "cartao" -> {
				aviso = d;
				tAviso = 0;
			}
			case "flash" -> flash = 8;
			case "viagem" -> {
				viagem = d.getStringOr("texto", "");
				tViagem = 0;
			}
			case "camera" -> {
				if (tarefa.isEmpty()) // fora do trabalho, o celular usa o modo foto com filtros e álbum
					net.mcreator.modespiritismominecraft.espiritismo.lazer.client.TelaFoto.abrir();
				else
					foto = 6;
			}
			default -> {
			}
		}
	}

	@SubscribeEvent
	public static void aoPassar(ClientTickEvent.Post e) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null)
			return;
		while (CELULAR.consumeClick())
			pedir("celular", "inicio", 0);
		if (tAviso < DURA)
			tAviso++;
		if (tViagem < VIAGEM)
			tViagem++;
		if (flash > 0)
			flash--;
		if (foto >= 0) { // o celular já fechou: guarda a vista limpa e só depois pisca
			if (foto == 5)
				mc.options.hideGui = true;
			if (foto-- == 2)
				Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(), c -> mc.execute(() -> {
					mc.options.hideGui = false;
					if (mc.player != null)
						mc.player.sendOverlayMessage(Component.literal("Foto guardada na pasta de capturas de tela."));
					pedir("foto", "", 0);
				}));
			if (foto < 0)
				mc.options.hideGui = false;
		}
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut e) {
		tarefa = new CompoundTag();
		tAviso = DURA;
		tViagem = VIAGEM;
	}

	/** Ícone pelo nome curto ("jornal") ou completo ("minecraft:apple"). */
	static ItemStack icone(String id) {
		if (id.isEmpty())
			return ItemStack.EMPTY;
		return new ItemStack(BuiltInRegistries.ITEM.getValue(id.contains(":") ? Identifier.parse(id) : Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, id)));
	}

	static void item(GuiGraphicsExtractor g, String id, int cx, int cy, float k) {
		ItemStack s = icone(id);
		if (s.isEmpty())
			return;
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(k, k);
		g.fakeItem(s, -8, -8);
		g.pose().popMatrix();
	}

	private static void desenhar(GuiGraphicsExtractor g, DeltaTracker t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui)
			return;
		Font f = mc.font;
		int w = g.guiWidth(), h = g.guiHeight();
		if (!tarefa.getStringOr("titulo", "").isEmpty() && !mc.player.isSpectator()) {
			int cor = 0xFF000000 | tarefa.getIntOr("cor", 0xFFFFFF), larg = 142;
			List<FormattedCharSequence> v = f.split(Component.literal(tarefa.getStringOr("texto", "")), larg - 12);
			long falta = tarefa.getLongOr("prazo", 0) - mc.player.level().getGameTime();
			int alt = 20 + v.size() * 10 + (falta > 0 ? 11 : 0), y = Math.max(114, h / 2 - alt / 2 + 10);
			g.fillGradient(4, y, 4 + larg, y + alt, 0xC81A2440, 0xC80C1222);
			g.fill(4, y, 6, y + alt, cor);
			item(g, tarefa.getStringOr("item", ""), 17, y + 9, 0.8F);
			String conta = tarefa.getStringOr("conta", "");
			g.text(f, f.plainSubstrByWidth(tarefa.getStringOr("titulo", ""), larg - 29 - f.width(conta)), 27, y + 5, cor, true);
			g.text(f, conta, larg - 1 - f.width(conta), y + 5, 0xFFAEB8CC, true);
			for (int i = 0; i < v.size(); i++)
				g.text(f, v.get(i), 10, y + 18 + i * 10, 0xFFE6EAF2);
			if (falta > 0)
				g.text(f, String.format("Gorjeta: %d:%02d", falta / 1200, falta / 20 % 60), 10, y + alt - 11, 0xFFF0D48A);
		}
		if (tAviso < DURA) {
			String ti = aviso.getStringOr("titulo", "");
			List<FormattedCharSequence> v = f.split(Component.literal(aviso.getStringOr("texto", "")), 200);
			int larg = f.width(ti);
			for (FormattedCharSequence s : v)
				larg = Math.max(larg, f.width(s));
			larg += 46;
			int alt = Math.max(30, 19 + v.size() * 10), x = (w - larg) / 2;
			float entra = Math.min(1, Math.min(tAviso / 6F, (DURA - tAviso) / 8F));
			int y = (int) (-alt + (alt + 62) * entra);
			g.fillGradient(x, y, x + larg, y + alt, 0xF0263556, 0xF0101830);
			g.outline(x, y, larg, alt, 0xFFF0D48A);
			item(g, aviso.getStringOr("item", ""), x + 19, y + alt / 2, 1.5F);
			g.text(f, ti, x + 38, y + 6, 0xFFF0D48A, true);
			for (int i = 0; i < v.size(); i++)
				g.text(f, v.get(i), x + 38, y + 17 + i * 10, 0xFFF6F1E4);
		}
		if (tViagem < VIAGEM) {
			float k = Math.min(1, Math.min(tViagem / 14F, (VIAGEM - tViagem) / 14F));
			g.fill(0, 0, w, h, (int) (k * 255) << 24 | 0x0A1020);
			if (k > 0.6F) {
				int x = w / 2 - 90 + tViagem * 180 / VIAGEM;
				for (int i = 0; i < 10; i++) // faixas da rua passando
					g.fill(w / 2 - 110 + Math.floorMod(i * 24 - tViagem * 4, 220), h / 2 + 22, w / 2 - 98 + Math.floorMod(i * 24 - tViagem * 4, 220), h / 2 + 24, 0xFFE0B030);
				item(g, "chave_taxi", x, h / 2, 2F);
				g.text(f, viagem, (w - f.width(viagem)) / 2, h / 2 + 34, 0xFFF6F1E4, true);
			}
		}
		if (flash > 0)
			g.fill(0, 0, w, h, flash * 28 << 24 | 0xFFFFFF);
	}
}
