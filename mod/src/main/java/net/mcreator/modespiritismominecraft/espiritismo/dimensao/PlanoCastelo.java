package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

/**
 * Posto de Socorro Central: castelo-refúgio inspirado no Posto de Campo da Paz (Os Mensageiros, caps. 15 a 32):
 * muralha com caminho de ronda, fosso de água corrente, portão com campainha, torre de vigia com a grande bandeira
 * branca, pomar, enfermaria e pavilhão de repouso (caps. 16, 20 e 22). As hastes metálicas da muralha vêm da Mansão
 * Paz (Ação e Reação, cap. 3). As medidas, a planta e os materiais são do jogo.
 */
final class PlanoCastelo {
	static final int R = 28, RAIO_ESCUDO = 42, RAIO_OBRA = 46;
	/** Distância do centro até a chegada antiga dos que despertam (que não muda de lugar). */
	static final int Z_CHEGADA = 52;

	private PlanoCastelo() {
	}

	/** Dentro do octógono de raio {@code r}. */
	static boolean oct(int x, int z, int r) {
		return Math.max(Math.abs(x), Math.abs(z)) <= r && Math.abs(x) + Math.abs(z) <= Math.round(r * 1.4142);
	}

	/** {@code rampa}: altura do chão da chegada em relação ao piso do castelo. */
	static Canteiro desenhar(BlockPos o, int rampa) {
		Canteiro c = new Canteiro(o);
		terreno(c, rampa);
		muralha(c);
		portao(c);
		enfermaria(c);
		repouso(c);
		principal(c);
		torre(c);
		patio(c);
		pontos(c);
		return c;
	}

	private static boolean caminho(int x, int z) {
		int r2 = x * x + z * z, f2 = x * x + (z - 10) * (z - 10);
		return Math.abs(x) <= 2 && z >= -8 && z <= 25 || r2 <= 38 || f2 <= 30 || Math.abs(x) <= 11 && (z == 0 || z == 1) || Math.abs(x) <= 10 && (z == -8 || z == -9);
	}

