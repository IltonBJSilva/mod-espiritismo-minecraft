package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

/** O que chega ao receptor de imagens. Os lugares são do livro (Nosso Lar, caps. 11, 24 e 28); os textos são do jogo. */
public final class Noticias {
	/** {@code pede}: pode chegar por ali um pedido de prece. */
	public record Canal(String nome, String legenda, String cena, int cor, boolean pede, String... textos) {
	}

	private static final Canal[] CANAIS = {new Canal("Nosso Lar", "a cidade agora", "nosso_lar", 0x8FE3FF, false),
			new Canal("Bosque das Águas", "o lago e o Rio Azul", "bosque", 0x9BE8C4, false, "A água do Rio Azul desceu limpa a noite inteira. As equipes da União Divina começaram o preparo cedo.",
					"Muita gente veio ler na beira do lago. Quem passou por lá pediu silêncio só com o olhar.", "As mudas novas pegaram. Os jardineiros convidam quem tiver uma hora livre para regar."),
			new Canal("Colônia Moradia", "zona vizinha, pelo Posto", "moradia", 0xA9B8FF, true, "Chegaram muitas pessoas cansadas de uma vez só. As equipes de Moradia pedem que se pense nelas com carinho.",
					"Um grupo inteiro acordou assustado e chama pela família. Moradia pede uma prece por todos, sem saber os nomes.", "Falta descanso para quem cuida. Moradia agradece um pensamento de ânimo para as equipes."),
			new Canal("Alvorada Nova", "colônia vizinha", "alvorada", 0xFFD59A, false, "Alvorada Nova recebeu visitantes e mandou lembranças a todos os amigos daqui.", "Terminou o ciclo de estudos em Alvorada Nova. Os cadernos ficaram para quem vier depois.",
					"Alvorada Nova conta que plantou um jardim com sementes levadas daqui."),
			new Canal("Postos de Socorro", "equipes no Umbral", "postos", 0x8FEFE0, true, "A equipe da noite trouxe três pessoas. Uma delas perguntou se podia mesmo entrar. Podia.",
					"Há neblina pesada em volta do Posto. As equipes seguem devagar e pedem apoio em prece.", "Alguém que recusou ajuda muitas vezes hoje aceitou um copo de água. O Posto pede uma prece por essa pessoa."),
			new Canal("A Terra", "de longe, com carinho", "terra", 0x8FC2FF, false, "Lá embaixo, metade do mundo dorme e a outra metade põe a mesa.", "Alguém, em algum lugar, acabou de fazer as pazes.", "Muita gente ora agora, cada pessoa do seu jeito e na sua fé.")};

	private Noticias() {
	}

	public static int quantos() {
		return CANAIS.length;
	}

	public static Canal canal(int i) {
		return CANAIS[Math.floorMod(i, CANAIS.length)];
	}

	public static String texto(int canal, long dia) {
		String[] t = canal(canal).textos;
		return t.length == 0 ? "" : t[(int) Math.floorMod(dia * 7 + canal, (long) t.length)];
	}

	/** O canal que hoje traz um pedido de prece. */
	public static int apelo(long dia) {
		return Math.floorMod(dia, 2L) == 0 ? 2 : 4;
	}
}
