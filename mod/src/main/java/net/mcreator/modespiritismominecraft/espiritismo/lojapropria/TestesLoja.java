package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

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
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Imoveis;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Moradia;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests da loja própria: nada se perde, nada se repete, e o servidor confere tudo. */
@EventBusSubscriber
public final class TestesLoja {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("ljp_catalogo", TestesLoja::catalogo);
		TESTES.put("ljp_estoque_e_gaveta", TestesLoja::estoque);
		TESTES.put("ljp_dois_compradores", TestesLoja::compradores);
		TESTES.put("ljp_encerrar_com_mochila_cheia", TestesLoja::encerrar);
		TESTES.put("ljp_livro_grava", TestesLoja::grava);
		TESTES.put("ljp_dias_longe", TestesLoja::dias);
		TESTES.put("ljp_equipe_sem_despejo", TestesLoja::equipe);
		TESTES.put("ljp_caderno", TestesLoja::caderno);
		TESTES.put("ljp_freguesa_compra", TestesLoja::freguesa);
		TESTES.put("ljp_dilemas_uma_vez", TestesLoja::dilemas);
	}

	private TestesLoja() {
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
		var amb = event.registerEnvironment(id("amb_loja_propria"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 900, 0, true))));
	}

	// ================================================================ Cenário

	private static ServerPlayer jogador(GameTestHelper h, BlockPos onde) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.snapTo(h.absolutePos(onde).getBottomCenter());
		p.getInventory().clearContent();
		return p;
	}

	/** Um ponto de 7 x 9 por dentro, porta ao norte, com placa. */
	private static Imovel ponto(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		for (int x = 0; x <= 8; x++)
			for (int z = 2; z <= 12; z++) {
				h.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
				for (int y = 1; y <= 4; y++)
					h.setBlock(new BlockPos(x, y, z), y == 4 || x == 0 || x == 8 || z == 2 || z == 12 ? Blocks.BRICKS : Blocks.AIR);
			}
		for (int z = -3; z <= 1; z++)
			h.setBlock(new BlockPos(4, 0, z), Blocks.STONE);
		BlockPos porta = h.absolutePos(new BlockPos(4, 1, 2)), placa = h.absolutePos(new BlockPos(5, 2, 1));
		var s = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
		l.setBlock(porta, s, 18);
		l.setBlock(porta.above(), s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 18);
		l.setBlock(placa, Blocks.OAK_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, Direction.NORTH), 3);
		((SignBlockEntity) l.getBlockEntity(placa)).setText(net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.texto("Padaria", "Pão Quentinho"), true);
		Imovel i = new Imovel(porta.asLong(), Imovel.Tipo.LOJA, "Teste", "Rua do Teste, 1", 0, 1500, List.of(BoundingBox.fromCorners(h.absolutePos(new BlockPos(1, 1, 3)), h.absolutePos(new BlockPos(7, 3, 11)))), List.of(porta),
				h.absolutePos(new BlockPos(7, 1, 1)), h.absolutePos(new BlockPos(4, 1, 0)), h.absolutePos(new BlockPos(4, 1, 3)), Direction.NORTH, placa);
		Imoveis.extra(l, i);
		return i;
	}

	private static LojaDona abrir(GameTestHelper h, ServerPlayer p, Imovel i, Ramo r) {
		Carteira.guardar(p, i.preco());
		h.assertTrue(Moradia.fechar(p, i, false) == null, "comprou o ponto");
		p.getInventory().clearContent();
		String erro = LojaPropria.criar(p, i.chave(), "Loja do Teste", r, true);
		h.assertTrue(erro == null, "abriu a loja: " + erro);
		return LojaPropria.minha(p, i.chave());
	}

	private static void limpar(GameTestHelper h, Imovel i, ServerPlayer... quem) {
		Fregueses.parar(i.chave());
		var s = h.getLevel().getServer();
		Livro.de(s).lojas.remove(i.chave());
		Livro.de(s).montadas.remove(i.chave());
		Imoveis.tirarExtra(h.getLevel(), i.chave());
		Cartorio.de(s).posses.remove(i.chave());
		for (ServerPlayer p : quem) {
			Livro.de(s).guardados.remove(p.getUUID());
			if (!p.isRemoved())
				s.getPlayerList().remove(p);
		}
	}

	private static int tem(ServerPlayer p, net.minecraft.world.item.Item i) {
		int n = 0;
		for (int k = 0; k < p.getInventory().getContainerSize(); k++)
			if (p.getInventory().getItem(k).is(i))
				n += p.getInventory().getItem(k).getCount();
		return n;
	}

	private static LojaDona solta(Ramo r) {
		return new LojaDona(77, java.util.UUID.randomUUID(), "Teste", "Teste", r, 10, 12);
	}

	// ================================================================ Testes

	private static void catalogo(GameTestHelper h) {
		for (Ramo r : Ramo.values()) {
			h.assertTrue(!r.icone().isEmpty() && r.artigos.size() >= 8, "ramo com poucos artigos: " + r);
			for (Ramo.Artigo a : r.artigos) {
				h.assertTrue(!a.pilha(1).isEmpty(), "não existe: " + a.id());
				h.assertTrue(a.custo() < a.justo() && a.porcao() <= a.pilha(1).getMaxStackSize() && a.porcao() > 0, "conta errada: " + a.id());
				String n = a.id().getPath();
				h.assertTrue(!n.contains("prece") && !n.contains("passe") && !n.contains("evangelho") && !n.contains("fluid") && !n.contains("vela") && !n.contains("livro_dos") && !n.equals("candle"), "artigo religioso não se vende: " + n);
				// O fornecedor não pode custar menos do que as outras lojas pagam pela mesma peça.
				for (var l : net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja.values())
					for (var o : l.compra)
						if (o.item().equals(a.id()))
							h.assertTrue(a.custo() / (double) a.porcao() >= o.preco() / (double) o.quantos(), "daria lucro sem trabalho: " + n);
			}
		}
		h.assertTrue(Conta.chance(10, 10, 50, 0, 0) > Conta.chance(15, 10, 50, 0, 0) && Conta.chance(26, 10, 100, 100, 10) == 0 && Conta.chance(1, 10, 100, 100, 10) < 1, "chance");
		h.succeed();
	}

	private static void estoque(GameTestHelper h) {
		Imovel i = ponto(h);
		ServerPlayer p = jogador(h, new BlockPos(4, 1, 4));
		try {
			LojaDona o = abrir(h, p, i, Ramo.PADARIA);
			h.assertTrue(LojaPropria.criar(p, i.chave(), "Outra", Ramo.ROUPAS, true) != null, "uma loja por ponto");
			h.assertTrue(Arrumacao.caixa(h.getLevel(), i) != null && Arrumacao.expositores(h.getLevel(), i).size() >= 8, "mobília montada");
			LojaPropria.abrirFechar(p, o);
			h.assertTrue(!o.aberta, "sem mercadoria não abre");
			p.getInventory().setItem(9, new ItemStack(Items.BREAD, 40));
			p.getInventory().setItem(10, new ItemStack(Items.DIAMOND, 5));
			ItemStack marcado = new ItemStack(Items.BREAD, 3);
			marcado.set(DataComponents.CUSTOM_NAME, Component.literal("Pão da vovó"));
			p.getInventory().setItem(11, marcado);
			for (int v : new int[]{10, 11, -1, 36, 400, 12})
				LojaPropria.abastecer(p, o, v, 64);
			h.assertTrue(o.unidades() == 0 && tem(p, Items.DIAMOND) == 5 && tem(p, Items.BREAD) == 43, "fora do ramo, com nome próprio ou espaço inválido não entra");
			LojaPropria.abastecer(p, o, 9, 25);
			LojaPropria.abastecer(p, o, 9, -7);
			h.assertTrue(o.unidades() == 26 && tem(p, Items.BREAD) == 17, "o que sai da mochila entra no estoque");
			int pao = o.produtos.get(0).id;
			LojaPropria.retirar(p, o, pao, 6);
			LojaPropria.retirar(p, o, 999, 6);
			h.assertTrue(o.unidades() == 20 && tem(p, Items.BREAD) == 23, "retirada");
			for (int k = 0; k < 36; k++)
				p.getInventory().setItem(k, new ItemStack(Items.DIRT, 64));
			p.getInventory().setItem(0, new ItemStack(Items.BREAD, 60));
			LojaPropria.retirar(p, o, pao, 64);
			h.assertTrue(o.unidades() == 16 && tem(p, Items.BREAD) == 64, "o que não cabe na mochila continua na loja");
			o.guardar(Ramo.PADARIA.artigos.get(0).id(), 9999);
			h.assertTrue(o.unidades() == LojaDona.UNIDADES, "limite");
			Carteira.guardar(p, 100);
			LojaPropria.depositar(p, o, 60);
			LojaPropria.depositar(p, o, 600);
			LojaPropria.depositar(p, o, -50);
			h.assertTrue(o.caixa() == 100 && Carteira.saldo(p) == 0, "gaveta: " + o.caixa());
			LojaPropria.sacar(p, o, -30);
			LojaPropria.sacar(p, o, 30);
			LojaPropria.sacar(p, o, 9999);
			h.assertTrue(o.caixa() == 0 && Carteira.saldo(p) == 100, "saque");
			o.entra(10);
			int justo = Ramo.PADARIA.artigos.get(3).custo() * 2;
			h.assertTrue(LojaPropria.encomendar(p, o, 3, 2) != null && o.caixa() + Carteira.saldo(p) == 110 - justo && o.encomendas.size() == 1, "encomenda paga uma vez");
			LojaPropria.encomendar(p, o, 0, 1);
			LojaPropria.encomendar(p, o, -1, 1);
			LojaPropria.encomendar(p, o, 99, 1);
			h.assertTrue(o.encomendas.size() == 1, "sem espaço ou artigo inválido não encomenda");
			p.snapTo(p.position().add(0, 0, 60));
			LojaPropria.sacar(p, o, 1);
			LojaPropria.abastecer(p, o, 0, 64);
			h.assertTrue(o.unidades() == LojaDona.UNIDADES && tem(p, Items.BREAD) == 64, "de longe não mexe no estoque");
			// Quebrar a prateleira não derrama mercadoria.
			Arrumacao.mostrar(h.getLevel(), i, o.naPrateleira());
			BlockPos e = Arrumacao.expositores(h.getLevel(), i).get(0);
			h.getLevel().destroyBlock(e, true);
			h.assertTrue(o.unidades() == LojaDona.UNIDADES && h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(e).inflate(4), x -> x.getItem().is(Items.BREAD)).isEmpty(), "prateleira quebrada não solta estoque");
		} finally {
			limpar(h, i, p);
		}
		h.succeed();
	}

	private static void compradores(GameTestHelper h) {
		Imovel i = ponto(h);
		ServerPlayer p = jogador(h, new BlockPos(4, 1, 4)), a = jogador(h, new BlockPos(5, 1, 4)), b = jogador(h, new BlockPos(3, 1, 4));
		try {
			LojaDona o = abrir(h, p, i, Ramo.PADARIA);
			o.guardar(Ramo.PADARIA.artigos.get(0).id(), 3);
			int pao = o.produtos.get(0).id;
			Carteira.guardar(a, 100);
			Carteira.guardar(b, 100);
			LojaPropria.comprar(a, o, pao, 1, 3);
			h.assertTrue(o.unidades() == 3 && Carteira.saldo(a) == 100, "fechada não vende");
			LojaPropria.abrirFechar(p, o);
			h.assertTrue(o.aberta, "abriu");
			LojaPropria.preco(o, pao, 5);
			LojaPropria.comprar(a, o, pao, 1, 3);
			h.assertTrue(o.unidades() == 3 && Carteira.saldo(a) == 100, "se o preço mudou, avisa em vez de cobrar");
			LojaPropria.comprar(a, o, pao, 2, 5);
			LojaPropria.comprar(b, o, pao, 2, 5); // só resta um
			h.assertTrue(tem(a, Items.BREAD) == 2 && tem(b, Items.BREAD) == 0 && Carteira.saldo(b) == 100, "o segundo não leva o que já saiu");
			LojaPropria.comprar(b, o, pao, 1, 5);
			LojaPropria.comprar(b, o, pao, 1, 5);
			h.assertTrue(tem(b, Items.BREAD) == 1 && o.unidades() == 0 && o.caixa() == 15 && Carteira.saldo(a) + Carteira.saldo(b) == 185, "dinheiro e pães batem");
			// Quem não é dono não manda na loja, mesmo pedindo direto.
			for (int acao = RedeLoja.ABRIR; acao <= RedeLoja.ENCERRAR; acao++)
				RedeLoja.tratar(b, new RedeLoja.Pedido(acao, i.chave(), 1, 5, 0, 0, "X"));
			RedeLoja.tratar(b, new RedeLoja.Pedido(RedeLoja.CRIAR, i.chave(), 1, 1, 0, 0, "Minha agora"));
			h.assertTrue(LojaPropria.minha(p, i.chave()) == o && o.aberta && o.caixa() == 15 && Carteira.saldo(b) == 95, "outra pessoa não mexe");
			LojaPropria.comprar(p, o, pao, 1, 5);
			h.assertTrue(o.caixa() == 15, "quem é dono não compra de si");
		} finally {
			limpar(h, i, p, a, b);
		}
		h.succeed();
	}

	private static void encerrar(GameTestHelper h) {
		Imovel i = ponto(h);
		ServerLevel l = h.getLevel();
		ServerPlayer p = jogador(h, new BlockPos(4, 1, 4));
		try {
			LojaDona o = abrir(h, p, i, Ramo.PADARIA);
			SignBlockEntity s = (SignBlockEntity) l.getBlockEntity(i.letreiro());
			h.assertTrue(s.getText(true).getMessage(1, false).getString().equals("Loja do Teste"), "placa com o nome");
			o.guardar(Ramo.PADARIA.artigos.get(0).id(), 100);
			o.encomendas.add(new LojaDona.Encomenda(Ramo.PADARIA.artigos.get(0).id(), 20, o.dia + 1));
			o.fiados.add(new LojaDona.Fiado(5, 7, o.dia + 2, false));
			o.entra(40);
			int saldo = Carteira.saldo(p);
			for (int k = 0; k < 36; k++)
				p.getInventory().setItem(k, new ItemStack(Items.DIRT, 64));
			p.getInventory().setItem(0, new ItemStack(Items.BREAD, 54));
			h.assertTrue(LojaPropria.fechar(p, i.chave()) && !LojaPropria.fechar(p, i.chave()), "encerra uma vez só");
			h.assertTrue(Carteira.saldo(p) == saldo + 47, "gaveta e fiado voltam");
			h.assertTrue(tem(p, Items.BREAD) == 64 && Livro.de(l.getServer()).guardados.get(p.getUUID()).values().stream().mapToInt(x -> x).sum() == 110, "o que não coube fica guardado");
			h.assertTrue(((SignBlockEntity) l.getBlockEntity(i.letreiro())).getText(true).getMessage(0, false).getString().equals("Padaria"), "a placa volta a ser como era");
			p.getInventory().clearContent();
			LojaPropria.entregar(p);
			LojaPropria.entregar(p);
			h.assertTrue(tem(p, Items.BREAD) == 110 && !Livro.de(l.getServer()).guardados.containsKey(p.getUUID()), "entregue depois, uma vez");
			// Abrir de novo no mesmo contrato não dá outra mobília.
			int moveis = Arrumacao.expositores(l, i).size();
			l.setBlock(Arrumacao.expositores(l, i).get(0), Blocks.AIR.defaultBlockState(), 3);
			h.assertTrue(LojaPropria.criar(p, i.chave(), "De novo", Ramo.ROUPAS, true) == null && Arrumacao.expositores(l, i).size() == moveis - 1, "mobília só uma vez");
			LojaPropria.minha(p, i.chave()).entra(5);
			saldo = Carteira.saldo(p);
			h.assertTrue(Moradia.devolver(p, Cartorio.de(l.getServer()).posses.get(i.chave())) == null && !LojaPropria.tem(l, i.chave()), "entregar as chaves encerra a loja");
			h.assertTrue(Carteira.saldo(p) == saldo + 5 + 1500 * 85 / 100 && Arrumacao.expositores(l, i).isEmpty(), "dinheiro certo e lugar como era");
		} finally {
			limpar(h, i, p);
		}
		h.succeed();
	}

	private static void grava(GameTestHelper h) {
		Livro v = new Livro();
		LojaDona o = solta(Ramo.FERRAGENS);
		for (int k = 0; k < 5; k++)
			o.guardar(o.ramo.artigos.get(k).id(), 10 + k);
		o.produtos.get(2).preco = 33;
		o.entra(123);
		o.aberta = true;
		o.confiar(17);
		LojaDona.Empregado e = new LojaDona.Empregado(991, 11);
		e.salario = 13;
		e.animo = 44;
		e.devido = 26;
		e.folga = false;
		o.equipe.add(e);
		o.encomendas.add(new LojaDona.Encomenda(o.ramo.artigos.get(6).id(), 7, 11));
		o.fiados.add(new LojaDona.Fiado(12, 9, 12, true));
		o.especiais.add(new LojaDona.Especial(13, o.ramo.artigos.get(1).id(), 3, 20, 14));
		o.vender(o.produtos.get(0).id, 1, 5);
		o.recado("Olá, coração!");
		v.lojas.put(o.chave, o);
		v.guardar(o.dono, o.ramo.artigos.get(0).id(), 64);
		v.montadas.add(o.chave);
		var t = Livro.CODEC.codec().encodeStart(NbtOps.INSTANCE, v).getOrThrow();
		Livro w = Livro.CODEC.codec().parse(NbtOps.INSTANCE, t).getOrThrow();
		h.assertTrue(w.lojas.get(77L).escrever().equals(o.escrever()), "loja igual depois de gravada");
		h.assertTrue(w.guardados.equals(v.guardados) && w.montadas.equals(v.montadas), "guardados");
		h.succeed();
	}

	private static void dias(GameTestHelper h) {
		LojaDona o = solta(Ramo.MERCEARIA);
		for (Ramo.Artigo a : o.ramo.artigos)
			o.guardar(a.id(), 400);
		o.aberta = true;
		int tinha = o.unidades();
		int v = Conta.passar(o, 13);
		h.assertTrue(v > 0 && o.caixa() == v && o.dia == 13, "vendeu em três dias: " + v);
		h.assertTrue(tinha - o.unidades() == o.livro.stream().mapToInt(p -> p.itens).sum() && o.livro.stream().mapToInt(p -> p.vendas).sum() == v, "peças e vinténs batem com o livro");
		h.assertTrue(Conta.passar(o, 13) == 0 && o.caixa() == v, "o mesmo dia não se repete");
		int muito = Conta.passar(o, 5000);
		h.assertTrue(o.dia == 5000 && muito < 7 * 40 * 30 && o.livro.size() <= LojaDona.PAGINAS, "ausência longa tem limite");
		int c = o.caixa();
		h.assertTrue(Conta.passar(o, 20) == 0 && o.dia == 20 && o.caixa() == c, "relógio que volta não paga de novo");
		LojaDona caro = solta(Ramo.MERCEARIA);
		for (Ramo.Artigo a : caro.ramo.artigos)
			caro.guardar(a.id(), 100);
		caro.produtos.forEach(p -> p.preco *= 4);
		caro.aberta = true;
		h.assertTrue(Conta.passar(caro, 14) == 0 && caro.confianca() < 50, "preço absurdo não vende");
		LojaDona fechada = solta(Ramo.MERCEARIA);
		fechada.guardar(fechada.ramo.artigos.get(0).id(), 50);
		h.assertTrue(Conta.passar(fechada, 14) == 0 && fechada.unidades() == 50 && fechada.confianca() == 50, "fechada fica como está");
		h.succeed();
	}

	private static void equipe(GameTestHelper h) {
		LojaDona o = solta(Ramo.PAPELARIA);
		LojaDona.Empregado e = new LojaDona.Empregado(8, 10); // folga nos dias múltiplos de 7
		o.equipe.add(e);
		o.aberta = true;
		o.entra(10);
		o.dia = 15;
		Conta.passar(o, 16);
		h.assertTrue(o.caixa() == 0 && e.devido == 0 && o.aberta, "salário pago com a gaveta");
		Conta.passar(o, 17);
		h.assertTrue(!o.aberta && e.devido == 10 && o.caixa() == 0 && o.equipe.contains(e), "sem dinheiro a loja fecha, sem dívida negativa nem demissão");
		Conta.passar(o, 40);
		h.assertTrue(e.devido == 10, "fechada, a dívida não cresce");
		ServerPlayer p = jogador(h, new BlockPos(1, 1, 1));
		try {
			LojaPropria.acertar(p, o);
			h.assertTrue(e.devido == 10, "sem dinheiro não acerta");
			o.entra(4);
			Carteira.guardar(p, 20);
			LojaPropria.acertar(p, o);
			LojaPropria.acertar(p, o);
			h.assertTrue(e.devido == 0 && o.caixa() == 0 && Carteira.saldo(p) == 14, "acerto pago uma vez, gaveta primeiro");
			e.devido = 9;
			LojaPropria.dispensar(p, o, 8);
			LojaPropria.dispensar(p, o, 8);
			h.assertTrue(o.equipe.isEmpty() && Carteira.saldo(p) == 5, "quem sai recebe tudo");
		} finally {
			p.level().getServer().getPlayerList().remove(p);
		}
		h.succeed();
	}

	private static void caderno(GameTestHelper h) {
		LojaDona o = solta(Ramo.PADARIA);
		Identifier pao = o.ramo.artigos.get(0).id();
		o.encomendas.add(new LojaDona.Encomenda(pao, 30, 11));
		o.fiados.add(new LojaDona.Fiado(3, 12, 11, true));
		o.especiais.add(new LojaDona.Especial(4, pao, 10, 40, 14));
		o.especiais.add(new LojaDona.Especial(6, pao, 100, 400, 12));
		Conta.passar(o, 11);
		h.assertTrue(o.encomendas.isEmpty() && o.unidades() == 20 && o.caixa() == 52 && o.fiados.isEmpty() && o.especiais.size() == 1, "entrega, fiado e pedido especial: " + o.unidades() + "/" + o.caixa());
		Conta.passar(o, 13);
		h.assertTrue(o.especiais.isEmpty() && o.unidades() == 20 && o.caixa() == 52, "pedido vencido não leva nem paga");
		o.guardar(pao, 9999);
		o.encomendas.add(new LojaDona.Encomenda(pao, 30, 14));
		Conta.passar(o, 14);
		h.assertTrue(o.unidades() == LojaDona.UNIDADES && o.encomendas.get(0).quantos() == 30, "sem espaço, a encomenda espera");
		h.succeed();
	}

	/** A loja pode cair na divisa da área ativa do teste; com jogador de verdade por perto isso não acontece. */
	private static void forcar(GameTestHelper h, Imovel i, boolean liga) {
		int x = i.entrada().getX() >> 4, z = i.entrada().getZ() >> 4;
		for (int a = -1; a <= 1; a++)
			for (int b = -1; b <= 1; b++)
				h.getLevel().setChunkForced(x + a, z + b, liga);
	}

	private static void freguesa(GameTestHelper h) {
		// O mundo de teste guarda a hora entre uma rodada e outra, e à noite a loja não recebe ninguém.
		var srv = h.getLevel().getServer();
		long hora = Math.floorMod(h.getLevel().getOverworldClockTime(), 24000L);
		if (hora > 8000 || hora < 1000)
			srv.getCommands().performPrefixedCommand(srv.createCommandSourceStack(), "time add " + Math.floorMod(2000 - hora, 24000L));
		Imovel i = ponto(h);
		ServerPlayer p = jogador(h, new BlockPos(4, 1, 5));
		LojaDona o = abrir(h, p, i, Ramo.PADARIA);
		o.guardar(Ramo.PADARIA.artigos.get(0).id(), 60);
		o.produtos.get(0).preco = 1; // quase certo que leva
		o.confiar(50);
		o.equipe.add(new LojaDona.Empregado(21, 10));
		o.equipe.get(0).folga = false;
		var c = new Fregueses.Cena(h.getLevel(), o, i);
		Fregueses.CENAS.put(i.chave(), c);
		c.espera = 99999; // só entra quem o teste chama
		forcar(h, i, true);
		o.versao = c.versao = 1;
		boolean[] veio = {false};
		h.onEachTick(() -> {
			if (h.getTick() == 5) { // o relógio já andou: abre no dia certo, senão fecharia um dia e pagaria salário
				o.dia = net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades.dia(h.getLevel());
				o.aberta = true;
			}
			if (!veio[0] && h.getTick() > 5) {
				c.equipe.computeIfAbsent(21L, k -> net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.criar(h.getLevel(), i.chegada().getBottomCenter(), 0, net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa.de(21),
						net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.Pose.EM_PE, false));
				veio[0] = Fregueses.chamar(c, Fregueses.Quer.COMPRAR) != null;
			}
			c.equipe.values().forEach(f -> f.manter(100));
			if (veio[0] && c.gente.isEmpty() && o.unidades() == 60)
				veio[0] = false; // esta pessoa não levou nada: chama outra
			if (veio[0] && c.gente.isEmpty() || h.getTick() == 880) {
				int cx = o.caixa(), n = o.unidades();
				StringBuilder d = new StringBuilder("hora " + Math.floorMod(h.getLevel().getOverworldClockTime(), 24000L) + " aberta " + o.aberta + " entraram " + o.entraram + " mesma cena " + (Fregueses.CENAS.get(i.chave()) == c));
				for (var g : c.gente)
					d.append(" | ").append(g.fase).append(' ').append(g.quer).append(" t").append(g.t).append(" p").append(g.passo).append('/').append(g.caminho.size()).append(" produto ").append(g.produto).append(" em ").append(g.f.blockPosition().subtract(i.entrada()).toShortString());
				limpar(h, i, p);
				forcar(h, i, false);
				h.assertTrue(cx > 0 && cx == 60 - n, "comprou e pagou: " + cx + " vinténs, " + n + " pães; " + d);
				h.succeed();
			}
		});
	}

	private static void dilemas(GameTestHelper h) {
		Imovel i = ponto(h);
		ServerPlayer p = jogador(h, new BlockPos(4, 1, 5));
		try {
			LojaDona o = abrir(h, p, i, Ramo.PADARIA);
			for (Ramo.Artigo a : o.ramo.artigos)
				o.guardar(a.id(), 24);
			o.entra(500);
			var c = new Fregueses.Cena(h.getLevel(), o, i);
			c.ler();
			h.assertTrue(c.cliente != null && !c.cliente.equals(c.atende) && !net.mcreator.modespiritismominecraft.espiritismo.moradia.Decoracao.caminho(h.getLevel(), i, i.chegada(), c.cliente, false).isEmpty(), "dá para chegar ao balcão");
			// Todos os caminhos de todas as conversas: nenhuma quebra, e repetir a mesma resposta não paga nem leva de novo.
			for (Fregueses.Quer q : Fregueses.Quer.values())
				for (int k = 0; k < 4; k++)
					for (int s = 0; s < 3; s++) {
						var f = net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.criar(h.getLevel(), c.cliente.getBottomCenter(), 0, net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa.de(500 + k),
								net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.Pose.EM_PE, false);
						if (f == null)
							continue;
						var g = new Fregueses.Freguesa(c, f.pessoa(), f);
						g.quer = q;
						g.produto = o.produtos.get(0).id;
						g.porcoes = 1;
						g.valor = o.produtos.get(0).preco;
						var quadro = Atendimento.quadro(p, g);
						h.assertTrue(quadro.opcoes().size() >= 2 && quadro.opcoes().stream().allMatch(x -> x.texto().length() < 60), "opções curtas em " + q);
						var op = quadro.opcoes().get(k % quadro.opcoes().size());
						var r = op.fazer().get();
						while (!r.opcoes().isEmpty()) {
							op = r.opcoes().get(s % r.opcoes().size());
							r = op.fazer().get();
						}
						h.assertTrue(g.resolvida, q + " termina: " + op.texto());
						int cx = o.caixa(), n = o.unidades();
						h.assertTrue(cx >= 0 && !Fregueses.vender(g, 50, "") && o.caixa() == cx && o.unidades() == n, q + " só vale uma vez");
						f.discard();
						o.fiados.clear();
						o.especiais.clear();
					}
		} finally {
			limpar(h, i, p);
		}
		h.succeed();
	}
}
