package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Pensamentos;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Sistema de mentoria (PROMPT V3 §19.7): um mentor acompanha a jornada com orientações CONTEXTUAIS. Ele faz
 * perguntas, sugere caminhos, indica referências, respeita o livre-arbítrio — e não é distribuidor de missões:
 * <ul>
 * <li>cada orientação é dada uma única vez, quando a situação do jogador a torna oportuna;</li>
 * <li>por conta própria, o mentor fala no máximo a cada {@value #INTERVALO_AUTO} ticks (10 min), ou
 * {@value #INTERVALO_MARCO} ticks (2 min) depois de um marco da jornada (mudança de estado, história);</li>
 * <li>o jogador pode pedir orientação quando quiser ({@code /mentor} ou o botão do Diário): recebe a orientação
 * pendente ou, se não houver, uma pergunta para reflexão;</li>
 * <li>nada é ordem: as frases terminam em pergunta ou sugestão, e ignorá-las não tem consequência.</li>
 * </ul>
 * O mentor não tem nome próprio (não se inventam nomes de Espíritos): é o "Espírito protetor" de que tratam as
 * questões 489 a 521 de O Livro dos Espíritos. O encarnado não sabe dele: a mesma ideia lhe vem em primeira pessoa, como
 * qualquer outro pensamento ({@link Pensamentos}). Só o desencarnado o ouve. Textos originais do jogo.
 */
public final class Mentoria {
	private Mentoria() {
	}

	public static final int INTERVALO_AUTO = 12000;
	public static final int INTERVALO_MARCO = 2400;
	public static final int INTERVALO_PEDIDO = 400;

	public record Orientacao(String id, Predicate<Player> quando, String pergunta, String caminho, String referencia) {
		public String texto() {
			return pergunta + " " + caminho;
		}
	}

	public static final Map<String, Orientacao> TODAS = new LinkedHashMap<>();

	private static void o(String id, Predicate<Player> quando, String pergunta, String caminho, String referencia) {
		TODAS.put(id, new Orientacao(id, quando, pergunta, caminho, referencia));
	}

	static boolean encarnado(Player p) {
		EstadoEspiritual e = Estados.get(p);
		return e == EstadoEspiritual.ENCARNADO_ESTAVEL || e == EstadoEspiritual.ENCARNADO_PERTURBADO;
	}

	private static boolean em(Player p, EstadoEspiritual... estados) {
		EstadoEspiritual e = Estados.get(p);
		for (EstadoEspiritual x : estados)
			if (x == e)
				return true;
		return false;
	}

	private static long tempoDeJornada(Player p) {
		long inicio = DadosNarrativa.valor(p, "inicio", -1);
		return inicio < 0 ? 0 : p.level().getGameTime() - inicio;
	}

	static {
		// A ordem é a prioridade: o que diz respeito ao momento presente vem primeiro.
		o("boas_vindas", p -> true, "Posso acompanhar você por um tempo?",
				"Não vou dizer o que fazer: vou perguntar, e às vezes lembrar onde se estuda um assunto. Quando quiser me ouvir, use o Diário de Jornada ou /mentor.",
				"Espíritos protetores: LE, q. 489 a 521");
		o("perturbado", Estados::perturbado, "O que mais pesa agora: o medo, a culpa ou o cansaço?",
				"Não precisa responder a mim. Uma prece simples, com palavras suas, e aceitar a ajuda de quem se aproxima em paz já é um caminho.",
				"A prece: ESE, cap. XXVII");
		o("recem_desencarnado", p -> em(p, EstadoEspiritual.RECEM_DESENCARNADO, EstadoEspiritual.EM_ACOLHIMENTO),
				"Repare: você continua sendo você. O que mudou, de fato?",
				"A confusão do começo passa, mais depressa para uns, mais devagar para outros. Aqui ninguém vai apressar você; deixe-se acolher.",
				"A perturbação depois da morte: LE, q. 163 a 165");
		o("tratamento", p -> em(p, EstadoEspiritual.EM_TRATAMENTO), "Você consegue receber cuidado sem se sentir em dívida?",
				"Por enquanto, a sua tarefa é se refazer. Ajudar os outros vem depois, e virá melhor.", "Nosso Lar, caps. 4 a 6 (obra mediúnica)");
		o("umbral_servico", p -> em(p, EstadoEspiritual.NO_UMBRAL_ORIENTADO), "Você veio até aqui para servir. O que este lugar pede: força ou paciência?",
				"Quem sofre nestas regiões não é inimigo. Uma palavra calma e uma prece costumam abrir mais portas que a insistência.",
				"O bem que se faz aos Espíritos sofredores: LM, cap. XXIII; ESE, cap. XXVIII");
		o("moral_baixa", p -> Moralidade.get(p) <= Planos.LIMIAR_UMBRAL, "Se você pudesse desfazer uma única coisa dos últimos dias, qual seria?",
				"Não pergunto para acusar. O que foi feito pode ser reparado com o bem que ainda se pode fazer: comece por algo pequeno e discreto.",
				"Arrependimento, expiação e reparação: CI, 1ª parte, cap. VII");
		o("nosso_lar", p -> p.level().dimension() == Planos.NOSSO_LAR && em(p, EstadoEspiritual.EM_NOSSO_LAR), "Agora que está firme, o que gostaria de conhecer primeiro?",
				"A colônia tem uma agenda de atividades (/agenda) e moradores com histórias para contar. Nada é obrigatório; vá aonde a curiosidade levar.",
				"Nosso Lar, cap. 8 (obra mediúnica): a organização dos serviços");
		o("sem_leitura", p -> tempoDeJornada(p) > 12000 && BibliotecaApi.conhecimento(p) == 0, "Qual é a pergunta que você mais gostaria de ver respondida?",
				"Talvez alguém já a tenha feito: O Livro dos Espíritos é feito de perguntas e respostas. A Biblioteca tem busca por tema (/biblioteca tema).",
				"O Livro dos Espíritos, Introdução e Prolegômenos");
		o("ouvir", p -> Historias.iniciadas(p) > 0, "Quando alguém lhe conta uma dor, você escuta para entender ou para responder?",
				"Nas histórias dos moradores, a pressa em consertar o outro costuma fechar a conversa. Perguntar e esperar quase sempre a mantém aberta.",
				"Nosso Lar, cap. 23 (obra mediúnica): saber ouvir");
		o("conversa_dificil", Historias::algumaParaReparar, "Uma conversa não saiu como você queria. O que você faria diferente?",
				"Ninguém ficou perdido por isso, nem você. Dê um tempo e volte a procurar a pessoa: quase sempre há lugar para recomeçar.",
				"Perdão e reconciliação: ESE, cap. X");
		o("merito_alheio", p -> Historias.concluidas(p) >= 2, "Quando alguém melhora ao seu lado, de quem é o mérito?",
				"Você ofereceu companhia e boas perguntas; o passo foi dado por quem caminhou. Lembrar disso protege do orgulho de \"ter salvado\" alguém.",
				"Humildade e orgulho: ESE, cap. VII");
		o("saber_e_ser", p -> BibliotecaApi.conhecimento(p) >= 12, "Você estudou bastante. O que do que leu já virou atitude?",
				"Conhecimento e moralidade são coisas distintas, no jogo e fora dele. Escolha uma ideia que o tocou e experimente praticá-la uma vez hoje.",
				"Os bons espíritas: ESE, cap. XVII, item 4");
		o("comunidade", p -> p.level().dimension() == Planos.NOSSO_LAR && tempoDeJornada(p) > 24000 && DadosNarrativa.valor(p, "agenda_total", 0) == 0,
				"Você tem caminhado sozinho. Sente falta de estar com os outros?", "Ao entardecer há uma prece na praça; não é preciso dizer nada, só estar. Se não quiser, tudo bem também.",
				"Nosso Lar, cap. 3 (obra mediúnica): a oração coletiva");
		o("moral_alta", p -> Moralidade.get(p) >= Moralidade.ALTA, "O que você faz com a tranquilidade que conquistou?",
				"Quem está bem pode servir mais, e com mais discrição. Cuidado apenas com a ideia de que já chegou: ninguém aqui terminou de aprender.",
				"A caridade discreta: ESE, cap. XIII; escala espírita: LE, q. 100 a 113");
		o("reencarnar", p -> em(p, EstadoEspiritual.PRONTO_PARA_REENCARNAR), "Se pudesse levar uma única tarefa para a nova existência, qual escolheria?",
				"Voltar não é castigo nem prêmio: é oportunidade. E você não irá sozinho.", "A escolha das provas: LE, q. 258 a 273");
		o("caridade_cotidiana", p -> encarnado(p) && tempoDeJornada(p) > 36000, "Quem, perto de você, precisa de algo que você pode dar sem que ninguém fique sabendo?",
				"Uma sopa, um agasalho, uma cesta deixada na caixa de doações de um Centro. O que conta é o bem feito, não o registro dele.",
				"A caridade material e a caridade moral: ESE, cap. XIII; LE, q. 886");
	}

	/** A mesma ideia como a pessoa encarnada a pensa: em primeira pessoa, sem ninguém falando com ela. */
	private static final Map<String, String> EU = Map.ofEntries(Map.entry("boas_vindas", "Por onde será que eu começo?"), Map.entry("perturbado", "O que pesa mais em mim agora: o medo, a culpa ou o cansaço?"),
			Map.entry("moral_baixa", "Se eu pudesse desfazer uma única coisa dos últimos dias, qual seria?"), Map.entry("sem_leitura", "Tenho tanta pergunta. Será que alguém já escreveu sobre isso?"),
			Map.entry("ouvir", "Quando me contam uma dor, eu escuto ou já vou respondendo?"), Map.entry("conversa_dificil", "Aquela conversa não saiu como eu queria. Ainda dá para voltar lá."),
			Map.entry("merito_alheio", "Fiz companhia. O passo foi a pessoa que deu."), Map.entry("saber_e_ser", "Li bastante. O que disso já virou atitude?"),
			Map.entry("moral_alta", "Ando em paz. O que eu faço com essa tranquilidade?"), Map.entry("caridade_cotidiana", "Quem aqui perto precisa de algo que eu posso dar sem ninguém saber?"));
	private static final List<String> EU_REFLEXOES = List.of("O que eu fiz de bom hoje? E quem ficou esperando por mim?", "O que eu fiz hoje só porque era certo?", "Quanto me custa não perdoar?",
			"Entre o que eu sei e o que eu faço, vai uma boa distância.", "O que merece mais do meu tempo agora?", "Quem me ajudou e eu nem agradeci?");

	/** Esta pergunta também cabe a quem está encarnado? */
	static boolean daTerra(Orientacao o) {
		return EU.containsKey(o.id());
	}

	/** Como esta pessoa recebeu a orientação. */
	public static String naVoz(Player p, Orientacao o) {
		return encarnado(p) ? EU.getOrDefault(o.id(), "O que é que eu quero, de verdade?") : o.texto();
	}

	/** Perguntas para reflexão quando não há orientação pendente (o jogador pediu). Paráfrases, com referência. */
	public static final List<String> REFLEXOES = List.of(
			"Ao fim do dia, vale perguntar a si mesmo: o que fiz de bem, e a quem deixei de atender? (Exame de consciência sugerido em LE, q. 919.)",
			"O que hoje você fez só porque era certo, sem ninguém ver? (ESE, cap. XIII.)", "Há alguém a quem você ainda não perdoou? O que esse peso lhe custa? (ESE, cap. X.)",
			"Entre o que você sabe e o que você pratica, qual é a distância esta semana? (ESE, cap. XVII, item 4.)",
			"Se a vida continua, o que merece mais do seu tempo agora? (LE, q. 149 a 153.)", "De quem você recebeu ajuda sem agradecer? Dá para retribuir a outra pessoa? (LE, q. 886.)");

	// ================================================================ Entrega

	/** Próxima orientação oportuna e ainda não dada, ou null. Regra pura (não altera nada). */
	@Nullable
	public static Orientacao proxima(Player p) {
		DadosNarrativa d = DadosNarrativa.de(p);
		for (Orientacao o : TODAS.values())
			if (!d.tem("mentor:" + o.id()) && o.quando().test(p))
				return o;
		return null;
	}

	/** Orientações já recebidas, na ordem (para o Diário). */
	public static List<Orientacao> recebidas(Player p) {
		List<Orientacao> l = new ArrayList<>();
		for (String id : DadosNarrativa.de(p).orientacoes())
			if (TODAS.containsKey(id))
				l.add(TODAS.get(id));
		return l;
	}

	private static void dizer(Player p, String texto, String eu, String referencia) {
		if (encarnado(p)) {
			Pensamentos.mostrar(p, eu); // a referência fica no Diário
			return;
		}
		String nota = "Orientação original do jogo, não uma mensagem mediúnica real.\nVocê é livre para segui-la ou não.\nPara estudar: " + referencia;
		MutableComponent nome = Component.literal("<Mentor> ")
				.withStyle(s -> s.withColor(ChatFormatting.AQUA).withHoverEvent(new HoverEvent.ShowText(Component.literal(nota))));
		p.sendSystemMessage(nome.append(Component.literal(texto).withStyle(ChatFormatting.WHITE)));
		p.sendSystemMessage(Component.literal("  Para estudar: " + referencia).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
	}

	private static void entregar(Player p, Orientacao o) {
		DadosNarrativa.registrarOrientacao(p, o.id());
		dizer(p, o.texto(), naVoz(p, o), o.referencia());
	}

	/**
	 * Chamado periodicamente (a cada 10 s por jogador). O mentor só fala se houver algo oportuno E já passou o
	 * intervalo mínimo. Devolve a orientação dada, ou null.
	 */
	@Nullable
	public static Orientacao tickAuto(Player p) {
		if (DadosNarrativa.valor(p, "inicio", -1) < 0)
			DadosNarrativa.definir(p, "inicio", p.level().getGameTime());
		if (DadosNarrativa.tem(p, "mentor:silencio"))
			return null;
		Orientacao o = proxima(p);
		if (o == null)
			return null;
		boolean marco = DadosNarrativa.tem(p, "mentor_marco");
		if (Moralidade.restante(p, "mentoria_min") > 0 || (!marco && Moralidade.restante(p, "mentoria_auto") > 0))
			return null;
		Moralidade.pronto(p, "mentoria_min", INTERVALO_MARCO);
		Moralidade.limparRecarga(p, "mentoria_auto");
		Moralidade.pronto(p, "mentoria_auto", INTERVALO_AUTO);
		DadosNarrativa.desmarcar(p, "mentor_marco");
		entregar(p, o);
		return o;
	}

	/** O jogador pediu orientação (/mentor, Diário, NPC mentor). Devolve false se pediu de novo cedo demais. */
	public static boolean consultar(Player p) {
		if (!Moralidade.pronto(p, "mentoria_pedido", INTERVALO_PEDIDO)) {
			p.sendOverlayMessage(Component.literal(encarnado(p) ? "Você acabou de parar para pensar. Dê um tempo a essa ideia." : "O mentor acabou de falar. Dê um tempo ao que ouviu.").withStyle(ChatFormatting.GRAY));
			return false;
		}
		Orientacao o = proxima(p);
		if (o != null) {
			entregar(p, o);
			return true;
		}
		int ultimo = (int) DadosNarrativa.valor(p, "mentor_reflexao", -1);
		int i = (ultimo + 1) % REFLEXOES.size();
		DadosNarrativa.definir(p, "mentor_reflexao", i);
		dizer(p, REFLEXOES.get(i), EU_REFLEXOES.get(i), "anote sua resposta no Diário de Jornada, se quiser");
		return true;
	}

	/** Liga/desliga as falas espontâneas do mentor (pedir continua funcionando). Devolve true se ficou em silêncio. */
	public static boolean alternarSilencio(Player p) {
		if (DadosNarrativa.tem(p, "mentor:silencio")) {
			DadosNarrativa.desmarcar(p, "mentor:silencio");
			return false;
		}
		DadosNarrativa.marcar(p, "mentor:silencio");
		return true;
	}

	// ================================================================ Marcos da jornada (encurtam a espera, nunca abaixo do mínimo)

	private static void marco(Player p) {
		DadosNarrativa.marcar(p, "mentor_marco");
	}

	/** Gancho de {@code Estados.AO_MUDAR}: registra os estados vividos (Diário) e avisa o mentor. */
	static void aoMudarEstado(Player p, EstadoEspiritual anterior) {
		DadosNarrativa.marcar(p, "estado:" + anterior.name());
		DadosNarrativa.marcar(p, "estado:" + Estados.get(p).name());
		marco(p);
	}

	static void aoIniciarHistoria(Player p) {
		marco(p);
	}

	static void aoConcluirHistoria(Player p) {
		marco(p);
	}
}
