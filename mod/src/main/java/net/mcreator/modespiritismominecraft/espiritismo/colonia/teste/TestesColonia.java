package net.mcreator.modespiritismominecraft.espiritismo.colonia.teste;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.protecao.ZonasProtegidas;
import net.mcreator.modespiritismominecraft.espiritismo.protecao.PoliticaProtecao;
import net.mcreator.modespiritismominecraft.espiritismo.protecao.MensagensProtecao;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.PlanoColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ConstrucaoColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Consumer;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.ArrayList;

/** GameTests da área "colonia" (cidade de Nosso Lar, flores, aeróbus) e da proteção. Só com GameTest habilitado. */
@EventBusSubscriber
public final class TestesColonia {
	private static final Identifier ESTRUTURA_VAZIA = Identifier.withDefaultNamespace("empty");

	private record Teste(int maxTicks, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("col_layout_pontos", new Teste(100, TestesColonia::layout));
		TESTES.put("col_linhas_e_estacoes", new Teste(20, TestesColonia::linhas));
		TESTES.put("col_essenciais_rapidas_sem_itens", new Teste(200, TestesColonia::essenciais));
		TESTES.put("col_pecas_flores_validas", new Teste(200, TestesColonia::pecasSoltas));
		TESTES.put("col_cidade_inteira_em_memoria", new Teste(6000, CidadeInteira::testar));
		TESTES.put("col_geracao_do_mundo", new Teste(2000, MundoColonia::geracao));
		TESTES.put("col_mundo_antigo_atualiza", new Teste(2000, MundoColonia::mundoAntigo));
		TESTES.put("col_protecao_quebra", new Teste(40, TestesColonia::protecaoQuebra));
		TESTES.put("col_protecao_colocacao", new Teste(40, TestesColonia::protecaoColocacao));
		TESTES.put("col_protecao_explosao", new Teste(40, TestesColonia::protecaoExplosao));
		TESTES.put("col_protecao_fogo_fluido_pistao", new Teste(60, TestesColonia::protecaoFogoFluidoPistao));
		TESTES.put("col_protecao_mobs_e_politica", new Teste(40, TestesColonia::protecaoMobsPolitica));
	}

	private TestesColonia() {
	}

	/** Vigia de itens: conta todo ItemEntity que surgir na área vigiada (mesmo que o chunk descarregue depois). */
	private record Vigia(ResourceKey<Level> dim, AABB area, int[] contagem) {
	}

	private static final List<Vigia> VIGIAS = new java.util.concurrent.CopyOnWriteArrayList<>();

	@SubscribeEvent
	public static void itemSurgiu(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
		if (VIGIAS.isEmpty() || !(event.getEntity() instanceof ItemEntity item) || event.getLevel().isClientSide())
			return;
		for (Vigia v : VIGIAS)
			if (v.dim() == event.getLevel().dimension() && v.area().contains(item.position())) {
				v.contagem()[0]++;
				ModEspiritismoMinecraftMod.LOGGER.warn("[Colonia][teste] item solto: {} em {}", item.getItem(), item.blockPosition());
			}
	}

