package net.mcreator.modespiritismominecraft.espiritismo.leis;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Recordacao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.vidas.Laco;
import net.mcreator.modespiritismominecraft.espiritismo.vidas.Reencontros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** As dez leis morais no dia a dia: quando uma situação aparece, o que se pode responder e o que vem depois. */
@EventBusSubscriber
public final class Leis {
	/** A mesma situação só volta, com outra pessoa, depois de tantos dias. */
	private static final int REPETE = 15;
	/** Quantas vezes alguém magoado ainda procura o jogador, e de quantos em quantos dias. */
	private static final int PROCURA = 3, DIAS_PROCURA = 3;
	private static final Map<UUID, Long> PROXIMA = new HashMap<>();

	private Leis() {
	}

	// ================================================================ Quem é quem

	private static String visual(String[] v, long id) {
		return v[(int) Math.floorMod(id * 31 + (id >>> 17), (long) v.length)];
	}

	/** Quem chama: a mesma pessoa sempre que o id for o mesmo. */
	public static Pessoa pessoa(Situacao s, long id) {
		Pessoa p = Pessoa.de(id, visual(s.visuais, id));
		return s.papel.isEmpty() ? p : p.naFuncao(s.papel);
	}

	/** A segunda pessoa da cena (null se não há): também sai do id, e nunca tem o mesmo nome da primeira. */
	public static Pessoa outra(Situacao s, long id) {
		if (s.outros.length == 0)
			return null;
		Pessoa a = pessoa(s, id);
		for (long k = 1;; k++) {
			long o = id + k * 7_919;
			Pessoa b = Pessoa.de(o, visual(s.outros, o));
			if (!b.nome().equals(a.nome()) && !b.visual().equals(a.visual()))
				return b;
		}
	}

	private static String dizer(Situacao s, long id, String modelo) {
		Pessoa a = pessoa(s, id), b = outra(s, id);
		return a.falar(modelo, b == null ? a : b);
	}

	/** Um texto da situação com os nomes de quem a viveu. */
	static String texto(CadernoLeis.Vivida v, String modelo) {
		return dizer(v.qual(), v.pessoa(), modelo);
	}

	// ================================================================ A situação

	/** Arma a cena de {@code s}; false se não há lugar por perto. */
	public static boolean comecar(ServerPlayer p, Situacao s, boolean longe) {
		long id = p.getRandom().nextLong() >>> 8;
		Cenario[] c = new Cenario[1];
		c[0] = Cenario.montar(p, pessoa(s, id), outra(s, id), s.pecas, dizer(s, id, s.chamado), longe, sp -> Conversas.roteiro(sp, c[0].principal(), pessoa(s, id), pessoa(s, id).trabalho(), () -> abertura(sp, c[0], s, id, false, "")));
		return c[0] != null;
	}

	static Quadro abertura(ServerPlayer p, Cenario c, Situacao s, long id, boolean soube, String aviso) {
		if (c != null && c.feito())
			return new Quadro("Foi bom falar com você. Vou indo.", "", 0, List.of());
		List<Opcao> l = new ArrayList<>();
		for (Situacao.Caminho k : s.caminhos)
			l.add(new Opcao(k.tom, dizer(s, id, k.texto) + (k.custo > 0 ? " (" + Carteira.nome(k.custo) + ")" : ""), -1, () -> escolher(p, c, s, id, soube, k)));
		if (!soube)
			l.add(new Opcao(Atitude.CURIOSA, dizer(s, id, s.pergunta), -1, () -> abertura(p, c, s, id, true, "")));
		l.add(new Opcao(Atitude.SAIR, "Agora não posso.", -1, () -> new Quadro("Tudo bem. Fico mais um pouco por aqui.", "", 0, List.of())));
		return new Quadro(dizer(s, id, soube ? s.detalhe : s.abertura), aviso, 0, l);
	}

	private static Quadro escolher(ServerPlayer p, Cenario c, Situacao s, long id, boolean soube, Situacao.Caminho k) {
		if (k.custo > 0 && !Carteira.pagar(p, k.custo))
			return abertura(p, c, s, id, soube, "Faltam vinténs para isso: você tem " + Carteira.nome(Carteira.saldo(p)) + ".");
		if (k.paes > 0)
			p.getInventory().placeItemBackInInventory(new ItemStack(Items.BREAD, k.paes));
		int hoje = Cidades.dia(p.level());
		CadernoLeis.de(p).anotar(new CadernoLeis.Vivida(s.id, k.id, id, hoje, hoje + k.dias, CadernoLeis.ESPERA, 0));
		CadernoLeis.guardar(p);
		if (c != null) {
			if (k.agora != null)
				c.arrumar(k.agora);
			c.concluir();
		}
		// Sem dizer se foi bom ou ruim: isso aparece no reencontro.
		return new Quadro(dizer(s, id, k.resposta), "", 0, List.of());
	}

	// ================================================================ O depois

