package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Cenario;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Situacao.Peca;

import java.util.List;
import java.util.function.Supplier;

/**
 * As conversas dos reencontros, passo a passo. Nenhuma fala conta o passado: as pessoas só estranham, simpatizam e escolhem.
 * A outra pessoa é livre: quem se feriu pode dizer "ainda não", e isso não encerra nada.
 */
final class Historias {
	/** Quanto custa o dinheiro oferecido à oficina (que é recusado e nunca sai da carteira). */
	private static final int OFERTA = 5;

	private final ServerPlayer p;
	private final Cenario c;
	private final Alma a;
	private final Pessoa q;
	private final int hoje;

	private Historias(ServerPlayer p, Cenario c, Alma a) {
		this.p = p;
		this.c = c;
		this.a = a;
		q = a.pessoa();
		hoje = Cidades.dia(p.level());
	}

	/** O que há em volta da pessoa neste passo. */
	static List<Peca> pecas(Alma a) {
		if (a.etapa == Alma.CONHECER)
			return List.of();
		Peca x = new Peca(a.laco.icone, 1.3, 0, 1F);
		return switch (a.laco) {
			case CONFLITO -> a.etapa == Alma.PAZ ? List.of(x) : List.of();
			default -> List.of(x);
		};
	}

	/** Como a pessoa chama o jogador. */
	static String chamado(Alma a) {
		boolean k = a.pessoa().crianca();
		String s = switch (a.etapa) {
			case Alma.CONHECER -> switch (a.laco) {
				case CONFLITO -> "Olhe por onde anda!";
				case NAMORO -> k ? "Oi! Oi! Eu conheço você!" : "Desculpe… nós já nos vimos?";
				case FAMILIA -> "Já comeu alguma coisa hoje?";
				default -> "Ei… a gente se conhece?";
			};
			case Alma.APROXIMAR -> switch (a.laco) {
				case CONFLITO -> "Você outra vez.";
				case NAMORO -> k ? "Olhe o que eu fiz!" : "Que bom ver você por aqui.";
				default -> "Ei! Tem um minutinho?";
			};
			case Alma.ACEITAR -> a.laco == Laco.CONFLITO ? "Espere. Quero falar com você." : "Eu estava pensando em você!";
			case Alma.COMBINADO -> "Você veio!";
			default -> k ? "Oi! Hoje eu já li um livro inteiro!" : "Que bom cruzar com você!";
		};
		return a.pessoa().falar(s, a.pessoa());
	}

	static Quadro abrir(ServerPlayer p, Cenario c, Alma a) {
		Historias h = new Historias(p, c, a);
		if (c != null && c.feito())
			return new Quadro("Foi bom conversar. Até outro dia.", "", 0, List.of());
		return switch (a.etapa) {
			case Alma.CONHECER -> h.conhecer();
			case Alma.APROXIMAR -> h.aproximar();
			case Alma.ACEITAR -> h.aceitar();
			case Alma.COMBINADO -> h.combinado();
			default -> h.visita();
		};
	}

	// ================================================================ Peças da conversa

	private String t(String s) {
		return q.falar(s, a.responsavel() == null ? q : a.responsavel());
	}

	private Quadro quadro(String fala, String sente, Opcao... o) {
		return new Quadro(t(fala), sente, 0, List.of(o));
	}

	private Opcao op(Atitude tom, String texto, Supplier<Quadro> f) {
		return new Opcao(tom, t(texto), -1, f);
	}

	private Quadro fim(String fala, String sente) {
		return new Quadro(t(fala), sente, 0, List.of());
	}

	/** Passa à etapa {@code e} daqui a {@code dias}. */
	private void ir(int e, int dias) {
		a.etapa = e;
		a.quando = hoje + dias;
		Vidas.guardar(p);
		if (c != null)
			c.concluir();
	}

	private Quadro segue(int e, int dias, String fala, String sente) {
		ir(e, dias);
		return fim(fala, sente);
	}

	/** A pessoa ainda não está pronta, ou o jogador não quis: fica para depois. */
	private Quadro espera(int dias, String fala, String sente) {
		a.recusas++;
		ir(a.etapa, dias);
		return fim(fala, sente);
	}

