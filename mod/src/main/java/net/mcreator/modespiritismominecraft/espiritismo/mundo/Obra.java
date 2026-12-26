package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;

import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.conectado;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.escada;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.lajeCima;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.virado;

/**
 * Caixa de ferramentas das construções urbanas: a paleta sorteada do prédio, lajes, vidraças, escadaria com
 * guarda-corpo, portas duplas e os conjuntos de móveis. Em todos os métodos, {@code f} é o y da laje do andar (os pés
 * ficam em f + 1) e as coordenadas são as locais da peça (z menor = frente = "SOUTH").
 * <p>
 * Os sorteios saem de {@link #semente} e não dependem do chunk: a peça é desenhada uma vez por chunk e todas as vezes
 * tem de dar o mesmo prédio.
 */
final class Obra {
	static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;
	/** Passo da escadaria: andares de 4 blocos (3 livres) ou de 6 (5 livres). */
	static final int BAIXO = 4, ALTO = 6;

	private static final Block[] CAMAS = {Blocks.BLUE_BED, Blocks.GREEN_BED, Blocks.WHITE_BED, Blocks.LIGHT_BLUE_BED, Blocks.ORANGE_BED, Blocks.YELLOW_BED, Blocks.CYAN_BED, Blocks.PINK_BED};
	private static final Block[] TAPETES = {Blocks.LIGHT_GRAY_CARPET, Blocks.CYAN_CARPET, Blocks.BROWN_CARPET, Blocks.GREEN_CARPET, Blocks.ORANGE_CARPET, Blocks.LIGHT_BLUE_CARPET,
			Blocks.WHITE_CARPET};
	private static final Block[] SOFAS = {Blocks.DARK_OAK_STAIRS, Blocks.MANGROVE_STAIRS, Blocks.WARPED_STAIRS, Blocks.CHERRY_STAIRS, Blocks.SPRUCE_STAIRS, Blocks.QUARTZ_STAIRS};
	private static final Block[] PLANTAS = {Blocks.POTTED_BAMBOO, Blocks.POTTED_FERN, Blocks.POTTED_FLOWERING_AZALEA, Blocks.POTTED_AZALEA, Blocks.POTTED_CACTUS, Blocks.POTTED_BLUE_ORCHID};

	final PecaEspirita p;
	final Estilo e;
	/** Número que decide a cara do prédio: a variante da peça ou, se ela for 0, um sorteio pela posição. */
	final int semente;
	/** Cor da fachada, cor das lajes e molduras, cor de detalhe e vidro inteiro. */
	final Block parede, claro, detalhe, vidro;

