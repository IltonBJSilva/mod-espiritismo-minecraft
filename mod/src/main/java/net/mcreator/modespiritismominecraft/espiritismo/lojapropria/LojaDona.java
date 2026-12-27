package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.Identifier;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Uma loja de jogador. O estoque e o dinheiro moram aqui, não nos blocos: quebrar prateleira ou sair do mundo não perde nem repete nada.
 * As regras que não dependem do mundo ficam nesta classe e em {@link Conta}.
 */
public final class LojaDona {
	/** Produtos diferentes, unidades de cada um, páginas do livro-caixa e recados guardados. */
	public static final int PRODUTOS = 14, UNIDADES = 512, PAGINAS = 14, RECADOS = 24, EQUIPE = 2, ENCOMENDAS = 12, PRECO = 9999;

	public static final class Produto {
		public final int id;
		public final Identifier item;
		public int quantos, preco;

		Produto(int id, Identifier item, int quantos, int preco) {
			this.id = id;
			this.item = item;
			this.quantos = quantos;
			this.preco = preco;
		}
	}

	/** Alguém que trabalha na loja. {@code pede}: o que acha justo por dia; {@code devido}: dias que ficaram sem pagar. */
	public static final class Empregado {
		public final long id;
		public final int pede;
		public int salario, animo = 70, devido, desde, conversa = -1;
		public boolean folga = true;

		Empregado(long id, int pede) {
			this.id = id;
			this.pede = pede;
			this.salario = pede;
		}

		/** Descansa neste dia? (uma vez por semana, cada pessoa no seu dia) */
		public boolean descansa(int dia) {
			return animo < 15 || folga && Math.floorMod(dia + (int) (id & 7), 7) == 0;
		}
	}

	public record Encomenda(Identifier item, int quantos, int chega) {
	}

	/** Venda fiada: {@code volta} é o dia combinado; {@code adiou}: já pediu mais prazo uma vez. */
	public record Fiado(long quem, int valor, int volta, boolean adiou) {
	}

	/** Pedido especial aceito: a pessoa volta até {@code ate}. */
	public record Especial(long quem, Identifier item, int quantos, int paga, int ate) {
	}

	/** Uma página do livro-caixa. */
	public static final class Pagina {
		public final int dia;
		public int vendas, compras, salarios, outros, itens, fregueses;

		Pagina(int dia) {
			this.dia = dia;
		}

		public int lucro() {
			return vendas - compras - salarios - outros;
		}
	}

	public final long chave;
	public final UUID dono;
	public String nomeDono, nome;
	public Ramo ramo;
	public boolean aberta;
	int caixa, confianca = 50;
	/** Dia do jogo que está aberto no livro. */
	int dia;
	/** Movimento de um dia comum neste ponto. */
	int ponto = 10;
	/** Fregueses que já entraram hoje e dia do último dilema. */
	int entraram, ultimoDilema = -100;
	private int proximo = 1;
	final List<Produto> produtos = new ArrayList<>();
	final List<Empregado> equipe = new ArrayList<>();
	final List<Encomenda> encomendas = new ArrayList<>();
	final List<Fiado> fiados = new ArrayList<>();
	final List<Especial> especiais = new ArrayList<>();
	final List<Pagina> livro = new ArrayList<>();
	final List<String> recados = new ArrayList<>();
	/** Como era a placa da frente, para devolver igual. */
	CompoundTag placaAntes;
	/** Muda sempre que as prateleiras precisam ser refeitas. */
	transient int versao;

	LojaDona(long chave, UUID dono, String nomeDono, String nome, Ramo ramo, int dia, int ponto) {
		this.chave = chave;
		this.dono = dono;
		this.nomeDono = nomeDono;
		this.nome = nome;
		this.ramo = ramo;
		this.dia = dia;
		this.ponto = ponto;
	}

	// ================================================================ Consultas

	public int caixa() {
		return caixa;
	}

	public int confianca() {
		return confianca;
	}

	Produto produto(int id) {
		for (Produto p : produtos)
			if (p.id == id)
				return p;
		return null;
	}

	Produto produto(Identifier item) {
		for (Produto p : produtos)
			if (p.item.equals(item))
				return p;
		return null;
	}

	Ramo.Artigo artigo(Produto p) {
		return ramo.artigo(p.item);
	}

	/** Produtos com pelo menos uma porção inteira. */
	List<Produto> naPrateleira() {
		List<Produto> l = new ArrayList<>();
		for (Produto p : produtos)
			if (artigo(p) != null && p.quantos >= artigo(p).porcao())
				l.add(p);
		return l;
	}

