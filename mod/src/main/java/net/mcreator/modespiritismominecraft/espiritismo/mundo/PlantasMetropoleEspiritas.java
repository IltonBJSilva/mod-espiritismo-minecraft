package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;

import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.conectado;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.escada;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.lajeCima;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.virado;

/**
 * Casas espíritas e obras sociais das metrópoles: centro urbano, federação, livraria, casa da sopa, lar de idosos e
 * creche. Ambientes simples, de estudo e trabalho: mesa, livros, cadeiras, água e flores; sem altar, imagens, velas ou
 * símbolos. Mesmas regras de {@link PlantasMetropole}.
 */
final class PlantasMetropoleEspiritas {
	private static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;

	private PlantasMetropoleEspiritas() {
	}

	static void construir(Obra o) {
		switch (o.p.modelo()) {
			case CENTRO_URBANO -> centroUrbano(o);
			case FEDERACAO -> federacao(o);
			case LIVRARIA_ESPIRITA -> livraria(o);
			case CASA_DA_SOPA -> casaDaSopa(o);
			case LAR_DE_IDOSOS -> larDeIdosos(o);
			default -> creche(o);
		}
	}

	/** Sala de passe: cadeiras espaçadas, água e silêncio. */
	private static void salaDePasse(Obra o, int x0, int z0, int x1, int z1, int f) {
		PecaEspirita p = o.p;
		o.caixa(x0, f + 1, z0, x1, f + 1, z1, Blocks.LIGHT_BLUE_CARPET);
		for (int x = x0 + 1; x < x1; x += 2)
			p.b(x, f + 1, (z0 + z1) / 2, p.assento("maca_passe", N));
		p.jarraAgua(x1, f + 1, z1);
	}

	// ================================================================== centro espírita de bairro grande

