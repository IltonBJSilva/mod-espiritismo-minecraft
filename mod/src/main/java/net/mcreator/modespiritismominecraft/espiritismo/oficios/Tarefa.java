package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Os tipos de tarefa de cada profissão, e os do trabalho voluntário (sem profissão e sem pagamento). */
public enum Tarefa {
	CORRIDA(Profissao.TAXISTA, Jeito.CARONA, "Corrida pela cidade"), CORRIDA_COM_HORA(Profissao.TAXISTA, Jeito.CARONA, "Corrida com hora marcada"), CORRIDA_COM_COMPRAS(Profissao.TAXISTA, Jeito.CARONA, "Passageiro com compras"),
	//
	AULA(Profissao.DOCENTE, Jeito.GENTE, "Tirar dúvidas da turma"), REFORCO(Profissao.DOCENTE, Jeito.GENTE, "Aula de reforço em casa"),
	//
	CHAMADO(Profissao.SOCORRISTA, Jeito.GENTE, "Chamado na rua"), PRESSAO(Profissao.SOCORRISTA, Jeito.GENTE, "Medir pressão na calçada"), REMEDIOS(Profissao.SOCORRISTA, Jeito.GENTE, "Levar remédio em casa"),
	//
	CANTEIROS(Profissao.PAISAGISTA, Jeito.PONTOS, "Reanimar canteiros"), LIMPEZA(Profissao.PAISAGISTA, Jeito.PONTOS, "Limpar a praça"),
	//
	MARMITAS(Profissao.COZINHA, Jeito.GENTE, "Entregar marmitas"), FEIRA(Profissao.COZINHA, Jeito.GENTE, "Trazer ingredientes"),
	//
	REPORTAGEM(Profissao.JORNALISTA, Jeito.GENTE, "Ouvir testemunhas"), FOTO(Profissao.JORNALISTA, Jeito.FOTO, "Foto da edição"), JORNAIS(Profissao.JORNALISTA, Jeito.GENTE, "Entregar o jornal"),
	//
	VISITA(Profissao.ASSISTENTE, Jeito.GENTE, "Visita a uma família"), CESTA(Profissao.ASSISTENTE, Jeito.GENTE, "Levar uma cesta"), ACOLHER(Profissao.ASSISTENTE, Jeito.JUNTO, "Acompanhar até o abrigo"),
	// Voluntariado
	SOPA(null, Jeito.GENTE, "Servir na Casa da Sopa"), CONVITE(null, Jeito.GENTE, "Convidar doadores de sangue"),
	MUTIRAO(null, Jeito.PONTOS, "Mutirão na obra do bairro");

	/** Como se joga: levar no carro, falar com gente, caminhar junto, cuidar de pontos na rua ou fotografar. */
	enum Jeito {
		CARONA, GENTE, JUNTO, PONTOS, FOTO
	}

	public final @Nullable Profissao profissao;
	final Jeito jeito;
	public final String nome;

	Tarefa(@Nullable Profissao profissao, Jeito jeito, String nome) {
		this.profissao = profissao;
		this.jeito = jeito;
		this.nome = nome;
	}

	static List<Tarefa> de(@Nullable Profissao p) {
		List<Tarefa> v = new ArrayList<>();
		for (Tarefa t : values())
			if (t.profissao == p)
				v.add(t);
		return v;
	}

	static @Nullable Tarefa de(String s) {
		for (Tarefa t : values())
			if (t.name().equals(s))
				return t;
		return null;
	}
}
