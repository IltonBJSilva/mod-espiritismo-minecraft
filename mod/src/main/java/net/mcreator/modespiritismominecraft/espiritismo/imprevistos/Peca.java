package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import java.util.List;

/** Coisas que a cidade põe na rua num imprevisto. Medidas em blocos: metade da largura, metade do comprimento e altura. */
public enum Peca {
	CONE("rua_cone", 0.25, 0.25, 0.75), BARREIRA("rua_barreira", 1.5, 0.3, 1.2, true), PLACA("rua_placa", 0.75, 0.3, 1.75, true), BALIZADOR("rua_balizador", 0.25, 0.25, 1.35), ESCAVADEIRA("rua_esteira", 1.05, 1.45, 2.2, true),
	ROLO("rua_rolo", 0.9, 1.6, 2.4, true), PASSARELA("rua_passarela", 1, 1.5, 2.8), MONTE("rua_monte", 1, 0.9, 0.9, true), CANOS("rua_canos", 0.75, 1.35, 0.75, true), MARCA("rua_marca", 0.5, 0.5, 1.4),
	PARE_SIGA("rua_pare", 0.3, 0.3, 2.6), APOIO("rua_apoio", 0.9, 0.45, 1.3, true),
	// ---- falta de luz
	VELA("rua_vela", 0.16, 0.16, 0.55), LAMPIAO("rua_lampiao", 0.2, 0.2, 0.9), GERADOR("rua_gerador", 0.95, 0.5, 1.5, true), TRANSFORMADOR("rua_transformador", 0.8, 0.45, 1.95, true), CESTO("rua_cesto", 0.45, 0.45, 3.5),
	TERMICA("rua_termica", 0.4, 0.28, 0.65), ELEVADOR("rua_elevador", 0.92, 0.16, 2.5), CAMINHAO("caminhao_luz", 1.16, 3.75, 3.3, true);

	public final String modelo;
	public final double largura, comprimento, altura;
	/** Ninguém passa por dentro. */
	public final boolean solida;

	Peca(String modelo, double largura, double comprimento, double altura) {
		this(modelo, largura, comprimento, altura, false);
	}

	Peca(String modelo, double largura, double comprimento, double altura, boolean solida) {
		this.modelo = modelo;
		this.largura = largura;
		this.comprimento = comprimento;
		this.altura = altura;
		this.solida = solida;
	}

	/** Modelos de que a peça precisa para ser desenhada. */
	public List<String> modelos() {
		return switch (this) {
			case ESCAVADEIRA -> List.of("rua_esteira", "rua_torre", "rua_lanca", "rua_braco", "rua_cacamba");
			case ELEVADOR -> List.of("rua_elevador", "rua_elevador_aberto");
			case PARE_SIGA -> List.of("rua_pare", "rua_siga");
			default -> List.of(modelo);
		};
	}
}
