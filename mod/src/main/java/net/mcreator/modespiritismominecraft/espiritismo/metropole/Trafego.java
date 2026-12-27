package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.imprevistos.Interdicoes;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ConfigTransito;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Trecho;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Vias;

import java.util.ArrayList;
import java.util.List;

/**
 * As faixas das cidades grandes para os carros e pedestres: mão direita, conversões nos cruzamentos, estradas entre as
 * cidades e calçadas em volta dos quarteirões. Sem estado: o próximo trecho sai do identificador do atual.
 * <p>
 * Identificadores: {@code c:rx:rz:i:j:d} = rua que sai do cruzamento (i, j) na direção d; {@code e:rx:rz:leste:sentido:parte}
 * = estrada; {@code o:} (mesmos números de {@code c:}) = desvio de uma obra no meio da rua; {@code q:rx:rz:i:j:lado:sentido} = calçada de um lado do quarteirão; {@code x|<id>} = travessia até {@code <id>}.
 */
public final class Trafego implements Vias {
	private static final int Q = Urbanismo.QUADRA, M = Urbanismo.MEIA_RUA, PARTE = 48;
	private static final double FAIXA = 2.5, NA_CIDADE = 0.4, NA_ESTRADA = 0.62, CURVA = 0.26, NA_OBRA = 0.28, A_PE = 0.1;
	/** Linha em que se caminha, a partir do eixo da rua: do lado do quarteirão, livre de postes e árvores. */
	private static final double CALCADA = 7;

	// ================================================================ Peças

	private static Vec3 no(Urbanismo u, double a, double b, double y) {
		return new Vec3(u.mundoX(0) + a, y, u.mundoZ(0) + b);
	}

	/** Ponto a {@code avanco} blocos do cruzamento (i, j) na direção {@code d}, na faixa da direita. */
	private static Vec3 faixa(Urbanismo u, int i, int j, Direction d, double avanco, double y) {
		return no(u, i * Q + d.getStepX() * avanco - d.getStepZ() * FAIXA, j * Q + d.getStepZ() * avanco + d.getStepX() * FAIXA, y);
	}

	private static Vec3[] reta(Vec3 a, Vec3 b) {
		int n = Math.max(1, (int) Math.round(a.distanceTo(b)));
		Vec3[] p = new Vec3[n + 1];
		for (int k = 0; k <= n; k++)
			p[k] = a.lerp(b, k / (double) n);
		return p;
	}

	private static Vec3[] curva(Vec3 a, Vec3 meio, Vec3 b) {
		int n = Math.max(4, (int) Math.ceil(a.distanceTo(meio) + meio.distanceTo(b)));
		Vec3[] p = new Vec3[n + 1];
		for (int k = 0; k <= n; k++) {
			double t = k / (double) n;
			p[k] = a.lerp(meio, t).lerp(meio.lerp(b, t), t);
		}
		return p;
	}

	public static boolean rua(Urbanismo u, int i, int j, Direction d) {
		return switch (d) {
			case EAST -> i < u.n && (u.ativa(i, j - 1) || u.ativa(i, j));
			case WEST -> i > 0 && (u.ativa(i - 1, j - 1) || u.ativa(i - 1, j));
			case SOUTH -> j < u.n && (u.ativa(i - 1, j) || u.ativa(i, j));
			default -> j > 0 && (u.ativa(i - 1, j - 1) || u.ativa(i, j - 1));
		};
	}

	/** Numa rua em obra, só até onde se espera a vez; o resto vem de {@link #continuar}. */
	public static Trecho trechoDeRua(Urbanismo u, double y, int i, int j, Direction d) {
		String id = Interdicoes.id(u, i, j, d);
		boolean avenida = d.getAxis() == Direction.Axis.X ? j == u.n / 2 : i == u.n / 2;
		return new Trecho(id, reta(faixa(u, i, j, d, M, y), faixa(u, i, j, d, Interdicoes.tipo(id) == Interdicoes.LIVRE ? Q - M : Interdicoes.PARE, y)), avenida ? NA_CIDADE * 1.2 : NA_CIDADE, false);
	}

