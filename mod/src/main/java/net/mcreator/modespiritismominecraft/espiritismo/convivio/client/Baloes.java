package net.mcreator.modespiritismominecraft.espiritismo.convivio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.PacotesConvivio;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Balões de fala sobre a cabeça dos moradores, virados para a câmera. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class Baloes {
	private static final int LARGURA = 128, LUZ = 0xF000F0;
	private static final double VISTA = 22;
	/** Fundo e borda por tom: conversa, atrito, carinho. */
	private static final int[][] CORES = {{0xF2FFF9EA, 0xFF8A6A3E}, {0xF2FFE3DA, 0xFFB4482F}, {0xF2E9F7E4, 0xFF4F8A5B}};

	private record Aberto(List<FormattedCharSequence> linhas, int largura, long inicio, long fim, int tom) {
	}

	private static final Map<Integer, Aberto> ABERTOS = new HashMap<>();

	private Baloes() {
	}

	public static void receber(PacotesConvivio.Balao b) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
			return;
		List<FormattedCharSequence> l = mc.font.split(Component.literal(b.texto()), LARGURA);
		int w = 0;
		for (FormattedCharSequence s : l)
			w = Math.max(w, mc.font.width(s));
		long agora = mc.level.getGameTime();
		ABERTOS.put(b.entidade(), new Aberto(l, w, agora, agora + b.ticks(), Math.clamp(b.tom(), 0, CORES.length - 1)));
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
		ABERTOS.clear();
	}

	@SubscribeEvent
	public static void desenhar(SubmitCustomGeometryEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (ABERTOS.isEmpty() || mc.level == null || mc.options.hideGui)
			return;
		float parcial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		var camera = event.getLevelRenderState().cameraRenderState;
		double agora = mc.level.getGameTime() + parcial;
		for (Iterator<Map.Entry<Integer, Aberto>> i = ABERTOS.entrySet().iterator(); i.hasNext();) {
			var x = i.next();
			Aberto b = x.getValue();
			Entity e = mc.level.getEntity(x.getKey());
			if (e == null || agora > b.fim) {
				i.remove();
				continue;
			}
			Vec3 p = e.getPosition(parcial).add(0, e.getBbHeight() + 0.28, 0).subtract(camera.pos);
			if (p.lengthSqr() > VISTA * VISTA)
				continue;
			// Abre com um pulinho e fecha encolhendo.
			float t = (float) Math.min(1, Math.min((agora - b.inicio) / 4, (b.fim - agora) / 4));
			if (t <= 0.02F)
				continue;
			balao(event.getPoseStack(), event.getSubmitNodeCollector(), mc.font, p, camera.orientation, b, t * (1.12F - 0.12F * t));
		}
	}

	private static void balao(PoseStack pose, SubmitNodeCollector saida, Font f, Vec3 p, org.joml.Quaternionf giro, Aberto b, float escala) {
		pose.pushPose();
		pose.translate(p.x, p.y, p.z);
		pose.mulPose(giro);
		float k = 0.0165F * escala;
		pose.scale(k, -k, k);
		int alto = b.linhas.size() * 10 + 7, cor = CORES[b.tom][0], borda = CORES[b.tom][1];
		float w = b.largura / 2F + 6, base = -6;
		saida.submitCustomGeometry(pose, RenderTypes.textBackground(), (m, v) -> {
			// Borda atrás, fundo na frente; os cantos são recortados para o balão parecer redondo.
			placa(m, v, -w - 1, base - alto - 1, w + 1, base + 1, 0F, borda, 2);
			ponta(m, v, 5.2F, base + 1, 6.8F, 0F, borda);
			placa(m, v, -w, base - alto, w, base, 0.12F, cor, 2);
			ponta(m, v, 4F, base, 5F, 0.12F, cor);
		});
		pose.translate(0, 0, 0.3F);
		float y = base - alto + 4;
		for (FormattedCharSequence s : b.linhas) {
			saida.order(1).submitText(pose, -f.width(s) / 2F, y, s, false, Font.DisplayMode.NORMAL, LUZ, 0xFF3A2A1C, 0, 0);
			y += 10;
		}
		pose.popPose();
	}

	private static void placa(PoseStack.Pose m, VertexConsumer v, float x0, float y0, float x1, float y1, float z, int cor, float canto) {
		ret(m, v, x0 + canto, y0, x1 - canto, y1, z, cor);
		ret(m, v, x0, y0 + canto, x0 + canto, y1 - canto, z, cor);
		ret(m, v, x1 - canto, y0 + canto, x1, y1 - canto, z, cor);
	}

	private static void ret(PoseStack.Pose m, VertexConsumer v, float x0, float y0, float x1, float y1, float z, int cor) {
		v.addVertex(m, x0, y0, z).setColor(cor).setLight(LUZ);
		v.addVertex(m, x0, y1, z).setColor(cor).setLight(LUZ);
		v.addVertex(m, x1, y1, z).setColor(cor).setLight(LUZ);
		v.addVertex(m, x1, y0, z).setColor(cor).setLight(LUZ);
	}

	private static void ponta(PoseStack.Pose m, VertexConsumer v, float meia, float y, float alto, float z, int cor) {
		v.addVertex(m, -meia, y, z).setColor(cor).setLight(LUZ);
		v.addVertex(m, 0, y + alto, z).setColor(cor).setLight(LUZ);
		v.addVertex(m, 0, y + alto, z).setColor(cor).setLight(LUZ);
		v.addVertex(m, meia, y, z).setColor(cor).setLight(LUZ);
	}
}
