package net.mcreator.modespiritismominecraft.espiritismo.biblioteca;

import javax.annotation.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Biblioteca interativa (PROMPT V3 §19.6): pesquisa por TEMA/conceito, cruzando o glossário, as trilhas de aprendizagem
 * e as seções das obras do catálogo — em vez de ler os livros só em sequência.
 * <p>
 * Há temas prontos (reencarnação, mediunidade, caridade...), cada um com palavras-chave; a busca livre aceita qualquer
 * palavra. A comparação ignora maiúsculas e acentos ("reencarnacao" acha "Reencarnação"). Só dados: cliente e servidor
 * usam a mesma classe. Nada é citação nova: os resultados apontam para textos que já estão no catálogo.
 */
public final class Temas {
	private Temas() {
	}

	/** @param chaves palavras-chave já normalizadas (minúsculas, sem acento); a busca usa o começo das palavras */
	public record Tema(String id, String nome, String descricao, List<String> chaves) {
	}

	/** Resultado cruzado. {@code secoes}: "obraId/secaoId". */
	public record Resultado(@Nullable Tema tema, List<Glossario.Termo> termos, List<Trilhas.Modulo> modulos, List<String> secoes) {
		public int total() {
			return termos.size() + modulos.size() + secoes.size();
		}

		public boolean vazio() {
			return total() == 0;
		}
	}

	public static final Map<String, Tema> TEMAS = new LinkedHashMap<>();
	public static final int MAX_SECOES = 40;

	private static void t(String id, String nome, String descricao, String... chaves) {
		TEMAS.put(id, new Tema(id, nome, descricao, List.of(chaves)));
	}

	static {
		t("reencarnacao", "Reencarnação", "A pluralidade das existências: voltar à vida corporal para aprender e progredir.", "reencarn", "pluralidade das existencias", "vidas sucessivas",
				"esquecimento do passado", "renasc");
		t("mediunidade", "Mediunidade", "A faculdade de perceber os Espíritos ou servir de intermediário, e o cuidado que ela pede.", "mediun", "medium", "psicograf", "comunicac",
				"mistifica", "crivo da razao");
		t("caridade", "Caridade", "Benevolência, indulgência e perdão; a ajuda material e a moral.", "caridade", "benevolencia", "indulgencia", "esmola", "fora da caridade", "doac");
		t("causa_efeito", "Lei de causa e efeito", "Cada um colhe o que planta; as consequências educam e o bem repara.", "causa e efeito", "expiac", "reparac", "arrependimento",
				"consequencia", "provas");
		t("pluralidade_mundos", "Pluralidade dos mundos", "Os muitos mundos habitados, em diferentes graus de adiantamento.", "mundos habitados", "pluralidade dos mundos", "muitas moradas",
				"mundos", "moradas");
		t("sono", "Sono e emancipação da alma", "No sono, o Espírito recobra parte da liberdade: sonhos, encontros, visitas.", "sono", "sonho", "emancipac", "desdobramento");
		t("desencarnacao", "Morte e desencarnação", "O que acontece na morte do corpo e a perturbação que pode vir depois.", "desencarn", "morte", "perturbac", "alem-tumulo", "apos a morte");
		t("prece", "Prece", "O pensamento dirigido a Deus e aos bons Espíritos: sem fórmula, com sinceridade.", "prece", "orac", "orar", "pedi e obtereis");
		t("perispirito", "Espírito, perispírito e corpo", "O ser inteligente, o corpo e o envoltório que os liga.", "perispirito", "envoltorio", "espirito e materia", "fluido", "alma");
		t("obsessao", "Obsessão e desobsessão", "A influência persistente de Espíritos imperfeitos e como se esclarece, sem violência.", "obsess", "subjugac", "fascinac", "influencia dos espiritos");
		t("livre_arbitrio", "Livre-arbítrio", "A liberdade de escolher e a responsabilidade que vem com ela.", "livre-arbitrio", "livre arbitrio", "liberdade", "responsabilidade", "escolha");
		t("progresso", "Progresso e escala espírita", "Todos os Espíritos progridem; as ordens da escala são degraus, não castas.", "escala espirita", "progresso", "perfeic", "espiritos imperfeitos",
				"espiritos puros");
		t("perdao", "Perdão e reconciliação", "Perdoar as ofensas e reconciliar-se com os adversários.", "perdao", "perdoar", "reconcilia", "misericord", "ofensa");
		t("deus", "Deus e as leis morais", "A inteligência suprema e a lei de Deus escrita na consciência.", "deus", "lei natural", "leis morais", "consciencia", "lei de deus");
		t("vida_espiritual", "Vida no mundo espiritual", "Colônias, Umbral e o trabalho depois da morte — conforme as obras mediúnicas, com a origem indicada.", "nosso lar", "colonia", "umbral",
				"erraticidade", "ministerio", "mundo espiritual");
		t("trabalho", "Trabalho e serviço", "O trabalho como lei da natureza e como oportunidade de servir.", "trabalho", "servico", "servir", "ocupac");
	}

