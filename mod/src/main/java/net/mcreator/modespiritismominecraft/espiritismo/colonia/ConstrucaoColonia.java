package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.HashMap;

/**
 * Ponto de entrada de Nosso Lar. Na dimensão Nosso Lar a cidade nasce com o terreno ({@link GeracaoColonia}); aqui se
 * decide onde fica o centro, guardam-se os pontos nomeados e trocam-se os chunks de mundos antigos ({@link Obra}).
 * Fora dela (testes, comando de administrador) só se constroem as zonas essenciais.
 */
public final class ConstrucaoColonia {
	private static final Map<ResourceKey<Level>, Obra> OBRAS = new ConcurrentHashMap<>();

	private ConstrucaoColonia() {
	}

	// ================================================================ Abertura do mundo

	/**
	 * A dimensão acabou de abrir, antes de gerar qualquer chunk: fixa o centro. Mundos com cidade antiga mantêm o centro e a
	 * altura do chão que tinham.
	 */
	static void aoAbrir(ServerLevel level) {
		if (level.dimension() != Planos.NOSSO_LAR)
			return;
		RegistroColonia.EstadoObra estado = level.getData(RegistroColonia.OBRA);
		BlockPos origem;
		if (estado.existe())
			origem = BlockPos.of(estado.origem());
		else {
			// Save muito antigo (antes de haver traçado): a praça marca o centro. Mundo novo: (0, 0).
			Long praca = level.getData(RegistroDimensao.PONTOS).get("praca");
			BlockPos c = praca == null ? BlockPos.ZERO : BlockPos.of(praca);
			origem = new BlockPos(c.getX(), PlanoColonia.alturaDaCidade(level, c.getX(), c.getZ()), c.getZ());
		}
		if (estado.versao() != LayoutColonia.VERSAO) {
			ModEspiritismoMinecraftMod.LOGGER.info("[Colonia] Nosso Lar: traçado v{} → v{}, centro {}", estado.versao(), LayoutColonia.VERSAO, origem);
			level.setData(RegistroColonia.OBRA, new RegistroColonia.EstadoObra(LayoutColonia.VERSAO, origem.asLong(), 0, true));
		}
		GeracaoColonia.definirOrigem(level, origem);
		level.setData(RegistroColonia.CENTRO, origem);
		OBRAS.put(level.dimension(), new Obra(level, origem));
		Util.backgroundExecutor().execute(Cidade::aquecer);
	}

	/** Pontos nomeados de um mundo antigo passam para o traçado novo (os nomes são os mesmos). */
	static void aoIniciarServidor(net.minecraft.server.MinecraftServer server) {
		ServerLevel nl = server.getLevel(Planos.NOSSO_LAR);
		BlockPos o = nl == null ? null : GeracaoColonia.origem(nl);
		if (o != null)
			atualizarPontos(nl, o);
	}

	static void atualizarPontos(ServerLevel nl, BlockPos origem) {
		Map<String, Long> pontos = nl.getData(RegistroDimensao.PONTOS);
		if (!pontos.containsKey("chegada") || pontos.getOrDefault("colonia_versao", 0L) == LayoutColonia.VERSAO)
			return;
		Map<String, Long> m = new HashMap<>(pontos);
		m.putAll(PlanoColonia.pontos(origem));
		nl.setData(RegistroDimensao.PONTOS, m);
	}

	static void aoPararServidor() {
		OBRAS.clear();
		GeracaoColonia.esquecer();
	}

	// ================================================================ Construção

