package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.mcreator.modespiritismominecraft.espiritismo.populacao.Falario.Topico;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Agenda;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;

import java.util.Map;
import java.util.List;
import java.util.HashMap;

/**
 * Monta o que um morador registrado diz. Puro e local (sem rede, sem IA): escolhe uma frase por vaga de
 * {@link Falario}, conforme a pessoa e quantas vezes ela já respondeu, e faz a concordância em {@link Texto}.
 */
public final class Falas {
	private Falas() {
	}

	/** Um local de que se pode perguntar o caminho. */
	public record Lugar(String zona, String nome) {
	}

	/** Com artigo, sempre no singular ("fica"). A lista exibida ao jogador só traz os que existem na cidade atual. */
	public static final List<Lugar> LUGARES = List.of(new Lugar("praca", "a Praça"), new Lugar("hospital", "o Hospital"), new Lugar("governadoria", "a Governadoria"), new Lugar("biblioteca", "a Biblioteca"),
			new Lugar("escola", "a Escola"), new Lugar("auditorio", "o Auditório"), new Lugar("jardins_de_cura", "o parque dos Jardins de Cura"), new Lugar("bosque", "o Bosque das Águas"),
			new Lugar("campo_da_musica", "o Campo da Música"), new Lugar("oficinas", "o prédio das Oficinas"), new Lugar("torre_comunicacao", "a Torre de Comunicação"),
			new Lugar("residencias", "o bairro residencial"), new Lugar("estacao_aerobus", "a estação central do aeróbus"), new Lugar("mirante_entrada", "o Mirante"));

	/** Quantas combinações diferentes o tópico tem neste grau (antes dos dados pessoais). */
	public static long combinacoes(Grau g, Topico t) {
		long n = 1;
		for (String[] vaga : Falario.PECAS.get(g).get(t))
			n *= vaga.length;
		if (t == Topico.CASUAL && g != Grau.RECEM_CHEGADO && g != Grau.BENFEITOR) // a primeira vaga é {afazer}: várias frases por afazer
			n *= java.util.Arrays.stream(Horario.Afazer.values()).mapToInt(a -> Falario.afazer(a).length).min().orElse(1);
		if (t == Topico.ENSINA && g != Grau.RECEM_CHEGADO)
			n *= (g == Grau.BENFEITOR ? Ensinos.comBreve() : Ensinos.TODOS).size();
		return n;
	}

	/** O ensino que a pessoa dá na n-ésima vez: cada um percorre a lista por um caminho próprio, sem repetir até o fim. */
	public static Ensinos.Ensino ensino(Cidadao c, int n) {
		List<Ensinos.Ensino> l = c.grau == Grau.BENFEITOR ? Ensinos.comBreve() : Ensinos.TODOS;
		return l.get(Math.floorMod(Aparencia.sorteio(c.semente, 90, l.size()) + n * passo(c, l.size()), l.size()));
	}

	private static int passo(Cidadao c, int n) {
		int p = 1 + Aparencia.sorteio(c.semente, 91, Math.max(1, n - 1));
		while (mdc(p, n) != 1)
			p = p % n + 1;
		return p;
	}

	private static int mdc(int a, int b) {
		return b == 0 ? a : mdc(b, a % b);
	}

	/** Quem chegou há pouco só conhece alguns lugares; quem está em adaptação, quase todos. */
	public static boolean conhece(Cidadao c, String zona) {
		int r = Aparencia.sorteio(c.semente, 100 + Math.floorMod(zona.hashCode(), 1000), 100);
		return zona.equals("praca") || zona.equals("hospital") || switch (c.grau) {
			case RECEM_CHEGADO -> r < 20;
			case ADAPTACAO -> r < 65;
			case APRENDIZ -> r < 88;
			default -> r < 97;
		};
	}

