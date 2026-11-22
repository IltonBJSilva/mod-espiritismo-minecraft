package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;

import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;

/**
 * Eventos do Umbral 2.0: ticks (região, necessidades, caravana, obras), cliques em blocos/entidades da área,
 * renascimento no Mirante para quem estava no Vale, reconexão (embarque interrompido), limpeza de entidades
 * temporárias órfãs, gancho da prece e comandos {@code /espiritismo_vale}.
 */
@EventBusSubscriber
public final class EventosUmbral2 {
	private static boolean ganchoPrece = false;

	private EventosUmbral2() {
	}

	@SubscribeEvent
	public static void tickJogador(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 5)
			return;
		try {
			ValeSombras.tickJogador(p);
		} catch (RuntimeException e) {
			ModEspiritismoMinecraftMod.LOGGER.error("Umbral 2.0: erro no tick do jogador", e);
		}
	}

	@SubscribeEvent
	public static void tickServidor(ServerTickEvent.Post event) {
		try {
			ValeSombras.tickServidor(event.getServer());
		} catch (RuntimeException e) {
			ModEspiritismoMinecraftMod.LOGGER.error("Umbral 2.0: erro no tick do servidor", e);
		}
	}

	@SubscribeEvent
	public static void servidorIniciado(ServerStartedEvent event) {
		if (!ganchoPrece) {
			ganchoPrece = true;
			net.mcreator.modespiritismominecraft.espiritismo.npc.Prece.AO_ORAR.add(Necessidades::aoOrar);
		}
	}

	// ================================================================ Cliques

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void cliqueBloco(PlayerInteractEvent.RightClickBlock event) {
		if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer p) || p.level().dimension() != Planos.UMBRAL)
			return;
		if (ValeSombras.cliqueBloco(p, event.getPos(), p.level().getBlockState(event.getPos()))) {
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.SUCCESS);
		}
	}

	// Prioridade máxima: antes do EventosDimensao (HIGH) e do EventosNpc, para os NPCs marcados desta área.
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void cliqueEntidade(PlayerInteractEvent.EntityInteract event) {
		if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer p))
			return;
		if (ValeSombras.cliqueEntidade(p, event.getTarget())) {
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.SUCCESS);
		}
	}

	/** Água fluidificada no Umbral: só acelera a recuperação (×1,5 por 60 s). */
	@SubscribeEvent
	public static void usouItem(LivingEntityUseItemEvent.Finish event) {
		if (event.getEntity() instanceof ServerPlayer p && p.level().dimension() == Planos.UMBRAL
				&& BuiltInRegistries.ITEM.getKey(event.getItem().getItem()).equals(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "agua_fluidificada")))
			Necessidades.aguaFluidificada(p);
	}

	// ================================================================ Morte, reconexão, limpeza

	/** Quem estava no Vale desperta no Mirante (nunca no fundo). Roda depois do EventosDimensao (prioridade baixa). */
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void renascimento(PlayerRespawnPositionEvent event) {
		if (event.isFromEndFight() || !(event.getEntity() instanceof ServerPlayer velho))
			return;
		Regiao r = Regioes.atual(velho);
		TeleportTransition t = event.getTeleportTransition();
		if (r == null || !r.sensivel() || t == null || t.newLevel() == null || t.newLevel().dimension() != Planos.UMBRAL)
			return;
		if (!ObrasUmbral2.iniciada(t.newLevel(), ObrasUmbral2.VALE))
			return;
		BlockPos m = Regioes.layout(t.newLevel()).miranteChegada();
		event.setTeleportTransition(new TeleportTransition(t.newLevel(), Vec3.atBottomCenterOf(m), Vec3.ZERO, 180F, 0F, TeleportTransition.DO_NOTHING));
	}

	@SubscribeEvent
	public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && RegistroUmbral2.dado(p, Caravana.K_EMBARQUE_EM) > 0)
			Caravana.concluirEmbarque(p); // saiu no meio da transição: chega à Colônia, nunca no void
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer p) {
			RegistroUmbral2.dado(p, ValeSombras.K_PRES_ATE, 0);
			ValeSombras.esquecer(p);
		}
	}

	/** Entidades da caravana são temporárias: se reaparecerem do disco sem caravana presente, somem. */
	@SubscribeEvent
	public static void entidadeEntrou(EntityJoinLevelEvent event) {
		if (event.loadedFromDisk() && event.getLevel() instanceof ServerLevel l && event.getEntity().entityTags().contains(Caravana.TAG) && !Caravana.presente(l))
			event.setCanceled(true);
	}

	// ================================================================ Comandos

	private static ServerPlayer jogador(CommandContext<CommandSourceStack> c) {
		return c.getSource().getPlayer();
	}

	private static Entity entidade(ServerPlayer p, CommandContext<CommandSourceStack> c) {
		Entity e = p.level().getEntity(IntegerArgumentType.getInteger(c, "id"));
		return e != null && e.distanceToSqr(p) < 8 * 8 ? e : null;
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("espiritismo_vale")
				.then(Commands.literal("aviso").then(Commands.argument("resposta", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("continuar", "nao", "ocultar"), b))
						.executes(c -> {
							ServerPlayer p = jogador(c);
							if (p != null)
								ValeSombras.responderAviso(p, switch (StringArgumentType.getString(c, "resposta")) {
									case "continuar" -> 0;
									case "ocultar" -> 2;
									default -> 1;
								});
							return 1;
						})))
				.then(Commands.literal("painel").executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null)
						PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirPainel(Regioes.atual(p) == Regiao.COLONIA ? PacotesUmbral2.PAINEL_COLONIA : PacotesUmbral2.PAINEL_VALE));
					return 1;
				}))
				.then(Commands.literal("diario").executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null) {
						PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirPainel(PacotesUmbral2.PAINEL_DIARIO));
						for (String s : TextosVale.CUIDADO)
							p.sendSystemMessage(Component.literal(s).withStyle(ChatFormatting.AQUA));
					}
					return 1;
				}))
				.then(Commands.literal("sair").executes(c -> {
					ServerPlayer p = jogador(c);
					return p != null && ValeSombras.sairGarantido(p) ? 1 : 0;
				}).then(Commands.literal("posto").executes(c -> {
					ServerPlayer p = jogador(c);
					if (p == null)
						return 0;
					Regiao r = Regioes.atual(p);
					if (r != null && r.amparo()) {
						if (Hospital.emTratamento(p))
							Hospital.encerrarTratamento(p);
						return ValeSombras.irAoPostoCentral(p) ? 1 : 0;
					}
					return ValeSombras.sairGarantido(p) ? 1 : 0;
				})))
				.then(Commands.literal("embarcar").executes(c -> {
					ServerPlayer p = jogador(c);
					return p != null && Caravana.embarcar(p) ? 1 : 0;
				}))
				.then(Commands.literal("recusar").executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null)
						Caravana.recusar(p);
					return 1;
				}))
				.then(Commands.literal("sentar").then(Commands.argument("id", IntegerArgumentType.integer()).executes(c -> {
					ServerPlayer p = jogador(c);
					return p != null && ValeSombras.sentarAoLado(p, entidade(p, c)) ? 1 : 0;
				})))
				.then(Commands.literal("consolar").then(Commands.argument("id", IntegerArgumentType.integer()).executes(c -> {
					ServerPlayer p = jogador(c);
					if (p == null || entidade(p, c) == null)
						return 0;
					p.sendSystemMessage(Component.literal("Você: — Você não está sozinho. Uma caravana passa por aqui. Eu espero com você.").withStyle(ChatFormatting.WHITE));
					p.sendSystemMessage(Component.literal("Assistido: " + TextosVale.ASSISTIDO_FALAS[1]).withStyle(ChatFormatting.WHITE));
					Planos.tentarConsolar(p);
					return 1;
				})))
				.then(Commands.literal("dispensar").then(Commands.argument("id", IntegerArgumentType.integer()).executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null)
						ValeSombras.dispensar(p, entidade(p, c));
					return 1;
				})))
				.then(Commands.literal("missao").then(Commands.literal("aceitar").executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null)
						ValeSombras.aceitarMissao(p);
					return 1;
				})).then(Commands.literal("recusar").executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null)
						ValeSombras.responderAviso(p, 1);
					return 1;
				})).executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null)
						ValeSombras.convidar(p);
					return 1;
				}))
				.then(Commands.literal("sentir").then(Commands.argument("resposta", StringArgumentType.word()).executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null)
						Hospital.sentir(p, StringArgumentType.getString(c, "resposta"));
					return 1;
				})))
				.then(Commands.literal("alta").then(Commands.argument("caminho", StringArgumentType.word())
						.suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("aprendiz", "posto", "nosso_lar"), b)).executes(c -> {
							ServerPlayer p = jogador(c);
							if (p == null)
								return 0;
							Hospital.Alta a = switch (StringArgumentType.getString(c, "caminho")) {
								case "posto" -> Hospital.Alta.POSTO;
								case "nosso_lar" -> Hospital.Alta.NOSSO_LAR;
								default -> Hospital.Alta.APRENDIZ;
							};
							return Hospital.alta(p, a) ? 1 : 0;
						})))
				.then(Commands.literal("ocultar").then(Commands.argument("valor", BoolArgumentType.bool()).executes(c -> {
					ServerPlayer p = jogador(c);
					if (p != null)
						ValeSombras.ocultar(p, BoolArgumentType.getBool(c, "valor"));
					return 1;
				})))
				.then(Commands.literal("rota").executes(c -> {
					ServerPlayer p = jogador(c);
					if (p == null || !(p.level() instanceof ServerLevel l) || l.dimension() != Planos.UMBRAL || !Regioes.valeAtivo(l))
						return 0;
					Objetivo.definir(p, Regioes.layout(l).entrada());
					p.sendSystemMessage(Component.literal("Sua seta aponta o topo do Desfiladeiro (Trilha das Lanternas Azuis).").withStyle(ChatFormatting.AQUA));
					return 1;
				}))
				// ---- administrador
				.then(Commands.literal("habilitado").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("valor", BoolArgumentType.bool()).executes(c -> {
					ConfigUmbral2.valeHabilitado(BoolArgumentType.getBool(c, "valor"), true);
					c.getSource().sendSuccess(() -> Component.literal("vale_habilitado = " + ConfigUmbral2.valeHabilitado()), true);
					return 1;
				})))
				.then(Commands.literal("necessidade").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.argument("tipo", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("sede", "fome", "frio", "exaustao"), b))
								.then(Commands.argument("valor", IntegerArgumentType.integer(0, 100)).executes(c -> {
									ServerPlayer p = jogador(c);
									if (p == null)
										return 0;
									Necessidades.Tipo t = Necessidades.Tipo.valueOf(StringArgumentType.getString(c, "tipo").toUpperCase());
									Necessidades.definir(p, t, IntegerArgumentType.getInteger(c, "valor"));
									return 1;
								}))))
				.then(Commands.literal("ir").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.argument("lugar", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("entrada", "vale", "mirante", "colonia"), b)).executes(c -> {
							ServerPlayer p = jogador(c);
							ServerLevel u = c.getSource().getServer().getLevel(Planos.UMBRAL);
							if (p == null || u == null)
								return 0;
							ValeSombras.garantirObras(u);
							LayoutVale l = Regioes.layout(u);
							BlockPos alvo = switch (StringArgumentType.getString(c, "lugar")) {
								case "vale" -> l.praca();
								case "mirante" -> l.miranteChegada();
								case "colonia" -> l.hospitalChegada();
								default -> l.entrada();
							};
							Planos.teleportar(p, u, alvo);
							return 1;
						})))
				.then(Commands.literal("caravana").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(c -> {
					ServerLevel u = c.getSource().getServer().getLevel(Planos.UMBRAL);
					if (u == null)
						return 0;
					List<ServerPlayer> noVale = u.players().stream().filter(p -> Regioes.atual(p) != null && Regioes.atual(p).sensivel()).map(p -> (ServerPlayer) p).toList();
					Caravana.chegar(u, noVale);
					return 1;
				}))
				.then(Commands.literal("info").executes(c -> {
					ServerPlayer p = jogador(c);
					if (p == null)
						return 0;
					Necessidades.Valores v = Necessidades.get(p);
					Regiao r = Regioes.atual(p);
					c.getSource().sendSuccess(() -> Component.literal("Região: " + (r == null ? "fora do Umbral" : r.nome + " (" + r.fonte + ")") + " · sede " + v.pontos(Necessidades.Tipo.SEDE) + " · fome "
							+ v.pontos(Necessidades.Tipo.FOME) + " · frio " + v.pontos(Necessidades.Tipo.FRIO) + " · cansaço " + v.pontos(Necessidades.Tipo.EXAUSTAO)), false);
					if (p.level() instanceof ServerLevel l)
						c.getSource().sendSuccess(() -> Component.literal("Vale: " + (ConfigUmbral2.valeHabilitado() ? "habilitado" : "desativado") + " · obra " + ObrasUmbral2.progresso(l, ObrasUmbral2.VALE)
								+ (ObrasUmbral2.concluida(l, ObrasUmbral2.VALE) ? " (pronta)" : "") + " · caravana " + (Caravana.presente(l) ? "na praça" : "em " + Caravana.restante(l) / 20 + " s")), false);
					return 1;
				})));
	}
}
