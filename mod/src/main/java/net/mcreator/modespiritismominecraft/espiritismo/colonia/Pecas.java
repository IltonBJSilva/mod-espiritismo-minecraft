package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Chao;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Paleta, formas e mobiliário comuns das peças de Nosso Lar. Tudo escreve num {@link Lote} (nada toca o mundo aqui).
 * Ordem dentro de cada peça: estrutura → interior → placas (depois do bloco que as sustenta) → plantas (depois do
 * chão final).
 * <p>
 * Paleta (PROMPT V3 §15.2): quartzo, calcita e diorito polido nas paredes e pisos; vidro azul-claro; prismarine
 * (verde-água) nas faixas e margens; cobre oxidado nas cúpulas e agulhas; ouro e luz morna (froglight) nos remates.
 */
public final class Pecas {
	private Pecas() {
	}

	static final BlockState AR = Blocks.AIR.defaultBlockState();
	static final BlockState GRAMA = Blocks.GRASS_BLOCK.defaultBlockState();
	static final BlockState CALCITA = Blocks.CALCITE.defaultBlockState();
	static final BlockState DIORITO = Blocks.POLISHED_DIORITE.defaultBlockState();
	static final BlockState QUARTZO_LISO = Blocks.SMOOTH_QUARTZ.defaultBlockState();
	static final BlockState TIJOLO_QUARTZO = Blocks.QUARTZ_BRICKS.defaultBlockState();
	static final BlockState PILAR = Blocks.QUARTZ_PILLAR.defaultBlockState();
	static final BlockState CINZELADO = Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
	static final BlockState LANTERNA_MAR = Blocks.SEA_LANTERN.defaultBlockState();
	static final BlockState AGUA = Blocks.WATER.defaultBlockState();
	static final BlockState PRISMARINE = Blocks.PRISMARINE_BRICKS.defaultBlockState();
	static final BlockState PRISMARINE_ESCURO = Blocks.DARK_PRISMARINE.defaultBlockState();
	static final BlockState COBRE = Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState();
	static final BlockState COBRE_CORTADO = Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState();
	static final BlockState OURO = Blocks.GOLD_BLOCK.defaultBlockState();
	static final BlockState LUZ = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
	static final BlockState VIDRO = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
	static final BlockState VIDRO_BRANCO = Blocks.WHITE_STAINED_GLASS.defaultBlockState();
	static final BlockState CONCRETO = Blocks.WHITE_CONCRETE.defaultBlockState();
	static final BlockState ESTANTE = Blocks.BOOKSHELF.defaultBlockState();
	static final BlockState FOLHAS = Blocks.AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
	static final BlockState FOLHAS_FLOR = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
	static final BlockState TABUA = Blocks.BIRCH_PLANKS.defaultBlockState();
	static final BlockState FUNDO_LAGO = Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState();
	static final BlockState TERRA_CLARA = Blocks.WHITE_CONCRETE.defaultBlockState();
	/** Lilás das cenas do filme: usado só em detalhes de cobertura. */
	static final BlockState LILAS_CLARO = Blocks.PURPUR_BLOCK.defaultBlockState();

	/** Altura (relativa ao chão) do farol no alto da Governadoria. */
	public static final int Y_FAROL = 104;

	/**
	 * Identidade visual de um prédio: parede, rodapé, faixa de remate, vidro, forro e cor do texto das placas.
	 */
	record Estilo(BlockState parede, BlockState base, BlockState faixa, BlockState vidro, BlockState teto, ChatFormatting cor) {
	}

	static final Estilo CLASSICO = new Estilo(TIJOLO_QUARTZO, DIORITO, PRISMARINE, VIDRO, QUARTZO_LISO, ChatFormatting.DARK_BLUE);

	// ================================================================ Chão

	static BlockState chaoBloco(Chao c, int dx, int dz) {
		return switch (c) {
			case PRACA -> pisoPraca(dx, dz);
			case AVENIDA -> {
				double d = LayoutColonia.eixoAvenida(dx, dz);
				if (d < 0.6) {
					int r = (int) Math.round(LayoutColonia.raio(dx, dz));
					yield r % 10 == 0 ? LANTERNA_MAR : DIORITO;
				}
				yield CALCITA;
			}
			case BORDA -> DIORITO;
			case ALAMEDA -> ((dx * 7 + dz * 13) & 3) == 0 ? DIORITO : CALCITA;
			case MURO -> QUARTZO_LISO;
			case MARGEM -> PRISMARINE;
			case PONTE -> TIJOLO_QUARTZO;
			case AGUA -> LayoutColonia.lagoBosque(dx, dz) <= 1.0 ? Blocks.SAND.defaultBlockState() : PRISMARINE_ESCURO;
			default -> GRAMA;
		};
	}

