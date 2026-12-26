package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;

import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.conectado;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.escada;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.lajeCima;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.virado;

/** Escola e hospital das metrópoles (regras em {@link PlantasMetropole}). */
final class PlantasMetropoleServicos {
	private static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;

	private PlantasMetropoleServicos() {
	}

	// ================================================================== escola

	static void escola(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.SMOOTH_STONE);
		// Bloco da frente, dois andares: salas (z 4..9) e galeria aberta para o pátio (z 11..13).
		for (int f : new int[]{0, 4}) {
			o.caixa(1, f, 3, 46, f, 13, f == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE);
			o.paredes(1, 3, 46, 10, f + 1, f + 3, o.parede);
			o.caixa(1, f + 1, 11, 1, f + 3, 13, o.parede);
			o.caixa(46, f + 1, 11, 46, f + 3, 13, o.parede);
			for (int x : new int[]{10, 19, 28, 37})
				o.divisa(x, 4, x, 9, f, 4);
			for (int x = 1; x <= 46; x += 5)
				o.caixa(x, f + 1, 13, x, f + 3, 13, o.claro);
			o.caixa(1, f, 13, 46, f, 13, o.claro);
			int i = 0;
			for (int[] s : new int[][]{{2, 9}, {11, 18}, {29, 36}, {38, 45}}) {
				int xm = (s[0] + s[1]) / 2;
				o.vx(s[0] + 1, s[1] - 1, f + 2, f + 3, 3);
				o.caixa(s[0] + 1, f + 1, 3, s[1] - 1, f + 1, 3, i++ % 2 == 0 ? o.detalhe : Blocks.YELLOW_TERRACOTTA);
				o.porta(s[0], f, 10, N);
				o.vx(s[0] + 2, s[1] - 1, f + 3, f + 3, 10);
				salaLateral(o, s[0], s[1], f);
				o.letreiro(s[0] + 1, f + 2, 11, N, "Sala " + (f / 4 * 4 + i), f == 0 ? "Ensino" : "Ensino", f == 0 ? "fundamental" : "médio", "");
				o.pendente(xm, f, 7);
				o.pendente(xm, f, 12);
			}
			o.pendente(24, f, 7);
			o.pendente(24, f, 11);
		}
		o.caixa(1, 8, 3, 46, 8, 13, Blocks.SMOOTH_STONE);
		o.paredes(1, 3, 46, 13, 8, 9, o.claro);
		o.caixa(20, 10, 3, 27, 11, 3, o.detalhe);
		o.caixa(20, 1, 2, 20, 11, 2, o.detalhe);
		o.caixa(27, 1, 2, 27, 11, 2, o.detalhe);
		o.caixa(20, 5, 1, 27, 5, 2, o.detalhe);
		// Saguão de passagem no meio e biblioteca em cima.
		p.ar(22, 1, 3, 25, 3, 3);
		p.ar(21, 1, 10, 26, 3, 10);
		o.letreiro(21, 2, 2, S, "Escola", "Municipal", PlantasMetropolePublicas.cidade(o), "");
		o.letreiro(26, 2, 2, S, "Educar é formar", "o caráter", "(LE, q. 685a,", "comentário)");
		o.movelQuadro(20, 0, 8, E);
		o.bancoZ(27, 0, 5, 7, E);
		o.porta(19, 0, 6, W);
		o.vx(21, 26, 6, 7, 3);
		o.porta(23, 4, 10, N);
		o.estante(20, 4, 4, 20, 3, 9);
		o.estante(27, 4, 4, 27, 3, 9);
		o.mesaPosta(22, 25, 4, 6);
		p.movel("globo_estudo", 24, 6, 6, S);
		o.letreiro(24, 6, 11, N, "Biblioteca", "da escola", "", "");
		// Escada para a galeria de cima, num volume que entra no pátio.
		for (int f : new int[]{0, 4}) {
			o.caixa(29, f + 1, 13, 29, f + 3, 16, o.detalhe);
			o.caixa(33, f + 1, 13, 33, f + 3, 16, o.detalhe);
			o.caixa(29, f + 1, 16, 33, f + 3, 16, o.detalhe);
			p.ar(30, f + 1, 13, 32, f + 3, 13);
		}
		o.caixa(29, 0, 13, 33, 0, 16, Blocks.POLISHED_ANDESITE);
		o.caixa(29, 4, 13, 33, 4, 16, Blocks.SMOOTH_STONE);
		o.caixa(29, 8, 14, 33, 8, 16, o.claro);
		o.escadaria(30, 12, 0, 4, 1);
		for (int x = 2; x <= 45; x++) // guarda-corpo da galeria
			if (x % 5 != 1 && (x < 29 || x > 33))
				p.b(x, 5, 13, conectado(Blocks.IRON_BARS, true));
		// Refeitório e cozinha: ala térrea a oeste.
		o.andar(1, 17, 13, 30, 0, 5, Blocks.POLISHED_DIORITE, o.parede);
		o.divisa(2, 26, 12, 26, 0, 5);
		p.ar(4, 2, 26, 8, 2, 26);
		o.porta(11, 0, 26, S);
		o.portaDupla(6, 0, 17, S);
		o.porta(13, 0, 20, E);
		o.vz(13, 22, 24, 2, 3);
		o.vz(1, 19, 24, 2, 3);
		for (int z : new int[]{20, 23})
			o.mesaPosta(3, 10, 0, z);
		for (int x = 3; x <= 9; x++)
			p.b(x, 1, 29, x % 2 == 0 ? virado(Blocks.SMOKER, S) : x % 4 == 1 ? Plantas.caldeiraoCheio() : Blocks.BARREL.defaultBlockState());
		p.movel("filtro_barro", 2, 1, 29, E);
		for (int[] c : new int[][]{{4, 21}, {10, 21}, {6, 28}, {11, 24}})
			o.luz(c[0], 5, c[1]);
		o.letreiro(5, 2, 16, S, "Refeitório", "merenda para", "todos", "");
		PlantasLocais.telhadoBaixo(p, 1, 17, 13, 29, 4, Blocks.BRICK_SLAB);
		for (int[] c : new int[][]{{4, 21}, {10, 21}, {6, 28}, {11, 24}})
			o.luz(c[0], 5, c[1]);
		// Quadra coberta a leste.
		o.caixa(27, 0, 19, 45, 0, 30, Blocks.CYAN_TERRACOTTA);
		p.contorno(28, 0, 20, 44, 29, Blocks.WHITE_CONCRETE.defaultBlockState());
		o.caixa(36, 0, 20, 36, 0, 29, Blocks.WHITE_CONCRETE);
		p.contorno(34, 0, 23, 38, 26, Blocks.WHITE_CONCRETE.defaultBlockState());
		for (int x : new int[]{28, 44}) {
			for (int z : new int[]{23, 26})
				o.caixa(x, 1, z, x, 2, z, Blocks.BIRCH_FENCE);
			o.gradeZ(x, 3, 23, 26, Blocks.BIRCH_FENCE);
		}
		for (int x = 26; x <= 46; x += 5)
			for (int z : new int[]{18, 31})
				o.caixa(x, 1, z, x, 6, z, o.claro);
		int[] arco = {6, 8, 9, 10, 10, 11, 11, 11, 11, 10, 10, 9, 8, 6};
		for (int k = 0; k < 14; k++) {
			o.caixa(26, arco[k], 18 + k, 46, arco[k], 18 + k, k % 4 == 1 ? o.vidro : o.detalhe);
			int viz = k < 7 ? arco[Math.min(13, k + 1)] : arco[k - 1];
			if (viz - arco[k] > 1)
				o.caixa(26, arco[k] + 1, 18 + k, 46, viz - 1, 18 + k, o.detalhe);
		}
		for (int x = 26; x <= 46; x += 10)
			for (int z : new int[]{20, 29}) {
				int y = arco[z - 18];
				p.lanterna(x, y - 1, z, true);
			}
		p.lanterna(36, 10, 24, true);
		for (int x : new int[]{31, 41})
			o.caixa(x, 7, 24, x, 10, 24, Blocks.IRON_CHAIN);
		for (int x : new int[]{31, 41})
			p.lanterna(x, 6, 24, true);
		for (int x = 28; x <= 43; x++)
			if (x != 35 && x != 36)
				p.b(x, 1, 31, p.assento("banco_centro", N));
		// Pátio: árvore, amarelinha, canteiros e mastro.
		o.arvoreGrande(20, 23, Blocks.DARK_OAK_LOG, Blocks.OAK_LEAVES);
		p.contorno(18, 1, 21, 22, 25, Blocks.STONE_BRICK_SLAB.defaultBlockState());
		o.b(20, 1, 23, Blocks.DARK_OAK_LOG);
		for (int k = 0; k < 7; k++)
			o.b(k % 3 == 2 ? 24 : 25, 0, 17 + k, k % 2 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.LIGHT_BLUE_CONCRETE);
		o.canteiro(15, 29, 24, 30, false);
		o.bancoX(17, 21, 0, 28, N);
		PlantasMetropolePublicas.bandeira(o, 16, 18, 7, Blocks.GREEN_WOOL);
		o.canteiro(2, 1, 17, 1, false);
		o.canteiro(30, 1, 45, 1, false);
		for (int[] c : new int[][]{{19, 1}, {28, 1}, {15, 27}, {25, 27}, {15, 15}, {25, 16}, {0, 31}, {1, 2}, {46, 2}, {40, 15}, {46, 16}})
			o.poste(c[0], c[1]);
		o.solar(4, 9, 9, 6);
		o.solar(38, 43, 9, 6);

