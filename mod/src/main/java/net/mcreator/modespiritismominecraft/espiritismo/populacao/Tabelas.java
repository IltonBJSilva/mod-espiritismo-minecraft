package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import java.util.List;
import java.util.ArrayList;

/**
 * Tabelas de que nasce cada morador registrado (ver {@link Censo}). Só dados: a ORDEM das listas faz parte da
 * identidade (mudar a ordem muda quem é quem nos mundos existentes); acrescente itens no fim com consciência disso.
 * Textos originais do jogo. Marcas de concordância no formato de {@link Texto}.
 */
public final class Tabelas {
	private Tabelas() {
	}

	private static List<String> palavras(String s) {
		return List.of(s.trim().split("\\s*,\\s*"));
	}

	// ================================================================ Nomes

	public static final List<String> NOMES_F = palavras("""
			Maria, Ana, Francisca, Antônia, Adriana, Juliana, Márcia, Fernanda, Patrícia, Aline, Sandra, Camila, Amanda, Bruna, Jéssica, Letícia, Júlia, Luciana,
			Vanessa, Mariana, Gabriela, Vera, Vitória, Larissa, Cláudia, Beatriz, Rita, Luana, Sônia, Renata, Eliane, Josefa, Simone, Natália, Cristiane, Carla,
			Débora, Rosângela, Jaqueline, Rosa, Daniela, Aparecida, Marlene, Terezinha, Raimunda, Andréia, Fabiana, Lúcia, Raquel, Ângela, Rafaela, Joana, Luzia,
			Elaine, Daniele, Regina, Alice, Elza, Alzira, Aurora, Amélia, Zilda, Odete, Iracema, Jandira, Conceição, Nair, Dirce, Ivone, Olga, Lourdes, Neusa,
			Cecília, Elisa, Eunice, Edite, Esmeralda, Eulália, Firmina, Georgina, Guiomar, Hilda, Idalina, Isaura, Ivete, Juraci, Leonor, Lídia, Madalena, Margarida,
			Matilde, Mercedes, Norma, Ondina, Palmira, Quitéria, Rute, Sebastiana, Sílvia, Tereza, Valdete, Violeta, Zenaide, Zulmira, Helenice, Anita, Berenice,
			Celeste, Diva, Emília, Estela, Flora, Graça, Heloísa, Irene, Jacira, Laís, Lígia, Marilda, Miriam, Nazaré, Otília, Penha, Rosana, Selma, Talita, Úrsula""");

	public static final List<String> NOMES_M = palavras("""
			José, João, Antônio, Francisco, Carlos, Paulo, Pedro, Lucas, Luiz, Marcos, Gabriel, Rafael, Daniel, Marcelo, Bruno, Eduardo, Felipe, Raimundo,
			Rodrigo, Manoel, Mateus, André, Fernando, Fábio, Leonardo, Gustavo, Guilherme, Leandro, Tiago, Anderson, Ricardo, Márcio, Jorge, Alexandre, Roberto,
			Edson, Diego, Vítor, Sérgio, Cláudio, Geraldo, Adriano, Luciano, Júlio, Renato, Alex, Vinícius, Rogério, Samuel, Ronaldo, Mário, Flávio, Igor, Douglas,
			Davi, Jeferson, Cícero, Miguel, Robson, Danilo, Henrique, Benedito, Joaquim, Osvaldo, Valdir, Wilson, Nélson, Milton, Gilberto, Expedito, Agenor,
			Alcides, Amadeu, Arlindo, Armando, Arnaldo, Augusto, Avelino, Belmiro, Clóvis, Damião, Dirceu, Durval, Élcio, Eliseu, Emanuel, Ernesto, Eugênio,
			Evaristo, Firmino, Gaspar, Germano, Heitor, Hélio, Hermes, Honório, Inácio, Isaías, Ivan, Jacinto, Jaime, Juvenal, Laerte, Leopoldo, Lourival, Macário,
			Moacir, Natanael, Nilton, Odair, Onofre, Orlando, Otacílio, Plínio, Quirino, Reinaldo, Rubens, Salvador, Sílvio, Teófilo, Ubirajara, Valdemar, Vicente, Zacarias""");

	/** Primeiro sobrenome. Junto com {@link #SOBRENOMES_2} (sem interseção) forma pares únicos: ver {@link Censo#par}. */
	public static final List<String> SOBRENOMES_1 = palavras("""
			Abreu, Aguiar, Alencar, Almeida, Alvarenga, Alves, Amaral, Amorim, Andrade, Antunes, Aquino, Aragão, Araújo, Arruda, Azevedo, Bandeira, Barbosa,
			Barcelos, Barreto, Barros, Bastos, Batista, Benevides, Bittencourt, Borba, Borges, Braga, Brandão, Brito, Bueno, Cabral, Caldas, Calixto, Câmara,
			Camargo, Campos, Cardoso, Carneiro, Carvalho, Castro, Cavalcante, Cerqueira, Chagas, Coelho, Cordeiro, Correia, Coutinho, Couto, Cunha, Custódio,
			Damasceno, Dantas, Delgado, Diniz, Domingues, Drumond, Duarte, Esteves, Evangelista, Falcão, Farias, Feitosa, Figueiredo, Fonseca, Fontes, Fraga,
			Furtado, Galvão, Gouveia, Guedes, Guerra, Guimarães, Gusmão, Holanda, Jardim, Junqueira, Lacerda, Lage, Leal, Leão, Leitão, Leme, Linhares, Lobato,
			Lopes, Macedo, Machado, Maciel, Magalhães, Maia, Malta, Marinho, Marques, Matias, Medeiros, Meireles, Mendonça, Mesquita, Miranda, Monteiro, Moraes, Moreira,
			Moura, Muniz""");

