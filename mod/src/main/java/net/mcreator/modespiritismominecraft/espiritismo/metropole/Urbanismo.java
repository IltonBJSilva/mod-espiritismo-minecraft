package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.Estilo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Planta de uma cidade grande: quarteirões de 48 blocos entre ruas de 16 (10 de asfalto e duas calçadas de 3), centro
 * com torres e prédios públicos, bairros mais baixos para fora. Só depende da {@link Malha.Cidade}; não olha o mundo.
 * <p>
 * Coordenadas (u, v): blocos a partir do cruzamento noroeste da grade; a rua {@code k} ocupa de {@code 64k-8} a
 * {@code 64k+7} e o quarteirão {@code k}, de {@code 64k+8} a {@code 64k+55}.
 */
public final class Urbanismo {
	public static final int QUADRA = 64, MEIA_RUA = 8, MEIO_ASFALTO = 5, METROPOLE = 10, CIDADE = 6;
	/** Largura da encosta que liga a cidade ao terreno natural. */
	public static final int ENCOSTA = 40;

	/** Lote em (u, v), já no tamanho que ocupa no mundo. {@code frente}: para onde olha a fachada. */
	public record Lote(Modelo modelo, int u, int v, int a, int b, Direction frente, Estilo estilo, int variante, boolean pessoas) {
		/** Orientação da peça: na {@code PecaEspirita} a fachada fica do lado oposto ao da direção. */
		public Direction direcao() {
			return frente.getOpposite();
		}
	}

	public final Malha.Cidade cidade;
	public final int n;
	private final boolean[][] ativa;
	public final List<Lote> lotes = new ArrayList<>();
	private final Map<Long, List<Lote>> porChunk = new java.util.HashMap<>();

	private static final Map<Malha.Cidade, Urbanismo> PLANTAS = new ConcurrentHashMap<>();

	public static Urbanismo de(Malha.Cidade c) {
		return PLANTAS.computeIfAbsent(c, Urbanismo::new);
	}

	private Urbanismo(Malha.Cidade c) {
		cidade = c;
		n = c.quadras();
		ativa = new boolean[n][n];
		RandomSource r = RandomSource.create(c.semente());
		double meio = (n - 1) / 2.0, limite = n / 2.0 + 0.35;
		for (int i = 0; i < n; i++)
			for (int j = 0; j < n; j++) {
				double d = Math.hypot(i - meio, j - meio);
				boolean eixo = i == n / 2 || i == n / 2 - 1 || j == n / 2 || j == n / 2 - 1;
				ativa[i][j] = eixo || d < limite - 0.7 || d < limite && r.nextInt(3) > 0;
			}
		planejar(r, meio);
		for (Lote l : lotes)
			for (int x = mundoX(l.u) >> 4; x <= mundoX(l.u + l.a - 1) >> 4; x++)
				for (int z = mundoZ(l.v) >> 4; z <= mundoZ(l.v + l.b - 1) >> 4; z++)
					porChunk.computeIfAbsent(Malha.chave(x, z), k -> new ArrayList<>()).add(l);
	}

	public int mundoX(int u) {
		return cidade.x() - cidade.raio() + u;
	}

	public int mundoZ(int v) {
		return cidade.z() - cidade.raio() + v;
	}

	public int u(int x) {
		return x - cidade.x() + cidade.raio();
	}

	public int v(int z) {
		return z - cidade.z() + cidade.raio();
	}

	public List<Lote> lotesNoChunk(int cx, int cz) {
		return porChunk.getOrDefault(Malha.chave(cx, cz), List.of());
	}

	public boolean ativa(int i, int j) {
		return i >= 0 && j >= 0 && i < n && j < n && ativa[i][j];
	}

	// ================================================================ Ruas

	/** Existe rua no eixo vertical {@code k} (norte-sul), ao lado da fileira {@code j}? O eixo do meio segue até a estrada. */
	public boolean ruaV(int k, int j) {
		return ativa(k - 1, j) || ativa(k, j) || k == n / 2 && (j == -1 || j == n);
	}

