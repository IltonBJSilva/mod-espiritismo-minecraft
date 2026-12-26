package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Musicas;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia;

import org.jspecify.annotations.Nullable;

/** O aparelho de música das Oficinas: seis músicas, que se ouvem até na rua. */
public class TelaMusica extends TelaAparelho {
	TelaMusica(Pacotes.Mostrar m) {
		super(m, 0x9BE8C4);
	}

	@Nullable
	private AparelhoEntity aparelho() {
		return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof AparelhoEntity e ? e : null;
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		AparelhoEntity e = aparelho();
		int toca = e != null && e.tocando() ? e.faixa : -1, cw = (w - 8) / 2, ch = 38;
		for (int i = 0; i < Musicas.TODAS.size(); i++) {
			Musicas.Musica m = Musicas.TODAS.get(i);
			int cx = x + i % 2 * (cw + 8), cy = y + i / 2 * (ch + 6), n = i + 1;
			boolean em = sobre(cx, cy, cw, ch);
			cartao(g, cx, cy, cw, ch, i == toca || em);
			imagem(g, "halo", cx + 1, cy + 1, 36, 36, alfa(m.cor(), i == toca ? .7F : .3F));
			imagem(g, "nota", cx + 10, cy + 10 + (i == toca ? Math.round(Mth.sin(seg() * 5) * 2) : 0), 18, 18, 0xFF000000 | m.cor());
			g.text(font, m.nome(), cx + 40, cy + 9, CLARO);
			g.text(font, font.plainSubstrByWidth(m.sobre(), cw - 44), cx + 40, cy + 21, SUAVE);
			area(cx, cy, cw, ch, () -> pedir(Tecnologia.TOCAR, "", n));
		}
		int by = y + 3 * (ch + 6) + 4;
		cartao(g, x, by, w, 46, false);
		int cor = toca < 0 ? 0x5A6A88 : Musicas.TODAS.get(toca).cor();
		for (int i = 0; i < (w - 104) / 6; i++) {
			float v = toca < 0 ? .06F : .2F + .8F * Math.abs(Mth.sin(seg() * (2 + i % 5) + i * 1.7F) * Mth.sin(i * .6F + seg()));
			int bh = Math.max(2, (int) (v * 34));
			g.fillGradient(x + 8 + i * 6, by + 40 - bh, x + 12 + i * 6, by + 40, 0xFF000000 | cor, 0xFF000000 | tom(cor, .5F));
		}
		botao(g, x + w - 88, by + 14, 80, 18, "Silêncio", toca >= 0, () -> pedir(Tecnologia.TOCAR, "", 0));
	}
}
