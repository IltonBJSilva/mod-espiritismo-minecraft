package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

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

/** Pacotes de rede da área "narrativa": abrir Diário e Mapa (servidor → cliente) e ações dessas telas (cliente → servidor). */
public final class PacotesNarrativa {
	private PacotesNarrativa() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	private static final StreamCodec<RegistryFriendlyByteBuf, Diario.Pagina> PAGINA = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Diario.Pagina::titulo,
			ByteBufCodecs.stringUtf8(1024).apply(ByteBufCodecs.list(512)), Diario.Pagina::linhas, Diario.Pagina::new);

	private static final StreamCodec<RegistryFriendlyByteBuf, Mapa.Ponto> PONTO = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Mapa.Ponto::nome, ByteBufCodecs.VAR_LONG,
			Mapa.Ponto::pos, ByteBufCodecs.VAR_INT, Mapa.Ponto::tipo, Mapa.Ponto::new);

	/** Servidor → cliente: páginas do Diário já montadas e a página a mostrar. */
	public record AbrirDiario(int pagina, List<Diario.Pagina> paginas) implements CustomPacketPayload {
		public static final Type<AbrirDiario> TYPE = new Type<>(id("narrativa_diario"));
		public static final StreamCodec<RegistryFriendlyByteBuf, AbrirDiario> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, AbrirDiario::pagina,
				PAGINA.apply(ByteBufCodecs.list(16)), AbrirDiario::paginas, AbrirDiario::new);

		@Override
		public Type<AbrirDiario> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: pontos do mapa na dimensão atual. */
	public record AbrirMapa(String titulo, List<Mapa.Ponto> pontos) implements CustomPacketPayload {
		public static final Type<AbrirMapa> TYPE = new Type<>(id("narrativa_mapa"));
		public static final StreamCodec<RegistryFriendlyByteBuf, AbrirMapa> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), AbrirMapa::titulo,
				PONTO.apply(ByteBufCodecs.list(96)), AbrirMapa::pontos, AbrirMapa::new);

		@Override
		public Type<AbrirMapa> type() {
			return TYPE;
		}
	}

	public static final int REFLEXAO = 0, APAGAR_REFLEXAO = 1, MENTOR = 2, MAPA_OBJETIVO = 3;

	/** Cliente → servidor: ação numa das telas. Tudo é validado no servidor. */
	public record Acao(int tipo, String texto, long n) implements CustomPacketPayload {
		public static final Type<Acao> TYPE = new Type<>(id("narrativa_acao"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Acao> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Acao::tipo,
				ByteBufCodecs.stringUtf8(DadosNarrativa.MAX_TEXTO * 4), Acao::texto, ByteBufCodecs.VAR_LONG, Acao::n, Acao::new);

		@Override
		public Type<Acao> type() {
			return TYPE;
		}
	}

	static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("narrativa-1");
		r.playToClient(AbrirDiario.TYPE, AbrirDiario.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.diario(msg)));
		r.playToClient(AbrirMapa.TYPE, AbrirMapa.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.mapa(msg)));
		r.playToServer(Acao.TYPE, Acao.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				tratar(sp, msg);
		}));
	}

	static void tratar(ServerPlayer p, Acao msg) {
		switch (msg.tipo()) {
			case REFLEXAO -> {
				DadosNarrativa.anotar(p, msg.texto());
				Diario.abrir(p, paginaDe(p, Diario.REFLEXOES));
			}
			case APAGAR_REFLEXAO -> {
				DadosNarrativa.apagarReflexao(p, (int) msg.n());
				Diario.abrir(p, paginaDe(p, Diario.REFLEXOES));
			}
			case MENTOR -> {
				if (Mentoria.consultar(p))
					Diario.abrir(p, paginaDe(p, Diario.MENTOR));
			}
			case MAPA_OBJETIVO -> Mapa.marcarObjetivo(p, msg.n());
			default -> {
			}
		}
	}

	private static int paginaDe(ServerPlayer p, String titulo) {
		List<Diario.Pagina> l = Diario.montar(p);
		for (int i = 0; i < l.size(); i++)
			if (l.get(i).titulo().equals(titulo))
				return i;
		return 0;
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	static final class Cliente {
		static void diario(AbrirDiario msg) {
			net.mcreator.modespiritismominecraft.espiritismo.narrativa.client.TelaDiario.abrir(msg.pagina(), msg.paginas());
		}

		static void mapa(AbrirMapa msg) {
			net.mcreator.modespiritismominecraft.espiritismo.narrativa.client.TelaMapa.abrir(msg.titulo(), msg.pontos());
		}
	}
}
