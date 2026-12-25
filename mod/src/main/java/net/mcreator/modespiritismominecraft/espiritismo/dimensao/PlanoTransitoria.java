package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

/**
 * Casa Transitória (Obreiros da Vida Eterna, caps. 4 a 10): casarão baixo e simples, sem jardim nem enfeite, com
 * holofotes, agulha de aviso, Sala Consagrada, gabinete médico e enfermaria; em volta, as faixas deitadas no chão, um
 * anel de uns cinco metros de largura que empurra para fora. A forma circular, o anel de luz e o interior em tom de
 * pêssego são inspirados no visual do trailer de Nosso Lar 3; a planta é do jogo.
 */
final class PlanoTransitoria {
	static final int RAIO_ESCUDO = 31, RAIO_OBRA = 36;

	private PlanoTransitoria() {
	}

	private static int teto(double r) {
		return 6 + (int) Math.round(3 * (1 - r * r / (18.5 * 18.5)));
	}

	static Canteiro desenhar(BlockPos o) {
		Canteiro c = new Canteiro(o);
		for (int x = -RAIO_OBRA; x <= RAIO_OBRA; x++)
			for (int z = -RAIO_OBRA; z <= RAIO_OBRA; z++) {
				double r = Math.sqrt(x * x + z * z), g = Math.toDegrees(Math.atan2(z, x)) + 180;
				if (r > RAIO_OBRA)
					continue;
				if (r > RAIO_ESCUDO)
					c.talude(x, z, (int) Math.ceil(r) - RAIO_ESCUDO);
				else if (r >= 25.5 && r < 30.5) {
					int k = (int) (r - 25.5);
					c.chao(x, 0, z, k == 0 || k == 4 ? Blocks.SEA_LANTERN : k == 2 && Math.floorMod((int) (g / 7.5), 2) == 0 ? Blocks.LIGHT_BLUE_CONCRETE : Blocks.BLACK_CONCRETE);
				} else
					c.chao(x, 0, z, Math.abs(x) <= 1 && z > 17 ? Blocks.CALCITE : Math.floorMod(x * 7 + z * 13, 6) == 0 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD);
			}
		casco(c);
		interior(c);
		defesas(c);
		c.ponto("", 0, 1, 0);
		c.ponto("_porta", 0, 1, 23);
		c.ponto("_chegada", 0, 1, 20);
		c.ponto("_saida", 0, 1, 20);
		c.ponto("_triagem", 3, 1, 4);
		c.ponto("_conversa", 10, 1, 9);
		c.ponto("_leito", -10, 1, 0);
		c.ponto("_caldo", 15, 1, 0);
		c.ponto("_agulha", 0, 1, -4);
		c.ponto("_enfermaria", -11, 1, 0);
		c.ponto("_prece", 0, 1, -9);
		c.ponto("_direcao", -3, 1, -4);
		c.ponto("_portaria", 3, 1, 22);
		c.ponto("_paciente_0", -14, 1, -4);
		c.ponto("_paciente_1", -14, 1, 2);
		return c;
	}