	int unidades() {
		int n = 0;
		for (Produto p : produtos)
			n += p.quantos;
		return n;
	}

	/** Quantas unidades deste item ainda cabem, contando o que está para chegar. */
	int cabe(Identifier item) {
		Produto p = produto(item);
		if (p == null && produtos.size() + (int) encomendas.stream().map(Encomenda::item).filter(i -> produto(i) == null && !i.equals(item)).distinct().count() >= PRODUTOS)
			return 0;
		int n = UNIDADES - (p == null ? 0 : p.quantos);
		for (Encomenda e : encomendas)
			if (e.item.equals(item))
				n -= e.quantos;
		return Math.max(0, n);
	}

	Pagina hoje() {
		if (livro.isEmpty() || livro.getLast().dia != dia) {
			livro.add(new Pagina(dia));
			while (livro.size() > PAGINAS)
				livro.removeFirst();
		}
		return livro.getLast();
	}

	// ================================================================ Mudanças (sempre por aqui)

	void recado(String t) {
		recados.add(0, "Dia " + Math.max(1, dia + 1) + " · " + t);
		while (recados.size() > RECADOS)
			recados.removeLast();
	}

	void confiar(int d) {
		confianca = Math.clamp(confianca + d, 0, 100);
	}

	/** Põe unidades no estoque; devolve quantas couberam. */
	int guardar(Identifier item, int n) {
		Ramo.Artigo a = ramo.artigo(item);
		if (a == null || n <= 0)
			return 0;
		Produto p = produto(item);
		if (p == null) {
			if (produtos.size() >= PRODUTOS)
				return 0;
			produtos.add(p = new Produto(proximo++, item, 0, a.justo()));
		}
		int m = Math.min(n, UNIDADES - p.quantos);
		p.quantos += m;
		versao++;
		return m;
	}

	/** Tira unidades; devolve quantas saíram. */
	int tirar(Produto p, int n) {
		int m = Math.clamp(n, 0, p.quantos);
		p.quantos -= m;
		versao++;
		return m;
	}

	void entra(int v) {
		caixa = (int) Math.min(Carteira.MAXIMO, (long) caixa + Math.max(0, v));
	}

	/** Paga com o dinheiro da gaveta; false (sem mexer) se faltar. */
	boolean gasta(int v) {
		if (v < 0 || caixa < v)
			return false;
		caixa -= v;
		return true;
	}

	/** Uma venda: sai a mercadoria, entra o dinheiro. False, sem mexer em nada, se não há o bastante. */
	boolean vender(int id, int porcoes, int valor) {
		Produto p = produto(id);
		Ramo.Artigo a = p == null ? null : artigo(p);
		if (a == null || porcoes < 1 || valor < 0 || p.quantos < (long) porcoes * a.porcao())
			return false;
		tirar(p, porcoes * a.porcao());
		entra(valor);
		hoje().vendas += valor;
		hoje().itens += porcoes * a.porcao();
		return true;
	}

	/** Some da lista o que não é mais do ramo nem está no estoque. */
	void arrumarLista() {
		produtos.removeIf(p -> p.quantos == 0 && ramo.artigo(p.item) == null);
		versao++;
	}

	// ================================================================ Gravação

	CompoundTag escrever() {
		CompoundTag t = new CompoundTag();
		t.putLong("chave", chave);
		t.putString("dono", dono.toString());
		t.putString("nomeDono", nomeDono);
		t.putString("nome", nome);
		t.putString("ramo", ramo.name());
		t.putBoolean("aberta", aberta);
		t.putIntArray("contas", new int[]{caixa, confianca, dia, ponto, entraram, ultimoDilema, proximo});
		ListTag l = new ListTag();
		for (Produto p : produtos) {
			CompoundTag k = new CompoundTag();
			k.putString("item", p.item.toString());
			k.putIntArray("n", new int[]{p.id, p.quantos, p.preco});
			l.add(k);
		}
		t.put("produtos", l);
		l = new ListTag();
		for (Empregado e : equipe) {
			CompoundTag k = new CompoundTag();
			k.putLong("id", e.id);
			k.putIntArray("n", new int[]{e.pede, e.salario, e.animo, e.devido, e.desde, e.conversa, e.folga ? 1 : 0});
			l.add(k);
		}
		t.put("equipe", l);
		l = new ListTag();
		for (Encomenda e : encomendas) {
			CompoundTag k = new CompoundTag();
			k.putString("item", e.item.toString());
			k.putIntArray("n", new int[]{e.quantos, e.chega});
			l.add(k);
		}
		t.put("encomendas", l);
		l = new ListTag();
		for (Fiado f : fiados) {
			CompoundTag k = new CompoundTag();
			k.putLong("id", f.quem);
			k.putIntArray("n", new int[]{f.valor, f.volta, f.adiou ? 1 : 0});
			l.add(k);
		}
		t.put("fiados", l);
		l = new ListTag();
		for (Especial e : especiais) {
			CompoundTag k = new CompoundTag();
			k.putLong("id", e.quem);
			k.putString("item", e.item.toString());
			k.putIntArray("n", new int[]{e.quantos, e.paga, e.ate});
			l.add(k);
		}
		t.put("especiais", l);
		l = new ListTag();
		for (Pagina p : livro) {
			CompoundTag k = new CompoundTag();
			k.putIntArray("n", new int[]{p.dia, p.vendas, p.compras, p.salarios, p.outros, p.itens, p.fregueses});
			l.add(k);
		}
		t.put("livro", l);
		l = new ListTag();
		for (String r : recados)
			l.add(StringTag.valueOf(r));
		t.put("recados", l);
		if (placaAntes != null)
			t.put("placa", placaAntes);
		return t;
	}

