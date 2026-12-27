package net.mcreator.modespiritismominecraft.espiritismo.gps;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

/** Assuntos do GPS: por eles se filtra a lista, e cada um tem a sua cor no mapa. */
public enum Tipo {
	SAUDE("Saúde", 0xFFE0605A), ESPIRITA("Casas espíritas", 0xFF8A6FD0), COMPRAS("Compras", 0xFFE39A3B), SERVICOS("Serviços", 0xFF4F86C6), LAZER("Lazer", 0xFF4FA866), AJUDA("Solidariedade",
			0xFFD9709F), CIDADES("Cidades", 0xFF6B7688), CONHECIDOS("Já visitados", 0xFFB08B3C), TRANSPORTE("Transporte", 0xFF2E8FA8);

	public final String nome;
	public final int cor;

	Tipo(String nome, int cor) {
		this.nome = nome;
		this.cor = cor;
	}

	/** Assunto do prédio, ou null se ele não entra na lista (moradias, estacionamentos). */
	public static Tipo de(Modelo m) {
		return switch (m) {
			case HOSPITAL_GERAL, HOSPITAL, POSTO_SAUDE -> SAUDE;
			case CENTRO_URBANO, CENTRO_BAIRRO, CENTRO_CIDADE, FEDERACAO, LIVRARIA_ESPIRITA -> ESPIRITA;
			case MERCADO, GALERIA, HOSPEDARIA, OFICINA, SOBRADO_LOJA -> COMPRAS;
			case PREFEITURA, ESCOLINHA, ESCOLA, ESCOLA_GRANDE, CRECHE, BIBLIOTECA, BIBLIOTECA_CENTRAL -> SERVICOS;
			case RODOVIARIA -> TRANSPORTE;
			case PARQUE, PRACA, PRACINHA, TEATRO -> LAZER;
			case CASA_DA_SOPA, LAR_DE_IDOSOS, CENTRO_COMUNITARIO, HORTA -> AJUDA;
			default -> null;
		};
	}

	public static String nome(Modelo m) {
		return switch (m) {
			case HOSPITAL_GERAL, HOSPITAL -> "Hospital";
			case POSTO_SAUDE -> "Posto de saúde";
			case CENTRO_URBANO, CENTRO_CIDADE -> "Centro Espírita";
			case CENTRO_BAIRRO -> "Centro Espírita do bairro";
			case FEDERACAO -> "Federação espírita";
			case LIVRARIA_ESPIRITA -> "Livraria espírita";
			case MERCADO -> "Mercado";
			case GALERIA -> "Galeria de lojas";
			case HOSPEDARIA -> "Hospedaria";
			case OFICINA -> "Oficina e automóveis";
			case SOBRADO_LOJA -> "Loja";
			case PREFEITURA -> "Prefeitura";
			case RODOVIARIA -> "Rodoviária";
			case ESCOLINHA, ESCOLA, ESCOLA_GRANDE -> "Escola";
			case CRECHE -> "Creche";
			case BIBLIOTECA, BIBLIOTECA_CENTRAL -> "Biblioteca";
			case PARQUE -> "Parque";
			case PRACA, PRACINHA -> "Praça";
			case TEATRO -> "Teatro";
			case CASA_DA_SOPA -> "Casa da Sopa";
			case LAR_DE_IDOSOS -> "Lar de Idosos";
			case CENTRO_COMUNITARIO -> "Centro comunitário";
			case HORTA -> "Horta";
			default -> "Prédio";
		};
	}
}
