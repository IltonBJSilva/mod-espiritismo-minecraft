package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.RegistryAccess;

import java.util.HashSet;
import java.util.Set;

/**
 * Evita sobreposição destrutiva entre conjuntos de estruturas que o {@code exclusion_zone} do JSON não cobre (ele
 * aceita um único conjunto). Calcula, de forma determinística (só seed + parâmetros do structure_set), as posições
 * candidatas de um conjunto {@code random_spread} perto de um chunk. Barato: no máximo 9 regiões, sem gerar nada.
 */
public final class Vizinhanca {
	/** Conjunto que reúne as vilas grandes (jigsaw vanilla) e as cidades procedurais do mod. */
	public static final ResourceKey<StructureSet> ASSENTAMENTOS = ResourceKey.create(Registries.STRUCTURE_SET, RegistroMundo.id("vila_grande"));
	public static final ResourceKey<StructureSet> MANSAO = ResourceKey.create(Registries.STRUCTURE_SET, RegistroMundo.id("mansao_do_caminho"));
	public static final ResourceKey<StructureSet> VILAS_VANILLA = ResourceKey.create(Registries.STRUCTURE_SET, Identifier.withDefaultNamespace("villages"));

	private Vizinhanca() {
	}

	/** O structure_set de uma construção isolada (tem o mesmo id do modelo). */
	public static ResourceKey<StructureSet> conjunto(Modelo modelo) {
		return ResourceKey.create(Registries.STRUCTURE_SET, RegistroMundo.id(modelo.id));
	}

	/**
	 * Se algum candidato do conjunto {@code conjunto} fica a até {@code raioChunks} (distância de Chebyshev) de
	 * {@code chunk}. Conjuntos ausentes ou de outro tipo de distribuição são ignorados (false).
	 */
	public static boolean candidatoPerto(RegistryAccess acesso, long seed, ResourceKey<StructureSet> conjunto, ChunkPos chunk, int raioChunks) {
		var holder = acesso.lookupOrThrow(Registries.STRUCTURE_SET).get(conjunto);
		if (holder.isEmpty() || !(holder.get().value().placement() instanceof RandomSpreadStructurePlacement rs))
			return false;
		int espaco = rs.spacing();
		Set<Long> regioes = new HashSet<>();
		for (int dx = -raioChunks; dx <= raioChunks; dx += Math.max(1, Math.min(raioChunks, espaco - 1)))
			for (int dz = -raioChunks; dz <= raioChunks; dz += Math.max(1, Math.min(raioChunks, espaco - 1)))
				regioes.add(ChunkPos.pack(Math.floorDiv(chunk.x() + dx, espaco), Math.floorDiv(chunk.z() + dz, espaco)));
		// Garante os cantos (o passo acima pode pular o último).
		for (int dx : new int[]{-raioChunks, raioChunks})
			for (int dz : new int[]{-raioChunks, raioChunks})
				regioes.add(ChunkPos.pack(Math.floorDiv(chunk.x() + dx, espaco), Math.floorDiv(chunk.z() + dz, espaco)));
		for (long r : regioes) {
			ChunkPos regiao = ChunkPos.unpack(r);
			ChunkPos cand = rs.getPotentialStructureChunk(seed, regiao.x() * espaco, regiao.z() * espaco);
			if (Math.abs(cand.x() - chunk.x()) <= raioChunks && Math.abs(cand.z() - chunk.z()) <= raioChunks)
				return true;
		}
		return false;
	}
}
