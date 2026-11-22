package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import java.util.List;
import java.util.ArrayList;

/**
 * Todos os textos sensíveis da região-piloto num só lugar (revisão E1–E7 dos testes; docs FONTES §4.5 e §7).
 * Diretrizes: frases curtas e acolhedoras; nunca culpabilizar; sem método, ferimento ou cena de morte; o jogador
 * NUNCA é declarado suicida; o Vale é "relato de uma obra", nunca regra universal (LE q. 957: sem pena fixa).
 * Todos os diálogos são ORIGINAIS DO JOGO (adaptação); nenhuma fala é citação de livro.
 */
public final class TextosVale {
	private TextosVale() {
	}

	// ---------------------------------------------------------------- Aviso e contato (obrigatório)

	public static final String CVV_CURTO = "CVV: ligue 188 (24 h, gratuito) ou converse pelo chat em cvv.org.br · Emergência: SAMU 192";

	public static final String AVISO_TITULO = "Antes de seguir: um cuidado com você";

	public static final String[] AVISO = {
			"Esta região trata de um tema sensível: o sofrimento de pessoas que perderam a vida por suicídio, como descrito em uma obra espírita.",
			"Aqui não há violência nem imagens fortes, e a mensagem é de cuidado e esperança. Você entra como aprendiz de uma caravana de socorro.",
			"Se você estiver passando por um momento difícil, converse com alguém. No Brasil, o CVV atende de graça, 24 horas, pelo telefone 188, por chat e por e-mail (cvv.org.br). Em emergência, ligue 192 (SAMU).",
			"Fora do Brasil, procure o serviço de apoio emocional do seu país."};

	public static final String CUIDADO_TITULO = "Cuidado com você";

	public static final String[] CUIDADO = {"Ninguém precisa atravessar um momento difícil sozinho. Conversar ajuda.",
			"CVV — Centro de Valorização da Vida: telefone 188, 24 horas, ligação gratuita; também por chat e e-mail em cvv.org.br. Atendimento voluntário e sigiloso.",
			"Em emergência: SAMU 192.", "Fora do Brasil, procure o serviço de apoio emocional do seu país.",
			"Você pode ocultar esta região a qualquer momento: /espiritismo_necessidades vale ocultar."};

	// ---------------------------------------------------------------- Painel educativo (4 blocos, §26.10)

	public static final String PAINEL_TITULO = "Vale dos Suicidas — painel de estudo";

	public static final String[][] PAINEL = {{"Inspiração",
			"Memórias de um Suicida, narrado pelo Espírito Camilo Cândido Botelho e psicografado por Yvonne A. Pereira (FEB), 1ª parte, caps. I a III. Leia na obra; aqui há só um resumo original."},
			{"Nesta obra",
					"Nesta obra, um grupo de Espíritos sofre num vale escuro e frio, desorientado, até que uma caravana de socorro os leva a um hospital (o Hospital Maria de Nazaré), onde recebem banho, alimento, repouso e companhia. O livro termina em recuperação e esperança."},
			{"No jogo",
					"O nome \"Vale dos Suicidas\" vem da obra; os caminhos, os refúgios numerados, os personagens e as missões são criação nossa (adaptação). Quem passa por aqui no jogo é sempre aprendiz da caravana de socorro. A obra não é regra universal: em O Livro dos Espíritos (q. 957), Kardec ensina que não há pena fixa e que as consequências variam com as circunstâncias. Há leituras diferentes desse livro no próprio movimento espírita, e ninguém pode afirmar o destino de uma pessoa real."},
			{"Para refletir", "O que ajuda alguém que se sente sem saída a perceber que não está sozinho?"}};

	public static final String[][] PAINEL_COLONIA = {{"Inspiração", "Memórias de um Suicida (Yvonne A. Pereira, FEB), 1ª parte, cap. III: o Hospital Maria de Nazaré."},
			{"Nesta obra",
					"Nesta obra, o hospital fica num parque sem muralha, com lírios, água límpida e enfermarias de portas de vidro, para que ninguém fique sozinho. Os recém-chegados recebem banho, caldo morno, calor da lareira, sono reparador e conversa. A obra chama a entrada de outro modo; aqui usamos \"Colônia de Recuperação\"."},
			{"No jogo",
					"A planta, os nomes das placas e os diálogos são adaptação do jogo, construída só com o que a obra descreve; o Psiquiátrico e o Isolamento aparecem apenas como fachada. Os personagens das obras não falam no jogo."},
			{"Para refletir", "Que pequenos cuidados (água, calor, companhia) você pode oferecer a alguém hoje?"}};

	// ---------------------------------------------------------------- Ecos e falas no Vale (sem acusação)

	public static final List<String> ECOS_VALE = List.of("...está tão frio...", "...alguém vem?...", "...por aqui... ou por ali?...", "...a luz azul... lá em cima...",
			"...o sino... ouvi o sino?...");

	public static final String[] ASSISTIDO_FALAS = {"Achei que tudo ia acabar. E não acabou... estou aqui, e está tão frio.", "Faz tanto tempo que ninguém fala comigo.",
			"Não sei mais para que lado ir.", "Estou tão cansado de esperar."};

	public static final String ASSISTIDO_RESPOSTA = "...Você espera mesmo? Então eu espero também. Obrigado por ficar.";
	public static final String ASSISTIDO_DORME = "Maqueiro: — Ele ainda dorme profundamente. Não é abandono: voltaremos por ele no próximo ciclo, e alguém fica de olho daqui do Mirante.";
	public static final String PRESENCA_FALA = "Presença: — Os de branco? Eles só levam quem eles querem. Não há saída por aqui...";
	public static final String PRESENCA_CONTRA = "A luz verdadeira dos postos é azul e constante. Uma prece ou um \"não, obrigado\" bastam: a presença perde o interesse e se afasta.";

