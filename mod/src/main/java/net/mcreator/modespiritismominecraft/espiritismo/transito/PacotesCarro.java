package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** O que o cliente pede sobre um carro: luzes, rádio, porta-malas e os serviços da Oficina. O servidor confere tudo. */
@EventBusSubscriber
public final class PacotesCarro {
	/** Ao volante. */
	public static final int BATI = 0, FAROL = 1, SETA = 2, RADIO = 3, MALA = 4, BUZINA = 5;
	/** Na Oficina. */
	public static final int LAVAR = 10, PINTAR = 11, CONSERTAR = 12, ABASTECER = 13, TESTAR = 14;

	public record Comando(int carro, int op, int valor) implements CustomPacketPayload {
		public static final Type<Comando> TYPE = new Type<>(RegistroTransito.id("carro_comando"));
		public static final StreamCodec<FriendlyByteBuf, Comando> CODEC = StreamCodec.of((b, c) -> b.writeVarInt(c.carro).writeVarInt(c.op).writeInt(c.valor), b -> new Comando(b.readVarInt(), b.readVarInt(), b.readInt()));

		@Override
		public Type<Comando> type() {
			return TYPE;
		}
	}

	private PacotesCarro() {
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("carros-1").playToServer(Comando.TYPE, Comando.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer p)
				tratar(p, msg);
		}));
	}

	/** Só no cliente do motorista: o servidor não calcula a colisão do carro. */
	static void bati(CarroEntity c, float v) {
		Cliente.mandar(new Comando(c.getId(), BATI, Math.round(v * 100)));
	}

	private static final class Cliente {
		static void mandar(Comando c) {
			net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(c);
		}
	}

	static void tratar(ServerPlayer p, Comando m) {
		if (!p.isAlive())
			return;
		if (m.op == TESTAR) {
			Oficina.testar(p, m.valor);
			return;
		}
		if (!(p.level().getEntity(m.carro) instanceof CarroEntity c))
			return;
		if (m.op >= LAVAR) {
			Oficina.servico(p, c, m.op, m.valor);
			return;
		}
		if (m.op == MALA) {
			if (p.distanceToSqr(c) < 64)
				c.abrirPortaMalas(p);
			return;
		}
		if (c.getControllingPassenger() != p)
			return;
		switch (m.op) {
			case BATI -> c.bater(Math.clamp(m.valor, 0, 100) / 100F);
			case FAROL -> c.alternarFarol();
			case SETA -> c.seta(m.valor & (CarroEntity.SETA_E | CarroEntity.SETA_D));
			case RADIO -> c.radio(c.radio() + Integer.signum(m.valor));
			case BUZINA -> c.buzinar();
			default -> {
			}
		}
	}
}
