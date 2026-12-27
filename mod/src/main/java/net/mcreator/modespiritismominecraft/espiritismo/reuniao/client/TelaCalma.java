package net.mcreator.modespiritismominecraft.espiritismo.reuniao.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

import net.mcreator.modespiritismominecraft.espiritismo.reuniao.PacotesReuniao;

import java.util.ArrayList;
import java.util.List;

/** Peças comuns às telas da reunião: cores, botões e áreas de clique. */
abstract class TelaCalma extends Screen {
	static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A, LARANJA = 0xFFE8A06B;

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private final List<Area> areas = new ArrayList<>();
	int mx, my;

	TelaCalma(String titulo) {
		super(Component.literal(titulo));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	abstract void desenhar(GuiGraphicsExtractor g);

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		this.mx = mx;
		this.my = my;
		areas.clear();
		desenhar(g);
	}

	void soMeusCliques() {
		areas.clear();
	}

	void area(int x, int y, int w, int h, Runnable fazer) {
		areas.add(new Area(x, y, w, h, fazer));
	}

	boolean dentro(int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	static int cor(int c, float k) {
		return 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k));
	}

	void painel(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
		g.fillGradient(x, y, x + w, y + h, 0xF01A2440, 0xF60C1222);
		g.outline(x, y, w, h, cor(c, 0.8F));
	}

	void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String t, int c, boolean ligado, Runnable fazer) {
		boolean em = ligado && dentro(x, y, w, h);
		g.fill(x, y, x + w, y + h, !ligado ? 0xFF262C3A : cor(c, em ? 1.35F : 1F));
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x50FFFFFF);
		g.text(font, t, x + (w - font.width(t)) / 2, y + (h - 8) / 2 + 1, ligado ? 0xFFFFFFFF : 0xFF8A93A6);
		if (ligado)
			area(x, y, w, h, fazer);
	}

	/** Texto quebrado na largura; devolve o y seguinte. */
	int paragrafo(GuiGraphicsExtractor g, String t, int x, int y, int w, int c) {
		for (FormattedCharSequence l : font.split(Component.literal(t), w)) {
			g.text(font, l, x, y, c, false);
			y += 10;
		}
		return y;
	}

	int altura(String t, int w) {
		return font.split(Component.literal(t), w).size() * 10;
	}

	static List<String> textos(CompoundTag t, String chave) {
		ListTag l = t.getListOrEmpty(chave);
		List<String> r = new ArrayList<>();
		for (int i = 0; i < l.size(); i++)
			r.add(l.getStringOr(i, ""));
		return r;
	}

	static void pedir(String acao, int passo, int valor, String texto) {
		ClientPacketDistributor.sendToServer(new PacotesReuniao.Pedido(acao, passo, valor, texto));
	}

	void clique() {
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.35F));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (Area a : List.copyOf(areas))
			if (e.x() >= a.x && e.x() < a.x + a.w && e.y() >= a.y && e.y() < a.y + a.h) {
				clique();
				a.fazer.run();
				return true;
			}
		return super.mouseClicked(e, duplo);
	}
}
