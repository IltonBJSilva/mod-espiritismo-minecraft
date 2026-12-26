package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Dois pacotes bastam: o servidor manda o quadro de uma tela, e a tela manda pedidos. O servidor confere tudo de novo. */
public final class PacotesLazer {
	private PacotesLazer() {
	}

	public record Quadro(String tela, CompoundTag dados) implements CustomPacketPayload {
		static final Type<Quadro> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "lazer_quadro"));
		static final StreamCodec<RegistryFriendlyByteBuf, Quadro> CODEC = StreamCodec.of((b, v) -> {
			b.writeUtf(v.tela, 32);
			b.writeNbt(v.dados);
		}, b -> {
			String t = b.readUtf(32);
			CompoundTag n = b.readNbt();
			return new Quadro(t, n == null ? new CompoundTag() : n);
		});

		@Override
		public Type<Quadro> type() {
			return TYPE;
		}
	}

	public record Pedido(String acao, int n, String texto) implements CustomPacketPayload {
		static final Type<Pedido> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "lazer_pedido"));
		static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC = StreamCodec.of((b, v) -> {
			b.writeUtf(v.acao, 32);
			b.writeVarInt(v.n);
			b.writeUtf(v.texto, 256);
		}, b -> new Pedido(b.readUtf(32), b.readVarInt(), b.readUtf(256)));

		@Override
		public Type<Pedido> type() {
			return TYPE;
		}
	}

	static void registrar(RegisterPayloadHandlersEvent e) {
		var r = e.registrar(ModEspiritismoMinecraftMod.MODID).versioned("lazer-1");
		r.playToClient(Quadro.TYPE, Quadro.CODEC, (m, c) -> c.enqueueWork(() -> Cliente.receber(m)));
		r.playToServer(Pedido.TYPE, Pedido.CODEC, (m, c) -> c.enqueueWork(() -> {
			if (c.player() instanceof ServerPlayer p)
				Programa.pedido(p, m);
		}));
	}

	public static void mandar(ServerPlayer p, String tela, CompoundTag dados) {
		if (p.connection != null && p.connection.hasChannel(Quadro.TYPE)) // jogador de teste não tem tela
			PacketDistributor.sendToPlayer(p, new Quadro(tela, dados));
	}

	private static final class Cliente {
		static void receber(Quadro q) {
			net.mcreator.modespiritismominecraft.espiritismo.lazer.client.ClienteLazer.receber(q);
		}
	}
}
