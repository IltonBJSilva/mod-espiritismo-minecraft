package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Optional;
import java.util.Map;
import java.util.List;
import java.util.HashMap;

/**
 * Motor de construção INCREMENTAL do Umbral 2.0 (CONTRATO2: nunca tudo num tick). Cada obra é uma lista
 * determinística de operações; o servidor executa no máximo {@link #BLOCOS_POR_TICK} blocos por tick, só em chunks
 * já carregados (pausa sem gerar nada), e o índice do progresso fica salvo no Level ({@link RegistroUmbral2#MUNDO})
 * — retomável após reinício. Flags de colocação sem atualização de vizinhos (nada de quebra em cascata: o suporte
 * das plantas é colocado antes da planta).
 */
public final class ObrasUmbral2 {
	public static final String VALE = "vale", HOSPITAL = "hosp";
	public static final int BLOCOS_POR_TICK = 768;
	static final int FLAGS = Block.UPDATE_CLIENTS;

	public enum Tipo {
		SET, COLUNA, PLACA, BIOMA
	}

	/** Operação: SET (pos, estado); COLUNA (x, y..y2, z, estado); PLACA (pos, estado, texto); BIOMA (chunk x/z em pos, bioma em texto[0]). */
	public record Op(Tipo tipo, int x, int y, int z, int y2, BlockState estado, String[] texto, ChatFormatting cor) {
		static Op set(BlockPos p, BlockState s) {
			return new Op(Tipo.SET, p.getX(), p.getY(), p.getZ(), p.getY(), s, null, null);
		}

		static Op set(int x, int y, int z, BlockState s) {
			return new Op(Tipo.SET, x, y, z, y, s, null, null);
		}

		static Op coluna(int x, int y1, int y2, int z, BlockState s) {
			return new Op(Tipo.COLUNA, x, y1, z, y2, s, null, null);
		}

		static Op placa(BlockPos p, BlockState s, ChatFormatting cor, String... texto) {
			return new Op(Tipo.PLACA, p.getX(), p.getY(), p.getZ(), p.getY(), s, texto, cor);
		}

		static Op bioma(int chunkX, int chunkZ, String bioma) {
			return new Op(Tipo.BIOMA, chunkX, 0, chunkZ, 0, null, new String[]{bioma}, null);
		}

		public int custo() {
			return switch (tipo) {
				case COLUNA -> Math.max(1, y2 - y + 1);
				case BIOMA -> 64;
				default -> 1;
			};
		}

		BlockPos pos() {
			return tipo == Tipo.BIOMA ? new BlockPos(x * 16 + 8, 0, z * 16 + 8) : new BlockPos(x, y, z);
		}
	}

	/** Planos em memória por (Level, obra): reconstruídos de forma determinística após reinício. */
	private static final Map<String, List<Op>> PLANOS = new HashMap<>();

	private ObrasUmbral2() {
	}

	private static String chave(ServerLevel level, String obra) {
		return level.dimension().identifier() + "|" + obra;
	}

	public static boolean iniciada(ServerLevel level, String obra) {
		return RegistroUmbral2.temMundo(level, obra + ".i");
	}

	public static boolean concluida(ServerLevel level, String obra) {
		return RegistroUmbral2.mundo(level, obra + ".ok") == 1L;
	}

	public static long progresso(ServerLevel level, String obra) {
		return RegistroUmbral2.mundo(level, obra + ".i");
	}

	/** Começa (persistente) uma obra com o plano dado. Idempotente. */
	public static void iniciar(ServerLevel level, String obra, List<Op> plano) {
		PLANOS.put(chave(level, obra), plano);
		if (!iniciada(level, obra)) {
			RegistroUmbral2.mundo(level, obra + ".i", 0L);
			ModEspiritismoMinecraftMod.LOGGER.info("Umbral 2.0: obra '{}' iniciada ({} operações)", obra, plano.size());
		}
	}

