package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EventosMundo;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Vida nas cidades grandes: boas-vindas, nome da rua, ruas sem monstros e o comando {@code /cidades}. */
@EventBusSubscriber
public final class EventosMetropole {
	/** Quantas cidades grandes o jogador já conheceu. */
	public static final String CIDADES = "metro_cidades", ESTRADA = "metro_estrada";
	private static final Map<UUID, String> ONDE = new HashMap<>();

	private EventosMetropole() {
	}

	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post e) {
		if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 0)
			verificar(p);
	}

	/** Público para os testes. */
	public static void verificar(ServerPlayer p) {
		ServerLevel l = p.level();
		if (Metropoles.malha(l) == null) {
			ONDE.remove(p.getUUID());
			return;
		}
		Malha.Cidade c = Metropoles.em(l, p.blockPosition());
		String rua = c == null ? "" : ruaEm(c, p.getBlockX(), p.getBlockZ());
		String antes = ONDE.getOrDefault(p.getUUID(), "");
		String agora = c == null ? "" : c.nome() + "|" + (rua.isEmpty() && antes.startsWith(c.nome() + "|") ? antes.substring(c.nome().length() + 1) : rua);
		ONDE.put(p.getUUID(), agora);
		if (c == null)
			return;
		if (!antes.startsWith(c.nome() + "|")) {
			if (DadosNarrativa.marcar(p, "metro:" + c.rx() + ":" + c.rz())) {
				DadosNarrativa.somar(p, CIDADES, 1);
				p.sendSystemMessage(Component.literal("Você conheceu " + c.nome() + (c.metropole() ? ", uma metrópole. " : ". ")).withStyle(ChatFormatting.GOLD)
						.append(Component.literal("Há centros espíritas, livraria, casa da sopa e hospital. O Livro de Missões mostra onde fica cada um.").withStyle(ChatFormatting.YELLOW)));
			}
			EventosMundo.entrouNaCidade(p, c.nome());
		} else if (!agora.equals(antes) && !rua.isEmpty())
			p.sendOverlayMessage(Component.literal(rua).withStyle(ChatFormatting.WHITE));
	}

	/** Nome da rua em que o ponto está; vazio dentro dos quarteirões e nos cruzamentos. */
	public static String ruaEm(Malha.Cidade c, int x, int z) {
		Urbanismo u = Urbanismo.de(c);
		int a = u.u(x) + Urbanismo.MEIA_RUA, b = u.v(z) + Urbanismo.MEIA_RUA;
		boolean v = Math.floorMod(a, Urbanismo.QUADRA) < 16, h = Math.floorMod(b, Urbanismo.QUADRA) < 16;
		return v == h ? "" : u.nomeDaRua(v, Math.floorDiv(v ? a : b, Urbanismo.QUADRA));
	}

	/** Rua iluminada e movimentada: nada de monstro surgindo sozinho na superfície da cidade. Cavernas seguem como sempre. */
	@SubscribeEvent
	public static void aoSurgir(MobSpawnEvent.PositionCheck e) {
		MobCategory tipo = e.getEntity().getType().getCategory();
		// Nem monstro na rua, nem rebanho nascendo no meio do quarteirão.
		if (!(e.getSpawnType() == EntitySpawnReason.NATURAL && tipo == MobCategory.MONSTER || e.getSpawnType() == EntitySpawnReason.CHUNK_GENERATION && tipo == MobCategory.CREATURE) || !ConfigMetropole.semMonstros())
			return;
		ServerLevel l = e.getLevel().getLevel();
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.em(e.getX(), e.getZ(), 0);
		Integer piso = c == null ? null : m.pisoPronto(c);
		if (piso != null && e.getY() >= piso - 1 && Metropoles.em(l, BlockPos.containing(e.getX(), e.getY(), e.getZ())) != null)
			e.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("cidades").executes(ctx -> {
			ServerPlayer p = ctx.getSource().getPlayerOrException();
			if (!Moralidade.pronto(p, "cmd_cidades", 20))
				return 0;
			List<Malha.Cidade> perto = Metropoles.perto(p.level(), p.blockPosition());
			if (perto.isEmpty()) {
				p.sendSystemMessage(Component.literal("Não há cidade grande por perto.").withStyle(ChatFormatting.GRAY));
				return 0;
			}
			p.sendSystemMessage(Component.literal("Cidades grandes mais próximas:").withStyle(ChatFormatting.GOLD));
			for (Malha.Cidade c : perto.subList(0, Math.min(5, perto.size()))) {
				BlockPos g = Metropoles.entrada(p.level(), c, p.blockPosition());
				p.sendSystemMessage(Component.literal("• " + c.nome() + (c.metropole() ? " (metrópole)" : "")).withStyle(ChatFormatting.YELLOW)
						.append(Component.literal(": entrada em x " + g.getX() + ", z " + g.getZ() + Jornada.direcao(p, g.getCenter())).withStyle(ChatFormatting.WHITE)));
			}
			return perto.size();
		}));
	}
}
