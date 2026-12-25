package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.Ensinamentos;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Trilhas;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.TipoNpc;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Zonas;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Agenda comunitária de Nosso Lar (PROMPT V3 §19.5): atividades em horários do dia (relógio do Overworld), nos pontos
 * da colônia ({@code ColoniaApi.local}, via {@link Zonas#posicao}). O jogador é avisado no chat quando uma atividade
 * começa; quem fica por perto acompanha as falas e, ao fim, a PARTICIPAÇÃO é registrada (Diário, conquistas e, nos
 * estudos, o módulo da trilha estudado — conhecimento, não moralidade).
 * <p>
 * Textos originais do jogo. A prece coletiva do entardecer e a música são inspiradas em passagens do livro Nosso Lar
 * (caps. 3 e 45), sem transcrever nada.
 */
public final class Agenda {
	private Agenda() {
	}

	public enum Tipo {
		ACOLHIMENTO("Acolhimento"), ESTUDO("Estudo"), TRABALHO("Trabalho"), PALESTRA("Palestra"), PRECE("Prece"), MUSICA("Música");

		public final String rotulo;

		Tipo(String rotulo) {
			this.rotulo = rotulo;
		}
	}

	/**
	 * @param inicio,fim ticks do dia (0 = 6h; 24000 por dia)
	 * @param falas      o que se ouve durante a atividade (estudos e palestras trocam de tema a cada dia: ver {@link #falas})
	 */
	public record Evento(String id, String titulo, Tipo tipo, String zona, int inicio, int fim, String anuncio, List<String> falas) {
	}

	public static final List<Evento> EVENTOS = List.of(
			new Evento("recepcao", "Recepção dos recém-chegados", Tipo.ACOLHIMENTO, "chegada", 500, 2500,
					"Os orientadores recebem quem chegou durante a noite. Quem quiser pode acompanhar.",
					List.of("Dona Benedita explica: primeiro o acolhimento, depois as explicações. Ninguém é interrogado na chegada.",
							"Cada recém-chegado recebe um nome de quem procurar e um lugar para descansar. Nada é cobrado.",
							"Um senhor pergunta se pode avisar a família. Respondem com franqueza: cada caso tem o seu tempo, e o afeto não se perde.",
							"A recepção termina sem discursos. Quem chegou vai descansar.")),
			new Evento("estudo", "Estudo em grupo na Escola", Tipo.ESTUDO, "escola", 3000, 5000, "Hoje há estudo em grupo na Escola. O tema muda a cada dia.", List.of()),
			new Evento("jardins", "Mutirão nos jardins do Bosque", Tipo.TRABALHO, "bosque", 5500, 7500,
					"Os jardineiros pedem mãos para regar e replantar no Bosque.",
					List.of("Bento distribui as tarefas: uns regam, outros afofam a terra. Ninguém arranca nada.",
							"Entre um canteiro e outro, alguém comenta que o trabalho é lei da natureza, e por isso mesmo uma necessidade (LE, q. 674).",
							"Uma muda que parecia perdida ganhou folha nova. Inês diz que planta também ensina a esperar.",
							"Mutirão encerrado. As ferramentas voltam limpas para o lugar.")),
			new Evento("refeicao", "Distribuição de refeições no Auxílio", Tipo.TRABALHO, "auxilio", 8000, 9500,
					"No Ministério do Auxílio serve-se o caldo dos que estão em recuperação. Há lugar para quem quiser ajudar a servir.",
					List.of("O caldo é servido primeiro a quem não consegue se levantar.",
							"Quem serve aprende a não ter pressa: há quem demore a aceitar a tigela, e ninguém insiste.",
							"Um enfermeiro lembra que a alimentação da colônia foi reorganizada com muita paciência (inspirado em Nosso Lar, cap. 9).",
							"As tigelas voltam vazias. Alguns agradecem; outros só conseguem acenar. As duas coisas valem.")),
			new Evento("palestra", "Palestra no Ministério do Esclarecimento", Tipo.PALESTRA, "esclarecimento", 10000, 11800,
					"Vai começar uma palestra no Ministério do Esclarecimento.", List.of()),
			new Evento("prece_crepusculo", "Prece do crepúsculo na Praça", Tipo.PRECE, "praca", 12000, 13200,
					"Ao entardecer, a colônia se reúne em prece. Quem quiser, vá até a Praça.",
					List.of("O movimento das ruas diminui. As conversas baixam de tom sem que ninguém peça.",
							"Não há fórmula nem gesto obrigatório: cada um ora com as próprias palavras, ou em silêncio.",
							"Por alguns instantes a cidade inteira pensa junto nos que sofrem, aqui e na Terra (inspirado em Nosso Lar, cap. 3).",
							"A prece termina como começou: sem aviso. As pessoas se cumprimentam e seguem.")),
			new Evento("musica", "Música no Ministério da Elevação", Tipo.MUSICA, "elevacao", 13800, 15800,
					"Há música esta noite no Ministério da Elevação. Quem tiver um instrumento pode levar.",
					List.of("Noêmia rege um coro pequeno. As primeiras notas saem tímidas.",
							"Ninguém aplaude entre as canções: o costume aqui é ouvir até o fim e ficar um momento em silêncio.",
							"Uma moradora comenta que a boa música também educa os sentimentos (inspirado em Nosso Lar, cap. 45).",
							"O coro encerra com uma canção de ninar. Alguns recém-chegados dormem ali mesmo, tranquilos.")));

	private static final Map<String, Evento> POR_ID = new HashMap<>();

	static {
		for (Evento e : EVENTOS)
			POR_ID.put(e.id(), e);
	}

	public static final int RAIO = 16;
	/** Verificações de presença (uma a cada 2 s) entre uma fala e a seguinte. */
	public static final int PASSO = 5;

	@Nullable
	public static Evento get(String id) {
		return POR_ID.get(id);
	}

	public static int horaDoDia(long relogio) {
		return (int) Math.floorMod(relogio, 24000L);
	}

	public static long dia(long relogio) {
		return Math.floorDiv(relogio, 24000L);
	}

	/** Atividade em andamento neste horário, ou null. Regra pura. */
	@Nullable
	public static Evento atual(long relogio) {
		int t = horaDoDia(relogio);
		for (Evento e : EVENTOS)
			if (t >= e.inicio() && t < e.fim())
				return e;
		return null;
	}

	/** Próxima atividade a começar (dando a volta no dia). */
	public static Evento proximo(long relogio) {
		int t = horaDoDia(relogio);
		for (Evento e : EVENTOS)
			if (e.inicio() > t)
				return e;
		return EVENTOS.get(0);
	}

	/** "6h00" para 0, "18h00" para 12000. */
	public static String hora(int ticks) {
		int min = (int) ((ticks % 24000) * 60L / 1000L);
		int h = (6 + min / 60) % 24;
		return h + "h" + String.format("%02d", min % 60);
	}

	/** Módulo de fundamentos estudado no dia (roda pela trilha). */
	public static Trilhas.Modulo moduloDoDia(long dia) {
		List<Trilhas.Modulo> l = Trilhas.daTrilha("fundamentos");
		return l.get((int) Math.floorMod(dia, (long) l.size()));
	}

	public static Ensinamentos.Palestra palestraDoDia(long dia) {
		return Ensinamentos.PALESTRAS.get((int) Math.floorMod(dia, (long) Ensinamentos.PALESTRAS.size()));
	}

	/** O que se ouve na atividade naquele dia. */
	public static List<String> falas(Evento e, long dia) {
		if (e.tipo() == Tipo.ESTUDO) {
			Trilhas.Modulo m = moduloDoDia(dia);
			return List.of("Tema de hoje: " + m.titulo() + ". A Professora Ester começa com uma situação: " + m.situacao(), m.explicacao(), "Para pensar: " + m.reflexao(),
					"Fonte do estudo: " + m.fonte() + ". O módulo fica registrado na sua Biblioteca (trilha Fundamentos).");
		}
		if (e.tipo() == Tipo.PALESTRA) {
			Ensinamentos.Palestra pl = palestraDoDia(dia);
			List<String> l = new ArrayList<>();
			l.add("Tema de hoje: " + pl.titulo() + ". (Conteúdo das obras básicas em paráfrase; o orador é um personagem do jogo.)");
			l.addAll(pl.falas().subList(0, Math.min(4, pl.falas().size())));
			return l;
		}
		return e.falas();
	}

	/**
	 * Zona da atividade em andamento para um morador genérico (um em cada três vai; pacientes e recém-chegados ficam
	 * onde estão, e personagens nomeados/fixos também, para o jogador sempre os encontrar). Usado por RotinaGoal.
	 */
	@Nullable
	public static String zonaParaMorador(Perfil p, int idEntidade, long relogio) {
		return p.nomeado() ? null : zonaPara(p.tipo(), idEntidade, relogio);
	}

	/** A mesma regra só com o tipo (moradores registrados do censo). */
	@Nullable
	public static String zonaPara(TipoNpc tipo, int id, long relogio) {
		Evento e = atual(relogio);
		return e == null || tipo == TipoNpc.PACIENTE || tipo == TipoNpc.RECEM_CHEGADO || Math.floorMod(id, 3) != 0 ? null : e.zona();
	}

	// ================================================================ Participação

	/** Presença em curso por jogador: [chave do evento+dia, verificações]. Não é salvo (a atividade recomeça do início). */
	private static final Map<UUID, long[]> PRESENCA = new HashMap<>();

	static void esquecer(UUID jogador) {
		PRESENCA.remove(jogador);
	}

	private static String chaveDia(Evento e) {
		return "agenda_dia:" + e.id();
	}

	/** O jogador já participou desta atividade hoje? */
	public static boolean participouHoje(Player p, Evento e, long dia) {
		return DadosNarrativa.valor(p, chaveDia(e), 0) == dia + 1;
	}

	/** Chamado a cada 2 s para cada jogador em Nosso Lar: avisa o começo das atividades e conta a presença. */
	public static void tick(ServerPlayer p) {
		ServerLevel l = p.level();
		if (l.dimension() != Planos.NOSSO_LAR)
			return;
		long relogio = l.getOverworldClockTime();
		Evento e = atual(relogio);
		if (e == null) {
			PRESENCA.remove(p.getUUID());
			return;
		}
		long dia = dia(relogio);
		BlockPos local = Zonas.posicao(l, e.zona());
		if (local == null)
			return;
		if (!participouHoje(p, e, dia) && DadosNarrativa.valor(p, "agenda_aviso:" + e.id(), 0) != dia + 1) {
			DadosNarrativa.definir(p, "agenda_aviso:" + e.id(), dia + 1);
			if (!DadosNarrativa.tem(p, "agenda:sem_avisos"))
				p.sendSystemMessage(Component.literal("✦ Agenda: ").withStyle(ChatFormatting.GOLD)
						.append(Component.literal(e.titulo() + " — " + e.anuncio() + " Local: " + Zonas.nome(e.zona()) + Jornada.direcao(p, local.getCenter()) + ".")
								.withStyle(ChatFormatting.YELLOW)));
		}
		double dx = p.getX() - local.getX(), dz = p.getZ() - local.getZ();
		if (dx * dx + dz * dz > RAIO * RAIO || participouHoje(p, e, dia))
			return;
		long chave = dia * 100 + EVENTOS.indexOf(e);
		long[] pr = PRESENCA.computeIfAbsent(p.getUUID(), u -> new long[]{chave, 0});
		if (pr[0] != chave) {
			pr[0] = chave;
			pr[1] = 0;
		}
		int presentes = l.getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(RAIO), o -> o != p && !o.isSpectator()).size();
		presenca(p, e, dia, (int) pr[1]++, presentes);
	}

	/**
	 * Um passo de presença (público para os testes): a cada {@link #PASSO} verificações o jogador ouve a fala seguinte;
	 * depois da última, a participação é registrada.
	 *
	 * @return true se a participação foi concluída neste passo
	 */
	public static boolean presenca(Player p, Evento e, long dia, int verificacao, int outrosJogadores) {
		List<String> falas = falas(e, dia);
		if (verificacao % PASSO != 0)
			return false;
		int i = verificacao / PASSO;
		if (i < falas.size()) {
			if (i == 0)
				p.sendSystemMessage(Component.literal("Você se junta à atividade: " + e.titulo() + ".").withStyle(ChatFormatting.AQUA));
			p.sendSystemMessage(Component.literal("» " + falas.get(i)).withStyle(ChatFormatting.WHITE));
			return false;
		}
		concluir(p, e, dia, outrosJogadores);
		return true;
	}

	private static void concluir(Player p, Evento e, long dia, int outrosJogadores) {
		if (participouHoje(p, e, dia))
			return;
		DadosNarrativa.definir(p, chaveDia(e), dia + 1);
		boolean primeiraDesta = DadosNarrativa.marcar(p, "agenda:" + e.id());
		long total = DadosNarrativa.somar(p, "agenda_total", 1);
		p.sendSystemMessage(Component.literal("Participação registrada no Diário: " + e.titulo() + ".").withStyle(ChatFormatting.GREEN));
		if (p.level() instanceof ServerLevel sl)
			sl.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.2F);
		switch (e.tipo()) {
			case ESTUDO -> {
				Trilhas.Modulo m = moduloDoDia(dia);
				if (!BibliotecaApi.progresso(p).concluiu(m.id())) {
					BibliotecaApi.concluirModulo(p, m.id());
					p.sendSystemMessage(Component.literal("Conhecimento: módulo \"" + m.titulo() + "\" estudado em grupo. (Conhecimento não é moralidade.)").withStyle(ChatFormatting.AQUA));
				}
			}
			// Serviço comunitário: ganho de rotina pequeno, dentro do teto diário que já existe (sem "farm").
			case TRABALHO, ACOLHIMENTO -> Moralidade.ganhoRotina(p, 1, "Serviço comunitário em Nosso Lar");
			default -> {
			}
		}
		if (total == 1)
			Jornada.conquista(p, "agenda_primeira");
		if (primeiraDesta && EVENTOS.stream().allMatch(x -> DadosNarrativa.tem(p, "agenda:" + x.id())))
			Jornada.conquista(p, "agenda_completa");
		if (outrosJogadores > 0) {
			DadosNarrativa.marcar(p, "agenda:em_grupo");
			Jornada.conquista(p, "agenda_juntos");
		}
	}

	// ================================================================ Consulta (quadro de avisos, /agenda, Diário)

	/** Linhas da programação do dia, marcando o que está acontecendo e o que o jogador já fez hoje. */
	public static List<String> programacao(Player p, long relogio) {
		List<String> l = new ArrayList<>();
		long dia = dia(relogio);
		Evento agora = atual(relogio);
		for (Evento e : EVENTOS) {
			String extra = e.tipo() == Tipo.ESTUDO ? " — tema: " + moduloDoDia(dia).titulo() : e.tipo() == Tipo.PALESTRA ? " — tema: " + palestraDoDia(dia).titulo() : "";
			String estado = participouHoje(p, e, dia) ? " ✔ você participou hoje" : e == agora ? " ◀ acontecendo agora" : "";
			l.add(hora(e.inicio()) + "–" + hora(e.fim()) + "  " + e.titulo() + " (" + Zonas.nome(e.zona()) + ")" + extra + estado);
		}
		return l;
	}

	/** Mostra a programação no chat (quadro de avisos e /agenda). */
	public static void mostrar(Player p) {
		if (!(p.level() instanceof ServerLevel l))
			return;
		long relogio = l.getOverworldClockTime();
		p.sendSystemMessage(Component.literal("✦ Agenda comunitária de Nosso Lar — agora são " + hora(horaDoDia(relogio))).withStyle(ChatFormatting.GOLD));
		for (String s : programacao(p, relogio))
			p.sendSystemMessage(Component.literal("  " + s).withStyle(s.contains("◀") ? ChatFormatting.YELLOW : s.contains("✔") ? ChatFormatting.GREEN : ChatFormatting.WHITE));
		if (l.dimension() != Planos.NOSSO_LAR)
			p.sendSystemMessage(Component.literal("As atividades acontecem na colônia Nosso Lar. No mundo normal, procure as palestras e os estudos de um Centro Espírita "
					+ "ou faça o Evangelho no Lar (/evangelho_no_lar).").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		else
			p.sendSystemMessage(Component.literal("Participar é ficar por perto até o fim (cerca de um minuto). Tudo é opcional e gratuito. Avisos: /agenda avisos.")
					.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
	}
}
