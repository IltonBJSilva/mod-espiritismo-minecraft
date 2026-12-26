package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.util.RandomSource;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Conversa gerada entre dois moradores. Cada assunto é uma sequência de vagas alternadas (um fala, o outro responde);
 * qualquer frase de uma vaga combina com qualquer frase da seguinte.
 */
public final class Papo {
	/** @param primeiro quem diz: o que puxou a conversa ou o outro */
	public record Linha(boolean primeiro, String texto) {
	}

	private Papo() {
	}

	private static String[] v(String... s) {
		return s;
	}

	private static final String[] OI = {"{outro}! Que bom te ver.", "Oi, {outro}!", "Olha só, {outro}!", "E aí, {outro}, tudo certo?"}, OI2 = {"{outro}! Quanto tempo.", "Oi, {outro}. Tudo indo.", "Opa! Tudo bem por aqui.", "Oi! Estava mesmo querendo te ver."},
			FIM = {"Bom, deixa eu ir.", "Tenho que correr. Até!", "Depois a gente continua.", "Vou indo. Lembranças em casa!"}, FIM2 = {"Vai lá! Até mais.", "Até, {outro}!", "Aparece lá em casa!", "Se cuida!"};

	private static final String[][][] COMUNS = {
			// Trabalho
			{v("E o serviço, como anda?", "Ainda trabalhando muito?", "Continua no mesmo trabalho?"), v("Ser {trabalho} cansa, mas eu gosto.", "Puxado. Mas hoje um desconhecido me agradeceu.", "Tem dia que sim, tem dia que não. Hoje foi sim."),
					v("Agradecimento vale meio salário.", "Você sempre gostou do que faz.", "Eu te admiro, viu?"), v("Ih, assim eu fico sem jeito.", "Fala isso para o meu chefe!", "E você? Continua sendo {trabalho2}?")},
			// Gosto
			{v("Sabe do que me deu vontade? De {gosto}.", "Ontem passei a tarde pensando em {gosto}.", "Se eu pudesse, hoje era só {gosto}."), v("Eu prefiro {gosto}.", "Você e as suas ideias!", "Quando for, me chama."),
					v("Combinado, então. Domingo?", "Está marcado. Sem desculpa!", "Você leva o café, eu levo a conversa."), v("Domingo! Agora é promessa.", "Fechado.", "Levo até bolo.")},
			// Sonho
			{v("Ainda quero {sonho}.", "Já te contei que o meu sonho é {sonho}?", "Um dia eu ainda vou {sonho}. Escreve aí."), v("Conta toda semana. E eu gosto de ouvir.", "E o que falta para começar?", "O meu é {sonho}. Também está na fila."),
					v("Falta coragem e sobra boleto.", "Comecei a guardar um dinheirinho.", "Falando em voz alta parece mais perto."), v("Uma moeda por dia já é um começo.", "Conta comigo.", "Quando acontecer, eu quero estar lá.")},
			// Vizinhança
			{v("Reparou como a rua está limpa?", "Viu que plantaram muda nova na praça?", "Trocaram a lâmpada do poste, até que enfim."), v("Reparei! Dá até gosto de andar.", "Vi, sim. Tomara que cuidem.", "Eu quase nem reconheci o lugar."),
					v("Se cada um cuidar da sua calçada, já muda.", "Sábado tem mutirão. Você vai?", "Falta agora consertar aquele banco."), v("Conta comigo. Levo as luvas.", "Eu ajudo, mas carregar peso, não!", "Vou chamar o pessoal de casa.")},
			// Trânsito
			{v("Quase não consigo atravessar hoje.", "O ônibus passou e não parou, acredita?", "Você viu aquele carro correndo?"), v("Tem gente com pressa de chegar a lugar nenhum.", "Vi. Me deu um frio na barriga.", "Eu só atravesso na faixa. E olhando duas vezes."),
					v("Tem criança brincando por aqui.", "Podiam pôr um semáforo nessa esquina.", "Cinco minutos não valem uma vida."), v("Isso mesmo. Vamos falar com a prefeitura.", "Devagar todo mundo chega.", "Falou tudo.")},
			// Fé com respeito
			{v("Vai lá na festa da igreja sábado?", "Minha vizinha me chamou para uma palestra no centro espírita.", "Tem festa no terreiro da Dona Zefa. Vai ter comida boa!"), v("Vou! Não é a minha religião, mas a gente é de lá também.", "Vai, sim. Conhecer não tira pedaço.", "Eu levo um prato. Fé de vizinho a gente respeita."),
					v("Isso é bonito aqui: cada um na sua e todo mundo junto.", "Minha avó dizia que Deus não pede crachá.", "No fim, todo mundo sai abraçado."), v("E de barriga cheia!", "Amém, axé e assim seja.", "É assim que tem que ser.")},
			// Cuidado
			{v("Você está com uma carinha cansada.", "Está tudo bem? Achei você tão quiet{L:o|a}.", "Fiquei preocupad{o|a} com você ontem."), v("Dormi mal. Muita coisa na cabeça.", "É saudade. Vem e vai.", "Não é nada... Quer dizer, é, mas passa."),
					v("Quer conversar? Eu tenho tempo.", "Passa lá em casa. Faço uma sopa.", "Não precisa carregar isso só."), v("Só de você perguntar já melhorou.", "Vou aceitar a sopa. E o ouvido.", "Obrigad{o|a}. De verdade.")}};

