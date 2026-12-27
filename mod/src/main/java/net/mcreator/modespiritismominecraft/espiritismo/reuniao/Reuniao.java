package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.AssentoLazer;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.npc.TrabalhadorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Uma reunião em andamento. O servidor conduz: cada {@link Passo} é uma fala, uma escolha, um momento de prece ou o exame da mensagem, e a tela de
 * cada participante só mostra o passo atual. Quem não tem a vez acompanha.
 */
public final class Reuniao {
	public enum Tipo {
		FALA, ESCOLHA, PRECE, EXAME, FIM
	}

	/** De quem é a voz: a tela usa cor e etiqueta próprias, para nunca confundir quem fala. */
	public enum Voz {
		NARRACAO, DIRIGENTE, GRUPO, PSICOFONIA, INTIMO
	}

	/** Como começar. Campos nulos: sorteio normal. */
	public record Opcoes(Fase fase, @Nullable String caso, @Nullable String mensagem, @Nullable Boolean semMedium) {
		public static final Opcoes COMUM = new Opcoes(Fase.ABERTURA, null, null, null);
	}

	static final class Participante {
		final UUID id;
		final Funcao funcao;
		final Mesa.Lugar lugar;
		/** Resposta ao passo atual, ou -1. */
		int resposta = -1;

		Participante(UUID id, Funcao funcao, Mesa.Lugar lugar) {
			this.id = id;
			this.funcao = funcao;
			this.lugar = lugar;
		}
	}

	static final class Passo {
		Fase fase;
		Tipo tipo = Tipo.FALA;
		Voz voz = Voz.NARRACAO;
		@Nullable
		Entity quem;
		String nome = "", texto = "";
		List<String> opcoes = List.of();
		/** Só esta função responde; null = todos. */
		@Nullable
		Funcao decide;
		int pulsos;
		@Nullable
		Mensagem mensagem;
		/** O que se passa dentro de quem tem esta função: os outros só veem a pessoa em silêncio. */
		@Nullable
		Funcao so;
		/** Espírito que está ali. Só vira texto para quem tem a faculdade de percebê-lo. */
		@Nullable
		Comunicante presente;
		/** Recebe as respostas de quem participou (pode faltar alguém). */
		@Nullable
		Consumer<Map<UUID, Integer>> fim;
	}

	private record Etapa(Fase fase, Runnable monta) {
	}

	static final int PACIENCIA_FALA = 20 * 20, PACIENCIA_ESCOLHA = 60 * 20;
	/** Abaixo disto a mesa está dispersa; acima do alto, serena. */
	static final int DISPERSO = 35, SERENO = 65;
	private static final String NA_PSICOFONIA = ", na psicofonia";
	private static final Set<String> NOMES_DE_LIVRO = Set.of("Eugênia", "Celina", "Raul", "Antônio", "Pedro", "Celso");

	final ServerLevel level;
	final Mesa mesa;
	final List<Participante> gente = new ArrayList<>();
	private final Opcoes opcoes;
	private final Deque<Etapa> etapas = new ArrayDeque<>();
	private final Deque<Passo> fila = new ArrayDeque<>();
	private final Map<Integer, FiguraEntity> mesaNpc = new LinkedHashMap<>();
	private final RandomSource sorte;
	private Entity dirigente;
	private @Nullable Vec3 dirigenteEstava;
	private float dirigenteGiro;
	private final Map<TrabalhadorEntity, Vec3> apoio = new LinkedHashMap<>();
	private @Nullable FiguraEntity medium, medium2, esclarecedor, leitor, espirito, mentor;
	private final boolean semMedium;
	private Passo atual;
	private int numero, desde, recolhimento, delta;
	private String motivo = "";
	private boolean acabou;
	// O que fica para o fim.
	private final List<String> ata = new ArrayList<>();
	private final Set<String> casosHoje = new HashSet<>();
	private final Map<UUID, Integer> exame = new LinkedHashMap<>();
	private @Nullable Mensagem examinada;
	private boolean recusou;

	Reuniao(ServerLevel level, Mesa mesa, Opcoes opcoes, ServerPlayer primeiro, Funcao funcao) {
		this.level = level;
		this.mesa = mesa;
		this.opcoes = opcoes;
		sorte = RandomSource.create(level.getGameTime() * 31 + mesa.centro().asLong());
		// De vez em quando ninguém da mediunidade pode vir; se quem joga é médium ou esclarece, a reunião já conta com isso.
		semMedium = opcoes.semMedium != null ? opcoes.semMedium
				: opcoes.caso == null && opcoes.mensagem == null && (funcao == Funcao.SUSTENTACAO || funcao == Funcao.DIRECAO) && Preparo.total(primeiro) > 0 && sorte.nextInt(6) == 0;
		recolhimento = 50 + (Preparo.naHora(level) ? 10 : 0);
		roteiro();
		while (!etapas.isEmpty() && etapas.getFirst().fase.ordinal() < opcoes.fase.ordinal())
			etapas.removeFirst();
	}

	// ================================================================ Gente

	private int lugarDe(Funcao f) {
		return switch (f) {
			case MEDIUM -> 0;
			case ESCLARECIMENTO -> 1;
			default -> {
				for (int i = mesa.lugares().size() - 1; i > 1; i--) {
					Mesa.Lugar x = mesa.lugares().get(i);
					if (gente.stream().noneMatch(g -> g.lugar == x))
						yield i;
				}
				yield -1;
			}
		};
	}

	/** Alguém pode entrar nesta função agora? */
	boolean vaga(Funcao f) {
		return !acabou && (!f.unica() || gente.stream().noneMatch(g -> g.funcao == f)) && lugarDe(f) >= 0 && !(semMedium && f == Funcao.MEDIUM);
	}

	/** Depois do estudo ninguém mais entra, para não quebrar o recolhimento. */
	boolean aberta() {
		return !acabou && (atual == null || atual.fase.ordinal() <= Fase.ESTUDO.ordinal());
	}

	boolean entrar(ServerPlayer p, Funcao f) {
		int i = lugarDe(f);
		if (!vaga(f) || i < 0 || f == Funcao.MEDIUM && !Mediunidade.tem(p, Faculdade.PSICOFONIA))
			return false;
		FiguraEntity saiu = mesaNpc.remove(i);
		if (saiu != null) {
			saiu.discard();
			if (saiu == medium)
				medium = null;
			if (saiu == esclarecedor)
				esclarecedor = null;
			if (saiu == medium2)
				medium2 = null;
			if (saiu == leitor)
				leitor = null;
		}
		Mesa.Lugar x = mesa.lugares().get(i);
		p.stopRiding();
		p.teleportTo(level, x.pos().x, x.pos().y, x.pos().z, Set.of(), x.giro(), 12F, true);
		if (!AssentoLazer.sentar(level, x.pos(), x.giro(), p))
			return false;
		gente.add(new Participante(p.getUUID(), f, x));
		if (atual != null)
			mostrar(p);
		return true;
	}

