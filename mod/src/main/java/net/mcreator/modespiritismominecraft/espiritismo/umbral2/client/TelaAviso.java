package net.mcreator.modespiritismominecraft.espiritismo.umbral2.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.umbral2.TextosVale;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.PacotesUmbral2;

import java.util.List;
import java.util.ArrayList;

/**
 * Aviso de conteúdo sensível na entrada do Vale (FONTES §7.2): texto claro, CVV 188 (24 h, gratuito, chat) e
 * SAMU 192, em letra normal, sem efeitos sonoros nem mecânicas por perto. Exige escolha: Continuar, Prefiro não
 * ir (respeitado) ou Ocultar esta região. Fechar com Esc conta como "Prefiro não ir".
 */
public class TelaAviso extends Screen {
	private List<FormattedCharSequence> linhas = List.of();
	private boolean respondeu = false;

	public TelaAviso() {
		super(Component.literal(TextosVale.AVISO_TITULO));
	}

	public static void abrir() {
		if (ConfigUmbral2Cliente.ocultarVale())
			return;
		Minecraft.getInstance().setScreen(new TelaAviso());
	}

	@Override
	protected void init() {
		int largura = Math.min(340, this.width - 30);
		List<FormattedCharSequence> l = new ArrayList<>();
		for (String s : TextosVale.AVISO) {
			l.addAll(this.font.split(Component.literal(s), largura));
			l.add(FormattedCharSequence.EMPTY);
		}
		linhas = l;
		int y = Math.min(this.height - 30, 40 + linhas.size() * 10 + 6);
		int b = 110, x = (this.width - (b * 3 + 8)) / 2;
		this.addRenderableWidget(Button.builder(Component.literal("Continuar"), x0 -> responder(0)).bounds(x, y, b, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Prefiro não ir"), x0 -> responder(1)).bounds(x + b + 4, y, b, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Ocultar esta região"), x0 -> {
			ConfigUmbral2Cliente.ocultarVale(true);
			responder(2);
		}).bounds(x + 2 * (b + 4), y, b, 20).build());
	}

	private void responder(int r) {
		respondeu = true;
		try {
			var con = Minecraft.getInstance().getConnection();
			if (con != null && con.hasChannel(PacotesUmbral2.RespostaAviso.TYPE))
				ClientPacketDistributor.sendToServer(new PacotesUmbral2.RespostaAviso(r));
		} catch (RuntimeException ignorado) {
		}
		this.onClose();
	}

	@Override
	public void onClose() {
		if (!respondeu) {
			respondeu = true;
			responder(1);
			return;
		}
		super.onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		g.centeredText(this.font, this.title, this.width / 2, 22, 0xFFFFE9A8);
		int y = 40;
		for (FormattedCharSequence l : linhas) {
			g.text(this.font, l, (this.width - this.font.width(l)) / 2, y, 0xFFFFFFFF, true);
			y += 10;
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
