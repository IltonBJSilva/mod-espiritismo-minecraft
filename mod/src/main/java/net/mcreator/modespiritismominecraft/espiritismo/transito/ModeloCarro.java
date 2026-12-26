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
	ONIBUS(4.0, 1.2, 3.0, 0.86, new double[][]{{-11, -46}, {-12, -22}, {12, -22}, {-12, -6}, {12, -6}, {-12, 10}, {-12, 26}, {12, 26}, {-12, 50}, {12, 50}}),
	/** Só no trânsito, durante um socorro. */
	AMBULANCIA(2.9, 1.08, 2.6, 0.72, new double[][]{{-8, -22}, {8, -22}}),
	SUV(2.2, 0.97, 1.92, 0.51, new double[][]{{-7.5, -2}, {7.5, -2}, {-7.5, 14}, {7.5, 14}}),
	/** Dois na cabine e dois na caçamba. */
	PICAPE(2.4, 0.97, 1.9, 0.51, new double[][]{{-7.5, -2}, {7.5, -2}, {-6, 20}, {6, 20}}),
	BICICLETA(0.95, 0.34, 1.2, 0.80, new double[][]{{0, 4}}),
	/** Anda-se em pé. */
	PATINETE(0.75, 0.34, 1.2, 0.82, new double[][]{{0, 0}}),
	/** Só em serviço. */
	POLICIA(2.25, 0.97, 1.78, 0.40, new double[][]{{-7.5, -2}, {7.5, -2}, {-7.5, 14}, {7.5, 14}}),
	BOMBEIROS(2.9, 1.08, 2.6, 0.72, new double[][]{{-8, -22}, {8, -22}}),
	// ---- segunda leva: arte_fonte/veiculos_3d.py
	MOTO(1.15, 0.36, 1.3, 0.85, new double[][]{{0, 4}, {0, 11}}),
	/** Compacto antigo, todo arredondado. */
	ANTIGO(2.1, 1.0, 1.83, 0.41, new double[][]{{-6.4, -1}, {6.4, -1}, {-5.5, 15}, {5.5, 15}}),
	PERUA(2.3, 0.97, 1.78, 0.40, new double[][]{{-7.5, -2}, {7.5, -2}, {-7.5, 14}, {7.5, 14}}),
	CONVERSIVEL(2.3, 0.99, 1.4, 0.37, new double[][]{{-7.5, -1}, {7.5, -1}}),
	VAN(2.7, 1.07, 2.45, 0.68, new double[][]{{-8, -20}, {8, -20}, {-8, -1}, {8, -1}, {-8, 17}, {8, 17}, {-8, 33}, {8, 33}}),
	CAMINHAO(3.75, 1.16, 3.45, 0.86, new double[][]{{-8, -40}, {8, -40}}),
	/** Coleta de lixo, com dois coletores em pé no estribo de trás. Só no trânsito. */
	LIXO(3.75, 1.14, 3.1, 0.86, new double[][]{{-8, -39}, {8, -39}, {-11, 57}, {11, 57}}),
	ESCOLAR(4.0, 1.2, 3.0, 0.86, ONIBUS.assentos),
	/** Ônibus que liga as cidades. */
	RODOVIARIO(4.0, 1.2, 3.1, 0.86, ONIBUS.assentos);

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

	/** Bicicleta ou patinete: sem motor, sem porta e mais devagar. */
	public boolean leve() {
		return this == BICICLETA || this == PATINETE;
	}

	/** Passa entre os carros e vira em pouco espaço. */
	public boolean estreito() {
		return leve() || this == MOTO;
	}

	public boolean coletivo() {
		return this == ONIBUS || this == ESCOLAR || this == RODOVIARIO;
	}

	/** Tem tanque (ou bateria, no patinete)? */
	public boolean temTanque() {
		return this != BICICLETA;
	}

	/** Cabe alguma coisa atrás? */
	public boolean temPortaMalas() {
		return !estreito();
	}

	/** Raio das rodas e distância entre os eixos, em blocos (só para o desenho). */
	public double raioRoda() {
		return switch (this) {
			case PATINETE -> 2.5;
			case SUV, PICAPE -> 7.3;
			case ONIBUS, ESCOLAR, RODOVIARIO -> 7.5;
			case CAMINHAO, LIXO -> 7;
			case VAN, AMBULANCIA, BOMBEIROS -> 6;
			default -> 5.5;
		} / 16;
	}

	public double entreEixos() {
		return estreito() ? 1.3 : coletivo() || this == CAMINHAO || this == LIXO ? 5 : 2.7;
	}

	/** Socorro, polícia e bombeiros. */
	public boolean servico() {
		return this == AMBULANCIA || this == POLICIA || this == BOMBEIROS;
	}

	/** Velocidade máxima em relação à de um carro. */
	public float ritmo() {
		return this == BICICLETA ? 0.42F : this == PATINETE ? 0.36F : this == CONVERSIVEL ? 1.2F : this == CAMINHAO ? 0.8F : this == VAN || this == ANTIGO ? 0.9F : 1F;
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
	private static final int[] CORES_LEVES = {0xD0402F, 0x3E9A63, 0x4B8FD0, 0xF0B93A, 0x35A7A0, 0xE8E6DE};
	private static final int[] CORES_ANTIGAS = {0xE9DDBE, 0x8CC4D6, 0xC2503F, 0x86A97A, 0xD9A441, 0x5C7FA8};
	private static final int[] CORES_ONIBUS = {0x3F7F8C, 0xB9533C, 0x4F8A5B, 0x3E5F9E};

	/** Um carro qualquer da cidade. */
	static int sortear(RandomSource r) {
		int n = r.nextInt(100);
		if (n >= 60) { // segunda leva
			int c = CORES_RUA[r.nextInt(CORES_RUA.length)];
			return switch (n - 60) {
				case 0, 1, 2, 3, 4, 5, 6 -> MOTO.aparencia(CORES_LEVES[r.nextInt(CORES_LEVES.length)], false);
				case 7, 8, 9, 10 -> PERUA.aparencia(c, false);
				case 11, 12, 13, 14 -> ANTIGO.aparencia(CORES_ANTIGAS[r.nextInt(CORES_ANTIGAS.length)], false);
				case 15, 16, 17, 18 -> VAN.aparencia(c, false);
				case 19, 20, 21 -> CONVERSIVEL.aparencia(CORES_LEVES[r.nextInt(CORES_LEVES.length)], false);
				case 22, 23, 24, 25 -> CAMINHAO.aparencia(c, false);
				case 26, 27 -> ESCOLAR.aparencia(0xF2BE2E, false);
				default -> n % 2 == 0 ? SEDA.aparencia(c, false) : HATCH.aparencia(c, false);
			};
		}
		n = n * 100 / 60;
		if (n < 10)
			return ONIBUS.aparencia(CORES_ONIBUS[r.nextInt(CORES_ONIBUS.length)], false);
		if (n < 22)
			return SEDA.aparencia(0xF0C23A, true);
		if (n < 29)
			return BICICLETA.aparencia(CORES_LEVES[r.nextInt(CORES_LEVES.length)], false);
		if (n < 33)
			return PATINETE.aparencia(CORES_LEVES[r.nextInt(CORES_LEVES.length)], false);
		return (n < 44 ? SUV : n < 54 ? PICAPE : n < 76 ? SEDA : HATCH).aparencia(CORES_RUA[r.nextInt(CORES_RUA.length)], false);
	}
}
