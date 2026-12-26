package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;

import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.conectado;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.escada;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.lajeCima;

/** Sobrado com loja, galeria comercial e estacionamento (regras em {@link PlantasMetropole}). */
final class PlantasMetropoleComercio {
	private static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;

	private PlantasMetropoleComercio() {
	}

	// ================================================================== sobrado com loja

	static void sobradoLoja(Obra o) {
		PecaEspirita p = o.p;
		int tipo = o.sorte(52, Obra.TIPOS_LOJA), frente = o.sorte(20, 3);
		o.terreno(Blocks.STONE_BRICKS);
		o.andar(1, 2, 14, 11, 0, 4, Blocks.TERRACOTTA, o.parede);
		o.andar(1, 2, 14, 11, 4, 4, p.estilo().piso, o.parede);
		o.paredes(1, 2, 14, 11, 4, 4, o.claro);
		for (int x : new int[]{1, 10, 14}) // pilastras
			o.caixa(x, 1, 2, x, 7, 2, o.claro);
		o.divisa(10, 3, 10, 10, 0, 4);
		o.divisa(10, 3, 10, 10, 4, 4);

		// Loja embaixo.
		o.vx(3, 6, 1, 3, 2);
		o.porta(8, 0, 2, S);
		o.loja(2, 3, 9, 10, 0, tipo);
		o.toldo(2, 9, 3, 1, 0);
		o.letreiro(10, 2, 1, S, o.nomeLoja(tipo));
		o.pendente(4, 0, 5);
		o.pendente(7, 0, 9);
		// Entrada da casa e escada.
		o.porta(12, 0, 2, S);
		o.letreiro(13, 2, 1, S, "nº " + (10 + o.sorte(51, 480)), "", "", "");
		o.pendente(12, 0, 4);
		o.escadaria(11, 7, 0, 4, 1);
		p.b(12, 5, 11, Blocks.AIR.defaultBlockState());
		o.caixa(12, 5, 11, 12, 7, 11, o.parede);
		o.vx(12, 12, 6, 7, 11);
		// Porta da loja para o quintal, ao lado do estoque.
		p.ar(8, 1, 10, 9, 2, 10);
		o.porta(9, 0, 11, N);

		// Casa em cima: sala, dois quartos e cozinha.
		o.divisa(2, 7, 9, 7, 4, 4);
		o.divisa(6, 8, 6, 10, 4, 4);
		o.porta(10, 4, 5, W);
		o.porta(4, 4, 7, S);
		o.porta(8, 4, 7, S);
		o.tv(2, 4, 4);
		p.b(4, 5, 4, escada(o.sofa(0), E));
		p.b(4, 5, 5, escada(o.sofa(0), E));
		o.mesaPosta(7, 8, 4, 4);
		p.cama(2, 5, 9, o.cama(0), N);
		p.cama(5, 5, 9, o.cama(1), N);
		o.cozinha(9, 4, 9, W);
		o.b(7, 5, 10, Blocks.BARREL);
		o.b(13, 5, 3, Blocks.BOOKSHELF);
		o.planta(11, 4, 3);
		o.pendente(5, 4, 4);
		o.pendente(4, 4, 9);
		o.pendente(8, 4, 9);
		o.pendente(12, 4, 5);
		o.vx(3, 4, 6, 7, 11);
		o.vx(8, 8, 6, 7, 11);
		o.vz(1, 5, 5, 6, 7);
		o.vz(1, 9, 9, 6, 7);
		o.vz(14, 5, 5, 6, 7);

		switch (frente) {
			case 0 -> { // sacada com gradil e telhado de barro
				o.caixa(2, 4, 0, 9, 4, 1, o.claro);
				o.gradeX(2, 9, 5, 0, Blocks.IRON_BARS);
				o.p.b(2, 5, 1, conectado(Blocks.IRON_BARS, false));
				o.p.b(9, 5, 1, conectado(Blocks.IRON_BARS, false));
				o.vx(3, 4, 6, 7, 2);
				o.vx(8, 8, 6, 7, 2);
				o.porta(6, 4, 2, S);
				o.vx(12, 12, 6, 7, 2);
				PlantasLocais.telhadoBaixo(p, 1, 2, 14, 11, 7, Blocks.BRICK_SLAB);
			}
			case 1 -> { // platibanda trabalhada, como nos sobrados antigos
				for (int x : new int[]{3, 6, 8, 12}) {
					o.vx(x, x, 5, 7, 2);
					o.p.caixa(x, 5, 1, x, 5, 1, conectado(Blocks.IRON_BARS, true));
				}
				o.caixa(1, 8, 2, 14, 8, 11, Blocks.SMOOTH_STONE);
				o.p.caixa(1, 8, 1, 14, 8, 1, lajeCima(Blocks.SMOOTH_STONE_SLAB));
				o.platibanda(1, 2, 14, 11, 9, o.parede);
				o.caixa(3, 10, 2, 12, 10, 2, o.parede);
				o.caixa(6, 11, 2, 9, 11, 2, o.claro);
				o.caixa(7, 10, 2, 8, 10, 2, o.detalhe);
				o.caixaDagua(10, 9, 7);
			}
			default -> { // caixa moderna com janela larga e pingadeira
				o.vx(2, 8, 6, 7, 2);
				o.caixa(2, 5, 2, 9, 5, 2, o.detalhe);
				o.vx(12, 12, 5, 7, 2);
				o.caixa(1, 8, 1, 14, 8, 11, o.claro);
				o.platibanda(1, 2, 14, 11, 9, o.claro);
				o.solar(3, 6, 9, 5);
				o.caixaDagua(10, 9, 7);
			}
		}
		// Quintal com varal, horta de vaso e muro.
		o.caixa(0, 1, 12, 0, 2, 15, o.claro);
		o.caixa(15, 1, 12, 15, 2, 15, o.claro);
		o.caixa(0, 1, 15, 15, 2, 15, o.claro);
		o.canteiro(1, 14, 5, 14, true);
		for (int x : new int[]{10, 14})
			o.caixa(x, 1, 13, x, 2, 13, p.estilo().cerca);
		o.gradeX(11, 13, 2, 13, p.estilo().cerca);
		p.lanterna(7, 1, 14, false);

		o.pessoa("comerciante", "Comerciante", 5, 1, 9);
		o.pessoa("morador", null, 6, 5, 3);
	}

