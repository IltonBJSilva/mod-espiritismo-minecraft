package net.mcreator.modespiritismominecraft.espiritismo.colonia.teste;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.io.File;
import java.awt.image.BufferedImage;

/**
 * Prévias em PNG da cidade construída (só para validação visual sem cliente; usadas pelo teste pesado quando
 * {@code -Despiritismo.colonia.previa=<pasta>} é passado): mapa visto de cima e vistas isométricas.
 */
public final class PreviaMundo {
	private PreviaMundo() {
	}

	/** Mapa e vista isométrica de uma construção qualquer (usado também pelos testes dos postos do Umbral). */
	public static void gerar(ServerLevel level, BlockPos centro, int raio, int altura, File pasta, String nome) {
		mapa(level, centro, raio, 8, new File(pasta, nome + "_mapa.png"));
		isometrica(level, centro, raio, -3, altura, new File(pasta, nome + "_iso.png"));
	}

	private static int cor(ServerLevel level, BlockPos p, BlockState s) {
		MapColor m = s.getMapColor(level, p);
		if (m == MapColor.NONE)
			return s.isAir() ? -1 : 0xdfe8f0; // vidro comum e afins
		return m.col;
	}

	private static int tom(int rgb, double f) {
		int r = (int) Math.clamp(((rgb >> 16) & 255) * f, 0, 255), g = (int) Math.clamp(((rgb >> 8) & 255) * f, 0, 255), b = (int) Math.clamp((rgb & 255) * f, 0, 255);
		return (r << 16) | (g << 8) | b;
	}

	/** Mapa de cima: uma coluna = {@code escala} pixels; o tom varia com a altura. */
	static void mapa(ServerLevel level, BlockPos centro, int raio, int escala, File arquivo) {
		int lado = (2 * raio + 1) * escala;
		BufferedImage im = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_RGB);
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int dx = -raio; dx <= raio; dx++)
			for (int dz = -raio; dz <= raio; dz++) {
				int x = centro.getX() + dx, z = centro.getZ() + dz;
				level.getChunk(x >> 4, z >> 4);
				int rgb = 0x202020, y = Math.min(level.getMaxY(), centro.getY() + 70);
				for (; y > centro.getY() - 8; y--) {
					m.set(x, y, z);
					int c = cor(level, m, level.getBlockState(m));
					if (c >= 0) {
						rgb = c;
						break;
					}
				}
				double f = 0.72 + Math.clamp((y - centro.getY()) / 50.0, -0.1, 0.5);
				int t = tom(rgb, f);
				for (int i = 0; i < escala; i++)
					for (int k = 0; k < escala; k++)
						im.setRGB((dx + raio) * escala + i, (dz + raio) * escala + k, t);
			}
		salvar(im, arquivo);
	}

	/**
	 * Vista isométrica (olhando do sudeste para o noroeste) da caixa em volta de {@code centro}: meia-largura
	 * {@code raio}, alturas de {@code y0} a {@code y1} relativas ao centro.
	 */
	static void isometrica(ServerLevel level, BlockPos centro, int raio, int y0, int y1, File arquivo) {
		int n = 2 * raio + 1, alt = y1 - y0 + 1;
		int larg = (2 * n + 2) * 2, altura = (n + n) + alt * 2 + 8;
		BufferedImage im = new BufferedImage(larg, altura, BufferedImage.TYPE_INT_RGB);
		for (int i = 0; i < larg; i++)
			for (int k = 0; k < altura; k++)
				im.setRGB(i, k, 0x9fc4e8);
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		// ordem do pintor: do fundo (noroeste) para a frente (sudeste), de baixo para cima
		for (int s = 0; s <= 2 * (n - 1); s++)
			for (int ix = Math.max(0, s - (n - 1)); ix <= Math.min(n - 1, s); ix++) {
				int iz = s - ix;
				int x = centro.getX() - raio + ix, z = centro.getZ() - raio + iz;
				level.getChunk(x >> 4, z >> 4);
				for (int iy = 0; iy < alt; iy++) {
					m.set(x, centro.getY() + y0 + iy, z);
					BlockState st = level.getBlockState(m);
					int c = cor(level, m, st);
					if (c < 0)
						continue;
					int px = (ix - iz + n) * 2, py = altura - 6 - (2 * (n - 1) - (ix + iz)) - iy * 2 - (n > 0 ? 0 : 0);
					py = (ix + iz) + (alt - iy) * 2;
					pinta(im, px, py - 1, 4, 1, tom(c, 1.12));
					pinta(im, px, py, 4, 1, tom(c, 1.0));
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
