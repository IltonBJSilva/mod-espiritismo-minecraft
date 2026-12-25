package net.mcreator.modespiritismominecraft.espiritismo.seguranca.teste;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.permissions.PermissionSet;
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
import net.minecraft.core.BlockPos;
import net.minecraft.commands.CommandSourceStack;

import net.mcreator.modespiritismominecraft.espiritismo.seguranca.TeleporteSeguro;
import net.mcreator.modespiritismominecraft.espiritismo.seguranca.ConfigEspiritismo;
import net.mcreator.modespiritismominecraft.espiritismo.seguranca.EventosSeguranca;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.EventosColonia;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.function.Consumer;

/**
 * GameTests da área "estabilidade" (Fase 1 do V3): teleporte seguro (chunk descarregado, void, jogador no ar, ponto
 * inválido, fallbacks, resgate do void), comandos (permissões) e configuração/limpeza de entidades.
 * Construções ficam no chunk do próprio teste, 150 blocos acima da área.
 */
@EventBusSubscriber
public final class TestesSeguranca {
	private static final Identifier ESTRUTURA_VAZIA = Identifier.withDefaultNamespace("empty");

	private record Teste(int maxTicks, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("seg_bug_void_chunk_descarregado", new Teste(100, TestesSeguranca::chunkDescarregado));
		TESTES.put("seg_jogador_no_ar", new Teste(40, TestesSeguranca::jogadorNoAr));
		TESTES.put("seg_ponto_invalido", new Teste(40, TestesSeguranca::pontoInvalido));
		TESTES.put("seg_coluna_vazia_fallback", new Teste(60, TestesSeguranca::colunaVazia));
		TESTES.put("seg_resgate_do_void", new Teste(40, TestesSeguranca::resgateDoVoid));
		TESTES.put("seg_planos_ir_terra_e_sonho", new Teste(100, TestesSeguranca::irTerraESonho));
		TESTES.put("seg_comandos_permissao", new Teste(20, TestesSeguranca::comandos));
		TESTES.put("seg_config_e_orfas", new Teste(40, TestesSeguranca::configEOrfas));
		TESTES.put("seg_livros_decorativos", new Teste(20, TestesSeguranca::livros));
	}

