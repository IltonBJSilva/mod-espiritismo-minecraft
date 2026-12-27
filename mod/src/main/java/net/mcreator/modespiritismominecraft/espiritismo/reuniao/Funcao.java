package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import java.util.List;

/**
 * O que cada pessoa faz na mesa. Nenhuma vale mais que a outra. Os papéis de esclarecimento e sustentação vêm da prática posterior a Kardec;
 * a direção, o silêncio e o exame estão em O Livro dos Médiuns, 2ª parte, caps. XXIX e XXX. A ORDEM vai na rede e nos dados: acrescente no fim.
 */
public enum Funcao {
	SUSTENTACAO("Sustentação", "Fica em prece e mantém o bom pensamento que ampara a mesa inteira.", 0xE8C46A, 0, List.of()),
	ESCLARECIMENTO("Esclarecimento", "Conversa com quem se comunica: acolhe, escuta e ajuda a pensar.", 0x7FC48F, 1, List.of("estudo_disciplina")),
	MEDIUM("Psicofonia", "Empresta a voz a um Espírito, com consciência e liberdade de recusar.", 0xA995E8, 2, List.of("mediunidade", "percepcao_certeza", "estudo_disciplina")),
	DIRECAO("Direção", "Abre, cuida do rumo e do tempo, e encerra a reunião.", 0x7FB2E8, 5, List.of("nem_toda_mensagem", "atividade_mediunica"));

	public final String nome, resumo;
	public final int cor;
	/** Quantas reuniões é preciso ter acompanhado antes. */
	public final int reunioes;
	/** Módulos das trilhas da Biblioteca que é preciso ter estudado. */
	public final List<String> estudos;

	Funcao(String nome, String resumo, int cor, int reunioes, List<String> estudos) {
		this.nome = nome;
		this.resumo = resumo;
		this.cor = cor;
		this.reunioes = reunioes;
		this.estudos = estudos;
	}

	/** Só uma pessoa por reunião? */
	public boolean unica() {
		return this != SUSTENTACAO;
	}

	public static Funcao de(int i) {
		return values()[Math.clamp(i, 0, values().length - 1)];
	}
}
