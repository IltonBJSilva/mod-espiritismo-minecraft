package net.mcreator.modespiritismominecraft.espiritismo.vidas;

/** O que ligou o jogador a alguém. A ordem é salva: só acrescente no fim. */
public enum Laco {
	AMIZADE("Amizade", 0x8FD98A, "Vocês sentem que já se conhecem, sem saber de onde.", "mesa_cafe", "A simpatia sem motivo pode vir de um encontro antigo. Na Terra, vocês não se reconhecem; aqui, sim. (LE, 386)"),
	NAMORO("Amor", 0xF2A7B5, "Um carinho calmo, como o de quem é da mesma família.", "desenho", "O afeto não se perde com a troca de corpo: ele muda de forma. Agora é carinho de família. (LE, 205; ESE, cap. IV, 18)"),
	FAMILIA("Família", 0xF0D48A, "Perto dessa pessoa, você se sente em casa.", "mesa_cafe", "Os laços de família vão além do sangue: quem mora ao lado pode ter sido parente. (LE, 205; ESE, cap. XIV, 8)"),
	CONFLITO("Desavença", 0xE8826B, "Uma irritação sobe sem motivo. Vocês nunca se viram.", "mesa_cafe", "Passado o tempo, o motivo de uma briga parece pequeno, e quem brigou pode se aproximar de novo. (LE, 293)"),
	DIVIDA("Dívida", 0xE8B36B, "Um aperto, como quem esqueceu de devolver alguma coisa.", "bancada", "Só o bem repara o mal, e a reparação pode começar já na vida de agora. (LE, 1000)"),
	PROMESSA("Promessa", 0x9FD3F0, "Dá vontade de dizer: desta vez, eu fico.", "violao", "Voltar para perto de quem se feriu é uma oportunidade, e não um castigo. O esquecimento protege os dois. (ESE, cap. V, 11)");

	public final String nome, sensacao, icone, reflexao;
	public final int cor;

	Laco(String nome, int cor, String sensacao, String icone, String reflexao) {
		this.nome = nome;
		this.cor = cor;
		this.sensacao = sensacao;
		this.icone = icone;
		this.reflexao = reflexao;
	}

	/** Ficou algo por acertar. */
	public boolean erro() {
		return this == CONFLITO || this == DIVIDA || this == PROMESSA;
	}

	public static Laco porIndice(int i) {
		return values()[Math.clamp(i, 0, values().length - 1)];
	}
}
