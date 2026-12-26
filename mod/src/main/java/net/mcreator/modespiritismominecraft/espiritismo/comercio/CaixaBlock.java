package net.mcreator.modespiritismominecraft.espiritismo.comercio;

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

/** Caixa registradora (abre a loja da placa mais próxima) ou caixa eletrônico (saldo, saque e câmbio). */
public class CaixaBlock extends BlocoOrientado {
	private final VoxelShape forma;
	private final boolean banco;

	public CaixaBlock(BlockBehaviour.Properties p, VoxelShape forma, boolean banco) {
		super(p, forma);
		this.forma = forma;
		this.banco = banco;
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(p -> new CaixaBlock(p, forma, banco));
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (player instanceof ServerPlayer sp) {
			Loja l = banco ? null : Comercio.lojaPerto(sp.level(), pos, 14);
			Comercio.abrir(sp, l == null ? Loja.BANCO : l, pos);
		}
		return InteractionResult.SUCCESS;
	}
}
