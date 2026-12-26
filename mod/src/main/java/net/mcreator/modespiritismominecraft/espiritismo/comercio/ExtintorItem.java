package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.transito.Bombeiros;

/** Jato de pó enquanto se segura o clique: apaga chamas a até 6 blocos, uma de cada vez. */
public class ExtintorItem extends Item {
	public ExtintorItem(Properties p) {
		super(p);
	}

	@Override
	public InteractionResult use(Level level, Player p, InteractionHand mao) {
		p.startUsingItem(mao);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(ItemStack s, LivingEntity e) {
		return 72000;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack s) {
		return ItemUseAnimation.NONE;
	}

	@Override
	public void onUseTick(Level level, LivingEntity e, ItemStack s, int resta) {
		if (!(level instanceof ServerLevel l))
			return;
		Vec3 olho = e.getEyePosition(), d = e.getLookAngle(), bico = olho.add(d.scale(0.7)).add(0, -0.3, 0);
		for (int i = 0; i < 4; i++)
			l.sendParticles(ParticleTypes.CLOUD, bico.x, bico.y, bico.z, 0, d.x + l.getRandom().nextGaussian() * 0.06, d.y + l.getRandom().nextGaussian() * 0.06, d.z + l.getRandom().nextGaussian() * 0.06, 0.55);
		if (resta % 6 == 0)
			l.playSound(null, e.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.35F, 1.5F);
		if (resta % 5 == 0)
			s.hurtAndBreak(1, e, e.getUsedItemHand());
		if (resta % 8 != 0)
			return;
		for (double k = 1; k <= 6; k += 0.5)
			for (BlockPos b : BlockPos.betweenClosed(BlockPos.containing(olho.add(d.scale(k))).offset(-1, -1, -1), BlockPos.containing(olho.add(d.scale(k))).offset(1, 1, 1))) {
				boolean comum = l.getBlockState(b).getBlock() instanceof BaseFireBlock;
				if (comum)
					l.removeBlock(b, false);
				if (comum || ChamaBlock.apagar(l, b)) {
					if (e instanceof Player p)
						Bombeiros.ajudou(p);
					return;
				}
			}
	}
}
