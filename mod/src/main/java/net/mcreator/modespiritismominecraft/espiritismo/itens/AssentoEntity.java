package net.mcreator.modespiritismominecraft.espiritismo.itens;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Lugar de sentar (invisível, sem colisão). Some quando fica vazio ou quando o banco é quebrado. */
public class AssentoEntity extends Entity {
	public AssentoEntity(EntityType<?> tipo, Level level) {
		super(tipo, level);
		this.noPhysics = true;
	}

	@Override
	public void tick() {
		if (!level().isClientSide() && (!isVehicle() || !(level().getBlockState(blockPosition()).getBlock() instanceof AssentoBlock))) {
			ejectPassengers();
			discard();
		}
	}

	/** Levanta no chão livre à frente do banco; se não houver, dos lados; por último, em cima do assento. */
	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity quem) {
		BlockPos pos = blockPosition();
		BlockState estado = level().getBlockState(pos);
		if (estado.hasProperty(BlocoOrientado.FACING)) {
			Direction frente = estado.getValue(BlocoOrientado.FACING);
			for (Direction d : new Direction[]{frente, frente.getClockWise(), frente.getCounterClockWise(), frente.getOpposite()})
				for (int dy = 0; dy >= -1; dy--) {
					Vec3 livre = DismountHelper.findSafeDismountLocation(quem.getType(), level(), pos.relative(d).offset(0, dy, 0), true);
					if (livre != null)
						return livre;
				}
		}
		return new Vec3(getX(), pos.getY() + 1, getZ());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder dados) {
	}

	@Override
	protected void readAdditionalSaveData(ValueInput entrada) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput saida) {
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
		return false;
	}

	@Override
	public PushReaction getPistonPushReaction() {
		return PushReaction.IGNORE;
	}

	@Override
	public boolean isIgnoringBlockTriggers() {
		return true;
	}
}
