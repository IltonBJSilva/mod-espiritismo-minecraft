package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.pessoas.Visuais;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Texto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ficha de um morador da Terra. Sai inteira do {@code id}: a mesma pessoa tem sempre o mesmo nome, rosto, trabalho e
 * jeito, sem nada salvo no mundo. {@code funcao} é o posto de quem trabalha num prédio ("" = usa o ofício). O que muda (confiança, conselhos) fica no {@link Vinculo} de cada jogador.
 */
public record Pessoa(long id, boolean mulher, String nome, String sobrenome, Oficio oficio, String visual, Jeito jeito, String gosto, String sonho, String fe, String mania, String funcao) {
	private static final String[] ELAS = ("Ana Beatriz Célia Dalva Elisa Fátima Glória Helena Inês Joana Kátia Lúcia Marta Neide Olívia Paula Quitéria Rosa Sônia Teresa Úrsula Vera Yara Zélia Aline Bruna Cecília Débora Edna Flávia "
			+ "Graça Irene Júlia Lara Marina Nádia Patrícia Raquel Sílvia Tainá Valéria Alice Clarice Conceição Eunice Iracema Jandira Luana").split(" ");
	private static final String[] ELES = ("Antônio Benedito Carlos Davi Edson Fábio Geraldo Hugo Ivan João Kléber Luís Marcos Nelson Otávio Paulo Quirino Raimundo Sérgio Tiago Ulisses Vicente Wagner Zeca André Bruno Cícero Danilo "
			+ "Ernesto Felipe Gilberto Heitor Ítalo Jorge Leandro Mateus Nilo Osvaldo Pedro Renato Samuel Tomás Valdir Adão Caetano Domingos Joaquim Severino").split(" ");
	private static final String[] FAMILIAS = ("Almeida Barbosa Cardoso Duarte Esteves Farias Gomes Lacerda Machado Nogueira Oliveira Pacheco Queiroz Ramos Siqueira Tavares Vasconcelos Xavier Araújo Batista Campos Dias Freitas "
			+ "Guimarães Lopes Moreira Nascimento Peixoto Ribeiro Santana Teixeira Viana Azevedo Brandão Cunha Ferraz Leite Mendonça Pinheiro Rocha").split(" ");
	private static final String[] GOSTOS = {"café passado na hora", "pescar em silêncio", "novela antiga", "futebol de várzea", "bolo de fubá", "ouvir chuva no telhado", "jogar dominó na praça", "plantar tempero na janela", "dançar forró",
			"contar estrelas", "consertar rádio velho", "ler no ônibus", "andar de bicicleta", "pão de queijo quentinho", "cuidar de gato de rua", "samba de roda"};
	private static final String[] SONHOS = {"conhecer o mar", "abrir uma padaria", "terminar os estudos", "ter um quintal com jabuticabeira", "gravar uma música", "ver a família toda na mesma mesa", "aprender a dirigir", "escrever a história da minha avó",
			"viajar de trem", "montar uma biblioteca no bairro", "voltar à cidade onde nasci", "aprender violão"};
	private static final String[] FES = {"Vou à missa no domingo e cochilo no sermão, mas vou.", "Sou evangélic{o|a}, e o meu louvor é meio desafinado.", "Frequento o centro espírita. Fui por curiosidade e fiquei pela conversa.",
			"Sou de terreiro, como a minha avó era.", "Não sigo religião nenhuma. Tento ser gente boa, e já dá trabalho.", "Rezo do meu jeito, sem endereço certo.", "Sou da turma que respeita todas e discute com nenhuma."};
	private static final String[] MANIAS = {"Tenho mania de contar os degraus.", "Falo com as plantas, e elas não reclamam.", "Guardo barbante. Um dia vai servir.", "Esqueço o nome das pessoas e lembro o do cachorro delas.",
			"Chego sempre dez minutos antes e finjo que acabei de chegar.", "Eu canto quando fico nervos{o|a}.", "Não consigo ver quadro torto.", "Sempre levo guarda-chuva, até com sol."};

	static long mistura(long a, long b) {
		long x = a * 0x9E3779B97F4A7C15L + b;
		x = (x ^ x >>> 30) * 0xBF58476D1CE4E5B9L;
		x = (x ^ x >>> 27) * 0x94D049BB133111EBL;
		return x ^ x >>> 31;
	}

