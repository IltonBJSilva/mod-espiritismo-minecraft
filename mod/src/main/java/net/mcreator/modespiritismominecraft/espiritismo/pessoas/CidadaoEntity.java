package net.mcreator.modespiritismominecraft.espiritismo.pessoas;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Falante;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;

/**
 * Morador da Terra com aparência humana (cidades, vilas do mod, Mansão do Caminho, quem passa fome). Por dentro usa a
 * rotina do {@link Villager} (casa, trabalho, sono, troca), por fora é uma pessoa: corpo, roupa, nome e sons próprios.
 * A skin depende do papel e do UUID, então a mesma pessoa tem sempre a mesma aparência.
 */
public class CidadaoEntity extends Villager implements Falante {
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
		if (level().isClientSide())
			return;
		if (visual().isEmpty())
			vestir();
		if (parado > 0) {
			parado--;
			getNavigation().stop();
			getLookControl().setLookAt(olhar.x, olhar.y + 1.6, olhar.z, 30F, 30F);
		}
	}

	// ---------------------------------------------------------------- Conversa

	private int parado, calado = 100;
	private Vec3 olhar = Vec3.ZERO;
	private Pessoa pessoa;

	/** Nos prédios da cidade, o nome da placa é o posto ("Porteiro"); fora deles, é um nome dado pelo jogador. */
	private String funcao() {
		return hasCustomName() && getData(RegistroMundo.PAPEL).startsWith("cidade:") ? getCustomName().getString().toLowerCase(java.util.Locale.ROOT) : "";
	}

	@Override
	public Pessoa pessoa() {
		if (visual().isEmpty())
			return null;
		if (pessoa == null || !pessoa.visual().equals(visual()))
			pessoa = Pessoa.de(getUUID().getMostSignificantBits() ^ getUUID().getLeastSignificantBits(), visual()).naFuncao(funcao());
		return pessoa;
	}

	@Override
	public boolean livre() {
		return isAlive() && !isBaby() && !isSleeping() && !isTrading() && parado == 0 && tickCount > calado && !visual().isEmpty() && !Jornada.faminto(this);
	}

	@Override
	public void parar(Vec3 olhar, int ticks) {
		this.olhar = olhar;
		parado = ticks;
		if (ticks > 0)
			calado = tickCount + ticks + 900;
	}

	/** Agachado e de mãos vazias (ou com quem não vende nada), o clique abre uma conversa em vez da troca. */
	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (hand == InteractionHand.MAIN_HAND && !player.isSecondaryUseActive() && isAlive() && !isBaby() && !isSleeping() && !Jornada.faminto(this) && net.mcreator.modespiritismominecraft.espiritismo.comercio.Comercio.vendedor(this))
			if (!(player instanceof net.minecraft.server.level.ServerPlayer sp) || net.mcreator.modespiritismominecraft.espiritismo.comercio.Comercio.atender(sp, this))
				return InteractionResult.SUCCESS;
		if (!conversaCom(player, hand))
			return super.mobInteract(player, hand);
		if (!level().isClientSide())
			Conversas.abrir(player, this);
		return InteractionResult.SUCCESS;
	}

	private boolean conversaCom(Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty() || !isAlive() || isBaby() || isSleeping() || isTrading() || Jornada.faminto(this))
			return false;
		var oficio = getVillagerData().profession();
		return player.isSecondaryUseActive() || oficio.is(VillagerProfession.NONE) || oficio.is(VillagerProfession.NITWIT);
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
