package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.server.level.ServerLevel;

import net.mcreator.modespiritismominecraft.espiritismo.seguranca.ConfigEspiritismo;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;

import javax.annotation.Nullable;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * População REGISTRADA de Nosso Lar: milhares de moradores, cada um função pura de (semente do mundo, índice). Nada é
 * salvo em disco: o mesmo índice devolve sempre a mesma pessoa, no servidor e no cliente. A semente usada é a versão
 * embaralhada (SHA-256) que o jogo já envia aos clientes, então a semente do mundo não vaza.
 * <p>
 * Os primeiros índices são os moradores genéricos escritos à mão ({@link Perfis#genericos()}): mantêm perfil e skin e
 * ganham a mesma vida dos outros (laço, horário, conversa).
 */
public final class Censo {
	/** Laços são sorteados dentro de blocos deste tamanho; o total da população é múltiplo dele. */
	public static final int BLOCO = 200;
	/** Moradores por casa ao calcular quanta gente a cidade comporta (a população cresce com as moradias). */
	public static final int POR_CASA = 12;
	private static final long OURO = 0x9E3779B97F4A7C15L;
	/** Combinações de sobrenomes disponíveis = teto da população (nomes únicos). */
	static final int PARES = Tabelas.SOBRENOMES_1.size() * Tabelas.SOBRENOMES_2.size();
	public static final int MAXIMO = PARES / BLOCO * BLOCO;

	private static final Map<Long, Censo> CENSOS = new ConcurrentHashMap<>();

	public final long semente;
	private final AtomicReferenceArray<Cidadao> cidadaos = new AtomicReferenceArray<>(MAXIMO);
	private final AtomicReferenceArray<int[]> lacos = new AtomicReferenceArray<>(MAXIMO / BLOCO);

	private Censo(long semente) {
		this.semente = semente;
	}

	public static Censo de(long semente) {
		if (CENSOS.size() > 4) // troca de mundos na mesma sessão
			CENSOS.clear();
		return CENSOS.computeIfAbsent(semente, Censo::new);
	}

	/** Um censo novo, sem cache (testes de determinismo). */
	public static Censo novo(long semente) {
		return new Censo(semente);
	}

	public static Censo de(ServerLevel l) {
		return de(BiomeManager.obfuscateSeed(l.getServer().overworld().getSeed()));
	}

	/** Quantos moradores a cidade registra: o configurado ou o que as moradias comportam, o que for maior. */
	public static int total() {
		return total(ConfigEspiritismo.moradoresRegistrados(), moradias().size());
	}

	/** Regra pura (testável). */
	public static int total(int configurado, int casas) {
		int n = Math.max(configurado, casas * POR_CASA);
		return Math.clamp((n + BLOCO - 1) / BLOCO * BLOCO, BLOCO, MAXIMO);
	}

	private static List<LayoutColonia.Edificio> moradias;

	private static java.util.IdentityHashMap<LayoutColonia.Edificio, Integer> numeros;

	/** Posição da casa em {@link #moradias()}, em tempo constante; -1 se não for uma delas. */
	static int numeroDaCasa(LayoutColonia.Edificio casa) {
		if (numeros == null) {
			var n = new java.util.IdentityHashMap<LayoutColonia.Edificio, Integer>();
			List<LayoutColonia.Edificio> l = moradias();
			for (int i = 0; i < l.size(); i++)
				n.put(l.get(i), i);
			numeros = n;
		}
		Integer k = numeros.get(casa);
		return k == null ? moradias().indexOf(casa) : k;
	}

	/** Casas do traçado atual, na ordem de {@link LayoutColonia#edificios()}. */
	public static List<LayoutColonia.Edificio> moradias() {
		if (moradias == null)
			moradias = LayoutColonia.edificios().stream().filter(e -> e.tipo() == LayoutColonia.Tipo.CASA).toList();
		return moradias;
	}

	public Cidadao get(int indice) {
		if (indice < 0 || indice >= MAXIMO)
			throw new IndexOutOfBoundsException(indice);
		Cidadao c = cidadaos.get(indice);
		if (c == null) {
			c = new Cidadao(this, indice);
			if (!cidadaos.compareAndSet(indice, null, c))
				c = cidadaos.get(indice);
		}
		return c;
	}

	// ================================================================ Perfis

	/** Id de perfil de um morador gerado: "c&lt;índice&gt;.&lt;semente em hexadecimal&gt;". */
	String idPerfil(int indice) {
		return "c" + indice + "." + Long.toHexString(semente);
	}

	/** Morador gerado a partir do id do perfil (servidor e cliente), ou null se não for um id do censo. */
	@Nullable
	public static Cidadao porPerfil(String id) {
		if (id == null || id.length() < 4 || id.charAt(0) != 'c' || !Character.isDigit(id.charAt(1)))
			return null;
		int ponto = id.indexOf('.');
		if (ponto < 0)
			return null;
		try {
			int i = Integer.parseInt(id.substring(1, ponto));
			return i < MAXIMO ? de(Long.parseUnsignedLong(id.substring(ponto + 1), 16)).get(i) : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/** Índice do morador genérico escrito à mão, ou -1. */
	public static int indiceConhecido(String perfil) {
		List<Perfil> g = Perfis.genericos();
		for (int i = 0; i < g.size(); i++)
			if (g.get(i).id().equals(perfil))
				return i;
		return -1;
	}

	// ================================================================ Sorteios estáveis

	long sementeDe(int indice) {
		return Aparencia.mistura(semente + (indice + 1) * OURO);
	}

	/** Com quem o índice tem laço. Involução sem ponto fixo: {@code laco(laco(i)) == i}. */
	public int laco(int indice) {
		int b = indice / BLOCO;
		int[] v = lacos.get(b);
		if (v == null) {
			long s = Aparencia.mistura(semente ^ (b + 7) * 0xC2B2AE3D27D4EB4FL);
			int[] ordem = new int[BLOCO];
			for (int i = 0; i < BLOCO; i++)
				ordem[i] = i;
			for (int i = BLOCO - 1; i > 0; i--) {
				int k = Aparencia.sorteio(s, i, i + 1), t = ordem[i];
				ordem[i] = ordem[k];
				ordem[k] = t;
			}
			v = new int[BLOCO];
			for (int i = 0; i < BLOCO; i += 2) {
				v[ordem[i]] = ordem[i + 1];
				v[ordem[i + 1]] = ordem[i];
			}
			lacos.set(b, v);
		}
		return b * BLOCO + v[indice % BLOCO];
	}

	/** Par de sobrenomes do índice: permutação de 0..PARES-1 (rede de Feistel com repetição até cair no intervalo). */
	int par(int indice) {
		int bits = 32 - Integer.numberOfLeadingZeros(PARES - 1);
		bits += bits & 1;
		int meio = bits / 2, mascara = (1 << meio) - 1, x = indice;
		do {
			int e = x >> meio, d = x & mascara;
			for (int r = 0; r < 4; r++) {
				int t = e ^ (int) Aparencia.mistura(semente + r * OURO + d) & mascara;
				e = d;
				d = t;
			}
			x = e << meio | d;
		} while (x >= PARES);
		return x;
	}

	// ================================================================ Dados que não dependem do laço

	/** Primeira metade da ficha (o laço precisa dela dos dois lados). */
	record Base(boolean conhecido, long s, Grau grau, boolean mulher, int meses, int tarefa) {
	}

	Base base(int indice) {
		long s = sementeDe(indice);
		Conhecido k = conhecido(indice);
		Grau grau = k != null ? k.grau : Grau.porSorteio(Aparencia.sorteio(s, 20, 100));
		boolean mulher = k != null ? k.mulher : Aparencia.sorteio(s, 21, 2) == 0;
		double r = Aparencia.sorteio(s, 22, 10000) / 10000.0;
		int meses = grau.mesesMin + (int) (r * r * (grau.mesesMax - grau.mesesMin));
		if (k != null && k.tarefa >= 0)
			return new Base(true, s, grau, mulher, meses, k.tarefa);
		List<Integer> l = new ArrayList<>();
		for (int i = 0; i < Tabelas.TAREFAS.size(); i++)
			if (Tabelas.TAREFAS.get(i).graus().indexOf(grau.letra) >= 0)
				l.add(i);
		return new Base(k != null, s, grau, mulher, meses, l.get(Aparencia.sorteio(s, 23, l.size())));
	}

	// ================================================================ Moradores escritos à mão

	record Conhecido(boolean mulher, int idade, Grau grau, String profissao, int tarefa) {
	}

	private static Map<String, Object[]> fichas() {
		Map<String, Object[]> m = new java.util.HashMap<>();
		m.put("anselmo", new Object[]{false, 61, Grau.RECEM_CHEGADO, "carpinteiro"});
		m.put("doroteia", new Object[]{true, 72, Grau.RECEM_CHEGADO, "dono de casa"});
		m.put("severino", new Object[]{false, 55, Grau.RECEM_CHEGADO, "vaqueiro"});
		m.put("lucia", new Object[]{true, 34, Grau.RECEM_CHEGADO, "costureiro"});
		m.put("rosalia", new Object[]{true, 58, Grau.TRABALHADOR, "lavador de roupa"});
		m.put("teodoro", new Object[]{false, 49, Grau.TRABALHADOR, "contador"});
		m.put("benedita", new Object[]{true, 66, Grau.TRABALHADOR, "parteiro prático"});
		m.put("matias", new Object[]{false, 45, Grau.TRABALHADOR, "carteiro"});
		m.put("ester", new Object[]{true, 52, Grau.INSTRUTOR, "professor primário"});
		m.put("ambrosio", new Object[]{false, 63, Grau.INSTRUTOR, "farmacêutico"});
		m.put("clara", new Object[]{true, 24, Grau.APRENDIZ, "telefonista"});
		m.put("davi", new Object[]{false, 22, Grau.APRENDIZ, "estudante"});
		m.put("helena", new Object[]{true, 41, Grau.TRABALHADOR, "bibliotecário"});
		m.put("otavio", new Object[]{false, 57, Grau.TRABALHADOR, "jornalista"});
		m.put("bento", new Object[]{false, 60, Grau.TRABALHADOR, "lavrador"});
		m.put("ines", new Object[]{true, 38, Grau.APRENDIZ, "feirante"});
		m.put("lauro", new Object[]{false, 47, Grau.TRABALHADOR, "ferreiro"});
		m.put("marta", new Object[]{true, 50, Grau.TRABALHADOR, "costureiro"});
		m.put("sebastiao", new Object[]{false, 74, Grau.ADAPTACAO, "ferroviário"});
		m.put("noemia", new Object[]{true, 43, Grau.TRABALHADOR, "músico de banda"});
		m.put("adelia", new Object[]{true, 56, Grau.ADAPTACAO, "doceiro"});
		m.put("jonas", new Object[]{false, 33, Grau.ADAPTACAO, "pescador"});
		m.put("rui", new Object[]{false, 36, Grau.TRABALHADOR, "funcionário público"});
		m.put("celina", new Object[]{true, 40, Grau.TRABALHADOR, "bancário"});
		return m;
	}

	private static final Map<String, Object[]> FICHAS = fichas();

	/** Ficha do morador escrito à mão neste índice, ou null. A tarefa é a que combina com o tipo e o local do perfil. */
	@Nullable
	static Conhecido conhecido(int indice) {
		List<Perfil> g = Perfis.genericos();
		if (indice >= g.size())
			return null;
		Perfil p = g.get(indice);
		Object[] f = FICHAS.getOrDefault(p.id(), new Object[]{p.nome().endsWith("a"), 45, Grau.ADAPTACAO, "artesão"});
		Grau grau = (Grau) f[2];
		int melhor = -1, nota = 0;
		for (int i = 0; i < Tabelas.TAREFAS.size(); i++) {
			Tabelas.Tarefa t = Tabelas.TAREFAS.get(i);
			int n = (t.tipo() == p.tipo() ? 4 : 0) + (t.zona().equals(p.local()) ? 2 : 0) + (t.graus().indexOf(grau.letra) >= 0 ? 1 : 0);
			if (t.tipo() == p.tipo() && n > nota) {
				nota = n;
				melhor = i;
			}
		}
		return new Conhecido((Boolean) f[0], (Integer) f[1], grau, (String) f[3], melhor);
	}
}