	/** Número de 0 a n-1 próprio desta pessoa para o assunto {@code k}. */
	static int sorte(long id, int k, int n) {
		return (int) Math.floorMod(mistura(id, k), (long) n);
	}

	private static String de(String[] l, long id, int k) {
		return l[sorte(id, k, l.length)];
	}

	// ---------------------------------------------------------------- Parentes: o próprio id diz o papel, o sexo e o sobrenome

	private static final long PARENTE = 0x5FA3C7L << 40;
	static final int ADULTO = 0, CRIANCA = 1, IDOSO = 2;
	private static final String[] MENINAS = "Lia Nina Clara Sofia Malu Bia Alice Luna Cora Iara Dora Isa Flora Júlia Maya Lara".split(" "), MENINOS = "Téo Caio Bento Davi Miguel Noé Ravi Tom Ian Léo João Otto Zeca Joca Kauê Rui".split(" ");

	/** Id de alguém que só existe por causa da família de {@code base} (filho, avó, cônjuge); {@link #de(long)} o entende sozinho. */
	static long parente(long base, int k, int papel, boolean mulher, String sobrenome) {
		int s = 0;
		while (s < FAMILIAS.length - 1 && !FAMILIAS[s].equals(sobrenome))
			s++;
		return PARENTE | (long) papel << 38 | (mulher ? 1L << 37 : 0) | (long) s << 31 | mistura(base, 900 + k) & 0x7FFFFFFFL;
	}

	private static boolean ehParente(long id) {
		return id >>> 40 == PARENTE >>> 40;
	}

	private static Pessoa parente(long id) {
		int papel = (int) (id >>> 38 & 3);
		boolean m = (id >>> 37 & 1) != 0;
		String s = FAMILIAS[(int) (id >>> 31 & 63) % FAMILIAS.length], sexo = m ? "_f_" : "_m_";
		if (papel == CRIANCA) {
			Pessoa p = completar(id, Oficio.ESTUDANTE, "crianca" + sexo + sorte(id, 2, Visuais.VARIANTES.get("crianca")) + ":00");
			return new Pessoa(id, m, de(m ? MENINAS : MENINOS, id, 4), s, p.oficio, p.visual, p.jeito, p.gosto, p.sonho, p.fe, p.mania, "").comIdade(4 + sorte(id, 13, 9));
		}
		List<Oficio> l = Oficio.COMUNS;
		Pessoa p = completar(id, papel == IDOSO ? Oficio.APOSENTADO : l.get(sorte(id, 1, l.size())), "morador" + sexo + (papel == IDOSO ? 3 + 4 * sorte(id, 2, 2) : new int[]{0, 1, 2, 4, 5, 6, 8, 9}[sorte(id, 2, 8)]));
		return new Pessoa(id, m, p.nome, s, p.oficio, p.visual, p.jeito, p.gosto, p.sonho, p.fe, p.mania, "");
	}

	/** Criança com esta idade: a altura vai junto na aparência ("crianca_f_2:56" = 56% de um adulto). */
	Pessoa comIdade(int anos) {
		int a = Mth.clamp(anos, 2, 13), corte = visual.indexOf(':');
		return corte < 0 ? this : new Pessoa(id, mulher, nome, sobrenome, oficio, visual.substring(0, corte) + ":" + (44 + a * 3), jeito, gosto, sonho, fe, mania, funcao);
	}

	/** A mesma pessoa com outro nome (filho a quem o jogador deu nome). */
	Pessoa chamada(String n, String s) {
		return new Pessoa(id, mulher, n, s, oficio, visual, jeito, gosto, sonho, fe, mania, funcao);
	}

	public boolean crianca() {
		return visual.startsWith("crianca");
	}

	public int idade() {
		if (crianca())
			return (Integer.parseInt(visual.substring(visual.indexOf(':') + 1)) - 44) / 3;
		return idoso() ? 64 + sorte(id, 13, 22) : oficio == Oficio.ESTUDANTE ? 18 + sorte(id, 13, 8) : 24 + sorte(id, 13, 34);
	}

	/** Pessoa das calçadas: a aparência também sai do id. */
	public static Pessoa de(long id) {
		if (ehParente(id))
			return parente(id);
		Oficio[] o = Oficio.values();
		Oficio of = o[sorte(id, 1, o.length)];
		String f = of.familia.isEmpty() ? "morador" : of.familia;
		int n = Visuais.VARIANTES.get(f), v = sorte(id, 2, n);
		if (f.equals("morador")) { // as variantes 3 e 7 são idosas
			boolean idosa = v % 4 == 3;
			if (idosa != (of == Oficio.APOSENTADO))
				v = of == Oficio.APOSENTADO ? 3 + 4 * (v % 2) : v - 1;
		}
		return completar(id, of, f + (sorte(id, 3, 2) == 0 ? "_f_" : "_m_") + v);
	}

