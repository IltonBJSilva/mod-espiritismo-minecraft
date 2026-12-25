package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Chao;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * A cidade inteira como uma FUNÇÃO: dado um quadrado de 16×16 (em coordenadas relativas ao centro), devolve todos os
 * blocos dele. Não toca em mundo nenhum, não depende de ordem nem de vizinhos carregados e pode rodar em qualquer
 * thread. Por isso Nosso Lar aparece pronta junto com o terreno ({@link GeracaoColonia}), nunca fica com meio prédio e
 * não há obra para retomar.
 * <p>
 * Ordem das camadas num chunk: chão e águas → muralha → edifícios (cada um é desenhado uma vez, vira um
 * {@link Carimbo} e fica um tempo na memória) → árvores e mobiliário ({@link Paisagem}) → flores.
 */
public final class Cidade {
	private Cidade() {
	}

	/** Faixa de alturas desenhada (relativas ao chão da cidade). */
	public static final int Y0 = -7, Y1 = 132, ALTURA = Y1 - Y0 + 1;

	public record Placa(BlockPos pos, ChatFormatting cor, String[] linhas) {
	}

	// ================================================================ Tela esparsa e carimbos

	/** O que o traçado põe no lugar quando nenhuma peça escreveu nada ali. */
	static BlockState base(int x, int y, int z) {
		int alt = LayoutColonia.relevo(x, z);
		if (y > alt)
			return Pecas.AR;
		if (y < 0 || y < alt)
			return Blocks.DIRT.defaultBlockState();
		Chao c = LayoutColonia.chao(x, z);
		return c == Chao.AGUA ? Pecas.AR : Pecas.chaoBloco(c, x, z);
	}

	/** Tela em memória onde um edifício é desenhado por inteiro (coordenadas relativas ao centro da cidade). */
	static final class Tela extends Leitor implements Lote.Alvo {
		final Long2ObjectOpenHashMap<BlockState> blocos = new Long2ObjectOpenHashMap<>();
		final List<Placa> placas = new ArrayList<>();

		@Override
		public BlockState getBlockState(BlockPos p) {
			BlockState s = blocos.get(p.asLong());
			return s != null ? s : base(p.getX(), p.getY(), p.getZ());
		}

		public BlockState ler(BlockPos p) {
			return getBlockState(p);
		}

		public void escrever(BlockPos p, BlockState s) {
			blocos.put(p.asLong(), s);
		}

		public boolean sobrevive(BlockState s, BlockPos p) {
			return s.canSurvive(this, p);
		}

		public BlockState forma(BlockState s, BlockPos p) {
			return conectado(s, p);
		}

		public void placa(BlockPos p, ChatFormatting cor, String[] linhas) {
			placas.add(new Placa(p, cor, linhas));
		}

		public void coluna(int x, int z, int alvo, BlockState topo) {
			escrever(new BlockPos(x, alvo, z), topo);
		}
	}

	/** Parte de um carimbo que cai numa célula de 16×16 (relativa ao centro). */
	private static final class Parte {
		int[] pos = new int[64]; // x | z << 4 | (y - Y0) << 8
		BlockState[] st = new BlockState[64];
		int n;
		final List<Placa> placas = new ArrayList<>(0);

		void por(int p, BlockState s) {
			if (n == pos.length) {
				pos = java.util.Arrays.copyOf(pos, n * 2);
				st = java.util.Arrays.copyOf(st, n * 2);
			}
			pos[n] = p;
			st[n++] = s;
		}
	}

	/** Edifício já desenhado, repartido por célula. */
	private static final class Carimbo {
		final Long2ObjectOpenHashMap<Parte> partes = new Long2ObjectOpenHashMap<>();
		int blocos;
	}

	private static long cel(int cx, int cz) {
		return ((long) cx << 32) ^ (cz & 0xffffffffL);
	}

	private static Carimbo carimbar(Tela t) {
		Carimbo c = new Carimbo();
		for (var it = t.blocos.long2ObjectEntrySet().fastIterator(); it.hasNext();) {
			var e = it.next();
			long l = e.getLongKey();
			int x = BlockPos.getX(l), y = BlockPos.getY(l), z = BlockPos.getZ(l);
			if (y < Y0 || y > Y1)
				continue;
			c.partes.computeIfAbsent(cel(x >> 4, z >> 4), k -> new Parte()).por((x & 15) | (z & 15) << 4 | (y - Y0) << 8, e.getValue());
			c.blocos++;
		}
		for (Placa p : t.placas) {
			Parte parte = c.partes.get(cel(p.pos().getX() >> 4, p.pos().getZ() >> 4));
			if (parte != null)
				parte.placas.add(p);
		}
		return c;
	}

