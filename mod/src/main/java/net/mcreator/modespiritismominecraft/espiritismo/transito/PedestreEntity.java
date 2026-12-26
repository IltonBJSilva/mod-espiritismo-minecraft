package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Falante;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;

/**
 * Quem passa pela calçada: segue {@link Vias}, para e responde a quem fala com ele. Sem inteligência de mob, sem
 * colisão, sem dano e NUNCA salvo ({@link Gerente}).
 */
public class PedestreEntity extends Entity implements Falante {
	private static final EntityDataAccessor<String> VISUAL = SynchedEntityData.defineId(PedestreEntity.class, EntityDataSerializers.STRING);

	// ---------------------------------------------------------------- Servidor
	private Gerente gerente;
	private Percurso caminho;
	private double s, passo;
	/** Lugar na largura da calçada (blocos à direita da linha) e para onde está indo. */
	private double lado, ladoAlvo;
	private int pausa, espera, impedido;
	private boolean atravessa;
	private Pessoa pessoa;
	/** Tick em que volta a ter vontade de conversar. */
	private int calado = 60;
	/** Visita a um jogador: quem, por quê, até quando; {@code voltando} para a calçada depois. */
	private java.util.UUID visitado;
	private net.mcreator.modespiritismominecraft.espiritismo.convivio.Motivo motivo;
	private int prazo;
	private boolean chegou, voltando;

	// ---------------------------------------------------------------- Cliente
	private final InterpolationHandler interpolacao = new InterpolationHandler(this, 3);
	public final WalkAnimationState andar = new WalkAnimationState();

	public PedestreEntity(EntityType<? extends PedestreEntity> tipo, Level level) {
		super(tipo, level);
		noPhysics = true;
		setNoGravity(true);
	}

	void iniciar(Gerente g, Trecho t, Pessoa quem) {
		gerente = g;
		pessoa = quem;
		entityData.set(VISUAL, quem.visual());
		caminho = new Percurso(g.vias, t, true);
		passo = 0.85 + random.nextDouble() * 0.3;
		if (level() instanceof ServerLevel l) // com pressa, com sono, nas nuvens: o humor muda o passo
			passo *= net.mcreator.modespiritismominecraft.espiritismo.convivio.Humor.de(l, t.pontos()[0], quem).humor().passo;
		lado = ladoAlvo = random.nextDouble() * 1.8 - 0.9;
		aplicar(true);
		setOldPosAndRot();
	}

	private Vec3 lugar(double s, double lado) {
		Vec3 a = caminho.ponto(s - 0.4), d = caminho.ponto(s + 0.4).subtract(a);
		double n = Math.max(1e-4, d.horizontalDistance());
		return caminho.ponto(s).add(-d.z / n * lado, 0, d.x / n * lado);
	}

	private void aplicar(boolean jaVirado) {
		Vec3 p = lugar(s, lado), d = lugar(s + 0.6, lado).subtract(p);
		if (d.horizontalDistanceSqr() > 1e-4)
			virar(d, jaVirado ? 1F : 0.3F);
		setPos(p);
	}

	private void virar(Vec3 d, float quanto) {
		setYRot(Mth.rotLerp(quanto, getYRot(), (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG)));
	}

	public String visual() {
		return entityData.get(VISUAL);
	}

	public double percorrido() {
		return s;
	}

	@Override
	public void tick() {
		if (level().isClientSide()) {
			interpolacao.interpolate();
			float d = (float) Math.hypot(getX() - xo, getZ() - zo);
			andar.update(Math.min(1F, d * 4F), 0.4F, 1F);
			return;
		}
		ServerLevel level = (ServerLevel) level();
		if (caminho == null) {
			discard();
			return;
		}
		if (pausa > 0) {
			pausa--;
			return;
		}
		if (visitado != null || voltando) {
			visitar(level);
			return;
		}
		caminho.garantir(level, s + 6, random);
		if (caminho.acabou() && s > caminho.fim() - 0.3) {
			discard();
			return;
		}
		if (esperaCarro() || alguemNaFrente(level))
			return;
		if (tickCount > 100 && random.nextInt(1800) == 0) { // para um instante, olhando em volta
			pausa = 40 + random.nextInt(60);
			setYRot(getYRot() + random.nextInt(120) - 60);
			return;
		}
		lado += Mth.clamp(ladoAlvo - lado, -0.03, 0.03);
		s += caminho.trecho(s).velocidade() * passo;
		caminho.esquecer(s - 4);
		aplicar(false);
	}

	// ---------------------------------------------------------------- Iniciativa (ver cidade.Iniciativa)

	/** Vai em linha reta até o jogador, para falar com ele. */
	public void procurar(Player p, net.mcreator.modespiritismominecraft.espiritismo.convivio.Motivo m) {
		visitado = p.getUUID();
		motivo = m;
		prazo = tickCount + 420;
		chegou = voltando = false;
	}

