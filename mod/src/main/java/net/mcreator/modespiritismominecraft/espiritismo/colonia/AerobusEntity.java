package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * O aeróbus que voa de verdade. O servidor segue um {@link VooAerobus}; o cliente só interpola. Não colide, não cai,
 * não é ferido e NUNCA é salvo: quem cuida de quantos existem é a {@link FrotaAerobus}.
 * <p>
 * Assentos: jogadores ocupam os primeiros, na ordem em que embarcam; passageiros leves
 * ({@link PassageirosAerobus}) ocupam os do fundo e cedem o lugar se faltar.
 */
public class AerobusEntity extends Entity {
	private static final EntityDataAccessor<String> PASSAGEIROS = SynchedEntityData.defineId(AerobusEntity.class, EntityDataSerializers.STRING);
	/** Assentos em unidades do modelo (x, z): esquerda e direita de cada fileira, da proa para a popa. */
	private static final int[][] ASSENTOS = {{-13, -56}, {13, -56}, {-13, -28}, {13, -28}, {-13, 28}, {13, 28}, {-13, 56}, {13, 56}};
	public static final int LUGARES = ASSENTOS.length;
	/** Altura do assento acima do casco. */
	public static final double ALTURA_ASSENTO = 17 / 16.0;
	/** Os passageiros leves deixam livres os assentos antes deste. */
	private static final int RESERVADOS = 2;
	static final int PARADA = 160, PARADA_COM_JOGADOR = 60;

	// ---------------------------------------------------------------- Servidor
	private Map<String, Long> pontos;
	private VooAerobus voo;
	private String estacao, origem, destino;
	private int espera;

	// ---------------------------------------------------------------- Cliente
	private final InterpolationHandler interpolacao = new InterpolationHandler(this, 3);
	/** Aparência atual e anterior de cada assento e o tick da troca (para a animação de subir e descer). */
	public final String[] agora = vazios(), antes = vazios();
	public final int[] troca = new int[LUGARES];
	public float inclinacao, inclinacaoAnterior;
	private final Map<Integer, Integer> girados = new java.util.HashMap<>();

	public AerobusEntity(EntityType<? extends AerobusEntity> tipo, Level level) {
		super(tipo, level);
		this.noPhysics = true;
		this.setNoGravity(true);
		Arrays.fill(troca, -1000);
	}

	private static String[] vazios() {
		String[] s = new String[LUGARES];
		Arrays.fill(s, "");
		return s;
	}

	/** Prepara um carro novo (antes de entrar no mundo). {@code destino}: estação em que vai parar. */
	void iniciar(Map<String, Long> pontos, VooAerobus voo, String origem, String destino) {
		this.pontos = pontos;
		this.voo = voo;
		this.origem = origem;
		this.destino = destino;
		aplicar(voo);
		setOldPosAndRot();
		renomear();
	}

	private void aplicar(VooAerobus v) {
		setYRot(v.yaw());
		setPos(v.x(), v.y(), v.z());
	}

	// ================================================================ Consulta (servidor)

	/** Estação em que está parado, ou null se estiver em movimento. */
	public String estacao() {
		return estacao;
	}

	/** Estação para onde vai, ou null se estiver parado. */
	public String destino() {
		return destino;
	}

	/** De onde saiu na última viagem. */
	public String origem() {
		return origem;
	}

	public VooAerobus voo() {
		return voo;
	}

	public boolean temJogador() {
		return countPlayerPassengers() > 0;
	}

	public boolean cheio() {
		return getPassengers().size() >= LUGARES;
	}

	public String[] passageiros() {
		return PassageirosAerobus.separar(entityData.get(PASSAGEIROS), LUGARES);
	}

	public void passageiros(String[] l) {
		entityData.set(PASSAGEIROS, PassageirosAerobus.juntar(l));
	}

	// ================================================================ Tick

	@Override
	public void tick() {
		if (level().isClientSide()) {
			interpolacao.interpolate();
			inclinacaoAnterior = inclinacao;
			float giro = Mth.wrapDegrees(getYRot() - yRotO);
			double andou = Math.hypot(getX() - xo, getZ() - zo);
			// Só inclina andando: girar parado sobre a estação é plano.
			inclinacao += (Mth.clamp(giro * 1.8F, -5F, 5F) * (float) Math.min(1, andou * 3) - inclinacao) * 0.12F;
			return;
		}
		ServerLevel level = (ServerLevel) level();
		if (pontos == null || voo == null && estacao == null) { // veio do disco ou de um comando: não pertence à frota
			discard();
			return;
		}
		for (Entity e : getPassengers())
			if (e instanceof ServerPlayer p && p.isShiftKeyDown() && estacao == null) {
				// Em movimento ninguém é largado no ar: Shift vira um pedido de parada.
				p.setShiftKeyDown(false);
				pedirDescida(p);
			}
		if (estacao != null) {
			if (--espera == 40)
				Sons.aerobusAviso(level, blockPosition());
			if (espera <= 0)
				partir(level);
			return;
		}
		if (tickCount % 10 == 0)
			voo.segurar(voo.falta() < 160 && FrotaAerobus.ocupada(this, level, destino));
		voo.passo(alturas(level));
		aplicar(voo);
		balizar(level);
		if (voo.fase() == VooAerobus.Fase.PARADO)
			chegou(level);
	}