	static Tela desenhar(int obra) {
		Tela t = new Tela();
		Lote l = new Lote(t);
		int n = LayoutColonia.edificios().size();
		if (obra < n) {
			Edificio e = LayoutColonia.edificios().get(obra);
			PlanoColonia.construirEdificio(l, e);
			Pecas.acesso(l, e);
		} else if (obra == n)
			PecasCentro.praca(l);
		else if (obra <= n + 4)
			PecasMuralha.portao(l, obra - n - 1);
		else
			PecasMuralha.torreDaMuralha(l, PecasMuralha.torres().get(obra - n - 5));
		l.finalizar();
		return t;
	}

	/** Quantas obras há: edifícios, praça, quatro portões e as torres da muralha. */
	static int obras() {
		return LayoutColonia.edificios().size() + 5 + PecasMuralha.torres().size();
	}

	/** Caixa {x0, z0, x1, z1} que contém tudo o que a obra escreve. */
	private static int[] caixa(int obra) {
		int n = LayoutColonia.edificios().size();
		if (obra < n) {
			Edificio e = LayoutColonia.edificios().get(obra);
			int[] c = {e.x0() - 8, e.z0() - 8, e.x1() + 8, e.z1() + 8};
			for (int[] a : Pecas.celulasAcesso(e)) {
				c[0] = Math.min(c[0], a[0] - 1);
				c[1] = Math.min(c[1], a[1] - 1);
				c[2] = Math.max(c[2], a[0] + 1);
				c[3] = Math.max(c[3], a[1] + 1);
			}
			return c;
		}
		if (obra == n)
			return new int[]{-LayoutColonia.R_PRACA, -LayoutColonia.R_PRACA, LayoutColonia.R_PRACA, LayoutColonia.R_PRACA};
		int[] p = obra <= n + 4 ? LayoutColonia.polar(LayoutColonia.PORTOES[obra - n - 1], LayoutColonia.R_MURO) : LayoutColonia.polar(PecasMuralha.torres().get(obra - n - 5), LayoutColonia.R_MURO);
		int r = obra <= n + 4 ? 34 : 9;
		return new int[]{p[0] - r, p[1] - r, p[0] + r, p[1] + r};
	}

	/** Índice espacial: obras por célula de 16×16. */
	private static final class Indice {
		static final Long2ObjectOpenHashMap<int[]> OBRAS = new Long2ObjectOpenHashMap<>();
		static {
			for (int i = 0; i < obras(); i++) {
				int[] c = caixa(i);
				for (int x = c[0] >> 4; x <= c[2] >> 4; x++)
					for (int z = c[1] >> 4; z <= c[3] >> 4; z++) {
						int[] a = OBRAS.get(cel(x, z));
						a = a == null ? new int[1] : java.util.Arrays.copyOf(a, a.length + 1);
						a[a.length - 1] = i;
						OBRAS.put(cel(x, z), a);
					}
			}
		}
	}

	/** Carimbos guardados (os usados há mais tempo saem primeiro); no máximo {@value #MAX_BLOCOS} blocos. */
	private static final int MAX_BLOCOS = 3_000_000;
	private static final LinkedHashMap<Integer, FutureTask<Carimbo>> CARIMBOS = new LinkedHashMap<>(256, 0.75F, true);
	private static long guardados;
	public static final AtomicLong desenhos = new AtomicLong(), nanosDesenho = new AtomicLong();

	private static Carimbo carimbo(int obra) {
		FutureTask<Carimbo> t;
		boolean meu = false;
		synchronized (CARIMBOS) {
			t = CARIMBOS.get(obra);
			if (t == null) {
				t = new FutureTask<>(() -> carimbar(desenhar(obra)));
				CARIMBOS.put(obra, t);
				meu = true;
			}
		}
		if (meu) {
			long t0 = System.nanoTime();
			t.run();
			nanosDesenho.addAndGet(System.nanoTime() - t0);
			desenhos.incrementAndGet();
		}
		Carimbo c;
		try {
			c = t.get();
		} catch (Exception e) {
			throw new IllegalStateException("desenho da obra " + obra + " de Nosso Lar", e.getCause() == null ? e : e.getCause());
		}
		if (meu)
			synchronized (CARIMBOS) {
				guardados += c.blocos;
				var it = CARIMBOS.entrySet().iterator();
				while (guardados > MAX_BLOCOS && it.hasNext()) {
					var e = it.next();
					if (e.getKey() == obra || !e.getValue().isDone())
						continue;
					try {
						guardados -= e.getValue().get().blocos;
					} catch (Exception x) {
						// desenho que falhou: não ocupava nada
					}
					it.remove();
				}
			}
		return c;
	}

