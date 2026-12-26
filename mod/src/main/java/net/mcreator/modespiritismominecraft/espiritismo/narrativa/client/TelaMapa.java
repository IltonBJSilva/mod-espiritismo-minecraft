package net.mcreator.modespiritismominecraft.espiritismo.narrativa.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Mapa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.PacotesNarrativa;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Mapa dos Caminhos (só cliente): papel antigo com rosa dos ventos, ícone e nome de cada lugar, e uma lista por distância. Arraste
 * para mover, use a roda para aproximar e clique num lugar (no mapa ou na lista) para marcá-lo como objetivo.
 */
public class TelaMapa extends Screen {
	private static final int TINTA = 0xFF4A3420, TINTA_FRACA = 0x304A3420, OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VOCE = 0xFFB3261E;
	private static final String[] SETAS = {"↓", "↙", "←", "↖", "↑", "↗", "→", "↘"};
	/** Desenhos 9x9 por tipo de lugar: # = tinta, o = cor do tipo. */
	private static final String[][] ICONES = {
			{"....#....", "...#o#...", "..#ooo#..", ".#ooooo#.", "#########", ".#o#o#o#.", ".#o#o#o#.", ".#o#o#o#.", "#########"}, // ministério
			{"#########", "#ooooooo#", "#o##o##o#", "#ooooooo#", "#o##o##o#", "#ooooooo#", "#oo###oo#", "#oo#o#oo#", "#########"}, // serviço
			{".#######.", "#ooooooo#", "#oo###oo#", "#o#...#o#", "#o#...#o#", "#o#...#o#", "#o#...#o#", "#o#...#o#", "###...###"}, // portão
			{"...###...", "...#o#...", "####o#...", "#oo#o####", "#oo#o#oo#", "#oo#o#oo#", "#oo#o#oo#", "#oo#o#oo#", "#########"}, // cidade
			{"...###...", "..#ooo#..", "..#ooo#..", "...###...", "..#ooo#..", ".#ooooo#.", ".#ooooo#.", ".#ooooo#.", ".#######."}, // pessoa
			{"....#....", "...#o#...", "..#ooo#..", ".#ooooo#.", "#########", ".#ooooo#.", ".#o###o#.", ".#o#o#o#.", ".#######."}, // centro
			{"....#....", "...#o#...", "...#o#...", "####o####", ".#ooooo#.", "..#ooo#..", ".#oo#oo#.", ".#o#.#o#.", ".##...##."}, // especial
			{"..#...#..", ".#o#.#o#.", "#ooo#ooo#", "#ooooooo#", "#ooooooo#", ".#ooooo#.", "..#ooo#..", "...#o#...", "....#...."} // socorro
	};

	private final List<Mapa.Ponto> pontos;
	private int px, py, pw, ph, mx, my, mw, mh, lx, lw, rolagem;
	private double escala = -1, cx, cz;
	private double minima;
	private boolean arrastou;

	public TelaMapa(String titulo, List<Mapa.Ponto> pontos) {
		super(Component.literal(titulo));
		this.pontos = new ArrayList<>(pontos);
	}

