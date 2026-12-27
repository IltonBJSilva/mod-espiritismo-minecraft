package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * O trem do metrô, com dois carros. Chega, abre as portas, espera e entra no túnel; se leva alguém, fica rodando no escuro até a
 * estação seguinte estar pronta e reaparece nela com os mesmos passageiros. Nunca é salvo.
 */
public class TremEntity extends Entity {
	private static final EntityDataAccessor<Integer> FASE = SynchedEntityData.defineId(TremEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> GENTE = SynchedEntityData.defineId(TremEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> VERTICAL = SynchedEntityData.defineId(TremEntity.class, EntityDataSerializers.BOOLEAN);
	/** Meio da estação, para o desenho saber onde começa o túnel. */
	private static final EntityDataAccessor<BlockPos> MEIO = SynchedEntityData.defineId(TremEntity.class, EntityDataSerializers.BLOCK_POS);

	public static final int TARIFA = 3, LUGARES = 8;
	/** Distância do meio da estação em que o trem já está inteiro no túnel. */
	static final double LONGE = 40;
	/** Portas ao longo do trem, a partir do meio. */
	static final double[] PORTAS = {-7.4, -2.6, 2.6, 7.4};
	/** Quanto leva para vir do túnel até parar. */
	static final int CHEGADA = 120;
	private static final int PARADO = 220, TUNEL = 180, DESISTE = 900;
	private static final double RAPIDO = 0.75;

	public enum Fase {
		CHEGANDO, PARADO, SAINDO, TUNEL
	}

	private Estacao est;
	private @Nullable Estacao alvo;
	private final Set<Integer> semJeito = new HashSet<>();
	/** Posição ao longo da estação, a partir do meio. */
	private double d, velocidade;
	private int tempo;

	// Cliente
	private final InterpolationHandler interpolacao = new InterpolationHandler(this, 3);
	private float porta, portaAntes, rolagem, rolagemAntes;
	private String[] ocupantes;

	public TremEntity(EntityType<? extends TremEntity> tipo, Level level) {
		super(tipo, level);
		noPhysics = true;
		setNoGravity(true);
	}

	void preparar(Estacao e, double d) {
		entityData.set(GENTE, random.nextInt() | 1);
		entrar(e, d);
		setOldPosAndRot();
	}

	private void entrar(Estacao e, double d) {
		est = e;
		this.d = d;
		velocidade = RAPIDO;
		tempo = 0;
		entityData.set(VERTICAL, e.vertical);
		entityData.set(MEIO, BlockPos.containing(e.parada()));
		fase(Fase.CHEGANDO);
		setYRot(e.rumo().toYRot());
		setPos(lugar());
	}

	private Vec3 lugar() {
		return est.ponto(Estacao.MEIO + d, Estacao.TRILHO, -0.5);
	}

	public Fase fase() {
		return Fase.values()[Mth.clamp(entityData.get(FASE), 0, 3)];
	}

	private void fase(Fase f) {
		entityData.set(FASE, f.ordinal());
		tempo = 0;
	}

	public boolean parado() {
		return fase() == Fase.PARADO;
	}

	public Estacao estacao() {
		return est;
	}

	public boolean vertical() {
		return entityData.get(VERTICAL);
	}

	/** Para onde o trem anda. */
	public Direction rumo() {
		return vertical() ? Direction.SOUTH : Direction.EAST;
	}

	/** Onde o trem está em relação ao meio da estação (também no cliente). */
	public double aoLongo(Vec3 p) {
		BlockPos m = entityData.get(MEIO);
		return vertical() ? p.z - m.getZ() - 0.5 : p.x - m.getX() - 0.5;
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			interpolacao.interpolate();
			portaAntes = porta;
			porta = Mth.clamp(porta + (parado() && tickCount > 2 ? 0.07F : -0.09F), 0F, 1F);
			rolagemAntes = rolagem;
			rolagem += (float) RAPIDO;
			return;
		}
		if (est == null) {
			discard();
			return;
		}
		ServerLevel l = (ServerLevel) level();
		tempo++;
		boolean leva = countPlayerPassengers() > 0;
		for (Entity e : List.copyOf(getPassengers()))
			if (e instanceof ServerPlayer p) {
				if (!parado())
					p.setShiftKeyDown(false); // ninguém desce em movimento
				if (tickCount % 10 == 0)
					RodoviarioEntity.aviso(p, parado() ? "Estação " + est.nome + " · Shift para descer" : fase() == Fase.CHEGANDO ? "Chegando: " + est.nome : "Próxima estação: " + seguinte(l).nome);
			}
		switch (fase()) {
			case CHEGANDO -> {
				velocidade = Math.min(RAPIDO, 0.02 - d * 0.045);
				d = Math.min(0, d + velocidade);
				setPos(lugar());
				if (d > -0.02) {
					d = 0;
					fase(Fase.PARADO);
					entityData.set(GENTE, random.nextInt() | 1);
					l.playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.8F, 1.2F);
					l.playSound(null, blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL, 0.3F, 1.5F);
					Metro.portas(l, this);
				}
			}
			case PARADO -> {
				if (tempo == PARADO - 40)
					l.playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.8F, 0.9F);
				if (tempo >= PARADO) {
					velocidade = 0;
					alvo = null;
					semJeito.clear();
					fase(Fase.SAINDO);
				}
			}
			case SAINDO -> {
				if (tempo < 14) // as portas fecham antes
					return;
				velocidade = Math.min(RAPIDO, velocidade + 0.012);
				d += velocidade;
				setPos(lugar());
				if (d >= LONGE)
					fase(Fase.TUNEL);
			}
			case TUNEL -> {
				if (!leva) {
					if (tempo > 4)
						discard();
					return;
				}
				Estacao s = seguinte(l);
				if (s == est) { // nenhuma outra estação disponível: a linha dá a volta e para na mesma
					if (tempo > TUNEL)
						surgir(l, est);
				} else if (Metro.preparar(l, s, tempo) && tempo > TUNEL)
					surgir(l, s);
				else if (Metro.viva(l, s).semLugar() || Metro.viva(l, s).est() != s)
					alvo = null; // aquele lugar não serviu: a estação mudou de quarteirão ou não existe
				else if (tempo % DESISTE == 0) {
					semJeito.add(s.indice);
					alvo = null;
				}
			}
		}
		if (tickCount % 40 == 0 && fase() != Fase.PARADO)
			l.playSound(null, blockPosition(), SoundEvents.MINECART_RIDING, SoundSource.NEUTRAL, 0.25F, 0.7F);
	}

	private Estacao seguinte(ServerLevel l) {
		if (alvo == null)
			alvo = Metro.proxima(l, est, semJeito);
		return alvo;
	}

	/** Sai do túnel em outra estação, com quem está a bordo. */
	private void surgir(ServerLevel l, Estacao e) {
		Metro.Viva antes = Metro.viva(l, est);
		if (antes.trem == this)
			antes.trem = null;
		Vec3 p = e.ponto(Estacao.MEIO - LONGE, Estacao.TRILHO, -0.5);
		for (Entity x : getPassengers())
			if (x instanceof ServerPlayer j)
				Viagem.bilhete(j, Viagem.bilhete(j).voltando(e.plataforma(j.getId())));
		for (TamableAnimal a : l.getEntitiesOfClass(TamableAnimal.class, new AABB(est.plataforma(4)).inflate(32, 14, 32), a -> !a.isOrderedToSit() && !a.isPassenger() && a.getOwner() instanceof Player j && j.getVehicle() == this)) {
			Vec3 b = e.plataforma(a.getId()).getBottomCenter(); // os bichos de quem viaja vão no mesmo trem
			a.getNavigation().stop();
			a.teleportTo(l, b.x, b.y, b.z, Set.of(), a.getYRot(), 0F, false);
		}
		float giro = e.rumo().toYRot() - rumo().toYRot();
		entityData.set(VERTICAL, e.vertical);
		teleportTo(l, p.x, p.y, p.z, Set.of(), e.rumo().toYRot(), 0F, false);
		if (giro != 0)
			for (Entity x : getPassengers())
				if (x instanceof ServerPlayer j)
					j.forceSetRotation(j.getYRot() + giro, false, j.getXRot(), false);
		alvo = null;
		entrar(e, -LONGE);
		Metro.viva(l, e).trem = this;
	}

	// ================================================================ Passageiros

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 onde) {
		if (hand != InteractionHand.MAIN_HAND || player.getVehicle() == this)
			return InteractionResult.PASS;
		if (player instanceof ServerPlayer p)
			embarcar(p);
		return InteractionResult.SUCCESS;
	}

	boolean embarcar(ServerPlayer p) {
		if (!parado() || tempo > PARADO - 8) {
			RodoviarioEntity.aviso(p, "Espere o trem parar e abrir as portas.");
			return false;
		}
		if (Viagem.viajando(p) || !p.startRiding(this)) {
			RodoviarioEntity.aviso(p, "Este trem está cheio. O próximo já vem.");
			return false;
		}
		Viagem.bilhete(p, Viagem.bilhete(p).voltando(est.plataforma(p.getId())));
		p.forceSetRotation(rumo().toYRot() - (float) (Math.signum(assento(getPassengers().indexOf(p))[0]) * 90), false, 4F, false); // de frente para a janela do outro lado
		RodoviarioEntity.aviso(p, Carteira.pagar(p, TARIFA) ? "Passagem: " + Carteira.nome(TARIFA) : "Gratuidade: boa viagem!");
		return true;
	}

	@Override
	protected void removePassenger(Entity e) {
		super.removePassenger(e);
		if (e instanceof ServerPlayer p && !p.isRemoved())
			Viagem.bilhete(p, Viagem.bilhete(p).voltando(null));
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return e instanceof Player && getPassengers().size() < LUGARES;
	}

	/** Bancos ao longo das paredes: posição no trem (para o lado, para a frente), em blocos. Os oito primeiros são de quem joga. */
	public static double[] assento(int i) {
		int carro = i % 2 == 0 ? 1 : -1, lado = i / 2 % 2 == 0 ? 1 : -1;
		double[] z = {1.1, -1.1, 0};
		return new double[]{lado * 0.97, carro * (5 + z[i / 4 % 3])};
	}

	@Override
	protected void positionRider(Entity e, Entity.MoveFunction mover) {
		int i = getPassengers().indexOf(e);
		if (i < 0)
			return;
		double[] a = assento(i);
		Vec3 f = rumo().getUnitVec3(), r = rumo().getClockWise().getUnitVec3(), p = position().add(f.scale(a[1])).add(r.scale(a[0]));
		mover.accept(e, p.x, p.y + 0.86 - e.getVehicleAttachmentPoint(this).y, p.z);
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity e) {
		return est == null ? super.getDismountLocationForPassenger(e) : est.plataforma(e.getId()).getBottomCenter();
	}

	/** Quem sair do mundo a bordo volta em pé, na plataforma. */
	@Override
	public boolean hasExactlyOnePlayerPassenger() {
		return false;
	}

	// ================================================================ Aparência

	/** 0 = fechadas, 1 = abertas. */
	public float portas(float parcial) {
		return Mth.lerp(parcial, portaAntes, porta);
	}

	/** Quanto as luzes do túnel já correram, em blocos. */
	public float rolagem(float parcial) {
		return Mth.lerp(parcial, rolagemAntes, rolagem);
	}

	/** Moradores nos assentos 8 a 11 e, nos outros, só onde nenhum jogador senta. */
	public String[] ocupantes() {
		if (ocupantes == null) {
			RandomSource r = RandomSource.create(entityData.get(GENTE));
			ocupantes = new String[12];
			for (int i = 0; i < 12; i++)
				ocupantes[i] = r.nextFloat() < (i < LUGARES ? 0.35F : 0.7F) ? "morador_" + (r.nextBoolean() ? "f_" : "m_") + r.nextInt(8) : "";
		}
		return ocupantes;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
		super.onSyncedDataUpdated(chave);
		if (GENTE.equals(chave))
			ocupantes = null;
		if (VERTICAL.equals(chave))
			setPos(position());
	}

	@Override
	protected AABB makeBoundingBox(Vec3 p) {
		boolean v = entityData.get(VERTICAL);
		double x = v ? 1.31 : 10, z = v ? 10 : 1.31;
		return new AABB(p.x - x, p.y, p.z - z, p.x + x, p.y + 2.85, p.z + z);
	}

	@Override
	public InterpolationHandler getInterpolation() {
		return interpolacao;
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity outro) {
		return fase() != Fase.TUNEL;
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(FASE, 0);
		b.define(GENTE, 0);
		b.define(VERTICAL, false);
		b.define(MEIO, BlockPos.ZERO);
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
