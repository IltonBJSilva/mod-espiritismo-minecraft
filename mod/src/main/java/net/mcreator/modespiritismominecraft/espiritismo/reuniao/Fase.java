package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

/** As cinco partes da reunião, na ordem. Base: O Livro dos Médiuns, 2ª parte, cap. XXIX (ordem da sessão, it. 346). */
public enum Fase {
	ABERTURA("Prece", "Silêncio e prece de abertura"), ESTUDO("Estudo", "Leitura e estudo"), COMUNICACOES("Comunicações", "Comunicações"), EXAME("Exame", "Exame da mensagem"), ENCERRAMENTO("Gratidão", "Prece e encerramento");

	public final String curto, nome;

	Fase(String curto, String nome) {
		this.curto = curto;
		this.nome = nome;
	}
}
