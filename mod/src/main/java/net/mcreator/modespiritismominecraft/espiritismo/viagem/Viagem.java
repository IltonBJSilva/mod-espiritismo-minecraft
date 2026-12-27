package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.seguranca.TeleporteSeguro;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Viagem de ônibus entre cidades. O ônibus de verdade vem à plataforma, leva os passageiros pela rua e some na estrada; dali em
 * diante a viagem é uma cena na janela, enquanto o servidor prepara a chegada em segundo plano (só o que há em volta da outra
 * rodoviária) e só então leva cada pessoa. {@link Bilhete#volta()} guarda sempre um lugar seguro para quem sair do mundo no meio.
 */
@EventBusSubscriber
public final class Viagem {
	/** Uma partida por minuto; o ônibus chega ao terminal no começo do ciclo. */
	public static final int INTERVALO = 1200;
	private static final int PARTE = 1000, RAIO_REGIOES = 2, ESPERA_MAXIMA = 1200, OPACA = 12;

	/** Serviços que obras, falta de luz ou outra área podem suspender. */
	public enum Servico {
		ONIBUS, METRO
	}

	private record Suspensao(long ate, String motivo) {
	}

	private static final class Passeio {
		final Terminal origem;
		final BlockPos volta;
		final int rx, rz;
		final List<UUID> bichos = new ArrayList<>();
		/** Tempo de jogo em que a cena começou, ou -1 a bordo do ônibus. */
		long inicio = -1;
		int duracao;
		boolean chegou, pular;

		Passeio(Terminal origem, BlockPos volta, int rx, int rz) {
			this.origem = origem;
			this.volta = volta;
			this.rx = rx;
			this.rz = rz;
		}
	}

	private static final Map<UUID, Passeio> PASSEIOS = new HashMap<>();
	private static final Map<String, Suspensao> SUSPENSOS = new HashMap<>();

	private Viagem() {
	}

	// ================================================================ Para as outras áreas

	/**
	 * Suspende o ônibus ou o metrô da cidade da região (rx, rz) por {@code ticks}; quem já está viajando chega normalmente.
	 *
	 * @param motivo frase curta mostrada no painel, ex.: "Falta de luz na região."
	 */
	public static void suspender(ServerLevel l, int rx, int rz, Servico s, int ticks, String motivo) {
		SUSPENSOS.put(s + ":" + rx + ":" + rz, new Suspensao(l.getGameTime() + ticks, motivo));
	}

	public static void retomar(int rx, int rz, Servico s) {
		SUSPENSOS.remove(s + ":" + rx + ":" + rz);
	}

	/** Motivo da suspensão, ou "" se está funcionando. */
	public static String suspenso(ServerLevel l, int rx, int rz, Servico s) {
		Suspensao x = SUSPENSOS.get(s + ":" + rx + ":" + rz);
		return x == null || l.getGameTime() > x.ate ? "" : x.motivo;
	}

	/** Está num veículo da viagem ou na cena da estrada? */
	public static boolean viajando(ServerPlayer p) {
		return p.getData(RegistroViagem.BILHETE).viajando();
	}

	public static Bilhete bilhete(ServerPlayer p) {
		return p.getData(RegistroViagem.BILHETE);
	}

	static void bilhete(ServerPlayer p, Bilhete b) {
		p.setData(RegistroViagem.BILHETE, b);
	}

	// ================================================================ Horário e ônibus

	/** Próxima partida, em tempo de jogo. */
	public static long proxima(long agora) {
		return agora + INTERVALO - Math.floorMod(agora - PARTE, (long) INTERVALO);
	}

	public static @Nullable RodoviarioEntity noTerminal(ServerLevel l, Terminal t) {
		for (RodoviarioEntity o : l.getEntitiesOfClass(RodoviarioEntity.class, new AABB(BlockPos.containing(t.parada())).inflate(64, 20, 64), o -> o.terminal() == t && o.fase().ordinal() < RodoviarioEntity.Fase.SAINDO.ordinal()))
			return o;
		return null;
	}

	/** O ônibus deste terminal, criando um se for preciso. null se a pista está bloqueada ou fora da área ativa. */
	public static @Nullable RodoviarioEntity chamar(ServerLevel l, Terminal t, boolean parado) {
		RodoviarioEntity o = noTerminal(l, t);
		if (o != null)
			return o;
		if (!l.isPositionEntityTicking(BlockPos.containing(t.chegada[0])) || !l.isPositionEntityTicking(BlockPos.containing(t.saida[t.saida.length - 1])) || !t.pistaLivre(l))
			return null;
		o = new RodoviarioEntity(RegistroViagem.RODOVIARIO.get(), l);
		long parte = parado ? l.getGameTime() + 300 : proxima(l.getGameTime());
		o.preparar(t, parte - l.getGameTime() < 300 ? parte + INTERVALO : parte, parado);
		return l.addFreshEntity(o) ? o : null;
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l))
			return;
		if (!PASSEIOS.isEmpty())
			for (ServerPlayer p : List.copyOf(l.players())) {
				Passeio v = PASSEIOS.get(p.getUUID());
				if (v != null)
					seguir(l, p, v);
			}
		if (l.getGameTime() % 20 != 11)
			return;
		Set<Terminal> vistos = new java.util.HashSet<>();
		for (ServerPlayer p : l.players()) {
			Terminal t = Terminal.em(l, p.getX(), p.getZ());
			if (t == null || t.distancia(p.getX(), p.getZ()) > 80 || Math.abs(p.getY() - t.y) > 40 || !vistos.add(t))
				continue;
			montar(l, t);
			if (Math.floorMod(l.getGameTime() - PARTE, (long) INTERVALO) < 700 && suspenso(l, t.cidade.rx(), t.cidade.rz(), Servico.ONIBUS).isEmpty())
				chamar(l, t, false);
		}
	}

	/** Põe o painel de partidas, uma vez só por rodoviária e apenas onde há lugar. */
	static boolean montar(ServerLevel l, Terminal t) {
		List<Long> prontos = l.getData(RegistroViagem.PAINEIS);
		List<BlockPos> lugares = t.paineis();
		if (prontos.contains(t.chave()) || lugares.stream().anyMatch(b -> !l.isLoaded(b)))
			return false;
		boolean pos = false;
		for (BlockPos b : lugares)
			if (l.getBlockState(b.below()).isSolid() && l.getBlockState(b).isAir() && l.getBlockState(b.above()).isAir()) {
				BlockState s = RegistroViagem.PAINEL_PARTIDAS.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, t.frente());
				pos = l.setBlock(b, s, Block.UPDATE_ALL);
				break;
			}
		List<Long> novos = new ArrayList<>(prontos);
		novos.add(t.chave());
		l.setData(RegistroViagem.PAINEIS, novos);
		return pos;
	}

	// ================================================================ Painel e passagem

	public static int preco(double distancia) {
		return 5 + (int) (distancia / 400);
	}

	public static void abrirPainel(ServerPlayer p, BlockPos pos) {
		Terminal t = Terminal.em(p.level(), pos.getX(), pos.getZ());
		if (t == null || t.distancia(pos.getX(), pos.getZ()) > 80)
			RodoviarioEntity.aviso(p, "O painel só mostra partidas na rodoviária de uma cidade.");
		else
			abrirPainel(p, t);
	}

	/** Procura as cidades em segundo plano (a primeira vez pede contas de relevo) e então mostra o quadro. */
	static void abrirPainel(ServerPlayer p, Terminal t) {
		ServerLevel l = p.level();
		Malha m = Metropoles.malha(l);
		Vec3 aqui = t.parada();
		CompletableFuture.supplyAsync(() -> m == null ? List.<Malha.Cidade>of() : m.perto(aqui.x, aqui.z, RAIO_REGIOES), net.minecraft.util.Util.backgroundExecutor()).thenAcceptAsync(c -> {
			if (!p.isRemoved() && p.level() == l)
				mandar(p, quadro(p, t, c));
		}, l.getServer());
	}

	static Partidas quadro(ServerPlayer p, Terminal t, List<Malha.Cidade> cidades) {
		ServerLevel l = p.level();
		List<Destino> d = new ArrayList<>();
		for (Malha.Cidade c : cidades) {
			if (c.rx() == t.cidade.rx() && c.rz() == t.cidade.rz())
				continue;
			boolean conhecida = DadosNarrativa.tem(p, "metro:" + c.rx() + ":" + c.rz());
			int dist = distancia(t.cidade, c);
			d.add(new Destino(c.nome(), c.rx(), c.rz(), dist, preco(dist), conhecida, c.metropole(), rumo(c.x() - t.cidade.x(), c.z() - t.cidade.z())));
		}
		d.sort(Comparator.comparingInt(Destino::distancia));
		List<Destino> mostra = new ArrayList<>();
		for (Destino x : d)
			if (x.conhecida || mostra.size() < 12)
				mostra.add(x);
		RodoviarioEntity o = noTerminal(l, t);
		Bilhete b = bilhete(p);
		return new Partidas(t.cidade.nome(), t.cidade.rx(), t.cidade.rz(), o != null ? o.partida() : proxima(l.getGameTime()), o != null && o.fase() == RodoviarioEntity.Fase.PARADO,
				suspenso(l, t.cidade.rx(), t.cidade.rz(), Servico.ONIBUS), b.nome(), b.rx(), b.rz(), mostra);
	}

	static int distancia(Malha.Cidade a, Malha.Cidade b) {
		return (int) Math.hypot(a.x() - b.x(), a.z() - b.z());
	}

	static String rumo(double dx, double dz) {
		return new String[]{"sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste", "leste", "sudeste"}[Math.floorMod(Math.round((float) (Mth.atan2(-dx, dz) / Math.PI * 4)), 8)];
	}

	/** Compra (ou troca) a passagem. Quem não tem o dinheiro viaja de graça. Devolve o motivo se não deu, ou "". */
	static String comprar(ServerPlayer p, Terminal de, int rx, int rz, Malha.Cidade para) {
		if (viajando(p))
			return "Você já está em viagem.";
		if (de.cidade.rx() == rx && de.cidade.rz() == rz)
			return "Você já está nesta cidade.";
		String s = suspenso(p.level(), de.cidade.rx(), de.cidade.rz(), Servico.ONIBUS);
		if (!s.isEmpty())
			return s;
		Bilhete antes = bilhete(p);
		if (antes.vale() && antes.rx() == rx && antes.rz() == rz)
			return "";
		Carteira.guardar(p, antes.vale() ? antes.pago() : 0); // troca: devolve a anterior
		int v = preco(distancia(de.cidade, para));
		boolean pagou = Carteira.pagar(p, v);
		bilhete(p, new Bilhete(para.nome(), rx, rz, pagou ? v : 0, 0L));
		RodoviarioEntity.aviso(p, "Passagem para " + para.nome() + (pagou ? "" : " (gratuidade)") + ". Embarque na plataforma.");
		return "";
	}

	// ================================================================ A viagem

	static void embarcou(ServerPlayer p, Terminal t) {
		Bilhete b = bilhete(p);
		BlockPos volta = t.plataforma(p.getId());
		bilhete(p, b.voltando(volta));
		Passeio v = new Passeio(t, volta, b.rx(), b.rz());
		for (TamableAnimal a : p.level().getEntitiesOfClass(TamableAnimal.class, p.getBoundingBox().inflate(16, 8, 16), a -> a.isOwnedBy(p) && !a.isOrderedToSit()))
			v.bichos.add(a.getUUID());
		PASSEIOS.put(p.getUUID(), v);
	}

	/** O ônibus deixou a rua: começa a cena da janela. */
	static void pegarEstrada(ServerPlayer p, Terminal de) {
		ServerLevel l = p.level();
		Passeio v = PASSEIOS.get(p.getUUID());
		Bilhete b = bilhete(p);
		if (v == null || !b.vale())
			return;
		Malha m = Metropoles.malha(l);
		Terminal t = Terminal.de(l, v.rx, v.rz);
		Malha.Cidade c = t != null ? t.cidade : m == null ? null : m.cidade(v.rx, v.rz);
		int dist = c == null ? 2000 : distancia(de.cidade, c);
		v.inicio = l.getGameTime();
		v.duracao = Mth.clamp(560 + dist / 8, 700, 1100);
		RandomSource r = p.getRandom();
		long vizinho = Cidades.sortear(l, de.parada(), r, i -> false).id();
		mandar(p, new Cena(de.cidade.nome(), b.nome(), v.duracao, vizinho, r.nextInt(1 << 16), c != null && c.metropole(), v.bichos.size()));
	}

	/** Sem ônibus na plataforma (pista bloqueada, Ferramenta do Desenvolvedor): vai direto para a estrada. */
	static void partirJa(ServerPlayer p, Terminal t) {
		if (p.getVehicle() instanceof RodoviarioEntity o && o.fase() == RodoviarioEntity.Fase.PARADO)
			o.apressar();
		else if (!viajando(p)) {
			embarcou(p, t);
			pegarEstrada(p, t);
		}
	}

	private static void seguir(ServerLevel l, ServerPlayer p, Passeio v) {
		long agora = l.getGameTime();
		if (v.inicio < 0 && !(p.getVehicle() instanceof RodoviarioEntity) || !p.isAlive()) { // desceu antes de partir
			encerrar(p, v, false);
			return;
		}
		Terminal t = Terminal.de(l, v.rx, v.rz);
		if (t != null && !v.chegou && (agora % 60 == 0 || v.inicio == agora))
			l.getChunkSource().addTicketWithRadius(RegistroViagem.TICKET.get(), ChunkPos.containing(t.plataforma(0)), 3);
		if (v.inicio < 0)
			return;
		long passou = agora - v.inicio;
		if (!v.chegou && passou >= OPACA) {
			if (t != null && pronto(l, t))
				chegar(l, p, v, t);
			else if (passou > ESPERA_MAXIMA)
				desistir(l, p, v);
		}
		if (v.chegou && (v.pular || passou >= v.duracao)) {
			encerrar(p, v, true);
			RodoviarioEntity.aviso(p, "Você chegou a " + (t == null ? "outra cidade" : t.cidade.nome()) + ".");
			net.mcreator.modespiritismominecraft.espiritismo.som.Sons.em(l, p.blockPosition(), net.mcreator.modespiritismominecraft.espiritismo.som.Sons.AEROBUS_AVISO, net.minecraft.sounds.SoundSource.NEUTRAL, 0.4F, 1.1F);
		}
	}

	/** O que há em volta da plataforma já nasceu? Nunca pede nem espera chunk aqui. */
	private static boolean pronto(ServerLevel l, Terminal t) {
		ChunkPos c = ChunkPos.containing(t.plataforma(0));
		for (int i = -1; i <= 1; i++)
			for (int j = -1; j <= 1; j++)
				if (l.getChunkSource().getChunkNow(c.x() + i, c.z() + j) == null)
					return false;
		return true;
	}

	private static void chegar(ServerLevel l, ServerPlayer p, Passeio v, Terminal t) {
		BlockPos onde = t.plataforma(p.getId());
		TeleporteSeguro.Plano plano = TeleporteSeguro.planejar(p, l, onde, 12);
		if (plano == null || plano.etapa() != TeleporteSeguro.Etapa.SUGESTAO || !TeleporteSeguro.executar(p, plano, "viagem de ônibus")) {
			desistir(l, p, v);
			return;
		}
		v.chegou = true;
		p.setYRot(t.frente().toYRot());
		bilhete(p, Bilhete.NENHUM.voltando(plano.pos()));
		for (UUID u : v.bichos)
			if (l.getEntity(u) instanceof TamableAnimal a && a.isAlive() && a.isOwnedBy(p) && !a.isPassenger()) {
				Vec3 d = Vec3.atBottomCenterOf(plano.pos());
				a.getNavigation().stop();
				a.teleportTo(l, d.x, d.y, d.z, Set.of(), a.getYRot(), 0F, false);
			}
		chamar(l, t, true);
	}

	/** O outro lado não ficou pronto: volta à plataforma de partida e a passagem continua valendo. */
	private static void desistir(ServerLevel l, ServerPlayer p, Passeio v) {
		p.stopRiding();
		TeleporteSeguro.teleportar(p, l, v.volta, "viagem de ônibus desfeita");
		encerrar(p, v, true);
		RodoviarioEntity.aviso(p, "A estrada está fechada agora. A sua passagem continua valendo.");
	}

	private static void encerrar(ServerPlayer p, Passeio v, boolean cena) {
		PASSEIOS.remove(p.getUUID());
		bilhete(p, bilhete(p).voltando(null));
		if (v.inicio >= 0 || cena)
			mandar(p, Fechar.AGORA);
	}

	static void mandar(ServerPlayer p, CustomPacketPayload m) {
		if (p.connection.hasChannel(m)) // os jogadores de teste não têm tela
			PacketDistributor.sendToPlayer(p, m);
	}

	static void pular(ServerPlayer p) {
		Passeio v = PASSEIOS.get(p.getUUID());
		if (v != null && v.inicio >= 0)
			v.pular = true;
	}

	// ================================================================ Sair do mundo no meio

	/** Antes de o jogador ser salvo: fica em pé no lugar seguro (a origem, ou o destino se já chegou). */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			guardar(p);
	}

	/** Também na entrada: se o jogo fechou à força, o aviso de saída não veio. */
	@SubscribeEvent
	public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && viajando(p) && p.isAlive())
			guardar(p);
	}

	static void guardar(ServerPlayer p) {
		Bilhete b = bilhete(p);
		PASSEIOS.remove(p.getUUID());
		if (!b.viajando())
			return;
		BlockPos v = BlockPos.of(b.volta());
		p.stopRiding();
		if (Math.hypot(v.getX() - p.getX(), v.getZ() - p.getZ()) < 256) { // longe disso, outra coisa já levou o jogador
			if (p.connection != null && !p.hasDisconnected())
				p.teleportTo(v.getX() + 0.5, v.getY(), v.getZ() + 0.5);
			else
				p.snapTo(v.getX() + 0.5, v.getY(), v.getZ() + 0.5);
			p.setDeltaMovement(Vec3.ZERO);
			p.resetFallDistance();
		}
		bilhete(p, b.voltando(null));
	}

	@SubscribeEvent
	public static void aoRenascer(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && viajando(p)) {
			PASSEIOS.remove(p.getUUID());
			bilhete(p, bilhete(p).voltando(null));
		}
	}

	@SubscribeEvent
	public static void aoFerir(EntityInvulnerabilityCheckEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && viajando(p) && (PASSEIOS.containsKey(p.getUUID()) || p.getVehicle() instanceof TremEntity) && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))
			event.setInvulnerable(true);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		PASSEIOS.clear();
		SUSPENSOS.clear();
		Terminal.esquecer();
	}

	// ================================================================ Ferramenta do Desenvolvedor

	/** O terminal da cidade em que se está ou da mais próxima (faz contas: só para a ferramenta). */
	static @Nullable Terminal maisPerto(ServerPlayer p, ServerLevel l) {
		Terminal t = Terminal.em(l, p.getX(), p.getZ());
		if (t != null)
			return t;
		for (Malha.Cidade c : Metropoles.perto(l, p.blockPosition()))
			if ((t = Terminal.de(c, Metropoles.piso(l, c) + 1)) != null)
				return t;
		return null;
	}

	public static boolean irAoTerminal(ServerPlayer p) {
		ServerLevel l = Metropoles.malha(p.level()) != null ? p.level() : p.level().getServer().overworld(); // dos outros planos, volta à Terra
		Terminal t = maisPerto(p, l);
		return t != null && TeleporteSeguro.teleportar(p, l, t.plataforma(0), "Ferramenta do Desenvolvedor");
	}

	/** Compra para a cidade mais próxima, se faltar passagem, e parte já. */
	public static boolean partirAgora(ServerPlayer p) {
		Terminal t = Terminal.em(p.level(), p.getX(), p.getZ());
		if (t == null)
			return false;
		if (!bilhete(p).vale() || bilhete(p).rx() == t.cidade.rx() && bilhete(p).rz() == t.cidade.rz()) {
			Malha.Cidade c = Metropoles.perto(p.level(), p.blockPosition()).stream().filter(x -> x.rx() != t.cidade.rx() || x.rz() != t.cidade.rz()).findFirst().orElse(null);
			if (c == null || !comprar(p, t, c.rx(), c.rz(), c).isEmpty())
				return false;
		}
		partirJa(p, t);
		return true;
	}

	// ================================================================ Pacotes

	public record Destino(String nome, int rx, int rz, int distancia, int preco, boolean conhecida, boolean metropole, String rumo) {
		static void escrever(FriendlyByteBuf b, Destino d) {
			b.writeUtf(d.nome).writeVarInt(d.rx).writeVarInt(d.rz).writeVarInt(d.distancia).writeVarInt(d.preco).writeBoolean(d.conhecida).writeBoolean(d.metropole);
			b.writeUtf(d.rumo);
		}

		static Destino ler(FriendlyByteBuf b) {
			return new Destino(b.readUtf(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readBoolean(), b.readUtf());
		}
	}

	/** Servidor → cliente: o painel de partidas. {@code bilhete} vazio = sem passagem. */
	public record Partidas(String cidade, int rx, int rz, long partida, boolean naPlataforma, String suspenso, String bilhete, int brx, int brz, List<Destino> destinos) implements CustomPacketPayload {
		public static final Type<Partidas> TYPE = new Type<>(RegistroViagem.id("viagem_partidas"));
		public static final StreamCodec<FriendlyByteBuf, Partidas> CODEC = StreamCodec.of((b, q) -> {
			b.writeUtf(q.cidade).writeVarInt(q.rx).writeVarInt(q.rz).writeLong(q.partida).writeBoolean(q.naPlataforma);
			b.writeUtf(q.suspenso).writeUtf(q.bilhete).writeVarInt(q.brx).writeVarInt(q.brz);
			b.writeCollection(q.destinos, Destino::escrever);
		}, b -> new Partidas(b.readUtf(), b.readVarInt(), b.readVarInt(), b.readLong(), b.readBoolean(), b.readUtf(), b.readUtf(), b.readVarInt(), b.readVarInt(), b.readList(Destino::ler)));

		@Override
		public Type<Partidas> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: quero ir para a cidade da região (rx, rz). */
	public record Comprar(int rx, int rz) implements CustomPacketPayload {
		public static final Type<Comprar> TYPE = new Type<>(RegistroViagem.id("viagem_comprar"));
		public static final StreamCodec<FriendlyByteBuf, Comprar> CODEC = StreamCodec.of((b, c) -> b.writeVarInt(c.rx).writeVarInt(c.rz), b -> new Comprar(b.readVarInt(), b.readVarInt()));

		@Override
		public Type<Comprar> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: a janela do ônibus. {@code vizinho} é o id da pessoa no banco ao lado. */
	public record Cena(String origem, String destino, int duracao, long vizinho, int sorte, boolean metropole, int bichos) implements CustomPacketPayload {
		public static final Type<Cena> TYPE = new Type<>(RegistroViagem.id("viagem_cena"));
		public static final StreamCodec<FriendlyByteBuf, Cena> CODEC = StreamCodec.of((b, c) -> b.writeUtf(c.origem).writeUtf(c.destino).writeVarInt(c.duracao).writeLong(c.vizinho).writeVarInt(c.sorte).writeBoolean(c.metropole).writeVarInt(c.bichos),
				b -> new Cena(b.readUtf(), b.readUtf(), b.readVarInt(), b.readLong(), b.readVarInt(), b.readBoolean(), b.readVarInt()));

		@Override
		public Type<Cena> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: pular a viagem. */
	public record Pular() implements CustomPacketPayload {
		public static final Pular AGORA = new Pular();
		public static final Type<Pular> TYPE = new Type<>(RegistroViagem.id("viagem_pular"));

		@Override
		public Type<Pular> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: chegou (ou voltou); a janela se fecha. */
	public record Fechar() implements CustomPacketPayload {
		public static final Fechar AGORA = new Fechar();
		public static final Type<Fechar> TYPE = new Type<>(RegistroViagem.id("viagem_fechar"));

		@Override
		public Type<Fechar> type() {
			return TYPE;
		}
	}

	private static final class Cliente {
		static void partidas(Partidas q) {
			net.mcreator.modespiritismominecraft.espiritismo.viagem.client.TelaPartidas.receber(q);
		}

		static void cena(Cena c) {
			net.mcreator.modespiritismominecraft.espiritismo.viagem.client.TelaViagem.receber(c);
		}

		static void fechar() {
			net.mcreator.modespiritismominecraft.espiritismo.viagem.client.TelaViagem.fechar();
		}
	}

	@SubscribeEvent
	public static void pacotes(RegisterPayloadHandlersEvent event) {
		event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("viagem-1") //
				.playToClient(Partidas.TYPE, Partidas.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.partidas(m))) //
				.playToClient(Cena.TYPE, Cena.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.cena(m))) //
				.playToClient(Fechar.TYPE, StreamCodec.unit(Fechar.AGORA), (m, ctx) -> ctx.enqueueWork(Cliente::fechar)) //
				.playToServer(Pular.TYPE, StreamCodec.unit(Pular.AGORA), (m, ctx) -> ctx.enqueueWork(() -> {
					if (ctx.player() instanceof ServerPlayer p)
						pular(p);
				})).playToServer(Comprar.TYPE, Comprar.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
					if (ctx.player() instanceof ServerPlayer p)
						pedir(p, m);
				}));
	}

	private static void pedir(ServerPlayer p, Comprar c) {
		Terminal t = Terminal.em(p.level(), p.getX(), p.getZ());
		Malha m = Metropoles.malha(p.level());
		if (t == null || m == null || t.distancia(p.getX(), p.getZ()) > 80 || Math.abs(c.rx - t.cidade.rx()) > RAIO_REGIOES || Math.abs(c.rz - t.cidade.rz()) > RAIO_REGIOES)
			return;
		Malha.Cidade para = m.cidade(c.rx, c.rz); // já calculada pelo painel
		if (para == null)
			return;
		String e = comprar(p, t, c.rx, c.rz, para);
		if (!e.isEmpty())
			RodoviarioEntity.aviso(p, e);
		else if (!t.pistaLivre(p.level()))
			partirJa(p, t); // construíram na pista: o embarque é na rua
		else
			abrirPainel(p, t);
	}
}
