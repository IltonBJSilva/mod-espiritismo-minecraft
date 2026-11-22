package net.mcreator.modespiritismominecraft.espiritismo.umbral2.client;

import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.umbral2.TextosVale;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.PacotesUmbral2;

import java.util.List;
import java.util.ArrayList;

/**
 * Painel de estudo (PROMPT §26.10) com os quatro blocos fixos — Inspiração, Nesta obra, No jogo, Para refletir — e
 * o contato do CVV; e o "Diário" (tecla J) com a seção "Cuidado com você". Linguagem acessível, sem sermão.
 * Roda do mouse rola o texto.
 */
public class TelaPainel extends Screen {
	private final int tipo;
	private final List<FormattedCharSequence> linhas = new ArrayList<>();
	private final List<Integer> cores = new ArrayList<>();
	private int rolagem = 0;

	public TelaPainel(int tipo) {
		super(Component.literal(switch (tipo) {
			case PacotesUmbral2.PAINEL_COLONIA -> "Colônia de Recuperação — painel de estudo";
			case PacotesUmbral2.PAINEL_DIARIO -> "Diário — " + TextosVale.CUIDADO_TITULO;
			default -> TextosVale.PAINEL_TITULO;
		}));
		this.tipo = tipo;
	}

	public static void abrir(int tipo) {
		Minecraft.getInstance().setScreen(new TelaPainel(tipo));
	}

	private void bloco(String titulo, String texto, int largura) {
		if (titulo != null) {
			linhas.add(Component.literal(titulo).withStyle(ChatFormatting.BOLD).getVisualOrderText());
			cores.add(0xFFFFE9A8);
		}
		for (FormattedCharSequence l : this.font.split(Component.literal(texto), largura)) {
			linhas.add(l);
			cores.add(0xFFFFFFFF);
		}
		linhas.add(FormattedCharSequence.EMPTY);
		cores.add(0);
	}

	@Override
	protected void init() {
		linhas.clear();
		cores.clear();
		int largura = Math.min(360, this.width - 30);
		if (tipo == PacotesUmbral2.PAINEL_DIARIO) {
			for (String s : TextosVale.CUIDADO)
				bloco(null, s, largura);
			if (!ConfigUmbral2Cliente.ocultarVale()) {
				bloco("Registro de estudo: Vale dos Suicidas", "", largura);
				for (String[] b : TextosVale.PAINEL)
					bloco(b[0], b[1], largura);
			}
		} else {
			for (String[] b : tipo == PacotesUmbral2.PAINEL_COLONIA ? TextosVale.PAINEL_COLONIA : TextosVale.PAINEL)
				bloco(b[0], b[1], largura);
			bloco(TextosVale.CUIDADO_TITULO, TextosVale.CVV_CURTO, largura);
		}
		this.addRenderableWidget(Button.builder(Component.literal("Fechar"), b -> this.onClose()).bounds(this.width / 2 - 50, this.height - 26, 100, 20).build());
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		int max = Math.max(0, linhas.size() * 10 - (this.height - 70));
		rolagem = (int) Math.clamp(rolagem - dy * 20, 0, max);
		return true;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		g.centeredText(this.font, this.title, this.width / 2, 12, 0xFF9CFFB0);
		int y = 32 - rolagem;
		int limite = this.height - 34;
		for (int i = 0; i < linhas.size(); i++) {
			if (y >= 28 && y < limite && cores.get(i) != 0)
				g.text(this.font, linhas.get(i), (this.width - Math.min(360, this.width - 30)) / 2, y, cores.get(i), true);
			y += 10;
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
