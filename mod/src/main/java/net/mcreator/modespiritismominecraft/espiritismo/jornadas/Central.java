package net.mcreator.modespiritismominecraft.espiritismo.jornadas;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Diario;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Mapa;

import java.util.ArrayList;
import java.util.List;

/**
 * Central de Jornadas (tecla K, botão no inventário ou {@code /jornadas}): liga lugar → missão → aprendizado → próximo
 * lugar. O servidor monta tudo; o cliente só mostra e pede ações, que são validadas aqui.
 */
public final class Central {
	private Central() {
	}

	private static final String SEGUINDO = "jornada_segue:";
	public static final int ABRIR = 0, SEGUIR = 1, ESTUDAR = 2, MAPA = 3, DIARIO = 4, BIBLIOTECA = 5, PARAR = 6, GUIA = 7;

	public record Item(String id, String capitulo, String titulo, int estado, String lugar, String chegar, String objetivo, String aprende, String referencia) {
	}

	// ---------------------------------------------------------------- Montagem

	public static List<Item> montar(Player p) {
		List<Item> r = new ArrayList<>();
		for (Missoes.Missao m : Missoes.TODAS.values()) {
			if (!Missoes.visivel(p, m))
				continue;
			Lugares.Lugar l = Lugares.get(m.lugar());
			int estado = Missoes.estado(p, m);
			String chegar = l == null ? "Pode ser feita em qualquer lugar." : l.comoChegar();
			if (l != null && Lugares.Plano.de(p.level()) != l.plano())
				chegar = l.plano().comoChegar;
			if (estado == Missoes.BLOQUEADA)
				chegar = "Primeiro conclua: " + Missoes.get(m.requer()).titulo() + ".";
			r.add(new Item(m.id(), m.capitulo(), m.titulo(), estado, l == null ? "" : l.nome() + " (" + l.plano().nome + ")", chegar, m.objetivo(), m.aprende(), m.referencia()));
		}
		return r;
	}

	public static int[] lugares(Player p) {
		int achados = 0, total = 0;
		for (Lugares.Lugar l : Lugares.TODOS.values())
			if (Lugares.visivel(p, l)) {
				total++;
				if (Lugares.descoberto(p, l.id()))
					achados++;
			}
		return new int[]{achados, total};
	}

	public static void abrir(ServerPlayer p) {
		if (p.connection == null || !p.connection.hasChannel(PacotesJornadas.Abrir.TYPE))
			return;
		int[] l = lugares(p);
		Missoes.Missao s = seguida(p);
		PacketDistributor.sendToPlayer(p, new PacotesJornadas.Abrir(s == null ? "" : s.id(), l[0], l[1], montar(p)));
	}

	// ---------------------------------------------------------------- Seguir uma missão

	public static Missoes.Missao seguida(Player p) {
		List<String> l = DadosNarrativa.de(p).marcas(SEGUINDO);
		return l.isEmpty() ? null : Missoes.get(l.get(0));
	}

	private static void guardar(Player p, Missoes.Missao m) {
		for (String s : DadosNarrativa.de(p).marcas(SEGUINDO))
			DadosNarrativa.desmarcar(p, SEGUINDO + s);
		if (m != null)
			DadosNarrativa.marcar(p, SEGUINDO + m.id());
		avisarHud(p);
	}

	/** Manda o título seguido para o HUD do próprio jogador. */
	public static void avisarHud(Player p) {
		if (p instanceof ServerPlayer sp && sp.connection != null && sp.connection.hasChannel(PacotesJornadas.Seguindo.TYPE)) {
			Missoes.Missao m = seguida(p);
			PacketDistributor.sendToPlayer(sp, new PacotesJornadas.Seguindo(m == null ? "" : m.titulo()));
		}
	}

	/** Passa a seguir a missão. Recusa ids desconhecidos, ocultos, bloqueados ou já concluídos. */
	public static boolean seguir(Player p, String id) {
		Missoes.Missao m = Missoes.get(id);
		if (m == null || !Missoes.visivel(p, m) || Missoes.estado(p, m) != Missoes.DISPONIVEL)
			return false;
		guardar(p, m);
		p.sendSystemMessage(Component.literal("✦ Seguindo: " + m.titulo() + ". ").withStyle(ChatFormatting.GOLD).append(Component.literal(m.objetivo()).withStyle(ChatFormatting.YELLOW)));
		apontar(p, m, true);
		return true;
	}

	/** Começa a seguir sem mensagem (primeira entrada no mundo: o livro já explica). */
	static void seguirEmSilencio(Player p, Missoes.Missao m) {
		if (m != null)
			guardar(p, m);
	}

	public static void parar(Player p) {
		guardar(p, null);
		Objetivo.limpar(p);
	}

