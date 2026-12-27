package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.bonus.Bonus;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

/**
 * O tempo de serviço do jogador em Nosso Lar. A ideia do bônus-hora é do livro (Nosso Lar, caps. 21 e 22): uma hora vale o mesmo
 * em qualquer cargo, e o que conta é o total servido, que só cresce. O saldo, os turnos e os pedidos ficam em {@link Bonus}.
 */
public final class Horas {
	/** De onde vêm as horas; a agenda da colônia já guarda a própria conta. */
	public enum Servico {
		AGENDA("Atividades da agenda", "Praça, Escola, Bosque, Ministérios", 0, 0), LEITO("Cuidado nos leitos de luz", "Câmaras de Retificação e Hospital", 2, 2), AGUA("Preparo das águas", "Reservatório, União Divina", 1, 1),
		APELO("Prece por quem pediu ajuda", "Receptores de imagens", 1, 1);

		public final String nome, onde;
		/** Horas de cada vez e quantas vezes por dia contam. */
		public final int vale, porDia;

		Servico(String nome, String onde, int vale, int porDia) {
			this.nome = nome;
			this.onde = onde;
			this.vale = vale;
			this.porDia = porDia;
		}
	}

	public static final int PARA_O_GLOBO = 1, PARA_VOLITAR = 3;

	private Horas() {
	}

	public static long dia(Player p) {
		return p.level() instanceof net.minecraft.server.level.ServerLevel l ? l.getServer().overworld().getOverworldClockTime() / 24000L + 1 : 0;
	}

	public static long de(Player p, Servico s) {
		return s == Servico.AGENDA ? DadosNarrativa.valor(p, "agenda_total", 0) : DadosNarrativa.valor(p, "lar_horas:" + s.name(), 0);
	}

	public static long total(Player p) {
		long n = Bonus.horasDeTarefas(p);
		for (Servico s : Servico.values())
			n += de(p, s);
		return n;
	}

	/** Quantas vezes este serviço já contou hoje. */
	public static int hoje(Player p, Servico s) {
		long v = DadosNarrativa.valor(p, "lar_hoje:" + s.name(), 0);
		return v / 100 == dia(p) ? (int) (v % 100) : 0;
	}

	/** Conta um serviço feito agora. Devolve as horas somadas (0 = hoje já contou o bastante, mas a ajuda valeu do mesmo jeito). */
	public static int servir(ServerPlayer p, Servico s) {
		int n = hoje(p, s);
		if (n >= s.porDia || !Bonus.rende(p))
			return 0;
		DadosNarrativa.definir(p, "lar_hoje:" + s.name(), dia(p) * 100 + n + 1);
		DadosNarrativa.somar(p, "lar_horas:" + s.name(), s.vale);
		Bonus.contar(p, s.nome, s.vale, s == Servico.LEITO ? 2 : 1); // cuidar nas Câmaras é serviço de sacrifício
		return s.vale;
	}
}
