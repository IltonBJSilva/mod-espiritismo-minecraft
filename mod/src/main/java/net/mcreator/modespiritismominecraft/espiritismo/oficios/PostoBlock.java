package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;

/** Barracas de atendimento, banca, placa de projeto e o que se cuida na rua: clicar resolve, com qualquer coisa na mão. */
public class PostoBlock extends BlocoOrientado {
	private final VoxelShape forma;

	public PostoBlock(Properties p, VoxelShape forma) {
		super(p, forma);
		this.forma = forma;
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(p -> new PostoBlock(p, forma));
	}

	@Override
	protected InteractionResult useItemOn(ItemStack s, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return hand == InteractionHand.MAIN_HAND ? useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (player instanceof ServerPlayer p) {
			if (state.is(RegistroOficios.PLACA_PROJETO))
				Projetos.abrir(p);
			else if (state.is(RegistroOficios.CANTEIRO_SECO) || state.is(RegistroOficios.LIXO) || state.is(RegistroOficios.MATERIAL))
				Servicos.cuidar(p, pos);
			else
				for (Posto t : Posto.values())
					if (state.is(t.bloco.get()))
						t.atender(p);
		}
		return InteractionResult.SUCCESS;
	}
}
