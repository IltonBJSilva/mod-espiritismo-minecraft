package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * Mapa lógico de Nosso Lar — só geometria, sem tocar no mundo (testável).
 * <p>
 * Inspiração: <i>Nosso Lar</i> (André Luiz / Chico Xavier, FEB, 1944), cap. 8 — a Governadoria fica no centro de uma
 * praça e é o "ponto de convergência dos seis ministérios", que dela partem em forma triangular; cap. 10 — o aeróbus,
 * carro aéreo suspenso a uns cinco metros do solo, com paradas pelo caminho, leva ao Bosque das Águas (Rio Azul),
 * cuja distribuição de águas cabe ao Ministério da União Divina. A muralha, os portões e a torre de luz central vêm da
 * representação do filme (2010); o livro não descreve muralhas. Canal, pontes, postos de orientação, oficinas e torre
 * de comunicação são adaptação do jogo.
 * <p>
 * Traçado v3 ("monumental"): praça central de raio 44, três anéis viários (62, 142 e 226), um anel de bairro (184) nos
 * setores residenciais, seis avenidas radiais largas nas divisas dos setores, eixos leste/oeste, canal circular do
 * Rio Azul (132) e muralha de raio 240 com quatro portões.
 * <p>
 * Coordenadas relativas ao centro da praça da Governadoria (dx, dz); y = 0 é o nível do chão da cidade (g).
 * Ângulos em graus no plano do Minecraft: 0 = leste (+X), 90 = sul (+Z), 180 = oeste, 270 = norte.
 */
public final class LayoutColonia {
	private LayoutColonia() {
	}

	/** Versão do traçado (gravada nos pontos e no estado da obra; mundos com versão menor são atualizados). */
	public static final int VERSAO = 3;

	public static final int R_PRACA = 44;
	public static final int ANEL1 = 62;
	public static final int R_MINISTERIO = 98;
	/** Canal circular do Rio Azul (água um bloco abaixo do chão, com pontes nas avenidas). */
	public static final int R_CANAL = 132;
	public static final int ANEL2 = 142;
	/** Anel de bairro (alameda), só nas fatias residenciais ({@link #temAnelBairros}). */
	public static final int ANEL_BAIRROS = 184;
	public static final int ANEL3 = 226;
	/**
	 * Raio do EIXO da muralha. Semântica estável (usada por {@code dimensao.Planos} para a zona de transição): quem
	 * está a menos de {@code R_MURO - 1.5} do centro está dentro da colônia. A muralha v3 é mais grossa
	 * ({@link #MEIA_MURALHA} para cada lado), mas o eixo e a regra continuam os mesmos.
	 */
	public static final int R_MURO = 240;
	/** Meia-espessura da muralha (5 blocos no total). */
	public static final double MEIA_MURALHA = 2.5;
	/** Até aqui o chão é plano na altura da cidade. */
	public static final int R_PLANO = 252;
	/** Entre R_PLANO e R_TALUDE o chão sobe/desce suavemente até o terreno natural (talude). */
	public static final int R_TALUDE = 290;
	/** Faixa externa onde só se fixam as folhas de árvores cortadas pela metade (para não caírem). */
	public static final int R_MARGEM = 298;
	/** Meia-largura das avenidas radiais e eixos (largura total 9). */
	public static final double MEIA_AVENIDA = 4.5;
	/** Meia-largura dos anéis viários (largura total 7). */
	public static final double MEIA_ANEL = 3.5;
	/** Meia-largura das alamedas (largura total 5). */
	public static final double MEIA_ALAMEDA = 2.5;