	/**
	 * Em Nosso Lar: garante a área de chegada pronta e devolve TODOS os pontos nomeados. Fora dela: constrói só as zonas
	 * essenciais (Câmaras de Retificação, Auxílio e Mirante) em volta de {@code sugestao}; y é recalculado.
	 */
	public static Map<String, Long> construir(ServerLevel level, BlockPos sugestao) {
		long t0 = System.nanoTime();
		BlockPos origem = level.dimension() == Planos.NOSSO_LAR ? GeracaoColonia.origem(level) : null;
		if (origem != null)
			garantirArea(level, origem.offset(LayoutColonia.pontosRelativos().get("chegada")), 1);
		else {
			origem = new BlockPos(sugestao.getX(), PlanoColonia.alturaDaCidade(level, sugestao.getX(), sugestao.getZ()), sugestao.getZ());
			construirEssenciais(level, origem);
		}
		ModEspiritismoMinecraftMod.LOGGER.info("[Colonia] Chegada de Nosso Lar pronta em {} ms (origem {}, {})", (System.nanoTime() - t0) / 1_000_000, origem, level.dimension().identifier());
		return PlanoColonia.pontos(origem);
	}

	/** Zonas essenciais, na hora, em qualquer dimensão. Refazer é inofensivo. */
	public static void construirEssenciais(ServerLevel level, BlockPos origem) {
		for (LayoutColonia.Retangulo r : LayoutColonia.zonasEssenciais())
			construirRetangulo(level, origem, r);
	}

	/** Desenha um retângulo (relativo) da cidade em chunks que já existem. */
	public static void construirRetangulo(ServerLevel level, BlockPos origem, LayoutColonia.Retangulo r) {
		for (int cx = (origem.getX() + r.x0()) >> 4; cx <= (origem.getX() + r.x1()) >> 4; cx++)
			for (int cz = (origem.getZ() + r.z0()) >> 4; cz <= (origem.getZ() + r.z1()) >> 4; cz++) {
				LevelChunk c = level.getChunk(cx, cz);
				GeracaoColonia.aplicar(c, origem, Cidade.quadra((cx << 4) - origem.getX(), (cz << 4) - origem.getZ()), new GeracaoColonia.Vivo(level, c), r, true);
				c.markUnsaved();
				Obra.reenviar(level, c);
			}
	}

	/** Deixa prontos, agora, o chunk de {@code pos} e os vizinhos ({@code raio} em chunks). Só age em Nosso Lar. */
	public static void garantirArea(ServerLevel level, BlockPos pos, int raio) {
		Obra o = OBRAS.get(level.dimension());
		if (o == null || o.level() != level)
			return;
		for (int dx = -raio; dx <= raio; dx++)
			for (int dz = -raio; dz <= raio; dz++)
				o.agora((pos.getX() >> 4) + dx, (pos.getZ() >> 4) + dz);
	}

	/**
	 * Começa a gerar em segundo plano a área em volta de {@code pos} ({@code raio} em chunks) e a segura por uns 20 s.
	 * Para quem vai chegar lá daqui a pouco (aeróbus). Pode ser chamado a cada tick.
	 */
	public static void prepararArea(ServerLevel level, BlockPos pos, int raio) {
		level.getChunkSource().addTicketWithRadius(RegistroColonia.TICKET_PREPARO.get(), ChunkPos.containing(pos), raio);
	}

	// ================================================================ Mundos antigos

	/** A troca de chunks antigos em andamento nesse Level, ou null se não há nada a trocar. */
	public static Obra obra(ServerLevel level) {
		Obra o = OBRAS.get(level.dimension());
		return o == null || o.level() != level || o.concluida() ? null : o;
	}

	static void chunkCarregado(ServerLevel level, LevelChunk c) {
		Obra o = OBRAS.get(level.dimension());
		if (o != null && o.level() == level)
			o.anotar(c);
	}

	static void chunkDescarregado(ServerLevel level, LevelChunk c) {
		Obra o = OBRAS.get(level.dimension());
		if (o != null && o.level() == level)
			o.esquecer(c);
	}

	/** Há chunks antigos sendo trocados nesse Level? */
	public static boolean emObras(Level level) {
		return level instanceof ServerLevel sl && obra(sl) != null;
	}

	static void tick(net.minecraft.server.MinecraftServer server) {
		for (Obra o : OBRAS.values())
			if (server.getLevel(o.level().dimension()) == o.level())
				o.tick();
	}
}