	public static final List<String> SOBRENOMES_2 = palavras("""
			da Silva, dos Santos, de Oliveira, de Souza, Rodrigues, Ferreira, Pereira, de Lima, Gomes, da Costa, Ribeiro, Martins, Rocha, Dias, do Nascimento,
			Nunes, Vieira, Soares, Fernandes, Freitas, da Cruz, Ramos, Santana, Teixeira, Mendes, Pinto, Nóbrega, Neves, Nogueira, Pires, Reis, Rezende, Rios, Sales,
			Sampaio, Saraiva, Seixas, Serra, Severo, Simões, Siqueira, Tavares, Toledo, Torres, Trindade, Valente, Valadares, Vargas, Vasconcelos, Veloso, Viana, Vidal,
			Vilela, Xisto, Zanetti, Bianchi, Rossi, Moretti, Ferrari, Schmidt, Becker, Müller, Kowalski, Nakamura, Tanaka, Haddad, Salomão, Paiva, Pacheco, Padilha, Paixão,
			Palhares, Parente, Passos, Patrocínio, Peçanha, Pedrosa, Peixoto, Penteado, Pessoa, Pimenta, Pimentel, Pinheiro, Pontes, Porto, Prado, Quadros, Queiroz, Quintela,
			Rabelo, Rangel, Rego, Rosário, Salgado, Sarmento, da Conceição, de Jesus, da Luz, dos Anjos, da Mata, do Vale, das Flores, da Rosa, Quintanilha""");

	// ================================================================ Origem (usada em "Sou ...", "gente ...")

	public static final List<String> ORIGENS = List.of("de Ouro Preto, em Minas Gerais", "de Diamantina, em Minas Gerais", "de Uberaba, em Minas Gerais", "de Juiz de Fora, em Minas Gerais",
			"de Montes Claros, no norte de Minas", "de São João del-Rei, em Minas Gerais", "de um sítio perto de Sacramento, em Minas Gerais", "de Poços de Caldas, em Minas Gerais",
			"de Niterói, do outro lado da baía", "de Petrópolis, na serra fluminense", "de Campos dos Goytacazes, no estado do Rio", "de Madureira, no Rio de Janeiro", "da Tijuca, no Rio de Janeiro",
			"de Paraty, no litoral fluminense", "de Vassouras, no vale do Paraíba", "de Santos, no litoral paulista", "de Campinas, em São Paulo", "do Brás, em São Paulo", "de Ribeirão Preto, em São Paulo",
			"de Sorocaba, em São Paulo", "de Bauru, em São Paulo", "de uma colônia de café perto de Franca, em São Paulo", "de Vitória, no Espírito Santo", "de Cachoeiro de Itapemirim, no Espírito Santo",
			"de Salvador, na Bahia", "de Feira de Santana, na Bahia", "de Ilhéus, na Bahia", "de Juazeiro, na beira do São Francisco", "de uma vila da Chapada Diamantina, na Bahia", "de Aracaju, em Sergipe",
			"de Penedo, em Alagoas", "de Maceió, em Alagoas", "do Recife, em Pernambuco", "de Olinda, em Pernambuco", "de Caruaru, em Pernambuco", "de Garanhuns, em Pernambuco",
			"de Campina Grande, na Paraíba", "de João Pessoa, na Paraíba", "de Natal, no Rio Grande do Norte", "de Mossoró, no Rio Grande do Norte", "de Fortaleza, no Ceará", "de Aracati, no litoral do Ceará",
			"do Crato, no sul do Ceará", "de Teresina, no Piauí", "de Parnaíba, no Piauí", "de São Luís, no Maranhão", "de Alcântara, no Maranhão", "de Belém, no Pará", "de Santarém, na beira do Tapajós",
			"da ilha de Marajó, no Pará", "de Manaus, no Amazonas", "de uma vila de seringueiros, no Acre", "de Porto Velho, em Rondônia", "de Macapá, no Amapá", "de Cuiabá, em Mato Grosso",
			"de Corumbá, na beira do Pantanal", "de Campo Grande, em Mato Grosso do Sul", "da cidade de Goiás, em Goiás", "de Pirenópolis, em Goiás", "de Porto Nacional, no Tocantins", "de Curitiba, no Paraná",
			"de Paranaguá, no Paraná", "de Londrina, no Paraná", "de Florianópolis, em Santa Catarina", "de Blumenau, em Santa Catarina", "de Lages, na serra catarinense", "de Porto Alegre, no Rio Grande do Sul",
			"de Pelotas, no Rio Grande do Sul", "de Bagé, na fronteira gaúcha", "de Caxias do Sul, na serra gaúcha", "de um povoado do sertão do Seridó", "de uma vila de pescadores no sul da Bahia");

	// ================================================================ Profissão na última existência

	/**
	 * @param minAnos,maxAnos há quantos anos a pessoa pode ter partido para ter exercido este ofício (evita anacronismo)
	 * @param lembranca       o que ficou do ofício (frase completa)
	 */
	public record Profissao(String m, String f, int minAnos, int maxAnos, String lembranca) {
		public String nome(boolean mulher) {
			return mulher ? f : m;
		}
	}

	public static final List<Profissao> PROFISSOES = new ArrayList<>();

	private static void prof(String m, String f, int min, int max, String lembranca) {
		PROFISSOES.add(new Profissao(m, f, min, max, lembranca));
	}

