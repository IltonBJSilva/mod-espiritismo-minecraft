package net.mcreator.modespiritismominecraft.espiritismo.jornadas;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.AcoesPostos;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.ClasseEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EventosLocais;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Agenda;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.JornadaRecemChegado;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.PopulacaoApi;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.ValeSombras;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Missões da Central de Jornadas. Não guardam progresso próprio: cada uma LÊ o que o mod já registra (tutorial,
 * conquistas, memória, histórias, biblioteca, agenda, lugares descobertos). Assim quem já jogou não perde nada.
 */
public final class Missoes {
	private Missoes() {
	}

	public static final int BLOQUEADA = 0, DISPONIVEL = 1, CONCLUIDA = 2;

	/** {@code lugar}: id em {@link Lugares} ou "" (qualquer lugar). {@code requer}: missão anterior ou "". */
	public record Missao(String id, String capitulo, String titulo, String lugar, String objetivo, String aprende, String referencia, String tema, String requer,
			Predicate<Player> feita) {
	}

	public static final Map<String, Missao> TODAS = new LinkedHashMap<>();
	public static final String INICIO = "Primeiros passos", TERRA = "Explorar a Terra", AMELIE = "Com Amélie Boudet", ESTUDO = "Estudar", BEM = "Fazer o bem",
			CHEGADA = "Chegar a Nosso Lar", COLONIA = "Conhecer Nosso Lar", HISTORIAS = "Ouvir histórias", COMUNIDADE = "Viver em comunidade", UMBRAL = "Socorro no Umbral", CAMINHO = "Seu caminho",
			LIVROS = "Pelos livros", CIDADES = "Cidades grandes", TRES_LADOS = "Uma história, três lados";

	private static void m(String id, String cap, String titulo, String lugar, String objetivo, String aprende, String ref, String tema, String requer, Predicate<Player> feita) {
		if (TODAS.put(id, new Missao(id, cap, titulo, lugar, objetivo, aprende, ref, tema, requer, feita)) != null)
			throw new IllegalStateException("missão repetida: " + id);
	}

