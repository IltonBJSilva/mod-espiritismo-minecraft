package net.mcreator.modespiritismominecraft.espiritismo.narrativa.teste;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Catalogo;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Temas;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Trilhas;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Agenda;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.BlocosNarrativa.CaixaDoacoesBlock;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Diario;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.ItensNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Mapa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Mentoria;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.RegistroNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Zonas;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** GameTests da área "narrativa" (PROMPT V3, Fase 7) e da pesquisa por tema da biblioteca. Só registrados com o GameTest habilitado. */
@EventBusSubscriber
public final class TestesNarrativa {
	private static final Identifier ESTRUTURA_VAZIA = Identifier.withDefaultNamespace("empty");

	private record Teste(int maxTicks, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("nar_registros_e_conteudo", new Teste(20, TestesNarrativa::registrosEConteudo));
		TESTES.put("nar_historia_desfechos_diferentes", new Teste(20, TestesNarrativa::desfechosDiferentes));
		TESTES.put("nar_paciente_nao_ajuda_paciente", new Teste(20, TestesNarrativa::pacienteNaoAjudaPaciente));
		TESTES.put("nar_historia_requisitos", new Teste(20, TestesNarrativa::requisitos));
		TESTES.put("nar_agenda_horarios_e_participacao", new Teste(20, TestesNarrativa::agenda));
		TESTES.put("nar_mentoria_contextual", new Teste(20, TestesNarrativa::mentoria));
		TESTES.put("nar_diario_por_jogador", new Teste(20, TestesNarrativa::diario));
		TESTES.put("nar_itens_com_uso", new Teste(20, TestesNarrativa::itens));
		TESTES.put("nar_campanha_cooperativa", new Teste(20, TestesNarrativa::campanha));
		TESTES.put("nar_mapa_pontos_e_objetivo", new Teste(20, TestesNarrativa::mapa));
		TESTES.put("nar_biblioteca_busca_por_tema", new Teste(20, TestesNarrativa::temas));
	}