	/** Põe o grupo nos lugares que sobraram e chama quem dirige. */
	void reunir(@Nullable TrabalhadorEntity daCasa) {
		int n = mesa.lugares().size();
		for (int i = 0; i < n; i++) {
			Mesa.Lugar x = mesa.lugares().get(i);
			boolean funcional = i <= 3, meu = gente.stream().anyMatch(g -> g.lugar == x);
			if (meu || !funcional && n > 5 && gente.stream().anyMatch(g -> tapa(x, g.lugar)) || semMedium && (i == 0 || i == 2))
				continue;
			FiguraEntity f = FiguraEntity.criar(level, x.pos(), x.giro(), pessoa(mesa, i), FiguraEntity.Pose.SENTADA, false);
			if (f == null)
				continue;
			f.manter(100);
			mesaNpc.put(i, f);
		}
		boolean ha = gente.stream().anyMatch(g -> g.funcao == Funcao.MEDIUM);
		medium = ha ? null : mesaNpc.get(0);
		medium2 = mesaNpc.get(2);
		esclarecedor = mesaNpc.get(1);
		leitor = mesaNpc.get(3);
		if (daCasa != null) {
			dirigente = daCasa;
			dirigenteEstava = daCasa.position();
			dirigenteGiro = daCasa.getYRot();
			daCasa.stopRiding();
			daCasa.snapTo(mesa.cabeceira());
		} else {
			FiguraEntity f = FiguraEntity.criar(level, mesa.cabeceira(), 0, pessoa(mesa, 40), FiguraEntity.Pose.EM_PE, false);
			if (f != null)
				f.manter(100);
			dirigente = f;
		}
		for (TrabalhadorEntity t : level.getEntitiesOfClass(TrabalhadorEntity.class, new net.minecraft.world.phys.AABB(mesa.centro()).inflate(7, 2, 7)))
			if (t != daCasa)
				apoio.put(t, t.position());
		// Um amigo espiritual acompanha quem dirige; só aparece para quem tem vidência.
		Vec3 atras = mesa.cabeceira().subtract(mesa.meio()).multiply(1, 0, 1).normalize();
		mentor = FiguraEntity.criar(level, mesa.cabeceira().add(new Vec3(-atras.z, 0, atras.x).scale(0.9)), 0, Pessoa.de(Pessoa.de(7).id(), "voluntario_f_1"), FiguraEntity.Pose.EM_PE, true);
		if (mentor != null) {
			mentor.olhar(mesa.meio());
			mentor.manter(100);
		}
		seguir();
	}

	/** A cadeira logo ao lado, na direção da cabeceira, fica vazia: ali uma pessoa esconderia a sala inteira. */
	private boolean tapa(Mesa.Lugar x, Mesa.Lugar meu) {
		return x.frente() == meu.frente() && x.pos().distanceToSqr(meu.pos()) < 1.7 && x.pos().distanceToSqr(mesa.cabeceira()) < meu.pos().distanceToSqr(mesa.cabeceira());
	}

	/** As pessoas da casa são sempre as mesmas em cada mesa. Mulheres nos lugares pares, homens nos ímpares. */
	static Pessoa pessoa(Mesa mesa, int i) {
		boolean mulher = i % 2 == 0;
		int[] roupas = {0, 2, 4, 6, 8, 1, 5, 9};
		String visual = "morador_" + (mulher ? "f_" : "m_") + (i == 40 ? 6 : i == 6 || i == 5 ? 3 : roupas[Math.floorMod(i + (int) (mesa.centro().asLong() % 5), roupas.length)]);
		long id = mesa.centro().asLong() * 131 + i * 7919L;
		Pessoa p = Pessoa.de(id, visual);
		Set<String> usados = new HashSet<>(NOMES_DE_LIVRO);
		if (i != 40)
			for (int k = i % 2; k < i; k += 2)
				usados.add(pessoa(mesa, k).nome());
		for (int k = 1; usados.contains(p.nome()) && k < 40; k++)
			p = Pessoa.de(id + k * 104729L, visual);
		return p;
	}

	private String nomeDirigente() {
		return dirigente instanceof FiguraEntity f ? f.pessoa().nome() + ", na direção" : "Dirigente";
	}

	private static String nome(@Nullable Entity e) {
		return e instanceof FiguraEntity f ? f.pessoa().nome() : e == null ? "" : e.getName().getString();
	}

	private @Nullable Participante com(Funcao f) {
		return gente.stream().filter(g -> g.funcao == f).findFirst().orElse(null);
	}

	private @Nullable ServerPlayer jogador(Participante g) {
		return level.getServer().getPlayerList().getPlayer(g.id);
	}

	// ================================================================ Peças do roteiro

	private Passo passo(Tipo t, Voz v, @Nullable Entity quem, String nome, String texto) {
		Passo p = new Passo();
		p.tipo = t;
		p.voz = v;
		p.quem = quem;
		p.nome = nome;
		p.texto = texto;
		return p;
	}

	private Passo narra(String texto) {
		return passo(Tipo.FALA, Voz.NARRACAO, null, "", texto);
	}

	private Passo narra(Funcao so, String texto) {
		Passo p = narra(texto);
		p.so = so;
		return p;
	}

	private Passo dirige(String texto) {
		return passo(Tipo.FALA, Voz.DIRIGENTE, dirigente, nomeDirigente(), texto);
	}

	private Passo diz(@Nullable FiguraEntity quem, String papel, String texto) {
		return quem == null ? dirige(texto) : passo(Tipo.FALA, Voz.GRUPO, quem, nome(quem) + ", " + papel, texto);
	}

	/** Uma pessoa (a da função) decide; {@code padrao} vale se ela sair ou não responder. */
	private Passo decide(Passo p, Funcao f, List<String> opcoes, int padrao, java.util.function.IntConsumer fim) {
		p.tipo = Tipo.ESCOLHA;
		p.decide = f;
		if (p.voz == Voz.INTIMO)
			p.so = f;
		p.opcoes = opcoes;
		p.fim = m -> fim.accept(m.isEmpty() ? padrao : m.values().iterator().next());
		return p;
	}

