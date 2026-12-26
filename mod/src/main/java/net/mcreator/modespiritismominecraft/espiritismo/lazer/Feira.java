package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.Pose;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Comercio;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.FiguraLazer.Gesto;

import java.util.ArrayList;
import java.util.List;

/** Feira livre de fim de semana: barracas que abrem a loja da feira. */
final class Feira extends Momento {
	private static final String[] CORES = {"vermelho", "verde", "azul", "amarelo"}, PREGAO = {"Olha a fruta fresquinha!", "Pode provar, sem compromisso!", "Banana, laranja, abacaxi!", "Hoje está tudo bonito!", "Leva três e paga dois!"};
	private final List<FiguraLazer> gente = new ArrayList<>();
	private Vec3 c = Vec3.ZERO;

	Feira(Lugar em) {
		super(em);
	}

	@Override
	Vec3 meio() {
		return em.p(c.x, 0, c.z);
	}

	@Override
	boolean montar() {
		List<Vec3> v = em.vagas(17, 5, 4, 4, 3, 4, 22, new ArrayList<>());
		if (v.size() < 2)
			return false;
		c = v.getFirst();
		for (int i = 0; i < v.size(); i++) {
			Vec3 q = v.get(i);
			int lado = q.z > 5 ? -1 : 1; // o balcão dá para o caminho da entrada
			peca("barraca_" + CORES[i], q.add(0, 0, -0.3 * lado), em.yaw(0, lado), 1.1F);
			FiguraLazer f = figura(q.add(0, 0, -0.55 * lado), em.yaw(0, lado), Pose.EM_PE, i % 2 == 0 ? Gesto.ACENAR : Gesto.NADA);
			f.papel(p -> Comercio.abrir(p, Loja.FEIRA, f.blockPosition()));
			gente.add(f);
		}
		return true;
	}

	@Override
	void tick() {
		if (idade % 1500 == 20)
			RegistroLazer.tocar(l, meio().add(0, 1, 0), "festa.feira", SoundSource.RECORDS, 0.7F, 1F);
		if (idade % 130 == 60)
			Rodas.balao(gente.get(r.nextInt(gente.size())), um(PREGAO), 70, 0);
	}
}