	private Quadro paz(String fala, String sente) {
		boolean nova = !a.paz;
		a.paz = true;
		if (nova)
			Moralidade.ganhoRotina(p, 2, a.laco.erro() ? "Você cuidou de alguém que precisava" : "Um carinho cultivado");
		if (c != null)
			c.arrumar(List.of(new Peca(a.laco.icone, 1.3, 0, 1F)));
		ir(Alma.PAZ, 8);
		return fim(fala, sente);
	}

	/** O objeto antigo que "era para você": um por vida. */
	private String caixinha() {
		Vidas v = Vidas.de(p);
		if (v.caixinha == v.atual)
			return "";
		v.caixinha = v.atual;
		p.getInventory().placeItemBackInInventory(new ItemStack(RegistroVidas.CAIXINHA.get()));
		return " Ah, e isto apareceu entre as coisas antigas da casa. Ninguém sabe de quem foi. Achei que devia ficar com você.";
	}

	// ================================================================ 1. O primeiro encontro: só a sensação

	private Quadro conhecer() {
		String s = a.laco.sensacao;
		boolean k = q.crianca();
		return switch (a.laco) {
			case AMIZADE -> quadro("Desculpe parar você assim. Eu vinha rindo de uma bobagem, olhei para o lado, e você também estava rindo. Sou {eu}.", s,
					op(Atitude.GENTIL, "Eu ri mesmo, e nem sei por quê!", () -> segue(Alma.APROXIMAR, 1, "Viu? Isso não se explica. Passo sempre por aqui. A gente se fala!", s)),
					op(Atitude.CURIOSA, "Você também tem a sensação de já me conhecer?", () -> segue(Alma.APROXIMAR, 1, "Tenho! E olhe que eu esqueço até o nome dos vizinhos. Vai ver a gente se parece por dentro.", s)),
					op(Atitude.NEUTRA, "Tenho que ir. Até outro dia.", () -> segue(Alma.APROXIMAR, 2, "Vá, vá. Até outro dia, então.", s)));
			case NAMORO -> k ? quadro("Eu conheço você! … Não conheço? Ué. Eu ia jurar. Meu nome é {eu}, e {outro} toma conta de mim.", s,
					op(Atitude.GENTIL, "Então vamos nos conhecer agora. Do que você gosta?", () -> segue(Alma.APROXIMAR, 1, "De desenhar! E de dragão. E de quem escuta até o fim. Amanhã eu mostro um desenho!", s)),
					op(Atitude.CURIOSA, "De onde você acha que me conhece?", () -> segue(Alma.APROXIMAR, 1, "Do sonho, eu acho. Tinha uma música. … Não lembro mais. Tchau!", s)),
					op(Atitude.NEUTRA, "Acho que foi engano. Tchau!", () -> segue(Alma.APROXIMAR, 2, "Pode ser. Tchau! … Eu ainda acho que conheço.", s)))
					: quadro("Desculpe a pergunta de gente idosa. Olhei para você e pensei: olhe quem chegou. Só que não sei quem. Sou {eu}.", s,
							op(Atitude.GENTIL, "Prazer! Vai ver sou da família e ninguém avisou.", () -> segue(Alma.APROXIMAR, 1, "Família! Era essa a palavra. Passe aqui outro dia, eu gosto de companhia.", s)),
							op(Atitude.CURIOSA, "Com quem eu me pareço?", () -> segue(Alma.APROXIMAR, 1, "Com ninguém. É isso que é engraçado. É só o jeito de ficar por perto.", s)),
							op(Atitude.NEUTRA, "Acho que foi engano. Bom dia!", () -> segue(Alma.APROXIMAR, 2, "Pode ser, pode ser. Bom dia para você.", s)));
			case FAMILIA -> quadro("Você já comeu hoje? … Que pergunta a minha! Nem nos conhecemos. Sou {eu}, moro aqui perto. Olhei para você e saiu.", s,
					op(Atitude.GENTIL, "Que cuidado bom. Faz tempo que ninguém me pergunta.", () -> segue(Alma.APROXIMAR, 1, "Pois vou perguntar sempre. Já criei tanta gente que não sei parar.", s)),
					op(Atitude.CURIOSA, "Você faz isso com todo mundo?", () -> segue(Alma.APROXIMAR, 1, "Não! É o que estou estranhando. Com você deu vontade, e pronto.", s)),
					op(Atitude.NEUTRA, "Já comi, sim. Até logo!", () -> segue(Alma.APROXIMAR, 2, "Que bom. Leve um casaco, que esfria. … Olhe eu de novo.", s)));
			case CONFLITO -> quadro("Quase me derruba! … Está bem, você nem encostou em mim. Mas podia. Não sei o que me deu. Bom dia.", s,
					op(Atitude.GENTIL, "Tudo bem. Dia difícil?", () -> segue(Alma.APROXIMAR, 1, "Estava bom até agora. … Desculpe. Não é nada com você. Acho.", s)),
					op(Atitude.SILENCIO, "(Respirar fundo antes de responder.)", () -> segue(Alma.APROXIMAR, 1, "Não vai dizer nada? Eu preferia que dissesse. Assim fico com a razão pela metade.", s)),
					op(Atitude.DURA, "Eu nem saí do lugar! Qual é o seu problema?", () -> segue(Alma.APROXIMAR, 2, "Meu problema apareceu agora. Passe bem!", s)));
			case DIVIDA -> quadro("Nunca vi você, e quase atravessei a rua. Estranho, não é? Sou {eu}. Tenho uma oficina pequena aqui perto. Pequena e devagar.", s,
					op(Atitude.GENTIL, "Também estranhei. Como vai a oficina?", () -> segue(Alma.APROXIMAR, 1, "Falta freguês e sobra ferramenta. Uma vez confiei em quem não devia, e nunca me refiz. Mas passe lá.", s)),
					op(Atitude.CURIOSA, "Por que quis atravessar a rua?", () -> segue(Alma.APROXIMAR, 1, "Sei lá. A mão foi para o bolso, como quem confere se ainda tem a carteira. Que coisa feia. Desculpe.", s)),
					op(Atitude.NEUTRA, "Acho que você me confundiu. Bom dia.", () -> segue(Alma.APROXIMAR, 2, "Pode ser. Desculpe o jeito.", s)));
			case PROMESSA -> quadro("Você já vai embora? … Desculpe, nem sei por que perguntei. Sou {eu}. É que quem eu gosto costuma ir.", s,
					op(Atitude.GENTIL, "Posso ficar mais um pouco.", () -> segue(Alma.APROXIMAR, 1, "Pode? … Eu toco violão, sabia? Mal. Outro dia eu mostro, se você aparecer.", s)),
					op(Atitude.SINCERA, "Hoje tenho que ir, mas passo sempre por aqui.", () -> segue(Alma.APROXIMAR, 1, "Todo mundo passa. Está bem. Se passar, eu estou por aqui.", s)),
					op(Atitude.CURIOSA, "Por que você diz isso?", () -> segue(Alma.APROXIMAR, 1, "Não aconteceu nada de mais. É um medo que já veio comigo. Eu dou risada dele, às vezes.", s)));
		};
	}

