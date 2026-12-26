package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Uma conversa com escolhas. Regra pura (sem mundo nem rede): recebe a pessoa, o que ela guarda do jogador e o momento,
 * e devolve quadros com a fala e as respostas possíveis. Cada tom tem uma chance conforme a confiança e o jeito dela.
 */
public final class Dialogo {
	/** Quando e onde a conversa acontece. {@code outro}: alguém que a pessoa conhece; {@code noticia}: fato recente ou null. */
	public record Momento(int dia, String saudacao, boolean noite, boolean chuva, boolean estudou, int moral, Pessoa outro, @Nullable String noticia) {
	}

	/** O que a conversa provoca fora dela. */
	public interface Efeitos {
		void noticia(String texto);

		void bomAto(String motivo);

		void aspereza();

		/** O jogador entrega comida que traz consigo; false se não tem. */
		default boolean darComida() {
			return false;
		}

		/** Aceitou ir à festa; devolve onde e quando será. */
		default String festa() {
			return "";
		}

		/** Passa a conhecer {@code o}, com um pouco da confiança de quem apresentou. */
		default void conhecer(Pessoa o) {
		}

		/** Recebe uma flor de quem agradece. */
		default void presente() {
		}
	}

	/** @param chance 0 a 100, ou -1 sem teste */
	public record Opcao(Atitude atitude, String texto, int chance, Supplier<Quadro> fazer) {
	}

	/**
	 * @param motivo por que deu certo ou não ("" = nada a explicar); sem opções, a conversa acabou
	 * @param segundo numa conversa a três, quem fala é a outra pessoa
	 */
	public record Quadro(String fala, String motivo, int confianca, List<Opcao> opcoes, boolean segundo) {
		public Quadro(String fala, String motivo, int confianca, List<Opcao> opcoes) {
			this(fala, motivo, confianca, opcoes, false);
		}
	}

	/** Assuntos que dependem do mundo (família, humor, promessas...), postos na conversa por quem a abre. */
	interface Extras {
		/** Uma saudação que passa na frente das outras, ou null. */
		@Nullable
		Quadro abrir(Dialogo d);

		void opcoes(Dialogo d, List<Opcao> o);

		/** Quanto o humor de hoje ajuda ou atrapalha. */
		int tato();

		void soube(int bits);
	}

	private record Pergunta(String texto, String[] respostas, String[] reacoes, String[] lembrancas) {
	}

	private static final Pergunta[] PERGUNTAS = {
			new Pergunta("Se você achasse uma carteira cheia na rua, o que fazia?",
					new String[]{"Procurava o dono até achar.", "Entregava a alguém de confiança.", "Sinceramente? Ficaria em dúvida."},
					new String[]{"Até achar! Gostei. Eu também tento, mas canso no segundo dia.", "É, cada um ajuda até onde alcança.", "Pelo menos você é gente de verdade. Todo mundo diz que devolve na hora."},
					new String[]{"Outro dia achei uma carteira e lembrei de você, que procuraria o dono até achar. Procurei. Achei!", "Achei um guarda-chuva e entreguei na portaria, como você faria com a carteira.",
							"Lembra que você disse que ficaria em dúvida com a carteira? Pensei muito nisso. A dúvida também é honesta."}),
			new Pergunta("Você que anda por aí: é melhor ter razão ou ter paz?", new String[]{"Paz. Razão a gente discute depois.", "Razão. Paz com mentira não dura.", "Os dois, mas dá trabalho."},
					new String[]{"Minha avó dizia o mesmo, com outras palavras e uma colher de pau.", "Hum. Dura mesmo, mas faz sentido.", "Dá trabalho! Isso devia estar escrito na entrada da cidade."},
					new String[]{"Ontem deixei uma discussão para lá, por causa daquela sua conversa de escolher a paz. Dormi tão bem.", "Falei uma verdade difícil em casa. Lembrei que você prefere a razão. No fim, foi bom.",
							"Continuo tentando ter razão e paz, como você disse. Dá trabalho mesmo."}),
			new Pergunta("Se pudesse voltar atrás e mudar um dia da sua vida, você mudava?", new String[]{"Mudava. E pediria desculpa a alguém.", "Não. Até o erro me ensinou.", "Só voltava para abraçar de novo."},
					new String[]{"Então quem sabe ainda dá tempo. Desculpa não tem prazo.", "Isso é coragem ou é cansaço? Brincadeira. Achei bonito.", "Ai. Essa me pegou desprevenid{o|a}."},
					new String[]{"Você me disse que voltaria para pedir desculpa. Pois eu pedi a minha esta semana.", "Fiquei com aquilo que você falou: até o erro ensina. Me ajudou num dia ruim.",
							"Desde que você falou em voltar para abraçar, abracei todo mundo lá em casa. Acharam que eu estava doente."}),
			new Pergunta("O que você faz quando alguém te trata mal?", new String[]{"Tento entender o que houve com a pessoa.", "Digo que não gostei, com calma.", "Fico com raiva um tempo. Depois passa."},
					new String[]{"Eu queria ter essa paciência antes das nove da manhã.", "Com calma é a parte difícil, né?", "Ufa. Achei que só eu era assim."},
					new String[]{"Um freguês gritou comigo e eu lembrei de você. Perguntei se estava tudo bem. Ele desabou.", "Falei \"não gostei\" com calma, igual você faz. Funcionou. Estou até agora sem acreditar.",
							"Fiquei com raiva ontem e pensei: depois passa, como você disse. Passou."})};

