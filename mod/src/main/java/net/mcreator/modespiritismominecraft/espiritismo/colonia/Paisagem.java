package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Regiao;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Curva;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Colina;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Chao;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import java.util.List;
import java.util.ArrayList;

/**
 * Paisagismo da cidade: árvores de rua, postes, totens, bancos (alguns pairando, como nas cenas do filme), feixes de luz
 * e flores. As árvores e os móveis são sorteados uma vez, sempre do mesmo jeito; as flores saem de uma conta feita em
 * cada coluna. Nada aqui toca o mundo: tudo é desenhado dentro de uma {@link Cidade.Quadra}.
 */
final class Paisagem {
	private Paisagem() {
	}

	enum Tipo {
		ARVORE, ALAMEDA, POSTE, TOTEM, BANCO, BANCO_OVAL, FEIXE
	}

	record Item(Tipo tipo, int x, int z, int variante) {
	}

	/** Alcance máximo de um item em volta do seu centro. */
	private static final int ALCANCE = 5;

	private static long cel(int cx, int cz) {
		return ((long) cx << 32) ^ (cz & 0xffffffffL);
	}

	static int sorte(int x, int z, int sal) {
		long h = x * 341873128712L + z * 132897987541L + sal * 42317861L + 1857;
		h ^= h >>> 31;
		h *= 0x9E3779B97F4A7C15L;
		h ^= h >>> 29;
		return (int) (h & 0x7fffffff);
	}

	/** Ruído suave de 0 a 1 (manchas de {@code escala} blocos). */
	static double mancha(int x, int z, int escala, int sal) {
		int x0 = Math.floorDiv(x, escala), z0 = Math.floorDiv(z, escala);
		double fx = (double) Math.floorMod(x, escala) / escala, fz = (double) Math.floorMod(z, escala) / escala;
		fx = fx * fx * (3 - 2 * fx);
		fz = fz * fz * (3 - 2 * fz);
		double a = sorte(x0, z0, sal) % 1000, b = sorte(x0 + 1, z0, sal) % 1000, c = sorte(x0, z0 + 1, sal) % 1000, d = sorte(x0 + 1, z0 + 1, sal) % 1000;
		return ((a * (1 - fx) + b * fx) * (1 - fz) + (c * (1 - fx) + d * fx) * fz) / 1000;
	}

	// ================================================================ Células reservadas

	private static final int R = LayoutColonia.R_MARGEM, LADO = LayoutColonia.LADO;

	private static int chave(int x, int z) {
		return (x + R) * LADO + z + R;
	}

	private static boolean fora(int x, int z) {
		return x < -R || z < -R || x > R || z > R;
	}

	/** Calçadas de acesso e canteiros (1) e vizinhança dos pontos nomeados (2): árvores e móveis desviam delas. */
	private static final class Reserva {
		static final byte[] CELULAS = new byte[LADO * LADO];
		static {
			for (Edificio e : LayoutColonia.edificios())
				for (int[] c : Pecas.celulasAcesso(e))
					CELULAS[chave(c[0], c[1])] |= 1;
			for (BlockPos p : LayoutColonia.pontosRelativos().values())
				for (int x = -2; x <= 2; x++)
					for (int z = -2; z <= 2; z++)
						CELULAS[chave(p.getX() + x, p.getZ() + z)] |= (byte) (Math.max(Math.abs(x), Math.abs(z)) <= 1 ? 6 : 4);
		}
	}

	/** Área de pouso do aeróbus: perto de uma estação nada alto pode ficar sob o casco, que desce e gira ali. */
	static boolean pouso(int x, int z, int raio) {
		for (String id : LayoutColonia.destinosAerobus().keySet()) {
			LayoutColonia.Edificio e = LayoutColonia.edificio(id);
			int dx = x - e.cx(), dz = z - e.cz();
			if (dx * dx + dz * dz <= raio * raio)
				return true;
		}
		return false;
	}

