package net.mcreator.modespiritismominecraft.espiritismo.convivio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.PacotesGente;

import java.util.List;

/** O ambiente das casas, em luz colorida que sobe do chão. O servidor só manda a quem percebe. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class CamadaEspiritual {
	private static final int LUZ = 0xF000F0;
	private static List<PacotesGente.Casa> casas = List.of();
	private static long quando;

	private CamadaEspiritual() {
	}

	public static void receber(PacotesGente.Camada m) {
		casas = m.casas();
		var l = Minecraft.getInstance().level;
		quando = l == null ? 0 : l.getGameTime();
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
		casas = List.of();
	}

	@SubscribeEvent
	public static void desenhar(SubmitCustomGeometryEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (casas.isEmpty() || mc.level == null || Math.abs(mc.level.getGameTime() - quando) > 100)
			return;
		var camera = event.getLevelRenderState().cameraRenderState;
		float t = mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		PoseStack pose = event.getPoseStack();
		for (PacotesGente.Casa c : casas) {
			int alfa = Mth.clamp((int) ((62 + c.forca() * 0.75F) * (0.86F + 0.14F * Mth.sin(t * 0.05F + c.x0()))), 20, 140);
			float alto = (c.y1() - c.y0()) * 0.75F, f = 0.2F;
			pose.pushPose();
			pose.translate(c.x0() - camera.pos.x, c.y0() - camera.pos.y, c.z0() - camera.pos.z);
			float w = c.x1() - c.x0(), d = c.z1() - c.z0();
			event.getSubmitNodeCollector().submitCustomGeometry(pose, RenderTypes.debugQuads(), (m, v) -> {
				int base = alfa << 24 | c.cor(), topo = c.cor();
				parede(m, v, -f, -f, w + f, -f, alto, base, topo);
				parede(m, v, w + f, -f, w + f, d + f, alto, base, topo);
				parede(m, v, w + f, d + f, -f, d + f, alto, base, topo);
				parede(m, v, -f, d + f, -f, -f, alto, base, topo);
			});
			pose.popPose();
			Vec3 p = new Vec3((c.x0() + c.x1()) / 2.0, c.y0() + 4.4, (c.z0() + c.z1()) / 2.0).subtract(camera.pos);
			double longe = p.horizontalDistance(), raio = Math.max(w, d) / 2 + 1.5;
			if (longe > 34 || longe < raio + 1)
				continue;
			p = p.subtract(new Vec3(p.x, 0, p.z).normalize().scale(raio)); // à frente da parede
			pose.pushPose();
			pose.translate(p.x, p.y, p.z);
			pose.mulPose(camera.orientation);
			pose.scale(0.03F, -0.03F, 0.03F);
			var s = Component.literal(c.nome()).getVisualOrderText();
			event.getSubmitNodeCollector().order(1).submitText(pose, -mc.font.width(s) / 2F, 0, s, true, Font.DisplayMode.NORMAL, LUZ, 0xFF000000 | c.cor(), 0, 0);
			pose.popPose();
		}
	}

	private static void parede(PoseStack.Pose m, VertexConsumer v, float x0, float z0, float x1, float z1, float alto, int base, int topo) {
		v.addVertex(m, x0, 0, z0).setColor(base);
		v.addVertex(m, x1, 0, z1).setColor(base);
		v.addVertex(m, x1, alto, z1).setColor(topo);
		v.addVertex(m, x0, alto, z0).setColor(topo);
	}
}
