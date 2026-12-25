package net.mcreator.modespiritismominecraft.espiritismo.som;

import java.util.EnumMap;
import java.util.Map;

/**
 * Decide, a cada tick, o que fazer com a única vaga de música do jogo. Classe pura (sem cliente), para ser testada:
 * quem toca de fato é o MusicManager do Minecraft, por isso nunca há duas músicas ao mesmo tempo.
 */
public final class Regente {
	/** Pausa entre duas faixas no mesmo lugar: 2 minutos ou pouco mais (o jogo sorteia a cada tick e fica com o menor; a opção "Frequência da música" pode encurtar). */
	public static final int PAUSA_MIN = 2400, PAUSA_MAX = 6000;
	/** Espera ao chegar a um lugar cuja música não tocou há pouco: uns 5 segundos. */
	public static final int ENTRADA_MIN = 100, ENTRADA_MAX = 200;
	/** Só troca depois de 3 s no lugar novo, e abaixa a música atual ao longo de 4 s. */
	public static final int FIRMEZA = 60, FADE = 80;
	/** Uma faixa ouvida há menos de 5 min não volta logo na entrada. */
	public static final int RECENTE = 6000;

	public enum Acao {
		/** Deixa a música do Minecraft em paz. */
		MINECRAFT,
		/** Mantém o que está tocando. */
		MANTER,
		/** Continua abaixando o volume: ver {@link #ganho()}. */
		ABAIXAR,
		/** O volume chegou a zero: pode trocar já. */
		TROCAR,
		/** Nada tocando: espera e começa a trilha desejada. */
		COMECAR
	}

	private Trilha candidata = Trilha.NENHUMA, desejada = Trilha.NENHUMA;
	private int firme, fade;
	private long tick;
	private final Map<Trilha, Long> ouvida = new EnumMap<>(Trilha.class);

	/**
	 * @param quer     trilha do lugar ({@link Trilha#NENHUMA} = música do Minecraft)
	 * @param tocando  trilha do mod que está tocando, ou null se for música do Minecraft ou silêncio
	 * @param haMusica há alguma música tocando?
	 */
	public Acao tick(Trilha quer, Trilha tocando, boolean haMusica) {
		tick++;
		if (quer != candidata) {
			candidata = quer;
			firme = 0;
		}
		if (++firme >= FIRMEZA)
			desejada = candidata;
		if (tocando != null)
			ouvida.put(tocando, tick);
		boolean certo = !haMusica || (desejada == Trilha.NENHUMA ? tocando == null : tocando == desejada);
		if (certo) {
			fade = Math.max(0, fade - 4); // se o jogador voltou no meio do fade, a música sobe de novo
			if (haMusica)
				return fade > 0 ? Acao.ABAIXAR : Acao.MANTER;
			fade = 0;
			return desejada == Trilha.NENHUMA ? Acao.MINECRAFT : Acao.COMECAR;
		}
		return ++fade >= FADE ? Acao.TROCAR : Acao.ABAIXAR;
	}

	public Trilha desejada() {
		return desejada;
	}

	/** Volume relativo da música atual (1 = normal). */
	public float ganho() {
		float x = 1F - Math.min(1F, fade / (float) FADE);
		return x * x;
	}

	/** Espera {mínima, máxima} antes de começar a trilha desejada. */
	public int[] espera() {
		Long q = ouvida.get(desejada);
		return q != null && tick - q < RECENTE ? new int[]{PAUSA_MIN, PAUSA_MAX} : new int[]{ENTRADA_MIN, ENTRADA_MAX};
	}

	public void esquecer() {
		candidata = desejada = Trilha.NENHUMA;
		firme = fade = 0;
	}
}
