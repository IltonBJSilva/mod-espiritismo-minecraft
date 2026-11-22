package net.mcreator.modespiritismominecraft.espiritismo.seguranca;

import com.mojang.brigadier.context.CommandContext;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.populacao.MoradorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Resgates;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.EventosColonia;

import java.util.UUID;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Eventos da área "estabilidade": vigilância pós-teleporte e resgate do void, memória do último ponto seguro e o
 * comando de operador {@code /espiritismo_admin} (entidades temporárias órfãs, teleporte de recuperação, config).
 */
@EventBusSubscriber
public final class EventosSeguranca {
	/** Recarga do resgate do void por jogador (tick do mundo). */
	private static final Map<UUID, Long> ULTIMO_RESGATE = new HashMap<>();

	private EventosSeguranca() {
	}

	// ================================================================ Vigilância (tick do jogador)

	@SubscribeEvent
	public static void tickJogador(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel level))
			return;
		long agora = level.getGameTime();
		TeleporteSeguro.Guarda g = TeleporteSeguro.GUARDAS.get(p.getUUID());
		if (g != null && (agora > g.ate() || g.dim() != level.dimension())) {
			TeleporteSeguro.GUARDAS.remove(p.getUUID());
			g = null;
		}
		if (p.getY() < level.getMinY() - 2 && !p.isSpectator() && !p.getAbilities().flying) {
			boolean planoEspiritual = level.dimension() == Planos.NOSSO_LAR || level.dimension() == Planos.UMBRAL;
			if (g != null || ConfigEspiritismo.resgatarDoVoid() && planoEspiritual)
				resgatarDoVoid(p, level, g);
			return;
		}
		// A cada 2 s, em chão firme, lembra o último ponto seguro daquela dimensão (fallback 5).
		if (p.tickCount % 40 == 0 && p.onGround() && !p.isInWater() && !p.isPassenger() && TeleporteSeguro.seguro(level, p.blockPosition()))
			TeleporteSeguro.lembrar(p, level.dimension(), p.blockPosition());
	}

	/** Leva quem caiu abaixo do mundo ao ponto da guarda, ao último ponto seguro ou à chegada da dimensão. */
	static boolean resgatarDoVoid(ServerPlayer p, ServerLevel level, TeleporteSeguro.Guarda g) {
		long agora = level.getGameTime();
		Long ult = ULTIMO_RESGATE.get(p.getUUID());
		if (ult != null && agora - ult < 20)
			return false;
		ULTIMO_RESGATE.put(p.getUUID(), agora);
		BlockPos alvo = g != null ? g.pos() : TeleporteSeguro.ultimoSeguro(p, level.dimension());
		if (alvo == null)
			alvo = TeleporteSeguro.chegadaRegistrada(level);
		boolean ok = TeleporteSeguro.teleportar(p, level, alvo, "resgate do void");
		if (ok)
			p.sendSystemMessage(Component.literal("Você foi amparado antes de se perder no vazio e levado a um local seguro.").withStyle(ChatFormatting.AQUA));
		return ok;
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
		TeleporteSeguro.GUARDAS.remove(event.getEntity().getUUID());
		ULTIMO_RESGATE.remove(event.getEntity().getUUID());
	}

	// ================================================================ Entidades temporárias órfãs

	/** Categoria de uma entidade temporária do mod (ou null se não for temporária). */
	static String temporaria(Entity e) {
		if (e.entityTags().contains(Resgates.TAG_TEMP))
			return "socorrista_temporario";
		if (e.getType() == EntityType.BLOCK_DISPLAY && e.entityTags().contains(EventosColonia.TAG_ASSENTO))
			return "assento";
		if (e instanceof MoradorEntity m && m.temporario())
			return "morador_generico";
		if (e instanceof EspiritoEntity esp && esp.expiraEm() >= 0)
			return "espirito_temporario";
		return null;
	}

	/** Uma temporária é órfã quando ninguém mais depende dela (dono offline, resgate encerrado, assento vazio, expirada...). */
	static boolean orfa(Entity e, MinecraftServer server) {
		String cat = temporaria(e);
		if (cat == null)
			return false;
		long agora = e.level().getGameTime();
		switch (cat) {
			case "assento":
				return e.getPassengers().isEmpty();
			case "morador_generico": {
				Player perto = e.level().getNearestPlayer(e, MoradorEntity.RAIO_DESPAWN);
				return perto == null;
			}
			default: {
				EspiritoEntity esp = e instanceof EspiritoEntity x ? x : null;
				if (esp != null && esp.expiraEm() >= 0 && agora >= esp.expiraEm())
					return true;
				UUID dono = esp == null ? null : esp.alvo();
				ServerPlayer p = dono == null ? null : server.getPlayerList().getPlayer(dono);
				if (p == null)
					return true;
				if (cat.equals("socorrista_temporario"))
					return Resgates.fase(p) == Resgates.NENHUM;
				return p.level() != e.level() || p.distanceTo(e) > ConfigEspiritismo.distanciaSimulacao() * 2;
			}
		}
	}

	/** Contagem por dimensão: total do mod, por tipo, temporárias e órfãs. */
	public record Contagem(String dimensao, int total, Map<String, Integer> porTipo, Map<String, Integer> temporarias, int orfas) {
	}

	public static List<Contagem> contar(MinecraftServer server) {
		List<Contagem> r = new ArrayList<>();
		for (ServerLevel l : server.getAllLevels()) {
			int total = 0, orfas = 0;
			Map<String, Integer> tipos = new TreeMap<>(), temp = new TreeMap<>();
			for (Entity e : l.getAllEntities()) {
				String cat = temporaria(e);
				boolean doMod = ConfigEspiritismo.doMod(e);
				if (!doMod && cat == null)
					continue;
				if (doMod) {
					total++;
					tipos.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(), 1, Integer::sum);
				}
				if (cat != null) {
					temp.merge(cat, 1, Integer::sum);
					if (orfa(e, server))
						orfas++;
				}
			}
			r.add(new Contagem(l.dimension().identifier().toString(), total, tipos, temp, orfas));
		}
		return r;
	}

	/** Remove as temporárias órfãs de todos os níveis. Devolve quantas foram removidas. */
	public static int limparOrfas(MinecraftServer server) {
		List<Entity> remover = new ArrayList<>();
		for (ServerLevel l : server.getAllLevels())
			for (Entity e : l.getAllEntities())
				if (orfa(e, server))
					remover.add(e);
		for (Entity e : remover) {
			e.ejectPassengers();
			e.discard();
		}
		return remover.size();
	}

	// ================================================================ Comando /espiritismo_admin (operador)

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("espiritismo_admin").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
				.then(Commands.literal("entidades").then(Commands.literal("contar").executes(EventosSeguranca::cmdContar))
						.then(Commands.literal("limpar").executes(ctx -> {
							int n = limparOrfas(ctx.getSource().getServer());
							ctx.getSource().sendSuccess(() -> Component.literal(n + " entidade(s) temporária(s) órfã(s) removida(s)."), true);
							return n;
						})))
				.then(Commands.literal("teleporte").then(Commands.literal("ultimo_seguro").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					ServerLevel level = (ServerLevel) p.level();
					BlockPos alvo = TeleporteSeguro.ultimoSeguro(p, level.dimension());
					if (alvo == null)
						alvo = TeleporteSeguro.chegadaRegistrada(level);
					if (alvo == null)
						alvo = TeleporteSeguro.spawnDaDimensao(level);
					boolean ok = TeleporteSeguro.teleportar(p, level, alvo, "comando ultimo_seguro");
					if (ok)
						ctx.getSource().sendSuccess(() -> Component.literal("Levado ao último local seguro conhecido."), false);
					return ok ? 1 : 0;
				})).then(Commands.literal("verificar").executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					ServerLevel level = (ServerLevel) p.level();
					boolean seguro = TeleporteSeguro.seguro(level, p.blockPosition());
					BlockPos ult = TeleporteSeguro.ultimoSeguro(p, level.dimension());
					ctx.getSource().sendSuccess(() -> Component.literal("Posição " + p.blockPosition().toShortString() + (seguro ? " é segura" : " NÃO é segura") + ". Último ponto seguro aqui: "
							+ (ult == null ? "nenhum" : ult.toShortString())), false);
					return seguro ? 1 : 0;
				})))
				.then(Commands.literal("config").executes(ctx -> {
					CommandSourceStack s = ctx.getSource();
					s.sendSuccess(() -> Component.literal("Teleporte: raio " + ConfigEspiritismo.raioBuscaTeleporte() + ", chunks síncronos " + ConfigEspiritismo.chunksSincronosTeleporte()
							+ ", plataforma " + ConfigEspiritismo.criarPlataforma() + " (Terra: " + ConfigEspiritismo.plataformaNaTerra() + "), resgate do void " + ConfigEspiritismo.resgatarDoVoid())
							.withStyle(ChatFormatting.GRAY), false);
					for (ServerLevel l : s.getServer().getAllLevels())
						s.sendSuccess(() -> Component.literal(l.dimension().identifier() + ": limite " + ConfigEspiritismo.limiteDimensao(l.dimension()) + ", densidade "
								+ ConfigEspiritismo.densidade(l.dimension())).withStyle(ChatFormatting.GRAY), false);
					s.sendSuccess(() -> Component.literal("Região: raio " + ConfigEspiritismo.raioRegiao() + ", máximo " + ConfigEspiritismo.limiteRegiao() + ". Arquivo: <mundo>/serverconfig/"
							+ "mod_espiritismo_minecraft-server.toml").withStyle(ChatFormatting.GRAY), false);
					return 1;
				})));
	}

	private static int cmdContar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack s = ctx.getSource();
		int orfas = 0;
		for (Contagem c : contar(s.getServer())) {
			orfas += c.orfas();
			s.sendSuccess(() -> Component.literal(c.dimensao() + ": " + c.total() + " entidade(s) do mod (limite " + ConfigEspiritismo.limiteDimensao(
					net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.Identifier.parse(c.dimensao()))) + ")")
					.withStyle(ChatFormatting.GOLD), false);
			if (!c.porTipo().isEmpty())
				s.sendSuccess(() -> Component.literal("  por tipo: " + c.porTipo()).withStyle(ChatFormatting.GRAY), false);
			if (!c.temporarias().isEmpty())
				s.sendSuccess(() -> Component.literal("  temporárias: " + c.temporarias() + " · órfãs: " + c.orfas()).withStyle(ChatFormatting.GRAY), false);
		}
		int total = orfas;
		s.sendSuccess(() -> Component.literal(total == 0 ? "Nenhuma entidade temporária órfã." : total + " órfã(s). Use /espiritismo_admin entidades limpar para removê-las.")
				.withStyle(total == 0 ? ChatFormatting.GREEN : ChatFormatting.YELLOW), false);
		return total;
	}

	/** Resgate do void com a guarda atual do jogador (testes e administração). */
	public static boolean resgatarDoVoidPublico(ServerPlayer p, ServerLevel level) {
		ULTIMO_RESGATE.remove(p.getUUID());
		TeleporteSeguro.Guarda g = TeleporteSeguro.GUARDAS.get(p.getUUID());
		return resgatarDoVoid(p, level, g != null && g.dim() == level.dimension() ? g : null);
	}
}
