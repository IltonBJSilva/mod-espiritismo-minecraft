package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Chao;

import java.util.function.BiConsumer;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Comparator;
import java.util.ArrayList;

/**
 * A lista ordenada de etapas ("peças") da construção de Nosso Lar. É determinística: depende só da origem (centro e
 * altura do chão), para que a obra possa ser retomada pelo índice depois de fechar o mundo.
 * <ol>
 * <li>fase 0 — zonas essenciais (Câmaras de Retificação, Ministério do Auxílio, Mirante): a da chegada é feita de uma
 * vez na primeira chegada; as outras abrem a fila;</li>
 * <li>fase 1 — terreno, chunk a chunk;</li>
 * <li>fase 2 — estruturas (praça, Governadoria, ministérios, muralha, portões, águas, casas, estações...);</li>
 * <li>fase 3 — paisagismo por célula (30° × faixa de raio): postes, totens, alamedas, árvores e flores.</li>
 * </ol>
 * As três fases incrementais são intercaladas por distância à chegada: cada peça entra na fila com a chave
 * "distância do seu ponto mais afastado até a chegada" (+24 para estruturas e paisagismo, o que garante que todo o
 * terreno debaixo delas já foi aplainado). Assim a cidade cresce em ondas a partir de onde o jogador desperta, em vez
 * de esperar o terreno inteiro. O paisagismo não depende da ordem das estruturas: desvia, pelo traçado, de prédios,
 * calçadas de acesso e pontos nomeados.
 */
public final class PlanoColonia {
	/**
	 * @param alcance raio (em volta de refX/refZ) que contém tudo o que a peça escreve
	 */
	public record Peca(String nome, int fase, int refX, int refZ, int alcance, boolean essencial, BiConsumer<ServerLevel, Lote> gerar) {
	}

	private final BlockPos origem;
	private final List<Peca> essenciais = new ArrayList<>();
	private final List<Peca> incrementais = new ArrayList<>();

	public PlanoColonia(BlockPos origem) {
		this.origem = origem.immutable();
		montar();
	}

	public BlockPos origem() {
		return origem;
	}

	public List<Peca> essenciais() {
		return essenciais;
	}

	/** A peça essencial da chegada (Câmaras de Retificação). */
	public Peca chegada() {
		for (Peca p : essenciais)
			if (p.nome().equals("essencial_regeneracao"))
				return p;
		throw new IllegalStateException();
	}

	/** Peça (essencial ou incremental) pelo nome, ou null. */
	public Peca peca(String nome) {
		for (Peca p : essenciais)
			if (p.nome().equals(nome))
				return p;
		for (Peca p : incrementais)
			if (p.nome().equals(nome))
				return p;
		return null;
	}

	public Lote loteDe(Peca p) {
		return p.essencial() ? loteEssencial() : loteIncremental();
	}

	public List<Peca> incrementais() {
		return incrementais;
	}

	/** Pontos nomeados absolutos (BlockPos.asLong), mais "centro" e a versão do traçado. */
	public Map<String, Long> pontos() {
		Map<String, Long> m = new LinkedHashMap<>();
		LayoutColonia.pontosRelativos().forEach((k, v) -> m.put(k, origem.offset(v).asLong()));
		m.put("colonia_versao", (long) LayoutColonia.VERSAO);
		return m;
	}

