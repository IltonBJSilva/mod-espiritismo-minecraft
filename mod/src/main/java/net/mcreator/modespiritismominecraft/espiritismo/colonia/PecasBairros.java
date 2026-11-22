package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Setor;

import java.util.List;
import java.util.Map;

import static net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas.*;

/** Bairros residenciais (cinco tipos de casa, com a cor do setor) e as estações do aeróbus. */
final class PecasBairros {
	private PecasBairros() {
	}

	/** Telhado e parede de cada bairro: {escada, laje, parede}. */
	private static Block[] materiais(Setor s, int variante) {
		Block parede = switch (variante) {
			case 0 -> Blocks.CALCITE;
			case 1 -> Blocks.WHITE_TERRACOTTA;
			case 2 -> Blocks.QUARTZ_BRICKS;
			case 3 -> Blocks.SMOOTH_QUARTZ;
			default -> Blocks.SMOOTH_SANDSTONE;
		};
		return switch (s) {
			case REGENERACAO -> new Block[]{Blocks.PRISMARINE_BRICK_STAIRS, Blocks.PRISMARINE_BRICK_SLAB, parede};
			case ELEVACAO -> new Block[]{Blocks.PURPUR_STAIRS, Blocks.PURPUR_SLAB, parede};
			case COMUNICACAO -> new Block[]{Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB, variante == 4 ? Blocks.CALCITE : parede};
			default -> new Block[]{Blocks.DARK_PRISMARINE_STAIRS, Blocks.DARK_PRISMARINE_SLAB, parede};
		};
	}

