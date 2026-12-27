package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mensagens para o exame em grupo: boas, vazias e mistificadoras. Julga-se cada trecho pelo conteúdo, nunca pela assinatura (O Livro dos Médiuns,
 * 2ª parte, cap. XXIV, it. 256 e 262 a 267). Textos autorais; nenhuma assinatura usa nome de pessoa real.
 */
public record Mensagem(String id, Tipo tipo, String assina, String sensacao, List<Trecho> trechos, String conclusao, String base) {
	public enum Tipo {
		BOA, VAZIA, MISTIFICADORA
	}

	/** @param serve o trecho resiste ao exame? */
	public record Trecho(String texto, boolean serve, String porque) {
	}

	public static final Map<String, Mensagem> TODAS = new LinkedHashMap<>();

	private static Trecho sim(String t, String p) {
		return new Trecho(t, true, p);
	}

	private static Trecho nao(String t, String p) {
		return new Trecho(t, false, p);
	}

	private static void m(String id, Tipo tipo, String assina, String sensacao, String conclusao, String base, Trecho... t) {
		TODAS.put(id, new Mensagem(id, tipo, assina, sensacao, List.of(t), conclusao, base));
	}

	private static final String CALMA = "Uma calma clara, sem pressa. As ideias chegam curtas e simples.", AGITA = "Uma agitação, vontade de falar alto e de impressionar. As ideias chegam aos empurrões.",
			OCA = "Palavras e mais palavras, bonitas e soltas. Você procura a ideia e não encontra.";

	static {
		m("amigo", Tipo.BOA, "um amigo", CALMA, "Simples, útil e sem vaidade. O grupo guarda a mensagem.", "O Livro dos Médiuns, it. 266 e 267",
				sim("Quem quer ajudar pode começar por escutar.", "Conselho simples e bom para qualquer pessoa."), sim("Se hoje só couber um gesto pequeno, o gesto pequeno já é caminho.", "Anima sem exigir nem bajular."),
				sim("Examinem o que eu digo. Se não servir ao bem, deixem de lado.", "Os bons Espíritos não se ofendem com o exame (it. 266)."));
		m("sabio", Tipo.BOA, "um sábio muito famoso", CALMA, "O conteúdo é bom e fica. O nome, não há como garantir: guarda-se a ideia sem a assinatura.", "O Livro dos Médiuns, it. 256 e 261",
				sim("O saber que não vira bondade é uma lâmpada apagada.", "A ideia é boa, venha de quem vier."), sim("Estudem juntos e duvidem com respeito.", "Estímulo ao estudo e ao exame."),
				nao("Acreditem, porque quem assina sou eu.", "O nome não prova nada. Quanto mais venerado, maior o cuidado (it. 256 e 261)."));
		m("casa", Tipo.BOA, "sem assinatura", CALMA, "Não tem nome, e não faz falta. É clara, modesta e leva ao bem.", "O Livro dos Médiuns, it. 267",
				sim("Vocês pediram por quem sofre. Um deles, hoje, dormiu em paz.", "Consola sem se gabar e sem pedir nada."), sim("Sobre o futuro eu não sei dizer. Sei que a paciência ajuda.", "Reconhece o que não sabe: bom sinal (it. 267)."),
				sim("Façam as pazes com quem está perto, antes de falar com quem está longe.", "Conselho prático e caridoso."));
		m("luzes", Tipo.VAZIA, "um ser de luz", OCA, "Muita palavra e nenhuma ideia. Não faz mal, mas também não ensina: fica de lado.", "O Livro dos Médiuns, it. 267",
				nao("A luz luminosa das luzes ilumina os iluminados da luz.", "Bonito de ouvir, mas não diz nada."), nao("Vibrem na sétima vibração do vibrar.", "Obscuro para parecer profundo (it. 267)."),
				nao("Quem entendeu, entendeu. Quem não entendeu, não pode entender.", "Foge da explicação. Quem ensina, explica."));
		m("tratado", Tipo.VAZIA, "um professor do espaço", OCA, "Tom de aula, mas sem conteúdo. Os bons dizem muito em poucas palavras.", "O Livro dos Médiuns, it. 267",
				nao("O magneto-cosmo hiperetérico regula a cronosfera das almas.", "Palavras difíceis inventadas não são ciência."), sim("Convém dormir bem e tratar as pessoas com gentileza.", "Simples, verdadeiro e útil. Este trecho serve."),
				nao("Ditarei quatrocentos volumes sobre o assunto.", "Tamanho não é valor. O exagero pede cautela."));
		m("elogio", Tipo.MISTIFICADORA, "o maior dos guias", AGITA, "Elogio demais é isca. Uma frase boa no meio não salva o resto. Recusar foi o certo.", "O Livro dos Médiuns, it. 267 e 303",
				nao("Este é o grupo mais elevado que existe na Terra.", "Bajulação. Os bons elogiam pouco e com reserva (it. 267)."), nao("Não percam tempo com as outras casas: só esta tem a verdade.", "Semeia orgulho e separação."),
				sim("Sejam bons uns com os outros.", "A frase é boa. Às vezes ela vem justamente para o resto passar."));
		m("bau", Tipo.MISTIFICADORA, "um capitão antigo", AGITA, "Tesouro, data marcada e segredo: três sinais de brincadeira de mau gosto. Fica de lado, e boa noite ao capitão.", "O Livro dos Médiuns, it. 267, 295 e 303",
				nao("Há um baú de ouro enterrado perto da ponte.", "Tesouro escondido é isca conhecida (it. 295 e 303)."), nao("Na próxima lua cheia, às nove em ponto, algo terrível vai acontecer.", "Previsão com dia e hora pede desconfiança (it. 267)."),
				nao("Não contem isto a ninguém.", "Segredo impede o exame em grupo."));
		m("ordem", Tipo.MISTIFICADORA, "um chefe do Alto", AGITA, "Os bons aconselham, e quem escuta decide. Quem manda e pede dinheiro não merece confiança.", "O Livro dos Médiuns, it. 267; O Evangelho segundo o Espiritismo, cap. XXVI",
				nao("Obedeçam sem perguntar.", "Bons Espíritos não impõem: aconselham (it. 267)."), nao("A partir de hoje, cobrem uma pequena quantia de quem vier.", "Mediunidade não se cobra (O Evangelho segundo o Espiritismo, cap. XXVI)."),
				sim("A prece sincera ajuda quem sofre.", "Verdade simples. Serve, mesmo vindo misturada."));
		m("remedio", Tipo.MISTIFICADORA, "um doutor do além", AGITA, "Aqui o cuidado é dobrado: tratamento é com profissional de saúde. O grupo recusa e segue em prece pelos doentes.", "O Livro dos Médiuns, it. 230 e 293",
				nao("Joguem fora os remédios, que eu curo todo mundo.", "Perigoso. Ninguém larga um tratamento por causa de uma mensagem."), sim("Quem está doente precisa de companhia e de carinho.", "Verdade, e está ao alcance de todos."),
				nao("Só a médium desta casa pode salvar vocês.", "Cria dependência e envaidece. Não serve."));
	}

	/** Quantos trechos foram bem julgados; {@code marcas} tem um bit ligado para cada trecho aceito. */
	public int acertos(int marcas) {
		int n = 0;
		for (int i = 0; i < trechos.size(); i++)
			if ((marcas >> i & 1) != 0 == trechos.get(i).serve())
				n++;
		return n;
	}
}
