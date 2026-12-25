package net.mcreator.modespiritismominecraft.espiritismo.dimensao.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Util;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Cúpula translúcida azul-esverdeada dos postos do Umbral: uma malha simples, com ondas lentas e um anel de luz que
 * parte do ponto tocado. Não precisa de textura nem de shader próprio. Acessibilidade: "reduzido" deixa a cúpula parada
 * e mais apagada; "desligado" não a desenha (o anel de luz do chão continua marcando o limite).
 */
@EventBusSubscriber(value = Dist.CLIENT)
public final class EscudoRenderer {
	private static final int GOMOS = 64, ANEIS = 16;
	private static final float DURACAO_PULSO = 1.6F;

	private record Cupula(int indice, double x, double y, double z, float raio) {
	}

	private record Pulso(float x, float y, float z, long inicio) {
	}

	private static List<Cupula> cupulas = List.of();
	private static final Map<Integer, Pulso> PULSOS = new HashMap<>();
	private static boolean falhou;

	private EscudoRenderer() {
	}

	public static void definir(List<Integer> d) {
		List<Cupula> l = new ArrayList<>();
		for (int k = 0; k + 4 < d.size(); k += 5)
			l.add(new Cupula(d.get(k), d.get(k + 1) + 0.5, d.get(k + 2) + 0.5, d.get(k + 3) + 0.5, d.get(k + 4)));
		cupulas = List.copyOf(l);
	}

	public static void pulsar(int indice, float x, float y, float z) {
		PULSOS.put(indice, new Pulso(x, y, z, Util.getMillis()));
	}

	@SubscribeEvent
	public static void saiu(ClientPlayerNetworkEvent.LoggingOut event) {
		cupulas = List.of();
		PULSOS.clear();
	}

	@SubscribeEvent
	public static void desenhar(SubmitCustomGeometryEvent event) {
		var level = Minecraft.getInstance().level;
		if (falhou || cupulas.isEmpty() || level == null || level.dimension() != Planos.UMBRAL)
			return;
		ConfigAcessibilidade.Modo modo = ConfigAcessibilidade.modo();
		if (modo == ConfigAcessibilidade.Modo.DESLIGADO)
			return;
		try {
			Vec3 cam = event.getLevelRenderState().cameraRenderState.pos;
			long agora = Util.getMillis();
			boolean parado = modo == ConfigAcessibilidade.Modo.REDUZIDO;
			for (Cupula c : cupulas) {
				double d = Math.sqrt(cam.distanceToSqr(c.x, c.y, c.z));
				float longe = 1F - Mth.clamp((float) (d - c.raio - 50) / 50F, 0F, 1F);
				if (longe <= 0F)
					continue;
				float forca = longe * (d < c.raio ? 0.6F : 1F) * (parado ? 0.6F : 1F);
				float t = parado ? 0F : agora % 3_600_000L / 1000F;
				Pulso p = parado ? null : PULSOS.get(c.indice);
				float idade = p == null ? DURACAO_PULSO : (agora - p.inicio) / 1000F;
				Pulso ativo = idade < DURACAO_PULSO ? p : null;
				PoseStack pose = event.getPoseStack();
				pose.pushPose();
				pose.translate(c.x - cam.x, c.y - cam.y, c.z - cam.z);
				event.getSubmitNodeCollector().submitCustomGeometry(pose, RenderTypes.debugQuads(), (ps, buffer) -> malha(ps, buffer, c.raio, forca, t, ativo, idade));
				pose.popPose();
			}
		} catch (RuntimeException e) {
			falhou = true; // nunca derruba o jogo por causa de um efeito
			ModEspiritismoMinecraftMod.LOGGER.warn("Escudo dos postos: efeito desligado nesta sessão", e);
		}
	}

	private static void malha(PoseStack.Pose pose, VertexConsumer b, float raio, float forca, float t, Pulso p, float idade) {
		for (int a = 0; a < ANEIS; a++)
			for (int g = 0; g < GOMOS; g++) {
				vertice(pose, b, raio, a, g, forca, t, p, idade);
				vertice(pose, b, raio, a, g + 1, forca, t, p, idade);
				vertice(pose, b, raio, a + 1, g + 1, forca, t, p, idade);
				vertice(pose, b, raio, a + 1, g, forca, t, p, idade);
			}
	}

	private static void vertice(PoseStack.Pose pose, VertexConsumer b, float raio, int anel, int gomo, float forca, float t, Pulso p, float idade) {
		float el = Mth.HALF_PI * anel / ANEIS, az = Mth.TWO_PI * (gomo % GOMOS) / GOMOS;
		float x = Mth.cos(el) * Mth.cos(az), y = Mth.sin(el), z = Mth.cos(el) * Mth.sin(az);
		float onda = 0.5F + 0.5F * Mth.sin(y * 9F - t * 0.9F + 1.5F * Mth.sin(az * 3F + t * 0.25F));
		float base = 0.05F + 0.07F * onda * onda + 0.10F * (1F - y) * (1F - y);
		float clarao = 0F;
		if (p != null) {
			float ang = (float) Math.acos(Mth.clamp(x * p.x + y * p.y + z * p.z, -1F, 1F));
			float frente = ang - idade * 1.3F;
			clarao = 0.45F * (float) Math.exp(-frente * frente * 40F) * (1F - idade / DURACAO_PULSO);
		}
		float alfa = Mth.clamp((base + clarao) * forca, 0F, 0.6F);
		b.addVertex(pose, x * raio, y * raio, z * raio).setColor(0.35F + clarao, 0.85F, 0.88F + 0.1F * onda, alfa);
	}
}
