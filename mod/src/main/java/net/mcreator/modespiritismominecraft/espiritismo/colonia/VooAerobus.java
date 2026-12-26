package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.util.Mth;

/**
 * O voo do aeróbus, passo a passo, sem depender do mundo (testável): sobe da estação como um elevador, gira, percorre
 * a rota com aceleração suave, passa por cima do que houver no caminho e desce na outra estação.
 * <p>
 * Altura: "uma altura de cinco metros mais ou menos" (Nosso Lar, cap. 10) quando a via está livre; perto de copas e
 * telhados o perfil sobe antes e desce depois, em rampa ({@link #RAMPA}). Trechos longos têm cruzeiro mais rápido.
 */
public final class VooAerobus {
	/** Primeira altura livre acima de tudo na coluna (absoluta), ou {@link #DESCONHECIDA} se não estiver carregada. */
	@FunctionalInterface
	public interface Alturas {
		int em(int x, int z);
	}

	public enum Fase {
		SUBINDO, GIRANDO, PERCURSO, ALINHANDO, DESCENDO, PARADO
	}

	public static final int DESCONHECIDA = Integer.MIN_VALUE;
	/** Meio comprimento, meia largura e altura do casco (com antenas), em blocos. */
	public static final double MEIO_COMPRIMENTO = 6.9, MEIA_LARGURA = 1.75, ALTURA = 4.2;
	/** Altura do casco parado na estação, acima do bloco de chão: quem espera cabe embaixo. */
	public static final double ALTURA_PARADO = 3.15;
	/** Altura de cruzeiro: cinco blocos livres acima do chão. */
	public static final double CRUZEIRO = 6;
	/** Velocidade de cruzeiro (blocos/tick) em trechos curtos e nos de muitas centenas de blocos. */
	public static final double V_CURTA = 0.85, V_LONGA = 1.5;
	public static final double ACEL = 0.014, RAMPA = 0.5;
	private static final double FOLGA = 1.0;
	private static final int PLATO = 7, MEDIA = 4, ALCANCE = 70;
	private static final float GIRO = 3F;

	private final double[] px, pz;
	private final float[] rumo;
	private final double[] limite;
	private final int[] obstaculo;
	private final double ox, oz;
	private final int g;
	private float rumoFinal;
	private Fase fase;
	private double s, v, y;
	private float yaw;
	/** Estação de destino ocupada: para antes dela, no ar, e espera a vez. */
	private boolean segurar;
	private static final int RECUO = 24;

	/** Rota relativa + centro da colônia (ox, oz) e altura do bloco de chão (g). */
	public VooAerobus(double[][] rota, double ox, double oz, int g, float yaw) {
		this(rota, ox, oz, g, yaw, g + ALTURA_PARADO, 0, Fase.SUBINDO);
	}

	private VooAerobus(double[][] rota, double ox, double oz, int g, float yaw, double y, double v, Fase fase) {
		this.px = rota[0];
		this.pz = rota[1];
		this.ox = ox;
		this.oz = oz;
		this.g = g;
		this.yaw = yaw;
		this.y = y;
		this.v = v;
		this.fase = fase;
		int n = px.length;
		rumo = new float[n];
		limite = new double[n];
		obstaculo = new int[n];
		java.util.Arrays.fill(obstaculo, DESCONHECIDA);
		for (int i = 0; i < n; i++) {
			int a = Math.max(0, i - 4), b = Math.min(n - 1, i + 4);
			rumo[i] = (float) Math.toDegrees(Math.atan2(-(px[b] - px[a]), pz[b] - pz[a]));
		}
		double max = Math.clamp(V_CURTA + (n - 200) / 500.0 * (V_LONGA - V_CURTA), V_CURTA, V_LONGA);
		for (int i = 0; i < n; i++) {
			float curva = Math.abs(Mth.wrapDegrees(rumo[Math.min(n - 1, i + 1)] - rumo[Math.max(0, i - 1)])) / 2;
			limite[i] = curva < 0.01F ? max : Math.min(max, 3.0 / curva);
		}
		limite[n - 1] = 0.04;
		for (int i = n - 2; i >= 0; i--)
			limite[i] = Math.min(limite[i], Math.sqrt(limite[i + 1] * limite[i + 1] + 2 * ACEL));
		rumoFinal = alinhado(rumo[n - 1]);
	}

