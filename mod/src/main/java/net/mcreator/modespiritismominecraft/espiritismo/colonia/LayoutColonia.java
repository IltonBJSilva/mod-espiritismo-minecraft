package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Mapa lógico de Nosso Lar — só geometria, sem tocar no mundo (testável). Traçado v4: a cidade em ESTRELA.
 * <p>
 * De onde vem cada coisa:
 * <ul>
 * <li><b>do livro</b> (<i>Nosso Lar</i>, André Luiz / Chico Xavier, FEB): a Governadoria no centro de uma praça, "ponto de
 * convergência dos seis ministérios", que dela partem em forma triangular, com torres altas (cap. 8); os seis Ministérios
 * (cap. 8); a muralha e o portão (caps. 3 e 9); o Bosque das Águas, o Rio Azul e o aeróbus (cap. 10); o parque hospitalar
 * (caps. 3 e 4); o Campo da Música (cap. 45); as avenidas largas e arborizadas (cap. 8);</li>
 * <li><b>das plantas de Heigorina Cunha</b> (<i>Cidade no Além</i>, IDE), só como inspiração: a estrela de seis pontas
 * dentro de um círculo, um Ministério por ponta, quarteirões nas pontas, parques entre elas e anéis de residências;</li>
 * <li><b>dos filmes</b>, só como inspiração: cúpulas de vidro, alamedas claras entre canteiros coloridos, casas brancas de
 * cobertura curva, a luz que sobe do centro, o lago com a Terra atrás, bancos que pairam, o túnel de glicínias;</li>
 * <li><b>do jogo</b>: medidas, linhas e estações do aeróbus, canal com pontes, pracinhas, quarteirões, Mirante da Terra,
 * postos de orientação, oficinas e torre de comunicação.</li>
 * </ul>
 * Coordenadas relativas ao centro da praça da Governadoria (dx, dz); y = 0 é o nível do chão da cidade (g).
 * Ângulos em graus no plano do Minecraft: 0 = leste (+X), 90 = sul (+Z), 180 = oeste, 270 = norte.
 */
public final class LayoutColonia {
	private LayoutColonia() {
	}

	/** Versão do traçado (gravada nos pontos, no estado da cidade e em cada chunk). */
	public static final int VERSAO = 7;
	/** Tamanho da estação de pouso do aeróbus (leste-oeste × norte-sul). */
	public static final int ESTACAO_LARG = 19, ESTACAO_PROF = 17;

	public static final int R_PRACA = 110;
	/** Anel dos Ministérios. */
	public static final int ANEL1 = 128;
	/** Canal circular do Rio Azul (água um bloco abaixo do chão, com pontes nas avenidas). */
	public static final int R_CANAL = 156;
	public static final double MEIO_CANAL = 3.5;
	public static final int R_MINISTERIO = 206;
	/** Distância do centro às seis avenidas retas que desenham a estrela. */
	public static final int R_ESTRELA = 260;
	/** Distância do centro à ponta de cada triângulo. */
	public static final int R_PONTA = 520;
	/** Anel dos Parques. */
	public static final int ANEL2 = 400;
	/** Anel dos Bairros. */
	public static final int ANEL3 = 545;
	/** Alamedas circulares dos bairros residenciais. */
	public static final int ANEL_BAIRROS = 590, ANEL_BAIRROS_2 = 635;
	/** Anel da Muralha. */
	public static final int ANEL4 = 676;
	/**
	 * Raio do EIXO da muralha. Semântica estável (usada por {@code dimensao.Planos} para a zona de transição): quem
	 * está a menos de {@code R_MURO - 1.5} do centro está dentro da colônia.
	 */
	public static final int R_MURO = 700;
	/** Meia-espessura da muralha (7 blocos no total). */
	public static final double MEIA_MURALHA = 3.5;
	/** Até aqui o chão é plano na altura da cidade. */
	public static final int R_PLANO = 716;
	/** Entre R_PLANO e R_TALUDE o chão sobe/desce suavemente até o terreno natural (talude). */
	public static final int R_TALUDE = 772;
	/** Faixa externa onde só se fixam as folhas de árvores cortadas pela metade (para não caírem). */
	public static final int R_MARGEM = 780;
	/** Meia-largura das avenidas radiais, eixos e lados da estrela (largura total 9). */
	public static final double MEIA_AVENIDA = 4.5;
	/** Meia-largura dos anéis viários (largura total 9). */
	public static final double MEIA_ANEL = 4.5;
	/** Meia-largura das alamedas (largura total 5). */
	public static final double MEIA_ALAMEDA = 2.5;

	/** Avenidas radiais que passam pelos parques, nas divisas dos setores. */
	public static final int[] AVENIDAS = {30, 90, 150, 210, 270, 330};
	/** Eixos das pontas da estrela (um por Ministério); os de 0 e 180 chegam aos portões. */
	public static final int[] EIXOS = {0, 60, 120, 180, 240, 300};
	public static final int[] PORTOES = {270, 90, 0, 180};
	public static final String[] NOMES_PORTOES = {"portao_norte", "portao_sul", "portao_leste", "portao_oeste"};
	public static final String[] NOMES_POSTOS = {"posto_norte", "posto_sul", "posto_leste", "posto_oeste"};
	public static final String[] PONTOS_CARDEAIS = {"Norte", "Sul", "Leste", "Oeste"};

	/** Os seis Ministérios (nomes conferidos em Nosso Lar, cap. 8), cada um numa ponta da estrela, em ordem de ângulo. */
	public enum Setor {
		ESCLARECIMENTO(0, "esclarecimento", "Ministério do", "Esclarecimento"),
		UNIAO_DIVINA(60, "uniao_divina", "Ministério da", "União Divina"),
		ELEVACAO(120, "elevacao", "Ministério da", "Elevação"),
		AUXILIO(180, "auxilio", "Ministério do", "Auxílio"),
		REGENERACAO(240, "regeneracao", "Ministério da", "Regeneração"),
		COMUNICACAO(300, "comunicacao", "Ministério da", "Comunicação");

		public final int angulo;
		public final String id;
		public final String linha1, linha2;

		Setor(int angulo, String id, String linha1, String linha2) {
			this.angulo = angulo;
			this.id = id;
			this.linha1 = linha1;
			this.linha2 = linha2;
		}

		public String nome() {
			return linha1 + " " + linha2;
		}

		public static Setor de(double anguloGraus) {
			double a = ((anguloGraus % 360) + 360 + 30) % 360;
			return values()[(int) (a / 60)];
		}
	}

	public enum Tipo {
		GOVERNADORIA, MINISTERIO, CAMARAS, HOSPITAL, BIBLIOTECA, ESCOLA, MIRANTE, RESERVATORIO, ESTACAO, CASA,
		// v3
		AUDITORIO, JARDIM, CAMPO_MUSICA, TORRE, OFICINAS, POSTO,
		// v4
		PREDIO, PRACINHA, PAVILHAO, GLICINIAS, CASCATA, MIRANTE_TERRA
	}