	/**
	 * Dois andares: embaixo, saguão, livraria, atendimento fraterno, salão de pé-direito duplo, passe e cozinha da sopa;
	 * em cima, evangelização infantil, reunião mediúnica e estudo.
	 */
	private static void centroUrbano(Obra o) {
		PecaEspirita p = o.p;
		int frente = o.sorte(20, 3);
		o.terreno(Blocks.STONE_BRICKS);
		o.andar(1, 3, 30, 28, 0, 4, p.estilo().piso, o.parede);
		o.andar(1, 3, 30, 28, 4, 4, p.estilo().piso, o.parede);
		o.paredes(1, 3, 30, 28, 4, 4, o.claro);
		o.caixa(1, 8, 3, 30, 8, 28, Blocks.SMOOTH_STONE);
		o.paredes(1, 3, 30, 28, 8, 9, o.claro);
		// Salão x 2..17, z 10..27, de y 1 a 7.
		p.ar(2, 4, 10, 17, 4, 27);
		o.caixa(18, 1, 10, 18, 7, 27, Blocks.WHITE_CONCRETE);
		o.caixa(2, 1, 9, 18, 7, 9, Blocks.WHITE_CONCRETE);

		// ---- térreo
		o.divisa(10, 4, 10, 8, 0, 4);
		o.divisa(20, 4, 20, 8, 0, 4);
		o.divisa(21, 9, 29, 9, 0, 4);
		o.divisa(21, 10, 21, 27, 0, 4);
		o.divisa(22, 15, 29, 15, 0, 4);
		o.divisa(22, 22, 29, 22, 0, 4);
		o.portaDupla(15, 0, 3, S);
		o.portaDupla(14, 0, 9, S);
		o.porta(10, 0, 6, E);
		o.porta(20, 0, 6, W);
		o.porta(21, 0, 12, W);
		o.porta(21, 0, 19, W);
		o.porta(21, 0, 24, W);
		// Saguão.
		p.atrilComLivro(12, 1, 7, S, LivrosMetropole.centro());
		p.movel("quadro_avisos", 18, 1, 8, S);
		o.planta(11, 0, 4);
		o.planta(19, 0, 4);
		o.bancoX(16, 17, 0, 8, N);
		o.pendente(15, 0, 6);
		// Livraria.
		o.estante(2, 0, 8, 8, 2, 8);
		o.estante(2, 0, 5, 2, 2, 7);
		p.movel("estante_espirita", 9, 1, 8, S);
		o.caixa(5, 1, 6, 7, 1, 6, Blocks.STRIPPED_SPRUCE_WOOD);
		p.b(6, 2, 6, PecaEspirita.modOu("livro_1857", Blocks.FLOWER_POT.defaultBlockState(), S));
		o.pendente(5, 0, 5);
		o.vx(3, 8, 1, 3, 3);
		o.letreiro(11, 2, 6, E, "Livraria", "", "", "");
		// Atendimento fraterno: conversa reservada em dois recantos.
		o.divisa(25, 6, 25, 8, 0, 4);
		for (int x : new int[]{22, 27}) {
			p.b(x + 1, 1, 7, lajeCima(p.estilo().laje));
			o.cadeira(x, 0, 7, W);
			o.cadeira(x + 2, 0, 7, E);
			o.pendente(x + 1, 0, 6);
		}
		o.vx(22, 24, 2, 3, 3);
		o.vx(26, 28, 2, 3, 3);
		o.letreiro(19, 2, 6, W, "Atendimento", "fraterno", "ouvir e acolher", "");
		// Salão de palestras.
		o.caixa(4, 1, 25, 15, 1, 27, Blocks.SPRUCE_PLANKS);
		p.tribuna(7, 2, 25, S);
		p.b(10, 2, 26, lajeCima(p.estilo().laje));
		p.b(12, 2, 26, lajeCima(p.estilo().laje));
		p.livroNaMesa(11, 2, 26, S);
		p.movel("vaso_flores", 12, 3, 26, S);
		p.jarraAgua(10, 2, 26);
		for (int x = 10; x <= 12; x++)
			p.b(x, 2, 27, p.assento("cadeira_estudo", N));
		p.b(16, 1, 25, escada(p.estilo().banco, W));
		p.b(3, 1, 25, escada(p.estilo().banco, E));
		p.movel("mural_evangelho", 7, 4, 27, S);
		for (int z = 12; z <= 22; z += 2) {
			o.bancoX(3, 8, 0, z, S);
			o.bancoX(11, 16, 0, z, S);
		}
		o.caixa(9, 1, 10, 10, 1, 23, p.estilo().tapete);
		for (int z = 11; z <= 25; z += 4) {
			o.vz(1, z, z + 1, 2, 6);
			if (z > 11 && z < 25)
				o.caixa(1, 1, z - 1, 1, 7, z - 1, o.claro);
		}
		for (int x : new int[]{5, 13})
			for (int z : new int[]{12, 18, 24})
				o.luz(x, 8, z);
		// Passe.
		salaDePasse(o, 22, 10, 29, 14, 0);
		o.pendente(25, 0, 11);
		o.vz(30, 11, 13, 2, 3);
		o.letreiro(20, 2, 11, W, "Sala de passe", "silêncio", "e prece", "");
		// Cozinha da sopa.
		for (int z : new int[]{16, 17})
			p.b(29, 1, z, Plantas.caldeiraoCheio());
		p.b(29, 1, 18, virado(Blocks.SMOKER, W));
		p.b(29, 1, 19, virado(Blocks.SMOKER, W));
		o.b(29, 1, 20, Blocks.BARREL);
		p.movel("filtro_barro", 29, 2, 20, W);
		p.movel("caixa_doacoes", 22, 1, 16, E);
		o.mesaPosta(23, 27, 0, 19);
		o.pendente(24, 0, 17);
		o.pendente(27, 0, 20);
		o.letreiro(20, 2, 18, W, "Sopa fraterna", "sábados", "para todos", "");
		o.vz(30, 20, 21, 2, 3);
		// Corredor e escada.
		p.placa(19, 2, 27, S, true, "Evangelização,", "estudo e mesa:", "suba a escada", "à direita");
		for (int z : new int[]{12, 18, 24})
			o.pendente(19, 0, z);
		for (int f : new int[]{0, 4}) {
			o.divisa(24, 25, 24, 27, f, 4);
			o.divisa(28, 25, 28, 27, f, 4);
			o.pendente(23, f, 24);
		}
		o.escadaria(25, 24, 0, 4, 1);
		o.b(22, 1, 27, Blocks.BARREL);
		o.armario(23, 0, 27);
		o.b(29, 1, 26, Blocks.BARREL);

		// ---- andar de cima
		int f = 4;
		o.divisa(10, 4, 10, 8, f, 4);
		o.divisa(20, 4, 20, 8, f, 4);
		o.divisa(21, 9, 29, 9, f, 4);
		o.divisa(21, 10, 21, 27, f, 4);
		o.divisa(22, 15, 29, 15, f, 4);
		o.divisa(22, 22, 29, 22, f, 4);
		o.divisa(19, 9, 20, 9, f, 4);
		o.porta(19, f, 9, N);
		o.porta(10, f, 6, E);
		o.porta(20, f, 6, W);
		o.porta(21, f, 12, W);
		o.porta(21, f, 19, W);
		o.porta(21, f, 24, W);
		for (int z : new int[]{12, 18, 24})
			o.pendente(19, f, z);
		// Evangelização: sala dos pequenos e sala dos maiores.
		o.caixa(3, f + 1, 5, 8, f + 1, 7, Blocks.YELLOW_CARPET);
		for (int x : new int[]{4, 6, 8})
			o.b(x, f + 1, 6, Blocks.LIME_WOOL);
		o.caixa(3, f + 2, 9, 8, f + 3, 9, Blocks.GREEN_TERRACOTTA);
		o.b(2, f + 1, 8, Blocks.BOOKSHELF);
		o.b(2, f + 1, 7, Blocks.BOOKSHELF);
		o.pendente(6, f, 5);
		o.vx(3, 8, f + 2, f + 3, 3);
		o.letreiro(11, f + 2, 5, E, "Evangelização", "infantil", "", "");
		for (int x : new int[]{12, 14, 16})
			p.b(x, f + 1, 6, lajeCima(p.estilo().laje));
		for (int x : new int[]{12, 14, 16})
			o.cadeira(x, f, 5, S);
		o.caixa(12, f + 2, 9, 17, f + 3, 9, Blocks.GREEN_TERRACOTTA);
		p.movel("globo_estudo", 12, f + 2, 6, S);
		o.pendente(15, f, 6);
		o.vx(12, 14, f + 2, f + 3, 3);
		o.vx(17, 19, f + 2, f + 3, 3);
		// Juventude.
		o.mesaPosta(23, 27, f, 6);
		o.estante(29, f, 5, 29, 2, 8);
		o.pendente(25, f, 5);
		o.vx(22, 24, f + 2, f + 3, 3);
		o.vx(26, 28, f + 2, f + 3, 3);
		o.letreiro(19, f + 2, 5, W, "Juventude", "roda de conversa", "", "");
		// Reunião mediúnica: mesa simples, cadeiras, água e o livro.
		p.mesaMediunica(24, f + 1, 12, 27, 12);
		o.cadeirasX(24, 27, f, 11, S);
		o.cadeirasX(24, 27, f, 13, N);
		p.jarraAgua(29, f + 1, 14);
		p.atrilComLivro(29, f + 1, 10, W, LivrosMetropole.reuniao());
		o.pendente(25, f, 12);
		o.vz(30, 12, 12, f + 2, f + 3);
		o.letreiro(20, f + 2, 11, W, "Reunião", "mediúnica", "sala reservada", "");
		// Estudo.
		o.mesa(24, f, 18, 27, 19);
		o.cadeirasX(24, 27, f, 17, S);
		o.cadeirasX(24, 27, f, 20, N);
		o.estante(29, f, 16, 29, 3, 20);
		o.pendente(24, f, 21);
		o.pendente(26, f, 18);
		o.letreiro(20, f + 2, 18, W, "Estudo da", "Doutrina", "Espírita", "");

		// ---- fachada
		switch (frente) {
			case 0 -> { // empena clara com moldura e marquise
				o.caixa(12, 1, 2, 12, 9, 2, o.detalhe);
				o.caixa(19, 1, 2, 19, 9, 2, o.detalhe);
				o.caixa(12, 10, 2, 19, 10, 3, o.detalhe);
				o.caixa(12, 9, 3, 19, 10, 3, o.claro);
				o.caixa(13, 4, 1, 18, 4, 2, o.claro);
			}
			case 1 -> { // varanda de pilares ao longo da frente
				o.caixa(1, 4, 1, 30, 4, 2, o.claro);
				for (int x = 1; x <= 30; x += x == 13 ? 5 : 4)
					o.caixa(x, 1, 1, x, 3, 1, o.claro);
				o.gradeX(1, 30, 5, 1, p.estilo().cerca);
			}
			default -> { // brises de madeira em cima
				o.caixa(1, 4, 1, 30, 4, 2, o.claro);
				for (int x = 2; x <= 29; x += 2)
					if (x < 11 || x > 20)
						o.caixa(x, 5, 2, x, 8, 2, Blocks.STRIPPED_OAK_WOOD);
				o.caixa(14, 5, 2, 17, 8, 2, o.detalhe);
			}
		}
		p.lanterna(15, 3, 2, true);
		o.letreiro(14, 2, 2, S, "Centro Espírita", PlantasMetropolePublicas.cidade(o), "Palestra, estudo", "e passe grátis");
		o.letreiro(17, 2, 2, S, "Todos são", "bem-vindos,", "de qualquer", "crença");
		o.canteiro(2, 1, 11, 1, false);
		o.canteiro(20, 1, 29, 1, false);
		if (frente == 1)
			for (int x = 1; x <= 30; x += x == 13 ? 5 : 4)
				o.caixa(x, 0, 1, x, 1, 1, o.claro);
		o.poste(12, 0);
		o.poste(19, 0);
		o.canteiro(2, 30, 29, 30, true);
		o.solar(4, 14, 9, 14);
		o.solar(4, 14, 9, 18);
		o.caixaDagua(23, 9, 18);

		p.npc("orador", 8, 2, 26, 3);
		p.npc("dirigente", 13, 1, 6, 4);
		p.npc("passista", 28, 1, 12, 3);
		p.npc("evangelizadora", 7, 5, 8, 3);
		p.npc("medium_trabalhador", 23, 5, 11, 3);
		o.pessoa("voluntaria", "Voluntária", 28, 1, 19);
		o.pessoa("visitante", "Visitante", 9, 1, 11);
	}

