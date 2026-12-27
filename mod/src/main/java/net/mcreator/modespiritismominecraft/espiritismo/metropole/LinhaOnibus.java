package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.transito.Trecho;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Vias;

import org.jspecify.annotations.Nullable;

/**
 * A linha circular de uma cidade: um retângulo de ruas em volta do centro, no sentido horário (sempre dobrando à direita),
 * com um ponto a cada dois quarteirões. Sai toda da planta da cidade, sem guardar nada.
 */
public final class LinhaOnibus implements Vias {
	/** Em que altura do quarteirão o ônibus para, contando do cruzamento. */
	private static final double PARADA = 32.5;
	public final Urbanismo u;
	/** Distância do centro, em quarteirões. */
	private final int raio;

	private LinhaOnibus(Urbanismo u, int raio) {
		this.u = u;
		this.raio = raio;
	}

	/** null se a cidade não tem um anel de ruas completo. */
	public static @Nullable LinhaOnibus de(Malha.Cidade c) {
		Urbanismo u = Urbanismo.de(c);
		for (int r = 2; r > 0; r--) {
			LinhaOnibus l = new LinhaOnibus(u, r);
			boolean ok = true;
			for (int k = 0; k < l.trechos() && ok; k++)
				ok = Trafego.rua(u, l.i(k), l.j(k), l.rumo(k));
			if (ok)
				return l;
		}
		return null;
	}

	/** A linha da cidade em que o ponto está, ou null. */
	public static @Nullable LinhaOnibus em(ServerLevel l, double x, double z) {
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.em(x, z, 0);
		return c == null ? null : de(c);
	}

	private int trechos() {
		return 8 * raio;
	}

	/** Quantos pontos a linha tem. */
	public int pontos() {
		return 4 * raio;
	}

	private Direction rumo(int k) {
		return new Direction[]{Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH}[k / (2 * raio)];
	}

	private int i(int k) {
		int h = u.n / 2, p = k % (2 * raio);
		return switch (rumo(k)) {
			case EAST -> h - raio + p;
			case SOUTH -> h + raio;
			case WEST -> h + raio - p;
			default -> h - raio;
		};
	}

	private int j(int k) {
		int h = u.n / 2, p = k % (2 * raio);
		return switch (rumo(k)) {
			case EAST -> h - raio;
			case SOUTH -> h - raio + p;
			case WEST -> h + raio;
			default -> h + raio - p;
		};
	}

	/** A rua que sai do cruzamento (i, j) na direção d é da linha? 0 = tem ponto, 1 = só passa, -1 = não é. */
	public int naLinha(int i, int j, Direction d) {
		for (int k = 0; k < trechos(); k++)
			if (i(k) == i && j(k) == j && rumo(k) == d || i(k) + rumo(k).getStepX() == i && j(k) + rumo(k).getStepZ() == j && rumo(k) == d.getOpposite())
				return k % 2;
		return -1;
	}

	/** O ponto {@code n} fica no meio do quarteirão 2n. */
	private Vec3 lugar(int n, double avanco, double lado, double y) {
		int k = 2 * n;
		Direction d = rumo(k);
		return new Vec3(u.mundoX(0) + i(k) * Urbanismo.QUADRA + d.getStepX() * avanco - d.getStepZ() * lado, y, u.mundoZ(0) + j(k) * Urbanismo.QUADRA + d.getStepZ() * avanco + d.getStepX() * lado);
	}

	/** Meio do ônibus parado no ponto. */
	public Vec3 parada(int n, double y) {
		return lugar(n, PARADA, 2.5, y);
	}

	/** Bloco do meio-fio a {@code d} blocos do ponto. */
	public BlockPos meioFio(int n, int d, int y) {
		return BlockPos.containing(lugar(n, PARADA + d, 5.5, y));
	}

	/** Calçada onde se desce. */
	public Vec3 calcada(int n, double y) {
		return lugar(n, PARADA - 2, 6.6, y);
	}

	public Direction paraRua(int n) {
		return rumo(2 * n).getCounterClockWise();
	}

	public String nome(int n) {
		int k = 2 * n;
		Direction d = rumo(k);
		boolean leste = d.getAxis() == Direction.Axis.X;
		int esquina = leste ? i(k) + (d == Direction.EAST ? 0 : -1) : j(k) + (d == Direction.SOUTH ? 0 : -1);
		return u.nomeDaRua(!leste, leste ? j(k) : i(k)) + " com " + u.nomeDaRua(leste, Math.clamp(esquina, 0, u.n));
	}

	/** Ponto mais próximo até {@code raio} blocos, ou -1. */
	public int perto(double x, double z, double raio) {
		int melhor = -1;
		double d = raio;
		for (int n = 0; n < pontos(); n++) {
			Vec3 p = parada(n, 0);
			double e = Math.hypot(p.x - x, p.z - z);
			if (e < d) {
				d = e;
				melhor = n;
			}
		}
		return melhor;
	}

	/** Altura em que se anda na cidade, ou null se ainda não foi calculada. */
	public @Nullable Integer chao(ServerLevel l) {
		Integer y = Metropoles.pisoOuPedir(l, u.cidade);
		return y == null ? null : y + 1;
	}

	/** O quarteirão anterior ao do ponto {@code n}: é de lá que o ônibus vem. */
	public Trecho antes(int n, double y) {
		int k = Math.floorMod(2 * n - 1, trechos());
		return Trafego.trechoDeRua(u, y, i(k), j(k), rumo(k));
	}

	// ================================================================ Caminho fixo

	@Override
	public Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada) {
		return null;
	}

	@Override
	public Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada) {
		Malha m = Metropoles.malha(l);
		if (t.id().startsWith("x|"))
			return Trafego.doId(l, m, t.id().substring(2));
		Trecho obra = Trafego.continuar(u, t);
		if (obra != null)
			return obra;
		for (int k = 0; k < trechos(); k++)
			if (Trafego.trechoDeRua(u, 0, i(k), j(k), rumo(k)).id().equals(t.id())) {
				int p = (k + 1) % trechos();
				return Trafego.cruzar(l, m, u, i(p), j(p), rumo(k), t.pontos()[t.pontos().length - 1], r, rumo(p));
			}
		return null;
	}
}
