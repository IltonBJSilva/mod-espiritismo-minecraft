package net.mcreator.modespiritismominecraft.espiritismo.npc.client;

import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.HumanoidModel;

import net.mcreator.modespiritismominecraft.espiritismo.npc.TrabalhadorEntity;

/** Trabalhador encarnado: modelo de jogador (64x64 clássico) com a skin do papel, e nome/função (V3 §18). */
public class TrabalhadorRenderer extends HumanoidMobRenderer<TrabalhadorEntity, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
	private final Identifier textura;

	public TrabalhadorRenderer(EntityRendererProvider.Context context, Identifier textura) {
		super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
		this.textura = textura;
	}

	@Override
	public HumanoidRenderState createRenderState() {
		return new HumanoidRenderState();
	}

	@Override
	public void extractRenderState(TrabalhadorEntity entity, HumanoidRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		NomesNpc.completar(state, funcao(entity.papel()));
	}

	/** Segunda linha discreta. Para a homenagem a Divaldo Franco, só a indicação do lugar (sem falas atribuídas). */
	static String funcao(TrabalhadorEntity.Papel papel) {
		return papel == TrabalhadorEntity.Papel.DIVALDO ? "Mansão do Caminho" : "Centro Espírita | Trabalhador";
	}

	@Override
	protected boolean shouldShowName(TrabalhadorEntity entity, double distanceToCameraSq) {
		return NomesNpc.mostrar(entity, distanceToCameraSq, true);
	}

	@Override
	protected Component getNameTag(TrabalhadorEntity entity) {
		String nome = entity.hasCustomName() ? entity.getCustomName().getString() : entity.papel().nome;
		return NomesNpc.nome(nome, entity.papel() == TrabalhadorEntity.Papel.DIVALDO ? NomesNpc.Categoria.HISTORICO : NomesNpc.Categoria.TRABALHADOR);
	}

	@Override
	public Identifier getTextureLocation(HumanoidRenderState state) {
		return textura;
	}
}
