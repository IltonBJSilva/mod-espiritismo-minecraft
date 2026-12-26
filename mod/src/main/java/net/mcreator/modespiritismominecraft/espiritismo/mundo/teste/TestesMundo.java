package net.mcreator.modespiritismominecraft.espiritismo.mundo.teste;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;

import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.Vizinhanca;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PlantasCidade;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEstrada;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.MundoApi;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Mansao;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EventosMundo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaEspirita;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Estilo;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.entity.AllanKardecEntity;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Consumer;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.HashMap;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * GameTests da área "mundo" (estruturas, cidades, Mansão do Caminho). Só registrados com o GameTest habilitado.
 * <p>
 * Construções: no chunk do próprio teste (origem alinhada ao início do chunk, 185 blocos acima), sobre uma
 * plataforma provisória (a fundação não desce até o chão), com limpeza ao final. Cada teste de construção tem
 * ambiente próprio, logo roda em lote próprio (nunca dois prédios grandes ao mesmo tempo no mesmo lugar).
 */
@EventBusSubscriber
public final class TestesMundo {
	private static final Identifier ESTRUTURA_VAZIA = Identifier.withDefaultNamespace("empty");

	/** separado: ambiente próprio (lote de testes próprio). */
	private record Teste(int maxTicks, boolean separado, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("mundo_estruturas_registradas", new Teste(20, false, TestesMundo::estruturasRegistradas));
		TESTES.put("mundo_estilo_por_bioma", new Teste(20, false, TestesMundo::estiloPorBioma));
		TESTES.put("mundo_cidade_planejamento", new Teste(20, false, TestesMundo::cidadePlanejamento));
		TESTES.put("mundo_cidades_terreno_real", new Teste(40, false, TestesMundo::cidadesTerrenoReal));
		TESTES.put("mundo_vizinhanca_sem_sobreposicao", new Teste(20, false, TestesMundo::vizinhanca));
		TESTES.put("mundo_mansao_missoes", new Teste(40, false, TestesMundo::mansaoMissoes));
		TESTES.put("mundo_caridade_na_cidade", new Teste(40, false, TestesMundo::caridadeNaCidade));
		TESTES.put("mundo_centro_pequeno_construido", new Teste(400, true, TestesMundo::centroPequeno));
		TESTES.put("mundo_todos_modelos_constroem", new Teste(400, true, TestesMundo::todosModelos));
		TESTES.put("mundo_mansao_setores", new Teste(400, true, TestesMundo::mansaoSetores));
		TESTES.put("mundo_lotes_cidade_constroem", new Teste(600, true, TestesMundo::lotesCidade));
		TESTES.put("mundo_estrada_ponte", new Teste(100, true, TestesMundo::estradaPonte));
	}

	private static final String[] ESTRUTURAS = {"centro_pequeno", "centro_medio", "centro_grande", "casa_kardec", "casa_chico", "mansao_do_caminho", "auditorio_haroldo",
			"colegio_allan_kardec", "casa_pedro_leopoldo", "consultorio_dos_pobres", "horta_comunitaria", "gruta_da_prece",
			"vila_grande", "vila_grande_deserto", "vila_grande_savana", "vila_grande_taiga", "vila_grande_neve", "povoado", "cidade_pequena", "cidade_media"};
	private static final String[] CONJUNTOS = {"centro_pequeno", "centro_medio", "centro_grande", "casa_kardec", "casa_chico", "mansao_do_caminho", "auditorio_haroldo",
			"colegio_allan_kardec", "casa_pedro_leopoldo", "consultorio_dos_pobres", "horta_comunitaria", "gruta_da_prece", "vila_grande"};