	private static final String[][][] CHUVA = {
			{v("Que toró!", "E eu que lavei roupa hoje...", "Esqueci o guarda-chuva de novo."), v("Fica aqui um pouco, já passa.", "Chuva boa para dormir.", "O meu cabe nós dois, se você andar torto."), v("Minha horta agradece.", "Cheiro de terra molhada é bom demais.", "Tomara que não alague a rua de baixo."),
					v("Qualquer coisa, a gente se ajuda.", "Pede um café e senta na janela.", "Se alagar, me chama.")}};
	private static final String[][][] NOITE = {
			{v("Já é tarde. Voltando do serviço?", "Que noite bonita, hein?", "Ainda acordad{L:o|a}?"), v("Saí agora. Só penso no meu travesseiro.", "Vim ver o céu. De dia a gente esquece dele.", "O sono não veio. Resolvi andar um pouco."), v("A cidade de noite parece outra.", "Vamos juntos até a esquina?", "Cuidado na volta."),
					v("Vamos. A companhia ajuda.", "Você também. Avisa quando chegar.", "É quando eu mais gosto dela.")}};
	/** Quem anda se estranhando: começa torto e nem sempre termina em paz. */
	private static final String[][][] ATRITO = {
			{v("Ah. É você.", "Achei que você ia mudar de calçada.", "Ainda bem que te encontrei. A gente precisa conversar."), v("Eu não vim discutir.", "Você ainda está com raiva?", "Lá vem você de novo..."),
					v("Você falou de mim pelas costas.", "Você nunca devolveu a minha escada!", "Me deixou esperando, e nem avisou."), v("Falei, sim. Estava magoad{o|a}. Foi errado.", "Eu ia devolver... e depois fiquei com vergonha.", "Você nem quis me ouvir!")}};
	private static final String[][] PAZ = {v("Podia ter falado comigo.", "Eu também exagerei.", "Está bem. Já perdi sono demais com isso."), v("Me desculpa.", "Vamos deixar isso para trás?", "Senti falta da nossa conversa."), v("Vem cá, me dá um abraço.", "Passa lá em casa. Tem café.", "Eu também senti.")},
			BRIGA = {v("Não quero ouvir desculpa.", "Agora é tarde para explicar.", "Sempre a mesma conversa!"), v("Então fica com a sua razão!", "Desse jeito não dá.", "Quando você se acalmar, a gente fala."), v("Tchau!", "Melhor mesmo.", "Hmpf.")};
	private static final String[][] FOFOCA = {v("Ficou sabendo da última?", "Você não vai acreditar.", "Eu não sou de contar, mas..."), v("Conta logo!", "Lá vem história.", "Fala baixo e fala tudo."), v("{noticia}"), v("Que bom! Notícia boa também tem que correr.", "Não me diga! Fiquei até emocionad{o|a}.", "Viu? Ainda tem jeito para tanta coisa."),
			v("Eu também acho.", "E olha que eu contei sem aumentar!", "Pois é. Vou contar lá em casa.")};

	/** @param paz sai preenchido com o fim de um atrito: true se fizeram as pazes */
	public record Roteiro(List<Linha> linhas, boolean atrito, boolean paz) {
	}

	public static Roteiro gerar(Pessoa a, Pessoa b, boolean chuva, boolean noite, @Nullable String noticia, RandomSource r) {
		return gerar(a.laco(b), a, b, chuva, noite, noticia, r);
	}

