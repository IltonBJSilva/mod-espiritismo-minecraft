package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Os trechos já escolhidos por um carro ou pedestre, emendados numa linha só e medidos em blocos desde o começo. */
final class Percurso {
	private record No(Vec3 p, double s, Trecho t) {
	}

	private final Vias vias;
	private final boolean calcada;
	private final List<No> nos = new ArrayList<>();
	private Trecho ultimo;
	private boolean acabou;

	Percurso(Vias vias, Trecho inicio, boolean calcada) {
		this.vias = vias;
		this.calcada = calcada;
		emendar(inicio);
	}

	private void emendar(Trecho t) {
		ultimo = t;
		for (Vec3 p : t.pontos()) {
			if (nos.isEmpty()) {
				nos.add(new No(p, 0, t));
				continue;
			}
			No u = nos.getLast();
			double d = u.p.distanceTo(p);
			if (d > 0.02)
				nos.add(new No(p, u.s + d, t));
		}
	}

	/** Escolhe trechos até cobrir a distância {@code ate}. */
	void garantir(ServerLevel level, double ate, RandomSource r) {
		for (int i = 0; i < 8 && !acabou && fim() < ate; i++) {
			Trecho t = vias.seguinte(level, ultimo, r, calcada);
			if (t == null || t.pontos().length < 2)
				acabou = true;
			else
				emendar(t);
		}
	}

	/** Esquece o que ficou para trás de {@code s}. */
	void esquecer(double s) {
		int n = 0;
		while (n < nos.size() - 2 && nos.get(n + 1).s < s)
			n++;
		if (n > 8)
			nos.subList(0, n).clear();
	}

	/** Depois de {@code s} há um trecho {@code id} que atravessa o quarteirão todo de uma vez? */
	boolean temInteiro(String id, double s) {
		for (int i = nos.size() - 1; i >= 0 && nos.get(i).s > s; i--)
			if (nos.get(i).t.id().equals(id) && nos.get(i).t.pontos().length > 40)
				return true;
		return false;
	}

	double fim() {
		return nos.getLast().s;
	}

	/** A rua acabou em {@link #fim()}. */
	boolean acabou() {
		return acabou;
	}

	/** Índice do nó em que termina o segmento que contém {@code s}. */
	private int indice(double s) {
		int a = 1, b = nos.size() - 1;
		while (a < b) {
			int m = a + b >>> 1;
			if (nos.get(m).s < s)
				a = m + 1;
			else
				b = m;
		}
		return Math.min(a, nos.size() - 1);
	}

	Vec3 ponto(double s) {
		if (nos.size() < 2)
			return nos.getFirst().p;
		int i = indice(s);
		No a = nos.get(i - 1), b = nos.get(i);
		return a.p.lerp(b.p, (s - a.s) / (b.s - a.s)); // fora das pontas, prolonga em linha reta
	}

	Trecho trecho(double s) {
		return nos.get(Math.min(indice(s), nos.size() - 1)).t;
	}

	/** Começo do primeiro cruzamento entre {@code de} e {@code ate}, ou -1. */
	double cruzamento(double de, double ate) {
		if (nos.size() < 2)
			return -1;
		for (int i = indice(de); i < nos.size() && nos.get(i - 1).s <= ate; i++)
			if (nos.get(i).t.cruzamento())
				return nos.get(i - 1).s;
		return -1;
	}

	/** Fim da sequência de trechos de cruzamento que passa por {@code s}. */
	double fimDoCruzamento(double s) {
		int i = indice(s + 0.05);
		while (i < nos.size() && nos.get(i).t.cruzamento())
			i++;
		return nos.get(i - 1).s;
	}
}
