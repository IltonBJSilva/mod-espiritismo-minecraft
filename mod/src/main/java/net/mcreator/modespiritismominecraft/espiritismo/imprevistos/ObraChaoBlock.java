package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;
import java.util.Map;

/** O chão de uma obra, visto só na tela (ver {@link Falsos}). Para andar é sempre um bloco cheio, como o asfalto que está lá. */
public class ObraChaoBlock extends Block {
	public enum Etapa implements StringRepresentable {
		QUEBRADO, VALA, CANO, BRITA, NOVO;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}

		boolean aberta() {
			return this == VALA || this == CANO || this == BRITA;
		}
	}

	public static final EnumProperty<Etapa> ETAPA = EnumProperty.create("etapa", Etapa.class);
	public static final EnumProperty<Direction.Axis> EIXO = BlockStateProperties.HORIZONTAL_AXIS;
	/** 0 água, 1 drenagem, 2 fibra. */
	public static final IntegerProperty MOTIVO = IntegerProperty.create("motivo", 0, 2);
	/** De que lados há parede de terra. */
	static final Map<Direction, BooleanProperty> PAREDES = Map.of(Direction.NORTH, BlockStateProperties.NORTH, Direction.EAST, BlockStateProperties.EAST, Direction.SOUTH, BlockStateProperties.SOUTH, Direction.WEST,
			BlockStateProperties.WEST);

	public ObraChaoBlock(Properties p) {
		super(p);
		BlockState s = defaultBlockState().setValue(ETAPA, Etapa.QUEBRADO).setValue(EIXO, Direction.Axis.X).setValue(MOTIVO, 0);
		for (BooleanProperty b : PAREDES.values())
			s = s.setValue(b, false);
		registerDefaultState(s);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		b.add(ETAPA, EIXO, MOTIVO, BlockStateProperties.NORTH, BlockStateProperties.EAST, BlockStateProperties.SOUTH, BlockStateProperties.WEST);
	}

	@Override
	protected VoxelShape getOcclusionShape(BlockState s) {
		return s.getValue(ETAPA).aberta() ? Shapes.empty() : Shapes.block();
	}

	@Override
	protected VoxelShape getVisualShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
		return Shapes.empty();
	}

	@Override
	protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) {
		return s.getValue(ETAPA).aberta() ? 0.75F : super.getShadeBrightness(s, l, p);
	}
}
