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
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EventosLocais;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.LivrosLocais;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.MundoApi;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * GameTests dos locais novos (colégio, casa de Pedro Leopoldo, consultório, horta, gruta). Cada construção é erguida
 * longe do chão, numa plataforma, e conferida como um jogador a usaria: dá para ir andando da rua até cada atril, não há
 * canto escuro, nada flutua nem cai, a água não escorre.
 */
@EventBusSubscriber
public final class TestesLocais {
	private record Teste(int maxTicks, boolean separado, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();
	/** Leituras esperadas em cada local. */
	private static final Map<Modelo, Set<String>> LEITURAS = Map.of(Modelo.COLEGIO_ALLAN_KARDEC, Set.of("colegio", "colegio_astronomia"), Modelo.CASA_PEDRO_LEOPOLDO,
			Set.of("pedro_leopoldo"), Modelo.CONSULTORIO_DOS_POBRES, Set.of("consultorio"), Modelo.HORTA_COMUNITARIA, Set.of("horta"), Modelo.GRUTA_DA_PRECE, Set.of("gruta"));

	static {
		for (Modelo m : Modelo.values())
			if (m.novoLocal())
				TESTES.put("mundo_local_" + m.id, new Teste(200, true, h -> local(h, m)));
		TESTES.put("mundo_locais_missoes", new Teste(20, false, TestesLocais::missoes));
		TESTES.put("mundo_locais_achaveis", new Teste(40, false, TestesLocais::achaveis));
	}

	private static final int LONGE = 200;

	private TestesLocais() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void funcoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((n, t) -> h.register(id(n), t.funcao())));
	}

	@SubscribeEvent
	public static void testes(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> comum = event.registerEnvironment(id("mundo_locais_padrao"));
		TESTES.forEach((n, t) -> {
			Holder<TestEnvironmentDefinition<?>> amb = t.separado() ? event.registerEnvironment(id("amb_" + n)) : comum;
			net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)),
					new TestData<>(amb, Identifier.withDefaultNamespace("empty"), t.maxTicks(), 0, true)));
		});
	}

	// ---------------------------------------------------------------- construção

	private static void local(GameTestHelper h, Modelo m) {
		ServerLevel level = h.getLevel();
		BlockPos b = h.absolutePos(BlockPos.ZERO);
		BlockPos o = new BlockPos(b.getX() & ~15, b.getY() + 185, b.getZ() & ~15);
		List<ChunkPos> chunks = AreaTeste.carregar(level, o.getX() - 8, o.getZ() - 8, o.getX() + m.largura + 8, o.getZ() + m.profundidade + 8);
		for (int x = -4; x < m.largura + 4; x++)
			for (int z = -4; z < m.profundidade + 4; z++)
				level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2 | 16);
		MundoApi.colocar(level, o, m, m.estiloFixo, true);
		// Tempo para a água correr (se houver furo) e as entidades entrarem.
		h.runAfterDelay(40, () -> {
			List<String> erros = conferir(h, level, o, m);
			limpar(level, o, m);
			AreaTeste.soltar(level, chunks);
			h.assertTrue(erros.isEmpty(), m.id + ": " + erros.size() + " problemas: " + erros.subList(0, Math.min(12, erros.size())));
			h.succeed();
		});
	}

	/** Coordenada local (a da planta) de uma posição do mundo; a peça da API olha para o sul. */
	private static String em(BlockPos o, Modelo m, BlockPos p) {
		return "(" + (p.getX() - o.getX()) + "," + (p.getY() - o.getY()) + "," + (m.profundidade - 1 - (p.getZ() - o.getZ())) + ")";
	}

	private static List<String> conferir(GameTestHelper h, ServerLevel level, BlockPos o, Modelo m) {
		List<String> erros = new ArrayList<>();
		Set<BlockPos> solidos = new HashSet<>();
		Map<BlockPos, String> atris = new LinkedHashMap<>();
		int placas = 0, barrisCheios = 0;
		for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, -2), o.offset(m.largura + 1, m.altura + 2, m.profundidade + 1))) {
			BlockState s = level.getBlockState(q);
			if (s.isAir())
				continue;
			BlockPos p = q.immutable();
			solidos.add(p);
			int lx = p.getX() - o.getX(), lz = p.getZ() - o.getZ();
			if (lx < -1 || lz < -1 || lx > m.largura || lz > m.profundidade || p.getY() - o.getY() >= m.altura)
				erros.add("fora do lote " + s.getBlock() + em(o, m, p));
			if (!s.canSurvive(level, p))
				erros.add("sem apoio " + s.getBlock() + em(o, m, p));
			if (!s.getFluidState().isEmpty() && !s.getFluidState().isSource())
				erros.add("água escorrendo " + em(o, m, p));
			if (level.getBlockEntity(p) instanceof LecternBlockEntity a) {
				String leitura = LivrosLocais.id(a.getBook());
				if (leitura == null)
					erros.add("atril sem livro do lugar " + em(o, m, p));
				else {
					atris.put(p, leitura);
					for (var pg : a.getBook().get(DataComponents.WRITTEN_BOOK_CONTENT).pages())
						if (pg.raw().getString().length() > LivrosLocais.MAX_PAGINA)
							erros.add("página longa em " + leitura + ": " + pg.raw().getString().length());
				}
			}
			if (level.getBlockEntity(p) instanceof SignBlockEntity placa) {
				placas++;
				for (int i = 0; i < 4; i++)
					if (placa.getFrontText().getMessage(i, false).getString().length() > 16)
						erros.add("linha longa na placa " + em(o, m, p));
			}
			if (level.getBlockEntity(p) instanceof Container c && !c.isEmpty())
				barrisCheios++;
		}
		if (!new HashSet<>(atris.values()).equals(LEITURAS.get(m)))
			erros.add("livros: " + atris.values());
		if (placas == 0)
			erros.add("sem placa na entrada");
		if (m == Modelo.HORTA_COMUNITARIA && barrisCheios == 0)
			erros.add("barril de sementes vazio");

		// Nada flutua: tudo se liga ao chão por faces.
		Set<BlockPos> ligados = new HashSet<>();
		ArrayDeque<BlockPos> fila = new ArrayDeque<>();
		for (BlockPos p : solidos)
			if (p.getY() == o.getY() && ligados.add(p))
				fila.add(p);
		while (!fila.isEmpty()) {
			BlockPos p = fila.poll();
			for (Direction d : Direction.values()) {
				BlockPos v = p.relative(d);
				if (solidos.contains(v) && ligados.add(v))
					fila.add(v);
			}
		}
		for (BlockPos p : solidos)
			if (!ligados.contains(p))
				erros.add("flutuando " + level.getBlockState(p).getBlock() + em(o, m, p));

		// A pé, da rua até cada atril.
		Set<BlockPos> pisaveis = andar(level, o, m);
		for (Map.Entry<BlockPos, String> a : atris.entrySet()) {
			boolean chega = false; // o livro abre de qualquer lado
			for (Direction d : Direction.Plane.HORIZONTAL)
				chega |= pisaveis.contains(a.getKey().relative(d));
			if (!chega)
				erros.add("não se chega ao atril " + a.getValue() + em(o, m, a.getKey()));
		}
		if (pisaveis.size() < 150)
			erros.add("pouco espaço para andar: " + pisaveis.size());
		// Sem canto escuro onde se anda (monstros nascem com luz de bloco 0).
		Map<BlockPos, Integer> luz = luz(level, solidos);
		for (BlockPos p : pisaveis)
			if (!luz.containsKey(p))
				erros.add("escuro " + em(o, m, p));

		if (!level.getEntitiesOfClass(Villager.class, new AABB(o).expandTowards(m.largura, m.altura, m.profundidade)).isEmpty())
			erros.add("há aldeões");
		return erros;
	}

	/** Blocos onde os pés de um jogador podem estar, saindo do meio da frente (sobe no máximo 1; portas e porteiras abrem). */
	private static Set<BlockPos> andar(ServerLevel level, BlockPos o, Modelo m) {
		Set<BlockPos> vistos = new HashSet<>();
		ArrayDeque<BlockPos> fila = new ArrayDeque<>();
		BlockPos ini = o.offset(m.largura / 2, 1, m.profundidade - 1);
		if (pisavel(level, ini)) {
			vistos.add(ini);
			fila.add(ini);
		}
		while (!fila.isEmpty()) {
			BlockPos p = fila.poll();
			for (Direction d : Direction.Plane.HORIZONTAL)
				for (int dy : new int[]{0, 1, -1}) {
					BlockPos v = p.relative(d).above(dy);
					int lx = v.getX() - o.getX(), lz = v.getZ() - o.getZ();
					if (lx < 0 || lz < 0 || lx >= m.largura || lz >= m.profundidade || !pisavel(level, v))
						continue;
					if (dy == 1 && (!livre(level, p.above(2)) || !degrau(level, v)) || dy == -1 && (!livre(level, v.above(2)) || !degrau(level, p)))
						continue; // sem pular: só degraus (escadas e lajes)
					if (vistos.add(v))
						fila.add(v);
					break;
				}
		}
		return vistos;
	}

	/**
	 * Luz de bloco calculada aqui mesmo, a partir das lanternas do lote: o motor de luz roda à parte e, com o servidor
	 * de testes cheio, demora para chegar aos chunks distantes. Lajes e escadas contam como opacas (conta mais severa).
	 */
	private static Map<BlockPos, Integer> luz(ServerLevel level, Set<BlockPos> blocos) {
		Map<BlockPos, Integer> luz = new HashMap<>();
		ArrayDeque<BlockPos> fila = new ArrayDeque<>();
		for (BlockPos p : blocos) {
			int e = level.getBlockState(p).getLightEmission(level, p);
			if (e > 0) {
				luz.put(p, e);
				fila.add(p);
			}
		}
		while (!fila.isEmpty()) {
			BlockPos p = fila.poll();
			for (Direction d : Direction.values()) {
				BlockPos v = p.relative(d);
				BlockState s = level.getBlockState(v);
				int n = luz.get(p) - Math.max(1, s.getLightDampening());
				if (n <= 0 || n <= luz.getOrDefault(v, 0) || s.useShapeForLightOcclusion())
					continue;
				luz.put(v, n);
				fila.add(v);
			}
		}
		return luz;
	}

	private static boolean degrau(ServerLevel level, BlockPos pes) {
		BlockState s = level.getBlockState(pes.below());
		return s.getBlock() instanceof net.minecraft.world.level.block.StairBlock || s.getBlock() instanceof net.minecraft.world.level.block.SlabBlock;
	}

	private static boolean livre(ServerLevel level, BlockPos p) {
		BlockState s = level.getBlockState(p);
		if (s.getBlock() instanceof DoorBlock || s.getBlock() instanceof FenceGateBlock)
			return true;
		VoxelShape f = s.getCollisionShape(level, p);
		return s.getFluidState().isEmpty() && (f.isEmpty() || f.max(Direction.Axis.Y) <= 0.1); // tapete
	}

	private static boolean pisavel(ServerLevel level, BlockPos p) {
		VoxelShape chao = level.getBlockState(p.below()).getCollisionShape(level, p.below());
		return !chao.isEmpty() && chao.max(Direction.Axis.Y) <= 1 && chao.max(Direction.Axis.Y) >= 0.9 && livre(level, p) && livre(level, p.above());
	}

	private static void limpar(ServerLevel level, BlockPos o, Modelo m) {
		level.getEntities((Entity) null, new AABB(o).expandTowards(m.largura, m.altura, m.profundidade).inflate(6), e -> !(e instanceof Player)).forEach(Entity::discard);
		for (BlockPos p : BlockPos.betweenClosed(o.offset(-6, -2, -6), o.offset(m.largura + 6, m.altura + 3, m.profundidade + 6)))
			if (!level.getBlockState(p).isAir())
				level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
	}

	// ---------------------------------------------------------------- missões e geração

	private static void missoes(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		String[][] pares = {{"ter_colegio", "colegio"}, {"ter_colegio_ceu", "colegio_astronomia"}, {"ter_pedro_leopoldo", "pedro_leopoldo"}, {"ter_consultorio", "consultorio"},
				{"ter_horta", "horta"}};
		h.assertValueEqual(Missoes.estado(p, Missoes.get("ter_colegio_ceu")), Missoes.BLOQUEADA, "a aula vem depois do livro do saguão");
		h.assertValueEqual(Missoes.estado(p, Missoes.get("ter_horta_plantar")), Missoes.BLOQUEADA, "plantar vem depois de ler");
		for (String[] x : pares) {
			h.assertFalse(Missoes.get(x[0]).feita().test(p), x[0] + " já começa feita");
			EventosLocais.leu(p, x[1]);
			h.assertTrue(Missoes.get(x[0]).feita().test(p), x[0] + " não conclui ao ler");
		}
		EventosLocais.leu(p, null);
		EventosLocais.plantou(p);
		EventosLocais.orou(p);
		h.assertTrue(Missoes.get("ter_horta_plantar").feita().test(p) && Missoes.get("ter_gruta_prece").feita().test(p), "plantar e orar concluem");
		h.succeed();
	}

	private static int distancia(ChunkPos c) {
		return Math.max(Math.abs(c.x()), Math.abs(c.z()));
	}

	/** Terreno real do Overworld: em cada semente há cada local a até {@link #LONGE} chunks do ponto inicial, e na maioria a até 100. */
	private static void achaveis(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		var acesso = level.getServer().registryAccess();
		var ruido = acesso.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD);
		MultiNoiseBiomeSource biomas = MultiNoiseBiomeSource
				.createFromPreset(acesso.lookupOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD));
		NoiseBasedChunkGenerator gerador = new NoiseBasedChunkGenerator(biomas, ruido);
		var estruturas = acesso.lookupOrThrow(Registries.STRUCTURE);
		var conjuntos = acesso.lookupOrThrow(Registries.STRUCTURE_SET);
		Map<String, List<Integer>> achados = new LinkedHashMap<>();
		long[] sementes = {12345L, -4242L, 8675309L, 777L};
		for (long semente : sementes) {
			RandomState estado = RandomState.create(acesso, NoiseGeneratorSettings.OVERWORLD, semente);
			for (Modelo m : Modelo.values()) {
				if (!m.novoLocal())
					continue;
				Holder<Structure> e = estruturas.get(id(m.id)).orElseThrow();
				RandomSpreadStructurePlacement lugar = (RandomSpreadStructurePlacement) conjuntos.getValue(id(m.id)).placement();
				int n = LONGE / lugar.spacing() + 1, melhor = Integer.MAX_VALUE;
				List<ChunkPos> candidatos = new ArrayList<>();
				for (int rx = -n; rx <= n; rx++)
					for (int rz = -n; rz <= n; rz++) {
						ChunkPos c = lugar.getPotentialStructureChunk(semente, rx * lugar.spacing(), rz * lugar.spacing());
						if (distancia(c) <= LONGE)
							candidatos.add(c);
					}
				// Do mais perto para o mais longe: o primeiro válido é o mais próximo, e o resto não precisa ser gerado.
				candidatos.sort(java.util.Comparator.comparingInt(TestesLocais::distancia));
				for (ChunkPos c : candidatos)
					if (e.value().generate(e, Level.OVERWORLD, acesso, gerador, biomas, estado, level.getStructureManager(), semente, c, 0, level, bb -> e.value().biomes().contains(bb)).isValid()) {
						melhor = distancia(c);
						break;
					}
				achados.computeIfAbsent(m.id, k -> new ArrayList<>()).add(melhor == Integer.MAX_VALUE ? -1 : melhor);
			}
		}
		ModEspiritismoMinecraftMod.LOGGER.info("[Mundo] Locais em terreno real (distância em chunks, -1 = não há): {}", achados);
		achados.forEach((nome, d) -> h.assertTrue(!d.contains(-1) && d.stream().filter(x -> x <= 100).count() >= 3, nome + " difícil de achar: " + d));
		h.succeed();
	}
}