	/** Rua no eixo horizontal {@code k} (leste-oeste), ao lado da coluna {@code i}? */
	public boolean ruaH(int i, int k) {
		return ativa(i, k - 1) || ativa(i, k) || k == n / 2 && (i == -1 || i == n);
	}

	public boolean cruzamento(int i, int j) {
		return i >= 0 && j >= 0 && i <= n && j <= n && (ativa(i - 1, j - 1) || ativa(i, j - 1) || ativa(i - 1, j) || ativa(i, j));
	}

	public static final byte FORA = 0, LOTE = 1, CALCADA = 2, ASFALTO = 3, FAIXA_CENTRAL = 4, TRAVESSIA = 5;

	/** O que há no chão em (u, v). */
	public byte chao(int u, int v) {
		int ku = Math.floorDiv(u + MEIA_RUA, QUADRA), kv = Math.floorDiv(v + MEIA_RUA, QUADRA);
		int a = u - ku * QUADRA, b = v - kv * QUADRA; // -8..55
		boolean naV = a < MEIA_RUA, naH = b < MEIA_RUA;
		if (!naV && !naH)
			return ativa(ku, kv) ? LOTE : FORA;
		if (naV && naH) {
			if (!cruzamento(ku, kv))
				return FORA;
			boolean ca = a >= -MEIO_ASFALTO && a < MEIO_ASFALTO, cb = b >= -MEIO_ASFALTO && b < MEIO_ASFALTO;
			if (ca && cb)
				return ASFALTO;
			if (ca && ruaV(ku, b < 0 ? kv - 1 : kv))
				return Math.floorMod(a, 2) == 0 ? TRAVESSIA : ASFALTO;
			if (cb && ruaH(a < 0 ? ku - 1 : ku, kv))
				return Math.floorMod(b, 2) == 0 ? TRAVESSIA : ASFALTO;
			return CALCADA;
		}
		int o = naV ? a : b, ao = naV ? b : a;
		if (naV ? !(ativa(ku - 1, kv) || ativa(ku, kv)) : !(ativa(ku, kv - 1) || ativa(ku, kv)))
			return FORA;
		if (o < -MEIO_ASFALTO || o >= MEIO_ASFALTO)
			return CALCADA;
		return (o == -1 || o == 0) && Math.floorMod(ao, 6) < 3 ? FAIXA_CENTRAL : ASFALTO;
	}

	/** Há um poste de luz em (u, v)? A mesma conta de {@code Desenho.mobiliario}, que os coloca (a luz fica 5 blocos acima do piso). */
	public boolean poste(int u, int v) {
		int ku = Math.floorDiv(u + MEIA_RUA, QUADRA), kv = Math.floorDiv(v + MEIA_RUA, QUADRA), a = u - ku * QUADRA, b = v - kv * QUADRA;
		boolean guiaV = (a == -6 || a == 5) && b >= MEIA_RUA, guiaH = (b == -6 || b == 5) && a >= MEIA_RUA;
		return guiaV != guiaH && Math.floorMod((guiaV ? b : a) - MEIA_RUA + ((guiaV ? a : b) > 0 ? 8 : 0), 16) == 4 && chao(u, v) == CALCADA;
	}

	/** Distância (blocos) até a parte construída da cidade; 0 dentro dela. */
	public double distancia(int u, int v) {
		if (chao(u, v) != FORA)
			return 0;
		int ku = Math.floorDiv(u - MEIA_RUA, QUADRA), kv = Math.floorDiv(v - MEIA_RUA, QUADRA);
		double melhor = 1e9;
		for (int i = ku - 2; i <= ku + 2; i++)
			for (int j = kv - 2; j <= kv + 2; j++)
				if (ativa(i, j)) {
					double dx = Math.max(Math.max(i * QUADRA - MEIA_RUA - u, u - ((i + 1) * QUADRA + MEIA_RUA - 1)), 0);
					double dz = Math.max(Math.max(j * QUADRA - MEIA_RUA - v, v - ((j + 1) * QUADRA + MEIA_RUA - 1)), 0);
					melhor = Math.min(melhor, Math.hypot(dx, dz));
				}
		return Math.max(1, melhor);
	}