	private static Vigia vigiar(ServerLevel level, BlockPos centro, int raio) {
		Vigia v = new Vigia(level.dimension(), new AABB(centro).inflate(raio, 120, raio), new int[1]);
		VIGIAS.add(v);
		return v;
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
		Holder<TestEnvironmentDefinition<?>> ambiente = event.registerEnvironment(id("col_padrao"));
		TESTES.forEach((nome, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(ambiente, ESTRUTURA_VAZIA, t.maxTicks(), 0, true))));
	}

	// ================================================================ Traçado (puro)

	private static void layout(GameTestHelper helper) {
		Map<String, BlockPos> p = LayoutColonia.pontosRelativos();
		for (String n : new String[]{"governadoria", "regeneracao", "auxilio", "comunicacao", "esclarecimento", "elevacao", "uniao_divina", "camaras_retificacao", "hospital",
				"biblioteca", "escola", "praca", "bosque", "residencias", "estacao_aerobus", "portao_norte", "portao_sul", "portao_leste", "portao_oeste", "chegada", "mirante",
				"mirante_npc", "centro", "mirante_entrada", "auxilio_entrada", "reservatorio", "estacao_bosque", "estacao_auxilio",
				// traçado v3
				"governadoria_salao", "hospital_alas", "biblioteca_atrio", "jardins_de_cura", "auditorio", "campo_da_musica", "campo_da_musica_palco", "torre_comunicacao", "oficinas",
				"lago", "ponte_rio_azul", "posto_norte", "posto_sul", "posto_leste", "posto_oeste", "estacao_hospital", "estacao_biblioteca", "estacao_portao_norte"})
			helper.assertTrue(p.containsKey(n), "ponto ausente: " + n);
		// Todos dentro da muralha
		for (var e : p.entrySet())
			helper.assertTrue(LayoutColonia.raio(e.getValue().getX(), e.getValue().getZ()) < LayoutColonia.R_MURO - 2, "ponto fora da muralha: " + e.getKey());
		// Traçado v4
		for (String n : new String[]{"mirante_terra", "mirante_terra_entrada", "tunel_glicinias", "cascata", "pavilhao_aguas", "pavilhao_saber", "pavilhao_musica", "pavilhao_cura",
				"pavilhao_glicinias", "pavilhao_oficinas", "estacao_mirante_terra", "estacao_residencias", "estacao_musica", "estacao_torre"})
			helper.assertTrue(p.containsKey(n), "ponto ausente: " + n);
		// Auxílio a oeste da praça (as mensagens de Planos dizem isso)
		helper.assertTrue(p.get("auxilio").getX() < -40 && Math.abs(p.get("auxilio").getZ()) < 10, "Auxílio deveria ficar a oeste");
		// Edifícios: dentro da muralha, fora de vias e águas, e sem sobreposição (com 1 bloco de folga)
		List<LayoutColonia.Edificio> ed = LayoutColonia.edificios();
		Set<LayoutColonia.Setor> setores = new HashSet<>();
		Map<LayoutColonia.Tipo, Integer> conta = new java.util.EnumMap<>(LayoutColonia.Tipo.class);
		Map<Long, String> dono = new java.util.HashMap<>();
		Set<String> ids = new HashSet<>();
		for (LayoutColonia.Edificio a : ed) {
			helper.assertTrue(ids.add(a.id()), "id repetido: " + a.id());
			if (a.tipo() == LayoutColonia.Tipo.MINISTERIO || a.tipo() == LayoutColonia.Tipo.CAMARAS)
				setores.add(a.setor());
			conta.merge(a.tipo(), 1, Integer::sum);
			for (int[] c : new int[][]{{a.x0(), a.z0()}, {a.x1(), a.z1()}, {a.x0(), a.z1()}, {a.x1(), a.z0()}})
				helper.assertTrue(LayoutColonia.raio(c[0], c[1]) < LayoutColonia.R_MURO - 4, "edifício encosta na muralha: " + a.id());
			for (int x = a.x0(); x <= a.x1() + 1; x++)
				for (int z = a.z0(); z <= a.z1() + 1; z++) {
					String outro = dono.put(BlockPos.asLong(x, 0, z), a.id());
					helper.assertTrue(outro == null, "edifícios sobrepostos: " + a.id() + " e " + outro);
					if (a.tipo() != LayoutColonia.Tipo.GOVERNADORIA && x <= a.x1() && z <= a.z1())
						// a estação central é a única peça que fica, de propósito, na praça
						helper.assertTrue(LayoutColonia.chao(x, z) == (a.id().equals("estacao_aerobus") ? LayoutColonia.Chao.PRACA : LayoutColonia.Chao.GRAMA) && LayoutColonia.relevo(x, z) == 0, "edifício sobre " + LayoutColonia.chao(x, z) + ": " + a.id());
				}
		}
		helper.assertValueEqual(setores.size(), 6, "seis Ministérios");
		helper.assertTrue(conta.get(LayoutColonia.Tipo.CASA) >= 1000, "poucas casas nos bairros: " + conta);
		helper.assertTrue(conta.get(LayoutColonia.Tipo.PREDIO) >= 300, "poucos prédios nas pontas da estrela: " + conta);
		helper.assertTrue(conta.get(LayoutColonia.Tipo.PRACINHA) >= 20 && conta.get(LayoutColonia.Tipo.PAVILHAO) == 6, "pracinhas e pavilhões: " + conta);
		// Variedade: nenhum vizinho imediato igual em sequência longa; todas as formas de casa aparecem em todo setor.
		for (LayoutColonia.Setor s : LayoutColonia.Setor.values()) {
			Set<Integer> formas = new HashSet<>();
			for (LayoutColonia.Edificio e : ed)
				if (e.tipo() == LayoutColonia.Tipo.CASA && e.setor() == s)
					formas.add(e.variante());
			helper.assertValueEqual(formas.size(), 7, "formas de casa no setor " + s);
		}
		int iguais = 0;
		LayoutColonia.Edificio ant = null;
		for (LayoutColonia.Edificio e : ed)
			if (e.tipo() == LayoutColonia.Tipo.CASA) {
				iguais = ant != null && ant.variante() == e.variante() ? iguais + 1 : 0;
				helper.assertTrue(iguais < 5, "casas iguais em fila: " + e.id());
				ant = e;
			}
		// Escala pedida (raio de 600 a 800) e semântica de R_MURO (eixo da muralha).
		helper.assertTrue(LayoutColonia.R_MURO >= 600 && LayoutColonia.R_MURO <= 800 && LayoutColonia.chao(LayoutColonia.R_MURO, 0) == LayoutColonia.Chao.MURO
				&& LayoutColonia.chao(LayoutColonia.R_MURO - 4, 0) != LayoutColonia.Chao.MURO, "eixo da muralha");
		helper.assertTrue(LayoutColonia.chao(0, LayoutColonia.R_MURO - 30) == LayoutColonia.Chao.AVENIDA && LayoutColonia.chao(LayoutColonia.polar(45, LayoutColonia.R_MURO)[0],
				LayoutColonia.polar(45, LayoutColonia.R_MURO)[1]) == LayoutColonia.Chao.MURO, "avenida sul e muralha");
		// As seis avenidas cruzam o canal por pontes.
		for (int a : LayoutColonia.AVENIDAS) {
			int[] c = LayoutColonia.polar(a, LayoutColonia.R_CANAL);
			helper.assertTrue(LayoutColonia.chao(c[0], c[1]) == LayoutColonia.Chao.PONTE, "ponte da avenida " + a);
		}
		// Pontos de chão não caem dentro de paredes nem na água
		for (var e : p.entrySet()) {
			BlockPos b = e.getValue();
			LayoutColonia.Chao c = LayoutColonia.chao(b.getX(), b.getZ());
			helper.assertTrue(c != LayoutColonia.Chao.MURO && c != LayoutColonia.Chao.AGUA && c != LayoutColonia.Chao.MARGEM, "ponto mal posto: " + e.getKey() + " (" + c + ")");
		}
		helper.assertTrue(LayoutColonia.Setor.de(181) == LayoutColonia.Setor.AUXILIO && LayoutColonia.Setor.de(359) == LayoutColonia.Setor.ESCLARECIMENTO, "setores por ângulo");
		helper.succeed();
	}

	// ================================================================ Utilidades

	private static int itensNaArea(ServerLevel level, BlockPos centro, int raio) {
		return level.getEntitiesOfClass(ItemEntity.class, new AABB(centro).inflate(raio, 80, raio)).size();
	}

	/** Monta um "terreno natural" bagunçado perto da chegada: morro com flores e plantas altas. */
	private static List<BlockPos> baguncaNatural(ServerLevel level, BlockPos origem) {
		List<BlockPos> flores = new ArrayList<>();
		int g = origem.getY();
		BlockPos chegada = LayoutColonia.pontosRelativos().get("chegada"), mirante = LayoutColonia.pontosRelativos().get("mirante");
		for (BlockPos m : new BlockPos[]{chegada.east(14), chegada, mirante.north(4)})
			for (int dx = -3; dx <= 3; dx++)
				for (int dz = -3; dz <= 3; dz++) {
					int x = origem.getX() + m.getX() + dx, z = origem.getZ() + m.getZ() + dz;
					for (int y = g + 1; y <= g + 4; y++)
						level.setBlock(new BlockPos(x, y, z), y == g + 4 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), 2);
					BlockPos topo = new BlockPos(x, g + 5, z);
					if ((dx + dz) % 3 == 0) {
						level.setBlock(topo, Blocks.SUNFLOWER.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER), 2);
						level.setBlock(topo.above(), Blocks.SUNFLOWER.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
					} else
						level.setBlock(topo, (dx & 1) == 0 ? Blocks.DANDELION.defaultBlockState() : Blocks.SHORT_GRASS.defaultBlockState(), 2);
					flores.add(topo);
				}
		return flores;
	}

	// ================================================================ Zonas essenciais

	private static void essenciais(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos base = helper.absolutePos(BlockPos.ZERO);
		BlockPos sug = new BlockPos(base.getX() - 1500, 0, base.getZ() + 1500);
		int g = PlanoColonia.alturaDaCidade(level, sug.getX(), sug.getZ());
		BlockPos origem = new BlockPos(sug.getX(), g, sug.getZ());
		List<BlockPos> morro = baguncaNatural(level, origem);
		Vigia vigia = vigiar(level, origem, LayoutColonia.R_MARGEM + 8);
		long t0 = System.nanoTime();
		Map<String, Long> pontos = ConstrucaoColonia.construir(level, sug);
		long ms = (System.nanoTime() - t0) / 1_000_000;
		ModEspiritismoMinecraftMod.LOGGER.info("[Colonia][teste] zonas essenciais: {} ms", ms);
		helper.assertTrue(ms < 5000, "zonas essenciais lentas demais: " + ms + " ms");
		BlockPos chegada = BlockPos.of(pontos.get("chegada"));
		helper.assertTrue(pisoCamaras(level.getBlockState(chegada.below())), "piso das Câmaras");
		helper.assertTrue(level.getBlockState(chegada).isAir() && level.getBlockState(chegada.above()).isAir(), "chegada obstruída");
		helper.assertTrue(level.getBlockState(BlockPos.of(pontos.get("auxilio"))).is(Blocks.LECTERN), "atril do Auxílio");
		helper.assertTrue(level.getBlockState(BlockPos.of(pontos.get("mirante"))).is(Blocks.LECTERN), "atril do Mirante");
		helper.assertTrue(ConstrucaoColonia.obra(level) == null, "fora de Nosso Lar não deveria haver obra");
		for (BlockPos n : morro)
			helper.assertFalse(level.getBlockState(n).is(Blocks.SUNFLOWER), "girassol do morro deveria ter saído: " + n);
		helper.runAfterDelay(20, () -> {
			VIGIAS.remove(vigia);
			helper.assertValueEqual(vigia.contagem()[0] + itensNaArea(level, chegada, 60), 0, "itens soltos perto da chegada (flores quebradas?)");
			helper.succeed();
		});
	}

	private static boolean pisoCamaras(BlockState s) {
		return s.is(Blocks.SMOOTH_QUARTZ) || s.is(Blocks.CALCITE);
	}

	// ================================================================ Linhas do aeróbus

	private static void linhas(GameTestHelper helper) {
		Map<String, List<String>> linhas = LayoutColonia.linhasAerobus();
		Map<String, BlockPos> p = LayoutColonia.pontosRelativos();
		helper.assertValueEqual(linhas.size(), 6, "linhas do aeróbus");
		Map<String, Integer> passa = new LinkedHashMap<>();
		int circulares = 0;
		for (var linha : linhas.entrySet()) {
			boolean circ = LayoutColonia.circular(linha.getKey());
			circulares += circ ? 1 : 0;
			helper.assertTrue(linha.getValue().size() >= 5, "linha curta: " + linha.getKey());
			for (String id : linha.getValue()) {
				passa.merge(id, 1, Integer::sum);
				helper.assertTrue(p.containsKey(id) && LayoutColonia.edificio(id) != null, "estação sem ponto: " + id);
				if (circ)
					helper.assertTrue(LayoutColonia.linhaDe(id).equals(linha.getKey()), "linha de " + id);
				String curto = LayoutColonia.nomeCurto(id);
				helper.assertTrue(!curto.isEmpty() && curto.length() <= 15, "nome curto ruim: '" + curto + "' (" + id + ")");
			}
		}
		helper.assertValueEqual(circulares, 4, "linhas circulares");
		int estacoes = 0;
		for (LayoutColonia.Edificio e : LayoutColonia.edificios())
			estacoes += e.tipo() == LayoutColonia.Tipo.ESTACAO ? 1 : 0;
		helper.assertValueEqual(estacoes, 36, "estações do aeróbus");
		helper.assertValueEqual(LayoutColonia.destinosAerobus().keySet(), new java.util.LinkedHashSet<>(passa.keySet()), "toda estação tem linha e vice-versa");
		// Uma estação perto de cada destino nomeado e de cada casa.
		for (var e : p.entrySet())
			helper.assertTrue(maisPerto(p, e.getValue().getX(), e.getValue().getZ()) <= 150, "destino longe do aeróbus: " + e.getKey() + " " + (int) maisPerto(p, e.getValue().getX(), e.getValue().getZ()));
		for (LayoutColonia.Edificio e : LayoutColonia.edificios())
			helper.assertTrue(maisPerto(p, e.cx(), e.cz()) <= 200, "edifício longe do aeróbus: " + e.id() + " " + (int) maisPerto(p, e.cx(), e.cz()));
		helper.succeed();
	}

	private static double maisPerto(Map<String, BlockPos> p, int x, int z) {
		double d = Double.MAX_VALUE;
		for (String id : LayoutColonia.destinosAerobus().keySet())
			d = Math.min(d, LayoutColonia.raio(p.get(id).getX() - x, p.get(id).getZ() - z));
		return d;
	}

	// ================================================================ Peças soltas: flores com suporte válido, sem itens, idempotência

	/**
	 * Regressão do bug das flores (PROMPT V3 §16), versão leve: constrói, logo acima do próprio teste, os Jardins de
	 * Cura, uma casa de cada tipo, uma estação, um Posto, prédios e as peças dos parques; registra todas as plantas; reconstrói tudo (como numa
	 * reentrada) e confere que nenhuma planta sumiu, que todas têm suporte válido e que nenhum item caiu.
	 */
	private static void pecasSoltas(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos base = helper.absolutePos(BlockPos.ZERO);
		BlockPos alto = new BlockPos((base.getX() >> 4) << 4, base.getY() + 170, (base.getZ() >> 4) << 4);
		List<LayoutColonia.Edificio> alvos = new ArrayList<>();
		alvos.add(LayoutColonia.edificio("jardins_de_cura"));
		alvos.add(LayoutColonia.edificio("estacao_hospital"));
		alvos.add(LayoutColonia.edificio("posto_norte"));
		for (String id : new String[]{"pavilhao_saber", "tunel_glicinias", "cascata", "mirante_terra", "predio_0", "predio_1", "pracinha_0"})
			if (LayoutColonia.edificio(id) != null)
				alvos.add(LayoutColonia.edificio(id));
		for (int v = 0; v < 7; v++)
			for (LayoutColonia.Edificio e : LayoutColonia.edificios())
				if (e.tipo() == LayoutColonia.Tipo.CASA && e.variante() == v) {
					alvos.add(e);
					break;
				}
		helper.assertTrue(alvos.size() >= 16, "peças do teste");
		Vigia vigia = vigiar(level, alto.offset(100, 0, 0), 220);
		Set<Long> plantas = new HashSet<>();
		List<BlockPos> lugares = new ArrayList<>();
		int x = 40;
		for (LayoutColonia.Edificio e : alvos) {
			BlockPos onde = alto.offset(x, 0, 40);
			lugares.add(onde);
			PlanoColonia.construirSolto(onde, e, plantas).executarTudo(level);
			x += Math.max(e.largX(), e.profZ()) / 2 + 24;
		}
		int total = plantas.size();
		helper.assertTrue(total > 600, "poucas plantas nos jardins/casas: " + total);
		// Atril da estação e do posto no lugar; vão livre para o aeróbus (que é uma entidade).
		helper.assertTrue(level.getBlockState(lugares.get(1).above()).is(Blocks.LECTERN), "atril da estação");
		for (int dy = 5; dy <= 10; dy++)
			helper.assertTrue(level.getBlockState(lugares.get(1).above(dy)).isAir(), "o vão do aeróbus sobre a estação deve estar livre");
		helper.assertTrue(level.getBlockState(lugares.get(1).offset(0, 3, -6)).is(Blocks.LECTERN), "atril da plataforma");
		for (BlockPos p : BlockPos.betweenClosed(lugares.get(1).offset(-7, 3, -2), lugares.get(1).offset(7, 10, 2)))
			helper.assertTrue(level.getBlockState(p).isAir(), "algo ocupa o vão de pouso: " + p.subtract(lugares.get(1)).toShortString());
		// "Reentrada": reconstruir tudo não remove nem duplica plantas.
		Set<Long> segunda = new HashSet<>();
		for (int i = 0; i < alvos.size(); i++)
			PlanoColonia.construirSolto(lugares.get(i), alvos.get(i), segunda).executarTudo(level);
		helper.runAfterDelay(30, () -> {
			VIGIAS.remove(vigia);
			int perdidas = 0, invalidas = 0;
			StringBuilder relatorio = new StringBuilder();
			for (long l : plantas) {
				BlockPos p = BlockPos.of(l);
				BlockState s = level.getBlockState(p);
				if (s.isAir()) {
					perdidas++;
					if (relatorio.length() < 300)
						relatorio.append(" sumiu:").append(p.toShortString());
				} else if (!s.canSurvive(level, p)) {
					invalidas++;
					if (relatorio.length() < 300)
						relatorio.append(" sem suporte:").append(s.getBlock().getName().getString()).append('@').append(p.toShortString());
				}
			}
			helper.assertValueEqual(perdidas, 0, "plantas que sumiram após a reconstrução:" + relatorio);
			helper.assertValueEqual(invalidas, 0, "plantas sem suporte válido:" + relatorio);
			helper.assertTrue(plantas.containsAll(segunda), "a reconstrução plantou em lugares novos: " + (segunda.size() - total));
			helper.assertValueEqual(vigia.contagem()[0], 0, "itens soltos (plantas quebradas)");
			helper.succeed();
		});
	}

	// ================================================================ Proteção
	// As áreas de teste da proteção (7x7x7) ficam longe da grade do GameTest, que só deixa 5 blocos entre testes.

	/** Área de teste de proteção, deslocada da grade (índice k por teste). */
	private record Area(GameTestHelper helper, BlockPos base) {
		Area(GameTestHelper helper, int k) {
			this(helper, helper.absolutePos(BlockPos.ZERO).offset(600 + k * 40, 0, 600 + k * 40));
		}

		BlockPos abs(BlockPos rel) {
			return base.offset(rel);
		}

		void set(BlockPos rel, net.minecraft.world.level.block.Block b) {
			helper.getLevel().setBlock(abs(rel), b.defaultBlockState(), 2);
		}

		void set(BlockPos rel, BlockState st) {
			helper.getLevel().setBlock(abs(rel), st, 2);
		}

		BlockState st(BlockPos rel) {
			return helper.getLevel().getBlockState(abs(rel));
		}

		BoundingBox zona() {
			return BoundingBox.fromCorners(abs(BlockPos.ZERO), abs(new BlockPos(6, 6, 6)));
		}
	}

	/** Ver {@link net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste}: nunca setChunkForced nos testes. */
	private static final java.util.Map<BoundingBox, java.util.List<net.minecraft.world.level.ChunkPos>> AREAS = new java.util.HashMap<>();

	private static void forcar(GameTestHelper helper, BoundingBox z, boolean sim) {
		if (sim)
			AREAS.put(z, net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.carregar(helper.getLevel(), z.minX(), z.minZ(), z.maxX(), z.maxZ()));
		else {
			var chunks = AREAS.remove(z);
			if (chunks != null)
				net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.soltar(helper.getLevel(), chunks);
		}
	}

	/** Registra a zona protegida, força o chunk (para pistões/fogo funcionarem de verdade) e roda o corpo 5 ticks depois. */
	private static void comZona(Area ar, Consumer<BoundingBox> corpo) {
		GameTestHelper helper = ar.helper();
		BoundingBox z = ar.zona();
		forcar(helper, z, true);
		ZonasProtegidas.registrar(helper.getLevel().dimension(), z);
		helper.runAfterDelay(5, () -> {
			try {
				corpo.accept(z);
			} catch (RuntimeException e) {
				ZonasProtegidas.remover(helper.getLevel().dimension(), z);
				forcar(helper, z, false);
				throw e;
			}
		});
	}

	private static void fim(Area ar, int delay, Runnable verificacao) {
		GameTestHelper helper = ar.helper();
		BoundingBox z = ar.zona();
		helper.runAfterDelay(delay, () -> {
			try {
				verificacao.run();
			} finally {
				ZonasProtegidas.remover(helper.getLevel().dimension(), z);
				forcar(helper, z, false);
			}
			helper.succeed();
		});
	}

	private static void chao(Area ar) {
		for (int x = 0; x <= 6; x++)
			for (int z = 0; z <= 6; z++)
				ar.set(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
	}

	private static void protecaoQuebra(GameTestHelper helper) {
		Area ar = new Area(helper, 0);
		comZona(ar, z -> {
			chao(ar);
			Map<BlockPos, BlockState> alvos = new LinkedHashMap<>();
			alvos.put(new BlockPos(1, 1, 1), Blocks.POPPY.defaultBlockState());
			alvos.put(new BlockPos(2, 1, 1), Blocks.STONE_BRICKS.defaultBlockState());
			alvos.put(new BlockPos(3, 1, 1), Blocks.OAK_LOG.defaultBlockState());
			alvos.put(new BlockPos(4, 1, 1), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
			alvos.put(new BlockPos(5, 1, 1), Blocks.POTTED_POPPY.defaultBlockState());
			alvos.forEach((p, s) -> ar.set(p, s));
			alvos.put(new BlockPos(1, 0, 3), Blocks.GRASS_BLOCK.defaultBlockState());
			ServerPlayer p = helper.makeMockServerPlayerInLevel();
			try {
				helper.assertFalse(PoliticaProtecao.isento(p), "jogador de teste não é operador");
				for (BlockPos rel : alvos.keySet()) {
					boolean quebrou = p.gameMode.destroyBlock(ar.abs(rel));
					helper.assertFalse(quebrou, "quebrou bloco protegido em " + rel);
				}
			} finally {
				helper.getLevel().getServer().getPlayerList().remove(p);
			}
			fim(ar, 5, () -> {
				alvos.forEach((rel, s) -> helper.assertTrue(ar.st(rel).is(s.getBlock()), "bloco mudou em " + rel + ": " + ar.st(rel)));
				helper.assertValueEqual(itensNaArea(helper.getLevel(), ar.abs(new BlockPos(3, 1, 3)), 4), 0, "itens soltos");
			});
		});
	}

	private static void protecaoColocacao(GameTestHelper helper) {
		Area ar = new Area(helper, 1);
		comZona(ar, z -> {
			chao(ar);
			ServerPlayer p = helper.makeMockServerPlayerInLevel();
			try {
				ServerLevel level = helper.getLevel();
				BlockPos alvo = ar.abs(new BlockPos(2, 0, 2));
				BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(alvo).add(0, 0.5, 0), Direction.UP, alvo, false);
				// 1) Pelo caminho do jogador (RightClickBlock)
				ItemStack pedra = new ItemStack(Items.STONE, 8);
				p.setItemInHand(InteractionHand.MAIN_HAND, pedra);
				p.gameMode.useItemOn(p, level, pedra, InteractionHand.MAIN_HAND, hit);
				helper.assertTrue(level.getBlockState(alvo.above()).isAir(), "colocou bloco pelo clique");
				// 2) Direto pelo item (EntityPlaceEvent)
				pedra.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, hit));
				helper.assertTrue(level.getBlockState(alvo.above()).isAir(), "colocou bloco pelo item");
				// 3) Substituir grama baixa
				ar.set(new BlockPos(4, 1, 4), Blocks.SHORT_GRASS);
				BlockPos grama = ar.abs(new BlockPos(4, 1, 4));
				pedra.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(grama), Direction.UP, grama, false)));
				helper.assertTrue(level.getBlockState(grama).is(Blocks.SHORT_GRASS), "substituiu a grama");
				// 4) Balde de água (mira para baixo)
				ItemStack balde = new ItemStack(Items.WATER_BUCKET);
				p.setItemInHand(InteractionHand.MAIN_HAND, balde);
				BlockPos sobre = ar.abs(new BlockPos(3, 2, 3));
				p.snapTo(sobre.getX() + 0.5, sobre.getY(), sobre.getZ() + 0.5, 0F, 90F);
				p.gameMode.useItem(p, level, balde, InteractionHand.MAIN_HAND);
				p.gameMode.useItemOn(p, level, balde, InteractionHand.MAIN_HAND, hit);
				// 5) Farinha de osso e enxada no gramado
				ItemStack osso = new ItemStack(Items.BONE_MEAL, 4);
				p.setItemInHand(InteractionHand.MAIN_HAND, osso);
				p.gameMode.useItemOn(p, level, osso, InteractionHand.MAIN_HAND, hit);
				ItemStack enxada = new ItemStack(Items.IRON_HOE);
				p.setItemInHand(InteractionHand.MAIN_HAND, enxada);
				p.gameMode.useItemOn(p, level, enxada, InteractionHand.MAIN_HAND, hit);
				helper.assertTrue(level.getBlockState(alvo).is(Blocks.GRASS_BLOCK), "a grama foi arada: " + level.getBlockState(alvo));
			} finally {
				helper.getLevel().getServer().getPlayerList().remove(p);
			}
			fim(ar, 10, () -> {
				for (int x = 0; x <= 6; x++)
					for (int y = 1; y <= 4; y++)
						for (int zz = 0; zz <= 6; zz++)
							helper.assertTrue(ar.st(new BlockPos(x, y, zz)).getFluidState().isEmpty(), "água despejada em " + x + "," + y + "," + zz);
			});
		});
	}

	private static void protecaoExplosao(GameTestHelper helper) {
		Area ar = new Area(helper, 2);
		comZona(ar, z -> {
			chao(ar);
			for (int x = 2; x <= 4; x++)
				for (int y = 1; y <= 3; y++)
					for (int zz = 2; zz <= 4; zz++)
						if (!(x == 3 && y == 2 && zz == 3))
							ar.set(new BlockPos(x, y, zz), Blocks.OAK_PLANKS);
			ar.set(new BlockPos(1, 1, 1), Blocks.POPPY);
			BlockPos c = ar.abs(new BlockPos(3, 2, 3));
			helper.getLevel().explode(null, c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5, 2.5F, Level.ExplosionInteraction.TNT);
			fim(ar, 5, () -> {
				for (int x = 2; x <= 4; x++)
					for (int y = 1; y <= 3; y++)
						for (int zz = 2; zz <= 4; zz++)
							if (!(x == 3 && y == 2 && zz == 3))
								helper.assertTrue(ar.st(new BlockPos(x, y, zz)).is(Blocks.OAK_PLANKS), "explosão destruiu bloco");
				helper.assertTrue(ar.st(new BlockPos(1, 1, 1)).is(Blocks.POPPY), "explosão destruiu a flor");
				helper.assertValueEqual(itensNaArea(helper.getLevel(), c, 5), 0, "itens soltos");
			});
		});
	}

	private static void protecaoFogoFluidoPistao(GameTestHelper helper) {
		Area ar = new Area(helper, 3);
		comZona(ar, z -> {
			chao(ar);
			ServerLevel level = helper.getLevel();
			// Fogo ao lado de madeira: some no fim do tick, antes de queimar
			ar.set(new BlockPos(1, 1, 1), Blocks.OAK_PLANKS);
			level.setBlock(ar.abs(new BlockPos(1, 2, 1)), Blocks.FIRE.defaultBlockState(), 3);
			// Lava + água não viram pedra; a lava é removida
			level.setBlock(ar.abs(new BlockPos(5, 1, 5)), Blocks.LAVA.defaultBlockState(), 3);
			// Pistão energizado não empurra
			BlockPos pistao = new BlockPos(2, 1, 4), pedra = new BlockPos(3, 1, 4);
			ar.set(pistao, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
			ar.set(pedra, Blocks.STONE);
			level.setBlock(ar.abs(new BlockPos(1, 1, 4)), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
			fim(ar, 20, () -> {
				helper.assertTrue(ar.st(new BlockPos(1, 2, 1)).isAir(), "o fogo deveria ter sido apagado");
				helper.assertTrue(ar.st(new BlockPos(1, 1, 1)).is(Blocks.OAK_PLANKS), "a madeira queimou");
				helper.assertTrue(ar.st(new BlockPos(5, 1, 5)).isAir(), "a lava deveria ter sido removida");
				helper.assertTrue(ar.st(pedra).is(Blocks.STONE), "o pistão empurrou a pedra");
				helper.assertFalse(ar.st(pistao).getValue(PistonBaseBlock.EXTENDED), "o pistão estendeu");
			});
		});
	}

	private static void protecaoMobsPolitica(GameTestHelper helper) {
		Area ar = new Area(helper, 4);
		comZona(ar, z -> {
			chao(ar);
			ServerLevel level = helper.getLevel();
			BlockPos dentro = ar.abs(new BlockPos(3, 1, 3));
			for (EntityType<?> t : new EntityType<?>[]{EntityType.ENDERMAN, EntityType.SHEEP, EntityType.VILLAGER, EntityType.RABBIT}) {
				Entity e = t.create(level, EntitySpawnReason.TRIGGERED);
				helper.assertTrue(e != null, "não criou " + t);
				e.snapTo(dentro.getX() + 0.5, dentro.getY(), dentro.getZ() + 0.5, 0F, 0F);
				helper.assertFalse(EventHooks.canEntityGrief(level, e), t + " pode mexer em blocos na área protegida");
				e.snapTo(dentro.getX() + 50.5, dentro.getY(), dentro.getZ() + 0.5, 0F, 0F);
				helper.assertValueEqual(EventHooks.canEntityGrief(level, e), level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING),
						"fora da área a regra normal vale");
			}
			// Política pura
			helper.assertTrue(PoliticaProtecao.isento(true, true), "op criativo é isento");
			helper.assertFalse(PoliticaProtecao.isento(true, false), "op em sobrevivência não é isento");
			helper.assertFalse(PoliticaProtecao.isento(false, true), "criativo sem op não é isento");
			helper.assertTrue(PoliticaProtecao.usoPermitido(Blocks.BIRCH_DOOR.defaultBlockState(), false), "porta pode abrir");
			helper.assertTrue(PoliticaProtecao.usoPermitido(Blocks.LECTERN.defaultBlockState(), true), "atril de mão vazia");
			helper.assertFalse(PoliticaProtecao.usoPermitido(Blocks.LECTERN.defaultBlockState(), false), "atril com item na mão");
			helper.assertFalse(PoliticaProtecao.usoPermitido(Blocks.POTTED_POPPY.defaultBlockState(), true), "vaso não");
			helper.assertFalse(PoliticaProtecao.usoPermitido(Blocks.NOTE_BLOCK.defaultBlockState(), true), "bloco musical não muda de nota");
			helper.assertTrue(ColoniaApi.protegido(level, dentro), "zona registrada protegida");
			helper.assertFalse(ColoniaApi.protegido(level, dentro.offset(50, 0, 0)), "fora da zona não");
			// Mensagens: variam e não fazem spam
			helper.assertTrue(MensagensProtecao.variacoes(MensagensProtecao.Tipo.EDIFICIO) >= 3, "mensagens variadas");
			helper.assertFalse(MensagensProtecao.texto(MensagensProtecao.Tipo.FLOR, 0).equals(MensagensProtecao.texto(MensagensProtecao.Tipo.FLOR, 1)), "mensagens repetidas");
			ServerPlayer p = helper.makeMockServerPlayerInLevel();
			try {
				helper.assertTrue(MensagensProtecao.avisar(p, MensagensProtecao.Tipo.FLOR), "primeiro aviso");
				helper.assertFalse(MensagensProtecao.avisar(p, MensagensProtecao.Tipo.FLOR), "segundo aviso imediato deveria ser suprimido");
			} finally {
				level.getServer().getPlayerList().remove(p);
			}
			fim(ar, 1, () -> {
			});
		});
	}

	/** (as outras classes de teste não veem os métodos internos do pacote da colônia) */
	static void anotar(net.mcreator.modespiritismominecraft.espiritismo.colonia.Obra obra, net.minecraft.world.level.chunk.LevelChunk c) {
		obra.anotar(c);
	}
}
