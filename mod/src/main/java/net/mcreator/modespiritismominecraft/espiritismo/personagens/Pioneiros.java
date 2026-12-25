package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import java.util.List;

/**
 * Pessoas reais da Galeria dos Pioneiros: SÓ fatos biográficos com fonte (levantamento em docs/vidas). Nenhuma fala,
 * nenhuma frase atribuída. Pessoas vivas não entram. A ordem é a do blockstate: só acrescente no fim.
 */
public final class Pioneiros {
	private Pioneiros() {
	}

	/** {@code textura}: textures/block/galeria/&lt;textura&gt;.png (desenho ilustrativo). */
	public record Pioneiro(String textura, String nome, String datas, String papel, List<String> fatos, String fonte) {
	}

	private static Pioneiro p(String textura, String nome, String datas, String papel, String fonte, String... fatos) {
		return new Pioneiro(textura, nome, datas, papel, List.of(fatos), fonte);
	}

	public static final List<Pioneiro> TODOS = List.of(
			p("kardec", "Allan Kardec (H. L. Denizard Rivail)", "Lyon, 3/10/1804 – Paris, 31/3/1869", "Educador e codificador do Espiritismo", "H. Sausse, Biographie d'Allan Kardec; pt.wikipedia.org/wiki/Allan_Kardec",
					"Estudou com Pestalozzi em Yverdon, na Suíça, e escreveu livros escolares.", "Publicou O Livro dos Espíritos em 18/4/1857 e a Revista Espírita a partir de janeiro de 1858.",
					"Fundou a Sociedade Parisiense de Estudos Espíritas em 1/4/1858."),
			p("amelie", "Amélie Gabrielle Boudet", "Thiais, 23/11/1795 – 21/1/1883", "Professora, artista e autora", "H. Sausse; oconsolador.com.br (biografias); en.wikipedia.org/wiki/Amélie_Gabrielle_Boudet",
					"Ensinou letras e belas-artes e publicou três livros entre 1825 e 1828.", "Casou-se com Rivail em 1832 e trabalhou com ele na escola e nos cursos gratuitos.",
					"Viúva, cuidou da continuidade das obras até 1883."),
			p("denis", "Léon Denis", "Foug, 1/1/1846 – Tours, 12/4/1927", "Escritor e conferencista", "fr.wikipedia.org/wiki/Léon_Denis; oconsolador.com.br (biografias)",
					"Trabalhou desde os 12 anos e estudou por conta própria.", "Escreveu Depois da Morte e O Problema do Ser e do Destino, entre outros.",
					"Quase cego na velhice, aprendeu braille e ditava os textos.", "Algumas fontes dão a morte em março; abril é a data mais bem apoiada."),
			p("delanne", "Gabriel Delanne", "Paris, 23/3/1857 – 15/2/1926", "Engenheiro e pesquisador", "fr.wikipedia.org/wiki/Gabriel_Delanne; ecured.cu",
					"Filho de um amigo de Kardec, conheceu-o quando criança.", "Fundou em 1896 uma revista dedicada ao estudo científico e moral do Espiritismo.",
					"Escreveu O Fenômeno Espírita e A Evolução Anímica."),
			p("bezerra", "Bezerra de Menezes", "Riacho do Sangue (CE), 29/8/1831 – Rio, 11/4/1900", "Médico, político e dirigente", "pt.wikipedia.org/wiki/Bezerra_de_Menezes; feesp.com.br",
					"Formou-se em Medicina em 1856 e foi vereador e deputado.", "Declarou-se espírita em público em 16/8/1886, no Rio de Janeiro.",
					"Presidiu a Federação Espírita Brasileira em 1889 e de 1895 até a morte."),
			p("euripedes", "Eurípedes Barsanulfo", "Sacramento (MG), 1/5/1880 – 1/11/1918", "Educador e médium", "J. P. V. da Silva, dissertação, UFU, 2017 (repositorio.ufu.br); pt.wikipedia.org",
					"Fundou em 1907 o Colégio Allan Kardec, em Sacramento.", "Foi vereador e atendia doentes de graça; um processo contra ele prescreveu em 1918, sem condenação.",
					"Morreu aos 38 anos, na epidemia de gripe, enquanto atendia enfermos."),
			p("analia", "Anália Franco", "Resende (RJ), 1/2/1853 – São Paulo, 20/1/1919", "Educadora", "pt.wikipedia.org/wiki/Anália_Franco; tese USP (teses.usp.br)",
					"Começou a ensinar aos 15 anos e acolheu crianças expulsas das fazendas depois de 1871.", "Fundou em 1901 a Associação Feminina Beneficente e Instrutiva.",
					"Educada como católica, é lembrada por biografias espíritas; suas escolas aceitavam todas as crenças."),
			p("cairbar", "Cairbar Schutel", "Rio, 22/9/1868 – Matão (SP), 30/1/1938", "Farmacêutico e divulgador", "pt.wikipedia.org/wiki/Cairbar_Schutel; correioespirita.org.br",
					"Abriu farmácia em Matão e foi o primeiro intendente da cidade.", "Lançou o jornal O Clarim em 15/8/1905 e a Revista Internacional de Espiritismo em 15/2/1925.",
					"Fez quinze palestras de rádio entre 1936 e 1937."),
			p("batuira", "Batuíra (Antônio Gonçalves da Silva)", "Águas Santas (Portugal), c. 1838/39 – São Paulo, 22/1/1909", "Editor e abolicionista", "F. H. G. Nogueira, RBHR/ANPUH n. 45, 2023; pt.wikipedia.org",
					"Chegou ao Brasil aos 11 anos e entregava jornais; a rapidez lhe deu o apelido.", "Apoiou a abolição e abrigou fugitivos.", "Fundou em 1890 o jornal Verdade e Luz."),
			p("yvonne", "Yvonne do Amaral Pereira", "Santa Teresa de Valença (RJ), 24/12/1900 – Rio, 9/3/1984", "Médium e escritora", "pt.wikipedia.org/wiki/Yvonne_do_Amaral_Pereira; correio.news",
					"Viveu de costura e bordado e foi esperantista.", "Psicografou Memórias de um Suicida, publicado pela FEB em meados dos anos 1950 (as fontes dão 1954 ou 1955).",
					"Também escreveu Recordações da Mediunidade (1966)."),
			p("chico", "Chico Xavier (Francisco Cândido Xavier)", "Pedro Leopoldo (MG), 2/4/1910 – Uberaba, 30/6/2002", "Médium", "pt.wikipedia.org/wiki/Chico_Xavier; docs/vidas/02_chico_xavier.md",
					"Publicou Parnaso de Além-Túmulo em 1932.", "Psicografou mais de 400 livros e cedeu os direitos autorais a editoras.", "Viveu em Uberaba a partir de 1959."),
			p("divaldo", "Divaldo Franco", "Feira de Santana (BA), 5/5/1927 – Salvador, 13/5/2025", "Médium, orador e educador", "pt.wikipedia.org/wiki/Divaldo_Franco; cnnbrasil.com.br; atarde.com.br",
					"Fundou com Nilson Pereira o Centro Espírita Caminho da Redenção (7/9/1947) e a Mansão do Caminho (15/8/1952).",
					"Seu primeiro livro foi Messe de Amor (1964), atribuído ao Espírito Joanna de Ângelis.", "O mod cita a obra dele como apresentação: seus livros não foram resumidos aqui."),
			p("nilson", "Nilson de Souza Pereira", "26/10/1924 – 21/11/2013", "Trabalhador e cofundador da Mansão do Caminho", "oconsolador.com.br/ano15/734; pt.wikipedia.org/wiki/Divaldo_Franco",
					"Conheceu Divaldo Franco em 1945 e fundou com ele o centro e a Mansão.", "Cuidava de obras, elétrica e encanamento da instituição."),
			p("teles", "Luís Olímpio Teles de Menezes", "Salvador (BA), século XIX", "Jornalista e pioneiro no Brasil", "spiritism.org/spiritist-figures; mundoespirita.com.br",
					"Reuniu em Salvador, em 17/9/1865, o Grupo Familiar do Espiritismo, tido como o primeiro do país.", "Lançou em 1869 O Eco d'Além-Túmulo, primeiro periódico espírita brasileiro."),
			p("zilda", "Zilda Gama", "Três Ilhas (MG), 11/3/1878 – Rio, 10/1/1969", "Professora e médium", "correio.news (Baú de Memórias); spiritism.org",
					"Professora e diretora de escola, criou cinco irmãos e, mais tarde, sobrinhos.", "Psicografou Na Sombra e na Luz, atribuído a Victor Hugo."));

	public static Pioneiro get(int i) {
		return TODOS.get(Math.floorMod(i, TODOS.size()));
	}
}