	private static int[] n(CompoundTag t, String k, int quantos) {
		return java.util.Arrays.copyOf(t.getIntArray(k).orElse(new int[0]), quantos);
	}

	static LojaDona ler(CompoundTag t) {
		UUID dono;
		Ramo ramo;
		try {
			dono = UUID.fromString(t.getStringOr("dono", ""));
			ramo = Ramo.valueOf(t.getStringOr("ramo", ""));
		} catch (IllegalArgumentException e) {
			return null;
		}
		int[] c = n(t, "contas", 7);
		LojaDona o = new LojaDona(t.getLongOr("chave", 0), dono, t.getStringOr("nomeDono", "?"), t.getStringOr("nome", "Loja"), ramo, c[2], c[3]);
		o.aberta = t.getBooleanOr("aberta", false);
		o.caixa = Math.max(0, c[0]);
		o.confianca = Math.clamp(c[1], 0, 100);
		o.entraram = c[4];
		o.ultimoDilema = c[5];
		o.proximo = Math.max(1, c[6]);
		for (CompoundTag k : lista(t, "produtos")) {
			int[] v = n(k, "n", 3);
			Identifier i = Identifier.tryParse(k.getStringOr("item", ""));
			if (i != null) {
				o.produtos.add(new Produto(v[0], i, Math.max(0, v[1]), Math.clamp(v[2], 1, PRECO)));
				o.proximo = Math.max(o.proximo, v[0] + 1);
			}
		}
		for (CompoundTag k : lista(t, "equipe")) {
			int[] v = n(k, "n", 7);
			Empregado e = new Empregado(k.getLongOr("id", 0), v[0]);
			e.salario = v[1];
			e.animo = v[2];
			e.devido = v[3];
			e.desde = v[4];
			e.conversa = v[5];
			e.folga = v[6] != 0;
			o.equipe.add(e);
		}
		for (CompoundTag k : lista(t, "encomendas")) {
			int[] v = n(k, "n", 2);
			Identifier i = Identifier.tryParse(k.getStringOr("item", ""));
			if (i != null)
				o.encomendas.add(new Encomenda(i, v[0], v[1]));
		}
		for (CompoundTag k : lista(t, "fiados")) {
			int[] v = n(k, "n", 3);
			o.fiados.add(new Fiado(k.getLongOr("id", 0), v[0], v[1], v[2] != 0));
		}
		for (CompoundTag k : lista(t, "especiais")) {
			int[] v = n(k, "n", 3);
			Identifier i = Identifier.tryParse(k.getStringOr("item", ""));
			if (i != null)
				o.especiais.add(new Especial(k.getLongOr("id", 0), i, v[0], v[1], v[2]));
		}
		for (CompoundTag k : lista(t, "livro")) {
			int[] v = n(k, "n", 7);
			Pagina p = new Pagina(v[0]);
			p.vendas = v[1];
			p.compras = v[2];
			p.salarios = v[3];
			p.outros = v[4];
			p.itens = v[5];
			p.fregueses = v[6];
			o.livro.add(p);
		}
		ListTag r = t.getListOrEmpty("recados");
		for (int i = 0; i < r.size(); i++)
			o.recados.add(r.getStringOr(i, ""));
		o.placaAntes = t.getCompound("placa").orElse(null);
		return o;
	}

	private static List<CompoundTag> lista(CompoundTag t, String k) {
		ListTag l = t.getListOrEmpty(k);
		List<CompoundTag> r = new ArrayList<>();
		for (int i = 0; i < l.size(); i++)
			r.add(l.getCompoundOrEmpty(i));
		return r;
	}
}