	Obra(PecaEspirita p) {
		this.p = p;
		this.e = p.estilo();
		this.semente = p.variante() != 0 ? p.variante() & 0xFFFFFF : 1 + p.aleatorio().nextInt(0xFFFF);
		Block[][] cores = switch (e) {
			case URBANO_TIJOLO -> new Block[][]{{Blocks.BRICKS, Blocks.POLISHED_GRANITE, Blocks.BRICKS, Blocks.TERRACOTTA}, {Blocks.SMOOTH_STONE, Blocks.WHITE_CONCRETE, Blocks.SMOOTH_SANDSTONE},
					{Blocks.DARK_OAK_PLANKS, Blocks.GREEN_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.BROWN_TERRACOTTA}};
			case URBANO_VIDRO -> new Block[][]{{Blocks.LIGHT_GRAY_CONCRETE, Blocks.GRAY_CONCRETE, Blocks.POLISHED_DEEPSLATE, Blocks.WHITE_CONCRETE}, {Blocks.SMOOTH_STONE, Blocks.LIGHT_GRAY_CONCRETE},
					{Blocks.CYAN_TERRACOTTA, Blocks.POLISHED_DEEPSLATE, Blocks.BLUE_TERRACOTTA, Blocks.WARPED_PLANKS}};
			case URBANO_PASTEL -> new Block[][]{{Blocks.SMOOTH_SANDSTONE, Blocks.PINK_TERRACOTTA, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.YELLOW_TERRACOTTA,
					Blocks.CHERRY_PLANKS}, {Blocks.WHITE_CONCRETE, Blocks.CALCITE}, {Blocks.WHITE_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.CYAN_TERRACOTTA, Blocks.BRICKS}};
			case URBANO_CONCRETO -> new Block[][]{{Blocks.SMOOTH_STONE, Blocks.POLISHED_ANDESITE, Blocks.STONE, Blocks.LIGHT_GRAY_TERRACOTTA}, {Blocks.LIGHT_GRAY_CONCRETE, Blocks.WHITE_CONCRETE},
					{Blocks.SPRUCE_PLANKS, Blocks.RED_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.GREEN_TERRACOTTA}};
			case URBANO_CLARO -> new Block[][]{{Blocks.WHITE_CONCRETE, Blocks.CALCITE, Blocks.SMOOTH_QUARTZ, Blocks.WHITE_TERRACOTTA}, {Blocks.LIGHT_GRAY_CONCRETE, Blocks.SMOOTH_STONE},
					{Blocks.CYAN_TERRACOTTA, Blocks.BRICKS, Blocks.BLUE_TERRACOTTA, Blocks.GREEN_TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.SPRUCE_PLANKS}};
			default -> new Block[][]{{e.parede}, {Blocks.SMOOTH_STONE}, {e.estrutura}};
		};
		Block[] vidros = e == Estilo.URBANO_VIDRO ? new Block[]{Blocks.LIGHT_BLUE_STAINED_GLASS, Blocks.CYAN_STAINED_GLASS, Blocks.LIGHT_GRAY_STAINED_GLASS, Blocks.BLUE_STAINED_GLASS}
				: new Block[]{Blocks.LIGHT_BLUE_STAINED_GLASS, Blocks.GLASS};
		parede = cores[0][sorte(1, cores[0].length)];
		claro = cores[1][sorte(2, cores[1].length)];
		detalhe = cores[2][sorte(3, cores[2].length)];
		vidro = vidros[sorte(4, vidros.length)];
	}

	/** Sorteio fixo de 0 a n - 1 para o assunto {@code k} (fachada, topo, móveis do andar tal...). */
	int sorte(int k, int n) {
		int h = semente * 0x9E3779B9 + k * 0x85EBCA6B;
		h ^= h >>> 15;
		h *= 0x2C1B3C6D;
		h ^= h >>> 13;
		return Math.floorMod(h, n);
	}

	<T> T um(int k, T[] opcoes) {
		return opcoes[sorte(k, opcoes.length)];
	}

	// ------------------------------------------------------------------ construção

	void b(int x, int y, int z, Block bloco) {
		p.b(x, y, z, bloco);
	}

	void caixa(int x0, int y0, int z0, int x1, int y1, int z1, Block bloco) {
		p.caixa(x0, y0, z0, x1, y1, z1, bloco.defaultBlockState());
	}

	/** Limpa o lote e faz o chão. */
	void terreno(Block chao) {
		int w = p.modelo().largura - 1, d = p.modelo().profundidade - 1;
		p.limpar(0, 1, 0, w, p.modelo().altura - 1, d);
		caixa(0, 0, 0, w, 0, d, chao);
	}

	/** Quatro paredes de y0 a y1. */
	void paredes(int x0, int z0, int x1, int z1, int y0, int y1, Block bloco) {
		caixa(x0, y0, z0, x1, y1, z0, bloco);
		caixa(x0, y0, z1, x1, y1, z1, bloco);
		caixa(x0, y0, z0, x0, y1, z1, bloco);
		caixa(x1, y0, z0, x1, y1, z1, bloco);
	}

	/** Um andar: laje em f e paredes até logo abaixo da laje seguinte. */
	void andar(int x0, int z0, int x1, int z1, int f, int passo, Block piso, Block paredes) {
		caixa(x0, f, z0, x1, f, z1, piso);
		paredes(x0, z0, x1, z1, f + 1, f + passo - 1, paredes);
	}

