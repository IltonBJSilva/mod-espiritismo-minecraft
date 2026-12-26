package net.mcreator.modespiritismominecraft.espiritismo.convivio;

/**
 * O que alguém confia ao jogador. {@code {alvo}} é a pessoa de quem se fala. A ordem é salva: só acrescente no fim.
 */
enum Segredo {
	FESTA("uma festa surpresa", "Estou preparando uma festa surpresa para {alvo}. Se {L:ele|ela} descobrir, acaba a graça!", "{dono} está preparando uma festa surpresa para você.", "Uma festa? Para mim? Ah... Agora vou ter que fingir susto.",
			"A surpresa deu certo! {alvo} chorou, riu e queimou a língua no bolo. Obrigad{o|a} por guardar.", "{alvo} já sabia da festa. Fingiu direitinho, mas eu vi. Só você sabia.", false),
	AJUDA("a dívida paga às escondidas", "Fui eu que paguei a conta atrasada de {alvo}. Não quero que saiba. Senão vira dívida comigo.", "Foi {dono} quem pagou a sua conta atrasada.", "Foi {dono}? E eu aqui agradecendo ao banco... Vou ter que falar com {L:ele|ela}.",
			"{alvo} está mais leve, e nem desconfia. Era isso que eu queria. Obrigad{o|a} por não contar.", "{alvo} veio me agradecer, com vergonha. Era isso que eu não queria. Eu pedi segredo.", false),
	AFETO("um amor calado", "Gosto de {alvo} faz três anos. Três! E até hoje só falei do tempo.", "{dono} gosta de você faz três anos.", "De mim? Três anos? E eu achando que era assunto sobre a chuva...",
			"Criei coragem e falei eu mesm{o|a}. {alvo} riu e disse: \"até que enfim\". Obrigad{o|a} por deixar que fosse eu.", "{alvo} mudou de calçada quando me viu. Não era assim que eu queria que soubesse.", false),
	SAUDE("uma dor escondida", "Ando com uma dor no peito e não contei em casa. Não quero assustar {alvo}.", "{dono} anda com uma dor no peito e tem medo de contar.", "O quê?! Vou agora mesmo levar ao médico. Obrigad{L:o|a} por me avisar. Eu ia ficar sem saber.",
			"Pensei no que você disse e fui ao médico. Era a pressão. Já estou tomando remédio.", "Fiquei com raiva de você por contar. Aí {alvo} me levou ao médico, e era a pressão. Você fez bem.", true),
	PARTIDA("a vontade de partir", "Recebi uma proposta de trabalho em outra cidade. Ainda não contei a {alvo}. Nem sei se vou.", "{dono} recebeu uma proposta para trabalhar em outra cidade.", "Outra cidade? E não me falou nada? Vou perguntar com calma. Ou tentar.",
			"Conversei com {alvo} antes de decidir. Vamos pensar juntos. Obrigad{o|a} por me dar esse tempo.", "{alvo} soube por outra boca e ficou uma semana sem falar comigo. Eu ia contar.", false);

	/** Falas: quem confia, o jogador contando, o alvo reagindo, depois de guardado e depois de contado. {@code cuidar}: às vezes contar é cuidar. */
	final String nome, confidencia, conta, reacao, guardado, contado;
	final boolean cuidar;

	Segredo(String nome, String confidencia, String conta, String reacao, String guardado, String contado, boolean cuidar) {
		this.nome = nome;
		this.confidencia = confidencia;
		this.conta = conta;
		this.reacao = reacao;
		this.guardado = guardado;
		this.contado = contado;
		this.cuidar = cuidar;
	}

	static Segredo porIndice(int i) {
		return values()[Math.clamp(i, 0, values().length - 1)];
	}
}
