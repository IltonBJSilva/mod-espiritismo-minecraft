package net.mcreator.modespiritismominecraft.espiritismo.npc;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.Mob;

import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

/** Olha para quem está perto. Na Terra, não se vira para quem está em Espírito: um morador comum não o percebe. */
public class OlharQuemNotaGoal extends LookAtPlayerGoal {
	public OlharQuemNotaGoal(Mob mob, float distancia) {
		super(mob, Player.class, distancia);
	}

	@Override
	public boolean canUse() {
		return super.canUse() && (!(lookAt instanceof Player p) || Mediunidade.notado(mob, p));
	}
}
