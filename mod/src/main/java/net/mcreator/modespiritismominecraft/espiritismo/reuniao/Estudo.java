package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import java.util.List;

/** Leituras do estudo: paráfrases curtas, com a obra e o item, e uma pergunta para conversar. */
public record Estudo(String leitura, String base, String pergunta, List<String> opcoes, int certa, String porque) {
	private static final String LM = "O Livro dos Médiuns, 2ª parte, ", ESE = "O Evangelho segundo o Espiritismo, ";

	public static final List<Estudo> TODOS = List.of(
			new Estudo("Uma reunião é como um feixe de varas: quanto mais unidas as pessoas, mais força ele tem. O que une não é o gesto, é o pensamento voltado para o mesmo bem.", LM + "cap. XXIX, it. 331",
					"O que dá força a uma reunião?", List.of("O número de médiuns.", "A união de pensamento de quem está nela.", "O silêncio do prédio."), 1, "Barulho e número contam pouco quando o pensamento está unido."),
			new Estudo("Um grupo pequeno e atento rende mais do que uma sala cheia de gente distraída. Se crescer demais, pode virar dois grupos amigos.", LM + "cap. XXIX, it. 332 e 334",
					"Chegaram vinte pessoas curiosas. O que ajuda mais?", List.of("Pôr todas na mesa, para encher a sala.", "Mandar embora quem não sabe nada.", "Convidar para o estudo aberto, antes da mesa."), 2,
					"Ninguém é dispensado. O estudo é a porta de entrada."),
			new Estudo("A mediunidade não mede a bondade de ninguém. É uma faculdade: pessoas muito diferentes podem tê-la. O que depende de cada um é o uso.", LM + "cap. XX, it. 226",
					"Quem tem mediunidade é melhor que os outros?", List.of("Não. O valor está no uso que se faz dela.", "Sim, foi escolhido.", "Só se for vidente."), 0, "Faculdade não é medalha. Quem ora e quem escuta ajuda igual."),
			new Estudo("Um rótulo bonito não melhora um vinho ruim. Do mesmo modo, um nome famoso não melhora uma mensagem fraca.", LM + "cap. XXIV, it. 256", "Chega uma mensagem com assinatura célebre. O que se examina?",
					List.of("A letra.", "O que ela diz.", "Se o nome está certo."), 1, "Nome e letra se imitam. A ideia é que mostra o valor."),
			new Estudo("Se nenhum médium puder vir, a reunião não perde o sentido. Lê-se, comenta-se e conversa-se sobre o que ajuda a viver melhor.", LM + "cap. XXIX, it. 347", "A médium faltou. E agora?",
					List.of("Cancela-se tudo.", "Alguém finge, para não decepcionar.", "Continua-se com leitura e conversa."), 2, "O fim da reunião é aprender e ajudar, com ou sem comunicação."),
			new Estudo("A prece por quem sofre leva consolo e desperta a vontade de consertar o que se fez. Não apaga a lição, mas aquece quem está aprendendo.", ESE + "cap. XXVII, it. 18", "Para que orar por um Espírito que errou?",
					List.of("Para dar ânimo a quem quer mudar.", "Para livrá-lo de toda consequência.", "Para que ele nos deva um favor."), 0, "Consolar não é apagar: é ajudar a recomeçar."),
			new Estudo("Diante de um Espírito que sofre ou que se revolta, gritos e ordens não adiantam. Só a força moral de quem fala, e a bondade, têm alcance.", LM + "cap. XXV, it. 279", "O que convence um Espírito revoltado?",
					List.of("Uma ordem bem dada.", "Um objeto na mesa.", "O exemplo e a bondade de quem conversa."), 2, "Autoridade, aqui, é a da conduta."),
			new Estudo("O que se recebeu de graça, de graça se dá. A mediunidade não é profissão, e nem a prece nem o consolo têm preço.", ESE + "cap. XXVI", "Alguém oferece dinheiro pela reunião. O que dizer?",
					List.of("Que aqui nada se cobra, e que a visita é bem-vinda.", "Que deixe na mesa, discretamente.", "Que só os médiuns podem receber."), 0, "Nem quantia, nem presente em troca de comunicação."),
			new Estudo("Perguntar o futuro com dia e hora costuma atrair brincalhões. As boas perguntas são as que ajudam a ser melhor ou a aliviar alguém.", LM + "cap. XXVI, it. 288 e 289", "Qual pergunta combina com a reunião?",
					List.of("Em que dia vou ficar rico?", "Como podemos ajudar você?", "Quem vai ganhar o campeonato?"), 1, "Pergunta útil atrai resposta séria."),
			new Estudo("Para uma reunião séria: cordialidade, silêncio respeitoso, nada de curiosidade vazia, e só o desejo de aprender e de fazer o bem.", LM + "cap. XXIX, it. 341",
					"Duas pessoas da mesa brigaram antes de entrar. O que fazer?", List.of("Fingir que nada houve.", "Escolher quem tem razão.", "Conversar e se entender antes de começar."), 2, "A cordialidade entre as pessoas é parte do preparo."));
}