	/** Gente da mesma casa que se encontra na rua. {@code eDeA}: o que b é de a ("minha filha"). */
	static Roteiro emFamilia(Pessoa a, Pessoa b, String eDeA, String eDeB, RandomSource r) {
		String[][] v = a.crianca() && b.crianca() ? new String[][]{v("Aposto que chego primeiro!", "Você pegou o meu pião?"), v("Chega nada!", "Peguei emprestado. Emprestado!"), v("Vou contar lá em casa!", "Então amanhã é a minha vez."), v("Conta nada. Toma metade da bala.", "Combinado. Toca aqui!")}
				: b.crianca() ? new String[][]{v("{outro}! Eu estava te procurando.", "{outro}, já fez a lição?"), v("Eu só fui ali ver o cachorro!", "Quase! Falta... a lição."), v("Da próxima vez, avisa antes. Eu fico com o coração na mão.", "Quase é uma palavra muito comprida. Vamos fazer {2:juntos|juntas}?"), v("Aviso. Prometo. Posso levar o cachorro?", "Só se tiver bolo!")}
				: a.crianca() ? new String[][]{v("Olha! Achei você!", "Falta muito para chegar em casa?"), v("E eu achei você. Cadê o casaco?", "Falta o tanto de contar até cem."), v("No outro bolso. Do outro casaco.", "Um, dois, três... cem! Chegamos?"), v("Vem cá, sua mão está gelada.", "Espert{L:o|a}. Dá a mão para atravessar.")}
				: new String[][]{v("Olha quem eu encontro na rua! Já almoçou?", "Que bom te achar aqui. Leva o pão para casa?"), v("Comi em pé. Não conta para ninguém.", "Levo. E você, volta cedo?"), v("Guardei um prato para você no forno.", "Volto antes de escurecer. Hoje eu faço a janta."), v("É por isso que eu volto para casa.", "Então compro a sobremesa.")};
		List<Linha> l = new ArrayList<>();
		int k = r.nextInt(2);
		for (String[] vaga : v) {
			boolean primeiro = l.size() % 2 == 0;
			l.add(new Linha(primeiro, (primeiro ? a : b).falar(vaga[k], primeiro ? b : a)));
		}
		return new Roteiro(l, false, false);
	}

	static Roteiro gerar(Pessoa.Laco laco, Pessoa a, Pessoa b, boolean chuva, boolean noite, @Nullable String noticia, RandomSource r) {
		List<Linha> l = new ArrayList<>();
		boolean atrito = laco == Pessoa.Laco.ESTREMECIDO && r.nextInt(3) > 0, paz = false;
		if (atrito) {
			por(l, a, b, ATRITO[r.nextInt(ATRITO.length)], noticia, r);
			paz = r.nextInt(100) < (a.jeito() == Jeito.ESTOURADO || b.jeito() == Jeito.ESTOURADO ? 40 : 65);
			por(l, a, b, paz ? PAZ : BRIGA, noticia, r);
			return new Roteiro(l, true, paz);
		}
		if (laco != Pessoa.Laco.CONHECIDO || r.nextBoolean())
			por(l, a, b, new String[][]{OI, OI2}, noticia, r);
		String[][] assunto;
		if (noticia != null && r.nextInt(3) == 0)
			assunto = FOFOCA;
		else if (chuva && r.nextBoolean())
			assunto = CHUVA[r.nextInt(CHUVA.length)];
		else if (noite && r.nextBoolean())
			assunto = NOITE[r.nextInt(NOITE.length)];
		else
			assunto = COMUNS[r.nextInt(COMUNS.length)];
		por(l, a, b, assunto, noticia, r);
		por(l, a, b, new String[][]{FIM, FIM2}, noticia, r);
		return new Roteiro(l, false, false);
	}

	private static void por(List<Linha> l, Pessoa a, Pessoa b, String[][] vagas, @Nullable String noticia, RandomSource r) {
		for (String[] vaga : vagas) {
			boolean primeiro = l.size() % 2 == 0;
			Pessoa quem = primeiro ? a : b, outro = primeiro ? b : a;
			l.add(new Linha(primeiro, quem.falar(vaga[r.nextInt(vaga.length)], outro, "trabalho2", outro.trabalho(), "noticia", noticia == null ? "-" : noticia)));
		}
	}
}
