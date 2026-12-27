package net.mcreator.modespiritismominecraft.espiritismo.imprevistos.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.mcreator.modespiritismominecraft.espiritismo.imprevistos.Conserto;
import net.mcreator.modespiritismominecraft.espiritismo.imprevistos.PacotesImprevistos;

import java.util.Arrays;

/** O armário de energia aberto: arraste cada fio até o borne da mesma cor. Cada cor tem também um número, para quem as confunde. */
public class TelaFios extends Screen {
	private static final int[] CORES = {0xE0503C, 0x3F8FE0, 0xF0C63A, 0x58B858, 0xB06AD8};
	private static final int OURO = 0xFFF0D48A, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A;

	private final int semente;
	private final int[] bornes, ligados = new int[Conserto.FIOS];
	private int puxando = -1, faisca, pronto, px, py, pw, ph;

	public TelaFios(int semente) {
		super(Component.literal("Armário de energia"));
		this.semente = semente;
		bornes = Conserto.bornes(semente);
		Arrays.fill(ligados, -1);
	}

	public static void abrir(int semente) {
		var mc = net.minecraft.client.Minecraft.getInstance();
		if (mc.player != null)
			mc.setScreen(new TelaFios(semente));
	}

	/** Para as gravações: liga os primeiros {@code n} fios. */
	public static void demonstrar(int n) {
		if (net.minecraft.client.Minecraft.getInstance().screen instanceof TelaFios t)
			for (int k = 0; k < n; k++)
				t.soltar(k, t.lugar(k));
	}

	private int lugar(int cor) {
		for (int k = 0; k < bornes.length; k++)
			if (bornes[k] == cor)
				return k;
		return -1;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 320);
		ph = Math.min(height - 12, 212);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	private int linhaY(int k) {
		return py + 50 + k * (ph - 84) / (Conserto.FIOS - 1);
	}

	private int esquerda() {
		return px + 58;
	}

	private int direita() {
		return px + pw - 58;
	}

	@Override
	public void tick() {
		if (faisca > 0)
			faisca--;
		if (pronto > 0 && --pronto == 0)
			onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF9A7A2E, 0xFF5E4818);
		for (int x = 0; x < pw; x += 16) // faixa de atenção
			g.fill(px + x, py + 22, px + Math.min(pw, x + 8), py + 26, 0xFFF0C63A);
		g.outline(px, py, pw, ph, 0xFFC8A040);
		g.text(font, "Armário de energia", px + 9, py + 7, 0xFFFFFFFF, true);
		String s = "Chave geral desligada";
		g.text(font, s, px + pw - 9 - font.width(s), py + 7, VERDE, true);
		// Fundo metálico
		g.fillGradient(px + 10, py + 34, px + pw - 10, py + ph - 24, 0xFF2C3646, 0xFF1C2430);
		g.outline(px + 10, py + 34, pw - 20, ph - 58, 0x50FFFFFF);
		for (int k = 0; k < Conserto.FIOS; k++) {
			int y = linhaY(k), cor = CORES[k], b = CORES[bornes[k]];
			g.fillGradient(px + 16, y - 5, esquerda(), y + 5, claro(cor, 1.15F), claro(cor, 0.7F));
			g.fill(esquerda(), y - 2, esquerda() + 5, y + 2, 0xFFD9A066);
			g.text(font, "" + (k + 1), px + 22, y - 4, 0xFFFFFFFF, true);
			g.fillGradient(direita(), y - 9, px + pw - 16, y + 9, 0xFF55606E, 0xFF38414E);
			g.outline(direita(), y - 9, px + pw - 16 - direita(), 18, 0xFF000000 | b);
			g.fill(direita() + 4, y - 5, direita() + 14, y + 5, claro(b, 1F));
			g.fill(direita() + 7, y - 1, direita() + 11, y + 1, 0xFF20262E);
			g.text(font, "" + (bornes[k] + 1), direita() + 24, y - 4, 0xFFFFFFFF, true);
		}
		for (int k = 0; k < Conserto.FIOS; k++)
			if (ligados[k] >= 0)
				fio(g, esquerda() + 4, linhaY(k), direita() + 5, linhaY(ligados[k]), CORES[k]);
		if (puxando >= 0)
			fio(g, esquerda() + 4, linhaY(puxando), mx, my, CORES[puxando]);
		String dica = pronto > 0 ? "Tudo no lugar! Podem armar a chave." : faisca > 0 ? "Esse borne é de outra cor. Sem pressa." : "Arraste cada fio até o borne da mesma cor.";
		g.text(font, dica, px + (pw - font.width(dica)) / 2, py + ph - 16, pronto > 0 ? VERDE : faisca > 0 ? OURO : SUAVE);
	}

	/** Fio com barriga, feito de pontos. */
	private static void fio(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int cor) {
		int n = Math.max(8, (Math.abs(x1 - x0) + Math.abs(y1 - y0)));
		for (int lado = 0; lado < 2; lado++)
			for (int i = 0; i <= n; i++) {
				float t = i / (float) n, u = (float) Mth.smoothstep(t);
				int x = Math.round(x0 + (x1 - x0) * t), y = Math.round(y0 + (y1 - y0) * u + 12F * Mth.sin(t * Mth.PI));
				if (lado == 0)
					g.fill(x - 2, y - 2, x + 3, y + 4, 0x70000000);
				else {
					g.fill(x - 2, y - 2, x + 2, y + 2, claro(cor, 0.8F));
					g.fill(x - 1, y - 2, x + 1, y - 1, claro(cor, 1.3F));
				}
			}
	}

	private static int claro(int c, float f) {
		return 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * f)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * f)) << 8 | Math.min(255, (int) ((c & 255) * f));
	}

	private int naLinha(double y) {
		for (int k = 0; k < Conserto.FIOS; k++)
			if (Math.abs(y - linhaY(k)) <= 11)
				return k;
		return -1;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		int k = naLinha(e.y());
		if (k >= 0 && pronto == 0) {
			if (puxando >= 0 && e.x() >= direita() - 8) { // também vale clicar no fio e depois no borne
				soltar(puxando, k);
				puxando = -1;
				return true;
			}
			if (e.x() < esquerda() + 16 && ligados[k] < 0) {
				puxando = k;
				return true;
			}
		}
		puxando = -1;
		return super.mouseClicked(e, duplo);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent e) {
		int k = naLinha(e.y());
		if (puxando >= 0 && k >= 0 && e.x() >= direita() - 8) {
			soltar(puxando, k);
			puxando = -1;
			return true;
		}
		return super.mouseReleased(e);
	}

	private void soltar(int cor, int borne) {
		if (bornes[borne] != cor) {
			faisca = 40;
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASS.value(), 0.8F, 0.5F));
			return;
		}
		ligados[cor] = borne;
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.LEVER_CLICK, 1.4F, 0.5F));
		if (Conserto.certo(semente, ligados)) {
			pronto = 22;
			ClientPacketDistributor.sendToServer(new PacotesImprevistos.Ligar(semente, ligados.clone()));
		}
	}
}
