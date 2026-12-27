package net.mcreator.modespiritismominecraft.espiritismo.vidas.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.vidas.Laco;

/** Um sonho curto e vago: uma imagem, três frases e a sensação que sobra ao acordar. */
public class TelaSonho extends Screen {
	private static final String[][] FRASES = {
			{"Alguém ri ao seu lado.", "Você ri também, sem lembrar da graça.", "Há uma cadeira guardada para você."},
			{"Uma caixinha de música toca, longe.", "Uma criança corre com um papel na mão.", "“Olhe o que eu fiz!”, ela diz, e você já sorri."},
			{"Cheiro de café e de bolo.", "Alguém chama você para a mesa,", "por um nome que não é o seu."},
			{"Uma porta bate.", "Do outro lado, alguém também ficou parado,", "com a mão na maçaneta."},
			{"Suas mãos carregam uma coisa que não é sua.", "Você procura o dono,", "e a rua não acaba."},
			{"Uma cadeira vazia, uma lanterna acesa.", "Alguém olha para a estrada.", "Desta vez, você está chegando."}};
	private final Laco laco;
	private final long inicio = Util.getMillis();

	private TelaSonho(Laco laco) {
		super(Component.literal("Sonho"));
		this.laco = laco;
	}

	public static void abrir(int laco) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.screen != null && !(mc.screen instanceof TelaSonho))
			return;
		mc.setScreen(new TelaSonho(Laco.porIndice(laco)));
		mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.7F, 0.8F));
	}

	private float idade() {
		return (Util.getMillis() - inicio) / 1000F;
	}

	/** De 0 a 1, a partir do segundo {@code de}. */
	private float surge(float de) {
		return Mth.clamp((idade() - de) / 1.2F, 0F, 1F);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
		int v = (int) (surge(0) * 252) << 24;
		g.fillGradient(0, 0, width, height, v | 0x0B1030, v | 0x2A1E48);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		float t = idade();
		for (int i = 0; i < 70; i++) { // estrelas que respiram
			int x = Math.floorMod(i * 7919, width), y = Math.floorMod(i * 104729, height), b = (int) (surge(0.3F) * (70 + 60 * Mth.sin(t * 0.9F + i)));
			g.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, Math.max(0, b) << 24 | 0xE8E4FF);
		}
		int cx = width / 2, cy = height / 2 - 34;
		int luz = Math.round(surge(0.4F) * 5) << 24 | laco.cor;
		for (int r = 78; r > 6; r -= 4) // clarão redondo e macio atrás da imagem
			for (int y = -r; y < r; y += 2) {
				int w = (int) (Math.sqrt(r * r - y * y) * 1.25);
				g.fill(cx - w, cy + y * 3 / 4, cx + w, cy + (y + 2) * 3 / 4, luz);
			}
		if (surge(0.4F) > 0.3F) {
			g.pose().pushMatrix();
			g.pose().translate(cx, cy + Mth.sin(t * 0.8F) * 3);
			g.pose().scale(4.4F, 4.4F);
			g.fakeItem(AderecoEntity.pilha("espiritismo_leis:" + (laco == Laco.NAMORO ? "caixinha" : laco.icone)), -8, -8);
			g.pose().popMatrix();
		}
		String[] f = FRASES[laco.ordinal()];
		for (int i = 0; i < f.length; i++)
			linha(g, f[i], cy + 58 + i * 14, 1.2F + i * 1.5F, 0xF6F1FF);
		linha(g, "Ao acordar, sobra só a sensação.", cy + 58 + f.length * 14 + 10, 6.2F, laco.cor);
		linha(g, "Pode ser lembrança, pode ser só um sonho. (LE, 396)", height - 22, 7.4F, 0xA9A6C8);
	}

	private void linha(GuiGraphicsExtractor g, String s, int y, float de, int cor) {
		int v = (int) (surge(de) * 255);
		if (v > 8)
			g.text(font, s, (width - font.width(s)) / 2, y, v << 24 | cor, true);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		if (idade() > 2)
			onClose();
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (idade() > 2 && !e.isEscape())
			onClose();
		return super.keyPressed(e);
	}
}
