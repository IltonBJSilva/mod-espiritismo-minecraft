package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Celular, jornal e ferramentas de trabalho: clicar no ar faz o que cada um sabe fazer. */
public class FerramentaItem extends Item {
	public FerramentaItem(Properties p) {
		super(p);
	}

	@Override
	public InteractionResult use(Level level, Player p, InteractionHand mao) {
		if (p instanceof ServerPlayer sp) {
			if (this == RegistroOficios.CELULAR.get())
				Celular.abrir(sp, "inicio");
			else if (this == RegistroOficios.JORNAL.get())
				Jornal.ler(sp);
			else if (this == RegistroOficios.CAMERA.get())
				Servicos.fotografar(sp);
			else if (this == RegistroOficios.CHAVE_TAXI.get())
				Taxi.trazer(sp);
			else
				Servicos.lembrar(sp);
		}
		return InteractionResult.SUCCESS;
	}
}
