package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;

/** Eventos e o comando /personagem (usado pelas linhas clicáveis; só "trazer" exige permissão). */
@EventBusSubscriber
public final class EventosPersonagens {
	private EventosPersonagens() {
	}

	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post event) {
		Player p = event.getEntity();
		if (!p.level().isClientSide() && (p.tickCount + p.getId()) % Aparecimento.INTERVALO == 20)
			Aparecimento.tick(p);
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void aoEntrar(EntityJoinLevelEvent event) {
		if (event.getEntity() instanceof PersonagemEntity e && event.getLevel() instanceof ServerLevel l && Aparecimento.duplicata(l, e))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void aoSair(EntityLeaveLevelEvent event) {
		if (event.getEntity() instanceof PersonagemEntity e && event.getLevel() instanceof ServerLevel l)
			Aparecimento.aoSair(l, e);
	}

	/** Embrulho sem nome: antes do comércio do aldeão. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void aoClicar(PlayerInteractEvent.EntityInteract event) {
		if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getTarget() instanceof AbstractVillager v) || !event.getItemStack().is(RegistroPersonagens.EMBRULHO.get()))
			return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
		ItensPersonagens.entregar(event.getEntity(), v, event.getItemStack());
	}

	// ---------------------------------------------------------------- Comando

	private interface Acao {
		boolean fazer(ServerPlayer p, Personagem x) throws CommandSyntaxException;
	}

	private static RequiredArgumentBuilder<CommandSourceStack, String> quem() {
		return Commands.argument("id", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Personagens.todos().stream().map(Personagem::id), b));
	}

	private static int com(CommandContext<CommandSourceStack> c, boolean perto, Acao a) throws CommandSyntaxException {
		ServerPlayer p = c.getSource().getPlayerOrException();
		Personagem x = Personagens.get(StringArgumentType.getString(c, "id"));
		if (x == null)
			return 0;
		if (perto && !Conversa.perto(p, x)) {
			Conversa.nota(p, x.nome() + " não está por perto para conversar.");
			return 0;
		}
		return a.fazer(p, x) ? 1 : 0;
	}

	private static boolean feito(Runnable r) {
		r.run();
		return true;
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("personagem")
				.then(Commands.literal("ouvir").then(quem().executes(c -> com(c, true, (p, x) -> feito(() -> Conversa.conversar(p, x))))))
				.then(Commands.literal("pergunta").then(quem().executes(c -> com(c, true, (p, x) -> feito(() -> Conversa.perguntar(p, x))))))
				.then(Commands.literal("responder").then(quem().then(Commands.argument("opcao", IntegerArgumentType.integer(0, 8))
						.executes(c -> com(c, true, (p, x) -> Conversa.responder(p, x, IntegerArgumentType.getInteger(c, "opcao")))))))
				.then(Commands.literal("apontar").then(quem().executes(c -> com(c, false, ItensPersonagens::apontar))))
				.then(Commands.literal("livro").then(Commands.argument("obra", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Personagens.obras(), b))
						.executes(c -> ItensPersonagens.livro(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "obra")) ? 1 : 0)))
				.then(Commands.literal("obra").then(Commands.argument("obra", StringArgumentType.word())
						.executes(c -> BibliotecaApi.abrir(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "obra")) ? 1 : 0)))
				.then(Commands.literal("trazer").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(quem().executes(c -> com(c, false, (p, x) -> {
					PersonagemEntity e = Aparecimento.garantir(p.level(), x, p.blockPosition());
					if (e != null)
						e.morarEm(p.blockPosition(), 0);
					return e != null;
				})))));
	}
}
