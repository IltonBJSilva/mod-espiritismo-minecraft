package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Setor;

import static net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas.*;

/**
 * Os seis Ministérios (91 de fachada × 45 de fundo: corpo central de 37 × 27, duas alas com torre, bloco alto atrás e
 * pátio na frente). Mesmo porte, identidades diferentes: cor dos vidros, da faixa e
 * dos estandartes, e uma coroa própria no telhado (lanternim, cúpula, torre de antena, colunata com frontão, agulhas
 * gêmeas, grande cúpula dourada). Dentro: salão central e duas salas laterais com função e placas.
 */
final class PecasMinisterios {
	private PecasMinisterios() {
	}

	static Estilo estilo(Setor s) {
		return switch (s) {
			case REGENERACAO -> new Estilo(TIJOLO_QUARTZO, DIORITO, Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState(), VIDRO, QUARTZO_LISO, ChatFormatting.DARK_BLUE);
			case AUXILIO -> new Estilo(TIJOLO_QUARTZO, DIORITO, Blocks.LIME_TERRACOTTA.defaultBlockState(), Blocks.LIME_STAINED_GLASS.defaultBlockState(), QUARTZO_LISO, ChatFormatting.DARK_GREEN);
			case COMUNICACAO -> new Estilo(TIJOLO_QUARTZO, DIORITO, Blocks.YELLOW_TERRACOTTA.defaultBlockState(), Blocks.YELLOW_STAINED_GLASS.defaultBlockState(), QUARTZO_LISO,
					ChatFormatting.GOLD);
			case ESCLARECIMENTO -> new Estilo(TIJOLO_QUARTZO, DIORITO, PRISMARINE_ESCURO, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), QUARTZO_LISO, ChatFormatting.DARK_AQUA);
			case ELEVACAO -> new Estilo(TIJOLO_QUARTZO, DIORITO, Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.MAGENTA_STAINED_GLASS.defaultBlockState(), QUARTZO_LISO,
					ChatFormatting.DARK_PURPLE);
			case UNIAO_DIVINA -> new Estilo(QUARTZO_LISO, CALCITA, CINZELADO, VIDRO_BRANCO, QUARTZO_LISO, ChatFormatting.DARK_BLUE);
		};
	}

	static int altura(Setor s) {
		return s == Setor.UNIAO_DIVINA ? 11 : 8;
	}

	static void ministerio(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		Setor s = e.setor();
		Estilo est = estilo(s);
		int alt = altura(s), topo = 1 + alt;
		piso(q, -18, -13, 18, 13, 0, QUARTZO_LISO, CALCITA);
		corpo(q, -18, -13, 18, 13, 1, alt, est, true);
		if (s == Setor.REGENERACAO)
			portico(q, 13, 1, 2, 4, est, "Ministério da", "Regeneração", "Câmaras de", "Retificação");
		else
			portico(q, 13, 1, 2, 4, est, s.linha1, s.linha2, "", "");
		for (int sx : new int[]{-1, 1}) {
			q.s(sx * 4, 5, 14, PecasCentro.estandarte(s, Direction.SOUTH));
			q.s(sx * 8, 5, 14, PecasCentro.estandarte(s, Direction.SOUTH));
		}
		// Divisórias das salas laterais (parede baixa, vidro em cima, passagem de 3 no meio).
		if (s != Setor.UNIAO_DIVINA)
			for (int sx : new int[]{-1, 1})
				for (int z = -12; z <= 12; z++)
					for (int y = 1; y < topo; y++) {
						boolean vao = Math.abs(z) <= 1 && y <= 3;
						q.s(sx * 11, y, z, vao ? AR : (z % 4 == 0 || y == 1 || y == topo - 1) ? est.parede() : est.vidro());
					}
		alas(q, s, est);
		blocoAlto(q, s, est);
		patio(q, s, est);
		coroa(q, s, est, topo);
		switch (s) {
			case REGENERACAO -> camaras(q, est);
			case AUXILIO -> auxilio(q, est);
			case COMUNICACAO -> comunicacao(q, est);
			case ESCLARECIMENTO -> esclarecimento(q, est);
			case ELEVACAO -> elevacao(q, est);
			case UNIAO_DIVINA -> uniaoDivina(q, est);
		}
		l.finalizar();
	}

	// ================================================================ Alas, bloco alto e pátio

	private static void alas(Quadro q, Setor s, Estilo est) {
		for (int sx : new int[]{-1, 1}) {
			int x0 = sx > 0 ? 20 : -44, x1 = sx > 0 ? 44 : -20;
			piso(q, x0, -11, x1, 11, 0, QUARTZO_LISO, CALCITA);
			corpo(q, x0, -11, x1, 11, 1, 13, est, true);
			// Pavimento de cima, aberto no meio.
			for (int x = x0 + 1; x < x1; x++)
				for (int z = -10; z <= 10; z++) {
					boolean vao = Math.abs(x - sx * 32) <= 5 && Math.abs(z) <= 4, beira = Math.abs(x - sx * 32) <= 6 && Math.abs(z) <= 5 && !vao;
					if (!vao)
						q.s(x, 7, z, beira ? CINZELADO : Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0 ? LANTERNA_MAR : QUARTZO_LISO);
					if (beira)
						q.s(x, 8, z, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
				}
			escadaReta(q, sx * 24, 1, sx > 0 ? -9 : 8, sx > 0 ? Direction.EAST : Direction.WEST, 7, 2);
			// Passagem do corpo central para a ala.
			for (int x = 18; x <= 20; x++)
				for (int z = -2; z <= 2; z++)
					for (int y = 0; y <= 4; y++)
						q.s(sx * x, y, z, y == 0 ? CALCITA : Math.abs(z) == 2 || y == 4 ? PILAR : AR);
			// Fonte interna e bancos em volta; vasos e estantes nas paredes.
			espelho(q, Math.min(sx * 30, sx * 34), -2, Math.max(sx * 30, sx * 34), 2, 0);
			for (int z : new int[]{-5, 5})
				q.banco(sx * 32 - 2, 1, z, Direction.EAST, 5, z > 0 ? Direction.NORTH : Direction.SOUTH);
			for (int y : new int[]{1, 8})
				for (int z = -7; z <= 7; z++)
					if (z % 4 != 0 && Math.abs(z) > 1)
						for (int h = 0; h < 2; h++)
							q.s(sx * 43, y + h, z, ESTANTE);
			vaso(q, sx * 43, 1, 0, sx + 3);
			vaso(q, sx * 43, 8, 0, sx + 4);
			q.placa(sx * 21, 3, sx * 4, sx > 0 ? Direction.EAST : Direction.WEST, est.cor(), "Ala de serviço", s.linha2, sx > 0 ? "(direita)" : "(esquerda)", "");
			coroaDaAla(q, s, est, sx);
		}
	}

	/**
	 * O que se vê de longe sobre cada ala. As silhuetas (pirâmides de vidro, cúpula em meia-lua, galeria de arcos de vidro,
	 * painel rendilhado, torres com cúpula) seguem a ideia dos Ministérios do filme; as formas e medidas são do jogo.
	 */
	private static void coroaDaAla(Quadro q, Setor s, Estilo est, int sx) {
		int c = sx * 32;
		switch (s) {
			case UNIAO_DIVINA -> { // uma pirâmide alta de vidro e outra menor ao lado
				int raio = sx > 0 ? 9 : 6, passo = sx > 0 ? 3 : 2;
				for (int h = 0; h < (raio + 1) * passo; h++) {
					int r = raio - h / passo;
					for (int x = -r; x <= r; x++)
						for (int z = -r; z <= r; z++)
							if (Math.max(Math.abs(x), Math.abs(z)) == r)
								q.s(c + x, 15 + h, z, Math.abs(x) == Math.abs(z) || h == 0 ? QUARTZO_LISO : h % (2 * passo) == 0 ? CINZELADO : VIDRO);
				}
				q.s(c, 15, 0, LUZ);
				q.s(c, 15 + (raio + 1) * passo, 0, Blocks.END_ROD.defaultBlockState());
			}
			case ELEVACAO -> { // cúpula de vidro em meia-lua
				q.anel(c, 15, 0, 10, CINZELADO);
				q.cupula(c, 16, 0, 10, VIDRO, est.vidro());
				q.s(c, 15, 0, LUZ);
				q.s(c, 27, 0, Blocks.END_ROD.defaultBlockState());
			}
			case COMUNICACAO -> { // galeria de arcos de vidro
				for (int x = c - 11; x <= c + 11; x++)
					for (int z = -8; z <= 8; z++) {
						double d = Math.sqrt(z * z);
						int h = (int) Math.round(Math.sqrt(Math.max(0, 8.4 * 8.4 - d * d)));
						int h2 = (int) Math.round(Math.sqrt(Math.max(0, 8.4 * 8.4 - (d + 1) * (d + 1))));
						boolean nervura = Math.floorMod(x - c + 11, 4) == 3, ponta = Math.abs(x - c) == 11;
						for (int y = ponta ? 0 : Math.min(h, h2 + (h2 < h ? 1 : 0)); y <= h; y++)
							q.s(x, 15 + y, z, nervura || y == h && ponta ? QUARTZO_LISO : z == 0 ? est.vidro() : VIDRO);
					}
				q.s(c, 15, 0, LUZ);
			}
			case ESCLARECIMENTO -> { // bloco baixo e horizontal com painel rendilhado
				for (int x = c - 12; x <= c + 12; x++)
					for (int z : new int[]{-11, 11})
						for (int h = 0; h < 7; h++) {
							int a = Math.floorMod(x - c, 6), b = h % 6;
							boolean renda = a == b || a == (6 - b) % 6 || h == 0 || h == 6 || Math.abs(x - c) == 12;
							q.s(x, 15 + h, z, renda ? QUARTZO_LISO : est.vidro());
						}
				q.caixa(c - 9, 15, -7, c + 9, 15, 7, GRAMA);
				for (int x = -8; x <= 8; x++)
					for (int z = -6; z <= 6; z++)
						if ((x + z) % 2 == 0)
							q.planta(c + x, 16, z, florDeCor(z % 4 == 0 ? BRANCO : AZUL, x));
			}
			default -> { // torre redonda com cúpula
				q.tamborJanelas(sx * 32, 15, 34, 0, 6, est.parede(), est.vidro(), 8, 17, 32);
				q.anel(sx * 32, 24, 0, 6, est.faixa());
				q.anel(sx * 32, 34, 0, 6, CINZELADO);
				q.disco(sx * 32, 24, 0, 5, QUARTZO_LISO);
				q.s(sx * 32, 25, 0, LUZ);
				q.anel(sx * 32, 35, 0, 7, QUARTZO_LISO);
				q.cupula(sx * 32, 35, 0, 6, s == Setor.UNIAO_DIVINA ? QUARTZO_LISO : COBRE, est.vidro());
				q.s(sx * 32, 42, 0, OURO);
				q.s(sx * 32, 43, 0, Blocks.END_ROD.defaultBlockState());
			}
		}
	}

	/** Bloco alto atrás do corpo central: cinco pavimentos de gabinetes, com entrada pelas alas. */
	private static void blocoAlto(Quadro q, Setor s, Estilo est) {
		int alt = s == Setor.UNIAO_DIVINA || s == Setor.ELEVACAO ? 36 : 30;
		piso(q, -30, -22, 30, -14, 0, QUARTZO_LISO, CALCITA);
		corpo(q, -30, -22, 30, -14, 1, alt, est, true);
		int k = 0;
		for (int y = 7; y < alt; y += 6, k++) {
			for (int x = -29; x <= 29; x++)
				for (int z = -21; z <= -15; z++)
					q.s(x, y, z, Math.floorMod(x, 6) == 0 && z == -18 ? LANTERNA_MAR : QUARTZO_LISO);
			for (int x = -30; x <= 30; x++)
				for (int z : new int[]{-22, -14})
					q.s(x, y, z, est.faixa());
		}
		k = 0;
		for (int y = 1; y + 6 < alt; y += 6, k++) {
			int sx = k % 2 == 0 ? 1 : -1;
			escadaReta(q, sx * 3, y, -21, sx > 0 ? Direction.EAST : Direction.WEST, 6, 2);
			for (int x : new int[]{-20, -14, 14, 20}) {
				q.s(x, y, -20, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
				q.s(x + 1, y, -20, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
				q.banco(x, y, -19, Direction.EAST, 2, Direction.NORTH);
			}
			for (int x : new int[]{-27, -26, 26, 27})
				for (int h = 0; h < 3; h++)
					q.s(x, y + h, -21, ESTANTE);
		}
		for (int x = -6; x <= 6; x++)
			for (int h = 1; h <= 6 - Math.abs(x) / 2; h++)
				q.s(x, 1 + alt + h, -14, x == 0 ? LUZ : Math.abs(x) % 2 == 0 ? PILAR : est.faixa());
		// Corredores fechados entre as alas e o bloco.
		for (int sx : new int[]{-1, 1})
			for (int x = 24; x <= 28; x++)
				for (int z = -14; z <= -11; z++)
					for (int y = 0; y <= 4; y++)
						q.s(sx * x, y, z, y == 0 ? CALCITA : x == 24 || x == 28 || y == 4 ? est.parede() : AR);
	}

	/** Pátio de honra: piso claro, dois espelhos d'água, canteiros e postes. */
	private static void patio(Quadro q, Setor s, Estilo est) {
		for (int x = -44; x <= 44; x++)
			for (int z = 16; z <= 22; z++)
				q.s(x, 0, z, z == 22 || Math.abs(x) == 44 ? CINZELADO : Math.abs(x) <= 1 ? PRISMARINE : ((x + z) & 1) == 0 ? QUARTZO_LISO : CALCITA);
		int[] cores = {LILAS, BRANCO, AMARELO, AZUL, ROSA, BRANCO};
		for (int sx : new int[]{-1, 1}) {
			espelho(q, Math.min(sx * 8, sx * 20), 17, Math.max(sx * 8, sx * 20), 20, 0);
			for (int x = 20; x <= 43; x++)
				for (int z = 12; z <= 15; z++) {
					q.s(sx * x, 0, z, GRAMA);
					if (z > 12)
						q.planta(sx * x, 1, z, florDeCor(z == 14 ? BRANCO : cores[s.ordinal()], x));
				}
			for (int x : new int[]{6, 23, 42})
				poste(q.l, q.p(sx * x, 1, 21), 5);
			for (int x : new int[]{28, 35})
				q.banco(sx * x - 1, 1, 17, Direction.EAST, 3, Direction.SOUTH);
		}
	}

	// ================================================================ Coroas (identidade pela forma)

	private static void coroa(Quadro q, Setor s, Estilo est, int topo) {
		int y = topo + 1; // sobre o forro
		switch (s) {
			case REGENERACAO -> {
				// Lanternim comprido: a luz desce sobre os leitos.
				for (int x = -13; x <= 13; x++)
					for (int z = -3; z <= 3; z++) {
						boolean borda = Math.abs(x) == 13 || Math.abs(z) == 3;
						if (borda) {
							q.s(x, y, z, x % 4 == 1 || Math.abs(x) == 13 && Math.abs(z) == 3 ? PILAR : est.vidro());
							q.s(x, y + 1, z, x % 4 == 1 || Math.abs(x) == 13 && Math.abs(z) == 3 ? PILAR : est.vidro());
						} else
							q.s(x, topo, z, est.vidro());
						q.s(x, y + 2, z, borda ? QUARTZO_LISO : Math.abs(z) <= 1 ? VIDRO : COBRE_CORTADO);
					}
			}
			case AUXILIO -> {
				q.tamborJanelas(0, y, y + 2, 0, 7, TIJOLO_QUARTZO, est.vidro(), 8, y, y + 1);
				q.anel(0, y + 2, 0, 7, est.faixa());
				q.cupula(0, y + 3, 0, 7, COBRE, COBRE_CORTADO);
				q.s(0, y + 10, 0, OURO);
				q.s(0, y + 11, 0, Blocks.END_ROD.defaultBlockState());
				q.disco(0, topo, 0, 5, est.vidro());
			}
			case COMUNICACAO -> {
				// Torre de sinais com antena.
				for (int h = 0; h <= 13; h++)
					for (int x = -3; x <= 3; x++)
						for (int z = -3; z <= 3; z++) {
							boolean borda = Math.abs(x) == 3 || Math.abs(z) == 3;
							if (!borda)
								continue;
							boolean canto = Math.abs(x) == 3 && Math.abs(z) == 3;
							q.s(x, y + h, z, canto ? PILAR : h == 13 ? est.faixa() : (x == 0 || z == 0) && h >= 2 && h <= 11 ? est.vidro() : TIJOLO_QUARTZO);
						}
				q.caixa(-3, y + 14, -3, 3, y + 14, 3, QUARTZO_LISO);
				q.caixa(-1, y + 15, -1, 1, y + 15, 1, COBRE_CORTADO);
				q.s(0, y + 15, 0, LUZ);
				for (int h = 16; h <= 20; h++)
					q.s(0, y + h, 0, h == 16 ? OURO : Blocks.LIGHTNING_ROD.defaultBlockState());
				for (int[] c : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}})
					q.s(c[0], y + 15, c[1], Blocks.END_ROD.defaultBlockState());
			}
			case ESCLARECIMENTO -> {
				// Colunata na fachada e frontão em degraus.
				for (int x = -16; x <= 16; x += 4) {
					if (Math.abs(x) <= 4)
						continue;
					for (int h = 1; h < topo; h++)
						q.s(x, h, 15, PILAR);
					q.s(x, 0, 15, CINZELADO);
				}
				for (int x = -17; x <= 17; x++)
					for (int z = 14; z <= 15; z++)
						if (Math.abs(x) > 3 || z == 14)
							q.s(x, topo, z, z == 15 ? est.faixa() : QUARTZO_LISO);
				for (int k = 0; k <= 4; k++)
					for (int x = -16 + k * 4; x <= 16 - k * 4; x++)
						q.s(x, y + k, 13, k == 4 || Math.abs(x) == 16 - k * 4 ? CINZELADO : x == 0 ? LUZ : TIJOLO_QUARTZO);
			}
			case ELEVACAO -> {
				// Agulhas gêmeas.
				for (int sx : new int[]{-1, 1}) {
					q.tamborJanelas(sx * 13, y, y + 9, 8, 3, TIJOLO_QUARTZO, est.vidro(), 4, y + 2, y + 8);
					q.anel(sx * 13, y + 9, 8, 3, est.faixa());
					q.disco(sx * 13, y + 10, 8, 4, QUARTZO_LISO);
					q.cone(sx * 13, y + 11, 8, 3.2, 9, est.faixa());
					q.s(sx * 13, y + 20, 8, OURO);
					q.s(sx * 13, y + 21, 8, Blocks.END_ROD.defaultBlockState());
				}
				// Nave central mais alta, com vitral.
				for (int x = -6; x <= 6; x++)
					for (int z = -10; z <= 10; z++) {
						boolean borda = Math.abs(x) == 6 || Math.abs(z) == 10;
						if (borda)
							for (int h = 0; h <= 3; h++)
								q.s(x, y + h, z, (x + z) % 4 == 0 ? PILAR : h == 3 ? est.faixa() : est.vidro());
						else
							q.s(x, topo, z, AR);
						q.s(x, y + 4, z, borda ? QUARTZO_LISO : Math.abs(x) <= 1 ? est.vidro() : COBRE_CORTADO);
					}
			}
			case UNIAO_DIVINA -> {
				q.tamborJanelas(0, y, y + 3, 0, 10, QUARTZO_LISO, VIDRO, 12, y, y + 2);
				q.anel(0, y + 3, 0, 10, OURO);
				q.cupula(0, y + 4, 0, 10, QUARTZO_LISO, VIDRO);
				q.s(0, y + 14, 0, OURO);
				q.s(0, y + 15, 0, OURO);
				q.s(0, y + 16, 0, Blocks.END_ROD.defaultBlockState());
				// o salão se abre para a cúpula
				q.disco(0, topo, 0, 8, AR);
				for (int[] c : new int[][]{{-14, -9}, {14, -9}, {-14, 9}, {14, 9}}) {
					q.cupula(c[0], y, c[1], 3, COBRE, null);
					q.s(c[0], y + 4, c[1], OURO);
				}
			}
		}
	}

	// ================================================================ Interiores

	/** Placa dupla (título em cima, texto embaixo) numa pilastra da parede do fundo de uma sala lateral. */
	private static void placaSala(Quadro q, int sx, Estilo est, String[] titulo, String[] texto) {
		q.placa(sx * 17, 3, -4, sx > 0 ? Direction.WEST : Direction.EAST, est.cor(), titulo);
		q.placa(sx * 17, 2, -4, sx > 0 ? Direction.WEST : Direction.EAST, ChatFormatting.BLACK, texto);
	}

	private static void placaFundo(Quadro q, Estilo est, int x, String... linhas) {
		q.placa(x, 3, -12, Direction.SOUTH, est.cor(), linhas);
	}

	private static BlockState caldeirao() {
		return Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
	}

	/** Câmaras de Retificação (Ministério da Regeneração): onde o recém-chegado desperta. "chegada" = (0, 1, 3). */
	private static void camaras(Quadro q, Estilo est) {
		for (int z : new int[]{-9, -5, -1, 6, 10})
			for (int x : new int[]{-8, -4, 4, 8}) {
				q.cama(x, 1, z, Direction.NORTH, (x + z) % 8 == 0 ? Blocks.LIGHT_BLUE_BED : Blocks.WHITE_BED);
				if (x == -8 || x == 4)
					vaso(q, x + 2, 1, z - 1, x + z);
			}
		placaFundo(q, est, 0, "Câmaras de", "Retificação", "Aqui se refaz", "o recém-chegado");
		placaFundo(q, est, -4, "Repouso, água", "e prece: o", "Espírito se", "reequilibra");
		placaFundo(q, est, 4, "Ninguém chega", "aqui sozinho:", "foi amparado", "(Nosso Lar, 2-3)");
		// Sala de repouso (esquerda) e sala das águas (direita).
		for (int z : new int[]{-9, -5, 5, 9})
			q.cama(-15, 1, z, Direction.NORTH, Blocks.WHITE_BED);
		vaso(q, -13, 1, -11, 2);
		placaSala(q, -1, est, new String[]{"Sala de", "repouso", "", ""}, new String[]{"O sono", "reparador", "refaz as", "energias"});
		for (int z : new int[]{-10, -8, 8, 10})
			q.s(16, 1, z, caldeirao());
		for (int z = 4; z <= 6; z++)
			q.s(16, 1, z, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
		vaso(q, 16, 2, 5, 3);
		placaSala(q, 1, est, new String[]{"Sala das", "águas", "", ""}, new String[]{"Água e", "alimento leve", "para quem", "desperta"});
	}

	/** Ministério do Auxílio: o atril do planejamento reencarnatório fica em (0, 1, -4), virado para a porta. */
	private static void auxilio(Quadro q, Estilo est) {
		q.atril(0, 1, -4, Direction.SOUTH);
		for (int y = 1; y <= 3; y++)
			q.s(0, y, -6, y == 3 ? CINZELADO : TIJOLO_QUARTZO);
		q.placa(0, 3, -5, Direction.SOUTH, est.cor(), "Planejamento", "reencarnatório", "Clique no", "atril (púlpito)");
		q.placa(0, 2, -5, Direction.SOUTH, ChatFormatting.BLACK, "Reencarnar é", "nova chance de", "aprender e", "reparar (LE 167)");
		for (int fila = 0; fila < 4; fila++)
			for (int sx : new int[]{-1, 1})
				q.banco(sx > 0 ? 2 : -6, 1, 1 + fila * 2, Direction.EAST, 5, Direction.NORTH);
		for (int sx : new int[]{-1, 1}) {
			q.s(sx * 9, 1, -11, caldeirao());
			vaso(q, sx * 9, 1, 11, sx + 2);
		}
		placaFundo(q, est, -8, "Aqui se pede", "e se prepara", "o socorro a", "quem sofre");
		placaFundo(q, est, 8, "Servir é a", "melhor forma", "de agradecer", "");
		// Sala das intercessões (esquerda): bancos voltados para um espelho d'água.
		espelho(q, -16, -11, -13, -8, 0);
		for (int z = -5; z <= 7; z += 3)
			q.banco(-16, 1, z, Direction.EAST, 4, Direction.NORTH);
		placaSala(q, -1, est, new String[]{"Sala das", "intercessões", "", ""}, new String[]{"Preces por", "encarnados e", "desencarnados", ""});
		// Sala dos socorristas (direita): mesa de mapas e leitos de passagem.
		q.s(15, 1, -10, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
		q.s(14, 1, -10, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
		q.atril(13, 1, -10, Direction.SOUTH);
		for (int z : new int[]{6, 10})
			q.cama(15, 1, z, Direction.NORTH, Blocks.LIME_BED);
		placaSala(q, 1, est, new String[]{"Sala dos", "socorristas", "", ""}, new String[]{"Equipes saem", "daqui para os", "Postos do", "Umbral"});
	}

	private static void comunicacao(Quadro q, Estilo est) {
		for (int i = -1; i <= 1; i++) {
			q.atril(i * 5, 1, -6, Direction.SOUTH);
			q.s(i * 5, 1, -8, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
		}
		q.s(0, 1, -10, Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.FLOOR).setValue(BellBlock.FACING, Direction.EAST));
		placaFundo(q, est, 0, "Intercâmbio", "entre os", "setores e os", "planos");
		placaFundo(q, est, -8, "Notícias da", "Terra chegam", "com critério", "(Nosso Lar, 23)");
		placaFundo(q, est, 8, "Mensagens só", "com preparo", "e permissão", "");
		for (int fila = 0; fila < 3; fila++)
			q.banco(-4, 1, 2 + fila * 3, Direction.EAST, 9, Direction.NORTH);
		// Sala de mensagens (esquerda): mesas de escrita.
		for (int z = -10; z <= 10; z += 5) {
			q.s(-16, 1, z, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
			q.banco(-15, 1, z, Direction.EAST, 1, Direction.WEST);
			if (z != 0 && z != -5)
				vaso(q, -16, 2, z, z);
		}
		placaSala(q, -1, est, new String[]{"Sala de", "mensagens", "", ""}, new String[]{"Recados de", "amor, sem", "sensacionalismo", ""});
		// Sala de escuta (direita): aparelhos de sintonia (adaptação do jogo).
		for (int z : new int[]{-10, -7, 7, 10}) {
			q.s(16, 1, z, COBRE_CORTADO);
			q.s(16, 2, z, Blocks.LIGHTNING_ROD.defaultBlockState());
		}
		q.banco(13, 1, -9, Direction.SOUTH, 3, Direction.EAST);
		q.banco(13, 1, 7, Direction.SOUTH, 3, Direction.EAST);
		placaSala(q, 1, est, new String[]{"Sala de", "sintonia", "", ""}, new String[]{"Pensamento é", "força: afina-se", "pela prece e", "pelo bem"});
	}

	private static void esclarecimento(Quadro q, Estilo est) {
		for (int x = -9; x <= 9; x++)
			if (x % 4 != 0)
				for (int h = 1; h <= 4; h++)
					q.s(x, h, -11, h == 4 && x % 2 == 0 ? Blocks.CHISELED_BOOKSHELF.defaultBlockState() : ESTANTE);
		for (int sx : new int[]{-1, 1})
			q.atril(sx * 4, 1, -7, Direction.SOUTH);
		for (int fila = 0; fila < 4; fila++)
			q.banco(-4, 1, -2 + fila * 3, Direction.EAST, 9, Direction.NORTH);
		placaFundo(q, est, -8, "Estudar para", "compreender,", "compreender", "para servir");
		placaFundo(q, est, 8, "Fé raciocinada:", "a que encara a", "razão face a", "face (ESE, XIX)");
		// Arquivos (esquerda) e sala de estudo (direita).
		for (int z = -11; z <= 11; z++)
			if (Math.abs(z) > 5)
				for (int h = 1; h <= 3; h++)
					q.s(-17 + 1, h, z, ESTANTE);
		q.atril(-13, 1, -9, Direction.EAST);
		placaSala(q, -1, est, new String[]{"Arquivos", "", "", ""}, new String[]{"Registros e", "lições da", "colônia", ""});
		for (int z = -9; z <= 9; z += 6) {
			q.s(15, 1, z, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
			q.s(14, 1, z, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
			q.banco(14, 1, z + 1, Direction.EAST, 2, Direction.NORTH);
		}
		placaSala(q, 1, est, new String[]{"Sala de", "estudo", "", ""}, new String[]{"Grupos de", "leitura das", "obras básicas", ""});
	}

	private static void elevacao(Quadro q, Estilo est) {
		// Palco no fundo, com instrumentos.
		q.caixa(-7, 1, -11, 7, 1, -8, TABUA);
		for (int x = -6; x <= 6; x += 3)
			q.s(x, 2, -11, Blocks.NOTE_BLOCK.defaultBlockState());
		q.s(0, 2, -9, Blocks.JUKEBOX.defaultBlockState());
		for (int fila = 0; fila < 5; fila++)
			q.banco(-4, 1, -4 + fila * 3, Direction.EAST, 9, Direction.NORTH);
		placaFundo(q, est, -8, "Arte, música", "e estudo", "elevam o", "pensamento");
		placaFundo(q, est, 8, "No Campo da", "Música a cidade", "se reúne", "(Nosso Lar, 45)");
		// Ateliê (esquerda) e sala de música (direita).
		q.s(-16, 1, -10, Blocks.LOOM.defaultBlockState());
		q.s(-16, 1, -7, Blocks.LOOM.defaultBlockState());
		for (int z = 5; z <= 11; z += 2)
			vaso(q, -16, 1, z, z);
		q.s(-13, 1, 10, Blocks.AMETHYST_BLOCK.defaultBlockState());
		placaSala(q, -1, est, new String[]{"Ateliê", "", "", ""}, new String[]{"O belo educa", "o sentimento", "", ""});
		for (int z = -10; z <= -6; z += 2)
			q.s(16, 1, z, Blocks.NOTE_BLOCK.defaultBlockState());
		q.banco(13, 1, 6, Direction.SOUTH, 5, Direction.EAST);
		placaSala(q, 1, est, new String[]{"Sala de", "música", "", ""}, new String[]{"Ensaios dos", "coros e das", "pequenas", "orquestras"});
	}

	/** Recolhimento e prece: espelho d'água sob a cúpula e flores — sem altar, imagens nem ritual. */
	private static void uniaoDivina(Quadro q, Estilo est) {
		for (int x = -4; x <= 4; x++)
			for (int z = -4; z <= 4; z++)
				if (Quadro.dentro(x, z, 4)) {
					boolean borda = Quadro.contorno(x, z, 4);
					q.s(x, -1, z, PRISMARINE);
					q.s(x, 0, z, borda ? CINZELADO : AGUA);
				}
		for (int a = 0; a < 360; a += 30) {
			int[] c = LayoutColonia.polar(a, 9);
			if (Math.abs(c[0]) <= 2 && c[1] > 0)
				continue; // caminho da entrada
			q.s(c[0], 1, c[1], PILAR);
			q.s(c[0], 2, c[1], PILAR);
			vaso(q, c[0], 3, c[1], a / 30);
		}
		for (int sx : new int[]{-1, 1}) {
			q.banco(sx > 0 ? 11 : -15, 1, -6, Direction.EAST, 5, sx > 0 ? Direction.WEST : Direction.EAST);
			q.banco(sx > 0 ? 11 : -15, 1, 6, Direction.EAST, 5, sx > 0 ? Direction.WEST : Direction.EAST);
			q.banco(sx * 6, 1, 8, Direction.SOUTH, 3, sx > 0 ? Direction.WEST : Direction.EAST);
			for (int z : new int[]{-11, 11})
				q.s(sx * 16, 1, z, LUZ);
		}
		placaFundo(q, est, 0, "Recolhimento", "e prece", "A prece não", "é ritual");
		placaFundo(q, est, -8, "A prece é um", "ato de adoração", "(LE, q. 659)", "");
		placaFundo(q, est, 8, "Daqui se cuida", "das águas do", "Rio Azul", "(Nosso Lar, 10)");
	}
}