	private TestesMundo() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (!GameTestHooks.isGametestEnabled())
			return;
		event.register(Registries.TEST_FUNCTION, helper -> TESTES.forEach((nome, t) -> helper.register(id(nome), t.funcao())));
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> comum = event.registerEnvironment(id("mundo_padrao"));
		TESTES.forEach((nome, t) -> {
			Holder<TestEnvironmentDefinition<?>> amb = t.separado() ? event.registerEnvironment(id("amb_" + nome)) : comum;
			net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
					new TestData<>(amb, ESTRUTURA_VAZIA, t.maxTicks(), 0, true)));
		});
	}

	// ---------------------------------------------------------------- utilidades de construção

	/**
	 * Altura base das construções de teste acima do chão dos testes (y = -59). Acima das construções de teste de outras
	 * áreas (y+150 a y+183). Cada teste de construção daqui usa a sua própria faixa (ALTURA, +30, +60, +90, +120):
	 * os testes rodam em paralelo e a Mansão (89x79) e os lotes invadem os chunks dos testes vizinhos; na mesma altura,
	 * a limpeza de um apagava os voluntários do outro.
	 */
	private static final int ALTURA = 185;

	/** Origem alinhada ao início do chunk do teste, {@code altura} blocos acima. */
	private static BlockPos origem(GameTestHelper helper, int altura) {
		BlockPos b = helper.absolutePos(BlockPos.ZERO);
		return new BlockPos(b.getX() & ~15, b.getY() + altura, b.getZ() & ~15);
	}

	/** Mantém a área da construção carregada e ativa (ver {@link AreaTeste}: nunca usar setChunkForced nos testes). */
	private static List<ChunkPos> forcar(ServerLevel level, int x0, int z0, int x1, int z1) {
		return AreaTeste.carregar(level, x0, z0, x1, z1);
	}

	private static void soltar(ServerLevel level, List<ChunkPos> chunks) {
		AreaTeste.soltar(level, chunks);
	}

	/** Plataforma provisória sob o lote (a fundação para nela). */
	private static void plataforma(ServerLevel level, BlockPos o, int w, int d) {
		for (int x = -3; x < w + 3; x++)
			for (int z = -3; z < d + 3; z++)
				level.setBlock(o.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2 | 16);
	}

	/** Remove tudo (blocos e entidades) da área da construção. */
	private static void limpar(ServerLevel level, BlockPos o, int w, int d, int h) {
		AABB caixa = new AABB(o.getX() - 4, o.getY() - 3, o.getZ() - 4, o.getX() + w + 4, o.getY() + h + 4, o.getZ() + d + 4);
		level.getEntities((Entity) null, caixa, e -> !(e instanceof Player)).forEach(Entity::discard);
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int y = o.getY() + h + 3; y >= o.getY() - 2; y--)
			for (int x = -4; x < w + 4; x++)
				for (int z = -4; z < d + 4; z++) {
					p.set(o.getX() + x, y, o.getZ() + z);
					if (!level.getBlockState(p).isAir())
						level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
				}
	}

	/** Coordenada local -> mundo para uma peça com orientação NORTH (a usada pela API). */
	private static BlockPos local(BlockPos origem, Modelo m, int x, int y, int z) {
		return origem.offset(x, y, m.profundidade - 1 - z);
	}

	private static int placas(ServerLevel level, BlockPos o, int w, int d, int h) {
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(o.offset(-1, 0, -1), o.offset(w, h, d)))
			if (level.getBlockEntity(p) instanceof SignBlockEntity s && !s.getFrontText().getMessage(0, false).getString().isEmpty() && s.isWaxed())
				n++;
		return n;
	}

	// ---------------------------------------------------------------- registros

	private static void estruturasRegistradas(GameTestHelper helper) {
		helper.assertTrue(BuiltInRegistries.STRUCTURE_TYPE.containsKey(id("construcao_espirita")), "tipo de estrutura não registrado");
		helper.assertTrue(BuiltInRegistries.STRUCTURE_TYPE.containsKey(id("cidade")), "tipo cidade não registrado");
		helper.assertTrue(BuiltInRegistries.STRUCTURE_PIECE.containsKey(id("peca_espirita")), "tipo de peça não registrado");
		helper.assertTrue(BuiltInRegistries.STRUCTURE_PIECE.containsKey(id("peca_estrada")), "peça de estrada não registrada");
		var acesso = helper.getLevel().getServer().registryAccess();
		Registry<Structure> estruturas = acesso.lookupOrThrow(Registries.STRUCTURE);
		for (String s : ESTRUTURAS)
			helper.assertTrue(estruturas.containsKey(id(s)), "estrutura " + s + " não carregou");
		for (Modelo m : Modelo.values()) {
			if (m.lote)
				continue;
			Structure st = estruturas.getValue(id(m.id));
			helper.assertTrue(st instanceof EstruturaEspirita ee && ee.modelo() == m, "estrutura " + m.id + " com modelo errado");
		}
		for (EstruturaCidade.Porte porte : EstruturaCidade.Porte.values())
			helper.assertTrue(estruturas.getValue(id(porte.id)) instanceof EstruturaCidade ec && ec.porte() == porte, "cidade " + porte.id);
		Registry<StructureSet> conjuntos = acesso.lookupOrThrow(Registries.STRUCTURE_SET);
		for (String s : CONJUNTOS)
			helper.assertTrue(conjuntos.containsKey(id(s)), "structure_set " + s + " não carregou");
		// Cidades e vilas grandes no MESMO conjunto: nunca se sobrepõem (o conjunto exclui as vilas vanilla no JSON).
		StructureSet vg = conjuntos.getValue(id("vila_grande"));
		Set<Structure> doConjunto = new HashSet<>();
		vg.structures().forEach(e -> doConjunto.add(e.structure().value()));
		for (String c : new String[]{"povoado", "cidade_pequena", "cidade_media", "vila_grande"})
			helper.assertTrue(doConjunto.contains(estruturas.getValue(id(c))), c + " fora do conjunto vila_grande");
		helper.assertValueEqual(estruturas.get(RegistroMundo.CENTROS_ESPIRITAS).map(h -> h.size()).orElse(0), 3, "tag centros_espiritas");
		helper.assertValueEqual(estruturas.get(RegistroMundo.LOCAIS_ESPECIAIS).map(h -> h.size()).orElse(0), 9, "tag locais_especiais");
		helper.assertValueEqual(estruturas.get(RegistroMundo.VILAS_GRANDES).map(h -> h.size()).orElse(0), 5, "tag vilas_grandes");
		helper.assertValueEqual(estruturas.get(RegistroMundo.CIDADES).map(h -> h.size()).orElse(0), 3, "tag cidades");
		helper.succeed();
	}

	private static void estiloPorBioma(GameTestHelper helper) {
		var biomas = helper.getLevel().getServer().registryAccess().lookupOrThrow(Registries.BIOME);
		RandomSource r = RandomSource.create(1);
		helper.assertValueEqual(Estilo.doBioma(biomas.getOrThrow(Biomes.DESERT), r), Estilo.ARENITO, "deserto");
		helper.assertValueEqual(Estilo.doBioma(biomas.getOrThrow(Biomes.SAVANNA), r), Estilo.ACACIA, "savana");
		helper.assertValueEqual(Estilo.doBioma(biomas.getOrThrow(Biomes.TAIGA), r), Estilo.ABETO, "taiga");
		helper.assertValueEqual(Estilo.doBioma(biomas.getOrThrow(Biomes.SNOWY_PLAINS), r), Estilo.NEVE, "planície nevada");
		Estilo plan = Estilo.doBioma(biomas.getOrThrow(Biomes.PLAINS), r);
		helper.assertTrue(plan == Estilo.CARVALHO || plan == Estilo.TIJOLO || plan == Estilo.BRANCO, "planície: " + plan);
		// Ruas iguais em toda a cidade, mesmo com casas de estilos diferentes.
		helper.assertValueEqual(PlantasCidade.rua(Estilo.CARVALHO, true), PlantasCidade.rua(Estilo.BRANCO, true), "rua temperada");
		helper.succeed();
	}

	// ---------------------------------------------------------------- cidades: planta e geração

	private static String assinatura(List<StructurePiece> pecas) {
		StringBuilder sb = new StringBuilder();
		for (StructurePiece p : pecas)
			sb.append(p instanceof PecaEspirita pe ? pe.modelo().id + pe.variante() + pe.rotulo() : "estrada").append(p.getBoundingBox()).append(';');
		return sb.toString();
	}

	/** Várias seeds, portes e orientações: lotes sem sobreposição cobrindo a grade, prédios obrigatórios, limites. */
	private static void cidadePlanejamento(GameTestHelper helper) {
		for (EstruturaCidade.Porte porte : EstruturaCidade.Porte.values())
			for (long seed : new long[]{1, 2, 42, 1234567, -99})
				for (Direction dir : Direction.Plane.HORIZONTAL) {
					int n = porte.celulas;
					ChunkPos inicio = new ChunkPos((int) (seed % 50), -(int) (seed % 37));
					int minX = (inicio.x() - n / 2) * 16, minZ = (inicio.z() - n / 2) * 16;
					List<StructurePiece> a = EstruturaCidade.planejar(porte, minX, minZ, 70, dir, Estilo.CARVALHO, r -> Estilo.TIJOLO, RandomSource.create(seed));
					List<StructurePiece> b = EstruturaCidade.planejar(porte, minX, minZ, 70, dir, Estilo.CARVALHO, r -> Estilo.TIJOLO, RandomSource.create(seed));
					helper.assertValueEqual(assinatura(a), assinatura(b), "planta não determinística");
					int area = 0, estradas = 0;
					EnumSet<Modelo> modelos = EnumSet.noneOf(Modelo.class);
					List<BoundingBox> lotes = new ArrayList<>();
					for (StructurePiece p : a) {
						BoundingBox bb = p.getBoundingBox();
						helper.assertTrue(Math.abs((bb.minX() >> 4) - inicio.x()) <= 8 && Math.abs((bb.maxX() >> 4) - inicio.x()) <= 8
								&& Math.abs((bb.minZ() >> 4) - inicio.z()) <= 8 && Math.abs((bb.maxZ() >> 4) - inicio.z()) <= 8, porte.id + ": peça longe demais " + bb);
						if (p instanceof PecaEstrada) {
							estradas++;
							continue;
						}
						PecaEspirita pe = (PecaEspirita) p;
						helper.assertTrue(pe.modelo().lote, "lote com modelo isolado");
						for (BoundingBox o : lotes)
							helper.assertFalse(o.intersects(bb), porte.id + ": lotes sobrepostos " + o + " " + bb);
						lotes.add(bb);
						modelos.add(pe.modelo());
						area += bb.getXSpan() * bb.getZSpan();
						helper.assertTrue(bb.minX() >= minX && bb.maxX() < minX + n * 16 && bb.minZ() >= minZ && bb.maxZ() < minZ + n * 16, "lote fora da grade");
						helper.assertFalse(pe.rotulo().isEmpty(), "cidade sem nome");
					}
					helper.assertValueEqual(area, n * n * 256, porte.id + ": grade não coberta");
					helper.assertValueEqual(estradas, 4, "estradas de saída");
					helper.assertTrue(modelos.contains(Modelo.CENTRO_BAIRRO) || modelos.contains(Modelo.CENTRO_CIDADE), "sem centro espírita");
					helper.assertTrue(modelos.contains(Modelo.MERCADO), "sem mercado");
					helper.assertTrue(modelos.contains(Modelo.ESCOLINHA) || modelos.contains(Modelo.ESCOLA), "sem escola");
					helper.assertTrue(modelos.contains(Modelo.POSTO_SAUDE) || modelos.contains(Modelo.HOSPITAL), "sem saúde");
					helper.assertTrue(modelos.contains(Modelo.PRACA) || modelos.contains(Modelo.PRACINHA), "sem praça");
					if (porte != EstruturaCidade.Porte.POVOADO)
						helper.assertTrue(modelos.contains(Modelo.BIBLIOTECA), "sem biblioteca");
				}
		helper.succeed();
	}

	/**
	 * Terreno REAL do Overworld (gerador de ruído + biomas multinoise), sem carregar chunks: para várias seeds, roda a
	 * geração das cidades nos chunks candidatos do conjunto e confere que elas aparecem em biomas variados e que a
	 * geração é determinística.
	 */
	private static void cidadesTerrenoReal(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		var acesso = level.getServer().registryAccess();
		Holder<NoiseGeneratorSettings> ruido = acesso.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD);
		MultiNoiseBiomeSource biomas = MultiNoiseBiomeSource
				.createFromPreset(acesso.lookupOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD));
		NoiseBasedChunkGenerator gerador = new NoiseBasedChunkGenerator(biomas, ruido);
		Registry<Structure> estruturas = acesso.lookupOrThrow(Registries.STRUCTURE);
		RandomSpreadStructurePlacement colocacao = (RandomSpreadStructurePlacement) acesso.lookupOrThrow(Registries.STRUCTURE_SET).getValue(id("vila_grande")).placement();
		List<Holder<Structure>> cidades = new ArrayList<>();
		for (String c : new String[]{"cidade_media", "cidade_pequena", "povoado"})
			cidades.add(estruturas.get(id(c)).orElseThrow());
		Map<String, Integer> porPorte = new HashMap<>();
		Set<String> biomasVistos = new HashSet<>();
		int seedsComCidade = 0;
		long[] seeds = {12345L, -4242L, 8675309L};
		long inicio = System.currentTimeMillis();
		for (long seed : seeds) {
			RandomState estado = RandomState.create(acesso, NoiseGeneratorSettings.OVERWORLD, seed);
			int nestaSeed = 0;
			for (int rx = -3; rx <= 3 && nestaSeed < 3; rx++)
				for (int rz = -3; rz <= 3 && nestaSeed < 3; rz++) {
					ChunkPos cand = colocacao.getPotentialStructureChunk(seed, rx * colocacao.spacing(), rz * colocacao.spacing());
					Holder<Biome> b = biomas.getNoiseBiome(QuartPos.fromBlock(cand.getMiddleBlockX()), QuartPos.fromBlock(70), QuartPos.fromBlock(cand.getMiddleBlockZ()),
							estado.sampler());
					for (Holder<Structure> h : cidades) {
						if (!h.value().biomes().contains(b))
							continue;
						StructureStart st = h.value().generate(h, Level.OVERWORLD, acesso, gerador, biomas, estado, level.getStructureManager(), seed, cand, 0, level,
								bb -> h.value().biomes().contains(bb));
						if (!st.isValid())
							continue;
						StructureStart outra = h.value().generate(h, Level.OVERWORLD, acesso, gerador, biomas, estado, level.getStructureManager(), seed, cand, 0, level,
								bb -> h.value().biomes().contains(bb));
						helper.assertValueEqual(assinatura(st.getPieces()), assinatura(outra.getPieces()), "geração não determinística");
						porPorte.merge(h.getRegisteredName(), 1, Integer::sum);
						biomasVistos.add(b.getRegisteredName());
						nestaSeed++;
						break;
					}
				}
			if (nestaSeed > 0)
				seedsComCidade++;
		}
		ModEspiritismoMinecraftMod.LOGGER.info("[Mundo] Cidades em terreno real: {} em {} ms; biomas {}", porPorte, System.currentTimeMillis() - inicio, biomasVistos);
		helper.assertTrue(seedsComCidade >= 2, "cidades em poucas seeds: " + porPorte);
		helper.assertTrue(biomasVistos.size() >= 2, "cidades em poucos biomas: " + biomasVistos);
		helper.succeed();
	}

	/** Centros e locais especiais evitam os candidatos de cidade (o JSON só exclui as vilas vanilla). */
	private static void vizinhanca(GameTestHelper helper) {
		var acesso = helper.getLevel().getServer().registryAccess();
		RandomSpreadStructurePlacement colocacao = (RandomSpreadStructurePlacement) acesso.lookupOrThrow(Registries.STRUCTURE_SET).getValue(id("vila_grande")).placement();
		for (long seed : new long[]{3, 77, 1000}) {
			ChunkPos cand = colocacao.getPotentialStructureChunk(seed, 5 * colocacao.spacing(), -2 * colocacao.spacing());
			helper.assertTrue(Vizinhanca.candidatoPerto(acesso, seed, Vizinhanca.ASSENTAMENTOS, cand, 0), "o próprio candidato");
			helper.assertTrue(Vizinhanca.candidatoPerto(acesso, seed, Vizinhanca.ASSENTAMENTOS, new ChunkPos(cand.x() + 8, cand.z() - 8), 9), "candidato a 8 chunks");
			// Ponto equidistante: a mais de 9 chunks de qualquer candidato ninguém é bloqueado à toa.
			boolean algumLivre = false;
			for (int k = 0; k < colocacao.spacing() && !algumLivre; k += 4)
				algumLivre = !Vizinhanca.candidatoPerto(acesso, seed, Vizinhanca.ASSENTAMENTOS, new ChunkPos(cand.x() + k, cand.z() + k), 9);
			helper.assertTrue(algumLivre, "a vizinhança bloqueia tudo");
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- Mansão: missões; cidade: caridade

	private static void mansaoMissoes(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Player p = helper.makeMockPlayer(GameType.SURVIVAL);
		Villager cozinha = helper.spawn(EntityType.VILLAGER, new BlockPos(1, 1, 1));
		cozinha.setData(RegistroMundo.PAPEL, "mansao:" + Mansao.Setor.REFEITORIO.id);
		helper.assertValueEqual(Mansao.setorDe(cozinha), Mansao.Setor.REFEITORIO, "setor do voluntário");
		long antes = Mansao.mutirao(level).getOrDefault("total", 0L);
		ItemStack pao = new ItemStack(Items.BREAD, 20);
		helper.assertValueEqual(Mansao.entregar(p, Mansao.Setor.REFEITORIO, pao), 16, "pães aceitos");
		helper.assertValueEqual(pao.getCount(), 4, "pães restantes");
		helper.assertValueEqual(Mansao.mutirao(level).getOrDefault("total", 0L), antes + 16, "mutirão");
		ItemStack terra = new ItemStack(Items.DIRT, 5);
		helper.assertValueEqual(Mansao.entregar(p, Mansao.Setor.ESCOLA, terra), 0, "escola não aceita terra");
		helper.assertValueEqual(terra.getCount(), 5, "terra intacta");
		helper.assertValueEqual(Mansao.entregar(p, Mansao.Setor.ESCOLA, new ItemStack(Items.PAPER, 3)), 3, "papel para a escola");
		helper.assertValueEqual(Mansao.entregar(p, Mansao.Setor.SAUDE, new ItemStack(Items.BREAD)), 0, "setor só de conversa");
		// Cesta básica: 4 alimentos DIFERENTES.
		Mansao.entregar(p, Mansao.Setor.DEPOSITO, new ItemStack(Items.BREAD));
		helper.assertValueEqual(Mansao.entregar(p, Mansao.Setor.DEPOSITO, new ItemStack(Items.BREAD)), 0, "repetido na cesta");
		Mansao.entregar(p, Mansao.Setor.DEPOSITO, new ItemStack(Items.CARROT));
		Mansao.entregar(p, Mansao.Setor.DEPOSITO, new ItemStack(Items.POTATO));
		Mansao.entregar(p, Mansao.Setor.DEPOSITO, new ItemStack(Items.APPLE));
		helper.assertValueEqual(p.getData(RegistroMundo.PROGRESSO).getOrDefault("cestas", 0L), 1L, "cesta montada");
		helper.assertTrue(Mansao.status(p).contains("Mutirão desta semana"), "status da coordenação");
		cozinha.discard();
		helper.succeed();
	}

	private static void caridadeNaCidade(GameTestHelper helper) {
		Player p = helper.makeMockPlayer(GameType.SURVIVAL);
		p.snapTo(helper.absoluteVec(new Vec3(2, 1, 2)));
		Villager v = helper.spawn(EntityType.VILLAGER, new BlockPos(3, 1, 3));
		v.setData(RegistroMundo.PAPEL, "cidade:morador");
		EventosMundo.entrouNaCidade(p, "Vila de teste");
		helper.assertTrue(Jornada.famintoPara(v, p), "entrar na cidade deveria trazer uma prova de caridade");
		helper.assertTrue(EventosMundo.falaCidade("cidade:professora", 0) != null, "fala da professora");
		Jornada.saciar(v);
		v.discard();
		helper.succeed();
	}

	// ---------------------------------------------------------------- construções

	/** Uma etapa de construção: constrói; depois de alguns ticks (seções de entidades carregadas), verifica e limpa. */
	private record Etapa(Runnable construir, Runnable verificar, int espera) {
		Etapa(Runnable construir, Runnable verificar) {
			this(construir, verificar, 12);
		}
	}

	/**
	 * Espera (até 100 ticks, melhor esforço: os chunks ficam longe e precisam ser gerados) até todos os chunks da área terem entidades ativas e só então roda. Construir antes
	 * disso, com o servidor atrasado, perdia aldeões colocados em chunks que ainda não estavam ativos.
	 */
	private static void quandoAtivos(GameTestHelper helper, ServerLevel level, List<ChunkPos> chunks, Runnable corpo) {
		quandoAtivos(helper, level, chunks, corpo, 0);
	}

	private static void quandoAtivos(GameTestHelper helper, ServerLevel level, List<ChunkPos> chunks, Runnable corpo, int tentativa) {
		boolean prontos = chunks.stream().allMatch(c -> level.isPositionEntityTicking(c.getMiddleBlockPosition(level.getSeaLevel())));
		if (prontos || tentativa >= 100) { // melhor esforço: alguns chunks recém-gerados demoram muito sob carga
			corpo.run();
			return;
		}
		// O servidor de testes não dorme entre os ticks: 100 ticks passavam em milissegundos, antes de os chunks serem gerados em
		// segundo plano, e os voluntários dos chunks atrasados não eram encontrados. Aqui se dá tempo real à geração.
		if (tentativa >= 5)
			java.util.concurrent.locks.LockSupport.parkNanos(50_000_000L);
		helper.runAfterDelay(1, () -> quandoAtivos(helper, level, chunks, corpo, tentativa + 1));
	}

	private static void rodar(GameTestHelper helper, List<Etapa> etapas, int i, Runnable fim) {
		if (i >= etapas.size()) {
			fim.run();
			return;
		}
		Etapa e = etapas.get(i);
		e.construir().run();
		helper.runAfterDelay(e.espera(), () -> {
			e.verificar().run();
			rodar(helper, etapas, i + 1, fim);
		});
	}

	/** Assento do mod em {@code pos}, com a frente voltada para o bloco {@code frente}. */
	private static void assento(GameTestHelper helper, ServerLevel level, BlockPos pos, BlockPos frente, String id, String oQue) {
		var s = level.getBlockState(pos);
		helper.assertTrue(s.is(PecaEspirita.blocoMod(id).orElseThrow()), oQue + ": " + s);
		var lado = s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
		helper.assertValueEqual(pos.relative(lado), frente, oQue);
	}

	private static void centroPequeno(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos origem = origem(helper, ALTURA);
		Modelo m = Modelo.CENTRO_PEQUENO;
		List<ChunkPos> chunks = forcar(level, origem.getX() - 4, origem.getZ() - 4, origem.getX() + m.largura + 4, origem.getZ() + m.profundidade + 4);
		BlockPos[] porta = new BlockPos[1];
		quandoAtivos(helper, level, chunks, () -> rodar(helper, List.of(new Etapa(() -> {
			plataforma(level, origem, m.largura, m.profundidade);
			porta[0] = MundoApi.colocarCentroPequeno(level, origem, true);
		}, () -> {
			helper.assertTrue(level.getBlockState(porta[0]).getBlock() instanceof DoorBlock, "porta ausente: " + level.getBlockState(porta[0]));
			helper.assertValueEqual(porta[0], local(origem, m, 7, 1, 2), "posição da porta");
			helper.assertTrue(level.getBlockState(local(origem, m, 3, 0, 5)).is(Blocks.OAK_PLANKS), "piso do salão");
			helper.assertTrue(level.getBlockState(local(origem, m, 3, 2, 5)).isAir(), "interior não foi limpo");
			assento(helper, level, local(origem, m, 2, 1, 4), local(origem, m, 2, 1, 5), "banco_centro", "bancos do salão, virados para a mesa");
			var livro = PecaEspirita.blocoMod("livro_1857");
			if (livro.isPresent())
				helper.assertTrue(level.getBlockState(local(origem, m, 7, 2, 8)).is(livro.get()), "livro_1857 na mesa");
			else
				helper.assertTrue(level.getBlockState(local(origem, m, 7, 1, 8)).is(Blocks.LECTERN), "atril (substituto do livro) ausente");
			assento(helper, level, local(origem, m, 7, 1, 9), local(origem, m, 7, 1, 8), "cadeira_estudo", "cadeira do dirigente, de frente para o público");
			helper.assertFalse(level.getBlockState(local(origem, m, 1, -1, 2)).isAir(), "fundação ausente");
			AABB caixa = new AABB(origem).expandTowards(m.largura, 8, m.profundidade).inflate(4);
			for (String npc : new String[]{"dirigente", "passista"}) {
				var tipo = BuiltInRegistries.ENTITY_TYPE.getOptional(id(npc));
				if (tipo.isEmpty())
					continue;
				EntityType<?> t = tipo.get();
				helper.assertValueEqual(level.getEntities((Entity) null, caixa, en -> en.getType() == t).size(), 1, "NPC " + npc + " no centro");
			}
			limpar(level, origem, m.largura, m.profundidade, m.altura);
		})), 0, () -> {
			soltar(level, chunks);
			helper.succeed();
		}));
	}

	private static void todosModelos(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos origem = origem(helper, ALTURA + 30);
		List<ChunkPos> chunks = forcar(level, origem.getX() - 4, origem.getZ() - 4, origem.getX() + 48, origem.getZ() + 48);
		List<Etapa> etapas = new ArrayList<>();
		for (Modelo m : Modelo.values()) {
			if (m.lote || m.novoLocal() || m == Modelo.MANSAO_DO_CAMINHO)
				continue; // lotes, Mansão e locais novos (TestesLocais) têm testes próprios
			etapas.add(new Etapa(() -> {
				plataforma(level, origem, m.largura, m.profundidade);
				Estilo estilo = m.estiloFixo != null ? m.estiloFixo : Estilo.values()[m.ordinal() % 4];
				MundoApi.colocar(level, origem, m, estilo, m == Modelo.CASA_KARDEC);
			}, () -> {
				helper.assertFalse(level.getBlockState(local(origem, m, m.largura / 2, 0, m.profundidade / 2)).isAir(), m.id + ": sem piso");
				if (m == Modelo.CASA_KARDEC) {
					AABB kardec = new AABB(origem).expandTowards(m.largura, m.altura, m.profundidade).inflate(2);
					var achados = level.getEntitiesOfClass(AllanKardecEntity.class, kardec);
					helper.assertValueEqual(achados.size(), 1, "Allan Kardec na casa_kardec");
					helper.assertTrue(achados.get(0).isPersistenceRequired() && achados.get(0).hasHome(), "Kardec deveria ficar em casa");
					helper.assertTrue(achados.get(0).getY() > kardec.minY + 5, "Kardec deveria estar no gabinete do sobrado");
				}
				limpar(level, origem, m.largura, m.profundidade, m.altura + 8);
			}));
		}
		quandoAtivos(helper, level, chunks, () -> rodar(helper, etapas, 0, () -> {
			soltar(level, chunks);
			helper.succeed();
		}));
	}

	private static void mansaoSetores(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos origem = origem(helper, ALTURA + 60);
		Modelo m = Modelo.MANSAO_DO_CAMINHO;
		List<ChunkPos> chunks = forcar(level, origem.getX() - 4, origem.getZ() - 4, origem.getX() + m.largura + 4, origem.getZ() + m.profundidade + 4);
		AABB caixa = new AABB(origem).expandTowards(m.largura, m.altura, m.profundidade).inflate(2);
		quandoAtivos(helper, level, chunks, () -> rodar(helper, List.of(new Etapa(() -> {
			plataforma(level, origem, m.largura, m.profundidade);
			MundoApi.colocar(level, origem, m, Estilo.BAIANO, true);
		}, () -> {
			EnumSet<Mansao.Setor> vistos = EnumSet.noneOf(Mansao.Setor.class);
			for (Villager v : level.getEntitiesOfClass(Villager.class, caixa)) {
				Mansao.Setor s = Mansao.setorDe(v);
				if (s != null) {
					vistos.add(s);
					helper.assertTrue(v.getData(RegistroMundo.POSTO) != 0L && v.isPersistenceRequired(), "voluntário sem posto: " + s);
					helper.assertTrue(v.hasCustomName(), "voluntário sem nome: " + s);
				}
			}
			StringBuilder diag = new StringBuilder();
			for (Villager v : level.getEntitiesOfClass(Villager.class, caixa.inflate(48)))
				diag.append(v.getData(RegistroMundo.PAPEL)).append('@').append(v.blockPosition().subtract(origem).toShortString()).append(' ');
			helper.assertValueEqual(EnumSet.complementOf(vistos), EnumSet.noneOf(Mansao.Setor.class), "setores SEM voluntário (" + diag + ")");
			int n = placas(level, origem, m.largura, m.profundidade, 3);
			helper.assertTrue(n >= 15, "placas educativas: " + n);
			boolean livro = false;
			for (BlockPos p : BlockPos.betweenClosed(local(origem, m, 2, 1, 3), local(origem, m, 12, 1, 12)))
				if (level.getBlockEntity(p) instanceof LecternBlockEntity at && at.hasBook())
					livro = true;
			helper.assertTrue(livro, "livro da portaria");
			helper.assertTrue(level.getBlockState(local(origem, m, 59, 1, 60)).is(Blocks.RED_BED), "cama na casa-lar nova");
			var divaldo = BuiltInRegistries.ENTITY_TYPE.getOptional(id("divaldo_franco"));
			if (divaldo.isPresent())
				helper.assertValueEqual(level.getEntities((Entity) null, caixa, e -> e.getType() == divaldo.get()).size(), 1, "Divaldo no salão");
			limpar(level, origem, m.largura, m.profundidade, m.altura + 4);
		}, 40)), 0, () -> {
			soltar(level, chunks);
			helper.succeed();
		}));
	}

	private static void lotesCidade(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos origem = origem(helper, ALTURA + 90);
		List<ChunkPos> chunks = forcar(level, origem.getX() - 4, origem.getZ() - 4, origem.getX() + 36, origem.getZ() + 36);
		int var = (1 << EstruturaCidade.BIT_MORADOR) | (1 << EstruturaCidade.BIT_PAVIMENTO) | (1 << EstruturaCidade.BIT_RUA_LESTE) | (1 << EstruturaCidade.BIT_RUA_FUNDO);
		EnumSet<Modelo> publicos = EnumSet.of(Modelo.PRACA, Modelo.CENTRO_BAIRRO, Modelo.CENTRO_CIDADE, Modelo.ESCOLINHA, Modelo.ESCOLA, Modelo.POSTO_SAUDE, Modelo.HOSPITAL,
				Modelo.MERCADO, Modelo.BIBLIOTECA, Modelo.HOSPEDARIA, Modelo.OFICINA, Modelo.CENTRO_COMUNITARIO);
		Estilo[] estilos = {Estilo.CARVALHO, Estilo.ARENITO, Estilo.NEVE, Estilo.ACACIA, Estilo.ABETO};
		List<Etapa> etapas = new ArrayList<>();
		int i = 0;
		for (Modelo m : Modelo.values()) {
			if (!m.lote || m.metropole())
				continue; // os lotes de metrópole são conferidos em TestesPredios
			Estilo est = estilos[i++ % estilos.length];
			etapas.add(new Etapa(() -> {
				plataforma(level, origem, m.largura, m.profundidade);
				MundoApi.colocarLote(level, origem, m, est, var, "Vila Teste");
			}, () -> {
				helper.assertTrue(level.getBlockState(local(origem, m, 1, 0, 1)).is(PlantasCidade.rua(est, true)), m.id + ": rua");
				helper.assertTrue(level.getBlockState(local(origem, m, m.largura - 2, 0, m.profundidade - 2)).is(PlantasCidade.rua(est, true)), m.id + ": rua do fundo");
				helper.assertTrue(level.getBlockState(local(origem, m, 3, 3, 3)).is(Blocks.LANTERN), m.id + ": poste de luz");
				if (publicos.contains(m))
					helper.assertTrue(placas(level, origem, m.largura, m.profundidade, 3) >= 1, m.id + ": sem placa");
				AABB caixa = new AABB(origem).expandTowards(m.largura, m.altura, m.profundidade).inflate(1);
				if (m != Modelo.CENTRO_CIDADE && m != Modelo.CENTRO_BAIRRO)
					helper.assertTrue(!level.getEntitiesOfClass(Villager.class, caixa, v -> v.getData(RegistroMundo.PAPEL).startsWith("cidade:")).isEmpty(),
							m.id + ": sem morador");
				limpar(level, origem, m.largura, m.profundidade, m.altura);
			}));
		}
		quandoAtivos(helper, level, chunks, () -> rodar(helper, etapas, 0, () -> {
			soltar(level, chunks);
			helper.succeed();
		}));
	}

	/** Estrada sobre terreno com um lago: caminho no chão e ponte de tábuas sobre a água. */
	private static void estradaPonte(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos o = origem(helper, ALTURA + 120);
		List<ChunkPos> chunks = forcar(level, o.getX() - 2, o.getZ() - 2, o.getX() + 18, o.getZ() + 18);
		// Céu limpo acima do terreno de teste (os mapas de altura vivos precisam disso).
		BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
		for (int x = 0; x < 16; x++)
			for (int z = 0; z < 5; z++)
				for (int y = 0; y < 60; y++) {
					q.set(o.getX() + x, o.getY() + y, o.getZ() + z);
					if (!level.getBlockState(q).isAir())
						level.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16);
				}
		for (int x = 0; x < 16; x++)
			for (int z = 0; z < 5; z++) {
				level.setBlock(o.offset(x, -2, z), Blocks.STONE.defaultBlockState(), 2 | 16);
				level.setBlock(o.offset(x, -1, z), x >= 6 && x <= 9 ? Blocks.WATER.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16);
			}
		BoundingBox bb = new BoundingBox(o.getX(), o.getY() - 20, o.getZ() + 1, o.getX() + 15, o.getY() + 20, o.getZ() + 3);
		PecaEstrada estrada = new PecaEstrada(bb, Estilo.CARVALHO, "Vila Teste", o.getX() + 15, o.getZ() + 2, Direction.EAST);
		int h = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, o.getX() + 2, o.getZ() + 2);
		helper.assertValueEqual(h, o.getY(), "altura do terreno de teste");
		estrada.construir(level, new BoundingBox(o.getX() - 2, level.getMinY(), o.getZ() - 2, o.getX() + 18, level.getMaxY(), o.getZ() + 18));
		helper.assertTrue(level.getBlockState(o.offset(2, -1, 2)).is(Blocks.DIRT_PATH), "caminho no chão: " + level.getBlockState(o.offset(2, -1, 2)));
		helper.assertTrue(level.getBlockState(o.offset(7, 0, 2)).is(Blocks.OAK_PLANKS), "ponte sobre a água: " + level.getBlockState(o.offset(7, 0, 2)));
		helper.assertTrue(level.getBlockState(o.offset(8, 1, 1)).is(Blocks.OAK_FENCE), "guarda-corpo: " + level.getBlockState(o.offset(8, 1, 1)));
		helper.assertTrue(level.getBlockState(o.offset(7, -1, 2)).is(Blocks.WATER), "a água continua sob a ponte");
		limpar(level, o.offset(0, -1, 0), 16, 16, 6);
		soltar(level, chunks);
		helper.succeed();
	}
}
