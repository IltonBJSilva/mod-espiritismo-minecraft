package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;

/** Rede das vidas passadas: a aba da tela e o sonho. */
@EventBusSubscriber
public final class PacotesVidas {
	private PacotesVidas() {
	}

	private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> tipo(String id) {
		return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "vidas_" + id));
	}

	/** Alguém ligado ao jogador. {@code laco} -1: na Terra, sem dizer qual é; {@code rostos}: um por vida, do mais antigo ao mais novo. */
	public record Linha(int laco, List<Alma.Rosto> rostos, String texto, String estado, boolean paz, boolean combinado, int x, int z) {
		static void escrever(FriendlyByteBuf b, Linha l) {
			b.writeInt(l.laco);
			b.writeCollection(l.rostos, (q, r) -> q.writeVarInt(r.vida()).writeUtf(r.nome()).writeUtf(r.papel()).writeUtf(r.visual()));
			b.writeUtf(l.texto).writeUtf(l.estado);
			b.writeBoolean(l.paz);
			b.writeBoolean(l.combinado);
			b.writeInt(l.x);
			b.writeInt(l.z);
		}

		static Linha ler(FriendlyByteBuf b) {
			return new Linha(b.readInt(), b.readList(q -> new Alma.Rosto(q.readVarInt(), q.readUtf(), q.readUtf(), q.readUtf())), b.readUtf(), b.readUtf(), b.readBoolean(), b.readBoolean(), b.readInt(), b.readInt());
		}
	}

	/** Servidor → cliente: a aba Vidas. {@code lembra}: no plano espiritual. */
	public record Tela(boolean lembra, int atual, List<Vidas.Passada> vidas, List<Linha> gente) implements CustomPacketPayload {
		public static final Type<Tela> TYPE = tipo("tela");
		static final StreamCodec<RegistryFriendlyByteBuf, Tela> CODEC = StreamCodec.of((b, t) -> {
			b.writeBoolean(t.lembra);
			b.writeVarInt(t.atual);
			b.writeCollection(t.vidas, (q, v) -> {
				q.writeInt(v.numero()).writeInt(v.dias());
				FriendlyByteBuf f = new FriendlyByteBuf(q);
				f.writeCollection(v.linhas(), FriendlyByteBuf::writeUtf);
			});
			b.writeCollection(t.gente, Linha::escrever);
		}, b -> new Tela(b.readBoolean(), b.readVarInt(), b.readList(q -> new Vidas.Passada(q.readInt(), q.readInt(), q.readList(FriendlyByteBuf::readUtf))), b.readList(Linha::ler)));

		@Override
		public Type<Tela> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: um sonho vago, só com o tipo de laço. */
	public record Sonho(int laco) implements CustomPacketPayload {
		public static final Type<Sonho> TYPE = tipo("sonho");
		static final StreamCodec<RegistryFriendlyByteBuf, Sonho> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sonho::laco, Sonho::new);

		@Override
		public Type<Sonho> type() {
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
		var r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("vidas-1");
		r.playToClient(Tela.TYPE, Tela.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.tela(m)));
		r.playToClient(Sonho.TYPE, Sonho.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.sonho(m)));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void tela(Tela m) {
			net.mcreator.modespiritismominecraft.espiritismo.leis.client.TelaLeis.vidas(m);
		}

		static void sonho(Sonho m) {
			net.mcreator.modespiritismominecraft.espiritismo.vidas.client.TelaSonho.abrir(m.laco());
		}
	}
}
