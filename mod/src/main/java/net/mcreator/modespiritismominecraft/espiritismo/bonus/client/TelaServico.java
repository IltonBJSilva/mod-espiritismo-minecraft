package net.mcreator.modespiritismominecraft.espiritismo.bonus.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import net.mcreator.modespiritismominecraft.espiritismo.bonus.PacotesBonus;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client.TelaAgua;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client.TelaAparelho;

/** Uma parte do serviço: escolher como ajudar, afinar uma onda ou repetir as notas de uma voz. */
public class TelaServico extends TelaAparelho {
	private static final int[] NOTAS = {0xF2A9C8, 0xFFE08A, 0x9BE8B4, 0x9FE6FF, 0xC3A9F2};
	private static final String[] NOMES = {"Dó", "Ré", "Mi", "Sol", "Lá"};
	private static final float[] TONS = {.7071F, .7937F, .8909F, 1.0595F, 1.1892F};
	private final String modo, fala, extra;
	private boolean respondeu;
	// onda
	private float altura = .2F, ritmo = .5F, alvoA, alvoR;
	private long juntoDesde;
	// notas
	private int certas, tocada = -1, ultima = -1;
	private long acesa, comeco = Util.getMillis() + 900;

	TelaServico(CompoundTag d) {
		super(d.getStringOr("titulo", ""), d, 0xE8C070);
		modo = d.getStringOr("modo", "");
		fala = d.getStringOr("fala", "");
		extra = d.getStringOr("extra", "");
		int k = Mth.abs(extra.hashCode());
		alvoA = .55F + k % 3 * .2F;
		alvoR = 1.2F + k % 4 * .35F;
	}

	@Override
	protected String cabeca() {
		return "";
	}

	@Override
	protected void init() {
		super.init();
		int alto = modo.isEmpty() ? 62 + font.split(net.minecraft.network.chat.Component.literal(fala), pw - 54).size() * 11 + d.getListOrEmpty("opcoes").size() * 24 : 196;
		ph = Math.min(ph, alto);
		py = modo.isEmpty() ? height - ph - 28 : (height - ph) / 2; // na conversa, a pessoa continua à vista
	}

	private void responder(int n) {
		if (respondeu)
			return;
		respondeu = true;
		TurnoCliente.pedir(PacotesBonus.RESPONDER, "", n);
	}

	/** Para as gravações: escolhe a opção {@code n}, ou acerta a onda e as notas. */
	public void demonstrar(int n) {
		if (modo.isEmpty())
			responder(n % Math.max(1, d.getListOrEmpty("opcoes").size()));
		else if (modo.equals("onda")) {
			altura = alvoA;
			ritmo = alvoR;
		} else if (certas < extra.length())
			tocar(extra.charAt(certas) - '0');
	}

	boolean respondida() {
		return respondeu;
	}

