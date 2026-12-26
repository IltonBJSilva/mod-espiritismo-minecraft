package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;

/** O que está escrito na coleira de um bicho perdido. */
final class TelaColeira extends TelaBase {
	private final CompoundTag d;

	TelaColeira(CompoundTag d) {
		super("Coleira", 290, 140);
		this.d = d;
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		moldura(g, "Na coleira está escrito...", 0xCC3838);
		item(g, AderecoEntity.pilha(d.getStringOr("tipo", "") + "_cabeca"), px + 46, py + 76, 4.6F);
		int x = px + 92, w = pw - 102;
		g.text(font, d.getStringOr("nome", ""), x, py + 34, OURO, true);
		int y = paragrafo(g, "Família de " + d.getStringOr("familia", "") + ".", x, py + 47, w, CLARO);
		paragrafo(g, "Agora confia em você e vai junto. A família procura na entrada do parque: siga a bússola.", x, y + 4, w, SUAVE);
		botao(g, x, py + ph - 26, w, 16, "Vamos para casa!", 0x2F6B45, true, this::onClose);
	}
}