	// ================================================================ 2. A aproximação, e a chance de fazer diferente

	private Quadro aproximar() {
		String s = a.laco.sensacao;
		return switch (a.laco) {
			case AMIZADE -> quadro("Estou montando uma roda de leitura e só tenho duas cadeiras. Pensei em você antes de pensar em cadeira. Vem ajudar?", s,
					op(Atitude.PRATICA, "Vou. E levo mais uma cadeira.", () -> segue(Alma.ACEITAR, 2, "Eu sabia! Não sei como, mas sabia. Já são três cadeiras, então." + caixinha(), s)),
					op(Atitude.CURIOSA, "O que vocês vão ler?", () -> segue(Alma.ACEITAR, 2, "Cada um traz uma página de que gosta. Traga a sua. Eu guardo o seu lugar." + caixinha(), s)),
					op(Atitude.SINCERA, "Agora não consigo. Me chame depois?", () -> espera(3, "Chamo, sim. O lugar é seu.", s)));
			case NAMORO -> q.crianca() ? quadro("Olhe! Aqui é a minha casa, aqui está {outro}, e aqui está você. O dragão é porque sobrou verde.", s,
					op(Atitude.GENTIL, "Ficou lindo. Posso guardar na memória?", () -> segue(Alma.ACEITAR, 2, "Pode! O papel é meu, mas a memória pode." + caixinha(), s)),
					op(Atitude.CURIOSA, "O que o dragão está fazendo?", () -> segue(Alma.ACEITAR, 2, "Tomando conta de todo mundo. Ele é bravo só de cara." + caixinha(), s)),
					op(Atitude.SINCERA, "Agora não posso ver direito. Mostra outro dia?", () -> espera(2, "Mostro. Vou pôr mais um dragão até lá.", s)))
					: quadro("Voltei a desenhar, na minha idade! Fiz a rua, e quando vi tinha posto você nela, perto do meu portão.", s,
							op(Atitude.GENTIL, "Que honra. Posso passar no portão de verdade?", () -> segue(Alma.ACEITAR, 2, "Deve! Netos eu não tive. Vizinhança também conta." + caixinha(), s)),
							op(Atitude.CURIOSA, "Quem ensinou você a desenhar?", () -> segue(Alma.ACEITAR, 2, "Ninguém. A mão já sabia. Tem coisa que a gente traz." + caixinha(), s)),
							op(Atitude.SINCERA, "Hoje estou com pressa. Volto com calma.", () -> espera(2, "Vá com calma também. O desenho espera.", s)));
			case FAMILIA -> quadro("Fiz café para um batalhão, e o batalhão sou eu. Sente um pouco. Me conte: você está dormindo direito?", s,
					op(Atitude.GENTIL, "Aceito o café. E conto tudo.", () -> segue(Alma.ACEITAR, 2, "Assim é que se faz. Duas colheres de açúcar e nenhuma pressa." + caixinha(), s)),
					op(Atitude.CURIOSA, "E você? Quem cuida de quem cuida?", () -> segue(Alma.ACEITAR, 2, "… Olhe só. Ninguém me perguntava isso fazia tempo. Beba, que esfria." + caixinha(), s)),
					op(Atitude.SINCERA, "Hoje não dá. Guarda um para mim?", () -> espera(2, "Guardo. Café de casa sempre dá mais um.", s)));
			case CONFLITO -> quadro(a.recusas > 0 ? "De novo você. Eu ia virar a esquina, e fiquei. Me disseram que você riu do meu serviço. Riu ou não riu?" : "Me disseram que você riu do meu serviço. Pode ser mentira. Mas combinou tanto com a sua cara que eu acreditei na hora.", s,
					op(Atitude.SINCERA, "Não ri. E se algo em mim feriu você, peço desculpa.", () -> segue(Alma.ACEITAR, 2, "Desculpa é fácil de dizer. Eu ainda não consigo aceitar. Me deixe ficar com raiva mais um pouco.", "Você não precisa ter a resposta hoje.")),
					op(Atitude.CURIOSA, "O que em mim incomoda tanto você?", () -> segue(Alma.ACEITAR, 2, "É isso que eu não sei! Procurei a noite toda. Vou procurar mais, e enquanto isso, distância.", "Você não precisa ter a resposta hoje.")),
					op(Atitude.DURA, "Quem fala pelas costas é que devia ter vergonha.", () -> espera(3, "Está vendo? É esse tom! Eu já conheço esse tom, só não sei de onde.", s)));
			case DIVIDA -> quadro(a.recusas > 0 ? "A oficina ainda está aberta. Por pouco. No fim do mês eu fecho, se não achar quem ajude." : "Lembra da oficina? Fecho no fim do mês, se não achar quem ajude. Não estou pedindo nada. Só contei.", s,
					op(Atitude.PRATICA, "Tome este dinheiro. Não precisa devolver. (" + Carteira.nome(OFERTA) + ")",
							() -> espera(1, "Não. Obrigad{o|a}, mas não. Dinheiro de quem eu mal conheço pesa no bolso. Guarde. Se quiser ajudar, ajude com as mãos.", "O dinheiro voltou para você.")),
					op(Atitude.GENTIL, "Posso trabalhar lá umas manhãs, se você quiser.", () -> segue(Alma.ACEITAR, 2, "Trabalhar? De graça? … Por quê? Não responda. Vou pensar.", "Talvez leve tempo para essa pessoa confiar.")),
					op(Atitude.CURIOSA, "E se a gente fizer sociedade, com tudo no papel?", () -> segue(Alma.ACEITAR, 2, "No papel, com assinatura. … Já me prometeram muita coisa sem papel. Vou pensar.", "Talvez leve tempo para essa pessoa confiar.")),
					op(Atitude.SAIR, "Agora não posso me envolver.", () -> espera(4, "Tudo bem. Já é bom falar com alguém.", s)));
			case PROMESSA -> quadro(a.recusas > 0 ? "Toquei para as cadeiras vazias. … Não, tudo bem. Foi bom ensaio. Amanhã eu toco de novo, aqui mesmo." : "Amanhã eu toco aqui, neste lugar, para quem quiser ouvir. Já chamei gente que não veio. Você viria? Não precisa prometer.", s,
					op(Atitude.SINCERA, a.recusas > 0 ? "Eu devia ter vindo. Amanhã eu estarei aqui." : "Venho. Amanhã, neste lugar.", this::marcar),
					op(Atitude.SINCERA, "Não sei se consigo. Prefiro não prometer.", () -> espera(3, "Sabe que é a primeira vez que me dizem isso antes, e não depois? Obrigad{o|a}. Eu aviso da próxima.", s)),
					op(Atitude.GENTIL, "Toque um pouco agora. Quero ouvir hoje mesmo.", () -> espera(1, "Agora? … (três acordes, um deles errado) … Pronto. Amanhã sai melhor. Apareça.", "Você ouviu até o fim.")));
		};
	}