	/** Avenidas radiais nas divisas dos setores. */
	public static final int[] AVENIDAS = {30, 90, 150, 210, 270, 330};
	/** Eixos leste e oeste (avenidas do anel 2 até os portões). */
	public static final int[] EIXOS = {0, 180};
	/** Alamedas nos eixos dos setores, entre os anéis 2 e 3 (o eixo de 120° é o Rio Azul; 0° e 180° são avenidas). */
	public static final int[] ALAMEDAS = {60, 240, 300};
	/** Portões (as avenidas 90/270 e os eixos 0/180 chegam a eles). */
	public static final int[] PORTOES = {270, 90, 0, 180};
	public static final String[] NOMES_PORTOES = {"portao_norte", "portao_sul", "portao_leste", "portao_oeste"};
	public static final String[] NOMES_POSTOS = {"posto_norte", "posto_sul", "posto_leste", "posto_oeste"};
	public static final String[] PONTOS_CARDEAIS = {"Norte", "Sul", "Leste", "Oeste"};

	/** Os seis Ministérios (nomes conferidos em Nosso Lar, cap. 8), cada um no centro do seu setor triangular. */
	public enum Setor {
		ESCLARECIMENTO(0, "esclarecimento", "Ministério do", "Esclarecimento"),
		ELEVACAO(60, "elevacao", "Ministério da", "Elevação"),
		UNIAO_DIVINA(120, "uniao_divina", "Ministério da", "União Divina"),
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
		AUDITORIO, JARDIM, CAMPO_MUSICA, TORRE, OFICINAS, POSTO
	}

	/**
	 * Um edifício: centro (cx, cz), tamanho em X e Z, lado da porta. {@code essencial} = construído de uma vez na
	 * primeira chegada (área de chegada, atril da reencarnação e mirante), antes da geração incremental.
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

	/** Porta virada para o centro (lado cardeal mais próximo da direção ao centro). */
	public static Direction portaParaCentro(int cx, int cz) {
		if (Math.abs(cx) >= Math.abs(cz))
			return cx > 0 ? Direction.WEST : Direction.EAST;
		return cz > 0 ? Direction.NORTH : Direction.SOUTH;
	}

	/** Fatia de 30° (0..11) do ângulo: a fatia h cobre [30h, 30h+30). */
	public static int fatia(double anguloGraus) {
		return (int) ((((anguloGraus % 360) + 360) % 360) / 30) % 12;
	}

	/** Fatias com anel de bairro (184): Elevação-sul e o arco residencial de 210° a 330°. */
	public static boolean temAnelBairros(double anguloGraus) {
		int h = fatia(anguloGraus);
		return h == 2 || (h >= 7 && h <= 10);
	}

	/** Fatias onde se erguem casas (bairros residenciais). */
	public static boolean residencial(double anguloGraus) {
		int h = fatia(anguloGraus);
		return h == 1 || h == 2 || (h >= 7 && h <= 10);
	}

	// ================================================================ Edifícios

	private static List<Edificio> EDIFICIOS;

	/** Edifício com a frente (largura {@code larg}) no lado da porta e a profundidade {@code prof} para trás. */
	private static Edificio ed(String id, Tipo tipo, int cx, int cz, int larg, int prof, Direction porta, boolean essencial, Setor s, int variante) {
		boolean ns = porta.getAxis() == Direction.Axis.Z;
		return new Edificio(id, tipo, cx, cz, ns ? larg : prof, ns ? prof : larg, porta, essencial, s, variante);
	}