	// ================================================================ Um chunk

	static final byte CIDADE = 0, TALUDE = 1, MARGEM = 2, FORA = 3;

	/** O desenho de um quadrado de 16×16: {@link #ler(int, int, int)} com x, z de 0 a 15 e y relativo ao chão. */
	public static final class Quadra extends Leitor implements Lote.Alvo {
		final int ox, oz;
		private final BlockState[] cel = new BlockState[256 * ALTURA];
		final byte[] faixa = new byte[256];
		final byte[] relevo = new byte[256];
		final int[] topo = new int[256];
		public final List<Placa> placas = new ArrayList<>();

		Quadra(int ox, int oz) {
			this.ox = ox;
			this.oz = oz;
			java.util.Arrays.fill(topo, Y0);
		}

		/** O bloco desenhado (nunca nulo dentro da cidade: ar acima do gramado, terra abaixo). */
		public BlockState ler(int lx, int y, int lz) {
			int c = lz << 4 | lx;
			if (y > Y1)
				return Pecas.AR;
			BlockState s = y < Y0 ? null : cel[(y - Y0) << 8 | c];
			return s != null ? s : y > relevo[c] ? Pecas.AR : Blocks.DIRT.defaultBlockState();
		}

		void por(int lx, int y, int lz, BlockState s) {
			int c = lz << 4 | lx;
			if (faixa[c] != CIDADE || y < Y0 || y > Y1)
				return;
			cel[(y - Y0) << 8 | c] = s;
			if (!s.isAir() && y > topo[c])
				topo[c] = y;
		}

		@Override
		public BlockState getBlockState(BlockPos p) {
			int lx = p.getX() - ox, lz = p.getZ() - oz;
			return (lx | lz) >> 4 == 0 ? ler(lx, p.getY(), lz) : base(p.getX(), p.getY(), p.getZ());
		}

		public BlockState ler(BlockPos p) {
			return getBlockState(p);
		}

		public void escrever(BlockPos p, BlockState s) {
			int lx = p.getX() - ox, lz = p.getZ() - oz;
			if ((lx | lz) >> 4 == 0)
				por(lx, p.getY(), lz, s);
		}

		public boolean sobrevive(BlockState s, BlockPos p) {
			return s.canSurvive(this, p);
		}

		/** (Só obras de carimbo usam blocos que se conectam; aqui os vizinhos podem estar noutro chunk.) */
		public BlockState forma(BlockState s, BlockPos p) {
			return s;
		}

		public void placa(BlockPos p, ChatFormatting cor, String[] linhas) {
			int lx = p.getX() - ox, lz = p.getZ() - oz;
			if ((lx | lz) >> 4 == 0)
				placas.add(new Placa(p, cor, linhas));
		}

		public void coluna(int x, int z, int alvo, BlockState topo) {
			escrever(new BlockPos(x, alvo, z), topo);
		}
	}

	/** O quadrado que começa em (ox, oz) toca a cidade ou o talude em volta dela? */
	public static boolean toca(int ox, int oz) {
		double dx = Math.max(Math.max(-(ox + 15), ox), 0), dz = Math.max(Math.max(-(oz + 15), oz), 0);
		return dx * dx + dz * dz <= (double) LayoutColonia.R_MARGEM * LayoutColonia.R_MARGEM;
	}

	public static final AtomicLong quadras = new AtomicLong(), nanosQuadra = new AtomicLong();