	/** Todos respondem; {@code fim} recebe quantos escolheram cada opção, em média. */
	private Passo todos(Passo p, List<String> opcoes, Consumer<Map<UUID, Integer>> fim) {
		p.tipo = Tipo.ESCOLHA;
		p.opcoes = opcoes;
		p.fim = fim;
		return p;
	}

	private Passo prece(String texto, int pulsos, int cada, String porque) {
		Passo p = passo(Tipo.PRECE, Voz.NARRACAO, null, "Prece", texto);
		p.pulsos = pulsos;
		p.fim = m -> {
			double s = 0;
			for (int v : m.values())
				s += Mth.clamp(v, 0, pulsos);
			recolher((int) Math.round(s / Math.max(1, m.size()) * cada), porque);
		};
		return p;
	}

	private void recolher(int d, String porque) {
		int antes = recolhimento;
		recolhimento = Mth.clamp(recolhimento + d, 0, 100);
		delta += recolhimento - antes;
		if (d != 0)
			motivo = porque;
	}

	/** Entram já, antes do que estava na fila. */
	private void logo(Passo... p) {
		for (int i = p.length - 1; i >= 0; i--) {
			p[i].fase = atual.fase;
			fila.addFirst(p[i]);
		}
	}

	private void etapa(Fase f, Runnable monta) {
		etapas.add(new Etapa(f, monta));
	}

	private Passo mais(Fase f, Passo p) {
		p.fase = f;
		fila.add(p);
		return p;
	}

	// ================================================================ Roteiro

	private void roteiro() {
		etapa(Fase.ABERTURA, this::abertura);
		etapa(Fase.ESTUDO, () -> estudo(Fase.ESTUDO, "Vamos à leitura de hoje."));
		etapa(Fase.COMUNICACOES, this::antesDeOuvir);
		if (semMedium)
			etapa(Fase.COMUNICACOES, () -> estudo(Fase.COMUNICACOES, "Então ficamos com os livros. Mais uma leitura, com calma."));
		else {
			etapa(Fase.COMUNICACOES, () -> comunicacao(true));
			etapa(Fase.COMUNICACOES, () -> comunicacao(false));
		}
		etapa(Fase.EXAME, this::mensagem);
		etapa(Fase.ENCERRAMENTO, this::encerramento);
	}

	private void abertura() {
		Fase f = Fase.ABERTURA;
		if (com(Funcao.DIRECAO) != null) {
			mais(f, dirige("Hoje a direção é sua. Eu acompanho aqui do lado, e o grupo está com você."));
			mais(f, decide(passo(Tipo.ESCOLHA, Voz.INTIMO, null, "Sua vez de dirigir", "Todos esperam em silêncio. Como abrir a reunião?"), Funcao.DIRECAO,
					List.of("Com um discurso longo, para mostrar preparo.", "Com uma prece curta: amparo para todos e luz para distinguir a verdade.", "Chamando logo os Espíritos, para ganhar tempo."), 1, o -> {
						recolher(o == 1 ? 12 : -6, o == 1 ? "prece simples e sincera" : o == 0 ? "o discurso cansou a mesa" : "faltou sossegar primeiro");
						logo(narra(o == 1 ? "As palavras são poucas, e cabem todos nelas. A sala sossega." : o == 0 ? "Alguém disfarça um bocejo. Uma prece curta teria bastado." : "Um arrepio de pressa corre a mesa. Primeiro o silêncio; depois, a palavra."));
					}));
		} else
			mais(f, dirige("Boas-vindas a todos. Deixemos lá fora a pressa do dia. Aqui ninguém vem por curiosidade: viemos aprender e ajudar."));
		mais(f, prece("Silêncio e prece. Respire com a luz: quando ela encher o círculo, toque nela ou aperte Espaço.", 3, 4, "a prece uniu a mesa"));
		int k = sorte.nextInt(DISTRACOES.length);
		String[] d = DISTRACOES[k];
		mais(f, todos(passo(Tipo.ESCOLHA, Voz.INTIMO, null, "Seu pensamento", d[0]), List.of(d[1], d[2], d[3]), m -> {
			int boa = k % 3, soma = 0;
			for (int o : m.values())
				soma += o == boa ? 6 : -4;
			int media = m.isEmpty() ? 0 : soma / m.size();
			recolher(media, media > 0 ? "o pensamento voltou para a mesa" : "o pensamento se espalhou");
			logo(narra(media > 0 ? "O barulho fica do lado de fora. Aqui dentro, todos respiram juntos." : "Acontece com todo mundo. Basta notar e trazer o pensamento de volta."));
		}));
	}

	/** Situação e três atitudes; a boa é a de índice (linha % 3). */
	private static final String[][] DISTRACOES = {
			{"Alguém tosse, e a cadeira ao lado range. Você…", "volta com calma ao pensamento de paz.", "procura quem fez o barulho.", "comenta baixinho com quem está perto."},
			{"Vem a lembrança de uma conta por pagar. Você…", "faz as contas de cabeça.", "deixa a ideia passar, como um ônibus que não é o seu.", "suspira e olha o relógio."},
			{"Um cachorro late na rua. Você…", "torce para alguém reclamar com o dono.", "perde a paciência.", "inclui até o cachorro na prece e segue."},
			{"Você repara que uma pessoa da mesa está com os olhos cheios de água. Você…", "deseja o bem dela, em silêncio.", "pergunta ali mesmo o que houve.", "imagina mil histórias sobre ela."}};

	private void estudo(Fase f, String abre) {
		ServerPlayer alguem = gente.stream().map(this::jogador).filter(java.util.Objects::nonNull).findFirst().orElse(null);
		if (alguem == null)
			return;
		Estudo e = Preparo.estudo(alguem);
		mais(f, dirige(abre));
		Passo l = mais(f, diz(leitor, "na leitura", e.leitura()));
		l.texto = l.texto + "\n(Resumo de " + e.base() + ")";
		mais(f, todos(leitor == null ? dirige(e.pergunta()) : diz(leitor, "na leitura", e.pergunta()), e.opcoes(), m -> {
			long certas = m.values().stream().filter(o -> o == e.certa()).count();
			boolean bem = certas * 2 >= m.size();
			recolher(bem ? 6 : 1, bem ? "o estudo aproximou o grupo" : "conversar também é aprender");
			logo(dirige((bem ? "Isso mesmo. " : "Vamos pensar juntos: “" + e.opcoes().get(e.certa()) + "” ") + e.porque()));
		}));
		if (sorte.nextBoolean() && esclarecedor != null)
			mais(f, diz(esclarecedor, "da mesa", COMENTARIOS[sorte.nextInt(COMENTARIOS.length)]));
	}