	static {
		prof("carpinteiro", "carpinteira", 0, 250, "Aprendi a medir duas vezes e cortar uma; serve para madeira e serve para palavra.");
		prof("pedreiro", "pedreira", 0, 250, "Levantei muita parede sem saber o nome de quem ia morar atrás dela.");
		prof("padeiro", "padeira", 0, 200, "Acordava antes do sol; até hoje o cheiro de pão me dá coragem.");
		prof("costureiro", "costureira", 0, 200, "Quem costura aprende que remendo bem feito também é bonito.");
		prof("lavrador", "lavradora", 0, 250, "A terra me ensinou a esperar sem ficar de braços cruzados.");
		prof("pescador", "pescadora", 0, 250, "No mar a gente aprende a respeitar o que é maior.");
		prof("professor primário", "professora primária", 0, 120, "Ensinei muita gente a ler e só aqui entendi quanto os alunos me ensinaram.");
		prof("enfermeiro", "enfermeira", 0, 90, "Segurei muitas mãos. Hoje sei que esse era o melhor do serviço.");
		prof("motorista de ônibus", "motorista de ônibus", 0, 85, "Eu achava que só levava gente; levava também o cansaço e a esperança de cada um.");
		prof("cozinheiro", "cozinheira", 0, 200, "Panela no fogo não gosta de pressa nem de distração.");
		prof("alfaiate", "modista", 20, 200, "Tomando medidas, vi que ninguém é igual dos dois lados.");
		prof("ferreiro", "ferreira", 50, 250, "O ferro só cede quando está quente; as pessoas, quando estão calmas.");
		prof("sapateiro", "sapateira", 5, 200, "Pelo sapato gasto eu sabia quem andava muito pelos outros.");
		prof("telefonista", "telefonista", 20, 100, "Passei a vida ligando uma voz a outra e quase nunca parei para ouvir a minha.");
		prof("ferroviário", "ferroviária", 10, 140, "Trem que sai no horário é o trabalho de vinte pessoas que ninguém vê.");
		prof("feirante", "feirante", 0, 150, "Na feira se aprende a dar bom-dia até em dia ruim.");
		prof("lavador de roupa", "lavadeira", 30, 200, "Mancha antiga não sai no grito: sai com água, sabão e paciência.");
		prof("farmacêutico", "farmacêutica", 0, 150, "Vi que metade de quem entrava queria remédio e a outra metade queria conversa.");
		prof("médico", "médica", 0, 130, "Estudei o corpo a vida toda e me esqueci de perguntar pela pessoa.");
		prof("advogado", "advogada", 0, 130, "Ganhei causas que hoje eu preferia ter resolvido com um aperto de mão.");
		prof("músico de banda", "musicista", 0, 180, "Numa banda, quem não escuta o colega estraga a música de todos.");
		prof("bibliotecário", "bibliotecária", 0, 110, "Guardei livros demais e abri de menos.");
		prof("pintor de paredes", "pintora de paredes", 0, 150, "Parede mal preparada não segura tinta; pressa mal pensada também não segura.");
		prof("jardineiro", "jardineira", 0, 200, "Planta não obedece a ordem, só a cuidado.");
		prof("marinheiro", "marinheira", 0, 200, "Conheci muitos portos e demorei a aprender a chegar.");
		prof("operário de tecelagem", "tecelã", 10, 140, "Um fio sozinho não aquece ninguém.");
		prof("parteiro prático", "parteira", 20, 250, "Vi muita gente chegar ao mundo; aqui vi que partir se parece com aquilo.");
		prof("vaqueiro", "vaqueira", 0, 250, "Boi assustado não se leva com grito. Gente também não.");
		prof("tropeiro", "tropeira", 90, 250, "Fiz muita estrada com carga pesada; a pior carga eu levava calada no peito.");
		prof("seringueiro", "seringueira", 10, 150, "Na mata a gente anda só e aprende a falar baixo.");
		prof("garimpeiro", "garimpeira", 0, 250, "Revirei muita terra atrás de brilho e deixei em casa o que brilhava.");
		prof("contador", "contadora", 0, 120, "Fechei balanços a vida inteira e nunca tinha feito o meu.");
		prof("bancário", "bancária", 0, 90, "Contei muito dinheiro dos outros. Nenhuma nota veio comigo.");
		prof("dono de armazém", "dona de armazém", 0, 200, "O caderno do fiado me ensinou mais sobre as pessoas do que os livros.");
		prof("carteiro", "carteira dos Correios", 0, 140, "Levei notícia boa e notícia triste com o mesmo passo, e hoje acho que podia ter esperado um pouco na porta.");
		prof("agente comunitário de saúde", "agente comunitária de saúde", 0, 30, "Bati de porta em porta e vi quanta falta faz alguém que pergunte.");
		prof("técnico em eletrônica", "técnica em eletrônica", 0, 55, "Quase todo defeito era um contato frouxo. Entre pessoas também.");
		prof("programador", "programadora", 0, 40, "Passei anos procurando erro em código; aqui estou aprendendo a procurar sem me culpar.");
		prof("vigia noturno", "vigia noturna", 0, 120, "De madrugada a gente escuta melhor.");
		prof("caminhoneiro", "caminhoneira", 0, 80, "Rodei o país inteiro para descobrir que saudade não tem acostamento.");
		prof("artesão", "artesã", 0, 250, "Peça feita à mão nunca sai igual, e é isso que tem valor.");
		prof("oleiro", "oleira", 0, 250, "Barro ressecado volta a servir: basta água e mão paciente.");
		prof("estudante", "estudante", 0, 90, "Parti cedo, no meio dos estudos. Me consolou saber que nada do que aprendi se perdeu.");
		prof("fotógrafo", "fotógrafa", 0, 130, "Procurei a melhor luz nos outros e demorei a me virar para ela.");
		prof("barbeiro", "cabeleireira", 0, 180, "Na cadeira do salão todo mundo acaba contando a verdade.");
		prof("mecânico", "mecânica", 0, 100, "Motor avisa antes de quebrar. A gente também avisa, só que ninguém presta atenção.");
		prof("bombeiro", "bombeira", 0, 130, "Aprendi que coragem é ter medo e ir com os outros.");
		prof("soldado", "enfermeira militar", 20, 160, "Do uniforme só guardei a disciplina de não deixar ninguém para trás.");
		prof("sacristão", "zeladora de capela", 10, 220, "Cuidei da casa de oração por muitos anos; o respeito por toda fé sincera veio comigo.");
		prof("empregado doméstico", "empregada doméstica", 0, 140, "Cuidei da casa dos outros a vida toda. Aqui me perguntaram, pela primeira vez, do que eu precisava.");
		prof("gari", "gari", 0, 110, "Rua limpa ninguém repara; suja, todo mundo reclama. Aprendi a não trabalhar por elogio.");
		prof("engenheiro", "engenheira", 0, 130, "Calculei pontes sem cair uma; as que ligam pessoas me deram mais trabalho.");
		prof("jornalista", "jornalista", 0, 140, "Escrevi muita notícia correndo. Hoje confiro duas vezes antes de contar.");
		prof("ator de circo", "artista de circo", 0, 160, "Debaixo da lona aprendi a cair e a levantar sorrindo.");
		prof("violeiro", "cantadeira", 0, 220, "Moda de viola ensina que silêncio também é nota.");
		prof("cuidador de idosos", "cuidadora de idosos", 0, 45, "Quem tem pressa não serve para esse ofício. Aprendi isso com uma senhora de noventa anos.");
		prof("relojoeiro", "relojoeira", 10, 160, "Peça pequena também para o relógio. Ninguém é pequeno demais para fazer falta.");
		prof("estivador", "operária do porto", 10, 140, "Peso repartido é metade do peso: foi o cais que me ensinou.");
		prof("apicultor", "apicultora", 0, 150, "Abelha sente a nossa agitação. Tive de aprender calma por necessidade.");
		prof("doceiro", "doceira", 0, 220, "Doce passa do ponto num instante de distração; bondade exagerada também.");
		prof("funcionário público", "funcionária pública", 0, 140, "Carimbei muito papel sem levantar os olhos para quem esperava. Hoje levanto.");
		prof("veterinário", "veterinária", 0, 90, "Bicho não sabe explicar a dor. A gente aprende a perceber.");
		prof("cobrador de bonde", "cobradora de ônibus", 30, 110, "Eu sabia o ponto de cada passageiro e não sabia o nome de nenhum.");
		prof("boiadeiro", "tiradora de leite", 0, 200, "Madrugada fria e leite quente: disso ainda sinto falta.");
		prof("rendeiro", "rendeira", 0, 250, "Renda se faz com mil nós pequenos e nenhum apressado.");
		prof("eletricista", "eletricista", 0, 110, "Passei a vida levando luz para dentro das casas, sem pensar muito na minha.");
		prof("dono de casa", "dona de casa", 0, 200, "Serviço de casa só aparece quando falta. Aqui me ensinaram a dar valor ao que fiz.");
		prof("auxiliar de creche", "auxiliar de creche", 0, 60, "Criança percebe na hora quando a gente está só de corpo presente.");
	}