	/**
	 * Um edifício: centro (cx, cz), tamanho em X e Z, lado da porta. {@code essencial} = área de chegada, atril da
	 * reencarnação e mirante (feitos também fora de Nosso Lar, nos testes).
	 */
	public record Edificio(String id, Tipo tipo, int cx, int cz, int largX, int profZ, Direction porta, boolean essencial, Setor setor, int variante) {
		public int x0() {
			return cx - largX / 2;
		}

		public int z0() {
			return cz - profZ / 2;
		}

		public int x1() {
			return x0() + largX - 1;
		}

		public int z1() {
			return z0() + profZ - 1;
		}

		/** Bloco do chão logo à frente da porta (do lado de fora). */
		public int[] frente(int distancia) {
			return switch (porta) {
				case NORTH -> new int[]{cx, z0() - distancia};
				case SOUTH -> new int[]{cx, z1() + distancia};
				case WEST -> new int[]{x0() - distancia, cz};
				default -> new int[]{x1() + distancia, cz};
			};
		}

		public boolean contem(int dx, int dz, int margem) {
			return dx >= x0() - margem && dx <= x1() + margem && dz >= z0() - margem && dz <= z1() + margem;
		}

		/** Raio do círculo (em volta do centro) que contém a planta do edifício. */
		public int alcance() {
			return (int) Math.ceil(Math.sqrt(largX * largX + profZ * profZ) / 2.0) + 1;
		}
	}

	/** Retângulo relativo (inclusivo). */
	public record Retangulo(int x0, int z0, int x1, int z1) {
		public boolean contem(int dx, int dz) {
			return dx >= x0 && dx <= x1 && dz >= z0 && dz <= z1;
		}
	}

	// ================================================================ Geometria básica

	private static final double[] COS = new double[360], SIN = new double[360];
	static {
		for (int i = 0; i < 360; i++) {
			COS[i] = Math.cos(Math.toRadians(i));
			SIN[i] = Math.sin(Math.toRadians(i));
		}
	}

	public static int[] polar(double anguloGraus, double raio) {
		double a = Math.toRadians(anguloGraus);
		return new int[]{(int) Math.round(Math.cos(a) * raio), (int) Math.round(Math.sin(a) * raio)};
	}

	/** Ponto a {@code u} do centro na direção do ângulo e {@code v} para o lado (sentido dos ângulos crescentes). */
	public static int[] local(double anguloGraus, double u, double v) {
		double a = Math.toRadians(anguloGraus), c = Math.cos(a), s = Math.sin(a);
		return new int[]{(int) Math.round(c * u - s * v), (int) Math.round(s * u + c * v)};
	}

	public static double raio(double dx, double dz) {
		return Math.sqrt(dx * dx + dz * dz);
	}

	public static double angulo(double dx, double dz) {
		double a = Math.toDegrees(Math.atan2(dz, dx));
		return a < 0 ? a + 360 : a;
	}

	/** Distância perpendicular do ponto ao raio que sai do centro no ângulo dado (infinito se estiver "atrás"). */
	public static double distRaio(double dx, double dz, double anguloGraus) {
		double a = Math.toRadians(anguloGraus);
		double c = Math.cos(a), s = Math.sin(a);
		if (dx * c + dz * s < 0)
			return Double.MAX_VALUE;
		return Math.abs(dx * s - dz * c);
	}

	/** Igual a {@link #distRaio(double, double, double)}, para ângulos inteiros (tabela de senos). */
	public static double distRaio(double dx, double dz, int anguloGraus) {
		int a = ((anguloGraus % 360) + 360) % 360;
		if (dx * COS[a] + dz * SIN[a] < 0)
			return Double.MAX_VALUE;
		return Math.abs(dx * SIN[a] - dz * COS[a]);
	}

	/** Avanço ao longo do ângulo (projeção) e afastamento lateral (com sinal). */
	static double ao(double dx, double dz, int ang) {
		return dx * COS[ang] + dz * SIN[ang];
	}

	static double lado(double dx, double dz, int ang) {
		return -dx * SIN[ang] + dz * COS[ang];
	}

	/** Porta virada para o centro (lado cardeal mais próximo da direção ao centro). */
	public static Direction portaParaCentro(int cx, int cz) {
		if (Math.abs(cx) >= Math.abs(cz))
			return cx > 0 ? Direction.WEST : Direction.EAST;
		return cz > 0 ? Direction.NORTH : Direction.SOUTH;
	}

	/** Lado cardeal mais próximo do vetor. */
	static Direction rumo(double vx, double vz) {
		if (Math.abs(vx) >= Math.abs(vz))
			return vx > 0 ? Direction.EAST : Direction.WEST;
		return vz > 0 ? Direction.SOUTH : Direction.NORTH;
	}

	/** Ângulo (0..300) da ponta da estrela em que o ponto está, ou -1 (hexágono central, parques, bairros). */
	public static int ponta(double dx, double dz) {
		for (int a : EIXOS) {
			double u = ao(dx, dz, a);
			if (u > R_ESTRELA && Math.abs(lado(dx, dz, a)) < (R_PONTA - u) * 0.57735)
				return a;
		}
		return -1;
	}

	/** Regiões da cidade (para o paisagismo). */
	public enum Regiao {
		PRACA, MINISTERIOS, PONTA, PARQUE, BAIRRO, CINTURAO, FORA
	}

	public static Regiao regiao(double dx, double dz) {
		double r = raio(dx, dz);
		if (r <= R_PRACA)
			return Regiao.PRACA;
		if (r > R_MURO)
			return Regiao.FORA;
		if (r > ANEL4)
			return Regiao.CINTURAO;
		if (r > ANEL3)
			return Regiao.BAIRRO;
		if (ponta(dx, dz) >= 0)
			return Regiao.PONTA;
		for (int a : EIXOS)
			if (ao(dx, dz, a) > R_ESTRELA)
				return Regiao.PARQUE;
		return Regiao.MINISTERIOS;
	}

	/** Bairros residenciais: os anéis de casas entre o anel dos bairros e o da muralha. */
	public static boolean residencial(double dx, double dz) {
		return regiao(dx, dz) == Regiao.BAIRRO;
	}

	// ================================================================ Águas: lago, Rio Azul e canal

	/** Centro do lago do Bosque das Águas: no eixo sul, com a Terra ao fundo. */
	public static final int R_LAGO = 475;
	private static final double LAGO_Z = 52, LAGO_X = 130;

	/** Lago do Bosque das Águas (elipse larga); valor <= 1 = água. */
	public static double lagoBosque(int dx, int dz) {
		double u = (dz - R_LAGO) / LAGO_Z, v = dx / LAGO_X;
		return u * u + v * v;
	}

	/** Eixo do Rio Azul: do canal ao lago, serpenteando a oeste da avenida sul. */
	static double eixoRio(double z) {
		return -36 - 13 * Math.sin((z - R_CANAL) / 34.0);
	}

