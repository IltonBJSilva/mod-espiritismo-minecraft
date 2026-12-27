package net.mcreator.modespiritismominecraft.espiritismo.gps;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Ruas e estradas como uma rede de esquinas, para o GPS achar o caminho mais curto entre dois pontos. Não olha o mundo: basta
 * conhecer as cidades (a planta de cada uma sai de {@link Urbanismo}) e o traçado das estradas entre elas.
 */
public final class Ruas {
	/** Estrada entre a cidade {@code a} (portão {@code ga}) e a {@code b} (portão {@code gb}), índices na lista de cidades. */
	public record Estrada(int a, int ga, int b, int gb, int[] x, int[] z) {
	}

	/** Trecho de rua entre duas esquinas (ou estrada inteira entre dois portões). */
	public static final class Via {
		final int a, b;
		public final double[] x, z;
		public final String nome;
		public final boolean avenida, estrada;
		final double tamanho;
		/** Em obra: 1 = com desvio, 2 = fechada (ver imprevistos.Obras). O caminho prefere outra rua. */
		public int obra;

		Via(int a, int b, double[] x, double[] z, String nome, boolean avenida, boolean estrada) {
			this.a = a;
			this.b = b;
			this.x = x;
			this.z = z;
			this.nome = nome;
			this.avenida = avenida;
			this.estrada = estrada;
			double t = 0;
			for (int i = 1; i < x.length; i++)
				t += Math.hypot(x[i] - x[i - 1], z[i] - z[i - 1]);
			tamanho = t;
		}
	}

	/** Ponto de uma via mais perto de onde se está: no segmento {@code i}, em (x, z). */
	public record Encaixe(Via via, int i, double x, double z, double distancia) {
	}

	/** Caminho pronto. {@code nomes[k]}: por onde se passa do ponto k ao k+1 (vazio fora das ruas). */
	public record Rota(double[] x, double[] z, String[] nomes) {
		/** Segmento mais perto do ponto e quanto se está longe dele: {índice, distância, x, z}. */
		public double[] onde(double px, double pz) {
			double[] r = {0, 1e18, px, pz};
			for (int i = 0; i + 1 < x.length; i++) {
				double[] q = perto(x[i], z[i], x[i + 1], z[i + 1], px, pz);
				if (q[2] < r[1] - 1e-6)
					r = new double[]{i, q[2], q[0], q[1]};
			}
			return r;
		}

		/** Quanto falta a partir de {@link #onde}. */
		public double falta(double[] onde) {
			int i = (int) onde[0];
			if (i + 1 >= x.length)
				return 0;
			double t = Math.hypot(x[i + 1] - onde[2], z[i + 1] - onde[3]);
			for (int k = i + 1; k + 1 < x.length; k++)
				t += Math.hypot(x[k + 1] - x[k], z[k + 1] - z[k]);
			return t;
		}

		/** Próxima curva: {distância até ela, sentido (-1 esquerda, 1 direita), índice do ponto}; null se é só seguir em frente. */
		public double[] curva(double[] onde) {
			int i = (int) onde[0];
			if (i + 1 >= x.length)
				return null;
			double t = Math.hypot(x[i + 1] - onde[2], z[i + 1] - onde[3]);
			for (int k = i + 1; k + 1 < x.length; k++) {
				double ax = x[k] - x[k - 1], az = z[k] - z[k - 1], bx = x[k + 1] - x[k], bz = z[k + 1] - z[k];
				double giro = Math.toDegrees(Math.atan2(ax * bz - az * bx, ax * bx + az * bz));
				if (Math.abs(giro) > 40)
					return new double[]{t, Math.signum(giro), k};
				t += Math.hypot(bx, bz);
			}
			return null;
		}
	}

	private static final int LADO = 16; // esquinas por lado de cidade, com folga
	private static final double CURVA = 10; // prefere caminhos com menos esquinas

	public final List<Malha.Cidade> cidades;
	public final List<Via> vias = new ArrayList<>();
	private final Map<Integer, List<Via>> daEsquina = new HashMap<>();

	public Ruas(List<Malha.Cidade> cidades, List<Estrada> estradas) {
		this.cidades = List.copyOf(cidades);
		for (int c = 0; c < cidades.size(); c++) {
			Urbanismo u = Urbanismo.de(cidades.get(c));
			for (int i = 0; i <= u.n; i++)
				for (int j = 0; j <= u.n; j++) {
					if (i < u.n && u.ruaH(i, j))
						rua(u, c, i, j, i + 1, j, u.nomeDaRua(false, j), j == u.n / 2);
					if (j < u.n && u.ruaV(i, j))
						rua(u, c, i, j, i, j + 1, u.nomeDaRua(true, i), i == u.n / 2);
				}
		}
		for (Estrada e : estradas) {
			int n = e.x.length;
			double[] x = new double[n + 2], z = new double[n + 2];
			for (int i = 0; i < n; i++) {
				x[i + 1] = e.x[i];
				z[i + 1] = e.z[i];
			}
			int a = portao(e.a, e.ga), b = portao(e.b, e.gb);
			double[] p = esquina(a), q = esquina(b);
			x[0] = p[0];
			z[0] = p[1];
			x[n + 1] = q[0];
			z[n + 1] = q[1];
			por(new Via(a, b, x, z, "Estrada " + cidades.get(e.a).nome() + " – " + cidades.get(e.b).nome(), false, true));
		}
	}

