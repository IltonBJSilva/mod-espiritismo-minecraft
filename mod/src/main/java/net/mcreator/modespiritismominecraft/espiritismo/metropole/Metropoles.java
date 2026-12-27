package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.List;

/** Porta de entrada das cidades grandes para o resto do mod (mapa, livro, trânsito, eventos). Só no servidor. */
public final class Metropoles {
	private Metropoles() {
	}

	/** Terreno natural segundo o gerador, sem carregar chunk. */
	public static Perfil.Alturas alturas(ChunkGenerator g, LevelHeightAccessor h, RandomState e) {
		return new Perfil.Alturas() {
			public int chao(int x, int z) {
				return g.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, h, e);
			}

			public boolean agua(int x, int z) {
				return g.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, h, e) > chao(x, z);
			}
		};
	}

	/** O mapa das cidades desta dimensão, ou null onde elas não existem (mundo plano, outros planos). */
	public static Malha malha(ServerLevel l) {
		if (l.dimension() != Level.OVERWORLD && !l.dimension().identifier().getPath().equals("terra_teste") || !(l.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator)
				|| !ConfigMetropole.ligado())
			return null;
		return Malha.de(l.getChunkSource().randomState(), l.getSeed());
	}

	public static Perfil.Alturas alturas(ServerLevel l) {
		return alturas(l.getChunkSource().getGenerator(), l, l.getChunkSource().randomState());
	}

	public static int piso(ServerLevel l, Malha.Cidade c) {
		return malha(l).piso(c, alturas(l));
	}

	public static Perfil perfil(ServerLevel l, Malha.Rota r) {
		return r.perfil(alturas(l), piso(l, r.a), piso(l, r.b));
	}

	private static final java.util.Set<Object> PEDIDOS = java.util.concurrent.ConcurrentHashMap.newKeySet();

	/** Altura da cidade se já calculada; senão pede o cálculo em segundo plano e devolve null (o trânsito tenta depois). */
	public static Integer pisoOuPedir(ServerLevel l, Malha.Cidade c) {
		Malha m = malha(l);
		Integer y = m.pisoPronto(c);
		if (y == null)
			pedir(c, () -> m.piso(c, alturas(l)));
		return y;
	}

	static Perfil perfilOuPedir(ServerLevel l, Malha.Rota r) {
		Perfil p = r.perfilPronto();
		if (p == null) {
			Malha m = malha(l);
			pedir(r, () -> r.perfil(alturas(l), m.piso(r.a, alturas(l)), m.piso(r.b, alturas(l))));
		}
		return p;
	}

	private static void pedir(Object chave, Runnable conta) {
		if (PEDIDOS.add(chave))
			java.util.concurrent.CompletableFuture.runAsync(conta, net.minecraft.util.Util.backgroundExecutor()).whenComplete((v, e) -> {
				PEDIDOS.remove(chave);
				if (e != null)
					com.mojang.logging.LogUtils.getLogger().warn("[Cidades] cálculo de relevo falhou: {}", e.toString());
			});
	}

	/** Cidade grande em que o ponto está (dentro das ruas ou quarteirões), ou null. */
	public static Malha.Cidade em(ServerLevel l, BlockPos p) {
		Malha m = malha(l);
		Malha.Cidade c = m == null ? null : m.em(p.getX(), p.getZ(), 0);
		if (c == null)
			return null;
		Urbanismo u = Urbanismo.de(c);
		return u.chao(u.u(p.getX()), u.v(p.getZ())) == Urbanismo.FORA ? null : c;
	}

	/** Cidades mais próximas, da mais perto para a mais longe (até 2 regiões de distância). */
	public static List<Malha.Cidade> perto(ServerLevel l, BlockPos p) {
		Malha m = malha(l);
		return m == null ? List.of() : m.perto(p.getX(), p.getZ(), 2);
	}

	/** Onde ir numa cidade: o portão mais próximo de quem chega. */
	public static BlockPos entrada(ServerLevel l, Malha.Cidade c, BlockPos de) {
		int[] melhor = null;
		double d = 1e18;
		for (int i = 0; i < 4; i++) {
			int[] g = c.portao(i);
			double e = Math.hypot(g[0] - de.getX(), g[1] - de.getZ());
			if (e < d) {
				d = e;
				melhor = g;
			}
		}
		return new BlockPos(melhor[0], piso(l, c) + 1, melhor[1]);
	}

	/** Calçada em frente ao prédio desse tipo mais próximo, na cidade mais próxima que o tenha; null se não houver. */
	public static BlockPos predio(ServerLevel l, Modelo m, BlockPos de) {
		for (Malha.Cidade c : perto(l, de)) {
			int[] p = Urbanismo.de(c).maisPerto(m, de.getX(), de.getZ());
			if (p != null)
				return new BlockPos(p[0], piso(l, c) + 1, p[1]);
		}
		return null;
	}
}
