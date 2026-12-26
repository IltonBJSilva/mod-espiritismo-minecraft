package net.mcreator.modespiritismominecraft.espiritismo.depuracao;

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

/** Pacotes da Ferramenta do Desenvolvedor. O cliente só devolve o id de uma ação do catálogo; o servidor confere a permissão. */
@EventBusSubscriber
public final class PacotesDev {
	private static final int TEXTO = 512;

	private PacotesDev() {
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, s);
	}

	/** Uma linha do menu. */
	public record Linha(String id, String aba, String nome, String dica) {
		static final StreamCodec<RegistryFriendlyByteBuf, Linha> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(TEXTO), Linha::id, ByteBufCodecs.stringUtf8(TEXTO), Linha::aba,
				ByteBufCodecs.stringUtf8(TEXTO), Linha::nome, ByteBufCodecs.stringUtf8(TEXTO), Linha::dica, Linha::new);
	}

	/** Servidor → cliente: abre o menu. */
	public record Abrir(String estado, List<Linha> linhas) implements CustomPacketPayload {
		public static final Type<Abrir> TYPE = new Type<>(id("dev_abrir"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Abrir> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(TEXTO), Abrir::estado, Linha.CODEC.apply(ByteBufCodecs.list(4096)),
				Abrir::linhas, Abrir::new);

		@Override
		public Type<Abrir> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: problemas achados no servidor; o cliente acrescenta os dele e mostra o resultado. */
	public record Relatorio(int conferidos, List<String> problemas) implements CustomPacketPayload {
		public static final Type<Relatorio> TYPE = new Type<>(id("dev_relatorio"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Relatorio> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Relatorio::conferidos,
				ByteBufCodecs.stringUtf8(TEXTO).<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(1024)), Relatorio::problemas, Relatorio::new);

		@Override
		public Type<Relatorio> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: executa a ação. */
	public record Executar(String acao) implements CustomPacketPayload {
		public static final Type<Executar> TYPE = new Type<>(PacotesDev.id("dev_executar"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Executar> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(TEXTO), Executar::acao, Executar::new);

		@Override
		public Type<Executar> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("dev-1");
		r.playToClient(Abrir.TYPE, Abrir.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.abrir(m)));
		r.playToClient(Relatorio.TYPE, Relatorio.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.relatorio(m)));
		r.playToServer(Executar.TYPE, Executar.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				Acoes.executar(sp, m.acao());
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void abrir(Abrir m) {
			net.mcreator.modespiritismominecraft.espiritismo.depuracao.client.TelaDev.abrir(m);
		}

		static void relatorio(Relatorio m) {
			net.mcreator.modespiritismominecraft.espiritismo.depuracao.client.DiagnosticoCliente.mostrar(m);
		}
	}
}
