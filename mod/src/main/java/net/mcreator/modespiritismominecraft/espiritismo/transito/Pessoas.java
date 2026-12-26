package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Quem faz um carro parar: jogadores, moradores, pedestres e animais. */
final class Pessoas {
	/** Distância que sobra entre o para-choque e a pessoa. */
	private static final double FOLGA = 0.45;

	private Pessoas() {
	}

	static boolean para(Entity e) {
		if (e instanceof PedestreEntity)
			return true;
		if (e instanceof net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity f)
			return !f.espirito(); // os carros não param por quem não veem
		return e instanceof LivingEntity v && v.isAlive() && !(e instanceof Enemy) && !(e instanceof ArmorStand) && !(e instanceof Player p && p.isSpectator());
	}

	/** Maior velocidade (blocos por tick) com que o carro ainda para antes de encostar em alguém. */
	static double limite(CarroEntity carro, double sinal, double velocidade, double freio) {
		ModeloCarro m = carro.modelo();
		Vec3 r = CarroEntity.rumo(carro.getYRot()).scale(sinal);
		double alcance = m.meioComprimento + velocidade * velocidade / (2 * freio) + 1.5;
		Vec3 p = carro.position();
		AABB busca = new AABB(p, p.add(r.scale(alcance))).inflate(m.meiaLargura + 0.5, 0, m.meiaLargura + 0.5).expandTowards(0, m.altura, 0);
		double limite = Double.MAX_VALUE;
		for (Entity e : carro.level().getEntities(carro, busca, e -> para(e) && !e.isPassengerOfSameVehicle(carro) && !e.isPassenger())) {
			double dx = e.getX() - p.x, dz = e.getZ() - p.z, w = e.getBbWidth() / 2;
			double adiante = dx * r.x + dz * r.z, lado = Math.abs(dx * r.z - dz * r.x);
			if (adiante <= 0 || lado > m.meiaLargura + w + 0.1)
				continue;
			limite = Math.min(limite, segura(adiante - m.meioComprimento - w - FOLGA, freio));
		}
		return limite;
	}

	/** Velocidade que ainda permite parar em {@code espaco} blocos. */
	static double segura(double espaco, double freio) {
		return espaco <= 0 ? 0 : Math.min(espaco, Math.sqrt(2 * freio * espaco));
	}

	static double plano(Vec3 a, Vec3 b) {
		return Math.sqrt(Mth.square(a.x - b.x) + Mth.square(a.z - b.z));
	}
}
