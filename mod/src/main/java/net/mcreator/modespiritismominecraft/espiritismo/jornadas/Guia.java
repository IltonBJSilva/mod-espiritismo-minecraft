package net.mcreator.modespiritismominecraft.espiritismo.jornadas;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.ClasseEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias;

import java.util.ArrayList;
import java.util.List;

/**
 * Livro de Missões: guia passo a passo para quem começa no survival. O servidor monta as páginas com o progresso e as
 * escolhas do jogador, por isso o "Para você agora" muda conforme o caminho, o plano e o estado dele. Trechos
 * {@code {k:nome}} viram a tecla configurada no cliente.
 */
public final class Guia {
	private Guia() {
	}

	/** Suba a cada versão com conteúdo novo: quem já jogava recebe o aviso e a página "Novidades" uma vez. */
	public static final int EDICAO = 5;
	private static final String DADO = "guia:recebido", EDICAO_VISTA = "guia:edicao";

	/** Tipos de linha. PASSO e FEITO mostram a caixa de progresso; com {@code missao}, a linha é clicável e passa a seguir. */
	public static final int TITULO = 0, TEXTO = 1, PASSO = 2, FEITO = 3, DICA = 4;

	public record Linha(int tipo, String texto, String missao) {
	}

	public record Pagina(String titulo, List<Linha> linhas) {
	}

	private static final class Escritor {
		final List<Linha> l = new ArrayList<>();

		Escritor t(String s) {
			l.add(new Linha(TITULO, s, ""));
			return this;
		}

		Escritor p(String s) {
			l.add(new Linha(TEXTO, s, ""));
			return this;
		}

		Escritor d(String s) {
			l.add(new Linha(DICA, s, ""));
			return this;
		}

		Escritor c(boolean feito, String s) {
			l.add(new Linha(feito ? FEITO : PASSO, s, ""));
			return this;
		}

		Escritor m(Player p, Missoes.Missao m, String antes) {
			int e = Missoes.estado(p, m);
			l.add(new Linha(e == Missoes.CONCLUIDA ? FEITO : PASSO, antes + m.titulo() + ": " + m.objetivo(), e == Missoes.DISPONIVEL ? m.id() : ""));
			return this;
		}
	}

	// ---------------------------------------------------------------- Sugestões: mudam com as escolhas e o momento

	/** Até {@code max} missões que fazem sentido AGORA, da mais importante para a menos. */
	public static List<Missoes.Missao> sugestoes(Player p, int max) {
		List<Missoes.Missao> r = new ArrayList<>();
		Missoes.Missao seguida = Central.seguida(p);
		if (seguida != null && Missoes.visivel(p, seguida) && Missoes.estado(p, seguida) == Missoes.DISPONIVEL)
			r.add(seguida);
		Lugares.Plano aqui = Lugares.Plano.de(p.level());
		// 1) O tutorial vem primeiro, na Terra. 2) Missões do caminho escolhido. 3) O que dá para fazer neste plano.
		if (aqui == Lugares.Plano.TERRA && Jornada.etapa(p) < Jornada.CONCLUIDA)
			juntar(p, r, max, m -> m.capitulo().equals(Missoes.INICIO));
		juntar(p, r, Math.min(max, r.size() + 2), m -> m.capitulo().equals(Missoes.CAMINHO));
		juntar(p, r, max, m -> plano(m) == aqui && !DadosNarrativa.tem(p, "lugar:" + m.lugar()));
		juntar(p, r, max, m -> plano(m) == aqui);
		juntar(p, r, max, m -> m.lugar().isEmpty() && !m.capitulo().equals(Missoes.COMUNIDADE));
		return r;
	}

	private static Lugares.Plano plano(Missoes.Missao m) {
		Lugares.Lugar l = Lugares.get(m.lugar());
		return l == null ? null : l.plano();
	}

	private static void juntar(Player p, List<Missoes.Missao> r, int max, java.util.function.Predicate<Missoes.Missao> f) {
		for (Missoes.Missao m : Missoes.TODAS.values()) {
			if (r.size() >= max)
				return;
			boolean noUmbral = Lugares.Plano.de(p.level()) == Lugares.Plano.UMBRAL;
			if (!r.contains(m) && f.test(m) && (noUmbral || !m.capitulo().equals(Missoes.UMBRAL)) && Missoes.visivel(p, m) && Missoes.estado(p, m) == Missoes.DISPONIVEL)
				r.add(m);
		}
	}