	// ================================================================== federação

	private static void federacao(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.GRASS_BLOCK);
		o.caixa(0, 0, 0, 47, 0, 5, Blocks.SMOOTH_STONE);
		// Sede: x 3..44, z 6..20, dois andares de 6 e um ático recuado.
		for (int f : new int[]{0, 6}) {
			o.andar(3, 6, 44, 20, f, 6, f == 0 ? Blocks.POLISHED_DIORITE : p.estilo().piso, o.parede);
			o.divisa(17, 7, 17, 19, f, 6);
			o.divisa(30, 7, 30, 19, f, 6);
			o.divisa(22, 16, 22, 19, f, 6);
			o.divisa(26, 16, 26, 19, f, 6);
			o.portaDuplaLateral(17, f, 11, E);
			o.portaDuplaLateral(30, f, 11, W);
			for (int x : new int[]{5, 9, 13, 32, 36, 40})
				o.vx(x, x + 2, f + 2, f + 4, 6);
			for (int x : new int[]{5, 9, 13, 32, 36, 40})
				o.vx(x, x + 2, f + 3, f + 4, 20);
			for (int x : new int[]{3, 44})
				for (int z : new int[]{9, 12, 15})
					o.vz(x, z, z + 1, f + 2, f + 4);
		}
		o.caixa(3, 12, 6, 44, 12, 20, Blocks.SMOOTH_STONE);
		for (int t : new int[]{6, 12}) { // luzes só depois das duas lajes
			for (int x : new int[]{6, 11, 15, 20, 24, 28, 33, 38, 42})
				for (int z : new int[]{9, 14})
					o.luz(x, t, z);
			for (int x : new int[]{6, 11, 15, 20, 28, 33, 38, 42})
				o.luz(x, t, 18);
		}
		o.paredes(3, 6, 44, 20, 6, 6, o.claro);
		o.paredes(3, 6, 44, 20, 12, 13, o.claro);
		o.escadaria(23, 15, 0, 6, 1);
		// Pórtico de colunas esguias, em arcada, na altura toda.
		o.caixa(3, 12, 3, 44, 12, 5, o.claro);
		o.caixa(3, 13, 3, 44, 13, 3, o.claro);
		o.caixa(3, 6, 5, 44, 6, 5, o.claro);
		for (int x = 3; x <= 44; x += x == 19 ? 9 : 4) {
			o.caixa(x, 1, 3, x, 11, 3, o.claro);
			if (x + 4 <= 44 && x != 19) {
				p.b(x + 1, 11, 3, PecaEspirita.escadaInvertida(Blocks.SMOOTH_QUARTZ_STAIRS, W));
				p.b(x + 3, 11, 3, PecaEspirita.escadaInvertida(Blocks.SMOOTH_QUARTZ_STAIRS, E));
			}
		}
		o.caixa(20, 14, 3, 27, 15, 3, o.detalhe);
		o.caixa(19, 1, 6, 28, 4, 6, o.vidro);
		o.caixa(22, 1, 6, 25, 4, 6, o.claro);
		o.portaDupla(23, 0, 6, S);
		o.caixa(19, 7, 6, 28, 10, 6, o.vidro);
		o.letreiro(22, 2, 5, S, "Federação", "Espírita", "Estadual", "(casa fictícia)");
		o.letreiro(25, 2, 5, S, "Museu, estudo,", "livraria e", "auditório:", "entrada livre");
		for (int x : new int[]{18, 29})
			p.lanterna(x, 5, 5, true);

		// Saguão.
		o.caixa(23, 1, 7, 24, 1, 14, p.estilo().tapete);
		p.atrilComLivro(21, 1, 9, S, LivrosMetropole.federacao());
		o.caixa(27, 1, 9, 27, 1, 11, Blocks.STRIPPED_DARK_OAK_WOOD);
		o.cadeirasZ(28, 0, 9, 11, E);
		p.movel("quadro_avisos", 18, 1, 8, E);
		o.planta(18, 0, 7);
		o.planta(29, 0, 7);
		o.bancoX(18, 21, 0, 15, N);
		o.portaDupla(19, 0, 20, N);
		o.portaDupla(28, 0, 20, N);
		// Museu do livro espírita: painéis em ordem, com a data, o fato e a fonte.
		String[][] painel = {{"18/4/1857", "O Livro dos", "Espíritos, Paris", "(Sausse, 1910)"}, {"1º/1/1858", "Revista", "Espírita, nº 1", "(Paris)"},
				{"1º/4/1858", "Sociedade de", "Estudos, Paris", "(Sausse, 1910)"}, {"9/10/1861", "Livros queimados", "em Barcelona", "(Revue, 1861)"},
				{"1861 a 1868", "saem as outras", "quatro obras", "básicas"}, {"21/1/1883", "Reformador,", "Rio de Janeiro", "(FEB, histórico)"}, {"Janeiro de 1884", "fundação da FEB", "no Rio", "(FEB, histórico)"},
				{"1932", "Parnaso de", "Além-Túmulo", "(Lewgoy, 2001)"}, {"5/10/1949", "Pacto Áureo:", "união dos", "espíritas (FEB)"}};
		int[][] onde = {{7, 1}, {11, 1}, {15, 1}, {15, 2}, {11, 2}, {7, 2}, {7, 3}, {11, 3}, {15, 3}};
		for (int k = 0; k < painel.length; k++) {
			int x = onde[k][0], fila = onde[k][1], z = fila == 1 ? 10 : fila == 2 ? 14 : 18;
			o.caixa(x - 1, 1, z, x, 3, z, Blocks.DARK_OAK_PLANKS);
			o.letreiro(x, 2, z - 1, S, painel[k]);
			// Vitrine ao lado de cada painel, com um livro.
			o.b(x - 1, 1, z - 1, Blocks.SMOOTH_QUARTZ);
			p.b(x - 1, 2, z - 1, PecaEspirita.modOu("livro_1857", Blocks.FLOWER_POT.defaultBlockState(), S));
		}
		p.atrilComLivro(16, 1, 8, W, LivrosMetropole.museu());
		p.movel("maquina_escrever", 4, 2, 9, E);
		o.b(4, 1, 9, Blocks.SMOOTH_QUARTZ);
		o.b(4, 1, 12, Blocks.SMOOTH_QUARTZ);
		p.movel("globo_estudo", 4, 2, 12, E);
		o.letreiro(18, 3, 10, E, "Museu do", "Livro Espírita", "", "");
		// Livraria e café.
		o.estante(31, 0, 19, 43, 3, 19);
		for (int z : new int[]{13, 16})
			o.estante(32, 0, z, 36, 2, z);
		p.movel("estante_espirita", 38, 1, 16, S);
		o.b(38, 2, 16, Blocks.BOOKSHELF);
		o.caixa(43, 1, 8, 43, 1, 11, Blocks.SMOOTH_QUARTZ);
		p.b(43, 1, 12, virado(Blocks.SMOKER, W));
		for (int x : new int[]{33, 37, 40})
			o.mesaPosta(x, x, 0, 9);
		o.letreiro(29, 3, 10, W, "Livraria", "e café", "", "");

