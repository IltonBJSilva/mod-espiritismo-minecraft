package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import java.util.EnumSet;
import java.util.Set;

/**
 * Perfis de nascimento (PROMPT V3 §8.3 e §9). Escolhido UMA vez (tela de perfil) ou sorteado de forma determinística
 * (sem reroll). A ausência de mediunidade ostensiva não impede nada no jogo: estudo, caridade, prece e convivência
 * estão abertos a todos. A ORDEM é salva: só acrescente valores NO FIM.
 */
public enum PerfilMediunico {
	SEM_OSTENSIVA("Sem mediunidade ostensiva",
			"Como a maioria das pessoas: sente a influência dos Espíritos só como pensamentos e inspirações comuns (LM, cap. XIV, item 159). Participa de tudo pelo estudo, pela caridade e pela prece.",
			EnumSet.noneOf(Faculdade.class), 50),
	VIDENCIA("Predisposição à vidência", "Pode ver Espíritos próximos, com nitidez limitada. Ver não é saber: é preciso discernimento.", EnumSet.of(Faculdade.VIDENCIA), 12),
	AUDIENCIA("Predisposição à audiência", "Ouve vozes e mensagens de Espíritos próximos, sem vê-los.", EnumSet.of(Faculdade.AUDIENCIA), 11),
	INTUITIVO("Sensibilidade intuitiva", "Sente presenças e recebe intuições e pressentimentos, sem ver nem ouvir.", EnumSet.of(Faculdade.INTUICAO, Faculdade.SENSIBILIDADE), 13),
	ESCREVENTE("Predisposição à psicografia", "Recebe mensagens escritas em estudo e reunião (caderno de psicografia), com pressentimentos ocasionais.",
			EnumSet.of(Faculdade.PSICOGRAFIA, Faculdade.INTUICAO), 7),
	FALANTE("Predisposição à psicofonia", "Pode emprestar a voz a um Espírito, só em reunião séria e com estudo. Não vê nem ouve Espíritos.", EnumSet.of(Faculdade.PSICOFONIA), 7);

	public final String nome;
	public final String descricao;
	private final Set<Faculdade> faculdades;
	/** Peso no sorteio (soma 100). A maioria nasce sem mediunidade ostensiva. */
	public final int peso;

	PerfilMediunico(String nome, String descricao, Set<Faculdade> faculdades, int peso) {
		this.nome = nome;
		this.descricao = descricao;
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
