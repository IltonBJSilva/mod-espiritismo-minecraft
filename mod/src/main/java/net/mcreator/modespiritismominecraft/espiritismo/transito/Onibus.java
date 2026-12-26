package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Linhas de ônibus. O horário sai do relógio do mundo: em cada ponto há uma partida por minuto. O ônibus de verdade nasce um
 * quarteirão antes, quando há alguém perto do ponto, e espera se chegar adiantado.
 */
@EventBusSubscriber
public final class Onibus {
	public static final int INTERVALO = 1200;
	private static final int ANTES = 420, COR = 0x2E9E8F;
	/** Onde cada pessoa pediu para descer. */
	private static final Map<UUID, Integer> DESTINOS = new HashMap<>();

	private Onibus() {
	}

	/** Próxima partida do ponto {@code n}, em tempo de jogo. */
	public static long proxima(long agora, int n) {
		long fase = n * 520L % INTERVALO;
		return agora + INTERVALO - Math.floorMod(agora - fase, (long) INTERVALO);
	}

	static long proxima(ServerLevel l, int n) {
		return proxima(l.getGameTime(), n);
	}

	static int destino(ServerPlayer p) {
		return DESTINOS.getOrDefault(p.getUUID(), -1);
	}

	static void destino(ServerPlayer p, int n) {
		if (n < 0)
			DESTINOS.remove(p.getUUID());
		else
			DESTINOS.put(p.getUUID(), n);
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.getGameTime() % 20 != 7 || Transito.gerente == null || !ConfigTransito.onibus())
			return;
		for (ServerPlayer p : l.players()) {
			LinhaOnibus o = LinhaOnibus.em(l, p.getX(), p.getZ());
			int n = o == null ? -1 : o.perto(p.getX(), p.getZ(), 72);
			Integer y = n < 0 ? null : o.chao(l);
			if (y == null || Math.abs(p.getY() - y) > 40)
				continue;
			montar(l, o, n, y);
			if (o.perto(p.getX(), p.getZ(), 40) == n && proxima(l, n) - l.getGameTime() < ANTES)
				chamar(l, o, n);
		}
	}

	/** O ônibus que vai para o ponto {@code n} (ou está nele), criando um se for preciso; null se a rua está ocupada. */
	public static @Nullable OnibusEntity chamar(ServerLevel l, LinhaOnibus o, int n) {
		Integer y = o.chao(l);
		if (y == null || Transito.gerente == null)
			return null;
		for (CarroTransitoEntity c : Transito.gerente.carros)
			if (c instanceof OnibusEntity b && !b.isRemoved() && b.level() == l && b.linha().u == o.u && b.ponto() == n)
				return b;
		OnibusEntity b = new OnibusEntity(RegistroTransito.ONIBUS_LINHA.get(), l);
		b.preparar(o, n, proxima(l, n));
		return (OnibusEntity) Transito.gerente.criarCarro(l, b, o.antes(n, y), ModeloCarro.ONIBUS.aparencia(COR, false), o);
	}

	/** Põe o abrigo e a placa, uma vez só por ponto e apenas onde o meio-fio está livre. */
	private static void montar(ServerLevel l, LinhaOnibus o, int n, int y) {
		List<Long> prontos = l.getData(RegistroTransito.PONTOS);
		BlockPos chave = o.meioFio(n, 0, 0);
		if (prontos.contains(chave.asLong()) || !l.isLoaded(o.meioFio(n, -12, y)) || !l.isLoaded(o.meioFio(n, 12, y)))
			return;
		Direction rua = o.paraRua(n);
		for (int d : new int[]{0, -2, 2, -4, 4, -6, 6, -8, 8}) {
			boolean livre = true;
			for (int k = -1; k <= 3 && livre; k++) {
				if (k == 2)
					continue;
				BlockPos b = o.meioFio(n, d + k, y);
				livre = l.getBlockState(b.below()).isSolid() && vazio(l, b) && vazio(l, b.above());
			}
			if (!livre)
				continue;
			l.setBlock(o.meioFio(n, d, y), RegistroTransito.ABRIGO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, rua), Block.UPDATE_ALL);
			l.setBlock(o.meioFio(n, d + 3, y), RegistroTransito.PLACA_ONIBUS.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, rua.getOpposite()), Block.UPDATE_ALL);
			break;
		}
		List<Long> novos = new ArrayList<>(prontos);
		novos.add(chave.asLong());
		l.setData(RegistroTransito.PONTOS, novos);
	}

	private static boolean vazio(ServerLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		return s.isAir() || s.is(BlockTags.LEAVES);
	}

	/** Leva ao ponto mais próximo; false fora das cidades. Para a Ferramenta do Desenvolvedor. */
	public static boolean irAoPonto(ServerPlayer p) {
		LinhaOnibus o = LinhaOnibus.em(p.level(), p.getX(), p.getZ());
		Integer y = o == null ? null : o.chao(p.level());
		if (y == null)
			return false;
		Vec3 v = o.calcada(o.perto(p.getX(), p.getZ(), 1e9), y);
		p.teleportTo(v.x, v.y, v.z);
		return true;
	}

	/** Chama já o ônibus do ponto mais próximo. */
	public static @Nullable OnibusEntity chamar(ServerPlayer p) {
		LinhaOnibus o = LinhaOnibus.em(p.level(), p.getX(), p.getZ());
		return o == null ? null : chamar(p.level(), o, o.perto(p.getX(), p.getZ(), 1e9));
	}

	// ================================================================ Tela do ponto

	/** Servidor → cliente: o quadro de horários do ponto {@code aqui}. */
	public record Quadro(String cidade, List<String> pontos, int aqui, int destino, long partida) implements CustomPacketPayload {
		public static final Type<Quadro> TYPE = new Type<>(RegistroTransito.id("onibus_quadro"));
		public static final StreamCodec<FriendlyByteBuf, Quadro> CODEC = StreamCodec.of((b, q) -> {
			b.writeUtf(q.cidade);
			b.writeCollection(q.pontos, FriendlyByteBuf::writeUtf);
			b.writeVarInt(q.aqui).writeVarInt(q.destino + 1).writeLong(q.partida);
		}, b -> new Quadro(b.readUtf(), b.readList(FriendlyByteBuf::readUtf), b.readVarInt(), b.readVarInt() - 1, b.readLong()));

		@Override
		public Type<Quadro> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: quero descer no ponto {@code n} (-1 = em nenhum certo). */
	public record Descer(int n) implements CustomPacketPayload {
		public static final Type<Descer> TYPE = new Type<>(RegistroTransito.id("onibus_descer"));
		public static final StreamCodec<FriendlyByteBuf, Descer> CODEC = StreamCodec.of((b, d) -> b.writeVarInt(d.n + 1), b -> new Descer(b.readVarInt() - 1));

		@Override
		public Type<Descer> type() {
			return TYPE;
		}
	}

	private static final class Cliente {
		static void quadro(Quadro q) {
			net.mcreator.modespiritismominecraft.espiritismo.transito.client.TelaPonto.receber(q);
		}
	}

	@SubscribeEvent
	public static void pacotes(RegisterPayloadHandlersEvent event) {
		event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("onibus-1").playToClient(Quadro.TYPE, Quadro.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.quadro(m))).playToServer(Descer.TYPE, Descer.CODEC,
				(m, ctx) -> ctx.enqueueWork(() -> {
					if (ctx.player() instanceof ServerPlayer p)
						destino(p, m.n);
				}));
	}

	/** Mostra o quadro do ponto junto de {@code pos}; false se ali não passa ônibus. */
	public static boolean abrir(ServerPlayer p, BlockPos pos) {
		LinhaOnibus o = ConfigTransito.onibus() ? LinhaOnibus.em(p.level(), pos.getX(), pos.getZ()) : null;
		int n = o == null ? -1 : o.perto(pos.getX(), pos.getZ(), 30);
		if (n < 0)
			return false;
		List<String> nomes = new ArrayList<>();
		for (int k = 0; k < o.pontos(); k++)
			nomes.add(o.nome(k));
		PacketDistributor.sendToPlayer(p, new Quadro(o.u.cidade.nome(), nomes, n, destino(p), proxima(p.level(), n)));
		return true;
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		DESTINOS.clear();
	}
}
