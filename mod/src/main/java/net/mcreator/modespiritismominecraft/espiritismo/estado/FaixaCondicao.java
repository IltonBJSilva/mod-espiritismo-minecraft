package net.mcreator.modespiritismominecraft.espiritismo.estado;

/**
 * Faixas de condição (PROMPT V3 §4.4). Não são notas morais: descrevem de que APOIO o personagem precisa agora.
 * A ordem vai da maior autonomia à maior necessidade de amparo (use {@link #ordinal()} para comparar).
 */
public enum FaixaCondicao {
	AUTONOMIA("Autonomia", "Você tem clareza para circular e ajudar. Siga com atenção e humildade."),
	AUTONOMIA_COM_CAUTELA("Autonomia com cautela", "Você pode circular, mas convém não se afastar das áreas seguras sem companhia. Um mentor ou mensageiro pode acompanhar você."),
	PERTURBACAO_PASSAGEIRA("Perturbação passageira", "Sua mente está agitada agora. Isso passa: respire, ore (tecla B) ou converse com alguém."),
	DEMANDA_ACOLHIMENTO("Precisa de acolhimento", "Este é um momento de receber cuidado. Aceitar ajuda não é fraqueza: é o primeiro passo da recuperação."),
	FORTE_DESORIENTACAO("Forte desorientação", "Tudo parece confuso. Você não está sozinho: peça socorro (tecla H) ou faça uma prece simples (tecla B).");

	public final String rotulo;
	/** Orientação acolhedora (comunica necessidade de apoio, nunca condenação — §4.3). */
	public final String orientacao;

	FaixaCondicao(String rotulo, String orientacao) {
		this.rotulo = rotulo;
		this.orientacao = orientacao;
	}

	/** Pode entrar/circular por conta própria em Nosso Lar (§4.3). */
	public boolean permiteEntradaAutonoma() {
		return this == AUTONOMIA || this == AUTONOMIA_COM_CAUTELA;
	}

	/** Regra para sair de Nosso Lar (§4.4). */
	public RegraSaida regraSaida() {
		return switch (this) {
			case AUTONOMIA -> RegraSaida.LIVRE;
			case AUTONOMIA_COM_CAUTELA, PERTURBACAO_PASSAGEIRA -> RegraSaida.AVISAR_E_OFERECER_ACOMPANHAMENTO;
			default -> RegraSaida.SO_ACOMPANHADO;
		};
	}

	/** O que acontece quando o jogador tenta sair da colônia (o jogo não prende ninguém: avisa e oferece companhia). */
	public enum RegraSaida {
		/** Sai sem risco de desorientação. */
		LIVRE,
		/** Aviso claro + oferta de mentor/mensageiro; sair sozinho traz risco de desorientação. */
		AVISAR_E_OFERECER_ACOMPANHAMENTO,
		/** Recomendado sair só acompanhado; sozinho, a desorientação é provável (sempre com caminho de volta). */
		SO_ACOMPANHADO
	}
}