	private static final String[] COMENTARIOS = {"Eu demorei a entender isso. Vim pela curiosidade e fiquei pela amizade.", "Lá em casa também funciona: quando todos se escutam, até a louça anda mais depressa.",
			"Eu anoto uma frase por semana e tento viver com ela. Tem semana que é difícil.", "Gosto quando a gente discorda com carinho. Aprendo mais."};

	private void antesDeOuvir() {
		Fase f = Fase.COMUNICACOES;
		if (semMedium)
			mais(f, dirige("Hoje quem trabalha na mediunidade não pôde vir. A reunião continua: ler, conversar e orar também é trabalho."));
		else {
			mais(f, dirige("Agora ouvimos quem vier. Ninguém é chamado pelo nome, ninguém é obrigado a falar. Quem sofre será bem recebido."));
			if (gente.stream().anyMatch(g -> g.funcao == Funcao.SUSTENTACAO))
				mais(f, narra("Sua parte é o amparo: enquanto os outros falam, a sua prece sustenta a mesa."));
		}
		if (recolhimento < DISPERSO)
			mais(f, prece("A mesa ainda está dispersa. Mais um instante de silêncio, todos juntos.", 3, 5, "a mesa sossegou"));
	}

	// ---------------------------------------------------------------- Uma comunicação

	private Comunicante sortear() {
		if (opcoes.caso != null && casosHoje.isEmpty() && Comunicante.TODOS.containsKey(opcoes.caso))
			return Comunicante.TODOS.get(opcoes.caso);
		List<Comunicante> l = new ArrayList<>(Comunicante.TODOS.values());
		l.removeIf(c -> casosHoje.contains(c.id()));
		List<ServerPlayer> ps = gente.stream().map(this::jogador).filter(java.util.Objects::nonNull).toList();
		// Primeiro quem prometeu voltar; depois quem ainda não veio; por fim, qualquer pessoa.
		for (int estado : new int[]{Preparo.VOLTA, Preparo.NUNCA}) {
			List<Comunicante> x = l.stream().filter(c -> ps.stream().anyMatch(p -> Preparo.caso(p, c.id()) == estado)).toList();
			if (!x.isEmpty())
				return x.get(sorte.nextInt(x.size()));
		}
		return l.get(sorte.nextInt(l.size()));
	}

	/** Estado da conversa com o Espírito que está falando. */
	private final class Conversa {
		final Comunicante c;
		final boolean volta;
		int pontos;
		/** Quem empresta a voz: figura, ou null se é um participante. */
		@Nullable
		FiguraEntity voz;
		boolean minha;

		Conversa(Comunicante c, boolean volta) {
			this.c = c;
			this.volta = volta;
			pontos = volta ? 1 : 0;
		}

		Entity corpo() {
			Participante g = minha ? com(Funcao.MEDIUM) : null;
			if (g != null)
				return jogador(g);
			if (minha) { // quem emprestava a voz saiu da mesa: outra pessoa continua
				minha = false;
				voz = medium2 != null ? medium2 : medium;
			}
			return voz;
		}

		Passo fala(String texto) {
			Entity e = corpo();
			Passo p = passo(Tipo.FALA, Voz.PSICOFONIA, e, nome(e) + NA_PSICOFONIA, texto);
			p.presente = c;
			return p;
		}
	}

	private void comunicacao(boolean primeira) {
		if (!primeira && recolhimento < DISPERSO) {
			mais(Fase.COMUNICACOES, dirige("A mesa se cansou. Ficamos por aqui com as comunicações, e está bem assim: qualidade vale mais do que quantidade."));
			return;
		}
		Comunicante c = sortear();
		casosHoje.add(c.id());
		boolean volta = gente.stream().map(this::jogador).anyMatch(p -> p != null && Preparo.caso(p, c.id()) == Preparo.VOLTA);
		Conversa v = new Conversa(c, volta);
		Fase f = Fase.COMUNICACOES;
		// O jogador médium recebe a primeira; na segunda, descansa ou aceita de novo.
		if (com(Funcao.MEDIUM) != null) {
			v.minha = true;
			mais(f, aproximacao(v, "Alguém se aproxima. " + c.sensacao() + " Os pensamentos ainda são seus, e a decisão também.", true));
		} else {
			v.voz = primeira || medium2 == null ? medium : medium2;
			if (v.voz == null)
				v.voz = medium2;
			if (v.voz == null) {
				mais(f, dirige("Faltou quem emprestasse a voz. Oremos por quem precisa. A prece chega do mesmo jeito."));
				return;
			}
			chegar(v);
			mais(f, narra(nome(v.voz) + " respira fundo, e a expressão do rosto muda. Continua consciente, com as mãos soltas sobre a mesa.")).presente = c;
			mais(f, passoComeco(v));
		}
	}

	private Passo aproximacao(Conversa v, String texto, boolean comPausa) {
		List<String> ops = new ArrayList<>(List.of("Consentir, com calma, e emprestar a voz.", "Recusar com serenidade: hoje, não."));
		if (comPausa)
			ops.add("Pedir um instante e orar antes de decidir.");
		return decide(passo(Tipo.ESCOLHA, Voz.INTIMO, v.corpo(), "O que você sente", texto), Funcao.MEDIUM, ops, 1, o -> {
			Participante g = com(Funcao.MEDIUM);
			ServerPlayer p = g == null ? null : jogador(g);
			if (o == 2) {
				logo(prece("Um instante só seu. Quando a luz encher o círculo, toque nela ou aperte Espaço.", 2, 3, "você se preparou com calma"), aproximacao(v, "A impressão continua ali, sem empurrar. " + v.c.sensacao(), false));
			} else if (o == 1 || p == null) {
				recusou = true;
				recolher(2, "a liberdade de recusar foi respeitada");
				v.minha = false;
				v.voz = medium2 != null ? medium2 : medium;
				Passo ok = dirige("Muito bem. Dizer não também é preparo. " + (v.voz == null ? "Seguimos em prece." : nome(v.voz) + " se oferece para continuar."));
				if (v.voz == null)
					logo(ok);
				else {
					chegar(v);
					logo(ok, passoComeco(v));
				}
			} else {
				recolher(3, "você consentiu com serenidade");
				chegar(v);
				logo(narra(Funcao.MEDIUM, "As ideias chegam antes das palavras. Você ouve a própria voz, sabe onde está e pode parar a qualquer momento."), passoComeco(v));
			}
		});
	}

