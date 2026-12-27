package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.RegistroCidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

/** Figuras das cenas: em pé, sentadas, deitadas, na maca ou dançando; os Espíritos têm luz própria e são translúcidos. */
public final class FiguraRenderer extends EntityRenderer<FiguraEntity, FiguraRenderer.Estado> {
	private static final BlockDisplayContext CONTEXTO = BlockDisplayContext.create();

	static final class Estado extends HumanoidRenderState {
		String visual = "";
		FiguraEntity.Pose pose = FiguraEntity.Pose.EM_PE;
		boolean espirito;
		float nitidez = 1F;
		final BlockModelRenderState maca = new BlockModelRenderState();
	}

	private final Gente gente;
	private final BlockModelResolver blocos;

	FiguraRenderer(EntityRendererProvider.Context c) {
		super(c);
		gente = new Gente(c);
		blocos = c.getBlockModelResolver();
		shadowRadius = 0.4F;
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public boolean shouldRender(FiguraEntity f, Frustum culler, double x, double y, double z) {
		return Mediunidade.PERCEBIDO_LOCALMENTE.test(f) && super.shouldRender(f, culler, x, y, z);
	}

	@Override
	protected float getShadowRadius(Estado e) {
		return e.espirito ? 0F : super.getShadowRadius(e);
	}

	@Override
	public void extractRenderState(FiguraEntity f, Estado e, float parcial) {
		super.extractRenderState(f, e, parcial);
		e.visual = f.visual();
		e.pose = f.pose();
		e.espirito = f.espirito();
		var p = Minecraft.getInstance().player;
		e.nitidez = p == null ? 1F : Mediunidade.nitidez(p, f);
		e.bodyRot = f.getYRot(parcial);
		e.walkAnimationPos = f.andar.position(parcial);
		e.walkAnimationSpeed = f.andar.speed(parcial);
		float t = e.ageInTicks + f.getId() * 31;
		e.isPassenger = e.pose == FiguraEntity.Pose.SENTADA;
		e.isCrouching = e.pose == FiguraEntity.Pose.AJOELHADA;
		e.yRot = Mth.sin(t * 0.03F) * (deitada(e) ? 5F : 12F);
		if (e.pose == FiguraEntity.Pose.FESTA) {
			e.walkAnimationPos = t * 0.55F;
			e.walkAnimationSpeed = 0.65F;
			e.bodyRot += Mth.sin(t * 0.11F) * 55F;
			e.y += Math.abs(Mth.sin(t * 0.22F)) * 0.12;
		}
		if (e.pose == FiguraEntity.Pose.TRABALHANDO) { // golpes de ferramenta, com pausa para respirar
			float k = t * 0.055F % 7F;
			e.attackTime = k < 5F ? k % 1F : 0F;
			e.yRot *= 0.3F;
			e.xRot = 24F;
		}
		if (maca(e))
			blocos.update(e.maca, RegistroCidade.MACA.get().defaultBlockState(), CONTEXTO);
		else
			e.maca.clear();
	}

	/** Para o retrato da conversa: a mesma pessoa, de pé. */
	public static void paraRetrato(net.minecraft.client.renderer.entity.state.EntityRenderState s) {
		if (s instanceof Estado e && (deitada(e) || e.pose == FiguraEntity.Pose.SENTADA)) {
			e.pose = FiguraEntity.Pose.EM_PE;
			e.isPassenger = false;
		}
		if (s instanceof Estado e && e.visual.indexOf(':') > 0) // criança: o rosto enche a moldura
			e.visual = e.visual.substring(0, e.visual.indexOf(':'));
	}

	private static boolean maca(Estado e) {
		return e.pose == FiguraEntity.Pose.NA_MACA || e.pose == FiguraEntity.Pose.SO_MACA;
	}

	private static boolean deitada(Estado e) {
		return e.pose == FiguraEntity.Pose.NA_MACA || e.pose == FiguraEntity.Pose.DEITADA;
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(180F - e.bodyRot));
		if (maca(e)) {
			pose.pushPose();
			pose.translate(-0.5F, 0F, -0.5F);
			e.maca.submit(pose, saida, e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor);
			pose.popPose();
		}
		if (e.pose != FiguraEntity.Pose.SO_MACA) {
			if (deitada(e)) { // de costas, com a cabeça para a frente da figura (o travesseiro da maca)
				pose.translate(0F, (e.pose == FiguraEntity.Pose.NA_MACA ? 0.75F : 0F) + 0.13F, 0.88F);
				pose.mulPose(Axis.XP.rotationDegrees(-90F));
			} else if (e.pose == FiguraEntity.Pose.SENTADA)
				pose.translate(0F, -0.62F, 0F);
			else if (e.pose == FiguraEntity.Pose.AJOELHADA)
				pose.translate(0F, -0.12F, 0F);
			if (e.espirito)
				gente.espirito(e, e.visual, (0.62F + 0.08F * Mth.sin(e.ageInTicks * 0.08F)) * e.nitidez, pose, saida);
			else
				gente.desenhar(e, e.visual, e.lightCoords, pose, saida);
		}
		pose.popPose();
	}
}