	/** Colado (1 bloco) a um ponto nomeado? Os pontos ficam sempre livres de plantas. */
	static boolean pertoDePonto(int x, int z) {
		return !fora(x, z) && (Reserva.CELULAS[chave(x, z)] & 2) != 0;
	}

	// ================================================================ Árvores e móveis

	private static final class Itens {
		static final Long2ObjectOpenHashMap<List<Item>> POR_CELULA = new Long2ObjectOpenHashMap<>();
		static final List<Item> TODOS = new ArrayList<>();
		private static final byte[] OCUPADO = new byte[LADO * LADO];

		static {
			montar();
			for (Item i : TODOS)
				for (int cx = (i.x() - ALCANCE) >> 4; cx <= (i.x() + ALCANCE) >> 4; cx++)
					for (int cz = (i.z() - ALCANCE) >> 4; cz <= (i.z() + ALCANCE) >> 4; cz++)
						POR_CELULA.computeIfAbsent(cel(cx, cz), k -> new ArrayList<>()).add(i);
		}

		/** Gramado livre num quadrado de meia-largura {@code raio}, longe de prédios {@code margem} blocos. */
		static boolean livre(int x, int z, int raio, int margem) {
			if (fora(x - raio, z - raio) || fora(x + raio, z + raio) || LayoutColonia.distanciaEdificio(x, z) <= margem)
				return false;
			for (int dx = -raio; dx <= raio; dx++)
				for (int dz = -raio; dz <= raio; dz++)
					if (LayoutColonia.chao(x + dx, z + dz) != Chao.GRAMA || Reserva.CELULAS[chave(x + dx, z + dz)] != 0 || OCUPADO[chave(x + dx, z + dz)] != 0)
						return false;
			return true;
		}

		static boolean por(Tipo t, double x, double z, int variante, int raio, int margem) {
			int ix = (int) Math.round(x), iz = (int) Math.round(z);
			if (!livre(ix, iz, raio, margem) || t != Tipo.BANCO && t != Tipo.BANCO_OVAL && pouso(ix, iz, 13))
				return false;
			TODOS.add(new Item(t, ix, iz, variante));
			for (int dx = -raio; dx <= raio; dx++)
				for (int dz = -raio; dz <= raio; dz++)
					OCUPADO[chave(ix + dx, iz + dz)] = 1;
			return true;
		}

		/** Procura o lugar livre mais próximo. */
		static void perto(Tipo t, int x, int z, int variante, int raio, int margem) {
			for (int r = 0; r <= 14; r++)
				for (int dx = -r; dx <= r; dx++)
					for (int dz = -r; dz <= r; dz++)
						if (Math.max(Math.abs(dx), Math.abs(dz)) == r && por(t, x + dx, z + dz, variante, raio, margem))
							return;
		}

