package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.ArrayDeque;

/**
 * Lista de operações de bloco de uma peça da cidade. Pode ir para o mundo ({@link #executarTudo(ServerLevel)}) ou para uma
 * tela em memória ({@link Alvo}), que é como a cidade v4 é desenhada, chunk a chunk. No mundo, todas as escritas usam
 * {@link #FLAGS}:
 * <ul>
 * <li>{@code UPDATE_KNOWN_SHAPE} (16): não propaga "atualização de forma" aos vizinhos — é essa propagação que fazia
 * uma flor cujo suporte foi trocado/removido chamar {@code Block.updateOrDestroy → destroyBlock(..., drop=true)} e
 * virar item (o bug das flores);</li>
 * <li>{@code UPDATE_SUPPRESS_DROPS} (32) e {@code UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS} (256): trocar/remover um bloco
 * nunca solta itens (nem o livro de um atril antigo);</li>
 * <li>{@code UPDATE_CLIENTS} (2): os clientes veem a mudança.</li>
 * </ul>
 * Plantas só entram depois do suporte final e só se {@code canSurvive} ({@link #planta}); colunas de terreno são
 * limpas de cima para baixo ({@link #coluna}). Blocos que se conectam (cercas, vidraças, muros, escadas) têm a forma
 * recalculada no fim da peça ({@link #finalizar}).
 */
public final class Lote {
	public static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;

	/** Onde as operações escrevem: o mundo ou uma tela em memória. */
	interface Alvo {
		BlockState ler(BlockPos p);

		void escrever(BlockPos p, BlockState s);

		boolean sobrevive(BlockState s, BlockPos p);

		/** Forma do bloco que se conecta aos vizinhos (cercas, vidraças, escadas...). */
		BlockState forma(BlockState s, BlockPos p);

		void placa(BlockPos p, ChatFormatting cor, String[] linhas);

		/** Coluna de terreno: chão em {@code alvo}, nada acima. */
		void coluna(int x, int z, int alvo, BlockState topo);
	}

	/** O mundo de verdade. */
	private record Mundo(ServerLevel level) implements Alvo {
		public BlockState ler(BlockPos p) {
			return level.getBlockState(p);
		}

		public void escrever(BlockPos p, BlockState s) {
			Lote.escrever(level, p, s);
		}

		public boolean sobrevive(BlockState s, BlockPos p) {
			return s.canSurvive(level, p);
		}

		public BlockState forma(BlockState s, BlockPos p) {
			return Block.updateFromNeighbourShapes(s, level, p);
		}

		public void placa(BlockPos p, ChatFormatting cor, String[] linhas) {
			Lote.escreverPlaca(level, p, cor, linhas);
		}

		public void coluna(int x, int z, int alvo, BlockState topo) {
			acertarColuna(level, x, z, alvo, topo);
		}
	}

	/** Uma operação; devolve o "custo" aproximado (blocos tocados). */
	interface Op {
		int aplicar(Alvo alvo);

		/** Posição de referência, ou Long.MIN_VALUE. */
		long pos();

		/** O bloco que esta operação escreve em {@link #pos}, ou null se não for uma escrita simples. */
		default BlockState bloco() {
			return null;
		}
	}

	private final ArrayDeque<Op> ops = new ArrayDeque<>();
	private final BlockPos origem;
	private final List<LayoutColonia.Retangulo> excluir;
	private final Alvo direto;
	private final Set<Long> conectar = new LinkedHashSet<>();
	/** Se não nulo, recebe a posição de cada planta efetivamente colocada (para testes/reparo). */
	Set<Long> plantasColocadas;

	/**
	 * @param origem  centro da cidade (y = chão)
	 * @param excluir retângulos relativos onde esta peça não escreve, ou null
	 */
	public Lote(BlockPos origem, List<LayoutColonia.Retangulo> excluir) {
		this(origem, excluir, null);
	}

	/** Lote que escreve na hora em {@code direto}, sem fila (desenho em memória, coordenadas relativas ao centro). */
	Lote(Alvo direto) {
		this(BlockPos.ZERO, null, direto);
	}

	private Lote(BlockPos origem, List<LayoutColonia.Retangulo> excluir, Alvo direto) {
		this.origem = origem;
		this.excluir = excluir;
		this.direto = direto;
	}

	private void por(Op op) {
		if (direto != null)
			op.aplicar(direto);
		else
			ops.add(op);
	}

	/** Passa a anotar em {@code destino} a posição de cada planta efetivamente colocada (testes). */
	public void registrarPlantas(Set<Long> destino) {
		this.plantasColocadas = destino;
	}

	public BlockPos origem() {
		return origem;
	}

