package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.itens.AssentoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Onde a reunião acontece, lido dos blocos que já existem: a mesa mediúnica com as cadeiras em volta ou, nas casas pequenas, a mesa do livro com os
 * bancos da frente. Nada é construído nem trocado, por isso serve aos Centros de mundos antigos.
 *
 * @param lugares em ordem: os mais próximos de quem dirige primeiro
 * @param cabeceira onde fica, em pé, quem dirige a casa
 */
public record Mesa(BlockPos centro, Vec3 meio, List<Lugar> lugares, Vec3 cabeceira) {
	public static final int MINIMO = 4, MAXIMO = 8;
	private static final int RAIO = 18, ALTO = 7;

	/** @param frente para onde a cadeira olha */
	public record Lugar(BlockPos bloco, Vec3 pos, Direction frente) {
		public float giro() {
			return frente.toYRot();
		}
	}

	/** A mesa mais próxima de {@code de}, com lugares bastantes; null se não há. Só olha blocos já carregados. */
	@Nullable
	public static Mesa procurar(ServerLevel l, BlockPos de) {
		List<BlockPos> mesas = new ArrayList<>(), livros = new ArrayList<>();
		BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
		for (int x = -RAIO; x <= RAIO; x++)
			for (int z = -RAIO; z <= RAIO; z++) {
				if (!l.hasChunk(de.getX() + x >> 4, de.getZ() + z >> 4))
					continue;
				for (int y = -ALTO; y <= ALTO; y++) {
					BlockState s = l.getBlockState(q.setWithOffset(de, x, y, z));
					if (s.is(RegistroItens.MESA_MEDIUNICA.get()))
						mesas.add(q.immutable());
					else if (s.is(RegistroItens.LIVRO_1857.get()))
						livros.add(q.immutable());
				}
			}
		Comparator<BlockPos> perto = Comparator.comparingDouble(b -> b.distSqr(de));
		mesas.sort(perto);
		livros.sort(perto);
		for (BlockPos b : mesas) {
			Mesa m = daMesa(l, b, de);
			if (m != null)
				return m;
		}
		for (BlockPos b : livros) {
			Mesa m = doLivro(l, b.below());
			if (m != null)
				return m;
		}
		return null;
	}

	/** Mesa mediúnica: junta os blocos encostados e as cadeiras em volta. */
	@Nullable
	private static Mesa daMesa(ServerLevel l, BlockPos b, BlockPos de) {
		Set<BlockPos> toda = new HashSet<>(List.of(b));
		List<BlockPos> fila = new ArrayList<>(toda);
		while (!fila.isEmpty() && toda.size() < 40) {
			BlockPos a = fila.removeLast();
			for (Direction d : Direction.Plane.HORIZONTAL)
				if (l.getBlockState(a.relative(d)).is(RegistroItens.MESA_MEDIUNICA.get()) && toda.add(a.relative(d)))
					fila.add(a.relative(d));
		}
		int x0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z0 = x0, z1 = x1;
		for (BlockPos a : toda) {
			x0 = Math.min(x0, a.getX());
			x1 = Math.max(x1, a.getX());
			z0 = Math.min(z0, a.getZ());
			z1 = Math.max(z1, a.getZ());
		}
		Vec3 meio = new Vec3((x0 + x1 + 1) / 2.0, b.getY(), (z0 + z1 + 1) / 2.0);
		List<Lugar> v = lugares(l, x0 - 2, x1 + 2, z0 - 2, z1 + 2, b.getY(), meio);
		if (v.size() < MINIMO)
			return null;
		boolean comprida = x1 - x0 >= z1 - z0;
		List<Vec3> pontas = new ArrayList<>(comprida ? List.of(new Vec3(x0 - 0.7, b.getY(), meio.z), new Vec3(x1 + 1.7, b.getY(), meio.z)) : List.of(new Vec3(meio.x, b.getY(), z0 - 0.7), new Vec3(meio.x, b.getY(), z1 + 1.7)));
		pontas.sort(Comparator.comparingDouble(p -> p.distanceToSqr(de.getX() + 0.5, de.getY(), de.getZ() + 0.5)));
		for (Vec3 p : pontas)
			if (emPe(l, p))
				return montar(l, b, meio, v, p);
		return montar(l, b, meio, v, pontas.getFirst());
	}

