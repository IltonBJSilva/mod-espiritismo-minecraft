package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.Pose;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.FiguraLazer.Gesto;

import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Roda de violão no fim da tarde: um toca, os outros cantam (os versos saem em balões) e batem palma. */
final class RodaDeViolao extends Momento {
	record Verso(int tique, String texto) {
	}

	record Cancao(String nome, int duracao, List<Verso> letra) {
		/** Lê o mapa que lazer_sons.py gera junto com o áudio. */
		static Cancao ler(String nome) {
			try (var in = RegistroLazer.class.getResourceAsStream("/assets/" + RegistroLazer.NS + "/ritmo/" + nome + ".json")) {
				var o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
				List<Verso> v = new ArrayList<>();
				o.getAsJsonArray("letra").forEach(e -> v.add(new Verso((int) (e.getAsJsonObject().get("t").getAsDouble() * 20), e.getAsJsonObject().get("texto").getAsString())));
				return new Cancao(nome, (int) (o.get("duracao").getAsDouble() * 20), v);
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
	}

	static final String[] CANCOES = {"ciranda", "quintal", "alegria"};
	private final List<FiguraLazer> gente = new ArrayList<>();
	private Vec3 c = Vec3.ZERO;
	private int qual, t = -40;
	private Cancao musica = Cancao.ler(CANCOES[0]);

	RodaDeViolao(Lugar em) {
		super(em);
	}

	@Override
	Vec3 meio() {
		return em.p(c.x, 0, c.z);
	}

	@Override
	boolean montar() {
		List<Vec3> v = em.vagas(20, 10, 5, 5, 3, 1, 40, new ArrayList<>());
		if (v.isEmpty())
			return false;
		c = v.getFirst();
		peca("tapete_petisco", c, em.yaw(0, 1), 0.9F);
		for (int i = 0; i < 5; i++) {
			double a = Math.PI * 2 * i / 5 + 0.3;
			Vec3 q = c.add(Math.cos(a) * 1.9, 0, Math.sin(a) * 1.9);
			gente.add(figura(q, em.yaw(c.x - q.x, c.z - q.z), Pose.EM_PE, i == 0 ? Gesto.VIOLAO : i == 1 ? Gesto.PANDEIRO : Gesto.NADA));
		}
		gente.getFirst().papel(p -> {
			if (t < 0 || t > 200)
				Rodas.balao(gente.getFirst(), t < 0 ? "Já vai começar!" : "Canta com a gente! Depois dessa vem outra.", 60, 2);
		});
		return true;
	}

	@Override
	void tick() {
		t++;
		if (t == 0) {
			RegistroLazer.tocar(l, meio().add(0, 1, 0), "cancao." + musica.nome, SoundSource.RECORDS, 1.1F, 1F);
			gente.subList(2, 5).forEach(f -> f.gesto(Gesto.PALMAS));
		}
		for (int i = 0; i < musica.letra.size(); i++)
			if (musica.letra.get(i).tique == t) {
				Rodas.balao(gente.get(i % gente.size()), "♪ " + musica.letra.get(i).texto, 60, 2);
				Vec3 m = meio();
				l.sendParticles(ParticleTypes.NOTE, m.x, m.y + 2.2, m.z, 3, 1, 0.3, 1, 0.5);
			}
		if (t == musica.duracao + 20) {
			gente.subList(2, 5).forEach(f -> f.gesto(Gesto.NADA));
			RegistroLazer.tocar(l, meio(), "jogo.aplauso", SoundSource.NEUTRAL, 0.5F, 1.1F);
			musica = Cancao.ler(CANCOES[++qual % CANCOES.length]);
			t = -200;
		}
	}
}
