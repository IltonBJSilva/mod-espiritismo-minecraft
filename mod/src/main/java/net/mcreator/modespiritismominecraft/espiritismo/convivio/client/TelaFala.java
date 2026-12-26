package net.mcreator.modespiritismominecraft.espiritismo.convivio.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;

/**
 * O que um personagem (ou um quadro) responde ao clique: rosto, falas e os botões que antes apareciam no chat. Teclas 1 a 9 ou
 * mouse; a roda sobe e desce quando há muito texto. O jogo não pausa.
 */
public class TelaFala extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4;

	/** Uma mensagem: o texto e os botões que vinham nela. */
	private record Parte(@Nullable Component texto, int cor, List<Botao> botoes) {
	}

	private record Botao(String texto, String comando, @Nullable Component dica) {
	}

	private record Area(int x, int y, int w, int h, Botao botao) {
	}

	private final List<Parte> partes = new ArrayList<>();
	private final List<Area> areas = new ArrayList<>();
	private int entidade;
	private String nome = "";
	private boolean trocar;
	private long ultima;
	private int rolagem, sobra;

	private TelaFala(int entidade) {
		super(Component.empty());
		this.entidade = entidade;
	}

	static void receber(int entidade, Component c) {
		Minecraft mc = Minecraft.getInstance();
		TelaFala t = mc.screen instanceof TelaFala x ? x : new TelaFala(entidade);
		if (t.trocar || t.entidade != entidade) {
			t.partes.clear();
			t.trocar = false;
			t.rolagem = 0;
			t.entidade = entidade;
		}
		t.juntar(c);
		if (mc.screen != t)
			mc.setScreen(t);
	}

	private void juntar(Component c) {
		ultima = Util.getMillis();
		StringBuilder s = new StringBuilder();
		List<Botao> b = new ArrayList<>();
		int[] cor = {-1};
		c.visit((estilo, trecho) -> {
			if (estilo.getClickEvent() instanceof ClickEvent.RunCommand r) {
				String x = trecho.strip();
				if (x.startsWith("[") && x.endsWith("]"))
					x = x.substring(1, x.length() - 1);
				if (!x.isEmpty())
					b.add(new Botao(x, r.command(), estilo.getHoverEvent() instanceof HoverEvent.ShowText h ? h.value() : null));
			} else {
				s.append(trecho);
				if (!trecho.isBlank() && estilo.getColor() != null)
					cor[0] = estilo.getColor().getValue();
			}
			return Optional.empty();
		}, Style.EMPTY);
		String texto = s.toString().strip();
		Entity e = quem();
		String dela = e == null ? "" : e.getName().getString();
		Matcher m = FalasNaTela.FALA.matcher(texto);
		if (m.matches()) {
			nome = m.group(1) != null ? m.group(1) : m.group(2);
			texto = m.group(3);
		} else if (!dela.isEmpty() && texto.startsWith(dela + ": ")) {
			nome = dela;
			texto = texto.substring(dela.length() + 2);
		} else if (nome.isEmpty())
			nome = dela;
		if (e == null && partes.isEmpty() && texto.startsWith("—")) { // título de quadro
			nome = texto.replace("—", "").strip();
			texto = "";
		}
		if (b.size() == 1 && texto.matches("\\[?\\d\\]?")) // resposta numerada: a tecla já mostra o número
			texto = "";
		if (!texto.isEmpty() || !b.isEmpty())
			partes.add(new Parte(texto.isEmpty() ? null : Component.literal(texto), cor[0] < 0 ? CLARO : 0xFF000000 | cor[0], b));
	}

	private @Nullable Entity quem() {
		return entidade < 0 || Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(entidade);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
		g.fillGradient(0, height / 3, width, height, 0x00060C1C, 0xB0060C1C);
	}

	@Override
	public void tick() {
		boolean opcoes = false;
		int letras = 0;
		for (Parte p : partes) {
			opcoes |= !p.botoes.isEmpty();
			letras += p.texto == null ? 0 : p.texto.getString().length();
		}
		Entity e = quem();
		if (entidade >= 0 && (e == null || minecraft.player == null || e.distanceTo(minecraft.player) > 12))
			onClose();
		else if (Util.getMillis() - ultima > (trocar ? 1600 : opcoes ? Long.MAX_VALUE : 3000 + letras * 60L)) // só texto: fecha depois de dar tempo de ler
			onClose();
	}

	// ================================================================ Desenho

	/** Percorre o conteúdo; com {@code g} nulo, só mede. Devolve a altura. */
	private int conteudo(@Nullable GuiGraphicsExtractor g, int x, int topo, int w, int mx, int my) {
		int y = topo, numero = 0;
		for (Parte p : partes) {
			if (p.texto != null) {
				for (FormattedCharSequence l : font.split(p.texto, w)) {
					if (g != null)
						g.text(font, l, x, y, p.cor);
					y += 10;
				}
				y += 3;
			}
			int cx = x, alto = 0;
			for (Botao b : p.botoes) {
				numero++;
				String n = numero < 10 ? numero + ". " : "";
				List<FormattedCharSequence> l = font.split(Component.literal(n + b.texto), w - 12);
				int bw = 0;
				for (FormattedCharSequence s : l)
					bw = Math.max(bw, font.width(s));
				bw += 12;
				int bh = l.size() * 10 + 5;
				if (cx > x && cx + bw > x + w) {
					cx = x;
					y += alto + 3;
					alto = 0;
				}
				if (g != null) {
					boolean em = !trocar && mx >= cx && mx < cx + bw && my >= y && my < y + bh;
					g.fillGradient(cx, y, cx + bw, y + bh, em ? 0xFF2A3C60 : 0xF0141E36, em ? 0xFF1C2A48 : 0xF00E1628);
					g.outline(cx, y, bw, bh, em ? OURO : 0x80F0D48A);
					for (int i = 0; i < l.size(); i++)
						g.text(font, l.get(i), cx + 6, y + 3 + i * 10, trocar ? 0xFF8890A0 : em ? OURO : CLARO);
					areas.add(new Area(cx, y, bw, bh, b));
					if (em && b.dica != null)
						g.setTooltipForNextFrame(b.dica, mx, my);
				}
				cx += bw + 4;
				alto = Math.max(alto, bh);
			}
			if (!p.botoes.isEmpty())
				y += alto + 5;
		}
		return y - topo;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		Entity e = quem();
		int w = Math.min(width - 16, 430), x = (width - w) / 2, retrato = e == null ? 0 : height < 300 ? 48 : 66;
		int tx = x + (retrato == 0 ? 10 : retrato + 14), tw = x + w - tx - 10;
		int total = conteudo(null, tx, 0, tw, 0, 0), alto = Mth.clamp(total + 28, retrato + 14, height * 3 / 4), y = height - alto - 10, visivel = alto - 28;
		sobra = Math.max(0, total - visivel);
		rolagem = Mth.clamp(rolagem, 0, sobra);
		g.fillGradient(x, y, x + w, y + alto, 0xE8182542, 0xF00C1428);
		g.outline(x, y, w, alto, 0xA0F0D48A);
		if (e != null)
			TelaConversa.rosto(g, e, x + 6, y + 7, retrato, Math.min(alto - 14, retrato * 3 / 2), mx, Util.getMillis() - ultima < 2500);
		g.text(font, nome, tx, y + 8, OURO);
		areas.clear();
		g.enableScissor(x + 1, y + 21, x + w - 1, y + alto - 2);
		conteudo(g, tx, y + 23 - rolagem, tw, my >= y + 21 && my < y + alto - 2 ? mx : -1, my);
		g.disableScissor();
		areas.removeIf(r -> r.y + r.h < y + 21 || r.y > y + alto - 2);
		if (sobra > 0) {
			int trilho = visivel - 4, barra = Math.max(12, trilho * visivel / total);
			g.fill(x + w - 5, y + 23, x + w - 3, y + 23 + trilho, 0x50FFFFFF);
			int by = y + 23 + (trilho - barra) * rolagem / sobra;
			g.fill(x + w - 5, by, x + w - 3, by + barra, OURO);
		}
	}

	// ================================================================ Escolha

	private void escolher(Botao b) {
		if (trocar || minecraft.player == null)
			return;
		trocar = true;
		ultima = Util.getMillis();
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.4F));
		FalasNaTela.ouvir(entidade);
		minecraft.player.connection.sendCommand(b.comando.startsWith("/") ? b.comando.substring(1) : b.comando);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (Area r : areas)
			if (e.x() >= r.x && e.x() < r.x + r.w && e.y() >= r.y && e.y() < r.y + r.h) {
				escolher(r.botao);
				return true;
			}
		if (partes.stream().allMatch(p -> p.botoes.isEmpty()))
			onClose();
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		rolagem = Mth.clamp(rolagem - (int) (dy * 20), 0, sobra);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		int n = e.key() - org.lwjgl.glfw.GLFW.GLFW_KEY_1, t = e.key() - org.lwjgl.glfw.GLFW.GLFW_KEY_KP_1, k = n >= 0 && n < 9 ? n : t;
		if (k >= 0 && k < 9) {
			for (Parte p : partes) {
				if (k < p.botoes.size()) {
					escolher(p.botoes.get(k));
					break;
				}
				k -= p.botoes.size();
			}
			return true;
		}
		return super.keyPressed(e);
	}
}
