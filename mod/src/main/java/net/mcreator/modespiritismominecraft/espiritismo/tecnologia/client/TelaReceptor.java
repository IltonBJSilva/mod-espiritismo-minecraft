package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Agenda;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Noticias;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia;

/** O receptor de imagens: canais da colônia, das vizinhas, dos Postos e da Terra. */
public class TelaReceptor extends TelaAparelho {
	private int canal;
	private float troca = seg();

	TelaReceptor(Pacotes.Mostrar m) {
		super(m, 0x7FD8C8);
	}

	/** Para as gravações. */
	public static void demonstrar(int canal) {
		if (net.minecraft.client.Minecraft.getInstance().screen instanceof TelaReceptor t)
			t.ir(canal);
	}

	private void ir(int c) {
		canal = Math.floorMod(c, Noticias.quantos());
		troca = seg();
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		long dia = d.getLongOr("dia", 0);
		int hora = d.getIntOr("relogio", 0), apelo = Noticias.apelo(dia);
		boolean prece = hora >= 12000 && hora <= 13200, orou = d.getBooleanOr("orou", false);
		Noticias.Canal n = Noticias.canal(canal);
		int cw = Math.min(126, w * 32 / 100);
		for (int i = 0; i < Noticias.quantos(); i++) {
			int yy = y + i * 24, k = i;
			cartao(g, x, yy, cw, 22, i == canal);
			g.fill(x + 3, yy + 3, x + 6, yy + 19, 0xFF000000 | Noticias.canal(i).cor());
			g.text(font, font.plainSubstrByWidth(Noticias.canal(i).nome(), cw - (i == apelo && !orou ? 25 : 12)), x + 10, yy + 7, i == canal ? CLARO : SUAVE);
			if (i == apelo && !orou) // pedido de prece esperando
				imagem(g, "halo", x + cw - 15, yy + 4, 14, 14, alfa(0xFFE08A, .7F + .3F * Mth.sin(seg() * 4)));
			area(x, yy, cw, 22, () -> ir(k));
		}
		int tx = x + cw + 10, tw = x + w - tx, th = Math.min(tw * 9 / 16, h - 62);
		int iw = th * 16 / 9, ix = tx + (tw - iw) / 2;
		imagem(g, "halo", ix - 30, y - 20, iw + 60, th + 40, alfa(n.cor(), .35F));
		g.fill(ix, y, ix + iw, y + th, 0xFF081020);
		float a = Math.min(1, Math.abs(seg() - troca) / .5F);
		if (canal == 0 && prece) {
			int k = (int) (th * (.86F + .05F * Mth.sin(seg() * 2)));
			imagem(g, "coracao", ix + (iw - k) / 2, y + (th - k) / 2, k, k, alfa(0xFFFFFF, a));
		} else
			imagem(g, "cena_" + n.cena(), ix, y, iw, th, alfa(0xFFFFFF, a));
		int faixa = y + (int) ((seg() * .22F % 1) * th);
		g.fillGradient(ix, Math.max(y, faixa - 8), ix + iw, faixa, 0x00FFFFFF, 0x28FFFFFF);
		g.outline(ix - 1, y - 1, iw + 2, th + 2, OURO);
		g.fill(ix, y + th - 13, ix + iw, y + th, 0xA0081020);
		g.text(font, n.nome(), ix + 5, y + th - 11, CLARO);
		g.text(font, Agenda.hora(hora), ix + iw - 5 - font.width(Agenda.hora(hora)), y + th - 11, OURO);
		int yy = y + th + 7;
		if (canal == 0) {
			yy = texto(g, "Agora: " + d.getStringOr("agora", ""), tx, yy, tw, CLARO);
			String depois = d.getStringOr("depois", "");
			if (!depois.isEmpty())
				texto(g, "Depois: " + depois, tx, yy, tw, SUAVE);
		} else
			texto(g, Noticias.texto(canal, dia), tx, yy, tw, CLARO);
		if (canal == apelo)
			botao(g, tx + tw - 124, y + h - 18, 124, 17, orou ? "Prece enviada hoje" : "Responder com uma prece", !orou, () -> pedir(Tecnologia.APELO, "", canal));
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		ir(canal - (int) Math.signum(dy));
		return true;
	}
}
