package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.server.level.ServerLevel;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;

import org.jspecify.annotations.Nullable;

import java.time.LocalDate;

/** O ano do jogo tem {@value #ANO} dias e começa em 1º de abril. Cada festa cai no dia mais próximo da sua época. */
public final class Calendario {
	public static final int ANO = 60;

	/** Todas recebem o mesmo tratamento: decoração, música, comida, gente e um cartão curto. */
	public enum Festa {
		PASCOA("Páscoa", "Cristianismo", "março ou abril, muda a cada ano", 1, 0xE8B84A, "colomba", "cesta_ovos", "luzes_douradas", "pascoa",
				"Cristãos do mundo todo celebram a ressurreição de Jesus. As famílias se reúnem, repartem o pão e renovam a esperança."),
		LIVRO("Dia de O Livro dos Espíritos", "Espiritismo", "18 de abril", 3, 0x8A3A44, "bolo_de_fuba", "livro_estudo", "luzes_douradas", "livro",
				"Em 18 de abril de 1857 saiu, em Paris, O Livro dos Espíritos, de Allan Kardec. A data é lembrada com estudo e conversa fraterna."),
		VESAK("Vesak", "Budismo", "em geral, na lua cheia de maio", 7, 0xE08AA8, "arroz_de_leite", "lanterna_vesak", "bandeiras_vesak", "vesak",
				"Budistas lembram o nascimento, a iluminação e a morte de Buda. Acendem lanternas e praticam a calma e a generosidade."),
		JUNINA("Festa Junina", "Tradição popular e católica", "junho", 14, 0xE06A3A, "canjica", "fogueira", "bandeirinhas", "junina",
				"Santo Antônio, São João e São Pedro reúnem o bairro em volta da fogueira, com milho, forró, quadrilha e bandeirinhas."),
		ROSH("Rosh Hashaná", "Judaísmo", "setembro ou outubro, muda a cada ano", 27, 0x6FA8D8, "maca_com_mel", "shofar", "luzes_douradas", "rosh",
				"É o Ano-Novo judaico, tempo de rever os próprios atos. Ouve-se o shofar e come-se maçã com mel, desejando um ano bom e doce."),
		DIWALI("Diwali", "Hinduísmo, jainismo e siquismo", "outubro ou novembro, muda a cada ano", 36, 0xE8922E, "laddu", "rangoli", "luzes_douradas", "diwali",
				"A festa das luzes celebra a vitória da luz sobre a escuridão. Acendem-se lamparinas, desenham-se rangolis e repartem-se doces."),
		NATAL("Natal Solidário", "Cristianismo", "25 de dezembro", 44, 0x4C9A5A, "rabanada", "arvore_natal", "luzes", "natal",
				"Cristãos celebram o nascimento de Jesus. O bairro junta alimentos, roupas e brinquedos para repartir, e ninguém ceia só."),
		IEMANJA("Festa de Iemanjá", "Candomblé e Umbanda", "2 de fevereiro, em Salvador", 51, 0x5AB4DC, "manjar", "barquinho", "fitas_brancas", "iemanja",
				"Povos de terreiro homenageiam Iemanjá, orixá ligada às águas do mar. Há cantos, tambores, flores e pedidos de proteção."),
		EID("Eid al-Fitr", "Islamismo", "fim do Ramadã, muda a cada ano", 58, 0xD8B054, "maamoul", "lanterna_eid", "luzes_douradas", "eid",
				"Muçulmanos celebram o fim do jejum do Ramadã com oração, visitas, mesa farta e uma doação, para que ninguém fique sem festa."),
		/** Fora do calendário: alguém do bairro faz anos. */
		ANIVERSARIO("Aniversário no bairro", "Vizinhança", "hoje", -1, 0xEE8AB0, "bolo_de_aniversario", "baloes", "bandeirinhas", "aniversario", "Tem gente do bairro fazendo anos hoje. A vizinhança trouxe bolo, balões e cantoria.");

		public final String nome, tradicao, quando, comida, peca, varal, musica, texto;
		public final int dia, cor;

		Festa(String nome, String tradicao, String quando, int dia, int cor, String comida, String peca, String varal, String musica, String texto) {
			this.nome = nome;
			this.tradicao = tradicao;
			this.quando = quando;
			this.dia = dia;
			this.cor = cor;
			this.comida = comida;
			this.peca = peca;
			this.varal = varal;
			this.musica = musica;
			this.texto = texto;
		}
	}

	private static final String[] MESES = {"janeiro", "fevereiro", "março", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"},
			SEMANA = {"segunda-feira", "terça-feira", "quarta-feira", "quinta-feira", "sexta-feira", "sábado", "domingo"};

	private Calendario() {
	}

	public static int doAno(int dia) {
		return Math.floorMod(dia, ANO);
	}

	@Nullable
	public static Festa festa(int dia) {
		for (Festa f : Festa.values())
			if (f.dia == doAno(dia))
				return f;
		return Math.floorMod(dia, 7) == 3 ? Festa.ANIVERSARIO : null;
	}

	@Nullable
	public static Festa festa(ServerLevel l) {
		return festa(Cidades.dia(l));
	}

	/** Dias até a próxima vez (0 = hoje). */
	public static int faltam(Festa f, int dia) {
		return Math.floorMod(f.dia - doAno(dia), ANO);
	}

	public static boolean fimDeSemana(int dia) {
		return Math.floorMod(dia, 7) >= 5;
	}

	/** Por exemplo, "sábado, 24 de junho". */
	public static String data(int dia) {
		LocalDate d = LocalDate.of(2025, 4, 1).plusDays(Math.round(doAno(dia) * 365.0 / ANO));
		return SEMANA[Math.floorMod(dia, 7)] + ", " + d.getDayOfMonth() + " de " + MESES[d.getMonthValue() - 1];
	}
}
