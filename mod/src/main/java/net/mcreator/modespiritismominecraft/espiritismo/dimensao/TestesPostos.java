package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regioes;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.LayoutVale;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;
import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Consumer;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.ArrayDeque;

/**
 * GameTests dos postos novos: castelo, Casa Transitória e postos avançados (caminhos, leitos, luz, água contida),
 * atualização de mundos existentes sem tocar no que o jogador fez, escudo sem dano, ronda, caldo e jornadas. Fica no
 * pacote {@code dimensao} (e não em {@code teste}) para usar o construtor incremental sem abri-lo como público.
 */
@EventBusSubscriber
public final class TestesPostos {
	private record Teste(int maxTicks, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("postos_castelo", new Teste(400, h -> construir(h, 91, ConstrucoesUmbral.T_CASTELO, 3000, 0)));
		TESTES.put("postos_transitoria", new Teste(400, h -> construir(h, 92, ConstrucoesUmbral.T_TRANSITORIA, 3000, 300)));
		TESTES.put("postos_avancado", new Teste(400, h -> construir(h, 93, 0, 3000, 600)));
		TESTES.put("postos_avancado_grande", new Teste(400, h -> construir(h, 94, 2, 3000, 800)));
		TESTES.put("postos_mundo_antigo", new Teste(400, TestesPostos::mundoAntigo));
		TESTES.put("postos_mundo_antigo_com_construcao", new Teste(400, TestesPostos::mundoAntigoOcupado));
		TESTES.put("postos_escudo_sem_dano", new Teste(100, TestesPostos::escudo));
		TESTES.put("postos_ronda", new Teste(140, TestesPostos::ronda));
		TESTES.put("postos_caldo_e_jornadas", new Teste(40, TestesPostos::caldo));
		TESTES.put("postos_planejamento_seeds", new Teste(40, TestesPostos::planejamento));
	}

