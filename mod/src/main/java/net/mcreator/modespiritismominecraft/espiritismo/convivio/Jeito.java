package net.mcreator.modespiritismominecraft.espiritismo.convivio;

/** Temperamento: o que cada pessoa recebe bem ou mal numa conversa. Os pesos seguem a ordem de {@link Atitude}. */
public enum Jeito {
	//              gentil sincera curiosa prática dura silêncio estudo
	TIMIDO("de poucas palavras", "Quem é de poucas palavras se abre com calma e silêncio.", 18, 2, -8, 0, -35, 25, 5),
	FALANTE("de muita conversa", "Quem gosta de conversa adora uma boa pergunta.", 12, 8, 25, 2, -20, -12, 5),
	DIRETO("de falar sem rodeio", "Quem fala sem rodeio prefere a verdade e uma ideia prática.", 0, 25, 5, 20, -5, -5, 0),
	DESCONFIADO("de pé atrás", "Quem anda de pé atrás precisa sentir sinceridade antes de confiar.", 0, 15, -18, 8, -25, 12, -5),
	BRINCALHAO("de riso fácil", "Quem tem riso fácil acolhe o carinho e a curiosidade.", 15, 5, 18, 5, -15, -8, 5),
	SERENO("de paz", "Quem é de paz escuta quase tudo, menos aspereza.", 12, 12, 10, 8, -12, 15, 15),
	ESTOURADO("de pavio curto", "Pavio curto se acalma com escuta, nunca com briga.", 10, -5, -5, 8, -40, 20, 0);

	public final String texto, dica;
	private final int[] pesos;

	Jeito(String texto, String dica, int... pesos) {
		this.texto = texto;
		this.dica = dica;
		this.pesos = pesos;
	}

	public int peso(Atitude a) {
		return pesos[a.ordinal()];
	}
}