		o.pessoa("professora", "Professora", 7, 1, 6);
		o.pessoa("professora", "Professor", 34, 1, 6);
		o.pessoa("professora", "Professora", 16, 5, 6);
		o.pessoa("bibliotecaria", "Bibliotecária", 23, 5, 4);
		o.pessoa("voluntaria", "Merendeira", 7, 1, 28);
	}

	/** Sala de 8 x 6 com a lousa na parede de x1 e as carteiras em filas viradas para ela (a porta fica em x0). */
	private static void salaLateral(Obra o, int x0, int x1, int f) {
		PecaEspirita p = o.p;
		o.caixa(x1 + 1, f + 2, 5, x1 + 1, f + 3, 8, Blocks.GREEN_TERRACOTTA);
		p.b(x1 - 1, f + 1, 5, lajeCima(p.estilo().laje));
		p.movel("luminaria_mesa", x1 - 1, f + 2, 5, S);
		for (int k : new int[]{3, 5})
			for (int z : new int[]{4, 6, 8}) {
				p.b(x1 - k, f + 1, z, lajeCima(p.estilo().laje));
				o.cadeira(x1 - k - 1, f, z, W);
			}
	}

	// ================================================================== hospital

	static void hospital(Obra o) {
		PecaEspirita p = o.p;
		int n = 7, topo = 4 * n;
		Block faixa = o.sorte(20, 2) == 0 ? Blocks.CYAN_TERRACOTTA : Blocks.LIGHT_BLUE_TERRACOTTA;
		o.terreno(Blocks.SMOOTH_STONE);
		int[] divFrente = {16, 24, 32}, divFundo = {15, 21, 25, 32};
		for (int i = 0; i < n; i++) {
			int f = 4 * i, x0 = i < 2 ? 2 : 8, x1 = i < 2 ? 45 : 39, z0 = i < 2 ? 5 : 12, z1 = i < 2 ? 29 : 27;
			o.andar(x0, z0, x1, z1, f, 4, Blocks.SMOOTH_QUARTZ, Blocks.WHITE_CONCRETE);
			o.paredes(x0, z0, x1, z1, f, f, i % 2 == 0 ? faixa : o.claro);
			// Corredor central z 18..19 de ponta a ponta.
			o.divisa(x0 + 1, 17, x1 - 1, 17, f, 4);
			o.divisa(x0 + 1, 20, 21, 20, f, 4);
			o.divisa(25, 20, x1 - 1, 20, f, 4);
			for (int x : i < 2 ? new int[]{15, 32} : divFrente)
				o.divisa(x, z0 + 1, x, 16, f, 4);
			for (int x : divFundo)
				o.divisa(x, 21, x, z1 - 1, f, 4);
			o.divisa(21, 20, 21, 23, f, 4);
			o.divisa(25, 20, 25, 23, f, 4);
			o.divisa(21, 23, 25, 23, f, 4);
			// Janelas em fita.
			for (int x = x0 + 2; x + 2 <= x1 - 1; x += 4) {
				if (i > 0)
					o.vx(x, x + 2, f + 2, f + 3, z0);
				o.vx(x, x + 2, f + 2, f + 3, z1);
			}
			for (int x : new int[]{x0, x1}) {
				o.vz(x, 18, 19, f + 1, f + 3);
				o.vz(x, z0 + 2, 15, f + 2, f + 3);
				o.vz(x, 22, z1 - 2, f + 2, f + 3);
			}
			if (i >= 2)
				alaHospital(o, f, i);
		}
		o.caixa(2, 8, 5, 45, 8, 11, Blocks.SMOOTH_STONE);
		o.caixa(2, 8, 28, 45, 8, 29, Blocks.SMOOTH_STONE);
		o.caixa(2, 8, 12, 7, 8, 27, Blocks.SMOOTH_STONE);
		o.caixa(40, 8, 12, 45, 8, 27, Blocks.SMOOTH_STONE);
		o.platibanda(2, 5, 45, 29, 9, o.claro);
		o.caixa(8, topo, 12, 39, topo, 27, Blocks.SMOOTH_STONE);
		// Luzes de teto só depois de todas as lajes: o piso do andar de cima apagaria as do andar de baixo.
		for (int i = 0; i < n; i++) {
			int t = 4 * i + 4;
			for (int x = i < 2 ? 5 : 11; x < (i < 2 ? 45 : 39); x += 7) {
				o.luz(x, t, 18);
				o.luz(x, t, 14);
				o.luz(x, t, 24);
				if (i < 2)
					o.luz(x, t, 8);
			}
			o.luz(23, t, 26);
		}
		o.paredes(8, 12, 39, 27, topo, topo + 1, o.claro);
		for (int i = 0; i < n; i++)
			for (int z : new int[]{12}) // prumadas que ligam os andares na frente
				if (i >= 2)
					for (int x : new int[]{16, 24, 32})
						o.caixa(x, 4 * i, z, x, 4 * i + 3, z, faixa);
		o.escadaria(22, 19, 0, 4, n);
		// Letra H no alto da fachada, sobre painel branco (sem emblema de cruz).
		o.caixa(33, topo - 7, 11, 39, topo, 11, Blocks.WHITE_CONCRETE);
		o.caixa(34, topo - 6, 11, 34, topo - 1, 11, Blocks.BLUE_CONCRETE);
		o.caixa(38, topo - 6, 11, 38, topo - 1, 11, Blocks.BLUE_CONCRETE);
		o.caixa(35, topo - 4, 11, 37, topo - 3, 11, Blocks.BLUE_CONCRETE);
		// Cobertura.
		o.paredes(20, 17, 26, 23, topo + 1, topo + 3, Blocks.WHITE_CONCRETE);
		o.caixa(20, topo + 4, 17, 26, topo + 4, 23, o.claro);
		o.porta(23, topo, 17, S);
		o.pendente(23, topo, 18);
		p.lanterna(12, topo + 1, 15, false);
		p.lanterna(35, topo + 1, 15, false);
		p.lanterna(12, topo + 1, 25, false);
		p.lanterna(35, topo + 1, 25, false);
		o.caixaDagua(29, topo + 1, 19);
		o.solar(11, 18, topo + 1, 20);

		// Entrada com marquise e pronto atendimento com rampa coberta.
		o.caixa(18, 1, 5, 29, 3, 5, o.vidro);
		o.caixa(22, 1, 5, 25, 3, 5, Blocks.WHITE_CONCRETE);
		o.portaDupla(23, 0, 5, S);
		o.caixa(17, 4, 1, 30, 4, 4, o.claro);
		for (int x : new int[]{17, 30})
			o.caixa(x, 1, 1, x, 3, 1, o.claro);
		p.lanterna(20, 3, 3, true);
		p.lanterna(27, 3, 3, true);
		o.letreiro(22, 2, 4, S, "Hospital Geral", PlantasMetropolePublicas.cidade(o), "Atendimento", "gratuito");
		o.portaDupla(8, 0, 5, S);
		o.caixa(4, 4, 1, 14, 4, 4, faixa);
		for (int x : new int[]{4, 14})
			o.caixa(x, 1, 1, x, 3, 1, faixa);
		p.lanterna(6, 3, 3, true);
		p.lanterna(12, 3, 3, true);
		o.letreiro(10, 2, 4, S, "Emergência", "aberta 24 horas", "", "");
		o.vx(34, 43, 2, 3, 5);
		o.canteiro(32, 1, 44, 3, false);
		o.palmeira(34, 2, 6);
		o.palmeira(42, 2, 6);
		// Térreo: recepção no meio, emergência a oeste, consultórios a leste.
		o.caixa(21, 1, 13, 27, 1, 13, Blocks.STRIPPED_OAK_WOOD);
		o.computador(22, 0, 14, N);
		o.computador(26, 0, 14, N);
		for (int z : new int[]{7, 9})
			for (int x0 : new int[]{17, 27})
				for (int x = x0; x <= x0 + 3; x++)
					p.movel("cadeira_espera", x, 1, z, S);
		o.planta(16, 0, 6);
		o.planta(31, 0, 6);
		o.porta(18, 0, 17, S);
		o.porta(29, 0, 17, S);
		o.porta(10, 0, 17, S);
		o.porta(38, 0, 17, S);
		o.leitos(4, 13, 0, 13, N, Blocks.WHITE_BED);
		o.computador(4, 0, 9, W);
		p.movel("suporte_soro", 5, 1, 13, N);
		p.movel("suporte_soro", 9, 1, 13, N);
		p.movel("maca_hospitalar", 12, 1, 10, N);
		o.cadeirasX(11, 13, 0, 7, S);
		p.b(14, 1, 11, Plantas.caldeiraoCheio());
		p.b(3, 1, 6, Plantas.caldeiraoCheio());
		o.divisa(33, 11, 44, 11, 0, 4);
		o.porta(36, 0, 11, S);
		o.divisa(39, 6, 39, 10, 0, 4);
		o.porta(39, 0, 8, E);
		for (int x : new int[]{34, 41}) {
			o.computador(x, 0, 7, N);
			p.cama(x + 3, 1, 8, Blocks.WHITE_BED, N);
		}
		o.cadeirasX(33, 35, 0, 13, S);
		o.cadeirasX(41, 44, 0, 13, S);
		o.letreiro(28, 2, 18, N, "Recepção", "", "", "");
		// Fundos do térreo: farmácia, laboratório, cozinha e lavanderia.
		String[] fundos = {"Farmácia", "Laboratório", "Cozinha", "Lavanderia"};
		int[][] sf = {{3, 14}, {16, 20}, {26, 31}, {33, 44}};
		for (int k = 0; k < 4; k++)
			for (int f : new int[]{0, 4}) {
				int xm = (sf[k][0] + sf[k][1]) / 2;
				o.porta(xm, f, 20, N);
				o.letreiro(xm + 1, f + 2, 19, S, f == 0 ? fundos[k] : new String[]{"Fisioterapia", "Raios X", "Vacinas", "Administração"}[k], "", "", "");
				o.mesa(sf[k][0] + 1, f, 24, Math.min(sf[k][1] - 1, sf[k][0] + 5), 24);
				for (int x = sf[k][0]; x <= sf[k][1]; x += 2)
					p.b(x, f + 1, 28, f == 0 ? switch (k) {
						case 0 -> Blocks.CHISELED_BOOKSHELF.defaultBlockState();
						case 1 -> Blocks.BREWING_STAND.defaultBlockState();
						case 2 -> virado(Blocks.SMOKER, S);
						default -> x % 4 == 1 ? Plantas.caldeiraoCheio() : Blocks.WHITE_WOOL.defaultBlockState();
					} : switch (k) {
						case 0 -> Blocks.CYAN_WOOL.defaultBlockState();
						case 1 -> Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
						case 2 -> Blocks.WHITE_CONCRETE.defaultBlockState();
						default -> Blocks.BOOKSHELF.defaultBlockState();
					});
			}
		// Passagem atrás da escada, usada como depósito de cada andar do embasamento.
		for (int f : new int[]{0, 4}) {
			o.porta(21, f, 26, W);
			o.b(23, f + 1, 28, Blocks.BARREL);
			o.b(24, f + 1, 28, Blocks.BARREL);
		}
		// 1º andar: internação infantil, espera e maternidade na frente.
		o.porta(10, 4, 17, S);
		o.porta(23, 4, 17, S);
		o.porta(38, 4, 17, S);
		o.leitos(4, 13, 4, 7, S, Blocks.YELLOW_BED);
		o.caixa(5, 5, 10, 12, 5, 13, Blocks.LIME_CARPET);
		o.b(4, 5, 12, Blocks.NOTE_BLOCK);
		o.b(4, 5, 13, Blocks.BOOKSHELF);
		o.letreiro(11, 6, 18, N, "Pediatria", "", "", "");
		for (int z : new int[]{8, 11})
			o.cadeirasX(18, 28, 4, z, N);
		o.planta(17, 4, 6);
		o.planta(30, 4, 6);
		o.letreiro(24, 6, 18, N, "Espera das", "famílias", "", "");
		o.leitos(34, 43, 4, 7, S, Blocks.PINK_BED);
		o.computador(34, 4, 13, S);
		for (int x = 38; x <= 43; x += 2)
			o.b(x, 5, 13, Blocks.WHITE_WOOL);
		o.letreiro(39, 6, 18, N, "Maternidade", "", "", "");

		o.pessoa("agente_saude", "Recepcionista", 24, 1, 15);
		o.pessoa("agente_saude", "Enfermeira", 9, 1, 11);
		o.pessoa("agente_saude", "Médico", 36, 1, 9);
		o.pessoa("agente_saude", "Médica", 12, 9, 18);
		o.pessoa("agente_saude", "Enfermeiro", 30, 13, 18);
		o.pessoa("visitante", "Visitante", 28, 1, 11);
	}

	/** Andar de internação do bloco alto: quatro quartos na frente e, atrás, posto, sala de estar e serviços. */
	private static void alaHospital(Obra o, int f, int i) {
		PecaEspirita p = o.p;
		String[] nomes = {"Clínica médica", "Cirurgia", "Cuidados", "Recuperação", "Internação"};
		Block cama = i % 2 == 0 ? Blocks.WHITE_BED : Blocks.LIGHT_BLUE_BED;
		int[][] frente = {{9, 15}, {17, 23}, {25, 31}, {33, 38}};
		for (int[] s : frente) {
			o.porta(s[0] + 3, f, 17, S);
			o.leitos(s[0], s[1], f, 14, S, cama);
			o.b(s[0], f + 1, 16, Blocks.SMOOTH_QUARTZ);
		}
		o.letreiro(13, f + 2, 18, N, nomes[i % nomes.length], (i + 1) + "º pavimento", "", "");
		int[][] fundo = {{9, 14}, {16, 20}, {26, 31}, {33, 38}};
		for (int[] s : fundo)
			o.porta((s[0] + s[1]) / 2, f, 20, N);
		o.computador(10, f, 23, S); // posto de enfermagem
		o.computador(13, f, 23, S);
		o.armario(9, f, 26);
		o.armario(10, f, 26);
		p.b(14, f + 1, 26, Plantas.caldeiraoCheio());
		o.letreiro(12, f + 2, 19, S, "Posto de", "enfermagem", "", "");
		for (int z = 23; z <= 25; z++) // sala de estar dos pacientes
			p.b(16, f + 1, z, escada(o.sofa(i), W));
		o.tv(20, f, 22);
		o.mesaPosta(27, 30, f, 24);
		p.jarraAgua(31, f + 1, 26);
		o.leitos(33, 38, f, 25, N, cama);
		o.porta(21, f, 25, W);
		o.b(24, f + 1, 26, Blocks.WHITE_WOOL);
	}
}