	/** Piso da praça: anéis de diorito, doze raios de prismarine e miolo xadrez de quartzo e calcita. */
	static BlockState pisoPraca(int dx, int dz) {
		double r = LayoutColonia.raio(dx, dz);
		if (r > LayoutColonia.R_PRACA - 1.6)
			return CINZELADO;
		int ri = (int) Math.round(r);
		if (ri == 58 || ri == 59)
			return PRISMARINE;
		if (ri % 12 == 0 && ri > 0)
			return DIORITO;
		for (int a = 0; a < 360; a += 30) {
			double d = LayoutColonia.distRaio(dx, dz, a);
			if (d < 0.6 && ri % 12 == 6)
				return LANTERNA_MAR;
			if (d < 1.6 && r > 48)
				return PRISMARINE;
		}
		return ((dx + dz) & 1) == 0 ? QUARTZO_LISO : CALCITA;
	}

	// ================================================================ Flores e árvores

	private static final Block[] FLORES = {Blocks.POPPY, Blocks.DANDELION, Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.ALLIUM,
			Blocks.WHITE_TULIP, Blocks.PINK_TULIP, Blocks.ORANGE_TULIP, Blocks.RED_TULIP, Blocks.BLUE_ORCHID};
	/** Flores por cor, para canteiros desenhados: 0 branco, 1 azul, 2 rosa, 3 amarelo, 4 vermelho, 5 laranja, 6 lilás. */
	private static final Block[][] POR_COR = {{Blocks.WHITE_TULIP, Blocks.OXEYE_DAISY, Blocks.LILY_OF_THE_VALLEY, Blocks.AZURE_BLUET}, {Blocks.CORNFLOWER, Blocks.BLUE_ORCHID},
			{Blocks.PINK_TULIP}, {Blocks.DANDELION}, {Blocks.POPPY, Blocks.RED_TULIP}, {Blocks.ORANGE_TULIP}, {Blocks.ALLIUM}};
	private static final Block[] ALTAS = {Blocks.LILAC, Blocks.PEONY, Blocks.ROSE_BUSH};
	static final int BRANCO = 0, AZUL = 1, ROSA = 2, AMARELO = 3, VERMELHO = 4, LARANJA = 5, LILAS = 6;

	static BlockState flor(RandomSource r) {
		return FLORES[r.nextInt(FLORES.length)].defaultBlockState();
	}

	/** Flor de uma cor (a variedade dentro da cor é escolhida por {@code variacao}). */
	static BlockState florDeCor(int cor, int variacao) {
		Block[] f = POR_COR[Math.floorMod(cor, POR_COR.length)];
		return f[Math.floorMod(variacao, f.length)].defaultBlockState();
	}

	static BlockState florAlta(RandomSource r) {
		return ALTAS[r.nextInt(ALTAS.length)].defaultBlockState();
	}

	/** Tapete de pétalas ou flores silvestres (1 a 4 por bloco). */
	static BlockState petalas(RandomSource r) {
		Block b = r.nextBoolean() ? Blocks.PINK_PETALS : Blocks.WILDFLOWERS;
		return b.defaultBlockState().setValue(FlowerBedBlock.AMOUNT, 1 + r.nextInt(4)).setValue(FlowerBedBlock.FACING, Direction.from2DDataValue(r.nextInt(4)));
	}

	static BlockState escada(Block b, Direction f) {
		return b.defaultBlockState().setValue(StairBlock.FACING, f);
	}

	static BlockState laje(Block b, SlabType t) {
		return b.defaultBlockState().setValue(SlabBlock.TYPE, t);
	}