	/** Combina de voltar amanhã a este lugar. */
	private Quadro marcar() {
		var onde = c == null ? p.blockPosition() : c.principal().blockPosition();
		a.x = onde.getX();
		a.y = onde.getY();
		a.z = onde.getZ();
		ir(Alma.COMBINADO, 1);
		return fim("Aqui, então. Amanhã, com o sol. Eu guardo uma cadeira.", "Combinado para amanhã, neste lugar (" + Mth.floor(a.x) + ", " + Mth.floor(a.z) + "). Fica anotado na tecla I, aba Vidas.");
	}

	private Quadro combinado() {
		return quadro("Você veio. Você veio mesmo! Eu tinha certeza de que… Deixe para lá. Sente. Esta eu fiz ontem, pensando que alguém ia ouvir.", a.laco.sensacao,
				op(Atitude.SILENCIO, "(Ouvir a música inteira.)", () -> paz("… Acabou. Você ficou até o fim. Engraçado: aquele medo que veio comigo ficou menor. Obrigad{o|a} por voltar.", "Alguma coisa muito antiga, que você nem sabia que doía, se acalma.")),
				op(Atitude.GENTIL, "Eu disse que vinha. Pode começar.", () -> paz("Disse, e veio. Então ouça, que esta é alegre! … Pronto. Da próxima vez você traz alguém, e eu toco para três.", "Alguma coisa muito antiga, que você nem sabia que doía, se acalma.")));
	}

