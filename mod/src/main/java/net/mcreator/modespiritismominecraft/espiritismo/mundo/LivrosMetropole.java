package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.item.ItemStack;

/**
 * Livros dos atris das metrópoles. Paráfrases curtas com referência (obra e capítulo ou questão), conferidas em
 * docs/leituras_kardec e docs/vidas; nenhuma fala é atribuída a pessoa real. Páginas de até
 * {@link LivrosLocais#MAX_PAGINA} letras.
 */
final class LivrosMetropole {
	private static final String AUTOR = "Livro da casa";

	private LivrosMetropole() {
	}

	private static ItemStack livro(String titulo, String... paginas) {
		return PecaEspirita.livroEscrito(titulo, AUTOR, paginas);
	}

	static ItemStack centro() {
		return livro("Conheça o Centro", //
				"BEM-VINDO\n\nEsta casa estuda a Doutrina Espírita, codificada por Allan Kardec. Tudo aqui é gratuito, e ninguém precisa ser espírita para entrar.",
				"NO TÉRREO\n\nSalão de palestras, atendimento fraterno, livraria, sala de passe e cozinha da sopa.",
				"EM CIMA\n\nEvangelização infantil, salas de estudo e a sala da reunião mediúnica, que é reservada e pede preparo.",
				"SOBRE O PASSE\n\nA ação dos fluidos depende da intenção de ajudar. Base: A Gênese, cap. XIV, it. 31 a 34. A forma atual vem do movimento. Não substitui o médico.",
				"SOBRE A MEDIUNIDADE\n\nNão é profissão nem espetáculo, e nunca se cobra por ela. Ver O Evangelho segundo o Espiritismo, cap. XXVI.",
				"PARA PENSAR\n\nReconhece-se o espírita pela transformação moral e pelo esforço em melhorar.\n\nO Evangelho segundo o Espiritismo, cap. XVII, it. 4.");
	}

	static ItemStack reuniao() {
		return livro("A reunião séria", //
				"Uma reunião começa com silêncio e prece simples. Segue com estudo, comunicação e exame, e termina com gratidão.",
				"Vale mais um grupo pequeno e unido do que muita gente distraída.\n\nO Livro dos Médiuns, 2ª parte, cap. XXIX, it. 331 e 332.",
				"Toda mensagem passa pela razão, seja qual for o nome que a assina. O conteúdo é que mostra o valor.\n\nO Livro dos Médiuns, cap. XXIV.",
				"Se faltar médium, a reunião continua: lê-se, comenta-se e conversa-se.\n\nO Livro dos Médiuns, cap. XXIX, it. 347.",
				"NOTA DO JOGO\n\nEsta sala é uma representação. Na vida real, a prática pede estudo, grupo sério e idade adequada.");
	}

	static ItemStack federacao() {
		return livro("A casa federativa", //
				"O QUE É\n\nUma federação reúne centros espíritas de um estado para estudar e trabalhar juntos. Esta é fictícia, criada para o jogo.",
				"Cada centro continua livre. A federação oferece cursos, livros, encontros e apoio a quem está começando.",
				"O QUE VISITAR\n\n1. O museu do livro espírita.\n2. A livraria e o café.\n3. A biblioteca e as salas de estudo, em cima.\n4. O auditório e o jardim.",
				"PARA PENSAR\n\nEntre grupos, a única rivalidade aceitável é a de fazer mais bem.\n\nO Livro dos Médiuns, cap. XXIX, it. 349.");
	}

