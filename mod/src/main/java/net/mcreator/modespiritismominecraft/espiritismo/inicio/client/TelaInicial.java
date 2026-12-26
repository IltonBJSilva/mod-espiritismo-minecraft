package net.mcreator.modespiritismominecraft.espiritismo.inicio.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.LevelSummary;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Menu inicial do mod: continuar o último mundo, escolher ou criar outro, com Nosso Lar ao fundo. */
public class TelaInicial extends TitleScreen {
	private CompletableFuture<List<LevelSummary>> busca;
	private LevelSummary ultimo;
	private Button continuar;
	private int frase = (int) (Util.getMillis() / 1000 % Estilo.CITACOES.size());
	private long fraseDesde = Util.getMillis(), aberta = Util.getMillis();
	private int fx, fy, fw, fh;

	@Override
	protected void init() {
		if (minecraft.isDemo()) {
			super.init();
			return;
		}
		if (busca == null)
			busca = TelaMundos.mundos(minecraft);
		int x = 20, w = 172, passo = 22, y = Math.max(60, height / 2 - 56);
		continuar = botao(x, y, w, "Continuar", b -> {
			if (ultimo != null)
				minecraft.createWorldOpenFlows().openWorld(ultimo.getLevelId(), () -> minecraft.setScreen(this));
		});
		mostrarUltimo();
		botao(x, y += passo, w, "Meus mundos", b -> minecraft.setScreen(new TelaMundos(this)));
		botao(x, y += passo, w, "Criar novo mundo", b -> minecraft.setScreen(new TelaCriarMundo(this)));
		Button multi = botao(x, y += passo, w, "Jogar com amigos", b -> minecraft.setScreen(minecraft.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(this) : new SafetyScreen(this)));
		multi.active = minecraft.allowsMultiplayer() && !minecraft.isNameBanned() && minecraft.multiplayerBan() == null;
		int m = (w - 4) / 2;
		botao(x, y += passo, m, "Mods", b -> minecraft.setScreen(new net.neoforged.neoforge.client.gui.ModListScreen(this)));
		botao(x + m + 4, y, w - m - 4, "Opções", b -> minecraft.setScreen(new OptionsScreen(this, minecraft.options, false)));
		y += passo;
		var idioma = addRenderableWidget(CommonButtons.language(20, b -> minecraft.setScreen(new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager())), true));
		idioma.setPosition(x, y);
		var acesso = addRenderableWidget(CommonButtons.accessibility(20, b -> minecraft.setScreen(new AccessibilityOptionsScreen(this, minecraft.options)), true));
		acesso.setPosition(x + 23, y);
		botao(x + 46, y, w - 46, "Sair do jogo", b -> minecraft.stop());

		Component direitos = Component.translatable("title.credits");
		int dw = font.width(direitos);
		addRenderableWidget(new PlainTextButton(width - dw - 4, height - 11, dw, 10, direitos, b -> minecraft.setScreen(new CreditsAndAttributionScreen(this)), font));
		Component classico = Component.literal("Usar o menu comum");
		int cw = font.width(classico);
		addRenderableWidget(new PlainTextButton(width - cw - 4, 4, cw, 10, classico, b -> {
			ConfigInicio.definir(false);
			minecraft.setScreen(new TitleScreen());
		}, font));
	}

	private Button botao(int x, int y, int w, String s, Button.OnPress p) {
		return addRenderableWidget(new Estilo.Botao(x, y, w, 19, s, false, p));
	}

	private void mostrarUltimo() {
		continuar.active = ultimo != null;
		continuar.setMessage(Component.literal(ultimo == null ? "Continuar" : "Continuar: " + ultimo.getLevelName()));
	}

	@Override
	public void tick() {
		super.tick();
		if (continuar != null && ultimo == null && busca != null && busca.isDone()) {
			List<LevelSummary> l = busca.getNow(List.of());
			ultimo = l.isEmpty() || !l.getFirst().primaryActionActive() ? null : l.getFirst();
			busca = null;
			mostrarUltimo();
		}
		if (Util.getMillis() - fraseDesde > 12000)
			proxima();
	}

	private void proxima() {
		frase = (frase + 1) % Estilo.CITACOES.size();
		fraseDesde = Util.getMillis();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		if (super.mouseClicked(e, duplo))
			return true;
		if (e.x() >= fx && e.x() < fx + fw && e.y() >= fy && e.y() < fy + fh) {
			proxima();
			return true;
		}
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		if (minecraft.isDemo()) {
			super.extractRenderState(g, mx, my, a);
			return;
		}
		extractPanorama(g, a);
		float entra = Math.min(1, (Util.getMillis() - aberta) / 700F);
		// Sombra à esquerda, para o texto ficar legível sobre qualquer céu.
		int sombra = Math.min(width, 330);
		for (int i = 0; i < sombra; i += 2) {
			float s = 1 - i / (float) sombra;
			g.fill(i, 0, i + 2, height, Estilo.alfa(0xC8060C1C, s * s * (3 - 2 * s)));
		}
		Estilo.luzes(g, width, height, mx, my);
		float e = Math.min(3, Math.max(2, height / 110F));
		Estilo.titulo(g, font, "ESPIRITISMO", 20, 16, e, Estilo.alfa(Estilo.CLARO, Math.max(0.05F, entra)));
		int linha = 16 + Math.round(9 * e);
		g.fill(20, linha, 20 + Math.round(font.width("ESPIRITISMO") * e * entra), linha + 1, Estilo.OURO);
		g.text(font, "A jornada do Espírito, no Minecraft", 20, linha + 5, Estilo.OURO);

		Estilo.Frase q = Estilo.CITACOES.get(frase);
		fw = Math.min(210, width - 230);
		if (fw > 110) {
			fh = Estilo.altura(font, q, fw - 16) + 14;
			fx = width - fw - 12;
			fy = height - fh - 20;
			Estilo.painel(g, fx, fy, fw, fh);
			Estilo.frase(g, font, q, fx + 8, fy + 7, fw - 16, Math.clamp((Util.getMillis() - fraseDesde) / 600F, 0.05F, 1F));
			if (mx >= fx && mx < fx + fw && my >= fy && my < fy + fh)
				g.outline(fx, fy, fw, fh, Estilo.OURO);
		} else
			fw = fh = 0;
		for (Renderable r : renderables)
			r.extractRenderState(g, mx, my, a);
		net.neoforged.neoforge.internal.BrandingControl.forEachLine(true, true, (i, s) -> g.text(font, s, 4, height - (10 + i * 10), 0xFFB9C4DA));
	}
}