	/** Parede interna do andar. */
	void divisa(int x0, int z0, int x1, int z1, int f, int passo) {
		caixa(x0, f + 1, z0, x1, f + passo - 1, z1, Blocks.WHITE_CONCRETE);
	}

	/** Vidraça numa parede da frente ou do fundo. */
	void vx(int x0, int x1, int y0, int y1, int z) {
		p.caixa(x0, y0, z, x1, y1, z, conectado(e.vidro, true));
	}

	/** Vidraça numa parede lateral. */
	void vz(int x, int z0, int z1, int y0, int y1) {
		p.caixa(x, y0, z0, x, y1, z1, conectado(e.vidro, false));
	}

	/** Grade ou guarda-corpo ao longo de x (as pontas se ligam ao que houver do lado). */
	void gradeX(int x0, int x1, int y, int z, Block bloco) {
		p.caixa(x0, y, z, x1, y, z, conectado(bloco, true));
	}

	void gradeZ(int x, int y, int z0, int z1, Block bloco) {
		p.caixa(x, y, z0, x, y, z1, conectado(bloco, false));
	}

	/**
	 * Escadaria em dois lances com patamar, de {@code n} andares, começando na laje {@code base}. Ocupa x0..x0+2; quem
	 * sobe parte da linha zh, em x0, e chega um andar acima na mesma linha, em x0 + 2. O vão vai de zh + 1 até
	 * zh + passo/2 + 1 e atrás dele (mais 1) tem de haver parede, onde fica a luz. No último andar o vão que sobra
	 * em x0 é fechado com grade na própria linha zh (por isso a chegada precisa de outra passagem ao lado).
	 */
	void escadaria(int x0, int zh, int base, int passo, int n) {
		int m = passo / 2, zp = zh + m + 1;
		for (int i = 0; i < n; i++) {
			int f = base + i * passo;
			p.ar(x0, f + passo, zh + 1, x0 + 2, f + passo, zp);
			for (int k = 1; k <= m; k++) {
				p.b(x0, f + k, zh + k, escada(Blocks.STONE_BRICK_STAIRS, N));
				p.b(x0 + 2, f + m + k, zp - k, escada(Blocks.STONE_BRICK_STAIRS, S));
			}
			caixa(x0, f + m, zp, x0 + 2, f + m, zp, Blocks.STONE_BRICKS);
			p.caixa(x0 + 1, f + 1, zh + 1, x0 + 1, f + passo, zh + m, conectado(Blocks.IRON_BARS, false));
			b(x0 + 1, f + m + 2, zp + 1, Blocks.OCHRE_FROGLIGHT);
		}
		int t = base + n * passo;
		p.b(x0, t + 1, zh, conectado(Blocks.IRON_BARS, true));
		gradeZ(x0 + 1, t + 1, zh + 1, zh + m, Blocks.IRON_BARS);
	}

