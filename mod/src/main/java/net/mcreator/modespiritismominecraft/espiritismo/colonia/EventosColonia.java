package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;

import java.util.Map;

/** Eventos da área "colonia": abertura da dimensão, atualização de mundos antigos, aeróbus, sentar nos bancos e comandos. */
@EventBusSubscriber
public final class EventosColonia {
	public static final String TAG_ASSENTO = "espiritismo_assento";

	private EventosColonia() {
	}

	@SubscribeEvent
	public static void iniciado(ServerStartedEvent event) {
		ConstrucaoColonia.aoIniciarServidor(event.getServer());
	}

	/** Antes de gerar qualquer chunk de Nosso Lar. */
	@SubscribeEvent
	public static void dimensaoAberta(net.neoforged.neoforge.event.level.LevelEvent.Load event) {
		if (event.getLevel() instanceof ServerLevel level)
			ConstrucaoColonia.aoAbrir(level);
	}

	@SubscribeEvent
	public static void chunkCarregado(net.neoforged.neoforge.event.level.ChunkEvent.Load event) {
		if (event.getLevel() instanceof ServerLevel level)
			ConstrucaoColonia.chunkCarregado(level, event.getChunk());
	}

	@SubscribeEvent
	public static void chunkDescarregado(net.neoforged.neoforge.event.level.ChunkEvent.Unload event) {
		if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk c)
			ConstrucaoColonia.chunkDescarregado(level, c);
	}

	@SubscribeEvent
	public static void parou(ServerStoppedEvent event) {
		ConstrucaoColonia.aoPararServidor();
		FrotaAerobus.limpar();
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post event) {
		var server = event.getServer();
		ConstrucaoColonia.tick(server);
		Aerobus.tick(server);
		FrotaAerobus.tick(server);
		ServerLevel nl = server.getLevel(Planos.NOSSO_LAR);
		if (nl == null || server.getTickCount() % 20 != 0)
			return;
		Obra obra = ConstrucaoColonia.obra(nl);
		if (obra == null)
			return;
		for (ServerPlayer p : nl.players()) {
			p.fallDistance = 0; // o chão ao redor ainda está sendo trocado
			desencalhar(p);
			if (obra.total() > 40 && server.getTickCount() % 200 == 0)
				p.sendOverlayMessage(Component.literal("Nosso Lar se revela aos poucos ao seu redor... (" + obra.porcentagem() + "%)").withStyle(ChatFormatting.GRAY));
		}
	}

	/**
	 * Num mundo antigo, uma parede nova pode nascer onde alguém estava: quem ficou preso dentro de blocos sobe para o
	 * primeiro espaço livre na mesma coluna (um jogador, se não houver, vai para a chegada).
	 */
	public static boolean desencalhar(net.minecraft.world.entity.LivingEntity p) {
		if (!(p.level() instanceof ServerLevel level) || level.dimension() != Planos.NOSSO_LAR || p.isSpectator() || !p.isInWall())
			return false;
		BlockPos b = p.blockPosition();
		for (int dy = 1; dy <= 110; dy++) {
			BlockPos t = b.above(dy);
			if (level.isOutsideBuildHeight(t))
				break;
			if (level.getBlockState(t).getCollisionShape(level, t).isEmpty() && level.getBlockState(t.above()).getCollisionShape(level, t.above()).isEmpty()
					&& !level.getBlockState(t.below()).getCollisionShape(level, t.below()).isEmpty()) {
				p.teleportTo(t.getX() + 0.5, t.getY(), t.getZ() + 0.5);
				p.fallDistance = 0;
				return true;
			}
		}
		BlockPos chegada = ColoniaApi.local(level, "chegada");
		if (p instanceof ServerPlayer sp && chegada != null
				&& net.mcreator.modespiritismominecraft.espiritismo.seguranca.TeleporteSeguro.teleportar(sp, level, chegada, "colonia_desencalhar")) {
			p.fallDistance = 0;
			return true;
		}
		return false;
	}

	@SubscribeEvent
	public static void entrou(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			FrotaAerobus.entrou(p);
		if (event.getEntity() instanceof ServerPlayer p && p.level().dimension() == Planos.NOSSO_LAR) {
			ServerLevel nl = (ServerLevel) p.level();
			ConstrucaoColonia.garantirArea(nl, p.blockPosition(), 1); // mundo antigo: o que está em volta muda já
			desencalhar(p);
			if (ConstrucaoColonia.obra(nl) != null)
				p.sendSystemMessage(Component.literal("Nosso Lar está sendo ampliada: a cidade se revela aos poucos ao seu redor.").withStyle(ChatFormatting.GRAY));
		}
	}

	// ================================================================ Aeróbus e bancos

	@SubscribeEvent
	public static void saiu(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			FrotaAerobus.saiu(p);
	}

	/** Dentro do aeróbus ninguém sufoca nem se machuca por queda ou batida. */
	@SubscribeEvent
	public static void dentroDoAerobus(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
		var s = event.getSource();
		if (event.getEntity().getVehicle() instanceof AerobusEntity
				&& (s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) || s.is(net.minecraft.world.damagesource.DamageTypes.FALL) || s.is(net.minecraft.world.damagesource.DamageTypes.FLY_INTO_WALL)))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void clique(PlayerInteractEvent.RightClickBlock event) {
		if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer p) || p.level().dimension() != Planos.NOSSO_LAR)
			return;
		ServerLevel level = (ServerLevel) p.level();
		BlockPos pos = event.getPos();
		BlockState s = level.getBlockState(pos);
		if (s.is(Blocks.LECTERN)) {
			Map<String, Long> pontos = Planos.pontos(level);
			String estacao = Aerobus.estacaoDoAtril(pontos, pos);
			if (estacao != null) {
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.SUCCESS);
				Aerobus.mostrarDestinos(p, level, pontos, estacao);
			} else if (MensagensTerra.mesa(level, pos)) {
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.SUCCESS);
				if (net.mcreator.modespiritismominecraft.espiritismo.Moralidade.pronto(p, "mesa_terra", 20))
					MensagensTerra.abrir(p);
			}
			return;
		}
		if (s.getBlock() instanceof StairBlock && s.getValue(StairBlock.HALF) == Half.BOTTOM && p.getMainHandItem().isEmpty() && !p.isShiftKeyDown() && !p.isPassenger()
				&& level.getBlockState(pos.above()).isAir()) {
			if (sentar(p, level, pos)) {
				event.setCanceled(true);
				event.setCancellationResult(InteractionResult.SUCCESS);
			}
		}
	}

	/** Senta o jogador num banco (escada): um assento invisível (block_display) que some quando ele levanta. */
	public static boolean sentar(ServerPlayer p, ServerLevel level, BlockPos pos) {
		if (p.distanceToSqr(pos.getCenter()) > 9)
			return false;
		if (!level.getEntities(EntityType.BLOCK_DISPLAY, new AABB(pos), e -> e.entityTags().contains(TAG_ASSENTO)).isEmpty())
			return false;
		Entity assento = EntityType.BLOCK_DISPLAY.create(level, EntitySpawnReason.TRIGGERED);
		if (assento == null)
			return false;
		assento.snapTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0F, 0F);
		assento.addTag(TAG_ASSENTO);
		assento.setNoGravity(true);
		level.addFreshEntity(assento);
		return p.startRiding(assento, true, true);
	}

	@SubscribeEvent
	public static void levantar(EntityMountEvent event) {
		if (event.isDismounting() && event.getEntityBeingMounted().entityTags().contains(TAG_ASSENTO) && !event.getLevel().isClientSide())
			event.getEntityBeingMounted().discard();
	}

	@SubscribeEvent
	public static void assentoOrfao(EntityJoinLevelEvent event) {
		Entity e = event.getEntity();
		if (event.loadedFromDisk() && !event.getLevel().isClientSide() && e.entityTags().contains(TAG_ASSENTO) && e.getPassengers().isEmpty())
			event.setCanceled(true);
	}

	// ================================================================ Comandos

	private static com.mojang.brigadier.builder.RequiredArgumentBuilder<net.minecraft.commands.CommandSourceStack, String> destino(boolean voando) {
		return Commands.argument("destino", StringArgumentType.word()).suggests((ctx, b) -> SharedSuggestionProvider.suggest(LayoutColonia.destinosAerobus().keySet(), b)).executes(ctx -> {
			ServerPlayer p = ctx.getSource().getPlayerOrException();
			if (p.level().dimension() != Planos.NOSSO_LAR) {
				ctx.getSource().sendFailure(Component.literal("O aeróbus só circula em Nosso Lar."));
				return 0;
			}
			ServerLevel level = (ServerLevel) p.level();
			String para = StringArgumentType.getString(ctx, "destino");
			String erro = voando ? FrotaAerobus.pedir(p, level, Planos.pontos(level), para) : Aerobus.embarcar(p, level, Planos.pontos(level), para);
			if (erro != null) {
				ctx.getSource().sendFailure(Component.literal(erro));
				return 0;
			}
			return 1;
		});
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		// /aerobus <destino>: viagem rápida. /aerobus voar <destino>: dentro do carro.
		event.getDispatcher().register(Commands.literal("aerobus").then(Commands.literal("voar").then(destino(true))).then(destino(false)));
		event.getDispatcher().register(Commands.literal("colonia").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("status").executes(ctx -> {
			ServerLevel nl = ctx.getSource().getServer().getLevel(Planos.NOSSO_LAR);
			if (nl == null) {
				ctx.getSource().sendFailure(Component.literal("Nosso Lar não está carregada."));
				return 0;
			}
			Obra o = ConstrucaoColonia.obra(nl);
			long n = Math.max(1, GeracaoColonia.chunksGerados.get());
			String txt = "Nosso Lar, traçado v" + nl.getData(RegistroColonia.OBRA).versao() + ", centro " + GeracaoColonia.origem(nl).toShortString() + ". Gerados " + GeracaoColonia.chunksGerados.get()
					+ " chunks, média " + GeracaoColonia.nanosGeracao.get() / n / 1000 + " µs, máx. " + GeracaoColonia.nanosMaximo.get() / 1_000_000 + " ms (fora do tick)."
					+ (o == null ? "" : " Atualizando mundo antigo: " + o.indice() + "/" + o.total() + " chunks, máx. " + o.nanosMaxTick / 1_000_000 + " ms/tick.");
			ctx.getSource().sendSuccess(() -> Component.literal(txt), false);
			return 1;
		})).then(Commands.literal("orcamento").then(Commands.argument("ms", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 40)).executes(ctx -> {
			int ms = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "ms");
			Obra.orcamentoPadraoMs = ms;
			ServerLevel nl = ctx.getSource().getServer().getLevel(Planos.NOSSO_LAR);
			Obra o = nl == null ? null : ConstrucaoColonia.obra(nl);
			if (o != null)
				o.orcamentoNanos = ms * 1_000_000L;
			ctx.getSource().sendSuccess(() -> Component.literal("Orçamento da atualização de Nosso Lar: " + ms + " ms por tick."), true);
			return 1;
		}))).then(Commands.literal("local").then(Commands.argument("nome", StringArgumentType.word())
				.suggests((ctx, b) -> SharedSuggestionProvider.suggest(LayoutColonia.pontosRelativos().keySet(), b)).executes(ctx -> {
					ServerPlayer p = ctx.getSource().getPlayerOrException();
					ServerLevel nl = ctx.getSource().getServer().getLevel(Planos.NOSSO_LAR);
					BlockPos pos = nl == null ? null : ColoniaApi.local(nl, StringArgumentType.getString(ctx, "nome"));
					if (pos == null) {
						ctx.getSource().sendFailure(Component.literal("Local desconhecido (ou Nosso Lar ainda não construída)."));
						return 0;
					}
					Planos.teleportar(p, nl, pos);
					return 1;
				}))));
	}
}
