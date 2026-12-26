package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Setor;

import static net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas.*;

/** Centro administrativo: a Governadoria monumental (claustro, seis torres, uma por Ministério, torre central com cúpulas e farol) e a praça central. */
final class PecasCentro {
	private PecasCentro() {
	}

	/** Cor de identidade de cada Ministério (mosaico da Governadoria, estandartes, vidros). */
	static BlockState corSetor(Setor s) {
		return (switch (s) {
			case REGENERACAO -> Blocks.LIGHT_BLUE_CONCRETE;
			case AUXILIO -> Blocks.LIME_CONCRETE;
			case COMUNICACAO -> Blocks.YELLOW_CONCRETE;
			case ESCLARECIMENTO -> Blocks.CYAN_CONCRETE;
			case ELEVACAO -> Blocks.MAGENTA_CONCRETE;
			case UNIAO_DIVINA -> Blocks.GOLD_BLOCK;
		}).defaultBlockState();
	}

	static Block estandarte(Setor s) {
		return switch (s) {
			case REGENERACAO -> Blocks.LIGHT_BLUE_WALL_BANNER;
			case AUXILIO -> Blocks.LIME_WALL_BANNER;
			case COMUNICACAO -> Blocks.YELLOW_WALL_BANNER;
			case ESCLARECIMENTO -> Blocks.CYAN_WALL_BANNER;
			case ELEVACAO -> Blocks.MAGENTA_WALL_BANNER;
			case UNIAO_DIVINA -> Blocks.WHITE_WALL_BANNER;
		};
	}

	static BlockState estandarte(Setor s, Direction face) {
		return estandarte(s).defaultBlockState().setValue(WallBannerBlock.FACING, face);
	}

	/** O que cada Ministério faz, em duas placas (texto do jogo, a partir de Nosso Lar, cap. 8). */
	static String[] funcao(Setor s) {
		return switch (s) {
			case REGENERACAO -> new String[]{"acolhe e refaz", "quem chega das", "regiões de", "sofrimento"};
			case AUXILIO -> new String[]{"socorro, amparo", "e preparo das", "novas", "reencarnações"};
			case COMUNICACAO -> new String[]{"notícias e", "intercâmbio", "entre os", "planos"};
			case ESCLARECIMENTO -> new String[]{"estudo,", "instrução e", "arquivos da", "colônia"};
			case ELEVACAO -> new String[]{"arte, música", "e cultivo do", "sentimento", ""};
			case UNIAO_DIVINA -> new String[]{"prece e", "ligação com", "os planos", "superiores"};
		};
	}

