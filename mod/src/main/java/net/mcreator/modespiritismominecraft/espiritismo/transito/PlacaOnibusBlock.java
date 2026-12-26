package net.mcreator.modespiritismominecraft.espiritismo.transito;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;

import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;

/** Placa do ponto: clicar abre o quadro de horários. */
public class PlacaOnibusBlock extends BlocoOrientado {
	private static final String DICA = "Aqui não passa ônibus. Os pontos ficam nas cidades grandes.";

	public PlacaOnibusBlock(BlockBehaviour.Properties p) {
		super(p, Shapes.or(Block.box(6, 0, 6, 10, 24, 10), Block.box(2, 9, 5.6, 14, 24, 7.4)), DICA);
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(PlacaOnibusBlock::new);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
		if (l.isClientSide())
			return InteractionResult.SUCCESS;
		return p instanceof ServerPlayer sp && Onibus.abrir(sp, pos) ? InteractionResult.SUCCESS_SERVER : super.useWithoutItem(s, l, pos, p, hit);
	}
}
