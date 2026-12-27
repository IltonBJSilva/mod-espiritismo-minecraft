package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Cenario;
import net.mcreator.modespiritismominecraft.espiritismo.leis.ConfigLeis;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Leis;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Quando as pessoas de outras vidas cruzam o caminho do jogador, e o que cada plano pode mostrar. */
@EventBusSubscriber
public final class Reencontros {
	/** Distância do lugar combinado em que a pessoa aparece. */
	private static final int PERTO = 26;
	/** Para quem não dormiu: chega como pensamento próprio, sem anunciar ninguém. */
	static final String SAUDADE = "Que saudade… e nem sei de quem.";
	/** Quem acabou de acordar, e quando mostrar o sonho. */
	private static final Map<UUID, Long> ACORDOU = new HashMap<>();

	private Reencontros() {
	}

	// ================================================================ Terra: o próximo passo

	/** O próximo passo de quem já pode aparecer; null se ninguém. */
	@Nullable
	static Alma proxima(Vidas v, int hoje) {
		for (Alma a : v.almas)
			if (a.presente() && a.etapa != Alma.COMBINADO && hoje >= a.quando)
				return a;
		return null;
	}

	/** Chamado pelo agendador das leis. Devolve true se algo aconteceu. */
	public static boolean tentar(ServerPlayer p) {
		if (!ConfigLeis.reencontros())
			return false;
		Alma a = proxima(Vidas.de(p), Cidades.dia(p.level()));
		if (a == null)
			return false;
		if (a.etapa == Alma.PRESSENTIR) {
			// Não dormiu: a sensação vem acordada.
			a.etapa = Alma.CONHECER;
			Vidas.guardar(p);
			p.sendSystemMessage(Component.literal("✦ " + SAUDADE));
			return true;
		}
		return encontrar(p, a, false);
	}

	/** Arma o encontro com esta pessoa. */
	static boolean encontrar(ServerPlayer p, Alma a, boolean longe) {
		Cenario[] c = new Cenario[1];
		c[0] = Cenario.montar(p, a.pessoa(), a.responsavel(), Historias.pecas(a), Historias.chamado(a), longe, sp -> Conversas.roteiro(sp, c[0].principal(), a.pessoa(), a.papel(), () -> Historias.abrir(sp, c[0], a)));
		if (c[0] != null && a.etapa == Alma.CONHECER)
			p.sendOverlayMessage(Component.literal(a.laco.sensacao));
		return c[0] != null;
	}

	/** Combinados: a pessoa espera no lugar e no dia marcados; se o dia passar, ela esperou em vão. */
	private static void combinados(ServerPlayer p) {
		int hoje = Cidades.dia(p.level());
		for (Alma a : Vidas.de(p).almas) {
			if (!a.presente() || a.etapa != Alma.COMBINADO)
				continue;
			if (hoje > a.quando)
				faltou(p, a, hoje);
			else if (hoje == a.quando && p.blockPosition().distSqr(new net.minecraft.core.BlockPos(a.x, a.y, a.z)) < PERTO * PERTO && Leis.disponivel(p))
				encontrar(p, a, false);
		}
	}

	static void faltou(ServerPlayer p, Alma a, int hoje) {
		a.recusas++;
		a.etapa = Alma.APROXIMAR;
		a.quando = hoje + 1;
		Vidas.guardar(p);
		p.sendSystemMessage(Component.literal("✦ O dia combinado com " + a.pessoa().nome() + " passou. Ainda dá para conversar."));
	}

	// ================================================================ O sono

