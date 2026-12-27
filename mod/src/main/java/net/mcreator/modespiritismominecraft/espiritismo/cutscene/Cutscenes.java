package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

/**
 * Cenas de câmera, do lado do servidor. Para outras áreas:
 * <ul>
 * <li>{@link #tocar(ServerPlayer, String)}: toca a cena se o jogador ainda não a viu (espera ele estar livre e em segurança);</li>
 * <li>{@link #reencontro(ServerPlayer, String, String, String)}: o reencontro, com o nome e a aparência do familiar;</li>
 * <li>{@link #emCena(ServerPlayer)}: o jogador está assistindo agora? (não o interrompa)</li>
 * </ul>
 * Enquanto assiste, o jogador não se move nem se machuca. Tudo aqui é por jogador: a cena de um não muda nada para os outros.
 */
public final class Cutscenes {
	/** Quanto um pedido espera o jogador ficar livre. */
	private static final int PRAZO_PEDIDO = 60 * 20;
	/** Tempo máximo de uma cena, com o carregamento: passou disso, o servidor encerra. */
	static final int PRAZO_CENA = 50 * 20;
	/** Quanto o servidor espera o cliente dizer que começou. */
	private static final int PRAZO_RESPOSTA = 35 * 20;
	/** Proteção que ainda vale logo depois da cena. */
	private static final int GRACA = 40;
	private static final int TENTATIVAS = 4;

	private record Volta(ResourceKey<Level> plano, Vec3 onde, float yaw, float pitch) {
	}

	private static final class Pedido {
		final Cutscene cena;
		final Ancoras.Dados extra;
		final boolean revendo;
		final @Nullable Volta volta;
		long desde, ate;
		int tentativas;

		Pedido(Cutscene cena, Ancoras.Dados extra, boolean revendo, @Nullable Volta volta, long agora, int espera) {
			this.cena = cena;
			this.extra = extra;
			this.revendo = revendo;
			this.volta = volta;
			desde = agora + espera;
			ate = desde + PRAZO_PEDIDO;
		}
	}

	private static final class Sessao {
		final int id;
		final Pedido pedido;
		boolean comecou;
		boolean montado;
		ResourceKey<Level> plano;
		Vec3 onde;
		long ate;

		Sessao(int id, Pedido pedido) {
			this.id = id;
			this.pedido = pedido;
		}
	}

	private static final Map<UUID, List<Pedido>> FILA = new HashMap<>();
	private static final Map<UUID, Sessao> SESSOES = new HashMap<>();
	private static final Map<UUID, Long> ULTIMA = new HashMap<>();
	private static int numero;

	private Cutscenes() {
	}

	// ================================================================ API

	/** Pede a cena, se for a primeira vez. Devolve false se ela já foi vista, já está na fila ou não existe. */
	public static boolean tocar(ServerPlayer p, String id) {
		Cutscene c = Cutscene.de(id);
		return c != null && tocar(p, c, Ancoras.Dados.NENHUM, 0);
	}

	/**
	 * O reencontro com alguém querido (só na primeira vez, em Nosso Lar).
	 *
	 * @param nome    como o jogador chama a pessoa: "Dona Lúcia", "Vovó"
	 * @param visual  skin de 64×64 no formato {@code namespace:textures/.../x.png}
	 * @param fala    o que ela diz, sem travessão
	 */
	public static boolean reencontro(ServerPlayer p, String nome, String visual, String fala) {
		return tocar(p, Cutscene.REENCONTRO, new Ancoras.Dados(List.of(), -1, nome + "|" + fala, visual), 0);
	}

	public static boolean emCena(ServerPlayer p) {
		Sessao s = SESSOES.get(p.getUUID());
		return s != null && s.comecou;
	}

	public static boolean jaViu(ServerPlayer p, Cutscene c) {
		return DadosNarrativa.de(p).tem(c.marca());
	}

	/** Para a Ferramenta do Desenvolvedor: esquece as cenas vistas. */
	public static void esquecer(ServerPlayer p) {
		for (Cutscene c : Cutscene.values())
			DadosNarrativa.desmarcar(p, c.marca());
		FILA.remove(p.getUUID());
	}

	// ================================================================ Fila

	static boolean tocar(ServerPlayer p, Cutscene c, Ancoras.Dados extra, int espera) {
		Sessao s = SESSOES.get(p.getUUID());
		if (jaViu(p, c) || s != null && s.pedido.cena == c)
			return false;
		List<Pedido> f = FILA.computeIfAbsent(p.getUUID(), u -> new ArrayList<>());
		for (Pedido x : f)
			if (x.cena == c)
				return false;
		return f.add(new Pedido(c, extra, false, null, agora(p), espera));
	}

