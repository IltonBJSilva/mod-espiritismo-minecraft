package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import java.util.List;
import java.util.ArrayList;

/**
 * O que os moradores ensinam. PARÁFRASES originais do jogo (nunca citações), com a referência conferida nas notas de
 * leitura do projeto (docs/leituras_kardec K1, K3, K4 e docs/leituras_andre_luiz 01).
 * <ul>
 * <li>{@code simples}: como diz quem está aprendendo ou quem serve;</li>
 * <li>{@code explica}: como explica um instrutor;</li>
 * <li>{@code breve}: a frase curta de um benfeitor (vazio = ele não usa este tema).</li>
 * </ul>
 */
public final class Ensinos {
	private Ensinos() {
	}

	/** @param obra id da obra no catálogo da biblioteca (para reagir ao que o jogador leu) */
	public record Ensino(String id, String obra, String ref, String simples, String explica, String breve) {
	}

	public static final List<Ensino> TODOS = new ArrayList<>();

	private static final String LE = "o_livro_dos_espiritos", ESE = "o_evangelho_segundo_o_espiritismo", CI = "o_ceu_e_o_inferno", NL = "nosso_lar";

	private static void e(String id, String obra, String onde, String simples, String explica, String breve) {
		String livro = switch (obra) {
			case LE -> "O Livro dos Espíritos";
			case ESE -> "O Evangelho segundo o Espiritismo";
			case CI -> "O Céu e o Inferno";
			default -> "Nosso Lar, de André Luiz";
		};
		TODOS.add(new Ensino(id, obra, livro + ", " + onde, simples, explica, breve));
	}

