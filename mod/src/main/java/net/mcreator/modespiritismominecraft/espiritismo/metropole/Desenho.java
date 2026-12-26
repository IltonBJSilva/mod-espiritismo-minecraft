package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;

/**
 * Desenha cidades grandes e estradas num chunk, em duas passagens da geração: {@link #preparar} (antes das plantas)
 * nivela o terreno, abre as estradas e deixa o chão da cidade de pedra, onde nada brota; {@link #terminar} (depois de
 * tudo) põe ruas, jardins, prédios e gente. Cada chunk só escreve em si mesmo.
 */
public final class Desenho {
	private static final int F = Block.UPDATE_CLIENTS;
	private static final BlockState AR = Blocks.AIR.defaultBlockState(), TERRA = Blocks.DIRT.defaultBlockState(), PEDRA = Blocks.STONE.defaultBlockState(), GRAMA = Blocks.GRASS_BLOCK.defaultBlockState();

	private Desenho() {
	}

	// ================================================================ Terreno

	private static boolean solido(BlockState s) {
		return !s.isAir() && s.getFluidState().isEmpty() && !s.canBeReplaced() && !s.is(BlockTags.LEAVES) && !s.is(BlockTags.LOGS) && !s.is(Blocks.ICE) && !s.is(Blocks.SNOW);
	}

