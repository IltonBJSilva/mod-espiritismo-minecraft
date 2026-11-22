package net.mcreator.modespiritismominecraft.espiritismo.umbral2.client;

import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;

/**
 * Transição do comboio [B Memórias de um Suicida, 1ª parte: carros com persianas fechadas]: tela escura com
 * persianas que se abrem devagar, por alguns segundos, sem flash. Fecha sozinha.
 */
public class TelaComboio extends Screen {
	private static final int DURACAO = 70;
	private int ticks = 0;

	public TelaComboio() {
		super(Component.literal("A caravana segue"));
	}

	public static void abrir() {
		Minecraft.getInstance().setScreen(new TelaComboio());
	}

	@Override
	public void tick() {
		if (++ticks >= DURACAO)
			this.onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		g.fill(0, 0, this.width, this.height, 0xFF101418);
		float abre = Math.clamp((ticks + partial) / DURACAO, 0F, 1F);
		int faixa = Math.max(6, this.height / 12);
		for (int y = 0; y < this.height; y += faixa) {
			int luz = (int) (faixa * abre * 0.6F);
			g.fill(0, y + faixa / 2 - luz / 2, this.width, y + faixa / 2 + luz / 2, 0xFF8FA3B3);
		}
		g.centeredText(this.font, "Pelas persianas fechadas, a névoa clareia aos poucos...", this.width / 2, this.height / 2 - 4, 0xFFFFFFFF);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return true;
	}
}
