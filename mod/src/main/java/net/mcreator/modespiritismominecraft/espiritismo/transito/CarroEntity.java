package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Carro do jogador. Como no barco do Minecraft, quem dirige é quem calcula o movimento (o cliente do motorista) e o
 * servidor confere; para os outros a posição é interpolada. Sem motorista, o servidor calcula.
 * <p>
 * O carro anda para onde aponta, sobe um bloco, cai, para em paredes e freia antes de encostar em gente ou animal.
 */
public class CarroEntity extends VehicleEntity implements Veiculo {
	private static final EntityDataAccessor<Integer> VARIANTE = SynchedEntityData.defineId(CarroEntity.class, EntityDataSerializers.INT);
	/** Cor pintada na Oficina, ou -1 para a de fábrica. */
	private static final EntityDataAccessor<Integer> COR = SynchedEntityData.defineId(CarroEntity.class, EntityDataSerializers.INT);
	/** Tanque ou bateria, sujeira e amassado, de 0 a 100. */
	private static final EntityDataAccessor<Integer> TANQUE = SynchedEntityData.defineId(CarroEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SUJEIRA = SynchedEntityData.defineId(CarroEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> AMASSADO = SynchedEntityData.defineId(CarroEntity.class, EntityDataSerializers.INT);
	/** Soma de {@link #FAROL}, {@link #SETA_E}, {@link #SETA_D} e {@link #TESTE}. */
	private static final EntityDataAccessor<Integer> LUZES = SynchedEntityData.defineId(CarroEntity.class, EntityDataSerializers.INT);
	/** Estação do rádio; 0 = desligado. */
	private static final EntityDataAccessor<Integer> RADIO = SynchedEntityData.defineId(CarroEntity.class, EntityDataSerializers.INT);
	public static final int FAROL = 1, SETA_E = 2, SETA_D = 4, TESTE = 8;
	/** Um tanque cheio dá para uns 8 mil blocos; na reserva (vazio) o carro ainda anda devagar, para ninguém ficar na estrada. */
	private static final double GASTO = 0.012;
	private static final float RESERVA = 0.22F;
	private static final String[] NINGUEM = {"", "", "", ""};
	/** Blocos por tick: 20 blocos/s no asfalto, 8 fora dele. */
	public static final float MAX_ASFALTO = 1.0F, MAX_FORA = 0.4F, MAX_RE = 0.25F;
	private static final float ACELERA = 0.022F, FREIA = 0.06F, ROLA = 0.008F, EMERGENCIA = 0.12F;
	private static final double GRAVIDADE = 0.08;

	private final InterpolationHandler interpolacao = new InterpolationHandler(this, 3);
	private final Rodagem rodagem = new Rodagem();
	private @Nullable UUID dono;

	// Direção (só em quem calcula o movimento)
	private boolean frente, tras, esquerda, direita;
	private float velocidade, volante;
	private boolean asfalto;

	private int buzina, dica = -1;
	/** O que ainda não completou um ponto inteiro de gasto e de sujeira. */
	private double gasto, poeira;
	private @Nullable Vec3 estava;
	private int setaManual, setaAuto, soltou, batido;
	/** Volta de teste: quando acaba e para onde o jogador volta. */
	private long fimDoTeste;
	private @Nullable Vec3 voltaPara;
	private final SimpleContainer portaMalas = new SimpleContainer(27) {
		@Override
		public boolean stillValid(Player p) {
			return !isRemoved() && p.distanceToSqr(CarroEntity.this) < 64;
		}
	};
	private final Map<Integer, Integer> girados = new HashMap<>();

	public CarroEntity(EntityType<? extends CarroEntity> tipo, Level level) {
		super(tipo, level);
		this.blocksBuilding = true;
	}

	// ================================================================ Dados

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b);
		b.define(VARIANTE, 0);
		b.define(COR, -1);
		b.define(TANQUE, 100);
		b.define(SUJEIRA, 0);
		b.define(AMASSADO, 0);
		b.define(LUZES, 0);
		b.define(RADIO, 0);
	}

	public VarianteCarro variante() {
		return VarianteCarro.de(entityData.get(VARIANTE));
	}