	/**
	 * Casa num lote 9×9 (porta ao sul local). Variantes: 0 térrea com terraço; 1 chalé de duas águas; 2 sobrado com
	 * sacada; 3 casa redonda com cúpula; 4 casa com varanda.
	 */
	static void casa(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		RandomSource r = RandomSource.create(e.id().hashCode());
		Setor setor = e.setor() == null ? Setor.REGENERACAO : e.setor();
		Block[] mat = materiais(setor, e.variante());
		BlockState parede = mat[2].defaultBlockState();
		BlockState lajeBaixa = laje(mat[1], SlabType.BOTTOM), lajeAlta = laje(mat[1], SlabType.TOP);
		BlockState tronco = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState();
		BlockState vidraca = Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState();
		int zf = 3, fundo = e.variante() == 4 ? -3 : -3;
		if (e.variante() == 4)
			zf = 1; // corpo recuado, varanda na frente
		if (e.variante() == 3) {
			casaRedonda(q, parede, vidraca);
		} else {
			int andares = e.variante() == 2 ? 2 : 1;
			int topo = 1 + andares * 4; // primeira fiada acima das paredes
			for (int x = -3; x <= 3; x++)
				for (int z = fundo; z <= zf; z++) {
					boolean borda = Math.abs(x) == 3 || z == fundo || z == zf;
					boolean canto = Math.abs(x) == 3 && (z == fundo || z == zf);
					q.s(x, 0, z, borda ? TIJOLO_QUARTZO : TABUA);
					for (int y = 1; y < topo; y++) {
						if (!borda) {
							if (y == 4 && andares == 2 && !(x >= 1 && z >= -1 && z <= 1))
								q.s(x, y, z, TABUA); // piso do andar de cima (vão da escada no canto)
							continue;
						}
						boolean janela = !canto && (y == 2 || y == 6) && (x == 0 || Math.abs(x) == 3 && z == (fundo + zf) / 2 || (Math.abs(x) == 2 && (z == fundo || z == zf)));
						q.s(x, y, z, canto ? tronco : janela ? vidraca : (y == 4 && andares == 2) ? TIJOLO_QUARTZO : parede);
					}
				}
			q.porta(0, 1, zf, Direction.SOUTH, Blocks.BIRCH_DOOR);
			// Telhados
			switch (e.variante()) {
				case 1 -> { // duas águas, cumeeira ao longo de z
					for (int z = fundo - 1; z <= zf + 1; z++)
						for (int k = 0; k <= 4; k++) {
							int y = topo + k;
							if (k == 4)
								q.s(0, y - 1, z, lajeAlta.setValue(net.minecraft.world.level.block.SlabBlock.TYPE, SlabType.DOUBLE));
							else {
								q.s(-4 + k, y, z, escada(mat[0], Direction.EAST));
								q.s(4 - k, y, z, escada(mat[0], Direction.WEST));
							}
							if (k < 3 && (z == fundo || z == zf))
								for (int x = -3 + k; x <= 3 - k; x++)
									q.s(x, y, z, x == 0 && k == 1 ? vidraca : parede);
						}
				}
				default -> { // terraço com parapeito
					for (int x = -4; x <= 4; x++)
						for (int z = fundo - 1; z <= zf + 1; z++) {
							boolean beiral = Math.abs(x) == 4 || z == fundo - 1 || z == zf + 1;
							q.s(x, topo, z, beiral ? lajeBaixa : lajeAlta);
						}
					q.s(-3, topo + 1, fundo, LUZ);
					q.s(3, topo + 1, fundo, LUZ);
				}
			}
			if (e.variante() == 2) {
				// escada interna (canto do fundo, à direita) e sacada sobre a porta
				for (int i = 0; i < 4; i++)
					q.s(2, 1 + i, fundo + 1 + i, escada(Blocks.BIRCH_STAIRS, Direction.SOUTH));
				for (int x = -2; x <= 2; x++) {
					q.s(x, 4, zf + 1, lajeAlta);
					q.s(x, 5, zf + 1, Blocks.BIRCH_FENCE.defaultBlockState());
				}
				q.s(0, 5, zf, AR);
				q.s(0, 6, zf, AR);
				q.cama(-2, 5, fundo + 2, Direction.NORTH, Blocks.WHITE_BED);
			}
			if (e.variante() == 4) {
				// varanda: pilares, cobertura e bancos
				for (int x = -3; x <= 3; x++)
					for (int z = 2; z <= 4; z++) {
						q.s(x, 0, z, TABUA);
						q.s(x, 5, z, lajeBaixa);
					}
				for (int s : new int[]{-3, 3})
					for (int y = 1; y <= 4; y++)
						q.s(s, y, 4, tronco);
				q.banco(-2, 1, 2, Direction.EAST, 1, Direction.SOUTH);
				vaso(q, 2, 1, 2, e.cx());
			}
			// Mobília do térreo
			q.s(-2, 1, fundo + 1, ESTANTE);
			q.s(-2, 2, fundo + 1, ESTANTE);
			if (e.variante() != 2)
				q.cama(2, 1, fundo + 2, Direction.NORTH, e.variante() == 1 ? Blocks.LIGHT_BLUE_BED : Blocks.WHITE_BED);
			q.s(-2, 1, zf - 1, laje(Blocks.BIRCH_SLAB, SlabType.TOP));
			vaso(q, -2, 2, zf - 1, e.cz());
			q.banco(-2, 1, zf - 2, Direction.EAST, 1, Direction.SOUTH);
			q.s(0, 3, fundo, LUZ);
			if (andares == 2)
				q.s(0, 7, fundo, LUZ);
		}
		// Jardim do lote: flores na cor do bairro, caminho e luz na entrada.
		int cor = switch (setor) {
			case ELEVACAO -> LILAS;
			case COMUNICACAO -> AMARELO;
			case REGENERACAO -> AZUL;
			default -> ROSA;
		};
		for (int x = -5; x <= 5; x++)
			for (int z = -5; z <= 5; z++) {
				if (Math.abs(x) <= 4 && Math.abs(z) <= 4 && !(Math.abs(x) == 4 || Math.abs(z) == 4))
					continue;
				if (Math.abs(x) <= 1 && z > 0)
					continue; // caminho da porta
				int sorte = r.nextInt(6);
				if (sorte < 2)
					q.planta(x, 1, z, florDeCor(sorte == 0 ? cor : BRANCO, x + z));
				else if (sorte == 2 && Math.abs(x) == 5)
					q.planta(x, 1, z, petalas(r));
			}
		for (int z = 4; z <= 5; z++)
			q.s(0, 0, z, CALCITA);
		l.finalizar();
	}

	private static void casaRedonda(Quadro q, BlockState parede, BlockState vidraca) {
		q.disco(0, 0, 0, 3.6, TABUA);
		for (int x = -4; x <= 4; x++)
			for (int z = -4; z <= 4; z++) {
				if (!Quadro.contorno(x, z, 3.6))
					continue;
				q.s(x, 0, z, TIJOLO_QUARTZO);
				for (int y = 1; y <= 3; y++)
					q.s(x, y, z, y == 2 && (x == 0 || z == 0) && !(x == 0 && z > 0) ? vidraca : parede);
				q.s(x, 4, z, PRISMARINE);
			}
		q.cupula(0, 4, 0, 3.6, COBRE, null);
		q.s(0, 8, 0, LUZ);
		q.porta(0, 1, 3, Direction.SOUTH, Blocks.BIRCH_DOOR);
		q.s(0, 3, 3, parede);
		q.s(-2, 1, -1, ESTANTE);
		q.cama(1, 1, -1, Direction.NORTH, Blocks.WHITE_BED);
		vaso(q, -1, 1, -2, 4);
	}

