package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;

/** Decorações e peças; no telão, também o filme. */
final class DesenhoAdereco extends EntityRenderer<AderecoEntity, DesenhoAdereco.Estado> {
	private static final Identifier FILME = Identifier.fromNamespaceAndPath(RegistroLazer.NS, "textures/cinema/a_semente.png");
	private static final int COLUNAS = 16, LINHAS = 24, QUADROS_SEG = 6;

	static final class Estado extends EntityRenderState {
		final ItemStackRenderState item = new ItemStackRenderState();
		float yaw, escala;
		String texto = "";
		int quadro;
	}

	private final ItemModelResolver modelos;

	DesenhoAdereco(EntityRendererProvider.Context c) {
		super(c);
		modelos = c.getItemModelResolver();
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	/** As peças grandes passam da caixa da entidade: quem corta é a distância. */
	@Override
	protected boolean affectedByCulling(AderecoEntity a) {
		return false;
	}

	@Override
	public void extractRenderState(AderecoEntity a, Estado e, float parcial) {
		super.extractRenderState(a, e, parcial);
		e.yaw = a.getYRot();
		e.escala = a.escala();
		e.texto = a.texto();
		e.quadro = a.filme() < 0 ? -1 : (int) ((a.level().getGameTime() - a.filme() + parcial) / 20F * QUADROS_SEG);
		if (e.quadro >= COLUNAS * LINHAS)
			e.quadro = -1;
		modelos.updateForNonLiving(e.item, AderecoEntity.pilha(a.modelo()), ItemDisplayContext.NONE, a);
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(-e.yaw));
		pose.scale(e.escala, e.escala, e.escala);
		pose.pushPose();
		pose.translate(0F, 0.5F, 0F);
		e.item.submit(pose, saida, e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor);
		pose.popPose();
		if (e.quadro >= 0) { // a imagem ocupa a tela do modelo: 32 x 18, a partir de y = 5,6
			float u = e.quadro % COLUNAS / (float) COLUNAS, v = e.quadro / COLUNAS / (float) LINHAS, du = 1F / COLUNAS, dv = 1F / LINHAS;
			saida.submitCustomGeometry(pose, RenderTypes.text(FILME), (p, b) -> {
				b.addVertex(p, -1F, 1.475F, -0.028F).setColor(-1).setUv(u, v).setLight(0xF000F0);
				b.addVertex(p, -1F, 0.35F, -0.028F).setColor(-1).setUv(u, v + dv).setLight(0xF000F0);
				b.addVertex(p, 1F, 0.35F, -0.028F).setColor(-1).setUv(u + du, v + dv).setLight(0xF000F0);
				b.addVertex(p, 1F, 1.475F, -0.028F).setColor(-1).setUv(u + du, v).setLight(0xF000F0);
			});
		}
		if (!e.texto.isEmpty()) { // letreiro do placar
			Font f = Minecraft.getInstance().font;
			pose.translate(0F, 1.32F, 0.08F);
			pose.scale(0.034F, -0.034F, 0.034F);
			saida.submitText(pose, -f.width(e.texto) / 2F, 0F, Component.literal(e.texto).getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, 0xF000F0, 0xFFFFE08A, 0, 0);
		}
		pose.popPose();
	}
}