	final Pessoa p;
	final Vinculo v;
	final Momento m;
	final Efeitos efeitos;
	final RandomSource r;
	private @Nullable Extras extras;
	private @Nullable Motivo motivo;
	private final Set<Atitude> tentadas = EnumSet.noneOf(Atitude.class);
	private boolean trabalho, sobre, novidade, comoVai, perguntou, rude, desculpa, estranho;
	private int assuntos;

	public Dialogo(Pessoa p, Vinculo v, Momento m, Efeitos efeitos, RandomSource r) {
		this.p = p;
		this.v = v;
		this.m = m;
		this.efeitos = efeitos;
		this.r = r;
	}

	/** A pessoa veio até o jogador por este motivo. */
	public Dialogo comMotivo(@Nullable Motivo m) {
		motivo = m;
		return this;
	}

	Dialogo comExtras(Extras e) {
		extras = e;
		return this;
	}

	private void soube(int bits) {
		if (extras != null)
			extras.soube(bits);
	}

	// ================================================================ Iniciativa

	private Quadro chegada() {
		Motivo x = motivo;
		motivo = null;
		List<Opcao> o = new ArrayList<>();
		switch (x) {
			case PEDIDO -> {
				o.add(livre("Tenho comida aqui. Leve com você.", () -> {
					if (!efeitos.darComida())
						return centro(um("Você procurou em todos os bolsos! Valeu a intenção. Se achar um pão, me chama.", "Não tem nada aí, né? Tudo bem, obrigad{o|a} por olhar."), "Traga pão, sopa, maçã ou outra comida.");
					efeitos.bomAto("Ajudou uma família com " + p.nome());
					efeitos.noticia(p.nomeCompleto() + " e gente boa daqui juntaram comida para uma família do bairro.");
					return centro(um("Nossa, na hora certa! Vou levar agora mesmo. E não digo que foi você, se preferir.", "Que alívio. Hoje tem jantar naquela casa."), "Confiança +" + v.mudar(9) + ". Caridade é fazer o bem sem humilhar quem recebe.");
				}));
				o.add(livre("Hoje não tenho, mas quero saber como eles estão.", () -> centro(um("Já ajuda. O mais velho arrumou serviço; falta só atravessar este mês.", "Estão firmes. Ninguém desiste quando se sente acompanhado."), "Confiança +" + v.mudar(4) + ".")));
				o.add(livre("Agora não posso.", () -> centro(um("Sem problema. Eu vou pedindo de porta em porta.", "Tudo bem. Fica para outra."), "Dizer não com respeito não magoa ninguém.")));
				return quadro(um("Tem uma família aqui perto que está sem ter o que jantar. Já consegui arroz. Você teria alguma comida?", "É que uns vizinhos estão passando aperto. Estou juntando o que cada um pode dar. Tem alguma coisa de comer aí?"), "", o);
			}
			case CONVITE -> {
				o.add(livre("Vou, sim!", () -> centro(um("Que alegria! ", "Oba! Vou guardar um pedaço de bolo. ", "Isso! Pode levar quem quiser. ") + efeitos.festa(), "Confiança +" + v.mudar(5) + ".")));
				o.add(livre("Obrigado pelo convite, mas hoje não dá.", () -> centro(um("Pena! Mas fica o convite para a próxima.", "Entendo. Guardo um pedaço de bolo em pensamento."), "")));
				return quadro(um("Vai ter festa no parque, no fim da tarde! Cada um leva um prato, e tem música. Você vem?", "O pessoal do bairro vai se juntar no parque ao entardecer. É coisa simples: música, bolo e conversa. Vem com a gente?"), "", o);
			}
			case APRESENTAR -> {
				Pessoa a = m.outro();
				o.add(new Opcao(Atitude.GENTIL, "Prazer! Quem é gente boa para você já é para mim.", -1, () -> {
					efeitos.conhecer(a);
					return centro(diz("Eu não falei? {outro} gosta de {outroGosto}. Vocês vão se dar bem."), a.nomeCompleto() + " agora conhece você.");
				}));
				o.add(livre("Oi. Podemos conversar outra hora?", () -> centro(um("Claro, claro. A gente se cruza por aí.", "Sem pressa. A rua é a mesma."), "")));
				return quadro(diz("Eu falo tanto de você em casa! {outroTodo} é {relacao} e queria te conhecer. Trabalha como {outroTrabalho}, mas não deixa isso te assustar."), "", o);
			}
			case GRATIDAO -> {
				efeitos.presente();
				o.add(new Opcao(Atitude.GENTIL, "O que importa é que você está bem.", -1, () -> centro(um("Estou! E olhando duas vezes antes de atravessar.", "Inteir{o|a}! O médico mandou caminhar todo dia. Olha eu aqui."), "Confiança +" + v.mudar(6) + ".")));
				o.add(new Opcao(Atitude.SINCERA, "Quem cuidou de você foi a equipe. Eu só fiquei por perto.", -1, () -> centro(um("Eu sei. Já agradeci a eles também. Mas ficar por perto não é \"só\".", "Pois foi do seu \"só\" que eu me lembrei no hospital."), "Confiança +" + v.mudar(8) + ".")));
				return quadro(um("Lembra de mim? Da batida! Tive alta. Você ficou comigo quando eu estava com medo, e disso eu não esqueço. Trouxe uma flor.", "Procurei você pela rua inteira! Já estou andando direito, viu? Aceita esta flor. É pouco, mas é de coração."),
						p.nome() + " se recuperou e quis agradecer.", o);
			}
			default -> {
				return centro(um("Vi você do outro lado da rua e pensei: não vou deixar passar!", "Eu ia para o outro lado, mas te vi e mudei o caminho.", "Só vim dar um oi. Faz bem ver um rosto amigo."), "Confiança +" + v.mudar(2) + ".");
			}
		}
	}

