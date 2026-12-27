package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;

/** Conversa entre o servidor e as telas desta área: o servidor manda o que mostrar; a tela só pede. */
@EventBusSubscriber
public final class Canal {
	private Canal() {
	}

	private static Identifier id(String p) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, p);
	}

	/** Servidor → cliente: abre ou atualiza {@code tela}. */
	public record Mostrar(String tela, CompoundTag dados) implements CustomPacketPayload {
		public static final Type<Mostrar> TYPE = new Type<>(id("oficios_mostrar"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Mostrar> CODEC = StreamCodec.of((b, m) -> {
			b.writeUtf(m.tela, 32);
			b.writeNbt(m.dados);
		}, b -> {
			String t = b.readUtf(32);
			CompoundTag d = b.readNbt();
			return new Mostrar(t, d == null ? new CompoundTag() : d);
		});

		@Override
		public Type<Mostrar> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor. */
	public record Pedir(String acao, String qual, int n) implements CustomPacketPayload {
		public static final Type<Pedir> TYPE = new Type<>(id("oficios_pedir"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pedir> CODEC = StreamCodec.of((b, p) -> {
			b.writeUtf(p.acao, 32);
			b.writeUtf(p.qual, 64);
			b.writeInt(p.n);
		}, b -> new Pedir(b.readUtf(32), b.readUtf(64), b.readInt()));

		@Override
		public Type<Pedir> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("oficios-1");
		r.playToClient(Mostrar.TYPE, Mostrar.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.mostrar(msg)));
		r.playToServer(Pedir.TYPE, Pedir.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer p)
				tratar(p, msg);
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void mostrar(Mostrar m) {
			net.mcreator.modespiritismominecraft.espiritismo.oficios.client.ClienteOficios.receber(m.tela, m.dados);
		}
	}

	static void mandar(ServerPlayer p, String tela, CompoundTag dados) {
		Mostrar m = new Mostrar(tela, dados);
		if (p.connection != null && p.connection.hasChannel(m)) // jogador de teste não tem tela
			PacketDistributor.sendToPlayer(p, m);
	}

	/** Cartão que aparece no alto da tela por alguns segundos, com o ícone de {@code item}. */
	public static void cartao(ServerPlayer p, String item, String titulo, String texto) {
		CompoundTag t = new CompoundTag();
		t.putString("item", item);
		t.putString("titulo", titulo);
		t.putString("texto", texto);
		mandar(p, "cartao", t);
	}

	static void tratar(ServerPlayer p, Pedir m) {
		if (!p.isAlive() || !Estados.encarnado(p))
			return;
		switch (m.acao) {
			case "profissao" -> Agencia.escolher(p, m.qual);
			case "turno" -> Agencia.turno(p, m.n > 0);
			case "largar" -> Servicos.desistir(p);
			case "voluntario" -> Agencia.voluntario(p, Tarefa.de(m.qual));
			case "celular" -> Celular.abrir(p, m.qual);
			case "taxi" -> Taxi.chamar(p, m.n);
			case "emergencia" -> Emergencia.ligar(p, m.n);
			case "ligar" -> Celular.ligar(p, m.qual, false);
			case "chamar" -> Celular.ligar(p, m.qual, true);
			case "jornal" -> Jornal.comprar(p);
			case "foto" -> Servicos.fotografar(p);
			case "mapa" -> net.mcreator.modespiritismominecraft.espiritismo.gps.Gps.abrir(p);
			case "ir" -> Celular.irAte(p, m.qual);
			case "voto" -> Projetos.votar(p, m.n);
			case "doar" -> Projetos.doar(p, m.n);
			case "material" -> Projetos.material(p);
			default -> {
			}
		}
	}
}