	private static final String[] RUAS = {"da Caridade", "da Esperança", "da Paciência", "da Alegria", "da Amizade", "dos Ipês", "da Gratidão", "do Trabalho", "das Mangueiras", "da Escola", "do Perdão",
			"das Andorinhas", "da Bondade", "do Recomeço", "da Serenidade", "dos Jasmins", "da União", "do Livro", "da Aurora", "da Coragem", "do Sabiá", "da Ternura"};

	public String nomeDaRua(boolean vertical, int k) {
		if (k == n / 2)
			return vertical ? "Av. Fraternidade" : "Av. Concórdia";
		return "Rua " + RUAS[Math.floorMod((int) (cidade.semente() >>> 9) + (vertical ? k : k + n + 1), RUAS.length)];
	}

	// ================================================================ Lotes

	private static final Direction N = Direction.NORTH, S = Direction.SOUTH, L = Direction.EAST, O = Direction.WEST;

	private void planejar(RandomSource r, double meio) {
		List<int[]> q = new ArrayList<>();
		for (int i = 0; i < n; i++)
			for (int j = 0; j < n; j++)
				if (ativa[i][j])
					q.add(new int[]{i, j, (int) (Math.hypot(i - meio, j - meio) * 100) + r.nextInt(70)});
		q.sort(Comparator.comparingInt(o -> o[2]));
		boolean metro = cidade.metropole();
		// Obras grandes, do centro para fora; o resto dos quarteirões é de lotes comuns.
		List<Modelo> grandes = metro
				? List.of(Modelo.PARQUE, Modelo.PREFEITURA, Modelo.TORRE, Modelo.TEATRO, Modelo.TORRE, Modelo.BIBLIOTECA_CENTRAL, Modelo.CENTRO_URBANO, Modelo.GALERIA, Modelo.TORRE, Modelo.HOSPITAL_GERAL,
						Modelo.FEDERACAO, Modelo.TORRE, Modelo.ESCOLA_GRANDE, Modelo.GALERIA, Modelo.TORRE, Modelo.LAR_DE_IDOSOS, Modelo.PARQUE, Modelo.CENTRO_URBANO, Modelo.ESCOLA_GRANDE, Modelo.PARQUE)
				: List.of(Modelo.PARQUE, Modelo.PREFEITURA, Modelo.CENTRO_URBANO, Modelo.BIBLIOTECA_CENTRAL, Modelo.GALERIA, Modelo.HOSPITAL_GERAL, Modelo.ESCOLA_GRANDE, Modelo.LAR_DE_IDOSOS);
		int passo = metro ? 3 : 2, usado = 0;
		boolean[] feita = new boolean[q.size()];
		for (int k = 0; k < grandes.size(); k++) {
			int pos = k < 4 ? k : 4 + (k - 4) * passo;
			while (pos < q.size() && feita[pos])
				pos++;
			if (pos >= q.size())
				break;
			feita[pos] = true;
			grande(q.get(pos), grandes.get(k), r, meio);
			usado++;
		}
		// Rodoviária junto do portão leste, na avenida.
		for (int k = 0; k < q.size(); k++)
			if (q.get(k)[0] == n - 1 && q.get(k)[1] == n / 2 && !feita[k]) {
				feita[k] = true;
				grande(q.get(k), Modelo.RODOVIARIA, r, meio);
			}
		List<Modelo> pequenos = new ArrayList<>(List.of(Modelo.LIVRARIA_ESPIRITA, Modelo.CASA_DA_SOPA, Modelo.CENTRO_BAIRRO, Modelo.MERCADO, Modelo.POSTO_SAUDE, Modelo.HOSPEDARIA, Modelo.OFICINA,
				Modelo.CENTRO_COMUNITARIO, Modelo.ESCOLINHA, Modelo.CENTRO_BAIRRO, Modelo.MERCADO));
		if (metro)
			pequenos.addAll(List.of(Modelo.CASA_DA_SOPA, Modelo.LIVRARIA_ESPIRITA, Modelo.CENTRO_BAIRRO, Modelo.POSTO_SAUDE, Modelo.MERCADO, Modelo.HOSPEDARIA, Modelo.OFICINA, Modelo.CENTRO_COMUNITARIO,
					Modelo.ESCOLINHA, Modelo.CENTRO_BAIRRO, Modelo.POSTO_SAUDE, Modelo.MERCADO));
		int livres = q.size() - usado, creches = metro ? 3 : 1;
		int feitos = 0;
		for (int k = 0; k < q.size(); k++)
			if (!feita[k]) {
				// Espalha os serviços por todos os bairros.
				int cota = (int) Math.ceil(pequenos.size() / (double) Math.max(1, livres - feitos));
				List<Modelo> aqui = new ArrayList<>();
				for (int c = 0; c < cota && !pequenos.isEmpty(); c++)
					aqui.add(pequenos.remove(0));
				boolean creche = creches > 0 && feitos % 5 == 2;
				if (creche)
					creches--;
				comum(q.get(k), aqui, creche, r, meio);
				feitos++;
			}
	}

