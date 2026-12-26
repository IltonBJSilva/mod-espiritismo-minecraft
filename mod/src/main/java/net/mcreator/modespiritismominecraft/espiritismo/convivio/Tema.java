package net.mcreator.modespiritismominecraft.espiritismo.convivio;

/**
 * O que está pesando na vida de alguém. Regras de escrita: ninguém trata sofrimento como castigo; nada de cura ou
 * milagre prometido; conselho ajuda, mas quem decide é a pessoa; o jogador nunca é tratado com gênero.
 */
public enum Tema {
	IRMAO("aquela história com o seu irmão", "Faz dois anos que não falo com o meu irmão. Foi por causa da casa dos nossos pais. O pior é que já nem lembro direito quem gritou primeiro.",
			"Deve doer sentir falta de quem ainda está perto.", "Talvez você esteja esperando um pedido de desculpa que ele também espera.", "Mande um recado curto. Só pergunte como ele está.", "Dois anos por causa de uma casa? Que bobagem.",
			"Um recado curto... Isso eu consigo. Pedir desculpa eu travo, mas perguntar como ele está, eu consigo.",
			"Mandei o recado para o meu irmão! Ele respondeu em dois minutos. Dois minutos, depois de dois anos! Domingo ele vem almoçar.",
			"Escrevi para o meu irmão e apaguei. Três vezes. Ainda não foi desta vez.", "{nome} voltou a falar com o irmão depois de dois anos."),
	DIVIDA("a dívida", "Devo dinheiro na mercearia. Não é muito, mas mudo de calçada para não passar na porta. Olha a que ponto eu cheguei.",
			"Vergonha assim cansa mais que o trabalho, não é?", "Quem vende fiado prefere ouvir a verdade a ver você sumir.", "Combine um pouco por semana. Parcela pequena também é palavra cumprida.", "Quem não pode pagar não devia comprar.",
			"Um pouco por semana. É tão simples que dá até raiva de não ter pensado antes.", "Fui à mercearia e combinei de pagar aos poucos. Sabe o que me disseram? \"Eu só queria que você voltasse a dar bom dia.\"",
			"Cheguei até a porta da mercearia e voltei. A vergonha ainda está ganhando.", "{nome} acertou as contas na mercearia, um pouco por semana."),
	EMPREGO("o emprego", "Perdi o emprego no mês passado. Saio de casa todo dia no mesmo horário para ninguém perceber. Fico sentad{o|a} na praça até dar a hora de voltar.",
			"Carregar isso sem contar a ninguém deve pesar muito.", "Em casa vão se preocupar, sim. Mas com você, não por sua causa.", "Conte hoje em casa e amanhã comece a perguntar nas lojas.", "Enquanto fica na praça, emprego não aparece.",
			"Contar em casa... Eu ensaio isso todo dia no banco da praça. Acho que está na hora.", "Contei em casa. Choraram, depois riram, depois minha tia arrumou três indicações. Já fiz uma entrevista!",
			"Hoje eu quase contei em casa. Aí serviram o jantar e eu perdi a coragem.", "{nome} contou em casa que estava sem emprego e já fez até entrevista."),
	LUTO("a sua saudade", "Minha mãe partiu no começo do ano. Ainda ponho duas xícaras na mesa. Depois guardo uma.",
			"Duas xícaras. É uma forma bonita de lembrar dela.", "Não sei o que dizer que diminua isso. Mas posso ouvir.", "Já pensou em juntar a família e contar histórias dela?", "Já faz meses. A vida segue.",
			"Obrigad{o|a}. Todo mundo muda de assunto quando eu falo dela. Você não mudou.", "Juntei a família e contamos histórias da minha mãe até tarde. Chorei e ri. A segunda xícara eu dei para a vizinha tomar comigo.",
			"Hoje foi um dia ruim de saudade. Acontece. Amanhã eu tento de novo.", "{nome} reuniu a família para lembrar da mãe. Disseram que foi uma noite bonita."),
	FILHO("o seu filho", "Meu filho foi morar longe. Liga, mas é sempre correndo. Eu digo que está tudo ótimo e desligo com um nó na garganta.",
			"Esse nó na garganta também é amor.", "Se você diz que está tudo ótimo, ele acredita.", "Escolham um dia fixo para conversar sem pressa.", "Filho cresce. Tem que se acostumar.",
			"É verdade... Eu digo que está ótimo e depois reclamo que ele não percebe.", "Falei para o meu filho que sentia saudade. Ele ficou quieto e disse: \"eu também\". Agora toda quinta é nossa.",
			"Ele ligou e eu disse que estava tudo ótimo. De novo. Que teimosia a minha.", "{nome} e o filho agora conversam toda quinta, sem pressa."),
	MAE("a sua avó", "Minha avó está doente e eu cuido dela sozinh{o|a}. Não reclamo, eu amo aquela velhinha. Mas ontem dormi em pé no ponto de ônibus.",
			"Cuidar de quem cuida também é preciso. Quem cuida de você?", "Amar não obriga ninguém a dar conta de tudo.", "Divida os dias com um parente ou vizinho. E fale com o posto de saúde.", "Então pare de reclamar e durma mais cedo.",
			"Quem cuida de mim? Ninguém me fez essa pergunta. Vou pedir ajuda. Dois dias por semana já seria outra vida.", "Minha vizinha fica com a vovó às terças e sextas. Dormi oito horas! A vovó disse que eu fiquei até mais bonit{o|a}.",
			"Não consegui pedir ajuda ainda. Parece que estou incomodando.", "Os vizinhos estão se revezando para ajudar {nome} a cuidar da avó."),
	VIZINHO("o barulho do vizinho", "O vizinho de cima arrasta móvel à meia-noite. Eu bato no teto com a vassoura, ele pisa mais forte. Virou guerra.",
			"Dormir mal deixa qualquer um no limite.", "A vassoura também é barulho, não é?", "Suba de dia, com um café na mão, e conte o que acontece.", "Arraste os seus móveis também.",
			"Com um café? Que ideia maluca. Mas a vassoura também não resolveu nada.", "Subi com um café. Sabe por que o vizinho arrasta a cama? É para a mãe dele respirar melhor, perto da janela. Ajudei a pôr feltro nos pés da cama.",
			"Subi até a porta do vizinho e desci. Estava com raiva demais para conversar direito.", "{nome} fez as pazes com o vizinho de cima, e o prédio inteiro dorme melhor."),
	BOATO("aquele boato", "Espalharam que eu peguei dinheiro da festa da rua. Não peguei. Agora o pessoal fica quieto quando eu chego.",
			"Eu imagino como esse silêncio machuca.", "Eu não estava lá para saber. Mas quero ouvir o seu lado.", "Mostre as contas da festa para todos, de uma vez, sem brigar.", "Onde tem fumaça tem fogo.",
			"As contas! Eu guardei todos os recibos. Fiquei com tanta raiva que nem pensei nisso.", "Abri os recibos na reunião da rua. Era um erro de soma. Teve gente que me pediu desculpa chorando.",
			"Fui falar da festa e acabei gritando. Agora pareço culpad{o|a}. Preciso me acalmar antes.", "Era mentira o boato sobre {nome}: os recibos da festa estavam certos."),
	SOLIDAO("andar tão só", "Mudei para cá faz pouco. Conheço o caixa do mercado e o motorista do ônibus. Domingo é o dia mais comprido da semana.",
			"Que bom que hoje a gente parou para conversar.", "Fazer amigos depois de adulto dá trabalho mesmo.", "A Casa da Sopa precisa de gente. Lá se faz amizade descascando batata.", "É só sair mais de casa.",
			"Descascar batata eu sei. Conversar é que eu desaprendi. Acho que vou lá ver.", "Fui ajudar na Casa da Sopa. Cortei cebola, chorei com desculpa e saí com três convites para domingo!",
			"Passei em frente à Casa da Sopa, vi todo mundo rindo e fui embora. Me senti de fora.", "{nome} virou presença certa na Casa da Sopa aos domingos."),
	BATIDA("o carro que você bateu", "Outro dia encostei num carro estacionado e fui embora. Ninguém viu. Só que eu vi, né? E não paro de ver.",
			"Dá para sentir que isso não combina com você.", "Alguém pagou por um conserto que era seu.", "Volte lá, deixe um bilhete com o seu nome e um contato.", "Você fugiu. Isso é covardia.",
			"Um bilhete com o meu nome. Vai custar dinheiro e um pouco de orgulho. Acho que o orgulho é mais caro.", "Achei o dono do carro. Ele ficou bravo, depois ficou espantado: \"ninguém volta para contar\". Já combinamos o conserto.",
			"Voltei à rua, mas o carro não estava mais lá. Ou eu quis que não estivesse.", "{nome} procurou o dono do carro em que bateu e assumiu o conserto."),
	SONHO("aquele seu sonho antigo", "Eu queria cantar. Sempre quis. Aí veio o trabalho, a casa, a idade... Agora canto no banheiro e paro quando alguém passa.",
			"Que bonito você ainda guardar essa vontade.", "Pode ser que não vire profissão. Precisa virar para valer a pena?", "O coral do bairro ensaia toda semana. Vá só para ouvir.", "Nessa altura? Melhor deixar isso para lá.",
			"Não precisa virar profissão... Sabe que ninguém nunca tinha me dito isso?", "Entrei no coral! Desafinei a primeira música inteira e ninguém morreu. Na segunda, fecharam os olhos para ouvir.",
			"Fui até a porta do coral. Eles cantam tão bem que eu voltei. Que bob{o|a}.", "{nome} entrou no coral do bairro, e dizem que tem uma voz linda."),
	PROVA("a prova", "Tenho uma prova importante daqui a pouco e não consigo estudar. Abro o caderno e ouço a voz de quem disse que eu não ia dar em nada.",
			"Essa voz não é a sua. A sua é a que abriu o caderno.", "Você pode ir mal, e isso não vai dizer quem você é.", "Estude vinte minutos e pare cinco. Só hoje. Amanhã, de novo.", "Se não consegue estudar, desista logo.",
			"Vinte minutos. Vinte minutos eu aguento até com essa voz no ouvido.", "Fiz a prova! Não sei se passei, mas estudei todos os dias. A voz? Ficou sem assunto.",
			"Hoje não consegui abrir o caderno. Amanhã eu tento os vinte minutos.", "{nome} fez a prova que tanto temia. Estudou todos os dias.");

	public final String assunto, relato, gentil, sincera, pratica, dura, aceita, depoisBom, depoisRuim, noticia;

	Tema(String assunto, String relato, String gentil, String sincera, String pratica, String dura, String aceita, String depoisBom, String depoisRuim, String noticia) {
		this.assunto = assunto;
		this.relato = relato;
		this.gentil = gentil;
		this.sincera = sincera;
		this.pratica = pratica;
		this.dura = dura;
		this.aceita = aceita;
		this.depoisBom = depoisBom;
		this.depoisRuim = depoisRuim;
		this.noticia = noticia;
	}

	/** Alguns assuntos não combinam com certas pessoas. */
	boolean serve(Pessoa p) {
		return switch (this) {
			case PROVA -> !p.idoso();
			case FILHO -> p.oficio() != Oficio.ESTUDANTE;
			case EMPREGO -> p.oficio() != Oficio.APOSENTADO && p.oficio() != Oficio.ESTUDANTE;
			case MAE -> !p.idoso();
			default -> true;
		};
	}
}
