package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Lugar invisível para o jogador se sentar numa cadeira de cena. */
public class AssentoLazer extends PecaSolta {
	public AssentoLazer(EntityType<? extends AssentoLazer> t, Level l) {
		super(t, l);
		noPhysics = true;
		setNoGravity(true);
	}

	public static boolean sentar(ServerLevel l, Vec3 onde, float yaw, Player p) {
		if (p.isPassenger())
			return false;
		AssentoLazer a = new AssentoLazer(RegistroLazer.ASSENTO.get(), l);
		a.setPos(onde);
		a.setYRot(yaw);
		if (!l.addFreshEntity(a) || !p.startRiding(a, true, true)) {
			a.discard();
			return false;
		}
		p.setYRot(yaw);
		p.setYHeadRot(yaw);
		return true;
	}

	@Override
	public void tick() {
		if (!level().isClientSide())
			manter(getPassengers().isEmpty() ? 1 : 40);
		super.tick();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
		return new Vec3(0, 0.05, 0);
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity e) {
		return position().add(0, 0.3, 0);
	}
}
