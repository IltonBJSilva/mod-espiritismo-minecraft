package net.mcreator.modespiritismominecraft.espiritismo.leis;

/** As dez leis morais da 3ª parte de O Livro dos Espíritos. A ordem é a da obra e vai para o salvamento: não mude. */
public enum Lei {
	ADORACAO("Adoração", 649, 673, 0xF0D48A, "cantinho", "Elevar o pensamento a Deus, cada um do seu jeito. Vale o que se sente, e não a forma."),
	TRABALHO("Trabalho", 674, 685, 0x7FC48E, "carrinho", "Toda ocupação útil é trabalho. Descansar também faz parte da lei, e quem tem força ajuda quem já não tem."),
	REPRODUCAO("Reprodução", 686, 701, 0xF2A7B5, "berco", "A vida continua por meio das famílias. Cuidar de quem chega pede amor, preparo e responsabilidade."),
	CONSERVACAO("Conservação", 702, 727, 0xE8B36B, "cesta_paes", "Todos têm direito ao necessário para viver. O cuidado é usar sem abusar e lembrar de quem vem depois."),
	DESTRUICAO("Destruição", 728, 765, 0xC98A5C, "colmeia", "Na natureza, tudo se transforma para renascer. A quem destrói cabe perguntar se era mesmo preciso."),
	SOCIEDADE("Sociedade", 766, 775, 0x8FB8E8, "mesa_cafe", "Ninguém tem tudo sozinho. O que falta em um sobra no outro, e a convivência junta as partes."),
	PROGRESSO("Progresso", 776, 802, 0x9FD3F0, "cartilha", "Todos avançam, cada um no seu passo. Quem já aprendeu dá a mão a quem está começando."),
	IGUALDADE("Igualdade", 803, 824, 0xA8D98A, "senha", "As leis de Deus são as mesmas para todos. Cargo e dinheiro não fazem ninguém valer mais."),
	LIBERDADE("Liberdade", 825, 872, 0x7FC8E0, "gaiola", "O pensamento e a consciência são livres. Dá para conversar com brandura; forçar, não."),
	JUSTICA("Justiça, amor e caridade", 873, 892, 0xC9A8E8, "balanca", "Respeitar o direito de cada um e fazer aos outros o que se gostaria de receber. Esta lei resume as demais.");

	public final String nome, icone, essencia;
	/** Primeira e última questão do capítulo. */
	public final int de, ate, cor;

	Lei(String nome, int de, int ate, int cor, String icone, String essencia) {
		this.nome = nome;
		this.de = de;
		this.ate = ate;
		this.cor = cor;
		this.icone = icone;
		this.essencia = essencia;
	}

	/** "Lei de adoração", "Lei do trabalho": os nomes dos capítulos da obra. */
	public String titulo() {
		return "Lei " + (this == TRABALHO || this == PROGRESSO ? "do " : "de ") + nome.toLowerCase(java.util.Locale.ROOT);
	}
}