		static void montar() {
			// Bancos que pairam: na margem do lago e nas encostas, virados para a Terra (sul).
			for (int x : new int[]{-108, -92, 40, 104, 118, 134})
				perto(Tipo.BANCO_OVAL, x, 408 + Math.abs(x) / 12, 0, 4, 3);
			for (Colina c : LayoutColonia.colinas())
				if (c.r() >= 18)
					for (int s : new int[]{-1, 1})
						perto(Tipo.BANCO_OVAL, c.cx() + s * 6, c.cz() + 2, 0, 4, 3);
			// Feixes finos de luz: pontas da estrela, parques e bairros.
			for (int a : LayoutColonia.EIXOS) {
				int[] p = LayoutColonia.local(a, 532, 11), q = LayoutColonia.local(a, 606, 60);
				perto(Tipo.FEIXE, p[0], p[1], 0, 1, 2);
				perto(Tipo.FEIXE, q[0], q[1], 0, 1, 2);
			}
			for (int a : LayoutColonia.AVENIDAS) {
				int[] p = LayoutColonia.local(a, 385, 14);
				perto(Tipo.FEIXE, p[0], p[1], 0, 1, 2);
			}
			// Totens nos cruzamentos das avenidas com os anéis.
			int[] angulos = new int[12];
			for (int i = 0; i < 12; i++)
				angulos[i] = i * 30;
			for (int a : angulos)
				for (int anel : new int[]{LayoutColonia.ANEL1, LayoutColonia.ANEL2, LayoutColonia.ANEL3, LayoutColonia.ANEL4}) {
					double rr = anel == LayoutColonia.ANEL4 ? anel - 8 : anel + 8;
					for (int lado : new int[]{-1, 1}) {
						int[] p = LayoutColonia.local(a, rr, 9 * lado);
						if (lado < 0 || !livre(p[0], p[1], 1, 2) || a % 60 != 0)
							perto(Tipo.TOTEM, p[0], p[1], 0, 1, 2);
					}
				}
			// Árvores e postes ao longo das avenidas e dos anéis.
			int via = 0;
			for (Curva c : LayoutColonia.vias()) {
				int cor = switch (via) {
					case 0 -> 2; // anel dos Ministérios: cerejeiras
					case 1 -> 5; // anel dos Parques: copas alaranjadas
					case 2 -> 1; // anel dos Bairros: bétulas
					case 3 -> 0; // anel da Muralha: carvalhos
					default -> via < 10 ? 4 : via < 16 ? 2 : 4; // avenidas dos parques e lados da estrela: lilases
				};
				int k = 0;
				for (double s = 6; s < c.comprimento() - 4; s += 7, k++) {
					double[] p = c.em(s);
					for (int lado : new int[]{-1, 1}) {
						double nx = -p[3] * lado, nz = p[2] * lado;
						if (k % 3 == 0)
							por(Tipo.POSTE, p[0] + nx * 6, p[1] + nz * 6, 4, 0, 1);
						else
							por(Tipo.ALAMEDA, p[0] + nx * 8.6, p[1] + nz * 8.6, k % 9 == 4 ? 3 : cor, 2, 4);
					}
				}
				via++;
			}
			// Alamedas dos bairros: postes baixos e arvorezinhas.
			for (int raio : new int[]{LayoutColonia.ANEL_BAIRROS, LayoutColonia.ANEL_BAIRROS_2}) {
				Curva c = new LayoutColonia.Arco(raio, 0, 360);
				int k = 0;
				for (double s = 0; s < c.comprimento(); s += 9, k++) {
					double[] p = c.em(s);
					int lado = k % 2 == 0 ? 1 : -1;
					por(Tipo.POSTE, p[0] - p[3] * 3.6 * lado, p[1] + p[2] * 3.6 * lado, 3, 0, 1);
				}
			}
			// Bancos comuns nos parques, junto às vias.
			for (int a : LayoutColonia.AVENIDAS)
				for (int u = 312; u < 540; u += 21)
					for (int lado : new int[]{-1, 1}) {
						int[] p = LayoutColonia.local(a, u, 7 * lado);
						int[] d = LayoutColonia.local(a, 0, -lado);
						por(Tipo.BANCO, p[0], p[1], rumo(d[0], d[1]), 1, 2);
					}
			// Árvores soltas: densas no Bosque das Águas, à vontade nos parques, poucas nos quarteirões e bairros.
			for (int gx = -R; gx <= R; gx += 6)
				for (int gz = -R; gz <= R; gz += 6) {
					int h = sorte(gx, gz, 3);
					int x = gx + h % 6, z = gz + h / 7 % 6;
					double r = LayoutColonia.raio(x, z);
					if (r <= LayoutColonia.R_PRACA + 4 || r > LayoutColonia.R_MURO - 9)
						continue;
					Regiao reg = LayoutColonia.regiao(x, z);
					double ang = LayoutColonia.angulo(x, z);
					boolean bosque = reg == Regiao.PARQUE && ang > 62 && ang < 118;
					double m = mancha(x, z, 24, 5);
					int chance = bosque ? (r < LayoutColonia.ANEL2 ? 72 : 38) : switch (reg) {
						case PARQUE -> m > 0.52 ? 62 : 9;
						case MINISTERIOS -> 16;
						case PONTA -> 22;
						case BAIRRO -> 26;
						case CINTURAO -> 34;
						default -> 0;
					};
					// a vista do lago fica aberta: nada alto entre a margem norte e a água
					if (z > LayoutColonia.ANEL2 && Math.abs(x) < 150 && z < LayoutColonia.R_LAGO || LayoutColonia.lagoBosque(x, z) < 1.25)
						chance = 0;
					if (h / 49 % 100 >= chance || LayoutColonia.relevo(x, z) > 2)
						continue;
					int t = h / 4999 % 100, tipo;
					if (bosque)
						tipo = t < 45 ? 0 : t < 65 ? 1 : t < 78 ? 3 : t < 90 ? 4 : 5;
					else if (reg == Regiao.PARQUE)
						tipo = m > 0.7 ? (t < 70 ? 4 : 2) : m > 0.6 ? (t < 70 ? 5 : 0) : new int[]{0, 1, 2, 3, 4}[t % 5];
					else
						tipo = new int[]{0, 1, 2, 3, 4, 5}[t % 6];
					por(Tipo.ARVORE, x, z, tipo, 2, 4);
				}
		}

