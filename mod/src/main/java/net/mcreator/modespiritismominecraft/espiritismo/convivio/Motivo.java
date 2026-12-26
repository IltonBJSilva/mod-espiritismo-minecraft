package net.mcreator.modespiritismominecraft.espiritismo.convivio;

/** Por que alguém atravessou a rua para falar com o jogador. */
public enum Motivo {
	CUMPRIMENTO("Ei! Que bom te ver!"), PEDIDO("Oi! Você tem um minutinho?"), CONVITE("Espera! Tenho um convite para você."), APRESENTAR("Vem cá, quero te apresentar alguém!"), GRATIDAO("É você! Eu estava te procurando."),
	PROMESSA("Você veio! Eu estava te esperando.");

	/** O que diz ao chegar. */
	public final String chamado;

	Motivo(String chamado) {
		this.chamado = chamado;
	}
}