	public int tamanho() {
		return ops.size();
	}

	public boolean vazio() {
		return ops.isEmpty();
	}

	/** Todos os blocos que este lote escreveria (posição, bloco), na ordem, sem tocar no mundo. */
	public void visitar(java.util.function.BiConsumer<BlockPos, BlockState> v) {
		for (Op op : ops)
			if (op.bloco() != null)
				v.accept(BlockPos.of(op.pos()), op.bloco());
	}

	/** Contrário de executar: troca por ar só os lugares que ainda têm exatamente o bloco (tipo) deste lote. */
	void apagarIguais(ServerLevel level) {
		visitar((p, s) -> {
			if (!s.isAir() && level.getBlockState(p).is(s.getBlock()))
				escrever(level, p, Blocks.AIR.defaultBlockState());
		});
	}

	private boolean excluido(int x, int z) {
		if (excluir == null)
			return false;
		int dx = x - origem.getX(), dz = z - origem.getZ();
		for (LayoutColonia.Retangulo r : excluir)
			if (r.contem(dx, dz))
				return true;
		return false;
	}

	// ================================================================ Escrita segura (usada também fora do Lote)

	/** Escreve um bloco sem cascata de atualizações e sem soltar itens. */
	public static boolean escrever(ServerLevel level, BlockPos pos, BlockState state) {
		if (level.isOutsideBuildHeight(pos))
			return false;
		BlockState atual = level.getBlockState(pos);
		if (atual == state || atual.is(Blocks.BEDROCK))
			return false;
		return level.setBlock(pos, state, FLAGS);
	}

	// ================================================================ Operações

	/** Bloco em coordenadas absolutas. */
	public void bloco(BlockPos p, BlockState s) {
		if (excluido(p.getX(), p.getZ()))
			return;
		final BlockPos pos = p.immutable();
		if (conecta(s))
			conectar.add(pos.asLong());
		por(new Op() {
			public int aplicar(Alvo a) {
				a.escrever(pos, s);
				return 1;
			}

			public long pos() {
				return pos.asLong();
			}

			@Override
			public BlockState bloco() {
				return s;
			}
		});
	}

	/** Bloco relativo à origem. */
	public void r(int dx, int dy, int dz, BlockState s) {
		bloco(origem.offset(dx, dy, dz), s);
	}

	/** Coloca só se o lugar estiver livre (ar ou planta substituível) — folhas, decoração. */
	public void seLivre(BlockPos p, BlockState s) {
		if (excluido(p.getX(), p.getZ()))
			return;
		final BlockPos pos = p.immutable();
		por(new Op() {
			public int aplicar(Alvo a) {
				if (a.ler(pos).isAir())
					a.escrever(pos, s);
				return 1;
			}

			public long pos() {
				return pos.asLong();
			}

			@Override
			public BlockState bloco() {
				return s;
			}
		});
	}

