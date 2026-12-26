package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.CidadaoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.RegistroPessoas;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests de dinheiro, lojas, entregas, conserto e chamas. */
@EventBusSubscriber
public final class TestesComercio {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("com_catalogo", TestesComercio::catalogo);
		TESTES.put("com_carteira", TestesComercio::carteira);
		TESTES.put("com_loja_compra_e_vende", TestesComercio::loja);
		TESTES.put("com_vendedor_atende", TestesComercio::vendedor);
		TESTES.put("com_entrega", TestesComercio::entrega);
		TESTES.put("com_conserto_devolve_tudo", TestesComercio::conserto);
		TESTES.put("com_chama_apaga", TestesComercio::chama);
	}

	private TestesComercio() {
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
		var amb = event.registerEnvironment(id("amb_comercio"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 200, 0, true))));
	}

	private static ServerPlayer jogador(GameTestHelper h, BlockPos onde) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.snapTo(h.absolutePos(onde).getBottomCenter());
		p.getInventory().clearContent();
		return p;
	}

	private static void sair(ServerPlayer p) {
		p.level().getServer().getPlayerList().remove(p);
	}

	/** Tudo existe, e não há como enriquecer comprando numa loja e vendendo na outra, nem no pior dia. */
	private static void catalogo(GameTestHelper h) {
		Map<Item, Double> barato = new HashMap<>();
		for (Loja l : Loja.values()) {
			for (var lista : java.util.List.of(l.vende, l.compra))
				for (var o : lista)
					h.assertTrue(o.tipo() != Items.AIR && o.quantos() > 0 && o.quantos() <= o.tipo().getDefaultMaxStackSize() && o.preco() > 0, l + ": " + o);
			h.assertTrue(l == Loja.BANCO || l.vende.size() >= 6, l + " tem pouca coisa");
			for (int i = 0; i < l.vende.size(); i++)
				for (int dia = 0; dia < 60; dia++)
					barato.merge(l.vende.get(i).tipo(), l.preco(i, l.ordinal() * 77L + dia % 7, dia, 0) / (double) l.vende.get(i).quantos(), Math::min);
		}
		for (Loja l : Loja.values())
			for (int i = 0; i < l.compra.size(); i++) {
				Double b = barato.get(l.compra.get(i).tipo());
				for (int dia = 0; dia < 60 && b != null; dia++)
					h.assertTrue(l.paga(i, l.ordinal() * 77L + dia % 7, dia, 0) / (double) l.compra.get(i).quantos() < b, "lucro sem trabalho com " + l.compra.get(i).item());
			}
		h.assertTrue(Loja.PADARIA.preco(0, 1, 1, 5) >= Loja.PADARIA.preco(0, 1, 1, 0) && Loja.PADARIA.paga(0, 1, 1, 50) >= 1, "preço acompanha a procura");
		h.succeed();
	}

	private static void carteira(GameTestHelper h) {
		ServerPlayer p = jogador(h, new BlockPos(1, 1, 1));
		h.assertTrue(!Carteira.pagar(p, 1) && Carteira.saldo(p) == 0, "começa vazia");
		Carteira.receber(p, 30, "teste");
		h.assertTrue(Carteira.pagar(p, 12) && Carteira.saldo(p) == 18, "paga 12 de 30");
		h.assertValueEqual(Carteira.cobrar(p, 28), 10, "fica devendo");
		h.assertValueEqual(Carteira.receber(p, 8, "teste"), 4, "metade abate a dívida");
		h.assertValueEqual(Carteira.divida(p), 6, "dívida");
		Carteira.receber(p, 100, "teste");
		h.assertTrue(Carteira.divida(p) == 0 && Carteira.saldo(p) == 98, "quitou: " + Carteira.saldo(p));
		h.assertTrue(Carteira.sacar(p, 73) && Carteira.saldo(p) == 25 && !Carteira.sacar(p, 26), "saque");
		h.assertTrue(Comercio.contar(p, RegistroComercio.CEDULA_50.get()) == 1 && Comercio.contar(p, RegistroComercio.CEDULA_10.get()) == 2 && Comercio.contar(p, RegistroComercio.VINTEM.get()) == 3, "troco certo");
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RegistroComercio.CEDULA_10.get(), 4));
		p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
		h.assertTrue(Carteira.saldo(p) == 65 && p.getMainHandItem().isEmpty(), "guardou as quatro cédulas");
		sair(p);
		h.succeed();
	}

	private static BlockPos placa(GameTestHelper h, BlockPos onde, Loja l) {
		h.setBlock(onde, Blocks.OAK_SIGN);
		SignBlockEntity s = h.getBlockEntity(onde, SignBlockEntity.class);
		s.setText(s.getFrontText().setMessage(1, Component.literal(l.linha1)).setMessage(2, Component.literal(l.linha2)), true);
		return h.absolutePos(onde);
	}

	private static void loja(GameTestHelper h) {
		BlockPos pos = placa(h, new BlockPos(1, 1, 1), Loja.PADARIA);
		h.assertTrue(Comercio.daPlaca(h.getLevel(), pos) == Loja.PADARIA, "lê a placa");
		h.assertTrue(Comercio.lojaPerto(h.getLevel(), pos.offset(2, 0, 2), 6) == Loja.PADARIA, "acha a placa por perto");
		ServerPlayer p = jogador(h, new BlockPos(2, 1, 1));
		Comercio.abrir(p, Loja.PADARIA, pos);
		Comercio.tratar(p, new Comercio.Pedido(Comercio.COMPRAR, 0, 1));
		h.assertTrue(Comercio.contar(p, Items.BREAD) == 0, "sem dinheiro não leva");
		Carteira.guardar(p, 1000);
		int preco = Comercio.vitrine(p).vende().getFirst().preco(), resta = Comercio.vitrine(p).vende().getFirst().resta();
		Comercio.tratar(p, new Comercio.Pedido(Comercio.COMPRAR, 0, 1));
		h.assertTrue(Comercio.contar(p, Items.BREAD) == 3 && Carteira.saldo(p) == 1000 - preco, "comprou três pães");
		Comercio.tratar(p, new Comercio.Pedido(Comercio.COMPRAR, 0, 64));
		h.assertTrue(Comercio.contar(p, Items.BREAD) == 3 * resta && Comercio.vitrine(p).vende().getFirst().resta() == 0, "o estoque acaba");
		int antes = Carteira.saldo(p);
		p.getInventory().add(new ItemStack(Items.WHEAT, 13));
		int paga = Comercio.vitrine(p).compra().getFirst().preco();
		Comercio.tratar(p, new Comercio.Pedido(Comercio.VENDER, 0, 64));
		h.assertTrue(Comercio.contar(p, Items.WHEAT) == 1 && Carteira.saldo(p) > antes + paga && Carteira.saldo(p) <= antes + 2 * paga, "vendeu dois lotes de seis");
		p.getInventory().add(new ItemStack(Items.EMERALD, 2));
		antes = Carteira.saldo(p);
		Comercio.tratar(p, new Comercio.Pedido(Comercio.TROCAR_ESMERALDA, 0, 64));
		h.assertTrue(Carteira.saldo(p) == antes + 20 && Comercio.contar(p, Items.EMERALD) == 0, "câmbio");
		for (int ruim : new int[]{-1, 99})
			Comercio.tratar(p, new Comercio.Pedido(Comercio.COMPRAR, ruim, 1));
		p.snapTo(p.position().add(40, 0, 0));
		antes = Carteira.saldo(p);
		Comercio.tratar(p, new Comercio.Pedido(Comercio.PEDIR_ESMERALDA, 0, 1));
		h.assertValueEqual(Carteira.saldo(p), antes, "de longe não compra");
		sair(p);
		h.succeed();
	}

	private static void vendedor(GameTestHelper h) {
		CidadaoEntity c = h.spawn(RegistroPessoas.CIDADAO.get(), new BlockPos(1, 1, 1));
		ServerPlayer p = jogador(h, new BlockPos(2, 1, 1));
		try {
			c.setData(RegistroMundo.PAPEL, "cidade:comerciante");
			c.vestir();
			c.mobInteract(p, InteractionHand.MAIN_HAND);
			h.assertTrue(Comercio.vitrine(p) != null && Comercio.vitrine(p).loja() == Loja.FEIRA.ordinal(), "sem placa, é a banca da feira");
			h.assertTrue(!c.isTrading(), "não abre a troca do aldeão");
			c.setData(RegistroMundo.PAPEL, "cidade:artesao");
			c.vestir();
			c.mobInteract(p, InteractionHand.MAIN_HAND);
			h.assertTrue(Comercio.vitrine(p).loja() == Loja.AUTOMOVEIS.ordinal(), "na oficina se vendem veículos");
		} finally { // outro teste por perto escolheria este morador
			c.discard();
			sair(p);
		}
		h.succeed();
	}

	private static void entrega(GameTestHelper h) {
		ServerPlayer p = jogador(h, new BlockPos(1, 1, 1));
		BlockPos o = h.absolutePos(new BlockPos(1, 1, 1));
		long agora = h.getLevel().getGameTime();
		Entregas.comecar(p, new Entregas.Entrega(o.getX(), o.getY(), o.getZ(), "Casa, Rua da Aurora", 40, agora + 100, 5));
		h.assertTrue(Comercio.contar(p, RegistroComercio.ENCOMENDA.get()) == 1, "recebeu a caixa");
		h.assertTrue(!Entregas.pegar(p, o), "uma de cada vez");
		h.assertValueEqual(Entregas.entregar(p), 52, "no prazo, com gorjeta");
		h.assertTrue(Entregas.atual(p).vazia() && Comercio.contar(p, RegistroComercio.ENCOMENDA.get()) == 0 && Carteira.saldo(p) == 52, "acabou");
		Entregas.comecar(p, new Entregas.Entrega(o.getX(), o.getY(), o.getZ(), "Casa", 40, agora - 1, 5));
		p.getInventory().clearContent();
		h.assertValueEqual(Entregas.entregar(p), 0, "sem a caixa não recebe");
		p.getInventory().add(new ItemStack(RegistroComercio.ENCOMENDA.get()));
		h.assertValueEqual(Entregas.entregar(p), 40, "atrasada, sem gorjeta");
		sair(p);
		h.succeed();
	}

	/** Parede com tocha, porta e placa: some tudo, volta tudo, inclusive o que estava escrito. */
	private static void conserto(GameTestHelper h) {
		BlockPos muro = new BlockPos(3, 2, 3), porta = new BlockPos(1, 1, 3), placa = new BlockPos(5, 1, 3);
		h.setBlock(muro, Blocks.BRICKS);
		h.setBlock(muro.south(), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH));
		h.setBlock(porta.below(), Blocks.STONE);
		BlockState baixo = Blocks.OAK_DOOR.defaultBlockState(), cima = baixo.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
		h.getLevel().setBlock(h.absolutePos(porta), baixo, 18);
		h.getLevel().setBlock(h.absolutePos(porta.above()), cima, 18);
		h.setBlock(placa.below(), Blocks.STONE);
		placa(h, placa, Loja.SEBO);
		var d = new ProtecaoCidade.Dano(h.getLevel(), new java.util.UUID(1, 2));
		for (BlockPos b : new BlockPos[]{muro, porta, placa}) {
			BlockPos a = h.absolutePos(b);
			d.anotar(a, h.getLevel().getBlockState(a));
			h.getLevel().destroyBlock(a, false);
		}
		h.runAfterDelay(5, () -> {
			h.assertBlockPresent(Blocks.AIR, muro.south());
			h.assertBlockPresent(Blocks.AIR, porta.above());
			h.assertTrue(d.quantos() == 3 && d.faltam() == 3 && d.custo() == 3 * ProtecaoCidade.POR_BLOCO, "três blocos anotados");
			h.assertTrue(d.consertar() >= 5, "voltaram os três e o que caiu junto");
			h.assertBlockPresent(Blocks.BRICKS, muro);
			h.assertBlockPresent(Blocks.WALL_TORCH, muro.south());
			h.assertBlockPresent(Blocks.OAK_DOOR, porta.above());
			h.assertTrue(Comercio.daPlaca(h.getLevel(), h.absolutePos(placa)) == Loja.SEBO, "a placa volta escrita");
			h.assertValueEqual(d.faltam(), 0, "não falta nada");
			h.succeed();
		});
	}

	private static void chama(GameTestHelper h) {
		BlockPos b = new BlockPos(2, 1, 2);
		h.setBlock(b.below(), Blocks.OAK_PLANKS);
		h.setBlock(b, RegistroComercio.CHAMA.get());
		h.assertTrue(ChamaBlock.apagar(h.getLevel(), h.absolutePos(b)), "a água apaga");
		h.setBlock(b, RegistroComercio.CHAMA.get());
		h.runAfterDelay(60, () -> { // sem incêndio em andamento, ela não sobra no mundo
			h.assertBlockPresent(Blocks.AIR, b);
			h.assertBlockPresent(Blocks.OAK_PLANKS, b.below());
			h.succeed();
		});
	}
}
