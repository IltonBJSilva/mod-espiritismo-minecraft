package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Catalogo;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem.Pergunta;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem.Plano;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Catálogo dos personagens literários. Regras de conteúdo:
 * <ul>
 * <li>falas, perguntas e respostas foram escritas para o jogo, a partir das notas de leitura em docs/leituras_*;</li>
 * <li>só personagens de livro: nenhuma pessoa real fala aqui (elas estão na Galeria, com fatos e fontes);</li>
 * <li>as obras de André Luiz são mediúnicas e posteriores a Kardec: o rótulo diz sempre de que livro o personagem vem.</li>
 * </ul>
 */
public final class Personagens {
	private Personagens() {
	}

	private static final Map<String, Personagem> TODOS = new LinkedHashMap<>();

	private static final class B {
		private final String id, nome, obra, capitulos;
		private Plano plano;
		private String local, onde, papel, adaptacao = "";
		private List<String> falas = List.of();
		private Pergunta pergunta;

		B(String id, String nome, String obra, String capitulos) {
			this.id = id;
			this.nome = nome;
			this.obra = obra;
			this.capitulos = capitulos;
		}

		B nl(String local, String onde) {
			return em(Plano.NOSSO_LAR, local, onde);
		}

		B posto(int i, String onde) {
			return em(Plano.UMBRAL, String.valueOf(i), onde);
		}

		B terra(String lugar, String onde) {
			return em(Plano.TERRA, lugar, onde);
		}

		private B em(Plano p, String l, String o) {
			plano = p;
			local = l;
			onde = o;
			return this;
		}

		B papel(String s) {
			papel = s;
			return this;
		}

		/** O que é do jogo, dito ao jogador. */
		B jogo(String s) {
			adaptacao = s;
			return this;
		}

		B falas(String... f) {
			falas = List.of(f);
			return this;
		}

		B pergunta(String texto, Opcao... o) {
			pergunta = new Pergunta(texto, List.of(o));
			return this;
		}

		void ensina(String licao, String ref) {
			if (TODOS.put(id, new Personagem(id, nome, obra, capitulos, plano, local, onde, papel, adaptacao, falas, pergunta, licao, ref)) != null)
				throw new IllegalStateException("personagem repetido: " + id);
		}
	}

	private static B p(String id, String nome, String obra, String capitulos) {
		return new B(id, nome, obra, capitulos);
	}

	private static Opcao op(String texto, String resposta) {
		return new Opcao(texto, resposta);
	}