	// ================================================================ Tato

	/** Chance de este tom ser bem recebido agora. */
	public int chance(Atitude a) {
		int c = 52 + v.confianca / 2 + p.jeito().peso(a) + (m.moral() - 50) / 8 - (m.chuva() ? 4 : 0) - (rude ? 15 : 0) + (extras == null ? 0 : extras.tato());
		return Mth.clamp(c, 5, 95);
	}

	Opcao tom(Atitude a, String texto, Supplier<Quadro> bem, Supplier<Quadro> mal) {
		int c = chance(a);
		return new Opcao(a, texto, c, () -> r.nextInt(100) < c ? bem.get() : mal.get());
	}

	static Opcao livre(String texto, Supplier<Quadro> f) {
		return new Opcao(Atitude.NEUTRA, texto, -1, f);
	}

	String diz(String modelo) {
		return p.falar(modelo, m.outro(), "ola", m.saudacao());
	}

	String um(String... l) {
		return diz(l[r.nextInt(l.length)]);
	}

	String porque(int mudou) {
		return (mudou > 0 ? "Confiança +" + mudou : mudou < 0 ? "Confiança −" + -mudou : "Nada mudou") + ". " + p.jeito().dica;
	}

	Quadro quadro(String fala, String motivo, List<Opcao> o) {
		return new Quadro(fala, motivo, v.confianca, o);
	}

	// ================================================================ Começo

