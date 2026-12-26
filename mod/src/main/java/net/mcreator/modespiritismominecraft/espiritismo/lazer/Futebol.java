package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity.Pose;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.FiguraLazer.Gesto;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Pelada de três contra três na quadra do parque. O jogador entra em campo e chuta: passa a jogar pelo time que está perdendo. */
final class Futebol extends Momento {
	/** A quadra, nas coordenadas da planta do parque. */
	static final double X0 = 7, X1 = 14, Z0 = 24.2, Z1 = 37.8, MX = 10.5, MZ = 31, TRAVE = 2.2, ALTURA = 1.85;
	private static final int PARA_GANHAR = 5, TEMPO = 3600;
	private static final String[] NOMES = {"Azul", "Laranja"}, GRITOS = {"Gooool!", "Que golaço!", "Essa foi bonita!", "Pode anotar aí!"}, PEDIDOS = {"Toca!", "Tô livre!", "Vai, vai!", "Volta, volta!", "Olha a marcação!", "Boa bola!"};
	private final FiguraLazer[] j = new FiguraLazer[6];
	private final Map<UUID, Integer> time = new HashMap<>();
	final int[] gols = new int[2];
	BolaEntity bola;
	private AderecoEntity placar;
	private int festa, parada, relogio = TEMPO, fimDeJogo;

	Futebol(Lugar em) {
		super(em);
	}

	@Override
	Vec3 meio() {
		return em.p(MX, 0, MZ);
	}

	private static Vec3 posto(int i) {
		int t = i / 3, k = i % 3;
		double z = k == 0 ? 0.5 : k == 1 ? 3.6 : 5.6;
		return new Vec3(k == 0 ? MX : k == 1 ? 8.6 : 12.4, 0, t == 0 ? Z0 + z : Z1 - z);
	}

	@Override
	boolean montar() {
		if (!em.livre(8, 26, 13, 36, 2))
			return false;
		bola = BolaEntity.criar(l, em.p(MX, 0.3, MZ), true);
		if (bola == null)
			return false;
		vivos.add(bola);
		peca("gol", new Vec3(MX, 0, Z0), em.yaw(0, 1), 2.7F);
		peca("gol", new Vec3(MX, 0, Z1), em.yaw(0, -1), 2.7F);
		placar = peca("placar", new Vec3(5.6, 0, MZ), em.yaw(1, 0), 1.5F);
		for (int i = 0; i < 6; i++) {
			j[i] = figura(posto(i), em.yaw(0, i < 3 ? 1 : -1), Pose.EM_PE, Gesto.NADA);
			j[i].colete(i < 3 ? "colete_azul" : "colete_laranja");
			FiguraLazer f = j[i];
			f.papel(p -> Rodas.balao(f, "Entra aí! É só chutar a bola.", 60, 0));
		}
		for (int i = 0; i < 3; i++)
			figura(new Vec3(15.6, 0, 27 + 3.6 * i), em.yaw(-1, 0), Pose.EM_PE, Gesto.TORCER);
		RegistroLazer.tocar(l, meio(), "jogo.apito", SoundSource.NEUTRAL, 0.7F, 1F);
		mostrar();
		return true;
	}

	private void mostrar() {
		placar.texto(gols[0] + "  x  " + gols[1]);
		for (ServerPlayer p : perto(26)) {
			CompoundTag t = new CompoundTag();
			t.putInt("a", gols[0]);
			t.putInt("b", gols[1]);
			t.putInt("seg", Math.max(0, relogio / 20));
			t.putInt("time", time.getOrDefault(p.getUUID(), -1));
			PacotesLazer.mandar(p, "placar", t);
		}
	}

	private void recomecar() {
		bola.repor(em.p(MX, 0.3, MZ));
		for (int i = 0; i < 6; i++) {
			j[i].gesto(Gesto.NADA);
			ir(i, posto(i), 0.2);
		}
	}

	private void ir(int i, Vec3 planta, double passo) {
		Vec3 q = em.p(Mth.clamp(planta.x, X0 + 0.3, X1 - 0.3), 0, Mth.clamp(planta.z, Z0 + 0.2, Z1 - 0.2));
		if (q.distanceTo(j[i].position()) > 0.25)
			j[i].ir(q, passo);
	}

	@Override
	void tick() {
		if (idade % 20 == 0)
			mostrar();
		if (fimDeJogo > 0) {
			if (--fimDeJogo == 0) {
				gols[0] = gols[1] = 0;
				relogio = TEMPO;
				time.clear();
				recomecar();
				RegistroLazer.tocar(l, meio(), "jogo.apito", SoundSource.NEUTRAL, 0.7F, 1F);
			}
			return;
		}
		if (festa > 0) {
			if (--festa == 0)
				recomecar();
			return;
		}
		if (--relogio <= 0 || Math.max(gols[0], gols[1]) >= PARA_GANHAR) {
			acabou();
			return;
		}
		if (bola.isRemoved()) {
			bola = BolaEntity.criar(l, em.p(MX, 0.3, MZ), true);
			vivos.add(bola);
		}
		if (bola.ultimo instanceof Player p && !time.containsKey(p.getUUID())) {
			int t = gols[0] <= gols[1] ? 0 : 1;
			time.put(p.getUUID(), t);
			mostrar();
		}
		Vec3 b = em.planta(bola.position());
		if (gol(b))
			return;
		bordas(b);
		parada = bola.rumo().horizontalDistance() < 0.01 ? parada + 1 : 0;
		if (parada > 160) {
			bola.repor(em.p(MX, 0.3, MZ));
			parada = 0;
		}
		for (int t = 0; t < 2; t++)
			jogar(t, b);
		if (idade % 70 == 0 && r.nextInt(3) == 0)
			Rodas.balao(j[r.nextInt(6)], um(PEDIDOS), 40, 0);
	}

