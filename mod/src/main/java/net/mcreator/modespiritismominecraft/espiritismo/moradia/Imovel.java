package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Uma casa, apartamento, loja ou sala que se pode ter. É calculado da planta da cidade, sem olhar o mundo: vale também para as cidades
 * que já estavam construídas.
 *
 * @param chave    posição da porta principal ({@code BlockPos.asLong}); identifica o imóvel para sempre
 * @param dentro   as partes de dentro (casa: o lote todo)
 * @param portas   metade de baixo de cada porta
 * @param placa    onde fica a placa "à venda" do prédio
 * @param calcada  em frente, na calçada
 * @param chegada  logo depois da porta, dentro
 * @param letreiro onde fica a placa com o nome da loja (null em moradias)
 */
public record Imovel(long chave, Tipo tipo, String cidade, String endereco, int andar, int preco, List<BoundingBox> dentro, List<BlockPos> portas, BlockPos placa, BlockPos calcada, BlockPos chegada,
		Direction frente, @Nullable BlockPos letreiro) {
	public Imovel(long chave, Tipo tipo, String cidade, String endereco, int andar, int preco, List<BoundingBox> dentro, List<BlockPos> portas, BlockPos placa, BlockPos calcada, BlockPos chegada, Direction frente) {
		this(chave, tipo, cidade, endereco, andar, preco, dentro, portas, placa, calcada, chegada, frente, null);
	}

	public enum Tipo {
		CASA("Casa"), APARTAMENTO("Apartamento"), SALA("Sala comercial"), LOJA("Loja");

		public final String nome;

		Tipo(String nome) {
			this.nome = nome;
		}
	}

	/** Aluguel de sete dias. */
	public int aluguel() {
		return Math.max(10, Math.round(preco * 0.06F / 5) * 5);
	}

	public boolean moradia() {
		return tipo == Tipo.CASA || tipo == Tipo.APARTAMENTO;
	}

	/** Ponto em que se pode abrir um negócio. */
	public boolean comercial() {
		return !moradia();
	}

	public boolean contem(BlockPos p) {
		for (BoundingBox b : dentro)
			if (b.isInside(p))
				return true;
		return false;
	}

	/** A porta (qualquer metade) é deste imóvel? */
	public boolean porta(BlockPos p) {
		return portas.contains(p) || portas.contains(p.below());
	}

	public BlockPos entrada() {
		return portas.get(0);
	}

	/** Quantos blocos de chão livre, para a ficha. */
	public int area() {
		int n = 0;
		for (BoundingBox b : dentro)
			n += b.getXSpan() * b.getZSpan();
		return n;
	}

	public String titulo() {
		return tipo.nome + " · " + endereco;
	}
}
