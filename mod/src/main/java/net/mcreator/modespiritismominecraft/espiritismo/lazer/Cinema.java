package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.Pose;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.FiguraLazer.Gesto;

import java.util.ArrayList;
import java.util.List;

/** Cinema ao ar livre na quadra, à noite: telão, cadeiras e o curta "A Semente". De graça. */
final class Cinema extends Momento {
	static final int ESPERA = 200, FILME = 1280, SESSAO = 2200;
	private AderecoEntity tela;
	private final List<FiguraLazer> plateia = new ArrayList<>();

	Cinema(Lugar em) {
		super(em);
	}

	@Override
	Vec3 meio() {
		return em.p(Futebol.MX, 0, Futebol.MZ);
	}

	@Override
	boolean montar() {
		if (!em.livre(8, 26, 13, 36, 2))
			return false;
		tela = peca("tela_cinema", new Vec3(Futebol.MX, 0, 36.9), em.yaw(0, -1), 3.4F);
		for (int f = 0; f < 3; f++)
			for (int k = 0; k < 4; k++) {
				Vec3 q = new Vec3(8.4 + k * 1.4, 0, 30.5 - f * 1.7);
				float y = em.yaw(0, 1);
				boolean livre = (f + k) % 2 == 1;
				AderecoEntity a = peca("cadeira_dobravel", q, y, 0.95F);
				if (livre)
					a.usar((ServerPlayer p) -> AssentoLazer.sentar(l, em.p(q.x, 0.5, q.z), y, p));
				else
					plateia.add(figura(q.add(0, 0.52, 0), y, Pose.SENTADA, k == 0 ? Gesto.BEBER : Gesto.NADA));
			}
		return true;
	}

	@Override
	void tick() {
		int t = idade % SESSAO;
		if (t == ESPERA) {
			tela.filme(l.getGameTime());
			plateia.forEach(f -> f.gesto(Gesto.NADA));
			RegistroLazer.tocar(l, tela.position().add(0, 2, 0), "filme.a_semente", SoundSource.RECORDS, 1.6F, 1F);
		} else if (t == ESPERA + FILME) {
			tela.filme(-1);
			plateia.forEach(f -> f.gesto(Gesto.PALMAS));
			RegistroLazer.tocar(l, meio(), "jogo.aplauso", SoundSource.NEUTRAL, 1F, 1F);
		} else if (t == ESPERA + FILME + 90)
			plateia.forEach(f -> f.gesto(Gesto.NADA));
	}
}
