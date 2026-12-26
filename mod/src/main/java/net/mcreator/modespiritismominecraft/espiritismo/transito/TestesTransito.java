package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

/** GameTests do trânsito, com ruas falsas ({@link Reta} e {@link Cruz}); cada teste tem a sua área, longe das outras. */
@EventBusSubscriber
public final class TestesTransito {
	private static final Map<String, BiConsumer<GameTestHelper, Pista>> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("transito_carro_anda_e_para", TestesTransito::andaEPara);
		TESTES.put("transito_carro_curva_e_re", TestesTransito::curvaERe);
		TESTES.put("transito_carro_degrau_e_parede", TestesTransito::degrauEParede);
		TESTES.put("transito_carro_freia_para_gente", TestesTransito::freia);
		TESTES.put("transito_carro_agua_funda", TestesTransito::agua);
		TESTES.put("transito_item_coloca_e_recolhe", TestesTransito::item);
		TESTES.put("transito_segue_e_emenda", TestesTransito::segue);
		TESTES.put("transito_para_diante_do_jogador", TestesTransito::paraJogador);
		TESTES.put("transito_fila_sem_encostar", TestesTransito::fila);
		TESTES.put("transito_cruzamento_sem_batida", TestesTransito::cruzamento);
		TESTES.put("transito_sinal_fechado", TestesTransito::sinal);
		TESTES.put("transito_batida_com_ambulancia", (h, p) -> batida(h, p, true));
		TESTES.put("transito_batida_equipe_a_pe", (h, p) -> batida(h, p, false));
		TESTES.put("transito_nunca_salvo", TestesTransito::naoSalvo);
		TESTES.put("transito_limite_e_recolhimento", TestesTransito::limite);
		TESTES.put("transito_pedestre_anda_e_responde", TestesTransito::pedestre);
	}

	private TestesTransito() {
	}

	private static Identifier id(String path) {
		return RegistroTransito.id(path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> {
				int[] n = {0};
				TESTES.forEach((nome, f) -> {
					int lugar = n[0]++;
					h.register(id(nome), g -> f.accept(g, new Pista(g, lugar)));
				});
			});
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		var ambiente = event.registerEnvironment(id("amb_transito"));
		TESTES.keySet().forEach(nome -> AreaTeste.registrar(event, id(nome),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)), new TestData<>(ambiente, Identifier.withDefaultNamespace("empty"), 3000, 0, true))));
	}

	// ================================================================ Área e ruas falsas

	/** Uma laje de 130 x 41 blocos no alto, com asfalto em |z| &lt;= 5; coordenadas locais, y = 0 em cima da laje. */
	private static final class Pista {
		final GameTestHelper h;
		final ServerLevel level;
		final BlockPos o;
		final List<ChunkPos> chunks;
		final List<Entity> coisas = new ArrayList<>();
		final List<ServerPlayer> jogadores = new ArrayList<>();
		private boolean ativa, fim;
		int ticks;

		Pista(GameTestHelper h, int n) {
			this.h = h;
			level = h.getLevel();
			BlockPos b = h.absolutePos(BlockPos.ZERO);
			o = new BlockPos((b.getX() & ~15) - 4000, 150, (b.getZ() & ~15) + 4000 + n * 256);
			chunks = AreaTeste.carregar(level, o.getX() - 32, o.getZ() - 48, o.getX() + 160, o.getZ() + 48);
			for (int x = -10; x <= 120; x++)
				for (int z = -20; z <= 20; z++)
					bloco(x, -1, z, Math.abs(z) <= 5 ? Blocks.GRAY_CONCRETE : Blocks.STONE);
		}

		void bloco(int x, int y, int z, Block b) {
			level.setBlock(o.offset(x, y, z), b.defaultBlockState(), Block.UPDATE_CLIENTS);
		}

		Vec3 em(double x, double y, double z) {
			return new Vec3(o.getX() + x, o.getY() + y, o.getZ() + z);
		}

		double x(Entity e) {
			return e.getX() - o.getX();
		}

		double z(Entity e) {
			return e.getZ() - o.getZ();
		}

		CarroEntity carro(double x, double z, float yaw) {
			CarroEntity c = RegistroTransito.CARROS.get(VarianteCarro.HATCH_AZUL).get().colocar(level, em(x, 0, z), yaw, null, ItemStack.EMPTY);
			h.assertTrue(c != null, "o carro não coube na pista");
			coisas.add(c);
			return c;
		}

		/** Motorista de teste: o servidor calcula o movimento no lugar do cliente. */
		Player motorista(CarroEntity c) {
			Player p = h.makeMockPlayer(GameType.SURVIVAL);
			p.setPos(c.position().add(0, 0, 3));
			h.assertTrue(c.interact(p, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction() && p.getVehicle() == c, "clicar no carro não fez entrar");
			h.assertTrue(c.getControllingPassenger() == p, "quem entrou primeiro não dirige");
			return p;
		}

		ServerPlayer jogador(double x, double z) {
			ServerPlayer p = h.makeMockServerPlayerInLevel();
			p.teleportTo(level, em(x, 0, z).x, em(x, 0, z).y, em(x, 0, z).z, Set.of(), 0F, 0F, true);
			jogadores.add(p);
			return p;
		}

		/** Repete a cada tick, com a área ativa, até devolver true; limpa tudo no fim, dê certo ou não. */
		void aCadaTick(BooleanSupplier passo) {
			h.onEachTick(() -> {
				if (fim)
					return;
				try {
					ativa = ativa || chunks.stream().allMatch(c -> level.isPositionEntityTicking(c.getMiddleBlockPosition(o.getY())));
					if (!ativa) {
						java.util.concurrent.locks.LockSupport.parkNanos(20_000_000L);
						return;
					}
					ticks++;
					if (passo.getAsBoolean()) {
						encerrar();
						h.succeed();
					}
				} catch (RuntimeException e) {
					encerrar();
					throw e;
				}
			});
		}

		void encerrar() {
			if (fim)
				return;
			fim = true;
			coisas.forEach(Entity::discard);
			jogadores.forEach(p -> level.getServer().getPlayerList().remove(p));
			for (int x = -10; x <= 120; x++)
				for (int z = -20; z <= 20; z++)
					for (int y = -5; y <= 4; y++)
						if (!level.getBlockState(o.offset(x, y, z)).isAir())
							bloco(x, y, z, Blocks.AIR);
			AreaTeste.soltar(level, chunks);
		}

		void certo(boolean ok, String oque) {
			h.assertTrue(ok, oque + " (tick " + ticks + ")");
		}
	}

	private static Trecho reta(Pista p, String id, double x0, double z0, double dx, double dz, int n, double v, boolean cruz) {
		Vec3[] l = new Vec3[n + 1];
		for (int i = 0; i <= n; i++)
			l[i] = p.em(x0 + dx * i, 0, z0 + dz * i);
		return new Trecho(id, l, v, cruz);
	}

	/** Rua reta em +x com nove trechos de 12 blocos; a calçada corre ao lado, com uma faixa de travessia no 3º trecho. */
	private record Reta(Pista p) implements Vias {
		static final int N = 9;

		Trecho t(int i, boolean calcada) {
			return reta(p, (calcada ? "c" : "r") + i, i * 12, calcada ? 7.5 : 2.5, 1, 0, 12, calcada ? 0.11 : 0.4, calcada && i == 2);
		}

		@Override
		public Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada) {
			for (int k = 0; k < 20; k++) {
				Trecho t = t(r.nextInt(N - 2), calcada);
				double d = Pessoas.plano(t.pontos()[0], perto);
				if (d >= min && d <= max)
					return t;
			}
			return null;
		}

		@Override
		public Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada) {
			int i = Integer.parseInt(t.id().substring(1)) + 1;
			return i < N ? t(i, calcada) : null;
		}
	}

	/** Duas ruas de mão única que se cruzam: "a" em +x e "b" em +z, com o cruzamento em x 40..50. */
	private record Cruz(Pista p) implements Vias {
		Trecho t(String id) {
			return switch (id) {
				case "a0" -> reta(p, id, 10, 0, 1, 0, 30, 0.4, false);
				case "a1" -> reta(p, id, 40, 0, 1, 0, 10, 0.3, true);
				case "a2" -> reta(p, id, 50, 0, 1, 0, 40, 0.4, false);
				case "b0" -> reta(p, id, 45, -19, 0, 1, 14, 0.4, false);
				case "b1" -> reta(p, id, 45, -5, 0, 1, 10, 0.3, true);
				case "b2" -> reta(p, id, 45, 5, 0, 1, 14, 0.4, false);
				default -> null;
			};
		}

		@Override
		public Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada) {
			return null;
		}

		@Override
		public Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada) {
			return t(t.id().substring(0, 1) + (t.id().charAt(1) - '0' + 1));
		}
	}

	// ================================================================ Carro do jogador

	private static void andaEPara(GameTestHelper h, Pista p) {
		CarroEntity c = p.carro(0, 0, -90F);
		float[] max = {0};
		boolean[] freando = {false};
		double[] antes = {0};
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				p.motorista(c);
				c.dirigir(true, false, false, false);
			}
			max[0] = Math.max(max[0], c.velocidade());
			if (p.ticks > 2 && !freando[0])
				p.certo(p.x(c) >= antes[0] - 1e-6, "o carro voltou para trás");
			antes[0] = p.x(c);
			if (!freando[0] && p.x(c) > 70) {
				p.certo(max[0] > 0.8F && max[0] <= CarroEntity.MAX_ASFALTO + 0.01F, "velocidade no asfalto: " + max[0]);
				p.certo(Math.abs(p.z(c)) < 0.1 && Math.abs(c.getY() - p.o.getY()) < 0.05, "o carro saiu da reta ou do chão: " + c.position().subtract(p.em(0, 0, 0)));
				freando[0] = true;
				c.dirigir(false, true, false, false);
			}
			if (freando[0] && c.velocidade() <= 0) {
				p.certo(p.x(c) < 95, "demorou demais para parar: " + p.x(c));
				Entity m = c.getFirstPassenger();
				m.stopRiding();
				p.certo(!c.isVehicle() && Pessoas.plano(m.position(), c.position()) < 3 && Math.abs(m.getY() - p.o.getY()) < 0.1, "o motorista não desceu ao lado do carro");
				return true;
			}
			p.certo(p.ticks < 400, "o carro não completou o percurso: x=" + p.x(c) + " v=" + c.velocidade());
			return false;
		});
	}

	private static void curvaERe(GameTestHelper h, Pista p) {
		CarroEntity c = p.carro(20, 12, -90F); // sobre pedra, fora do asfalto
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				p.motorista(c);
				c.dirigir(true, false, false, false);
			}
			if (p.ticks == 60) {
				p.certo(Math.abs(c.velocidade() - CarroEntity.MAX_FORA) < 0.02, "velocidade fora do asfalto: " + c.velocidade());
				c.dirigir(true, false, true, false);
			}
			if (p.ticks == 75) {
				p.certo(net.minecraft.util.Mth.wrapDegrees(c.getYRot() + 90F) < -25F, "virar à esquerda não girou o carro: " + c.getYRot());
				c.dirigir(false, true, false, false);
			}
			if (p.ticks == 130) {
				p.certo(Math.abs(c.velocidade() + CarroEntity.MAX_RE) < 0.02, "a ré não funcionou: " + c.velocidade());
				return true;
			}
			return false;
		});
	}

	private static void degrauEParede(GameTestHelper h, Pista p) {
		for (int x = 25; x <= 60; x++)
			for (int z = -5; z <= 5; z++)
				p.bloco(x, 0, z, Blocks.GRAY_CONCRETE);
		for (int z = -5; z <= 5; z++)
			for (int y = 1; y <= 3; y++)
				p.bloco(50, y, z, Blocks.STONE_BRICKS);
		CarroEntity c = p.carro(5, 0, -90F);
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				p.motorista(c);
				c.dirigir(true, false, false, false);
			}
			p.certo(p.x(c) + c.modelo().meioComprimento < 50.3, "a frente do carro entrou na parede: " + p.x(c));
			if (p.ticks == 300) {
				p.certo(Math.abs(c.getY() - p.o.getY() - 1) < 0.05, "não subiu o degrau de um bloco: x=" + p.x(c) + " y=" + (c.getY() - p.o.getY()));
				p.certo(p.x(c) > 44 && Math.abs(c.velocidade()) < 0.05, "não chegou à parede ou não parou: x=" + p.x(c) + " v=" + c.velocidade());
				return true;
			}
			return false;
		});
	}

	private static void freia(GameTestHelper h, Pista p) {
		CarroEntity c = p.carro(0, 0, -90F);
		Cow vaca = EntityType.COW.create(p.level, EntitySpawnReason.COMMAND);
		vaca.setNoAi(true);
		vaca.setPos(p.em(70, 0, 0.6));
		p.level.addFreshEntity(vaca);
		p.coisas.add(vaca);
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				p.motorista(c);
				c.dirigir(true, false, false, false);
			}
			double folga = p.x(vaca) - vaca.getBbWidth() / 2 - (p.x(c) + c.modelo().meioComprimento);
			p.certo(folga > 0.2 && vaca.getHealth() == vaca.getMaxHealth(), "o carro encostou: folga " + folga);
			if (p.ticks == 260) {
				p.certo(folga < 1.5 && Math.abs(c.velocidade()) < 0.02, "não chegou perto ou não parou: folga " + folga + " v=" + c.velocidade());
				return true;
			}
			return false;
		});
	}

	private static void agua(GameTestHelper h, Pista p) {
		for (int x = 30; x <= 44; x++)
			for (int z = -6; z <= 6; z++) {
				p.bloco(x, -4, z, Blocks.STONE);
				boolean borda = x == 30 || x == 44 || Math.abs(z) == 6;
				for (int y = -3; y <= -1; y++)
					p.bloco(x, y, z, borda ? Blocks.STONE : Blocks.WATER);
			}
		CarroEntity c = p.carro(5, 0, -90F);
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				p.motorista(c);
				c.dirigir(true, false, false, false);
			}
			if (p.ticks == 300) {
				p.certo(p.x(c) > 30 && p.x(c) < 43 && c.velocidade() < 0.02, "o carro andou na água funda: x=" + p.x(c) + " v=" + c.velocidade());
				return true;
			}
			return false;
		});
	}

	private static void item(GameTestHelper h, Pista p) {
		p.aCadaTick(() -> {
			var receitas = p.level.getServer().getRecipeManager();
			for (VarianteCarro v : VarianteCarro.values()) {
				ItemStack s = new ItemStack(RegistroTransito.CARROS.get(v).get());
				h.assertTrue(receitas.byKey(ResourceKey.create(Registries.RECIPE, id("transito_" + v.id()))).isPresent(), "receita de " + v.id());
				h.assertTrue(receitas.byKey(ResourceKey.create(Registries.RECIPE, id("transito_repintar_" + v.id()))).isPresent(), "receita de pintar " + v.id());
				h.assertTrue(s.get(DataComponents.LORE).lines().size() == 3, "dica de " + v.id());
			}
			Player dono = h.makeMockPlayer(GameType.SURVIVAL), outro = h.makeMockPlayer(GameType.SURVIVAL);
			ItemStack pilha = new ItemStack(RegistroTransito.CARROS.get(VarianteCarro.TAXI).get());
			pilha.set(DataComponents.CUSTOM_NAME, Component.literal("Carro da Ana"));
			dono.setItemInHand(InteractionHand.MAIN_HAND, pilha);
			Vec3 pe = p.em(10, 0, 0);
			dono.snapTo(pe.x, pe.y, pe.z, -90F, 35F);
			pilha.use(p.level, dono, InteractionHand.MAIN_HAND);
			List<CarroEntity> l = p.level.getEntitiesOfClass(CarroEntity.class, new AABB(p.o).inflate(30));
			h.assertTrue(l.size() == 1 && dono.getMainHandItem().isEmpty(), "o item não colocou o carro: " + l.size());
			CarroEntity c = l.getFirst();
			p.coisas.add(c);
			h.assertTrue(c.variante() == VarianteCarro.TAXI && ModeloCarro.taxi(c.aparencia()), "variante errada");

			// Salvo no mundo, com variante e dono.
			h.assertTrue(c.shouldBeSaved(), "o carro do jogador precisa ser salvo");
			TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, p.level.registryAccess());
			c.saveWithoutId(out);
			CarroEntity copia = new CarroEntity(RegistroTransito.CARRO.get(), p.level);
			copia.load(TagValueInput.create(ProblemReporter.DISCARDING, p.level.registryAccess(), out.buildResult()));
			h.assertTrue(copia.variante() == VarianteCarro.TAXI && copia.position().distanceTo(c.position()) < 0.01, "o carro mudou ao salvar");

			// Quatro lugares.
			List<Player> gente = new ArrayList<>();
			for (int i = 0; i < 5; i++) {
				Player g = h.makeMockPlayer(GameType.SURVIVAL);
				gente.add(g);
				g.startRiding(c);
			}
			h.assertTrue(c.getPassengers().size() == 4 && c.getControllingPassenger() == gente.getFirst(), "lugares: " + c.getPassengers().size());

			dono.setShiftKeyDown(true);
			outro.setShiftKeyDown(true);
			c.interact(dono, InteractionHand.MAIN_HAND, Vec3.ZERO);
			h.assertTrue(!c.isRemoved(), "guardou o carro com gente dentro");
			c.ejectPassengers();
			c.interact(outro, InteractionHand.MAIN_HAND, Vec3.ZERO);
			h.assertTrue(!c.isRemoved(), "quem não é dono guardou o carro");
			copia.interact(outro, InteractionHand.MAIN_HAND, Vec3.ZERO);
			h.assertTrue(!copia.isRemoved(), "o dono não foi salvo");
			c.interact(dono, InteractionHand.MAIN_HAND, Vec3.ZERO);
			ItemStack volta = dono.getMainHandItem();
			h.assertTrue(c.isRemoved() && volta.is(RegistroTransito.CARROS.get(VarianteCarro.TAXI).get()) && volta.getHoverName().getString().equals("Carro da Ana"), "o dono não recebeu o carro: " + volta);

			// Quebra como um barco e solta o item.
			CarroEntity q = p.carro(30, 0, 0F);
			for (int i = 0; i < 3 && !q.isRemoved(); i++)
				q.hurtServer(p.level, p.level.damageSources().playerAttack(outro), 2F);
			var caidos = p.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(p.o.offset(30, 0, 0)).inflate(4));
			p.coisas.addAll(caidos);
			h.assertTrue(q.isRemoved() && caidos.size() == 1 && caidos.getFirst().getItem().is(RegistroTransito.CARROS.get(VarianteCarro.HATCH_AZUL).get()), "quebrar não soltou o item");
			return true;
		});
	}

	// ================================================================ Trânsito

	private static void segue(GameTestHelper h, Pista p) {
		Gerente g = new Gerente(new Reta(p));
		CarroTransitoEntity[] c = {null};
		Set<String> vistos = new java.util.LinkedHashSet<>();
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				c[0] = g.criarCarro(p.level, new Reta(p).t(0, false), ModeloCarro.HATCH.aparencia(0xFFFFFF, false));
				h.assertTrue(c[0] != null, "o carro da cidade não nasceu");
				p.coisas.add(c[0]);
			}
			if (c[0].isRemoved()) {
				p.certo(vistos.equals(Set.of("r0", "r1", "r2", "r3", "r4", "r5", "r6", "r7", "r8")), "trechos percorridos: " + vistos);
				return true;
			}
			vistos.add(c[0].trecho().id());
			p.certo(Math.abs(p.z(c[0]) - 2.5) < 0.01 && Math.abs(c[0].getY() - p.o.getY()) < 0.01, "saiu da faixa: z=" + p.z(c[0]));
			p.certo(Math.abs(net.minecraft.util.Mth.wrapDegrees(c[0].getYRot() + 90F)) < 1F && c[0].velocidade() <= 0.401, "giro " + c[0].getYRot() + " velocidade " + c[0].velocidade());
			p.certo(p.ticks < 600, "não chegou ao fim da rua: " + p.x(c[0]));
			return false;
		});
	}

	private static void paraJogador(GameTestHelper h, Pista p) {
		Gerente g = new Gerente(new Reta(p));
		CarroTransitoEntity[] c = {null};
		ServerPlayer[] j = {null};
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				j[0] = p.jogador(50, 2.5);
				c[0] = g.criarCarro(p.level, new Reta(p).t(0, false), ModeloCarro.SEDA.aparencia(0xFFFFFF, true));
				p.coisas.add(c[0]);
			}
			p.certo(!c[0].isRemoved(), "o carro sumiu");
			double folga = 50 - 0.3 - p.x(c[0]) - c[0].modelo().meioComprimento;
			if (p.ticks < 250)
				p.certo(folga > 0.4, "encostou no jogador: " + folga);
			if (p.ticks == 249) {
				p.certo(folga < 3 && c[0].velocidade() == 0, "não parou diante do jogador: folga " + folga + " v=" + c[0].velocidade());
				j[0].teleportTo(p.level, p.em(50, 0, 15).x, p.em(0, 0, 0).y, p.em(50, 0, 15).z, Set.of(), 0F, 0F, true);
			}
			return p.ticks > 250 && p.x(c[0]) > 60;
		});
	}

	private static void fila(GameTestHelper h, Pista p) {
		Reta rua = new Reta(p);
		Gerente g = new Gerente(rua);
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				p.jogador(80, 2.5);
				g.criarCarro(p.level, rua.t(3, false), ModeloCarro.ONIBUS.aparencia(0x3F7F8C, false));
				g.criarCarro(p.level, rua.t(1, false), ModeloCarro.HATCH.aparencia(0xFFFFFF, false));
				g.criarCarro(p.level, rua.t(0, false), ModeloCarro.SEDA.aparencia(0xFFFFFF, false));
				p.coisas.addAll(g.carros);
				h.assertTrue(g.carros.size() == 3, "a fila não nasceu: " + g.carros.size());
				h.assertTrue(g.criarCarro(p.level, rua.t(0, false), ModeloCarro.HATCH.aparencia(0, false)) == null, "nasceu um carro em cima do outro");
			}
			List<CarroTransitoEntity> l = new ArrayList<>(g.carros);
			for (int i = 1; i < 3; i++) {
				double vao = p.x(l.get(i - 1)) - p.x(l.get(i)) - l.get(i - 1).modelo().meioComprimento - l.get(i).modelo().meioComprimento;
				p.certo(vao > 0.4, "carros encostaram: vão " + vao);
			}
			if (p.ticks == 400) {
				p.certo(l.stream().allMatch(c -> c.velocidade() == 0 && !c.isRemoved()) && p.x(l.get(2)) > 50, "a fila não parou atrás do jogador: " + l.stream().map(p::x).toList());
				return true;
			}
			return false;
		});
	}

	private static void cruzamento(GameTestHelper h, Pista p) {
		Cruz ruas = new Cruz(p);
		Gerente g = new Gerente(ruas);
		boolean[] passou = {false, false};
		CarroTransitoEntity[] c = {null, null};
		p.aCadaTick(() -> {
			if (p.ticks == 1)
				c[0] = g.criarCarro(p.level, ruas.t("a0"), ModeloCarro.SEDA.aparencia(0xFFFFFF, false));
			if (p.ticks == 38)
				c[1] = g.criarCarro(p.level, ruas.t("b0"), ModeloCarro.HATCH.aparencia(0xFFFFFF, false));
			if (c[1] == null)
				return false;
			p.coisas.addAll(g.carros);
			if (!c[0].isRemoved() && !c[1].isRemoved())
				p.certo(Pessoas.plano(c[0].position(), c[1].position()) > 2.6, "os carros bateram no cruzamento");
			passou[0] |= p.x(c[0]) > 52;
			passou[1] |= p.z(c[1]) > 8;
			p.certo(p.ticks < 600, "alguém não passou do cruzamento: " + p.x(c[0]) + " / " + p.z(c[1]));
			return passou[0] && passou[1];
		});
	}

	/** No vermelho o carro espera antes da faixa, o tempo que for; no verde, segue. A ambulância com sirene não espera. */
	private static void sinal(GameTestHelper h, Pista p) {
		int[] luz = {Vias.FECHADO};
		Cruz ruas = new Cruz(p);
		Vias comSinal = new Vias() {
			@Override
			public Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada) {
				return null;
			}

			@Override
			public Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada) {
				return ruas.seguinte(l, t, r, calcada);
			}

			@Override
			public int sinal(ServerLevel l, Trecho t) {
				return t.id().endsWith("0") ? luz[0] : LIVRE;
			}
		};
		Gerente g = new Gerente(comSinal);
		CarroTransitoEntity[] c = {null, null};
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				c[0] = g.criarCarro(p.level, ruas.t("a0"), ModeloCarro.HATCH.aparencia(0xFFFFFF, false));
				p.coisas.add(c[0]);
			}
			double ponta = p.x(c[0]) + c[0].modelo().meioComprimento;
			if (p.ticks < 500)
				p.certo(!c[0].isRemoved() && ponta < 40, "furou o sinal: " + ponta);
			if (p.ticks == 499) {
				p.certo(ponta > 36 && c[0].velocidade() == 0, "parou longe da faixa: " + ponta);
				luz[0] = Vias.ABERTO;
			}
			if (p.ticks > 500 && c[1] == null && p.x(c[0]) > 60) {
				luz[0] = Vias.FECHADO;
				c[1] = g.criarCarro(p.level, ruas.t("a0"), ModeloCarro.AMBULANCIA.aparencia(0xFFFFFF, false));
				c[1].sinais(CarroTransitoEntity.SIRENE, true);
				p.coisas.add(c[1]);
			}
			p.certo(p.ticks < 1100, "alguém ficou preso no sinal");
			return c[1] != null && p.x(c[1]) > 55;
		});
	}

	/** O socorro inteiro: batida leve, ferido na calçada, equipe com a maca, internação, e os carros voltam a andar. */
	private static void batida(GameTestHelper h, Pista p, boolean comAmbulancia) {
		Reta rua = new Reta(p);
		Vias duas = new Vias() { // "r" vai em +x; "v" volta em -x, na outra faixa
			Trecho volta(int i) {
				return reta(p, "v" + i, 108 - i * 12, -2.5, -1, 0, 12, 0.4, false);
			}

			@Override
			public Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada) {
				return null;
			}

			@Override
			public Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada) {
				int i = t.id().charAt(1) - '0' + 1;
				return t.id().charAt(0) != 'v' ? rua.seguinte(l, t, r, calcada) : i < Reta.N ? volta(i) : null;
			}

			@Override
			public Trecho contraria(ServerLevel l, Trecho t) {
				return comAmbulancia ? volta(1) : null;
			}
		};
		Gerente g = new Gerente(duas);
		Batidas.Ocorrencia[] o = {null};
		Set<Batidas.Fase> fases = java.util.EnumSet.noneOf(Batidas.Fase.class);
		boolean[] veio = {false};
		double[] parou = {0};
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				p.jogador(50, 16);
				CarroTransitoEntity a = g.criarCarro(p.level, rua.t(4, false), ModeloCarro.SEDA.aparencia(0xFFFFFF, false)), b = g.criarCarro(p.level, rua.t(3, false), ModeloCarro.HATCH.aparencia(0xFFFFFF, false));
				p.coisas.addAll(List.of(a, b));
				o[0] = Batidas.comecar(p.level, g, a, b);
			}
			if (parou[0] != 0) {
				p.certo(p.ticks < 2700, "os carros não voltaram a andar");
				return o[0].b.isRemoved() || p.x(o[0].b) > parou[0] + 5;
			}
			boolean segue = Batidas.andar(o[0]);
			p.coisas.addAll(o[0].todos());
			fases.add(o[0].fase);
			p.certo(Pessoas.plano(o[0].a.position(), o[0].b.position()) > o[0].a.modelo().meioComprimento + o[0].b.modelo().meioComprimento - 0.35, "um carro entrou no outro");
			if (o[0].ambulancia != null) {
				p.coisas.add(o[0].ambulancia);
				if (o[0].ambulancia.chegou()) {
					veio[0] = true;
					p.certo(Pessoas.plano(o[0].ambulancia.position(), o[0].lugar) < 13, "a ambulância parou longe: " + Pessoas.plano(o[0].ambulancia.position(), o[0].lugar));
				}
			}
			p.certo(p.ticks < 2400, "o socorro não terminou: " + o[0].fase + " há " + o[0].t);
			if (segue)
				return false;
			if (parou[0] == 0) {
				p.certo(fases.size() == Batidas.Fase.values().length && veio[0] == comAmbulancia, "etapas: " + fases + ", ambulância " + veio[0]);
				p.certo(net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.internado(p.level, o[0].quem.id()), "quem se feriu não foi para o hospital");
				p.certo(o[0].todos().isEmpty(), "sobrou gente da cena");
				parou[0] = p.x(o[0].b);
			}
			return false;
		});
	}

	private static void naoSalvo(GameTestHelper h, Pista p) {
		Reta rua = new Reta(p);
		Gerente g = new Gerente(rua);
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				CarroTransitoEntity c = g.criarCarro(p.level, rua.t(0, false), ModeloCarro.HATCH.aparencia(0, false));
				PedestreEntity q = g.criarPedestre(p.level, rua.t(0, true));
				p.coisas.addAll(List.of(c, q));
				h.assertTrue(!c.shouldBeSaved() && !q.shouldBeSaved(), "carro ou pedestre da cidade seria salvo");
				h.assertTrue(!c.hurtServer(p.level, p.level.damageSources().generic(), 100F) && !q.hurtServer(p.level, p.level.damageSources().generic(), 100F), "aceitou dano");
				// Um que tenha vindo do disco ou de um comando se retira sozinho.
				CarroTransitoEntity solto = new CarroTransitoEntity(RegistroTransito.CARRO_TRANSITO.get(), p.level);
				solto.setPos(p.em(60, 0, 0));
				p.level.addFreshEntity(solto);
				p.coisas.add(solto);
			}
			if (p.ticks < 5)
				return false;
			p.certo(p.coisas.get(2).isRemoved() && !p.coisas.get(0).isRemoved(), "o carro sem rua ficou no mundo");
			return true;
		});
	}

	private static void limite(GameTestHelper h, Pista p) {
		Gerente g = new Gerente(new Reta(p)), semRua = new Gerente(new Cruz(p));
		Vec3 centro = p.em(0, 0, 0);
		p.aCadaTick(() -> {
			p.coisas.addAll(g.carros);
			p.coisas.addAll(g.pedestres);
			if (p.ticks <= 200) {
				g.completar(p.level, centro, 3, 5);
				g.recolher(p.level, List.of(centro));
				p.certo(g.carros.size() <= 3 && g.pedestres.size() <= 5, "passou do limite: " + g.carros.size() + " carros, " + g.pedestres.size() + " pedestres");
				return false;
			}
			p.certo(g.carros.size() >= 2 && g.pedestres.size() == 5, "a rua ficou vazia: " + g.carros.size() + " / " + g.pedestres.size());
			for (Entity e : g.carros)
				p.certo(Pessoas.plano(e.position(), centro) > 30, "nasceu perto demais");
			h.assertTrue(!semRua.completar(p.level, centro, 3, 5) && semRua.vazio(), "sem ruas não pode haver trânsito");
			g.recolher(p.level, List.of(centro.add(1000, 0, 0)));
			p.certo(g.vazio(), "longe dos jogadores, tudo deveria sumir");
			return true;
		});
	}

	private static void pedestre(GameTestHelper h, Pista p) {
		Reta rua = new Reta(p);
		Gerente g = new Gerente(rua);
		PedestreEntity[] q = {null};
		double[] parou = {0};
		p.aCadaTick(() -> {
			if (p.ticks == 1) {
				q[0] = g.criarPedestre(p.level, rua.t(0, true));
				p.coisas.add(q[0]);
				h.assertTrue(!q[0].visual().isEmpty(), "pedestre sem aparência");
			}
			p.certo(!q[0].isRemoved() && Math.abs(p.z(q[0]) - 7.5) < 1.3 && Math.abs(q[0].getY() - p.o.getY()) < 0.01, "saiu da calçada: " + p.z(q[0]));
			if (p.ticks == 60) {
				p.certo(p.x(q[0]) > 3, "não andou: " + p.x(q[0]));
				Player alguem = h.makeMockPlayer(GameType.SURVIVAL);
				alguem.setPos(q[0].position().add(0, 0, 2));
				h.assertTrue(q[0].interact(alguem, InteractionHand.MAIN_HAND, Vec3.ZERO).consumesAction(), "não respondeu");
				parou[0] = p.x(q[0]);
			}
			if (p.ticks == 100)
				p.certo(p.x(q[0]) == parou[0] && Math.abs(net.minecraft.util.Mth.wrapDegrees(q[0].getYRot())) < 1F, "não parou para conversar");
			return p.x(q[0]) > 50; // passou da travessia (trecho 2)
		});
	}
}
