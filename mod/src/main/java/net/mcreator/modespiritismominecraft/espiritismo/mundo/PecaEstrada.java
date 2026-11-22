package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.neoforged.neoforge.common.world.PieceBeardifierModifier;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

/**
 * Estrada de saída de uma cidade: faixa reta de 3 blocos de largura que ACOMPANHA o terreno (troca o bloco do topo
 * pelo caminho e limpa a vegetação rasteira) e vira ponte de madeira com guarda-corpo sobre água. Não usa adaptação de
 * terreno ({@link PieceBeardifierModifier} com NONE). Na ponta de fora fica uma placa com o nome da cidade.
 */
public class PecaEstrada extends StructurePiece implements PieceBeardifierModifier {
	private final Estilo estilo;
	private final String nome;
	private final int placaX, placaZ;
	private final Direction saida;

	public PecaEstrada(BoundingBox caixa, Estilo estilo, String nome, int placaX, int placaZ, Direction saida) {
		super(RegistroMundo.PECA_ESTRADA.get(), 0, caixa);
		this.estilo = estilo;
		this.nome = nome;
		this.placaX = placaX;
		this.placaZ = placaZ;
		this.saida = saida;
	}

	public PecaEstrada(CompoundTag tag) {
		super(RegistroMundo.PECA_ESTRADA.get(), tag);
		this.estilo = Estilo.porNome(tag.getStringOr("Estilo", "CARVALHO"));
		this.nome = tag.getStringOr("Nome", "");
		this.placaX = tag.getIntOr("PX", 0);
		this.placaZ = tag.getIntOr("PZ", 0);
		this.saida = Direction.from2DDataValue(tag.getIntOr("Saida", 0));
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		tag.putString("Estilo", estilo.name());
		tag.putString("Nome", nome);
		tag.putInt("PX", placaX);
		tag.putInt("PZ", placaZ);
		tag.putInt("Saida", saida.get2DDataValue());
	}

	public String nome() {
		return nome;
	}

	@Override
	public BoundingBox getBeardifierBox() {
		return boundingBox;
	}

	@Override
	public TerrainAdjustment getTerrainAdjustment() {
		return TerrainAdjustment.NONE;
	}

	@Override
	public int getGroundLevelDelta() {
		return 0;
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random, BoundingBox chunkBB, ChunkPos chunkPos,
			BlockPos referencePos) {
		construir(level, chunkBB);
	}

	/** Desenha a parte da estrada que cai em {@code caixa} (público para a API/testes). */
	public void construir(WorldGenLevel level, BoundingBox caixa) {
		boolean aoLongoDeX = boundingBox.getXSpan() > boundingBox.getZSpan();
		int x0 = Math.max(boundingBox.minX(), caixa.minX()), x1 = Math.min(boundingBox.maxX(), caixa.maxX());
		int z0 = Math.max(boundingBox.minZ(), caixa.minZ()), z1 = Math.min(boundingBox.maxZ(), caixa.maxZ());
		BlockState piso = estilo.caminho.defaultBlockState();
		BlockState tabua = estilo.piso.defaultBlockState().is(BlockTags.PLANKS) ? estilo.piso.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		// Na geração, os mapas de altura "_WG"; num mundo já carregado (API/testes), os mapas vivos.
		boolean vivo = level instanceof net.minecraft.server.level.ServerLevel;
		Heightmap.Types superficie = vivo ? Heightmap.Types.WORLD_SURFACE : Heightmap.Types.WORLD_SURFACE_WG;
		Heightmap.Types leito = vivo ? Heightmap.Types.OCEAN_FLOOR : Heightmap.Types.OCEAN_FLOOR_WG;
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++) {
				int h = level.getHeight(superficie, x, z);
				int fundo = level.getHeight(leito, x, z);
				boolean borda = aoLongoDeX ? (z == boundingBox.minZ() || z == boundingBox.maxZ()) : (x == boundingBox.minX() || x == boundingBox.maxX());
				int ao = aoLongoDeX ? x : z;
				p.set(x, h - 1, z);
				BlockState topo = level.getBlockState(p);
				if (h != fundo || !topo.getFluidState().isEmpty()) {
					// Ponte: tabuado logo acima da água, guarda-corpo nas bordas e pilares de tempos em tempos.
					p.set(x, h, z);
					level.setBlock(p, tabua, Block.UPDATE_CLIENTS);
					if (borda) {
						level.setBlock(p.above(), estilo.cerca.defaultBlockState(), Block.UPDATE_CLIENTS);
						if (Math.floorMod(ao, 8) == 0) {
							level.setBlock(p.above(2), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_CLIENTS);
							for (int i = 1; i < 40; i++) {
								BlockPos q = p.below(i);
								BlockState s = level.getBlockState(q);
								if (!s.getFluidState().is(Fluids.WATER) && !s.isAir() && !s.canBeReplaced())
									break;
								level.setBlock(q, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), Block.UPDATE_CLIENTS);
							}
						}
					}
					continue;
				}
				if (topo.is(BlockTags.LEAVES) || topo.is(BlockTags.LOGS))
					continue;
				level.setBlock(p, piso, Block.UPDATE_CLIENTS);
				for (int i = 0; i < 3; i++) {
					p.set(x, h + i, z);
					BlockState s = level.getBlockState(p);
					if (!s.isAir() && s.canBeReplaced() && s.getFluidState().isEmpty())
						level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
				}
			}
		// Placa na ponta de fora, ao lado da estrada.
		Direction lado = saida.getClockWise();
		int sx = placaX + lado.getStepX() * 2, sz = placaZ + lado.getStepZ() * 2;
		if (caixa.isInside(sx, caixa.minY() + 1, sz)) {
			int h = level.getHeight(superficie, sx, sz);
			BlockPos base = new BlockPos(sx, h, sz);
			if (level.getBlockState(base.below()).getFluidState().isEmpty()) {
				BlockState placa = Blocks.SPRUCE_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, RotationSegment.convertToSegment(saida));
				level.setBlock(base, estilo.cerca.defaultBlockState(), Block.UPDATE_CLIENTS);
				level.setBlock(base.above(), placa, Block.UPDATE_CLIENTS);
				if (level.getBlockEntity(base.above()) instanceof SignBlockEntity s)
					PecaEspirita.escreverPlaca(s, PecaEspirita.texto("Bem-vindo(a) a", nome.length() > 15 ? nome.replace("Povoado de ", "") : nome, "", "Siga a estrada"),
							level.registryAccess());
				BlockPos poste = base.relative(saida.getCounterClockWise(), 0).relative(lado, 1);
				if (level.getBlockState(poste.below()).isSolid() && level.getBlockState(poste).isAir()) {
					level.setBlock(poste, estilo.cerca.defaultBlockState(), Block.UPDATE_CLIENTS);
					level.setBlock(poste.above(), estilo.cerca.defaultBlockState(), Block.UPDATE_CLIENTS);
					level.setBlock(poste.above(2), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false), Block.UPDATE_CLIENTS);
				}
			}
		}
	}
}
