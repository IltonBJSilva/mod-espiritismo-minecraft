package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

/**
 * Blocos que só existem na tela: o mundo salvo nunca muda. Por isso não há o que consertar se o jogo cair, o chunk descarregar ou o
 * mundo fechar no meio; e, se alguém mexer no bloco de verdade, vale o que a pessoa fez. Para o servidor a luz e o chão continuam
 * os de sempre (nenhum monstro nasce por causa de um apagão). Restaurar é só mostrar de novo o que está lá.
 */
@EventBusSubscriber
public final class Falsos {
	/** {@code real}: o que havia quando o disfarce começou. */
	private record Falso(BlockState real, BlockState visto, String dono) {
	}

	private static final Map<ServerLevel, Map<Long, Map<BlockPos, Falso>>> MUNDOS = new HashMap<>();
	/** Quem clicou por perto recebe o bloco real de volta do jogo: mostra outra vez logo depois. */
	private static final Map<UUID, BlockPos> CLIQUES = new HashMap<>();

	private Falsos() {
	}

	/** Mostra {@code visto} em {@code pos} até {@link #tirar}. O chunk precisa estar carregado. */
	public static void por(ServerLevel l, BlockPos pos, BlockState visto, String dono) {
		BlockPos p = pos.immutable();
		Map<BlockPos, Falso> m = MUNDOS.computeIfAbsent(l, k -> new HashMap<>()).computeIfAbsent(ChunkPos.pack(p), k -> new HashMap<>());
		Falso f = m.get(p);
		if (f != null && f.visto == visto && f.dono.equals(dono))
			return;
		m.put(p, new Falso(f == null ? l.getBlockState(p) : f.real, visto, dono));
		enviar(l, p, visto);
	}

	/** Volta a mostrar o que está no mundo. */
	public static void tirar(ServerLevel l, BlockPos p) {
		Map<Long, Map<BlockPos, Falso>> w = MUNDOS.get(l);
		Map<BlockPos, Falso> m = w == null ? null : w.get(ChunkPos.pack(p));
		if (m == null || m.remove(p) == null)
			return;
		if (m.isEmpty())
			w.remove(ChunkPos.pack(p));
		if (l.isLoaded(p))
			enviar(l, p, l.getBlockState(p));
	}

	/** Tira tudo o que é de {@code dono}. */
	public static void tirarTodos(ServerLevel l, String dono) {
		Map<Long, Map<BlockPos, Falso>> w = MUNDOS.get(l);
		if (w == null)
			return;
		for (Iterator<Map<BlockPos, Falso>> i = w.values().iterator(); i.hasNext();) {
			Map<BlockPos, Falso> m = i.next();
			m.entrySet().removeIf(e -> {
				if (!e.getValue().dono.equals(dono))
					return false;
				if (l.isLoaded(e.getKey()))
					enviar(l, e.getKey(), l.getBlockState(e.getKey()));
				return true;
			});
			if (m.isEmpty())
				i.remove();
		}
	}

	/** O que se vê em {@code p}, ou null se é o bloco de verdade. */
	public static @Nullable BlockState visto(ServerLevel l, BlockPos p) {
		Map<Long, Map<BlockPos, Falso>> w = MUNDOS.get(l);
		Falso f = w == null ? null : w.getOrDefault(ChunkPos.pack(p), Map.of()).get(p);
		return f == null ? null : f.visto;
	}

	public static int quantos(ServerLevel l, String dono) {
		return (int) MUNDOS.getOrDefault(l, Map.of()).values().stream().flatMap(m -> m.values().stream()).filter(f -> f.dono.equals(dono)).count();
	}

	private static void enviar(ServerLevel l, BlockPos p, BlockState s) {
		var pacote = new ClientboundBlockUpdatePacket(p, s);
		for (ServerPlayer j : l.getChunkSource().chunkMap.getPlayers(ChunkPos.containing(p), false))
			j.connection.send(pacote);
	}

	/** Quem trocou o bloco de verdade manda: o disfarce sai e fica o que a pessoa fez. */
	public static void conferir(ServerLevel l) {
		Map<Long, Map<BlockPos, Falso>> w = MUNDOS.get(l);
		if (w == null)
			return;
		for (Iterator<Map<BlockPos, Falso>> i = w.values().iterator(); i.hasNext();) {
			Map<BlockPos, Falso> m = i.next();
			if (!l.isLoaded(m.keySet().iterator().next()))
				continue;
			m.entrySet().removeIf(e -> {
				BlockState s = l.getBlockState(e.getKey());
				if (s.getBlock() == e.getValue().real.getBlock())
					return false;
				enviar(l, e.getKey(), s);
				return true;
			});
			if (m.isEmpty())
				i.remove();
		}
	}

	@SubscribeEvent
	public static void aoPassar(LevelTickEvent.Post e) {
		if (!(e.getLevel() instanceof ServerLevel l))
			return;
		if (l.getGameTime() % 10 == 4)
			conferir(l);
		if (!CLIQUES.isEmpty() && l.getGameTime() % 5 == 0)
			for (ServerPlayer p : l.players()) {
				BlockPos c = CLIQUES.remove(p.getUUID());
				if (c != null)
					for (BlockPos q : BlockPos.betweenClosed(c.offset(-1, -1, -1), c.offset(1, 1, 1))) {
						BlockState s = visto(l, q);
						if (s != null)
							p.connection.send(new ClientboundBlockUpdatePacket(q.immutable(), s));
					}
			}
	}

	@SubscribeEvent
	public static void aoMandarChunk(ChunkWatchEvent.Sent e) {
		Map<Long, Map<BlockPos, Falso>> w = MUNDOS.get(e.getLevel());
		if (w != null)
			w.getOrDefault(e.getPos().pack(), Map.of()).forEach((p, f) -> e.getPlayer().connection.send(new ClientboundBlockUpdatePacket(p, f.visto)));
	}

	private static void clique(PlayerInteractEvent e) {
		if (e.getEntity() instanceof ServerPlayer p && MUNDOS.containsKey(p.level()))
			CLIQUES.put(p.getUUID(), e.getPos().immutable());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
	public static void aoClicar(PlayerInteractEvent.RightClickBlock e) {
		clique(e);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
	public static void aoBater(PlayerInteractEvent.LeftClickBlock e) {
		clique(e);
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent e) {
		CLIQUES.remove(e.getEntity().getUUID());
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		MUNDOS.clear();
		CLIQUES.clear();
	}
}
