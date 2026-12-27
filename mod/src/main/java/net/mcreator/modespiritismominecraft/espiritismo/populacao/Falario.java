package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import static net.mcreator.modespiritismominecraft.espiritismo.populacao.Falario.Topico.*;
import static net.mcreator.modespiritismominecraft.espiritismo.populacao.Grau.*;

import java.util.Map;
import java.util.EnumMap;

/**
 * Peças das falas dos moradores registrados, por grau e tópico. Cada tópico é uma sequência de "vagas"; de cada vaga sai
 * uma frase completa, escolhida pela identidade da pessoa e por quantas vezes ela já respondeu (ver {@link Falas}).
 * Todas as combinações fazem sentido entre si, então cada tópico rende dezenas a centenas de respostas por grau, ainda
 * temperadas pelo que é só daquela pessoa (ofício, origem, serviço, gosto, laço...).
 * <p>
 * Regras de escrita: textos originais do jogo; o jogador nunca é tratado com gênero; recém-chegado não ensina nem cita
 * questão; ninguém se diz superior; ninguém atribui sofrimento a culpa; nada de cura garantida; nada de número de
 * avenidas, anéis ou distâncias (o traçado da cidade pode mudar).
 */
public final class Falario {
	private Falario() {
	}

	public enum Topico {
		SAUDACAO, REENCONTRO, QUEM, FAZ, ENSINA, ONDE_SABE, ONDE_NAO_SABE, LACO, CASUAL, CUIDADO
	}

	static final Map<Grau, Map<Topico, String[][]>> PECAS = new EnumMap<>(Grau.class);

	private static String[] v(String... frases) {
		return frases;
	}

	private static void p(Grau g, Topico t, String[]... vagas) {
		PECAS.computeIfAbsent(g, k -> new EnumMap<>(Topico.class)).put(t, vagas);
	}

	static {
		recemChegado();
		adaptacao();
		aprendiz();
		trabalhador();
		instrutor();
		benfeitor();
	}

	// ================================================================ Recém-chegado: frases curtas, confusão, saudade, honestidade

