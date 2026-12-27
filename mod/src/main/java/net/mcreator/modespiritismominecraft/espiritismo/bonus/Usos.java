package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** A ficha de serviço aberta num quadro ou com um morador, o que se pede com ela, e o descanso. */
@EventBusSubscriber
public final class Usos {
	/** Valores do jogo, bem menores que os do livro (lá, uma casa custa trinta mil). */
	public static final int RESERVA = 2, LAR = 30, ENFEITE = 4, CARTA = 3;
	static final int TEXTO_DA_CARTA = 160;
	/** Lugares de descanso da cidade e o raio de cada um. */
	private static final Map<String, Integer> REPOUSO = Map.of("bosque", 40, "lago", 34, "jardins_de_cura", 28, "pavilhao_aguas", 12, "pavilhao_musica", 12, "pavilhao_cura", 12, "pavilhao_glicinias", 12, "campo_da_musica", 18);
	private static final int SEGUNDOS = 40;

	private record Aberta(Vec3 onde, long quando) {
	}

	private static final Map<UUID, Aberta> ABERTAS = new HashMap<>();
	/** Segundos de repouso já juntados e onde a pessoa estava. */
	private static final Map<UUID, Integer> REPOUSANDO = new HashMap<>();
	private static final Map<UUID, Vec3> PARADO = new HashMap<>();

	private Usos() {
	}

	// ================================================================ Ficha

	/** Abre a ficha para quem está diante de um quadro ou de um morador. */
	public static void abrir(ServerPlayer p, String aviso) {
		ABERTAS.put(p.getUUID(), new Aberta(p.position(), p.level().getGameTime()));
		PacotesBonus.enviar(p, PacotesBonus.FICHA, ficha(p, aviso));
	}

	static CompoundTag ficha(ServerPlayer p, String aviso) {
		CompoundTag t = new CompoundTag();
		DadosBonus d = DadosBonus.de(p);
		t.putString("aviso", aviso);
		t.putLong("horas", Bonus.total(p));
		t.putInt("saldo", Bonus.saldo(p));
		t.putInt("hoje", Bonus.hoje(p));
		t.putBoolean("cansado", Bonus.cansado(p));
		t.putBoolean("cheio", Bonus.cheio(p));
		t.putInt("dia", Bonus.dia(p));
		Turno s = Turno.de(p);
		t.putString("turno", s == null ? "" : s.nome());
		ListTag l = new ListTag();
		for (Tarefa f : Tarefa.values()) {
			CompoundTag c = new CompoundTag();
			c.putInt("vezes", d.n("v:" + f.name()));
			l.add(c);
		}
		t.put("tarefas", l);
		for (Horas.Servico x : Horas.Servico.values())
			t.putLong("s:" + x.name(), Horas.de(p, x));
		l = new ListTag();
		for (DadosBonus.Linha x : d.historico().reversed()) {
			CompoundTag c = new CompoundTag();
			c.putInt("dia", x.dia());
			c.putString("texto", x.texto());
			c.putInt("bonus", x.bonus());
			c.putInt("horas", x.horas());
			l.add(c);
		}
		t.put("historico", l);
		t.putInt("reserva", d.n("reserva"));
		t.putInt("interceder", Bonus.intercessoes(p));
		LarNaColonia.Lar lar = p.level().dimension() == Planos.NOSSO_LAR ? LarNaColonia.de(p) : null;
		t.putBoolean("lar", lar != null);
		t.putInt("enfeites", lar == null ? 0 : lar.enfeites());
		l = new ListTag();
		for (ServerPlayer o : p.level().getServer().getPlayerList().getPlayers())
			if (o != p && o.level().dimension() != Planos.NOSSO_LAR && l.size() < 4)
				l.add(pessoa("jogador:" + o.getUUID(), o.getGameProfile().name(), "Está na Terra agora"));
		List<Long> amigos = p.getData(RegistroConvivio.VINCULOS).amigos(10);
		for (int i = amigos.size() - 1; i >= 0 && l.size() < 12; i--) {
			Pessoa q = Pessoa.de(amigos.get(i));
			l.add(pessoa("amigo:" + q.id(), q.nomeCompleto(), q.trabalho()));
		}
		t.put("pessoas", l);
		return t;
	}

	private static CompoundTag pessoa(String chave, String nome, String sub) {
		CompoundTag c = new CompoundTag();
		c.putString("chave", chave);
		c.putString("nome", nome);
		c.putString("sub", sub);
		return c;
	}

