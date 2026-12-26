package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Rede dos aparelhos: o servidor manda o que mostrar; o cliente pede, e o servidor confere tudo de novo. */
@EventBusSubscriber
public final class Pacotes {
	/** Tipo de {@link Mostrar} que fala do voo de treino, e não de uma tela. */
	public static final int VOO = 100;

	private Pacotes() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, s);
	}

	/** Servidor → cliente: abre ou atualiza a tela do aparelho em {@code pos}. */
	public record Mostrar(BlockPos pos, int tipo, CompoundTag dados) implements CustomPacketPayload {
		public static final Type<Mostrar> TYPE = new Type<>(id("aparelho_mostrar"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Mostrar> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Mostrar::pos, ByteBufCodecs.VAR_INT, Mostrar::tipo, ByteBufCodecs.COMPOUND_TAG, Mostrar::dados, Mostrar::new);

		@Override
		public Type<Mostrar> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor. */
	public record Pedido(BlockPos pos, int acao, String alvo, int n) implements CustomPacketPayload {
		public static final Type<Pedido> TYPE = new Type<>(id("aparelho_pedido"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Pedido::pos, ByteBufCodecs.VAR_INT, Pedido::acao, ByteBufCodecs.stringUtf8(80), Pedido::alvo, ByteBufCodecs.VAR_INT,
				Pedido::n, Pedido::new);

		@Override
		public Type<Pedido> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		var r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("aparelhos-1").optional();
		r.playToClient(Mostrar.TYPE, Mostrar.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.mostrar(m)));
		r.playToServer(Pedido.TYPE, Pedido.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer p)
				Tecnologia.pedir(p, m.pos(), m.acao(), m.alvo(), m.n());
		}));
	}

	static void enviar(ServerPlayer p, BlockPos pos, int tipo, CompoundTag dados) {
		if (p.connection != null && p.connection.hasChannel(Mostrar.TYPE))
			PacketDistributor.sendToPlayer(p, new Mostrar(pos, tipo, dados));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void mostrar(Mostrar m) {
			net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client.TelaAparelho.receber(m);
		}
	}
}