	private Passo passoComeco(Conversa v) {
		return turno(v, 0, v.volta ? v.c.volta() + " " : "");
	}

	/** O Espírito diz algo e alguém responde: quem joga, se esclarece; se não, a pessoa da mesa. */
	private Passo turno(Conversa v, int i, String antes) {
		Comunicante.Turno t = v.c.turnos().get(i);
		Passo p = v.fala(antes + t.fala());
		if (com(Funcao.ESCLARECIMENTO) != null) {
			// Em ordem sorteada, para a escolha ser pelo que se diz e não pelo lugar.
			List<Comunicante.Resposta> rs = new ArrayList<>(t.respostas());
			for (int k = rs.size() - 1; k > 0; k--)
				java.util.Collections.swap(rs, k, sorte.nextInt(k + 1));
			return decide(p, Funcao.ESCLARECIMENTO, rs.stream().map(Comunicante.Resposta::texto).toList(), melhor(rs), o -> respondeu(v, i, rs.get(o), true));
		}
		p.fim = m -> {
			// Quem esclarece na casa tem experiência: acolhe quase sempre.
			List<Comunicante.Resposta> boas = t.respostas().stream().filter(r -> r.pontos() > 0).toList();
			Comunicante.Resposta r = boas.get(sorte.nextInt(boas.size()));
			Passo q = diz(esclarecedor, "no esclarecimento", r.texto());
			q.fim = x -> respondeu(v, i, r, false);
			if (i == 1 && v.minha)
				logo(filtro(v), q);
			else if (i == 1 && com(Funcao.DIRECAO) != null)
				logo(curiosidade(), q);
			else if (i == 1 && com(Funcao.SUSTENTACAO) != null)
				logo(prece("Sua prece ampara a conversa. Pense em paz para quem fala e para quem escuta.", 2, 3, "a sustentação amparou a conversa"), q);
			else
				logo(q);
		};
		return p;
	}

	private static int melhor(List<Comunicante.Resposta> rs) {
		int m = 0;
		for (int i = 1; i < rs.size(); i++)
			if (rs.get(i).pontos() > rs.get(m).pontos())
				m = i;
		return m;
	}

	private void respondeu(Conversa v, int i, Comunicante.Resposta r, boolean jogador) {
		v.pontos += r.pontos();
		if (jogador)
			recolher(r.pontos() > 0 ? 2 : -7, r.pontos() > 1 ? "sua palavra acolheu" : r.pontos() > 0 ? "sua palavra ajudou" : "a pressa feriu quem falava");
		if (i + 1 < v.c.turnos().size())
			logo(turno(v, i + 1, r.reacao() + "\n"));
		else {
			Passo p = v.fala(r.reacao());
			p.fim = m -> despedida(v);
			logo(p);
		}
	}

	/** Psicofonia consciente: a palavra passa por quem a empresta. */
	private Passo filtro(Conversa v) {
		return decide(passo(Tipo.ESCOLHA, Voz.INTIMO, v.corpo(), "O que você sente", "Antes de falar, você percebe a próxima frase: ela vem mais dura do que precisa. O que fazer?"), Funcao.MEDIUM,
				List.of("Dizer o sentido por inteiro, sem a grosseria.", "Deixar sair do jeito que veio, aos gritos.", "Respirar, abrir os olhos e fazer uma pausa."), 2, o -> {
					recolher(o == 1 ? -5 : 4, o == 1 ? "a mesa se assustou" : "você manteve o equilíbrio");
					if (o == 0)
						v.pontos++;
					logo(narra(Funcao.MEDIUM, o == 0 ? "A dor aparece inteira, e ninguém sai ferido. É para isso que serve a sua atenção."
							: o == 1 ? "A voz sobe, e todos se encolhem. Você podia ter barrado: a voz é sua." : "Você toma um gole de água. O Espírito espera. Nada se perdeu, e a conversa continua."));
				});
	}

	private Passo curiosidade() {
		return decide(diz(mesaNpc.get(5) != null ? mesaNpc.get(5) : mesaNpc.get(4), "da mesa", "Posso perguntar uma coisa? Queria saber o nome completo e em que rua essa pessoa morava."), Funcao.DIRECAO,
				List.of("Agora não. Primeiro o cuidado; a curiosidade pode esperar.", "Pode. Pergunte também o número da casa.", "Que pergunta boba! Fique em silêncio!"), 0, o -> {
					recolher(o == 0 ? 5 : -5, o == 0 ? "você cuidou do rumo com gentileza" : o == 1 ? "a conversa virou interrogatório" : "a bronca doeu na mesa");
					logo(narra(o == 0 ? "A pessoa sorri, sem se ofender, e fecha os olhos em prece." : o == 1 ? "A voz hesita e se perde com tantas perguntas. O sossego demora a voltar." : "Faz-se um silêncio, mas não é o silêncio bom. Dá para corrigir sem humilhar."));
				});
	}

	private void despedida(Conversa v) {
		int total = v.pontos + (recolhimento >= SERENO ? 1 : recolhimento < DISPERSO ? -1 : 0);
		int estado = total >= 5 ? Preparo.ENCAMINHADO : Preparo.VOLTA;
		boolean fechou = total < 2;
		String fim = estado == Preparo.ENCAMINHADO ? v.c.aceita() : fechou ? v.c.fecha() : v.c.acalma();
		Passo adeus = v.fala(fim);
		adeus.fim = m -> partir(estado == Preparo.ENCAMINHADO);
		for (Participante g : gente) {
			ServerPlayer p = jogador(g);
			if (p != null)
				Preparo.caso(p, v.c.id(), estado);
		}
		ata.add(v.c.quem() + ": " + (estado == Preparo.ENCAMINHADO ? "despediu-se em paz." : fechou ? "ainda não quis ouvir. A porta fica aberta." : "saiu com mais calma e pode voltar."));
		Passo fecho = dirige(estado == Preparo.ENCAMINHADO ? "Vá em paz. Quem nos ajuda do outro lado cuida de você agora." : fechou ? "Ninguém se perde. Os amigos espirituais acompanham, e nós seguimos em prece." : "Volte quando quiser. Um passo por vez também chega lá.");
		if (com(Funcao.DIRECAO) != null)
			logo(decide(passo(Tipo.ESCOLHA, Voz.INTIMO, null, "Sua vez de dirigir", "A conversa chegou ao ponto. A voz ficou embargada, e a mesa também se comoveu. E agora?"), Funcao.DIRECAO,
					List.of("Prolongar, para ver o que mais aparece.", "Encerrar com carinho e uma prece curta.", "Cortar a conversa no meio e chamar outro."), 1, o -> {
						recolher(o == 1 ? 5 : -5, o == 1 ? "a despedida veio na hora certa" : "a mesa perdeu o compasso");
					}), adeus, fecho);
		else
			logo(adeus, fecho);
	}