	/** O reencontro da vivida número {@code i}. */
	public static boolean voltar(ServerPlayer p, int i, boolean longe) {
		CadernoLeis.Vivida v = CadernoLeis.de(p).vividas.get(i);
		Situacao s = v.qual();
		Situacao.Caminho k = v.escolha();
		if (k == null)
			return false;
		Pessoa quem = pessoa(s, v.pessoa());
		// Quem foi embora magoado só aparece de novo se houver reparo.
		boolean com = !v.caminho().equals("acusar") && !v.caminho().equals("calar");
		Cenario[] c = new Cenario[1];
		c[0] = Cenario.montar(p, quem, com ? outra(s, v.pessoa()) : null, k.depois, texto(v, k.chamado), longe, sp -> Conversas.roteiro(sp, c[0].principal(), quem, quem.trabalho(), () -> desfecho(sp, c[0], v)));
		return c[0] != null;
	}

	static Quadro desfecho(ServerPlayer p, Cenario c, CadernoLeis.Vivida v) {
		CadernoLeis caderno = CadernoLeis.de(p);
		int i = caderno.vividas.indexOf(v);
		if (i < 0 || c != null && c.feito())
			return new Quadro("Foi bom conversar. Vou indo.", "", 0, List.of());
		Situacao s = v.qual();
		Situacao.Caminho k = v.escolha();
		int hoje = Cidades.dia(p.level());
		boolean fere = k.temReparo(), procura = k.machuca() && v.vezes() + 1 < PROCURA;
		// Já vale como visto: se a conversa parar no meio, a pessoa não repete tudo na próxima esquina.
		CadernoLeis.Vivida visto = v.com(hoje + DIAS_PROCURA, procura ? CadernoLeis.ESPERA : k.machuca() ? CadernoLeis.FERIDA : CadernoLeis.VISTO, v.vezes() + 1);
		caderno.vividas.set(i, visto);
		CadernoLeis.guardar(p);
		if (c != null)
			c.concluir();
		if (v.vezes() == 0) {
			String nome = s.lei.titulo();
			if (k.moral > 0)
				Moralidade.ganhoRotina(p, k.moral, nome);
			else if (k.moral < 0)
				Moralidade.alterar(p, k.moral, nome);
			if (k.premio != null)
				p.getInventory().placeItemBackInInventory(new ItemStack(k.premio));
		}
		List<Opcao> l = new ArrayList<>();
		if (fere)
			l.add(new Opcao(Atitude.SINCERA, texto(v, k.reparo), -1, () -> reparar(p, c, visto)));
		l.add(new Opcao(Atitude.SAIR, fere && k.machuca() ? "Agora não sei o que dizer." : texto(v, k.fecho), -1, () -> new Quadro(fere && k.machuca() ? "Está bem. A gente se vê por aí." : "Até! Cuide-se.", "", 0, List.of())));
		return new Quadro((v.vezes() == 0 ? "" : "Sou eu de novo. Aquela conversa ficou comigo. ") + texto(v, k.desfecho), s.reflexao, 0, l);
	}

	private static Quadro reparar(ServerPlayer p, Cenario c, CadernoLeis.Vivida v) {
		Situacao.Caminho k = v.escolha();
		CadernoLeis caderno = CadernoLeis.de(p);
		int i = caderno.vividas.indexOf(v);
		if (i >= 0) {
			caderno.vividas.set(i, v.com(v.quando(), CadernoLeis.REPARADO, v.vezes()));
			CadernoLeis.guardar(p);
			Moralidade.ganhoRotina(p, 2, "Você procurou reparar");
			if (c != null) {
				c.arrumar(k.reparado);
				c.concluir();
			}
		}
		return new Quadro(texto(v, k.reparoResposta), "", 0, List.of());
	}

	// ================================================================ Quando acontece

	/** O jogador está na Terra, de pé e sem nada mais urgente. */
	public static boolean disponivel(ServerPlayer p) {
		ServerLevel l = p.level();
		long hora = Math.floorMod(l.getOverworldClockTime(), 24000L);
		return l.dimension() == Level.OVERWORLD && p.isAlive() && !p.isSpectator() && !p.isPassenger() && !p.isSleeping() && !p.isFallFlying() && hora < 12300 && !l.isThundering() && Estados.encarnado(p) && !Estados.noPlanoEspiritual(p)
				&& p.getData(RegistroDimensao.SONHO_FIM) == 0 && Cenario.de(p) == null && p.tickCount - p.getLastHurtByMobTimestamp() > 200 && l.canSeeSky(p.blockPosition());
	}

	/** Há gente por perto: cidade, vila ou a casa do jogador. */
	private static boolean habitado(ServerPlayer p) {
		if (Metropoles.em(p.level(), p.blockPosition()) != null || p.level().isVillage(p.blockPosition()))
			return true;
		var casa = p.getRespawnConfig();
		return casa != null && casa.respawnData().dimension() == p.level().dimension() && casa.respawnData().pos().closerThan(p.blockPosition(), 48);
	}

