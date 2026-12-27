package net.mcreator.modespiritismominecraft.espiritismo.viagem.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Avatar;

import net.mcreator.modespiritismominecraft.espiritismo.transito.client.CarroRenderer;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.Estacao;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.RegistroViagem;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.TremEntity;

@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteViagem {
	private ClienteViagem() {
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers e) {
		e.registerEntityRenderer(RegistroViagem.RODOVIARIO.get(), CarroRenderer::new);
	}

	/** No túnel o trem passa por dentro da rocha: quem está sentado nele não vê o bloco colado ao rosto. */
	@SubscribeEvent
	public static void semParede(RenderBlockScreenEffectEvent e) {
		if (e.getPlayer().getVehicle() instanceof TremEntity)
			e.setCanceled(true);
	}

	/** Sentado no trem, as mãos ficam no colo. */
	@SubscribeEvent
	public static void semMao(RenderHandEvent e) {
		if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getVehicle() instanceof TremEntity)
			e.setCanceled(true);
	}

	/** Quem está no trem recebe a luz do vagão, e não a da rocha em volta. */
	@SubscribeEvent
	public static void luzDoVagao(RegisterRenderStateModifiersEvent e) {
		e.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & ClientAvatarEntity> void accept(T quem, AvatarRenderState s) {
				if (quem.getVehicle() instanceof TremEntity)
					s.lightCoords = LightCoordsUtil.pack(13, 0);
			}
		});
	}

	private static CameraType antes;

	/** Fora da estação não há espaço para a câmera de trás: volta para os olhos e, na estação seguinte, para como estava. */
	@SubscribeEvent
	public static void camera(ClientTickEvent.Post e) {
		Minecraft m = Minecraft.getInstance();
		boolean tunel = m.player != null && m.player.getVehicle() instanceof TremEntity t && Math.abs(t.aoLongo(m.player.position())) > Estacao.BOCA - 5;
		if (tunel && m.options.getCameraType() != CameraType.FIRST_PERSON) {
			antes = m.options.getCameraType();
			m.options.setCameraType(CameraType.FIRST_PERSON);
		} else if (!tunel && antes != null) {
			m.options.setCameraType(antes);
			antes = null;
		}
	}
}
