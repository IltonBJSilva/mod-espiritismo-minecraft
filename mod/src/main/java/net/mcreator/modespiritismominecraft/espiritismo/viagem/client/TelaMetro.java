package net.mcreator.modespiritismominecraft.espiritismo.viagem.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.transito.client.TelaRua;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.Metro;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.TremEntity;

import java.util.List;

/** Mapa da linha, no painel da plataforma: as estações na ordem em que o trem passa e quando chega o próximo. */
public final class TelaMetro extends TelaRua {
	private static final int AZUL = 0x265CA8;
	private final Metro.Mapa m;

	private TelaMetro(Metro.Mapa m) {
		super("Metrô · Linha Azul · " + m.cidade(), AZUL, 420, 196);
		this.m = m;
	}

	public static void receber(Metro.Mapa m) {
		Minecraft.getInstance().setScreen(new TelaMetro(m));
	}

	@Override
	protected String canto() {
		return Carteira.nome(Carteira.saldo(minecraft.player));
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g) {
		int x = px + 8, y = py + 32, w = pw - 16, h = ph - 84, n = m.paradas().size();
		caixa(g, x, y, w, h);
		int x0 = x + w / (2 * n), passo = w / n, cy = y + h / 2 + 4;
		// A linha é circular: volta por baixo.
		int x1 = x0 + passo * (n - 1);
		g.fill(x0, cy - 2, x1, cy + 3, 0xFF000000 | AZUL);
		g.fill(x0 - 12, cy - 2, x0, cy + 3, 0xFF000000 | AZUL);
		g.fill(x1, cy - 2, x1 + 12, cy + 3, 0xFF000000 | AZUL);
		g.fill(x0 - 12, cy - 2, x0 - 7, cy + 24, 0xFF000000 | AZUL);
		g.fill(x1 + 7, cy - 2, x1 + 12, cy + 24, 0xFF000000 | AZUL);
		g.fill(x0 - 12, cy + 19, x1 + 12, cy + 24, 0xFF000000 | AZUL);
		long anda = System.currentTimeMillis() / 40 % 40;
		for (int k = x0 + (int) anda; k < x1 - 4; k += 40) // sentido do trem
			for (int i = 0; i < 3; i++)
				g.fill(k + i, cy - 1 + i, k + i + 1, cy + 2 - i + (i == 2 ? 1 : 0), 0xC0FFFFFF);
		List<Metro.Parada> p = m.paradas();
		for (int i = 0; i < n; i++) {
			Metro.Parada s = p.get(i);
			int cx = x0 + i * passo, r = s.aqui() ? 8 : 6;
			g.fill(cx - r, cy - r + 1, cx + r + 1, cy + r, 0xFF101828);
			g.fill(cx - r + 1, cy - r + 2, cx + r, cy + r - 1, s.fechada() ? 0xFF6A7080 : 0xFFFFFFFF);
			if (s.aqui())
				g.fill(cx - 4, cy - 3, cx + 5, cy + 4, 0xFFE8B83C);
			meio(g, caber(s.nome(), passo - 4), cx, cy - 26, s.aqui() ? OURO : s.fechada() ? SUAVE : CLARO);
			meio(g, s.fechada() ? "fechada" : s.aqui() ? "você está aqui" : s.distancia() + " blocos", cx, cy - 15, s.fechada() ? VERMELHO : SUAVE);
		}
		int by = y + h + 8;
		caixa(g, x, by, w, 36);
		if (!m.suspenso().isEmpty()) {
			g.text(font, "Trens parados", x + 10, by + 8, VERMELHO);
			g.text(font, caber(m.suspenso(), w - 20), x + 10, by + 20, CLARO);
			return;
		}
		long falta = Math.max(0, m.trem() - minecraft.level.getGameTime()) / 20;
		g.text(font, m.trem() == 0 || falta == 0 ? "O trem está nesta estação." : "Próximo trem em " + falta / 60 + ":" + (falta % 60 < 10 ? "0" : "") + falta % 60, x + 10, by + 8, OURO);
		g.text(font, "Clique no trem parado para entrar e Shift para descer.", x + 10, by + 20, SUAVE);
		String t = Carteira.nome(TremEntity.TARIFA), q = "ou grátis";
		g.text(font, t, x + w - 10 - font.width(t), by + 8, CLARO);
		g.text(font, q, x + w - 10 - font.width(q), by + 20, VERDE);
	}
}
