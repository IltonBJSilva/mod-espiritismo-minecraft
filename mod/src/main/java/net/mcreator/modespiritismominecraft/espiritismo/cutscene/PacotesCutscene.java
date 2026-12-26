package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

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
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;

/** Rede das cenas: o servidor manda tocar; o cliente conta quando começou e quando acabou. */
@EventBusSubscriber
public final class PacotesCutscene {
	/** O que o cliente conta em {@link Aviso}. */
	public static final int COMECOU = 0, FIM = 1, PULOU = 2, DESLIGADA = 3, OCUPADO = 4;

	private PacotesCutscene() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	/** Servidor → cliente. {@code pontos}: lugares do mundo que o roteiro usa; {@code a} e {@code b}: nome e aparência, quando há. */
	public record Tocar(int sessao, String cena, boolean revendo, List<Vec3> pontos, int entidade, String a, String b) implements CustomPacketPayload {
		public static final Type<Tocar> TYPE = new Type<>(id("cena_tocar"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Tocar> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Tocar::sessao, ByteBufCodecs.stringUtf8(64), Tocar::cena, ByteBufCodecs.BOOL, Tocar::revendo,
				Vec3.STREAM_CODEC.apply(ByteBufCodecs.list(8)), Tocar::pontos, ByteBufCodecs.INT, Tocar::entidade, ByteBufCodecs.stringUtf8(128), Tocar::a, ByteBufCodecs.stringUtf8(128), Tocar::b, Tocar::new);

		@Override
		public Type<Tocar> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: a cena acaba agora. */
	public record Parar(int sessao) implements CustomPacketPayload {
		public static final Type<Parar> TYPE = new Type<>(id("cena_parar"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Parar> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Parar::sessao, Parar::new);

		@Override
		public Type<Parar> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor. */
	public record Aviso(int sessao, int oQue) implements CustomPacketPayload {
		public static final Type<Aviso> TYPE = new Type<>(id("cena_aviso"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Aviso> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Aviso::sessao, ByteBufCodecs.VAR_INT, Aviso::oQue, Aviso::new);

		@Override
		public Type<Aviso> type() {
			return TYPE;
		}
	}

	/** {@code porque}: vazio se dá para rever aqui e agora; senão, o motivo. */
	public record Linha(String cena, boolean vista, String porque) {
		static final StreamCodec<RegistryFriendlyByteBuf, Linha> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Linha::cena, ByteBufCodecs.BOOL, Linha::vista, ByteBufCodecs.stringUtf8(256), Linha::porque, Linha::new);
	}

	/** Servidor → cliente: abre a tela das cenas. */
	public record Lista(List<Linha> linhas) implements CustomPacketPayload {
		public static final Type<Lista> TYPE = new Type<>(id("cena_lista"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Lista> CODEC = StreamCodec.composite(Linha.CODEC.apply(ByteBufCodecs.list(64)), Lista::linhas, Lista::new);

		@Override
		public Type<Lista> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: rever uma cena ou, com o nome vazio, abrir a lista. */
	public record Pedir(String cena) implements CustomPacketPayload {
		public static final Type<Pedir> TYPE = new Type<>(id("cena_pedir"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pedir> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Pedir::cena, Pedir::new);

		@Override
		public Type<Pedir> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("cenas-1");
		r.playToClient(Tocar.TYPE, Tocar.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.tocar(msg)));
		r.playToClient(Parar.TYPE, Parar.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.parar(msg)));
		r.playToClient(Lista.TYPE, Lista.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.lista(msg)));
		r.playToServer(Aviso.TYPE, Aviso.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				Cutscenes.aviso(sp, msg.sessao(), msg.oQue());
		}));
		r.playToServer(Pedir.TYPE, Pedir.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp) {
				if (msg.cena().isEmpty())
					Cutscenes.abrirLista(sp);
				else
					Cutscenes.rever(sp, msg.cena());
			}
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void tocar(Tocar m) {
			net.mcreator.modespiritismominecraft.espiritismo.cutscene.client.Diretor.receber(m);
		}

		static void parar(Parar m) {
			net.mcreator.modespiritismominecraft.espiritismo.cutscene.client.Diretor.parar(m.sessao());
		}

		static void lista(Lista m) {
			net.mcreator.modespiritismominecraft.espiritismo.cutscene.client.TelaCenas.abrir(m);
		}
	}
}
