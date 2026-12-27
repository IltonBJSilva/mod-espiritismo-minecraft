package net.mcreator.modespiritismominecraft;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.IEventBus;

import net.minecraft.world.entity.player.Player;
import net.minecraft.server.TickTask;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.FriendlyByteBuf;

import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModItems;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModEntities;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModBlocks;

import javax.annotation.Nullable;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.Queue;
import java.util.PriorityQueue;
import java.util.Map;
import java.util.HashMap;
import java.util.Comparator;

import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandle;

import it.unimi.dsi.fastutil.ints.IntObjectPair;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;

@Mod("mod_espiritismo_minecraft")
public class ModEspiritismoMinecraftMod {
	public static final Logger LOGGER = LogManager.getLogger(ModEspiritismoMinecraftMod.class);
	public static final String MODID = "mod_espiritismo_minecraft";

	public ModEspiritismoMinecraftMod(IEventBus modEventBus) {
		// Start of user code block mod constructor
		// End of user code block mod constructor
		NeoForge.EVENT_BUS.register(this);
		modEventBus.addListener(this::registerNetworking);
		ModEspiritismoMinecraftModBlocks.REGISTRY.register(modEventBus);
		ModEspiritismoMinecraftModItems.REGISTRY.register(modEventBus);
		ModEspiritismoMinecraftModEntities.REGISTRY.register(modEventBus);
		ModEspiritismoMinecraftModTabs.REGISTRY.register(modEventBus);
		// Start of user code block mod init
		net.mcreator.modespiritismominecraft.espiritismo.Moralidade.ATTACHMENTS.register(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.seguranca.RegistroSeguranca.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.RegistroBase.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.umbral2.RegistroUmbral2.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.npc.RegistroNpc.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.transito.RegistroTransito.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.cidade.RegistroCidade.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.viagem.RegistroViagem.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.oficios.RegistroOficios.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.moradia.RegistroMoradia.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.tecnologia.RegistroTecnologia.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.bonus.RegistroBonus.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.metropole.RegistroMetropole.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.imprevistos.RegistroImprevistos.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.cutscene.RegistroCutscene.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.colonia.RegistroColonia.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.narrativa.RegistroNarrativa.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.som.Sons.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.leis.RegistroLeis.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.lojapropria.RegistroLoja.registrar(modEventBus);
		net.mcreator.modespiritismominecraft.espiritismo.depuracao.Ferramenta.registrar(modEventBus);
		// End of user code block mod init
	}

	// Start of user code block mod methods
	// End of user code block mod methods
	private static boolean networkingRegistered = false;
	private static final Map<CustomPacketPayload.Type<?>, NetworkMessage<?>> MESSAGES = new HashMap<>();

	private record NetworkMessage<T extends CustomPacketPayload>(StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
	}

	public static <T extends CustomPacketPayload> void addNetworkMessage(CustomPacketPayload.Type<T> id, StreamCodec<? extends FriendlyByteBuf, T> reader, IPayloadHandler<T> handler) {
		if (networkingRegistered)
			throw new IllegalStateException("Cannot register new network messages after networking has been registered");
		MESSAGES.put(id, new NetworkMessage<>(reader, handler));
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private void registerNetworking(final RegisterPayloadHandlersEvent event) {
		final PayloadRegistrar registrar = event.registrar(MODID);
		MESSAGES.forEach((id, networkMessage) -> registrar.playBidirectional(id, ((NetworkMessage) networkMessage).reader(), ((NetworkMessage) networkMessage).handler(), ((NetworkMessage) networkMessage).handler()));
		networkingRegistered = true;
	}

	private static final Queue<IntObjectPair<Runnable>> workToBeScheduled = new ConcurrentLinkedQueue<>();
	private static final PriorityQueue<TickTask> workQueue = new PriorityQueue<>(Comparator.comparingInt(TickTask::getTick));

	public static void queueServerWork(int delay, Runnable action) {
		if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER)
			workToBeScheduled.add(new IntObjectImmutablePair<>(delay, action));
	}

	@SubscribeEvent
	public void tick(ServerTickEvent.Post event) {
		int currentTick = event.getServer().getTickCount();
		IntObjectPair<Runnable> work;
		while ((work = workToBeScheduled.poll()) != null) {
			workQueue.add(new TickTask(currentTick + work.leftInt(), work.right()));
		}
		while (!workQueue.isEmpty() && currentTick >= workQueue.peek().getTick()) {
			workQueue.poll().run();
		}
	}

	private static Object minecraft;
	private static MethodHandle playerHandle;

	@Nullable
	public static Player clientPlayer() {
		if (FMLEnvironment.getDist().isClient()) {
			try {
				if (minecraft == null || playerHandle == null) {
					Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
					minecraft = MethodHandles.publicLookup().findStatic(minecraftClass, "getInstance", MethodType.methodType(minecraftClass)).invoke();
					playerHandle = MethodHandles.publicLookup().findGetter(minecraftClass, "player", Class.forName("net.minecraft.client.player.LocalPlayer"));
				}
				return (Player) playerHandle.invoke(minecraft);
			} catch (Throwable e) {
				LOGGER.error("Failed to get client player", e);
				return null;
			}
		} else {
			return null;
		}
	}
}