	private TestesPostos() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, helper -> TESTES.forEach((nome, t) -> helper.register(id(nome), t.funcao())));
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> ambiente = event.registerEnvironment(id("postos"));
		TESTES.forEach((nome, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(ambiente, Identifier.withDefaultNamespace("empty"), t.maxTicks(), 0, true))));
	}

	/** O mundo de teste é plano (y = -61): as obras ficam no chão, longe dos outros testes. */
	private static BlockPos centro(GameTestHelper h, int dx, int dz) {
		BlockPos b = h.absolutePos(BlockPos.ZERO);
		return new BlockPos(b.getX() + dx, -50, b.getZ() + dz);
	}

	private static List<net.minecraft.world.level.ChunkPos> area(ServerLevel level, BlockPos o, int raio) {
		return AreaTeste.carregar(level, o.getX() - raio, o.getZ() - raio, o.getX() + raio, o.getZ() + raio);
	}

	private static void terminar(GameTestHelper h, ServerLevel level, int i) {
		for (int k = 0; k < 20000 && !ConstrucoesUmbral.concluido(level, i); k++)
			ConstrucoesUmbral.processar(level, 100_000);
		h.assertTrue(ConstrucoesUmbral.concluido(level, i), "obra " + i + " não terminou");
	}

	// ---------------------------------------------------------------- Construções

	private static void construir(GameTestHelper h, int i, int tamanho, int dx, int dz) {
		ServerLevel level = h.getLevel();
		BlockPos o = centro(h, dx, dz);
		int raio = ConstrucoesUmbral.raioObra(tamanho) + 10;
		var chunks = area(level, o, raio);
		ConstrucoesUmbral.iniciarObra(level, i, o, tamanho);
		h.assertTrue(level.getBlockState(ConstrucoesUmbral.ponto(level, i, "_porta").below()).is(Blocks.CALCITE), "entrada pisável desde o primeiro instante");
		terminar(h, level, i);
		h.runAfterDelay(80, () -> {
			previa(level, o, raio - 8, "posto_" + tamanho);
			Canteiro c = ConstrucoesUmbral.desenho(o, tamanho, i, 0);
			Set<BlockPos> alcance = caminhar(level, ConstrucoesUmbral.ponto(level, i, "_chegada"), o, ConstrucoesUmbral.raioEscudo(tamanho));
			StringBuilder erros = new StringBuilder();
			c.pontos.keySet().forEach(nome -> {
				BlockPos p = ConstrucoesUmbral.ponto(level, i, nome);
				if (!perto(alcance, p))
					erros.append(" sem acesso:").append(nome.isEmpty() ? "centro" : nome).append(p.subtract(o).toShortString());
				if (level.getBlockState(p).isAir() && level.getBrightness(LightLayer.BLOCK, p) < 7)
					erros.append(" escuro:").append(nome).append('=').append(level.getBrightness(LightLayer.BLOCK, p));
			});
			int leitos = 0, escuros = 0;
			int re = ConstrucoesUmbral.raioEscudo(tamanho);
			for (BlockPos p : BlockPos.betweenClosed(o.offset(-re, 0, -re), o.offset(re, 30, re))) {
				var s = level.getBlockState(p);
				if (s.getBlock() instanceof BedBlock) {
					if (s.getValue(BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD) {
						leitos++;
						BlockPos pe = p.relative(s.getValue(BedBlock.FACING).getOpposite());
						if (!(level.getBlockState(pe).getBlock() instanceof BedBlock))
							erros.append(" leito partido ").append(p.subtract(o).toShortString());
						if (!perto(alcance, p.immutable()) && !perto(alcance, pe))
							erros.append(" leito sem acesso ").append(p.subtract(o).toShortString());
					}
				} else if (s.getBlock() instanceof LanternBlock && !s.canSurvive(level, p))
					erros.append(" lanterna solta ").append(p.subtract(o).toShortString());
				else if (s.getBlock() instanceof LadderBlock && !s.canSurvive(level, p))
					erros.append(" escada solta ").append(p.subtract(o).toShortString());
				else if (s.is(Blocks.WATER) && p.getY() > o.getY() && Math.hypot(p.getX() - o.getX(), p.getZ() - o.getZ() - 10) > 3)
					erros.append(" água fora do lugar ").append(p.subtract(o).toShortString());
				if (p.getY() == o.getY() + 1 && alcance.contains(p) && level.getBrightness(LightLayer.BLOCK, p) == 0)
					escuros++;
			}
			ModEspiritismoMinecraftMod.LOGGER.info("[Postos] tamanho {}: {} leitos, {} casas alcançáveis, {} sem luz", tamanho, leitos, alcance.size(), escuros);
			h.assertTrue(erros.isEmpty(), "tamanho " + tamanho + ":" + erros.substring(0, Math.min(900, erros.length())));
			h.assertTrue(leitos >= (tamanho == ConstrucoesUmbral.T_CASTELO ? 25 : tamanho == ConstrucoesUmbral.T_TRANSITORIA ? 10 : 5), "poucos leitos: " + leitos);
			h.assertTrue(escuros * 5 < alcance.size(), "áreas sem luz demais: " + escuros + " de " + alcance.size());
			h.assertTrue(level.getBlockState(ConstrucoesUmbral.ponto(level, i, "_conversa")).is(Blocks.LECTERN), "atril de conversa");
			h.assertTrue(level.getBlockState(ConstrucoesUmbral.ponto(level, i, "_caldo")).is(Blocks.WATER_CAULDRON), "caldeirão do caldo");
			if (tamanho == ConstrucoesUmbral.T_CASTELO) {
				h.assertTrue(perto(alcance, ConstrucoesUmbral.ponto(level, i, "_ronda")), "a escada leva ao caminho de ronda");
				h.assertTrue(level.getBlockState(o.offset(0, 0, -31)).is(Blocks.WATER), "fosso com água");
				for (int y = 1; y <= 22; y++)
					h.assertTrue(level.getBlockState(o.offset(15, y, 16)).is(Blocks.LADDER), "escada da torre contínua até o alto: " + y);
			}
			// O chão interno é protegido e a saída nunca fecha: dá para andar até fora do escudo.
			h.assertTrue(ConstrucoesUmbral.dentroDePosto(level, o.offset(3, 1, 3)), "construção protegida");
			h.assertTrue(alcance.stream().anyMatch(p -> Math.hypot(p.getX() - o.getX(), p.getZ() - o.getZ()) >= re - 1), "dá para sair a pé");
			AreaTeste.soltar(level, chunks);
			h.succeed();
		});
	}

	private static double topo(ServerLevel level, BlockPos p) {
		VoxelShape f = level.getBlockState(p).getCollisionShape(level, p);
		return f.isEmpty() ? 0 : f.max(Direction.Axis.Y);
	}

	private static boolean pisavel(ServerLevel level, BlockPos p) {
		return topo(level, p) <= 0.2 && topo(level, p.above()) == 0 && (topo(level, p.below()) > 0.4 && topo(level, p.below()) <= 1 || level.getBlockState(p).is(Blocks.WATER));
	}

	/** Casas alcançáveis a pé (sobe no máximo um bloco, desce até três). */
	private static Set<BlockPos> caminhar(ServerLevel level, BlockPos de, BlockPos o, int raio) {
		Set<BlockPos> visto = new HashSet<>();
		ArrayDeque<BlockPos> fila = new ArrayDeque<>();
		fila.add(de);
		visto.add(de);
		while (!fila.isEmpty()) {
			BlockPos p = fila.poll();
			for (Direction d : Direction.Plane.HORIZONTAL)
				for (int dy = 1; dy >= -3; dy--) {
					BlockPos q = p.relative(d).above(dy);
					if (Math.hypot(q.getX() - o.getX(), q.getZ() - o.getZ()) > raio || dy == 1 && topo(level, p.above(2)) > 0 || !pisavel(level, q))
						continue;
					if (visto.add(q))
						fila.add(q);
					break;
				}
		}
		return visto;
	}

	private static boolean perto(Set<BlockPos> alcance, BlockPos p) {
		for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1)))
			if (alcance.contains(q))
				return true;
		return false;
	}

	/** Vistas em PNG para conferência visual sem abrir o jogo (só com a variável ESPIRITISMO_PREVIA apontando uma pasta). */
	private static void previa(ServerLevel level, BlockPos o, int raio, String nome) {
		String pasta = System.getenv("ESPIRITISMO_PREVIA");
		if (pasta != null)
			net.mcreator.modespiritismominecraft.espiritismo.colonia.teste.PreviaMundo.gerar(level, o, raio, 40, new java.io.File(pasta), nome);
	}

	// ---------------------------------------------------------------- Mundos existentes

	private static void mundoAntigo(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		int i = 96;
		BlockPos o = centro(h, 3400, 0).atY(-61);
		var chunks = area(level, o, 80);
		ConstrucoesUmbral.iniciarObraAntiga(level, i, o, 1);
		terminar(h, level, i);
		h.assertValueEqual(ConstrucoesUmbral.versaoDoTracado(level, i), 1, "começa no traçado antigo");
		h.assertTrue(ConstrucoesUmbral.dentroDePosto(level, o.offset(2, 1, 2)), "posto antigo protegido");
		h.assertTrue(Escudos.lista(level).stream().noneMatch(e -> e.indice() == i), "posto antigo não tem escudo");
		// Um jogador parado bem onde vai nascer uma parede do castelo
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		BlockPos parede = o.offset(-23, 1, 30 - PlanoCastelo.Z_CHEGADA);
		p.snapTo(parede.getX() + 0.5, parede.getY(), parede.getZ() + 0.5, 0F, 0F);
		try {
			h.assertTrue(tentarAtualizar(level, i, ConstrucoesUmbral.T_CASTELO), "atualização deveria começar");
			h.assertValueEqual(ConstrucoesUmbral.versaoDoTracado(level, i), ConstrucoesUmbral.VERSAO, "traçado novo");
			terminar(h, level, i);
			int[] g = ConstrucoesUmbral.registro(level, i);
			h.assertValueEqual(g[2], o.getZ() + 30 - PlanoCastelo.Z_CHEGADA, "o castelo fica ao norte da chegada de sempre");
			h.assertTrue(level.noBlockCollision(p, p.getBoundingBox().deflate(0.05)), "jogador preso na parede em " + p.blockPosition());
			h.assertTrue(p.isAlive(), "jogador vivo");
			h.assertTrue(level.getBlockState(ConstrucoesUmbral.ponto(level, i, "_conversa")).is(Blocks.LECTERN), "pontos mudaram para o castelo");
			BlockPos farolAntigo = o.above(ConstrucoesUmbral.dimensoes(1)[2] + 2);
			h.assertFalse(level.getBlockState(farolAntigo).is(Blocks.BEACON), "o posto antigo sai de debaixo do novo");
		} finally {
			level.getServer().getPlayerList().remove(p);
			AreaTeste.soltar(level, chunks);
		}
		h.succeed();
	}

	private static boolean tentarAtualizar(ServerLevel level, int i, int tamanho) {
		for (int k = 0; k < 8; k++)
			if (ConstrucoesUmbral.atualizarAntigo(level, i, tamanho))
				return true;
		return false;
	}

	private static void mundoAntigoOcupado(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		int i = 97;
		BlockPos o = centro(h, 3400, 400).atY(-61);
		var chunks = area(level, o, 80);
		ConstrucoesUmbral.iniciarObraAntiga(level, i, o, 0);
		terminar(h, level, i);
		// Casinha do jogador encostada no posto antigo
		BlockPos casa = o.offset(13, 1, -6);
		for (BlockPos b : BlockPos.betweenClosed(casa, casa.offset(2, 2, 2)))
			level.setBlockAndUpdate(b, Blocks.COBBLESTONE.defaultBlockState());
		h.assertTrue(ConstrucoesUmbral.temBlocosAlheios(level, o.getX(), o.getZ(), ConstrucoesUmbral.raioObra(0)), "deveria notar a casa");
		h.assertTrue(tentarAtualizar(level, i, 0), "deveria achar outro lugar perto");
		terminar(h, level, i);
		int[] g = ConstrucoesUmbral.registro(level, i);
		for (BlockPos b : BlockPos.betweenClosed(casa, casa.offset(2, 2, 2)))
			h.assertTrue(level.getBlockState(b).is(Blocks.COBBLESTONE), "bloco do jogador destruído em " + b.toShortString());
		h.assertTrue(Math.hypot(g[0] - casa.getX(), g[2] - casa.getZ()) > ConstrucoesUmbral.raioObra(0) - 3, "posto novo por cima da casa");
		h.assertFalse(ConstrucoesUmbral.dentroDePosto(level, casa.offset(1, 1, 1)), "a casa não pode virar área protegida (o dono ficaria sem mexer nela)");
		AreaTeste.soltar(level, chunks);
		h.succeed();
	}

	// ---------------------------------------------------------------- Escudo e ronda

	private static void escudo(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		BlockPos o = centro(h, 3800, 0).atY(-61);
		var chunks = area(level, o, 40);
		h.runAfterDelay(20, () -> afastarTudo(h, level, o, chunks)); // as entidades só são achadas depois que a área fica ativa
	}

	private static void afastarTudo(GameTestHelper h, ServerLevel level, BlockPos o, List<net.minecraft.world.level.ChunkPos> chunks) {
		Escudos.Escudo e = new Escudos.Escudo(98, o, 15, 0);
		Zombie z = EntityType.ZOMBIE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		z.snapTo(o.getX() + 13.5, o.getY() + 1, o.getZ() + 0.5, 0F, 0F);
		level.addFreshEntity(z);
		Zombie fundo = EntityType.ZOMBIE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
		fundo.snapTo(o.getX() + 0.5, o.getY() + 1, o.getZ() + 0.5, 0F, 0F);
		level.addFreshEntity(fundo);
		Entity obsessor = ConstrucoesUmbral.colocar(level, ConstrucoesUmbral.tipo("obsessor"), o.offset(0, 2, 12), 0F);
		Entity sofredor = ConstrucoesUmbral.colocar(level, ConstrucoesUmbral.tipo("espirito_sofredor"), o.offset(5, 1, 5), 0F);
		Vec3 onde = sofredor.position();
		Arrow flecha = new Arrow(EntityType.ARROW, level);
		flecha.setOwner(z);
		flecha.setPos(o.getX() + 14, o.getY() + 2, o.getZ());
		flecha.setDeltaMovement(-1, 0, 0);
		level.addFreshEntity(flecha);
		float vida = z.getHealth();
		h.assertTrue(e.contem(z.position()) && e.contem(obsessor.position()), "começam dentro");
		for (int k = 0; k < 20; k++)
			Escudos.afastar(level, e);
		for (Entity x : List.of(z, fundo, obsessor, flecha))
			h.assertFalse(e.contem(x.position()), "deveria ter sido afastado: " + x.getType().toShortString() + " " + x.position());
		h.assertValueEqual(z.getHealth(), vida, "o escudo não fere");
		h.assertTrue(z.isAlive() && obsessor.isAlive(), "o escudo não elimina ninguém");
		h.assertTrue(z.getTarget() == null, "perde o alvo");
		h.assertTrue(level.noBlockCollision(z, z.getBoundingBox().deflate(0.01)), "não prende em blocos");
		h.assertTrue(flecha.getDeltaMovement().x > 0, "a flecha volta");
		h.assertTrue(sofredor.position().distanceTo(onde) < 0.01, "quem sofre pode ficar");
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		h.assertFalse(Escudos.barrado(p), "jogador nunca é barrado");
		for (Entity x : List.of(z, fundo, obsessor, flecha, sofredor))
			x.discard();
		AreaTeste.soltar(level, chunks);
		h.succeed();
	}

	private static void ronda(GameTestHelper h) {
		ServerLevel level = h.getLevel();
		BlockPos o = centro(h, 3800, 300).atY(-61);
		var chunks = area(level, o, 60);
		for (int tamanho : new int[]{ConstrucoesUmbral.T_CASTELO, ConstrucoesUmbral.T_TRANSITORIA}) {
			Escudos.Escudo e = new Escudos.Escudo(98, o, ConstrucoesUmbral.raioEscudo(tamanho), tamanho);
			var c = EquipePostos.caminho(e);
			for (double s = 0; s < EquipePostos.comprimento(c); s += 1) {
				double[] q = EquipePostos.ponto(c, s);
				h.assertTrue(e.contem(new Vec3(q[0], o.getY() + 1, q[1])), "a ronda não sai do escudo");
			}
		}
		Escudos.Escudo e = new Escudos.Escudo(98, o, PlanoTransitoria.RAIO_ESCUDO, ConstrucoesUmbral.T_TRANSITORIA);
		// Tudo agendado já: agendar um atraso de dentro de outro quebra o GameTestInfo.
		h.onEachTick(() -> EquipePostos.tick(level));
		h.runAfterDelay(20, () -> h.assertValueEqual(EquipePostos.sair(level, e), EquipePostos.TAMANHO_FILA, "fila completa"));
		h.runAfterDelay(80, () -> {
			List<EspiritoEntity> fila = level.getEntitiesOfClass(EspiritoEntity.class, new AABB(o).inflate(40), x -> x.entityTags().contains(EquipePostos.TAG_RONDA));
			h.assertValueEqual(fila.size(), EquipePostos.TAMANHO_FILA, "ninguém se perdeu");
			h.assertTrue(fila.stream().allMatch(x -> x.expiraEm() > 0 && x.getMainHandItem().is(Items.END_ROD)), "temporários, com bastão de luz");
			h.assertTrue(fila.stream().anyMatch(x -> x.getZ() > o.getZ() + 16), "a fila anda para fora");
			fila.forEach(Entity::discard);
			AreaTeste.soltar(level, chunks);
			h.succeed();
		});
	}

	// ---------------------------------------------------------------- Caldo, orientação e jornadas

	private static void caldo(GameTestHelper h) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		Entity paciente = ConstrucoesUmbral.colocar(h.getLevel(), ConstrucoesUmbral.tipo("espirito_sofredor"), h.absolutePos(new BlockPos(1, 1, 1)), 0F);
		paciente.addTag(EquipePostos.TAG_PACIENTE);
		try {
			Moralidade.set(p, 60);
			Estados.forcar(p, EstadoEspiritual.NO_UMBRAL_PERTURBADO, "teste");
			AcoesPostos.caldo(p);
			h.assertFalse(AcoesPostos.comCaldo(p), "quem ainda precisa de cuidado não recebe tarefa");
			Estados.forcar(p, EstadoEspiritual.NO_UMBRAL_ORIENTADO, "teste");
			Perturbacao.set(p, 0);
			for (int k = 0; k < AcoesPostos.CALDOS_MISSAO; k++) {
				AcoesPostos.caldo(p);
				h.assertTrue(AcoesPostos.comCaldo(p), "leva uma tigela");
				h.assertTrue(AcoesPostos.cliqueEntidade(p, paciente), "entrega");
				h.assertFalse(AcoesPostos.comCaldo(p), "uma tigela por vez");
			}
			h.assertTrue(Missoes.get("umb_caldo").feita().test(p), "missão do caldo");
			h.assertFalse(Missoes.get("umb_defesas").feita().test(p), "defesas ainda não");
			DadosNarrativa.marcar(p, AcoesPostos.AGULHA);
			DadosNarrativa.marcar(p, AcoesPostos.GERADOR);
			h.assertTrue(Missoes.get("umb_defesas").feita().test(p), "missão das defesas");
			Escudos.orientar(p, new Escudos.Escudo(1, BlockPos.ZERO, 15, 0));
			h.assertTrue(DadosNarrativa.tem(p, "escudo:avancado"), "orientação dada uma vez");
			for (String l : List.of("umb_posto", "umb_transitoria", "umb_avancado"))
				h.assertTrue(Lugares.get(l) != null && Lugares.doPosto(Lugares.get(l)), l);
			h.assertValueEqual(AcoesPostos.rumo(0, -5), "norte", "rumo");
		} finally {
			paciente.discard();
			h.getLevel().getServer().getPlayerList().remove(p);
		}
		h.succeed();
	}

	private static void planejamento(GameTestHelper h) {
		for (long seed = -40; seed < 40; seed++) {
			var l = ConstrucoesUmbral.planejar(seed * 7919L);
			var casa = l.get(ConstrucoesUmbral.TRANSITORIA);
			h.assertValueEqual(casa.tamanho(), ConstrucoesUmbral.T_TRANSITORIA, "casa");
			for (var q : l)
				h.assertTrue(q == casa || Math.hypot(casa.x() - q.x(), casa.z() - q.z()) >= 150, "Casa Transitória perto demais do posto " + q.indice());
			LayoutVale v = Regioes.layout(seed * 7919L);
			h.assertTrue(casa.x() * v.ux() + casa.z() * v.uz() < 0, "a Casa fica do lado oposto ao Vale");
		}
		h.succeed();
	}
}
