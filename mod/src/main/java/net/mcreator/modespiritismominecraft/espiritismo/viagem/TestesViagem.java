package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests da viagem entre cidades. O mundo de teste é plano: as rodoviárias aqui são só a planta, sem o prédio. */
@EventBusSubscriber
public final class TestesViagem {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("viagem_rodoviaria_em_toda_cidade", TestesViagem::plantas);
		TESTES.put("viagem_passagem", TestesViagem::passagem);
		TESTES.put("viagem_ida_com_bicho_e_bagagem", TestesViagem::ida);
		TESTES.put("viagem_sair_do_mundo_no_meio", TestesViagem::sair);
		TESTES.put("viagem_onibus_segue_o_trajeto", TestesViagem::onibus);
		TESTES.put("viagem_conversas", TestesViagem::conversas);
	}

	private TestesViagem() {
	}

	@SubscribeEvent
	public static void funcoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((n, t) -> h.register(RegistroViagem.id(n), t)));
	}

	@SubscribeEvent
	public static void testes(RegisterGameTestsEvent event) {
		var amb = event.registerEnvironment(RegistroViagem.id("amb_viagem"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, RegistroViagem.id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, RegistroViagem.id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 900, 0, true))));
	}

	// ================================================================ Ajudantes

	private static int proxima = 9000;

	/** Uma rodoviária de mentira com a plataforma perto de {@code perto}. */
	private static Terminal terminal(BlockPos perto, String nome) {
		int k = proxima++;
		Malha.Cidade zero = new Malha.Cidade(k, k, 0, 0, Urbanismo.CIDADE, nome, k);
		Vec3 a = Terminal.de(zero, perto.getY()).parada();
		// O centro das cidades fica em 8 (mod 16).
		int x = Math.floorDiv((int) (perto.getX() - a.x), 16) * 16, z = Math.floorDiv((int) (perto.getZ() - a.z), 16) * 16;
		return Terminal.de(new Malha.Cidade(k + 5000, k, x, z, Urbanismo.CIDADE, nome, k), perto.getY());
	}

	private static ServerPlayer jogador(GameTestHelper h, Terminal t) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.getInventory().clearContent();
		Carteira.pagar(p, Carteira.saldo(p));
		Viagem.bilhete(p, Bilhete.NENHUM);
		p.snapTo(t.plataforma(0).getBottomCenter());
		return p;
	}

	private static void remover(ServerPlayer p) {
		if (p.level().getServer().getPlayerList().getPlayers().contains(p))
			p.level().getServer().getPlayerList().remove(p);
	}

	private static List<ChunkPos> area(ServerLevel l, Terminal t) {
		Vec3 p = t.parada();
		return AreaTeste.carregar(l, (int) p.x - 48, (int) p.z - 48, (int) p.x + 48, (int) p.z + 48);
	}

	// ================================================================ Testes

	/** Em centenas de plantas: há sempre rodoviária, e o trajeto do ônibus é contínuo e não passa por cima da plataforma. */
	private static void plantas(GameTestHelper h) {
		for (int q : new int[]{Urbanismo.CIDADE, Urbanismo.METROPOLE})
			for (int s = 0; s < 150; s++) {
				Terminal t = Terminal.de(new Malha.Cidade(7000 + s, q, 8, 8, q, "Teste", s * 7919L), 64);
				h.assertTrue(t != null, "cidade sem rodoviária: semente " + s + ", " + q + " quarteirões");
				for (Vec3[] v : new Vec3[][]{t.chegada, t.saida})
					for (int k = 1; k < v.length; k++) {
						double d = v[k].distanceTo(v[k - 1]);
						h.assertTrue(d > 0.3 && d < 1.9, "salto no trajeto: " + d);
						for (int n = 0; n < 4; n++)
							h.assertTrue(v[k].distanceTo(Vec3.atBottomCenterOf(t.plataforma(n))) > 1.5, "o ônibus passa sobre a plataforma");
					}
				h.assertTrue(t.chegada[t.chegada.length - 1].distanceTo(t.saida[0]) < 0.01, "chegada e saída se emendam");
			}
		Terminal.esquecer();
		h.succeed();
	}

	private static void passagem(GameTestHelper h) {
		BlockPos o = h.absolutePos(new BlockPos(2, 1, 2));
		Terminal a = terminal(o, "Cidade A"), b = terminal(o.offset(1600, 0, 0), "Cidade B"), c = terminal(o.offset(0, 0, 4000), "Cidade C");
		ServerPlayer p = jogador(h, a);
		try {
			Carteira.guardar(p, 100);
			int vb = Viagem.preco(Viagem.distancia(a.cidade, b.cidade)), vc = Viagem.preco(Viagem.distancia(a.cidade, c.cidade));
			h.assertTrue(vb >= 5 && vc > vb, "mais longe custa mais: " + vb + " e " + vc);
			h.assertTrue(Viagem.comprar(p, a, b.cidade.rx(), b.cidade.rz(), b.cidade).isEmpty() && Carteira.saldo(p) == 100 - vb, "pagou uma vez");
			Viagem.comprar(p, a, b.cidade.rx(), b.cidade.rz(), b.cidade);
			h.assertTrue(Carteira.saldo(p) == 100 - vb, "clicar de novo não cobra");
			Viagem.comprar(p, a, c.cidade.rx(), c.cidade.rz(), c.cidade);
			h.assertTrue(Carteira.saldo(p) == 100 - vc && Viagem.bilhete(p).nome().equals("Cidade C"), "trocar devolve a passagem anterior");
			Viagem.bilhete(p, Bilhete.NENHUM);
			Carteira.pagar(p, Carteira.saldo(p));
			h.assertTrue(Viagem.comprar(p, a, b.cidade.rx(), b.cidade.rz(), b.cidade).isEmpty() && Viagem.bilhete(p).vale() && Viagem.bilhete(p).pago() == 0, "sem dinheiro viaja de graça");
			Viagem.comprar(p, a, c.cidade.rx(), c.cidade.rz(), c.cidade);
			h.assertTrue(Carteira.saldo(p) == 0, "trocar a gratuidade não dá dinheiro");
			Viagem.bilhete(p, Bilhete.NENHUM);
			Viagem.suspender(h.getLevel(), a.cidade.rx(), a.cidade.rz(), Viagem.Servico.ONIBUS, 200, "Obras.");
			h.assertTrue(Viagem.comprar(p, a, b.cidade.rx(), b.cidade.rz(), b.cidade).equals("Obras.") && !Viagem.bilhete(p).vale(), "suspenso não vende");
			Viagem.retomar(a.cidade.rx(), a.cidade.rz(), Viagem.Servico.ONIBUS);
			h.assertTrue(Viagem.comprar(p, a, b.cidade.rx(), b.cidade.rz(), b.cidade).isEmpty(), "voltou a vender");
			h.assertTrue(Viagem.rumo(100, 0).equals("leste") && Viagem.rumo(0, -100).equals("norte") && Viagem.rumo(-100, 100).equals("sudoeste") && Viagem.rumo(0, 100).equals("sul"), "pontos cardeais");
		} finally {
			remover(p);
		}
		h.succeed();
	}

	/** Dois jogadores no mesmo ônibus, um com um lobo e bagagem: chegam em segurança ao terminal longe, com tudo. */
	private static void ida(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		BlockPos o = h.absolutePos(new BlockPos(2, 1, 2));
		Terminal a = terminal(o, "Cidade A"), b = terminal(o.offset(0, 0, -3000), "Cidade B");
		List<ChunkPos> chunks = area(l, a);
		ServerPlayer p = jogador(h, a), q = jogador(h, a);
		p.getInventory().add(new ItemStack(Items.DIAMOND, 7));
		Wolf w = EntityType.WOLF.create(l, EntitySpawnReason.COMMAND);
		w.snapTo(p.position());
		w.tame(p);
		l.addFreshEntity(w);
		Viagem.comprar(p, a, b.cidade.rx(), b.cidade.rz(), b.cidade);
		Viagem.comprar(q, a, b.cidade.rx(), b.cidade.rz(), b.cidade);
		RodoviarioEntity bus = new RodoviarioEntity(RegistroViagem.RODOVIARIO.get(), l);
		bus.preparar(a, l.getGameTime() + 5, true);
		l.addFreshEntity(bus);
		Runnable limpa = () -> {
			remover(p);
			remover(q);
			w.discard();
			bus.discard();
			l.getEntitiesOfClass(RodoviarioEntity.class, new net.minecraft.world.phys.AABB(BlockPos.containing(b.parada())).inflate(60)).forEach(RodoviarioEntity::discard);
			AreaTeste.soltar(l, chunks);
		};
		boolean[] fim = {false};
		h.assertTrue(bus.embarcar(p) && bus.embarcar(q) && p.getVehicle() == bus && q.getVehicle() == bus, "os dois embarcaram");
		h.onEachTick(() -> {
			if (fim[0])
				return;
			try {
				if (l.getGameTime() % 40 == 0) {
					Viagem.pular(p);
					Viagem.pular(q);
				}
				if (Viagem.viajando(p) || Viagem.viajando(q)) {
					p.hurtServer(l, l.damageSources().generic(), 3);
					h.assertTrue(p.getHealth() == p.getMaxHealth(), "ninguém se fere na viagem");
					return;
				}
				fim[0] = true;
				h.assertTrue(b.distancia(p.getX(), p.getZ()) < 20 && b.distancia(q.getX(), q.getZ()) < 20, "chegaram à outra rodoviária: " + p.position());
				h.assertTrue(p.getInventory().countItem(Items.DIAMOND) == 7, "a bagagem veio");
				h.assertTrue(b.distancia(w.getX(), w.getZ()) < 24 || l.getEntity(w.getUUID()) instanceof Wolf z && b.distancia(z.getX(), z.getZ()) < 24, "o bicho veio junto");
				h.assertTrue(!Viagem.bilhete(p).vale(), "a passagem foi usada");
				l.getEntitiesOfClass(Wolf.class, p.getBoundingBox().inflate(20)).forEach(Wolf::discard);
				limpa.run();
				h.succeed();
			} catch (RuntimeException e) {
				fim[0] = true;
				limpa.run();
				throw e;
			}
		});
	}

	/** Sair do mundo a bordo, na cena e depois da chegada; e voltar depois de o jogo fechar à força. */
	private static void sair(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		BlockPos o = h.absolutePos(new BlockPos(2, 1, 2));
		Terminal a = terminal(o, "Cidade A"), b = terminal(o.offset(0, 0, 60), "Cidade B");
		List<ChunkPos> chunks = area(l, a);
		RodoviarioEntity bus = new RodoviarioEntity(RegistroViagem.RODOVIARIO.get(), l);
		bus.preparar(a, l.getGameTime() + 5000, true);
		l.addFreshEntity(bus);
		List<ServerPlayer> todos = new ArrayList<>();
		try {
			for (int caso = 0; caso < 3; caso++) {
				ServerPlayer p = jogador(h, a);
				todos.add(p);
				p.getInventory().add(new ItemStack(Items.EMERALD, 5));
				Viagem.comprar(p, a, b.cidade.rx(), b.cidade.rz(), b.cidade);
				h.assertTrue(bus.embarcar(p), "embarcou");
				BlockPos volta = BlockPos.of(Viagem.bilhete(p).volta());
				if (caso == 1) { // já na estrada, longe da plataforma
					Viagem.pegarEstrada(p, a);
					p.stopRiding();
					p.snapTo(a.saida[a.saida.length - 1]);
				}
				if (caso == 2) { // o jogo fechou à força: o jogador volta com o bilhete aberto e sem ninguém na memória
					Bilhete aberto = Viagem.bilhete(p);
					p.stopRiding();
					Viagem.guardar(p);
					Viagem.bilhete(p, aberto);
					p.snapTo(a.saida[a.saida.length - 1].add(0, 0.4, 0));
					Viagem.aoEntrar(new PlayerEvent.PlayerLoggedInEvent(p));
				} else
					remover(p);
				h.assertTrue(p.getVehicle() == null, "caso " + caso + ": em pé");
				h.assertTrue(p.blockPosition().equals(volta), "caso " + caso + ": no lugar seguro, e não em " + p.position());
				h.assertTrue(!Viagem.viajando(p) && Viagem.bilhete(p).vale(), "caso " + caso + ": a passagem continua valendo");
				h.assertTrue(p.getInventory().countItem(Items.EMERALD) == 5, "caso " + caso + ": nada se perdeu");
				if (caso != 2) { // o que ficou gravado
					var in = l.getServer().getPlayerList().loadPlayerData(p.nameAndId()).orElseThrow();
					var pos = in.getListOrEmpty("Pos");
					h.assertTrue(Math.abs(pos.getDoubleOr(0, 0) - volta.getX() - 0.5) < 0.01 && Math.abs(pos.getDoubleOr(2, 0) - volta.getZ() - 0.5) < 0.01 && !in.contains("RootVehicle"), "caso " + caso + ": gravado no lugar seguro");
				}
			}
		} finally {
			todos.forEach(TestesViagem::remover);
			bus.discard();
			AreaTeste.soltar(l, chunks);
		}
		h.succeed();
	}

	/** Chega, encosta, espera a hora, sai e desaparece na rua, sem nunca saltar. */
	private static void onibus(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		Terminal a = terminal(h.absolutePos(new BlockPos(2, 1, 2)), "Cidade A");
		List<ChunkPos> chunks = area(l, a);
		RodoviarioEntity bus = new RodoviarioEntity(RegistroViagem.RODOVIARIO.get(), l);
		bus.preparar(a, l.getGameTime() + 420, false);
		l.addFreshEntity(bus);
		Vec3[] antes = {bus.position()};
		boolean[] parou = {false}, fim = {false};
		h.onEachTick(() -> {
			if (fim[0])
				return;
			try {
				h.assertTrue(bus.position().distanceTo(antes[0]) < 0.6, "salto de " + bus.position().distanceTo(antes[0]));
				antes[0] = bus.position();
				parou[0] |= bus.fase() == RodoviarioEntity.Fase.PARADO && bus.position().distanceTo(a.parada()) < 1;
				if (bus.isRemoved()) {
					fim[0] = true;
					AreaTeste.soltar(l, chunks);
					h.assertTrue(parou[0], "encostou na plataforma");
					h.succeed();
				}
			} catch (RuntimeException e) {
				fim[0] = true;
				bus.discard();
				AreaTeste.soltar(l, chunks);
				throw e;
			}
		});
	}

	private static void conversas(GameTestHelper h) {
		for (int s = 0; s < 60; s++)
			percorrer(h, Papos.com(net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa.de(s * 77L), "Bom Recomeço", s), 0);
		h.succeed();
	}

	private static void percorrer(GameTestHelper h, Papos.Fala f, int nivel) {
		h.assertTrue(!f.texto().isBlank() && f.texto().length() < 190 && f.texto().indexOf('{') < 0 && f.texto().indexOf('|') < 0 && nivel < 4, "fala estranha: " + f.texto());
		for (Papos.Resposta r : f.respostas()) {
			h.assertTrue(r.texto().length() < 48, "resposta longa: " + r.texto());
			percorrer(h, r.depois(), nivel + 1);
		}
	}
}