	/** Coloca a seta no lugar da missão ou explica como chegar ao plano certo. */
	static void apontar(Player p, Missoes.Missao m, boolean explicar) {
		if (m.capitulo().equals(Missoes.INICIO) && Jornada.etapa(p) < Jornada.CONCLUIDA) {
			Jornada.atualizarObjetivo(p); // o tutorial já sabe onde está o aldeão, o Centro...
			return;
		}
		Lugares.Lugar l = Lugares.get(m.lugar());
		if (l == null) {
			Objetivo.limpar(p);
			return;
		}
		if (Lugares.Plano.de(p.level()) != l.plano()) {
			Objetivo.limpar(p);
			if (explicar)
				dizer(p, l.nome() + ": " + l.plano().comoChegar, ChatFormatting.AQUA);
			return;
		}
		BlockPos b = p instanceof ServerPlayer sp ? Lugares.localizar(sp, l) : null;
		Objetivo.definir(p, b);
		if (!explicar)
			return;
		if (b != null)
			dizer(p, l.nome() + Jornada.direcao(p, b.getCenter()) + ". Siga a seta no canto da tela.", ChatFormatting.AQUA);
		else
			dizer(p, "Ainda não encontrei " + l.nome() + " por aqui. Explore um pouco mais longe e clique em Seguir de novo.", ChatFormatting.GRAY);
	}

	private static void dizer(Player p, String s, ChatFormatting cor) {
		p.sendSystemMessage(Component.literal(s).withStyle(cor));
	}

	static MutableComponent botao(String texto, String comando) {
		return Component.literal(texto).withStyle(s -> s.withColor(ChatFormatting.GREEN).withUnderlined(true).withClickEvent(new ClickEvent.RunCommand(comando)));
	}

	// ---------------------------------------------------------------- Descobrir e concluir

	/** Registra a chegada a um lugar; na primeira vez, mostra o que há para fazer ali. */
	public static boolean chegou(Player p, Lugares.Lugar l) {
		if (l == null || !Lugares.visivel(p, l))
			return false;
		// O que já dava para fazer ANTES de marcar a visita (a própria visita pode ser a missão).
		if (!DadosNarrativa.marcar(p, l.marca()))
			return false;
		p.sendSystemMessage(Component.literal("✦ Lugar descoberto: " + l.nome()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		for (Missoes.Missao m : Missoes.TODAS.values())
			if (m.lugar().equals(l.id()) && m.id().startsWith("ver_") && m.feita().test(p))
				dizer(p, m.aprende() + " (" + m.referencia() + ")", ChatFormatting.AQUA);
		List<Missoes.Missao> abertas = Missoes.abertasEm(p, l.id());
		for (Missoes.Missao m : abertas.subList(0, Math.min(3, abertas.size())))
			p.sendSystemMessage(Component.literal(" • " + m.titulo() + ": ").withStyle(ChatFormatting.WHITE).append(Component.literal(m.objetivo() + " ").withStyle(ChatFormatting.GRAY))
					.append(botao("[Seguir]", "/jornadas seguir " + m.id())));
		return true;
	}

	/** Se a missão seguida terminou, conta o que ela ensinou e oferece a próxima. */
	public static boolean conferir(Player p) {
		Missoes.Missao m = seguida(p);
		if (m == null)
			return false;
		if (!Missoes.visivel(p, m)) {
			parar(p);
			return false;
		}
		if (Missoes.estado(p, m) != Missoes.CONCLUIDA)
			return false;
		guardar(p, null);
		if (Jornada.etapa(p) >= Jornada.CONCLUIDA)
			Objetivo.limpar(p);
		p.sendSystemMessage(Component.literal("✔ " + m.titulo()).withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
		dizer(p, "O que fica: " + m.aprende() + " (" + m.referencia() + ")", ChatFormatting.AQUA);
		p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.3F);
		Missoes.Missao prox = Missoes.proxima(p, m);
		if (prox != null)
			p.sendSystemMessage(Component.literal("Próximo passo, se quiser: " + prox.titulo() + " ").withStyle(ChatFormatting.YELLOW).append(botao("[Seguir]", "/jornadas seguir " + prox.id())));
		return true;
	}

	// ---------------------------------------------------------------- Ações da tela

	static void tratar(ServerPlayer p, int acao, String id) {
		switch (acao) {
			case ABRIR -> abrir(p);
			case SEGUIR -> seguir(p, id);
			case PARAR -> parar(p);
			case ESTUDAR -> {
				Missoes.Missao m = Missoes.get(id);
				if (m != null && Missoes.visivel(p, m))
					BibliotecaApi.abrirTema(p, m.tema());
			}
			case GUIA -> Guia.abrir(p);
			case MAPA -> Mapa.abrir(p);
			case DIARIO -> Diario.abrir(p, 0);
			case BIBLIOTECA -> BibliotecaApi.abrirCatalogo(p);
			default -> {
			}
		}
	}
}
