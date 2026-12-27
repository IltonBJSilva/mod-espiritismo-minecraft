package net.mcreator.modespiritismominecraft.espiritismo.narrativa.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Diario;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.PacotesNarrativa;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela do Diário de Jornada (só cliente). As páginas chegam prontas do servidor ({@link Diario#montar}); aqui só se
 * mostra: lista de páginas à esquerda, texto rolável à direita. Na página de reflexões há uma caixa para escrever; na do
 * mentor, um botão para pedir orientação. As ações vão ao servidor, que devolve o diário atualizado.
 */
public class TelaDiario extends Screen {
	private static final int BRANCO = 0xFFFFFFFF, CINZA = 0xFFAAAAAA, OURO = 0xFFFFD86B, AZUL = 0xFF8FD3FF, VERDE = 0xFF7FD67F;

	private final List<Diario.Pagina> paginas;
	private int pagina;
	private int rolagem;
	private String rascunho = "";

	private record Linha(FormattedCharSequence seq, int cor) {
	}

	private final List<Linha> linhas = new ArrayList<>();
	private int px, py, pw, ph, tx, ty, tw, th;

	public TelaDiario(int pagina, List<Diario.Pagina> paginas) {
		super(Component.literal("Diário de Jornada"));
		this.paginas = paginas;
		this.pagina = Math.max(0, Math.min(pagina, paginas.size() - 1));
	}

	public static void abrir(int pagina, List<Diario.Pagina> paginas) {
		if (paginas.isEmpty())
			return;
		Minecraft mc = Minecraft.getInstance();
		TelaDiario nova = new TelaDiario(pagina, paginas);
		if (mc.screen instanceof TelaDiario antiga && antiga.pagina == nova.pagina)
			nova.rolagem = antiga.rolagem;
		mc.setScreen(nova);
	}

	private void enviar(int tipo, String texto, long n) {
		ClientPacketDistributor.sendToServer(new PacotesNarrativa.Acao(tipo, texto, n));
	}

	private Button botao(String texto, int x, int y, int w, Button.OnPress acao) {
		return addRenderableWidget(Button.builder(Component.literal(texto), acao).bounds(x, y, w, 16).build());
	}

	@Override
	protected void init() {
		pw = Math.min(width - 16, 440);
		ph = Math.min(height - 16, 250);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		int lw = 104;
		for (int i = 0; i < paginas.size(); i++) {
			int idx = i;
			Button b = botao(paginas.get(i).titulo(), px + 5, py + 20 + i * 18, lw, x -> {
				pagina = idx;
				rolagem = 0;
				rebuildWidgets();
			});
			b.active = i != pagina;
		}
		Diario.Pagina p = paginas.get(pagina);
		boolean reflexoes = p.titulo().equals(Diario.REFLEXOES), mentor = p.titulo().equals(Diario.MENTOR);
		tx = px + lw + 10;
		ty = py + 20;
		tw = pw - lw - 15;
		th = ph - 26 - (reflexoes || mentor ? 20 : 0);
		linhas.clear();
		for (String s : p.linhas())
			par(s);
		rolagem = Math.min(rolagem, maxRolagem());
		int by = py + ph - 21;
		if (reflexoes) {
			EditBox caixa = new EditBox(font, tx, by, tw - 150, 16, Component.literal("Reflexão"));
			caixa.setMaxLength(DadosNarrativa.MAX_TEXTO);
			caixa.setHint(Component.literal("Escreva uma reflexão ou objetivo"));
			caixa.setValue(rascunho);
			caixa.setResponder(s -> rascunho = s);
			addRenderableWidget(caixa);
			botao("Guardar", tx + tw - 146, by, 56, b -> {
				if (!rascunho.isBlank()) {
					enviar(PacotesNarrativa.REFLEXAO, rascunho, 0);
					rascunho = "";
				}
			});
			Button apagar = botao("Apagar a última", tx + tw - 88, by, 88, b -> enviar(PacotesNarrativa.APAGAR_REFLEXAO, "", contarReflexoes() - 1));
			apagar.active = contarReflexoes() > 0;
		} else if (mentor)
			botao(net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade.emEspirito(minecraft.player) ? "Pedir orientação ao mentor" : "Parar e refletir", tx, by, 170, b -> enviar(PacotesNarrativa.MENTOR, "", 0));
	}

	private int contarReflexoes() {
		int n = 0;
		for (String s : paginas.get(pagina).linhas())
			if (!s.isEmpty() && Character.isDigit(s.charAt(0)))
				n++;
		return n;
	}

	/** Linha com marcador no primeiro caractere: # título, ~ nota, + destaque, &gt; azul. */
	private void par(String texto) {
		if (texto == null || texto.isEmpty())
			return;
		int cor = BRANCO;
		char c = texto.charAt(0);
		if (c == '#' || c == '~' || c == '+' || c == '>') {
			texto = texto.substring(1);
			cor = c == '#' ? OURO : c == '~' ? CINZA : c == '+' ? VERDE : AZUL;
			if (c == '#' && !linhas.isEmpty())
				linhas.add(new Linha(FormattedCharSequence.EMPTY, BRANCO));
		}
		for (FormattedCharSequence s : font.split(FormattedText.of(texto), tw - 8))
			linhas.add(new Linha(s, cor));
	}

	private int linhasVisiveis() {
		return Math.max(1, (th - 4) / 10);
	}

	private int maxRolagem() {
		return Math.max(0, linhas.size() - linhasVisiveis());
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (x >= tx && x <= tx + tw && y >= ty && y <= ty + th) {
			rolagem = Math.max(0, Math.min(maxRolagem(), rolagem - (int) Math.signum(scrollY) * 3));
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
		super.extractBackground(g, mouseX, mouseY, a);
		g.fill(px, py, px + pw, py + ph, 0xE0141820);
		g.outline(px, py, pw, ph, 0xFF6A86A8);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		g.text(font, "Diário de Jornada — " + paginas.get(pagina).titulo(), px + 6, py + 6, OURO);
		g.fill(tx, ty, tx + tw, ty + th, 0x40000000);
		g.enableScissor(tx, ty, tx + tw, ty + th);
		int y = ty + 3;
		for (int i = rolagem; i < linhas.size() && y < ty + th; i++, y += 10)
			g.text(font, linhas.get(i).seq(), tx + 4, y, linhas.get(i).cor());
		g.disableScissor();
		if (maxRolagem() > 0) {
			int barra = Math.max(10, th * linhasVisiveis() / linhas.size());
			int pos = ty + (th - barra) * rolagem / maxRolagem();
			g.fill(tx + tw - 3, pos, tx + tw - 1, pos + barra, 0xFF6A86A8);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
