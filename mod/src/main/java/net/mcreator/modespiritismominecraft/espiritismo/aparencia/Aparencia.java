package net.mcreator.modespiritismominecraft.espiritismo.aparencia;

import java.util.List;

/**
 * Aparência de uma pessoa: escolhas pequenas (tom de pele, rosto, cabelo, roupa, cores...) que cabem num {@code long}
 * e bastam para compor a skin 64x64 no cliente ({@code client.SkinsCompostas}). Determinística: a mesma semente dá
 * sempre a mesma pessoa. Serve a qualquer NPC do mod. O texto de {@link #codigo()} é próprio para um dado sincronizado.
 *
 * @param estilo    índice em {@link #ESTILOS}
 * @param idade     idade aparente (0 a 127)
 * @param pele      índice em {@link #PELES}
 * @param rosto     0 a 7 (rosto_N.png)
 * @param iris      índice em {@link #IRIS}
 * @param cabelo    0 a 9 (cabelo_m_N / cabelo_f_N); 15 = sem cabelo
 * @param corCabelo índice em {@link #CABELOS}
 * @param barba     0 a 3 (barba_N.png); 7 = sem barba
 * @param roupa     0 a 3 (roupa_estilo_N_a / _b)
 * @param corA      cor da peça principal, índice em {@link #TECIDOS}
 * @param corB      cor da peça secundária, índice em {@link #TECIDOS}
 * @param acessorio 0 a 5 (acessorio_N.png); 7 = nenhum
 * @param altura    0 a 7 (ver {@link #escala()})
 */
public record Aparencia(int estilo, boolean mulher, int idade, int pele, int rosto, int iris, int cabelo, int corCabelo, int barba, int roupa, int corA, int corB, int acessorio, int altura) {
	public static final List<String> ESTILOS = List.of("tunica", "camisa", "vestido", "trabalho", "saude", "estudo");
	public static final int CARECA = 15, SEM_BARBA = 7, SEM_ACESSORIO = 7;

	/** Tons de pele (RGB), do mais claro ao mais escuro. */
	public static final int[] PELES = {0xF6D7C0, 0xF0C8A8, 0xE8B894, 0xDDA67E, 0xCF946A, 0xBE8157, 0xAB6E47, 0x965C3A, 0x7F4B2F, 0x693C26, 0x54301F, 0x412519};
	public static final int[] IRIS = {0x4A2E1A, 0x5B3A1E, 0x3A2415, 0x6E4A22, 0x7A6A35, 0x4F6B3C, 0x4C6E86, 0x5A5F66};
	/** Cores de cabelo; as três últimas são grisalho, cinza claro e branco (por idade). */
	public static final int[] CABELOS = {0x17120F, 0x241A14, 0x33231A, 0x452E1F, 0x5A3B25, 0x744D2D, 0x8F6237, 0xB08748, 0x7A3A1E, 0x1E1C22, 0x6E6964, 0xA8A5A0, 0xE3E1DC};
	public static final int CABELO_GRISALHO = 10;
	/** Tecidos: tons sóbrios, claros primeiro. */
	public static final int[] TECIDOS = {0xF4F1E8, 0xE9E3D2, 0xDCE6EC, 0xCFDDE6, 0xD9E4D2, 0xF0DFC4, 0xE6CFC4, 0xD8CDE2, 0xA9C3D6, 0x86A9C4, 0x5F86A6, 0x44688A, 0x9DB894, 0x75976F, 0x55784F, 0xC9A66B, 0xB4854C,
			0x8C6239, 0xC98B76, 0xAE6A5A, 0x8A4B45, 0x9C86B4, 0x75628F, 0x6B7078, 0x4A5058, 0x33475B, 0x5B4636, 0x7E8C6A, 0xD6B8A0, 0xBFC7C9, 0x8FA3A0, 0x4F6F70};

