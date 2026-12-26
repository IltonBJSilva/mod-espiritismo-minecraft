package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Na porta do dono, tranca e destranca (ver {@link Moradia#usar}); no ar, abre a tela do imóvel. */
public class ChaveItem extends Item {
	public ChaveItem(Item.Properties p) {
		super(p);
	}

	@Override
	public InteractionResult use(Level l, Player p, InteractionHand m) {
		if (p instanceof ServerPlayer sp)
			Rede.lar(sp, 0, "", true);
		return InteractionResult.SUCCESS;
	}
}