	/** Altura do chão da cidade: média do terreno natural (do gerador, sem árvores) numa grade sobre o disco. */
	public static int alturaDaCidade(ServerLevel level, int cx, int cz) {
		var fonte = level.getChunkSource();
		long soma = 0;
		int n = 0;
		int passo = LayoutColonia.R_PLANO / 4;
		for (int i = -4; i <= 4; i++)
			for (int k = -4; k <= 4; k++) {
				if (i * i + k * k > 16)
					continue;
				int x = cx + i * passo, z = cz + k * passo;
				soma += fonte.getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, fonte.randomState()) - 1;
				n++;
			}
		int g = (int) Math.round((double) soma / Math.max(1, n));
		int minimo = Math.max(level.getMinY() + 6, level.getSeaLevel() + 2);
		return Math.clamp(g, minimo, level.getMaxY() - 72);
	}

	// ================================================================ Montagem

	private void montar() {
		Edificio camaras = LayoutColonia.edificio("regeneracao");
		int chegX = camaras.cx(), chegZ = camaras.cz();

		// Fase 0: zonas essenciais
		for (Edificio e : LayoutColonia.edificios())
			if (e.essencial())
				essenciais.add(new Peca("essencial_" + e.id(), 0, e.cx(), e.cz(), e.alcance() + LayoutColonia.MARGEM_ESSENCIAL + 4, true, (level, l) -> {
					LayoutColonia.Retangulo r = LayoutColonia.apron(e);
					Pecas.terrenoRetangulo(l, r);
					construirEdificio(l, e);
					RandomSource rnd = RandomSource.create(e.id().hashCode());
					Set<Long> calcadas = calcadas();
					for (int x = r.x0(); x <= r.x1(); x++)
						for (int z = r.z0(); z <= r.z1(); z++)
							if (!e.contem(x, z, 3) && LayoutColonia.chao(x, z) == Chao.GRAMA && !calcadas.contains(chave(x, z)) && !pertoDePonto(x, z, 1) && rnd.nextInt(4) == 0)
								l.planta(l.origem().offset(x, 1, z), rnd.nextInt(4) == 0 ? Blocks.SHORT_GRASS.defaultBlockState() : Pecas.flor(rnd));
				}));

		List<Peca> todas = new ArrayList<>();
		// Fase 1: terreno por chunk
		int R = LayoutColonia.R_MARGEM;
		int c0 = Math.floorDiv(origem.getX() - R, 16), c1 = Math.floorDiv(origem.getX() + R, 16);
		int k0 = Math.floorDiv(origem.getZ() - R, 16), k1 = Math.floorDiv(origem.getZ() + R, 16);
		for (int cx = c0; cx <= c1; cx++)
			for (int cz = k0; cz <= k1; cz++) {
				int bx = cx * 16, bz = cz * 16;
				double dx = Math.max(Math.max(origem.getX() - (bx + 15), bx - origem.getX()), 0);
				double dz = Math.max(Math.max(origem.getZ() - (bz + 15), bz - origem.getZ()), 0);
				if (dx * dx + dz * dz > (double) R * R)
					continue;
				final int fbx = bx, fbz = bz;
				todas.add(new Peca("terreno_" + cx + "_" + cz, 1, bx + 8 - origem.getX(), bz + 8 - origem.getZ(), 12, false, (level, l) -> terrenoChunk(level, l, fbx, fbz)));
			}
		// Fase 2: estruturas
		todas.add(new Peca("praca", 2, 0, 0, 60, false, (level, l) -> PecasCentro.praca(l, RandomSource.create(1944L))));
		for (Edificio e : LayoutColonia.edificios()) {
			int extra = Pecas.parametrosAcesso(e) == null ? 4 : Pecas.parametrosAcesso(e)[2] + 4;
			if (e.essencial())
				// o prédio já está pronto; falta só a calçada de acesso, fora da zona essencial
				todas.add(new Peca("acesso_" + e.id(), 2, e.cx(), e.cz(), e.alcance() + extra, false, (level, l) -> Pecas.acesso(l, e)));
			else
				todas.add(new Peca("edificio_" + e.id(), 2, e.cx(), e.cz(), e.alcance() + extra, false, (level, l) -> {
					construirEdificio(l, e);
					Pecas.acesso(l, e);
				}));
		}
		for (int a = 0; a < 360; a += 30) {
			final int fa = a;
			int[] p = LayoutColonia.polar(a + 15, LayoutColonia.R_MURO);
			todas.add(new Peca("muralha_" + a, 2, p[0], p[1], 76, false, (level, l) -> PecasMuralha.muralha(l, fa, fa + 30)));
			int[] c = LayoutColonia.polar(a + 15, LayoutColonia.R_CANAL);
			todas.add(new Peca("canal_" + a, 2, c[0], c[1], 44, false, (level, l) -> aguas(l, caixaArco(fa, fa + 30, LayoutColonia.R_CANAL - 4, LayoutColonia.R_CANAL + 4), fa, fa + 30, true)));
		}
		int[] lago = LayoutColonia.polar(120, 172);
		todas.add(new Peca("rio_e_lago", 2, lago[0], lago[1], 52, false,
				(level, l) -> aguas(l, new int[]{lago[0] - 48, lago[1] - 48, lago[0] + 48, lago[1] + 48}, 0, 360, false)));
		for (int i = 0; i < LayoutColonia.PORTOES.length; i++) {
			final int fi = i, ang = LayoutColonia.PORTOES[i];
			int[] g = LayoutColonia.polar(ang, LayoutColonia.R_MURO);
			todas.add(new Peca(LayoutColonia.NOMES_PORTOES[i], 2, g[0], g[1], 30, false, (level, l) -> PecasMuralha.portao(l, fi)));
			int[] p = LayoutColonia.polar(ang, LayoutColonia.R_MURO + 40);
			todas.add(new Peca("estrada_" + LayoutColonia.NOMES_PORTOES[i], 2, p[0], p[1], 40, false, (level, l) -> estradaExterna(l, ang)));
		}
		// Fase 3: paisagismo por célula (arco de 30° × faixa de raio)
		int[] faixas = {LayoutColonia.R_PRACA, 100, LayoutColonia.ANEL2, LayoutColonia.ANEL_BAIRROS, LayoutColonia.R_MURO - 2};
		for (int a = 0; a < 360; a += 30)
			for (int f = 0; f + 1 < faixas.length; f++) {
				final int fa = a, r0 = faixas[f], r1 = faixas[f + 1];
				int[] cx = caixaArco(a, a + 30, r0, r1);
				int mx = (cx[0] + cx[2]) / 2, mz = (cx[1] + cx[3]) / 2;
				int alcance = (int) Math.ceil(Math.sqrt(Math.pow(cx[2] - cx[0], 2) + Math.pow(cx[3] - cx[1], 2)) / 2) + 4;
				todas.add(new Peca("jardins_" + a + "_" + r0, 3, mx, mz, alcance, false, (level, l) -> paisagismo(l, fa, fa + 30, r0, r1)));
			}
		// Intercala tudo por distância à chegada (ordenação estável: empates ficam na ordem de criação).
		Comparator<Peca> ordem = Comparator.comparingDouble(p -> LayoutColonia.raio(p.refX() - chegX, p.refZ() - chegZ) + p.alcance() + (p.fase() == 1 ? 0 : 24));
		todas.sort(ordem);
		// As zonas essenciais que não são a da chegada (Auxílio, Mirante) abrem a fila: em Nosso Lar só a chegada é
		// feita na hora, para não travar o primeiro despertar; fora de Nosso Lar (testes) todas já foram feitas e
		// refazê-las é inofensivo (idempotente).
		for (Peca p : essenciais)
			if (!p.nome().equals("essencial_regeneracao"))
				incrementais.add(p);
		incrementais.addAll(todas);
	}

	/** Lote para uma peça incremental: não escreve nas zonas essenciais já prontas. */
	public Lote loteIncremental() {
		return new Lote(origem, LayoutColonia.zonasEssenciais());
	}

	public Lote loteEssencial() {
		return new Lote(origem, null);
	}

	/**
	 * Testes: constrói só o edifício {@code e} (com um chão de gramado por baixo, margem de 6) num lote cuja origem
	 * foi deslocada para ele cair onde se quer. Devolve o lote, pronto para {@link Lote#executarTudo}.
	 */
	public static Lote construirSolto(BlockPos onde, Edificio e, Set<Long> plantas) {
		Lote l = new Lote(onde.offset(-e.cx(), 0, -e.cz()), null);
		l.registrarPlantas(plantas);
		for (int x = e.x0() - 6; x <= e.x1() + 6; x++)
			for (int z = e.z0() - 6; z <= e.z1() + 6; z++)
				l.coluna(l.origem().getX() + x, l.origem().getZ() + z, l.origem().getY(), Pecas.GRAMA, false);
		construirEdificio(l, e);
		return l;
	}

	static void construirEdificio(Lote l, Edificio e) {
		switch (e.tipo()) {
			case GOVERNADORIA -> PecasCentro.governadoria(l, e);
			case CAMARAS, MINISTERIO -> PecasMinisterios.ministerio(l, e);
			case HOSPITAL -> PecasServicos.hospital(l, e);
			case BIBLIOTECA -> PecasServicos.biblioteca(l, e);
			case ESCOLA -> PecasServicos.escola(l, e);
			case AUDITORIO -> PecasServicos.auditorio(l, e);
			case JARDIM -> PecasServicos.jardins(l, e);
			case CAMPO_MUSICA -> PecasServicos.campoDaMusica(l, e);
			case TORRE -> PecasServicos.torre(l, e);
			case OFICINAS -> PecasServicos.oficinas(l, e);
			case POSTO -> PecasServicos.posto(l, e);
			case RESERVATORIO -> PecasServicos.reservatorio(l, e);
			case MIRANTE -> Pecas.mirante(l, l.origem().offset(e.cx() + 2, 0, e.cz()));
			case ESTACAO -> PecasBairros.estacao(l, e);
			case CASA -> PecasBairros.casa(l, e);
		}
	}

	// ================================================================ Terreno

	private void terrenoChunk(ServerLevel level, Lote l, int bx, int bz) {
		var fonte = level.getChunkSource();
		int g = origem.getY();
		for (int x = bx; x < bx + 16; x++)
			for (int z = bz; z < bz + 16; z++) {
				int dx = x - origem.getX(), dz = z - origem.getZ();
				double r = LayoutColonia.raio(dx, dz);
				if (r <= LayoutColonia.R_PLANO) {
					Chao c = LayoutColonia.chao(dx, dz);
					if (c == Chao.AGUA || c == Chao.PONTE) {
						// leito três blocos abaixo; a água entra depois (peças canal_* e rio_e_lago), com as margens prontas
						l.coluna(x, z, g - 3, Pecas.chaoBloco(Chao.AGUA, dx, dz), false);
						if (c == Chao.PONTE)
							l.r(dx, 0, dz, Pecas.chaoBloco(c, dx, dz));
					} else {
						l.coluna(x, z, g, Pecas.chaoBloco(c, dx, dz), false);
						if (c == Chao.MARGEM) {
							l.r(dx, -1, dz, Pecas.PRISMARINE);
							l.r(dx, -2, dz, Pecas.PRISMARINE);
						}
					}
				} else if (r <= LayoutColonia.R_TALUDE) {
					int natural = fonte.getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, fonte.randomState()) - 1;
					double t = (r - LayoutColonia.R_PLANO) / (LayoutColonia.R_TALUDE - LayoutColonia.R_PLANO);
					double s = t * t * (3 - 2 * t); // smoothstep: começa e termina sem quina
					int alvo = (int) Math.round(g + (natural - g) * s);
					l.coluna(x, z, alvo, Pecas.GRAMA, false);
				} else if (r <= LayoutColonia.R_MARGEM)
					l.coluna(x, z, g, Pecas.GRAMA, true);
			}
	}

	// ================================================================ Águas, pontes e estradas

	/**
	 * Enche de água (dois blocos, um abaixo do chão) o canal ({@code canal} = true, no arco a0..a1) ou o rio e o lago,
	 * e põe os guarda-corpos das pontes. Roda depois do terreno, com as margens já no lugar: a água não escorre.
	 */
	private static void aguas(Lote l, int[] caixa, double a0, double a1, boolean canal) {
		BlockState guarda = Blocks.PRISMARINE_WALL.defaultBlockState();
		for (int x = caixa[0]; x <= caixa[2]; x++)
			for (int z = caixa[1]; z <= caixa[3]; z++) {
				if (LayoutColonia.agua(x, z) != 1)
					continue;
				boolean noCanal = Math.abs(LayoutColonia.raio(x, z) - LayoutColonia.R_CANAL) <= 2.5;
				if (noCanal != canal || (canal && !Pecas.entre(LayoutColonia.angulo(x, z), a0, a1)))
					continue;
				l.r(x, -2, z, Pecas.AGUA);
				l.r(x, -1, z, Pecas.AGUA);
				if (LayoutColonia.via(x, z) == 2)
					l.r(x, 1, z, guarda);
			}
		if (!canal) {
			int[] p = LayoutColonia.polar(120, LayoutColonia.R_LAGO - 19);
			BlockPos base = l.origem().offset(p[0] + 7, 1, p[1] + 3);
			l.bloco(base, Pecas.CINZELADO);
			l.bloco(base.above(), Pecas.TIJOLO_QUARTZO);
			l.placa(base.above().north(), net.minecraft.core.Direction.NORTH, net.minecraft.ChatFormatting.DARK_AQUA, "Bosque das", "Águas", "Rio Azul", "(Nosso Lar, 10)");
		}
		l.finalizar();
	}

	private void estradaExterna(Lote l, int ang) {
		double rad = Math.toRadians(ang);
		double c = Math.cos(rad), s = Math.sin(rad);
		for (int r = LayoutColonia.R_MURO + 7; r <= LayoutColonia.R_TALUDE + 24; r++)
			for (int d = -2; d <= 2; d++) {
				int x = origem.getX() + (int) Math.round(c * r - s * d), z = origem.getZ() + (int) Math.round(s * r + c * d);
				l.superficie(x, z, Blocks.DIRT_PATH.defaultBlockState());
			}
	}

	// ================================================================ Paisagismo

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xffffffffL);
	}

	private static Set<Long> CALCADAS;

	/** Células ocupadas pelas calçadas de acesso (e seus canteiros) de todos os edifícios: o paisagismo desvia delas. */
	static synchronized Set<Long> calcadas() {
		if (CALCADAS == null) {
			Set<Long> s = new HashSet<>();
			for (Edificio e : LayoutColonia.edificios())
				for (int[] c : Pecas.celulasAcesso(e))
					s.add(chave(c[0], c[1]));
			// fontes do anel verde em volta da praça
			for (int a = 60; a < 360; a += 60) {
				int[] c = LayoutColonia.polar(a, 51);
				for (int x = -6; x <= 6; x++)
					for (int z = -6; z <= 6; z++)
						s.add(chave(c[0] + x, c[1] + z));
			}
			// estela do Bosque das Águas
			int[] p = LayoutColonia.polar(120, LayoutColonia.R_LAGO - 19);
			for (int x = -1; x <= 1; x++)
				for (int z = -1; z <= 1; z++)
					s.add(chave(p[0] + 7 + x, p[1] + 3 + z));
			CALCADAS = s;
		}
		return CALCADAS;
	}

	private static boolean livre(int x, int z, int margemEdificio) {
		return LayoutColonia.chao(x, z) == Chao.GRAMA && !LayoutColonia.reservado(x, z, margemEdificio) && !calcadas().contains(chave(x, z)) && !pertoDePonto(x, z, 2);
	}

	private void paisagismo(Lote l, int a0, int a1, int r0, int r1) {
		RandomSource r = RandomSource.create(1944L * 31 + a0 * 7919L + r0);
		BlockPos o = l.origem();
		List<int[]> ocupados = new ArrayList<>();
		// 1. Totens nos cruzamentos e postes/árvores ao longo das avenidas e dos anéis.
		List<Integer> eixos = new ArrayList<>();
		for (int a : LayoutColonia.AVENIDAS)
			eixos.add(a);
		for (int a : LayoutColonia.EIXOS)
			eixos.add(a);
		for (int a : eixos) {
			boolean eixo = a % 180 == 0;
			double rad = Math.toRadians(a), c = Math.cos(rad), s = Math.sin(rad);
			for (int anel : new int[]{LayoutColonia.ANEL1, LayoutColonia.ANEL2, LayoutColonia.ANEL3}) {
				if (eixo && anel == LayoutColonia.ANEL1)
					continue;
				double rr = anel == LayoutColonia.ANEL3 ? anel - 7 : anel + 7;
				for (int lado : new int[]{-1, 1}) {
					int x = (int) Math.round(c * rr - s * 8 * lado), z = (int) Math.round(s * rr + c * 8 * lado);
					if (naCelula(x, z, a0, a1, r0, r1) && livre(x, z, 3)) {
						Pecas.totem(l, x, z);
						ocupados.add(new int[]{x, z});
					}
				}
			}
			int inicio = eixo ? LayoutColonia.ANEL2 + 10 : LayoutColonia.R_PRACA + 8;
			for (int rr = inicio; rr <= LayoutColonia.R_MURO - 8; rr += 6) {
				boolean arvore = (rr - inicio) % 12 != 0;
				if (!eixo && a % 90 != 0 && rr > LayoutColonia.ANEL3 - 6)
					break;
				for (int lado : new int[]{-1, 1}) {
					double off = arvore ? 8.5 : 6;
					int x = (int) Math.round(c * rr - s * off * lado), z = (int) Math.round(s * rr + c * off * lado);
					if (!naCelula(x, z, a0, a1, r0, r1) || !livre(x, z, arvore ? 4 : 2) || perto(ocupados, x, z, arvore ? 5 : 3))
						continue;
					if (arvore) {
						if (!gramadoEmVolta(x, z, 1))
							continue;
						Pecas.arvoreAlameda(l, o.offset(x, 1, z), a % 60 == 30 ? (a % 180 == 90 ? 2 : 0) : 1);
					} else
						Pecas.poste(l, o.offset(x, 1, z), 4);
					ocupados.add(new int[]{x, z});
				}
			}
		}
		for (int[] an : new int[][]{{LayoutColonia.ANEL1, 6}, {LayoutColonia.ANEL2, 6}, {LayoutColonia.ANEL3, -6}, {LayoutColonia.ANEL_BAIRROS, 5}}) {
			double passo = Math.toDegrees(15.0 / an[0]);
			for (double a = a0 + passo / 2; a < a1; a += passo) {
				if (an[0] == LayoutColonia.ANEL_BAIRROS && !LayoutColonia.temAnelBairros(a))
					continue;
				int[] p = LayoutColonia.polar(a, an[0] + an[1]);
				if (naCelula(p[0], p[1], a0, a1, r0, r1) && livre(p[0], p[1], 2) && !perto(ocupados, p[0], p[1], 4)) {
					Pecas.poste(l, o.offset(p[0], 1, p[1]), 4);
					ocupados.add(p);
				}
			}
		}
		// 2. Árvores soltas: gramados entre os anéis e o Bosque das Águas (denso).
		double area = Math.toRadians(a1 - a0) / 2 * ((double) r1 * r1 - (double) r0 * r0);
		int fatia = LayoutColonia.fatia(a0);
		boolean bosque = (fatia == 3 || fatia == 4) && r0 >= LayoutColonia.ANEL2;
		int tentativas = (int) (area / (bosque ? 30 : 150));
		for (int i = 0; i < tentativas; i++) {
			double ang = a0 + r.nextDouble() * (a1 - a0);
			double raio = Math.sqrt(r0 * (double) r0 + r.nextDouble() * (r1 * (double) r1 - r0 * (double) r0));
			int[] p = LayoutColonia.polar(ang, raio);
			if (!naCelula(p[0], p[1], a0, a1, r0, r1) || raio > LayoutColonia.R_MURO - 10 || !livre(p[0], p[1], 5) || !gramadoEmVolta(p[0], p[1], 2) || perto(ocupados, p[0], p[1], bosque ? 5 : 7)
					|| LayoutColonia.lagoBosque(p[0], p[1]) <= 1.5 || LayoutColonia.eixoAvenida(p[0], p[1]) < 11)
				continue;
			ocupados.add(p);
			int tipo = bosque ? (r.nextInt(4) == 0 ? 1 : r.nextInt(5) == 0 ? 3 : 0) : r.nextInt(4);
			Pecas.arvore(l, o.offset(p[0], 1, p[1]), r, tipo);
		}
		// 3. Canteiros ao longo das avenidas, flores, relva, pétalas e vitórias-régias.
		Set<Long> calcadas = calcadas();
		int[] cx = caixaArco(a0, a1, r0, r1);
		for (int x = cx[0]; x <= cx[2]; x++)
			for (int z = cx[1]; z <= cx[3]; z++) {
				if (!naCelula(x, z, a0, a1, r0, r1))
					continue;
				double raio = LayoutColonia.raio(x, z);
				if (raio <= LayoutColonia.R_PRACA + 1 || raio >= LayoutColonia.R_MURO - 5)
					continue;
				Chao c = LayoutColonia.chao(x, z);
				if (c == Chao.AGUA) {
					if (LayoutColonia.lagoBosque(x, z) <= 0.9 && r.nextInt(12) == 0)
						l.planta(o.offset(x, 0, z), Blocks.LILY_PAD.defaultBlockState());
					continue;
				}
				if (c != Chao.GRAMA || LayoutColonia.dentroDeEdificio(x, z, 2) || calcadas.contains(chave(x, z)) || pertoDePonto(x, z, 1) || perto(ocupados, x, z, 0))
					continue;
				double av = LayoutColonia.eixoAvenida(x, z);
				BlockState planta = null;
				if (av > 4.9 && av <= 5.9 && raio < LayoutColonia.ANEL3 - 4) {
					// canteiro contínuo na beira da avenida, em trechos de cor
					int trecho = (int) (raio / 12);
					planta = Pecas.florDeCor(trecho % 2 == 0 ? Pecas.BRANCO : 1 + (trecho / 2 + a0 / 30) % 6, x + z);
				} else {
					int sorte = r.nextInt(1000);
					if (sorte < (bosque ? 130 : 70))
						planta = Pecas.flor(r);
					else if (sorte < (bosque ? 250 : 130))
						planta = (bosque && r.nextInt(3) == 0 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState();
					else if (sorte < (bosque ? 280 : 150))
						planta = Pecas.petalas(r);
					else if (sorte < (bosque ? 290 : 157))
						planta = Pecas.florAlta(r);
					else if (sorte < 160 && !bosque)
						planta = Blocks.FLOWERING_AZALEA.defaultBlockState();
				}
				if (planta != null)
					l.planta(o.offset(x, 1, z), planta);
			}
	}

	private static boolean naCelula(int x, int z, int a0, int a1, int r0, int r1) {
		double raio = LayoutColonia.raio(x, z);
		return raio >= r0 && raio < r1 && Pecas.entre(LayoutColonia.angulo(x, z), a0, a1);
	}

	private static boolean perto(List<int[]> pontos, int x, int z, int dist) {
		for (int[] p : pontos)
			if (Math.abs(p[0] - x) <= dist && Math.abs(p[1] - z) <= dist)
				return true;
		return false;
	}

	private static boolean gramadoEmVolta(int x, int z, int raio) {
		Set<Long> calcadas = calcadas();
		for (int dx = -raio; dx <= raio; dx++)
			for (int dz = -raio; dz <= raio; dz++)
				if (LayoutColonia.chao(x + dx, z + dz) != Chao.GRAMA || calcadas.contains(chave(x + dx, z + dz)))
					return false;
		return true;
	}

	private static List<int[]> PONTOS_CHAO;

	/** Perto (raio quadrado) de um ponto nomeado? Os pontos ficam sempre livres de plantas e árvores. */
	static synchronized boolean pertoDePonto(int x, int z, int raio) {
		if (PONTOS_CHAO == null) {
			List<int[]> l = new ArrayList<>();
			for (BlockPos p : LayoutColonia.pontosRelativos().values())
				l.add(new int[]{p.getX(), p.getZ()});
			PONTOS_CHAO = l;
		}
		for (int[] p : PONTOS_CHAO)
			if (Math.abs(p[0] - x) <= raio && Math.abs(p[1] - z) <= raio)
				return true;
		return false;
	}

	/** Caixa (x0, z0, x1, z1) que contém o setor de anel entre os ângulos a0..a1 e raios rMin..rMax. */
	static int[] caixaArco(double a0, double a1, double rMin, double rMax) {
		double x0 = Double.MAX_VALUE, z0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, z1 = -Double.MAX_VALUE;
		for (double a = a0; a <= a1 + 1e-6; a += Math.min(5, a1 - a0)) {
			for (double r : new double[]{rMin, rMax}) {
				double x = Math.cos(Math.toRadians(a)) * r, z = Math.sin(Math.toRadians(a)) * r;
				x0 = Math.min(x0, x);
				z0 = Math.min(z0, z);
				x1 = Math.max(x1, x);
				z1 = Math.max(z1, z);
			}
			if (a1 - a0 <= 0)
				break;
		}
		return new int[]{(int) Math.floor(x0) - 2, (int) Math.floor(z0) - 2, (int) Math.ceil(x1) + 2, (int) Math.ceil(z1) + 2};
	}
}