	/** 0 = seco; 1 = água (canal, Rio Azul ou lago); 2 = margem calçada do canal/rio. */
	public static int agua(int dx, int dz) {
		double r = raio(dx, dz);
		if (r > ANEL3 - 12 || r < R_CANAL - 6)
			return 0;
		if (lagoBosque(dx, dz) <= 1.0)
			return 1;
		double dc = Math.abs(r - R_CANAL);
		double dr = Double.MAX_VALUE;
		if (dz > 140 && dz <= R_LAGO && r >= R_CANAL)
			dr = Math.abs(dx - eixoRio(dz)) * 0.94;
		if (dc <= MEIO_CANAL || dr <= 4)
			return 1;
		if (dc <= MEIO_CANAL + 1 || dr <= 5)
			return 2;
		return 0;
	}

	// ================================================================ Vias

	private static final int MEIA_FACHADA = 45, MEIO_FUNDO = 22;

	/** Dentro do lote de um Ministério (com margem)? As avenidas param nele. */
	private static boolean loteMinisterio(int dx, int dz, int margem) {
		for (int a : EIXOS) {
			int cx = (int) Math.round(COS[a] * R_MINISTERIO), cz = (int) Math.round(SIN[a] * R_MINISTERIO);
			boolean ns = Math.abs(cz) > Math.abs(cx);
			int mx = (ns ? MEIA_FACHADA : MEIO_FUNDO) + margem, mz = (ns ? MEIO_FUNDO : MEIA_FACHADA) + margem;
			if (Math.abs(dx - cx) <= mx && Math.abs(dz - cz) <= mz)
				return true;
		}
		return false;
	}

	/** Distância ao eixo da avenida radial (ou eixo de ponta) mais próxima que passa por ali, ou infinito. */
	public static double eixoAvenida(int dx, int dz) {
		double r = raio(dx, dz);
		double d = Double.MAX_VALUE;
		for (int a : AVENIDAS)
			if (a % 90 == 0 || r <= ANEL3 + MEIA_ANEL)
				d = Math.min(d, distRaio(dx, dz, a));
		for (int a : EIXOS)
			if (a % 180 == 0 || r <= ANEL3 + MEIA_ANEL)
				d = Math.min(d, distRaio(dx, dz, a));
		if (d <= MEIA_AVENIDA + 2 && loteMinisterio(dx, dz, 1))
			return Double.MAX_VALUE;
		return d;
	}

	/** Distância à avenida reta da estrela mais próxima, ou infinito. */
	public static double ladoEstrela(double dx, double dz) {
		double d = Double.MAX_VALUE;
		for (int a : EIXOS)
			if (Math.abs(lado(dx, dz, a)) <= 451)
				d = Math.min(d, Math.abs(ao(dx, dz, a) - R_ESTRELA));
		return d;
	}

	/** Raio do passeio sinuoso que corre pelos parques, por fora dos grandes equipamentos. */
	private static double passeio(int dx, int dz) {
		return 514 + 6 * Math.sin(Math.toRadians(angulo(dx, dz) * 18));
	}

	private static int viaCalculada(int dx, int dz) {
		double r = raio(dx, dz);
		if (r <= R_PRACA || r >= R_MURO + MEIA_MURALHA)
			return 0;
		double d = Math.min(eixoAvenida(dx, dz), r < R_PONTA + 8 ? ladoEstrela(dx, dz) : Double.MAX_VALUE);
		for (int anel : new int[]{ANEL1, ANEL2, ANEL3, ANEL4})
			d = Math.min(d, Math.abs(r - anel));
		if (d <= MEIA_AVENIDA)
			return d > MEIA_AVENIDA - 1 ? 2 : 1;
		if (r > ANEL3 && r < ANEL4) {
			if (Math.abs(r - ANEL_BAIRROS) <= MEIA_ALAMEDA || Math.abs(r - ANEL_BAIRROS_2) <= MEIA_ALAMEDA)
				return 3;
			for (int a = 0; a < 360; a += 15)
				if (distRaio(dx, dz, a) <= MEIA_ALAMEDA)
					return 3;
		} else {
			int p = ponta(dx, dz);
			if (p >= 0) {
				double u = ao(dx, dz, p);
				if (Math.abs(u - 330) <= MEIA_ALAMEDA || Math.abs(u - 455) <= MEIA_ALAMEDA)
					return 3;
			} else if (r > 495 && r < ANEL3 && Math.abs(r - passeio(dx, dz)) <= MEIA_ALAMEDA && lagoBosque(dx, dz) > 1.3)
				return 3;
		}
		return 0;
	}

	/** 0 = nada; 1 = pista (avenida/anel); 2 = guia da pista; 3 = alameda. */
	public static int via(int dx, int dz) {
		return switch (chao(dx, dz)) {
			case AVENIDA -> 1;
			case BORDA -> 2;
			case ALAMEDA -> 3;
			case PONTE -> viaCalculada(dx, dz);
			default -> 0;
		};
	}

	// ================================================================ Chão da cidade

	public enum Chao {
		GRAMA, PRACA, AVENIDA, BORDA, ALAMEDA, MURO, AGUA,
		/** Margem calçada do canal e do rio. */
		MARGEM,
		/** Via passando sobre a água: tabuleiro de ponte (a água segue por baixo). */
		PONTE
	}

	private static final Chao[] CHAOS = Chao.values();
	/** Lado das grades pré-calculadas (uma célula por coluna). */
	static final int LADO = 2 * R_MARGEM + 1;

	/** Grade do chão, calculada uma vez (consulta em tempo constante, segura entre threads). */
	private static final class Grade {
		static final byte[] CHAO = calcularGrade();
	}

	/** (fora da classe Grade de propósito: as threads da conta não podem depender da classe que ainda está nascendo) */
	private static byte[] calcularGrade() {
		byte[] g = new byte[LADO * LADO];
		java.util.stream.IntStream.range(0, LADO).parallel().forEach(ix -> {
			for (int iz = 0; iz < LADO; iz++)
				g[ix * LADO + iz] = (byte) chaoCalculado(ix - R_MARGEM, iz - R_MARGEM).ordinal();
		});
		return g;
	}

	private static Chao chaoCalculado(int dx, int dz) {
		double r = raio(dx, dz);
		if (r > R_MURO + MEIA_MURALHA)
			return Chao.GRAMA;
		if (r >= R_MURO - MEIA_MURALHA)
			return Chao.MURO;
		if (r <= R_PRACA)
			return Chao.PRACA;
		int via = viaCalculada(dx, dz);
		int agua = agua(dx, dz);
		if (via != 0) {
			if (agua == 1)
				return Chao.PONTE;
			return via == 1 ? Chao.AVENIDA : via == 2 ? Chao.BORDA : Chao.ALAMEDA;
		}
		if (agua == 1)
			return Chao.AGUA;
		if (agua == 2)
			return Chao.MARGEM;
		return Chao.GRAMA;
	}

	/** O que vai no chão (y = 0) em (dx, dz). Edifícios põem o próprio piso depois. */
	public static Chao chao(int dx, int dz) {
		if (dx < -R_MARGEM || dz < -R_MARGEM || dx > R_MARGEM || dz > R_MARGEM)
			return Chao.GRAMA;
		return CHAOS[Grade.CHAO[(dx + R_MARGEM) * LADO + dz + R_MARGEM]];
	}

	// ================================================================ Edifícios