	public static int profissao(String nomeM) {
		for (int i = 0; i < PROFISSOES.size(); i++)
			if (PROFISSOES.get(i).m().equals(nomeM))
				return i;
		throw new IllegalArgumentException("profissão desconhecida: " + nomeM);
	}

	// ================================================================ Temperamento

	/** {@code jeito}: adjetivo com marca de gênero; {@code vicios}: frases curtas que a pessoa costuma soltar. */
	public record Temperamento(String jeito, List<String> vicios) {
	}

	public static final List<Temperamento> TEMPERAMENTOS = List.of(
			new Temperamento("tímid{o|a}", List.of("Desculpe, falo pouco.", "Não repare no meu jeito.", "Fico sem graça de falar de mim.")),
			new Temperamento("bem-humorad{o|a}", List.of("Pode rir, eu deixo.", "Conto isso rindo, mas foi sério.", "Bom humor também ajuda, viu?")),
			new Temperamento("pensativ{o|a}", List.of("Penso muito nisso.", "Deixe-me achar a palavra certa.", "Ainda estou pensando a respeito.")),
			new Temperamento("falante", List.of("Se eu falar demais, me avise.", "Eu começo e não paro, já sei.", "Prometo ser breve. Quase prometo.")),
			new Temperamento("calm{o|a}", List.of("Sem pressa.", "Com calma a gente se entende.", "Cada coisa a seu tempo.")),
			new Temperamento("prátic{o|a}", List.of("Falando claro, é isso.", "Gosto das coisas simples.", "O resto se vê fazendo.")),
			new Temperamento("curios{o|a}", List.of("E você, o que acha?", "Pergunto tudo a todo mundo.", "Quanto mais aprendo, mais pergunto.")),
			new Temperamento("carinhos{o|a}", List.of("Que bom que você parou para conversar.", "Venha sempre que quiser.", "Fico feliz com a sua companhia.")),
			new Temperamento("discret{o|a}", List.of("Mas isso fica entre nós.", "Não gosto de fazer alarde.", "Digo só o que me toca dizer.")),
			new Temperamento("teimos{o|a}", List.of("Sou teimosia pura, mas estou melhorando.", "Dou o braço a torcer aos poucos.", "Já discuti muito por menos.")),
			new Temperamento("sonhador{|a}", List.of("Às vezes me perco olhando o céu daqui.", "Gosto de imaginar o que vem depois.", "Vivo meio no mundo da lua, eu sei.")),
			new Temperamento("saudos{o|a}", List.of("Tem dia que a lembrança vem forte.", "Saudade boa também existe.", "Certas coisas a gente não esquece.")));

	// ================================================================ Gostos ("gosto de ...") com o lugar onde a pessoa costuma estar

	public record Gosto(String texto, String zona) {
	}

