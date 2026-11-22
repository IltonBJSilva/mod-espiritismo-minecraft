package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.npc.Falas;
import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.estado.CondicaoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Eventos (servidor) da mediunidade e da aparência:
 * <ul>
 * <li>Aparência: recalculada a cada segundo a partir do estado (§5) e sincronizada com quem vê o jogador.</li>
 * <li>Perfil de nascimento: oferecido ~10 s após entrar, enquanto não definido (uma vez por sessão).</li>
 * <li>Percepção ambiente por faculdade, a cada 2 s, só para encarnados (no plano espiritual todos veem):
 * audiência ouve; intuição recebe pressentimentos; sensibilidade sente a natureza da presença.</li>
 * <li>Comando {@code /espiritismo_mediunidade}.</li>
 * </ul>
 */
@EventBusSubscriber
public final class EventosMediunidade {
	/** Jogadores aguardando a oferta da tela de perfil (UUID → tick do mundo em que a tela é oferecida). */
	private static final Map<UUID, Long> PERFIL_PENDENTE = new ConcurrentHashMap<>();
	public static final int ATRASO_PERFIL = 200;
	public static final double RAIO_AMBIENTE = 24;

	private EventosMediunidade() {
	}

	@SubscribeEvent
	public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && !Mediunidade.perfilDefinido(p))
			PERFIL_PENDENTE.put(p.getUUID(), p.level().getGameTime() + ATRASO_PERFIL);
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
		PERFIL_PENDENTE.remove(event.getEntity().getUUID());
	}

	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level))
			return;
		int fase = (p.tickCount + p.getId()) % 20;
		if (fase == 0)
			atualizarAparencia(p);
		if (fase == 5) {
			Long quando = PERFIL_PENDENTE.get(p.getUUID());
			if (quando != null && level.getGameTime() >= quando) {
				PERFIL_PENDENTE.remove(p.getUUID());
				if (!Mediunidade.perfilDefinido(p))
					oferecerPerfil(p);
			}
		}
		if ((p.tickCount + p.getId()) % 40 == 10 && p.isAlive() && !p.isSpectator())
			percepcaoAmbiente(p, level);
	}

	// ================================================================ Aparência

	/** Recalcula a aparência (servidor) e grava se mudou (o attachment sincroniza com todos que veem o jogador). */
	public static Aparencia atualizarAparencia(Player p) {
		Aparencia a = Aparencia.de(Estados.get(p), Moralidade.get(p), p.getData(RegistroDimensao.PERTURBACAO));
		if (p.getData(RegistroMediunidade.APARENCIA) != a.ordinal())
			p.setData(RegistroMediunidade.APARENCIA, a.ordinal());
		return a;
	}

	// ================================================================ Perfil

	public static void oferecerPerfil(ServerPlayer p) {
		p.sendSystemMessage(Component.literal("Cada pessoa nasce com suas próprias tendências. Escolha como começar sua jornada, ou deixe que a vida decida.").withStyle(ChatFormatting.AQUA));
		p.sendSystemMessage(Component.literal("[Escolher perfil de nascimento]").withStyle(Style.EMPTY.withColor(ChatFormatting.GREEN).withUnderlined(true)
				.withClickEvent(new ClickEvent.RunCommand("/espiritismo_mediunidade perfil"))));
		PacketDistributor.sendToPlayer(p, new RegistroMediunidade.AbrirPerfil());
	}

	// ================================================================ Percepção ambiente (encarnados)

	private static void percepcaoAmbiente(ServerPlayer p, ServerLevel level) {
		if (Estados.noPlanoEspiritual(p) || Mediunidade.faculdades(p).isEmpty())
			return;
		EspiritoEntity maisPerto = null;
		Mediunidade.Percepcao perMaisPerto = Mediunidade.Percepcao.NENHUMA;
		double melhor = Double.MAX_VALUE;
		for (EspiritoEntity e : level.getEntitiesOfClass(EspiritoEntity.class, p.getBoundingBox().inflate(RAIO_AMBIENTE))) {
			Mediunidade.Percepcao per = Mediunidade.percepcao(p, e);
			if (per == Mediunidade.Percepcao.NENHUMA)
				continue;
			double d = p.distanceToSqr(e);
			if (d < melhor) {
				melhor = d;
				maisPerto = e;
				perMaisPerto = per;
			}
		}
		if (maisPerto == null)
			return;
		switch (perMaisPerto) {
			case VE -> {
				if (Moralidade.pronto(p, "med_exercicio", 6000))
					Mediunidade.desenvolver(p, 1); // exercício lento e disciplinado
			}
			case OUVE -> ouvir(p, level, maisPerto);
			case PRESSENTE -> pressentir(p, level, maisPerto);
			default -> {
			}
		}
	}

	/** Audiência: ouve e identifica quem fala, sem ver. Espíritos que acompanham o jogador já falam por si (Falas.falarEspirito). */
	private static void ouvir(ServerPlayer p, ServerLevel level, EspiritoEntity e) {
		if (p.getUUID().equals(e.alvo()) || !Moralidade.pronto(p, "med_audiencia", 300))
			return;
		List<String> falas = switch (e.tipo()) {
			case MENTOR -> Falas.MENTOR;
			case OBSESSOR -> Falas.OBSESSOR_SUSSURROS;
			case SOFREDOR -> Falas.SOFREDOR;
			case ZOMBETEIRO -> Falas.ZOMBETEIRO_DICAS;
			case SOCORRISTA -> Falas.SOCORRISTA;
		};
		p.sendSystemMessage(Component.literal("Você ouve, sem ver ninguém, a voz de um " + e.tipo().nome.toLowerCase() + ": ").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
				.append(Component.literal(Falas.aleatorio(falas, p.getRandom())).withStyle(e.tipo().cor, ChatFormatting.ITALIC)));
		if (e.tipo() == EspiritoEntity.Tipo.OBSESSOR || e.tipo() == EspiritoEntity.Tipo.ZOMBETEIRO)
			p.sendOverlayMessage(Component.literal("Nem toda voz é boa conselheira: examine o que ouve com a razão (LM, cap. XXIV).").withStyle(ChatFormatting.GRAY));
		else if (e.tipo() == EspiritoEntity.Tipo.SOFREDOR)
			p.sendOverlayMessage(Component.literal("Alguém sofre por perto. Uma prece (tecla B) pode ajudar.").withStyle(ChatFormatting.AQUA));
		som(p, e, e.tipo().benfeitor() ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 0.25F, e.tipo().benfeitor() ? 1.6F : 0.5F);
	}

	/** Intuição e sensibilidade: sabe-se que há algo, sem ver nem ouvir. Partículas difusas só para este jogador. */
	private static void pressentir(ServerPlayer p, ServerLevel level, EspiritoEntity e) {
		boolean sensivel = Mediunidade.tem(p, Faculdade.SENSIBILIDADE);
		if (sensivel && p.getRandom().nextInt(3) == 0) {
			double ox = (p.getRandom().nextDouble() - 0.5) * 5, oz = (p.getRandom().nextDouble() - 0.5) * 5;
			level.sendParticles(p, e.tipo().benfeitor() ? ParticleTypes.END_ROD : ParticleTypes.WHITE_ASH, false, false, e.getX() + ox, e.getY() + 1.2, e.getZ() + oz, 2, 0.6, 0.6, 0.6, 0.0);
		}
		if (!Moralidade.pronto(p, "med_pressentir", 400))
			return;
		String texto;
		ChatFormatting cor;
		if (sensivel) {
			texto = switch (e.tipo()) {
				case MENTOR, SOCORRISTA -> "Você sente uma presença serena por perto. O ambiente parece mais leve.";
				case SOFREDOR -> "Uma tristeza que não é sua passa por aqui... Talvez alguém precise de uma prece.";
				case OBSESSOR, ZOMBETEIRO -> "O ambiente parece pesado, como se alguém o observasse. Impressão não é prova: mantenha a calma.";
			};
			cor = e.tipo().benfeitor() ? ChatFormatting.AQUA : ChatFormatting.GRAY;
		} else {
			texto = switch (e.tipo()) {
				case MENTOR, SOCORRISTA -> "Uma inspiração tranquila: você não está sozinho.";
				case SOFREDOR -> "Um pressentimento: alguém por perto precisa de ajuda.";
				case OBSESSOR, ZOMBETEIRO -> "Um pressentimento: convém elevar o pensamento agora (prece: tecla B).";
			};
			cor = ChatFormatting.LIGHT_PURPLE;
		}
		p.sendOverlayMessage(Component.literal(texto).withStyle(cor, ChatFormatting.ITALIC));
	}

	private static void som(ServerPlayer p, EspiritoEntity e, net.minecraft.sounds.SoundEvent som, float volume, float tom) {
		p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(som), SoundSource.NEUTRAL, e.getX(), e.getY() + 1, e.getZ(), volume, tom, p.getRandom().nextLong()));
	}

	// ================================================================ Comando

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		String[] perfis = Arrays.stream(PerfilMediunico.values()).map(v -> v.name().toLowerCase()).toArray(String[]::new);
		event.getDispatcher().register(Commands.literal("espiritismo_mediunidade")
				.executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					info(p);
					return 1;
				})
				.then(Commands.literal("perfil").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					if (Mediunidade.perfilDefinido(p))
						Mediunidade.explicar(p, Mediunidade.perfil(p), false);
					else
						PacketDistributor.sendToPlayer(p, new RegistroMediunidade.AbrirPerfil());
					return 1;
				}))
				.then(Commands.literal("faculdades").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					for (Faculdade f : Faculdade.values()) {
						boolean tem = Mediunidade.tem(p, f);
						p.sendSystemMessage(Component.literal((tem ? "● " : "○ ") + f.nome + " — ").withStyle(tem ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY)
								.append(Component.literal(f.percebe + " Limite: " + f.naoPercebe + " (" + f.referencia + ")").withStyle(ChatFormatting.GRAY)));
					}
					return 1;
				}))
				.then(Commands.literal("admin").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
						.then(Commands.literal("definir").then(Commands.argument("alvo", EntityArgument.player()).then(Commands.argument("perfil", StringArgumentType.word())
								.suggests((c, b) -> SharedSuggestionProvider.suggest(perfis, b)).executes(ctx -> {
									ServerPlayer alvo = EntityArgument.getPlayer(ctx, "alvo");
									PerfilMediunico perfil = perfil(StringArgumentType.getString(ctx, "perfil"));
									if (perfil == null) {
										ctx.getSource().sendFailure(Component.literal("Perfil desconhecido."));
										return 0;
									}
									Mediunidade.definirPerfil(alvo, perfil, "comando de administrador", true);
									ctx.getSource().sendSuccess(() -> Component.literal(alvo.getName().getString() + ": " + Mediunidade.resumo(alvo)), true);
									return 1;
								}))))
						.then(Commands.literal("limpar").then(Commands.argument("alvo", EntityArgument.player()).executes(ctx -> {
							ServerPlayer alvo = EntityArgument.getPlayer(ctx, "alvo");
							alvo.setData(RegistroMediunidade.PERFIL, -1);
							alvo.setData(RegistroMediunidade.FACULDADES, 0);
							ctx.getSource().sendSuccess(() -> Component.literal("Perfil de " + alvo.getName().getString() + " limpo; a escolha será oferecida de novo."), true);
							return 1;
						})))
						.then(Commands.literal("desenvolvimento").then(Commands.argument("alvo", EntityArgument.player()).then(Commands.argument("valor", IntegerArgumentType.integer(0, 100))
								.executes(ctx -> {
									ServerPlayer alvo = EntityArgument.getPlayer(ctx, "alvo");
									alvo.setData(RegistroMediunidade.DESENVOLVIMENTO, IntegerArgumentType.getInteger(ctx, "valor"));
									ctx.getSource().sendSuccess(() -> Component.literal(alvo.getName().getString() + ": " + Mediunidade.resumo(alvo)), true);
									return 1;
								}))))));
	}

	@Nullable
	private static PerfilMediunico perfil(String nome) {
		try {
			return PerfilMediunico.valueOf(nome.toUpperCase());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private static void info(ServerPlayer p) {
		CondicaoEspiritual c = Estados.condicao(p);
		p.sendSystemMessage(Component.literal(Mediunidade.resumo(p)).withStyle(ChatFormatting.AQUA));
		p.sendSystemMessage(Component.literal("Condição: " + c.natureza().rotulo + " — " + c.faixa().rotulo + ". " + c.faixa().orientacao).withStyle(ChatFormatting.GRAY));
		p.sendSystemMessage(Component.literal("Aparência espiritual: " + Mediunidade.aparencia(p).rotulo() + ". Use /espiritismo_mediunidade faculdades para ver o que cada faculdade percebe.")
				.withStyle(ChatFormatting.DARK_GRAY));
	}
}
