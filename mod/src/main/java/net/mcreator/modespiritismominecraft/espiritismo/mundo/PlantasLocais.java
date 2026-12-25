package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Direction;

import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.escada;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.escadaInvertida;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.lajeCima;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.virado;

/**
 * Plantas dos locais dos trabalhadores do bem e da comunidade: Colégio Allan Kardec (Sacramento), casa de Pedro
 * Leopoldo, consultório dos pobres (Rio), horta comunitária e gruta da prece. Mesmas coordenadas locais de
 * {@link Plantas}: frente em z = 0, "SOUTH" aponta para a frente. Os textos ficam em {@link LivrosLocais}.
 * <p>
 * São representações simplificadas: onde a pesquisa não encontrou planta ou foto, o livro do lugar diz isso. Nenhum
 * NPC representa a pessoa real homenageada.
 */
final class PlantasLocais {
	private static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;

	private PlantasLocais() {
	}

	static void construir(PecaEspirita p) {
		switch (p.modelo()) {
			case COLEGIO_ALLAN_KARDEC -> colegio(p);
			case CASA_PEDRO_LEOPOLDO -> casaPedroLeopoldo(p);
			case CONSULTORIO_DOS_POBRES -> consultorio(p);
			case HORTA_COMUNITARIA -> horta(p);
			case GRUTA_DA_PRECE -> gruta(p);
			default -> throw new IllegalArgumentException(p.modelo().id);
		}
		p.ajustarFormas();
	}

	// ================================================================== peças de construção

	/** Piso, quatro paredes com cantos de {@code estrutura} e interior vazio, de y = 1 a h. */
	private static void corpo(PecaEspirita p, int x0, int z0, int x1, int z1, int h) {
		Estilo e = p.estilo();
		p.caixa(x0, 0, z0, x1, 0, z1, e.piso);
		p.ar(x0, 1, z0, x1, h, z1);
		for (int y = 1; y <= h; y++)
			p.contorno(x0, y, z0, x1, z1, e.parede.defaultBlockState());
		for (int x : new int[]{x0, x1})
			for (int z : new int[]{z0, z1})
				p.caixa(x, 1, z, x, h, z, e.estrutura);
	}

	/** Telhado colonial baixo (meio bloco por passo), duas águas com a cumeeira ao longo de x e beiral de 1 bloco. */
	private static void telhadoBaixo(PecaEspirita p, int x0, int z0, int x1, int z1, int h, Block telha) {
		Estilo e = p.estilo();
		int yb = h + 1;
		p.caixa(x0, yb, z0, x1, yb, z1, e.telhadoBloco);
		BlockState baixo = telha.defaultBlockState(), cima = lajeCima(telha), dupla = baixo.setValue(SlabBlock.TYPE, SlabType.DOUBLE);
		for (int j = 0;; j++) {
			int za = z0 - 1 + j, zb = z1 + 1 - j, y = yb + (j + 1) / 2;
			if (za > zb)
				return;
			for (int z : new int[]{za, zb})
				for (int x = x0 - 1; x <= x1 + 1; x++) {
					boolean fora = j == 0 || x < x0 || x > x1;
					p.b(x, y, z, j % 2 == 1 ? baixo : fora ? cima : dupla);
					if (!fora)
						for (int k = yb + 1; k < y; k++)
							p.b(x, k, z, x == x0 || x == x1 ? e.parede : e.telhadoBloco);
				}
		}
	}

	/** Telhado de quatro águas com beiral, maciço por dentro (sem sótão escuro). Os cantos se acertam em ajustarFormas. */
	private static void quatroAguas(PecaEspirita p, int x0, int z0, int x1, int z1, int yb, Block laje) {
		Estilo e = p.estilo();
		for (int k = 0;; k++) {
			int xa = x0 - 1 + k, xb = x1 + 1 - k, za = z0 - 1 + k, zb = z1 + 1 - k, y = yb + k;
			if (xa > xb || za > zb)
				return;
			if (xa == xb || za == zb) {
				p.caixa(xa, y, za, xb, y, zb, laje);
				return;
			}
			p.caixa(xa + 1, y, za + 1, xb - 1, y, zb - 1, e.telhadoBloco);
			for (int x = xa; x <= xb; x++) {
				p.b(x, y, za, escada(e.telhadoEscada, N));
				p.b(x, y, zb, escada(e.telhadoEscada, S));
			}
			for (int z = za + 1; z < zb; z++) {
				p.b(xa, y, z, escada(e.telhadoEscada, E));
				p.b(xb, y, z, escada(e.telhadoEscada, W));
			}
		}
	}

	/** Vidraça de {@code y0} a {@code y1}; {@code aoLongoDeX}: parede da frente ou do fundo. */
	private static void janela(PecaEspirita p, int x, int y0, int y1, int z, boolean aoLongoDeX) {
		p.caixa(x, y0, z, x, y1, z, PecaEspirita.conectado(p.estilo().vidro, aoLongoDeX));
	}

	/** Folha de janela de madeira aberta, encostada na parede da frente (que fica em z + 1). */
	private static void folha(PecaEspirita p, int x, int y0, int y1, int z, Block alcapao) {
		p.caixa(x, y0, z, x, y1, z, virado(alcapao, S).setValue(BlockStateProperties.OPEN, true));
	}

	private static void mesaEm(PecaEspirita p, int x0, int x1, int y, int z) {
		p.caixa(x0, y, z, x1, y, z, lajeCima(p.estilo().laje));
	}

	/** Lance de escada que sobe para o fundo em x0..x1, do piso y = 0 ao piso y = 5, com o vão aberto em cima. */
	private static void lance(PecaEspirita p, int x0, int x1, int z) {
		Estilo e = p.estilo();
		p.ar(x0, 5, z + 1, x1, 5, z + 4);
		for (int k = 0; k <= 4; k++) {
			if (k > 0)
				p.caixa(x0, 1, z + k, x1, k, z + k, e.piso);
			p.caixa(x0, 1 + k, z + k, x1, 1 + k, z + k, escada(e.banco, N));
		}
	}

