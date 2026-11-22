package net.mcreator.modespiritismominecraft.espiritismo.narrativa.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Mapa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.PacotesNarrativa;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela do Mapa dos Caminhos (só cliente): pontos conhecidos (recebidos do servidor) numa área com o norte para cima,
 * a posição do jogador (ao vivo) e uma lista clicável à direita — clicar num ponto pede ao servidor para marcá-lo como
 * objetivo (a seta do HUD). A escala se ajusta para caber tudo, inclusive o jogador.
 */
public class TelaMapa extends Screen {
	private static final int BRANCO = 0xFFFFFFFF, CINZA = 0xFFAAAAAA, OURO = 0xFFFFD86B;

	private final String tituloMapa;
	private final List<Mapa.Ponto> pontos;
	private int pagina;
	private int px, py, pw, ph, mx, my, mw, mh;

	public TelaMapa(String titulo, List<Mapa.Ponto> pontos) {
		super(Component.literal(titulo));
		this.tituloMapa = titulo;
		this.pontos = pontos;
	}

	public static void abrir(String titulo, List<Mapa.Ponto> pontos) {
		Minecraft.getInstance().setScreen(new TelaMapa(titulo, pontos));
	}

	@Override
	protected void init() {
		pw = Math.min(width - 16, 440);
		ph = Math.min(height - 16, 250);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		int lw = 150;
		mx = px + 6;
		my = py + 20;
		mw = pw - lw - 16;
		mh = ph - 40;
		int lx = px + pw - lw - 5, ly = py + 20;
		int porPagina = Math.max(1, (ph - 60) / 17);
		int paginas = Math.max(1, (pontos.size() + porPagina - 1) / porPagina);
		pagina = Math.min(pagina, paginas - 1);
		for (int k = 0; k < porPagina; k++) {
			int i = pagina * porPagina + k;
			if (i >= pontos.size())
				break;
			Mapa.Ponto pt = pontos.get(i);
			addRenderableWidget(Button.builder(Component.literal((i + 1) + ". " + pt.nome()), b -> {
				ClientPacketDistributor.sendToServer(new PacotesNarrativa.Acao(PacotesNarrativa.MAPA_OBJETIVO, "", pt.pos()));
				onClose();
			}).bounds(lx, ly + k * 17, lw, 16).build());
		}
		if (paginas > 1) {
			Button ant = addRenderableWidget(Button.builder(Component.literal("◀"), b -> {
				pagina--;
				rebuildWidgets();
			}).bounds(lx, py + ph - 21, 24, 16).build());
			ant.active = pagina > 0;
			Button prox = addRenderableWidget(Button.builder(Component.literal("▶"), b -> {
				pagina++;
				rebuildWidgets();
			}).bounds(lx + lw - 24, py + ph - 21, 24, 16).build());
			prox.active = pagina < paginas - 1;
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
		super.extractBackground(g, mouseX, mouseY, a);
		g.fill(px, py, px + pw, py + ph, 0xE0181410);
		g.outline(px, py, pw, ph, 0xFF8B6A3E);
		g.fill(mx, my, mx + mw, my + mh, 0xFFE2D4AE); // papel
		g.outline(mx, my, mw, mh, 0xFF8B6A3E);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		g.text(font, tituloMapa, px + 6, py + 6, OURO);
		var jogador = Minecraft.getInstance().player;
		if (jogador == null)
			return;
		// Limites: todos os pontos + o jogador (se não estiver absurdamente longe).
		List<int[]> xs = new ArrayList<>();
		for (Mapa.Ponto pt : pontos) {
			BlockPos b = pt.bloco();
			xs.add(new int[]{b.getX(), b.getZ()});
		}
		int jx = jogador.getBlockX(), jz = jogador.getBlockZ();
		int minX = jx, maxX = jx, minZ = jz, maxZ = jz;
		for (int[] p : xs) {
			minX = Math.min(minX, p[0]);
			maxX = Math.max(maxX, p[0]);
			minZ = Math.min(minZ, p[1]);
			maxZ = Math.max(maxZ, p[1]);
		}
		int margem = 14;
		double escala = Math.min((mw - 2.0 * margem) / Math.max(16, maxX - minX), (mh - 2.0 * margem) / Math.max(16, maxZ - minZ));
		double cx = (minX + maxX) / 2.0, cz = (minZ + maxZ) / 2.0;
		int ox = mx + mw / 2, oz = my + mh / 2;
		g.enableScissor(mx + 1, my + 1, mx + mw - 1, my + mh - 1);
		for (int i = 0; i < pontos.size(); i++) {
			Mapa.Ponto pt = pontos.get(i);
			BlockPos b = pt.bloco();
			int sx = ox + (int) Math.round((b.getX() - cx) * escala), sz = oz + (int) Math.round((b.getZ() - cz) * escala);
			int cor = Mapa.CORES[Math.floorMod(pt.tipo(), Mapa.CORES.length)];
			g.fill(sx - 3, sz - 3, sx + 3, sz + 3, 0xFF3A2A18);
			g.fill(sx - 2, sz - 2, sx + 2, sz + 2, cor);
			g.text(font, String.valueOf(i + 1), sx + 4, sz - 4, 0xFF3A2A18, false);
		}
		int sx = ox + (int) Math.round((jx - cx) * escala), sz = oz + (int) Math.round((jz - cz) * escala);
		g.fill(sx - 1, sz - 5, sx + 1, sz + 5, 0xFFC02020);
		g.fill(sx - 5, sz - 1, sx + 5, sz + 1, 0xFFC02020);
		g.text(font, "você", sx + 6, sz + 3, 0xFFC02020, false);
		g.text(font, "N ▲", mx + 4, my + 4, 0xFF3A2A18, false);
		g.disableScissor();
		String rodape = pontos.isEmpty() ? "Nenhum lugar conhecido aqui ainda. Explore: o mapa anota o que você encontra."
				: "Clique num nome para marcar o objetivo (seta no canto da tela). Escala: 1 px ≈ " + Math.max(1, (int) Math.round(1 / escala)) + " blocos.";
		g.text(font, font.plainSubstrByWidth(rodape, mw + 150), mx, my + mh + 6, pontos.isEmpty() ? BRANCO : CINZA);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
