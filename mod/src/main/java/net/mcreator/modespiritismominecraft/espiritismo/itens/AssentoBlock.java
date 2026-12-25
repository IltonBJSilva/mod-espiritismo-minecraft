package net.mcreator.modespiritismominecraft.espiritismo.itens;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Banco ou cadeira: com a mão vazia, o jogador senta (e lê a dica); agachado, só lê a dica. Um lugar por bloco.
 */
public class AssentoBlock extends BlocoOrientado {
	private final VoxelShape forma;
	private final double altura;
	private final String texto;

	/** @param altura altura do assento em pixels (0 a 16). */
	public AssentoBlock(BlockBehaviour.Properties properties, VoxelShape formaNorte, double altura, String dica) {
		super(properties, formaNorte, dica);
		this.forma = formaNorte;
		this.altura = altura;
		this.texto = dica;
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(p -> new AssentoBlock(p, forma, altura, texto));
	}

	/** O lugar neste bloco já está ocupado? */
	public static boolean ocupado(Level level, BlockPos pos) {
		return !level.getEntitiesOfClass(AssentoEntity.class, new AABB(pos), AssentoEntity::isVehicle).isEmpty();
	}

	/** Senta o jogador. Devolve false se o lugar está ocupado, se não há espaço ou se ele já está montado em algo. */
	public boolean sentar(ServerLevel level, BlockPos pos, BlockState state, Player player) {
		BlockPos acima = pos.above();
		if (player.isPassenger() || ocupado(level, pos) || level.getBlockState(acima).isSuffocating(level, acima))
			return false;
		AssentoEntity assento = new AssentoEntity(RegistroMoveis.ASSENTO.get(), level);
		// Um pouco à frente do centro, para as costas encostarem no encosto.
		Vec3 frente = state.getValue(FACING).getUnitVec3().scale(0.06);
		assento.setPos(pos.getX() + 0.5 + frente.x, pos.getY() + altura / 16, pos.getZ() + 0.5 + frente.z);
		assento.setYRot(state.getValue(FACING).toYRot());
		if (!level.addFreshEntity(assento))
			return false;
		if (!player.startRiding(assento)) {
			assento.discard();
			return false;
		}
		return true;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		InteractionResult r = super.useWithoutItem(state, level, pos, player, hit); // mostra a dica
		if (r.consumesAction() && !player.isShiftKeyDown() && level instanceof ServerLevel sl)
			sentar(sl, pos, state, player);
		return r;
	}
}
