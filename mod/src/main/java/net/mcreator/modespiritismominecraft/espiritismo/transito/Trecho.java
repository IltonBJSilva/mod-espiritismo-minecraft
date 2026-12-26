package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.world.phys.Vec3;

/** Pedaço de faixa ou calçada: pontos a ~1 bloco um do outro, no sentido do movimento, y = altura dos pés/rodas. */
public record Trecho(String id, Vec3[] pontos, double velocidade /* blocos por tick */, boolean cruzamento) {
}
