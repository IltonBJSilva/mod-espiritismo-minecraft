package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Rede do bônus-hora: o servidor conta o que mostrar; o cliente pede, e tudo é conferido de novo no servidor. */
@EventBusSubscriber
public final class PacotesBonus {
	/** O que vai do servidor: a ficha, o turno em curso, uma conversa do turno, ou um cartão que passa. */
	public static final int FICHA = 0, TURNO = 1, CONVERSA = 2, CARTAO = 3;
	/** Pedidos do cliente. */
	public static final int COMECAR = 0, PARAR = 1, INTERAGIR = 2, RESPONDER = 3, RESERVAR = 4, MORAR = 5, DECORAR = 6, INTERCEDER = 7, CARTA = 8, IR_PARA_CASA = 9;

	private PacotesBonus() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, s);
	}

	public record Mostrar(int tipo, CompoundTag dados) implements CustomPacketPayload {
		public static final Type<Mostrar> TYPE = new Type<>(id("bonus_mostrar"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Mostrar> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Mostrar::tipo, ByteBufCodecs.COMPOUND_TAG, Mostrar::dados, Mostrar::new);

		@Override
		public Type<Mostrar> type() {
			return TYPE;
		}
	}

	public record Pedido(int acao, String texto, int n) implements CustomPacketPayload {
		public static final Type<Pedido> TYPE = new Type<>(id("bonus_pedido"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pedido::acao, ByteBufCodecs.stringUtf8(260), Pedido::texto, ByteBufCodecs.VAR_INT, Pedido::n, Pedido::new);

		@Override
		public Type<Pedido> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		var r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("bonus-1").optional();
		r.playToClient(Mostrar.TYPE, Mostrar.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.mostrar(m)));
		r.playToServer(Pedido.TYPE, Pedido.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer p)
				Usos.pedir(p, m.acao(), m.texto(), m.n());
		}));
	}

	static void enviar(ServerPlayer p, int tipo, CompoundTag dados) {
		if (p.connection != null && p.connection.hasChannel(Mostrar.TYPE))
			PacketDistributor.sendToPlayer(p, new Mostrar(tipo, dados));
	}

	/** Um cartão que passa no alto da tela. */
	static void cartao(ServerPlayer p, String titulo, String texto) {
		CompoundTag t = new CompoundTag();
		t.putString("titulo", titulo);
		t.putString("texto", texto);
		enviar(p, CARTAO, t);
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void mostrar(Mostrar m) {
			net.mcreator.modespiritismominecraft.espiritismo.bonus.client.TurnoCliente.receber(m);
		}
	}
}