		private static int rumo(int vx, int vz) {
			return LayoutColonia.rumo(vx, vz).get2DDataValue();
		}
	}

	static List<Item> itens() {
		return Itens.TODOS;
	}

	static void aquecer() {
		Itens.TODOS.size();
		Corredor.COLUNAS.clone();
	}

	private static void desenharItem(Lote l, Item i) {
		BlockPos base = new BlockPos(i.x(), LayoutColonia.relevo(i.x(), i.z()) + 1, i.z());
		switch (i.tipo()) {
			case ARVORE -> Pecas.arvore(l, base, RandomSource.create(sorte(i.x(), i.z(), 11)), i.variante());
			case ALAMEDA -> Pecas.arvoreAlameda(l, base, i.variante());
			case POSTE -> Pecas.poste(l, base, i.variante());
			case TOTEM -> Pecas.totem(l, i.x(), i.z());
			case BANCO -> {
				Direction olha = Direction.from2DDataValue(i.variante());
				for (int k = -1; k <= 1; k++)
					l.bloco(base.relative(olha.getClockWise(), k), Pecas.escada(Blocks.QUARTZ_STAIRS, olha.getOpposite()));
			}
			case BANCO_OVAL -> Pecas.bancoOval(l, base);
			case FEIXE -> Pecas.feixe(l, base.below());
		}
	}

	/** Colunas sob os corredores do aeróbus: copas de árvore que passariam por cima da via são aparadas. */
	private static final class Corredor {
		static final byte[] COLUNAS = new byte[LADO * LADO];
		static {
			int w = LayoutColonia.CORREDOR_MEIA_LARGURA;
			for (List<double[]> via : LayoutColonia.corredoresAerobus(1))
				for (double[] p : via)
					for (int dx = -w; dx <= w; dx++)
						for (int dz = -w; dz <= w; dz++) {
							int x = (int) Math.round(p[0]) + dx, z = (int) Math.round(p[1]) + dz;
							if (dx * dx + dz * dz <= w * w && !fora(x, z))
								COLUNAS[chave(x, z)] = 1;
						}
			// E a área em que o carro desce e gira, sobre cada estação.
			for (String id : LayoutColonia.destinosAerobus().keySet()) {
				LayoutColonia.Edificio e = LayoutColonia.edificio(id);
				for (int dx = -9; dx <= 9; dx++)
					for (int dz = -9; dz <= 9; dz++)
						if (dx * dx + dz * dz <= 81 && !fora(e.cx() + dx, e.cz() + dz))
							COLUNAS[chave(e.cx() + dx, e.cz() + dz)] = 1;
			}
		}
	}

