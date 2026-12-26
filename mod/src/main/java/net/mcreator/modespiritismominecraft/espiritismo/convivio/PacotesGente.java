package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;

/** Rede da vida dos moradores: diário de pessoas e a camada espiritual das casas. */
@EventBusSubscriber
public final class PacotesGente {
	private PacotesGente() {
	}

	private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> tipo(String id) {
		return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "gente_" + id));
	}

	/** Cliente → servidor: abrir o diário de pessoas. */
	public record PedirDiario() implements CustomPacketPayload {
		public static final Type<PedirDiario> TYPE = tipo("pedir_diario");
		static final StreamCodec<RegistryFriendlyByteBuf, PedirDiario> CODEC = StreamCodec.unit(new PedirDiario());

		@Override
		public Type<PedirDiario> type() {
			return TYPE;
		}
	}

	/** Uma pessoa do diário, com os textos prontos. {@code grupo}: 1 = da família do jogador. */
	public record Linha(String visual, String nome, String papel, int confianca, String humor, int cor, String endereco, int x, int z, int grupo, List<String> familia, List<String> sabe, List<String> pendente) {
		static void escrever(FriendlyByteBuf b, Linha l) {
			b.writeUtf(l.visual).writeUtf(l.nome).writeUtf(l.papel).writeInt(l.confianca);
			b.writeUtf(l.humor).writeInt(l.cor);
			b.writeUtf(l.endereco).writeInt(l.x).writeInt(l.z).writeInt(l.grupo);
			b.writeCollection(l.familia, FriendlyByteBuf::writeUtf);
			b.writeCollection(l.sabe, FriendlyByteBuf::writeUtf);
			b.writeCollection(l.pendente, FriendlyByteBuf::writeUtf);
		}

		static Linha ler(FriendlyByteBuf b) {
			return new Linha(b.readUtf(), b.readUtf(), b.readUtf(), b.readInt(), b.readUtf(), b.readInt(), b.readUtf(), b.readInt(), b.readInt(), b.readInt(), b.readList(FriendlyByteBuf::readUtf), b.readList(FriendlyByteBuf::readUtf),
					b.readList(FriendlyByteBuf::readUtf));
		}
	}

	/** Servidor → cliente. {@code semFicha}: pessoas que já confiavam no jogador antes de o diário existir. */
	public record Diario(List<Linha> gente, int semFicha) implements CustomPacketPayload {
		public static final Type<Diario> TYPE = tipo("diario");
		static final StreamCodec<RegistryFriendlyByteBuf, Diario> CODEC = StreamCodec.of((b, d) -> {
			b.writeCollection(d.gente, Linha::escrever);
			b.writeInt(d.semFicha);
		}, b -> new Diario(b.readList(Linha::ler), b.readInt()));

		@Override
		public Type<Diario> type() {
			return TYPE;
		}
	}

	/** O ambiente de uma casa: a caixa do prédio, a cor e a força (0 a 100). */
	public record Casa(int x0, int y0, int z0, int x1, int y1, int z1, int cor, int forca, String nome) {
	}

	/** Servidor → cliente: o que só o Espírito vê. */
	public record Camada(List<Casa> casas) implements CustomPacketPayload {
		public static final Type<Camada> TYPE = tipo("camada");
		static final StreamCodec<RegistryFriendlyByteBuf, Camada> CODEC = StreamCodec.of((b, c) -> {
			b.writeCollection(c.casas, (q, k) -> {
				for (int i : new int[]{k.x0, k.y0, k.z0, k.x1, k.y1, k.z1, k.cor, k.forca})
					q.writeInt(i);
				q.writeUtf(k.nome);
			});
		}, b -> new Camada(b.readList(q -> new Casa(q.readInt(), q.readInt(), q.readInt(), q.readInt(), q.readInt(), q.readInt(), q.readInt(), q.readInt(), q.readUtf()))));

		@Override
		public Type<Camada> type() {
			return TYPE;
		}
	}

	/** Só envia a quem tem o mod (jogadores de teste não têm). */
	static void enviar(ServerPlayer sp, CustomPacketPayload m) {
		if (sp.connection != null && sp.connection.hasChannel(m))
			PacketDistributor.sendToPlayer(sp, m);
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		var r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("gente-1");
		r.playToClient(Diario.TYPE, Diario.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.diario(m)));
		r.playToClient(Camada.TYPE, Camada.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.camada(m)));
		r.playToServer(PedirDiario.TYPE, PedirDiario.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				Diarios.abrir(sp);
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void diario(Diario m) {
			net.mcreator.modespiritismominecraft.espiritismo.convivio.client.TelaPessoas.receber(m);
		}

		static void camada(Camada m) {
			net.mcreator.modespiritismominecraft.espiritismo.convivio.client.CamadaEspiritual.receber(m);
		}
	}
}
