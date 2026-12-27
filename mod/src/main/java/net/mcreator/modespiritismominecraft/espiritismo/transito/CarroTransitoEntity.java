package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.pessoas.Visuais;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import org.jspecify.annotations.Nullable;

/**
 * Carro da cidade: segue os {@link Trecho}s de {@link Vias}, sem física nem dano, e NUNCA é salvo. Quem cuida de
 * quantos existem é o {@link Gerente}.
 */
public class CarroTransitoEntity extends Entity implements Veiculo {
	private static final EntityDataAccessor<Integer> APARENCIA = SynchedEntityData.defineId(CarroTransitoEntity.class, EntityDataSerializers.INT);
	/** Semente de quem vai dentro. */
	private static final EntityDataAccessor<Integer> GENTE = SynchedEntityData.defineId(CarroTransitoEntity.class, EntityDataSerializers.INT);
	/** Soma de {@link #PISCA}, {@link #SIRENE} e {@link #VAZIO}. */
	private static final EntityDataAccessor<Integer> SINAIS = SynchedEntityData.defineId(CarroTransitoEntity.class, EntityDataSerializers.INT);
	static final int PISCA = 1, SIRENE = 2, VAZIO = 4;
	private static final double ACELERA = 0.014, FREIO = 0.05, FOLGA = 1.1;
	/** Ticks parado até ignorar outros carros da cidade (nó no trânsito) e até desistir da viagem. */
	static final int DESFAZ = 200, DESISTE = 1200, DESISTE_BLOCO = 240;

	// ---------------------------------------------------------------- Servidor
	private Gerente gerente;
	private Percurso caminho;
	/** Distância percorrida pelo meio do carro. */
	private double s, velocidade;
	private double reservaDe = -1, reservaAte = -1;
	private int parado, ignora;
	private boolean bloco, atravessa;
	private @Nullable Entity obstaculo;
	/** Parado por uma batida até alguém soltar. */
	private boolean preso, noSinal;
	/** Instantes já parado diante de um semáforo sem energia. */
	private int olhou;
	/** Carro que este motorista não viu frear. */
	private @Nullable CarroTransitoEntity distraido;
	/** Onde a ambulância deve parar (distância no percurso), ou -1. */
	private double parada = -1;

	// ---------------------------------------------------------------- Cliente
	private final InterpolationHandler interpolacao = new InterpolationHandler(this, 3);
	private final Rodagem rodagem = new Rodagem();
	private String[] ocupantes;

	public CarroTransitoEntity(EntityType<? extends CarroTransitoEntity> tipo, Level level) {
		super(tipo, level);
		noPhysics = true;
		setNoGravity(true);
	}

	/** Prepara o carro (antes de entrar no mundo), com a traseira no começo do trecho. */
	void iniciar(Gerente g, Trecho t, int aparencia, Vias vias) {
		gerente = g;
		entityData.set(APARENCIA, aparencia);
		entityData.set(GENTE, random.nextInt());
		caminho = new Percurso(vias, t, false);
		s = modelo().meioComprimento;
		velocidade = t.velocidade() * 0.6;
		caminho.garantir((ServerLevel) level(), s + 24, random);
		aplicar();
		setOldPosAndRot();
	}

	// ---------------------------------------------------------------- Batidas e socorro (ver Batidas)

	boolean sinais(int bits) {
		return (entityData.get(SINAIS) & bits) != 0;
	}

	void sinais(int bits, boolean liga) {
		int v = entityData.get(SINAIS);
		entityData.set(SINAIS, liga ? v | bits : v & ~bits);
	}

	void prender(boolean sim) {
		preso = sim;
		velocidade = 0;
		parado = 0;
	}

	void distrair(@Nullable CarroTransitoEntity de) {
		distraido = de;
	}

	/** Para com o meio do carro no ponto do percurso mais perto de {@code p}; false se o caminho não passa por lá. */
	boolean pararEm(ServerLevel level, Vec3 p, double alcance) {
		caminho.garantir(level, s + alcance, random);
		double melhor = 6;
		for (double d = s + 2; d < Math.min(caminho.fim(), s + alcance); d += 0.5) {
			double e = Pessoas.plano(caminho.ponto(d), p);
			if (e < melhor) {
				melhor = e;
				parada = d;
			}
		}
		return melhor < 6;
	}

	/** Outras pessoas nos bancos. */
	void trocarGente() {
		entityData.set(GENTE, random.nextInt());
	}

