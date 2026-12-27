package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Trilhas;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.AssentoLazer;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.npc.NpcApi;
import net.mcreator.modespiritismominecraft.espiritismo.npc.TrabalhadorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/** GameTests da reunião mediúnica: conteúdo, agenda, preparo, salas antigas e a reunião inteira em cada função. */
@EventBusSubscriber
public final class TestesReuniao {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("reu_conteudo", TestesReuniao::conteudo);
		TESTES.put("reu_agenda", TestesReuniao::agenda);
		TESTES.put("reu_preparo", TestesReuniao::preparo);
		TESTES.put("reu_sala_pequena", TestesReuniao::salaPequena);
		for (Funcao f : Funcao.values())
			TESTES.put("reu_inteira_" + f.name().toLowerCase(java.util.Locale.ROOT), h -> inteira(h, f));
		TESTES.put("reu_quem_percebe", TestesReuniao::quemPercebe);
		TESTES.put("reu_acolher_e_apressar", TestesReuniao::acolher);
		TESTES.put("reu_recusar", TestesReuniao::recusar);
		TESTES.put("reu_sem_medium", TestesReuniao::semMedium);
		TESTES.put("reu_exame", TestesReuniao::exame);
		TESTES.put("reu_duas_pessoas", TestesReuniao::duas);
		TESTES.put("reu_sair_no_meio", TestesReuniao::sairNoMeio);
	}

	private TestesReuniao() {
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
		var amb = event.registerEnvironment(id("amb_reuniao"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 200, 0, true, net.minecraft.world.level.block.Rotation.NONE, false, 1, 1, false, 14))));
	}

	// ================================================================ Sala de teste

	/** Conta a partir do canto do chunk do teste, que é o único com certeza ativo. */
	private static BlockPos no(GameTestHelper h, int x, int y, int z) {
		BlockPos o = h.absolutePos(BlockPos.ZERO);
		return new BlockPos(x + 4 - (o.getX() & 15), y, z + 4 - (o.getZ() & 15));
	}

	private static BlockState cadeira(Direction d) {
		return BuiltInRegistries.BLOCK.getValue(id("cadeira_estudo")).defaultBlockState().setValue(BlocoOrientado.FACING, d);
	}

	/** Mesa de 4 blocos com 4 cadeiras de cada lado, como na casa espírita da cidade. */
	private static void sala(GameTestHelper h) {
		for (int x = -2; x <= 8; x++)
			for (int z = -1; z <= 7; z++)
				h.setBlock(no(h, x, 0, z), Blocks.OAK_PLANKS);
		for (int x = 1; x <= 4; x++) {
			h.setBlock(no(h, x, 1, 3), RegistroItens.MESA_MEDIUNICA.get());
			h.setBlock(no(h, x, 1, 2), cadeira(Direction.SOUTH));
			h.setBlock(no(h, x, 1, 4), cadeira(Direction.NORTH));
		}
	}

	private static TrabalhadorEntity dirigente(GameTestHelper h) {
		TrabalhadorEntity t = NpcApi.DIRIGENTE.get().create(h.getLevel(), EntitySpawnReason.COMMAND);
		t.snapTo(h.absolutePos(no(h, 7, 1, 6)).getBottomCenter());
		h.getLevel().addFreshEntity(t);
		return t;
	}

	private static ServerPlayer jogador(GameTestHelper h) {
		ServerPlayer p = sobrevivencia(h);
		p.snapTo(h.absolutePos(no(h, 6, 1, 1)).getBottomCenter());
		Preparo.definir(p, true);
		return p;
	}

	/** O jogador de teste do jogo é sempre criativo, e o criativo vê todos os Espíritos: este é de sobrevivência. */
	private static ServerPlayer sobrevivencia(GameTestHelper h) {
		var c = net.minecraft.server.network.CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "teste-reuniao"), false);
		ServerPlayer p = new ServerPlayer(h.getLevel().getServer(), h.getLevel(), c.gameProfile(), c.clientInformation()) {
			@Override
			public GameType gameMode() {
				return GameType.SURVIVAL;
			}
		};
		var ligacao = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
		new io.netty.channel.embedded.EmbeddedChannel(ligacao);
		h.getLevel().getServer().getPlayerList().placeNewPlayer(ligacao, p, c);
		return p;
	}

	private interface Corpo {
		void rodar(ServerPlayer p, TrabalhadorEntity d, Mesa m);
	}

	/** Monta a sala, roda e sempre desfaz: jogador, dirigente e figuras. */
	private static void comSala(GameTestHelper h, Corpo c) {
		sala(h);
		h.runAfterDelay(30, () -> naSala(h, c)); // o chunk recém-carregado ainda não aceita figuras
	}

	private static void naSala(GameTestHelper h, Corpo c) {
		TrabalhadorEntity d = dirigente(h);
		ServerPlayer p = jogador(h);
		try {
			Mesa m = Mesa.procurar(h.getLevel(), d.blockPosition());
			h.assertTrue(m != null && m.lugares().size() == 8, "a sala tem mesa com oito lugares: " + m);
			c.rodar(p, d, m);
		} finally {
			Reuniao r = Reunioes.de(p);
			if (r != null)
				r.encerrar();
			d.discard();
			tirar(p);
		}
		h.succeed();
	}

	private static void tirar(ServerPlayer p) {
		p.level().getServer().getPlayerList().remove(p);
	}

	private static int figuras(GameTestHelper h, Mesa m) {
		return h.getLevel().getEntitiesOfClass(FiguraEntity.class, new net.minecraft.world.phys.AABB(m.centro()).inflate(9), f -> !f.isRemoved()).size();
	}

	/** Responde a tudo até acabar; devolve as fases e os tipos por onde passou. */
	private static Set<Fase> ateOFim(GameTestHelper h, Reuniao r, ServerPlayer p, ToIntFunction<Reuniao.Passo> escolha) {
		Set<Fase> fases = EnumSet.noneOf(Fase.class);
		int n = 0;
		while (!r.acabou()) {
			h.assertTrue(++n < 200, "a reunião não termina: " + r.atual().texto);
			fases.add(r.atual().fase);
			h.assertTrue(!r.atual().texto.isEmpty() || r.atual().tipo == Reuniao.Tipo.FIM, "passo sem texto");
			int antes = r.numero();
			r.responder(p, antes, escolha.applyAsInt(r.atual()));
			h.assertTrue(r.acabou() || r.numero() != antes, "a resposta não fez a reunião andar em " + r.atual().tipo + ": " + r.atual().texto);
		}
		return fases;
	}

	/** Acerta o que é objetivo e, no resto, fica com a primeira opção. */
	private static int comum(Reuniao.Passo a) {
		if (a.tipo == Reuniao.Tipo.PRECE)
			return a.pulsos;
		if (a.tipo == Reuniao.Tipo.EXAME)
			return certo(a.mensagem);
		return 0;
	}

	private static int certo(Mensagem m) {
		int b = 0;
		for (int i = 0; i < m.trechos().size(); i++)
			if (m.trechos().get(i).serve())
				b |= 1 << i;
		return b;
	}

	// ================================================================ Testes

	private static void conteudo(GameTestHelper h) {
		h.assertTrue(Comunicante.TODOS.size() >= 8 && Mensagem.TODAS.size() >= 9 && Estudo.TODOS.size() >= 8, "conteúdo suficiente");
		for (Comunicante c : Comunicante.TODOS.values()) {
			h.assertTrue(c.turnos().size() == 3 && !c.aceita().isBlank() && !c.acalma().isBlank() && !c.fecha().isBlank(), c.id() + " completo");
			for (Comunicante.Turno t : c.turnos())
				h.assertTrue(t.respostas().size() == 3 && t.respostas().stream().anyMatch(r -> r.pontos() == 2) && t.respostas().stream().anyMatch(r -> r.pontos() < 0), c.id() + ": há como acolher e como apressar");
		}
		for (Mensagem.Tipo t : Mensagem.Tipo.values())
			h.assertTrue(Mensagem.TODAS.values().stream().filter(m -> m.tipo() == t).count() >= 2, "mensagens do tipo " + t);
		for (Mensagem m : Mensagem.TODAS.values()) {
			h.assertTrue(m.trechos().size() == 3 && m.acertos(certo(m)) == 3 && !m.base().isBlank(), m.id());
			h.assertTrue(m.tipo() != Mensagem.Tipo.MISTIFICADORA || m.trechos().stream().anyMatch(x -> !x.serve()), m.id() + " tem o que recusar");
		}
		for (Estudo e : Estudo.TODOS)
			h.assertTrue(e.certa() >= 0 && e.certa() < e.opcoes().size() && !e.base().isBlank(), e.pergunta());
		for (Funcao f : Funcao.values())
			for (String m : f.estudos)
				h.assertTrue(Trilhas.MODULOS.containsKey(m), "módulo " + m);
		h.succeed();
	}

	private static void agenda(GameTestHelper h) {
		h.assertTrue(Preparo.naHora(24000L + 13000) && Preparo.naHora(3 * 24000L + 14000), "terça e quinta às 19h");
		h.assertTrue(!Preparo.naHora(13000) && !Preparo.naHora(24000L + 12000) && !Preparo.naHora(24000L + 16000), "fora do dia ou da hora");
		h.assertTrue(Preparo.proxima(0).equals("amanhã, às 19h") && Preparo.proxima(24000).equals("hoje, às 19h") && Preparo.proxima(3 * 24000L + 20000).equals("na terça-feira, às 19h"), "próxima: " + Preparo.proxima(3 * 24000L + 20000));
		h.succeed();
	}

	private static void preparo(GameTestHelper h) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		try {
			h.assertTrue(Preparo.pode(p, Funcao.SUSTENTACAO), "a sustentação recebe qualquer pessoa");
			for (Funcao f : new Funcao[]{Funcao.ESCLARECIMENTO, Funcao.MEDIUM, Funcao.DIRECAO})
				h.assertTrue(!Preparo.pode(p, f), f + " pede estudo antes");
			Preparo.definir(p, true);
			h.assertTrue(!Preparo.pode(p, Funcao.MEDIUM) && Mediunidade.faculdades(p).isEmpty(), "o preparo não cria a faculdade");
			Mediunidade.conceder(p, Faculdade.VIDENCIA);
			h.assertTrue(!Preparo.pode(p, Funcao.MEDIUM), "uma faculdade não dá a outra");
			Mediunidade.conceder(p, Faculdade.PSICOFONIA);
			for (Funcao f : Funcao.values())
				h.assertTrue(Preparo.pode(p, f), f + " liberada: " + Preparo.requisitos(p, f));
		} finally {
			tirar(p);
		}
		h.succeed();
	}

	/** Casa pequena de mundo antigo: livro sobre a mesa e degraus como bancos. */
	private static void salaPequena(GameTestHelper h) {
		for (int x = -1; x <= 7; x++)
			for (int z = -1; z <= 7; z++)
				h.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
		for (int x = 1; x <= 5; x++) {
			h.setBlock(new BlockPos(x, 1, 5), Blocks.OAK_SLAB);
			if (x != 3)
				for (int z : new int[]{0, 2})
					h.setBlock(new BlockPos(x, 1, z), Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
		}
		h.setBlock(new BlockPos(3, 2, 5), RegistroItens.LIVRO_1857.get());
		Mesa m = Mesa.procurar(h.getLevel(), h.absolutePos(new BlockPos(3, 1, 6)));
		h.assertTrue(m != null && m.lugares().size() == 8, "os bancos servem de lugar: " + m);
		h.assertTrue(m.lugares().stream().allMatch(l -> l.frente() == Direction.SOUTH), "todos olham para a mesa");
		h.assertTrue(BlockPos.containing(m.cabeceira()).equals(h.absolutePos(new BlockPos(3, 1, 6))), "quem dirige fica atrás da mesa: " + m.cabeceira());
		h.succeed();
	}

	private static void inteira(GameTestHelper h, Funcao f) {
		comSala(h, (p, d, m) -> {
			var antes = d.position();
			int feitas = Preparo.total(p);
			var bolsa = p.getInventory().getNonEquipmentItems().stream().mapToInt(net.minecraft.world.item.ItemStack::getCount).sum();
			if (f == Funcao.MEDIUM) {
				h.assertTrue(!Reunioes.sentar(p, f), "sem a faculdade não se senta como médium");
				Mediunidade.conceder(p, Faculdade.PSICOFONIA);
			}
			h.assertTrue(Reunioes.sentar(p, f), "sentou-se na função " + f);
			Reuniao r = Reunioes.de(p);
			h.assertTrue(p.getVehicle() instanceof AssentoLazer, "sentou-se de verdade");
			h.assertTrue(d.position().distanceTo(m.cabeceira()) < 0.1, "quem dirige foi para a mesa");
			h.assertTrue(figuras(h, m) >= 6, "o grupo está em volta: " + figuras(h, m));
			Set<Fase> fases = ateOFim(h, r, p, a -> {
				var q = r.quadro(p);
				h.assertTrue(q.getStringOr("percebe", "").isEmpty(), "nada denuncia o Espírito: " + q);
				if (a.voz == Reuniao.Voz.PSICOFONIA)
					h.assertTrue(q.getStringOr("nome", "").endsWith("na psicofonia") && Comunicante.TODOS.values().stream().noneMatch(c -> q.getStringOr("nome", "").contains(c.quem())), "a voz é da pessoa médium: " + q.getStringOr("nome", ""));
				semVer(h, m, p);
				return comum(a);
			});
			h.assertTrue(f == Funcao.MEDIUM || Mediunidade.faculdades(p).isEmpty(), "participou sem mediunidade, e a reunião não criou nenhuma");
			h.assertTrue(fases.size() == Fase.values().length, "passou por todas as fases: " + fases);
			h.assertTrue(Preparo.total(p) == feitas + 1 && Preparo.jaFoiHoje(p, h.getLevel()), "ficou no histórico");
			h.assertTrue(!Reunioes.sentar(p, f), "uma reunião por dia");
			h.assertTrue(!p.isPassenger() && figuras(h, m) == 0 && d.position().distanceTo(antes) < 0.1, "tudo voltou ao lugar");
			h.assertTrue(p.getInventory().getNonEquipmentItems().stream().mapToInt(net.minecraft.world.item.ItemStack::getCount).sum() == bolsa, "nenhum prêmio material");
		});
	}

	private static java.util.List<FiguraEntity> espiritos(GameTestHelper h, Mesa m) {
		return h.getLevel().getEntitiesOfClass(FiguraEntity.class, new net.minecraft.world.phys.AABB(m.centro()).inflate(9), FiguraEntity::espirito);
	}

	private static void semVer(GameTestHelper h, Mesa m, ServerPlayer p) {
		for (FiguraEntity e : espiritos(h, m))
			h.assertTrue(!e.broadcastToPlayer(p), "o Espírito nem é enviado a quem não o vê");
	}

	/** Cada faculdade dá só o que é dela. */
	private static void quemPercebe(GameTestHelper h) {
		comSala(h, (p, d, m) -> {
			Map<Faculdade, String> marca = Map.of(Faculdade.VIDENCIA, "Você vê", Faculdade.AUDIENCIA, "ouve uma voz", Faculdade.SENSIBILIDADE, "Você sente", Faculdade.PSICOGRAFIA, "", Faculdade.PSICOFONIA, "");
			marca.forEach((f, s) -> {
				p.setData(net.mcreator.modespiritismominecraft.espiritismo.mediunidade.RegistroMediunidade.FACULDADES, f.bit());
				Reuniao r = Reunioes.comecar(p, m, d, Funcao.SUSTENTACAO, new Reuniao.Opcoes(Fase.COMUNICACOES, "vigia", null, false));
				int[] falas = {0};
				ateOFim(h, r, p, a -> {
					if (a.presente != null) {
						falas[0]++;
						String q = r.quadro(p).getStringOr("percebe", "");
						for (String x : marca.values())
							h.assertTrue(x.isEmpty() || q.contains(x) == x.equals(s), f + " percebe só o seu: " + q);
						h.assertTrue(!espiritos(h, m).isEmpty(), "o Espírito está ali");
						for (FiguraEntity e : espiritos(h, m))
							h.assertTrue(e.broadcastToPlayer(p) == (f == Faculdade.VIDENCIA), "só a vidência recebe a figura (" + f + ")");
					}
					return comum(a);
				});
				h.assertTrue(falas[0] > 3, "houve comunicação com " + f);
			});
		});
	}

	private static void acolher(GameTestHelper h) {
		comSala(h, (p, d, m) -> {
			for (boolean bem : new boolean[]{false, true}) {
				Reuniao r = Reunioes.comecar(p, m, d, Funcao.ESCLARECIMENTO, new Reuniao.Opcoes(Fase.COMUNICACOES, "vigia", null, false));
				ateOFim(h, r, p, a -> {
					if (a.voz == Reuniao.Voz.PSICOFONIA && a.tipo == Reuniao.Tipo.ESCOLHA)
						for (Comunicante c : Comunicante.TODOS.values())
							for (Comunicante.Turno t : c.turnos())
								for (Comunicante.Resposta x : t.respostas())
									if (x.pontos() == (bem ? 2 : -1) && a.opcoes.contains(x.texto()))
										return a.opcoes.indexOf(x.texto());
					return comum(a);
				});
				h.assertTrue(Preparo.caso(p, "vigia") == (bem ? Preparo.ENCAMINHADO : Preparo.VOLTA), "o jeito de conversar muda o resultado (" + bem + ")");
			}
		});
	}

	private static void recusar(GameTestHelper h) {
		comSala(h, (p, d, m) -> {
			Mediunidade.conceder(p, Faculdade.PSICOFONIA);
			Reuniao r = Reunioes.comecar(p, m, d, Funcao.MEDIUM, new Reuniao.Opcoes(Fase.COMUNICACOES, "mae", null, false));
			boolean[] outra = {false};
			ateOFim(h, r, p, a -> {
				if (a.voz == Reuniao.Voz.PSICOFONIA)
					outra[0] |= a.quem instanceof FiguraEntity;
				return a.voz == Reuniao.Voz.INTIMO && a.decide == Funcao.MEDIUM ? 1 : comum(a);
			});
			h.assertTrue(outra[0], "outra pessoa recebeu a visita e a recusa foi respeitada");
			h.assertTrue(r.recolhimento() >= 50, "recusar com serenidade não prejudica a mesa");
		});
	}

	private static void semMedium(GameTestHelper h) {
		comSala(h, (p, d, m) -> {
			Reuniao r = Reunioes.comecar(p, m, d, Funcao.SUSTENTACAO, new Reuniao.Opcoes(Fase.ABERTURA, null, null, true));
			boolean[] espirito = {false};
			Set<Fase> fases = ateOFim(h, r, p, a -> {
				espirito[0] |= a.voz == Reuniao.Voz.PSICOFONIA;
				return comum(a);
			});
			h.assertTrue(!espirito[0] && fases.size() == 5, "sem médium a reunião segue com estudo até o fim");
		});
	}

	private static void exame(GameTestHelper h) {
		comSala(h, (p, d, m) -> {
			for (Mensagem msg : Mensagem.TODAS.values()) {
				Reuniao r = Reunioes.comecar(p, m, d, Funcao.SUSTENTACAO, new Reuniao.Opcoes(Fase.EXAME, null, msg.id(), false));
				boolean[] viu = {false};
				ateOFim(h, r, p, a -> {
					viu[0] |= a.mensagem == msg;
					return comum(a);
				});
				h.assertTrue(viu[0] && r.ata().stream().anyMatch(s -> s.contains(msg.tipo() == Mensagem.Tipo.BOA ? "guardada" : "posta de lado")), msg.id());
			}
		});
	}

	private static void duas(GameTestHelper h) {
		comSala(h, (p, d, m) -> {
			ServerPlayer q = jogador(h);
			try {
				Mediunidade.conceder(q, Faculdade.PSICOFONIA);
				h.assertTrue(Reunioes.sentar(p, Funcao.ESCLARECIMENTO) && !Reunioes.sentar(q, Funcao.ESCLARECIMENTO) && Reunioes.sentar(q, Funcao.MEDIUM), "funções únicas não se repetem");
				Reuniao r = Reunioes.de(p);
				h.assertTrue(r == Reunioes.de(q), "a mesma mesa");
				int n = r.numero();
				r.responder(p, n, 0);
				h.assertTrue(r.numero() == n, "uma pessoa espera a outra");
				r.responder(q, n, 0);
				h.assertTrue(r.numero() == n + 1, "as duas responderam");
				while (r.atual().so != Funcao.MEDIUM) {
					int k = r.numero();
					int x = comum(r.atual());
					r.responder(p, k, x);
					r.responder(q, k, x);
					h.assertTrue(r.numero() == k + 1, "andou");
				}
				h.assertTrue(r.quadro(q).getStringOr("texto", "").equals(r.atual().texto) && !r.quadro(p).getStringOr("texto", "").contains("aproxima") && r.quadro(p).getListOrEmpty("opcoes").isEmpty(), "só quem é médium sabe o que sente: " + r.quadro(p));
				r.sair(q);
				ateOFim(h, r, p, TestesReuniao::comum);
			} finally {
				tirar(q);
			}
		});
	}

	private static void sairNoMeio(GameTestHelper h) {
		comSala(h, (p, d, m) -> {
			int feitas = Preparo.total(p);
			Mediunidade.conceder(p, Faculdade.PSICOFONIA);
			h.assertTrue(Reunioes.sentar(p, Funcao.MEDIUM), "sentou-se");
			Reuniao r = Reunioes.de(p);
			for (int i = 0; i < 12; i++)
				r.responder(p, r.numero(), comum(r.atual()));
			Reunioes.pedido(p, "sair", 0, 0, "");
			h.assertTrue(r.acabou() && Reunioes.de(p) == null && figuras(h, m) == 0 && !p.isPassenger(), "saiu e a sala ficou em ordem");
			h.assertTrue(Preparo.total(p) == feitas && !Preparo.jaFoiHoje(p, h.getLevel()), "reunião pela metade não conta, e dá para voltar");
			h.assertTrue(Reunioes.sentar(p, Funcao.SUSTENTACAO), "voltou no mesmo dia");
		});
	}
}