	private TestesNarrativa() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (!GameTestHooks.isGametestEnabled())
			return;
		event.register(Registries.TEST_FUNCTION, helper -> TESTES.forEach((nome, t) -> helper.register(id(nome), t.funcao())));
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> ambiente = event.registerEnvironment(id("narrativa_padrao"));
		TESTES.forEach((nome, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(ambiente, ESTRUTURA_VAZIA, t.maxTicks(), 0, true))));
	}

	private static Player jogador(GameTestHelper helper) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		Vec3 abs = helper.absoluteVec(new Vec3(0.5, 1, 0.5));
		player.setPos(abs.x, abs.y, abs.z);
		return player;
	}

	private static void estado(Player p, EstadoEspiritual e) {
		p.setData(Moralidade.ESTADO, e.ordinal());
	}

	/** Faz de conta que a espera da etapa já passou. */
	private static void esperar(Player p, String historia, long ticks) {
		DadosNarrativa.definir(p, "h:" + historia + ":desde", p.level().getGameTime() - ticks);
	}

	// ================================================================ Registros e integridade do conteúdo

	private static void registrosEConteudo(GameTestHelper helper) {
		for (String i : List.of("diario_jornada", "mapa_caminhos", "fichario_perguntas", "marcador_pagina", "cartao_acolhimento", "manta_repouso", "livro_consolo", "violao",
				"sinalizador_socorro", "quadro_avisos", "caixa_doacoes"))
			helper.assertTrue(BuiltInRegistries.ITEM.containsKey(id(i)), "item " + i + " não registrado");
		for (String b : List.of("quadro_avisos", "caixa_doacoes"))
			helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(id(b)), "bloco " + b + " não registrado");

		helper.assertTrue(Historias.TODAS.size() >= 6, "menos de 6 histórias");
		Set<String> perfis = new HashSet<>();
		for (Historias.Historia h : Historias.TODAS.values()) {
			Perfil p = Perfis.get(h.perfil());
			helper.assertTrue(p != null && Perfis.fixo(h.perfil()) && p.nomeado(), h.id() + ": perfil fixo ausente");
			helper.assertValueEqual(p.categoria(), Perfil.Categoria.GENERICO, h.id() + ": personagem de história é criado para o jogo");
			helper.assertFalse(Perfis.genericos().contains(p), h.id() + ": morador fixo não entra no sorteio dos genéricos");
			helper.assertTrue(Zonas.NOMES.containsKey(p.local()), h.id() + ": local desconhecido " + p.local());
			helper.assertTrue(perfis.add(h.perfil()), "perfil em duas histórias");
			helper.assertTrue(h.etapas().size() >= 3, h.id() + ": cadeia curta");
			helper.assertValueEqual(h.desfechos().size(), 3, h.id() + ": desfechos");
			for (int i = 1; i < h.desfechos().size(); i++)
				helper.assertTrue(h.desfechos().get(i - 1).minConfianca() > h.desfechos().get(i).minConfianca(), h.id() + ": desfechos fora de ordem");
			helper.assertTrue(h.referencia().contains("q.") || h.referencia().contains("cap"), h.id() + ": sem referência doutrinária");
			int max = 0, min = 0;
			for (Historias.Etapa e : h.etapas()) {
				helper.assertTrue(e.opcoes().size() >= 3, h.id() + ": etapa com poucas escolhas");
				int melhor = Integer.MIN_VALUE, pior = Integer.MAX_VALUE;
				for (Historias.Opcao o : e.opcoes()) {
					helper.assertFalse(o.texto().isBlank() || o.resposta().isBlank(), h.id() + ": opção vazia");
					if (o.item() != null)
						helper.assertTrue(BuiltInRegistries.ITEM.containsKey(id(o.item())), h.id() + ": item inexistente " + o.item());
					if (o.item() == null && o.visivel() == null) { // só as respostas sempre disponíveis contam para os limites
						melhor = Math.max(melhor, o.confianca());
						pior = Math.min(pior, o.confianca());
					}
				}
				max += melhor;
				min += pior;
				if (e.requisito() != null)
					switch (e.requisito().tipo()) {
						case AGENDA -> helper.assertTrue(Agenda.get(e.requisito().alvo()) != null, h.id() + ": evento inexistente");
						case LEU -> helper.assertTrue(Catalogo.get(e.requisito().alvo()) != null, h.id() + ": obra inexistente");
						case ITEM_OU_TEMPO -> helper.assertTrue(BuiltInRegistries.ITEM.containsKey(id(e.requisito().alvo())), h.id() + ": item inexistente");
						case TEMPO -> helper.assertTrue(e.requisito().n() > 0, h.id() + ": tempo");
					}
			}
			// Os três desfechos são alcançáveis só com respostas comuns (sem item e sem condição especial).
			helper.assertTrue(max >= Historias.CONFIANCA_ALTA, h.id() + ": melhor desfecho inalcançável");
			helper.assertTrue(min < 0, h.id() + ": desfecho difícil inalcançável");
			helper.assertTrue(h.reparacao().opcoes().stream().anyMatch(o -> o.confianca() > 0), h.id() + ": sem caminho de reparação");
			for (Historias.Desfecho d : h.desfechos())
				if (d.presente() != null)
					helper.assertTrue(BuiltInRegistries.ITEM.containsKey(id(d.presente())), h.id() + ": presente inexistente");
		}
		for (Agenda.Evento e : Agenda.EVENTOS)
			helper.assertTrue(Zonas.NOMES.containsKey(e.zona()), "agenda: zona desconhecida " + e.zona());
		for (Mentoria.Orientacao o : Mentoria.TODAS.values()) {
			helper.assertTrue(o.pergunta().endsWith("?"), "mentor deve perguntar: " + o.id());
			helper.assertFalse(o.referencia().isBlank(), "mentor sem referência: " + o.id());
		}
		helper.succeed();
	}

	// ================================================================ Histórias

	private static void desfechosDiferentes(GameTestHelper helper) {
		String h = "relogio_parado";
		Historias.Historia hist = Historias.get(h);
		// --- Jogador A: escuta e espera → melhor desfecho
		Player a = jogador(helper);
		int moral = Moralidade.get(a);
		helper.assertTrue(Estados.podeSocorrer(a), "jogador estável pode socorrer");
		helper.assertTrue(Historias.escolher(a, h, 0, 0, false), "primeira escolha");
		helper.assertValueEqual(Historias.etapa(a, hist), 1, "avançou");
		helper.assertFalse(Historias.escolher(a, h, 0, 0, false), "linha antiga do chat não vale duas vezes");
		helper.assertFalse(Historias.escolher(a, h, 1, 0, false), "a etapa seguinte respeita o tempo do morador");
		esperar(a, h, Historias.ESPERA);
		helper.assertFalse(Historias.escolher(a, h, 1, 3, false), "opção com item exige o item na mão");
		helper.assertTrue(Historias.escolher(a, h, 1, 0, false), "segunda escolha");
		esperar(a, h, Historias.ESPERA);
		helper.assertTrue(Historias.escolher(a, h, 2, 0, false), "terceira escolha");
		helper.assertTrue(Historias.concluida(a, hist), "história concluída");
		helper.assertValueEqual(Historias.desfecho(a, hist).id(), "aceitou", "desfecho de quem ouviu");
		helper.assertValueEqual(Moralidade.get(a), moral, "histórias não mexem na moralidade");

		// --- Jogador B: apressado → desfecho difícil, depois reparação
		Player b = jogador(helper);
		helper.assertFalse(Historias.iniciada(b, hist) || Historias.etapa(b, hist) != 0, "progresso é por jogador");
		helper.assertTrue(Historias.escolher(b, h, 0, 2, false), "B1");
		esperar(b, h, Historias.ESPERA);
		helper.assertTrue(Historias.escolher(b, h, 1, 1, false), "B2");
		esperar(b, h, Historias.ESPERA);
		helper.assertTrue(Historias.escolher(b, h, 2, 2, false), "B3");
		helper.assertValueEqual(Historias.desfecho(b, hist).id(), "fechou", "desfecho de quem apressou");
		helper.assertValueEqual(Moralidade.get(b), moral, "nem o desfecho difícil pune a moralidade");
		helper.assertTrue(Historias.algumaParaReparar(b), "há o que reparar");
		helper.assertFalse(Historias.escolher(b, h, 3, 0, false), "reparação só depois de um tempo");
		esperar(b, h, Historias.ESPERA_REPARACAO);
		helper.assertTrue(Historias.escolher(b, h, 3, 2, false), "resposta dura é aceita, mas não repara");
		helper.assertTrue(Historias.algumaParaReparar(b), "continua em aberto (sem bloqueio permanente)");
		esperar(b, h, Historias.ESPERA_REPARACAO);
		helper.assertTrue(Historias.escolher(b, h, 3, 0, false), "reparação");
		helper.assertValueEqual(Historias.desfecho(b, hist).id(), "aos_poucos", "reparada: desfecho intermediário");
		helper.assertFalse(Historias.algumaParaReparar(b), "reparada");

		// --- Jogador C: meio-termo
		Player c = jogador(helper);
		Historias.escolher(c, h, 0, 0, false);
		esperar(c, h, Historias.ESPERA);
		Historias.escolher(c, h, 1, 2, false);
		esperar(c, h, Historias.ESPERA);
		Historias.escolher(c, h, 2, 2, false);
		helper.assertValueEqual(Historias.desfecho(c, hist).id(), "aos_poucos", "desfecho intermediário");
		helper.assertValueEqual(Historias.vinculo(5), "confia em você", "vínculo em palavras");
		helper.succeed();
	}

	private static void pacienteNaoAjudaPaciente(GameTestHelper helper) {
		Player p = jogador(helper);
		estado(p, EstadoEspiritual.EM_TRATAMENTO);
		helper.assertFalse(Estados.podeSocorrer(p), "em tratamento não socorre");
		for (Historias.Historia h : Historias.TODAS.values())
			if (h.assistencia()) {
				helper.assertFalse(Historias.escolher(p, h.id(), 0, 0, false), h.id() + ": paciente não ajuda paciente");
				helper.assertValueEqual(Historias.etapa(p, h), 0, h.id() + ": não avançou");
			}
		helper.assertTrue(Historias.TODAS.values().stream().filter(Historias.Historia::assistencia).count() >= 3, "histórias de assistência");
		// Convivência com um trabalhador continua possível — e quem está em tratamento tem uma resposta só sua.
		Historias.Historia pressa = Historias.get("pressa_de_curar");
		helper.assertFalse(pressa.assistencia(), "conversa com trabalhador não é assistência");
		helper.assertTrue(Historias.escolher(p, pressa.id(), 0, 3, false), "resposta de quem também é paciente");
		helper.assertValueEqual(Historias.confianca(p, pressa), 3, "confiança");
		Player estavel = jogador(helper);
		helper.assertFalse(Historias.escolher(estavel, pressa.id(), 0, 3, false), "resposta exclusiva de quem está em cuidado");
		// Moralidade baixa também impede assumir o socorro.
		Moralidade.set(estavel, Moralidade.BAIXA);
		helper.assertFalse(Historias.escolher(estavel, "janela_acesa", 0, 0, false), "moral muito baixa: ainda não socorre");
		Moralidade.set(estavel, 50);
		helper.assertTrue(Historias.escolher(estavel, "janela_acesa", 0, 0, false), "estável socorre");
		helper.succeed();
	}

	private static void requisitos(GameTestHelper helper) {
		Player p = jogador(helper);
		// Agenda: a 2ª etapa de Marina pede a participação na prece do crepúsculo.
		helper.assertTrue(Historias.escolher(p, "janela_acesa", 0, 0, false), "início");
		helper.assertFalse(Historias.escolher(p, "janela_acesa", 1, 0, false), "sem ter ido à prece, não avança");
		Agenda.Evento prece = Agenda.get("prece_crepusculo");
		for (int v = 0; v < 40 && !Agenda.participouHoje(p, prece, 7); v++)
			Agenda.presenca(p, prece, 7, v, 0);
		helper.assertTrue(Historias.escolher(p, "janela_acesa", 1, 0, false), "depois da prece, avança");
		// Leitura: Olavo pede um trecho de O Livro dos Médiuns.
		helper.assertTrue(Historias.escolher(p, "duas_colunas", 0, 0, false), "início Olavo");
		helper.assertFalse(Historias.escolher(p, "duas_colunas", 1, 0, false), "sem ler, não avança");
		Catalogo.Obra lm = Catalogo.get("o_livro_dos_mediuns");
		BibliotecaApi.registrarLeitura(p, lm.id(), lm.secoes().get(0).id());
		helper.assertTrue(Historias.escolher(p, "duas_colunas", 1, 0, false), "depois de ler, avança");
		// Item: o agasalho entregue a Dalva é consumido; sem ele, basta esperar (nunca é obrigatório).
		helper.assertTrue(Historias.escolher(p, "linha_e_agulha", 0, 0, false), "início Dalva");
		helper.assertFalse(Historias.escolher(p, "linha_e_agulha", 1, 0, false), "sem item e sem tempo");
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RegistroItens.AGASALHO.get(), 2));
		helper.assertTrue(Historias.escolher(p, "linha_e_agulha", 1, 1, false), "entrega o agasalho");
		helper.assertValueEqual(p.getItemInHand(InteractionHand.MAIN_HAND).getCount(), 1, "agasalho consumido");
		Player q = jogador(helper);
		Historias.escolher(q, "linha_e_agulha", 0, 0, false);
		esperar(q, "linha_e_agulha", Historias.ESPERA * 2);
		helper.assertTrue(Historias.escolher(q, "linha_e_agulha", 1, 0, false), "sem item, com tempo");
		helper.succeed();
	}

	// ================================================================ Agenda

	private static void agenda(GameTestHelper helper) {
		helper.assertTrue(Agenda.atual(0) == null, "às 6h00 não há atividade");
		helper.assertValueEqual(Agenda.atual(600).id(), "recepcao", "manhã");
		helper.assertValueEqual(Agenda.atual(24000L * 3 + 12500).id(), "prece_crepusculo", "entardecer de outro dia");
		helper.assertTrue(Agenda.atual(20000) == null, "madrugada livre");
		helper.assertValueEqual(Agenda.hora(0), "6h00", "hora");
		helper.assertValueEqual(Agenda.hora(12000), "18h00", "hora");
		helper.assertValueEqual(Agenda.hora(13500), "19h30", "hora");
		helper.assertValueEqual(Agenda.proximo(20000).id(), "recepcao", "próxima dá a volta no dia");
		for (int i = 1; i < Agenda.EVENTOS.size(); i++)
			helper.assertTrue(Agenda.EVENTOS.get(i - 1).fim() <= Agenda.EVENTOS.get(i).inicio(), "atividades sobrepostas");
		helper.assertTrue(Agenda.EVENTOS.size() >= 6, "poucas atividades");

		Player p = jogador(helper);
		int moral = Moralidade.get(p);
		Agenda.Evento prece = Agenda.get("prece_crepusculo");
		int falas = Agenda.falas(prece, 0).size();
		for (int v = 0; v < falas * Agenda.PASSO; v++)
			helper.assertFalse(Agenda.presenca(p, prece, 0, v, 0), "ainda ouvindo (" + v + ")");
		helper.assertFalse(Agenda.participouHoje(p, prece, 0), "só conta quem fica até o fim");
		helper.assertTrue(Agenda.presenca(p, prece, 0, falas * Agenda.PASSO, 0), "participação concluída");
		helper.assertTrue(Agenda.participouHoje(p, prece, 0) && DadosNarrativa.tem(p, "agenda:prece_crepusculo"), "registrada");
		helper.assertValueEqual(DadosNarrativa.valor(p, "agenda_total", 0), 1L, "total");
		helper.assertValueEqual(Moralidade.get(p), moral, "prece não é moeda de moralidade");
		Agenda.presenca(p, prece, 0, falas * Agenda.PASSO, 0);
		helper.assertValueEqual(DadosNarrativa.valor(p, "agenda_total", 0), 1L, "uma vez por dia");
		Agenda.presenca(p, prece, 1, falas * Agenda.PASSO, 1);
		helper.assertValueEqual(DadosNarrativa.valor(p, "agenda_total", 0), 2L, "no dia seguinte conta de novo");
		helper.assertTrue(DadosNarrativa.tem(p, "agenda:em_grupo"), "participação com outro jogador");

		// Estudo em grupo registra o módulo do dia (conhecimento).
		Agenda.Evento estudo = Agenda.get("estudo");
		Trilhas.Modulo m = Agenda.moduloDoDia(4);
		helper.assertFalse(Agenda.moduloDoDia(5).id().equals(m.id()), "o tema muda a cada dia");
		int conhecimento = BibliotecaApi.conhecimento(p);
		Agenda.presenca(p, estudo, 4, Agenda.falas(estudo, 4).size() * Agenda.PASSO, 0);
		helper.assertTrue(BibliotecaApi.progresso(p).concluiu(m.id()), "módulo estudado em grupo");
		helper.assertTrue(BibliotecaApi.conhecimento(p) > conhecimento, "conhecimento");
		helper.assertTrue(Agenda.falas(Agenda.get("palestra"), 2).size() >= 3, "palestra tem conteúdo");

		// Moradores: só genéricos (um em cada três) vão à atividade; nomeados e pacientes ficam.
		helper.assertValueEqual(Agenda.zonaParaMorador(Perfis.get("bento"), 3, 12500), "praca", "morador vai à prece");
		helper.assertTrue(Agenda.zonaParaMorador(Perfis.get("bento"), 4, 12500) == null, "nem todos vão");
		helper.assertTrue(Agenda.zonaParaMorador(Perfis.get("clarencio"), 3, 12500) == null, "nomeado fica no posto");
		helper.assertTrue(Agenda.zonaParaMorador(Perfis.get("horacio"), 3, 12500) == null, "morador de história fica onde o jogador o encontra");
		helper.assertTrue(Agenda.zonaParaMorador(Perfis.get("bento"), 3, 20000) == null, "sem atividade, rotina normal");
		helper.assertValueEqual(Agenda.programacao(p, 12500).size(), Agenda.EVENTOS.size(), "programação");
		helper.succeed();
	}

	// ================================================================ Mentoria

	private static void mentoria(GameTestHelper helper) {
		Player p = jogador(helper);
		helper.assertValueEqual(Mentoria.proxima(p).id(), "boas_vindas", "primeira orientação");
		helper.assertValueEqual(Mentoria.tickAuto(p).id(), "boas_vindas", "o mentor se apresenta");
		helper.assertTrue(Mentoria.tickAuto(p) == null, "não fala de novo em seguida");
		helper.assertFalse("boas_vindas".equals(Mentoria.proxima(p) == null ? "" : Mentoria.proxima(p).id()), "cada orientação uma única vez");
		// Contexto: moralidade baixa muda o que é oportuno.
		Moralidade.set(p, 25);
		helper.assertValueEqual(Mentoria.proxima(p).id(), "moral_baixa", "orientação contextual");
		// Um marco encurta a espera, mas nunca abaixo do mínimo.
		DadosNarrativa.marcar(p, "mentor_marco");
		helper.assertTrue(Mentoria.tickAuto(p) == null, "intervalo mínimo respeitado mesmo com marco");
		Moralidade.limparRecarga(p, "mentoria_min");
		helper.assertValueEqual(Mentoria.tickAuto(p).id(), "moral_baixa", "depois do mínimo, o marco libera");
		// Pedido do jogador: recebe a próxima ou uma reflexão; pedir de novo em seguida não repete.
		Moralidade.set(p, 50);
		helper.assertTrue(Mentoria.consultar(p), "consulta");
		helper.assertFalse(Mentoria.consultar(p), "sem insistência imediata");
		helper.assertValueEqual(Mentoria.recebidas(p).size(), 2, "orientações guardadas para o Diário");
		// Silêncio: o mentor respeita quem não quer ouvir.
		Player q = jogador(helper);
		helper.assertTrue(Mentoria.alternarSilencio(q), "silêncio ligado");
		helper.assertTrue(Mentoria.tickAuto(q) == null, "em silêncio não fala sozinho");
		helper.assertTrue(Mentoria.consultar(q), "mas responde a quem pede");
		// Estados diferentes, orientações diferentes.
		Player r = jogador(helper);
		DadosNarrativa.marcar(r, "mentor:boas_vindas");
		estado(r, EstadoEspiritual.EM_TRATAMENTO);
		helper.assertValueEqual(Mentoria.proxima(r).id(), "tratamento", "em tratamento");
		estado(r, EstadoEspiritual.PRONTO_PARA_REENCARNAR);
		helper.assertValueEqual(Mentoria.proxima(r).id(), "reencarnar", "pronto para reencarnar");
		helper.succeed();
	}

	// ================================================================ Diário

	@SuppressWarnings("deprecation")
	private static void diario(GameTestHelper helper) {
		Player p = jogador(helper);
		List<Diario.Pagina> paginas = Diario.montar(p);
		helper.assertValueEqual(paginas.size(), 9, "páginas do diário");
		for (String t : List.of(Diario.JORNADA, Diario.DESCOBERTAS, Diario.PERSONAGENS, Diario.ESTUDOS, Diario.ESTADOS, Diario.HISTORIAS, Diario.COMUNIDADE, Diario.MENTOR, Diario.REFLEXOES))
			helper.assertTrue(paginas.stream().anyMatch(x -> x.titulo().equals(t) && !x.linhas().isEmpty()), "página " + t);
		// Lê os dados que já existem: memória da população, biblioteca, histórias, agenda.
		net.mcreator.modespiritismominecraft.espiritismo.populacao.Memoria.marcar(p, "conheceu:clarencio");
		Catalogo.Obra le = Catalogo.get("o_livro_dos_espiritos");
		BibliotecaApi.registrarLeitura(p, le.id(), le.secoes().get(0).id());
		Historias.escolher(p, "pressa_de_curar", 0, 0, false);
		helper.assertTrue(DadosNarrativa.anotar(p, "  Estudar com §ccalma\n  "), "reflexão guardada");
		helper.assertFalse(DadosNarrativa.anotar(p, "   "), "reflexão vazia não entra");
		String tudo = String.join("\n", Diario.montar(p).stream().flatMap(x -> x.linhas().stream()).toList());
		helper.assertTrue(tudo.contains("Ministro Clarêncio"), "personagem encontrado");
		helper.assertTrue(tudo.contains(le.titulo()), "obra estudada");
		helper.assertTrue(tudo.contains("A pressa de curar"), "história em andamento");
		helper.assertTrue(tudo.contains("Estudar com ccalma"), "reflexão limpa (sem código de formatação nem quebra)");
		helper.assertFalse(tudo.toLowerCase().contains("ranking"), "sem ranking");
		// Limites e privacidade: por jogador.
		for (int i = 0; i < DadosNarrativa.MAX_REFLEXOES + 5; i++)
			DadosNarrativa.anotar(p, "nota " + i + " " + "x".repeat(300));
		helper.assertValueEqual(DadosNarrativa.de(p).reflexoes().size(), DadosNarrativa.MAX_REFLEXOES, "limite de reflexões");
		helper.assertTrue(DadosNarrativa.de(p).reflexoes().stream().allMatch(s -> s.length() <= DadosNarrativa.MAX_TEXTO), "limite de tamanho");
		helper.assertTrue(DadosNarrativa.apagarReflexao(p, 0) && !DadosNarrativa.apagarReflexao(p, 999), "apagar");
		Player outro = jogador(helper);
		helper.assertTrue(DadosNarrativa.de(outro).reflexoes().isEmpty(), "diário é por jogador");
		// Persistência: o codec guarda e recupera tudo.
		var nbt = DadosNarrativa.CODEC.encodeStart(NbtOps.INSTANCE, DadosNarrativa.de(p)).getOrThrow();
		DadosNarrativa lido = DadosNarrativa.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow();
		helper.assertValueEqual(lido.reflexoes(), DadosNarrativa.de(p).reflexoes(), "reflexões persistidas");
		helper.assertTrue(lido.tem("h:pressa_de_curar:iniciada") || lido.valor("h:pressa_de_curar:etapa", 0) == 1, "progresso persistido");
		// Estados vividos: o gancho de mudança de estado registra (com jogador de servidor).
		ServerPlayer sp = helper.makeMockServerPlayerInLevel();
		try {
			Estados.forcar(sp, EstadoEspiritual.EM_NOSSO_LAR, "teste");
			Estados.forcar(sp, EstadoEspiritual.EM_TRATAMENTO, "teste");
			helper.assertTrue(DadosNarrativa.tem(sp, "estado:EM_NOSSO_LAR") && DadosNarrativa.tem(sp, "estado:EM_TRATAMENTO"), "estados vividos registrados");
			List<Diario.Pagina> pg = Diario.montar(sp);
			helper.assertTrue(pg.get(4).linhas().stream().anyMatch(s -> s.contains("Em tratamento") && s.contains("(agora)")), "estado atual no diário");
			helper.assertTrue(pg.get(1).linhas().get(0).startsWith("#Descobertas"), "descobertas listadas");
		} finally {
			helper.getLevel().getServer().getPlayerList().remove(sp);
		}
		helper.succeed();
	}

	// ================================================================ Itens

	private static void itens(GameTestHelper helper) {
		Player p = jogador(helper);
		// Cartão de acolhimento: a rede encaminha conforme a necessidade.
		helper.assertValueEqual(ItensNarrativa.servicoIndicado(EstadoEspiritual.EM_TRATAMENTO, false)[1], "hospital", "em tratamento → repouso");
		helper.assertValueEqual(ItensNarrativa.servicoIndicado(EstadoEspiritual.RECEM_DESENCARNADO, false)[1], "chegada", "recém-chegado → recepção");
		helper.assertValueEqual(ItensNarrativa.servicoIndicado(EstadoEspiritual.EM_NOSSO_LAR, true)[1], "regeneracao", "firme → trabalho voluntário");
		helper.assertValueEqual(ItensNarrativa.servicoIndicado(EstadoEspiritual.EM_NOSSO_LAR, false)[1], "biblioteca", "ainda não → estudo");
		// Fichário: pergunta pendente, resposta certa vira conhecimento uma vez.
		List<Catalogo.Pergunta> perguntas = ItensNarrativa.perguntas();
		helper.assertTrue(perguntas.size() >= 10, "fichas");
		int i = ItensNarrativa.sortearPergunta(p);
		helper.assertTrue(i >= 0 && i < perguntas.size(), "sorteio");
		Catalogo.Pergunta q = perguntas.get(i);
		int c0 = BibliotecaApi.conhecimento(p);
		helper.assertFalse(ItensNarrativa.responderFicha(p, i, (q.correta() + 1) % q.opcoes().size()), "resposta errada");
		helper.assertValueEqual(BibliotecaApi.conhecimento(p), c0, "errar não tira nem dá");
		helper.assertTrue(ItensNarrativa.responderFicha(p, i, q.correta()), "resposta certa");
		helper.assertValueEqual(BibliotecaApi.conhecimento(p), c0 + 2, "conhecimento");
		helper.assertFalse(ItensNarrativa.responderFicha(p, 9999, 0) || ItensNarrativa.responderFicha(p, i, 99), "índices inválidos");
		// Marcador: aponta a obra em leitura.
		helper.assertTrue(ItensNarrativa.obraEmLeitura(p) == null, "sem leitura, sem marcador");
		Catalogo.Obra le = Catalogo.get("o_livro_dos_espiritos");
		BibliotecaApi.registrarLeitura(p, le.id(), le.secoes().get(0).id());
		helper.assertValueEqual(ItensNarrativa.obraEmLeitura(p), le.id(), "marcador na obra em leitura");
		// Manta: descanso alivia um pouco, com recarga; não mexe na moralidade.
		int moral = Moralidade.get(p);
		Perturbacao.set(p, 30);
		helper.assertTrue(ItensNarrativa.MantaItem.repousar(p), "repouso");
		helper.assertValueEqual(Perturbacao.get(p), 30 - ItensNarrativa.MantaItem.ALIVIO, "alívio do descanso");
		helper.assertFalse(ItensNarrativa.MantaItem.repousar(p), "recarga");
		helper.assertValueEqual(Perturbacao.get(p), 30 - ItensNarrativa.MantaItem.ALIVIO, "sem efeito repetido");
		helper.assertValueEqual(Moralidade.get(p), moral, "itens não dão moralidade por uso próprio");
		// Livro de consolo: mensagens em sequência, todas com referência.
		String m1 = ItensNarrativa.LivroConsoloItem.proximaMensagem(p), m2 = ItensNarrativa.LivroConsoloItem.proximaMensagem(p);
		helper.assertFalse(m1.equals(m2), "mensagens variam");
		for (String s : ItensNarrativa.CONSOLO)
			helper.assertTrue(s.contains("(") && (s.contains("q.") || s.contains("cap.")), "mensagem sem referência: " + s);
		helper.assertValueEqual(ItensNarrativa.MELODIA.length, 15, "melodia");
		helper.succeed();
	}

	// ================================================================ Campanha cooperativa

	private static void campanha(GameTestHelper helper) {
		ServerLevel l = helper.getLevel();
		ServerLevel ow = l.getServer().overworld();
		Map<String, Long> antes = new HashMap<>(ow.getData(RegistroNarrativa.CAMPANHA));
		try {
			ow.setData(RegistroNarrativa.CAMPANHA, new HashMap<>());
			Player a = jogador(helper), b = jogador(helper);
			for (int i = 0; i < CaixaDoacoesBlock.META - 1; i++)
				helper.assertFalse(CaixaDoacoesBlock.doar(l, i % 2 == 0 ? a : b, 3), "campanha ainda aberta");
			helper.assertValueEqual(CaixaDoacoesBlock.total(l), (long) CaixaDoacoesBlock.META - 1, "soma das doações de todos");
			helper.assertValueEqual(CaixaDoacoesBlock.participantes(l), 2, "participantes");
			helper.assertTrue(CaixaDoacoesBlock.doar(l, b, 3), "a doação que completa a campanha");
			helper.assertValueEqual(CaixaDoacoesBlock.total(l), 0L, "nova campanha começa do zero");
			helper.assertValueEqual(CaixaDoacoesBlock.campanha(l).get("numero"), 1L, "campanhas concluídas");
			helper.assertValueEqual(DadosNarrativa.valor(a, "doacoes", 0) + DadosNarrativa.valor(b, "doacoes", 0), (long) CaixaDoacoesBlock.META, "doações por jogador (privado)");
			helper.assertValueEqual(DadosNarrativa.valor(b, "campanhas", 0), 1L, "quem completou");
			helper.assertTrue(CaixaDoacoesBlock.campanha(l).keySet().stream().noneMatch(k -> k.startsWith("c:")), "nomes não ficam guardados depois");
		} finally {
			ow.setData(RegistroNarrativa.CAMPANHA, antes);
		}
		helper.succeed();
	}

	// ================================================================ Mapa

	@SuppressWarnings("deprecation")
	private static void mapa(GameTestHelper helper) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		try {
			BlockPos base = helper.absolutePos(new BlockPos(1, 1, 1));
			p.snapTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0F, 0F);
			int antes = Mapa.pontos(p, false).size();
			BlockPos centro = base.offset(200, 0, 0);
			helper.assertTrue(MapaAcesso.guardar(p, "centro", centro), "lugar novo anotado");
			helper.assertFalse(MapaAcesso.guardar(p, "centro", centro.offset(10, 0, 10)), "o mesmo lugar não entra duas vezes");
			helper.assertTrue(MapaAcesso.guardar(p, "especial", base.offset(0, 0, 900)), "outro lugar");
			List<Mapa.Ponto> pontos = Mapa.pontos(p, false);
			helper.assertValueEqual(pontos.size(), antes + 2, "pontos conhecidos");
			helper.assertTrue(pontos.stream().anyMatch(x -> x.tipo() == Mapa.ESPECIAL) && pontos.stream().anyMatch(x -> x.tipo() == Mapa.CENTRO), "tipos");
			helper.assertFalse(Mapa.marcarObjetivo(p, base.offset(5000, 0, 5000).asLong()), "ponto fora do mapa é recusado (servidor valida)");
			helper.assertTrue(Mapa.marcarObjetivo(p, centro.asLong()), "objetivo marcado");
			helper.assertValueEqual(Objetivo.get(p), centro, "seta do HUD aponta o lugar");
			helper.assertFalse(Mapa.titulo(helper.getLevel()).isBlank(), "título");
		} finally {
			Objetivo.limpar(p);
			helper.getLevel().getServer().getPlayerList().remove(p);
		}
		helper.succeed();
	}

	/** Acesso de teste ao método de pacote {@code Mapa.guardar}. */
	private static final class MapaAcesso {
		static boolean guardar(Player p, String tipo, BlockPos pos) {
			return Mapa.guardarLugar(p, tipo, pos);
		}
	}

	// ================================================================ Biblioteca: pesquisa por tema

	private static void temas(GameTestHelper helper) {
		Temas.Resultado r = Temas.buscar("Reencarnação");
		helper.assertTrue(r.tema() != null && r.tema().id().equals("reencarnacao"), "tema pronto");
		helper.assertTrue(r.termos().stream().anyMatch(t -> t.id().equals("reencarnacao")), "cruza com o glossário");
		helper.assertTrue(r.modulos().stream().anyMatch(m -> m.id().equals("reencarnacao")), "cruza com as trilhas");
		helper.assertFalse(r.secoes().isEmpty(), "cruza com as obras");
		for (String s : r.secoes()) {
			String[] partes = s.split("/");
			helper.assertTrue(Catalogo.get(partes[0]) != null && Catalogo.get(partes[0]).secao(partes[1]) != null, "seção inexistente: " + s);
		}
		helper.assertValueEqual(Temas.buscar("reencarnacao").total(), r.total(), "ignora acentos");
		helper.assertValueEqual(Temas.buscar("REENCARNAÇÃO").total(), r.total(), "ignora maiúsculas");
		helper.assertTrue(Temas.buscar("xy").vazio(), "consulta curta demais");
		helper.assertTrue(Temas.buscar("zzzqqqxyz").vazio(), "sem resultado");
		helper.assertTrue(Temas.buscar("perispírito").termos().stream().anyMatch(t -> t.id().equals("perispirito")), "busca livre");
		helper.assertTrue(Temas.tema("mediunidade") != null && Temas.tema("caridade") != null && Temas.tema("sono") != null, "temas do prompt");
		for (Temas.Tema t : Temas.TEMAS.values())
			helper.assertTrue(Temas.buscar(t.nome()).total() >= 2, "tema sem conteúdo cruzado: " + t.nome());
		helper.assertTrue(Temas.TEMAS.size() >= 12, "temas prontos");
		helper.succeed();
	}
}
