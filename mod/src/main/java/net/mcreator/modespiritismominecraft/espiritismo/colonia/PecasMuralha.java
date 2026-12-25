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
 * Muralha (5 de espessura, adarve a 11 blocos, frestas de luz verde-água), doze torres com agulha de cobre e os quatro
 * portões monumentais (arco de 9 × 9, casa do portão, duas torres altas, estandartes e sinalização de saída).
 * A muralha está no livro (Nosso Lar, caps. 3 e 9); as formas são inspiradas no filme de 2010.
 */
final class PecasMuralha {
	private PecasMuralha() {
	}

	/** Meia-largura (ao longo do muro) da casa do portão; o arco da muralha não escreve nesse trecho. */
	static final double MEIO_PORTAO = 12.5;
	static final int ALTURA_MURO = 11;

	static boolean noPortao(double ang) {
		for (int p : LayoutColonia.PORTOES)
			if (Math.abs(difAng(ang, p)) * Math.PI / 180 * LayoutColonia.R_MURO <= MEIO_PORTAO)
				return true;
		return false;
	}

	/** Um arco da muralha entre os ângulos a0 e a1 (graus), com as torres que caem nele. */
	static void muralha(Lote l, double a0, double a1) {
		int R = LayoutColonia.R_MURO;
		int[] cx = PlanoColonia.caixaArco(a0, a1, R - 3, R + 3);
		BlockState lajeQ = laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM);
		for (int x = cx[0]; x <= cx[2]; x++)
			for (int z = cx[1]; z <= cx[3]; z++) {
				double r = LayoutColonia.raio(x, z);
				if (Math.abs(r - R) > LayoutColonia.MEIA_MURALHA)
					continue;
				double ang = LayoutColonia.angulo(x, z);
				if (!entre(ang, a0, a1) || noPortao(ang))
					continue;
				boolean face = Math.abs(r - R) > 1.5, externo = r > R;
				int idx = (int) Math.round(ang * R * Math.PI / 180);
				boolean fresta = face && idx % 16 == 0, contraforte = face && idx % 16 == 8;
				if (face) {
					for (int y = 1; y < ALTURA_MURO; y++) {
						BlockState s;
						if (y == 1)
							s = DIORITO;
						else if (fresta && y >= 3 && y <= 7)
							s = y == 3 || y == 7 ? LUZ : VIDRO;
						else if (contraforte)
							s = y == ALTURA_MURO - 1 ? CINZELADO : PILAR;
						else
							s = y == 9 ? PRISMARINE : TIJOLO_QUARTZO;
						l.r(x, y, z, s);
					}
				}
				l.r(x, ALTURA_MURO, z, QUARTZO_LISO);
				if (face)
					l.r(x, ALTURA_MURO + 1, z, externo ? (idx % 2 == 0 ? TIJOLO_QUARTZO : lajeQ) : lajeQ);
			}
		Quadro q = new Quadro(l, l.origem(), Direction.SOUTH, 0, 0);
		for (double t = 22.5; t < 360; t += 45)
			for (double tt : new double[]{t, t + 22.5}) {
				if (tt % 90 == 0 || !entre(tt, a0, a1))
					continue;
				int[] c = LayoutColonia.polar(tt, R);
				torre(q, c[0], c[1], 18);
			}
		l.finalizar();
	}

	/** Torre redonda (raio 5) com janelas altas, terraço ameado e agulha de cobre. */
	static void torre(Quadro q, int cx, int cz, int alt) {
		q.tamborJanelas(cx, 1, alt, cz, 5, TIJOLO_QUARTZO, VIDRO, 4, alt - 6, alt - 2);
		q.anel(cx, 1, cz, 5, DIORITO);
		q.anel(cx, 9, cz, 5, PRISMARINE);
		q.anel(cx, alt, cz, 5, CINZELADO);
		q.disco(cx, alt + 1, cz, 6, QUARTZO_LISO);
		q.anel(cx, alt + 1, cz, 6, PRISMARINE);
		for (int x = -6; x <= 6; x++)
			for (int z = -6; z <= 6; z++)
				if (Quadro.contorno(x, z, 6) && ((x + z) & 1) == 0)
					q.s(cx + x, alt + 2, cz + z, TIJOLO_QUARTZO);
		q.cone(cx, alt + 2, cz, 4.2, 8, COBRE);
		q.s(cx, alt + 10, cz, OURO);
		q.s(cx, alt + 11, cz, Blocks.END_ROD.defaultBlockState());
		q.disco(cx, alt - 7, cz, 4, QUARTZO_LISO);
		q.s(cx, alt - 6, cz, LANTERNA_MAR);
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
				for (int y = 1; y <= 16; y++) {
					boolean vao = Math.abs(x) <= 4 && (y <= 7 || (y == 8 && Math.abs(x) <= 3) || (y == 9 && Math.abs(x) <= 2));
					if (vao) {
						q.s(x, y, z, AR);
						continue;
					}
					if (!face && Math.abs(x) > 5 && y < 16)
						continue; // miolo oco
					BlockState s = pilastra ? (y == 16 ? CINZELADO : PILAR) : y == 1 ? DIORITO : y == 12 ? PRISMARINE : y == 16 ? CINZELADO : TIJOLO_QUARTZO;
					q.s(x, y, z, s);
				}
				q.s(x, 17, z, QUARTZO_LISO);
				boolean beira = Math.abs(z) == 4 || Math.abs(x) == 12;
				if (beira)
					q.s(x, 18, z, Math.abs(x) == 12 && Math.abs(z) == 4 ? LUZ : ((x + z) & 1) == 0 ? TIJOLO_QUARTZO : laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
				if (Math.abs(x) <= 4)
					q.s(x, 0, z, x == 0 ? DIORITO : CALCITA);
			}
		for (int z = 5; z <= 6; z++)
			for (int x = -4; x <= 4; x++)
				q.s(x, 0, z, x == 0 ? DIORITO : CALCITA);
		for (int s : new int[]{-1, 1}) {
			q.s(0, 10, s * 4, OURO);
			q.s(s * 2, 10, 2, LANTERNA_MAR);
			q.s(s * 2, 10, -2, LANTERNA_MAR);
			// Frestas de luz nas faces, como nas torres do portão.
			for (int f : new int[]{-1, 1})
				for (int y = 3; y <= 10; y++)
					q.s(s * 10, y, f * 4, y == 3 || y == 10 ? LUZ : VIDRO);
			torre(q, s * 16, 0, 24);
			for (int f : new int[]{-1, 1}) {
				Direction face = f > 0 ? Direction.SOUTH : Direction.NORTH;
				q.s(s * 7, 9, f * 5, Blocks.LIGHT_BLUE_WALL_BANNER.defaultBlockState().setValue(WallBannerBlock.FACING, face));
			}
		}
		// Nome no alto (dos dois lados) e sinalização na altura dos olhos.
		q.placa(0, 11, 5, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Colônia", "NOSSO LAR", nome, "");
		q.placa(0, 11, -5, Direction.NORTH, ChatFormatting.DARK_GREEN, "Colônia", "NOSSO LAR", nome, "(saída)");
		q.placa(-5, 3, 5, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Colônia", "Nosso Lar", nome, "");
		q.placa(5, 3, 5, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Entre em paz.", "Aqui há amparo,", "estudo e", "trabalho.");
		q.placa(-5, 2, 5, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Procure o", "Posto de", "Orientação", "logo adiante");
		q.placa(-5, 3, -5, Direction.NORTH, ChatFormatting.DARK_RED, "Saída: " + nome, "Além dos muros,", "a transição", "para o Umbral");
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