	private int portao(int c, int lado) {
		int n = cidades.get(c).quadras(), m = n / 2;
		return no(c, lado == 1 ? n : lado == 3 ? 0 : m, lado == 0 ? 0 : lado == 2 ? n : m);
	}

	private static int no(int c, int i, int j) {
		return (c * LADO + i) * LADO + j;
	}

	private double[] esquina(int no) {
		Urbanismo u = Urbanismo.de(cidades.get(no / LADO / LADO));
		return new double[]{u.mundoX(no / LADO % LADO * Urbanismo.QUADRA), u.mundoZ(no % LADO * Urbanismo.QUADRA)};
	}

	private void rua(Urbanismo u, int c, int i, int j, int i2, int j2, String nome, boolean avenida) {
		int q = Urbanismo.QUADRA;
		por(new Via(no(c, i, j), no(c, i2, j2), new double[]{u.mundoX(i * q), u.mundoX(i2 * q)}, new double[]{u.mundoZ(j * q), u.mundoZ(j2 * q)}, nome, avenida, false));
	}

	private void por(Via v) {
		vias.add(v);
		daEsquina.computeIfAbsent(v.a, k -> new ArrayList<>(4)).add(v);
		daEsquina.computeIfAbsent(v.b, k -> new ArrayList<>(4)).add(v);
	}

	private static final double[] OBRA = {0, 120, 2000};

	/** Marca a rua entre estas duas esquinas como em obra ({@code 0}: livre). */
	public void obra(double ax, double az, double bx, double bz, int estado) {
		for (Via v : vias)
			if (!v.estrada && Math.abs(Math.min(v.x[0], v.x[1]) - Math.min(ax, bx)) + Math.abs(Math.max(v.x[0], v.x[1]) - Math.max(ax, bx)) + Math.abs(Math.min(v.z[0], v.z[1]) - Math.min(az, bz))
					+ Math.abs(Math.max(v.z[0], v.z[1]) - Math.max(az, bz)) < 4)
				v.obra = estado;
	}

	static double[] perto(double ax, double az, double bx, double bz, double px, double pz) {
		double dx = bx - ax, dz = bz - az, c = dx * dx + dz * dz, t = c == 0 ? 0 : Math.clamp(((px - ax) * dx + (pz - az) * dz) / c, 0, 1);
		double x = ax + dx * t, z = az + dz * t;
		return new double[]{x, z, Math.hypot(px - x, pz - z)};
	}

	/** Via mais perto do ponto, ou null se não há nenhuma. */
	public Encaixe encaixar(double px, double pz) {
		Encaixe r = null;
		for (Via v : vias)
			for (int i = 0; i + 1 < v.x.length; i++) {
				double[] q = perto(v.x[i], v.z[i], v.x[i + 1], v.z[i + 1], px, pz);
				if (r == null || q[2] < r.distancia)
					r = new Encaixe(v, i, q[0], q[1], q[2]);
			}
		return r;
	}

	/** Chegada a uma esquina: por qual via, vindo de qual outra chegada. */
	private record Passo(int no, Via via, Passo antes, double custo, double total) {
	}

	private static double rumo(Via v, boolean paraB, boolean chegando) {
		int n = v.x.length, i = paraB == chegando ? n - 2 : 0;
		double s = paraB ? 1 : -1;
		return Math.atan2((v.z[i + 1] - v.z[i]) * s, (v.x[i + 1] - v.x[i]) * s);
	}