	public static final String VOZ_ANUNCIO = "Voz: — Atenção, Vale. A caravana de socorro chega à praça. Quem puder, venha. Quem não puder, fique onde está: iremos buscá-lo. Via 48, refúgio 36: há alguém esperando por você.";
	public static final String CARAVANA_CHEGOU = "A caravana de socorro chegou à Praça do Embarque: carros brancos, cavalos brancos, uma pequena cruz azul-celeste no peito dos trabalhadores.";
	public static final String CARAVANA_OFERTA = "Enfermeira da caravana: — Há lugar para você. Lá há repouso, caldo quente e companhia. Quer vir? A escolha é sua.";
	public static final String CARAVANA_RECUSA = "Enfermeira da caravana: — Tudo bem. A caravana volta. Enquanto isso, a luz azul do Mirante marca a saída. Se mudar de ideia, é só chamar (tecla H).";
	public static final String CARAVANA_PARTIU = "A caravana partiu. Ela volta em alguns minutos — e o Mirante, com sua luz azul, está sempre aberto.";
	public static final String CARAVANA_BUSCA = "Um maqueiro desce até você, sem pressa: — Viemos buscá-lo. Segure meu braço.";

	public static final String HOSP_BOAS_VINDAS = "Enfermeiro: — Seja bem-vindo. Aqui você pode descansar. Tem caldo quente e a lareira está acesa. Ninguém vai deixá-lo sozinho: as portas são de vidro justamente para isso.";
	public static final String HOSP_RECEPCAO = "Recepção: — Só precisamos do seu nome. E uma pergunta, sem pressa: como você se sente agora?";
	public static final String HOSP_BANHO = "Um banho morno. Roupas limpas, brancas. O corpo espiritual também sente o cuidado.";
	public static final String HOSP_CALDO = "Um caldo morno. Cada um sente nele o sabor de que gosta — lembrou a mesa de casa.";
	public static final String HOSP_LAREIRA = "O calor da lareira chega devagar. O frio de dentro começa a ceder.";
	public static final String HOSP_SONO = "Você adormece. Alguém ajeita o cobertor e canta baixinho. Um sono reparador.";
	public static final String HOSP_MEDICO = "Médico: — Você perguntou se morreu. A vida continua; o que acabou foi o corpo. Agora o trabalho é cuidar de você, um dia de cada vez.";
	public static final String HOSP_CONVERSA = "Outro convalescente conta como chegou cansado e como, aos poucos, voltou a ter esperança. Vocês conversam um pouco.";
	public static final String HOSP_ALTA = "Orientador: — Você melhorou muito. Pode ficar e ajudar aqui, voltar acompanhado a um posto ou seguir para Nosso Lar. Qualquer caminho é um recomeço.";
	public static final String APRENDIZ_ENTREGA = "Médico: — Obrigado por ter esperado com ele. Presença também é cuidado. Agora ele vai descansar.";
	public static final String REFLEXAO_FINAL = "Reflexão: esperar ao lado de alguém, sem pressa e sem julgamento, também é socorro. Há sempre um próximo passo.";

	public static final String BATEDOR_CONVITE = "Batedor da caravana: — Vamos descer ao Vale como aprendizes da caravana de socorro. Lá há quem precise de companhia. Vem conosco?";
	public static final String MIRANTE_PLACA = "Mirante da Legião — saída garantida. Aqui há abrigo, água e repouso.";

	/** Todos os textos visíveis desta área (para a varredura de termos nos testes). */
	public static List<String> todos() {
		List<String> r = new ArrayList<>();
		r.add(CVV_CURTO);
		r.add(AVISO_TITULO);
		r.addAll(List.of(AVISO));
		r.add(CUIDADO_TITULO);
		r.addAll(List.of(CUIDADO));
		r.add(PAINEL_TITULO);
		for (String[] b : PAINEL)
			r.addAll(List.of(b));
		for (String[] b : PAINEL_COLONIA)
			r.addAll(List.of(b));
		r.addAll(ECOS_VALE);
		r.addAll(List.of(ASSISTIDO_FALAS));
		r.addAll(List.of(ASSISTIDO_RESPOSTA, ASSISTIDO_DORME, PRESENCA_FALA, PRESENCA_CONTRA, VOZ_ANUNCIO, CARAVANA_CHEGOU, CARAVANA_OFERTA, CARAVANA_RECUSA, CARAVANA_PARTIU,
				CARAVANA_BUSCA, HOSP_BOAS_VINDAS, HOSP_RECEPCAO, HOSP_BANHO, HOSP_CALDO, HOSP_LAREIRA, HOSP_SONO, HOSP_MEDICO, HOSP_CONVERSA, HOSP_ALTA, APRENDIZ_ENTREGA,
				REFLEXAO_FINAL, BATEDOR_CONVITE, MIRANTE_PLACA));
		return r;
	}

	/** Termos proibidos fora da referência bibliográfica (doc TESTES E1). */
	public static final List<String> PROIBIDOS = List.of("covarde", "condenad", "castigo", "merece", "réprob", "reprob", "escória", "presídio", "cometeu suicídio", "arma", "corda",
			"veneno", "sangue", "pecado", "culpa");
}