	public void preparar(VarianteCarro v, @Nullable UUID dono) {
		entityData.set(VARIANTE, v.ordinal());
		this.dono = dono;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		out.putString("Variante", variante().id());
		out.storeNullable("Dono", UUIDUtil.CODEC, dono);
		out.putInt("Cor", cor());
		out.putInt("Tanque", tanque());
		out.putInt("Sujeira", sujeira());
		out.putInt("Amassado", amassado());
		ContainerHelper.saveAllItems(out, portaMalas.getItems(), false);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		entityData.set(VARIANTE, VarianteCarro.ler(in.getStringOr("Variante", "")).ordinal());
		dono = in.read("Dono", UUIDUtil.CODEC).orElse(null);
		pintar(in.getIntOr("Cor", -1));
		abastecer(in.getIntOr("Tanque", 100));
		sujar(in.getIntOr("Sujeira", 0));
		amassar(in.getIntOr("Amassado", 0));
		ContainerHelper.loadAllItems(in, portaMalas.getItems());
	}

	// ================================================================ Cuidados com o carro

	SimpleContainer portaMalas() {
		return portaMalas;
	}

	public int cor() {
		return entityData.get(COR);
	}

	/** -1 volta à cor de fábrica. */
	public void pintar(int rgb) {
		entityData.set(COR, rgb < 0 ? -1 : rgb & 0xFFFFFF);
	}

	public int tanque() {
		return modelo().temTanque() && ConfigTransito.combustivel() ? entityData.get(TANQUE) : 100;
	}

	public void abastecer(int v) {
		entityData.set(TANQUE, Math.clamp(v, 0, 100));
		gasto = 0;
	}

	public int sujeira() {
		return entityData.get(SUJEIRA);
	}

	public void sujar(int v) {
		entityData.set(SUJEIRA, Math.clamp(v, 0, 100));
		poeira = 0;
	}

	public int amassado() {
		return entityData.get(AMASSADO);
	}

	public void amassar(int v) {
		entityData.set(AMASSADO, Math.clamp(v, 0, 100));
	}

	public boolean luz(int bit) {
		return (entityData.get(LUZES) & bit) != 0;
	}

	private void luz(int bit, boolean liga) {
		int v = entityData.get(LUZES);
		entityData.set(LUZES, liga ? v | bit : v & ~bit);
	}

	public void farol(boolean liga) {
		luz(FAROL, liga);
	}

	/** Liga a seta de um lado (apaga a outra) ou desliga se já estava ligada; as duas juntas são o pisca-alerta. */
	public void seta(int bits) {
		setaManual = setaManual == bits ? 0 : bits;
		luz(SETA_E, (setaManual & SETA_E) != 0);
		luz(SETA_D, (setaManual & SETA_D) != 0);
	}

	public int radio() {
		return entityData.get(RADIO);
	}

	public void radio(int estacao) {
		entityData.set(RADIO, Math.floorMod(estacao, Radio.ESTACOES.length));
	}

	public @Nullable UUID dono() {
		return dono;
	}

	public boolean podeMexer(Player p) {
		return dono == null || dono.equals(p.getUUID()) || p.getAbilities().instabuild;
	}

	/** Abre o porta-malas (27 lugares) a quem pode mexer nele. */
	public void abrirPortaMalas(ServerPlayer p) {
		if (!modelo().temPortaMalas() || luz(TESTE))
			return;
		if (!podeMexer(p)) {
			p.sendOverlayMessage(Component.literal("O porta-malas é de outra pessoa.").withStyle(ChatFormatting.GRAY));
			return;
		}
		p.openMenu(new SimpleMenuProvider((id, inv, quem) -> new ShulkerBoxMenu(id, inv, portaMalas), Component.literal("Porta-malas")));
	}