	/** Tudo o que se deriva do traçado, montado uma vez (o inicializador de classe cuida das threads). */
	private static final class Dados {
		static final List<Edificio> EDIFICIOS;
		static final Map<String, Edificio> POR_ID = new HashMap<>();
		/** Distância (Chebyshev, saturada em 15) de cada coluna ao edifício mais próximo. */
		static final byte[] DISTANCIA = new byte[LADO * LADO];
		static {
			EDIFICIOS = List.copyOf(new Montagem().montar());
			for (Edificio e : EDIFICIOS)
				POR_ID.put(e.id(), e);
			java.util.Arrays.fill(DISTANCIA, (byte) 15);
			for (Edificio e : EDIFICIOS)
				for (int x = Math.max(-R_MARGEM, e.x0() - 14); x <= Math.min(R_MARGEM, e.x1() + 14); x++)
					for (int z = Math.max(-R_MARGEM, e.z0() - 14); z <= Math.min(R_MARGEM, e.z1() + 14); z++) {
						int m = Math.max(0, Math.max(Math.max(e.x0() - x, x - e.x1()), Math.max(e.z0() - z, z - e.z1())));
						int k = (x + R_MARGEM) * LADO + z + R_MARGEM;
						if (DISTANCIA[k] > m)
							DISTANCIA[k] = (byte) m;
					}
		}
	}

	/** Coloca os edifícios um a um, garantindo que cada lote caiba no gramado sem encostar nos outros. */
	private static final class Montagem {
		final List<Edificio> l = new ArrayList<>();
		final byte[] ocupado = new byte[LADO * LADO];
		int casas, predios;

		boolean cabe(int cx, int cz, int lx, int lz, int folga) {
			int x0 = cx - lx / 2, z0 = cz - lz / 2, x1 = x0 + lx - 1, z1 = z0 + lz - 1;
			if (Math.max(Math.max(Math.abs(x0), Math.abs(x1)), Math.max(Math.abs(z0), Math.abs(z1))) > R_MURO - 10)
				return false;
			for (int x = x0 - folga; x <= x1 + folga; x++)
				for (int z = z0 - folga; z <= z1 + folga; z++) {
					if (ocupado[(x + R_MARGEM) * LADO + z + R_MARGEM] != 0)
						return false;
					if (x >= x0 - 1 && x <= x1 + 1 && z >= z0 - 1 && z <= z1 + 1 && chao(x, z) != Chao.GRAMA)
						return false;
				}
			return raio(Math.max(Math.abs(x0), Math.abs(x1)), Math.max(Math.abs(z0), Math.abs(z1))) < R_MURO - 8;
		}

		Edificio por(Edificio e) {
			for (int x = e.x0(); x <= e.x1(); x++)
				for (int z = e.z0(); z <= e.z1(); z++)
					ocupado[(x + R_MARGEM) * LADO + z + R_MARGEM] = 1;
			l.add(e);
			return e;
		}

		/** Edifício com a frente ({@code larg}) no lado da porta e a profundidade {@code prof} para trás. */
		Edificio ed(String id, Tipo tipo, int cx, int cz, int larg, int prof, Direction porta, boolean essencial, Setor s, int variante) {
			boolean ns = porta.getAxis() == Direction.Axis.Z;
			return new Edificio(id, tipo, cx, cz, ns ? larg : prof, ns ? prof : larg, porta, essencial, s, variante);
		}

		/** Põe o edifício no lugar livre mais próximo do alvo (até {@code busca} blocos). */
		Edificio perto(String id, Tipo tipo, int[] alvo, int larg, int prof, Direction porta, boolean essencial, int variante, int folga, int busca) {
			boolean ns = porta.getAxis() == Direction.Axis.Z;
			int lx = ns ? larg : prof, lz = ns ? prof : larg;
			for (int r = 0; r <= busca; r++)
				for (int x = -r; x <= r; x++)
					for (int z = -r; z <= r; z++)
						if (Math.max(Math.abs(x), Math.abs(z)) == r && cabe(alvo[0] + x, alvo[1] + z, lx, lz, folga))
							return por(ed(id, tipo, alvo[0] + x, alvo[1] + z, larg, prof, porta, essencial, Setor.de(angulo(alvo[0] + x, alvo[1] + z)), variante));
			throw new IllegalStateException("sem lugar para " + id + " perto de " + alvo[0] + ", " + alvo[1]);
		}

		static int sorte(int a, int b, int c) {
			long h = a * 341873128712L + b * 132897987541L + c * 42317861L + 1944;
			h ^= h >>> 31;
			h *= 0x9E3779B97F4A7C15L;
			h ^= h >>> 29;
			return (int) (h & 0x7fffffff);
		}