	/** Apaga o progresso salvo (testes). */
	public static void reiniciar(ServerLevel level, String obra) {
		java.util.Map<String, Long> m = level.getData(RegistroUmbral2.MUNDO);
		m.remove(obra + ".i");
		m.remove(obra + ".ok");
		level.setData(RegistroUmbral2.MUNDO, m);
		PLANOS.remove(chave(level, obra));
	}

	/** Esquece os planos em memória (simula reinício nos testes). */
	public static void esquecer(ServerLevel level, String obra) {
		PLANOS.remove(chave(level, obra));
	}

	public static boolean emMemoria(ServerLevel level, String obra) {
		return PLANOS.containsKey(chave(level, obra));
	}

	/** Executa até {@code orcamento} blocos da obra. Devolve quantos executou (0 = parada ou concluída). */
	public static int processar(ServerLevel level, String obra, int orcamento) {
		List<Op> plano = PLANOS.get(chave(level, obra));
		if (plano == null || !iniciada(level, obra) || concluida(level, obra))
			return 0;
		int i = (int) progresso(level, obra);
		int feitos = 0;
		while (i < plano.size() && feitos < orcamento) {
			Op op = plano.get(i);
			if (!level.isLoaded(op.pos()))
				break; // chunk descarregado: pausa sem gerar nada
			executar(level, op);
			feitos += op.custo();
			i++;
		}
		RegistroUmbral2.mundo(level, obra + ".i", i);
		if (i >= plano.size()) {
			RegistroUmbral2.mundo(level, obra + ".ok", 1L);
			ModEspiritismoMinecraftMod.LOGGER.info("Umbral 2.0: obra '{}' concluída", obra);
		}
		return feitos;
	}

	// ================================================================ Execução

	static void set(ServerLevel level, BlockPos pos, BlockState s) {
		if (level.isOutsideBuildHeight(pos))
			return;
		BlockState atual = level.getBlockState(pos);
		if (atual == s || atual.is(Blocks.BEDROCK))
			return;
		level.setBlock(pos, s, FLAGS);
	}

	static void executar(ServerLevel level, Op op) {
		switch (op.tipo()) {
			case SET -> set(level, op.pos(), op.estado());
			case COLUNA -> {
				BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
				for (int y = op.y(); y <= op.y2(); y++)
					set(level, m.set(op.x(), y, op.z()), op.estado());
			}
			case PLACA -> {
				set(level, op.pos(), op.estado());
				if (level.getBlockEntity(op.pos()) instanceof SignBlockEntity sign) {
					SignText texto = new SignText();
					for (int i = 0; i < Math.min(4, op.texto().length); i++)
						texto = texto.setMessage(i, Component.literal(op.texto()[i]).withStyle(op.cor()));
					sign.setText(texto, true);
					sign.setWaxed(true);
					sign.setChanged();
					level.sendBlockUpdated(op.pos(), sign.getBlockState(), sign.getBlockState(), FLAGS);
				}
			}
			case BIOMA -> pintarBioma(level, op.x(), op.z(), op.texto()[0]);
		}
	}

	/** Aplica o bioma próprio da região ao chunk inteiro (como o /fillbiome), só se carregado. */
	static void pintarBioma(ServerLevel level, int chunkX, int chunkZ, String bioma) {
		try {
			Optional<Holder.Reference<Biome>> h = level.registryAccess().lookupOrThrow(Registries.BIOME)
					.get(ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, bioma)));
			if (h.isEmpty())
				return;
			ChunkAccess chunk = level.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
			if (chunk == null)
				return;
			Holder<Biome> alvo = h.get();
			chunk.fillBiomesFromNoise((qx, qy, qz, sampler) -> alvo, level.getChunkSource().randomState().sampler());
			chunk.markUnsaved();
			level.getChunkSource().chunkMap.resendBiomesForChunks(List.of(chunk));
		} catch (RuntimeException e) {
			ModEspiritismoMinecraftMod.LOGGER.debug("Umbral 2.0: bioma não aplicado em {},{}: {}", chunkX, chunkZ, e.toString());
		}
	}

}
