package net.mcreator.modespiritismominecraft.espiritismo.leis;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;

/** Rede da tela das leis morais. */
@EventBusSubscriber
public final class PacotesLeis {
	private PacotesLeis() {
	}

	private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> tipo(String id) {
		return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "leis_" + id));
	}

	/** Cliente → servidor: abrir a tela. */
	public record Pedir() implements CustomPacketPayload {
		public static final Type<Pedir> TYPE = tipo("pedir");
		static final StreamCodec<RegistryFriendlyByteBuf, Pedir> CODEC = StreamCodec.unit(new Pedir());

		@Override
		public Type<Pedir> type() {
			return TYPE;
		}
	}

	/** Uma situação vivida, com os textos prontos. {@code reflexao} vazia: o depois ainda não veio. */
	public record Linha(int lei, String titulo, String visual, String quando, int estado, List<String> textos, String reflexao) {
		static void escrever(FriendlyByteBuf b, Linha l) {
			b.writeVarInt(l.lei).writeUtf(l.titulo).writeUtf(l.visual).writeUtf(l.quando).writeVarInt(l.estado);
			b.writeCollection(l.textos, FriendlyByteBuf::writeUtf);
			b.writeUtf(l.reflexao);
		}

		static Linha ler(FriendlyByteBuf b) {
			return new Linha(b.readVarInt(), b.readUtf(), b.readUtf(), b.readUtf(), b.readVarInt(), b.readList(FriendlyByteBuf::readUtf), b.readUtf());
		}
	}

	/** Servidor → cliente. {@code aba}: 0 leis, 1 vidas. */
	public record Tela(int aba, List<Linha> vividas) implements CustomPacketPayload {
		public static final Type<Tela> TYPE = tipo("tela");
		static final StreamCodec<RegistryFriendlyByteBuf, Tela> CODEC = StreamCodec.of((b, t) -> {
			b.writeVarInt(t.aba);
			b.writeCollection(t.vividas, Linha::escrever);
		}, b -> new Tela(b.readVarInt(), b.readList(Linha::ler)));

		@Override
		public Type<Tela> type() {
			return TYPE;
		}
	}

	/** Só envia a quem tem o mod (jogadores de teste não têm). */
	static void enviar(ServerPlayer sp, CustomPacketPayload m) {
		if (sp.connection != null && sp.connection.hasChannel(m))
			PacketDistributor.sendToPlayer(sp, m);
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		var r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("leis-1");
		r.playToClient(Tela.TYPE, Tela.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.tela(m)));
		r.playToServer(Pedir.TYPE, Pedir.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				Leis.abrir(sp);
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void tela(Tela m) {
			net.mcreator.modespiritismominecraft.espiritismo.leis.client.TelaLeis.receber(m);
		}
	}
}
