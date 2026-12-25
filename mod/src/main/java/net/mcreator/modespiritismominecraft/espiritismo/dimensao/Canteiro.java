package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.ArrayList;

/**
 * Prancheta de uma construção do Umbral: junta blocos em coordenadas locais (o centro do piso é 0,0,0; a frente é
 * o sul, +z) e devolve a lista determinística de operações na ordem certa: terreno, estrutura de baixo para cima e,
 * por último, o que precisa de apoio (água, camas, placas, lanternas, plantas). Um bloco posto depois no mesmo lugar
 * substitui o anterior ainda no papel; nada é colocado duas vezes no mundo.
 */
final class Canteiro {
	private final BlockPos o;
	private final Map<BlockPos, ConstrucoesUmbral.Op> terreno = new LinkedHashMap<>(), firmes = new LinkedHashMap<>(), tarde = new LinkedHashMap<>();
	final Map<String, BlockPos> pontos = new LinkedHashMap<>();

	Canteiro(BlockPos o) {
		this.o = o;
	}

	// ---------------------------------------------------------------- Terreno

	/** Coluna com o topo em {@code y}: limpa o que está acima e firma o que está abaixo. */
	void chao(int x, int y, int z, Block topo) {
		terreno.put(new BlockPos(x, 0, z), new ConstrucoesUmbral.Op(o.offset(x, y, z), topo.defaultBlockState(), ConstrucoesUmbral.Tipo.COLUNA, null, null));
	}

	/** Encosta suave: o terreno natural só é mexido se passar de {@code folga} blocos acima ou abaixo do piso. */
	void talude(int x, int z, int folga) {
		terreno.put(new BlockPos(x, 0, z), new ConstrucoesUmbral.Op(o.offset(x, 0, z), Blocks.PACKED_MUD.defaultBlockState(), ConstrucoesUmbral.Tipo.TALUDE, null, null, folga));
	}

	// ---------------------------------------------------------------- Blocos

	void set(int x, int y, int z, BlockState s) {
		BlockPos p = new BlockPos(x, y, z);
		tarde.remove(p);
		firmes.put(p, ConstrucoesUmbral.Op.set(o.offset(p), s));
	}

	void set(int x, int y, int z, Block b) {
		set(x, y, z, b.defaultBlockState());
	}

	/** Blocos que dependem de apoio ou que escorrem: colocados no fim. */
	void tarde(int x, int y, int z, BlockState s) {
		BlockPos p = new BlockPos(x, y, z);
		firmes.remove(p);
		tarde.remove(p);
		tarde.put(p, ConstrucoesUmbral.Op.set(o.offset(p), s));
	}

	void tarde(int x, int y, int z, Block b) {
		tarde(x, y, z, b.defaultBlockState());
	}

	/** Abre um vão (o terreno já foi limpo, então basta tirar do papel). */
	void vao(int x0, int y0, int z0, int x1, int y1, int z1) {
		for (int x = x0; x <= x1; x++)
			for (int y = y0; y <= y1; y++)
				for (int z = z0; z <= z1; z++) {
					firmes.remove(new BlockPos(x, y, z));
					tarde.remove(new BlockPos(x, y, z));
				}
	}

	boolean ocupado(int x, int y, int z) {
		return firmes.containsKey(new BlockPos(x, y, z)) || tarde.containsKey(new BlockPos(x, y, z));
	}

	void caixa(int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
		for (int y = y0; y <= y1; y++)
			for (int x = x0; x <= x1; x++)
				for (int z = z0; z <= z1; z++)
					set(x, y, z, b);
	}

	// ---------------------------------------------------------------- Peças

