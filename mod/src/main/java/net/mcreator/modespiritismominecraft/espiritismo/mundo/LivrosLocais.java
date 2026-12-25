package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Livros dos atris dos locais: o que é o lugar, o que fazer ali e a fonte. Fatos conferidos em docs/vidas (pesquisa de
 * 25/12/2026); o que é tradição vem como "conta-se". Nenhuma fala é atribuída a pessoas reais. Páginas curtas: cabem na
 * tela do livro (até {@link #MAX_PAGINA} letras).
 */
public final class LivrosLocais {
	public static final int MAX_PAGINA = 230;
	private static final String AUTOR = "Livro do lugar";
	/** Título do livro -> id da leitura (marca {@code leu:<id>}). */
	private static final Map<String, String> IDS = new LinkedHashMap<>();

	static final String T_COLEGIO = "O Colégio de Sacramento", T_ASTRONOMIA = "Aula de astronomia", T_PEDRO = "A casa de Pedro Leopoldo", T_CONSULTORIO = "O médico dos pobres",
			T_HORTA = "A horta de todos", T_GRUTA = "Um lugar de silêncio";

	static {
		IDS.put(T_COLEGIO, "colegio");
		IDS.put(T_ASTRONOMIA, "colegio_astronomia");
		IDS.put(T_PEDRO, "pedro_leopoldo");
		IDS.put(T_CONSULTORIO, "consultorio");
		IDS.put(T_HORTA, "horta");
		IDS.put(T_GRUTA, "gruta");
	}

	private LivrosLocais() {
	}

	/** Id da leitura deste livro, ou null se não for um livro dos locais. */
	@Nullable
	public static String id(ItemStack livro) {
		WrittenBookContent c = livro.get(DataComponents.WRITTEN_BOOK_CONTENT);
		return c == null || !c.author().equals(AUTOR) ? null : IDS.get(c.title().raw());
	}

	private static ItemStack livro(String titulo, String... paginas) {
		return PecaEspirita.livroEscrito(titulo, AUTOR, paginas);
	}

	static ItemStack colegio() {
		return livro(T_COLEGIO, //
				"O QUE É\n\nEste colégio lembra o Colégio Allan Kardec, de Sacramento (MG), fundado em 1907 pelo professor Eurípedes Barsanulfo (1880-1918).",
				"As aulas eram gratuitas, com meninos e meninas juntos. Segundo os estudos sobre a escola, não havia palmatória, e também não havia prêmios.",
				"Havia mapas, lunetas, quadros de ciências e biblioteca. A turma também aprendia ao ar livre e em passeios de estudo.",
				"Em outubro de 1918 o colégio fechou por causa da gripe espanhola. O professor continuou ajudando os doentes e morreu da gripe em 1º de novembro.",
				"O QUE FAZER\n\n1. Suba a escada até o salão.\n2. Leia a Aula de astronomia.\n3. Veja o mapa e os planetas.\n4. Descanse no pátio.",
				"FONTES\n\nJ. P. V. da Silva, dissertação de mestrado, UFU, 2017. Prefeitura de Sacramento. Wikipédia.\n\nO dia da fundação (31/01) vem de uma só fonte.",
				"NOTA DO JOGO\n\nO prédio é uma representação simplificada. O real tem dois andares e hoje é museu e memorial. A professora daqui é fictícia.");
	}

	static ItemStack astronomia() {
		return livro(T_ASTRONOMIA, //
				"Olhe para o teto. O bloco que brilha é o Sol. Em volta dele giram oito planetas, na ordem: Mercúrio, Vênus, Terra, Marte...",
				"...Júpiter, Saturno, Urano e Netuno. Os tamanhos e as distâncias daqui não são reais: são só para guardar a ordem.",
				"PARA OBSERVAR\n\nÀ noite, vá à sacada, onde fica a luneta. Repare como as estrelas se movem juntas: é a Terra que gira.",
				"PARA PENSAR\n\nO Livro dos Espíritos (q. 55) ensina que há outros mundos habitados. É um ensino da Doutrina; a ciência ainda pesquisa.",
				"Estudar o céu com método e curiosidade também é um modo de admirar a Criação.\n\nVer também: O Evangelho segundo o Espiritismo, cap. III.");
	}

	static ItemStack pedroLeopoldo() {
		return livro(T_PEDRO, //
				"O QUE É\n\nUma casa simples que lembra a juventude de Chico Xavier em Pedro Leopoldo (MG), onde ele nasceu em 1910 e viveu até 1959.",
				"Menino, vendia legumes da horta da casa. Estudou só o primário e trabalhou em fábrica de tecidos, em venda e, depois, no serviço público.",
				"Em 1927 começou a psicografar e nasceu o Centro Espírita Luiz Gonzaga. O começo foi pequeno: mesa, livros e poucas cadeiras.",
				"Conta-se que a reunião chegou a ter só quatro ou cinco pessoas, e continuou. Em 1932 saiu o primeiro livro, Parnaso de Além-Túmulo.",
				"O QUE FAZER\n\n1. Veja a sala e a cozinha.\n2. Visite o barracão de reuniões ao lado.\n3. Conheça a horta e o quintal.",
				"PARA PENSAR\n\nMediunidade não é profissão: ele viveu do próprio salário. Ver O Evangelho segundo o Espiritismo, cap. XXVI.",
				"FONTES\n\nB. Lewgoy, Revista de Antropologia (USP), 2001. Ministério da Agricultura, vida funcional. Prefácio de Parnaso de Além-Túmulo.",
				"NOTA DO JOGO\n\nNão encontramos a planta da casa: os cômodos são imaginados. As fontes divergem sobre o local das primeiras reuniões.");
	}

	static ItemStack consultorio() {
		return livro(T_CONSULTORIO, //
				"O QUE É\n\nUm consultório do Rio de Janeiro do século XIX. Lembra o Dr. Bezerra de Menezes (1831-1900), chamado de médico dos pobres.",
				"Nasceu no Ceará e se formou em Medicina no Rio em 1856. Foi vereador e deputado. Em 1886 declarou-se espírita em público.",
				"Presidiu a Federação Espírita Brasileira em dois períodos, o último de 1895 até a morte, em 11 de abril de 1900.",
				"CONTA-SE...\n\n...que deu o anel de formatura a uma mãe sem dinheiro para o remédio do filho. É tradição: não achamos documento.",
				"O QUE FAZER\n\n1. Conheça a sala de espera e o balcão.\n2. Veja a sala de consulta.\n3. Suba ao gabinete de estudo.\n4. Descanse no quintal.",
				"IMPORTANTE\n\nDoença se trata com médico. Prece e passe consolam e dão força, mas não substituem consulta nem remédio.",
				"PARA PENSAR\n\nCaridade é benevolência, indulgência e perdão.\nO Livro dos Espíritos, q. 886.",
				"FONTES\n\nWikipédia; FEESP; Comunhão Espírita de Brasília.\n\nO prédio é imaginado para o jogo: não é cópia do consultório real.");
	}

	static ItemStack horta() {
		return livro(T_HORTA, //
				"O QUE É\n\nUma horta da comunidade. Quem pode, planta; quem precisa, leva. O lugar é fictício, criado para o jogo.",
				"O QUE FAZER\n\n1. Pegue sementes no barril.\n2. Plante no canteiro vazio, perto da entrada.\n3. Volte para colher quando crescer.",
				"PARA DOAR\n\nSopa: tigela, cenoura, batata e beterraba.\nCesta básica: pão, batata, cenoura e maçã.\nDeixe na caixa de doações.",
				"CUIDADOS\n\nNão pule na terra arada: ela se estraga. Colheu? Replante. As sobras vão para a composteira e viram adubo.",
				"PARA PENSAR\n\nA terra daria o necessário a todos se o homem soubesse cuidar dela e se contentar.\nO Livro dos Espíritos, q. 705.",
				"Ninguém se basta sozinho: a vida em sociedade é ajuda mútua.\nO Livro dos Espíritos, q. 766 a 768.");
	}

	static ItemStack gruta() {
		return livro(T_GRUTA, //
				"O QUE É\n\nUm recanto natural para parar, respirar e orar. É fictício. Não é santuário: a prece vale em qualquer lugar.",
				"O QUE FAZER\n\n1. Entre e sente-se perto da nascente.\n2. Fique um pouco em silêncio.\n3. Se quiser, ore (tecla B).",
				"COMO ORAR\n\nNão há fórmula. Fale com simplicidade: louvar, pedir, agradecer. Vale a intenção, não o tamanho.\nO Livro dos Espíritos, q. 658 a 660.",
				"A prece dá força e boas ideias; não apaga as faltas nem afasta por mágica as provas.\nO Livro dos Espíritos, q. 661 e 663.",
				"Cada pessoa pode orar do jeito da sua fé, ou só descansar. Respeite o silêncio de quem chega.\n\nVer O Evangelho segundo o Espiritismo, cap. XXVII.");
	}
}
