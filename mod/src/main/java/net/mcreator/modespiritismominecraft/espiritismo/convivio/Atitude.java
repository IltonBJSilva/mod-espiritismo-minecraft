package net.mcreator.modespiritismominecraft.espiritismo.convivio;

/** Tom de uma resposta do jogador. A ordem vai pela rede e nos pesos de {@link Jeito}: só acrescente no fim. */
public enum Atitude {
	GENTIL("Gentil", 0xF2A7B5), SINCERA("Sincera", 0x9FD3F0), CURIOSA("Curiosa", 0xF0D48A), PRATICA("Prática", 0xA8D98A), DURA("Dura", 0xE8826B), SILENCIO("Ouvir", 0xC9C2E8), ESTUDO("Estudo", 0xFFE9B0),
	NEUTRA("", 0xD8D8D8), SAIR("", 0x9AA3B5);

	public final String rotulo;
	public final int cor;

	Atitude(String rotulo, int cor) {
		this.rotulo = rotulo;
		this.cor = cor;
	}

	/** Tem teste de tato (as neutras sempre funcionam). */
	public boolean testa() {
		return ordinal() < NEUTRA.ordinal();
	}
}