		// ---- andar de cima
		int f = 6;
		// Biblioteca a oeste.
		o.estante(4, f, 19, 16, 3, 19);
		for (int z : new int[]{10, 16})
			o.estante(5, f, z, 9, 3, z);
		for (int z : new int[]{10, 16})
			o.mesaPosta(12, 15, f, z);
		o.mesaPosta(6, 9, f, 13);
		p.movel("luminaria_mesa", 12, f + 2, 10, S);
		p.movel("luminaria_mesa", 12, f + 2, 16, S);
		p.movel("estante_espirita", 4, f + 1, 7, E);
		o.letreiro(18, f + 3, 10, E, "Biblioteca", "e arquivo", "", "");
		// Estudo sistematizado a leste: três salas ligadas por um corredor.
		o.divisa(31, 13, 43, 13, f, 6);
		o.divisa(37, 14, 37, 19, f, 6);
		o.divisa(36, 7, 36, 10, f, 6);
		o.divisa(31, 10, 43, 10, f, 6);
		o.p.ar(30, f + 1, 11, 30, f + 2, 12);
		o.portaDuplaLateral(30, f, 11, W);
		o.porta(33, f, 10, S);
		o.porta(40, f, 10, S);
		o.porta(33, f, 13, N);
		o.porta(40, f, 13, N);
		String[] cursos = {"Estudo I", "Estudo II", "Estudo III", "Evangelização"};
		int[][] sala = {{31, 35, 7, 9}, {37, 43, 7, 9}, {31, 36, 14, 19}, {38, 43, 14, 19}};
		for (int k = 0; k < 4; k++) {
			int xa = sala[k][0], xb = sala[k][1], za = sala[k][2], zb = sala[k][3];
			o.letreiro(k % 2 == 0 ? 34 : 41, f + 2, k < 2 ? 11 : 12, k < 2 ? N : S, cursos[k], k == 3 ? "formação" : "sistematizado", k == 3 ? "de educadores" : "da Doutrina", "");
			if (k < 2) {
				o.mesa(xa + 1, f, 8, xb - 1, 8);
				p.b(k == 0 ? 33 : 40, f + 1, 8, Blocks.AIR.defaultBlockState());
				o.cadeirasX(xa + 1, xb - 1, f, 7, S);
			} else {
				for (int z : new int[]{16, 18}) {
					o.mesa(xa + 1, f, z, xb - 1, z);
					o.cadeirasX(xa + 1, xb - 1, f, z + 1, N);
				}
				o.caixa(xb == 36 ? 35 : 42, f + 2, za - 1, xb == 36 ? 36 : 43, f + 3, za - 1, Blocks.GREEN_TERRACOTTA);
			}
		}
		for (int x : new int[]{33, 40}) {
			o.luz(x, f + 6, 8);
			o.luz(x, f + 6, 11);
			o.luz(x, f + 6, 16);
		}
		// Secretaria e apoio aos centros, no meio.
		o.computador(20, f, 9, S);
		o.computador(27, f, 9, S);
		o.mesa(23, f, 9, 24, 10);
		o.cadeirasX(23, 24, f, 8, S);
		o.cadeirasX(23, 24, f, 11, N);
		o.planta(18, f, 7);
		o.planta(29, f, 7);
		o.estante(18, f, 19, 21, 3, 19);
		o.estante(27, f, 19, 29, 3, 19);
		p.placa(21, f + 3, 18, S, true, "Apoio aos", "centros", "do estado", "");
		// Ático com placas solares e caixa d'água.
		o.solar(6, 14, 13, 10);
		o.solar(33, 41, 13, 10);
		o.solar(6, 14, 13, 15);
		o.caixaDagua(34, 13, 15);

		auditorioFederacao(o);
		jardimFederacao(o);

