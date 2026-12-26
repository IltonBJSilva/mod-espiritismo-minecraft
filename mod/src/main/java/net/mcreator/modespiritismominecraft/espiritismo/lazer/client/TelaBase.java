package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.PacotesLazer;

import java.util.ArrayList;
import java.util.List;

/** Moldura, botões e textos comuns às telas do lazer, no estilo das lojas. */
abstract class TelaBase extends Screen {
	static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A;

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private final List<Area> areas = new ArrayList<>();
	private final int querW, querH;
	int px, py, pw, ph, mx, my;

	TelaBase(String titulo, int w, int h) {
		super(Component.literal(titulo));
		querW = w;
		querH = h;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, querW);
		ph = Math.min(height - 12, querH);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	abstract void desenhar(GuiGraphicsExtractor g);

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		this.mx = mx;
		this.my = my;
		areas.clear();
		desenhar(g);
		super.extractRenderState(g, mx, my, a);
	}

	static int escura(int cor, float k) {
		return Mth.clamp((int) ((cor >> 16 & 255) * k), 0, 255) << 16 | Mth.clamp((int) ((cor >> 8 & 255) * k), 0, 255) << 8 | Mth.clamp((int) ((cor & 255) * k), 0, 255);
	}

	void moldura(GuiGraphicsExtractor g, String titulo, int cor) {
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF000000 | escura(cor, 0.7F), 0xFF000000 | escura(cor, 0.42F));
		g.fill(px, py + 22, px + pw, py + 24, 0xFF000000 | cor);
		g.outline(px, py, pw, ph, 0xFF000000 | escura(cor, 0.85F));
		g.text(font, titulo, px + 9, py + 7, 0xFFFFFFFF, true);
	}

	void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String texto, int cor, boolean ligado, Runnable fazer) {
		boolean em = ligado && dentro(x, y, w, h);
		g.fill(x, y, x + w, y + h, !ligado ? 0xFF262C3A : em ? 0xFF000000 | escura(cor, 1.35F) : 0xFF000000 | cor);
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x50FFFFFF);
		g.text(font, texto, x + (w - font.width(texto)) / 2, y + (h - 8) / 2 + 1, ligado ? 0xFFFFFFFF : 0xFF7A8294);
		if (ligado)
			areas.add(new Area(x, y, w, h, fazer));
	}

	void area(int x, int y, int w, int h, Runnable fazer) {
		areas.add(new Area(x, y, w, h, fazer));
	}

	boolean dentro(int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	/** Texto quebrado na largura; devolve o y seguinte. */
	int paragrafo(GuiGraphicsExtractor g, String t, int x, int y, int w, int cor) {
		for (var l : font.split(Component.literal(t), w)) {
			g.text(font, l, x, y, cor, false);
			y += 10;
		}
		return y;
	}

	void meio(GuiGraphicsExtractor g, String t, int cx, int y, int cor) {
		g.text(font, t, cx - font.width(t) / 2, y, cor, true);
	}

	static void item(GuiGraphicsExtractor g, ItemStack i, int cx, int cy, float k) {
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(k, k);
		g.fakeItem(i, -8, -8);
		g.pose().popMatrix();
	}

	void barra(GuiGraphicsExtractor g, int x, int y, int w, String nome, int valor, int cor) {
		g.text(font, nome, x, y, CLARO, false);
		g.fill(x, y + 11, x + w, y + 17, 0x80000000);
		g.fillGradient(x, y + 11, x + w * Mth.clamp(valor, 0, 100) / 100, y + 17, 0xFF000000 | escura(cor, 1.2F), 0xFF000000 | cor);
		g.outline(x, y + 11, w, 6, 0x40FFFFFF);
	}

	static void pedir(String acao, int n, String texto) {
		ClientPacketDistributor.sendToServer(new PacotesLazer.Pedido(acao, n, texto));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (Area a : List.copyOf(areas))
			if (e.x() >= a.x && e.x() < a.x + a.w && e.y() >= a.y && e.y() < a.y + a.h) {
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.4F));
				a.fazer.run();
				return true;
			}
		return super.mouseClicked(e, duplo);
	}
}
