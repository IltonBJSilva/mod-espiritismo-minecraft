package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Quem se comunica na reunião: pessoas comuns, fictícias, com uma história curta em três momentos. Ninguém é vilão, e quem sai sem entender pode
 * voltar noutra reunião (como em Nos Domínios da Mediunidade, caps. 7, 10 e 23, o progresso vem de reunião em reunião).
 *
 * @param sensacao o que a pessoa médium percebe quando o Espírito se aproxima
 * @param volta primeira fala de quem retorna depois de ter se acalmado
 * @param historia uma linha para o fim da reunião
 */
public record Comunicante(String id, Tipo tipo, String quem, String visual, String sensacao, String volta, List<Turno> turnos, String aceita, String acalma, String fecha, String historia) {
	public enum Tipo {
		SOFREDOR, ARREPENDIDO, REVOLTADO, FAMILIAR
	}

	/** @param pontos 2 acolhe ou escuta bem, 1 ajuda um pouco, -1 apressa ou acusa */
	public record Resposta(String texto, int pontos, String reacao) {
	}

	public record Turno(String fala, List<Resposta> respostas) {
	}

	public static final Map<String, Comunicante> TODOS = new LinkedHashMap<>();

	private static Resposta r(String texto, int pontos, String reacao) {
		return new Resposta(texto, pontos, reacao);
	}

	private static Turno t(String fala, Resposta... r) {
		return new Turno(fala, List.of(r));
	}

	private static void c(String id, Tipo tipo, String quem, String visual, String sensacao, String volta, Turno a, Turno b, Turno c, String aceita, String acalma, String fecha, String historia) {
		TODOS.put(id, new Comunicante(id, tipo, quem, visual, sensacao, volta, List.of(a, b, c), aceita, acalma, fecha, historia));
	}