	public static synchronized List<Edificio> edificios() {
		if (EDIFICIOS != null)
			return EDIFICIOS;
		List<Edificio> l = new ArrayList<>();
		l.add(new Edificio("governadoria", Tipo.GOVERNADORIA, 0, 0, 45, 45, Direction.SOUTH, false, null, 0));
		for (Setor s : Setor.values()) {
			int[] c = polar(s.angulo, R_MINISTERIO);
			Direction porta = portaParaCentro(c[0], c[1]);
			if (s == Setor.REGENERACAO)
				l.add(ed("regeneracao", Tipo.CAMARAS, c[0], c[1], 37, 27, porta, true, s, 0));
			else
				l.add(ed(s.id, Tipo.MINISTERIO, c[0], c[1], 37, 27, porta, s == Setor.AUXILIO, s, 0));
		}
		// Grandes equipamentos nos setores leste (Esclarecimento) e oeste (Auxílio), entre os anéis 2 e 3.
		l.add(ed("hospital", Tipo.HOSPITAL, -180, -48, 57, 41, Direction.EAST, false, Setor.AUXILIO, 0));
		l.add(ed("jardins_de_cura", Tipo.JARDIM, -180, 48, 55, 43, Direction.EAST, false, Setor.AUXILIO, 0));
		l.add(ed("biblioteca", Tipo.BIBLIOTECA, 176, -44, 41, 33, Direction.WEST, false, Setor.ESCLARECIMENTO, 0));
		l.add(ed("escola", Tipo.ESCOLA, 163, 32, 33, 25, Direction.WEST, false, Setor.ESCLARECIMENTO, 0));
		l.add(ed("auditorio", Tipo.AUDITORIO, 196, 36, 33, 31, Direction.NORTH, false, Setor.ESCLARECIMENTO, 0));
		int[] cm = polar(45, 176);
		l.add(ed("campo_da_musica", Tipo.CAMPO_MUSICA, cm[0], cm[1], 35, 35, Direction.WEST, false, Setor.ELEVACAO, 0));
		int[] m = polar(75, 205);
		// O Mirante: terraço 7x7 com escada a oeste (de x-8 a x+3).
		l.add(new Edificio("mirante", Tipo.MIRANTE, m[0] - 2, m[1], 12, 7, Direction.WEST, true, Setor.ELEVACAO, 0));
		int[] r = polar(104, 168);
		l.add(ed("reservatorio", Tipo.RESERVATORIO, r[0], r[1], 21, 21, Direction.NORTH, false, Setor.UNIAO_DIVINA, 0));
		int[] t = polar(285, 164);
		l.add(ed("torre_comunicacao", Tipo.TORRE, t[0], t[1], 15, 15, Direction.SOUTH, false, Setor.COMUNICACAO, 0));
		int[] of = polar(285, 205);
		l.add(ed("oficinas", Tipo.OFICINAS, of[0], of[1], 27, 19, Direction.SOUTH, false, Setor.COMUNICACAO, 0));
		// Estações do aeróbus (9x9, sempre com o atril no centro e o embarque ao sul dele).
		for (String[] e : ESTACOES) {
			int[] p = polar(Double.parseDouble(e[2]), Double.parseDouble(e[3]));
			Setor s = e[4].isEmpty() ? null : Setor.valueOf(e[4]);
			l.add(new Edificio(e[0], Tipo.ESTACAO, p[0], p[1], 9, 9, Direction.SOUTH, false, s, 0));
		}
		// Postos de orientação junto aos portões.
		for (int i = 0; i < PORTOES.length; i++) {
			int[] p = polar(PORTOES[i] - 4, 212);
			l.add(ed(NOMES_POSTOS[i], Tipo.POSTO, p[0], p[1], 7, 7, portaParaAvenida(p[0], p[1], PORTOES[i]), false, Setor.de(PORTOES[i]), i));
		}
		// Casas nos bairros residenciais, em fileiras voltadas para a via mais próxima.
		int n = 0;
		int[] fileiras = {155, 172, 196, 213};
		for (int f = 0; f < fileiras.length; f++) {
			int raio = fileiras[f];
			int quantas = (int) (2 * Math.PI * raio / 15);
			for (int i = 0; i < quantas; i++) {
				double ang = 360.0 * i / quantas + (f % 2 == 1 ? 180.0 / quantas : 0);
				if (!residencial(ang))
					continue;
				int[] c = polar(ang, raio);
				if (!lugarDeCasa(c[0], c[1], l))
					continue;
				// Fileira encostada na via de dentro (porta para o centro) ou na de fora (porta para a muralha).
				boolean paraDentro = f == 0 || (f == 2 && temAnelBairros(ang));
				if (f == 1 && !temAnelBairros(ang))
					paraDentro = true;
				Direction porta = portaParaCentro(c[0], c[1]);
				if (!paraDentro)
					porta = porta.getOpposite();
				l.add(new Edificio("casa_" + n, Tipo.CASA, c[0], c[1], 9, 9, porta, false, Setor.de(ang), n % 5));
				n++;
			}
		}
		EDIFICIOS = List.copyOf(l);
		return EDIFICIOS;
	}

