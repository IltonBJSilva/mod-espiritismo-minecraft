package net.mcreator.modespiritismominecraft.espiritismo.cutscene.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import org.lwjgl.glfw.GLFW;

/** Por cima da cena: barras de cinema, falas, título e o aviso de pular. Por ser uma tela, nenhuma tecla chega ao jogador. */
final class TelaCena extends Screen {
	private static final int CLARO = 0xF6F1E4, OURO = 0xF0D48A;
	/** Quanto tempo segurar Espaço (ou Enter) para pular. */
	private static final double SEGURAR = 0.55;

	private boolean segurando;
	private double segurado;
	private long quadro = Util.getMillis(), mexeu = quadro;

	TelaCena() {
		super(Component.literal("Cena"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
	}

	private static int cor(int rgb, double a) {
		return Mth.clamp((int) (a * 255), 0, 255) << 24 | rgb;
	}

	/** Aparece e some em {@code borda} segundos dentro do intervalo. */
	private static double janela(double t, double de, double ate, double borda) {
		return Mth.clamp(Math.min(t - de, ate - t) / borda, 0, 1);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float parcial) {
		long agora = Util.getMillis();
		double dt = Math.min(0.1, (agora - quadro) / 1000.0);
		quadro = agora;
		segurado = Mth.clamp(segurado + (segurando ? dt : -dt * 2.5), 0, SEGURAR);
		Palco p = Diretor.palco();
		double t = Diretor.tempo();
		int barra = Math.max(18, height / 9);
		if (p != null) {
			for (var x : p.titulos)
				titulo(g, x, janela(t, x.de(), x.ate(), 0.9), t - x.de());
			// Um degradê acima da barra, para a fala se ler sobre qualquer cenário.
			for (var f : p.falas) {
				double a = janela(t, f.de(), f.ate(), 0.45);
				if (a <= 0.02)
					continue;
				var linhas = font.split(Component.literal(f.texto()), Math.min(width - 40, 330));
				int y = height - barra - 9 - linhas.size() * 11;
				g.fillGradient(0, y - 14, width, height - barra, 0, cor(0x05070D, a * 0.55));
				for (var l : linhas) {
					g.text(font, l, (width - font.width(l)) / 2, y, cor(f.voz() ? OURO : CLARO, a));
					y += 11;
				}
			}
		}
		int[] c = Diretor.cortina();
		if (c[1] > 0)
			g.fill(0, 0, width, height, c[1] << 24 | c[0]);
		if (Diretor.carregando() > 0.7)
			luzes(g, Math.min(1, (Diretor.carregando() - 0.7) * 2));
		g.fill(0, 0, width, barra, 0xFF000000);
		g.fill(0, height - barra, width, height, 0xFF000000);
		if (!Diretor.dePulo())
			pular(g, barra, agora);
		if (segurado >= SEGURAR) {
			segurado = 0;
			segurando = false;
			Diretor.pular();
		}
	}

	private void titulo(GuiGraphicsExtractor g, Palco.Titulo x, double a, double t) {
		if (a <= 0.02)
			return;
		float e = (float) Math.min(2.6 + t * 0.02, (width - 30) / (double) font.width(x.texto()));
		int w = font.width(x.texto()), y = height * 36 / 100;
		g.fillGradient(0, y - 26, width, y + 14, 0, cor(0x05070D, a * 0.35));
		g.fillGradient(0, y + 14, width, y + 54, cor(0x05070D, a * 0.35), 0);
		g.pose().pushMatrix();
		g.pose().translate(width / 2F - w * e / 2, y - 6);
		g.pose().scale(e, e);
		g.text(font, x.texto(), 0, 0, cor(CLARO, a));
		g.pose().popMatrix();
		int meia = (int) (Math.min(70, w * e / 2) * a);
		g.fill(width / 2 - meia, y + 22, width / 2 + meia, y + 23, cor(OURO, a * 0.8));
		g.centeredText(font, x.sub(), width / 2, y + 29, cor(OURO, a));
	}

	/** Enquanto o cenário carrega: três luzes que respiram. */
	private void luzes(GuiGraphicsExtractor g, double a) {
		for (int i = 0; i < 3; i++) {
			double b = a * (0.35 + 0.65 * Math.max(0, Math.sin(Util.getMillis() / 260.0 - i * 0.9)));
			int x = width / 2 - 12 + i * 11, y = height / 2;
			g.fill(x - 1, y - 1, x + 3, y + 3, cor(OURO, b * 0.35));
			g.fill(x, y, x + 2, y + 2, cor(0xFFF6D8, b));
		}
	}

	/** Discreto: forte no começo e quando se mexe em alguma tecla; depois, quase apagado. */
	private void pular(GuiGraphicsExtractor g, int barra, long agora) {
		double a = segurado > 0 ? 1 : Mth.clamp(1.35 - (agora - mexeu) / 5000.0 + 0.35, 0.35, 0.85);
		String s = "Segure Espaço para pular";
		int w = font.width(s), x = width - w - 12, y = height - barra + (barra - 8) / 2;
		g.text(font, s, x, y, cor(CLARO, a), false);
		if (segurado > 0) {
			g.fill(x, y + 10, x + w, y + 11, cor(CLARO, 0.25));
			g.fill(x, y + 10, x + (int) (w * segurado / SEGURAR), y + 11, cor(OURO, 1));
		}
	}

	// ================================================================ Entrada

	@Override
	public boolean keyPressed(KeyEvent e) {
		mexeu = Util.getMillis();
		if (e.key() == GLFW.GLFW_KEY_ESCAPE)
			Diretor.pular();
		else if (e.key() == GLFW.GLFW_KEY_SPACE || e.key() == GLFW.GLFW_KEY_ENTER || e.key() == GLFW.GLFW_KEY_KP_ENTER)
			segurando = true;
		return true;
	}

	@Override
	public boolean keyReleased(KeyEvent e) {
		if (e.key() == GLFW.GLFW_KEY_SPACE || e.key() == GLFW.GLFW_KEY_ENTER || e.key() == GLFW.GLFW_KEY_KP_ENTER)
			segurando = false;
		return true;
	}

	@Override
	public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e, boolean duplo) {
		mexeu = Util.getMillis();
		return true;
	}
}