	/** Canteiros de um prédio que uma calçada vizinha cobriu: a planta sai junto com o canteiro. */
	private static void semSuporte(Cidade.Quadra q) {
		for (int lx = 0; lx < 16; lx++)
			for (int lz = 0; lz < 16; lz++) {
				BlockState s = q.ler(lx, 1, lz);
				if (!(s.getBlock() instanceof net.minecraft.world.level.block.VegetationBlock) || s.canSurvive(q, new BlockPos(q.ox + lx, 1, q.oz + lz)))
					continue;
				q.por(lx, 1, lz, Pecas.AR);
				if (q.ler(lx, 2, lz).getBlock() instanceof DoublePlantBlock)
					q.por(lx, 2, lz, Pecas.AR);
			}
	}

	private static void aparar(Cidade.Quadra q) {
		for (int lx = 0; lx < 16; lx++)
			for (int lz = 0; lz < 16; lz++)
				if (!fora(q.ox + lx, q.oz + lz) && Corredor.COLUNAS[chave(q.ox + lx, q.oz + lz)] != 0)
					for (int y = LayoutColonia.CORREDOR_Y0; y <= 16; y++)
						if (q.ler(lx, y, lz).getBlock() instanceof net.minecraft.world.level.block.LeavesBlock)
							q.por(lx, y, lz, Pecas.AR);
	}

	// ================================================================ Desenho de uma quadra

	static void desenhar(Cidade.Quadra q) {
		Lote l = new Lote(q);
		for (int cx = q.ox >> 4; cx <= (q.ox + 15) >> 4; cx++)
			for (int cz = q.oz >> 4; cz <= (q.oz + 15) >> 4; cz++) {
				List<Item> itens = Itens.POR_CELULA.get(cel(cx, cz));
				if (itens == null)
					continue;
				// (um item perto da divisa está em mais de uma célula: desenhar de novo dá no mesmo)
				for (Item i : itens)
					desenharItem(l, i);
			}
		aparar(q);
		semSuporte(q);
		for (int lz = 0; lz < 16; lz++)
			for (int lx = 0; lx < 16; lx++)
				if (q.faixa[lz << 4 | lx] == Cidade.CIDADE)
					flores(q, lx, lz, q.ox + lx, q.oz + lz);
	}

	private static BlockState petalas(int h) {
		return (h % 2 == 0 ? Blocks.PINK_PETALS : Blocks.WILDFLOWERS).defaultBlockState().setValue(FlowerBedBlock.AMOUNT, 1 + h / 2 % 4).setValue(FlowerBedBlock.FACING,
				Direction.from2DDataValue(h / 8 % 4));
	}

	private static final int[] FAIXAS = {Pecas.LILAS, Pecas.ROSA, Pecas.AMARELO, Pecas.VERMELHO, Pecas.BRANCO};

