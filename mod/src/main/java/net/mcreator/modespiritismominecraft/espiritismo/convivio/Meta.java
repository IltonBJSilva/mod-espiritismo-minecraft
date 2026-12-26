package net.mcreator.modespiritismominecraft.espiritismo.convivio;

/**
 * O que a pessoa quer fazer nesta semana. Ela trabalha nisso todos os dias, à vista de quem passa, e no fim conta como foi. Ajuda
 * do jogador conta como um dia a mais.
 */
public enum Meta {
	JUNTAR("juntar dinheiro para {sonho}", "Vendo pão caseiro na rua. Já guardei para {parte}.", "Olha o pão quentinho!", "Fui comprar um pão e comprei três.", "Juntei o que faltava! Ainda não é {sonho}, mas é o primeiro passo.",
			"Gastei com remédio o que tinha juntado. Começo de novo na segunda.", "Quero três pães. O troco é seu."),
	PAZES("fazer as pazes com {outroTodo}", "Já ensaiei o que dizer. Consigo falar {parte} sem gaguejar.", "\"Desculpa\" é curto. Por que pesa tanto?", "Será que {outro} ainda está com raiva?", "Falei com {outro}. A gente se abraçou no meio da calçada!",
			"Fui falar com {outro} e a conversa azedou. Outro dia eu tento de novo.", "Comece dizendo o que você sentiu, e não o que {L:ele|ela} fez."),
	PROVA("passar numa prova", "Estudo até andando. Já li {parte}.", "Capítulo sete... capítulo sete...", "Se eu decorar mais uma fórmula, sai fumaça.", "Passei! Li a lista três vezes para acreditar!", "Não passei. Fiquei triste um dia inteiro. Hoje já abri o livro.",
			"Me explique um pedaço. Ensinar é o melhor jeito de aprender."),
	LIMPEZA("deixar a rua um brinco", "Varro um quarteirão por dia. Falta pouco: já fiz {parte}.", "Folha, você de novo?", "Uma calçada limpa muda o dia de quem passa.", "A rua inteira varrida! Teve vizinho que saiu para ajudar.",
			"Varri, ventou, varri, ventou. O vento ganhou esta semana.", "Me empreste a vassoura. Faço esta calçada."),
	VISITA("visitar quem está só", "Levo flor e tempo. Já visitei {parte} da minha lista.", "Quem será que não recebe visita?", "Flor ajuda, mas o que cura saudade é cadeira perto.", "Visitei todo mundo da lista! No Lar de Idosos me ensinaram a dançar bolero.",
			"Só consegui visitar metade. Mas fiquei a tarde inteira com uma senhora, e valeu.", "Conheço alguém que adoraria a sua visita."),
	MESA("juntar a família toda na mesma mesa", "Já convenci {parte}. Falta quem mora longe e quem é teimoso.", "Arroz para doze ou para quinze?", "Domingo ninguém falta. Ninguém!", "Juntei todo mundo! Faltou cadeira e sobrou abraço.", "Metade não veio. A outra metade riu tanto que nem parecia metade.",
			"Convide pedindo uma receita. Ninguém resiste.");

	private static final String[] PARTES = {"quase nada", "um pouco", "um terço", "metade", "mais da metade", "quase tudo", "quase tudo"};

	final String quer, andamento, pensaA, pensaB, bom, ruim, ajuda;

	Meta(String quer, String andamento, String pensaA, String pensaB, String bom, String ruim, String ajuda) {
		this.quer = quer;
		this.andamento = andamento;
		this.pensaA = pensaA;
		this.pensaB = pensaB;
		this.bom = bom;
		this.ruim = ruim;
		this.ajuda = ajuda;
	}

	/** O objetivo desta semana (sete dias de jogo). */
	public static Meta de(Pessoa p, int dia) {
		Meta m = values()[(int) Math.floorMod(Pessoa.mistura(p.id(), 8000 + Math.floorDiv(dia, 7)), (long) values().length)];
		return m == PROVA && p.idoso() ? VISITA : m;
	}

	/** Quanto falta, de 0 a 6. */
	static int passo(int dia, boolean ajudou) {
		return Math.min(6, Math.floorMod(dia, 7) + (ajudou ? 1 : 0));
	}

	/** Conseguiu? Decidido pela pessoa e pela sorte dela; ajuda torna bem mais provável. */
	static boolean consegue(Pessoa p, int semana, boolean ajudou) {
		return Math.floorMod(Pessoa.mistura(p.id(), 8500 + semana), 100L) < (ajudou ? 92 : 62);
	}

	static String parte(int passo) {
		return PARTES[Math.clamp(passo, 0, 6)];
	}

	String pensamento(net.minecraft.util.RandomSource r) {
		return r.nextBoolean() ? pensaA : pensaB;
	}
}
