package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Conversas abertas entre jogadores e moradores: uma por jogador, sempre conferidas no servidor. */
@EventBusSubscriber
public final class Conversas {
	/** Mais longe que isto, a conversa acaba. */
	private static final double ALCANCE = 7;
	/** O morador espera a resposta por no máximo este tempo. */
	private static final int PACIENCIA = 2400;

	private static final class Sessao {
		final Entity quem;
		final Pessoa pessoa;
		final String nome, papel;
		Dialogo.Quadro quadro;
		/** Conversa a três: quem mais participa. */
		Entity outro;
		Humor humor;
		int passo;
		long ate;

		Sessao(Entity quem, Pessoa pessoa, String nome, String papel) {
			this.quem = quem;
			this.pessoa = pessoa;
			this.nome = nome;
			this.papel = papel;
		}
	}

	private static final Map<UUID, Sessao> ABERTAS = new HashMap<>();
	private static int passos;

	private Conversas() {
	}

	public static boolean ocupado(Entity e) {
		for (Sessao s : ABERTAS.values())
			if (s.quem == e || s.outro == e)
				return true;
		return false;
	}

	/** Começa a conversar com {@code e} (que é um {@link Falante}). Devolve false se não dá. */
	public static boolean abrir(Player jogador, Entity e) {
		if (!(e instanceof Falante f) || !(e.level() instanceof ServerLevel l) || f.pessoa() == null)
			return false;
		if (!Estados.encarnado(jogador)) {
			// Quem está na carne e não é médium não vê, não ouve e não sente um Espírito.
			jogador.sendOverlayMessage(Component.literal(f.pessoa().nome() + " não percebe você e segue o que estava fazendo.").withStyle(ChatFormatting.LIGHT_PURPLE));
			return false;
		}
		f.parar(jogador.position(), 70);
		Sons.conversa(e);
		if (!(jogador instanceof ServerPlayer sp))
			return true;
		if (ocupado(e) && (ABERTAS.get(sp.getUUID()) == null || ABERTAS.get(sp.getUUID()).quem != e)) {
			sp.sendOverlayMessage(Component.literal(f.pessoa().nome() + " está conversando com outra pessoa."));
			return true;
		}
		Entity outro = Rodas.outro(e);
		boolean briga = Rodas.atrito(e);
		Rodas.interromper(e);
		encerrar(sp);
		Pessoa p = f.pessoa();
		String chamado = e.hasCustomName() && p.funcao().isEmpty() ? e.getCustomName().getString() : p.nomeCompleto();
		Caderno.de(sp).anotar(p, chamado, e.position(), Cidades.dia(l));
		Caderno.guardar(sp);
		if (outro instanceof Falante o && !ocupado(outro) && !p.crianca() && !o.pessoa().crianca()) {
			Sessao s = new Sessao(e, p, chamado, p.trabalho());
			s.outro = outro;
			o.parar(e.position(), 70);
			Caderno.de(sp).anotar(o.pessoa(), o.pessoa().nomeCompleto(), outro.position(), Cidades.dia(l));
			ABERTAS.put(sp.getUUID(), s);
			mostrar(sp, s, Tres.abrir(sp, e, p, o.pessoa(), briga));
			return true;
		}
		if (p.crianca()) {
			Vinculo v = sp.getData(RegistroConvivio.VINCULOS).de(p.id());
			roteiro(sp, e, p, p.idade() + " anos", () -> Criancas.abrir(sp, p, e.position(), v));
			return true;
		}
		Vinculo.Todos todos = sp.getData(RegistroConvivio.VINCULOS);
		Dialogo.Efeitos efeitos = new Dialogo.Efeitos() {
			@Override
			public void noticia(String texto) {
				Cidades.noticiar(l, e.position(), texto);
			}

			@Override
			public void bomAto(String motivo) {
				if (Moralidade.pronto(sp, "convivio_bem", 6000))
					Moralidade.ganhoRotina(sp, 1, motivo);
			}

			@Override
			public void aspereza() {
				if (Moralidade.pronto(sp, "convivio_mal", 6000))
					Moralidade.alterar(sp, -1, "Palavra que machuca");
			}

			@Override
			public boolean darComida() {
				for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
					var item = sp.getInventory().getItem(i);
					if (item.has(net.minecraft.core.component.DataComponents.FOOD) && !item.is(net.minecraft.world.item.Items.ROTTEN_FLESH) && !item.is(net.minecraft.world.item.Items.POISONOUS_POTATO)
							&& !item.is(net.minecraft.world.item.Items.SPIDER_EYE)) {
						item.shrink(1);
						return true;
					}
				}
				return false;
			}

			@Override
			public String festa() {
				return net.mcreator.modespiritismominecraft.espiritismo.cidade.Festas.marcar(sp);
			}

			@Override
			public void conhecer(Pessoa o) {
				todos.de(o.id()).aproximar(12);
			}

			@Override
			public void presente() {
				net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.agradeceu(l, p.id(), sp.getUUID());
				sp.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroMoveis.FLOR_GRATIDAO.get()));
			}
		};
		Sessao s = new Sessao(e, p, chamado, p.trabalho());
		Assuntos assuntos = new Assuntos(sp, e.position(), p, todos.de(p.id()));
		s.humor = assuntos.humor.humor();
		Dialogo d = new Dialogo(p, todos.de(p.id()), momento(l, sp, e, p), efeitos, l.getRandom()).comMotivo(f.motivo(sp)).comExtras(assuntos);
		ABERTAS.put(sp.getUUID(), s);
		Dialogo.Quadro q = d.abrir();
		String sonho = net.mcreator.modespiritismominecraft.espiritismo.colonia.MensagensTerra.sonho(sp, p.id());
		if (sonho == null)
			sonho = net.mcreator.modespiritismominecraft.espiritismo.bonus.Usos.lembranca(sp, p.id());
		mostrar(sp, s, sonho == null ? q : new Dialogo.Quadro(sonho + " Mas me diga: como vão as coisas?", q.motivo(), q.confianca(), q.opcoes()));
		return true;
	}

	/** Conversa de uma cena (socorro, hospital, história): as falas vêm prontas de quem chama. Vale também para quem está em Espírito. */
	public static void roteiro(ServerPlayer sp, Entity e, Pessoa p, String papel, java.util.function.Supplier<Dialogo.Quadro> inicio) {
		if (ocupado(e)) {
			Sessao s = ABERTAS.get(sp.getUUID());
			if (s == null || s.quem != e) {
				sp.sendOverlayMessage(Component.literal(p.nome() + " está conversando com outra pessoa."));
				return;
			}
		}
		encerrar(sp);
		((Falante) e).parar(sp.position(), 70);
		Sons.conversa(e);
		Sessao s = new Sessao(e, p, p.nomeCompleto(), papel);
		ABERTAS.put(sp.getUUID(), s);
		mostrar(sp, s, inicio.get());
	}

	private static Dialogo.Momento momento(ServerLevel l, ServerPlayer sp, Entity e, Pessoa p) {
		long hora = Math.floorMod(l.getOverworldClockTime(), 24000L);
		String ola = hora < 6000 || hora >= 23000 ? "bom dia" : hora < 12000 ? "boa tarde" : "boa noite";
		return new Dialogo.Momento(Cidades.dia(l), ola, hora >= 12500 && hora < 23000, l.isRaining(), net.mcreator.modespiritismominecraft.espiritismo.populacao.PopulacaoApi.leu(sp, "o_livro_dos_espiritos"), Moralidade.get(sp),
				Cidades.conhecido(l, e.position(), p), Cidades.noticia(l, e.position(), l.getRandom(), p));
	}

	private static void mostrar(ServerPlayer sp, Sessao s, Dialogo.Quadro q) {
		s.quadro = q;
		s.passo = ++passos;
		s.ate = sp.level().getGameTime() + PACIENCIA;
		sp.setData(RegistroConvivio.VINCULOS, sp.getData(RegistroConvivio.VINCULOS));
		Caderno.guardar(sp);
		boolean vira = q.segundo() && s.outro != null;
		Pessoa quem = vira ? ((Falante) s.outro).pessoa() : null;
		PacotesGente.enviar(sp, new PacotesConvivio.Mostrar(vira ? s.outro.getId() : net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade.ve(sp, s.quem) ? s.quem.getId() : -1, s.passo, vira ? quem.nomeCompleto() : s.nome, vira ? quem.trabalho() : s.papel, q.confianca(), q.fala(), q.motivo(),
				q.opcoes().stream().map(o -> new PacotesConvivio.Escolha(o.atitude().ordinal(), o.texto(), o.chance())).toList(), s.outro == null ? -1 : vira ? s.quem.getId() : s.outro.getId(),
				s.humor == null ? "" : s.humor.rotulo, s.humor == null ? 0 : s.humor.cor));
		if (q.opcoes().isEmpty())
			encerrar(sp);
	}

	static void responder(ServerPlayer sp, int passo, int opcao) {
		Sessao s = ABERTAS.get(sp.getUUID());
		if (s == null || s.passo != passo)
			return; // resposta repetida ou de uma conversa que já acabou
		if (opcao < 0 || opcao >= s.quadro.opcoes().size() || !vale(sp, s)) {
			encerrar(sp);
			return;
		}
		Sons.conversa(s.quem);
		mostrar(sp, s, s.quadro.opcoes().get(opcao).fazer().get());
	}

	private static boolean vale(ServerPlayer sp, Sessao s) {
		return s.quem.isAlive() && s.quem.level() == sp.level() && sp.isAlive() && s.quem.distanceTo(sp) <= ALCANCE && sp.level().getGameTime() <= s.ate;
	}

	private static void encerrar(ServerPlayer sp) {
		Sessao s = ABERTAS.remove(sp.getUUID());
		if (s != null && s.quem instanceof Falante f && !s.quem.isRemoved())
			f.parar(sp.position(), 25); // um instante antes de seguir caminho
	}

	/** Chamado a cada 10 ticks por {@link Rodas}: segura quem conversa e encerra o que perdeu o sentido. */
	static void manter(ServerLevel l) {
		if (ABERTAS.isEmpty())
			return;
		for (ServerPlayer sp : List.copyOf(l.players())) {
			Sessao s = ABERTAS.get(sp.getUUID());
			if (s == null)
				continue;
			if (vale(sp, s)) {
				((Falante) s.quem).parar(sp.position(), 25);
				if (s.outro instanceof Falante o && !s.outro.isRemoved())
					o.parar(sp.position(), 25);
			} else {
				encerrar(sp);
				PacketDistributor.sendToPlayer(sp, new PacotesConvivio.Mostrar(s.quem.getId(), 0, s.nome, s.papel, 0, "", "", List.of(), -1, "", 0));
			}
		}
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer sp)
			encerrar(sp);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		ABERTAS.clear();
	}
}