	public boolean procurando() {
		return visitado != null;
	}

	private void visitar(ServerLevel level) {
		Vec3 alvo;
		if (voltando) {
			alvo = lugar(s, lado);
			if (Pessoas.plano(position(), alvo) < 0.2) {
				voltando = false;
				return;
			}
		} else {
			Player p = level.getPlayerByUUID(visitado);
			if (p == null || p.isSpectator() || tickCount > prazo || Pessoas.plano(position(), p.position()) > 48 || Math.abs(p.getY() - getY()) > 3) {
				visitado = null;
				voltando = true;
				return;
			}
			alvo = p.position();
			if (Pessoas.plano(position(), alvo) < 2.2) {
				virar(alvo.subtract(position()), 0.4F);
				if (!chegou) {
					chegou = true;
					prazo = tickCount + 260;
					Rodas.balao(this, motivo.chamado, 120, 2);
				}
				return;
			}
			if (!chegou && tickCount % 90 == 0)
				Rodas.balao(this, "Ei! Espera!", 50, 0);
		}
		Vec3 d = alvo.subtract(position()).multiply(1, 0, 1).normalize();
		// Olha a rua antes de pisar nela.
		if (gerente != null)
			for (CarroTransitoEntity c : gerente.carros)
				if (!c.isRemoved() && c.velocidade() > 0.1 && Pessoas.plano(c.position().add(c.rumo().scale(5)), position().add(d.scale(2.5))) < 4.5)
					return;
		virar(d, 0.3F);
		setPos(position().add(d.scale(0.15)));
	}

	@Override
	public net.mcreator.modespiritismominecraft.espiritismo.convivio.Motivo motivo(Player p) {
		if (visitado == null || !visitado.equals(p.getUUID()))
			return null;
		visitado = null;
		voltando = true;
		return motivo;
	}

	/** Na beira da faixa de pedestres: deixa passar quem já vem perto; depois de um tempo, atravessa (os carros param). */
	private boolean esperaCarro() {
		if (caminho.trecho(s).cruzamento()) {
			atravessa = true;
			return false;
		}
		double de = caminho.cruzamento(s, s + 0.6);
		if (de < 0) {
			atravessa = false;
			espera = 0;
			return false;
		}
		if (atravessa)
			return false;
		int sinal = gerente.vias.travessia((ServerLevel) level(), caminho.ponto(de), caminho.ponto(caminho.fimDoCruzamento(de)));
		if (sinal == Vias.FECHADO)
			return true;
		if (++espera > (sinal == Vias.ABERTO ? 40 : 160))
			return false;
		Vec3 meio = caminho.ponto((de + caminho.fimDoCruzamento(de)) / 2);
		for (CarroTransitoEntity c : gerente.carros)
			if (!c.isRemoved() && c.level() == level() && c.velocidade() > 0.06 && Pessoas.plano(c.position(), meio) < 5 + c.modelo().meioComprimento + c.velocidade() * 14)
				return true;
		atravessa = true;
		return false;
	}

	/** Desvia de quem está parado na calçada; se não der, espera um pouco e segue. */
	private boolean alguemNaFrente(ServerLevel level) {
		if (impedido > 50) { // já esperou: passa
			if (++impedido > 90)
				impedido = 0;
			return false;
		}
		Vec3 p = lugar(s + 0.9, lado);
		for (Player q : level.players())
			if (!q.isSpectator() && Math.abs(q.getY() - getY()) < 2 && Pessoas.plano(q.position(), p) < 0.75) {
				if (impedido++ == 0)
					ladoAlvo = lado > 0 ? -0.9 : 0.9;
				lado += Mth.clamp(ladoAlvo - lado, -0.04, 0.04);
				aplicar(false);
				return true;
			}
		impedido = 0;
		return false;
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 onde) {
		if (level().isClientSide())
			return InteractionResult.SUCCESS;
		if (hand != InteractionHand.MAIN_HAND || caminho == null)
			return InteractionResult.PASS;
		if (visitado == null && caminho.trecho(s).cruzamento()) // no meio da rua, responde andando
			Rodas.balao(this, "Agora não, estou atravessando!", 60, 0);
		else
			Conversas.abrir(player, this);
		return InteractionResult.SUCCESS_SERVER;
	}

	// ---------------------------------------------------------------- Conversa

	@Override
	public Pessoa pessoa() {
		return pessoa;
	}

	@Override
	public boolean livre() {
		return caminho != null && visitado == null && !voltando && pausa == 0 && tickCount > calado && !caminho.trecho(s).cruzamento();
	}

	@Override
	public void parar(Vec3 olhar, int ticks) {
		pausa = ticks;
		if (ticks > 0) {
			calado = tickCount + ticks + 600;
			virar(olhar.subtract(position()), 1F);
		}
	}

	// ================================================================ Corpo

	@Override
	public InterpolationHandler getInterpolation() {
		return interpolacao;
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(VISUAL, "");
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
