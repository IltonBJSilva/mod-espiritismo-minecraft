package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.neoforged.neoforge.registries.DeferredItem;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.function.Supplier;

/** O que se pode ser na cidade. Todo trabalho útil conta; o salário cresce com a prática. */
public enum Profissao {
	TAXISTA("Taxista", "Leva gente de um canto a outro, com hora marcada, sacolas e boa conversa.", "O turno empresta o carro. Dirija com calma: passageiro também tem coração.", 0, 24, 0xE0B030, 15, () -> RegistroOficios.CHAVE_TAXI),
	DOCENTE("Docente", "Tira dúvidas da turma, corrige provas e ajuda quem ficou para trás.", "A escola espera na porta da sala. Explicar de novo também é ensinar.", 6, 18, 0x4F8FD0, 17, () -> RegistroOficios.DIARIO),
	SOCORRISTA("Socorrista", "Atende chamados na rua, mede pressão na praça e leva remédio a quem não pode sair.", "Escute antes de agir. Na dúvida, chame o 192.", 0, 24, 0xD96A5A, 18, () -> RegistroOficios.MALETA),
	PAISAGISTA("Paisagista", "Reanima canteiros e deixa praças e parques limpos.", "Leve o regador. O bairro repara, mesmo quando não diz.", 6, 18, 0x5BA867, 14, () -> RegistroOficios.REGADOR),
	COZINHA("Chef de cozinha", "Monta os pratos do almoço, entrega marmitas e escolhe o que vem da feira.", "A cozinha da hospedaria é pequena e o movimento é grande.", 6, 21, 0xE08A4A, 15, () -> RegistroOficios.COLHER),
	JORNALISTA("Jornalista", "Ouve testemunhas, fotografa a cidade e entrega a edição do dia.", "O que você apura sai no jornal de verdade. Escreva só o que confirmou.", 6, 21, 0x5FA3A0, 16, () -> RegistroOficios.CAMERA),
	ASSISTENTE("Assistente social", "Visita famílias, leva cestas e acompanha até o abrigo quem está na rua.", "Ninguém é um problema: é alguém com um problema.", 6, 20, 0xB57AC0, 16, () -> RegistroOficios.PRANCHETA);

	static final String[] NIVEIS = {"Começando", "Com prática", "De confiança", "Referência", "Mestria"};
	static final int[] PRECISA = {0, 4, 10, 20, 35};

	public final String nome, descricao, conselho;
	/** Horas do dia (6 = nascer do sol) em que há expediente. */
	public final int abre, fecha;
	public final int cor, base;
	final Supplier<DeferredItem<?>> ferramenta;

	Profissao(String nome, String descricao, String conselho, int abre, int fecha, int cor, int base, Supplier<DeferredItem<?>> ferramenta) {
		this.nome = nome;
		this.descricao = descricao;
		this.conselho = conselho;
		this.abre = abre;
		this.fecha = fecha;
		this.cor = cor;
		this.base = base;
		this.ferramenta = ferramenta;
	}

	public boolean aberta(long relogio) {
		int h = (int) Math.floorMod(relogio / 1000 + 6, 24L);
		return h >= abre && h < fecha;
	}

	/** Onde o trabalho começa. */
	Modelo[] sede() {
		return switch (this) {
			case TAXISTA -> new Modelo[]{Modelo.RODOVIARIA, Modelo.PREFEITURA};
			case DOCENTE -> new Modelo[]{Modelo.ESCOLA_GRANDE, Modelo.ESCOLINHA};
			case SOCORRISTA -> new Modelo[]{Modelo.HOSPITAL_GERAL, Modelo.POSTO_SAUDE};
			case PAISAGISTA -> new Modelo[]{Modelo.PARQUE, Modelo.PRACINHA};
			case COZINHA -> new Modelo[]{Modelo.HOSPEDARIA, Modelo.MERCADO};
			case JORNALISTA, ASSISTENTE -> new Modelo[]{Modelo.PREFEITURA};
		};
	}

	/** 0 a 4, conforme as tarefas feitas. */
	static int nivel(int feitas) {
		int n = 0;
		while (n + 1 < PRECISA.length && feitas >= PRECISA[n + 1])
			n++;
		return n;
	}

	static Profissao de(String s) {
		for (Profissao p : values())
			if (p.name().equals(s))
				return p;
		return null;
	}
}
