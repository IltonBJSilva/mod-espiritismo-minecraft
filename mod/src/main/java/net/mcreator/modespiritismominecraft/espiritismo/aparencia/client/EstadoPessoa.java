package net.mcreator.modespiritismominecraft.espiritismo.aparencia.client;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura;

/** Estado de renderização de uma pessoa: textura, postura e altura. */
public class EstadoPessoa extends HumanoidRenderState {
	public Identifier textura;
	public Postura postura = Postura.NORMAL;
	/** Escala em relação ao jogador (1 = igual). */
	public float altura = 1F;
}