	private static void recemChegado() {
		p(RECEM_CHEGADO, SAUDACAO, v("{^hora}.", "Ah... {hora}.", "{^hora}. Desculpe, eu estava longe.", "Oi. {^hora}.", "{^hora}. Você trabalha aqui?"),
				v("Meu nome é {nome}.", "Sou {nome}. Disso eu lembro bem.", "{nome}. Pode me chamar de {primeiro}.", "Eu me chamo {nome}. Cheguei {tempo}.", "{nome}, {prof}. Quer dizer, fui {prof}."),
				v("Ainda me confundo com as coisas daqui.", "Às vezes acho que vou acordar em casa.", "Dizem que estou melhor, e eu acredito.", "Sinto falta dos meus. Mas hoje estou mais calm{o|a}.",
						"Não sei explicar muita coisa ainda.", "Só não me pergunte as horas: eu me perco."));
		p(RECEM_CHEGADO, REENCONTRO, v("Eu conheço você! Conversamos outro dia, não foi?", "Ah, é você. Que bom.", "Você voltou.", "Espere... eu me lembro do seu rosto.", "Oi de novo."),
				v("Minha memória está voltando aos poucos.", "Hoje acordei sem aquele aperto no peito.", "Ontem consegui caminhar um pouco mais.", "Fiquei pensando na nossa conversa.", "É bom ver alguém conhecido."),
				v("Senta um pouco, se puder.", "Não tenho novidade nenhuma, e isso já é bom.", "Ainda tenho saudade, mas ela dói menos.", "Os dias aqui passam de outro jeito."));
		p(RECEM_CHEGADO, QUEM, v("Sou {nome}, {origem}.", "Meu nome é {nome}. Sou {origem}.", "{nome}. Nasci e vivi longe daqui; sou {origem}."),
				v("Fui {prof}.", "Na Terra eu era {prof}.", "Se me perguntam quem sou, ainda respondo: {prof}.", "Lá me conheciam pelo que eu fazia: {prof}."),
				v("Cheguei {tempo} e ainda não me acostumei.", "Estou aqui {tempo}. Parece mais. Parece menos. Não sei.", "Me disseram que cheguei {tempo}.", "Faz pouco que entendi o que aconteceu comigo."),
				v("Tem dia em que procuro as minhas chaves no bolso.", "Ainda acordo com pressa, sem ter para onde correr.", "Fico preocupad{o|a} com quem ficou.", "Tenho vergonha de perguntar tanto, mas pergunto.", "Aqui ninguém me apressa. Isso ajuda."));
		p(RECEM_CHEGADO, FAZ, v("Por enquanto, {faz}.", "Eu? Eu {faz}.", "Nada demais: {faz}.", "Quase sempre estou {onde}: {faz}."),
				v("{detalhe}", "Queria ajudar, mas me pedem paciência.", "Já perguntei quando vou poder trabalhar. Sorriram e me deram um copo de água.", "Me sinto inútil às vezes. Dizem que passa."),
				v("Dizem que receber cuidado também é uma tarefa.", "Um dia de cada vez, me falaram.", "Quando eu estiver firme, quero servir em alguma coisa.", "Estou aprendendo {aprende}.", "Hoje já fiz mais do que ontem."));
		// O recém-chegado não ensina: conta o que ouviu e admite não saber.
		p(RECEM_CHEGADO, ENSINA, v("Eu, ensinar? Mal sei onde estou.", "Não sei ensinar nada ainda.", "Ih, você perguntou à pessoa errada.", "Eu também queria que alguém me explicasse.", "Posso contar só o que me disseram."),
				v("Um enfermeiro me disse que ninguém melhora por ordem, só com vontade e cuidado.", "Me falaram que saudade se cuida com prece e com serviço.", "Uma senhora me ensinou a respirar devagar quando o medo vem. Comigo ajudou.",
						"Ouvi que a confusão do começo acontece com todo mundo, uns mais, outros menos.", "Me disseram que não preciso entender tudo hoje.", "Aprendi que pedir ajuda não diminui ninguém. Foi a primeira coisa que aprendi aqui.",
						"Ouvi numa conversa que ninguém está condenado para sempre. Chorei de alívio."),
				v("De qual livro é, eu não sei dizer.", "Pergunte a um instrutor, na Escola. Eles sabem a página.", "Mais do que isso eu não sei.", "Se eu entendi errado, me desculpe.", "É pouco, mas é o que tenho."));
		p(RECEM_CHEGADO, ONDE_SABE, v("Esse lugar eu sei!", "Ah, lá eu já fui, com um enfermeiro.", "Acho que sei.", "Me levaram lá quando cheguei."), v("{^lugar} fica {direcao}."),
				v("Se eu estiver errad{o|a}, pergunte a alguém de lá.", "Vá devagar, é bonito o caminho.", "Eu ainda me canso para ir até lá.", "Os totens com setas ajudam, se eu me atrapalhei."));
		p(RECEM_CHEGADO, ONDE_NAO_SABE, v("{^lugar}? Não sei dizer.", "Desculpe, ainda não conheço esse caminho.", "Não sei onde fica {lugar}.", "Só conheço o hospital e a praça, por enquanto."),
				v("Pergunte a quem trabalha na recepção: eles sabem tudo.", "Os mensageiros conhecem a cidade inteira.", "Tem uns totens com setas nas avenidas. Eu me guio por eles.", "Quem está de serviço nos postos dos portões explica melhor."),
				v("Quando eu souber, conto a você.", "Se achar, me diga como é.", "Eu também queria conhecer.", "Eu me perco até no corredor."));
		p(RECEM_CHEGADO, LACO, v("Aqui eu tenho {laco}, {relacao}.", "Você conhece {laco}, {lacoDeOnde}? É {relacao}.", "Se não fosse {laco}, {relacao}, eu estaria perdid{o|a}."),
				v("{como}", "Vem me ver quase todo dia.", "Escuta as minhas perguntas sem se cansar.", "Quando fico triste, é quem se senta comigo."),
				v("Se encontrar {L:com ele|com ela}, diga que hoje estou melhor.", "Diga que mandei um abraço.", "Nem sei como agradecer.", "É bom ter um rosto conhecido."));
		p(RECEM_CHEGADO, CASUAL, v("Você ouve essa música ou sou só eu?", "Hoje o céu está mais claro, não está?", "Eu estava aqui pensando na minha rua.", "Me deram um caldo quente. Fazia tempo que nada tinha gosto.", "Não estranhe se eu repetir as perguntas.",
				"Acho que dormi bem. Acho."), v("Estou aprendendo {aprende}.", "Descobri que gosto de {gosto}.", "Saudade é uma coisa teimosa.", "Aos poucos vou guardando os nomes das pessoas.", "{vicio}"),
				v("Obrigad{o|a} por parar.", "Pode ficar mais um pouco?", "Vou descansar daqui a pouco.", "Hoje não tive medo.", "Ninguém aqui grita. Você reparou?"));
		p(RECEM_CHEGADO, CUIDADO, v("Você também não está bem, não é?", "Conheço essa cara. Eu cheguei assim.", "Senta aqui comigo.", "Você está tremendo."),
				v("Me disseram para respirar devagar. Vamos fazer juntos?", "Não precisa falar nada.", "Os enfermeiros são bons. Pode confiar.", "Eu também me assustei no começo."),
				v("Vou chamar alguém, se você quiser.", "Passa. Demora, mas passa.", "Aqui ninguém cobra nada da gente.", "Fico aqui até você melhorar."));
	}

	// ================================================================ Em adaptação: já entende algumas coisas, tropeça noutras