	/** Quanto o trecho já avançou na rua dele, contando do cruzamento de onde ela sai. */
	private static double avanco(Urbanismo u, int i, int j, Direction d, Vec3 p) {
		return (p.x - u.mundoX(0) - i * Q) * d.getStepX() + (p.z - u.mundoZ(0) - j * Q) * d.getStepZ();
	}

	/**
	 * Se {@code t} é uma rua que parou antes do fim por causa de uma obra: o desvio ({@code o:...}, tratado como cruzamento, um carro de
	 * cada sentido por vez) e, depois dele, o resto da rua. null se a rua já terminou.
	 */
	public static Trecho continuar(Urbanismo u, Trecho t) {
		boolean desvio = t.id().startsWith("o:");
		if (!desvio && !t.id().startsWith("c:"))
			return null;
		String[] s = t.id().split(":");
		int i = Integer.parseInt(s[3]), j = Integer.parseInt(s[4]);
		Direction d = Direction.from2DDataValue(Integer.parseInt(s[5]));
		Vec3 fim = t.pontos()[t.pontos().length - 1];
		double a = avanco(u, i, j, d, fim);
		if (a > Q - M - 0.5)
			return null;
		String id = Interdicoes.id(u, i, j, d);
		int tipo = Interdicoes.tipo(id);
		if (desvio || tipo == Interdicoes.LIVRE || a > Interdicoes.PARE + 0.5) // passou, ou a obra terminou enquanto ele esperava
			return new Trecho(id, reta(fim, faixa(u, i, j, d, Q - M, fim.y)), NA_CIDADE, false);
		int n = (int) (Interdicoes.FIM - Interdicoes.PARE);
		Vec3[] p = new Vec3[n + 1];
		for (int k = 0; k <= n; k++) {
			double v = Interdicoes.PARE + k, lado = Interdicoes.lado(tipo, v);
			p[k] = no(u, i * Q + d.getStepX() * v - d.getStepZ() * lado, j * Q + d.getStepZ() * v + d.getStepX() * lado, fim.y);
		}
		return new Trecho("o" + id.substring(1), p, NA_OBRA, true);
	}

	/** {@code sentido}: 1 = de a para b. */
	private static Trecho trechoDeEstrada(ServerLevel l, Malha.Rota r, int sentido, int parte) {
		Perfil f = Metropoles.perfilOuPedir(l, r);
		int n = r.tamanho() - 1, de = parte * PARTE;
		if (f == null || parte < 0 || de >= n)
			return null;
		int ate = Math.min(n, de + PARTE);
		if (n - ate < 8)
			ate = n;
		Vec3[] p = new Vec3[ate - de + 1];
		for (int k = de; k <= ate; k++) {
			int i = sentido > 0 ? k : n - k, a = Math.max(0, i - 1), b = Math.min(n, i + 1);
			double tx = (r.x[b] - r.x[a]) * sentido, tz = (r.z[b] - r.z[a]) * sentido, c = Math.hypot(tx, tz);
			// Nas pontas a estrada sai reta do portão: encaixa exatamente na faixa da rua.
			p[k - de] = new Vec3(r.x[i] - tz / c * FAIXA, f.altura(i), r.z[i] + tx / c * FAIXA);
		}
		return new Trecho("e:" + r.a.rx() + ":" + r.a.rz() + ":" + (r.leste ? 1 : 0) + ":" + sentido + ":" + (ate == n ? "fim" : parte), p, NA_ESTRADA, false);
	}

	/** Estrada que sai da cidade pelo portão do lado {@code d}, ou null. */
	private static Malha.Rota saida(Malha m, Malha.Cidade c, Direction d) {
		return switch (d) {
			case EAST -> m.rota(c.rx(), c.rz(), true);
			case SOUTH -> m.rota(c.rx(), c.rz(), false);
			case WEST -> m.rota(c.rx() - 1, c.rz(), true);
			default -> m.rota(c.rx(), c.rz() - 1, false);
		};
	}

