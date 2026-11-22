package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.ArrayList;

/**
 * Geometria determinística (pela seed) da região-piloto: Desfiladeiro de Cinza (entrada), Vale dos Suicidas (elipse
 * funda com paredões, refúgios numerados, Praça do Embarque, Fonte Turva, Pedra da Prece), Trilha dos Lírios até o
 * Mirante da Legião (saída garantida) e, em área própria e afastada, a Colônia de Recuperação com o hospital
 * inspirado no Hospital Maria de Nazaré. Tudo é regra pura (testável sem mundo).
 * <p>
 * Sistema de coordenadas: {@code u} = direção radial (da origem para fora), {@code t} = tangente. O Vale fica na
 * faixa 3 do mapa conceitual (600–1100 blocos do Posto Central), no setor de ~70°.
 */
public record LayoutVale(double ux, double uz, int cx, int cz, int a, int b, int borda, int fundo, int corredor, int anel, boolean comHospital) {

	/** Refúgio numerado (caverna rasa no paredão): posição no fundo do vale, direção para dentro do paredão e a placa. */
	public record Refugio(int numero, int via, int x, int z, double dx, double dz) {
		public String rotulo() {
			return "Ref. " + numero + " · Via " + via;
		}
	}

	/** Refúgio principal da missão "Aprendiz da caravana" (doc NPCS §3). */
	public static final int REFUGIO_MISSAO = 36, VIA_MISSAO = 48;
	private static final int[][] NUMEROS = {{12, 7}, {REFUGIO_MISSAO, VIA_MISSAO}, {3, 15}, {21, 9}, {8, 30}, {17, 22}};
	private static final double[] ANGULOS_REFUGIO = {0, 35, 145, 180, 215, 325};

	/** Layout do mundo real para uma seed. */
	public static LayoutVale planejar(long seed) {
		RandomSource r = RandomSource.create(seed ^ 0x0A1E_5AB3_D0L);
		double ang = Math.toRadians(70 + (r.nextDouble() - 0.5) * 20);
		int dist = 760 + r.nextInt(81);
		double ux = Math.cos(ang), uz = Math.sin(ang);
		return new LayoutVale(ux, uz, (int) Math.round(ux * dist), (int) Math.round(uz * dist), 44, 30, 64, 48, 32, 5, true);
	}

	/** Layout em miniatura (GameTests): mesma lógica, sem hospital, centrado em (x, z) e com a borda em {@code y}. */
	public static LayoutVale miniatura(int x, int z, int y) {
		return new LayoutVale(1, 0, x, z, 7, 5, y, y - 4, 8, 2, false);
	}

	public int profundidade() {
		return borda - fundo;
	}

	// ---------------------------------------------------------------- Projeções

	/** Componente tangencial do ponto (x, z) em relação ao centro. */
	public double t(double x, double z) {
		return (x - cx) * -uz + (z - cz) * ux;
	}

	/** Componente radial do ponto (x, z) em relação ao centro. */
	public double u(double x, double z) {
		return (x - cx) * ux + (z - cz) * uz;
	}

	/** Ponto a partir de (t, u) relativos ao centro. */
	public BlockPos ponto(double t, double u, int y) {
		return new BlockPos((int) Math.round(cx + t * -uz + u * ux), y, (int) Math.round(cz + t * ux + u * uz));
	}

	/** Valor da elipse: ≤ 1 dentro do vale. */
	public double elipse(double x, double z) {
		double tt = t(x, z) / a, uu = u(x, z) / b;
		return tt * tt + uu * uu;
	}

	public boolean dentroDoVale(double x, double z) {
		return elipse(x, z) <= 1.0;
	}

	/** No anel de paredões (fora do vale, até {@link #anel} blocos além da borda da elipse). */
	public boolean noParedao(double x, double z) {
		double tt = t(x, z) / (a + anel), uu = u(x, z) / (b + anel);
		return !dentroDoVale(x, z) && tt * tt + uu * uu <= 1.0;
	}

	/**
	 * Posição ao longo de um corredor de rampa: {@code lado} = -1 (Desfiladeiro, voltado para a origem) ou +1 (Trilha
	 * dos Lírios, para fora). Devolve {s, l}: s = distância a partir da borda da elipse (0) para fora; l = lateral.
	 */
	public double[] corredor(double x, double z, int lado) {
		double uu = u(x, z) * lado, tt = t(x, z) * lado;
		return new double[]{uu - b, tt};
	}