	public static final List<Gosto> GOSTOS = List.of(new Gosto("ouvir o coro ensaiar", "campo_da_musica"), new Gosto("caminhar na beira do lago", "lago"), new Gosto("olhar as fontes da praça", "praca"),
			new Gosto("ler debaixo das árvores", "bosque"), new Gosto("conversar nos bancos da praça", "praca"), new Gosto("ver o aeróbus chegar", "estacao_aerobus"),
			new Gosto("cuidar de um vaso de violetas", "residencias"), new Gosto("visitar os Jardins de Cura", "jardins_de_cura"), new Gosto("folhear livros antigos", "biblioteca_atrio"),
			new Gosto("escutar o rio passar debaixo da ponte", "ponte_rio_azul"), new Gosto("acompanhar as palestras", "auditorio"), new Gosto("tocar viola baixinho", "campo_da_musica"),
			new Gosto("contar histórias a quem chega", "praca"), new Gosto("ficar em silêncio perto da água", "lago"), new Gosto("aprender canções novas", "elevacao"),
			new Gosto("reparar nas flores de cada casa", "residencias"), new Gosto("jogar conversa fora com os vizinhos", "residencias"), new Gosto("desenhar as torres da cidade", "governadoria"),
			new Gosto("andar sem destino pelas avenidas", "praca"), new Gosto("ver o entardecer com os amigos", "bosque"), new Gosto("escrever cartas que ainda não posso mandar", "torre_comunicacao"),
			new Gosto("cantarolar enquanto trabalho", "campo_da_musica"), new Gosto("observar os pássaros do parque", "bosque"), new Gosto("ouvir os mais antigos contarem casos", "praca"),
			new Gosto("ajudar nas mudas do viveiro", "jardins_de_cura"), new Gosto("estudar em voz alta", "escola"), new Gosto("arrumar a mesa para muita gente", "residencias"),
			new Gosto("sentar perto da música, sem dizer nada", "elevacao"), new Gosto("consertar coisas pequenas", "oficinas"), new Gosto("decorar poemas", "biblioteca_atrio"),
			new Gosto("ensinar os caminhos a quem se perdeu", "praca"), new Gosto("sentir o cheiro da terra molhada", "jardins_de_cura"), new Gosto("assistir às aulas ao ar livre", "bosque"),
			new Gosto("bordar com linha azul", "residencias"), new Gosto("comparar as flores de um mês com as do outro", "jardins_de_cura"), new Gosto("ver as luzes da Governadoria à noite", "governadoria"),
			new Gosto("ajudar a afinar os instrumentos", "campo_da_musica"), new Gosto("olhar o mapa da cidade e escolher uma rua nova", "praca"), new Gosto("ouvir a chuva fina no jardim", "bosque"),
			new Gosto("tomar o caldo em boa companhia", "auxilio"));

	/** "estou aprendendo ..." */
	public static final List<String> APRENDIZADOS = List.of("a ouvir até o fim antes de responder", "a pedir ajuda sem vergonha", "a perdoar aos poucos", "a não querer resolver tudo sozinh{o|a}",
			"a orar sem pressa", "a cuidar do pensamento antes da palavra", "a receber elogio sem me envaidecer", "a esperar a hora do outro", "a falar da saudade sem me afogar nela",
			"a rir dos meus próprios enganos", "a ler com atenção, um parágrafo por dia", "a trabalhar em equipe", "a não comparar a minha caminhada com a de ninguém", "a dizer não sei",
			"a agradecer as coisas pequenas", "a calar quando a conversa vira queixa", "a pedir desculpas primeiro", "a descansar sem culpa", "a confiar de novo nas pessoas", "a terminar o que começo",
			"a chegar na hora", "a escutar música com atenção", "a cuidar de plantas", "enfermagem com quem tem prática", "a escrever com letra firme", "a não julgar quem ainda está confuso",
			"a repartir as tarefas", "a me despedir sem desespero", "a aceitar correção", "a guardar segredo do bem que faço", "a lembrar o passado sem me castigar", "a perguntar antes de concluir",
			"a costurar", "a cantar no coro", "a dominar a impaciência", "a respeitar quem pensa diferente", "a ajudar sem mandar", "a olhar nos olhos quando converso", "a cumprir promessa pequena",
			"a dormir em paz com o dia que passou");

	// ================================================================ Tarefas na colônia

	/** O gesto que se vê no trabalho. */
	public enum Gesto {
		REPOUSO, ATENDER, VARRER, JARDIM, LER, ESCREVER, CONSERTAR, SERVIR, ANDAR, CANTAR, ENSINAR
	}

	/**
	 * @param papel   nome da função (com marca de gênero), mostrado sob o nome
	 * @param onde    "na Biblioteca", "no Hospital"
	 * @param deOnde  "da biblioteca", "do hospital" (para apontar a pessoa: "conhece a Fulana, das oficinas?")
	 * @param setor   chave do setor, para colegas de trabalho
	 * @param faz     o que a pessoa faz, na 1ª pessoa ("cuido da ...")
	 * @param detalhe uma frase sobre o serviço
	 * @param graus   graus que assumem a tarefa (letras de {@link Grau#letra})
	 */
	public record Tarefa(String papel, TipoNpc tipo, String zona, String onde, String deOnde, String setor, String graus, Gesto gesto, boolean noturna, String estilo, String faz, String detalhe) {
	}

	public static final List<Tarefa> TAREFAS = new ArrayList<>();

	private static void t(String papel, TipoNpc tipo, String zona, String onde, String deOnde, String setor, String graus, Gesto g, boolean noturna, String estilo, String faz, String detalhe) {
		TAREFAS.add(new Tarefa(papel, tipo, zona, onde, deOnde, setor, graus, g, noturna, estilo, faz, detalhe));
	}