	boolean chegou() {
		return parada >= 0 && velocidade == 0 && s >= parada - 0.6;
	}

	void seguirViagem() {
		parada = -1;
		parado = 0;
	}

	Vec3 rumo() {
		return CarroEntity.rumo(getYRot());
	}

	public boolean pisca() {
		return sinais(PISCA);
	}

	public boolean sirene() {
		return sinais(SIRENE);
	}

	/** O caminho já escolhido ainda passa reto pela rua {@code id}, que agora está em obra? */
	public boolean passaReto(String id) {
		return caminho != null && caminho.temInteiro(id, s - modelo().meioComprimento);
	}

	private void aplicar() {
		double e = modelo().meioComprimento * 0.62; // eixos
		Vec3 f = caminho.ponto(s + e), t = caminho.ponto(s - e), d = f.subtract(t);
		double plano = d.horizontalDistance();
		if (plano > 1e-4) {
			setYRot((float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG));
			setXRot((float) (-Mth.atan2(d.y, plano) * Mth.RAD_TO_DEG));
		}
		setPos(f.add(t).scale(0.5));
	}

	// ================================================================ Consulta

	public double velocidade() {
		return velocidade;
	}

	public double percorrido() {
		return s;
	}

	/** Trecho em que está o meio do carro. */
	public Trecho trecho() {
		return caminho.trecho(s);
	}

	@Override
	public int aparencia() {
		return entityData.get(APARENCIA);
	}

	@Override
	public Rodagem rodagem() {
		return rodagem;
	}

	/** Motorista sempre; carona às vezes; ônibus com metade dos lugares. */
	@Override
	public String[] ocupantes() {
		if (ocupantes == null) {
			RandomSource r = RandomSource.create(entityData.get(GENTE));
			ocupantes = new String[modelo().lugares()];
			if (modelo() == ModeloCarro.POLICIA || modelo() == ModeloCarro.BOMBEIROS)
				return ocupantes = new String[]{sinais(VAZIO) ? "" : farda(r), modelo() == ModeloCarro.BOMBEIROS && !sinais(VAZIO) ? farda(r) : "", "", ""};
			if (modelo() == ModeloCarro.PICAPE)
				return ocupantes = new String[]{sinais(VAZIO) ? "" : pessoa(r), sinais(VAZIO) || r.nextInt(100) >= 35 ? "" : pessoa(r), "", ""};
			if (modelo() == ModeloCarro.AMBULANCIA)
				return ocupantes = new String[]{sinais(VAZIO) ? "" : "saude_m_" + r.nextInt(3), ""};
			if (sinais(VAZIO)) {
				java.util.Arrays.fill(ocupantes, "");
				return ocupantes;
			}
			for (int i = 0; i < ocupantes.length; i++)
				ocupantes[i] = i == 0 || r.nextInt(100) < (modelo() == ModeloCarro.LIXO && i > 1 ? 100 : modelo() == ModeloCarro.CONVERSIVEL && i == 1 ? 60 : modelo().coletivo() ? 50 : i == 1 ? 35 : 15) ? pessoa(r) : "";
		}
		return ocupantes;
	}

	private String farda(RandomSource r) {
		return (modelo() == ModeloCarro.POLICIA ? "policial" : "bombeiro") + (r.nextBoolean() ? "_f_" : "_m_") + r.nextInt(2);
	}

	static String pessoa(RandomSource r) {
		String f = r.nextInt(4) > 0 ? "morador" : new String[]{"comerciante", "professor", "artesao", "hospedeiro"}[r.nextInt(4)];
		return f + (r.nextBoolean() ? "_f_" : "_m_") + r.nextInt(Visuais.VARIANTES.get(f));
	}

	// ================================================================ Tick