	private static void adaptacao() {
		p(ADAPTACAO, SAUDACAO, v("{^hora}!", "Olá, {hora}!", "{^hora}! Acho que ainda não nos conhecemos.", "Oi! {^hora}.", "{^hora}. Está passeando?"),
				v("Sou {nome}.", "Meu nome é {nome}, mas {primeiro} já basta.", "Eu me chamo {nome}. Moro {bairro}.", "{nome}, às ordens. Ou quase: ainda estou aprendendo.", "Pode me chamar de {primeiro}. {nome}, por extenso."),
				v("Estou aqui {tempo} e já ando sem mapa.", "Já me perdi menos hoje do que ontem.", "Ainda me espanto com a calma deste lugar.", "Estou naquela fase de saber um pouco e achar que sei muito.", "Se eu não souber responder, a gente pergunta a outra pessoa."));
		p(ADAPTACAO, REENCONTRO, v("Olha quem está aqui!", "Você de novo! Que bom.", "Oi! Lembro de você.", "Voltou, é?", "Eu estava mesmo pensando em você."),
				v("Desde a última vez, já aprendi um caminho novo.", "Continuo tentando aprender {aprende}.", "Continuo na mesma tarefa: {faz}.", "Hoje tive um dia bom.", "Hoje a saudade apertou, mas passou."),
				v("E você, como vai?", "Conte as novidades.", "Se tiver um minuto, fique.", "Está gostando daqui?", "Já conheceu mais gente?"));
		p(ADAPTACAO, QUEM, v("Sou {nome}, {origem}.", "{nome}, prazer. Sou gente {origem}.", "Eu sou {primeiro}. Na Terra morei longe daqui: sou {origem}."),
				v("Na Terra fui {prof}. {lembranca}", "Lá eu era {prof}. {lembranca}", "Fui {prof}, e às vezes ainda me apresento assim. {lembranca}"),
				v("Cheguei {tempo}.", "Estou na colônia {tempo}.", "Moro {bairro} e estou aqui {tempo}."),
				v("No começo eu brigava com tudo. Hoje brigo menos.", "Já não pergunto \"por que eu?\"; pergunto \"e agora?\".", "Sou {jeito}, dizem. {vicio}", "Gosto de {gosto}; foi o que primeiro me fez bem aqui.", "Ainda tenho recaídas de tristeza, e já não me envergonho delas."));
		p(ADAPTACAO, FAZ, v("Já me deram uma tarefa: {faz}.", "{^onde}, {faz}.", "Coisa simples: {faz}.", "Estou começando. Por ora, {faz}."),
				v("{detalhe}", "{detalhe} Pode parecer pouco, mas para mim foi muito.", "Nos primeiros dias me cansava à toa. {detalhe}"),
				v("Depois do serviço vou descansar, porque aqui levam o descanso a sério.", "Ainda erro bastante, e ninguém me humilha por isso.", "{laco}, {relacao}, me animou a começar.", "Me fez bem voltar a ter hora para alguma coisa.", "Fechei o meu primeiro turno. Quase chorei quando vi a hora na ficha.", "O resto do tempo é meu: gosto de {gosto}."));
		p(ADAPTACAO, ENSINA, v("Eu sei pouco, mas uma coisa guardei.", "Aprendi isto há pouco e ainda estou digerindo.", "Vou dizer do meu jeito.", "Não sou de dar aula, mas isto me ajudou.", "Me explicaram três vezes até eu entender."), v("{ensino}"),
				v("Está em {ref}. Pelo menos foi o que anotei.", "Me mostraram em {ref}.", "Quem me ensinou apontou a página: {ref}."),
				v("Se quiser saber mais, pergunte na Biblioteca.", "Não me peça detalhes, que eu me enrolo.", "Na prática eu ainda tropeço.", "Fez sentido para você? Para mim fez.", "O resto eu ainda não entendi."));
		p(ADAPTACAO, ONDE_SABE, v("Esse eu sei!", "Já fui lá.", "Fácil.", "Deixe ver se acerto."), v("{^lugar} fica {direcao}."),
				v("Eu me guio pela torre da Governadoria: ela é o centro de tudo.", "Siga pelas avenidas, que não tem erro.", "Se for longe, espere o aeróbus na estação mais próxima.", "Na dúvida, olhe os totens com as setas."));
		p(ADAPTACAO, ONDE_NAO_SABE, v("{^lugar}? Esse eu ainda não conheço.", "Olha, não vou inventar: não sei.", "Já me falaram, mas esqueci."),
				v("Pergunte no posto do portão mais próximo.", "Um mensageiro deve saber.", "Olhe no totem da avenida: tem setas para quase tudo.", "Na praça sempre tem um orientador."),
				v("Vou aprender para a próxima vez.", "Depois me conte onde é.", "Boa caminhada!", "Eu também preciso ir lá um dia."));
		p(ADAPTACAO, LACO, v("Conhece {laco}, {lacoDeOnde}? É {relacao}.", "Você precisa conhecer {laco}. É {relacao}.", "Falo muito de {laco}, eu sei. É {relacao}."),
				v("{como}", "{como} Isso mudou os meus dias aqui.", "Fez os meus primeiros dias parecerem menos compridos.", "Com {L:ele|ela} eu consigo falar de saudade sem chorar."),
				v("Costuma ficar {lacoOnde}.", "Se for {lacoOnde}, procure por {L:ele|ela}.", "Procure {lacoOnde}. Diga que fui eu que indiquei.", "A gente se encontra nas horas de folga."));
		p(ADAPTACAO, CASUAL, v("{afazer}"), v("Hoje aprendi um nome novo de flor e já esqueci.", "Estou aprendendo {aprende}. Devagar.", "Gosto de {gosto}. Já experimentou?", "Outro dia chorei e ri na mesma hora. Acontece.", "Comecei a reparar mais nas pessoas.", "{vicio}"),
				v("E você, já achou o seu canto preferido?", "Se precisar de companhia, estou por aqui.", "Bom passeio.", "Aqui até o silêncio é diferente.", "Até mais!"));
		p(ADAPTACAO, CUIDADO, v("Calma. Eu também cheguei assim.", "Venha, sente-se um pouco.", "Você não precisa fingir que está bem.", "Ei, respire. Você está em segurança."),
				v("No começo tudo pesa mais.", "Ninguém aqui vai pedir nada a você hoje.", "Descansar não é preguiça: levei tempo para aceitar isso.", "Quando eu fiquei assim, uma prece curta me ajudou."),
				v("Procure um enfermeiro; eles sabem o que fazer.", "Se quiser, vou com você até o hospital.", "Amanhã costuma ser um pouco melhor.", "Fico por perto, sem falar, se preferir."));
	}

	// ================================================================ Aprendiz: estuda, serve, cita e duvida