		List<Edificio> montar() {
			por(new Edificio("governadoria", Tipo.GOVERNADORIA, 0, 0, 97, 97, Direction.SOUTH, false, null, 0));
			for (Setor s : Setor.values()) {
				int[] c = polar(s.angulo, R_MINISTERIO);
				Direction porta = portaParaCentro(c[0], c[1]);
				por(ed(s.id, s == Setor.REGENERACAO ? Tipo.CAMARAS : Tipo.MINISTERIO, c[0], c[1], 91, 45, porta, s == Setor.REGENERACAO || s == Setor.AUXILIO, s, 0));
			}
			// Estações do aeróbus (sempre com o atril no centro e o embarque ao sul dele).
			// A central fica na própria praça da Governadoria, com a entrada para a avenida leste.
			for (String[] e : ESTACOES) {
				int[] c = polar(Double.parseDouble(e[3]), Double.parseDouble(e[4]));
				if (e[0].equals("estacao_aerobus"))
					por(ed(e[0], Tipo.ESTACAO, c[0], c[1], ESTACAO_LARG, ESTACAO_PROF, Direction.SOUTH, false, Setor.de(angulo(c[0], c[1])), 0));
				else
					perto(e[0], Tipo.ESTACAO, c, ESTACAO_LARG, ESTACAO_PROF, Direction.SOUTH, false, 0, 1, 34);
			}
			// Grandes equipamentos: um parque temático em cada vão da estrela.
			// 30° Parque do Saber
			grande("biblioteca", Tipo.BIBLIOTECA, 30, 455, -52, 41, 33);
			grande("auditorio", Tipo.AUDITORIO, 30, 455, 50, 33, 31);
			grande("escola", Tipo.ESCOLA, 30, 440, 112, 33, 25);
			grande("pavilhao_saber", Tipo.PAVILHAO, 30, 440, -112, 21, 21);
			// 90° Bosque das Águas (o lago, a cascata e o reservatório do Rio Azul)
			perto("mirante", Tipo.MIRANTE, new int[]{62, 222}, 7, 12, Direction.WEST, true, 0, 3, 16);
			perto("reservatorio", Tipo.RESERVATORIO, new int[]{-84, 330}, 21, 21, Direction.EAST, false, 0, 3, 24);
			perto("cascata", Tipo.CASCATA, new int[]{-163, 470}, 31, 21, Direction.EAST, false, 0, 2, 20);
			perto("pavilhao_aguas", Tipo.PAVILHAO, new int[]{70, 420}, 21, 21, Direction.SOUTH, false, 1, 2, 24);
			perto("mirante_terra", Tipo.MIRANTE_TERRA, polar(82, 612), 23, 23, Direction.NORTH, false, 0, 3, 20);
			// 150° Campo da Música
			grande("campo_da_musica", Tipo.CAMPO_MUSICA, 150, 460, 45, 35, 35);
			grande("pavilhao_musica", Tipo.PAVILHAO, 150, 460, -45, 21, 21);
			// 210° Parque Hospitalar
			grande("hospital", Tipo.HOSPITAL, 210, 465, -60, 57, 41);
			grande("jardins_de_cura", Tipo.JARDIM, 210, 465, 60, 55, 43);
			grande("pavilhao_cura", Tipo.PAVILHAO, 210, 440, 120, 21, 21);
			// 270° Parque das Glicínias
			grande("tunel_glicinias", Tipo.GLICINIAS, 270, 455, 32, 9, 61);
			grande("pavilhao_glicinias", Tipo.PAVILHAO, 270, 455, -45, 21, 21);
			// 330° comunicação e trabalho
			grande("torre_comunicacao", Tipo.TORRE, 330, 450, -40, 15, 15);
			grande("oficinas", Tipo.OFICINAS, 330, 450, 48, 27, 19);
			grande("pavilhao_oficinas", Tipo.PAVILHAO, 330, 445, 108, 21, 21);
			// Postos de orientação junto aos portões.
			for (int i = 0; i < PORTOES.length; i++)
				perto(NOMES_POSTOS[i], Tipo.POSTO, local(PORTOES[i], 660, -13), 7, 7, rumo(-Math.sin(Math.toRadians(PORTOES[i])), Math.cos(Math.toRadians(PORTOES[i]))), false, i, 2, 10);
			// Quarteirões das pontas da estrela e do hexágono dos Ministérios: fileiras ao longo das avenidas.
			for (int a : EIXOS) {
				for (int lado : new int[]{-1, 1}) {
					fileira(new Reta(a, 234, 505, 0), lado, 6.5, false);
					fileira(new Travessa(a, 330, 150), lado, 4.5, false);
					fileira(new Travessa(a, 455, 80), lado, 4.5, false);
					fileira(new Travessa(a, R_ESTRELA, 440), lado, 6.5, false);
				}
				fileira(new Arco(ANEL2, a - 21, a + 21), 1, 6.5, false);
				fileira(new Arco(ANEL2, a - 21, a + 21), -1, 6.5, false);
			}
			for (int a : AVENIDAS)
				for (int lado : new int[]{-1, 1})
					fileira(new Reta(a, 166, 252, 0), lado, 6.5, false);
			// Pracinhas de bairro.
			int n = 0;
			for (double r : new double[]{568, 612, 655})
				for (int k = 0; k < 24; k++)
					if ((k + n) % 3 == 0)
						tentarPracinha(polar(k * 15 + 7.5, r), n++);
					else
						n++;
			// Casas: seis fileiras voltadas para a alameda mais próxima.
			double[][] fileiras = {{ANEL3, -1, 6.5}, {ANEL_BAIRROS, 1, 4.5}, {ANEL_BAIRROS, -1, 4.5}, {ANEL_BAIRROS_2, 1, 4.5}, {ANEL_BAIRROS_2, -1, 4.5}, {ANEL4, 1, 6.5}};
			for (double[] f : fileiras)
				fileira(new Arco(f[0], 0, 360), (int) f[1], f[2], true);
			return l;
		}

		void grande(String id, Tipo tipo, int ang, double u, double v, int larg, int prof) {
			int[] p = local(ang, u, v);
			// De frente para a avenida do parque (ou, no eixo, para o centro).
			double s = v > 0 ? 1 : -1;
			Direction porta = tipo == Tipo.GLICINIAS ? portaParaCentro(p[0], p[1]) : rumo(Math.sin(Math.toRadians(ang)) * s, -Math.cos(Math.toRadians(ang)) * s);
			perto(id, tipo, p, larg, prof, porta, false, ang / 60, 3, 26);
		}

		void tentarPracinha(int[] c, int n) {
			for (int r = 0; r <= 8; r += 2)
				for (int x = -r; x <= r; x += 2)
					for (int z = -r; z <= r; z += 2)
						if (cabe(c[0] + x, c[1] + z, 15, 15, 2)) {
							por(ed("pracinha_" + n, Tipo.PRACINHA, c[0] + x, c[1] + z, 15, 15, portaParaCentro(c[0], c[1]), false, Setor.de(angulo(c[0], c[1])), n % 5));
							return;
						}
		}

		/** Preenche um lado de uma via com casas ou prédios, tão juntos quanto o traçado deixa. */
		void fileira(Curva c, int lado, double recuo, boolean casa) {
			double passo = 2;
			for (double s = 0; s <= c.comprimento(); s += passo) {
				double[] p = c.em(s);
				double nx = -p[3] * lado, nz = p[2] * lado; // normal para o lado do lote
				Direction porta = rumo(-nx, -nz);
				int h = sorte((int) Math.round(p[0]), (int) Math.round(p[1]), lado);
				int larg, prof, variante;
				if (casa) {
					larg = prof = 9;
					variante = h % 7;
				} else {
					int[] ls = {13, 15, 17, 19, 21, 23};
					larg = ls[h % ls.length];
					prof = 11 + 2 * (h / 7 % 4);
					variante = h / 31 % 1000;
				}
				boolean ns = porta.getAxis() == Direction.Axis.Z;
				int lx = ns ? larg : prof, lz = ns ? prof : larg;
				// distância do eixo ao centro: recuo + projeção do retângulo na normal
				double off = recuo + 0.5 + (Math.abs(nx) * lx + Math.abs(nz) * lz) / 2;
				if (casa)
					off += (h / 97 % 3) * 0.7;
				int cx = (int) Math.round(p[0] + nx * off), cz = (int) Math.round(p[1] + nz * off);
				double r = raio(cx, cz);
				if (casa ? r < ANEL3 || r > ANEL4 : !(r < 516 && (ponta(cx, cz) >= 0 || regiao(cx, cz) == Regiao.MINISTERIOS)))
					continue;
				if (!cabe(cx, cz, lx, lz, casa ? 4 : 3))
					continue;
				Setor st = Setor.de(angulo(cx, cz));
				if (casa)
					por(new Edificio("casa_" + casas++, Tipo.CASA, cx, cz, 9, 9, porta, false, st, variante));
				else
					por(new Edificio("predio_" + predios++, Tipo.PREDIO, cx, cz, lx, lz, porta, false, st, variante));
				s += larg;
			}
		}
	}

	// ================================================================ Curvas (eixos de vias)

	/** Eixo de uma via: {x, z, tx, tz} a {@code s} blocos do começo. */
	interface Curva {
		double comprimento();

		double[] em(double s);
	}

	/** Trecho de avenida radial. */
	record Reta(int ang, double r0, double r1, double afasta) implements Curva {
		public double comprimento() {
			return r1 - r0;
		}

		public double[] em(double s) {
			double c = COS[ang], n = SIN[ang], r = r0 + s;
			return new double[]{c * r - n * afasta, n * r + c * afasta, c, n};
		}
	}

