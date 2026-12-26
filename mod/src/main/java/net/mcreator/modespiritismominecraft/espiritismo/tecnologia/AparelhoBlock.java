package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;

/** Um aparelho de Nosso Lar: o clique abre a tela dele. */
public class AparelhoBlock extends BlocoOrientado implements EntityBlock {
	public final Aparelho tipo;

	public AparelhoBlock(BlockBehaviour.Properties p, Aparelho tipo) {
		super(p, tipo.forma);
		this.tipo = tipo;
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(p -> new AparelhoBlock(p, tipo));
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AparelhoEntity(pos, state);
	}

	@Override
	protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int a, int b) {
		BlockEntity e = level.getBlockEntity(pos);
		return e != null && e.triggerEvent(a, b);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (player instanceof ServerPlayer p)
			Tecnologia.abrir(p, pos);
		return InteractionResult.SUCCESS;
	}

	/** Onde fica quem usa o aparelho. */
	public static BlockPos diante(BlockPos pos, Direction frente) {
		return pos.relative(frente);
	}

	@Override
	protected boolean isPathfindable(BlockState state, net.minecraft.world.level.pathfinder.PathComputationType type) {
		return false;
	}

	/** Acende por alguns segundos para quem está por perto. */
	public static void acender(Level level, BlockPos pos, int segundos) {
		level.blockEvent(pos, level.getBlockState(pos).getBlock(), AparelhoEntity.USO, Math.min(255, segundos));
	}

	public static BlockState estado(Aparelho a, Direction frente) {
		return RegistroTecnologia.bloco(a).defaultBlockState().setValue(FACING, frente);
	}

	@org.jspecify.annotations.Nullable
	public static Aparelho em(BlockGetter level, BlockPos pos) {
		return level.getBlockState(pos).getBlock() instanceof AparelhoBlock b ? b.tipo : null;
	}
}
