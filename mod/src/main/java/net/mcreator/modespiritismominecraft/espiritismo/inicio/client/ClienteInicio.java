package net.mcreator.modespiritismominecraft.espiritismo.inicio.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Troca as telas de entrada do jogo pelas do mod e põe estudo e dicas na tela de carregamento. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteInicio {
	/** Um mundo está sendo criado pela {@link TelaCriarMundo}. */
	static boolean criando;
	private static java.lang.reflect.Field campo;
	private static boolean procurado;

	private ClienteInicio() {
	}

	/** Só as telas originais são trocadas: se outro mod já pôs a dele, ela fica. */
	@SubscribeEvent
	public static void abrir(ScreenEvent.Opening e) {
		if (!ConfigInicio.menu() || Minecraft.getInstance().isDemo())
			return;
		Screen s = e.getNewScreen();
		if (s == null)
			return;
		if (s.getClass() == TitleScreen.class)
			e.setNewScreen(new TelaInicial());
		else if (s.getClass() == SelectWorldScreen.class)
			e.setNewScreen(new TelaMundos(e.getCurrentScreen()));
	}

	/**
	 * As dimensões do mod fazem o jogo chamar o mundo de "experimental" e pedir cópia de segurança ao reabrir. A tela de
	 * criação do jogo já grava essa confirmação nos mundos que cria; aqui se faz o mesmo, e só nos criados por nós.
	 */
	@SubscribeEvent
	public static void mundoCriado(ServerAboutToStartEvent e) {
		if (criando && e.getServer().isSingleplayer() && e.getServer().getWorldData() instanceof PrimaryLevelData d)
			d.withConfirmedWarning(true);
		criando = false;
	}

	/** No menu comum, um atalho para voltar ao do mod. */
	@SubscribeEvent
	public static void iniciar(ScreenEvent.Init.Post e) {
		if (e.getScreen().getClass() != TitleScreen.class || ConfigInicio.menu())
			return;
		Minecraft mc = Minecraft.getInstance();
		Component t = Component.literal("Usar o menu do Mod Espiritismo");
		int w = mc.font.width(t);
		e.addListener(new PlainTextButton(e.getScreen().width - w - 4, 4, w, 10, t, b -> {
			ConfigInicio.definir(true);
			mc.setScreen(new TelaInicial());
		}, mc.font));
	}

	/** Progresso que a tela do jogo já calcula (0 a 1); -1 se esta versão do jogo não o tiver. */
	private static float progresso(LevelLoadingScreen s) {
		if (!procurado) {
			procurado = true;
			try {
				campo = LevelLoadingScreen.class.getDeclaredField("smoothedProgress");
				campo.setAccessible(true);
			} catch (ReflectiveOperationException | RuntimeException e) {
				ModEspiritismoMinecraftMod.LOGGER.warn("Tela de carregamento: usando a do jogo ({})", e.toString());
				campo = null;
			}
		}
		try {
			return campo == null ? -1 : Math.clamp(campo.getFloat(s), 0F, 1F);
		} catch (IllegalAccessException e) {
			return -1;
		}
	}

	/** Troca o quadrado de blocos por título e barra. Com o narrador ligado fica a tela do jogo, que fala o progresso. */
	@SubscribeEvent
	public static void carregar(ScreenEvent.Render.Pre e) {
		Minecraft mc = Minecraft.getInstance();
		if (!ConfigInicio.menu() || !(e.getScreen() instanceof LevelLoadingScreen s) || mc.options.narrator().get().shouldNarrateSystem())
			return;
		float p = progresso(s);
		if (p < 0)
			return;
		e.setCanceled(true);
		GuiGraphicsExtractor g = e.getGuiGraphics();
		g.nextStratum();
		s.extractBackground(g, e.getMouseX(), e.getMouseY(), e.getPartialTick());
		g.nextStratum();
		g.fill(0, 0, s.width, s.height, 0x50060C1C);
		int w = Math.min(260, s.width - 40), x = (s.width - w) / 2, y = s.height / 2 - 34;
		String t = "Preparando a sua jornada";
		Estilo.titulo(g, mc.font, t, s.width / 2F - mc.font.width(t) * 0.8F, y, 1.6F, Estilo.CLARO);
		String etapa = p < 0.1F ? "Reunindo a equipe espiritual..." : p < 0.5F ? "Erguendo montanhas e rios..." : p < 0.95F ? "Preparando o lugar da chegada..." : "Quase lá...";
		y += 24;
		g.fill(x, y, x + w, y + 6, 0xC0101A30);
		int cheio = Math.round((w - 2) * p);
		g.fillGradient(x + 1, y + 1, x + 1 + cheio, y + 5, 0xFFFFE9B0, 0xFFC79A45);
		if (cheio > 2) {
			// Brilho que corre pela parte cheia, para se ver que o jogo não travou.
			int b = (int) (Util.getMillis() / 6 % (cheio + 30)) - 15;
			g.fill(x + 1 + Math.clamp(b, 0, cheio), y + 1, x + 1 + Math.clamp(b + 15, 0, cheio), y + 5, 0x70FFFFFF);
		}
		g.outline(x, y, w, 6, 0xA0F0D48A);
		g.text(mc.font, etapa, x, y + 11, Estilo.SUAVE);
		String n = Math.round(p * 100) + "%";
		g.text(mc.font, n, x + w - mc.font.width(n), y + 11, Estilo.OURO);
	}

	@SubscribeEvent
	public static void carregando(ScreenEvent.Render.Post e) {
		Screen s = e.getScreen();
		if (!ConfigInicio.menu() || !(s instanceof LevelLoadingScreen) && !(s instanceof GenericMessageScreen && Minecraft.getInstance().level == null))
			return;
		GuiGraphicsExtractor g = e.getGuiGraphics();
		var f = Minecraft.getInstance().font;
		Estilo.luzes(g, s.width, s.height, e.getMouseX(), e.getMouseY());
		long t = Util.getMillis() / 7000;
		var lista = t % 2 == 0 ? Estilo.CITACOES : Estilo.DICAS;
		Estilo.Frase q = lista.get((int) (t / 2 % lista.size()));
		int w = Math.min(330, s.width - 24), h = Estilo.altura(f, q, w - 16) + 14, x = (s.width - w) / 2, y = s.height - h - 8;
		Estilo.painel(g, x, y, w, h);
		Estilo.frase(g, f, q, x + 8, y + 7, w - 16, Math.clamp(Util.getMillis() % 7000 / 500F, 0.05F, 1F));
	}
}