	static void governadoria(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		Estilo est = new Estilo(TIJOLO_QUARTZO, DIORITO, PRISMARINE, VIDRO, QUARTZO_LISO, ChatFormatting.DARK_GREEN);
		// Pódio redondo: sobe-se de meio em meio bloco, por qualquer lado, até o piso em y = 2.
		BlockState meio = laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM);
		for (int x = -48; x <= 48; x++)
			for (int z = -48; z <= 48; z++) {
				double r = LayoutColonia.raio(x, z);
				if (r > 48.4)
					continue;
				if (r > 47.2) {
					q.s(x, 1, z, meio);
					continue;
				}
				q.s(x, 1, z, TIJOLO_QUARTZO);
				if (r > 46 && r <= 47.2)
					continue;
				if (r > 44.8) {
					q.s(x, 2, z, meio);
					continue;
				}
				int ri = (int) Math.round(r);
				boolean eixo = Math.abs(x) <= 2 || Math.abs(z) <= 2;
				boolean jardim = !eixo && r > 24.5 && r < 31.5;
				q.s(x, 2, z, jardim ? GRAMA : ri == 24 || ri == 32 || ri == 40 ? CINZELADO : eixo && (x == 0 || z == 0) ? PRISMARINE : ((x + z) & 1) == 0 ? QUARTZO_LISO : CALCITA);
				if (jardim)
					q.planta(x, 3, z, florDeCor(new int[]{BRANCO, AZUL, BRANCO, ROSA, LILAS, BRANCO, AMARELO}[Math.floorMod(ri, 7)], x * 3 + z));
			}
		// Claustro: anel de 36 colunas com cobertura, aberto para a praça.
		for (int a = 5; a < 360; a += 10) {
			int[] c = LayoutColonia.polar(a, 36);
			for (int y = 3; y <= 12; y++)
				q.s(c[0], y, c[1], y == 12 ? CINZELADO : PILAR);
		}
		for (int x = -39; x <= 39; x++)
			for (int z = -39; z <= 39; z++) {
				double r = LayoutColonia.raio(x, z);
				if (r < 33 || r > 39.2)
					continue;
				q.s(x, 13, z, r < 34 || r > 38.2 ? PRISMARINE : (int) Math.round(LayoutColonia.angulo(x, z)) % 10 == 0 && Math.abs(r - 36) < 0.8 ? LANTERNA_MAR : QUARTZO_LISO);
				q.s(x, 14, z, r < 34 || r > 38.2 ? meio : COBRE_CORTADO);
			}
		// Seis torres altas, uma por Ministério (as torres estão em Nosso Lar, cap. 8), com passagem por baixo.
		for (Setor s : Setor.values()) {
			int[] c = LayoutColonia.polar(s.angulo, 42);
			BlockState cor = corSetor(s);
			q.disco(c[0], 2, c[1], 5, QUARTZO_LISO);
			q.tamborJanelas(c[0], 3, 62, c[1], 5, TIJOLO_QUARTZO, VIDRO, 6, 14, 58);
			for (int y : new int[]{3, 13, 25, 37, 49, 61})
				q.anel(c[0], y, c[1], 5, y == 3 ? DIORITO : y == 13 || y == 61 ? cor : PRISMARINE);
			for (int y : new int[]{13, 25, 37, 49}) {
				q.disco(c[0], y, c[1], 4, QUARTZO_LISO);
				q.s(c[0], y + 1, c[1], LUZ);
			}
			q.caixa(c[0] - 5, 3, c[1] - 1, c[0] + 5, 7, c[1] + 1, AR);
			q.caixa(c[0] - 1, 3, c[1] - 5, c[0] + 1, 7, c[1] + 5, AR);
			q.disco(c[0], 63, c[1], 6, QUARTZO_LISO);
			q.anel(c[0], 63, c[1], 6, PRISMARINE);
			q.cone(c[0], 64, c[1], 5, 15, COBRE);
			q.s(c[0], 79, c[1], OURO);
			q.s(c[0], 80, c[1], Blocks.END_ROD.defaultBlockState());
		}
		// Corpo principal 31x31 e o grande salão.
		corpo(q, -15, -15, 15, 15, 3, 12, est, false);
		for (int x = -14; x <= 14; x++)
			for (int z = -14; z <= 14; z++) {
				double r = LayoutColonia.raio(x, z);
				BlockState piso;
				if (r <= 7.3) {
					piso = x == 0 && z == 0 ? LANTERNA_MAR : corSetor(Setor.de(LayoutColonia.angulo(x, z)));
					if (r > 1.5 && Math.abs(Pecas.difAng(LayoutColonia.angulo(x, z), Math.round(LayoutColonia.angulo(x, z) / 60.0) * 60 + 30)) * r * Math.PI / 180 < 0.6)
						piso = CINZELADO;
				} else if (r <= 8.4)
					piso = CINZELADO;
				else
					piso = ((x + z) & 1) == 0 ? QUARTZO_LISO : CALCITA;
				q.s(x, 2, z, piso);
				// Cobertura em terraço, aberta sob a cúpula (átrio de mais de 50 blocos de altura).
				if (!Quadro.dentro(x, z, 9))
					q.s(x, 15, z, Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0 ? LANTERNA_MAR : QUARTZO_LISO);
			}
		// Quatro entradas; a principal ao sul.
		String[] lados = {"sul", "oeste", "norte", "leste"};
		Direction[] dirs = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
		for (int i = 0; i < 4; i++) {
			Quadro f = new Quadro(l, q.c, dirs[i], 15, 15);
			if (i == 0)
				portico(f, 15, 3, 2, 6, est, "Governadoria", "de", "Nosso Lar", "");
			else
				portico(f, 15, 3, 2, 6, est, "Governadoria", "entrada " + lados[i], "", "");
			f.s(-4, 7, 16, estandarte(Setor.REGENERACAO, Direction.SOUTH).setValue(WallBannerBlock.FACING, Direction.SOUTH));
			f.s(4, 7, 16, estandarte(Setor.REGENERACAO, Direction.SOUTH));
		}
		// Torres de canto com agulhas de cobre.
		for (int[] c : new int[][]{{-15, -15}, {15, -15}, {-15, 15}, {15, 15}}) {
			q.tamborJanelas(c[0], 3, 30, c[1], 4, TIJOLO_QUARTZO, VIDRO, 4, 8, 27);
			q.anel(c[0], 16, c[1], 4, PRISMARINE);
			q.anel(c[0], 30, c[1], 4, CINZELADO);
			q.disco(c[0], 31, c[1], 5, QUARTZO_LISO);
			q.anel(c[0], 31, c[1], 5, PRISMARINE);
			q.cone(c[0], 32, c[1], 4.2, 10, COBRE);
			q.s(c[0], 42, c[1], OURO);
			q.s(c[0], 43, c[1], Blocks.END_ROD.defaultBlockState());
			for (int y = 9; y <= 27; y += 6)
				q.s(c[0], y, c[1], LUZ);
		}
		// Torre central: tambor alto, cúpula de vidro com nervuras, segundo tambor e segunda cúpula.
		q.tamborJanelas(0, 16, 57, 0, 10, TIJOLO_QUARTZO, VIDRO, 12, 19, 55);
		q.anel(0, 16, 0, 10, CINZELADO);
		for (int y : new int[]{26, 36, 46})
			q.anel(0, y, 0, 10, PRISMARINE);
		q.anel(0, 57, 0, 10, CINZELADO);
		for (int y = 58; y <= 59; y++) {
			q.anel(0, y, 0, 11, QUARTZO_LISO);
			q.anel(0, y, 0, y == 58 ? 12 : 10, y == 58 ? PRISMARINE : QUARTZO_LISO);
		}
		q.cupula(0, 60, 0, 10, VIDRO, QUARTZO_LISO);
		q.tamborJanelas(0, 69, 86, 0, 5, TIJOLO_QUARTZO, VIDRO, 8, 72, 84);
		q.anel(0, 78, 0, 5, PRISMARINE);
		q.anel(0, 86, 0, 5, CINZELADO);
		q.disco(0, 87, 0, 7, QUARTZO_LISO);
		q.anel(0, 87, 0, 7, PRISMARINE);
		q.cupula(0, 88, 0, 6, COBRE, COBRE_CORTADO);
		palacio(q);
		// Lanternim e farol: o feixe azul-claro é visto de toda a colônia.
		q.tamborJanelas(0, 94, 101, 0, 2, PILAR, VIDRO, 4, 95, 100);
		q.disco(0, 102, 0, 3, QUARTZO_LISO);
		q.anel(0, 102, 0, 3, PRISMARINE);
		for (int x = -1; x <= 1; x++)
			for (int z = -1; z <= 1; z++)
				q.s(x, Y_FAROL - 1, z, Blocks.IRON_BLOCK.defaultBlockState());
		q.s(0, Y_FAROL, 0, Blocks.BEACON.defaultBlockState());
		q.s(0, Y_FAROL + 1, 0, VIDRO);
		for (int[] c : new int[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
			q.s(c[0], Y_FAROL, c[1], OURO);
			q.s(c[0], Y_FAROL + 1, c[1], Blocks.END_ROD.defaultBlockState());
		}
		// Salão: painéis dos seis Ministérios na parede norte, balcão de atendimento, bancos e lustres.
		Setor[] ordem = {Setor.REGENERACAO, Setor.AUXILIO, Setor.COMUNICACAO, Setor.ESCLARECIMENTO, Setor.ELEVACAO, Setor.UNIAO_DIVINA};
		int[] xs = {-12, -8, -4, 4, 8, 12};
		for (int i = 0; i < 6; i++) {
			q.placa(xs[i], 5, -14, Direction.SOUTH, ChatFormatting.DARK_BLUE, ordem[i].linha1, ordem[i].linha2, "", "");
			q.placa(xs[i], 4, -14, Direction.SOUTH, ChatFormatting.DARK_GREEN, funcao(ordem[i]));
			q.s(xs[i], 6, -14, estandarte(ordem[i], Direction.SOUTH));
		}
		q.placa(-12, 5, 14, Direction.NORTH, ChatFormatting.DARK_BLUE, "A Governadoria", "é o ponto de", "convergência dos", "seis Ministérios");
		q.placa(-12, 4, 14, Direction.NORTH, ChatFormatting.DARK_GREEN, "que partem dela", "em forma", "triangular", "(Nosso Lar, 8)");
		q.placa(12, 5, 14, Direction.NORTH, ChatFormatting.DARK_BLUE, "Quatro deles", "ligam a colônia", "às esferas da", "Terra;");
		q.placa(12, 4, 14, Direction.NORTH, ChatFormatting.DARK_GREEN, "os dois últimos,", "aos planos", "superiores", "(Nosso Lar, 8)");
		for (int x = -5; x <= 5; x++)
			if (x != 0)
				q.s(x, 3, -10, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
		q.atril(-7, 3, -12, Direction.SOUTH);
		q.atril(7, 3, -12, Direction.SOUTH);
		for (int s : new int[]{-1, 1}) {
			q.banco(s * 13, 3, 5, Direction.SOUTH, 5, s > 0 ? Direction.WEST : Direction.EAST);
			q.banco(s * 13, 3, -9, Direction.SOUTH, 5, s > 0 ? Direction.WEST : Direction.EAST);
			vaso(q, s * 13, 3, 4, 0);
			vaso(q, s * 13, 3, -4, 1);
			for (int z : new int[]{-11, 11})
				lustre(q, s * 11, 14, z, 4);
		}
		l.finalizar();
	}

	/** Piso do gabinete do Governador e patamar da escadaria (o salão de entrada tem o piso em 2). */
	private static final int Y_PATAMAR = 16, Y_GABINETE = 26;
	/** Onde os lances em curva começam e terminam, em graus a partir do norte. */
	private static final double CURVA_DE = 38, CURVA_ATE = 160;

	/**
	 * Dentro da torre central: a escadaria larga que se vê ao entrar, dois lances em curva abraçados à parede e, no alto, o
	 * gabinete envidraçado do Governador, com a Terra luminosa no centro (ambiente do jogo, no espírito de Nosso Lar, cap. 8).
	 */
	private static void palacio(Quadro q) {
		BlockState meia = laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM);
		// Paredes de vidro do gabinete: doze nervuras brancas e o céu inteiro em volta.
		for (int x = -10; x <= 10; x++)
			for (int z = -10; z <= 10; z++)
				if (Quadro.contorno(x, z, 10))
					for (int y = Y_GABINETE + 1; y <= 56; y++) {
						double a = Math.floorMod(Math.round(LayoutColonia.angulo(x, z)) + 4, 30L);
						q.s(x, y, z, a < 8 ? PILAR : y == 36 || y == 46 ? PRISMARINE : VIDRO);
					}
		// Lance reto: 14 degraus de 7 blocos de largura, da porta sul para o fundo.
		for (int i = 0; i < 14; i++) {
			int y = 3 + i, z = 8 - i;
			for (int x = -4; x <= 4; x++) {
				boolean lado = Math.abs(x) == 4;
				q.s(x, y, z, lado ? TIJOLO_QUARTZO : escada(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.NORTH));
				if (i > 0)
					q.s(x, y - 1, z, x == 0 || lado ? PRISMARINE : QUARTZO_LISO);
				if (lado)
					q.s(x, y + 1, z, i % 4 == 0 ? LUZ : meia);
			}
		}
		for (int x = -9; x <= 9; x++)
			for (int z = -9; z <= 9; z++) {
				double r = Math.sqrt(x * x + z * z), a = Math.toDegrees(Math.atan2(Math.abs(x), -z));
				if (!Quadro.dentro(x, z, 9))
					continue;
				boolean anel = r >= 5.8, curva = anel && a > CURVA_DE && a < CURVA_ATE;
				// Patamar do lance reto, colado à parede norte.
				if (z <= -6 && a <= CURVA_DE + 8)
					q.s(x, Y_PATAMAR, z, x == 0 ? PRISMARINE : QUARTZO_LISO);
				double h = Y_PATAMAR + 1 + Math.round((a - CURVA_DE) / (CURVA_ATE - CURVA_DE) * (Y_GABINETE - Y_PATAMAR) * 2) / 2.0; // altura em que se pisa
				if (curva) {
					int b = (int) Math.floor(h);
					q.s(x, b - 1, z, QUARTZO_LISO);
					q.s(x, b - 2, z, r < 6.8 ? PRISMARINE : QUARTZO_LISO);
					if (h > b)
						q.s(x, b, z, meia);
					if (r < 6.6) { // guarda-corpo do lado do vão
						q.s(x, b, z, QUARTZO_LISO);
						q.s(x, b + 1, z, VIDRO_BRANCO);
					}
				}
				// Piso do gabinete, aberto onde os lances precisam de altura para a cabeça.
				if (curva && h > Y_GABINETE - 3.6) {
					if (r < 6.6)
						q.s(x, Y_GABINETE + 1, z, VIDRO_BRANCO);
					continue;
				}
				int ri = (int) Math.round(r);
				q.s(x, Y_GABINETE, z, ri == 3 ? corSetor(Setor.de(LayoutColonia.angulo(x, z))) : ri == 0 || ri == 6 && Math.floorMod(x + z, 3) == 0 ? LANTERNA_MAR : ri == 9 ? PRISMARINE : QUARTZO_LISO);
				// A Terra: vidro colorido em volta de um miolo de luz, como um globo aceso.
				for (int y = -3; y <= 3; y++) {
					double d = Math.sqrt(x * x + z * z + y * y);
					if (d <= 3.3)
						q.s(x, Y_GABINETE + 10 + y, z, d <= 2.2 ? LANTERNA_MAR : terra(x, y, z));
				}
			}
		// Estrado do Governador e as seis cadeiras dos Ministérios, voltadas para a escada.
		for (int x = -5; x <= 5; x++)
			for (int z = -9; z <= -5; z++)
				if (Quadro.dentro(x, z, 9) && (z < -5 || Math.abs(x) <= 4))
					q.s(x, Y_GABINETE + 1, z, z == -5 ? escada(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.NORTH) : QUARTZO_LISO);
		Setor[] ministerios = Setor.values();
		int[] onde = {-5, -3, -1, 1, 3, 5};
		for (int i = 0; i < onde.length; i++) {
			int z = Math.abs(onde[i]) == 5 ? -7 : -8;
			q.s(onde[i], Y_GABINETE + 2, z, escada(Blocks.QUARTZ_STAIRS, Direction.NORTH));
			q.s(onde[i], Y_GABINETE + 1, z, corSetor(ministerios[i]));
		}
		// Mesas de comunicação com a Terra, uma de cada lado.
		for (int s : new int[]{-1, 1}) {
			q.atril(s * 5, Y_GABINETE + 1, -2, s > 0 ? Direction.WEST : Direction.EAST);
			q.s(s * 5, Y_GABINETE + 1, -3, LANTERNA_MAR);
			q.s(s * 5, Y_GABINETE + 2, -3, VIDRO);
		}
	}

