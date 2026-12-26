package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;

/** O painel das horas: quanto se serviu, onde se pode servir hoje e o que a confiança já abriu. */
public class TelaPainel extends TelaAparelho {
	private static final ItemStack[] ICONES = {new ItemStack(Items.BELL), new ItemStack(Items.WHITE_BED), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.SPYGLASS)};

	TelaPainel(Pacotes.Mostrar m) {
		super(m, 0xE8C070);
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		long total = d.getLongOr("horas", 0);
		int lado = Math.min(104, h - 74), cx = x + 8 + lado / 2, cy = y + 6 + lado / 2;
		imagem(g, "halo", cx - lado * 7 / 10, cy - lado * 7 / 10, lado * 14 / 10, lado * 14 / 10, alfa(0xFFE09A, .4F));
		// Vinte e quatro marcas: uma volta completa a cada 24 horas servidas.
		for (int i = 0; i < 24; i++) {
			double a = Math.PI * 2 * i / 24 - Math.PI / 2;
			int px = (int) Math.round(cx + Math.cos(a) * lado * .44), py = (int) Math.round(cy + Math.sin(a) * lado * .44);
			boolean feita = i < total % 24 || total > 0 && total % 24 == 0;
			g.fill(px - 2, py - 2, px + 3, py + 3, feita ? 0xFFFFE08A : 0x50FFFFFF);
		}
		String n = "" + total;
		g.pose().pushMatrix();
		g.pose().translate(cx, cy - 4);
		g.pose().scale(3F, 3F);
		g.text(font, n, -font.width(n) / 2, -5, 0xFFFFF3D0, true);
		g.pose().popMatrix();
		centro(g, total == 1 ? "hora" : "horas", cx, cy + 15, SUAVE);
		int sx = x + lado + 28, sw = x + w - sx;
		g.text(font, "Onde ajudar hoje", sx, y, OURO);
		var l = d.getListOrEmpty("servicos");
		for (Horas.Servico s : Horas.Servico.values()) {
			CompoundTag c = l.getCompoundOrEmpty(s.ordinal());
			int yy = y + 12 + s.ordinal() * 27, hoje = c.getIntOr("hoje", 0);
			boolean feito = s.porDia > 0 && hoje >= s.porDia;
			cartao(g, sx, yy, sw, 25, false);
			item(g, ICONES[s.ordinal()], sx + 13, yy + 12, 1F);
			g.text(font, s.nome, sx + 26, yy + 4, CLARO);
			g.text(font, font.plainSubstrByWidth(s.onde, sw - 74), sx + 26, yy + 14, SUAVE);
			String v = c.getLongOr("horas", 0) + " h";
			g.text(font, v, sx + sw - 6 - font.width(v), yy + 4, OURO);
			String e = feito ? "feito" : s.porDia == 0 ? "" : hoje + "/" + s.porDia + " hoje";
			g.text(font, e, sx + sw - 6 - font.width(e), yy + 14, feito ? VERDE : SUAVE);
		}
		int yy = y + 124, bw = (w - 6) / 2;
		porta(g, x, yy, bw, "Globo de cristal", Horas.PARA_O_GLOBO, total);
		porta(g, x + bw + 6, yy, bw, "Treino de volitação", Horas.PARA_VOLITAR, total);
		centros(g, "Uma hora vale o mesmo em qualquer cargo. O total só cresce: não se gasta, não se vende e não compra nada.", x + w / 2, yy + 36, w - 20, SUAVE);
	}

	private void porta(GuiGraphicsExtractor g, int x, int y, int w, String nome, int pede, long total) {
		boolean abriu = total >= pede;
		cartao(g, x, y, w, 30, abriu);
		g.text(font, nome, x + 7, y + 5, abriu ? CLARO : SUAVE);
		if (abriu)
			g.text(font, "Aberto para você", x + 7, y + 17, VERDE);
		else {
			g.fill(x + 7, y + 20, x + w - 50, y + 24, 0x60000000);
			g.fill(x + 7, y + 20, x + 7 + (int) ((w - 57) * total / pede), y + 24, OURO);
			String f = total + " de " + pede;
			g.text(font, f, x + w - 6 - font.width(f), y + 18, OURO);
		}
	}
}