	public Quadro abrir() {
		boolean primeira = v.encontros == 0, outroDia = v.dia != m.dia();
		if (primeira || outroDia)
			v.encontros++;
		v.dia = m.dia();
		if (motivo != null && motivo != Motivo.PROMESSA)
			return chegada();
		motivo = null;
		if (extras != null) {
			Quadro q = extras.abrir(this);
			if (q != null)
				return q;
		}
		if (primeira) {
			estranho = true;
			return centro(um("{^ola}! Acho que ainda não nos conhecemos. Sou {nome}.", "Oi. {eu}, prazer. Você é daqui?", "{^ola}. Pois não? Ah, só conversar? Que raro. Eu sou {nome}.", "Opa, {ola}! {nome}, {trabalho}. E você, está de passagem?"), "");
		}
		if (outroDia && v.etapa == Vinculo.ACONSELHADO && m.dia() != v.diaConselho)
			return desfecho();
		if (v.confianca <= -30)
			return centro(um("Ah. Você de novo.", "Se for para falar daquele jeito, eu estou com pressa.", "Hum. {^ola}."), "Esta pessoa ainda está magoada com você.");
		if (outroDia && v.resposta > 0 && r.nextInt(3) > 0) {
			int q = (v.resposta - 1) / 3, x = (v.resposta - 1) % 3;
			v.resposta = 0;
			if (q < PERGUNTAS.length)
				return centro(diz(PERGUNTAS[q].lembrancas[x]), p.nome() + " se lembrou da sua resposta.");
		}
		if (m.chuva() && r.nextBoolean())
			return centro(um("Que chuva, hein? Chega mais para cá.", "Você aqui, debaixo dessa água toda?", "Oi! Se molhar um pouco não faz mal. Muito, faz."), "");
		if (v.confianca >= 45)
			return centro(um("Olha quem chegou! Eu estava mesmo pensando em você.", "Que bom te ver! Senta... quer dizer, não tem cadeira. Mas fica.", "Oi! Hoje o dia melhorou.", "Falei de você lá em casa. Bem, viu?"), "");
		return centro(outroDia ? um("Oi de novo! {^ola}.", "Você! A gente conversou outro dia, não foi?", "{^ola}! Lembro de você.") : um("Esqueceu alguma coisa?", "Voltou! Pode falar.", "Oi outra vez."), "");
	}

	/** O conselho deu ou não deu certo: quem decidiu foi a pessoa. */
	private Quadro desfecho() {
		Tema t = p.tema(v.ciclo);
		if (v.segue) {
			v.etapa = Vinculo.NAO_CONTOU;
			v.ciclo++;
			int d = v.mudar(15);
			efeitos.noticia(p.falar(t.noticia, m.outro()));
			efeitos.bomAto("Ouviu e ajudou " + p.nome());
			return centro("Ainda bem que te encontrei! " + diz(t.depoisBom), "Confiança +" + d + ". A decisão foi de " + p.nome() + "; a sua escuta ajudou.");
		}
		v.etapa = Vinculo.CONTOU;
		return centro(diz(t.depoisRuim), "Mudar leva tempo. Vale conversar de novo.");
	}

	// ================================================================ Assuntos

