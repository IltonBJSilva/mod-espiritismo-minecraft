package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;

/** Prateleira, vitrine ou banca: só mostra o que há no estoque; não guarda nada. */
public class ExpositorBlock extends BlocoOrientado implements EntityBlock {
	/** Onde ficam os produtos, em dezesseis avos de bloco: x da esquerda de quem olha, altura, distância da frente. {@code k}: tamanho. */
	public enum Forma {
		PRATELEIRA(5.4F, new float[][]{{4.6F, 19, 9.5F}, {11.4F, 19, 9.5F}, {4.6F, 11, 9.5F}, {11.4F, 11, 9.5F}, {4.6F, 3, 9.5F}, {11.4F, 3, 9.5F}}),
		VITRINE(4.4F, new float[][]{{4.4F, 5, 5}, {11.6F, 5, 5}, {4.4F, 10.2F, 11}, {11.6F, 10.2F, 11}}),
		BANCA(5.6F, new float[][]{{4.6F, 6.6F, 4.4F}, {11.4F, 6.6F, 4.4F}, {4.6F, 11.6F, 11.2F}, {11.4F, 11.6F, 11.2F}});

		public final float k;
		public final float[][] lugares;

		Forma(float k, float[][] lugares) {
			this.k = k;
			this.lugares = lugares;
		}
	}

	private final VoxelShape corpo;
	public final Forma forma;

	public ExpositorBlock(BlockBehaviour.Properties p, VoxelShape corpo, Forma forma) {
		super(p, corpo);
		this.corpo = corpo;
		this.forma = forma;
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(p -> new ExpositorBlock(p, corpo, forma));
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new ExpositorEntity(pos, estado);
	}
}