	static {
		// ============================================================ Nosso Lar
		p("irmao_paulo", "Irmão Paulo", "nosso_lar", "cap. 31").nl("camaras_retificacao", "Câmaras de Retificação").papel("Chefe dos vigilantes")
				.falas("Boa hora para chegar. Eu cuido da entrada, e entrada é lugar de olhar com atenção, não com dureza.",
						"Vigiar não é desconfiar de todo mundo. É perceber cedo quem precisa de ajuda e quem ainda não consegue conviver sem ferir.",
						"Quem pede para entrar traz sempre uma história. Eu ouço a história e olho também a intenção.",
						"Quando preciso dizer \"ainda não\", procuro dizer também \"volte\", e explico o que falta. Porta fechada sem explicação vira parede.",
						"O turno da noite é longo. O que me mantém acordado é saber que há gente dormindo em paz lá dentro.")
				.pergunta("Alguém pede abrigo, mas responde com ironia quando pergunto o que pretende. O que você faria na portaria?",
						op("Deixaria entrar logo: caridade não faz perguntas.", "O impulso é bom. Mas lá dentro há enfermos que dependem do nosso cuidado. Caridade também é pensar em quem já está abrigado."),
						op("Conversaria mais, explicaria a regra e diria como ele pode voltar.", "É o que costumo tentar. A regra protege, a explicação respeita e o convite mantém a esperança."),
						op("Mandaria embora sem conversa.", "Protegeria a casa, mas perderia a chance de ajudar quem talvez só saiba pedir com aspereza. Que tal uma pergunta a mais?"))
				.ensina("Prudência e caridade andam juntas: acolher um não pode significar desproteger os outros.", "Nosso Lar, cap. 31");

		p("silveira", "Silveira", "nosso_lar", "cap. 35").nl("residencias", "Residências").papel("Samaritano")
				.falas("Que bom ver rosto novo! Volto de uma jornada com os samaritanos e nada descansa mais do que uma boa conversa.",
						"Na Terra, um negócio malfeito me tirou quase tudo. Demorei a entender que eu podia recomeçar sem carregar a conta dos outros.",
						"Um dia encontrei aqui o filho de quem me prejudicou. Ele estava envergonhado. Eu só consegui pensar: que alegria reencontrar um conhecido!",
						"Perdoar não foi dizer que nada aconteceu. Foi decidir que aquilo não ia mandar no meu dia.",
						"Se alguém lhe deve um pedido de desculpas, não fique parado na porta esperando. A vida anda.")
				.pergunta("Você encontra alguém que o prejudicou, e a pessoa está sem jeito. Qual seria o primeiro passo?",
						op("Lembrar o que ela fez, para que não esqueça.", "Ela já lembra; por isso está sem jeito. Se for preciso falar do assunto, haverá hora. Cumprimentar primeiro abre essa hora."),
						op("Cumprimentar com naturalidade e deixar a conversa vir.", "Foi o que me fez bem. O gesto simples diz que há caminho, sem fingir que nada houve."),
						op("Fingir que não vi, para não brigar.", "Evitar a briga já é alguma coisa. Quando puder, tente um bom-dia. É pequeno e muda muito."))
				.ensina("Perdoar liberta quem perdoa e devolve ao outro a chance de recomeçar.", "Nosso Lar, cap. 35; O Livro dos Espíritos, q. 886");

		// ============================================================ Os Mensageiros
		p("aniceto", "Aniceto", "os_mensageiros", "caps. 2 a 51").nl("comunicacao", "Ministério da Comunicação").papel("Instrutor de mensageiros")
				.falas("Boas-vindas. Aqui se preparam servidores para tarefas na Terra. Preparar-se, veja, é metade do serviço.",
						"Peço pouco aos aprendizes: que não se queixem à toa, que observem antes de opinar e que terminem o que começam.",
						"Viaje com pouca bagagem. Quem leva muita opinião pronta não encontra espaço para aprender.",
						"Já vi gente pedir a missão mais bonita e abandonar a mais simples. Eu começaria pela simples.",
						"Se o resultado demorar, continue servindo. A semente não presta contas ao semeador todos os dias.")
				.pergunta("Você ajudou alguém por semanas e a pessoa não mudou nada. Como continua?",
						op("Paro de ajudar: não adiantou.", "Talvez seja hora de mudar o modo, não o carinho. Medir a ajuda só pelo resultado cansa quem ajuda e pesa em quem recebe."),
						op("Continuo no que me cabe, sem cobrar resultado.", "Isso é trabalho de mensageiro: entregar bem a mensagem. A resposta pertence a quem a recebe."),
						op("Insisto com mais força até ela mudar.", "Cuidado: insistência vira imposição com facilidade. Respeitar o tempo do outro também é ajudar."))
				.ensina("Servir com alegria, sem reclamar e sem cobrar resultado.", "Os Mensageiros, caps. 2, 12 e 25");

		p("vicente", "Vicente", "os_mensageiros", "caps. 4 a 51").nl("comunicacao", "Ministério da Comunicação").papel("Médico e aprendiz")
				.falas("Também fui médico na Terra. Aqui voltei a ser aluno, e confesso que gosto.",
						"Diploma ensina muita coisa. Escutar, eu ainda estou aprendendo.",
						"Tive mágoas de família que me acompanharam por anos. O trabalho em equipe foi me ajudando a enxergar além delas.",
						"Quando não sei a resposta, digo que não sei e vou perguntar. O paciente confia mais, não menos.",
						"Passe, prece e conversa consolam. Doença do corpo, na Terra, pede médico. Uma coisa não substitui a outra.")
				.pergunta("Um amigo doente quer largar o tratamento porque recebeu um passe e se sentiu melhor. O que você diz?",
						op("Que pode largar: ele já melhorou.", "Sentir alívio é bom, mas não é alta. Quem decide sobre tratamento é o profissional que o acompanha."),
						op("Que fico feliz pelo alívio e que ele continue com o médico.", "Exato. O consolo espiritual soma; não toma o lugar do cuidado médico."),
						op("Que o passe não serve para nada.", "Não precisa tirar dele o conforto. Basta lembrar que uma ajuda não dispensa a outra."))
				.ensina("Saber mais não dispensa humildade, e consolo espiritual não substitui o médico.", "Os Mensageiros, cap. 4 (o cuidado médico é orientação do mod)");

		p("alfredo", "Alfredo", "os_mensageiros", "caps. 16 a 32").posto(0, "Posto de Socorro do Umbral").papel("Administrador de um posto de socorro")
				.jogo("No livro, o posto dele pertence à colônia Campo da Paz; aqui ele ajuda no posto que já existe no jogo.")
				.falas("Entre, saia do frio. Aqui primeiro se aquece a pessoa, depois se preenche a ficha.",
						"Alguns chegam contando coisas que só existem na aflição deles. Eu não discuto. Escuto, respeito e trago a conversa de volta aos poucos.",
						"Houve um homem que me caluniou. No começo eu o visitava por dever. Com o tempo virou pena, depois amizade. O perdão também sobe por degraus.",
						"À noite reduzo as luzes quando alguém envergonhado se aproxima. Luz demais também constrange.",
						"Uma casa de socorro funciona quando cada um sabe a sua tarefa e ninguém se acha maior por causa dela.")
				.pergunta("Um abrigado jura que ainda é dono de uma grande fazenda e exige empregados. O que você responde?",
						op("Digo que é mentira e que ele acorde.", "Seria verdadeiro e inútil. Quem está perdido precisa primeiro de um chão; a verdade vem quando houver onde pisar."),
						op("Escuto e pergunto como ele está se sentindo hoje.", "É o caminho que uso. Não confirmo a ilusão nem bato nela: volto à pessoa."),
						op("Finjo ser empregado dele.", "Alimentar a ilusão a deixa mais forte. Há meio-termo: respeitar sem confirmar."))
				.ensina("Ouvir sem discutir a ilusão e perdoar por etapas.", "Os Mensageiros, caps. 21 e 27");

		p("isabel", "Isabel", "os_mensageiros", "caps. 34 a 39").terra("centro", "Centro Espírita").papel("Médium que faz do lar uma oficina")
				.jogo("No livro, a oficina dela é a própria casa, num bairro modesto do Rio; aqui ela visita o Centro.")
				.falas("Olá! Repare na toalha: é simples, mas está limpa. Preparar o lugar com carinho já é começar a reunião.",
						"Fiquei viúva com filhos para criar. O estudo em família me deu forças. Não tirou o trabalho, mas me deu companhia para ele.",
						"Mediunidade, para mim, é um serviço como cozinhar para quem tem fome. Não se cobra nem se exibe.",
						"Em casa, combinamos um horário da semana para ler, conversar e orar. Às vezes só dez minutos. O que vale é ser sempre.",
						"Nem tudo o que sinto vem de um Espírito. Pode ser cansaço. Por isso estudo e converso com pessoas de confiança.")
				.pergunta("Uma vizinha oferece dinheiro por uma mensagem do marido que partiu. O que você faria?",
						op("Aceitaria só uma lembrancinha.", "Parece pouco, mas abre uma porta difícil de fechar. Quem paga espera receber, e ninguém comanda os Espíritos."),
						op("Recusaria com carinho e ofereceria companhia e prece.", "É assim que faço. A saudade dela merece um abraço, não uma promessa."),
						op("Diria que ela não deve pensar nele.", "Saudade não é erro. Podemos lembrar com amor sem exigir resposta."))
				.ensina("Mediunidade se exerce de graça, com estudo, e o lar é a primeira oficina.", "Os Mensageiros, caps. 34 a 37; O Evangelho segundo o Espiritismo, cap. XXVI");

		// ============================================================ Missionários da Luz
		p("alexandre", "Alexandre", "missionarios_da_luz", "caps. 1 a 20").nl("esclarecimento", "Ministério do Esclarecimento").papel("Instrutor")
				.jogo("No livro ele orienta um grupo espírita na Terra; aqui dá aula no Esclarecimento.")
				.falas("Sente-se, a aula é uma conversa. Se eu falar difícil, me interrompa: a culpa será minha.",
						"Gosto muito de ajudar, mas não posso estudar no seu lugar. Ninguém aprende a nadar olhando o instrutor.",
						"Médium não é máquina de recados. É uma pessoa, com cansaço, alegria e bagagem próprias. Trate-a como pessoa.",
						"Prece não se conta pelo número de palavras. Às vezes uma frase sincera vale a página inteira.",
						"Um bom professor trabalha para se tornar dispensável. No dia em que você não precisar de mim, terei feito bem o meu trabalho.")
				.pergunta("Um aluno quer que eu resolva todos os problemas dele. Qual a melhor ajuda?",
						op("Resolver tudo, já que posso.", "Eu o deixaria mais aliviado hoje e mais fraco amanhã. Ajuda que tira o esforço tira também o aprendizado."),
						op("Mostrar o caminho e acompanhar enquanto ele caminha.", "Sim. Perto o bastante para amparar, longe o bastante para que os passos sejam dele."),
						op("Deixar que se vire sozinho.", "O esforço é dele, mas a solidão não precisa ser. Orientar não enfraquece ninguém."))
				.ensina("A ajuda existe sempre, mas não substitui o esforço de quem a recebe.", "Missionários da Luz, caps. 1, 6 e 20");

		p("anacleto", "Anacleto", "missionarios_da_luz", "cap. 19").nl("auxilio", "Ministério do Auxílio").papel("Orientador do serviço de passes")
				.jogo("No livro ele atua numa casa espírita da Terra; aqui conversa sobre passe no Auxílio.")
				.falas("Falo pouco. Faça silêncio um instante comigo... Assim. Já começamos bem.",
						"Antes de estender as mãos, arrume o coração. Pressa e irritação atrapalham mais do que falta de técnica.",
						"O passe é simples: boa vontade, prece e respeito. O resto é enfeite.",
						"Quem recebe também trabalha: relaxa, ora, procura melhorar os hábitos. Ajuda é encontro.",
						"Ninguém sai daqui dispensado do médico. Sai, se possível, mais sereno para seguir o tratamento.")
				.pergunta("Um aprendiz de passe chega nervoso, depois de uma discussão em casa. O que você aconselha?",
						op("Trabalhar assim mesmo: o serviço não pode parar.", "A dedicação é bonita. Mas hoje ele ajudaria melhor sentado, acalmando-se, enquanto outro o substitui."),
						op("Que se recolha um pouco, se acalme e só então decida.", "Isso. Reconhecer o próprio estado é parte do preparo, sem culpa."),
						op("Que abandone a tarefa para sempre.", "Um dia ruim não apaga uma boa vontade. Descansar hoje não é desistir."))
				.ensina("O passe pede serenidade, simplicidade e preparo de quem dá e de quem recebe; não substitui o médico.", "Missionários da Luz, cap. 19 (o cuidado médico é orientação do mod)");

		p("manasses", "Manassés", "missionarios_da_luz", "cap. 12").nl("auxilio", "Ministério do Auxílio").papel("Informações do Planejamento de Reencarnações")
				.falas("Precisa de informação? É comigo. Aqui estudamos, com muito respeito, os planos de quem vai renascer.",
						"Muita gente pede uma vida perfeita. Quase sempre saem daqui com algo melhor: uma vida útil.",
						"Plano não é prisão. Marca a direção; os passos são escolhidos lá, todos os dias.",
						"Há quem tenha medo de voltar. É compreensível. Ninguém faz essa viagem sem amigos por perto.",
						"Não olhe para a dificuldade de alguém imaginando culpa. Nós não fazemos isso aqui, e conhecemos as fichas.")
				.pergunta("Ao ver uma pessoa em situação difícil, alguém comenta: \"deve estar pagando algo\". O que você responde?",
						op("Que deve ser isso mesmo.", "Não sabemos, e dizer isso machuca. Dificuldade não é sentença nem prova de culpa."),
						op("Que não sabemos o motivo e que o nosso papel é ajudar.", "Perfeito. A pergunta útil não é \"por quê?\", é \"como posso ajudar?\"."),
						op("Que é melhor nem falar com a pessoa.", "Ela precisa justamente de gente por perto, sem julgamento e com respeito."))
				.ensina("Renascer é oportunidade; ninguém deve ser julgado por suas dificuldades.", "Missionários da Luz, cap. 12; O Livro dos Espíritos, q. 166 a 171 e 258");

		// ============================================================ Obreiros da Vida Eterna
		p("jeronimo", "Assistente Jerônimo", "obreiros_da_vida_eterna", "caps. 1 a 20").nl("auxilio", "Ministério do Auxílio").papel("Chefe de equipe de amparo")
				.falas("Bom dia. Minha equipe acompanha quem está de partida da Terra. É um trabalho calmo; pressa não combina com despedidas.",
						"Nunca vi duas partidas iguais. Por isso não prometo como será. Prometo que ninguém fica sem amparo.",
						"À família eu diria: fale com carinho, segure a mão, cuide bem. Isso alcança quem parte.",
						"Rótulo religioso pesa pouco na chegada. O bem que a pessoa viveu, esse sim, vem junto.",
						"Quem acaba de chegar age como convalescente: repousa, estranha, chora, sorri. Não apressamos ninguém.")
				.pergunta("Um amigo está triste porque perdeu a avó. O que ajuda mais?",
						op("Dizer que não chore, porque a vida continua.", "A ideia consola, mas o choro também tem direito. Primeiro a companhia, depois as ideias."),
						op("Ficar por perto, ouvir e lembrar dela com carinho.", "Sim. Presença não precisa de discurso. E a lembrança boa faz bem aos dois lados."),
						op("Mudar de assunto para distrair.", "Às vezes distrair ajuda. Só cuide para ele não sentir que a saudade incomoda."))
				.ensina("A morte é continuação; cada partida é diferente e pede presença, não pressa.", "Obreiros da Vida Eterna, caps. 11 a 15");

		p("hipolito", "Padre Hipólito", "obreiros_da_vida_eterna", "caps. 1 a 20").nl("elevacao", "Ministério da Elevação").papel("Ex-sacerdote que ensina o Evangelho")
				.jogo("O Manual que ele empresta é um item do jogo, inspirado no pequeno manual que ele carrega no livro.")
				.falas("A paz esteja com você. Fui padre na Terra e continuo grato pelo que aprendi lá.",
						"Carrego um manual pequeno. Prefiro poucas páginas lidas com atenção a uma estante de enfeite.",
						"Explico quando me perguntam. Empurrar uma ideia é o melhor modo de fazê-la cair.",
						"Encontrei gente boa em todas as igrejas e também fora delas. O bem não pede carteirinha.",
						"Se quiser um exercício: leia um trecho curto e pergunte \"o que faço com isto hoje?\". Só hoje.")
				.pergunta("Um colega de outra religião diz que a sua está errada. Como você responde?",
						op("Mostro que a errada é a dele.", "Aí serão dois discutindo e ninguém escutando. Já ganhei debates assim e perdi amigos."),
						op("Agradeço a preocupação e pergunto o que ele mais ama na fé dele.", "Que pergunta boa! Quase sempre a resposta fala de amor, e aí nos reconhecemos."),
						op("Escondo o que penso para evitar problema.", "Pode dizer o que pensa, com serenidade. Respeito não exige silêncio, exige gentileza."))
				.ensina("Explicar sem impor e reconhecer o bem em toda crença.", "Obreiros da Vida Eterna, caps. 1 a 6; O Livro dos Espíritos, q. 838 a 842");

		p("zenobia", "Irmã Zenóbia", "obreiros_da_vida_eterna", "caps. 4 a 20").posto(1, "Posto de Socorro do Umbral").papel("Dirigente de casa de socorro")
				.jogo("No livro ela dirige a Casa Transitória de Fabiano, abrigo móvel; aqui ajuda num posto do jogo.")
				.falas("Chegou bem? Ótimo. Coma alguma coisa e depois me conte. Nesta ordem.",
						"Dirigir uma casa de socorro é cuidar de muita coisa pequena: lençol, horário, um nome lembrado.",
						"Sou firme com as tarefas e procuro ser terna com as pessoas. Quando troco as duas coisas, peço desculpas.",
						"Aqui ninguém é arrastado para a luz. Semeamos a ideia e deixamos a porta à vista.",
						"Quando nos ofendem lá fora, não respondemos no mesmo tom. Revidar gasta a força que falta na enfermaria.")
				.pergunta("Um necessitado recusa a sua ajuda e vira as costas. O que fazer?",
						op("Levá-lo à força, para o bem dele.", "Ajuda imposta costuma ser fuga marcada. Liberdade faz parte da cura."),
						op("Deixar uma palavra boa e o caminho à vista.", "É o que fazemos. Muitos voltam dias depois, lembrando a palavra e o caminho."),
						op("Desistir dele.", "Desistimos do momento, nunca da pessoa. Amanhã passamos de novo."))
				.ensina("Semear a ideia do bem vale mais do que arrastar alguém; não revidar.", "Obreiros da Vida Eterna, caps. 4 a 9");

		// ============================================================ No Mundo Maior
		p("calderaro", "Assistente Calderaro", "no_mundo_maior", "caps. 1 a 20").nl("escola", "Escola do Esclarecimento").papel("Estudioso da mente")
				.jogo("No livro ele atende na Terra; aqui ensina na escola.")
				.falas("Olá. Observe comigo, sem pressa de concluir. A mente é uma casa grande.",
						"O livro de onde venho compara a mente a um castelo de três andares: embaixo os hábitos, no meio o esforço de hoje, no alto o ideal.",
						"Morar só no porão prende ao passado. Morar só no telhado faz sonhar sem agir. A saúde está em usar a escada.",
						"A comparação é uma imagem para estudo, não um laudo. Quem sofre da mente na Terra merece cuidado profissional, sem vergonha nenhuma.",
						"Eu entendo as causas e ajudo um pouco. A Irmã Cipriana ama, e ajuda muito. Aprendi isso com ela.")
				.pergunta("Você percebe que repete um hábito de que não gosta. Por onde começa?",
						op("Por me culpar bastante.", "Culpa demais é ficar no porão olhando a parede. Reconheça e suba um degrau."),
						op("Por um passo pequeno hoje, lembrando o que quero ser.", "Hábito, esforço e ideal trabalhando juntos. A casa inteira acesa."),
						op("Por imaginar como serei perfeito um dia.", "O ideal ilumina, mas quem lava a louça é o esforço de hoje."))
				.ensina("Hábito, esforço e ideal precisam trabalhar juntos.", "No Mundo Maior, caps. 3 e 4");

		p("cipriana", "Irmã Cipriana", "no_mundo_maior", "caps. 4, 5 e 17 a 20").nl("regeneracao", "Ministério da Regeneração").papel("Benfeitora que socorre pelo sentimento")
				.jogo("No livro ela mantém uma casa própria, o Lar de Cipriana; aqui visita a Regeneração.")
				.falas("Venha cá, minha criança, me dê a sua mão. Primeiro a gente se conhece.",
						"Não sei falar bonito. Sei ficar perto. Muita ferida só fecha com companhia.",
						"Vi dois inimigos de muitos anos baixarem a voz porque alguém os tratou como filhos.",
						"Na minha casa, quem melhora ajuda quem chega. Ser útil é um remédio que não tem gosto ruim.",
						"Quando faltarem palavras, ofereça um copo de água e um lugar para sentar. É um bom começo.")
				.pergunta("Duas pessoas brigam na sua frente, cada uma com razões. O que você tenta primeiro?",
						op("Descobrir quem está certo e avisar.", "Às vezes será preciso. Mas ninguém ouve um juiz enquanto está com raiva."),
						op("Acalmar as duas e fazer com que se sintam ouvidas.", "Isso, meu bem. Depois que o coração senta, a razão encontra cadeira."),
						op("Sair de perto, o problema é delas.", "Se houver perigo, afaste-se e chame ajuda. Se não houver, uma palavra calma pode evitar anos de mágoa."))
				.ensina("O conhecimento ajuda, mas é o amor que alcança quem está ferido.", "No Mundo Maior, caps. 4 e 5");

		// ============================================================ Libertação
		p("gubio", "Instrutor Gúbio", "libertacao", "caps. 1 a 20").nl("elevacao", "Ministério da Elevação").papel("Instrutor em serviço de libertação")
				.falas("Que a serenidade o acompanhe. Hoje falávamos aqui de coragem, a coragem que não levanta a voz.",
						"Já entrei em casas dominadas pelo ódio. Nunca adiantou empurrar a porta. Pedi licença, ouvi, e a porta se abriu por dentro.",
						"Quem persegue também sofre. Dizer isso não desculpa o mal; mostra por onde começar o socorro.",
						"Se houve injustiça, repare a injustiça. Sermão sem reparo é música em casa sem telhado.",
						"Quando a dor é nossa, a paciência é mais difícil. Por isso trabalhamos em equipe: um segura a lamparina enquanto o outro respira.")
				.pergunta("Alguém espalha maldade contra uma família amiga. Qual o melhor caminho?",
						op("Fazer o mesmo com ele, para que aprenda.", "Ele aprenderia só a bater mais forte. Mal com mal é a mesma estrada, com mais gente nela."),
						op("Proteger a família e procurar entender o que o move.", "As duas coisas, e nessa ordem: proteger quem sofre, depois buscar a raiz."),
						op("Orar e não fazer mais nada.", "A prece dá força e clareza, justamente para agirmos bem depois."))
				.ensina("O mal não se vence com golpe, e sim com verdade, reparação, paciência e serviço.", "Libertação, caps. 1, 9 a 12 e 20");

		p("saldanha", "Saldanha", "libertacao", "caps. 9 a 20").nl("oficinas", "Oficinas").papel("Ex-perseguidor, hoje trabalhador")
				.jogo("O trabalho dele nas Oficinas é criação do jogo.")
				.falas("Pode chegar. Sei que o meu jeito assusta. Estou trabalhando nisso também.",
						"Eu comandava gente que só sabia ferir. Fazia isso achando que era justiça pela minha família.",
						"Um homem calmo me escutou por horas e depois ajudou os meus. Ninguém nunca tinha feito isso. Foi aí que eu mudei de lado.",
						"Não apago o que fiz. Conserto o que posso, uma peça de cada vez, como nesta oficina.",
						"Quando aparece alguém com a raiva que eu tinha, me chamam. Conheço aquela rua e sei onde fica a saída.")
				.pergunta("Um antigo adversário quer ajudar no seu grupo. Você aceita?",
						op("Nunca: quem fez o mal uma vez fará sempre.", "Se pensassem assim de mim, eu ainda estaria lá. Prudência, sim; sentença eterna, não."),
						op("Sim, com uma tarefa clara e acompanhamento.", "Foi o que me ofereceram. Confiança a gente constrói como banco de madeira: medindo e lixando."),
						op("Sim, e já o coloco para chefiar.", "Calma! Até eu acharia cedo. Tarefa pequena também é honra."))
				.ensina("Quem errou pode reparar e servir; ninguém é mau para sempre.", "Libertação, caps. 9 a 14; O Livro dos Espíritos, q. 116 e 1000");

		// ============================================================ Entre a Terra e o Céu
		p("irma_clara", "Irmã Clara", "entre_a_terra_e_o_ceu", "caps. 22 a 28").nl("uniao_divina", "Ministério da União Divina").papel("Instrutora da palavra e do sentimento")
				.falas("Que alegria! Repare como o ar fica leve quando alguém chega com boa intenção.",
						"A palavra leva junto o que sentimos. A mesma frase pode ser flor ou pedra; depende da mão.",
						"Conversei com uma mãe ferida pelo ciúme. Não provei que ela estava errada. Falei do filho que ela amava.",
						"A verdade inteira de uma só vez pode esmagar. Eu a ofereço aos poucos e espero a pessoa pedir mais.",
						"Quando precisar corrigir alguém, comece lembrando do que há de bom nele. Sem fingir: procure até achar.")
				.pergunta("Uma amiga age por ciúme e está magoando outra pessoa. Como você fala com ela?",
						op("Digo na frente de todos que ela está errada.", "Vergonha pública quase sempre endurece. A sós, a mesma verdade encontra ouvido."),
						op("Converso a sós, acolho a dor e falo do mal que está causando.", "Acolher e dizer a verdade: as duas mãos da mesma ajuda."),
						op("Só a consolo e não toco no assunto.", "O consolo é bom, mas há outra pessoa sofrendo. Carinho também sabe dizer \"assim, não\"."))
				.ensina("A verdade se oferece com amor e em porções, e a decisão é livre.", "Entre a Terra e o Céu, caps. 22, 23, 26 e 27");

		p("blandina", "Blandina", "entre_a_terra_e_o_ceu", "caps. 9 a 11").nl("jardins_de_cura", "Jardins de cura").papel("Cuidadora de crianças")
				.jogo("No livro ela vive no Lar da Bênção, com as crianças que cuida; aqui passeia pelos jardins.")
				.falas("Shhh... agora é hora do descanso das crianças. Mas podemos conversar baixinho!",
						"No livro de onde venho eu cuido de doze pequenos. Cada um tem um jeito diferente de pedir colo.",
						"Educar não é encher de regras. É dar exemplo, explicar o porquê e brincar muito.",
						"As famílias da Terra às vezes se preocupam: as crianças estão bem cuidadas, têm carinho, escola e flores.",
						"Quando uma criança conta um sonho triste, eu não digo que é bobagem. Pergunto a cor dele, e a conversa começa.")
				.pergunta("Uma criança quebra um vaso e esconde os cacos. O que você faz?",
						op("Dou uma bronca bem alta.", "Ela aprenderia a esconder melhor. O medo ensina a esconder, não a cuidar."),
						op("Digo que vi, que vamos limpar juntas e que ela pode me contar as coisas.", "Que bonito! A verdade fica fácil quando não dói contar."),
						op("Limpo sozinha e não falo nada.", "É gentil, mas ela perderia a chance de consertar. Consertar junto deixa o coração leve."))
				.ensina("Educar com exemplo, carinho e verdade.", "Entre a Terra e o Céu, caps. 9 a 11; O Livro dos Espíritos, q. 685-a");

		p("odila", "Odila", "entre_a_terra_e_o_ceu", "caps. 3, 23 a 28 e 40").nl("residencias", "Residências").papel("Mãe que trocou o ciúme pela proteção")
				.falas("Oi. Se me encontrasse em outra época, não receberia um sorriso. Que bom que as épocas passam.",
						"Tive ciúme de quem passou a cuidar da minha casa. Eu chamava aquilo de amor, mas era medo de ser esquecida.",
						"Ninguém tomou o meu lugar. O coração da família é que tinha mais cômodos do que eu pensava.",
						"Hoje cuido de quem eu atrapalhava. Dá um pouco de vergonha e muita alegria.",
						"Se sentir ciúme, conte a alguém de confiança. No escuro ele cresce; na conversa, encolhe.")
				.pergunta("Seu melhor amigo fez uma nova amizade e você se sentiu deixado de lado. E agora?",
						op("Falo mal do novo amigo.", "Eu fiz parecido. Machuca três pessoas de uma vez, e a primeira somos nós."),
						op("Digo ao meu amigo que senti falta dele e procuro conhecer o outro.", "Coragem linda! Às vezes a gente ganha dois amigos onde temia perder um."),
						op("Finjo que não ligo.", "Entendo. Mas o que a gente engole volta mais tarde. Conte, com calma."))
				.ensina("Amor não é posse; ciúme reconhecido pode virar cuidado.", "Entre a Terra e o Céu, caps. 3, 23 a 27 e 39");

		// ============================================================ Nos Domínios da Mediunidade
		p("aulus", "Assistente Áulus", "nos_dominios_da_mediunidade", "caps. 1 a 30").nl("comunicacao", "Ministério da Comunicação").papel("Estudioso da mediunidade")
				.falas("Ah, um curioso! Excelente. A mediunidade gosta de curiosos que também gostam de estudar.",
						"Pense no seu pensamento de costume. Ele escolhe as companhias antes que você abra a porta.",
						"Mediunidade não é medalha. Há bons médiuns e médiuns vaidosos, como há bons e maus motoristas.",
						"Até um mentor pode se enganar. Por isso examinamos o que se diz, venha de quem vier.",
						"Gosto da ideia de que toda profissão honesta também é mediunidade: quem ensina, planta ou cozinha transmite algo ao mundo.")
				.pergunta("Uma mensagem muito bonita, assinada por um nome famoso, manda você fazer algo sem sentido. O que pensa?",
						op("Obedeço: o nome é importante.", "Assinatura não prova nada. O conteúdo é que mostra de onde vem."),
						op("Examino com a razão e, se não fizer sentido, deixo de lado.", "Exatamente. Kardec já recomendava esse cuidado: melhor recusar algo verdadeiro do que aceitar algo falso."),
						op("Concluo que toda mensagem é mentira.", "Nem tanto! Exame não é desprezo. Separamos com calma o que presta do que não presta."))
				.ensina("O pensamento atrai companhias parecidas, e toda mensagem deve ser examinada.", "Nos Domínios da Mediunidade, caps. 1, 5 e 16; O Livro dos Médiuns, cap. XX, item 230");

		p("raul_silva", "Raul Silva", "nos_dominios_da_mediunidade", "caps. 3 a 13").terra("centro", "Centro Espírita").papel("Dirigente de reunião mediúnica")
				.jogo("Encarnado no livro; o Centro do jogo não é o do livro.")
				.falas("Boa noite, fique à vontade. A reunião mediúnica é reservada, mas o estudo é aberto a todos.",
						"Quando um Espírito sofrido se comunica, eu não interrogo. Converso como com um irmão doente que veio de longe.",
						"Pontualidade, silêncio e estudo parecem detalhes. São as paredes da casa.",
						"Já me perguntaram se dá medo. Dá responsabilidade. O medo diminui quando a gente entende.",
						"Depois de cada reunião avaliamos juntos o que fizemos bem e o que fizemos mal. Ninguém é intocável, muito menos o dirigente.")
				.pergunta("Na reunião, um Espírito chega irritado e ofende o grupo. Como dirigir?",
						op("Discutir até ele admitir que está errado.", "Ganharíamos a discussão e perderíamos o irmão. Quem sofre grita; quem ajuda baixa a voz."),
						op("Falar com calma, reconhecer a dor dele e orar pelo grupo todo.", "É assim. Firmeza sem dureza, e ninguém revida."),
						op("Fazer perguntas curiosas sobre a vida dele.", "Curiosidade não é socorro. Só pergunto o que o ajude a se sentir ouvido."))
				.ensina("Tratar quem se comunica como irmão que sofre, com calma, estudo e método.", "Nos Domínios da Mediunidade, caps. 5 a 7 e 13");

		// ============================================================ Ação e Reação
		p("druso", "Instrutor Druso", "acao_e_reacao", "caps. 1, 2 e 20").nl("governadoria", "Governadoria").papel("Diretor de casa de socorro")
				.jogo("No livro ele dirige a Mansão Paz, nas regiões inferiores; aqui está em visita a Nosso Lar.")
				.falas("Salve! Vim tratar de provisões para a casa que dirijo. Mas para uma boa conversa há sempre um minuto.",
						"Antes de dirigir, carreguei macas, lavei pisos e troquei curativos. Recomendo a todo diretor.",
						"Causa e efeito não é castigo. É como a lavoura: a gente colhe o que plantou e pode plantar outra coisa hoje mesmo.",
						"O bem que se faz agora alivia o peso de ontem. Tenho visto isso mais vezes do que consigo contar.",
						"Firmeza, sim; aspereza, não. Quem chega ferido já ouviu gritos bastantes.")
				.pergunta("Um amigo errou feio e acha que está condenado para sempre. O que você diz?",
						op("Que ele merece sofrer pelo que fez.", "Sofrer por sofrer não conserta nada. Reparar conserta."),
						op("Que assuma o erro, repare o que puder e recomece hoje.", "É a lei vista pelo lado da esperança. O passado pesa, mas não manda."),
						op("Que esqueça o assunto.", "Esquecer sem reparar deixa a farpa dentro. Melhor tirar com cuidado."))
				.ensina("Causa e efeito não é castigo: o bem de hoje pode aliviar o efeito do mal de ontem.", "Ação e Reação, caps. 7, 18 e 19");

		p("silas", "Assistente Silas", "acao_e_reacao", "caps. 2 a 20").nl("bosque", "Bosque das Águas").papel("Assistente que ajuda contando a própria história")
				.jogo("O descanso no Bosque é do jogo; no livro ele trabalha na Mansão Paz.")
				.falas("Dia de folga! Aproveito para ouvir a água. Pode sentar, o banco é de todos.",
						"Fui médico na Terra e quase não exerci. Hoje brinco que estou fazendo a residência com quarenta anos de atraso.",
						"Quando alguém está muito fechado, conto um erro meu. Funciona melhor do que apontar o dele.",
						"Bom humor não é fazer pouco da dor. É abrir a janela do quarto onde ela está.",
						"Ouvir também é um serviço. Às vezes passo a tarde inteira só dizendo \"e depois?\".")
				.pergunta("Um colega não quer falar do que o preocupa. Qual o melhor jeito de se aproximar?",
						op("Perguntar até ele contar.", "Porta forçada emperra. Mostre que está por perto e deixe-a com ele."),
						op("Fazer companhia e, se couber, contar algo meu.", "Isso! Quem se mostra um pouco dá licença ao outro."),
						op("Contar aos outros que ele está estranho.", "Cuidado: confiança perdida é a mais difícil de achar. Se for grave, procure um adulto ou profissional de confiança."))
				.ensina("Ouvir e contar os próprios erros aproxima mais do que apontar os alheios.", "Ação e Reação, caps. 8 a 10");

		p("orzil", "Orzil", "acao_e_reacao", "cap. 5").posto(0, "Posto de Socorro do Umbral").papel("Guarda de abrigo")
				.jogo("No livro ele guarda uma choupana perto da Mansão Paz; aqui ajuda num posto do jogo.")
				.falas("Quem vem lá? Ah, é você. Pode baixar a lanterna. Entre.",
						"Sou grande e falo grosso. Não é braveza, é o tamanho.",
						"Já errei muito. Aqui eu cuido de três ou quatro que erraram como eu. Cuidando deles, vou me ajeitando.",
						"Os cachorros sentem quem está com medo. Vão lá e deitam do lado. Ensinam a gente.",
						"Não sei falar difícil. Sei ficar acordado enquanto os outros dormem.")
				.pergunta("Você vê uma pessoa de aparência assustadora parada na estrada. O que faz?",
						op("Fujo e aviso que há um monstro.", "Fizeram isso comigo. Doeu. Mas ter cuidado na estrada não é errado."),
						op("Mantenho distância segura, cumprimento e observo o modo de agir.", "Bom. Cuidado no pé e respeito na boca. Assim se conhece gente."),
						op("Chego bem perto para provar coragem.", "Coragem não precisa de plateia. Devagar também se chega."))
				.ensina("A aparência engana, e servir ajuda também quem serve a se recuperar.", "Ação e Reação, cap. 5");

		// ============================================================ Sexo e Destino
		p("irmao_felix", "Irmão Félix", "sexo_e_destino", "1ª parte, cap. 4; 2ª parte, caps. 9 a 14").nl("uniao_divina", "Ministério da União Divina").papel("Dirigente do instituto Almas Irmãs")
				.jogo("No livro ele dirige o instituto Almas Irmãs; aqui está em visita.")
				.falas("Paz em seu caminho. Estávamos falando de famílias, essas escolas de portas sempre abertas.",
						"Afeto pede responsabilidade. Quem entra na vida de alguém entra calçando chinelos, não botas.",
						"Quando me contam um erro alheio, pergunto a mim mesmo o que eu teria feito naquela dor. O julgamento perde a pressa.",
						"Ninguém é caso perdido. Digo isso por experiência: também tenho contas a acertar.",
						"Há três portas para o mal: sentir, pensar e falar. Se passar pela primeira, ainda dá para fechar as outras duas.")
				.pergunta("Uma história maldosa sobre uma família chega até você. O que faz com ela?",
						op("Passo adiante, mas com pena.", "A pena não muda o estrago. Boato embrulhado em piedade continua boato."),
						op("Não repito e, se puder, ajudo a família em silêncio.", "A história morre em você e o bem começa. Duas alegrias de uma vez."),
						op("Investigo para saber se é verdade.", "Será que precisa? Quase sempre a pergunta útil é se alguém precisa de ajuda."))
				.ensina("Afeto pede responsabilidade; não julgar e não espalhar o mal.", "Sexo e Destino, 1ª parte, caps. 4 e 5; 2ª parte, cap. 11");

		p("moreira", "Ricardo Moreira", "sexo_e_destino", "2ª parte, caps. 1 a 8").nl("hospital", "Hospital Central").papel("Ex-obsessor que se tornou enfermeiro")
				.jogo("O trabalho dele neste hospital é criação do jogo.")
				.falas("Só um instante, estou terminando de ajeitar este leito. Pronto. Como vai?",
						"Eu incentivava um homem no pior que ele tinha. Éramos sócios do erro. Um dia vi o sofrimento que ajudei a causar e não consegui mais.",
						"Comecei segurando uma lâmpada. Depois um copo. Hoje já me deixam fazer curativos!",
						"Quem me ensinou não perguntou primeiro o que eu fiz. Perguntou se eu podia ajudar naquela noite.",
						"Os maus conselhos falam alto. Os bons falam baixo e repetem. Preste atenção aos que repetem.")
				.pergunta("Um amigo quer companhia para fazer algo que os dois sabem ser errado. E então?",
						op("Vou junto para ele não ficar sozinho.", "Eu fui essa companhia. Não o ajudei, só fiz o erro parecer normal."),
						op("Digo que não vou e proponho outra coisa.", "Esse \"não\" é um presente. E a segunda parte, a proposta, é o que segura a amizade."),
						op("Digo que não vou e me afasto dele.", "O \"não\" já valeu. Se puder, deixe a porta encostada."))
				.ensina("Influenciamos uns aos outros, e quem errou pode aprender a cuidar.", "Sexo e Destino, 2ª parte, caps. 1 a 8; O Livro dos Espíritos, q. 459");

		p("damiana", "Irmã Damiana", "sexo_e_destino", "2ª parte, caps. 9 e 14").posto(2, "Posto de Socorro do Umbral").papel("Socorrista das regiões sombrias")
				.jogo("No livro ela mantém um asilo próprio; aqui ajuda num posto do jogo.")
				.falas("Ora, visita! Limpe os pés, por favor, e me dê um abraço.",
						"Preferi trabalhar aqui. Onde está escuro, até uma vela faz diferença.",
						"Na festa eu ponho o vestido bonito. No serviço, avental. Os dois são meus.",
						"Oro antes de sair. Não para que o perigo suma, mas para que eu não me perca de mim.",
						"Não carregue todos nas costas. Um por vez, e com ajuda dos companheiros.")
				.pergunta("Você quer ajudar em um lugar difícil. O que leva primeiro?",
						op("Só a coragem: basta querer.", "Coragem sozinha vira mais um para socorrer. Bonita, mas precisa de companhia."),
						op("Preparo, companheiros e um caminho de volta.", "Isso, menino ou menina de juízo! Quem sabe voltar pode ir muitas vezes."),
						op("Nada: é melhor não ir.", "Também está certo não ir quando não se está pronto. Há muito a fazer daqui mesmo."))
				.ensina("Servir em lugar difícil pede preparo, equipe e prece.", "Sexo e Destino, 2ª parte, caps. 9 e 14");

		p("salomao", "Salomão", "sexo_e_destino", "1ª parte, cap. 14; 2ª parte, cap. 2").terra("centro", "Centro Espírita").papel("Farmacêutico espírita")
				.jogo("No livro ele tem uma farmácia em Copacabana; aqui frequenta o Centro.")
				.falas("Boa tarde! Sente, sente. Na minha farmácia o melhor remédio sempre foi a cadeira.",
						"Muita gente entra para comprar comprimido e fica para contar a vida. Eu vendo um e ouço a outra.",
						"Receita é coisa de médico. Eu entrego o que está escrito, explico direitinho e pergunto se a pessoa almoçou.",
						"Conheci o Espiritismo já grisalho. Não fiquei santo, fiquei mais paciente com o balcão.",
						"Se alguém chegar desesperado, não faça sermão. Água, cadeira, companhia. E chame quem possa ajudar de verdade.")
				.pergunta("Uma pessoa muito aflita pede a você um remédio forte, sem receita. O que faz?",
						op("Dou, para aliviar logo.", "O alívio de um minuto pode custar caro. Isso é decisão de médico, sempre."),
						op("Faço companhia e ajudo a pessoa a procurar atendimento.", "É o que faço há tantos anos. Ninguém deve atravessar uma hora dessas sozinho."),
						op("Digo que isso é fraqueza.", "Não é. Aflição não é defeito. Fraqueza seria a nossa, de deixar a pessoa sem amparo."))
				.ensina("Acolher sem sermão e encaminhar a quem pode cuidar.", "Sexo e Destino, 1ª parte, cap. 14 (o cuidado com remédios é orientação do mod)");

		// ============================================================ E a Vida Continua...
		p("evelina", "Evelina Serpa", "e_a_vida_continua", "caps. 1 a 26").nl("jardins_de_cura", "Jardins de cura").papel("Paciente que se tornou guia")
				.jogo("A cidade do livro não tem nome e não é apresentada como Nosso Lar; a visita dela é do jogo.")
				.falas("Oi! Você também acabou de chegar? Eu passei dias achando que estava num hospital comum.",
						"O que mais me ajudou foi alguém dizer \"no seu tempo\". Eu precisava descobrir, não ser convencida.",
						"Voltei para visitar a minha casa e vi que a vida seguiu sem mim. Doeu. Depois, foi um alívio.",
						"Primeiro fui cuidada. Depois aprendi. Agora ajudo quem chega. É uma escada boa de subir.",
						"Nunca pensei que a palavra \"continuar\" fosse tão bonita.")
				.pergunta("Uma pessoa recém-chegada ainda não percebeu que desencarnou. O que é melhor?",
						op("Contar de uma vez.", "Sinceridade é importante, mas o susto pode fechar o ouvido. Espere a pergunta."),
						op("Responder com verdade ao que ela perguntar, no tempo dela.", "Foi como fizeram comigo. Ninguém mentiu, e ninguém me empurrou."),
						op("Inventar uma história para tranquilizar.", "Quando descobrisse, ela perderia a confiança em nós. Dá para acalmar sem mentir."))
				.ensina("A verdade chega melhor sem mentira e sem pressa.", "E a Vida Continua..., caps. 5 a 11 e 22");

		p("ernesto", "Ernesto Fantini", "e_a_vida_continua", "caps. 1 a 26").nl("biblioteca", "Biblioteca").papel("Homem curioso que recomeçou")
				.jogo("A visita dele a esta biblioteca é do jogo.")
				.falas("Você viu o tamanho desta biblioteca? Eu, que lia jornal de trás para a frente, estou no céu. Modo de dizer!",
						"Desconfiei cedo de que não estávamos mais na Terra. Os remédios eram bons demais.",
						"Eu tinha certezas demais sobre as pessoas que amava. Descobri tarde, mas em tempo de fazer algo.",
						"Curiosidade me salvou do desespero. Enquanto eu perguntava, não afundava.",
						"Anote suas dúvidas. Daqui a um ano você ri de algumas e agradece por outras.")
				.pergunta("Você descobre que se enganou sobre uma pessoa por muitos anos. Qual o próximo passo?",
						op("Não falar disso: já passou.", "Fiz isso por um tempo. O silêncio não passou, só envelheceu."),
						op("Reconhecer o engano e procurar um modo de reparar.", "Custa meia hora de orgulho e rende anos de paz."),
						op("Explicar que a culpa foi das circunstâncias.", "Elas pesam, claro. Mas a parte que é nossa é a única que podemos mudar."))
				.ensina("Nunca é tarde para rever um engano e recomeçar.", "E a Vida Continua..., caps. 9 a 11 e 18 a 26");

		p("ribas", "Instrutor Ribas", "e_a_vida_continua", "caps. 10 a 22").nl("hospital", "Hospital Central").papel("Médico da mente e orientador")
				.jogo("No livro ele atende num instituto próprio; aqui, no hospital do jogo.")
				.falas("Entre. Aqui a consulta começa com \"conte do seu jeito\".",
						"Registro a história das pessoas para compreendê-las. Ficha não é sentença.",
						"Gente boa também errou. Gente que errou também tem bondade. Trabalho com a pessoa inteira.",
						"Faço planos longos, de décadas. Isso me ensinou a não julgar ninguém por uma semana ruim.",
						"Se a tristeza na Terra durar e pesar, procure um profissional. Pedir ajuda é sinal de saúde.")
				.pergunta("Você sabe um segredo difícil sobre alguém que está tentando mudar. O que faz com ele?",
						op("Uso para lembrar a pessoa de quem ela foi.", "Ela já lembra. Quem está subindo a escada não precisa de peso na mochila."),
						op("Guardo e reparo no esforço que ela faz hoje.", "É assim que se ajuda alguém a mudar: apostando em quem está nascendo ali."),
						op("Conto a um amigo de confiança.", "Segredo alheio não é nosso para dividir. Só quando há perigo, e aí se fala com quem possa proteger."))
				.ensina("Conhecer a história de alguém serve para compreender, não para condenar.", "E a Vida Continua..., caps. 10, 11 e 22");

		p("irmao_claudio", "Irmão Cláudio", "e_a_vida_continua", "caps. 8, 9 e 13").nl("escola", "Escola do Esclarecimento").papel("Professor e chefe de caravana")
				.falas("Chegou na hora da aula! Hoje a lição é um globo, e a pergunta: onde termina a Terra?",
						"Dou aula de dia e saio em caravana uma vez por semana. Uma coisa explica a outra.",
						"Na caravana, a primeira regra é ninguém se afastar do grupo. A segunda é ninguém se achar superior a quem encontramos.",
						"Quando um aluno descobre sozinho, eu fico quieto e sorrio. É a melhor parte do trabalho.",
						"Vá com calma às regiões difíceis. Estudar antes não é medo, é respeito.")
				.pergunta("Na caravana, um companheiro zomba de quem sofre. O que você faz?",
						op("Rio também, para não criar clima.", "O riso machuca quem está no chão. Melhor um clima estranho entre nós do que uma ferida nova lá."),
						op("Chamo o companheiro de lado e explico por que estamos ali.", "Correção em particular, com motivo claro. Ele aprende e o grupo continua unido."),
						op("Mando-o embora na hora.", "Pode ser preciso, se ele insistir. Mas primeiro damos a chance que viemos oferecer aos outros."))
				.ensina("Estudar antes de socorrer e nunca zombar de quem sofre.", "E a Vida Continua..., caps. 8, 9 e 13");

		// ============================================================ Obras de Kardec (personagens-tipo)
		p("cetico", "O Visitante Cético", "o_que_e_o_espiritismo", "cap. I, 2º diálogo").terra("casa_kardec", "Casa de Allan Kardec").papel("Visitante de dúvida sincera")
				.jogo("O livro o chama apenas de \"o Cético\"; rosto e roupa são do jogo.")
				.falas("Bom dia. Vim com dúvidas e um caderno. Disseram que aqui as duas coisas são bem-vindas.",
						"Não acredito nem desacredito: quero compreender. Parece que pouca gente faz questão da diferença.",
						"Pedi para ver um fenômeno. Sugeriram que eu estudasse primeiro, para saber o que estaria vendo. É razoável, admito.",
						"Já vi truque de salão. Por isso gosto quando me dizem: desconfie, examine, compare.",
						"Saio daqui sem estar convencido de tudo. Mas saio com perguntas melhores.")
				.pergunta("Alguém diz: \"acredite porque estou mandando\". O que você acha?",
						op("Se a pessoa é importante, acredito.", "Importância não é argumento. Eu pediria as razões, com educação."),
						op("Peço as razões e tiro minhas conclusões.", "É o que faço. Uma ideia boa não tem medo de pergunta."),
						op("Descarto tudo, sem ouvir.", "Aí eu seria apenas um crente às avessas. Prefiro ouvir e pesar."))
				.ensina("Dúvida sincera é bem-vinda: estudar antes de julgar, e nada de fé cega.", "O que é o Espiritismo, cap. I, 2º diálogo; O Evangelho segundo o Espiritismo, cap. XIX, item 7");

		p("critico", "O Crítico", "o_que_e_o_espiritismo", "cap. I, 1º diálogo").terra("casa_kardec", "Casa de Allan Kardec").papel("Visitante com opinião pronta")
				.jogo("O livro o chama apenas de \"o Crítico\"; rosto e roupa são do jogo.")
				.falas("Hum! Vim ver isso de perto. Meu artigo contra já está escrito; falta só a visita.",
						"Se li os livros? Folheei. Quer dizer, vi a capa. Um crítico experiente percebe pela capa.",
						"Querem que eu estude antes de opinar! Imagine se essa moda pega nos jornais.",
						"Ninguém tentou me convencer à força. Confesso que isso estragou o melhor parágrafo do meu artigo.",
						"Talvez eu leia o primeiro capítulo. Só para criticar com mais precisão, naturalmente.")
				.pergunta("Diga você: posso criticar um livro que não li?",
						op("Pode, se todo mundo está criticando.", "Ah, obrigado! Embora... se todos fizerem como eu, ninguém terá lido. Isso me preocupa um pouco."),
						op("Pode dizer a sua impressão, mas crítica séria pede leitura.", "Que resposta inconveniente. E justa. Vou anotar, sem citar a fonte."),
						op("Não pode falar nada, nunca.", "Exagero! Tenho direito à opinião. Só me falta, digamos, o fundamento dela."))
				.ensina("Para julgar com seriedade é preciso conhecer; ninguém é obrigado a crer.", "O que é o Espiritismo, cap. I, 1º diálogo");

		p("padre", "O Padre Visitante", "o_que_e_o_espiritismo", "cap. I, 3º diálogo").terra("casa_kardec", "Casa de Allan Kardec").papel("Sacerdote em diálogo respeitoso")
				.jogo("O livro o chama apenas de \"o Padre\"; rosto e roupa são do jogo. Ele continua com a sua fé, e isso é respeitado.")
				.falas("A paz do Senhor. Vim conversar, e fui recebido com uma cadeira e um café.",
						"Discordamos em vários pontos. Mesmo assim, a conversa não azedou. Isso já é raro nestes tempos.",
						"Perguntei se queriam tirar os meus fiéis. Responderam que quem está bem na sua fé deve ficar nela.",
						"Concordamos sem esforço numa coisa: a caridade não espera o fim do debate.",
						"Volto para a minha paróquia com a minha fé e um conhecido a mais.")
				.pergunta("Você visita a casa de alguém de outra religião. Como se comporta?",
						op("Aproveito para mostrar os erros dela.", "A hospitalidade merece melhor pagamento. Se houver perguntas, conversaremos."),
						op("Respeito os costumes da casa e converso com sinceridade.", "Assim me trataram aqui. Convicção e gentileza cabem na mesma sala."),
						op("Não vou: é melhor cada um no seu canto.", "Você é livre. Mas perderia, talvez, um bom vizinho."))
				.ensina("Respeito a todas as crenças: o Espiritismo não pede que ninguém abandone a sua fé.", "O que é o Espiritismo, cap. I, 3º diálogo; O Livro dos Espíritos, q. 838 a 842");

		p("senhora_discreta", "A Senhora Discreta", "o_evangelho_segundo_o_espiritismo", "cap. XIII, item 4").terra("mansao", "Mansão do Caminho").papel("Quem ajuda em segredo")
				.jogo("O livro a descreve numa pequena história, sem nome; a visita à Mansão é do jogo.")
				.falas("Bom dia. Prefiro não dizer o meu nome, se não se importa. Não é mistério, é cuidado.",
						"Visito famílias que passam aperto e têm vergonha de contar. Vou de roupa simples, para não constranger.",
						"Levo minha filha comigo quando posso. Ela ainda não tem o que dar, então costura. Dar o próprio tempo é dar de verdade.",
						"Se me agradecem em público, mudo de assunto. A gratidão deles não é enfeite meu.",
						"Quando puder, ofereça também trabalho e escuta. A esmola passa; a dignidade fica.")
				.pergunta("Você percebe que um vizinho passa necessidade, mas ele não pede ajuda. O que faz?",
						op("Conto a todos, para juntar doações.", "A intenção é boa, mas ele pode se envergonhar. Procure ajudar sem expor o nome dele."),
						op("Deixo algo de que ele precise, sem dizer que fui eu.", "É o jeito mais leve de dar. Há um embrulho sem nome que serve bem para isso."),
						op("Espero ele pedir.", "Muitos nunca pedem. Um bom olhar chega antes do pedido."))
				.ensina("Ajudar sem humilhar e sem plateia.", "O Evangelho segundo o Espiritismo, cap. XIII, itens 3 e 4");
	}

	// ---------------------------------------------------------------- Consultas

	public static Personagem get(String id) {
		return id == null ? null : TODOS.get(id);
	}

	public static List<Personagem> todos() {
		return List.copyOf(TODOS.values());
	}

	public static List<Personagem> doPlano(Plano plano) {
		return TODOS.values().stream().filter(p -> p.plano() == plano).toList();
	}

	public static List<Personagem> daObra(String obra) {
		return TODOS.values().stream().filter(p -> p.obra().equals(obra)).toList();
	}

	/** Obras com personagem, na ordem do catálogo de personagens. */
	public static List<String> obras() {
		Set<String> s = new LinkedHashSet<>();
		TODOS.values().forEach(p -> s.add(p.obra()));
		return new ArrayList<>(s);
	}

	public static String titulo(String obra) {
		Catalogo.Obra o = Catalogo.get(obra);
		return o == null ? obra : o.titulo();
	}
}
