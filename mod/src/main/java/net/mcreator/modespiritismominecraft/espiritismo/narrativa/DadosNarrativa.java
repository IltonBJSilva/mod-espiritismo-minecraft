package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Dados de narrativa de UM jogador (attachment {@link RegistroNarrativa#DADOS}, copiado na morte, só no servidor).
 * <ul>
 * <li>{@code marcas}: fatos sim/não — {@code estado:<ESTADO>} (estados já vividos), {@code agenda:<evento>},
 * {@code mentor:<orientação>}, {@code h:<história>:op<etapa>_<opção>} (escolhas feitas), {@code agenda:sem_avisos}...</li>
 * <li>{@code valores}: números — {@code h:<história>:etapa|conf|desde|fim}, {@code agenda_total}, locais descobertos
 * pelo mapa ({@code mapa:<nome>} = BlockPos.asLong).</li>
 * <li>{@code reflexoes}: anotações escritas pelo próprio jogador no Diário (até {@link #MAX_REFLEXOES}).</li>
 * <li>{@code orientacoes}: ids das orientações do mentor, na ordem em que foram dadas (para o Diário).</li>
 * </ul>
 * Nada aqui é pontuação de virtude: é memória da jornada, visível só para o dono.
 */
public final class DadosNarrativa {
	public static final int VERSAO = 1;
	public static final int MAX_REFLEXOES = 24;
	public static final int MAX_TEXTO = 140;

	private final int versao;
	private final Set<String> marcas;
	private final Map<String, Long> valores;
	private final List<String> reflexoes;
	private final List<String> orientacoes;

	public DadosNarrativa() {
		this(VERSAO, new HashSet<>(), new HashMap<>(), new ArrayList<>(), new ArrayList<>());
	}

	private DadosNarrativa(int versao, Set<String> marcas, Map<String, Long> valores, List<String> reflexoes, List<String> orientacoes) {
		this.versao = versao;
		this.marcas = marcas;
		this.valores = valores;
		this.reflexoes = reflexoes;
		this.orientacoes = orientacoes;
	}

	public static final Codec<DadosNarrativa> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.optionalFieldOf("versao", VERSAO).forGetter(d -> d.versao),
			Codec.STRING.listOf().optionalFieldOf("marcas", List.of()).forGetter(d -> List.copyOf(d.marcas)),
			Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("valores", Map.of()).forGetter(d -> Map.copyOf(d.valores)),
			Codec.STRING.listOf().optionalFieldOf("reflexoes", List.of()).forGetter(d -> List.copyOf(d.reflexoes)),
			Codec.STRING.listOf().optionalFieldOf("orientacoes", List.of()).forGetter(d -> List.copyOf(d.orientacoes)))
			.apply(i, (v, m, n, r, o) -> new DadosNarrativa(v, new HashSet<>(m), new HashMap<>(n), new ArrayList<>(r), new ArrayList<>(o))));

	// ---------------------------------------------------------------- Consultas

	public boolean tem(String marca) {
		return marcas.contains(marca);
	}

	public long valor(String chave, long padrao) {
		return valores.getOrDefault(chave, padrao);
	}

	public int quantas(String prefixo) {
		int n = 0;
		for (String m : marcas)
			if (m.startsWith(prefixo))
				n++;
		return n;
	}

	public List<String> marcas(String prefixo) {
		List<String> l = new ArrayList<>();
		for (String m : marcas)
			if (m.startsWith(prefixo))
				l.add(m.substring(prefixo.length()));
		l.sort(null);
		return l;
	}

	public Map<String, Long> valores(String prefixo) {
		Map<String, Long> r = new HashMap<>();
		valores.forEach((k, v) -> {
			if (k.startsWith(prefixo))
				r.put(k.substring(prefixo.length()), v);
		});
		return r;
	}

	public List<String> reflexoes() {
		return List.copyOf(reflexoes);
	}

	public List<String> orientacoes() {
		return List.copyOf(orientacoes);
	}

	public int versao() {
		return versao;
	}

	// ---------------------------------------------------------------- Acesso pelo jogador (grava com setData)

	public static DadosNarrativa de(Player p) {
		return p.getData(RegistroNarrativa.DADOS);
	}

	private static void salvar(Player p, DadosNarrativa d) {
		p.setData(RegistroNarrativa.DADOS, d);
	}

	/** Marca e salva; devolve true se é novidade. */
	public static boolean marcar(Player p, String marca) {
		DadosNarrativa d = de(p);
		boolean novo = d.marcas.add(marca);
		if (novo)
			salvar(p, d);
		return novo;
	}

	public static void desmarcar(Player p, String marca) {
		DadosNarrativa d = de(p);
		if (d.marcas.remove(marca))
			salvar(p, d);
	}

	public static void definir(Player p, String chave, long valor) {
		DadosNarrativa d = de(p);
		d.valores.put(chave, valor);
		salvar(p, d);
	}

	public static long somar(Player p, String chave, long delta) {
		DadosNarrativa d = de(p);
		long v = d.valores.getOrDefault(chave, 0L) + delta;
		d.valores.put(chave, v);
		salvar(p, d);
		return v;
	}

	public static boolean tem(Player p, String marca) {
		return de(p).tem(marca);
	}

	public static long valor(Player p, String chave, long padrao) {
		return de(p).valor(chave, padrao);
	}

	/** Guarda uma reflexão do jogador (texto limpo e limitado). Devolve false se vazia. A mais antiga sai quando enche. */
	public static boolean anotar(Player p, String texto) {
		String t = limpar(texto);
		if (t.isEmpty())
			return false;
		DadosNarrativa d = de(p);
		d.reflexoes.add(t);
		while (d.reflexoes.size() > MAX_REFLEXOES)
			d.reflexoes.remove(0);
		salvar(p, d);
		return true;
	}

	public static boolean apagarReflexao(Player p, int indice) {
		DadosNarrativa d = de(p);
		if (indice < 0 || indice >= d.reflexoes.size())
			return false;
		d.reflexoes.remove(indice);
		salvar(p, d);
		return true;
	}

	static void registrarOrientacao(Player p, String id) {
		DadosNarrativa d = de(p);
		d.marcas.add("mentor:" + id);
		if (!d.orientacoes.contains(id))
			d.orientacoes.add(id);
		salvar(p, d);
	}

	/** Texto digitado pelo jogador: sem quebras/controle/formatação (§), aparado e limitado a {@link #MAX_TEXTO}. */
	public static String limpar(String texto) {
		if (texto == null)
			return "";
		StringBuilder b = new StringBuilder();
		for (char c : texto.toCharArray())
			if (c >= ' ' && c != '§' && c != 127)
				b.append(c);
		String t = b.toString().strip();
		return t.length() > MAX_TEXTO ? t.substring(0, MAX_TEXTO) : t;
	}
}