	/** Dentro da faixa de um corredor (inclui as paredes laterais: |l| ≤ 3) e do trecho -2..corredor+6. */
	public boolean noCorredor(double x, double z, int lado) {
		double[] c = corredor(x, z, lado);
		return c[0] >= -2 && c[0] <= corredor + 6 && Math.abs(c[1]) <= 3.5;
	}

	/** Altura do piso do corredor na distância {@code s} (rampa: 1 bloco a cada 2). */
	public int pisoCorredor(double s) {
		if (s <= 0)
			return fundo;
		return Math.min(borda, fundo + (int) Math.floor(s * profundidade() / (double) corredor));
	}

	// ---------------------------------------------------------------- Pontos de interesse

	/** Topo do Desfiladeiro (onde o aviso aparece e o batedor espera). */
	public BlockPos entrada() {
		return ponto(0, -(b + corredor + 4), borda);
	}

	/** Fim da Trilha dos Lírios / porta do Mirante. */
	public BlockPos mirante() {
		return ponto(0, b + corredor + 9, borda);
	}

	/** Ponto de chegada dentro do Mirante (sobre o piso). */
	public BlockPos miranteChegada() {
		return mirante().above();
	}

	public BlockPos praca() {
		return ponto(-a * 0.45, 0, fundo);
	}

	public BlockPos fonteTurva() {
		return ponto(a * 0.35, -b * 0.3, fundo);
	}

	public BlockPos pedraPrece() {
		return ponto(a * 0.1, b * 0.4, fundo);
	}

	public List<Refugio> refugios() {
		List<Refugio> r = new ArrayList<>();
		for (int i = 0; i < ANGULOS_REFUGIO.length; i++) {
			double f = Math.toRadians(ANGULOS_REFUGIO[i]);
			double tt = Math.cos(f) * (a - 1), uu = Math.sin(f) * (b - 1);
			BlockPos p = ponto(tt, uu, fundo);
			// direção "para fora" (normal aproximada da elipse) no plano do mundo
			double nt = Math.cos(f) / a, nu = Math.sin(f) / b, n = Math.sqrt(nt * nt + nu * nu);
			nt /= n;
			nu /= n;
			double dx = nt * -uz + nu * ux, dz = nt * ux + nu * uz;
			r.add(new Refugio(NUMEROS[i][0], NUMEROS[i][1], p.getX(), p.getZ(), dx, dz));
		}
		return r;
	}

	public Refugio refugioMissao() {
		return refugios().stream().filter(f -> f.numero() == REFUGIO_MISSAO).findFirst().orElseThrow();
	}

	// ---------------------------------------------------------------- Colônia de Recuperação (área própria)

	public static final int HOSP_MEIO = 32;
	public static final int HOSP_Y = 66;

	/** Centro da Colônia de Recuperação: longe do Vale, na mesma direção (fora do Umbral "comum"). */
	public BlockPos hospital() {
		return ponto(0, b + 300, HOSP_Y);
	}

	public boolean naColonia(double x, double z) {
		if (!comHospital)
			return false;
		BlockPos h = hospital();
		return Math.abs(x - h.getX()) <= HOSP_MEIO + 8 && Math.abs(z - h.getZ()) <= HOSP_MEIO + 8;
	}

	/** Chegada do comboio: logo depois do portão (lado norte, z menor). */
	public BlockPos hospitalChegada() {
		return hospital().offset(0, 0, -HOSP_MEIO + 5);
	}

	/** Raio do "escudo" do Mirante (área de amparo). */
	public static final int RAIO_MIRANTE = 9;

	public boolean noMirante(double x, double z) {
		BlockPos m = mirante();
		double dx = x - m.getX(), dz = z - m.getZ();
		return dx * dx + dz * dz <= RAIO_MIRANTE * RAIO_MIRANTE;
	}

	/** Distância (horizontal) até o Mirante. */
	public double distanciaMirante(double x, double z) {
		BlockPos m = mirante();
		return Math.sqrt((x - m.getX()) * (x - m.getX()) + (z - m.getZ()) * (z - m.getZ()));
	}

	/**
	 * Comprimento aproximado da trilha de um ponto do Vale até o Mirante: anda pelo fundo até a base da Trilha dos
	 * Lírios e sobe a rampa. Usado no teste de "sem área sem saída" (≤ 400 blocos, MAPA §4).
	 */
	public double trilhaAteMirante(double x, double z) {
		BlockPos base = ponto(0, b - 1, fundo);
		double dx = x - base.getX(), dz = z - base.getZ();
		return Math.sqrt(dx * dx + dz * dz) * 1.4 + corredor + 9;
	}
}
