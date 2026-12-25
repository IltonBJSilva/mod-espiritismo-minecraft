import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

/** Exporta o traçado (sem abrir o jogo) para previa_cidade.py: chao.bin (uma linha por x), edificios.csv, pontos.csv. */
public class DumpTracado {
	public static void main(String[] a) throws Exception {
		Path d = Path.of(a[0]);
		Files.createDirectories(d);
		int R = LayoutColonia.R_MARGEM, n = 2 * R + 1;
		long t0 = System.currentTimeMillis();
		byte[] b = new byte[n * n], rel = new byte[n * n];
		for (int x = -R; x <= R; x++)
			for (int z = -R; z <= R; z++) {
				b[(z + R) * n + x + R] = (byte) LayoutColonia.chao(x, z).ordinal();
			}
		long t1 = System.currentTimeMillis();
		int total = LayoutColonia.edificios().size();
		long t2 = System.currentTimeMillis();
		for (int x = -R; x <= R; x++)
			for (int z = -R; z <= R; z++)
				rel[(z + R) * n + x + R] = (byte) LayoutColonia.relevo(x, z);
		Files.write(d.resolve("chao.bin"), b);
		Files.write(d.resolve("relevo.bin"), rel);
		try (PrintWriter w = new PrintWriter(d.resolve("edificios.csv").toFile(), "UTF-8")) {
			for (var e : LayoutColonia.edificios())
				w.println(e.id() + "," + e.tipo() + "," + e.x0() + "," + e.z0() + "," + e.x1() + "," + e.z1() + "," + e.porta() + "," + (e.setor() == null ? "" : e.setor()) + "," + e.variante());
		}
		try (PrintWriter w = new PrintWriter(d.resolve("pontos.csv").toFile(), "UTF-8")) {
			LayoutColonia.pontosRelativos().forEach((k, p) -> w.println(k + "," + p.getX() + "," + p.getY() + "," + p.getZ()));
		}
		java.util.Map<Object, Integer> c = new java.util.TreeMap<>(java.util.Comparator.comparing(Object::toString));
		LayoutColonia.edificios().forEach(e -> c.merge(e.tipo(), 1, Integer::sum));
		System.out.println("chao " + (t1 - t0) + " ms, edificios " + (t2 - t1) + " ms, total " + total + " " + c + ", colinas " + LayoutColonia.colinas().size());
	}
}