	// ================================================================ 3. A outra pessoa também escolhe

	private Quadro aceitar() {
		String s = a.laco.sensacao;
		return switch (a.laco) {
			case AMIZADE -> quadro("A roda encheu! Doze cadeiras. E todo mundo pergunta de onde a gente se conhece. Eu digo: de sempre.", s,
					op(Atitude.GENTIL, "De sempre está ótimo.", () -> paz("Então está decidido. Amizade é isto: um lugar guardado.", "A alegria é simples, e parece antiga.")),
					op(Atitude.CURIOSA, "Você acredita em amizade de outras vidas?", () -> paz("Não sei. Mas se existir, a nossa já chegou com o serviço adiantado!", "A alegria é simples, e parece antiga.")));
			case NAMORO -> q.crianca() ? quadro("{outro} deixou eu perguntar: você quer ser meu padrinho ou minha madrinha de leitura? É só ler comigo às vezes.", s,
					op(Atitude.GENTIL, "Quero! Qual é o primeiro livro?", () -> paz("O do dragão! Você faz a voz dele. Eu faço a voz do resto.", "É um amor tranquilo, de quem quer ver o outro crescer.")),
					op(Atitude.SINCERA, "Aceito, com {outro} por perto e no seu tempo.", () -> paz("Oba! {outro} disse que assim é que é certo. Sábado a gente começa.", "É um amor tranquilo, de quem quer ver o outro crescer.")))
					: quadro("Pus o seu nome na lista de quem tem a chave do portão. É a lista da família. Só tem dois nomes.", s,
							op(Atitude.GENTIL, "Então agora sou da família.", () -> paz("Já era, só faltava escrever. Domingo tem almoço.", "É um amor tranquilo, de quem quer bem sem precisar de nome.")),
							op(Atitude.SINCERA, "Agradeço a confiança. Vou cuidar bem dela.", () -> paz("Eu sei que vai. Não me pergunte como, mas eu sei.", "É um amor tranquilo, de quem quer bem sem precisar de nome.")));
			case FAMILIA -> quadro("Sabe o que eu decidi? Quando perguntarem se tenho família por perto, vou dizer que tenho. Você se importa?", s,
					op(Atitude.GENTIL, "Eu ia dizer a mesma coisa de você.", () -> paz("Então venha cá, que família se abraça. … E coma alguma coisa!", "Você se sente em casa, como se já tivesse morado nesse abraço.")),
					op(Atitude.SINCERA, "Não me importo. Fico feliz.", () -> paz("Eu também. Vizinhança é a família que a gente encontra na rua.", "Você se sente em casa, como se já tivesse morado nesse abraço.")));
			case CONFLITO -> quadro("Procurei um motivo para não gostar de você. Procurei bem, e não achei nenhum. Fui injust{o|a}. Ainda fico sem jeito perto de você, mas queria parar com isso.", s,
					op(Atitude.GENTIL, "Eu também me irritei à toa. Vamos recomeçar?", () -> paz("Vamos. Bom dia, eu sou {eu}. … Bem melhor do que da primeira vez.", "Uma raiva que nem parecia sua vai embora.")),
					op(Atitude.SILENCIO, "(Estender a mão.)", () -> paz("… Mão firme. Está bem. O café é por minha conta, e hoje ninguém briga.", "Uma raiva que nem parecia sua vai embora.")),
					op(Atitude.SINCERA, "Preciso de mais um tempo para isso.", () -> espera(3, "Justo. Eu também precisei.", "Cada um tem o seu tempo.")));
			case DIVIDA -> quadro("Pensei muito. Pode vir. Com hora marcada, tudo anotado e sem favor. Tem uma cadeira para consertar agora mesmo, se estiver falando sério.", s,
					op(Atitude.PRATICA, "Me passe o martelo.", () -> paz("Segure firme… isso! Olhe, ficou boa. Já pagou o dia. Que engraçado: parece que uma conta velha se fechou, e eu nem sei qual.", "Um peso que você não sabia que carregava vai embora.")),
					op(Atitude.GENTIL, "Venho hoje e nas outras manhãs que combinarmos.", () -> paz("Está anotado. E olhe, chegou freguês! Não vá embora. Que engraçado, parece que uma conta velha se fechou.", "Um peso que você não sabia que carregava vai embora.")),
					op(Atitude.SAIR, "Hoje não posso. Volto outro dia.", () -> espera(2, "Eu espero. Desta vez, eu espero.", s)));
			case PROMESSA -> combinado();
		};
	}

