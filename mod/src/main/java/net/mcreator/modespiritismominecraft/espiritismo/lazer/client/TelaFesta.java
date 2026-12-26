package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.Calendario;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;

import org.jspecify.annotations.Nullable;

/** Cartão de uma festa: de quem é, quando acontece, o que se celebra e a comida para provar. */
public class TelaFesta extends TelaBase {
	private final Calendario.Festa f;
	private final String de;
	private final @Nullable Screen volta;
	private boolean comida;

	TelaFesta(Calendario.Festa f, String de, boolean comida, @Nullable Screen volta) {
		super(f.nome, 330, 178);
		this.f = f;
		this.de = de;
		this.comida = comida;
		this.volta = volta;
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		moldura(g, de.isEmpty() ? f.nome : "Aniversário de " + de, f.cor);
		int x = px + 104, w = pw - 114;
		g.fillGradient(px + 8, py + 32, px + 96, py + ph - 10, 0xFF2A3A5E, 0xFF141D34);
		g.outline(px + 8, py + 32, 88, ph - 42, 0x50FFFFFF);
		item(g, AderecoEntity.pilha(f.peca), px + 52, py + 66, 3F);
		ItemStack s = new ItemStack(RegistroLazer.COMIDAS.get(f.comida).get());
		item(g, s, px + 52, py + 112, 2F);
		int ty = py + 132;
		for (var l : font.split(s.getHoverName(), 84)) {
			g.text(font, l, px + 52 - font.width(l) / 2, ty, CLARO, false);
			ty += 9;
		}
		int y = py + 34;
		g.text(font, f.tradicao, x, y, OURO, false);
		y = paragrafo(g, "Quando: " + f.quando, x, y + 12, w, SUAVE);
		paragrafo(g, f.texto, x, y + 6, w, CLARO);
		if (volta != null)
			botao(g, x, py + ph - 26, w, 16, "Voltar", 0x2C4C7A, true, this::onClose);
		else
			botao(g, x, py + ph - 26, w, 16, comida ? "Aceitar: " + s.getHoverName().getString() : "Volte amanhã para provar mais", 0x2F6B45, comida, () -> {
				pedir("provar", 0, "");
				comida = false;
			});
	}

	@Override
	public void onClose() {
		minecraft.setScreen(volta);
	}
}
