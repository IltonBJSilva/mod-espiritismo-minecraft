package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Ruas;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.RegistroMetropole;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Trafego;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Estilo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Trecho;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests das obras e da falta de luz: o desvio, o revezamento, as etapas e, sobretudo, a cidade de volta como era. */
@EventBusSubscriber
public final class TestesObras {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("obras_desvio_emenda", TestesObras::desvio);
		TESTES.put("obras_revezamento", TestesObras::revezamento);
		TESTES.put("obras_so_na_tela", TestesObras::soNaTela);
		TESTES.put("obras_salva_e_continua", TestesObras::salva);
		TESTES.put("obras_rua_volta_como_era", TestesObras::voltaComoEra);
		TESTES.put("obras_ajudas", TestesObras::ajudas);
		TESTES.put("obras_gps_desvia", TestesObras::gps);
		TESTES.put("obras_longe_dos_pontos", TestesObras::pontos);
		TESTES.put("luz_planta_igual_ao_predio", TestesObras::planta);
		TESTES.put("luz_apaga_e_volta", TestesObras::apagaVolta);
		TESTES.put("luz_salva_e_continua", TestesObras::salvaLuz);
		TESTES.put("luz_fios", TestesObras::fios);
		TESTES.put("luz_hospital_com_gerador", TestesObras::hospital);
	}

	private TestesObras() {
	}

	@SubscribeEvent
	public static void funcoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((n, t) -> h.register(RegistroImprevistos.id(n), t)));
	}

	@SubscribeEvent
	public static void testes(RegisterGameTestsEvent event) {
		var amb = event.registerEnvironment(RegistroImprevistos.id("amb_obras"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, RegistroImprevistos.id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, RegistroImprevistos.id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 200, 0, true))));
	}

	private static Urbanismo cidade(int x, int z, int n, long semente) {
		return Urbanismo.de(new Malha.Cidade(900, 900, x, z, n, "Teste", semente));
	}

	/** Rua, desvio e resto se emendam sem salto; cada sentido fica no seu lado; e a rua volta inteira depois. */
	private static void desvio(GameTestHelper h) {
		Urbanismo u = cidade(100000, 100000, 6, 11);
		for (Direction d : Direction.Plane.HORIZONTAL) {
			int i = 3, j = 3, i2 = i + d.getStepX(), j2 = j + d.getStepZ();
			Trecho antes = Trafego.trechoDeRua(u, 64, i, j, d);
			Interdicoes.por(u, i, j, d, false);
			try {
				for (int s = 0; s < 2; s++) {
					Trecho a = s == 0 ? Trafego.trechoDeRua(u, 64, i, j, d) : Trafego.trechoDeRua(u, 64, i2, j2, d.getOpposite()), b = Trafego.continuar(u, a), c = Trafego.continuar(u, b);
					h.assertTrue(b.cruzamento() && !c.cruzamento() && Trafego.continuar(u, c) == null, "rua, desvio e resto");
					Trecho antigo = null;
					for (Trecho t : List.of(a, b, c)) {
						if (antigo != null)
							h.assertTrue(antigo.pontos()[antigo.pontos().length - 1].distanceTo(t.pontos()[0]) < 0.05, "emenda");
						for (int k = 1; k < t.pontos().length; k++)
							h.assertTrue(t.pontos()[k].distanceTo(t.pontos()[k - 1]) < 1.5, "salto");
						antigo = t;
					}
					Obra o = Obra.nova(u, 64, i, j, d, false, 0);
					for (Vec3 p : b.pontos())
						for (int x = 0; x < Obra.COLUNAS; x++)
							for (int f = 0; f < 3; f++)
								h.assertTrue(p.subtract(o.cava(x, f).getCenter()).horizontalDistance() > 1.9, "carro por cima da vala");
				}
				// Quem já esperava quando a obra acabou segue reto pela própria faixa.
				Trecho espera = Trafego.trechoDeRua(u, 64, i, j, d);
				Interdicoes.tirar(u, i, j, d);
				Trecho resto = Trafego.continuar(u, espera);
				h.assertTrue(!resto.cruzamento() && resto.pontos()[resto.pontos().length - 1].distanceTo(antes.pontos()[antes.pontos().length - 1]) < 0.01, "segue reto");
			} finally {
				Interdicoes.tirar(u, i, j, d);
			}
			h.assertTrue(java.util.Arrays.equals(antes.pontos(), Trafego.trechoDeRua(u, 64, i, j, d).pontos()), "a rua voltou inteira");
		}
		h.succeed();
	}

	private static void revezamento(GameTestHelper h) {
		int a = 0, b = 0;
		for (int t = 0; t < Interdicoes.CICLO; t++) {
			boolean x = Interdicoes.aberta(t, Interdicoes.NESTA), y = Interdicoes.aberta(t, Interdicoes.NA_OUTRA);
			h.assertTrue(!(x && y), "os dois abertos em " + t);
			a += x ? 1 : 0;
			b += y ? 1 : 0;
		}
		h.assertTrue(a == b && a == Interdicoes.ABERTO, "mesmo tempo para os dois");
		h.succeed();
	}

	/** O disfarce não toca no mundo; e, se alguém troca o bloco, fica o que a pessoa fez. */
	private static void soNaTela(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		BlockPos p = h.absolutePos(new BlockPos(1, 1, 1)), q = p.east();
		BlockState asfalto = RegistroMetropole.ASFALTO.get().defaultBlockState(), novo = RegistroImprevistos.CHAO.get().defaultBlockState();
		l.setBlockAndUpdate(p, asfalto);
		l.setBlockAndUpdate(q, asfalto);
		Falsos.por(l, p, novo, "teste");
		Falsos.por(l, q, novo, "teste");
		h.assertTrue(l.getBlockState(p) == asfalto && Falsos.visto(l, p) == novo, "só na tela");
		l.setBlockAndUpdate(q, Blocks.DIAMOND_BLOCK.defaultBlockState());
		Falsos.conferir(l);
		h.assertTrue(Falsos.visto(l, q) == null && Falsos.visto(l, p) == novo, "o que o jogador pôs aparece");
		Falsos.tirarTodos(l, "teste");
		h.assertTrue(Falsos.visto(l, p) == null && l.getBlockState(p) == asfalto && l.getBlockState(q).is(Blocks.DIAMOND_BLOCK), "tudo como estava");
		h.succeed();
	}

	/** O que se salva basta para continuar de onde parou. */
	private static void salva(GameTestHelper h) {
		Urbanismo u = cidade(110000, 100000, 6, 5);
		Obra o = Obra.nova(u, 70, 2, 3, Direction.EAST, true, 2);
		o.etapa = 3;
		o.progresso = 1300;
		o.ajudas = Obra.AGUA;
		var nbt = Obra.CODEC.encodeStart(NbtOps.INSTANCE, o).getOrThrow();
		Obra v = Obra.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow();
		v.situar(u, 70);
		h.assertTrue(v.etapa() == Obra.Etapa.CANO && v.progresso == 1300 && v.fechada && v.motivo == Obra.Motivo.FIBRA && v.ajudou(Obra.AGUA) && !v.ajudou(Obra.IDOSO) && v.dono().equals(o.dono()), "dados");
		for (int c = 0; c < Obra.COLUNAS; c++)
			for (int f = 0; f < 3; f++)
				h.assertTrue(v.visto(c, f) == o.visto(c, f) && v.cava(c, f).equals(o.cava(c, f)), "mesma vala");
		for (Obra.Etapa e : Obra.Etapa.values()) {
			v.etapa = e.ordinal();
			for (int k = 0; k <= Obra.DURACAO; k += 200) {
				v.progresso = k;
				for (int c = 0; c < Obra.COLUNAS; c++)
					v.visto(c, 1);
			}
		}
		h.succeed();
	}

	private interface Caso {
		void fazer(ServerLevel l, Obra o, Canteiro c, AABB area);
	}

	/** Uma rua de verdade, longe dos outros testes, com o canteiro montado. */
	private static void comRua(GameTestHelper h, int n, Direction d, Caso caso) {
		ServerLevel l = h.getLevel();
		int x = 60000 + n * 1000, z = 60000, y = 80;
		Urbanismo u = cidade(x, z, 6, 3);
		Obra o = Obra.nova(u, y, 3, 3, d, false, 0);
		Vec3 a = o.ponto(8, -8), b = o.ponto(56, 8);
		List<ChunkPos> chunks = AreaTeste.carregar(l, (int) a.x, (int) a.z, (int) b.x, (int) b.z);
		AABB area = new AABB(a, b).inflate(10, 12, 10);
		BlockState asfalto = RegistroMetropole.ASFALTO.get().defaultBlockState();
		Runnable passo = () -> {
			Canteiro c = new Canteiro(l, o);
			try {
				for (int i = 8; i < 56; i++)
					for (int k = -5; k < 5; k++)
						l.setBlock(BlockPos.containing(o.ponto(i + 0.5, k + 0.5)).below(), asfalto, 2);
				caso.fazer(l, o, c, area);
			} finally {
				c.desmontar();
				l.getEntitiesOfClass(Entity.class, area, e -> e instanceof PecaRuaEntity || e instanceof FiguraEntity).forEach(Entity::discard);
				AreaTeste.soltar(l, chunks);
			}
			h.succeed();
		};
		h.runAfterDelay(25, passo);
	}

	private static void voltaComoEra(GameTestHelper h) {
		comRua(h, 0, Direction.EAST, (l, o, c, area) -> {
			Map<BlockPos, BlockState> antes = new HashMap<>();
			for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(o.ponto(8, -5)).below(2), BlockPos.containing(o.ponto(56, 5)).above(3)))
				antes.put(p.immutable(), l.getBlockState(p));
			BlockPos meu = o.cava(3, 1);
			for (int e = 0; e < Obra.Etapa.values().length; e++) {
				o.etapa = e;
				o.progresso = Obra.DURACAO - 1;
				for (int k = 0; k < 45; k++)
					c.tick();
				h.assertTrue(c.achar(e == Obra.Etapa.CURA.ordinal() ? Peca.CONE : Peca.BARREIRA) != null, "sinalização na etapa " + e);
				h.assertValueEqual(Falsos.quantos(l, o.dono()), e == 0 ? 0 : e < 3 ? 21 : 20, "chão visto na etapa " + e);
				if (e == 2) { // no meio da obra, alguém põe um bloco seu
					l.setBlockAndUpdate(meu, Blocks.GOLD_BLOCK.defaultBlockState());
					Falsos.conferir(l);
				}
			}
			c.desmontar();
			h.assertValueEqual(Falsos.quantos(l, o.dono()), 0, "nada fingido no fim");
			h.assertTrue(l.getEntitiesOfClass(PecaRuaEntity.class, area).isEmpty(), "nenhuma peça esquecida");
			antes.put(meu, Blocks.GOLD_BLOCK.defaultBlockState());
			antes.forEach((p, s) -> h.assertTrue(l.getBlockState(p) == s, "bloco mudou em " + p));
		});
	}

	private static void ajudas(GameTestHelper h) {
		comRua(h, 1, Direction.NORTH, (l, o, c, area) -> {
			ServerPlayer p = h.makeMockServerPlayerInLevel();
			try {
				p.getInventory().clearContent();
				p.snapTo(o.ponto(20, 6));
				c.tick();
				c.por(p, 0);
				h.assertTrue(c.marcas[0] != null, "sem cone não sinaliza");
				p.getInventory().add(RegistroImprevistos.CONES.toStack(3));
				for (int k = 0; k < 3; k++)
					c.por(p, k);
				h.assertTrue(o.ajudou(Obra.DESVIO) && p.getInventory().countItem(RegistroImprevistos.CONES.get()) == 0, "três cones postos");
				FiguraEntity q = FiguraEntity.criar(l, o.ponto(30, 4), 0, net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa.de(7601, "operario_m_1"), FiguraEntity.Pose.EM_PE, false);
				h.assertTrue(q != null && !c.entregar(q, p), "nada para entregar");
				p.getInventory().add(RegistroImprevistos.AGUA.toStack());
				h.assertTrue(c.entregar(q, p) && o.ajudou(Obra.AGUA) && !o.ajudou(Obra.FERRAMENTAS), "água entregue");
				h.assertTrue(c.chamarIdoso() && !c.chamarIdoso() && c.idoso != null, "uma pessoa só pede companhia");
			} finally {
				p.level().getServer().getPlayerList().remove(p);
				l.setData(RegistroImprevistos.OBRAS, List.of());
			}
		});
	}

	/** O caminho do GPS passa por outra rua enquanto a obra existe. */
	private static void gps(GameTestHelper h) {
		Urbanismo u = cidade(120000, 100000, 6, 9);
		Ruas ruas = new Ruas(List.of(u.cidade), List.of());
		double y = u.mundoZ(3 * 64), x0 = u.mundoX(2 * 64 - 20), x1 = u.mundoX(3 * 64 + 20), mx = u.mundoX(2 * 64 + 32);
		h.assertTrue(ruas.rota(x0, y, x1, y).onde(mx, y)[1] < 1, "sem obra vai reto");
		ruas.obra(u.mundoX(2 * 64), y, u.mundoX(3 * 64), y, 2);
		h.assertTrue(ruas.rota(x0, y, x1, y).onde(mx, y)[1] > 20, "com obra dá a volta");
		ruas.obra(u.mundoX(3 * 64), y, u.mundoX(2 * 64), y, 0);
		h.assertTrue(ruas.rota(x0, y, x1, y).onde(mx, y)[1] < 1, "depois volta ao caminho de sempre");
		h.succeed();
	}

	// ================================================================ Falta de luz

	/** As lâmpadas calculadas pela planta são exatamente as do prédio construído. */
	private static void planta(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		int x = 70016, z = 60000, y = 80;
		List<ChunkPos> chunks = AreaTeste.carregar(l, x - 2, z - 2, x + 34, z + 34);
		h.runAfterDelay(25, () -> {
			try {
				int soma = 0;
				for (Modelo m : new Modelo[]{Modelo.PREDIO_BAIXO, Modelo.CASA_SOBRADO, Modelo.MERCADO, Modelo.PREFEITURA})
					for (Direction d : new Direction[]{Direction.SOUTH, Direction.EAST}) {
						PecaEspirita peca = new PecaEspirita(m, Estilo.URBANO_VIDRO, x, y, z, d, false, 77 + m.ordinal(), "Teste");
						BoundingBox b = peca.getBoundingBox();
						for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()))
							l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
						peca.construir(l, b);
						java.util.Set<BlockPos> certo = new java.util.HashSet<>(), papel = new java.util.HashSet<>(Luzes.planta(new PecaEspirita(m, Estilo.URBANO_VIDRO, x, y, z, d, false, 77 + m.ordinal(), "Teste"), l.registryAccess(), l));
						for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()))
							if (LuzApagadaBlock.de(l.getBlockState(p)) != null)
								certo.add(p.immutable());
						h.assertTrue(certo.equals(papel), m + " " + d + ": " + certo.size() + " no mundo, " + papel.size() + " na planta");
						soma += certo.size();
					}
				h.assertTrue(soma > 40, "há lâmpadas para apagar: " + soma);
			} finally {
				AreaTeste.soltar(l, chunks);
			}
			h.succeed();
		});
	}

	/** Apaga só na tela, respeita o que é do jogador, e volta em ondas, da mais perto à mais longe. */
	private static void apagaVolta(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		Urbanismo u = quarteirao(72000);
		int[] q = ativo(u);
		Apagao a = new Apagao(900, 900, q[0], q[1], 1, q[0], q[1], 0, 0, 0, 0, 0);
		a.situar(u, h.absolutePos(BlockPos.ZERO).getY() + 2);
		// As luzes ficam na área do teste; a conta das ondas só usa a distância.
		BlockPos p0 = h.absolutePos(new BlockPos(1, 2, 1));
		List<BlockPos> v = new java.util.ArrayList<>();
		for (int k = 0; k < 6; k++)
			v.add(p0.offset(k, 0, 0));
		v.sort(java.util.Comparator.comparingDouble(p -> p.getCenter().distanceToSqr(a.armario())));
		a.pontos = v;
		BlockState[] antes = {Blocks.OCHRE_FROGLIGHT.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState(), Blocks.LANTERN.defaultBlockState(), Blocks.OCHRE_FROGLIGHT.defaultBlockState(), Blocks.TORCH.defaultBlockState(),
				Blocks.SEA_LANTERN.defaultBlockState()};
		for (int k = 0; k < 6; k++)
			l.setBlock(v.get(k), antes[k], 2 | 16);
		net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade.marcar(l, v.get(3));
		try {
			Apagoes.luzes(l, a);
			h.assertValueEqual(Falsos.quantos(l, a.dono()), 4, "a do jogador e a tocha continuam acesas");
			h.assertTrue(Falsos.visto(l, v.get(3)) == null && Falsos.visto(l, v.get(4)) == null, "nada do jogador");
			for (int k = 0; k < 6; k++)
				h.assertTrue(l.getBlockState(v.get(k)) == antes[k], "o mundo não muda");
			h.assertTrue(l.getBlockState(v.get(0)).getLightEmission() == 15, "para os monstros continua claro");
			// Alguém troca a lâmpada no meio do apagão.
			l.setBlock(v.get(1), Blocks.BOOKSHELF.defaultBlockState(), 2 | 16);
			Falsos.conferir(l);
			a.t = 40;
			Apagoes.luzes(l, a);
			h.assertTrue(Falsos.visto(l, v.get(1)) == null && l.getBlockState(v.get(1)).is(Blocks.BOOKSHELF), "vale o que a pessoa pôs");
			a.fase = Apagao.Fase.VOLTA;
			double perto = a.armario().distanceTo(v.get(0).getCenter());
			a.t = (int) (perto * Apagao.ONDA / 120) - 3;
			Apagoes.luzes(l, a);
			h.assertValueEqual(Falsos.quantos(l, a.dono()), 3, "a onda ainda não chegou");
			a.t = 1 << 30;
			Apagoes.luzes(l, a);
			h.assertValueEqual(Falsos.quantos(l, a.dono()), 0, "tudo aceso");
		} finally {
			Falsos.tirarTodos(l, a.dono());
			for (BlockPos p : v)
				l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
		}
		h.succeed();
	}

	private static Urbanismo quarteirao(int x) {
		return cidade(x, 100000, 6, 3);
	}

	private static int[] ativo(Urbanismo u) {
		for (int i = 1; i < u.n; i++)
			for (int j = 1; j < u.n; j++)
				if (u.ativa(i, j))
					return new int[]{i, j};
		throw new IllegalStateException();
	}

	private static void salvaLuz(GameTestHelper h) {
		Urbanismo u = quarteirao(74000);
		int[] q = ativo(u);
		Apagao a = new Apagao(900, 900, q[0], q[1], 1, q[0], q[1], 2, 1, 777, Apagao.REMEDIO, 5);
		Apagao b = Apagao.CODEC.parse(NbtOps.INSTANCE, Apagao.CODEC.encodeStart(NbtOps.INSTANCE, a).getOrThrow()).getOrThrow();
		a.situar(u, 70);
		b.situar(u, 70);
		h.assertTrue(b.fase == Apagao.Fase.EQUIPE && b.t == 777 && b.velas == 5 && b.ajudou(Apagao.REMEDIO) && !b.ajudou(Apagao.CONSERTO) && b.dono().equals(a.dono()) && b.armario().equals(a.armario()), "dados");
		// Em todos os lados há um poste ao alcance do caminhão, e o armário fica na calçada do quarteirão.
		for (int k = 0; k < 4; k++) {
			Apagao c = new Apagao(900, 900, q[0], q[1], 1, q[0], q[1], k, 0, 0, 0, 0);
			c.situar(u, 70);
			Vec3 p = c.rua.ponto(c.poste(), 5.5), m = c.armario();
			h.assertTrue(u.poste(u.u((int) Math.floor(p.x)), u.v((int) Math.floor(p.z))), "poste do lado " + k);
			h.assertTrue(u.chao(u.u((int) Math.floor(m.x)), u.v((int) Math.floor(m.z))) == Urbanismo.CALCADA && c.cobre(m.x, m.z), "armário na calçada " + k);
			h.assertTrue(c.meio().distanceTo(m) < 30, "do lado de dentro " + k);
		}
		h.succeed();
	}

	private static void fios(GameTestHelper h) {
		for (int s = 0; s < 300; s++) {
			int[] b = Conserto.bornes(s), certo = new int[Conserto.FIOS];
			for (int k = 0; k < b.length; k++)
				certo[b[k]] = k;
			h.assertTrue(Conserto.certo(s, certo), "o certo passa");
			int x = certo[0];
			certo[0] = certo[1];
			certo[1] = x;
			h.assertTrue(!Conserto.certo(s, certo) && !Conserto.certo(s, new int[]{0, 0, 0, 0, 0}) && !Conserto.certo(s, new int[]{-1, 9, 0, 1, 2}) && !Conserto.certo(s, new int[0]), "o errado não");
		}
		h.succeed();
	}

	/** Em nenhuma cidade uma lâmpada de hospital entra na lista. */
	private static void hospital(GameTestHelper h) {
		int vistos = 0;
		for (int s = 0; s < 3; s++) {
			Urbanismo u = cidade(140000 + s * 3000, 100000, 6, s * 71L + 1);
			for (Urbanismo.Lote o : u.lotes)
				if (Luzes.temGerador(o.modelo())) {
					vistos++;
					BoundingBox b = new PecaEspirita(o.modelo(), o.estilo(), u.mundoX(o.u()), 64, u.mundoZ(o.v()), o.direcao(), false, o.variante(), "").getBoundingBox();
					List<BlockPos> v = Luzes.pontos(u, 64, Math.floorDiv(o.u(), 64), Math.floorDiv(o.v(), 64), 1, h.getLevel().registryAccess(), h.getLevel());
					h.assertTrue(!v.isEmpty() && v.stream().noneMatch(b::isInside), "hospital aceso, o resto apagado");
				}
		}
		h.assertTrue(vistos > 0, "havia hospital");
		h.succeed();
	}

	/** Em qualquer cidade a linha de ônibus sabe em que ruas ela para. */
	private static void pontos(GameTestHelper h) {
		for (int s = 0; s < 20; s++) {
			Urbanismo u = cidade(130000, 100000 + s * 2000, s % 2 == 0 ? 6 : 10, s * 7919L);
			LinhaOnibus l = LinhaOnibus.de(u.cidade);
			for (int n = 0; n < l.pontos(); n++) {
				Vec3 p = l.parada(n, 0);
				int achou = 0;
				for (int i = 0; i <= u.n; i++)
					for (int j = 0; j <= u.n; j++)
						for (Direction d : Direction.Plane.HORIZONTAL)
							if (Trafego.rua(u, i, j, d) && Obra.nova(u, 0, i, j, d, false, 0).meio().distanceTo(p) < 4) {
								achou++;
								h.assertValueEqual(l.naLinha(i, j, d), 0, "rua com ponto");
							}
				h.assertValueEqual(achou, 2, "os dois sentidos da rua do ponto");
			}
		}
		h.succeed();
	}
}
