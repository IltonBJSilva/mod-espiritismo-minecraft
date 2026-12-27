package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ModeloCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.PedestreEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Rodagem;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Veiculo;

import org.jspecify.annotations.Nullable;

import java.util.List;

/** O ônibus que liga as cidades: chega à plataforma, espera a hora, leva até quatro jogadores e sai pela rua. Nunca é salvo. */
public class RodoviarioEntity extends Entity implements Veiculo {
	private static final EntityDataAccessor<Integer> GENTE = SynchedEntityData.defineId(RodoviarioEntity.class, EntityDataSerializers.INT);
	private static final int APARENCIA = ModeloCarro.RODOVIARIO.aparencia(0x2F5D73, false), JOGADORES = 4, DEPOIS_DO_ULTIMO = 140, PACIENCIA = 100;
	private static final double RAPIDO = 0.36;

	public enum Fase {
		CHEGANDO, PARADO, SAINDO, NA_ESTRADA
	}

	private Terminal terminal;
	private Fase fase = Fase.CHEGANDO;
	private double s, velocidade;
	private long partida;
	private int esperando, naEstrada;

	private final InterpolationHandler interpolacao = new InterpolationHandler(this, 3);
	private final Rodagem rodagem = new Rodagem();
	private String[] ocupantes;

	public RodoviarioEntity(EntityType<? extends RodoviarioEntity> tipo, Level level) {
		super(tipo, level);
		noPhysics = true;
		setNoGravity(true);
	}

	/** @param parado já na plataforma (é o ônibus de quem acaba de chegar) */
	void preparar(Terminal t, long partida, boolean parado) {
		terminal = t;
		this.partida = partida;
		entityData.set(GENTE, random.nextInt() | 1);
		if (parado) {
			fase = Fase.PARADO;
			s = t.chegada.length - 1;
		} else
			s = modelo().meioComprimento;
		aplicar();
		setOldPosAndRot();
	}

	public Fase fase() {
		return fase;
	}

	public Terminal terminal() {
		return terminal;
	}

	public long partida() {
		return partida;
	}

	/** Sai assim que puder. */
	void apressar() {
		partida = Math.min(partida, level().getGameTime() + 20);
	}

	// ================================================================ Percurso

	private Vec3[] trajeto() {
		return fase == Fase.CHEGANDO || fase == Fase.PARADO ? terminal.chegada : terminal.saida;
	}

	/** Ponto do trajeto a {@code d} blocos do começo; antes e depois das pontas, segue reto. */
	private Vec3 ponto(double d) {
		Vec3[] t = trajeto();
		if (fase == Fase.PARADO || fase == Fase.CHEGANDO) {
			if (d > t.length - 1)
				return emenda(terminal.saida, d - (t.length - 1));
		} else if (d < 0)
			return emenda(terminal.chegada, terminal.chegada.length - 1 + d);
		return emenda(t, d);
	}

	private static Vec3 emenda(Vec3[] t, double d) {
		int i = Mth.clamp((int) Math.floor(d), 0, t.length - 2);
		return t[i].add(t[i + 1].subtract(t[i]).scale(d - i));
	}

	private void aplicar() {
		Vec3 a = ponto(s + 2.5), b = ponto(s - 2.5), d = a.subtract(b);
		setPos(a.add(b).scale(0.5));
		setYRot((float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG));
	}

	/** Blocos livres à frente do para-choque, até {@code alcance}. */
	private double livre(ServerLevel l, double alcance) {
		double meio = modelo().meioComprimento;
		Vec3 p = ponto(s + meio), q = ponto(s + meio + alcance);
		double melhor = alcance;
		for (Entity e : l.getEntities(this, new AABB(p, q).inflate(6, 1.5, 6), e -> !e.isPassenger() && !e.isSpectator() && (e instanceof Veiculo || e instanceof LivingEntity || e instanceof PedestreEntity || e instanceof FiguraEntity f && !f.espirito()))) {
			double larga = modelo().meiaLargura + (e instanceof Veiculo v ? v.modelo().meiaLargura : e.getBbWidth() / 2) + 0.15;
			double atras = e instanceof Veiculo v ? Math.max(0, v.modelo().meioComprimento - 1) : 0;
			for (double d = 0.3; d < melhor + atras; d += 0.5) {
				Vec3 c = ponto(s + meio + d);
				if (Math.hypot(c.x - e.getX(), c.z - e.getZ()) < larga) {
					melhor = Math.max(0, d - atras - 0.5);
					break;
				}
			}
		}
		return melhor;
	}

