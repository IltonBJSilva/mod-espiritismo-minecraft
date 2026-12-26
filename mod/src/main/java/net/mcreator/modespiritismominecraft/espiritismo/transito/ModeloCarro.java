package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

/**
 * Forma de cada carro (medidas em blocos; assentos em unidades do modelo, os mesmos de {@code arte_fonte/carros_3d.py}).
 * O primeiro assento é o do motorista, à esquerda.
 */
public enum ModeloCarro {
	HATCH(2.05, 0.97, 1.78, 0.40, new double[][]{{-7.5, -2}, {7.5, -2}, {-7.5, 14}, {7.5, 14}}),
	SEDA(2.25, 0.97, 1.78, 0.40, new double[][]{{-7.5, -2}, {7.5, -2}, {-7.5, 14}, {7.5, 14}}),
	ONIBUS(4.0, 1.2, 3.0, 0.86, new double[][]{{-11, -46}, {-12, -22}, {12, -22}, {-12, -6}, {12, -6}, {-12, 10}, {-12, 26}, {12, 26}, {-12, 50}, {12, 50}});

	/** Metade do comprimento e da largura, e a altura. */
	public final double meioComprimento, meiaLargura, altura;
	/** Altura do ponto de assento (o quadril de quem senta). */
	public final double alturaAssento;
	private final double[][] assentos;

	ModeloCarro(double meioComprimento, double meiaLargura, double altura, double alturaAssento, double[][] assentos) {
		this.meioComprimento = meioComprimento;
		this.meiaLargura = meiaLargura;
		this.altura = altura;
		this.alturaAssento = alturaAssento;
		this.assentos = assentos;
	}

	public int lugares() {
		return assentos.length;
	}

	public String arquivo() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** Posição do assento relativa ao carro com o giro {@code yaw}. */
	public Vec3 assento(int i, float yaw) {
		double[] a = assentos[Mth.clamp(i, 0, assentos.length - 1)];
		return new Vec3(a[0] / 16, alturaAssento, a[1] / 16).yRot((180F - yaw) * Mth.DEG_TO_RAD);
	}

	/** Caixa de colisão quadrada no meio do carro (as caixas do Minecraft não giram); as pontas são conferidas à parte. */
	AABB caixa(Vec3 p) {
		double l = meiaLargura;
		return new AABB(p.x - l, p.y, p.z - l, p.x + l, p.y + altura - 0.03, p.z + l);
	}

	// ---------------------------------------------------------------- Aparência num só inteiro: modelo, táxi e cor

	public int aparencia(int rgb, boolean taxi) {
		return ordinal() << 25 | (taxi ? 1 << 24 : 0) | rgb & 0xFFFFFF;
	}

	public static ModeloCarro modelo(int aparencia) {
		return values()[Mth.clamp(aparencia >>> 25, 0, values().length - 1)];
	}

	public static boolean taxi(int aparencia) {
		return (aparencia >>> 24 & 1) != 0;
	}

	public static int cor(int aparencia) {
		return aparencia & 0xFFFFFF;
	}

	private static final int[] CORES_RUA = {0xECEDEA, 0xB4BBC1, 0x33363B, 0x8A9096, 0xC23B32, 0x3E74B8, 0x4F8A5B, 0x7A2C3B, 0xD8CDB4, 0x2F5D73};
	private static final int[] CORES_ONIBUS = {0x3F7F8C, 0xB9533C, 0x4F8A5B, 0x3E5F9E};

	/** Um carro qualquer da cidade. */
	static int sortear(RandomSource r) {
		int n = r.nextInt(100);
		if (n < 10)
			return ONIBUS.aparencia(CORES_ONIBUS[r.nextInt(CORES_ONIBUS.length)], false);
		if (n < 22)
			return SEDA.aparencia(0xF0C23A, true);
		return (n < 55 ? SEDA : HATCH).aparencia(CORES_RUA[r.nextInt(CORES_RUA.length)], false);
	}
}
