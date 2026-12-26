package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.minecraft.util.Mth;

/**
 * Perfil de uma estrada: em cada amostra da {@link Malha.Rota}, a altura da pista em meios blocos (rampas suaves com
 * lajes) e o tipo de obra. A inclinação nunca passa de um bloco a cada {@link #RAMPA}.
 */
public final class Perfil {
	public static final byte TERRA = 0, PONTE = 1, TUNEL = 2;
	static final double RAMPA = 6;

	/** Terreno natural, sem carregar chunk. {@code chao}: último bloco sólido; {@code agua}: há água por cima dele. */
	public interface Alturas {
		int chao(int x, int z);

		boolean agua(int x, int z);
	}

	/** Altura da superfície da pista (topo) em meios blocos: 2 * y do bloco cheio + 2. */
	public final int[] meios;
	public final byte[] obra;

	private Perfil(int[] meios, byte[] obra) {
		this.meios = meios;
		this.obra = obra;
	}

	/** y dos pés de quem está na pista. */
	public double altura(int i) {
		return meios[i] / 2.0;
	}

	static Perfil calcular(Malha.Rota r, Alturas t, int ya, int yb) {
		int n = r.tamanho(), passo = 8, m = (n - 1) / passo + 2;
		double[] h = new double[m], min = new double[m];
		boolean[] agua = new boolean[m];
		for (int i = 0; i < m; i++) {
			int k = Math.min(n - 1, i * passo), x = Mth.floor(r.x[k]), z = Mth.floor(r.z[k]);
			int c = t.chao(x, z);
			agua[i] = t.agua(x, z);
			h[i] = agua[i] ? Math.max(Malha.MAR + 4, c) : Math.max(Malha.MAR, c);
			min[i] = agua[i] ? Malha.MAR + 3 : Malha.MAR;
		}
		double d = passo / RAMPA;
		double[] alto = h.clone(), baixo = h.clone(), piso = min.clone();
		for (int i = 1; i < m; i++) {
			alto[i] = Math.max(alto[i], alto[i - 1] - d);
			baixo[i] = Math.min(baixo[i], baixo[i - 1] + d);
			piso[i] = Math.max(piso[i], piso[i - 1] - d);
		}
		for (int i = m - 2; i >= 0; i--) {
			alto[i] = Math.max(alto[i], alto[i + 1] - d);
			baixo[i] = Math.min(baixo[i], baixo[i + 1] + d);
			piso[i] = Math.max(piso[i], piso[i + 1] - d);
		}
		double[] p = new double[m];
		for (int i = 0; i < m; i++) {
			p[i] = Math.max((alto[i] + baixo[i]) / 2, piso[i]);
			// As pontas encaixam no chão das cidades, com um trecho plano de saída.
			double la = Math.max(0, i - 3) * d, lb = Math.max(0, m - 1 - i - 3) * d;
			p[i] = Mth.clamp(p[i], ya - la, ya + la);
			p[i] = Mth.clamp(p[i], yb - lb, yb + lb);
		}
		int[] meios = new int[n];
		byte[] obra = new byte[n];
		for (int i = 0; i < n; i++) {
			int a = Math.min(m - 1, i / passo), b = Math.min(m - 1, a + 1);
			double f = i % passo / (double) passo, y = Mth.lerp(f, p[a], p[b]), nat = Mth.lerp(f, h[a], h[b]);
			meios[i] = (int) Math.round(y * 2) + 2;
			boolean pontas = i < 40 || i > n - 41;
			obra[i] = pontas ? TERRA : agua[a] || agua[b] || y - nat > 6 ? PONTE : nat - y > 11 ? TUNEL : TERRA;
		}
		return new Perfil(meios, obra);
	}
}
