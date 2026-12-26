package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Poste fino: em pé, ou deitado como braço sobre a rua. */
public class PosteBlock extends RotatedPillarBlock {
	private static final VoxelShape Y = Block.box(6, 0, 6, 10, 16, 10), X = Block.box(0, 6.5, 6.5, 16, 9.5, 9.5), Z = Block.box(6.5, 6.5, 0, 9.5, 9.5, 16);

	public PosteBlock(Properties p) {
		super(p);
	}

	@Override
	protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
		return s.getValue(AXIS) == Direction.Axis.Y ? Y : s.getValue(AXIS) == Direction.Axis.X ? X : Z;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState s) {
		return true;
	}
}
