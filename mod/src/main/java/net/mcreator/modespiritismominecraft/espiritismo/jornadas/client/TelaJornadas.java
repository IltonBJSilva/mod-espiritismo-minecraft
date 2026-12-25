package net.mcreator.modespiritismominecraft.espiritismo.jornadas.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Central;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.PacotesJornadas;

import java.util.ArrayList;
import java.util.List;

/** Tela da Central de Jornadas: capítulos em cima, missões à esquerda e o detalhe da escolhida à direita. */
public class TelaJornadas extends Screen {
	private static final int BRANCO = 0xFFFFFFFF, CINZA = 0xFFAAAAAA, OURO = 0xFFFFD86B, AZUL = 0xFF9FE3FF, VERDE = 0xFF8FE08F;

	private final PacotesJornadas.Abrir dados;
	private final List<String> capitulos = new ArrayList<>();
	private int capitulo, pagina;
	private Central.Item escolhida;
	private int px, py, pw, ph, lw;

	public TelaJornadas(PacotesJornadas.Abrir dados) {
		super(Component.literal("Jornadas"));
		this.dados = dados;
		for (Central.Item i : dados.itens()) {
			if (!capitulos.contains(i.capitulo()))
				capitulos.add(i.capitulo());
			if (i.id().equals(dados.seguindo()))
				escolhida = i;
		}
		// Abre no que o jogador está seguindo; senão, no primeiro capítulo com algo a fazer.
		if (escolhida == null)
			escolhida = dados.itens().stream().filter(i -> i.estado() == Missoes.DISPONIVEL).findFirst().orElse(dados.itens().isEmpty() ? null : dados.itens().get(0));
		if (escolhida != null)
			capitulo = capitulos.indexOf(escolhida.capitulo());
	}

	public static void abrir(PacotesJornadas.Abrir dados) {
		Minecraft.getInstance().setScreen(new TelaJornadas(dados));
	}

	private List<Central.Item> doCapitulo() {
		return dados.itens().stream().filter(i -> !capitulos.isEmpty() && i.capitulo().equals(capitulos.get(capitulo))).toList();
	}

	private static String sinal(Central.Item i) {
		return i.estado() == Missoes.CONCLUIDA ? "✔ " : i.estado() == Missoes.BLOQUEADA ? "✖ " : "○ ";
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 440);
		ph = Math.min(height - 12, 250);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		lw = Math.min(160, pw * 2 / 5);
		if (capitulos.isEmpty())
			return;
		addRenderableWidget(Button.builder(Component.literal("◀"), b -> trocar(-1)).bounds(px + 6, py + 20, 18, 16).build());
		addRenderableWidget(Button.builder(Component.literal("▶"), b -> trocar(1)).bounds(px + pw - 24, py + 20, 18, 16).build());

