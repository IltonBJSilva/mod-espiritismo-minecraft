package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas;

/**
 * As regras do bônus-hora, conforme <i>Nosso Lar</i>, caps. 13, 20 a 22 e 47 (anotações em docs/FONTES_PLANO_ESPIRITUAL.md):
 * <ul>
 * <li>uma hora de serviço vale um bônus em qualquer cargo; o serviço de sacrifício vale o dobro ou o triplo (cap. 22; aqui, o dobro);</li>
 * <li>o turno é de 8 horas, com até 4 extras; o descanso também é lei;</li>
 * <li>é ficha de serviço, não dinheiro: não se troca por vintém nem esmeralda, não passa de uma pessoa a outra, e alimento, abrigo, roupa,
 * prece, passe e socorro são de todos;</li>
 * <li>o tempo servido nunca diminui e vale mais do que o saldo; pedir por alguém depende dele, e não gasta nada;</li>
 * <li>quem volta à Terra deixa o saldo para a colônia; o tempo servido e o lar ficam.</li>
 * </ul>
 * Um turno do jogo resume duas horas em poucos minutos, e os valores dos pedidos foram reduzidos: isso é do jogo.
 */
public final class Bonus {
	/** Horas de um turno antes do descanso, e o máximo do dia com as extras. */
	public static final int TURNO = 8, LIMITE = 12;
	/** Tempo de serviço para cada pedido por outra pessoa. */
	public static final int POR_INTERCESSAO = 8;

	private Bonus() {
	}

	public static int dia(Player p) {
		return (int) Horas.dia(p);
	}

	/** As contas do dia valem só para o dia: a noite também descansa. */
	private static DadosBonus hojeEm(Player p) {
		DadosBonus d = DadosBonus.de(p);
		if (d.n("dia") != dia(p)) {
			d.por("dia", dia(p));
			d.por("hoje", 0);
			d.por("sem_parar", 0);
			d.salvar(p);
		}
		return d;
	}

	/** Horas registradas hoje. */
	public static int hoje(Player p) {
		return hojeEm(p).n("hoje");
	}

	public static boolean cansado(Player p) {
		return hojeEm(p).n("sem_parar") >= TURNO;
	}

	public static boolean cheio(Player p) {
		return hoje(p) >= LIMITE;
	}

	/** O serviço feito agora ainda entra na ficha? */
	public static boolean rende(Player p) {
		return !cansado(p) && !cheio(p);
	}

	/** Horas servidas nas tarefas dos Ministérios (as dos aparelhos e da agenda são contadas em {@link Horas}). */
	public static int horasDeTarefas(Player p) {
		return DadosBonus.de(p).soma("h:");
	}

	/** Tudo o que se serviu até hoje; nunca diminui. */
	public static int total(Player p) {
		return (int) Horas.total(p);
	}

	public static int saldo(Player p) {
		DadosBonus d = DadosBonus.de(p);
		return Math.max(0, total(p) + d.n("extra") - d.n("usado"));
	}

	/** Conta horas de um serviço que tem registro próprio em {@link Horas}. */
	public static void contar(Player p, String nome, int horas, int peso) {
		DadosBonus d = hojeEm(p);
		d.somar("hoje", horas);
		d.somar("sem_parar", horas);
		d.somar("extra", horas * (peso - 1));
		d.anotar(dia(p), nome, horas, horas * peso);
		d.salvar(p);
	}

	/** Fecha um turno. Devolve os bônus que entraram (0: já se serviu o bastante, e a ajuda vale do mesmo jeito). */
	public static int registrar(Player p, Tarefa t) {
		DadosBonus d = hojeEm(p);
		d.somar("v:" + t.name(), 1);
		int horas = rende(p) ? Math.min(t.horas, LIMITE - d.n("hoje")) : 0;
		if (horas > 0) {
			d.somar("h:" + t.name(), horas);
			d.somar("extra", horas * (t.peso - 1));
			d.somar("hoje", horas);
			d.somar("sem_parar", horas);
		}
		d.anotar(dia(p), t.nome, horas, horas * t.peso);
		d.salvar(p);
		return horas * t.peso;
	}

	/** Descansar abre as horas extras do dia. Devolve true se havia cansaço. */
	public static boolean descansar(Player p) {
		DadosBonus d = hojeEm(p);
		boolean havia = d.n("sem_parar") >= TURNO;
		if (d.n("sem_parar") > 0) {
			d.por("sem_parar", 0);
			d.salvar(p);
		}
		return havia;
	}

	/** Usa bônus num pedido. Devolve false (e nada muda) se o saldo não chega. */
	static boolean usar(Player p, String paraQue, int quanto) {
		if (quanto < 0 || saldo(p) < quanto)
			return false;
		DadosBonus d = DadosBonus.de(p);
		d.somar("usado", quanto);
		d.anotar(dia(p), paraQue, 0, -quanto);
		d.salvar(p);
		return true;
	}

	/** Quantos pedidos por outras pessoas o tempo de serviço ainda permite. */
	public static int intercessoes(Player p) {
		return Math.max(0, total(p) / POR_INTERCESSAO - DadosBonus.de(p).n("intercedeu"));
	}

	/** Gancho de {@code Estados.AO_MUDAR}: quem parte para uma nova existência deixa o saldo para a colônia. */
	static void mudouDeEstado(Player p, EstadoEspiritual antes) {
		if (p instanceof ServerPlayer sp && net.mcreator.modespiritismominecraft.espiritismo.estado.Estados.get(p) == EstadoEspiritual.REENCARNANDO)
			devolver(sp);
	}

	/** Devolve quantos bônus ficaram para a colônia. */
	static int devolver(ServerPlayer p) {
		int s = saldo(p);
		if (s > 0)
			usar(p, "Nova existência: o saldo ficou para a colônia", s);
		return s;
	}

	// ================================================================ Ferramenta do Desenvolvedor e testes

	static void saldoPara(Player p, int quanto) {
		DadosBonus d = DadosBonus.de(p);
		d.somar("extra", quanto - (total(p) + d.n("extra") - d.n("usado")));
		d.salvar(p);
	}

	static void horasDeHoje(Player p, int hoje, int semParar) {
		DadosBonus d = hojeEm(p);
		d.por("hoje", hoje);
		d.por("sem_parar", semParar);
		d.salvar(p);
	}

	public static void novoDia(Player p) {
		horasDeHoje(p, 0, 0);
	}
}
