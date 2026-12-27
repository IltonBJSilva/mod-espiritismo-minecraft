package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Trilhas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import java.util.ArrayList;
import java.util.List;

/**
 * Dias de reunião, histórico do jogador e o que cada função pede antes. O estudo vem antes da prática (O Livro dos Médiuns, it. 35 e cap. XXIX) e a
 * faculdade não se cria: sem mediunidade ostensiva, as outras três funções continuam abertas.
 */
public final class Preparo {
	/** 19h e 21h30 no relógio do mundo (0 = 6h). */
	public static final int INICIO = 13000, FIM = 15500;
	private static final String TOTAL = "reuniao_total", DIA = "reuniao_dia", FEZ = "reuniao_f_", CASO = "reuniao_caso_", VISTA = "reuniao_msg_", ESTUDO = "reuniao_estudo";
	/** O que ficou de cada comunicante. */
	public static final int NUNCA = 0, VOLTA = 1, ENCAMINHADO = 2;

	/** @param modulo módulo da Biblioteca que resolve a falta, ou "" */
	public record Requisito(String texto, boolean feito, String modulo) {
	}

	private Preparo() {
	}

	// ---------------------------------------------------------------- Agenda

	/** Terças e quintas. */
	public static boolean diaCerto(int dia) {
		int d = Math.floorMod(dia, 7);
		return d == 1 || d == 3;
	}

	public static boolean naHora(long relogio) {
		int h = (int) Math.floorMod(relogio, 24000L);
		return diaCerto((int) Math.floorDiv(relogio, 24000L)) && h >= INICIO && h < FIM;
	}

	public static boolean naHora(ServerLevel l) {
		return naHora(l.getOverworldClockTime());
	}

	/** "hoje, às 19h", "amanhã, às 19h", "na quinta-feira, às 19h". */
	public static String proxima(long relogio) {
		int dia = (int) Math.floorDiv(relogio, 24000L), h = (int) Math.floorMod(relogio, 24000L);
		if (naHora(relogio))
			return "agora";
		for (int i = h < INICIO ? 0 : 1;; i++)
			if (diaCerto(dia + i))
				return (i == 0 ? "hoje" : i == 1 ? "amanhã" : Math.floorMod(dia + i, 7) == 1 ? "na terça-feira" : "na quinta-feira") + ", às 19h";
	}

	/** Uma reunião por dia: a prática tem medida (O Livro dos Médiuns, it. 217). */
	public static boolean jaFoiHoje(Player p, ServerLevel l) {
		return DadosNarrativa.valor(p, DIA, -1) == Cidades.dia(l);
	}

	// ---------------------------------------------------------------- Histórico

	public static int total(Player p) {
		return (int) DadosNarrativa.valor(p, TOTAL, 0);
	}

	public static int vezes(Player p, Funcao f) {
		return (int) DadosNarrativa.valor(p, FEZ + f.name(), 0);
	}

	public static int caso(Player p, String id) {
		return (int) DadosNarrativa.valor(p, CASO + id, NUNCA);
	}

	public static void caso(Player p, String id, int estado) {
		DadosNarrativa.definir(p, CASO + id, estado);
	}

	public static int quantos(Player p, int estado) {
		return (int) Comunicante.TODOS.keySet().stream().filter(id -> caso(p, id) == estado).count();
	}

	static long vista(Player p, String mensagem) {
		return DadosNarrativa.valor(p, VISTA + mensagem, 0);
	}

	static void ver(Player p, String mensagem) {
		DadosNarrativa.somar(p, VISTA + mensagem, 1);
	}

	/** Próxima leitura: passa por todas antes de repetir. */
	static Estudo estudo(Player p) {
		return Estudo.TODOS.get((int) Math.floorMod(DadosNarrativa.somar(p, ESTUDO, 1) - 1, (long) Estudo.TODOS.size()));
	}

	static void concluir(Player p, ServerLevel l, Funcao f) {
		DadosNarrativa.somar(p, TOTAL, 1);
		DadosNarrativa.somar(p, FEZ + f.name(), 1);
		DadosNarrativa.definir(p, DIA, Cidades.dia(l));
	}

	/** Para a Ferramenta do Desenvolvedor: tudo pronto para qualquer função, ou como quem nunca foi. */
	static void definir(Player p, boolean pronto) {
		DadosNarrativa.definir(p, TOTAL, pronto ? Math.max(10, total(p)) : 0);
		DadosNarrativa.definir(p, DIA, -1);
		for (Funcao f : Funcao.values()) {
			DadosNarrativa.definir(p, FEZ + f.name(), pronto ? Math.max(3, vezes(p, f)) : 0);
			if (pronto)
				f.estudos.forEach(m -> BibliotecaApi.concluirModulo(p, m));
		}
		if (pronto) {
			if (Mediunidade.faculdades(p).isEmpty())
				Mediunidade.conceder(p, Faculdade.SENSIBILIDADE);
		} else {
			Comunicante.TODOS.keySet().forEach(id -> caso(p, id, NUNCA));
			Mensagem.TODAS.keySet().forEach(id -> DadosNarrativa.definir(p, VISTA + id, 0));
		}
	}

	// ---------------------------------------------------------------- Funções

	public static List<Requisito> requisitos(Player p, Funcao f) {
		List<Requisito> l = new ArrayList<>();
		if (f.reunioes > 0) {
			int n = Math.min(total(p), f.reunioes);
			l.add(new Requisito(f.reunioes == 1 ? "Acompanhar uma reunião" : "Acompanhar " + f.reunioes + " reuniões (" + n + ")", n >= f.reunioes, ""));
		}
		if (f == Funcao.DIRECAO)
			l.add(new Requisito("Ter feito o esclarecimento", vezes(p, Funcao.ESCLARECIMENTO) > 0, ""));
		for (String m : f.estudos)
			l.add(new Requisito("Estudar: " + Trilhas.MODULOS.get(m).titulo(), BibliotecaApi.progresso(p).concluiu(m), m));
		if (f == Funcao.MEDIUM) {
			l.add(new Requisito("Ter mediunidade ostensiva", !Mediunidade.faculdades(p).isEmpty(), ""));
			l.add(new Requisito("Estar em equilíbrio", equilibrio(p), ""));
		}
		return l;
	}

	/** Quem está abalado recebe cuidado primeiro (O Livro dos Médiuns, it. 221 e 329). */
	static boolean equilibrio(Player p) {
		return Moralidade.get(p) > Moralidade.BAIXA && Estados.podeSocorrer(p);
	}

	public static boolean pode(Player p, Funcao f) {
		return requisitos(p, f).stream().allMatch(Requisito::feito);
	}
}