	/** {id, nome exibido, ângulo, raio, setor (ou vazio), linha}. */
	private static final String[][] ESTACOES = {{"estacao_aerobus", "Governadoria (estação central)", "0", "51", "", "Linha dos Ministérios"},
			{"estacao_esclarecimento", "Ministério do Esclarecimento", "15", "74", "ESCLARECIMENTO", "Linha dos Ministérios"},
			{"estacao_elevacao", "Ministério da Elevação", "75", "74", "ELEVACAO", "Linha dos Ministérios"},
			{"estacao_uniao_divina", "Ministério da União Divina", "135", "74", "UNIAO_DIVINA", "Linha dos Ministérios"},
			{"estacao_auxilio", "Ministério do Auxílio", "195", "74", "AUXILIO", "Linha dos Ministérios"},
			{"estacao_regeneracao", "Ministério da Regeneração", "255", "74", "REGENERACAO", "Linha dos Ministérios"},
			{"estacao_comunicacao", "Ministério da Comunicação", "315", "74", "COMUNICACAO", "Linha dos Ministérios"},
			{"estacao_biblioteca", "Biblioteca, Escola e Auditório", "355", "153", "ESCLARECIMENTO", "Linha dos Bairros"},
			{"estacao_musica", "Campo da Música e Mirante", "66", "154", "ELEVACAO", "Linha dos Bairros"},
			{"estacao_bosque", "Bosque das Águas", "114", "154", "UNIAO_DIVINA", "Linha dos Bairros"},
			{"estacao_hospital", "Hospital e Jardins de Cura", "184.5", "152", "AUXILIO", "Linha dos Bairros"},
			{"estacao_residencias", "Bairro da Regeneração", "246", "154", "REGENERACAO", "Linha dos Bairros"},
			{"estacao_torre", "Torre de Comunicação e Oficinas", "294", "154", "COMUNICACAO", "Linha dos Bairros"},
			{"estacao_portao_norte", "Portão Norte", "274", "212", "COMUNICACAO", "Linha dos Portões"},
			{"estacao_portao_sul", "Portão Sul", "94", "212", "UNIAO_DIVINA", "Linha dos Portões"},
			{"estacao_portao_leste", "Portão Leste", "4", "212", "ESCLARECIMENTO", "Linha dos Portões"},
			{"estacao_portao_oeste", "Portão Oeste", "184", "212", "AUXILIO", "Linha dos Portões"}};

	/** Porta virada para a avenida do portão (o posto fica ao lado dela). */
	private static Direction portaParaAvenida(int cx, int cz, int anguloAvenida) {
		double a = Math.toRadians(anguloAvenida);
		// vetor do posto até o eixo da avenida (perpendicular)
		double t = cx * Math.cos(a) + cz * Math.sin(a);
		double px = Math.cos(a) * t - cx, pz = Math.sin(a) * t - cz;
		if (Math.abs(px) >= Math.abs(pz))
			return px > 0 ? Direction.EAST : Direction.WEST;
		return pz > 0 ? Direction.SOUTH : Direction.NORTH;
	}

	private static boolean lugarDeCasa(int dx, int dz, List<Edificio> ja) {
		for (int x = -6; x <= 6; x++)
			for (int z = -6; z <= 6; z++)
				if (chao(dx + x, dz + z) != Chao.GRAMA)
					return false;
		if (lagoBosque(dx, dz) <= 2)
			return false;
		for (Edificio e : ja)
			if (e.contem(dx, dz, e.tipo() == Tipo.CASA ? 7 : 10))
				return false;
		return true;
	}

