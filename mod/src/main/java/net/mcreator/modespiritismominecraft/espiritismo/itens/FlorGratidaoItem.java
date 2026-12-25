package net.mcreator.modespiritismominecraft.espiritismo.itens;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;

/**
 * Flor da gratidão: usar = uma prece de agradecimento. Pela prece podemos louvar, pedir e agradecer (LE, q. 659).
 * Conta como prece para a jarra de água ({@link Fluidificacao}); não dá moralidade (gratidão não é moeda).
 */
public class FlorGratidaoItem extends Item {
	public static final int RECARGA = 600;

	public FlorGratidaoItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel sl))
			return InteractionResult.SUCCESS;
		if (!Moralidade.pronto(player, "flor_gratidao", RECARGA)) {
			player.sendOverlayMessage(Component.literal("Você agradeceu há pouco. Guarde a flor para daqui a alguns instantes.").withStyle(ChatFormatting.GRAY));
			return InteractionResult.SUCCESS;
		}
		ItemStack flor = player.getItemInHand(hand);
		if (!player.isCreative())
			flor.shrink(1);
		boolean conta = Fluidificacao.registrarPrece(player);
		sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.4, player.getZ(), 6, 0.3, 0.3, 0.3, 0.01);
		player.sendSystemMessage(Component.literal("Você agradece em silêncio pelo dia e pelas pessoas que o ajudaram. Pela prece podemos louvar, pedir e agradecer "
				+ "(O Livro dos Espíritos, questão 659).").withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
		player.sendSystemMessage(Component.literal(conta ? "Por 2 minutos, uma jarra de água a até 8 blocos daqui pode dar água fluidificada."
				: "Para a sua prece ajudar a fluidificar a água da jarra, pratique antes o bem e a caridade (moralidade 50 ou mais).").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		return InteractionResult.SUCCESS;
	}
}
