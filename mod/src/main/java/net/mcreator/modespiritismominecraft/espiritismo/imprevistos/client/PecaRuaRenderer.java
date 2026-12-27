package net.mcreator.modespiritismominecraft.espiritismo.imprevistos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.mcreator.modespiritismominecraft.espiritismo.imprevistos.Peca;
import net.mcreator.modespiritismominecraft.espiritismo.imprevistos.PecaRuaEntity;
import net.mcreator.modespiritismominecraft.espiritismo.imprevistos.RegistroImprevistos;
import net.mcreator.modespiritismominecraft.espiritismo.transito.client.CarroRenderer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Desenha as peças de rua com as mesmas quatro camadas dos carros; a escavadeira e o rolo trabalham sozinhos na tela. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class PecaRuaRenderer extends EntityRenderer<PecaRuaEntity, PecaRuaRenderer.Estado> {
	public static final class Estado extends CarroRenderer.Estado {
		Peca peca = Peca.CONE;
		int estado;
		float giro, tempo, desde;
	}

	/** Objetos de rua que vieram com os veículos (arte_fonte/veiculos_3d.py). */
	private static final List<String> ANTIGOS = List.of("rua_cone", "rua_barreira", "rua_placa");

	private final Map<String, CarroRenderer.Partes> partes = new HashMap<>();

	private PecaRuaRenderer(EntityRendererProvider.Context c) {
		super(c);
		for (Peca p : Peca.values())
			for (String m : p.modelos())
				partes.computeIfAbsent(m, n -> CarroRenderer.Partes.de(c, n));
		shadowRadius = 0F;
	}

	@SubscribeEvent
	public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions e) {
		CarroRenderer.camadasDaRua(e, ANTIGOS);
		ImprevistosPecas.todas().forEach((n, l) -> CarroRenderer.camadas(e, n, l));
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers e) {
		e.registerEntityRenderer(RegistroImprevistos.PECA.get(), PecaRuaRenderer::new);
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(PecaRuaEntity p, Estado e, float parcial) {
		super.extractRenderState(p, e, parcial);
		e.peca = p.peca();
		e.estado = p.estado();
		e.giro = p.getYRot();
		e.tempo = (p.level().getGameTime() % 24000) + parcial + p.getId() % 40;
		e.desde = p.tickCount - p.mudou + parcial;
		e.cor(e.peca == Peca.CAMINHAO ? 0xFFF2B632 : 0xFFFFFFFF);
		int t = (int) e.tempo;
		e.acender(switch (e.peca) {
			case BALIZADOR -> e.estado > 0 && t % 24 < 13;
			case BARREIRA -> e.estado > 0 && t % 30 < 20;
			case ESCAVADEIRA, ROLO -> e.estado > 0 && t % 16 < 9;
			default -> true;
		});
	}

	private void parte(String n, Estado e, PoseStack pose, SubmitNodeCollector saida) {
		partes.get(n).desenhar(e, pose, saida);
	}

	/** Repouso e golpe, com pausa nas pontas. */
	private static float vai(float t, float de, float ate) {
		return (float) Mth.smoothstep(Mth.clamp((t - de) / (ate - de), 0F, 1F));
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(180F - e.giro));
		switch (e.peca) {
			case ESCAVADEIRA -> escavadeira(e, pose, saida);
			case ROLO -> {
				if (e.estado > 0) { // vai e volta sobre a brita
					float t = e.tempo % 360F / 360F, z = (t < 0.5F ? vai(t, 0.04F, 0.46F) : 1F - vai(t, 0.54F, 0.96F)) * 7.4F;
					pose.translate(0F, 0F, -z);
				}
				parte("rua_rolo", e, pose, saida);
			}
			case PARE_SIGA -> parte(e.estado > 0 ? "rua_siga" : "rua_pare", e, pose, saida);
			case ELEVADOR -> parte(e.estado > 0 ? "rua_elevador_aberto" : "rua_elevador", e, pose, saida);
			case CAMINHAO -> { // 1 = chegando; 2 = indo embora
				float t = Mth.clamp(e.desde / 95F, 0F, 1F);
				if (e.estado > 0)
					pose.translate(0F, 0F, e.estado == 1 ? 26F * (1F - t) * (1F - t) : -30F * t * t);
				parte("caminhao_luz", e, pose, saida);
			}
			case MARCA -> {
				pose.translate(0F, 0.03F + 0.05F * Mth.sin(e.tempo * 0.15F), 0F);
				pose.mulPose(Axis.YP.rotationDegrees(e.tempo * 2F));
				parte("rua_marca", e, pose, saida);
			}
			default -> parte(e.peca.modelo, e, pose, saida);
		}
		pose.popPose();
	}

	/** Cava à frente, gira um pouco, despeja e volta. */
	private void escavadeira(Estado e, PoseStack pose, SubmitNodeCollector saida) {
		float t = e.estado > 0 ? e.tempo % 200F : 0F;
		float desce = vai(t, 10, 40) - vai(t, 70, 100), junta = vai(t, 40, 70) - vai(t, 130, 150), gira = vai(t, 95, 125) - vai(t, 155, 190);
		parte("rua_esteira", e, pose, saida);
		pose.translate(0F, 11F / 16F, 0F);
		pose.mulPose(Axis.YP.rotationDegrees(-28F * gira));
		parte("rua_torre", e, pose, saida);
		pose.translate(3F / 16F, 9F / 16F, -13F / 16F);
		pose.mulPose(Axis.XP.rotationDegrees(38F - 26F * desce));
		parte("rua_lanca", e, pose, saida);
		pose.translate(0F, 0F, -44F / 16F);
		pose.mulPose(Axis.XP.rotationDegrees(-88F + 10F * desce - 32F * junta));
		parte("rua_braco", e, pose, saida);
		pose.translate(0F, 0F, -34F / 16F);
		pose.mulPose(Axis.XP.rotationDegrees(70F + 60F * junta));
		parte("rua_cacamba", e, pose, saida);
	}

	/** Braços, telhados e o vaivém do rolo passam da caixa de colisão. */
	@Override
	protected AABB getBoundingBoxForCulling(PecaRuaEntity e) {
		return e.getBoundingBox().inflate(e.peca() == Peca.ESCAVADEIRA || e.peca() == Peca.ROLO ? 8 : e.peca() == Peca.CAMINHAO ? 30 : e.peca() == Peca.CESTO ? 4 : 0.6);
	}
}