	// ================================================================== galeria comercial

	static void galeria(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.SMOOTH_STONE);
		for (int f : new int[]{0, 6})
			o.andar(1, 1, 30, 30, f, 6, f == 0 ? Blocks.POLISHED_DIORITE : Blocks.SMOOTH_STONE, o.parede);
		o.caixa(1, 12, 1, 30, 12, 30, Blocks.SMOOTH_STONE);
		o.paredes(1, 1, 30, 30, 12, 13, o.claro);
		// Passeio central de 10 de largura, vazado no andar de cima, com claraboia.
		int[] cortes = {8, 15, 22};
		for (int f : new int[]{0, 6}) {
			o.divisa(10, 2, 10, 29, f, 6);
			o.divisa(21, 2, 21, 29, f, 6);
			for (int z : cortes) {
				o.divisa(2, z, 9, z, f, 6);
				o.divisa(22, z, 29, z, f, 6);
			}
		}
		p.ar(14, 6, 5, 17, 6, 11);
		p.ar(14, 6, 15, 17, 6, 21);
		for (int x : new int[]{13, 18}) {
			o.gradeZ(x, 7, 5, 11, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
			o.gradeZ(x, 7, 15, 21, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
		}
		for (int z : new int[]{4, 12, 14, 22})
			o.gradeX(14, 17, 7, z, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
		p.ar(13, 12, 4, 18, 12, 22);
		o.paredes(13, 4, 18, 22, 12, 13, o.claro);
		for (int k = 0; k < 3; k++) { // abóbada de vidro
			o.caixa(13 + k, 14 + k, 4, 13 + k, 14 + k, 22, k == 2 ? Blocks.GLASS : o.vidro);
			o.caixa(18 - k, 14 + k, 4, 18 - k, 14 + k, 22, k == 2 ? Blocks.GLASS : o.vidro);
			if (k < 2)
				for (int z : new int[]{4, 22})
					o.caixa(14 + k, 14 + k, z, 17 - k, 14 + k, z, o.vidro);
		}
		// Bocas da galeria: frente aberta, com portal, e saída nos fundos.
		p.ar(12, 1, 1, 19, 4, 1);
		o.caixa(11, 1, 0, 11, 11, 0, o.detalhe);
		o.caixa(20, 1, 0, 20, 11, 0, o.detalhe);
		o.caixa(11, 12, 0, 20, 12, 0, o.detalhe);
		o.caixa(12, 7, 1, 19, 11, 1, o.vidro);
		o.caixa(12, 5, 0, 19, 6, 0, o.claro);
		o.letreiro(10, 3, 0, S, "Galeria", o.um(50, PlantasMetropole.NOMES), "lojas e", "alimentação");
		o.porta(12, 0, 30, N);
		o.porta(19, 0, 30, N);
		// Escadaria no fundo do passeio.
		for (int f : new int[]{0, 6}) {
			o.divisa(13, 25, 13, 29, f, 6);
			o.divisa(17, 25, 17, 29, f, 6);
			o.divisa(13, 29, 17, 29, f, 6);
		}
		o.escadaria(14, 24, 0, 6, 1);
		// Dezesseis pontos: oito embaixo, oito em cima, com vitrine para o passeio.
		int[][] vaos = {{2, 7}, {9, 14}, {16, 21}, {23, 29}};
		int t = o.sorte(52, Obra.TIPOS_LOJA);
		for (int f : new int[]{0, 6})
			for (int k = 0; k < 4; k++)
				for (int lado = 0; lado < 2; lado++) {
					int za = vaos[k][0], zb = vaos[k][1], zm = (za + zb) / 2, x = lado == 0 ? 10 : 21;
					Direction fora = lado == 0 ? E : W;
					t = (t + 3) % Obra.TIPOS_LOJA;
					o.vz(x, za + 1, zb - 1, f + 1, f + 3);
					o.caixa(x, f + 4, za, x, f + 4, zb, o.detalhe);
					o.porta(x, f, zm, fora);
					o.b(x, f + 3, zm, o.detalhe);
					o.letreiro(lado == 0 ? 11 : 20, f + 3, zm, fora, o.nomeLoja(t));
					lojaLateral(o, lado == 0 ? 2 : 22, za, zb, f, t, lado == 0);
				}
		// Vitrines para a rua, no térreo e em cima.
		for (int x0 : new int[]{3, 23}) {
			o.vx(x0, x0 + 5, 2, 4, 1);
			o.vx(x0, x0 + 5, 8, 10, 1);
			o.toldo(x0 - 1, x0 + 6, 5, 0, x0);
		}
		for (int x : new int[]{1, 30})
			for (int z : new int[]{4, 11, 18, 26})
				o.vz(x, z, z + 1, 8, 10);
		// Passeio: bancos, plantas e luz.
		for (int z : new int[]{8, 19}) {
			o.caixa(15, 1, z, 16, 1, z + 1, Blocks.MOSS_BLOCK);
			o.caixa(15, 2, z, 16, 2, z + 1, Blocks.FLOWERING_AZALEA);
			o.bancoZ(14, 0, z, z + 1, E);
			o.bancoZ(17, 0, z, z + 1, W);
		}
		for (int z : new int[]{3, 9, 13, 17, 24, 28})
			for (int x : new int[]{11, 20}) {
				o.luz(x, 6, z);
				o.luz(x, 12, z);
			}
		for (int z : new int[]{7, 13, 19})
			o.luz(13, 13, z);
		// Cobertura técnica.
		o.caixaDagua(24, 13, 24);
		o.solar(3, 9, 13, 8);
		o.solar(3, 9, 13, 14);
		o.solar(22, 28, 13, 8);

		p.b(15, 1, 14, net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio.CAIXA_ELETRONICO.get().defaultBlockState().setValue(net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado.FACING, N));
		p.b(16, 1, 14, net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio.CAIXA_ELETRONICO.get().defaultBlockState().setValue(net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado.FACING, N));
		o.pessoa("comerciante", "Comerciante", 7, 1, 11);
		o.pessoa("morador", null, 12, 7, 13);
	}

	/** Loja com a porta de lado (parede x = 10 ou 21), 8 de largura, de z0 a z1: gôndolas ao longo da parede externa e balcão. */
	private static void lojaLateral(Obra o, int x0, int z0, int z1, int f, int tipo, boolean oeste) {
		PecaEspirita p = o.p;
		Block[] g = switch (tipo) {
			case 0, 5 -> new Block[]{Blocks.SMOKER, Blocks.BARREL, Blocks.WHITE_CONCRETE};
			case 1 -> new Block[]{Blocks.WHITE_TERRACOTTA, Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.LIME_TERRACOTTA};
			case 2, 7 -> new Block[]{Blocks.BOOKSHELF, Blocks.CHISELED_BOOKSHELF, Blocks.BOOKSHELF};
			case 6 -> new Block[]{Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.YELLOW_WOOL};
			case 8 -> new Block[]{Blocks.MOSS_BLOCK, Blocks.FLOWERING_AZALEA, Blocks.BARREL};
			default -> new Block[]{Blocks.BARREL, Blocks.CRAFTING_TABLE, Blocks.STRIPPED_OAK_WOOD};
		};
		int xf = oeste ? x0 : x0 + 7, d = oeste ? 1 : -1;
		for (int z = z0; z <= z1; z++) {
			o.b(xf, f + 1, z, g[z % 3]);
			if (g[z % 3] != Blocks.MOSS_BLOCK)
				o.b(xf, f + 2, z, g[(z + 1) % 3] == Blocks.FLOWERING_AZALEA ? Blocks.BARREL : g[(z + 1) % 3]);
		}
		o.caixa(xf + 2 * d, f + 1, z0, xf + 2 * d, f + 1, z1 - 1, tipo == 0 || tipo == 5 ? Blocks.SMOOTH_QUARTZ : Blocks.STRIPPED_SPRUCE_WOOD);
		if (tipo == 0 || tipo == 5) {
			p.b(xf + 5 * d, f + 1, z0, lajeCima(p.estilo().laje));
			o.cadeira(xf + 5 * d, f, z0 + 1, N);
			p.b(xf + 5 * d, f + 1, z1, lajeCima(p.estilo().laje));
			o.cadeira(xf + 5 * d, f, z1 - 1, S);
		} else {
			o.caixa(xf + 4 * d, f + 1, z0, xf + 5 * d, f + 1, z0, g[0]);
			o.caixa(xf + 4 * d, f + 1, z1, xf + 5 * d, f + 1, z1, g[2] == Blocks.FLOWERING_AZALEA ? g[0] : g[2]);
		}
		o.luz(xf + 3 * d, f + 6, (z0 + z1) / 2);
	}

	// ================================================================== estacionamento com um piso elevado

	static void estacionamento(Obra o) {
		PecaEspirita p = o.p;
		o.terreno(Blocks.GRAY_CONCRETE);
		// Piso de cima (y = 4) sobre pilares, com a rampa em x 11..14 subindo para o fundo.
		o.caixa(0, 4, 2, 15, 4, 15, Blocks.LIGHT_GRAY_CONCRETE);
		p.ar(11, 4, 3, 14, 4, 10);
		for (int x : new int[]{0, 5, 10, 15})
			for (int z : new int[]{2, 9, 15})
				o.caixa(x, 1, z, x, 3, z, o.claro);
		for (int k = 0; k < 8; k++) {
			int z = 3 + k, y = 1 + k / 2;
			if (k > 1)
				o.caixa(11, 1, z, 14, y - 1, z, Blocks.SMOOTH_STONE);
			p.caixa(11, y, z, 14, y, z, k % 2 == 0 ? Blocks.SMOOTH_STONE_SLAB.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
			for (int x : new int[]{10, 15})
				o.caixa(x, 1, z, x, y + 1, z, o.detalhe);
		}
		// Guarda-corpo do piso de cima.
		o.paredes(0, 2, 15, 15, 4, 5, o.claro);
		o.caixa(11, 5, 2, 14, 5, 2, o.claro);
		o.gradeX(0, 15, 6, 2, Blocks.IRON_BARS);
		o.gradeX(0, 15, 6, 15, Blocks.IRON_BARS);
		o.gradeZ(0, 6, 3, 14, Blocks.IRON_BARS);
		o.gradeZ(15, 6, 3, 14, Blocks.IRON_BARS);
		o.caixa(10, 5, 3, 10, 5, 10, o.detalhe);
		// Vagas pintadas nos dois pisos.
		for (int x : new int[]{1, 4, 7}) {
			o.caixa(x, 0, 11, x, 0, 14, Blocks.WHITE_CONCRETE);
			o.caixa(x, 4, 11, x, 4, 14, Blocks.WHITE_CONCRETE);
			o.caixa(x, 4, 3, x, 4, 5, Blocks.WHITE_CONCRETE);
		}
		o.caixa(2, 0, 12, 3, 0, 13, Blocks.BLUE_CONCRETE); // vaga reservada
		o.b(2, 0, 13, Blocks.WHITE_CONCRETE);
		// Cabine e cancela.
		o.paredes(1, 3, 4, 6, 1, 3, o.claro);
		o.vx(2, 3, 2, 3, 3);
		o.porta(4, 0, 5, E);
		p.b(2, 1, 4, lajeCima(p.estilo().laje));
		o.cadeira(3, 0, 4, N);
		p.lanterna(2, 3, 5, true);
		o.caixa(6, 1, 1, 6, 1, 1, Blocks.POLISHED_DEEPSLATE);
		o.letreiro(5, 2, 1, S, "Estacionamento", "Entrada pela", "direita", "Devagar!");
		for (int x : new int[]{3, 8})
			for (int z : new int[]{9, 13})
				o.luz(x, 4, z);
		p.lanterna(6, 2, 1, false);
		for (int[] c : new int[][]{{1, 3}, {1, 14}, {9, 14}, {14, 14}, {9, 3}})
			p.lanterna(c[0], 5, c[1], false);
		o.pessoa("morador", "Vigia", 6, 1, 7);
	}
}
