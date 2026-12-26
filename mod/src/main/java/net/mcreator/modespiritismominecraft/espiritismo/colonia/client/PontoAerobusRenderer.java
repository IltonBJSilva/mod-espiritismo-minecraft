package net.mcreator.modespiritismominecraft.espiritismo.colonia.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.PontoAerobusEntity;

import java.util.ArrayList;
import java.util.List;

/** Desenha quem espera o aeróbus na estação. */
public final class PontoAerobusRenderer extends EntityRenderer<PontoAerobusEntity, PontoAerobusRenderer.Estado> {
	public static final class Estado extends EntityRenderState {
		final List<PessoasAerobus.Pessoa> pessoas = new ArrayList<>();
	}

	private final PessoasAerobus pessoas;

	public PontoAerobusRenderer(EntityRendererProvider.Context c) {
		super(c);
		pessoas = new PessoasAerobus(c);
	}

	@Override
	public Estado createRenderState() {
		return new Estado();
	}

	@Override
	public void extractRenderState(PontoAerobusEntity ponto, Estado e, float parcial) {
		super.extractRenderState(ponto, e, parcial);
		e.pessoas.clear();
		for (int i = 0; i < PontoAerobusEntity.LUGARES; i++) {
			float t = (ponto.tickCount - ponto.troca[i] + parcial) / 14F, idade = e.ageInTicks + i * 131;
			double x = PontoAerobusEntity.VAGAS[i][0], y = PontoAerobusEntity.VAGAS[i][1], z = PontoAerobusEntity.VAGAS[i][2];
			float giro = (float) PontoAerobusEntity.VAGAS[i][3]; // viradas para o carro, cada uma do seu jeito
			boolean sentada = PontoAerobusEntity.VAGAS[i][4] > 0;
			if (!ponto.agora[i].isEmpty())
				e.pessoas.add(new PessoasAerobus.Pessoa(ponto.agora[i], x, y, z, giro, sentada, Math.min(1F, t), idade, e.lightCoords));
			else if (!ponto.antes[i].isEmpty() && t < 1F)
				e.pessoas.add(new PessoasAerobus.Pessoa(ponto.antes[i], x, y, z, giro, sentada, 1F - t, idade, e.lightCoords));
		}
	}

	@Override
	public void submit(Estado e, PoseStack pose, SubmitNodeCollector saida, CameraRenderState camera) {
		super.submit(e, pose, saida, camera);
		pessoas.desenhar(e.pessoas, pose, saida);
	}

	@Override
	protected AABB getBoundingBoxForCulling(PontoAerobusEntity ponto) {
		return ponto.getBoundingBox().inflate(9, 4, 9);
	}
}
