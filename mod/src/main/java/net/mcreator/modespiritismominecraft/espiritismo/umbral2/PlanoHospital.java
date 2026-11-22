package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * Colônia de Recuperação com o hospital INSPIRADO no Hospital Maria de Nazaré (Memórias de um Suicida, 1ª parte,
 * cap. III). Construído só com o que a obra descreve [B]: planície branca "como de neve", portão com torres
 * (Torre de Vigia), bifurcação com placas (Psiquiátrico à direita, Isolamento à esquerda, Hospital ao centro),
 * hospital em parque SEM muralha (cercas vivas, lírios, rosas, água límpida), arcadas e colunas, enfermaria com
 * portas de vidro de molduras azuis, quartos de 10 leitos, lareira, banho e caldo. Simplificações [D]: sem fosso
 * nem ponte levadiça; Psiquiátrico e Isolamento só como fachada; sem separação por gênero; o nome visível na
 * entrada é "Colônia de Recuperação" (FONTES §4.5).
 * <p>
 * Coordenadas relativas ao centro H; o portão fica ao norte (z menor). Piso caminhável em {@link LayoutVale#HOSP_Y}.
 */
public final class PlanoHospital {
	private static final BlockState AR = Blocks.AIR.defaultBlockState();
	public static final int M = LayoutVale.HOSP_MEIO;

	private PlanoHospital() {
	}

	/** Pontos de interação relativos ao centro (dx, dy, dz). */
	public static Map<String, BlockPos> relativos() {
		Map<String, BlockPos> m = new LinkedHashMap<>();
		m.put("chegada", new BlockPos(0, 0, -M + 5));
		m.put("painel", new BlockPos(3, 0, -M + 6));
		m.put("recepcao", new BlockPos(9, 0, -23));
		m.put("conversa", new BlockPos(0, 0, 7));
		m.put("banho", new BlockPos(-5, 0, 20));
		m.put("caldo", new BlockPos(5, 0, 20));
		m.put("lareira", new BlockPos(0, 0, 21));
		m.put("leito", new BlockPos(-12, 0, 5));
		return m;
	}

	public static BlockPos ponto(LayoutVale l, String nome) {
		BlockPos r = relativos().get(nome);
		return r == null ? null : l.hospital().offset(r);
	}

	private static boolean noPredio(int dx, int dz) {
		return dx >= -14 && dx <= 14 && dz >= -2 && dz <= 22;
	}

	public static List<ObrasUmbral2.Op> plano(LayoutVale l) {
		List<ObrasUmbral2.Op> ops = new ArrayList<>();
		BlockPos h = l.hospital();
		int y = h.getY(); // piso caminhável
		int hx = h.getX(), hz = h.getZ();
		// 1. Planície branca e parque (suporte primeiro)
		for (int dx = -M; dx <= M; dx++)
			for (int dz = -M; dz <= M; dz++) {
				int x = hx + dx, z = hz + dz;
				boolean parque = dx >= -24 && dx <= 24 && dz >= -8 && dz <= 28 && !noPredio(dx, dz);
				boolean caminho = Math.abs(dx) <= 2 && dz < -2;
				BlockState topo = caminho ? Blocks.WHITE_CONCRETE.defaultBlockState() : parque ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.SNOW_BLOCK.defaultBlockState();
				ops.add(ObrasUmbral2.Op.coluna(x, y - 5, y - 2, z, Blocks.CALCITE.defaultBlockState()));
				ops.add(ObrasUmbral2.Op.set(x, y - 1, z, topo));
				ops.add(ObrasUmbral2.Op.coluna(x, y, y + 24, z, AR));
			}
		// 2. Muralha de entrada com seis torres e o portão; a Torre de Vigia é a maior
		BlockState muro = Blocks.QUARTZ_BRICKS.defaultBlockState();
		int zm = hz - M;
		for (int dx = -18; dx <= 18; dx++) {
			boolean portao = Math.abs(dx) <= 2;
			ops.add(ObrasUmbral2.Op.coluna(hx + dx, y, y + 6, zm, portao ? AR : muro));
			if (portao)
				ops.add(ObrasUmbral2.Op.set(hx + dx, y + 5, zm, muro));
		}
		for (int tx : new int[]{-18, -11, -4, 4, 11, 18}) {
			int alto = tx == 4 ? 14 : 10;
			for (int a = -1; a <= 1; a++)
				for (int b = -1; b <= 1; b++)
					ops.add(ObrasUmbral2.Op.coluna(hx + tx + a, y, y + alto, zm + b, Blocks.WHITE_CONCRETE.defaultBlockState()));
			ops.add(ObrasUmbral2.Op.set(hx + tx, y + alto + 1, zm, tx == 4 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.LANTERN.defaultBlockState()));
		}
		ops.add(ObrasUmbral2.Op.placa(new BlockPos(hx, y, zm - 2), placa(8), ChatFormatting.AQUA, "Colônia de", "Recuperação", "seja bem-vindo", ""));
		ops.add(ObrasUmbral2.Op.placa(new BlockPos(hx + 3, y, zm + 6), placa(8), ChatFormatting.GRAY, "Torre de Vigia", "à direita", "do portão", ""));
		// 3. Recepção (Vigilância): pavilhão com colunas
		for (int dx = 6; dx <= 12; dx++)
			for (int dz = -26; dz <= -20; dz++) {
				ops.add(ObrasUmbral2.Op.set(hx + dx, y - 1, hz + dz, Blocks.SMOOTH_QUARTZ.defaultBlockState()));
				ops.add(ObrasUmbral2.Op.set(hx + dx, y + 4, hz + dz, Blocks.QUARTZ_BLOCK.defaultBlockState()));
				if ((dx == 6 || dx == 12) && (dz == -26 || dz == -20))
					ops.add(ObrasUmbral2.Op.coluna(hx + dx, y, y + 3, hz + dz, Blocks.QUARTZ_PILLAR.defaultBlockState()));
			}
		ops.add(ObrasUmbral2.Op.set(hx + 9, y + 3, hz - 23, Blocks.LANTERN.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(l.hospital().offset(relativos().get("recepcao")), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.WEST)));
		ops.add(ObrasUmbral2.Op.placa(new BlockPos(hx + 5, y, hz - 19), placa(8), ChatFormatting.WHITE, "Recepção", "nome e", "\"como se sente?\"", ""));
		// painel de estudo da Colônia
		ops.add(ObrasUmbral2.Op.set(l.hospital().offset(relativos().get("painel")), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.NORTH)));
		// 4. Bifurcação: Psiquiátrico (direita de quem entra = oeste), Isolamento (esquerda = leste), Hospital ao centro
		ops.add(ObrasUmbral2.Op.placa(new BlockPos(hx - 4, y, hz - 12), placa(8), ChatFormatting.WHITE, "Psiquiátrico", "→", "(só fachada)", ""));
		ops.add(ObrasUmbral2.Op.placa(new BlockPos(hx + 4, y, hz - 12), placa(8), ChatFormatting.WHITE, "Isolamento", "←", "(só fachada)", ""));
		ops.add(ObrasUmbral2.Op.placa(new BlockPos(hx, y, hz - 10), placa(8), ChatFormatting.AQUA, "Hospital Maria", "de Nazaré", "(inspirado", "na obra) ↑"));
		for (int lado : new int[]{-1, 1})
			for (int k = 20; k <= 30; k++) {
				int x = hx + lado * k;
				ops.add(ObrasUmbral2.Op.coluna(x, y, y + 6, hz - 12, k == 25 ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState()));
			}
		// 5. Hospital Matriz: arcadas abertas na frente (sem muralha), paredes brancas, torres e terraço
		BlockState quartzo = Blocks.QUARTZ_BLOCK.defaultBlockState();
		for (int dx = -14; dx <= 14; dx++)
			for (int dz = -2; dz <= 22; dz++) {
				int x = hx + dx, z = hz + dz;
				ops.add(ObrasUmbral2.Op.set(x, y - 1, z, Blocks.SMOOTH_QUARTZ.defaultBlockState()));
				ops.add(ObrasUmbral2.Op.set(x, y + 6, z, (dx % 6 == 0 && dz % 6 == 0) ? Blocks.SEA_LANTERN.defaultBlockState() : quartzo));
				boolean lateral = Math.abs(dx) == 14 || dz == 22;
				if (lateral) {
					boolean janela = (dx + dz) % 3 == 0;
					ops.add(ObrasUmbral2.Op.coluna(x, y, y + 5, z, Blocks.QUARTZ_BRICKS.defaultBlockState()));
					if (janela)
						ops.add(ObrasUmbral2.Op.coluna(x, y + 2, y + 3, z, Blocks.GLASS.defaultBlockState()));
				} else if (dz == -2 && dx % 3 == 0)
					ops.add(ObrasUmbral2.Op.coluna(x, y, y + 5, z, Blocks.QUARTZ_PILLAR.defaultBlockState()));
				else if (dz == -2)
					ops.add(ObrasUmbral2.Op.set(x, y + 5, z, Blocks.QUARTZ_BRICKS.defaultBlockState()));
				// Galeria: portas de vidro com molduras azuis (ninguém fica sozinho)
				else if (dz == 2 && Math.abs(dx) >= 2)
					ops.add(ObrasUmbral2.Op.coluna(x, y, y + 4, z, dx % 4 == 0 ? Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState() : Blocks.GLASS.defaultBlockState()));
			}
		for (int[] t : new int[][]{{-14, 22}, {14, 22}})
			for (int a = -1; a <= 1; a++)
				for (int b = -1; b <= 1; b++)
					ops.add(ObrasUmbral2.Op.coluna(hx + t[0] + a, y, y + 11, hz + t[1] + b, Blocks.QUARTZ_BRICKS.defaultBlockState()));
		// Enfermaria: dez leitos (cinco de cada lado)
		for (int dz : new int[]{5, 8, 11, 14, 17})
			for (int lado : new int[]{-1, 1}) {
				Direction cabeca = lado < 0 ? Direction.WEST : Direction.EAST;
				BlockState cama = Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, cabeca);
				ops.add(ObrasUmbral2.Op.set(hx + lado * 12, y, hz + dz, cama.setValue(BedBlock.PART, BedPart.FOOT)));
				ops.add(ObrasUmbral2.Op.set(hx + lado * 13, y, hz + dz, cama.setValue(BedBlock.PART, BedPart.HEAD)));
			}
		// Lareira (recuo de tijolos na parede do fundo) e o quadro luminoso acima
		for (int dx = -2; dx <= 2; dx++)
			ops.add(ObrasUmbral2.Op.coluna(hx + dx, y, y + 3, hz + 21, Blocks.BRICKS.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(hx, y, hz + 21, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true).setValue(CampfireBlock.FACING, Direction.NORTH)));
		ops.add(ObrasUmbral2.Op.set(hx, y + 1, hz + 21, AR));
		for (int dx = -1; dx <= 1; dx++)
			ops.add(ObrasUmbral2.Op.coluna(hx + dx, y + 4, y + 5, hz + 21, Blocks.SEA_LANTERN.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(hx, y, hz + 20, Blocks.IRON_BARS.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(l.hospital().offset(relativos().get("banho")), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3)));
		ops.add(ObrasUmbral2.Op.set(l.hospital().offset(relativos().get("caldo")), Blocks.BARREL.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(l.hospital().offset(relativos().get("conversa")), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.NORTH)));
		ops.add(ObrasUmbral2.Op.placa(l.hospital().offset(-5, 0, 18), placa(8), ChatFormatting.WHITE, "Banho", "", "", ""));
		ops.add(ObrasUmbral2.Op.placa(l.hospital().offset(5, 0, 18), placa(8), ChatFormatting.WHITE, "Caldo morno", "", "", ""));
		ops.add(ObrasUmbral2.Op.placa(l.hospital().offset(2, 0, 19), placa(8), ChatFormatting.WHITE, "Lareira", "", "", ""));
		// 6. Parque: cerca viva (sem muralha), lírios, rosas, tanque com água límpida e cascata
		BlockState azaleia = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
		for (int dx = -24; dx <= 24; dx++)
			for (int dz = -8; dz <= 28; dz++) {
				if (noPredio(dx, dz))
					continue;
				int x = hx + dx, z = hz + dz;
				boolean cerca = (dz == -8 || dz == 28 || Math.abs(dx) == 24) && !(Math.abs(dx) <= 2 && dz == -8);
				boolean tanque = dx >= 17 && dx <= 23 && dz >= 4 && dz <= 12;
				if (tanque) {
					ops.add(ObrasUmbral2.Op.set(x, y - 2, z, Blocks.CALCITE.defaultBlockState()));
					ops.add(ObrasUmbral2.Op.set(x, y - 1, z, Blocks.WATER.defaultBlockState()));
				} else if (cerca) {
					ops.add(ObrasUmbral2.Op.coluna(x, y, y + 1, z, azaleia));
				} else if (Math.abs(dx) > 2) {
					int r = Math.floorMod(dx * 31 + dz * 17, 11);
					if (r == 0)
						ops.add(ObrasUmbral2.Op.set(x, y, z, Blocks.LILY_OF_THE_VALLEY.defaultBlockState()));
					else if (r == 5 && (dz == -5 || dz == 25)) {
						ops.add(ObrasUmbral2.Op.set(x, y, z, Blocks.ROSE_BUSH.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER)));
						ops.add(ObrasUmbral2.Op.set(x, y + 1, z, Blocks.ROSE_BUSH.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER)));
					}
				}
			}
		ops.add(ObrasUmbral2.Op.coluna(hx + 20, y - 1, y + 1, hz + 8, Blocks.QUARTZ_PILLAR.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(hx + 20, y + 2, hz + 8, Blocks.WATER.defaultBlockState()));
		// 7. Identidade visual: bioma da Colônia
		for (int cx = (hx - M) >> 4; cx <= (hx + M) >> 4; cx++)
			for (int cz = (hz - M) >> 4; cz <= (hz + M) >> 4; cz++)
				ops.add(ObrasUmbral2.Op.bioma(cx, cz, "umbral_colonia"));
		return ops;
	}

	private static BlockState placa(int rot) {
		return Blocks.BIRCH_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rot);
	}

	/** Chão firme imediato na chegada do comboio (antes de a obra chegar lá). */
	public static List<ObrasUmbral2.Op> chegadaImediata(LayoutVale l) {
		List<ObrasUmbral2.Op> ops = new ArrayList<>();
		BlockPos c = l.hospitalChegada();
		for (int dx = -2; dx <= 2; dx++)
			for (int dz = -2; dz <= 2; dz++) {
				ops.add(ObrasUmbral2.Op.coluna(c.getX() + dx, c.getY() - 3, c.getY() - 1, c.getZ() + dz, Blocks.WHITE_CONCRETE.defaultBlockState()));
				ops.add(ObrasUmbral2.Op.coluna(c.getX() + dx, c.getY(), c.getY() + 3, c.getZ() + dz, AR));
			}
		return ops;
	}
}
