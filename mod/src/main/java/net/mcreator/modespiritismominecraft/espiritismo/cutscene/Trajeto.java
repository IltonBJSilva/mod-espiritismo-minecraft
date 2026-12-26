package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import org.jspecify.annotations.Nullable;

/** Caminho da câmera: curva suave pelos pontos, sem atravessar bloco. Se o caminho pedido não serve, procura outro parecido. */
public final class Trajeto {
	private static final double[] TAMANHOS = {1, 0.8, 0.6, 0.45, 0.32}, SUBIDAS = {0, 1, 2.5};
	private static final float[] GIROS = {0, 25, -25, 50, -50, 180, 90, -90, 130, -130};

	/** {@code desvio}: 0 = o caminho pedido; maior = variações cada vez mais distantes; -1 = câmera parada de emergência. */
	public record Achado(Vec3[] camera, int desvio) {
	}

	private Trajeto() {
	}

	/** Ponto a (direita, cima, frente) de {@code o}, para quem olha na direção {@code yaw}. */
	public static Vec3 em(Vec3 o, float yaw, double direita, double cima, double frente) {
		double s = Math.sin(yaw * Mth.DEG_TO_RAD), c = Math.cos(yaw * Mth.DEG_TO_RAD);
		return new Vec3(o.x - c * direita - s * frente, o.y + cima, o.z - s * direita + c * frente);
	}

	/** Curva de Catmull-Rom que passa por todos os pontos; {@code t} de 0 a 1. */
	public static Vec3 curva(Vec3[] p, double t) {
		if (p.length == 1)
			return p[0];
		double u = Mth.clamp(t, 0, 1) * (p.length - 1);
		int i = Math.min((int) u, p.length - 2);
		u -= i;
		Vec3 b = p[i], c = p[i + 1], a = i > 0 ? p[i - 1] : b.scale(2).subtract(c), d = i + 2 < p.length ? p[i + 2] : c.scale(2).subtract(b);
		return new Vec3(ponto(a.x, b.x, c.x, d.x, u), ponto(a.y, b.y, c.y, d.y, u), ponto(a.z, b.z, c.z, d.z, u));
	}

	private static double ponto(double a, double b, double c, double d, double t) {
		return 0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
	}

	/** Cabe uma câmera aqui, com folga? */
	public static boolean cabe(Level l, Vec3 v) {
		BlockPos b = BlockPos.containing(v);
		if (l.isOutsideBuildHeight(b) && b.getY() < l.getMaxY() || !l.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(b.getX()), SectionPos.blockToSectionCoord(b.getZ())))
			return false;
		BlockState s = l.getBlockState(b);
		return (s.isAir() || s.is(Blocks.LIGHT)) && l.noCollision(new AABB(v.x - 0.28, v.y - 0.28, v.z - 0.28, v.x + 0.28, v.y + 0.28, v.z + 0.28));
	}

	private static double batida(Level l, Vec3 a, Vec3 b, ClipContext.Block que) {
		var h = l.clip(new ClipContext(a, b, que, ClipContext.Fluid.NONE, CollisionContext.empty()));
		return h.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : h.getLocation().distanceTo(a);
	}

	/** Nada entre os dois pontos (a folha e a parede tapam; o vidro, só se {@code vidro}). */
	public static boolean ve(Level l, Vec3 a, Vec3 b, boolean vidro) {
		return batida(l, a, b, vidro ? ClipContext.Block.COLLIDER : ClipContext.Block.VISUAL) == Double.MAX_VALUE;
	}

	/** Distância livre de {@code o} na direção {@code d}, até {@code max}. */
	public static double livre(Level l, Vec3 o, Vec3 d, double max) {
		return Math.min(max, batida(l, o, o.add(d.scale(max)), ClipContext.Block.COLLIDER));
	}

	/** O caminho inteiro está livre e o assunto aparece na maior parte dele? */
	public static boolean serve(Level l, Vec3[] camera, Vec3[] alvo) {
		double tamanho = 0;
		for (int i = 1; i < camera.length; i++)
			tamanho += camera[i].distanceTo(camera[i - 1]);
		int n = (int) Mth.clamp(tamanho * 2.5, 10, 120), tapado = 0, olhou = 0;
		Vec3 antes = null;
		for (int i = 0; i <= n; i++) {
			Vec3 v = curva(camera, i / (double) n);
			if (!cabe(l, v) || antes != null && !ve(l, antes, v, true))
				return false;
			antes = v;
			if (i % 4 == 0) {
				Vec3 a = curva(alvo, i / (double) n);
				olhou++;
				// Longe, só importa o que está perto da câmera: o assunto pode ser a paisagem.
				double ate = Math.min(v.distanceTo(a) - 1, 24);
				if (ate > 0 && batida(l, v, a, ClipContext.Block.VISUAL) < ate)
					tapado++;
			}
		}
		return tapado * 4 <= olhou;
	}

	/** O caminho pedido ou, se ele esbarra em algo, o primeiro parecido que esteja livre: girado, menor ou mais alto em volta de {@code pivo}. */
	public static Achado achar(Level l, Vec3[] camera, Vec3[] alvo, Vec3 pivo, boolean girar) {
		int k = 0;
		for (double e : TAMANHOS)
			for (double s : SUBIDAS)
				for (float g : GIROS) {
					if (g != 0 && !girar)
						continue;
					Vec3[] v = new Vec3[camera.length];
					for (int i = 0; i < v.length; i++) {
						Vec3 d = camera[i].subtract(pivo);
						v[i] = pivo.add(new Vec3(d.x * e, Math.min(d.y, Math.max(1.2, d.y * e)) + s, d.z * e).yRot(-g * Mth.DEG_TO_RAD));
					}
					if (serve(l, v, alvo))
						return new Achado(v, k);
					k++;
				}
		return new Achado(parada(l, alvo), -1);
	}

	/** Emergência: o canto de onde se vê melhor o assunto, com a câmera quase parada. */
	private static Vec3[] parada(Level l, Vec3[] alvo) {
		Vec3 o = alvo[0], melhor = null;
		double maior = 0.8;
		for (int i = 0; i < 48; i++) {
			Vec3 d = Vec3.directionFromRotation(-8 - i / 16 * 22, i * 22.5F);
			double q = livre(l, o, d, 5.5) - 0.6;
			if (q > maior && cabe(l, o.add(d.scale(q)))) {
				maior = q;
				melhor = o.add(d.scale(q));
			}
		}
		return melhor == null ? new Vec3[]{o} : new Vec3[]{melhor, melhor.lerp(o, 0.12)};
	}
}
