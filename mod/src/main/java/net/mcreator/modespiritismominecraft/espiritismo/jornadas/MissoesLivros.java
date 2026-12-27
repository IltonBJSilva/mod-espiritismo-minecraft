package net.mcreator.modespiritismominecraft.espiritismo.jornadas;

import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Conversa;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagens;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.RetratoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Memoria;

import java.util.function.Predicate;

/**
 * Capítulo "Pelos livros": uma ou duas missões curtas por livro, em cadeia (personagem → lugar → aprendizado → próximo
 * livro). Concluem ao RESPONDER à pergunta do personagem (qualquer resposta serve) ou ao ler o volume.
 */
final class MissoesLivros {
	private MissoesLivros() {
	}

	interface Registro {
		void m(String id, String cap, String titulo, String lugar, String objetivo, String aprende, String ref, String tema, String requer, Predicate<Player> feita);
	}

	/** Conversar com UM personagem e responder à pergunta dele. Devolve o id, para encadear a próxima. */
	private static String conversa(Registro r, String quem, String titulo, String lugar, String tema, String requer) {
		Personagem x = Personagens.get(quem);
		String id = "liv_" + quem;
		r.m(id, Missoes.LIVROS, titulo, lugar, "Procure " + x.nome() + " em: " + x.onde() + ". Converse e responda à Pergunta para pensar.", x.ensina(), x.referencia(), tema, requer, p -> Conversa.respondeu(p, x));
		return id;
	}

	private static String leitura(Registro r, String obra, String titulo, String aprende, String ref, String tema, String requer) {
		String id = "liv_ler_" + obra;
		r.m(id, Missoes.LIVROS, titulo, "", "Faça ou ganhe o volume \"" + Personagens.titulo(obra) + "\" e leia. Este livro é de estudo e não tem personagens.", aprende, ref, tema, requer, p -> Memoria.leu(p, obra));
		return id;
	}

	static void registrar(Registro r) {
		// Na Terra, aberto desde o começo.
		r.m("liv_galeria", Missoes.LIVROS, "Galeria dos Pioneiros", "centro", "Clique em seis retratos diferentes na parede do Centro. O quadro também pode ser feito: agache e clique para trocar o retrato.",
				"Pessoas reais, com datas e fontes: educadores, médicos, escritores e trabalhadores.", "Fontes indicadas em cada retrato", "Kardec", "", p -> RetratoBlock.vistos(p) >= 6);
		String k = conversa(r, "cetico", "A dúvida bem-vinda", "casa_kardec", "Kardec", "");
		k = conversa(r, "padre", "Duas crenças, uma mesa", "casa_kardec", "caridade", k);
		k = conversa(r, "senhora_discreta", "Infortúnios ocultos", "mansao", "caridade", "");
		r.m("liv_embrulho", Missoes.LIVROS, "Sem dizer quem foi", "vila", "Faça um Embrulho sem Nome e entregue a um morador da vila.", "Ajudar em segredo preserva a dignidade de quem recebe.",
				"O Evangelho segundo o Espiritismo, cap. XIII, item 4", "caridade", k, p -> DadosNarrativa.tem(p, "livro:embrulho"));
		conversa(r, "isabel", "Uma oficina no lar", "centro", "mediunidade", "");
		conversa(r, "raul_silva", "Conversar com quem sofre", "centro", "mediunidade", "liv_isabel");
		conversa(r, "salomao", "A cadeira do farmacêutico", "centro", "caridade", "liv_raul_silva");

		// Em Nosso Lar, seguindo a ordem da coleção.
		String a = conversa(r, "irmao_paulo", "Porta com nome e motivo", "nl_chegada", "caridade", "nl_despertar");
		a = conversa(r, "silveira", "Um velho conhecido", "nl_residencias", "caridade", a);
		a = conversa(r, "aniceto", "Pouca bagagem", "nl_comunicacao", "trabalho", a);
		a = conversa(r, "alexandre", "O aluno e o instrutor", "nl_esclarecimento", "estudo", a);
		a = conversa(r, "anacleto", "Antes de estender as mãos", "nl_auxilio", "passe", a);
		a = conversa(r, "jeronimo", "Nenhuma partida é igual", "nl_auxilio", "desencarnação", a);
		a = conversa(r, "hipolito", "O manual pequeno", "nl_elevacao", "Deus", a);
		a = conversa(r, "calderaro", "O castelo de três andares", "nl_esclarecimento", "progresso", a);
		a = conversa(r, "cipriana", "O que o amor alcança", "nl_regeneracao", "caridade", a);
		a = conversa(r, "gubio", "Vencer sem golpe", "nl_elevacao", "perturbação", a);
		a = conversa(r, "saldanha", "Do outro lado da raiva", "nl_oficinas", "progresso", a);
		a = conversa(r, "irma_clara", "A palavra que constrói", "nl_uniao", "caridade", a);
		a = conversa(r, "odila", "Mais cômodos no coração", "nl_residencias", "progresso", a);
		a = conversa(r, "aulus", "Quem escolhe as companhias", "nl_comunicacao", "mediunidade", a);
		a = conversa(r, "druso", "Plantar outra coisa hoje", "nl_governadoria", "leis morais", a);
		a = conversa(r, "silas", "E depois?", "nl_bosque", "caridade", a);
		a = leitura(r, "evolucao_em_dois_mundos", "Estudar devagar", "A alma cresce por esforço próprio. A biologia do livro é afirmação da obra, não ciência.", "Evolução em Dois Mundos, 1ª parte, cap. 19; 2ª parte, cap. 15", "perispírito", a);
		a = leitura(r, "mecanismos_da_mediunidade", "A estação do pensamento", "Sintonia: ligamo-nos a quem pensa de modo parecido. As comparações com a física têm limites.", "Mecanismos da Mediunidade, caps. 7 e 12", "mediunidade", a);
		a = conversa(r, "irmao_felix", "Três portas", "nl_uniao", "leis morais", a);
		a = conversa(r, "moreira", "Aprendiz de enfermeiro", "nl_hospital", "perturbação", a);
		a = conversa(r, "ribas", "Ficha não é sentença", "nl_hospital", "progresso", a);
		conversa(r, "ernesto", "Melhor tarde", "nl_biblioteca", "reencarnação", a);

		// Umbral: capítulo próprio, opcional e nunca sugerido sozinho.
		r.m("umb_livros", Missoes.UMBRAL, "Quem trabalha na neblina", "umb_posto", "Opcional: no posto, converse com Alfredo ou Orzil e responda à pergunta.", "Socorro se faz com escuta, firmeza e respeito.",
				"Os Mensageiros, cap. 21; Ação e Reação, cap. 5", "caridade", "umb_posto", p -> Conversa.respondeu(p, Personagens.get("alfredo")) || Conversa.respondeu(p, Personagens.get("orzil")));
	}
}