	/** Há cena tocando ou esperando a vez? */
	static boolean ocupado(ServerPlayer p) {
		return SESSOES.containsKey(p.getUUID()) || !FILA.getOrDefault(p.getUUID(), List.of()).isEmpty();
	}

	/** Ticks desde o fim da última cena. */
	static long descanso(ServerPlayer p) {
		return agora(p) - ULTIMA.getOrDefault(p.getUUID(), -100_000L);
	}

	private static long agora(ServerPlayer p) {
		return p.level().getServer().getTickCount();
	}

	/** Pode parar para assistir: vivo, de pé (ou sentado num veículo), fora d'água e sem ninguém batendo nele. */
	static boolean livre(ServerPlayer p) {
		return p.isAlive() && !net.mcreator.modespiritismominecraft.espiritismo.viagem.Viagem.viajando(p) && !p.isSleeping() && !p.isSpectator() && !p.isUnderWater() && p.containerMenu == p.inventoryMenu && (p.onGround() || p.isPassenger() || p.isInWater() || p.getAbilities().flying) && p.getHealth() > 0
				&& (p.getLastDamageSource() == null || p.hurtTime == 0 && p.tickCount - p.getLastHurtByMobTimestamp() > 60);
	}

	static void tick(MinecraftServer server) {
		if (server.getTickCount() % 4 != 0)
			return;
		if (!SESSOES.isEmpty())
			for (var e : new ArrayList<>(SESSOES.entrySet())) {
				ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
				if (p == null)
					SESSOES.remove(e.getKey());
				else
					vigiar(p, e.getValue());
			}
		if (FILA.isEmpty())
			return;
		for (UUID u : new ArrayList<>(FILA.keySet())) {
			ServerPlayer p = server.getPlayerList().getPlayer(u);
			List<Pedido> f = FILA.get(u);
			if (p != null)
				f.removeIf(x -> agora(p) > x.ate);
			if (p == null || f.isEmpty()) {
				FILA.remove(u);
				continue;
			}
			if (SESSOES.containsKey(u) || !livre(p))
				continue;
			Pedido x = f.stream().filter(y -> agora(p) >= y.desde && y.cena.plano == p.level().dimension()).findFirst().orElse(null);
			if (x != null) {
				f.remove(x);
				enviar(p, x);
			}
		}
	}

	private static boolean enviar(ServerPlayer p, Pedido x) {
		Ancoras.Dados d = Ancoras.reunir(p, x.cena, x.extra);
		if (d == null) {
			voltar(p, x.volta);
			return false;
		}
		Sessao s = new Sessao(++numero, x);
		if (!manda(p, new PacotesCutscene.Tocar(s.id, x.cena.id(), x.revendo, d.pontos(), d.entidade(), d.a(), d.b()))) { // jogador de teste ou sem o mod
			voltar(p, x.volta);
			return false;
		}
		abrir(p, s);
		return true;
	}

	private static void abrir(ServerPlayer p, Sessao s) {
		s.ate = agora(p) + PRAZO_RESPOSTA;
		SESSOES.put(p.getUUID(), s);
	}

	private static boolean manda(ServerPlayer p, CustomPacketPayload m) {
		if (p.connection == null || !p.connection.hasChannel(m))
			return false;
		PacketDistributor.sendToPlayer(p, m);
		return true;
	}

	/** Só para os testes, em que não há cliente: a sessão que o envio abriria. Devolve o número dela. */
	static int abrirParaTeste(ServerPlayer p, Cutscene c, boolean comVolta) {
		Sessao s = new Sessao(++numero, new Pedido(c, Ancoras.Dados.NENHUM, comVolta, comVolta ? aqui(p) : null, agora(p), 0));
		abrir(p, s);
		return s.id;
	}

	// ================================================================ Sessão

	static void aviso(ServerPlayer p, int sessao, int oQue) {
		Sessao s = SESSOES.get(p.getUUID());
		if (s == null || s.id != sessao)
			return;
		switch (oQue) {
			case PacotesCutscene.COMECOU -> {
				if (s.comecou)
					return;
				s.comecou = true;
				s.montado = p.isPassenger();
				s.plano = p.level().dimension();
				s.onde = p.position();
				s.ate = agora(p) + PRAZO_CENA;
				p.setDeltaMovement(Vec3.ZERO);
				DadosNarrativa.marcar(p, s.pedido.cena.marca());
				acalmar(p);
			}
			case PacotesCutscene.OCUPADO -> {
				SESSOES.remove(p.getUUID());
				if (s.pedido.volta == null && ++s.pedido.tentativas < TENTATIVAS) {
					s.pedido.desde = agora(p) + 40;
					s.pedido.ate = s.pedido.desde + PRAZO_PEDIDO;
					FILA.computeIfAbsent(p.getUUID(), u -> new ArrayList<>()).add(s.pedido);
				} else
					voltar(p, s.pedido.volta);
			}
			default -> {
				if (oQue == PacotesCutscene.DESLIGADA)
					DadosNarrativa.marcar(p, s.pedido.cena.marca());
				encerrar(p, false);
			}
		}
	}