	/** Altura do topo escrito (inclui água) numa coluna. */
	private static int topo(WorldGenLevel l, int x, int z) {
		return Math.max(l.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z)) - 1;
	}

	/** Último bloco firme da coluna, a partir de {@code y}. */
	private static int firme(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int y, int z) {
		p.set(x, y, z);
		while (p.getY() > l.getMinY() + 1 && !solido(l.getBlockState(p)))
			p.move(Direction.DOWN);
		return p.getY();
	}

	private static void por(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int y, int z, BlockState s) {
		p.set(x, y, z);
		if (l.getBlockState(p) != s)
			l.setBlock(p, s, F);
	}

	/** Deixa a coluna com {@code cobertura} em {@code y}: corta o que passa e aterra o que falta. */
	private static void nivelar(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int z, int topo, int firme, int y, BlockState cobertura, BlockState recheio) {
		for (int k = topo; k > y; k--)
			por(l, p, x, k, z, AR);
		por(l, p, x, y, z, cobertura);
		for (int k = y - 1; k > firme || k > y - 4 && k > l.getMinY(); k--)
			por(l, p, x, k, z, recheio);
	}

	public static boolean toca(Malha m, int cx, int cz) {
		return m.em((cx << 4) + 8, (cz << 4) + 8, Urbanismo.ENCOSTA + 8) != null || !m.rotasNoChunk(cx, cz).isEmpty();
	}

	/** Primeira passagem. */
	public static boolean preparar(WorldGenLevel l, Malha m, Perfil.Alturas alturas, int cx, int cz) {
		int bx = cx << 4, bz = cz << 4;
		Malha.Cidade c = m.em(bx + 8, bz + 8, Urbanismo.ENCOSTA + 8);
		var rotas = m.rotasNoChunk(cx, cz);
		if (c == null && rotas.isEmpty())
			return false;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		Urbanismo u = c == null ? null : Urbanismo.de(c);
		if (c != null) {
			int piso = m.piso(c, alturas);
			for (int x = bx; x < bx + 16; x++)
				for (int z = bz; z < bz + 16; z++) {
					double d = u.distancia(u.u(x), u.v(z));
					if (d > Urbanismo.ENCOSTA)
						continue;
					int topo = topo(l, x, z), firme = firme(l, p, x, topo, z);
					if (d == 0) {
						nivelar(l, p, x, z, topo, firme, piso, PEDRA, PEDRA);
						continue;
					}
					double t = d / Urbanismo.ENCOSTA;
					int alvo = (int) Math.round(Mth.lerp(t * t * (3 - 2 * t), piso, firme));
					if (alvo == firme)
						continue;
					BlockState capa = l.getBlockState(p.set(x, firme, z));
					if (firme < Malha.MAR - 1 && alvo >= Malha.MAR - 1 || !capa.is(BlockTags.DIRT) && !capa.is(BlockTags.SAND))
						capa = alvo < Malha.MAR ? Blocks.SAND.defaultBlockState() : GRAMA;
					if (alvo > firme) {
						for (int k = firme + 1; k < alvo; k++)
							por(l, p, x, k, z, TERRA);
						por(l, p, x, alvo, z, capa);
					} else
						nivelar(l, p, x, z, topo, firme, alvo, capa, TERRA);
				}
		}
		for (Malha.Rota r : rotas)
			estrada(l, r, r.perfil(alturas, m.piso(r.a, alturas), m.piso(r.b, alturas)), cx, cz, u);
		return true;
	}

	// ================================================================ Estrada

	private static final double MEIA_PISTA = 5;

	private static void estrada(WorldGenLevel l, Malha.Rota r, Perfil perfil, int cx, int cz, Urbanismo u) {
		int[] am = r.porChunk.get(Malha.chave(cx, cz));
		if (am == null)
			return;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		BlockState asfalto = RegistroMetropole.ASFALTO.get().defaultBlockState(), laje = RegistroMetropole.LAJE.get().defaultBlockState(), faixa = RegistroMetropole.AMARELO.get().defaultBlockState();
		for (int x = cx << 4; x < (cx << 4) + 16; x++)
			for (int z = cz << 4; z < (cz << 4) + 16; z++) {
				if (u != null && u.chao(u.u(x), u.v(z)) != Urbanismo.FORA)
					continue;
				double melhor = 1e9;
				int i = 0;
				for (int k : am) {
					double d = Mth.square(r.x[k] - x - 0.5) + Mth.square(r.z[k] - z - 0.5);
					if (d < melhor) {
						melhor = d;
						i = k;
					}
				}
				double d = Math.sqrt(melhor);
				if (d > 22 || (i == 0 || i == r.x.length - 1) && d > 7)
					continue;
				int meios = perfil.meios[i], y = Math.floorDiv(meios, 2) - 1;
				boolean meia = (meios & 1) != 0;
				byte obra = perfil.obra[i];
				int topo = topo(l, x, z);
				if (d <= MEIA_PISTA + 1.2) {
					boolean borda = d > MEIA_PISTA;
					BlockState piso = borda ? Blocks.SMOOTH_STONE.defaultBlockState() : d < 0.75 && i % 8 < 4 && !meia ? faixa : asfalto;
					int firme = firme(l, p, x, topo, z);
					if (obra == Perfil.TUNEL) {
						for (int k = y + 1; k <= y + 7; k++)
							por(l, p, x, k, z, borda ? Blocks.STONE_BRICKS.defaultBlockState() : AR);
						por(l, p, x, y + 8, z, i % 10 == 0 && d < 1 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
						por(l, p, x, y, z, piso);
						for (int k = y - 1; k > y - 3; k--)
							por(l, p, x, k, z, PEDRA);
						if (meia && !borda)
							por(l, p, x, y + 1, z, laje);
						continue;
					}
					if (obra == Perfil.PONTE) {
						for (int k = Math.max(topo, y + 1); k > y; k--)
							por(l, p, x, k, z, AR);
						por(l, p, x, y, z, piso);
						por(l, p, x, y - 1, z, Blocks.STONE_BRICKS.defaultBlockState());
						if (borda) {
							por(l, p, x, y + 1, z, Blocks.STONE_BRICKS.defaultBlockState());
							por(l, p, x, y + 2, z, Blocks.STONE_BRICK_WALL.defaultBlockState());
						} else if (meia)
							por(l, p, x, y + 1, z, laje);
						if (i % 20 < 2 && d > 2.5 && d < 5) // pilares
							for (int k = y - 2; k > firme(l, p, x, y - 2, z);) {
								por(l, p, x, k, z, Blocks.STONE_BRICKS.defaultBlockState());
								k--;
								if (k <= l.getMinY() + 1 || solido(l.getBlockState(p.set(x, k, z))))
									break;
							}
						continue;
					}
					nivelar(l, p, x, z, topo, firme, y, piso, PEDRA);
					if (meia)
						por(l, p, x, y + 1, z, borda ? Blocks.SMOOTH_STONE_SLAB.defaultBlockState() : laje);
				} else if (obra == Perfil.TERRA) {
					// Barrancos e aterros suaves dos dois lados.
					int firme = firme(l, p, x, topo, z);
					int max = y + (int) ((d - 6) / 1.1), min = y - (int) ((d - 6) / 1.4);
					if (firme > max || firme < min && firme >= Malha.MAR - 6) {
						BlockState capa = l.getBlockState(p.set(x, firme, z));
						if (!capa.is(BlockTags.DIRT) && !capa.is(BlockTags.SAND))
							capa = GRAMA;
						int alvo = Mth.clamp(firme, min, max);
						if (alvo > firme) {
							for (int k = firme + 1; k < alvo; k++)
								por(l, p, x, k, z, TERRA);
							por(l, p, x, alvo, z, alvo < Malha.MAR - 1 && capa.is(Blocks.GRASS_BLOCK) ? TERRA : capa);
						} else
							nivelar(l, p, x, z, topo, firme, alvo, capa, TERRA);
					}
				}
			}
	}

	/** Postes e placas da estrada, e a poda do que invadiu a pista. */
	private static void acabamentoDaEstrada(WorldGenLevel l, Malha.Rota r, Perfil perfil, int cx, int cz) {
		int[] am = r.porChunk.get(Malha.chave(cx, cz));
		if (am == null)
			return;
		int n = r.tamanho();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int i : am) {
			if (i < 1 || i > n - 2)
				continue;
			double tx = r.x[i + 1] - r.x[i - 1], tz = r.z[i + 1] - r.z[i - 1], c = Math.hypot(tx, tz);
			double nx = -tz / c, nz = tx / c;
			int y = Math.floorDiv(perfil.meios[i], 2) - 1;
			for (double o = -6; o <= 6; o += 0.5) {
				int x = Mth.floor(r.x[i] + nx * o), z = Mth.floor(r.z[i] + nz * o);
				if (x >> 4 != cx || z >> 4 != cz || perfil.obra[i] == Perfil.TUNEL)
					continue;
				for (int k = y + 2; k < y + 9; k++) {
					BlockState s = l.getBlockState(p.set(x, k, z));
					if (s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS))
						l.setBlock(p, AR, F);
				}
			}
			if (perfil.obra[i] == Perfil.TUNEL)
				continue;
			if (i % 32 == 16) {
				int lado = i % 64 == 16 ? 1 : -1;
				double o = (perfil.obra[i] == Perfil.PONTE ? 5.6 : 7.2) * lado;
				int x = Mth.floor(r.x[i] + nx * o), z = Mth.floor(r.z[i] + nz * o);
				if (x >> 4 == cx && z >> 4 == cz) {
					int base = perfil.obra[i] == Perfil.PONTE ? y + 2 : firme(l, p, x, y + 6, z) + 1;
					poste(l, p, x, base, z, 5);
				}
			}
			// Placas: boas-vindas nas pontas e distância a cada 256 blocos, à direita de quem vem.
			for (int s : new int[]{1, -1}) {
				int feito = s > 0 ? i : n - 1 - i; // quanto já andou quem vai no sentido s
				Malha.Cidade alvo = s > 0 ? r.b : r.a;
				boolean chegada = n - 1 - feito == 24, distancia = feito % 256 == 90 && n - feito > 150;
				if (!chegada && !distancia || perfil.obra[i] != Perfil.TERRA)
					continue;
				int x = Mth.floor(r.x[i] + nx * 7.5 * s), z = Mth.floor(r.z[i] + nz * 7.5 * s);
				if (x >> 4 != cx || z >> 4 != cz)
					continue;
				int base = firme(l, p, x, y + 6, z) + 1;
				float giro = (float) Math.toDegrees(Math.atan2(tx * s, -tz * s)); // virada para quem chega
				String[] nome = quebrar(alvo.nome());
				placa(l, new BlockPos(x, base, z), giro, chegada ? new String[]{"Bem-vindo(a) a", nome[0], nome[1], "Dirija com calma"}
						: new String[]{nome[0], nome[1], (n - feito) / 50 * 50 + " m", "Vá em paz"});
			}
		}
	}

	private static String[] quebrar(String nome) {
		if (nome.length() <= 15)
			return new String[]{nome, ""};
		int k = nome.lastIndexOf(' ', 15);
		return k < 0 ? new String[]{nome.substring(0, 15), ""} : new String[]{nome.substring(0, k), nome.substring(k + 1)};
	}

	private static void poste(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int y, int z, int altura) {
		for (int k = 0; k < altura; k++)
			por(l, p, x, y + k, z, (k == 0 ? Blocks.POLISHED_DEEPSLATE_WALL : Blocks.IRON_BARS).defaultBlockState());
		por(l, p, x, y + altura, z, Blocks.SEA_LANTERN.defaultBlockState());
		por(l, p, x, y + altura + 1, z, Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
	}

	/** {@code giro}: graus, 0 = virada para o sul. */
	private static void placa(WorldGenLevel l, BlockPos p, float giro, String... linhas) {
		l.setBlock(p, Blocks.SPRUCE_FENCE.defaultBlockState(), F);
		l.setBlock(p.above(), Blocks.SPRUCE_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(giro)), F);
		if (l.getBlockEntity(p.above()) instanceof SignBlockEntity s)
			PecaEspirita.escreverPlaca(s, PecaEspirita.texto(linhas), l.registryAccess());
	}

	// ================================================================ Cidade

	/** Segunda passagem. */
	public static void terminar(WorldGenLevel l, Malha m, Perfil.Alturas alturas, int cx, int cz) {
		int bx = cx << 4, bz = cz << 4;
		for (Malha.Rota r : m.rotasNoChunk(cx, cz))
			acabamentoDaEstrada(l, r, r.perfil(alturas, m.piso(r.a, alturas), m.piso(r.b, alturas)), cx, cz);
		Malha.Cidade c = m.em(bx + 8, bz + 8, 8);
		if (c == null)
			return;
		Urbanismo u = Urbanismo.de(c);
		int y = m.piso(c, alturas);
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int x = bx; x < bx + 16; x++)
			for (int z = bz; z < bz + 16; z++) {
				byte t = u.chao(u.u(x), u.v(z));
				if (t == Urbanismo.FORA)
					continue;
				// Neve e copas vindas de fora saem do caminho.
				for (int k = topo(l, x, z); k > y; k--)
					por(l, p, x, k, z, AR);
				por(l, p, x, y, z, switch (t) {
					case Urbanismo.ASFALTO -> RegistroMetropole.ASFALTO.get().defaultBlockState();
					case Urbanismo.FAIXA_CENTRAL -> RegistroMetropole.AMARELO.get().defaultBlockState();
					case Urbanismo.TRAVESSIA -> RegistroMetropole.BRANCO.get().defaultBlockState();
					case Urbanismo.CALCADA -> calcada(u.u(x), u.v(z));
					default -> GRAMA;
				});
				if (t == Urbanismo.LOTE) {
					por(l, p, x, y - 1, z, TERRA);
					por(l, p, x, y - 2, z, TERRA);
				}
			}
		mobiliario(l, u, y, bx, bz);
		BoundingBox caixa = new BoundingBox(bx, l.getMinY(), bz, bx + 15, l.getMaxY(), bz + 15);
		for (Urbanismo.Lote o : u.lotesNoChunk(cx, cz))
			new PecaEspirita(o.modelo(), o.estilo(), u.mundoX(o.u()), y, u.mundoZ(o.v()), o.direcao(), o.pessoas(), o.variante(), c.nome()).construir(l, caixa);
	}

	private static BlockState calcada(int u, int v) {
		int a = Math.floorMod(u + Urbanismo.MEIA_RUA, Urbanismo.QUADRA) - Urbanismo.MEIA_RUA, b = Math.floorMod(v + Urbanismo.MEIA_RUA, Urbanismo.QUADRA) - Urbanismo.MEIA_RUA;
		boolean guia = (a == -6 || a == 5) && !(b >= -5 && b < 5) || (b == -6 || b == 5) && !(a >= -5 && a < 5);
		return (guia ? Blocks.SMOOTH_STONE : (u + v & 3) == 0 ? Blocks.ANDESITE : Blocks.POLISHED_ANDESITE).defaultBlockState();
	}

	/** Postes, árvores, bancos e placas das ruas, junto ao meio-fio. */
	private static void mobiliario(WorldGenLevel l, Urbanismo u, int y, int bx, int bz) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		// Uma árvore pode começar no chunk vizinho: olha 2 blocos além e recorta.
		for (int x = bx - 2; x < bx + 18; x++)
			for (int z = bz - 2; z < bz + 18; z++) {
				int uu = u.u(x), vv = u.v(z);
				int ku = Math.floorDiv(uu + Urbanismo.MEIA_RUA, Urbanismo.QUADRA), kv = Math.floorDiv(vv + Urbanismo.MEIA_RUA, Urbanismo.QUADRA);
				int a = uu - ku * Urbanismo.QUADRA, b = vv - kv * Urbanismo.QUADRA;
				boolean dentro = x >= bx && x < bx + 16 && z >= bz && z < bz + 16;
				boolean guiaV = (a == -6 || a == 5) && b >= Urbanismo.MEIA_RUA, guiaH = (b == -6 || b == 5) && a >= Urbanismo.MEIA_RUA;
				if (guiaV != guiaH && u.chao(uu, vv) == Urbanismo.CALCADA) {
					int ao = (guiaV ? b : a) - Urbanismo.MEIA_RUA, lado = (guiaV ? a : b) > 0 ? 1 : 0;
					int k = Math.floorMod(ao + lado * 8, 16);
					if (k == 4 && dentro)
						poste(l, p, x, y + 1, z, 4);
					else if (k == 12)
						arvore(l, p, x, y, z, bx, bz, u.cidade.semente() ^ ku * 31L ^ kv * 17L);
					else if (k == 8 && dentro && Math.floorMod(ao, 32) < 16)
						por(l, p, x, y + 1, z, Blocks.SMOOTH_STONE_SLAB.defaultBlockState());
				} else if (dentro && a == -6 && b == -6 && u.cruzamento(ku, kv)) {
					BlockPos q = new BlockPos(x, y + 1, z);
					placa(l, q, 135F, u.nomeDaRua(true, ku), "esquina com", u.nomeDaRua(false, kv), "");
				}
			}
	}

	private static final Block[][] ARVORES = {{Blocks.OAK_LOG, Blocks.OAK_LEAVES}, {Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES}, {Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES}, {Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES}};

	private static void arvore(WorldGenLevel l, BlockPos.MutableBlockPos p, int x, int y, int z, int bx, int bz, long s) {
		Block[] t = ARVORES[Math.floorMod((int) (s ^ s >>> 17), ARVORES.length)];
		BlockState folha = t[1].defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
		for (int dx = -2; dx <= 2; dx++)
			for (int dz = -2; dz <= 2; dz++)
				for (int k = 4; k <= 7; k++) {
					int r = k == 4 || k == 7 ? 1 : 2;
					if (Math.abs(dx) > r || Math.abs(dz) > r || r == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2)
						continue;
					int fx = x + dx, fz = z + dz;
					if (fx < bx || fz < bz || fx >= bx + 16 || fz >= bz + 16)
						continue;
					por(l, p, fx, y + k, fz, dx == 0 && dz == 0 && k < 7 ? t[0].defaultBlockState() : folha);
				}
		if (x < bx || z < bz || x >= bx + 16 || z >= bz + 16)
			return;
		por(l, p, x, y, z, Blocks.ROOTED_DIRT.defaultBlockState());
		for (int k = 1; k < 4; k++)
			por(l, p, x, y + k, z, t[0].defaultBlockState());
	}
}
