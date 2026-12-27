package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.npc.Prece;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * Os pensamentos de quem está encarnado: frases curtas, em primeira pessoa, na barra acima dos itens.
 * <p>
 * Os Espíritos influem nos pensamentos muito mais do que se imagina (LE, q. 459), mas a pessoa não sabe: a ideia parece
 * dela, e a escolha é sempre dela (q. 461 e 466). Por isso a influência NÃO escreve nada. Ela só inclina o rumo do próximo
 * pensamento, que viria de qualquer jeito, na mesma hora, do mesmo jeito e com as mesmas frases que aparecem sem Espírito
 * nenhum por perto. Nem o ritmo nem o texto permitem distinguir um caso do outro.
 * <p>
 * A consequência é real: quem segue um bom impulso (ou contraria um mau) fica com mais energia e mente mais leve; quem segue
 * um mau se cansa e se perturba. O que se faz também vira hábito e muda os pensamentos que vêm depois.
 */
public final class Pensamentos {
	/** Rumo de um pensamento. A ordem é salva: só acrescente no fim. */
	public enum Rumo {
		COMUM, BOM, MAU, BOBO
	}

	public static final int ESPERA_MIN = 4800, ESPERA_MAX = 9600;
	/** Por quanto tempo o que se faz ainda responde ao último impulso. */
	public static final int IMPULSO = 2400;
	/** Por quanto tempo uma influência inclina o próximo pensamento. */
	public static final int INCLINACAO = 12000;
	private static final int HABITO_MAX = 6;
	private static final String PROXIMO = "pens_proximo", INCLINA = "pens_inclina", INCLINA_ATE = "pens_inclina_ate", ULTIMO = "pens_ultimo", ULTIMO_ATE = "pens_ultimo_ate", HABITO = "pens_habito";

	static final List<String> BONS = List.of("Eu podia levar alguma coisa para quem está com fome.", "Faz tempo que não pergunto a alguém como vai de verdade.", "Vou com calma. Pressa nunca me ajudou.",
			"Eu devia pedir desculpas por aquilo.", "Que tal parar um minuto e fazer uma prece?", "Dá para ajudar sem ninguém ficar sabendo.", "Hoje eu podia estudar um pouco.", "Se eu errei, ainda dá para consertar.",
			"Será que alguém por aqui precisa de uma mão?");
	static final List<String> MAUS = List.of("Cada um que cuide da própria vida.", "Eles não merecem a minha ajuda.", "Queria ver a cara dessa gente se eu desse o troco.", "Eu nunca vou mudar mesmo.",
			"Para que tanto esforço? Ninguém repara.", "Tenho razão de estar com raiva.", "Uma mentirinha não faz mal a ninguém.", "Ninguém se importa comigo.");
	static final List<String> BOBOS = List.of("Aposto que tem diamante bem aqui embaixo.", "Se eu pular três vezes, será que a chuva para?", "Esse povo deve falar de mim pelas costas.", "Hoje é meu dia de sorte, eu sei.",
			"Eu nasci para ser gente importante.", "Aquela pedra parece uma galinha.");
	private static final List<String> SEGUIU_BEM = List.of("Que bom que fiz isso.", "Fazer isso me deixou mais leve.", "Não custou nada, e valeu o dia.");
	private static final List<String> SEGUIU_MAL = List.of("Por que eu fiz isso? Nem precisava.", "Achei que ia me sentir melhor. Não me senti.", "Isso só me cansou.");
	private static final List<String> RESISTIU = List.of("Ainda bem que pensei duas vezes.", "Eu quase fui na direção errada.");

	static {
		Prece.AO_ORAR.add(p -> agiu(p, 1));
	}

	private Pensamentos() {
	}

	// ================================================================ Influência

	/**
	 * Um Espírito tenta influenciar a pessoa. Não mostra nada, não apressa nada e não obriga a nada: por algum tempo, o
	 * próximo pensamento tende a este rumo.
	 */
	public static void influenciar(Player p, Rumo rumo) {
		if (p.level().isClientSide() || rumo == Rumo.COMUM)
			return;
		Map<String, Long> m = p.getData(Moralidade.RECARGAS);
		m.put(INCLINA, (long) rumo.ordinal());
		m.put(INCLINA_ATE, p.level().getGameTime() + INCLINACAO);
	}

	static Rumo inclinacao(Player p) {
		Map<String, Long> m = p.getData(Moralidade.RECARGAS);
		return p.level().getGameTime() < m.getOrDefault(INCLINA_ATE, 0L) ? Rumo.values()[(int) (long) m.get(INCLINA)] : Rumo.COMUM;
	}

	/** Regra pura: o rumo do próximo pensamento. {@code sorte} e {@code outra} de 0 a 99; {@code habito} de −6 a 6. */
	static Rumo rumo(Rumo inclinacao, int moral, int habito, int sorte, int outra) {
		if (inclinacao != Rumo.COMUM && outra < 65 + (inclinacao == Rumo.MAU ? -habito : habito) * 4)
			return inclinacao;
		int bom = Math.clamp(14 + moral / 10 + habito * 2, 4, 40), mau = Math.clamp(16 - moral / 8 - habito * 2, 3, 30);
		return sorte < bom ? Rumo.BOM : sorte < bom + mau ? Rumo.MAU : sorte < bom + mau + 9 ? Rumo.BOBO : Rumo.COMUM;
	}

