package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

/** Eventos dos postos de socorro: escudos, ronda e o que se faz em cada sala. */
@EventBusSubscriber
public final class EventosPostos {
	private EventosPostos() {
	}

	@SubscribeEvent
	public static void tick(LevelTickEvent.Post event) {
		if (event.getLevel() instanceof ServerLevel level && level.dimension() == Planos.UMBRAL && !level.players().isEmpty()) {
			Escudos.tick(level);
			EquipePostos.tick(level);
		}
	}

	/** Antes do EventosDimensao (NORMAL), que trata o repouso nos leitos. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void cliqueBloco(PlayerInteractEvent.RightClickBlock event) {
		if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer p && p.level().dimension() == Planos.UMBRAL
				&& AcoesPostos.cliqueBloco(p, event.getPos(), p.level().getBlockState(event.getPos()))) {
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.SUCCESS);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void cliqueEntidade(PlayerInteractEvent.EntityInteract event) {
		if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer p && AcoesPostos.cliqueEntidade(p, event.getTarget())) {
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.SUCCESS);
		}
	}

	/** Uma ronda interrompida (servidor fechado, área descarregada) não volta do disco. */
	@SubscribeEvent
	public static void entrou(EntityJoinLevelEvent event) {
		if (event.loadedFromDisk() && !event.getLevel().isClientSide() && event.getEntity().entityTags().contains(EquipePostos.TAG_RONDA))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void saiu(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			Escudos.esquecer(p);
	}

	@SubscribeEvent
	public static void mudouDePlano(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			Escudos.esquecer(p);
	}

	@SubscribeEvent
	public static void parou(ServerStoppedEvent event) {
		ConstrucoesUmbral.aoPararServidor();
		Escudos.aoPararServidor();
		EquipePostos.aoPararServidor();
	}
}
