package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Dialogos;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Memoria;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.MoradorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Histórias pessoais dos moradores fixos de Nosso Lar (PROMPT V3 §19.2 e §19.8). Os textos ficam em
 * {@link ConteudoHistorias}; aqui está o motor.
 * <p>
 * Cada história tem etapas em cadeia. Em cada etapa o morador fala e o jogador ESCOLHE como responder (linhas
 * clicáveis no chat → {@code /historia escolher}). As escolhas somam ou tiram CONFIANÇA daquele morador — nunca
 * moralidade — e a confiança acumulada decide o desfecho (três por história). Nenhum desfecho é castigo permanente:
 * o mais difícil abre, depois de um tempo, uma conversa de reparação.
 * <p>
 * "Paciente não ajuda paciente": histórias de ASSISTÊNCIA só andam se {@link Estados#podeSocorrer} — quem ainda precisa
 * de cuidado ouve {@link Estados#MSG_PRECISA_CUIDADO} e a história espera por ele.
 */
public final class Historias {
	private Historias() {
	}

	/** Espera entre etapas marcadas com tempo: 2 minutos de jogo real. */
	public static final long ESPERA = 2400L;
	/** Espera para a conversa de reparação depois do desfecho mais difícil: meio dia de jogo. */
	public static final long ESPERA_REPARACAO = 12000L;
	/** Confiança mínima do melhor desfecho. */
	public static final int CONFIANCA_ALTA = 4;
	static final int PIOR = Integer.MIN_VALUE;

	// ================================================================ Modelo

	public enum TipoRequisito {
		/** Passaram {@code n} ticks desde a etapa anterior. */
		TEMPO,
		/** O jogador participou do evento {@code alvo} da agenda. */
		AGENDA,
		/** O jogador leu a obra {@code alvo}. */
		LEU,
		/** O jogador tem o item {@code alvo} na mão — ou passaram {@code n} ticks (o item nunca é obrigatório). */
		ITEM_OU_TEMPO
	}

	public record Requisito(TipoRequisito tipo, String alvo, long n) {
	}

	/**
	 * @param confianca delta de confiança
	 * @param item      id de item do mod que precisa estar na mão para a opção aparecer (null = sempre)
	 * @param consome   o item é entregue (consumido)
	 * @param visivel   condição extra para a opção aparecer (null = sempre)
	 * @param nota      referência dita pelo narrador depois da resposta (null = nenhuma)
	 */
	public record Opcao(String texto, int confianca, String resposta, @Nullable String item, boolean consome, @Nullable Predicate<Player> visivel, @Nullable String nota) {
	}

	public record Etapa(String fala, @Nullable Requisito requisito, @Nullable String espera, @Nullable String objetivo, List<Opcao> opcoes) {
	}

	/** {@code depois}: falas do morador depois que a história termina com este desfecho. {@code presente}: item do mod. */
	public record Desfecho(String id, int minConfianca, String fala, String lembranca, List<String> depois, @Nullable String presente) {
	}

	public record Historia(String id, String perfil, String titulo, String tema, String referencia, boolean assistencia, List<Etapa> etapas, List<Desfecho> desfechos,
			Etapa reparacao) {
	}

	public static final Map<String, Historia> TODAS = new LinkedHashMap<>();
	private static final Map<String, Historia> POR_PERFIL = new LinkedHashMap<>();

	static void registrar(Historia h) {
		TODAS.put(h.id(), h);
		POR_PERFIL.put(h.perfil(), h);
	}

	static {
		ConteudoHistorias.registrar();
	}

	@Nullable
	public static Historia get(String id) {
		return TODAS.get(id);
	}

	@Nullable
	public static Historia doPerfil(String perfilId) {
		return POR_PERFIL.get(perfilId);
	}

	public static List<String> ids() {
		return new ArrayList<>(TODAS.keySet());
	}

	// ================================================================ Estado por jogador

	static String k(Historia h, String campo) {
		return "h:" + h.id() + ":" + campo;
	}

	/** Etapa atual (0..n). {@code n} = concluída. */
	public static int etapa(Player p, Historia h) {
		return (int) DadosNarrativa.valor(p, k(h, "etapa"), 0);
	}

	public static int confianca(Player p, Historia h) {
		return (int) DadosNarrativa.valor(p, k(h, "conf"), 0);
	}

	public static boolean iniciada(Player p, Historia h) {
		return DadosNarrativa.tem(p, k(h, "iniciada"));
	}

	public static boolean concluida(Player p, Historia h) {
		return etapa(p, h) >= h.etapas().size();
	}

	/** Desfecho alcançado, ou null se a história não terminou. */
	@Nullable
	public static Desfecho desfecho(Player p, Historia h) {
		int i = (int) DadosNarrativa.valor(p, k(h, "fim"), 0) - 1;
		return i >= 0 && i < h.desfechos().size() ? h.desfechos().get(i) : null;
	}

	public static int concluidas(Player p) {
		int n = 0;
		for (Historia h : TODAS.values())
			if (concluida(p, h))
				n++;
		return n;
	}

	public static int iniciadas(Player p) {
		int n = 0;
		for (Historia h : TODAS.values())
			if (iniciada(p, h))
				n++;
		return n;
	}

	/** Alguma história terminou no desfecho mais difícil e ainda não foi reparada? */
	public static boolean algumaParaReparar(Player p) {
		for (Historia h : TODAS.values())
			if (precisaReparar(p, h))
				return true;
		return false;
	}

	/** Regra pura: desfecho para uma confiança (os desfechos estão do mais alto para o mais baixo). */
	public static Desfecho desfechoPara(Historia h, int confianca) {
		for (Desfecho d : h.desfechos())
			if (confianca >= d.minConfianca())
				return d;
		return h.desfechos().get(h.desfechos().size() - 1);
	}

	/** Como o morador se sente em relação ao jogador (texto para o Diário — nunca um número). */
	public static String vinculo(int confianca) {
		if (confianca >= CONFIANCA_ALTA)
			return "confia em você";
		if (confianca >= 0)
			return "está à vontade com você";
		return "ainda está reservado(a) com você";
	}

	static boolean precisaReparar(Player p, Historia h) {
		return concluida(p, h) && desfecho(p, h) == h.desfechos().get(h.desfechos().size() - 1) && !DadosNarrativa.tem(p, k(h, "reparada"));
	}

	private static boolean requisitoOk(Player p, Historia h, @Nullable Requisito r) {
		if (r == null)
			return true;
		long passou = p.level().getGameTime() - DadosNarrativa.valor(p, k(h, "desde"), 0);
		return switch (r.tipo()) {
			case TEMPO -> passou >= r.n();
			case AGENDA -> DadosNarrativa.tem(p, "agenda:" + r.alvo());
			case LEU -> Memoria.leu(p, r.alvo()) || BibliotecaApi.progresso(p).lidasDa(r.alvo()) > 0;
			case ITEM_OU_TEMPO -> naMao(p, r.alvo()) || passou >= r.n();
		};
	}

	@Nullable
	private static Item item(String id) {
		return BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, id)).orElse(null);
	}

	private static boolean naMao(Player p, String itemId) {
		Item item = item(itemId);
		return item != null && p.getItemInHand(InteractionHand.MAIN_HAND).is(item);
	}

	private static boolean visivel(Player p, Opcao o) {
		return (o.item() == null || naMao(p, o.item())) && (o.visivel() == null || o.visivel().test(p));
	}

	// ================================================================ Conversa

	/** Chamado por {@code populacao.Dialogos.conversar}. Devolve true se a conversa foi usada pela história. */
	public static boolean conversar(Player p, MoradorEntity m, Perfil perfil) {
		Historia h = doPerfil(perfil.id());
		if (h == null || p.level().isClientSide())
			return false;
		if (concluida(p, h))
			return depois(p, m, perfil, h);
		if (h.assistencia() && !Estados.podeSocorrer(p)) {
			// Paciente não ajuda paciente: o morador conversa normalmente, a história espera.
			if (Moralidade.pronto(p, "historia_cuidado", 600))
				Dialogos.narrar(p, Estados.MSG_PRECISA_CUIDADO + " A história de " + perfil.nome() + " espera por você.");
			return false;
		}
		Etapa e = h.etapas().get(etapa(p, h));
		if (!requisitoOk(p, h, e.requisito())) {
			Dialogos.falar(p, perfil, e.espera() != null ? e.espera() : "Agora não. Volte daqui a pouco, sim?");
			if (e.objetivo() != null && Moralidade.pronto(p, "historia_obj_" + h.id(), 1200))
				Dialogos.objetivo(p, h.titulo(), e.objetivo());
			return true;
		}
		if (DadosNarrativa.marcar(p, k(h, "iniciada"))) {
			Dialogos.narrar(p, "História pessoal: \"" + h.titulo() + "\". Personagem e enredo criados para o jogo. Suas respostas mudam a confiança de " + perfil.nome()
					+ " e o rumo da história — não a sua moralidade. Não há resposta premiada: há jeitos de ouvir.");
			Mentoria.aoIniciarHistoria(p);
		}
		apresentar(p, perfil, h, etapa(p, h), e);
		return true;
	}

	/** Mostra a fala e as opções clicáveis da etapa. */
	private static void apresentar(Player p, Perfil perfil, Historia h, int indice, Etapa e) {
		Dialogos.falar(p, perfil, e.fala());
		int n = 0;
		for (int i = 0; i < e.opcoes().size(); i++) {
			Opcao o = e.opcoes().get(i);
			if (!visivel(p, o))
				continue;
			n++;
			String comando = "/historia escolher " + h.id() + " " + indice + " " + i;
			MutableComponent linha = Component.literal("  [" + n + "] ").withStyle(ChatFormatting.GOLD)
					.append(Component.literal(o.texto()).withStyle(s -> s.withColor(ChatFormatting.YELLOW).withClickEvent(new ClickEvent.RunCommand(comando))
							.withHoverEvent(new HoverEvent.ShowText(Component.literal("Clique para responder assim")))));
			p.sendSystemMessage(linha);
		}
		for (Opcao o : e.opcoes())
			if (o.item() != null && !naMao(p, o.item())) {
				Item item = item(o.item());
				if (item != null)
					Dialogos.narrar(p, "(Com \"" + new ItemStack(item).getHoverName().getString() + "\" na mão haveria mais uma resposta possível.)");
			}
	}

	/**
	 * Aplica a escolha do jogador. Validado no servidor: história e etapa corretas, requisito cumprido, opção visível,
	 * estado do jogador e (se {@code exigirProximidade}) o morador a até 8 blocos.
	 *
	 * @return true se a escolha foi aceita
	 */
	public static boolean escolher(Player p, String historiaId, int indiceEtapa, int indiceOpcao, boolean exigirProximidade) {
		Historia h = get(historiaId);
		if (h == null || p.level().isClientSide())
			return false;
		Perfil perfil = Perfis.get(h.perfil());
		if (perfil == null)
			return false;
		if (exigirProximidade && p.level().getEntitiesOfClass(MoradorEntity.class, p.getBoundingBox().inflate(8), m -> h.perfil().equals(m.perfilId())).isEmpty()) {
			Dialogos.narrar(p, perfil.nome() + " não está por perto para ouvir a resposta.");
			return false;
		}
		int total = h.etapas().size();
		boolean reparacao = indiceEtapa == total;
		if (reparacao ? !precisaReparar(p, h) : (etapa(p, h) != indiceEtapa || concluida(p, h)))
			return false; // linha antiga do chat: a história já andou
		if (h.assistencia() && !Estados.podeSocorrer(p)) {
			Dialogos.narrar(p, Estados.MSG_PRECISA_CUIDADO);
			return false;
		}
		Etapa e = reparacao ? h.reparacao() : h.etapas().get(indiceEtapa);
		if (indiceOpcao < 0 || indiceOpcao >= e.opcoes().size())
			return false;
		if (reparacao ? p.level().getGameTime() - DadosNarrativa.valor(p, k(h, "desde"), 0) < ESPERA_REPARACAO : !requisitoOk(p, h, e.requisito()))
			return false;
		Opcao o = e.opcoes().get(indiceOpcao);
		if (!visivel(p, o))
			return false;
		if (o.item() != null && o.consome() && !p.isCreative())
			p.getItemInHand(InteractionHand.MAIN_HAND).shrink(1);
		p.sendSystemMessage(Component.literal("Você: ").withStyle(ChatFormatting.GRAY).append(Component.literal(o.texto()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)));
		Dialogos.falar(p, perfil, o.resposta());
		if (o.nota() != null)
			Dialogos.narrar(p, o.nota());
		DadosNarrativa.definir(p, k(h, "desde"), p.level().getGameTime());
		if (reparacao) {
			if (o.confianca() > 0)
				reparar(p, h);
			return true;
		}
		DadosNarrativa.marcar(p, k(h, "iniciada"));
		DadosNarrativa.marcar(p, k(h, "op" + indiceEtapa + "_" + indiceOpcao));
		DadosNarrativa.somar(p, k(h, "conf"), o.confianca());
		DadosNarrativa.definir(p, k(h, "etapa"), indiceEtapa + 1);
		if (indiceEtapa + 1 >= total)
			concluir(p, perfil, h);
		else {
			Etapa prox = h.etapas().get(indiceEtapa + 1);
			if (prox.objetivo() != null)
				Dialogos.objetivo(p, h.titulo(), prox.objetivo());
			else if (prox.requisito() != null)
				Dialogos.narrar(p, "(" + perfil.nome() + " precisa de um tempo. Volte a conversar mais tarde.)");
		}
		return true;
	}

	private static void concluir(Player p, Perfil perfil, Historia h) {
		Desfecho d = desfechoPara(h, confianca(p, h));
		boolean pior = d == h.desfechos().get(h.desfechos().size() - 1);
		DadosNarrativa.definir(p, k(h, "fim"), h.desfechos().indexOf(d) + 1);
		Dialogos.falar(p, perfil, d.fala());
		Dialogos.narrar(p, "Fim de \"" + h.titulo() + "\". " + d.lembranca() + " Para estudar: " + h.referencia() + ". (Lembrança guardada no Diário de Jornada.)");
		if (p.level() instanceof ServerLevel sl)
			sl.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1F, 0.9F);
		presentear(p, d);
		Jornada.conquista(p, "historia_primeira");
		if (concluidas(p) >= TODAS.size())
			Jornada.conquista(p, "historias_todas");
		if (pior)
			Dialogos.narrar(p, "Uma conversa que não saiu bem não fecha portas: procure " + perfil.nome() + " de novo outro dia.");
		Mentoria.aoConcluirHistoria(p);
	}

	private static void reparar(Player p, Historia h) {
		DadosNarrativa.marcar(p, k(h, "reparada"));
		Desfecho meio = h.desfechos().get(h.desfechos().size() - 2);
		DadosNarrativa.definir(p, k(h, "fim"), h.desfechos().indexOf(meio) + 1);
		DadosNarrativa.definir(p, k(h, "conf"), Math.max(0, confianca(p, h)));
		Dialogos.narrar(p, "Vocês recomeçaram a conversa. " + meio.lembranca());
		Jornada.conquista(p, "historia_reparacao");
	}

	private static void presentear(Player p, Desfecho d) {
		if (d.presente() == null || !DadosNarrativa.marcar(p, "presente:" + d.presente()))
			return;
		Item item = item(d.presente());
		if (item == null)
			return;
		ItemStack s = new ItemStack(item);
		if (!p.getInventory().add(s))
			p.drop(s, false);
	}

	/** Depois do fim: reparação (se for o caso e já passou o tempo) ou as falas próprias do desfecho. */
	private static boolean depois(Player p, MoradorEntity m, Perfil perfil, Historia h) {
		Desfecho d = desfecho(p, h);
		if (d == null)
			return false;
		if (precisaReparar(p, h) && (!h.assistencia() || Estados.podeSocorrer(p))
				&& p.level().getGameTime() - DadosNarrativa.valor(p, k(h, "desde"), 0) >= ESPERA_REPARACAO) {
			apresentar(p, perfil, h, h.etapas().size(), h.reparacao());
			return true;
		}
		if (d.depois().isEmpty() || m.getRandom().nextInt(3) == 0)
			return false; // de vez em quando, conversa comum
		Dialogos.falar(p, perfil, d.depois().get(m.getRandom().nextInt(d.depois().size())));
		return true;
	}

	// ================================================================ Construção (DSL curta, usada por ConteudoHistorias)

	static Opcao op(String texto, int conf, String resposta) {
		return new Opcao(texto, conf, resposta, null, false, null, null);
	}

	static Opcao op(String texto, int conf, String resposta, String nota) {
		return new Opcao(texto, conf, resposta, null, false, null, nota);
	}

	static Opcao comItem(String item, boolean consome, String texto, int conf, String resposta) {
		return new Opcao(texto, conf, resposta, item, consome, null, null);
	}

	static Opcao se(Predicate<Player> cond, String texto, int conf, String resposta) {
		return new Opcao(texto, conf, resposta, null, false, cond, null);
	}

	static Etapa etapa(String fala, Opcao... opcoes) {
		return new Etapa(fala, null, null, null, List.of(opcoes));
	}

	static Etapa depoisDeTempo(String espera, String fala, Opcao... opcoes) {
		return new Etapa(fala, new Requisito(TipoRequisito.TEMPO, "", ESPERA), espera, null, List.of(opcoes));
	}

	static Etapa com(Requisito r, String espera, String objetivo, String fala, Opcao... opcoes) {
		return new Etapa(fala, r, espera, objetivo, List.of(opcoes));
	}

	static Desfecho fim(String id, int min, String fala, String lembranca, String... depois) {
		return new Desfecho(id, min, fala, lembranca, List.of(depois), null);
	}
}