	static VooAerobus.Alturas alturas(ServerLevel level) {
		return (x, z) -> {
			var c = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
			return c == null ? VooAerobus.DESCONHECIDA : c.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15) + 1;
		};
	}

	/** Enquanto o carro desce ou sobe, as luzes do círculo de pouso soltam fagulhas claras. */
	private void balizar(ServerLevel level) {
		boolean desce = voo.fase() == VooAerobus.Fase.DESCENDO || voo.fase() == VooAerobus.Fase.ALINHANDO;
		if (tickCount % 4 != 0 || !desce && voo.fase() != VooAerobus.Fase.SUBINDO)
			return;
		double y = Aerobus.origem(pontos, desce ? destino : origem).getY() + 1.1;
		int[] p = PecasBairros.LUZES_POUSO[tickCount / 4 % PecasBairros.LUZES_POUSO.length];
		level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, voo.x() + p[0], y, voo.z() + p[1], 3, 0.1, 0.1, 0.1, 0.02);
	}

	private void chegou(ServerLevel level) {
		estacao = destino;
		destino = null;
		voo = null;
		Sons.aerobusParada(this);
		FrotaAerobus.desembarcar(this, level, estacao);
		trocarPassageiros(level);
		espera = temJogador() ? PARADA_COM_JOGADOR : PARADA;
		renomear();
	}

	/** Alguns moradores descem e quem esperava no ponto sobe. */
	private void trocarPassageiros(ServerLevel level) {
		String[] a = passageiros();
		PassageirosAerobus.desembarcar(a, random);
		PontoAerobusEntity ponto = FrotaAerobus.ponto(level, pontos, estacao);
		String[] fila = ponto == null ? new String[]{PassageirosAerobus.nova(level, estacao, random, a)} : ponto.espera();
		PassageirosAerobus.embarcar(a, fila, Math.max(RESERVADOS, getPassengers().size()));
		if (ponto != null)
			ponto.espera(fila);
		passageiros(a);
	}

	private void partir(ServerLevel level) {
		String para = FrotaAerobus.proxima(this, level, pontos);
		if (para == null || para.equals(estacao)) {
			espera = 60;
			return;
		}
		double[][] rota = RotaAerobus.sePronta(estacao, para);
		if (rota == null) { // o caminho ainda está sendo calculado
			espera = 5;
			return;
		}
		BlockPos c = Aerobus.origem(pontos, estacao);
		voo = new VooAerobus(rota, c.getX(), c.getZ(), c.getY(), getYRot());
		origem = estacao;
		destino = para;
		estacao = null;
		Sons.aerobusPartida(this);
		renomear();
	}

	private void renomear() {
		String alvo = destino != null ? destino : estacao;
		setCustomName(Component.literal(destino != null ? "Aeróbus · próxima parada: " : "Aeróbus · ").append(LayoutColonia.nomeCurto(alvo)));
	}

	/** Outro carro precisa desta estação. */
	void sairLogo() {
		espera = Math.min(espera, temJogador() ? 20 : 1);
	}

	/** Um jogador embarcou: parte logo, para onde ele pediu. */
	void apressar() {
		espera = Math.min(espera, PARADA_COM_JOGADOR);
		String[] a = passageiros();
		for (int i = 0; i < Math.min(LUGARES, getPassengers().size()); i++)
			a[i] = ""; // o morador cede o lugar
		passageiros(a);
	}

	// ================================================================ Descer antes

	/** Pedido de parada (Shift): desvia para a primeira estação à frente, perto do caminho; senão, segue até o destino. */
	public void pedirDescida(ServerPlayer p) {
		String parada = destino;
		if (voo != null && voo.fase() == VooAerobus.Fase.PERCURSO) {
			double[][] r = voo.rota();
			int i = voo.indice(), melhorJ = r[0].length - 40;
			String melhor = null;
			for (String id : LayoutColonia.destinosAerobus().keySet()) {
				if (id.equals(destino) || !pontos.containsKey(id) || !Aerobus.pronta((ServerLevel) level(), pontos, id))
					continue;
				double[] c = RotaAerobus.centro(id);
				double menor = 26 * 26;
				int j = -1;
				for (int k = i + voo.frenagem() + 14; k < melhorJ; k++) {
					double d = Mth.square(r[0][k] - c[0]) + Mth.square(r[1][k] - c[1]);
					if (d < menor) {
						menor = d;
						j = k;
					}
				}
				if (j > 0) {
					melhorJ = j;
					melhor = id;
				}
			}
			if (melhor != null) {
				voo = voo.desviar(RotaAerobus.desvio(r, i, melhorJ, voo.relX(), voo.relZ(), melhor));
				destino = parada = melhor;
				renomear();
			}
		}
		FrotaAerobus.mudarDestino(p, parada);
		p.sendOverlayMessage(Component.literal("Pedido de parada: você desce com calma em " + LayoutColonia.nomeCurto(parada) + ".").withStyle(ChatFormatting.AQUA));
	}

	// ================================================================ Interação e passageiros

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 onde) {
		if (level().isClientSide())
			return InteractionResult.SUCCESS;
		if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p && p.getVehicle() != this) {
			if (estacao != null)
				Aerobus.mostrarDestinos(p, (ServerLevel) level(), pontos, estacao);
			else
				p.sendOverlayMessage(Component.literal("O aeróbus está em movimento. Espere na estação.").withStyle(ChatFormatting.GRAY));
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return !cheio();
	}

	/** Posição do assento {@code i} (altura do assento), relativa ao veículo com o giro {@code yaw}. */
	public static Vec3 assento(int i, float yaw) {
		int[] a = ASSENTOS[Mth.clamp(i, 0, LUGARES - 1)];
		return new Vec3(a[0] / 16.0, ALTURA_ASSENTO, a[1] / 16.0).yRot((180F - yaw) * Mth.DEG_TO_RAD);
	}

	/** Bancos frente a frente: a 1ª e a 3ª fileiras olham para a popa. */
	public static boolean olhaParaTras(int i) {
		return i / 2 % 2 == 0;
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dim, float escala) {
		return assento(getPassengers().indexOf(e), getYRot());
	}

	@Override
	protected void positionRider(Entity e, Entity.MoveFunction mover) {
		super.positionRider(e, mover);
		// O olhar acompanha a curva, uma vez por tick (só no cliente: é ele quem manda no olhar do jogador).
		if (level().isClientSide()) {
			Integer t = girados.put(e.getId(), e.tickCount);
			if (t != null && t != e.tickCount) {
				float d = Mth.wrapDegrees(getYRot() - yRotO);
				e.setYRot(e.getYRot() + d);
				e.setYHeadRot(e.getYHeadRot() + d);
			}
		}
	}

	/** Na estação, desce-se para o ponto de embarque; em voo, a {@link FrotaAerobus} leva ao destino em seguida. */
	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity e) {
		if (estacao != null)
			return Vec3.atBottomCenterOf(BlockPos.of(pontos.get(estacao)));
		return e.position();
	}

	@Override
	protected AABB makeBoundingBox(Vec3 p) {
		double r = Math.toRadians(getYRot()), c = Math.abs(Math.cos(r)), s = Math.abs(Math.sin(r));
		double l = VooAerobus.MEIO_COMPRIMENTO - 0.2, m = VooAerobus.MEIA_LARGURA;
		double hx = l * s + m * c, hz = l * c + m * s;
		return new AABB(p.x - hx, p.y, p.z - hz, p.x + hx, p.y + 3.1, p.z + hz);
	}

	// ================================================================ Cliente

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
		super.onSyncedDataUpdated(chave);
		if (PASSAGEIROS.equals(chave) && level().isClientSide()) {
			String[] novo = passageiros();
			for (int i = 0; i < LUGARES; i++)
				if (!novo[i].equals(agora[i])) {
					antes[i] = agora[i];
					agora[i] = novo[i];
					troca[i] = tickCount < 5 ? -1000 : tickCount; // já estavam a bordo quando o carro apareceu
				}
		}
	}

	@Override
	public InterpolationHandler getInterpolation() {
		return interpolacao;
	}

	// ================================================================ Nunca salvo, nunca ferido

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(PASSAGEIROS, "");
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

	/** O Minecraft salva o veículo junto de um jogador que viaja sozinho; aqui não: ele voltaria duplicado. */
	@Override
	public boolean hasExactlyOnePlayerPassenger() {
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	@Override
	public boolean isPickable() {
		return true;
	}

	@Override
	public boolean canBeHitByProjectile() {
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

	List<ServerPlayer> jogadores() {
		return getPassengers().stream().filter(e -> e instanceof ServerPlayer).map(e -> (ServerPlayer) e).toList();
	}
}
