package net.mcreator.modespiritismominecraft.espiritismo.oficios.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/** Mostra uma página montada pelo servidor: balcão largo de dois cartões por linha, celular em pé, ou jornal em papel. */
public class TelaFolha extends Screen {
	private static final int BALCAO = 0, CELULAR = 1, JORNAL = 2, APLICATIVOS = 3;
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC;

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private CompoundTag d;
	private final List<Area> areas = new ArrayList<>();
	private int estilo, rolagem, sobra, px, py, pw, ph, mx, my, topo, base;

	private TelaFolha(CompoundTag d) {
		super(Component.literal(d.getStringOr("titulo", "")));
		por(d);
	}

	private void por(CompoundTag n) {
		if (d == null || !n.getStringOr("titulo", "").equals(d.getStringOr("titulo", "")))
			rolagem = 0;
		d = n;
		estilo = n.getIntOr("estilo", 0);
	}

	static void abrir(CompoundTag d) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof TelaFolha t)
			t.por(d);
		else if (mc.player != null)
			mc.setScreen(new TelaFolha(d));
	}

	/** Para o robô: rola a página. */
	public static void rolar(int n) {
		if (Minecraft.getInstance().screen instanceof TelaFolha t)
			t.rolagem = n;
	}

	private boolean telefone() {
		return estilo == CELULAR || estilo == APLICATIVOS;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		this.mx = mx;
		this.my = my;
		areas.clear();
		pw = Math.min(width - 12, estilo == BALCAO ? 430 : estilo == JORNAL ? 330 : 168);
		ph = Math.min(height - 10, telefone() ? 268 : 244);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		int cor = d.getIntOr("cor", 0x3E5C9A);
		String ti = d.getStringOr("titulo", ""), sub = d.getStringOr("sub", "");
		if (telefone()) {
			g.fill(px - 5, py - 3, px + pw + 5, py + ph + 3, 0xFF0B0E16);
			g.outline(px - 5, py - 3, pw + 10, ph + 6, 0xFF6C7488);
			g.fillGradient(px, py + 7, px + pw, py + ph - 14, 0xFF000000 | escura(cor, 0.5F), 0xFF0C1222);
			g.fill(px + pw / 2 - 14, py + 2, px + pw / 2 + 14, py + 4, 0xFF39404F);
			long h = minecraft.level == null ? 0 : Math.floorMod(minecraft.level.getOverworldClockTime() + 6000, 24000L);
			g.text(font, String.format("%02d:%02d", h / 1000, h % 1000 * 60 / 1000), px + 5, py + 10, CLARO);
			g.fill(px + pw - 20, py + 11, px + pw - 7, py + 17, 0xFF8FD98A);
			g.outline(px + pw - 21, py + 10, 16, 8, CLARO);
			boolean em = em(px + pw / 2 - 20, py + ph - 12, 40, 12);
			g.fill(px + pw / 2 - 15, py + ph - 8, px + pw / 2 + 15, py + ph - 5, em ? 0xFFFFFFFF : 0xFF8A93A8);
			areas.add(new Area(px + pw / 2 - 20, py + ph - 12, 40, 12, estilo == APLICATIVOS ? this::onClose : () -> ClienteOficios.pedir("celular", "inicio", 0)));
			if (estilo == APLICATIVOS) {
				aplicativos(g, sub);
				return;
			}
			g.fill(px, py + 21, px + pw, py + 45, 0xFF000000 | escura(cor, 0.75F));
			botao(g, px + 4, py + 25, 15, 15, "<", 0xFF000000 | escura(cor, 0.45F), () -> ClienteOficios.pedir("celular", "inicio", 0));
			g.text(font, ti, px + 24, py + 24, 0xFFFFFFFF, true);
			g.text(font, font.plainSubstrByWidth(sub, pw - 28), px + 24, py + 34, 0xFFDDE3EE);
			topo = py + 48;
			base = py + ph - 16;
		} else if (estilo == JORNAL) {
			g.fill(px + 3, py + 3, px + pw + 3, py + ph + 3, 0x70000000);
			g.fillGradient(px, py, px + pw, py + ph, 0xFFF1EAD6, 0xFFDFD5BB);
			g.pose().pushMatrix();
			g.pose().translate(px + pw / 2F, py + 9);
			g.pose().scale(2, 2);
			g.text(font, ti, -font.width(ti) / 2, 0, 0xFF2A2620, false);
			g.pose().popMatrix();
			g.fill(px + 10, py + 29, px + pw - 10, py + 30, 0xFF2A2620);
			g.text(font, sub, px + (pw - font.width(sub)) / 2, py + 33, 0xFF6A6152, false);
			g.fill(px + 10, py + 43, px + pw - 10, py + 44, 0xFF2A2620);
			topo = py + 48;
			base = py + ph - 6;
		} else {
			g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
			g.fillGradient(px, py, px + pw, py + 22, 0xFF000000 | escura(cor, 0.8F), 0xFF000000 | escura(cor, 0.5F));
			for (int x = 0; x < pw; x += 16)
				g.fill(px + x, py + 22, px + Math.min(pw, x + 8), py + 26, 0xFF000000 | cor);
			g.outline(px, py, pw, ph, 0xFF000000 | cor);
			g.text(font, ti, px + 9, py + 7, 0xFFFFFFFF, true);
			g.text(font, sub, px + pw - 10 - font.width(sub), py + 7, OURO, true);
			topo = py + 30;
			base = py + ph - 6;
		}
		g.enableScissor(px, topo, px + pw, base);
		int y = topo - rolagem;
		boolean papel = estilo == JORNAL;
		String texto = d.getStringOr("texto", "");
		if (!texto.isEmpty()) {
			for (FormattedCharSequence s : font.split(Component.literal(texto), pw - 18)) {
				g.text(font, s, px + 9, y + 2, papel ? 0xFF3A342B : CLARO, !papel);
				y += 11;
			}
			y += 5;
		}
		ListTag v = d.getListOrEmpty("cartoes");
		int col = estilo == BALCAO && v.size() > 1 ? 2 : 1, w = (pw - 12 - (col - 1) * 6) / col;
		for (int i = 0; i < v.size(); i += col) {
			int alt = 0;
			for (int k = 0; k < col && i + k < v.size(); k++)
				alt = Math.max(alt, altura(v.getCompoundOrEmpty(i + k), w));
			for (int k = 0; k < col && i + k < v.size(); k++)
				cartao(g, v.getCompoundOrEmpty(i + k), px + 6 + k * (w + 6), y, w, alt, cor);
			y += alt + 4;
		}
		g.disableScissor();
		sobra = Math.max(0, y + rolagem - topo - (base - topo));
		rolagem = Mth.clamp(rolagem, 0, sobra);
		if (sobra > 0) {
			int trilho = base - topo, t = Math.max(12, trilho * trilho / (trilho + sobra)), o = topo + (trilho - t) * rolagem / sobra;
			g.fill(px + pw - 3, o, px + pw - 1, o + t, papel ? 0xFF8A7F69 : 0xFF8A93A8);
		}
	}

	private void aplicativos(GuiGraphicsExtractor g, String saldo) {
		ListTag v = d.getListOrEmpty("cartoes");
		int c = pw / 3, l = Math.min(56, (ph - 56) / 4);
		int[] cores = {0x4E9A7A, 0x5C86D6, 0xE0B030, 0xC9A23F, 0x5FA3A0, 0x4F7FB8, 0x5BA867, 0x7C6FC4, 0x8A8FA0, 0xD0574A};
		g.text(font, saldo, px + (pw - font.width(saldo)) / 2, py + 23, OURO, true);
		for (int i = 0; i < v.size(); i++) {
			CompoundTag a = v.getCompoundOrEmpty(i);
			int x = px + i % 3 * c + (i == 9 ? c : 0) + c / 2, y = py + 36 + i / 3 * l;
			boolean em = em(x - 17, y, 34, 34);
			g.fillGradient(x - 16, y, x + 16, y + 32, 0xFF000000 | escura(cores[i % cores.length], em ? 1.25F : 1), 0xFF000000 | escura(cores[i % cores.length], em ? 0.95F : 0.7F));
			g.outline(x - 16, y, 32, 32, em ? 0xFFFFFFFF : 0x50FFFFFF);
			ClienteOficios.item(g, a.getStringOr("item", ""), x, y + 16, 1.4F);
			String n = a.getStringOr("titulo", "");
			g.text(font, n, x - font.width(n) / 2, y + 35, CLARO, true);
			areas.add(new Area(x - 17, y, 34, 34, acao(a, 0)));
		}
	}

	private static Runnable acao(CompoundTag c, int k) {
		return () -> ClienteOficios.pedir(c.getStringOr("a" + k, ""), c.getStringOr("q" + k, ""), c.getIntOr("n" + k, 0));
	}

	private List<FormattedCharSequence> linhas(CompoundTag c, int w) {
		return font.split(Component.literal(c.getStringOr("texto", "")), w - (c.getStringOr("item", "").isEmpty() ? 14 : 38));
	}

	private int altura(CompoundTag c, int w) {
		return 18 + linhas(c, w).size() * 10 + (c.contains("barra") ? 9 : 0) + (c.contains("b0") ? 18 : 0) + 2;
	}

	private void cartao(GuiGraphicsExtractor g, CompoundTag c, int x, int y, int w, int alt, int cor) {
		boolean papel = estilo == JORNAL, icone = !c.getStringOr("item", "").isEmpty();
		if (!papel) {
			g.fill(x, y, x + w, y + alt, 0xB0202C4A);
			g.fill(x, y, x + 2, y + alt, 0xFF000000 | cor);
		} else
			g.fill(x + 6, y + alt, x + w - 6, y + alt + 1, 0x50000000);
		int tx = x + (icone ? 32 : 8);
		if (icone)
			ClienteOficios.item(g, c.getStringOr("item", ""), x + 17, y + 17, 1.4F);
		g.text(font, font.plainSubstrByWidth(c.getStringOr("titulo", ""), w - (tx - x) - 4), tx, y + 5, papel ? 0xFF8A3B2A : OURO, !papel);
		int ly = y + 16;
		for (FormattedCharSequence s : linhas(c, w)) {
			g.text(font, s, tx, ly, papel ? 0xFF2A2620 : 0xFFE6EAF2, false);
			ly += 10;
		}
		if (c.contains("barra")) {
			int b = Mth.clamp(c.getIntOr("barra", 0), 0, 100), larg = x + w - 8 - tx;
			g.fill(tx, ly + 1, tx + larg, ly + 6, 0xFF101728);
			g.fill(tx, ly + 1, tx + larg * b / 100, ly + 6, 0xFF8FD98A);
		}
		int bx = x + w - 6;
		for (int k = 1; k >= 0; k--)
			if (c.contains("b" + k)) {
				String n = c.getStringOr("b" + k, "");
				int bw = font.width(n) + 12;
				bx -= bw;
				if (y + alt - 18 >= topo - 4 && y + alt - 4 <= base + 4)
					botao(g, bx, y + alt - 18, bw, 15, n, 0xFF000000 | escura(cor, 0.7F), acao(c, k));
				bx -= 4;
			}
	}

	private boolean em(int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String texto, int cor, Runnable fazer) {
		boolean em = em(x, y, w, h);
		g.fill(x, y, x + w, y + h, em ? 0xFF000000 | escura(cor, 1.4F) : cor);
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x60FFFFFF);
		g.text(font, texto, x + (w - font.width(texto)) / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF, true);
		areas.add(new Area(x, y, w, h, fazer));
	}

	private static int escura(int c, float f) {
		return Math.min(255, (int) ((c >> 16 & 255) * f)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * f)) << 8 | Math.min(255, (int) ((c & 255) * f));
	}

	// ================================================================ Entrada

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (Area a : areas)
			if (e.x() >= a.x && e.x() < a.x + a.w && e.y() >= a.y && e.y() < a.y + a.h) {
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.4F));
				a.fazer.run();
				return true;
			}
		return super.mouseClicked(e, duplo);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		rolagem = Mth.clamp(rolagem - (int) (dy * 24), 0, sobra);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (minecraft.options.keyInventory.matches(e) || telefone() && ClienteOficios.CELULAR.matches(e)) {
			onClose();
			return true;
		}
		return super.keyPressed(e);
	}
}
