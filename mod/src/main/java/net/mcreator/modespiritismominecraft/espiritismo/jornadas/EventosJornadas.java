package net.mcreator.modespiritismominecraft.espiritismo.jornadas;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.level.ServerPlayer;

/** Descoberta de lugares, conclusão da missão seguida e o comando {@code /jornadas [seguir <id>|parar]}. */
@EventBusSubscriber
public final class EventosJornadas {
	private EventosJornadas() {
	}

	private static final int INTERVALO = 40;

	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator() || (p.tickCount + p.getId()) % INTERVALO != 0)
			return;
		Central.chegou(p, Lugares.atual(p));
		Central.conferir(p);
	}

	/** Depois das boas-vindas do núcleo, para a mensagem do livro ser a última. */
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer)
			Guia.aoEntrar(event.getEntity());
		if (Central.seguida(event.getEntity()) != null)
			Central.avisarHud(event.getEntity());
	}

	@SubscribeEvent
	public static void aoMudarDePlano(PlayerEvent.PlayerChangedDimensionEvent event) {
		Missoes.Missao m = Central.seguida(event.getEntity());
		if (m != null)
			Central.apontar(event.getEntity(), m, true);
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("guia").executes(c -> {
			Guia.abrir(c.getSource().getPlayerOrException());
			return 1;
		}));
		event.getDispatcher().register(Commands.literal("jornadas").executes(c -> {
			Central.abrir(c.getSource().getPlayerOrException());
			return 1;
		}).then(Commands.literal("parar").executes(c -> {
			Central.parar(c.getSource().getPlayerOrException());
			return 1;
		})).then(Commands.literal("seguir").then(Commands.argument("id", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Missoes.TODAS.keySet(), b))
				.executes(c -> Central.seguir(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "id")) ? 1 : 0))));
	}
}
