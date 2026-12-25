package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

/**
 * Posto avançado: refúgio pequeno de sentinela (Os Mensageiros, cap. 30: há postos de socorro espalhados pelas
 * vizinhanças; cap. 20: paliçadas). Casa com leitos, água, caldo e atril; farol no alto, paliçada e a faixa de luz do
 * escudo no chão. {@code grande}: paliçada mais larga, jardim e enfermaria maior.
 */
final class PlanoAvancado {
	private PlanoAvancado() {
	}

	static int raioEscudo(boolean grande) {
		return grande ? 18 : 15;
	}

	static Canteiro desenhar(BlockPos o, int indice, boolean grande) {
		Canteiro c = new Canteiro(o);
		int re = raioEscudo(grande), ro = re + 4, w = grande ? 7 : 5;
		for (int x = -ro; x <= ro; x++)
			for (int z = -ro; z <= ro; z++) {
				double r = Math.sqrt(x * x + z * z);
				if (r > ro)
					continue;
				boolean trilha = Math.abs(x) <= 1 && z > 0;
				if (r > re)
					c.talude(x, z, (int) Math.ceil(r) - re);
				else if (r > re - 1)
					c.chao(x, 0, z, Math.floorMod(x + z, 2) == 0 ? Blocks.SEA_LANTERN : Blocks.LIGHT_BLUE_CONCRETE);
				else
					c.chao(x, 0, z, trilha ? Blocks.CALCITE : r < re - 3 && z > 1 ? Blocks.MOSS_BLOCK : Blocks.PACKED_MUD);
				// Paliçada com abertura larga para o sul
				if (r > re - 3 && r <= re - 2 && !(z > 0 && Math.abs(x) <= 2)) {
					int h = 3 + Math.floorMod(x + z, 2);
					for (int y = 1; y <= h; y++)
						c.set(x, y, z, Blocks.STRIPPED_SPRUCE_LOG);
				}
			}
		// Casa
		c.predio(-w, -7, w, 1, 4, Blocks.SPRUCE_PLANKS, Blocks.CALCITE, Blocks.STRIPPED_SPRUCE_LOG, Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, Blocks.SPRUCE_PLANKS);
		c.telhado(-w, -7, w, 1, 5, 3, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILES);
		c.caixa(-w + 1, 5, -6, w - 1, 5, 0, Blocks.SPRUCE_PLANKS);
		c.vao(-1, 1, 1, 1, 3, 1);
		// Torreão da luz
		for (int x = -2; x <= 2; x++)
			for (int z = -5; z <= -1; z++)
				for (int y = 6; y <= 11; y++) {
					boolean bx = Math.abs(x) == 2, bz = z == -5 || z == -1;
					if (bx || bz)
						c.set(x, y, z, bx && bz ? Blocks.QUARTZ_PILLAR : y == 9 ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.CALCITE);
				}
		c.caixa(-2, 12, -5, 2, 12, -1, Blocks.POLISHED_DIORITE);
		c.farol(0, 13, -3);
		// Interior
		for (int x = -w + 1; x <= w - 1; x += 2)
			c.cama(x, -6, Direction.NORTH, Blocks.WHITE_BED);
		for (int x = -w + 2; x <= w - 1; x += 2)
			PlanoCastelo.mesinha(c, x, -6);
		for (int x : new int[]{-3, 3}) {
			c.lanterna(x, 4, -5, true);
			c.lanterna(x, 4, -1, true);
		}
		c.set(-w + 1, 1, -1, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.EAST));
		c.set(-w + 1, 1, 0, Blocks.BOOKSHELF);
		c.set(-w + 1, 2, 0, Blocks.BOOKSHELF);
		PlanoCastelo.agua(c, w - 1, -2);
		c.set(w - 1, 1, -1, Blocks.BARREL);
		PlanoCastelo.agua(c, w - 1, 0);
		c.placa(w - 1, 3, -2, Direction.WEST, ChatFormatting.DARK_GREEN, "Água fresca", "clique no", "caldeirão", "abaixo");
		c.placa(w - 1, 3, 0, Direction.WEST, ChatFormatting.DARK_GREEN, "Caldo morno", "clique no", "caldeirão", "abaixo");
		c.placa(-w + 1, 3, 0, Direction.EAST, ChatFormatting.DARK_GREEN, "Ponto de", "conversa", "clique no", "atril ao lado");
		c.placa(2, 2, 2, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Posto avançado", "nº " + indice, "entre e", "descanse");
		// Frente
		c.poste(-3, 4, 3);
		c.poste(3, 4, 3);
		for (int x : new int[]{-3, 3}) {
			int z = re - 2;
			for (int y = 1; y <= 4; y++)
				c.set(x, y, z, Blocks.QUARTZ_PILLAR);
			c.lanterna(x, 5, z, false);
			c.set(x, 3, z + 1, Blocks.WHITE_WOOL);
			c.set(x, 4, z + 1, Blocks.WHITE_WOOL);
		}
		c.arvore(-7, 6, 4);
		c.arvore(7, 6, 4);
		if (grande) {
			c.arvore(-10, 3, 4);
			c.arvore(10, 3, 4);
		}
		for (int x = -8; x <= 8; x++)
			for (int z = 3; z <= 9; z++)
				if (Math.abs(x) > 1 && !c.ocupado(x, 0, z) && !c.ocupado(x, 1, z) && x * x + z * z < (re - 4) * (re - 4) && Math.floorMod(x * 31 + z * 17, 7) == 0)
					c.tarde(x, 1, z, z % 2 == 0 ? Blocks.WHITE_TULIP : Blocks.AZURE_BLUET);
		for (int x = -1; x <= 1; x++)
			for (int z = 7; z <= 9; z++)
				c.set(x, 0, z, x == 0 && z == 8 ? Blocks.SEA_LANTERN : Blocks.CALCITE);
		c.ponto("", 0, 1, 0);
		c.ponto("_porta", 0, 1, 5);
		c.ponto("_chegada", 0, 1, 8);
		c.ponto("_saida", 0, 1, 8);
		c.ponto("_triagem", 2, 1, -1);
		c.ponto("_conversa", -w + 1, 1, -1);
		c.ponto("_leito", 0, 1, -3);
		c.ponto("_caldo", w - 1, 1, 0);
		c.ponto("_agua", w - 1, 1, -2);
		return c;
	}
}