	public static Edificio edificio(String id) {
		for (Edificio e : edificios())
			if (e.id().equals(id))
				return e;
		return null;
	}

	/** Distância (Chebyshev, saturada em 15) de cada coluna ao edifício mais próximo — cache para consultas rápidas. */
	private static byte[] DISTANCIA;
	private static final int LADO = 2 * R_MARGEM + 1;

	private static synchronized byte[] distancias() {
		if (DISTANCIA != null)
			return DISTANCIA;
		byte[] d = new byte[LADO * LADO];
		java.util.Arrays.fill(d, (byte) 15);
		for (Edificio e : edificios())
			for (int x = e.x0() - 14; x <= e.x1() + 14; x++)
				for (int z = e.z0() - 14; z <= e.z1() + 14; z++) {
					int ix = x + R_MARGEM, iz = z + R_MARGEM;
					if (ix < 0 || iz < 0 || ix >= LADO || iz >= LADO)
						continue;
					int m = Math.max(Math.max(e.x0() - x, x - e.x1()), Math.max(e.z0() - z, z - e.z1()));
					m = Math.max(0, m);
					int k = ix * LADO + iz;
					if (d[k] > m)
						d[k] = (byte) m;
				}
		DISTANCIA = d;
		return d;
	}

	/** Distância (em blocos, máx. 15) ao edifício mais próximo; 0 = dentro de um edifício. */
	public static int distanciaEdificio(int dx, int dz) {
		int ix = dx + R_MARGEM, iz = dz + R_MARGEM;
		if (ix < 0 || iz < 0 || ix >= LADO || iz >= LADO)
			return 15;
		return distancias()[ix * LADO + iz];
	}

	/** Dentro de algum edifício (com margem) ou do lago do Bosque? */
	public static boolean reservado(int dx, int dz, int margem) {
		return distanciaEdificio(dx, dz) <= margem || lagoBosque(dx, dz) <= 1.3;
	}

	public static boolean dentroDeEdificio(int dx, int dz, int margem) {
		return distanciaEdificio(dx, dz) <= margem;
	}

	// ================================================================ Águas: lago, Rio Azul e canal

	/** Distância do centro do lago do Bosque das Águas ao centro da cidade (no eixo da União Divina, 120°). */
	public static final int R_LAGO = 190;
	private static final double LAGO_RADIAL = 15, LAGO_TANGENCIAL = 27;

	/** Lago do Bosque das Águas (elipse alongada ao longo do anel); valor <= 1 = água. */
	public static double lagoBosque(int dx, int dz) {
		double u = dx * COS[120] + dz * SIN[120] - R_LAGO, v = -dx * SIN[120] + dz * COS[120];
		double eu = u / LAGO_RADIAL, ev = v / LAGO_TANGENCIAL;
		return eu * eu + ev * ev;
	}

	/** 0 = seco; 1 = água (canal, Rio Azul ou lago); 2 = margem calçada do canal/rio. */
	public static int agua(int dx, int dz) {
		double r = raio(dx, dz);
		if (r > ANEL3 || r < R_CANAL - 4)
			return 0;
		if (lagoBosque(dx, dz) <= 1.0)
			return 1;
		double dc = Math.abs(r - R_CANAL);
		double u = dx * COS[120] + dz * SIN[120], v = Math.abs(-dx * SIN[120] + dz * COS[120]);
		double dr = u >= R_CANAL && u <= R_LAGO ? v : Double.MAX_VALUE;
		if (dc <= 2.5 || dr <= 3.5)
			return 1;
		if (dc <= 3.5 || dr <= 4.5)
			return 2;
		return 0;
	}

	/** Distância ao eixo da avenida radial (ou eixo leste/oeste) mais próxima, ou infinito. */
	public static double eixoAvenida(int dx, int dz) {
		double r = raio(dx, dz);
		double d = Double.MAX_VALUE;
		for (int a : AVENIDAS)
			if (a % 90 == 0 || r <= ANEL3 + MEIA_ANEL)
				d = Math.min(d, distRaio(dx, dz, a));
		if (r >= ANEL2)
			for (int a : EIXOS)
				d = Math.min(d, distRaio(dx, dz, a));
		return d;
	}