	public String modo() {
		return modo;
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		switch (modo) {
			case "onda" -> onda(g, x, y, w);
			case "notas" -> notas(g, x, y, w);
			default -> {
				imagem(g, "halo", x - 16, y - 14, 64, 64, alfa(0xFFE09A, .55F));
				long quem = d.getLongOr("quem", 0);
				if (quem == 0)
					item(g, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BELL), x + 16, y + 16, 1.5F);
				else {
					var pele = TurnoCliente.pele(quem, d.getStringOr("estilo", "tunica"));
					for (int u : new int[]{8, 40}) // rosto e, por cima, cabelo
						g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, pele, x + 3, y + 3, u, 8, 26, 26, 8, 8, 64, 64);
				}
				int ty = y + 6;
				for (var l : font.split(net.minecraft.network.chat.Component.literal(fala), w - 44)) {
					g.text(font, l, x + 40, ty, CLARO);
					ty += 11;
				}
				ty = Math.max(ty + 6, y + 36);
				var op = d.getListOrEmpty("opcoes");
				for (int i = 0; i < op.size(); i++) {
					int n = i;
					botao(g, x, ty, w, 20, op.getStringOr(i, ""), !respondeu, () -> responder(n));
					ty += 24;
				}
			}
		}
	}

	// ================================================================ Sintonia

	private void onda(GuiGraphicsExtractor g, int x, int y, int w) {
		cartao(g, x, y, w, 96, false);
		imagem(g, "halo", x + w / 2 - 120, y - 20, 240, 136, alfa(0x9FE6FF, .3F));
		TelaAgua.onda(g, x + 6, y + 48, w - 12, alvoA, alvoR, seg(), 0x62C4F0, 5);
		TelaAgua.onda(g, x + 6, y + 48, w - 12, altura, ritmo, seg(), 0xFFE08A, 2);
		boolean junto = Math.abs(altura - alvoA) < .08F && Math.abs(ritmo - alvoR) < .13F;
		if (!junto)
			juntoDesde = 0;
		else if (juntoDesde == 0) {
			juntoDesde = Util.getMillis();
			som(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F);
		} else if (Util.getMillis() - juntoDesde > 1000)
			responder(0);
		centro(g, junto ? "Sintonia..." : fala, x + w / 2, y + 104, junto ? VERDE : CLARO);
		int bw = (w - 18) / 4, by = y + 120;
		botao(g, x, by, bw, 18, "Mais calma", true, () -> mexer(0, -.15F));
		botao(g, x + bw + 6, by, bw, 18, "Mais viva", true, () -> mexer(0, .15F));
		botao(g, x + 2 * (bw + 6), by, bw, 18, "Mais baixa", true, () -> mexer(-.1F, 0));
		botao(g, x + 3 * (bw + 6), by, bw, 18, "Mais alta", true, () -> mexer(.1F, 0));
		centro(g, "As setas do teclado também servem", x + w / 2, by + 24, SUAVE);
	}

	private void mexer(float a, float r) {
		altura = Mth.clamp(altura + a, .1F, 1.1F);
		ritmo = Mth.clamp(ritmo + r, .4F, 2.6F);
	}

	// ================================================================ Notas

	private void tocar(int n) {
		if (ouvindo() || respondeu || certas >= extra.length())
			return;
		nota(n);
		if (extra.charAt(certas) - '0' == n) {
			if (++certas == extra.length())
				comeco = Util.getMillis(); // deixa a última nota soar
		} else {
			certas = 0;
			ultima = -1;
			comeco = Util.getMillis() + 1100;
			avisar("Quase! Ouça outra vez.");
		}
	}

	private void nota(int n) {
		tocada = n;
		acesa = Util.getMillis();
		som(SoundEvents.NOTE_BLOCK_CHIME.value(), TONS[n]);
	}

	private boolean ouvindo() {
		return certas < extra.length() && Util.getMillis() < comeco + extra.length() * 620L;
	}

	private void notas(GuiGraphicsExtractor g, int x, int y, int w) {
		long agora = Util.getMillis();
		if (certas >= extra.length() && !respondeu && agora - comeco > 700)
			responder(0);
		boolean ouve = ouvindo();
		if (ouve && agora >= comeco) {
			int i = (int) ((agora - comeco) / 620);
			if (i != ultima && i < extra.length()) {
				ultima = i;
				nota(extra.charAt(i) - '0');
			}
		}
		centro(g, ouve ? "Ouça..." : certas >= extra.length() ? "Isso mesmo!" : "Agora repita", x + w / 2, y + 4, ouve ? SUAVE : VERDE);
		int cw = (w - 32) / 5;
		for (int i = 0; i < 5; i++) {
			int n = i, cx = x + i * (cw + 8), cy = y + 22;
			float luz = tocada == i ? Mth.clamp(1 - (agora - acesa) / 480F, 0, 1) : 0;
			if (luz > 0)
				imagem(g, "halo", cx - 20, cy - 16, cw + 40, 112, alfa(NOTAS[i], luz));
			g.fillGradient(cx, cy, cx + cw, cy + 80, 0xFF000000 | tom(NOTAS[i], .5F + luz * .5F), 0xFF000000 | tom(NOTAS[i], .3F + luz * .5F));
			g.outline(cx, cy, cw, 80, !ouve && sobre(cx, cy, cw, 80) ? 0xFFFFFFFF : 0x60FFFFFF);
			imagem(g, "nota", cx + cw / 2 - 10, cy + 22, 20, 20, alfa(0xFFFFFF, .6F + luz * .4F));
			centro(g, NOMES[i], cx + cw / 2, cy + 56, 0xFFFFFFFF);
			centro(g, "" + (i + 1), cx + cw / 2, cy + 68, 0xB0FFFFFF);
			if (!ouve)
				area(cx, cy, cw, 80, () -> tocar(n));
		}
		int m = extra.length();
		for (int i = 0; i < m; i++)
			g.fill(x + w / 2 - m * 9 + i * 18, y + 112, x + w / 2 - m * 9 + i * 18 + 14, y + 117, i < certas ? 0xFFFFE08A : 0x50FFFFFF);
		centro(g, "Clique nas notas ou use as teclas 1 a 5", x + w / 2, y + 128, SUAVE);
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (modo.equals("notas")) {
			int n = e.key() - org.lwjgl.glfw.GLFW.GLFW_KEY_1;
			if (n >= 0 && n < 5) {
				tocar(n);
				return true;
			}
		} else if (modo.equals("onda")) {
			int k = e.key() - org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT; // direita, esquerda, baixo, cima
			if (k >= 0 && k < 4) {
				mexer(k == 2 ? -.1F : k == 3 ? .1F : 0, k == 0 ? .15F : k == 1 ? -.15F : 0);
				return true;
			}
		}
		return super.keyPressed(e);
	}
}