	static {
		c("vigia", Tipo.SOFREDOR, "Um vigia noturno", "morador_m_4", "Um cansaço que não é seu pesa nos ombros. Vem a ideia de um corredor comprido e de um molho de chaves.",
				"Sou eu, o da ronda. Voltei porque aqui alguém me respondeu.",
				t("Quem deixou a luz acesa? Ninguém me avisou de reunião. Eu cuido deste prédio, e faz tempo que ninguém me responde.",
						r("Boa noite. Que bom que você veio. Aqui dá para descansar um pouco.", 2, "Descansar? Faz tempo que ninguém me oferece isso."),
						r("Você já morreu. Aceite isso e siga o seu caminho.", -1, "Que brincadeira é essa? Eu estou aqui, falando!"),
						r("Você está fazendo a ronda há muito tempo? Conte para nós.", 2, "Uma noite que não acaba. Confiro as portas, e o dia não vem.")),
				t("O estranho é que passo pelas pessoas e ninguém vira o rosto. Nem uma xícara de café eu consigo segurar.",
						r("Vamos depressa, que há mais gente esperando.", -1, "Sempre a pressa. Então eu volto para a minha ronda."),
						r("Deve doer falar e ninguém ouvir. Nós estamos ouvindo.", 2, "Obrigado. Eu achava que tinha feito alguma coisa errada."),
						r("E antes disso, qual é a última coisa de que você se lembra?", 2, "De uma dor no peito, na escada. Depois, silêncio. E a ronda de novo.")),
				t("Se isto não é um sonho, então o que aconteceu comigo?",
						r("A vida continua, e você continua nela. Tem alguém aí do seu lado querendo ajudar. Consegue ver?", 2, "Tem, sim. É a minha irmã! Ela trouxe o meu casaco."),
						r("Não precisa entender tudo hoje. Quer fazer uma prece com a gente?", 1, "Quero. Eu rezava toda noite, antes do turno."),
						r("Isso está nos livros. Era só ter estudado.", -1, "Não entendi nada do que você disse.")),
				"Então o turno acabou. Entrego as chaves. Boa noite, e obrigado pela luz acesa.", "Vou me sentar um pouco e pensar nisso. Posso voltar outro dia?", "Tenho portas para conferir. Boa noite.",
				"Fazia a ronda sem saber que a noite de trabalho tinha terminado.");
		c("carta", Tipo.ARREPENDIDO, "Um irmão mais velho", "morador_m_6", "Um aperto na garganta, como quem engole uma palavra. Vem a ideia de um envelope fechado numa gaveta.",
				"Pensei muito no que você me disse. Hoje quero falar direito.",
				t("Eu não vim pedir nada. Só queria saber se uma carta que nunca foi enviada ainda serve para alguma coisa.",
						r("Serve para começar. O que ela dizia?", 2, "Pedia desculpa ao meu irmão. Eram três linhas, e levei vinte anos para escrever."),
						r("Se não enviou, a culpa é toda sua.", -1, "Eu sei de quem é a culpa. Não precisava me lembrar."),
						r("Você guardou isso por muito tempo. Fale no seu ritmo.", 2, "Foi por um pedaço de terra. Uma cerca. Imagine, uma cerca.")),
				t("Ele me visitou no hospital, e eu fingi que dormia. Tive vergonha. Agora ele já está velhinho.",
						r("Vergonha também mostra que você se importa com ele.", 2, "Eu me importo. Sempre me importei. Nunca disse."),
						r("Que feio, fingir que dormia.", -1, "Foi. Por isso eu não queria falar."),
						r("O que você diria se ele estivesse nesta mesa?", 2, "Que a cerca não valia uma tarde de pescaria com ele.")),
				t("Será que é tarde demais para mim?",
						r("Arrepender-se é o primeiro passo. Depois vem consertar, e para isso há tempo.", 2, "Consertar. Então ainda tenho o que fazer. Que alívio."),
						r("Isso só Deus sabe. O próximo, por favor.", -1, "Entendi. Desculpe o incômodo."),
						r("Vamos orar por você e por ele, juntos.", 1, "Os dois na mesma prece. Fazia tempo.")),
				"Vou ficar perto dele, com bons pensamentos. E, quando ele chegar, a carta eu entrego em mãos.", "Já consigo pensar nele sem abaixar a cabeça. Volto, se me deixarem.", "Fiz mal em vir. Guardem a carta para mim.",
				"Carregava um pedido de desculpas que nunca enviou.");
		c("economias", Tipo.SOFREDOR, "Uma guardadora de moedas", "morador_f_3", "Uma inquietação nas mãos, vontade de contar e recontar. Vem a ideia de uma lata enferrujada debaixo do assoalho.",
				"Contei as moedas outra vez. Sabe que elas ficaram mais leves?",
				t("Não digam alto! Tem uma lata debaixo do assoalho, e eu preciso vigiar. São as economias de uma vida.",
						r("Onde fica essa casa? Podemos ir buscar a lata.", -1, "Eu sabia! Todo mundo quer a minha lata!"),
						r("Ninguém aqui quer a sua lata. Queremos saber de você.", 2, "De mim? Ninguém nunca perguntou de mim. Só do dinheiro."),
						r("Deve cansar vigiar tanto tempo sem dormir.", 2, "Cansa. Se eu fecho os olhos, parece que vão levar tudo.")),
				t("Passei fome quando era menina. Jurei que nunca mais ia faltar. Guardei, guardei… e nunca usei nem um vintém.",
						r("Então foi medo, e não maldade. A menina que passou fome precisava de cuidado.", 2, "Ela só queria um prato de sopa. Só isso."),
						r("Quem guarda dinheiro é egoísta mesmo.", -1, "Você nunca passou fome para falar assim."),
						r("E hoje, você ainda sente fome?", 2, "Engraçado. Faz tempo que não. E eu nem tinha reparado.")),
				t("Se eu largar a lata, o que é que me sobra?",
						r("Sobra você. E sobra quem você amou e quem ainda pode ajudar.", 2, "Tinha uma vizinha que dividia o pão comigo. Olhe! Ela está na porta."),
						r("Sobra nada. O dinheiro nem existe mais.", -1, "Mentira! Eu ouço as moedas!"),
						r("Que tal deixar a lata só por esta noite?", 1, "Só esta noite. Pode ser. Vou tentar.")),
				"Pois podem ficar com as moedas. Eu vou jantar com a minha amiga.", "Vou deixar a lata no chão e sentar do lado. Já é alguma coisa.", "Vocês são simpáticos, mas eu preciso voltar para a minha lata.",
				"Vigiava uma lata de moedas por medo de passar fome outra vez.");
		c("gerente", Tipo.ARREPENDIDO, "Um antigo gerente", "morador_m_1", "O corpo quer se endireitar na cadeira, e a testa se franze. Por baixo da dureza, há muita solidão.",
				"Eu disse que não voltava. Pois é. Voltei.",
				t("Vamos direto ao assunto. Eu dirigi cem pessoas, e hoje ninguém obedece quando eu falo.",
						r("Aqui ninguém manda em ninguém. A conversa é entre iguais.", 2, "Entre iguais. Faz tempo que não me sento assim."),
						r("Pois aqui quem manda somos nós.", -1, "Ah, então é igual ao meu tempo. Bom dia e passar bem."),
						r("Dirigir tanta gente deve pesar. Como era?", 2, "Eu gritava. Funcionava. Pelo menos eu achava que funcionava.")),
				t("Outro dia ouvi uma das moças do escritório contar aos netos como eu era. Ela não tinha raiva. Tinha medo, até hoje.",
						r("Você merece que tenham medo de você.", -1, "Talvez mereça. Mas não é isso que eu vim buscar."),
						r("E o que você sentiu quando ouviu isso?", 2, "Vontade de pedir licença e recomeçar a frase. Todas as frases."),
						r("Perceber já é mudar. Antes você nem ouvia.", 2, "É verdade. Eu não ouvia. Eu esperava a minha vez de falar.")),
				t("Um pedido de desculpas daqui chega lá?",
						r("O pensamento chega. E o bem que você fizer agora também fala por você.", 2, "Então eu começo hoje. Tem serviço por aí para quem sabe organizar?"),
						r("Não chega. Devia ter pensado antes.", -1, "Entendi. A porta está fechada, então."),
						r("Vamos pensar com carinho nela, agora, com você.", 1, "O nome dela… eu nem sabia o nome dela. Vou descobrir.")),
				"Me puseram para ajudar na recepção, do lado de lá. Vou aprender cada nome.", "Preciso aprender a falar baixo. Volto quando souber.", "Perdi o meu tempo. E talvez o de vocês. Até.",
				"Mandou a vida inteira e descobriu que nunca tinha escutado.");
		c("mae", Tipo.SOFREDOR, "Uma mãe preocupada", "morador_f_5", "O coração dispara de leve, como quem ouve um choro no quarto ao lado. Vem a ideia de uma lancheira aberta.",
				"Eles estão bem! Eu queria contar a alguém, e lembrei de vocês.",
				t("Desculpem entrar assim. É que as crianças vão sair para a escola, e ninguém me ouve dizer que está frio.",
						r("Quanto cuidado! Conte: como são os seus filhos?", 2, "A mais velha faz de conta que é brava. O pequeno só dorme de meia."),
						r("Eles nem precisam mais de você.", -1, "Não diga isso! Não diga isso para uma mãe!"),
						r("Entre, fique à vontade. Você parece preocupada.", 2, "Faz tempo que ando de um quarto para o outro, sem parar.")),
				t("O pai deles tenta. Queima o arroz, mas tenta. Eu fico na porta da cozinha e choro, e aí a casa toda fica triste.",
						r("Talvez eles sintam você. E se, no lugar do choro, você levasse sossego?", 2, "Sossego. Cantar baixinho, como eu cantava. Isso eu sei fazer."),
						r("Está vendo? Você atrapalha a casa.", -1, "Eu não queria atrapalhar. Eu só queria estar lá."),
						r("Amor de mãe não acaba com a distância.", 2, "Não acaba mesmo. Nem diminui.")),
				t("Se eu sair de perto deles, eles vão me esquecer?",
						r("Não. Descansar um pouco é o jeito de poder voltar melhor para eles.", 2, "Voltar melhor. Então não é adeus. É até já."),
						r("Vão, e é o natural da vida.", -1, "Então eu não saio de lá nunca."),
						r("Vamos orar pelas crianças, e você ora com a gente.", 1, "Pelos três. O pai também precisa.")),
				"Tem uma senhora aqui dizendo que há visita marcada para quem descansa. Eu vou com ela.", "Vou cantar hoje à noite, bem baixinho. Depois eu volto e conto.", "Preciso ir. O pequeno pode acordar.",
				"Não conseguia descansar, com medo de deixar os filhos.");
		c("magoado", Tipo.REVOLTADO, "Alguém muito magoado", "morador_m_8", "Um calor sobe ao rosto, e vem vontade de levantar da mesa. No fundo da raiva há um cansaço enorme.",
				"Não vim brigar. Hoje, não.",
				t("Vou avisando: não caio em conversa mole. Estou de olho num homem que me passou para trás, e não vou largar.",
						r("Você tem direito de se sentir magoado. O que ele fez?", 2, "Éramos sócios. Ele ficou com a loja e com o meu nome sujo."),
						r("Largue esse homem agora mesmo, estou mandando!", -1, "Mandando? Quem é você para mandar em mim?"),
						r("Aqui ninguém vai pegar você à força. Só queremos entender.", 2, "Então são os primeiros. Todo mundo já chega me dando lição.")),
				t("Ele não dorme direito. Eu fico ali, lembrando a ele o que fez. É justo, não é?",
						r("E você? Tem conseguido dormir?", 2, "Eu? Não. Agora que você falou… faz anos que não."),
						r("O que você faz é horrível.", -1, "Horrível foi o que fizeram comigo!"),
						r("A dor foi de verdade. Mas ela está prendendo os dois na mesma loja.", 2, "Na mesma loja. É. Eu nunca saí de lá.")),
				t("E se eu soltar, quem é que paga a conta?",
						r("A vida ensina cada um. Você não precisa ser o cobrador para sempre.", 2, "Para sempre é muito tempo para carregar uma promissória."),
						r("Perdoar não é achar certo o que ele fez. É parar de carregar.", 2, "Parar de carregar. Isso eu posso tentar."),
						r("Se não perdoar, vai sofrer muito mais.", -1, "Ameaça eu já conheço. Não me assusta.")),
				"Quer saber? Fique ele com a loja. Eu quero é dormir. Tem um senhor aqui me oferecendo uma cama.", "Não prometo nada. Mas hoje eu não vou lá.", "Bonitas palavras. Só que eu ainda tenho uma conta para cobrar.",
				"Vigiava quem o enganou e não percebia que também estava preso.");
		c("avo", Tipo.FAMILIAR, "A avó de alguém da mesa", "morador_f_7", "Uma paz morna, com lembrança de cozinha e de bolo no forno. A vontade é de sorrir.",
				"Passei só para dar um beijo. Avó é assim: diz que já vai e fica mais um pouco.",
				t("Boa noite, minha gente. Não reparem, que eu falo pouco. Vim ver um neto que anda se achando sozinho.",
						r("Prove quem é: diga o número do seu documento.", -1, "Ih, meu bem, disso eu não lembrava nem quando usava."),
						r("Seja bem-vinda. A casa é sua, e nós estamos ouvindo.", 2, "Que gente educada. Assim dá gosto visitar."),
						r("O que a senhora gostaria de dizer a ele?", 2, "Que eu vi quando ele deu a blusa ao moço da calçada. Vi, sim.")),
				t("Ele guardou a minha receita de broa e acha que nunca dá certo. É que ele abre o forno antes da hora. Sempre foi apressado.",
						r("A senhora podia aproveitar e dizer os números da loteria?", -1, "Se eu soubesse, ainda assim não dizia. Trabalho faz bem ao menino."),
						r("Uma lembrança assim vale mais do que um nome completo.", 2, "Pois é. Carinho a gente reconhece pelo jeito."),
						r("Ele está emocionado. Vamos com calma.", 2, "Pode chorar, menino. Chorar de saudade também limpa a vista.")),
				t("Agora tenho de ir. Lá também tem serviço, sabiam? Cuido de uma turma de crianças.",
						r("Volte quando puder e quando for bom para todos. Vá em paz.", 2, "Volto em pensamento. É rapidinho, nem precisa de condução."),
						r("Espere! Ainda queremos fazer muitas perguntas!", -1, "Fica para outra vez, meus bens. Curiosidade demais cansa a moça que me empresta a voz."),
						r("Que visita boa. Vamos orar pela sua turma também.", 1, "Reze pelo arteiro da última carteira. Ele precisa mais.")),
				"Fiquem com Deus. E deixem a broa quieta no forno!", "Um beijo em cada um. Até qualquer hora.", "Já vou indo, que a pressa de vocês está maior que a minha.",
				"Veio dizer a um neto que ele não está sozinho.");
		c("amigo", Tipo.FAMILIAR, "Um companheiro da casa", "morador_m_7", "Um sono leve, como quem desperta de uma sesta comprida. Vem a ideia de cadeiras sendo arrumadas.",
				"Agora já sei onde estou! Hoje vim ajudar a arrumar as cadeiras.",
				t("Ué, já começou? Eu cheguei cedo para arrumar as cadeiras, como toda semana. Mas alguém arrumou antes de mim.",
						r("Você arrumou estas cadeiras por muitos anos. Sentimos a sua falta.", 2, "A minha falta? Então eu andei fora. Bem que eu estranhei."),
						r("Aqui já temos quem arrume. Pode deixar.", -1, "Ah. Então não precisam mais de mim."),
						r("Sente-se com a gente. Como você está se sentindo?", 2, "Meio zonzo. Como quem acorda no domingo sem saber que dia é.")),
				t("Eu lembro do quarto claro, da família em volta, de uma prece. Depois dormi. Agora escuto vocês, mas parece de longe.",
						r("Isso passa aos poucos. Não se assuste e não tenha pressa.", 2, "Você fala igual ao que eu dizia aos que chegavam. Que coisa boa de ouvir."),
						r("Preste atenção! Estudou tanto e não percebeu?", -1, "Pois é. Saber de livro é uma coisa. Ver é outra."),
						r("Aquela prece era nossa também. Estávamos com você.", 2, "Eu senti. Foi como uma mão no ombro.")),
				t("Então eu fiz a viagem. E agora, o que é que eu faço?",
						r("Agora descanse. Quem cuidou tanto também pode ser cuidado.", 2, "Ser cuidado. Vou ter de aprender. Nunca fui bom nisso."),
						r("Agora trabalhe, que o serviço não espera.", -1, "Calma, que as pernas ainda não firmaram."),
						r("Tem alguém conhecido por aí?", 2, "Tem! A turma antiga, todinha. E guardaram uma cadeira para mim.")),
				"Até logo, então. A cadeira de vocês eu deixo arrumada, mas não tenham pressa.", "Vou dormir mais um pouco. Foi bom ouvir a voz de vocês.", "Estou confuso. Deixem-me quieto um pouco.",
				"Acordava devagar depois da passagem e ainda queria arrumar as cadeiras.");
	}
}
