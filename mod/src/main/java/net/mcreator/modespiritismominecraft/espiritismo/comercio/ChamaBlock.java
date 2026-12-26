package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.espiritismo.transito.Bombeiros;

/** Fogo de cena: queima quem encosta (só jogadores), apaga com água ou extintor e some se o incêndio já acabou. */
public class ChamaBlock extends Block {
	private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 12, 15);

	public ChamaBlock(BlockBehaviour.Properties p) {
		super(p);
	}

	@Override
	protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
		return FORMA;
	}

	@Override
	protected void onPlace(BlockState s, Level l, BlockPos pos, BlockState antes, boolean pistao) {
		l.scheduleTick(pos, this, 40);
	}

	@Override
	protected void tick(BlockState s, ServerLevel l, BlockPos pos, RandomSource r) {
		if (Bombeiros.queima(l, pos))
			l.scheduleTick(pos, this, 40);
		else
			l.removeBlock(pos, false);
	}

	@Override
	protected void entityInside(BlockState s, Level l, BlockPos pos, Entity e, InsideBlockEffectApplier ef, boolean preciso) {
		if (e instanceof Player p && !l.isClientSide() && !p.isCreative() && p.getRemainingFireTicks() < 20)
			p.igniteForSeconds(2);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack mao, BlockState s, Level l, BlockPos pos, Player p, InteractionHand h, BlockHitResult hit) {
		if (!mao.is(Items.WATER_BUCKET) && !mao.is(Items.POTION))
			return super.useItemOn(mao, s, l, pos, p, h, hit);
		if (l instanceof ServerLevel sl) {
			apagar(sl, pos);
			Bombeiros.ajudou(p);
		}
		return InteractionResult.SUCCESS;
	}

	/** Apaga com vapor e chiado; false se não havia chama ali. */
	public static boolean apagar(ServerLevel l, BlockPos pos) {
		if (!l.getBlockState(pos).is(RegistroComercio.CHAMA))
			return false;
		l.removeBlock(pos, false);
		l.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.03);
		l.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.1F);
		return true;
	}

	@Override
	public void animateTick(BlockState s, Level l, BlockPos pos, RandomSource r) {
		l.addParticle(ParticleTypes.LARGE_SMOKE, pos.getX() + r.nextDouble(), pos.getY() + 0.9, pos.getZ() + r.nextDouble(), 0, 0.05, 0);
		if (r.nextInt(3) == 0)
			l.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0, 0.06, 0);
		if (r.nextInt(16) == 0)
			l.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1, r.nextFloat() * 0.7F + 0.3F, false);
	}
}
