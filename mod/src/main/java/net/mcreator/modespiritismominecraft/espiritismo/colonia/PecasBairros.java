package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.StairBlock;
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

/** Bairros residenciais (sete tipos de casa, com a cor do setor), prédios dos quarteirões, pracinhas e estações do aeróbus. */
final class PecasBairros {
	private PecasBairros() {
	}

	/** Telhado e parede de cada bairro: {escada, laje, parede}. */
	private static Block[] materiais(Setor s, int variante) {
		Block parede = switch (variante) {
			case 0 -> Blocks.CALCITE;
			case 1 -> Blocks.WHITE_TERRACOTTA;
			case 2 -> Blocks.QUARTZ_BRICKS;
			case 3, 5 -> Blocks.SMOOTH_QUARTZ;
			case 6 -> Blocks.CALCITE;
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
	 * sacada; 3 casa redonda com cúpula; 4 casa com varanda; 5 casa branca de cobertura curva; 6 casa redonda branca com
	 * cúpula de vidro.
	 */
	static void casa(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		RandomSource r = RandomSource.create(e.id().hashCode());
		Setor setor = e.setor() == null ? Setor.REGENERACAO : e.setor();
		Block[] mat = materiais(setor, e.variante());
		BlockState parede = mat[2].defaultBlockState();
		// Uma em cada três casas é colorida: azul-esverdeada ou rosa (como as casinhas do filme).
		int pintura = Paisagem.sorte(e.cx(), e.cz(), 41) % 6;
		if (e.variante() < 5 && pintura < 2)
			parede = pintura == 0 ? COBRE_CORTADO : Blocks.PINK_TERRACOTTA.defaultBlockState();
		BlockState lajeBaixa = laje(mat[1], SlabType.BOTTOM), lajeAlta = laje(mat[1], SlabType.TOP);
		BlockState tronco = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState();
		BlockState vidraca = Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState();
		int zf = 3, fundo = e.variante() == 4 ? -3 : -3;
		if (e.variante() == 4)
			zf = 1; // corpo recuado, varanda na frente
		if (e.variante() == 3 || e.variante() == 6) {
			casaRedonda(q, parede, vidraca, e.variante() == 6);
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
				case 5 -> { // cobertura curva branca, com um filete da cor do bairro
					for (int z = fundo - 1; z <= zf + 1; z++)
						for (int x = -4; x <= 4; x++) {
							int h = Math.abs(x) == 4 ? -1 : Math.abs(x) == 3 ? 0 : Math.abs(x) == 2 ? 1 : 2;
							boolean ponta = z == fundo - 1 || z == zf + 1;
							q.s(x, topo + h, z, ponta ? mat[1].defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, SlabType.DOUBLE) : QUARTZO_LISO);
							if (!ponta && (z == fundo || z == zf))
								for (int y = topo; y < topo + h; y++)
									q.s(x, y, z, x == 0 ? vidraca : parede);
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

	private static void casaRedonda(Quadro q, BlockState parede, BlockState vidraca, boolean branca) {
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
		q.cupula(0, 4, 0, 3.6, branca ? VIDRO : COBRE, branca ? QUARTZO_LISO : null);
		q.s(0, 8, 0, LUZ);
		q.porta(0, 1, 3, Direction.SOUTH, Blocks.BIRCH_DOOR);
		q.s(0, 3, 3, parede);
		q.s(-2, 1, -1, ESTANTE);
		q.cama(1, 1, -1, Direction.NORTH, Blocks.WHITE_BED);
		vaso(q, -1, 1, -2, 4);
	}

	// ================================================================ Prédios dos quarteirões

	/** Parede, base e faixa de um prédio: a parede varia, a faixa e o vidro são do Ministério da ponta. */
	private static Estilo estiloPredio(Setor s, int h) {
		Estilo m = PecasMinisterios.estilo(s);
		Block[] paredes = {Blocks.QUARTZ_BRICKS, Blocks.CALCITE, Blocks.SMOOTH_QUARTZ, Blocks.WHITE_CONCRETE, Blocks.SMOOTH_SANDSTONE, Blocks.POLISHED_DIORITE};
		return new Estilo(paredes[h % paredes.length].defaultBlockState(), h % 2 == 0 ? DIORITO : CINZELADO, m.faixa(), h % 3 == 0 ? VIDRO : m.vidro(), QUARTZO_LISO, m.cor());
	}

	/**
	 * Prédio de quarteirão (13 a 23 de frente × 11 a 17 de fundo, 2 a 6 andares): paredes, janelas, sacadas, cobertura e
	 * mobília saem do número da variante, sempre iguais para o mesmo prédio. Todos os andares têm piso, luz e escada de mão.
	 */
	static void predio(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		int v = e.variante();
		Setor setor = e.setor();
		Estilo est = estiloPredio(setor, v % 97);
		int hw = q.hw - 1, hd = q.hd - 1, andares = 2 + v % 5, topo = 1 + andares * 4;
		int janelas = v / 5 % 3, cobertura = v / 15 % 5;
		boolean sacadas = v / 75 % 2 == 0, cantoRedondo = v / 150 % 2 == 0;
		for (int x = -hw; x <= hw; x++)
			for (int z = -hd; z <= hd; z++) {
				boolean bx = Math.abs(x) == hw, bz = Math.abs(z) == hd;
				if (bx && bz && cantoRedondo) {
					q.s(x, 0, z, GRAMA);
					continue;
				}
				boolean borda = bx || bz || cantoRedondo && Math.abs(x) == hw - 1 && Math.abs(z) == hd - 1;
				q.s(x, 0, z, borda ? est.base() : ((x + z) & 1) == 0 ? QUARTZO_LISO : CALCITA);
				int i = bx ? Math.abs(z) : Math.abs(x);
				boolean pilar = bx && bz || cantoRedondo && borda && (Math.abs(x) >= hw - 1 && Math.abs(z) >= hd - 1);
				for (int y = 1; y < topo; y++) {
					int h = (y - 1) % 4; // 0..3 dentro do andar; 3 = laje
					if (!borda) {
						if (h == 3)
							q.s(x, y, z, x % 4 == 0 && z % 4 == 0 ? LANTERNA_MAR : est.teto());
						continue;
					}
					boolean janela = !pilar && switch (janelas) {
						case 0 -> i % 3 != 0 && (h == 1 || h == 2); // janelas em pares
						case 1 -> h == 1 || h == 2; // faixa contínua
						default -> i % 2 == 1 && h != 3; // frestas altas
					};
					q.s(x, y, z, pilar ? PILAR : h == 3 ? est.faixa() : janela ? est.vidro() : y == 1 ? est.base() : est.parede());
				}
				boolean cornija = borda;
				q.s(x, topo, z, cornija ? QUARTZO_LISO : est.teto());
			}
		// Entrada larga, com marquise.
		for (int x = -1; x <= 1; x++) {
			for (int y = 1; y <= 3; y++)
				q.s(x, y, hd, AR);
			q.s(x, 0, hd, CALCITA);
			q.s(x, 0, hd + 1, CALCITA);
			q.s(x, 4, hd + 1, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
		}
		// Sacadas floridas na fachada.
		if (sacadas)
			for (int a = 1; a < andares; a++)
				for (int s : new int[]{-1, 1})
					for (int x = 3; x <= Math.min(5, hw - 2); x++) {
						q.s(s * x, a * 4, hd + 1, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
						q.s(s * x, a * 4 + 1, hd + 1, x == 4 ? FOLHAS_FLOR : FOLHAS);
					}
		// Coberturas: jardim, cobertura curva, cúpula de vidro, recuo em degrau, claraboia comprida.
		switch (cobertura) {
			case 0 -> {
				for (int x = -hw + 1; x < hw; x++)
					for (int z = -hd + 1; z < hd; z++) {
						q.s(x, topo, z, GRAMA);
						if (Paisagem.sorte(x + e.cx(), z + e.cz(), 5) % 3 == 0)
							q.planta(x, topo + 1, z, florDeCor(v + (x + z & 1), x + z));
					}
				bordaBaixa(q, hw, hd, topo + 1);
			}
			case 1 -> {
				double r = hd + 0.6;
				for (int z = -hd; z <= hd; z++) {
					int h = (int) Math.round(Math.sqrt(Math.max(0, 1 - z * z / (r * r))) * (hd * 0.7));
					int hv = (int) Math.round(Math.sqrt(Math.max(0, 1 - (Math.abs(z) + 1.0) * (Math.abs(z) + 1) / (r * r))) * (hd * 0.7));
					for (int x = -hw; x <= hw; x++) {
						for (int y = Math.min(h, hv + 1); y <= h; y++)
							q.s(x, topo + 1 + y, z, x % 5 == 0 ? est.faixa() : QUARTZO_LISO);
						if (Math.abs(x) == hw)
							for (int y = 0; y < h; y++)
								q.s(x, topo + 1 + y, z, est.vidro());
					}
				}
			}
			case 2 -> {
				int r = Math.min(hw, hd) - 1;
				q.anel(0, topo + 1, 0, r, est.faixa());
				q.cupula(0, topo + 2, 0, r, VIDRO, QUARTZO_LISO);
				q.s(0, topo + 1, 0, LUZ);
				q.s(0, topo + 3 + r, 0, Blocks.END_ROD.defaultBlockState());
				bordaBaixa(q, hw, hd, topo + 1);
			}
			case 3 -> {
				for (int k = 0; k < 2; k++) {
					int w = hw - 3 - k * 2, d = hd - 2 - k;
					if (w < 2 || d < 2)
						break;
					q.paredes(-w, topo + 1 + k * 4, -d, w, topo + 3 + k * 4, d, est.vidro());
					for (int[] c : new int[][]{{-w, -d}, {w, -d}, {-w, d}, {w, d}})
						q.caixa(c[0], topo + 1 + k * 4, c[1], c[0], topo + 3 + k * 4, c[1], PILAR);
					q.caixa(-w, topo + 4 + k * 4, -d, w, topo + 4 + k * 4, d, QUARTZO_LISO);
					q.s(0, topo + 1 + k * 4, 0, LUZ);
				}
				bordaBaixa(q, hw, hd, topo + 1);
			}
			default -> {
				for (int x = -hw + 2; x <= hw - 2; x++) {
					q.s(x, topo + 1, -1, est.vidro());
					q.s(x, topo + 1, 1, est.vidro());
					q.s(x, topo + 2, 0, est.vidro());
				}
				for (int s : new int[]{-1, 1})
					q.s(s * (hw - 1), topo + 1, 0, LUZ);
				bordaBaixa(q, hw, hd, topo + 1);
			}
		}
		// Escada de mão no fundo, à esquerda, por todos os andares.
		int ex = -hw + 2, ez = -hd + 1;
		for (int y = 1; y < topo - 3; y++) {
			q.s(ex, y, ez - 1, est.parede());
			q.s(ex, y, ez, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.SOUTH));
		}
		// Mobília simples por andar.
		for (int a = 0; a < andares; a++) {
			int y = 1 + a * 4, uso = (v / 7 + a) % 4;
			for (int x = ex + 2; x <= hw - 2; x++)
				if (uso == 0 && x % 3 != 0)
					for (int h = 0; h < 2; h++)
						q.s(x, y + h, ez, ESTANTE);
				else if (uso == 1 && x % 4 == 0)
					q.cama(x, y, ez + 1, Direction.NORTH, Blocks.WHITE_BED);
				else if (uso == 2 && x % 3 == 0)
					q.s(x, y, ez, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
				else if (uso == 3 && x % 3 == 0)
					vaso(q, x, y, ez, x + a);
			if (hd >= 5 && hw >= 5)
				q.banco(2, y, 0, Direction.EAST, hw - 3, Direction.NORTH);
		}
		q.placa(-2, 2, hd + 1, Direction.SOUTH, est.cor(), nomePredio(setor, v));
		// Flores na beira do lote.
		for (int x = -hw; x <= hw; x++)
			if (Math.abs(x) > 2)
				q.planta(x, 1, hd + 1, florDeCor(v % 7, x));
		l.finalizar();
	}

	private static void bordaBaixa(Quadro q, int hw, int hd, int y) {
		q.paredes(-hw, y, -hd, hw, y, hd, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
	}

	/** Para que serve o prédio (texto do jogo, coerente com a função de cada Ministério em Nosso Lar, cap. 8). */
	private static String[] nomePredio(Setor s, int v) {
		String[] usos = switch (s) {
			case REGENERACAO -> new String[]{"Enfermaria", "Repouso", "Acolhimento", "Copa e caldos"};
			case AUXILIO -> new String[]{"Entrevistas", "Preces", "Equipes", "Alojamento"};
			case COMUNICACAO -> new String[]{"Mensagens", "Notícias", "Sintonia", "Alojamento"};
			case ESCLARECIMENTO -> new String[]{"Sala de estudo", "Arquivos", "Aulas", "Leitura"};
			case ELEVACAO -> new String[]{"Coral", "Ateliê", "Ensaios", "Leitura"};
			case UNIAO_DIVINA -> new String[]{"Recolhimento", "Preces", "Estudo", "Águas"};
		};
		return new String[]{usos[v / 11 % 4], s.linha1, s.linha2, "casa " + (v + 1)};
	}

	// ================================================================ Pracinhas

	/** Pracinha de bairro (15 × 15): fonte, árvore com bancos, espelho d'água ou caramanchão. */
	static void pracinha(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		int cor = 1 + Paisagem.sorte(e.cx(), e.cz(), 2) % 6;
		for (int x = -7; x <= 7; x++)
			for (int z = -7; z <= 7; z++) {
				double r = Math.sqrt(x * x + z * z);
				boolean aleia = Math.abs(x) <= 1 && z > 0 || r > 4.6 && r <= 6.2;
				if (r > 7.3)
					continue;
				if (aleia)
					q.s(x, 0, z, ((x + z) & 1) == 0 ? CALCITA : QUARTZO_LISO);
				else if (r > 6.2)
					q.planta(x, 1, z, florDeCor((x + z & 1) == 0 ? cor : BRANCO, x));
			}
		switch (e.variante()) {
			case 0 -> fonte(l, q.p(0, 0, 0), 3, 3);
			case 1 -> {
				arvoreAlameda(l, q.p(0, 1, 0), 4);
				for (int x = -3; x <= 3; x++)
					for (int z = -3; z <= 3; z++)
						if ((x != 0 || z != 0) && Quadro.dentro(x, z, 3) && !(x == 0 && z > 0))
							q.planta(x, 1, z, florDeCor(LILAS, x));
			}
			case 2 -> {
				q.disco(0, -1, 0, 4, PRISMARINE);
				q.disco(0, 0, 0, 4, CINZELADO);
				q.disco(0, 0, 0, 3, AGUA);
				for (int[] c : new int[][]{{-1, 1}, {2, 0}, {0, -2}})
					q.planta(c[0], 1, c[1], Blocks.LILY_PAD.defaultBlockState());
			}
			case 3 -> { // aula ao ar livre: colunas brancas com flores, atril e bancos
				for (int s : new int[]{-1, 1})
					for (int z : new int[]{-3, 0, 3}) {
						for (int y = 1; y <= 4; y++)
							q.s(s * 4, y, z, y == 4 ? CINZELADO : PILAR);
						q.s(s * 4, 5, z, RegistroColonia.FOLHAS_LILASES.get().defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
					}
				q.caixa(-3, 0, -4, 3, 0, 4, QUARTZO_LISO);
				q.atril(0, 1, -3, Direction.SOUTH);
				for (int z : new int[]{0, 2}) {
					q.banco(-3, 1, z, Direction.EAST, 2, Direction.NORTH);
					q.banco(2, 1, z, Direction.EAST, 2, Direction.NORTH);
				}
			}
			default -> {
				for (int[] c : new int[][]{{-3, -3}, {3, -3}, {-3, 3}, {3, 3}})
					for (int y = 1; y <= 4; y++)
						q.s(c[0], y, c[1], PILAR);
				q.disco(0, 0, 0, 4, QUARTZO_LISO);
				for (int x = -4; x <= 4; x++)
					for (int z = -4; z <= 4; z++)
						if (Math.abs(x) == 4 || Math.abs(z) == 4 || (x + z) % 2 == 0)
							q.s(x, 5, z, RegistroColonia.FOLHAS_LILASES.get().defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
				q.s(0, 5, 0, LUZ);
				q.banco(-1, 1, -2, Direction.EAST, 3, Direction.SOUTH);
			}
		}
		for (int s : new int[]{-1, 1}) {
			q.banco(s * 6, 1, -1, Direction.SOUTH, 3, s > 0 ? Direction.WEST : Direction.EAST);
			poste(l, q.p(s * 3, 1, 6), 3);
		}
		l.finalizar();
	}

	// ================================================================ Estações do aeróbus

	/** Cor da linha circular da estação: o vidro da cobertura diz de longe onde se está. */
	private static BlockState corDaLinha(String linha) {
		return (switch (linha) {
			case LayoutColonia.LINHA_PARQUES -> Blocks.LIME_STAINED_GLASS;
			case LayoutColonia.LINHA_BAIRROS -> Blocks.PINK_STAINED_GLASS;
			case LayoutColonia.LINHA_PORTOES -> Blocks.YELLOW_STAINED_GLASS;
			default -> Blocks.LIGHT_BLUE_STAINED_GLASS;
		}).defaultBlockState();
	}

	/**
	 * Estação de pouso ({@link LayoutColonia#ESTACAO_LARG} × {@link LayoutColonia#ESTACAO_PROF}). O carro aéreo (Nosso Lar,
	 * cap. 10) é uma entidade que voa ({@link AerobusEntity}) e pousa no sentido leste-oeste sobre o círculo iluminado, com
	 * o fundo a três blocos do nível da rua. Ao norte, a plataforma coberta fica na altura da porta, com escadas dos dois lados, bancos e
	 * um segundo atril; ao sul, o pórtico de entrada, dois abrigos e canteiros. O atril do centro marca a estação e o
	 * embarque a pé é ao sul dele. Nada pode ocupar o vão do carro (|x| ≤ 7, |z| ≤ 2, acima do atril).
	 */
	static void estacao(Lote l, Edificio e) {
		final int hw = LayoutColonia.ESTACAO_LARG / 2, hd = LayoutColonia.ESTACAO_PROF / 2;
		Quadro q = new Quadro(l, l.origem().offset(e.cx(), 0, e.cz()), Direction.SOUTH, hw, hd);
		String minha = LayoutColonia.linhaDe(e.id()), radial = null;
		Map<String, List<String>> linhas = LayoutColonia.linhasAerobus();
		for (Map.Entry<String, List<String>> linha : linhas.entrySet())
			if (!linha.getKey().equals(minha) && linha.getValue().contains(e.id()))
				radial = linha.getKey();
		BlockState cor = corDaLinha(minha);
		// Piso e círculo de pouso.
		for (int x = -hw; x <= hw; x++)
			for (int z = -hd; z <= hd; z++) {
				double r = Math.hypot(x, z);
				boolean borda = Math.abs(x) == hw || Math.abs(z) == hd;
				q.s(x, 0, z, borda ? CINZELADO : r <= 7.4 && r > 6.4 ? PRISMARINE_ESCURO : r <= 6.4 && r > 5.4 ? PRISMARINE : r <= 3.4 && r > 2.4 ? PRISMARINE : r <= 5.4 ? QUARTZO_LISO : CALCITA);
			}
		for (int[] p : LUZES_POUSO)
			q.s(p[0], 0, p[1], LANTERNA_MAR);
		for (int s : new int[]{-1, 1}) // eixo do pouso
			q.s(s * 4, 0, 0, LUZ);
		q.atril(0, 1, 0, Direction.SOUTH);
		plataforma(q, cor);
		// Placas na frente da plataforma, à altura dos olhos de quem está no círculo.
		q.placa(0, 2, -2, Direction.SOUTH, ChatFormatting.DARK_AQUA, "Estação do", "Aeróbus", LayoutColonia.nomeCurto(e.id()), "clique no atril");
		q.placa(0, 1, -2, Direction.SOUTH, ChatFormatting.BLACK, "Carro aéreo a", "cinco metros", "do solo", "(Nosso Lar, 10)");
		painel(q, -5, minha, linhas.get(minha), ChatFormatting.DARK_GREEN);
		if (radial != null)
			painel(q, 2, radial, linhas.get(radial), ChatFormatting.DARK_BLUE);
		else {
			q.placa(2, 2, -2, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Outras linhas:", "baldeação nas", "estações dos", "quatro eixos");
			int k = 1;
			for (String nome : linhas.keySet())
				if (!nome.equals(minha)) {
					String[] t = titulo(nome);
					q.placa(2 + k % 4, 2 - k / 4, -2, Direction.SOUTH, ChatFormatting.BLACK, t[0], t[1], linhas.get(nome).size() + " paradas", "");
					k++;
				}
		}
		for (int s : new int[]{-1, 1})
			abrigo(q, s, cor);
		// Pórtico de entrada, com o nome da estação para quem chega e para quem sai.
		for (int s : new int[]{-1, 1}) {
			q.caixa(s * 2, 1, hd, s * 2, 3, hd, PILAR);
			q.s(s * 2, 4, hd, LUZ);
		}
		q.caixa(-1, 4, hd, 1, 4, hd, TIJOLO_QUARTZO);
		for (int x = -2; x <= 2; x++)
			q.s(x, 5, hd, x == 0 ? cor : laje(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, SlabType.BOTTOM));
		q.s(0, 6, hd, Blocks.END_ROD.defaultBlockState());
		q.placa(0, 4, hd + 1, Direction.SOUTH, ChatFormatting.DARK_AQUA, "Estação do", "Aeróbus", LayoutColonia.nomeCurto(e.id()), "");
		q.placa(0, 4, hd - 1, Direction.NORTH, ChatFormatting.DARK_AQUA, "Vá em paz", "", LayoutColonia.nomeCurto(e.id()), "");
		// Balizas nos cantos da frente: orientam o pouso de longe.
		for (int s : new int[]{-1, 1}) {
			q.s(s * hw, 1, hd, CINZELADO);
			q.caixa(s * hw, 2, hd, s * hw, 5, hd, PILAR);
			q.s(s * hw, 6, hd, cor);
			q.s(s * hw, 7, hd, LUZ);
			q.s(s * hw, 8, hd, Blocks.END_ROD.defaultBlockState());
		}
		// Canteiros ao lado do círculo, na cor da estação.
		int flor = Math.floorMod(e.id().hashCode(), 7);
		for (int s : new int[]{-1, 1})
			for (int z = -1; z <= 4; z++) {
				q.s(s * 8, 0, z, GRAMA);
				q.planta(s * 8, 1, z, florDeCor(z % 2 == 0 ? flor : BRANCO, z));
			}
		l.finalizar();
	}

	/** Luzes no anel de pouso (x, z), relativas ao atril. */
	static final int[][] LUZES_POUSO = {{7, 0}, {-7, 0}, {0, 7}, {5, 5}, {-5, 5}, {7, 2}, {-7, 2}, {7, -2}, {-7, -2}, {3, 6}, {-3, 6}};

	/** Plataforma de embarque: piso na altura da porta do carro, parede de vidro ao norte e cobertura em arco. */
	private static void plataforma(Quadro q, BlockState cor) {
		q.caixa(-6, 1, -8, 6, 1, -3, TIJOLO_QUARTZO);
		q.caixa(-6, 2, -8, 6, 2, -3, QUARTZO_LISO);
		for (int x = -6; x <= 6; x++)
			q.s(x, 2, -3, x % 3 == 0 ? LANTERNA_MAR : PRISMARINE_ESCURO); // faixa de segurança iluminada
		BlockState degrau = Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState();
		for (int s : new int[]{-1, 1}) {
			BlockState d = degrau.setValue(StairBlock.FACING, s > 0 ? Direction.WEST : Direction.EAST);
			for (int z = -7; z <= -4; z++) {
				q.s(s * 8, 1, z, d);
				q.s(s * 7, 1, z, QUARTZO_LISO);
				q.s(s * 7, 2, z, d);
			}
			q.caixa(s * 7, 1, -3, s * 8, 1, -3, TIJOLO_QUARTZO);
			q.s(s * 7, 2, -3, TIJOLO_QUARTZO);
			q.caixa(s * 7, 1, -8, s * 8, 1, -8, TIJOLO_QUARTZO);
			q.s(s * 7, 2, -8, TIJOLO_QUARTZO);
			// Colunas da cobertura e guarda-corpo nas pontas; o meio fica aberto para o embarque.
			q.caixa(s * 6, 3, -3, s * 6, 6, -3, PILAR);
			q.s(s * 5, 3, -3, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
			q.s(s * 4, 3, -3, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.BOTTOM));
			q.banco(s > 0 ? 2 : -4, 3, -7, Direction.EAST, 3, Direction.SOUTH);
		}
		for (int x = -6; x <= 6; x++) {
			boolean coluna = Math.abs(x) % 3 == 0;
			for (int y = 3; y <= 6; y++)
				q.s(x, y, -8, coluna ? PILAR : y == 6 ? PRISMARINE : VIDRO);
		}
		for (int x = -7; x <= 7; x++) {
			boolean nervura = Math.abs(x) % 3 == 0 || Math.abs(x) == 7;
			q.s(x, 7, -8, COBRE_CORTADO);
			q.s(x, 8, -7, nervura ? COBRE_CORTADO : cor);
			for (int z = -6; z <= -5; z++)
				q.s(x, 9, z, nervura ? COBRE_CORTADO : cor);
			q.s(x, 8, -4, nervura ? COBRE_CORTADO : cor);
			q.s(x, 7, -3, COBRE_CORTADO);
		}
		for (int x : new int[]{-3, 0, 3})
			q.s(x, 8, -5, LUZ);
		q.atril(0, 3, -6, Direction.SOUTH);
	}

	/** Abrigo baixo ao sul, de cada lado da entrada: banco voltado para o círculo e cobertura leve. */
	private static void abrigo(Quadro q, int s, BlockState cor) {
		for (int x = 4; x <= 7; x++) {
			boolean ponta = x == 4 || x == 7;
			for (int y = 1; y <= 3; y++)
				q.s(s * x, y, 7, ponta ? PILAR : y == 1 ? TIJOLO_QUARTZO : VIDRO);
			for (int z = 5; z <= 7; z++)
				q.s(s * x, 4, z, z == 5 ? laje(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, SlabType.BOTTOM) : ponta ? COBRE_CORTADO : cor);
		}
		q.s(s * 5, 1, 6, Blocks.BIRCH_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
		q.s(s * 6, 1, 6, Blocks.BIRCH_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
		q.s(s * 4, 3, 6, LUZ);
	}

	private static String[] titulo(String linha) {
		int i = linha.lastIndexOf(' ');
		return new String[]{linha.substring(0, i), linha.substring(i + 1)};
	}

	/** Título da linha e as paradas, quatro por placa, lado a lado a partir de {@code x0}. */
	private static void painel(Quadro q, int x0, String linha, List<String> paradas, ChatFormatting cor) {
		String[] t = titulo(linha);
		q.placa(x0, 2, -2, Direction.SOUTH, cor, t[0], t[1], paradas.size() + " paradas", "(passa aqui)");
		for (int k = 0; k * 4 < paradas.size(); k++) {
			String[] n = new String[4];
			for (int i = 0; i < 4; i++)
				n[i] = k * 4 + i < paradas.size() ? LayoutColonia.nomeCurto(paradas.get(k * 4 + i)) : "";
			q.placa(x0 + 1 + k, 2, -2, Direction.SOUTH, ChatFormatting.BLACK, n);
		}
	}

	/** O antigo carro de blocos (cenário). Só serve para {@link Aerobus#removerCenario} reconhecê-lo em mundos antigos. */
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
