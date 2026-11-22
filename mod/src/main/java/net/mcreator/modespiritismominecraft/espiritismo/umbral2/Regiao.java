package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

/**
 * Regiões do Umbral 2.0 (docs_v3/UMBRAL_2_0_MAPA_E_REGIOES.md §2 e §5) com os parâmetros de risco por região
 * (PROMPT §26.5). A ORDEM é sincronizada com o cliente: só acrescente valores NO FIM.
 * <p>
 * {@code implementada=false}: região planejada no mapa conceitual, ainda não colocada no mundo (o piloto valida
 * primeiro o Vale, §27). O Umbral fora das regiões implementadas conta como {@link #CHARCOS} (faixa 1 genérica).
 */
public enum Regiao {
	// nome visível, fonte/classificação, visib., navegação, perturb./min, máx. entidades, dist. auxílio, risco, frio/min, mult. sede, mult. fome, implementada
	CAMPOS("Campos de Chegada", "[D←B] Nosso Lar, caps. 1–3 (nome criado pelo jogo)", 40, "fácil", 0.5, 6, 150, 1, 0.0, 1.0, 1.0, true),
	CHARCOS("Charcos da Indecisão", "[D←B] imagem do cap. 12 de Nosso Lar (nome criado pelo jogo)", 28, "média", 1.0, 10, 200, 2, 0.0, 1.5, 1.0, true),
	RUINAS("Ruínas do Costume", "[D] criação do jogo (tema §26.3 C)", 24, "circular", 1.5, 8, 250, 2, 0.0, 1.0, 1.0, false),
	BOSQUE("Bosque dos Ecos", "[D] criação do jogo; ambientação de Nosso Lar caps. 1–2", 10, "difícil", 1.5, 6, 250, 3, 0.8, 1.0, 1.0, false),
	ENCRUZILHADA("Encruzilhada dos Rumores", "[D] criação do jogo (tema §26.3 D)", 20, "enganosa", 2.5, 12, 250, 3, 0.0, 1.0, 1.0, false),
	DESFILADEIRO("Desfiladeiro de Cinza", "[D←B] Memórias de um Suicida, 1ª parte, cap. I (gargantas e paredões)", 16, "linear", 1.5, 4, 150, 3, 1.2, 1.0, 1.0, true),
	VALE("Vale dos Suicidas", "[D←B] inspirado em Memórias de um Suicida (Yvonne A. Pereira), 1ª parte, caps. I–II", 12, "labirinto", 2.0, 14, 200, 4, 1.5, 1.3, 1.2, true),
	COLONIA("Colônia de Recuperação", "[B] inspirada em Memórias de um Suicida, 1ª parte, cap. III (Hospital Maria de Nazaré)", 60, "fácil", -3.0, 20, 0, 0, 0.0, 0.0, 0.0, true),
	MIRANTE("Mirante da Legião", "[D←B] posto de observação na borda do Vale (criação inspirada em Memórias I–II)", 40, "fácil", -1.0, 6, 0, 0, 0.0, 0.0, 0.0, true);

	public final String nome;
	public final String fonte;
	public final int visibilidade;
	public final String navegacao;
	/** Perturbação ambiental por minuto (negativa = recupera). */
	public final double perturbacaoMin;
	public final int maxEntidades;
	/** Distância máxima esperada até um auxílio (posto/mirante); 0 = é o próprio auxílio. */
	public final int distAuxilioMax;
	/** Risco narrativo 0–4. */
	public final int risco;
	/** Frio ambiental por minuto (pontos inteiros). */
	public final double frioMin;
	public final double multSede;
	public final double multFome;
	public final boolean implementada;

	Regiao(String nome, String fonte, int visibilidade, String navegacao, double perturbacaoMin, int maxEntidades, int distAuxilioMax, int risco, double frioMin, double multSede,
			double multFome, boolean implementada) {
		this.nome = nome;
		this.fonte = fonte;
		this.visibilidade = visibilidade;
		this.navegacao = navegacao;
		this.perturbacaoMin = perturbacaoMin;
		this.maxEntidades = maxEntidades;
		this.distAuxilioMax = distAuxilioMax;
		this.risco = risco;
		this.frioMin = frioMin;
		this.multSede = multSede;
		this.multFome = multFome;
		this.implementada = implementada;
	}

	/** Região de amparo: as necessidades não sobem e se recuperam devagar. */
	public boolean amparo() {
		return this == COLONIA || this == MIRANTE;
	}

	/** Regiões do piloto que exigem o aviso de conteúdo sensível e respeitam {@code vale_habilitado}/ocultar. */
	public boolean sensivel() {
		return this == VALE || this == DESFILADEIRO;
	}

	public static Regiao porIndice(int i) {
		Regiao[] v = values();
		return i >= 0 && i < v.length ? v[i] : null;
	}
}