	@SubscribeEvent
	public static void aoAcordar(PlayerWakeUpEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && !event.wakeImmediately() && !event.updateLevel())
			ACORDOU.put(p.getUUID(), p.level().getGameTime() + 60);
	}

	/** Sonha com alguém que vai chegar. Devolve false se não há com quem. */
	static boolean sonhar(ServerPlayer p) {
		for (Alma a : Vidas.de(p).almas)
			if (a.presente() && a.etapa == Alma.PRESSENTIR) {
				a.etapa = Alma.CONHECER;
				a.quando = Cidades.dia(p.level());
				Vidas.guardar(p);
				PacotesVidas.enviar(p, new PacotesVidas.Sonho(a.laco.ordinal()));
				return true;
			}
		return false;
	}

	@SubscribeEvent
	public static void aoPassarTick(ServerTickEvent.Post event) {
		if (event.getServer().getTickCount() % 40 != 11)
			return;
		for (ServerPlayer p : List.copyOf(event.getServer().getPlayerList().getPlayers())) {
			if (p.level().dimension() != Level.OVERWORLD || !Estados.encarnado(p) || p.getData(RegistroDimensao.SONHO_FIM) != 0)
				continue; // em sonho ou fora da Terra: fica para depois
			Vidas v = Vidas.de(p);
			if (v.inicio < 0) { // mundo antigo, ou primeira vez: começa a contar agora
				v.inicio = Cidades.dia(p.level());
				Vidas.guardar(p);
			}
			if (v.almas.isEmpty() || !ConfigLeis.reencontros())
				continue;
			Long q = ACORDOU.get(p.getUUID());
			if (q != null && p.level().getGameTime() >= q && !p.isSleeping()) {
				ACORDOU.remove(p.getUUID());
				sonhar(p);
			}
			combinados(p);
		}
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		ACORDOU.clear();
	}

	// ================================================================ O que se pode ver

	/**
	 * Monta a aba Vidas. Na Terra só vão as pessoas de agora, o que se sente perto delas e os combinados:
	 * nenhum nome, rosto ou fato de outra vida sai do servidor.
	 */
	static PacotesVidas.Tela montar(ServerPlayer p, boolean lembra) {
		Vidas v = Vidas.de(p);
		int hoje = Cidades.dia(p.level().getServer().overworld());
		List<Vidas.Passada> vidas = new ArrayList<>();
		List<PacotesVidas.Linha> l = new ArrayList<>();
		if (!lembra) {
			for (Alma a : v.almas)
				if (a.presente() && (a.etapa > Alma.CONHECER)) {
					boolean marcado = a.etapa == Alma.COMBINADO;
					l.add(new PacotesVidas.Linha(-1, List.of(new Alma.Rosto(0, a.pessoa().nomeCompleto(), a.papel(), a.visual)), a.laco.sensacao,
							marcado ? (a.quando > hoje ? "Encontro marcado para amanhã" : "Encontro marcado para hoje") : a.paz ? "Vocês se dão bem." : "Vocês ainda estão se conhecendo.", a.paz, marcado, a.x, a.z));
				}
			return new PacotesVidas.Tela(false, v.atual, vidas, l);
		}
		vidas.addAll(v.passadas);
		if (!Estados.encarnado(p))
			vidas.add(Renascimento.resumir(p));
		for (Alma a : v.almas)
			l.add(new PacotesVidas.Linha(a.laco.ordinal(), a.rostos, a.como, a.paz ? "Hoje, os dois estão em paz." : a.laco.erro() ? "Ficou por acertar. Haverá outras oportunidades, sem pressa." : "O laço continua.", a.paz, false, 0, 0));
		if (!Estados.encarnado(p)) // a vida que acabou de terminar ainda não foi guardada
			for (var e : Renascimento.colher(p))
				l.add(new PacotesVidas.Linha(e.laco().ordinal(), List.of(new Alma.Rosto(v.atual, e.nome(), e.pessoa().crianca() ? "criança" : e.pessoa().trabalho(), e.pessoa().visual())), e.como(),
						e.laco().erro() ? "Ficou por acertar. Haverá outras oportunidades, sem pressa." : "O laço continua.", false, false, 0, 0));
		return new PacotesVidas.Tela(true, v.atual, vidas, l.reversed());
	}

	/** Em Espírito, fora do corpo de verdade, a lembrança volta. Em sonho, não. */
	static boolean lembra(ServerPlayer p) {
		return Estados.noPlanoEspiritual(p) && !Estados.encarnado(p) && p.getData(RegistroDimensao.SONHO_FIM) == 0;
	}

	public static void enviar(ServerPlayer p) {
		PacotesVidas.enviar(p, montar(p, lembra(p)));
	}

	/** O que o atril do Ministério do Auxílio diz antes de renascer. */
	public static String aviso(ServerPlayer p) {
		int n = Vidas.de(p).almas.size() + Renascimento.colher(p).size();
		return (n == 0 ? "" : n == 1 ? "Você tem um laço com alguém. " : "Você tem laços com " + n + " pessoas. ") + "Tecla I, aba Vidas: reveja o que viveu. Na Terra, você não vai se lembrar, mas pode sentir (LE, 386 e 392).";
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("vidas").executes(c -> {
			Leis.abrir(c.getSource().getPlayerOrException(), 1);
			return 1;
		}));
	}
}
