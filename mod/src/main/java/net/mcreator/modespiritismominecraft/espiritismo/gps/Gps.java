package net.mcreator.modespiritismominecraft.espiritismo.gps;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Mapa;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * GPS da Terra, lado do servidor: manda ao jogador as cidades e estradas em volta (sempre que ele muda de região) e guarda o
 * destino escolhido, que é o mesmo {@link Objetivo} das missões. As contas pesadas são feitas fora do fio do jogo.
 */
@EventBusSubscriber
public final class Gps {
	private static final int PASSO = 8, LIMITE = 40_000;
	private static final Map<UUID, Long> ENVIADO = new HashMap<>();

	private Gps() {
	}

	private static Identifier id(String p) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, p);
	}

	// ================================================================ Pacotes

	/** Servidor → cliente: cidades e estradas em volta. */
	public record Area(List<Malha.Cidade> cidades, List<Ruas.Estrada> estradas) implements CustomPacketPayload {
		public static final Type<Area> TYPE = new Type<>(id("gps_area"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Area> CODEC = StreamCodec.of((b, a) -> {
			b.writeVarInt(a.cidades.size());
			for (Malha.Cidade c : a.cidades) {
				b.writeVarInt(c.rx()).writeVarInt(c.rz()).writeVarInt(c.x()).writeVarInt(c.z()).writeVarInt(c.quadras());
				b.writeUtf(c.nome(), 64);
				b.writeLong(c.semente());
			}
			b.writeVarInt(a.estradas.size());
			for (Ruas.Estrada e : a.estradas) {
				b.writeVarInt(e.a()).writeVarInt(e.ga()).writeVarInt(e.b()).writeVarInt(e.gb());
				b.writeVarIntArray(e.x());
				b.writeVarIntArray(e.z());
			}
		}, b -> {
			List<Malha.Cidade> c = new ArrayList<>();
			for (int n = Math.min(64, b.readVarInt()); n > 0; n--)
				c.add(new Malha.Cidade(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readUtf(64), b.readLong()));
			List<Ruas.Estrada> e = new ArrayList<>();
			for (int n = Math.min(256, b.readVarInt()); n > 0; n--)
				e.add(new Ruas.Estrada(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarIntArray(4096), b.readVarIntArray(4096)));
			return new Area(c, e);
		});

		@Override
		public Type<Area> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: abre a tela, com os lugares que o jogador já conhece. */
	public record Abrir(List<Mapa.Ponto> conhecidos) implements CustomPacketPayload {
		public static final Type<Abrir> TYPE = new Type<>(id("gps_abrir"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Abrir> CODEC = StreamCodec.of((b, a) -> {
			b.writeVarInt(a.conhecidos.size());
			for (Mapa.Ponto p : a.conhecidos) {
				b.writeUtf(p.nome(), 128);
				b.writeLong(p.pos());
				b.writeVarInt(p.tipo());
			}
		}, b -> {
			List<Mapa.Ponto> l = new ArrayList<>();
			for (int n = Math.min(256, b.readVarInt()); n > 0; n--)
				l.add(new Mapa.Ponto(b.readUtf(128), b.readLong(), b.readVarInt()));
			return new Abrir(l);
		});

		@Override
		public Type<Abrir> type() {
			return TYPE;
		}
	}

	public static final int ABRIR = 0, IR = 1, PARAR = 2;

	/** Cliente → servidor. */
	public record Pedido(int acao, int x, int z) implements CustomPacketPayload {
		public static final Type<Pedido> TYPE = new Type<>(id("gps_pedido"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC = StreamCodec.of((b, p) -> b.writeVarInt(p.acao).writeInt(p.x).writeInt(p.z), b -> new Pedido(b.readVarInt(), b.readInt(), b.readInt()));

		@Override
		public Type<Pedido> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("gps-1");
		r.playToClient(Area.TYPE, Area.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.area(msg)));
		r.playToClient(Abrir.TYPE, Abrir.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.abrir(msg)));
		r.playToServer(Pedido.TYPE, Pedido.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer p)
				tratar(p, msg);
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void area(Area msg) {
			net.mcreator.modespiritismominecraft.espiritismo.gps.client.ClienteGps.receber(msg);
		}

		static void abrir(Abrir msg) {
			net.mcreator.modespiritismominecraft.espiritismo.gps.client.TelaGps.abrir(msg.conhecidos());
		}
	}

	// ================================================================ Servidor

	private static void tratar(ServerPlayer p, Pedido m) {
		switch (m.acao) {
			case ABRIR -> abrir(p);
			case PARAR -> Objetivo.limpar(p);
			case IR -> ir(p, m.x, m.z);
			default -> {
			}
		}
	}

	/** Na Terra com cidades abre o GPS; nos outros planos (e em mundo plano), o Mapa dos Caminhos. */
	public static void abrir(ServerPlayer p) {
		if (p.level().dimension() != Level.OVERWORLD || Metropoles.malha(p.level()) == null) {
			Mapa.abrir(p);
			return;
		}
		if (p.connection != null)
			PacketDistributor.sendToPlayer(p, new Abrir(Mapa.pontos(p, false)));
	}

	/** Marca o destino; false se não vale (outro plano ou longe demais). */
	public static boolean ir(ServerPlayer p, int x, int z) {
		if (p.level().dimension() != Level.OVERWORLD || Math.abs(x - p.getX()) > LIMITE || Math.abs(z - p.getZ()) > LIMITE)
			return false;
		Malha m = Metropoles.malha(p.level());
		Malha.Cidade c = m == null ? null : m.em(x, z, 0);
		Integer y = c == null ? null : m.pisoPronto(c);
		Objetivo.definir(p, new BlockPos(x, y == null ? p.getBlockY() : y + 1, z));
		return true;
	}

	/** Cidades da região e das oito vizinhas, com as estradas entre elas. Pode demorar: chamar fora do fio do jogo. */
	public static Area area(Malha m, int rx, int rz) {
		List<Malha.Cidade> cs = new ArrayList<>();
		Map<Malha.Cidade, Integer> indice = new HashMap<>();
		for (int i = -1; i <= 1; i++)
			for (int j = -1; j <= 1; j++) {
				Malha.Cidade c = m.cidade(rx + i, rz + j);
				if (c != null) {
					indice.put(c, cs.size());
					cs.add(c);
				}
			}
		List<Ruas.Estrada> es = new ArrayList<>();
		for (Malha.Cidade c : cs)
			for (boolean leste : new boolean[]{true, false}) {
				if (!indice.containsKey(m.cidade(c.rx() + (leste ? 1 : 0), c.rz() + (leste ? 0 : 1))))
					continue;
				Malha.Rota r = m.rota(c.rx(), c.rz(), leste);
				if (r != null)
					es.add(new Ruas.Estrada(indice.get(r.a), leste ? 1 : 2, indice.get(r.b), leste ? 3 : 0, Ruas.amostrar(r.x, PASSO), Ruas.amostrar(r.z, PASSO)));
			}
		return new Area(cs, es);
	}

	@SubscribeEvent
	public static void aoPassar(PlayerTickEvent.Post e) {
		if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 40 != 7 || p.connection == null || p.level().dimension() != Level.OVERWORLD)
			return;
		int rx = Math.floorDiv(p.getBlockX(), Malha.REGIAO), rz = Math.floorDiv(p.getBlockZ(), Malha.REGIAO);
		long k = (long) rx << 32 | rz & 0xFFFFFFFFL;
		Long antes = ENVIADO.get(p.getUUID());
		if (antes != null && antes == k)
			return;
		ServerLevel l = p.level();
		Malha m = Metropoles.malha(l);
		if (m == null || !p.connection.hasChannel(Area.TYPE))
			return;
		ENVIADO.put(p.getUUID(), k);
		UUID quem = p.getUUID();
		var servidor = l.getServer();
		CompletableFuture.supplyAsync(() -> area(m, rx, rz), Util.backgroundExecutor()).whenComplete((a, erro) -> servidor.execute(() -> {
			ServerPlayer q = servidor.getPlayerList().getPlayer(quem);
			if (erro != null) {
				ModEspiritismoMinecraftMod.LOGGER.warn("[GPS] mapa das ruas falhou: {}", erro.toString());
				ENVIADO.remove(quem, k);
			} else if (q != null && q.connection != null)
				PacketDistributor.sendToPlayer(q, a);
		}));
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent e) {
		ENVIADO.remove(e.getEntity().getUUID());
	}
}
