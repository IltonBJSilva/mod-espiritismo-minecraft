package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;

import net.mcreator.modespiritismominecraft.espiritismo.itens.Obras;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Os 12 volumes da coleção "A Vida no Mundo Espiritual" que ainda não eram item (Nosso Lar já existe em itens.Obras).
 * Todo o texto é RESUMO ORIGINAL do mod, feito das notas de leitura em docs/leituras_andre_luiz; não há trecho da obra
 * (psicografia protegida por direitos autorais). As idades e o cenário de cada livro ficam no próprio livro.
 */
public final class Volumes {
	private Volumes() {
	}

	public static final Map<String, Obras.Obra> TODOS = new LinkedHashMap<>();
	private static final String CHICO = "André Luiz (atribuído), psic. F. C. Xavier", DUPLA = "André Luiz (atribuído), psic. F. C. Xavier e W. Vieira";

	private static Obras.Secao s(String t, String x) {
		return new Obras.Secao(t, x);
	}

	private static void v(String id, String titulo, String ano, String autor, String enredo, String ideias, String personagens, String pergunta) {
		TODOS.put(id, new Obras.Obra(id, autor, List.of(
				s(titulo, "Coleção A Vida no Mundo Espiritual. FEB, " + ano + ".\n\nEste volume é um RESUMO escrito para o jogo. Não traz trechos do livro."),
				s("Do que trata", enredo), s("Ideias para levar", ideias), s("Quem você encontra", personagens), s("Para pensar", pergunta),
				s("Como ler", "Obra mediúnica atribuída ao Espírito André Luiz, posterior a Kardec. As descrições do plano espiritual são deste livro, não das obras básicas. Agache e use para abrir a ficha na Biblioteca. O livro completo está nas edições da FEB."))));
	}

