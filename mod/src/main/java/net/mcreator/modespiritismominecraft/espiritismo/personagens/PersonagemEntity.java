package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.npc.AtencaoRespeitosaGoal;

import javax.annotation.Nullable;

/**
 * Personagem literário no mundo. Um de cada por nível ({@link Aparecimento}), pacífico, invulnerável (só /kill e o vazio)
 * e preso a poucos blocos do seu lugar. O id sincronizado escolhe skin, nome e falas.
 */
public class PersonagemEntity extends PathfinderMob {
	private static final EntityDataAccessor<String> ID = SynchedEntityData.defineId(PersonagemEntity.class, EntityDataSerializers.STRING);
	public static final int RAIO_CASA = 6;

	public PersonagemEntity(EntityType<? extends PersonagemEntity> type, Level level) {
		super(type, level);
		this.xpReward = 0;
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ID, "");
	}

	public String personagemId() {
		return entityData.get(ID);
	}

	@Nullable
	public Personagem personagem() {
		return Personagens.get(personagemId());
	}

	public void definir(@Nullable Personagem p) {
		if (p == null)
			return;
		entityData.set(ID, p.id());
		setCustomName(Component.literal(p.nome()));
		setCustomNameVisible(true);
	}

	/** Coloca em {@code pos} e faz dali a sua casa. */
	void morarEm(BlockPos pos, float yRot) {
		snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yRot, 0);
		setHomeTo(pos, RAIO_CASA);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new AtencaoRespeitosaGoal(this, 3.5));
		goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 6F));
		goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.4, 0.01F));
		goalSelector.addGoal(4, new RandomLookAroundGoal(this));
	}

	@Override
	protected void doPush(Entity e) {
		if (!(e instanceof Player))
			super.doPush(e);
	}

	@Override
	public void tick() {
		super.tick();
		if (level() instanceof ServerLevel && tickCount > 1 && personagem() == null)
			discard(); // sem identidade (ex.: /summon sem dados, ou personagem retirado do catálogo)
	}

	@Override
	public boolean removeWhenFarAway(double distancia) {
		return false;
	}

	@Override
	protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
			return super.hurtServer(level, source, damage);
		if (source.getEntity() instanceof Player p && Moralidade.pronto(p, "npc_agredir", 40))
			Moralidade.alterar(p, -5, "Agrediu quem conversava em paz");
		return false;
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND)
			return InteractionResult.PASS;
		Personagem p = personagem();
		if (player instanceof ServerPlayer sp && p != null && Moralidade.pronto(sp, "personagem_conversar", 10)) {
			getNavigation().stop();
			getLookControl().setLookAt(player, 30F, 30F);
			if (player.getItemInHand(hand).is(RegistroPersonagens.PSICOSCOPIO.get()))
				ItensPersonagens.ficha(sp, p);
			else
				Conversa.conversar(sp, p);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("personagem", personagemId());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		definir(Personagens.get(input.getStringOr("personagem", "")));
	}

	public static AttributeSupplier.Builder atributos() {
		return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.MAX_HEALTH, 20).add(Attributes.STEP_HEIGHT, 1.0);
	}
}
