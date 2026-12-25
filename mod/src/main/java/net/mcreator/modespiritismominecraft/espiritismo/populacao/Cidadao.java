package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;

/**
 * Um morador registrado: ficha imutável, derivada só de (semente do mundo, índice). Guarda números; os textos são
 * montados quando pedidos. Ver {@link Censo}.
 */
public final class Cidadao {
	private static final List<String> SOLTOS = List.of("tunica", "camisa", "vestido", "estudo", "trabalho");

	public final Censo censo;
	public final int indice;
	public final long semente;
	public final Grau grau;
	public final boolean mulher;
	public final int idade;
	/** Há quantos meses chegou à colônia. */
	public final int meses;
	/** Índice do outro morador com quem tem laço (recíproco). */
	public final int laco;
	public final Tabelas.Relacao relacao;
	/** Folga pessoal no horário, em ticks (-1000 a 1000). */
	public final int folga;
	public final boolean noturno;
	/** Aparência compacta ({@link Aparencia#compacta()}). */
	public final long aparencia;

	private final boolean conhecido;
	private final short tarefa, profissao, origem, temperamento, gosto, aprende, prenome, sobrenomes;
	private Perfil perfil;

	Cidadao(Censo censo, int indice) {
		this.censo = censo;
		this.indice = indice;
		Censo.Base b = censo.base(indice);
		this.semente = b.s();
		this.conhecido = b.conhecido();
		this.grau = b.grau();
		this.mulher = b.mulher();
		this.meses = b.meses();
		this.tarefa = (short) b.tarefa();
		this.laco = censo.laco(indice);
		Censo.Base o = censo.base(laco);
		int menor = Math.min(indice, laco);
		long sm = censo.sementeDe(menor);
		this.relacao = relacao(sm, b, o);
		boolean irmaos = relacao == Tabelas.Relacao.IRMAOS;
		// Quem se conhece da Terra vem do mesmo lugar.
		this.origem = (short) Aparencia.sorteio(relacao.terra ? sm : semente, 30, Tabelas.ORIGENS.size());
		this.sobrenomes = (short) censo.par(irmaos ? menor : indice);
		List<String> nomes = mulher ? Tabelas.NOMES_F : Tabelas.NOMES_M;
		int nome = Aparencia.sorteio(semente, 31, nomes.size());
		if (irmaos && indice != menor && o.mulher() == mulher && Aparencia.sorteio(sm, 31, nomes.size()) == nome)
			nome = (nome + 1) % nomes.size();
		this.prenome = (short) nome;
		Censo.Conhecido k = Censo.conhecido(indice);
		if (k != null) {
			this.idade = k.idade();
			this.profissao = (short) Tabelas.profissao(k.profissao());
		} else {
			int p = profissao(semente, meses);
			this.profissao = (short) p;
			// A juventude e a velhice existem, mas a maioria aparenta idade adulta.
			int i = 22 + (Aparencia.sorteio(semente, 33, 30) + Aparencia.sorteio(semente, 34, 34));
			this.idade = Tabelas.PROFISSOES.get(p).m().equals("estudante") ? 16 + Aparencia.sorteio(semente, 33, 9) : i;
		}
		this.temperamento = (short) Aparencia.sorteio(semente, 35, Tabelas.TEMPERAMENTOS.size());
		this.gosto = (short) Aparencia.sorteio(semente, 36, Tabelas.GOSTOS.size());
		this.aprende = (short) Aparencia.sorteio(semente, 37, Tabelas.APRENDIZADOS.size());
		this.folga = Aparencia.sorteio(semente, 38, 2001) - 1000;
		this.noturno = tarefa().noturna();
		String estilo = tarefa().estilo();
		if (!estilo.equals("saude") && grau != Grau.RECEM_CHEGADO && Aparencia.sorteio(semente, 39, 100) < 45)
			estilo = SOLTOS.get(Aparencia.sorteio(semente, 40, SOLTOS.size()));
		Aparencia a = Aparencia.de(semente, estilo, mulher, idade);
		if (irmaos && indice != menor)
			a = a.parente(Aparencia.de(sm, estilo, o.mulher(), idade));
		this.aparencia = a.compacta();
	}

	/** Simétrica: as duas pessoas chegam à mesma relação. Vínculo da Terra só entre quem viveu em épocas próximas. */
	private static Tabelas.Relacao relacao(long sm, Censo.Base a, Censo.Base b) {
		int r = Aparencia.sorteio(sm, 41, 100);
		boolean epoca = Math.abs(a.meses() - b.meses()) <= 360 && !a.conhecido() && !b.conhecido();
		if (epoca && r < 45)
			return r < 17 ? Tabelas.Relacao.IRMAOS : r < 31 ? Tabelas.Relacao.INFANCIA : Tabelas.Relacao.VIZINHOS;
		boolean firmes = a.grau() != Grau.RECEM_CHEGADO && b.grau() != Grau.RECEM_CHEGADO;
		if (firmes && Tabelas.TAREFAS.get(a.tarefa()).setor().equals(Tabelas.TAREFAS.get(b.tarefa()).setor()))
			return Tabelas.Relacao.COLEGAS;
		if (firmes && a.grau() != Grau.ADAPTACAO && b.grau() != Grau.ADAPTACAO && r % 2 == 0)
			return Tabelas.Relacao.ESTUDO;
		return Tabelas.Relacao.AMIGOS;
	}

