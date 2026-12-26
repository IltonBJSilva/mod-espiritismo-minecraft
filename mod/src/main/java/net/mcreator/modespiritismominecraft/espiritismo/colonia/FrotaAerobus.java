package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Quantos aeróbus existem, para onde vão e quem viaja neles.
 * <ul>
 * <li>No máximo {@link #MAX} por nível; só existem perto de jogadores e nunca são salvos. Ao recarregar o mundo a
 * frota renasce do zero: não há como duplicar.</li>
 * <li>Circulam sempre pelas linhas ({@link LayoutColonia#linhasAerobus()}), com passageiros leves.</li>
 * <li>Quem embarca tem uma passagem ({@link #VIAGENS}): se por qualquer motivo deixar de estar no carro antes da hora,
 * é posto em segurança na estação de destino. A passagem também fica gravada no jogador, para o caso de o jogo fechar
 * no meio da viagem.</li>
 * </ul>
 */
public final class FrotaAerobus {
	public static final int MAX = 4, MAX_PONTOS = 6;
	/** Marca de quem já viajou (missão "Viajar de aeróbus"). */
	public static final String MARCA_VIAGEM = "aerobus:viagem";
	private static final String MARCA_DICA = "aerobus:dica", PASSAGEM = "aerobus:destino";
	private static final int PRAZO_ESPERA = 20 * 20;

	private record Pedido(ServerLevel level, Map<String, Long> pontos, String origem, String destino, long prazo) {
	}

	private record Viagem(ServerLevel level, Map<String, Long> pontos, String destino, long prazo) {
	}

	private static final Map<ServerLevel, List<AerobusEntity>> CARROS = new HashMap<>();
	private static final Map<ServerLevel, List<PontoAerobusEntity>> PONTOS = new HashMap<>();
	private static final Map<UUID, Pedido> PEDIDOS = new HashMap<>();
	private static final Map<UUID, Viagem> VIAGENS = new HashMap<>();
	private static final Map<UUID, String> PERTO = new HashMap<>();

	private FrotaAerobus() {
	}

	static void limpar() {
		CARROS.clear();
		PONTOS.clear();
		PEDIDOS.clear();
		VIAGENS.clear();
		PERTO.clear();
	}

	// ================================================================ Consulta

	public static List<AerobusEntity> veiculos(ServerLevel level) {
		return vivos(CARROS, level);
	}

	public static List<PontoAerobusEntity> pontosDeEspera(ServerLevel level) {
		return vivos(PONTOS, level);
	}

	/** Contagem própria: a busca do Minecraft não enxerga, por alguns ticks, o que surge num chunk recém-carregado. */
	private static <T extends Entity> List<T> vivos(Map<ServerLevel, List<T>> onde, ServerLevel level) {
		List<T> l = onde.get(level);
		if (l == null)
			return new ArrayList<>();
		l.removeIf(Entity::isRemoved);
		return new ArrayList<>(l);
	}

	public static PontoAerobusEntity ponto(ServerLevel level, Map<String, Long> pontos, String estacao) {
		for (PontoAerobusEntity p : pontosDeEspera(level))
			if (estacao.equals(p.estacao()))
				return p;
		return null;
	}

	/** O carro parado na estação ou, se não houver, um a caminho dela. */
	private static AerobusEntity daEstacao(ServerLevel level, String estacao) {
		AerobusEntity vindo = null;
		for (AerobusEntity v : veiculos(level)) {
			if (estacao.equals(v.estacao()))
				return v;
			if (estacao.equals(v.destino()) && (vindo == null || v.voo().falta() < vindo.voo().falta()))
				vindo = v;
		}
		return vindo;
	}

	/** Outro carro está na estação (ou descendo nela)? Pede que ele siga viagem. */
	static boolean ocupada(AerobusEntity eu, ServerLevel level, String estacao) {
		boolean sim = false;
		for (AerobusEntity v : veiculos(level)) {
			if (v == eu)
				continue;
			boolean parado = estacao.equals(v.estacao());
			if (parado)
				v.sairLogo();
			sim |= parado || estacao.equals(v.destino()) && v.voo().falta() < 20 || estacao.equals(v.origem()) && v.voo() != null && v.voo().indice() < 16;
		}
		return sim;
	}

	public static boolean viajando(ServerPlayer p) {
		return VIAGENS.containsKey(p.getUUID()) || PEDIDOS.containsKey(p.getUUID());
	}

	static boolean emVoo(ServerPlayer p) {
		return VIAGENS.containsKey(p.getUUID());
	}

	static void cancelarPedido(ServerPlayer p) {
		PEDIDOS.remove(p.getUUID());
	}

	private static BlockPos atril(Map<String, Long> pontos, String estacao) {
		return Aerobus.atrilDe(BlockPos.of(pontos.get(estacao)));
	}

	private static boolean carregada(ServerLevel level, BlockPos p) {
		return level.getChunkSource().getChunkNow(p.getX() >> 4, p.getZ() >> 4) != null;
	}

	/** Estação pronta para receber o carro (sem carregar chunks). Tira o carro de blocos dos mundos antigos. */
	private static boolean pronta(ServerLevel level, Map<String, Long> pontos, String estacao) {
		if (!pontos.containsKey(estacao) || !carregada(level, atril(pontos, estacao)) || !Aerobus.pronta(level, pontos, estacao))
			return false;
		Aerobus.removerCenario(level, atril(pontos, estacao));
		return true;
	}

	private static double dist2(BlockPos a, double x, double z) {
		return (a.getX() + 0.5 - x) * (a.getX() + 0.5 - x) + (a.getZ() + 0.5 - z) * (a.getZ() + 0.5 - z);
	}

	private static double maisPerto(List<BlockPos> jogadores, double x, double z) {
		double m = Double.MAX_VALUE;
		for (BlockPos j : jogadores)
			m = Math.min(m, dist2(j, x, z));
		return Math.sqrt(m);
	}

	// ================================================================ Criação

	/** Um carro novo desce do alto na estação. Devolve null se o limite foi atingido e nenhum carro vazio pode sair. */
	public static AerobusEntity chamar(ServerLevel level, Map<String, Long> pontos, String estacao) {
		AerobusEntity ja = daEstacao(level, estacao);
		if (ja != null && (ja.estacao() != null || ja.voo().fase() == VooAerobus.Fase.DESCENDO))
			return ja;
		BlockPos c = Aerobus.origem(pontos, estacao), a = atril(pontos, estacao);
		if (!abrirVaga(level, a))
			return null;
		VooAerobus v = VooAerobus.chegando(a.getX() - c.getX() + 0.5, a.getZ() - c.getZ() + 0.5, c.getX(), c.getZ(), c.getY());
		return criar(level, pontos, v, null, estacao);
	}

	/** Garante lugar para mais um: se a frota está completa, sai o carro sem jogadores mais distante. */
	private static boolean abrirVaga(ServerLevel level, BlockPos perto) {
		List<AerobusEntity> l = veiculos(level);
		if (l.size() < MAX)
			return true;
		return l.stream().filter(v -> !v.temJogador()).max(Comparator.comparingDouble(v -> dist2(perto, v.getX(), v.getZ()))).map(v -> {
			v.discard();
			return true;
		}).orElse(false);
	}

	private static AerobusEntity criar(ServerLevel level, Map<String, Long> pontos, VooAerobus voo, String origem, String destino) {
		AerobusEntity e = RegistroColonia.AEROBUS.get().create(level, EntitySpawnReason.EVENT);
		if (e == null)
			return null;
		e.iniciar(pontos, voo, origem, destino);
		String[] a = e.passageiros();
		RandomSource r = level.getRandom();
		int n = 2 + r.nextInt(3);
		for (int i = AerobusEntity.LUGARES - 1; i >= 2 && n > 0; i--)
			if (r.nextInt(3) > 0) {
				a[i] = PassageirosAerobus.nova(level, destino, r, a);
				n--;
			}
		e.passageiros(a);
		if (!level.addFreshEntity(e))
			return null;
		CARROS.computeIfAbsent(level, k -> new ArrayList<>()).add(e);
		return e;
	}

	// ================================================================ Circulação

	/** Próxima parada de um carro parado: o pedido de quem está a bordo ou, sem jogadores, a linha. */
	static String proxima(AerobusEntity v, ServerLevel level, Map<String, Long> pontos) {
		for (ServerPlayer p : v.jogadores()) {
			Viagem t = VIAGENS.get(p.getUUID());
			if (t != null && !t.destino().equals(v.estacao()))
				return t.destino();
		}
		if (v.temJogador())
			return null;
		List<String> l = vizinhas(v.estacao());
		// Segue adiante na linha; volta só quando não há outra saída livre.
		if (l.size() > 1)
			l.remove(v.origem());
		l.removeIf(id -> !pontos.containsKey(id) || carregada(level, atril(pontos, id)) && !Aerobus.pronta(level, pontos, id) || daEstacao(level, id) != null);
		return l.isEmpty() ? null : l.get(level.getRandom().nextInt(l.size()));
	}

	/**
	 * Paradas ligadas a esta: a anterior e a seguinte na linha e, para trocar de linha, a parada mais próxima de cada
	 * uma das outras linhas.
	 */
	public static List<String> vizinhas(String estacao) {
		List<String> r = new ArrayList<>();
		double[] c = RotaAerobus.centro(estacao);
		for (List<String> linha : LayoutColonia.linhasAerobus().values()) {
			int i = linha.indexOf(estacao), n = linha.size();
			if (i >= 0) {
				for (int d : new int[]{1, n - 1}) {
					String v = linha.get((i + d) % n);
					if (!v.equals(estacao) && !r.contains(v))
						r.add(v);
				}
			} else
				linha.stream().min(Comparator.comparingDouble(id -> {
					double[] o = RotaAerobus.centro(id);
					return Math.hypot(o[0] - c[0], o[1] - c[1]);
				})).filter(id -> !r.contains(id)).ifPresent(r::add);
		}
		return r;
	}

	/**
	 * Mantém a cidade viva em volta dos jogadores: tira os carros vazios que se afastaram, faz surgir outros vindo de
	 * longe e cuida de quem espera nos pontos. Pode ser chamado à vontade: nunca passa dos limites.
	 */
	public static void manter(ServerLevel level, Map<String, Long> pontos, List<BlockPos> jogadores, int alcance) {
		for (PontoAerobusEntity p : pontosDeEspera(level))
			if (maisPerto(jogadores, p.getX(), p.getZ()) > 80 || ponto(level, pontos, p.estacao()) != p)
				p.discard();
		for (AerobusEntity v : veiculos(level))
			// Longe demais, ou parado na borda do que o servidor simula: sai de cena.
			if (!v.temJogador() && (maisPerto(jogadores, v.getX(), v.getZ()) > alcance + 48 || !level.isPositionEntityTicking(v.blockPosition())))
				v.discard();
		if (jogadores.isEmpty())
			return;
		List<String> perto = new ArrayList<>();
		for (String id : LayoutColonia.destinosAerobus().keySet())
			if (pontos.containsKey(id)) {
				BlockPos a = atril(pontos, id);
				double d = maisPerto(jogadores, a.getX(), a.getZ());
				if (d > alcance || !pronta(level, pontos, id))
					continue;
				perto.add(id);
				if (d <= 56 && ponto(level, pontos, id) == null && pontosDeEspera(level).size() < MAX_PONTOS) {
					PontoAerobusEntity p = RegistroColonia.PONTO_AEROBUS.get().create(level, EntitySpawnReason.EVENT);
					if (p != null) {
						p.snapTo(a.getX() + 0.5, a.getY(), a.getZ() + 0.5, 0F, 0F);
						p.iniciar(level, id);
						if (level.addFreshEntity(p))
							PONTOS.computeIfAbsent(level, k -> new ArrayList<>()).add(p);
					}
				}
			}
		// Um carro novo por vez, para uma parada sem carro; há sempre um lugar de folga para quem chamar.
		if (veiculos(level).size() >= MAX - 1)
			return;
		perto.removeIf(id -> daEstacao(level, id) != null);
		if (perto.isEmpty())
			return;
		String para = perto.get(level.getRandom().nextInt(perto.size()));
		List<String> v = vizinhas(para);
		if (v.isEmpty())
			return;
		String de = v.get(level.getRandom().nextInt(v.size()));
		double[][] r = RotaAerobus.sePronta(de, para);
		if (r == null)
			return; // calculando; fica para a próxima vez
		BlockPos c = Aerobus.origem(pontos, para);
		// Entra na rota no ponto mais distante que ainda está carregado e dentro do alcance (fora da vista próxima).
		for (int i = 0; i < r[0].length - 30; i += 6) {
			double x = c.getX() + r[0][i], z = c.getZ() + r[1][i], d = maisPerto(jogadores, x, z);
			if (d <= alcance && carregada(level, BlockPos.containing(x, c.getY(), z))) {
				if (d >= Math.min(40, alcance / 2.0))
					criar(level, pontos, VooAerobus.emRota(r, i, c.getX(), c.getZ(), c.getY(), AerobusEntity.alturas(level)), de, para);
				return;
			}
		}
	}

	// ================================================================ Viagem do jogador

	/** Pede uma viagem voando. Devolve uma mensagem de erro, ou null se o pedido foi aceito. */
	public static String pedir(ServerPlayer p, ServerLevel level, Map<String, Long> pontos, String destino) {
		if (viajando(p))
			return "Você já está a caminho.";
		String erro = Aerobus.conferir(p, level, pontos, destino);
		if (erro != null)
			return erro;
		String aqui = Aerobus.estacaoProxima(pontos, p.blockPosition(), Aerobus.RAIO);
		Aerobus.removerCenario(level, atril(pontos, aqui));
		Aerobus.removerCenario(level, atril(pontos, destino));
		AerobusEntity v = daEstacao(level, aqui);
		if (v == null || v.cheio() || v.estacao() == null && !chegaLogo(v))
			v = chamar(level, pontos, aqui);
		if (v == null)
			return "Todos os aeróbus estão ocupados agora. Tente daqui a pouco ou use a viagem rápida.";
		PEDIDOS.put(p.getUUID(), new Pedido(level, pontos, aqui, destino, level.getGameTime() + PRAZO_ESPERA));
		if (!embarcar(p, PEDIDOS.get(p.getUUID())))
			p.sendOverlayMessage(Component.literal("O aeróbus está chegando. Espere aqui: você embarca sozinho.").withStyle(ChatFormatting.AQUA));
		return null;
	}

	private static boolean chegaLogo(AerobusEntity v) {
		return v.voo() != null && (v.voo().fase() == VooAerobus.Fase.DESCENDO || v.voo().fase() == VooAerobus.Fase.ALINHANDO || v.voo().falta() < 90);
	}

	private static boolean embarcar(ServerPlayer p, Pedido t) {
		AerobusEntity v = daEstacao(t.level(), t.origem());
		if (v == null || v.estacao() == null || v.cheio())
			return false;
		if (p.isPassenger())
			p.stopRiding();
		p.setShiftKeyDown(false);
		if (!p.startRiding(v, true, true))
			return false;
		PEDIDOS.remove(p.getUUID());
		RotaAerobus.sePronta(t.origem(), t.destino());
		double[] de = RotaAerobus.centro(t.origem()), para = RotaAerobus.centro(t.destino());
		double trecho = Math.abs(de[0] - para[0]) + Math.abs(de[1] - para[1]);
		VIAGENS.put(p.getUUID(), new Viagem(t.level(), t.pontos(), t.destino(), t.level().getGameTime() + 20 * 90 + (long) (trecho * 5)));
		DadosNarrativa.definir(p, PASSAGEM, t.pontos().get(t.destino()));
		v.apressar();
		p.sendSystemMessage(Component.literal("Aeróbus para " + LayoutColonia.destinosAerobus().get(t.destino()) + ". Aprecie a vista; para descer antes, aperte Shift: ele para na próxima estação do caminho.")
				.withStyle(ChatFormatting.AQUA));
		return true;
	}

	static void mudarDestino(ServerPlayer p, String estacao) {
		Viagem v = VIAGENS.get(p.getUUID());
		if (v != null && estacao != null) {
			VIAGENS.put(p.getUUID(), new Viagem(v.level(), v.pontos(), estacao, v.prazo()));
			DadosNarrativa.definir(p, PASSAGEM, v.pontos().get(estacao));
		}
	}

	/** O carro parou: descem os que vinham para cá (e quem estiver a bordo sem passagem). */
	static void desembarcar(AerobusEntity v, ServerLevel level, String estacao) {
		for (ServerPlayer p : v.jogadores()) {
			Viagem t = VIAGENS.get(p.getUUID());
			if (t == null || t.destino().equals(estacao))
				entregar(p, level, t == null ? null : t.pontos(), estacao);
		}
	}

	/** Encerra a viagem e deixa o jogador em pé, em segurança, na estação. */
	private static void entregar(ServerPlayer p, ServerLevel level, Map<String, Long> pontos, String estacao) {
		VIAGENS.remove(p.getUUID());
		DadosNarrativa.definir(p, PASSAGEM, 0);
		if (pontos == null) {
			p.stopRiding();
			return;
		}
		Aerobus.chegar(p, level, BlockPos.of(pontos.get(estacao)), LayoutColonia.destinosAerobus().get(estacao));
	}

	/** A cada tick: embarca quem espera e confere quem viaja. */
	static void tick(MinecraftServer server) {
		Iterator<Map.Entry<UUID, Pedido>> it = PEDIDOS.entrySet().iterator();
		List<Runnable> depois = new ArrayList<>();
		while (it.hasNext()) {
			var e = it.next();
			Pedido t = e.getValue();
			ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
			if (p == null || !p.isAlive() || p.level() != t.level() || !t.origem().equals(Aerobus.estacaoProxima(t.pontos(), p.blockPosition(), Aerobus.RAIO + 4))) {
				it.remove();
				if (p != null)
					p.sendOverlayMessage(Component.literal("Você se afastou da estação: o embarque foi cancelado.").withStyle(ChatFormatting.GRAY));
			} else if (t.level().getGameTime() > t.prazo()) {
				it.remove();
				depois.add(() -> Aerobus.embarcar(p, t.level(), t.pontos(), t.destino())); // não veio: segue pela viagem rápida
			} else
				depois.add(() -> embarcar(p, t));
		}
		for (var e : new ArrayList<>(VIAGENS.entrySet())) {
			Viagem t = e.getValue();
			ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
			if (p == null || !p.isAlive() || p.level() != t.level()) {
				VIAGENS.remove(e.getKey());
				if (p != null)
					DadosNarrativa.definir(p, PASSAGEM, 0);
			} else if (!(p.getVehicle() instanceof AerobusEntity) || t.level().getGameTime() > t.prazo())
				depois.add(() -> interrompida(p, t));
		}
		depois.forEach(Runnable::run);
		if (server.getTickCount() % 20 != 0)
			return;
		ServerLevel nl = server.getLevel(Planos.NOSSO_LAR);
		if (nl == null)
			return;
		Map<String, Long> pontos = Planos.pontos(nl);
		List<BlockPos> onde = new ArrayList<>();
		for (ServerPlayer p : nl.players())
			if (!p.isSpectator()) {
				onde.add(p.blockPosition());
				dica(p, nl, pontos);
			}
		int sim = (server.getPlayerList().getSimulationDistance() - 1) * 16;
		if (server.getTickCount() % 60 == 0 || onde.isEmpty())
			manter(nl, pontos, onde, Math.clamp(sim, 48, 144));
	}

	/** Saiu do carro antes da chegada: se ele estava parado na estação, desistiu; senão, vai em segurança ao destino. */
	private static void interrompida(ServerPlayer p, Viagem t) {
		String aqui = Aerobus.estacaoProxima(t.pontos(), p.blockPosition(), 5);
		if (!p.isPassenger() && aqui != null && Math.abs(BlockPos.of(t.pontos().get(aqui)).getY() - p.getY()) < 1.1) {
			VIAGENS.remove(p.getUUID());
			DadosNarrativa.definir(p, PASSAGEM, 0);
			return;
		}
		entregar(p, t.level(), t.pontos(), t.destino());
	}

	// ================================================================ Entrar, sair e dica

	/** Ao sair do jogo em viagem, o jogador já fica salvo na estação de destino. */
	static void saiu(ServerPlayer p) {
		PEDIDOS.remove(p.getUUID());
		PERTO.remove(p.getUUID());
		Viagem t = VIAGENS.remove(p.getUUID());
		if (t == null || p.level() != t.level())
			return;
		p.stopRiding();
		BlockPos b = BlockPos.of(t.pontos().get(t.destino()));
		p.snapTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 180F, 0F);
		p.resetFallDistance();
	}

	/** Passagem ainda aberta ao entrar (o jogo fechou de repente): termina a viagem. */
	static void entrou(ServerPlayer p) {
		long b = DadosNarrativa.valor(p, PASSAGEM, 0);
		if (b == 0)
			return;
		DadosNarrativa.definir(p, PASSAGEM, 0);
		if (p.level().dimension() == Planos.NOSSO_LAR)
			Aerobus.chegar(p, p.level(), BlockPos.of(b), "estação do aeróbus");
	}

	private static void dica(ServerPlayer p, ServerLevel level, Map<String, Long> pontos) {
		String perto = Aerobus.estacaoProxima(pontos, p.blockPosition(), Aerobus.RAIO);
		if (java.util.Objects.equals(perto, PERTO.get(p.getUUID())))
			return;
		if (perto == null) {
			PERTO.remove(p.getUUID());
			return;
		}
		PERTO.put(p.getUUID(), perto);
		if (viajando(p) || !Aerobus.pronta(level, pontos, perto))
			return;
		if (DadosNarrativa.marcar(p, MARCA_DICA))
			p.sendSystemMessage(Component.literal("✦ Estação do aeróbus. ").withStyle(ChatFormatting.GOLD).append(Component.literal(
					"Clique com o botão direito no atril (ou no próprio carro) e escolha para onde ir. O carro desce, você embarca e vê a viagem; [»] é a viagem rápida, sem o voo. Para descer antes, aperte Shift. (Nosso Lar, cap. 10)")
					.withStyle(ChatFormatting.YELLOW)));
		else
			p.sendOverlayMessage(Component.literal("Estação " + LayoutColonia.nomeCurto(perto) + ": clique no atril para viajar de aeróbus").withStyle(ChatFormatting.AQUA));
	}
}