	Quadro centro(String fala, String motivo) {
		List<Opcao> o = new ArrayList<>();
		if (v.confianca < 0 && !desculpa)
			o.add(tom(Atitude.SINCERA, "Fui rude com você. Quero pedir desculpa.", () -> {
				desculpa = true;
				return centro(um("Está bem. Todo mundo tem dia ruim. Obrigad{o|a} por voltar atrás.", "Olha... eu não esperava por essa. Desculpa aceita.", "Tudo certo. Vamos começar de novo: oi, eu sou {eu}."), porque(v.mudar(20 - Math.min(0, v.confianca) / 3)));
			}, () -> {
				desculpa = true;
				return centro(um("Agradeço. Mas ainda estou chatead{o|a}, está bem?", "Eu ouvi. Me dá um tempo."), porque(v.mudar(6)));
			}));
		if (assuntos >= 2 && !perguntou && v.resposta == 0 && v.confianca >= 0) {
			perguntou = true;
			if (r.nextInt(3) > 0)
				return pergunta(fala, motivo);
		}
		if (v.etapa != Vinculo.NAO_CONTOU) {
			if (v.etapa == Vinculo.CONTOU && !comoVai)
				o.add(livre("E sobre " + p.tema(v.ciclo).assunto + "?", () -> {
					comoVai = true;
					assuntos++;
					return problema(um("Continua do mesmo jeito. Penso nisso todo dia.", "Ah, isso... Ainda não resolvi.", "Você lembrou? Quase ninguém lembra do que a gente conta."));
				}));
		} else if (!comoVai)
			o.add(tom(Atitude.CURIOSA, estranho ? "Está tudo bem com você?" : "Como você está, de verdade?", () -> {
				comoVai = true;
				assuntos++;
				v.etapa = Vinculo.CONTOU;
				soube(Caderno.PROBLEMA);
				int d = v.mudar(4);
				return problema(um("Quer saber mesmo? ", "Olha, faz tempo que ninguém pergunta. ", "Vou contar, porque você parou para ouvir. ") + diz(p.tema(v.ciclo).relato), porque(d));
			}, () -> {
				comoVai = true;
				assuntos++;
				return centro(um("Tudo bem, tudo bem. Na correria.", "Estou bem, sim. E você?", "Vai-se levando. Nada que valha a pena contar."), "Ainda falta confiança para se abrir. " + p.jeito().dica);
			}));
		if (!trabalho)
			o.add(livre("O que você faz da vida?", () -> {
				trabalho = true;
				soube(Caderno.TRABALHO);
				assuntos++;
				return centro(p.funcao().isEmpty() ? diz("Sou {trabalho}. ") + diz(p.oficio().dia) + " " + diz(p.oficio().detalhe)
						: um("Aqui eu sou {trabalho}. ", "Trabalho neste prédio: {trabalho}. ") + um("Quem me vê todo dia nem imagina o tanto que dá para reparar daqui.", "A gente aprende a conhecer as pessoas pelo jeito de dar bom dia.", "Tem hora corrida e tem hora de silêncio. Gosto das duas."), "Confiança +" + v.mudar(1) + ".");
			}));
		else if (!sobre)
			o.add(livre("Me conta mais de você.", () -> {
				sobre = true;
				soube(Caderno.SOBRE);
				assuntos++;
				String[] l = {"Gosto de {gosto}. E tenho um sonho: {sonho}. ", "Dizem que sou pessoa " + p.jeito().texto + ". ", p.mania() + " ", p.fe() + " "};
				int a = r.nextInt(l.length), b = (a + 1 + r.nextInt(l.length - 1)) % l.length;
				return centro(diz(l[a]) + diz(l[b]) + um("Você precisa conhecer {outroTodo}, {relacao}.", "Se encontrar {outroTodo} por aí, {L:ele|ela} é {relacao}.", "Quem sabe mais de mim é {outroTodo}, {relacao}."), "Confiança +" + v.mudar(2) + ".");
			}));
		if (extras != null)
			extras.opcoes(this, o);
		if (!novidade)
			o.add(livre("Alguma novidade por aqui?", () -> {
				novidade = true;
				assuntos++;
				if (m.noticia() != null)
					return centro(um("Ficou sabendo? ", "Olha, eu não sou de fofoca, mas... ", "Todo mundo só fala nisso: ", "Me contaram, e eu conto como ouvi: ") + m.noticia(), "");
				return centro(um("Por aqui, tudo na mesma. O que, pensando bem, é uma ótima notícia.", "{outroTodo} anda sumid{L:o|a}. Deve ser o trabalho: é {outroTrabalho}, sabe como é.", "O ônibus passou no horário. Essa é a novidade do ano.",
						"Dizem que vai ter mutirão na praça. Eu levo a vassoura, alguém leva o bolo."), "");
			}));
		if (!rude && (v.confianca < 0 || r.nextInt(3) == 0))
			o.add(new Opcao(Atitude.DURA, "Você fala demais.", -1, () -> {
				rude = true;
				efeitos.aspereza();
				int d = v.mudar(-14);
				return centro(p.jeito() == Jeito.ESTOURADO ? um("E você ouve de menos! Que grosseria.", "Então não pergunte!") : p.jeito() == Jeito.TIMIDO ? "..." : um("Nossa. Não precisava disso.", "Puxa. Eu só estava conversando.", "Está bem. Entendi o recado."), porque(d));
			}));
		o.add(new Opcao(Atitude.SAIR, "Até logo.", -1, () -> quadro(v.confianca < -15 ? um("Tchau.", "Até.") : v.confianca > 40 ? um("Vai com Deus, ou com quem você quiser. Mas volta!", "Até! Leva um abraço.", "Se cuida. E aparece!")
				: um("Até mais!", "Tchau, bom caminho.", m.noite() ? "Boa noite! Cuidado na rua." : "Bom dia para você!", "A gente se vê por aí."), "", List.of())));
		return quadro(fala, motivo, o);
	}

	private Quadro problema(String fala) {
		return problema(fala, "");
	}

