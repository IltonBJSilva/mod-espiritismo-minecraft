package net.mcreator.modespiritismominecraft.espiritismo.pessoas;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;

/**
 * Morador da Terra com aparência humana (cidades, vilas do mod, Mansão do Caminho, quem passa fome). Por dentro usa a
 * rotina do {@link Villager} (casa, trabalho, sono, troca), por fora é uma pessoa: corpo, roupa, nome e sons próprios.
 * A skin depende do papel e do UUID, então a mesma pessoa tem sempre a mesma aparência.
 */
public class CidadaoEntity extends Villager {
	private static final EntityDataAccessor<String> VISUAL = SynchedEntityData.defineId(CidadaoEntity.class, EntityDataSerializers.STRING);
	private static final EntityDimensions CORPO = EntityDimensions.scalable(0.6F, 1.8F).withEyeHeight(1.62F);

	public CidadaoEntity(EntityType<? extends CidadaoEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b);
		b.define(VISUAL, "");
	}

	/** Nome da skin em textures/cidadaos; vazio até o primeiro tick no servidor. */
	public String visual() {
		return entityData.get(VISUAL);
	}

	/** Escolhe a aparência pelo papel e pelo nome atuais. */
	public void vestir() {
		entityData.set(VISUAL, Visuais.escolher(getData(RegistroMundo.PAPEL), hasCustomName() ? getCustomName().getString() : "", getUUID()));
	}

	@Override
	public void tick() {
		super.tick();
		if (!level().isClientSide() && visual().isEmpty())
			vestir();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("Visual", visual());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		entityData.set(VISUAL, input.getStringOr("Visual", ""));
	}

	@Override
	public EntityDimensions getDefaultDimensions(Pose pose) {
		return pose == Pose.SLEEPING ? SLEEPING_DIMENSIONS : isBaby() ? CORPO.scale(0.5F) : CORPO;
	}

	@Override
	protected Component getTypeName() {
		return Component.literal(Visuais.rotulo(getData(RegistroMundo.PAPEL)));
	}

	@Override
	public Villager getBreedOffspring(ServerLevel level, AgeableMob outro) {
		return RegistroPessoas.CIDADAO.get().create(level, EntitySpawnReason.BREEDING);
	}

	// ---------------------------------------------------------------- Sons: gente, não aldeão

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PLAYER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.PLAYER_DEATH;
	}

	@Override
	public SoundEvent getNotifyTradeSound() {
		return SoundEvents.EXPERIENCE_ORB_PICKUP;
	}

	@Override
	protected SoundEvent getTradeUpdatedSound(boolean valida) {
		return SoundEvents.ITEM_PICKUP;
	}

	@Override
	public void playCelebrateSound() {
	}
}