	/** O Espírito aparece atrás da cadeira de quem empresta a voz (visível só para videntes). */
	private void chegar(Conversa v) {
		partir(false);
		Entity e = v.corpo();
		if (e == null)
			return;
		Mesa.Lugar x = mesa.lugares().stream().min(java.util.Comparator.comparingDouble(q -> q.pos().distanceToSqr(e.position()))).orElseThrow();
		Vec3 atras = x.pos().add(x.frente().getUnitVec3().scale(-0.95));
		espirito = FiguraEntity.criar(level, new Vec3(atras.x, x.bloco().getY(), atras.z), x.giro(), Pessoa.de(v.c.id().hashCode(), v.c.visual()), FiguraEntity.Pose.EM_PE, true);
		if (espirito != null)
			espirito.manter(100);
	}

	private void partir(boolean bem) {
		if (espirito != null) {
			if (bem)
				for (ServerPlayer p : level.players())
					if (Mediunidade.percebe(p, espirito)) // quem não vê não recebe nem as partículas
						level.sendParticles(p, ParticleTypes.END_ROD, false, false, espirito.getX(), espirito.getY() + 1.2, espirito.getZ(), 14, 0.25, 0.6, 0.25, 0.02);
			espirito.discard();
			espirito = null;
		}
	}

	// ---------------------------------------------------------------- A mensagem e o exame

	private Mensagem sortearMensagem() {
		if (opcoes.mensagem != null && Mensagem.TODAS.containsKey(opcoes.mensagem))
			return Mensagem.TODAS.get(opcoes.mensagem);
		List<ServerPlayer> ps = gente.stream().map(this::jogador).filter(java.util.Objects::nonNull).toList();
		// Mesa dispersa atrai brincalhões; mesa serena, conselhos simples. Nada é garantido.
		int r = sorte.nextInt(100);
		Mensagem.Tipo t = recolhimento >= SERENO ? r < 50 ? Mensagem.Tipo.BOA : r < 75 ? Mensagem.Tipo.VAZIA : Mensagem.Tipo.MISTIFICADORA
				: recolhimento >= DISPERSO ? r < 30 ? Mensagem.Tipo.BOA : r < 60 ? Mensagem.Tipo.VAZIA : Mensagem.Tipo.MISTIFICADORA : r < 10 ? Mensagem.Tipo.BOA : r < 35 ? Mensagem.Tipo.VAZIA : Mensagem.Tipo.MISTIFICADORA;
		List<Mensagem> l = Mensagem.TODAS.values().stream().filter(m -> m.tipo() == t).toList();
		long menos = l.stream().mapToLong(m -> ps.stream().mapToLong(p -> Preparo.vista(p, m.id())).sum()).min().orElse(0);
		List<Mensagem> x = l.stream().filter(m -> ps.stream().mapToLong(p -> Preparo.vista(p, m.id())).sum() == menos).toList();
		return x.get(sorte.nextInt(x.size()));
	}

	private void mensagem() {
		Fase f = Fase.EXAME;
		partir(false);
		Mensagem msg = sortearMensagem();
		examinada = msg;
		gente.forEach(g -> {
			ServerPlayer p = jogador(g);
			if (p != null)
				Preparo.ver(p, msg.id());
		});
		String inteira = String.join(" ", msg.trechos().stream().map(Mensagem.Trecho::texto).toList()) + "\n(assina: " + msg.assina() + ")";
		FiguraEntity voz = medium != null ? medium : medium2;
		boolean minha = com(Funcao.MEDIUM) != null && !recusou;
		if (semMedium || voz == null && !minha) {
			mais(f, dirige("Temos uma mensagem da semana passada, passada a limpo. Vamos ler e examinar juntos."));
			mais(f, diz(leitor, "na leitura", inteira));
		} else if (minha) {
			Participante g = com(Funcao.MEDIUM);
			mais(f, passo(Tipo.FALA, Voz.INTIMO, jogador(g), "O que você sente", "Uma última ideia pede passagem. " + msg.sensacao() + " Você a repassa, sem dar por certo quem é.")).so = Funcao.MEDIUM;
			mais(f, passo(Tipo.FALA, Voz.PSICOFONIA, jogador(g), nome(jogador(g)) + NA_PSICOFONIA, inteira));
		} else {
			mais(f, narra("Quase no fim, " + nome(voz) + " ergue a cabeça. Há mais uma mensagem."));
			mais(f, passo(Tipo.FALA, Voz.PSICOFONIA, voz, nome(voz) + NA_PSICOFONIA, inteira));
		}
		mais(f, dirige("Quem assina importa pouco. Importa o que está dito. Vamos examinar trecho por trecho, com carinho e sem medo de recusar."));
		Passo e = mais(f, passo(Tipo.EXAME, Voz.GRUPO, null, "Exame em grupo", "Clique em cada trecho para dizer se ele serve ou não serve."));
		e.mensagem = msg;
		e.fim = m -> {
			int soma = 0;
			for (var x : m.entrySet()) {
				int n = msg.acertos(x.getValue());
				exame.put(x.getKey(), n);
				soma += n;
			}
			boolean bem = !m.isEmpty() && soma * 3 >= m.size() * msg.trechos().size() * 2;
			recolher(bem ? 6 : 0, "o exame foi feito com cuidado");
			ata.add("Mensagem " + switch (msg.tipo()) {
				case BOA -> "boa";
				case VAZIA -> "vazia";
				case MISTIFICADORA -> "mistificadora";
			} + ": " + (msg.tipo() == Mensagem.Tipo.BOA ? "guardada pelo conteúdo." : "posta de lado, sem briga."));
			logo(dirige((bem ? "Bem visto. " : "Todos podemos nos enganar; por isso examinamos juntos. ") + msg.conclusao()));
		};
	}

	// ---------------------------------------------------------------- Encerramento