		List<Central.Item> lista = doCapitulo();
		int topo = py + 42, porPagina = Math.max(1, (ph - 90) / 17), paginas = (lista.size() + porPagina - 1) / porPagina;
		pagina = Math.clamp(pagina, 0, Math.max(0, paginas - 1));
		for (int k = 0; k < porPagina && pagina * porPagina + k < lista.size(); k++) {
			Central.Item i = lista.get(pagina * porPagina + k);
			Button b = addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(sinal(i) + i.titulo(), lw - 8)), x -> {
				escolhida = i;
				rebuildWidgets();
			}).bounds(px + 6, topo + k * 17, lw, 16).build());
			b.active = i != escolhida;
		}
		if (paginas > 1) {
			int y = topo + porPagina * 17 + 1;
			Button a = addRenderableWidget(Button.builder(Component.literal("▲"), b -> folhear(-1)).bounds(px + 6, y, 24, 14).build());
			a.active = pagina > 0;
			Button d = addRenderableWidget(Button.builder(Component.literal("▼"), b -> folhear(1)).bounds(px + 34, y, 24, 14).build());
			d.active = pagina < paginas - 1;
		}

		int dx = px + lw + 14, dw = pw - lw - 20, yb = py + ph - 42;
		if (escolhida != null) {
			boolean segue = escolhida.id().equals(dados.seguindo());
			Button s = addRenderableWidget(Button.builder(Component.literal(segue ? "Deixar de seguir" : "Seguir"), b -> {
				ClienteJornadas.pedir(segue ? Central.PARAR : Central.SEGUIR, escolhida.id());
				onClose();
			}).bounds(dx, yb, dw / 2 - 2, 16).build());
			s.active = segue || escolhida.estado() == Missoes.DISPONIVEL;
			addRenderableWidget(Button.builder(Component.literal("Estudar o tema"), b -> ClienteJornadas.pedir(Central.ESTUDAR, escolhida.id())).bounds(dx + dw / 2 + 2, yb, dw / 2 - 2, 16).build());
		}
		int bw = (pw - 28) / 5, by = py + ph - 21;
		String[] nomes = {"Guia", "Mapa", "Diário", "Biblioteca", "Fechar"};
		int[] acoes = {Central.GUIA, Central.MAPA, Central.DIARIO, Central.BIBLIOTECA, -1};
		for (int k = 0; k < 5; k++) {
			int acao = acoes[k];
			addRenderableWidget(Button.builder(Component.literal(nomes[k]), b -> {
				if (acao < 0)
					onClose();
				else
					ClienteJornadas.pedir(acao, "");
			}).bounds(px + 6 + k * (bw + 4), by, bw, 16).build());
		}
	}

	private void trocar(int d) {
		capitulo = Math.floorMod(capitulo + d, capitulos.size());
		pagina = 0;
		List<Central.Item> l = doCapitulo();
		escolhida = l.stream().filter(i -> i.estado() == Missoes.DISPONIVEL).findFirst().orElse(l.get(0));
		rebuildWidgets();
	}

	private void folhear(int d) {
		pagina += d;
		rebuildWidgets();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
		super.extractBackground(g, mouseX, mouseY, a);
		g.fill(px, py, px + pw, py + ph, 0xE0181410);
		g.outline(px, py, pw, ph, 0xFF8B6A3E);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		long feitas = dados.itens().stream().filter(i -> i.estado() == Missoes.CONCLUIDA).count();
		g.text(font, "Jornadas", px + 6, py + 6, OURO);
		String total = "Missões " + feitas + "/" + dados.itens().size() + " · Lugares " + dados.lugares() + "/" + dados.totalLugares();
		g.text(font, total, px + pw - 6 - font.width(total), py + 6, CINZA);
		if (capitulos.isEmpty() || escolhida == null)
			return;
		List<Central.Item> lista = doCapitulo();
		long f = lista.stream().filter(i -> i.estado() == Missoes.CONCLUIDA).count();
		g.centeredText(font, capitulos.get(capitulo) + " (" + f + "/" + lista.size() + ")", px + pw / 2, py + 24, OURO);

		int x = px + lw + 14, w = pw - lw - 20, y = py + 44, fim = py + ph - 46;
		y = bloco(g, escolhida.titulo(), x, y, w, fim, OURO);
		if (!escolhida.lugar().isEmpty())
			y = bloco(g, "Onde: " + escolhida.lugar(), x, y, w, fim, BRANCO);
		y = bloco(g, escolhida.objetivo(), x, y + 2, w, fim, BRANCO);
		if (escolhida.estado() != Missoes.CONCLUIDA)
			y = bloco(g, escolhida.chegar(), x, y + 2, w, fim, CINZA);
		y = bloco(g, "Aprenda: " + escolhida.aprende(), x, y + 2, w, fim, escolhida.estado() == Missoes.CONCLUIDA ? VERDE : AZUL);
		bloco(g, escolhida.referencia(), x, y + 2, w, fim, CINZA);
	}

	private int bloco(GuiGraphicsExtractor g, String s, int x, int y, int w, int fim, int cor) {
		for (FormattedCharSequence l : font.split(Component.literal(s), w)) {
			if (y + 9 > fim)
				return y;
			g.text(font, l, x, y, cor, false);
			y += 10;
		}
		return y;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
