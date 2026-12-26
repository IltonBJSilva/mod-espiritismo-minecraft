package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.BichoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;

/** Cuidar do bicho adotado: nome, carinho, ração e ficar ou seguir. */
public class TelaBicho extends TelaBase {
	private final BichoEntity b;
	private final String original;
	private EditBox nome;

	TelaBicho(BichoEntity b, String original) {
		super("Seu bicho", 300, 164);
		this.b = b;
		this.original = original;
	}

	@Override
	protected void init() {
		super.init();
		nome = new EditBox(font, px + 104, py + 34, pw - 114, 16, Component.literal("Nome"));
		nome.setMaxLength(20);
		nome.setValue(original);
		addRenderableWidget(nome);
	}

	private void salvar() {
		if (nome != null && !nome.getValue().isBlank() && !nome.getValue().equals(original))
			pedir("bicho_nome", b.getId(), nome.getValue());
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		if (b.isRemoved()) {
			onClose();
			return;
		}
		moldura(g, b.gato() ? "Um gato para chamar de seu" : "Um cachorro para chamar de seu", 0xC8703A);
		g.fillGradient(px + 8, py + 32, px + 96, py + ph - 10, 0xFF2A3A5E, 0xFF141D34);
		g.outline(px + 8, py + 32, 88, ph - 42, 0x50FFFFFF);
		item(g, AderecoEntity.pilha(b.tipo() + "_cabeca"), px + 52, py + 84, 5.4F);
		int x = px + 104, w = pw - 114, y = py + 56;
		barra(g, x, y, w, "Afeto", b.afeto(), 0xD85A7A);
		barra(g, x, y + 22, w, b.barriga() < 25 ? "Com fome" : "Barriga", b.barriga(), 0xD89A3A);
		int bw = (w - 4) / 2;
		boolean racao = minecraft.player.getInventory().contains(s -> s.is(RegistroLazer.RACAO));
		botao(g, x, y + 48, bw, 16, "Fazer carinho", 0x8A3A55, true, () -> pedir("bicho_carinho", b.getId(), ""));
		botao(g, x + bw + 4, y + 48, bw, 16, racao ? "Dar ração" : "Sem ração", 0x7A5A24, racao, () -> pedir("bicho_racao", b.getId(), ""));
		botao(g, x, y + 68, w, 16, b.isInSittingPose() ? "Chamar para vir junto" : "Pedir para ficar aqui", 0x2C4C7A, true, () -> pedir("bicho_ficar", b.getId(), ""));
	}

	@Override
	public void removed() {
		salvar();
	}
}
