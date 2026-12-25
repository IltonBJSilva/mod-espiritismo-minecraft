package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Caminhos do aeróbus, só geometria (coordenadas relativas ao centro da colônia). Não conhece o traçado: procura o
 * caminho mais barato (A*) numa grade sobre {@link LayoutColonia}, preferindo o meio das vias e evitando prédios. Assim
 * continua valendo se a cidade mudar de forma, de tamanho ou de estações. Depende só de:
 * {@code linhasAerobus()/destinosAerobus()}, {@code pontosRelativos()} (ponto da estação), {@code chao(dx, dz)} e
 * {@code distanciaEdificio(dx, dz)}.
 * <p>
 * As quinas são suavizadas e o carro anda na "mão direita" da via, para dois veículos se cruzarem sem se atravessar.
 */
public final class RotaAerobus {
	/** Deslocamento para a direita do eixo da via. */
	public static final double MAO = 2.0;
	/** Lado da célula da grade de busca. */
	private static final int CEL = 4;
	private static final int SUAVE = 9;
	private static final Map<String, double[][]> CACHE = new ConcurrentHashMap<>();
	private static final Set<String> CALCULANDO = ConcurrentHashMap.newKeySet();
	private static Map<String, BlockPos> pontos;
	private static byte[] custos;
	private static int meia, lado;

	private RotaAerobus() {
	}

	private static synchronized Map<String, BlockPos> pontos() {
		if (pontos == null)
			pontos = LayoutColonia.pontosRelativos();
		return pontos;
	}

	/** Centro da estação (o atril), relativo ao centro da colônia. */
	public static double[] centro(String estacao) {
		BlockPos a = Aerobus.atrilDe(pontos().get(estacao));
		return new double[]{a.getX() + 0.5, a.getZ() + 0.5};
	}

	/** {xs, zs} do centro de uma estação ao da outra, com pontos a cada bloco. */
	public static double[][] entre(String de, String para) {
		double[][] r = CACHE.get(de + ">" + para);
		return r != null ? r : calcular(de, para);
	}

	/** O mesmo caminho se já foi calculado; senão começa a calcular em segundo plano (cidade grande) e devolve null. */
	public static double[][] sePronta(String de, String para) {
		String k = de + ">" + para;
		double[][] r = CACHE.get(k);
		if (r == null && CALCULANDO.add(k))
			CompletableFuture.runAsync(() -> {
				try {
					calcular(de, para);
				} finally {
					CALCULANDO.remove(k);
				}
			});
		return r;
	}

	private static synchronized double[][] calcular(String de, String para) {
		return CACHE.computeIfAbsent(de + ">" + para, k -> acabar(buscar(centro(de), centro(para)), true));
	}

	// ================================================================ Grade

	private static void prepararGrade() {
		if (custos != null)
			return;
		double r = 0;
		for (String e : LayoutColonia.destinosAerobus().keySet()) {
			double[] c = centro(e);
			r = Math.max(r, Math.max(Math.abs(c[0]), Math.abs(c[1])));
		}
		meia = (int) Math.ceil(r / CEL) + 6;
		lado = 2 * meia + 1;
		custos = new byte[lado * lado]; // 0 = ainda não calculado
	}

	private static boolean via(int x, int z) {
		return switch (LayoutColonia.chao(x, z)) {
			case AVENIDA, PONTE, PRACA -> true;
			default -> false;
		};
	}

	/** Custo por bloco na célula, em oitavos (8 = meio da via). Ponto único para preferir corredores aéreos próprios. */
	private static int custo(int k) {
		if (custos[k] == 0) {
			int x = (k % lado - meia) * CEL, z = (k / lado - meia) * CEL;
			int c = 8;
			if (!via(x, z))
				c += 14;
			for (int d = -1; d <= 1; d += 2) {
				c += via(x + 5 * d, z) ? 0 : 2;
				c += via(x, z + 5 * d) ? 0 : 2;
			}
			int e = LayoutColonia.distanciaEdificio(x, z);
			if (e <= 5)
				c += e == 0 ? 70 : 24;
			custos[k] = (byte) c;
		}
		return custos[k];
	}

	private static int celula(double[] p) {
		return ((int) Math.round(p[1] / CEL) + meia) * lado + (int) Math.round(p[0] / CEL) + meia;
	}

	private record Passo(int k, float f) {
	}

