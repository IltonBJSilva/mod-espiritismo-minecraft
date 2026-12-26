package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;

import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.conectado;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.escada;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.lajeCima;

/**
 * Plantas dos lotes de metrópole: aqui ficam os prédios de moradia e trabalho e a torre; o comércio está em
 * {@link PlantasMetropoleComercio}, os prédios públicos em {@link PlantasMetropolePublicas} e
 * {@link PlantasMetropoleServicos}, e as casas espíritas em {@link PlantasMetropoleEspiritas}. Diferente dos lotes de {@link PlantasCidade}, estes NÃO desenham rua: o lote
 * inteiro é do prédio, com a frente em z = 0 e o piso em y = 0.
 * <p>
 * A cara de cada prédio sai de {@link Obra#semente} (a variante da peça; 0 = sorteio pela posição). Moradores vêm sempre
 * por último, porque só gastam sorteio no chunk em que nascem.
 */
public final class PlantasMetropole {
	private static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;

	private PlantasMetropole() {
	}

	public static void construir(PecaEspirita p) {
		Obra o = new Obra(p);
		switch (p.modelo()) {
			case PREDIO_BAIXO -> predio(o, 3 + o.sorte(10, 2), false);
			case PREDIO_MEDIO -> predio(o, 6 + o.sorte(10, 4), o.sorte(12, 4) == 0 || p.estilo() == Estilo.URBANO_VIDRO && o.sorte(12, 2) == 0);
			case PREDIO_ALTO -> predio(o, 11 + o.sorte(10, 5), o.sorte(12, 4) == 0 || p.estilo() == Estilo.URBANO_VIDRO && o.sorte(12, 3) > 0);
			case TORRE -> torre(o);
			case SOBRADO_LOJA -> PlantasMetropoleComercio.sobradoLoja(o);
			case GALERIA -> PlantasMetropoleComercio.galeria(o);
			case ESTACIONAMENTO -> PlantasMetropoleComercio.estacionamento(o);
			case PARQUE, PREFEITURA, RODOVIARIA, ESCOLA_GRANDE, HOSPITAL_GERAL, BIBLIOTECA_CENTRAL, TEATRO -> PlantasMetropolePublicas.construir(o);
			case CENTRO_URBANO, FEDERACAO, LIVRARIA_ESPIRITA, CASA_DA_SOPA, LAR_DE_IDOSOS, CRECHE -> PlantasMetropoleEspiritas.construir(o);
			default -> throw new IllegalArgumentException(p.modelo().id);
		}
		margens(o);
	}

	/** Balizas no recuo dos lados e dos fundos dos lotes maiores, para não sobrar beco escuro entre os prédios. */
	private static void margens(Obra o) {
		int w = o.p.modelo().largura, d = o.p.modelo().profundidade;
		switch (o.p.modelo()) {
			case PREDIO_BAIXO, PREDIO_MEDIO, PREDIO_ALTO, SOBRADO_LOJA, ESTACIONAMENTO, CASA_DA_SOPA, CRECHE, PARQUE -> {
			}
			default -> {
				for (int z = 4; z < d; z += 9)
					o.balizas(0, z, w - 1, z);
				for (int x = 4; x < w; x += 9)
					o.balizas(x, d - 1);
				if (o.p.modelo() == Modelo.HOSPITAL_GERAL) // pátio da frente, bem largo
					o.balizas(16, 3, 31, 3, 46, 3);
			}
		}
	}

	// ================================================================== prédio de 16 x 16 (baixo, médio e alto)

	static final String[] NOMES = {"Ipê Amarelo", "Jacarandá", "Sabiá", "Bela Vista", "Aroeira", "Primavera", "Horizonte", "Boa Esperança", "Quaresmeira", "Rio Claro"};

	/**
	 * Corpo em x 1..14 e z 2..14, dois apartamentos por andar (ou um andar de escritórios), escadaria no fundo.
	 * {@code n} = pavimentos, contando o térreo; a laje da cobertura fica em y = 4n e tem acesso.
	 */
	private static void predio(Obra o, int n, boolean escritorios) {
		PecaEspirita p = o.p;
		int fachada = o.sorte(20, 7), topo = n * 4;
		if (p.estilo() == Estilo.URBANO_VIDRO && o.sorte(21, 3) > 0)
			fachada = o.sorte(22, 2) == 0 ? 5 : 2;
		if (escritorios && (fachada == 0 || fachada == 1 || fachada == 6))
			fachada = 2 + o.sorte(23, 2);
		boolean comercio = escritorios || n > 4 ? o.sorte(24, 4) > 0 : o.sorte(24, 2) == 0;
		Block piso = escritorios ? Blocks.SMOOTH_STONE : p.estilo().piso;
		o.terreno(Blocks.SMOOTH_STONE);

		// Cascas, da rua ao alto.
		o.andar(1, 2, 14, 14, 0, 4, Blocks.POLISHED_ANDESITE, comercio ? o.claro : o.parede);
		for (int i = 1; i < n; i++) {
			o.andar(1, 2, 14, 14, 4 * i, 4, piso, o.parede);
			o.paredes(1, 2, 14, 14, 4 * i, 4 * i, fachada == 3 || fachada == 4 ? o.parede : o.claro);
			fachada(o, fachada, 4 * i, i, i == n - 1);
			outrasFachadas(o, fachada, 4 * i);
		}
		o.caixa(1, topo, 2, 14, topo, 14, Blocks.SMOOTH_STONE);
		o.paredes(1, 2, 14, 14, topo, topo, o.claro);
		o.platibanda(1, 2, 14, 14, topo + 1, fachada == 5 ? o.detalhe : o.claro);
		if (fachada == 3)
			for (int x : new int[]{1, 4, 7, 8, 11, 14}) // pilares que passam do telhado
				o.caixa(x, 4, 1, x, topo + 1, 1, o.claro);

		// Paredes do miolo e escadaria até a cobertura.
		for (int i = 0; i < n; i++) {
			int f = 4 * i;
			o.divisa(6, i == 0 ? 3 : 8, 6, 13, f, 4);
			o.divisa(10, i == 0 ? 3 : 8, 10, 13, f, 4);
			if (i > 0)
				o.divisa(6, 8, 10, 8, f, 4);
			o.pendente(8, f, 9);
		}
		o.escadaria(7, 10, 0, 4, n);

		terreo(o, comercio, escritorios);
		for (int i = 1; i < n; i++)
			if (escritorios)
				andarEscritorio(o, 4 * i, i);
			else {
				apartamentoOeste(o, 4 * i, i);
				apartamentoLeste(o, 4 * i, i);
			}
		cobertura(o, topo);

		if (comercio) {
			o.pessoa("comerciante", "Comerciante", 3, 1, 12);
			o.pessoa("morador", escritorios ? "Recepcionista" : "Porteiro", 8, 1, 5);
		} else {
			o.pessoa("morador", "Porteiro", 8, 1, 5);
			o.pessoa("morador", null, 11, 5, 5);
		}
	}