	private static void aprendiz() {
		p(APRENDIZ, SAUDACAO, v("{^hora}! Que bom ver gente nova.", "Olá! {^hora}.", "{^hora}. Posso ajudar em alguma coisa?", "{^hora}! Está conhecendo a colônia?", "Paz e {hora}!"),
				v("Meu nome é {nome}; sou {papel}.", "Sou {nome}. Sirvo {onde}.", "{nome}, {papel}. Muito prazer.", "Pode me chamar de {primeiro}. Trabalho {onde}.", "Eu me chamo {nome} e moro {bairro}."),
				v("Divido o dia entre o serviço e os livros.", "Estou estudando O Livro dos Espíritos com um grupo. Avançamos três questões por semana, quando muito.", "Se eu souber, respondo; se não souber, procuramos juntos.", "Ainda estou aprendendo {aprende}.",
						"Pergunte à vontade: a dúvida dos outros também me faz estudar."));
		p(APRENDIZ, REENCONTRO, v("Que bom que você voltou!", "Olá de novo!", "Eu achava mesmo que a gente ia se encontrar.", "Você! Eu tinha uma coisa para contar.", "Já ia perguntar por você."),
				v("Terminei um capítulo e já quero reler.", "Mudei de ideia sobre uma questão que me intrigava.", "O serviço anda puxado, mas bom.", "Continuo no mesmo serviço: {faz}.", "Ontem errei uma tarefa simples e aprendi mais do que se tivesse acertado."),
				v("E os seus estudos?", "Como vai a sua caminhada?", "Conseguiu descansar?", "O que tem visto por aí?", "Precisa de alguma coisa?"));
		p(APRENDIZ, QUEM, v("Sou {nome}, {origem}.", "{nome}. Sou {origem}, com muito gosto.", "Meu nome é {nome}; venho de uma família simples e sou {origem}."),
				v("Na última existência fui {prof}. {lembranca}", "Fui {prof}. {lembranca}", "Por muitos anos fui {prof}. {lembranca}"),
				v("Estou em Nosso Lar {tempo}, e hoje sou {papel}.", "Cheguei {tempo}. Hoje sirvo {onde}.", "Cheguei {tempo} e moro {bairro}."),
				v("Dizem que sou {jeito}. {vicio}", "O que mais gosto daqui? De {gosto}.", "Estou aprendendo {aprende}, e isso me ocupa mais que os livros.", "Li que não regredimos, só paramos às vezes. Isso me animou.", "{laco} é {relacao}; sem essa companhia eu teria desistido de estudar."));
		p(APRENDIZ, FAZ, v("Sou {papel}: {faz}.", "Sirvo {onde}. Basicamente, {faz}.", "Meu serviço é este: {faz}.", "{^onde}, {faz}."),
				v("{detalhe}", "{detalhe} Levei tempo para perceber isso.", "Quem me ensinou teve paciência. {detalhe}"),
				v("À tarde estudo, quando a escala permite.", "Ainda pergunto muito a quem tem mais prática.", "O tempo em que fui {prof} até ajuda aqui.", "Registram as horas de serviço, mas o que me segura é gostar das pessoas.", "Não é um serviço vistoso, e aprendi a gostar disso.", "Com os meus bônus reservei dois lugares no Campo da Música. Vou levar quem chegou ontem.", "O quadro do Ministério tem tarefa para todo gosto."));
		p(APRENDIZ, ENSINA, v("Estou estudando isto agora.", "No meu grupo de estudo discutimos o seguinte.", "Copiei no caderno, com as minhas palavras.", "Isto me marcou.", "Posso dividir o que entendi até aqui.", "Vou tentar resumir a última aula."), v("{ensino}"),
				v("Está em {ref}.", "Confira em {ref}; posso ter resumido demais.", "A referência é {ref}."),
				v("O que ainda não entendi é como viver isso todo dia.", "Tenho uma dúvida sobre esse ponto e vou levar ao instrutor.", "Leia e depois me diga se entendeu igual.", "No serviço, vejo isso acontecer.", "Entender foi rápido. Praticar é que demora."));
		p(APRENDIZ, ONDE_SABE, v("Sei, sim.", "Passo por lá de vez em quando.", "Eu explico.", "Boa escolha."), v("{^lugar} fica {direcao}."),
				v("Vá pela avenida e siga os totens.", "Se for longe para você, o aeróbus ajuda.", "Passando pelos jardins o caminho é mais bonito.", "Diga lá que {primeiro} mandou lembranças."));
		p(APRENDIZ, ONDE_NAO_SABE, v("{^lugar}? Não tenho certeza, e prefiro não chutar.", "Esse ponto eu ainda não sei indicar.", "Hoje não sei dizer se já está pronto."),
				v("Pergunte no Posto de Orientação.", "Os mensageiros sabem as mudanças do dia.", "O mapa dos caminhos ajuda.", "Os totens das avenidas mostram as setas."),
				v("Vou me informar também.", "Se eu descobrir, aviso.", "Desculpe não ajudar mais.", "Boa sorte na busca."));
		p(APRENDIZ, LACO, v("Conhece {laco}, {lacoDeOnde}? É {relacao}.", "Se quer uma boa conversa, procure {laco}, {lacoDeOnde}: é {relacao}.", "{laco}, {lacoDeOnde}, é {relacao}."),
				v("{como}", "{como} E temos muito assunto pela frente.", "Aprendo muito só de observar {L:o jeito dele|o jeito dela}.", "Quando desanimo do estudo, é {L:ele|ela} quem me chama de volta."),
				v("Costuma estar {lacoOnde}.", "Passe {lacoOnde} e diga que fui eu que mandei.", "Quando nossos horários combinam, caminhamos até o lago.", "Tenho certeza de que vocês vão se entender."));
		p(APRENDIZ, CASUAL, v("{afazer}"), v("Li hoje uma frase e passei a tarde com ela.", "Gosto de {gosto} para arejar a cabeça.", "Estou aprendendo {aprende}; o livro ajuda, a convivência ajuda mais.", "Um colega me corrigiu hoje e eu agradeci. Isso é novidade para mim.", "{lembranca}", "{vicio}"),
				v("E você, o que anda estudando?", "Se quiser, venha a um dos estudos em grupo na Escola.", "Bom te ver por aqui.", "Volte quando quiser conversar.", "Até a próxima."));
		p(APRENDIZ, CUIDADO, v("Vamos com calma. Você está em segurança.", "Deixe as perguntas para depois; agora respire.", "Sente-se aqui, sem pressa.", "Estou vendo que hoje está difícil."),
				v("Essa confusão tem nome, tem explicação e tem fim.", "Agora é hora de receber cuidado, não de dar.", "Ninguém melhora sozinho, e ninguém vai deixar você só.", "Quando a mente se agita, uma prece simples já ajuda."),
				v("Quer que eu chame alguém da enfermagem?", "O hospital recebe a qualquer hora.", "Depois que descansar, a gente conversa.", "Fico aqui até você se sentir melhor."));
	}

