package net.mcreator.modespiritismominecraft.espiritismo.itens;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Filtro de barro brasileiro: garrafa vazia → garrafa com água COMUM (a fluidificada é só na jarra, com prece). */
public class FiltroBarroBlock extends BlocoOrientado {
	private static final String DICA = "Filtro de barro: a água passa pela vela e fica limpa e fresca. Clique com uma garrafa vazia para enchê-la com água comum. "
			+ "Para água fluidificada, use a jarra de água, com uma prece sincera ou um passista por perto.";
	private final VoxelShape forma;

	public FiltroBarroBlock(BlockBehaviour.Properties properties, VoxelShape formaNorte) {
		super(properties, formaNorte, DICA);
		this.forma = formaNorte;
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(p -> new FiltroBarroBlock(p, forma));
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(Items.GLASS_BOTTLE))
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		if (!level.isClientSide()) {
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
			level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}
}