	private int origem(int i) {
		return i * QUADRA + MEIA_RUA;
	}

	/** Quarteirão com uma obra grande e o resto preenchido. */
	private void grande(int[] q, Modelo m, RandomSource r, double meio) {
		int u = origem(q[0]), v = origem(q[1]);
		double d = Math.hypot(q[0] - meio, q[1] - meio) / meio;
		boolean fu = r.nextBoolean(), fv = r.nextBoolean();
		if (m.largura == 48 && m.profundidade == 48) {
			por(m, u, v, 48, 48, r.nextBoolean() ? N : S, r, d);
			return;
		}
		if (m.largura == 48) { // 48 x 32 e uma fileira de lotes atrás
			por(m, u, fv ? v + 16 : v, 48, 32, fv ? S : N, r, d);
			for (int k = 0; k < 3; k++)
				por(lote(r, d), u + k * 16, fv ? v : v + 32, 16, 16, fv ? N : S, r, d);
			return;
		}
		// 32 x 32 num canto, com cinco lotes em L.
		por(m, fu ? u + 16 : u, fv ? v + 16 : v, 32, 32, fv ? S : N, r, d);
		for (int k = 0; k < 3; k++)
			por(k == 1 ? Modelo.PRACINHA : lote(r, d), fu ? u : u + 32, v + k * 16, 16, 16, k == 0 ? N : k == 2 ? S : fu ? O : L, r, d);
		for (int k = 0; k < 2; k++)
			por(lote(r, d), (fu ? u + 16 : u) + k * 16, fv ? v : v + 32, 16, 16, fv ? N : S, r, d);
	}

	/** Oito lotes em volta de um miolo aberto (com uma passagem da rua). */
	private void comum(int[] q, List<Modelo> servicos, boolean creche, RandomSource r, double meio) {
		int u = origem(q[0]), v = origem(q[1]);
		double d = Math.hypot(q[0] - meio, q[1] - meio) / meio;
		int passagem = creche ? 1 + r.nextInt(3) : r.nextInt(4); // 0 = norte, 1 = leste, 2 = sul, 3 = oeste
		int[][] celulas = {{0, 0}, {2, 0}, {0, 2}, {2, 2}, {1, 0}, {2, 1}, {1, 2}, {0, 1}};
		int s = 0;
		boolean par = creche;
		for (int k = 0; k < 8; k++) {
			int[] c = celulas[k];
			if (par && c[1] == 0 && c[0] < 2) {
				if (c[0] == 0)
					por(Modelo.CRECHE, u, v, 32, 16, N, r, d);
				continue;
			}
			Direction f = c[1] == 0 ? N : c[1] == 2 ? S : c[0] == 0 ? O : L;
			Modelo m;
			if (k - 4 == passagem)
				m = d < 0.75 ? Modelo.ESTACIONAMENTO : Modelo.PRACINHA;
			else
				m = s < servicos.size() ? servicos.get(s++) : lote(r, d);
			por(m, u + c[0] * 16, v + c[1] * 16, 16, 16, f, r, d);
		}
		por(r.nextInt(3) == 0 ? Modelo.HORTA : Modelo.PRACINHA, u + 16, v + 16, 16, 16, new Direction[]{N, L, S, O}[passagem], r, d);
	}

