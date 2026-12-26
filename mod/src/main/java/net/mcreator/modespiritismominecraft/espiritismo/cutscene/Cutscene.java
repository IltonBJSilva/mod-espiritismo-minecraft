package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;

import org.jspecify.annotations.Nullable;

/** As cenas do jogo, na ordem em que costumam ser vividas. O roteiro de cada uma está em {@code client.Roteiros}. */
public enum Cutscene {
	ABERTURA("Uma nova vida", "O primeiro instante na Terra.", "Acontece ao começar um mundo novo.", Level.OVERWORLD),
	DESPERTAR("O despertar", "Abrir os olhos depois da passagem, entre mãos amigas.", "Acontece ao despertar em Nosso Lar.", Planos.NOSSO_LAR),
	CHEGADA("Nosso Lar", "A cidade vista pela primeira vez.", "Acontece ao sair para as ruas de Nosso Lar.", Planos.NOSSO_LAR),
	REENCONTRO("O reencontro", "Alguém que a saudade nunca esqueceu.", "Acontece em Nosso Lar, depois do acolhimento.", Planos.NOSSO_LAR),
	AEROBUS("Sobre os jardins", "A primeira viagem de aeróbus.", "Acontece na primeira viagem de aeróbus.", Planos.NOSSO_LAR),
	GABINETE("Degrau por degrau", "No gabinete do Governador, diante da Terra.", "Acontece no alto da Governadoria.", Planos.NOSSO_LAR),
	UMBRAL("A névoa", "A chegada ao Umbral, e uma luz ao longe.", "Acontece ao chegar ao Umbral.", Planos.UMBRAL),
	SOCORRO("Mãos estendidas", "Os samaritanos levam você ao Posto de Socorro.", "Acontece ao aceitar o socorro no Umbral.", Planos.UMBRAL),
	RENASCIMENTO("O véu", "Voltar à Terra para recomeçar.", "Acontece ao renascer na Terra.", Level.OVERWORLD),
	CIDADE("Milhares de janelas", "A primeira cidade grande.", "Acontece ao entrar numa cidade grande.", Level.OVERWORLD);

	public final String titulo, resumo, quando;
	public final ResourceKey<Level> plano;

	Cutscene(String titulo, String resumo, String quando, ResourceKey<Level> plano) {
		this.titulo = titulo;
		this.resumo = resumo;
		this.quando = quando;
		this.plano = plano;
	}

	/** Nome curto e estável: vai para os dados do jogador, a rede e as miniaturas. */
	public String id() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}

	@Nullable
	public static Cutscene de(String id) {
		for (Cutscene c : values())
			if (c.id().equals(id))
				return c;
		return null;
	}

	String marca() {
		return "cena:" + id();
	}
}
