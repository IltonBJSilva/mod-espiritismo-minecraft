package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Onibus;
import net.mcreator.modespiritismominecraft.espiritismo.transito.OnibusEntity;

/** Quadro do ponto: próximas partidas e os pontos da linha; clicar num deles marca onde descer. */
public final class TelaPonto extends TelaRua {
	private static final int LINHA = 0x2E9E8F;
	private final Onibus.Quadro q;
	private int destino;

	private TelaPonto(Onibus.Quadro q) {
		super("Linha Circular · " + q.cidade(), LINHA, 400, 214);
		this.q = q;
		destino = q.destino();
	}

	public static void receber(Onibus.Quadro q) {
		Minecraft.getInstance().setScreen(new TelaPonto(q));
	}

	@Override
	protected String canto() {
		return Carteira.nome(Carteira.saldo(minecraft.player));
	}

	private static String relogio(long ticks) {
		long s = Math.max(0, ticks / 20);
		return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g) {
		int x = px + 8, y = py + 32, w = 128, h = ph - 40;
		caixa(g, x, y, w, h);
		long falta = Math.floorMod(q.partida() - minecraft.level.getGameTime() - 1, (long) Onibus.INTERVALO);
		meio(g, "Próxima partida", x + w / 2, y + 10, SUAVE);
		String t = relogio(falta);
		g.pose().pushMatrix();
		g.pose().translate(x + w / 2F, y + 24);
		g.pose().scale(3F, 3F);
		g.text(font, t, -font.width(t) / 2, 0, OURO, true);
		g.pose().popMatrix();
		meio(g, "depois: " + relogio(falta + Onibus.INTERVALO) + "  ·  " + relogio(falta + 2 * Onibus.INTERVALO), x + w / 2, y + 56, SUAVE);
		g.fill(x + 12, y + 74, x + w - 12, y + 75, 0x40FFFFFF);
		meio(g, "Passagem: " + Carteira.nome(OnibusEntity.TARIFA), x + w / 2, y + 84, CLARO);
		meio(g, "Sem dinheiro, é grátis.", x + w / 2, y + 96, VERDE);
		meio(g, "Clique no ônibus parado", x + w / 2, y + h - 30, SUAVE);
		meio(g, "para embarcar.", x + w / 2, y + h - 19, SUAVE);
		// Pontos, a partir deste, na ordem em que o ônibus passa.
		int lx = x + w + 8, lw = px + pw - 8 - lx, n = q.pontos().size(), passo = Math.min(24, (h - 12) / n);
		caixa(g, lx, y, lw, h);
		g.text(font, "Onde você quer descer?", lx + 10, y + 6, CLARO);
		int y0 = y + 20;
		passo = Math.min(passo, (h - 22) / n);
		g.fill(lx + 15, y0 + passo / 2, lx + 18, y0 + passo * (n - 1) + passo / 2, 0xFF000000 | LINHA);
		for (int i = 0; i < n; i++) {
			int k = (q.aqui() + i) % n, ly = y0 + i * passo, cy = ly + passo / 2;
			boolean em = i > 0 && em(lx + 4, ly, lw - 8, passo), eu = k == destino;
			if (em || eu)
				g.fill(lx + 4, ly, lx + lw - 4, ly + passo, eu ? 0x602E9E8F : 0x30FFFFFF);
			g.fill(lx + 12, cy - 4, lx + 21, cy + 5, 0xFFFFFFFF);
			g.fill(lx + 14, cy - 2, lx + 19, cy + 3, i == 0 ? 0xFFE0382E : 0xFF000000 | LINHA);
			g.text(font, caber(q.pontos().get(k), lw - 34), lx + 27, cy - 3, i == 0 ? OURO : CLARO);
			if (i > 0)
				area(lx + 4, ly, lw - 8, passo, () -> {
					destino = eu ? -1 : k;
					ClientPacketDistributor.sendToServer(new Onibus.Descer(destino));
				});
		}
	}
}
