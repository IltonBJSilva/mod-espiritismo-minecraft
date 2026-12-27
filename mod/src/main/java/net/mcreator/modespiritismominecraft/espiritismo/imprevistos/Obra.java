package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import org.jspecify.annotations.Nullable;

/**
 * Uma obra num quarteirão de rua. O que se salva é só isto: onde, por quê, em que etapa e quem já ajudou. Os lugares usam
 * {@code avanco} (blocos a partir do cruzamento, no sentido da faixa em obra) e {@code lado} (à direita do eixo da rua).
 */
public final class Obra {
	public enum Etapa {
		SINALIZACAO("Sinalização do desvio"), QUEBRA("Abertura do asfalto"), VALA("Escavação"), CANO("Tubulação nova"), BRITA("Aterro com brita"), ASFALTO("Asfalto novo"), CURA("Últimos retoques");

		public final String nome;

		Etapa(String nome) {
			this.nome = nome;
		}
	}

	public enum Motivo {
		AGUA("um cano de água antigo", "a água voltou com força"), DRENAGEM("a drenagem da chuva", "a rua não alaga mais"), FIBRA("os cabos de internet", "a internet chegou às casas");

		public final String nome, resultado;

		Motivo(String nome, String resultado) {
			this.nome = nome;
			this.resultado = resultado;
		}
	}

	public static final int DESVIO = 1, AGUA = 2, FERRAMENTAS = 4, IDOSO = 8;
	/** Ticks de trabalho (só de dia) de cada etapa. */
	public static final int DURACAO = 2600;
	static final int COLUNAS = 7;
	static final double CAVA = 30.5;

	public static final Codec<Obra> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("rx").forGetter(o -> o.rx), Codec.INT.fieldOf("rz").forGetter(o -> o.rz), Codec.INT.fieldOf("i").forGetter(o -> o.i),
			Codec.INT.fieldOf("j").forGetter(o -> o.j), Codec.INT.fieldOf("d").forGetter(o -> o.d.get2DDataValue()), Codec.BOOL.fieldOf("fechada").forGetter(o -> o.fechada),
			Codec.INT.fieldOf("motivo").forGetter(o -> o.motivo.ordinal()), Codec.INT.fieldOf("etapa").forGetter(o -> o.etapa), Codec.INT.fieldOf("progresso").forGetter(o -> o.progresso), Codec.INT.fieldOf("ajudas").forGetter(o -> o.ajudas))
			.apply(i, Obra::new));

	final int rx, rz, i, j;
	final Direction d;
	public final boolean fechada;
	public final Motivo motivo;
	int etapa, progresso, ajudas;

	// Não se salva
	@Nullable Urbanismo u;
	/** Altura em que se anda. */
	int y;
	/** Os carros já saíram do trecho e o canteiro pode aparecer. */
	boolean livre;
	int espera;
	@Nullable Canteiro canteiro;

	Obra(int rx, int rz, int i, int j, int d, boolean fechada, int motivo, int etapa, int progresso, int ajudas) {
		this.rx = rx;
		this.rz = rz;
		this.i = i;
		this.j = j;
		this.d = Direction.from2DDataValue(d);
		this.fechada = fechada;
		this.motivo = Motivo.values()[Math.floorMod(motivo, Motivo.values().length)];
		this.etapa = Math.clamp(etapa, 0, Etapa.values().length - 1);
		this.progresso = progresso;
		this.ajudas = ajudas;
	}

	/** Uma obra nova. */
	public static Obra nova(Urbanismo u, int y, int i, int j, Direction d, boolean fechada, int motivo) {
		Obra o = new Obra(u.cidade.rx(), u.cidade.rz(), i, j, d.get2DDataValue(), fechada, motivo, 0, 0, 0);
		o.situar(u, y);
		return o;
	}

	void situar(Urbanismo u, int y) {
		this.u = u;
		this.y = y;
	}

	public Etapa etapa() {
		return Etapa.values()[etapa];
	}

	public boolean ajudou(int qual) {
		return (ajudas & qual) != 0;
	}

	/** O canteiro está à vista de alguém? */
	public boolean montada() {
		return canteiro != null;
	}

	public String rua() {
		return u.nomeDaRua(d.getAxis() == Direction.Axis.Z, d.getAxis() == Direction.Axis.Z ? i : j);
	}

	String dono() {
		return "obra:" + rx + ":" + rz + ":" + i + ":" + j + ":" + d.get2DDataValue();
	}

	/** Ponto da rua na altura dos pés. */
	public Vec3 ponto(double avanco, double lado) {
		return new Vec3(u.mundoX(0) + i * Urbanismo.QUADRA + d.getStepX() * avanco - d.getStepZ() * lado, y, u.mundoZ(0) + j * Urbanismo.QUADRA + d.getStepZ() * avanco + d.getStepX() * lado);
	}

	public Vec3 meio() {
		return ponto(32, 0);
	}

	/** Bloco do chão da vala: coluna 0 a 6 no sentido da rua, fileira 0 a 2 do eixo para a calçada. */
	BlockPos cava(int coluna, int fileira) {
		return BlockPos.containing(ponto(CAVA + coluna, 1.5 + fileira)).below();
	}

	/** Em que ponto o serviço está nesta coluna, ou null se o asfalto ainda está inteiro. */
	ObraChaoBlock.@Nullable Etapa chao(int coluna) {
		if (coluna < 0 || coluna >= COLUNAS)
			return null;
		boolean feito = coluna <= (long) progresso * COLUNAS / DURACAO;
		return switch (etapa()) {
			case SINALIZACAO -> null;
			case QUEBRA -> feito ? ObraChaoBlock.Etapa.QUEBRADO : null;
			case VALA -> feito ? ObraChaoBlock.Etapa.VALA : ObraChaoBlock.Etapa.QUEBRADO;
			case CANO -> feito ? ObraChaoBlock.Etapa.CANO : ObraChaoBlock.Etapa.VALA;
			case BRITA -> feito ? ObraChaoBlock.Etapa.BRITA : ObraChaoBlock.Etapa.CANO;
			case ASFALTO -> feito ? ObraChaoBlock.Etapa.NOVO : ObraChaoBlock.Etapa.BRITA;
			case CURA -> ObraChaoBlock.Etapa.NOVO;
		};
	}

	/** O que se vê no chão da cava, ou null se é o asfalto de sempre. */
	@Nullable
	BlockState visto(int coluna, int fileira) {
		ObraChaoBlock.Etapa e = chao(coluna);
		if (e == null)
			return null;
		BlockState s = RegistroImprevistos.CHAO.get().defaultBlockState().setValue(ObraChaoBlock.ETAPA, e == ObraChaoBlock.Etapa.CANO && fileira != 1 ? ObraChaoBlock.Etapa.VALA : e).setValue(ObraChaoBlock.EIXO, d.getAxis())
				.setValue(ObraChaoBlock.MOTIVO, motivo.ordinal());
		if (!e.aberta())
			return s;
		Direction direita = d.getClockWise();
		s = s.setValue(ObraChaoBlock.PAREDES.get(direita), fileira == 2).setValue(ObraChaoBlock.PAREDES.get(direita.getOpposite()), fileira == 0);
		ObraChaoBlock.Etapa antes = chao(coluna - 1), depois = chao(coluna + 1);
		return s.setValue(ObraChaoBlock.PAREDES.get(d.getOpposite()), antes == null || !antes.aberta()).setValue(ObraChaoBlock.PAREDES.get(d), depois == null || !depois.aberta());
	}
}