	/** Desenha o quadrado de 16×16 cujo canto (menor x, menor z) fica em (ox, oz), relativo ao centro da cidade. */
	public static Quadra quadra(int ox, int oz) {
		long t0 = System.nanoTime();
		Quadra q = new Quadra(ox, oz);
		for (int lz = 0; lz < 16; lz++)
			for (int lx = 0; lx < 16; lx++) {
				int x = ox + lx, z = oz + lz, c = lz << 4 | lx;
				double r = LayoutColonia.raio(x, z);
				q.faixa[c] = r <= LayoutColonia.R_PLANO ? CIDADE : r <= LayoutColonia.R_TALUDE ? TALUDE : r <= LayoutColonia.R_MARGEM ? MARGEM : FORA;
				if (q.faixa[c] == CIDADE)
					chao(q, lx, lz, x, z, r);
			}
		// Obras (carimbos): o quadrado pode cruzar até quatro células do índice.
		int[] vistas = new int[0];
		for (int cx = ox >> 4; cx <= (ox + 15) >> 4; cx++)
			for (int cz = oz >> 4; cz <= (oz + 15) >> 4; cz++) {
				int[] obras = Indice.OBRAS.get(cel(cx, cz));
				if (obras == null)
					continue;
				for (int o : obras) {
					Parte p = carimbo(o).partes.get(cel(cx, cz));
					if (p == null)
						continue;
					for (int i = 0; i < p.n; i++) {
						int k = p.pos[i], lx = (cx << 4) + (k & 15) - ox, lz = (cz << 4) + (k >> 4 & 15) - oz;
						if ((lx | lz) >> 4 == 0)
							q.por(lx, (k >> 8) + Y0, lz, p.st[i]);
					}
					for (Placa pl : p.placas)
						q.placa(pl.pos(), pl.cor(), pl.linhas());
				}
			}
		Paisagem.desenhar(q);
		quadras.incrementAndGet();
		nanosQuadra.addAndGet(System.nanoTime() - t0);
		return q;
	}

	/** Estrada de terra que sai de cada portão. */
	static boolean estrada(int x, int z) {
		if (LayoutColonia.raio(x, z) <= LayoutColonia.R_MURO + LayoutColonia.MEIA_MURALHA)
			return false;
		for (int a : LayoutColonia.PORTOES)
			if (LayoutColonia.distRaio(x, z, a) <= 2.5)
				return true;
		return false;
	}

	private static void chao(Quadra q, int lx, int lz, int x, int z, double r) {
		int c = lz << 4 | lx;
		Chao ch = LayoutColonia.chao(x, z);
		int alt = ch == Chao.GRAMA && r < LayoutColonia.ANEL3 ? LayoutColonia.relevo(x, z) : 0;
		q.relevo[c] = (byte) alt;
		switch (ch) {
			case AGUA, PONTE -> {
				boolean lago = LayoutColonia.lagoBosque(x, z) <= 1.0;
				int fundo = lago ? (LayoutColonia.lagoBosque(x, z) < 0.8 ? -5 : LayoutColonia.lagoBosque(x, z) < 0.92 ? -4 : -3) : -3;
				q.por(lx, 0, lz, ch == Chao.PONTE ? Pecas.chaoBloco(ch, x, z) : Pecas.AR);
				for (int y = -1; y > fundo; y--)
					q.por(lx, y, lz, Pecas.AGUA);
				q.por(lx, fundo, lz, lago ? Pecas.FUNDO_LAGO : Pecas.PRISMARINE_ESCURO);
				if (ch == Chao.PONTE && LayoutColonia.via(x, z) == 2)
					q.por(lx, 1, lz, (x + z) % 7 == 0 ? Pecas.LUZ : Pecas.QUARTZO_LISO);
			}
			case MARGEM -> {
				for (int y = 0; y >= -3; y--)
					q.por(lx, y, lz, Pecas.PRISMARINE);
			}
			case MURO -> {
				q.por(lx, 0, lz, Pecas.QUARTZO_LISO);
				PecasMuralha.coluna(q, lx, lz, x, z, r);
			}
			default -> q.por(lx, alt, lz, estrada(x, z) ? Blocks.DIRT_PATH.defaultBlockState() : Pecas.chaoBloco(ch, x, z));
		}
	}

	/** Prepara o traçado e os índices (chamado em segundo plano assim que a dimensão abre). */
	static void aquecer() {
		LayoutColonia.edificios();
		LayoutColonia.colinas();
		LayoutColonia.pontosRelativos();
		Indice.OBRAS.size();
		Paisagem.aquecer();
	}

	/** Retângulo (relativo) que a obra ocupa: para os testes. */
	static Map<Integer, int[]> caixas() {
		Map<Integer, int[]> m = new LinkedHashMap<>();
		for (int i = 0; i < obras(); i++)
			m.put(i, caixa(i));
		return m;
	}
}
