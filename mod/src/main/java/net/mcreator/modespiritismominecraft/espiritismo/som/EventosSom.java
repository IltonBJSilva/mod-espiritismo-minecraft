package net.mcreator.modespiritismominecraft.espiritismo.som;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;

import java.util.Map;
import java.util.WeakHashMap;

/** Lado do servidor: descobre a {@link Cena} de cada jogador e avisa o cliente só quando ela muda. */
@EventBusSubscriber
public final class EventosSom {
	private static final int INTERVALO = 40;
	private static final Map<Player, Cena> ENVIADA = new WeakHashMap<>();

	private EventosSom() {
	}

	/** Servidor → cliente. */
	public record Mudou(int trilha, int leito) implements CustomPacketPayload {
		public static final Type<Mudou> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "som_cena"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Mudou> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Mudou::trilha, ByteBufCodecs.VAR_INT, Mudou::leito, Mudou::new);

		@Override
		public Type<Mudou> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void pacotes(RegisterPayloadHandlersEvent event) {
		event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("som-1").optional().playToClient(Mudou.TYPE, Mudou.CODEC,
				(msg, ctx) -> ctx.enqueueWork(() -> Cliente.mudou(new Cena(Trilha.porIndice(msg.trilha()), Leito.porIndice(msg.leito())))));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	static final class Cliente {
		static void mudou(Cena c) {
			net.mcreator.modespiritismominecraft.espiritismo.som.client.ClienteSom.cena(c);
		}
	}

	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer p) || (p.tickCount + p.getId() + INTERVALO / 2) % INTERVALO != 0)
			return;
		if (p.connection == null || !p.connection.hasChannel(Mudou.TYPE))
			return;
		Cena antes = ENVIADA.getOrDefault(p, Cena.VAZIA), agora = Cena.atual(p, antes);
		if (agora.equals(antes) && ENVIADA.containsKey(p))
			return;
		ENVIADA.put(p, agora);
		PacketDistributor.sendToPlayer(p, new Mudou(agora.trilha().ordinal(), agora.leito().ordinal()));
	}

	@SubscribeEvent
	public static void aoMudarDePlano(PlayerEvent.PlayerChangedDimensionEvent event) {
		ENVIADA.remove(event.getEntity());
		if (event.getTo() != Planos.NOSSO_LAR || !(event.getEntity() instanceof ServerPlayer p))
			return;
		// O cliente cala todos os sons ao trocar de mundo: espera a tela de carregamento passar.
		ModEspiritismoMinecraftMod.queueServerWork(50, () -> {
			if (!p.hasDisconnected() && p.isAlive() && p.level().dimension() == Planos.NOSSO_LAR)
				Sons.chegadaNossoLar(p);
		});
	}
}