	/** Árvore de copa larga, para sombra. */
	private static void arvoreGrande(PecaEspirita p, int x, int z, Block tronco, Block folha) {
		BlockState f = folha.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
		int[] raio = {2, 3, 3, 2};
		for (int i = 0; i < raio.length; i++)
			for (int dx = -raio[i]; dx <= raio[i]; dx++)
				for (int dz = -raio[i]; dz <= raio[i]; dz++)
					if (dx * dx + dz * dz <= raio[i] * raio[i] + 1)
						p.b(x + dx, 4 + i, z + dz, f);
		p.caixa(x, 1, z, x, 6, z, tronco);
	}

	/** Poço de pedra 3 x 3 com telhadinho e lanterna; (x, z) = centro. */
	private static void poco(PecaEspirita p, int x, int z) {
		p.caixa(x - 1, -1, z - 1, x + 1, -1, z + 1, Blocks.COBBLESTONE);
		p.caixa(x - 1, 0, z - 1, x + 1, 1, z + 1, Blocks.COBBLESTONE);
		p.caixa(x, 0, z, x, 1, z, Blocks.WATER);
		for (int dx = -1; dx <= 1; dx += 2)
			p.caixa(x + dx, 2, z, x + dx, 3, z, p.estilo().cerca);
		p.caixa(x - 1, 4, z - 1, x + 1, 4, z + 1, p.estilo().laje);
		p.lanterna(x, 3, z, true);
	}

