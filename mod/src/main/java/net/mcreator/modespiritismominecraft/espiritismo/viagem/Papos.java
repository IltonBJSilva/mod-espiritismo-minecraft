package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import net.minecraft.util.RandomSource;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;

import java.util.List;

/** Conversas com quem senta ao lado no ônibus. Puxar assunto ou ficar em silêncio dá no mesmo: ninguém é cobrado por isso. */
public final class Papos {
	/** O que a pessoa diz e o que dá para responder; sem respostas, a conversa acaba ali. */
	public record Fala(String texto, List<Resposta> respostas) {
	}

	public record Resposta(String texto, Fala depois) {
	}

	private Papos() {
	}

	private static Fala f(String t, Resposta... r) {
		return new Fala(t, List.of(r));
	}

	private static Resposta r(String t, Fala f) {
		return new Resposta(t, f);
	}

	private static Resposta r(String t, String fim) {
		return new Resposta(t, f(fim));
	}

	/** Uma conversa com {@code p}, a caminho de {@code destino}; a mesma {@code sorte} dá sempre a mesma. */
	public static Fala com(Pessoa p, String destino, int sorte) {
		boolean m = p.mulher();
		return switch (RandomSource.create(sorte * 31L).nextInt(10)) {
			case 0 -> f("Posso ficar com o lado da janela? Não. Brincadeira, já estou aqui. É a sua primeira vez em " + destino + "?", //
					r("É a primeira, sim.", f("Então repare na chegada. A cidade aparece aos poucos, e cada pessoa guarda um pedaço diferente.", //
							r("Qual foi o seu pedaço?", "O cheiro de pão, de manhã cedo. Até hoje, quando sinto, estou chegando."), //
							r("Vou prestar atenção.", "Depois me conta qual foi o seu. Se a gente se encontrar de novo."))), //
					r("Já conheço o caminho.", "Ah, então você sabe: a melhor parte é depois da curva grande."), //
					r("Prefiro descansar um pouco.", "Claro. Eu aviso quando a cidade aparecer."));
			case 1 -> f("Vou ver minha irmã. Faz seis anos que não nos falamos. Escrevi a primeira carta na semana passada.", //
					r("O que fez você escrever?", f("Nada grande. Fui contar uma piada e lembrei que só ela ia rir. Orgulho ocupa muito lugar na mala.", //
							r("Tomara que ela ria hoje.", "Se rir, eu nem começo o discurso que ensaiei."), //
							r("E se ela não quiser conversar?", "Eu respeito e volto. Mas ela vai saber que eu vim, e isso já é outra história."))), //
					r("Cada família tem o seu tempo.", "Tem, sim. O nosso demorou seis anos e um ônibus."), //
					r("(Ouvir em silêncio)", "Obrigad" + (m ? "a" : "o") + " por ouvir. Falar em voz alta já desamarrou alguma coisa."));
			case 2 -> f("Trouxe bolo demais. Minha mãe acha que a viagem dura três dias. Aceita um pedaço?", //
					r("Aceito! Que gentileza.", f("De fubá, com erva-doce. A receita não é segredo: segredo é a paciência.", //
							r("Está uma delícia.", "Vou contar para ela. Ela vai fingir que não liga e fazer outro amanhã."), //
							r("Ela cozinha para muita gente?", "Para quem aparecer. Lá em casa a mesa sempre teve um lugar sobrando de propósito."))), //
					r("Agora não, mas que cheiro bom.", "Então fica o convite. Bolo não guarda mágoa."), //
					r("Ofereça para a criança ali da frente.", "Boa ideia! Olha só o sorriso. Valeu a viagem do bolo."));
			case 3 -> f("Começo num trabalho novo amanhã. Dormi pouco. E se eu não der conta?", //
					r("Ninguém dá conta de tudo no primeiro dia.", f("Verdade. No meu primeiro emprego eu regava uma planta de plástico. Durante um mês.", //
							r("(Rir junto)", "Pronto. Se amanhã der errado, pelo menos não vai ser a planta."), //
							r("E alguém avisou?", "Avisou, com todo o carinho. É por isso que eu fiquei três anos lá."))), //
					r("O que você sabe fazer bem?", "Escutar. Pensando bem, já é um bom começo em qualquer lugar."), //
					r("Também fico assim antes de coisa nova.", "Que alívio. A gente acha que é só com a gente."));
			case 4 -> f("Você viu aquela casinha de telhado vermelho? Toda viagem eu invento quem mora lá.", //
					r("E quem mora hoje?", f("Hoje, alguém que conserta relógios e sempre chega atrasado. E um cachorro pontual.", //
							r("O cachorro se chama Minuto.", "Minuto! Perfeito. Vai entrar para a história oficial."), //
							r("E eles são felizes?", "São. Eu nunca consegui inventar o contrário."))), //
					r("Eu só vi as vacas.", "As vacas são importantes também. Uma delas sempre me encara."), //
					r("Você viaja muito?", "Toda semana. Se não fosse a casinha, seria só estrada."));
			case 5 -> f("Meu pai está internado. Está melhorando, graças ao cuidado de muita gente. Levo o radinho dele.", //
					r("Ele gosta de música?", f("De moda antiga. Canta tudo errado e com muita convicção.", //
							r("Cante com ele.", "Eu vou cantar. Errado também, para ele não se sentir só."), //
							r("Que ele se recupere logo.", "Tomara. Vou dizer que um passageiro do ônibus mandou lembranças."))), //
					r("E você, como está?", "Sabe que ninguém tinha perguntado? Com cansaço. E com esperança."), //
					r("(Fazer companhia em silêncio)", "Companhia também é remédio. Obrigad" + (m ? "a" : "o") + "."));
			case 6 -> f(p.oficio().dia + " E você, faz o quê da vida?", //
					r("Ando por aí, aprendendo.", f("Bonito. Eu só descobri depois dos trinta que dava para aprender andando.", //
							r("Nunca é tarde.", "É o que eu digo quando perco o ônibus."), //
							r("E o que você ainda quer aprender?", "Quero " + p.sonho() + ". Pronto, falei. Agora tenho que ir atrás."))), //
					r("Ajudo onde precisam.", "Então a gente é do mesmo ramo, só muda a ferramenta."), //
					r("Ainda estou descobrindo.", "Sem pressa. A estrada também não sabe a cidade inteira de uma vez."));
			case 7 -> f("Se eu pudesse escolher, passava a tarde assim: janela, estrada e " + p.gosto() + ".", //
					r("Parece uma boa tarde.", f("É das boas. O difícil é lembrar disso na segunda-feira.", //
							r("Anote num papel.", "Já anotei. Está na geladeira, embaixo da conta de luz."), //
							r("Eu também esqueço.", "Então combinamos: quem lembrar primeiro avisa o outro."))), //
					r("Eu escolheria outra coisa.", "Ainda bem! Se todo mundo gostasse do mesmo, não ia caber."), //
					r("(Olhar a paisagem)", "Isso. Sem pressa nenhuma."));
			case 8 -> f("Minha avó dizia que viagem boa tem três coisas: água, agasalho e alguém para acenar na rodoviária.", //
					r("Alguém acenou para você?", f("O moço da limpeza. Nem me conhece! Acenei de volta como se fosse meu primo.", //
							r("Agora ele é.", "É, sim. A família cresceu e nem precisou de festa."), //
							r("Gentileza pega.", "Pega mais que gripe. Ainda bem."))), //
					r("A minha também tinha umas frases assim.", "Avó é biblioteca. A gente só vai entender certos livros mais tarde."), //
					r("Esqueci o agasalho.", "Está calor por enquanto. Mas ela diria: eu avisei."));
			default -> f("Estou voltando para " + destino + ". Saí de lá prometendo não voltar nunca mais.", //
					r("E o que mudou?", f("Eu. A cidade deve estar igualzinha. Achei que precisava ser ao contrário.", //
							r("Isso pede coragem.", "Pede. E uma passagem de ônibus. As duas coisas eu arrumei esta semana."), //
							r("Vai ficar por lá?", "Vou começar por um café na praça. O resto a gente vê com calma."))), //
					r("Às vezes é bom rever as coisas.", "É. Com o tempo, a gente aprende a olhar de outro jeito."), //
					r("Boa volta, então.", "Obrigad" + (m ? "a" : "o") + ". Boa chegada para você também."));
		};
	}
}