	/** Morador que já tem aparência ({@code visual}), como os das vilas e cidades. */
	public static Pessoa de(long id, String visual) {
		if (!visual.contains("_"))
			return de(id);
		String f = visual.substring(0, visual.indexOf('_'));
		List<Oficio> l = new ArrayList<>();
		for (Oficio o : Oficio.values())
			if (o.familia.equals(f))
				l.add(o);
		if (l.isEmpty())
			l.addAll(f.equals("morador") && idosa(visual) ? List.of(Oficio.APOSENTADO) : Oficio.COMUNS);
		return completar(id, l.get(sorte(id, 1, l.size())), visual);
	}

	private static boolean idosa(String visual) {
		return visual.startsWith("morador") && (visual.charAt(visual.length() - 1) - '0') % 4 == 3;
	}

	private static Pessoa completar(long id, Oficio o, String visual) {
		boolean m = visual.contains("_f_");
		return new Pessoa(id, m, de(m ? ELAS : ELES, id, 4), de(FAMILIAS, id, 5), o, visual, Jeito.values()[sorte(id, 6, Jeito.values().length)], de(GOSTOS, id, 7), de(SONHOS, id, 8), de(FES, id, 9), de(MANIAS, id, 10), "");
	}

	/** A mesma pessoa no posto que ocupa num prédio da cidade. */
	public Pessoa naFuncao(String f) {
		return new Pessoa(id, mulher, nome, sobrenome, oficio, visual, jeito, gosto, sonho, fe, mania, f);
	}

	public boolean idoso() {
		return idosa(visual);
	}

	public String nomeCompleto() {
		return nome + " " + sobrenome;
	}

	public String trabalho() {
		return funcao.isEmpty() ? Texto.montar(oficio.nome, mulher, false, Map.of()) : funcao;
	}

	/** O problema número {@code ciclo} desta pessoa: um resolvido dá lugar a outro, sem repetir logo em seguida. */
	public Tema tema(int ciclo) {
		Tema[] t = Tema.values();
		int i = Mth.positiveModulo(sorte(id, 11, t.length) + ciclo * 5, t.length); // 5 e 12 são primos entre si: passa por todos
		while (!t[i].serve(this))
			i = (i + 1) % t.length;
		return t[i];
	}

	/** Laço com outra pessoa; é o mesmo visto dos dois lados. */
	public Laco laco(Pessoa o) {
		if (sobrenome.equals(o.sobrenome))
			return Laco.PARENTE;
		int n = sorte(id ^ o.id, 12, 100);
		return n < 28 ? Laco.AMIGO : n < 52 ? Laco.VIZINHO : n < 66 ? Laco.COLEGA : n < 84 ? Laco.CONHECIDO : Laco.ESTREMECIDO;
	}

	/** Monta uma frase dita por esta pessoa; {@code o} é de quem ou com quem ela fala. */
	public String falar(String modelo, Pessoa o, String... mais) {
		Map<String, String> v = new HashMap<>();
		v.put("nome", nomeCompleto());
		v.put("eu", nome);
		v.put("trabalho", trabalho());
		v.put("gosto", gosto);
		v.put("sonho", sonho);
		v.put("outro", o.nome);
		v.put("outroTodo", o.nomeCompleto());
		v.put("outroTrabalho", o.trabalho());
		v.put("outroGosto", o.gosto);
		v.put("relacao", laco(o).relacao);
		for (int i = 0; i + 1 < mais.length; i += 2)
			v.put(mais[i], mais[i + 1]);
		return Texto.montar(modelo, mulher, o.mulher, v);
	}

	public enum Laco {
		AMIGO("{L:meu amigo|minha amiga}"), VIZINHO("{L:meu vizinho|minha vizinha}"), COLEGA("{L:meu colega|minha colega} de outros tempos"), CONHECIDO("gente conhecida daqui"), PARENTE("da minha família"),
		ESTREMECIDO("alguém com quem eu me estranhei");

		final String relacao;

		Laco(String relacao) {
			this.relacao = relacao;
		}
	}
}
