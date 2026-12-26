package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Base das telas da rua (Oficina, painel do veículo, ponto de ônibus, metrô e rodoviária), no mesmo estilo das lojas. */
public abstract class TelaRua extends Screen {
	public static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A, VERMELHO = 0xFFE8826B;

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private final List<Area> areas = new ArrayList<>();
	private final int larguraMax, alturaMax;
	protected final int cor;
	protected int px, py, pw, ph, mx, my;
	protected float parcial;

	protected TelaRua(String titulo, int cor, int largura, int altura) {
		super(Component.literal(titulo));
		this.cor = cor;
		larguraMax = largura;
		alturaMax = altura;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, larguraMax);
		ph = Math.min(height - 12, alturaMax);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	protected abstract void conteudo(GuiGraphicsExtractor g);

	/** Texto no canto direito do cabeçalho. */
	protected String canto() {
		return "";
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		this.mx = mx;
		this.my = my;
		parcial = a;
		areas.clear();
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF000000 | tom(cor, 0.62F), 0xFF000000 | tom(cor, 0.38F));
		for (int x = 0; x < pw; x += 16)
			g.fill(px + x, py + 22, px + Math.min(pw, x + 8), py + 25, 0xFF000000 | cor);
		g.outline(px, py, pw, ph, 0xFF000000 | tom(cor, 0.8F));
		g.text(font, title.getString(), px + 9, py + 7, 0xFFFFFFFF, true);
		String s = canto();
		g.text(font, s, px + pw - 10 - font.width(s), py + 7, OURO, true);
		conteudo(g);
	}

	// ================================================================ Peças

	protected void caixa(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fillGradient(x, y, x + w, y + h, 0xFF2A3A5E, 0xFF141D34);
		g.outline(x, y, w, h, 0x50FFFFFF);
	}

	protected boolean em(int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	protected void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String texto, int cor, boolean ligado, Runnable fazer) {
		boolean em = ligado && em(x, y, w, h);
		g.fill(x, y, x + w, y + h, !ligado ? 0xFF262C3A : em ? 0xFF000000 | tom(cor, 1.35F) : 0xFF000000 | cor);
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x50FFFFFF);
		String t = caber(texto, w - 4);
		g.text(font, t, x + (w - font.width(t)) / 2, y + (h - 8) / 2 + 1, ligado ? 0xFFFFFFFF : 0xFF7A8294);
		if (ligado)
			areas.add(new Area(x, y, w, h, fazer));
	}

	/** Área clicável sem desenho próprio. */
	protected void area(int x, int y, int w, int h, Runnable fazer) {
		areas.add(new Area(x, y, w, h, fazer));
	}

	/** Barra de 0 a 1 com o nome em cima. */
	protected void barra(GuiGraphicsExtractor g, int x, int y, int w, String nome, String valor, float v, int cor) {
		g.text(font, nome, x, y, CLARO);
		g.text(font, valor, x + w - font.width(valor), y, SUAVE);
		g.fill(x, y + 10, x + w, y + 15, 0xFF0A0F1C);
		g.fill(x + 1, y + 11, x + 1 + Math.round((w - 2) * Math.clamp(v, 0F, 1F)), y + 14, 0xFF000000 | cor);
	}

	protected void meio(GuiGraphicsExtractor g, String t, int cx, int y, int cor) {
		g.text(font, t, cx - font.width(t) / 2, y, cor);
	}

	protected String caber(String t, int w) {
		return font.width(t) <= w ? t : font.plainSubstrByWidth(t, w - font.width("…")) + "…";
	}

	protected static void item(GuiGraphicsExtractor g, ItemStack i, int cx, int cy, float k) {
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(k, k);
		g.fakeItem(i, -8, -8);
		g.pose().popMatrix();
	}

	public static int tom(int c, float f) {
		return Math.min(255, (int) ((c >> 16 & 255) * f)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * f)) << 8 | Math.min(255, (int) ((c & 255) * f));
	}

	// ================================================================ Entrada

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (int i = areas.size() - 1; i >= 0; i--) {
			Area a = areas.get(i);
			if (e.x() >= a.x && e.x() < a.x + a.w && e.y() >= a.y && e.y() < a.y + a.h) {
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.4F));
				a.fazer.run();
				return true;
			}
		}
		return super.mouseClicked(e, duplo);
	}

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
		if (minecraft.options.keyInventory.matches(e)) {
			onClose();
			return true;
		}
		return super.keyPressed(e);
	}
}