	/** Tronco e folhas: 0 carvalho, 1 bétula, 2 cerejeira, 3 azaleia florida, 4 lilás, 5 alaranjada (as duas do mod). */
	private static BlockState[] madeira(int tipo) {
		Block t = switch (tipo) {
			case 1, 5 -> Blocks.BIRCH_LOG;
			case 2 -> Blocks.CHERRY_LOG;
			case 4 -> Blocks.PALE_OAK_LOG;
			default -> Blocks.OAK_LOG;
		};
		Block f = switch (tipo) {
			case 1 -> Blocks.BIRCH_LEAVES;
			case 2 -> Blocks.CHERRY_LEAVES;
			case 3 -> Blocks.FLOWERING_AZALEA_LEAVES;
			case 4 -> RegistroColonia.FOLHAS_LILASES.get();
			case 5 -> RegistroColonia.FOLHAS_ALARANJADAS.get();
			default -> Blocks.OAK_LEAVES;
		};
		return new BlockState[]{t.defaultBlockState(), f.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)};
	}

	/** Árvore solta, de tamanho e copa variados. */
	static void arvore(Lote l, BlockPos base, RandomSource r, int tipo) {
		BlockState[] m = madeira(tipo);
		BlockState folha = m[1], folha2 = tipo == 3 ? FOLHAS : folha;
		int h = 4 + r.nextInt(4);
		boolean larga = tipo == 2 || tipo == 4 || r.nextInt(3) == 0;
		for (int y = 0; y < h; y++)
			l.bloco(base.above(y), m[0]);
		int raioMax = larga ? 3 : 2;
		for (int dy = h - 2; dy <= h + 1; dy++) {
			int raio = dy >= h ? raioMax - 1 : raioMax;
			for (int dx = -raio; dx <= raio; dx++)
				for (int dz = -raio; dz <= raio; dz++) {
					boolean corta = r.nextBoolean(), outra = r.nextInt(3) == 0; // (sorteia sempre: o desenho não depende do chunk)
					if (Math.abs(dx) == raio && Math.abs(dz) == raio && (dy == h + 1 || corta || raio == 3))
						continue;
					if (dx == 0 && dz == 0 && dy < h)
						continue;
					l.seLivre(base.offset(dx, dy, dz), outra ? folha2 : folha);
				}
		}
	}

	/** Árvore de alameda: copa arredondada e regular, tronco de 5. */
	static void arvoreAlameda(Lote l, BlockPos base, int tipo) {
		BlockState[] m = madeira(tipo);
		for (int y = 0; y < 5; y++)
			l.bloco(base.above(y), m[0]);
		for (int dy = -2; dy <= 2; dy++)
			for (int dx = -2; dx <= 2; dx++)
				for (int dz = -2; dz <= 2; dz++) {
					if (dx * dx + dy * dy + dz * dz > 6 || (dx == 0 && dz == 0 && dy < 0))
						continue;
					l.seLivre(base.offset(dx, 5 + dy, dz), m[1]);
				}
	}

	// ================================================================ Mobiliário urbano

	/**
	 * Banco oval que paira a meio bloco do gramado (inspirado nas cenas do filme): plataforma clara, três assentos virados
	 * para o sul, onde está a Terra, e um degrau para subir.
	 */
	static void bancoOval(Lote l, BlockPos c) {
		for (int x = -3; x <= 3; x++)
			for (int z = -1; z <= 2; z++) {
				if (Math.abs(x) == 3 && (z == -1 || z == 2))
					continue;
				l.bloco(c.offset(x, 0, z), laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
			}
		for (int x = -1; x <= 1; x++)
			l.bloco(c.offset(x, 1, 0), escada(Blocks.QUARTZ_STAIRS, Direction.NORTH));
		for (int s : new int[]{-1, 1}) {
			l.bloco(c.offset(s * 2, 1, 0), laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
			l.bloco(c.offset(s * 3, 1, 0), Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState());
		}
		for (int x = -1; x <= 1; x++)
			l.bloco(c.offset(x, 0, 3), laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
	}

	/** Feixe fino de luz azul que sobe do gramado: um farol embutido no chão, sob vidro. {@code c} no nível do chão. */
	static void feixe(Lote l, BlockPos c) {
		for (int x = -1; x <= 1; x++)
			for (int z = -1; z <= 1; z++) {
				l.bloco(c.offset(x, -1, z), Blocks.IRON_BLOCK.defaultBlockState());
				l.bloco(c.offset(x, 0, z), x == 0 && z == 0 ? Blocks.BEACON.defaultBlockState() : CINZELADO);
			}
		l.bloco(c.above(), VIDRO);
	}

	/** Poste de luz: base cinzelada, fuste fino (muro de diorito) e luminária morna com tampa. */
	static void poste(Lote l, BlockPos base, int altura) {
		l.bloco(base, CINZELADO);
		for (int i = 1; i < altura; i++)
			l.bloco(base.above(i), Blocks.DIORITE_WALL.defaultBlockState());
		l.bloco(base.above(altura), LUZ);
		l.bloco(base.above(altura + 1), laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
	}

	/**
	 * Fonte redonda: bacia de raio {@code raio} (borda de quartzo, fundo de prismarine), água na altura da borda e uma
	 * coluna central de onde a água cai. {@code c} = centro, no nível do chão.
	 */
	static void fonte(Lote l, BlockPos c, int raio, int alturaColuna) {
		for (int x = -raio - 1; x <= raio + 1; x++)
			for (int z = -raio - 1; z <= raio + 1; z++) {
				if (!Quadro.dentro(x, z, raio + 1))
					continue;
				boolean borda = !Quadro.dentro(x, z, raio);
				l.bloco(c.offset(x, 0, z), borda ? CINZELADO : PRISMARINE);
				l.bloco(c.offset(x, 1, z), borda ? laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM) : AR);
			}
		// A borda de laje não segura água: a água fica no nível do chão, numa bacia rebaixada.
		for (int x = -raio; x <= raio; x++)
			for (int z = -raio; z <= raio; z++)
				if (Quadro.dentro(x, z, raio)) {
					l.bloco(c.offset(x, -1, z), PRISMARINE);
					l.bloco(c.offset(x, 0, z), x == 0 && z == 0 ? CINZELADO : AGUA);
				}
		for (int y = 1; y <= alturaColuna; y++)
			l.bloco(c.above(y), y == alturaColuna ? LANTERNA_MAR : PILAR);
		if (alturaColuna >= 2 && raio >= 2)
			l.bloco(c.above(alturaColuna + 1), AGUA);
	}

	/** Espelho d'água retangular rebaixado (borda cinzelada no nível do chão). Coordenadas absolutas. */
	static void espelho(Quadro q, int x0, int z0, int x1, int z1, int y) {
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++) {
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				q.s(x, y - 1, z, PRISMARINE);
				q.s(x, y, z, borda ? CINZELADO : AGUA);
			}
	}

	/**
	 * Totem de sinalização pública: coluna com luminária e até quatro placas, uma por face. A placa da face F é lida
	 * por quem vem do lado F; por isso mostra o que fica adiante (na direção oposta a F).
	 */
	static void totem(Lote l, int dx, int dz) {
		BlockPos base = l.origem().offset(dx, 1, dz);
		l.bloco(base, CINZELADO);
		l.bloco(base.above(), PILAR);
		l.bloco(base.above(2), PILAR);
		l.bloco(base.above(3), LUZ);
		l.bloco(base.above(4), laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
		Map<String, BlockPos> pontos = LayoutColonia.pontosRelativos();
		for (Direction face : Direction.Plane.HORIZONTAL) {
			Direction rumo = face.getOpposite();
			List<String> nomes = new ArrayList<>();
			List<Double> dist = new ArrayList<>();
			for (var e : LayoutColonia.locaisSinalizados().entrySet()) {
				BlockPos p = pontos.get(e.getValue());
				if (p == null)
					continue;
				double vx = p.getX() - dx, vz = p.getZ() - dz;
				double d = Math.sqrt(vx * vx + vz * vz);
				if (d < 12)
					continue;
				double adiante = (vx * rumo.getStepX() + vz * rumo.getStepZ()) / d;
				if (adiante < 0.82)
					continue; // fora de um cone de ~35° para cada lado
				int i = 0;
				while (i < dist.size() && dist.get(i) < d)
					i++;
				nomes.add(i, e.getKey());
				dist.add(i, d);
			}
			if (nomes.isEmpty())
				continue;
			String[] linhas = new String[4];
			linhas[0] = "↑ em frente";
			for (int i = 1; i < 4; i++)
				linhas[i] = i - 1 < nomes.size() ? nomes.get(i - 1) : "";
			l.placa(base.above(1).relative(face), face, ChatFormatting.DARK_BLUE, linhas);
		}
	}

	// ================================================================ Corpo de prédio

	/**
	 * Casca retangular: rodapé, paredes com pilastras a cada 4 blocos (simétricas em relação ao centro) e janelas
	 * verticais entre elas, faixa de remate, cornija e parapeito com luminárias nos cantos; forro com claraboias e
	 * lanternas. O piso fica por conta de quem chama. {@code y0} = primeira fiada da parede; {@code altura} = fiadas
	 * até a faixa (inclusive).
	 */
	static void corpo(Quadro q, int x0, int z0, int x1, int z1, int y0, int altura, Estilo e, boolean forro) {
		int topo = y0 + altura; // cornija
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++) {
				boolean bx = x == x0 || x == x1, bz = z == z0 || z == z1;
				if (!bx && !bz) {
					if (forro) {
						boolean luz = Math.floorMod(x, 4) == 2 && Math.floorMod(z, 4) == 2;
						boolean claraboia = Math.floorMod(x, 8) < 2 && Math.floorMod(z, 8) < 2;
						q.s(x, topo, z, luz ? LANTERNA_MAR : claraboia ? e.vidro() : e.teto());
					}
					continue;
				}
				boolean canto = bx && bz;
				int i = bx ? z : x; // posição ao longo da parede (simétrica em torno de 0)
				int m = Math.floorMod(Math.abs(i), 4);
				boolean pilastra = canto || m == 0;
				boolean janela = !pilastra && m == 2;
				for (int y = y0; y < topo; y++) {
					BlockState s;
					if (pilastra)
						s = y == topo - 1 ? CINZELADO : PILAR;
					else if (y == y0)
						s = e.base();
					else if (y == topo - 1)
						s = e.faixa();
					else if (janela && y >= y0 + 1 && y <= topo - 3)
						s = e.vidro();
					else
						s = e.parede();
					q.s(x, y, z, s);
				}
				q.s(x, topo, z, QUARTZO_LISO);
				q.s(x, topo + 1, z, canto ? LUZ : laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
			}
	}

	/** Piso xadrez discreto com moldura. */
	static void piso(Quadro q, int x0, int z0, int x1, int z1, int y, BlockState a, BlockState b) {
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++) {
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				q.s(x, y, z, borda ? TIJOLO_QUARTZO : ((x + z) & 1) == 0 ? a : b);
			}
	}

	/**
	 * Entrada monumental na fachada sul local (z = {@code zf}): vão de (2·meio+1) × {@code altura}, ombreiras de pilar,
	 * marquise apoiada em duas colunas dois blocos à frente e a placa do nome na testeira.
	 */
	static void portico(Quadro q, int zf, int y0, int meio, int altura, Estilo e, String... nome) {
		for (int x = -meio; x <= meio; x++)
			for (int y = y0; y < y0 + altura; y++)
				q.s(x, y, zf, AR);
		for (int y = y0; y < y0 + altura; y++)
			for (int s : new int[]{-1, 1}) {
				q.s(s * (meio + 1), y, zf, PILAR);
				q.s(s * (meio + 1), y, zf + 2, PILAR);
			}
		for (int x = -meio - 1; x <= meio + 1; x++) {
			q.s(x, y0 + altura, zf, CINZELADO);
			q.s(x, y0 + altura, zf + 1, QUARTZO_LISO);
			q.s(x, y0 + altura, zf + 2, Math.abs(x) == meio + 1 ? LUZ : e.faixa());
			q.s(x, y0 + altura + 1, zf + 2, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
			q.s(x, y0 + altura + 1, zf + 1, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
		}
		q.placa(0, y0 + altura, zf + 3, Direction.SOUTH, e.cor(), nome);
		// Soleira
		for (int x = -meio - 1; x <= meio + 1; x++)
			for (int z = zf + 1; z <= zf + 2; z++)
				q.s(x, y0 - 1, z, Math.abs(x) == meio + 1 ? CINZELADO : CALCITA);
	}

	/** Lance reto de escada (largura {@code larg}, perpendicular ao sentido) subindo no sentido {@code dir}, de y0 até y0+altura. */
	static void escadaReta(Quadro q, int x, int y0, int z, Direction dir, int altura, int larg) {
		for (int i = 0; i < altura; i++)
			for (int w = 0; w < larg; w++) {
				boolean eixoX = dir.getAxis() == Direction.Axis.X;
				int px = x + (eixoX ? 0 : w) + dir.getStepX() * i, pz = z + (eixoX ? w : 0) + dir.getStepZ() * i;
				q.s(px, y0 + i, pz, escada(Blocks.QUARTZ_STAIRS, dir));
				for (int y = y0; y < y0 + i; y++)
					q.s(px, y, pz, TIJOLO_QUARTZO);
				for (int y = y0 + i + 1; y <= y0 + i + 3; y++)
					q.s(px, y, pz, AR);
			}
	}

	/** Vaso de flor (entra como planta: só com o apoio pronto). */
	static void vaso(Quadro q, int x, int y, int z, int qual) {
		Block[] vasos = {Blocks.POTTED_WHITE_TULIP, Blocks.POTTED_LILY_OF_THE_VALLEY, Blocks.POTTED_AZURE_BLUET, Blocks.POTTED_BLUE_ORCHID, Blocks.POTTED_ALLIUM, Blocks.POTTED_CORNFLOWER,
				Blocks.POTTED_OXEYE_DAISY, Blocks.POTTED_PINK_TULIP, Blocks.POTTED_FERN};
		q.planta(x, y, z, vasos[Math.floorMod(qual, vasos.length)].defaultBlockState());
	}

	/** Lustre: corrente e lanterna pendurada no forro (y = bloco logo abaixo do forro). */
	static void lustre(Quadro q, int x, int y, int z, int corrente) {
		for (int i = 0; i < corrente; i++)
			q.s(x, y - i, z, Blocks.IRON_CHAIN.defaultBlockState());
		q.planta(x, y - corrente, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	// ================================================================ Caminhos de acesso

	/** Parâmetros do caminho de acesso de um edifício: {início, meia-largura, comprimento máximo, canteiros (0/1)}, ou null. */
	static int[] parametrosAcesso(Edificio e) {
		return switch (e.tipo()) {
			case MINISTERIO, CAMARAS -> new int[]{3, 2, 40, 1};
			case HOSPITAL, BIBLIOTECA, ESCOLA, AUDITORIO, OFICINAS -> new int[]{3, 1, 90, 1};
			case RESERVATORIO, TORRE, CAMPO_MUSICA, JARDIM, PAVILHAO, GLICINIAS, CASCATA, MIRANTE_TERRA -> new int[]{1, 1, 90, 0};
			case POSTO, MIRANTE -> new int[]{1, 1, 40, 0};
			case PREDIO, PRACINHA -> new int[]{1, 1, 14, 0};
			case ESTACAO -> new int[]{1, 1, 14, 0};
			case CASA -> new int[]{2, 0, 16, 0};
			default -> null;
		};
	}

	/**
	 * Células do caminho de acesso de {@code e}: {x, z, d (afastamento lateral), k (passo)}; |d| == meio+1 são os
	 * canteiros. Depende só do traçado (serve também para o paisagismo desviar delas).
	 */
	static List<int[]> celulasAcesso(Edificio e) {
		List<int[]> cel = new ArrayList<>();
		int[] par = parametrosAcesso(e);
		if (par == null)
			return cel;
		int sx = e.porta().getStepX(), sz = e.porta().getStepZ();
		int lx = e.porta().getClockWise().getStepX(), lz = e.porta().getClockWise().getStepZ();
		int[] f = e.frente(par[0]);
		for (int k = 0; k < par[2]; k++) {
			int x = f[0] + sx * k, z = f[1] + sz * k;
			if (LayoutColonia.chao(x, z) != Chao.GRAMA || LayoutColonia.raio(x, z) > LayoutColonia.R_MURO - 6 || LayoutColonia.relevo(x, z) > 0)
				break;
			if (outroEdificio(x, z, e))
				break;
			for (int d = -par[1] - par[3]; d <= par[1] + par[3]; d++) {
				int px = x + lx * d, pz = z + lz * d;
				if (LayoutColonia.chao(px, pz) != Chao.GRAMA || outroEdificio(px, pz, e) || LayoutColonia.relevo(px, pz) > 0)
					continue;
				cel.add(new int[]{px, pz, d, k});
			}
		}
		return cel;
	}

	/** Caminho calçado da porta do edifício até a via mais próxima; nos prédios públicos, ladeado por flores e postes baixos. */
	static void acesso(Lote l, Edificio e) {
		int[] par = parametrosAcesso(e);
		if (par == null)
			return;
		RandomSource r = RandomSource.create(e.id().hashCode() * 31L + 7);
		BlockPos o = l.origem();
		for (int[] c : celulasAcesso(e)) {
			int d = Math.abs(c[2]), k = c[3];
			if (d <= par[1])
				l.r(c[0], 0, c[1], d == par[1] && par[1] > 0 ? DIORITO : CALCITA);
			else if (!Paisagem.pertoDePonto(c[0], c[1])) {
				if (k % 6 == 3)
					poste(l, o.offset(c[0], 1, c[1]), 2);
				else
					l.planta(o.offset(c[0], 1, c[1]), florDeCor(k / 6 + (c[2] > 0 ? 1 : 0), r.nextInt(4)));
			}
		}
	}

	private static boolean outroEdificio(int x, int z, Edificio proprio) {
		if (!LayoutColonia.dentroDeEdificio(x, z, 0))
			return false;
		return !proprio.contem(x, z, 0);
	}

	// ================================================================ Mirante (mesma geometria da versão anterior)

	static void mirante(Lote l, BlockPos c) {
		int topo = 5;
		BlockState pedra = TIJOLO_QUARTZO;
		for (int x = -3; x <= 3; x++)
			for (int z = -3; z <= 3; z++)
				for (int y = 1; y <= topo; y++)
					l.bloco(c.offset(x, y, z), (y == topo) ? QUARTZO_LISO : (y == topo - 1 && (Math.abs(x) == 3 || Math.abs(z) == 3)) ? PRISMARINE : pedra);
		for (int i = 0; i < topo; i++) {
			BlockPos p = c.offset(-8 + i, 1 + i, 0);
			for (int dz = -1; dz <= 1; dz++) {
				l.bloco(p.offset(0, 0, dz), escada(Blocks.QUARTZ_STAIRS, Direction.EAST));
				for (int y = 1; y <= i; y++)
					l.bloco(p.offset(0, -y, dz), pedra);
			}
		}
		for (int x = -3; x <= 3; x++) {
			l.bloco(c.offset(x, topo + 1, -3), pedra);
			l.bloco(c.offset(x, topo + 2, -3), pedra);
			l.bloco(c.offset(x, topo + 1, 3), Blocks.BIRCH_FENCE.defaultBlockState());
		}
		for (int z = -3; z <= 3; z++) {
			l.bloco(c.offset(3, topo + 1, z), pedra);
			l.bloco(c.offset(3, topo + 2, z), pedra);
			if (z != 0)
				l.bloco(c.offset(-3, topo + 1, z), Blocks.BIRCH_FENCE.defaultBlockState());
		}
		// Escala dos mundos (O Evangelho segundo o Espiritismo, cap. III, item 4)
		String[][] mundos = {{"Mundos", "primitivos", "primeiras", "encarnações"}, {"Mundos de", "expiação", "e provas", "(a Terra)"},
				{"Mundos de", "regeneração", "as almas se", "renovam"}, {"Mundos ditosos", "ou felizes", "o bem supera", "o mal"},
				{"Mundos celestes", "ou divinos", "morada dos", "Espíritos puros"}};
		for (int i = 0; i < 5; i++)
			l.placa(c.offset(-2 + i, topo + 2, -2), Direction.SOUTH, ChatFormatting.DARK_BLUE, mundos[i]);
		l.placa(c.offset(0, topo + 1, -2), Direction.SOUTH, ChatFormatting.DARK_GREEN, "Escala dos", "mundos", "ESE, cap. III", "");
		// Escala espírita (O Livro dos Espíritos, q. 100–113)
		String[][] ordens = {{"3ª ordem", "Espíritos", "imperfeitos", "LE q. 101-106"}, {"2ª ordem", "Bons", "Espíritos", "LE q. 107-111"},
				{"1ª ordem", "Espíritos", "puros", "LE q. 112-113"}};
		for (int i = 0; i < 3; i++)
			l.placa(c.offset(2, topo + 2, 1 - i), Direction.WEST, ChatFormatting.DARK_PURPLE, ordens[i]);
		l.placa(c.offset(2, topo + 1, 0), Direction.WEST, ChatFormatting.DARK_GREEN, "Escala", "espírita", "LE q. 100", "");
		l.bloco(c.offset(0, topo + 1, 0), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.WEST));
		for (int[] p : new int[][]{{-3, -3}, {3, 3}, {3, -3}})
			l.planta(c.offset(p[0], topo + 3, p[1]), Blocks.LANTERN.defaultBlockState());
		l.finalizar();
	}

	static boolean entre(double ang, double a0, double a1) {
		ang = ((ang % 360) + 360) % 360;
		return ang >= a0 && ang < a1;
	}

	static double difAng(double a, double b) {
		return ((a - b) % 360 + 540) % 360 - 180;
	}
}
