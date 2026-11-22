package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import net.mcreator.modespiritismominecraft.espiritismo.estado.Natureza;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;

/**
 * Aparência do personagem por estado (PROMPT V3 §5). Só os DADOS: o servidor calcula a partir do estado, da moral e
 * da perturbação e sincroniza o índice com quem vê o jogador; o cliente desenha uma camada por cima da skin original
 * (nunca a altera). A ordem é sincronizada: só acrescente valores NO FIM.
 */
public enum Aparencia {
	/** Encarnado ou em passagem: aparência normal, sem resíduos. */
	NORMAL(0F, 0F, false),
	/** Desencarnado em perturbação: palidez/acinzentamento (nunca monstruoso). */
	PERTURBADO(0.42F, 0F, false),
	/** Em acolhimento/tratamento: mais estável, ainda discreto. */
	EM_TRATAMENTO(0.28F, 0F, false),
	/** Em recuperação: cores voltando ao natural. */
	EM_RECUPERACAO(0.14F, 0F, false),
	/** Condição serena: luz suave. */
	SERENO(0F, 0.10F, false),
	/** Condição elevada: luminosidade serena um pouco maior e partículas raras. */
	ELEVADO(0F, 0.20F, true);

	/** Opacidade (0–1) do véu acinzentado sobre a skin (palidez/dessaturação controlada). */
	public final float veu;
	/** Intensidade (0–1) da luminosidade serena. */
	public final float brilho;
	/** Partículas leves e raras. */
	public final boolean particulas;

	Aparencia(float veu, float brilho, boolean particulas) {
		this.veu = veu;
		this.brilho = brilho;
		this.particulas = particulas;
	}

	public static Aparencia porIndice(int i) {
		Aparencia[] v = values();
		return i >= 0 && i < v.length ? v[i] : NORMAL;
	}

	/** Regra pura (§5.3). */
	public static Aparencia de(EstadoEspiritual estado, int moral, int perturbacao) {
		Natureza n = estado.natureza();
		if (n == Natureza.ENCARNADO || n == Natureza.EM_PASSAGEM)
			return NORMAL;
		if (perturbacao >= 50)
			return PERTURBADO;
		switch (estado) {
			case RECEM_DESENCARNADO, NO_UMBRAL_PERTURBADO, EM_RESGATE:
				return PERTURBADO;
			case EM_ACOLHIMENTO, EM_TRATAMENTO:
				return EM_TRATAMENTO;
			case NO_UMBRAL_ORIENTADO:
				return EM_RECUPERACAO;
			case EM_VISITA_ASSISTIDA:
				if (moral <= 25)
					return PERTURBADO; // pesadelo: desdobramento em ambiente afim
				break;
			default:
				break;
		}
		if (perturbacao > 25 || moral < 60)
			return EM_RECUPERACAO;
		if (moral >= 80 && perturbacao <= 10)
			return ELEVADO;
		return SERENO;
	}

	public String rotulo() {
		return switch (this) {
			case NORMAL -> "normal";
			case PERTURBADO -> "pálida (perturbação)";
			case EM_TRATAMENTO -> "em tratamento";
			case EM_RECUPERACAO -> "em recuperação";
			case SERENO -> "serena";
			case ELEVADO -> "luminosa e serena";
		};
	}
}