	/** Mares, continentes e polos do globo do gabinete. */
	private static BlockState terra(int x, int y, int z) {
		if (Math.abs(y) == 3)
			return VIDRO_BRANCO;
		double n = Math.sin(x * 1.3 + y * 0.7) + Math.cos(z * 1.1 - y * 0.9) + Math.sin((x - z) * 0.8);
		return (n > 0.75 ? Blocks.LIME_STAINED_GLASS : n > 0.45 ? Blocks.GREEN_STAINED_GLASS : Blocks.BLUE_STAINED_GLASS).defaultBlockState();
	}

	/** Canteiro redondo desenhado: borda cinzelada, anéis de flores por cor e uma azaleia florida no centro. */
	static void canteiro(Lote l, BlockPos c, int raio, int[] cores) {
		for (int x = -raio; x <= raio; x++)
			for (int z = -raio; z <= raio; z++) {
				if (!Quadro.dentro(x, z, raio))
					continue;
				boolean borda = Quadro.contorno(x, z, raio);
				l.bloco(c.offset(x, 0, z), borda ? CINZELADO : GRAMA);
				if (borda)
					continue;
				int anel = (int) Math.round(Math.sqrt(x * x + z * z));
				if (anel == 0)
					l.planta(c.above(), Blocks.FLOWERING_AZALEA.defaultBlockState());
				else
					l.planta(c.offset(x, 1, z), florDeCor(cores[(anel - 1) % cores.length], x * 3 + z));
			}
	}

