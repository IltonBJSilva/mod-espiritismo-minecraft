package net.mcreator.modespiritismominecraft.espiritismo.colonia.teste;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Aerobus;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AerobusEntity;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Cidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.FrotaAerobus;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Lote;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.PassageirosAerobus;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.PlanoColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.PontoAerobusEntity;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.RegistroColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.RotaAerobus;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.VooAerobus;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * GameTests do aeróbus que voa. Nenhum depende de coordenadas nem do número de estações: percorrem a lista de
 * {@link LayoutColonia}. Os testes "vivos" usam um ambiente cada, para rodarem um depois do outro (a frota é por nível).
 */
@EventBusSubscriber
public final class TestesAerobus {
	private record Teste(int maxTicks, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("aero_rotas_sem_colisao", new Teste(400, TestesAerobus::rotas));
		TESTES.put("aero_viagem_completa", new Teste(6000, h -> viagem(h, Modo.COMPLETA)));
		TESTES.put("aero_pedir_para_descer", new Teste(6000, h -> viagem(h, Modo.PEDIR_DESCIDA)));
		TESTES.put("aero_sair_do_jogo_em_voo", new Teste(6000, h -> viagem(h, Modo.SAIR_DO_JOGO)));
		TESTES.put("aero_carro_some_em_voo", new Teste(6000, h -> viagem(h, Modo.CARRO_SOME)));
		TESTES.put("aero_moradores_embarcam", new Teste(6000, TestesAerobus::moradores));
		TESTES.put("aero_limite_sem_duplicar", new Teste(400, TestesAerobus::limite));
		TESTES.put("aero_cenario_antigo_sai", new Teste(60, TestesAerobus::cenarioAntigo));
	}

