package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A rodoviária de uma cidade, tirada da planta: nada é construído além do painel de partidas. O ônibus entra pela rua do lado,
 * encosta na plataforma e sai pela rua seguinte. Medidas na planta do prédio: {@code t} ao longo da pista e {@code z} da rua para dentro.
 */
public final class Terminal {
	private static final double PISTA = 5.7, ENCOSTADO = 8, PARADA = 24;
	public final Malha.Cidade cidade;
	/** Altura em que se anda. */
	public final int y;
	private final PecaEspirita peca;
	private final Direction rumo, dentro;
	private final boolean igual;
	private final Vec3 origem;
	/** Da rua até a plataforma e dela até a rua seguinte, com um ponto por bloco. */
	final Vec3[] chegada, saida;

	private Terminal(Malha.Cidade c, Urbanismo u, Urbanismo.Lote o, int y) {
		cidade = c;
		this.y = y;
		peca = new PecaEspirita(o.modelo(), o.estilo(), u.mundoX(o.u()), y - 1, u.mundoZ(o.v()), o.direcao(), false);
		BlockPos b = peca.mundo(0, 0, 0), x = peca.mundo(1, 0, 0).subtract(b);
		dentro = o.frente().getOpposite();
		rumo = dentro.getCounterClockWise(); // a plataforma fica à direita, do lado da porta
		igual = x.getX() == rumo.getStepX() && x.getZ() == rumo.getStepZ();
		origem = Vec3.atBottomCenterOf(peca.mundo(igual ? 0 : 47, 1, 0));
		List<Vec3> e = new ArrayList<>(), s = new ArrayList<>();
		reta(e, -6, 30, -6, 11);
		curva(e, -6, 11, -6, PISTA, -0.7, PISTA);
		reta(e, -0.7, PISTA, 9, PISTA);
		encosta(e, 9, PISTA, 18, ENCOSTADO);
		reta(e, 18, ENCOSTADO, PARADA, ENCOSTADO);
		reta(s, PARADA, ENCOSTADO, 29, ENCOSTADO);
		encosta(s, 29, ENCOSTADO, 38, PISTA);
		reta(s, 38, PISTA, 47.7, PISTA);
		curva(s, 47.7, PISTA, 53, PISTA, 53, 11);
		reta(s, 53, 11, 53, 42);
		chegada = e.toArray(Vec3[]::new);
		saida = s.toArray(Vec3[]::new);
	}

	private void reta(List<Vec3> l, double t0, double z0, double t1, double z1) {
		int n = (int) Math.ceil(Math.hypot(t1 - t0, z1 - z0));
		for (int k = l.isEmpty() ? 0 : 1; k <= n; k++)
			l.add(ponto(Mth.lerp(k / (double) n, t0, t1), Mth.lerp(k / (double) n, z0, z1)));
	}

	private void encosta(List<Vec3> l, double t0, double z0, double t1, double z1) {
		int n = (int) Math.ceil(Math.abs(t1 - t0));
		for (int k = 1; k <= n; k++) {
			double a = k / (double) n;
			l.add(ponto(Mth.lerp(a, t0, t1), Mth.lerp(a * a * (3 - 2 * a), z0, z1)));
		}
	}

	private void curva(List<Vec3> l, double t0, double z0, double tm, double zm, double t1, double z1) {
		for (int k = 1; k <= 8; k++) {
			double a = k / 8.0, b = 1 - a;
			l.add(ponto(b * b * t0 + 2 * a * b * tm + a * a * t1, b * b * z0 + 2 * a * b * zm + a * a * z1));
		}
	}

	/** Centro do bloco (t, z) da planta, na altura dos pés. */
	private Vec3 ponto(double t, double z) {
		return origem.add(rumo.getStepX() * t + dentro.getStepX() * z, 0, rumo.getStepZ() * t + dentro.getStepZ() * z);
	}

	/** Lugar em pé na plataforma, junto da porta do ônibus; {@code k} espalha quem chega junto. */
	public BlockPos plataforma(int k) {
		return BlockPos.containing(ponto(PARADA + 2 - Math.floorMod(k, 4), 10));
	}

	public Vec3 parada() {
		return ponto(PARADA, ENCOSTADO);
	}

	/** Lugares possíveis do painel, na plataforma e longe das colunas, do melhor para o pior. */
	List<BlockPos> paineis() {
		List<BlockPos> l = new ArrayList<>();
		for (int x : new int[]{25, 37, 13, 9, 27, 21})
			l.add(peca.mundo(x, 1, 12));
		return l;
	}

	/** Para a rua, de onde vem quem chega. */
	Direction frente() {
		return dentro.getOpposite();
	}

	long chave() {
		return BlockPos.asLong(cidade.rx(), 0, cidade.rz());
	}

	public double distancia(double x, double z) {
		Vec3 p = parada();
		return Math.hypot(p.x - x, p.z - z);
	}

	// ================================================================ Onde

	private static final java.util.Map<Malha.Cidade, Terminal> PRONTOS = new java.util.concurrent.ConcurrentHashMap<>();

	/** null se a cidade não tem rodoviária na planta. */
	public static @Nullable Terminal de(Malha.Cidade c, int y) {
		Terminal t = PRONTOS.get(c);
		if (t == null || t.y != y) {
			Urbanismo u = Urbanismo.de(c);
			for (Urbanismo.Lote o : u.lotes)
				if (o.modelo() == Modelo.RODOVIARIA) {
					PRONTOS.put(c, t = new Terminal(c, u, o, y));
					return t;
				}
			return null;
		}
		return t;
	}

	/** A rodoviária da cidade da região (rx, rz); null se não há ou se ainda está sendo calculada. */
	static @Nullable Terminal de(ServerLevel l, int rx, int rz) {
		for (Terminal t : PRONTOS.values())
			if (t.cidade.rx() == rx && t.cidade.rz() == rz)
				return t;
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.cidade(rx, rz);
		return c == null ? null : de(l, c);
	}

	/** Outro mundo pode ter a mesma cidade em outra altura. */
	static void esquecer() {
		PRONTOS.clear();
	}

	/** A pista está desimpedida? Se alguém construiu nela, o ônibus não vem até a plataforma. */
	boolean pistaLivre(ServerLevel l) {
		for (Vec3[] v : new Vec3[][]{chegada, saida})
			for (int k = 0; k < v.length; k += 2)
				for (int h = 0; h < 2; h++) {
					BlockPos b = BlockPos.containing(v[k].x, y + h + 0.1, v[k].z);
					if (l.isLoaded(b) && !l.getBlockState(b).getCollisionShape(l, b).isEmpty())
						return false;
				}
		return true;
	}

	/** null também enquanto a altura da cidade ainda está sendo calculada em segundo plano: tente de novo depois. */
	public static @Nullable Terminal de(ServerLevel l, Malha.Cidade c) {
		LinhaOnibus o = LinhaOnibus.de(c);
		Integer y = o == null ? null : o.chao(l);
		return y == null ? null : de(c, y);
	}

	/** O terminal da cidade em que o ponto está. */
	public static @Nullable Terminal em(ServerLevel l, double x, double z) {
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.em(x, z, 0);
		return c == null ? null : de(l, c);
	}
}
