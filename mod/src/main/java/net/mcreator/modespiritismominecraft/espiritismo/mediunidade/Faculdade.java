package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import java.util.EnumSet;
import java.util.Set;

/**
 * Faculdades mediúnicas do jogo (PROMPT V3 §8.2). Categorias de DESIGN inspiradas nos tipos de médiuns descritos em
 * O Livro dos Médiuns (LM), 2ª parte, caps. XIV–XVI — não pretendem reproduzir a classificação de Kardec por completo
 * (ele descreve muitas variedades e lembra que elas se combinam). Numeração da edição FEB: LM, cap. XIV — 159 (todos
 * sentem, em algum grau, a influência dos Espíritos; chamam-se médiuns os que a têm ostensiva), 164 sensitivos ou
 * impressionáveis, 165 audientes, 166 falantes, 167–171 videntes; cap. XV — médiuns escreventes ou psicógrafos.
 * <p>
 * A ORDEM é salva como bits (máscara): só acrescente valores NO FIM.
 */
public enum Faculdade {
	VIDENCIA("Vidência", "LM, 2ª parte, cap. XIV, itens 167–171 (médiuns videntes)",
			"Vê Espíritos que estão por perto: a figura, os gestos, a expressão. A nitidez diminui com a distância.",
			"Não ouve o que dizem nem sabe, só de ver, se são sérios ou levianos.", 12),
	AUDIENCIA("Audiência", "LM, 2ª parte, cap. XIV, item 165 (médiuns audientes)",
			"Ouve a voz de Espíritos próximos e pode conversar com eles: agache e fique em silêncio para escutar.",
			"Não vê ninguém, só ouve. Nem toda voz é boa conselheira: é preciso discernimento (LM, cap. XXIV).", 16),
	INTUICAO("Intuição", "LM, 2ª parte, cap. XV, itens 180 e 184 (médiuns intuitivos e de pressentimentos)",
			"Tem ideias e pressentimentos mais frequentes, que surgem como pensamentos seus.",
			"Não vê, não ouve e não sabe se há um Espírito por perto nem se a ideia é sua ou de outro.", 0),
	SENSIBILIDADE("Sensibilidade", "LM, 2ª parte, cap. XIV, item 164 (médiuns sensitivos ou impressionáveis)",
			"Sente que há uma presença, com uma impressão suave ou angustiosa, conforme o Espírito.",
			"Não vê, não ouve, não sabe quem é nem onde está. A impressão não é prova de nada.", 14),
	PSICOGRAFIA("Psicografia", "LM, 2ª parte, cap. XV (médiuns escreventes ou psicógrafos)",
			"Em ambiente apropriado (estudo, reunião, caderno de psicografia), recebe mensagens escritas.",
			"Não percebe Espíritos no dia a dia; toda mensagem passa pelo crivo da razão (LM, cap. XX).", 0),
	PSICOFONIA("Psicofonia", "LM, 2ª parte, cap. XIV, item 166 (médiuns falantes)",
			"Representação narrativa da comunicação pela fala, só em reunião séria e com amparo.",
			"Não vê nem ouve Espíritos no dia a dia, e nunca é usada como espetáculo.", 0);

	public final String nome;
	/** Referência doutrinária (paráfrase; sem citação literal). */
	public final String referencia;
	public final String percebe;
	public final String naoPercebe;
	/** Alcance base em blocos (0 = contextual, sem percepção do ambiente). */
	public final int alcanceBase;

	Faculdade(String nome, String referencia, String percebe, String naoPercebe, int alcanceBase) {
		this.nome = nome;
		this.referencia = referencia;
		this.percebe = percebe;
		this.naoPercebe = naoPercebe;
		this.alcanceBase = alcanceBase;
	}

	public int bit() {
		return 1 << ordinal();
	}

	public static int mascara(Set<Faculdade> fs) {
		int m = 0;
		for (Faculdade f : fs)
			m |= f.bit();
		return m;
	}

	public static Set<Faculdade> deMascara(int m) {
		Set<Faculdade> s = EnumSet.noneOf(Faculdade.class);
		for (Faculdade f : values())
			if ((m & f.bit()) != 0)
				s.add(f);
		return s;
	}

	/**
	 * Alcance efetivo com o desenvolvimento (0–100). O exercício disciplinado amplia a faculdade, mas não cria uma que
	 * não existe (LM, 2ª parte, cap. XVII — formação dos médiuns).
	 */
	public int alcance(int desenvolvimento) {
		if (alcanceBase == 0)
			return 0;
		return alcanceBase + Math.clamp(desenvolvimento, 0, 100) / 5;
	}
}