	private TestesSeguranca() {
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
		Holder<TestEnvironmentDefinition<?>> ambiente = event.registerEnvironment(id("seg_padrao"));
		TESTES.forEach((nome, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(ambiente, ESTRUTURA_VAZIA, t.maxTicks(), 0, true))));
	}

	// ---------------------------------------------------------------- utilidades

	/** Canto do chunk do teste, 150 blocos acima da área. */
	private static BlockPos alto(GameTestHelper helper) {
		BlockPos b = helper.absolutePos(BlockPos.ZERO);
		return new BlockPos(b.getX() & ~15, b.getY() + 150, b.getZ() & ~15);
	}

	private static int areas;

	/**
	 * Canto de um chunk só deste teste, longe dos demais. No chunk do próprio GameTest, outro teste pode pôr blocos na mesma
	 * coluna de céu; o teleporte pousava neles e o teste falhava de vez em quando.
	 */
	private static BlockPos ceuProprio(GameTestHelper helper) {
		BlockPos a = alto(helper).offset(40_000, 0, 64 * areas++);
		helper.getLevel().getChunk(a.getX() >> 4, a.getZ() >> 4);
		return a;
	}

	/** Piso de pedra 7x7 com centro em (c.x+8, c.z+8) na altura c.y; devolve o centro do piso. */
	private static BlockPos piso(ServerLevel level, BlockPos c) {
		BlockPos centro = c.offset(8, 0, 8);
		for (int dx = -3; dx <= 3; dx++)
			for (int dz = -3; dz <= 3; dz++) {
				level.setBlockAndUpdate(centro.offset(dx, 0, dz), Blocks.STONE.defaultBlockState());
				for (int dy = 1; dy <= 3; dy++)
					level.setBlockAndUpdate(centro.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
			}
		return centro;
	}

	private static void limparPiso(ServerLevel level, BlockPos centro) {
		for (int dx = -3; dx <= 3; dx++)
			for (int dz = -3; dz <= 3; dz++)
				for (int dy = 0; dy <= 3; dy++)
					level.setBlockAndUpdate(centro.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
	}

	// ---------------------------------------------------------------- 1. Reprodução da causa do bug + correção

	/**
	 * Causa do bug: {@code Level.getHeight(heightmap, x, z)} num chunk NÃO carregado devolve {@code getMinY()} (fundo
	 * do mundo). O código antigo ({@code Planos.superficie}/{@code pontoNaTerra}) teleportava para essa altura; sem
	 * chunk não há colisão e o jogador caía no void. O TeleporteSeguro carrega o chunk e encontra o chão.
	 */
	private static void chunkDescarregado(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos base = helper.absolutePos(BlockPos.ZERO);
		int x = base.getX() + 9_000 + 8, z = base.getZ() + 9_000 + 8;
		helper.assertTrue(level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null, "o chunk distante já estava carregado; o teste não reproduz a condição");
		int alturaAntiga = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		helper.assertValueEqual(alturaAntiga, level.getMinY(), "reprodução: heightmap de chunk descarregado deveria dar o fundo do mundo (causa do bug)");
		TeleporteSeguro.Plano plano = TeleporteSeguro.planejar(null, level, new BlockPos(x, level.getMinY(), z), 4);
		helper.assertTrue(plano != null, "sem plano para um chunk descarregado: " + TeleporteSeguro.ultimaFalha());
		helper.assertTrue(plano.pos().getY() > level.getMinY() + 1, "destino no fundo do mundo: " + plano.pos());
		helper.assertTrue(TeleporteSeguro.seguro(level, plano.pos()), "destino inseguro: " + plano.pos());
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		try {
			helper.assertTrue(TeleporteSeguro.teleportar(p, level, new BlockPos(x, level.getMinY(), z), "teste chunk descarregado", 4), "teleporte falhou");
			helper.assertTrue(p.getY() > level.getMinY() + 1, "jogador ficou no fundo do mundo: " + p.position());
			helper.assertTrue(level.getBlockState(p.blockPosition().below()).blocksMotion() || !level.getBlockState(p.blockPosition().below()).getCollisionShape(level,
					p.blockPosition().below()).isEmpty(), "jogador sem chão embaixo");
		} finally {
			level.getServer().getPlayerList().remove(p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- 2. Jogador no ar / destino no ar

	private static void jogadorNoAr(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos centro = piso(level, ceuProprio(helper));
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		try {
			// O jogador está no ar (caindo) e o ponto pedido também está 20 blocos acima do piso.
			p.snapTo(centro.getX() + 0.5, centro.getY() + 40, centro.getZ() + 0.5);
			p.setOnGround(false);
			p.fallDistance = 30;
			helper.assertTrue(TeleporteSeguro.teleportar(p, level, centro.above(20), "teste jogador no ar", 4), "teleporte falhou: " + TeleporteSeguro.ultimaFalha());
			helper.assertValueEqual(p.blockPosition(), centro.above(), "deveria pousar sobre o piso, não no ar");
			helper.assertTrue(p.fallDistance == 0, "queda acumulada não foi zerada");
			helper.assertValueEqual(TeleporteSeguro.ultimoSeguro(p, level.dimension()), centro.above(), "último ponto seguro não registrado");
		} finally {
			level.getServer().getPlayerList().remove(p);
			limparPiso(level, centro);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- 3. Ponto de chegada inválido (bloco sólido, lava, cacto)

	private static void pontoInvalido(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos centro = piso(level, ceuProprio(helper));
		try {
			BlockPos pes = centro.above();
			// Dentro de pedra.
			level.setBlockAndUpdate(pes, Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(pes.above(), Blocks.STONE.defaultBlockState());
			helper.assertFalse(TeleporteSeguro.seguro(level, pes), "dentro de pedra não é seguro");
			TeleporteSeguro.Plano pl = TeleporteSeguro.planejar(null, level, pes, 3);
			helper.assertTrue(pl != null && pl.etapa() == TeleporteSeguro.Etapa.SUGESTAO, "deveria achar um lugar livre perto");
			helper.assertTrue(TeleporteSeguro.seguro(level, pl.pos()) && !pl.pos().equals(pes), "lugar escolhido inválido: " + pl.pos());
			// Lava ao lado: nem a coluna encostada serve.
			level.setBlockAndUpdate(pes, Blocks.AIR.defaultBlockState());
			level.setBlockAndUpdate(pes.above(), Blocks.AIR.defaultBlockState());
			level.setBlockAndUpdate(centro.east(), Blocks.LAVA.defaultBlockState());
			helper.assertFalse(TeleporteSeguro.seguro(level, pes), "lava encostada não é segura");
			helper.assertFalse(TeleporteSeguro.seguro(level, centro.east().above()), "sobre lava não é seguro");
			pl = TeleporteSeguro.planejar(null, level, centro.east().above(), 3);
			helper.assertTrue(pl != null, "deveria achar um lugar longe da lava");
			helper.assertTrue(TeleporteSeguro.seguro(level, pl.pos()), "escolheu um lugar inseguro perto da lava: " + pl.pos());
			helper.assertTrue(level.getFluidState(pl.pos().below()).isEmpty() && level.getFluidState(pl.pos()).isEmpty(), "destino com líquido");
			// Cacto e fogo nunca são chão.
			level.setBlockAndUpdate(centro.east(), Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(centro.west(), Blocks.CACTUS.defaultBlockState());
			helper.assertFalse(TeleporteSeguro.seguro(level, centro.west().above()), "sobre cacto não é seguro");
		} finally {
			limparPiso(level, centro);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- 4. Coluna vazia (void) e ordem dos fallbacks

	private static void colunaVazia(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos c = ceuProprio(helper).offset(8, 0, 8);
		// "Void" de verdade: 3x3 colunas sem NENHUM bloco, do fundo do mundo ao topo do terreno.
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++) {
				int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, c.getX() + dx, c.getZ() + dz);
				for (int y = level.getMinY(); y <= topo; y++)
					level.setBlock(new BlockPos(c.getX() + dx, y, c.getZ() + dz), Blocks.AIR.defaultBlockState(), 2);
			}
		BlockPos fundo = new BlockPos(c.getX(), level.getMinY(), c.getZ());
		// Raio 0: o ponto pedido é void → não serve; a ordem leva ao próximo fallback (spawn da dimensão).
		TeleporteSeguro.Plano pl = TeleporteSeguro.planejar(null, level, fundo, 0);
		helper.assertTrue(pl != null, "sem fallback: " + TeleporteSeguro.ultimaFalha());
		helper.assertTrue(pl.etapa() != TeleporteSeguro.Etapa.SUGESTAO, "coluna vazia não pode ser aceita");
		helper.assertTrue(TeleporteSeguro.seguro(pl.level(), pl.pos()), "fallback inseguro: " + pl.pos() + " via " + pl.etapa());
		helper.assertTrue(pl.etapa() == TeleporteSeguro.Etapa.CHEGADA_REGISTRADA || pl.etapa() == TeleporteSeguro.Etapa.SPAWN_DIMENSAO,
				"ordem dos fallbacks: esperado chegada/spawn, veio " + pl.etapa());
		// Raio 3: acha o chão logo ao lado do buraco.
		pl = TeleporteSeguro.planejar(null, level, fundo, 3);
		helper.assertTrue(pl != null && pl.etapa() == TeleporteSeguro.Etapa.SUGESTAO, "deveria achar chão ao lado do void");
		helper.assertTrue(Math.abs(pl.pos().getX() - c.getX()) > 1 || Math.abs(pl.pos().getZ() - c.getZ()) > 1, "escolheu a coluna vazia: " + pl.pos());
		helper.assertTrue(TeleporteSeguro.seguro(level, pl.pos()), "destino inseguro ao lado do void");
		// Dimensão inexistente: não teleporta e explica.
		helper.assertTrue(TeleporteSeguro.planejar(null, null, fundo, 3) == null, "destino nulo deveria falhar");
		helper.assertFalse(TeleporteSeguro.ultimaFalha().isEmpty(), "falha sem motivo");
		// Repõe o chão (flat do GameTest) para não deixar buraco.
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos q = new BlockPos(c.getX() + dx, level.getMinY(), c.getZ() + dz);
				level.setBlock(q, Blocks.BEDROCK.defaultBlockState(), 2);
			}
		helper.succeed();
	}

	// ---------------------------------------------------------------- 5. Resgate do void (vigilância pós-teleporte)

	private static void resgateDoVoid(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos centro = piso(level, ceuProprio(helper));
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		try {
			helper.assertTrue(TeleporteSeguro.teleportar(p, level, centro.above(), "teste guarda", 2), "teleporte inicial falhou");
			// Simula a queda abaixo do mundo logo depois da chegada.
			p.snapTo(centro.getX() + 0.5, level.getMinY() - 10, centro.getZ() + 0.5);
			helper.assertTrue(TesteAcesso.resgatar(p, level), "resgate do void não aconteceu");
			helper.assertTrue(p.getY() > level.getMinY(), "jogador continuou no void: " + p.position());
			helper.assertValueEqual(p.blockPosition(), centro.above(), "deveria voltar ao ponto da chegada");
		} finally {
			level.getServer().getPlayerList().remove(p);
			limparPiso(level, centro);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- 6. /espiritismo_plano ir terra e retorno do sonho

	private static void irTerraESonho(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		try {
			helper.assertTrue(Planos.ir(p, Level.OVERWORLD), "ir terra falhou: " + TeleporteSeguro.ultimaFalha());
			helper.assertTrue(p.getY() > level.getMinY() + 1, "ir terra no fundo do mundo: " + p.position());
			helper.assertTrue(TeleporteSeguro.seguro(level, p.blockPosition()), "ir terra em local inseguro: " + p.blockPosition());
			// Retorno do sonho com ponto de retorno inválido (no ar, longe): volta a chão firme.
			BlockPos noAr = ceuProprio(helper).offset(8, 60, 8);
			p.setData(RegistroDimensao.SONHO_FIM, level.getGameTime() + 100);
			p.setData(RegistroDimensao.SONHO_RETORNO, noAr.asLong());
			p.setData(RegistroDimensao.SONHO_DIM, level.dimension().identifier().toString());
			Planos.terminarSonho(p);
			helper.assertValueEqual(p.getData(RegistroDimensao.SONHO_FIM), 0L, "sonho não terminou");
			helper.assertTrue(TeleporteSeguro.seguro(level, p.blockPosition()), "despertar em local inseguro: " + p.blockPosition());
			helper.assertTrue(p.getY() < noAr.getY() - 2, "ficou no ar ao despertar: " + p.position());
			// pontoNaTerra nunca devolve o fundo do mundo.
			helper.assertTrue(Planos.pontoNaTerra(p).getY() > level.getMinY() + 1, "pontoNaTerra no fundo do mundo");
		} finally {
			level.getServer().getPlayerList().remove(p);
		}
		helper.runAfterDelay(20, helper::succeed);
	}

	// ---------------------------------------------------------------- 7. Comandos: teste só para operador

	private static void comandos(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		var raiz = server.getCommands().getDispatcher().getRoot();
		CommandSourceStack semPermissao = server.createCommandSourceStack().withPermission(PermissionSet.NO_PERMISSIONS);
		CommandSourceStack operador = server.createCommandSourceStack();
		for (String cmd : new String[]{"espiritismo_plano", "espiritismo_admin"}) {
			var no = raiz.getChild(cmd);
			helper.assertTrue(no != null, "comando /" + cmd + " ausente");
			helper.assertFalse(no.getRequirement().test(semPermissao), "/" + cmd + " acessível sem permissão de operador");
			helper.assertTrue(no.getRequirement().test(operador), "/" + cmd + " deveria funcionar para o servidor/operador");
		}
		// Comandos de jogador (prece, socorro) continuam abertos.
		for (String cmd : new String[]{"espiritismo_prece", "espiritismo_socorro"}) {
			var no = raiz.getChild(cmd);
			if (no != null)
				helper.assertTrue(no.getRequirement().test(semPermissao), "/" + cmd + " deveria ser aberto a todos");
		}
		helper.assertTrue(NeoForgeRegistries.ATTACHMENT_TYPES.containsKey(id("ultimo_ponto_seguro")), "attachment ultimo_ponto_seguro não registrado");
		helper.succeed();
	}

	// ---------------------------------------------------------------- 8. Configuração e entidades órfãs

	private static void configEOrfas(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		helper.assertTrue(ConfigEspiritismo.raioBuscaTeleporte() >= 0, "raio de busca");
		helper.assertValueEqual(ConfigEspiritismo.limiteTipo("socorrista"), 16, "limite padrão de socorristas");
		helper.assertValueEqual(ConfigEspiritismo.limiteTipo("mod_espiritismo_minecraft:socorrista"), 16, "limite por id completo");
		helper.assertValueEqual(ConfigEspiritismo.limiteTipo("tipo_inexistente"), Integer.MAX_VALUE, "tipo sem limite");
		helper.assertFalse(ConfigEspiritismo.permitidoNaDimensao("morador_nosso_lar", Level.OVERWORLD), "morador de Nosso Lar não pode surgir na Terra");
		helper.assertTrue(ConfigEspiritismo.permitidoNaDimensao("morador_nosso_lar", Planos.NOSSO_LAR), "morador de Nosso Lar em Nosso Lar");
		helper.assertTrue(ConfigEspiritismo.permitidoNaDimensao("dirigente", Level.OVERWORLD), "tipo sem regra pode surgir");
		helper.assertTrue(ConfigEspiritismo.limiteDimensao(Planos.NOSSO_LAR) > ConfigEspiritismo.limiteDimensao(Planos.UMBRAL), "Nosso Lar mais povoado que o Umbral");
		helper.assertValueEqual(ConfigEspiritismo.densidade(Level.OVERWORLD), 1.0, "densidade padrão");
		var tipoMorador = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(id("morador_nosso_lar"));
		if (tipoMorador.isPresent())
			helper.assertFalse(ConfigEspiritismo.podeSurgirAgora(level, tipoMorador.get(), helper.absolutePos(BlockPos.ZERO)), "gancho de spawn deveria recusar morador na Terra");
		// Assento órfão (sem ninguém sentado) é contado e limpo; um bloco qualquer não.
		BlockPos pos = alto(helper).offset(4, 2, 4); // no chunk do teste: precisa de entidades ativas
		Entity assento = EntityType.BLOCK_DISPLAY.create(level, EntitySpawnReason.TRIGGERED);
		helper.assertTrue(assento != null, "não criou o block_display");
		assento.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
		assento.addTag(EventosColonia.TAG_ASSENTO);
		assento.setNoGravity(true);
		level.addFreshEntity(assento);
		Entity comum = EntityType.BLOCK_DISPLAY.create(level, EntitySpawnReason.TRIGGERED);
		comum.snapTo(pos.getX() + 2.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
		comum.setNoGravity(true);
		level.addFreshEntity(comum);
		int orfas = EventosSeguranca.contar(level.getServer()).stream().mapToInt(EventosSeguranca.Contagem::orfas).sum();
		helper.assertTrue(orfas >= 1, "assento órfão não contado");
		int removidas = EventosSeguranca.limparOrfas(level.getServer());
		helper.assertTrue(removidas >= 1 && assento.isRemoved(), "assento órfão não removido");
		helper.assertFalse(comum.isRemoved(), "entidade comum (sem marca do mod) foi removida");
		comum.discard();
		helper.succeed();
	}

	// ---------------------------------------------------------------- 9. Livros decorativos (§12)

	private static void livros(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos c = ceuProprio(helper).offset(8, 5, 8);
		try {
			// Bloco MCreator "livro": pequeno, deitado, gira com FACING (antes: OBJ de quase 2 blocos, sem rotação).
			var livro = net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModBlocks.LIVRO.get();
			for (var f : new net.minecraft.core.Direction[]{net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.SOUTH,
					net.minecraft.core.Direction.WEST}) {
				level.setBlockAndUpdate(c, livro.defaultBlockState().setValue(net.mcreator.modespiritismominecraft.block.LivroBlock.FACING, f));
				var forma = level.getBlockState(c).getShape(level, c);
				helper.assertTrue(forma.max(net.minecraft.core.Direction.Axis.Y) <= 2.0 / 16 + 1e-6, "livro decorativo deveria ter 2 px de altura (" + f + ")");
				helper.assertTrue(forma.max(net.minecraft.core.Direction.Axis.X) - forma.min(net.minecraft.core.Direction.Axis.X) < 0.9, "livro largo demais (" + f + ")");
				helper.assertFalse(level.getBlockState(c).isCollisionShapeFullBlock(level, c), "livro não pode ser bloco cheio");
			}
			// livro_1857 sobre a mesa mediúnica: desce 2 px (encosta no tampo); no chão, fica em y=0.
			var l1857 = net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens.LIVRO_1857.get();
			var mesa = net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens.MESA_MEDIUNICA.get();
			var SOBRE = net.mcreator.modespiritismominecraft.espiritismo.itens.LivroDecorativoBlock.SOBRE_MESA;
			level.setBlockAndUpdate(c.below(), Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(c, l1857.defaultBlockState());
			helper.assertFalse(level.getBlockState(c).getValue(SOBRE), "no chão não está sobre mesa");
			level.setBlockAndUpdate(c.below(), mesa.defaultBlockState());
			helper.assertTrue(level.getBlockState(c).getValue(SOBRE), "sobre a mesa mediúnica deveria rebaixar");
			helper.assertTrue(level.getBlockState(c).getShape(level, c).min(net.minecraft.core.Direction.Axis.Y) < 0, "forma rebaixada sobre a mesa");
			helper.assertTrue(net.mcreator.modespiritismominecraft.espiritismo.itens.LivroDecorativoBlock.tampoRebaixado(14.0 / 16), "tampo de 14 px");
			helper.assertFalse(net.mcreator.modespiritismominecraft.espiritismo.itens.LivroDecorativoBlock.tampoRebaixado(1.0), "bloco cheio não rebaixa");
			helper.assertFalse(net.mcreator.modespiritismominecraft.espiritismo.itens.LivroDecorativoBlock.tampoRebaixado(0.5), "laje não rebaixa");
			// Versão em atril, com item próprio.
			helper.assertTrue(net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(id("livro_1857_atril")), "bloco livro_1857_atril");
			helper.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id("livro_1857_atril")), "item livro_1857_atril");
		} finally {
			level.setBlockAndUpdate(c, Blocks.AIR.defaultBlockState());
			level.setBlockAndUpdate(c.below(), Blocks.AIR.defaultBlockState());
		}
		helper.succeed();
	}

	/** Acesso aos métodos de pacote do EventosSeguranca (resgate do void). */
	private static final class TesteAcesso {
		static boolean resgatar(ServerPlayer p, ServerLevel level) {
			return EventosSeguranca.resgatarDoVoidPublico(p, level);
		}
	}
}