	/** Frase curta sobre o momento do jogador. */
	static String momento(Player p) {
		Lugares.Plano aqui = Lugares.Plano.de(p.level());
		if (aqui == Lugares.Plano.UMBRAL)
			return "Você está no Umbral. Ninguém fica aqui para sempre: aperte {k:pedir_ajuda} para chamar os socorristas ou siga o farol até um Posto de Socorro.";
		if (Perturbacao.get(p) >= Perturbacao.LIMIAR_PERTURBADO)
			return "Você está perturbado e precisa de cuidado antes de ajudar os outros. Faça uma prece ({k:prece}), descanse numa cama ou procure o atendimento fraterno do Centro.";
		if (aqui == Lugares.Plano.NOSSO_LAR)
			return "Você está em Nosso Lar. Converse com os moradores, conheça os Ministérios de aeróbus e, quando quiser, volte à Terra pelo atril do Ministério do Auxílio.";
		if (Jornada.etapa(p) < Jornada.CONCLUIDA)
			return "Você está nos primeiros passos. Siga a seta no canto da tela: ela aponta o próximo objetivo.";
		ClasseEspiritual c = Moralidade.classe(p);
		if (c == ClasseEspiritual.NENHUMA)
			return "Você já conhece o básico. Volte ao Dirigente do Centro para escolher como quer servir.";
		return "Você escolheu servir como " + c.nome + ". Há missões próprias desse caminho no capítulo \"" + Missoes.CAMINHO + "\".";
	}

	// ---------------------------------------------------------------- Páginas

	public static List<Pagina> paginas(Player p) {
		List<Pagina> r = new ArrayList<>();
		r.add(agora(p));
		r.add(comecar(p));
		r.add(new Pagina("Teclas e telas", teclas()));
		r.add(new Pagina("Itens e receitas", receitas()));
		r.add(lugares(p));
		r.add(new Pagina("Quem procurar", pessoas()));
		r.add(new Pagina("Suas escolhas", escolhas(p)));
		r.add(new Pagina("Morrer e renascer", planos()));
		r.add(experimentar(p));
		r.add(new Pagina("Novidades", novidades()));
		return r;
	}

	private static Pagina agora(Player p) {
		Escritor e = new Escritor().p(momento(p)).t("Boas opções agora (clique para seguir)");
		List<Missoes.Missao> s = sugestoes(p, 5);
		for (Missoes.Missao m : s)
			e.m(p, m, "");
		if (s.isEmpty())
			e.p("Nada pendente por aqui. Veja todas as missões em {k:jornadas} ou viaje para outro lugar.");
		int[] l = Central.lugares(p);
		long feitas = Missoes.TODAS.values().stream().filter(m -> Missoes.visivel(p, m) && Missoes.estado(p, m) == Missoes.CONCLUIDA).count();
		long total = Missoes.TODAS.values().stream().filter(m -> Missoes.visivel(p, m)).count();
		e.t("Seu progresso").p("Missões concluídas: " + feitas + " de " + total + ". Lugares descobertos: " + l[0] + " de " + l[1] + ".");
		return new Pagina("Para você agora", e.d("Perdeu-se? Abra este livro: esta página muda conforme onde você está e o que escolheu.").l);
	}

	private static Pagina comecar(Player p) {
		int et = Jornada.etapa(p);
		Escritor e = new Escritor().p("O mod funciona dentro do survival normal: junte madeira, comida e abrigo como sempre e faça a jornada no seu ritmo.").t("Primeiro dia");
		e.c(false, "Pegue madeira, faça uma bancada e guarde comida: você vai precisar dela para sobreviver e para partilhar.");
		e.p("Cada passo da jornada tem uma seta no canto da tela, com direção e distância.").t("A jornada, passo a passo");
		for (Missoes.Missao m : Missoes.TODAS.values())
			if (m.capitulo().equals(Missoes.INICIO))
				e.m(p, m, "");
		e.t("Depois disso").c(Lugares.descoberto(p, "casa_kardec"), "Encontre a Casa de Allan Kardec.").c(Lugares.descoberto(p, "mansao"), "Visite a Mansão do Caminho e ajude um setor.")
				.c(DadosNarrativa.valor(p, "doacoes", 0) > 0, "Faça uma doação numa Caixa de Doações.").c(et >= Jornada.CONCLUIDA, "Abra {k:jornadas} e escolha a próxima missão.");
		return new Pagina("Comece por aqui", e.d("Não existe ordem obrigatória depois dos primeiros passos.").l);
	}

