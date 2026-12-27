package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.npc.Falas;
import net.mcreator.modespiritismominecraft.espiritismo.npc.Atendimentos;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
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
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Eventos (servidor) da mediunidade e da aparência:
 * <ul>
 * <li>Aparência: recalculada a cada segundo a partir do estado (§5) e sincronizada com quem vê o jogador.</li>
 * <li>Perfil de nascimento: oferecido ~10 s após entrar, enquanto não definido (uma vez por sessão).</li>
 * <li>Percepção ambiente por faculdade, a cada 2 s, só para encarnados (no plano espiritual todos veem): a audiência ouve
 * a voz; a sensibilidade tem uma impressão suave ou angustiosa. Quem não tem nenhuma não recebe nada.</li>
 * <li>Escuta: quem ouve Espíritos agacha e fica em silêncio para conversar com uma voz.</li>
 * <li>Pensamentos de todo encarnado ({@link Pensamentos}).</li>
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
		if (!(event.getEntity() instanceof ServerPlayer p))
			return;
		// Mundos antigos: a escrita não traz pressentimento de Espírito no dia a dia.
		if (Mediunidade.perfil(p) == PerfilMediunico.ESCREVENTE)
			p.setData(RegistroMediunidade.FACULDADES, p.getData(RegistroMediunidade.FACULDADES) & ~Faculdade.INTUICAO.bit());
		if (!Mediunidade.perfilDefinido(p))
			PERFIL_PENDENTE.put(p.getUUID(), p.level().getGameTime() + ATRASO_PERFIL);
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
		PERFIL_PENDENTE.remove(event.getEntity().getUUID());
		QUIETO.remove(event.getEntity().getUUID());
		VIA.remove(event.getEntity().getUUID());
	}

	/** Quem podia ver Espíritos na última conferência. */
	private static final Map<UUID, Boolean> VIA = new ConcurrentHashMap<>();

	/** Mudou de faculdade, de estado ou de chave de teste: os Espíritos em volta chegam ou somem na hora. */
	static void reverEspiritos(ServerPlayer p) {
		boolean v = Mediunidade.emEspirito(p) || Mediunidade.verTodos(p) || Mediunidade.tem(p, Faculdade.VIDENCIA);
		Boolean antes = VIA.put(p.getUUID(), v);
		if (antes != null && antes != v)
			p.level().getChunkSource().move(p);
	}

	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level))
			return;
		int fase = (p.tickCount + p.getId()) % 20;
		if (fase == 0) {
			atualizarAparencia(p);
			reverEspiritos(p);
		}
		if (fase == 12) {
			Pensamentos.passar(p);
			escutar(p, level);
		}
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

	/** Uma pessoa pode ter mais de uma faculdade: cada uma percebe por si, e nenhuma dá o que é da outra. */
	private static void percepcaoAmbiente(ServerPlayer p, ServerLevel level) {
		boolean ve = Mediunidade.tem(p, Faculdade.VIDENCIA), ouve = Mediunidade.tem(p, Faculdade.AUDIENCIA), sente = Mediunidade.tem(p, Faculdade.SENSIBILIDADE);
		if (!ve && !ouve && !sente || Mediunidade.emEspirito(p))
			return;
		Entity visto = null, voz = null, presenca = null;
		List<Entity> perto = level.getEntities(p, p.getBoundingBox().inflate(RAIO_AMBIENTE), Mediunidade::ehEspirito);
		perto.sort(Comparator.comparingDouble(p::distanceToSqr));
		for (Entity e : perto) {
			if (ve && visto == null && Mediunidade.ve(p, e))
				visto = e;
			if (ouve && voz == null && Mediunidade.ouve(p, e) && !(e instanceof Player) && !(e instanceof EspiritoEntity s && p.getUUID().equals(s.alvo())))
				voz = e; // quem acompanha a pessoa já fala por si (Falas.falarEspirito)
			if (sente && presenca == null && Mediunidade.sente(p, e))
				presenca = e;
		}
		if ((visto != null || voz != null || presenca != null) && Moralidade.pronto(p, "med_exercicio", 6000))
			Mediunidade.desenvolver(p, 1); // exercício lento e disciplinado
		if (voz != null)
			ouvir(p, voz);
		else if (presenca != null)
			sentir(p, presenca);
	}

	/** Audiência: só a voz. De quem é, quem ouve é que julga, pelo que ela diz (LM, itens 165 e 262). */
	private static void ouvir(ServerPlayer p, Entity e) {
		if (!Moralidade.pronto(p, "med_audiencia", 300))
			return;
		String fala = e instanceof EspiritoEntity s ? Falas.aleatorio(switch (s.tipo()) {
			case MENTOR -> Falas.MENTOR;
			case OBSESSOR -> Falas.OBSESSOR_SUSSURROS;
			case SOFREDOR -> Falas.SOFREDOR;
			case ZOMBETEIRO -> Falas.ZOMBETEIRO_DICAS;
			case SOCORRISTA -> Falas.SOCORRISTA;
		}, p.getRandom()) : null;
		p.sendOverlayMessage(fala == null ? Component.literal("Você ouve uma voz mansa aqui perto. Agache e escute em silêncio.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
				: Component.literal("Uma voz: ").withStyle(ChatFormatting.GRAY).append(Component.literal(fala).withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC)));
		Sinais.som(p, e.position().add(0, 1, 0), suave(e) ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.NEUTRAL, 0.25F, suave(e) ? 1.6F : 0.5F);
	}

	/** Sensibilidade: só a impressão, suave ou angustiosa (LM, item 164). Nem quem é, nem o que quer, nem de que lado está. */
	private static void sentir(ServerPlayer p, Entity e) {
		if (Moralidade.pronto(p, "med_pressentir", 400))
			p.sendOverlayMessage(Component.literal(impressao(e)).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC));
	}

	static String impressao(Entity e) {
		return suave(e) ? "Um arrepio leve e bom. Você sente que há alguém aqui." : "Um aperto no peito, sem motivo. Você sente que há alguém aqui.";
	}

	/** A impressão que o Espírito causa é boa? */
	private static boolean suave(Entity e) {
		return e instanceof EspiritoEntity s ? s.tipo().benfeitor() : !(e instanceof Player x) || Perturbacao.get(x) < Perturbacao.LIMIAR_PERTURBADO;
	}

	// ================================================================ Escutar

	public static final double ESCUTA = 7;
	private static final Map<UUID, Vec3> QUIETO = new ConcurrentHashMap<>();

	/** Quem ouve Espíritos conversa sem ver ninguém: agacha, fica em silêncio por um instante e a voz mais próxima responde. */
	private static void escutar(ServerPlayer p, ServerLevel level) {
		if (!Mediunidade.tem(p, Faculdade.AUDIENCIA) || Mediunidade.emEspirito(p) || !p.isShiftKeyDown()) {
			QUIETO.remove(p.getUUID());
			return;
		}
		Vec3 antes = QUIETO.put(p.getUUID(), p.position());
		if (antes != null && antes.distanceToSqr(p.position()) < 0.01)
			escutarAgora(p);
	}

	/** A voz mais próxima responde. Devolve false se não há nenhuma, ou se ela acabou de falar. */
	public static boolean escutarAgora(ServerPlayer p) {
		if (!Mediunidade.tem(p, Faculdade.AUDIENCIA))
			return false;
		List<Entity> v = p.level().getEntities(p, p.getBoundingBox().inflate(ESCUTA),
				e -> (e instanceof EspiritoEntity || e instanceof FiguraEntity f && f.temPapel()) && Mediunidade.ehEspirito(e) && Mediunidade.ouve(p, e));
		if (v.isEmpty() || !Moralidade.pronto(p, "med_escuta", 160))
			return false;
		v.sort(Comparator.comparingDouble(p::distanceToSqr));
		Entity e = v.getFirst();
		if (e instanceof FiguraEntity f)
			f.atender(p);
		else
			Atendimentos.conversar(p, (EspiritoEntity) e);
		return true;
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
					PacketDistributor.sendToPlayer(p, new RegistroMediunidade.AbrirPerfil()); // com o perfil já definido, a tela só explica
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