	/**
	 * Planta (flor, grama, muda, lanterna, vaso...): só é colocada se o lugar estiver livre E o bloco puder sobreviver
	 * ali ({@code canSurvive}) no momento em que a operação roda — ou seja, depois do suporte final.
	 */
	public void planta(BlockPos p, BlockState s) {
		if (excluido(p.getX(), p.getZ()))
			return;
		final BlockPos pos = p.immutable();
		por(new Op() {
			public int aplicar(Alvo a) {
				BlockState atual = a.ler(pos);
				if (!(atual.isAir() || atual.is(s.getBlock())) || !a.sobrevive(s, pos))
					return 1;
				if (s.getBlock() instanceof net.minecraft.world.level.block.DoublePlantBlock) {
					BlockPos cima = pos.above();
					if (!a.ler(cima).isAir())
						return 1;
					a.escrever(pos, s.setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
					a.escrever(cima, s.setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
				} else
					a.escrever(pos, s);
				if (plantasColocadas != null)
					plantasColocadas.add(pos.asLong());
				return 2;
			}

			public long pos() {
				return pos.asLong();
			}
		});
	}

	/**
	 * Acerta uma coluna de terreno: tudo acima de {@code alvo} sai DE CIMA PARA BAIXO (planta antes do suporte), o
	 * topo vira {@code topo} e os vazios logo abaixo são preenchidos com terra.
	 */
	public void coluna(int x, int z, int alvo, BlockState topo) {
		if (excluido(x, z))
			return;
		final long ref = BlockPos.asLong(x, alvo, z);
		por(new Op() {
			public int aplicar(Alvo a) {
				a.coluna(x, z, alvo, topo);
				return 4;
			}

			public long pos() {
				return ref;
			}
		});
	}

	static boolean terreno(BlockState s) {
		return !s.isAir() && s.getFluidState().isEmpty() && !s.canBeReplaced() && !s.is(BlockTags.LOGS) && !s.is(BlockTags.LEAVES) && !s.is(BlockTags.FLOWERS)
				&& !s.is(BlockTags.SAPLINGS) && !s.is(Blocks.SUGAR_CANE) && !s.is(Blocks.CACTUS) && !s.is(Blocks.BAMBOO) && !s.is(Blocks.MOSS_CARPET);
	}

	static int acertarColuna(ServerLevel level, int x, int z, int alvo, BlockState topoBloco) {
		int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		int custo = 1;
		// 1. De cima para baixo: plantas e folhas saem antes do bloco que as sustenta.
		for (int y = topo; y > alvo; y--) {
			m.set(x, y, z);
			if (!level.getBlockState(m).isAir()) {
				escrever(level, m, Blocks.AIR.defaultBlockState());
				custo++;
			}
		}
		// 2. Topo e preenchimento abaixo (água, vazios, plantas soterradas viram terra).
		m.set(x, alvo, z);
		escrever(level, m, topoBloco);
		for (int y = alvo - 1; y >= alvo - 16 && y > level.getMinY(); y--) {
			m.set(x, y, z);
			BlockState s = level.getBlockState(m);
			if (terreno(s))
				break;
			escrever(level, m, Blocks.DIRT.defaultBlockState());
			custo++;
		}
		return custo + 2;
	}

	// ================================================================ Peças compostas

	public void porta(BlockPos baixo, Direction frente, Block bloco) {
		BlockState s = bloco.defaultBlockState().setValue(DoorBlock.FACING, frente);
		bloco(baixo, s.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		bloco(baixo.above(), s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
	}

	public void cama(BlockPos pe, Direction direcao, Block bloco) {
		BlockState s = bloco.defaultBlockState().setValue(BedBlock.FACING, direcao);
		bloco(pe, s.setValue(BedBlock.PART, BedPart.FOOT));
		bloco(pe.relative(direcao), s.setValue(BedBlock.PART, BedPart.HEAD));
	}

	/** Placa de parede presa ao bloco atrás dela (que deve existir antes). Texto encerado. */
	public void placa(BlockPos pos, Direction frente, ChatFormatting cor, String... linhas) {
		bloco(pos, Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, frente));
		if (excluido(pos.getX(), pos.getZ()))
			return;
		final BlockPos p = pos.immutable();
		por(new Op() {
			public int aplicar(Alvo a) {
				a.placa(p, cor, linhas);
				return 4;
			}

			public long pos() {
				return p.asLong();
			}
		});
	}

	static SignText texto(ChatFormatting cor, String[] linhas) {
		SignText texto = new SignText();
		for (int i = 0; i < Math.min(4, linhas.length); i++)
			texto = texto.setMessage(i, Component.literal(linhas[i]).withStyle(cor));
		return texto;
	}

	static void escreverPlaca(ServerLevel level, BlockPos p, ChatFormatting cor, String[] linhas) {
		if (level.getBlockEntity(p) instanceof SignBlockEntity sign) {
			sign.setText(texto(cor, linhas), true);
			sign.setWaxed(true);
			sign.setChanged();
			level.sendBlockUpdated(p, sign.getBlockState(), sign.getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	static boolean conecta(BlockState s) {
		Block b = s.getBlock();
		return b instanceof FenceBlock || b instanceof IronBarsBlock || b instanceof WallBlock || b instanceof StairBlock || b instanceof FenceGateBlock;
	}

	/** Recalcula a forma dos blocos que se conectam (cercas, vidraças, muros, escadas) — sem cascata. */
	public void finalizar() {
		if (conectar.isEmpty())
			return;
		final long[] lista = conectar.stream().mapToLong(Long::longValue).toArray();
		conectar.clear();
		por(new Op() {
			public int aplicar(Alvo a) {
				for (long l : lista) {
					BlockPos p = BlockPos.of(l);
					BlockState s = a.ler(p);
					if (!conecta(s))
						continue;
					BlockState n = a.forma(s, p);
					if (n != s && !n.isAir())
						a.escrever(p, n);
				}
				return lista.length;
			}

			public long pos() {
				return Long.MIN_VALUE;
			}
		});
	}

	/** Executa tudo agora no mundo (testes). */
	public int executarTudo(ServerLevel level) {
		return executarTudo(new Mundo(level));
	}

	int executarTudo(Alvo alvo) {
		finalizar();
		int custo = 0;
		while (!ops.isEmpty())
			custo += ops.pollFirst().aplicar(alvo);
		return custo;
	}
}
