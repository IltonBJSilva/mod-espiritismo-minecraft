package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ModeloCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.RegistroTransito;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Veiculo;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Desenha todos os carros: pintura tingida, casco, luzes acesas, gente nos bancos e, por último, os vidros. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class CarroRenderer extends EntityRenderer<Entity, CarroRenderer.Estado> {
	private static final List<String> CAMADAS = List.of("pintura", "casco", "vidro", "luz");

	public static final class Estado extends EntityRenderState {
		ModeloCarro modelo = ModeloCarro.HATCH;
		public boolean taxi, pisca, sirene;
		public float giroRodas, volante;
		float yaw, ladeira, tranco;
		int cor;
		String[] ocupantes = {};
	}

	private record Partes(CarroModel[] modelo, Identifier[] textura) {
	}

	private final Map<ModeloCarro, Partes> partes = new EnumMap<>(ModeloCarro.class);
	private final Gente gente;

	public CarroRenderer(EntityRendererProvider.Context c) {
		super(c);
		for (ModeloCarro m : ModeloCarro.values()) {
			Partes p = new Partes(new CarroModel[4], new Identifier[4]);
			for (int i = 0; i < 4; i++) {
				p.modelo[i] = new CarroModel(c.bakeLayer(camada(m, i)));
				p.textura[i] = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/entity/carros/" + m.arquivo() + "_" + CAMADAS.get(i) + ".png");
			}
			partes.put(m, p);
		}
		gente = new Gente(c);
		shadowRadius = 1.1F;
	}

	private static ModelLayerLocation camada(ModeloCarro m, int i) {
		return new ModelLayerLocation(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "carro_" + m.arquivo()), CAMADAS.get(i));
	}

	private static void camadas(EntityRenderersEvent.RegisterLayerDefinitions e, ModeloCarro m, List<Supplier<LayerDefinition>> l) {
		for (int i = 0; i < 4; i++)
			e.registerLayerDefinition(camada(m, i), l.get(i));
	}

	@SubscribeEvent
	public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions e) {
		camadas(e, ModeloCarro.HATCH, List.of(CarroModel::hatch_pintura, CarroModel::hatch_casco, CarroModel::hatch_vidro, CarroModel::hatch_luz));
		camadas(e, ModeloCarro.SEDA, List.of(CarroModel::seda_pintura, CarroModel::seda_casco, CarroModel::seda_vidro, CarroModel::seda_luz));
		camadas(e, ModeloCarro.ONIBUS, List.of(CarroModel::onibus_pintura, CarroModel::onibus_casco, CarroModel::onibus_vidro, CarroModel::onibus_luz));
		camadas(e, ModeloCarro.AMBULANCIA, List.of(CarroModel::ambulancia_pintura, CarroModel::ambulancia_casco, CarroModel::ambulancia_vidro, CarroModel::ambulancia_luz));
		camadas(e, ModeloCarro.SUV, List.of(CarroModel::suv_pintura, CarroModel::suv_casco, CarroModel::suv_vidro, CarroModel::suv_luz));
		camadas(e, ModeloCarro.PICAPE, List.of(CarroModel::picape_pintura, CarroModel::picape_casco, CarroModel::picape_vidro, CarroModel::picape_luz));
		camadas(e, ModeloCarro.BICICLETA, List.of(CarroModel::bicicleta_pintura, CarroModel::bicicleta_casco, CarroModel::bicicleta_vidro, CarroModel::bicicleta_luz));
		camadas(e, ModeloCarro.PATINETE, List.of(CarroModel::patinete_pintura, CarroModel::patinete_casco, CarroModel::patinete_vidro, CarroModel::patinete_luz));
		camadas(e, ModeloCarro.POLICIA, List.of(CarroModel::policia_pintura, CarroModel::policia_casco, CarroModel::policia_vidro, CarroModel::policia_luz));
		camadas(e, ModeloCarro.BOMBEIROS, List.of(CarroModel::bombeiros_pintura, CarroModel::bombeiros_casco, CarroModel::bombeiros_vidro, CarroModel::bombeiros_luz));
	}

	@SubscribeEvent
	public static void registrar(EntityRenderersEvent.RegisterRenderers e) {
		e.registerEntityRenderer(RegistroTransito.CARRO.get(), CarroRenderer::new);
		e.registerEntityRenderer(RegistroTransito.CARRO_TRANSITO.get(), CarroRenderer::new);
		e.registerEntityRenderer(RegistroTransito.PEDESTRE.get(), PedestreRenderer::new);
		e.registerEntityRenderer(net.mcreator.modespiritismominecraft.espiritismo.cidade.RegistroCidade.FIGURA.get(), FiguraRenderer::new);
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(Entity carro, Estado e, float parcial) {
		super.extractRenderState(carro, e, parcial);
		Veiculo v = (Veiculo) carro;
		int a = v.aparencia();
		e.modelo = ModeloCarro.modelo(a);
		e.taxi = ModeloCarro.taxi(a);
		e.cor = 0xFF000000 | ModeloCarro.cor(a);
		e.yaw = carro.getYRot(parcial);
		e.ladeira = carro.getXRot(parcial);
		e.giroRodas = v.rodagem().giro(parcial);
		e.volante = v.rodagem().volante(parcial);
		e.ocupantes = v.ocupantes();
		e.pisca = carro instanceof net.mcreator.modespiritismominecraft.espiritismo.transito.CarroTransitoEntity t && t.pisca();
		e.sirene = carro instanceof net.mcreator.modespiritismominecraft.espiritismo.transito.CarroTransitoEntity t && t.sirene();
		e.tranco = 0;
		if (carro instanceof CarroEntity c && c.getHurtTime() - parcial > 0) {
			float t = c.getHurtTime() - parcial;
			e.tranco = Mth.sin(t) * t * Math.max(0, c.getDamage() - parcial) / 40F * c.getHurtDir();
		}
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pose.pushPose();
		pose.mulPose(Axis.YP.rotationDegrees(180F - e.yaw));
		pose.mulPose(Axis.XP.rotationDegrees(-e.ladeira));
		pose.mulPose(Axis.ZP.rotationDegrees(e.tranco));
		int dentro = LightCoordsUtil.pack(Math.max(6, LightCoordsUtil.block(e.lightCoords)), LightCoordsUtil.sky(e.lightCoords));
		for (int i = 0; i < e.ocupantes.length; i++)
			if (!e.ocupantes[i].isEmpty()) {
				Vec3 a = e.modelo.assento(i, 180F);
				gente.sentada(e.ocupantes[i], a.x, a.y - 0.6, a.z, e.ageInTicks + i * 97, i == 0, e.modelo == ModeloCarro.PATINETE, dentro, pose, saida);
			}
		Partes p = partes.get(e.modelo);
		saida.submitModel(p.modelo[0], e, pose, RenderTypes.entityCutout(p.textura[0]), e.lightCoords, OverlayTexture.NO_OVERLAY, e.cor, null, e.outlineColor, null);
		saida.submitModel(p.modelo[1], e, pose, RenderTypes.entityCutout(p.textura[1]), e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor, null);
		saida.submitModel(p.modelo[3], e, pose, RenderTypes.eyes(p.textura[3]), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0, null);
		saida.order(1).submitModel(p.modelo[2], e, pose, RenderTypes.entityTranslucent(p.textura[2]), e.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
		pose.popPose();
	}

	/** As pontas do carro passam da caixa de colisão. */
	@Override
	protected AABB getBoundingBoxForCulling(Entity e) {
		return e.getBoundingBox().inflate(((Veiculo) e).modelo().meioComprimento);
	}
}
