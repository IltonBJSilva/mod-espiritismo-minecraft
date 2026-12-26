package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Mantém os carros e pedestres de um conjunto de ruas: cria aos poucos perto dos jogadores e retira os que ficaram longe. */
final class Gerente {
	/** Nascem fora desta distância (para não surgirem na frente de alguém) e somem além de {@link #LONGE}. */
	static final double CARRO_MIN = 40, CARRO_MAX = 88, PEDESTRE_MIN = 22, PEDESTRE_MAX = 56, LONGE = 116, LONGE_PEDESTRE = 76;

	final Vias vias;
	final Set<CarroTransitoEntity> carros = new LinkedHashSet<>();
	final Set<PedestreEntity> pedestres = new LinkedHashSet<>();

	Gerente(Vias vias) {
		this.vias = vias;
	}

	/**
	 * Completa o movimento em volta de {@code centro} (no máximo um carro e dois pedestres por chamada).
	 *
	 * @return false se não há rua nem calçada por perto (dá para esperar mais até a próxima tentativa)
	 */
	boolean completar(ServerLevel level, Vec3 centro, int maxCarros, int maxPedestres) {
		RandomSource r = level.getRandom();
		boolean ha = false;
		if (contar(carros, level, centro, LONGE) < maxCarros) {
			Trecho t = vias.sortear(level, centro, CARRO_MIN, CARRO_MAX, r, false);
			ha |= t != null;
			if (t != null && !t.cruzamento() && t.pontos().length > 1)
				criarCarro(level, t, ModeloCarro.sortear(r));
		} else
			ha = true;
		for (int i = 0; i < 2; i++)
			if (contar(pedestres, level, centro, LONGE_PEDESTRE) < maxPedestres) {
				Trecho t = vias.sortear(level, centro, PEDESTRE_MIN, PEDESTRE_MAX, r, true);
				ha |= t != null;
				if (t != null && !t.cruzamento() && t.pontos().length > 1)
					criarPedestre(level, t);
			} else
				ha = true;
		return ha;
	}

	/** null se o lugar estiver ocupado ou fora da área ativa. */
	CarroTransitoEntity criarCarro(ServerLevel level, Trecho t, int aparencia) {
		return criarCarro(level, t, aparencia, vias);
	}

	/** @param caminho quem escolhe as ruas (uma ambulância tem destino certo) */
	CarroTransitoEntity criarCarro(ServerLevel level, Trecho t, int aparencia, Vias caminho) {
		return criarCarro(level, new CarroTransitoEntity(RegistroTransito.CARRO_TRANSITO.get(), level), t, aparencia, caminho);
	}

	CarroTransitoEntity criarCarro(ServerLevel level, CarroTransitoEntity c, Trecho t, int aparencia, Vias caminho) {
		c.iniciar(this, t, aparencia, caminho);
		if (!level.isPositionEntityTicking(c.blockPosition()))
			return null;
		for (Entity e : level.getEntities(c, c.getBoundingBox().inflate(9, 2, 9), e -> e instanceof Veiculo))
			if (Pessoas.plano(e.position(), c.position()) < c.modelo().meioComprimento + ((Veiculo) e).modelo().meioComprimento + 1.5)
				return null;
		if (!level.addFreshEntity(c))
			return null;
		carros.add(c);
		return c;
	}

	/** Um trecho sorteado para alguém que precisa chegar logo, ou null. */
	@org.jspecify.annotations.Nullable
	PedestreEntity trazer(ServerLevel level, Vec3 centro, net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa quem) {
		Trecho t = vias.sortear(level, centro, 14, 34, level.getRandom(), true);
		return t == null || t.cruzamento() || t.pontos().length < 2 ? null : criarPedestre(level, t, quem);
	}

	PedestreEntity criarPedestre(ServerLevel level, Trecho t) {
		return criarPedestre(level, t, Cidades.sortear(level, t.pontos()[0], level.getRandom(), id -> {
			for (PedestreEntity o : pedestres)
				if (!o.isRemoved() && o.pessoa() != null && o.pessoa().id() == id)
					return true;
			return net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.internado(level, id);
		}));
	}

	private PedestreEntity criarPedestre(ServerLevel level, Trecho t, net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa quem) {
		PedestreEntity p = new PedestreEntity(RegistroTransito.PEDESTRE.get(), level);
		p.iniciar(this, t, quem);
		if (!level.isPositionEntityTicking(p.blockPosition()) || !level.addFreshEntity(p))
			return null;
		pedestres.add(p);
		return p;
	}

	private static int contar(Collection<? extends Entity> l, ServerLevel level, Vec3 centro, double raio) {
		int n = 0;
		for (Entity e : l)
			if (!e.isRemoved() && e.level() == level && Pessoas.plano(e.position(), centro) < raio)
				n++;
		return n;
	}

	/** Retira de {@code level} quem está longe de todos os jogadores e esquece quem já saiu do mundo. */
	void recolher(ServerLevel level, List<Vec3> jogadores) {
		recolher(carros, level, jogadores, LONGE);
		recolher(pedestres, level, jogadores, LONGE_PEDESTRE);
	}

	private static void recolher(Set<? extends Entity> l, ServerLevel level, List<Vec3> jogadores, double raio) {
		l.removeIf(e -> {
			if (e.isRemoved())
				return true;
			if (e.level() != level)
				return false;
			if (e.isVehicle())
				return false;
			for (Vec3 j : jogadores)
				if (Pessoas.plano(e.position(), j) < raio)
					return false;
			e.discard();
			return true;
		});
	}

	boolean vazio() {
		return carros.isEmpty() && pedestres.isEmpty();
	}

	void encerrar() {
		carros.forEach(Entity::discard);
		pedestres.forEach(Entity::discard);
		carros.clear();
		pedestres.clear();
	}
}