	/** Reta perpendicular ao eixo {@code ang}, a {@code dist} do centro (lados da estrela, travessas das pontas). */
	record Travessa(int ang, double dist, double meia) implements Curva {
		public double comprimento() {
			return 2 * meia;
		}

		public double[] em(double s) {
			double c = COS[ang], n = SIN[ang], t = s - meia;
			return new double[]{c * dist - n * t, n * dist + c * t, -n, c};
		}
	}

	/** Arco de um anel. */
	record Arco(double r, double a0, double a1) implements Curva {
		public double comprimento() {
			return Math.toRadians(a1 - a0) * r;
		}

		public double[] em(double s) {
			double a = Math.toRadians(a0) + s / r, c = Math.cos(a), n = Math.sin(a);
			return new double[]{c * r, n * r, -n, c};
		}
	}

	/** Todas as avenidas e anéis largos (corredores do aeróbus e ruas arborizadas). */
	static List<Curva> vias() {
		List<Curva> c = new ArrayList<>();
		for (int r : new int[]{ANEL1, ANEL2, ANEL3, ANEL4})
			c.add(new Arco(r, 0, 360));
		for (int a : AVENIDAS)
			c.add(new Reta(a, R_PRACA + 2, a % 90 == 0 ? ANEL4 : ANEL3, 0));
		for (int a : EIXOS)
			c.add(new Reta(a, 241, a % 180 == 0 ? ANEL4 : ANEL3, 0));
		for (int a : EIXOS)
			c.add(new Travessa(a, R_ESTRELA, 450));
		return c;
	}

	// ================================================================ Consultas

	public static List<Edificio> edificios() {
		return Dados.EDIFICIOS;
	}

	public static Edificio edificio(String id) {
		return Dados.POR_ID.get(id);
	}

	/** Distância (em blocos, máx. 15) ao edifício mais próximo; 0 = dentro de um edifício. */
	public static int distanciaEdificio(int dx, int dz) {
		if (dx < -R_MARGEM || dz < -R_MARGEM || dx > R_MARGEM || dz > R_MARGEM)
			return 15;
		return Dados.DISTANCIA[(dx + R_MARGEM) * LADO + dz + R_MARGEM];
	}

	/** Dentro de algum edifício (com margem) ou do lago do Bosque? */
	public static boolean reservado(int dx, int dz, int margem) {
		return distanciaEdificio(dx, dz) <= margem || lagoBosque(dx, dz) <= 1.06;
	}

	public static boolean dentroDeEdificio(int dx, int dz, int margem) {
		return distanciaEdificio(dx, dz) <= margem;
	}

	public static final int MARGEM_ESSENCIAL = 6;

	public static Retangulo apron(Edificio e) {
		return new Retangulo(e.x0() - MARGEM_ESSENCIAL, e.z0() - MARGEM_ESSENCIAL, e.x1() + MARGEM_ESSENCIAL, e.z1() + MARGEM_ESSENCIAL);
	}

	/** Áreas (com margem) da chegada, do atril do Auxílio e do Mirante. */
	public static List<Retangulo> zonasEssenciais() {
		List<Retangulo> l = new ArrayList<>();
		for (Edificio e : edificios())
			if (e.essencial())
				l.add(apron(e));
		return l;
	}

	// ================================================================ Encostas floridas

	/** Colina suave: centro, raio e altura. Só nos parques, longe de vias, águas e prédios. */
	public record Colina(int cx, int cz, int r, int alt) {
	}

	private static final class Relevo {
		static final List<Colina> COLINAS = new ArrayList<>();
		static {
			for (int a : AVENIDAS)
				for (int[] c : new int[][]{{455, 176, 34, 10}, {455, -176, 34, 10}, {427, 106, 20, 6}, {427, -106, 20, 6}, {350, 0, 0, 0}, {362, 70, 17, 5}, {362, -70, 17, 5}, {505, 100, 22, 6},
						{505, -100, 22, 6}, {515, 150, 20, 5}, {515, -150, 20, 5}}) {
					int[] p = local(a, c[0], c[1]);
					for (int r = c[2]; r >= 14; r -= 2)
						if (livre(p[0], p[1], r)) {
							COLINAS.add(new Colina(p[0], p[1], r, Math.max(3, c[3] * r / c[2])));
							break;
						}
				}
		}

		static boolean livre(int cx, int cz, int r) {
			for (Colina c : COLINAS)
				if (raio(c.cx() - cx, c.cz() - cz) < c.r() + r)
					return false;
			for (int x = -r - 2; x <= r + 2; x++)
				for (int z = -r - 2; z <= r + 2; z++)
					if (x * x + z * z <= (r + 2) * (r + 2) && (chao(cx + x, cz + z) != Chao.GRAMA || distanciaEdificio(cx + x, cz + z) <= 5))
						return false;
			return true;
		}
	}

	public static List<Colina> colinas() {
		return Relevo.COLINAS;
	}

	/** Altura do gramado acima do nível da cidade (0 fora das encostas dos parques). */
	public static int relevo(int dx, int dz) {
		for (Colina c : Relevo.COLINAS) {
			int x = dx - c.cx(), z = dz - c.cz();
			int q = x * x + z * z;
			if (q < c.r() * c.r())
				return (int) Math.round(c.alt() * 0.5 * (1 + Math.cos(Math.PI * Math.sqrt(q) / c.r())));
		}
		return 0;
	}

	// ================================================================ Pontos nomeados

	private static final class Pontos {
		static final Map<String, BlockPos> MAPA = Collections.unmodifiableMap(calcularPontos());
	}

	/**
	 * Todos os pontos nomeados, relativos ao centro (x, y, z), y relativo ao chão (1 = em pé sobre o chão).
	 * Inclui os nomes do contrato {@link ColoniaApi#local} e os que Planos/EventosDimensao usam ("chegada",
	 * "auxilio" = posição do atril, "mirante" = atril do mirante, "mirante_npc", "praca").
	 */
	public static Map<String, BlockPos> pontosRelativos() {
		return Pontos.MAPA;
	}

	/** Altura do terraço do Mirante da Terra (de pé). */
	public static final int Y_MIRANTE_TERRA = 41;