	/**
	 * @param vez      quantas vezes já falou com esta pessoa (varia a resposta)
	 * @param extras   valores a mais ({@code lugar}, {@code direcao})
	 */
	public static String montar(Cidadao c, Topico t, int vez, long relogio, Map<String, String> extras) {
		Map<String, String> v = valores(c, vez, relogio);
		v.putAll(extras);
		StringBuilder s = new StringBuilder();
		String[][] vagas = Falario.PECAS.get(c.grau).get(t);
		for (int i = 0; i < vagas.length; i++) {
			String[] op = vagas[i];
			// Cada vaga anda no seu ritmo: a combinação só volta depois de muitas conversas.
			int k = Aparencia.sorteio(c.semente, 200 + t.ordinal() * 8 + i, op.length) + vez + (i == 0 ? 0 : vez / vagas[i - 1].length);
			if (!s.isEmpty())
				s.append(' ');
			s.append(op[Math.floorMod(k, op.length)]);
		}
		return Texto.montar(s.toString(), c.mulher, c.outro().mulher, v);
	}

	private static Map<String, String> valores(Cidadao c, int vez, long relogio) {
		Cidadao o = c.outro();
		Tabelas.Tarefa t = c.tarefa(), to = o.tarefa();
		Map<String, String> v = new HashMap<>();
		int real = Agenda.horaDoDia(relogio);
		v.put("hora", real < 6000 || real >= 23000 ? "bom dia" : real < 12500 ? "boa tarde" : "boa noite");
		v.put("nome", c.nome());
		v.put("primeiro", c.primeiro());
		v.put("prof", c.profissao().nome(c.mulher));
		v.put("lembranca", c.profissao().lembranca());
		v.put("origem", c.origem());
		v.put("tempo", c.tempo());
		v.put("bairro", c.bairro());
		v.put("papel", t.papel());
		v.put("onde", t.onde());
		v.put("faz", t.faz());
		v.put("detalhe", t.detalhe());
		v.put("jeito", c.temperamento().jeito());
		v.put("vicio", c.temperamento().vicios().get(Math.floorMod(c.indice + vez, c.temperamento().vicios().size())));
		v.put("gosto", c.gosto().texto());
		v.put("aprende", c.aprendizado());
		v.put("laco", o.nome());
		v.put("lacoOnde", to.onde());
		v.put("lacoDeOnde", to.deOnde());
		v.put("relacao", c.relacao.eu);
		v.put("como", c.relacao.como.get(Aparencia.sorteio(c.semente, 92, c.relacao.como.size())));
		Ensinos.Ensino e = ensino(c, vez);
		v.put("ensino", e.simples());
		v.put("explica", e.explica());
		v.put("ref", e.ref());
		if (!e.breve().isEmpty())
			v.put("breve", e.breve());
		String[] af = Falario.afazer(Horario.em(c, relogio).afazer());
		v.put("afazer", af[Math.floorMod(Aparencia.sorteio(c.semente, 93, af.length) + vez, af.length)]);
		return v;
	}

	/** Cumprimento curto a quem passa (barra de ação). */
	public static String aceno(Cidadao c, long relogio) {
		return Texto.maiuscula(valores(c, 0, relogio).get("hora")) + switch (c.grau) {
			case RECEM_CHEGADO -> "...";
			case BENFEITOR -> ".";
			default -> Aparencia.sorteio(c.semente, 94, 2) == 0 ? "!" : ". Que bom ver você.";
		};
	}

	/** Uma frase solta de conversa entre moradores, para quem passa ouvir. */
	public static String entreouvida(Cidadao c, int vez, long relogio) {
		String m = switch (Math.floorMod(vez, 3)) {
			case 0 -> c.profissao().lembranca();
			case 1 -> c.grau == Grau.RECEM_CHEGADO ? "Hoje já fiz mais do que ontem." : c.tarefa().detalhe();
			default -> "Estou aprendendo {aprende}.";
		};
		return Texto.montar(m, c.mulher, c.outro().mulher, valores(c, vez, relogio));
	}
}
