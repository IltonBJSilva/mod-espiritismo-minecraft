package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.core.Direction;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita.Telhado;

import static net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade.BIT_MORADOR;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade.BIT_PAVIMENTO;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade.BIT_RUA_FUNDO;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade.BIT_RUA_LESTE;
import static net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade.BIT_SUB;

/**
 * Plantas dos lotes das cidades procedurais. Convenções de {@link Plantas}: x = largura, z = profundidade, a frente
 * (rua) fica em z = 0 e "SOUTH" aponta para a frente. Cada lote tem rua nas bordas x = 0..2 e z = 0..2 (e, nos lotes
 * da borda da cidade, também do lado oposto). Área útil de um lote de 16: x e z de 3 a 12 (13 a 15 é quintal ou rua).
 * <p>
 * Nem todo morador é espírita: a cidade é uma sociedade diversa (§14.4). Só o centro espírita tem trabalhadores
 * espíritas; os demais são aldeões com profissões, alguns com papéis (professora, agente de saúde, voluntária...).
 */
public final class PlantasCidade {
	private static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;
	private static final Block[] CAMAS = {Blocks.RED_BED, Blocks.BLUE_BED, Blocks.GREEN_BED, Blocks.YELLOW_BED, Blocks.WHITE_BED, Blocks.LIGHT_BLUE_BED, Blocks.ORANGE_BED,
			Blocks.BROWN_BED};
	private static final Block[] LAS = {Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.LIME_WOOL, Blocks.ORANGE_WOOL, Blocks.WHITE_WOOL};

	private PlantasCidade() {
	}

	public static void construir(PecaEspirita p) {
		switch (p.modelo()) {
			case CASA_TERREA -> casaTerrea(p);
			case CASA_SOBRADO -> casaSobrado(p);
			case CASA_VARANDA -> casaVaranda(p);
			case HORTA -> horta(p);
			case PRACINHA -> pracinha(p);
			case PRACA -> praca(p);
			case CENTRO_BAIRRO -> centroBairro(p);
			case CENTRO_CIDADE -> centroCidade(p);
			case ESCOLINHA -> escolinha(p);
			case ESCOLA -> escola(p);
			case POSTO_SAUDE -> postoSaude(p);
			case HOSPITAL -> hospital(p);
			case MERCADO -> mercado(p);
			case BIBLIOTECA -> biblioteca(p);
			case HOSPEDARIA -> hospedaria(p);
			case OFICINA -> oficina(p);
			case CENTRO_COMUNITARIO -> centroComunitario(p);
			default -> {
			}
		}
		ruas(p);
	}

	// ================================================================== utilidades

	/** Material das ruas: o mesmo para todos os lotes de uma cidade (depende da família do estilo, não da variante). */
	public static Block rua(Estilo e, boolean pavimentada) {
		return switch (e) {
			case ARENITO -> pavimentada ? Blocks.SMOOTH_SANDSTONE : Blocks.SANDSTONE;
			case TERRACOTA -> pavimentada ? Blocks.SMOOTH_RED_SANDSTONE : Blocks.COARSE_DIRT;
			case NEVE -> pavimentada ? Blocks.STONE_BRICKS : Blocks.GRAVEL;
			case MANGUE -> pavimentada ? Blocks.MUD_BRICKS : Blocks.PACKED_MUD;
			default -> pavimentada ? Blocks.STONE_BRICKS : Blocks.DIRT_PATH;
		};
	}

	private static void ruas(PecaEspirita p) {
		int w = p.modelo().largura - 1, d = p.modelo().profundidade - 1;
		BlockState r = rua(p.estilo(), p.bit(BIT_PAVIMENTO)).defaultBlockState();
		p.caixa(0, 0, 0, w, 0, 2, r);
		p.caixa(0, 0, 0, 2, 0, d, r);
		p.ar(0, 1, 0, w, 3, 2);
		p.ar(0, 1, 0, 2, 3, d);
		if (p.bit(BIT_RUA_LESTE)) {
			p.caixa(w - 2, 0, 0, w, 0, d, r);
			p.ar(w - 2, 1, 0, w, 3, d);
		}
		if (p.bit(BIT_RUA_FUNDO)) {
			p.caixa(0, 0, d - 2, w, 0, d, r);
			p.ar(0, 1, d - 2, w, 3, d);
		}
		if (p.bit(BIT_PAVIMENTO)) // meio-fio
			for (int x = 3; x <= w - (p.bit(BIT_RUA_LESTE) ? 3 : 0); x++)
				p.b(x, 0, 2, Blocks.POLISHED_ANDESITE);
		Plantas.poste(p, 3, 3);
	}

