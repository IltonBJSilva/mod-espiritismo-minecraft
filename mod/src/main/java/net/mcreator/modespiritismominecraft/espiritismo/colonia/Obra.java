package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.core.BlockPos;

import java.util.concurrent.CompletableFuture;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.HashMap;

/**
 * Mudança de Nosso Lar em mundos que já existiam: os chunks gravados com um traçado antigo (ou antes de haver cidade) são
 * trocados pelos do traçado atual quando carregam. Cada chunk é trocado INTEIRO, num tick só, o mais perto dos jogadores
 * primeiro; o desenho é feito fora da thread do servidor e a escrita respeita um orçamento por tick. Como a versão fica
 * gravada no próprio chunk, não há progresso a salvar: o que não foi trocado hoje é trocado quando carregar de novo.
 */
public final class Obra {
	/** Orçamento por tick, em milissegundos (comando /colonia orcamento). Um chunk é sempre terminado, mesmo que passe. */
	public static volatile int orcamentoPadraoMs = 6;
	private static final int ADIANTADOS = 8;

	private final ServerLevel level;
	private final BlockPos origem;
	private final LinkedHashSet<Long> pendentes = new LinkedHashSet<>();
	private final Map<Long, CompletableFuture<Cidade.Quadra>> desenhos = new HashMap<>();
	private int convertidos;
	public long operacoes, nanosMaxTick, orcamentoNanos = orcamentoPadraoMs * 1_000_000L;

	public Obra(ServerLevel level, BlockPos origem) {
		this.level = level;
		this.origem = origem.immutable();
	}

	public ServerLevel level() {
		return level;
	}

	/** Chunks já trocados desde que o servidor abriu. */
	public int indice() {
		return convertidos;
	}

	public int total() {
		return convertidos + pendentes.size();
	}

	public int porcentagem() {
		return total() == 0 ? 100 : (int) (100L * convertidos / total());
	}

	public boolean concluida() {
		return pendentes.isEmpty();
	}

	/** O chunk ainda mostra um traçado antigo? */
	public boolean falta(LevelChunk c) {
		return GeracaoColonia.toca(origem, c.getPos().x(), c.getPos().z()) && c.getData(RegistroColonia.VERSAO_CHUNK) < LayoutColonia.VERSAO;
	}

	/** Chunk carregado (chamado no evento de carga: aqui só se anota). */
	public void anotar(LevelChunk c) {
		if (falta(c))
			pendentes.add(c.getPos().pack());
	}

	/** Descarregou de vez: volta a ser anotado quando carregar. (Só sair de alcance não tira da lista: não há novo evento de carga.) */
	void esquecer(LevelChunk c) {
		pendentes.remove(c.getPos().pack());
		desenhos.remove(c.getPos().pack());
	}

	private LevelChunk vivo(long l) {
		return level.getChunkSource().getChunkNow(ChunkPos.getX(l), ChunkPos.getZ(l));
	}

	public void tick() {
		if (pendentes.isEmpty())
			return;
		long t0 = System.nanoTime();
		List<Long> ordem = pendentes.stream().filter(l -> vivo(l) != null).sorted(java.util.Comparator.comparingLong(this::distancia)).limit(ADIANTADOS).toList();
		for (long l : ordem) {
			desenhos.computeIfAbsent(l, k -> CompletableFuture.supplyAsync(() -> desenho(ChunkPos.getX(l), ChunkPos.getZ(l)), Util.backgroundExecutor()));
		}
		for (long l : ordem) {
			CompletableFuture<Cidade.Quadra> f = desenhos.get(l);
			if (f == null || !f.isDone())
				continue;
			converter(vivo(l), f.join());
			if (System.nanoTime() - t0 > orcamentoNanos)
				break;
		}
		nanosMaxTick = Math.max(nanosMaxTick, System.nanoTime() - t0);
	}

	private long distancia(long l) {
		long melhor = Long.MAX_VALUE;
		for (ServerPlayer p : level.players()) {
			long dx = p.chunkPosition().x() - ChunkPos.getX(l), dz = p.chunkPosition().z() - ChunkPos.getZ(l);
			melhor = Math.min(melhor, dx * dx + dz * dz);
		}
		return melhor;
	}

	private Cidade.Quadra desenho(int cx, int cz) {
		return Cidade.quadra((cx << 4) - origem.getX(), (cz << 4) - origem.getZ());
	}

	/** Troca já o chunk (se for preciso), carregando-o. Usado antes de alguém chegar ali. */
	public void agora(int cx, int cz) {
		if (!GeracaoColonia.toca(origem, cx, cz))
			return;
		LevelChunk c = level.getChunk(cx, cz);
		if (falta(c)) {
			CompletableFuture<Cidade.Quadra> f = desenhos.get(c.getPos().pack());
			converter(c, f != null ? f.join() : desenho(cx, cz));
		}
	}

	private void converter(LevelChunk c, Cidade.Quadra q) {
		long l = c.getPos().pack();
		pendentes.remove(l);
		desenhos.remove(l);
		if (!falta(c))
			return;
		GeracaoColonia.Vivo w = new GeracaoColonia.Vivo(level, c);
		GeracaoColonia.aplicar(c, origem, q, w, null, true);
		c.setData(RegistroColonia.VERSAO_CHUNK, LayoutColonia.VERSAO);
		c.markUnsaved();
		operacoes += w.escritos;
		convertidos++;
		reenviar(level, c);
		// Quem estava onde nasceu uma parede sobe para o primeiro lugar livre.
		AABB area = new AABB(c.getPos().getMinBlockX(), level.getMinY(), c.getPos().getMinBlockZ(), c.getPos().getMaxBlockX() + 1, level.getMaxY(), c.getPos().getMaxBlockZ() + 1);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area))
			EventosColonia.desencalhar(e);
	}

	static void reenviar(ServerLevel level, LevelChunk c) {
		var pacote = new ClientboundLevelChunkWithLightPacket(c, level.getLightEngine(), null, null);
		for (ServerPlayer p : level.getChunkSource().chunkMap.getPlayers(c.getPos(), false))
			p.connection.send(pacote);
	}
}
