package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import org.jspecify.annotations.Nullable;

/** A luminária sem energia. Só aparece na tela (ver {@link Falsos}): a de verdade continua acesa no mundo. */
public class LuzApagadaBlock extends Block {
	/** 0 = lâmpada embutida, 1 = refletor do poste, 2 = lanterna, 3 = lanterna pendurada. */
	public static final IntegerProperty TIPO = IntegerProperty.create("tipo", 0, 3);

	public LuzApagadaBlock(Properties p) {
		super(p);
		registerDefaultState(defaultBlockState().setValue(TIPO, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		b.add(TIPO);
	}

	/** Como {@code s} fica sem energia, ou null se não é uma luz da cidade. */
	public static @Nullable BlockState de(BlockState s) {
		int t = s.is(Blocks.OCHRE_FROGLIGHT) ? 0 : s.is(Blocks.SEA_LANTERN) ? 1 : s.is(Blocks.LANTERN) ? s.getValue(LanternBlock.HANGING) ? 3 : 2 : -1;
		return t < 0 ? null : RegistroImprevistos.LUZ_APAGADA.get().defaultBlockState().setValue(TIPO, t);
	}
}
