package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.EnumSet;

/**
 * Nosso Lar dentro da geração do mundo: o último passo do bioma desenha a cidade no chunk que está nascendo (nas threads
 * de geração, sem gastar tick), e o mesmo desenho serve para converter chunks de uma cidade antiga ({@link Obra}).
 */
public final class GeracaoColonia {
	private GeracaoColonia() {
	}

	/** Centro e altura do chão da cidade em cada dimensão onde ela existe (só Nosso Lar). */
	private static final Map<ResourceKey<Level>, BlockPos> ORIGENS = new ConcurrentHashMap<>();
	public static final AtomicLong chunksGerados = new AtomicLong(), nanosGeracao = new AtomicLong(), nanosMaximo = new AtomicLong();

	static void definirOrigem(ServerLevel level, BlockPos origem) {
		ORIGENS.put(level.dimension(), origem.immutable());
	}

	static void esquecer() {
		ORIGENS.clear();
	}

	public static BlockPos origem(Level level) {
		return ORIGENS.get(level.dimension());
	}

	/** O chunk toca a cidade (ou o talude em volta)? */
	static boolean toca(BlockPos origem, int cx, int cz) {
		return Cidade.toca((cx << 4) - origem.getX(), (cz << 4) - origem.getZ());
	}

	// ================================================================ Registro no gerador

