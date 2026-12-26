package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** GameTests dos cuidados com o carro, da Oficina e das linhas de ônibus. */
@EventBusSubscriber
public final class TestesRuas {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("ruas_carro_guarda_estado", TestesRuas::estado);
		TESTES.put("ruas_porta_malas_nao_perde_nada", TestesRuas::portaMalas);
		TESTES.put("ruas_oficina_cobra_uma_vez", TestesRuas::oficina);
		TESTES.put("ruas_linha_e_horario", TestesRuas::linha);
	}

	private TestesRuas() {
	}

	@SubscribeEvent
	public static void funcoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((n, t) -> h.register(RegistroTransito.id(n), t)));
	}

	@SubscribeEvent
	public static void testes(RegisterGameTestsEvent event) {
		var amb = event.registerEnvironment(RegistroTransito.id("amb_ruas"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, RegistroTransito.id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, RegistroTransito.id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 200, 0, true))));
	}

	private interface Caso {
		void fazer(ServerPlayer p, CarroEntity c);
	}

	private static void comCarro(GameTestHelper h, Caso caso) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		CarroEntity c = null;
		try {
			p.setGameMode(GameType.SURVIVAL);
			p.getInventory().clearContent();
			BlockPos o = h.absolutePos(new BlockPos(2, 1, 2));
			for (BlockPos b : BlockPos.betweenClosed(o.offset(-2, -1, -2), o.offset(2, 3, 2)))
				h.getLevel().setBlockAndUpdate(b, b.getY() < o.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
			p.snapTo(o.getBottomCenter());
			c = RegistroTransito.CARROS.get(VarianteCarro.PERUA_VERDE).get().colocar(h.getLevel(), o.getBottomCenter(), 0, p, ItemStack.EMPTY);
			h.assertTrue(c != null, "o carro coube");
			caso.fazer(p, c);
		} finally {
			if (c != null)
				c.discard();
			p.level().getServer().getPlayerList().remove(p);
		}
		h.succeed();
	}

	/** Cor, sujeira e amassado vão com o item e voltam com o carro. */
	private static void estado(GameTestHelper h) {
		comCarro(h, (p, c) -> {
			c.pintar(0x2F62A8);
			c.sujar(40);
			c.amassar(25);
			ItemStack s = c.getPickResult();
			c.discard();
			CarroEntity d = RegistroTransito.CARROS.get(VarianteCarro.PERUA_VERDE).get().colocar(h.getLevel(), c.position(), 0, p, s);
			h.assertTrue(d != null, "coube de novo");
			boolean ok = d.cor() == 0x2F62A8 && d.sujeira() == 40 && d.amassado() == 25 && ModeloCarro.modelo(d.aparencia()) == ModeloCarro.PERUA && ModeloCarro.cor(d.aparencia()) == 0x2F62A8;
			d.discard();
			h.assertTrue(ok, "voltou como estava");
		});
	}

	/** Recolher o carro devolve o que estava no porta-malas. */
	private static void portaMalas(GameTestHelper h) {
		comCarro(h, (p, c) -> {
			c.portaMalas().setItem(3, new ItemStack(Items.DIAMOND, 7));
			p.setShiftKeyDown(true);
			c.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO);
			h.assertTrue(c.isRemoved(), "recolheu");
			h.assertValueEqual(p.getInventory().countItem(Items.DIAMOND), 7, "diamantes");
			h.assertTrue(p.getInventory().countItem(c.getDropItem()) == 1, "e o carro");
		});
	}

	private static void oficina(GameTestHelper h) {
		comCarro(h, (p, c) -> {
			c.amassar(50);
			c.sujar(60);
			h.assertTrue(!Oficina.fazer(p, c, PacotesCarro.CONSERTAR, 0) && c.amassado() == 50, "sem dinheiro não conserta");
			Carteira.guardar(p, 100);
			int preco = Oficina.preco(c, PacotesCarro.CONSERTAR);
			h.assertTrue(Oficina.fazer(p, c, PacotesCarro.CONSERTAR, 0) && c.amassado() == 0 && Carteira.saldo(p) == 100 - preco, "consertou e cobrou " + preco);
			h.assertTrue(!Oficina.fazer(p, c, PacotesCarro.CONSERTAR, 0) && Carteira.saldo(p) == 100 - preco, "não cobra pelo que está inteiro");
			h.assertTrue(Oficina.fazer(p, c, PacotesCarro.LAVAR, 0) && c.sujeira() == 0, "lavou");
			h.assertTrue(!Oficina.fazer(p, c, PacotesCarro.PINTAR, 99) && !Oficina.fazer(p, c, PacotesCarro.PINTAR, 0), "cor que não existe ou que já tem");
			Carteira.guardar(p, 100);
			h.assertTrue(Oficina.fazer(p, c, PacotesCarro.PINTAR, 4) && c.cor() == Oficina.CORES[4], "pintou");
			for (var o : Loja.AUTOMOVEIS.vende)
				h.assertTrue(o.pilha().getItem() instanceof CarroItem, "vitrine só com veículos");
		});
	}

	/** Toda cidade, de qualquer semente, tem um circuito fechado com pontos separados, e o horário anda sempre para a frente. */
	private static void linha(GameTestHelper h) {
		for (int s = 0; s < 40; s++)
			for (int n : new int[]{6, 10}) {
				LinhaOnibus l = LinhaOnibus.de(new Malha.Cidade(0, 0, 1000, 1000, n, "Teste", s * 7919L));
				h.assertTrue(l != null, "cidade sem linha: " + n + " / " + s);
				Set<String> nomes = new HashSet<>();
				for (int k = 0; k < l.pontos(); k++) {
					nomes.add(l.nome(k));
					h.assertTrue(l.parada(k, 0).distanceTo(l.parada((k + 1) % l.pontos(), 0)) > 80, "pontos perto demais");
					h.assertValueEqual(l.perto(l.parada(k, 0).x, l.parada(k, 0).z, 40), k, "ponto mais perto");
				}
				h.assertValueEqual(nomes.size(), l.pontos(), "nomes diferentes");
			}
		for (long t = 0; t < 5000; t += 37)
			for (int k = 0; k < 8; k++) {
				long p = Onibus.proxima(t, k);
				h.assertTrue(p > t && p <= t + Onibus.INTERVALO && Onibus.proxima(p, k) == p + Onibus.INTERVALO, "horário");
			}
		h.succeed();
	}
}
