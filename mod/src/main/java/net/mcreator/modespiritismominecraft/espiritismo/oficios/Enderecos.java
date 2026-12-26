package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.gps.Tipo;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.ArrayList;
import java.util.List;

/** Portas, calçadas e cantos dos prédios das cidades grandes, a partir da planta (sem ler blocos). */
public final class Enderecos {
	/** @param pos onde se pisa, na calçada em frente à porta */
	public record Porta(BlockPos pos, String nome, Urbanismo.Lote lote) {
	}

	private Enderecos() {
	}

	/** Cidade grande em que o ponto está, ou a de até 90 blocos dali; null se não houver. */
	public static Malha.@Nullable Cidade cidade(ServerLevel l, Vec3 onde) {
		if (l.dimension() != Level.OVERWORLD)
			return null;
		Malha.Cidade c = Metropoles.em(l, BlockPos.containing(onde));
		Malha m = c == null ? Metropoles.malha(l) : null;
		return m == null ? c : m.em(onde.x, onde.z, 90);
	}

	public static String chave(Malha.Cidade c) {
		return c.rx() + "," + c.rz();
	}

	/** Bloco do mundo para o ponto (x, y, z) da planta de um lote (z = 0 é a fachada; y = 1 é onde se pisa). */
	public static BlockPos local(Urbanismo u, int piso, Urbanismo.Lote o, int x, int y, int z) {
		int x0 = u.mundoX(o.u()), z0 = u.mundoZ(o.v());
		return switch (o.frente()) {
			case SOUTH -> new BlockPos(x0 + x, piso + y, z0 + o.b() - 1 - z);
			case EAST -> new BlockPos(x0 + o.a() - 1 - z, piso + y, z0 + x);
			case WEST -> new BlockPos(x0 + z, piso + y, z0 + x);
			default -> new BlockPos(x0 + x, piso + y, z0 + z);
		};
	}

	public static Porta porta(ServerLevel l, Malha.Cidade c, Urbanismo.Lote o) {
		Urbanismo u = Urbanismo.de(c);
		int fx = o.frente().getStepX(), fz = o.frente().getStepZ();
		int a = o.u() + o.a() / 2 + fx * (o.a() / 2 + 1), b = o.v() + o.b() / 2 + fz * (o.b() / 2 + 1);
		boolean vertical = fx != 0;
		String nome = o.modelo().id.startsWith("casa_") && Tipo.de(o.modelo()) == null ? "Casa" : Tipo.nome(o.modelo());
		return new Porta(new BlockPos(u.mundoX(a), Metropoles.piso(l, c) + 1, u.mundoZ(b)), nome + ", " + u.nomeDaRua(vertical, Math.round((vertical ? a : b) / (float) Urbanismo.QUADRA)), o);
	}

	/** O prédio desse tipo mais próximo de {@code de}, nesta cidade. */
	@Nullable
	public static Porta perto(ServerLevel l, Malha.Cidade c, Vec3 de, Modelo... tipos) {
		Porta melhor = null;
		double d = 1e18;
		for (Modelo m : tipos) {
			for (Urbanismo.Lote o : Urbanismo.de(c).lotes)
				if (o.modelo() == m) {
					Porta p = porta(l, c, o);
					double e = Vec3.atCenterOf(p.pos).distanceToSqr(de);
					if (e < d) {
						d = e;
						melhor = p;
					}
				}
			if (melhor != null)
				return melhor;
		}
		return melhor;
	}

	private static boolean moradia(Modelo m) {
		return m == Modelo.PREDIO_ALTO || m == Modelo.PREDIO_MEDIO || m == Modelo.PREDIO_BAIXO || m == Modelo.SOBRADO_LOJA || m == Modelo.CASA_TERREA || m == Modelo.CASA_SOBRADO || m == Modelo.CASA_VARANDA;
	}

	/** Uma moradia entre {@code min} e {@code max} blocos de {@code de} (ou a menos ruim, se não houver). */
	@Nullable
	public static Porta casa(ServerLevel l, Malha.Cidade c, Vec3 de, double min, double max, RandomSource r) {
		List<Urbanismo.Lote> v = new ArrayList<>(), todos = new ArrayList<>();
		Urbanismo u = Urbanismo.de(c);
		for (Urbanismo.Lote o : u.lotes)
			if (moradia(o.modelo())) {
				double d = Math.hypot(u.mundoX(o.u() + o.a() / 2) - de.x, u.mundoZ(o.v() + o.b() / 2) - de.z);
				todos.add(o);
				if (d >= min && d <= max)
					v.add(o);
			}
		if (v.isEmpty())
			v = todos;
		return v.isEmpty() ? null : porta(l, c, v.get(r.nextInt(v.size())));
	}

	/** {@code n} lugares lado a lado na calçada, em frente ao prédio. */
	static List<Long> calcada(Porta p, int n) {
		Direction lado = p.lote.frente().getClockWise();
		List<Long> v = new ArrayList<>();
		for (int i = 0; i < n; i++)
			v.add(p.pos.relative(lado, (i % 2 == 0 ? 1 : -1) * (i / 2 * 3 + 2)).asLong());
		return v;
	}

	/** Meio da rua em frente à porta: onde um carro para. */
	static Vec3 rua(Porta p) {
		Direction f = p.lote.frente();
		return Vec3.atBottomCenterOf(p.pos.relative(f, 5));
	}

	/** Asfalto mais próximo de {@code de} (até 24 blocos) onde cabe um carro, com o sentido da rua em {@code yaw[0]}. */
	@Nullable
	static Vec3 asfalto(ServerLevel l, Malha.Cidade c, Vec3 de, float[] yaw) {
		Urbanismo u = Urbanismo.de(c);
		int cu = u.u(Mth.floor(de.x)), cv = u.v(Mth.floor(de.z)), y = Metropoles.piso(l, c) + 1;
		Vec3 melhor = null;
		double d = 25;
		for (int a = -24; a <= 24; a++)
			for (int b = -24; b <= 24; b++) {
				double e = Math.hypot(a, b);
				if (e >= d || e < 3 || u.chao(cu + a, cv + b) != Urbanismo.ASFALTO)
					continue;
				int ra = Math.floorMod(cu + a + 8, 64) - 8, rb = Math.floorMod(cv + b + 8, 64) - 8;
				boolean vertical = ra >= -5 && ra < 5 && !(rb >= -8 && rb < 8), horizontal = rb >= -5 && rb < 5 && !(ra >= -8 && ra < 8);
				if (vertical == horizontal || Math.abs((vertical ? ra : rb) + 0.5) < 2.4) // fora dos cruzamentos e do meio da rua
					continue;
				Vec3 p = new Vec3(u.mundoX(cu + a) + 0.5, y, u.mundoZ(cv + b) + 0.5);
				if (!l.isLoaded(BlockPos.containing(p)) || !l.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(p, p).inflate(4, 2, 4), x -> !(x instanceof net.minecraft.world.entity.player.Player)).isEmpty())
					continue;
				d = e;
				melhor = p;
				yaw[0] = vertical ? ra < 0 ? 0F : 180F : rb < 0 ? 90F : -90F; // mão direita
			}
		return melhor;
	}
}
