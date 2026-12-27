package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleOptions;

/**
 * Luzes e sons que vêm de um Espírito. A luz só chega a quem o vê; o som, só a quem o ouve. Use sempre isto, e nunca
 * {@code level.sendParticles} ou {@code level.playSound}, que contariam a todos onde ele está.
 */
public final class Sinais {
	private static final double LUZ = 48;

	private Sinais() {
	}

	public static void luz(Entity e, ParticleOptions tipo, int quantas, double dx, double dy, double dz, double passo) {
		if (e.level() instanceof ServerLevel l)
			for (ServerPlayer p : l.players())
				if (p.distanceToSqr(e) < LUZ * LUZ && Mediunidade.ve(p, e))
					l.sendParticles(p, tipo, false, false, e.getX(), e.getY() + 1, e.getZ(), quantas, dx, dy, dz, passo);
	}

	public static void som(Entity e, SoundEvent som, SoundSource categoria, float volume, float tom) {
		if (e.level() instanceof ServerLevel l) {
			double r = som.getRange(volume);
			for (ServerPlayer p : l.players())
				if (p.distanceToSqr(e) < r * r && Mediunidade.ouve(p, e))
					som(p, e.position().add(0, 1, 0), som, categoria, volume, tom);
		}
	}

	/** Um som só para uma pessoa. */
	static void som(ServerPlayer p, Vec3 onde, SoundEvent som, SoundSource categoria, float volume, float tom) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(som), categoria, onde.x, onde.y, onde.z, volume, tom, p.getRandom().nextLong()));
	}
}