	private static List<Linha> teclas() {
		return new Escritor().t("Teclas").p("{k:jornadas}  Missões e lugares (também no botão do inventário)").p("{k:prece}  Prece: acalma, ajuda Espíritos perturbados e fluidifica a água das jarras")
				.p("{k:habilidade}  Habilidade do caminho que você escolheu").p("{k:pedir_ajuda}  Pedir ajuda no plano espiritual").p("{k:diario_umbral}  Diário do Umbral").p("{k:efeitos_perturbacao}  Diminuir ou desligar os efeitos de perturbação na tela")
				.p("{k:musica_do_mod}  Ligar ou desligar as músicas do mod (sem tecla de fábrica: escolha uma em Controles)")
				.d("Para trocar as teclas: Opções, Controles, Espiritismo.").t("Comandos úteis (não precisam de trapaças)").p("/jornadas  abre as missões. /guia  abre este livro.").p("/diario  sua história. /mapa  pontos conhecidos.")
				.p("/biblioteca  livros, glossário e trilhas. /agenda  atividades de Nosso Lar.").p("/espiritismo_som musica desligar  cala as músicas do mod (também: ambiente, tudo; e ligar).").p("/centro  coordenadas do Centro Espírita. /moralidade  suas condutas até aqui.").l;
	}

	private static List<Linha> receitas() {
		return new Escritor().p("As receitas aparecem no livro de receitas da bancada. As mais úteis no começo:").t("Para ajudar alguém").p("Sopa Fraterna: tigela, cenoura, batata e beterraba.")
				.p("Cesta Básica: pão, batata, cenoura e maçã.").p("Agasalho: 8 lãs em forma de camisa.").p("Caixa de Doações: tábuas e lajes. Coloque-a no chão e clique com um desses itens.").t("Para estudar")
				.p("O Livro dos Espíritos: livro, corante branco e saco de tinta.").p("Catálogo da Biblioteca: livro, papel e corante amarelo.").p("Estante Espírita: estante e livro.").t("Para se orientar")
				.p("Bússola Espiritual: bússola e livro. Clique para apontar o Centro; agachado, os locais especiais.").p("Mapa dos Caminhos: mapa vazio e pena.").p("Diário de Jornada: livro, pena e corante azul.")
				.p("Livro de Missões (este): livro e papel.").t("Para cuidar").p("Jarra d'água: 7 vidros e um balde de água. A prece por perto fluidifica a água.").p("Manta de Repouso: 6 lãs.")
				.p("Pão Caseiro: 3 trigos e açúcar.").p("Kit de Higiene: papel, lã, farinha de osso e graveto.").p("Flor de Gratidão: flor, papel e linha. Ofereça a alguém.").t("Para montar o seu Centro ou a sua casa")
				.p("Banco do Salão: 3 lajes, 3 tábuas e 2 gravetos (dá dois).").p("Cadeira de Estudo e Cadeira de Passe: tábuas e lã.").p("Filtro de Barro: tijolos, carvão e uma laje.").p("Luminária de Mesa: tocha, vidraças e pepitas de ouro.")
				.p("Vaso de Flores: 3 flores e 3 tijolos.").p("Globo de Estudo: lã azul, corante verde, pepitas de ouro e tábua.").p("Máquina de Escrever: ferro, botão e papel.").p("Mural do Evangelho: tábuas, papel e livro.")
				.p("Retrato da Galeria dos Pioneiros: gravetos, papel e corante marrom. Clique para ler; agache e clique para trocar.").p("Folhas lilases ou alaranjadas: 8 folhas de carvalho e corante roxo ou laranja.").t("Para estudar as obras").p("Ficha de Estudo: papel e saco de tinta.").p("Caderneta de Livros: livro, pena e linha.")
				.d("Nenhum item é amuleto. Passe e água fluidificada são apoio e não substituem tratamento médico.").l;
	}

	private static Pagina lugares(Player p) {
		Escritor e = new Escritor().p("Clique num lugar da lista para segui-lo. Os da Terra ficam no mundo normal, em terreno novo: explore regiões que você ainda não visitou.");
		for (Lugares.Plano plano : Lugares.Plano.values()) {
			e.t(plano.nome);
			for (Lugares.Lugar l : Lugares.TODOS.values()) {
				if (l.plano() != plano || !Lugares.visivel(p, l))
					continue;
				List<Missoes.Missao> ab = Missoes.abertasEm(p, l.id());
				boolean achou = Lugares.descoberto(p, l.id());
				e.l.add(new Linha(achou ? FEITO : PASSO, l.nome() + (ab.isEmpty() ? "" : " (" + ab.size() + (ab.size() == 1 ? " missão aberta)" : " missões abertas)")), ab.isEmpty() ? "" : ab.get(0).id()));
			}
		}
		return new Pagina("Lugares", e.l);
	}