	/** 0 = nada; 1 = pista (avenida/anel); 2 = guia da pista; 3 = alameda. */
	public static int via(int dx, int dz) {
		double r = raio(dx, dz);
		if (r <= R_PRACA || r >= R_MURO + MEIA_MURALHA)
			return 0;
		double d = eixoAvenida(dx, dz);
		if (d <= MEIA_AVENIDA)
			return d > MEIA_AVENIDA - 1 ? 2 : 1;
		double da = Double.MAX_VALUE;
		for (int anel : new int[]{ANEL1, ANEL2, ANEL3})
			da = Math.min(da, Math.abs(r - anel));
		if (da <= MEIA_ANEL)
			return da > MEIA_ANEL - 1 ? 2 : 1;
		if (r > ANEL2 && r < ANEL3) {
			for (int a : ALAMEDAS)
				if (distRaio(dx, dz, a) <= MEIA_ALAMEDA)
					return 3;
			if (Math.abs(r - ANEL_BAIRROS) <= MEIA_ALAMEDA && temAnelBairros(angulo(dx, dz)))
				return 3;
		}
		return 0;
	}

	/** Retângulos (com a margem) já construídos de uma vez: a geração incremental não mexe neles. */
	private static List<Retangulo> ZONAS;

	public static synchronized List<Retangulo> zonasEssenciais() {
		if (ZONAS == null) {
			List<Retangulo> l = new ArrayList<>();
			for (Edificio e : edificios())
				if (e.essencial())
					l.add(apron(e));
			ZONAS = List.copyOf(l);
		}
		return ZONAS;
	}

	public static final int MARGEM_ESSENCIAL = 6;

	public static Retangulo apron(Edificio e) {
		return new Retangulo(e.x0() - MARGEM_ESSENCIAL, e.z0() - MARGEM_ESSENCIAL, e.x1() + MARGEM_ESSENCIAL, e.z1() + MARGEM_ESSENCIAL);
	}

	public static boolean emZonaEssencial(int dx, int dz) {
		for (Retangulo r : zonasEssenciais())
			if (r.contem(dx, dz))
				return true;
		return false;
	}

	// ================================================================ Chão da cidade

	public enum Chao {
		GRAMA, PRACA, AVENIDA, BORDA, ALAMEDA, MURO, AGUA,
		/** Margem calçada do canal e do rio. */
		MARGEM,
		/** Via passando sobre a água: tabuleiro de ponte (a água segue por baixo). */
		PONTE
	}

