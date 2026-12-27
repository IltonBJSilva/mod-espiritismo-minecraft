package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Caixinha de música: toca uma melodia curta e deixa uma sensação. Na Terra, nunca diz de quem foi. */
@EventBusSubscriber
public final class CaixinhaItem extends Item {
	/** Melodia do mod, em semitons a partir do fá sustenido do bloco musical (-99 = pausa). */
	private static final int[] NOTAS = {1, 5, 8, 13, -99, 12, 8, 5, 6, 10, 13, -99, 10, 8, 5, 1};
	private static final int PASSO = 6;
	private static final Map<UUID, Integer> TOCANDO = new HashMap<>();

	public CaixinhaItem(Properties p) {
		super(p);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer p && !TOCANDO.containsKey(p.getUUID())) {
			TOCANDO.put(p.getUUID(), 0);
			p.getCooldowns().addCooldown(p.getItemInHand(hand), NOTAS.length * PASSO + 20);
			p.sendOverlayMessage(Component.literal(sensacao(p)));
		}
		return InteractionResult.SUCCESS;
	}

	static String sensacao(ServerPlayer p) {
		Vidas v = Vidas.de(p);
		if (Estados.noPlanoEspiritual(p) && !v.almas.isEmpty())
			return "Aqui você se lembra: era de " + v.almas.getLast().rostos.getFirst().nome() + ".";
		return v.presentes().isEmpty() ? "Uma melodia antiga. Bonita, e só." : "Por um instante, você quase se lembra de alguém.";
	}

	@SubscribeEvent
	public static void aoPassarTick(ServerTickEvent.Post event) {
		if (TOCANDO.isEmpty() || event.getServer().getTickCount() % PASSO != 0)
			return;
		TOCANDO.entrySet().removeIf(e -> {
			ServerPlayer p = event.getServer().getPlayerList().getPlayer(e.getKey());
			int i = e.getValue();
			if (p == null || i >= NOTAS.length)
				return true;
			if (NOTAS[i] > -99) {
				p.level().playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.55F, (float) Math.pow(2, (NOTAS[i] - 7) / 12.0));
				p.level().sendParticles(ParticleTypes.NOTE, p.getX(), p.getY() + 1.6, p.getZ(), 1, 0.4, 0.2, 0.4, 0.5);
			}
			e.setValue(i + 1);
			return false;
		});
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		TOCANDO.clear();
	}
}