	private static List<Linha> pessoas() {
		return new Escritor().p("Clique com o botão direito para conversar. Quem tem nome sobre a cabeça costuma ter algo a dizer ou a pedir.").t("No Centro Espírita").p("Dirigente: conduz os primeiros passos e a escolha do caminho.")
				.p("Passista: passe e água fluidificada.").p("Evangelizadora, Médium e Orador: histórias, explicações e palestras.").t("Pelo mundo").p("Allan Kardec e Amélie Boudet: na Casa de Allan Kardec.")
				.p("Voluntários da Mansão do Caminho: cada setor diz o que precisa. Clique com o item na mão.").p("No Colégio Allan Kardec há uma evangelizadora. Nos outros lugares novos, leia o livro no atril da entrada ou da sala.")
				.p("Personagens dos livros: aparecem nos lugares ligados à sua obra. O capítulo \"Pelos livros\" mostra quem procurar.").p("Quem tem fome: procure a coluna de fumaça acima da pessoa e ofereça comida.").t("Espíritos")
				.p("Encarnada, a maioria das pessoas não vê, não ouve e não sente Espírito nenhum: nem fica sabendo se há algum por perto. As ideias parecem suas, e a escolha é sempre sua. Só alguns médiuns percebem, e cada um de um jeito.")
				.p("Vidente: vê, mas não ouve. Clique com o botão direito para prestar atenção aos gestos.").p("Audiente: ouve, mas não vê. Agache perto da voz e fique em silêncio para conversar.")
				.p("Sensitivo: sente que há alguém, com impressão boa ou ruim, e nada mais.").p("Quem escreve ou empresta a voz só faz isso com calma, em estudo ou reunião.")
				.p("Quem não percebe ajuda do mesmo jeito: com a prece ({k:prece}), o estudo e o bem. Um Espírito em desequilíbrio não é inimigo: a prece abre a conversa, e escutar com paciência é o que ajuda. Ele pode precisar de mais de uma conversa.").t("Em Nosso Lar")
				.p("Clarêncio, Lísias, Laura, Narcisa e outros personagens do livro Nosso Lar recebem você na colônia.").p("Os outros moradores têm nome, casa, trabalho e rotina próprios. Cada um responde conforme o que já aprendeu e se lembra de você.").l;
	}

	private static List<Linha> escolhas(Player p) {
		ClasseEspiritual c = Moralidade.classe(p);
		return new Escritor().p("Suas escolhas mudam as missões, as conversas e o lugar para onde você vai ao desencarnar.").t("O caminho" + (c == ClasseEspiritual.NENHUMA ? "" : ": " + c.nome))
				.p("Médium: psicografia, estudo e reunião mediúnica.").p("Doutrinador: palavra de paz para quem está em conflito.").p("Trabalhador: caridade, prece e perseverança.").d("Escolhe-se com o Dirigente, no fim dos primeiros passos.").t("A conduta")
				.p("Ajudar, estudar, plantar e cuidar de animais elevam a sua moralidade. Ferir inocentes a diminui. Recusar uma tarefa ou explorar nunca tira nada.")
				.p("A caridade é discreta: o jogo não mostra pontos na hora.").t("As conversas").p("Nas histórias dos moradores, cada resposta conta. Um desfecho ruim sempre pode ser reparado depois.")
				.p("Histórias que você já concluiu: " + Historias.TODAS.values().stream().filter(h -> Historias.concluida(p, h)).count() + " de " + Historias.TODAS.size() + ".").l;
	}

	private static List<Linha> planos() {
		return new Escritor().p("Morrer no survival não é o fim: é uma passagem para outra parte do mod.").t("Para onde vou?").p("Moralidade alta: Nosso Lar, onde você é acolhido.").p("Moralidade baixa: o Umbral, região de sofrimento passageiro, com Postos de Socorro.")
				.p("No meio-termo: uma breve perturbação e a volta à Terra.").t("Como sair do Umbral").p("Aperte {k:pedir_ajuda}, aceite o socorro ou siga o farol até um Posto.").t("Como voltar à Terra")
				.p("Em Nosso Lar, clique duas vezes no atril de reencarnação do Ministério do Auxílio.").d("O que você aprendeu continua com você. Os itens ficam: antes de partir, guarde-os num baú.").t("Em sonho").p("Ao dormir, às vezes você visita o plano espiritual e volta ao acordar.").l;
	}

