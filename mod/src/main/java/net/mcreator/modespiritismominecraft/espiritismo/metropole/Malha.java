package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.RandomState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * O mapa das cidades grandes e das estradas da Terra. Tudo sai só da semente e do ruído do terreno, sem carregar chunk:
 * o mundo é dividido em regiões de {@link #REGIAO} blocos; cada uma tem no máximo uma cidade, no trecho mais plano, e uma
 * estrada para a vizinha do leste e outra para a do sul, quando dá para chegar por terra ou com pontes curtas.
 * <p>
 * É consultado pela geração (várias threads), pelas estruturas que evitam as cidades e pelo jogo (mapa, trânsito).
 */
public final class Malha {
	public static final int REGIAO = 2048;
	/** Passo da grade em que o relevo é amostrado para escolher lugares e rotas. */
	private static final int PASSO = 32;
	public static final int MAR = 63;

	/** @param quadras quarteirões de lado (a avenida central liga os quatro portões) */
	public record Cidade(int rx, int rz, int x, int z, int quadras, String nome, long semente) {
		/** Do centro ao eixo da última rua. */
		public int raio() {
			return quadras * Urbanismo.QUADRA / 2;
		}

		public boolean metropole() {
			return quadras >= Urbanismo.METROPOLE;
		}

		public double distancia(double px, double pz) {
			return Math.hypot(px - x, pz - z);
		}

		/** Portão: 0 = norte, 1 = leste, 2 = sul, 3 = oeste (ponto na borda de fora da rua do contorno). */
		public int[] portao(int lado) {
			int r = raio() + Urbanismo.MEIA_RUA;
			return switch (lado) {
				case 0 -> new int[]{x, z - r};
				case 1 -> new int[]{x + r, z};
				case 2 -> new int[]{x, z + r};
				default -> new int[]{x - r, z};
			};
		}
	}

	/** Rota entre duas cidades, amostrada a cada bloco (centro da pista), do portão de {@code a} ao de {@code b}. */
	public static final class Rota {
		public final Cidade a, b;
		public final boolean leste;
		public final double[] x, z;
		/** Índices das amostras a até 24 blocos de cada chunk. */
		final Map<Long, int[]> porChunk;
		private volatile Perfil perfil;

		Rota(Cidade a, Cidade b, boolean leste, double[] x, double[] z) {
			this.a = a;
			this.b = b;
			this.leste = leste;
			this.x = x;
			this.z = z;
			Map<Long, List<Integer>> m = new java.util.HashMap<>();
			for (int i = 0; i < x.length; i++) {
				int c0 = Mth.floor(x[i] - 24) >> 4, c1 = Mth.floor(x[i] + 24) >> 4, d0 = Mth.floor(z[i] - 24) >> 4, d1 = Mth.floor(z[i] + 24) >> 4;
				for (int c = c0; c <= c1; c++)
					for (int d = d0; d <= d1; d++)
						m.computeIfAbsent(chave(c, d), k -> new ArrayList<>()).add(i);
			}
			porChunk = new java.util.HashMap<>();
			m.forEach((k, l) -> porChunk.put(k, l.stream().mapToInt(Integer::intValue).toArray()));
		}

		public int tamanho() {
			return x.length;
		}

		/** Altura da pista e obras (ponte, túnel); calculado uma vez, quando o primeiro trecho nasce. */
		public Perfil perfil(Perfil.Alturas alturas, int ya, int yb) {
			Perfil p = perfil;
			if (p == null)
				synchronized (this) {
					if ((p = perfil) == null)
						perfil = p = Perfil.calcular(this, alturas, ya, yb);
				}
			return p;
		}

		Perfil perfilPronto() {
			return perfil;
		}
	}

	private static final Map<RandomState, Malha> MALHAS = Collections.synchronizedMap(new WeakHashMap<>());

	private final long semente;
	private final DensityFunction profundidade, continentes;
	private final Map<Long, java.util.Optional<Cidade>> cidades = new ConcurrentHashMap<>();
	private final Map<Long, java.util.Optional<Rota>> rotas = new ConcurrentHashMap<>();
	private final Map<Long, float[]> relevo = new ConcurrentHashMap<>();
	private final Map<Long, Integer> pisos = new ConcurrentHashMap<>();
	private final Object trava = new Object();

	private Malha(RandomState estado, long semente) {
		this.semente = semente;
		profundidade = estado.router().depth();
		continentes = estado.router().continents();
	}

	public static Malha de(RandomState estado, long semente) {
		return MALHAS.computeIfAbsent(estado, e -> new Malha(e, semente));
	}

	static long chave(int a, int b) {
		return (long) a << 32 | b & 0xFFFFFFFFL;
	}

	private static long misturar(long s, int a, int b, int sal) {
		long h = s ^ a * 341873128712L ^ b * 132897987541L ^ sal * 0x9E3779B97F4A7C15L;
		h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
		h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
		return h ^ h >>> 31;
	}

	// ================================================================ Relevo (grade de 32 blocos, por região)

	private static final int N = REGIAO / PASSO;

	/** Altura aproximada do terreno no nó da grade; mar e lagos profundos vêm negativos. */
	private float relevo(int gx, int gz) {
		int rx = Math.floorDiv(gx, N), rz = Math.floorDiv(gz, N);
		float[] f = relevo.computeIfAbsent(chave(rx, rz), k -> {
			float[] v = new float[N * N];
			Arrays.fill(v, Float.NaN);
			return v;
		});
		int i = Math.floorMod(gz, N) * N + Math.floorMod(gx, N);
		float h = f[i]; // corrida inofensiva: o valor é sempre o mesmo
		if (Float.isNaN(h)) {
			var p = new DensityFunction.SinglePointContext(gx * PASSO, 0, gz * PASSO);
			// A "profundidade" cai 1/128 por bloco e zera na superfície média do terreno.
			h = (float) profundidade.compute(p) * 128;
			if (h < MAR - 2 || continentes.compute(p) < -0.19)
				h = -1;
			f[i] = h;
		}
		return h;
	}

	/** Relevo aproximado para desenhar mapas; negativo = água. */
	public float relevoEm(int x, int z) {
		return relevo(Math.floorDiv(x + PASSO / 2, PASSO), Math.floorDiv(z + PASSO / 2, PASSO));
	}

	// ================================================================ Cidades

	public Cidade cidade(int rx, int rz) {
		return cidades.computeIfAbsent(chave(rx, rz), k -> java.util.Optional.ofNullable(escolher(rx, rz))).orElse(null);
	}

	private Cidade escolher(int rx, int rz) {
		for (int quadras : new int[]{Urbanismo.METROPOLE, Urbanismo.CIDADE}) {
			int alcance = quadras * Urbanismo.QUADRA / 2 / PASSO + 1, folga = (Urbanismo.METROPOLE * Urbanismo.QUADRA / 2 + 96) / PASSO;
			double melhor = quadras == Urbanismo.METROPOLE ? 14 : 20;
			int bx = 0, bz = 0;
			boolean achou = false;
			for (int i = folga; i <= N - folga; i += 2)
				for (int j = folga; j <= N - folga; j += 2) {
					double n = nota(rx * N + i, rz * N + j, alcance, melhor);
					if (n < melhor) {
						melhor = n;
						bx = rx * N + i;
						bz = rz * N + j;
						achou = true;
					}
				}
			if (achou) {
				long s = misturar(semente, rx, rz, 7);
				// Centro em 8 (mod 16): os lotes ficam alinhados aos chunks.
				return new Cidade(rx, rz, bx * PASSO + 8, bz * PASSO + 8, quadras, nome(rx, rz), s);
			}
		}
		return null;
	}

	/** Quanto menor, melhor: desnível médio e água. Desiste assim que passa de {@code limite}. */
	private double nota(int gx, int gz, int alcance, double limite) {
		int n = 0, agua = 0;
		double soma = 0;
		float[] h = new float[(2 * alcance + 1) * (2 * alcance + 1)];
		int total = h.length;
		for (int i = -alcance; i <= alcance; i++)
			for (int j = -alcance; j <= alcance; j++) {
				float v = relevo(gx + i, gz + j);
				if (v < 0) {
					if (++agua > total / 4)
						return 1000;
				} else {
					h[n++] = v;
					soma += v;
				}
			}
		double media = soma / n, desvio = 0;
		for (int i = 0; i < n; i++)
			desvio += Math.abs(h[i] - media);
		return desvio / n + 30.0 * agua / total + Math.max(0, media - 95) * 0.15;
	}

	private String nome(int rx, int rz) {
		int n = NOMES.length;
		// Vizinhas (inclusive na diagonal) nunca repetem o nome.
		return NOMES[Math.floorMod(rx * 7 + rz * 17 + (int) Math.floorMod(misturar(semente, 0, 0, 3), n), n)];
	}

	/** Nomes fictícios; nenhuma cidade real é retratada. */
	static final String[] NOMES = {"Nova Esperança do Vale", "Porto da Paz", "Santa Alvorada", "Fraternópolis", "Vila Bela do Sol", "Horizonte Claro", "Águas da Serra", "Campo Sereno",
			"Bom Recomeço", "Luzeiro do Sul", "Pedra Clara", "Monte da Concórdia", "Jardim Novo", "Ribeirão Manso", "Serra do Bem-Querer", "Cidade das Acácias", "Boa União", "Várzea Alegre do Norte",
			"Porto Solidário", "Ipê Dourado", "Mirante Azul", "Sol da Manhã", "Lagoa do Encontro", "Bosque Real", "Três Caminhos", "Estância da Harmonia", "Rio das Letras", "Morro da Amizade", "Vale da Boa Vontade",
			"Nova Aliança", "Vila das Flores"};

	// ================================================================ Estradas

	/** Estrada que sai de (rx, rz) para o leste ou para o sul; null se não houver. */
	public Rota rota(int rx, int rz, boolean leste) {
		long k = chave(rx * 2 + (leste ? 1 : 0), rz);
		var r = rotas.get(k);
		if (r != null)
			return r.orElse(null);
		synchronized (trava) { // a rota do sul consulta as do leste: uma thread por vez, sem esperar em círculo
			r = rotas.get(k);
			if (r == null)
				rotas.put(k, r = java.util.Optional.ofNullable(tracar(rx, rz, leste)));
			return r.orElse(null);
		}
	}

	private Rota tracar(int rx, int rz, boolean leste) {
		Cidade a = cidade(rx, rz), b = leste ? cidade(rx + 1, rz) : cidade(rx, rz + 1);
		if (a == null || b == null)
			return null;
		int[] pa = a.portao(leste ? 1 : 2), pb = b.portao(leste ? 3 : 0);
		int dx = leste ? 1 : 0, dz = leste ? 0 : 1, reto = 72;
		// Sai e chega em linha reta; no meio, o caminho mais suave.
		int gx0 = Math.round((pa[0] + dx * reto) / (float) PASSO), gz0 = Math.round((pa[1] + dz * reto) / (float) PASSO);
		int gx1 = Math.round((pb[0] - dx * reto) / (float) PASSO), gz1 = Math.round((pb[1] - dz * reto) / (float) PASSO);
		List<Rota> evitar = new ArrayList<>();
		if (!leste)
			for (int[] o : new int[][]{{rx, rz}, {rx - 1, rz}, {rx, rz + 1}, {rx - 1, rz + 1}}) {
				Rota r = rota(o[0], o[1], true);
				if (r != null)
					evitar.add(r);
			}
		List<int[]> nos = caminho(gx0, gz0, gx1, gz1, a, b, evitar);
		if (nos == null)
			return null;
		List<double[]> p = new ArrayList<>();
		p.add(new double[]{pa[0], pa[1]});
		p.add(new double[]{pa[0] + dx * 36, pa[1] + dz * 36});
		p.add(new double[]{pa[0] + dx * reto, pa[1] + dz * reto});
		for (int i = 1; i < nos.size() - 1; i++)
			p.add(new double[]{nos.get(i)[0] * PASSO, nos.get(i)[1] * PASSO});
		p.add(new double[]{pb[0] - dx * reto, pb[1] - dz * reto});
		p.add(new double[]{pb[0] - dx * 36, pb[1] - dz * 36});
		p.add(new double[]{pb[0], pb[1]});
		return amostrar(a, b, leste, suavizar(p));
	}

	/** Corta os cantos (Chaikin), mantendo as pontas e as retas dos portões. */
	private static List<double[]> suavizar(List<double[]> p) {
		// Primeiro uma média leve tira o zigue-zague da grade.
		for (int v = 0; v < 3; v++) {
			List<double[]> q = new ArrayList<>(p);
			for (int i = 2; i < p.size() - 2; i++)
				q.set(i, new double[]{(p.get(i - 1)[0] + 2 * p.get(i)[0] + p.get(i + 1)[0]) / 4, (p.get(i - 1)[1] + 2 * p.get(i)[1] + p.get(i + 1)[1]) / 4});
			p = q;
		}
		for (int v = 0; v < 3; v++) {
			List<double[]> q = new ArrayList<>();
			q.add(p.get(0));
			for (int i = 0; i < p.size() - 1; i++) {
				double[] s = p.get(i), t = p.get(i + 1);
				q.add(new double[]{s[0] * 0.75 + t[0] * 0.25, s[1] * 0.75 + t[1] * 0.25});
				q.add(new double[]{s[0] * 0.25 + t[0] * 0.75, s[1] * 0.25 + t[1] * 0.75});
			}
			q.add(p.get(p.size() - 1));
			p = q;
		}
		return p;
	}

	private static Rota amostrar(Cidade a, Cidade b, boolean leste, List<double[]> p) {
		double total = 0;
		for (int i = 1; i < p.size(); i++)
			total += Math.hypot(p.get(i)[0] - p.get(i - 1)[0], p.get(i)[1] - p.get(i - 1)[1]);
		int n = Math.max(2, (int) Math.round(total));
		double passo = total / n, andado = 0;
		double[] x = new double[n + 1], z = new double[n + 1];
		int s = 0;
		double base = 0, comp = Math.hypot(p.get(1)[0] - p.get(0)[0], p.get(1)[1] - p.get(0)[1]);
		for (int i = 0; i <= n; i++, andado += passo) {
			while (andado > base + comp && s < p.size() - 2) {
				base += comp;
				s++;
				comp = Math.hypot(p.get(s + 1)[0] - p.get(s)[0], p.get(s + 1)[1] - p.get(s)[1]);
			}
			double t = comp == 0 ? 0 : Mth.clamp((andado - base) / comp, 0, 1);
			x[i] = Mth.lerp(t, p.get(s)[0], p.get(s + 1)[0]);
			z[i] = Mth.lerp(t, p.get(s)[1], p.get(s + 1)[1]);
		}
		return new Rota(a, b, leste, x, z);
	}

	private record No(int x, int z, double custo, double total) {
	}

	/** A* na grade de relevo: evita subidas, água, cidades e outras estradas. */
	private List<int[]> caminho(int x0, int z0, int x1, int z1, Cidade a, Cidade b, List<Rota> evitar) {
		int margem = 9, mx = Math.min(x0, x1) - margem, mz = Math.min(z0, z1) - margem, w = Math.abs(x1 - x0) + 2 * margem + 1, h = Math.abs(z1 - z0) + 2 * margem + 1;
		boolean[] fechado = new boolean[w * h];
		List<Cidade> perto = new ArrayList<>();
		for (int i = -1; i <= 2; i++)
			for (int j = -1; j <= 2; j++) {
				Cidade c = cidade(a.rx() + i, a.rz() + j);
				if (c != null)
					perto.add(c);
			}
		for (int i = 0; i < w; i++)
			for (int j = 0; j < h; j++)
				for (Cidade c : perto)
					if (Math.max(Math.abs((mx + i) * PASSO - c.x()), Math.abs((mz + j) * PASSO - c.z())) < c.raio() + Urbanismo.MEIA_RUA + 48)
						fechado[j * w + i] = true;
		for (Rota r : evitar)
			for (int k = 0; k < r.x.length; k += 8)
				for (int i = -1; i <= 1; i++)
					for (int j = -1; j <= 1; j++) {
						int gx = (int) Math.round(r.x[k] / PASSO) + i - mx, gz = (int) Math.round(r.z[k] / PASSO) + j - mz;
						if (gx >= 0 && gz >= 0 && gx < w && gz < h)
							fechado[gz * w + gx] = true;
					}
		int ini = (z0 - mz) * w + x0 - mx, fim = (z1 - mz) * w + x1 - mx;
		fechado[ini] = fechado[fim] = false;
		double[] g = new double[w * h];
		int[] veio = new int[w * h];
		Arrays.fill(g, Double.MAX_VALUE);
		g[ini] = 0;
		veio[ini] = -1;
		double reta = Math.hypot(x1 - x0, z1 - z0);
		PriorityQueue<No> fila = new PriorityQueue<>((p, q) -> Double.compare(p.total, q.total));
		fila.add(new No(x0 - mx, z0 - mz, 0, reta));
		while (!fila.isEmpty()) {
			No n = fila.poll();
			int i = n.z * w + n.x;
			if (i == fim) {
				List<int[]> r = new ArrayList<>();
				for (int k = fim; k >= 0; k = veio[k])
					r.add(new int[]{k % w + mx, k / w + mz});
				Collections.reverse(r);
				return r;
			}
			if (n.custo > g[i] || n.total > reta * 5 + 30)
				continue;
			float hn = relevo(n.x + mx, n.z + mz);
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					int x = n.x + dx, z = n.z + dz, k = z * w + x;
					if (dx == 0 && dz == 0 || x < 0 || z < 0 || x >= w || z >= h || fechado[k])
						continue;
					float v = relevo(x + mx, z + mz);
					double d = dx != 0 && dz != 0 ? 1.414 : 1;
					double c = v < 0 ? 4 : 1 + Math.abs(v - (hn < 0 ? MAR + 4 : hn)) / 7.0 + Math.max(0, v - 110) / 25.0;
					double novo = n.custo + d * c;
					if (novo < g[k]) {
						g[k] = novo;
						veio[k] = i;
						fila.add(new No(x, z, novo, novo + Math.hypot(x + mx - x1, z + mz - z1)));
					}
				}
		}
		return null;
	}

	// ================================================================ Consultas

	private static int regiao(double v) {
		return Mth.floor(v / REGIAO);
	}

	/** Cidade cujo terreno (com a encosta de {@code margem} blocos) contém o ponto; ela nunca sai da própria região. */
	public Cidade em(double x, double z, int margem) {
		Cidade c = cidade(regiao(x), regiao(z));
		return c != null && Math.max(Math.abs(x - c.x()), Math.abs(z - c.z())) <= c.raio() + Urbanismo.MEIA_RUA + margem ? c : null;
	}

	/** Estradas que podem passar por um ponto. */
	public List<Rota> rotasPerto(double x, double z) {
		int rx = regiao(x), rz = regiao(z);
		List<Rota> r = new ArrayList<>(6);
		// As rotas podem invadir a região vizinha pela margem da busca.
		for (int i = -1; i <= 1; i++)
			for (int j = -1; j <= 1; j++)
				for (boolean leste : new boolean[]{true, false}) {
					Rota t = rota(rx + i, rz + j, leste);
					if (t != null)
						r.add(t);
				}
		return r;
	}

	/** Estradas que tocam o chunk (na prática, zero ou uma). */
	public List<Rota> rotasNoChunk(int cx, int cz) {
		List<Rota> r = null;
		long k = chave(cx, cz);
		for (Rota t : rotasPerto((cx << 4) + 8, (cz << 4) + 8))
			if (t.porChunk.containsKey(k))
				(r == null ? r = new ArrayList<>(2) : r).add(t);
		return r == null ? List.of() : r;
	}

	/** O chunk (com folga em chunks) pertence a uma cidade ou estrada? Usado para afastar vilas e outras estruturas. */
	public boolean ocupado(int cx, int cz, int folga) {
		double x = (cx << 4) + 8, z = (cz << 4) + 8;
		int m = folga * 16;
		for (int i = -1; i <= 1; i++)
			for (int j = -1; j <= 1; j++) {
				Cidade c = cidade(regiao(x) + i, regiao(z) + j);
				if (c != null && Math.max(Math.abs(x - c.x()), Math.abs(z - c.z())) <= c.raio() + 48 + m)
					return true;
			}
		for (Rota r : rotasPerto(x, z))
			for (int i = 0; i < r.x.length; i += 16)
				if (Math.max(Math.abs(r.x[i] - x), Math.abs(r.z[i] - z)) <= m)
					return true;
		return false;
	}

	/** Cidades em volta, da mais perto para a mais longe. */
	public List<Cidade> perto(double x, double z, int raioRegioes) {
		List<Cidade> r = new ArrayList<>();
		for (int i = -raioRegioes; i <= raioRegioes; i++)
			for (int j = -raioRegioes; j <= raioRegioes; j++) {
				Cidade c = cidade(regiao(x) + i, regiao(z) + j);
				if (c != null)
					r.add(c);
			}
		r.sort((p, q) -> Double.compare(p.distancia(x, z), q.distancia(x, z)));
		return r;
	}

	/** Altura do chão da cidade: mediana do terreno real, a mesma para todos os chunks. */
	public int piso(Cidade c, Perfil.Alturas alturas) {
		return pisos.computeIfAbsent(chave(c.rx(), c.rz()), k -> {
			int[] v = new int[81];
			int n = 0;
			for (int i = -4; i <= 4; i++)
				for (int j = -4; j <= 4; j++)
					v[n++] = Math.max(MAR, alturas.chao(c.x() + i * c.raio() / 4, c.z() + j * c.raio() / 4));
			Arrays.sort(v);
			return Mth.clamp(v[40], MAR + 1, 200);
		});
	}

	public Integer pisoPronto(Cidade c) {
		return pisos.get(chave(c.rx(), c.rz()));
	}
}
