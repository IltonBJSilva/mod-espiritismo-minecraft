package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;
import java.util.List;

/**
 * Melodias de domínio público, nota por nota: "Ode à Alegria" (Beethoven), "Minueto em Sol" (Petzold) e a cantiga "Ciranda, cirandinha"
 * no rádio; "Brilha, brilha, estrelinha" no berço. Cada letra é um passo; "." é silêncio.
 */
@EventBusSubscriber
public final class Melodias {
	/** Ticks por passo. */
	static final int TEMPO = 4;
	/** Notas: g = sol grave … G = sol agudo, em graus da escala do bloco musical (fá# = 0). */
	private static final String NOTAS = "gabcdefGABCDE";
	private static final int[] TOM = {1, 3, 5, 6, 8, 10, 11, 13, 15, 17, 18, 20, 22};
	private static final String[] RADIO = {
			// Ode à Alegria (em dó)
			"e.e.f.G.G.f.e.d.c.c.d.e.e..dd...e.e.f.G.G.f.e.d.c.c.d.e.d..cc...d.d.e.c.d.efe.c.d.efe.d.c.d.g...e.e.f.G.G.f.e.d.c.c.d.e.d..cc.......",
			// Minueto em Sol
			"d...gabcd...g.g...e...cdefG...g.g...c...dcbab...cbaga...bagfa.......d...gabcd...g.g...e...cdefG...g.g...c...dcbab...cbaga...bafg........",
			// Ciranda, cirandinha
			"g.c.c.cde.c...e.G.G.fed.....g.d.d.def.d...f.G.G.fee.....g.c.c.cde.c...e.G.G.fed.....g.G.f.edc.b.c......."};
	private static final String NINAR = "c.c.G.G.A.A.G...f.f.e.e.d.d.c...G.G.f.f.e.e.d...G.G.f.f.e.e.d...c.c.G.G.A.A.G...f.f.e.e.d.d.c...";

	private record Canto(ServerLevel l, BlockPos pos, long inicio) {
	}

	private static final List<Canto> CANTANDO = new ArrayList<>();

	private Melodias() {
	}

	private static void nota(ServerLevel l, BlockPos pos, String m, int passo, boolean berco) {
		char c = m.charAt(passo % m.length());
		if (c == '.')
			return;
		float tom = (float) Math.pow(2, (TOM[NOTAS.indexOf(c)] - 12) / 12.0);
		l.playSound(null, pos, (berco ? SoundEvents.NOTE_BLOCK_CHIME : SoundEvents.NOTE_BLOCK_HARP).value(), SoundSource.RECORDS, berco ? 0.35F : 0.5F, tom);
		if (passo % 4 == 0)
			l.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + (berco ? 1.1 : 0.9), pos.getZ() + 0.5, 0, (passo % 24) / 24.0, 0, 0, 1);
	}

	/** O passo de agora: todos os rádios da cidade tocam a mesma estação. */
	static void radio(ServerLevel l, BlockPos pos) {
		int total = 0;
		for (String m : RADIO)
			total += m.length();
		int k = (int) Math.floorMod(l.getGameTime() / TEMPO, (long) total);
		for (String m : RADIO) {
			if (k < m.length()) {
				nota(l, pos, m, k, false);
				return;
			}
			k -= m.length();
		}
	}

	/** Canta junto ao berço; false se já estava cantando. */
	static boolean ninar(ServerLevel l, BlockPos pos) {
		if (CANTANDO.stream().anyMatch(c -> c.l == l && c.pos.equals(pos)))
			return false;
		CANTANDO.add(new Canto(l, pos.immutable(), l.getGameTime()));
		return true;
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post e) {
		CANTANDO.removeIf(c -> {
			long t = c.l.getGameTime() - c.inicio;
			if (t % TEMPO == 0 && c.l.isLoaded(c.pos))
				nota(c.l, c.pos, NINAR, (int) (t / TEMPO), true);
			return t / TEMPO >= NINAR.length() || !c.l.getBlockState(c.pos).is(RegistroMoradia.BERCO);
		});
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppingEvent e) {
		CANTANDO.clear();
	}
}