	private boolean gol(Vec3 b) {
		if (Math.abs(b.x - MX) > TRAVE || b.y > ALTURA || b.z > Z0 && b.z < Z1)
			return false;
		int t = b.z <= Z0 ? 1 : 0; // o azul ataca para o fundo do parque
		gols[t]++;
		festa = 70;
		for (int i = 0; i < 6; i++) {
			j[i].ir(null, 0);
			j[i].gesto(i / 3 == t ? Gesto.TORCER : Gesto.NADA);
		}
		boolean seu = bola.ultimo instanceof ServerPlayer p && time.getOrDefault(p.getUUID(), -1) == t;
		Rodas.balao(j[t * 3 + 1 + r.nextInt(2)], seu ? "Jogou muito! Que gol!" : um(GRITOS), 60, 2);
		RegistroLazer.tocar(l, meio(), "jogo.torcida", SoundSource.NEUTRAL, 1F, 1F);
		Vec3 q = bola.position();
		l.sendParticles(ParticleTypes.FIREWORK, q.x, q.y + 1, q.z, 24, 0.8, 0.6, 0.8, 0.08);
		mostrar();
		return true;
	}

	/** Tabela: a bola volta nas laterais e na linha de fundo; se fugir da quadra, alguém a repõe. */
	private void bordas(Vec3 b) {
		Vec3 v = em.planta(bola.position().add(bola.rumo())).subtract(b);
		double vx = b.x < X0 && v.x < 0 || b.x > X1 && v.x > 0 ? -0.7 * v.x : v.x, vz = Math.abs(b.x - MX) > TRAVE && (b.z < Z0 && v.z < 0 || b.z > Z1 && v.z > 0) ? -0.7 * v.z : v.z;
		if (vx != v.x || vz != v.z)
			bola.rumo(em.v(vx, v.y, vz));
		if (b.x < X0 - 3 || b.x > X1 + 3 || b.z < Z0 - 4 || b.z > Z1 + 4 || b.y < -2)
			bola.repor(em.p(MX, 0.3, MZ));
	}

	private void jogar(int t, Vec3 b) {
		int frente = t == 0 ? 1 : -1, g = t * 3;
		double fundo = t == 0 ? Z0 : Z1, alvo = t == 0 ? Z1 : Z0;
		Vec3 a1 = em.planta(j[g + 1].position()), a2 = em.planta(j[g + 2].position());
		int quem = dist(a1, b) <= dist(a2, b) ? g + 1 : g + 2, outro = quem == g + 1 ? g + 2 : g + 1;
		ir(g, new Vec3(Mth.clamp(b.x, MX - 1.7, MX + 1.7), 0, fundo + frente * (Math.abs(b.z - fundo) < 2.5 ? 0.9 : 0.4)), 0.13);
		ir(quem, b.add(0, 0, -frente * 0.4), 0.165);
		ir(outro, new Vec3(MX + (b.x < MX ? 1.9 : -1.9), 0, Mth.clamp(b.z + frente * 2.6, Z0 + 2.5, Z1 - 2.5)), 0.13);
		if (!bola.livre() || b.y > 1.6)
			return;
		if (dist(em.planta(j[g].position()), b) < 0.95 && r.nextInt(10) < 6) { // defesa do goleiro
			bola.chutar(j[g], em.v((r.nextDouble() - 0.5) * 0.4, 0.2, frente * 0.5));
			return;
		}
		if (b.y > 0.9 || dist(em.planta(j[quem].position()), b) > 0.8)
			return;
		double falta = Math.abs(alvo - b.z);
		if (falta < 7 && r.nextInt(3) > 0) {
			Vec3 d = new Vec3(MX + (r.nextDouble() * 2 - 1) * 2.5 - b.x, 0, alvo + frente - b.z).normalize().scale(0.42 + falta * 0.025);
			bola.chutar(j[quem], em.v(d.x, 0.06 + r.nextDouble() * 0.14, d.z));
		} else if (r.nextInt(3) == 0) {
			Vec3 o = em.planta(j[outro].position()).add(0, 0, frente * 1.2).subtract(b), d = new Vec3(o.x, 0, o.z).normalize().scale(0.36);
			bola.chutar(j[quem], em.v(d.x, 0.05, d.z));
		} else
			bola.chutar(j[quem], em.v((r.nextDouble() - 0.5) * 0.2, 0.02, frente * 0.27));
	}

	private static double dist(Vec3 a, Vec3 b) {
		return Math.hypot(a.x - b.x, a.z - b.z);
	}

	private void acabou() {
		fimDeJogo = 200;
		int v = Integer.compare(gols[0], gols[1]);
		for (int i = 0; i < 6; i++) {
			j[i].ir(null, 0);
			j[i].gesto(Gesto.PALMAS);
		}
		Rodas.balao(j[v >= 0 ? 1 : 4], v == 0 ? "Empate justo. Jogo bom é assim!" : "O " + NOMES[v > 0 ? 0 : 1] + " levou, mas todo mundo jogou bem!", 120, 2);
		RegistroLazer.tocar(l, meio(), "jogo.apito", SoundSource.NEUTRAL, 0.8F, 0.95F);
		RegistroLazer.tocar(l, meio(), "jogo.aplauso", SoundSource.NEUTRAL, 0.8F, 1F);
	}
}
