package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Giro das rodas e do volante no cliente, tirado do caminho que o carro fez no tick (vale para qualquer carro). */
public final class Rodagem {
	private float giro, giroAntes, volante, volanteAntes;
	/** Velocidade suavizada, em blocos por tick (também usada pelo som do motor). */
	private float velocidade;

	public void atualizar(Entity e, double entreEixos, double raio) {
		double r = e.getYRot() * Mth.DEG_TO_RAD;
		double andou = (e.getX() - e.xo) * -Math.sin(r) + (e.getZ() - e.zo) * Math.cos(r);
		if (Math.abs(andou) > 4) // teleporte
			andou = 0;
		giroAntes = giro;
		giro -= (float) (andou / raio);
		if (Math.abs(giro) > 1000) {
			giroAntes -= giro;
			giro = 0;
		}
		volanteAntes = volante;
		float vira = Mth.wrapDegrees(e.getYRot() - e.yRotO) * Mth.DEG_TO_RAD;
		float alvo = Math.abs(andou) < 0.01 ? volante : Mth.clamp((float) Math.atan(entreEixos * vira / andou), -0.6F, 0.6F);
		volante += (alvo - volante) * 0.35F;
		velocidade += ((float) Math.abs(andou) - velocidade) * 0.25F;
	}

	public float giro(float parcial) {
		return Mth.lerp(parcial, giroAntes, giro);
	}

	/** Ângulo das rodas da frente no modelo (y para cima): positivo vira para a esquerda. */
	public float volante(float parcial) {
		return -Mth.lerp(parcial, volanteAntes, volante);
	}

	public float velocidade() {
		return velocidade;
	}
}