	public static void abrir(String titulo, List<Mapa.Ponto> pontos) {
		Minecraft.getInstance().setScreen(new TelaMapa(titulo, pontos));
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 620);
		ph = Math.min(height - 12, 360);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		lw = Mth.clamp(pw / 3, 130, 190);
		mx = px + 8;
		my = py + 24;
		mw = pw - lw - 22;
		mh = ph - 44;
		lx = mx + mw + 6;
		var j = minecraft.player;
		if (j == null)
			return;
		pontos.sort(Comparator.comparingDouble(p -> distancia(p)));
		double x0 = j.getX(), x1 = x0, z0 = j.getZ(), z1 = z0;
		for (Mapa.Ponto p : pontos) {
			x0 = Math.min(x0, p.bloco().getX());
			x1 = Math.max(x1, p.bloco().getX());
			z0 = Math.min(z0, p.bloco().getZ());
			z1 = Math.max(z1, p.bloco().getZ());
		}
		minima = Math.min((mw - 70.0) / Math.max(48, x1 - x0), (mh - 50.0) / Math.max(48, z1 - z0));
		if (escala < 0) {
			escala = minima;
			cx = (x0 + x1) / 2;
			cz = (z0 + z1) / 2;
		}
	}

	private double distancia(Mapa.Ponto p) {
		return Math.hypot(p.bloco().getX() - minecraft.player.getX(), p.bloco().getZ() - minecraft.player.getZ());
	}

	private int tela(double v, double centro, int meio) {
		return meio + (int) Math.round((v - centro) * escala);
	}

	private int naTelaX(double x) {
		return tela(x, cx, mx + mw / 2);
	}

	private int naTelaZ(double z) {
		return tela(z, cz, my + mh / 2);
	}

	/** Lugar sob o mouse, no mapa ou na lista, ou -1. */
	private int sob(double x, double y) {
		if (x >= lx && x < lx + lw && y >= my && y < my + mh) {
			int i = (int) (y - my + rolagem) / 24;
			return i < pontos.size() ? i : -1;
		}
		if (x >= mx && x < mx + mw && y >= my && y < my + mh)
			for (int i = 0; i < pontos.size(); i++)
				if (Math.abs(naTelaX(pontos.get(i).bloco().getX()) - x) <= 7 && Math.abs(naTelaZ(pontos.get(i).bloco().getZ()) - y) <= 7)
					return i;
		return -1;
	}

	// ================================================================ Desenho

	private static void icone(GuiGraphicsExtractor g, int tipo, int x, int y) {
		String[] d = ICONES[Math.floorMod(tipo, ICONES.length)];
		int cor = Mapa.CORES[Math.floorMod(tipo, Mapa.CORES.length)];
		for (int j = 0; j < 9; j++)
			for (int i = 0; i < 9; i++)
				if (d[j].charAt(i) != '.')
					g.fill(x + i, y + j, x + i + 1, y + j + 1, d[j].charAt(i) == '#' ? TINTA : cor);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int a, int b, float t) {
		super.extractBackground(g, a, b, t);
		g.fillGradient(px, py, px + pw, py + ph, 0xF0182542, 0xF80C1428);
		g.outline(px, py, pw, ph, 0xA0F0D48A);
	}

	private void papel(GuiGraphicsExtractor g) {
		g.fillGradient(mx, my, mx + mw, my + mh, 0xFFEFE2BE, 0xFFDDC898);
		// Manchas e fibras do papel, sempre nos mesmos lugares.
		for (int i = 0; i < 90; i++) {
			long s = i * 0x9E3779B97F4A7C15L;
			int x = mx + (int) Math.floorMod(s >> 20, (long) mw), y = my + (int) Math.floorMod(s >> 40, (long) mh), w = 2 + (int) Math.floorMod(s >> 8, 9L);
			g.fill(x, y, Math.min(mx + mw, x + w), y + 1, 0x18805828);
		}
		for (int i = 0; i < 7; i++) { // bordas queimadas
			int c = (7 - i) * 6 << 24 | 0x6B4418;
			g.outline(mx + i, my + i, mw - 2 * i, mh - 2 * i, c);
		}
		// Quadriculado que acompanha o terreno.
		double passo = 64;
		while (passo * escala < 34)
			passo *= 2;
		for (double x = Math.floor((cx - mw / 2.0 / escala) / passo) * passo; naTelaX(x) < mx + mw; x += passo)
			if (naTelaX(x) > mx)
				g.fill(naTelaX(x), my, naTelaX(x) + 1, my + mh, TINTA_FRACA);
		for (double z = Math.floor((cz - mh / 2.0 / escala) / passo) * passo; naTelaZ(z) < my + mh; z += passo)
			if (naTelaZ(z) > my)
				g.fill(mx, naTelaZ(z), mx + mw, naTelaZ(z) + 1, TINTA_FRACA);
		// Régua: um lado do quadriculado.
		int l = (int) Math.round(passo * escala), rx = mx + 10, ry = my + mh - 12;
		g.fill(rx, ry, rx + l, ry + 2, TINTA);
		g.fill(rx, ry - 2, rx + 1, ry + 4, TINTA);
		g.fill(rx + l - 1, ry - 2, rx + l, ry + 4, TINTA);
		g.text(font, (int) passo + " blocos", rx + l + 4, ry - 3, TINTA, false);
	}

	private void rosa(GuiGraphicsExtractor g, int x, int y) {
		for (int i = 0; i < 13; i++) {
			int w = i * 3 / 13;
			g.fill(x - w, y - 14 + i, x, y - 13 + i, VOCE);
			g.fill(x, y - 14 + i, x + w + 1, y - 13 + i, TINTA);
			g.fill(x - w, y + 13 - i, x + w + 1, y + 14 - i, TINTA);
			g.fill(x - 14 + i, y - w, x - 13 + i, y + w + 1, TINTA);
			g.fill(x + 13 - i, y - w, x + 14 - i, y + w + 1, TINTA);
		}
		g.text(font, "N", x - 2, y - 24, TINTA, false);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int a, int b, float t) {
		var j = minecraft.player;
		if (j == null)
			return;
		g.text(font, title, px + 10, py + 9, OURO);
		int foco = sob(a, b);
		g.enableScissor(mx, my, mx + mw, my + mh);
		papel(g);
		rosa(g, mx + mw - 24, my + 32);
		int vx = naTelaX(j.getX()), vz = naTelaZ(j.getZ());
		if (foco >= 0) { // caminho pontilhado até o lugar apontado
			int fx = naTelaX(pontos.get(foco).bloco().getX()), fz = naTelaZ(pontos.get(foco).bloco().getZ()), n = (int) Math.hypot(fx - vx, fz - vz) / 6;
			for (int i = 1; i < n; i++)
				g.fill(vx + (fx - vx) * i / n, vz + (fz - vz) * i / n, vx + (fx - vx) * i / n + 2, vz + (fz - vz) * i / n + 2, VOCE);
		}
		List<int[]> usados = new ArrayList<>();
		for (Mapa.Ponto p : pontos)
			usados.add(new int[]{naTelaX(p.bloco().getX()) - 6, naTelaZ(p.bloco().getZ()) - 6, 12, 12});
		for (int k = -1; k < pontos.size(); k++) { // o apontado tem preferência de espaço para o nome
			int i = k < 0 ? foco : k;
			if (i < 0 || k >= 0 && k == foco)
				continue;
			nome(g, pontos.get(i), i == foco, usados);
		}
		for (int i = 0; i < pontos.size(); i++) {
			BlockPos p = pontos.get(i).bloco();
			int x = naTelaX(p.getX()), z = naTelaZ(p.getZ());
			if (i == foco)
				g.outline(x - 7, z - 7, 14, 14, VOCE);
			icone(g, pontos.get(i).tipo(), x - 4, z - 4);
		}
		// Você: seta na direção do olhar.
		g.pose().pushMatrix();
		g.pose().translate(vx, vz);
		g.pose().rotate((float) Math.toRadians(j.getYRot() + 180));
		for (int i = 0; i < 9; i++) {
			g.fill(-i / 2 - 1, i - 6, i / 2 + 2, i - 5, 0xFFFFFFFF);
			if (i > 0 && i < 8)
				g.fill(-i / 2, i - 6, i / 2 + 1, i - 5, VOCE);
		}
		g.pose().popMatrix();
		g.disableScissor();
		g.outline(mx, my, mw, mh, 0xFF8B6A3E);

		// Lista
		rolagem = Mth.clamp(rolagem, 0, Math.max(0, pontos.size() * 24 - mh));
		g.enableScissor(lx, my, lx + lw, my + mh);
		for (int i = 0; i < pontos.size(); i++) {
			Mapa.Ponto p = pontos.get(i);
			int y = my + i * 24 - rolagem;
			if (y > my + mh || y < my - 24)
				continue;
			g.fillGradient(lx, y, lx + lw, y + 22, i == foco ? 0xFF2A3C60 : 0xC0141E36, i == foco ? 0xFF1C2A48 : 0xC00E1628);
			g.fill(lx, y, lx + 2, y + 22, Mapa.CORES[Math.floorMod(p.tipo(), Mapa.CORES.length)]);
			g.fill(lx + 6, y + 4, lx + 20, y + 18, 0xFFE2D4AE);
			icone(g, p.tipo(), lx + 9, y + 7);
			g.text(font, curto(p.nome(), lw - 30), lx + 25, y + 2, i == foco ? OURO : CLARO);
			double dx = p.bloco().getX() - j.getX(), dz = p.bloco().getZ() - j.getZ();
			int s = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45), 8);
			g.text(font, SETAS[s] + " " + Math.round(distancia(p)) + " blocos", lx + 25, y + 12, SUAVE);
		}
		g.disableScissor();
		g.text(font, curto(pontos.isEmpty() ? "Nenhum lugar conhecido ainda. Explore: o mapa anota o que você encontra." : "Clique num lugar para marcar o objetivo. Arraste para mover; use a roda para aproximar.", pw - 18), mx,
				py + ph - 14, SUAVE);
		if (foco >= 0 && a >= lx && font.width(pontos.get(foco).nome()) > lw - 30)
			g.setTooltipForNextFrame(Component.literal(pontos.get(foco).nome()), a, b);
	}

	private String curto(String s, int w) {
		return font.width(s) <= w ? s : font.plainSubstrByWidth(s, w - font.width("…")) + "…";
	}

	/** Escreve o nome onde couber (direita, esquerda, embaixo ou em cima); sem espaço, fica só o ícone. */
	private void nome(GuiGraphicsExtractor g, Mapa.Ponto p, boolean forte, List<int[]> usados) {
		String s = p.nome().replaceAll(" \\(.*\\)$", "");
		int w = font.width(s), x = naTelaX(p.bloco().getX()), z = naTelaZ(p.bloco().getZ());
		for (int[] o : new int[][]{{x + 8, z - 4}, {x - 8 - w, z - 4}, {x - w / 2, z + 8}, {x - w / 2, z - 16}}) {
			boolean cabe = o[0] > mx + 3 && o[0] + w < mx + mw - 3 && o[1] > my + 3 && o[1] + 9 < my + mh - 3;
			for (int[] u : usados)
				cabe &= o[0] + w < u[0] || o[0] > u[0] + u[2] || o[1] + 9 < u[1] || o[1] > u[1] + u[3];
			if (cabe) {
				usados.add(new int[]{o[0] - 1, o[1] - 1, w + 2, 10});
				g.fill(o[0] - 1, o[1] - 1, o[0] + w + 1, o[1] + 9, 0x90EFE2BE);
				g.text(font, s, o[0], o[1], forte ? VOCE : TINTA, false);
				return;
			}
		}
	}

	// ================================================================ Mouse

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		arrastou = false;
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
		if (e.x() < lx) {
			arrastou |= Math.abs(dx) + Math.abs(dy) > 0.5;
			cx -= dx / escala;
			cz -= dy / escala;
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent e) {
		int i = arrastou ? -1 : sob(e.x(), e.y());
		if (i >= 0) {
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1F));
			ClientPacketDistributor.sendToServer(new PacotesNarrativa.Acao(PacotesNarrativa.MAPA_OBJETIVO, "", pontos.get(i).pos()));
			onClose();
		}
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		if (x >= lx)
			rolagem -= (int) (dy * 24);
		else {
			// Aproxima no ponto em que está o mouse.
			double wx = cx + (x - mx - mw / 2.0) / escala, wz = cz + (y - my - mh / 2.0) / escala;
			escala = Mth.clamp(escala * Math.pow(1.25, dy), minima * 0.7, Math.max(minima * 0.7, 4));
			cx = wx - (x - mx - mw / 2.0) / escala;
			cz = wz - (y - my - mh / 2.0) / escala;
		}
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
