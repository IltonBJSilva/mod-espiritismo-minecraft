package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.ticks.TickPriority;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.util.RandomSource;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.List;

/**
 * Um "mundo de papel": o mínimo de {@link LevelReader} para perguntar a um bloco se ele sobrevive num lugar
 * ({@code canSurvive}) e que forma toma ao lado dos vizinhos ({@code updateShape}), sem mundo nenhum. Só
 * {@link #getBlockState} importa; luz é sempre cheia; o resto não é usado pelos blocos da cidade e recusa.
 */
abstract class Leitor implements LevelReader, ScheduledTickAccess {
	private static final Direction[] ORDEM = {Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP};

	@Override
	public abstract BlockState getBlockState(BlockPos pos);

	/** Forma do bloco conforme os vizinhos (igual a Block.updateFromNeighbourShapes, sem mundo). */
	final BlockState conectado(BlockState s, BlockPos pos) {
		RandomSource r = RandomSource.create(pos.asLong());
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (Direction d : ORDEM) {
			m.setWithOffset(pos, d);
			s = s.updateShape(this, this, pos, d, m, getBlockState(m), r);
		}
		return s;
	}

	private static UnsupportedOperationException nao() {
		return new UnsupportedOperationException("mundo de papel");
	}

	@Override
	public FluidState getFluidState(BlockPos pos) {
		return getBlockState(pos).getFluidState();
	}

	@Override
	public BlockEntity getBlockEntity(BlockPos pos) {
		return null;
	}

	@Override
	public int getMinY() {
		return -64;
	}

	@Override
	public int getHeight() {
		return 320;
	}

	@Override
	public int getRawBrightness(BlockPos pos, int darkening) {
		return 15;
	}

	@Override
	public boolean canSeeSky(BlockPos pos) {
		return true;
	}

	@Override
	public LevelLightEngine getLightEngine() {
		throw nao();
	}

	@Override
	public ChunkAccess getChunk(int x, int z, ChunkStatus status, boolean gerar) {
		return null;
	}

	@Override
	public boolean hasChunk(int x, int z) {
		return true;
	}

	@Override
	public int getHeight(Heightmap.Types tipo, int x, int z) {
		return 1;
	}

	@Override
	public int getSkyDarken() {
		return 0;
	}

	@Override
	public BiomeManager getBiomeManager() {
		throw nao();
	}

	@Override
	public Holder<Biome> getUncachedNoiseBiome(int x, int y, int z) {
		throw nao();
	}

	@Override
	public boolean isClientSide() {
		return false;
	}

	@Override
	public int getSeaLevel() {
		return -10;
	}

	@Override
	public DimensionType dimensionType() {
		throw nao();
	}

	@Override
	public RegistryAccess registryAccess() {
		throw nao();
	}

	@Override
	public FeatureFlagSet enabledFeatures() {
		return FeatureFlags.DEFAULT_FLAGS;
	}

	@Override
	public EnvironmentAttributeReader environmentAttributes() {
		throw nao();
	}

	@Override
	public WorldBorder getWorldBorder() {
		throw nao();
	}

	@Override
	public List<VoxelShape> getEntityCollisions(Entity e, AABB area) {
		return List.of();
	}

	@Override
	public <T> ScheduledTick<T> createTick(BlockPos pos, T tipo, int atraso, TickPriority prioridade) {
		return new ScheduledTick<>(tipo, pos, atraso, prioridade, 0);
	}

	@Override
	public <T> ScheduledTick<T> createTick(BlockPos pos, T tipo, int atraso) {
		return new ScheduledTick<>(tipo, pos, atraso, 0);
	}

	private static final class SemTicks<T> implements LevelTickAccess<T> {
		@Override
		public void schedule(ScheduledTick<T> t) {
		}

		@Override
		public boolean hasScheduledTick(BlockPos p, T t) {
			return false;
		}

		@Override
		public boolean willTickThisTick(BlockPos p, T t) {
			return false;
		}

		@Override
		public int count() {
			return 0;
		}
	}

	private static final SemTicks<Block> BLOCOS = new SemTicks<>();
	private static final SemTicks<Fluid> FLUIDOS = new SemTicks<>();

	@Override
	public LevelTickAccess<Block> getBlockTicks() {
		return BLOCOS;
	}

	@Override
	public LevelTickAccess<Fluid> getFluidTicks() {
		return FLUIDOS;
	}
}
