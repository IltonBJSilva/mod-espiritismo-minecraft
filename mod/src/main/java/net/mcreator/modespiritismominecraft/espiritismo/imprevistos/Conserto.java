package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.util.RandomSource;

/** O serviço no armário de energia: ligar cada fio ao borne da mesma cor. A mesma conta vale na tela e no servidor. */
public final class Conserto {
	public static final int FIOS = 5;

	private Conserto() {
	}

	/** Cor do borne em cada posição da direita. */
	public static int[] bornes(int semente) {
		int[] v = new int[FIOS];
		for (int k = 0; k < FIOS; k++)
			v[k] = k;
		RandomSource r = RandomSource.create(semente * 31L + 7);
		do
			for (int k = FIOS - 1; k > 0; k--) {
				int o = r.nextInt(k + 1), x = v[k];
				v[k] = v[o];
				v[o] = x;
			}
		while (v[0] == 0 && v[1] == 1); // nunca sai já arrumado
		return v;
	}

	/** {@code ligados[k]}: posição da direita em que o fio de cor k foi ligado. */
	public static boolean certo(int semente, int[] ligados) {
		if (ligados == null || ligados.length != FIOS)
			return false;
		int[] b = bornes(semente);
		for (int k = 0; k < FIOS; k++)
			if (ligados[k] < 0 || ligados[k] >= FIOS || b[ligados[k]] != k)
				return false;
		return true;
	}
}