	static {
		v("os_mensageiros", "Os Mensageiros", "1944", CHICO,
				"André Luiz torna-se aprendiz de Aniceto, ao lado de Vicente. Ouve médiuns que prometeram muito e falharam, passa por um posto de socorro dirigido por Alfredo e trabalha na Terra a partir da casa humilde de Isabel. (caps. 1 a 51)",
				"Servir sem exigir resultado. Falar menos do que se pratica. Mediunidade não se cobra. O perdão pode vir por etapas. (caps. 7 a 13, 27, 44)",
				"No jogo: Aniceto e Vicente (Comunicação), Isabel (Centro) e Alfredo (posto do Umbral).", "Que tarefa simples eu venho adiando à espera de uma tarefa importante?");
		v("missionarios_da_luz", "Missionários da Luz", "1945", CHICO,
				"Com o instrutor Alexandre, André Luiz vê uma reunião mediúnica por dentro, um socorro noturno, o serviço de passes e o preparo de uma reencarnação que depende do perdão de um antigo inimigo. (caps. 1 a 20)",
				"Médium é pessoa, não máquina. Prece é sinceridade, não repetição. A ajuda existe sempre, mas não substitui o esforço de quem a recebe. (caps. 1, 6, 19)",
				"No jogo: Alexandre (Esclarecimento), Anacleto e Manassés (Auxílio).", "Em que ponto eu espero que alguém faça a parte que é minha?");
		v("obreiros_da_vida_eterna", "Obreiros da Vida Eterna", "1946", CHICO,
				"A equipe de Jerônimo, com o padre Hipólito, Luciana e André Luiz, ampara cinco trabalhadores do bem no fim da vida física. A base é a Casa Transitória, dirigida por Zenóbia. (caps. 1 a 20)",
				"A morte é continuação e cada partida é diferente. Preparo, desapego e serviço contam mais que rótulo religioso. (caps. 11, 12, 15)",
				"No jogo: Jerônimo (Auxílio), Hipólito (Elevação) e Zenóbia (posto do Umbral).", "Que palavra de carinho eu não quero deixar para depois?");
		v("no_mundo_maior", "No Mundo Maior", "1947", CHICO,
				"Com o Assistente Calderaro, André Luiz acompanha o socorro a mentes em desequilíbrio. A Irmã Cipriana resolve pelo sentimento o que o conhecimento sozinho não alcança. (caps. 1 a 20)",
				"A mente é comparada a um castelo de três andares: hábito, esforço e ideal. Adoecer por dentro é ficar preso num só andar. É uma imagem de estudo, não um diagnóstico. (caps. 3 e 4)",
				"No jogo: Calderaro (Escola) e Cipriana (Regeneração).", "Em que andar da casa eu passei o dia de hoje?");
		v("libertacao", "Libertação", "1949", CHICO,
				"O instrutor Gúbio, Elói e André Luiz vão a uma cidade governada por Espíritos revoltados para libertar uma jovem perseguida. Em vez de lutar, escutam. Saldanha, que chefiava a perseguição, muda de lado. (caps. 2 a 20)",
				"O mal não se vence com golpe: vence-se com prece, paciência, verdade e serviço. Antes do sermão, reparar a injustiça. (caps. 1, 12, 20)",
				"No jogo: Gúbio (Elevação) e Saldanha (Oficinas).", "Há alguém que eu combato e nunca escutei?");
		v("entre_a_terra_e_o_ceu", "Entre a Terra e o Céu", "1954", CHICO,
				"A prece de uma menina põe em movimento um socorro que dura anos. Odila, mãe desencarnada e ciumenta, é convencida pelo amor de Irmã Clara e passa a proteger a família que perturbava. (caps. 1 a 40)",
				"Amor não é posse. A verdade se oferece aos poucos. A família junta amigos e desafetos antigos para que aprendam a se amar. (caps. 19, 26, 39)",
				"No jogo: Irmã Clara (União Divina), Blandina (Jardins de cura) e Odila (Residências).", "Em que relação eu confundo carinho com posse?");
		v("nos_dominios_da_mediunidade", "Nos Domínios da Mediunidade", "1955", CHICO,
				"Durante cerca de uma semana, o Assistente Áulus mostra a André Luiz e Hilário como funciona uma reunião mediúnica, com o dirigente Raul Silva, e outros casos bons e maus. (caps. 1 a 30)",
				"Cada um atrai companhias parecidas com os próprios pensamentos. Mediunidade é serviço, não prêmio. Mensagem se examina, venha de quem vier. (caps. 1, 5, 13, 16)",
				"No jogo: Áulus (Comunicação) e Raul Silva (Centro).", "Que pensamento de costume anda escolhendo as minhas companhias?");
		v("acao_e_reacao", "Ação e Reação", "1957", CHICO,
				"Na Mansão Paz, casa de socorro dirigida por Druso, André Luiz e Hilário estudam casos ligados à lei de causa e efeito, guiados pelo bem-humorado Silas. (caps. 1 a 20)",
				"Causa e efeito não é castigo. O bem de hoje pode aliviar o efeito do mal de ontem. Nunca se deve apontar a dor de alguém como prova de culpa. (caps. 7, 18; cuidado do mod)",
				"No jogo: Druso (Governadoria), Silas (Bosque) e Orzil (posto do Umbral).", "Que bem eu posso fazer hoje a respeito de um erro antigo?");
		v("evolucao_em_dois_mundos", "Evolução em Dois Mundos", "1958", DUPLA,
				"Livro de estudo, sem enredo. A 1ª parte trata do corpo espiritual e da caminhada da alma nos dois planos; a 2ª responde a vinte temas em perguntas curtas. Foi recebido por dois médiuns em cidades diferentes. (Nota ao Leitor)",
				"A alma cresce devagar, por esforço próprio, e pode mudar de rumo todos os dias. Ninguém nasce para o mal. O passe não dispensa o médico. (1ª parte, cap. 20; 2ª parte, caps. 14 e 18; o cuidado médico é orientação do mod)",
				"Este livro não tem personagens. A biologia que ele cita é afirmação da obra, dos anos 1950: não use como ciência.", "Que pequena mudança de rumo cabe no dia de hoje?");
		v("mecanismos_da_mediunidade", "Mecanismos da Mediunidade", "1960", DUPLA,
				"Livro de estudo, sem enredo. Explica a mediunidade como encontro de pensamentos, com comparações de circuito, ímã e televisão, e trata de psicografia, vidência, passe, animismo, obsessão e prece. (caps. 1 a 26)",
				"Sintonia: ligamo-nos a quem pensa de modo parecido. O próprio autor avisa que as comparações têm limites. A faculdade é comum; o que diferencia é a conduta. (caps. 7, 12, 25)",
				"Este livro não tem personagens. A física que ele cita serve de comparação: não é prova científica.", "Se o meu pensamento fosse uma estação de rádio, o que estaria tocando agora?");
		v("sexo_e_destino", "Sexo e Destino", "1963", DUPLA,
				"Duas famílias do Rio de Janeiro, enredadas em mentiras e mágoas, são amparadas por Irmão Félix sem que ele condene ninguém. O próprio perseguidor, Moreira, vira enfermeiro. O livro trata de temas adultos. (1ª e 2ª partes)",
				"Afeto pede responsabilidade. Ninguém é caso perdido. Três barreiras contra o mal: não o guardar no sentimento, não alimentá-lo no pensamento, não o espalhar na palavra. (2ª parte, cap. 11)",
				"No jogo: Félix (União Divina), Moreira (Hospital), Damiana (posto do Umbral) e Salomão (Centro).", "O que eu ia contar hoje sobre alguém e posso deixar de contar?");
		v("e_a_vida_continua", "E a Vida Continua...", "1968", CHICO,
				"Evelina e Ernesto se conhecem doentes, desencarnam e acordam num hospital tão comum que pensam estar curados. Com aulas, conversas e serviço, aceitam a nova vida e ajudam as famílias que deixaram. (caps. 1 a 26)",
				"Ninguém mente a quem chega nem o obriga a saber antes da hora. Conhecer a história de alguém serve para compreender. Nunca é tarde para rever um engano. (caps. 6, 10, 11, 22)",
				"No jogo: Evelina (Jardins), Ernesto (Biblioteca), Ribas (Hospital) e Irmão Cláudio (Escola).", "Se tudo continua, o que eu gostaria de já ir arrumando?");
	}

	static WrittenBookContent conteudo(String id) {
		Obras.Obra o = TODOS.get(id);
		return new WrittenBookContent(Filterable.passThrough(""), o.autor(), 0, Obras.paginas(o), true);
	}

	/** A pilha do volume (ou do livro Nosso Lar / de Kardec, que já existem em itens.Obras). EMPTY se não houver. */
	public static ItemStack criar(String obra) {
		var item = RegistroPersonagens.VOLUMES.get(obra);
		return item == null ? Obras.criar(obra) : new ItemStack(item.get());
	}

	static boolean temPaginas(ItemStack s) {
		return s.has(DataComponents.WRITTEN_BOOK_CONTENT);
	}
}
