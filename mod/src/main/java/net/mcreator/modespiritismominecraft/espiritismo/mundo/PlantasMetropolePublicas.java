package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;

import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.conectado;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.escada;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.lajeCima;

/**
 * Lotes públicos das metrópoles: parque, prefeitura, rodoviária, escola, hospital, biblioteca e teatro. Mesmas regras de
 * {@link PlantasMetropole}: o lote inteiro é do prédio, frente em z = 0, piso em y = 0, moradores por último.
 */
final class PlantasMetropolePublicas {
	private static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;

	private PlantasMetropolePublicas() {
	}

	static void construir(Obra o) {
		switch (o.p.modelo()) {
			case PARQUE -> parque(o);
			case PREFEITURA -> prefeitura(o);
			case RODOVIARIA -> rodoviaria(o);
			case ESCOLA_GRANDE -> PlantasMetropoleServicos.escola(o);
			case HOSPITAL_GERAL -> PlantasMetropoleServicos.hospital(o);
			case BIBLIOTECA_CENTRAL -> biblioteca(o);
			default -> teatro(o);
		}
	}

	/** Nome da cidade para placas (15 letras no máximo). */
	static String cidade(Obra o) {
		String n = o.p.rotulo().replace("Povoado de ", "");
		return n.isEmpty() ? "da Cidade" : n.length() > 15 ? n.substring(0, 15).trim() : n;
	}

	/** Bandeira da cidade (verde e branca) num mastro. */
	static void bandeira(Obra o, int x, int z, int h, Block cor) {
		o.b(x, 1, z, Blocks.SMOOTH_STONE);
		o.caixa(x, 2, z, x, h, z, Blocks.BIRCH_FENCE);
		o.caixa(x + 1, h - 1, z, x + 2, h, z, cor);
		o.b(x + 1, h, z, Blocks.WHITE_WOOL);
	}

	// ================================================================== parque

