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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
		TESTES.put("viagem_metro_planta", TestesViagem::metroPlanta);
		TESTES.put("viagem_ruas_reservadas", TestesViagem::ruasReservadas);
		TESTES.put("viagem_metro_obra", TestesViagem::metroObra);
		TESTES.put("viagem_metro_de_uma_a_outra", TestesViagem::metroViagem);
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
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 1400, 0, true))));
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
					Thread.sleep(12); // o servidor de teste corre sem limite; o destino nasce em segundo plano e precisa de tempo de verdade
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
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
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

	// ================================================================ Metrô

	/** Em muitas plantas: estações em ruas diferentes, escada com degrau e altura livre em todo o caminho, caixa fechada e só embaixo da rua. */
	/** A rua de cada estação e as da rodoviária são reconhecidas dos dois lados, e sobra rua para as obras. */
	private static void ruasReservadas(GameTestHelper h) {
		for (int s = 0; s < 20; s++) {
			Malha.Cidade c = new Malha.Cidade(7000 + s, 6, 8, 8, Urbanismo.CIDADE, "Teste", s * 7919L);
			Urbanismo u = Urbanismo.de(c);
			for (List<Estacao> l : Metro.planta(c, 65)) {
				net.minecraft.world.phys.Vec3 p = l.getFirst().ponto(Estacao.MEIO, 0, 8);
				int ruas = 0;
				for (int i = 0; i <= u.n; i++)
					for (int j = 0; j <= u.n; j++)
						for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL)
							ruas += Ligacoes.naRua(u, i, j, d, p) ? 1 : 0;
				h.assertTrue(ruas == 2, "a estação deveria estar numa rua só, vista das duas pontas: " + ruas);
			}
			int onibus = 0;
			for (int i = 0; i <= u.n; i++)
				for (int j = 0; j <= u.n; j++)
					for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL)
						onibus += Ligacoes.passa(Terminal.de(c, 65), u, i, j, d) ? 1 : 0;
			h.assertTrue(onibus >= 2 && onibus <= 8, "ruas da rodoviária: " + onibus);
		}
		h.succeed();
	}

	private static void metroPlanta(GameTestHelper h) {
		for (int q : new int[]{Urbanismo.CIDADE, Urbanismo.METROPOLE})
			for (int s = 0; s < 60; s++) {
				Malha.Cidade c = new Malha.Cidade(7000 + s, q, 8, 8, q, "Teste", s * 7919L);
				List<List<Estacao>> linha = Metro.planta(c, 65);
				h.assertTrue(linha.size() >= (q == Urbanismo.CIDADE ? 2 : 4), "poucas estações: " + linha.size() + " na semente " + s);
				Set<BlockPos> meios = new HashSet<>();
				for (List<Estacao> l : linha)
					for (Estacao e : l) {
						h.assertTrue(meios.add(e.plataforma(0)), "dois lugares iguais na mesma cidade");
						for (Vec3[] v : new Vec3[][]{Terminal.de(c, 65).chegada, Terminal.de(c, 65).saida})
							for (Vec3 p : v)
								for (int n = 0; n < 2; n++)
									h.assertTrue(p.distanceTo(e.bloco(n == 0 ? 8 : 40, 5, 8).getBottomCenter()) > 3.5, "entrada do metrô na faixa do ônibus, semente " + s);
					}
				if (s % 20 == 0)
					for (Estacao e : new Estacao[]{linha.get(0).getFirst(), linha.get(1).getFirst()})
						conferir(h, c, e);
			}
		h.succeed();
	}

	private static void conferir(GameTestHelper h, Malha.Cidade c, Estacao e) {
		Urbanismo u = Urbanismo.de(c);
		Map<BlockPos, BlockState> m = new HashMap<>();
		for (Estacao.Obra o : e.obras()) {
			m.put(o.pos(), o.estado());
			byte t = u.chao(u.u(o.pos().getX()), u.v(o.pos().getZ()));
			h.assertTrue(t != Urbanismo.LOTE && t != Urbanismo.FORA, "a obra sai da rua em " + o.pos());
		}
		for (int n = 0; n < 2; n++)
			for (int k = 0; k < 8; k++)
				for (int a = 4; a <= 5; a++) {
					BlockPos p = e.bloco(n == 0 ? 6 + k : 42 - k, a, 7 - k);
					h.assertTrue(m.get(p).getBlock() instanceof net.minecraft.world.level.block.StairBlock, "falta o degrau " + k);
					for (int g = 1; g <= 3 && 7 - k + g <= 7; g++)
						h.assertTrue(m.containsKey(p.above(g)) && m.get(p.above(g)).isAir(), "sem altura no degrau " + k);
				}
		// Nenhum vão da caixa encosta em lugar que a obra não controla, a não ser a calçada, conferida antes de cavar.
		m.forEach((p, s) -> {
			if (s.isAir())
				for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values())
					h.assertTrue(m.containsKey(p.relative(d)) || p.relative(d).getY() - e.y >= 7, "buraco na casca em " + p.relative(d));
		});
	}

	/** Terreno de pedra suspenso, com a rua em cima, só para a obra. */
	private static Estacao canteiro(GameTestHelper h, int altura) {
		BlockPos o = h.absolutePos(new BlockPos(0, 1, 0));
		Malha.Cidade c = new Malha.Cidade(proxima++, 0, o.getX(), o.getZ(), Urbanismo.CIDADE, "Cidade", 5);
		Estacao e = new Estacao(c, Urbanismo.de(c), 0, "Teste", true, 3, 3, altura);
		for (int ao = -2; ao <= 50; ao++)
			for (int a = -8; a <= 8; a++)
				for (int r = -5; r <= 7; r++)
					h.getLevel().setBlock(e.bloco(ao, a, r), Blocks.STONE.defaultBlockState(), 2);
		return e;
	}

	private static void demolir(GameTestHelper h, Estacao e) {
		for (int ao = -2; ao <= 50; ao++)
			for (int a = -8; a <= 8; a++)
				for (int r = -5; r <= 10; r++)
					h.getLevel().setBlock(e.bloco(ao, a, r), Blocks.AIR.defaultBlockState(), 2 | 16 | 32);
	}

	/** Baú, bloco de jogador, água e porão impedem a obra; o que aparece durante a obra é respeitado; ela continua de onde parou. */
	private static void metroObra(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		BlockPos o = h.absolutePos(BlockPos.ZERO);
		List<ChunkPos> chunks = AreaTeste.carregar(l, o.getX() - 32, o.getZ() - 32, o.getX() + 32, o.getZ() + 80);
		Estacao e = canteiro(h, 120);
		try {
			h.assertTrue(e.impedimento(l).isEmpty(), "rocha limpa serve: " + e.impedimento(l));
			BlockPos b = e.bloco(20, 2, 1);
			for (BlockState s : new BlockState[]{Blocks.CHEST.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), Blocks.WATER.defaultBlockState(), Blocks.LAVA.defaultBlockState(), Blocks.TORCH.defaultBlockState()}) {
				l.setBlock(b, s, 2 | 16);
				h.assertTrue(!e.impedimento(l).isEmpty(), "não pode passar por cima de " + s);
				l.setBlock(b, Blocks.STONE.defaultBlockState(), 2 | 16 | 32);
			}
			ProtecaoCidade.marcar(l, b);
			h.assertTrue(!e.impedimento(l).isEmpty(), "pedra posta por jogador conta");
			ProtecaoCidade.esquecer(l, b);
			l.setBlock(e.bloco(8, 4, 8), Blocks.OAK_FENCE.defaultBlockState(), 2);
			h.assertTrue(!e.impedimento(l).isEmpty(), "calçada ocupada");
			l.setBlock(e.bloco(8, 4, 8), Blocks.AIR.defaultBlockState(), 2);
			h.assertTrue(e.impedimento(l).isEmpty(), "limpou");
			int total = e.obras().size(), c = e.construir(l, 0, total / 3);
			h.assertTrue(c == total / 3 && l.getBlockState(e.bloco(8, 4, 7)).is(Blocks.STONE), "a rua só se abre no fim");
			// Alguém guarda um baú no caminho enquanto a obra está parada.
			BlockPos bau = e.bloco(24, 2, 0);
			l.setBlock(bau, Blocks.CHEST.defaultBlockState(), 2);
			((net.minecraft.world.level.block.entity.ChestBlockEntity) l.getBlockEntity(bau)).setItem(0, new ItemStack(Items.DIAMOND, 9));
			while (c < total)
				c = e.construir(l, c, 160);
			h.assertTrue(l.getBlockEntity(bau) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity x && x.getItem(0).getCount() == 9, "o baú ficou como estava");
			Map<BlockPos, BlockState> fim = new HashMap<>(); // bancos e placas vêm depois do ar no mesmo lugar
			for (Estacao.Obra x : e.obras())
				fim.put(x.pos(), x.estado());
			fim.remove(bau);
			fim.forEach((p, s) -> h.assertTrue(l.getBlockState(p) == s, "faltou " + s + " em " + p));
			h.assertTrue(net.mcreator.modespiritismominecraft.espiritismo.seguranca.TeleporteSeguro.seguro(l, e.plataforma(1)), "a plataforma é segura");
		} finally {
			demolir(h, e);
			AreaTeste.soltar(l, chunks);
		}
		h.succeed();
	}

	/** De uma estação a outra sem descer do trem; sair do mundo no túnel devolve à plataforma de origem, e na chegada, à nova. */
	private static void metroViagem(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		BlockPos o = h.absolutePos(BlockPos.ZERO);
		Malha.Cidade c = new Malha.Cidade(proxima++, 1, o.getX(), o.getZ() + 6000, Urbanismo.CIDADE, "Cidade", 5);
		List<List<Estacao>> linha = Metro.planta(c, 120);
		List<ChunkPos> chunks = new ArrayList<>();
		Metro.Viva[] v = new Metro.Viva[2];
		for (int k = 0; k < 2; k++) {
			Estacao e = linha.get(k).getFirst();
			BlockPos m = e.plataforma(0);
			chunks.addAll(AreaTeste.carregar(l, m.getX() - 60, m.getZ() - 60, m.getX() + 60, m.getZ() + 60));
			e.construir(l, 0, 1 << 20);
			v[k] = Metro.viva(l, c, 120, k);
			v[k].cursor = Integer.MAX_VALUE;
		}
		for (int k = 2; k < linha.size(); k++)
			Metro.viva(l, c, 120, k).cursor = -2;
		Estacao a = v[0].est(), b = v[1].est();
		List<ServerPlayer> gente = new ArrayList<>();
		for (int k = 0; k < 3; k++) {
			ServerPlayer p = h.makeMockServerPlayerInLevel();
			p.setGameMode(GameType.SURVIVAL);
			Carteira.pagar(p, Carteira.saldo(p));
			Viagem.bilhete(p, Bilhete.NENHUM);
			p.snapTo(a.plataforma(k).getBottomCenter());
			gente.add(p);
		}
		Carteira.guardar(gente.get(0), 10);
		TremEntity t = Metro.chamar(l, v[0]);
		boolean[] fim = {false}, dentro = {false}, tunel = {false};
		Runnable limpa = () -> {
			fim[0] = true;
			gente.forEach(TestesViagem::remover);
			if (t != null)
				t.discard();
			for (Metro.Viva x : v) {
				for (Estacao.Obra q : x.est().obras())
					l.setBlock(q.pos(), Blocks.AIR.defaultBlockState(), 2 | 16 | 32);
				x.gente.keySet().forEach(net.minecraft.world.entity.Entity::discard);
			}
			AreaTeste.soltar(l, chunks);
		};
		h.onEachTick(() -> {
			if (fim[0])
				return;
			try {
				h.assertTrue(t != null && !t.isRemoved(), "o trem existe");
				if (!dentro[0]) {
					h.assertTrue(t.parado() || !t.embarcar(gente.get(0)), "não se entra em movimento");
					if (t.parado()) {
						for (ServerPlayer p : gente)
							h.assertTrue(t.embarcar(p), "embarcou");
						h.assertTrue(Carteira.saldo(gente.get(0)) == 10 - TremEntity.TARIFA && Carteira.saldo(gente.get(1)) == 0, "pagou quem tinha; os outros foram de graça");
						dentro[0] = true;
					}
					return;
				}
				if (t.fase() == TremEntity.Fase.TUNEL && !tunel[0]) {
					tunel[0] = true;
					ServerPlayer p = gente.get(1);
					remover(p);
					h.assertTrue(p.getVehicle() == null && p.position().distanceTo(a.plataforma(p.getId()).getBottomCenter()) < 0.1 && !Viagem.viajando(p), "saiu do mundo no túnel: volta à plataforma de origem, e não a " + p.position());
				}
				if (t.estacao() == b && t.parado()) {
					ServerPlayer p = gente.get(0), q = gente.get(2);
					h.assertTrue(p.getVehicle() == t && q.getVehicle() == t && p.distanceTo(t) < 12, "continuam a bordo na estação seguinte");
					remover(q);
					h.assertTrue(q.position().distanceTo(b.plataforma(q.getId()).getBottomCenter()) < 0.1, "saiu do mundo na chegada: plataforma nova");
					p.stopRiding();
					h.assertTrue(p.position().distanceTo(b.plataforma(p.getId()).getBottomCenter()) < 1.5 && !Viagem.viajando(p), "desceu na plataforma: " + p.position());
					limpa.run();
					h.succeed();
				}
			} catch (RuntimeException x) {
				limpa.run();
				throw x;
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