	/** Carro novo que chega do alto e desce na estação (centro relativo cx, cz). */
	public static VooAerobus chegando(double cx, double cz, double ox, double oz, int g) {
		VooAerobus v = new VooAerobus(new double[][]{{cx, cx}, {cz, cz}}, ox, oz, g, 90F, g + 16, 0, Fase.DESCENDO);
		v.rumoFinal = 90F;
		return v;
	}

	/** Carro que já vem voando: entra na rota no ponto {@code i} (surge longe do jogador). */
	public static VooAerobus emRota(double[][] rota, int i, double ox, double oz, int g, Alturas a) {
		VooAerobus v = new VooAerobus(rota, ox, oz, g, 0, 0, 0, Fase.PERCURSO);
		v.s = Math.min(i, rota[0].length - 2);
		v.yaw = v.rumo[(int) v.s];
		v.y = v.alturaEm(v.s, a);
		v.v = v.limite[(int) v.s] * 0.8;
		return v;
	}

	/** Continua este voo por outro caminho (desvio para uma parada mais próxima), sem parar no ar. */
	public VooAerobus desviar(double[][] rota) {
		return new VooAerobus(rota, ox, oz, g, yaw, y, v, Fase.PERCURSO);
	}

	/** Na estação o carro fica no sentido leste-oeste, paralelo ao painel de destinos. */
	private static float alinhado(float r) {
		return Math.abs(Mth.wrapDegrees(r - 90F)) <= 90F ? 90F : -90F;
	}

	public void passo(Alturas a) {
		switch (fase) {
			case SUBINDO -> {
				if (vertical(alturaEm(0, a)))
					fase = Fase.GIRANDO;
			}
			case GIRANDO -> {
				if (girar(rumo[0], GIRO))
					fase = Fase.PERCURSO;
			}
			case PERCURSO -> {
				int n = px.length;
				double max = limite[(int) Math.min(n - 1, Math.ceil(s))], falta = n - 1 - RECUO - s;
				if (segurar && falta > -2)
					max = Math.min(max, falta <= 0.1 ? 0 : Math.sqrt(2 * ACEL * falta));
				v = Math.max(max <= 0 ? 0 : 0.04, Math.min(v + ACEL, max));
				s = Math.min(n - 1, s + v);
				int i = (int) s;
				float t = (float) (s - i);
				girar(i >= n - 1 ? rumo[n - 1] : rumo[i] + Mth.wrapDegrees(rumo[i + 1] - rumo[i]) * t, 6F);
				y += Math.clamp(alturaEm(s, a) - y, -0.8, 1.0);
				if (s >= n - 1) {
					v = 0;
					fase = Fase.ALINHANDO;
				}
			}
			case ALINHANDO -> {
				if (girar(rumoFinal, GIRO))
					fase = Fase.DESCENDO;
			}
			case DESCENDO -> {
				if (vertical(g + ALTURA_PARADO))
					fase = Fase.PARADO;
			}
			case PARADO -> {
			}
		}
	}

	private boolean vertical(double alvo) {
		double d = alvo - y;
		if (Math.abs(d) < 0.02) {
			y = alvo;
			return true;
		}
		y += Math.signum(d) * Math.min(Math.abs(d), Math.clamp(Math.abs(d) * 0.08, 0.02, 0.16));
		return false;
	}

	private boolean girar(float alvo, float max) {
		float d = Mth.wrapDegrees(alvo - yaw);
		float passo = Math.max(0.3F, Math.min(max, Math.abs(d) * 0.6F));
		if (Math.abs(d) <= passo) {
			yaw = Mth.wrapDegrees(alvo);
			return true;
		}
		yaw = Mth.wrapDegrees(yaw + Math.signum(d) * passo);
		return false;
	}