	private static List<double[]> buscar(double[] a, double[] b) {
		prepararGrade();
		int ini = celula(a), fim = celula(b), fx = fim % lado, fz = fim / lado;
		float[] g = new float[lado * lado];
		int[] antes = new int[lado * lado];
		Arrays.fill(g, Float.MAX_VALUE);
		Arrays.fill(antes, -1);
		PriorityQueue<Passo> fila = new PriorityQueue<>((p, q) -> Float.compare(p.f(), q.f()));
		g[ini] = 0;
		fila.add(new Passo(ini, 0));
		boolean[] feito = new boolean[lado * lado];
		while (!fila.isEmpty()) {
			int k = fila.poll().k();
			if (feito[k])
				continue;
			feito[k] = true;
			if (k == fim)
				break;
			int x = k % lado, z = k / lado;
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					int nx = x + dx, nz = z + dz;
					if (dx == 0 && dz == 0 || nx < 0 || nz < 0 || nx >= lado || nz >= lado)
						continue;
					int n = nz * lado + nx;
					float d = dx != 0 && dz != 0 ? 1.4142F : 1;
					float ng = g[k] + d * (custo(k) + custo(n)) / 2;
					if (ng < g[n] - 1e-4F) {
						g[n] = ng;
						antes[n] = k;
						fila.add(new Passo(n, ng + 8 * (float) Math.hypot(nx - fx, nz - fz)));
					}
				}
		}
		List<double[]> nos = new ArrayList<>();
		for (int k = antes[fim]; k != -1 && k != ini; k = antes[k])
			nos.add(0, new double[]{(k % lado - meia) * CEL + 0.5, (k / lado - meia) * CEL + 0.5});
		List<double[]> p = new ArrayList<>();
		p.add(a.clone());
		for (double[] n : nos)
			reta(p, n);
		reta(p, b);
		return p;
	}

	private static void reta(List<double[]> p, double[] b) {
		double[] a = p.get(p.size() - 1);
		int n = Math.max(1, (int) Math.ceil(Math.hypot(b[0] - a[0], b[1] - a[1])));
		for (int k = 1; k <= n; k++)
			p.add(new double[]{a[0] + (b[0] - a[0]) * k / n, a[1] + (b[1] - a[1]) * k / n});
	}

	/**
	 * Desvio pedido em viagem: segue o caminho atual do índice {@code i} até {@code j} (perto da estação) e dali vai
	 * reto até o centro dela. O começo fica exatamente onde o carro está.
	 */
	public static double[][] desvio(double[][] atual, int i, int j, double x, double z, String estacao) {
		List<double[]> p = new ArrayList<>();
		p.add(new double[]{x, z});
		for (int k = i + 1; k <= j; k++)
			p.add(new double[]{atual[0][k], atual[1][k]});
		reta(p, centro(estacao));
		return acabar(p, false);
	}

	/** Suaviza (média móvel, com as pontas fixas), põe na mão direita e refaz os pontos com passo constante. */
	private static double[][] acabar(List<double[]> p, boolean mao) {
		int n = p.size();
		double[] x = new double[n], z = new double[n];
		for (int i = 0; i < n; i++) {
			x[i] = p.get(i)[0];
			z[i] = p.get(i)[1];
		}
		for (int vez = 0; vez < (mao ? 3 : 1); vez++) {
			x = media(x);
			z = media(z);
		}
		if (mao) {
			double[] mx = x.clone(), mz = z.clone();
			for (int i = 1; i < n - 1; i++) {
				double tx = x[Math.min(n - 1, i + 3)] - x[Math.max(0, i - 3)], tz = z[Math.min(n - 1, i + 3)] - z[Math.max(0, i - 3)];
				double d = Math.max(1e-6, Math.hypot(tx, tz));
				double q = MAO * Math.min(1, Math.min(i, n - 1 - i) / 14.0);
				// direita de quem anda em (tx, tz), com x para leste e z para sul
				mx[i] = x[i] - tz / d * q;
				mz[i] = z[i] + tx / d * q;
			}
			x = media(mx);
			z = media(mz);
		}
		double total = 0;
		double[] ac = new double[n];
		for (int i = 1; i < n; i++)
			ac[i] = total += Math.hypot(x[i] - x[i - 1], z[i] - z[i - 1]);
		int m = Math.max(2, (int) Math.round(total) + 1);
		double[][] r = new double[2][m];
		for (int k = 0, i = 0; k < m; k++) {
			double s = total * k / (m - 1);
			while (i < n - 2 && ac[i + 1] < s)
				i++;
			double seg = ac[i + 1] - ac[i], t = seg < 1e-9 ? 0 : Math.clamp((s - ac[i]) / seg, 0, 1);
			r[0][k] = x[i] + (x[i + 1] - x[i]) * t;
			r[1][k] = z[i] + (z[i + 1] - z[i]) * t;
		}
		return r;
	}

	private static double[] media(double[] v) {
		int n = v.length;
		double[] r = new double[n];
		for (int i = 0; i < n; i++) {
			int w = Math.min(SUAVE, Math.min(i, n - 1 - i));
			double s = 0;
			for (int k = i - w; k <= i + w; k++)
				s += v[k];
			r[i] = s / (2 * w + 1);
		}
		return r;
	}
}
