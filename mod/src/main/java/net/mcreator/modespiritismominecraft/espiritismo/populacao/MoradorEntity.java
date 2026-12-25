package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;

import javax.annotation.Nullable;

/**
 * Morador / personagem de Nosso Lar (e Amélie Boudet). O comportamento vem do {@link Perfil} (id sincronizado com o
 * cliente para a skin). Pacífico e protegido: não é ferido por jogadores (só /kill e o vazio).
 * <ul>
 * <li><b>Genéricos do povoamento</b> ({@link #temporario()}): não são salvos no disco e somem quando não há jogador perto —
 * o povoamento os recria por proximidade, então nunca duplicam ao recarregar.</li>
 * <li><b>Nomeados</b>: persistentes, um de cada por nível (ver {@link Povoamento#aoEntrarNoNivel}).</li>
 * </ul>
 */
public class MoradorEntity extends PathfinderMob {
	private static final EntityDataAccessor<String> PERFIL = SynchedEntityData.defineId(MoradorEntity.class, EntityDataSerializers.STRING);

	private static final EntityDataAccessor<Byte> POSTURA = SynchedEntityData.defineId(MoradorEntity.class, EntityDataSerializers.BYTE);

	/** Distância (blocos) sem jogador por perto a partir da qual um genérico temporário some. */
	public static final int RAIO_DESPAWN = 80;

	private final String perfilPadrao;
	/** Zona de origem (genéricos do povoamento): onde trabalham durante o dia. */
	private String zona = "";
	private boolean temporario;
	/** Índice da última fala casual (para não repetir). Não salvo. */
	int ultimaFala = -1;
	/** Morador registrado (servidor), guardado para não procurar a cada tick. */
	@Nullable
	private Cidadao cidadao;
	private String cidadaoDe = "";
	private RotinaCidadaoGoal rotina;
	private boolean longe;
	/** Aceno em curso: até este tick a postura é ACENO. */
	private int acenoAte;
	/** Para por poucos segundos diante de quem o olha e segue o seu caminho; conversando, fica até meio minuto. */
	private int atencaoAte, atencaoDepois, conversaAte;

	public MoradorEntity(EntityType<? extends MoradorEntity> type, Level level, String perfilPadrao) {
		super(type, level);
		this.perfilPadrao = perfilPadrao;
		this.xpReward = 0;
		setPersistenceRequired();
		getNavigation().setCanOpenDoors(true);
		setPathfindingMalus(PathType.WATER, -1F);
		setPathfindingMalus(PathType.WATER_BORDER, 12F);
		if (!perfilPadrao.isEmpty())
			definirPerfil(Perfis.get(perfilPadrao));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(PERFIL, "");
		builder.define(POSTURA, (byte) 0);
	}

	// ---------------------------------------------------------------- Perfil

	public String perfilId() {
		return entityData.get(PERFIL);
	}

	@Nullable
	public Perfil perfil() {
		return Perfis.get(perfilId());
	}

	public boolean nomeado() {
		Perfil p = perfil();
		return p != null && p.nomeado();
	}

	public void definirPerfil(@Nullable Perfil p) {
		if (p == null)
			return;
		entityData.set(PERFIL, p.id());
		setCustomName(Component.literal(p.nome()));
		setCustomNameVisible(p.nomeado());
	}

	// ---------------------------------------------------------------- Morador registrado

	/** A pessoa do {@link Censo}, ou null para personagens nomeados. No cliente só os gerados são resolvidos. */
	@Nullable
	public Cidadao cidadao() {
		String id = perfilId();
		if (!id.equals(cidadaoDe)) {
			cidadaoDe = id;
			cidadao = Censo.porPerfil(id);
			if (cidadao == null && level() instanceof ServerLevel sl) {
				int i = Censo.indiceConhecido(id);
				cidadao = i < 0 ? null : Censo.de(sl).get(i);
			}
		}
		return cidadao;
	}

	/** Índice no censo, ou -1. */
	public int indice() {
		Cidadao c = cidadao();
		return c == null ? -1 : c.indice;
	}

	/** Rotina do morador registrado (só no servidor). */
	@Nullable
	public RotinaCidadaoGoal rotina() {
		return cidadao() == null ? null : rotina;
	}

	public Postura postura() {
		return Postura.de(entityData.get(POSTURA));
	}

	void definirPostura(Postura p) {
		if (tickCount < acenoAte && !p.sentado())
			p = Postura.ACENO;
		entityData.set(POSTURA, (byte) p.ordinal());
	}

	public boolean sentado() {
		return postura().sentado();
	}

	/** Sem jogador por perto: economiza IA. */
	public boolean longe() {
		return longe;
	}

	/** Cumprimenta quem passa: aceno e, com intervalo, uma saudação na barra de ação. */
	private void cumprimentar(ServerLevel sl, Player p) {
		if (sentado() || tickCount < acenoAte + 1200 && acenoAte > 0)
			return;
		if (p.isSpectator() || !hasLineOfSight(p) || p.getLookAngle().dot(position().subtract(p.position()).normalize()) < 0.5)
			return;
		acenoAte = tickCount + 40;
		getLookControl().setLookAt(p, 30F, 30F);
		definirPostura(Postura.ACENO);
		RotinaCidadaoGoal.avisar(p, 700, cidadao().primeiro() + " acena: \"" + Falas.aceno(cidadao(), Locais.relogio(sl)) + "\"");
	}

