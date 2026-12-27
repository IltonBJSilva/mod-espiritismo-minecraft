package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.jspecify.annotations.Nullable;

/** Uma falta de luz: que quarteirões, há quanto tempo e quem já ajudou. É tudo o que o mundo guarda; as luzes de verdade nunca mudam. */
public final class Apagao {
	public enum Fase {
		/** Acabou de cair a luz. */
		ESCURO,
		/** A equipe está no armário de energia. */
		EQUIPE,
		/** A luz volta em ondas a partir dele. */
		VOLTA
	}

	public static final int CONSERTO = 1, ELEVADOR = 2, REMEDIO = 4, VELAS = 8;
	static final int ESPERA = 900, SERVICO = 4800, ONDA = 170, FIM = 420;

	public static final Codec<Apagao> CODEC = RecordCodecBuilder.create(c -> c.group(Codec.INT.fieldOf("rx").forGetter(o -> o.rx), Codec.INT.fieldOf("rz").forGetter(o -> o.rz), Codec.INT.fieldOf("i").forGetter(o -> o.i),
			Codec.INT.fieldOf("j").forGetter(o -> o.j), Codec.INT.fieldOf("n").forGetter(o -> o.n), Codec.INT.fieldOf("qi").forGetter(o -> o.qi), Codec.INT.fieldOf("qj").forGetter(o -> o.qj), Codec.INT.fieldOf("lado").forGetter(o -> o.lado),
			Codec.INT.fieldOf("fase").forGetter(o -> o.fase.ordinal()), Codec.INT.fieldOf("t").forGetter(o -> o.t), Codec.INT.fieldOf("ajudas").forGetter(o -> o.ajudas), Codec.INT.fieldOf("velas").forGetter(o -> o.velas)).apply(c, Apagao::new));

	/** Cidade, primeiro quarteirão da área e quantos de lado. */
	final int rx, rz, i, j, n;
	/** Quarteirão em que as coisas acontecem e o lado dele (0 norte, 1 leste, 2 sul, 3 oeste) com o armário de energia. */
	final int qi, qj, lado;
	Fase fase;
	int t, ajudas;
	/** Vizinhos (bits) que já receberam vela. */
	int velas;

	// Não se salva
	@Nullable Urbanismo u;
	/** Altura em que se anda. */
	int y;
	@Nullable CompletableFuture<List<BlockPos>> conta;
	/** As luzes, da mais perto à mais longe do armário. */
	@Nullable List<BlockPos> pontos;
	@Nullable Obra rua;
	boolean livre;
	@Nullable Vizinhanca cena;

	Apagao(int rx, int rz, int i, int j, int n, int qi, int qj, int lado, int fase, int t, int ajudas, int velas) {
		this.rx = rx;
		this.rz = rz;
		this.i = i;
		this.j = j;
		this.n = Math.clamp(n, 1, 2);
		this.qi = qi;
		this.qj = qj;
		this.lado = lado & 3;
		this.fase = Fase.values()[Math.clamp(fase, 0, 2)];
		this.t = t;
		this.ajudas = ajudas;
		this.velas = velas;
	}

	void situar(Urbanismo u, int y) {
		this.u = u;
		this.y = y;
		rua = rua(lado);
	}

	/** A rua do lado {@code k} do quarteirão, com ele sempre à direita de quem anda. */
	Obra rua(int k) {
		k &= 3;
		Direction d = new Direction[]{Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH}[k];
		return Obra.nova(u, y, qi + (k == 1 || k == 2 ? 1 : 0), qj + (k >= 2 ? 1 : 0), d, false, 0);
	}

	public boolean ajudou(int q) {
		return (ajudas & q) != 0;
	}

	/** Ponto da rua a {@code k} lados do armário: avanço a partir da esquina e lado (7 = calçada do quarteirão). */
	public Vec3 ponto(int k, double avanco, double b) {
		return rua(lado + k).ponto(avanco, b);
	}

	/** Os vizinhos já estão na calçada? */
	public boolean montada() {
		return cena != null;
	}

	public Fase fase() {
		return fase;
	}

	/** O ponto fica nos quarteirões sem luz ou nas ruas em volta? */
	boolean cobre(double x, double z) {
		double a = x - u.mundoX(0), b = z - u.mundoZ(0), q = Urbanismo.QUADRA, m = Urbanismo.MEIA_RUA;
		return a >= i * q - m && a < (i + n) * q + m && b >= j * q - m && b < (j + n) * q + m;
	}

	public Vec3 meio() {
		return new Vec3(u.mundoX(0) + (qi + 0.5) * Urbanismo.QUADRA, y, u.mundoZ(0) + (qj + 0.5) * Urbanismo.QUADRA);
	}

	/** O armário de energia fica do lado oposto ao do poste em que o caminhão encosta. */
	double poste() {
		for (double a = 26.5; a < 38; a++) {
			Vec3 p = rua.ponto(a, 5.5);
			if (u.poste(u.u((int) Math.floor(p.x)), u.v((int) Math.floor(p.z))))
				return a;
		}
		return 28.5;
	}

	Vec3 armario() {
		return rua.ponto(poste() < 32 ? 36.5 : 27.5, 7);
	}

	/** Até onde a onda de luz já chegou. */
	double onda() {
		return fase == Fase.VOLTA ? t * (n * 95.0 + 25) / ONDA : -1;
	}

	/** Este ponto ainda está sem luz? */
	boolean escuro(BlockPos p) {
		return fase != Fase.VOLTA || armario().distanceTo(p.getCenter()) > onda();
	}

	String dono() {
		return "luz:" + rx + ":" + rz + ":" + i + ":" + j;
	}
}
