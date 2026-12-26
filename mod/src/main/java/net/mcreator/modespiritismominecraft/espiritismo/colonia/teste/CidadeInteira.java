package net.mcreator.modespiritismominecraft.espiritismo.colonia.teste;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Cidade;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.stream.IntStream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Map;
import java.util.List;
import java.util.ArrayDeque;

/**
 * Desenha TODOS os chunks da cidade em memória (sem mundo) e confere: corredores do aeróbus livres, muralha fechada,
 * plantas com suporte, água contida, pontos nomeados livres, e que dá para ir a pé da praça até a porta de cada edifício,
 * a cada estação e a cada ponto.
 */
final class CidadeInteira {
	private CidadeInteira() {
	}

	private static final int R = LayoutColonia.R_PLANO - 1, LADO = 2 * R + 1;

	static void testar(GameTestHelper helper) {
		// Deslocamento quebrado de propósito: em jogo a cidade não fica alinhada aos chunks.
		int desl = 5;
		byte[] pe = new byte[LADO * LADO]; // altura em que se fica de pé, perto do chão (-128 = não dá)
		ConcurrentLinkedQueue<String> erros = new ConcurrentLinkedQueue<>();
		AtomicInteger chunks = new AtomicInteger(), plantas = new AtomicInteger(), placas = new AtomicInteger();
		Map<Long, String> pontos = new java.util.HashMap<>();
		LayoutColonia.pontosRelativos().forEach((n, p) -> pontos.put(p.asLong(), n));
		boolean[] corredor = corredores();
		long c0 = Cidade.nanosDesenho.get(), q0 = Cidade.nanosQuadra.get();
		int n0 = (int) Cidade.quadras.get();
		int m = (LayoutColonia.R_MARGEM >> 4) + 2;
		long t0 = System.nanoTime();
		IntStream.rangeClosed(-m, m).parallel().forEach(cx -> {
			for (int cz = -m; cz <= m; cz++) {
				int ox = cx * 16 + desl, oz = cz * 16 - desl;
				if (!Cidade.toca(ox, oz))
					continue;
				Cidade.Quadra q = Cidade.quadra(ox, oz);
				chunks.incrementAndGet();
				placas.addAndGet(q.placas.size());
				conferir(q, ox, oz, pe, corredor, pontos, erros, plantas);
				for (Cidade.Placa p : q.placas) {
					if (!(q.getBlockState(p.pos()).getBlock() instanceof net.minecraft.world.level.block.SignBlock))
						erros.add("placa sem bloco em " + p.pos().toShortString() + " " + String.join("|", p.linhas()));
					for (String linha : p.linhas())
						if (linha.length() > 16)
							erros.add("linha de placa comprida: " + linha);
				}
			}
		});
		double ms = (System.nanoTime() - t0) / 1e6;
		int n = (int) Cidade.quadras.get() - n0;
		ModEspiritismoMinecraftMod.LOGGER.info("[Colonia][teste] cidade inteira em memória: {} chunks, {} plantas, {} placas em {} s ({} threads); média por chunk {} ms (com os edifícios), desenho dos edifícios {} ms no total",
				chunks.get(), plantas.get(), placas.get(), Math.round(ms / 100) / 10.0, Runtime.getRuntime().availableProcessors(), Math.round((Cidade.nanosQuadra.get() - q0) / 1e4 / Math.max(1, n)) / 100.0,
				(Cidade.nanosDesenho.get() - c0) / 1_000_000);
		String pasta = System.getProperty("espiritismo.colonia.previa");
		if (pasta != null && !pasta.isEmpty())
			Previa.tudo(new java.io.File(pasta));
		int total = erros.size();
		Map<String, Integer> tipos = new java.util.TreeMap<>();
		Map<String, String> exemplo = new java.util.HashMap<>();
		erros.forEach(e -> {
			String t = e.replaceAll("-?[0-9]+", "#");
			tipos.merge(t, 1, Integer::sum);
			exemplo.merge(t, e, (a, b) -> a.length() < 300 ? a + " ;; " + b : a);
		});
		tipos.forEach((t, k) -> ModEspiritismoMinecraftMod.LOGGER.warn("[Colonia][teste] {}x {}", k, exemplo.get(t)));
		helper.assertTrue(total == 0, total + " erros no desenho: " + erros.stream().limit(12).toList());
		helper.assertTrue(plantas.get() > 200_000, "poucas plantas: " + plantas);
		aPe(helper, pe);
		subida(helper);
		// Mesmo chunk, mesmo desenho (é o que torna a geração idempotente).
		for (int[] o : new int[][]{{-8, -8}, {200, -40}, {-300, 401}, {560, 37}, {30, 470}, {690, 10}}) {
			Cidade.Quadra a = Cidade.quadra(o[0], o[1]), b = Cidade.quadra(o[0] - 8, o[1]);
			for (int y = Cidade.Y0; y <= Cidade.Y1; y++)
				for (int x = 0; x < 8; x++)
					for (int z = 0; z < 16; z++)
						helper.assertTrue(a.ler(x, y, z) == b.ler(x + 8, y, z), "o desenho depende do recorte do chunk em " + (o[0] + x) + "," + y + "," + (o[1] + z) + ": " + a.ler(x, y, z) + " / "
								+ b.ler(x + 8, y, z));
		}
		helper.succeed();
	}

