package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;

import static net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas.*;

/**
 * Equipamentos da cidade: Hospital Central (alas e leitos em dois pavimentos), Biblioteca (átrio de três níveis),
 * Escola, Auditório, Campo da Música, Torre de Comunicação, Oficinas, Reservatório do Rio Azul, Jardins de Cura e os
 * Postos de Orientação dos portões.
 */
final class PecasServicos {
	private PecasServicos() {
	}

	private static final BlockState LAJE_ALTA = laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP);

	// ================================================================ Hospital

	static void hospital(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		Estilo est = new Estilo(TIJOLO_QUARTZO, DIORITO, PRISMARINE, VIDRO, QUARTZO_LISO, ChatFormatting.DARK_BLUE);
		// Saguão (frente) e, depois, o bloco das alas (fundo, dois pavimentos), que fecha a parede comum.
		piso(q, -8, -4, 8, 20, 0, QUARTZO_LISO, CALCITA);
		corpo(q, -8, -4, 8, 20, 1, 7, est, true);
		piso(q, -28, -20, 28, -4, 0, QUARTZO_LISO, CALCITA);
		corpo(q, -28, -20, 28, -4, 1, 11, est, true);
		for (int x = -2; x <= 2; x++)
			for (int y = 1; y <= 4; y++)
				q.s(x, y, -4, Math.abs(x) == 2 || y == 4 ? PILAR : AR);
		portico(q, 20, 1, 2, 4, est, "Hospital", "Central", "de Nosso Lar", "");
		// Segundo pavimento das alas.
		for (int x = -27; x <= 27; x++)
			for (int z = -19; z <= -5; z++)
				q.s(x, 6, z, Math.floorMod(x, 6) == 3 && Math.floorMod(z, 4) == 2 ? LANTERNA_MAR : QUARTZO_LISO);
		for (int andar = 0; andar < 2; andar++) {
			int y = 1 + andar * 6;
			// Parede do corredor (z = -8) com uma passagem por ala, e divisórias entre as alas.
			for (int x = -27; x <= 27; x++)
				for (int h = 0; h < 4; h++) {
					int m = Math.floorMod(x + 27, 9);
					boolean vao = (m == 4 || m == 5) && h < 3;
					q.s(x, y + h, -8, vao ? AR : h == 3 ? est.faixa() : h == 0 ? est.parede() : est.vidro());
				}
			for (int x = -18; x <= 18; x += 9)
				for (int z = -19; z <= -9; z++)
					for (int h = 0; h < 4; h++)
						q.s(x, y + h, z, h == 3 ? est.faixa() : est.parede());
			for (int ala = 0; ala < 6; ala++) {
				int x0 = -27 + ala * 9 + (ala == 0 ? 0 : 1); // primeira coluna livre da ala
				int xc = -27 + ala * 9 + 4;
				q.cama(xc - 2, y, -17, Direction.NORTH, Blocks.WHITE_BED);
				q.cama(xc + 2, y, -17, Direction.NORTH, Blocks.LIGHT_BLUE_BED);
				q.s(xc, y, -19, LAJE_ALTA);
				vaso(q, xc, y + 1, -19, ala + andar * 3);
				q.banco(xc - 1, y, -11, Direction.EAST, 2, Direction.NORTH);
				q.placa(xc + 2, y + 1, -7, Direction.SOUTH, est.cor(), "Ala " + (ala + 1 + andar * 6), andar == 0 ? "recém-chegados" : "convalescentes", "", "");
			}
		}
		// Escada do corredor (lado oeste local), com passagem livre ao lado.
		escadaReta(q, -19, 1, -6, Direction.WEST, 6, 2);
		q.placa(-17, 3, -7, Direction.SOUTH, est.cor(), "↑ Alas 7 a 12", "(andar de cima)", "", "");
		// Saguão: balcão, bancos de espera e orientação.
		for (int x = -5; x <= 5; x++)
			if (Math.abs(x) > 1)
				q.s(x, 1, 2, LAJE_ALTA);
		q.atril(-6, 1, 3, Direction.SOUTH);
		for (int s : new int[]{-1, 1}) {
			q.banco(s * 7, 1, 8, Direction.SOUTH, 6, s > 0 ? Direction.WEST : Direction.EAST);
			vaso(q, s * 7, 1, 15, s + 4);
			lustre(q, s * 4, 7, 10, 2);
		}
		q.placa(-4, 3, 19, Direction.NORTH, est.cor(), "Tratamento:", "repouso, passes,", "água e prece", "");
		q.placa(4, 3, 19, Direction.NORTH, est.cor(), "Nada se cobra:", "dai de graça o", "que de graça", "recebestes");
		q.placa(-4, 3, -3, Direction.SOUTH, est.cor(), "Alas 1 a 6", "em frente", "", "");
		q.placa(4, 3, -3, Direction.SOUTH, est.cor(), "A dor não é", "castigo: é", "convite a", "recomeçar");
		// Pátios de convalescença nos dois lados do saguão: fonte, bancos, flores.
		RandomSource r = RandomSource.create(1944L + e.id().hashCode());
		for (int s : new int[]{-1, 1}) {
			int cx = s * 18, cz = 8;
			for (int x = 9; x <= 28; x++)
				for (int z = -3; z <= 20; z++) {
					boolean cerca = x == 28 || z == 20;
					int rx = s * x;
					if (cerca) {
						if (!(z == 20 && Math.abs(x - 18) <= 1))
							q.s(rx, 1, z, (x + z) % 3 == 0 ? FOLHAS_FLOR : FOLHAS);
						continue;
					}
					double d = Math.sqrt((x - 18) * (x - 18) + (z - cz) * (z - cz));
					if (d <= 4.4 || Math.abs(x - 18) <= 1 && z > cz || d > 6.5 && d <= 7.5)
						q.s(rx, 0, z, d <= 4.4 ? QUARTZO_LISO : CALCITA);
					else if (x > 9 && z > -3) {
						BlockState f = d <= 6.5 ? florDeCor(s > 0 ? AZUL : ROSA, x + z) : r.nextInt(3) == 0 ? florDeCor(BRANCO, x * 3 + z) : r.nextInt(4) == 0 ? petalas(r) : null;
						if (f != null && !(Math.abs(x - 11) <= 0 && z == 18) && !(x == 26 && z == 18))
							q.planta(rx, 1, z, f);
					}
				}
			fonte(l, q.p(cx, 0, cz), 2, 2);
			q.banco(cx - 1, 1, cz - 4, Direction.EAST, 3, Direction.SOUTH);
			poste(l, q.p(s * 26, 1, 18), 3);
			poste(l, q.p(s * 11, 1, 18), 3);
		}
		l.finalizar();
	}

	// ================================================================ Biblioteca

	static void biblioteca(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		Estilo est = new Estilo(TIJOLO_QUARTZO, DIORITO, PRISMARINE_ESCURO, Blocks.CYAN_STAINED_GLASS.defaultBlockState(), QUARTZO_LISO, ChatFormatting.DARK_GREEN);
		piso(q, -20, -16, 20, 16, 0, QUARTZO_LISO, CALCITA);
		corpo(q, -20, -16, 20, 16, 1, 14, est, false);
		portico(q, 16, 1, 2, 4, est, "Biblioteca", "Central", "de Nosso Lar", "");
		BlockState estanteMod = net.mcreator.modespiritismominecraft.espiritismo.biblioteca.RegistroBiblioteca.ESTANTE.get().defaultBlockState();
		for (int x = -19; x <= 19; x++)
			for (int z = -15; z <= 15; z++) {
				boolean atrio = Math.abs(x) <= 7 && Math.abs(z) <= 6;
				boolean beira = Math.abs(x) <= 8 && Math.abs(z) <= 7 && !atrio;
				// Galerias (níveis 2 e 3) em volta do átrio, com guarda-corpo.
				for (int nivel : new int[]{5, 10})
					if (!atrio) {
						q.s(x, nivel, z, beira ? CINZELADO : Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0 ? LANTERNA_MAR : QUARTZO_LISO);
						if (beira)
							q.s(x, nivel + 1, z, Blocks.DIORITE_WALL.defaultBlockState());
					}
				// Cobertura: laje com claraboia redonda sob a cúpula de vidro.
				if (!Quadro.dentro(x, z, 7))
					q.s(x, 15, z, Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0 ? LANTERNA_MAR : QUARTZO_LISO);
				// Rosa dos ventos no piso do átrio.
				if (atrio && (x == 0 || z == 0 || Math.abs(x) == Math.abs(z)) && Math.abs(x) <= 5 && Math.abs(z) <= 5)
					q.s(x, 0, z, x == 0 && z == 0 ? LANTERNA_MAR : PRISMARINE);
			}
		q.anel(0, 16, 0, 8, CINZELADO);
		q.cupula(0, 16, 0, 7, VIDRO, COBRE_CORTADO);
		q.s(0, 24, 0, OURO);
		// Estantes em pente nos três níveis (as do nível térreo junto à entrada são as estantes espíritas do mod).
		for (int nivel = 0; nivel < 3; nivel++) {
			int y = 1 + nivel * 5;
			for (int x = -18; x <= 18; x += 3) {
				for (int sz : new int[]{-1, 1})
					for (int k = 9; k <= 13; k++) {
						int z = sz * k;
						if (Math.abs(x) <= 3 && sz > 0)
							continue; // corredor da entrada
						if (nivel == 0 && sz < 0 && x <= -13)
							continue; // pé da escada
						if (nivel == 1 && sz < 0 && Math.abs(x) >= 13)
							continue; // patamares das escadas
						if (nivel == 2 && sz < 0 && x >= 13)
							continue;
						for (int h = 0; h < 3; h++) {
							boolean espirita = nivel == 0 && sz > 0 && k == 9 && h == 1 && Math.abs(x) <= 12;
							q.s(x, y + h, z, espirita ? estanteMod : h == 2 && k % 2 == 0 ? Blocks.CHISELED_BOOKSHELF.defaultBlockState() : ESTANTE);
						}
					}
			}
			// Mesas de leitura nas laterais.
			for (int sx : new int[]{-1, 1})
				for (int z = -4; z <= 4; z += 4) {
					q.s(sx * 14, y, z, LAJE_ALTA);
					q.s(sx * 15, y, z, LAJE_ALTA);
					q.banco(sx * 14, y, z + 1, Direction.EAST, 2, Direction.NORTH);
					if (z == 0)
						vaso(q, sx * 14, y + 1, z, nivel + sx);
				}
		}
		// Escadas: térreo → galeria 1 (lado oeste local) e galeria 1 → galeria 2 (lado leste local).
		escadaReta(q, -18, 1, -14, Direction.EAST, 5, 2);
		escadaReta(q, 18, 6, -14, Direction.WEST, 5, 2);
		for (int sx : new int[]{-1, 1}) {
			q.atril(sx * 9, 1, 3, sx > 0 ? Direction.WEST : Direction.EAST);
			q.atril(sx * 9, 1, -3, sx > 0 ? Direction.WEST : Direction.EAST);
		}
		q.placa(-4, 3, 15, Direction.NORTH, est.cor(), "Átrio da", "Biblioteca", "três níveis", "de estudo");
		q.placa(4, 3, 15, Direction.NORTH, est.cor(), "Estantes", "espíritas à", "direita e à", "esquerda");
		q.placa(-8, 3, -15, Direction.SOUTH, est.cor(), "Obras básicas:", "LE (1857)", "LM (1861)", "ESE (1864)");
		q.placa(8, 3, -15, Direction.SOUTH, est.cor(), "O Céu e o", "Inferno (1865)", "A Gênese", "(1868)");
		q.placa(0, 3, -15, Direction.SOUTH, est.cor(), "Allan Kardec", "organizou o", "ensino dos", "Espíritos");
		l.finalizar();
	}

	// ================================================================ Escola e Auditório

	static void escola(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		Estilo est = new Estilo(TIJOLO_QUARTZO, DIORITO, Blocks.YELLOW_TERRACOTTA.defaultBlockState(), VIDRO, QUARTZO_LISO, ChatFormatting.DARK_GREEN);
		piso(q, -16, -12, 16, 12, 0, QUARTZO_LISO, CALCITA);
		corpo(q, -16, -12, 16, 12, 1, 7, est, true);
		portico(q, 12, 1, 2, 4, est, "Escola", "de Nosso Lar", "centro de", "formação");
		String[][] salas = {{"Sala 1", "O mundo dos", "Espíritos", "(LE, 2ª parte)"}, {"Sala 2", "As leis", "morais", "(LE, 3ª parte)"}};
		for (int s : new int[]{-1, 1}) {
			// Divisória do corredor central, com porta para a sala.
			for (int z = -11; z <= 11; z++)
				for (int y = 1; y <= 7; y++) {
					boolean vao = z >= 4 && z <= 5 && y <= 3;
					q.s(s * 3, y, z, vao ? AR : y >= 2 && y <= 4 && z % 3 != 0 ? est.vidro() : est.parede());
				}
			// Quadro no fundo da sala, atril do instrutor e fileiras de bancos.
			for (int x = 6; x <= 13; x++)
				for (int y = 2; y <= 3; y++)
					q.s(s * x, y, -11, Blocks.BLACK_CONCRETE.defaultBlockState());
			q.atril(s * 9, 1, -8, Direction.SOUTH);
			for (int fila = 0; fila < 4; fila++)
				q.banco(s > 0 ? 6 : -13, 1, -4 + fila * 3, Direction.EAST, 8, Direction.NORTH);
			q.placa(s * 2, 3, 3, s > 0 ? Direction.WEST : Direction.EAST, est.cor(), salas[s < 0 ? 0 : 1]);
			vaso(q, s * 14, 1, 10, s + 5);
		}
		q.placa(0, 3, -11, Direction.SOUTH, est.cor(), "Amai-vos e", "instruí-vos", "(ESE, cap. VI,", "item 5)");
		q.s(0, 1, -11, LUZ);
		l.finalizar();
	}

	static void auditorio(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		Estilo est = new Estilo(TIJOLO_QUARTZO, DIORITO, Blocks.CYAN_TERRACOTTA.defaultBlockState(), Blocks.CYAN_STAINED_GLASS.defaultBlockState(), QUARTZO_LISO, ChatFormatting.DARK_AQUA);
		piso(q, -16, -15, 16, 15, 0, QUARTZO_LISO, CALCITA);
		corpo(q, -16, -15, 16, 15, 1, 9, est, true);
		portico(q, 15, 1, 2, 4, est, "Auditório", "palestras", "e estudos", "");
		// Palco elevado ao fundo, com tribuna.
		q.caixa(-12, 1, -14, 12, 1, -9, TABUA);
		for (int x = -12; x <= 12; x++)
			q.s(x, 1, -8, escada(Blocks.BIRCH_STAIRS, Direction.NORTH));
		q.atril(0, 2, -10, Direction.SOUTH);
		for (int s : new int[]{-1, 1}) {
			q.s(s * 11, 2, -13, LUZ);
			vaso(q, s * 9, 2, -13, s + 3);
			for (int y = 2; y <= 6; y++)
				q.s(s * 13, y, -14, Blocks.LIGHT_BLUE_WOOL.defaultBlockState());
		}
		// Plateia: dois blocos de bancos com corredor central.
		for (int fila = 0; fila < 7; fila++)
			for (int s : new int[]{-1, 1})
				q.banco(s > 0 ? 2 : -13, 1, -5 + fila * 3, Direction.EAST, 12, Direction.NORTH);
		q.placa(-8, 3, -14, Direction.SOUTH, est.cor(), "A palavra que", "esclarece é", "também", "caridade");
		q.placa(8, 3, -14, Direction.SOUTH, est.cor(), "Entrada franca:", "aqui nada", "se cobra", "");
		q.placa(-4, 3, 14, Direction.NORTH, est.cor(), "Silêncio e", "atenção: a", "palestra é", "prece em ação");
		l.finalizar();
	}

	// ================================================================ Campo da Música

	/** Anfiteatro ao ar livre (Nosso Lar, cap. 45). Palco em (0, -8) local; plateia em arcos. */
	static void campoDaMusica(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		int pz = -8;
		// Palco (no nível do chão) e concha acústica atrás dele.
		for (int x = -7; x <= 7; x++)
			for (int z = -7; z <= 7; z++) {
				if (!Quadro.dentro(x, z, 7))
					continue;
				q.s(x, 0, pz + z, Quadro.contorno(x, z, 7) ? CINZELADO : Quadro.dentro(x, z, 5) ? TABUA : QUARTZO_LISO);
				if (z < -1 && Quadro.contorno(x, z, 7)) {
					int alt = 3 + (int) Math.round(4.0 * -z / 7.0);
					for (int y = 1; y <= alt; y++)
						q.s(x, y, pz + z, y == alt ? COBRE_CORTADO : y % 3 == 0 ? Blocks.AMETHYST_BLOCK.defaultBlockState() : TIJOLO_QUARTZO);
				}
			}
		for (int s : new int[]{-1, 1}) {
			q.s(s * 4, 1, pz - 4, Blocks.NOTE_BLOCK.defaultBlockState());
			q.s(s * 6, 1, pz + 1, LUZ);
		}
		q.s(0, 1, pz - 5, Blocks.JUKEBOX.defaultBlockState());
		// Piano ao ar livre (filme): caixa escura, teclado claro e banquinho.
		for (int x = -4; x <= -3; x++) {
			q.s(x, 1, pz - 2, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
			q.s(x, 2, pz - 2, laje(Blocks.POLISHED_BLACKSTONE_SLAB, SlabType.BOTTOM));
			q.s(x, 1, pz - 1, laje(Blocks.SMOOTH_QUARTZ_SLAB, SlabType.TOP));
		}
		q.banco(-3, 1, pz, Direction.EAST, 1, Direction.NORTH);
		// Plateia: três arcos de bancos voltados para o palco, com corredor central.
		for (int raio : new int[]{10, 13, 16})
			for (int x = -raio; x <= raio; x++)
				for (int z = 1; z <= raio; z++) {
					if (!Quadro.contorno(x, z, raio) || Math.abs(x) <= 1 || Math.abs(x) > 16 || pz + z > 15)
						continue;
					Direction olhando = Math.abs(x) > z ? (x > 0 ? Direction.WEST : Direction.EAST) : Direction.NORTH;
					q.s(x, 1, pz + z, escada(Blocks.QUARTZ_STAIRS, olhando.getOpposite()));
				}
		// Entrada, postes e canteiros.
		for (int s : new int[]{-1, 1}) {
			q.s(s * 3, 1, 16, PILAR);
			q.s(s * 3, 2, 16, PILAR);
			q.s(s * 3, 3, 16, LUZ);
			poste(l, q.p(s * 15, 1, -15), 4);
			poste(l, q.p(s * 15, 1, 12), 4);
			for (int z = 10; z <= 15; z++)
				for (int x = 5; x <= 12; x++)
					q.planta(s * x, 1, z, florDeCor(((x + z) / 2) % 2 == 0 ? LILAS : ROSA, x));
		}
		q.placa(-3, 2, 17, Direction.SOUTH, ChatFormatting.DARK_PURPLE, "Campo da", "Música", "(Nosso Lar,", "cap. 45)");
		q.placa(3, 2, 17, Direction.SOUTH, ChatFormatting.DARK_PURPLE, "A boa música", "eleva o", "pensamento", "de todos");
		for (int z = 9; z <= 16; z++)
			for (int x = -1; x <= 1; x++)
				q.s(x, 0, z, CALCITA);
		l.finalizar();
	}

	// ================================================================ Torre de Comunicação, Oficinas, Reservatório

	static void torre(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		BlockState amarelo = Blocks.YELLOW_STAINED_GLASS.defaultBlockState();
		q.disco(0, 0, 0, 6, QUARTZO_LISO);
		q.tamborJanelas(0, 1, 6, 0, 6, TIJOLO_QUARTZO, amarelo, 8, 2, 4);
		q.anel(0, 6, 0, 6, Blocks.YELLOW_TERRACOTTA.defaultBlockState());
		q.disco(0, 7, 0, 6, QUARTZO_LISO);
		for (int x = -1; x <= 1; x++)
			for (int y = 1; y <= 3; y++)
				q.s(x, y, 6, AR);
		q.placa(0, 4, 7, Direction.SOUTH, ChatFormatting.GOLD, "Torre de", "Comunicação", "(adaptação", "do jogo)");
		// Fuste, mirador envidraçado e antena.
		q.tamborJanelas(0, 8, 38, 0, 3, TIJOLO_QUARTZO, amarelo, 4, 10, 36);
		for (int y = 14; y <= 38; y += 8)
			q.anel(0, y, 0, 3, LANTERNA_MAR);
		q.disco(0, 30, 0, 6, QUARTZO_LISO);
		q.anel(0, 30, 0, 6, PRISMARINE);
		q.tambor(0, 31, 33, 0, 6, VIDRO);
		q.disco(0, 34, 0, 6, COBRE_CORTADO);
		q.tamborJanelas(0, 31, 38, 0, 3, TIJOLO_QUARTZO, amarelo, 4, 32, 36);
		q.disco(0, 39, 0, 4, QUARTZO_LISO);
		q.cone(0, 40, 0, 3.2, 6, COBRE);
		q.s(0, 46, 0, OURO);
		for (int y = 47; y <= 51; y++)
			q.s(0, y, 0, Blocks.LIGHTNING_ROD.defaultBlockState());
		for (int[] c : new int[][]{{-4, 0}, {4, 0}, {0, -4}, {0, 4}})
			q.s(c[0], 40, c[1], Blocks.END_ROD.defaultBlockState());
		// Sala da base: mesas de mensagens.
		for (int s : new int[]{-1, 1}) {
			q.atril(s * 3, 1, -3, Direction.SOUTH);
			q.s(s * 4, 1, 1, LAJE_ALTA);
		}
		q.s(0, 1, 0, LUZ);
		q.placa(0, 3, -5, Direction.SOUTH, ChatFormatting.GOLD, "Daqui partem", "avisos para", "toda a colônia", "");
		l.finalizar();
	}

	static void oficinas(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		Estilo est = new Estilo(CALCITA, DIORITO, COBRE_CORTADO, VIDRO_BRANCO, QUARTZO_LISO, ChatFormatting.GOLD);
		piso(q, -13, -9, 13, 9, 0, QUARTZO_LISO, DIORITO);
		corpo(q, -13, -9, 13, 9, 1, 6, est, true);
		portico(q, 9, 1, 2, 4, est, "Oficinas e", "Distribuição", "serviço e", "manutenção");
		BlockState[] bancadas = {Blocks.CRAFTING_TABLE.defaultBlockState(), Blocks.LOOM.defaultBlockState(), Blocks.SMITHING_TABLE.defaultBlockState(), Blocks.STONECUTTER.defaultBlockState(),
				Blocks.FLETCHING_TABLE.defaultBlockState(), Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), Blocks.COMPOSTER.defaultBlockState()};
		for (int i = 0; i < 7; i++) {
			int x = -9 + i * 3;
			q.s(x, 1, -8, bancadas[i]);
			if (i % 2 == 0)
				q.s(x + 1, 1, -8, LAJE_ALTA);
		}
		for (int s : new int[]{-1, 1}) {
			for (int z = -5; z <= 5; z += 5) {
				q.s(s * 12, 1, z, TABUA);
				q.s(s * 12, 2, z, Blocks.HAY_BLOCK.defaultBlockState());
				q.s(s * 12, 1, z + 1, Blocks.WHITE_WOOL.defaultBlockState());
			}
			q.banco(s > 0 ? 3 : -6, 1, 2, Direction.EAST, 4, Direction.NORTH);
		}
		q.s(0, 1, -2, LAJE_ALTA);
		q.s(1, 1, -2, LAJE_ALTA);
		q.s(-1, 1, -2, LAJE_ALTA);
		q.placa(-4, 3, -8, Direction.SOUTH, est.cor(), "O trabalho útil", "é contado em", "bônus-hora", "(Nosso Lar, 22)");
		q.placa(4, 3, -8, Direction.SOUTH, est.cor(), "Aqui se repara", "e se distribui", "o que a cidade", "precisa");
		q.placa(-4, 3, 8, Direction.NORTH, est.cor(), "Toda ocupação", "útil é trabalho", "(LE, q. 675)", "");
		l.finalizar();
	}

	static void reservatorio(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		q.disco(0, 0, 0, 9, QUARTZO_LISO);
		q.tamborJanelas(0, 1, 6, 0, 9, TIJOLO_QUARTZO, VIDRO, 12, 2, 5);
		q.anel(0, 6, 0, 9, PRISMARINE);
		q.anel(0, 7, 0, 10, QUARTZO_LISO);
		q.cupula(0, 7, 0, 9, COBRE, VIDRO);
		q.s(0, 17, 0, OURO);
		for (int x = -1; x <= 1; x++)
			for (int y = 1; y <= 3; y++)
				q.s(x, y, 9, AR);
		q.placa(0, 4, 10, Direction.SOUTH, ChatFormatting.DARK_AQUA, "Reservatório", "do Rio Azul", "(União Divina)", "");
		for (int x = -5; x <= 5; x++)
			for (int z = -5; z <= 5; z++)
				if (Quadro.dentro(x, z, 5)) {
					boolean borda = Quadro.contorno(x, z, 5);
					q.s(x, -1, z, PRISMARINE);
					q.s(x, -2, z, PRISMARINE);
					q.s(x, 0, z, borda ? CINZELADO : AGUA);
					if (!borda)
						q.s(x, -1, z, Math.abs(x) + Math.abs(z) == 0 ? LANTERNA_MAR : AGUA);
				}
		for (int s : new int[]{-1, 1}) {
			q.banco(s * 7, 1, -1, Direction.SOUTH, 3, s > 0 ? Direction.WEST : Direction.EAST);
			q.s(s * 5, 1, 6, LUZ);
		}
		q.placa(0, 3, -8, Direction.SOUTH, ChatFormatting.DARK_AQUA, "Aqui a água é", "alimento e", "remédio", "(Nosso Lar, 10)");
		q.placa(-4, 3, -7, Direction.SOUTH, ChatFormatting.DARK_AQUA, "O Ministério da", "União Divina", "magnetiza as", "águas do rio");
		l.finalizar();
	}

	// ================================================================ Jardins de Cura

	/** Jardim desenhado (55 × 43): sebe florida, fonte central, anéis de flores por cor, aleias e bancos. */
	static void jardins(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		RandomSource r = RandomSource.create(1944L * 7 + 3);
		int hw = q.hw, hd = q.hd;
		int[] cores = {BRANCO, AZUL, BRANCO, ROSA, BRANCO, LILAS, AMARELO, BRANCO};
		for (int x = -hw; x <= hw; x++)
			for (int z = -hd; z <= hd; z++) {
				boolean beira = Math.abs(x) == hw || Math.abs(z) == hd;
				double d = Math.sqrt(x * x + z * z);
				boolean aleia = Math.abs(x) <= 1 || Math.abs(z) <= 1 || (d > 10.5 && d <= 12.5) || Math.abs(Math.abs(x) - Math.abs(z)) <= 0 && d > 12.5 && d < 24;
				if (beira) {
					if (Math.abs(x) <= 1 || Math.abs(z) <= 1)
						q.s(x, 0, z, CALCITA);
					else
						q.s(x, 1, z, (x + z) % 3 == 0 ? FOLHAS_FLOR : FOLHAS);
					continue;
				}
				if (Math.abs(Math.abs(x) - 19) <= 2 && Math.abs(Math.abs(z) - 14) <= 2)
					continue; // recantos de repouso (feitos adiante)
				if (d <= 5.4)
					q.s(x, 0, z, ((x + z) & 1) == 0 ? QUARTZO_LISO : CALCITA);
				else if (aleia)
					q.s(x, 0, z, (Math.abs(x) == 1 && Math.abs(z) > 1) || (Math.abs(z) == 1 && Math.abs(x) > 1) ? DIORITO : CALCITA);
				else if (d <= 10.5) {
					// anéis concêntricos junto à fonte
					q.planta(x, 1, z, florDeCor(cores[(int) Math.round(d) % cores.length], x * 5 + z));
				} else {
					// quatro quadrantes: faixas diagonais de cor alternadas com relva e pétalas
					int faixa = Math.floorMod(Math.abs(x) + Math.abs(z), 6);
					int quadrante = (x > 0 ? 1 : 0) + (z > 0 ? 2 : 0);
					if (faixa < 2)
						q.planta(x, 1, z, florDeCor(cores[(quadrante * 2 + (Math.abs(x) + Math.abs(z)) / 6) % cores.length], x + z * 3));
					else if (faixa == 3 && r.nextInt(3) != 0)
						q.planta(x, 1, z, petalas(r));
					else if (faixa == 4 && r.nextInt(9) == 0)
						q.planta(x, 1, z, florAlta(r));
				}
			}
		fonte(l, q.p(0, 0, 0), 3, 4);
		for (int a = 45; a < 360; a += 90) {
			int[] c = LayoutColonia.polar(a, 8.5);
			q.s(c[0], 0, c[1], CINZELADO);
			poste(l, q.p(c[0], 1, c[1]), 3);
		}
		// Recantos de repouso nos quatro quadrantes: azaleia, banco e luz.
		for (int sx : new int[]{-1, 1})
			for (int sz : new int[]{-1, 1}) {
				int cx = sx * 19, cz = sz * 14;
				for (int x = -2; x <= 2; x++)
					for (int z = -2; z <= 2; z++)
						q.s(cx + x, 0, cz + z, Math.abs(x) == 2 || Math.abs(z) == 2 ? CALCITA : GRAMA);
				arvoreAlameda(l, q.p(cx, 1, cz), sx * sz > 0 ? 3 : 2);
				q.banco(cx - 1, 1, cz + sz * -2, Direction.EAST, 3, sz > 0 ? Direction.NORTH : Direction.SOUTH);
			}
		// Portal da entrada (frente) e placas.
		for (int s : new int[]{-1, 1}) {
			for (int y = 1; y <= 4; y++)
				q.s(s * 2, y, hd, PILAR);
			q.s(s * 2, 5, hd, LUZ);
		}
		for (int x = -2; x <= 2; x++)
			q.s(x, 5, hd, Math.abs(x) == 2 ? LUZ : PRISMARINE);
		q.placa(0, 5, hd + 1, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Jardins", "de Cura", "", "");
		q.placa(-2, 3, hd + 1, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Caminhe,", "respire,", "agradeça.", "");
		q.placa(2, 3, hd + 1, Direction.SOUTH, ChatFormatting.DARK_GREEN, "As flores são", "de todos:", "olhe, não", "colha");
		l.finalizar();
	}

	// ================================================================ Postos de Orientação (portões)

	static void posto(Lote l, Edificio e) {
		Quadro q = new Quadro(l, e);
		String portao = "Portão " + LayoutColonia.PONTOS_CARDEAIS[e.variante()];
		for (int x = -3; x <= 3; x++)
			for (int z = -3; z <= 3; z++) {
				boolean canto = Math.abs(x) == 3 && Math.abs(z) == 3;
				q.s(x, 0, z, Math.abs(x) == 3 || Math.abs(z) == 3 ? CINZELADO : QUARTZO_LISO);
				if (canto)
					for (int y = 1; y <= 3; y++)
						q.s(x, y, z, PILAR);
				q.s(x, 4, z, canto ? LUZ : Math.abs(x) == 3 || Math.abs(z) == 3 ? PRISMARINE : COBRE_CORTADO);
			}
		for (int x = -2; x <= 2; x++)
			q.s(x, 1, -2, x == 0 ? AR : LAJE_ALTA);
		q.atril(0, 1, -2, Direction.SOUTH);
		q.placa(-3, 2, 4, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Posto de", "Orientação", portao, "");
		q.placa(3, 2, 4, Direction.SOUTH, ChatFormatting.DARK_BLUE, "Além dos muros", "começa a região", "de transição", "para o Umbral");
		q.placa(-3, 3, 4, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Sair não é", "proibido, mas", "peça companhia", "a um mensageiro");
		q.placa(3, 3, 4, Direction.SOUTH, ChatFormatting.DARK_GREEN, "Perdeu o rumo?", "Peça ajuda:", "tecla H", "");
		l.finalizar();
	}
}
