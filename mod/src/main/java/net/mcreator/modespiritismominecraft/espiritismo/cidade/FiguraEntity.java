package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.WalkAnimationState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Falante;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

/**
 * Alguém numa cena da cidade: ferido, equipe de socorro, paciente, convidado, Espírito amigo. Anda em linha reta até onde a cena
 * manda, nunca é salvo e some sozinho se a cena parar de cuidar dele. Um Espírito só é visto por quem o percebe.
 */
public class FiguraEntity extends Entity implements Falante {
	private static final EntityDataAccessor<String> VISUAL = SynchedEntityData.defineId(FiguraEntity.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(FiguraEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> ESPIRITO = SynchedEntityData.defineId(FiguraEntity.class, EntityDataSerializers.BOOLEAN);

	public enum Pose {
		EM_PE, SENTADA, DEITADA, NA_MACA, SO_MACA, AJOELHADA, FESTA, TRABALHANDO
	}

	private Pessoa pessoa;
	private @Nullable Vec3 destino;
	private double passo = 0.13;
	private int vida = 100;
	private @Nullable Consumer<ServerPlayer> papel;

	private final InterpolationHandler interpolacao = new InterpolationHandler(this, 3);
	public final WalkAnimationState andar = new WalkAnimationState();

	public FiguraEntity(EntityType<? extends FiguraEntity> tipo, Level level) {
		super(tipo, level);
		noPhysics = true;
		setNoGravity(true);
	}

	/** Cria e põe no mundo; null se o lugar não está ativo. */
	@Nullable
	public static FiguraEntity criar(ServerLevel l, Vec3 onde, float yaw, Pessoa quem, Pose pose, boolean espirito) {
		FiguraEntity f = new FiguraEntity(RegistroCidade.FIGURA.get(), l);
		f.pessoa = quem;
		f.entityData.set(VISUAL, quem.visual());
		f.entityData.set(ESPIRITO, espirito);
		f.pose(pose);
		f.setPos(onde);
		f.setYRot(yaw);
		f.setOldPosAndRot();
		return l.isPositionEntityTicking(f.blockPosition()) && l.addFreshEntity(f) ? f : null;
	}

	public FiguraEntity papel(Consumer<ServerPlayer> p) {
		papel = p;
		return this;
	}

	/** A cena continua: fica por mais {@code ticks}. */
	public void manter(int ticks) {
		vida = ticks;
	}

	public void ir(@Nullable Vec3 onde, double passo) {
		destino = onde;
		this.passo = passo;
	}

	public boolean parada() {
		return destino == null;
	}

	public void pose(Pose p) {
		entityData.set(POSE, p.ordinal());
	}

	public Pose pose() {
		return Pose.values()[Mth.clamp(entityData.get(POSE), 0, Pose.values().length - 1)];
	}

	public void olhar(Vec3 onde) {
		Vec3 d = onde.subtract(position());
		if (d.horizontalDistanceSqr() > 1e-4)
			setYRot((float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG));
	}

	public String visual() {
		return entityData.get(VISUAL);
	}

	public void visual(String v) {
		entityData.set(VISUAL, v);
	}

	public boolean espirito() {
		return entityData.get(ESPIRITO);
	}

	public void espirito(boolean v) {
		entityData.set(ESPIRITO, v);
	}

	@Override
	public void tick() {
		if (level().isClientSide()) {
			interpolacao.interpolate();
			andar.update(Math.min(1F, (float) Math.hypot(getX() - xo, getZ() - zo) * 4F), 0.4F, 1F);
			return;
		}
		if (--vida <= 0) {
			discard();
			return;
		}
		if (destino != null) {
			Vec3 d = destino.subtract(position());
			if (d.length() <= passo) {
				setPos(destino);
				destino = null;
			} else {
				olhar(destino);
				setPos(position().add(d.normalize().scale(passo)));
			}
		}
	}

	/** Nem os dados de um Espírito chegam ao computador de quem não o vê. */
	@Override
	public boolean broadcastToPlayer(ServerPlayer p) {
		return super.broadcastToPlayer(p) && Mediunidade.podeVer(p, this);
	}

	/** Flecha nenhuma para num Espírito: isso contaria a todos onde ele está. */
	@Override
	public boolean canBeHitByProjectile() {
		return !espirito() && super.canBeHitByProjectile();
	}

	public boolean temPapel() {
		return papel != null;
	}

	/** Começa a cena com esta pessoa, como se ela tivesse clicado (quem só ouve não tem onde clicar). */
	public void atender(ServerPlayer p) {
		if (papel != null)
			papel.accept(p);
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 onde) {
		if (hand != InteractionHand.MAIN_HAND || papel == null && !level().isClientSide() || !Mediunidade.percebe(player, this))
			return InteractionResult.PASS;
		if (player instanceof ServerPlayer sp)
			papel.accept(sp);
		return InteractionResult.SUCCESS;
	}

	// ---------------------------------------------------------------- Conversa

	@Override
	public Pessoa pessoa() {
		return pessoa;
	}

	/** Quem está numa cena não entra nas conversas de rua. */
	@Override
	public boolean livre() {
		return false;
	}

	@Override
	public void parar(Vec3 olhar, int ticks) {
		if (ticks > 0 && pose() == Pose.EM_PE && destino == null)
			olhar(olhar);
	}

	// ================================================================ Corpo

	@Override
	public InterpolationHandler getInterpolation() {
		return interpolacao;
	}

	@Override
	public boolean isPickable() {
		return !isRemoved() && (!level().isClientSide() || Mediunidade.PERCEBIDO_LOCALMENTE.test(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(VISUAL, "");
		b.define(POSE, 0);
		b.define(ESPIRITO, false);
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
