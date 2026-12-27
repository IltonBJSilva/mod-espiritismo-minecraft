package net.mcreator.modespiritismominecraft.espiritismo.bonus;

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
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Cidade;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Censo;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests do bônus-hora: contas, serviços, pedidos e lar. */
@EventBusSubscriber
public final class TestesBonus {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("bonus_contas", h -> com(h, p -> contas(h, p)));
		TESTES.put("bonus_servicos", h -> com(h, p -> servicos(h, p)));
		TESTES.put("bonus_agua_derrama", h -> com(h, p -> agua(h, p)));
		TESTES.put("bonus_pedidos", h -> com(h, p -> pedidos(h, p)));
		TESTES.put("bonus_descanso", h -> com(h, p -> descanso(h, p)));
		TESTES.put("bonus_lar", h -> com(h, p -> lar(h, p)));
		TESTES.put("bonus_lugares", TestesBonus::lugares);
	}

	private TestesBonus() {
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
		var amb = event.registerEnvironment(id("amb_bonus"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 400, 0, true))));
	}

	private static void com(GameTestHelper h, Consumer<ServerPlayer> corpo) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		try {
			p.setGameMode(GameType.SURVIVAL);
			corpo.accept(p);
		} finally {
			Turno.encerrar(p, "");
			p.level().getServer().getPlayerList().remove(p);
		}
		h.succeed();
	}

	private static void contas(GameTestHelper h, ServerPlayer p) {
		h.assertTrue(Bonus.saldo(p) == 0 && Bonus.total(p) == 0 && Bonus.rende(p), "começa do zero");
		h.assertTrue(Bonus.registrar(p, Tarefa.JARDINS) == 2 && Bonus.saldo(p) == 2 && Bonus.total(p) == 2, "uma hora vale um bônus");
		h.assertTrue(Arrays.stream(Tarefa.values()).allMatch(t -> t.peso == (t == Tarefa.CAMARAS ? 2 : 1)), "só o serviço de sacrifício conta mais");
		h.assertTrue(Bonus.registrar(p, Tarefa.CAMARAS) == 4 && Bonus.saldo(p) == 6 && Bonus.total(p) == 4, "sacrifício conta em dobro no saldo, e as horas são as mesmas");
		Bonus.registrar(p, Tarefa.CORO);
		h.assertTrue(!Bonus.cansado(p) && Bonus.registrar(p, Tarefa.CORO) == 2 && Bonus.cansado(p), "oito horas fecham o turno");
		h.assertTrue(Bonus.registrar(p, Tarefa.CORO) == 0 && Horas.servir(p, Horas.Servico.AGUA) == 0 && Bonus.total(p) == 8, "sem descanso não rende, nem nos aparelhos");
		h.assertTrue(Bonus.descansar(p) && Horas.servir(p, Horas.Servico.AGUA) == 1 && Bonus.registrar(p, Tarefa.CORO) == 2, "o descanso abre as extras");
		h.assertTrue(Bonus.registrar(p, Tarefa.CORO) == 1 && Bonus.cheio(p) && Bonus.registrar(p, Tarefa.CORO) == 0 && Bonus.total(p) == 12, "doze horas é o máximo do dia: " + Bonus.total(p));
		int s = Bonus.saldo(p);
		h.assertTrue(s == 14 && !Bonus.usar(p, "x", s + 1) && !Bonus.usar(p, "x", -5) && Bonus.saldo(p) == s, "não se usa o que não há: " + s);
		h.assertTrue(Bonus.usar(p, "x", 4) && Bonus.saldo(p) == s - 4 && Bonus.total(p) == 12, "usar não diminui as horas servidas");
		Bonus.novoDia(p);
		h.assertTrue(Bonus.rende(p) && Bonus.hoje(p) == 0, "outro dia");
		int leito = Bonus.saldo(p);
		h.assertTrue(Horas.servir(p, Horas.Servico.LEITO) == 2 && Bonus.saldo(p) == leito + 4 && Bonus.total(p) == 14, "cuidar nos leitos também é sacrifício");
		Bonus.usar(p, "x", 4);
		Tag t = DadosBonus.CODEC.encodeStart(NbtOps.INSTANCE, DadosBonus.de(p)).getOrThrow();
		DadosBonus volta = DadosBonus.CODEC.parse(NbtOps.INSTANCE, t).getOrThrow();
		h.assertTrue(volta.n("usado") == 8 && volta.historico().equals(DadosBonus.de(p).historico()) && volta.n("h:CORO") == DadosBonus.de(p).n("h:CORO"), "volta igual do disco");
		Estados.forcar(p, EstadoEspiritual.PRONTO_PARA_REENCARNAR, "teste");
		h.assertTrue(Bonus.saldo(p) == s - 4, "o preparo não muda nada");
		Estados.forcar(p, EstadoEspiritual.REENCARNANDO, "teste");
		h.assertTrue(Bonus.saldo(p) == 0 && Bonus.total(p) == 14 && DadosBonus.de(p).historico().getLast().bonus() == 4 - s, "ao reencarnar o saldo fica para a colônia e as horas continuam");
		for (int i = 0; i < 60; i++)
			DadosBonus.de(p).anotar(1, "x", 0, 0);
		h.assertTrue(DadosBonus.de(p).historico().size() == DadosBonus.LINHAS, "o histórico tem limite");
	}

	/** Joga cada serviço até o fim, errando pelo caminho. */
	private static void servicos(GameTestHelper h, ServerPlayer p) {
		BlockPos centro = h.absolutePos(BlockPos.ZERO);
		RandomSource r = RandomSource.create(7);
		h.assertTrue(!Turno.interagir(p, 0) && !Turno.responder(p, 0), "sem serviço, nada acontece");
		for (Tarefa f : Tarefa.values())
			for (int vez = 0; vez < 4; vez++) {
				Bonus.novoDia(p);
				int antes = Bonus.total(p), saldo = Bonus.saldo(p);
				Turno t = Tarefas.criar(p, centro, f);
				Turno.comecar(t);
				Turno.Ponto um = t.pontos.stream().filter(a -> a.ativo).findFirst().orElse(null);
				if (um != null) {
					p.snapTo(um.onde.add(20, 0, 0));
					h.assertTrue(!Turno.interagir(p, um.id), f + ": de longe não vale");
				}
				h.assertTrue(!Turno.interagir(p, -1) && !Turno.interagir(p, 99), f + ": ponto inventado");
				int passos = 0;
				while (Turno.de(p) == t && passos++ < 3000) {
					List<Turno.Ponto> v = t.pontos.stream().filter(a -> a.ativo).toList();
					if (v.isEmpty()) {
						h.assertTrue(f == Tarefa.AGUAS, f + " parou sem nada a fazer: " + t.objetivo);
						Turno.preparouAgua(p, BlockPos.containing(t.pontos.getFirst().onde));
						h.assertTrue(t.carga == 100, "a jarra enche");
						continue;
					}
					Turno.Ponto a = v.get(r.nextInt(v.size()));
					p.snapTo(a.onde);
					h.assertTrue(Turno.interagir(p, a.id), f + ": ponto ativo ao alcance");
					for (int k = 0; k < 40 && Turno.de(p) == t && t.conversa >= 0; k++) {
						h.assertTrue(!Turno.responder(p, t.opcoes) && !Turno.responder(p, -1), f + ": resposta inventada");
						if (r.nextInt(6) == 0)
							break; // fecha a tela no meio e volta depois
						h.assertTrue(Turno.responder(p, r.nextInt(t.opcoes)), f + ": resposta");
					}
				}
				h.assertTrue(Turno.de(p) == null && t.feitos == t.total, f + " não terminou: " + t.feitos + "/" + t.total + " " + t.objetivo);
				h.assertTrue(Bonus.total(p) == antes + 2 && Bonus.saldo(p) == saldo + 2 * f.peso, f + ": entrou na ficha");
			}
		Bonus.horasDeHoje(p, 8, 8);
		h.assertTrue(Usos.comecar(p, centro, Tarefa.CORO, false) != null && Turno.de(p) == null, "com cansaço, primeiro um aviso");
		h.assertTrue(Usos.comecar(p, centro, Tarefa.CORO, true) == null && Turno.de(p) != null, "ajudar mesmo assim é possível");
		Estados.forcar(p, EstadoEspiritual.EM_TRATAMENTO, "teste");
		h.assertTrue(Usos.comecar(p, centro, Tarefa.CORO, true) != null, "quem está em tratamento recebe cuidado primeiro");
	}

	private static void agua(GameTestHelper h, ServerPlayer p) {
		Tarefas.Aguas t = new Tarefas.Aguas(p, h.absolutePos(BlockPos.ZERO));
		Turno.comecar(t);
		h.assertTrue(!t.preparou(BlockPos.containing(t.pontos.getFirst().onde).offset(30, 0, 0)), "outro magnetizador não serve");
		h.assertTrue(t.preparou(BlockPos.containing(t.pontos.getFirst().onde)), "prepara");
		for (int i = 0; i < 20; i++) {
			p.tickCount = i * 5;
			t.passo();
		}
		h.assertTrue(t.carga == 100, "quem anda devagar não derrama: " + t.carga);
		p.setSprinting(true);
		for (int i = 0; i < 20; i++) {
			p.tickCount = i * 5;
			t.passo();
		}
		h.assertTrue(t.carga == 0 && t.pontos.stream().noneMatch(a -> a.ativo), "correndo, a água acaba: " + t.carga);
		h.assertTrue(t.preparou(BlockPos.containing(t.pontos.getFirst().onde)), "e se prepara outra");
	}

	private static void pedidos(GameTestHelper h, ServerPlayer p) {
		p.getData(RegistroConvivio.VINCULOS).de(4242).aproximar(30);
		Bonus.saldoPara(p, 10);
		h.assertTrue(Bonus.saldo(p) == 10 && Bonus.intercessoes(p) == 0 && !Usos.interceder(p, "camaras").startsWith("✔"), "pedir depende de tempo servido, e não de saldo");
		DadosBonus.de(p).somar("h:CORO", 16);
		int s = Bonus.saldo(p);
		h.assertTrue(!Usos.interceder(p, "amigo:1").startsWith("✔") && !Usos.interceder(p, "amigo:x").startsWith("✔") && !Usos.interceder(p, "").startsWith("✔") && Bonus.intercessoes(p) == 2, "alvo inventado");
		h.assertTrue(Usos.interceder(p, "amigo:4242").startsWith("✔") && Usos.interceder(p, "camaras").startsWith("✔") && Bonus.intercessoes(p) == 0 && Bonus.saldo(p) == s, "dois pedidos, sem gastar nada");
		h.assertTrue(Usos.lembranca(p, 4242) != null && Usos.lembranca(p, 4242) == null, "a pessoa conta uma vez só");
		h.assertTrue(!Usos.carta(p, "amigo:4242", " \n ").startsWith("✔") && !Usos.carta(p, "amigo:7", "oi").startsWith("✔") && !Usos.carta(p, "jogador:x", "oi").startsWith("✔") && !Usos.carta(p, "jogador:" + p.getUUID(), "oi").startsWith("✔")
				&& Bonus.saldo(p) == s, "carta sem texto ou sem destino não gasta");
		h.assertTrue(Usos.carta(p, "amigo:4242", "§cFique\nbem" + "a".repeat(300)).startsWith("✔") && Bonus.saldo(p) == s - Usos.CARTA, "a carta segue");
		String c = Usos.lembranca(p, 4242);
		h.assertTrue(c != null && c.contains("cFique bem") && !c.contains("§") && c.length() < 260, "e a pessoa lembra das palavras: " + c);
		h.assertTrue(!c.contains(p.getGameProfile().name()), "quem recebe não sabe de quem veio");
		Estados.forcar(p, EstadoEspiritual.EM_VISITA_ASSISTIDA, "teste");
		Usos.entregar(p, "Uma carta de Fulano", "Siga em paz");
		h.assertTrue(DadosBonus.de(p).cartas.isEmpty(), "entre Espíritos a carta chega na hora");
		Estados.forcar(p, EstadoEspiritual.ENCARNADO_ESTAVEL, "teste");
		Usos.entregar(p, "Uma carta de Fulano", "Siga em paz");
		h.assertTrue("Siga em paz".equals(Usos.acordar(p)) && Usos.acordar(p) == null, "o encarnado só acorda com a frase, uma vez");
		Bonus.saldoPara(p, 0);
		h.assertTrue(Usos.carta(p, "amigo:4242", "oi").startsWith("Faltam"), "sem saldo");
		h.assertTrue(!Usos.pedir(p, PacotesBonus.COMECAR, "", 0) && !Usos.pedir(p, PacotesBonus.MORAR, "", 0), "fora de Nosso Lar o quadro não atende");
		// Apresentação: a reserva só se gasta no fim, e a música descansa.
		DadosBonus.de(p).por("reserva", 1);
		Bonus.horasDeHoje(p, 8, 8);
		Tarefas.Concerto t = new Tarefas.Concerto(p, h.absolutePos(BlockPos.ZERO));
		Turno.comecar(t);
		p.snapTo(t.pontos.getFirst().onde);
		h.assertTrue(Turno.interagir(p, 0) && t.tocando(), "começa");
		p.snapTo(t.pontos.getFirst().onde.add(60, 0, 0));
		Turno.tick(p);
		h.assertTrue(Turno.de(p) == null && DadosBonus.de(p).n("reserva") == 1 && Bonus.cansado(p), "sair antes guarda o lugar");
		t = new Tarefas.Concerto(p, h.absolutePos(BlockPos.ZERO));
		Turno.comecar(t);
		p.snapTo(t.pontos.getFirst().onde);
		Turno.interagir(p, 0);
		Turno.tick(p);
		h.assertTrue(Turno.de(p) == t, "ainda toca");
		t.adiantar();
		Turno.tick(p);
		h.assertTrue(Turno.de(p) == null && DadosBonus.de(p).n("reserva") == 0 && !Bonus.cansado(p), "no fim, descanso completo");
	}

	private static void descanso(GameTestHelper h, ServerPlayer p) {
		h.assertTrue(!Usos.repousar(p, true), "sem cansaço não há o que descansar");
		Bonus.horasDeHoje(p, 8, 8);
		int n = 0;
		while (n < 60 && !Usos.repousar(p, true))
			n++;
		h.assertTrue(n >= 38 && n <= 42 && !Bonus.cansado(p) && Bonus.hoje(p) == 8, "quarenta segundos de sossego: " + n);
		Bonus.horasDeHoje(p, 8, 8);
		for (int i = 0; i < 60; i++) {
			p.setPos(p.getX() + 4, p.getY(), p.getZ());
			h.assertTrue(!Usos.repousar(p, true), "correndo não se descansa");
		}
		h.assertTrue(!Usos.repousar(p, false) && Bonus.cansado(p), "nem fora dos lugares de descanso");
	}

	private static void lar(GameTestHelper h, ServerPlayer p) {
		var antes = p.level().getData(RegistroBonus.LARES);
		try {
			var e = LarNaColonia.livre(p.level());
			h.assertTrue(e != null && LarNaColonia.receber(p) && !LarNaColonia.receber(p) && LarNaColonia.de(p).edificio().equals(e.id()), "um lar por pessoa");
			h.assertTrue(!LarNaColonia.livre(p.level()).id().equals(e.id()), "a casa deixa de estar vaga");
			for (LarNaColonia.Enfeite x : LarNaColonia.Enfeite.values())
				LarNaColonia.enfeitar(p, x);
			// A casa inteira numa área vazia do teste: o centro da cidade é escolhido para ela cair ali.
			BlockPos casa = h.absolutePos(new BlockPos(0, 1, 0)).above(40), centro = casa.offset(-e.cx(), 0, -e.cz());
			var v = LarNaColonia.pecas(centro, LarNaColonia.de(p));
			var area = AreaTeste.carregar(p.level(), casa.getX() - 6, casa.getZ() - 6, casa.getX() + 6, casa.getZ() + 6);
			try {
				LarNaColonia.arrumar(p.level(), centro, LarNaColonia.de(p));
				for (var a : v)
					h.assertTrue(p.level().getBlockState(a.pos()).is(a.estado().getBlock()), a.pos().subtract(casa).toShortString() + " devia ter " + a.estado());
				h.assertTrue(p.level().getBlockEntity(v.getFirst().pos()) instanceof SignBlockEntity s && s.getFrontText().getMessage(2, false).getString().equals(p.getGameProfile().name()), "o nome na entrada");
			} finally {
				for (var a : v)
					p.level().setBlock(a.pos(), Blocks.AIR.defaultBlockState(), 2 | 16);
				AreaTeste.soltar(p.level(), area);
			}
		} finally {
			p.level().setData(RegistroBonus.LARES, antes);
		}
	}

	/** Lê o desenho da cidade em memória, em coordenadas relativas ao centro. */
	private static BlockState desenho(Map<Long, Cidade.Quadra> quadras, BlockPos p) {
		int ox = p.getX() >> 4 << 4, oz = p.getZ() >> 4 << 4;
		return quadras.computeIfAbsent(BlockPos.asLong(ox, 0, oz), k -> Cidade.quadra(ox, oz)).ler(p.getX() - ox, p.getY(), p.getZ() - oz);
	}

	/** Pessoas e pontos dos serviços cabem nos prédios, e as peças do lar cabem em todas as casas que podem ser dadas. */
	private static void lugares(GameTestHelper h) {
		Map<Long, Cidade.Quadra> q = new HashMap<>();
		List<String> erros = new ArrayList<>();
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		try {
			List<Turno> todos = new ArrayList<>();
			for (Tarefa f : Tarefa.values())
				todos.add(Tarefas.criar(p, BlockPos.ZERO, f));
			todos.add(new Tarefas.Concerto(p, BlockPos.ZERO));
			for (Turno t : todos)
				for (Turno.Ponto a : t.pontos) {
					BlockPos b = BlockPos.containing(a.onde);
					BlockState s = desenho(q, b), cima = desenho(q, b.above());
					String nome = t.nome() + " ponto " + a.id + " em " + b.toShortString() + ": ";
					boolean certo = switch (a.pose) {
						case "DEITADO" -> s.getBlock() instanceof BedBlock;
						case "SENTADO" -> s.getBlock() instanceof StairBlock;
						default -> a.quem == 0 || s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty() && !desenho(q, b.below()).getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
					};
					if (!certo || !cima.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty())
						erros.add(nome + s.getBlock() + " / " + cima.getBlock());
				}
			int casas = 0;
			for (var e : Censo.moradias())
				if (e.variante() == 0 || e.variante() == 1 || e.variante() == 5) {
					casas++;
					if (casas % 9 != 0)
						continue; // uma amostra de todos os bairros
					for (var a : LarNaColonia.pecas(BlockPos.ZERO, new LarNaColonia.Lar(e.id(), "x", -1)))
						if (!desenho(q, a.pos()).canBeReplaced())
							erros.add("casa " + e.id() + " v" + e.variante() + ": " + a.estado().getBlock() + " bate em " + desenho(q, a.pos()).getBlock());
				}
			h.assertTrue(casas > 20, "casas que podem ser dadas: " + casas);
		} finally {
			p.level().getServer().getPlayerList().remove(p);
		}
		h.assertTrue(erros.isEmpty(), erros.size() + " problemas: " + erros.stream().limit(25).toList());
		h.succeed();
	}
}