	private static void flores(Cidade.Quadra q, int lx, int lz, int x, int z) {
		Chao c = LayoutColonia.chao(x, z);
		int h = sorte(x, z, 7);
		if (c == Chao.AGUA) {
			double d = LayoutColonia.lagoBosque(x, z);
			if (d <= 0.97 && d > 0.62 && h % 13 == 0 && q.ler(lx, -1, lz).is(Blocks.WATER) && q.ler(lx, 0, lz).isAir())
				q.por(lx, 0, lz, Blocks.LILY_PAD.defaultBlockState());
			return;
		}
		if (c != Chao.GRAMA)
			return;
		int y = q.relevo[lz << 4 | lx];
		if (!q.ler(lx, y, lz).is(Blocks.GRASS_BLOCK) || !q.ler(lx, y + 1, lz).isAir() || LayoutColonia.distanciaEdificio(x, z) <= 1 || pertoDePonto(x, z))
			return;
		double r = LayoutColonia.raio(x, z);
		if (r > LayoutColonia.R_MURO + 5)
			return;
		Regiao reg = LayoutColonia.regiao(x, z);
		BlockState s = null;
		boolean luz = false;
		double av = Math.min(LayoutColonia.eixoAvenida(x, z), r < LayoutColonia.R_PONTA ? LayoutColonia.ladoEstrela(x, z) : Double.MAX_VALUE);
		double anel = Math.min(Math.abs(r - LayoutColonia.ANEL1), Math.abs(r - LayoutColonia.ANEL2));
		boolean margemDoLago = z > LayoutColonia.ANEL2 - 4 && z < LayoutColonia.R_LAGO && Math.abs(x) < 150 && LayoutColonia.lagoBosque(x, z) < 1.9;
		if (y > 0 || margemDoLago) {
			// Encostas e margem do lago: faixas largas de cor, acompanhando a curva do terreno.
			double t = y > 0 ? y * 1.15 : LayoutColonia.lagoBosque(x, z) * 7;
			int faixa = FAIXAS[(int) Math.floorMod((long) Math.floor(t + mancha(x, z, 9, 2)), FAIXAS.length)];
			if (h % 100 < 86)
				s = Pecas.florDeCor(faixa, x + z);
			else if (h % 100 < 90) {
				s = Blocks.TORCHFLOWER.defaultBlockState();
				luz = true;
			}
		} else if (Math.min(av, anel) > 4.9 && Math.min(av, anel) <= 6.4) {
			// Canteiro contínuo na beira das avenidas, em trechos de cor.
			int trecho = (int) ((av < anel ? r : LayoutColonia.angulo(x, z) * 3) / 14);
			s = Pecas.florDeCor(trecho % 2 == 0 ? Pecas.BRANCO : 1 + (trecho / 2 + (int) (LayoutColonia.angulo(x, z) / 30)) % 6, x + z);
		} else {
			double m = mancha(x, z, 11, 9);
			int densidade = switch (reg) {
				case PARQUE -> 300;
				case MINISTERIOS -> 190;
				case PONTA -> 150;
				case BAIRRO -> 130;
				case CINTURAO -> 170;
				default -> 60;
			};
			int t = h % 1000;
			if (m > 0.66 && t < densidade * 2)
				s = Pecas.florDeCor((int) (mancha(x, z, 23, 4) * 6.99), x + z); // moita de uma cor só
			else if (t < densidade / 3)
				s = Pecas.florDeCor(h / 1000 % 7, x);
			else if (t < densidade * 3 / 4)
				s = (h / 1000 % 5 == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState();
			else if (t < densidade)
				s = petalas(h / 1000);
			else if (t < densidade + 8)
				s = (h / 1000 % 3 == 0 ? Blocks.LILAC : h / 1000 % 3 == 1 ? Blocks.PEONY : Blocks.ROSE_BUSH).defaultBlockState();
			else if (t < densidade + 14)
				s = Blocks.FLOWERING_AZALEA.defaultBlockState();
			else if (t < densidade + 20 && reg == Regiao.PARQUE) {
				s = Blocks.TORCHFLOWER.defaultBlockState();
				luz = true;
			}
		}
		if (s == null)
			return;
		if (s.getBlock() instanceof DoublePlantBlock) {
			if (!q.ler(lx, y + 2, lz).isAir())
				return;
			q.por(lx, y + 1, lz, s.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
			q.por(lx, y + 2, lz, s.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
			return;
		}
		q.por(lx, y + 1, lz, s);
		// "Flores que emitem luz suave": a claridade vem de um bloco de luz invisível logo acima.
		if (luz && q.ler(lx, y + 2, lz).isAir())
			q.por(lx, y + 2, lz, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 9));
	}
}