	@Override
	public void tick() {
		if (level().isClientSide()) {
			interpolacao.interpolate();
			rodagem.atualizar(this, modelo().entreEixos(), modelo().raioRoda());
			return;
		}
		ServerLevel level = (ServerLevel) level();
		if (caminho == null) { // veio do disco ou de um comando: não pertence ao trânsito
			discard();
			return;
		}
		double meio = modelo().meioComprimento, ponta = s + meio;
		caminho.garantir(level, ponta + 24, random);
		if (caminho.acabou() && ponta > caminho.fim() - 0.3 || tickCount % 10 == 0 && !level.isPositionEntityTicking(BlockPos.containing(caminho.ponto(ponta + 2)))) {
			discard();
			return;
		}
		if (preso)
			return;
		double alvo = Math.min(caminho.trecho(s).velocidade(), caminho.trecho(ponta + 1).velocidade()) * (sirene() ? 1.4 : modelo().leve() ? 0.62 : 1);
		if (parada >= 0)
			alvo = Math.min(alvo, Pessoas.segura(parada - s, FREIO));
		alvo = Math.min(alvo, Pessoas.segura(espacoLivre(level), FREIO));
		alvo = Math.min(alvo, Pessoas.segura(espacoCruzamento(level), FREIO));
		velocidade = alvo > velocidade ? Math.min(alvo, velocidade + ACELERA) : Math.max(alvo, velocidade - FREIO * 2.2);
		if (velocidade < 0.004)
			velocidade = 0;
		if (reservaAte >= 0 && s - meio > reservaAte)
			reservaDe = reservaAte = -1;
		if (velocidade == 0) {
			esperar(level);
			return;
		}
		if (velocidade > 0.05)
			parado = 0;
		if (ignora > 0)
			ignora--;
		s += velocidade;
		caminho.esquecer(s - meio - 4);
		aplicar();
	}