	/** Casa pequena: a mesa do livro diante dos bancos do salão. */
	@Nullable
	private static Mesa doLivro(ServerLevel l, BlockPos b) {
		Vec3 meio = b.getBottomCenter();
		List<Lugar> v = lugares(l, b.getX() - 6, b.getX() + 6, b.getZ() - 6, b.getZ() + 6, b.getY(), meio);
		if (v.size() < MINIMO)
			return null;
		Vec3 publico = Vec3.ZERO;
		for (Lugar x : v)
			publico = publico.add(x.pos.subtract(meio));
		Direction atras = Direction.getApproximateNearest(publico.multiply(-1, 0, -1));
		// A cadeira atrás da mesa é de quem dirige: ninguém mais senta nela.
		v.removeIf(x -> x.pos.subtract(meio).dot(atras.getUnitVec3()) > 0);
		Direction lado = atras.getClockWise();
		for (int[] o : new int[][]{{1, 0}, {1, 1}, {1, -1}, {1, 2}, {1, -2}, {0, 2}, {0, -2}, {0, 3}, {0, -3}}) {
			Vec3 p = b.relative(atras, o[0]).relative(lado, o[1]).getBottomCenter();
			if (emPe(l, p))
				return v.size() < MINIMO ? null : montar(l, b, meio, v, p);
		}
		return null;
	}

	private static Mesa montar(ServerLevel l, BlockPos b, Vec3 meio, List<Lugar> v, Vec3 cabeceira) {
		v.sort(Comparator.comparingDouble((Lugar x) -> x.pos.distanceToSqr(cabeceira)).thenComparingInt(x -> x.bloco.getX()).thenComparingInt(x -> x.bloco.getZ()));
		return new Mesa(b, meio, List.copyOf(v.subList(0, Math.min(MAXIMO, v.size()))), cabeceira);
	}

	private static boolean emPe(ServerLevel l, Vec3 p) {
		BlockPos b = BlockPos.containing(p);
		return l.getBlockState(b).getCollisionShape(l, b).max(Direction.Axis.Y) < 0.2 && l.getBlockState(b.above()).getCollisionShape(l, b.above()).isEmpty() && l.getBlockState(b.below()).isFaceSturdy(l, b.below(), Direction.UP);
	}

	/** Assentos do mod e degraus usados como banco, virados para a mesa e com espaço para a cabeça. */
	private static List<Lugar> lugares(ServerLevel l, int x0, int x1, int z0, int z1, int y, Vec3 meio) {
		List<Lugar> v = new ArrayList<>();
		for (BlockPos q : BlockPos.betweenClosed(x0, y, z0, x1, y, z1)) {
			BlockState s = l.getBlockState(q);
			Direction frente;
			double alto;
			if (s.getBlock() instanceof AssentoBlock) {
				frente = s.getValue(BlocoOrientado.FACING);
				alto = 0.5;
			} else if (s.getBlock() instanceof StairBlock && s.getValue(StairBlock.HALF) == Half.BOTTOM) {
				frente = s.getValue(StairBlock.FACING).getOpposite();
				alto = 0.5;
			} else
				continue;
			Vec3 c = q.getBottomCenter();
			if (meio.subtract(c).multiply(1, 0, 1).dot(frente.getUnitVec3()) < 0.6 || !l.getBlockState(q.above()).getCollisionShape(l, q.above()).isEmpty())
				continue;
			v.add(new Lugar(q.immutable(), c.add(0, alto, 0).add(frente.getUnitVec3().scale(0.06)), frente));
		}
		return v;
	}
}