	// ================================================================ Pedidos

	/** Tudo o que o cliente pede passa por aqui. Devolve true se foi atendido. */
	static boolean pedir(ServerPlayer p, int acao, String texto, int n) {
		if (!p.isAlive() || p.isSpectator())
			return false;
		switch (acao) { // o serviço em curso não depende do quadro
			case PacotesBonus.INTERAGIR:
				return Turno.interagir(p, n);
			case PacotesBonus.RESPONDER:
				return Turno.responder(p, n);
			case PacotesBonus.PARAR:
				Turno.encerrar(p, "Sem problema. O quadro continua no mesmo lugar.");
				return true;
			default:
		}
		Aberta a = ABERTAS.get(p.getUUID());
		if (a == null || a.onde.distanceTo(p.position()) > 10 || ColoniaApi.local(p.level(), "centro") == null)
			return false;
		String r = atender(p, acao, texto, n);
		if (r == null)
			return true; // a tela fecha e o resto acontece na cidade
		PacotesBonus.enviar(p, PacotesBonus.FICHA, ficha(p, r));
		return r.startsWith("✔");
	}

	private static String falta(ServerPlayer p, int quanto) {
		return "Faltam " + (quanto - Bonus.saldo(p)) + " bônus-hora. Um turno já ajuda.";
	}

	/** Devolve a resposta para a ficha (com ✔ se deu certo) ou null se a ficha deve fechar. */
	@Nullable
	private static String atender(ServerPlayer p, int acao, String texto, int n) {
		BlockPos centro = ColoniaApi.local(p.level(), "centro");
		switch (acao) {
			case PacotesBonus.COMECAR: {
				if (n < 0 || n >= Tarefa.values().length)
					return "";
				return comecar(p, centro, Tarefa.values()[n], texto.equals("mesmo assim"));
			}
			case PacotesBonus.RESERVAR: {
				DadosBonus d = DadosBonus.de(p);
				if (d.n("reserva") == 0) {
					if (!Bonus.usar(p, "Reserva no Campo da Música, para duas pessoas", RESERVA))
						return falta(p, RESERVA);
					d.somar("reserva", 1);
					d.salvar(p);
				}
				Turno.comecar(new Tarefas.Concerto(p, centro));
				return null;
			}
			case PacotesBonus.MORAR: {
				if (LarNaColonia.de(p) != null)
					return "Cada pessoa tem um lar só. O seu já espera por você.";
				if (Bonus.saldo(p) < LAR)
					return falta(p, LAR);
				if (!LarNaColonia.receber(p))
					return "Não há casa vaga agora. O pedido pode ser refeito quando quiser.";
				Bonus.usar(p, "Um lar em Nosso Lar", LAR);
				guiar(p);
				Sons.missaoConcluida(p);
				return "✔ A casa é sua! A seta mostra o caminho, e o seu nome está na entrada.";
			}
			case PacotesBonus.DECORAR: {
				LarNaColonia.Lar lar = LarNaColonia.de(p);
				if (lar == null || n < 0 || n >= LarNaColonia.Enfeite.values().length)
					return "";
				LarNaColonia.Enfeite e = LarNaColonia.Enfeite.values()[n];
				if (LarNaColonia.tem(lar, e))
					return "Isso já está na sua casa.";
				if (!Bonus.usar(p, "Para a casa: " + e.nome.toLowerCase(java.util.Locale.ROOT), ENFEITE))
					return falta(p, ENFEITE);
				LarNaColonia.enfeitar(p, e);
				LarNaColonia.arrumar(p.level(), p.blockPosition());
				return "✔ " + e.nome + ": já está a caminho da sua casa.";
			}
			case PacotesBonus.IR_PARA_CASA: {
				guiar(p);
				return LarNaColonia.de(p) == null ? "" : "✔ A seta mostra o caminho de casa.";
			}
			case PacotesBonus.INTERCEDER:
				return interceder(p, texto);
			case PacotesBonus.CARTA: {
				int i = texto.indexOf('\n');
				return i < 0 ? "" : carta(p, texto.substring(0, i), texto.substring(i + 1));
			}
			default:
				return "";
		}
	}

	private static void guiar(ServerPlayer p) {
		Vec3 o = LarNaColonia.porta(p);
		if (o != null)
			Objetivo.definir(p, BlockPos.containing(o));
	}