	static ItemStack museu() {
		return livro("Guia do museu", //
				"As placas contam a história do livro espírita em datas. Comece pela esquerda de quem entra.",
				"18/4/1857: sai em Paris O Livro dos Espíritos.\n\nFonte: Henri Sausse, Biographie d'Allan Kardec, ed. 1910.",
				"1858: a Revista Espírita sai em janeiro, e a Sociedade Parisiense de Estudos Espíritas é fundada em 1º de abril.\n\nFonte: Sausse.",
				"9/10/1861: livros espíritas são queimados em Barcelona.\n\nFontes: Revue Spirite de 1861; Sausse.",
				"1861 a 1868: O Livro dos Médiuns, O Evangelho segundo o Espiritismo, O Céu e o Inferno e A Gênese completam a obra básica.",
				"No Brasil: Reformador (1883), Federação Espírita Brasileira (1884) e Pacto Áureo (1949).\n\nFonte: histórico publicado pela FEB.",
				"1932: sai Parnaso de Além-Túmulo, primeiro livro psicografado por Chico Xavier.\n\nFonte: B. Lewgoy, Revista de Antropologia, USP, 2001.",
				"As peças em exposição são cópias feitas para o jogo. As imagens e a sala são imaginadas.");
	}

	static ItemStack livraria() {
		return livro("Por onde começar", //
				"Para conhecer a Doutrina Espírita, comece por O que é o Espiritismo e siga para O Livro dos Espíritos.",
				"AS OBRAS BÁSICAS\n\nO Livro dos Espíritos (1857)\nO Livro dos Médiuns (1861)\nO Evangelho segundo o Espiritismo (1864)\nO Céu e o Inferno (1865)\nA Gênese (1868)",
				"Leia sem pressa e compare. Kardec pede estudo sério, continuado e sem ideias prontas.\n\nO Livro dos Espíritos, Introdução, it. VIII.",
				"As poltronas de cima são para ler sem compromisso. Livro bom também se empresta.");
	}

	static ItemStack sopa() {
		return livro("A sopa de hoje", //
				"COMO FUNCIONA\n\nA sopa é servida a quem chegar. Não se pergunta a crença, nem o motivo.\n\nO Evangelho segundo o Espiritismo, cap. XIII, it. 20.",
				"PARA DOAR\n\nSopa: tigela, cenoura, batata e beterraba.\nCesta básica: pão, batata, cenoura e maçã.\nDeixe na caixa de doações.",
				"PARA PENSAR\n\nO valor está no esforço, não na quantia. Também se dá tempo, trabalho e atenção.\n\nO Evangelho segundo o Espiritismo, cap. XIII, it. 5 e 6.",
				"Quem recebe também pode ajudar: lavar, servir, contar uma história. Dar essa chance é delicadeza.\n\nMesma obra, cap. XIII, it. 3.");
	}

	static ItemStack idosos() {
		return livro("Uma casa de histórias", //
				"Aqui moram pessoas com muita vida para contar. Sente-se, pergunte um nome e escute sem pressa.",
				"O forte deve trabalhar pelo fraco, e a sociedade ampara quem não tem família.\n\nO Livro dos Espíritos, q. 685.",
				"ROTINA\n\nCafé, fisioterapia, horta, leitura, música e visitas. O tratamento de saúde segue a orientação médica.",
				"Moradores de todas as crenças, e sem crença, vivem juntos e se respeitam.");
	}

	static ItemStack creche() {
		return livro("Combinados da turma", //
				"1. Cuidar dos brinquedos.\n2. Dividir.\n3. Pedir licença e agradecer.\n4. Quem errou pede desculpa e ajuda a consertar.",
				"PARA OS ADULTOS\n\nEducar uma criança é uma missão, e pede exemplo mais do que discurso.\n\nO Livro dos Espíritos, q. 582.",
				"A creche é gratuita e recebe crianças de todas as famílias, sem distinção de crença.");
	}

	static ItemStack biblioteca() {
		return livro("Guia da Biblioteca", //
				"Bem-vindo à Biblioteca Central. A leitura é livre, e o empréstimo é gratuito.",
				"TÉRREO\n\nCiências, história, literatura, filosofia e religiões. As mesas ficam sob a claraboia.",
				"EM CIMA\n\nMais acervo, leitura infantil e computadores.",
				"Entre as obras de filosofia estão as de Allan Kardec, ao lado de autores de muitas outras tradições. Compare e tire suas conclusões.");
	}
}