	/** Lote comum conforme a distância do centro ({@code d}: 0 = centro, 1 = borda). */
	private static Modelo lote(RandomSource r, double d) {
		double s = r.nextDouble();
		if (d < 0.38)
			return s < 0.55 ? Modelo.PREDIO_ALTO : s < 0.9 ? Modelo.PREDIO_MEDIO : Modelo.SOBRADO_LOJA;
		if (d < 0.7)
			return s < 0.12 ? Modelo.PREDIO_ALTO : s < 0.5 ? Modelo.PREDIO_MEDIO : s < 0.75 ? Modelo.PREDIO_BAIXO : Modelo.SOBRADO_LOJA;
		return s < 0.06 ? Modelo.PREDIO_MEDIO : s < 0.22 ? Modelo.PREDIO_BAIXO : s < 0.42 ? Modelo.SOBRADO_LOJA : s < 0.6 ? Modelo.CASA_SOBRADO : s < 0.78 ? Modelo.CASA_VARANDA : Modelo.CASA_TERREA;
	}

	private static final Estilo[] CASAS = {Estilo.CARVALHO, Estilo.TIJOLO, Estilo.BRANCO, Estilo.BETULA, Estilo.CAIADO, Estilo.CARIOCA};
	private static final Estilo[] URBANOS = java.util.Arrays.stream(Estilo.values()).filter(e -> e.name().startsWith("URBANO")).toArray(Estilo[]::new);

	private void por(Modelo m, int u, int v, int a, int b, Direction frente, RandomSource r, double d) {
		boolean antigo = m.ordinal() <= Modelo.CENTRO_COMUNITARIO.ordinal();
		Estilo e = antigo || URBANOS.length == 0 ? CASAS[r.nextInt(CASAS.length)] : URBANOS[r.nextInt(URBANOS.length)];
		int var = r.nextInt(16) << EstruturaCidade.BIT_SUB | 1 << EstruturaCidade.BIT_PAVIMENTO | (r.nextInt(3) > 0 ? 1 << EstruturaCidade.BIT_MORADOR : 0);
		// Os prédios públicos sempre têm gente; nos comuns, metade (o movimento da rua vem dos pedestres).
		boolean comum = m == Modelo.PREDIO_ALTO || m == Modelo.PREDIO_MEDIO || m == Modelo.PREDIO_BAIXO || m == Modelo.SOBRADO_LOJA;
		lotes.add(new Lote(m, u, v, a, b, frente, e, var, !comum || r.nextInt(2) == 0));
	}

	/** Lote em (u, v), ou null. */
	public Lote lote(int u, int v) {
		for (Lote l : porChunk.getOrDefault(Malha.chave(mundoX(u) >> 4, mundoZ(v) >> 4), List.of()))
			if (u >= l.u && u < l.u + l.a && v >= l.v && v < l.v + l.b)
				return l;
		return null;
	}

	/** Lote em que o ponto do mundo está, contando a calçada em frente à fachada. */
	public Lote lotePerto(int x, int z) {
		int u = u(x), v = v(z);
		Lote l = lote(u, v);
		for (int i = 0; l == null && i < 4; i++) {
			Direction d = Direction.from2DDataValue(i);
			Lote o = lote(u + d.getStepX() * 3, v + d.getStepZ() * 3);
			if (o != null && o.frente == d.getOpposite())
				l = o;
		}
		return l;
	}

	/** Centro do lote mais próximo com esse modelo, em coordenadas de mundo, ou null. */
	public int[] maisPerto(Modelo m, double x, double z) {
		int[] r = null;
		double melhor = 1e18;
		for (Lote l : lotes)
			if (l.modelo == m) {
				// Em frente à fachada, na calçada.
				int cu = l.u + l.a / 2 + l.frente.getStepX() * (l.a / 2 + 1), cv = l.v + l.b / 2 + l.frente.getStepZ() * (l.b / 2 + 1);
				double e = Mth.square(mundoX(cu) - x) + Mth.square(mundoZ(cv) - z);
				if (e < melhor) {
					melhor = e;
					r = new int[]{mundoX(cu), mundoZ(cv)};
				}
			}
		return r;
	}
}
