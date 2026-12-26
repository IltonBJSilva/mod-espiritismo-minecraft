package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.Pose;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.FiguraLazer.Gesto;

import java.util.ArrayList;
import java.util.List;

/** A festa do dia: varais, a peça principal no meio, mesa com a comida, gente em volta e música. Some inteira ao terminar. */
final class FestaNoParque extends Momento {
	private static final String[] FALAS = {"Que bom que você veio!", "Prove, tem para todo mundo.", "Aqui cada um festeja do seu jeito, e todos cabem.", "Convida quem estiver só.", "Eu ajudei a pendurar tudo isso!", "Fica mais um pouco."};
	private final Calendario.Festa f;
	private final List<FiguraLazer> gente = new ArrayList<>();
	private Vec3 c = Vec3.ZERO;

	FestaNoParque(Lugar em, Calendario.Festa f) {
		super(em);
		this.f = f;
	}

	@Override
	Vec3 meio() {
		return em.p(c.x, 0, c.z);
	}

	@Override
	boolean montar() {
		List<Vec3> v = em.vagas(24, 18, 7, 7, 4, 1, 40, new ArrayList<>());
		if (v.isEmpty())
			return false;
		c = v.getFirst();
		for (int i = 0; i < 4; i++) {
			int a = i % 2 * 2 - 1, b = i / 2 * 2 - 1;
			peca("mastro", c.add(3.2 * a, 0, 3.2 * b), 0, 1.6F);
		}
		peca(f.varal, c.add(0, 1.15, 3.2), em.yaw(0, 1), 2.1F);
		peca(f.varal, c.add(0, 1.15, -3.2), em.yaw(0, 1), 2.1F);
		peca(f.varal, c.add(3.2, 1.15, 0), em.yaw(1, 0), 2.1F);
		peca(f.varal, c.add(-3.2, 1.15, 0), em.yaw(1, 0), 2.1F);
		switch (f) {
			case DIWALI -> {
				peca("rangoli", c, 0, 2.6F);
				for (int i = 0; i < 6; i++)
					peca("diya", c.add(Math.cos(i * Math.PI / 3) * 1.6, 0, Math.sin(i * Math.PI / 3) * 1.6), 0, 0.6F);
			}
			case ROSH -> {
				peca("mesa_festa", c, em.yaw(0, 1), 0.8F);
				peca("shofar", c.add(0, 0.64, 0), em.yaw(0, 1), 0.9F);
			}
			case VESAK, EID -> {
				for (int i = 0; i < 5; i++)
					peca(f.peca, c.add(Math.cos(i * Math.PI * 0.4) * 1.3, i % 2 * 0.12, Math.sin(i * Math.PI * 0.4) * 1.3), i * 40, i == 0 ? 1.5F : 1F);
			}
			case NATAL -> {
				peca("arvore_natal", c, 0, 1.6F);
				peca("caixa_doacoes", c.add(1.6, 0, 1.2), em.yaw(0, 1), 0.8F);
			}
			case IEMANJA -> {
				peca("barquinho", c, em.yaw(0, 1), 1.2F);
				peca("vaso_flores", c.add(-1.5, 0, 0.8), 0, 0.9F);
				peca("vaso_flores", c.add(1.5, 0, 0.8), 0, 0.9F);
			}
			default -> peca(f.peca, c, em.yaw(0, -1), f == Calendario.Festa.JUNINA ? 1.2F : 1F);
		}
		Vec3 mesa = c.add(0, 0, 2.6);
		peca("mesa_festa", mesa, em.yaw(0, -1), 1F).usar(this::cartao);
		for (int i = -1; i <= 1; i++)
			peca(f.comida, mesa.add(i * 0.62, 0.8, 0), em.yaw(0, -1), 0.6F);
		Gesto[] g = switch (f) {
			case LIVRO, ROSH -> new Gesto[]{Gesto.LER, Gesto.BEBER, Gesto.LER, Gesto.NADA};
			case VESAK -> new Gesto[]{Gesto.NADA, Gesto.LER, Gesto.NADA, Gesto.NADA};
			case NATAL, EID -> new Gesto[]{Gesto.ENTREGAR, Gesto.BEBER, Gesto.ACENAR, Gesto.ENTREGAR};
			case JUNINA, IEMANJA -> new Gesto[]{Gesto.PANDEIRO, Gesto.PALMAS, Gesto.PALMAS, Gesto.PALMAS};
			default -> new Gesto[]{Gesto.PALMAS, Gesto.BEBER, Gesto.PALMAS, Gesto.ACENAR};
		};
		for (int i = 0; i < 5; i++) {
			double a = Math.PI * (0.92 + 0.29 * i); // o lado da mesa fica livre
			Vec3 q = c.add(Math.cos(a) * 2.5, 0, Math.sin(a) * 2.5);
			FiguraLazer p = figura(q, em.yaw(c.x - q.x, c.z - q.z), f == Calendario.Festa.JUNINA && i > 2 ? Pose.FESTA : Pose.EM_PE, g[i % 4]);
			p.papel(this::cartao);
			gente.add(p);
		}
		return true;
	}

	/** O cartão da festa e, uma vez por dia, a comida. */
	private void cartao(ServerPlayer p) {
		CompoundTag t = new CompoundTag();
		t.putInt("festa", f.ordinal());
		t.putString("de", f == Calendario.Festa.ANIVERSARIO ? gente.getFirst().pessoa().nomeCompleto() : "");
		t.putBoolean("comida", Programa.podeProvar(p));
		PacotesLazer.mandar(p, "festa", t);
	}

	Calendario.Festa festa() {
		return f;
	}

	@Override
	void tick() {
		int dura = f == Calendario.Festa.ANIVERSARIO ? 340 : f == Calendario.Festa.NATAL ? 1060 : 700;
		if (idade % dura == 20)
			RegistroLazer.tocar(l, meio().add(0, 1, 0), "festa." + f.musica, SoundSource.RECORDS, 1F, 1F);
		if (idade % 160 == 90)
			Rodas.balao(gente.get(r.nextInt(gente.size())), um(FALAS), 80, 2);
	}
}
