package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.client.SkinsCompostas;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia;

/**
 * O leito de luz: três respirações no ritmo da luz. Clica-se (ou aperta-se espaço) quando a luz está cheia. Errar não estraga nada:
 * a luz volta e se tenta de novo.
 */
public class TelaLeito extends TelaAparelho {
	private static final float CICLO = 4F;
	private int fase = -1; // -1 escolhendo; 0 a 2 respirações feitas; 3 pedido feito
	private long inicio;
	private int ultimo = -1;
	private boolean cuidando;

	TelaLeito(Pacotes.Mostrar m) {
		super(m, 0xA9D8F2);
	}

	/** Para as gravações: começa e acerta sozinha as respirações. */
	public static void demonstrar(int passo) {
		if (net.minecraft.client.Minecraft.getInstance().screen instanceof TelaLeito t)
			if (passo == 0)
				t.comecar();
			else {
				t.ultimo = -1;
				t.acertou();
			}
	}

	private boolean ocupado() {
		return d.getBooleanOr("ocupado", false);
	}

	private void comecar() {
		cuidando = ocupado();
		fase = 0;
		ultimo = -1;
		inicio = Util.getMillis();
	}

	private float ciclos() {
		return (Util.getMillis() - inicio) / 1000F / CICLO;
	}

	/** 0 = vazia, 1 = cheia. */
	private float luz() {
		return .5F - .5F * Mth.cos(ciclos() * Mth.TWO_PI);
	}

	private void respirar() {
		int c = (int) ciclos();
		if (fase < 0 || fase > 2 || c == ultimo)
			return;
		if (luz() > .72F) {
			ultimo = c;
			acertou();
		} else
			som(SoundEvents.AMETHYST_BLOCK_STEP, .7F);
	}

	private void acertou() {
		som(SoundEvents.AMETHYST_BLOCK_CHIME, 1F + fase * .15F);
		if (++fase == 3)
			pedir(cuidando ? Tecnologia.CUIDAR : Tecnologia.REPOUSAR, "", 0);
	}

	@Override
	protected void mudou() {
		if (fase >= 3)
			fase = -1;
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		int lw = w * 56 / 100, lh = 112, bx = x + 20, by = y + 40, bw = lw - 40, espera = d.getIntOr("espera", 0);
		float l = fase >= 0 ? luz() : .35F + .2F * Mth.sin(seg());
		cartao(g, x, y, lw, lh + 30, false);
		imagem(g, "halo", x + lw / 2 - (int) (lw * (.3F + .35F * l)), by + 18 - (int) (60 * (.5F + .6F * l)), (int) (lw * (.6F + .7F * l)), (int) (120 * (.5F + .6F * l)), alfa(fase > 1 ? 0xFFE9B0 : fase == 1 ? 0xB9FFD9 : 0x9FE0FF, .35F + .5F * l));
		// O leito de lado, com quem descansa.
		g.fillGradient(bx, by + 34, bx + bw, by + 42, 0xFFF4F0E6, 0xFFCFCBC2);
		g.fill(bx, by + 28, bx + bw, by + 34, 0xFFE6EEF6);
		g.fill(bx + bw - 26, by + 23, bx + bw - 4, by + 29, 0xFFFFFFFF);
		g.fill(bx + 14, by + 42, bx + 22, by + 54, 0xFFCFA85A);
		g.fill(bx + bw - 22, by + 42, bx + bw - 14, by + 54, 0xFFCFA85A);
		long q = d.getLongOr("paciente", 0);
		if (ocupado() || fase >= 0) {
			g.fillGradient(bx + 6, by + 18, bx + bw - 34, by + 30, 0xFFA9CFE4, 0xFF7FA9C4);
			g.fill(bx + bw - 38, by + 18, bx + bw - 34, by + 30, 0xFFE4C070);
			var s = ocupado() ? SkinsCompostas.textura(Aparencia.de(q, "tunica", (q >> 8 & 1) == 0, 30 + (int) Math.floorMod(q >> 12, 40L))) : minecraft.player.getSkin().body().texturePath();
			for (int c : new int[]{8, 40})
				g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, s, bx + bw - 30, by + 4, c, 8, 20, 20, 8, 8, 64, 64, 0xFFFFFFFF);
		}
		int ax = bx + (int) (bw * (.5F + .42F * Mth.sin((fase >= 0 ? ciclos() * Mth.PI : seg() * .5F))));
		imagem(g, "anel", ax - 14, by - 26, 28, 84, alfa(0xDFF6FF, .55F + .45F * l));
		for (int i = 0; i < 3; i++)
			imagem(g, i < fase ? "coracao" : "anel", x + lw / 2 - 30 + i * 21, y + lh + 6, 18, 18, i < fase ? 0xFFFFFFFF : 0x90FFFFFF);
		int dx = x + lw + 12, dw = x + w - dx, yy = y + 2;
		if (fase >= 0 && fase < 3) {
			yy = texto(g, cuidando ? "Pense em calma e em saúde." : "Deixe o peso ir embora.", dx, yy, dw, CLARO) + 4;
			texto(g, "Clique quando a luz estiver cheia. Três vezes, sem pressa.", dx, yy, dw, SUAVE);
			g.fill(dx, y + 78, dx + dw, y + 88, 0x60000000);
			g.fill(dx + dw * 72 / 100, y + 78, dx + dw, y + 88, 0x60FFE08A);
			g.fill(dx, y + 78, dx + (int) (dw * l), y + 88, l > .72F ? 0xFFFFE08A : 0xFF7FC8F0);
			g.outline(dx, y + 78, dw, 10, 0x80FFFFFF);
			botao(g, dx, y + 94, dw, 20, "Respirar com a luz", true, this::respirar);
			area(x, y, lw, lh + 30, this::respirar);
		} else if (ocupado()) {
			yy = texto(g, "Alguém se recupera aqui.", dx, yy, dw, CLARO) + 4;
			texto(g, "Um passe tranquilo ajuda o repouso. Se quiser descansar também, procure o leito ao lado.", dx, yy, dw, SUAVE);
			botao(g, dx, y + 94, dw, 20, "Cuidar", fase < 0, this::comecar);
		} else {
			yy = texto(g, "O leito está livre.", dx, yy, dw, CLARO) + 4;
			texto(g, "Refaz a energia e alivia o que pesa. É de graça para todos.", dx, yy, dw, SUAVE);
			botao(g, dx, y + 94, dw, 20, espera > 0 ? "Daqui a " + tempo(espera) : "Deitar e receber", espera <= 0 && fase < 0, this::comecar);
		}
		int e = d.getIntOr("energia", 0);
		g.text(font, "Sua energia", x, y + lh + 38, SUAVE);
		g.fill(x + 66, y + lh + 38, x + w, y + lh + 46, 0x60000000);
		g.fillGradient(x + 66, y + lh + 38, x + 66 + (w - 66) * Mth.clamp(e, 0, 100) / 100, y + lh + 46, 0xFFBFF0FF, 0xFF5FA8D8);
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (e.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE && fase >= 0) {
			respirar();
			return true;
		}
		return super.keyPressed(e);
	}
}
