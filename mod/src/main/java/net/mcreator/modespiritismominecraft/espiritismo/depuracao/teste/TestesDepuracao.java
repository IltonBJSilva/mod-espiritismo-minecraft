package net.mcreator.modespiritismominecraft.espiritismo.depuracao.teste;

import io.netty.buffer.Unpooled;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Diagnostico;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.PacotesDev;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests da Ferramenta do Desenvolvedor. */
@EventBusSubscriber
public final class TestesDepuracao {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("dev_catalogo_e_comandos", TestesDepuracao::catalogo);
		TESTES.put("dev_so_operador", TestesDepuracao::permissao);
		TESTES.put("dev_conferencia_sem_problemas", TestesDepuracao::conferencia);
		TESTES.put("dev_cria_todas_as_entidades", TestesDepuracao::entidades);
		TESTES.put("dev_executa_as_abas", TestesDepuracao::executar);
		TESTES.put("dev_construir_e_desfazer", TestesDepuracao::construir);
	}

	private TestesDepuracao() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, s);
	}

	@SubscribeEvent
	public static void funcoes(RegisterEvent e) {
		if (GameTestHooks.isGametestEnabled())
			e.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((n, t) -> h.register(id(n), t)));
	}

	@SubscribeEvent
	public static void testes(RegisterGameTestsEvent e) {
		Holder<TestEnvironmentDefinition<?>> amb = e.registerEnvironment(id("dev_padrao"));
		TESTES.forEach((n, t) -> AreaTeste.registrar(e, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 100, 0, true))));
	}

	/** Todo comando do catálogo existe e está completo; o pacote do menu vai e volta igual. */
	private static void catalogo(GameTestHelper h) {
		var server = h.getLevel().getServer();
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		try {
			CommandSourceStack op = server.createCommandSourceStack().withEntity(p);
			List<PacotesDev.Linha> linhas = new ArrayList<>();
			for (Acoes.Acao a : Acoes.todas().values()) {
				linhas.add(new PacotesDev.Linha(a.id(), a.aba(), a.nome(), a.dica()));
				if (a.comando() == null)
					continue;
				var r = server.getCommands().getDispatcher().parse(a.comando(), op);
				var falha = Commands.getParseException(r);
				h.assertTrue(falha == null && r.getContext().build(a.comando()).getCommand() != null, "comando inválido: /" + a.comando() + (falha == null ? "" : " (" + falha.getMessage() + ")"));
			}
			Acoes.PASSOS.forEach((id, passos) -> passos.forEach(x -> h.assertTrue(Acoes.todas().containsKey(x), id + " chama uma ação que não existe: " + x)));
			h.assertTrue(Acoes.PASSOS.size() > 25, "faltam novidades: " + Acoes.PASSOS.size());
			h.assertTrue(linhas.size() > 400, "catálogo pequeno: " + linhas.size());
			var b = new RegistryFriendlyByteBuf(Unpooled.buffer(), h.getLevel().registryAccess(), ConnectionType.NEOFORGE);
			PacotesDev.Abrir m = new PacotesDev.Abrir("estado", linhas);
			PacotesDev.Abrir.CODEC.encode(b, m);
			h.assertTrue(b.readableBytes() < 1 << 20, "pacote grande demais: " + b.readableBytes());
			h.assertTrue(PacotesDev.Abrir.CODEC.decode(b).equals(m), "pacote do menu mudou no caminho");
		} finally {
			server.getPlayerList().remove(p);
		}
		h.succeed();
	}

	/** Jogador comum não executa nada, nem mandando o pacote direto. */
	private static void permissao(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var no = server.getCommands().getDispatcher().getRoot().getChild("espiritismo_dev");
		h.assertFalse(no.getRequirement().test(server.createCommandSourceStack().withPermission(PermissionSet.NO_PERMISSIONS)), "/espiritismo_dev aberto a todos");
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		try {
			server.getPlayerList().deop(p.nameAndId());
			int antes = Moralidade.get(p);
			h.assertFalse(Acoes.executar(p, "moral:0"), "executou sem permissão");
			h.assertTrue(Moralidade.get(p) == antes, "a moral mudou sem permissão");
			promover(p);
			h.assertTrue(Acoes.executar(p, "moral:80") && Moralidade.get(p) == 80, "operador não conseguiu usar");
			h.assertFalse(Acoes.executar(p, "nao_existe"), "aceitou ação inexistente");
			Acoes.executar(p, "zerar");
			h.assertTrue(Moralidade.get(p) == 80, "zerou sem confirmação");
			Acoes.executar(p, "zerar");
			h.assertTrue(Moralidade.get(p) == Moralidade.INICIAL, "não zerou depois de confirmar");
		} finally {
			server.getPlayerList().deop(p.nameAndId());
			server.getPlayerList().remove(p);
		}
		h.succeed();
	}

	/** O padrão do servidor de testes é "operador sem poderes"; aqui é operador de verdade. */
	private static void promover(ServerPlayer p) {
		p.level().getServer().getPlayerList().op(p.nameAndId(), java.util.Optional.of(net.minecraft.server.permissions.LevelBasedPermissionSet.OWNER), java.util.Optional.empty());
	}

	/** Mandam pacote de tela direto: o jogador de mentira não tem cliente do outro lado. */
	private static final List<String> SO_COM_CLIENTE = List.of("tela:caminho", "conferir:tudo", "perc:tela");

	/** Todas as ações destas abas rodam sem erro. */
	private static void executar(GameTestHelper h) {
		var server = h.getLevel().getServer();
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		int n = 0;
		try {
			promover(p);
			for (Acoes.Acao a : Acoes.todas().values())
				if (List.of(Acoes.JOGADOR, Acoes.ITENS, Acoes.TELAS, Acoes.SONS, Acoes.CONFERIR).contains(a.aba()) && !SO_COM_CLIENTE.contains(a.id())) {
					h.assertTrue(Acoes.executar(p, a.id()), "ação com erro: " + a.id());
					n++;
				}
		} finally {
			server.getPlayerList().deop(p.nameAndId());
			server.getPlayerList().remove(p);
		}
		h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(24)).forEach(net.minecraft.world.entity.Entity::discard);
		h.assertTrue(n > 150, "poucas ações: " + n);
		h.succeed();
	}

	private static void conferencia(GameTestHelper h) {
		List<String> problemas = new ArrayList<>();
		int n = Diagnostico.conferir(h.getLevel().getServer(), problemas);
		h.assertTrue(n > 200, "conferiu pouco: " + n);
		h.assertTrue(problemas.isEmpty(), String.join("; ", problemas));
		h.succeed();
	}

	private static void entidades(GameTestHelper h) {
		var server = h.getLevel().getServer();
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		List<Integer> criadas = new ArrayList<>();
		try {
			promover(p);
			BlockPos o = h.absolutePos(BlockPos.ZERO).above(100);
			p.snapTo(o.getX(), o.getY(), o.getZ(), 0F, 0F);
			var caixa = p.getBoundingBox().inflate(16);
			for (Acoes.Acao a : Acoes.todas().values())
				if (a.id().startsWith("npc:mod_") || a.id().startsWith("npc:espiritismo_")) {
					int antes = h.getLevel().getEntities(p, caixa, e -> e.entityTags().contains(Acoes.ETIQUETA)).size();
					Acoes.executar(p, a.id());
					int depois = h.getLevel().getEntities(p, caixa, e -> e.entityTags().contains(Acoes.ETIQUETA)).size();
					h.assertTrue(depois == antes + 1, a.id() + " não criou nada");
					criadas.add(depois);
				}
			h.assertTrue(criadas.size() > 10, "poucas entidades: " + criadas.size());
			Acoes.executar(p, "npc:limpar");
			h.assertTrue(h.getLevel().getEntities(p, caixa, e -> e.entityTags().contains(Acoes.ETIQUETA)).isEmpty(), "sobraram entidades");
		} finally {
			server.getPlayerList().deop(p.nameAndId());
			server.getPlayerList().remove(p);
		}
		h.succeed();
	}

	/** O terreno volta exatamente ao que era, com um baú cheio no caminho. */
	private static void construir(GameTestHelper h) {
		var server = h.getLevel().getServer();
		var l = h.getLevel();
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		BlockPos o = h.absolutePos(BlockPos.ZERO).above(150);
		try {
			promover(p);
			p.snapTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0F, 0F);
			BlockPos bau = o.offset(0, 0, -10);
			l.setBlock(bau, Blocks.CHEST.defaultBlockState(), 3);
			((net.minecraft.world.Container) l.getBlockEntity(bau)).setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 5));
			Map<BlockPos, BlockState> antes = new HashMap<>();
			for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -20, -40), o.offset(20, 40, 0)))
				antes.put(q.immutable(), l.getBlockState(q));
			Acoes.executar(p, "construir:centro_pequeno");
			long mudou = antes.entrySet().stream().filter(e -> l.getBlockState(e.getKey()) != e.getValue()).count();
			h.assertTrue(mudou > 200, "não construiu: " + mudou);
			Acoes.executar(p, "conferir:desfazer");
			long restou = antes.entrySet().stream().filter(e -> l.getBlockState(e.getKey()) != e.getValue()).count();
			h.assertTrue(restou == 0, restou + " blocos diferentes depois de desfazer");
			h.assertTrue(((net.minecraft.world.Container) l.getBlockEntity(bau)).getItem(0).getCount() == 5, "o baú perdeu o conteúdo");
			l.setBlock(bau, Blocks.AIR.defaultBlockState(), 2 | 816);
		} finally {
			server.getPlayerList().deop(p.nameAndId());
			server.getPlayerList().remove(p);
		}
		h.succeed();
	}
}