	private static void parque(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.GRASS_BLOCK);
		Block trilha = o.sorte(20, 2) == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.STONE_BRICKS;
		// Lago de contorno irregular, raso, com fundo de areia.
		int cx = 32, cz = 31;
		for (int x = 20; x <= 45; x++)
			for (int z = 21; z <= 42; z++) {
				double dx = (x - cx) / 11.0, dz = (z - cz) / 8.5, r = dx * dx + dz * dz + 0.13 * Math.sin(x * 0.9) + 0.11 * Math.cos(z * 1.1);
				if (r < 1) {
					o.b(x, -1, z, Blocks.CLAY);
					o.b(x, 0, z, Blocks.WATER);
					if (r > 0.55 && o.sorte(x * 53 + z, 9) == 0)
						o.b(x, 1, z, Blocks.LILY_PAD);
				} else if (r < 1.22)
					o.b(x, 0, z, o.sorte(x * 17 + z * 5, 4) == 0 ? Blocks.MOSS_BLOCK : Blocks.SAND);
			}
		// Caminhos: volta completa, eixo da entrada ao fundo e ligação leste-oeste.
		o.paredes(4, 4, 43, 43, 0, 0, trilha);
		o.paredes(5, 5, 42, 42, 0, 0, trilha);
		o.caixa(16, 0, 0, 18, 0, 47, trilha);
		o.caixa(0, 0, 14, 47, 0, 16, trilha);
		o.caixa(13, 0, 11, 21, 0, 19, trilha);
		o.balizas(39, 47, 8, 47);
		// Ponte de madeira em arco sobre o lago.
		for (int x = 19; x <= 46; x++) {
			int d = Math.min(x - 19, 46 - x);
			boolean alto = d >= 3;
			for (int z = 30; z <= 32; z++) {
				if (d < 2)
					o.b(x, 0, z, trilha);
				else if (d == 2)
					p.b(x, 1, z, Blocks.SPRUCE_SLAB.defaultBlockState());
				else
					o.b(x, 1, z, Blocks.SPRUCE_PLANKS);
			}
			if (alto) {
				o.b(x, 1, 29, Blocks.SPRUCE_PLANKS);
				o.b(x, 1, 33, Blocks.SPRUCE_PLANKS);
				p.b(x, 2, 29, conectado(Blocks.SPRUCE_FENCE, true));
				p.b(x, 2, 33, conectado(Blocks.SPRUCE_FENCE, true));
				if (d % 5 == 3) {
					p.lanterna(x, 3, 29, false);
					p.lanterna(x, 3, 33, false);
				}
			}
		}
		// Fonte no cruzamento.
		p.contorno(15, 1, 13, 19, 17, Blocks.STONE_BRICK_SLAB.defaultBlockState());
		o.caixa(15, 0, 13, 19, 0, 17, Blocks.STONE_BRICKS);
		o.caixa(16, -1, 14, 18, -1, 16, Blocks.STONE_BRICKS);
		o.caixa(16, 0, 14, 18, 0, 16, Blocks.WATER);
		o.caixa(17, 0, 15, 17, 2, 15, Blocks.CHISELED_STONE_BRICKS);
		o.b(17, 3, 15, Blocks.SEA_LANTERN);
		// Coreto oitavado.
		o.caixa(6, 0, 7, 12, 0, 12, Blocks.SMOOTH_STONE);
		for (int[] c : new int[][]{{6, 8}, {6, 11}, {12, 8}, {12, 11}, {8, 7}, {10, 7}, {8, 12}, {10, 12}})
			o.caixa(c[0], 1, c[1], c[0], 3, c[1], Blocks.WHITE_CONCRETE);
		o.caixa(6, 4, 8, 12, 4, 11, Blocks.OXIDIZED_CUT_COPPER);
		o.caixa(7, 4, 7, 11, 4, 12, Blocks.OXIDIZED_CUT_COPPER);
		o.caixa(8, 5, 8, 10, 5, 11, Blocks.OXIDIZED_CUT_COPPER);
		o.b(9, 6, 9, Blocks.OXIDIZED_CUT_COPPER_SLAB);
		p.lanterna(9, 3, 9, true);
		// Brinquedos: escorregador, balanços e caixa de areia.
		o.caixa(24, 0, 7, 40, 0, 12, Blocks.SMOOTH_SANDSTONE);
		o.caixa(25, 0, 8, 28, 0, 11, Blocks.SAND);
		p.contorno(24, 1, 7, 29, 12, Blocks.SPRUCE_SLAB.defaultBlockState());
		p.b(26, 1, 7, Blocks.AIR.defaultBlockState());
		p.b(27, 1, 7, Blocks.AIR.defaultBlockState());
		for (int k = 0; k < 3; k++) // escorregador
			p.b(32 + k, 3 - k, 9, escada(Blocks.RED_NETHER_BRICK_STAIRS, W));
		o.caixa(31, 1, 9, 31, 3, 9, Blocks.YELLOW_WOOL);
		o.caixa(32, 1, 9, 32, 2, 9, Blocks.YELLOW_WOOL);
		o.b(33, 1, 9, Blocks.YELLOW_WOOL);
		for (int k = 0; k < 3; k++)
			p.b(31, 1 + k, 12 - k, escada(Blocks.OAK_STAIRS, S));
		o.caixa(31, 1, 11, 31, 1, 11, Blocks.OAK_PLANKS);
		o.caixa(31, 1, 10, 31, 2, 10, Blocks.OAK_PLANKS);
		for (int x : new int[]{36, 40}) // balanços
			o.caixa(x, 1, 9, x, 4, 9, Blocks.OAK_FENCE);
		o.gradeX(36, 40, 5, 9, Blocks.OAK_FENCE);
		for (int x : new int[]{37, 39}) {
			o.caixa(x, 2, 9, x, 4, 9, Blocks.IRON_CHAIN);
			p.b(x, 1, 9, lajeCima(Blocks.OAK_SLAB));
		}
		// Quadra de esportes, com alambrado baixo.
		o.caixa(6, 0, 22, 14, 0, 39, Blocks.CYAN_TERRACOTTA);
		p.contorno(7, 0, 23, 13, 38, Blocks.WHITE_CONCRETE.defaultBlockState());
		o.caixa(7, 0, 30, 13, 0, 31, Blocks.WHITE_CONCRETE);
		for (int z : new int[]{23, 38}) {
			for (int x : new int[]{9, 11})
				o.caixa(x, 1, z, x, 2, z, Blocks.BIRCH_FENCE);
			o.gradeX(9, 11, 3, z, Blocks.BIRCH_FENCE);
		}
		o.bancoZ(15, 0, 26, 29, E);
		o.bancoZ(15, 0, 32, 35, E);
		// Quiosque com mesas de jogos.
		o.caixa(38, 0, 18, 44, 0, 23, Blocks.TERRACOTTA);
		o.paredes(41, 18, 44, 21, 1, 3, Blocks.OAK_PLANKS);
		p.ar(41, 2, 19, 41, 2, 20);
		o.porta(43, 0, 21, N);
		o.caixa(40, 4, 17, 45, 4, 22, Blocks.HAY_BLOCK);
		o.caixa(41, 5, 18, 44, 5, 21, Blocks.HAY_BLOCK);
		p.lanterna(42, 3, 19, true);
		o.b(43, 1, 19, Blocks.BARREL);
		for (int z : new int[]{19, 22}) {
			p.b(39, 1, z, lajeCima(Blocks.SMOOTH_STONE_SLAB));
			o.b(39, 2, z, Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
			o.cadeira(38, 0, z, W);
		}
		// Horto de árvores brasileiras (cores de ipê, quaresmeira, pau-ferro) e palmeiras na entrada.
		Block lilas = PecaEspirita.blocoMod("folhas_lilases").orElse(Blocks.CHERRY_LEAVES), laranja = PecaEspirita.blocoMod("folhas_alaranjadas").orElse(Blocks.FLOWERING_AZALEA_LEAVES);
		Object[][] arvores = {{9, 45, Blocks.OAK_LOG, laranja}, {24, 45, Blocks.OAK_LOG, lilas}, {37, 45, Blocks.OAK_LOG, laranja}, {45, 37, Blocks.DARK_OAK_LOG, Blocks.OAK_LEAVES},
				{2, 20, Blocks.OAK_LOG, lilas}, {2, 33, Blocks.OAK_LOG, laranja}, {45, 26, Blocks.OAK_LOG, lilas}, {22, 7, Blocks.OAK_LOG, laranja}, {2, 45, Blocks.OAK_LOG, Blocks.OAK_LEAVES},
				{45, 45, Blocks.OAK_LOG, lilas}, {2, 9, Blocks.OAK_LOG, Blocks.OAK_LEAVES}, {45, 9, Blocks.OAK_LOG, laranja}};
		for (Object[] a : arvores)
			o.arvore((int) a[0], (int) a[1], (Block) a[2], (Block) a[3]);
		o.arvoreGrande(22, 38, Blocks.DARK_OAK_LOG, Blocks.OAK_LEAVES);
		o.arvoreGrande(9, 18, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_LEAVES);
		for (int x : new int[]{12, 22, 32, 40})
			o.palmeira(x, 2, 7 + o.sorte(x, 3));
		// Bancos, canteiros, postes e entrada.
		for (int x : new int[]{8, 26, 34})
			o.bancoX(x, x + 1, 0, 3, N);
		for (int x : new int[]{24, 33}) {
			o.canteiro(x - 1, 18, x + 3, 19, false);
			o.bancoX(x, x + 2, 0, 17, N);
		}
		for (int[] c : new int[][]{{15, 2}, {19, 2}, {3, 14}, {3, 30}, {44, 13}, {15, 21}, {19, 24}, {15, 41}, {19, 41}, {30, 44}, {44, 40}, {30, 3}, {41, 3}, {5, 3}, {23, 13}, {41, 13}, {13, 6}, {5, 17},
				{26, 20}, {36, 20}, {10, 41}, {44, 24}, {3, 40}, {24, 4}, {36, 4}})
			o.poste(c[0], c[1]);
		p.placa(14, 1, 1, S, false, "Parque", cidade(o), "Cuide das", "árvores e lago");
		p.placa(23, 1, 6, S, false, "Brinquedos", "Crianças com", "um adulto", "por perto");
		o.pessoa("morador", null, 17, 1, 9);
		o.pessoa("morador", null, 38, 1, 15);
	}

