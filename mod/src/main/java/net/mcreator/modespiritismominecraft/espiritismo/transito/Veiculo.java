package net.mcreator.modespiritismominecraft.espiritismo.transito;

/** O que o desenho e o trânsito precisam saber de qualquer carro. */
public interface Veiculo {
	/** Ver {@link ModeloCarro#aparencia(int, boolean)}. */
	int aparencia();

	default ModeloCarro modelo() {
		return ModeloCarro.modelo(aparencia());
	}

	/** Movimento das rodas (só no cliente). */
	Rodagem rodagem();

	/** Skins de textures/cidadaos nos assentos ("" = vazio). Quem anda de verdade no carro não entra aqui. */
	String[] ocupantes();
}