	// ================================================================ Estações do aeróbus

	/**
	 * Estação (9×9): plataforma, atril de embarque no centro (o embarque é ao sul dele), painel de destinos por linha
	 * ao norte e o carro aéreo — o aeróbus — pairando a cinco blocos do solo (cenário; Nosso Lar, cap. 10).
	 */
	static void estacao(Lote l, Edificio e) {
		Quadro q = new Quadro(l, l.origem().offset(e.cx(), 0, e.cz()), Direction.SOUTH, 4, 4);
		for (int x = -4; x <= 4; x++)
			for (int z = -4; z <= 4; z++) {
				boolean borda = Math.abs(x) == 4 || Math.abs(z) == 4;
				q.s(x, 0, z, borda ? CINZELADO : (Math.abs(x) == 2 && Math.abs(z) <= 2) || (Math.abs(z) == 2 && Math.abs(x) <= 2) ? PRISMARINE : QUARTZO_LISO);
			}
		q.atril(0, 1, 0, Direction.SOUTH);
		// Painel de destinos.
		for (int x = -3; x <= 3; x++)
			for (int y = 1; y <= 4; y++)
				q.s(x, y, -4, Math.abs(x) == 3 ? (y == 4 ? LUZ : PILAR) : y == 4 ? PRISMARINE : TIJOLO_QUARTZO);
		String nome = LayoutColonia.nomeCurto(e.id());
		q.placa(0, 3, -3, Direction.SOUTH, ChatFormatting.DARK_AQUA, "Estação do", "Aeróbus", nome, "clique no atril");
		q.placa(0, 2, -3, Direction.SOUTH, ChatFormatting.BLACK, "Carro aéreo a", "cinco metros", "do solo", "(Nosso Lar, 10)");
		int[] colunas = {-2, 2, -1, 1};
		int c = 0;
		for (Map.Entry<String, List<String>> linha : LayoutColonia.linhasAerobus().entrySet()) {
			List<String> paradas = linha.getValue();
			boolean minha = paradas.contains(e.id());
			String[] titulo = linha.getKey().split(" ", 3);
			if (c < 2) {
				q.placa(colunas[c], 3, -3, Direction.SOUTH, minha ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_BLUE, titulo[0] + " " + titulo[1], titulo.length > 2 ? titulo[2] : "",
						paradas.size() + " paradas", minha ? "(esta linha)" : "");
				for (int k = 0; k < 2; k++) {
					String[] t = new String[4];
					for (int i = 0; i < 4; i++) {
						int idx = k * 4 + i;
						t[i] = idx < paradas.size() ? LayoutColonia.nomeCurto(paradas.get(idx)) : "";
					}
					if (k == 0)
						q.placa(colunas[c], 2, -3, Direction.SOUTH, ChatFormatting.BLACK, t);
					else if (!t[0].isEmpty())
						q.placa(colunas[c + 2], 2, -3, Direction.SOUTH, ChatFormatting.BLACK, t);
				}
			} else
				q.placa(colunas[c], 3, -3, Direction.SOUTH, minha ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_BLUE, titulo[0] + " " + titulo[1], titulo.length > 2 ? titulo[2] : "",
						"N, S, L e O", minha ? "(esta linha)" : "");
			c++;
		}
		for (int s : new int[]{-1, 1})
			q.banco(s * 3, 1, 2, Direction.SOUTH, 2, s > 0 ? Direction.WEST : Direction.EAST);
		aerobus(q, 6);
		l.finalizar();
	}

	/** O carro aéreo estacionado sobre a estação: casco claro, faixa verde-água, janelas e faróis. */
	static void aerobus(Quadro q, int y) {
		for (int x = -5; x <= 5; x++)
			for (int z = -1; z <= 1; z++) {
				boolean ponta = Math.abs(x) == 5;
				if (ponta && z != 0)
					continue;
				q.s(x, y, z, z == 0 ? QUARTZO_LISO : PRISMARINE);
				q.s(x, y + 1, z, ponta ? CINZELADO : z == 0 ? AR : Math.abs(x) % 2 == 0 ? VIDRO : QUARTZO_LISO);
				q.s(x, y + 2, z, ponta ? laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM) : z == 0 ? COBRE_CORTADO : laje(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, SlabType.BOTTOM));
			}
		for (int s : new int[]{-1, 1}) {
			q.s(s * 6, y + 1, 0, LANTERNA_MAR);
			q.s(s * 3, y - 1, 0, Blocks.END_ROD.defaultBlockState().setValue(net.minecraft.world.level.block.EndRodBlock.FACING, Direction.DOWN));
			q.s(s * 3, y + 1, 0, LUZ);
		}
	}
}
