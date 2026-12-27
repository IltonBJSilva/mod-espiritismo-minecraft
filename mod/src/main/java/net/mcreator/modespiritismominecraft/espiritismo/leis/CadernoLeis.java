package net.mcreator.modespiritismominecraft.espiritismo.leis;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/** O que o jogador viveu em cada lei moral. Só lembranças: não há pontos aqui. */
public final class CadernoLeis {
	/** O depois ainda não veio; já veio; ficou uma ferida aberta; foi reparado. */
	public static final int ESPERA = 0, VISTO = 1, FERIDA = 2, REPARADO = 3;
	private static final int TETO = 80;

	/**
	 * Uma situação vivida. {@code pessoa} basta para reconhecer quem era; {@code quando} é o dia do reencontro;
	 * {@code vezes} conta os reencontros que já houve.
	 */
	public record Vivida(String situacao, String caminho, long pessoa, int dia, int quando, int estado, int vezes) {
		static final Codec<Vivida> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("situacao").forGetter(Vivida::situacao), Codec.STRING.fieldOf("caminho").forGetter(Vivida::caminho),
				Codec.LONG.fieldOf("pessoa").forGetter(Vivida::pessoa), Codec.INT.optionalFieldOf("dia", 0).forGetter(Vivida::dia), Codec.INT.optionalFieldOf("quando", 0).forGetter(Vivida::quando),
				Codec.INT.optionalFieldOf("estado", VISTO).forGetter(Vivida::estado), Codec.INT.optionalFieldOf("vezes", 0).forGetter(Vivida::vezes)).apply(i, Vivida::new));

		Vivida com(int quando, int estado, int vezes) {
			return new Vivida(situacao, caminho, pessoa, dia, quando, estado, vezes);
		}

		/** Null se a situação saiu do mod numa versão futura. */
		public Situacao qual() {
			return Situacoes.de(situacao);
		}

		public Situacao.Caminho escolha() {
			Situacao s = qual();
			return s == null ? null : s.caminho(caminho);
		}
	}

	public static final Codec<CadernoLeis> CODEC = Vivida.CODEC.listOf().optionalFieldOf("vividas", List.of()).codec().xmap(CadernoLeis::new, c -> List.copyOf(c.vividas));

	public final List<Vivida> vividas;

	public CadernoLeis() {
		this(List.of());
	}

	private CadernoLeis(List<Vivida> v) {
		vividas = new ArrayList<>(v);
	}

	public static CadernoLeis de(ServerPlayer p) {
		return p.getData(RegistroLeis.CADERNO);
	}

	static void guardar(ServerPlayer p) {
		p.setData(RegistroLeis.CADERNO, de(p));
	}

	/** Vida nova: o que se viveu fica no resumo da vida que passou. */
	public static void recomecar(ServerPlayer p) {
		p.setData(RegistroLeis.CADERNO, new CadernoLeis());
	}

	void anotar(Vivida v) {
		vividas.add(v);
		for (int i = 0; vividas.size() > TETO && i < vividas.size();)
			if (vividas.get(i).estado == ESPERA)
				i++;
			else
				vividas.remove(i);
	}

	/** Índice do primeiro reencontro que já venceu, ou -1. */
	int vencida(int hoje) {
		for (int i = 0; i < vividas.size(); i++) {
			Vivida v = vividas.get(i);
			if (v.estado == ESPERA && v.escolha() != null && (hoje >= v.quando || hoje < v.dia)) // relógio voltado: não espera para sempre
				return i;
		}
		return -1;
	}

	/** Dia em que a situação aconteceu pela última vez, ou null. */
	Integer ultima(String situacao) {
		Integer d = null;
		for (Vivida v : vividas)
			if (v.situacao.equals(situacao))
				d = v.dia;
		return d;
	}
}
