package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** O que vai para a tela ("convite", "passo", "fechar") e o que ela pede de volta. */
@EventBusSubscriber
public final class PacotesReuniao {
	private PacotesReuniao() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, s);
	}

	public record Quadro(String tela, CompoundTag dados) implements CustomPacketPayload {
		public static final Type<Quadro> TYPE = new Type<>(id("reuniao_quadro"));
		static final StreamCodec<RegistryFriendlyByteBuf, Quadro> CODEC = StreamCodec.of((b, v) -> {
			b.writeUtf(v.tela, 16);
			b.writeNbt(v.dados);
		}, b -> {
			String t = b.readUtf(16);
			CompoundTag n = b.readNbt();
			return new Quadro(t, n == null ? new CompoundTag() : n);
		});

		@Override
		public Type<Quadro> type() {
			return TYPE;
		}
	}

	public record Pedido(String acao, int passo, int valor, String texto) implements CustomPacketPayload {
		public static final Type<Pedido> TYPE = new Type<>(id("reuniao_pedido"));
		static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC = StreamCodec.of((b, v) -> {
			b.writeUtf(v.acao, 16);
			b.writeVarInt(v.passo);
			b.writeVarInt(v.valor);
			b.writeUtf(v.texto, 64);
		}, b -> new Pedido(b.readUtf(16), b.readVarInt(), b.readVarInt(), b.readUtf(64)));

		@Override
		public Type<Pedido> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent e) {
		var r = e.registrar(ModEspiritismoMinecraftMod.MODID).versioned("reuniao-1");
		r.playToClient(Quadro.TYPE, Quadro.CODEC, (m, c) -> c.enqueueWork(() -> Cliente.receber(m)));
		r.playToServer(Pedido.TYPE, Pedido.CODEC, (m, c) -> c.enqueueWork(() -> {
			if (c.player() instanceof ServerPlayer p)
				Reunioes.pedido(p, m.acao, m.passo, m.valor, m.texto);
		}));
	}

	static void mandar(ServerPlayer p, String tela, CompoundTag dados) {
		if (p.connection != null && p.connection.hasChannel(Quadro.TYPE)) // jogador de teste não tem tela
			PacketDistributor.sendToPlayer(p, new Quadro(tela, dados));
	}

	static void fechar(ServerPlayer p) {
		mandar(p, "fechar", new CompoundTag());
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void receber(Quadro q) {
			net.mcreator.modespiritismominecraft.espiritismo.reuniao.client.ClienteReuniao.receber(q);
		}
	}
}