	private static void terreno(Canteiro c, int rampa) {
		for (int x = -RAIO_OBRA; x <= RAIO_OBRA; x++)
			for (int z = -RAIO_OBRA; z <= RAIO_OBRA; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > RAIO_OBRA)
					continue;
				if (oct(x, z, 25))
					c.chao(x, 0, z, caminho(x, z) ? (Math.floorMod(x * 3 + z * 5, 7) == 0 ? Blocks.POLISHED_DIORITE : Blocks.CALCITE) : Blocks.MOSS_BLOCK);
				else if (oct(x, z, 29))
					c.chao(x, 0, z, Blocks.STONE_BRICKS);
				else if (oct(x, z, 33)) {
					// Fosso: a água fica rente às margens, então sair dele é só andar (ninguém fica preso).
					c.chao(x, -2, z, Math.floorMod(x * 5 + z * 3, 11) == 0 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE);
					c.tarde(x, -1, z, Blocks.WATER);
					c.tarde(x, 0, z, Blocks.WATER);
				} else if (oct(x, z, 34))
					c.chao(x, 0, z, Blocks.STONE_BRICKS);
				else if (d <= 41)
					c.chao(x, 0, z, Math.abs(x) <= 2 && z > 0 ? Blocks.CALCITE : Math.floorMod(x * 7 + z * 13, 5) == 0 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD);
				else
					c.talude(x, z, (int) Math.round(d) - 41);
			}
		// Caminho em rampa até a chegada de quem desperta no Umbral
		for (int z = 41; z <= Z_CHEGADA - 2; z++)
			for (int x = -2; x <= 2; x++)
				c.chao(x, Math.round(rampa * (z - 40) / (float) (Z_CHEGADA - 41)), z, Math.abs(x) == 2 ? Blocks.PACKED_MUD : Blocks.CALCITE);
		for (int x : new int[]{-4, 4}) {
			c.poste(x, 36, 3);
			c.poste(x, 40, 3);
		}
	}

	private static void muralha(Canteiro c) {
		for (int x = -R; x <= R; x++)
			for (int z = -R; z <= R; z++) {
				if (!oct(x, z, R) || oct(x, z, 25))
					continue;
				boolean fora = !oct(x, z, 27), dentro = oct(x, z, 26);
				int k = Math.floorMod(Math.abs(x) - Math.abs(z), 12);
				for (int y = 1; y <= 7; y++)
					c.set(x, y, z, y <= 2 ? Blocks.STONE_BRICKS : y == 7 ? Blocks.POLISHED_DIORITE : y == 5 && k == 0 && (fora || dentro) ? Blocks.SEA_LANTERN : Blocks.CALCITE);
				if (fora) {
					c.set(x, 8, z, Blocks.STONE_BRICKS);
					if (Math.floorMod(Math.abs(x) - Math.abs(z), 4) < 2)
						c.set(x, 9, z, Blocks.STONE_BRICKS);
					if (k == 4 || k == 5 && (x + z) % 2 != 0) {
						// "Máquinas" da defesa: luz e haste metálica. Assustam, não ferem.
						c.set(x, 9, z, Blocks.WAXED_COPPER_BULB.defaultBlockState().setValue(CopperBulbBlock.LIT, true));
						c.set(x, 10, z, Blocks.LIGHTNING_ROD);
					}
				} else if (dentro && k % 4 == 0 && !(z > 0 && Math.abs(x) >= 9 && Math.abs(x) <= 11))
					c.set(x, 8, z, Blocks.STONE_BRICK_WALL);
			}
		// Oito torreões nos vértices, abertos para a ronda passar
		int[][] v = {{12, 28}, {-12, 28}, {12, -28}, {-12, -28}, {28, 12}, {28, -12}, {-28, 12}, {-28, -12}};
		for (int[] t : v)
			for (int dx = -4; dx <= 4; dx++)
				for (int dz = -4; dz <= 4; dz++) {
					double d = Math.sqrt(dx * dx + dz * dz);
					int x = t[0] + dx, z = t[1] + dz;
					if (d > 3.6 || oct(x, z, 25))
						continue;
					boolean externo = !oct(x, z, 28);
					for (int y = 0; y <= 7; y++)
						c.set(x, y, z, y <= 2 ? Blocks.STONE_BRICKS : y == 7 ? Blocks.POLISHED_DIORITE : Blocks.CALCITE);
					c.vao(x, 8, z, x, 11, z);
					if (externo && d > 2.5)
						for (int y = 8; y <= 11; y++)
							c.set(x, y, z, (y == 9 || y == 10) && (dx == 0 || dz == 0) ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.CALCITE);
					c.set(x, 12, z, Blocks.DARK_PRISMARINE);
					if (d <= 2.3)
						c.set(x, 13, z, Blocks.DARK_PRISMARINE);
					if (d <= 1.1)
						c.set(x, 14, z, Blocks.DARK_PRISMARINE);
					if (d == 0) {
						c.set(x, 15, z, Blocks.SEA_LANTERN);
						c.set(x, 16, z, Blocks.LIGHTNING_ROD);
						c.lanterna(x, 11, z, true);
					}
				}
		// Apoio visível do teto dos torreões, do lado de dentro
		for (int[] t : v) {
			int sx = Integer.signum(t[0]), sz = Integer.signum(t[1]);
			boolean ns = Math.abs(t[1]) == 28;
			for (int l : new int[]{-3, 3}) {
				int x = ns ? t[0] + l : t[0] - 2 * sx, z = ns ? t[1] - 2 * sz : t[1] + l;
				if (!c.ocupado(x, 7, z) || !c.ocupado(x, 12, z))
					continue;
				for (int y = 8; y <= 11; y++)
					c.set(x, y, z, Blocks.STONE_BRICK_WALL);
			}
		}
	}

	private static void portao(Canteiro c) {
		// Fachada com duas bandeiras brancas
		for (int x = -6; x <= 6; x++)
			for (int z = 27; z <= 29; z++) {
				if (z == 29 && Math.abs(x) < 3)
					continue;
				for (int y = z == 29 ? 0 : 1; y <= (z == 27 ? 7 : 11); y++)
					c.set(x, y, z, y <= 2 ? Blocks.STONE_BRICKS : y == 11 ? Blocks.POLISHED_DIORITE : Blocks.CALCITE);
				if (z >= 28)
					c.vao(x, 12, z, x, 12, z);
				if (z == 28 && Math.floorMod(x, 2) == 0)
					c.set(x, 12, z, Blocks.STONE_BRICKS);
			}
		c.vao(-6, 8, 26, 6, 10, 27);
		for (int x = -8; x <= 8; x++)
			if (Math.abs(x) > 2)
				c.set(x, 8, 26, Blocks.STONE_BRICK_WALL);
		c.caixa(-2, 8, 26, 2, 8, 26, Blocks.STONE_BRICK_WALL);
		c.caixa(-2, 8, 28, 2, 9, 28, Blocks.LIGHT_BLUE_STAINED_GLASS);
		c.set(0, 10, 28, Blocks.SEA_LANTERN);
		for (int s : new int[]{-1, 1})
			for (int k = 4; k <= 5; k++)
				c.caixa(s * k, 4, 30, s * k, 9, 30, Blocks.WHITE_WOOL);
		// Passagem sempre aberta: o socorro não fecha a porta
		c.vao(-2, 1, 25, 2, 5, 30);
		for (int x = -2; x <= 2; x++) {
			for (int z = 25; z <= 29; z++)
				c.set(x, 0, z, Blocks.POLISHED_DIORITE);
			c.set(x, 5, 28, Blocks.IRON_BARS);
		}
		c.tarde(0, 5, 27, Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
		c.lanterna(-1, 5, 26, true);
		c.lanterna(1, 5, 26, true);
		c.placa(2, 2, 27, Direction.WEST, ChatFormatting.DARK_BLUE, "Posto de", "Socorro Central", "todos são", "bem-vindos");
		c.placa(-2, 2, 27, Direction.EAST, ChatFormatting.DARK_GREEN, "A defesa daqui", "afasta e não", "fere ninguém.", "Pode entrar");
		// Ponte sobre o fosso
		for (int z = 30; z <= 33; z++)
			for (int x = -3; x <= 3; x++) {
				c.set(x, 0, z, Math.abs(x) == 3 ? Blocks.STONE_BRICKS : Blocks.DARK_OAK_PLANKS);
				if (Math.abs(x) == 3)
					c.set(x, 1, z, Blocks.DARK_OAK_FENCE);
			}
		for (int x : new int[]{-3, 3})
			c.lanterna(x, 2, 33, false);
		// Escadas para o caminho de ronda, encostadas na face interna
		for (int s : new int[]{-1, 1})
			for (int k = 0; k <= 6; k++) {
				int x = s * (4 + k);
				for (int y = 1; y <= k; y++)
					c.set(x, y, 25, Blocks.STONE_BRICKS);
				c.set(x, k + 1, 25, Canteiro.escada(Blocks.STONE_BRICK_STAIRS, s > 0 ? Direction.EAST : Direction.WEST, false));
			}
		c.placa(3, 2, 25, Direction.NORTH, ChatFormatting.DARK_BLUE, "Caminho", "de ronda", "suba e veja", "o escudo");
	}

	private static void enfermaria(Canteiro c) {
		c.predio(-23, -8, -12, 9, 5, Blocks.SMOOTH_QUARTZ, Blocks.CALCITE, Blocks.QUARTZ_PILLAR, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, Blocks.BIRCH_PLANKS);
		c.telhado(-23, -8, -12, 9, 6, 4, Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE);
		c.caixa(-22, 6, -7, -13, 6, 8, Blocks.BIRCH_PLANKS);
		c.vao(-12, 1, 0, -12, 3, 1);
		for (int z = -7; z <= 8; z += 2) {
			c.cama(-22, z, Direction.WEST, Blocks.WHITE_BED);
			if (z < 8)
				mesinha(c, -22, z + 1);
			if (z == -1 || z == 1)
				continue;
			c.cama(-13, z, Direction.EAST, Blocks.WHITE_BED);
			if (z < 7 && z != -3)
				mesinha(c, -13, z + 1);
		}
		for (int z = -6; z <= 6; z += 4)
			c.lanterna(-17, 5, z, true);
		for (int z = -5; z <= 6; z++)
			c.tarde(-17, 1, z, Blocks.LIGHT_BLUE_CARPET);
		agua(c, -18, -7);
		c.set(-17, 1, -7, Blocks.BARREL);
		c.set(-16, 1, -7, Blocks.BARREL);
		c.placa(-18, 3, -7, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Enfermaria", "água, repouso", "e companhia", "sem pressa");
		c.placa(-11, 3, -1, Direction.EAST, ChatFormatting.DARK_BLUE, "Enfermaria", "", "clique num leito", "para repousar");
	}

	private static void repouso(Canteiro c) {
		// Teto firme e paredes abertas no alto (Os Mensageiros, cap. 22): penumbra e silêncio
		c.predio(12, -8, 23, 9, 5, Blocks.STRIPPED_BIRCH_WOOD, Blocks.CALCITE, Blocks.QUARTZ_PILLAR, Blocks.CALCITE, Blocks.BIRCH_PLANKS);
		c.telhado(12, -8, 23, 9, 6, 4, Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE);
		c.caixa(13, 6, -7, 22, 6, 8, Blocks.BIRCH_PLANKS);
		for (int x = 12; x <= 23; x++)
			for (int z = -8; z <= 9; z++) {
				boolean bx = x == 12 || x == 23, bz = z == -8 || z == 9;
				if (bx != bz && Math.floorMod(bx ? z + 8 : x - 12, 4) != 0)
					c.vao(x, 4, z, x, 5, z);
			}
		c.vao(12, 1, 0, 12, 3, 1);
		for (int z = -7; z <= 8; z += 2) {
			c.cama(22, z, Direction.EAST, Blocks.LIGHT_BLUE_BED);
			if (z != -1 && z != 1)
				c.cama(13, z, Direction.WEST, Blocks.LIGHT_BLUE_BED);
		}
		for (int z : new int[]{-5, 0, 5})
			c.lanterna(18, 5, z, true);
		for (int z = -6; z <= 7; z++)
			c.tarde(18, 1, z, Blocks.WHITE_CARPET);
		c.placa(11, 3, 2, Direction.WEST, ChatFormatting.DARK_BLUE, "Pavilhão de", "repouso", "fale baixo:", "alguém dorme");
	}

	private static void principal(Canteiro c) {
		int h = 6;
		c.predio(-13, -22, 13, -10, h, Blocks.SMOOTH_QUARTZ, Blocks.CALCITE, Blocks.QUARTZ_PILLAR, Blocks.WHITE_STAINED_GLASS_PANE, Blocks.BIRCH_PLANKS);
		c.telhado(-13, -22, 13, -10, h + 1, 5, Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE);
		c.caixa(-12, h + 1, -21, 12, h + 1, -11, Blocks.BIRCH_PLANKS);
		for (int x : new int[]{-5, 5})
			for (int z = -21; z <= -11; z++)
				for (int y = 1; y <= h; y++)
					c.set(x, y, z, Blocks.CALCITE);
		// Portas para o pátio e passagens entre as salas
		c.vao(-9, 1, -10, -8, 3, -10);
		c.vao(-1, 1, -10, 1, 4, -10);
		c.vao(8, 1, -10, 9, 3, -10);
		c.vao(-5, 1, -13, -5, 3, -12);
		c.vao(5, 1, -13, 5, 3, -12);
		// Varanda com colunas e trepadeira florida (cap. 16)
		for (int x = -10; x <= 10; x++) {
			c.set(x, 5, -9, Blocks.SMOOTH_QUARTZ);
			c.set(x, 5, -8, Blocks.SMOOTH_QUARTZ);
			if (Math.floorMod(x, 3) != 0)
				c.set(x, 6, -8, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
		}
		for (int x : new int[]{-10, -6, -3, 3, 6, 10})
			for (int y = 1; y <= 4; y++)
				c.set(x, y, -8, Blocks.QUARTZ_PILLAR);
		c.lanterna(-5, 4, -9, true);
		c.lanterna(5, 4, -9, true);
		c.placa(-10, 3, -9, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Refeitório", "do caldo", "", "sirva-se");
		c.placa(2, 3, -9, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Sala de prece", "", "ore com a", "tecla B");
		c.placa(10, 3, -9, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Arquivo e", "conversa", "saída assistida", "no atril");
		// Refeitório
		for (int z = -19; z <= -14; z++) {
			c.set(-9, 1, z, Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
			c.set(-11, 1, z, Canteiro.escada(Blocks.BIRCH_STAIRS, Direction.WEST, false));
			c.set(-7, 1, z, Canteiro.escada(Blocks.BIRCH_STAIRS, Direction.EAST, false));
		}
		agua(c, -8, -21);
		agua(c, -10, -21);
		c.set(-11, 1, -21, Blocks.SMOKER);
		c.set(-12, 1, -21, Blocks.BARREL);
		c.set(-12, 2, -21, Blocks.BARREL);
		c.set(-6, 1, -21, Blocks.CRAFTING_TABLE);
		c.placa(-10, 3, -21, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Caldo morno", "clique no", "caldeirão", "abaixo");
		c.placa(-8, 3, -21, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Água fresca", "clique no", "caldeirão", "abaixo");
		c.lanterna(-9, h, -19, true);
		c.lanterna(-9, h, -14, true);
		// Sala de prece: simples, sem altar nem imagens
		for (int z = -17; z <= -13; z += 2)
			for (int x = 1; x <= 3; x++) {
				c.set(x, 1, z, Canteiro.escada(Blocks.QUARTZ_STAIRS, Direction.SOUTH, false));
				c.set(-x, 1, z, Canteiro.escada(Blocks.QUARTZ_STAIRS, Direction.SOUTH, false));
			}
		c.caixa(-1, 1, -20, 1, 1, -20, Blocks.SMOOTH_QUARTZ);
		c.tarde(-1, 2, -20, Blocks.POTTED_WHITE_TULIP);
		c.tarde(1, 2, -20, Blocks.POTTED_AZURE_BLUET);
		c.caixa(-2, 2, -22, 2, 4, -22, Blocks.SEA_LANTERN);
		c.caixa(-2, 2, -21, 2, 4, -21, Blocks.LIGHT_BLUE_STAINED_GLASS);
		c.lanterna(-3, h, -14, true);
		c.lanterna(3, h, -14, true);
		// Arquivo e ponto de conversa
		for (int x = 6; x <= 12; x++)
			for (int y = 1; y <= 3; y++)
				c.set(x, y, -21, Blocks.BOOKSHELF);
		for (int z = -20; z <= -16; z++)
			for (int y = 1; y <= 3; y++)
				c.set(12, y, z, Blocks.BOOKSHELF);
		c.set(8, 1, -16, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH));
		c.set(12, 1, -13, Blocks.CARTOGRAPHY_TABLE);
		c.placa(12, 3, -13, Direction.WEST, ChatFormatting.DARK_GREEN, "Quadro de", "rotas", "clique na mesa", "abaixo");
		c.placa(6, 3, -16, Direction.EAST, ChatFormatting.DARK_GREEN, "Ponto de", "conversa", "clique no", "atril");
		c.placa(6, 3, -18, Direction.EAST, ChatFormatting.DARK_BLUE, "Fora da caridade", "não há", "salvação.", "ESE cap. XV");
		c.placa(6, 2, -18, Direction.EAST, ChatFormatting.DARK_BLUE, "O Espírito", "progride sempre;", "não retrograda.", "LE q. 118");
		c.lanterna(9, h, -18, true);
		c.lanterna(9, h, -13, true);
		c.set(9, 1, -19, Blocks.SMOOTH_QUARTZ_SLAB);
		c.set(8, 1, -19, Blocks.SMOOTH_QUARTZ_SLAB);
	}

	private static void torre(Canteiro c) {
		int cx = 14, cz = 14, topo = 22;
		for (int dx = -3; dx <= 3; dx++)
			for (int dz = -3; dz <= 3; dz++) {
				boolean borda = Math.abs(dx) == 3 || Math.abs(dz) == 3, canto = Math.abs(dx) == 3 && Math.abs(dz) == 3;
				c.set(cx + dx, 0, cz + dz, Blocks.SMOOTH_QUARTZ);
				if (!borda) {
					c.set(cx + dx, 8, cz + dz, Blocks.BIRCH_PLANKS);
					c.set(cx + dx, 15, cz + dz, Blocks.BIRCH_PLANKS);
				} else
					for (int y = 1; y < topo; y++)
						c.set(cx + dx, y, cz + dz, canto ? Blocks.QUARTZ_PILLAR : y <= 2 ? Blocks.STONE_BRICKS : y == 8 || y == 15 ? Blocks.POLISHED_DIORITE
								: (dx == 0 || dz == 0) && (y % 7 == 3 || y % 7 == 4) ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.CALCITE);
			}
		// Plataforma do vigia
		for (int dx = -4; dx <= 4; dx++)
			for (int dz = -4; dz <= 4; dz++) {
				c.set(cx + dx, topo, cz + dz, Blocks.POLISHED_DIORITE);
				if (Math.abs(dx) == 4 || Math.abs(dz) == 4) {
					c.set(cx + dx, topo + 1, cz + dz, Blocks.STONE_BRICKS);
					if (Math.floorMod(dx + dz, 2) == 0)
						c.set(cx + dx, topo + 2, cz + dz, Blocks.STONE_BRICKS);
				}
			}
		c.farol(cx, topo, cz);
		c.caixa(cx - 1, topo - 1, cz - 1, cx + 1, topo - 1, cz + 1, Blocks.SMOOTH_QUARTZ);
		c.vao(cx - 3, 1, cz, cx - 3, 3, cz);
		// Escada de mão encostada na parede sul
		for (int y = 1; y <= topo; y++) {
			c.vao(cx + 1, y, cz + 2, cx + 1, y, cz + 2);
			c.tarde(cx + 1, y, cz + 2, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
		}
		for (int y : new int[]{7, 14})
			c.lanterna(cx - 1, y, cz - 1, true);
		c.placa(cx - 4, 3, cz - 1, Direction.WEST, ChatFormatting.DARK_BLUE, "Torre de vigia", "a luz guia quem", "está perdido", "na névoa");
		// A grande bandeira branca (cap. 20)
		for (int y = topo + 3; y <= topo + 10; y++)
			c.set(cx + 4, y, cz - 4, Blocks.QUARTZ_PILLAR);
		c.caixa(cx + 5, topo + 7, cz - 4, cx + 9, topo + 9, cz - 4, Blocks.WHITE_WOOL);
	}

	private static void patio(Canteiro c) {
		// Cisterna com fonte
		for (int dx = -2; dx <= 2; dx++)
			for (int dz = -2; dz <= 2; dz++) {
				if (Math.abs(dx) == 2 && Math.abs(dz) == 2)
					continue;
				boolean borda = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				c.set(dx, 0, 10 + dz, Blocks.STONE_BRICKS);
				if (borda)
					c.set(dx, 1, 10 + dz, Blocks.SMOOTH_QUARTZ);
				else if (dx == 0 && dz == 0) {
					c.set(0, 1, 10, Blocks.QUARTZ_PILLAR);
					c.set(0, 2, 10, Blocks.SEA_LANTERN);
				} else {
					c.set(dx, 0, 10 + dz, Blocks.PRISMARINE);
					c.tarde(dx, 1, 10 + dz, Blocks.WATER);
				}
			}
		// Triagem: balcão coberto ao lado do portão
		for (int x : new int[]{5, 9})
			for (int z : new int[]{18, 22})
				for (int y = 1; y <= 3; y++)
					c.set(x, y, z, Blocks.QUARTZ_PILLAR);
		c.caixa(4, 4, 17, 10, 4, 23, Blocks.SMOOTH_QUARTZ_SLAB);
		for (int z = 19; z <= 21; z++)
			c.set(9, 1, z, z == 20 ? Blocks.BARREL : Blocks.BOOKSHELF);
		agua(c, 8, 18);
		c.lanterna(7, 3, 20, true);
		c.set(7, 4, 20, Blocks.SMOOTH_QUARTZ);
		c.placa(4, 2, 18, Direction.WEST, ChatFormatting.DARK_GREEN, "Triagem e", "acolhimento", "fale com o", "socorrista");
		// Pomar e jardins (cap. 16)
		int[][] arvores = {{-9, 13}, {-14, 13}, {-11, 18}, {-16, 17}, {-7, 22}, {-19, 13}, {8, -4}, {-8, -4}, {8, 5}, {-8, 5}};
		for (int[] a : arvores)
			c.arvore(a[0], a[1], 4);
		Block[] flores = {Blocks.WHITE_TULIP, Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY, Blocks.LILY_OF_THE_VALLEY, Blocks.CORNFLOWER};
		for (int x = -24; x <= 24; x++)
			for (int z = -24; z <= 24; z++)
				if (oct(x, z, 24) && !caminho(x, z) && !c.ocupado(x, 0, z) && !c.ocupado(x, 1, z) && Math.floorMod(x * 31 + z * 17 + x * z, 9) == 0)
					c.tarde(x, 1, z, flores[Math.floorMod(x + z * 3, flores.length)]);
		for (int[] p : new int[][]{{-4, 4}, {4, 4}, {-4, -5}, {4, -5}, {-4, 16}, {4, 15}, {-4, 21}}) {
			c.vao(p[0], 1, p[1], p[0], 1, p[1]);
			c.poste(p[0], p[1], 3);
		}
		for (int z = 14; z <= 16; z++)
			c.set(-5, 1, z, Canteiro.escada(Blocks.BIRCH_STAIRS, Direction.WEST, false));
		c.set(0, 0, 0, Blocks.SEA_LANTERN);
		c.set(0, 0, -4, Blocks.SEA_LANTERN);
		// Pátio da chegada dos resgates
		for (int x = -1; x <= 1; x++)
			for (int z = 18; z <= 20; z++)
				c.set(x, 0, z, x == 0 && z == 19 ? Blocks.SEA_LANTERN : Blocks.SMOOTH_QUARTZ);
	}

	private static void pontos(Canteiro c) {
		c.ponto("", 0, 1, 0);
		c.ponto("_porta", 0, 1, 23);
		c.ponto("_chegada", 0, 1, 19);
		c.ponto("_saida", 0, 1, 19);
		c.ponto("_triagem", 7, 1, 20);
		c.ponto("_conversa", 8, 1, -16);
		c.ponto("_leito", -16, 1, 1);
		c.ponto("_caldo", -10, 1, -21);
		c.ponto("_agua", -8, 1, -21);
		c.ponto("_rotas", 12, 1, -13);
		c.ponto("_enfermaria", -17, 1, 0);
		c.ponto("_repouso", 17, 1, 1);
		c.ponto("_refeitorio", -8, 1, -12);
		c.ponto("_prece", 0, 1, -18);
		c.ponto("_arquivo", 8, 1, -12);
		c.ponto("_torre", 12, 1, 14);
		c.ponto("_portaria", -2, 1, 22);
		c.ponto("_ronda", 0, 8, 27);
		c.ponto("_paciente_0", -22, 1, -7);
		c.ponto("_paciente_1", -22, 1, -3);
		c.ponto("_paciente_2", -13, 1, -5);
		c.ponto("_paciente_3", -13, 1, 5);
	}

	static void mesinha(Canteiro c, int x, int z) {
		c.set(x, 1, z, Blocks.STRIPPED_BIRCH_LOG);
		c.tarde(x, 2, z, Math.floorMod(z, 4) == 0 ? Blocks.POTTED_AZURE_BLUET : Blocks.POTTED_WHITE_TULIP);
	}

	static void agua(Canteiro c, int x, int z) {
		c.set(x, 1, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
	}
}
