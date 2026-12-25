package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/** Onde a gente fica: posições das zonas, das estações e das casas do traçado ATUAL (nada de coordenada fixa) e os bancos. */
public final class Locais {
	private Locais() {
	}

	/** @param chave zona, estação ou "casa:&lt;n&gt;"; @param cota quantas pessoas cabem bem ali */
	public record Local(String chave, BlockPos pos, int cota) {
	}

	private static List<Local> locais = List.of();
	private static long validade = Long.MIN_VALUE;
	private static BlockPos centroDaLista;

	// ---------------------------------------------------------------- Cenário de teste

	/** Nos GameTests não há a dimensão Nosso Lar: o traçado é imitado num pedaço do mundo de teste. */
	private static ServerLevel nivelDeTeste;
	private static BlockPos centroDeTeste;
	private static Map<String, BlockPos> pontosDeTeste = Map.of();
	private static long relogioDeTeste;

	/** Só para testes. {@code centro} null encerra o cenário. */
	public static void cenario(@Nullable ServerLevel l, @Nullable BlockPos centro, long relogio) {
		nivelDeTeste = centro == null ? null : l;
		centroDeTeste = centro;
		relogioDeTeste = relogio;
		pontosDeTeste = centro == null ? Map.of() : LayoutColonia.pontosRelativos();
		limpar();
		Povoamento.esquecerPresentes();
	}

	static boolean cenario(ServerLevel l) {
		return nivelDeTeste == l;
	}

	/** Estamos na colônia (ou na imitação dela nos testes)? */
	static boolean colonia(ServerLevel l) {
		return l.dimension() == Planos.NOSSO_LAR || cenario(l);
	}

	@Nullable
	static BlockPos ponto(ServerLevel l, String nome) {
		if (!cenario(l))
			return ColoniaApi.local(l, nome);
		BlockPos p = pontosDeTeste.get(nome);
		return p == null ? null : centroDeTeste.offset(p);
	}

	/** Relógio do dia (0 = 6h). Nosso Lar tem horário fixo no céu: vale o do Overworld. */
	static long relogio(ServerLevel l) {
		return cenario(l) ? relogioDeTeste : l.getOverworldClockTime();
	}

	/** A cidade construída é a do traçado atual? Sem isso não há casas nem ruas confiáveis. */
	public static boolean tracadoAtual(ServerLevel l) {
		return cenario(l) || ColoniaApi.versaoDoTracado(l) == LayoutColonia.VERSAO && centro(l) != null;
	}

	@Nullable
	public static BlockPos centro(ServerLevel l) {
		return ponto(l, "centro");
	}

	static void limpar() {
		locais = List.of();
		validade = Long.MIN_VALUE;
		BANCOS.clear();
	}

	/** Todos os lugares de estar, refeitos de tempos em tempos (a cidade cresce). */
	public static List<Local> todos(ServerLevel l) {
		if (!colonia(l))
			return List.of();
		BlockPos centro = centro(l);
		if (l.getGameTime() < validade && java.util.Objects.equals(centro, centroDaLista))
			return locais;
		List<Local> r = new ArrayList<>();
		for (Map.Entry<String, Integer> z : Zonas.COTA.entrySet()) {
			BlockPos p = posicao(l, z.getKey(), null);
			if (p != null)
				r.add(new Local(z.getKey(), p, z.getValue()));
		}
		for (String e : Horario.estacoes()) {
			BlockPos p = Zonas.COTA.containsKey(e) ? null : Zonas.real(l, e);
			if (p != null)
				r.add(new Local(e, p, 4));
		}
		if (tracadoAtual(l))
			for (int i = 0; i < Censo.moradias().size(); i++)
				r.add(new Local("casa:" + i, daCasa(centro, Censo.moradias().get(i)), 2));
		locais = List.copyOf(r);
		centroDaLista = centro;
		validade = l.getGameTime() + 1200;
		return locais;
	}

	private static BlockPos daCasa(BlockPos centro, LayoutColonia.Edificio casa) {
		int[] f = casa.frente(2);
		return centro.offset(f[0], 1, f[1]);
	}

	/** Chave do lugar onde a pessoa deve estar ("casa" vira a casa dela). */
	public static String chave(Cidadao c, String zona) {
		if (!Horario.CASA.equals(zona))
			return zona;
		LayoutColonia.Edificio e = c.casa();
		return e == null ? "residencias" : "casa:" + Censo.moradias().indexOf(e);
	}

	/** Ponto (de pé) do lugar para esta pessoa, ou null fora de Nosso Lar. {@code c} pode ser null se não for "casa". */
	@Nullable
	public static BlockPos posicao(ServerLevel l, String zona, @Nullable Cidadao c) {
		if (Horario.CASA.equals(zona)) {
			LayoutColonia.Edificio e = c == null ? null : c.casa();
			if (e != null && tracadoAtual(l))
				return daCasa(centro(l), e);
			zona = "residencias";
		}
		if (zona.equals("auxilio")) { // o ponto "auxilio" é o atril, não um lugar de pé
			BlockPos e = Zonas.real(l, "auxilio_entrada");
			if (e != null)
				return e;
		}
		return Zonas.posicao(l, zona);
	}

	// ================================================================ Bancos

	/** Um assento: bloco do banco e lado para onde a pessoa olha. */
	public record Banco(BlockPos pos, Direction frente) {
	}

	private record Achados(long quando, List<Banco> bancos) {
	}

	private static final Map<BlockPos, Achados> BANCOS = new HashMap<>();

	/** Bancos (escadas soltas, com lugar para as pernas) a até 9 blocos. Guardado por 2 minutos. */
	public static List<Banco> bancos(ServerLevel l, BlockPos base) {
		Achados a = BANCOS.get(base);
		if (a != null && l.getGameTime() - a.quando() < 2400)
			return a.bancos();
		if (BANCOS.size() > 256)
			BANCOS.clear();
		List<Banco> r = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(base.offset(-9, -1, -9), base.offset(9, 1, 9))) {
			if (!l.isLoaded(p))
				continue;
			Direction f = assento(l, p);
			if (f != null)
				r.add(new Banco(p.immutable(), f));
		}
		BANCOS.put(base.immutable(), new Achados(l.getGameTime(), r));
		return r;
	}

	/** Lado para onde se senta, ou null se o bloco não é um banco (degraus de escadaria não contam). */
	@Nullable
	public static Direction assento(ServerLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		if (!(s.getBlock() instanceof StairBlock) || s.getValue(StairBlock.HALF) != Half.BOTTOM || s.getValue(StairBlock.SHAPE) != StairsShape.STRAIGHT)
			return null;
		Direction frente = s.getValue(StairBlock.FACING).getOpposite();
		if (!vazio(l, p.above()) || !vazio(l, p.above(2)) || !Zonas.cabe(l, p.relative(frente)))
			return null;
		// Degrau: há outra escada um bloco acima (atrás) ou um abaixo (à frente), ou o piso continua no alto.
		BlockPos atras = p.relative(frente.getOpposite());
		if (escada(l, atras.above()) || escada(l, p.relative(frente).below()) || Zonas.cabe(l, atras.above()) && !escada(l, atras))
			return null;
		return frente;
	}

	private static boolean escada(ServerLevel l, BlockPos p) {
		return l.getBlockState(p).getBlock() instanceof StairBlock;
	}

	private static boolean vazio(ServerLevel l, BlockPos p) {
		return l.getBlockState(p).getCollisionShape(l, p).isEmpty() && l.getFluidState(p).isEmpty();
	}
}