	/** Minúsculas, sem acentos, espaços simples. */
	public static String normalizar(String s) {
		if (s == null)
			return "";
		String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
		return n.toLowerCase().replaceAll("\\s+", " ").strip();
	}

	/** Tema pronto que corresponde à consulta (pelo id, nome ou por uma palavra-chave), ou null. */
	@Nullable
	public static Tema tema(String consulta) {
		String q = normalizar(consulta);
		if (q.length() < 3)
			return null;
		for (Tema t : TEMAS.values())
			if (t.id().equals(q) || normalizar(t.nome()).equals(q))
				return t;
		for (Tema t : TEMAS.values()) {
			if (normalizar(t.nome()).contains(q))
				return t;
			for (String c : t.chaves())
				if (q.startsWith(c) || (q.length() >= 4 && c.startsWith(q)))
					return t;
		}
		return null;
	}

	private static boolean contem(String texto, List<String> termos) {
		String n = normalizar(texto);
		for (String t : termos)
			if (n.contains(t))
				return true;
		return false;
	}

	/**
	 * Pesquisa cruzada. Se a consulta corresponde a um tema pronto, usa as palavras-chave do tema (mais a própria
	 * consulta); senão, procura a palavra digitada. Consultas com menos de 3 letras não devolvem nada.
	 */
	public static Resultado buscar(String consulta) {
		String q = normalizar(consulta);
		List<Glossario.Termo> termos = new ArrayList<>();
		List<Trilhas.Modulo> modulos = new ArrayList<>();
		List<String> secoes = new ArrayList<>();
		if (q.length() < 3)
			return new Resultado(null, termos, modulos, secoes);
		Tema tema = tema(q);
		List<String> palavras = new ArrayList<>();
		if (tema != null)
			palavras.addAll(tema.chaves());
		if (!palavras.contains(q) && (tema == null || !normalizar(tema.nome()).equals(q)))
			palavras.add(q);

		// Glossário: primeiro os termos cujo NOME casa, depois os que citam o assunto na definição.
		List<Glossario.Termo> porDefinicao = new ArrayList<>();
		for (Glossario.Termo g : Glossario.TERMOS.values()) {
			if (contem(g.nome(), palavras) || contem(g.id().replace('_', ' '), palavras))
				termos.add(g);
			else if (contem(g.definicao(), palavras))
				porDefinicao.add(g);
		}
		termos.addAll(porDefinicao);

		// Trilhas: título primeiro, depois o corpo do módulo.
		List<Trilhas.Modulo> porCorpo = new ArrayList<>();
		for (Trilhas.Modulo m : Trilhas.MODULOS.values()) {
			if (contem(m.titulo(), palavras) || contem(m.id().replace('_', ' '), palavras))
				modulos.add(m);
			else if (contem(m.explicacao(), palavras) || contem(m.situacao(), palavras) || contem(m.exemplo(), palavras))
				porCorpo.add(m);
		}
		modulos.addAll(porCorpo);

		// Obras: seções cujo título casa, depois as que tratam do assunto no texto, depois obras catalogadas sob o assunto.
		List<String> porTexto = new ArrayList<>();
		for (Catalogo.Obra o : Catalogo.OBRAS.values()) {
			boolean assunto = false;
			for (String a : o.assuntos())
				assunto |= contem(a, palavras);
			for (Catalogo.Secao s : o.secoes()) {
				String chave = o.id() + "/" + s.id();
				if (contem(s.titulo(), palavras))
					secoes.add(chave);
				else if (contem(s.texto(), palavras) || (assunto && s == o.secoes().get(0)))
					porTexto.add(chave);
			}
		}
		secoes.addAll(porTexto);
		if (secoes.size() > MAX_SECOES)
			secoes = new ArrayList<>(secoes.subList(0, MAX_SECOES));
		return new Resultado(tema, termos, modulos, secoes);
	}
}