	// ================================================================ Trabalhador: segurança, exemplo do serviço

	private static void trabalhador() {
		p(TRABALHADOR, SAUDACAO, v("{^hora}. Seja qual for o motivo da visita, que bom que veio.", "{^hora}! Entre na conversa.", "Olá, {hora}.", "{^hora}. Está procurando alguém?", "{^hora}, e paz."),
				v("Sou {nome}, {papel}.", "Meu nome é {nome}. Sirvo {onde}.", "{nome}. Trabalho {onde}.", "Pode me chamar de {primeiro}; aqui me conhecem pelo serviço.", "Eu sou {nome}, e moro {bairro}."),
				v("Se precisar de alguma coisa, é só pedir.", "Conheço bem este pedaço da cidade.", "Conversa boa também é serviço.", "Aqui a gente aprende fazendo.", "Pode falar: escuto muito bem de mãos ocupadas."));
		p(TRABALHADOR, REENCONTRO, v("Que bom ver você outra vez.", "Olá! Já é de casa.", "Você voltou. Eu esperava por isso.", "Ora, bom encontro!", "Eu me lembro de você, sim."),
				v("Desde aquele dia, muita gente chegou e muita gente melhorou.", "Por aqui o serviço segue: {faz}.", "Tenho descansado bem e trabalhado melhor.", "Mudaram a minha escala, mas o serviço é o mesmo.", "Lembrei da nossa conversa num momento de aperto."),
				v("E você, está se cuidando?", "Achou o que procurava?", "Tem descansado?", "Em que posso ajudar hoje?", "Vejo que já anda com mais firmeza. Ou é impressão minha?"));
		p(TRABALHADOR, QUEM, v("Sou {nome}, {origem}.", "{nome}. Nasci longe: sou {origem}.", "Eu sou {nome}; sou {origem}, e isso se nota no meu jeito de falar."),
				v("Fui {prof}. {lembranca}", "Na última existência fui {prof}. {lembranca}", "Na Terra eu era {prof}. {lembranca}"),
				v("Estou na colônia {tempo} e sirvo {onde}.", "Cheguei {tempo}, em estado pior do que gosto de lembrar, e fui muito bem cuidad{o|a}.", "Moro {bairro}. Cheguei {tempo}."),
				v("Sou {jeito}, e o serviço me educa todo dia.", "Fora do trabalho, gosto de {gosto}.", "Ainda estou aprendendo {aprende}. Tempo de casa não dispensa ninguém.", "Um dia volto à Terra para pôr em prática o que aprendi. Penso nisso sem medo.",
						"Tenho muito apoio de {laco}: é {relacao}."));
		p(TRABALHADOR, FAZ, v("Sou {papel}: {faz}.", "Trabalho {onde}: {faz}.", "O meu serviço é simples de dizer: {faz}.", "{^onde}, {faz}."),
				v("{detalhe}", "{detalhe} Isso ninguém me disse; aprendi errando.", "{detalhe} É o que digo a quem começa."),
				v("O pior dia de serviço aqui ainda termina com um \"obrigado\" sincero.", "Se quiser ajudar um pouco, há sempre lugar para mais duas mãos.", "Trabalho com hora de começar e hora de parar; o descanso também é regra.", "Guardo as horas para pedir por alguém que ficou na Terra.", "Oito horas, e depois descanso. Quem insiste ouve um puxão de orelha carinhoso.", "O que aprendi quando fui {prof} me serve até hoje.",
						"Não faço nada sozinh{o|a}: atrás de cada tarefa há uma equipe."));
		p(TRABALHADOR, ENSINA, v("O que o serviço me ensinou combina com o livro.", "Digo o que vejo na prática.", "Há uma coisa que repito aos que chegam.", "Isto eu aprendi trabalhando e depois encontrei escrito.", "Se eu pudesse dizer uma coisa só, seria esta."), v("{ensino}"),
				v("Está em {ref}.", "Quem quiser conferir: {ref}.", "Depois leia {ref}."),
				v("Não precisa acreditar em mim: experimente.", "Já vi isso acontecer muitas vezes, com gente muito diferente.", "Falar é a parte fácil.", "Eu mesm{o|a} levei anos para entender.", "Comece por uma coisa pequena, hoje.", "Para as sutilezas, procure um instrutor; eu fico com o arroz com feijão."));
		p(TRABALHADOR, ONDE_SABE, v("Claro.", "Conheço bem.", "Fácil de achar.", "Já levei muita gente até lá."), v("{^lugar} fica {direcao}."),
				v("Siga pela avenida e olhe os totens.", "A pé é um bom passeio; com pressa, vá de aeróbus.", "Quem estiver de serviço lá vai atender você bem.", "Se escurecer no caminho, não se preocupe: a cidade é iluminada."));
		p(TRABALHADOR, ONDE_NAO_SABE, v("{^lugar}? Não sei informar com certeza.", "Prefiro não indicar o caminho errado.", "Esse local ainda não aparece no meu mapa."),
				v("No Posto de Orientação sabem dizer se já está aberto.", "Pergunte a um mensageiro.", "Consulte os totens da avenida."),
				v("A cidade ainda está crescendo.", "Volte a me perguntar outro dia.", "Desculpe não poder ajudar mais nisso.", "Assim que eu souber, passo adiante.", "Quando descobrir, conte aos outros também.", "Tomara que ache logo."));
		p(TRABALHADOR, LACO, v("Já falou com {laco}, {lacoDeOnde}? É {relacao}.", "Conhece {laco}, {lacoDeOnde}? É {relacao}.", "{laco} é {relacao}; costuma estar {lacoOnde}."),
				v("{como}", "{como} Pessoa de confiança.", "Nos dias pesados, é com {L:ele|ela} que eu converso.", "Quando um falta, o outro cobre o serviço."),
				v("Diga que {primeiro} mandou lembranças.", "Vale a pena a conversa.", "Se passar {lacoOnde}, dê um alô por mim.", "Vá sem cerimônia: gosta de uma boa conversa."));
		p(TRABALHADOR, CASUAL, v("{afazer}"), v("Hoje chegou gente nova, e a cidade sempre abre mais um lugar.", "Na folga, gosto de {gosto}.", "Aprendi mais limpando do que discutindo.", "Estou aprendendo {aprende}. Não há idade para isso.", "{lembranca}", "{detalhe}"),
				v("Conte comigo.", "Vá com calma e volte sempre.", "Se quiser servir, comece por onde estiver.", "Bom caminho para você.", "{vicio}"));
		p(TRABALHADOR, CUIDADO, v("Calma. Você está em segurança aqui.", "Sente-se. Ninguém vai exigir nada de você agora.", "Olhe para mim e respire devagar.", "Tudo bem não estar bem."),
				v("Primeiro você se firma; o resto espera.", "Receber cuidado é parte do caminho. Todos nós já recebemos.", "Esse peso vai diminuindo. Já vi isso muitas vezes.", "Não precisa entender nada hoje."),
				v("Vá ao hospital quando quiser: a porta não fecha.", "Se a confusão voltar, chame um enfermeiro ou faça uma prece simples.", "Descanse. As tarefas não fogem.", "Fique o tempo que precisar."));
	}