	/** Paredes, colunas nos cantos, piso, forro, janelas e lanternas. As portas são abertas depois com {@link #vao}. */
	void predio(int x0, int z0, int x1, int z1, int h, Block piso, Block parede, Block coluna, Block janela, Block forro) {
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++) {
				set(x, 0, z, piso);
				set(x, h + 1, z, forro);
				boolean bx = x == x0 || x == x1, bz = z == z0 || z == z1;
				if (!bx && !bz)
					continue;
				int k = bx ? z - z0 : x - x0, fim = bx ? z1 - z0 : x1 - x0;
				for (int y = 1; y <= h; y++) {
					boolean pilar = bx && bz || k % 4 == 0 && fim - k > 1;
					set(x, y, z, pilar ? coluna : y == 1 || y == h ? parede : (y == 2 || y == 3) && k % 4 == 2 && k < fim - 1 ? janela : parede);
				}
			}
	}

	/** Telhado de quatro águas sobre a caixa dada (com beiral de um bloco), até {@code niveis}; o miolo fica plano. */
	void telhado(int x0, int z0, int x1, int z1, int y, int niveis, Block escada, Block cheio) {
		for (int k = 0; k < niveis; k++) {
			int a0 = x0 - 1 + k, a1 = x1 + 1 - k, b0 = z0 - 1 + k, b1 = z1 + 1 - k;
			if (a0 > a1 || b0 > b1)
				return;
			for (int x = a0; x <= a1; x++)
				for (int z = b0; z <= b1; z++) {
					boolean oeste = x == a0, leste = x == a1, norte = z == b0, sul = z == b1;
					if (!oeste && !leste && !norte && !sul) {
						if (k == niveis - 1)
							set(x, y + k, z, cheio);
						continue;
					}
					Direction d = norte ? Direction.SOUTH : sul ? Direction.NORTH : oeste ? Direction.EAST : Direction.WEST;
					if ((oeste || leste) && (norte || sul))
						set(x, y + k, z, cheio);
					else
						set(x, y + k, z, escada(escada, d, false));
				}
		}
	}

	static BlockState escada(Block b, Direction sobePara, boolean invertida) {
		return b.defaultBlockState().setValue(StairBlock.FACING, sobePara).setValue(StairBlock.HALF, invertida ? Half.TOP : Half.BOTTOM);
	}

	/** Cama com a cabeceira em (x, z) e os pés do lado oposto a {@code cabeca}. */
	void cama(int x, int z, Direction cabeca, Block bloco) {
		BlockState s = bloco.defaultBlockState().setValue(BedBlock.FACING, cabeca);
		tarde(x - cabeca.getStepX(), 1, z - cabeca.getStepZ(), s.setValue(BedBlock.PART, BedPart.FOOT));
		tarde(x, 1, z, s.setValue(BedBlock.PART, BedPart.HEAD));
	}

	void placa(int x, int y, int z, Direction frente, ChatFormatting cor, String... linhas) {
		BlockPos p = new BlockPos(x, y, z);
		firmes.remove(p);
		tarde.remove(p);
		tarde.put(p, new ConstrucoesUmbral.Op(o.offset(p), Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, frente), ConstrucoesUmbral.Tipo.PLACA, linhas, cor));
	}

	void lanterna(int x, int y, int z, boolean pendurada) {
		tarde(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, pendurada));
	}

	void poste(int x, int z, int altura) {
		for (int y = 1; y < altura; y++)
			set(x, y, z, Blocks.STONE_BRICK_WALL);
		lanterna(x, altura, z, false);
	}

	/** Árvore de pomar: copa de azaleia (a cor não depende do bioma escuro do Umbral), que não cai. */
	void arvore(int x, int z, int altura) {
		for (int y = 1; y <= altura; y++)
			set(x, y, z, Blocks.OAK_LOG);
		for (int dy = -1; dy <= 2; dy++) {
			int r = dy == 2 ? 1 : 2;
			for (int dx = -r; dx <= r; dx++)
				for (int dz = -r; dz <= r; dz++) {
					if (Math.abs(dx) == r && Math.abs(dz) == r && r == 2 || dx == 0 && dz == 0 && dy <= 0 || ocupado(x + dx, altura + dy, z + dz))
						continue;
					Block f = Math.floorMod(x * 7 + dx * 5 + dy * 3 + dz * 11 + z, 3) == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES;
					set(x + dx, altura + dy, z + dz, f.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
				}
		}
	}

	/** Farol: base de ferro 3x3 em {@code y}, feixe branco por cima. */
	void farol(int x, int y, int z) {
		caixa(x - 1, y, z - 1, x + 1, y, z + 1, Blocks.IRON_BLOCK);
		set(x, y + 1, z, Blocks.BEACON);
		set(x, y + 2, z, Blocks.WHITE_STAINED_GLASS);
	}

	void ponto(String nome, int x, int y, int z) {
		pontos.put(nome, new BlockPos(x, y, z));
	}

	// ---------------------------------------------------------------- Resultado

	List<ConstrucoesUmbral.Op> ops() {
		List<ConstrucoesUmbral.Op> r = new ArrayList<>(terreno.values());
		// Da frente (sul) para os fundos: a entrada e a chegada ficam prontas primeiro.
		r.sort(Comparator.comparingInt(op -> -op.pos().getZ()));
		List<ConstrucoesUmbral.Op> f = new ArrayList<>(firmes.values());
		f.sort(Comparator.comparingInt(op -> op.pos().getY()));
		r.addAll(f);
		r.addAll(tarde.values());
		return r;
	}
}