	/** O que vai no chão (y = 0) em (dx, dz). Edifícios põem o próprio piso depois. */
	public static Chao chao(int dx, int dz) {
		double r = raio(dx, dz);
		if (r > R_MURO + MEIA_MURALHA)
			return Chao.GRAMA;
		if (r >= R_MURO - MEIA_MURALHA)
			return Chao.MURO;
		if (r <= R_PRACA)
			return Chao.PRACA;
		int via = via(dx, dz);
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

	// ================================================================ Pontos nomeados

	/**
	 * Todos os pontos nomeados, relativos ao centro (x, y, z), y relativo ao chão (1 = em pé sobre o chão).
	 * Inclui os nomes do contrato {@link ColoniaApi#local} e os que Planos/EventosDimensao usam ("chegada",
	 * "auxilio" = posição do atril, "mirante" = atril do mirante, "mirante_npc", "praca").
	 */
	public static Map<String, BlockPos> pontosRelativos() {
		Map<String, BlockPos> p = new LinkedHashMap<>();
		p.put("centro", new BlockPos(0, 0, 0));
		p.put("governadoria", new BlockPos(0, 1, 27));
		p.put("governadoria_salao", new BlockPos(0, 3, 11));
		p.put("praca", new BlockPos(0, 1, 33));
		for (Edificio e : edificios()) {
			if (e.tipo() == Tipo.CASA)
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
		int[] bosque = polar(108, 176);
		p.put("bosque", new BlockPos(bosque[0], 1, bosque[1]));
		// Margem do lago (ponta da elipse) e ponte do anel 2 sobre o Rio Azul.
		int[] lago = polar(120, R_LAGO);
		p.put("lago", new BlockPos((int) Math.round(lago[0] - SIN[120] * 31), 1, (int) Math.round(lago[1] + COS[120] * 31)));
		int[] ponte = polar(120, ANEL2);
		p.put("ponte_rio_azul", new BlockPos(ponte[0], 1, ponte[1]));
		int[] res = polar(300, 160);
		Edificio casa = casaMaisProxima(res[0], res[1]);
		if (casa != null) {
			int[] f = casa.frente(2);
			p.put("residencias", new BlockPos(f[0], 1, f[1]));
		} else
			p.put("residencias", new BlockPos(res[0], 1, res[1]));
		for (int i = 0; i < PORTOES.length; i++) {
			int[] g = polar(PORTOES[i], R_MURO - 10);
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

	/** Nomes de destino do aeróbus → texto exibido (na ordem das linhas). */
	public static Map<String, String> destinosAerobus() {
		Map<String, String> m = new LinkedHashMap<>();
		for (String[] e : ESTACOES)
			m.put(e[0], e[1]);
		return m;
	}

	/** Linhas do aeróbus: nome da linha → estações (ids), na ordem do percurso. */
	public static Map<String, List<String>> linhasAerobus() {
		Map<String, List<String>> m = new LinkedHashMap<>();
		for (String[] e : ESTACOES)
			m.computeIfAbsent(e[5], k -> new ArrayList<>()).add(e[0]);
		return m;
	}

	/** Nome curto da estação (cabe numa linha de placa). */
	public static String nomeCurto(String estacao) {
		for (String[] e : ESTACOES)
			if (e[0].equals(estacao)) {
				String n = e[1].replace("Ministério do ", "").replace("Ministério da ", "");
				int corte = n.indexOf(" (");
				if (corte > 0)
					n = n.substring(0, corte);
				corte = n.indexOf(',');
				if (corte > 0)
					n = n.substring(0, corte);
				corte = n.indexOf(" e ");
				if (corte > 0)
					n = n.substring(0, corte);
				return n.replace("Bairro da Regeneração", "Residências").replace("Torre de Comunicação", "Torre").replace("Bosque das Águas", "Bosque");
			}
		return "";
	}

	/** Linha da estação. */
	public static String linhaDe(String estacao) {
		for (String[] e : ESTACOES)
			if (e[0].equals(estacao))
				return e[5];
		return "";
	}

	/** Locais mostrados na sinalização pública (totens): nome curto exibido → ponto. */
	public static Map<String, String> locaisSinalizados() {
		Map<String, String> m = new LinkedHashMap<>();
		m.put("Governadoria", "governadoria");
		for (Setor s : Setor.values())
			m.put("M. " + s.linha2, s == Setor.AUXILIO ? "auxilio_entrada" : s.id);
		m.put("Hospital", "hospital");
		m.put("Jardins de Cura", "jardins_de_cura");
		m.put("Biblioteca", "biblioteca");
		m.put("Escola", "escola");
		m.put("Auditório", "auditorio");
		m.put("Campo da Música", "campo_da_musica");
		m.put("Mirante", "mirante_entrada");
		m.put("Bosque das Águas", "bosque");
		m.put("Reservatório", "reservatorio");
		m.put("Torre de Comunic.", "torre_comunicacao");
		m.put("Oficinas", "oficinas");
		m.put("Residências", "residencias");
		for (int i = 0; i < PORTOES.length; i++)
			m.put("Portão " + PONTOS_CARDEAIS[i], NOMES_PORTOES[i]);
		return m;
	}
}
