package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;

/** Rede da convivência: balões e a tela de conversa. O servidor manda os textos e confere cada escolha. */
@EventBusSubscriber
public final class PacotesConvivio {
	private static final int TEXTO = 1024;

	private PacotesConvivio() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	/** Servidor → cliente: {@code texto} sobre a cabeça da entidade por {@code ticks}. {@code tom}: 0 conversa, 1 atrito, 2 carinho. */
	public record Balao(int entidade, String texto, int ticks, int tom) implements CustomPacketPayload {
		public static final Type<Balao> TYPE = new Type<>(id("convivio_balao"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Balao> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Balao::entidade, ByteBufCodecs.stringUtf8(TEXTO), Balao::texto, ByteBufCodecs.VAR_INT, Balao::ticks,
				ByteBufCodecs.VAR_INT, Balao::tom, Balao::new);

		@Override
		public Type<Balao> type() {
			return TYPE;
		}
	}

	/** @param chance 0 a 100, ou -1 sem teste */
	public record Escolha(int atitude, String texto, int chance) {
		static final StreamCodec<RegistryFriendlyByteBuf, Escolha> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Escolha::atitude, ByteBufCodecs.stringUtf8(TEXTO), Escolha::texto, ByteBufCodecs.VAR_INT, e -> e.chance + 1,
				(a, t, c) -> new Escolha(a, t, c - 1));
	}

	/** Servidor → cliente: mostra (ou atualiza) a conversa. Sem escolhas, a tela se despede e fecha. */
	public record Mostrar(int entidade, int passo, String nome, String papel, int confianca, String fala, String motivo, List<Escolha> escolhas) implements CustomPacketPayload {
		public static final Type<Mostrar> TYPE = new Type<>(id("convivio_mostrar"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Mostrar> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Mostrar::entidade, ByteBufCodecs.VAR_INT, Mostrar::passo, ByteBufCodecs.stringUtf8(128), Mostrar::nome,
				ByteBufCodecs.stringUtf8(128), Mostrar::papel, ByteBufCodecs.INT, Mostrar::confianca, ByteBufCodecs.stringUtf8(TEXTO), Mostrar::fala, ByteBufCodecs.stringUtf8(TEXTO), Mostrar::motivo,
				Escolha.CODEC.apply(ByteBufCodecs.list(12)), Mostrar::escolhas, Mostrar::new);

		@Override
		public Type<Mostrar> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: a resposta escolhida no {@code passo}; opção -1 = saiu da conversa. */
	public record Responder(int passo, int opcao) implements CustomPacketPayload {
		public static final Type<Responder> TYPE = new Type<>(id("convivio_responder"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Responder> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Responder::passo, ByteBufCodecs.INT, Responder::opcao, Responder::new);

		@Override
		public Type<Responder> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("convivio-1");
		r.playToClient(Balao.TYPE, Balao.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.balao(msg)));
		r.playToClient(Mostrar.TYPE, Mostrar.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.mostrar(msg)));
		r.playToServer(Responder.TYPE, Responder.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				Conversas.responder(sp, msg.passo(), msg.opcao());
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void balao(Balao b) {
			net.mcreator.modespiritismominecraft.espiritismo.convivio.client.Baloes.receber(b);
		}

		static void mostrar(Mostrar m) {
			net.mcreator.modespiritismominecraft.espiritismo.convivio.client.TelaConversa.receber(m);
		}
	}
}