	/** Aparência determinística: função apenas dos argumentos. Estilo desconhecido vira "camisa"; vestido em homem vira túnica. */
	public static Aparencia de(long semente, String estilo, boolean mulher, int idade) {
		int e = ESTILOS.indexOf(estilo);
		if (e < 0)
			e = ESTILOS.indexOf("camisa");
		if (!mulher && "vestido".equals(ESTILOS.get(e)))
			e = ESTILOS.indexOf("tunica");
		int id = Math.clamp(idade, 0, 127);
		long s = mistura(semente ^ 0x5CA1AB1E0DDBA11L);
		int pele = sorteio(s, 1, PELES.length);
		int iris = sorteio(s, 2, pele >= 7 ? 4 : IRIS.length);
		int cor = sorteio(s, 3, pele >= 6 ? 4 : CABELO_GRISALHO);
		if (pele >= 6 && cor == 3)
			cor = 9;
		int grisalho = (id - 42) * 3; // % de chance de já ter clareado
		if (sorteio(s, 4, 100) < grisalho)
			cor = CABELO_GRISALHO + Math.min(2, Math.max(0, (id - 45 + sorteio(s, 5, 16)) / 14));
		int cabelo = sorteio(s, 6, 10);
		if (!mulher && id >= 40 && sorteio(s, 7, 100) < Math.min(35, id - 30))
			cabelo = CARECA;
		int barba = !mulher && id >= 20 && sorteio(s, 8, 100) < 42 ? sorteio(s, 9, 4) : SEM_BARBA;
		boolean uniforme = "saude".equals(ESTILOS.get(e));
		int corA = uniforme ? sorteio(s, 10, 5) : "tunica".equals(ESTILOS.get(e)) ? sorteio(s, 10, 9) : sorteio(s, 10, TECIDOS.length);
		int corB = sorteio(s, 11, TECIDOS.length);
		if (corB == corA)
			corB = (corB + 11) % TECIDOS.length;
		int ac = sorteio(s, 12, 100) < 45 ? sorteio(s, 13, 6) : SEM_ACESSORIO;
		if (ac == 2 && !mulher) // xale
			ac = 0;
		return new Aparencia(e, mulher, id, pele, sorteio(s, 14, 8), iris, cabelo, cor, barba, sorteio(s, 15, 4), corA, corB, ac, sorteio(s, 16, 8));
	}

	/** A mesma pessoa com o tom de pele e a cor dos olhos de um parente. */
	public Aparencia parente(Aparencia outra) {
		int cor = corCabelo >= CABELO_GRISALHO || outra.corCabelo >= CABELO_GRISALHO ? corCabelo : outra.corCabelo;
		return new Aparencia(estilo, mulher, idade, outra.pele, rosto, outra.iris, cabelo, cor, barba, roupa, corA, corB, acessorio, altura);
	}

	public String nomeEstilo() {
		return ESTILOS.get(estilo);
	}

	/** Escala do corpo em relação ao jogador (0,94 a 1,03). */
	public float escala() {
		return (mulher ? 0.94F : 0.96F) + altura * 0.01F;
	}

	// ================================================================ long / texto

	private static final int[] BITS = {3, 1, 7, 4, 3, 3, 4, 4, 3, 2, 5, 5, 3, 3};

	public long compacta() {
		int[] v = {estilo, mulher ? 1 : 0, idade, pele, rosto, iris, cabelo, corCabelo, barba, roupa, corA, corB, acessorio, altura};
		long r = 0;
		for (int i = v.length - 1; i >= 0; i--)
			r = r << BITS[i] | v[i] & (1L << BITS[i]) - 1;
		return r;
	}

	/** Sempre devolve algo válido: valores fora da tabela são trazidos para dentro dela. */
	public static Aparencia de(long compacta) {
		int[] v = new int[BITS.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = (int) (compacta & (1L << BITS[i]) - 1);
			compacta >>>= BITS[i];
		}
		return new Aparencia(v[0] % ESTILOS.size(), v[1] == 1, v[2], v[3] % PELES.length, v[4], v[5], v[6] > 9 ? CARECA : v[6], v[7] % CABELOS.length, v[8] > 3 ? SEM_BARBA : v[8], v[9], v[10], v[11],
				v[12] > 5 ? SEM_ACESSORIO : v[12], v[13]);
	}

	/** Texto curto (base 36) para sincronizar ou salvar. */
	public String codigo() {
		return Long.toString(compacta(), 36);
	}

	/** Lê {@link #codigo()}; texto inválido ou vazio: null. */
	public static Aparencia ler(String codigo) {
		if (codigo == null || codigo.isEmpty())
			return null;
		try {
			return de(Long.parseLong(codigo, 36));
		} catch (NumberFormatException e) {
			return null;
		}
	}

	// ================================================================ Sorteio estável

	/** Finalizador do SplitMix64: espalha os bits; estável entre versões. */
	public static long mistura(long z) {
		z = (z ^ z >>> 30) * 0xBF58476D1CE4E5B9L;
		z = (z ^ z >>> 27) * 0x94D049BB133111EBL;
		return z ^ z >>> 31;
	}

	/** Número de 0 a n-1, função de (semente, canal). */
	public static int sorteio(long semente, int canal, int n) {
		return (int) Long.remainderUnsigned(mistura(semente + canal * 0x9E3779B97F4A7C15L), n);
	}
}
