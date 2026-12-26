package net.mcreator.modespiritismominecraft.espiritismo.transito;

import java.util.Locale;

/** Os carros que o jogador pode ter; os mesmos de CORES em {@code arte_fonte/carros_3d.py}. */
public enum VarianteCarro {
	HATCH_VERMELHO(ModeloCarro.HATCH, 0xC23B32), HATCH_AZUL(ModeloCarro.HATCH, 0x3E74B8), HATCH_BRANCO(ModeloCarro.HATCH, 0xECEDEA), HATCH_VERDE(ModeloCarro.HATCH, 0x4F8A5B),
	SEDA_PRATA(ModeloCarro.SEDA, 0xB4BBC1), SEDA_PRETO(ModeloCarro.SEDA, 0x33363B), SEDA_VINHO(ModeloCarro.SEDA, 0x7A2C3B), TAXI(ModeloCarro.SEDA, 0xF0C23A);

	public final ModeloCarro modelo;
	public final int aparencia;

	VarianteCarro(ModeloCarro modelo, int cor) {
		this.modelo = modelo;
		this.aparencia = modelo.aparencia(cor, name().equals("TAXI"));
	}

	/** Nome do item: carro_hatch_vermelho, carro_taxi... */
	public String id() {
		return "carro_" + name().toLowerCase(Locale.ROOT);
	}

	static VarianteCarro ler(String id) {
		for (VarianteCarro v : values())
			if (v.id().equals(id))
				return v;
		return HATCH_VERMELHO;
	}

	static VarianteCarro de(int i) {
		return values()[Math.floorMod(i, values().length)];
	}
}