	// ================================================================ Pensar

	/** A cada segundo. O horário não depende de Espírito nenhum. */
	static void passar(ServerPlayer p) {
		if (!Estados.encarnado(p) || !p.isAlive() || p.isSleeping())
			return;
		Map<String, Long> m = p.getData(Moralidade.RECARGAS);
		long agora = p.level().getGameTime();
		Long quando = m.get(PROXIMO);
		if (quando == null || quando > agora + ESPERA_MAX)
			m.put(PROXIMO, agora + p.getRandom().nextInt(ESPERA_MIN, ESPERA_MAX));
		else if (agora >= quando) {
			m.put(PROXIMO, agora + p.getRandom().nextInt(ESPERA_MIN, ESPERA_MAX));
			pensar(p);
		}
	}

	/** Um pensamento agora. Devolve a frase. */
	public static String pensar(Player p) {
		RandomSource r = p.getRandom();
		Map<String, Long> m = p.getData(Moralidade.RECARGAS);
		Rumo rumo = rumo(inclinacao(p), Moralidade.get(p), habito(p), r.nextInt(100), r.nextInt(100));
		m.remove(INCLINA_ATE);
		m.put(ULTIMO, (long) rumo.ordinal());
		m.put(ULTIMO_ATE, p.level().getGameTime() + IMPULSO);
		List<String> l = switch (rumo) {
			case BOM -> BONS;
			case MAU -> MAUS;
			case BOBO -> BOBOS;
			case COMUM -> comuns(p);
		};
		String s = l.get(r.nextInt(l.size()));
		mostrar(p, s);
		return s;
	}

	/** O que a pessoa pensaria pelo que está vivendo. */
	private static List<String> comuns(Player p) {
		List<String> l = new ArrayList<>(List.of("O que era mesmo que eu ia fazer?", "Preciso arrumar esta mochila.", "Aquela música não me sai da cabeça.", "Eu devia ter anotado isso."));
		Level n = p.level();
		if (p.getFoodData().getFoodLevel() < 12)
			l.addAll(List.of("Que fome. Um pão agora caía bem.", "Se eu não comer logo, não rendo mais nada."));
		if (p.getHealth() < p.getMaxHealth() * 0.6F)
			l.addAll(List.of("Preciso cuidar deste machucado.", "Melhor eu descansar um pouco."));
		if (n.isRaining())
			l.addAll(List.of("Gosto do barulho da chuva.", "Eu devia ter trazido um guarda-chuva."));
		if (n instanceof ServerLevel s && s.isDarkOutside())
			l.addAll(List.of("Já está tarde. Cadê a minha cama?", "Que noite quieta."));
		else
			l.addAll(List.of("Bonito este céu.", "O dia ainda rende."));
		if (Moralidade.energia(p) < 25)
			l.addAll(List.of("Que cansaço. Nada rende hoje.", "Preciso parar um pouco e respirar."));
		return l;
	}

	/** O único jeito de um pensamento aparecer: igual para todos os rumos e todas as origens. */
	public static void mostrar(Player p, String frase) {
		p.sendOverlayMessage(Component.literal(frase).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
	}

	// ================================================================ Consequência

	/** De −6 (cede fácil ao pior) a 6 (o bem já é costume). */
	public static int habito(Player p) {
		return (int) (long) p.getData(Moralidade.RECARGAS).getOrDefault(HABITO, 0L);
	}

	/** A pessoa fez algo bom ({@code sentido} > 0) ou ruim. Se havia um impulso no ar, isso responde a ele, uma vez só. */
	public static void agiu(Player p, int sentido) {
		if (sentido == 0 || p.level().isClientSide() || !Estados.encarnado(p))
			return;
		Map<String, Long> m = p.getData(Moralidade.RECARGAS);
		if (p.level().getGameTime() >= m.getOrDefault(ULTIMO_ATE, 0L))
			return;
		Rumo ultimo = Rumo.values()[(int) (long) m.getOrDefault(ULTIMO, 0L)];
		if (ultimo != Rumo.BOM && ultimo != Rumo.MAU)
			return;
		m.remove(ULTIMO_ATE);
		boolean bem = sentido > 0;
		m.put(HABITO, (long) Math.clamp(habito(p) + (bem ? 1 : -1), -HABITO_MAX, HABITO_MAX));
		Moralidade.alterarEnergia(p, bem ? 8 : -10);
		if (bem)
			Perturbacao.aliviar(p, 4);
		else
			Perturbacao.agravar(p, 4, 20);
		List<String> l = bem ? ultimo == Rumo.BOM ? SEGUIU_BEM : RESISTIU : SEGUIU_MAL;
		String s = l.get(p.getRandom().nextInt(l.size()));
		// Depois do aviso do que foi feito, para um não apagar o outro.
		if (p instanceof ServerPlayer sp)
			net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod.queueServerWork(70, () -> {
				if (sp.isAlive() && !sp.hasDisconnected())
					mostrar(sp, s);
			});
	}
}