	/** A lataria encostou em alguma coisa a {@code v} blocos por tick: amassa, faz barulho e não fere ninguém. */
	public void bater(float v) {
		if (batido > 0 || v < 0.3F || !(level() instanceof ServerLevel l) || modelo().leve())
			return;
		batido = 30;
		amassar(amassado() + Math.round(6 + 22 * Math.min(v, 1)));
		l.playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.35F, 0.7F);
		Vec3 f = position().add(rumo(getYRot()).scale(modelo().meioComprimento)).add(0, 0.6, 0);
		l.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, f.x, f.y, f.z, 14, 0.4, 0.3, 0.4, 0.15);
	}

	/** Começa uma volta de teste: em {@code ticks}, o carro volta para a loja e o jogador, para {@code volta}. */
	public void testar(int ticks, Vec3 volta) {
		luz(TESTE, true);
		fimDoTeste = level().getGameTime() + ticks;
		voltaPara = volta;
	}

	/** Segundos que faltam da volta de teste. */
	private boolean cuidarDoTeste(ServerLevel l) {
		if (!luz(TESTE))
			return false;
		long falta = fimDoTeste - l.getGameTime();
		if (falta > 0 && isVehicle()) {
			if (falta % 20 == 0 && getFirstPassenger() instanceof ServerPlayer p)
				p.sendOverlayMessage(Component.literal("Volta de teste: " + falta / 20 + " s").withStyle(ChatFormatting.AQUA));
			return false;
		}
		for (Entity e : List.copyOf(getPassengers())) {
			e.stopRiding();
			if (e instanceof ServerPlayer p && voltaPara != null)
				p.teleportTo(voltaPara.x, voltaPara.y, voltaPara.z);
		}
		discard();
		return true;
	}

	/** Gasta, suja e cuida das luzes, conforme o carro anda. */
	private void cuidar(ServerLevel l) {
		if (batido > 0)
			batido--;
		Vec3 antes = estava;
		estava = position();
		if (!(getControllingPassenger() instanceof ServerPlayer p) || antes == null)
			return;
		double d = estava.subtract(antes).horizontalDistance();
		if (d > 0.01 && d < 3) {
			if (modelo().temTanque() && ConfigTransito.combustivel() && !luz(TESTE) && (gasto += d * GASTO * (modelo() == ModeloCarro.MOTO || modelo() == ModeloCarro.PATINETE ? 0.5 : 1)) >= 1) {
				gasto--;
				int v = entityData.get(TANQUE) - 1;
				entityData.set(TANQUE, Math.max(0, v));
				if (v == 15 || v == 0)
					p.sendOverlayMessage(Component.literal(modelo() == ModeloCarro.PATINETE ? v == 0 ? "Sem bateria: o patinete vai devagar até a Oficina." : "Bateria fraca. Dá para carregar na Oficina."
							: v == 0 ? "Na reserva: o carro vai devagar até a Oficina." : "Pouco combustível. Dá para encher na Oficina.").withStyle(ChatFormatting.GOLD));
			}
			boolean rua = l.getBlockState(getBlockPosBelowThatAffectsMyMovement()).is(RegistroTransito.ASFALTO);
			if ((poeira += d * (rua ? l.isRaining() ? 0.03 : 0.006 : 0.05)) >= 1) {
				poeira--;
				entityData.set(SUJEIRA, Math.min(100, sujeira() + 1));
			}
		}
		if (modelo().leve())
			return;
		// A seta acompanha o volante e apaga sozinha depois da curva.
		var i = p.getLastClientInput();
		int quer = d < 0.03 || i.left() == i.right() ? 0 : i.left() ? SETA_E : SETA_D;
		setaAuto = quer == 0 ? 0 : setaAuto + 1;
		if (setaAuto > 5) {
			soltou = 24;
			if (setaManual != (SETA_E | SETA_D)) {
				luz(SETA_E, quer == SETA_E);
				luz(SETA_D, quer == SETA_D);
			}
		} else if (soltou > 0 && --soltou == 0 && setaManual != (SETA_E | SETA_D)) {
			setaManual = 0;
			luz(SETA_E, false);
			luz(SETA_D, false);
		}
		if (tickCount % 40 == 0 && l.isDarkOutside() && !luz(FAROL) && !farolPeloMotorista)
			farol(true);
	}

	private boolean farolPeloMotorista;

	/** O motorista decidiu: o farol automático não mexe mais até alguém entrar de novo. */
	public void alternarFarol() {
		farolPeloMotorista = true;
		farol(!luz(FAROL));
	}

	/** Quanto o estado do carro deixa de velocidade. */
	private float folego() {
		return (tanque() == 0 ? RESERVA : 1) * (amassado() >= 100 ? 0.7F : 1);
	}

	@Override
	public int aparencia() {
		return cor() < 0 ? variante().aparencia : variante().modelo.aparencia(cor(), variante() == VarianteCarro.TAXI);
	}

	@Override
	public Rodagem rodagem() {
		return rodagem;
	}

	@Override
	public String[] ocupantes() {
		return NINGUEM;
	}

	@Override
	protected Component getTypeName() {
		return getDropItem().getName(new ItemStack(getDropItem()));
	}

	// ================================================================ Direção

	/** O que o motorista está pedindo. Chamado a cada tick no cliente de quem dirige. */
	public void dirigir(boolean frente, boolean tras, boolean esquerda, boolean direita) {
		this.frente = frente;
		this.tras = tras;
		this.esquerda = esquerda;
		this.direita = direita;
	}

	/** Velocidade com sinal (ré é negativa), em blocos por tick; só vale em quem calcula o movimento. */
	public float velocidade() {
		return velocidade;
	}

	@Override
	public void tick() {
		if (getHurtTime() > 0)
			setHurtTime(getHurtTime() - 1);
		if (getDamage() > 0)
			setDamage(getDamage() - 1);
		super.tick();
		interpolacao.interpolate();
		if (isLocalInstanceAuthoritative())
			andar();
		else {
			setDeltaMovement(Vec3.ZERO);
			velocidade = volante = 0;
		}
		applyEffectsFromBlocks();
		if (level() instanceof ServerLevel sl)
			servidor(sl);
		else
			rodagem.atualizar(this, modelo().entreEixos(), modelo().raioRoda());
	}

	private void servidor(ServerLevel level) {
		if (buzina > 0)
			buzina--;
		if (cuidarDoTeste(level))
			return;
		cuidar(level);
		if (getControllingPassenger() instanceof ServerPlayer p) {
			if (buzina == 0 && p.getLastClientInput().jump())
				buzinar();
			if (dica >= 0 && dica-- == 0)
				p.sendOverlayMessage(Component.literal("Frente acelera · trás freia · pulo buzina · R: painel do veículo").withStyle(ChatFormatting.AQUA));
		}
		if (isVehicle() && tickCount % 2 == 0) // monstros são empurrados para o lado, sem dano
			for (Entity e : level.getEntities(this, getBoundingBox().inflate(0.6, 0, 0.6), e -> e instanceof Enemy && !e.isPassenger())) {
				Vec3 d = e.position().subtract(position()).multiply(1, 0, 1);
				d = d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize();
				e.push(d.x * 0.35, 0.05, d.z * 0.35);
			}
	}

	public void buzinar() {
		buzina = 14;
		if (modelo().leve()) // campainha
			playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL.value(), 0.8F, 1.6F);
		else
			Sons.junto(this, Sons.BUZINA, SoundSource.NEUTRAL, 0.7F, modelo() == ModeloCarro.MOTO ? 1.3F : modelo() == ModeloCarro.ANTIGO ? 1.18F : modelo() == ModeloCarro.HATCH ? 1.08F : modelo() == ModeloCarro.CAMINHAO ? 0.7F : 0.95F);
	}

	private void andar() {
		boolean noChao = onGround();
		if (noChao)
			asfalto = level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).is(RegistroTransito.ASFALTO);
		boolean afogado = !level().getFluidState(BlockPos.containing(getX(), getY() + 0.8, getZ())).isEmpty();

		// Volante: a curva fica mais aberta quanto mais rápido.
		float quer = (direita ? 1 : 0) - (esquerda ? 1 : 0);
		volante += Mth.clamp(quer - volante, -0.16F, 0.16F);
		float v = velocidade;
		if (noChao || afogado) {
			float max = afogado ? 0F : (asfalto ? MAX_ASFALTO : modelo().leve() ? 0.75F : MAX_FORA) * modelo().ritmo() * folego();
			if (frente && !tras)
				v = v < 0 ? Math.min(0, v + FREIA) : v < max ? Math.min(max, v + ACELERA * (1.15F - 0.65F * v / MAX_ASFALTO)) : v;
			else if (tras && !frente)
				v = v > 0 ? Math.max(0, v - FREIA) : Math.max(afogado ? -0.06F : -MAX_RE, v - ACELERA);
			else
				v = Mth.approach(v, 0, frente ? FREIA : ROLA);
			if (v > max) // saiu do asfalto ou entrou na água: perde velocidade sem tranco
				v = Math.max(max, v - 0.035F);
			if (!isVehicle())
				v = Mth.approach(v, 0, FREIA);
		}
		if (v != 0)
			v = Math.signum(v) * (float) Math.min(Math.abs(v), Pessoas.limite(this, Math.signum(v), Math.abs(v), EMERGENCIA));

		float yaw = getYRot();
		if (noChao && Math.abs(v) > 0.004F && Math.abs(volante) > 0.01F) {
			float raio = (modelo().leve() ? 1.4F : modelo() == ModeloCarro.MOTO ? 1.9F : modelo() == ModeloCarro.CAMINHAO ? 5.4F : 3.8F) + 9F * Math.abs(v);
			float novo = yaw + volante * v / raio * Mth.RAD_TO_DEG;
			// Junto da parede o carro não gira para dentro dela.
			if (!pontaLivre(position(), yaw, 1) || pontaLivre(position(), novo, 1))
				yaw = novo;
		}
		setYRot(yaw);
		Vec3 rumo = rumo(yaw);
		if (v != 0) {
			double sinal = Math.signum(v);
			if (pontaLivre(position(), yaw, sinal) && !pontaLivre(position().add(rumo.scale(v)), yaw, sinal))
				v = 0;
		}
		double cai = noChao ? -GRAVIDADE : Math.max(-2.5, (getDeltaMovement().y - GRAVIDADE) * 0.98);
		if (afogado)
			cai = Math.max(cai, -0.12);
		setDeltaMovement(rumo.x * v, cai, rumo.z * v);
		Vec3 antes = position();
		move(MoverType.SELF, getDeltaMovement());
		if (horizontalCollision) { // raspou ou bateu: fica só com o que andou de verdade
			if (Math.abs(v) > 0.3F && batido == 0) {
				if (level().isClientSide())
					PacotesCarro.bati(this, Math.abs(v));
				else
					bater(Math.abs(v));
			}
			double andou = position().subtract(antes).multiply(1, 0, 1).dot(rumo);
			v = Math.abs(andou) < Math.abs(v) * 0.4 ? 0 : (float) andou;
		}
		if (verticalCollision)
			setDeltaMovement(getDeltaMovement().multiply(1, 0, 1));
		velocidade = v;
		inclinar(rumo);
	}

	static Vec3 rumo(float yaw) {
		double r = yaw * Mth.DEG_TO_RAD;
		return new Vec3(-Math.sin(r), 0, Math.cos(r));
	}

	/** Há espaço para a frente (ou a traseira) do carro? O que tem até um bloco de altura ele sobe. */
	private boolean pontaLivre(Vec3 p, float yaw, double sinal) {
		double l = modelo().estreito() ? 0.3 : 0.72;
		Vec3 c = p.add(rumo(yaw).scale(sinal * (modelo().meioComprimento - l - 0.03)));
		return level().noCollision(this, new AABB(c.x - l, c.y + 1.05, c.z - l, c.x + l, c.y + 1.6, c.z + l));
	}

	/** Acompanha a ladeira com o corpo do carro (só aparência). */
	private void inclinar(Vec3 rumo) {
		float alvo = 0;
		if (onGround()) {
			double f = chao(position().add(rumo.scale(1.35))), t = chao(position().subtract(rumo.scale(1.35)));
			alvo = Mth.clamp((float) (Math.atan2(t - f, 2.7) * Mth.RAD_TO_DEG), -24, 24);
		}
		setXRot(getXRot() + (alvo - getXRot()) * 0.25F);
	}

	private double chao(Vec3 p) {
		for (int dy = 1; dy >= -1; dy--) {
			BlockPos b = BlockPos.containing(p.x, getY() + 0.01 + dy, p.z);
			VoxelShape s = level().getBlockState(b).getCollisionShape(level(), b);
			if (!s.isEmpty()) {
				double topo = b.getY() + s.max(net.minecraft.core.Direction.Axis.Y);
				if (topo <= getY() + 1.1)
					return topo;
			}
		}
		return getY() - 1;
	}

	@Override
	public float maxUpStep() {
		return 1.0F;
	}

	@Override
	protected double getDefaultGravity() {
		return GRAVIDADE;
	}

	@Override
	protected Entity.MovementEmission getMovementEmission() {
		return Entity.MovementEmission.EVENTS;
	}

	@Override
	public InterpolationHandler getInterpolation() {
		return interpolacao;
	}

	// ================================================================ Entrar, descer, guardar

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 onde) {
		InteractionResult s = super.interact(player, hand, onde);
		if (s != InteractionResult.PASS)
			return s;
		if (player.getVehicle() == this)
			return InteractionResult.PASS;
		if (player.isSecondaryUseActive()) {
			if (hand != InteractionHand.MAIN_HAND)
				return InteractionResult.PASS;
			if (level() instanceof ServerLevel)
				guardar(player);
			return InteractionResult.SUCCESS;
		}
		if (player.getItemInHand(hand).is(net.minecraft.world.item.Items.WATER_BUCKET) && !isVehicle()) { // balde: uma lavagem caseira
			if (level() instanceof ServerLevel l && sujeira() > 0) {
				lavar(l);
				if (!player.getAbilities().instabuild)
					player.setItemInHand(hand, new ItemStack(net.minecraft.world.item.Items.BUCKET));
			}
			return InteractionResult.SUCCESS;
		}
		if (level().isClientSide())
			return getPassengers().size() < modelo().lugares() ? InteractionResult.SUCCESS : InteractionResult.PASS;
		return player.startRiding(this) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
	}

	public void lavar(ServerLevel l) {
		sujar(0);
		l.playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.GENERIC_SPLASH, SoundSource.NEUTRAL, 0.5F, 1.2F);
		l.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, getX(), getY() + 1.2, getZ(), 90, 0.9, 0.5, 0.9, 0.1);
		l.sendParticles(net.minecraft.core.particles.ParticleTypes.BUBBLE_POP, getX(), getY() + 1, getZ(), 30, 0.9, 0.5, 0.9, 0.05);
	}

	private void guardar(Player p) {
		if (luz(TESTE))
			return;
		if (dono != null && !dono.equals(p.getUUID()) && !p.getAbilities().instabuild) {
			p.sendOverlayMessage(Component.literal(modelo().leve() ? "Isto é de outra pessoa." : "Este carro é de outra pessoa.").withStyle(ChatFormatting.GRAY));
			return;
		}
		if (isVehicle()) {
			p.sendOverlayMessage(Component.literal("Há gente no carro. Espere todos descerem.").withStyle(ChatFormatting.GRAY));
			return;
		}
		ItemStack item = getPickResult();
		discard();
		if (!p.getInventory().add(item))
			p.drop(item, false);
		portaMalas.removeAllItems().forEach(p.getInventory()::placeItemBackInInventory);
		p.sendOverlayMessage(Component.literal("Guardado: " + item.getHoverName().getString() + ".").withStyle(ChatFormatting.AQUA));
	}

	@Override
	protected Item getDropItem() {
		return RegistroTransito.CARROS.get(variante()).get();
	}

	@Override
	public ItemStack getPickResult() {
		ItemStack s = new ItemStack(getDropItem());
		s.set(DataComponents.CUSTOM_NAME, getCustomName());
		if (cor() >= 0 || tanque() < 100 || sujeira() > 0 || amassado() > 0) {
			CompoundTag t = new CompoundTag();
			t.putInt("cor", cor());
			t.putInt("tanque", tanque());
			t.putInt("sujeira", sujeira());
			t.putInt("amassado", amassado());
			CustomData.set(DataComponents.CUSTOM_DATA, s, t);
		}
		return s;
	}

	/** Recupera do item o estado do carro. */
	void recuperar(ItemStack s) {
		CompoundTag t = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
		pintar(t.getIntOr("cor", -1));
		abastecer(t.getIntOr("tanque", 100));
		sujar(t.getIntOr("sujeira", 0));
		amassar(t.getIntOr("amassado", 0));
	}

	/** Desmontado a pancadas, caem o item e o que havia no porta-malas; o de teste volta para a loja. */
	@Override
	public void destroy(ServerLevel l, Item item) {
		ItemStack s = getPickResult();
		boolean teste = luz(TESTE);
		kill(l);
		if (!teste) {
			spawnAtLocation(l, s);
			for (ItemStack i : portaMalas.removeAllItems())
				spawnAtLocation(l, i);
		}
	}

	@Override
	public boolean shouldBeSaved() {
		return !luz(TESTE) && super.shouldBeSaved();
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return getPassengers().size() < modelo().lugares();
	}

	/** Dirige quem está no primeiro assento; se o motorista desce, o próximo passa para o volante. */
	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof Player p ? p : null;
	}

	@Override
	protected void addPassenger(Entity e) {
		super.addPassenger(e);
		if (getFirstPassenger() != e)
			return;
		dirigir(false, false, false, false);
		dica = 50;
		farolPeloMotorista = false;
		if (level().isClientSide()) {
			e.setYRot(getYRot());
			e.setYHeadRot(getYRot());
		} else if (!modelo().leve())
			Sons.junto(this, Sons.CARRO_PARTIDA, SoundSource.NEUTRAL, 0.5F, 1F);
	}

	@Override
	protected void removePassenger(Entity e) {
		super.removePassenger(e);
		girados.remove(e.getId());
		dirigir(false, false, false, false);
		if (!level().isClientSide() && !isVehicle()) { // sem ninguém, tudo se apaga
			setaManual = 0;
			entityData.set(LUZES, entityData.get(LUZES) & TESTE);
			radio(0);
		}
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dim, float escala) {
		return modelo().assento(getPassengers().indexOf(e), getYRot());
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
		acomodar(e);
	}

	/** O corpo fica virado para a frente; a cabeça olha em volta, sem girar inteira. */
	private void acomodar(Entity e) {
		e.setYBodyRot(getYRot());
		float d = Mth.wrapDegrees(e.getYRot() - getYRot()), c = Mth.clamp(d, -120F, 120F);
		if (d != c) {
			e.yRotO += c - d;
			e.setYRot(e.getYRot() + c - d);
			e.setYHeadRot(e.getYRot());
		}
	}

	@Override
	public void onPassengerTurned(Entity e) {
		acomodar(e);
	}

	/** Desce-se pela porta do próprio lado; se não der, pelo outro lado, por trás ou pela frente. */
	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity e) {
		Vec3 r = rumo(getYRot()), lado = new Vec3(-r.z, 0, r.x); // lado = direita
		double porta = e.position().subtract(position()).dot(lado) > 0.05 ? 1 : -1, l = modelo().meiaLargura * 1.42 + 0.35, c = modelo().meioComprimento + 0.5;
		for (Vec3 d : new Vec3[]{lado.scale(porta * l), lado.scale(-porta * l), r.scale(-c), r.scale(c)})
			for (int dy : new int[]{0, 1, -1}) {
				BlockPos b = BlockPos.containing(getX() + d.x, getY() + 0.1 + dy, getZ() + d.z);
				double chao = level().getBlockFloorHeight(b);
				if (!DismountHelper.isBlockFloorValid(chao))
					continue;
				Vec3 alvo = new Vec3(getX() + d.x, b.getY() + chao, getZ() + d.z);
				for (Pose pose : e.getDismountPoses())
					if (DismountHelper.canDismountTo(level(), alvo, e, pose)) {
						e.setPose(pose);
						return alvo;
					}
			}
		return super.getDismountLocationForPassenger(e);
	}

	// ================================================================ Corpo

	@Override
	protected AABB makeBoundingBox(Vec3 p) {
		return modelo().caixa(p);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
		super.onSyncedDataUpdated(chave);
		if (VARIANTE.equals(chave))
			setPos(position());
	}

	/** No patinete se anda em pé. */
	@Override
	public boolean shouldRiderSit() {
		return modelo() != ModeloCarro.PATINETE;
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity outro) {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}
}