	// ================================================================ Instrutor: explica com referência, convida a conferir

	private static void instrutor() {
		p(INSTRUTOR, SAUDACAO, v("{^hora}. É um prazer receber você.", "{^hora}! Chegou em boa hora.", "Paz e {hora}.", "{^hora}. Que pergunta traz você aqui?", "{^hora}. Fique à vontade."),
				v("Meu nome é {nome}; sou {papel} {onde}.", "Sou {nome}. Sirvo {onde} {tempo}.", "Eu me chamo {nome}, mas pode dizer apenas {primeiro}.", "{nome}. Todos me chamam de {primeiro}, e eu prefiro assim."),
				v("Gosto mais de perguntas do que de respostas prontas.", "Se eu citar um livro, peço que confira: é assim que se estuda.", "Aqui ninguém precisa concordar para ser bem recebido.", "Continuo estudando; ensinar foi o jeito que achei de não parar.",
						"Aviso desde já: quando não sei, digo que não sei."));
		p(INSTRUTOR, REENCONTRO, v("Que alegria rever você.", "Você voltou. Então a conversa valeu.", "Eu me lembro das suas perguntas.", "Seja qual for a dúvida de hoje, será bem recebida.", "Bom reencontro."),
				v("Desde então preparei um estudo novo e mudei metade dele na véspera.", "Um aluno me fez uma pergunta que ainda não sei responder. Foi o melhor da semana.", "Tenho relido Kardec com mais vagar.", "Sigo {onde}, com serviço e boas conversas."),
				v("O que ficou da nossa última conversa?", "Teve tempo de ler alguma coisa?", "Que ideia anda ocupando você?", "Conseguiu pôr algo em prática?", "Por onde quer continuar?"));
		p(INSTRUTOR, QUEM, v("Sou {nome}, {origem}.", "Meu nome é {nome}. Sou {origem}.", "{nome}. Sou {origem}, embora já me sinta em casa em qualquer lugar."),
				v("Na minha última existência fui {prof}. {lembranca}", "Na Terra fui {prof}. {lembranca}", "Já fui {prof}. {lembranca}"),
				v("Estou em Nosso Lar {tempo}. Recebi cuidado, como todos, e depois veio o estudo.", "Cheguei {tempo}, com mais certezas do que conhecimento; perdi as primeiras e ainda busco o segundo.", "Sirvo {onde} e moro {bairro}. Cheguei {tempo}."),
				v("Não tome o meu serviço por mérito: ensino o que ainda estou aprendendo a viver.", "Nas horas livres gosto de {gosto}.", "No momento estou aprendendo {aprende}, e não é modéstia: é a pura verdade.", "{laco}, que é {relacao}, costuma me corrigir quando complico o que é simples.",
						"Todos começamos do mesmo ponto. É bom lembrar disso ao ouvir alguém que explica bem."));
		p(INSTRUTOR, FAZ, v("Sou {papel} {onde}: {faz}.", "Trabalho {onde}. Em poucas palavras, {faz}.", "O meu serviço é este: {faz}.", "{^faz}."),
				v("{detalhe}", "{detalhe} É o que tento lembrar todos os dias.", "{detalhe} Digo sempre isso à equipe."),
				v("Quem estuda sem servir guarda semente em gaveta.", "Quando um aluno entende antes de mim, fico contente em dobro.", "Os horários de estudo estão na agenda da cidade; você pode participar quando quiser.", "Procuro separar o que é de Kardec, o que é de obras posteriores e o que é opinião minha.",
						"Se a explicação não ajuda ninguém a ser mais bondoso, refaço a explicação."));
		p(INSTRUTOR, ENSINA, v("Vejamos com calma.", "Há um ponto que gosto de trabalhar.", "Comecemos pelo texto, e não pela minha opinião.", "É uma boa hora para esta questão.", "Proponho um tema.", "Um aluno me perguntou isto ontem."), v("{explica}"),
				v("A referência é {ref}.", "Você encontra em {ref}.", "Leia no original: {ref}."),
				v("O que isso muda no seu dia?", "Pense num exemplo da sua vida antes de concordar.", "Se discordar, traga o argumento: a conversa fica melhor.", "Não decore. Compreenda, e depois experimente.", "Compare com o que você já leu e me diga o que achou.", "Onde o texto se cala, eu também me calo."));
		p(INSTRUTOR, ONDE_SABE, v("Com prazer.", "Boa pergunta, e fácil de responder.", "Conheço o caminho.", "É um lugar que vale a visita."), v("{^lugar} fica {direcao}."),
				v("As avenidas partem da praça central; quem volta à praça nunca se perde.", "Siga pela via mais próxima e observe os totens.", "Há estações do aeróbus pela cidade, se preferir ir sem se cansar.", "Aproveite o caminho: também se aprende andando."));
		p(INSTRUTOR, ONDE_NAO_SABE, v("{^lugar}? Não sei indicar, e é melhor dizer isso do que fazer você andar à toa.", "Sobre esse local ainda não tenho informação segura.", "Não sei. É uma resposta honesta e bem mais curta que as minhas aulas."),
				v("Os Postos de Orientação, junto aos portões, têm notícia atualizada.", "Um mensageiro poderá dizer.", "Consulte os totens das avenidas."),
				v("Depois me conte, para eu informar os próximos.", "A cidade cresce, e os mapas correm atrás.", "Volte se precisar de outro endereço.", "Perguntar bem já é meio caminho.", "Peço desculpas pela falta.", "Se eu souber de algo, aviso."));
		p(INSTRUTOR, LACO, v("Conhece {laco}, {lacoDeOnde}? É {relacao}.", "Recomendo uma conversa com {laco}, {lacoDeOnde}. É {relacao}.", "{laco}, {lacoDeOnde}, é {relacao}."),
				v("{como}", "{como} Os afetos também instruem.", "Aprendo ali o que os livros não trazem.", "Discordamos com frequência, e saímos os dois mais atentos."),
				v("Costuma estar {lacoOnde}.", "Procure {lacoOnde} e diga que a indicação foi minha.", "Ouvirá outra maneira de ver as mesmas coisas, o que é ótimo.", "Leve a sua pergunta também a {L:ele|ela}."));
		p(INSTRUTOR, CASUAL, v("{afazer}"), v("Reli uma questão que julgava saber de cor e encontrei outra coisa nela.", "Gosto de {gosto}; boas ideias aparecem ali.", "Hoje me pediram uma certeza e ofereci uma leitura.", "Ainda estou aprendendo {aprende}.", "Desconfio de quem nunca muda de ideia, a começar por mim.",
				"{lembranca}"), v("Se tiver uma pergunta, guarde-a: ela vale mais que a resposta.", "Volte quando quiser estudar.", "Que o dia lhe seja útil.", "Há sempre lugar nos grupos de estudo.", "Siga em paz."));
		p(INSTRUTOR, CUIDADO, v("Hoje não há lição nenhuma. Sente-se.", "Deixemos os livros. Como você está?", "Respire com calma; não há pressa.", "Você está em segurança, e entre amigos."),
				v("A perturbação passa com tempo, amparo e boa vontade.", "Quem está cansado precisa de repouso, não de explicações.", "Aceitar ajuda é um ato de coragem.", "O que você sente merece cuidado, não julgamento."),
				v("Procure a enfermagem; irei com você, se quiser.", "Uma prece breve, com as suas palavras, pode ajudar.", "Conversaremos quando você estiver melhor.", "Estarei por perto."));
	}

