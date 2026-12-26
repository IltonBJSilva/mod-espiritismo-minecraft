package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.world.phys.Vec3;

/** Quem mora na cidade e conversa: pedestres e moradores. Só no servidor. */
public interface Falante {
	Pessoa pessoa();

	/** Pode parar para conversar agora? */
	boolean livre();

	/** Fica no lugar, de frente para {@code olhar}, por {@code ticks} (0 = pode seguir). */
	void parar(Vec3 olhar, int ticks);

	/** Por que veio falar com este jogador, ou null. */
	default Motivo motivo(net.minecraft.world.entity.player.Player p) {
		return null;
	}
}
