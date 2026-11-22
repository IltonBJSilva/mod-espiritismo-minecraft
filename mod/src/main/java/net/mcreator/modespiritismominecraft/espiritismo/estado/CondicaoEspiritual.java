package net.mcreator.modespiritismominecraft.espiritismo.estado;

import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;

/**
 * Retrato das DIMENSÕES do estado do personagem (PROMPT V3 §4.1), calculado sob demanda a partir dos dados já
 * salvos (estado, moralidade, perturbação, fase de resgate). Nada aqui é uma barra visível nova: o jogo apresenta essas
 * dimensões por efeitos, diálogos e HUD contextual. A mediunidade é outra dimensão, independente (pacote
 * {@code mediunidade}), e NÃO depende da moral.
 *
 * @param natureza     encarnado / desdobrado / em passagem / desencarnado (§4.5)
 * @param estado       estado da máquina de estados
 * @param moral        condição moral (indicador lúdico 0–100, não medida do valor de ninguém)
 * @param perturbacao  desorientação momentânea 0–100
 * @param amparo       se há socorro oferecido ou em curso
 * @param recuperacao  quanto já se recuperou (0–100), interno
 * @param estabilidade capacidade de se orientar, conversar e ajudar (0–100), interno
 * @param afinidade    suscetibilidade narrativa a ambientes/companhias perturbadoras (0–100), interno
 * @param faixa        faixa de condição (§4.4)
 */
public record CondicaoEspiritual(Natureza natureza, EstadoEspiritual estado, int moral, int perturbacao, Amparo amparo, int recuperacao, int estabilidade,
		int afinidade, FaixaCondicao faixa) {

	public enum Amparo {
		NENHUM, OFERECIDO, EM_ATENDIMENTO
	}

	/** Moralidade até a qual o Espírito não entra sozinho em Nosso Lar (mesmo limiar do Umbral). */
	public static final int MORAL_SEM_AUTONOMIA = Planos.LIMIAR_UMBRAL;
	/** Moralidade a partir da qual há autonomia plena (mesmo limiar de chegada a Nosso Lar). */
	public static final int MORAL_AUTONOMIA_PLENA = Planos.LIMIAR_NOSSO_LAR;
	public static final int PERTURBACAO_PASSAGEIRA = 25;
	public static final int PERTURBACAO_ACOLHIMENTO = 50;
	public static final int PERTURBACAO_FORTE = 70;

	/** Faixa de condição (§4.4). Regra pura. */
	public static FaixaCondicao faixa(EstadoEspiritual estado, int moral, int perturbacao) {
		if (perturbacao >= PERTURBACAO_FORTE || estado == EstadoEspiritual.NO_UMBRAL_PERTURBADO && moral <= Moralidade.BAIXA)
			return FaixaCondicao.FORTE_DESORIENTACAO;
		if (estado.precisaDeCuidado() || perturbacao >= PERTURBACAO_ACOLHIMENTO || moral <= MORAL_SEM_AUTONOMIA)
			return FaixaCondicao.DEMANDA_ACOLHIMENTO;
		if (perturbacao > PERTURBACAO_PASSAGEIRA)
			return FaixaCondicao.PERTURBACAO_PASSAGEIRA;
		if (moral < MORAL_AUTONOMIA_PLENA)
			return FaixaCondicao.AUTONOMIA_COM_CAUTELA;
		return FaixaCondicao.AUTONOMIA;
	}

	/** Calcula todas as dimensões. Regra pura (testável sem jogador). {@code faseResgate}: 0 nenhum, 1–2 oferta, 3 acompanhando. */
	public static CondicaoEspiritual calcular(EstadoEspiritual estado, int moral, int perturbacao, int faseResgate) {
		moral = Math.clamp(moral, 0, 100);
		perturbacao = Math.clamp(perturbacao, 0, 100);
		Amparo amparo = estado.amparado() || faseResgate >= 3 ? Amparo.EM_ATENDIMENTO : faseResgate > 0 ? Amparo.OFERECIDO : Amparo.NENHUM;
		int base = switch (estado) {
			case ENCARNADO_ESTAVEL, REENCARNANDO -> 100;
			case ENCARNADO_PERTURBADO -> 70;
			case EM_VISITA_ASSISTIDA -> 85;
			case DESENCARNANDO, RECEM_DESENCARNADO -> 10;
			case NO_UMBRAL_PERTURBADO -> 15;
			case EM_RESGATE -> 25;
			case EM_ACOLHIMENTO -> 40;
			case NO_UMBRAL_ORIENTADO -> 50;
			case EM_TRATAMENTO -> 55;
			case EM_NOSSO_LAR -> 80;
			case PRONTO_PARA_REENCARNAR -> 90;
		};
		int recuperacao = Math.clamp(base - perturbacao / 4, 0, 100);
		int estabilidade = Math.clamp(100 - perturbacao - (estado.precisaDeCuidado() ? 20 : 0), 0, 100);
		int afinidade = Math.clamp((60 - moral) + perturbacao / 4, 0, 100);
		return new CondicaoEspiritual(estado.natureza(), estado, moral, perturbacao, amparo, recuperacao, estabilidade, afinidade, faixa(estado, moral, perturbacao));
	}

	/** Condição atual do jogador (servidor ou cliente do próprio dono, onde os dados são sincronizados). */
	public static CondicaoEspiritual de(Player player) {
		return calcular(Estados.get(player), Moralidade.get(player), player.getData(RegistroDimensao.PERTURBACAO), player.getData(RegistroDimensao.RESGATE_FASE));
	}

	/** Desencarnado em condição de ir/estar em Nosso Lar POR CONTA PRÓPRIA (§4.3). Encarnados nunca (só desdobramento assistido). */
	public boolean entradaAutonomaNossoLar() {
		return natureza == Natureza.DESENCARNADO && faixa.permiteEntradaAutonoma();
	}
}