	static {
		// ---- Recém-chegados em recuperação (R): ainda recebem cuidado
		t("em recuperação", TipoNpc.PACIENTE, "hospital", "no Hospital", "do hospital", "auxilio", "R", Gesto.REPOUSO, false, "tunica", "estou em tratamento", "Os enfermeiros vêm duas vezes por dia, com água e uma palavra boa.");
		t("em recuperação", TipoNpc.PACIENTE, "hospital_alas", "nas alas do Hospital", "das alas do hospital", "auxilio", "R", Gesto.REPOUSO, false, "tunica", "descanso e faço o que os enfermeiros pedem",
				"Já consigo andar até a janela e voltar.");
		t("em recuperação", TipoNpc.PACIENTE, "jardins_de_cura", "nos Jardins de Cura", "dos Jardins de Cura", "auxilio", "R", Gesto.REPOUSO, false, "tunica", "tomo ar e caminho um pouco por dia",
				"Dizem que as plantas ajudam a acalmar. Comigo ajudam mesmo.");
		t("em recuperação", TipoNpc.PACIENTE, "camaras_retificacao", "nas Câmaras de Retificação", "das Câmaras", "regeneracao", "R", Gesto.REPOUSO, false, "tunica", "estou recebendo cuidados",
				"Aqui a luz é mais fraca, para não cansar quem chegou há pouco.");
		t("recém-chegad{o|a}", TipoNpc.RECEM_CHEGADO, "chegada", "perto da chegada", "da recepção", "auxilio", "R", Gesto.REPOUSO, false, "tunica", "espero me explicarem as coisas, uma de cada vez",
				"Me deram um caldo quente e não me perguntaram nada.");
		t("recém-chegad{o|a}", TipoNpc.RECEM_CHEGADO, "auxilio", "no Ministério do Auxílio", "do Auxílio", "auxilio", "R", Gesto.REPOUSO, false, "tunica", "converso com os orientadores e descanso",
				"Tenho hora marcada para conversar e hora marcada para não fazer nada.");
		// ---- Em adaptação (A): tarefas leves
		t("em adaptação", TipoNpc.MORADOR, "jardins_de_cura", "nos Jardins de Cura", "dos Jardins de Cura", "auxilio", "A", Gesto.JARDIM, false, "camisa", "ajudo a regar os canteiros",
				"Começaram me dando um regador pequeno. Entendi o recado: um pouco por vez.");
		t("em adaptação", TipoNpc.MORADOR, "praca", "na Praça", "da praça", "governadoria", "A", Gesto.VARRER, false, "trabalho", "ajudo a manter a praça limpa", "Varrer me acalma. No fim dá para ver o que a gente fez.");
		t("em adaptação", TipoNpc.MORADOR, "auxilio", "no Ministério do Auxílio", "do Auxílio", "auxilio", "A", Gesto.SERVIR, false, "camisa", "ajudo a servir o caldo", "Há pouco tempo era eu quem recebia a tigela.");
		t("em adaptação", TipoNpc.MORADOR, "biblioteca", "na Biblioteca", "da biblioteca", "esclarecimento", "A", Gesto.LER, false, "estudo", "ajudo a limpar as estantes e leio um pouco", "Me deixam ler o que limpo. Por isso limpo devagar.");
		t("em adaptação", TipoNpc.MORADOR, "oficinas", "nas Oficinas", "das oficinas", "comunicacao", "A", Gesto.CONSERTAR, false, "trabalho", "separo ferramentas e peças pequenas", "Fazer alguma coisa com as mãos me devolveu o sono.");
		t("em adaptação", TipoNpc.MORADOR, "residencias", "no bairro residencial", "do bairro residencial", "regeneracao", "A", Gesto.VARRER, false, "camisa", "ajudo os vizinhos com as calçadas e os jardins",
				"Estou reaprendendo a ter vizinhos.");
		t("em adaptação", TipoNpc.MORADOR, "elevacao", "no Ministério da Elevação", "da Elevação", "elevacao", "A", Gesto.CANTAR, false, "vestido", "acompanho os ensaios e arrumo as cadeiras", "Ainda não canto. Mas já bato o compasso com o pé.");
		// ---- Aprendizes (P), trabalhadores (T), instrutores (I), benfeitores (B)
		t("auxiliar de enfermagem", TipoNpc.ENFERMEIRO, "hospital", "no Hospital", "do hospital", "auxilio", "PT", Gesto.ATENDER, false, "saude", "levo água, arrumo leitos e faço companhia aos doentes",
				"Às vezes o melhor remédio da hora é puxar uma cadeira e ficar.");
		t("enfermeir{o|a}", TipoNpc.ENFERMEIRO, "hospital_alas", "nas alas do Hospital", "das alas do hospital", "auxilio", "TI", Gesto.ATENDER, false, "saude", "cuido dos que chegaram mais cansados",
				"Cada leito tem um ritmo. Quem quer apressar atrapalha.");
		t("enfermeir{o|a} da noite", TipoNpc.ENFERMEIRO, "hospital", "no Hospital", "do turno da noite", "auxilio", "PTI", Gesto.ATENDER, true, "saude", "faço o turno da noite", "De noite o medo cresce. Uma voz calma no corredor já ajuda.");
		t("servidor{|a} das Câmaras", TipoNpc.ENFERMEIRO, "camaras_retificacao", "nas Câmaras de Retificação", "das Câmaras", "regeneracao", "TI", Gesto.ATENDER, false, "saude",
				"limpo, consolo e escuto os irmãos mais perturbados", "Lá se começa pela limpeza. Quem não quer varrer ainda não está pronto para consolar.");
		t("servidor{|a} da noite", TipoNpc.ENFERMEIRO, "regeneracao", "no Ministério da Regeneração", "da Regeneração", "regeneracao", "PT", Gesto.ATENDER, true, "saude", "fico de vigília com quem não consegue descansar",
				"Aprendi a ficar perto sem encher o silêncio.");
		t("orientador{|a}", TipoNpc.ORIENTADOR, "chegada", "na chegada", "da recepção", "auxilio", "TI", Gesto.ATENDER, false, "tunica", "recebo quem acaba de chegar", "Primeiro o acolhimento; as explicações vêm quando a pessoa pergunta.");
		t("orientador{|a}", TipoNpc.ORIENTADOR, "auxilio", "no Ministério do Auxílio", "do Auxílio", "auxilio", "TIB", Gesto.ATENDER, false, "tunica", "converso com quem precisa entender o que está vivendo",
				"Metade do meu serviço é escutar; a outra metade é não atrapalhar.");
		t("orientador{|a}", TipoNpc.ORIENTADOR, "praca", "na Praça", "da praça", "governadoria", "PT", Gesto.ATENDER, false, "camisa", "ajudo quem está perdido a achar o caminho", "Quase ninguém está tão perdido quanto pensa.");
		t("instrutor{|a}", TipoNpc.INSTRUTOR, "escola", "na Escola", "da escola", "esclarecimento", "I", Gesto.ENSINAR, false, "estudo", "dou aula para os que estão começando a estudar", "Aula boa termina com pergunta melhor que a do começo.");
		t("instrutor{|a}", TipoNpc.INSTRUTOR, "esclarecimento", "no Ministério do Esclarecimento", "do Esclarecimento", "esclarecimento", "IB", Gesto.ENSINAR, false, "estudo",
				"oriento grupos de estudo das obras de Kardec", "Peço sempre que confiram a página. Não quero que acreditem em mim: quero que estudem.");
		t("instrutor{|a}", TipoNpc.INSTRUTOR, "auditorio", "no Auditório", "do auditório", "esclarecimento", "I", Gesto.ENSINAR, false, "estudo", "preparo as palestras e respondo às dúvidas",
				"Preparo três folhas e falo uma. O resto do tempo é dos ouvintes.");
		t("instrutor{|a} de socorro", TipoNpc.INSTRUTOR, "regeneracao", "no Ministério da Regeneração", "da Regeneração", "regeneracao", "I", Gesto.ENSINAR, false, "saude",
				"preparo voluntários para o serviço com os que sofrem", "Ensino primeiro a ter calma. Boa vontade assustada precisa de socorro também.");
		t("monitor{|a} de estudo", TipoNpc.INSTRUTOR, "escola", "na Escola", "da escola", "esclarecimento", "T", Gesto.ENSINAR, false, "estudo", "ajudo os colegas que têm dificuldade com a leitura", "Explicar me obriga a entender.");
		t("mensageir{o|a}", TipoNpc.MENSAGEIRO, "comunicacao", "no Ministério da Comunicação", "da Comunicação", "comunicacao", "PT", Gesto.ANDAR, false, "camisa", "levo recados entre os Ministérios",
				"Recado se entrega inteiro: nem aumentado, nem pela metade.");
		t("mensageir{o|a}", TipoNpc.MENSAGEIRO, "torre_comunicacao", "na Torre de Comunicação", "da torre", "comunicacao", "TI", Gesto.ANDAR, false, "camisa", "recebo e distribuo os pedidos que chegam de fora",
				"Atrás de cada pedido há alguém esperando. Isso me tira a preguiça.");
		t("atendente da torre", TipoNpc.ARTIFICE, "torre_comunicacao", "na Torre de Comunicação", "da torre", "comunicacao", "PT", Gesto.ESCREVER, true, "trabalho", "anoto as mensagens da noite", "De madrugada chega pouca coisa, mas quase sempre é urgente.");
		t("bibliotecári{o|a}", TipoNpc.BIBLIOTECARIO, "biblioteca", "na Biblioteca", "da biblioteca", "esclarecimento", "TI", Gesto.LER, false, "estudo", "organizo as estantes e ajudo a escolher leituras",
				"Pergunto o que a pessoa está vivendo antes de indicar um livro.");
		t("auxiliar de biblioteca", TipoNpc.BIBLIOTECARIO, "biblioteca_atrio", "no átrio da Biblioteca", "da biblioteca", "esclarecimento", "PT", Gesto.LER, false, "estudo", "devolvo os livros ao lugar e anoto os empréstimos",
				"Livro fora do lugar é livro perdido.");
		t("copista", TipoNpc.BIBLIOTECARIO, "esclarecimento", "nos arquivos do Esclarecimento", "dos arquivos", "esclarecimento", "PT", Gesto.ESCREVER, false, "estudo", "copio e confiro anotações de estudo", "Copiar devagar é outro jeito de ler.");
		t("jardineir{o|a}", TipoNpc.JARDINEIRO, "bosque", "no Bosque das Águas", "do bosque", "uniao_divina", "PTI", Gesto.JARDIM, false, "trabalho", "cuido das árvores e das trilhas", "Árvore nova precisa de escora, mas a escora não pode apertar.");
		t("jardineir{o|a}", TipoNpc.JARDINEIRO, "praca", "na Praça", "dos jardins da praça", "governadoria", "PT", Gesto.JARDIM, false, "trabalho", "cuido dos canteiros da praça", "Troco as mudas aos poucos, para o jardim nunca ficar vazio.");
		t("jardineir{o|a}", TipoNpc.JARDINEIRO, "jardins_de_cura", "nos Jardins de Cura", "dos Jardins de Cura", "auxilio", "TIB", Gesto.JARDIM, false, "trabalho", "planto e colho com os convalescentes",
				"Dou uma muda a cada um. Cuidar de algo ajuda a se cuidar.");
		t("jardineir{o|a}", TipoNpc.JARDINEIRO, "residencias", "nos jardins das casas", "do bairro residencial", "regeneracao", "PT", Gesto.JARDIM, false, "trabalho", "ajudo as famílias com as suas flores", "Cada casa escolhe a sua flor. Aprendi muito sobre as pessoas assim.");
		t("zelador{|a} do lago", TipoNpc.JARDINEIRO, "lago", "na beira do lago", "do lago", "uniao_divina", "PT", Gesto.VARRER, false, "trabalho", "cuido das margens e recolho as folhas", "Água parada pede atenção de quem mora perto.");
		t("servidor{|a} das águas", TipoNpc.ARTIFICE, "uniao_divina", "no Ministério da União Divina", "da União Divina", "uniao_divina", "TIB", Gesto.ATENDER, false, "tunica", "acompanho o cuidado com a água da colônia",
				"A água passa por muitas mãos antes de chegar ao copo de quem está doente.");
		t("artífice", TipoNpc.ARTIFICE, "oficinas", "nas Oficinas", "das oficinas", "comunicacao", "PTI", Gesto.CONSERTAR, false, "trabalho", "conserto móveis e instrumentos", "Antes de trocar a peça, eu tento entender por que ela quebrou.");
		t("costureir{o|a}", TipoNpc.ARTIFICE, "oficinas", "nas Oficinas de costura", "da costura", "comunicacao", "PTB", Gesto.CONSERTAR, false, "vestido", "faço roupas para os recém-chegados", "Não bordo nome em nenhuma: roupa simples serve a qualquer um.");
		t("marceneir{o|a}", TipoNpc.ARTIFICE, "regeneracao", "na marcenaria da Regeneração", "da marcenaria", "regeneracao", "PT", Gesto.CONSERTAR, false, "trabalho", "faço camas e bancos para as enfermarias", "Lixo bem as quinas, pensando em quem anda no escuro.");
		t("auxiliar do aeróbus", TipoNpc.ARTIFICE, "estacao_aerobus", "na estação do aeróbus", "da estação", "governadoria", "PT", Gesto.CONSERTAR, false, "trabalho", "ajudo no embarque e confiro o carro", "Sempre tem alguém fazendo a primeira viagem. Eu reconheço pelo jeito de segurar no banco.");
		t("servente do caldo", TipoNpc.ARTIFICE, "auxilio", "na cozinha do Auxílio", "da cozinha", "auxilio", "PTB", Gesto.SERVIR, false, "trabalho", "preparo e sirvo o caldo dos convalescentes", "Sirvo primeiro quem não consegue se levantar.");
		t("auxiliar da Governadoria", TipoNpc.ADMINISTRADOR, "governadoria", "na Governadoria", "da Governadoria", "governadoria", "PTI", Gesto.ESCREVER, false, "camisa", "registro os pedidos de serviço",
				"Cada pedido tem um nome. Faço questão de escrever o nome inteiro.");
		t("auxiliar da Governadoria", TipoNpc.ADMINISTRADOR, "governadoria_salao", "no salão da Governadoria", "da Governadoria", "governadoria", "T", Gesto.ESCREVER, false, "camisa", "organizo as escalas de trabalho e de descanso",
				"Tem gente que é preciso mandar descansar.");
		t("regente do coro", TipoNpc.MORADOR, "elevacao", "no Ministério da Elevação", "da Elevação", "elevacao", "TI", Gesto.CANTAR, false, "vestido", "ensaio o coro da noite", "Quem canta mais alto nem sempre ajuda mais.");
		t("corista", TipoNpc.MORADOR, "campo_da_musica", "no Campo da Música", "do coro", "elevacao", "PT", Gesto.CANTAR, false, "vestido", "canto no coro e ajudo a cuidar dos instrumentos", "Desafinei meses. Ninguém riu, e por isso aprendi.");
		t("vigia do portão", TipoNpc.ORIENTADOR, "posto_norte", "no Posto do Portão Norte", "do Portão Norte", "governadoria", "T", Gesto.ATENDER, false, "camisa", "oriento quem entra e quem sai", "Pergunto pouco. O semblante conta quase tudo.");
		t("vigia do portão", TipoNpc.ORIENTADOR, "posto_sul", "no Posto do Portão Sul", "do Portão Sul", "governadoria", "T", Gesto.ATENDER, true, "camisa", "fico no posto durante a noite", "Quem chega de noite chega com mais medo. Deixo sempre uma luz acesa.");
		t("vigia do portão", TipoNpc.ORIENTADOR, "posto_leste", "no Posto do Portão Leste", "do Portão Leste", "governadoria", "TI", Gesto.ATENDER, false, "camisa", "oriento os visitantes de outras colônias", "Cada um conta um pedaço de lugar que eu não conheço.");
		t("vigia do portão", TipoNpc.ORIENTADOR, "posto_oeste", "no Posto do Portão Oeste", "do Portão Oeste", "governadoria", "T", Gesto.ATENDER, false, "camisa", "acompanho as equipes que voltam do socorro", "Voltam cansados e quietos. Tenho água pronta para eles.");
		t("varredor{|a}", TipoNpc.MORADOR, "praca", "nas ruas do centro", "da limpeza das ruas", "governadoria", "TB", Gesto.VARRER, false, "trabalho", "varro as ruas em volta da praça", "Rua limpa é um jeito de dizer bem-vindo.");
	}

