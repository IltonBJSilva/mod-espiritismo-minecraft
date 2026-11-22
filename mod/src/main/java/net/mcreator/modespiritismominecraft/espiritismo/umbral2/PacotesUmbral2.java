package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Pacotes do Umbral 2.0: aviso de conteúdo, painel/diário, transição do comboio e preferências do cliente. */
@EventBusSubscriber
public final class PacotesUmbral2 {
	public static final int PAINEL_VALE = 0, PAINEL_COLONIA = 1, PAINEL_DIARIO = 2;

	private PacotesUmbral2() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	/** Servidor → cliente: abrir a tela de aviso (CVV 188 / SAMU 192) com Continuar / Prefiro não ir / Ocultar. */
	public record AbrirAviso() implements CustomPacketPayload {
		public static final Type<AbrirAviso> TYPE = new Type<>(id("umb2_abrir_aviso"));
		public static final StreamCodec<RegistryFriendlyByteBuf, AbrirAviso> CODEC = StreamCodec.unit(new AbrirAviso());

		@Override
		public Type<AbrirAviso> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: abrir o painel de estudo (0 Vale, 1 Colônia, 2 diário "Cuidado com você"). */
	public record AbrirPainel(int tipo) implements CustomPacketPayload {
		public static final Type<AbrirPainel> TYPE = new Type<>(id("umb2_abrir_painel"));
		public static final StreamCodec<RegistryFriendlyByteBuf, AbrirPainel> CODEC = ByteBufCodecs.VAR_INT.map(AbrirPainel::new, AbrirPainel::tipo).cast();

		@Override
		public Type<AbrirPainel> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: transição do comboio (persianas fechadas) por alguns segundos. */
	public record Comboio() implements CustomPacketPayload {
		public static final Type<Comboio> TYPE = new Type<>(id("umb2_comboio"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Comboio> CODEC = StreamCodec.unit(new Comboio());

		@Override
		public Type<Comboio> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: resposta ao aviso (0 continuar, 1 prefiro não ir, 2 ocultar). */
	public record RespostaAviso(int resposta) implements CustomPacketPayload {
		public static final Type<RespostaAviso> TYPE = new Type<>(id("umb2_resposta_aviso"));
		public static final StreamCodec<RegistryFriendlyByteBuf, RespostaAviso> CODEC = ByteBufCodecs.VAR_INT.map(RespostaAviso::new, RespostaAviso::resposta).cast();

		@Override
		public Type<RespostaAviso> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: opção de cliente "ocultar conteúdo sensível" (Vale). */
	public record PreferenciaVale(boolean ocultar) implements CustomPacketPayload {
		public static final Type<PreferenciaVale> TYPE = new Type<>(id("umb2_preferencia_vale"));
		public static final StreamCodec<RegistryFriendlyByteBuf, PreferenciaVale> CODEC = ByteBufCodecs.BOOL.map(PreferenciaVale::new, PreferenciaVale::ocultar).cast();

		@Override
		public Type<PreferenciaVale> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("1").optional();
		r.playToClient(AbrirAviso.TYPE, AbrirAviso.CODEC, (msg, ctx) -> ctx.enqueueWork(Cliente::aviso));
		r.playToClient(AbrirPainel.TYPE, AbrirPainel.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.painel(msg.tipo())));
		r.playToClient(Comboio.TYPE, Comboio.CODEC, (msg, ctx) -> ctx.enqueueWork(Cliente::comboio));
		r.playToServer(RespostaAviso.TYPE, RespostaAviso.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				ValeSombras.responderAviso(sp, msg.resposta());
		}));
		r.playToServer(PreferenciaVale.TYPE, PreferenciaVale.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				ValeSombras.ocultar(sp, msg.ocultar());
		}));
	}

	/** Envia só se o cliente tiver o canal (mock players de teste e clientes sem o mod não quebram). */
	public static void enviar(ServerPlayer p, CustomPacketPayload payload) {
		try {
			if (p.connection != null && p.connection.hasChannel(payload))
				PacketDistributor.sendToPlayer(p, payload);
		} catch (RuntimeException e) {
			ModEspiritismoMinecraftMod.LOGGER.debug("PacotesUmbral2: não enviado a {}: {}", p.getName().getString(), e.toString());
		}
	}

	/** Isolado para não carregar código de cliente no servidor dedicado. */
	static final class Cliente {
		static void aviso() {
			net.mcreator.modespiritismominecraft.espiritismo.umbral2.client.TelaAviso.abrir();
		}

		static void painel(int tipo) {
			net.mcreator.modespiritismominecraft.espiritismo.umbral2.client.TelaPainel.abrir(tipo);
		}

		static void comboio() {
			net.mcreator.modespiritismominecraft.espiritismo.umbral2.client.TelaComboio.abrir();
		}
	}
}
