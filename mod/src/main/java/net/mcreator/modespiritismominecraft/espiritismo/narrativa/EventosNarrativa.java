package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Eventos e comandos da área "narrativa" (todos para qualquer jogador; nada exige permissão):
 * {@code /diario}, {@code /mapa}, {@code /agenda [avisos]}, {@code /mentor [silencio]},
 * {@code /historia escolher <id> <etapa> <opção>} (usado pelas linhas clicáveis) e {@code /fichario responder <ficha> <opção>}.
 */
@EventBusSubscriber
public final class EventosNarrativa {
	private EventosNarrativa() {
	}

	public static final int INTERVALO_AGENDA = 40;
	public static final int INTERVALO_MENTOR = 200;

	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator())
			return;
		int t = p.tickCount + p.getId();
		if (t % INTERVALO_AGENDA == 0)
			Agenda.tick(p);
		if (t % INTERVALO_MENTOR == 100 && p.tickCount > 600)
			Mentoria.tickAuto(p);
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
		Agenda.esquecer(event.getEntity().getUUID());
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		var d = event.getDispatcher();
		d.register(Commands.literal("diario").executes(ctx -> {
			Diario.abrir(ctx.getSource().getPlayerOrException(), 0);
			return 1;
		}));
		d.register(Commands.literal("mapa").executes(ctx -> {
			Mapa.abrir(ctx.getSource().getPlayerOrException());
			return 1;
		}));
		d.register(Commands.literal("gps").executes(ctx -> {
			net.mcreator.modespiritismominecraft.espiritismo.gps.Gps.abrir(ctx.getSource().getPlayerOrException());
			return 1;
		}));
		d.register(Commands.literal("agenda").executes(ctx -> {
			Agenda.mostrar(ctx.getSource().getPlayerOrException());
			return 1;
		}).then(Commands.literal("avisos").executes(ctx -> {
			ServerPlayer p = ctx.getSource().getPlayerOrException();
			boolean desligou = DadosNarrativa.marcar(p, "agenda:sem_avisos");
			if (!desligou)
				DadosNarrativa.desmarcar(p, "agenda:sem_avisos");
			p.sendSystemMessage(Component.literal(desligou ? "Avisos da agenda desligados. (Use /agenda para ver a programação.)" : "Avisos da agenda ligados.").withStyle(ChatFormatting.GRAY));
			return 1;
		})));
		d.register(Commands.literal("refletir").executes(ctx -> {
			Mentoria.consultar(ctx.getSource().getPlayerOrException());
			return 1;
		}));
		d.register(Commands.literal("mentor").executes(ctx -> {
			Mentoria.consultar(ctx.getSource().getPlayerOrException());
			return 1;
		}).then(Commands.literal("silencio").executes(ctx -> {
			ServerPlayer p = ctx.getSource().getPlayerOrException();
			boolean calado = Mentoria.alternarSilencio(p);
			p.sendSystemMessage(Component.literal(Mentoria.encarnado(p) ? calado ? "Agora você só para e reflete quando quiser (/refletir)." : "Você volta a parar e refletir de vez em quando."
					: calado ? "O mentor só falará quando você pedir (/mentor)." : "O mentor voltará a falar quando houver algo oportuno.").withStyle(ChatFormatting.GRAY));
			return 1;
		})));
		d.register(Commands.literal("historia").then(Commands.literal("escolher")
				.then(Commands.argument("id", StringArgumentType.word()).suggests((ctx, b) -> SharedSuggestionProvider.suggest(Historias.ids(), b))
						.then(Commands.argument("etapa", IntegerArgumentType.integer(0, 16)).then(Commands.argument("opcao", IntegerArgumentType.integer(0, 16)).executes(ctx -> {
							ServerPlayer p = ctx.getSource().getPlayerOrException();
							return Historias.escolher(p, StringArgumentType.getString(ctx, "id"), IntegerArgumentType.getInteger(ctx, "etapa"), IntegerArgumentType.getInteger(ctx, "opcao"),
									true) ? 1 : 0;
						}))))));
		d.register(Commands.literal("fichario").then(Commands.literal("responder")
				.then(Commands.argument("ficha", IntegerArgumentType.integer(0)).then(Commands.argument("opcao", IntegerArgumentType.integer(0, 8)).executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					return ItensNarrativa.responderFicha(p, IntegerArgumentType.getInteger(ctx, "ficha"), IntegerArgumentType.getInteger(ctx, "opcao")) ? 1 : 0;
				})))));
	}
}
