package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;

/** Uma página montada no servidor (balcão, celular ou jornal): título, texto e cartões com até dois botões. */
final class Folha {
	static final int BALCAO = 0, CELULAR = 1, JORNAL = 2, APLICATIVOS = 3;
	private final CompoundTag t = new CompoundTag();
	private final ListTag cartoes = new ListTag();
	private CompoundTag c;
	private int botoes;

	Folha(int estilo, String titulo, String sub, int cor) {
		t.putInt("estilo", estilo);
		t.putString("titulo", titulo);
		t.putString("sub", sub);
		t.putInt("cor", cor);
	}

	Folha texto(String s) {
		t.putString("texto", s);
		return this;
	}

	Folha cartao(String item, String titulo, String texto) {
		c = new CompoundTag();
		c.putString("item", item);
		c.putString("titulo", titulo);
		c.putString("texto", texto);
		cartoes.add(c);
		botoes = 0;
		return this;
	}

	/** Barra de 0 a 100 no cartão atual. */
	Folha barra(int v) {
		c.putInt("barra", v);
		return this;
	}

	Folha botao(String nome, String acao, String qual, int n) {
		String k = String.valueOf(botoes++);
		c.putString("b" + k, nome);
		c.putString("a" + k, acao);
		c.putString("q" + k, qual);
		c.putInt("n" + k, n);
		return this;
	}

	void mandar(ServerPlayer p) {
		t.put("cartoes", cartoes);
		Canal.mandar(p, "folha", t);
	}

	/** Fecha a página aberta. */
	static void fechar(ServerPlayer p) {
		Canal.mandar(p, "fechar", new CompoundTag());
	}
}