	/** Desenha a cidade no chunk em geração. */
	public static final class CidadeFeature extends Feature<NoneFeatureConfiguration> {
		public CidadeFeature() {
			super(NoneFeatureConfiguration.CODEC);
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
			ServerLevel level = ctx.level().getLevel();
			BlockPos o = GeracaoColonia.origem(level);
			int cx = ctx.origin().getX() >> 4, cz = ctx.origin().getZ() >> 4;
			if (o == null || !toca(o, cx, cz))
				return false;
			long t0 = System.nanoTime();
			ChunkAccess chunk = ctx.level().getChunk(cx, cz);
			aplicar(chunk, o, Cidade.quadra((cx << 4) - o.getX(), (cz << 4) - o.getZ()), new Nascente(chunk), null, false);
			Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE));
			chunk.setData(RegistroColonia.VERSAO_CHUNK, LayoutColonia.VERSAO);
			long dt = System.nanoTime() - t0;
			chunksGerados.incrementAndGet();
			nanosGeracao.addAndGet(dt);
			nanosMaximo.accumulateAndGet(dt, Math::max);
			return true;
		}
	}

	/** Árvores e flores naturais só fora da cidade: evita copas invadindo as ruas vindas do chunk vizinho. */
	public static final class ForaDaCidade extends PlacementFilter {
		private static final ForaDaCidade UNICO = new ForaDaCidade();
		public static final MapCodec<ForaDaCidade> CODEC = MapCodec.unit(() -> UNICO);

		@Override
		protected boolean shouldPlace(PlacementContext ctx, RandomSource random, BlockPos p) {
			BlockPos o = GeracaoColonia.origem(ctx.getLevel().getLevel());
			return o == null || LayoutColonia.raio(p.getX() - o.getX(), p.getZ() - o.getZ()) > LayoutColonia.R_MARGEM;
		}

		@Override
		public PlacementModifierType<?> type() {
			return RegistroColonia.FORA_DA_CIDADE.get();
		}
	}

	// ================================================================ Escrita no chunk

	/** Onde o desenho é escrito (chunk nascendo ou chunk vivo). Coordenadas absolutas. */
	interface Escritor {
		BlockState ler(int x, int y, int z);

		void por(int x, int y, int z, BlockState s);

		void placa(BlockPos p, Cidade.Placa placa);
	}

	/** Chunk em geração: direto nas seções (a luz e os mapas de altura vêm depois). */
	private record Nascente(ChunkAccess chunk) implements Escritor {
		public BlockState ler(int x, int y, int z) {
			LevelChunkSection s = chunk.getSection(chunk.getSectionIndex(y));
			return s.hasOnlyAir() ? Pecas.AR : s.getBlockState(x & 15, y & 15, z & 15);
		}

		public void por(int x, int y, int z, BlockState s) {
			chunk.getSection(chunk.getSectionIndex(y)).setBlockState(x & 15, y & 15, z & 15, s, false);
			if (s.hasBlockEntity()) {
				CompoundTag t = posicao(x, y, z);
				t.putString("id", "DUMMY"); // o jogo cria o conteúdo padrão quando o chunk fica pronto
				chunk.setBlockEntityNbt(t);
			}
		}

		public void placa(BlockPos p, Cidade.Placa placa) {
			if (!(ler(p.getX(), p.getY(), p.getZ()).getBlock() instanceof net.minecraft.world.level.block.SignBlock))
				return;
			CompoundTag t = posicao(p.getX(), p.getY(), p.getZ());
			t.putString("id", "minecraft:sign");
			t.store("front_text", SignText.DIRECT_CODEC, NbtOps.INSTANCE, Lote.texto(placa.cor(), placa.linhas()));
			t.putBoolean("is_waxed", true);
			chunk.setBlockEntityNbt(t);
		}

		private static CompoundTag posicao(int x, int y, int z) {
			CompoundTag t = new CompoundTag();
			t.putInt("x", x);
			t.putInt("y", y);
			t.putInt("z", z);
			return t;
		}
	}

	/** Chunk já em jogo: sem efeitos nos vizinhos, sem itens soltos; o chunk inteiro é reenviado no fim. */
	static final class Vivo implements Escritor {
		private static final int FLAGS = Lote.FLAGS | Block.UPDATE_SKIP_ON_PLACE;
		private final ServerLevel level;
		private final LevelChunk chunk;
		private final BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		int escritos;

		Vivo(ServerLevel level, LevelChunk chunk) {
			this.level = level;
			this.chunk = chunk;
		}

		public BlockState ler(int x, int y, int z) {
			return chunk.getBlockState(m.set(x, y, z));
		}

		public void por(int x, int y, int z, BlockState s) {
			BlockPos p = new BlockPos(x, y, z);
			BlockState antes = chunk.setBlockState(p, s, FLAGS);
			if (antes != null) {
				level.updatePOIOnBlockStateChange(p, antes, s);
				escritos++;
			}
		}

		public void placa(BlockPos p, Cidade.Placa placa) {
			Lote.escreverPlaca(level, p, placa.cor(), placa.linhas());
		}
	}

	/**
	 * Põe o desenho {@code q} no chunk. Idempotente nas colunas da cidade; no talude parte da altura natural do próprio
	 * chunk (por isso cada chunk só passa uma vez, marcado com a versão). {@code so} limita a um retângulo relativo.
	 */
	static void aplicar(ChunkAccess chunk, BlockPos o, Cidade.Quadra q, Escritor w, LayoutColonia.Retangulo so, boolean existente) {
		int g = o.getY(), minY = chunk.getMinY(), maxY = chunk.getMaxY();
		int bx = chunk.getPos().getMinBlockX(), bz = chunk.getPos().getMinBlockZ();
		for (int lz = 0; lz < 16; lz++)
			for (int lx = 0; lx < 16; lx++) {
				int x = bx + lx, z = bz + lz, c = lz << 4 | lx;
				if (so != null && !so.contem(q.ox + lx, q.oz + lz))
					continue;
				int alto = Math.min(maxY, chunk.getHeight(Heightmap.Types.WORLD_SURFACE, lx, lz) + 1);
				switch (q.faixa[c]) {
					case Cidade.CIDADE -> {
						int fundo = Math.max(minY + 1, g + Cidade.Y0);
						for (int y = Math.max(alto, Math.min(maxY, g + q.topo[c])); y >= fundo; y--) {
							BlockState s = q.ler(lx, y - g, lz);
							if (w.ler(x, y, z) != s)
								w.por(x, y, z, s);
						}
						for (int y = fundo - 1; y > minY && !Lote.terreno(w.ler(x, y, z)); y--)
							w.por(x, y, z, Blocks.DIRT.defaultBlockState());
					}
					case Cidade.TALUDE -> talude(w, q.ox + lx, q.oz + lz, x, z, g, alto, minY);
					case Cidade.MARGEM -> {
						if (existente)
							for (int y = alto; y > g - 40 && y > minY; y--) {
								BlockState s = w.ler(x, y, z);
								if (s.is(BlockTags.LEAVES) && s.hasProperty(LeavesBlock.PERSISTENT) && !s.getValue(LeavesBlock.PERSISTENT))
									w.por(x, y, z, s.setValue(LeavesBlock.PERSISTENT, true));
							}
					}
					default -> {
					}
				}
			}
		for (Cidade.Placa p : q.placas) {
			BlockPos r = p.pos();
			if (so == null || so.contem(r.getX(), r.getZ()))
				if (g + r.getY() <= maxY)
					w.placa(o.offset(r), p);
		}
	}

	/** Uma coluna do talude: da altura da cidade até o terreno natural, sem quina. */
	private static void talude(Escritor w, int dx, int dz, int x, int z, int g, int alto, int minY) {
		int natural = alto;
		while (natural > minY && !Lote.terreno(w.ler(x, natural, z)) && w.ler(x, natural, z).getFluidState().isEmpty())
			natural--;
		double r = LayoutColonia.raio(dx, dz), t = (r - LayoutColonia.R_PLANO) / (LayoutColonia.R_TALUDE - LayoutColonia.R_PLANO);
		int alvo = (int) Math.round(g + (natural - g) * (t * t * (3 - 2 * t)));
		boolean estrada = Cidade.estrada(dx, dz);
		if (alvo == natural && !estrada)
			return;
		for (int y = alto; y > alvo; y--)
			if (!w.ler(x, y, z).isAir())
				w.por(x, y, z, Pecas.AR);
		w.por(x, alvo, z, estrada ? Blocks.DIRT_PATH.defaultBlockState() : Pecas.GRAMA);
		for (int y = alvo - 1; y > minY && !Lote.terreno(w.ler(x, y, z)); y--)
			w.por(x, y, z, Blocks.DIRT.defaultBlockState());
	}
}
