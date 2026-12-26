package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.WalkAnimationState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * Quem atua numa cena: anda, muda de postura e gesticula com passagem suave. Vive só no cliente de quem assiste, por isso a cena
 * de um jogador não aparece para os outros. A própria câmera também é um ator, invisível.
 */
public class AtorEntity extends Entity {
	public enum Pose {
		EM_PE, DEITADO, SENTADO, AJOELHADO
	}

	public enum Gesto {
		NENHUM, FALA, ACENO, PRECE, ESTENDER, ABRACO, CUIDAR, AMPARAR, CABISBAIXO, OLHAR_ALTO
	}

	public @Nullable Identifier textura;
	public boolean bracosFinos, espirito;
	public final WalkAnimationState andar = new WalkAnimationState();

	private Pose pose = Pose.EM_PE, poseAntes = Pose.EM_PE;
	private Gesto gesto = Gesto.NENHUM, gestoAntes = Gesto.NENHUM;
	private float poseT = 1, poseTAntes = 1, gestoT = 1, gestoTAntes = 1, alfa = 1, alfaAntes = 1, alfaAlvo = 1;
	private @Nullable Vec3 destino, olhar;
	private double passo;

	public AtorEntity(EntityType<? extends AtorEntity> tipo, Level level) {
		super(tipo, level);
		noPhysics = true;
		setNoGravity(true);
	}

	// ---------------------------------------------------------------- Direção

	public void ir(Vec3 onde, double blocosPorSegundo) {
		destino = onde;
		olhar = null;
		passo = blocosPorSegundo / 20;
	}

	public void olhar(@Nullable Vec3 onde) {
		olhar = onde;
	}

	public void pose(Pose p) {
		poseAntes = pose;
		pose = p;
		poseT = poseTAntes = 0;
	}

	/** Já começa assim, sem passagem. */
	public void poseInicial(Pose p) {
		pose = poseAntes = p;
	}

	public void gesto(Gesto g) {
		gestoAntes = gesto;
		gesto = g;
		gestoT = gestoTAntes = 0;
	}

	/** Aparece ou some aos poucos (0 a 1). */
	public void alfa(float alvo) {
		alfaAlvo = alvo;
	}

	public void alfaJa(float a) {
		alfa = alfaAntes = alfaAlvo = a;
	}

	// ---------------------------------------------------------------- Para o desenho

	public Pose pose() {
		return pose;
	}

	public Pose poseAntes() {
		return poseAntes;
	}

	public Gesto gesto() {
		return gesto;
	}

	public Gesto gestoAntes() {
		return gestoAntes;
	}

	public float poseT(float parcial) {
		return suave(Mth.lerp(parcial, poseTAntes, poseT));
	}

	public float gestoT(float parcial) {
		return suave(Mth.lerp(parcial, gestoTAntes, gestoT));
	}

	public float opacidade(float parcial) {
		return Mth.lerp(parcial, alfaAntes, alfa);
	}

	private static float suave(float t) {
		return t * t * (3 - 2 * t);
	}

	@Override
	public void tick() {
		if (!level().isClientSide()) {
			discard();
			return;
		}
		poseTAntes = poseT;
		gestoTAntes = gestoT;
		alfaAntes = alfa;
		poseT = Math.min(1, poseT + 1 / 26F);
		gestoT = Math.min(1, gestoT + 1 / 12F);
		alfa += Mth.clamp(alfaAlvo - alfa, -0.04F, 0.04F);
		if (destino != null) {
			Vec3 d = destino.subtract(position()).multiply(1, 0, 1);
			virar(destino);
			double anda = Math.min(passo, d.length());
			if (d.length() < 0.02)
				destino = null;
			else {
				Vec3 n = position().add(d.normalize().scale(anda));
				var chao = level().clip(new ClipContext(n.add(0, 1.1, 0), n.add(0, -2.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
				setPos(n.x, chao.getType() == HitResult.Type.MISS ? n.y : Mth.lerp(0.5, getY(), chao.getLocation().y), n.z);
			}
		} else if (olhar != null)
			virar(olhar);
		andar.update(Math.min(1F, (float) Math.hypot(getX() - xo, getZ() - zo) * 5F), 0.4F, 1F);
	}

	private void virar(Vec3 v) {
		double dx = v.x - getX(), dz = v.z - getZ();
		if (dx * dx + dz * dz > 1e-3)
			setYRot(Mth.rotLerp(0.22F, getYRot(), (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG)));
	}

	// ================================================================ Corpo

	@Override
	public boolean isPickable() {
		return false;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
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
	public PushReaction getPistonPushReaction() {
		return PushReaction.IGNORE;
	}

	@Override
	public boolean isIgnoringBlockTriggers() {
		return true;
	}
}