	/** Canteiros, fontes, espelhos d'água, árvores, bancos, postes, totens e a estela da praça. */
	static void praca(Lote l) {
		BlockPos o = l.origem();
		Quadro q = new Quadro(l, o, Direction.SOUTH, 0, 0);
		int[][] paletas = {{BRANCO, AZUL, BRANCO}, {ROSA, BRANCO, LILAS}, {AMARELO, BRANCO, LARANJA}, {AZUL, BRANCO, ROSA}};
		for (int i = 0; i < 8; i++) {
			int[] c = LayoutColonia.polar(22.5 + 45 * i, 80);
			canteiro(l, o.offset(c[0], 0, c[1]), 8, paletas[i % 4]);
		}
		for (int i = 0; i < 4; i++) {
			int[] c = LayoutColonia.polar(45 + 90 * i, 84);
			fonte(l, o.offset(c[0], 0, c[1]), 6, 5);
			// bancos voltados para a fonte
			for (int s : new int[]{-1, 1})
				q.banco(c[0] + s * 9, 1, c[1] - 2, Direction.SOUTH, 5, s < 0 ? Direction.EAST : Direction.WEST);
		}
		// Espelhos d'água compridos dos dois lados da entrada sul e da norte.
		for (int sz : new int[]{-1, 1})
			for (int sx : new int[]{-1, 1})
				espelho(q, sx > 0 ? 10 : -14, sz > 0 ? 66 : -96, sx > 0 ? 14 : -10, sz > 0 ? 96 : -66, 0);
		for (int a = 15; a < 360; a += 30)
			for (int r : new int[]{56, 100}) {
				int[] c = LayoutColonia.polar(a, r);
				poste(l, o.offset(c[0], 1, c[1]), 5);
			}
		// Coroa de árvores lilás, alaranjadas e cerejeiras.
		for (int k = 0; k < 48; k++) {
			double a = 3.75 + 7.5 * k;
			boolean via = false;
			for (int e = 0; e < 360; e += 30)
				via |= Math.abs(difAng(a, e)) < 5;
			if (via)
				continue;
			int[] c = LayoutColonia.polar(a, 104);
			for (int x = -1; x <= 1; x++)
				for (int z = -1; z <= 1; z++)
					l.r(c[0] + x, 0, c[1] + z, x == 0 && z == 0 ? GRAMA : CINZELADO);
			arvoreAlameda(l, o.offset(c[0], 1, c[1]), new int[]{4, 2, 5}[k % 3]);
		}
		for (int a : LayoutColonia.AVENIDAS) {
			int[] c = LayoutColonia.local(a, 106, 7);
			totem(l, c[0], c[1]);
		}
		// (praca.south(5) = (0, 1, 67) é onde o sonho de desdobramento chega: o eixo sul fica livre)
		for (int s : new int[]{-1, 1}) {
			q.s(s * 6, 1, 72, CINZELADO);
			q.s(s * 6, 2, 72, TIJOLO_QUARTZO);
			q.s(s * 6, 3, 72, LUZ);
		}
		q.placa(-6, 2, 73, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Nosso Lar", "colônia", "espiritual", "(André Luiz)");
		q.placa(6, 2, 73, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Praça da", "Governadoria", "centro dos seis", "Ministérios");
		q.placa(-6, 2, 71, Direction.NORTH, ChatFormatting.DARK_BLUE, "Aqui ninguém", "quebra nem", "ergue: tudo é", "de todos");
		q.placa(6, 2, 71, Direction.NORTH, ChatFormatting.DARK_BLUE, "Aeróbus:", "estação central", "a leste da", "praça");
		l.finalizar();
	}
}
