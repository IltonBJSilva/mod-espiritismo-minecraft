package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Agenda;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;

import java.util.List;

/**
 * O dia de cada morador registrado. Regra pura: (pessoa, relógio do Overworld) → o que faz e onde. Cada um tem a sua
 * folga (até ±1000 ticks), então a cidade muda de ritmo aos poucos: de manhã as equipes saem para o servico, à tarde há
 * estudo e convivência, ao entardecer prece e música, e à noite só ficam os do turno da noite e poucos passeantes.
 */
public final class Horario {
	private Horario() {
	}

	public enum Afazer {
		TRABALHO, ESTUDO, REFEICAO, CONVIVENCIA, MUSICA, PRECE, CAMINHO, ESPERA, DESCANSO
	}

	/** Zona especial: a casa da própria pessoa. */
	public static final String CASA = "casa";

	/** @param zona nome de {@code ColoniaApi.local} ou {@link #CASA} */
	public record Momento(Afazer afazer, String zona) {
	}

	private static final List<String> ESTUDO = List.of("escola", "biblioteca", "biblioteca_atrio", "auditorio", "esclarecimento");
	private static final List<String> MESA = List.of("praca", "jardins_de_cura", "auxilio", "residencias", "bosque");
	private static final List<String> PRECE = List.of("praca", "praca", "praca", "lago", "jardins_de_cura", "uniao_divina");
	private static final List<String> MUSICA = List.of("campo_da_musica", "campo_da_musica", "elevacao");
	private static List<String> estacoes;

	/** Estações do aeróbus do traçado atual. */
	public static List<String> estacoes() {
		if (estacoes == null)
			estacoes = List.copyOf(LayoutColonia.destinosAerobus().keySet());
		return estacoes;
	}

	/** Estação que a pessoa costuma usar. */
	private static Momento espera(Cidadao c, int canal) {
		List<String> e = estacoes();
		return e.isEmpty() ? new Momento(Afazer.CAMINHO, c.tarefa().zona()) : new Momento(Afazer.ESPERA, e.get(Aparencia.sorteio(c.semente, canal, e.size())));
	}

	private static String de(List<String> l, Cidadao c, int canal) {
		return l.get(Aparencia.sorteio(c.semente, canal, l.size()));
	}

	public static Momento em(Cidadao c, long relogio) {
		int t = (int) Math.floorMod(relogio - c.folga, 24000L), real = Agenda.horaDoDia(relogio);
		int dia = (int) Math.floorMod(relogio / 24000L, 7L); // a semana varia, mas os costumes se repetem
		int humor = Aparencia.sorteio(c.semente, 60 + dia, 100);
		String servico = c.tarefa().zona();
		if (c.grau == Grau.RECEM_CHEGADO) {
			// Quem se recupera fica por perto: cuidado, sol no jardim, caldo e repouso cedo.
			if (t >= 3000 && t < 5000 && humor < 55)
				return new Momento(Afazer.CONVIVENCIA, "jardins_de_cura");
			if (t >= 5000 && t < 5800)
				return new Momento(Afazer.REFEICAO, servico);
			if (real >= 12000 && real < 13200 && humor < 30)
				return new Momento(Afazer.PRECE, "jardins_de_cura");
			return new Momento(t < 12500 ? Afazer.TRABALHO : Afazer.DESCANSO, servico);
		}
		if (c.noturno) {
			if (t >= 13500 && t < 22500)
				return new Momento(t < 14000 ? Afazer.CAMINHO : Afazer.TRABALHO, servico);
			if (t < 7000 || t >= 22500)
				return new Momento(Afazer.DESCANSO, CASA);
			return new Momento(Afazer.CONVIVENCIA, humor < 60 ? c.gosto().zona() : "praca");
		}
		if (t < 700) // sai para o serviço: a pé, muitas vezes em equipe, ou pelo aeróbus
			return humor < 25 ? espera(c, 70) : new Momento(Afazer.CAMINHO, servico);
		// Agenda da cidade: um em cada três vai à atividade do momento (mesma regra dos demais moradores).
		String evento = Agenda.zonaPara(c.tarefa().tipo(), c.indice, relogio);
		if (evento != null) {
			Agenda.Evento e = Agenda.atual(relogio);
			return new Momento(switch (e.tipo()) {
				case PRECE -> Afazer.PRECE;
				case MUSICA -> Afazer.MUSICA;
				case ESTUDO, PALESTRA -> Afazer.ESTUDO;
				default -> Afazer.CONVIVENCIA;
			}, e.zona());
		}
		if (t < 4600)
			return new Momento(Afazer.TRABALHO, servico);
		if (t < 5500)
			return new Momento(Afazer.REFEICAO, de(MESA, c, 71));
		if (t < 8200)
			return new Momento(Afazer.TRABALHO, servico);
		if (t < 8800)
			return humor < 30 ? espera(c, 72) : new Momento(Afazer.CAMINHO, c.gosto().zona());
		if (t < 11200)
			return humor < (c.grau == Grau.APRENDIZ ? 65 : 35) ? new Momento(Afazer.ESTUDO, de(ESTUDO, c, 73)) : new Momento(Afazer.CONVIVENCIA, c.gosto().zona());
		if (real >= 12000 && real < 13200 && humor < 60)
			return new Momento(Afazer.PRECE, de(PRECE, c, 74));
		if (real >= 13600 && real < 15800 && humor >= 45)
			return new Momento(Afazer.MUSICA, de(MUSICA, c, 75));
		if (t < 15800)
			return humor % 9 == 0 ? espera(c, 76) : new Momento(Afazer.CONVIVENCIA, humor % 2 == 0 ? "praca" : c.gosto().zona());
		if (t < 17500 && humor < 25)
			return new Momento(Afazer.CAMINHO, "praca");
		return new Momento(Afazer.DESCANSO, CASA);
	}

	/** Movimento da cidade (parte do limite de corpos perto do jogador): cheio de dia, vivo no começo da noite, calmo de madrugada. */
	public static double ritmo(long relogio) {
		int t = Agenda.horaDoDia(relogio);
		if (t < 16000)
			return 1.0;
		if (t < 18000)
			return 0.7;
		return t < 22500 ? 0.4 : 0.65;
	}
}
