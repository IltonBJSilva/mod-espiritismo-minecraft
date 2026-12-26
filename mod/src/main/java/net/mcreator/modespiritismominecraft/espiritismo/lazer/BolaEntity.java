package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/** Bola de futebol: quica, rola e para. Quem corre nela chuta para onde vai; o clique chuta para onde se olha. */
public class BolaEntity extends PecaSolta {
	private static final double GRAVIDADE = 0.045, QUIQUE = 0.62, ROLA = 0.965, AR = 0.99, RAIO = 0.21;
	/** De uma partida: some com ela. A bola solta, do jogador, fica guardada no mundo. */
	private boolean daPartida;
	private Vec3 v = Vec3.ZERO;
	private int descanso;
	/** O último jogador que tocou nela. */
	@Nullable
	Player ultimo;
	/** Só no cliente: o quanto já rolou. */
	public final Quaternionf giro = new Quaternionf(), giroAntes = new Quaternionf();

	public BolaEntity(EntityType<? extends BolaEntity> t, Level l) {
		super(t, l);
	}

	@Nullable
	public static BolaEntity criar(ServerLevel l, Vec3 onde, boolean daPartida) {
		BolaEntity b = new BolaEntity(RegistroLazer.BOLA_NO_CHAO.get(), l);
		b.daPartida = daPartida;
		b.setPos(onde);
		b.setOldPosAndRot();
		return l.addFreshEntity(b) ? b : null;
	}

	public Vec3 rumo() {
		return v;
	}

	/** Muda a direção sem contar como chute (tabela na borda da quadra). */
	void rumo(Vec3 novo) {
		v = novo;
	}

	public boolean livre() {
		return descanso == 0;
	}

	public void repor(Vec3 onde) {
		v = Vec3.ZERO;
		ultimo = null;
		setPos(onde);
	}

	/** Dá à bola a velocidade {@code nova} (blocos por tique). */
	public void chutar(@Nullable Entity quem, Vec3 nova) {
		v = nova;
		descanso = 5;
		ultimo = quem instanceof Player p ? p : null;
		if (nova.length() > 0.12)
			RegistroLazer.tocar(level(), position(), "jogo.chute", SoundSource.PLAYERS, (float) Mth.clamp(nova.length(), 0.3, 1), 0.95F + random.nextFloat() * 0.1F);
	}

	@Override
	public void tick() {
		if (!daPartida)
			manter(100);
		super.tick();
		if (level().isClientSide()) {
			giroAntes.set(giro);
			double dx = getX() - xo, dz = getZ() - zo, d = Math.sqrt(dx * dx + dz * dz);
			if (d > 1e-4 && d < 4)
				giro.premul(new Quaternionf().rotationAxis((float) (d / RAIO), (float) (dz / d), 0, (float) (-dx / d)));
			return;
		}
		if (isRemoved())
			return;
		if (descanso > 0)
			descanso--;
		tocarNosPes();
		v = v.add(0, -GRAVIDADE, 0);
		Vec3 a = v, de = position();
		move(MoverType.SELF, v);
		double x = Math.abs(getX() - de.x - a.x) > 1e-4 ? -a.x * QUIQUE : a.x, z = Math.abs(getZ() - de.z - a.z) > 1e-4 ? -a.z * QUIQUE : a.z;
		double y = !verticalCollision ? a.y : Math.abs(a.y) < 0.12 ? 0 : -a.y * QUIQUE, atrito = onGround() ? ROLA : AR;
		v = isInWater() ? new Vec3(x * 0.9, Math.min(0.08, y + GRAVIDADE + 0.02), z * 0.9) : new Vec3(x * atrito, y * AR, z * atrito);
		if (onGround() && v.horizontalDistanceSqr() < 4e-5)
			v = new Vec3(0, v.y, 0);
	}

	/** Quem anda para cima da bola conduz; quem corre chuta. */
	private void tocarNosPes() {
		if (descanso > 0)
			return;
		for (Player p : level().players()) {
			Vec3 m = p.getKnownMovement().horizontal();
			if (p.isSpectator() || p.isPassenger() || Math.abs(p.getY() - getY()) > 1.2 || p.position().subtract(position()).horizontalDistanceSqr() > 0.85 || m.length() < 0.05)
				continue;
			Vec3 d = m.normalize().scale(0.6).add(position().subtract(p.position()).horizontal().normalize().scale(0.4)).normalize();
			chutar(p, d.scale(p.isSprinting() ? 0.62 : 0.3).add(0, p.isSprinting() ? 0.16 : 0.04, 0));
			return;
		}
	}

	void chuteDe(Player p) {
		if (descanso > 0)
			return;
		Vec3 o = p.getLookAngle();
		chutar(p, o.horizontal().normalize().scale(p.isSprinting() ? 1.05 : 0.8).add(0, Mth.clamp(o.y + 0.35, 0.05, 0.75) * 0.6, 0));
	}

	@Override
	public InteractionResult interact(Player p, InteractionHand mao, Vec3 onde) {
		if (mao != InteractionHand.MAIN_HAND)
			return InteractionResult.PASS;
		if (!level().isClientSide()) {
			if (p.isShiftKeyDown() && !daPartida) {
				discard();
				if (!p.getInventory().add(new ItemStack(RegistroLazer.BOLA.get())))
					p.drop(new ItemStack(RegistroLazer.BOLA.get()), false);
			} else
				chuteDe(p);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean skipAttackInteraction(Entity e) {
		if (e instanceof Player p && !level().isClientSide())
			chuteDe(p);
		return true;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public boolean shouldBeSaved() {
		return !daPartida;
	}
}