	/** Começa um serviço, ou diz com carinho por que não agora. */
	@Nullable
	static String comecar(ServerPlayer p, BlockPos centro, Tarefa t, boolean mesmoAssim) {
		if (!Estados.podeSocorrer(p))
			return Estados.MSG_PRECISA_CUIDADO;
		if (!mesmoAssim && Bonus.cheio(p))
			return "Doze horas já é muito. Amanhã o serviço continua aqui, e você também. (Se ajudar mesmo assim, a ficha não muda.)";
		if (!mesmoAssim && Bonus.cansado(p))
			return "Você já deu oito horas. Descanse num leito de luz, no Bosque ou em casa, e volte. (Se ajudar mesmo assim, a ficha não muda.)";
		Turno.comecar(Tarefas.criar(p, centro, t));
		return null;
	}

	static String interceder(ServerPlayer p, String quem) {
		if (Bonus.intercessoes(p) <= 0)
			return "Cada " + Bonus.POR_INTERCESSAO + " horas servidas abrem um pedido por outra pessoa. A prece simples é sempre livre.";
		DadosBonus d = DadosBonus.de(p);
		String nome;
		if (quem.equals("camaras")) {
			nome = "alguém nas Câmaras";
			d.somar("pediu_camaras", 1);
		} else {
			Long id = amigo(p, quem);
			if (id == null)
				return "Essa pessoa não está ao alcance agora.";
			nome = Pessoa.de(id).nome();
			d.cartas.put("i" + id, "");
			p.getData(RegistroConvivio.VINCULOS).de(id).aproximar(5);
			p.setData(RegistroConvivio.VINCULOS, p.getData(RegistroConvivio.VINCULOS));
		}
		d.somar("intercedeu", 1);
		d.anotar(Bonus.dia(p), "Pedido de auxílio por " + nome, 0, 0);
		d.salvar(p);
		Sons.prece(p);
		return quem.equals("camaras") ? "✔ O pedido foi aceito. Na próxima vigília, talvez alguém conte que sentiu." : "✔ Uma equipe vai acompanhar " + nome + " de perto. Nada foi descontado.";
	}

