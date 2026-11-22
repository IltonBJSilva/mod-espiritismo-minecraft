package net.mcreator.modespiritismominecraft.espiritismo.estado;

/**
 * Condição fundamental do personagem (PROMPT V3 §4.1 e §4.5). Derivada do {@link EstadoEspiritual}; não é salva à parte.
 */
public enum Natureza {
	/** Vivendo no corpo, no mundo normal (com ou sem mediunidade). */
	ENCARNADO("Encarnado"),
	/** Encarnado em desdobramento durante o sono (visita assistida ou pesadelo): volta ao corpo ao despertar. */
	DESDOBRADO("Em desdobramento no sono"),
	/** Na passagem: desencarnando ou reencarnando. Efeitos de um plano não se aplicam ao outro. */
	EM_PASSAGEM("Em passagem"),
	/** Espírito desencarnado (Nosso Lar, Umbral, acolhimento...). */
	DESENCARNADO("Desencarnado");

	public final String rotulo;

	Natureza(String rotulo) {
		this.rotulo = rotulo;
	}

	/** Vive (mesmo que temporariamente) a realidade do plano espiritual. */
	public boolean noPlanoEspiritual() {
		return this == DESENCARNADO || this == DESDOBRADO;
	}
}
