package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regioes;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.LayoutVale;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Construções do Umbral: vários Postos de Socorro (PROMPT §5.2) distribuídos deterministicamente pela seed, com
 * farol de luz visível de longe, área de triagem e acolhimento, leitos de repouso, ponto de conversa/estudo,
 * pequena biblioteca com mensagens educativas e um ponto de chegada dos resgates / saída assistida; e marcos de
 * orientação (lanternas) ligando o Posto central aos demais.
 * <p>
 * Construção INCREMENTAL: cada posto vira uma lista determinística de operações ({@link Op}); o servidor executa
 * no máximo {@link #BLOCOS_POR_TICK} por tick, só em chunks já carregados (nunca gera chunks em massa), e o índice
 * do progresso fica salvo no Level ({@link RegistroDimensao#OBRAS}) — retomável após reinício.
 * Um posto só começa quando o chunk dele é carregado por algum jogador (aproximação), exceto o Posto central
 * (índice 0, perto da origem), garantido na primeira chegada ao Umbral.
 * <p>
 * Traçado v{@value #VERSAO}: Posto Central em forma de castelo-refúgio ({@link PlanoCastelo}), Casa Transitória
 * ({@link PlanoTransitoria}) e postos avançados ({@link PlanoAvancado}), todos com escudo ({@link Escudos}). Em mundos
 * antigos, {@link #atualizarAntigos} refaz cada posto quando alguém está por perto, SEM construir sobre blocos postos
 * por jogadores: se o lugar estiver ocupado, usa outro próximo e deixa o posto antigo de pé.
 */
public final class ConstrucoesUmbral {
	/** Traçado atual dos postos (chave "p&lt;i&gt;.v"; ausente = 1, os postos pequenos antigos). */
	public static final int VERSAO = 2;
	/** 0 = Posto Central; 1 a 6 = postos avançados; 7 = Casa Transitória. */
	public static final int POSTOS = 8, TRANSITORIA = 7;
	public static final int T_CASTELO = 3, T_TRANSITORIA = 4;
	static final String[] NOMES_TAMANHO = {"avançado", "avançado", "avançado grande", "Posto Central", "Casa Transitória"};
	public static final int BLOCOS_POR_TICK = 512;
	/** Teto de tempo por tick (ms): a obra cede a vez ao jogo mesmo que ainda haja orçamento. */
	private static final int MS_POR_TICK = 8;
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	private static final int MARGEM = 4;
	private static final int PASSO_MARCO = 48;
	public static final String TAG_POSTO = "espiritismo_posto";

	/** Posto planejado (antes de construir): índice, centro aproximado e tamanho (0 a 2 avançado, {@link #T_CASTELO}, {@link #T_TRANSITORIA}). */
	public record Planejado(int indice, int x, int z, int tamanho) {
	}

	enum Tipo {
		SET, COLUNA, PLACA, TALUDE
	}

	/** {@code folga}: só para TALUDE (quanto o terreno natural pode passar do piso, para cima ou para baixo). */
	record Op(BlockPos pos, BlockState estado, Tipo tipo, String[] texto, ChatFormatting cor, int folga) {
		Op(BlockPos pos, BlockState estado, Tipo tipo, String[] texto, ChatFormatting cor) {
			this(pos, estado, tipo, texto, cor, 0);
		}

		int custo() {
			return tipo == Tipo.COLUNA || tipo == Tipo.TALUDE ? 6 : 1;
		}

		static Op set(BlockPos p, BlockState s) {
			return new Op(p, s, Tipo.SET, null, null);
		}
	}

	/** Obra em andamento (transiente; reconstruída do Level após reinício). */
	private static final class Obra {
		final int indice;
		final List<Op> ops;
		int i;

		Obra(int indice, List<Op> ops, int i) {
			this.indice = indice;
			this.ops = ops;
			this.i = i;
		}
	}

	private static final Map<ResourceKey<Level>, Map<Integer, Obra>> ATIVAS = new HashMap<>();
	/** Caixas protegidas por Level (cache de {@link #dentroDePosto}). */
	private static final Map<ResourceKey<Level>, List<int[]>> CAIXAS = new HashMap<>();
	private static final Map<ResourceKey<Level>, Integer> ESPERA = new HashMap<>();

	private ConstrucoesUmbral() {
	}

	// ================================================================ Planejamento determinístico

	/** Posições dos postos para uma seed (o índice 0 é o Posto central na origem). Regra pura e determinística. */
	public static List<Planejado> planejar(long seed) {
		List<Planejado> r = new ArrayList<>();
		r.add(new Planejado(0, 0, 0, T_CASTELO));
		RandomSource rand = RandomSource.create(seed ^ 0x5EED_0F_50C0L);
		double giro = rand.nextDouble() * Math.PI * 2;
		int[] aneis = {170, 280, 390};
		for (int i = 1; i < TRANSITORIA; i++) {
			int anel = (i - 1) % 3;
			double ang = giro + (i - 1) * Math.PI / 3 + (rand.nextDouble() - 0.5) * Math.toRadians(24);
			int dist = aneis[anel] + rand.nextInt(41);
			r.add(new Planejado(i, (int) Math.round(Math.cos(ang) * dist), (int) Math.round(Math.sin(ang) * dist), anel));
		}
		r.add(planejarTransitoria(seed, r));
		return r;
	}

	/** Casa Transitória: longe do setor do Vale e afastada dos outros postos; prefere o lugar mais perto que sirva. */
	private static Planejado planejarTransitoria(long seed, List<Planejado> outros) {
		LayoutVale vale = Regioes.layout(seed);
		double oposto = Math.atan2(-vale.uz(), -vale.ux());
		for (int dist = 260; dist <= 700; dist += 40)
			for (int k = 0; k <= 9; k++)
				for (int s : new int[]{1, -1}) {
					double a = oposto + s * k * Math.toRadians(10);
					int x = (int) Math.round(Math.cos(a) * dist), z = (int) Math.round(Math.sin(a) * dist);
					if (outros.stream().allMatch(p -> Math.hypot(p.x() - x, p.z() - z) >= 150))
						return new Planejado(TRANSITORIA, x, z, T_TRANSITORIA);
				}
		throw new IllegalStateException("sem lugar para a Casa Transitória"); // a 700 blocos não há nenhum posto por perto
	}

	/** Raio do escudo de um posto do traçado novo. */
	public static int raioEscudo(int tamanho) {
		return tamanho == T_CASTELO ? PlanoCastelo.RAIO_ESCUDO : tamanho == T_TRANSITORIA ? PlanoTransitoria.RAIO_ESCUDO : PlanoAvancado.raioEscudo(tamanho == 2);
	}

	/** Raio de tudo o que a obra mexe (escudo + encosta). */
	static int raioObra(int tamanho) {
		return tamanho == T_CASTELO ? PlanoCastelo.RAIO_OBRA : tamanho == T_TRANSITORIA ? PlanoTransitoria.RAIO_OBRA : PlanoAvancado.raioEscudo(tamanho == 2) + 4;
	}

	/** Desenho completo do traçado novo. {@code rampa}: altura da chegada em relação ao piso (só o castelo usa). */
	static Canteiro desenho(BlockPos o, int tamanho, int indice, int rampa) {
		return tamanho == T_CASTELO ? PlanoCastelo.desenhar(o, rampa) : tamanho == T_TRANSITORIA ? PlanoTransitoria.desenhar(o) : PlanoAvancado.desenhar(o, indice, tamanho == 2);
	}

	/** Medidas dos postos ANTIGOS (traçado 1), que continuam existindo em mundos já começados. */
	static int[] dimensoes(int tamanho) {
		return switch (tamanho) {
			case 0 -> new int[]{4, 4, 3};
			case 1 -> new int[]{4, 4, 3}; // o central mantém a planta 9x9 conhecida
			default -> new int[]{7, 5, 4};
		};
	}

	// ================================================================ Plano de operações (geometria pura)

	/** Traçado 1 (antigo): mantido para retomar obras de mundos antigos até a atualização chegar. */
	static List<Op> planoAntigo(BlockPos o, int tamanho, int indice) {
		int[] dim = dimensoes(tamanho);
		int w = dim[0], d = dim[1], h = dim[2];
		List<Op> ops = new ArrayList<>();
		BlockState barro = Blocks.PACKED_MUD.defaultBlockState();
		// 1. Terreno firme (inclui a frente, a trilha e o ponto de chegada)
		for (int x = -w - MARGEM; x <= w + MARGEM; x++)
			for (int z = -d - MARGEM; z <= d + MARGEM + 4; z++)
				ops.add(new Op(o.offset(x, 0, z), Math.abs(x) <= 1 && z > d ? Blocks.COARSE_DIRT.defaultBlockState() : barro, Tipo.COLUNA, null, null));
		// 2. Piso, paredes e telhado
		BlockState parede = Blocks.STONE_BRICKS.defaultBlockState();
		for (int x = -w; x <= w; x++)
			for (int z = -d; z <= d; z++) {
				ops.add(Op.set(o.offset(x, 0, z), Blocks.SPRUCE_PLANKS.defaultBlockState()));
				boolean borda = Math.abs(x) == w || Math.abs(z) == d;
				boolean canto = Math.abs(x) == w && Math.abs(z) == d;
				for (int hh = 1; hh <= h; hh++) {
					BlockState s;
					if (!borda)
						s = Blocks.AIR.defaultBlockState();
					else if (canto)
						s = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
					else if (hh == 2 && (Math.abs(x) % 3 == 2 || Math.abs(z) % 3 == 2))
						s = Blocks.GLASS_PANE.defaultBlockState();
					else
						s = parede;
					ops.add(Op.set(o.offset(x, hh, z), s));
				}
				ops.add(Op.set(o.offset(x, h + 1, z), Blocks.SPRUCE_SLAB.defaultBlockState()));
			}
		// 3. Porta (arco aberto) ao sul e placa
		ops.add(Op.set(o.offset(0, 1, d), Blocks.AIR.defaultBlockState()));
		ops.add(Op.set(o.offset(0, 2, d), Blocks.AIR.defaultBlockState()));
		String nome = indice == 0 ? "Entre e" : tamanho == 2 ? "(avançado)" : "nº " + (indice + 1);
		String fim = indice == 0 ? "descanse" : "Entre e descanse";
		ops.add(new Op(o.offset(0, Math.min(3, h), d + 1), wallSign(Direction.SOUTH), Tipo.PLACA, new String[]{"Posto de", "Socorro", nome, fim}, ChatFormatting.DARK_BLUE));
		// 4. Luz suave interna
		for (int lx = -w + 2; lx <= w - 2; lx += w - 2)
			for (int lz : new int[]{-2, 2})
				ops.add(Op.set(o.offset(lx, h, lz), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true)));
		// 5. Leitos de repouso (parede norte)
		for (int x = -w + 1; x <= w - 1; x += 2) {
			BlockState cama = Blocks.LIGHT_GRAY_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
			ops.add(Op.set(o.offset(x, 1, -d + 2), cama.setValue(BedBlock.PART, BedPart.FOOT)));
			ops.add(Op.set(o.offset(x, 1, -d + 1), cama.setValue(BedBlock.PART, BedPart.HEAD)));
		}
		ops.add(new Op(o.offset(0, Math.min(3, h), -d + 1), wallSign(Direction.SOUTH), Tipo.PLACA, new String[]{"Leitos de", "repouso", "clique na cama", "para descansar"}, ChatFormatting.DARK_GREEN));
		// 6. Triagem e acolhimento (perto da porta), água e o ponto de conversa/estudo
		ops.add(Op.set(o.offset(w - 1, 1, d - 2), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3)));
		ops.add(new Op(o.offset(w - 1, Math.min(3, h), d - 1), wallSign(Direction.NORTH), Tipo.PLACA, new String[]{"Triagem e", "acolhimento", "fale com o", "socorrista"}, ChatFormatting.DARK_GREEN));
		ops.add(Op.set(o.offset(-w + 1, 1, d - 2), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.EAST)));
		ops.add(Op.set(o.offset(-w + 1, 1, d - 1), Blocks.BOOKSHELF.defaultBlockState()));
		ops.add(Op.set(o.offset(-w + 1, 2, d - 1), Blocks.BOOKSHELF.defaultBlockState()));
		if (tamanho >= 2)
			for (int z = -1; z <= 1; z++)
				ops.add(Op.set(o.offset(-w + 1, 1, z), Blocks.BOOKSHELF.defaultBlockState()));
		// Mensagens educativas (paráfrases com referência)
		String[][] ensinos = {{"Ponto de", "conversa", "clique no", "atril"}, {"A prece sincera", "é sempre", "ouvida.", "ESE cap. XXVII"},
				{"Fora da caridade", "não há", "salvação.", "ESE cap. XV"}, {"O Espírito", "progride sempre;", "não retrograda.", "LE q. 118"}};
		int[] xs = {-w + 1, -w + 2, w - 2, -w + 3};
		for (int k = 0; k < ensinos.length; k++) {
			if (xs[k] >= w - 1 || (k == 3 && w < 5))
				continue;
			ops.add(new Op(o.offset(xs[k], Math.min(3, h), d - 1), wallSign(Direction.NORTH), Tipo.PLACA, ensinos[k], k == 0 ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_BLUE));
		}
		// 7. Farol: luz visível de longe na névoa (feixe claro) e postes de lanterna na entrada
		for (int x = -1; x <= 1; x++)
			for (int z = -1; z <= 1; z++)
				ops.add(Op.set(o.offset(x, h + 1, z), Blocks.IRON_BLOCK.defaultBlockState()));
		ops.add(Op.set(o.offset(0, h + 2, 0), Blocks.BEACON.defaultBlockState()));
		ops.add(Op.set(o.offset(0, h + 3, 0), Blocks.WHITE_STAINED_GLASS.defaultBlockState()));
		for (int x : new int[]{-2, 2}) {
			ops.add(Op.set(o.offset(x, 1, d + 2), Blocks.SPRUCE_FENCE.defaultBlockState()));
			ops.add(Op.set(o.offset(x, 2, d + 2), Blocks.SPRUCE_FENCE.defaultBlockState()));
			ops.add(Op.set(o.offset(x, 3, d + 2), Blocks.LANTERN.defaultBlockState()));
		}
		// 8. Ponto de chegada dos resgates e de saída assistida (pequeno pátio iluminado)
		for (int x = -1; x <= 1; x++)
			for (int z = 4; z <= 6; z++)
				ops.add(Op.set(o.offset(x, 0, d + z), x == 0 && z == 5 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.CALCITE.defaultBlockState()));
		return ops;
	}

	/** Pontos nomeados do posto {@code i} no traçado novo. O central (0) também recebe os nomes "posto" e "posto_porta". */
	static Map<String, Long> pontosDoPosto(Canteiro c, BlockPos o, int i) {
		Map<String, Long> p = new LinkedHashMap<>();
		c.pontos.forEach((nome, local) -> {
			p.put("posto_" + i + nome, o.offset(local).asLong());
			if (i == 0 && (nome.isEmpty() || nome.equals("_porta")))
				p.put("posto" + nome, o.offset(local).asLong());
		});
		return p;
	}

	/** Pontos nomeados do traçado 1. */
	static Map<String, Long> pontosAntigos(BlockPos o, int tamanho, int i) {
		int[] dim = dimensoes(tamanho);
		int w = dim[0], d = dim[1];
		Map<String, Long> p = new LinkedHashMap<>();
		String b = "posto_" + i;
		p.put(b, o.above().asLong());
		p.put(b + "_porta", o.offset(0, 1, d + 2).asLong());
		p.put(b + "_chegada", o.offset(0, 1, d + 5).asLong());
		p.put(b + "_saida", o.offset(0, 1, d + 5).asLong());
		p.put(b + "_triagem", o.offset(w - 2, 1, d - 1).asLong());
		p.put(b + "_conversa", o.offset(-w + 1, 1, d - 2).asLong());
		p.put(b + "_leito", o.offset(0, 1, -d + 3).asLong());
		if (i == 0) {
			p.put("posto", o.above().asLong());
			p.put("posto_porta", o.offset(0, 1, d + 2).asLong());
		}
		return p;
	}

	private static BlockState wallSign(Direction frente) {
		return Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, frente);
	}

	// ================================================================ Execução

	private static void set(ServerLevel level, BlockPos pos, BlockState state) {
		if (level.isOutsideBuildHeight(pos))
			return;
		BlockState atual = level.getBlockState(pos);
		if (atual == state || atual.is(Blocks.BEDROCK))
			return;
		if (atual.hasBlockEntity() && level.getBlockEntity(pos) instanceof Container bau && !bau.isEmpty())
			return; // nunca destrói um baú com coisas dentro
		level.setBlock(pos, state, FLAGS);
	}

	/** Altura do heightmap com o chunk CARREGADO (num chunk descarregado o jogo devolve o fundo do mundo — bug do void). */
	static int altura(ServerLevel level, Heightmap.Types tipo, int x, int z) {
		level.getChunk(x >> 4, z >> 4);
		return level.getHeight(tipo, x, z);
	}

	static int chao(ServerLevel level, int x, int z) {
		return altura(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
	}

	private static void executar(ServerLevel level, Op op) {
		switch (op.tipo()) {
			case SET -> {
				BlockState s = op.estado();
				if (s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock)
					s = Block.updateFromNeighbourShapes(s, level, op.pos()); // grades e muretas já nascem ligadas
				set(level, op.pos(), s);
			}
			case TALUDE -> {
				BlockPos c = op.pos();
				int topo = altura(level, Heightmap.Types.OCEAN_FLOOR, c.getX(), c.getZ()) - 1;
				int y = Math.clamp(topo, c.getY() - op.folga(), c.getY() + op.folga());
				if (y != topo)
					executar(level, new Op(c.atY(y), op.estado(), Tipo.COLUNA, null, null));
			}
			case COLUNA -> {
				BlockPos c = op.pos();
				int alto = Math.min(altura(level, Heightmap.Types.WORLD_SURFACE, c.getX(), c.getZ()), c.getY() + 48);
				for (int yy = c.getY() + 1; yy <= alto; yy++)
					set(level, new BlockPos(c.getX(), yy, c.getZ()), Blocks.AIR.defaultBlockState());
				set(level, c, op.estado());
				for (int yy = c.getY() - 1; yy >= c.getY() - 16; yy--) {
					BlockPos p = new BlockPos(c.getX(), yy, c.getZ());
					BlockState s = level.getBlockState(p);
					if (!s.canBeReplaced() && s.getFluidState().isEmpty())
						break;
					set(level, p, Blocks.PACKED_MUD.defaultBlockState());
				}
			}
			case PLACA -> {
				set(level, op.pos(), op.estado());
				if (level.getBlockEntity(op.pos()) instanceof SignBlockEntity sign) {
					SignText texto = new SignText();
					for (int i = 0; i < Math.min(4, op.texto().length); i++)
						texto = texto.setMessage(i, Component.literal(op.texto()[i]).withStyle(op.cor()));
					sign.setText(texto, true);
					sign.setWaxed(true);
					sign.setChanged();
					level.sendBlockUpdated(op.pos(), sign.getBlockState(), sign.getBlockState(), FLAGS);
				}
			}
		}
	}

	// ================================================================ Persistência das obras

	private static Map<String, Long> obras(ServerLevel level) {
		return level.getData(RegistroDimensao.OBRAS);
	}

	private static void salvarObras(ServerLevel level, Map<String, Long> m) {
		level.setData(RegistroDimensao.OBRAS, m);
	}

	public static boolean iniciado(ServerLevel level, int i) {
		return obras(level).containsKey("p" + i + ".y");
	}

	public static boolean concluido(ServerLevel level, int i) {
		return obras(level).getOrDefault("p" + i + ".ok", 0L) == 1L;
	}

	/** Registra (persistente) e enfileira a construção incremental do posto {@code i} (traçado novo) com centro do piso em {@code o}. */
	public static void iniciarObra(ServerLevel level, int i, BlockPos o, int tamanho) {
		if (obras(level).containsKey("p" + i + ".y"))
			return;
		registrar(level, i, o, tamanho);
	}

	/** Grava o posto {@code i} em {@code o} no traçado novo (substituindo o registro anterior) e põe a obra na fila. */
	private static void registrar(ServerLevel level, int i, BlockPos o, int tamanho) {
		Map<String, Long> m = obras(level);
		int rampa = 0;
		if (tamanho == T_CASTELO)
			rampa = Math.max(chao(level, o.getX(), o.getZ() + PlanoCastelo.Z_CHEGADA), level.getSeaLevel()) - o.getY();
		m.put("p" + i + ".x", (long) o.getX());
		m.put("p" + i + ".y", (long) o.getY());
		m.put("p" + i + ".z", (long) o.getZ());
		m.put("p" + i + ".t", (long) tamanho);
		m.put("p" + i + ".v", (long) VERSAO);
		m.put("p" + i + ".r", (long) rampa);
		m.put("p" + i + ".i", 0L);
		m.remove("p" + i + ".ok");
		salvarObras(level, m);
		Canteiro c = desenho(o, tamanho, i, rampa);
		Map<String, Long> pontos = Planos.pontos(level);
		pontos.keySet().removeIf(k -> k.equals("posto_" + i) || k.startsWith("posto_" + i + "_"));
		pontos.putAll(pontosDoPosto(c, o, i));
		level.setData(RegistroDimensao.PONTOS, pontos);
		CAIXAS.remove(level.dimension());
		Escudos.esquecer(level);
		// Entrada e chegada pisáveis já: quem for levado ao posto durante a obra encontra chão firme.
		for (String nome : new String[]{"_porta", "_chegada"}) {
			BlockPos p = o.offset(c.pontos.get(nome)).below();
			for (int x = -1; x <= 1; x++)
				for (int z = -1; z <= 1; z++)
					executar(level, new Op(p.offset(x, 0, z), Blocks.CALCITE.defaultBlockState(), Tipo.COLUNA, null, null));
		}
		ATIVAS.computeIfAbsent(level.dimension(), k -> new LinkedHashMap<>()).put(i, new Obra(i, c.ops(), 0));
		ModEspiritismoMinecraftMod.LOGGER.info("Umbral: Posto de Socorro {} iniciado em {} ({})", i, o, NOMES_TAMANHO[tamanho]);
	}

	/** Registra e enfileira um posto do traçado ANTIGO (só para os testes de atualização de mundos existentes). */
	static void iniciarObraAntiga(ServerLevel level, int i, BlockPos o, int tamanho) {
		Map<String, Long> m = obras(level);
		m.keySet().removeIf(k -> k.startsWith("p" + i + ".") || k.startsWith("a" + i + "."));
		m.put("p" + i + ".x", (long) o.getX());
		m.put("p" + i + ".y", (long) o.getY());
		m.put("p" + i + ".z", (long) o.getZ());
		m.put("p" + i + ".t", (long) tamanho);
		m.put("p" + i + ".i", 0L);
		salvarObras(level, m);
		Map<String, Long> pontos = Planos.pontos(level);
		pontos.putAll(pontosAntigos(o, tamanho, i));
		level.setData(RegistroDimensao.PONTOS, pontos);
		CAIXAS.remove(level.dimension());
		ATIVAS.computeIfAbsent(level.dimension(), k -> new LinkedHashMap<>()).put(i, new Obra(i, planoAntigo(o, tamanho, i), 0));
	}

	/** Versão do traçado em que o posto {@code i} foi (ou está sendo) construído; 0 = ainda não existe. */
	public static int versaoDoTracado(ServerLevel level, int i) {
		Map<String, Long> m = obras(level);
		return !m.containsKey("p" + i + ".y") ? 0 : m.getOrDefault("p" + i + ".v", 1L).intValue();
	}

	/** Recoloca na fila as obras começadas e não concluídas (após reinício do servidor). */
	public static void retomar(ServerLevel level) {
		Map<String, Long> m = obras(level);
		Map<Integer, Obra> fila = ATIVAS.computeIfAbsent(level.dimension(), k -> new LinkedHashMap<>());
		for (int i = 0; i < 100; i++) {
			Long y = m.get("p" + i + ".y");
			if (y == null || m.getOrDefault("p" + i + ".ok", 0L) == 1L || fila.containsKey(i))
				continue;
			BlockPos o = new BlockPos(m.get("p" + i + ".x").intValue(), y.intValue(), m.get("p" + i + ".z").intValue());
			int t = m.getOrDefault("p" + i + ".t", 0L).intValue();
			List<Op> ops = versaoDoTracado(level, i) >= VERSAO ? desenho(o, t, i, m.getOrDefault("p" + i + ".r", 0L).intValue()).ops() : planoAntigo(o, t, i);
			fila.put(i, new Obra(i, ops, m.getOrDefault("p" + i + ".i", 0L).intValue()));
		}
	}

	/** Executa até {@code orcamento} operações das obras deste Level. Devolve quantas executou. */
	public static int processar(ServerLevel level, int orcamento) {
		Map<Integer, Obra> fila = ATIVAS.get(level.dimension());
		if (fila == null || fila.isEmpty())
			return 0;
		int feitos = 0;
		long limite = System.nanoTime() + MS_POR_TICK * 1_000_000L;
		Map<String, Long> m = obras(level);
		var it = fila.values().iterator();
		while (it.hasNext() && feitos < orcamento) {
			Obra ob = it.next();
			int antes = ob.i;
			while (ob.i < ob.ops.size() && feitos < orcamento && System.nanoTime() < limite) {
				Op op = ob.ops.get(ob.i);
				if (!level.isLoaded(op.pos()))
					break; // chunk descarregado: pausa sem gerar nada
				executar(level, op);
				ob.i++;
				feitos += op.custo();
			}
			if (ob.i > antes)
				libertar(level, m, ob.indice);
			m.put("p" + ob.indice + ".i", (long) ob.i);
			if (ob.i >= ob.ops.size()) {
				m.put("p" + ob.indice + ".ok", 1L);
				it.remove();
				Escudos.esquecer(level);
				ModEspiritismoMinecraftMod.LOGGER.info("Umbral: Posto de Socorro {} concluído", ob.indice);
			}
		}
		salvarObras(level, m);
		return feitos;
	}

	/** Ninguém fica preso numa parede nova: quem estiver dentro de um bloco sobe até o primeiro vão livre. */
	private static void libertar(ServerLevel level, Map<String, Long> m, int i) {
		int x = m.get("p" + i + ".x").intValue(), z = m.get("p" + i + ".z").intValue();
		for (ServerPlayer p : level.players()) {
			if (p.isSpectator() || Math.abs(p.getX() - x) > 56 || Math.abs(p.getZ() - z) > 56 || level.noBlockCollision(p, p.getBoundingBox().deflate(0.05)))
				continue;
			for (int dy = 1; dy <= 40; dy++)
				if (level.noBlockCollision(p, p.getBoundingBox().move(0, dy, 0))) {
					p.teleportTo(p.getX(), Math.floor(p.getY()) + dy, p.getZ());
					p.sendOverlayMessage(Component.literal("As equipes estão construindo aqui. Alguém o ajuda a sair do caminho.").withStyle(ChatFormatting.AQUA));
					break;
				}
		}
	}

	/** Troca de mundo na mesma sessão: nada do mundo anterior pode sobrar na memória. */
	static void aoPararServidor() {
		ATIVAS.clear();
		CAIXAS.clear();
		ESPERA.clear();
	}

	/** Esquece as obras em memória (simula reinício; usado nos testes). */
	public static void esquecerFila(ServerLevel level) {
		ATIVAS.remove(level.dimension());
	}

	// ================================================================ Garantir / construir

	/** Garante o Posto central (incremental) e o ponto de chegada dos que despertam no Umbral; devolve a chegada. */
	public static BlockPos garantir(ServerLevel level) {
		Map<String, Long> p = Planos.pontos(level);
		if (p.containsKey("chegada"))
			return BlockPos.of(p.get("chegada"));
		BlockPos o = centroCastelo(level, 0, 0);
		BlockPos chegada = chegadaLegada(level, o);
		p = Planos.pontos(level);
		p.put("chegada", chegada.asLong());
		level.setData(RegistroDimensao.PONTOS, p);
		iniciarObra(level, 0, o, T_CASTELO);
		return chegada;
	}

	/** Centro do castelo para que a chegada antiga (30 blocos ao sul de x, z) fique no fim da rampa, diante do portão. */
	private static BlockPos centroCastelo(ServerLevel level, int x, int z) {
		int cz = z + 30 - PlanoCastelo.Z_CHEGADA;
		int y = (chao(level, x, cz) + chao(level, x, z) + chao(level, x, z + 30)) / 3;
		return new BlockPos(x, Math.clamp(y, level.getSeaLevel() + 2, 100), cz);
	}

	/** Ponto de chegada ao sul do portão do Posto Central, sobre um pequeno chão firme (construído na hora: 9 colunas). */
	private static BlockPos chegadaLegada(ServerLevel level, BlockPos o) {
		int cz = o.getZ() + PlanoCastelo.Z_CHEGADA;
		int cy = Math.max(chao(level, o.getX(), cz), level.getSeaLevel());
		for (int x = -1; x <= 1; x++)
			for (int z = -1; z <= 1; z++)
				executar(level, new Op(new BlockPos(o.getX() + x, cy, cz + z), Blocks.MUD.defaultBlockState(), Tipo.COLUNA, null, null));
		return new BlockPos(o.getX(), cy + 1, cz);
	}

	/** Constrói o Posto central INTEIRO agora, com centro em {@code o} (testes e administração). Devolve os pontos. */
	public static Map<String, Long> construirAgora(ServerLevel level, BlockPos o) {
		BlockPos chegada = chegadaLegada(level, o);
		Canteiro c = desenho(o, T_CASTELO, 0, chegada.getY() - 1 - o.getY());
		for (Op op : c.ops())
			executar(level, op);
		Map<String, Long> pontos = new HashMap<>(pontosDoPosto(c, o, 0));
		pontos.put("chegada", chegada.asLong());
		RandomSource r = RandomSource.create(1943L);
		for (int i = 0; i < 9; i++) {
			int x = o.getX() + r.nextInt(41) - 20, z = o.getZ() + PlanoCastelo.RAIO_OBRA + 1 + r.nextInt(16);
			if (Math.abs(x - o.getX()) <= 4)
				continue;
			int y = chao(level, x, z);
			if (level.getFluidState(new BlockPos(x, y, z)).isEmpty())
				arvoreSeca(level, new BlockPos(x, y + 1, z), r);
		}
		return pontos;
	}

	private static void arvoreSeca(ServerLevel level, BlockPos base, RandomSource r) {
		BlockState tronco = Blocks.DARK_OAK_LOG.defaultBlockState();
		int h = 3 + r.nextInt(3);
		for (int y = 0; y < h; y++)
			set(level, base.above(y), tronco);
		Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
		set(level, base.above(h - 1).relative(d), Blocks.DARK_OAK_FENCE.defaultBlockState());
		set(level, base.above(h).relative(d.getOpposite()), Blocks.DARK_OAK_FENCE.defaultBlockState());
	}

	// ================================================================ Tick do servidor

	/** Chamado a cada tick do servidor: executa as obras (orçamento por tick) e, a cada segundo, inicia postos e marcos próximos de jogadores. */
	public static void tickServidor(MinecraftServer server) {
		ServerLevel umbral = server.getLevel(Planos.UMBRAL);
		if (umbral != null && server.getTickCount() % 20 == 7 && !umbral.players().isEmpty()) {
			retomar(umbral);
			if (Planos.pontos(umbral).containsKey("chegada")) {
				atualizarAntigos(umbral);
				iniciarProximos(umbral);
				marcos(umbral);
			}
		}
		int orcamento = BLOCOS_POR_TICK;
		for (ResourceKey<Level> k : List.copyOf(ATIVAS.keySet())) {
			ServerLevel l = server.getLevel(k);
			if (l == null) {
				ATIVAS.remove(k);
				continue;
			}
			orcamento -= processar(l, orcamento);
			if (orcamento <= 0)
				break;
		}
	}

	/** Inicia os postos planejados cuja área já está carregada (sem gerar chunks). */
	static void iniciarProximos(ServerLevel level) {
		for (Planejado pl : planejar(level.getSeed())) {
			if (pl.indice() == 0 || iniciado(level, pl.indice()))
				continue;
			if (!carregado(level, pl.x(), pl.z(), raioObra(pl.tamanho())))
				continue;
			BlockPos o = escolherLocal(level, pl.x(), pl.z(), pl.tamanho());
			if (o != null)
				iniciarObra(level, pl.indice(), o, pl.tamanho());
		}
	}

	private static boolean carregado(ServerLevel level, int x, int z, int raio) {
		for (int cx = x - raio >> 4; cx <= x + raio >> 4; cx++)
			for (int cz = z - raio >> 4; cz <= z + raio >> 4; cz++)
				if (level.getChunkSource().getChunkNow(cx, cz) == null)
					return false;
		return true;
	}

	/**
	 * Lugar para um posto perto do planejado, só entre áreas já carregadas e SEM blocos de jogadores; prefere chão seco e,
	 * se não houver, faz um aterro. Null = nenhum lugar livre por enquanto (tenta de novo depois).
	 */
	@Nullable
	private static BlockPos escolherLocal(ServerLevel level, int px, int pz, int tamanho) {
		int raio = raioObra(tamanho);
		int[][] tentativas = {{0, 0}, {12, 0}, {-12, 0}, {0, 12}, {0, -12}, {16, 16}, {-16, 16}, {16, -16}, {-16, -16}, {40, 0}, {-40, 0}, {0, 40}, {0, -40}};
		BlockPos reserva = null;
		for (int[] t : tentativas) {
			int x = px + t[0], z = pz + t[1];
			if (!carregado(level, x, z, raio) || temBlocosAlheios(level, x, z, raio))
				continue;
			int y = nivel(level, x, z, raio);
			BlockPos o = new BlockPos(x, Math.clamp(y, level.getSeaLevel() + 1, 100), z);
			if (y > level.getSeaLevel() && y < 110 && level.getFluidState(new BlockPos(x, chao(level, x, z), z)).isEmpty())
				return o;
			if (reserva == null)
				reserva = o;
		}
		return reserva;
	}

	/** Altura média do terreno na área (nove amostras). */
	private static int nivel(ServerLevel level, int x, int z, int raio) {
		int soma = 0, passo = raio / 2;
		for (int a = -1; a <= 1; a++)
			for (int b = -1; b <= 1; b++)
				soma += chao(level, x + a * passo, z + b * passo);
		return Math.round(soma / 9F);
	}

	// ================================================================ Mundos existentes

	/** Blocos que o próprio Umbral gera (terreno e mato seco). */
	private static boolean natural(BlockState s) {
		return s.isAir() || s.is(Blocks.TUFF) || s.is(Blocks.MUD) || s.is(Blocks.PACKED_MUD) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.SOUL_SOIL) || s.is(Blocks.WATER)
				|| s.is(Blocks.DEAD_BUSH) || s.is(Blocks.BEDROCK);
	}

	/** Terreno do servidor de testes (Overworld plano ou comum): só vale fora do Umbral. */
	private static boolean naturalNaTerra(BlockState s) {
		return s.is(Blocks.GRASS_BLOCK) || s.is(net.minecraft.tags.BlockTags.DIRT) || s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) || s.is(net.minecraft.tags.BlockTags.REPLACEABLE);
	}

	/** Há, na área da obra, algum bloco que não é do terreno nem de uma construção do próprio mod? */
	static boolean temBlocosAlheios(ServerLevel level, int x, int z, int raio) {
		java.util.function.Predicate<BlockState> estranho = s -> !natural(s) && (level.dimension() == Planos.UMBRAL || !naturalNaTerra(s));
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int cx = x - raio >> 4; cx <= x + raio >> 4; cx++)
			for (int cz = z - raio >> 4; cz <= z + raio >> 4; cz++) {
				LevelChunk chunk = level.getChunk(cx, cz);
				for (int s = 0; s < chunk.getSectionsCount(); s++) {
					LevelChunkSection secao = chunk.getSection(s);
					if (secao.hasOnlyAir() || !secao.maybeHas(estranho)) // a paleta responde sem olhar bloco a bloco
						continue;
					int y0 = chunk.getSectionYFromSectionIndex(s) << 4;
					for (int k = 0; k < 4096; k++) {
						int bx = k & 15, bz = k >> 4 & 15, by = k >> 8;
						int wx = (cx << 4) + bx, wz = (cz << 4) + bz;
						if ((wx - x) * (wx - x) + (wz - z) * (wz - z) > raio * raio || !estranho.test(secao.getBlockState(bx, by, bz)))
							continue;
						if (!dentroDePosto(level, p.set(wx, y0 + by, wz)) && !marcoNosso(level, p))
							return true;
					}
				}
			}
		return false;
	}

	/** Poste de lanterna das trilhas (cerca + lanterna sobre barro compactado), posto pelo próprio mod. */
	private static boolean marcoNosso(ServerLevel level, BlockPos pos) {
		BlockPos p = pos;
		for (int k = 0; k < 4; k++) {
			BlockState s = level.getBlockState(p);
			if (k > 0 && s.is(Blocks.PACKED_MUD))
				return true;
			if (!s.is(Blocks.SPRUCE_FENCE) && !s.is(Blocks.DARK_OAK_FENCE) && !s.is(Blocks.LANTERN) && !s.is(Blocks.SOUL_LANTERN))
				return false;
			p = p.below();
		}
		return false;
	}

	/**
	 * Mundos começados antes do traçado novo: refaz cada posto antigo quando a área está carregada. O castelo fica ao
	 * norte da chegada de sempre; se houver construção de jogador no lugar, procura outro perto e o posto antigo fica
	 * como está (protegido). Enquanto não houver lugar livre carregado, nada muda.
	 */
	static void atualizarAntigos(ServerLevel level) {
		for (Planejado pl : planejar(level.getSeed()))
			if (versaoDoTracado(level, pl.indice()) == 1 && atualizarAntigo(level, pl.indice(), pl.tamanho()))
				return; // um por vez
	}

	/** Atualiza o posto {@code i}. Devolve true se a obra nova começou. */
	static boolean atualizarAntigo(ServerLevel level, int i, int tamanho) {
		int espera = ESPERA.getOrDefault(level.dimension(), 0);
		if (espera > 0) {
			ESPERA.put(level.dimension(), espera - 1); // procurar lugar é raro: no máximo a cada 5 s
			return false;
		}
		Map<String, Long> m = obras(level);
		BlockPos velho = new BlockPos(m.get("p" + i + ".x").intValue(), m.get("p" + i + ".y").intValue(), m.get("p" + i + ".z").intValue());
		int raio = raioObra(tamanho);
		BlockPos novo = null;
		if (tamanho == T_CASTELO) {
			int[][] d = {{0, 0}, {-110, -40}, {110, -40}, {0, -130}, {-130, 40}, {130, 40}, {-90, 100}, {90, 100}};
			for (int[] t : d) {
				int x = velho.getX() + t[0], z = velho.getZ() + 30 - PlanoCastelo.Z_CHEGADA + t[1];
				// A rampa vai um pouco além do escudo
				if (!carregado(level, x, z, raio + 8) || temBlocosAlheios(level, x, z, raio) || t[0] != 0 && temBlocosAlheios(level, x, z + 49, 5))
					continue;
				novo = t[0] == 0 && t[1] == 0 ? new BlockPos(x, velho.getY(), z) : new BlockPos(x, Math.clamp(nivel(level, x, z, raio), level.getSeaLevel() + 2, 100), z);
				break;
			}
		} else if (carregado(level, velho.getX(), velho.getZ(), raio))
			novo = temBlocosAlheios(level, velho.getX(), velho.getZ(), raio) ? escolherLocal(level, velho.getX(), velho.getZ(), tamanho) : velho;
		if (novo == null) {
			ESPERA.put(level.dimension(), 5);
			return false;
		}
		boolean mudou = Math.hypot(novo.getX() - velho.getX(), novo.getZ() - velho.getZ()) > 30;
		if (mudou) // o posto antigo continua de pé e protegido
			for (String k : new String[]{".x", ".y", ".z", ".t"})
				m.put("a" + i + k, m.getOrDefault("p" + i + k, 0L));
		Map<Integer, Obra> fila = ATIVAS.get(level.dimension());
		if (fila != null)
			fila.remove(i);
		salvarObras(level, m);
		registrar(level, i, novo, tamanho);
		for (ServerPlayer p : level.players())
			if (p.blockPosition().distSqr(novo) < 200 * 200)
				p.sendSystemMessage(Component.literal(i == 0
						? "As equipes de socorro começaram a ampliar o Posto Central. " + (mudou ? "Como há construções suas no antigo local, o novo Posto fica em outro ponto; a Central de Jornadas (K) mostra o caminho." : "Acompanhe de longe: leva cerca de um minuto.")
						: "Um posto avançado próximo está sendo refeito pelas equipes de socorro.").withStyle(ChatFormatting.AQUA));
		return true;
	}

	/** Marcos de orientação (raros): um poste com lanterna a cada {@link #PASSO_MARCO} blocos entre o Posto central e os demais. */
	static void marcos(ServerLevel level) {
		Map<String, Long> m = obras(level);
		boolean mudou = false;
		for (Planejado pl : planejar(level.getSeed())) {
			if (pl.indice() == 0)
				continue;
			double dist = Math.sqrt((double) pl.x() * pl.x() + (double) pl.z() * pl.z());
			for (int k = 1; k * PASSO_MARCO < dist - 24; k++) {
				String chave = "m" + pl.indice() + "_" + k + ".ok";
				if (m.containsKey(chave))
					continue;
				int x = (int) Math.round(pl.x() * (k * PASSO_MARCO / dist)) + 3, z = (int) Math.round(pl.z() * (k * PASSO_MARCO / dist));
				BlockPos base = new BlockPos(x, 0, z);
				if (!level.isLoaded(base))
					continue;
				int y = chao(level, x, z);
				BlockPos c = new BlockPos(x, y, z);
				if (naAreaDeObra(level, x, z)) {
					m.put(chave, 1L); // dentro de um posto não precisa de marco
					mudou = true;
					continue;
				}
				set(level, c, Blocks.PACKED_MUD.defaultBlockState());
				set(level, c.above(), Blocks.SPRUCE_FENCE.defaultBlockState());
				set(level, c.above(2), Blocks.SPRUCE_FENCE.defaultBlockState());
				set(level, c.above(3), Blocks.LANTERN.defaultBlockState());
				m.put(chave, 1L);
				mudou = true;
			}
		}
		if (mudou)
			salvarObras(level, m);
	}

	/** O ponto cai na área de algum posto já registrado? */
	private static boolean naAreaDeObra(ServerLevel level, int x, int z) {
		Map<String, Long> m = obras(level);
		for (int i = 0; i < POSTOS; i++)
			if (m.containsKey("p" + i + ".y") && Math.hypot(m.get("p" + i + ".x") - x, m.get("p" + i + ".z") - z) <= raioObra(m.getOrDefault("p" + i + ".t", 0L).intValue()) + 2)
				return true;
		return false;
	}

	// ================================================================ Consultas

	/** Centro do piso, tamanho e versão de um posto já registrado (ou null). */
	@Nullable
	static int[] registro(ServerLevel level, int i) {
		Map<String, Long> m = obras(level);
		Long y = m.get("p" + i + ".y");
		return y == null ? null : new int[]{m.get("p" + i + ".x").intValue(), y.intValue(), m.get("p" + i + ".z").intValue(), m.getOrDefault("p" + i + ".t", 0L).intValue(), versaoDoTracado(level, i)};
	}

	/** Um ponto nomeado do posto {@code i} (ex.: "_caldo"), ou null. */
	@Nullable
	public static BlockPos ponto(ServerLevel level, int i, String nome) {
		return Planos.ponto(level, "posto_" + i + nome);
	}

	/** Índice do posto (qualquer traçado) cuja área protegida contém a posição, ou -1. */
	public static int indiceEm(ServerLevel level, BlockPos pos) {
		for (int[] c : caixasDe(level))
			if (naCaixa(c, pos))
				return c[7];
		return -1;
	}

	/** Centros (piso + 1) dos postos já iniciados neste Level. */
	public static List<BlockPos> postos(ServerLevel level) {
		List<BlockPos> r = new ArrayList<>();
		Map<String, Long> p = Planos.pontos(level);
		for (int i = 0; i < POSTOS; i++) {
			Long v = p.get("posto_" + i);
			if (v != null)
				r.add(BlockPos.of(v));
		}
		return r;
	}

	/** Índice do posto iniciado mais próximo (ou -1). */
	public static int maisProximo(ServerLevel level, BlockPos de) {
		Map<String, Long> p = Planos.pontos(level);
		int melhor = -1;
		double md = Double.MAX_VALUE;
		for (int i = 0; i < POSTOS; i++) {
			Long v = p.get("posto_" + i);
			if (v == null)
				continue;
			double d = BlockPos.of(v).distSqr(de);
			if (d < md) {
				md = d;
				melhor = i;
			}
		}
		return melhor;
	}

	/** Distância (blocos) até o posto iniciado mais próximo; MAX_VALUE se não houver. */
	public static double distanciaPosto(ServerLevel level, BlockPos de) {
		int i = maisProximo(level, de);
		return i < 0 ? Double.MAX_VALUE : Math.sqrt(BlockPos.of(Planos.pontos(level).get("posto_" + i)).distSqr(de));
	}

	/** O bloco pertence à construção de algum Posto de Socorro (proteção contra quebra/colocação/explosão)? */
	public static boolean dentroDePosto(Level level, BlockPos pos) {
		if (!(level instanceof ServerLevel sl))
			return false;
		return indiceEm(sl, pos) >= 0;
	}

	private static List<int[]> caixasDe(ServerLevel level) {
		return CAIXAS.computeIfAbsent(level.dimension(), k -> caixas(level));
	}

	/** {x0, y0, z0, x1, y1, z1, raio (0 = caixa inteira), índice}. */
	private static boolean naCaixa(int[] c, BlockPos p) {
		if (p.getX() < c[0] || p.getX() > c[3] || p.getY() < c[1] || p.getY() > c[4] || p.getZ() < c[2] || p.getZ() > c[5])
			return false;
		int dx = p.getX() - (c[0] + c[3]) / 2, dz = p.getZ() - (c[2] + c[5]) / 2;
		return c[6] == 0 || dx * dx + dz * dz <= c[6] * c[6];
	}

	private static List<int[]> caixas(ServerLevel level) {
		List<int[]> r = new ArrayList<>();
		Map<String, Long> m = obras(level);
		for (int i = 0; i < 100; i++)
			for (String b : new String[]{"p", "a"}) {
				Long y = m.get(b + i + ".y");
				if (y == null)
					continue;
				int x = m.get(b + i + ".x").intValue(), z = m.get(b + i + ".z").intValue(), t = m.getOrDefault(b + i + ".t", 0L).intValue();
				if (b.equals("p") && versaoDoTracado(level, i) >= VERSAO) {
					int re = raioEscudo(t);
					r.add(new int[]{x - re, y.intValue() - 4, z - re, x + re, y.intValue() + 45, z + re, re, i});
				} else {
					int[] dim = dimensoes(t);
					r.add(new int[]{x - dim[0] - 1, y.intValue() - 1, z - dim[1] - 1, x + dim[0] + 1, y.intValue() + dim[2] + 4, z + dim[1] + 7, 0, i});
				}
			}
		return r;
	}

	// ================================================================ NPCs dos postos (lookup por ID, tolerante)

	public static EntityType<?> tipo(String id) {
		return BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, id)).orElse(null);
	}

	@Nullable
	public static Entity colocar(ServerLevel level, EntityType<?> tipo, BlockPos pos, float yRot) {
		Entity e = tipo.create(level, EntitySpawnReason.STRUCTURE);
		if (e == null)
			return null;
		e.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yRot, 0F);
		if (e instanceof Mob mob) {
			mob.setYHeadRot(yRot);
			mob.setYBodyRot(yRot);
			mob.setPersistenceRequired();
			mob.setHomeTo(pos, 4);
		}
		level.addFreshEntity(e);
		return e;
	}

	/** Equipes dos postos concluídos perto de {@code perto} (papéis diferentes) e Espíritos perdidos nas rotas. */
	public static void verificarNpcs(ServerLevel level, BlockPos perto) {
		Map<String, Long> p = Planos.pontos(level);
		for (int i = 0; i < POSTOS; i++) {
			Long centro = p.get("posto_" + i);
			if (centro == null || !concluido(level, i) || BlockPos.of(centro).distSqr(perto) > 80 * 80)
				continue;
			if (versaoDoTracado(level, i) < VERSAO)
				continue; // será refeito em instantes
			EquipePostos.povoar(level, i);
			int[] g = registro(level, i);
			BlockPos rota = new BlockPos(g[0] + raioEscudo(g[3]) + 8, g[1], g[2] + 12);
			EntityType<?> sofredor = tipo("espirito_sofredor");
			if (i > 0 && sofredor != null && level.isPositionEntityTicking(rota) && level.getEntities(sofredor, new AABB(rota).inflate(16), e -> true).isEmpty())
				colocar(level, sofredor, new BlockPos(rota.getX(), chao(level, rota.getX(), rota.getZ()) + 1, rota.getZ()), 0F);
		}
		if (p.containsKey("chegada")) {
			BlockPos c = BlockPos.of(p.get("chegada"));
			EntityType<?> sofredor = tipo("espirito_sofredor");
			if (sofredor != null && c.distSqr(perto) < 64 * 64 && level.isPositionEntityTicking(c) && level.getEntities(sofredor, new AABB(c).inflate(24), e -> true).size() < 2)
				for (int[] d : new int[][]{{7, -4}, {-8, 3}}) {
					int x = c.getX() + d[0], z = c.getZ() + d[1];
					colocar(level, sofredor, new BlockPos(x, chao(level, x, z) + 1, z), 0F);
				}
		}
	}
}
