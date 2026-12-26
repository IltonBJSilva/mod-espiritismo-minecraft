package net.mcreator.modespiritismominecraft.espiritismo.cutscene.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.AtorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.RegistroCutscene;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.Trajeto;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

/** O que um roteiro monta: tomadas de câmera, atores, falas, sons e o que acontece em cada segundo. */
final class Palco {
	static final int PRETO = 0x05070D, BRANCO = 0xF6F4EC;

	/** Uma tomada: a câmera percorre {@code camera} olhando para {@code alvo}, nos dois casos numa curva suave. */
	static final class Tomada {
		final double inicio, dura;
		Vec3[] camera, alvo;
		Vec3 pivo;
		boolean girar = true;
		float fov0 = 60, fov1 = 60;
		/** Olha para o ator, à altura dada, em vez de {@link #alvo}. */
		@Nullable AtorEntity segue;
		double altura;
		/** Câmera presa a um veículo: os pontos são (direita, cima, frente) dele. */
		@Nullable Entity veiculo;
		int desvio;

		Tomada(double inicio, double dura) {
			this.inicio = inicio;
			this.dura = dura;
		}

		Tomada camera(Vec3... p) {
			camera = p;
			return this;
		}

		Tomada olha(Vec3... p) {
			alvo = p;
			return this;
		}

		Tomada segue(AtorEntity a, double altura) {
			segue = a;
			this.altura = altura;
			return this;
		}

		Tomada lente(float de, float ate) {
			fov0 = de;
			fov1 = ate;
			return this;
		}

		/** O enquadramento só vale deste lado: se não couber, chega mais perto, sem dar a volta. */
		Tomada fixa() {
			girar = false;
			return this;
		}

		Tomada noVeiculo(Entity v) {
			veiculo = v;
			return this;
		}
	}

	/** {@code voz}: alguém fala (texto dourado); senão, é o narrador. */
	record Fala(double de, double ate, String texto, boolean voz) {
	}

	record Titulo(double de, double ate, String texto, String sub) {
	}

	record Momento(double quando, Runnable fazer) {
	}

	private static int numero = -7_000_000;

	final ClientLevel level;
	/** Onde estão os pés do jogador. */
	final Vec3 eu;
	final List<Vec3> pontos;
	final int entidade;
	final String a, b;

	final List<Tomada> tomadas = new ArrayList<>();
	final List<Fala> falas = new ArrayList<>();
	final List<Titulo> titulos = new ArrayList<>();
	final List<Momento> agenda = new ArrayList<>();
	final List<AtorEntity> atores = new ArrayList<>();
	int corInicio = PRETO, corFim = PRETO;
	/** O corpo do próprio jogador sai de cena: um ator com a mesma aparência faz o papel dele. */
	boolean semJogador;
	@Nullable Holder<SoundEvent> musica;
	double duracao;

	Palco(ClientLevel level, List<Vec3> pontos, int entidade, String a, String b) {
		this.level = level;
		this.pontos = pontos;
		this.eu = pontos.getFirst();
		this.entidade = entidade;
		this.a = a;
		this.b = b;
	}

	// ================================================================ Roteiro

	/** A próxima tomada, logo depois da anterior. */
	Tomada tomada(double segundos) {
		Tomada t = new Tomada(duracao, segundos);
		tomadas.add(t);
		duracao += segundos;
		return t;
	}

	void narra(double de, double ate, String texto) {
		falas.add(new Fala(de, ate, texto, false));
	}

	void diz(double de, double ate, String texto) {
		falas.add(new Fala(de, ate, "— " + texto, true));
	}

	void titulo(double de, double ate, String texto, String sub) {
		titulos.add(new Titulo(de, ate, texto, sub));
	}

	void em(double quando, Runnable fazer) {
		agenda.add(new Momento(quando, fazer));
	}