	private void esperar(ServerLevel level) {
		if (noSinal || parada >= 0 && (modelo().servico() || chegou())) { // sinal fechado, socorro em andamento ou no ponto: tem paciência
			parado = Math.min(parado, 1);
			return;
		}
		parado++;
		if (parado % DESFAZ == 0) {
			ignora = 80;
			atravessa = emNo();
		}
		if (obstaculo instanceof Player && parado % 160 == 80)
			if (modelo().leve())
				playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL.value(), 0.5F, 1.6F);
			else
				Sons.junto(this, Sons.BUZINA, SoundSource.NEUTRAL, 0.3F, 0.95F + random.nextFloat() * 0.1F);
		if (parado > (bloco ? DESISTE_BLOCO : DESISTE) && !isVehicle())
			discard();
	}

	/** Carros da cidade esperando uns pelos outros em círculo: um deles precisa passar por dentro dos demais. */
	private boolean emNo() {
		Entity e = obstaculo;
		for (int i = 0; i < 8 && e instanceof CarroTransitoEntity c; i++) {
			if (c == this)
				return true;
			e = c.obstaculo;
		}
		return false;
	}

	/** Blocos livres à frente do para-choque, no caminho que o carro vai fazer. */
	private double espacoLivre(ServerLevel level) {
		ModeloCarro m = modelo();
		double de = m.meioComprimento * 0.7, ate = m.meioComprimento + velocidade * velocidade / (2 * FREIO) + 3.5;
		int n = Mth.ceil((ate - de) / 0.6) + 1;
		Vec3[] p = new Vec3[n];
		double x0 = 1e9, z0 = 1e9, x1 = -1e9, z1 = -1e9;
		for (int i = 0; i < n; i++) {
			p[i] = caminho.ponto(s + de + i * 0.6);
			x0 = Math.min(x0, p[i].x);
			x1 = Math.max(x1, p[i].x);
			z0 = Math.min(z0, p[i].z);
			z1 = Math.max(z1, p[i].z);
		}
		double livre = 1e9;
		obstaculo = null;
		// Margem grande: carros compridos têm a caixa do Minecraft só no meio.
		AABB busca = new AABB(x0, p[0].y - 1, z0, x1, p[0].y + m.altura, z1).inflate(4.5, 0.5, 4.5);
		for (Entity e : level.getEntities(this, busca, e -> !e.isPassenger() && (e instanceof Veiculo || Pessoas.para(e)))) {
			boolean carro = e instanceof Veiculo;
			if (e == distraido || atravessa && ignora > 0 && e instanceof CarroTransitoEntity)
				continue;
			ModeloCarro mc = carro ? ((Veiculo) e).modelo() : null;
			Vec3 r = carro ? CarroEntity.rumo(e.getYRot()) : null;
			double raio = carro ? mc.meiaLargura : e.getBbWidth() / 2 + 0.25;
			int k = carro ? 2 : 0;
			for (int j = -k; j <= k; j++) {
				Vec3 c = carro ? e.position().add(r.scale(j / 2.0 * (mc.meioComprimento - mc.meiaLargura))) : e.position();
				for (int i = 0; i < n; i++)
					if (Pessoas.plano(p[i], c) < m.meiaLargura + raio) {
						double d = de + i * 0.6 - m.meioComprimento - FOLGA + 0.6;
						if (e instanceof CarroTransitoEntity outro && outro.preso)
							d -= 2.6; // deixa espaço para o socorro
						if (d < livre) {
							livre = d;
							obstaculo = e;
						}
						break;
					}
			}
		}
		if (tickCount % 8 == 0) { // alguém construiu no meio da rua?
			bloco = false;
			for (double d = m.meioComprimento + 0.5; d <= m.meioComprimento + 2.5; d++) {
				BlockPos b = BlockPos.containing(caminho.ponto(s + d).add(0, 0.6, 0));
				bloco |= !level.getBlockState(b).getCollisionShape(level, b).isEmpty();
			}
		}
		return bloco ? 0 : livre;
	}

	/** Antes de um cruzamento: espera se outro carro já está passando por onde este vai passar. */
	private double espacoCruzamento(ServerLevel level) {
		double ponta = s + modelo().meioComprimento;
		noSinal = false;
		if (reservaAte >= 0 && ponta <= reservaAte)
			return 1e9;
		double de = caminho.cruzamento(ponta, ponta + velocidade * velocidade / (2 * FREIO) + 2.5);
		if (de < 0 || de < ponta - 1.5) // já entrou
			return 1e9;
		caminho.garantir(level, de + 30, random);
		double ate = caminho.fimDoCruzamento(de), livre = Math.max(0, de - ponta - 0.4);
		int sinal = gerente.vias.sinal(level, caminho.trecho(de - 0.1));
		if (sirene())
			sinal = Vias.LIVRE;
		// No amarelo só passa quem já não consegue parar.
		if (sinal == Vias.FECHADO || sinal == Vias.AMARELO && livre >= velocidade * velocidade / (2 * FREIO) - 0.2) {
			noSinal = true;
			return livre;
		}
		if (sinal == Vias.APAGADO && olhou < 25) {
			if (velocidade < 0.02 && livre < 1.5)
				olhou++;
			noSinal = true;
			return livre;
		}
		if (ignora > 0 || tickCount % 3 == 0 && cruzamentoLivre(de, ate)) {
			olhou = 0;
			reservaDe = de;
			reservaAte = ate;
			return 1e9;
		}
		return livre;
	}

	private boolean cruzamentoLivre(double de, double ate) {
		String meu = caminho.trecho(de + 0.1).id();
		for (CarroTransitoEntity o : gerente.carros) {
			if (o == this || o.isRemoved() || o.level() != level() || o.reservaAte < 0 || o.distanceToSqr(this) > 48 * 48)
				continue;
			if (o.caminho.trecho(o.reservaDe + 0.1).id().equals(meu)) // vai pelo mesmo caminho: basta seguir atrás
				continue;
			double perto = modelo().meiaLargura + o.modelo().meiaLargura + 0.5;
			for (double a = de; a <= ate; a += 1.2)
				for (double b = Math.max(o.s - o.modelo().meioComprimento, o.reservaDe); b <= o.reservaAte; b += 1.2)
					if (Pessoas.plano(caminho.ponto(a), o.caminho.ponto(b)) < perto)
						return false;
		}
		return true;
	}

	// ================================================================ Corpo

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 onde) {
		if (!level().isClientSide() && hand == InteractionHand.MAIN_HAND)
			player.sendOverlayMessage(Component.literal(modelo() == ModeloCarro.AMBULANCIA ? "A equipe acena: abrir caminho para a ambulância salva vidas." : modelo() == ModeloCarro.LIXO ? "A equipe da limpeza acena. Obrigado a quem cuida da cidade!" : modelo().coletivo() ? "O motorista cumprimenta e segue a linha." : modelo().leve() ? "Quem passa toca a campainha e sorri." : modelo().servico() ? "A equipe está em serviço." : "O motorista acena e segue viagem.").withStyle(ChatFormatting.GRAY));
		return InteractionResult.SUCCESS;
	}

	@Override
	protected AABB makeBoundingBox(Vec3 p) {
		return modelo().caixa(p);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
		super.onSyncedDataUpdated(chave);
		if (APARENCIA.equals(chave))
			setPos(position());
		ocupantes = null;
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
		b.define(APARENCIA, 0);
		b.define(GENTE, 0);
		b.define(SINAIS, 0);
	}

	// ================================================================ Nunca salvo, nunca ferido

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
	protected boolean canAddPassenger(Entity e) {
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