		p.npc("dirigente", 28, 1, 13, 4);
		p.npc("orador", 20, 2, 41, 3);
		p.npc("evangelizadora", 40, 7, 15, 3);
		p.npc("medium_trabalhador", 11, 7, 12, 4);
		o.pessoa("bibliotecaria", "Bibliotecária", 5, 7, 8);
		o.pessoa("comerciante", "Livreira", 42, 1, 10);
		o.pessoa("visitante", "Visitante", 9, 1, 12);
	}

	/** Auditório atrás da sede (x 10..37, z 21..45), cobertura abobadada baixa. */
	private static void auditorioFederacao(Obra o) {
		PecaEspirita p = o.p;
		o.caixa(10, 0, 21, 37, 0, 45, Blocks.SPRUCE_PLANKS);
		o.paredes(10, 21, 37, 45, 1, 8, o.parede);
		p.ar(18, 1, 21, 21, 4, 21);
		p.ar(27, 1, 21, 30, 4, 21);
		int[] arco = {9, 10, 11, 12, 12, 13, 13};
		for (int x = 10; x <= 37; x++) {
			int d = Math.min(x - 10, 37 - x), y = arco[Math.min(d / 2, 6)];
			o.caixa(x, y, 21, x, y, 45, d % 4 == 0 ? o.claro : o.detalhe);
			for (int z : new int[]{21, 45})
				o.caixa(x, 9, z, x, y, z, o.parede);
		}
		for (int z = 25; z <= 41; z += 4)
			for (int x : new int[]{10, 37}) {
				o.vz(x, z, z + 1, 2, 7);
				o.caixa(x == 10 ? 9 : 38, 1, z - 1, x == 10 ? 9 : 38, 9, z - 1, o.claro);
			}
		// Palco com tribuna e mesa; plateia em dois blocos.
		o.caixa(13, 1, 40, 34, 1, 44, Blocks.DARK_OAK_PLANKS);
		p.b(12, 1, 41, escada(p.estilo().banco, E));
		p.b(35, 1, 41, escada(p.estilo().banco, W));
		p.tribuna(19, 2, 41, S);
		o.p.caixa(24, 2, 42, 29, 2, 42, lajeCima(p.estilo().laje));
		for (int x = 24; x <= 29; x++)
			p.b(x, 2, 43, p.assento("cadeira_estudo", N));
		p.movel("vaso_flores", 24, 3, 42, S);
		p.movel("vaso_flores", 29, 3, 42, S);
		p.movel("jarra_agua", 26, 3, 42, S);
		p.movel("mural_evangelho", 19, 4, 44, S);
		o.caixa(23, 4, 44, 30, 7, 44, Blocks.WHITE_CONCRETE); // tela
		for (int z = 24; z <= 38; z += 2) {
			o.bancoX(13, 21, 0, z, S);
			o.bancoX(26, 34, 0, z, S);
		}
		o.caixa(23, 1, 22, 24, 1, 39, p.estilo().tapete);
		o.balizas(23, 38); // luz embutida sob o tapete, diante do palco
		for (int x : new int[]{16, 23, 31})
			for (int z = 24; z <= 43; z += 6)
				o.luz(x, arco[Math.min(Math.min(x - 10, 37 - x) / 2, 6)], z);
		for (int x : new int[]{12, 35})
			for (int z : new int[]{23, 33, 43})
				p.lanterna(x, 1, z, false);
		o.porta(10, 0, 23, W);
		o.porta(37, 0, 23, E);
	}

	private static void jardimFederacao(Obra o) {
		PecaEspirita p = o.p;
		Block lilas = PecaEspirita.blocoMod("folhas_lilases").orElse(Blocks.CHERRY_LEAVES), laranja = PecaEspirita.blocoMod("folhas_alaranjadas").orElse(Blocks.FLOWERING_AZALEA_LEAVES);
		for (int x0 : new int[]{0, 42}) {
			o.caixa(x0 + 2, 0, 22, x0 + 3, 0, 46, Blocks.SMOOTH_STONE);
			o.caixa(x0 == 0 ? 4 : 38, 0, 23, x0 == 0 ? 9 : 43, 0, 23, Blocks.SMOOTH_STONE);
			o.bancoZ(x0 + 1, 0, 27, 29, W);
			o.bancoZ(x0 + 1, 0, 38, 40, W);
			for (int z : new int[]{24, 35, 45})
				o.poste(x0 + 1, z);
			o.canteiro(x0 + 4, 25, x0 + 4, 32, false);
			o.canteiro(x0 + 4, 38, x0 + 4, 44, false);
		}
		o.caixa(1, 0, 46, 46, 0, 46, Blocks.SMOOTH_STONE);
		o.arvore(6, 35, Blocks.OAK_LOG, lilas);
		o.arvore(41, 35, Blocks.OAK_LOG, laranja);
		o.caixa(0, 0, 6, 1, 0, 21, Blocks.SMOOTH_STONE);
		o.caixa(46, 0, 6, 47, 0, 21, Blocks.SMOOTH_STONE);
		o.canteiro(4, 1, 15, 1, false);
		o.canteiro(32, 1, 43, 1, false);
		o.palmeira(6, 2, 7);
		o.palmeira(41, 2, 7);
		for (int x : new int[]{17, 30, 2, 45})
			o.poste(x, 1);
		p.placa(4, 1, 24, S, false, "Jardim", "Sente, respire,", "converse", "sem pressa");
	}

	// ================================================================== livraria espírita

	private static void livraria(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.SMOOTH_STONE);
		o.andar(1, 2, 14, 13, 0, 4, p.estilo().piso, o.parede);
		o.andar(1, 2, 14, 13, 4, 4, p.estilo().piso, o.parede);
		o.paredes(1, 2, 14, 13, 4, 4, o.claro);
		o.caixa(1, 8, 2, 14, 8, 13, Blocks.SMOOTH_STONE);
		o.paredes(1, 2, 14, 13, 8, 9, o.claro);
		// Vitrine larga, porta recuada na cor da casa e varanda de leitura em cima.
		o.caixa(2, 1, 2, 5, 3, 2, o.vidro);
		o.caixa(10, 1, 2, 13, 3, 2, o.vidro);
		o.caixa(6, 1, 2, 9, 3, 2, Blocks.STRIPPED_SPRUCE_WOOD);
		o.portaDupla(7, 0, 2, S);
		o.letreiro(6, 2, 1, S, "Livraria", "Espírita", "Livros novos", "e usados");
		o.letreiro(9, 2, 1, S, "Leia aqui", "sem compromisso", "", "");
		o.caixa(1, 4, 0, 14, 4, 1, o.claro);
		o.gradeX(1, 14, 5, 0, p.estilo().cerca);
		p.b(1, 5, 1, conectado(p.estilo().cerca, false));
		p.b(14, 5, 1, conectado(p.estilo().cerca, false));
		o.vx(2, 6, 5, 7, 2);
		o.vx(9, 13, 5, 7, 2);
		o.portaDupla(7, 4, 2, S);
		if (o.sorte(20, 2) == 0) { // empena com livros abertos em relevo
			o.caixa(4, 10, 2, 11, 11, 2, o.detalhe);
			o.caixa(5, 11, 2, 6, 11, 2, Blocks.WHITE_CONCRETE);
			o.caixa(9, 11, 2, 10, 11, 2, Blocks.WHITE_CONCRETE);
			o.caixa(7, 10, 2, 8, 10, 2, Blocks.WHITE_CONCRETE);
		} else
			o.caixa(1, 10, 2, 14, 10, 2, o.detalhe);
		// Loja: estantes altas nas paredes, mesa das obras básicas e balcão.
		o.estante(2, 0, 4, 2, 3, 12);
		o.estante(4, 0, 12, 8, 3, 12);
		for (int z : new int[]{6, 9})
			o.estante(5, 0, z, 8, 2, z);
		p.movel("estante_espirita", 3, 1, 12, S);
		p.atrilComLivro(6, 1, 4, S, LivrosMetropole.livraria());
		o.caixa(12, 1, 4, 12, 1, 6, Blocks.STRIPPED_SPRUCE_WOOD);
		o.cadeira(13, 0, 5, E);
		p.movel("livro", 12, 2, 4, W);
		o.pendente(4, 0, 4);
		o.pendente(9, 0, 7);
		o.pendente(4, 0, 8);
		// Escada no canto direito do fundo.
		for (int f : new int[]{0, 4})
			o.divisa(10, 10, 10, 12, f, 4);
		o.escadaria(11, 9, 0, 4, 1);
		o.pendente(12, 0, 8);
		// Em cima: leitura, café e lançamentos.
		o.estante(2, 4, 4, 2, 3, 12);
		o.estante(4, 4, 12, 9, 3, 12);
		o.caixa(5, 5, 7, 8, 5, 10, p.estilo().tapete);
		for (int z : new int[]{7, 9}) {
			p.b(4, 5, z, escada(o.sofa(1), W));
			p.b(9, 5, z, escada(o.sofa(1), E));
		}
		o.mesaPosta(4, 5, 4, 4);
		p.jarraAgua(13, 5, 4);
		o.b(13, 5, 5, Blocks.BARREL);
		p.movel("filtro_barro", 13, 6, 5, W);
		o.pendente(6, 4, 8);
		o.pendente(11, 4, 5);
		o.pendente(4, 4, 11);
		for (int z : new int[]{5, 8})
			o.vz(14, z, z + 1, 6, 7);
		o.canteiro(2, 15, 13, 15, true);
		o.solar(3, 7, 9, 6);
		o.caixaDagua(10, 9, 9);

		o.pessoa("comerciante", "Livreiro", 11, 1, 5);
		o.pessoa("visitante", "Leitora", 7, 5, 8);
	}

	// ================================================================== casa da sopa

	private static void casaDaSopa(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.STONE_BRICKS);
		o.andar(1, 4, 14, 14, 0, 5, Blocks.TERRACOTTA, o.parede);
		for (int x : new int[]{1, 14})
			for (int z : new int[]{4, 14})
				o.caixa(x, 1, z, x, 4, z, o.claro);
		o.caixa(1, 1, 3, 1, 1, 3, Blocks.AIR);
		// Refeitório à frente, cozinha atrás de um balcão de servir.
		o.divisa(2, 10, 13, 10, 0, 5);
		p.ar(3, 2, 10, 8, 3, 10);
		o.caixa(3, 1, 10, 8, 1, 10, Blocks.SMOOTH_QUARTZ);
		o.porta(12, 0, 10, S);
		o.portaDupla(7, 0, 4, S);
		o.vx(3, 5, 2, 3, 4);
		o.vx(10, 12, 2, 3, 4);
		o.vz(1, 6, 8, 2, 3);
		o.vz(14, 6, 8, 2, 3);
		o.vx(4, 6, 3, 3, 14);
		o.vx(9, 11, 3, 3, 14);
		o.mesaPosta(2, 5, 0, 7);
		o.mesaPosta(10, 13, 0, 7);
		// Fogões, panelões, pia, mantimentos e filtro.
		for (int x : new int[]{3, 6}) {
			p.b(x, 1, 13, virado(Blocks.SMOKER, S));
			p.b(x + 1, 1, 13, Plantas.caldeiraoCheio());
		}
		o.b(5, 1, 13, Blocks.SMOOTH_QUARTZ);
		o.b(9, 1, 13, Blocks.BARREL);
		o.b(10, 1, 13, Blocks.BARREL);
		o.b(10, 2, 13, Blocks.HAY_BLOCK);
		o.b(2, 1, 13, Blocks.BARREL);
		p.movel("filtro_barro", 2, 2, 13, E);
		p.movel("caixa_doacoes", 13, 1, 5, W);
		p.atrilComLivro(2, 1, 5, E, LivrosMetropole.sopa());
		p.movel("vaso_flores", 3, 2, 7, S);
		p.movel("vaso_flores", 12, 2, 7, S);
		p.lanterna(4, 4, 7, true);
		p.lanterna(11, 4, 7, true);
		p.lanterna(8, 4, 8, true);
		p.lanterna(5, 4, 12, true);
		p.lanterna(11, 4, 12, true);
		o.letreiro(12, 3, 9, S, "Cozinha", "lave as mãos", "", "");
		p.movel("mural_evangelho", 10, 3, 9, S);
		// Telhado de barro de duas águas e alpendre para a fila.
		PlantasLocais.telhadoBaixo(p, 1, 4, 14, 14, 4, Blocks.BRICK_SLAB);
		for (int x : new int[]{2, 13})
			o.caixa(x, 1, 1, x, 3, 1, p.estilo().cerca);
		o.p.caixa(1, 4, 0, 14, 4, 2, lajeBrick());
		p.lanterna(4, 3, 2, true);
		p.lanterna(11, 3, 2, true);
		o.bancoX(3, 5, 0, 2, N);
		o.bancoX(10, 12, 0, 2, N);
		o.letreiro(6, 2, 3, S, "Casa da Sopa", "Refeição grátis", "para quem", "chegar");
		o.letreiro(9, 2, 3, S, "Doe alimentos", "ou uma hora", "do seu dia", "");
		o.canteiro(0, 5, 0, 13, false);
		o.canteiro(15, 5, 15, 13, false);

		o.pessoa("voluntaria", "Cozinheira", 5, 1, 12);
		o.pessoa("voluntaria", "Voluntário", 11, 1, 12);
		o.pessoa("visitante", "Visitante", 8, 1, 6);
	}

	private static BlockState lajeBrick() {
		return Blocks.BRICK_SLAB.defaultBlockState();
	}

	// ================================================================== lar de idosos

	/** Térreo em U: quartos nas duas alas, convivência na frente e jardim com caminho plano no meio. */
	private static void larDeIdosos(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.GRASS_BLOCK);
		o.caixa(0, 0, 0, 31, 0, 3, Blocks.SMOOTH_STONE);
		o.andar(1, 4, 30, 12, 0, 5, p.estilo().piso, o.parede);
		o.andar(1, 12, 9, 30, 0, 5, p.estilo().piso, o.parede);
		o.andar(22, 12, 30, 30, 0, 5, p.estilo().piso, o.parede);
		p.ar(2, 1, 12, 8, 4, 12);
		p.ar(23, 1, 12, 29, 4, 12);
		// Alpendre em volta do jardim.
		o.caixa(10, 0, 13, 11, 0, 30, Blocks.TERRACOTTA);
		o.caixa(20, 0, 13, 21, 0, 30, Blocks.TERRACOTTA);
		o.caixa(12, 0, 13, 19, 0, 14, Blocks.TERRACOTTA);

		// ---- frente: recepção, convivência, refeitório e cozinha
		o.divisa(11, 5, 11, 11, 0, 5);
		o.divisa(20, 5, 20, 11, 0, 5);
		o.portaDupla(15, 0, 4, S);
		o.portaDupla(15, 0, 12, N);
		o.portaDuplaLateral(11, 0, 8, E);
		o.portaDuplaLateral(20, 0, 8, W);
		o.vx(12, 13, 2, 3, 4);
		o.vx(18, 19, 2, 3, 4);
		o.vx(3, 8, 2, 3, 4);
		o.vx(23, 28, 2, 3, 4);
		o.caixa(18, 1, 7, 18, 1, 9, Blocks.STRIPPED_SPRUCE_WOOD);
		o.cadeira(19, 0, 7, E);
		p.atrilComLivro(13, 1, 10, S, LivrosMetropole.idosos());
		o.planta(12, 0, 5);
		o.planta(19, 0, 5);
		o.planta(12, 0, 11);
		// Convivência: poltronas, leitura, jogo e rádio.
		for (int z : new int[]{6, 7, 9, 10})
			p.b(2, 1, z, escada(o.sofa(0), W));
		o.caixa(3, 1, 6, 5, 1, 10, o.tapete(0));
		o.tv(6, 0, 5);
		p.b(8, 1, 10, lajeCima(p.estilo().laje));
		o.b(8, 2, 10, Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
		o.cadeira(7, 0, 10, W);
		o.cadeira(9, 0, 10, E);
		o.estante(9, 0, 5, 10, 2, 5);
		o.b(2, 1, 11, Blocks.JUKEBOX);
		// Refeitório.
		o.mesaPosta(23, 26, 0, 7);
		o.mesaPosta(23, 26, 0, 10);
		p.b(29, 1, 5, virado(Blocks.SMOKER, W));
		p.b(29, 1, 6, Plantas.caldeiraoCheio());
		o.b(29, 1, 7, Blocks.BARREL);
		p.movel("filtro_barro", 29, 2, 7, W);
		o.b(29, 1, 8, Blocks.SMOOTH_QUARTZ);
		// ---- alas: três quartos de dois leitos de cada lado, com porta para o alpendre
		int[][] vao = {{14, 18}, {20, 24}, {26, 29}};
		for (int lado = 0; lado < 2; lado++) {
			int xa = lado == 0 ? 2 : 23, xb = xa + 6, xp = lado == 0 ? 9 : 22, xj = lado == 0 ? 1 : 30, xc = lado == 0 ? 2 : 28;
			for (int z : new int[]{13, 19, 25})
				o.divisa(xa, z, xb, z, 0, 5);
			for (int k = 0; k < 3; k++) {
				int za = vao[k][0], zb = vao[k][1];
				o.porta(xp, 0, za + 1, lado == 0 ? E : W);
				o.vz(xj, za + 1, za + 2, 2, 3);
				boolean enfermaria = lado == 1 && k == 0, oficina = lado == 0 && k == 2;
				if (enfermaria) {
					o.leitos(26, 28, 0, 17, N, Blocks.WHITE_BED);
					o.computador(25, 0, 15, S);
					p.b(29, 1, 14, Plantas.caldeiraoCheio());
					o.armario(29, 0, 15);
					o.letreiro(21, 2, 16, W, "Enfermagem", "", "", "");
				} else if (oficina) {
					o.mesaPosta(4, 6, 0, 28);
					o.b(2, 1, 26, Blocks.LOOM);
					o.b(3, 1, 26, Blocks.WHITE_WOOL);
					o.letreiro(10, 2, 28, E, "Oficina de", "crochê e pintura", "", "");
				} else {
					p.cama(xc, 1, zb - 1, o.cama(k + lado * 3), N);
					p.cama(xc + (lado == 0 ? 3 : -2), 1, zb - 1, o.cama(k + lado * 3), N);
					o.b(xc + (lado == 0 ? 1 : -1), 1, zb, Blocks.STRIPPED_SPRUCE_WOOD);
					p.movel("luminaria_mesa", xc + (lado == 0 ? 1 : -1), 2, zb, S);
					o.armario(lado == 0 ? 2 : 29, 0, za);
					p.b(lado == 0 ? 7 : 24, 1, zb, escada(o.sofa(k), N));
				}
				p.lanterna(lado == 0 ? 6 : 25, 4, za + 2, true);
			}
		}
		p.lanterna(5, 4, 8, true);
		p.lanterna(9, 4, 8, true);
		p.lanterna(15, 4, 8, true);
		p.lanterna(23, 4, 8, true);
		p.lanterna(27, 4, 9, true);
		// Telhados: laje com telha nas três alas; alpendre de madeira.
		telhas(o, 1, 4, 30, 12, true);
		telhas(o, 1, 13, 9, 30, false);
		telhas(o, 22, 13, 30, 30, false);
		for (int z = 14; z <= 30; z += 4)
			for (int x : new int[]{11, 20})
				o.caixa(x, 1, z, x, 3, z, p.estilo().cerca);
		for (int x : new int[]{10, 20})
			o.p.caixa(x, 4, 13, x + 1, 4, 30, p.estilo().laje.defaultBlockState());
		o.p.caixa(12, 4, 13, 19, 4, 14, p.estilo().laje.defaultBlockState());
		for (int z : new int[]{16, 22, 28}) {
			p.lanterna(10, 3, z, true);
			p.lanterna(21, 3, z, true);
		}
		p.lanterna(13, 3, 14, true);
		p.lanterna(18, 3, 14, true);
		// Jardim do meio: caminho em volta de um canteiro alto (dá para cuidar sentado), árvore e bancos.
		o.caixa(12, 0, 15, 19, 0, 16, Blocks.SMOOTH_STONE);
		o.caixa(15, 0, 15, 16, 0, 30, Blocks.SMOOTH_STONE);
		o.caixa(12, 0, 22, 19, 0, 23, Blocks.SMOOTH_STONE);
		for (int x0 : new int[]{12, 18}) {
			o.caixa(x0, 1, 18, x0 + 1, 1, 20, Blocks.MUD_BRICKS);
			for (int z = 18; z <= 20; z++)
				for (int x = x0; x <= x0 + 1; x++)
					p.b(x, 2, z, z % 2 == 0 ? Blocks.POTTED_FERN : Blocks.POTTED_OXEYE_DAISY);
		}
		o.arvore(13, 27, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
		o.canteiro(18, 25, 19, 29, false);
		o.bancoX(17, 18, 0, 24, N);
		o.poste(17, 30);
		// Frente: rampa plana, bancos ao sol e jardim.
		o.canteiro(2, 1, 12, 2, false);
		o.canteiro(19, 1, 29, 2, false);
		o.palmeira(4, 2, 6);
		o.palmeira(27, 2, 6);
		o.poste(13, 1);
		o.poste(18, 1);
		o.letreiro(14, 2, 3, S, "Lar de Idosos", "Visitas todos", "os dias", "Entre!");
		o.letreiro(17, 2, 3, S, "Uma visita vale", "mais que um", "presente", "");

		o.pessoa("agente_saude", "Cuidadora", 27, 1, 15);
		o.pessoa("morador", "Moradora", 4, 1, 8);
		o.pessoa("morador", "Morador", 16, 1, 19);
		o.pessoa("voluntaria", "Voluntária", 28, 1, 10);
	}

	/** Telhado de barro de duas águas sobre laje, dentro do lote (sem beiral nos lados que encostam na divisa). */
	private static void telhas(Obra o, int x0, int z0, int x1, int z1, boolean cumeeiraX) {
		BlockState cheio = Blocks.BRICKS.defaultBlockState(), meia = Blocks.BRICK_SLAB.defaultBlockState();
		o.caixa(x0, 5, z0, x1, 5, z1, o.claro);
		int largura = cumeeiraX ? z1 - z0 : x1 - x0;
		for (int k = 0; 2 * k <= largura; k++) {
			int y = 6 + k / 2;
			BlockState s = k % 2 == 0 ? meia : cheio;
			if (cumeeiraX) {
				o.p.caixa(x0, 6, z0 + k, x1, y, z0 + k, cheio);
				o.p.caixa(x0, 6, z1 - k, x1, y, z1 - k, cheio);
				o.p.caixa(x0, y, z0 + k, x1, y, z0 + k, s);
				o.p.caixa(x0, y, z1 - k, x1, y, z1 - k, s);
			} else {
				o.p.caixa(x0 + k, 6, z0, x0 + k, y, z1, cheio);
				o.p.caixa(x1 - k, 6, z0, x1 - k, y, z1, cheio);
				o.p.caixa(x0 + k, y, z0, x0 + k, y, z1, s);
				o.p.caixa(x1 - k, y, z0, x1 - k, y, z1, s);
			}
		}
	}

	// ================================================================== creche

	private static void creche(Obra o) {
		PecaEspirita p = o.p;
		Block[] cores = {Blocks.YELLOW_TERRACOTTA, Blocks.LIGHT_BLUE_CONCRETE, Blocks.LIME_TERRACOTTA, Blocks.ORANGE_TERRACOTTA};
		o.terreno(Blocks.GRASS_BLOCK);
		o.andar(1, 6, 22, 14, 0, 5, Blocks.BIRCH_PLANKS, Blocks.WHITE_CONCRETE);
		o.caixa(1, 5, 6, 22, 5, 14, Blocks.SMOOTH_STONE);
		// Faixas coloridas e volumes de alturas diferentes, um por sala.
		int[][] sala = {{1, 7}, {7, 12}, {12, 17}, {17, 22}};
		int giro = o.sorte(20, 4);
		for (int k = 0; k < 4; k++) {
			Block cor = cores[(k + giro) % 4];
			int xa = sala[k][0], xb = sala[k][1], alto = 6 + (k % 2 == 0 ? 1 : 0);
			o.paredes(xa, 6, xb, 14, 5, alto, cor);
			o.caixa(xa, 1, 6, xa, 4, 6, cor);
			o.caixa(xa + 1, 1, 6, xb - 1, 1, 6, cor);
			o.vx(xa + 2, xb - 2, 2, 3, 6);
			o.vx(xa + 2, xb - 2, 3, 3, 14);
		}
		o.caixa(22, 1, 6, 22, 7, 6, cores[(3 + giro) % 4]);
		// Cata-vento no telhado e solar.
		o.solar(8, 11, 6, 10);
		// Corredor na frente (z 7), salas atrás (z 9..13).
		o.divisa(2, 9, 21, 9, 0, 5);
		for (int x : new int[]{7, 12, 17})
			o.divisa(x, 10, x, 13, 0, 5);
		o.portaDupla(9, 0, 6, S);
		for (int x : new int[]{4, 9, 14, 19})
			o.porta(x, 0, 9, S);
		for (int x : new int[]{4, 10, 15, 20}) {
			p.lanterna(x, 4, 7, true);
			p.lanterna(x, 4, 12, true);
		}
		for (int x = 16; x <= 18; x++) // bancada das mochilas
			o.b(x, 1, 8, Blocks.BIRCH_SLAB);
		p.movel("quadro_avisos", 2, 1, 8, S);
		// Berçário.
		o.caixa(2, 1, 10, 6, 1, 13, Blocks.LIGHT_BLUE_CARPET);
		for (int x : new int[]{2, 6})
			p.cama(x, 1, 12, Blocks.WHITE_BED, N);
		o.b(3, 1, 13, Blocks.WHITE_WOOL);
		o.letreiro(5, 2, 8, S, "Berçário", "", "", "");
		// Brincar.
		o.caixa(8, 1, 11, 11, 1, 13, Blocks.YELLOW_CARPET);
		o.b(8, 1, 13, Blocks.RED_WOOL);
		o.b(8, 2, 13, Blocks.BLUE_WOOL);
		o.b(9, 1, 13, Blocks.LIME_WOOL);
		o.b(11, 1, 13, Blocks.BOOKSHELF);
		o.b(11, 1, 12, Blocks.NOTE_BLOCK);
		o.letreiro(10, 2, 8, S, "Brincar", "", "", "");
		// Atividades.
		o.mesa(14, 0, 12, 15, 12);
		o.cadeirasX(14, 15, 0, 13, N);
		o.cadeira(13, 0, 12, W);
		o.cadeira(16, 0, 12, E);
		o.b(13, 1, 13, Blocks.BOOKSHELF);
		o.letreiro(15, 2, 8, S, "Artes", "e histórias", "", "");
		// Cozinha e refeitório.
		p.b(21, 1, 13, virado(Blocks.SMOKER, S));
		p.b(20, 1, 13, Plantas.caldeiraoCheio());
		o.b(19, 1, 13, Blocks.BARREL);
		o.mesa(21, 0, 10, 21, 11);
		o.cadeirasZ(20, 0, 10, 11, W);
		o.letreiro(20, 2, 8, S, "Refeitório", "", "", "");
		p.atrilComLivro(21, 1, 7, W, LivrosMetropole.creche());
		// Parquinho cercado a leste e na frente.
		for (int x = 0; x <= 31; x++)
			if (x != 9 && x != 10) {
				p.b(x, 1, 0, conectado(Blocks.BIRCH_FENCE, true));
			}
		o.gradeZ(31, 1, 1, 14, Blocks.BIRCH_FENCE);
		o.gradeZ(0, 1, 1, 14, Blocks.BIRCH_FENCE);
		o.gradeX(0, 31, 1, 15, Blocks.BIRCH_FENCE);
		o.caixa(9, 0, 0, 10, 0, 5, Blocks.SMOOTH_STONE);
		o.caixa(11, 0, 4, 30, 0, 5, Blocks.SMOOTH_STONE);
		o.caixa(24, 0, 6, 25, 0, 14, Blocks.SMOOTH_STONE);
		o.caixa(27, 0, 11, 29, 0, 13, Blocks.SAND);
		o.b(28, 1, 13, Blocks.OAK_SLAB);
		for (int k = 0; k < 2; k++) // escorregador pequeno
			p.b(28 + k, 2 - k, 8, escada(Blocks.RED_NETHER_BRICK_STAIRS, W));
		o.b(28, 1, 8, Blocks.YELLOW_WOOL);
		o.caixa(27, 1, 8, 27, 2, 8, Blocks.YELLOW_WOOL);
		p.b(27, 1, 9, escada(Blocks.OAK_STAIRS, S));
		o.caixa(27, 1, 9, 27, 1, 9, Blocks.OAK_PLANKS);
		p.b(27, 2, 9, escada(Blocks.OAK_STAIRS, S));
		p.b(27, 1, 10, escada(Blocks.OAK_STAIRS, S));
		o.arvore(28, 3, Blocks.OAK_LOG, PecaEspirita.blocoMod("folhas_alaranjadas").orElse(Blocks.FLOWERING_AZALEA_LEAVES));
		// Horta das crianças.
		for (int x = 2; x <= 6; x++) {
			p.b(x, 0, 3, x == 4 ? Blocks.WATER.defaultBlockState() : Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7));
			if (x != 4)
				p.b(x, 1, 3, Blocks.CARROTS.defaultBlockState().setValue(BlockStateProperties.AGE_7, 3 + x % 4));
		}
		o.b(4, -1, 3, Blocks.DIRT);
		o.canteiro(12, 2, 22, 2, false);
		o.poste(8, 1);
		o.poste(23, 2);
		o.poste(23, 14);
		o.poste(30, 6);
		o.poste(1, 2);
		o.letreiro(8, 2, 5, S, "Creche", "Primeiros", "Passos", "gratuita");

		p.npc("evangelizadora", 15, 1, 10, 3);
		o.pessoa("professora", "Educadora", 9, 1, 11);
		o.pessoa("voluntaria", "Merendeira", 20, 1, 12);
	}
}
