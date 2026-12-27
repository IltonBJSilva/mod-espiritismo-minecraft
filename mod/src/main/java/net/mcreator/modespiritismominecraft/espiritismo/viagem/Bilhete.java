package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;

/**
 * Passagem de uma pessoa.
 *
 * @param nome cidade de destino; vazio = sem passagem
 * @param pago vinténs pagos (0 = gratuidade)
 * @param volta calçada segura de onde ela embarcou, enquanto está dentro de um veículo; 0 = não está viajando
 */
public record Bilhete(String nome, int rx, int rz, int pago, long volta) {
	public static final Bilhete NENHUM = new Bilhete("", 0, 0, 0, 0L);
	public static final Codec<Bilhete> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("nome").forGetter(Bilhete::nome), Codec.INT.fieldOf("rx").forGetter(Bilhete::rx),
			Codec.INT.fieldOf("rz").forGetter(Bilhete::rz), Codec.INT.fieldOf("pago").forGetter(Bilhete::pago), Codec.LONG.fieldOf("volta").forGetter(Bilhete::volta)).apply(i, Bilhete::new));

	public boolean vale() {
		return !nome.isEmpty();
	}

	public boolean viajando() {
		return volta != 0L;
	}

	Bilhete voltando(BlockPos p) {
		return new Bilhete(nome, rx, rz, pago, p == null ? 0L : p.asLong());
	}

	Bilhete usado() {
		return new Bilhete("", 0, 0, 0, volta);
	}
}