	private TestesAerobus() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((nome, t) -> h.register(id(nome), t.funcao())));
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		TESTES.forEach((nome, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(event.registerEnvironment(id("amb_" + nome)), Identifier.withDefaultNamespace("empty"), t.maxTicks(), 0, true))));
	}

	private static Set<String> estacoes() {
		return LayoutColonia.destinosAerobus().keySet();
	}

	// ================================================================ Rotas

	/** A cidade inteira em memória e o voo simulado em cima dela: o casco não pode tocar em nenhum bloco. */
	private static void rotas(GameTestHelper helper) {
		BlockPos origem = new BlockPos(1000, 70, -2000);
		int g = origem.getY();
		Ocupacao cidade = new Ocupacao(origem);
		helper.assertTrue(cidade.blocos.sum() > 20_000, "a cidade em memória está vazia demais: " + cidade.blocos.sum());
		VooAerobus.Alturas alturas = cidade::altura;

		List<String[]> trechos = new ArrayList<>();
		for (String a : estacoes()) {
			List<String> v = FrotaAerobus.vizinhas(a);
			helper.assertTrue(!v.isEmpty() && !v.contains(a) && estacoes().containsAll(v), "paradas ligadas a " + a + ": " + v);
			if (estacoes().size() <= 20)
				v = new ArrayList<>(estacoes());
			else {
				double[] c = RotaAerobus.centro(a);
				v.add(estacoes().stream().max(Comparator.comparingDouble(e -> Math.hypot(RotaAerobus.centro(e)[0] - c[0], RotaAerobus.centro(e)[1] - c[1]))).orElseThrow());
			}
			for (String b : v)
				if (!a.equals(b))
					trechos.add(new String[]{a, b});
		}
		int maisTempo = 0;
		double maisAlto = 0, somaAltura = 0;
		long passos = 0;
		for (String[] t : trechos) {
			String nome = t[0] + " → " + t[1];
			double[][] r = RotaAerobus.entre(t[0], t[1]);
			double[] a = RotaAerobus.centro(t[0]), b = RotaAerobus.centro(t[1]);
			int n = r[0].length;
			helper.assertTrue(Math.hypot(r[0][0] - a[0], r[1][0] - a[1]) < 0.01 && Math.hypot(r[0][n - 1] - b[0], r[1][n - 1] - b[1]) < 0.01, "a rota não liga as estações: " + nome);
			VooAerobus v = new VooAerobus(r, origem.getX(), origem.getZ(), g, 90F);
			int ticks = 0;
			double px = v.x(), pz = v.z(), py = v.y();
			while (v.fase() != VooAerobus.Fase.PARADO) {
				v.passo(alturas);
				helper.assertTrue(++ticks < 400 + n * 6, "viagem sem fim: " + nome + " em " + v.fase());
				helper.assertTrue(Math.hypot(v.x() - px, v.z() - pz) <= VooAerobus.V_LONGA + 0.1 && Math.abs(v.y() - py) <= 1.01, "salto brusco: " + nome);
				px = v.x();
				pz = v.z();
				py = v.y();
				BlockPos bate = batida(v.x(), v.y(), v.z(), v.yaw(), cidade);
				helper.assertTrue(bate == null, "o aeróbus bate em " + (bate == null ? "" : bate.subtract(origem).toShortString()) + ": " + nome + " (" + v.fase() + ", ponto " + v.indice() + "/" + n + ")");
				maisAlto = Math.max(maisAlto, v.y() - g);
				if (v.fase() == VooAerobus.Fase.PERCURSO) {
					somaAltura += v.y() - g;
					passos++;
				}
			}
			helper.assertTrue(Math.hypot(v.relX() - b[0], v.relZ() - b[1]) < 0.01 && Math.abs(v.y() - g - VooAerobus.ALTURA_PARADO) < 0.01, "não parou na estação: " + nome);
			helper.assertTrue(Math.abs(Math.abs(v.yaw()) - 90F) < 0.1F, "parou torto: " + nome);
			maisTempo = Math.max(maisTempo, ticks);
		}
		ModEspiritismoMinecraftMod.LOGGER.info("[Aerobus][teste] {} trechos entre {} estações; viagem mais longa {} s; altura média {} e máxima {} blocos", trechos.size(), estacoes().size(),
				maisTempo / 20, Math.round(somaAltura / passos * 10) / 10.0, Math.round(maisAlto * 10) / 10.0);
		helper.succeed();
	}

	/** Todos os blocos da cidade acima do chão, três longs por coluna (a cidade v4 tem milhões de blocos). */
	private static final class Ocupacao {
		private static final int R = LayoutColonia.R_MARGEM + 16, LADO = 2 * R;
		private final BlockPos origem;
		private final long[] bits = new long[LADO * LADO * 3];
		private final short[] topo = new short[LADO * LADO];
		final java.util.concurrent.atomic.LongAdder blocos = new java.util.concurrent.atomic.LongAdder();

		Ocupacao(BlockPos origem) {
			this.origem = origem;
			int m = LayoutColonia.R_MARGEM >> 4;
			java.util.stream.IntStream.rangeClosed(-m, m).parallel().forEach(cx -> {
				for (int cz = -m; cz <= m; cz++)
					if (Cidade.toca(cx * 16, cz * 16))
						marcar(Cidade.quadra(cx * 16, cz * 16), cx * 16, cz * 16);
			});
		}

		private void marcar(Cidade.Quadra q, int ox, int oz) {
			for (int lx = 0; lx < 16; lx++)
				for (int lz = 0; lz < 16; lz++) {
					int k = (ox + lx + R) * LADO + oz + lz + R;
					for (int y = 1; y <= Cidade.Y1; y++)
						if (!q.ler(lx, y, lz).isAir()) {
							bits[k * 3 + (y >> 6)] |= 1L << (y & 63);
							topo[k] = (short) y;
							blocos.increment();
						}
				}
		}

		private int indice(int x, int z) {
			int dx = x - origem.getX() + R, dz = z - origem.getZ() + R;
			return dx < 0 || dz < 0 || dx >= LADO || dz >= LADO ? -1 : dx * LADO + dz;
		}

		int altura(int x, int z) {
			int k = indice(x, z);
			return origem.getY() + 1 + (k < 0 ? 0 : topo[k]);
		}

		boolean tem(BlockPos b) {
			int k = indice(b.getX(), b.getZ()), y = b.getY() - origem.getY();
			return k >= 0 && y > 0 && y <= Cidade.Y1 && (bits[k * 3 + (y >> 6)] >>> (y & 63) & 1) != 0;
		}
	}

	/** Primeiro bloco ocupado dentro do casco, ou null. */
	private static BlockPos batida(double x, double y, double z, float yaw, Ocupacao ocupado) {
		double r = Math.toRadians(yaw), fx = -Math.sin(r), fz = Math.cos(r);
		for (double c = -VooAerobus.MEIO_COMPRIMENTO; c <= VooAerobus.MEIO_COMPRIMENTO; c += 0.69)
			for (double l = -VooAerobus.MEIA_LARGURA; l <= VooAerobus.MEIA_LARGURA; l += 0.7)
				for (double h = 0.05; h < 3.2; h += 0.75) {
					BlockPos b = BlockPos.containing(x + fx * c + fz * l, y + h, z + fz * c - fx * l);
					if (ocupado.tem(b))
						return b;
				}
		return null;
	}

	// ================================================================ Cena: estações de verdade, no alto, longe de tudo

	private static final class Cena {
		final GameTestHelper helper;
		final ServerLevel level;
		final Map<String, Long> pontos;
		final List<ChunkPos> chunks = new ArrayList<>();
		ServerPlayer jogador;
		boolean fim;
		int ticks;
		boolean ativa;

		Cena(GameTestHelper helper, List<double[][]> rotas, String... estacoes) {
			this.helper = helper;
			level = helper.getLevel();
			BlockPos base = helper.absolutePos(BlockPos.ZERO);
			BlockPos origem = new BlockPos(base.getX() + 6000, base.getY() + 150, base.getZ() + 6000);
			pontos = PlanoColonia.pontos(origem);
			Set<Long> quais = new LinkedHashSet<>();
			for (double[][] r : rotas)
				for (int i = 0; i < r[0].length; i += 4)
					quais.add(ChunkPos.pack(Mth.floor(origem.getX() + r[0][i]) >> 4, Mth.floor(origem.getZ() + r[1][i]) >> 4));
			for (String e : estacoes) {
				BlockPos p = BlockPos.of(pontos.get(e));
				quais.add(ChunkPos.pack(p.getX() >> 4, p.getZ() >> 4));
			}
			for (long c : quais) {
				int x = ChunkPos.getX(c) << 4, z = ChunkPos.getZ(c) << 4;
				chunks.addAll(AreaTeste.carregar(level, x - 16, z - 16, x + 31, z + 31));
			}
			for (String e : estacoes) {
				LayoutColonia.Edificio ed = LayoutColonia.edificio(e);
				PlanoColonia.construirSolto(origem.offset(ed.cx(), 0, ed.cz()), ed, new HashSet<>()).executarTudo(level);
				helper.assertTrue(Aerobus.pronta(level, pontos, e), "estação do teste sem atril: " + e);
			}
			limparFrota();
		}

		void limparFrota() {
			FrotaAerobus.veiculos(level).forEach(AerobusEntity::discard);
			level.getEntities(RegistroColonia.PONTO_AEROBUS.get(), e -> true).forEach(PontoAerobusEntity::discard);
		}

		void jogadorEm(String estacao) {
			jogador = helper.makeMockServerPlayerInLevel();
			BlockPos p = BlockPos.of(pontos.get(estacao));
			jogador.teleportTo(level, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, Set.of(), 0F, 0F, true);
		}

		void encerrar() {
			if (fim)
				return;
			fim = true;
			if (jogador != null && level.getServer().getPlayerList().getPlayer(jogador.getUUID()) != null)
				level.getServer().getPlayerList().remove(jogador);
			limparFrota();
			AreaTeste.soltar(level, chunks);
		}

		/** Roda a cada tick até devolver true (sucesso); limpa tudo no fim, dê certo ou não. */
		void aCadaTick(java.util.function.BooleanSupplier passo) {
			helper.onEachTick(() -> {
				if (fim)
					return;
				try {
					ticks++;
					// O servidor de testes não dorme: sem isto, milhares de ticks passam antes de os chunks ficarem ativos e de
					// as rotas (calculadas em segundo plano) saírem, e o pedido de embarque vence.
					boolean esperando = chunks.stream().anyMatch(c -> !level.isPositionEntityTicking(c.getMiddleBlockPosition(level.getSeaLevel())));
					if (esperando || FrotaAerobus.veiculos(level).stream().anyMatch(v -> v.estacao() != null))
						java.util.concurrent.locks.LockSupport.parkNanos(esperando ? 50_000_000L : 3_000_000L);
					if (ticks == 5900)
						throw helper.assertionException("parado: chunks ativos=" + !esperando + ", carros=" + FrotaAerobus.veiculos(level).stream()
								.map(v -> v.estacao() + ">" + v.destino() + " " + (v.voo() == null ? "" : v.voo().fase() + " " + v.voo().indice()) + " ativo=" + level.isPositionEntityTicking(v.blockPosition())).toList()
								+ (jogador == null ? "" : ", viajando=" + FrotaAerobus.viajando(jogador) + ", a bordo=" + (jogador.getVehicle() != null)));
					// Só começa com a área ativa: a frota retira, de propósito, o carro que está onde o servidor não simula.
					ativa |= !esperando;
					if (ativa && passo.getAsBoolean()) {
						encerrar();
						helper.succeed();
					}
				} catch (RuntimeException e) {
					encerrar();
					throw e;
				}
			});
		}
	}

	/** O trecho mais curto entre duas paradas ligadas. */
	private static String[] trechoCurto() {
		String[] melhor = null;
		for (String a : estacoes())
			for (String b : FrotaAerobus.vizinhas(a))
				if (melhor == null || tamanho(a, b) < tamanho(melhor[0], melhor[1]))
					melhor = new String[]{a, b};
		return melhor;
	}

	private static int tamanho(String a, String b) {
		return RotaAerobus.entre(a, b)[0].length;
	}

	/** O trecho mais curto que passa perto de uma terceira estação, longe das duas pontas: {de, meio, para}. */
	private static String[] trechoComParada() {
		String[] melhor = null;
		int menor = Integer.MAX_VALUE;
		for (String a : estacoes()) {
			// candidatas mais próximas primeiro (na cidade grande, todas as rotas seriam muitas)
			double[] ca = RotaAerobus.centro(a);
			List<String> l = new ArrayList<>(estacoes());
			l.remove(a);
			l.sort(Comparator.comparingDouble(e -> Math.hypot(RotaAerobus.centro(e)[0] - ca[0], RotaAerobus.centro(e)[1] - ca[1])));
			for (String b : l.subList(0, Math.min(8, l.size()))) {
				double[][] r = RotaAerobus.entre(a, b);
				if (r[0].length >= menor)
					continue;
				for (String m : l) {
					if (m.equals(b))
						continue;
					double[] c = RotaAerobus.centro(m);
					for (int i = 90; i < r[0].length - 60; i++)
						if (Math.hypot(r[0][i] - c[0], r[1][i] - c[1]) < 22) {
							menor = r[0].length;
							melhor = new String[]{a, m, b};
							break;
						}
				}
			}
		}
		return melhor;
	}

	// ================================================================ Viagem do jogador

	private enum Modo {
		COMPLETA, PEDIR_DESCIDA, SAIR_DO_JOGO, CARRO_SOME
	}

	private static void viagem(GameTestHelper helper, Modo modo) {
		String[] t = modo == Modo.PEDIR_DESCIDA ? trechoComParada() : trechoCurto();
		helper.assertTrue(t != null, "nenhum trecho serve para o teste");
		String de = t[0], para = t[t.length - 1];
		Cena c = new Cena(helper, List.<double[][]>of(RotaAerobus.entre(de, para)), t);
		try {
			c.jogadorEm(de);
			ServerPlayer p = c.jogador;
			helper.assertValueEqual(FrotaAerobus.pedir(p, c.level, c.pontos, de), "Você já está nesta estação.", "mesma estação");
			String erro = FrotaAerobus.pedir(p, c.level, c.pontos, para);
			helper.assertTrue(erro == null, "pedido recusado: " + erro);
			helper.assertTrue(FrotaAerobus.pedir(p, c.level, c.pontos, para) != null, "o segundo pedido deveria ser recusado");
			boolean[] voou = {false}, agiu = {false};
			String[] fim = {para};
			Vec3[] antes = {null};
			c.aCadaTick(() -> {
				helper.assertTrue(p.isAlive() && p.getHealth() >= p.getMaxHealth(), "o jogador se machucou");
				if (p.getVehicle() instanceof AerobusEntity bus) {
					helper.assertFalse(p.isInWall(), "o jogador está dentro de um bloco");
					if (bus.voo() != null && bus.voo().fase() == VooAerobus.Fase.PERCURSO) {
						voou[0] = true;
						helper.assertTrue(p.getY() > bus.getY() && p.getY() < bus.getY() + 2 && p.distanceTo(bus) < 7, "o jogador não está no assento");
						if (!agiu[0] && bus.voo().indice() > 12) {
							agiu[0] = true;
							switch (modo) {
								case PEDIR_DESCIDA -> p.setShiftKeyDown(true);
								case CARRO_SOME -> bus.discard();
								case SAIR_DO_JOGO -> {
									c.level.getServer().getPlayerList().remove(p);
									perto(helper, p.position(), c, para);
									helper.assertTrue(p.getVehicle() == null, "saiu do jogo ainda dentro do carro");
									helper.assertFalse(FrotaAerobus.viajando(p), "a viagem deveria ter terminado");
									return true;
								}
								default -> {
								}
							}
						} else if (agiu[0] && modo == Modo.PEDIR_DESCIDA) {
							helper.assertFalse(p.isShiftKeyDown(), "Shift em voo deveria virar um pedido");
							if (antes[0] == null) {
								antes[0] = bus.position();
								fim[0] = bus.destino();
								helper.assertTrue(!fim[0].equals(para), "deveria parar antes, perto de " + t[1]);
							}
						}
					}
					return false;
				}
				if (!voou[0])
					return false;
				if (FrotaAerobus.viajando(p))
					return false; // a frota resolve no próximo tick
				perto(helper, p.position(), c, fim[0]);
				helper.assertFalse(p.isInWall(), "desceu dentro de um bloco");
				helper.assertTrue(!c.level.getBlockState(p.blockPosition().below()).isAir(), "desceu sem chão");
				helper.assertTrue(DadosNarrativa.tem(p, FrotaAerobus.MARCA_VIAGEM), "a missão não foi marcada");
				helper.assertValueEqual(DadosNarrativa.valor(p, "aerobus:destino", 0), 0L, "passagem ainda aberta");
				return true;
			});
		} catch (RuntimeException e) {
			c.encerrar();
			throw e;
		}
	}

	private static void perto(GameTestHelper helper, Vec3 onde, Cena c, String estacao) {
		double d = onde.distanceTo(Vec3.atBottomCenterOf(BlockPos.of(c.pontos.get(estacao))));
		helper.assertTrue(d < 3, "deveria estar na estação " + estacao + ", está a " + Math.round(d) + " blocos");
	}

	// ================================================================ Moradores

	private static void moradores(GameTestHelper helper) {
		for (var perfil : net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis.genericos())
			helper.assertTrue(TestesAerobus.class.getResource("/assets/" + ModEspiritismoMinecraftMod.MODID + "/textures/populacao/" + perfil.id() + ".png") != null, "morador sem skin: " + perfil.id());
		String[] t = trechoCurto();
		Cena c = new Cena(helper, List.<double[][]>of(RotaAerobus.entre(t[0], t[1]), RotaAerobus.entre(t[1], t[0])), t);
		try {
			List<BlockPos> plateia = List.of(BlockPos.of(c.pontos.get(t[0])), BlockPos.of(c.pontos.get(t[1])));
			int[] tick = {0};
			boolean[] saiu = {false};
			AerobusEntity[] carro = {null};
			PontoAerobusEntity[] parada = {null};
			String[][] dentro = {null};
			c.aCadaTick(() -> {
				if (++tick[0] < 20)
					return false; // os chunks do teste acabam de carregar
				if (tick[0] == 20) {
					carro[0] = FrotaAerobus.chamar(c.level, c.pontos, t[0]);
					helper.assertTrue(carro[0] != null && PassageirosAerobus.quantos(carro[0].passageiros()) > 0, "o carro deveria chegar com gente");
					FrotaAerobus.manter(c.level, c.pontos, plateia, 64);
					parada[0] = FrotaAerobus.ponto(c.level, c.pontos, t[0]);
					helper.assertTrue(parada[0] != null && PassageirosAerobus.quantos(parada[0].espera()) > 0, "deveria haver gente esperando");
					for (String s : parada[0].espera())
						helper.assertTrue(s.isEmpty() || PassageirosAerobus.valida(s), "aparência inválida: " + s);
					parada[0].espera(new String[]{"morador_teste_a", "", "morador_teste_b", ""});
					dentro[0] = carro[0].passageiros();
					return false;
				}
				AerobusEntity bus = carro[0];
				if (!saiu[0]) {
					if (bus.estacao() == null) {
						dentro[0] = bus.passageiros();
						return false;
					}
					List<String> agora = List.of(bus.passageiros());
					int ficaram = 0;
					for (int i = 0; i < AerobusEntity.LUGARES; i++)
						if (!dentro[0][i].isEmpty() && dentro[0][i].equals(agora.get(i)))
							ficaram++;
					helper.assertTrue(ficaram < PassageirosAerobus.quantos(dentro[0]), "ninguém desceu");
					helper.assertTrue(agora.contains("morador_teste_a") && agora.contains("morador_teste_b"), "quem esperava não subiu: " + agora);
					helper.assertFalse(List.of(parada[0].espera()).contains("morador_teste_a"), "continua no ponto quem já subiu");
					helper.assertTrue(agora.get(0).isEmpty() && agora.get(1).isEmpty(), "os primeiros assentos são dos jogadores");
					saiu[0] = true;
				}
				helper.assertFalse(bus.isRemoved(), "o carro sumiu com gente a bordo");
				// Sozinho, sem jogador a bordo, o carro segue viagem.
				return bus.estacao() == null && bus.destino() != null && bus.voo().fase() == VooAerobus.Fase.PERCURSO;
			});
		} catch (RuntimeException e) {
			c.encerrar();
			throw e;
		}
	}

	// ================================================================ Limite

	private static void limite(GameTestHelper helper) {
		String[] alvo = estacoes().stream().limit(FrotaAerobus.MAX + 3L).toArray(String[]::new);
		Cena c = new Cena(helper, List.of(), alvo);
		try {
			List<BlockPos> plateia = new ArrayList<>();
			for (String e : alvo) {
				plateia.add(BlockPos.of(c.pontos.get(e)));
				helper.assertTrue(FrotaAerobus.chamar(c.level, c.pontos, e) != null, "nenhum carro atendeu " + e);
				helper.assertTrue(FrotaAerobus.veiculos(c.level).size() <= FrotaAerobus.MAX, "carros demais ao chamar");
			}
			helper.assertValueEqual(FrotaAerobus.veiculos(c.level).size(), FrotaAerobus.MAX, "frota completa");
			AerobusEntity ultimo = FrotaAerobus.chamar(c.level, c.pontos, alvo[alvo.length - 1]);
			helper.assertTrue(FrotaAerobus.chamar(c.level, c.pontos, alvo[alvo.length - 1]) == ultimo, "chamar duas vezes deveria devolver o mesmo carro");
			for (AerobusEntity v : FrotaAerobus.veiculos(c.level))
				helper.assertFalse(v.shouldBeSaved() || v.hasExactlyOnePlayerPassenger(), "o carro não pode ser salvo");
			// Um carro sem dono (como se viesse do disco) some sozinho.
			AerobusEntity perdido = RegistroColonia.AEROBUS.get().create(c.level, EntitySpawnReason.LOAD);
			BlockPos onde = BlockPos.of(c.pontos.get(alvo[0])).above(30);
			perdido.snapTo(onde.getX(), onde.getY(), onde.getZ(), 0F, 0F);
			c.level.addFreshEntity(perdido);
			int[] n = {0};
			c.aCadaTick(() -> {
				n[0]++;
				if (n[0] < 60) {
					for (int i = 0; i < 3; i++)
						FrotaAerobus.manter(c.level, c.pontos, plateia, 64);
					int pontos = FrotaAerobus.pontosDeEspera(c.level).size();
					// A contagem da frota e as entidades que existem de fato no mundo têm de bater.
					helper.assertTrue(n[0] < 20 || c.level.getEntities(RegistroColonia.AEROBUS.get(), e -> !e.isRemoved()).size() <= FrotaAerobus.MAX
							&& c.level.getEntities(RegistroColonia.PONTO_AEROBUS.get(), e -> !e.isRemoved()).size() <= FrotaAerobus.MAX_PONTOS, "entidades demais no mundo");
					helper.assertTrue(pontos > 0 && pontos <= FrotaAerobus.MAX_PONTOS, "pontos de espera: " + pontos);
					helper.assertTrue(n[0] < 5 || FrotaAerobus.veiculos(c.level).size() <= FrotaAerobus.MAX, "carros demais");
					return false;
				}
				helper.assertTrue(perdido.isRemoved(), "o carro sem dono deveria sumir");
				// Sem jogadores, não fica nada; voltando, a frota renasce sem passar do limite.
				FrotaAerobus.manter(c.level, c.pontos, List.of(), 64);
				helper.assertTrue(FrotaAerobus.veiculos(c.level).isEmpty() && c.level.getEntities(RegistroColonia.PONTO_AEROBUS.get(), e -> !e.isRemoved()).isEmpty(), "sobrou carro sem jogador por perto");
				for (int i = 0; i < 20; i++)
					FrotaAerobus.manter(c.level, c.pontos, plateia, 64);
				helper.assertTrue(FrotaAerobus.veiculos(c.level).size() <= FrotaAerobus.MAX, "carros demais ao voltar");
				return true;
			});
		} catch (RuntimeException e) {
			c.encerrar();
			throw e;
		}
	}

	// ================================================================ Mundos antigos

	private static void cenarioAntigo(GameTestHelper helper) {
		String e = estacoes().iterator().next();
		Cena c = new Cena(helper, List.of(), e);
		try {
			BlockPos atril = Aerobus.atrilDe(BlockPos.of(c.pontos.get(e))), piso = atril.below();
			Aerobus.cenarioAntigo(piso).executarTudo(c.level);
			BlockPos alheio = piso.offset(2, 8, 3);
			c.level.setBlock(alheio, Blocks.SMOOTH_QUARTZ.defaultBlockState(), 2);
			helper.assertFalse(c.level.getBlockState(piso.above(6)).isAir(), "o cenário antigo não foi montado");
			for (int vez = 0; vez < 2; vez++) {
				Aerobus.removerCenario(c.level, atril);
				for (BlockPos p : BlockPos.betweenClosed(piso.offset(-6, 5, -1), piso.offset(6, 8, 1)))
					helper.assertTrue(c.level.getBlockState(p).isAir(), "sobrou bloco do carro antigo em " + p.subtract(piso).toShortString());
			}
			helper.assertFalse(c.level.getBlockState(alheio).isAir(), "apagou um bloco que não era do carro");
			helper.assertTrue(Aerobus.pronta(c.level, c.pontos, e), "o atril deveria continuar no lugar");
		} finally {
			c.encerrar();
		}
		helper.succeed();
	}
}
