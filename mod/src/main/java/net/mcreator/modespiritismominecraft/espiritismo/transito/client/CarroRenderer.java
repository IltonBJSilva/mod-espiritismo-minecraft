package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.util.ARGB;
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

	public static class Estado extends EntityRenderState {
		ModeloCarro modelo = ModeloCarro.HATCH;
		public boolean taxi, pisca, sirene;
		public float giroRodas, volante;
		/** Setas ligadas (1 = esquerda, 2 = direita) e quanto as portas do metrô estão abertas de cada lado. */
		int setas;
		float portaDireita, portaEsquerda;
		boolean luzes = true, feixe;
		float yaw, ladeira, tranco;
		int cor, sujeira, amassado;
		String[] ocupantes = {};

		/** Tinta da camada de pintura. */
		public void cor(int c) {
			cor = c;
		}

		/** Mostra ou esconde a camada que brilha. */
		public void acender(boolean sim) {
			luzes = sim;
		}
	}

	/** Um modelo com as suas quatro camadas. */
	public record Partes(CarroModel[] modelo, Identifier[] textura) {
		public static Partes de(EntityRendererProvider.Context c, String nome) {
			Partes p = new Partes(new CarroModel[4], new Identifier[4]);
			for (int i = 0; i < 4; i++) {
				p.modelo[i] = new CarroModel(c.bakeLayer(camada(nome, i)));
				p.textura[i] = arquivo(nome + "_" + CAMADAS.get(i));
			}
			return p;
		}

		public void desenhar(Estado e, PoseStack pose, SubmitNodeCollector saida) {
			saida.submitModel(modelo[0], e, pose, RenderTypes.entityCutout(textura[0]), e.lightCoords, OverlayTexture.NO_OVERLAY, e.cor, null, e.outlineColor, null);
			saida.submitModel(modelo[1], e, pose, RenderTypes.entityCutout(textura[1]), e.lightCoords, OverlayTexture.NO_OVERLAY, e.outlineColor, null);
			if (e.luzes)
				saida.submitModel(modelo[3], e, pose, RenderTypes.eyes(textura[3]), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0, null);
			saida.order(1).submitModel(modelo[2], e, pose, RenderTypes.entityTranslucent(textura[2]), e.lightCoords, OverlayTexture.NO_OVERLAY, 0, null);
		}
	}

	private static final Identifier FEIXE = arquivo("feixe");

	private final Map<ModeloCarro, Partes> partes = new EnumMap<>(ModeloCarro.class);
	private final Gente gente;

	private static Identifier arquivo(String nome) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/entity/carros/" + nome + ".png");
	}

	public CarroRenderer(EntityRendererProvider.Context c) {
		super(c);
		for (ModeloCarro m : ModeloCarro.values())
			partes.put(m, Partes.de(c, m.arquivo()));
		gente = new Gente(c);
		shadowRadius = 1.1F;
	}

	private static ModelLayerLocation camada(String m, int i) {
		return new ModelLayerLocation(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "carro_" + m), CAMADAS.get(i));
	}

	/** Registra objetos de rua desenhados junto com os veículos. */
	public static void camadasDaRua(EntityRenderersEvent.RegisterLayerDefinitions e, List<String> nomes) {
		for (String n : nomes)
			camadas(e, n, VeiculosPecas.camadas(n));
	}

	public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions e, String m, List<Supplier<LayerDefinition>> l) {
		for (int i = 0; i < 4; i++)
			e.registerLayerDefinition(camada(m, i), l.get(i));
	}

	private static void camadas(EntityRenderersEvent.RegisterLayerDefinitions e, ModeloCarro m, List<Supplier<LayerDefinition>> l) {
		camadas(e, m.arquivo(), l);
	}

	@SubscribeEvent
	public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions e) {
		for (ModeloCarro m : ModeloCarro.values())
			if (m.ordinal() > ModeloCarro.BOMBEIROS.ordinal())
				camadas(e, m, VeiculosPecas.camadas(m.arquivo()));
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
		e.registerEntityRenderer(RegistroTransito.ONIBUS_LINHA.get(), CarroRenderer::new);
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
		e.sujeira = e.amassado = 0;
		boolean escuro = e.lightCoords != LightCoordsUtil.FULL_BRIGHT && (carro.level().isDarkOutside() || LightCoordsUtil.sky(e.lightCoords) < 6);
		if (carro instanceof CarroEntity c) {
			e.setas = (c.luz(CarroEntity.SETA_E) ? 1 : 0) | (c.luz(CarroEntity.SETA_D) ? 2 : 0);
			e.luzes = c.luz(CarroEntity.FAROL) || e.setas != 0 || c.isVehicle() && c.velocidade() <= 0;
			e.feixe = c.luz(CarroEntity.FAROL) && escuro;
			e.sujeira = c.sujeira();
			e.amassado = c.amassado();
		} else { // o trânsito liga a seta quando vira o volante
			e.setas = e.modelo.leve() || Math.abs(e.volante) < 0.14F ? 0 : e.volante > 0 ? 1 : 2;
			e.feixe = escuro && !e.modelo.leve();
		}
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
				if (e.modelo.coletivo()) // um pouco para dentro: o braço não atravessa a janela
					a = new Vec3(a.x * 0.85, a.y, a.z);
				gente.sentada(e.ocupantes[i], a.x, e.modelo == ModeloCarro.LIXO && i > 1 ? 0.39 : a.y - 0.6, a.z, e.ageInTicks + i * 97, i == 0, e.modelo == ModeloCarro.PATINETE || e.modelo == ModeloCarro.LIXO && i > 1, dentro, pose, saida);
			}
		Partes p = partes.get(e.modelo);
		p.desenhar(e, pose, saida);
		// Poeira e mossas por cima da pintura, tão fortes quanto o estado do carro.
		if (e.sujeira > 4)
			saida.order(1).submitModel(p.modelo[0], e, pose, RenderTypes.entityTranslucent(arquivo(e.modelo.arquivo() + "_sujeira")), e.lightCoords, OverlayTexture.NO_OVERLAY,
					ARGB.white(Math.min(1F, e.sujeira / 80F)), null, 0, null);
		if (e.amassado > 4)
			saida.order(1).submitModel(p.modelo[0], e, pose, RenderTypes.entityTranslucent(arquivo(e.modelo.arquivo() + "_amassado")), e.lightCoords, OverlayTexture.NO_OVERLAY,
					ARGB.white(Math.min(1F, 0.35F + e.amassado / 90F)), null, 0, null);
		if (e.feixe)
			feixe(e.modelo, pose, saida);
		pose.popPose();
	}

	/** Clarão dos faróis no chão, à frente do carro. */
	private static void feixe(ModeloCarro m, PoseStack pose, SubmitNodeCollector saida) {
		float z0 = (float) -m.meioComprimento, z1 = z0 - (m == ModeloCarro.MOTO ? 7F : 11F), a = (float) m.meiaLargura * 0.9F, b = m == ModeloCarro.MOTO ? 1.7F : 3.4F;
		saida.order(1).submitCustomGeometry(pose, RenderTypes.eyes(FEIXE), (p, v) -> {
			canto(p, v, -a, z0, 0F, 1F);
			canto(p, v, a, z0, 1F, 1F);
			canto(p, v, b, z1, 1F, 0F);
			canto(p, v, -b, z1, 0F, 0F);
		});
	}

	private static void canto(PoseStack.Pose p, VertexConsumer v, float x, float z, float u, float t) {
		v.addVertex(p, x, 0.07F, z).setColor(-1).setUv(u, t).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(p, 0F, 1F, 0F);
	}

	/** As pontas do carro passam da caixa de colisão. */
	@Override
	protected AABB getBoundingBoxForCulling(Entity e) {
		return e.getBoundingBox().inflate(((Veiculo) e).modelo().meioComprimento);
	}
}