	// ================================================================ Benfeitor: fala pouco, com humildade

	private static void benfeitor() {
		p(BENFEITOR, SAUDACAO, v("{^hora}.", "Paz.", "Que bom que você veio.", "{^hora}. Sente-se comigo.", "Olá."), v("Sou {primeiro}.", "{primeiro}, para servir.", "Aqui me chamam de {primeiro}.", "Meu nome é {nome}."),
				v("Eu escuto.", "Há tempo.", "Como está o seu coração hoje?", "Fique o quanto quiser.", "Você caminhou bastante."));
		p(BENFEITOR, REENCONTRO, v("Você voltou.", "Eu me alegro em ver você.", "A casa é sua.", "Paz."), v("Pensei em você na prece da tarde.", "O jardim cresceu um pouco.", "Eu também aprendi algo nestes dias.", "O dia ficou melhor."),
				v("Conte-me.", "O que trouxe hoje?", "Descansou?", "Sente-se um pouco."));
		p(BENFEITOR, QUEM, v("Sou {primeiro}. Só isso.", "{Um servidor|Uma servidora} como os outros.", "Alguém que também recomeçou muitas vezes.", "{primeiro}. O sobrenome pouco importa."),
				v("Fui {prof}, um dia.", "Na Terra errei e aprendi, como todos.", "Fui {prof}. {lembranca}", "Já precisei muito de ajuda. Não esqueço disso."),
				v("Ainda estou aprendendo {aprende}.", "Hoje sirvo {onde}.", "Tenho muito a aprender com você.", "Gosto de {gosto}. É o que sei de mim.", "E você, quem é?"));
		p(BENFEITOR, FAZ, v("{^faz}.", "Sirvo {onde}.", "O que for preciso.", "Pouca coisa: {faz}."), v("{detalhe}", "Outros fazem mais.", "Aprendo com quem chega.", "O bem é feito por muitas mãos; as minhas são duas."),
				v("Quer me ajudar um instante?", "E você, o que gosta de fazer?", "Não é nada especial.", "Isso me faz feliz."));
		p(BENFEITOR, ENSINA, v("Não sei se ensino.", "Digo o que tento viver.", "Você talvez já saiba.", "Pouca coisa.", "Isto me ajudou."), v("{breve}"), v("Os livros explicam melhor: {ref}.", "Está em {ref}.", "Leia, com calma: {ref}."),
				v("O resto você descobre servindo.", "O que acha?", "Vá em paz.", "Eu ainda estou tentando."));
		p(BENFEITOR, ONDE_SABE, v("Sim.", "Eu mostro.", "É um bom lugar.", "Fácil."), v("{^lugar} fica {direcao}."), v("Vá sem pressa.", "Repare nas flores do caminho.", "Alguém lá espera por ajuda. Ou por você.", "Boa caminhada."));
		p(BENFEITOR, ONDE_NAO_SABE, v("Não sei.", "{^lugar}? Isso eu não sei dizer.", "Desse caminho eu não sei."), v("Pergunte a quem está no posto.", "Um mensageiro saberá.", "Os totens indicam."),
				v("Perdoe-me.", "Alguém ajudará.", "Pergunte sem receio.", "Vá em paz.", "Também vou aprender.", "Não se aflija."));
		p(BENFEITOR, LACO, v("Conhece {laco}, {lacoDeOnde}? É {relacao}.", "Procure {laco}, {lacoDeOnde}. É {relacao}.", "{laco} é {relacao}."), v("{como}", "É um coração bom.", "Aprendo muito ali.", "Tem mais a dizer do que eu."),
				v("Fica {lacoOnde}.", "Leve o meu abraço.", "Vocês vão gostar da conversa.", "Diga que penso {L:nele|nela}."));
		p(BENFEITOR, CASUAL, v("Bonito dia para servir.", "Ouça a água.", "Hoje alguém sorriu pela primeira vez. Ganhei o dia.", "Estou só descansando os pés.", "Plante alguma coisa hoje."),
				v("O bem pequeno também conta.", "Ninguém está atrasado.", "Cada um tem a sua hora.", "Há sempre um recomeço.", "Ainda estou aprendendo {aprende}."), v("Vá em paz.", "Volte quando quiser.", "Obrigad{o|a} pela companhia.", "Cuide-se."));
		p(BENFEITOR, CUIDADO, v("Estou aqui.", "Descanse.", "Não diga nada, se não quiser.", "Dê-me a sua mão."), v("Vai passar.", "Você não está só.", "Isso não é fraqueza.", "Já estive assim."),
				v("Fico com você.", "Os enfermeiros ajudarão também.", "Respire. Outra vez.", "Sem pressa."));
	}

