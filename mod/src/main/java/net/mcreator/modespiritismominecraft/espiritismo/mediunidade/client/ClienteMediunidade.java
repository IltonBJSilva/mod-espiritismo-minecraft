package net.mcreator.modespiritismominecraft.espiritismo.mediunidade.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;

import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.util.ARGB;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Aparencia;

/**
 * Cliente da área "mediunidade": percepção local (mira), camada de aparência dos jogadores (terceira pessoa), véu no
 * braço em primeira pessoa, partículas leves da aparência elevada e comandos de preferência visual.
 */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteMediunidade {
	private static PlayerModel bracoLargo, bracoFino;

	private ClienteMediunidade() {
	}

	@SubscribeEvent
	public static void configurar(FMLClientSetupEvent event) {
		Mediunidade.PERCEBIDO_LOCALMENTE = e -> Mediunidade.percebe(Minecraft.getInstance().player, e);
	}

	@SubscribeEvent
	public static void camadas(EntityRenderersEvent.AddLayers event) {
		for (PlayerModelType tipo : event.getSkins()) {
			AvatarRenderer<AbstractClientPlayer> r = event.getPlayerRenderer(tipo);
			if (r != null)
				r.addLayer(new CamadaAparencia(r, tipo == PlayerModelType.SLIM));
		}
	}

	// ---------------------------------------------------------------- Primeira pessoa

	private static PlayerModel modeloBraco(boolean slim) {
		if (slim) {
			if (bracoFino == null)
				bracoFino = new PlayerModel(LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(0.035F), true), 64, 64).bakeRoot(), true);
			return bracoFino;
		}
		if (bracoLargo == null)
			bracoLargo = new PlayerModel(LayerDefinition.create(PlayerModel.createMesh(new CubeDeformation(0.035F), false), 64, 64).bakeRoot(), false);
		return bracoLargo;
	}

	/** O véu/brilho também aparece no braço em primeira pessoa (§5.1). O braço original é desenhado normalmente antes. */
	@SubscribeEvent
	public static void braco(RenderArmEvent event) {
		AbstractClientPlayer p = event.getPlayer();
		Aparencia a = Mediunidade.aparencia(p);
		float fator = ConfigMediunidade.fator();
		if (a == Aparencia.NORMAL || fator <= 0F || p.isInvisible())
			return;
		PlayerModel m = modeloBraco(p.getSkin().model() == PlayerModelType.SLIM);
		ModelPart braco = event.getArm() == HumanoidArm.RIGHT ? m.rightArm : m.leftArm;
		braco.resetPose();
		braco.visible = true;
		m.leftSleeve.visible = false;
		m.rightSleeve.visible = false;
		m.leftArm.zRot = -0.1F;
		m.rightArm.zRot = 0.1F;
		if (a.veu > 0F)
			event.getSubmitNodeCollector().order(1).submitModelPart(braco, event.getPoseStack(), RenderTypes.entityTranslucent(CamadaAparencia.VEU), event.getPackedLight(),
					OverlayTexture.NO_OVERLAY, null, false, false, ARGB.color(a.veu * fator, 0xA2A6AE), null, 0);
		if (a.brilho > 0F)
			event.getSubmitNodeCollector().order(1).submitModelPart(braco, event.getPoseStack(), RenderTypes.entityTranslucentEmissive(CamadaAparencia.VEU), 15728880,
					OverlayTexture.NO_OVERLAY, null, false, false, ARGB.color(a.brilho * fator, 0xFFF4DC), null, 0);
	}

	// ---------------------------------------------------------------- Partículas e tela pendente

	@SubscribeEvent
	public static void aoTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null || mc.isPaused())
			return;
		TelaPerfilMediunico.tentarAbrirPendente();
		if (!ConfigMediunidade.particulas() || mc.level.getGameTime() % 10 != 0)
			return;
		for (Player o : mc.level.players()) {
			if (o.isInvisible() || o.isSpectator() || o.distanceToSqr(mc.player) > 32 * 32 || !Mediunidade.aparencia(o).particulas || !Mediunidade.ve(mc.player, o))
				continue;
			if (o == mc.player && mc.options.getCameraType().isFirstPerson())
				continue; // sem partículas na frente do próprio rosto
			if (mc.level.getRandom().nextInt(ConfigMediunidade.aparencia() == ConfigMediunidade.Modo.REDUZIDO ? 6 : 3) != 0)
				continue;
			double x = o.getX() + (mc.level.getRandom().nextDouble() - 0.5) * 0.8;
			double z = o.getZ() + (mc.level.getRandom().nextDouble() - 0.5) * 0.8;
			mc.level.addParticle(ParticleTypes.END_ROD, x, o.getY() + 0.4 + mc.level.getRandom().nextDouble() * 1.4, z, 0, 0.008, 0);
		}
	}

	/** Jogador em Espírito na Terra: quem não o vê não recebe o desenho, a sombra nem o nome. */
	@SubscribeEvent
	public static void corpo(net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre<?> event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && mc.level.getEntity(event.getRenderState().id) instanceof Player o && o != mc.player && !Mediunidade.ve(mc.player, o)) {
			event.getRenderState().shadowPieces.clear();
			event.getRenderState().nameTag = null;
			event.setCanceled(true);
		}
	}

	// ---------------------------------------------------------------- Comandos de cliente

	@SubscribeEvent
	public static void comandos(RegisterClientCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("espiritismo_visual")
				.then(Commands.literal("aparencia").then(Commands.argument("modo", StringArgumentType.word())
						.suggests((c, b) -> SharedSuggestionProvider.suggest(new String[]{"completo", "reduzido", "desligado"}, b)).executes(c -> {
							try {
								ConfigMediunidade.definirAparencia(ConfigMediunidade.Modo.valueOf(StringArgumentType.getString(c, "modo").toUpperCase()));
								c.getSource().sendSuccess(() -> Component.literal("Aparência espiritual: " + ConfigMediunidade.aparencia().name().toLowerCase()), false);
								return 1;
							} catch (IllegalArgumentException e) {
								c.getSource().sendFailure(Component.literal("Use: completo, reduzido ou desligado."));
								return 0;
							}
						})))
				.then(Commands.literal("particulas").then(Commands.argument("ligadas", BoolArgumentType.bool()).executes(c -> {
					ConfigMediunidade.definirParticulas(BoolArgumentType.getBool(c, "ligadas"));
					c.getSource().sendSuccess(() -> Component.literal("Partículas da aparência: " + (ConfigMediunidade.particulas() ? "ligadas" : "desligadas")), false);
					return 1;
				})))
				.then(Commands.literal("nomes").then(Commands.argument("quais", StringArgumentType.word())
						.suggests((c, b) -> SharedSuggestionProvider.suggest(new String[]{"importantes", "todos", "nenhum"}, b)).executes(c -> {
							try {
								ConfigMediunidade.definirNomes(ConfigMediunidade.Nomes.valueOf(StringArgumentType.getString(c, "quais").toUpperCase()));
								c.getSource().sendSuccess(() -> Component.literal("Nomes de NPCs: " + ConfigMediunidade.nomes().name().toLowerCase()), false);
								return 1;
							} catch (IllegalArgumentException e) {
								c.getSource().sendFailure(Component.literal("Use: importantes, todos ou nenhum."));
								return 0;
							}
						})))
				.then(Commands.literal("nomes_distancia").then(Commands.argument("blocos", IntegerArgumentType.integer(4, 64)).executes(c -> {
					ConfigMediunidade.definirDistancia(IntegerArgumentType.getInteger(c, "blocos"));
					c.getSource().sendSuccess(() -> Component.literal("Distância dos nomes: " + ConfigMediunidade.distanciaNomes() + " blocos"), false);
					return 1;
				})))
				.then(Commands.literal("nomes_funcao").then(Commands.argument("mostrar", BoolArgumentType.bool()).executes(c -> {
					ConfigMediunidade.definirFuncao(BoolArgumentType.getBool(c, "mostrar"));
					c.getSource().sendSuccess(() -> Component.literal("Título/função sob o nome: " + (ConfigMediunidade.funcao() ? "sim" : "não")), false);
					return 1;
				}))));
	}
}
