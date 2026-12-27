package net.mcreator.modespiritismominecraft.espiritismo.moradia;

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
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio.Posse;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests da moradia: contrato, mudança, aluguel, gravação e visita. */
@EventBusSubscriber
public final class TestesMoradia {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("mor_compra_e_mudanca", TestesMoradia::compra);
		TESTES.put("mor_aluguel_sem_despejo", TestesMoradia::aluguel);
		TESTES.put("mor_cartorio_grava", TestesMoradia::grava);
		TESTES.put("mor_visita_entra_e_senta", TestesMoradia::visita);
	}

	private TestesMoradia() {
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
		var amb = event.registerEnvironment(id("amb_moradia"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 500, 0, true))));
	}

	private static ServerPlayer jogador(GameTestHelper h, BlockPos onde) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.snapTo(h.absolutePos(onde).getBottomCenter());
		p.getInventory().clearContent();
		return p;
	}

	/** Uma casinha de 6 x 6 com porta ao norte. */
	private static Imovel casinha(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		for (int x = 1; x <= 6; x++)
			for (int z = 2; z <= 7; z++) {
				h.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
				for (int y = 1; y <= 3; y++)
					h.setBlock(new BlockPos(x, y, z), y == 3 || x == 1 || x == 6 || z == 2 || z == 7 ? Blocks.BRICKS : Blocks.AIR);
			}
		h.setBlock(new BlockPos(3, 0, 1), Blocks.STONE);
		h.setBlock(new BlockPos(3, 0, 0), Blocks.STONE);
		BlockPos porta = h.absolutePos(new BlockPos(3, 1, 2)), a = h.absolutePos(new BlockPos(2, 1, 3)), b = h.absolutePos(new BlockPos(5, 2, 6));
		var s = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
		l.setBlock(porta, s, 18);
		l.setBlock(porta.above(), s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 18);
		Imovel i = new Imovel(porta.asLong(), Imovel.Tipo.CASA, "Teste", "Rua do Teste, 1", 0, 2000, List.of(BoundingBox.fromCorners(a, b)), List.of(porta), h.absolutePos(new BlockPos(5, 1, 1)), h.absolutePos(new BlockPos(3, 1, 0)),
				h.absolutePos(new BlockPos(3, 1, 3)), Direction.NORTH);
		Imoveis.extra(l, i);
		return i;
	}

	private static void limpar(GameTestHelper h, Imovel i, ServerPlayer... quem) {
		Imoveis.tirarExtra(h.getLevel(), i.chave());
		Cartorio.de(h.getLevel().getServer()).posses.remove(i.chave());
		for (ServerPlayer p : quem)
			if (!p.isRemoved())
				p.level().getServer().getPlayerList().remove(p);
	}

	private static void compra(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		Imovel i = casinha(h);
		BlockPos canto = h.absolutePos(new BlockPos(4, 1, 5));
		l.setBlock(canto, Blocks.BOOKSHELF.defaultBlockState(), 3);
		ServerPlayer p = jogador(h, new BlockPos(3, 1, 4)), q = jogador(h, new BlockPos(4, 1, 4));
		try {
			h.assertTrue(Moradia.fechar(p, i, false) != null && !Moradia.libera(p, canto), "sem dinheiro não compra");
			Carteira.guardar(p, 2100);
			Carteira.guardar(q, 5000);
			h.assertTrue(Moradia.fechar(p, i, false) == null && Carteira.saldo(p) == 100, "comprou por 2000");
			h.assertTrue(Moradia.fechar(q, i, false) != null && Carteira.saldo(q) == 5000, "não se vende o que já tem dono");
			h.assertTrue(Moradia.libera(p, canto) && !Moradia.libera(q, canto) && Moradia.casaDe(p) == i && Moradia.emCasa(p) == i, "só o dono mexe");
			q.gameMode.destroyBlock(canto);
			h.assertTrue(l.getBlockState(canto).is(Blocks.BOOKSHELF), "outra pessoa não quebra");
			l.setBlock(canto, RegistroMoradia.GELADEIRA.get().defaultBlockState(), 3);
			ProtecaoCidade.marcar(l, canto);
			((GuardaEntity) l.getBlockEntity(canto)).setItem(3, new ItemStack(Items.APPLE, 7));
			h.assertTrue(Moradia.devolver(p, Moradia.posse(p, i.chave())) == null, "devolve");
			h.assertTrue(l.getBlockState(canto).is(Blocks.BOOKSHELF), "o lugar volta a ser como era");
			h.assertTrue(p.getInventory().countItem(Items.APPLE) == 7 && p.getInventory().countItem(RegistroMoradia.GELADEIRA.get().asItem()) == 1, "a mudança leva móveis e conteúdo");
			h.assertTrue(Carteira.saldo(p) == 1800 && Moradia.posse(p, i.chave()) == null, "recebe 85%: " + Carteira.saldo(p));
		} finally {
			limpar(h, i, p, q);
		}
		h.succeed();
	}

	private static void aluguel(GameTestHelper h) {
		Imovel i = casinha(h);
		ServerPlayer p = jogador(h, new BlockPos(3, 1, 4));
		try {
			Carteira.guardar(p, i.aluguel());
			h.assertTrue(Moradia.fechar(p, i, true) == null && Carteira.saldo(p) == 0, "alugou");
			Posse o = Moradia.posse(p, i.chave());
			int hoje = Cidades.dia(h.getLevel());
			for (int s = 1; s <= 8; s++) {
				Moradia.aluguel(p, o, hoje + 7 * s);
				Moradia.aluguel(p, o, hoje + 7 * s);
			}
			h.assertTrue(o.devido == 4 * i.aluguel() && Moradia.libera(p, i.chegada()), "a dívida para em quatro semanas e ninguém sai: " + o.devido);
			Moradia.acertar(p, o, Moradia.DIVIDIR);
			o.vence = hoje + 900;
			Carteira.guardar(p, 5000);
			for (int d = 1; d <= 6; d++)
				Moradia.aluguel(p, o, hoje + d);
			h.assertTrue(o.devido == 0 && Carteira.saldo(p) == 5000 - 4 * i.aluguel(), "quatro parcelas sem juros: " + Carteira.saldo(p));
			int antes = o.semanal;
			Moradia.acertar(p, o, Moradia.RENEGOCIAR);
			int depois = o.semanal;
			Moradia.acertar(p, o, Moradia.RENEGOCIAR);
			h.assertTrue(depois < antes && o.semanal == depois, "um desconto por contrato");
			h.assertTrue(Moradia.devolver(p, o) == null && Carteira.saldo(p) == 5000 - 4 * i.aluguel(), "aluguel não vira dinheiro");
		} finally {
			limpar(h, i, p);
		}
		h.succeed();
	}

	private static void grava(GameTestHelper h) {
		Imovel i = casinha(h);
		ServerPlayer p = jogador(h, new BlockPos(3, 1, 4));
		try {
			Carteira.guardar(p, 2000);
			Moradia.fechar(p, i, false);
			Posse o = Moradia.posse(p, i.chave());
			o.trancada = false;
			o.convidados.put(new java.util.UUID(1, 2), "Amizade");
			var ops = h.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
			var codec = Cartorio.CODEC.codec();
			Cartorio c = codec.parse(ops, codec.encodeStart(ops, Cartorio.de(h.getLevel().getServer())).getOrThrow()).getOrThrow();
			Posse n = c.posses.get(i.chave());
			h.assertTrue(n != null && n.dono.equals(p.getUUID()) && n.pago == 2000 && !n.trancada && !n.aluguel && n.convidados.containsValue("Amizade"), "volta igual");
			h.assertTrue(n.retrato.tamanho() == o.retrato.tamanho() && n.retrato.em(0) == o.retrato.em(0), "o retrato do lugar também");
		} finally {
			limpar(h, i, p);
		}
		h.succeed();
	}

	private static void visita(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		Imovel i = casinha(h);
		l.setBlock(h.absolutePos(new BlockPos(5, 1, 6)), RegistroMoradia.SOFA.get().defaultBlockState(), 3);
		var area = AreaTeste.carregar(l, i.placa().getX() - 6, i.placa().getZ() - 2, i.placa().getX() + 4, i.placa().getZ() + 8);
		ServerPlayer p = jogador(h, new BlockPos(3, 1, 4));
		Carteira.guardar(p, 2000);
		Moradia.fechar(p, i, false);
		Pessoa q = Cidades.sortear(l, p.position(), RandomSource.create(3), x -> false);
		String cedo = Visitas.convidar(p, q.id());
		p.getData(RegistroConvivio.VINCULOS).de(q.id()).aproximar(30);
		Visitas.convidar(p, q.id());
		List<String> fases = new java.util.ArrayList<>();
		boolean[] fim = {false};
		h.onEachTick(() -> {
			if (fim[0])
				return;
			String f = Visitas.fase(p) + (l.isPositionEntityTicking(Decoracao.fora(i)) ? "" : " (lugar parado)") + (p.isRemoved() ? " (sem jogador)" : "");
			if (fases.isEmpty() || !fases.getLast().equals(f))
				fases.add(f);
			if (Visitas.fase(p) == Visitas.Fase.NA_PORTA)
				Moradia.porta(l, i.entrada(), true);
			if (Visitas.fase(p) != Visitas.Fase.SENTADA && h.getTick() < 470) // a visita espera a rua ficar ativa, o que pode demorar
				return;
			fim[0] = true;
			try {
				h.assertTrue(cedo.contains("próximos"), "só amigo aceita: " + cedo);
				h.assertTrue(Visitas.fase(p) == Visitas.Fase.SENTADA, "devia estar na sala: " + fases);
				h.assertTrue(Visitas.figura(p).blockPosition().equals(h.absolutePos(new BlockPos(5, 1, 6))), "sentou no sofá: " + Visitas.figura(p).position());
				h.assertTrue(Decoracao.ler(l, i).comentarios(q, RandomSource.create(1)).stream().noneMatch(s -> s.contains("livro")), "não comenta o que não há");
			} finally {
				if (Visitas.figura(p) != null)
					Visitas.figura(p).discard();
				limpar(h, i, p);
				AreaTeste.soltar(l, area);
			}
			h.succeed();
		});
	}
}