	private void andar(ServerLevel l, double fim) {
		double falta = fim - s, livre = esperando > PACIENCIA ? 99 : livre(l, 5);
		double alvo = Math.min(RAPIDO, Math.min(0.03 + falta * 0.07, livre * 0.12));
		velocidade += Mth.clamp(alvo - velocidade, -0.05, 0.008);
		if (velocidade < 0.01 && livre < 1) {
			velocidade = 0;
			if (++esperando == 40)
				l.playSound(null, blockPosition(), net.mcreator.modespiritismominecraft.espiritismo.som.Sons.BUZINA.get(), SoundSource.NEUTRAL, 0.5F, 0.8F);
		} else if (esperando > 0 && livre < 99)
			esperando--;
		else if (esperando > PACIENCIA && ++esperando > PACIENCIA + 60)
			esperando = 0;
		s = Math.min(fim, s + Math.max(0, velocidade));
		aplicar();
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			interpolacao.interpolate();
			rodagem.atualizar(this, modelo().entreEixos(), modelo().raioRoda());
			return;
		}
		if (terminal == null) {
			discard();
			return;
		}
		ServerLevel l = (ServerLevel) level();
		long agora = l.getGameTime();
		for (Entity e : List.copyOf(getPassengers()))
			if (e instanceof ServerPlayer p) {
				if (fase != Fase.PARADO)
					p.setShiftKeyDown(false); // ninguém desce em movimento
				if (tickCount % 10 == 0)
					aviso(p, fase == Fase.PARADO ? "Partida em " + relogio(partida - agora) + " · Shift para descer" : "Saindo para " + Viagem.bilhete(p).nome());
			}
		switch (fase) {
			case CHEGANDO -> {
				double fim = terminal.chegada.length - 1;
				andar(l, fim);
				if (s >= fim - 0.05) {
					fase = Fase.PARADO;
					velocidade = 0;
					l.playSound(null, blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL, 0.4F, 1.4F);
				}
			}
			case PARADO -> {
				if (agora >= partida) {
					fase = Fase.SAINDO;
					s = 0;
					esperando = 0;
					l.playSound(null, blockPosition(), net.mcreator.modespiritismominecraft.espiritismo.som.Sons.CARRO_PARTIDA.get(), SoundSource.NEUTRAL, 0.7F, 0.7F);
				}
			}
			case SAINDO -> {
				double fim = terminal.saida.length - 1 - modelo().meioComprimento;
				andar(l, fim + 20); // não freia no fim: some na curva da estrada
				if (s >= fim) {
					s = fim;
					fase = Fase.NA_ESTRADA;
					for (Entity e : List.copyOf(getPassengers()))
						if (e instanceof ServerPlayer p)
							Viagem.pegarEstrada(p, terminal);
				}
			}
			case NA_ESTRADA -> { // quem ainda está a bordo já vê a paisagem; o destino está sendo preparado
				if (++naEstrada > 5 && getPassengers().isEmpty() || naEstrada > 1600)
					discard();
			}
		}
	}

	static String relogio(long ticks) {
		long s = Math.max(0, (ticks + 19) / 20);
		return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
	}

	static void aviso(ServerPlayer p, String t) {
		p.sendOverlayMessage(Component.literal(t).withStyle(ChatFormatting.AQUA));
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
		if (fase != Fase.PARADO)
			aviso(p, fase == Fase.CHEGANDO ? "Espere o ônibus parar na plataforma." : "Este já está de saída. Veja o próximo no painel.");
		else if (!Viagem.bilhete(p).vale())
			Viagem.abrirPainel(p, terminal);
		else if (Viagem.bilhete(p).rx() == terminal.cidade.rx() && Viagem.bilhete(p).rz() == terminal.cidade.rz())
			aviso(p, "A sua passagem é para esta mesma cidade. Troque no painel.");
		else if (!p.startRiding(this))
			aviso(p, "Este está cheio. O próximo já vem.");
		else {
			Viagem.embarcou(p, terminal);
			partida = Math.min(partida, level().getGameTime() + DEPOIS_DO_ULTIMO);
			if (partida < level().getGameTime() + 60)
				partida = level().getGameTime() + 60;
			return true;
		}
		return false;
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return e instanceof Player && getPassengers().size() < JOGADORES;
	}

	@Override
	protected void positionRider(Entity e, Entity.MoveFunction mover) {
		int i = getPassengers().indexOf(e);
		if (i < 0)
			return;
		Vec3 a = position().add(modelo().assento(i + 1, getYRot()));
		mover.accept(e, a.x, a.y - e.getVehicleAttachmentPoint(this).y, a.z);
		if (level().isClientSide()) { // o olhar acompanha a curva
			float d = Mth.wrapDegrees(getYRot() - yRotO);
			e.setYRot(e.getYRot() + d);
			e.setYHeadRot(e.getYHeadRot() + d);
		}
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity e) {
		return terminal == null ? super.getDismountLocationForPassenger(e) : Vec3.atBottomCenterOf(terminal.plataforma(e.getId()));
	}

	/** Quem sair do mundo a bordo volta em pé, na plataforma. */
	@Override
	public boolean hasExactlyOnePlayerPassenger() {
		return false;
	}

	// ================================================================ Aparência

	@Override
	public int aparencia() {
		return APARENCIA;
	}

	@Override
	public Rodagem rodagem() {
		return rodagem;
	}

	/** Motorista e alguns passageiros; os quatro primeiros bancos ficam para quem joga. */
	@Override
	public String[] ocupantes() {
		if (ocupantes == null) {
			RandomSource r = RandomSource.create(entityData.get(GENTE));
			ocupantes = new String[modelo().lugares()];
			for (int i = 0; i < ocupantes.length; i++)
				ocupantes[i] = i == 0 || i > JOGADORES && r.nextFloat() < 0.6F ? "morador_" + (r.nextBoolean() ? "f_" : "m_") + r.nextInt(8) : "";
		}
		return ocupantes;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
		super.onSyncedDataUpdated(chave);
		ocupantes = null;
	}

	@Override
	protected AABB makeBoundingBox(Vec3 p) {
		ModeloCarro m = ModeloCarro.RODOVIARIO;
		return new AABB(p.x - m.meiaLargura, p.y, p.z - m.meiaLargura, p.x + m.meiaLargura, p.y + m.altura - 0.03, p.z + m.meiaLargura);
	}

	@Override
	public InterpolationHandler getInterpolation() {
		return interpolacao;
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity outro) {
		return true;
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(GENTE, 0);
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