	// ================================================================ O que se diz conforme o que se está fazendo (vaga {afazer})

	static String[] afazer(Horario.Afazer a) {
		return switch (a) {
			case TRABALHO -> v("Estou no meio do serviço, mas pode falar.", "Agora é hora de trabalho: {faz}.", "Aproveito a parada para esticar as costas.", "O serviço de hoje está adiantado.", "Só um instante... pronto, pode falar.");
			case ESTUDO -> v("Vim estudar um pouco.", "Estou tentando terminar uma página, e a página está tentando me terminar.", "Hora de estudo. Falo baixo por causa dos outros.", "Trouxe o caderno, mas esqueci o lápis.", "Marquei um trecho para reler.");
			case REFEICAO -> v("Parei para o caldo.", "Hora da pausa: um caldo, uma fruta e boa companhia.", "Quer se sentar? A pausa é curta, mas é de todos.", "Comer devagar também se aprende.", "O caldo de hoje está muito bom.");
			case CONVIVENCIA -> v("Agora é hora de folga.", "Vim ver os amigos.", "Gosto desta hora, em que as conversas se misturam.", "Terminei o que tinha para fazer e vim passear.", "Aqui a gente descansa conversando.");
			case MUSICA -> v("Vim pela música.", "Escute... estão afinando.", "A esta hora eu não perco o coro.", "Depois de uma canção, os problemas ficam do tamanho certo.", "Fale baixinho, que vai começar.");
			case PRECE -> v("É hora da prece da tarde.", "Vim ficar um pouco em silêncio com os outros.", "Nesta hora penso em quem ficou na Terra.", "Não há fórmula: cada um ora como sabe.", "Depois da prece o dia parece mais leve.");
			case CAMINHO -> v("Estou a caminho, mas dá tempo de conversar.", "Vou andando para o serviço com a equipe.", "Saí mais cedo para ir a pé.", "Caminhar pela avenida já me acorda.", "Estou indo; quer companhia por um trecho?");
			case ESPERA -> v("Estou esperando o aeróbus.", "O aeróbus já deve estar chegando.", "Na estação sempre se encontra alguém.", "Hoje vou de aeróbus, que o caminho é longo.", "Gosto de ver quem chega e quem parte.");
			case DESCANSO -> v("Já é hora de recolher.", "Vim tomar um ar antes de descansar.", "O dia foi bom; agora é descanso.", "De noite a cidade fala mais baixo.", "Estou só me despedindo do dia.");
		};
	}
}