	/** Canteiro de cultivo com borda de tijolo de barro e um rego d'água no meio; {@code culturas} vazio = terra pronta para plantar. */
	private static void cultivo(PecaEspirita p, int x0, int z0, int x1, int z1, boolean borda, Block... culturas) {
		BlockState terra = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);
		int meio = (z0 + z1) / 2, n = 0;
		if (borda)
			p.contorno(x0 - 1, 0, z0 - 1, x1 + 1, z1 + 1, Blocks.MUD_BRICKS.defaultBlockState());
		for (int z = z0; z <= z1; z++) {
			if (z == meio) {
				p.caixa(x0, -1, z, x1, -1, z, Blocks.DIRT);
				p.caixa(x0, 0, z, x1, 0, z, Blocks.WATER);
				continue;
			}
			p.caixa(x0, 0, z, x1, 0, z, terra);
			if (culturas.length == 0)
				continue;
			Block c = culturas[n++ % culturas.length];
			for (int x = x0; x <= x1; x++) {
				BlockState s = c.defaultBlockState();
				p.b(x, 1, z, s.hasProperty(BlockStateProperties.AGE_7) ? s.setValue(BlockStateProperties.AGE_7, 3 + p.aleatorio().nextInt(5))
						: s.setValue(BlockStateProperties.AGE_3, 1 + p.aleatorio().nextInt(3)));
			}
		}
	}

	private static void girassol(PecaEspirita p, int x, int z) {
		BlockState s = Blocks.SUNFLOWER.defaultBlockState();
		p.b(x, 1, z, s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
		p.b(x, 2, z, s.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
	}

	// ================================================================== Colégio Allan Kardec (Sacramento, MG)

	private static void colegio(PecaEspirita p) {
		Estilo e = p.estilo();
		// Calçada, muro baixo com portão aberto e jardim da frente.
		Plantas.caminho(p, 0, 0, 36, 1);
		p.contorno(0, 1, 2, 36, 41, Blocks.STONE_BRICK_WALL.defaultBlockState());
		p.ar(16, 1, 2, 20, 1, 2);
		for (int x : new int[]{15, 21}) {
			p.caixa(x, 1, 2, x, 3, 2, Blocks.STONE_BRICKS);
			p.lanterna(x, 4, 2, false);
		}
		Plantas.caminho(p, 17, 2, 19, 6);
		Plantas.canteiro(p, 1, 3, 15, 6);
		Plantas.canteiro(p, 21, 3, 35, 6);
		for (int x : new int[]{4, 9, 27, 32})
			p.b(x, 1, 5, Blocks.FLOWERING_AZALEA);
		Plantas.poste(p, 1, 4);
		Plantas.poste(p, 35, 4);
		p.placa(14, 1, 1, S, false, "Colégio", "Allan Kardec", "Sacramento (MG)", "31/01/1907");

		// Corpo de dois andares (x 4..32, z 9..21), com pilastras e cornija.
		corpo(p, 4, 9, 32, 21, 9);
		p.caixa(5, 5, 10, 31, 5, 20, e.piso);
		for (int x : new int[]{4, 8, 12, 24, 28, 32})
			for (int z : new int[]{9, 21})
				p.caixa(x, 1, z, x, 9, z, e.estrutura);
		for (int z : new int[]{13, 17})
			for (int x : new int[]{4, 32})
				p.caixa(x, 1, z, x, 9, z, e.estrutura);
		p.contorno(4, 5, 9, 32, 21, Blocks.SMOOTH_QUARTZ.defaultBlockState());
		for (int y : new int[]{2, 7}) {
			for (int x : new int[]{6, 10, 26, 30}) {
				janela(p, x, y, y + 1, 9, true);
				folha(p, x - 1, y, y + 1, 8, Blocks.DARK_OAK_TRAPDOOR);
				folha(p, x + 1, y, y + 1, 8, Blocks.DARK_OAK_TRAPDOOR);
			}
			for (int x : new int[]{14, 16, 20, 22})
				janela(p, x, y, y + 1, 9, true);
			for (int x : new int[]{6, 10, 14, 22, 26, 30})
				janela(p, x, y, y + 1, 21, true);
			for (int z : new int[]{11, 19}) {
				janela(p, 4, y, y + 1, z, false);
				janela(p, 32, y, y + 1, z, false);
			}
		}
		janela(p, 4, 2, 3, 15, false);
		janela(p, 32, 2, 3, 15, false);
		p.porta(18, 9, S);
		p.porta(18, 21, N);
		quatroAguas(p, 4, 9, 32, 21, 10, Blocks.BRICK_SLAB);

		// Pórtico neoclássico com sacada e frontão.
		p.caixa(14, 0, 7, 22, 0, 8, Blocks.SMOOTH_QUARTZ);
		p.caixa(14, 5, 7, 22, 5, 8, Blocks.SMOOTH_QUARTZ);
		for (int x : new int[]{14, 16, 20, 22})
			p.caixa(x, 1, 7, x, 9, 7, e.estrutura);
		for (int x : new int[]{15, 17, 18, 19, 21})
			p.b(x, 6, 7, e.cerca);
		p.b(14, 6, 8, e.cerca);
		p.b(22, 6, 8, e.cerca);
		p.porta(18, 5, 9, S);
		p.caixa(14, 10, 7, 22, 10, 8, Blocks.SMOOTH_QUARTZ);
		for (int k = 1; k <= 5; k++) {
			int xa = 13 + k, xb = 23 - k;
			for (int z = 7; z <= 8 + k; z++) {
				if (xa == xb) {
					p.b(xa, 10 + k, z, Blocks.BRICK_SLAB);
					continue;
				}
				p.caixa(xa + 1, 10 + k, z, xb - 1, 10 + k, z, z == 7 ? Blocks.SMOOTH_QUARTZ : e.telhadoBloco);
				p.b(xa, 10 + k, z, escada(e.telhadoEscada, E));
				p.b(xb, 10 + k, z, escada(e.telhadoEscada, W));
			}
		}
		p.b(18, 12, 7, Blocks.CHISELED_QUARTZ_BLOCK);
		p.lanterna(18, 4, 8, true);
		p.lanterna(18, 9, 8, true);
		// Luneta na sacada.
		p.b(21, 6, 8, e.cerca);
		p.b(21, 7, 8, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(BlockStateProperties.FACING, S));

		// Térreo: saguão com o livro do lugar e a escada; biblioteca a oeste; laboratório a leste.
		p.paredeInterna(13, 10, 13, 20, 4);
		p.paredeInterna(23, 10, 23, 20, 4);
		p.abrirPorta(13, 12, W);
		p.abrirPorta(23, 12, E);
		p.caixa(18, 1, 10, 18, 1, 20, e.tapete);
		p.atrilComLivro(20, 1, 12, S, LivrosLocais.colegio());
		p.vaso(14, 1, 10);
		p.vaso(22, 1, 10);
		for (int z = 14; z <= 18; z++)
			p.b(22, 1, z, p.assento("cadeira_estudo", E));
		Plantas.estante(p, 20, 1, 20, 21, 3, 20);
		lance(p, 14, 15, 13);
		p.lanterna(18, 4, 12, true);
		p.lanterna(18, 4, 18, true);
		p.npc("evangelizadora", 20, 1, 16, 6);

		Plantas.estante(p, 5, 1, 12, 5, 3, 14);
		Plantas.estante(p, 5, 1, 16, 5, 3, 18);
		Plantas.estante(p, 7, 1, 20, 9, 3, 20);
		for (int z : new int[]{14, 17}) {
			Plantas.mesa(p, 8, 11, z);
			Plantas.cadeiras(p, 8, 11, 1, z - 1, S);
		}
		Plantas.cadeiras(p, 8, 11, 1, 18, N);
		p.livroNaMesa(7, 1, 10, N);
		p.vaso(5, 1, 10);
		p.jarraAgua(12, 1, 20);
		p.lanterna(9, 4, 12, true);
		p.lanterna(9, 4, 18, true);

		p.caixa(27, 2, 10, 29, 3, 10, Blocks.GREEN_TERRACOTTA);
		mesaEm(p, 24, 31, 1, 20);
		p.b(25, 2, 20, Blocks.BREWING_STAND);
		p.b(27, 2, 20, Blocks.AMETHYST_CLUSTER);
		p.b(29, 2, 20, Blocks.FLOWER_POT);
		p.b(31, 2, 20, Blocks.POTTED_FERN);
		Block[] amostras = {Blocks.GRANITE, Blocks.CALCITE, Blocks.COAL_ORE, Blocks.COPPER_ORE, Blocks.SANDSTONE, Blocks.AMETHYST_BLOCK};
		for (int i = 0; i < amostras.length; i++)
			p.b(31, 1, 12 + i, amostras[i]);
		p.b(31, 1, 18, Plantas.caldeiraoCheio());
		for (int z : new int[]{14, 17}) {
			Plantas.mesa(p, 26, 28, z);
			Plantas.cadeiras(p, 26, 28, 1, z + 1, N);
		}
		p.lanterna(27, 4, 12, true);
		p.lanterna(27, 4, 18, true);

		// Andar de cima: o salão amplo de aula, sem paredes internas.
		p.cercaZ(13, 6, 13, 17);
		p.cercaZ(16, 6, 13, 17);
		p.cercaX(14, 15, 6, 13);
		p.caixa(5, 7, 13, 5, 8, 17, Blocks.GREEN_TERRACOTTA);
		mesaEm(p, 7, 7, 6, 15);
		p.b(6, 6, 15, p.assento("cadeira_estudo", W));
		for (int x : new int[]{9, 11})
			for (int z : new int[]{11, 13, 14, 16, 17, 19}) {
				p.b(x, 6, z, lajeCima(e.laje));
				p.b(x + 1, 6, z, p.assento("cadeira_estudo", E));
			}
		Plantas.estante(p, 7, 6, 20, 9, 8, 20);
		// Mapa-múndi na parede leste, com lugares para a turma.
		String[] mapa = {"TTATTTT", "ATATTAT", "ATAATAT"};
		for (int l = 0; l < 3; l++)
			for (int c = 0; c < 7; c++)
				p.b(31, 9 - l, 18 - c, mapa[l].charAt(c) == 'T' ? Blocks.LIME_TERRACOTTA : Blocks.LIGHT_BLUE_TERRACOTTA);
		for (int x : new int[]{26, 28})
			for (int z : new int[]{12, 13, 14, 16, 17, 18})
				p.b(x, 6, z, p.assento("cadeira_estudo", W));
		// O Sol e os planetas, presos ao teto, na ordem.
		p.b(18, 9, 15, Blocks.OCHRE_FROGLIGHT);
		Block[] planetas = {Blocks.TUFF, Blocks.SMOOTH_SANDSTONE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.TERRACOTTA, Blocks.ORANGE_TERRACOTTA, Blocks.SANDSTONE,
				Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.BLUE_CONCRETE};
		for (int i = 0; i < planetas.length; i++)
			p.b(20 + i, 9, i % 2 == 0 ? 14 : 16, planetas[i]);
		p.atrilComLivro(21, 6, 12, W, LivrosLocais.astronomia());
		p.placa(22, 6, 10, N, false, "Aula de", "astronomia", "Leia o livro", "do atril");
		p.b(17, 6, 20, Blocks.CARTOGRAPHY_TABLE);
		Plantas.estante(p, 23, 6, 20, 25, 8, 20);
		p.lanterna(9, 9, 12, true);
		p.lanterna(9, 9, 18, true);
		p.lanterna(18, 9, 11, true);
		p.lanterna(18, 9, 19, true);
		p.lanterna(28, 9, 12, true);
		p.lanterna(28, 9, 18, true);

		// Varanda dos fundos e pátio de aulas ao ar livre.
		p.caixa(4, 0, 22, 32, 0, 24, Blocks.BRICKS);
		p.caixa(4, 4, 22, 32, 4, 24, Blocks.BRICK_SLAB);
		for (int x = 4; x <= 32; x += 4)
			p.caixa(x, 1, 24, x, 3, 24, e.cerca);
		p.ar(16, 1, 24, 16, 3, 24);
		p.ar(20, 1, 24, 20, 3, 24);
		p.caixa(15, 1, 24, 15, 3, 24, e.cerca);
		p.caixa(21, 1, 24, 21, 3, 24, e.cerca);
		for (int x : new int[]{8, 18, 28})
			p.lanterna(x, 3, 23, true);
		Plantas.cadeiras(p, 9, 11, 1, 22, S);
		Plantas.cadeiras(p, 25, 27, 1, 22, S);
		Plantas.caminho(p, 17, 25, 19, 26);
		Plantas.caminho(p, 14, 26, 22, 26);
		Plantas.caminho(p, 14, 26, 14, 33);
		Plantas.caminho(p, 22, 26, 22, 33);
		Plantas.caminho(p, 14, 33, 22, 33);
		Plantas.canteiro(p, 15, 27, 21, 32);
		Plantas.arvore(p, 18, 30, Blocks.OAK_LOG, Blocks.FLOWERING_AZALEA_LEAVES);
		p.placa(18, 1, 27, S, false, "Jasmineiro", "Lembra o que", "professor e", "alunos plantaram");
		arvoreGrande(p, 7, 32, Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES);
		arvoreGrande(p, 29, 32, Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES);
		Plantas.cadeiras(p, 6, 8, 1, 29, S);
		Plantas.cadeiras(p, 28, 30, 1, 29, S);
		p.caixa(16, 1, 40, 20, 1, 40, Blocks.SPRUCE_PLANKS); // quadro do pátio
		p.caixa(16, 2, 40, 20, 3, 40, Blocks.GREEN_TERRACOTTA);
		for (int z : new int[]{35, 37}) {
			Plantas.cadeiras(p, 13, 17, 1, z, S);
			Plantas.cadeiras(p, 19, 23, 1, z, S);
		}
		for (int[] c : new int[][]{{2, 26}, {34, 26}, {11, 30}, {25, 30}, {2, 38}, {34, 38}, {11, 39}, {25, 39}, {1, 15}, {35, 15}})
			Plantas.poste(p, c[0], c[1]);
		Plantas.canteiro(p, 1, 40, 14, 40);
		Plantas.canteiro(p, 22, 40, 35, 40);
	}

	// ================================================================== Casa simples em Pedro Leopoldo (MG)

	private static void casaPedroLeopoldo(PecaEspirita p) {
		Estilo e = p.estilo();
		Plantas.caminho(p, 0, 0, 28, 1);
		p.contorno(0, 1, 2, 28, 33, e.cerca.defaultBlockState());
		p.ar(8, 1, 2, 10, 1, 2);
		p.ar(22, 1, 2, 24, 1, 2);
		Plantas.caminho(p, 9, 2, 9, 3);
		Plantas.caminho(p, 23, 2, 23, 5);
		Plantas.canteiro(p, 1, 3, 7, 3);
		Plantas.canteiro(p, 11, 3, 18, 3);
		Plantas.poste(p, 6, 3);
		Plantas.poste(p, 18, 3);
		p.placa(7, 1, 1, S, false, "Casa simples", "Pedro Leopoldo", "Minas Gerais", "1910 a 1959");

		// Casa (x 3..15, z 6..16) com alpendre.
		corpo(p, 3, 6, 15, 16, 4);
		p.contorno(3, 1, 6, 15, 16, Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState());
		telhadoBaixo(p, 3, 6, 15, 16, 4, Blocks.BRICK_SLAB);
		p.caixa(3, 0, 4, 15, 0, 5, e.piso);
		p.caixa(3, 4, 4, 15, 4, 5, Blocks.BRICK_SLAB);
		for (int x : new int[]{3, 7, 11, 15})
			p.caixa(x, 1, 4, x, 3, 4, e.cerca);
		p.lanterna(9, 3, 5, true);
		Plantas.cadeiras(p, 12, 13, 1, 5, N);
		for (int x : new int[]{5, 6, 12, 13})
			janela(p, x, 2, 2, 6, true);
		for (int x : new int[]{4, 7, 11, 14})
			folha(p, x, 2, 2, 5, Blocks.WARPED_TRAPDOOR);
		for (int z : new int[]{8, 14}) {
			janela(p, 3, 2, 2, z, false);
			janela(p, 15, 2, 2, z, false);
		}
		janela(p, 6, 2, 2, 16, true);
		janela(p, 13, 2, 2, 16, true);
		p.paredeInterna(11, 7, 11, 15, 4);
		p.paredeInterna(4, 11, 14, 11, 4);
		p.porta(9, 6, S);
		p.porta(9, 16, N);
		p.abrirPorta(11, 9, E);
		p.abrirPorta(11, 13, E);
		p.ar(9, 1, 11, 9, 2, 11);

		// Sala.
		Plantas.mesa(p, 5, 6, 9);
		p.b(5, 2, 9, Blocks.POTTED_OXEYE_DAISY);
		Plantas.cadeiras(p, 5, 6, 1, 8, S);
		Plantas.cadeiras(p, 5, 6, 1, 10, N);
		p.atrilComLivro(10, 1, 7, W, LivrosLocais.pedroLeopoldo());
		p.jarraAgua(4, 1, 7);
		p.lanterna(8, 4, 9, true);
		// Cozinha com fogão a lenha e chaminé.
		p.b(4, 1, 12, virado(Blocks.SMOKER, E));
		p.b(4, 1, 13, virado(Blocks.FURNACE, E));
		p.caixa(4, 2, 12, 4, 10, 12, Blocks.BRICKS);
		Plantas.mesa(p, 6, 7, 14);
		Plantas.cadeiras(p, 6, 7, 1, 13, S);
		Plantas.cadeiras(p, 6, 7, 1, 15, N);
		p.b(4, 1, 15, Blocks.BARREL);
		p.b(10, 1, 15, Plantas.caldeiraoCheio());
		p.lanterna(8, 4, 13, true);
		// Quartos.
		p.cama(14, 1, 8, Blocks.WHITE_BED, N);
		mesaEm(p, 12, 12, 1, 7);
		p.b(12, 2, 7, Blocks.POTTED_FERN);
		p.b(13, 1, 7, p.assento("cadeira_estudo", E));
		p.b(14, 1, 10, Blocks.BARREL);
		p.lanterna(13, 4, 8, true);
		p.cama(12, 1, 14, Blocks.WHITE_BED, N);
		p.cama(14, 1, 14, Blocks.LIGHT_BLUE_BED, N);
		p.b(13, 1, 15, Blocks.BARREL);
		p.lanterna(13, 4, 13, true);

		// Barracão de reuniões: mesa, livros e poucas cadeiras.
		p.deslocar(2, 0);
		corpo(p, 18, 6, 24, 12, 4);
		for (int y = 1; y <= 4; y++)
			p.contorno(18, y, 6, 24, 12, Blocks.SPRUCE_PLANKS.defaultBlockState());
		for (int x : new int[]{18, 24})
			for (int z : new int[]{6, 12})
				p.caixa(x, 1, z, x, 4, z, Blocks.SPRUCE_LOG);
		telhadoBaixo(p, 18, 6, 24, 12, 4, Blocks.BRICK_SLAB);
		p.caixa(18, 0, 6, 24, 0, 12, Blocks.SPRUCE_PLANKS);
		p.porta(21, 6, S);
		janela(p, 18, 2, 2, 9, false);
		janela(p, 24, 2, 2, 9, false);
		Plantas.mesa(p, 20, 22, 10);
		p.livroNaMesa(21, 1, 10, S);
		Plantas.cadeiras(p, 20, 22, 1, 11, N);
		p.b(20, 1, 9, p.assento("cadeira_estudo", S));
		p.b(22, 1, 9, p.assento("cadeira_estudo", S));
		p.b(19, 1, 10, p.assento("cadeira_estudo", W));
		p.jarraAgua(23, 1, 7);
		p.lanterna(21, 4, 8, true);
		p.placa(22, 2, 5, S, true, "Barracão de", "reuniões", "Mesa, livros,", "poucas cadeiras");
		p.deslocar(0, 0);
		Plantas.poste(p, 18, 11);

		// Quintal: horta, poço, galinheiro, lenha e fruteiras.
		p.caixa(13, 1, 18, 14, 2, 18, Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
		Plantas.caminho(p, 9, 17, 9, 19);
		p.contorno(2, 1, 20, 12, 28, e.cerca.defaultBlockState());
		p.b(9, 1, 20, virado(Blocks.OAK_FENCE_GATE, S));
		cultivo(p, 3, 21, 11, 27, false, Blocks.CARROTS, Blocks.BEETROOTS, Blocks.POTATOES, Blocks.WHEAT);
		Plantas.poste(p, 1, 24);
		p.placa(8, 1, 19, S, false, "Horta da casa", "Chico vendia os", "legumes quando", "era menino");
		poco(p, 16, 22);
		p.b(13, 1, 26, Blocks.COMPOSTER);
		p.contorno(19, 1, 17, 25, 23, e.cerca.defaultBlockState());
		p.b(19, 1, 20, virado(Blocks.OAK_FENCE_GATE, W));
		for (int x : new int[]{22, 24})
			for (int z : new int[]{20, 22})
				p.caixa(x, 1, z, x, 2, z, e.cerca);
		p.caixa(22, 3, 20, 24, 3, 22, e.laje);
		p.b(23, 1, 22, Blocks.HAY_BLOCK);
		p.lanterna(23, 2, 21, true);
		p.criatura(EntityType.CHICKEN, 21, 1, 19, 4);
		p.criatura(EntityType.CHICKEN, 23, 1, 18, 4);
		p.criatura(EntityType.CHICKEN, 21, 1, 21, 4);
		arvoreGrande(p, 18, 29, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
		Plantas.cadeiras(p, 17, 19, 1, 26, S);
		Plantas.arvore(p, 23, 27, Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES);
		for (int[] c : new int[][]{{1, 10}, {27, 3}, {27, 14}, {13, 30}, {26, 31}, {3, 31}, {16, 17}})
			Plantas.poste(p, c[0], c[1]);
		Plantas.canteiro(p, 4, 30, 11, 32);
	}

	// ================================================================== Consultório dos pobres (Rio de Janeiro, séc. XIX)

	private static void consultorio(PecaEspirita p) {
		Estilo e = p.estilo();
		// Rua calçada com lampiões.
		Plantas.caminho(p, 0, 0, 20, 3);
		p.caixa(0, 0, 2, 20, 0, 3, Blocks.SMOOTH_STONE);
		Plantas.poste(p, 1, 2);
		Plantas.poste(p, 19, 2);

		// Sobrado (x 2..18, z 4..17): portais de pedra, sacada de ferro e telhado de barro.
		corpo(p, 2, 4, 18, 17, 9);
		p.caixa(3, 5, 5, 17, 5, 16, e.piso);
		p.contorno(2, 5, 4, 18, 17, Blocks.POLISHED_GRANITE.defaultBlockState());
		for (int x : new int[]{5, 10, 15})
			for (int y : new int[]{1, 6}) {
				p.caixa(x - 1, y, 4, x + 1, y + 3, 4, e.estrutura);
				janela(p, x, y + 1, y + 2, 4, true);
			}
		for (int x : new int[]{4, 6, 14, 16})
			folha(p, x, 7, 8, 3, Blocks.DARK_OAK_TRAPDOOR);
		p.porta(10, 4, S);
		p.b(10, 3, 4, e.estrutura);
		p.porta(10, 5, 4, S);
		p.b(10, 8, 4, e.estrutura);
		for (int z : new int[]{14, 15}) {
			janela(p, 2, 2, 3, z, false);
			janela(p, 18, 2, 3, z, false);
			janela(p, 2, 7, 8, z, false);
			janela(p, 18, 7, 8, z, false);
		}
		janela(p, 18, 7, 8, 8, false);
		for (int x : new int[]{5, 14}) {
			janela(p, x, 2, 3, 17, true);
			janela(p, x, 7, 8, 17, true);
		}
		telhadoBaixo(p, 2, 4, 18, 17, 9, Blocks.BRICK_SLAB);
		p.caixa(8, 5, 2, 12, 5, 3, Blocks.SMOOTH_STONE);
		for (int x : new int[]{8, 12}) {
			p.b(x, 4, 3, escadaInvertida(Blocks.STONE_BRICK_STAIRS, N));
			p.b(x, 6, 3, Blocks.IRON_BARS);
		}
		for (int x = 8; x <= 12; x++)
			p.b(x, 6, 2, Blocks.IRON_BARS);
		p.lanterna(10, 4, 3, true);
		p.placa(12, 2, 3, S, true, "Consultório", "dos pobres", "Rio de Janeiro", "Século XIX");

		// Térreo, frente: espera e balcão da farmácia.
		p.paredeInterna(3, 11, 17, 11, 4);
		p.ar(10, 1, 11, 10, 2, 11);
		lance(p, 3, 4, 6);
		Plantas.cadeiras(p, 6, 8, 1, 10, N);
		p.b(6, 1, 5, p.assento("cadeira_estudo", S));
		p.b(7, 1, 5, p.assento("cadeira_estudo", S));
		p.vaso(8, 1, 5);
		p.atrilComLivro(12, 1, 6, W, LivrosLocais.consultorio());
		for (int z = 6; z <= 10; z++)
			p.b(14, 1, z, Blocks.SPRUCE_PLANKS);
		p.b(14, 2, 7, Blocks.BREWING_STAND);
		p.b(14, 2, 9, Blocks.FLOWER_POT);
		for (int z = 5; z <= 10; z++) {
			p.b(17, 1, z, Blocks.BARREL);
			p.b(17, 2, z, z % 2 == 0 ? Blocks.BOOKSHELF : Blocks.DECORATED_POT);
			if (z % 2 == 0)
				p.vaso(17, 3, z);
		}
		p.lanterna(7, 4, 8, true);
		p.lanterna(12, 4, 8, true);
		p.lanterna(16, 4, 8, true);

		// Térreo, fundos: sala de consulta, corredor e botica.
		p.paredeInterna(9, 12, 9, 16, 4);
		p.paredeInterna(11, 12, 11, 16, 4);
		p.abrirPorta(9, 13, W);
		p.abrirPorta(11, 13, E);
		p.porta(10, 17, N);
		p.lanterna(10, 4, 14, true);
		p.cama(3, 1, 14, Blocks.WHITE_BED, N);
		p.b(3, 1, 12, Plantas.caldeiraoCheio());
		Plantas.mesa(p, 6, 7, 14);
		p.b(7, 2, 14, Blocks.POTTED_FERN);
		p.b(6, 1, 15, p.assento("cadeira_estudo", N));
		Plantas.cadeiras(p, 6, 7, 1, 13, S);
		Plantas.estante(p, 8, 1, 16, 8, 3, 16);
		p.jarraAgua(4, 1, 16);
		p.lanterna(6, 4, 14, true);
		mesaEm(p, 12, 17, 1, 16);
		p.b(12, 2, 16, Blocks.FLOWER_POT);
		p.b(13, 2, 16, Blocks.BREWING_STAND);
		p.b(15, 2, 16, Blocks.POTTED_FERN);
		p.b(16, 2, 16, Blocks.POTTED_LILY_OF_THE_VALLEY);
		p.b(17, 1, 12, Plantas.caldeiraoCheio());
		p.b(17, 1, 13, Blocks.BARREL);
		p.b(16, 1, 12, Blocks.BARREL);
		p.lanterna(14, 4, 14, true);

		// Sobrado: gabinete de estudo na frente, sala de reunião e quarto nos fundos.
		p.cercaZ(5, 6, 6, 10);
		p.cercaX(3, 4, 6, 6);
		p.caixa(3, 6, 12, 17, 9, 12, e.parede);
		p.porta(10, 5, 12, S);
		p.caixa(9, 6, 13, 9, 9, 16, e.parede);
		p.porta(9, 5, 14, W);
		p.caixa(8, 6, 6, 15, 6, 10, e.tapete);
		mesaEm(p, 10, 12, 6, 8);
		p.b(10, 7, 8, Blocks.POTTED_DANDELION);
		p.b(11, 6, 9, p.assento("cadeira_estudo", N));
		p.b(10, 6, 7, p.assento("cadeira_estudo", S));
		p.b(12, 6, 7, p.assento("cadeira_estudo", S));
		p.livroNaMesa(14, 6, 8, W);
		Plantas.estante(p, 17, 6, 9, 17, 8, 11);
		Plantas.estante(p, 17, 6, 5, 17, 8, 6);
		Plantas.estante(p, 12, 6, 11, 15, 8, 11);
		p.lanterna(8, 9, 8, true);
		p.lanterna(14, 9, 8, true);
		p.lanterna(4, 9, 11, true);
		p.cama(3, 6, 14, Blocks.WHITE_BED, N);
		p.b(3, 6, 13, Blocks.BARREL);
		mesaEm(p, 6, 6, 6, 16);
		p.b(6, 7, 16, Blocks.POTTED_AZURE_BLUET);
		p.b(6, 6, 15, p.assento("cadeira_estudo", S));
		p.lanterna(6, 9, 14, true);
		mesaEm(p, 13, 15, 6, 15);
		Plantas.cadeiras(p, 13, 15, 6, 14, S);
		Plantas.cadeiras(p, 13, 15, 6, 16, N);
		p.lanterna(14, 9, 14, true);

		// Quintal com chafariz e plantas.
		p.caixa(0, 1, 4, 0, 1, 27, Blocks.BRICK_WALL);
		p.caixa(20, 1, 4, 20, 1, 27, Blocks.BRICK_WALL);
		p.caixa(0, 1, 27, 20, 1, 27, Blocks.BRICK_WALL);
		p.b(1, 1, 4, Blocks.BRICK_WALL);
		p.b(19, 1, 4, Blocks.BRICK_WALL);
		Plantas.caminho(p, 9, 18, 11, 25);
		Plantas.fonte(p, 8, 20, 12, 24);
		Plantas.caminho(p, 6, 19, 7, 25);
		Plantas.caminho(p, 13, 19, 14, 25);
		Plantas.caminho(p, 6, 25, 14, 25);
		Plantas.caminho(p, 6, 18, 14, 19);
		Plantas.canteiro(p, 2, 19, 5, 25);
		Plantas.canteiro(p, 15, 19, 18, 25);
		p.placa(5, 1, 18, S, false, "Quintal de", "ervas e flores", "Remédio, só com", "orientação");
		Plantas.cadeiras(p, 9, 11, 1, 26, N);
		for (int[] c : new int[][]{{1, 9}, {19, 9}, {1, 18}, {19, 18}, {4, 26}, {16, 26}})
			Plantas.poste(p, c[0], c[1]);
	}

	// ================================================================== Horta comunitária (lugar fictício)

	private static void horta(PecaEspirita p) {
		Estilo e = p.estilo();
		Plantas.caminho(p, 0, 0, 34, 1);
		p.contorno(0, 1, 2, 34, 30, e.cerca.defaultBlockState());
		p.ar(16, 1, 2, 18, 1, 2);
		for (int x : new int[]{15, 19})
			p.caixa(x, 1, 2, x, 3, 2, e.estrutura);
		p.caixa(15, 4, 2, 19, 4, 2, e.piso == Blocks.PACKED_MUD ? Blocks.SPRUCE_PLANKS : e.piso);
		p.lanterna(17, 3, 2, true);
		Plantas.caminho(p, 16, 2, 18, 21);
		Plantas.caminho(p, 2, 11, 32, 11);
		Plantas.caminho(p, 2, 20, 32, 21);
		p.placa(20, 1, 1 + 2, S, false, "Horta", "comunitária", "Plantar para", "doar");

		// Quatro canteiros: três plantados e um esperando o jogador.
		cultivo(p, 4, 5, 13, 9, true, Blocks.CARROTS, Blocks.POTATOES);
		cultivo(p, 21, 5, 30, 9, true);
		cultivo(p, 4, 13, 13, 17, true, Blocks.WHEAT, Blocks.BEETROOTS, Blocks.CARROTS, Blocks.WHEAT);
		cultivo(p, 21, 13, 30, 17, true, Blocks.POTATOES, Blocks.CARROTS, Blocks.BEETROOTS);
		p.placa(20, 1, 10, S, false, "Este canteiro", "é seu também:", "plante aqui", "para doar");
		// Espantalho.
		p.b(8, 0, 14, Blocks.DIRT);
		p.b(8, 1, 14, e.cerca);
		p.b(8, 2, 14, Blocks.HAY_BLOCK);
		p.b(7, 2, 14, e.cerca);
		p.b(9, 2, 14, e.cerca);
		p.b(8, 3, 14, virado(Blocks.CARVED_PUMPKIN, S));
		for (int z = 5; z <= 17; z += 2) {
			girassol(p, 1, z);
			girassol(p, 33, z);
		}

		// Galpão (x 3..15, z 23..29), sempre aberto.
		corpo(p, 3, 23, 15, 29, 4);
		telhadoBaixo(p, 3, 23, 15, 29, 4, Blocks.BRICK_SLAB);
		p.ar(8, 1, 23, 10, 3, 23);
		p.caixa(8, 0, 22, 10, 0, 22, e.caminho);
		janela(p, 5, 2, 2, 23, true);
		janela(p, 13, 2, 2, 23, true);
		for (int x : new int[]{5, 9, 13})
			janela(p, x, 2, 2, 29, true);
		janela(p, 3, 2, 2, 26, false);
		janela(p, 15, 2, 2, 26, false);
		p.atrilComLivro(11, 1, 25, W, LivrosLocais.horta());
		p.barril(4, 1, 24, new ItemStack(Items.WHEAT_SEEDS, 8), new ItemStack(Items.BEETROOT_SEEDS, 8), new ItemStack(Items.CARROT, 4), new ItemStack(Items.POTATO, 4));
		p.placa(5, 1, 24, E, false, "Sementes", "para quem", "vier plantar", "");
		p.b(4, 1, 28, Blocks.HAY_BLOCK);
		p.b(5, 1, 28, Blocks.HAY_BLOCK);
		p.b(4, 2, 28, Blocks.HAY_BLOCK);
		p.b(7, 1, 28, Blocks.CRAFTING_TABLE);
		p.b(8, 1, 28, virado(Blocks.SMOKER, S));
		p.b(10, 1, 28, PecaEspirita.modOu("caixa_doacoes", Blocks.BARREL.defaultBlockState(), S));
		p.placa(11, 1, 28, S, false, "Caixa de doações", "Sopa, cesta", "básica ou", "agasalho");
		p.b(14, 1, 28, Blocks.BARREL);
		p.b(14, 2, 28, Blocks.BARREL);
		p.b(14, 1, 27, Blocks.BARREL);
		p.lanterna(6, 4, 26, true);
		p.lanterna(12, 4, 26, true);

		// Poço, composteiras e mesa comunitária sob a pérgola.
		poco(p, 18, 25);
		for (int x = 17; x <= 19; x++)
			p.b(x, 1, 29, Blocks.COMPOSTER);
		p.placa(20, 1, 29, S, false, "Composteiras", "Sobra vira adubo", "e volta para", "a terra");
		p.caixa(23, 0, 23, 32, 0, 29, Blocks.PACKED_MUD);
		for (int x : new int[]{23, 27, 32})
			for (int z : new int[]{23, 29})
				p.caixa(x, 1, z, x, 3, z, e.estrutura);
		p.caixa(22, 4, 22, 33, 4, 30, e.laje);
		Plantas.mesa(p, 25, 30, 26);
		Plantas.cadeiras(p, 25, 30, 1, 25, S);
		Plantas.cadeiras(p, 25, 30, 1, 27, N);
		p.jarraAgua(31, 1, 28);
		p.b(27, 2, 26, Blocks.POTTED_DANDELION);
		p.lanterna(25, 3, 26, true);
		p.lanterna(30, 3, 26, true);
		for (int[] c : new int[][]{{2, 3}, {32, 3}, {15, 12}, {19, 12}, {2, 19}, {32, 19}, {1, 28}, {15, 21 + 1}})
			Plantas.poste(p, c[0], c[1]);
	}

	// ================================================================== Gruta da prece (lugar fictício)

	private static void gruta(PecaEspirita p) {
		Estilo e = p.estilo();
		Block[] rocha = {Blocks.STONE, Blocks.STONE, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE};
		// Morro de pedra com a cavidade.
		for (int x = 1; x <= 23; x++)
			for (int z = 12; z <= 27; z++) {
				double dx = x - 12, dz = z - 20;
				int alto = (int) Math.round(7.5 * (1 - dx * dx / 121 - dz * dz / 56) + p.aleatorio().nextInt(2) * 0.6);
				for (int y = 1; y <= alto; y++) {
					Block r = y == alto ? Blocks.MOSS_BLOCK : rocha[p.aleatorio().nextInt(rocha.length)];
					boolean oco = dx * dx / 25 + dz * dz / 16 + (y - 1) * (y - 1) / 13.0 < 1 || Math.abs(dx) <= 1 && z <= 18 && y <= 3;
					if (!oco)
						p.b(x, y, z, r);
				}
				boolean entrada = Math.abs(dx) <= 1 && z <= 18;
				if (alto >= 1 && !entrada && p.aleatorio().nextInt(3) == 0)
					p.b(x, alto + 1, z, p.aleatorio().nextBoolean() ? Blocks.FERN : Blocks.MOSS_CARPET);
				if (alto >= 1)
					p.b(x, 0, z, p.aleatorio().nextInt(4) == 0 ? Blocks.MOSS_BLOCK : Blocks.STONE);
			}
		// Nascente no fundo, bancos de madeira e luz.
		p.caixa(10, -1, 22, 14, -1, 24, Blocks.STONE);
		p.caixa(11, 0, 22, 13, 0, 23, Blocks.WATER);
		Plantas.cadeiras(p, 9, 10, 1, 19, S);
		Plantas.cadeiras(p, 14, 15, 1, 19, S);
		for (int x : new int[]{8, 16}) {
			p.b(x, 1, 20, Blocks.MOSSY_COBBLESTONE);
			p.lanterna(x, 2, 20, false);
		}
		p.b(10, 1, 22, Blocks.FERN.defaultBlockState());
		p.b(10, 0, 22, Blocks.MOSS_BLOCK);
		p.b(14, 1, 22, Blocks.FERN.defaultBlockState());
		p.b(14, 0, 22, Blocks.MOSS_BLOCK);

		// Caminho, lago raso e jardim silvestre.
		Plantas.caminho(p, 11, 0, 13, 13);
		for (int x = 2; x <= 9; x++)
			for (int z = 3; z <= 10; z++) {
				double d = (x - 5.5) * (x - 5.5) / 9 + (z - 6.5) * (z - 6.5) / 9;
				if (d < 1) {
					p.b(x, -1, z, Blocks.CLAY);
					p.b(x, 0, z, Blocks.WATER);
					if (p.aleatorio().nextInt(6) == 0)
						p.b(x, 1, z, Blocks.LILY_PAD);
				} else if (p.aleatorio().nextInt(3) > 0)
					p.flor(x, 1, z);
			}
		Plantas.canteiro(p, 15, 2, 23, 10);
		arvoreGrande(p, 19, 6, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
		p.ar(17, 1, 9, 21, 1, 9);
		Plantas.cadeiras(p, 18, 20, 1, 9, N);
		Plantas.cadeiras(p, 4, 6, 1, 11, N);
		for (int[] c : new int[][]{{10, 2}, {14, 7}, {1, 11}, {23, 11}, {23, 1}, {1, 1}, {1, 25}, {23, 25}})
			Plantas.poste(p, c[0], c[1]);
		p.b(14, 1, 11, Blocks.AIR);
		p.atrilComLivro(14, 1, 11, W, LivrosLocais.gruta());
		p.placa(14, 1, 1, S, false, "Gruta da Prece", "Recanto para", "silêncio e prece", "(fictício)");
	}
}