	public String zona() {
		return zona;
	}

	public void definirZona(String zona) {
		this.zona = zona == null ? "" : zona;
	}

	public boolean temporario() {
		return temporario;
	}

	public void marcarTemporario() {
		this.temporario = true;
	}

	// ---------------------------------------------------------------- IA

	@Override
	protected void doPush(net.minecraft.world.entity.Entity e) {
		if (!(e instanceof Player))
			super.doPush(e);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new net.mcreator.modespiritismominecraft.espiritismo.npc.AtencaoRespeitosaGoal(this, 3.5) {
			/** O morador registrado só para quando o jogador olha para ele de perto: senão a cidade congelaria à passagem dele. */
			@Override
			public boolean canUse() {
				if (cidadao() == null)
					return super.canUse();
				return !sentado() && (tickCount >= atencaoDepois || tickCount < conversaAte) && olhadoPor(level().getNearestPlayer(MoradorEntity.this, 3.5)) && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return super.canContinueToUse() && (cidadao() == null || tickCount < Math.max(atencaoAte, conversaAte) && olhadoPor(level().getNearestPlayer(MoradorEntity.this, 5)));
			}

			@Override
			public void start() {
				super.start();
				atencaoAte = tickCount + 100;
			}

			@Override
			public void stop() {
				super.stop();
				atencaoDepois = tickCount + 600;
			}
		});
		this.goalSelector.addGoal(2, new OpenDoorGoal(this, true));
		this.goalSelector.addGoal(2, new RotinaGoal(this));
		this.goalSelector.addGoal(2, rotina = new RotinaCidadaoGoal(this));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6F));
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.4, 0.02F));
		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
	}

	private boolean olhadoPor(@Nullable Player p) {
		return p != null && p.getLookAngle().dot(getEyePosition().subtract(p.getEyePosition()).normalize()) > 0.86;
	}

	/** Parado e longe de todos: três em cada quatro ticks sem IA nem física. */
	@Override
	public void aiStep() {
		if (longe && !level().isClientSide() && onGround() && getNavigation().isDone() && (tickCount + getId() & 3) != 0)
			return;
		super.aiStep();
	}

	/** Moradores registrados não se empurram (as rodas ficam no lugar e o custo cai). */
	@Override
	protected void pushEntities() {
		if (cidadao() == null)
			super.pushEntities();
	}

	/** Medição de custo (só nos testes): nanossegundos somados dos ticks dos moradores no servidor. */
	public static boolean medir;
	public static long nanos;

	@Override
	public void tick() {
		long t0 = medir && !level().isClientSide() ? System.nanoTime() : 0;
		viver();
		if (t0 != 0)
			nanos += System.nanoTime() - t0;
	}

	private void viver() {
		super.tick();
		if (!(level() instanceof ServerLevel sl))
			return;
		if (perfilId().isEmpty() && tickCount > 1) {
			if (getType() == RegistroPopulacao.MORADOR.get())
				Povoamento.darIdentidade(sl, this); // ex.: colocado por ovo
			else {
				discard(); // personagem sem perfil (ex.: /summon sem dados) não tem identidade
				return;
			}
		}
		if (tickCount % 20 == 7) {
			if (cidadao() == null) {
				if (getNavigation().isDone())
					RotinaGoal.atividade(this, sl);
			} else {
				Player perto = sl.getNearestPlayer(this, RotinaCidadaoGoal.PERTO);
				longe = perto == null;
				if (perto != null && distanceToSqr(perto) < 30)
					cumprimentar(sl, perto);
			}
		}
		if (temporario && tickCount % 100 == 0 && sl.getNearestPlayer(this, RAIO_DESPAWN) == null)
			discard(); // despawn seguro: longe de todos os jogadores
	}

	@Override
	public boolean shouldBeSaved() {
		return !temporario && super.shouldBeSaved();
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
	}

	/** Protegido: só dano que ignora invulnerabilidade (/kill, vazio). Agredir custa moralidade (com recarga). */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
			return super.hurtServer(level, source, damage);
		if (source.getEntity() instanceof Player player && Moralidade.pronto(player, "npc_agredir", 40)) {
			Moralidade.alterar(player, -5, "Agrediu um morador de Nosso Lar");
			Perfil p = perfil();
			if (p != null)
				Dialogos.falar(player, p, "Ninguém aqui vai revidar. Se algo o aflige, podemos conversar.");
		}
		return false;
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND)
			return InteractionResult.PASS;
		if (!level().isClientSide() && Moralidade.pronto(player, "pop_conversar", 20)) {
			getNavigation().stop();
			conversaAte = tickCount + 600;
			getLookControl().setLookAt(player, 30F, 30F);
			net.mcreator.modespiritismominecraft.espiritismo.som.Sons.conversa(this);
			Dialogos.conversar(player, this);
		}
		return InteractionResult.SUCCESS;
	}

	// ---------------------------------------------------------------- Persistência

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putString("populacao_perfil", perfilId());
		output.putString("populacao_zona", zona);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		String id = input.getStringOr("populacao_perfil", perfilPadrao);
		if (!id.isEmpty())
			definirPerfil(Perfis.get(id));
		zona = input.getStringOr("populacao_zona", "");
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.MAX_HEALTH, 20).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1.0);
	}

	/** Casa atual (para testes/depuração). */
	@Nullable
	public BlockPos casa() {
		return hasHome() ? getHomePosition() : null;
	}
}
