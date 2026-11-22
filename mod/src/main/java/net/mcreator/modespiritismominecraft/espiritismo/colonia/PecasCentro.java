package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Setor;

import static net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas.*;

/** Centro administrativo: a Governadoria monumental (cúpula, quatro torres e farol) e a praça central. */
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
		// Pódio de dois degraus, com escadaria por todos os lados.
		for (int x = -22; x <= 22; x++)
			for (int z = -22; z <= 22; z++) {
				int m = Math.max(Math.abs(x), Math.abs(z));
				boolean canto = Math.abs(x) == Math.abs(z);
				q.s(x, 1, z, m == 22 ? (canto ? CINZELADO : degrau(x, z)) : TIJOLO_QUARTZO);
				if (m <= 20)
					q.s(x, 2, z, m == 20 ? (canto ? CINZELADO : degrau(x, z)) : m > 15 ? ((x + z) & 1) == 0 ? QUARTZO_LISO : CALCITA : QUARTZO_LISO);
			}
		for (int[] c : new int[][]{{-22, -22}, {22, -22}, {-22, 22}, {22, 22}}) {
			q.s(c[0], 2, c[1], PILAR);
			q.s(c[0], 3, c[1], LUZ);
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
				// Cobertura em terraço, aberta sob a cúpula (átrio de 30 blocos de altura).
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
		// Tambor e cúpula verde-água.
		q.tamborJanelas(0, 16, 25, 0, 10, TIJOLO_QUARTZO, VIDRO, 12, 18, 23);
		q.anel(0, 16, 0, 10, CINZELADO);
		q.anel(0, 25, 0, 10, PRISMARINE);
		q.anel(0, 26, 0, 11, QUARTZO_LISO);
		q.cupula(0, 26, 0, 10, COBRE, COBRE_CORTADO);
		// Lanternim e farol: o feixe azul-claro é visto de toda a colônia.
		q.tamborJanelas(0, 36, 44, 0, 3, PILAR, VIDRO, 4, 38, 43);
		q.disco(0, 45, 0, 4, QUARTZO_LISO);
		q.anel(0, 45, 0, 4, PRISMARINE);
		q.disco(0, 46, 0, 2, CINZELADO);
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

	private static BlockState degrau(int x, int z) {
		Direction sobe = Math.abs(x) > Math.abs(z) ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH);
		return escada(Blocks.QUARTZ_STAIRS, sobe);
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

	/** Canteiros, fontes, bancos, postes, totens e a estela da praça; e as fontes do anel verde em volta. */
	static void praca(Lote l, RandomSource r) {
		BlockPos o = l.origem();
		Quadro q = new Quadro(l, o, Direction.SOUTH, 0, 0);
		int[][] paletas = {{BRANCO, AZUL, BRANCO}, {ROSA, BRANCO, LILAS}, {AMARELO, BRANCO, LARANJA}, {AZUL, BRANCO, ROSA}};
		for (int i = 0; i < 8; i++) {
			int[] c = LayoutColonia.polar(22.5 + 45 * i, 34);
			canteiro(l, o.offset(c[0], 0, c[1]), 4, paletas[i % 4]);
		}
		for (int i = 0; i < 4; i++) {
			int[] c = LayoutColonia.polar(45 + 90 * i, 37);
			fonte(l, o.offset(c[0], 0, c[1]), 3, 3);
			// bancos voltados para a fonte
			int sx = c[0] > 0 ? -1 : 1;
			q.banco(c[0] + sx * 6, 1, c[1] - 1, Direction.SOUTH, 3, sx > 0 ? Direction.EAST : Direction.WEST);
		}
		for (int a = 15; a < 360; a += 30) {
			int[] c = LayoutColonia.polar(a, 42);
			poste(l, o.offset(c[0], 1, c[1]), 4);
		}
		for (int a : LayoutColonia.AVENIDAS) {
			int[] c = LayoutColonia.polar(a + 9, 41);
			totem(l, c[0], c[1]);
		}
		// (praca.south(5) = (0, 1, 38) é onde o sonho de desdobramento chega: o eixo sul fica livre)
		for (int s : new int[]{-1, 1}) {
			q.s(s * 6, 1, 40, CINZELADO);
			q.s(s * 6, 2, 40, TIJOLO_QUARTZO);
			q.s(s * 6, 3, 40, LUZ);
		}
		q.placa(-6, 2, 41, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Nosso Lar", "colônia", "espiritual", "(André Luiz)");
		q.placa(6, 2, 41, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Praça da", "Governadoria", "centro dos seis", "Ministérios");
		q.placa(-6, 2, 39, Direction.NORTH, ChatFormatting.DARK_BLUE, "Aqui ninguém", "quebra nem", "ergue: tudo é", "de todos");
		q.placa(6, 2, 39, Direction.NORTH, ChatFormatting.DARK_BLUE, "Aeróbus:", "estação central", "a leste da", "praça");
		// Anel verde: cinco fontes menores nos eixos dos setores (o sexto eixo, a leste, é da estação central).
		for (int a = 60; a < 360; a += 60) {
			int[] c = LayoutColonia.polar(a, 51);
			fonte(l, o.offset(c[0], 0, c[1]), 2, 2);
			for (int k = 0; k < 12; k++) {
				int[] f = LayoutColonia.polar(a + k * 30, 4.6);
				l.planta(o.offset(c[0] + f[0], 1, c[1] + f[1]), florDeCor(a / 60, k));
			}
		}
		l.finalizar();
	}
}
