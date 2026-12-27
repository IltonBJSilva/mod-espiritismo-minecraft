package net.mcreator.modespiritismominecraft.espiritismo.vidas;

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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Recordacao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.leis.CadernoLeis;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Cenario;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Situacoes;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Testes das vidas passadas: o que se guarda, o que se esquece, quem volta e como cada história pode ser reparada. */
@EventBusSubscriber
public final class TestesVidas {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("leis_vidas_salvas", TestesVidas::salvas);
		TESTES.put("leis_vidas_renascer", TestesVidas::renascer);
		TESTES.put("leis_vidas_rostos", TestesVidas::rostos);
		TESTES.put("leis_vidas_historias", TestesVidas::historias);
		TESTES.put("leis_vidas_textos", TestesVidas::textos);
		TESTES.put("leis_vidas_esquecimento", TestesVidas::esquecimento);
		TESTES.put("leis_sem_mediunidade", TestesVidas::semMediunidade);
	}

	private TestesVidas() {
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
		var amb = event.registerEnvironment(id("amb_vidas"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 400, 0, true))));
	}

	private static ServerPlayer jogador(GameTestHelper h) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.snapTo(h.absolutePos(new BlockPos(1, 1, 1)).getBottomCenter());
		return p;
	}

	private static void sair(ServerPlayer p) {
		p.level().getServer().getPlayerList().remove(p);
	}

	private static String resumo(ServerPlayer p) {
		return Vidas.CODEC.encodeStart(p.registryAccess().createSerializationContext(NbtOps.INSTANCE), Vidas.de(p)).getOrThrow().toString();
	}

	/** Mundo antigo abre na primeira vida; sair, entrar e morrer não apagam nada; morrer não conta como vida nova. */
	private static void salvas(GameTestHelper h) {
		ServerPlayer p = jogador(h), q = null;
		try {
			var ops = p.registryAccess().createSerializationContext(NbtOps.INSTANCE);
			Vidas vazio = Vidas.CODEC.parse(ops, new CompoundTag()).getOrThrow();
			h.assertTrue(vazio.atual == 1 && vazio.almas.isEmpty() && vazio.passadas.isEmpty(), "sem dados: primeira vida");
			h.assertTrue(Vidas.de(p).atual == 1 && Vidas.de(p).almas.isEmpty(), "jogador antigo");
			for (Laco l : Laco.values())
				AcoesVidas.simular(p, l);
			Vidas.de(p).almas.getLast().x = -1234;
			String antes = resumo(p);
			var saida = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, p.registryAccess());
			p.saveWithoutId(saida);
			q = jogador(h);
			q.load(TagValueInput.create(ProblemReporter.DISCARDING, p.registryAccess(), saida.buildResult()));
			h.assertTrue(resumo(q).equals(antes), "sair e entrar: " + resumo(q));
			ServerPlayer d = new ServerPlayer(p.level().getServer(), p.level(), p.getGameProfile(), p.clientInformation());
			d.restoreFrom(p, false);
			net.neoforged.neoforge.event.EventHooks.onPlayerClone(d, p, true);
			h.assertTrue(resumo(d).equals(antes) && Vidas.de(d).atual == 7, "a morte não apaga nem conta vida: " + Vidas.de(d).atual);
			h.succeed();
		} finally {
			sair(p);
			if (q != null)
				sair(q);
		}
	}

	/** Renascer pelo caminho de verdade: guarda os laços, limpa o que era da vida antiga e traz pessoas de volta. */
	private static void renascer(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			int hoje = Cidades.dia(p.level());
			var c = CadernoLeis.de(p);
			c.vividas.add(new CadernoLeis.Vivida("pao", "levar", 41, hoje, hoje, CadernoLeis.FERIDA, 3));
			c.vividas.add(new CadernoLeis.Vivida("cafe", "roda", 42, hoje, hoje, CadernoLeis.VISTO, 1));
			Carteira.cobrar(p, Carteira.saldo(p) + 9);
			h.assertTrue(Carteira.divida(p) == 9, "devendo " + Carteira.divida(p));
			p.getData(RegistroConvivio.VINCULOS).de(777).aproximar(80);
			Planos.reencarnar(p);
			Vidas v = Vidas.de(p);
			h.assertTrue(Estados.get(p) == EstadoEspiritual.ENCARNADO_ESTAVEL && v.atual == 2 && v.passadas.size() == 1, "nova vida: " + v.atual);
			h.assertTrue(v.almas.stream().filter(a -> a.laco == Laco.DIVIDA).count() == 2, "dívida do pão e do conserto: " + resumo(p));
			h.assertTrue(v.presentes().size() == 2 && v.almas.stream().allMatch(a -> a.rostos.size() == 2 && !a.rostos.get(0).nome().equals(a.rostos.get(1).nome())), "voltam com outro nome");
			h.assertTrue(v.passadas.getFirst().linhas().size() >= 2, "resumo da vida: " + v.passadas);
			h.assertTrue(CadernoLeis.de(p).vividas.isEmpty() && p.getData(RegistroConvivio.VINCULOS).quantos() == 0 && Recordacao.conhecidos(p) == 0 && Carteira.divida(p) == 0, "recomeça sem o passado");
			Planos.reencarnar(p);
			v = Vidas.de(p);
			h.assertTrue(v.atual == 3 && v.almas.size() == 2 && v.almas.stream().allMatch(a -> a.rostos.size() == 3), "os mesmos Espíritos, terceiro rosto");
			h.succeed();
		} finally {
			sair(p);
		}
	}

	/** Quem foi namoro volta criança (com responsável) ou idoso; erros abertos têm vez, sem ocupar tudo; os tetos valem. */
	private static void rostos(GameTestHelper h) {
		RandomSource r = RandomSource.create(5);
		boolean crianca = false, idoso = false;
		for (int i = 0; i < 200; i++) {
			Vidas v = new Vidas();
			v.atual = 2;
			for (Laco l : Laco.values()) {
				Alma a = new Alma(l, "x", 50 + r.nextInt(40));
				Pessoa q = Pessoa.de(r.nextLong() >>> 8, "morador_f_2");
				a.rostos.add(new Alma.Rosto(1, q.nomeCompleto(), q.trabalho(), q.visual()));
				v.almas.add(a);
			}
			Renascimento.escolher(v, 10, r);
			h.assertTrue(v.presentes().size() == 3 && v.presentes().stream().filter(a -> a.laco.erro()).count() == 2, "dois acertos e um afeto");
			for (Alma a : v.almas)
				Renascimento.encarnar(v, a, r);
			for (Alma a : v.almas) {
				Pessoa q = a.pessoa();
				if (a.laco == Laco.NAMORO) {
					crianca |= q.crianca();
					idoso |= q.idoso();
					h.assertTrue(q.crianca() ? a.responsavel() != null && !a.responsavel().crianca() && q.idade() < 14 : q.idoso(), "só laço de família: " + a.visual);
				} else
					h.assertTrue(!q.crianca() && a.responsavel() == null, a.visual);
				h.assertTrue(a.id != 0 && !a.papel().isBlank(), "pessoa inteira");
			}
		}
		h.assertTrue(crianca && idoso, "as duas formas aparecem");
		h.succeed();
	}

	private static Quadro responder(Quadro q, String parte) {
		return q.opcoes().stream().filter(o -> o.texto().contains(parte)).findFirst().orElseThrow(() -> new IllegalStateException("sem opção " + parte + ": " + q.opcoes())).fazer().get();
	}

	private static Quadro passo(ServerPlayer p, Alma a) {
		return Historias.abrir(p, null, a);
	}

	/** Dívida, promessa e briga: dá para reparar, a outra pessoa não aceita de primeira e o erro nunca fecha a porta. */
	private static void historias(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			int hoje = Cidades.dia(p.level());
			// Dívida: dinheiro é recusado e não sai da carteira; o trabalho é aceito depois
			Alma d = AcoesVidas.simular(p, Laco.DIVIDA);
			d.etapa = Alma.CONHECER;
			responder(passo(p, d), "Como vai a oficina");
			Carteira.guardar(p, 20);
			int saldo = Carteira.saldo(p);
			responder(passo(p, d), "Tome este dinheiro");
			h.assertTrue(d.etapa == Alma.APROXIMAR && Carteira.saldo(p) == saldo && !d.paz, "dinheiro não compra a paz");
			responder(passo(p, d), "Posso trabalhar");
			h.assertTrue(d.etapa == Alma.ACEITAR && !d.paz && d.quando > hoje, "vai pensar antes");
			responder(passo(p, d), "martelo");
			h.assertTrue(d.paz && d.etapa == Alma.PAZ, "conta fechada");
			// Promessa: faltar magoa, mas dá nova chance; ir cumpre
			Alma m = AcoesVidas.simular(p, Laco.PROMESSA);
			m.etapa = Alma.APROXIMAR;
			responder(passo(p, m), "Venho. Amanhã");
			h.assertTrue(m.etapa == Alma.COMBINADO && m.quando == hoje + 1 && Reencontros.proxima(Vidas.de(p), hoje + 9) != m, "espera no lugar marcado");
			Reencontros.faltou(p, m, hoje + 2);
			h.assertTrue(m.etapa == Alma.APROXIMAR && !m.paz && passo(p, m).fala().contains("cadeiras vazias"), "tocou para as cadeiras vazias");
			responder(passo(p, m), "Eu devia ter vindo");
			responder(passo(p, m), "Ouvir a música");
			h.assertTrue(m.paz, "desta vez, voltou");
			// Briga: a desculpa não é aceita na hora
			Alma b = AcoesVidas.simular(p, Laco.CONFLITO);
			b.etapa = Alma.APROXIMAR;
			responder(passo(p, b), "Quem fala pelas costas");
			h.assertTrue(b.etapa == Alma.APROXIMAR && b.recusas == 1, "a briga continua");
			Quadro q = responder(passo(p, b), "peço desculpa");
			h.assertTrue(!b.paz && q.fala().contains("ainda não consigo"), "a pessoa é livre para não aceitar");
			responder(passo(p, b), "Preciso de mais um tempo");
			h.assertTrue(b.etapa == Alma.ACEITAR && !b.paz, "o jogador também é livre");
			responder(passo(p, b), "recomeçar");
			h.assertTrue(b.paz, "recomeço");
			// Afeto: a caixinha vem uma vez por vida
			Alma f = AcoesVidas.simular(p, Laco.FAMILIA);
			f.etapa = Alma.APROXIMAR;
			responder(passo(p, f), "Aceito o café");
			f.etapa = Alma.APROXIMAR;
			responder(passo(p, f), "Aceito o café");
			h.assertTrue(p.getInventory().countItem(RegistroVidas.CAIXINHA.get()) == 1, "uma caixinha por vida");
			h.succeed();
		} finally {
			sair(p);
		}
	}

	private static void texto(GameTestHelper h, String s) {
		h.assertTrue(s != null && s.indexOf('{') < 0 && s.indexOf('}') < 0 && s.length() < 700 && !s.contains("  "), "texto: " + s);
	}

	/** Passeia por todas as respostas, em todas as etapas, com muita gente: textos inteiros e nada do passado na fala. */
	private static void textos(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			for (Laco l : Laco.values())
				for (int i = 0; i < 24; i++) {
					Alma a = AcoesVidas.simular(p, l);
					String antes = a.rostos.getFirst().nome();
					for (int e : new int[]{Alma.CONHECER, Alma.APROXIMAR, Alma.ACEITAR, Alma.PAZ, Alma.COMBINADO}) {
						if (e == Alma.COMBINADO && l != Laco.PROMESSA)
							continue;
						a.etapa = e;
						a.recusas = i % 2;
						texto(h, Historias.chamado(a));
						Quadro q = passo(p, a);
						h.assertTrue(q.opcoes().size() >= 2, l + " etapa " + e);
						for (int k = 0; k < q.opcoes().size(); k++) {
							a.etapa = e;
							a.recusas = i % 2;
							Quadro x = passo(p, a).opcoes().get(k).fazer().get();
							for (String s : List.of(q.fala(), q.motivo(), q.opcoes().get(k).texto(), x.fala(), x.motivo())) {
								texto(h, s);
								h.assertTrue(!s.contains(antes) && !s.contains(a.como), "contou o passado: " + s);
							}
						}
					}
				}
			h.succeed();
		} finally {
			sair(p);
		}
	}

	private static final java.util.regex.Pattern ANUNCIA = java.util.regex.Pattern.compile("(?iu)esp[ií]rito|influ[eê]nci|influenci|vulto|presença|obsess|m[eé]diun|m[eé]dium|sussurr|desencarnad");

	private static void semAnuncio(GameTestHelper h, String s) {
		h.assertTrue(!ANUNCIA.matcher(s).find(), "anuncia Espírito a quem não percebe: " + s);
	}

	/** Quem não tem mediunidade só lida com gente encarnada: nenhuma fala, reflexão ou sensação denuncia um Espírito. */
	private static void semMediunidade(GameTestHelper h) {
		BlockPos o = h.absolutePos(BlockPos.ZERO);
		var area = AreaTeste.carregar(h.getLevel(), o.getX() - 16, o.getZ() - 16, o.getX() + 16, o.getZ() + 16);
		ServerPlayer p = jogador(h);
		p.snapTo(o.offset(9, 0, 9).getBottomCenter());
		h.runAfterDelay(40, () -> {
			try {
				h.assertTrue(Estados.encarnado(p) && Mediunidade.faculdades(p).isEmpty(), "jogador comum: " + Mediunidade.faculdades(p));
				for (var s : Situacoes.TODAS)
					s.falas().forEach(t -> semAnuncio(h, t));
				semAnuncio(h, Reencontros.SAUDADE);
				for (Laco l : Laco.values()) {
					Alma a = AcoesVidas.simular(p, l);
					semAnuncio(h, l.sensacao);
					semAnuncio(h, CaixinhaItem.sensacao(p));
					for (int e = Alma.CONHECER; e <= Math.max(Alma.PAZ, Alma.COMBINADO); e++) {
						if (e == Alma.COMBINADO && l != Laco.PROMESSA)
							continue;
						a.etapa = e;
						semAnuncio(h, Historias.chamado(a));
						Quadro q = passo(p, a);
						semAnuncio(h, q.fala() + q.motivo());
						for (int k = 0; k < q.opcoes().size(); k++) {
							a.etapa = e;
							Quadro x = passo(p, a).opcoes().get(k).fazer().get();
							semAnuncio(h, q.opcoes().get(k).texto() + x.fala() + x.motivo());
						}
					}
					a.etapa = Alma.APROXIMAR;
					semAnuncio(h, Reencontros.montar(p, Reencontros.lembra(p)).toString());
					boolean ok = false;
					for (int t = 0; t < 60 && !ok; t++)
						ok = Reencontros.encontrar(p, a, true);
					h.assertTrue(ok, "não armou " + l);
					Cenario c = Cenario.de(p);
					h.assertTrue(!Mediunidade.ehEspirito(c.principal()) && !c.principal().espirito() && (c.outro() == null || !c.outro().espirito()), "são pessoas encarnadas");
					Cenario.retirar(p);
				}
				h.succeed();
			} finally {
				Cenario.retirar(p);
				sair(p);
				AreaTeste.soltar(h.getLevel(), area);
			}
		});
	}

	/** Na Terra, nenhum nome, rosto ou fato antigo sai do servidor; em Espírito, tudo volta. */
	private static void esquecimento(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			Set<String> antigos = new HashSet<>();
			for (Laco l : Laco.values()) {
				Alma a = AcoesVidas.simular(p, l);
				a.etapa = Alma.APROXIMAR;
				antigos.add(a.rostos.getFirst().nome());
				antigos.add(a.como);
			}
			h.assertTrue(!Reencontros.lembra(p), "encarnado não se lembra");
			var t = Reencontros.montar(p, Reencontros.lembra(p));
			h.assertTrue(!t.lembra() && t.vidas().isEmpty() && t.gente().size() == 1 && t.gente().getFirst().laco() == -1 && t.gente().getFirst().rostos().size() == 1, "só quem está aqui agora");
			for (String s : antigos)
				h.assertTrue(!t.toString().contains(s) && !CaixinhaItem.sensacao(p).contains(s), "vazou: " + s);
			var tudo = Reencontros.montar(p, true);
			h.assertTrue(tudo.vidas().size() == 6 && tudo.gente().size() == 6 && antigos.stream().allMatch(s -> tudo.toString().contains(s)), "em Espírito, tudo volta");
			h.succeed();
		} finally {
			sair(p);
		}
	}
}