	/** Porta de duas folhas em x e x + 1 (parede da frente ou do fundo). */
	void portaDupla(int x, int f, int z, Direction lado) {
		for (int i = 0; i < 2; i++) {
			// Vista de fora, a dobradiça de cada folha fica no batente do seu lado.
			boolean direita = lado == S == (i == 0);
			BlockState s = e.porta.defaultBlockState().setValue(DoorBlock.FACING, lado).setValue(DoorBlock.HINGE, direita ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
			p.b(x + i, f + 1, z, s.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
			p.b(x + i, f + 2, z, s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		}
	}

	void porta(int x, int f, int z, Direction lado) {
		p.porta(x, f, z, lado);
	}

	/** Porta de duas folhas numa parede lateral, em z e z + 1. */
	void portaDuplaLateral(int x, int f, int z, Direction lado) {
		for (int i = 0; i < 2; i++) {
			boolean direita = lado == E == (i == 0);
			BlockState s = e.porta.defaultBlockState().setValue(DoorBlock.FACING, lado).setValue(DoorBlock.HINGE, direita ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
			p.b(x, f + 1, z + i, s.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
			p.b(x, f + 2, z + i, s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		}
	}

	/** Luz embutida na laje de cima (y = laje). */
	void luz(int x, int y, int z) {
		b(x, y, z, Blocks.OCHRE_FROGLIGHT);
	}

	/** Baliza de luz embutida no chão de fora. */
	void balizas(int... xz) {
		for (int k = 0; k < xz.length; k += 2)
			b(xz[k], 0, xz[k + 1], Blocks.OCHRE_FROGLIGHT);
	}

	/** Pendente de teto num andar de 4. */
	void pendente(int x, int f, int z) {
		p.lanterna(x, f + 3, z, true);
	}

	/** Placa de parede com até 4 linhas. */
	void letreiro(int x, int y, int z, Direction frente, String... linhas) {
		p.placa(x, y, z, frente, true, linhas);
	}

	void poste(int x, int z) {
		b(x, 1, z, Blocks.POLISHED_DEEPSLATE_WALL);
		caixa(x, 2, z, x, 3, z, e.cerca);
		p.lanterna(x, 4, z, false);
	}

	/** Canteiro com terra, borda e plantas: arbustos ou flores. */
	void canteiro(int x0, int z0, int x1, int z1, boolean arbustos) {
		caixa(x0, 0, z0, x1, 0, z1, Blocks.GRASS_BLOCK);
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++) {
				int r = sorte(x * 37 + z * 101, 5);
				if (arbustos)
					folhas(x, 1, z, r == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES);
				else if (r > 0)
					p.flor(x, 1, z);
			}
	}

	void folhas(int x, int y, int z, Block folha) {
		p.b(x, y, z, folha.defaultBlockState().trySetValue(LeavesBlock.PERSISTENT, true));
	}

	/** Palmeira: tronco fino e copa em cruz (altura = tronco + 1). */
	void palmeira(int x, int z, int tronco) {
		b(x, 0, z, Blocks.GRASS_BLOCK);
		caixa(x, 1, z, x, tronco, z, Blocks.JUNGLE_LOG);
		folhas(x, tronco + 1, z, Blocks.JUNGLE_LEAVES);
		for (int k = 1; k <= 2; k++)
			for (Direction d : Direction.Plane.HORIZONTAL)
				folhas(x + d.getStepX() * k, tronco + (k == 1 ? 1 : 0), z + d.getStepZ() * k, Blocks.JUNGLE_LEAVES);
	}

	/** Árvore de rua de copa redonda (7 de altura); {@code folha} dá a cor (ipê, manacá, oiti). */
	void arvore(int x, int z, Block tronco, Block folha) {
		b(x, 0, z, Blocks.GRASS_BLOCK);
		int[] raio = {2, 2, 2, 1};
		for (int i = 0; i < 4; i++)
			for (int dx = -raio[i]; dx <= raio[i]; dx++)
				for (int dz = -raio[i]; dz <= raio[i]; dz++)
					if (dx * dx + dz * dz <= raio[i] * raio[i] + (i == 1 ? 1 : 0))
						folhas(x + dx, 4 + i, z + dz, folha);
		caixa(x, 1, z, x, 5, z, tronco);
	}

	/** Copa grande (raio 3, 9 de altura). */
	void arvoreGrande(int x, int z, Block tronco, Block folha) {
		b(x, 0, z, Blocks.GRASS_BLOCK);
		int[] raio = {2, 3, 3, 2, 1};
		for (int i = 0; i < 5; i++)
			for (int dx = -raio[i]; dx <= raio[i]; dx++)
				for (int dz = -raio[i]; dz <= raio[i]; dz++)
					if (dx * dx + dz * dz <= raio[i] * raio[i] + 1)
						folhas(x + dx, 5 + i, z + dz, folha);
		caixa(x, 1, z, x, 7, z, tronco);
	}

	// ------------------------------------------------------------------ coberturas

	/** Mureta de cobertura. */
	void platibanda(int x0, int z0, int x1, int z1, int y, Block bloco) {
		paredes(x0, z0, x1, z1, y, y, bloco);
	}

	/** Caixa d'água redonda sobre base (3 x 3, 3 de altura a partir de y). */
	void caixaDagua(int x, int y, int z) {
		caixa(x, y, z, x + 2, y, z + 2, claro);
		Block azul = sorte(71, 2) == 0 ? Blocks.LIGHT_BLUE_TERRACOTTA : Blocks.BLUE_CONCRETE;
		caixa(x, y + 1, z, x + 2, y + 2, z + 2, azul);
		b(x + 1, y + 3, z + 1, Blocks.SMOOTH_STONE_SLAB);
	}

	/** Painéis solares inclinados para a frente. */
	void solar(int x0, int x1, int y, int z) {
		caixa(x0, y, z, x1, y, z, Blocks.DAYLIGHT_DETECTOR);
		caixa(x0, y, z + 1, x1, y, z + 1, Blocks.SMOOTH_STONE);
		caixa(x0, y + 1, z + 1, x1, y + 1, z + 1, Blocks.DAYLIGHT_DETECTOR);
	}

	void antena(int x, int y, int z, int h) {
		b(x, y, z, Blocks.SMOOTH_STONE);
		p.caixa(x, y + 1, z, x, y + h - 1, z, Blocks.IRON_BARS.defaultBlockState());
		p.b(x, y + h, z, Blocks.LIGHTNING_ROD.defaultBlockState());
	}

	// ------------------------------------------------------------------ móveis

	Block cama(int k) {
		return um(200 + k, CAMAS);
	}

	Block tapete(int k) {
		return um(300 + k, TAPETES);
	}

	Block sofa(int k) {
		return um(400 + k, SOFAS);
	}

	void cadeira(int x, int f, int z, Direction encosto) {
		p.b(x, f + 1, z, p.assento("cadeira_estudo", encosto));
	}

	void cadeirasX(int x0, int x1, int f, int z, Direction encosto) {
		for (int x = x0; x <= x1; x++)
			cadeira(x, f, z, encosto);
	}

	void cadeirasZ(int x, int f, int z0, int z1, Direction encosto) {
		for (int z = z0; z <= z1; z++)
			cadeira(x, f, z, encosto);
	}

	void bancoX(int x0, int x1, int f, int z, Direction encosto) {
		for (int x = x0; x <= x1; x++)
			p.b(x, f + 1, z, p.assento("banco_centro", encosto));
	}

	void bancoZ(int x, int f, int z0, int z1, Direction encosto) {
		for (int z = z0; z <= z1; z++)
			p.b(x, f + 1, z, p.assento("banco_centro", encosto));
	}

	void mesa(int x0, int f, int z0, int x1, int z1) {
		p.caixa(x0, f + 1, z0, x1, f + 1, z1, lajeCima(e.laje));
	}

	/** Mesa comprida ao longo de x com cadeiras dos dois lados. */
	void mesaPosta(int x0, int x1, int f, int z) {
		mesa(x0, f, z, x1, z);
		cadeirasX(x0, x1, f, z - 1, S);
		cadeirasX(x0, x1, f, z + 1, N);
	}

	/** Mesa de trabalho com tela, voltada para quem senta em {@code lado}. */
	void computador(int x, int f, int z, Direction lado) {
		p.b(x, f + 1, z, lajeCima(e.laje));
		p.b(x, f + 2, z, conectado(Blocks.BLACK_STAINED_GLASS_PANE, lado.getAxis() == Direction.Axis.Z));
		// "SOUTH" local é z menor
		cadeira(x + lado.getStepX(), f, z - lado.getStepZ(), lado);
	}

	/** Estante baixa com televisão (dois blocos ao longo de z). */
	void tv(int x, int f, int z) {
		p.caixa(x, f + 1, z, x, f + 1, z + 1, lajeCima(e.laje));
		p.caixa(x, f + 2, z, x, f + 2, z + 1, conectado(Blocks.BLACK_STAINED_GLASS_PANE, false));
	}

	void planta(int x, int f, int z) {
		b(x, f + 1, z, PLANTAS[sorte(x * 7 + f * 13 + z * 31, PLANTAS.length)]);
	}

	void estante(int x0, int f, int z0, int x1, int altura, int z1) {
		caixa(x0, f + 1, z0, x1, f + altura, z1, Blocks.BOOKSHELF);
	}

	void armario(int x, int f, int z) {
		caixa(x, f + 1, z, x, f + 2, z, sorte(x + f * 5 + z, 2) == 0 ? Blocks.STRIPPED_OAK_WOOD : Blocks.STRIPPED_SPRUCE_WOOD);
	}

	/** Quadro de avisos do mod encostado numa parede. */
	void movelQuadro(int x, int f, int z, Direction lado) {
		p.movel("quadro_avisos", x, f + 1, z, lado);
	}

	/** Arquivo de aço. */
	void arquivo(int x, int f, int z) {
		caixa(x, f + 1, z, x, f + 2, z, Blocks.LIGHT_GRAY_CONCRETE);
	}

	/** Fogão, pia e bancada ao longo de z, com a frente para {@code lado}. */
	void cozinha(int x, int f, int z, Direction lado) {
		p.b(x, f + 1, z, virado(Blocks.SMOKER, lado));
		p.b(x, f + 1, z + 1, Plantas.caldeiraoCheio());
	}

	/** Lousa numa parede do fundo/da frente ({@code zq}) e carteiras viradas para ela; {@code dir} = -1: alunos à frente dela (z menor). */
	void aula(int x0, int x1, int zq, int dir, int linhas, int f) {
		int m = (x0 + x1) / 2;
		caixa(x0 + 1, f + 2, zq, x1 - 1, f + 3, zq, Blocks.GREEN_TERRACOTTA);
		p.b(m + 1, f + 1, zq + dir, lajeCima(e.laje));
		for (int i = 0; i < linhas; i++)
			for (int x = x0; x <= x1; x++)
				if (x != m) {
					p.b(x, f + 1, zq + dir * (3 + 2 * i), lajeCima(e.laje));
					cadeira(x, f, zq + dir * (4 + 2 * i), dir < 0 ? S : N);
				}
	}

	/** Leitos ao longo de x com a cabeceira para o fundo ({@code N}) ou para a frente ({@code S}), com cortina entre eles. */
	void leitos(int x0, int x1, int f, int zPe, Direction cabeceira, Block cama) {
		int zc = zPe - cabeceira.getStepZ();
		for (int x = x0; x <= x1; x += 2) {
			p.cama(x, f + 1, zPe, cama, cabeceira);
			if (x + 1 <= x1)
				b(x + 1, f + 1, zc, Blocks.SMOOTH_QUARTZ);
		}
	}

	/** Área de trabalho: ilhas de duas mesas com corredor, preenchendo o retângulo. */
	void escritorio(int x0, int z0, int x1, int z1, int f) {
		for (int x = x0; x + 1 <= x1; x += 3)
			for (int z = z0; z + 1 <= z1; z += 3) {
				computador(x, f, z + 1, S);
				if (sorte(x * 3 + z * 11 + f, 4) > 0)
					computador(x + 1, f, z + 1, S);
				else
					arquivo(x + 1, f, z + 1);
			}
	}

	// ------------------------------------------------------------------ lojas

	/** Letreiros das lojas (nomes comuns, nenhuma marca). */
	private static final String[][] LOJAS = java.util.Arrays.stream(net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja.values()).limit(net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja.DE_PLACA).map(l -> new String[]{l.linha1, l.linha2}).toArray(String[][]::new);
	static final int TIPOS_LOJA = LOJAS.length;

	String[] nomeLoja(int tipo) {
		return new String[]{"", LOJAS[tipo][0], LOJAS[tipo][1], ""};
	}

	/**
	 * Interior de uma loja no retângulo livre dado, com a entrada pela frente (z0): vitrine, balcão atravessado com
	 * passagem em x1 e prateleiras no fundo. Precisa de pelo menos 3 x 6.
	 */
	void loja(int x0, int z0, int x1, int z1, int f, int tipo) {
		Block[] fundo = switch (tipo) {
			case 0 -> new Block[]{Blocks.SMOKER, Blocks.BARREL, Blocks.HAY_BLOCK};
			case 1 -> new Block[]{Blocks.WHITE_TERRACOTTA, Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.LIME_TERRACOTTA};
			case 2 -> new Block[]{Blocks.BOOKSHELF, Blocks.CARTOGRAPHY_TABLE, Blocks.CHISELED_BOOKSHELF};
			case 3 -> new Block[]{Blocks.BARREL, Blocks.MELON, Blocks.PUMPKIN};
			case 4 -> new Block[]{Blocks.WHITE_CONCRETE, Blocks.PINK_TERRACOTTA, Blocks.WHITE_CONCRETE};
			case 5 -> new Block[]{Blocks.SMOKER, Blocks.BARREL, Blocks.WHITE_CONCRETE};
			case 6 -> new Block[]{Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.YELLOW_WOOL};
			case 7 -> new Block[]{Blocks.BOOKSHELF, Blocks.BOOKSHELF, Blocks.CHISELED_BOOKSHELF};
			case 8 -> new Block[]{Blocks.MOSS_BLOCK, Blocks.BARREL, Blocks.MOSS_BLOCK};
			default -> new Block[]{Blocks.BARREL, Blocks.CRAFTING_TABLE, Blocks.SMITHING_TABLE};
		};
		for (int x = x0; x <= x1; x++) {
			BlockState s = virado(fundo[(x - x0) % 3], S);
			p.b(x, f + 1, z1, s);
			p.b(x, f + 2, z1, virado(fundo[(x - x0 + 1) % 3], S));
			if (tipo == 8 && fundo[(x - x0 + 1) % 3] == Blocks.MOSS_BLOCK)
				p.vaso(x, f + 3, z1);
		}
		int zb = z1 - 2;
		caixa(x0, f + 1, zb, x1 - 1, f + 1, zb, tipo == 5 || tipo == 0 ? Blocks.SMOOTH_QUARTZ : Blocks.STRIPPED_SPRUCE_WOOD);
		p.b(x0 + 1, f + 2, zb, net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio.CAIXA_REGISTRADORA.get().defaultBlockState().setValue(net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado.FACING, S)); // teclas para quem atende
		// Salão: mesas na padaria e na lanchonete, espelhos no cabeleireiro, gôndolas nas outras.
		int espaco = zb - z0;
		if (tipo == 4) {
			for (int z = z0 + 1; z < zb - 1; z += 2) {
				b(x0, f + 1, z, Blocks.SMOOTH_QUARTZ);
				p.b(x0, f + 2, z, conectado(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, false));
				cadeira(x0 + 1, f, z, E);
			}
		} else if (tipo == 0 || tipo == 5) {
			for (int z = z0 + 1; z < zb - 1; z += 3) {
				p.b(x0, f + 1, z, lajeCima(e.laje));
				cadeira(x0, f, z + 1, N);
				if (x1 - x0 >= 5) {
					p.b(x0 + 2, f + 1, z, lajeCima(e.laje));
					cadeira(x0 + 2, f, z + 1, N);
				}
			}
		} else if (espaco >= 3)
			for (int x = x0; x <= x1 - 2; x += 3)
				for (int z = z0 + 1; z < zb - 1; z++) {
					b(x, f + 1, z, fundo[(z + x) % 3]);
					if (tipo == 2 || tipo == 7)
						b(x, f + 2, z, Blocks.BOOKSHELF);
				}
	}

	/** Toldo listrado junto à fachada (parede em z + 1). */
	void toldo(int x0, int x1, int y, int z, int k) {
		Block[] cores = {Blocks.RED_WOOL, Blocks.GREEN_WOOL, Blocks.BLUE_WOOL, Blocks.ORANGE_WOOL, Blocks.CYAN_WOOL, Blocks.YELLOW_WOOL};
		Block cor = um(500 + k, cores);
		for (int x = x0; x <= x1; x++)
			b(x, y, z, (x - x0) % 2 == 0 ? cor : Blocks.WHITE_WOOL);
	}

	// ------------------------------------------------------------------ gente

	void pessoa(String papel, String nome, int x, int y, int z) {
		p.morador("cidade:" + papel, null, nome, x, y, z, false);
	}
}
