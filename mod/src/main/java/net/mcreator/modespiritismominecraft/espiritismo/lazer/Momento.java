package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.FiguraLazer.Gesto;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Uma cena de lazer num parque. Só existe com alguém por perto e não deixa nada no mundo quando acaba. */
abstract class Momento {
	final Lugar em;
	final ServerLevel l;
	final RandomSource r;
	final List<Entity> vivos = new ArrayList<>();
	/** Começada pela ferramenta de testes: não olha a hora. */
	boolean forcado;
	int idade;
	private final Set<Long> gente = new HashSet<>();

	Momento(Lugar em) {
		this.em = em;
		l = em.l();
		r = l.getRandom();
	}

	/** Põe tudo no lugar; falso se não coube. */
	abstract boolean montar();

	abstract void tick();

	/** Centro da cena, no mundo. */
	abstract Vec3 meio();

	final void passar() {
		idade++;
		if (idade % 20 == 0)
			for (Entity e : vivos) {
				if (e instanceof PecaSolta p)
					p.manter(100);
				else if (e instanceof FiguraEntity f)
					f.manter(100);
			}
		tick();
	}

	void encerrar() {
		vivos.forEach(Entity::discard);
		vivos.clear();
	}

	AderecoEntity peca(String modelo, Vec3 planta, float yaw, float escala) {
		AderecoEntity a = AderecoEntity.criar(l, modelo, em.p(planta.x, planta.y, planta.z), yaw, escala);
		vivos.add(a);
		return a;
	}

	FiguraLazer figura(Vec3 planta, float yaw, FiguraEntity.Pose pose, Gesto g) {
		Vec3 m = em.p(planta.x, planta.y, planta.z);
		Pessoa q = Cidades.sortear(l, m, r, gente::contains);
		gente.add(q.id());
		FiguraLazer f = FiguraLazer.criar(l, m, yaw, q, pose, g);
		vivos.add(f);
		return f;
	}

	List<ServerPlayer> perto(double raio) {
		return l.getPlayers(p -> p.position().distanceTo(meio()) < raio);
	}

	<T> T um(T[] v) {
		return v[r.nextInt(v.length)];
	}
}
