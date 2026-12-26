package net.mcreator.modespiritismominecraft.espiritismo.mundo.teste;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Estilo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.LivrosLocais;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.MundoApi;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * GameTests dos lotes de metrópole ({@code predio_*}). Cada modelo é erguido numa plataforma alta em todos os estilos
 * urbanos, com sementes diferentes, e conferido como quem o usa: nada sai do lote, todas as portas e todos os cômodos
 * são alcançados a pé a partir da calçada, não há canto escuro, nada sem apoio nem água solta. {@code predio_fatias}
 * confere que desenhar chunk a chunk dá o mesmo prédio que de uma vez, nas quatro orientações.
 * <p>
 * Com {@code PREVIA=<pasta>} grava os blocos de cada prédio para {@code arte_fonte/predios/previa.py}.
 */
@EventBusSubscriber
public final class TestesPredios {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	private static final int FOLGA = 3;

	static {
		for (Modelo m : Modelo.values())
			if (m.metropole())
				TESTES.put("predio_" + m.id, h -> modelo(h, m));
		TESTES.put("predio_fatias", TestesPredios::fatias);
	}

	private TestesPredios() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void funcoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((n, t) -> h.register(id(n), t)));
	}

	@SubscribeEvent
	public static void testes(RegisterGameTestsEvent event) {
		TESTES.forEach((n, t) -> {
			Holder<TestEnvironmentDefinition<?>> amb = event.registerEnvironment(id("amb_" + n));
			AreaTeste.registrar(event, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)),
					new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 1200, 0, true)));
		});
	}

	// ---------------------------------------------------------------- roteiro

	private static BlockPos origem(GameTestHelper h) {
		BlockPos b = h.absolutePos(BlockPos.ZERO);
		return new BlockPos(b.getX() & ~15, b.getY() + 170, b.getZ() & ~15);
	}

	private static List<Estilo> estilos() {
		return Arrays.stream(Estilo.values()).filter(Estilo::urbano).toList();
	}

	private static void modelo(GameTestHelper h, Modelo m) {
		ServerLevel level = h.getLevel();
		BlockPos o = origem(h);
		List<ChunkPos> chunks = AreaTeste.carregar(level, o.getX() - 8, o.getZ() - 8, o.getX() + m.largura + 8, o.getZ() + m.profundidade + 8);
		plataforma(level, o, m);
		Map<String, String> erros = new LinkedHashMap<>(); // problema -> primeiro prédio em que apareceu
		List<Runnable> voltas = new ArrayList<>();
		int k = 0;
		for (Estilo e : estilos())
			for (int i = 0; i < (m == Modelo.TORRE ? 2 : 3); i++) {
				int semente = 1 + 7919 * k++;
				voltas.add(() -> {
					limpar(level, o, m);
					MundoApi.colocarLote(level, o, m, e, semente, "Porto das Flores");
				});
				voltas.add(() -> {
					Lote lote = new Lote(level, o, m);
					for (String x : lote.conferir())
						erros.putIfAbsent(x, e + "/" + semente);
					lote.gravar(e, semente);
				});
			}
		voltas.add(() -> {
			limpar(level, o, m);
			for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(m.largura + 3, -1, m.profundidade + 3)))
				level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
			AreaTeste.soltar(level, chunks);
			ModEspiritismoMinecraftMod.LOGGER.info("[Predios] {}: {} problemas", m.id, erros.size());
			h.assertTrue(erros.isEmpty(), m.id + ": " + erros.size() + " problemas: " + erros.entrySet().stream().limit(40).toList());
			h.succeed();
		});
		rodar(h, voltas, 0);
	}

	private static void rodar(GameTestHelper h, List<Runnable> voltas, int i) {
		h.runAfterDelay(2, () -> {
			voltas.get(i).run();
			if (i + 1 < voltas.size())
				rodar(h, voltas, i + 1);
		});
	}

	private static void plataforma(ServerLevel level, BlockPos o, Modelo m) {
		for (int x = -4; x < m.largura + 4; x++)
			for (int z = -4; z < m.profundidade + 4; z++)
				level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2 | 16);
	}

	private static void limpar(ServerLevel level, BlockPos o, Modelo m) {
		level.getEntities((Entity) null, new AABB(o).expandTowards(m.largura, m.altura, m.profundidade).inflate(8), e -> !(e instanceof Player)).forEach(Entity::discard);
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int y = m.altura + FOLGA; y >= 0; y--)
			for (int x = -FOLGA; x < m.largura + FOLGA; x++)
				for (int z = -FOLGA; z < m.profundidade + FOLGA; z++)
					if (!level.getBlockState(p.setWithOffset(o, x, y, z)).isAir())
						level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
		// O lago do parque desce um bloco: refaz a plataforma.
		plataforma(level, o, m);
	}

	// ---------------------------------------------------------------- fatias

	private static void fatias(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		BlockPos o = origem(h);
		List<ChunkPos> chunks = AreaTeste.carregar(level, o.getX() - 8, o.getZ() - 8, o.getX() + 56, o.getZ() + 56);
		Direction[] lados = {Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.NORTH};
		List<String> erros = new ArrayList<>();
		List<Runnable> voltas = new ArrayList<>();
		for (Modelo m : Modelo.values()) {
			if (!m.metropole())
				continue;
			for (int k = 0; k < 2; k++) {
				Direction lado = lados[(m.ordinal() + k) % 4];
				Estilo e = estilos().get((m.ordinal() + k) % estilos().size());
				int semente = 11 + m.ordinal() * 131 + k;
				voltas.add(() -> umaFatia(level, o, m, lado, e, semente, erros));
			}
		}
		voltas.add(() -> {
			for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, -1, -4), o.offset(52, -1, 52)))
				level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
			AreaTeste.soltar(level, chunks);
			h.assertTrue(erros.isEmpty(), "fatias diferentes: " + erros.subList(0, Math.min(20, erros.size())));
			h.succeed();
		});
		rodar(h, voltas, 0);
	}

	private static void umaFatia(ServerLevel level, BlockPos o, Modelo m, Direction lado, Estilo e, int semente, List<String> erros) {
		int s = Math.max(m.largura, m.profundidade);
		for (int x = -4; x < s + 4; x++)
			for (int z = -4; z < s + 4; z++)
				level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2 | 16);
		PecaEspirita peca = new PecaEspirita(m, e, o.getX(), o.getY(), o.getZ(), lado, true, semente, "Porto das Flores");
		BoundingBox b = peca.getBoundingBox();
		esvaziar(level, b); // sobras de outro teste no ar contariam como diferença
		peca.construir(level, new BoundingBox(b.minX() - 2, level.getMinY(), b.minZ() - 2, b.maxX() + 2, level.getMaxY(), b.maxZ() + 2));
		Map<BlockPos, BlockState> inteiro = foto(level, b);
		int gente = gente(level, b);
		esvaziar(level, b);
		// Chunk a chunk, de trás para a frente.
		double pior = 0;
		for (int cx = b.maxX() >> 4; cx >= b.minX() >> 4; cx--)
			for (int cz = b.maxZ() >> 4; cz >= b.minZ() >> 4; cz--) {
				PecaEspirita outra = new PecaEspirita(m, e, o.getX(), o.getY(), o.getZ(), lado, true, semente, "Porto das Flores");
				long t0 = System.nanoTime();
				outra.construir(level, new BoundingBox(cx << 4, level.getMinY(), cz << 4, (cx << 4) + 15, level.getMaxY(), (cz << 4) + 15));
				pior = Math.max(pior, (System.nanoTime() - t0) / 1e6);
			}
		Map<BlockPos, BlockState> partes = foto(level, b);
		int diferentes = 0;
		for (BlockPos p : inteiro.keySet())
			if (!inteiro.get(p).equals(partes.get(p)) && diferentes++ == 0)
				erros.add(m.id + " " + lado + " " + p.subtract(o).toShortString() + ": " + inteiro.get(p) + " x " + partes.get(p));
		for (BlockPos p : partes.keySet())
			if (!inteiro.containsKey(p) && diferentes++ == 0)
				erros.add(m.id + " " + lado + " a mais em " + p.subtract(o).toShortString() + ": " + partes.get(p));
		if (gente != gente(level, b))
			erros.add(m.id + ": gente " + gente + " x " + gente(level, b));
		ModEspiritismoMinecraftMod.LOGGER.info("[Predios] {} {}: {} blocos, pior chunk {} ms (mundo carregado, com luz e vizinhos), {} blocos diferentes", m.id, lado, inteiro.size(),
				String.format(java.util.Locale.ROOT, "%.1f", pior), diferentes);
		esvaziar(level, b);
	}

	private static int gente(ServerLevel level, BoundingBox b) {
		return level.getEntitiesOfClass(LivingEntity.class, AABB.of(b).inflate(3), e -> !(e instanceof Player)).size();
	}

	/** Blocos do lote, com as formas que dependem dos vizinhos já acertadas (é o que o Minecraft faz ao terminar o chunk). */
	private static Map<BlockPos, BlockState> foto(ServerLevel level, BoundingBox b) {
		Map<BlockPos, BlockState> r = new HashMap<>();
		for (BlockPos q : BlockPos.betweenClosed(b.minX() - 1, b.minY(), b.minZ() - 1, b.maxX() + 1, b.maxY() + 1, b.maxZ() + 1)) {
			BlockState s = level.getBlockState(q);
			if (s.isAir())
				continue;
			if (s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock || s.getBlock() instanceof StairBlock)
				s = Block.updateFromNeighbourShapes(s, level, q);
			r.put(q.immutable(), s);
		}
		return r;
	}

	private static void esvaziar(ServerLevel level, BoundingBox b) {
		level.getEntities((Entity) null, AABB.of(b).inflate(6), e -> !(e instanceof Player)).forEach(Entity::discard);
		for (int y = b.maxY() + 1; y >= b.minY(); y--)
			for (BlockPos q : BlockPos.betweenClosed(b.minX() - 1, y, b.minZ() - 1, b.maxX() + 1, y, b.maxZ() + 1))
				if (!level.getBlockState(q).isAir())
					level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
	}

	// ---------------------------------------------------------------- conferência

	/** Cópia do lote em memória, em coordenadas locais (frente em z = 0), com 3 blocos de folga em volta. */
	private static final class Lote {
		private static final Map<BlockState, Double> TOPO = new HashMap<>();

		final ServerLevel level;
		final BlockPos o;
		final Modelo m;
		final int w, d, a;
		final BlockState[] s;
		final boolean[] vai;

		Lote(ServerLevel level, BlockPos o, Modelo m) {
			this.level = level;
			this.o = o;
			this.m = m;
			this.w = m.largura + 2 * FOLGA;
			this.d = m.profundidade + 2 * FOLGA;
			this.a = m.altura + FOLGA + 1;
			this.s = new BlockState[w * d * a];
			this.vai = new boolean[s.length];
			for (int y = -1; y < m.altura + FOLGA; y++)
				for (int x = -FOLGA; x < m.largura + FOLGA; x++)
					for (int z = -FOLGA; z < m.profundidade + FOLGA; z++)
						s[i(x, y, z)] = level.getBlockState(mundo(x, y, z));
		}

		BlockPos mundo(int x, int y, int z) {
			return o.offset(x, y, m.profundidade - 1 - z);
		}

		int i(int x, int y, int z) {
			return ((y + 1) * d + z + FOLGA) * w + x + FOLGA;
		}

		boolean dentro(int x, int y, int z) {
			return x >= -FOLGA && z >= -FOLGA && y >= -1 && x < m.largura + FOLGA && z < m.profundidade + FOLGA && y < m.altura + FOLGA;
		}

		boolean noLote(int x, int y, int z) {
			return x >= 0 && z >= 0 && x < m.largura && z < m.profundidade && y >= 0 && y < m.altura;
		}

		BlockState em(int x, int y, int z) {
			return dentro(x, y, z) ? s[i(x, y, z)] : Blocks.AIR.defaultBlockState();
		}

		/** Altura do topo da forma de colisão (0 = passa por dentro; porta e porteira abrem). */
		double topo(BlockState b) {
			return TOPO.computeIfAbsent(b, q -> {
				if (q.getBlock() instanceof DoorBlock || q.getBlock() instanceof FenceGateBlock)
					return 0.0;
				if (!q.getFluidState().isEmpty())
					return 9.0;
				VoxelShape f = q.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
				return f.isEmpty() ? 0.0 : f.max(Direction.Axis.Y);
			});
		}

		boolean livre(int x, int y, int z) {
			return topo(em(x, y, z)) <= 0.1;
		}

		/** Altura dos pés de quem está nesta casa, ou NaN se não dá para ficar em pé nela. */
		double pes(int x, int y, int z) {
			double t = topo(em(x, y, z));
			if (t > 0.1)
				return t <= 0.5 && livre(x, y + 1, z) && livre(x, y + 2, z) ? y + t : Double.NaN;
			double c = topo(em(x, y - 1, z));
			return c >= 0.87 && c <= 1 && livre(x, y + 1, z) ? y : Double.NaN;
		}

		boolean degrau(int x, int y, int z) {
			Block b = em(x, y - 1, z).getBlock();
			return b instanceof StairBlock || b instanceof SlabBlock || em(x, y, z).getBlock() instanceof SlabBlock;
		}

		private void andar() {
			ArrayDeque<int[]> fila = new ArrayDeque<>();
			for (int x = 0; x < m.largura; x++)
				if (!Double.isNaN(pes(x, 1, 0))) {
					vai[i(x, 1, 0)] = true;
					fila.add(new int[]{x, 1, 0});
				}
			while (!fila.isEmpty()) {
				int[] p = fila.poll();
				double h = pes(p[0], p[1], p[2]);
				for (Direction dir : Direction.Plane.HORIZONTAL)
					for (int dy : new int[]{0, 1, -1}) {
						int x = p[0] + dir.getStepX(), y = p[1] + dy, z = p[2] + dir.getStepZ();
						if (!noLote(x, y, z) && y != m.altura || x < 0 || z < 0 || x >= m.largura || z >= m.profundidade)
							continue;
						double g = pes(x, y, z);
						if (Double.isNaN(g))
							continue;
						double sobe = g - h;
						if (Math.abs(sobe) > 1.01 || Math.abs(sobe) > 0.6 && !(sobe > 0 ? degrau(x, y, z) : degrau(p[0], p[1], p[2])))
							continue;
						if (sobe > 0.1 && !livre(p[0], p[1] + 2, p[2]) || sobe < -0.1 && !livre(x, y + 2, z))
							continue;
						if (!vai[i(x, y, z)]) {
							vai[i(x, y, z)] = true;
							fila.add(new int[]{x, y, z});
						}
					}
			}
		}

		private boolean chega(int x, int y, int z) {
			return dentro(x, y, z) && vai[i(x, y, z)];
		}

		private static String ponto(int x, int y, int z) {
			return "(" + x + "," + y + "," + z + ")";
		}

		List<String> conferir() {
			List<String> erros = new ArrayList<>();
			andar();
			int placas = 0, portas = 0;
			for (int y = 0; y < m.altura + FOLGA; y++)
				for (int x = -FOLGA; x < m.largura + FOLGA; x++)
					for (int z = -FOLGA; z < m.profundidade + FOLGA; z++) {
						BlockState b = em(x, y, z);
						if (b.isAir())
							continue;
						String onde = ponto(x, y, z);
						if (!noLote(x, y, z)) {
							erros.add("fora do lote " + b.getBlock() + onde);
							continue;
						}
						BlockPos p = mundo(x, y, z);
						if (!b.canSurvive(level, p))
							erros.add("sem apoio " + b.getBlock() + onde);
						if (!b.getFluidState().isEmpty())
							for (Direction dir : Direction.values())
								if (dir != Direction.UP) {
									BlockState v = em(x + dir.getStepX(), y + dir.getStepY(), z + dir.getStepZ());
									if (v.getFluidState().isEmpty() && topo(v) < 0.9)
										erros.add("água solta " + onde);
								}
						if (b.getBlock() instanceof DoorBlock && b.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
							portas++;
							boolean aoLongoX = b.getValue(DoorBlock.FACING).getAxis() == Direction.Axis.X;
							for (int k = -1; k <= 1; k += 2) {
								int px = x + (aoLongoX ? k : 0), pz = z + (aoLongoX ? 0 : k);
								if (Double.isNaN(pes(px, y, pz)) && Double.isNaN(pes(px, y - 1, pz)))
									erros.add("porta sem passagem " + onde + " lado " + ponto(px, y, pz) + " " + em(px, y, pz).getBlock());
								else if (!chega(px, y, pz) && !chega(px, y - 1, pz))
									erros.add("porta fora de alcance " + onde + " lado " + ponto(px, y, pz));
							}
						}
						if (level.getBlockEntity(p) instanceof SignBlockEntity placa) {
							placas++;
							int letras = 0;
							for (int k = 0; k < 4; k++) {
								int n = placa.getFrontText().getMessage(k, false).getString().length();
								letras += n;
								if (n > 16)
									erros.add("linha longa na placa " + onde + ": " + placa.getFrontText().getMessage(k, false).getString());
							}
							if (letras == 0)
								erros.add("placa vazia " + onde);
						}
						if (b.getBlock() instanceof LecternBlock && level.getBlockEntity(p) instanceof LecternBlockEntity atril) {
							var livro = atril.getBook().get(DataComponents.WRITTEN_BOOK_CONTENT);
							if (livro == null)
								erros.add("atril sem livro " + onde);
							else
								for (var pg : livro.pages())
									if (pg.raw().getString().length() > LivrosLocais.MAX_PAGINA)
										erros.add("página longa: " + pg.raw().getString());
							if (!(chega(x + 1, y, z) || chega(x - 1, y, z) || chega(x, y, z + 1) || chega(x, y, z - 1)))
								erros.add("atril fora de alcance " + onde);
						}
					}
			if (placas == 0)
				erros.add("sem placa");
			if (portas == 0 && m != Modelo.PARQUE)
				erros.add("sem porta");
			comodosFechados(erros);
			escuro(erros);
			gente(erros);
			return erros;
		}

		/** Trechos de piso coberto onde caberia alguém, mas a que não se chega andando (o topo dos móveis não conta). */
		private void comodosFechados(List<String> erros) {
			boolean[] visto = new boolean[s.length];
			for (int y = 1; y < m.altura; y++)
				for (int x = 0; x < m.largura; x++)
					for (int z = 0; z < m.profundidade; z++) {
						if (visto[i(x, y, z)] || vai[i(x, y, z)] || Double.isNaN(pes(x, y, z)))
							continue;
						List<int[]> trecho = new ArrayList<>();
						ArrayDeque<int[]> fila = new ArrayDeque<>();
						fila.add(new int[]{x, y, z});
						visto[i(x, y, z)] = true;
						boolean movel = false, coberto = false;
						while (!fila.isEmpty()) {
							int[] p = fila.poll();
							trecho.add(p);
							for (int k = 2; k < 9 && !coberto; k++)
								coberto = topo(em(p[0], p[1] + k, p[2])) > 0.4;
							for (Direction dir : Direction.Plane.HORIZONTAL) {
								int vx = p[0] + dir.getStepX(), vz = p[2] + dir.getStepZ();
								for (int k = 0; k <= 3; k++)
									movel |= chega(vx, p[1] - k, vz);
								if (noLote(vx, p[1], vz) && !visto[i(vx, p[1], vz)] && !Double.isNaN(pes(vx, p[1], vz))) {
									visto[i(vx, p[1], vz)] = true;
									fila.add(new int[]{vx, p[1], vz});
								}
							}
						}
						boolean largo = false; // beirais, brises e grades têm um bloco de largura: não são cômodos
						for (int[] p : trecho)
							largo |= trecho.stream().filter(q -> q[0] - p[0] >= 0 && q[0] - p[0] <= 1 && q[2] - p[2] >= 0 && q[2] - p[2] <= 1).count() == 4;
						boolean quiosque = m == Modelo.RODOVIARIA && y == 5 && x >= 32; // teto da lanchonete, dentro do saguão
						boolean marquise = trecho.stream().allMatch(p -> p[2] < 3); // topo da marquise, à frente da parede
						if (trecho.size() >= 4 && !marquise && largo && coberto && !movel && !quiosque)
							erros.add("cômodo sem acesso " + ponto(x, y, z) + " de " + trecho.size() + " blocos, sobre " + em(x, y - 1, z).getBlock());
					}
		}

		/** Luz de bloco vinda só das lâmpadas do lote: ninguém pode andar no escuro total. */
		private void escuro(List<String> erros) {
			int[] luz = new int[s.length];
			ArrayDeque<int[]> fila = new ArrayDeque<>();
			for (int y = 0; y < m.altura + 1; y++)
				for (int x = 0; x < m.largura; x++)
					for (int z = 0; z < m.profundidade; z++) {
						int e = em(x, y, z).getLightEmission(level, mundo(x, y, z));
						if (e > 0) {
							luz[i(x, y, z)] = e;
							fila.add(new int[]{x, y, z});
						}
					}
			while (!fila.isEmpty()) {
				int[] p = fila.poll();
				int l = luz[i(p[0], p[1], p[2])];
				for (Direction dir : Direction.values()) {
					int x = p[0] + dir.getStepX(), y = p[1] + dir.getStepY(), z = p[2] + dir.getStepZ();
					if (!dentro(x, y, z))
						continue;
					BlockState v = em(x, y, z);
					int n = l - Math.max(1, v.getLightDampening());
					if (n <= luz[i(x, y, z)] || v.useShapeForLightOcclusion())
						continue;
					luz[i(x, y, z)] = n;
					fila.add(new int[]{x, y, z});
				}
			}
			int escuros = 0;
			String primeiro = "";
			for (int y = 1; y < m.altura; y++)
				for (int x = 0; x < m.largura; x++)
					for (int z = 0; z < m.profundidade; z++)
						if (vai[i(x, y, z)] && luz[i(x, y, z)] == 0 && topo(em(x, y, z)) == 0 && escuros++ % 12 == 0)
							primeiro += ponto(x, y, z);
			if (escuros > 0)
				erros.add("escuro em " + escuros + " blocos: " + primeiro);
		}

		private void gente(List<String> erros) {
			int n = 0;
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(o).expandTowards(m.largura, m.altura, m.profundidade).inflate(2), q -> !(q instanceof Player))) {
				n++;
				BlockPos q = e.blockPosition().subtract(o);
				int x = q.getX(), y = q.getY(), z = m.profundidade - 1 - q.getZ();
				if (!chega(x, y, z))
					erros.add("pessoa fora de alcance " + BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath() + " " + e.getData(RegistroMundo.PAPEL) + ponto(x, y, z) + " em "
							+ em(x, y, z).getBlock());
			}
			boolean privado = switch (m) {
				case PREDIO_BAIXO, PREDIO_MEDIO, PREDIO_ALTO, TORRE, SOBRADO_LOJA, GALERIA, ESTACIONAMENTO, PARQUE, LIVRARIA_ESPIRITA -> true;
				default -> false;
			};
			if (n < (privado ? 1 : 3) || n > (privado ? 2 : 8))
				erros.add("gente: " + n);
			if (m == Modelo.CENTRO_URBANO)
				for (String t : new String[]{"dirigente", "passista", "evangelizadora", "orador", "medium_trabalhador"})
					if (BuiltInRegistries.ENTITY_TYPE.containsKey(id(t)) && level.getEntities((Entity) null, new AABB(o).expandTowards(m.largura, m.altura, m.profundidade),
							q -> BuiltInRegistries.ENTITY_TYPE.getKey(q.getType()).equals(id(t))).size() != 1)
						erros.add("falta " + t);
		}

		/** Blocos do prédio para a prévia em imagem. */
		void gravar(Estilo e, int semente) {
			String pasta = System.getProperty("espiritismo.colonia.previa");
			if (pasta == null)
				return;
			StringBuilder t = new StringBuilder(m.largura + " " + m.profundidade + " " + m.altura + "\n");
			for (int y = 0; y < m.altura; y++)
				for (int x = 0; x < m.largura; x++)
					for (int z = 0; z < m.profundidade; z++) {
						BlockState b = em(x, y, z);
						if (!b.isAir())
							t.append(x).append(' ').append(y).append(' ').append(z).append(' ').append(b.toString().replace("Block{", "").replace("}", "")).append(' ')
									.append(b.getMapColor(level, mundo(x, y, z)).col).append('\n');
					}
			try {
				Files.createDirectories(Path.of(pasta));
				Files.writeString(Path.of(pasta, m.id + "." + e.name().toLowerCase(java.util.Locale.ROOT) + "." + semente + ".txt"), t);
			} catch (IOException ex) {
				throw new UncheckedIOException(ex);
			}
		}
	}
}
