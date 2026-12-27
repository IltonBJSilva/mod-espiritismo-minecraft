package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Semaforos;

/** Sinal de pedestre com botão. Olha para quem vem da outra calçada; a rua atravessada fica à frente dele. */
public class SinalPedestreBlock extends BlocoOrientado implements Semaforos.Aceso {
	public static final EnumProperty<Semaforos.Sinal> SINAL = EnumProperty.create("sinal", Semaforos.Sinal.class);

	public SinalPedestreBlock(Properties p) {
		super(p, Block.box(4.3, 0, 2.5, 11.7, 16, 9.8));
		registerDefaultState(defaultBlockState().setValue(SINAL, Semaforos.Sinal.PARE));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(SinalPedestreBlock::new);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		super.createBlockStateDefinition(b);
		b.add(SINAL);
	}

	/** A rua atravessada corre de lado para quem olha o sinal. */
	private static boolean ruaX(BlockState s) {
		return s.getValue(FACING).getAxis() == Direction.Axis.Z;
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
		Semaforos.Sinal n = Semaforos.pedestre(Semaforos.momento(l, Semaforos.esquina(l, p.getX() + 0.5, p.getZ() + 0.5, 12)), ruaX(s));
		if (net.mcreator.modespiritismominecraft.espiritismo.imprevistos.Apagoes.semLuz(l, p.getX() + 0.5, p.getZ() + 0.5))
			n = Semaforos.Sinal.APAGADO;
		if (s.getValue(SINAL) != n)
			l.setBlock(p, s.setValue(SINAL, n), Block.UPDATE_CLIENTS);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos p, Player player, BlockHitResult hit) {
		if (!(level instanceof ServerLevel l))
			return InteractionResult.SUCCESS;
		l.playSound(null, p, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5F, 1.2F);
		Semaforos.Esquina e = Semaforos.esquina(l, p.getX() + 0.5, p.getZ() + 0.5, 12);
		player.sendOverlayMessage(Component.literal(s.getValue(SINAL) == Semaforos.Sinal.APAGADO ? "Sem energia. Olhe para os dois lados: os carros param e dão a vez." : s.getValue(SINAL) == Semaforos.Sinal.SIGA ? "Pode atravessar."
				: e == null ? "Espere o bonequinho verde." : Semaforos.pedirTravessia(l, e, ruaX(s)) ? "Pedido feito: os carros já vão parar." : "Já está quase. Espere o bonequinho verde."));
		return InteractionResult.SUCCESS_SERVER;
	}
}
