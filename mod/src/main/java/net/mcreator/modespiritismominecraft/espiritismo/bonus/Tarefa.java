package net.mcreator.modespiritismominecraft.espiritismo.bonus;

/** Os serviços que se escolhem no quadro. Uma hora vale um bônus em qualquer deles; o de sacrifício vale o dobro. */
public enum Tarefa {
	CAMARAS("Vigília nas Câmaras", "Regeneração", "regeneracao", "white_bed", 2, "Fique ao lado de quatro pessoas em tratamento e perceba do que cada uma precisa."),
	ACOLHIDA("Receber quem chega", "Auxílio", "auxilio", "lantern", 1, "Dê as boas-vindas a três pessoas e leve cada uma até um lugar de descanso."),
	MENSAGENS("Mensagens à Terra", "Comunicação", "comunicacao", "bell", 1, "Afine três sintonias e escolha palavras que consolem sem mandar nem adivinhar."),
	ESTUDO("Círculo de estudo", "Esclarecimento", "esclarecimento", "writable_book", 1, "Ouça três perguntas e busque nas estantes o livro que ajuda a responder."),
	CORO("Ensaio do coro", "Elevação", "elevacao", "note_block", 1, "Repita as notas de três vozes até o coro soar junto."),
	AGUAS("Água para quem precisa", "União Divina", "uniao_divina", "water_bucket", 1, "Prepare a água no magnetizador e leve a quatro pessoas sem derramar."),
	JARDINS("Cuidar dos jardins", "Auxílio, nos Jardins de Cura", "jardins_de_cura", "flowering_azalea", 1, "Encha o regador na fonte e devolva a cor a seis canteiros.");

	public final String nome, ministerio, edificio, icone, resumo;
	/** Quantos bônus vale cada hora. */
	public final int peso;
	public final int horas = 2;

	Tarefa(String nome, String ministerio, String edificio, String icone, int peso, String resumo) {
		this.nome = nome;
		this.ministerio = ministerio;
		this.edificio = edificio;
		this.icone = icone;
		this.peso = peso;
		this.resumo = resumo;
	}
}