	// ================================================================ Depois: a vida segue junto

	private Quadro visita() {
		String[] v = switch (a.laco) {
			case AMIZADE -> new String[]{"A roda de leitura já tem lista de espera. O seu lugar continua guardado.", "Vi uma coisa engraçada e guardei para contar a você. Agora esqueci. Mas ri de novo!"};
			case NAMORO -> q.crianca() ? new String[]{"Li sozinh{o|a} até a página dez! O dragão é bonzinho, você tinha razão.", "Aprendi a escrever o seu nome. Saiu torto, mas saiu."}
					: new String[]{"O portão está aberto. Pus mais uma cadeira na varanda.", "Fiz bolo. Metade é sua, e não adianta discutir."};
			case FAMILIA -> new String[]{"Está comendo direito? Está dormindo? Então está tudo bem.", "Contei de você para a vizinha. Ela disse que você tem o meu jeito."};
			case CONFLITO -> new String[]{"Defendi você ontem, sabia? Nem eu acreditei.", "Bom dia! Olhe, disse bom dia primeiro. Anote aí."};
			case DIVIDA -> new String[]{"Três encomendas esta semana! A placa nova ajudou.", "As contas fecharam. Fecharam! Vim só contar."};
			case PROMESSA -> new String[]{"Tenho música nova. Sem pressa: agora eu sei que você volta.", "Toquei para quinze pessoas. O acorde errado virou marca registrada."};
		};
		String fala = v[Math.floorMod(hoje, v.length)];
		return quadro(fala, a.laco.sensacao, op(Atitude.GENTIL, "Que bom ver você assim.", () -> segue(Alma.PAZ, 8, "Bom é ter com quem dividir. Até logo!", "")),
				op(Atitude.SAIR, "Estou de passagem. Até logo!", () -> segue(Alma.PAZ, 8, "Até! Cuide-se.", "")));
	}
}
