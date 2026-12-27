package net.mcreator.modespiritismominecraft.espiritismo.leis;

import net.minecraft.world.item.Item;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;

import java.util.ArrayList;
import java.util.List;

/**
 * Um momento do dia a dia em que uma das leis aparece. Nenhuma saída é "a certa": cada caminho tem a sua resposta e o seu depois.
 * Os textos aceitam as marcas de {@code Texto}; {@code {outro}} é a segunda pessoa da cena.
 */
public final class Situacao {
	/** Modelo de {@code espiritismo_leis} em volta da pessoa: passos para o lado e para a frente. */
	public record Peca(String modelo, double lado, double frente, float escala) {
	}

	/** Uma escolha e o que vem dela. */
	public static final class Caminho {
		public final String id, texto, resposta;
		public final Atitude tom;
		/** Quanto a escolha pesa: 1 ou 2 quando ajuda, 0 quando só muda o rumo, -1 quando machuca. */
		public final int moral;
		int custo, paes, dias = 1;
		Item premio;
		/** Se não for nulo, o cenário fica assim logo depois da escolha. */
		List<Peca> agora;
		List<Peca> depois = List.of();
		String chamado = "Ei! Que bom encontrar você de novo.", desfecho, fecho = "Que bom saber. Até a próxima!", resumo;
		String reparo, reparoResposta, reparoResumo;
		List<Peca> reparado;

		Caminho(String id, Atitude tom, String texto, int moral, String resposta) {
			this.id = id;
			this.tom = tom;
			this.texto = texto;
			this.moral = moral;
			this.resposta = resposta;
		}

		Caminho custa(int v) {
			custo = v;
			return this;
		}

		/** Pães que o jogador leva. */
		Caminho leva(int n) {
			paes = n;
			return this;
		}

		/** Presente que vem no reencontro. */
		Caminho ganha(Item i) {
			premio = i;
			return this;
		}

		Caminho agora(Peca... p) {
			agora = List.of(p);
			return this;
		}

		/** O reencontro, daqui a {@code dias}. */
		Caminho depois(int dias, String chamado, String fala, Peca... p) {
			this.dias = dias;
			this.chamado = chamado;
			desfecho = fala;
			depois = List.of(p);
			return this;
		}

		Caminho fecho(String s) {
			fecho = s;
			return this;
		}

		/** Como fica escrito na tela das leis. */
		Caminho resumo(String s) {
			resumo = s;
			return this;
		}

		/** O caminho de volta: o que se pode dizer, como a pessoa recebe e o que fica no lugar. */
		Caminho reparo(String fala, String resposta, String resumo, Peca... p) {
			reparo = fala;
			reparoResposta = resposta;
			reparoResumo = resumo;
			reparado = List.of(p);
			return this;
		}

		public boolean machuca() {
			return moral < 0;
		}

		public boolean temReparo() {
			return reparo != null;
		}

		public int custo() {
			return custo;
		}

		/** Todos os textos, para a conferência. */
		List<String> textos() {
			List<String> v = new ArrayList<>(List.of(texto, resposta, chamado, desfecho, fecho, resumo));
			if (reparo != null)
				v.addAll(List.of(reparo, reparoResposta, reparoResumo));
			return v;
		}
	}

	public final String id, titulo, dica;
	public final Lei lei;
	/** Aparências possíveis de quem chama e da segunda pessoa (vazio = não há). */
	final String[] visuais, outros;
	/** Situação de campo: não precisa de cidade nem de vila por perto. */
	final boolean campo;
	List<Peca> pecas = List.of();
	String papel = "", chamado, abertura, pergunta, detalhe, reflexao;
	final List<Caminho> caminhos = new ArrayList<>();

	Situacao(String id, Lei lei, String titulo, String dica, String visuais, String outros, boolean campo) {
		this.id = id;
		this.lei = lei;
		this.titulo = titulo;
		this.dica = dica;
		this.visuais = visuais.split(" ");
		this.outros = outros.isEmpty() ? new String[0] : outros.split(" ");
		this.campo = campo;
	}

	/** Tudo o que esta situação pode dizer a quem joga. */
	public List<String> falas() {
		List<String> l = new java.util.ArrayList<>(List.of(chamado, abertura, pergunta, detalhe, reflexao));
		caminhos.forEach(c -> l.addAll(c.textos()));
		return l;
	}

	Situacao cena(String chamado, String abertura, Peca... p) {
		this.chamado = chamado;
		this.abertura = abertura;
		pecas = List.of(p);
		return this;
	}

	/** O que a pessoa faz na vida, quando a história pede. */
	Situacao papel(String s) {
		papel = s;
		return this;
	}

	/** O que se descobre perguntando antes de escolher. */
	Situacao saber(String pergunta, String detalhe) {
		this.pergunta = pergunta;
		this.detalhe = detalhe;
		return this;
	}

	Situacao reflexao(String s) {
		reflexao = s;
		return this;
	}

	Situacao com(Caminho... c) {
		caminhos.addAll(List.of(c));
		return this;
	}

	public String reflexao() {
		return reflexao;
	}

	public List<Caminho> caminhos() {
		return caminhos;
	}

	public Caminho caminho(String id) {
		for (Caminho c : caminhos)
			if (c.id.equals(id))
				return c;
		return null;
	}
}