	static {
		// ---------------------------------------------------------------- Passagem e perturbação
		e("perturbacao", LE, "q. 163 a 165", "Depois da morte a gente fica um tempo sem entender direito, e isso acontece com todos, uns mais, outros menos.",
				"A alma não toma consciência de si no mesmo instante. Há uma perturbação, de grau e duração variáveis; conhecer o assunto ajuda, mas o bem praticado e a consciência tranquila ajudam mais.",
				"Todos acordam. Cada um na sua hora.");
		e("lacos", LE, "q. 155", "Ninguém é arrancado do corpo: os laços vão se soltando.",
				"Os laços se desatam, não se quebram. O tempo varia de pessoa para pessoa, e o apego à matéria costuma torná-lo mais longo.", "O que é nó se desfaz com calma.");
		e("bagagem", LE, "q. 150", "Da Terra a gente só traz a lembrança e a vontade de ir para um lugar melhor.",
				"Nada de material nos acompanha. Fica a lembrança, doce ou amarga conforme o uso que fizemos da vida, e o desejo de um mundo melhor.", "As mãos chegam vazias. O coração, não.");
		e("recepcao", LE, "q. 160 e 289", "Quem gostava da gente costuma vir receber e ajudar na chegada.",
				"É comum que os Espíritos que nos conheceram venham ao nosso encontro e nos ajudem no desprendimento. A chegada não é solitária como tanta gente teme.", "Alguém já esperava por você.");
		e("despertar", CI, "2ª parte, cap. I", "Dizem que é como acordar de um sono muito pesado.",
				"Kardec compara a passagem ao despertar de um sono profundo: ideias confusas, visão como através de névoa, memória que volta aos poucos. Compreender a vida futura abrevia esse estado.", "Névoa também passa.");
		e("ainda_vivo", CI, "2ª parte, cap. I, item 12", "Quem parte de repente às vezes custa a acreditar que partiu.",
				"Na morte repentina, o Espírito pode julgar-se ainda na vida de antes e tomar o corpo fluídico pelo material, até entender a mudança. Por isso, aqui, ninguém corrige ninguém aos gritos.", "");
		e("fome_frio", LE, "q. 253 a 257", "O frio e o cansaço que sentimos no começo são mais lembrança do que corpo.",
				"Fome, frio e fadiga, como o corpo os conhece, já não existem para o Espírito. O que se sente é impressão moral ou reminiscência, e nem por isso deixa de merecer cuidado.", "");
		e("nao_lugar", LE, "q. 1012", "Kardec diz que céu e inferno não são lugares com cerca em volta: são jeitos de estar.",
				"Não há lugar circunscrito para penas e gozos: cada Espírito traz em si a própria felicidade ou infelicidade. A descrição de colônias como esta vem de obras mediúnicas posteriores, e convém não misturar as fontes.",
				"O céu começa em como se olha.");
		// ---------------------------------------------------------------- Saudade e afetos
		e("luto", LE, "q. 934 a 936", "Sentir falta é justo; o desespero é que machuca os dois lados.",
				"A dor da separação é legítima. Mas a dor sem consolo também aflige quem partiu; lembrar com carinho e fazer o bem em nome da pessoa ajuda aos dois.", "Saudade pode ser prece.");
		e("familia", ESE, "cap. IV, item 18", "A reencarnação não separa quem se ama: é como viagem de ida e volta.",
				"Os laços de família não se perdem com as novas existências; fortalecem-se. Os Espíritos afins se reencontram como amigos que voltam de uma viagem.", "Quem se ama não se perde.");
		e("dois_mundos", CI, "1ª parte, cap. II, item 10", "Os que partiram continuam por perto mais do que a gente imaginava.",
				"A alma guarda a forma e a individualidade, e os que partiram continuam em relação conosco: os dois mundos se assistem um ao outro.", "Perto é uma questão de afeto.");
		e("sono", LE, "q. 401 a 414", "Enquanto o corpo dorme, a pessoa pode visitar quem ama.",
				"No sono os laços afrouxam e o Espírito não fica inativo: pode encontrar amigos, aprender, trabalhar. Ao acordar, sobra uma lembrança misturada, que não deve virar tabela de adivinhação.", "");
		e("parentela", ESE, "cap. XIV, item 8", "Família de sangue e família do coração nem sempre são a mesma.",
				"A parentela do corpo e a do Espírito nem sempre coincidem. Há quem encontre fora de casa os irmãos de longa data, e quem receba em casa alguém com quem precisa aprender a se entender.", "");
		// ---------------------------------------------------------------- Progresso
		e("simples_ignorantes", LE, "q. 115", "Todo mundo começou igual, sem saber nada. Ninguém foi feito melhor que ninguém.",
				"Todos os Espíritos foram criados simples e ignorantes, com a mesma aptidão para progredir. A diferença entre nós é de caminhada, nunca de origem.", "Partimos todos do mesmo ponto.");
		e("nao_retrograda", LE, "q. 118", "A gente pode demorar, mas não anda para trás.",
				"O Espírito pode ficar estacionário por algum tempo, mas não retrograda. O que aprendeu de verdade continua com ele.", "Parar não é voltar.");
		e("escala", LE, "q. 96 a 100", "Os livros falam em ordens de Espíritos, mas só para estudar; não é medalha.",
				"Kardec descreve três ordens de Espíritos e avisa que não há número absoluto de graus: a divisão serve ao estudo. Usá-la para medir o vizinho é não ter entendido a página.", "Não pergunte o degrau. Estenda a mão.");
		e("ignorancia_mal", LE, "q. 120", "Todos passam pela ignorância, mas nem todos precisam passar pelo mal.",
				"Todos os Espíritos passam pela ignorância; pelo mal, não necessariamente. Não saber é ponto de partida, não é culpa.", "");
		e("penas_temporarias", LE, "q. 1004 a 1009", "Nenhum sofrimento é para sempre.",
				"A duração do sofrimento depende da melhora de quem sofre. Não há condenação eterna: a porta do recomeço não é trancada por fora.", "Nenhuma noite é eterna.");
		e("felicidade_ativa", CI, "1ª parte, cap. III, item 12", "Felicidade aqui não é ficar parado olhando: é ter o que fazer de bom.",
				"A felicidade dos bons Espíritos não é a contemplação ociosa, mas a atividade útil. Há tarefa para todas as aptidões.", "Servir descansa.");
		e("hospital", CI, "1ª parte, cap. VII, código, 30", "Quem sofre deste lado parece mais doente de hospital do que preso.",
				"O sofrimento funciona como remédio, não como vingança: os Espíritos que sofrem lembram doentes em tratamento, não prisioneiros.", "Doente se cuida. Não se acusa.");
		e("orgulho_titulo", LE, "q. 275 a 277", "Título da Terra não abre porta nenhuma aqui.",
				"O poder e a consideração da Terra não dão superioridade no mundo dos Espíritos. Um general pode encontrar acima de si o soldado que comandava, se este foi melhor.", "");
		e("transitorios", LE, "q. 234 a 236", "Há mundos que servem de pouso, como ilha para ave cansada.",
				"Existem mundos transitórios, onde os Espíritos podem repousar por um tempo e de onde partem livremente, como aves de passagem numa ilha.", "");
		e("vida_errante", LE, "q. 223 a 230", "Entre uma vida e outra o tempo muda de pessoa para pessoa, e dá para aprender muito nele.",
				"O intervalo entre as encarnações vai de horas a séculos e nunca é perpétuo. Nele também se estuda e se progride.", "");
		// ---------------------------------------------------------------- Trabalho
		e("trabalho_lei", LE, "q. 674 e 675", "Trabalho não é só o que cansa o braço: toda ocupação útil conta.",
				"O trabalho é lei da natureza, e por trabalho se entende toda ocupação útil, também a do pensamento.", "O bem também se varre.");
		e("repouso", LE, "q. 682", "Descansar também é lei. Eu esqueço, mas é.",
				"O repouso é lei da natureza, como o trabalho: refaz as forças. Quem nunca para acaba servindo mal.", "Descanse. O bem continua.");
		e("ocupacoes", LE, "q. 558 e 559", "Na vida espiritual todo mundo tem o que fazer, do mais simples ao mais sábio.",
				"Todos os Espíritos têm ocupações, dos mais simples aos mais adiantados. Não há serviço que humilhe nem cargo que dispense.", "Toda tarefa é grande o bastante.");
		e("lavrador", LE, "q. 573", "Quem planta tem missão, igual a quem governa.",
				"A missão não é privilégio de quem aparece: aquele que lavra a terra cumpre a sua, como aquele que governa ou instrui.", "");
		e("aptidoes", LE, "q. 804", "O que um não sabe, outro sabe; por isso ninguém dá conta sozinho.",
				"As aptidões são diversas para que cada um concorra com a sua parte: o que um não faz, outro faz, e assim todos se tornam úteis uns aos outros.", "Faltaria algo sem você.");
		e("servir_antes", NL, "cap. 25", "No livro, André Luiz queria visitar tudo; ensinaram a ele que se aprende é servindo.",
				"O relato mostra que a curiosidade abre pouco: é entrando no serviço, mesmo o mais simples, que se conhece um lugar de verdade.", "");
		e("bonus_hora", NL, "cap. 22", "A hora de serviço vale o mesmo para quem varre e para quem dirige.",
				"O bônus-hora registra o serviço prestado, sem distinção de cargo. É uma ficha de serviço com valor de compra; mais importante é o bem que se faz com ela.", "");
		e("maior_serve", ESE, "cap. VII, item 4", "O maior é quem serve. Quem me ensinou isso estava com um pano de chão na mão.",
				"No Evangelho, a grandeza não está em ser servido, mas em servir. É uma medida que desarruma todas as outras.", "Quem serve não olha de cima.");
		// ---------------------------------------------------------------- Caridade
		e("caridade", LE, "q. 886", "Caridade não é só dar coisas: é ser bom, compreender e perdoar.",
				"A caridade, como Jesus a entendia, reúne benevolência para com todos, indulgência para as imperfeições dos outros e perdão das ofensas.", "Bondade, indulgência, perdão. Basta para uma vida.");
		e("discreta", LE, "q. 888", "Ajudar sem humilhar é a parte difícil.",
				"A caridade verdadeira vai ao encontro de quem precisa sem esperar o pedido, sem humilhar e sem ostentação. O modo de dar vale tanto quanto o que se dá.", "O bem não precisa de plateia.");
		e("obolo", ESE, "cap. XIII, itens 5 e 6", "Vale o esforço de quem dá, não o tamanho do que deu.",
				"A moeda da viúva pobre pesa mais que a sobra do rico, porque o valor está no esforço. E pode-se dar também tempo, trabalho e consolo.", "Pouco, dado inteiro, é muito.");
		e("calar", ESE, "cap. XIII, item 9", "Às vezes caridade é ficar quieto e deixar passar.",
				"Há uma caridade moral que não custa dinheiro e custa muito: tolerar, saber calar, não dar ouvidos à zombaria.", "Há silêncios que abraçam.");
		e("balsamo", ESE, "cap. V, item 27", "Ninguém deve olhar o outro sofrer e dizer que é merecido. A gente ajuda e pronto.",
				"Diante da dor alheia não nos cabe dizer que é a justiça de Deus e passar adiante. Cabe-nos ser o bálsamo.", "Não pergunte por que dói. Fique perto.");
		e("samaritano", ESE, "cap. XV, itens 2 e 3", "O que socorreu na estrada foi justo aquele de quem ninguém esperava.",
				"Na parábola, quem cumpre a lei de amor é o samaritano: viu o ferido, parou e cuidou. A pergunta do capítulo não é em que cada um crê, mas o que faz por quem encontra caído.", "");
		e("omissao", LE, "q. 642", "Não fazer o mal é só metade; falta fazer o bem que dá.",
				"Não basta evitar o mal: é preciso fazer o bem no limite das próprias forças, porque também respondemos pelo mal que resulta do bem que deixamos de fazer.", "");
		e("so_o_bem", LE, "q. 982", "Não é preciso ser espírita para ser feliz deste lado: é preciso ter feito o bem.",
				"Ninguém precisa professar o Espiritismo para ter um futuro feliz. O que o assegura é o bem, qualquer que seja o caminho que levou a ele.", "Aqui ninguém pergunta o rótulo.");
		// ---------------------------------------------------------------- Prece
		e("prece_intencao", LE, "q. 658", "Prece não precisa de palavra bonita; precisa ser de verdade.",
				"A prece vale pela intenção de quem a faz, não pela extensão nem pela fórmula. O coração conta mais que os lábios.", "Poucas palavras. Inteiras.");
		e("prece_forca", LE, "q. 663", "Orar não apaga o problema, mas a gente volta para ele com mais força.",
				"A prece não retira as provas da nossa vida. Ela nos traz força e boas ideias para atravessá-las com coragem.", "Peça força. O resto se caminha.");
		e("prece_recebe", ESE, "cap. XXVII, item 7", "Nem sempre vem o que a gente pediu; coragem e paciência sempre vêm.",
				"Não basta pedir para obter. Mas a quem pede com confiança não faltam coragem, paciência e a ideia que ajuda a sair da dificuldade pelo próprio esforço.", "");
		e("prece_uniao", ESE, "cap. XXVII, item 15", "Dois ou três unidos de coração valem mais que uma multidão distraída.",
				"O poder da prece em comum está na união dos sentimentos, não no número. Não depende de palavras, de lugar nem de hora marcada.", "");
		e("prece_segredo", ESE, "cap. XXVII, itens 1 a 4", "Antes de orar, é bom ver se a gente tem mágoa guardada.",
				"O Evangelho aconselha orar em segredo, sem exibição, sem multiplicar palavras, e perdoar antes de pedir.", "");
		// ---------------------------------------------------------------- Perdão
		e("reparar", LE, "q. 999 e 1000", "Arrepender ajuda, mas falta consertar o que dá para consertar.",
				"O arrependimento é o começo; só o bem repara o mal. Quem prejudicou alguém repara fazendo o bem, não apenas lamentando.", "Recomece por quem você feriu.");
		e("tres_passos", CI, "1ª parte, cap. VII, código, 16 e 17", "Reconhecer, atravessar as consequências e reparar: são três passos, não um.",
				"Arrependimento, expiação e reparação são as três condições. Reparar é fazer o bem a quem se fez mal; quando isso já não é possível, praticar a virtude contrária à falta.", "");
		e("perdao_coracao", ESE, "cap. X, itens 4 e 15", "Perdão de boca é fácil; o do coração leva mais tempo.",
				"Há o perdão dos lábios e o do coração. O segundo não humilha quem o recebe. E convém examinar se não fomos nós que ofendemos primeiro.", "Perdoar é soltar.");
		e("inimigos", ESE, "cap. XII, item 3", "Amar inimigo não é sentir o que se sente por amigo: é não guardar ódio.",
				"Amar os inimigos não é ter por eles a mesma ternura ou a mesma confiança. É não lhes guardar ódio, não desejar vingança e socorrê-los se precisarem. Isso não impede ninguém de se proteger.", "");
		e("argueiro", ESE, "cap. X, itens 9 e 10", "Eu via o cisco no olho dos outros e tropeçava na minha própria trave.",
				"A passagem do argueiro e da trave pede que nos julguemos antes de julgar. Costumo dizer aos alunos: comecem pelo espelho.", "");
		e("colera", ESE, "cap. IX, itens 9 e 10", "Raiva faz mal primeiro a quem sente.",
				"A cólera nasce do orgulho ferido, e prejudica antes de tudo quem a sente. O temperamento não serve de desculpa.", "");
		// ---------------------------------------------------------------- Escolha, influência, encarnação
		e("encarnacao", LE, "q. 132", "A gente encarna para crescer e para ajudar na obra toda.",
				"A encarnação tem por fim levar o Espírito à perfeição; para uns é expiação, para outros missão. E dá a cada um a sua parte na obra da criação.", "Viver é participar.");
		e("provas", LE, "q. 258 e 259", "Antes de voltar, a gente escolhe o tipo de prova, mas não cada detalhe.",
				"O Espírito escolhe o gênero de provas que quer enfrentar, não cada pormenor da existência.", "");
		e("esquecimento", LE, "q. 392 a 399", "Esquecer as vidas passadas ajuda a recomeçar sem vergonha e sem orgulho.",
				"O esquecimento do passado evita humilhações, orgulho e embaraços entre as pessoas. Ficam a intuição, as tendências e a voz da consciência.", "Recomeçar pede mãos livres.");
		e("influencia", LE, "q. 459 e 872", "Os Espíritos dão ideias, boas e más; quem escolhe é a gente.",
				"Os Espíritos influem em nossos pensamentos mais do que supomos, mas a decisão continua nossa. Não há fatalidade nos atos da vida moral.", "A escolha é sua. Sempre foi.");
		e("protetor", LE, "q. 489 a 495", "Cada pessoa tem um amigo espiritual que aconselha e não obriga.",
				"Há sempre um Espírito protetor que acompanha, aconselha e respeita a liberdade. Pode afastar-se quando os conselhos são rejeitados, e volta logo que é chamado.", "Chame. Quem ama escuta.");
		e("paixoes", LE, "q. 908", "Paixão é como cavalo: ajuda se a gente segura a rédea.",
				"As paixões são úteis enquanto as governamos, como um cavalo bem conduzido; tornam-se perigosas quando nos governam.", "");
		// ---------------------------------------------------------------- Consciência e estudo
		e("consciencia", LE, "q. 621", "A lei de Deus está escrita na consciência da gente.",
				"À pergunta sobre onde está escrita a lei de Deus, o livro responde: na consciência. O estudo ajuda a ler melhor o que já está lá.", "Escute-se. Com honestidade.");
		e("jesus", LE, "q. 625", "Jesus é o modelo. Eu ainda estou na primeira lição.",
				"Kardec pergunta qual o modelo mais perfeito oferecido ao homem para lhe servir de guia. A resposta é breve: Jesus.", "Há um modelo. Olhe para ele.");
		e("exame", LE, "q. 919", "No fim do dia eu me pergunto se alguém tem motivo de queixa contra mim.",
				"O livro aconselha um exame ao fim do dia: faltei a algum dever? alguém tem queixa de mim? A mensagem que ensina esse hábito é atribuída a Santo Agostinho.", "Antes de dormir, pergunte-se.");
		e("homem_bem", ESE, "cap. XVII, itens 3 e 4", "Espírita de verdade se conhece pelo esforço de melhorar, não por ser perfeito.",
				"Depois do retrato do homem de bem vem um critério simples: reconhece-se o verdadeiro espírita pela transformação moral e pelo esforço, não pela perfeição nem pelos fenômenos.", "O esforço conta. Eu também me esforço.");
		e("corpo_espirito", ESE, "cap. XVII, item 11", "Cuidar do corpo também é dever de quem cuida da alma.",
				"Corpo e Espírito dependem um do outro. Cuidar do corpo, e procurar o médico quando é preciso, também é dever de quem cuida da alma.", "");
		e("fe_razao", ESE, "cap. XIX, itens 6 e 7", "Fé boa é a que aceita pergunta.",
				"A fé que não examina leva ao fanatismo. Fé e razão andam juntas. Por isso não me incomodo com as suas dúvidas.", "Duvide com bondade. É caminho.");
		e("ciencia", ESE, "cap. I, item 8", "Ciência e religião não precisam brigar.",
				"Ciência e religião se completam: uma estuda as leis do mundo material, a outra as do mundo moral.", "");
		e("montanha", ESE, "cap. II, item 5", "Do alto do morro a cidade parece pequena, e o problema também.",
				"A certeza da vida futura muda o ponto de vista: quem sobe a montanha vê pequenas as coisas que, lá de baixo, pareciam enormes.", "Suba um pouco. Olhe de novo.");
		e("moradas", ESE, "cap. III, item 2", "As muitas moradas são os mundos, e também o jeito como cada um está por dentro.",
				"As moradas são os mundos. A expressão pode referir-se também ao estado feliz ou infeliz do Espírito, que não ocupa lugar marcado.", "");
		e("ultima_hora", ESE, "cap. XX, itens 1 a 3", "Quem chegou tarde e veio com vontade recebe igual.",
				"Na parábola dos trabalhadores da última hora, quem chega no fim do dia recebe o mesmo salário, se estava disposto e à espera de serviço.", "Ainda é hora.");
		e("so_levamos", ESE, "cap. XVI, item 9", "Só é nosso de verdade o que a gente leva: o que aprendeu e o que virou por dentro.",
				"A verdadeira propriedade é o que podemos levar deste mundo: os conhecimentos e as qualidades morais.", "");
		// ---------------------------------------------------------------- A colônia no livro
		e("seis_ministerios", NL, "cap. 8", "São seis Ministérios, e a Governadoria fica no meio.",
				"A colônia se organiza em seis Ministérios: Regeneração, Auxílio, Comunicação, Esclarecimento, Elevação e União Divina, cada um com doze Ministros. É a descrição do livro; não a tome por ensino de Kardec.", "");
		e("queixa", NL, "cap. 6", "Me ensinaram que ficar só se queixando atrasa a melhora.",
				"No relato, André Luiz aprende que a queixa constante atrasa a cura. Não é proibido sofrer nem contar a dor: é não fazer morada nela.", "");
		e("descanso_colonia", NL, "cap. 11", "Aqui o descanso também é levado a sério.",
				"O livro mostra uma cidade em que trabalho e descanso têm lugar certo. A lei do descanso é respeitada.", "");
		e("musica", NL, "cap. 45", "No Campo da Música cada um acha uma canção que serve para o seu dia.",
				"O livro descreve um parque dedicado à música, no setor da Elevação, com música popular nas pontas e a mais elevada no centro.", "");
		e("prece_tarde", NL, "cap. 3", "Quando a tarde cai, a cidade inteira ora junta.",
				"Ao entardecer, segundo o relato, toda a colônia acompanha a prece do Governador. Quem está cansado apenas fica em silêncio.", "");
		e("rio_azul", NL, "cap. 10", "A água daqui passa pelo Bosque antes de chegar às casas, e tem gente que cuida dela.",
				"O Rio Azul passa pelo Bosque das Águas e abastece a cidade. O cuidado com a água é confiado à União Divina, e o Auxílio a prepara para os doentes.", "");
	}

	public static List<Ensino> comBreve() {
		return TODOS.stream().filter(e -> !e.breve().isEmpty()).toList();
	}
}
