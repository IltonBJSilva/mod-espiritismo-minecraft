package net.mcreator.modespiritismominecraft.espiritismo.umbral2.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.blaze3d.platform.InputConstants;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.umbral2.TextosVale;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regioes;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regiao;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.PacotesUmbral2;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Necessidades;
import net.mcreator.modespiritismominecraft.espiritismo.client.TeclasEspirituais;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;

/**
 * HUD discreto das necessidades subjetivas (GAMEPLAY §2.3): nada abaixo de 40; a partir de 40, um ícone pequeno
 * (gota, pão, floco, passo) em cor neutra no canto superior direito, com o número só a partir de 70 ou no modo
 * "HUD sempre visível". Sem tela vermelha, sem tremor, sem flash. Também: tecla J (diário "Cuidado com você" e
 * estudo), linha do CVV no menu de pausa enquanto se está no Vale, e comandos de cliente
 * {@code /espiritismo_necessidades hud sempre|contextual} e {@code /espiritismo_necessidades vale ocultar|mostrar}.
 */
@EventBusSubscriber(value = Dist.CLIENT)
public final class HudNecessidades {
	public static final KeyMapping DIARIO = new KeyMapping("key.mod_espiritismo_minecraft.diario_umbral", InputConstants.KEY_J, TeclasEspirituais.CATEGORIA);
	private static final Identifier ICONES = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/umbral2/hud_necessidades.png");
	private static boolean enviouPreferencia = false;

	private HudNecessidades() {
	}

	@SubscribeEvent
	public static void teclas(RegisterKeyMappingsEvent event) {
		event.register(DIARIO);
	}

	@SubscribeEvent
	public static void camada(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.EFFECTS, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "umb2_necessidades"), HudNecessidades::desenhar);
	}

	@SubscribeEvent
	public static void comandos(RegisterClientCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("espiritismo_necessidades")
				.then(Commands.literal("hud").then(Commands.argument("modo", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("sempre", "contextual"), b))
						.executes(c -> {
							boolean sempre = StringArgumentType.getString(c, "modo").equals("sempre");
							ConfigUmbral2Cliente.hudSempre(sempre);
							aviso("HUD de necessidades: " + (sempre ? "sempre visível" : "só quando necessário"));
							return 1;
						})))
				.then(Commands.literal("vale").then(Commands.argument("acao", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("ocultar", "mostrar"), b))
						.executes(c -> {
							boolean ocultar = StringArgumentType.getString(c, "acao").equals("ocultar");
							ConfigUmbral2Cliente.ocultarVale(ocultar);
							enviarPreferencia();
							aviso(ocultar ? "Conteúdo sensível (Vale dos Suicidas) ocultado." : "Conteúdo do Vale dos Suicidas visível (com aviso).");
							return 1;
						})))
				.then(Commands.literal("diario").executes(c -> {
					Minecraft.getInstance().schedule(() -> TelaPainel.abrir(PacotesUmbral2.PAINEL_DIARIO));
					return 1;
				})));
	}

	private static void aviso(String texto) {
		LocalPlayer p = Minecraft.getInstance().player;
		if (p != null)
			p.sendOverlayMessage(Component.literal(texto).withStyle(ChatFormatting.AQUA));
	}

	static void enviarPreferencia() {
		try {
			var con = Minecraft.getInstance().getConnection();
			if (con != null && con.hasChannel(PacotesUmbral2.PreferenciaVale.TYPE))
				ClientPacketDistributor.sendToServer(new PacotesUmbral2.PreferenciaVale(ConfigUmbral2Cliente.ocultarVale()));
		} catch (RuntimeException ignorado) {
		}
	}

	@SubscribeEvent
	public static void conectou(ClientPlayerNetworkEvent.LoggingIn event) {
		enviouPreferencia = false;
	}

	@SubscribeEvent
	public static void tick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && !enviouPreferencia) {
			enviouPreferencia = true;
			enviarPreferencia();
		}
		while (DIARIO.consumeClick())
			if (mc.player != null && mc.screen == null)
				TelaPainel.abrir(Regioes.atual(mc.player) == Regiao.COLONIA ? PacotesUmbral2.PAINEL_COLONIA : PacotesUmbral2.PAINEL_DIARIO);
	}

	/** No menu de pausa, enquanto se está no Vale/Desfiladeiro: o contato do CVV (§FONTES 7.2 c). */
	@SubscribeEvent
	public static void pausa(ScreenEvent.Render.Post event) {
		if (!(event.getScreen() instanceof PauseScreen))
			return;
		LocalPlayer p = Minecraft.getInstance().player;
		Regiao r = p == null ? null : Regioes.atual(p);
		if (r == null || !r.sensivel() || ConfigUmbral2Cliente.ocultarVale())
			return;
		var s = event.getScreen();
		event.getGuiGraphics().centeredText(Minecraft.getInstance().font, TextosVale.CVV_CURTO, s.width / 2, s.height - 14, 0xFFBFE8FF);
	}

	// ---------------------------------------------------------------- HUD

	private static void desenhar(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (p == null || mc.options.hideGui || p.isSpectator() || p.isCreative())
			return;
		Regiao r = Regioes.atual(p);
		if (r == null)
			return;
		Necessidades.Valores v = Necessidades.get(p);
		boolean sempre = ConfigUmbral2Cliente.hudSempre();
		int x = mc.getWindow().getGuiScaledWidth() - 14, y = 4;
		for (Necessidades.Tipo t : Necessidades.Tipo.values()) {
			int n = v.pontos(t);
			if (n < 40 && !sempre)
				continue;
			int cor = n >= 70 ? 0xFFE8D9B0 : 0xFFB8B8B8;
			g.blit(RenderPipelines.GUI_TEXTURED, ICONES, x, y, t.ordinal() * 9, 0, 9, 9, 36, 9, cor);
			if (n >= 70 || sempre) {
				String s = String.valueOf(n);
				g.text(mc.font, s, x - 2 - mc.font.width(s), y + 1, cor, true);
			}
			y += 11;
		}
		if (y > 4 || sempre)
			g.text(mc.font, r.nome, mc.getWindow().getGuiScaledWidth() - 4 - mc.font.width(r.nome), y + 1, 0xFF9A9A9A, true);
	}
}