	/** A pessoa contou: agora importa mais o tom do que a solução. */
	private Quadro problema(String fala, String motivo) {
		Tema t = p.tema(v.ciclo);
		List<Opcao> o = new ArrayList<>();
		resposta(o, Atitude.GENTIL, t.gentil, 7);
		resposta(o, Atitude.SINCERA, t.sincera, 7);
		conselho(o, Atitude.PRATICA, t.pratica, t);
		if (m.estudou())
			conselho(o, Atitude.ESTUDO, "Li uma vez que caridade é benevolência, indulgência e perdão. Vale para você consigo também.", t);
		resposta(o, Atitude.SILENCIO, "(Ficar por perto e só ouvir)", 8);
		o.add(new Opcao(Atitude.DURA, t.dura, -1, () -> {
			rude = true;
			efeitos.aspereza();
			int d = v.mudar(-20);
			return centro(p.jeito() == Jeito.ESTOURADO ? "Quem pediu a sua opinião?! Eu conto uma coisa dessas e ouço isso!" : um("Eu não devia ter contado.", "É... Deve ser isso mesmo. Deixa para lá.", "Falar é fácil quando não é com a gente."), porque(d));
		}));
		return quadro(fala, motivo, o);
	}

	/** Acolher: aproxima e deixa a pessoa pronta para pensar numa saída. */
	private void resposta(List<Opcao> o, Atitude a, String texto, int ganho) {
		if (tentadas.contains(a))
			return;
		o.add(tom(a, texto, () -> {
			tentadas.add(a);
			int d = v.mudar(ganho);
			String s = a == Atitude.SILENCIO ? um("... Obrigad{o|a} por não dizer nada. Todo mundo sempre tem um conselho pronto.", "Sabe que só de falar já ficou mais leve?", "Você escuta com os olhos. Isso é raro.")
					: a == Atitude.GENTIL ? um("É isso. É exatamente isso.", "Obrigad{o|a}. Eu precisava ouvir isso de alguém.", "Você me entendeu sem eu precisar explicar duas vezes.")
							: um("Hum. Doeu um pouquinho, mas você tem razão.", "Ninguém tinha me falado assim, na cara e com respeito.", "Eu sabia disso. Só não queria saber.");
			return problema(s + um(" E agora, o que eu faço?", " Mas e aí? Por onde eu começo?", " Você faria o quê?"), porque(d));
		}, () -> {
			tentadas.add(a);
			int d = v.mudar(-2);
			return centro(a == Atitude.SILENCIO ? um("Ficou aí sem dizer nada... Deixa, falei demais.", "Alô? Achei que você estava ouvindo.")
					: a == Atitude.SINCERA ? um("Para você é fácil falar.", "Não era bem isso que eu queria ouvir hoje.") : um("Não precisa ter pena de mim.", "É... Bom. Vamos mudar de assunto."), porque(d));
		}));
	}

	/** Conselho: a pessoa aceita pensar; o resultado só aparece em outro dia. */
	private void conselho(List<Opcao> o, Atitude a, String texto, Tema t) {
		int acolheu = (tentadas.contains(Atitude.GENTIL) ? 1 : 0) + (tentadas.contains(Atitude.SINCERA) ? 1 : 0) + (tentadas.contains(Atitude.SILENCIO) ? 1 : 0);
		int c = Mth.clamp(chance(a) + acolheu * 12, 5, 95);
		o.add(new Opcao(a, texto, c, () -> {
			if (r.nextInt(100) < c) {
				v.etapa = Vinculo.ACONSELHADO;
				v.diaConselho = m.dia();
				v.segue = r.nextInt(100) < Mth.clamp(55 + v.confianca / 2 + acolheu * 10, 40, 95);
				int d = v.mudar(8);
				efeitos.bomAto("Ouviu " + p.nome() + " com atenção");
				return centro(diz(t.aceita), porque(d) + " Volte outro dia para saber.");
			}
			int d = v.mudar(-3);
			return centro(um("Todo mundo tem uma receita. Eu só queria conversar.", "Acha que eu já não pensei nisso?", "Vou ver. Vou ver..."), porque(d) + " Ouvir primeiro costuma ajudar.");
		}));
	}

	/** Agora é a pessoa quem pergunta; ela guarda a resposta. */
	private Quadro pergunta(String fala, String motivo) {
		int q = r.nextInt(PERGUNTAS.length);
		Pergunta k = PERGUNTAS[q];
		List<Opcao> o = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			int x = i;
			o.add(livre(k.respostas[i], () -> {
				v.resposta = q * 3 + x + 1;
				return centro(diz(k.reacoes[x]), "Confiança +" + v.mudar(3) + ". " + p.nome() + " vai se lembrar disso.");
			}));
		}
		return quadro(fala + um(" Agora eu é que pergunto. ", " Posso te perguntar uma coisa? ", " Aproveitando que você está aqui... ") + k.texto, motivo, o);
	}
}
