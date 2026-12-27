package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import java.util.EnumSet;
import java.util.Set;

/**
 * Perfis de nascimento (PROMPT V3 §8.3 e §9). Escolhido UMA vez (tela de perfil) ou sorteado de forma determinística
 * (sem reroll). A ausência de mediunidade ostensiva não impede nada no jogo: estudo, caridade, prece e convivência
 * estão abertos a todos. A ORDEM é salva: só acrescente valores NO FIM.
 */
public enum PerfilMediunico {
	SEM_OSTENSIVA("Sem mediunidade ostensiva", "Como a maioria das pessoas. Participa de tudo pelo estudo, pela caridade e pela prece.",
			"Nada do mundo espiritual: nenhum vulto, voz ou sensação.",
			"Bons ou maus pensamentos podem vir de fora, mas parecem seus, e a escolha é sempre sua.", "O Livro dos Espíritos, q. 459 e 461",
			EnumSet.noneOf(Faculdade.class), 50),
	VIDENCIA("Predisposição à vidência", "Vê Espíritos próximos. Ver não é saber: é preciso discernimento.",
			"Vê a figura, os gestos e a expressão dos Espíritos que estão por perto.",
			"Não ouve o que dizem: os lábios se movem sem som.", "O Livro dos Médiuns, itens 167 a 171",
			EnumSet.of(Faculdade.VIDENCIA), 12),
	AUDIENCIA("Predisposição à audiência", "Ouve a voz dos Espíritos próximos e pode conversar com eles.",
			"Ouve a voz dos Espíritos que estão por perto. Agache e fique em silêncio para escutar e responder.",
			"Não vê ninguém: a voz vem do vazio.", "O Livro dos Médiuns, item 165",
			EnumSet.of(Faculdade.AUDIENCIA), 11),
	INTUITIVO("Sensibilidade", "Sente presenças e tem mais pressentimentos.",
			"Sente que há uma presença: impressão suave se ela é boa, angustiosa se não é.",
			"Não vê, não ouve e não sabe quem é nem onde está.", "O Livro dos Médiuns, itens 164 e 184",
			EnumSet.of(Faculdade.INTUICAO, Faculdade.SENSIBILIDADE), 13),
	ESCREVENTE("Predisposição à psicografia", "Pode escrever mensagens, com calma e estudo (tecla V no caminho de Médium).",
			"Recebe mensagens pela escrita, em estudo ou reunião.",
			"No dia a dia não vê, não ouve e não sente Espíritos.", "O Livro dos Médiuns, itens 178 a 181",
			EnumSet.of(Faculdade.PSICOGRAFIA), 7),
	FALANTE("Predisposição à psicofonia", "Pode emprestar a voz a um Espírito, só em reunião séria e com estudo.",
			"Numa reunião séria, um Espírito pode falar pela sua voz.",
			"No dia a dia não vê, não ouve e não sente Espíritos.", "O Livro dos Médiuns, item 166",
			EnumSet.of(Faculdade.PSICOFONIA), 7);

	public final String nome;
	public final String descricao;
	/** Em linguagem simples: o que este perfil percebe, o que não percebe e onde Kardec trata disso. */
	public final String percebe, naoPercebe, referencia;
	private final Set<Faculdade> faculdades;
	/** Peso no sorteio (soma 100). A maioria nasce sem mediunidade ostensiva. */
	public final int peso;

	PerfilMediunico(String nome, String descricao, String percebe, String naoPercebe, String referencia, Set<Faculdade> faculdades, int peso) {
		this.nome = nome;
		this.descricao = descricao;
		this.percebe = percebe;
		this.naoPercebe = naoPercebe;
		this.referencia = referencia;
		this.faculdades = faculdades;
		this.peso = peso;
	}

	public Set<Faculdade> faculdades() {
		return faculdades.isEmpty() ? EnumSet.noneOf(Faculdade.class) : EnumSet.copyOf(faculdades);
	}

	/** null para índice inválido (inclusive -1 = "ainda não definido"). */
	public static PerfilMediunico porIndice(int i) {
		PerfilMediunico[] v = values();
		return i >= 0 && i < v.length ? v[i] : null;
	}

	/** Sorteio determinístico: a mesma semente dá sempre o mesmo perfil (sair e entrar não muda nada). Regra pura. */
	public static PerfilMediunico sortear(long semente) {
		long z = semente + 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		z = z ^ (z >>> 31);
		int r = (int) Math.floorMod(z, 100L);
		int acc = 0;
		for (PerfilMediunico p : values()) {
			acc += p.peso;
			if (r < acc)
				return p;
		}
		return SEM_OSTENSIVA;
	}
}