	// ================================================================== prefeitura

	private static void prefeitura(Obra o) {
		PecaEspirita p = o.p;
		boolean classica = o.sorte(20, 2) == 0;
		o.terreno(Blocks.STONE_BRICKS);
		o.andar(2, 8, 29, 28, 0, 6, Blocks.POLISHED_DIORITE, o.parede);
		o.andar(2, 8, 29, 28, 6, 6, Blocks.SPRUCE_PLANKS, o.parede);
		o.caixa(2, 12, 8, 29, 12, 28, Blocks.SMOOTH_STONE);
		o.paredes(2, 8, 29, 28, 6, 6, o.claro);
		o.paredes(2, 8, 29, 28, 12, 13, o.claro);
		for (int f : new int[]{0, 6}) {
			for (int x : new int[]{4, 7, 23, 26}) {
				o.vx(x, x + 1, f + 2, f + 4, 8);
				o.vx(x, x + 1, f + 2, f + 4, 28);
				if (classica)
					p.caixa(x, f + 5, 7, x + 1, f + 5, 7, lajeCima(Blocks.SMOOTH_QUARTZ_SLAB));
			}
			for (int z : new int[]{11, 14, 21, 24})
				for (int x : new int[]{2, 29})
					o.vz(x, z, z + 1, f + 2, f + 4);
			o.divisa(10, 9, 10, 27, f, 6);
			o.divisa(21, 9, 21, 27, f, 6);
			o.divisa(3, 18, 9, 18, f, 6);
			o.divisa(22, 18, 28, 18, f, 6);
			o.divisa(13, 21, 13, 25, f, 6);
			o.divisa(17, 21, 17, 25, f, 6);
			o.divisa(13, 25, 17, 25, f, 6);
			o.porta(10, f, 13, E);
			o.porta(10, f, 23, E);
			o.porta(21, f, 13, W);
			o.porta(21, f, 23, W);
			for (int x : new int[]{6, 12, 19, 25})
				for (int z : new int[]{12, 17, 23})
					o.luz(x, f + 6, z);
		}
		o.escadaria(14, 20, 0, 6, 1);
		// Pórtico com sacada oficial.
		o.caixa(9, 6, 5, 22, 6, 7, o.claro);
		for (int x : new int[]{9, 13, 18, 22}) {
			o.caixa(x, 1, 5, x, classica ? 11 : 5, 5, classica ? Blocks.QUARTZ_PILLAR : o.claro);
		}
		for (int[] g : new int[][]{{10, 12}, {14, 17}, {19, 21}})
			o.gradeX(g[0], g[1], 7, 5, classica ? Blocks.DIORITE_WALL : Blocks.IRON_BARS);
		if (!classica)
			for (int x : new int[]{9, 13, 18, 22})
				o.b(x, 7, 5, o.claro);
		for (int x : new int[]{9, 22})
			o.gradeZ(x, 7, 6, 7, classica ? Blocks.DIORITE_WALL : Blocks.IRON_BARS);
		if (classica) { // entablamento e frontão
			o.caixa(9, 12, 5, 22, 12, 7, o.claro);
			for (int k = 0; k < 4; k++)
				o.caixa(10 + 2 * k, 13 + k, 5, 21 - 2 * k, 13 + k, 6, k == 3 ? o.detalhe : o.claro);
		} else // brises verticais no lugar das colunas
			for (int x = 3; x <= 28; x += x == 8 ? 15 : 1)
				if (x % 2 == 1)
					o.caixa(x, 7, 7, x, 11, 7, o.detalhe);
		o.portaDupla(15, 0, 8, S);
		o.vx(12, 13, 1, 4, 8);
		o.vx(18, 19, 1, 4, 8);
		o.portaDupla(15, 6, 8, S);
		o.vx(12, 13, 8, 10, 8);
		o.vx(18, 19, 8, 10, 8);
		o.letreiro(14, 2, 7, S, "Prefeitura", "Municipal", cidade(o), "");
		o.letreiro(17, 2, 7, S, "Atendimento", "a todos,", "sem distinção", "");
		p.lanterna(11, 5, 6, true);
		p.lanterna(20, 5, 6, true);
		// Torre do relógio.
		o.caixa(13, 13, 11, 18, 21, 16, o.parede);
		p.ar(14, 13, 12, 17, 21, 15);
		for (int x : new int[]{13, 18})
			for (int z : new int[]{11, 16})
				o.caixa(x, 13, z, x, 22, z, o.claro);
		o.caixa(13, 22, 11, 18, 22, 16, o.claro);
		o.caixa(14, 23, 12, 17, 23, 15, o.detalhe);
		o.caixa(15, 24, 13, 16, 24, 14, o.detalhe);
		for (int z : new int[]{11, 16}) { // mostrador 4 x 4 com ponteiros
			o.caixa(14, 17, z, 17, 20, z, Blocks.WHITE_CONCRETE);
			o.b(15, 18, z, Blocks.BLACK_CONCRETE);
			o.b(15, 19, z, Blocks.BLACK_CONCRETE);
			o.b(16, 18, z, Blocks.BLACK_CONCRETE);
		}
		for (int x : new int[]{13, 18})
			o.caixa(x, 17, 13, x, 20, 14, Blocks.IRON_BARS);
		// Esplanada: jardins, mastros e postes.
		o.canteiro(2, 1, 9, 3, false);
		o.canteiro(22, 1, 29, 3, false);
		o.palmeira(3, 5, 6);
		o.palmeira(28, 5, 6);
		bandeira(o, 10, 2, 8, Blocks.GREEN_WOOL);
		bandeira(o, 19, 2, 8, Blocks.BLUE_WOOL);
		o.poste(13, 1);
		o.poste(18, 1);
		o.poste(1, 7);
		o.poste(30, 7);
		o.canteiro(2, 30, 29, 30, true);

		// Térreo: atendimento, protocolo, saúde e educação, refeitório.
		o.caixa(15, 1, 10, 16, 1, 19, Blocks.GREEN_CARPET);
		o.caixa(11, 1, 9, 11, 1, 9, Blocks.MOSS_BLOCK);
		o.bancoZ(20, 0, 15, 18, E);
		o.planta(20, 0, 10);
		o.caixa(3, 1, 11, 7, 1, 11, Blocks.STRIPPED_SPRUCE_WOOD);
		o.computador(3, 0, 10, S);
		o.computador(5, 0, 10, S);
		o.cadeirasX(3, 8, 0, 14, N);
		o.cadeirasX(3, 8, 0, 16, N);
		o.letreiro(11, 3, 12, E, "Atendimento", "ao cidadão", "", "");
		for (int z = 20; z <= 26; z += 2) {
			o.arquivo(3, 0, z);
			o.arquivo(4, 0, z);
			o.arquivo(5, 0, z);
		}
		o.computador(8, 0, 26, S);
		o.letreiro(11, 3, 22, E, "Protocolo", "e arquivo", "", "");
		o.escritorio(23, 10, 28, 16, 0);
		o.letreiro(20, 3, 12, W, "Saúde e", "Educação", "", "");
		o.mesaPosta(24, 27, 0, 21);
		o.mesaPosta(24, 27, 0, 25);
		o.cozinha(28, 0, 26, W);
		o.letreiro(20, 3, 22, W, "Refeitório", "", "", "");
		// Andar nobre: plenário, comissões, gabinete e planejamento urbano.
		for (int z : new int[]{13, 15, 17})
			o.cadeirasX(3, 8, 6, z, N);
		o.caixa(4, 7, 10, 8, 7, 10, Blocks.STRIPPED_DARK_OAK_WOOD);
		o.cadeirasX(4, 8, 6, 9, S);
		p.tribuna(3, 7, 10, N);
		o.letreiro(11, 9, 12, E, "Plenário", "sessões abertas", "ao público", "");
		o.mesa(5, 6, 21, 6, 25);
		o.cadeirasZ(4, 6, 21, 25, W);
		o.cadeirasZ(7, 6, 21, 25, E);
		o.letreiro(11, 9, 22, E, "Comissões", "", "", "");
		o.computador(25, 6, 11, S);
		o.mesa(24, 6, 11, 24, 11);
		o.mesa(26, 6, 11, 26, 11);
		o.cadeirasX(24, 26, 6, 13, N);
		o.estante(28, 6, 15, 28, 3, 17);
		o.planta(22, 6, 9);
		o.letreiro(20, 9, 12, W, "Gabinete", "", "", "");
		// Maquete da cidade na sala de planejamento.
		o.caixa(24, 7, 21, 27, 7, 24, Blocks.LIME_TERRACOTTA);
		for (int x = 24; x <= 27; x++)
			for (int z = 21; z <= 24; z++)
				if (o.sorte(x * 11 + z, 3) > 0)
					o.b(x, 8, z, Blocks.QUARTZ_SLAB);
		o.b(28, 7, 27, Blocks.CARTOGRAPHY_TABLE);
		o.letreiro(20, 9, 22, W, "Planejamento", "urbano", "", "");
		o.bancoZ(11, 6, 14, 17, W);
		o.planta(20, 6, 26);
		o.caixaDagua(24, 13, 23);
		o.solar(4, 9, 13, 22);

		o.pessoa("morador", "Atendente", 7, 1, 9);
		o.pessoa("morador", "Secretária", 19, 1, 12);
		o.pessoa("morador", "Prefeita", 25, 7, 9);
		o.pessoa("visitante", "Visitante", 6, 1, 15);
	}

