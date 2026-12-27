package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.ArrayList;
import java.util.List;

/** O que o servidor conta às telas sobre os imprevistos da cidade. */
@EventBusSubscriber
public final class PacotesImprevistos {
	/** Rua em obra, de esquina a esquina. */
	public record Via(int x0, int z0, int x1, int z1, boolean fechada) {
	}

	/** Todas as ruas em obra: o GPS desvia delas. */
	public record Vias(List<Via> vias) implements CustomPacketPayload {
		public static final Type<Vias> TYPE = new Type<>(RegistroImprevistos.id("obras_vias"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Vias> CODEC = StreamCodec.of((b, v) -> {
			b.writeVarInt(v.vias.size());
			for (Via x : v.vias)
				b.writeInt(x.x0).writeInt(x.z0).writeInt(x.x1).writeInt(x.z1).writeBoolean(x.fechada);
		}, b -> {
			List<Via> v = new ArrayList<>();
			for (int n = Math.min(64, b.readVarInt()); n > 0; n--)
				v.add(new Via(b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readBoolean()));
			return new Vias(v);
		});

		@Override
		public Type<Vias> type() {
			return TYPE;
		}
	}

	/** Abre o armário de energia: a semente diz a ordem dos bornes. */
	public record Painel(int semente) implements CustomPacketPayload {
		public static final Type<Painel> TYPE = new Type<>(RegistroImprevistos.id("luz_painel"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Painel> CODEC = StreamCodec.of((b, v) -> b.writeInt(v.semente), b -> new Painel(b.readInt()));

		@Override
		public Type<Painel> type() {
			return TYPE;
		}
	}

	/** Os fios que o jogador ligou; o servidor confere tudo de novo. */
	public record Ligar(int semente, int[] ligados) implements CustomPacketPayload {
		public static final Type<Ligar> TYPE = new Type<>(RegistroImprevistos.id("luz_ligar"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Ligar> CODEC = StreamCodec.of((b, v) -> {
			b.writeInt(v.semente);
			b.writeVarIntArray(v.ligados);
		}, b -> new Ligar(b.readInt(), b.readVarIntArray(Conserto.FIOS)));

		@Override
		public Type<Ligar> type() {
			return TYPE;
		}
	}

	private PacotesImprevistos() {
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("imprevistos-1").playToClient(Vias.TYPE, Vias.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.vias(msg)))
				.playToClient(Painel.TYPE, Painel.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.painel(msg))).playToServer(Ligar.TYPE, Ligar.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
					if (ctx.player() instanceof ServerPlayer p)
						Apagoes.consertar(p, msg.semente, msg.ligados);
				}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void painel(Painel v) {
			net.mcreator.modespiritismominecraft.espiritismo.imprevistos.client.TelaFios.abrir(v.semente);
		}

		static void vias(Vias v) {
			net.mcreator.modespiritismominecraft.espiritismo.gps.client.ClienteGps.obras(v.vias);
		}
	}

	static void mandar(ServerPlayer p, CustomPacketPayload m) {
		if (p.connection != null && p.connection.hasChannel(m)) // jogador de teste não tem tela
			PacketDistributor.sendToPlayer(p, m);
	}
}
