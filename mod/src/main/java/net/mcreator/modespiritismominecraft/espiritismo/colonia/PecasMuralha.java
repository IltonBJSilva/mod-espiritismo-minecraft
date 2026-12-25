package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import static net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas.*;

/**
 * Muralha (7 de espessura, adarve a 16 blocos, frestas de luz verde-água), 24 torres com agulha de cobre e os quatro
 * portões monumentais (arco de 9 × 12, casa do portão, duas torres altas, estandartes e sinalização de saída).
 * O pano de muro é desenhado coluna a coluna ({@link #coluna}); torres e portões são carimbos.
 * A muralha está no livro (Nosso Lar, caps. 3 e 9); as formas são inspiradas no filme de 2010.
 */
final class PecasMuralha {
	private PecasMuralha() {
	}

	/** Meia-largura (ao longo do muro) da casa do portão; o arco da muralha não escreve nesse trecho. */
	static final double MEIO_PORTAO = 12.5;
	static final int ALTURA_MURO = 16;

	static boolean noPortao(double ang) {
		for (int p : LayoutColonia.PORTOES)
			if (Math.abs(difAng(ang, p)) * Math.PI / 180 * LayoutColonia.R_MURO <= MEIO_PORTAO)
				return true;
		return false;
	}

	private static final BlockState LAJE_Q = laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM);

	/** Uma coluna do pano de muro (os trechos dos portões ficam livres). */
	static void coluna(Cidade.Quadra q, int lx, int lz, int x, int z, double r) {
		int R = LayoutColonia.R_MURO;
		double ang = LayoutColonia.angulo(x, z);
		if (noPortao(ang))
			return;
		boolean face = Math.abs(r - R) > 1.5, externo = r > R;
		int idx = (int) Math.round(ang * R * Math.PI / 180);
		boolean fresta = face && idx % 16 == 0, contraforte = face && idx % 16 >= 7 && idx % 16 <= 9;
		if (face)
			for (int y = 1; y < ALTURA_MURO; y++) {
				BlockState s;
				if (y <= 2)
					s = DIORITO;
				else if (fresta && y >= 4 && y <= 11)
					s = y == 4 || y == 11 ? LUZ : VIDRO;
				else if (contraforte)
					s = y == ALTURA_MURO - 1 ? CINZELADO : PILAR;
				else
					s = y == 13 ? PRISMARINE : TIJOLO_QUARTZO;
				// Trepadeira em manchas na face de fora (muralha antiga: filme).
				if (externo && y > 2 && s.is(Blocks.QUARTZ_BRICKS)) {
					double m = Paisagem.mancha(idx, 0, 13, 31);
					if (m > 0.55 && y < 3 + (m - 0.55) * 26 + Paisagem.sorte(idx, y, 5) % 3)
						s = (Paisagem.sorte(idx, y, 6) % 4 == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES).defaultBlockState()
								.setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
				}
				q.por(lx, y, lz, s);
			}
		q.por(lx, ALTURA_MURO, lz, QUARTZO_LISO);
		if (Math.abs(r - R) > 2.5)
			q.por(lx, ALTURA_MURO + 1, lz, externo ? (idx % 4 < 2 ? TIJOLO_QUARTZO : LAJE_Q) : LAJE_Q);
	}

	/** Ângulos das 24 torres da muralha. */
	static java.util.List<Double> torres() {
		return TORRES;
	}

	private static final java.util.List<Double> TORRES = java.util.stream.IntStream.range(0, 24).mapToObj(i -> 7.5 + 15 * i).toList();

	static void torreDaMuralha(Lote l, double ang) {
		int[] c = LayoutColonia.polar(ang, LayoutColonia.R_MURO);
		torre(new Quadro(l, l.origem(), Direction.SOUTH, 0, 0), c[0], c[1], 27, 6);
	}

	/** Torre redonda com janelas altas, terraço ameado e agulha de cobre. */
	static void torre(Quadro q, int cx, int cz, int alt, int raio) {
		q.tamborJanelas(cx, 1, alt, cz, raio, TIJOLO_QUARTZO, VIDRO, 6, alt - 8, alt - 2);
		q.anel(cx, 1, cz, raio, DIORITO);
		q.anel(cx, 13, cz, raio, PRISMARINE);
		q.anel(cx, alt, cz, raio, CINZELADO);
		q.disco(cx, alt + 1, cz, raio + 1, QUARTZO_LISO);
		q.anel(cx, alt + 1, cz, raio + 1, PRISMARINE);
		for (int x = -raio - 1; x <= raio + 1; x++)
			for (int z = -raio - 1; z <= raio + 1; z++)
				if (Quadro.contorno(x, z, raio + 1) && ((x + z) & 1) == 0)
					q.s(cx + x, alt + 2, cz + z, TIJOLO_QUARTZO);
		q.cone(cx, alt + 2, cz, raio - 0.8, 11, COBRE);
		q.s(cx, alt + 13, cz, OURO);
		q.s(cx, alt + 14, cz, Blocks.END_ROD.defaultBlockState());
		q.disco(cx, alt - 9, cz, raio - 1, QUARTZO_LISO);
		q.s(cx, alt - 8, cz, LANTERNA_MAR);
	}

	/** Portão monumental {@code i} (índice em {@link LayoutColonia#PORTOES}). Frente local (+z) = lado de fora. */
	static void portao(Lote l, int i) {
		int ang = LayoutColonia.PORTOES[i];
		int[] c = LayoutColonia.polar(ang, LayoutColonia.R_MURO);
		Direction fora = switch (ang) {
			case 270 -> Direction.NORTH;
			case 90 -> Direction.SOUTH;
			case 0 -> Direction.EAST;
			default -> Direction.WEST;
		};
		Quadro q = new Quadro(l, l.origem().offset(c[0], 0, c[1]), fora, 12, 4);
		String nome = "Portão " + LayoutColonia.PONTOS_CARDEAIS[i];
		for (int x = -12; x <= 12; x++)
			for (int z = -4; z <= 4; z++) {
				boolean face = Math.abs(z) == 4 || Math.abs(x) == 12;
				boolean pilastra = face && (Math.abs(x) == 5 || Math.abs(x) == 12 || Math.abs(x) == 8 && Math.abs(z) == 4);
				for (int y = 1; y <= 22; y++) {
					boolean vao = Math.abs(x) <= 4 && (y <= 10 || (y == 11 && Math.abs(x) <= 3) || (y == 12 && Math.abs(x) <= 2));
					if (vao) {
						q.s(x, y, z, AR);
						continue;
					}
					if (!face && Math.abs(x) > 5 && y < 22)
						continue; // miolo oco
					BlockState s = pilastra ? (y == 22 ? CINZELADO : PILAR) : y <= 2 ? DIORITO : y == 17 ? PRISMARINE : y == 22 ? CINZELADO : TIJOLO_QUARTZO;
					q.s(x, y, z, s);
				}
				q.s(x, 23, z, QUARTZO_LISO);
				boolean beira = Math.abs(z) == 4 || Math.abs(x) == 12;
				if (beira)
					q.s(x, 24, z, Math.abs(x) == 12 && Math.abs(z) == 4 ? LUZ : ((x + z) & 1) == 0 ? TIJOLO_QUARTZO : laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
				if (Math.abs(x) <= 4)
					q.s(x, 0, z, x == 0 ? DIORITO : CALCITA);
			}
		for (int z = 5; z <= 6; z++)
			for (int x = -4; x <= 4; x++)
				q.s(x, 0, z, x == 0 ? DIORITO : CALCITA);
		for (int s : new int[]{-1, 1}) {
			q.s(0, 13, s * 4, OURO);
			q.s(s * 2, 13, 2, LANTERNA_MAR);
			q.s(s * 2, 13, -2, LANTERNA_MAR);
			// Frestas de luz nas faces, como nas torres do portão.
			for (int f : new int[]{-1, 1})
				for (int y = 3; y <= 14; y++)
					q.s(s * 10, y, f * 4, y == 3 || y == 14 ? LUZ : VIDRO);
			torre(q, s * 18, 0, 36, 6);
			for (int f : new int[]{-1, 1}) {
				Direction face = f > 0 ? Direction.SOUTH : Direction.NORTH;
				q.s(s * 7, 12, f * 5, Blocks.LIGHT_BLUE_WALL_BANNER.defaultBlockState().setValue(WallBannerBlock.FACING, face));
			}
		}
		// Nome no alto (dos dois lados) e sinalização na altura dos olhos.
		q.placa(0, 14, 5, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Colônia", "NOSSO LAR", nome, "");
		q.placa(0, 14, -5, Direction.NORTH, ChatFormatting.DARK_GREEN, "Colônia", "NOSSO LAR", nome, "(saída)");
		q.placa(-5, 3, 5, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Colônia", "Nosso Lar", nome, "");
		q.placa(5, 3, 5, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Entre em paz.", "Aqui há amparo,", "estudo e", "trabalho.");
		q.placa(-5, 2, 5, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Procure o", "Posto de", "Orientação", "logo adiante");
		q.placa(-5, 3, -5, Direction.NORTH, ChatFormatting.DARK_RED, nome, "Saída. Além,", "a transição", "para o Umbral");
		q.placa(5, 3, -5, Direction.NORTH, ChatFormatting.DARK_BLUE, "Saia só", "acompanhado de", "um mensageiro", "(Posto ao lado)");
		q.placa(5, 2, -5, Direction.NORTH, ChatFormatting.DARK_BLUE, "Sem preparo,", "pode-se perder", "o rumo.", "Ajuda: tecla H");
		// Do lado de fora: postes e estelas de aviso.
		for (int s : new int[]{-1, 1}) {
			poste(l, q.p(s * 7, 1, 8), 4);
			BlockPos estela = q.p(s * 6, 1, 11);
			l.bloco(estela, CINZELADO);
			l.bloco(estela.above(), TIJOLO_QUARTZO);
			l.bloco(estela.above(2), LUZ);
		}
		q.placa(-6, 2, 12, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Colônia", "Nosso Lar", "portões sempre", "abertos ao bem");
		q.placa(6, 2, 12, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Quem chega", "cansado", "encontra", "acolhimento");
		q.placa(-6, 2, 10, Direction.NORTH, ChatFormatting.DARK_RED, "Atenção:", "daqui em diante,", "região de", "transição");
		q.placa(6, 2, 10, Direction.NORTH, ChatFormatting.DARK_RED, "A colônia fica", "atrás de você.", "Volte quando", "quiser.");
		l.finalizar();
	}
}