	/** Frente (z = 2) de um andar: os corpos salientes ocupam z 0 e 1. */
	private static void fachada(Obra o, int tipo, int f, int i, boolean ultimo) {
		PecaEspirita p = o.p;
		int j0 = f + 2, j1 = f + 3;
		switch (tipo) {
			case 0 -> { // sacadas com mureta, uma por apartamento
				Block mureta = o.sorte(30, 3) == 0 && i % 2 == 0 ? o.claro : o.detalhe;
				for (int x0 : new int[]{2, 9}) {
					o.caixa(x0, f, 0, x0 + 4, f, 1, o.claro);
					o.caixa(x0, f + 1, 0, x0 + 4, f + 1, 0, mureta);
					o.b(x0, f + 1, 1, mureta);
					o.b(x0 + 4, f + 1, 1, mureta);
				}
				o.vx(3, 4, f + 1, j1, 2);
				o.vx(11, 12, f + 1, j1, 2);
				o.porta(5, f, 2, S);
				o.porta(10, f, 2, S);
				o.b(3, f + 1, 1, o.um(31 + i, new Block[]{Blocks.POTTED_FERN, Blocks.POTTED_CACTUS, Blocks.POTTED_FLOWERING_AZALEA}));
				if (ultimo)
					o.caixa(2, f + 4, 0, 13, f + 4, 1, o.claro);
			}
			case 1 -> { // varanda corrida com guarda-corpo de vidro
				o.caixa(1, f, 0, 14, f, 1, o.claro);
				o.gradeX(1, 14, f + 1, 0, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
				p.b(1, f + 1, 1, conectado(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, false));
				p.b(14, f + 1, 1, conectado(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, false));
				o.caixa(7, f + 1, 0, 8, f + 3, 1, o.detalhe);
				o.vx(2, 4, f + 1, j1, 2);
				o.vx(11, 13, f + 1, j1, 2);
				o.porta(5, f, 2, S);
				o.porta(10, f, 2, S);
				if (i % 3 == o.sorte(32, 3))
					o.planta(3, f, 1);
				if (ultimo)
					o.caixa(1, f + 4, 0, 14, f + 4, 1, o.claro);
			}
			case 2 -> { // janela em fita com brise
				o.vx(2, 13, j0, j1, 2);
				o.caixa(2, f + 1, 2, 13, f + 1, 2, o.detalhe);
				o.p.caixa(1, f + 3, 1, 14, f + 3, 1, lajeCima(Blocks.SMOOTH_STONE_SLAB));
			}
			case 3 -> { // prumadas verticais
				for (int x : new int[]{2, 5, 9, 12})
					o.vx(x, x + 1, f + 1, j1, 2);
				o.caixa(7, f + 1, 2, 8, f + 3, 2, o.detalhe);
			}
			case 4 -> { // janelas emolduradas, faixa central e aparelhos de ar
				for (int x0 : new int[]{3, 10}) {
					o.vx(x0, x0 + 2, j0, j1, 2);
					o.p.caixa(x0, f + 1, 1, x0 + 2, f + 1, 1, lajeCima(Blocks.SMOOTH_QUARTZ_SLAB));
				}
				o.caixa(7, f, 2, 8, f + 3, 2, o.detalhe);
				if (o.sorte(40 + i, 3) > 0)
					o.b(o.sorte(41 + i, 2) == 0 ? 6 : 9, f + 1, 1, Blocks.SMOOTH_QUARTZ_SLAB);
			}
			case 5 -> { // pele de vidro com faixa opaca a cada andar
				o.caixa(2, f + 1, 2, 13, f + 3, 2, o.vidro);
				o.caixa(1, f, 2, 1, f + 3, 2, o.detalhe);
				o.caixa(14, f, 2, 14, f + 3, 2, o.detalhe);
				if (o.sorte(33, 2) == 0)
					o.caixa(7, f, 2, 8, f + 3, 2, o.detalhe);
			}
			default -> { // floreiras: jardim em cada andar
				o.caixa(2, f, 1, 13, f, 1, o.claro);
				for (int x = 2; x <= 13; x++)
					o.folhas(x, f + 1, 1, o.sorte(x * 5 + i, 4) == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : o.sorte(34, 2) == 0 ? Blocks.JUNGLE_LEAVES : Blocks.OAK_LEAVES);
				o.vx(3, 6, j0, j1, 2);
				o.vx(9, 12, j0, j1, 2);
			}
		}
	}

	/** Laterais e fundo de um andar. */
	private static void outrasFachadas(Obra o, int tipo, int f) {
		for (int x : new int[]{1, 14}) {
			if (tipo == 5)
				o.caixa(x, f + 1, 3, x, f + 3, 7, o.vidro);
			else
				o.vz(x, 4, 6, f + 2, f + 3);
			o.vz(x, 9, 9, f + 2, f + 2);
			o.vz(x, 12, 12, f + 2, f + 3);
		}
		o.vx(3, 4, f + 2, f + 3, 14);
		o.vx(12, 13, f + 2, f + 3, 14);
		if (tipo == 2 || tipo == 4)
			o.caixa(8, f + 1, 14, 8, f + 3, 14, o.vidro); // prumada da escada
	}

	private static void terreo(Obra o, boolean comercio, boolean escritorios) {
		PecaEspirita p = o.p;
		String nome = o.um(50, NOMES);
		o.porta(8, 0, 2, S);
		o.vx(9, 9, 1, 3, 2);
		o.letreiro(7, 2, 1, S, escritorios ? "Centro" : "Edifício", escritorios ? "Empresarial" : nome, escritorios ? nome : "", "nº " + (10 + o.sorte(51, 990)));
		// Portaria: balcão de um lado do corredor, caixas de correio do outro.
		o.b(9, 1, 4, Blocks.STRIPPED_SPRUCE_WOOD);
		o.b(9, 1, 5, Blocks.STRIPPED_SPRUCE_WOOD);
		o.cadeira(9, 0, 6, E);
		o.caixa(6, 2, 4, 6, 2, 6, Blocks.CHISELED_BOOKSHELF);
		o.pendente(8, 0, 5);
		if (comercio) {
			int a = o.sorte(52, Obra.TIPOS_LOJA), b = (a + 1 + o.sorte(53, Obra.TIPOS_LOJA - 1)) % Obra.TIPOS_LOJA;
			o.vx(2, 4, 1, 3, 2);
			o.vx(12, 13, 1, 3, 2);
			o.porta(5, 0, 2, S);
			o.porta(11, 0, 2, S);
			o.loja(2, 3, 5, 13, 0, a);
			o.loja(11, 3, 13, 13, 0, b);
			for (int x : new int[]{4, 12})
				for (int z : new int[]{5, 10})
					o.pendente(x, 0, z);
			o.toldo(1, 5, 3, 1, 0);
			o.toldo(11, 14, 3, 1, 1);
			o.letreiro(6, 2, 1, S, o.nomeLoja(a));
			o.letreiro(10, 2, 1, S, o.nomeLoja(b));
			o.vz(14, 12, 12, 2, 3);
		} else {
			// Recuo com jardim, muro baixo com grade e portão aberto; sala de estar e bicicletário no térreo.
			o.canteiro(1, 0, 5, 1, false);
			o.canteiro(11, 0, 14, 1, false);
			o.caixa(0, 1, 0, 5, 1, 0, o.claro);
			o.caixa(11, 1, 0, 15, 1, 0, o.claro);
			o.gradeX(0, 5, 2, 0, Blocks.IRON_BARS);
			o.gradeX(11, 15, 2, 0, Blocks.IRON_BARS);
			o.vx(2, 5, 2, 3, 2);
			o.vx(11, 13, 2, 3, 2);
			p.ar(6, 1, 8, 6, 3, 9);
			o.caixa(3, 1, 5, 5, 1, 9, o.tapete(0));
			for (int z = 5; z <= 8; z++)
				p.b(2, 1, z, escada(o.sofa(0), W));
			o.mesaPosta(3, 4, 0, 12);
			o.planta(2, 0, 3);
			o.pendente(4, 0, 6);
			o.pendente(4, 0, 11);
			o.porta(10, 0, 7, W);
			for (int z = 9; z <= 13; z += 2) // bicicletário
				p.b(13, 1, z, conectado(Blocks.IRON_BARS, true));
			o.armario(11, 0, 13);
			o.pendente(12, 0, 5);
			o.pendente(12, 0, 10);
		}
		// Corredores laterais e área de serviço nos fundos.
		o.caixa(0, 0, 3, 0, 0, 15, Blocks.STONE_BRICKS);
		o.caixa(15, 0, 3, 15, 0, 15, Blocks.STONE_BRICKS);
		o.b(3, 1, 15, Blocks.COMPOSTER);
		o.b(4, 1, 15, Blocks.BARREL);
		p.lanterna(12, 1, 15, false);
	}

	/** Sala à frente (x 2..7), copa junto à entrada, quarto no fundo (x 2..5). */
	private static void apartamentoOeste(Obra o, int f, int i) {
		PecaEspirita p = o.p;
		int y = f + 1, tipo = o.sorte(60 + i, 4);
		o.caixa(8, y, 3, 8, f + 3, 7, Blocks.WHITE_CONCRETE);
		o.porta(6, f, 9, E);
		o.divisa(2, 10, 5, 10, f, 4);
		o.porta(4, f, 10, S);
		o.cozinha(2, f, 8, E);
		o.pendente(4, f, 5);
		o.pendente(4, f, 12);
		p.cama(2, y, 11, o.cama(i), N);
		p.b(5, y, 13, lajeCima(p.estilo().laje));
		o.armario(3, f, 13);
		switch (tipo) {
			case 0 -> {
				o.tv(7, f, 5);
				o.caixa(5, y, 5, 6, y, 6, o.tapete(i));
				p.b(4, y, 5, escada(o.sofa(i), W));
				p.b(4, y, 6, escada(o.sofa(i), W));
				o.b(2, y, 5, Blocks.BOOKSHELF);
			}
			case 1 -> {
				o.mesaPosta(3, 4, f, 5);
				o.estante(7, f, 6, 7, 2, 7);
				o.planta(7, f, 4);
			}
			case 2 -> { // quem estuda ou trabalha em casa
				o.estante(7, f, 4, 7, 3, 6);
				o.computador(2, f, 6, S);
				p.b(4, y, 7, escada(o.sofa(i), N));
				p.b(5, y, 7, escada(o.sofa(i), N));
				o.caixa(4, y, 5, 5, y, 6, o.tapete(i));
			}
			default -> { // ateliê e plantas
				o.b(7, y, 5, Blocks.LOOM);
				o.b(7, y, 6, Blocks.WHITE_WOOL);
				o.planta(2, f, 4);
				o.planta(2, f, 6);
				p.b(4, y, 6, lajeCima(p.estilo().laje));
				o.cadeira(5, f, 6, E);
			}
		}
	}

	/** Espelho do outro, com sala menor (x 9..13) e quarto em x 11..13. */
	private static void apartamentoLeste(Obra o, int f, int i) {
		PecaEspirita p = o.p;
		int y = f + 1, tipo = o.sorte(90 + i, 4);
		o.porta(10, f, 9, W);
		o.divisa(11, 10, 13, 10, f, 4);
		o.porta(11, f, 10, S);
		o.cozinha(13, f, 8, W);
		o.pendente(11, f, 5);
		o.pendente(12, f, 12);
		p.cama(13, y, 11, o.cama(i + 40), N);
		o.armario(11, f, 13);
		switch (tipo) {
			case 0 -> {
				o.tv(9, f, 5);
				p.b(12, y, 5, escada(o.sofa(i + 40), E));
				p.b(12, y, 6, escada(o.sofa(i + 40), E));
				o.caixa(10, y, 5, 11, y, 6, o.tapete(i + 40));
			}
			case 1 -> {
				o.mesaPosta(12, 13, f, 5);
				o.estante(9, f, 6, 9, 2, 7);
			}
			case 2 -> { // quarto de criança ao lado da sala
				p.cama(13, y, 5, o.cama(i + 41), N);
				o.caixa(11, y, 5, 12, y, 6, o.tapete(i + 41));
				o.b(9, y, 6, Blocks.NOTE_BLOCK);
				o.b(9, y, 7, Blocks.BOOKSHELF);
			}
			default -> {
				o.computador(9, f, 5, N);
				p.b(13, y, 4, escada(o.sofa(i + 40), E));
				p.b(13, y, 5, escada(o.sofa(i + 40), E));
				o.planta(13, f, 6);
			}
		}
	}

	/** Andar de trabalho: salão à frente, reunião a oeste, copa e arquivo a leste. */
	private static void andarEscritorio(Obra o, int f, int i) {
		o.porta(8, f, 8, S);
		o.porta(6, f, 9, E);
		o.porta(10, f, 9, W);
		o.luz(4, f + 4, 5);
		o.luz(8, f + 4, 5);
		o.luz(12, f + 4, 5);
		if (o.sorte(60 + i, 3) == 0) { // sala de aula ou de curso no lugar das mesas
			for (int x : new int[]{3, 5, 10, 12})
				for (int z : new int[]{4, 6})
					o.computador(x, f, z + 1, S);
			o.planta(13, f, 3);
		} else {
			o.escritorio(2, 4, 6, 6, f);
			o.escritorio(10, 4, 13, 6, f);
		}
		o.mesa(3, f, 10, 3, 12);
		o.cadeirasZ(2, f, 10, 12, W);
		o.cadeirasZ(4, f, 10, 12, E);
		o.pendente(3, f, 8);
		o.cozinha(13, f, 12, W);
		o.arquivo(13, f, 8);
		o.planta(11, f, 13);
		o.pendente(12, f, 10);
	}

	/** Cobertura com casa da escada, caixa d'água e um uso sorteado. */
	private static void cobertura(Obra o, int t) {
		PecaEspirita p = o.p;
		o.paredes(6, 9, 10, 14, t + 1, t + 3, o.parede);
		o.caixa(6, t + 4, 9, 10, t + 4, 14, o.claro);
		o.porta(8, t, 9, S);
		o.pendente(8, t, 10);
		p.lanterna(6, t + 1, 8, false);
		o.caixaDagua(11, t + 1, 11);
		int alto = p.modelo().altura - 1;
		switch (o.sorte(25, 5)) {
			case 0 -> { // jardim
				for (int x : new int[]{3, 5, 10, 12}) {
					o.b(x, t + 1, 4, Blocks.MOSS_BLOCK);
					o.folhas(x, t + 2, 4, Blocks.FLOWERING_AZALEA_LEAVES);
				}
				o.bancoX(7, 8, t, 4, S);
				o.b(3, t + 1, 12, Blocks.MOSS_BLOCK);
				o.folhas(3, t + 2, 12, Blocks.JUNGLE_LEAVES);
			}
			case 1 -> { // placas solares
				o.solar(3, 6, t + 1, 4);
				o.solar(9, 12, t + 1, 4);
			}
			case 2 -> { // antenas
				o.antena(3, t + 1, 12, Math.min(4, alto - t - 1));
				o.antena(4, t + 1, 5, Math.min(3, alto - t - 1));
			}
			case 3 -> { // área comum coberta com churrasqueira
				for (int x : new int[]{3, 8})
					for (int z : new int[]{4, 7})
						o.caixa(x, t + 1, z, x, t + 2, z, p.estilo().cerca);
				o.p.caixa(3, t + 3, 4, 8, t + 3, 7, p.estilo().laje.defaultBlockState());
				o.mesaPosta(5, 6, t, 5);
				o.b(11, t + 1, 5, Blocks.BRICKS);
				o.b(12, t + 1, 5, Blocks.SMOKER);
				p.lanterna(5, t + 2, 6, true);
			}
			default -> { // varais e plantas
				for (int x : new int[]{3, 7})
					o.caixa(x, t + 1, 5, x, t + 2, 5, p.estilo().cerca);
				o.gradeX(4, 6, t + 2, 5, p.estilo().cerca);
				o.planta(12, t, 4);
				o.planta(3, t, 12);
			}
		}
	}

	// ================================================================== torre de 32 x 32

	/**
	 * Embasamento de três pavimentos (x 1..30, z 3..30) com lojas e serviços, terraço em y = 12 e torre recuada (x 6..25,
	 * z 8..27) de 16 a 20 pavimentos ao todo.
	 */
	private static void torre(Obra o) {
		PecaEspirita p = o.p;
		int n = 16 + o.sorte(10, 5), topo = 4 * n, fachada = o.sorte(20, 4);
		boolean escritorios = p.estilo() == Estilo.URBANO_VIDRO ? o.sorte(12, 3) > 0 : o.sorte(12, 3) == 0;
		if (escritorios && fachada == 0)
			fachada = 1;
		Block piso = escritorios ? Blocks.SMOOTH_STONE : p.estilo().piso;
		o.terreno(Blocks.SMOOTH_STONE);

		// ---- embasamento
		for (int i = 0; i < 3; i++) {
			int f = 4 * i;
			o.andar(1, 3, 30, 30, f, 4, i == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE, o.claro);
			o.divisa(10, 4, 10, 29, f, 4);
			o.divisa(21, 4, 21, 29, f, 4);
			if (i > 0) { // salas claras atrás de brises
				o.vx(2, 29, f + 2, f + 3, 3);
				for (int x = 1; x <= 30; x += x == 13 ? 5 : 3)
					o.caixa(x, f, 2, x, f + 3, 2, o.detalhe);
				o.vx(3, 8, f + 2, f + 3, 30);
				o.vx(23, 28, f + 2, f + 3, 30);
			}
			for (int x : new int[]{1, 30})
				for (int z = 6; z <= 26; z += 5)
					o.vz(x, z, z + 2, f + 2, f + 3);
		}
		o.caixa(1, 12, 3, 30, 12, 30, Blocks.POLISHED_ANDESITE);
		o.platibanda(1, 3, 30, 30, 13, o.claro);
		o.paredes(1, 3, 30, 30, 12, 12, o.detalhe);
		// Marquise e entrada.
		o.caixa(11, 4, 1, 20, 4, 2, o.claro);
		p.lanterna(13, 3, 2, true);
		p.lanterna(18, 3, 2, true);

		// ---- torre
		for (int i = 3; i < n; i++) {
			int f = 4 * i;
			o.andar(6, 8, 25, 27, f, 4, i == 3 ? Blocks.POLISHED_ANDESITE : piso, o.parede);
			o.paredes(6, 8, 25, 27, f, f, fachada == 2 ? o.parede : o.claro);
			if (i > 3)
				fachadaTorre(o, fachada, f, i, i == n - 1);
		}
		// Luzes de teto do embasamento só depois das lajes: o piso de cima apagaria as de baixo.
		for (int t = 4; t <= 12; t += 4) {
			for (int x : new int[]{5, 26})
				for (int z = 7; z <= 27; z += 5)
					o.luz(x, t, z);
			o.luz(15, t, 7);
			o.luz(15, t, 13);
			o.luz(11, t, 24);
			o.luz(20, t, 24);
			o.luz(15, t, 27);
		}
		o.caixa(6, topo, 8, 25, topo, 27, Blocks.SMOOTH_STONE);
		o.paredes(6, 8, 25, 27, topo, topo + 1, o.claro);
		if (fachada == 3)
			for (int x : new int[]{6, 10, 15, 16, 21, 25}) {
				o.caixa(x, 16, 7, x, topo + 2, 7, o.claro);
				o.caixa(x, 16, 28, x, topo + 2, 28, o.claro);
			}
		// Núcleo.
		for (int i = 0; i < n; i++) {
			int f = 4 * i;
			o.divisa(13, 18, 13, 21, f, 4);
			o.divisa(17, 18, 17, 21, f, 4);
			o.divisa(13, 21, 17, 21, f, 4);
			o.pendente(15, f, 17);
		}
		o.escadaria(14, 17, 0, 4, n);

		terreoTorre(o, escritorios);
		salasEmbasamento(o);
		terraco(o);
		for (int i = 4; i < n; i++)
			if (escritorios)
				andarCorporativo(o, 4 * i, i);
			else
				andarResidencial(o, 4 * i, i);
		coroamento(o, topo);

		o.pessoa("morador", "Recepcionista", 13, 1, 8);
		o.pessoa("comerciante", "Comerciante", 6, 1, 13);
	}

	private static void fachadaTorre(Obra o, int tipo, int f, int i, boolean ultimo) {
		PecaEspirita p = o.p;
		switch (tipo) {
			case 0 -> {
				for (int x0 : new int[]{7, 18}) { // sacadas largas na frente
					o.caixa(x0, f, 6, x0 + 6, f, 7, o.claro);
					o.gradeX(x0, x0 + 6, f + 1, 6, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
					p.b(x0, f + 1, 7, conectado(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, false));
					p.b(x0 + 6, f + 1, 7, conectado(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, false));
					if (ultimo)
						o.caixa(x0, f + 4, 6, x0 + 6, f + 4, 7, o.claro);
				}
				o.caixa(14, f, 8, 17, f + 3, 8, o.detalhe);
				o.vx(7, 9, f + 2, f + 3, 8);
				o.vx(12, 13, f + 1, f + 3, 8);
				o.porta(11, f, 8, S);
				o.vx(18, 19, f + 1, f + 3, 8);
				o.vx(22, 24, f + 2, f + 3, 8);
				o.porta(20, f, 8, S);
				o.vx(8, 11, f + 2, f + 3, 27);
				o.vx(20, 23, f + 2, f + 3, 27);
				for (int x : new int[]{6, 25}) {
					o.vz(x, 10, 12, f + 2, f + 3);
					o.vz(x, 16, 17, f + 1, f + 3);
					o.vz(x, 20, 20, f + 2, f + 3);
					o.vz(x, 24, 25, f + 2, f + 3);
				}
			}
			case 1 -> { // pele de vidro, com cantos e faixas a cada quatro andares
				boolean faixa = i % 4 == 0;
				o.paredes(6, 8, 25, 27, f + 1, f + 3, faixa && o.sorte(26, 2) == 0 ? o.detalhe : o.vidro);
				if (faixa)
					for (int x = 8; x <= 22; x += 4) {
						o.caixa(x, f + 2, 8, x + 1, f + 3, 8, o.vidro);
						o.caixa(x, f + 2, 27, x + 1, f + 3, 27, o.vidro);
					}
				for (int x : new int[]{6, 25})
					for (int z : new int[]{8, 27})
						o.caixa(x, f, z, x, f + 3, z, o.detalhe);
			}
			case 2 -> { // malha de janelas quadradas
				for (int x = 8; x <= 22; x += 3) {
					o.vx(x, x + 1, f + 2, f + 3, 8);
					o.vx(x, x + 1, f + 2, f + 3, 27);
				}
				for (int x : new int[]{6, 25})
					for (int z = 10; z <= 25; z += 3)
						o.vz(x, z, z + 1, f + 2, f + 3);
				if (i % 5 == 4)
					o.paredes(6, 8, 25, 27, f, f, o.detalhe);
			}
			default -> { // prumadas de cima a baixo com fundo de cor
				for (int z : new int[]{8, 27}) {
					o.vx(7, 9, f + 1, f + 3, z);
					o.vx(11, 14, f + 2, f + 3, z);
					o.caixa(11, f + 1, z, 14, f + 1, z, o.detalhe);
					o.vx(17, 20, f + 2, f + 3, z);
					o.caixa(17, f + 1, z, 20, f + 1, z, o.detalhe);
					o.vx(22, 24, f + 1, f + 3, z);
				}
				for (int x : new int[]{6, 25}) {
					o.vz(x, 10, 13, f + 2, f + 3);
					o.vz(x, 16, 17, f + 1, f + 3);
					o.vz(x, 23, 25, f + 2, f + 3);
				}
			}
		}
	}

	private static void terreoTorre(Obra o, boolean escritorios) {
		PecaEspirita p = o.p;
		o.canteiro(1, 0, 9, 0, true);
		o.canteiro(22, 0, 30, 0, true);
		// Saguão envidraçado.
		o.caixa(11, 1, 3, 20, 3, 3, o.vidro);
		o.caixa(14, 1, 3, 17, 3, 3, o.claro);
		o.portaDupla(15, 0, 3, S);
		o.letreiro(14, 2, 2, S, escritorios ? "Torre" : "Residencial", o.um(50, NOMES), escritorios ? "Escritórios" : "", "nº " + (100 + o.sorte(51, 1900)));
		o.caixa(14, 1, 5, 17, 1, 15, o.tapete(0));
		o.caixa(12, 1, 9, 12, 1, 11, Blocks.STRIPPED_DARK_OAK_WOOD);
		o.cadeirasZ(11, 0, 9, 11, W);
		for (int z = 6; z <= 9; z++)
			p.b(20, 1, z, escada(o.sofa(0), E));
		o.planta(20, 0, 5);
		o.planta(20, 0, 10);
		o.planta(11, 0, 5);
		// Fundos do saguão: correspondência e bicicletas.
		o.caixa(14, 2, 21, 16, 2, 21, Blocks.CHISELED_BOOKSHELF);
		for (int x = 12; x <= 19; x += 2)
			p.b(x, 1, 28, conectado(Blocks.IRON_BARS, false));
		// Quatro lojas: duas para a frente, duas para o corredor.
		int a = o.sorte(52, Obra.TIPOS_LOJA);
		for (int lado = 0; lado < 2; lado++) {
			int x0 = lado == 0 ? 2 : 22, x1 = x0 + 7, t = (a + lado * 3) % Obra.TIPOS_LOJA;
			o.vx(x0, x0 + 2, 1, 3, 3);
			o.vx(x0 + 5, x0 + 7, 1, 3, 3);
			o.porta(x0 + 3, 0, 3, S);
			o.divisa(x0, 15, x1, 15, 0, 4);
			o.loja(x0, 4, x1, 14, 0, t);
			o.toldo(x0, x1, 3, 2, lado);
			o.letreiro(x0 + 4, 2, 2, S, o.nomeLoja(t));
		}
		// Academia e sala de festas nos fundos, com porta para o corredor.
		o.porta(10, 0, 20, E);
		o.porta(21, 0, 20, W);
		for (int z = 18; z <= 27; z += 3) {
			o.b(3, 1, z, Blocks.POLISHED_DEEPSLATE);
			p.b(3, 2, z, conectado(Blocks.IRON_BARS, false));
			o.b(7, 1, z, Blocks.CYAN_WOOL);
			o.b(7, 1, z + 1, Blocks.CYAN_WOOL);
		}
		o.letreiro(11, 2, 19, E, "", "Academia", "", "");
		o.letreiro(20, 2, 19, W, "", "Salão de festas", "", "");
		for (int z : new int[]{19, 23, 27})
			o.mesaPosta(24, 27, 0, z);
	}

	/** Dois andares de serviços: consultórios, cursos, escritórios compartilhados e uma pequena clínica. */
	private static void salasEmbasamento(Obra o) {
		PecaEspirita p = o.p;
		for (int i = 1; i <= 2; i++) {
			int f = 4 * i;
			o.porta(10, f, 17, E);
			o.porta(21, f, 17, W);
			o.bancoX(13, 18, f, 5, S);
			o.planta(11, f, 5);
			o.planta(20, f, 5);
			for (int z = 24; z <= 27; z += 3)
				o.mesaPosta(14, 17, f, z);
		}
		// 1º andar: curso profissionalizante e clínica.
		o.divisa(2, 15, 9, 15, 4, 4);
		o.aula(2, 9, 15, -1, 4, 4);
		o.porta(9, 4, 15, S);
		o.letreiro(11, 6, 16, E, "Cursos", "e oficinas", "", "");
		for (int x = 2; x <= 8; x += 2) {
			o.b(x, 5, 28, x % 4 == 0 ? Blocks.LOOM : Blocks.CRAFTING_TABLE);
			o.b(x, 5, 22, x % 4 == 0 ? Blocks.SMITHING_TABLE : Blocks.CARTOGRAPHY_TABLE);
		}
		o.letreiro(20, 6, 16, W, "Clínica", "médica e", "odontológica", "");
		for (int z : new int[]{10, 22}) {
			o.divisa(22, z, 29, z, 4, 4);
			o.porta(24, 4, z, S);
		}
		o.leitos(26, 29, 4, 7, N, Blocks.WHITE_BED);
		o.computador(23, 4, 6, S);
		o.cadeirasX(23, 28, 4, 12, S);
		o.leitos(26, 29, 4, 27, N, Blocks.WHITE_BED);
		o.computador(23, 4, 27, S);
		p.b(29, 5, 24, Plantas.caldeiraoCheio());
		// 2º andar: escritórios compartilhados.
		o.escritorio(2, 5, 8, 14, 8);
		o.escritorio(2, 20, 8, 28, 8);
		o.escritorio(23, 5, 29, 14, 8);
		o.letreiro(11, 10, 16, E, "Escritórios", "compartilhados", "", "");
		o.letreiro(20, 10, 16, W, "Contabilidade", "e projetos", "", "");
		o.mesa(25, 8, 21, 26, 26);
		o.cadeirasZ(24, 8, 21, 26, W);
		o.cadeirasZ(27, 8, 21, 26, E);
	}

	/** Terraço sobre o embasamento: salão envidraçado sob a torre, piscina e jardins. */
	private static void terraco(Obra o) {
		PecaEspirita p = o.p;
		o.caixa(7, 13, 8, 24, 15, 8, o.vidro);
		o.caixa(6, 13, 10, 6, 15, 25, o.vidro);
		o.caixa(25, 13, 10, 25, 15, 25, o.vidro);
		for (int x : new int[]{6, 11, 20, 25})
			for (int z : new int[]{8, 27})
				o.caixa(x, 13, z, x, 15, z, o.claro);
		o.portaDupla(15, 12, 8, S);
		o.porta(6, 12, 17, W);
		o.porta(25, 12, 17, E);
		for (int x : new int[]{9, 21})
			for (int z : new int[]{11, 24})
				o.luz(x, 16, z);
		o.luz(15, 16, 12);
		o.luz(15, 16, 25);
		for (int x0 : new int[]{8, 20}) {
			o.mesaPosta(x0, x0 + 2, 12, 11);
			for (int z = 22; z <= 24; z++)
				p.b(x0, 13, z, escada(o.sofa(1), W));
			o.b(x0 + 2, 13, 23, Blocks.BOOKSHELF);
		}
		// Piscina rasa com borda (a água fica acima da laje).
		o.caixa(2, 13, 5, 10, 13, 6, Blocks.SMOOTH_QUARTZ);
		o.caixa(3, 13, 5, 9, 13, 6, Blocks.WATER);
		o.caixa(2, 13, 4, 10, 13, 4, Blocks.SMOOTH_QUARTZ);
		o.caixa(2, 13, 7, 10, 13, 7, Blocks.SMOOTH_QUARTZ);
		for (int[] c : new int[][]{{28, 6}, {22, 5}, {28, 28}, {3, 28}, {28, 17}, {3, 20}}) {
			o.caixa(c[0] - 1, 13, c[1] - 1, c[0] + 1, 13, c[1] + 1, Blocks.MOSS_BLOCK);
			o.caixa(c[0], 14, c[1], c[0], 15, c[1], Blocks.OAK_FENCE);
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++)
					o.folhas(c[0] + dx, 16, c[1] + dz, Blocks.FLOWERING_AZALEA_LEAVES);
			o.folhas(c[0], 17, c[1], Blocks.AZALEA_LEAVES);
		}
		for (int[] c : new int[][]{{4, 9}, {27, 9}, {4, 25}, {27, 25}, {15, 5}, {15, 29}})
			p.lanterna(c[0], 13, c[1], false);
	}

	private static void divisoriasTorre(Obra o, int f) {
		o.divisa(7, 15, 24, 15, f, 4);
		o.divisa(7, 18, 12, 18, f, 4);
		o.divisa(18, 18, 24, 18, f, 4);
		o.pendente(9, f, 17);
		o.pendente(22, f, 17);
	}

	/** Quatro apartamentos por andar em volta do corredor. */
	private static void andarResidencial(Obra o, int f, int i) {
		PecaEspirita p = o.p;
		int y = f + 1;
		divisoriasTorre(o, f);
		o.divisa(15, 9, 15, 14, f, 4);
		o.divisa(15, 22, 15, 26, f, 4);
		o.porta(12, f, 15, N);
		o.porta(18, f, 15, N);
		o.porta(10, f, 18, S);
		o.porta(20, f, 18, S);
		// Frente oeste: quarto x 7..9, sala x 11..14.
		o.divisa(10, 9, 10, 14, f, 4);
		o.porta(10, f, 12, E);
		p.cama(7, y, 12, o.cama(i), N);
		p.cama(8, y, 12, o.cama(i), N);
		o.armario(7, f, 9);
		o.cozinha(14, f, 13, W);
		if (o.sorte(100 + i, 2) == 0) {
			o.tv(14, f, 10);
			p.b(12, y, 10, escada(o.sofa(i), W));
			p.b(12, y, 11, escada(o.sofa(i), W));
		} else {
			o.estante(14, f, 9, 14, 3, 10);
			p.b(13, y, 11, lajeCima(p.estilo().laje));
			o.cadeira(12, f, 11, W);
		}
		// Frente leste: sala x 16..20, quarto x 22..24.
		o.divisa(21, 9, 21, 14, f, 4);
		o.porta(21, f, 12, W);
		p.cama(24, y, 12, o.cama(i + 20), N);
		o.computador(24, f, 10, W);
		o.cozinha(16, f, 13, E);
		if (o.sorte(130 + i, 2) == 0)
			o.mesaPosta(17, 18, f, 10);
		else {
			o.tv(16, f, 9);
			p.b(18, y, 9, escada(o.sofa(i + 20), E));
			p.b(18, y, 10, escada(o.sofa(i + 20), E));
		}
		// Fundos: sala x 7..12 (z 19..21) e dois quartos atrás, dos dois lados.
		o.divisa(7, 22, 12, 22, f, 4);
		o.divisa(18, 22, 24, 22, f, 4);
		o.divisa(11, 23, 11, 26, f, 4);
		o.divisa(20, 23, 20, 26, f, 4);
		o.p.ar(13, y, 22, 14, f + 3, 22);
		o.p.ar(16, y, 22, 17, f + 3, 22);
		o.porta(9, f, 22, S);
		o.porta(12, f, 22, S);
		o.porta(22, f, 22, S);
		o.porta(18, f, 22, S);
		o.cozinha(7, f, 19, E);
		o.cozinha(24, f, 19, W);
		p.b(12, y, 19, escada(o.sofa(i + 60), E));
		p.b(12, y, 20, escada(o.sofa(i + 60), E));
		o.caixa(10, y, 20, 11, y, 20, o.tapete(i));
		p.b(18, y, 19, escada(o.sofa(i + 70), W));
		p.b(18, y, 20, escada(o.sofa(i + 70), W));
		o.caixa(19, y, 20, 19, y, 21, o.tapete(i + 1));
		for (int x : new int[]{7, 24}) {
			p.cama(x, y, 25, o.cama(i + x), N);
			o.armario(x, f, 23);
		}
		p.cama(14, y, 25, o.cama(i + 3), N);
		p.cama(17, y, 25, o.cama(i + 5), N);
		o.b(12, y, 26, Blocks.BOOKSHELF);
		o.b(19, y, 26, Blocks.BOOKSHELF);
		for (int x : new int[]{8, 13, 18, 23})
			o.pendente(x, f, x == 13 || x == 18 ? 12 : 10);
		for (int x : new int[]{9, 13, 18, 22})
			o.pendente(x, f, 24);
		o.pendente(9, f, 20);
		o.pendente(22, f, 20);
	}

	/** Andar de escritórios: salão na frente, salas de reunião e copa atrás. */
	private static void andarCorporativo(Obra o, int f, int i) {
		divisoriasTorre(o, f);
		o.porta(9, f, 15, N);
		o.porta(18, f, 15, N);
		o.porta(10, f, 18, S);
		o.porta(20, f, 18, S);
		if (o.sorte(100 + i, 3) > 0) {
			o.escritorio(8, 9, 23, 13, f);
		} else {
			o.divisa(15, 9, 15, 14, f, 4);
			o.escritorio(8, 9, 13, 13, f);
			o.mesa(18, f, 11, 22, 12);
			o.cadeirasX(18, 22, f, 10, S);
			o.cadeirasX(18, 22, f, 13, N);
		}
		o.mesa(8, f, 21, 9, 24);
		o.cadeirasZ(7, f, 21, 24, W);
		o.cadeirasZ(10, f, 21, 24, E);
		o.estante(13, f, 26, 16, 2, 26);
		o.escritorio(20, 21, 24, 26, f);
		o.cozinha(24, f, 19, W);
		o.planta(12, f, 19);
		o.planta(7, f, 26);
		for (int x : new int[]{9, 14, 19, 23})
			o.luz(x, f + 4, 11);
		for (int x : new int[]{9, 15, 21})
			o.luz(x, f + 4, 24);
	}

	private static void coroamento(Obra o, int t) {
		PecaEspirita p = o.p;
		o.paredes(12, 16, 18, 22, t + 1, t + 3, o.detalhe);
		o.caixa(12, t + 4, 16, 18, t + 4, 22, o.claro);
		o.porta(15, t, 16, S);
		o.pendente(15, t, 17);
		p.lanterna(11, t + 1, 16, false);
		p.lanterna(23, t + 1, 25, false);
		p.lanterna(8, t + 1, 25, false);
		o.caixaDagua(20, t + 1, 19);
		switch (o.sorte(25, 3)) {
			case 0 -> { // heliponto
				o.caixa(11, t, 9, 19, t, 14, Blocks.GRAY_CONCRETE);
				for (int z = 10; z <= 13; z++) {
					o.b(13, t, z, Blocks.WHITE_CONCRETE);
					o.b(17, t, z, Blocks.WHITE_CONCRETE);
				}
				o.caixa(14, t, 11, 16, t, 12, Blocks.WHITE_CONCRETE);
				for (int[] c : new int[][]{{11, 9}, {19, 9}, {11, 14}, {19, 14}})
					o.b(c[0], t, c[1], Blocks.OCHRE_FROGLIGHT);
			}
			case 1 -> { // coroa vazada
				for (int x = 6; x <= 25; x += x == 15 ? 1 : 3) {
					o.caixa(x, t + 2, 8, x, t + 4, 8, o.detalhe);
					o.caixa(x, t + 2, 27, x, t + 4, 27, o.detalhe);
				}
				for (int z = 11; z <= 24; z += 3) {
					o.caixa(6, t + 2, z, 6, t + 4, z, o.detalhe);
					o.caixa(25, t + 2, z, 25, t + 4, z, o.detalhe);
				}
				o.paredes(6, 8, 25, 27, t + 5, t + 5, o.claro);
			}
			default -> {
				o.solar(8, 13, t + 1, 10);
				o.solar(17, 22, t + 1, 10);
				o.antena(9, t + 1, 23, 4);
				o.antena(10, t + 1, 25, 3);
			}
		}
	}
}