	private static Map<String, BlockPos> calcularPontos() {
		Map<String, BlockPos> p = new LinkedHashMap<>();
		p.put("centro", new BlockPos(0, 0, 0));
		p.put("governadoria", new BlockPos(0, 1, 53));
		p.put("governadoria_salao", new BlockPos(0, 3, 11));
		p.put("governadoria_gabinete", new BlockPos(0, 28, -6));
		p.put("praca", new BlockPos(0, 1, 62));
		for (Edificio e : edificios()) {
			if (e.tipo() == Tipo.CASA || e.tipo() == Tipo.PREDIO || e.tipo() == Tipo.PRACINHA)
				continue;
			int[] f = e.frente(2);
			BlockPos centro = new BlockPos(e.cx(), 1, e.cz());
			switch (e.tipo()) {
				case GOVERNADORIA -> {
				}
				case CAMARAS -> {
					p.put("regeneracao", new BlockPos(f[0], 1, f[1]));
					BlockPos chegada = centro.relative(e.porta(), 3);
					p.put("chegada", chegada);
					p.put("camaras_retificacao", chegada);
				}
				case MINISTERIO -> {
					if (e.setor() == Setor.AUXILIO) {
						// O atril da reencarnação, no fundo do salão, virado para a porta.
						p.put("auxilio", centro.relative(e.porta().getOpposite(), 4));
						p.put("auxilio_entrada", new BlockPos(f[0], 1, f[1]));
					} else
						p.put(e.id(), new BlockPos(f[0], 1, f[1]));
				}
				case MIRANTE -> {
					int cx = e.cx() + 2, cz = e.cz(); // centro do terraço
					p.put("mirante", new BlockPos(cx, 6, cz));
					p.put("mirante_npc", new BlockPos(cx - 1, 6, cz + 1));
					p.put("mirante_entrada", new BlockPos(cx - 9, 1, cz));
				}
				case MIRANTE_TERRA -> {
					p.put("mirante_terra", new BlockPos(e.cx(), Y_MIRANTE_TERRA, e.cz() + 7));
					p.put("mirante_terra_entrada", new BlockPos(f[0], 1, f[1]));
				}
				case ESTACAO -> p.put(e.id(), new BlockPos(e.cx(), 1, e.cz() + 2));
				case HOSPITAL -> {
					p.put(e.id(), new BlockPos(f[0], 1, f[1]));
					// Corredor das alas (no eixo do saguão, atrás dele).
					p.put("hospital_alas", centro.relative(e.porta().getOpposite(), 6));
				}
				case BIBLIOTECA -> {
					p.put(e.id(), new BlockPos(f[0], 1, f[1]));
					p.put("biblioteca_atrio", centro);
				}
				case CAMPO_MUSICA -> {
					p.put(e.id(), new BlockPos(f[0], 1, f[1]));
					p.put("campo_da_musica_palco", centro.relative(e.porta().getOpposite(), 8));
				}
				default -> p.put(e.id(), new BlockPos(f[0], 1, f[1]));
			}
		}
		p.put("bosque", new BlockPos(24, 1, 362));
		// Margem norte do lago (a Terra fica do outro lado da água).
		p.put("lago", new BlockPos(28, 1, 417));
		int[] ponte = {0, 0};
		for (int z = ANEL2 - 20; z <= ANEL2; z++)
			if (chao((int) Math.round(eixoRio(z)), z) == Chao.PONTE)
				ponte = new int[]{(int) Math.round(eixoRio(z)), z};
		p.put("ponte_rio_azul", new BlockPos(ponte[0], 1, ponte[1] - 3));
		int[] res = polar(264, 568);
		Edificio casa = casaMaisProxima(res[0], res[1]);
		int[] f = casa.frente(2);
		p.put("residencias", new BlockPos(f[0], 1, f[1]));
		for (int i = 0; i < PORTOES.length; i++) {
			int[] g = polar(PORTOES[i], R_MURO - 12);
			p.put(NOMES_PORTOES[i], new BlockPos(g[0], 1, g[1]));
		}
		return p;
	}

	private static Edificio casaMaisProxima(int dx, int dz) {
		Edificio melhor = null;
		double d = Double.MAX_VALUE;
		for (Edificio e : edificios())
			if (e.tipo() == Tipo.CASA) {
				double dd = raio(e.cx() - dx, e.cz() - dz);
				if (dd < d) {
					d = dd;
					melhor = e;
				}
			}
		return melhor;
	}

	// ================================================================ Aeróbus: estações, linhas e corredores

	public static final String LINHA_MINISTERIOS = "Linha dos Ministérios", LINHA_PARQUES = "Linha dos Parques", LINHA_BAIRROS = "Linha dos Bairros", LINHA_PORTOES = "Linha dos Portões",
			LINHA_NS = "Linha Norte-Sul", LINHA_LO = "Linha Leste-Oeste";

	/** {id, nome exibido, nome curto (até 15 letras), ângulo, raio, linha circular}. A ordem é a do percurso. */
	private static final String[][] ESTACOES = {
			// Linha dos Ministérios (anel 1)
			{"estacao_aerobus", "Governadoria (estação central)", "Governadoria", "351.5", "81", LINHA_MINISTERIOS},
			{"estacao_esclarecimento", "Ministério do Esclarecimento", "Esclarecimento", "15", "141", LINHA_MINISTERIOS},
			{"estacao_uniao_divina", "Ministério da União Divina", "União Divina", "75", "142", LINHA_MINISTERIOS},
			{"estacao_elevacao", "Ministério da Elevação", "Elevação", "135", "142", LINHA_MINISTERIOS},
			{"estacao_auxilio", "Ministério do Auxílio", "Auxílio", "195", "141", LINHA_MINISTERIOS},
			{"estacao_regeneracao", "Ministério da Regeneração", "Regeneração", "255", "142", LINHA_MINISTERIOS},
			{"estacao_comunicacao", "Ministério da Comunicação", "Comunicação", "315", "142", LINHA_MINISTERIOS},
			// Linha dos Parques (anel 2)
			{"estacao_quarteirao_esclarecimento", "Quarteirões do Esclarecimento", "Q. Esclarec.", "2.2", "412", LINHA_PARQUES},
			{"estacao_biblioteca", "Biblioteca, Escola e Auditório", "Biblioteca", "27.5", "412", LINHA_PARQUES},
			{"estacao_quarteirao_uniao_divina", "Quarteirões da União Divina", "Q. União", "62.2", "412", LINHA_PARQUES},
			{"estacao_bosque", "Bosque das Águas", "Bosque", "87.2", "412", LINHA_PARQUES},
			{"estacao_quarteirao_elevacao", "Quarteirões da Elevação", "Q. Elevação", "122.2", "412", LINHA_PARQUES},
			{"estacao_musica", "Campo da Música", "Campo da Música", "152.5", "412", LINHA_PARQUES},
			{"estacao_quarteirao_auxilio", "Quarteirões do Auxílio", "Q. Auxílio", "182.2", "412", LINHA_PARQUES},
			{"estacao_hospital", "Hospital e Jardins de Cura", "Hospital", "207.5", "412", LINHA_PARQUES},
			{"estacao_quarteirao_regeneracao", "Quarteirões da Regeneração", "Q. Regeneração", "242.2", "412", LINHA_PARQUES},
			{"estacao_glicinias", "Parque das Glicínias", "Glicínias", "272.5", "412", LINHA_PARQUES},
			{"estacao_quarteirao_comunicacao", "Quarteirões da Comunicação", "Q. Comunicação", "302.2", "412", LINHA_PARQUES},
			{"estacao_torre", "Torre de Comunicação e Oficinas", "Torre", "327.5", "412", LINHA_PARQUES},
			// Linha dos Bairros (anel 3)
			{"estacao_bairro_leste", "Bairro Leste", "Bairro Leste", "2", "557", LINHA_BAIRROS},
			{"estacao_bairro_saber", "Bairro do Saber", "Bairro do Saber", "32", "557", LINHA_BAIRROS},
			{"estacao_bairro_fontes", "Bairro das Fontes", "Bairro Fontes", "62", "557", LINHA_BAIRROS},
			{"estacao_bairro_lago", "Bairro do Lago", "Bairro do Lago", "92", "557", LINHA_BAIRROS},
			{"estacao_bairro_artes", "Bairro das Artes", "Bairro Artes", "122", "557", LINHA_BAIRROS},
			{"estacao_bairro_musica", "Bairro da Música", "Bairro Música", "152", "557", LINHA_BAIRROS},
			{"estacao_bairro_oeste", "Bairro Oeste", "Bairro Oeste", "182", "557", LINHA_BAIRROS},
			{"estacao_bairro_paz", "Bairro da Paz", "Bairro da Paz", "212", "557", LINHA_BAIRROS},
			{"estacao_bairro_acolhida", "Bairro da Acolhida", "Bairro Acolhida", "242", "557", LINHA_BAIRROS},
			{"estacao_residencias", "Residências do Norte", "Residências", "267", "557", LINHA_BAIRROS},
			{"estacao_bairro_mensageiros", "Bairro dos Mensageiros", "B. Mensageiros", "302", "557", LINHA_BAIRROS},
			{"estacao_bairro_oficios", "Bairro dos Ofícios", "Bairro Ofícios", "332", "557", LINHA_BAIRROS},
			// Linha dos Portões (anel 4)
			{"estacao_portao_leste", "Portão Leste", "Portão Leste", "2", "664", LINHA_PORTOES},
			{"estacao_mirante_terra", "Mirante da Terra", "Mirante Terra", "80", "664", LINHA_PORTOES},
			{"estacao_portao_sul", "Portão Sul", "Portão Sul", "92", "664", LINHA_PORTOES},
			{"estacao_portao_oeste", "Portão Oeste", "Portão Oeste", "182", "664", LINHA_PORTOES},
			{"estacao_portao_norte", "Portão Norte", "Portão Norte", "272", "664", LINHA_PORTOES}};

