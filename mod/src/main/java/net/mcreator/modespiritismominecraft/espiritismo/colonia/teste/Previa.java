package net.mcreator.modespiritismominecraft.espiritismo.colonia.teste;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.RegistroColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Cidade;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.stream.IntStream;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.io.File;
import java.awt.image.BufferedImage;

/**
 * Prévias em PNG a partir do desenho em memória, para ver a cidade sem abrir o jogo (só quando
 * {@code -Despiritismo.colonia.previa=<pasta>} é passado): mapa de cima, bloco a bloco, e vistas isométricas.
 */
public final class Previa {
	private Previa() {
	}

	private static int cor(Cidade.Quadra q, BlockPos p, BlockState s) {
		if (s.isAir() || s.is(Blocks.LIGHT))
			return -1;
		if (s.is(Blocks.WATER))
			return 0x46c3d6;
		if (s.is(Blocks.GRASS_BLOCK))
			return 0x7fbf68;
		if (s.is(RegistroColonia.FOLHAS_LILASES.get()))
			return 0xc59ae6;
		if (s.is(RegistroColonia.FOLHAS_ALARANJADAS.get()))
			return 0xf0a23c;
		if (s.is(Blocks.CHERRY_LEAVES))
			return 0xf3b8d2;
		MapColor m = s.getMapColor(q, p);
		return m == MapColor.NONE ? 0xcfe9f5 : m.col;
	}

	private static int tom(int rgb, double f) {
		int r = (int) Math.clamp(((rgb >> 16) & 255) * f, 0, 255), g = (int) Math.clamp(((rgb >> 8) & 255) * f, 0, 255), b = (int) Math.clamp((rgb & 255) * f, 0, 255);
		return (r << 16) | (g << 8) | b;
	}

	static void tudo(File pasta) {
		mapa(new File(pasta, "mapa.png"));
		iso(0, 0, 62, 0, 120, new File(pasta, "iso_governadoria.png"));
		for (String id : new String[]{"regeneracao", "auxilio", "comunicacao", "esclarecimento", "elevacao", "uniao_divina", "hospital", "mirante_terra", "cascata", "pavilhao_saber", "tunel_glicinias",
				"estacao_aerobus"}) {
			LayoutColonia.Edificio e = LayoutColonia.edificio(id);
			iso(e.cx(), e.cz(), Math.max(e.largX(), e.profZ()) / 2 + 9, 0, id.startsWith("mirante") ? 50 : 48, new File(pasta, "iso_" + id + ".png"));
		}
		int[] g = LayoutColonia.polar(90, LayoutColonia.R_MURO);
		iso(g[0], g[1], 40, 0, 52, new File(pasta, "iso_portao_sul.png"));
		int[] b = LayoutColonia.polar(250, 612);
		iso(b[0], b[1], 60, 0, 20, new File(pasta, "iso_bairro.png"));
		int[] p = LayoutColonia.local(60, 330, 40);
		iso(p[0], p[1], 60, 0, 40, new File(pasta, "iso_quarteirao.png"));
		int[] c = LayoutColonia.local(30, 450, 150);
		iso(c[0], c[1], 60, 0, 24, new File(pasta, "iso_encosta.png"));
		iso(60, 420, 70, -3, 24, new File(pasta, "iso_lago.png"));
	}

	private static void mapa(File arquivo) {
		int R = LayoutColonia.R_MARGEM, n = 2 * R + 1;
		int[] px = new int[n * n];
		IntStream.rangeClosed(-R >> 4, R >> 4).parallel().forEach(cx -> {
			BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
			for (int cz = -R >> 4; cz <= R >> 4; cz++) {
				Cidade.Quadra q = Cidade.quadra(cx * 16, cz * 16);
				for (int lx = 0; lx < 16; lx++)
					for (int lz = 0; lz < 16; lz++) {
						int x = cx * 16 + lx, z = cz * 16 + lz;
						if (Math.abs(x) > R || Math.abs(z) > R)
							continue;
						int rgb = 0x7fbf68, y = 125;
						if (LayoutColonia.raio(x, z) > LayoutColonia.R_PLANO)
							y = 0;
						else
							for (; y > -8; y--) {
								int c = cor(q, m.set(x, y, z), q.ler(lx, y, lz));
								if (c >= 0) {
									rgb = c;
									break;
								}
							}
						px[(z + R) * n + x + R] = tom(rgb, 0.8 + Math.clamp(y / 90.0, -0.05, 0.32));
					}
			}
		});
		BufferedImage im = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
		im.setRGB(0, 0, n, n, px, 0, n);
		salvar(im, arquivo);
	}

	/** Vista isométrica (olhando do sudeste para o noroeste) da caixa em volta de (cx, cz). */
	private static void iso(int cx, int cz, int raio, int y0, int y1, File arquivo) {
		int n = 2 * raio + 1, alt = y1 - y0 + 1, larg = (2 * n + 2) * 2, altura = 2 * n + alt * 2 + 8;
		BufferedImage im = new BufferedImage(larg, altura, BufferedImage.TYPE_INT_RGB);
		for (int i = 0; i < larg; i++)
			for (int k = 0; k < altura; k++)
				im.setRGB(i, k, 0x9fc4e8);
		Map<Long, Cidade.Quadra> quadras = new ConcurrentHashMap<>();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int s = 0; s <= 2 * (n - 1); s++)
			for (int ix = Math.max(0, s - (n - 1)); ix <= Math.min(n - 1, s); ix++) {
				int iz = s - ix, x = cx - raio + ix, z = cz - raio + iz;
				Cidade.Quadra q = quadras.computeIfAbsent(BlockPos.asLong(x >> 4, 0, z >> 4), k -> Cidade.quadra(x >> 4 << 4, z >> 4 << 4));
				for (int iy = 0; iy < alt; iy++) {
					int c = cor(q, m.set(x, y0 + iy, z), q.ler(x & 15, y0 + iy, z & 15));
					if (c < 0)
						continue;
					int px = (ix - iz + n) * 2, py = ix + iz + (alt - iy) * 2;
					pinta(im, px, py - 1, 4, 1, tom(c, 1.12));
					pinta(im, px, py, 4, 1, c);
					pinta(im, px, py + 1, 2, 2, tom(c, 0.72));
					pinta(im, px + 2, py + 1, 2, 2, tom(c, 0.86));
				}
			}
		salvar(im, arquivo);
	}

	private static void pinta(BufferedImage im, int x, int y, int w, int h, int rgb) {
		for (int i = x; i < x + w; i++)
			for (int k = y; k < y + h; k++)
				if (i >= 0 && k >= 0 && i < im.getWidth() && k < im.getHeight())
					im.setRGB(i, k, rgb);
	}

	private static void salvar(BufferedImage im, File arquivo) {
		try {
			arquivo.getParentFile().mkdirs();
			javax.imageio.ImageIO.write(im, "png", arquivo);
			ModEspiritismoMinecraftMod.LOGGER.info("[Colonia][previa] {}", arquivo);
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("[Colonia][previa] falhou: {}", e.toString());
		}
	}
}