	private void encerramento() {
		Fase f = Fase.ENCERRAMENTO;
		partir(false);
		mais(f, todos(dirige("Vamos encerrar com gratidão. Em quem pensamos nesta prece?"), List.of("Em quem passou por aqui hoje e ainda sofre.", "Em alguém que eu amo e está longe.", "Em alguém com quem eu preciso fazer as pazes."), m -> {
			recolher(4, "a gratidão uniu a mesa");
			int o = m.isEmpty() ? 0 : m.values().iterator().next();
			logo(narra(m.size() > 1 ? "Cada pessoa guarda um nome no pensamento. Ninguém precisa dizer em voz alta."
					: o == 0 ? "O bom pensamento vai junto com eles, como um agasalho." : o == 1 ? "A distância encurta um pouco quando se deseja o bem." : "É o pedido mais difícil. Só de pensar nele, alguma coisa já amolece."));
		}));
		mais(f, prece("Prece de encerramento. Respire com a luz, sem pressa.", 2, 3, "a mesa termina unida"));
		mais(f, dirige("Graças a Deus. Tomem um pouco de água, conversem baixinho e voltem para casa em paz. Tudo aqui é gratuito, como sempre."));
		Passo r = mais(f, passo(Tipo.FIM, Voz.NARRACAO, null, "O que fica desta reunião", ""));
		r.fim = m -> encerrar();
	}

	// ================================================================ Andamento

	private void seguir() {
		while (fila.isEmpty() && !etapas.isEmpty())
			etapas.removeFirst().monta.run();
		if (fila.isEmpty()) {
			encerrar();
			return;
		}
		atual = fila.removeFirst();
		numero++;
		desde = 0;
		gente.forEach(g -> g.resposta = -1);
		if (atual.tipo == Tipo.FIM)
			concluir();
		if (atual.quem instanceof FiguraEntity || atual.quem instanceof TrabalhadorEntity)
			Sons.conversa(atual.quem);
		for (Participante g : List.copyOf(gente)) {
			ServerPlayer p = jogador(g);
			if (p != null) {
				if (atual.tipo == Tipo.PRECE)
					Sons.prece(p);
				mostrar(p);
			}
		}
		delta = 0;
		motivo = "";
	}

	/** Quem chegou à última página participou: o histórico e o exercício valem igual em todas as funções. */
	private void concluir() {
		for (Participante g : gente) {
			ServerPlayer p = jogador(g);
			if (p == null)
				continue;
			Preparo.concluir(p, level, g.funcao);
			Mediunidade.desenvolver(p, 1);
			Moralidade.ganhoRotina(p, 2, "Participou da reunião");
		}
	}

	/** Resposta de um participante ao passo {@code n}. */
	void responder(ServerPlayer p, int n, int valor) {
		Participante g = gente.stream().filter(x -> x.id.equals(p.getUUID())).findFirst().orElse(null);
		if (g == null || acabou || n != numero || g.resposta >= 0 || !vez(g))
			return;
		int max = switch (atual.tipo) {
			case ESCOLHA -> atual.opcoes.size() - 1;
			case PRECE -> atual.pulsos;
			case EXAME -> (1 << atual.mensagem.trechos().size()) - 1;
			default -> 0;
		};
		g.resposta = Mth.clamp(valor, 0, max);
		conferir(false);
	}

	private boolean vez(Participante g) {
		return atual.tipo != Tipo.ESCOLHA || atual.decide == null || atual.decide == g.funcao;
	}

	private void conferir(boolean esgotou) {
		List<Participante> devem = gente.stream().filter(this::vez).toList();
		if (!esgotou && !devem.isEmpty() && devem.stream().anyMatch(g -> g.resposta < 0)) {
			gente.forEach(g -> {
				ServerPlayer p = jogador(g);
				if (p != null && gente.size() > 1)
					mostrar(p);
			});
			return;
		}
		Map<UUID, Integer> m = new LinkedHashMap<>();
		for (Participante g : devem)
			if (g.resposta >= 0)
				m.put(g.id, g.resposta);
		Passo era = atual;
		if (era.fim != null)
			era.fim.accept(m);
		if (!acabou)
			seguir();
	}

	void tick() {
		if (acabou)
			return;
		for (Participante g : List.copyOf(gente)) {
			ServerPlayer p = jogador(g);
			if (p == null || !p.isAlive() || p.level() != level || !(p.getVehicle() instanceof AssentoLazer)) {
				ModEspiritismoMinecraftMod.LOGGER.debug("Reunião: {} deixou a mesa (veículo {})", g.id, p == null ? null : p.getVehicle());
				sair(g);
			}
		}
		if (gente.isEmpty()) {
			encerrar();
			return;
		}
		desde++;
		if (desde % 20 == 0) {
			mesaNpc.values().forEach(f -> f.manter(60));
			for (Entity e : new Entity[]{dirigente, espirito, mentor})
				if (e instanceof FiguraEntity f)
					f.manter(60);
		}
		if (dirigente instanceof TrabalhadorEntity t)
			firmar(t, mesa.cabeceira());
		else if (dirigente instanceof FiguraEntity f && desde % 10 == 0)
			f.olhar(foco());
		apoio.forEach(this::firmar);
		// Com mais gente na mesa, quem se distraiu não prende os outros.
		if (gente.size() > 1 && desde > (atual.tipo == Tipo.FALA ? PACIENCIA_FALA : PACIENCIA_ESCOLHA))
			conferir(true);
	}

	private Vec3 foco() {
		return atual != null && atual.quem != null && atual.quem != dirigente ? atual.quem.position() : mesa.meio();
	}

	private void firmar(TrabalhadorEntity t, Vec3 onde) {
		if (t.isRemoved())
			return;
		t.getNavigation().stop();
		if (t.position().distanceToSqr(onde) > 0.04)
			t.snapTo(onde);
		Vec3 d = foco().subtract(onde);
		float y = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
		t.setYRot(y);
		t.setYBodyRot(y);
		t.setYHeadRot(y);
	}

	void sair(ServerPlayer p) {
		gente.stream().filter(g -> g.id.equals(p.getUUID())).findFirst().ifPresent(this::sair);
		if (gente.isEmpty())
			encerrar();
	}

	private void sair(Participante g) {
		if (!gente.remove(g))
			return;
		ServerPlayer p = jogador(g);
		if (p != null)
			levantar(p, g);
		if (acabou || gente.isEmpty())
			return;
		if (atual != null && (atual.decide == g.funcao || gente.stream().filter(this::vez).allMatch(x -> x.resposta >= 0)))
			conferir(true);
	}