	private static boolean[] corredores() {
		boolean[] c = new boolean[LADO * LADO];
		int w = LayoutColonia.CORREDOR_MEIA_LARGURA;
		for (List<double[]> via : LayoutColonia.corredoresAerobus(1))
			for (double[] p : via)
				for (int x = -w; x <= w; x++)
					for (int z = -w; z <= w; z++)
						if (x * x + z * z <= w * w) {
							int px = (int) Math.round(p[0]) + x, pz = (int) Math.round(p[1]) + z;
							if (Math.abs(px) <= R && Math.abs(pz) <= R)
								c[(px + R) * LADO + pz + R] = true;
						}
		return c;
	}

	private static boolean solido(Cidade.Quadra q, BlockState s, BlockPos p) {
		return !s.isAir() && !s.getCollisionShape(q, p).isEmpty() && !(s.getBlock() instanceof DoorBlock);
	}

	private static void conferir(Cidade.Quadra q, int ox, int oz, byte[] pe, boolean[] corredor, Map<Long, String> pontos, ConcurrentLinkedQueue<String> erros, AtomicInteger plantas) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int lx = 0; lx < 16; lx++)
			for (int lz = 0; lz < 16; lz++) {
				int x = ox + lx, z = oz + lz;
				double r = LayoutColonia.raio(x, z);
				if (r > R)
					continue;
				int k = (x + R) * LADO + z + R;
				// Corredor do aeróbus.
				if (corredor[k])
					for (int y = LayoutColonia.CORREDOR_Y0; y <= LayoutColonia.CORREDOR_Y1; y++)
						if (!q.ler(lx, y, lz).isAir())
							erros.add("corredor do aeróbus ocupado em " + x + "," + y + "," + z + ": " + q.ler(lx, y, lz).getBlock());
				// Muralha sem buracos (fora dos portões).
				if (LayoutColonia.chao(x, z) == LayoutColonia.Chao.MURO && !portao(x, z)) {
					if (q.ler(lx, 16, lz).isAir())
						erros.add("buraco no adarve em " + x + "," + z);
					if (Math.abs(r - LayoutColonia.R_MURO) > 1.5)
						for (int y = 1; y <= 15; y++)
							if (q.ler(lx, y, lz).isAir())
								erros.add("buraco na muralha em " + x + "," + y + "," + z);
				}
				byte alt = -128;
				for (int y = Cidade.Y0; y <= Cidade.Y1; y++) {
					BlockState s = q.ler(lx, y, lz);
					if (s.isAir())
						continue;
					p.set(x, y, z);
					if (s.getBlock() instanceof VegetationBlock) {
						plantas.incrementAndGet();
						if (!s.canSurvive(q, p) && !(s.getBlock() instanceof DoublePlantBlock && s.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER))
							erros.add("planta sem suporte em " + p.toShortString() + ": " + s.getBlock() + " sobre " + q.ler(lx, y - 1, lz).getBlock());
					}
					// Água parada não pode ter ar ao lado nem embaixo.
					if (s.is(Blocks.WATER) && s.getFluidState().isSource())
						for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, -1, 0}}) {
							int ax = lx + d[0], az = lz + d[2];
							if ((ax | az) >> 4 == 0 && q.ler(ax, y + d[1], az).isAir() && y > -2 && y < 1)
								erros.add("água vaza em " + p.toShortString());
						}
				}
				for (int y = -1; y <= 9 && alt == -128; y++) {
					p.set(x, y, z);
					BlockState a = q.ler(lx, y, lz);
					if (!solido(q, a, p) || a.is(net.minecraft.tags.BlockTags.LEAVES))
						continue;
					double topo = a.getCollisionShape(q, p).max(net.minecraft.core.Direction.Axis.Y);
					if (topo > 1)
						continue;
					int dePe = topo > 0.6 ? y + 1 : y; // meia laje: pisa-se dentro do próprio bloco
					boolean livre = true;
					for (int h = dePe == y ? 1 : 0; h < 2; h++) {
						p.set(x, dePe + h, z);
						livre &= !solido(q, q.ler(lx, dePe + h, lz), p);
					}
					if (livre && !q.ler(lx, dePe, lz).is(Blocks.WATER))
						alt = (byte) (topo > 0.6 ? y + 1 : y + 1);
				}
				pe[k] = alt;
				String[] nomes = {pontos.get(BlockPos.asLong(x, 1, z)), pontos.get(BlockPos.asLong(x, 3, z)), pontos.get(BlockPos.asLong(x, 6, z)), pontos.get(BlockPos.asLong(x, LayoutColonia.Y_MIRANTE_TERRA, z)), pontos.get(BlockPos.asLong(x, 28, z))};
				int[] ys = {1, 3, 6, LayoutColonia.Y_MIRANTE_TERRA, 28};
				for (int i = 0; i < 5; i++)
					if (nomes[i] != null) {
						BlockState s = q.ler(lx, ys[i], lz);
						if (nomes[i].equals("auxilio") || nomes[i].equals("mirante")) {
							if (!(s.getBlock() instanceof LecternBlock))
								erros.add("atril ausente em " + nomes[i] + ": " + s);
						} else if (!s.isAir() || !q.ler(lx, ys[i] + 1, lz).isAir() || q.ler(lx, ys[i] - 1, lz).isAir())
							erros.add("ponto obstruído ou sem chão: " + nomes[i] + " " + s + " / " + q.ler(lx, ys[i] - 1, lz));
					}
			}
	}

	/** Da porta da Governadoria ao gabinete do Governador andando: cada passo sobe no máximo um bloco e há altura para a cabeça. */
	private static void subida(GameTestHelper helper) {
		BlockPos ini = LayoutColonia.pontosRelativos().get("governadoria_salao"), fim = LayoutColonia.pontosRelativos().get("governadoria_gabinete");
		Map<Long, Cidade.Quadra> quadras = new java.util.HashMap<>();
		java.util.function.Function<BlockPos, BlockState> ler = p -> quadras.computeIfAbsent(((long) (p.getX() >> 4) << 32) ^ (p.getZ() >> 4) & 0xFFFFFFFFL, k -> Cidade.quadra(p.getX() >> 4 << 4, p.getZ() >> 4 << 4))
				.ler(p.getX() & 15, p.getY(), p.getZ() & 15);
		java.util.function.Predicate<BlockPos> cabe = p -> {
			for (int h = 0; h < 2; h++) {
				BlockState s = ler.apply(p.above(h));
				if (!s.isAir() && !(h == 0 && s.getBlock() instanceof net.minecraft.world.level.block.SlabBlock && s.getValue(net.minecraft.world.level.block.SlabBlock.TYPE) == net.minecraft.world.level.block.state.properties.SlabType.BOTTOM))
					return false;
			}
			return !ler.apply(p.below()).isAir();
		};
		java.util.Set<BlockPos> visto = new java.util.HashSet<>(List.of(ini));
		ArrayDeque<BlockPos> fila = new ArrayDeque<>(visto);
		int alto = 0;
		while (!fila.isEmpty() && !visto.contains(fim)) {
			BlockPos a = fila.poll();
			alto = Math.max(alto, a.getY());
			for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL)
				for (int dy = -1; dy <= 1; dy++) {
					BlockPos n = a.relative(d).above(dy);
					if (Math.abs(n.getX()) < 15 && Math.abs(n.getZ()) < 15 && cabe.test(n) && (dy < 1 || ler.apply(a.above(2)).isAir()) && (dy > -1 || ler.apply(n.above(2)).isAir()) && visto.add(n))
						fila.add(n);
				}
		}
		helper.assertTrue(visto.contains(fim), "não se chega a pé ao gabinete do Governador (parou na altura " + alto + ")");
	}

	private static boolean portao(int x, int z) {
		for (int a : LayoutColonia.PORTOES)
			if (LayoutColonia.distRaio(x, z, a) <= 25)
				return true;
		return false;
	}

	/** Busca em largura a pé, subindo ou descendo no máximo um bloco por passo, a partir da praça. */
	private static void aPe(GameTestHelper helper, byte[] pe) {
		boolean[] visto = new boolean[pe.length];
		ArrayDeque<Integer> fila = new ArrayDeque<>();
		BlockPos praca = LayoutColonia.pontosRelativos().get("praca");
		int ini = (praca.getX() + R) * LADO + praca.getZ() + R;
		visto[ini] = true;
		fila.add(ini);
		while (!fila.isEmpty()) {
			int k = fila.poll(), x = k / LADO, z = k % LADO;
			for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				int nx = x + d[0], nz = z + d[1];
				if (nx < 0 || nz < 0 || nx >= LADO || nz >= LADO)
					continue;
				int nk = nx * LADO + nz;
				if (visto[nk] || pe[nk] == -128 || Math.abs(pe[nk] - pe[k]) > 1)
					continue;
				visto[nk] = true;
				fila.add(nk);
			}
		}
		List<String> isolados = new java.util.ArrayList<>();
		for (LayoutColonia.Edificio e : LayoutColonia.edificios()) {
			int[] f = e.frente(1);
			if (!visto[(f[0] + R) * LADO + f[1] + R])
				isolados.add(e.id());
			// ... e a porta: do lado de dentro também se chega (prédios e casas)
			if (e.tipo() == LayoutColonia.Tipo.CASA || e.tipo() == LayoutColonia.Tipo.PREDIO) {
				int[] dentro = e.frente(e.tipo() == LayoutColonia.Tipo.CASA ? -4 : -3);
				if (!visto[(dentro[0] + R) * LADO + dentro[1] + R])
					isolados.add("interior de " + e.id() + " (variante " + e.variante() + ")");
			}
		}
		for (var p : LayoutColonia.pontosRelativos().entrySet())
			if (p.getValue().getY() <= 3 && !p.getKey().equals("auxilio") && !p.getKey().equals("centro") && !visto[(p.getValue().getX() + R) * LADO + p.getValue().getZ() + R])
				isolados.add("ponto " + p.getKey());
		helper.assertTrue(isolados.isEmpty(), isolados.size() + " lugares sem caminho a pé: " + isolados.stream().limit(15).toList());
	}
}
