package net.mcreator.modespiritismominecraft.espiritismo.jornadas;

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

/** Pacotes da Central de Jornadas. */
@EventBusSubscriber
public final class PacotesJornadas {
	private PacotesJornadas() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	private static final int TEXTO = 512;

	private static final StreamCodec<RegistryFriendlyByteBuf, Central.Item> ITEM = StreamCodec.of((b, i) -> {
		b.writeUtf(i.id(), TEXTO);
		b.writeUtf(i.capitulo(), TEXTO);
		b.writeUtf(i.titulo(), TEXTO);
		b.writeVarInt(i.estado());
		b.writeUtf(i.lugar(), TEXTO);
		b.writeUtf(i.chegar(), TEXTO);
		b.writeUtf(i.objetivo(), TEXTO);
		b.writeUtf(i.aprende(), TEXTO);
		b.writeUtf(i.referencia(), TEXTO);
	}, b -> new Central.Item(b.readUtf(TEXTO), b.readUtf(TEXTO), b.readUtf(TEXTO), b.readVarInt(), b.readUtf(TEXTO), b.readUtf(TEXTO), b.readUtf(TEXTO), b.readUtf(TEXTO), b.readUtf(TEXTO)));

	/** Servidor → cliente: abre a central. */
	public record Abrir(String seguindo, int lugares, int totalLugares, List<Central.Item> itens) implements CustomPacketPayload {
		public static final Type<Abrir> TYPE = new Type<>(id("jornadas_abrir"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Abrir> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Abrir::seguindo, ByteBufCodecs.VAR_INT, Abrir::lugares,
				ByteBufCodecs.VAR_INT, Abrir::totalLugares, ITEM.apply(ByteBufCodecs.list(512)), Abrir::itens, Abrir::new);

		@Override
		public Type<Abrir> type() {
			return TYPE;
		}
	}

	private static final StreamCodec<RegistryFriendlyByteBuf, Guia.Linha> LINHA = StreamCodec.of((b, l) -> {
		b.writeByte(l.tipo());
		b.writeUtf(l.texto(), TEXTO);
		b.writeUtf(l.missao(), 64);
	}, b -> new Guia.Linha(b.readByte(), b.readUtf(TEXTO), b.readUtf(64)));

	private static final StreamCodec<RegistryFriendlyByteBuf, Guia.Pagina> PAGINA = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Guia.Pagina::titulo, LINHA.apply(ByteBufCodecs.list(512)),
			Guia.Pagina::linhas, Guia.Pagina::new);

	/** Servidor → cliente: abre o Livro de Missões. */
	public record AbrirGuia(int pagina, List<Guia.Pagina> paginas) implements CustomPacketPayload {
		public static final Type<AbrirGuia> TYPE = new Type<>(id("jornadas_guia"));
		public static final StreamCodec<RegistryFriendlyByteBuf, AbrirGuia> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, AbrirGuia::pagina, PAGINA.apply(ByteBufCodecs.list(32)), AbrirGuia::paginas,
				AbrirGuia::new);

		@Override
		public Type<AbrirGuia> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: título da missão seguida, para o HUD ("" = nenhuma). */
	public record Seguindo(String titulo) implements CustomPacketPayload {
		public static final Type<Seguindo> TYPE = new Type<>(id("jornadas_seguindo"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Seguindo> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(TEXTO), Seguindo::titulo, Seguindo::new);

		@Override
		public Type<Seguindo> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: ação da tela ({@link Central#ABRIR} etc.). */
	public record Acao(int acao, String id) implements CustomPacketPayload {
		public static final Type<Acao> TYPE = new Type<>(PacotesJornadas.id("jornadas_acao"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Acao> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Acao::acao, ByteBufCodecs.stringUtf8(64), Acao::id, Acao::new);

		@Override
		public Type<Acao> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("jornadas-2");
		r.playToClient(Abrir.TYPE, Abrir.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.abrir(msg)));
		r.playToClient(AbrirGuia.TYPE, AbrirGuia.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.guia(msg)));
		r.playToClient(Seguindo.TYPE, Seguindo.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.seguindo(msg)));
		r.playToServer(Acao.TYPE, Acao.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				Central.tratar(sp, msg.acao(), msg.id());
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	static final class Cliente {
		static void abrir(Abrir msg) {
			net.mcreator.modespiritismominecraft.espiritismo.jornadas.client.TelaJornadas.abrir(msg);
		}

		static void guia(AbrirGuia msg) {
			net.mcreator.modespiritismominecraft.espiritismo.jornadas.client.TelaGuia.abrir(msg);
		}

		static void seguindo(Seguindo msg) {
			net.mcreator.modespiritismominecraft.espiritismo.jornadas.client.ClienteJornadas.seguindo = msg.titulo();
		}
	}
}
