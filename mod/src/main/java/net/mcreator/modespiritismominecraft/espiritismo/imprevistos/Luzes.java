package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Onde ficam as luzes de um pedaço da cidade, sem procurar no mundo: os postes saem da mesma conta que os colocou e as lâmpadas dos
 * prédios vêm da planta, desenhada numa folha de papel. Pode rodar fora da linha principal do jogo.
 */
final class Luzes {
	private Luzes() {
	}

	/** O hospital e os postos de saúde têm gerador. */
	static boolean temGerador(Modelo m) {
		return m == Modelo.HOSPITAL || m == Modelo.HOSPITAL_GERAL || m == Modelo.POSTO_SAUDE;
	}

	/** Os quarteirões (i, j) a (i + n - 1, j + n - 1), com as ruas em volta. {@code y}: altura do piso. */
	static List<BlockPos> pontos(Urbanismo u, int y, int i, int j, int n, RegistryAccess r, LevelHeightAccessor altura) {
		List<BlockPos> v = new ArrayList<>();
		int q = Urbanismo.QUADRA, m = Urbanismo.MEIA_RUA;
		for (int a = i * q - m; a < (i + n) * q + m; a++)
			for (int b = j * q - m; b < (j + n) * q + m; b++)
				if (u.poste(a, b))
					v.add(new BlockPos(u.mundoX(a), y + 5, u.mundoZ(b)));
		for (Urbanismo.Lote o : u.lotes)
			if (!temGerador(o.modelo()) && o.u() >= i * q && o.u() < (i + n) * q && o.v() >= j * q && o.v() < (j + n) * q)
				v.addAll(planta(new PecaEspirita(o.modelo(), o.estilo(), u.mundoX(o.u()), y, u.mundoZ(o.v()), o.direcao(), false, o.variante(), u.cidade.nome()), r, altura));
		return v;
	}

	/** As luzes de um prédio. */
	static List<BlockPos> planta(PecaEspirita peca, RegistryAccess r, LevelHeightAccessor altura) {
		Map<BlockPos, BlockState> papel = new HashMap<>();
		BoundingBox b = peca.getBoundingBox();
		ProtoChunk rascunho = new ProtoChunk(new ChunkPos(b.minX() >> 4, b.minZ() >> 4), UpgradeData.EMPTY, altura, PalettedContainerFactory.create(r), null);
		InvocationHandler h = (eu, metodo, a) -> switch (metodo.getName()) {
			case "getBlockState" -> papel.getOrDefault((BlockPos) a[0], Blocks.AIR.defaultBlockState());
			case "setBlock" -> {
				papel.put(((BlockPos) a[0]).immutable(), (BlockState) a[1]);
				yield true;
			}
			case "getFluidState" -> Fluids.EMPTY.defaultFluidState();
			case "getChunk" -> rascunho;
			case "registryAccess" -> r;
			case "getMinY" -> altura.getMinY();
			case "getMaxY" -> altura.getMaxY();
			case "getHeight" -> a == null ? altura.getHeight() : b.minY();
			case "hashCode" -> System.identityHashCode(eu);
			case "equals" -> eu == a[0];
			case "toString" -> "planta";
			default -> metodo.isDefault() ? InvocationHandler.invokeDefault(eu, metodo, a) : nada(metodo.getReturnType());
		};
		peca.construir((WorldGenLevel) Proxy.newProxyInstance(WorldGenLevel.class.getClassLoader(), new Class<?>[]{WorldGenLevel.class}, h), b.inflatedBy(1));
		List<BlockPos> v = new ArrayList<>();
		papel.forEach((p, s) -> {
			if (LuzApagadaBlock.de(s) != null)
				v.add(p);
		});
		return v;
	}

	private static Object nada(Class<?> c) {
		return c == boolean.class ? (Object) false : c == int.class ? (Object) 0 : c == long.class ? (Object) 0L : c == float.class ? (Object) 0F : c == double.class ? (Object) 0D : null;
	}
}
