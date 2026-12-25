package net.mcreator.modespiritismominecraft.espiritismo.aparencia;

/** Posturas de corpo que {@code client.ModeloPessoa} sabe desenhar (sincronizadas como um byte). */
public enum Postura {
	NORMAL, SENTADO, SENTADO_LENDO, LENDO, VARRENDO, CUIDANDO, PRECE, GESTO, ACENO, BEBENDO, SENTADO_BEBENDO;

	public boolean sentado() {
		return this == SENTADO || this == SENTADO_LENDO || this == SENTADO_BEBENDO;
	}

	public static Postura de(int ordinal) {
		Postura[] v = values();
		return ordinal >= 0 && ordinal < v.length ? v[ordinal] : NORMAL;
	}
}