	// ================================================================ Laços

	/**
	 * @param terra  vínculo que vem da Terra (exige épocas próximas)
	 * @param eu     como se fala da outra pessoa: "{L:meu|minha} irm{L:ão|ã}"
	 * @param como   frase sobre o vínculo
	 */
	public enum Relacao {
		IRMAOS(true, "{L:meu irmão|minha irmã}", List.of("Crescemos na mesma casa e só aqui conversamos de verdade.", "Brigamos por bobagem na Terra; aqui rimos disso.", "Quando cheguei, foi a primeira voz que reconheci.")),
		INFANCIA(true, "{L:meu amigo|minha amiga} de infância", List.of("Brincamos {2:juntos|juntas} na mesma rua, lá na Terra.", "Passamos anos sem notícia {2:um do outro|uma da outra} e nos reencontramos aqui.", "Me chama por um apelido que mais ninguém conhece.")),
		VIZINHOS(true, "{L:meu vizinho|minha vizinha} dos tempos da Terra", List.of("Na Terra mal nos cumprimentávamos. Que desperdício!", "Dividíamos o muro; aqui dividimos as tardes.", "Foi quem me emprestou açúcar por vinte anos.")),
		COLEGAS(false, "{L:meu|minha} colega de serviço", List.of("Trabalhamos lado a lado e {2:um cobre a distração do outro|uma cobre a distração da outra}.", "Quando {2:um cansa, o outro|uma cansa, a outra} percebe antes.", "Aprendi o serviço vendo aquelas mãos trabalharem.")),
		ESTUDO(false, "{L:meu companheiro|minha companheira} de estudo", List.of("Lemos a mesma página e quase nunca entendemos igual, e isso é ótimo.", "Estudamos {2:juntos|juntas} depois do trabalho.", "Discutimos muito e saímos sempre {2:amigos|amigas}.")),
		AMIGOS(false, "{L:um amigo|uma amiga} que fiz aqui", List.of("Chegamos sem conhecer ninguém e ficamos {2:amigos|amigas} na fila do caldo.", "Me ouviu num dia difícil, sem dar conselho nenhum.", "Caminhamos {2:juntos|juntas} quase toda tarde."));

		public final boolean terra;
		public final String eu;
		public final List<String> como;

		Relacao(boolean terra, String eu, List<String> como) {
			this.terra = terra;
			this.eu = eu;
			this.como = como;
		}
	}
}
