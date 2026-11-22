package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;

import java.util.Map;
import java.util.HashMap;

/**
 * Registro de regiões do Umbral 2.0: qual região contém uma posição (por geometria determinística da seed; os
 * biomas próprios {@code umbral_vale}/{@code umbral_colonia} são a identidade visual aplicada na construção) e o
 * risco efetivo (PROMPT §26.5; GAMEPLAY §3). A moralidade NÃO entra no risco.
 */
public final class Regioes {
	/** Raio da faixa 0 (Campos de Chegada) ao redor do Posto Central. */
	public static final int RAIO_CAMPOS = 150;

	private static final Map<Long, LayoutVale> CACHE = new HashMap<>();

	private Regioes() {
	}

	public static LayoutVale layout(long seed) {
		synchronized (CACHE) {
			return CACHE.computeIfAbsent(seed, LayoutVale::planejar);
		}
	}

	public static LayoutVale layout(ServerLevel level) {
		return layout(level.getSeed());
	}

	/**
	 * Regra pura: região de (x, z) dado o layout. {@code valeAtivo} = Vale habilitado e já iniciado (senão a área
	 * continua sendo Umbral comum, e nada leva a ele). A Colônia e o Mirante só existem com o Vale ativo.
	 */
	public static Regiao regiaoEm(LayoutVale l, double x, double z, boolean valeAtivo) {
		if (valeAtivo) {
			if (l.naColonia(x, z))
				return Regiao.COLONIA;
			if (l.noMirante(x, z))
				return Regiao.MIRANTE;
			if (l.dentroDoVale(x, z))
				return Regiao.VALE;
			if (l.noCorredor(x, z, -1))
				return Regiao.DESFILADEIRO;
			if (l.noCorredor(x, z, +1) || l.noParedao(x, z))
				return Regiao.VALE; // Trilha dos Lírios e paredões fazem parte do Vale
		}
		return x * x + z * z <= (double) RAIO_CAMPOS * RAIO_CAMPOS ? Regiao.CAMPOS : Regiao.CHARCOS;
	}

	/** Vale habilitado no servidor e com a obra já iniciada neste Level? */
	public static boolean valeAtivo(ServerLevel level) {
		return ConfigUmbral2.valeHabilitado() && ObrasUmbral2.iniciada(level, ObrasUmbral2.VALE);
	}

	/** Região da posição; {@code null} fora do Umbral. */
	public static Regiao regiaoEm(Level level, BlockPos pos) {
		if (!(level instanceof ServerLevel sl) || sl.dimension() != Planos.UMBRAL)
			return null;
		return regiaoEm(layout(sl), pos.getX() + 0.5, pos.getZ() + 0.5, valeAtivo(sl));
	}

	/** Região atual do jogador (sincronizada; funciona no cliente). */
	public static Regiao atual(Player p) {
		return Regiao.porIndice(p.getData(RegistroUmbral2.REGIAO));
	}

	/**
	 * Risco efetivo 0–5 (GAMEPLAY §3): risco narrativo da região, +1 perturbação ≥ 50, +1 alguma necessidade ≥ 70,
	 * +1 longe do auxílio além do esperado, −1 acompanhado. Moralidade não entra. Regra pura.
	 */
	public static int risco(Regiao r, int perturbacao, int maiorNecessidade, double distanciaAuxilio, boolean acompanhado) {
		if (r == null)
			return 0;
		int v = r.risco;
		if (perturbacao >= 50)
			v++;
		if (maiorNecessidade >= 70)
			v++;
		if (r.distAuxilioMax > 0 && distanciaAuxilio > r.distAuxilioMax)
			v++;
		if (acompanhado)
			v--;
		return Math.clamp(v, 0, 5);
	}
}
