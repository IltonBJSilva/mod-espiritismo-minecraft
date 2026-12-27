package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

/** Uma {@link Peca} na rua: cone, cavalete, máquina, passarela... Nunca é salva e some sozinha se ninguém cuidar dela. */
public class PecaRuaEntity extends Entity implements net.mcreator.modespiritismominecraft.espiritismo.convivio.Falante {
	private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(PecaRuaEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(PecaRuaEntity.class, EntityDataSerializers.INT);

	private int vida = 100;
	/** Quem fala através da peça (alguém preso no elevador). */
	net.mcreator.modespiritismominecraft.espiritismo.convivio.@Nullable Pessoa quem;
	/** Na tela: idade em que o estado mudou pela última vez. */
	public int mudou;
	private @Nullable Consumer<ServerPlayer> papel;

	public PecaRuaEntity(EntityType<? extends PecaRuaEntity> tipo, Level level) {
		super(tipo, level);
		noPhysics = true;
		setNoGravity(true);
	}

	/** Cria e põe no mundo; null se o lugar não está ativo. */
	@Nullable
	public static PecaRuaEntity criar(ServerLevel l, Peca peca, Vec3 onde, float yaw, int estado) {
		PecaRuaEntity e = new PecaRuaEntity(RegistroImprevistos.PECA.get(), l);
		e.entityData.set(TIPO, peca.ordinal());
		e.entityData.set(ESTADO, estado);
		e.setYRot(yaw);
		e.setPos(onde);
		e.setOldPosAndRot();
		return l.isPositionEntityTicking(e.blockPosition()) && l.addFreshEntity(e) ? e : null;
	}

	public Peca peca() {
		return Peca.values()[Mth.clamp(entityData.get(TIPO), 0, Peca.values().length - 1)];
	}

	/** O que a peça está fazendo: motor ligado, placa virada, porta aberta (depende da peça). */
	public int estado() {
		return entityData.get(ESTADO);
	}

	public void estado(int v) {
		entityData.set(ESTADO, v);
	}

	public PecaRuaEntity papel(Consumer<ServerPlayer> p) {
		papel = p;
		return this;
	}

	public void manter(int ticks) {
		vida = ticks;
	}

	@Override
	public void tick() {
		if (!level().isClientSide() && --vida <= 0)
			discard();
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 onde) {
		if (hand != InteractionHand.MAIN_HAND || papel == null && !level().isClientSide())
			return InteractionResult.PASS;
		if (player instanceof ServerPlayer sp)
			papel.accept(sp);
		return peca() == Peca.MARCA || !level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.PASS;
	}

	@Override
	public net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa pessoa() {
		return quem;
	}

	@Override
	public boolean livre() {
		return false;
	}

	@Override
	public void parar(Vec3 olhar, int ticks) {
	}

	// ================================================================ Corpo

	@Override
	protected AABB makeBoundingBox(Vec3 p) {
		Peca q = peca();
		boolean x = Math.abs(Mth.wrapDegrees(getYRot()) % 180) > 45 && Math.abs(Mth.wrapDegrees(getYRot()) % 180) < 135;
		double a = x ? q.comprimento : q.largura, b = x ? q.largura : q.comprimento;
		return new AABB(p.x - a, p.y, p.z - b, p.x + a, p.y + q.altura, p.z + b);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
		super.onSyncedDataUpdated(chave);
		if (ESTADO.equals(chave))
			mudou = tickCount;
		if (TIPO.equals(chave))
			setPos(position());
	}

	@Override
	public void recreateFromPacket(net.minecraft.network.protocol.game.ClientboundAddEntityPacket p) {
		super.recreateFromPacket(p);
		setPos(position()); // a caixa depende do giro
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity outro) {
		return peca().solida && !(outro instanceof net.mcreator.modespiritismominecraft.espiritismo.transito.CarroTransitoEntity);
	}

	@Override
	public boolean isPickable() {
		return !isRemoved() && peca() != Peca.PASSARELA && peca() != Peca.CESTO; // dá para clicar em quem está debaixo dela
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(TIPO, 0);
		b.define(ESTADO, 0);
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
