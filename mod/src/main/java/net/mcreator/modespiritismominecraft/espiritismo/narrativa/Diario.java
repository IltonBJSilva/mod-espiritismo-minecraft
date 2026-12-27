package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Catalogo;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.ProgressoBiblioteca;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Trilhas;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Memoria;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.PopulacaoApi;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Zonas;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Diário de Jornada (PROMPT V3 §19.10): reúne, por jogador, o que já existe espalhado pelo mod — conquistas
 * (descobertas), memória dos NPCs (personagens encontrados), progresso da Biblioteca (obras estudadas), estados
 * espirituais vividos, histórias pessoais, atividades da agenda, orientações do mentor — e as reflexões que o próprio
 * jogador escreve. O servidor monta as páginas ({@link #montar}) e as envia prontas; o cliente só mostra.
 * <p>
 * Não há pontuação de virtude nem comparação entre jogadores: o diário é privado.
 * <p>
 * Marcadores de linha (primeiro caractere): {@code #} título, {@code ~} nota em cinza, {@code +} destaque, {@code >} citação/azul.
 */
public final class Diario {
	private Diario() {
	}

	public record Pagina(String titulo, List<String> linhas) {
	}

	public static final String JORNADA = "Jornada", DESCOBERTAS = "Descobertas", PERSONAGENS = "Personagens", ESTUDOS = "Estudos", ESTADOS = "Estados vividos",
			HISTORIAS = "Histórias", COMUNIDADE = "Comunidade", MENTOR = "Orientações", REFLEXOES = "Reflexões";

	private static final Map<EstadoEspiritual, String[]> NOMES_ESTADOS = new EnumMap<>(EstadoEspiritual.class);

	static {
		NOMES_ESTADOS.put(EstadoEspiritual.ENCARNADO_ESTAVEL, new String[]{"Encarnado", "a vida no corpo, com suas provas e oportunidades"});
		NOMES_ESTADOS.put(EstadoEspiritual.ENCARNADO_PERTURBADO, new String[]{"Encarnado, em perturbação", "um período de desequilíbrio que pede prece, estudo e ajuda"});
		NOMES_ESTADOS.put(EstadoEspiritual.DESENCARNANDO, new String[]{"A passagem", "a morte do corpo; o Espírito continua"});
		NOMES_ESTADOS.put(EstadoEspiritual.RECEM_DESENCARNADO, new String[]{"Recém-desencarnado", "a confusão dos primeiros momentos (LE, q. 163 a 165)"});
		NOMES_ESTADOS.put(EstadoEspiritual.EM_ACOLHIMENTO, new String[]{"Em acolhimento", "recebido por quem socorre, sem cobrança"});
		NOMES_ESTADOS.put(EstadoEspiritual.EM_NOSSO_LAR, new String[]{"Morador de Nosso Lar", "estudo, trabalho e convivência na colônia"});
		NOMES_ESTADOS.put(EstadoEspiritual.EM_TRATAMENTO, new String[]{"Em tratamento", "tempo de se refazer antes de servir"});
		NOMES_ESTADOS.put(EstadoEspiritual.EM_VISITA_ASSISTIDA, new String[]{"Visita durante o sono", "a emancipação da alma no sono (LE, q. 400 a 412)"});
		NOMES_ESTADOS.put(EstadoEspiritual.NO_UMBRAL_ORIENTADO, new String[]{"No Umbral, em serviço", "lúcido, numa região de sofrimento"});
		NOMES_ESTADOS.put(EstadoEspiritual.NO_UMBRAL_PERTURBADO, new String[]{"No Umbral, perturbado", "sofrimento que não é condenação: há socorro"});
		NOMES_ESTADOS.put(EstadoEspiritual.EM_RESGATE, new String[]{"Em resgate", "acompanhado por socorristas, por escolha própria"});
		NOMES_ESTADOS.put(EstadoEspiritual.PRONTO_PARA_REENCARNAR, new String[]{"Pronto para reencarnar", "preparando uma nova existência"});
		NOMES_ESTADOS.put(EstadoEspiritual.REENCARNANDO, new String[]{"Reencarnando", "o retorno à vida corporal (LE, q. 166 e seguintes)"});
	}

	public static String nomeEstado(EstadoEspiritual e) {
		String[] n = NOMES_ESTADOS.get(e);
		return n == null ? e.name() : n[0];
	}

	/** Monta todas as páginas do diário do jogador. Só leitura (não altera nada). */
	public static List<Pagina> montar(Player p) {
		List<Pagina> paginas = new ArrayList<>();
		DadosNarrativa d = DadosNarrativa.de(p);
		Memoria mem = Memoria.de(p);
		ProgressoBiblioteca prog = BibliotecaApi.progresso(p);
		EstadoEspiritual estado = Estados.get(p);

		// ---------------------------------------------------------------- Jornada (resumo)
		List<String> l = new ArrayList<>();
		l.add("#Onde você está");
		l.add(nomeEstado(estado) + ": " + NOMES_ESTADOS.get(estado)[1] + ".");
		l.add("#Caminhos em andamento");
		l.add("Jornada espiritual: " + Jornada.objetivo(Jornada.etapa(p)));
		int rc = PopulacaoApi.etapaRecemChegado(p);
		if (mem.tem("chegou:nosso_lar"))
			l.add("Recém-chegado a Nosso Lar: etapa " + Math.min(rc + 1, 8) + " de 8.");
		int am = PopulacaoApi.etapaAmelie(p);
		if (mem.tem("conheceu:" + Perfis.AMELIE))
			l.add("Com Amélie Boudet: " + (am >= 4 ? "concluído." : "etapa " + (am + 1) + " de 4."));
		for (Historias.Historia h : Historias.TODAS.values())
			if (Historias.iniciada(p, h) && !Historias.concluida(p, h))
				l.add("História \"" + h.titulo() + "\": em andamento (procure " + nome(h.perfil()) + ").");
		l.add("#Em números (só para você)");
		l.add("Personagens conhecidos: " + mem.quantas("conheceu:") + " · Obras abertas: " + prog.lidas().size() + " · Histórias ouvidas: " + Historias.concluidas(p) + " de "
				+ Historias.TODAS.size() + " · Atividades na colônia: " + d.valor("agenda_total", 0));
		l.add("~Este diário é só seu. Não existe pontuação de virtude nem comparação entre jogadores.");
		paginas.add(new Pagina(JORNADA, l));

		// ---------------------------------------------------------------- Descobertas (conquistas)
		l = new ArrayList<>();
		if (p instanceof ServerPlayer sp && sp.level().getServer() != null) {
			Map<String, String> feitas = new TreeMap<>();
			int total = 0;
			for (AdvancementHolder h : sp.level().getServer().getAdvancements().getAllAdvancements()) {
				if (!h.id().getNamespace().equals(ModEspiritismoMinecraftMod.MODID) || !h.id().getPath().startsWith("jornada/") || h.value().display().isEmpty())
					continue;
				total++;
				if (sp.getAdvancements().getOrStartProgress(h).isDone())
					feitas.put(h.value().display().get().getTitle().getString(), h.value().display().get().getDescription().getString());
			}
			l.add("#Descobertas: " + feitas.size() + " de " + total);
			for (Map.Entry<String, String> f : feitas.entrySet())
				l2(l, "+" + f.getKey(), "~" + f.getValue());
			if (feitas.isEmpty())
				l.add("~Nenhuma ainda. Elas aparecem conforme você explora, estuda e convive.");
		} else
			l.add("~As descobertas aparecem aqui quando você estiver no jogo.");
		List<String> lugares = d.marcas("visto:");
		if (!lugares.isEmpty()) {
			l.add("#Lugares registrados no mapa");
			for (String s : lugares)
				l.add(s);
		}
		paginas.add(new Pagina(DESCOBERTAS, l));

		// ---------------------------------------------------------------- Personagens encontrados
		l = new ArrayList<>();
		l.add("#Quem você conheceu");
		int n = 0;
		for (Perfil perfil : Perfis.todos().values()) {
			if (!mem.tem("conheceu:" + perfil.id()))
				continue;
			n++;
			String quem = switch (perfil.categoria()) {
				case LITERARIO -> "personagem do livro Nosso Lar";
				case HISTORICO -> "personagem histórica";
				case GENERICO -> "personagem do jogo";
			};
			l.add("+" + perfil.nome() + " — " + perfil.tipo().rotulo + (perfil.local().isEmpty() ? "" : ", " + Zonas.nome(perfil.local())) + " (" + quem + ")");
			Historias.Historia h = Historias.doPerfil(perfil.id());
			if (h != null && Historias.iniciada(p, h))
				l.add("~" + perfil.nome() + " " + Historias.vinculo(Historias.confianca(p, h)) + ".");
			if (!perfil.fonte().isEmpty() && perfil.categoria() != Perfil.Categoria.GENERICO)
				l.add("~Fonte: " + perfil.fonte());
		}
		if (p.level() instanceof net.minecraft.server.level.ServerLevel nivel) {
			List<String> vizinhos = net.mcreator.modespiritismominecraft.espiritismo.populacao.Conversa.linhasDoDiario(nivel, p, 24);
			if (!vizinhos.isEmpty()) {
				l.add("#Moradores com quem você conversou");
				l.addAll(vizinhos);
				n += vizinhos.size();
			}
		}
		if (n == 0)
			l.add("~Ninguém ainda. Converse com os moradores de Nosso Lar e com Amélie Boudet, na casa de Kardec.");
		paginas.add(new Pagina(PERSONAGENS, l));

		// ---------------------------------------------------------------- Estudos
		l = new ArrayList<>();
		l.add("#Obras estudadas");
		boolean alguma = false;
		for (Catalogo.Obra o : Catalogo.OBRAS.values()) {
			int lidas = prog.lidasDa(o.id());
			boolean leuItem = mem.tem("leu:" + o.id());
			if (lidas == 0 && !leuItem)
				continue;
			alguma = true;
			l.add("+" + o.titulo() + " — " + o.autor() + (lidas > 0 ? " · " + lidas + " de " + o.secoes().size() + " seções" : " · folheada"));
			String nota = prog.notas().get(o.id());
			if (nota != null)
				l.add(">Sua nota: " + nota);
		}
		if (!alguma)
			l.add("~Nenhuma ainda. Abra o Catálogo da Biblioteca ou leia uma das obras.");
		l.add("#Conceitos aprendidos (trilhas)");
		if (prog.modulos().isEmpty())
			l.add("~Nenhum módulo ainda.");
		for (String id : prog.modulos()) {
			Trilhas.Modulo m = Trilhas.MODULOS.get(id);
			if (m != null)
				l.add("+" + m.titulo() + " ~ " + m.fonte());
		}
		l.add("#Resumo");
		l.add("Conhecimento: " + prog.conhecimento() + " · perguntas acertadas: " + prog.acertos().size() + " · Evangelho no Lar: " + prog.evangelhos());
		l.add("~Conhecimento não é moralidade: mostra o que você estudou, não quanto você é \"bom\".");
		paginas.add(new Pagina(ESTUDOS, l));

		// ---------------------------------------------------------------- Estados vividos
		l = new ArrayList<>();
		l.add("#Estados que você já viveu");
		for (EstadoEspiritual e : EstadoEspiritual.values())
			if (e == estado || d.tem("estado:" + e.name()))
				l.add((e == estado ? "+" : "") + NOMES_ESTADOS.get(e)[0] + (e == estado ? " (agora)" : "") + " — " + NOMES_ESTADOS.get(e)[1] + ".");
		l.add("~Nenhum estado é rótulo definitivo: todos são passagens. Sofrimento não é condenação, e bem-estar não é linha de chegada.");
		paginas.add(new Pagina(ESTADOS, l));

		// ---------------------------------------------------------------- Histórias
		l = new ArrayList<>();
		l.add("#Histórias pessoais dos moradores");
		for (Historias.Historia h : Historias.TODAS.values()) {
			if (!Historias.iniciada(p, h)) {
				l.add("~" + (mem.tem("conheceu:" + h.perfil()) ? nome(h.perfil()) + " ainda tem algo a contar." : "Há alguém em " + Zonas.nome(local(h.perfil())) + " que você ainda não conheceu."));
				continue;
			}
			Historias.Desfecho fim = Historias.desfecho(p, h);
			l.add("+\"" + h.titulo() + "\" — " + nome(h.perfil()) + (fim == null ? " (em andamento)" : ""));
			l.add("~Tema: " + h.tema() + ". Para estudar: " + h.referencia() + ".");
			if (fim != null) {
				l.add("Lembrança: " + fim.lembranca());
				if (Historias.precisaReparar(p, h))
					l.add(">A conversa pode ser retomada: procure " + nome(h.perfil()) + " outro dia.");
			}
		}
		l.add("~Personagens e enredos criados para o jogo. As escolhas mudam a confiança e o rumo de cada história, não a sua moralidade.");
		paginas.add(new Pagina(HISTORIAS, l));

		// ---------------------------------------------------------------- Comunidade (agenda + cooperação)
		l = new ArrayList<>();
		l.add("#Atividades da agenda de Nosso Lar");
		for (Agenda.Evento e : Agenda.EVENTOS)
			l.add((d.tem("agenda:" + e.id()) ? "+✔ " : "~○ ") + e.titulo() + " — " + Agenda.hora(e.inicio()) + ", " + Zonas.nome(e.zona()));
		l.add("Participações: " + d.valor("agenda_total", 0) + (d.tem("agenda:em_grupo") ? " · já participou com outros jogadores" : ""));
		l.add("#Campanhas de doação");
		long doacoes = d.valor("doacoes", 0);
		l.add(doacoes == 0 ? "~Você ainda não deixou nada numa Caixa de Doações." : "Você contribuiu " + doacoes + " vez(es), em " + d.valor("campanhas", 0) + " campanha(s) concluída(s).");
		l.add("~As caixas não mostram nomes: quem recebe não sabe quem doou (ESE, cap. XIII).");
		paginas.add(new Pagina(COMUNIDADE, l));

		// ---------------------------------------------------------------- Mentor
		l = new ArrayList<>();
		List<Mentoria.Orientacao> rec = Mentoria.recebidas(p);
		if (Mentoria.encarnado(p)) {
			rec = rec.stream().filter(Mentoria::daTerra).toList(); // o que se ouviu do outro lado não se recorda aqui
			l.add("#Perguntas que você se fez");
			if (rec.isEmpty())
				l.add("~Nenhuma ainda. Use o botão abaixo para parar um pouco e pensar na vida.");
			for (Mentoria.Orientacao o : rec)
				l2(l, ">" + Mentoria.naVoz(p, o), "~Para estudar: " + o.referencia());
		} else {
			l.add("#Orientações que você recebeu");
			if (rec.isEmpty())
				l.add("~Nenhuma ainda. O mentor fala pouco e só quando há algo oportuno; você pode pedir orientação pelo botão abaixo.");
			for (Mentoria.Orientacao o : rec)
				l2(l, ">" + o.pergunta(), o.caminho(), "~Para estudar: " + o.referencia());
			l.add("~O mentor do jogo pergunta e sugere; não manda. Textos originais do jogo, inspirados nas questões 489 a 521 de O Livro dos Espíritos.");
		}
		paginas.add(new Pagina(MENTOR, l));

		// ---------------------------------------------------------------- Reflexões do jogador
		l = new ArrayList<>();
		l.add("#Suas reflexões e objetivos");
		List<String> refl = d.reflexoes();
		if (refl.isEmpty())
			l.add("~Escreva na caixa abaixo o que quiser lembrar: uma ideia, uma dúvida, um objetivo. Cabem " + DadosNarrativa.MAX_REFLEXOES + " anotações.");
		for (int i = 0; i < refl.size(); i++)
			l.add((i + 1) + ". " + refl.get(i));
		paginas.add(new Pagina(REFLEXOES, l));
		return paginas;
	}

	private static void l2(List<String> l, String... linhas) {
		l.addAll(List.of(linhas));
	}

	private static String nome(String perfilId) {
		Perfil p = Perfis.get(perfilId);
		return p == null ? perfilId : p.nome();
	}

	private static String local(String perfilId) {
		Perfil p = Perfis.get(perfilId);
		return p == null ? "" : p.local();
	}

	/** Abre (ou atualiza) a tela do Diário para o jogador, na página dada. */
	public static void abrir(ServerPlayer p, int pagina) {
		if (p.connection == null)
			return;
		PacketDistributor.sendToPlayer(p, new PacotesNarrativa.AbrirDiario(pagina, montar(p)));
	}
}
