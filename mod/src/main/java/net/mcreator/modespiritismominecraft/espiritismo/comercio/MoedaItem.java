package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Dinheiro na mão: clicar guarda a pilha inteira na carteira. */
public class MoedaItem extends Item {
	public final int valor;

	public MoedaItem(Properties p, int valor) {
		super(p);
		this.valor = valor;
	}

	@Override
	public InteractionResult use(Level level, Player p, InteractionHand mao) {
		if (!level.isClientSide()) {
			ItemStack s = p.getItemInHand(mao);
			int v = valor * s.getCount();
			p.setItemInHand(mao, ItemStack.EMPTY);
			Carteira.guardar(p, v);
			Carteira.tocar(p, 1.2F);
			p.sendOverlayMessage(Component.literal("Você guardou " + Carteira.nome(v) + " na carteira.").withStyle(ChatFormatting.GOLD));
		}
		return InteractionResult.SUCCESS;
	}
}
