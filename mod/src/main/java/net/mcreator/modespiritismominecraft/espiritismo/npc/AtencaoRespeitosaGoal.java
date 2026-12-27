package net.mcreator.modespiritismominecraft.espiritismo.npc;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;

import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

import javax.annotation.Nullable;

import java.util.EnumSet;

/**
 * Proximidade respeitosa (PROMPT V3 §6): quando alguém se aproxima, o NPC para o que está fazendo, vira-se com calma e
 * olha a pessoa, sem andar para cima dela; se a pessoa chega perto demais, dá um passo atrás. Termina quando a pessoa
 * se afasta. Não empurra (ver {@code doPush} nos NPCs).
 */
public class AtencaoRespeitosaGoal extends Goal {
	private final PathfinderMob mob;
	private final double raio;
	@Nullable
	private Player alvo;
	private int duracao;

	public AtencaoRespeitosaGoal(PathfinderMob mob, double raio) {
		this.mob = mob;
		this.raio = raio;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		alvo = mob.level().getNearestPlayer(mob, raio);
		return alvo != null && !alvo.isSpectator() && Mediunidade.notado(mob, alvo) && mob.hasLineOfSight(alvo);
	}

	@Override
	public boolean canContinueToUse() {
		return alvo != null && alvo.isAlive() && mob.distanceToSqr(alvo) < (raio + 1.5) * (raio + 1.5) && duracao < 20 * 30;
	}

	@Override
	public void start() {
		duracao = 0;
		mob.getNavigation().stop();
	}

	@Override
	public void stop() {
		alvo = null;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		if (alvo == null)
			return;
		duracao++;
		mob.getLookControl().setLookAt(alvo, 10F, 10F);
		double d = Math.sqrt(mob.distanceToSqr(alvo));
		if (d < EspiritoEntity.DISTANCIA_MINIMA && mob.getNavigation().isDone()) {
			var dir = mob.position().subtract(alvo.position()).multiply(1, 0, 1);
			if (dir.lengthSqr() > 1.0E-4) {
				var recuo = mob.position().add(dir.normalize().scale(1.5));
				mob.getNavigation().moveTo(recuo.x, recuo.y, recuo.z, 0.4);
			}
		} else if (d >= EspiritoEntity.DISTANCIA_MINIMA)
			mob.getNavigation().stop();
	}
}
