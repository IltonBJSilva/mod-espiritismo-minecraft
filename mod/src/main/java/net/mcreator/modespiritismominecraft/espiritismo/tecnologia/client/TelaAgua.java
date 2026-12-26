package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia;

/** O magnetizador de águas: aproxima-se a onda do pensamento da onda da água, em três intenções. */
public class TelaAgua extends TelaAparelho {
	private static final String[] INTENCAO = {"Agradecer", "Confiar", "Oferecer"}, FRASE = {"Lembre algo bom de hoje.", "Solte o que preocupa.", "Pense em quem vai beber."};
	private static final int[] CORES = {0x9BE8B4, 0x9FE6FF, 0xFFE08A};
	/** Altura e ritmo da onda da água em cada intenção. */
	private static final float[][] AGUA = {{.35F, 1.6F}, {.75F, .9F}, {.55F, 2.2F}};
	private int fase = -1;
	private float altura, ritmo;
	private long juntoDesde;

	TelaAgua(Pacotes.Mostrar m) {
		super(m, 0x62C4F0);
	}

	/** Para as gravações: 0 começa; 1 acerta a intenção atual. */
	public static void demonstrar(int passo) {
		if (net.minecraft.client.Minecraft.getInstance().screen instanceof TelaAgua t)
			if (passo == 0)
				t.comecar();
			else if (t.fase >= 0 && t.fase < 3) {
				t.altura = AGUA[t.fase][0];
				t.ritmo = AGUA[t.fase][1];
			}
	}

	private void comecar() {
		fase = 0;
		embaralhar();
	}

	private void embaralhar() {
		altura = fase == 1 ? .2F : 1F;
		ritmo = fase == 1 ? 2.4F : .6F;
		juntoDesde = 0;
	}

	private float perto() {
		return Mth.clamp(1 - Math.abs(altura - AGUA[fase][0]) * 1.6F - Math.abs(ritmo - AGUA[fase][1]) * .8F, 0, 1);
	}

	private void mexer(float a, float r) {
		if (fase < 0 || fase > 2)
			return;
		altura = Mth.clamp(altura + a, .1F, 1.1F);
		ritmo = Mth.clamp(ritmo + r, .4F, 2.6F);
	}

	@Override
	protected void mudou() {
		if (fase >= 3)
			fase = -1;
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		int th = 96, espera = d.getIntOr("espera", 0);
		cartao(g, x, y, w, th, false);
		imagem(g, "halo", x + w / 2 - 120, y - 20, 240, th + 40, alfa(0x62C4F0, .3F));
		float t = seg();
		if (fase >= 0 && fase < 3) {
			onda(g, x + 6, y + th / 2, w - 12, AGUA[fase][0], AGUA[fase][1], t, 0x62C4F0, 5);
			onda(g, x + 6, y + th / 2, w - 12, altura, ritmo, t, CORES[fase], 2);
			float p = perto();
			if (p > .82F) {
				if (juntoDesde == 0) {
					juntoDesde = Util.getMillis();
					som(SoundEvents.AMETHYST_BLOCK_RESONATE, 1F + fase * .2F);
				} else if (Util.getMillis() - juntoDesde > 1100) {
					som(SoundEvents.AMETHYST_BLOCK_CHIME, 1F + fase * .2F);
					if (++fase == 3)
						pedir(Tecnologia.PREPARAR, "", 0);
					else
						embaralhar();
				}
			} else
				juntoDesde = 0;
		} else
			for (int i = 0; i < 3; i++)
				onda(g, x + 6, y + th / 2, w - 12, .3F + i * .22F, .8F + i * .5F, t, CORES[i], 1);
		int cw = (w - 12) / 3;
		for (int i = 0; i < 3; i++) {
			int cx = x + i * (cw + 6), cy = y + th + 6;
			cartao(g, cx, cy, cw, 30, i == fase);
			g.fill(cx + 4, cy + 5, cx + 7, cy + 25, 0xFF000000 | CORES[i]);
			g.text(font, INTENCAO[i], cx + 12, cy + 5, i <= fase || fase < 0 ? CLARO : SUAVE);
			g.text(font, i < fase ? "pronto" : font.plainSubstrByWidth(FRASE[i], cw - 14), cx + 12, cy + 17, i < fase ? VERDE : SUAVE);
		}
		int by = y + th + 44;
		if (fase >= 0 && fase < 3) {
			int bw = (w - 18) / 4;
			botao(g, x, by, bw, 18, "Mais calma", true, () -> mexer(0, -.2F));
			botao(g, x + bw + 6, by, bw, 18, "Mais viva", true, () -> mexer(0, .2F));
			botao(g, x + 2 * (bw + 6), by, bw, 18, "Mais baixa", true, () -> mexer(-.1F, 0));
			botao(g, x + 3 * (bw + 6), by, bw, 18, "Mais alta", true, () -> mexer(.1F, 0));
			centro(g, "Junte a sua onda à da água (setas do teclado também servem)", x + w / 2, by + 26, SUAVE);
		} else {
			botao(g, x + w / 2 - 80, by, 160, 20, espera > 0 ? "A água descansa: " + tempo(espera) : "Preparar a água", espera <= 0 && fase < 0, this::comecar);
			centro(g, "Água limpa, um pensamento bom e nenhuma pressa.", x + w / 2, by + 27, SUAVE);
		}
	}

	private static void onda(GuiGraphicsExtractor g, int x, int y, int w, float alto, float ritmo, float t, int cor, int grosso) {
		for (int i = 0; i < w; i += 2) {
			float v = Mth.sin(i * .035F * ritmo + t * 2.2F) * alto * 36 * Mth.sin(Mth.PI * i / w);
			int yy = y + Math.round(v);
			g.fill(x + i, yy - grosso - 2, x + i + 2, yy + grosso + 2, alfa(cor, .16F));
			g.fill(x + i, yy - grosso / 2, x + i + 2, yy + grosso / 2 + 1, alfa(cor, .95F));
		}
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		int k = e.key() - org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT; // direita, esquerda, baixo, cima
		if (fase >= 0 && k >= 0 && k < 4) {
			mexer(k == 2 ? -.1F : k == 3 ? .1F : 0, k == 0 ? .2F : k == 1 ? -.2F : 0);
			return true;
		}
		return super.keyPressed(e);
	}
}
