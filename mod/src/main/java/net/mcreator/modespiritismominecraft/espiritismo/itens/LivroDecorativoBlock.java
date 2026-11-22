package net.mcreator.modespiritismominecraft.espiritismo.itens;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * Livro decorativo deitado (livro_1857). Além de FACING, tem {@code sobre_mesa}: quando o bloco de baixo tem o topo
 * um pouco abaixo do bloco cheio (ex.: a mesa mediúnica, tampo a 14/16), o modelo e a forma descem 2 px para o livro
 * encostar no tampo em vez de flutuar. Calculado ao colocar e quando o bloco de baixo muda.
 */
public class LivroDecorativoBlock extends BlocoOrientado {
	public static final BooleanProperty SOBRE_MESA = BooleanProperty.create("sobre_mesa");
	private final Map<Direction, VoxelShape> formasMesa;

	public LivroDecorativoBlock(BlockBehaviour.Properties properties, VoxelShape formaNorte, String dica) {
		super(properties, formaNorte, dica);
		this.formasMesa = Shapes.rotateHorizontal(formaNorte.move(0, -2.0 / 16, 0));
		registerDefaultState(defaultBlockState().setValue(SOBRE_MESA, false));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(p -> new LivroDecorativoBlock(p, Block.box(4, 0, 2.5, 12, 2, 13.5), null));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SOBRE_MESA);
	}

	/** Regra pura: o topo do apoio (0..1) pede o modelo rebaixado? Só para tampos entre 12/16 e 15/16. */
	public static boolean tampoRebaixado(double topo) {
		return topo >= 12.0 / 16 - 1e-6 && topo <= 15.0 / 16 + 1e-6;
	}

	static boolean sobreMesa(LevelReader level, BlockPos pos) {
		BlockPos baixo = pos.below();
		VoxelShape s = level.getBlockState(baixo).getCollisionShape(level, baixo);
		if (s.isEmpty())
			return false;
		// Topo do apoio SÓ embaixo do centro do livro (a mesa mediúnica tem uma jarra num canto, mais alta que o tampo).
		double topo = -1;
		for (var caixa : s.toAabbs())
			if (caixa.maxX > 6.0 / 16 && caixa.minX < 10.0 / 16 && caixa.maxZ > 6.0 / 16 && caixa.minZ < 10.0 / 16)
				topo = Math.max(topo, caixa.maxY);
		return tampoRebaixado(topo);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState s = super.getStateForPlacement(context);
		return s == null ? null : s.setValue(SOBRE_MESA, sobreMesa(context.getLevel(), context.getClickedPos()));
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos vizinho, BlockState estadoVizinho,
			RandomSource random) {
		if (dir == Direction.DOWN)
			state = state.setValue(SOBRE_MESA, sobreMesa(level, pos));
		return super.updateShape(state, level, ticks, pos, dir, vizinho, estadoVizinho, random);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(SOBRE_MESA) ? formasMesa.get(state.getValue(FACING)) : super.getShape(state, level, pos, context);
	}
}