	@Nullable
	private static Long amigo(ServerPlayer p, String quem) {
		try {
			long id = quem.startsWith("amigo:") ? Long.parseLong(quem.substring(6)) : 0;
			return id != 0 && p.getData(RegistroConvivio.VINCULOS).amigos(10).contains(id) ? id : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	static String carta(ServerPlayer p, String quem, String texto) {
		String s = texto.replaceAll("[\\p{Cntrl}§]+", " ").strip();
		if (s.isEmpty())
			return "A carta está em branco.";
		if (s.length() > TEXTO_DA_CARTA)
			s = s.substring(0, TEXTO_DA_CARTA);
		ServerPlayer o = null;
		Long id = amigo(p, quem);
		if (id == null && quem.startsWith("jogador:"))
			try {
				o = p.level().getServer().getPlayerList().getPlayer(UUID.fromString(quem.substring(8)));
			} catch (IllegalArgumentException e) {
				return "Essa pessoa não está ao alcance agora.";
			}
		if (id == null && (o == null || o == p))
			return "Essa pessoa não está ao alcance agora.";
		String nome = id != null ? Pessoa.de(id).nome() : o.getGameProfile().name();
		if (!Bonus.usar(p, "Carta para " + nome, CARTA))
			return falta(p, CARTA);
		if (id != null) {
			DadosBonus d = DadosBonus.de(p);
			d.cartas.put("c" + id, s);
			d.salvar(p);
		} else {
			entregar(o, "Uma carta de " + p.getGameProfile().name(), s);
		}
		Sons.prece(p);
		return "✔ A carta seguiu para " + nome + ". Chega como sonho, sem dizer de quem veio.";
	}

	/** O que esta pessoa da Terra tem a contar por causa de uma carta ou de um pedido (uma vez só), ou null. */
	@Nullable
	public static String lembranca(ServerPlayer p, long pessoa) {
		DadosBonus d = DadosBonus.de(p);
		String c = d.cartas.remove("c" + pessoa), i = c == null ? d.cartas.remove("i" + pessoa) : null;
		if (c == null && i == null)
			return null;
		d.salvar(p);
		return c != null ? "Tive um sonho e acordei com esta frase na cabeça: \"" + c + "\" Não sei de onde tirei isso, mas me fez bem."
				: "Estes dias foram difíceis. Uma hora pensei: eu consigo, um passo de cada vez. E consegui.";
	}

	/**
	 * Leva palavras a outro jogador. Quem está no plano espiritual recebe na hora. O encarnado não percebe Espírito nenhum: no máximo
	 * acorda, na próxima noite bem dormida, com a frase na cabeça, sem saber de quem veio.
	 */
	public static void entregar(ServerPlayer o, String titulo, String texto) {
		if (Estados.noPlanoEspiritual(o)) {
			PacotesBonus.cartao(o, titulo, "\"" + texto + "\"");
			Sons.prece(o);
			return;
		}
		DadosBonus d = DadosBonus.de(o);
		d.cartas.put("sonho", texto);
		d.salvar(o);
	}

	/** A frase com que se acorda hoje (uma vez só), ou null. */
	@Nullable
	static String acordar(ServerPlayer p) {
		DadosBonus d = DadosBonus.de(p);
		String s = Estados.noPlanoEspiritual(p) ? null : d.cartas.remove("sonho");
		if (s != null)
			d.salvar(p);
		return s;
	}

	@SubscribeEvent
	public static void acordou(PlayerWakeUpEvent event) {
		// Só depois da noite inteira: quem se levanta no meio ainda não sonhou.
		if (event.getEntity() instanceof ServerPlayer p && !event.updateLevel() && !event.wakeImmediately()) {
			String s = acordar(p);
			if (s != null)
				PacotesBonus.cartao(p, "Você acordou com uma frase na cabeça", "\"" + s + "\"");
		}
	}

	// ================================================================ Tempo

	@SubscribeEvent
	public static void tick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer p))
			return;
		Turno.tick(p);
		if (p.level().dimension() != Planos.NOSSO_LAR)
			return;
		int k = p.tickCount + p.getId();
		if (k % 40 == 0) {
			AparelhosColonia.repor(p.level(), p.blockPosition());
			LarNaColonia.arrumar(p.level(), p.blockPosition());
		}
		if (k % 20 == 0)
			repousar(p, lugarDeRepouso(p));
	}

	private static boolean lugarDeRepouso(ServerPlayer p) {
		if (!Bonus.cansado(p))
			return false;
		if (LarNaColonia.emCasa(p))
			return true;
		for (var e : REPOUSO.entrySet()) {
			BlockPos o = ColoniaApi.local(p.level(), e.getKey());
			if (o != null && o.closerToCenterThan(p.position(), e.getValue()))
				return true;
		}
		return false;
	}

	/** Um segundo de sossego. Devolve true quando o descanso se completa. */
	static boolean repousar(ServerPlayer p, boolean lugar) {
		UUID u = p.getUUID();
		if (!lugar || !Bonus.cansado(p) || Turno.de(p) != null) {
			REPOUSANDO.remove(u);
			PARADO.remove(u);
			return false;
		}
		Vec3 antes = PARADO.put(u, p.position());
		if (antes == null || antes.distanceTo(p.position()) > 1.5) // passear devagar também serve; correr, não
			return false;
		int n = REPOUSANDO.merge(u, 1, Integer::sum);
		if (n < SEGUNDOS) {
			p.sendOverlayMessage(Component.literal("Descansando... " + n * 100 / SEGUNDOS + "%"));
			return false;
		}
		REPOUSANDO.remove(u);
		Bonus.descansar(p);
		Moralidade.alterarEnergia(p, 25);
		Sons.passe(p);
		PacotesBonus.cartao(p, "Descanso completo", "Você pode servir mais um pouco hoje, se quiser.");
		return true;
	}

	private static void esquecer(Player p) {
		if (p instanceof ServerPlayer s)
			Turno.encerrar(s, "");
		ABERTAS.remove(p.getUUID());
		REPOUSANDO.remove(p.getUUID());
		PARADO.remove(p.getUUID());
	}

	@SubscribeEvent
	public static void saiu(PlayerEvent.PlayerLoggedOutEvent event) {
		esquecer(event.getEntity());
	}

	@SubscribeEvent
	public static void mudou(PlayerEvent.PlayerChangedDimensionEvent event) {
		esquecer(event.getEntity());
	}

	@SubscribeEvent
	public static void parou(ServerStoppedEvent event) {
		ABERTAS.clear();
		REPOUSANDO.clear();
		PARADO.clear();
	}
}
