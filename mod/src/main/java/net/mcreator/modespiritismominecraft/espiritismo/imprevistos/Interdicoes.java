package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import net.minecraft.core.Direction;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ruas com alguma restrição agora, pelo identificador da faixa ({@code c:rx:rz:i:j:d}). O trânsito pergunta aqui por onde passar;
 * quem interdita são as obras. Nada disto é salvo: as obras salvas refazem a lista quando o mundo abre.
 */
public final class Interdicoes {
	/** LIVRE; a obra está nesta faixa; a obra está na faixa de lá; ninguém deve entrar. */
	public static final int LIVRE = 0, NESTA = 1, NA_OUTRA = 2, FECHADA = 3;
	/** Avanço (blocos a partir do cruzamento) em que se espera a vez, em que o desvio termina de entrar e em que começa a voltar. */
	public static final double PARE = 17, ENTRA = 25, SAI = 39, FIM = 47, LADO = -2;
	/** Revezamento: cada sentido passa por {@link #ABERTO} ticks; {@link #LIMPA} é o tempo de esvaziar o trecho. */
	public static final int ABERTO = 110, LIMPA = 100, CICLO = 2 * (ABERTO + LIMPA);

	private static final Map<String, Integer> VIAS = new ConcurrentHashMap<>();

	private Interdicoes() {
	}

	public static String id(Urbanismo u, int i, int j, Direction d) {
		return "c:" + u.cidade.rx() + ":" + u.cidade.rz() + ":" + i + ":" + j + ":" + d.get2DDataValue();
	}

	/** A mesma rua no outro sentido. */
	public static String contraria(Urbanismo u, int i, int j, Direction d) {
		return id(u, i + d.getStepX(), j + d.getStepZ(), d.getOpposite());
	}

	/** Restrição da faixa {@code id}: uma das constantes acima. */
	public static int tipo(String id) {
		return VIAS.isEmpty() ? LIVRE : VIAS.getOrDefault(id, LIVRE);
	}

	/** A obra ocupa a faixa que sai do cruzamento (i, j) na direção d; {@code fechada}: a rua inteira. */
	public static void por(Urbanismo u, int i, int j, Direction d, boolean fechada) {
		VIAS.put(id(u, i, j, d), fechada ? FECHADA : NESTA);
		VIAS.put(contraria(u, i, j, d), fechada ? FECHADA : NA_OUTRA);
	}

	public static void tirar(Urbanismo u, int i, int j, Direction d) {
		VIAS.remove(id(u, i, j, d));
		VIAS.remove(contraria(u, i, j, d));
	}

	static void limpar() {
		VIAS.clear();
	}

	/** De quem é a vez no revezamento. */
	public static boolean aberta(long tempo, int tipo) {
		long k = Math.floorMod(tempo, (long) CICLO);
		return tipo == FECHADA || (tipo == NESTA ? k < ABERTO : k >= CICLO / 2 && k < CICLO / 2 + ABERTO);
	}

	/** Para que lado o carro vai no avanço {@code a}: 2,5 é a faixa da direita. */
	public static double lado(int tipo, double a) {
		if (tipo == NA_OUTRA)
			return 2.5;
		double t = a < ENTRA ? (a - PARE) / (ENTRA - PARE) : a > SAI ? (FIM - a) / (FIM - SAI) : 1;
		t = Math.clamp(t, 0, 1);
		return 2.5 + (LADO - 2.5) * t * t * (3 - 2 * t);
	}
}