	/** Conquista {@code jornada/<id>} já concedida? */
	private static Predicate<Player> conquista(String id) {
		return p -> {
			if (!(p instanceof ServerPlayer sp) || sp.level().getServer() == null)
				return false;
			AdvancementHolder h = sp.level().getServer().getAdvancements().get(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "jornada/" + id));
			return h != null && sp.getAdvancements().getOrStartProgress(h).isDone();
		};
	}

	private static Predicate<Player> visitou(String lugar) {
		return p -> Lugares.descoberto(p, lugar);
	}

	/** Fato já guardado em DadosNarrativa (ver {@link EventosLocais}). */
	private static Predicate<Player> marca(String marca) {
		return p -> DadosNarrativa.tem(p, marca);
	}

	private static Predicate<Player> tutorial(int etapa) {
		return p -> Jornada.etapa(p) > etapa;
	}

	private static Predicate<Player> amelie(int etapa) {
		return p -> PopulacaoApi.etapaAmelie(p) > etapa;
	}

	private static Predicate<Player> recemChegado(int etapa) {
		return p -> JornadaRecemChegado.etapa(p) > etapa;
	}

	private static void visita(String lugar, String titulo, String aprende, String ref, String tema) {
		m("ver_" + lugar, COLONIA, titulo, lugar, "Vá até lá e olhe em volta: " + Lugares.get(lugar).nome() + ".", aprende, ref, tema, "nl_despertar", visitou(lugar));
	}

	static {
		m("ini_centro", INICIO, "A porta aberta", "centro", "Encontre o Centro Espírita e fale com o Dirigente.", "O que é um Centro Espírita: estudo, prece e caridade, sem ritual e sem cobrança.",
				"O Evangelho segundo o Espiritismo, cap. XXVI", "mediunidade", "", tutorial(Jornada.FALAR_KARDEC));
		m("ini_livro", INICIO, "A primeira pergunta", "", "Leia O Livro dos Espíritos (botão direito com o livro na mão).", "A Doutrina começa perguntando o que é Deus.",
				"O Livro dos Espíritos, q. 1", "Deus", "ini_centro", tutorial(Jornada.LER_LIVRO));
		m("ini_passe", INICIO, "Um momento de paz", "centro", "Receba o passe e a água fluidificada com o Passista.", "O passe é apoio e recolhimento. Não substitui o tratamento médico.",
				"A Gênese, cap. XIV", "passe", "ini_livro", tutorial(Jornada.FALAR_CHICO));
		m("ini_fome", INICIO, "Alguém tem fome", "", "Dê comida a quem tem fome: procure a coluna de fumaça acima da pessoa.", "Caridade é também benevolência e respeito por quem recebe.",
				"O Livro dos Espíritos, q. 886", "caridade", "ini_passe", tutorial(Jornada.CARIDADE));
		m("ini_caminho", INICIO, "Um caminho de serviço", "centro", "Volte ao Dirigente e escolha como quer servir.", "Médium, doutrinador ou trabalhador: tarefas diferentes, mesmo valor.",
				"O Evangelho segundo o Espiritismo, cap. XX", "caridade", "ini_fome", tutorial(Jornada.ESCOLHER_CLASSE));
		m("ini_servico", INICIO, "O primeiro serviço", "", "Use a habilidade do seu caminho (tecla V).", "Toda faculdade é instrumento para ajudar.", "O Evangelho segundo o Espiritismo, cap. XXVI",
				"mediunidade", "ini_caminho", conquista("habilidade"));

		// Só aparecem para quem escolheu o caminho (ver visivel): as escolhas mudam o que o livro propõe.
		m("cam_medium_uso", CAMINHO, "Escrever com serenidade", "", "Use a habilidade do seu caminho (tecla V) 5 vezes, em lugar tranquilo: quem escreve, escreve; os outros estudam as mensagens do Centro.", "Nem toda mensagem merece confiança: examina-se o conteúdo, não o nome que assina.",
				"O Livro dos Médiuns, itens 266 e 267", "mediunidade", "", usos(ClasseEspiritual.MEDIUM, 5));
		m("cam_medium_estudo", CAMINHO, "Estudar antes de servir", "", "Leia 3 seções na Biblioteca.", "A mediunidade pede estudo prévio e perseverança.", "O Livro dos Médiuns, Introdução", "mediunidade", "cam_medium_uso",
				p -> BibliotecaApi.progresso(p).lidas().size() >= 3);
		m("cam_doutrinador_uso", CAMINHO, "Palavra de paz", "", "Use a Evangelização (tecla V) 5 vezes perto de quem está em conflito.", "Esclarecer é conversar com respeito e paciência, sem humilhar.",
				"O Livro dos Médiuns, item 254", "caridade", "", usos(ClasseEspiritual.DOUTRINADOR, 5));
		m("cam_doutrinador_palestra", CAMINHO, "Ouvir para falar melhor", "auditorio", "Ouça uma palestra inteira no auditório.", "Quem orienta também precisa aprender e dar o exemplo.",
				"O Evangelho segundo o Espiritismo, cap. XVII", "leis morais", "cam_doutrinador_uso", conquista("palestra"));
		m("cam_trabalhador_uso", CAMINHO, "Prece com as mãos ocupadas", "", "Use a Prece Sincera (tecla V) 5 vezes.", "A prece sincera se completa no trabalho pelo bem.", "O Evangelho segundo o Espiritismo, cap. XXVII",
				"prece", "", usos(ClasseEspiritual.TRABALHADOR, 5));
		m("cam_trabalhador_doar", CAMINHO, "Três vezes, em silêncio", "", "Faça 3 doações numa Caixa de Doações.", "Constância vale mais que um grande gesto isolado.", "O Evangelho segundo o Espiritismo, cap. XIII", "caridade",
				"cam_trabalhador_uso", p -> DadosNarrativa.valor(p, "doacoes", 0) >= 3);

		m("ter_kardec", TERRA, "O gabinete em Paris", "casa_kardec", "Encontre a casa e converse com Allan Kardec.", "Como as obras básicas foram organizadas: perguntas, comparação e método.",
				"O Livro dos Espíritos, Introdução", "mediunidade", "", conquista("codificador"));
		m("ter_chico", TERRA, "Uma casa simples", "casa_chico", "Encontre a casa e conheça Chico Xavier.", "Uma vida dedicada à mediunidade gratuita e à assistência.",
				"O Evangelho segundo o Espiritismo, cap. XXVI", "mediunidade", "", conquista("uberaba"));
		m("ter_mansao", TERRA, "A Mansão do Caminho", "mansao", "Visite a Mansão e converse com Divaldo Franco no salão.", "Caridade que educa, alimenta e acolhe todos os dias.",
				"O Livro dos Espíritos, q. 886", "caridade", "", conquista("mansao"));
		m("ter_palestra", TERRA, "Uma palestra inteira", "auditorio", "Ouça uma palestra até o fim, no auditório.", "As leis morais explicadas no dia a dia.", "O Livro dos Espíritos, 3ª parte",
				"leis morais", "", conquista("palestra"));
		m("ter_colegio", TERRA, "Uma escola sem castigo", "colegio", "Encontre o colégio e leia o livro do saguão, logo na entrada.",
				"Quem foi o professor Eurípedes Barsanulfo e como era a escola gratuita de Sacramento, aberta em 1907.",
				"J. P. V. da Silva, dissertação, UFU, 2017; O Livro dos Espíritos, q. 917", "progresso", "", marca(EventosLocais.LEU + "colegio"));
		m("ter_colegio_ceu", TERRA, "Aula de astronomia", "colegio", "No colégio, suba a escada e leia o livro do atril do salão.", "A ordem dos planetas e o ensino sobre a pluralidade dos mundos.",
				"O Livro dos Espíritos, q. 55; O Evangelho segundo o Espiritismo, cap. III", "mundos habitados", "ter_colegio", marca(EventosLocais.LEU + "colegio_astronomia"));
		m("ter_pedro_leopoldo", TERRA, "Mesa, livros e poucas cadeiras", "pedro_leopoldo", "Encontre a casa e leia o livro da sala. Depois, conheça o barracão e a horta.",
				"A juventude de Chico Xavier: trabalho comum, estudo e constância. Mediunidade não é profissão.", "O Evangelho segundo o Espiritismo, cap. XXVI; B. Lewgoy, USP, 2001", "mediunidade", "",
				marca(EventosLocais.LEU + "pedro_leopoldo"));
		m("ter_consultorio", TERRA, "O médico dos pobres", "consultorio", "Encontre o consultório e leia o livro da sala de espera.",
				"Quem foi Bezerra de Menezes e por que prece e passe não substituem o médico.", "O Livro dos Espíritos, q. 886; biografias citadas no livro do lugar", "caridade", "",
				marca(EventosLocais.LEU + "consultorio"));
		m("ter_horta", TERRA, "A horta de todos", "horta", "Encontre a horta comunitária e leia o livro do galpão.", "Como a comunidade planta, reparte e devolve à terra.", "O Livro dos Espíritos, q. 705 e 766 a 768",
				"caridade", "", marca(EventosLocais.LEU + "horta"));
		m("ter_horta_plantar", TERRA, "Plantar para doar", "horta", "Pegue sementes no barril do galpão e plante no canteiro vazio da horta.", "O bem também se faz com paciência: planta-se hoje, reparte-se depois.",
				"O Livro dos Espíritos, q. 674 e 886", "trabalho", "ter_horta", marca(EventosLocais.PLANTOU));
		m("ter_gruta", TERRA, "Um lugar de silêncio", "gruta", "Encontre a Gruta da Prece e entre devagar.", "Recolher-se um pouco ajuda a pensar melhor. O lugar não é sagrado: a prece vale em toda parte.",
				"O Evangelho segundo o Espiritismo, cap. XXVII", "prece", "", visitou("gruta"));
		m("ter_gruta_prece", TERRA, "Com simplicidade", "gruta", "Dentro da gruta, faça uma prece (tecla B).", "Não há fórmula: vale a intenção, não o tamanho.", "O Livro dos Espíritos, q. 658 a 663", "prece", "ter_gruta",
				marca(EventosLocais.OROU));
		m("ter_cidade", TERRA, "Ruas e praças", "cidade", "Encontre uma cidade e passeie por ela.", "O bem acontece em toda parte: na escola, no posto de saúde, na horta.",
				"O Livro dos Espíritos, q. 766", "caridade", "", visitou("cidade"));
		m("ter_vila", TERRA, "Quem precisa de ajuda", "vila", "Encontre uma vila grande e veja se alguém passa necessidade.", "A sociedade é uma escola: precisamos uns dos outros.",
				"O Livro dos Espíritos, q. 766 a 768", "caridade", "", visitou("vila"));

		m("ame_encontro", AMELIE, "Amélie Boudet", "casa_kardec", "Conheça Amélie no gabinete da casa.", "Quem foi a companheira de trabalho de Kardec.", "Biografia de Amélie Boudet; missão criada para o jogo", "Kardec", "", amelie(0));
		m("ame_papeis", AMELIE, "Papel bem guardado", "casa_kardec", "Leve 6 folhas de papel para Amélie.", "Preservar documentos também é cuidar da verdade.", "Biografia de Amélie Boudet; missão criada para o jogo", "Kardec", "ame_encontro",
				amelie(1));
		m("ame_metodo", AMELIE, "O método", "casa_kardec", "Estude uma obra básica e volte a falar com Amélie.", "As comunicações eram comparadas e examinadas, não aceitas cegamente.",
				"O Evangelho segundo o Espiritismo, Introdução, item II", "mediunidade", "ame_papeis", amelie(2));
		m("ame_livro", AMELIE, "Continuidade", "centro", "Leve um livro ao Dirigente de um Centro e volte a Amélie.", "Uma ideia continua viva quando é partilhada.", "Biografia de Amélie Boudet; missão criada para o jogo", "Kardec", "ame_metodo",
				amelie(3));

		m("est_secao", ESTUDO, "Abrir um livro", "", "Leia uma seção na Biblioteca (/biblioteca, Estante ou Catálogo).", "Como consultar uma obra e conferir a referência.",
				"O Evangelho segundo o Espiritismo, cap. VI", "estudo", "", p -> !BibliotecaApi.progresso(p).lidas().isEmpty());
		m("est_modulo", ESTUDO, "Aprender jogando", "", "Estude um módulo das trilhas da Biblioteca.", "Um conceito de cada vez, com um exemplo do jogo.", "Trilhas da Biblioteca", "estudo", "est_secao",
				p -> !BibliotecaApi.progresso(p).modulos().isEmpty());
		m("est_trilha", ESTUDO, "Estudante dedicado", "", "Complete todos os módulos de uma trilha.", "Os fundamentos se ligam uns aos outros.", "Trilhas da Biblioteca", "estudo", "est_modulo",
				conquista("biblioteca_trilha_completa"));
		m("met_chegar", CIDADES, "Prédios no horizonte", "metropole", "Encontre uma cidade grande (o comando /cidades lista as mais próximas).", "A vida em sociedade é o campo de prova e de aprendizado de todos nós.",
				"O Livro dos Espíritos, q. 766 a 768", "progresso", "", visitou("metropole"));
		m("met_centro", CIDADES, "O centro da avenida", "met_centro", "Encontre um Centro Espírita dentro da cidade grande.", "Pequeno no campo ou grande na cidade, o centro é o mesmo: estudo, prece e caridade.",
				"O Evangelho segundo o Espiritismo, cap. XV", "caridade", "met_chegar", visitou("met_centro"));
		m("met_livraria", CIDADES, "Cinco livros na vitrine", "met_livraria", "Visite a livraria espírita da cidade.", "As cinco obras básicas de Allan Kardec e a ordem em que surgiram, de 1857 a 1868.",
				"Folhas de rosto das primeiras edições", "mediunidade", "met_chegar", visitou("met_livraria"));
		m("met_sopa", CIDADES, "Prato quente", "met_sopa", "Visite a Casa da Sopa e converse com quem serve.", "Dar sem humilhar: a forma de ajudar conta tanto quanto a ajuda.", "O Evangelho segundo o Espiritismo, cap. XIII", "caridade",
				"met_chegar", visitou("met_sopa"));
		m("met_idosos", CIDADES, "Uma tarde de conversa", "met_idosos", "Visite o Lar de Idosos.", "Visitar e ouvir também é caridade. O respeito aos mais velhos nasce da gratidão.", "O Evangelho segundo o Espiritismo, cap. XIV", "caridade",
				"met_chegar", visitou("met_idosos"));
		m("met_creche", CIDADES, "Os que estão chegando", "met_creche", "Visite a creche da cidade.", "A infância é o tempo em que o Espírito está mais acessível à boa educação.", "O Livro dos Espíritos, q. 383", "progresso", "met_chegar",
				visitou("met_creche"));
		m("met_hospital", CIDADES, "Médico e prece, cada um no seu lugar", "met_hospital", "Visite o hospital geral.", "Fé e tratamento caminham juntos: a prece ampara, a medicina cuida.", "O Evangelho segundo o Espiritismo, cap. XXVIII", "passe",
				"met_chegar", visitou("met_hospital"));
		m("met_biblioteca", CIDADES, "Estantes abertas a todos", "met_biblioteca", "Visite a biblioteca central.", "O progresso moral nem sempre segue de imediato o da inteligência, mas o conhecimento ajuda a escolher melhor.",
				"O Livro dos Espíritos, q. 780", "progresso", "met_chegar", visitou("met_biblioteca"));
		m("met_rodoviaria", CIDADES, "Quem parte e quem chega", "met_rodoviaria", "Visite a rodoviária, perto do portão leste.", "Ninguém se basta sozinho: o contato com os outros faz crescer.", "O Livro dos Espíritos, q. 767 e 768", "progresso",
				"met_chegar", visitou("met_rodoviaria"));
		m("met_federacao", CIDADES, "Trabalho em conjunto", "met_federacao", "Encontre a sede da federação espírita, numa metrópole.", "Os centros são independentes e se unem para estudar e servir melhor.", "O Livro dos Médiuns, cap. XXIX, itens 348 e 349", "caridade",
				"met_centro", visitou("met_federacao"));
		m("met_estrada", CIDADES, "Do outro lado da estrada", "", "Conheça duas cidades grandes. Siga as estradas asfaltadas e as placas.", "Viajar é conhecer outros jeitos de viver, sem se julgar melhor que ninguém.",
				"O Livro dos Espíritos, q. 789", "progresso", "met_chegar", p -> DadosNarrativa.valor(p, "metro_cidades", 0) >= 2);

		m("tl_encarnado", TRES_LADOS, "A lata azul: quem ficou", "met_centro", "Em frente ao centro da cidade grande, ouça Anselmo e Rosa e junte o que cada um sabe.", "Ouvir os dois lados desfaz muita mágoa.",
				"O Evangelho segundo o Espiritismo, cap. X", "caridade", "", p -> DadosNarrativa.tem(p, "tl_enc"));
		m("tl_medium", TRES_LADOS, "A lata azul: quem ouve", "met_centro", "Para quem vê ou ouve Espíritos: em frente ao centro, atenda quem procura ajuda. Confira antes de transmitir.", "Toda comunicação se examina, com respeito e sem pressa.",
				"O Livro dos Médiuns, cap. XXIV", "mediunidade", "", p -> DadosNarrativa.tem(p, "tl_med"));
		m("tl_espirito", TRES_LADOS, "A lata azul: quem partiu", "met_centro", "Em Espírito, combine com Helena (em frente ao centro ou em Nosso Lar) e inspire Anselmo.", "Os Espíritos sugerem e amparam; quem decide é cada um.",
				"O Livro dos Espíritos, q. 459", "mundo espiritual", "", p -> DadosNarrativa.tem(p, "tl_esp"));
		m("tl_reencontro", TRES_LADOS, "A lata azul: o reencontro", "met_centro", "Quando a lata aparecer, fale com Rosa.", "Reconciliar-se logo, enquanto se caminha junto.", "O Evangelho segundo o Espiritismo, cap. X, itens 5 e 6", "caridade", "",
				p -> DadosNarrativa.tem(p, "tl_fim"));

		m("est_evangelho", ESTUDO, "Evangelho no Lar", "", "Participe até o fim de um Evangelho no Lar (/evangelho_no_lar).", "Prece, leitura e conversa em família, com simplicidade.",
				"Costume das famílias espíritas; base: O Evangelho segundo o Espiritismo, caps. XXVII, item 15, e XXVIII, itens 4 e 5", "prece", "", p -> BibliotecaApi.progresso(p).evangelhos() > 0);

		m("bem_doacao", BEM, "Sem dizer o nome", "", "Coloque uma doação numa Caixa de Doações.", "Fazer o bem sem ostentação.", "O Evangelho segundo o Espiritismo, cap. XIII", "caridade", "",
				p -> DadosNarrativa.valor(p, "doacoes", 0) > 0);
		m("bem_campanha", BEM, "Campanha fraterna", "", "Contribua para uma campanha de doações até ela terminar.", "Muitas mãos, uma tarefa.", "O Evangelho segundo o Espiritismo, cap. XIII",
				"caridade", "bem_doacao", conquista("campanha_fraterna"));

		m("nl_despertar", CHEGADA, "Despertar", "nl_chegada", "Conheça Nosso Lar. Isso acontece no tempo certo: depois do desencarne ou em visita durante o sono.",
				"A vida continua; a perturbação da passagem é passageira.", "O Livro dos Espíritos, q. 163 a 165; Nosso Lar, cap. 3", "desencarnação", "",
				p -> Lugares.TODOS.values().stream().anyMatch(l -> l.plano() == Lugares.Plano.NOSSO_LAR && Lugares.descoberto(p, l.id())) || conquista("nosso_lar").test(p)
						|| JornadaRecemChegado.etapa(p) > 0);
		String[][] rc = {{"nl_auxilio", "Recebido na colônia", "Quem recebe os recém-chegados.", "Nosso Lar, caps. 2 e 13"},
				{"nl_hospital", "Acolhimento", "Descanso, alimento leve, prece e conversa.", "Nosso Lar, caps. 4 e 5"},
				{"nl_governadoria", "Os Ministérios", "Como a colônia organiza o trabalho.", "Nosso Lar, cap. 8"}, {"nl_biblioteca", "Na biblioteca", "O estudo continua depois da morte do corpo.", "Nosso Lar, caps. 17 e 32"},
				{"nl_auxilio", "Conversa com o mentor", "Orientação é convite, não ordem.", "O Livro dos Espíritos, q. 489 a 521"},
				{"nl_oficinas", "Estudo ou trabalho", "Servir também faz parte da recuperação.", "Nosso Lar, caps. 22 e 26"},
				{"nl_residencias", "Morador de Nosso Lar", "Recuperar-se leva tempo.", "Nosso Lar, caps. 7 e 17"}};
		for (int i = 0; i < rc.length; i++)
			m("nl_rc" + i, CHEGADA, rc[i][1], rc[i][0], JornadaRecemChegado.OBJETIVOS.get(i) + ".", rc[i][2], rc[i][3], "mundo espiritual", i == 0 ? "nl_despertar" : "nl_rc" + (i - 1), recemChegado(i));
		m("nl_renascer", CHEGADA, "Renascer", "nl_auxilio", "Quando quiser, use o atril do Ministério do Auxílio para reencarnar.", "Voltar à Terra é nova oportunidade.",
				"O Livro dos Espíritos, q. 166 a 170", "reencarnação", "nl_despertar", conquista("reencarnacao"));

		visita("nl_chegada", "Onde se desperta", "As Câmaras cuidam de quem chega em sofrimento.", "Nosso Lar, caps. 26 a 29", "mundo espiritual");
		visita("nl_governadoria", "O centro da cidade", "Da praça partem os seis Ministérios.", "Nosso Lar, cap. 8", "mundo espiritual");
		visita("nl_regeneracao", "Regeneração", "Atende os que chegam mais perturbados.", "Nosso Lar, cap. 11", "perturbação");
		visita("nl_auxilio", "Auxílio", "Acolhe, socorre e prepara a reencarnação.", "Nosso Lar, caps. 8 e 11", "reencarnação");
		visita("nl_comunicacao", "Comunicação", "Notícias da Terra pedem preparo e serenidade.", "Nosso Lar, cap. 23", "mediunidade");
		visita("nl_esclarecimento", "Esclarecimento", "Reúne estudo, ciência e arquivos.", "Nosso Lar, caps. 8 e 32", "estudo");
		visita("nl_elevacao", "Elevação", "A arte também educa o sentimento.", "Nosso Lar, cap. 45", "progresso");
		visita("nl_uniao", "União Divina", "Cuida das águas e da ligação com planos mais altos.", "Nosso Lar, cap. 10", "prece");
		visita("nl_bosque", "Bosque das Águas", "A água como veículo de fluidos, alimento e remédio na colônia.", "Nosso Lar, cap. 10", "fluido");
		visita("nl_musica", "Campo da Música", "Alegria simples e convivência.", "Nosso Lar, cap. 45", "progresso");
		m("nl_viagem", COLONIA, "Viajar de aeróbus", "nl_aerobus", "Clique no atril de uma estação, escolha um destino e viaje no carro aéreo.",
				"O carro corre a uns cinco metros do solo, cheio de passageiros, com paradas pelo caminho.", "Nosso Lar, cap. 10", "mundo espiritual", "nl_despertar",
				p -> DadosNarrativa.tem(p, net.mcreator.modespiritismominecraft.espiritismo.colonia.FrotaAerobus.MARCA_VIAGEM));
		visita("nl_oficinas", "Oficinas", "O trabalho é medido em horas de serviço: o bônus-hora.", "Nosso Lar, caps. 21 e 22", "trabalho");

		m("ver_nl_mirante_terra", COLONIA, "A Terra, lá longe", "nl_mirante_terra", "Vá de aeróbus até a estação Mirante da Terra e suba ao terraço para ver a Terra.",
				"Os mundos são solidários: a Terra é uma das muitas moradas onde o Espírito aprende.", "O Livro dos Espíritos, q. 55 e 176 (mirante criado para o jogo)", "pluralidade dos mundos", "nl_despertar",
				visitou("nl_mirante_terra"));

		for (Historias.Historia h : Historias.TODAS.values()) {
			Perfil perfil = Perfis.get(h.perfil());
			String lugar = switch (perfil == null ? "" : perfil.local()) {
				case "hospital" -> "nl_hospital";
				case "auxilio" -> "nl_auxilio";
				case "regeneracao" -> "nl_regeneracao";
				case "esclarecimento" -> "nl_esclarecimento";
				case "chegada" -> "nl_chegada";
				case "residencias" -> "nl_residencias";
				default -> "nl_oficinas";
			};
			m("his_" + h.id(), HISTORIAS, h.titulo(), lugar, "Procure " + (perfil == null ? "o morador" : perfil.nome()) + " e acompanhe a história até o fim.", "Tema: " + h.tema() + ".", h.referencia(),
					"caridade", "nl_despertar", p -> Historias.concluida(p, h));
		}

		for (Agenda.Evento e : Agenda.EVENTOS)
			m("com_" + e.id(), COMUNIDADE, e.titulo(), "", "Participe em Nosso Lar às " + Agenda.hora(e.inicio()) + ". Veja o local em /agenda.", "A vida em comum, com horários e tarefas partilhadas.",
					"Nosso Lar (rotina adaptada para o jogo)", "caridade", "nl_despertar", p -> DadosNarrativa.tem(p, "agenda:" + e.id()));

		// Capítulo "Pelos livros" (área "personagens"); os trabalhadores dos postos ficam no capítulo do Umbral, que nunca é sugerido sozinho.
		MissoesLivros.registrar(Missoes::m);

		m("umb_posto", UMBRAL, "Luz na neblina", "umb_posto", "Conheça um Posto de Socorro.", "O sofrimento não é condenação eterna: sempre há socorro.", "O Céu e o Inferno, 1ª parte, cap. VII; Nosso Lar, cap. 12",
				"perturbação", "", visitou("umb_posto"));
		m("umb_caldo", UMBRAL, "Um caldo e companhia", "umb_posto", "Sereno e orientado, sirva-se no caldeirão do refeitório e leve caldo a três leitos.", "Cuidar começa pelo simples: alimento, água e presença.",
				"Os Mensageiros, cap. 21", "caridade", "umb_posto", p -> DadosNarrativa.valor(p, AcoesPostos.CALDOS, 0) >= AcoesPostos.CALDOS_MISSAO);
		m("umb_transitoria", UMBRAL, "A casa de passagem", "umb_transitoria", "Opcional: visite a Casa Transitória.", "Quem está de passagem também precisa de abrigo.", "Obreiros da Vida Eterna, caps. 4 a 10",
				"caridade", "umb_posto", visitou("umb_transitoria"));
		m("umb_defesas", UMBRAL, "Defesas que não ferem", "umb_transitoria", "Na Casa Transitória, clique na agulha de aviso do átrio e num gerador do pátio.", "É possível proteger sem ferir e sem odiar quem ataca.",
				"Obreiros da Vida Eterna, caps. 4 e 10; Os Mensageiros, cap. 20", "caridade", "umb_transitoria", AcoesPostos::conheceDefesas);
		m("umb_avancado", UMBRAL, "Luzes no caminho", "umb_avancado", "Opcional: encontre um posto avançado.", "Há socorro espalhado pelo caminho, não só num lugar.", "Os Mensageiros, cap. 30",
				"perturbação", "umb_posto", visitou("umb_avancado"));
		m("umb_vale", UMBRAL, "Aprendiz da caravana", "umb_vale", "Opcional, tema sensível: acompanhe a caravana de socorro até o fim.", "Presença e escuta valem mais que discurso.",
				"Inspirado em Memórias de um Suicida, 1ª parte", "caridade", "umb_posto", p -> p instanceof ServerPlayer sp && ValeSombras.missao(sp) >= ValeSombras.MISSAO_CONCLUIDA);
		m("umb_colonia", UMBRAL, "Um lugar para se refazer", "umb_colonia", "Opcional: conheça a Colônia de Recuperação.", "A recuperação é gradual e acompanhada.",
				"Inspirado em Memórias de um Suicida, 1ª parte, cap. III", "perturbação", "umb_posto", visitou("umb_colonia"));
	}

	public static Missao get(String id) {
		return id == null ? null : TODAS.get(id);
	}

	/** Vezes que o jogador usou a habilidade do caminho (somadas em Habilidades.usar). */
	private static Predicate<Player> usos(ClasseEspiritual c, int n) {
		return p -> DadosNarrativa.valor(p, "habilidade:" + c.name(), 0) >= n;
	}

	public static boolean visivel(Player p, Missao m) {
		if (m.capitulo().equals(CAMINHO) && !m.id().startsWith("cam_" + Moralidade.classe(p).name().toLowerCase(java.util.Locale.ROOT)))
			return false;
		// O que só acontece do outro lado não aparece para quem está na Terra sem a faculdade: seria contar que há alguém ali.
		if (m.id().equals("tl_medium") && !m.feita().test(p) && !Mediunidade.tem(p, Faculdade.VIDENCIA) && !Mediunidade.tem(p, Faculdade.AUDIENCIA))
			return false;
		if (m.id().equals("tl_espirito") && !m.feita().test(p) && !Mediunidade.emEspirito(p))
			return false;
		return Lugares.visivel(p, Lugares.get(m.lugar()));
	}

	public static int estado(Player p, Missao m) {
		if (m.feita().test(p))
			return CONCLUIDA;
		Missao antes = get(m.requer());
		return antes == null || antes.feita().test(p) ? DISPONIVEL : BLOQUEADA;
	}

	/** Missões abertas de um lugar: é a ligação "cheguei aqui, e agora?". */
	public static List<Missao> abertasEm(Player p, String lugar) {
		List<Missao> r = new ArrayList<>();
		for (Missao m : TODAS.values())
			if (m.lugar().equals(lugar) && visivel(p, m) && estado(p, m) == DISPONIVEL)
				r.add(m);
		return r;
	}

	/** Próxima sugestão depois de {@code m}: a que ela libera, senão outra do capítulo, senão a primeira aberta de todas. */
	public static Missao proxima(Player p, Missao m) {
		Missao noCapitulo = null, qualquer = null;
		for (Missao o : TODAS.values()) {
			if (o == m || !visivel(p, o) || estado(p, o) != DISPONIVEL)
				continue;
			// O Umbral nunca é sugerido automaticamente: ir até lá é escolha do jogador.
			if (o.capitulo().equals(UMBRAL) && (m == null || !m.capitulo().equals(UMBRAL)))
				continue;
			if (m != null && o.requer().equals(m.id()) && o.capitulo().equals(m.capitulo()))
				return o;
			if (m != null && noCapitulo == null && o.capitulo().equals(m.capitulo()))
				noCapitulo = o;
			if (qualquer == null)
				qualquer = o;
		}
		return noCapitulo != null ? noCapitulo : qualquer;
	}
}