	/** A próxima situação: a lei menos vivida primeiro; nada que tenha acontecido há pouco. */
	static Situacao sortear(CadernoLeis c, int hoje, boolean habitado, RandomSource r) {
		int menos = Integer.MAX_VALUE;
		List<Situacao> v = new ArrayList<>();
		for (Situacao s : Situacoes.TODAS) {
			Integer u = c.ultima(s.id);
			if (!habitado && !s.campo || u != null && Math.abs(hoje - u) < REPETE)
				continue;
			int n = (int) c.vividas.stream().filter(x -> x.qual() != null && x.qual().lei == s.lei).count();
			if (n < menos) {
				menos = n;
				v.clear();
			}
			if (n == menos)
				v.add(s);
		}
		return v.isEmpty() ? null : v.get(r.nextInt(v.size()));
	}

	/** Procura algo para acontecer agora. */
	private static boolean tentar(ServerPlayer p) {
		CadernoLeis c = CadernoLeis.de(p);
		int hoje = Cidades.dia(p.level()), i = c.vencida(hoje);
		if (i >= 0)
			return voltar(p, i, false);
		if (habitado(p) && Reencontros.tentar(p))
			return true;
		if (!ConfigLeis.situacoes())
			return false;
		Situacao s = sortear(c, hoje, habitado(p), p.getRandom());
		return s != null && comecar(p, s, false);
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD || l.getGameTime() % 200 != 87)
			return;
		long agora = l.getGameTime();
		for (ServerPlayer p : List.copyOf(l.players())) {
			if (p.connection == null || p instanceof net.neoforged.neoforge.common.util.FakePlayer)
				continue;
			Long q = PROXIMA.get(p.getUUID());
			int entre = ConfigLeis.entre();
			if (q == null || q - agora > entre * 2L)
				PROXIMA.put(p.getUUID(), agora + Math.min(entre, 3600));
			else if (agora >= q && disponivel(p) && tentar(p))
				PROXIMA.put(p.getUUID(), agora + entre * 3 / 4 + l.getRandom().nextInt(entre / 2));
		}
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		PROXIMA.clear();
	}

	// ================================================================ Tela

	/** Monta a tela das leis para o jogador. */
	static List<PacotesLeis.Linha> montar(ServerPlayer p) {
		int hoje = Cidades.dia(p.level());
		List<PacotesLeis.Linha> v = new ArrayList<>();
		for (CadernoLeis.Vivida x : CadernoLeis.de(p).vividas.reversed()) {
			Situacao s = x.qual();
			Situacao.Caminho k = x.escolha();
			if (k == null)
				continue;
			List<String> t = new ArrayList<>();
			t.add(texto(x, k.resumo));
			if (x.vezes() > 0)
				t.add("Depois: " + texto(x, k.desfecho));
			if (x.estado() == CadernoLeis.REPARADO)
				t.add(texto(x, k.reparoResumo));
			int dias = hoje - x.dia();
			v.add(new PacotesLeis.Linha(s.lei.ordinal(), s.titulo, pessoa(s, x.pessoa()).visual(), dias <= 0 ? "hoje" : dias == 1 ? "ontem" : "há " + dias + " dias", x.vezes() == 0 ? CadernoLeis.ESPERA : x.estado() == CadernoLeis.ESPERA ? CadernoLeis.FERIDA : x.estado(), t,
					x.vezes() > 0 ? s.reflexao : ""));
		}
		return v;
	}

	public static void abrir(ServerPlayer p) {
		abrir(p, 0);
	}

	/** Abre a tela na aba dada: 0 leis, 1 vidas. */
	public static void abrir(ServerPlayer p, int aba) {
		Reencontros.enviar(p);
		PacotesLeis.enviar(p, new PacotesLeis.Tela(aba, montar(p)));
	}

	// ================================================================ O que vai para a vida seguinte

	/** Escolhas que feriram alguém e não foram reparadas: viram um laço por acertar. */
	public static List<Recordacao.Elo> marcas(ServerPlayer p) {
		List<Recordacao.Elo> l = new ArrayList<>();
		for (CadernoLeis.Vivida v : CadernoLeis.de(p).vividas) {
			Situacao.Caminho k = v.escolha();
			if (k == null || !k.machuca() || v.estado() == CadernoLeis.REPARADO)
				continue;
			Pessoa a = pessoa(v.qual(), v.pessoa());
			l.add(new Recordacao.Elo(a.id(), a, a.nomeCompleto(), v.situacao().equals("pao") ? Laco.DIVIDA : Laco.CONFLITO, texto(v, k.resumo), 50, false));
		}
		return l;
	}

	/** As últimas situações vividas, para o resumo da vida. */
	public static List<String> lembrancas(ServerPlayer p, int quantas) {
		return CadernoLeis.de(p).vividas.reversed().stream().filter(v -> v.escolha() != null).limit(quantas).map(v -> texto(v, v.estado() == CadernoLeis.REPARADO ? v.escolha().reparoResumo : v.escolha().resumo)).toList();
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("leis").executes(c -> {
			abrir(c.getSource().getPlayerOrException());
			return 1;
		}));
	}
}