	/** Linhas radiais: cruzam a cidade pelo centro, com baldeação nas estações das linhas circulares. */
	private static final String[][] RADIAIS = {
			{LINHA_NS, "estacao_portao_norte", "estacao_residencias", "estacao_glicinias", "estacao_regeneracao", "estacao_aerobus", "estacao_uniao_divina", "estacao_bosque", "estacao_bairro_lago",
					"estacao_portao_sul"},
			{LINHA_LO, "estacao_portao_oeste", "estacao_bairro_oeste", "estacao_quarteirao_auxilio", "estacao_auxilio", "estacao_aerobus", "estacao_esclarecimento",
					"estacao_quarteirao_esclarecimento", "estacao_bairro_leste", "estacao_portao_leste"}};

	/** Nomes de destino do aeróbus → texto exibido (na ordem das linhas). */
	public static Map<String, String> destinosAerobus() {
		Map<String, String> m = new LinkedHashMap<>();
		for (String[] e : ESTACOES)
			m.put(e[0], e[1]);
		return m;
	}

	/**
	 * Linhas do aeróbus: nome da linha → estações (ids), na ordem do percurso. Primeiro as quatro circulares (cada
	 * estação pertence a uma só), depois as duas radiais, que usam estações das circulares (baldeação).
	 */
	public static Map<String, List<String>> linhasAerobus() {
		Map<String, List<String>> m = new LinkedHashMap<>();
		for (String[] e : ESTACOES)
			m.computeIfAbsent(e[5], k -> new ArrayList<>()).add(e[0]);
		for (String[] r : RADIAIS)
			m.put(r[0], List.of(r).subList(1, r.length));
		return m;
	}

	/** A linha dá a volta na cidade (da última estação segue para a primeira)? */
	public static boolean circular(String linha) {
		return !linha.equals(LINHA_NS) && !linha.equals(LINHA_LO);
	}

	/** Nome curto da estação (cabe numa linha de placa). */
	public static String nomeCurto(String estacao) {
		for (String[] e : ESTACOES)
			if (e[0].equals(estacao))
				return e[2];
		return "";
	}

	/** Linha circular da estação. */
	public static String linhaDe(String estacao) {
		for (String[] e : ESTACOES)
			if (e[0].equals(estacao))
				return e[5];
		return "";
	}

	/**
	 * CORREDORES AÉREOS do aeróbus: sobre o eixo de toda avenida, anel e lado da estrela, a faixa de
	 * {@link #CORREDOR_MEIA_LARGURA} blocos para cada lado, de {@link #CORREDOR_Y0} a {@link #CORREDOR_Y1} blocos acima do
	 * chão, fica livre de prédios, árvores e postes (conferido nos testes). Fora da faixa, junto às estações, há 5
	 * blocos livres acima da plataforma.
	 */
	public static final int CORREDOR_MEIA_LARGURA = 4, CORREDOR_Y0 = 4, CORREDOR_Y1 = 30;

	/** Eixos dos corredores, relativos ao centro: uma lista de {x, z} por via, com um ponto a cada {@code passo} blocos. */
	public static List<List<double[]>> corredoresAerobus(double passo) {
		List<List<double[]>> l = new ArrayList<>();
		for (Curva c : vias()) {
			List<double[]> pts = new ArrayList<>();
			for (double s = 0; s <= c.comprimento(); s += passo) {
				double[] p = c.em(s);
				pts.add(new double[]{p[0], p[1]});
			}
			l.add(pts);
		}
		return l;
	}

	/** Locais mostrados na sinalização pública (totens): nome curto exibido → ponto. */
	public static Map<String, String> locaisSinalizados() {
		return Sinalizacao.LOCAIS;
	}

	private static final class Sinalizacao {
		static final Map<String, String> LOCAIS = new LinkedHashMap<>();
		static {
			LOCAIS.put("Governadoria", "governadoria");
			for (Setor s : Setor.values())
				LOCAIS.put((s == Setor.ESCLARECIMENTO ? "" : "M. ") + s.linha2, s == Setor.AUXILIO ? "auxilio_entrada" : s.id);
			LOCAIS.put("Hospital", "hospital");
			LOCAIS.put("Jardins de Cura", "jardins_de_cura");
			LOCAIS.put("Biblioteca", "biblioteca");
			LOCAIS.put("Escola", "escola");
			LOCAIS.put("Auditório", "auditorio");
			LOCAIS.put("Campo da Música", "campo_da_musica");
			LOCAIS.put("Mirante", "mirante_entrada");
			LOCAIS.put("Mirante da Terra", "mirante_terra_entrada");
			LOCAIS.put("Bosque / Lago", "lago");
			LOCAIS.put("Glicínias", "tunel_glicinias");
			LOCAIS.put("Reservatório", "reservatorio");
			LOCAIS.put("Torre Comunic.", "torre_comunicacao");
			LOCAIS.put("Oficinas", "oficinas");
			LOCAIS.put("Residências", "residencias");
			for (int i = 0; i < PORTOES.length; i++)
				LOCAIS.put("Portão " + PONTOS_CARDEAIS[i], NOMES_PORTOES[i]);
		}
	}
}
