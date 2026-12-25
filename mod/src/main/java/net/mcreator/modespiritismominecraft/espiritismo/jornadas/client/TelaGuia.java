package net.mcreator.modespiritismominecraft.espiritismo.jornadas.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Central;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Guia;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.PacotesJornadas;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Livro de Missões: capítulos à esquerda e a página, com rolagem e passos clicáveis, à direita. */
public class TelaGuia extends Screen {
	private static final int TINTA = 0xFF3A2A1C, FRACO = 0xFF7A6248, TITULO = 0xFF8A4B1E, FEITO = 0xFF3F7A3A, LINK = 0xFF1F5E8C;
	private static final Pattern TECLA = Pattern.compile("\\{k:(\\w+)}");

	/** Uma linha já quebrada na largura da página. */
	private record Pronta(FormattedCharSequence texto, int recuo, int cor, String marca, String missao, int altura) {
	}

	private final PacotesJornadas.AbrirGuia dados;
	private final List<Pronta> prontas = new ArrayList<>();
	private int pagina, rolagem, total;
	private int px, py, pw, ph, lw;

	public TelaGuia(PacotesJornadas.AbrirGuia dados) {
		super(Component.literal("Livro de Missões"));
		this.dados = dados;
		this.pagina = Math.clamp(dados.pagina(), 0, dados.paginas().size() - 1);
	}

	public static void abrir(PacotesJornadas.AbrirGuia dados) {
		if (dados.paginas().isEmpty())
			return;
		Minecraft.getInstance().setScreen(new TelaGuia(dados));
		net.mcreator.modespiritismominecraft.espiritismo.som.client.ClienteSom.livroAbrir();
	}

	/** Troca {k:prece} pelo nome da tecla que o jogador configurou. */
	static String teclas(String s) {
		return TECLA.matcher(s).replaceAll(m -> Matcher.quoteReplacement("[" + nomeDaTecla("key.mod_espiritismo_minecraft." + m.group(1)) + "]"));
	}

	private static String nomeDaTecla(String id) {
		for (KeyMapping k : Minecraft.getInstance().options.keyMappings)
			if (k.getName().equals(id))
				return k.getTranslatedKeyMessage().getString();
		return "?";
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 430);
		ph = Math.min(height - 12, 240);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		lw = Math.min(118, pw / 3);
		int n = dados.paginas().size(), passo = Math.min(19, (ph - 34) / n);
		for (int i = 0; i < n; i++) {
			int k = i;
			Button b = addRenderableWidget(Button.builder(Component.literal(font.plainSubstrByWidth(dados.paginas().get(i).titulo(), lw - 8)), x -> {
				pagina = k;
				rolagem = 0;
				rebuildWidgets();
			}).bounds(px + 6, py + 6 + i * passo, lw, passo - 2).build(BotaoCapitulo::new));
			b.active = i != pagina;
		}
		int bw = (pw - 20) / 3, by = py + ph - 22;
		addRenderableWidget(Button.builder(Component.literal("Todas as missões"), b -> ClienteJornadas.pedir(Central.ABRIR, "")).bounds(px + 6, by, bw, 16).build());
		addRenderableWidget(Button.builder(Component.literal("Mapa"), b -> ClienteJornadas.pedir(Central.MAPA, "")).bounds(px + 10 + bw, by, bw, 16).build());
		addRenderableWidget(Button.builder(Component.literal("Fechar"), b -> onClose()).bounds(px + 14 + bw * 2, by, bw, 16).build());
		montar();
	}

	/** Capítulo: em vez do clique de botão, o som de virar a página. */
	private static final class BotaoCapitulo extends Button.Plain {
		BotaoCapitulo(Button.Builder b) {
			super(b);
		}

		@Override
		public void playDownSound(net.minecraft.client.sounds.SoundManager som) {
			net.mcreator.modespiritismominecraft.espiritismo.som.client.ClienteSom.livroPagina();
		}
	}

	private int x() {
		return px + lw + 18;
	}

	private int topo() {
		return py + 24;
	}

	private int altura() {
		return ph - 52;
	}

	private void montar() {
		prontas.clear();
		total = 0;
		int w = pw - lw - 34;
		for (Guia.Linha l : dados.paginas().get(pagina).linhas()) {
			boolean passo = l.tipo() == Guia.PASSO || l.tipo() == Guia.FEITO;
			int recuo = passo ? 12 : 0;
			int cor = l.tipo() == Guia.TITULO ? TITULO : l.tipo() == Guia.DICA ? FRACO : l.tipo() == Guia.FEITO ? FEITO : l.missao().isEmpty() ? TINTA : LINK;
			String marca = l.tipo() == Guia.FEITO ? "✔" : passo ? "○" : "";
			List<FormattedCharSequence> partes = font.split(Component.literal(teclas(l.texto())), w - recuo);
			for (int i = 0; i < partes.size(); i++) {
				boolean fim = i == partes.size() - 1;
				Pronta q = new Pronta(partes.get(i), recuo, cor, i == 0 ? marca : "", l.missao(), 10 + (fim ? 3 : 0));
				prontas.add(q);
				total += q.altura();
			}
		}
		rolagem = Math.clamp(rolagem, 0, Math.max(0, total - altura()));
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double dx, double dy) {
		rolagem = Math.clamp(rolagem - (int) (dy * 20), 0, Math.max(0, total - altura()));
		return true;
	}

	private Pronta sob(double mx, double my) {
		if (mx < x() || mx > px + pw - 12 || my < topo() || my > topo() + altura())
			return null;
		int y = topo() - rolagem;
		for (Pronta q : prontas) {
			if (my >= y && my < y + q.altura())
				return q;
			y += q.altura();
		}
		return null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		if (super.mouseClicked(e, duplo))
			return true;
		Pronta q = sob(e.x(), e.y());
		if (q == null || q.missao().isEmpty())
			return false;
		ClienteJornadas.pedir(Central.SEGUIR, q.missao());
		onClose();
		return true;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractBackground(g, mx, my, a);
		g.fill(px - 3, py - 3, px + pw + 3, py + ph + 3, 0xFF5A3420);
		g.fill(px, py, px + pw, py + ph, 0xFFD9C39A);
		g.fill(px + lw + 11, py + 4, px + pw - 4, py + ph - 26, 0xFFF3E6C8);
		g.fill(px + lw + 9, py + 4, px + lw + 11, py + ph - 26, 0xFFA98A5E);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float parcial) {
		super.extractRenderState(g, mx, my, parcial);
		g.text(font, dados.paginas().get(pagina).titulo(), x(), py + 10, TITULO, false);
		Pronta foco = sob(mx, my);
		g.enableScissor(x() - 2, topo(), px + pw - 6, topo() + altura());
		int y = topo() - rolagem;
		for (Pronta q : prontas) {
			if (y > topo() - 12 && y < topo() + altura()) {
				if (foco != null && !q.missao().isEmpty() && foco.missao().equals(q.missao()))
					g.fill(x() - 2, y - 1, px + pw - 14, y + 10, 0x40C08A40);
				if (!q.marca().isEmpty())
					g.text(font, q.marca(), x(), y, q.cor(), false);
				g.text(font, q.texto(), x() + q.recuo(), y, q.cor(), false);
			}
			y += q.altura();
		}
		g.disableScissor();
		if (total > altura()) {
			int bh = Math.max(12, altura() * altura() / total), by = topo() + (altura() - bh) * rolagem / (total - altura());
			g.fill(px + pw - 10, topo(), px + pw - 8, topo() + altura(), 0x30000000);
			g.fill(px + pw - 10, by, px + pw - 8, by + bh, 0xFF8B6A3E);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
