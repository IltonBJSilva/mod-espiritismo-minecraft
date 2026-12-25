package net.mcreator.modespiritismominecraft.espiritismo.populacao;

/**
 * Momento da caminhada de um morador. NÃO é casta nem título: em Kardec todos partem do mesmo ponto, todos progridem e
 * a classificação é só didática (LE, q. 96 a 100, 115 e 118). No jogo o grau muda o vocabulário, a segurança, o que a
 * pessoa sabe e o que admite não saber; nunca é exibido como nota, nem ao jogador nem entre os moradores.
 */
public enum Grau {
	/** Chegou há pouco, ainda em recuperação: confuso ou saudoso, fala pouco e não ensina. */
	RECEM_CHEGADO('R', 13, 0, 18),
	/** Já caminha pela colônia e faz tarefas leves; entende algumas coisas, tropeça noutras. */
	ADAPTACAO('A', 20, 8, 84),
	/** Estuda e serve; cita o que leu e diz o que ainda não entendeu. */
	APRENDIZ('P', 26, 24, 300),
	/** Serve com segurança; ensina pelo exemplo do serviço. */
	TRABALHADOR('T', 30, 48, 900),
	/** Explica com calma e com a referência (livro e questão ou capítulo). */
	INSTRUTOR('I', 10, 240, 1500),
	/** Raro. Fala pouco, com humildade, e devolve a pergunta. */
	BENFEITOR('B', 1, 720, 2000);

	public final char letra;
	/** Parte da população, em % (a soma é 100). */
	public final int parte;
	/** Tempo na colônia, em meses. */
	public final int mesesMin, mesesMax;

	Grau(char letra, int parte, int mesesMin, int mesesMax) {
		this.letra = letra;
		this.parte = parte;
		this.mesesMin = mesesMin;
		this.mesesMax = mesesMax;
	}

	static Grau porSorteio(int de0a99) {
		int s = 0;
		for (Grau g : values()) {
			s += g.parte;
			if (de0a99 < s)
				return g;
		}
		return TRABALHADOR;
	}
}