	// ================================================================== rodoviária

	private static void rodoviaria(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.SMOOTH_STONE);
		// Pista dos ônibus com baias inclinadas pintadas e plataforma.
		o.caixa(0, 0, 0, 47, 0, 9, Blocks.GRAY_CONCRETE);
		for (int x = 6; x <= 42; x += 6)
			for (int k = 0; k < 6; k++)
				o.b(x + k / 2, 0, 3 + k, Blocks.YELLOW_CONCRETE);
		o.caixa(0, 0, 10, 47, 0, 10, Blocks.YELLOW_TERRACOTTA);
		// Saguão envidraçado x 3..44, z 14..29.
		o.caixa(3, 0, 14, 44, 0, 29, Blocks.POLISHED_DIORITE);
		o.paredes(3, 14, 44, 29, 1, 7, o.parede);
		o.caixa(4, 1, 14, 43, 6, 14, o.vidro);
		for (int x = 9; x <= 39; x += 6)
			o.caixa(x, 1, 14, x, 7, 14, o.claro);
		for (int x : new int[]{3, 44})
			o.vz(x, 17, 25, 2, 5);
		for (int x : new int[]{12, 23, 34}) {
			o.caixa(x - 1, 1, 14, x + 2, 3, 14, o.claro);
			o.portaDupla(x, 0, 14, S);
		}
		// Cobertura em ondas sobre pilares em V, avançando até a pista.
		for (int x = 0; x <= 47; x++) {
			int y = 10 + (int) Math.round(1.6 * Math.sin((x + 3) * Math.PI / 8));
			o.caixa(x, y, 2, x, y, 30, o.claro);
			o.caixa(x, y, 2, x, y, 2, o.detalhe);
			o.caixa(x, y, 30, x, y, 30, o.detalhe);
			int y2 = 10 + (int) Math.round(1.6 * Math.sin((x + 4) * Math.PI / 8));
			for (int yy = Math.min(y, y2); yy < Math.max(y, y2); yy++) // sem frestas entre os degraus da onda
				o.caixa(y < y2 ? x : Math.min(47, x + 1), yy + (y < y2 ? 1 : 0), 2, y < y2 ? x : Math.min(47, x + 1), yy + (y < y2 ? 1 : 0), 30, o.claro);
			if (x >= 3 && x <= 44) { // fecho entre a parede e a onda
				o.caixa(x, 8, 14, x, y - 1, 14, o.vidro);
				o.caixa(x, 8, 29, x, y - 1, 29, o.parede);
			}
		}
		for (int x : new int[]{3, 44})
			o.caixa(x, 8, 15, x, 9, 28, o.vidro);
		for (int x = 5; x <= 42; x += 12) {
			for (int k = 0; k <= 3; k++) {
				o.caixa(x + 1 - k / 2, 1 + 2 * k, 11, x + 1 - k / 2, 2 + 2 * k, 11, o.claro);
				o.caixa(x + 2 + k / 2, 1 + 2 * k, 11, x + 2 + k / 2, 2 + 2 * k, 11, o.claro);
			}
			o.caixa(x, 9, 11, x + 3, 9, 11, o.claro);
		}
		int plataforma = 1;
		for (int x = 11; x <= 41; x += 6) {
			o.caixa(x, 1, 12, x, 2, 12, o.detalhe);
			p.lanterna(x, 3, 12, false);
			o.letreiro(x, 2, 11, S, "Plataforma", String.valueOf(plataforma++), "", "");
			o.bancoX(x + 3, x + 4, 0, 13, N);
		}
		// Bilheterias com escritório em cima, à esquerda.
		o.caixa(4, 4, 22, 17, 4, 28, Blocks.SMOOTH_STONE);
		o.divisa(4, 23, 14, 23, 0, 4);
		for (int x = 5; x <= 13; x += 3) {
			p.ar(x, 2, 23, x + 1, 3, 23);
			o.computador(x, 0, 24, N);
			o.b(x + 2, 3, 23, Blocks.WHITE_CONCRETE);
		}
		o.letreiro(7, 3, 22, S, "Bilheteria", "", "", "");
		o.letreiro(10, 3, 22, S, "Passagens", "intermunicipais", "", "");
		o.divisa(14, 23, 14, 28, 0, 4);
		o.porta(14, 0, 24, W);
		o.pendente(6, 0, 26);
		o.pendente(11, 0, 26);
		o.divisa(18, 25, 18, 28, 0, 4);
		o.escadaria(15, 24, 0, 4, 1);
		o.caixa(18, 5, 25, 18, 5, 28, Blocks.WHITE_CONCRETE);
		o.gradeX(4, 17, 5, 22, Blocks.IRON_BARS);
		o.caixa(18, 4, 22, 18, 4, 24, Blocks.SMOOTH_STONE);
		o.gradeZ(18, 5, 22, 24, Blocks.IRON_BARS);
		o.escritorio(5, 26, 13, 28, 4);
		p.lanterna(4, 5, 24, false);
		p.lanterna(14, 5, 28, false);
		// Lanchonete, guarda-volumes e sanitários, à direita.
		o.caixa(33, 1, 24, 42, 1, 24, Blocks.SMOOTH_QUARTZ);
		for (int x = 33; x <= 43; x++)
			o.b(x, 1, 28, x % 3 == 0 ? Blocks.SMOKER : x % 3 == 1 ? Blocks.BARREL : Blocks.WHITE_CONCRETE);
		o.caixa(33, 4, 24, 43, 4, 28, o.detalhe);
		o.caixa(32, 1, 24, 32, 4, 28, o.parede);
		o.letreiro(32, 3, 23, S, "Lanchonete", "Boa Viagem", "", "");
		o.pendente(35, 0, 26);
		o.pendente(41, 0, 26);
		for (int x : new int[]{34, 38, 42})
			o.mesaPosta(x, x, 0, 20);
		for (int x = 21; x <= 27; x++)
			o.caixa(x, 1, 28, x, 3, 28, x % 2 == 0 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.CYAN_TERRACOTTA);
		o.letreiro(24, 3, 27, S, "Guarda-volumes", "", "", "");
		// Painel de horários e bancos de espera.
		o.caixa(21, 1, 21, 21, 3, 21, o.claro);
		o.caixa(26, 1, 21, 26, 3, 21, o.claro);
		o.caixa(21, 4, 21, 26, 5, 21, Blocks.BLACK_CONCRETE);
		o.letreiro(22, 4, 20, S, "PARTIDAS", "06:00 Litoral", "08:30 Serra", "12:00 Capital");
		o.letreiro(25, 4, 20, S, "CHEGADAS", "07:15 Interior", "11:40 Capital", "18:20 Litoral");
		for (int z : new int[]{17, 19}) {
			o.bancoX(6, 10, 0, z, N);
			o.bancoX(17, 21, 0, z, N);
			o.bancoX(26, 30, 0, z, N);
		}
		for (int x = 7; x <= 42; x += 7) { // luminárias em hastes
			int y = 10 + (int) Math.round(1.6 * Math.sin((x + 3) * Math.PI / 8));
			o.caixa(x, 7, 18, x, y - 1, 18, Blocks.IRON_CHAIN);
			p.lanterna(x, 6, 18, true);
			o.caixa(x, 7, 6, x, y - 1, 6, Blocks.IRON_CHAIN);
			p.lanterna(x, 6, 6, true);
		}
		p.lanterna(24, 6, 21, false);
		for (int x : new int[]{21, 29})
			p.lanterna(x, 1, 26, false);
		o.planta(4, 0, 15);
		o.planta(43, 0, 15);
		o.porta(29, 0, 29, N);
		o.poste(1, 31);
		o.poste(46, 31);
		o.letreiro(22, 3, 13, S, "Rodoviária", cidade(o), "Boa viagem!", "");

