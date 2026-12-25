package net.mcreator.modespiritismominecraft.espiritismo.aparencia;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Function;

/** Composição pura das camadas (sem nada do cliente: testável no servidor). Pixels ARGB, 64x64. */
public final class Compositor {
	private Compositor() {
	}

	public static final int LADO = 64;

	/** Uma camada: arquivo (sem ".png") em textures/pessoas/ e cor RGB que multiplica (0xFFFFFF = como está). */
	public record Camada(String arquivo, int cor) {
	}

	/** Camadas na ordem de pintura, de baixo para cima. */
	public static List<Camada> camadas(Aparencia a) {
		List<Camada> l = new ArrayList<>();
		String sexo = a.mulher() ? "f" : "m", roupa = "roupa_" + a.nomeEstilo() + "_" + a.roupa();
		int cabelo = Aparencia.CABELOS[a.corCabelo()];
		l.add(new Camada("pele_" + sexo, Aparencia.PELES[a.pele()]));
		l.add(new Camada("rosto_" + a.rosto(), 0xFFFFFF));
		l.add(new Camada("iris", Aparencia.IRIS[a.iris()]));
		if (a.idade() >= 58)
			l.add(new Camada("rugas", 0xFFFFFF));
		l.add(new Camada(roupa + "_a", Aparencia.TECIDOS[a.corA()]));
		l.add(new Camada(roupa + "_b", Aparencia.TECIDOS[a.corB()]));
		if (a.barba() != Aparencia.SEM_BARBA)
			l.add(new Camada("barba_" + a.barba(), cabelo));
		if (a.cabelo() != Aparencia.CARECA)
			l.add(new Camada("cabelo_" + sexo + "_" + a.cabelo(), cabelo));
		if (a.acessorio() != Aparencia.SEM_ACESSORIO)
			l.add(new Camada("acessorio_" + a.acessorio(), 0xFFFFFF));
		return l;
	}

	/** Todos os arquivos do contrato (para conferir se a arte está completa). */
	public static List<String> arquivos() {
		List<String> l = new ArrayList<>(List.of("pele_m", "pele_f", "iris", "rugas"));
		for (int i = 0; i < 8; i++)
			l.add("rosto_" + i);
		for (int i = 0; i < 10; i++) {
			l.add("cabelo_m_" + i);
			l.add("cabelo_f_" + i);
		}
		for (int i = 0; i < 4; i++) {
			l.add("barba_" + i);
			for (String e : Aparencia.ESTILOS) {
				l.add("roupa_" + e + "_" + i + "_a");
				l.add("roupa_" + e + "_" + i + "_b");
			}
		}
		for (int i = 0; i < 6; i++)
			l.add("acessorio_" + i);
		return l;
	}

	/** Compõe a skin. {@code fonte}: arquivo → pixels (null = camada ausente, ignorada). Devolve null se faltar a pele. */
	public static int[] compor(Aparencia a, Function<String, int[]> fonte) {
		int[] r = new int[LADO * LADO];
		boolean primeira = true;
		for (Camada c : camadas(a)) {
			int[] p = fonte.apply(c.arquivo());
			if (p == null) {
				if (primeira)
					return null;
				continue;
			}
			primeira = false;
			for (int i = 0; i < r.length; i++)
				r[i] = sobre(tingir(p[i], c.cor()), r[i]);
		}
		return r;
	}

	static int tingir(int argb, int cor) {
		if (cor == 0xFFFFFF)
			return argb;
		int r = (argb >> 16 & 255) * (cor >> 16 & 255) / 255, g = (argb >> 8 & 255) * (cor >> 8 & 255) / 255, b = (argb & 255) * (cor & 255) / 255;
		return argb & 0xFF000000 | r << 16 | g << 8 | b;
	}

	static int sobre(int cima, int baixo) {
		int a = cima >>> 24;
		if (a == 255 || baixo >>> 24 == 0)
			return a == 0 ? baixo : cima;
		if (a == 0)
			return baixo;
		int ab = baixo >>> 24, ar = a + ab * (255 - a) / 255, r = 0;
		for (int d = 0; d <= 16; d += 8) {
			int c = ((cima >> d & 255) * a + (baixo >> d & 255) * ab * (255 - a) / 255) / ar;
			r |= Math.min(255, c) << d;
		}
		return ar << 24 | r;
	}
}