	// ================================================================ Perfil de altura

	private double alturaEm(double pos, Alturas a) {
		int i = (int) pos, k = Math.min(px.length - 1, i + 1);
		double t = pos - i;
		return t == 0 ? media(i, a) : media(i, a) * (1 - t) + media(k, a) * t;
	}

	/** Média do envelope: tira as quinas da rampa sem invadir a folga (o platô é mais largo que a janela). */
	private double media(int i, Alturas a) {
		double t = 0;
		for (int k = i - MEDIA; k <= i + MEDIA; k++)
			t += envelope(k, a);
		return t / (2 * MEDIA + 1);
	}

	private double envelope(int i, Alturas a) {
		double m = g + CRUZEIRO;
		for (int j = Math.max(0, i - ALCANCE); j <= Math.min(px.length - 1, i + ALCANCE); j++) {
			int h = obstaculo(j, a);
			if (h != DESCONHECIDA)
				m = Math.max(m, h + FOLGA - RAMPA * Math.max(0, Math.abs(i - j) - PLATO));
		}
		return m;
	}

	private int obstaculo(int j, Alturas a) {
		if (obstaculo[j] != DESCONHECIDA)
			return obstaculo[j];
		int m = DESCONHECIDA;
		if (j == 0 || j == px.length - 1) {
			// Sobre a estação o carro gira: conta o círculo inteiro.
			for (int x = -7; x <= 7; x++)
				for (int z = -7; z <= 7; z++)
					if (x * x + z * z <= 56) {
						int h = a.em(Mth.floor(ox + px[j]) + x, Mth.floor(oz + pz[j]) + z);
						if (h == DESCONHECIDA)
							return DESCONHECIDA;
						m = Math.max(m, h);
					}
		} else {
			// Tudo o que fica debaixo do casco inteiro, na direção que ele tem ali (nas curvas, proa e popa varrem os lados).
			double r = Math.toRadians(rumo[j]), fx = -Math.sin(r), fz = Math.cos(r);
			double cx = ox + px[j], cz = oz + pz[j];
			for (int x = Mth.floor(cx) - 9; x <= Mth.floor(cx) + 9; x++)
				for (int z = Mth.floor(cz) - 9; z <= Mth.floor(cz) + 9; z++) {
					// Toda coluna que toca o casco com folga (0,7 = meia diagonal do bloco), sem pular postes finos.
					double dx = x + 0.5 - cx, dz = z + 0.5 - cz;
					if (Math.abs(dx * fx + dz * fz) > 8.7 || Math.abs(dx * fz - dz * fx) > 3.2 + 0.7)
						continue;
					int h = a.em(x, z);
					if (h == DESCONHECIDA)
						return DESCONHECIDA;
					m = Math.max(m, h);
				}
		}
		return obstaculo[j] = m;
	}

	// ================================================================ Consulta

	public void segurar(boolean b) {
		segurar = b;
	}

	/** Blocos que faltam até a estação. */
	public int falta() {
		return px.length - 1 - (int) s;
	}

	public Fase fase() {
		return fase;
	}

	public double relX() {
		int i = (int) s;
		return Mth.lerp(s - i, px[i], px[Math.min(px.length - 1, i + 1)]);
	}

	public double relZ() {
		int i = (int) s;
		return Mth.lerp(s - i, pz[i], pz[Math.min(px.length - 1, i + 1)]);
	}

	public double x() {
		return ox + relX();
	}

	public double z() {
		return oz + relZ();
	}

	public double y() {
		return y;
	}

	public float yaw() {
		return yaw;
	}

	public double velocidade() {
		return v;
	}

	/** Índice do ponto atual da rota. */
	public int indice() {
		return (int) s;
	}

	public double[][] rota() {
		return new double[][]{px, pz};
	}

	/** Blocos necessários para parar a partir da velocidade atual. */
	public int frenagem() {
		return (int) Math.ceil(v * v / (2 * ACEL)) + 4;
	}
}