	private static void vigiar(ServerPlayer p, Sessao s) {
		boolean saiu = s.comecou && (!p.isAlive() || p.level().dimension() != s.plano || s.montado != p.isPassenger() || !s.montado && p.position().distanceTo(s.onde) > 6);
		if (saiu || agora(p) > s.ate)
			encerrar(p, true);
		else if (s.comecou && p.tickCount % 20 < 4)
			acalmar(p);
	}

	/** Fim, seja qual for o motivo. Pode ser chamado mais de uma vez. */
	static void encerrar(ServerPlayer p, boolean avisar) {
		Sessao s = SESSOES.remove(p.getUUID());
		if (s == null)
			return;
		ULTIMA.put(p.getUUID(), agora(p));
		if (avisar)
			manda(p, new PacotesCutscene.Parar(s.id));
		if (p.isAlive() && (!s.comecou || p.level().dimension() == s.plano))
			voltar(p, s.pedido.volta);
	}

	/** Quem perseguia o jogador desiste enquanto ele assiste. */
	private static void acalmar(ServerPlayer p) {
		for (Mob m : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20), x -> x.getTarget() == p))
			m.setTarget(null);
	}

	static boolean protegido(ServerPlayer p) {
		return emCena(p) || descanso(p) < GRACA;
	}

	static void morreu(ServerPlayer p) {
		encerrar(p, true);
	}

	/** Ao sair do jogo no meio de uma cena revista, o jogador fica salvo onde estava antes. */
	static void saiu(ServerPlayer p) {
		Sessao s = SESSOES.remove(p.getUUID());
		Volta v = s == null ? null : s.pedido.volta;
		if (v != null && p.level().dimension() == v.plano())
			p.snapTo(v.onde(), v.yaw(), v.pitch());
		FILA.remove(p.getUUID());
		ULTIMA.remove(p.getUUID());
	}

	static void limpar() {
		FILA.clear();
		SESSOES.clear();
		ULTIMA.clear();
	}

	// ================================================================ Rever

	private static Volta aqui(ServerPlayer p) {
		return new Volta(p.level().dimension(), p.position(), p.getYRot(), p.getXRot());
	}

	private static void voltar(ServerPlayer p, @Nullable Volta v) {
		if (v == null || p.level().dimension() != v.plano())
			return;
		p.teleportTo(p.level(), v.onde().x, v.onde().y, v.onde().z, Set.of(), v.yaw(), v.pitch(), true);
		p.resetFallDistance();
	}

	static void abrirLista(ServerPlayer p) {
		List<PacotesCutscene.Linha> l = new ArrayList<>();
		for (Cutscene c : Cutscene.values())
			l.add(new PacotesCutscene.Linha(c.id(), jaViu(p, c), Ancoras.impede(p, c)));
		manda(p, new PacotesCutscene.Lista(l));
	}

	/** Rever uma cena já vista. Se ela é de outro canto do mesmo plano, o jogador vai até lá e volta no fim. */
	static boolean rever(ServerPlayer p, String id) {
		Cutscene c = Cutscene.de(id);
		return c != null && jaViu(p, c) && forcar(p, c);
	}

	/** Toca agora, já vista ou não; false se não dá aqui e agora. */
	public static boolean forcar(ServerPlayer p, Cutscene c) {
		if (SESSOES.containsKey(p.getUUID()) || !livre(p) || !Ancoras.impede(p, c).isEmpty())
			return false;
		Volta v = null;
		Vec3 onde = p.isPassenger() ? null : Ancoras.lugar(p, c);
		if (onde != null) {
			v = aqui(p);
			ServerLevel l = p.level();
			p.teleportTo(l, onde.x, onde.y, onde.z, Set.of(), p.getYRot(), 0F, true);
		}
		return enviar(p, new Pedido(c, c == Cutscene.REENCONTRO ? Gatilhos.familiar(p) : Ancoras.Dados.NENHUM, true, v, agora(p), 0));
	}
}