	/** Profissão possível na época em que a pessoa viveu. */
	private static int profissao(long s, int meses) {
		int anos = meses / 12, n = Tabelas.PROFISSOES.size(), i = Aparencia.sorteio(s, 32, n);
		for (int k = 0; k < n; k++) {
			Tabelas.Profissao p = Tabelas.PROFISSOES.get((i + k * 7) % n);
			if (anos >= p.minAnos() && anos <= p.maxAnos())
				return (i + k * 7) % n;
		}
		return i;
	}

	// ================================================================ Leitura

	/** Escrito à mão (perfil e skin próprios), e não gerado. */
	public boolean conhecido() {
		return conhecido;
	}

	public Tabelas.Tarefa tarefa() {
		return Tabelas.TAREFAS.get(tarefa);
	}

	public Tabelas.Profissao profissao() {
		return Tabelas.PROFISSOES.get(profissao);
	}

	public Tabelas.Temperamento temperamento() {
		return Tabelas.TEMPERAMENTOS.get(temperamento);
	}

	public Tabelas.Gosto gosto() {
		return Tabelas.GOSTOS.get(gosto);
	}

	public String origem() {
		return Tabelas.ORIGENS.get(origem);
	}

	public String aprendizado() {
		return Texto.montar(Tabelas.APRENDIZADOS.get(aprende), mulher, false, Map.of());
	}

	public Cidadao outro() {
		return censo.get(laco);
	}

	public Aparencia aparencia() {
		return Aparencia.de(aparencia);
	}

	/** Só o primeiro nome (o que se usa na conversa). */
	public String primeiro() {
		if (conhecido) {
			String n = nome();
			int v = n.indexOf(',');
			return v > 0 ? n.substring(0, v) : n;
		}
		return (mulher ? Tabelas.NOMES_F : Tabelas.NOMES_M).get(prenome);
	}

	public String nome() {
		if (conhecido)
			return Perfis.genericos().get(indice).nome();
		int n = Tabelas.SOBRENOMES_2.size();
		return primeiro() + " " + Tabelas.SOBRENOMES_1.get(sobrenomes / n) + " " + Tabelas.SOBRENOMES_2.get(sobrenomes % n);
	}

	/** Função na colônia, com concordância ("jardineira"). Nunca o grau. */
	public String papel() {
		return Texto.montar(tarefa().papel(), mulher, false, Map.of());
	}

	/** Casa onde mora, ou null (em tratamento, ou cidade sem casas). */
	@Nullable
	public LayoutColonia.Edificio casa() {
		List<LayoutColonia.Edificio> l = Censo.moradias();
		return grau == Grau.RECEM_CHEGADO || l.isEmpty() ? null : l.get(Aparencia.sorteio(semente, 42, l.size()));
	}

	/** "no bairro da Regeneração"; recém-chegados ficam onde são tratados. */
	public String bairro() {
		LayoutColonia.Edificio c = casa();
		if (c == null || c.setor() == null)
			return grau == Grau.RECEM_CHEGADO ? tarefa().onde() : "no bairro residencial";
		return "no bairro " + (c.setor().linha1.endsWith("da") ? "da " : "do ") + c.setor().linha2;
	}

	/** "há três meses", "há mais de vinte anos". */
	public String tempo() {
		return tempo(meses);
	}

	private static final String[] ATE_19 = {"", "um", "dois", "três", "quatro", "cinco", "seis", "sete", "oito", "nove", "dez", "onze", "doze", "treze", "catorze", "quinze", "dezesseis", "dezessete", "dezoito", "dezenove"};
	private static final String[] DEZENAS = {"", "", "vinte", "trinta", "quarenta", "cinquenta", "sessenta", "setenta", "oitenta", "noventa"};

	static String tempo(int meses) {
		if (meses < 2)
			return "há poucas semanas";
		if (meses < 12)
			return "há " + ATE_19[meses] + " meses";
		int anos = meses / 12;
		if (anos == 1)
			return "há pouco mais de um ano";
		if (anos < 20)
			return "há " + ATE_19[anos] + " anos";
		if (anos < 100)
			return (anos % 10 == 0 ? "há " : "há mais de ") + DEZENAS[anos / 10] + " anos";
		return anos < 110 ? "há cerca de cem anos" : "há mais de um século";
	}

	/** Perfil para o resto do mod (tipo, zona, nome). O id basta para refazer a pessoa no cliente. */
	public Perfil perfil() {
		if (conhecido)
			return Perfis.genericos().get(indice);
		if (perfil == null)
			perfil = Perfil.de(censo.idPerfil(indice), nome(), tarefa().tipo()).local(tarefa().zona()).rotina(gosto().zona(), "praca").criar();
		return perfil;
	}
}
