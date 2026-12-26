package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Uma tarefa em andamento. {@code pontos}: onde estão as pessoas ou o que cuidar; {@code feitos}: um bit por ponto resolvido;
 * {@code destino}: para onde levar (0 = não há); {@code prazo}: tempo de jogo até quando há gorjeta (0 = sem pressa).
 */
public record Servico(String tarefa, int etapa, List<Long> gente, List<Long> pontos, int feitos, int erros, long destino, String lugar, String ate, int paga, long prazo, long semente) {
	static final Codec<Servico> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("tarefa").forGetter(Servico::tarefa), Codec.INT.fieldOf("etapa").forGetter(Servico::etapa),
			Codec.LONG.listOf().fieldOf("gente").forGetter(Servico::gente), Codec.LONG.listOf().fieldOf("pontos").forGetter(Servico::pontos), Codec.INT.fieldOf("feitos").forGetter(Servico::feitos),
			Codec.INT.fieldOf("erros").forGetter(Servico::erros), Codec.LONG.fieldOf("destino").forGetter(Servico::destino), Codec.STRING.fieldOf("lugar").forGetter(Servico::lugar), Codec.STRING.fieldOf("ate").forGetter(Servico::ate),
			Codec.INT.fieldOf("paga").forGetter(Servico::paga), Codec.LONG.fieldOf("prazo").forGetter(Servico::prazo), Codec.LONG.fieldOf("semente").forGetter(Servico::semente)).apply(i, Servico::new));
	public static final Servico NENHUM = new Servico("", 0, List.of(), List.of(), 0, 0, 0, "", "", 0, 0, 0);

	public boolean vazio() {
		return tipo() == null;
	}

	public Tarefa tipo() {
		return Tarefa.de(tarefa);
	}

	BlockPos ponto(int i) {
		return BlockPos.of(pontos.get(i));
	}

	Vec3 pe(int i) {
		return Vec3.atBottomCenterOf(ponto(i));
	}

	boolean feito(int i) {
		return (feitos >> i & 1) != 0;
	}

	int faltam() {
		return pontos.size() - Integer.bitCount(feitos);
	}

	/** Primeiro ponto por fazer, ou -1. */
	int proximo() {
		for (int i = 0; i < pontos.size(); i++)
			if (!feito(i))
				return i;
		return -1;
	}

	Servico etapa(int n) {
		return new Servico(tarefa, n, gente, pontos, feitos, erros, destino, lugar, ate, paga, prazo, semente);
	}

	Servico fazer(int i) {
		return new Servico(tarefa, etapa, gente, pontos, feitos | 1 << i, erros, destino, lugar, ate, paga, prazo, semente);
	}

	Servico errar() {
		return new Servico(tarefa, etapa, gente, pontos, feitos, erros + 1, destino, lugar, ate, paga, prazo, semente);
	}

	Servico pontos(List<Long> p) {
		return new Servico(tarefa, etapa, gente, p, 0, erros, destino, lugar, ate, paga, prazo, semente);
	}
}
