package net.mcreator.modespiritismominecraft.espiritismo.seguranca;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço CENTRAL de teleporte seguro (PROMPT_V3 §10). Todo teleporte do mod passa por aqui:
 * <ol>
 * <li>valida a dimensão de destino (registrada/carregada);</li>
 * <li>garante o chunk carregado (no máximo {@link ConfigEspiritismo#chunksSincronosTeleporte()} carregamentos
 * síncronos por teleporte: nunca lê o heightmap de um chunk que não existe — essa era a causa do bug do void);</li>
 * <li>procura chão firme perto do ponto pedido (espiral limitada), com 2 blocos livres, sem líquido, lava, fogo,
 * cacto, neve fofa, magma, portal ou void, e sem lava/fogo encostado;</li>
 * <li>fallbacks na ordem do §10.2: ponto de chegada registrado → spawn da dimensão → área de chegada criada pelo mod
 * (só em local controlado) → último ponto seguro do jogador naquela dimensão → spawn do mundo normal (com aviso);</li>
 * <li>teleporta NO SERVIDOR, zera queda/velocidade, confirma a posição depois e liga uma vigilância pós-teleporte
 * (ver {@link EventosSeguranca});</li>
 * <li>se tudo falhar, NÃO teleporta e explica o motivo.</li>
 * </ol>
 * Enquanto procura, o jogador continua onde está (a busca é síncrona e limitada): ele nunca fica "no ar" esperando.
 */
public final class TeleporteSeguro {
	/** Em qual etapa da ordem de fallbacks o destino foi encontrado. */
	public enum Etapa {
		SUGESTAO("o ponto pedido"), CHEGADA_REGISTRADA("o ponto de chegada registrado"), SPAWN_DIMENSAO("o ponto de surgimento da dimensão"),
		PLATAFORMA("uma área de chegada preparada"), ULTIMO_SEGURO("o último local seguro onde você esteve"), SPAWN_MUNDO("o ponto de surgimento do mundo normal");

		public final String descricao;

		Etapa(String descricao) {
			this.descricao = descricao;
		}
	}

	/** Destino validado: nível, posição dos PÉS e etapa. */
	public record Plano(ServerLevel level, BlockPos pos, Etapa etapa) {
	}

	/** Orçamento de carregamentos síncronos de chunk de UM teleporte. */
	public static final class Orcamento {
		int restante;

		public Orcamento(int n) {
			this.restante = n;
		}
	}

	/** Vigilância pós-teleporte: até quando, em qual dimensão e para onde voltar se cair. */
	record Guarda(ResourceKey<Level> dim, BlockPos pos, long ate) {
	}

	static final Map<UUID, Guarda> GUARDAS = new HashMap<>();
	/** Último motivo de falha (para mensagens, comandos e testes). */
	private static String ultimaFalha = "";

	private TeleporteSeguro() {
	}

	public static String ultimaFalha() {
		return ultimaFalha;
	}

	// ================================================================ API pública (contrato)

	/**
	 * Teleporta o jogador com segurança. Devolve true se ele chegou a um local seguro (o pedido ou um fallback);
	 * false se não havia local seguro — então ele NÃO é movido e recebe a explicação.
	 */
	public static boolean teleportar(ServerPlayer p, ServerLevel destino, BlockPos sugestao, String motivo) {
		return teleportar(p, destino, sugestao, motivo, ConfigEspiritismo.raioBuscaTeleporte());
	}

	/** Como {@link #teleportar(ServerPlayer, ServerLevel, BlockPos, String)}, com raio de busca explícito (testes). */
	public static boolean teleportar(ServerPlayer p, ServerLevel destino, BlockPos sugestao, String motivo, int raio) {
		Plano plano = planejar(p, destino, sugestao, raio);
		if (plano == null) {
			avisarFalha(p, destino);
			return false;
		}
		return executar(p, plano, motivo);
	}

	/** Explica ao jogador que o teleporte não aconteceu (e por quê). */
	public static void avisarFalha(ServerPlayer p, @Nullable ServerLevel destino) {
		p.sendSystemMessage(Component.literal("Não foi possível encontrar um local seguro em " + nome(destino) + ". Por segurança, você permanece onde está.")
				.withStyle(ChatFormatting.RED));
		if (!ultimaFalha.isEmpty())
			p.sendSystemMessage(Component.literal("Motivo: " + ultimaFalha + ". Avise um administrador se persistir.").withStyle(ChatFormatting.GRAY));
	}

	/**
	 * Resolve o destino seguindo a ordem de fallbacks, SEM mover ninguém. Pode carregar alguns chunks (limitado).
	 * {@code p} pode ser null (sem "último ponto seguro"). Devolve null se nada servir (motivo em {@link #ultimaFalha()}).
	 */
	@Nullable
	public static Plano planejar(@Nullable ServerPlayer p, @Nullable ServerLevel destino, @Nullable BlockPos sugestao, int raio) {
		ultimaFalha = "";
		if (destino == null) {
			ultimaFalha = "a dimensão de destino não está registrada ou não foi carregada pelo servidor";
			return null;
		}
		Orcamento orc = new Orcamento(ConfigEspiritismo.chunksSincronosTeleporte());
		// 1. O ponto pedido (validado, com busca limitada em volta).
		if (sugestao != null) {
			// Em Nosso Lar, num mundo antigo, o destino e os chunks vizinhos passam ao traçado novo antes da chegada.
			net.mcreator.modespiritismominecraft.espiritismo.colonia.ConstrucaoColonia.garantirArea(destino, sugestao, 1);
			BlockPos pos = procurarPerto(destino, sugestao, raio, orc);
			if (pos != null)
				return new Plano(destino, pos, Etapa.SUGESTAO);
		}
		// 2. Ponto de chegada registrado pelo mod naquela dimensão.
		BlockPos chegada = chegadaRegistrada(destino);
		if (chegada != null && (sugestao == null || !chegada.equals(sugestao))) {
			BlockPos pos = procurarPerto(destino, chegada, Math.min(raio, 4), orc);
			if (pos != null)
				return new Plano(destino, pos, Etapa.CHEGADA_REGISTRADA);
		}
		// 3. Spawn da dimensão.
		BlockPos spawn = spawnDaDimensao(destino);
		BlockPos pos = procurarPerto(destino, spawn, raio, orc);
		if (pos != null)
			return new Plano(destino, pos, Etapa.SPAWN_DIMENSAO);
		// 4. Área de chegada criada pelo mod, em local controlado.
		if (plataformaPermitida(destino)) {
			BlockPos base = sugestao != null ? sugestao : chegada != null ? chegada : spawn;
			pos = criarPlataforma(destino, base, orc);
			if (pos != null)
				return new Plano(destino, pos, Etapa.PLATAFORMA);
		}
		// 5. Último ponto seguro do jogador naquela dimensão, se ainda válido.
		BlockPos ultimo = p == null ? null : ultimoSeguro(p, destino.dimension());
		if (ultimo != null) {
			pos = procurarPerto(destino, ultimo, 2, orc);
			if (pos != null)
				return new Plano(destino, pos, Etapa.ULTIMO_SEGURO);
		}
		// 6. Último recurso: o spawn do mundo normal (com área de emergência se até ele estiver obstruído).
		MinecraftServer server = destino.getServer();
		ServerLevel ow = server.overworld();
		Orcamento extra = new Orcamento(Math.max(orc.restante, 2));
		BlockPos s = server.getRespawnData().pos();
		pos = procurarPerto(ow, s, Math.max(raio, 8), extra);
		if (pos == null)
			pos = criarPlataforma(ow, s, extra);
		if (pos != null)
			return new Plano(ow, pos, Etapa.SPAWN_MUNDO);
		if (ultimaFalha.isEmpty())
			ultimaFalha = "nenhum chão firme e livre foi encontrado perto do destino nem nos pontos de reserva";
		return null;
	}

	/** Teleporta para um destino já planejado; confirma a chegada. Não procura de novo. */
	public static boolean executar(ServerPlayer p, Plano plano, String motivo) {
		ServerLevel level = plano.level();
		BlockPos pos = plano.pos();
		if (!p.isAlive()) {
			ultimaFalha = "o jogador não está vivo";
			return false;
		}
		// A origem, se for firme, vira o "último ponto seguro" daquela dimensão (fallback 5 de viagens futuras).
		if (p.level() instanceof ServerLevel origem && p.onGround() && seguro(origem, p.blockPosition()))
			lembrar(p, origem.dimension(), p.blockPosition());
		if (p.isPassenger())
			p.stopRiding();
		if (p.isSleeping())
			p.stopSleeping();
		// Mantém o chunk de chegada ativo enquanto o cliente recebe o terreno (o ticket expira sozinho).
		level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(pos), 1);
		p.setDeltaMovement(Vec3.ZERO);
		p.teleportTo(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, Set.of(), p.getYRot(), 0F, true);
		p.resetFallDistance();
		p.setDeltaMovement(Vec3.ZERO);
		boolean chegou = p.level() == level && p.blockPosition().distManhattan(pos) <= 2;
		if (!chegou) {
			ultimaFalha = "o servidor recusou o teleporte";
			ModEspiritismoMinecraftMod.LOGGER.warn("TeleporteSeguro: {} não chegou a {} {} (está em {} {}) [{}]", p.getName().getString(), level.dimension().identifier(), pos,
					p.level().dimension().identifier(), p.blockPosition(), motivo);
			return false;
		}
		lembrar(p, level.dimension(), pos);
		int guarda = ConfigEspiritismo.guardaPosTeleporte();
		if (guarda > 0)
			GUARDAS.put(p.getUUID(), new Guarda(level.dimension(), pos, level.getGameTime() + guarda));
		if (plano.etapa() != Etapa.SUGESTAO) {
			p.sendSystemMessage(Component.literal("O ponto de chegada não era seguro; você foi levado a " + plano.etapa().descricao + " (" + nome(level) + ").")
					.withStyle(plano.etapa() == Etapa.SPAWN_MUNDO ? ChatFormatting.GOLD : ChatFormatting.GRAY));
		}
		ModEspiritismoMinecraftMod.LOGGER.info("TeleporteSeguro: {} -> {} {} via {} [{}]", p.getName().getString(), level.dimension().identifier(), pos, plano.etapa(), motivo);
		return true;
	}

	// ================================================================ Validação

	/**
	 * A posição dos PÉS é segura? Chão com colisão (não líquido, não perigoso), dois blocos livres e sem líquido,
	 * nada de lava/fogo encostado, dentro da altura do mundo e da borda. Só lê blocos: o chunk precisa estar carregado.
	 */
	public static boolean seguro(Level level, BlockPos pes) {
		if (pes.getY() <= level.getMinY() || pes.getY() + 1 > level.getMaxY() || !level.getWorldBorder().isWithinBounds(pes))
			return false;
		BlockPos baixo = pes.below();
		BlockState chao = level.getBlockState(baixo);
		if (chao.isAir() || !chao.getFluidState().isEmpty() || perigoso(chao) || chao.is(BlockTags.LEAVES) || chao.getCollisionShape(level, baixo).isEmpty())
			return false;
		if (!livre(level, pes) || !livre(level, pes.above()))
			return false;
		// Perigos encostados (lava que escorre, fogo, magma) na altura dos pés e do chão.
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++)
				for (int dy = -1; dy <= 1; dy++) {
					if (dx == 0 && dz == 0 && dy != -1)
						continue;
					BlockState s = level.getBlockState(pes.offset(dx, dy, dz));
					if (s.getFluidState().is(Fluids.LAVA) || s.getFluidState().is(Fluids.FLOWING_LAVA) || s.is(BlockTags.FIRE) || s.is(Blocks.MAGMA_BLOCK))
						return false;
				}
		return true;
	}

	private static boolean livre(Level level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		return s.getFluidState().isEmpty() && !perigoso(s) && s.getCollisionShape(level, pos).isEmpty();
	}

	/** Blocos que machucam, prendem ou transportam quem pisa/entra. */
	static boolean perigoso(BlockState s) {
		return s.is(BlockTags.FIRE) || s.is(BlockTags.CAMPFIRES) || s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.CACTUS) || s.is(Blocks.SWEET_BERRY_BUSH) || s.is(Blocks.WITHER_ROSE)
				|| s.is(Blocks.POWDER_SNOW) || s.is(Blocks.POINTED_DRIPSTONE) || s.is(Blocks.COBWEB) || s.is(Blocks.NETHER_PORTAL) || s.is(Blocks.END_PORTAL) || s.is(Blocks.END_GATEWAY)
				|| s.is(Blocks.LAVA) || s.is(Blocks.LAVA_CAULDRON);
	}

	// ================================================================ Busca

	/** Garante o chunk carregado; carrega de forma síncrona só se houver orçamento. */
	@Nullable
	static LevelChunk chunk(ServerLevel level, int bx, int bz, Orcamento orc) {
		int cx = bx >> 4, cz = bz >> 4;
		LevelChunk c = level.getChunkSource().getChunkNow(cx, cz);
		if (c != null)
			return c;
		if (orc.restante <= 0) {
			ultimaFalha = "o terreno de destino ainda não foi carregado (limite de carregamento por teleporte atingido)";
			return null;
		}
		orc.restante--;
		return level.getChunk(cx, cz);
	}

	/**
	 * Procura a posição segura mais próxima de {@code s}: a própria posição, a coluna perto da altura pedida e o topo
	 * da coluna; depois anéis até {@code raio}. Se {@code s.y} estiver no fundo do mundo (altura desconhecida), só usa o
	 * topo do terreno. Nunca devolve uma coluna vazia (void).
	 */
	@Nullable
	public static BlockPos procurarPerto(ServerLevel level, BlockPos s, int raio, Orcamento orc) {
		if (!level.getWorldBorder().isWithinBounds(s))
			s = level.getWorldBorder().clampToBounds(s);
		boolean alturaConhecida = s.getY() > level.getMinY() + 1 && s.getY() < level.getMaxY() - 1;
		for (int[] d : espiral(raio)) {
			int x = s.getX() + d[0], z = s.getZ() + d[1];
			LevelChunk c = chunk(level, x, z, orc);
			if (c == null)
				continue;
			BlockPos achado = coluna(level, c, x, z, alturaConhecida ? s.getY() : Integer.MIN_VALUE);
			if (achado != null)
				return achado;
		}
		if (ultimaFalha.isEmpty())
			ultimaFalha = "não há chão firme e livre num raio de " + raio + " blocos de " + s.toShortString();
		return null;
	}

	/** Testa uma coluna: perto da altura pedida (se houver) e o topo do terreno. */
	@Nullable
	private static BlockPos coluna(ServerLevel level, LevelChunk c, int x, int z, int yPedido) {
		if (yPedido != Integer.MIN_VALUE) {
			BlockPos exato = new BlockPos(x, yPedido, z);
			if (seguro(level, exato))
				return exato;
			for (int dy = 1; dy <= 3; dy++) {
				if (seguro(level, exato.above(dy)))
					return exato.above(dy);
			}
			for (int dy = 1; dy <= 8; dy++) {
				if (seguro(level, exato.below(dy)))
					return exato.below(dy);
			}
		}
		int topo = c.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15) + 1;
		if (topo <= level.getMinY() + 1)
			return null; // coluna vazia: void
		BlockPos t = new BlockPos(x, topo, z);
		if (level.dimensionType().hasCeiling() && topo >= level.getMinY() + level.dimensionType().logicalHeight() - 1)
			return null; // teto (tipo Nether): nunca por cima
		return seguro(level, t) ? t : null;
	}

	/** Deslocamentos em anéis crescentes: 1 em 1 até 3 blocos, depois de 2 em 2 (custo limitado). */
	static List<int[]> espiral(int raio) {
		List<int[]> l = new ArrayList<>();
		l.add(new int[]{0, 0});
		for (int r = 1; r <= raio; r++) {
			if (r > 3 && r % 2 == 1 && r != raio)
				continue;
			int passo = r <= 3 ? 1 : 2;
			for (int i = -r; i <= r; i += passo) {
				l.add(new int[]{i, -r});
				l.add(new int[]{i, r});
			}
			for (int i = -r + passo; i <= r - passo; i += passo) {
				l.add(new int[]{-r, i});
				l.add(new int[]{r, i});
			}
		}
		return l;
	}

	// ================================================================ Fallbacks

	@Nullable
	static BlockPos chegadaRegistrada(ServerLevel level) {
		Long v = level.getData(RegistroDimensao.PONTOS).get("chegada");
		return v == null ? null : BlockPos.of(v);
	}

	static BlockPos spawnDaDimensao(ServerLevel level) {
		var dados = level.getServer().getRespawnData();
		if (dados.dimension() == level.dimension())
			return dados.pos();
		return new BlockPos(0, level.getMinY(), 0); // altura desconhecida: usa o topo do terreno
	}

	static boolean plataformaPermitida(ServerLevel level) {
		if (!ConfigEspiritismo.criarPlataforma())
			return false;
		return level.dimension() != Level.OVERWORLD || ConfigEspiritismo.plataformaNaTerra();
	}

	/**
	 * Cria uma pequena área de chegada 3x3 (piso firme + 3 blocos de ar) na coluna de {@code base}: no topo do terreno,
	 * ou na altura pedida, ou acima do nível do mar se a coluna for vazia. Nunca dentro de área protegida.
	 */
	@Nullable
	static BlockPos criarPlataforma(ServerLevel level, BlockPos base, Orcamento orc) {
		LevelChunk c = chunk(level, base.getX(), base.getZ(), orc);
		if (c == null)
			return null;
		int topo = c.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, base.getX() & 15, base.getZ() & 15) + 1;
		int y;
		if (topo > level.getMinY() + 1)
			y = topo;
		else if (base.getY() > level.getMinY() + 1 && base.getY() < level.getMaxY() - 4)
			y = base.getY();
		else
			y = Math.max(level.getSeaLevel() + 1, level.getMinY() + 8);
		y = Math.clamp(y, level.getMinY() + 2, level.getMaxY() - 4);
		BlockPos pes = new BlockPos(base.getX(), y, base.getZ());
		if (ColoniaApi.protegido(level, pes)) {
			ultimaFalha = "a área de chegada cairia dentro de uma área protegida";
			return null;
		}
		BlockState piso = level.dimension().identifier().getPath().equals("umbral") ? Blocks.PACKED_MUD.defaultBlockState()
				: level.dimension() == Level.OVERWORLD ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++) {
				BlockPos q = pes.offset(dx, -1, dz);
				if (level.getBlockState(q).getCollisionShape(level, q).isEmpty() || !level.getBlockState(q).getFluidState().isEmpty() || perigoso(level.getBlockState(q)))
					level.setBlock(q, piso, 3);
				for (int dy = 0; dy <= 2; dy++) {
					BlockPos a = pes.offset(dx, dy, dz);
					BlockState s = level.getBlockState(a);
					if (!s.isAir() && !s.hasBlockEntity())
						level.setBlock(a, Blocks.AIR.defaultBlockState(), 3);
				}
			}
		if (!seguro(level, pes)) {
			ultimaFalha = "não foi possível preparar uma área de chegada segura";
			return null;
		}
		ModEspiritismoMinecraftMod.LOGGER.info("TeleporteSeguro: área de chegada de emergência criada em {} {}", level.dimension().identifier(), pes);
		return pes;
	}

	// ================================================================ Último ponto seguro

	public static void lembrar(ServerPlayer p, ResourceKey<Level> dim, BlockPos pos) {
		Map<String, Long> m = p.getData(RegistroSeguranca.ULTIMO_SEGURO);
		String k = dim.identifier().toString();
		Long v = m.get(k);
		if (v != null && v == pos.asLong())
			return;
		Map<String, Long> novo = new HashMap<>(m);
		novo.put(k, pos.asLong());
		p.setData(RegistroSeguranca.ULTIMO_SEGURO, novo);
	}

	@Nullable
	public static BlockPos ultimoSeguro(ServerPlayer p, ResourceKey<Level> dim) {
		Long v = p.getData(RegistroSeguranca.ULTIMO_SEGURO).get(dim.identifier().toString());
		return v == null ? null : BlockPos.of(v);
	}

	// ================================================================ Utilidades

	public static String nome(@Nullable ServerLevel level) {
		if (level == null)
			return "um plano indisponível";
		String id = level.dimension().identifier().toString();
		return switch (id) {
			case "minecraft:overworld" -> "a Terra";
			case "mod_espiritismo_minecraft:nosso_lar" -> "Nosso Lar";
			case "mod_espiritismo_minecraft:umbral" -> "o Umbral";
			case "minecraft:the_nether" -> "o Nether";
			case "minecraft:the_end" -> "o End";
			default -> id;
		};
	}

}
