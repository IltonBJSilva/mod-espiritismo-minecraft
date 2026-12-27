package net.mcreator.modespiritismominecraft.espiritismo.lojapropria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.ExpositorBlock;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.ExpositorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.RegistroLoja;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Desenha os produtos de verdade em cima das tábuas. */
public final class ExpositorRenderer implements BlockEntityRenderer<ExpositorEntity, ExpositorRenderer.Estado> {
	static final class Estado extends BlockEntityRenderState {
		final List<ItemStackRenderState> itens = new ArrayList<>();
		ExpositorBlock.Forma forma = ExpositorBlock.Forma.PRATELEIRA;
		Direction frente = Direction.NORTH;
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	public static final class Registro {
		@SubscribeEvent
		public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
			event.registerBlockEntityRenderer(RegistroLoja.EXPOSITOR.get(), ExpositorRenderer::new);
		}
	}

	private final ItemModelResolver modelos;

	public ExpositorRenderer(BlockEntityRendererProvider.Context c) {
		modelos = c.itemModelResolver();
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public int getViewDistance() {
		return 32;
	}

	@Override
	public void extractRenderState(ExpositorEntity e, Estado s, float parcial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay quebra) {
		BlockEntityRenderer.super.extractRenderState(e, s, parcial, camera, quebra);
		s.itens.clear();
		if (!(e.getBlockState().getBlock() instanceof ExpositorBlock b))
			return;
		s.forma = b.forma;
		s.frente = e.getBlockState().getValue(BlocoOrientado.FACING);
		for (int i = 0; i < Math.min(e.itens().size(), b.forma.lugares.length); i++) {
			ItemStackRenderState r = new ItemStackRenderState();
			modelos.updateForTopItem(r, e.itens().get(i), ItemDisplayContext.ON_SHELF, e.getLevel(), null, i);
			s.itens.add(r);
		}
	}

	@Override
	public void submit(Estado s, PoseStack m, SubmitNodeCollector c, CameraRenderState camera) {
		for (int i = 0; i < s.itens.size(); i++) {
			ItemStackRenderState r = s.itens.get(i);
			float[] q = s.forma.lugares[i];
			float k = s.forma.k / 16;
			AABB caixa = r.getModelBoundingBox();
			m.pushPose();
			m.translate(0.5F, 0, 0.5F);
			m.mulPose(Axis.YP.rotationDegrees(180 - s.frente.toYRot()));
			// Agora a frente do móvel é −z; o item olha para +z, então vira para quem chega.
			m.translate(0.5F - q[0] / 16, q[1] / 16, q[2] / 16 - 0.5F);
			m.mulPose(Axis.YP.rotationDegrees(180));
			m.scale(k, k, k);
			m.translate(0, -caixa.minY, 0);
			r.submit(m, c, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			m.popPose();
		}
	}
}