	private static int sub(PecaEspirita p) {
		return p.variante() >>> BIT_SUB & 15;
	}

	private static boolean morador(PecaEspirita p) {
		return p.bit(BIT_MORADOR);
	}

	/** Nome da cidade sem o prefixo, cabendo numa linha de placa. */
	private static String nomeCurto(PecaEspirita p) {
		String n = p.rotulo().replace("Povoado de ", "");
		return n.length() > 15 ? n.substring(0, 15) : n;
	}

	private static Block cama(PecaEspirita p, int k) {
		return CAMAS[(sub(p) + k) % CAMAS.length];
	}

	/** Quintal (só quando o lote não tem rua desse lado): árvore ou flores. */
	private static void quintal(PecaEspirita p) {
		if (!Plantas.temGrama(p.estilo()))
			return;
		if (!p.bit(BIT_RUA_LESTE) && !p.bit(BIT_RUA_FUNDO) && sub(p) % 3 == 0)
			Plantas.arvore(p, 14, 14, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
		else if (!p.bit(BIT_RUA_FUNDO))
			Plantas.canteiro(p, 4, 14, 11, 14);
	}

	private static void interiorBasico(PecaEspirita p, int x0, int z0) {
		Estilo e = p.estilo();
		p.b(x0, 1, z0, PecaEspirita.virado(Blocks.FURNACE, E));
		p.b(x0, 1, z0 + 1, Blocks.CRAFTING_TABLE);
		p.b(x0, 1, z0 + 2, Blocks.BARREL);
		p.b(x0 + 3, 1, z0 + 1, PecaEspirita.lajeCima(e.laje));
		p.b(x0 + 3, 1, z0, PecaEspirita.escada(e.banco, N));
		p.b(x0 + 3, 1, z0 + 2, PecaEspirita.escada(e.banco, S));
	}

	// ================================================================== casas

	private static void casaTerrea(PecaEspirita p) {
		p.edificio(4, 5, 11, 11, 4, Telhado.DUAS_AGUAS_X);
		p.porta(7, 5, S);
		Plantas.caminho(p, 7, 3, 7, 4);
		Plantas.canteiro(p, 4, 4, 6, 4);
		Plantas.canteiro(p, 8, 4, 11, 4);
		p.cama(5, 1, 9, cama(p, 0), N);
		if (sub(p) % 2 == 0)
			p.cama(6, 1, 9, cama(p, 1), N);
		interiorBasico(p, 10 - 3, 6);
		p.b(10, 1, 10, Blocks.CHEST.defaultBlockState().trySetValue(BlockStateProperties.HORIZONTAL_FACING, W));
		p.vaso(5, 1, 6);
		p.lanterna(8, 4, 8, true);
		quintal(p);
		if (morador(p))
			p.morador("cidade:morador", null, null, 8, 1, 7, false);
	}

	private static void casaSobrado(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(4, 5, 11, 11, 8, Telhado.DUAS_AGUAS_Z);
		p.caixa(5, 4, 6, 10, 4, 10, e.piso);
		for (int x : new int[]{6, 9}) {
			p.b(x, 6, 5, PecaEspirita.conectado(e.vidro, true));
			p.b(x, 6, 11, PecaEspirita.conectado(e.vidro, true));
		}
		p.porta(7, 5, S);
		Plantas.caminho(p, 7, 3, 7, 4);
		Plantas.canteiro(p, 4, 4, 6, 4);
		// Escada de mão para o andar de cima, presa à parede do fundo.
		for (int y = 1; y <= 4; y++)
			p.b(10, y, 10, PecaEspirita.virado(Blocks.LADDER, S));
		p.b(10, 5, 10, Blocks.AIR);
		interiorBasico(p, 5, 6);
		p.lanterna(7, 3, 8, true);
		p.cama(5, 5, 8, cama(p, 0), N);
		p.cama(7, 5, 8, cama(p, 2), N);
		p.b(9, 5, 6, Blocks.BARREL);
		p.vaso(5, 5, 6);
		p.lanterna(7, 8, 7, true);
		quintal(p);
		if (morador(p))
			p.morador("cidade:morador", null, null, 7, 1, 8, false);
	}

	private static void casaVaranda(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(4, 7, 11, 12, 4, Telhado.PLANO);
		p.caixa(4, 0, 4, 11, 0, 6, e.piso);
		for (int y = 1; y <= 4; y++) {
			p.b(4, y, 4, e.cerca);
			p.b(11, y, 4, e.cerca);
		}
		p.caixa(4, 5, 4, 11, 5, 6, e.telhadoBloco);
		p.cercaX(5, 6, 1, 4);
		p.cercaX(9, 10, 1, 4);
		p.b(5, 1, 6, PecaEspirita.escada(e.banco, N));
		p.b(6, 1, 6, PecaEspirita.escada(e.banco, N));
		p.vaso(10, 1, 6);
		p.lanterna(7, 4, 5, true);
		p.porta(7, 7, S);
		p.b(7, 0, 3, e.caminho);
		p.cama(5, 1, 10, cama(p, 0), N);
		p.cama(10, 1, 10, cama(p, 3), N);
		p.b(7, 1, 11, Blocks.CRAFTING_TABLE);
		p.b(8, 1, 11, Blocks.BARREL);
		p.b(5, 1, 8, PecaEspirita.virado(Blocks.SMOKER, E));
		p.lanterna(7, 4, 9, true);
		quintal(p);
		if (morador(p))
			p.morador("cidade:morador", null, null, 8, 1, 9, false);
	}

	private static void horta(PecaEspirita p) {
		Estilo e = p.estilo();
		p.cercaX(3, 12, 1, 3);
		p.cercaX(3, 12, 1, 12);
		p.cercaZ(3, 1, 4, 11);
		p.cercaZ(12, 1, 4, 11);
		p.b(7, 1, 3, PecaEspirita.virado(Blocks.OAK_FENCE_GATE, S));
		BlockState terra = Blocks.FARMLAND.defaultBlockState().trySetValue(BlockStateProperties.MOISTURE, 7);
		Block[] culturas = {Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.BEETROOTS};
		for (int z = 5; z <= 11; z++) {
			if (z == 8) {
				p.caixa(5, -1, z, 11, -1, z, Blocks.DIRT);
				p.caixa(5, 0, z, 11, 0, z, Blocks.WATER);
				continue;
			}
			Block c = culturas[(z + sub(p)) % culturas.length];
			for (int x = 5; x <= 11; x++) {
				p.b(x, 0, z, terra);
				BlockState planta = c.defaultBlockState();
				planta = planta.hasProperty(BlockStateProperties.AGE_7) ? planta.setValue(BlockStateProperties.AGE_7, 2 + p.aleatorio().nextInt(6))
						: planta.trySetValue(BlockStateProperties.AGE_3, 1 + p.aleatorio().nextInt(3));
				p.b(x, 1, z, planta);
			}
		}
		p.b(4, 1, 5, Blocks.COMPOSTER);
		p.b(4, 1, 6, Blocks.BARREL);
		p.b(4, 1, 11, Blocks.HAY_BLOCK);
		p.b(4, 0, 8, e.caminho);
		if (morador(p))
			p.morador("cidade:agricultor", VillagerProfession.FARMER, null, 4, 1, 8, false);
	}

	// ================================================================== praças

	private static void pracinha(PecaEspirita p) {
		Plantas.fonte(p, 6, 6, 9, 9);
		boolean grama = Plantas.temGrama(p.estilo());
		if (grama) {
			Plantas.arvore(p, 11, 4, Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES);
			Plantas.arvore(p, 4, 11, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
			Plantas.canteiro(p, 9, 11, 12, 12);
			Plantas.canteiro(p, 4, 4, 6, 5);
		}
		Plantas.cadeiras(p, 6, 9, 1, 11, N);
		Plantas.cadeiras(p, 6, 9, 1, 4, S);
		Plantas.poste(p, 12, 12);
		if (morador(p) && sub(p) % 2 == 0)
			p.morador("cidade:morador", null, null, 5, 1, 8, false);
	}

	private static void praca(PecaEspirita p) {
		Estilo e = p.estilo();
		Block rua = rua(e, p.bit(BIT_PAVIMENTO));
		Plantas.caminho(p, 3, 15, 28, 16);
		Plantas.caminho(p, 15, 3, 16, 28);
		p.caixa(3, 0, 15, 28, 0, 16, rua);
		p.caixa(15, 0, 3, 16, 0, 28, rua);
		p.caixa(10, 0, 10, 21, 0, 21, rua);
		Plantas.fonte(p, 13, 13, 18, 18);
		boolean grama = Plantas.temGrama(e);
		int[][] cantos = {{7, 7}, {24, 7}, {7, 24}, {24, 24}};
		for (int[] c : cantos) {
			if (grama) {
				Plantas.arvore(p, c[0], c[1], c[0] < 15 ? Blocks.OAK_LOG : Blocks.BIRCH_LOG, c[0] < 15 ? Blocks.OAK_LEAVES : Blocks.BIRCH_LEAVES);
				Plantas.canteiro(p, c[0] - 3, c[1] + 3, c[0] - 1, c[1] + 4);
			}
		}
		Plantas.cadeiras(p, 12, 13, 1, 11, S);
		Plantas.cadeiras(p, 18, 19, 1, 11, S);
		Plantas.cadeiras(p, 12, 13, 1, 20, N);
		Plantas.cadeiras(p, 18, 19, 1, 20, N);
		for (int[] c : new int[][]{{10, 10}, {21, 10}, {10, 21}, {21, 21}})
			Plantas.poste(p, c[0], c[1]);
		// Sino: ponto de encontro dos moradores (aldeões).
		p.b(17, 0, 11, e.fundacao);
		p.b(17, 1, 11, Blocks.BELL);
		// Coreto simples.
		for (int[] c : new int[][]{{4, 19}, {8, 19}, {4, 23}, {8, 23}})
			p.caixa(c[0], 1, c[1], c[0], 3, c[1], e.cerca);
		p.caixa(4, 0, 19, 8, 0, 23, e.piso);
		p.caixa(3, 4, 18, 9, 4, 24, e.laje);
		String nome = nomeCurto(p);
		p.placa(14, 1, 12, S, false, "Praça de", nome, "Lugar de", "convivência");
		p.placa(17, 1, 20, N, false, "Agenda da", "comunidade:", "feira, aulas", "e estudos");
		if (morador(p)) {
			p.morador("cidade:morador", null, null, 12, 1, 14, false);
			if (sub(p) % 2 == 0)
				p.morador("cidade:morador", null, null, 20, 1, 18, false);
		}
	}

	// ================================================================== centros espíritas

	private static void centroBairro(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(3, 5, 12, 12, 4, Telhado.DUAS_AGUAS_Z);
		p.porta(7, 5, S);
		Plantas.caminho(p, 7, 3, 7, 4);
		Plantas.canteiro(p, 4, 4, 6, 4);
		p.caixa(7, 1, 6, 7, 1, 9, e.tapete);
		p.fileiraBancos(4, 6, 1, 7);
		p.fileiraBancos(8, 11, 1, 7);
		p.fileiraBancos(4, 6, 1, 9);
		p.fileiraBancos(8, 11, 1, 9);
		p.b(6, 1, 10, PecaEspirita.lajeCima(e.laje));
		p.b(8, 1, 10, PecaEspirita.lajeCima(e.laje));
		p.livroNaMesa(7, 1, 10, S);
		p.b(7, 1, 11, PecaEspirita.escada(e.banco, N));
		p.jarraAgua(11, 1, 11);
		Plantas.estante(p, 4, 1, 11, 4, 2, 11);
		p.vaso(11, 1, 6);
		p.lanterna(5, 4, 8, true);
		p.lanterna(10, 4, 8, true);
		p.placa(9, 1, 4, S, false, "Centro Espírita", "Estudo e passe", "gratuitos.", "Todos bem-vindos");
		p.npc("dirigente", 9, 1, 11, 4);
		if (morador(p))
			p.morador("cidade:visitante", null, "Visitante", 5, 1, 8, false);
	}

	private static void centroCidade(PecaEspirita p) {
		p.deslocar(3, 3);
		Plantas.centroMedio(p);
		p.deslocar(0, 0);
		p.placa(16, 1, 3, S, false, "Centro Espírita", "Palestras,", "estudo e passe", "gratuitos");
		if (morador(p))
			p.morador("cidade:visitante", null, "Visitante", 8, 1, 9, false);
	}

	// ================================================================== educação, saúde, cultura

	private static void salaDeAula(PecaEspirita p, int x0, int x1, int zLousa) {
		Estilo e = p.estilo();
		p.caixa(x0 + 1, 2, zLousa, x1 - 1, 3, zLousa, Blocks.GREEN_TERRACOTTA);
		for (int z = zLousa - 5; z <= zLousa - 3; z += 2)
			for (int x = x0 + 1; x <= x1 - 1; x++)
				if (x != (x0 + x1) / 2)
					p.b(x, 1, z, e.laje);
		p.livroNaMesa((x0 + x1) / 2, 1, zLousa - 1, S);
		p.lanterna((x0 + x1) / 2, 4, zLousa - 3, true);
	}

	private static void escolinha(PecaEspirita p) {
		p.edificio(3, 5, 12, 12, 4, Telhado.PLANO);
		p.porta(7, 5, S);
		Plantas.caminho(p, 7, 3, 7, 4);
		salaDeAula(p, 3, 12, 11);
		p.vaso(4, 1, 6);
		p.placa(9, 1, 4, S, false, "Escola", "Aprender e", "conviver", nomeCurto(p));
		if (morador(p))
			p.morador("cidade:professora", VillagerProfession.LIBRARIAN, "Professora", 6, 1, 9, false);
		if (Plantas.temGrama(p.estilo()))
			Plantas.canteiro(p, 4, 4, 6, 4);
	}

	private static void escola(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(3, 5, 28, 12, 4, Telhado.PLANO);
		p.paredeInterna(15, 6, 15, 11, 4);
		p.porta(9, 5, S);
		p.porta(22, 5, S);
		Plantas.caminho(p, 9, 3, 9, 4);
		Plantas.caminho(p, 22, 3, 22, 4);
		salaDeAula(p, 3, 15, 11);
		salaDeAula(p, 15, 28, 11);
		p.vaso(4, 1, 6);
		p.vaso(27, 1, 6);
		Plantas.estante(p, 16, 1, 6, 16, 2, 6);
		p.placa(15, 1, 4, S, false, "Escola", nomeCurto(p), "Educação para", "todos");
		// Pátio dos fundos.
		if (!p.bit(BIT_RUA_FUNDO)) {
			p.cercaX(4, 27, 1, 15);
			Plantas.cadeiras(p, 6, 9, 1, 14, N);
		}
		if (morador(p)) {
			p.morador("cidade:professora", VillagerProfession.LIBRARIAN, "Professora", 6, 1, 9, false);
			p.morador("cidade:professora", VillagerProfession.LIBRARIAN, "Professor", 20, 1, 9, false);
		}
		p.npc("evangelizadora", 25, 1, 8, 3);
		p.b(27, 1, 11, e.banco);
	}

	private static void postoSaude(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(3, 5, 12, 12, 4, Telhado.PLANO);
		p.porta(7, 5, S);
		Plantas.caminho(p, 7, 3, 7, 4);
		p.caixa(4, 1, 6, 11, 1, 11, Blocks.WHITE_CARPET);
		Plantas.mesa(p, 4, 5, 8);
		p.b(4, 1, 7, PecaEspirita.escada(e.banco, S));
		Plantas.cadeiras(p, 8, 11, 1, 6, S); // espera
		p.cama(9, 1, 9, Blocks.WHITE_BED, N);
		p.cama(11, 1, 9, Blocks.WHITE_BED, N);
		p.b(4, 1, 11, Plantas.caldeiraoCheio());
		p.b(5, 1, 11, Blocks.BARREL);
		p.b(6, 1, 11, Blocks.BARREL);
		p.lanterna(7, 4, 8, true);
		p.placa(9, 1, 4, S, false, "Posto de Saúde", "Cuidar da", "saúde é cuidar", "da vida");
		if (morador(p))
			p.morador("cidade:agente_saude", VillagerProfession.NITWIT, "Agente de saúde", 6, 1, 9, false);
	}

	private static void hospital(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(3, 5, 28, 12, 5, Telhado.PLANO);
		p.paredeInterna(11, 6, 11, 11, 5);
		p.abrirPorta(11, 8, E);
		p.porta(7, 5, S);
		p.porta(8, 5, S);
		Plantas.caminho(p, 7, 3, 8, 4);
		// Recepção.
		Plantas.mesa(p, 4, 6, 9);
		p.b(5, 1, 10, PecaEspirita.escada(e.banco, N));
		Plantas.cadeiras(p, 4, 6, 1, 6, S);
		p.vaso(10, 1, 6);
		// Enfermaria.
		p.caixa(12, 1, 6, 27, 1, 11, Blocks.WHITE_CARPET);
		for (int x = 13; x <= 27; x += 2)
			p.cama(x, 1, 10, Blocks.WHITE_BED, N);
		p.b(27, 1, 6, Plantas.caldeiraoCheio());
		p.b(26, 1, 6, Blocks.BARREL);
		for (int x = 14; x <= 26; x += 6)
			p.lanterna(x, 5, 8, true);
		p.lanterna(7, 5, 8, true);
		p.placa(10, 1, 4, S, false, "Hospital", nomeCurto(p), "Atendimento", "à comunidade");
		if (morador(p)) {
			p.morador("cidade:agente_saude", VillagerProfession.NITWIT, "Enfermeira", 18, 1, 7, false);
			p.morador("cidade:agente_saude", VillagerProfession.NITWIT, "Médico", 6, 1, 8, false);
		}
	}

	private static void biblioteca(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(3, 5, 12, 12, 5, Telhado.PLANO);
		p.porta(7, 5, S);
		Plantas.caminho(p, 7, 3, 7, 4);
		Plantas.estante(p, 4, 1, 11, 11, 3, 11);
		Plantas.estante(p, 4, 1, 7, 4, 3, 10);
		Plantas.estante(p, 11, 1, 7, 11, 3, 10);
		Plantas.mesa(p, 6, 9, 8);
		Plantas.cadeiras(p, 6, 9, 1, 9, N);
		p.atrilComLivro(8, 1, 6, S, PecaEspirita.livroEscrito("Guia do leitor", "Biblioteca da cidade",
				"Esta biblioteca guarda livros de todas as áreas: ciências, história, literatura e filosofia. Ler é um direito de todos.",
				"Entre os livros há as obras básicas do Espiritismo, codificadas por Allan Kardec: O Livro dos Espíritos (1857), O Livro dos Médiuns (1861), O Evangelho segundo o Espiritismo (1864), O Céu e o Inferno (1865) e A Gênese (1868).",
				"Cada pessoa é livre para escolher suas crenças. Respeitar quem pensa diferente também é aprender."));
		p.lanterna(7, 5, 9, true);
		p.placa(9, 1, 4, S, false, "Biblioteca", "Livros para", "todos", "");
		if (morador(p))
			p.morador("cidade:bibliotecaria", VillagerProfession.LIBRARIAN, "Bibliotecária", 9, 1, 10, false);
	}

	// ================================================================== comércio e trabalho

	private static void mercado(PecaEspirita p) {
		Estilo e = p.estilo();
		Block[] produtos = {Blocks.MELON, Blocks.PUMPKIN, Blocks.HAY_BLOCK, Blocks.BARREL};
		for (int k = 0; k < 3; k++) {
			int x0 = 3 + k * 3 + (k > 0 ? k : 0);
			int x1 = x0 + 2;
			Block la = LAS[(sub(p) + k) % LAS.length];
			for (int[] c : new int[][]{{x0, 6}, {x1, 6}, {x0, 9}, {x1, 9}})
				p.caixa(c[0], 1, c[1], c[0], 2, c[1], e.cerca);
			p.caixa(x0, 3, 6, x1, 3, 9, la);
			for (int x = x0; x <= x1; x++)
				p.b(x, 1, 6, PecaEspirita.lajeCima(e.laje));
			p.b(x0 + 1, 1, 8, produtos[(sub(p) + k) % produtos.length]);
			p.b(x0 + 1, 1, 9, Blocks.BARREL);
		}
		p.b(12, 1, 11, PecaEspirita.virado(Blocks.SMOKER, W));
		p.b(11, 1, 11, Blocks.COMPOSTER);
		p.b(4, 1, 11, Blocks.CHEST.defaultBlockState().trySetValue(BlockStateProperties.HORIZONTAL_FACING, S));
		Plantas.poste(p, 12, 5);
		p.placa(7, 1, 4, S, false, "Mercado", "Feira de", nomeCurto(p), "");
		if (morador(p)) {
			p.morador("cidade:comerciante", VillagerProfession.FARMER, "Feirante", 4, 1, 7, false);
			if (sub(p) % 2 == 0)
				p.morador("cidade:comerciante", VillagerProfession.BUTCHER, "Comerciante", 9, 1, 8, false);
		}
	}

	private static void hospedaria(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(3, 5, 12, 12, 8, Telhado.DUAS_AGUAS_X);
		p.caixa(4, 4, 6, 11, 4, 11, e.piso);
		p.porta(7, 5, S);
		Plantas.caminho(p, 7, 3, 7, 4);
		for (int y = 1; y <= 4; y++)
			p.b(11, y, 11, PecaEspirita.virado(Blocks.LADDER, S));
		p.b(11, 4, 11, PecaEspirita.virado(Blocks.LADDER, S));
		p.b(11, 5, 11, Blocks.AIR);
		Plantas.mesa(p, 4, 6, 8);
		p.b(5, 1, 9, PecaEspirita.escada(e.banco, N));
		p.b(4, 1, 11, Blocks.BARREL);
		Plantas.mesa(p, 8, 9, 9);
		Plantas.cadeiras(p, 8, 9, 1, 10, N);
		p.lanterna(7, 3, 8, true);
		for (int x = 4; x <= 9; x += 2)
			p.cama(x, 5, 9, cama(p, x), N);
		p.lanterna(7, 8, 9, true);
		for (int x : new int[]{5, 9}) {
			p.b(x, 6, 5, PecaEspirita.conectado(e.vidro, true));
			p.b(x, 6, 12, PecaEspirita.conectado(e.vidro, true));
		}
		p.placa(9, 1, 4, S, false, "Hospedaria", "Acolher bem", "o viajante", "");
		quintal(p);
		if (morador(p))
			p.morador("cidade:hospedeiro", VillagerProfession.NITWIT, "Hospedeira", 5, 1, 7, false);
	}

	private static void oficina(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(3, 5, 12, 12, 4, Telhado.DUAS_AGUAS_X);
		p.ar(5, 1, 5, 10, 3, 5); // frente aberta
		for (int y = 1; y <= 3; y++) {
			p.b(4, y, 5, e.estrutura);
			p.b(11, y, 5, e.estrutura);
		}
		p.b(4, 1, 11, Blocks.CRAFTING_TABLE);
		p.b(5, 1, 11, Blocks.SMITHING_TABLE);
		p.b(6, 1, 11, Blocks.STONECUTTER);
		p.b(8, 1, 11, Blocks.GRINDSTONE);
		p.b(10, 1, 11, Blocks.ANVIL);
		p.b(11, 1, 11, Blocks.CHEST.defaultBlockState().trySetValue(BlockStateProperties.HORIZONTAL_FACING, S));
		p.b(4, 1, 8, Blocks.BARREL);
		p.b(11, 1, 8, Blocks.LOOM);
		Plantas.mesa(p, 6, 9, 8);
		p.lanterna(7, 4, 8, true);
		p.placa(12, 1, 4, S, false, "Oficina", "O trabalho é", "lei natural", "(LE, q. 674)");
		if (morador(p))
			p.morador("cidade:artesao", sub(p) % 2 == 0 ? VillagerProfession.MASON : VillagerProfession.TOOLSMITH, "Artesão", 7, 1, 9, false);
	}

	private static void centroComunitario(PecaEspirita p) {
		Estilo e = p.estilo();
		p.edificio(3, 5, 12, 12, 4, Telhado.PLANO);
		p.porta(7, 5, S);
		Plantas.caminho(p, 7, 3, 7, 4);
		Plantas.mesa(p, 5, 10, 9);
		Plantas.cadeiras(p, 5, 10, 1, 8, S);
		Plantas.cadeiras(p, 5, 10, 1, 10, N);
		p.b(4, 1, 11, Plantas.caldeiraoCheio());
		p.b(5, 1, 11, PecaEspirita.virado(Blocks.SMOKER, S));
		p.b(11, 1, 11, Blocks.LOOM);
		p.b(11, 1, 6, Blocks.BARREL);
		p.vaso(4, 1, 6);
		p.lanterna(7, 4, 9, true);
		p.placa(9, 1, 4, S, false, "Centro", "Comunitário", "Juntos somos", "mais fortes");
		if (morador(p))
			p.morador("cidade:voluntaria", VillagerProfession.NITWIT, "Voluntária", 8, 1, 7, false);
	}
}
