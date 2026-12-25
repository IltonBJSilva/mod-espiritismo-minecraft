package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import java.util.List;

/**
 * Personagem literário (ficção do livro citado). As falas são ORIGINAIS do mod, nunca trechos da obra.
 *
 * @param obra      id da obra no catálogo da Biblioteca
 * @param capitulos onde ele aparece no livro
 * @param plano     em que plano ele fica NO JOGO
 * @param local     Nosso Lar: nome de {@code ColoniaApi.local}; Umbral: índice do posto; Terra: id de {@code jornadas.Lugares}
 * @param onde      o lugar em português, para a Caderneta
 * @param adaptacao o que é do jogo e não do livro (ex.: "no livro ele trabalha em outra casa")
 */
public record Personagem(String id, String nome, String obra, String capitulos, Plano plano, String local, String onde, String papel, String adaptacao, List<String> falas, Pergunta pergunta,
		String ensina, String referencia) {
	public enum Plano {
		NOSSO_LAR, UMBRAL, TERRA
	}

	/** Pergunta de discernimento: não há castigo nem pontuação por resposta; cada opção tem um retorno. */
	public record Pergunta(String texto, List<Opcao> opcoes) {
	}

	public record Opcao(String texto, String resposta) {
	}

	/** Prefixo das marcas em DadosNarrativa. */
	public String marca(String sufixo) {
		return "livro:" + id + ":" + sufixo;
	}
}
