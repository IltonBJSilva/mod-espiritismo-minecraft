package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;
import java.util.ArrayList;

/** Pacotes dos escudos dos postos: a lista de cúpulas do plano atual e o pulso quando algo encosta numa delas. */
@EventBusSubscriber
public final class PacotesEscudo {
	private PacotesEscudo() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	/** Servidor → cliente: cúpulas do plano em que o jogador está; cinco números por cúpula (índice, x, y, z, raio). */
	public record Lista(List<Integer> dados) implements CustomPacketPayload {
		public static final Type<Lista> TYPE = new Type<>(id("umbral_escudos"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Lista> CODEC = ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.<io.netty.buffer.ByteBuf, Integer>list(512)).map(Lista::new, Lista::dados).cast();

		@Override
		public Type<Lista> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: algo encostou na cúpula {@code indice}, na direção (x, y, z) a partir do centro. */
	public record Pulso(int indice, float x, float y, float z) implements CustomPacketPayload {
		public static final Type<Pulso> TYPE = new Type<>(id("umbral_escudo_pulso"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pulso> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pulso::indice, ByteBufCodecs.FLOAT, Pulso::x, ByteBufCodecs.FLOAT, Pulso::y,
				ByteBufCodecs.FLOAT, Pulso::z, Pulso::new);

		@Override
		public Type<Pulso> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("1").optional();
		r.playToClient(Lista.TYPE, Lista.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.lista(msg)));
		r.playToClient(Pulso.TYPE, Pulso.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.pulso(msg)));
	}

	static Lista lista(List<Escudos.Escudo> escudos) {
		List<Integer> d = new ArrayList<>();
		for (Escudos.Escudo e : escudos)
			d.addAll(List.of(e.indice(), e.centro().getX(), e.centro().getY(), e.centro().getZ(), e.raio()));
		return new Lista(d);
	}

	/** Isolado para não carregar código de cliente no servidor dedicado. */
	static final class Cliente {
		static void lista(Lista m) {
			net.mcreator.modespiritismominecraft.espiritismo.dimensao.client.EscudoRenderer.definir(m.dados());
		}

		static void pulso(Pulso m) {
			net.mcreator.modespiritismominecraft.espiritismo.dimensao.client.EscudoRenderer.pulsar(m.indice(), m.x(), m.y(), m.z());
		}
	}
}