	private static void casco(Canteiro c) {
		for (int x = -19; x <= 19; x++)
			for (int z = -19; z <= 19; z++) {
				double r = Math.sqrt(x * x + z * z), g = Math.toDegrees(Math.atan2(z, x)) + 180;
				if (r > 18.5)
					continue;
				int t = teto(r);
				if (r < 17.5)
					c.set(x, 0, z, r < 1.5 || Math.abs(r - 7) < 0.5 ? Blocks.SMOOTH_SANDSTONE : Blocks.CHERRY_PLANKS);
				if (r >= 15.5 && r < 17.5) {
					// Janelas pequenas (cap. 10), fora dos eixos das salas
					boolean janela = Math.abs(Math.floorMod((int) Math.round(g), 45) - 22) > 12 && Math.floorMod((int) Math.round(g), 45) > 5 && Math.floorMod((int) Math.round(g), 45) < 40;
					for (int y = 1; y < t; y++)
						c.set(x, y, z, r >= 16.5 ? y == 5 ? Blocks.SEA_LANTERN : y == 3 && janela ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.WHITE_CONCRETE
								: y == 3 && janela ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.WHITE_TERRACOTTA);
				}
				// Cobertura radial: nervuras a cada 30 graus
				double nervura = Math.abs(Math.sin(Math.toRadians(g * 6))) * r / 6;
				c.set(x, t, z, r > 17.5 ? Blocks.SMOOTH_QUARTZ : nervura < 0.55 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.WHITE_CONCRETE);
				if (r < 16.5)
					c.set(x, t - 1, z, Math.abs(r - 12) < 0.5 && Math.floorMod((int) Math.round(g), 15) < 5 || Math.abs(r - 5) < 0.5 && Math.floorMod((int) Math.round(g), 45) < 12 ? Blocks.OCHRE_FROGLIGHT
							: Blocks.WHITE_TERRACOTTA);
				if (r < 15.5) {
					// Paredes: anel do átrio e divisórias radiais, sempre com passagem de três blocos no eixo de cada sala
					double s = Math.toRadians(45 * Math.round(g / 45)), a = Math.toRadians(g);
					double lateral = Math.abs(r * Math.sin(a - s));
					double d = Math.toRadians(45 * Math.floor(g / 45) + 22.5);
					double divisoria = Math.abs(r * Math.sin(a - d));
					boolean anel = r >= 7.5 && r < 8.5, radial = r >= 8.5 && divisoria < 0.6;
					if (anel || radial)
						for (int y = anel && lateral <= 1.6 ? 4 : 1; y < t - 1; y++)
							c.set(x, y, z, y == 3 && radial && r > 10 && r < 14 ? Blocks.WHITE_STAINED_GLASS : Blocks.WHITE_TERRACOTTA);
				}
			}
		// Pórtico e entrada
		c.vao(-1, 1, 7, 1, 3, 18);
		for (int x : new int[]{-3, 3})
			for (int z : new int[]{18, 20})
				for (int y = 1; y <= 4; y++)
					c.set(x, y, z, Blocks.QUARTZ_PILLAR);
		c.caixa(-4, 5, 18, 4, 5, 21, Blocks.WHITE_CONCRETE);
		c.caixa(-4, 5, 21, 4, 5, 21, Blocks.SEA_LANTERN);
		for (int x = -4; x <= 4; x++)
			for (int z = 17; z <= 21; z++)
				if (x * x + z * z > 17.4 * 17.4)
					c.set(x, 0, z, Blocks.CALCITE);
		c.set(0, 0, 20, Blocks.SEA_LANTERN);
		c.farol(0, teto(0) + 1, 0);
		c.placa(3, 2, 21, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Casa", "Transitória", "abrigo e", "enfermaria");
		c.placa(-3, 2, 21, Direction.SOUTH, ChatFormatting.DARK_GREEN, "As faixas do chão", "afastam o ataque", "sem ferir.", "Pode entrar");
	}

	private static void interior(Canteiro c) {
		c.set(0, 0, 0, Blocks.SEA_LANTERN);
		// Átrio: agulha de aviso (cap. 4) e bancos
		c.set(0, 1, -4, Blocks.LODESTONE);
		c.set(0, 2, -4, Blocks.LIGHTNING_ROD);
		for (int x : new int[]{-6, 6}) {
			c.set(x, 1, -1, Canteiro.escada(Blocks.CHERRY_STAIRS, x < 0 ? Direction.WEST : Direction.EAST, false));
			c.set(x, 1, 2, Canteiro.escada(Blocks.CHERRY_STAIRS, x < 0 ? Direction.WEST : Direction.EAST, false));
		}
		c.placa(-2, 2, 7, Direction.NORTH, ChatFormatting.DARK_BLUE, "Oeste: leitos", "Leste: caldo", "Norte: sala", "de prece");
		c.placa(2, 2, 7, Direction.NORTH, ChatFormatting.DARK_GREEN, "Agulha de aviso", "clique nela:", "mostra quem se", "aproxima");
		// Oeste: enfermaria; noroeste e sudoeste: dormitórios
		for (int z = -4; z <= 4; z += 2)
			c.cama(-14, z, Direction.WEST, Blocks.WHITE_BED);
		for (int s : new int[]{-1, 1}) {
			c.cama(-12, s * 8, Direction.WEST, Blocks.PINK_BED);
			c.cama(-11, s * 10, Direction.WEST, Blocks.PINK_BED);
			c.cama(-8, s * 12, s < 0 ? Direction.NORTH : Direction.SOUTH, Blocks.PINK_BED);
		}
		// Leste: refeitório do caldo
		for (int z = -3; z <= 3; z++) {
			if (z == 0)
				continue;
			c.set(12, 1, z, Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
			c.set(10, 1, z, Canteiro.escada(Blocks.CHERRY_STAIRS, Direction.WEST, false));
		}
		PlanoCastelo.agua(c, 15, 0);
		c.set(15, 1, -2, Blocks.BARREL);
		c.set(15, 1, 2, Blocks.BARREL);
		c.placa(15, 3, 0, Direction.WEST, ChatFormatting.DARK_GREEN, "Caldo morno", "clique no", "caldeirão", "abaixo");
		// Norte: Sala Consagrada (cap. 9): mesa, duas filas de poltronas e a tela como gaze ao fundo
		for (int z = -13; z <= -11; z++) {
			c.set(0, 1, z, Blocks.SMOOTH_QUARTZ);
			c.set(-2, 1, z, Canteiro.escada(Blocks.QUARTZ_STAIRS, Direction.WEST, false));
			c.set(2, 1, z, Canteiro.escada(Blocks.QUARTZ_STAIRS, Direction.EAST, false));
		}
		c.caixa(-2, 2, -16, 2, 4, -16, Blocks.SEA_LANTERN);
		c.caixa(-2, 2, -15, 2, 4, -15, Blocks.LIGHT_BLUE_STAINED_GLASS);
		c.placa(-2, 2, -7, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Sala Consagrada", "", "ore com a", "tecla B");
		// Nordeste: gabinete médico e cápsulas de repouso
		for (int[] p : new int[][]{{8, -12}, {12, -8}, {11, -10}}) {
			c.set(p[0], 1, p[1], Blocks.SMOOTH_QUARTZ);
			c.set(p[0], 2, p[1], Blocks.LIGHT_BLUE_STAINED_GLASS);
			c.set(p[0], 3, p[1], Blocks.LIGHT_BLUE_STAINED_GLASS);
			c.set(p[0], 4, p[1], Blocks.SEA_LANTERN);
		}
		// Sudeste: conversa e estudo
		c.set(10, 1, 9, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.WEST));
		for (int y = 1; y <= 3; y++) {
			c.set(8, y, 12, Blocks.BOOKSHELF);
			c.set(9, y, 12, Blocks.BOOKSHELF);
			c.set(12, y, 8, Blocks.BOOKSHELF);
		}
	}

	private static void defesas(Canteiro c) {
		// Geradores das faixas (cap. 10): quatro com ponto nomeado, quatro de reforço
		int k = 0;
		for (int[] p : new int[][]{{16, 16}, {-16, 16}, {16, -16}, {-16, -16}, {22, 0}, {-22, 0}, {8, -21}, {-8, -21}}) {
			c.set(p[0], 1, p[1], Blocks.IRON_BLOCK);
			c.set(p[0], 2, p[1], Blocks.WAXED_COPPER_BULB.defaultBlockState().setValue(CopperBulbBlock.LIT, true));
			c.set(p[0], 3, p[1], Blocks.LIGHTNING_ROD);
			c.ponto("_gerador_" + k++, p[0], 1, p[1]);
		}
		// Holofotes de quatro lados (cap. 4)
		Block pe = Blocks.POLISHED_DEEPSLATE_WALL;
		for (int[] p : new int[][]{{21, 9}, {-21, 9}, {21, -9}, {-21, -9}}) {
			for (int y = 1; y <= 6; y++)
				c.set(p[0], y, p[1], pe);
			c.set(p[0], 7, p[1], Blocks.POLISHED_DEEPSLATE);
			c.set(p[0] + Integer.signum(p[0]), 7, p[1], Blocks.SEA_LANTERN);
		}
	}
}