	private static Trecho calcada(Urbanismo u, double y, int i, int j, int lado, int sentido) {
		double lo = CALCADA, hi = Q - CALCADA;
		double[][] cantos = {{lo, lo}, {hi, lo}, {hi, hi}, {lo, hi}};
		double[] a = cantos[lado], b = cantos[lado + 1 & 3];
		Vec3 p = no(u, i * Q + a[0], j * Q + a[1], y), q = no(u, i * Q + b[0], j * Q + b[1], y);
		return new Trecho("q:" + u.cidade.rx() + ":" + u.cidade.rz() + ":" + i + ":" + j + ":" + lado + ":" + sentido, sentido > 0 ? reta(p, q) : reta(q, p), A_PE, false);
	}

	// ================================================================ Seguir

	@Override
	public Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada) {
		Malha m = Metropoles.malha(l);
		if (m == null)
			return null;
		if (t.id().startsWith("x|"))
			return doId(l, m, t.id().substring(2));
		String[] s = t.id().split(":");
		int rx = Integer.parseInt(s[1]), rz = Integer.parseInt(s[2]);
		Vec3 fim = t.pontos()[t.pontos().length - 1];
		if (s[0].equals("e")) {
			Malha.Rota o = m.rota(rx, rz, s[3].equals("1"));
			int sentido = Integer.parseInt(s[4]);
			if (o == null)
				return null;
			if (!s[5].equals("fim"))
				return trechoDeEstrada(l, o, sentido, Integer.parseInt(s[5]) + 1);
			Malha.Cidade c = sentido > 0 ? o.b : o.a;
			Direction d = o.leste ? sentido > 0 ? Direction.EAST : Direction.WEST : sentido > 0 ? Direction.SOUTH : Direction.NORTH;
			int n = c.quadras();
			return cruzar(l, m, Urbanismo.de(c), d.getAxis() == Direction.Axis.X ? d == Direction.EAST ? 0 : n : n / 2, d.getAxis() == Direction.Axis.Z ? d == Direction.SOUTH ? 0 : n : n / 2, d, fim, r, null);
		}
		Malha.Cidade c = m.cidade(rx, rz);
		if (c == null)
			return null;
		Urbanismo u = Urbanismo.de(c);
		int i = Integer.parseInt(s[3]), j = Integer.parseInt(s[4]);
		if (s[0].equals("c") || s[0].equals("o")) {
			Trecho resto = continuar(u, t);
			if (resto != null)
				return resto;
			Direction d = Direction.from2DDataValue(Integer.parseInt(s[5]));
			return cruzar(l, m, u, i + d.getStepX(), j + d.getStepZ(), d, fim, r, null);
		}
		int lado = Integer.parseInt(s[5]), sentido = Integer.parseInt(s[6]);
		// Atravessa a rua na faixa, em frente, ou dobra a esquina.
		int mx = lado == 0 ? sentido : lado == 2 ? -sentido : 0, mz = lado == 1 ? sentido : lado == 3 ? -sentido : 0;
		if (u.ativa(i + mx, j + mz) && r.nextInt(5) < 2) {
			Trecho alvo = calcada(u, fim.y, i + mx, j + mz, lado, sentido);
			return new Trecho("x|" + alvo.id(), reta(fim, alvo.pontos()[0]), A_PE * 1.2, true);
		}
		return calcada(u, fim.y, i, j, lado + sentido & 3, sentido);
	}

	/** Do fim de uma via até a entrada da próxima, pelo cruzamento (i, j), chegando na direção {@code d}; {@code so}: a única saída que serve, ou null. */
	static Trecho cruzar(ServerLevel l, Malha m, Urbanismo u, int i, int j, Direction d, Vec3 fim, RandomSource r, Direction so) {
		List<Trecho> opcoes = new ArrayList<>(4);
		Trecho desvio = null;
		for (Direction o : new Direction[]{d, d.getClockWise(), d.getCounterClockWise()}) {
			Trecho t = null;
			if (so != null && o != so)
				continue;
			if (rua(u, i, j, o))
				t = trechoDeRua(u, fim.y, i, j, o);
			else if (portao(u, i, j, o)) {
				Malha.Rota e = saida(m, u.cidade, o);
				t = e == null ? null : trechoDeEstrada(l, e, e.a.equals(u.cidade) ? 1 : -1, 0);
			}
			// Rua em obra: quem não precisa passar por lá prefere outra; na fechada ninguém entra.
			int obra = t == null || so != null ? Interdicoes.LIVRE : Interdicoes.tipo(t.id());
			if (obra == Interdicoes.FECHADA)
				continue;
			if (obra != Interdicoes.LIVRE && r.nextInt(3) > 0) {
				desvio = t;
				continue;
			}
			if (t != null) {
				opcoes.add(t);
				if (o == d) // seguir em frente é o mais comum
					opcoes.add(t);
			}
		}
		if (opcoes.isEmpty() && desvio != null)
			opcoes.add(desvio);
		Trecho alvo;
		Direction para = d;
		if (opcoes.isEmpty()) {
			if (!rua(u, i, j, d.getOpposite()))
				return null;
			alvo = trechoDeRua(u, fim.y, i, j, d.getOpposite());
		} else
			alvo = opcoes.get(r.nextInt(opcoes.size()));
		Vec3 a = alvo.pontos()[0], b = alvo.pontos()[1];
		Direction sai = Direction.getApproximateNearest(b.x - a.x, 0, b.z - a.z);
		Vec3[] p;
		if (sai == para)
			p = reta(fim, a);
		else if (sai == para.getOpposite()) {
			// Retorno: três quartos de volta no meio do cruzamento.
			Vec3 f = new Vec3(d.getStepX(), 0, d.getStepZ()).scale(M + 2);
			Vec3 c1 = fim.add(f), c2 = a.add(f);
			int n = 20;
			p = new Vec3[n + 1];
			for (int k = 0; k <= n; k++) {
				double t = k / (double) n, s = 1 - t;
				p[k] = fim.scale(s * s * s).add(c1.scale(3 * s * s * t)).add(c2.scale(3 * s * t * t)).add(a.scale(t * t * t));
			}
		} else
			p = curva(fim, d.getAxis() == Direction.Axis.X ? new Vec3(a.x, fim.y, fim.z) : new Vec3(fim.x, fim.y, a.z), a);
		return new Trecho("x|" + alvo.id(), p, sai == para ? NA_CIDADE : CURVA, true);
	}

	public static boolean portao(Urbanismo u, int i, int j, Direction o) {
		int h = u.n / 2;
		return switch (o) {
			case EAST -> i == u.n && j == h;
			case WEST -> i == 0 && j == h;
			case SOUTH -> j == u.n && i == h;
			default -> j == 0 && i == h;
		};
	}

	static Trecho doId(ServerLevel l, Malha m, String id) {
		String[] s = id.split(":");
		int rx = Integer.parseInt(s[1]), rz = Integer.parseInt(s[2]);
		if (s[0].equals("e")) {
			Malha.Rota o = m.rota(rx, rz, s[3].equals("1"));
			return o == null ? null : trechoDeEstrada(l, o, Integer.parseInt(s[4]), 0);
		}
		Malha.Cidade c = m.cidade(rx, rz);
		Integer y = c == null ? null : Metropoles.pisoOuPedir(l, c);
		if (y == null)
			return null;
		int i = Integer.parseInt(s[3]), j = Integer.parseInt(s[4]), k = Integer.parseInt(s[5]);
		return s[0].equals("c") ? trechoDeRua(Urbanismo.de(c), y + 1, i, j, Direction.from2DDataValue(k)) : calcada(Urbanismo.de(c), y + 1, i, j, k, Integer.parseInt(s[6]));
	}

	// ================================================================ Sinais e socorro

	/** Rua da cidade a partir do id, ou null (estradas, cruzamentos e calçadas não têm sinal). */
	private static Semaforos.Esquina esquinaDe(ServerLevel l, Trecho t) {
		if (!t.id().startsWith("c:"))
			return null;
		String[] s = t.id().split(":");
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.cidade(Integer.parseInt(s[1]), Integer.parseInt(s[2]));
		if (c == null)
			return null;
		Direction d = Direction.from2DDataValue(Integer.parseInt(s[5]));
		Urbanismo u = Urbanismo.de(c);
		int i = Integer.parseInt(s[3]) + d.getStepX(), j = Integer.parseInt(s[4]) + d.getStepZ();
		return Semaforos.tem(u, i, j) ? new Semaforos.Esquina(u, i, j) : null;
	}

	/** O fim de {@code t} é a espera de uma obra, e não o cruzamento? */
	private static boolean naObra(ServerLevel l, Trecho t) {
		String[] s = t.id().split(":");
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.cidade(Integer.parseInt(s[1]), Integer.parseInt(s[2]));
		return c != null && avanco(Urbanismo.de(c), Integer.parseInt(s[3]), Integer.parseInt(s[4]), Direction.from2DDataValue(Integer.parseInt(s[5])), t.pontos()[t.pontos().length - 1]) < Interdicoes.PARE + 0.5;
	}

	private static boolean ruaX(Trecho t) {
		return Direction.from2DDataValue(t.id().charAt(t.id().length() - 1) - '0').getAxis() == Direction.Axis.X;
	}

	@Override
	public int sinal(ServerLevel l, Trecho t) {
		int obra = Interdicoes.tipo(t.id());
		if (obra != Interdicoes.LIVRE && naObra(l, t))
			return Interdicoes.aberta(l.getGameTime(), obra) ? ABERTO : FECHADO;
		Semaforos.Esquina e = ConfigTransito.semaforos() ? esquinaDe(l, t) : null;
		if (e != null && Semaforos.apagado(l, e))
			return APAGADO;
		return e == null ? LIVRE : switch (Semaforos.luz(Semaforos.momento(l, e), ruaX(t))) {
			case VERDE -> ABERTO;
			case AMARELO -> AMARELO;
			default -> FECHADO;
		};
	}

	@Override
	public int travessia(ServerLevel l, Vec3 de, Vec3 ate) {
		Semaforos.Esquina e = ConfigTransito.semaforos() ? Semaforos.esquina(l, de.x, de.z, 12) : null;
		// Quem anda para leste ou oeste atravessa a rua norte-sul.
		return e == null || Semaforos.apagado(l, e) ? LIVRE : Semaforos.pedestre(Semaforos.momento(l, e), Math.abs(ate.z - de.z) > Math.abs(ate.x - de.x)) == Semaforos.Sinal.SIGA ? ABERTO : FECHADO;
	}

	@Override
	public void abrir(ServerLevel l, Trecho t) {
		Semaforos.Esquina e = ConfigTransito.semaforos() ? esquinaDe(l, t) : null;
		if (e != null)
			Semaforos.abrirPara(l, e, ruaX(t));
	}

	@Override
	public Trecho contraria(ServerLevel l, Trecho t) {
		if (!t.id().startsWith("c:"))
			return null;
		String[] s = t.id().split(":");
		Direction d = Direction.from2DDataValue(Integer.parseInt(s[5]));
		return doId(l, Metropoles.malha(l), String.join(":", s[0], s[1], s[2], "" + (Integer.parseInt(s[3]) + d.getStepX()), "" + (Integer.parseInt(s[4]) + d.getStepZ()), "" + d.getOpposite().get2DDataValue()));
	}

	@Override
	public List<Trecho> chegada(ServerLevel l, Trecho destino, RandomSource r) {
		if (!destino.id().startsWith("c:"))
			return List.of();
		String[] s = destino.id().split(":");
		Malha m = Metropoles.malha(l);
		Urbanismo u = Urbanismo.de(m.cidade(Integer.parseInt(s[1]), Integer.parseInt(s[2])));
		int i = Integer.parseInt(s[3]), j = Integer.parseInt(s[4]);
		Direction para = Direction.from2DDataValue(Integer.parseInt(s[5]));
		double y = destino.pontos()[0].y;
		for (Direction d : new Direction[]{para, para.getClockWise(), para.getCounterClockWise()}) {
			int a = i - d.getStepX(), b = j - d.getStepZ();
			if (a < 0 || b < 0 || a > u.n || b > u.n || !rua(u, a, b, d) || Interdicoes.tipo(Interdicoes.id(u, a, b, d)) != Interdicoes.LIVRE)
				continue;
			Trecho antes = trechoDeRua(u, y, a, b, d);
			for (int k = 0; k < 60; k++) {
				Trecho x = seguinte(l, antes, r, false);
				if (x != null && x.id().equals("x|" + destino.id()))
					return List.of(antes, x, destino);
			}
		}
		return List.of();
	}

	// ================================================================ Nascer

	@Override
	public Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada) {
		Malha m = Metropoles.malha(l);
		if (m == null)
			return null;
		Malha.Cidade c = m.em(perto.x, perto.z, (int) max);
		Integer y = c == null ? null : Metropoles.pisoOuPedir(l, c);
		if (y != null && Math.abs(perto.y - y) < 60) {
			Urbanismo u = Urbanismo.de(c);
			for (int k = 0; k < 16; k++) {
				double g = r.nextDouble() * Mth.TWO_PI, d = Mth.lerp(r.nextDouble(), min, max);
				double a = perto.x + Math.cos(g) * d - u.mundoX(0), b = perto.z + Math.sin(g) * d - u.mundoZ(0);
				Trecho t;
				if (calcada) {
					int i = Mth.floor(a / Q), j = Mth.floor(b / Q);
					if (!u.ativa(i, j))
						continue;
					t = calcada(u, y + 1, i, j, r.nextInt(4), r.nextBoolean() ? 1 : -1);
				} else {
					Direction o = Direction.from2DDataValue(r.nextInt(4));
					int i = o.getAxis() == Direction.Axis.X ? Mth.floor(a / Q) + (o == Direction.WEST ? 1 : 0) : (int) Math.round(a / Q);
					int j = o.getAxis() == Direction.Axis.Z ? Mth.floor(b / Q) + (o == Direction.NORTH ? 1 : 0) : (int) Math.round(b / Q);
					if (i < 0 || j < 0 || i > u.n || j > u.n || !rua(u, i, j, o) || Interdicoes.tipo(Interdicoes.id(u, i, j, o)) == Interdicoes.FECHADA)
						continue;
					t = trechoDeRua(u, y + 1, i, j, o);
				}
				t = aPartirDe(t, perto, min, max, r);
				if (t != null)
					return t;
			}
			return null;
		}
		if (calcada)
			return null;
		for (Malha.Rota o : m.rotasNoChunk(Mth.floor(perto.x) >> 4, Mth.floor(perto.z) >> 4)) {
			int[] am = o.porChunk.get(Malha.chave(Mth.floor(perto.x) >> 4, Mth.floor(perto.z) >> 4));
			int sentido = r.nextBoolean() ? 1 : -1, meio = am[am.length / 2], n = o.tamanho() - 1;
			// Metade vem ao encontro do jogador, metade se afasta.
			int i = meio + (int) (Mth.lerp(r.nextDouble(), min, max) * (r.nextInt(3) > 0 ? -sentido : sentido));
			if (i < 0 || i > n)
				continue;
			Trecho t = trechoDeEstrada(l, o, sentido, (sentido > 0 ? i : n - i) / PARTE);
			if (t != null && (t = aPartirDe(t, perto, min, max, r)) != null)
				return t;
		}
		return null;
	}

	/** Corta o trecho num ponto sorteado que fique à distância pedida; null se nenhum serve. */
	private static Trecho aPartirDe(Trecho t, Vec3 perto, double min, double max, RandomSource r) {
		Vec3[] p = t.pontos();
		int n = p.length - 4, k0 = r.nextInt(Math.max(1, n));
		for (int o = 0; o < n; o++) {
			int k = (k0 + o) % n;
			double d = Math.hypot(p[k].x - perto.x, p[k].z - perto.z);
			if (d >= min && d <= max)
				return new Trecho(t.id(), java.util.Arrays.copyOfRange(p, k, p.length), t.velocidade(), false);
		}
		return null;
	}
}