	private void levantar(ServerPlayer p, Participante g) {
		if (p.getVehicle() instanceof AssentoLazer)
			p.stopRiding();
		PacotesReuniao.fechar(p);
		if (p.level() != level || !p.isAlive() || p.distanceToSqr(g.lugar.pos()) > 9)
			return;
		// De pé no chão, ao lado ou atrás da cadeira.
		var b = g.lugar.bloco();
		var t = g.lugar.frente().getOpposite();
		for (var q : List.of(b.relative(t), b.relative(t).relative(t.getClockWise()), b.relative(t).relative(t.getCounterClockWise()), b.relative(t.getClockWise()), b.relative(t.getCounterClockWise()), b.above()))
			if (net.mcreator.modespiritismominecraft.espiritismo.seguranca.TeleporteSeguro.seguro(level, q)) {
				p.teleportTo(level, q.getX() + 0.5, q.getY(), q.getZ() + 0.5, Set.of(), p.getYRot(), p.getXRot(), true);
				return;
			}
	}

	void encerrar() {
		if (acabou)
			return;
		acabou = true;
		partir(false);
		mesaNpc.values().forEach(Entity::discard);
		if (mentor != null)
			mentor.discard();
		if (dirigente instanceof TrabalhadorEntity t && dirigenteEstava != null && !t.isRemoved()) {
			t.snapTo(dirigenteEstava);
			t.setYRot(dirigenteGiro);
		} else if (dirigente instanceof FiguraEntity f)
			f.discard();
		for (Participante g : List.copyOf(gente)) {
			gente.remove(g);
			ServerPlayer p = jogador(g);
			if (p != null)
				levantar(p, g);
		}
	}

	boolean acabou() {
		return acabou;
	}

	// ---------------------------------------------------------------- Para os testes e a ferramenta

	Passo atual() {
		return atual;
	}

	int numero() {
		return numero;
	}

	int recolhimento() {
		return recolhimento;
	}

	boolean semMedium() {
		return semMedium;
	}

	List<String> ata() {
		return ata;
	}

	// ================================================================ Tela

	private static ListTag textos(List<String> l) {
		ListTag t = new ListTag();
		l.forEach(s -> t.add(StringTag.valueOf(s)));
		return t;
	}

	private void mostrar(ServerPlayer p) {
		CompoundTag t = quadro(p);
		if (t != null)
			PacotesReuniao.mandar(p, "passo", t);
	}

	/** O que a própria faculdade de quem joga acrescenta; "" para quem não percebe Espíritos. Cada faculdade dá só o que é dela. */
	private String percebido(ServerPlayer p, Comunicante c) {
		List<String> l = new ArrayList<>();
		if (espirito != null && Mediunidade.percebe(p, espirito))
			l.add("Você vê uma pessoa em pé, atrás da cadeira.");
		if (Mediunidade.tem(p, Faculdade.AUDIENCIA))
			l.add("Você também ouve uma voz que os outros não ouvem: " + c.quem().substring(0, 1).toLowerCase(java.util.Locale.ROOT) + c.quem().substring(1) + ".");
		if (Mediunidade.tem(p, Faculdade.SENSIBILIDADE))
			l.add("Você sente uma presença " + switch (c.tipo()) {
				case SOFREDOR -> "cansada";
				case ARREPENDIDO -> "triste e quieta";
				case REVOLTADO -> "pesada e agitada";
				case FAMILIAR -> "serena";
			} + ".");
		return String.join(" ", l);
	}

	/** O passo atual como esta pessoa o vive. Nada do que ela não percebe sai do servidor. */
	@Nullable
	CompoundTag quadro(ServerPlayer p) {
		Participante g = gente.stream().filter(x -> x.id.equals(p.getUUID())).findFirst().orElse(null);
		if (g == null || atual == null)
			return null;
		boolean alheio = atual.so != null && atual.so != g.funcao;
		CompoundTag t = new CompoundTag();
		t.putInt("numero", numero);
		t.putInt("fase", atual.fase.ordinal());
		t.putInt("tipo", atual.tipo.ordinal());
		t.putInt("voz", (alheio ? Voz.NARRACAO : atual.voz).ordinal());
		t.putInt("quem", atual.quem == null || atual.quem.isRemoved() ? -1 : atual.quem.getId());
		t.putString("nome", alheio ? "" : atual.voz == Voz.PSICOFONIA && atual.quem == p ? "Você" + NA_PSICOFONIA : atual.nome);
		if (alheio) {
			Participante dono = com(atual.so);
			String quem = dono == null ? "" : nome(jogador(dono));
			t.putString("texto", quem.isEmpty() ? "A mesa espera em silêncio." : quem + (atual.so == Funcao.MEDIUM ? " respira fundo, de olhos fechados. A mesa acompanha em prece." : " pensa um instante antes de falar."));
		} else
			t.putString("texto", atual.texto);
		t.put("opcoes", textos(alheio ? List.of() : atual.opcoes));
		if (atual.presente != null)
			t.putString("percebe", percebido(p, atual.presente));
		t.putInt("funcao", g.funcao.ordinal());
		t.putInt("recolhimento", recolhimento);
		t.putInt("delta", delta);
		t.putString("motivo", motivo);
		t.putInt("pulsos", atual.pulsos);
		boolean minha = vez(g) && g.resposta < 0;
		t.putBoolean("vez", minha);
		if (!minha)
			t.putString("espera", atual.decide != null && atual.decide != g.funcao ? "A escolha é de quem está na função: " + atual.decide.nome : "Esperando as outras pessoas da mesa…");
		if (atual.mensagem != null) {
			t.putString("assina", atual.mensagem.assina());
			t.putString("base", atual.mensagem.base());
			t.put("trechos", textos(atual.mensagem.trechos().stream().map(Mensagem.Trecho::texto).toList()));
			t.put("porques", textos(atual.mensagem.trechos().stream().map(Mensagem.Trecho::porque).toList()));
			int certo = 0;
			for (int i = 0; i < atual.mensagem.trechos().size(); i++)
				if (atual.mensagem.trechos().get(i).serve())
					certo |= 1 << i;
			t.putInt("certo", certo);
		}
		if (atual.tipo == Tipo.FIM) {
			List<String> l = new ArrayList<>(ata);
			if (semMedium)
				l.addFirst("Sem médium, com estudo: a reunião valeu do mesmo jeito.");
			if (exame.containsKey(g.id) && examinada != null)
				l.add("Seu exame: " + exame.get(g.id) + " de " + examinada.trechos().size() + " trechos bem vistos.");
			l.add("Próximo encontro: " + Preparo.proxima(level.getOverworldClockTime() + (Preparo.naHora(level) ? 24000 - Math.floorMod(level.getOverworldClockTime(), 24000L) : 0)) + ".");
			t.put("ata", textos(l));
		}
		return t;
	}
}