	/** Roteiro para experimentar cada sistema do mod no survival, sem trapaças. */
	private static Pagina experimentar(Player p) {
		Escritor e = new Escritor().p("Um roteiro para conhecer o mod inteiro no survival. A marca aparece quando você já fez.");
		String cap = "";
		for (Missoes.Missao m : Missoes.TODAS.values()) {
			if (!Missoes.visivel(p, m) || m.capitulo().equals(Missoes.INICIO))
				continue;
			if (!m.capitulo().equals(cap))
				e.t(cap = m.capitulo());
			int est = Missoes.estado(p, m);
			e.l.add(new Linha(est == Missoes.CONCLUIDA ? FEITO : PASSO, m.titulo() + (est == Missoes.BLOQUEADA ? " (depois de: " + Missoes.get(m.requer()).titulo() + ")" : ""), est == Missoes.DISPONIVEL ? m.id() : ""));
		}
		return new Pagina("Experimentar tudo", e.l);
	}

	private static List<Linha> novidades() {
		return new Escritor().t("Lugares").p("Cidades grandes, com prédios, torres, hospital, livraria, creche e centros espíritas, ligadas por estradas asfaltadas com pontes, túneis e placas. O comando /cidades mostra as mais próximas.").p("Na Terra: Colégio Allan Kardec, casa de Pedro Leopoldo, consultório dos pobres, horta comunitária e Gruta da Prece.")
				.p("No Umbral: Posto Central com muralhas e enfermarias, Casa Transitória e postos avançados, protegidos por escudo e ronda.").p("Nosso Lar agora é uma cidade enorme, em forma de estrela, com 36 estações de aeróbus. Do Mirante da Terra, ao sul, vê-se a Terra no céu.").t("Pessoas").p("Moradores com aparência humana nas cidades, nas vilas do mod e na Mansão do Caminho.")
				.p("Milhares de moradores em Nosso Lar, cada um com nome, história e rotina.").p("Personagens das obras e a Galeria dos Pioneiros.").p("Espírito em sofrimento agora se ajuda com escuta e paciência, e não só com prece.")
				.p("A cidade é grande demais para ir a pé a todo lugar: clique no aeróbus ou no atril da estação para embarcar com os moradores.").t("Objetos e sons").p("Livro de Missões, itens em 3D e nove móveis para o seu Centro ou a sua casa.").p("Músicas, sons de ambiente e efeitos. O volume está em Opções, Sons; {k:musica_do_mod} liga e desliga.")
				.d("Em mundos antigos, os lugares novos só surgem em terreno ainda não explorado.").l;
	}

	// ---------------------------------------------------------------- Abrir e entregar

	public static void abrir(ServerPlayer p) {
		if (p.connection != null && p.connection.hasChannel(PacotesJornadas.AbrirGuia.TYPE))
			PacketDistributor.sendToPlayer(p, new PacotesJornadas.AbrirGuia(0, paginas(p)));
	}

	/** Primeira entrada: entrega o livro e começa a seguir a primeira missão. Depois, avisa uma vez por edição. */
	public static void aoEntrar(Player p) {
		boolean primeira = DadosNarrativa.marcar(p, DADO);
		if (primeira) {
			ItemStack livro = new ItemStack(RegistroJornadas.LIVRO_MISSOES.get());
			if (!p.getInventory().add(livro))
				p.drop(livro, false);
			if (Central.seguida(p) == null)
				Central.seguirEmSilencio(p, Missoes.proxima(p, null));
			p.sendSystemMessage(Component.literal("Você recebeu o Livro de Missões. ").withStyle(ChatFormatting.GOLD)
					.append(Component.literal("Clique com o botão direito nele, ou aperte ").withStyle(ChatFormatting.YELLOW)).append(Component.keybind("key.mod_espiritismo_minecraft.jornadas").withStyle(ChatFormatting.WHITE))
					.append(Component.literal(", para saber o que fazer e aonde ir. ").withStyle(ChatFormatting.YELLOW)).append(Central.botao("[Abrir agora]", "/guia")));
		} else if (DadosNarrativa.valor(p, EDICAO_VISTA, 0) < EDICAO) {
			p.sendSystemMessage(Component.literal("O mod foi atualizado. Veja o que mudou no Livro de Missões. ").withStyle(ChatFormatting.GOLD).append(Central.botao("[Abrir]", "/guia")));
		}
		DadosNarrativa.definir(p, EDICAO_VISTA, EDICAO);
	}
}
