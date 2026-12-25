package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;

import java.util.PriorityQueue;
import java.util.List;
import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayList;

/**
 * Caminhos pela cidade (A* numa malha de {@value #CELULA} blocos tirada do traçado). Prefere as vias, aceita gramado e
 * nunca passa por água, muralha ou prédio. Só usa {@code LayoutColonia.chao}, {@code distanciaEdificio} e
 * {@code R_MURO}: acompanha qualquer traçado. Coordenadas relativas ao centro da praça. Só na thread do servidor.
 */
public final class Ruas {
	private Ruas() {
	}

	public static final int CELULA = 4;
	private static final int MAX_CELULAS = 5000;
	private static final int R = LayoutColonia.R_MURO / CELULA, LADO = 2 * R + 1;
	private static final byte RUA = 1, GRAMA = 3, NAO = 127;

	private static final byte[] CUSTO = new byte[LADO * LADO];
	private static final int[] G = new int[LADO * LADO], VEIO = new int[LADO * LADO], VISTO = new int[LADO * LADO];
	private static int rodada;

	private static byte custo(int cx, int cz) {
		if (Math.abs(cx) >= R || Math.abs(cz) >= R)
			return NAO;
		int k = (cx + R) * LADO + cz + R;
		if (CUSTO[k] == 0)
			CUSTO[k] = calcular(cx * CELULA, cz * CELULA);
		return CUSTO[k];
	}

	private static byte calcular(int dx, int dz) {
		if (LayoutColonia.distanciaEdificio(dx, dz) == 0)
			return NAO;
		return switch (LayoutColonia.chao(dx, dz)) {
			case PRACA, AVENIDA, BORDA, ALAMEDA, PONTE -> RUA;
			case GRAMA, MARGEM -> GRAMA;
			default -> NAO;
		};
	}

	/** É calçada ou rua, longe de prédios? */
	public static boolean rua(int dx, int dz) {
		return LayoutColonia.raio(dx, dz) < LayoutColonia.R_MURO - 6 && calcular(dx, dz) == RUA;
	}

	/**
	 * Pontos de passagem {dx, dz} de (x0, z0) até (x1, z1), a até uns 20 blocos um do outro; o último é o destino. Se o
	 * destino for longe demais, leva até o ponto mais próximo alcançado (a pessoa recalcula ao chegar). Vazio: sem caminho.
	 */
	public static List<int[]> rota(int x0, int z0, int x1, int z1) {
		int ix = celula(x0), iz = celula(z0), fx = celula(x1), fz = celula(z1);
		if (Math.max(Math.abs(ix), Math.abs(iz)) >= R || Math.max(Math.abs(fx), Math.abs(fz)) >= R)
			return List.of();
		if (++rodada == Integer.MAX_VALUE) {
			Arrays.fill(VISTO, 0);
			rodada = 1;
		}
		int ini = (ix + R) * LADO + iz + R, fim = (fx + R) * LADO + fz + R, melhor = ini, menor = Integer.MAX_VALUE, abertas = 0;
		PriorityQueue<long[]> fila = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
		VISTO[ini] = rodada;
		G[ini] = 0;
		VEIO[ini] = -1;
		fila.add(new long[]{0, ini, 0});
		while (!fila.isEmpty() && abertas++ < MAX_CELULAS) {
			long[] n = fila.poll();
			int k = (int) n[1];
			if (n[2] > G[k])
				continue;
			int cx = k / LADO - R, cz = k % LADO - R, h = distancia(cx - fx, cz - fz);
			if (h < menor) {
				menor = h;
				melhor = k;
			}
			if (k == fim)
				break;
			for (int d = 0; d < 9; d++) {
				int ax = d / 3 - 1, az = d % 3 - 1;
				if (ax == 0 && az == 0)
					continue;
				int nx = cx + ax, nz = cz + az, nk = (nx + R) * LADO + nz + R;
				byte c = custo(nx, nz);
				if (c == NAO && nk != fim || Math.abs(nx) >= R || Math.abs(nz) >= R)
					continue;
				if (ax != 0 && az != 0 && (custo(nx, cz) == NAO || custo(cx, nz) == NAO))
					continue; // não corta quina
				int g = G[k] + (ax != 0 && az != 0 ? 14 : 10) * (c == NAO ? 1 : c);
				if (VISTO[nk] != rodada || g < G[nk]) {
					VISTO[nk] = rodada;
					G[nk] = g;
					VEIO[nk] = k;
					fila.add(new long[]{g + distancia(nx - fx, nz - fz), nk, g});
				}
			}
		}
		if (melhor == ini && ini != fim)
			return List.of();
		List<int[]> todas = new ArrayList<>();
		for (int k = melhor; k != -1; k = VEIO[k])
			todas.add(new int[]{(k / LADO - R) * CELULA, (k % LADO - R) * CELULA});
		Collections.reverse(todas);
		List<int[]> r = new ArrayList<>();
		int ultimo = 0;
		for (int i = 1; i < todas.size() - 1; i++) {
			int[] a = todas.get(i - 1), b = todas.get(i), c = todas.get(i + 1);
			boolean curva = b[0] - a[0] != c[0] - b[0] || b[1] - a[1] != c[1] - b[1];
			if (i - ultimo >= 5 || curva && i - ultimo >= 2) {
				r.add(b);
				ultimo = i;
			}
		}
		r.add(melhor == fim ? new int[]{x1, z1} : todas.get(todas.size() - 1));
		return r;
	}

	private static int celula(int v) {
		return Math.round(v / (float) CELULA);
	}

	private static int distancia(int dx, int dz) {
		int a = Math.abs(dx), b = Math.abs(dz);
		return 10 * Math.max(a, b) + 4 * Math.min(a, b);
	}
}
