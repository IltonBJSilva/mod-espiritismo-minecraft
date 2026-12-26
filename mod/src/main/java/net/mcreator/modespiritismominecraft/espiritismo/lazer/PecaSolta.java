package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Entidade de cena: não se salva, não se machuca e some sozinha se a cena parar de cuidar dela. */
public abstract class PecaSolta extends Entity {
	protected int vida = 100;
	private final InterpolationHandler interpolacao = new InterpolationHandler(this, 3);

	protected PecaSolta(EntityType<?> tipo, Level l) {
		super(tipo, l);
	}

	/** A cena continua: fica por mais {@code ticks}. */
	public void manter(int ticks) {
		vida = ticks;
	}

	@Override
	public void tick() {
		if (level().isClientSide())
			interpolacao.interpolate();
		else if (--vida <= 0)
			discard();
	}

	@Override
	public InterpolationHandler getInterpolation() {
		return interpolacao;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	@Override
	public boolean canUsePortal(boolean ignorarPassageiros) {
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
