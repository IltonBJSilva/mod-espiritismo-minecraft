package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;

/** Ambulância, viatura e caminhão dos bombeiros: um carro de serviço que vem de verdade pelas ruas até um ponto. */
final class Socorro {
	private Socorro() {
	}

	/**
	 * Manda um carro por {@code destino} até parar perto de {@code alvo}.
	 *
	 * @return null se não há caminho ou espaço para ele nascer
	 */
	@Nullable
	static CarroTransitoEntity enviar(ServerLevel l, Gerente g, Trecho destino, Vec3 alvo, ModeloCarro modelo) {
		return enviar(l, g, destino, alvo, modelo.aparencia(0xFFFFFF, false));
	}

	@Nullable
	private static CarroTransitoEntity enviar(ServerLevel l, Gerente g, Trecho destino, Vec3 alvo, int aparencia) {
		List<Trecho> rota = g.vias.chegada(l, destino, l.getRandom());
		for (int corte : new int[]{0, 24, 40}) {
			Trecho inicio = rota.isEmpty() ? destino : rota.getFirst();
			Vec3[] q = inicio.pontos();
			if (rota.isEmpty() && corte > 0 || q.length - corte < 12)
				break;
			Vias guiada = rota.isEmpty() ? g.vias : new Vias() {
				@Override
				public Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada) {
					return g.vias.sortear(l, perto, min, max, r, calcada);
				}

				@Override
				public Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada) {
					return t.id().equals(inicio.id()) ? rota.get(1) : t.id().equals(rota.get(1).id()) ? destino : g.vias.seguinte(l, t, r, calcada);
				}
			};
			CarroTransitoEntity c = g.criarCarro(l, new Trecho(inicio.id(), Arrays.copyOfRange(q, corte, q.length), inicio.velocidade(), false), aparencia, guiada);
			if (c == null)
				continue;
			if (!c.pararEm(l, alvo, 200)) {
				c.discard();
				continue;
			}
			c.sinais(CarroTransitoEntity.SIRENE, true);
			return c;
		}
		return null;
	}

	/** O mesmo, escolhendo sozinho a faixa de rua mais próxima de {@code alvo}. */
	@Nullable
	static CarroTransitoEntity enviar(ServerLevel l, Gerente g, Vec3 alvo, ModeloCarro modelo) {
		return enviar(l, g, alvo, modelo, modelo.aparencia(0xFFFFFF, false));
	}

	@Nullable
	static CarroTransitoEntity enviar(ServerLevel l, Gerente g, Vec3 alvo, ModeloCarro modelo, int aparencia) {
		Trecho melhor = null;
		double d = 12;
		for (int i = 0; i < 60; i++) {
			Trecho t = g.vias.sortear(l, alvo, 0, 45, l.getRandom(), false);
			if (t == null || !t.id().startsWith("c:"))
				continue;
			Vec3[] p = t.pontos();
			for (int k = Math.min(6, p.length - 1); k < p.length; k++) {
				double e = Pessoas.plano(p[k], alvo);
				if (e < d) {
					d = e;
					melhor = t;
				}
			}
		}
		return melhor == null ? null : enviar(l, g, melhor, alvo, aparencia);
	}

	/** Som e passagem livre nos sinais; chamar a cada tick enquanto o carro vem. */
	static void sirene(ServerLevel l, Gerente g, @Nullable CarroTransitoEntity c, int t, float tom) {
		if (c == null || c.isRemoved())
			return;
		if (t % 58 == 1)
			Sons.junto(c, Sons.SIRENE, SoundSource.NEUTRAL, 0.9F, tom);
		if (t % 10 == 0)
			g.vias.abrir(l, c.trecho());
	}

	/** Ponto ao lado do carro, na direção de {@code para}: por onde a equipe desce. */
	static Vec3 porta(CarroTransitoEntity c, Vec3 para) {
		Vec3 r = c.rumo(), d = new Vec3(-r.z, 0, r.x);
		double lado = para.subtract(c.position()).dot(d) >= 0 ? 1 : -1;
		return c.position().add(d.scale(lado * (c.modelo().meiaLargura + 0.6)));
	}

	static void embora(@Nullable CarroTransitoEntity c) {
		if (c == null || c.isRemoved())
			return;
		c.sinais(CarroTransitoEntity.SIRENE, false);
		c.prender(false);
		c.seguirViagem();
	}
}