		o.pessoa("morador", "Bilheteiro", 7, 1, 25);
		o.pessoa("comerciante", "Atendente", 37, 1, 26);
		o.pessoa("visitante", "Viajante", 14, 1, 18);
		o.pessoa("visitante", "Viajante", 33, 1, 17);
	}

	// ================================================================== biblioteca central

	private static void biblioteca(Obra o) {
		PecaEspirita p = o.p;
		int frente = o.sorte(20, 2);
		o.terreno(Blocks.STONE_BRICKS);
		o.andar(2, 5, 29, 28, 0, 6, Blocks.OAK_PLANKS, o.parede);
		o.andar(2, 5, 29, 28, 6, 6, Blocks.OAK_PLANKS, o.parede);
		o.caixa(2, 12, 5, 29, 12, 28, Blocks.SMOOTH_STONE);
		o.paredes(2, 5, 29, 28, 6, 6, o.claro);
		o.paredes(2, 5, 29, 28, 12, 13, o.claro);
		// Átrio com claraboia em pirâmide.
		p.ar(12, 6, 9, 19, 6, 17);
		o.gradeX(11, 20, 7, 8, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
		o.gradeX(11, 20, 7, 18, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
		o.gradeZ(11, 7, 9, 17, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
		o.gradeZ(20, 7, 9, 17, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
		p.ar(12, 12, 9, 19, 12, 17);
		o.paredes(11, 8, 20, 18, 13, 13, o.claro);
		for (int k = 0; k < 5; k++) {
			o.paredes(11 + k, 8 + k, 20 - k, 18 - k, 14 + k, 14 + k, o.vidro);
			if (k == 4)
				o.caixa(15, 18, 12, 16, 18, 14, o.vidro);
		}
		// Fachada: panos de vidro com colunata alta (0) ou brises de madeira (1).
		o.caixa(4, 1, 5, 27, 4, 5, o.vidro);
		o.caixa(4, 7, 5, 27, 10, 5, o.vidro);
		o.caixa(13, 1, 5, 18, 4, 5, o.claro);
		o.portaDupla(15, 0, 5, S);
		if (frente == 0) {
			o.caixa(2, 11, 2, 29, 12, 4, o.claro);
			for (int x : new int[]{2, 7, 12, 19, 24, 29})
				o.caixa(x, 1, 2, x, 10, 2, o.claro);
		} else {
			o.caixa(1, 6, 3, 30, 6, 4, o.claro);
			o.caixa(1, 12, 3, 30, 12, 4, o.claro);
			for (int x = 1; x <= 30; x += x == 13 ? 5 : 2)
				o.caixa(x, 7, 3, x, 11, 3, Blocks.STRIPPED_SPRUCE_WOOD);
			for (int x = 14; x <= 17; x++) // jardineira no vão do meio
				o.folhas(x, 7, 3, Blocks.AZALEA_LEAVES);
			for (int x : new int[]{1, 30})
				o.caixa(x, 1, 3, x, 5, 3, o.claro);
		}
		for (int f : new int[]{0, 6})
			for (int x : new int[]{2, 29})
				for (int z = 8; z <= 24; z += 4)
					o.vz(x, z, z + 1, f + 2, f + 4);
		o.letreiro(14, 2, 4, S, "Biblioteca", "Central", cidade(o), "");
		o.letreiro(17, 2, 4, S, "Entrada livre", "Silêncio que", "acolhe", "");
		// Escadaria no fundo.
		for (int f : new int[]{0, 6}) {
			o.divisa(13, 22, 13, 26, f, 6);
			o.divisa(17, 22, 17, 26, f, 6);
			o.divisa(13, 26, 17, 26, f, 6);
		}
		o.escadaria(14, 21, 0, 6, 1);
		// Acervo: fileiras de estantes nas laterais, com corredores de 2.
		for (int f : new int[]{0, 6}) {
			for (int z = 8; z <= 26; z += 3) {
				if (f == 6 && z > 16)
					break;
				o.estante(4, f, z, 8, 3, z);
				o.estante(23, f, z, 27, 3, z);
			}
			for (int z : new int[]{7, 13, 19, 25})
				for (int x : new int[]{3, 10, 21, 28})
					o.luz(x, f + 6, z);
			o.luz(15, f + 6, 7);
			o.luz(15, f + 6, 20);
			o.luz(15, f + 6, 27);
			for (int z : new int[]{9, 12, 15, 18, 21, 24})
				for (int x : new int[]{6, 25})
					if (f == 0 || z < 18)
						o.luz(x, f + 6, z + 1);
		}
		// Térreo do átrio: balcão e mesas de leitura.
		o.caixa(14, 1, 9, 17, 1, 9, Blocks.STRIPPED_SPRUCE_WOOD);
		o.computador(14, 0, 10, N);
		o.computador(17, 0, 10, N);
		for (int z : new int[]{14, 17}) {
			o.mesaPosta(13, 14, 0, z);
			o.mesaPosta(17, 18, 0, z);
			p.movel("luminaria_mesa", 13, 2, z, S);
			p.movel("luminaria_mesa", 18, 2, z, S);
		}
		p.movel("globo_estudo", 14, 2, 14, S);
		p.atrilComLivro(11, 1, 7, S, LivrosMetropole.biblioteca());
		o.planta(20, 0, 6);
		p.movel("estante_espirita", 20, 1, 19, W);
		o.letreiro(21, 2, 19, E, "Filosofia,", "ciências e", "religiões", "");
		o.b(20, 2, 19, Blocks.BOOKSHELF);
		// Em cima: infantil a oeste, computadores a leste, hemeroteca no fundo.
		o.divisa(3, 19, 9, 19, 6, 6);
		o.divisa(22, 19, 28, 19, 6, 6);
		o.divisa(9, 19, 9, 27, 6, 6);
		o.divisa(22, 19, 22, 27, 6, 6);
		o.porta(9, 6, 21, E);
		o.porta(22, 6, 21, W);
		o.caixa(4, 7, 21, 8, 7, 25, Blocks.YELLOW_CARPET);
		o.estante(3, 6, 20, 3, 2, 26);
		for (int x : new int[]{5, 7})
			o.b(x, 7, 23, Blocks.LIME_WOOL);
		o.letreiro(10, 9, 21, E, "Cantinho da", "leitura infantil", "", "");
		for (int z : new int[]{22, 25})
			for (int x : new int[]{24, 26, 28})
				o.computador(x, 6, z, S);
		o.letreiro(21, 9, 21, W, "Computadores", "uso gratuito", "", "");
		o.estante(18, 6, 27, 20, 3, 27);
		o.mesaPosta(12, 18, 6, 6);
		o.canteiro(3, 1, 12, 1, false);
		o.canteiro(19, 1, 28, 1, false);
		o.poste(13, 1);
		o.poste(18, 1);
		o.canteiro(3, 30, 28, 30, true);
		o.solar(4, 9, 13, 21);
		o.solar(22, 27, 13, 21);

		o.pessoa("bibliotecaria", "Bibliotecária", 16, 1, 11);
		o.pessoa("bibliotecaria", "Bibliotecário", 24, 7, 20);
		o.pessoa("visitante", "Leitora", 16, 1, 15);
	}

	// ================================================================== teatro

	private static void teatro(Obra o) {
		PecaEspirita p = o.p;
		Block veludo = o.sorte(20, 2) == 0 ? Blocks.RED_WOOL : Blocks.BLUE_WOOL, tapete = veludo == Blocks.RED_WOOL ? Blocks.RED_CARPET : Blocks.BLUE_CARPET;
		o.terreno(Blocks.STONE_BRICKS);
		o.caixa(2, 0, 3, 29, 0, 29, Blocks.DARK_OAK_PLANKS);
		o.paredes(2, 3, 29, 29, 1, 11, o.parede);
		o.caixa(2, 12, 3, 29, 12, 29, Blocks.SMOOTH_STONE);
		o.paredes(2, 3, 29, 29, 12, 13, o.claro);
		// Torre do palco.
		o.paredes(6, 23, 25, 29, 13, 17, o.parede);
		o.caixa(6, 18, 23, 25, 18, 29, o.claro);
		p.ar(7, 12, 24, 24, 12, 28);
		// Fachada déco: volume central escalonado, frisos verticais e marquise.
		o.caixa(9, 1, 2, 22, 13, 2, o.parede);
		o.caixa(11, 14, 2, 20, 15, 3, o.parede);
		o.caixa(13, 16, 2, 18, 17, 3, o.claro);
		for (int x : new int[]{9, 12, 19, 22})
			o.caixa(x, 5, 1, x, 13, 1, o.detalhe);
		for (int x : new int[]{14, 17}) {
			o.caixa(x, 6, 2, x, 12, 2, o.vidro);
			o.caixa(x, 7, 3, x, 10, 3, o.vidro);
		}
		o.caixa(15, 5, 1, 16, 16, 1, o.claro);
		o.caixa(8, 4, 0, 23, 4, 2, o.detalhe);
		for (int x = 9; x <= 22; x += 2)
			o.b(x, 4, 0, Blocks.OCHRE_FROGLIGHT);
		for (int x : new int[]{10, 13, 17, 20}) {
			p.ar(x, 1, 2, x + 1, 3, 2);
			o.portaDupla(x, 0, 3, S);
			o.p.ar(x, 1, 2, x + 1, 3, 2);
		}
		for (int x : new int[]{4, 25}) {
			o.vx(x, x + 2, 2, 4, 3);
			o.vx(x, x + 2, 8, 10, 3);
		}
		o.letreiro(9, 2, 1, S, "Teatro", "Municipal", cidade(o), "");
		o.letreiro(22, 2, 1, S, "Hoje:", "música, dança", "e poesia", "da cidade");
		// Saguão de dois pisos.
		o.caixa(3, 1, 10, 28, 11, 10, Blocks.WHITE_CONCRETE);
		o.caixa(3, 6, 4, 28, 6, 9, Blocks.DARK_OAK_PLANKS);
		o.divisa(6, 7, 6, 9, 0, 6);
		o.divisa(6, 7, 6, 9, 6, 6);
		o.escadaria(3, 5, 0, 6, 1);
		o.caixa(3, 1, 10, 5, 11, 10, Blocks.WHITE_CONCRETE);
		o.b(4, 5, 10, Blocks.OCHRE_FROGLIGHT);
		o.caixa(8, 1, 5, 27, 1, 9, tapete);
		o.caixa(24, 1, 5, 24, 1, 7, Blocks.STRIPPED_DARK_OAK_WOOD);
		o.b(27, 1, 8, Blocks.BARREL);
		o.letreiro(23, 1, 6, W, "Bilheteria e", "chapelaria", "", "");
		for (int x : new int[]{9, 15, 21, 26}) {
			o.luz(x, 6, 6);
			o.luz(x, 12, 6);
		}
		o.mesaPosta(22, 25, 6, 6);
		o.b(28, 7, 9, Blocks.BARREL);
		o.planta(10, 6, 4);
		o.planta(20, 6, 4);
		// Plateia: corredores nas laterais, fileiras em degraus que sobem para a entrada.
		for (int x : new int[]{4, 26})
			o.portaDupla(x, 0, 10, S);
		for (int d = 1; d <= 3; d++) {
			int z = 17 - 2 * d; // platô z e z - 1
			o.caixa(6, 1, z - 1, 25, d, z, Blocks.DARK_OAK_PLANKS);
			for (int x : new int[]{6, 25})
				p.b(x, d, z, escada(Blocks.DARK_OAK_STAIRS, S));
		}
		for (int z = 10; z <= 19; z++) {
			int alt = z >= 16 ? 0 : z >= 14 ? 1 : z >= 12 ? 2 : 3;
			if (z == 10)
				continue;
			if (z % 2 == 1 || z == 19)
				for (int x = 8; x <= 23; x++)
					if (x != 15 && x != 16)
						p.b(x, alt + 1, z == 19 ? 19 : z - (alt > 0 ? 1 : 0), escada(tapete == Blocks.RED_CARPET ? Blocks.MANGROVE_STAIRS : Blocks.WARPED_STAIRS, S));
		}
		p.ar(15, 1, 16, 16, 2, 19);
		// Balcão superior.
		o.caixa(3, 6, 11, 28, 6, 14, Blocks.DARK_OAK_PLANKS);
		o.gradeX(3, 28, 7, 14, Blocks.IRON_BARS);
		o.portaDupla(8, 6, 10, S);
		o.portaDupla(22, 6, 10, S);
		for (int x = 5; x <= 26; x++)
			if (x < 7 || x > 10 && x < 21 || x > 24)
				p.b(x, 7, 12, escada(tapete == Blocks.RED_CARPET ? Blocks.MANGROVE_STAIRS : Blocks.WARPED_STAIRS, S));
		// Palco com boca de cena, cortinas e coxias.
		o.caixa(3, 1, 22, 28, 1, 28, Blocks.SPRUCE_PLANKS);
		o.caixa(3, 2, 22, 28, 11, 22, o.claro);
		p.ar(8, 2, 22, 23, 8, 22);
		o.caixa(8, 2, 23, 8, 8, 23, veludo);
		o.caixa(9, 2, 23, 9, 8, 23, veludo);
		o.caixa(22, 2, 23, 22, 8, 23, veludo);
		o.caixa(23, 2, 23, 23, 8, 23, veludo);
		o.caixa(8, 8, 23, 23, 9, 23, veludo);
		for (int x : new int[]{4, 27})
			p.b(x, 1, 21, escada(Blocks.SPRUCE_STAIRS, N));
		p.ar(4, 2, 22, 4, 4, 22);
		p.ar(27, 2, 22, 27, 4, 22);
		for (int x : new int[]{10, 14, 17, 21})
			o.b(x, 1, 22, Blocks.OCHRE_FROGLIGHT);
		p.b(19, 2, 26, Blocks.NOTE_BLOCK.defaultBlockState());
		o.caixa(12, 2, 25, 13, 2, 25, Blocks.BLACK_CONCRETE); // piano
		o.b(14, 2, 25, Blocks.NOTE_BLOCK);
		o.cadeira(14, 1, 26, N);
		o.caixa(8, 2, 28, 23, 8, 28, o.sorte(26, 2) == 0 ? Blocks.LIGHT_BLUE_TERRACOTTA : Blocks.GREEN_TERRACOTTA);
		o.b(28, 2, 27, Blocks.LOOM);
		o.b(28, 2, 26, Blocks.WHITE_WOOL);
		o.b(3, 2, 27, Blocks.BARREL);
		for (int x : new int[]{5, 11, 20, 26}) {
			for (int z : new int[]{12, 17, 20})
				o.luz(x, 12, z);
			o.luz(x, 6, 12);
		}
		for (int x : new int[]{4, 27})
			o.luz(x, 12, 25);
		for (int x : new int[]{10, 15, 21}) {
			o.caixa(x, 10, 26, x, 17, 26, Blocks.IRON_CHAIN);
			p.lanterna(x, 9, 26, true);
		}
		o.porta(29, 1, 25, E);
		p.b(30, 1, 25, escada(Blocks.STONE_BRICK_STAIRS, W));
		p.b(30, 1, 24, Blocks.STONE_BRICK_SLAB.defaultBlockState());
		o.canteiro(2, 1, 6, 1, false);
		o.canteiro(25, 1, 29, 1, false);
		o.poste(1, 2);
		o.poste(30, 2);
		o.solar(5, 11, 13, 15);
		o.solar(19, 26, 13, 15);

		o.pessoa("morador", "Bilheteira", 25, 1, 6);
		o.pessoa("artesao", "Músico", 15, 2, 25);
		o.pessoa("morador", "Atriz", 18, 2, 24);
	}
}
