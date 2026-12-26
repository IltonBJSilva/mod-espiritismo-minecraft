package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Itens de brincar e de fotografar. */
final class ItensLazer {
	private ItensLazer() {
	}

	static final class Bola extends Item {
		Bola(Properties p) {
			super(p);
		}

		@Override
		public InteractionResult use(Level l, Player p, InteractionHand mao) {
			if (l instanceof ServerLevel s) {
				if (BolaEntity.criar(s, p.position().add(p.getLookAngle().horizontal().normalize().scale(0.9)).add(0, 0.5, 0), false) == null)
					return InteractionResult.FAIL;
				p.getItemInHand(mao).consume(1, p);
			}
			return InteractionResult.SUCCESS;
		}
	}

	static final class Camera extends Item {
		Camera(Properties p) {
			super(p);
		}

		@Override
		public InteractionResult use(Level l, Player p, InteractionHand mao) {
			if (l.isClientSide())
				Cliente.abrir();
			return InteractionResult.CONSUME;
		}

		private static final class Cliente {
			static void abrir() {
				net.mcreator.modespiritismominecraft.espiritismo.lazer.client.TelaFoto.abrir();
			}
		}
	}
}
