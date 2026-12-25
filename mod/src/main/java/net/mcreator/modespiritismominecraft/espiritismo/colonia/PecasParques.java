package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;

import static net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas.*;

/**
 * Peças dos parques entre as pontas da estrela, inspiradas nas cenas dos filmes (criação do jogo, não estão no livro):
 * pavilhão aberto com mesa de água luminosa, túnel de glicínias, cascata e o Mirante da Terra.
 */
final class PecasParques {
	private PecasParques() {
	}

	private static final BlockState MEIA = laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM);

	private static BlockState glicinia() {
		return RegistroColonia.FOLHAS_LILASES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
	}

	/** Pavilhão aberto (21 × 21): cobertura curva branca e lilás, colunas inclinadas, roda de assentos e mesa de água luminosa. */
	static void pavilhao(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		boolean lilas = e.variante() == 0;
		for (int x = -10; x <= 10; x++)
			for (int z = -10; z <= 10; z++) {
				double r = Math.sqrt(x * x + z * z);
				if (r > 10.3)
					continue;
				int ri = (int) Math.round(r);
				q.s(x, 0, z, ri == 10 || ri == 7 ? CINZELADO : ri == 4 ? PRISMARINE : ((x + z) & 1) == 0 ? QUARTZO_LISO : CALCITA);
				int h = 8 + (int) Math.round(4 * Math.sqrt(Math.max(0, 1 - r * r / 112)));
				double ang = LayoutColonia.angulo(x, z);
				boolean nervura = Math.abs(ang / 45 - Math.round(ang / 45)) * 45 * r * Math.PI / 180 < 0.7;
				q.s(x, h, z, r < 2.2 ? VIDRO : nervura || ri == 10 ? (lilas ? LILAS_CLARO : COBRE_CORTADO) : QUARTZO_LISO);
				// fecha os degraus da casca, para não haver frestas
				int fora = 8 + (int) Math.round(4 * Math.sqrt(Math.max(0, 1 - (r + 1) * (r + 1) / 112)));
				for (int y = fora + 1; y < h; y++)
					q.s(x, y, z, QUARTZO_LISO);
			}
		// Colunas inclinadas: nascem na beira e avançam para o centro à medida que sobem.
		for (int k = 0; k < 8; k++)
			for (int y = 1; y <= 8; y++) {
				int[] c = LayoutColonia.polar(22.5 + 45 * k, 9.4 - y * 0.33);
				q.s(c[0], y, c[1], y % 4 == 1 ? CINZELADO : QUARTZO_LISO);
			}
		// Mesa redonda de água luminosa.
		q.disco(0, 0, 0, 2, LANTERNA_MAR);
		q.disco(0, 1, 0, 3, CINZELADO);
		q.disco(0, 1, 0, 2, AGUA);
		q.s(0, 1, 0, LANTERNA_MAR);
		// Roda de assentos voltados para a mesa, com quatro passagens.
		for (int x = -6; x <= 6; x++)
			for (int z = -6; z <= 6; z++)
				if (Quadro.contorno(x, z, 6) && Math.abs(x) > 1 && Math.abs(z) > 1) {
					Direction olha = Math.abs(x) > Math.abs(z) ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH);
					q.s(x, 1, z, escada(Blocks.QUARTZ_STAIRS, olha.getOpposite()));
				}
		int[] c = LayoutColonia.polar(67.5, 9);
		q.placa(c[0], 2, c[1] + 1, Direction.SOUTH, ChatFormatting.DARK_PURPLE, "Pavilhão", "de reunião", "sente-se em", "roda e ouça");
		l.finalizar();
	}

	/** Túnel de glicínias (9 × 61) sobre caminho claro. */
	static void glicinias(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		BlockState folha = glicinia(), mad = Blocks.STRIPPED_PALE_OAK_LOG.defaultBlockState();
		int m = q.hd;
		for (int z = -m; z <= m; z++) {
			for (int x = -2; x <= 2; x++)
				q.s(x, 0, z, Math.abs(x) == 2 ? DIORITO : (z & 7) == 0 && x == 0 ? LANTERNA_MAR : CALCITA);
			boolean arco = Math.floorMod(z, 5) == 0;
			for (int s : new int[]{-1, 1}) {
				if (arco)
					for (int y = 1; y <= 5; y++)
						q.s(s * 3, y, z, mad);
				else
					q.planta(s * 3, 1, z, florDeCor(z % 2 == 0 ? LILAS : BRANCO, z));
				q.planta(s * 4, 1, z, petalas(net.minecraft.util.RandomSource.create(z * 7L + s)));
				// beirada que pende, em comprimentos variados
				int pende = Paisagem.sorte(z + e.cz(), s, 6) % 4;
				for (int y = 5; y >= 5 - pende && y >= 3; y--)
					if (!arco)
						q.s(s * 3, y, z, folha);
				q.s(s * 4, 5, z, folha);
				if (pende > 1)
					q.s(s * 4, 4, z, folha);
				q.s(s * 3, 6, z, folha);
				q.s(s * 2, 6, z, folha);
				if (pende == 3)
					q.s(s * 2, 5, z, folha);
			}
			for (int x = -2; x <= 2; x++)
				q.s(x, 7, z, folha);
			if (Math.floorMod(z, 10) == 5) {
				q.s(0, 6, z, Blocks.IRON_CHAIN.defaultBlockState());
				q.planta(0, 5, z, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
			} else if (Paisagem.sorte(z, 9, e.cx()) % 3 == 0)
				q.s(0, 6, z, folha);
		}
		for (int s : new int[]{-1, 1})
			q.placa(3, 2, s * (m + 1), s > 0 ? Direction.SOUTH : Direction.NORTH, ChatFormatting.DARK_PURPLE, "Túnel das", "Glicínias", "(criação", "do jogo)");
		for (int s : new int[]{-1, 1})
			for (int y = 1; y <= 5; y++)
				for (int x : new int[]{-3, 3})
					q.s(x, y, s * m, mad);
		l.finalizar();
	}

	/** Cascata (31 × 21): paredão claro de onde três véus de água caem numa bacia. A água já nasce parada no lugar. */
	static void cascata(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		BlockState[] pedra = {CALCITA, QUARTZO_LISO, DIORITO, CALCITA, Blocks.STONE.defaultBlockState()};
		for (int x = -15; x <= 15; x++)
			for (int z = -10; z <= -4; z++) {
				double borda = Math.pow(x / 15.6, 2) + Math.pow((z + 4) / 7.0, 2);
				int h = (int) Math.round(15 * Math.sqrt(Math.max(0, 1 - borda))) - Paisagem.sorte(x / 2, z / 2, 8) % 2;
				if (Math.abs(x) <= 9 && z >= -7)
					h = 14;
				for (int y = 1; y <= h; y++)
					q.s(x, y, z, pedra[Paisagem.sorte(x, y * 31 + z, 4) % pedra.length]);
				if (h > 0) {
					q.s(x, h, z, Math.abs(x) <= 9 && z >= -7 ? CALCITA : GRAMA);
					if (!(Math.abs(x) <= 9 && z >= -7) && Paisagem.sorte(x, z, 12) % 2 == 0)
						q.planta(x, h + 1, z, florDeCor(Paisagem.sorte(x / 4, z, 3), x));
				}
			}
		// Bacia.
		for (int x = -13; x <= 13; x++)
			for (int z = -3; z <= 9; z++) {
				double d = Math.pow(x / 13.0, 2) + Math.pow((z + 3) / 11.0, 2);
				if (d > 1)
					continue;
				boolean borda = Math.pow((Math.abs(x) + 1) / 13.0, 2) + Math.pow((z + 3) / 11.0, 2) > 1 || Math.pow(x / 13.0, 2) + Math.pow((z + 4) / 11.0, 2) > 1;
				q.s(x, -2, z, FUNDO_LAGO);
				q.s(x, -1, z, borda ? PRISMARINE : (x + z) % 5 == 0 ? LANTERNA_MAR : AGUA);
				q.s(x, 0, z, borda ? CINZELADO : AGUA);
			}
		// Três véus: nascente no alto do paredão, queda na frente dele.
		BlockState cai = Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 8), beira = Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 1);
		for (int[] v : new int[][]{{-8, -6}, {-3, 3}, {6, 8}})
			for (int x = v[0]; x <= v[1]; x++) {
				q.s(x, 14, -4, AGUA);
				q.s(x, 14, -3, beira);
				for (int y = 1; y <= 13; y++)
					q.s(x, y, -3, cai);
			}
		for (int s : new int[]{-1, 1}) {
			q.banco(s * 12, 1, 7, Direction.SOUTH, 2, s > 0 ? Direction.WEST : Direction.EAST);
			q.s(s * 11, 1, 9, LUZ);
		}
		q.placaCom(-14, 2, 1, Direction.SOUTH, CINZELADO, ChatFormatting.DARK_AQUA, "Cascata do", "Bosque das", "Águas", "(do jogo)");
		q.s(-14, 1, 1, CINZELADO);
		l.finalizar();
	}

	/**
	 * Mirante da Terra (criação do jogo): torre quadrada com escadaria por dentro e, a 40 blocos do chão, um terraço
	 * redondo aberto para o sul, de onde se vê a Terra por cima da muralha. Frente (+z) ao norte.
	 */
	static void miranteDaTerra(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		int topo = LayoutColonia.Y_MIRANTE_TERRA - 1;
		piso(q, -7, -7, 7, 7, 0, QUARTZO_LISO, CALCITA);
		for (int x = -7; x <= 7; x++)
			for (int z = -7; z <= 7; z++) {
				boolean bx = Math.abs(x) == 7, bz = Math.abs(z) == 7;
				if (!bx && !bz)
					continue;
				int i = Math.abs(bx ? z : x);
				for (int y = 1; y < topo; y++)
					q.s(x, y, z, bx && bz || i == 3 ? (y % 10 == 0 ? CINZELADO : PILAR) : y % 10 == 0 ? PRISMARINE : i < 3 && y % 10 > 2 && y % 10 < 9 && y > 5 ? VIDRO : TIJOLO_QUARTZO);
			}
		for (int x = -1; x <= 1; x++)
			for (int y = 1; y <= 4; y++)
				q.s(x, y, 7, AR);
		q.placa(0, 5, 8, Direction.SOUTH, ChatFormatting.DARK_AQUA, "Mirante", "da Terra", "suba: a vista", "é para o sul");
		// Coluna de luz no vão da escada.
		for (int y = 1; y < topo; y++)
			q.s(0, y, 0, y % 6 == 0 ? LANTERNA_MAR : y % 6 == 3 ? Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState() : PILAR);
		// Terraço.
		for (int x = -11; x <= 11; x++)
			for (int z = -11; z <= 11; z++) {
				if (!Quadro.dentro(x, z, 11))
					continue;
				double r = Math.sqrt(x * x + z * z);
				boolean borda = Quadro.contorno(x, z, 11);
				q.s(x, topo, z, borda ? PRISMARINE : Math.round(r) == 9 ? CINZELADO : ((x + z) & 1) == 0 ? QUARTZO_LISO : CALCITA);
				if (r < 9.5 && r > 7.5)
					q.s(x, topo - 1, z, QUARTZO_LISO);
				if (borda) {
					q.s(x, topo + 1, z, VIDRO);
					if ((x + z) % 6 == 0)
						q.s(x, topo + 2, z, Blocks.END_ROD.defaultBlockState());
				}
			}
		// Cinco lances de oito degraus em volta do vão.
		Direction frente = q.d(Direction.EAST);
		for (int k = 0; k < 5; k++) {
			Quadro f = new Quadro(l, q.c, frente, 7, 7);
			escadaReta(f, -4, 1 + 8 * k, -6, Direction.EAST, 8, 2);
			if (k < 4)
				f.caixa(4, 8 + 8 * k, -6, 6, 8 + 8 * k, -4, QUARTZO_LISO);
			if (k == 4)
				for (int x = -1; x <= 3; x++)
					f.s(x, topo + 1, -4, x == -1 ? LUZ : MEIA);
			frente = frente.getClockWise();
		}
		// Bancos virados para a Terra (sul = -z local) e a placa.
		for (int s : new int[]{-1, 1}) {
			q.banco(s > 0 ? 3 : -5, topo + 1, -6, Direction.EAST, 3, Direction.NORTH);
			vaso(q, s * 6, topo + 1, -6, s + 4);
		}
		q.s(8, topo + 1, 0, CINZELADO);
		q.placaCom(8, topo + 2, 0, Direction.WEST, TIJOLO_QUARTZO, ChatFormatting.DARK_AQUA, "Ali está a", "Terra: escola", "de todos nós", "");
		q.s(8, topo + 1, 2, CINZELADO);
		q.placaCom(8, topo + 2, 2, Direction.WEST, TIJOLO_QUARTZO, ChatFormatting.DARK_BLUE, "Os mundos são", "solidários", "(LE, q. 176)", "");
		l.finalizar();
	}
}
