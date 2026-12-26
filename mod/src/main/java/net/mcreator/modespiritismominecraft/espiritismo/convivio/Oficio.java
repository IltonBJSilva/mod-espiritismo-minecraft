package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import java.util.List;

/** Trabalho da pessoa; {@code familia} é a da skin em textures/cidadaos ("" = morador comum). */
public enum Oficio {
	COMERCIANTE("comerciante", "comerciante", "Abro a loja cedo e fecho quando o último freguês para de contar a vida dele.", "Vender é fácil. Difícil é lembrar o nome de todo mundo."),
	FEIRANTE("feirante", "comerciante", "Monto a barraca antes do sol. Às sete já vendi, já ri e já reclamei do preço do tomate.", "Freguês bom é o que volta, não o que gasta."),
	PROFESSOR("professor{|a}", "professor", "Dou aula. Tem dia em que ensino, tem dia em que aprendo, e os melhores são os dois juntos.", "Criança percebe na hora quando a gente finge que sabe."),
	MARCENEIRO("marceneir{o|a}", "artesao", "Trabalho com madeira. Ela racha se a gente tem pressa.", "Agora mesmo estou fazendo um berço por encomenda."),
	COSTUREIRO("costureir{o|a}", "artesao", "Conserto roupa. Você nem imagina o que as pessoas esquecem nos bolsos.", "Botão perdido tem conserto. Quase tudo tem."),
	COZINHEIRO("cozinheir{o|a}", "hospedeiro", "Cozinho para trinta pessoas por dia. Sal é responsabilidade.", "Quem cozinha com raiva queima o arroz. Já testei."),
	GARCOM("{garçom|garçonete}", "hospedeiro", "Atendo no café da esquina. Ouço meia história de cada mesa.", "Um obrigado muda o meu turno inteiro."),
	MOTORISTA("motorista de ônibus", "", "Dirijo ônibus. Conheço o bairro pela hora em que cada um acorda.", "Já parei fora do ponto para esperar uma senhora correndo. E paro de novo."),
	CARTEIRO("carteir{o|a}", "", "Entrego carta. Hoje é mais conta que carta, mas de vez em quando aparece uma de verdade.", "Cachorro bravo eu conheço pelo nome."),
	PEDREIRO("{pedreiro|mestra de obras}", "", "Trabalho em obra. Passo na rua e digo: essa parede fui eu que levantei.", "Prumo não aceita desculpa."),
	ENFERMEIRO("enfermeir{o|a}", "", "Trabalho no hospital. Tem noite que dura uma semana.", "Segurar a mão de alguém não está na ficha, mas é metade do serviço."),
	ESTUDANTE("estudante", "", "Estudo e faço uns bicos. Durmo quando dá.", "Me perguntam o que vou ser. Eu queria saber o que vou almoçar."),
	GARI("gari", "", "Varro estas ruas. Antes do sol, a cidade é só minha.", "Quem me dá bom dia eu reconheço de longe."),
	JARDINEIRO("jardineir{o|a}", "", "Cuido da praça. Planta não mente: se está mal, foi falta de cuidado.", "As mudas que plantei no ano passado já dão sombra para um passarinho."),
	APOSENTADO("aposentad{o|a}", "", "Já trabalhei muito. Agora meu ofício é sentar na praça e reparar.", "Todo mundo passa correndo. Eu já corri assim também.");

	public final String nome, familia, dia, detalhe;

	Oficio(String nome, String familia, String dia, String detalhe) {
		this.nome = nome;
		this.familia = familia;
		this.dia = dia;
		this.detalhe = detalhe;
	}

	static final List<Oficio> COMUNS = List.of(MOTORISTA, CARTEIRO, PEDREIRO, ENFERMEIRO, ESTUDANTE, GARI, JARDINEIRO);
}