	/** Caminho pelas ruas de (ax, az) a (bx, bz); em linha reta quando não há rua que ajude. */
	public Rota rota(double ax, double az, double bx, double bz) {
		Encaixe de = encaixar(ax, az), para = encaixar(bx, bz);
		double direto = Math.hypot(bx - ax, bz - az);
		if (de == null || direto <= de.distancia + para.distancia + 6)
			return reta(ax, az, bx, bz);
		List<double[]> p = new ArrayList<>();
		List<String> nomes = new ArrayList<>();
		p.add(new double[]{ax, az});
		if (de.via == para.via) {
			boolean frente = para.i > de.i || para.i == de.i && Math.hypot(para.x - de.via.x[de.i], para.z - de.via.z[de.i]) >= Math.hypot(de.x - de.via.x[de.i], de.z - de.via.z[de.i]);
			ponto(p, nomes, de.x, de.z, "");
			if (frente)
				for (int k = de.i + 1; k <= para.i; k++)
					ponto(p, nomes, de.via.x[k], de.via.z[k], de.via.nome);
			else
				for (int k = de.i; k > para.i; k--)
					ponto(p, nomes, de.via.x[k], de.via.z[k], de.via.nome);
			ponto(p, nomes, para.x, para.z, de.via.nome);
			ponto(p, nomes, bx, bz, "");
			return pronta(p, nomes);
		}
		Passo fim = procurar(de, para);
		if (fim == null)
			return reta(ax, az, bx, bz);
		List<Passo> passos = new ArrayList<>();
		for (Passo q = fim; q != null; q = q.antes)
			passos.addFirst(q);
		ponto(p, nomes, de.x, de.z, "");
		for (int k = 0; k < passos.size(); k++) {
			Passo q = passos.get(k);
			Via v = q.via;
			boolean paraB = q.no == v.b;
			int i = k > 0 ? paraB ? 1 : v.x.length - 2 : paraB ? de.i + 1 : de.i;
			for (; i >= 0 && i < v.x.length; i += paraB ? 1 : -1)
				ponto(p, nomes, v.x[i], v.z[i], v.nome);
		}
		Via v = para.via;
		if (fim.no == v.a)
			for (int i = 1; i <= para.i; i++)
				ponto(p, nomes, v.x[i], v.z[i], v.nome);
		else
			for (int i = v.x.length - 2; i > para.i; i--)
				ponto(p, nomes, v.x[i], v.z[i], v.nome);
		ponto(p, nomes, para.x, para.z, v.nome);
		ponto(p, nomes, bx, bz, "");
		return pronta(p, nomes);
	}

	private Passo procurar(Encaixe de, Encaixe para) {
		PriorityQueue<Passo> fila = new PriorityQueue<>((p, q) -> Double.compare(p.total, q.total));
		Map<Long, Double> visto = new HashMap<>();
		for (int no : new int[]{de.via.a, de.via.b}) {
			double c = ate(de, no);
			fila.add(new Passo(no, de.via, null, c, c + faltaReta(no, para)));
		}
		Passo melhor = null;
		double custo = 1e18;
		while (!fila.isEmpty()) {
			Passo p = fila.poll();
			if (p.total >= custo)
				break;
			if (visto.putIfAbsent((long) p.no << 32 | System.identityHashCode(p.via) & 0xFFFFFFFFL, p.custo) != null)
				continue;
			double chega = rumo(p.via, p.no == p.via.b, true);
			if (p.no == para.via.a || p.no == para.via.b) {
				double c = p.custo + ate(para, p.no) + giro(chega, rumo(para.via, p.no == para.via.a, false));
				if (p.via != para.via && c < custo) {
					custo = c;
					melhor = p;
				}
			}
			for (Via v : daEsquina.get(p.no)) {
				if (v == p.via)
					continue;
				boolean paraB = p.no == v.a;
				int outro = paraB ? v.b : v.a;
				double c = p.custo + v.tamanho + OBRA[v.obra] + giro(chega, rumo(v, paraB, false));
				fila.add(new Passo(outro, v, p, c, c + faltaReta(outro, para)));
			}
		}
		return melhor;
	}

	private static double giro(double a, double b) {
		return Math.cos(a - b) < 0.75 ? CURVA : 0;
	}

	private double faltaReta(int no, Encaixe e) {
		double[] p = esquina(no);
		return Math.hypot(p[0] - e.x, p[1] - e.z);
	}

	/** Da esquina {@code no} até o encaixe, pela própria via. */
	private static double ate(Encaixe e, int no) {
		Via v = e.via;
		double t = Math.hypot(e.x - v.x[e.i], e.z - v.z[e.i]);
		for (int i = 0; i < e.i; i++)
			t += Math.hypot(v.x[i + 1] - v.x[i], v.z[i + 1] - v.z[i]);
		return no == v.a ? t : v.tamanho - t;
	}

	private static void ponto(List<double[]> p, List<String> nomes, double x, double z, String nome) {
		double[] u = p.getLast();
		if (Math.hypot(u[0] - x, u[1] - z) < 0.05)
			return;
		p.add(new double[]{x, z});
		nomes.add(nome);
	}

	private static Rota reta(double ax, double az, double bx, double bz) {
		return new Rota(new double[]{ax, bx}, new double[]{az, bz}, new String[]{""});
	}

	private static Rota pronta(List<double[]> p, List<String> nomes) {
		return new Rota(p.stream().mapToDouble(q -> q[0]).toArray(), p.stream().mapToDouble(q -> q[1]).toArray(), nomes.toArray(String[]::new));
	}

	/** Uma amostra a cada {@code passo} blocos, com a última garantida. */
	public static int[] amostrar(double[] v, int passo) {
		int n = (v.length - 1) / passo + 1;
		int[] r = new int[n + ((v.length - 1) % passo == 0 ? 0 : 1)];
		Arrays.setAll(r, i -> (int) Math.round(v[Math.min(i * passo, v.length - 1)]));
		return r;
	}
}
