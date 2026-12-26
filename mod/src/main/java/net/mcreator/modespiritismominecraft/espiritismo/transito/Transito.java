package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Trânsito e pedestres das cidades. Sem ruas por perto, custa uma pergunta a {@link Vias} a cada 10 s por jogador. */
@EventBusSubscriber
public final class Transito {
	private static final int INTERVALO = 20, SEM_RUA = 200;
	static @Nullable Gerente gerente;
	/** Jogador → próximo tick em que vale a pena procurar ruas. */
	private static final Map<UUID, Long> PROXIMA = new HashMap<>();

	private Transito() {
	}

	/** Informa quem conhece as ruas (uma vez, ao iniciar o mod). null desliga o trânsito. */
	public static void definirVias(@Nullable Vias v) {
		if (gerente != null)
			gerente.encerrar();
		gerente = v == null ? null : new Gerente(v);
		PROXIMA.clear();
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (gerente == null || !(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % INTERVALO != 0 || level.players().isEmpty() && gerente.vazio())
			return;
		List<Vec3> jogadores = new ArrayList<>();
		long agora = level.getGameTime();
		// De noite a cidade sossega.
		double hora = level.isDarkOutside() ? 0.4 : 1;
		int carros = (int) Math.ceil(ConfigTransito.carrosPorJogador() * hora), pedestres = (int) Math.ceil(ConfigTransito.pedestresPorJogador() * hora);
		for (ServerPlayer p : level.players()) {
			jogadores.add(p.position());
			Long espera = PROXIMA.get(p.getUUID());
			if (p.isSpectator() || carros + pedestres == 0 || espera != null && agora < espera && espera - agora <= SEM_RUA)
				continue;
			if (gerente.completar(level, p.position(), carros, pedestres))
				PROXIMA.remove(p.getUUID());
			else
				PROXIMA.put(p.getUUID(), agora + SEM_RUA);
		}
		if (!gerente.vazio())
			gerente.recolher(level, jogadores);
	}

	/** Traz {@code quem} para uma calçada perto de {@code p}; null se não há calçada livre. */
	@Nullable
	public static PedestreEntity trazer(ServerPlayer p, net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa quem) {
		return gerente == null ? null : gerente.trazer(p.level(), p.position(), quem);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		if (gerente != null) {
			gerente.carros.clear();
			gerente.pedestres.clear();
		}
		PROXIMA.clear();
	}
}
