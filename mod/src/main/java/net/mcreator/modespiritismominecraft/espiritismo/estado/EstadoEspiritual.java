package net.mcreator.modespiritismominecraft.espiritismo.estado;

/**
 * Estados espirituais do jogador (máquina de estados). A ORDEM é persistida (índice salvo no jogador):
 * só acrescente valores NO FIM.
 */
public enum EstadoEspiritual {
	ENCARNADO_ESTAVEL,
	ENCARNADO_PERTURBADO,
	DESENCARNANDO,
	RECEM_DESENCARNADO,
	EM_ACOLHIMENTO,
	EM_NOSSO_LAR,
	EM_TRATAMENTO,
	EM_VISITA_ASSISTIDA,
	NO_UMBRAL_ORIENTADO,
	NO_UMBRAL_PERTURBADO,
	EM_RESGATE,
	PRONTO_PARA_REENCARNAR,
	REENCARNANDO;

	public static EstadoEspiritual porIndice(int i) {
		EstadoEspiritual[] v = values();
		return i >= 0 && i < v.length ? v[i] : ENCARNADO_ESTAVEL;
	}

	/** Estados de sofrimento/confusão: o jogador precisa de cuidado e NÃO assume o socorro de outros. */
	public boolean precisaDeCuidado() {
		return this == ENCARNADO_PERTURBADO || this == RECEM_DESENCARNADO || this == EM_ACOLHIMENTO || this == EM_TRATAMENTO || this == NO_UMBRAL_PERTURBADO || this == EM_RESGATE;
	}

	/**
	 * Natureza fundamental do personagem neste estado (PROMPT V3 §4.5). Nunca misture: encarnado, desdobrado no
	 * sono, em passagem e desencarnado. Efeitos do plano espiritual (aparência, percepção espírita por convivência)
	 * só valem para DESENCARNADO e DESDOBRADO.
	 */
	public Natureza natureza() {
		return switch (this) {
			case ENCARNADO_ESTAVEL, ENCARNADO_PERTURBADO -> Natureza.ENCARNADO;
			case EM_VISITA_ASSISTIDA -> Natureza.DESDOBRADO;
			case DESENCARNANDO, REENCARNANDO -> Natureza.EM_PASSAGEM;
			default -> Natureza.DESENCARNADO;
		};
	}

	/** Atendido por benfeitores (acolhimento, tratamento, resgate em curso). */
	public boolean amparado() {
		return this == EM_ACOLHIMENTO || this == EM_TRATAMENTO || this == EM_RESGATE;
	}

	/** Estados de Nosso Lar que só se alcançam por acolhimento (nunca por conta própria). */
	public boolean exigeAmparoParaNossoLar() {
		return this == NO_UMBRAL_PERTURBADO || this == NO_UMBRAL_ORIENTADO || this == RECEM_DESENCARNADO;
	}

	/** Estados em que ataques e destruição de blocos são bloqueados. */
	public boolean semViolencia() {
		return this == NO_UMBRAL_PERTURBADO || this == EM_RESGATE || this == EM_ACOLHIMENTO || this == EM_TRATAMENTO || this == DESENCARNANDO || this == REENCARNANDO;
	}
}
