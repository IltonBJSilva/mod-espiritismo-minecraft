package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;

import java.util.function.BiConsumer;

/** Painel ou peça das estações; os que têm {@code uso} abrem uma tela ao clicar. */
public class BlocoViagem extends BlocoOrientado {
	private final VoxelShape forma;
	private final BiConsumer<ServerPlayer, BlockPos> uso;

	/** @param uso null = só enfeite */
	public BlocoViagem(BlockBehaviour.Properties p, VoxelShape formaNorte, BiConsumer<ServerPlayer, BlockPos> uso) {
		super(p, formaNorte);
		forma = formaNorte;
		this.uso = uso;
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(p -> new BlocoViagem(p, forma, uso));
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
		if (uso == null)
			return InteractionResult.PASS;
		if (p instanceof ServerPlayer sp)
			uso.accept(sp, pos);
		return InteractionResult.SUCCESS;
	}
}