	void som(double quando, Supplier<SoundEvent> som, float volume, float tom) {
		em(quando, () -> Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(som.get(), tom, volume)));
	}

	/** Luzes que sobem em volta de um ponto, de {@code de} a {@code ate}. */
	void luzes(double de, double ate, Vec3 onde, double raio, ParticleOptions que, int porVez) {
		var r = level.getRandom();
		for (double t = de; t < ate; t += 0.15)
			em(t, () -> {
				for (int i = 0; i < porVez; i++) {
					double g = r.nextDouble() * Math.PI * 2, d = raio * Math.sqrt(r.nextDouble());
					Vec3 v = onde.add(Math.cos(g) * d, r.nextDouble() * 1.6, Math.sin(g) * d);
					// Colada na câmera, uma luzinha viraria um borrão na tela inteira.
					if (Minecraft.getInstance().getCameraEntity().getEyePosition().distanceToSqr(v) > 5)
						level.addParticle(que, true, true, v.x, v.y, v.z, 0, 0.02 + r.nextDouble() * 0.03, 0);
				}
			});
	}

	// ================================================================ Atores

	static Identifier pele(String caminho) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/" + caminho + ".png");
	}

	AtorEntity ator(Identifier pele, Vec3 onde, float yaw) {
		AtorEntity e = new AtorEntity(RegistroCutscene.ATOR.get(), level);
		e.setId(--numero); // negativo: nunca coincide com uma entidade do servidor
		e.textura = pele;
		e.setPos(onde);
		e.setYRot(yaw);
		e.setOldPosAndRot();
		atores.add(e);
		level.addEntity(e);
		return e;
	}

	/** Um amigo do plano espiritual: luz própria, começa invisível. */
	AtorEntity espirito(String pele, Vec3 onde, float yaw) {
		AtorEntity e = ator(pele(pele), onde, yaw);
		e.espirito = true;
		e.alfaJa(0);
		return e;
	}

	/** Quem faz o papel do jogador, com a skin dele. */
	AtorEntity voce(Vec3 onde, float yaw) {
		var skin = Minecraft.getInstance().player.getSkin();
		AtorEntity e = ator(skin.body().texturePath(), onde, yaw);
		e.bracosFinos = skin.model() == PlayerModelType.SLIM;
		semJogador = true;
		return e;
	}

	// ================================================================ Terreno

	/** O chão sob (ou logo acima de) um ponto, com altura livre para uma pessoa; null se não há. */
	@Nullable
	Vec3 chao(Vec3 v) {
		for (double sobe : new double[]{1.2, 2.2, 0.4}) {
			var h = level.clip(new ClipContext(v.add(0, sobe, 0), v.add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext.empty()));
			if (h.getType() == HitResult.Type.MISS || h.isInside() || !level.getFluidState(h.getBlockPos()).isEmpty())
				continue;
			Vec3 c = h.getLocation();
			if (level.noCollision(new AABB(c.x - 0.28, c.y + 0.05, c.z - 0.28, c.x + 0.28, c.y + 1.8, c.z + 0.28)))
				return c;
		}
		return null;
	}

	/** Dá para ir em linha reta de um chão ao outro? */
	boolean caminho(Vec3 de, Vec3 para) {
		return Math.abs(de.y - para.y) < 2.2 && Trajeto.ve(level, de.add(0, 1.25, 0), para.add(0, 1.25, 0), true) && Trajeto.ve(level, de.add(0, 1.75, 0), para.add(0, 1.75, 0), true);
	}

	/** Um chão a {@code dist} de {@code o}, o mais perto possível da direção {@code yaw}, ligado a ele em linha reta. */
	Vec3 perto(Vec3 o, float yaw, double dist) {
		for (double d = dist; d > 0.7; d *= 0.75)
			for (int g : new int[]{0, 20, -20, 45, -45, 75, -75, 110, -110, 150, -150, 180}) {
				Vec3 c = chao(Trajeto.em(o, yaw + g, 0, 0, d));
				if (c != null && caminho(o, c))
					return c;
			}
		return o;
	}

	/** A direção com mais espaço livre em volta de {@code o}. */
	float aberto(Vec3 o, double ate) {
		float melhor = 0;
		double maior = -1;
		for (int i = 0; i < 24; i++) {
			float y = i * 15F;
			double q = 0;
			for (int k = -1; k <= 1; k++)
				q += Trajeto.livre(level, o.add(0, 1.6, 0), Vec3.directionFromRotation(0, y + k * 12), ate);
			// Vista boa também atrás, para a câmera ter onde ficar.
			q += 0.4 * Trajeto.livre(level, o.add(0, 1.6, 0), Vec3.directionFromRotation(0, y + 180), Math.min(ate, 8));
			if (q > maior + 0.01) {
				maior = q;
				melhor = y;
			}
		}
		return Mth.wrapDegrees(melhor);
	}

	static float rumo(Vec3 de, Vec3 para) {
		return (float) (Mth.atan2(-(para.x - de.x), para.z - de.z) * Mth.RAD_TO_DEG);
	}

	// ================================================================ Montagem

	/** Confere cada caminho de câmera contra os blocos e guarda o que serve. */
	void conferir() {
		for (Tomada t : tomadas) {
			if (t.alvo == null)
				t.alvo = new Vec3[]{t.segue.position().add(0, t.altura, 0)};
			if (t.veiculo != null)
				continue;
			var r = Trajeto.achar(level, t.camera, t.alvo, t.pivo != null ? t.pivo : t.alvo[0], t.girar);
			t.camera = r.camera();
			t.desvio = r.desvio();
		}
	}

	void desmontar() {
		for (AtorEntity e : atores)
			level.removeEntity(e.getId(), Entity.RemovalReason.DISCARDED);
		atores.clear();
	}
}
