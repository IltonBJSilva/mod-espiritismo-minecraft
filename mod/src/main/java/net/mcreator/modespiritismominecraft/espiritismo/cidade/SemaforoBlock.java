package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Semaforos;

/** Semáforo dos carros: olha para quem chega e muda sozinho. */
public class SemaforoBlock extends BlocoOrientado implements Semaforos.Aceso {
	public static final EnumProperty<Semaforos.Luz> LUZ = EnumProperty.create("luz", Semaforos.Luz.class);

	public SemaforoBlock(Properties p) {
		super(p, Block.box(2.6, 0, 2.3, 13.4, 16, 9.5));
		registerDefaultState(defaultBlockState().setValue(LUZ, Semaforos.Luz.DESLIGADO));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(SemaforoBlock::new);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		super.createBlockStateDefinition(b);
		b.add(LUZ);
	}

	@Override
	protected void onPlace(BlockState s, Level l, BlockPos p, BlockState antes, boolean movido) {
		super.onPlace(s, l, p, antes, movido);
		if (!l.isClientSide() && !antes.is(this))
			l.scheduleTick(p, this, 1);
	}

	@Override
	protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
		acertar(l, p, s);
		l.scheduleTick(p, this, Semaforos.ateMudar(Semaforos.momento(l, Semaforos.esquina(l, p.getX() + 0.5, p.getZ() + 0.5, 12))));
	}

	@Override
	public void acertar(ServerLevel l, BlockPos p, BlockState s) {
		Semaforos.Luz n = Semaforos.luz(Semaforos.momento(l, Semaforos.esquina(l, p.getX() + 0.5, p.getZ() + 0.5, 12)), s.getValue(FACING).getAxis() == Direction.Axis.X);
		if (net.mcreator.modespiritismominecraft.espiritismo.imprevistos.Apagoes.semLuz(l, p.getX() + 0.5, p.getZ() + 0.5))
			n = Semaforos.Luz.DESLIGADO;
		if (s.getValue(LUZ) != n)
			l.setBlock(p, s.setValue(LUZ, n), Block.UPDATE_CLIENTS);
	}
}
