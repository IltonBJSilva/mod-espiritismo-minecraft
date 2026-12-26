package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import java.util.ArrayList;
import java.util.List;

/**
 * Um terreno com as coordenadas da planta do prédio: x para o lado, z da fachada (0) para os fundos, y a partir de onde se pisa.
 * As cenas são escritas nessas coordenadas e servem em qualquer orientação.
 */
public record Lugar(ServerLevel l, int minX, int y, int minZ, int larg, int fundo, Direction d) {
	/** O lote de uma cidade grande. */
	public static Lugar de(ServerLevel l, Malha.Cidade c, Urbanismo.Lote o) {
		Urbanismo u = Urbanismo.de(c);
		return new Lugar(l, u.mundoX(o.u()), Metropoles.piso(l, c) + 1, u.mundoZ(o.v()), o.a(), o.b(), o.direcao());
	}

	/** Um terreno qualquer (testes): a fachada fica para o norte. */
	public static Lugar solto(ServerLevel l, BlockPos canto, int lado) {
		return new Lugar(l, canto.getX(), canto.getY(), canto.getZ(), lado, lado, Direction.SOUTH);
	}

	public Vec3 p(double x, double dy, double z) {
		return switch (d) {
			case NORTH -> new Vec3(minX + x, y + dy, minZ + fundo - z);
			case EAST -> new Vec3(minX + z, y + dy, minZ + x);
			case WEST -> new Vec3(minX + larg - z, y + dy, minZ + x);
			default -> new Vec3(minX + x, y + dy, minZ + z);
		};
	}

	/** Do mundo para a planta (o y volta relativo ao piso). */
	public Vec3 planta(Vec3 m) {
		double x = m.x - minX, z = m.z - minZ, h = m.y - y;
		return switch (d) {
			case NORTH -> new Vec3(x, h, fundo - z);
			case EAST -> new Vec3(z, h, x);
			case WEST -> new Vec3(z, h, larg - x);
			default -> new Vec3(x, h, z);
		};
	}

	/** Vetor da planta para o mundo. */
	public Vec3 v(double dx, double dy, double dz) {
		return p(dx, dy, dz).subtract(p(0, 0, 0));
	}

	/** Giro de quem olha para o lado (dx, dz) da planta. */
	public float yaw(double dx, double dz) {
		Vec3 w = v(dx, 0, dz);
		return (float) (Mth.atan2(-w.x, w.z) * Mth.RAD_TO_DEG);
	}

	public Vec3 centro() {
		return new Vec3(minX + larg / 2.0, y, minZ + fundo / 2.0);
	}

	private boolean vazio(BlockPos b) {
		BlockState s = l.getBlockState(b);
		return s.getCollisionShape(l, b).isEmpty() && s.getFluidState().isEmpty();
	}

	/** Retângulo com chão firme e {@code alto} blocos de ar. */
	public boolean livre(double x0, double z0, double x1, double z1, int alto) {
		if (x0 < 0 || z0 < 0 || x1 > larg || z1 > fundo)
			return false;
		for (int x = Mth.floor(x0); x < Mth.ceil(x1); x++)
			for (int z = Mth.floor(z0); z < Mth.ceil(z1); z++) {
				BlockPos b = BlockPos.containing(p(x + 0.5, 0, z + 0.5));
				if (!l.isLoaded(b) || !l.getBlockState(b.below()).isFaceSturdy(l, b.below(), Direction.UP))
					return false;
				for (int k = 0; k < alto; k++)
					if (!vazio(b.above(k)))
						return false;
			}
		return true;
	}

	/** Centros de até {@code n} espaços livres de {@code w} por {@code f}, do mais perto de (cx, cz) para fora, sem pisar no que está em {@code ja}. */
	public List<Vec3> vagas(double cx, double cz, int w, int f, int alto, int n, double raio, List<double[]> ja) {
		List<double[]> tenta = new ArrayList<>();
		for (int x = 0; x + w <= larg; x++)
			for (int z = 0; z + f <= fundo; z++) {
				double q = Math.hypot(x + w / 2.0 - cx, z + f / 2.0 - cz);
				if (q <= raio)
					tenta.add(new double[]{x, z, q});
			}
		tenta.sort((a, b) -> Double.compare(a[2], b[2]));
		List<Vec3> r = new ArrayList<>();
		fora: for (double[] t : tenta) {
			if (r.size() >= n)
				break;
			double x0 = t[0], x1 = x0 + w, z0 = t[1], z1 = z0 + f;
			for (double[] o : ja)
				if (x0 < o[2] && x1 > o[0] && z0 < o[3] && z1 > o[1])
					continue fora;
			if (!livre(x0, z0, x1, z1, alto))
				continue;
			ja.add(new double[]{x0, z0, x1, z1});
			r.add(new Vec3(x0 + w / 2.0, 0, z0 + f / 2.0));
		}
		return r;
	}
}
