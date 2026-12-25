package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

import com.mojang.serialization.MapCodec;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

/**
 * Retrato da Galeria dos Pioneiros. Clicar conta quem foi a pessoa, com fatos e fonte; agachar e clicar troca o retrato.
 * É memória histórica, não objeto de culto: não protege, não cura e não fala.
 */
public class RetratoBlock extends BlocoOrientado {
	/** Fixo em 15 (tamanho de {@link Pioneiros#TODOS}); um teste confere. */
	public static final IntegerProperty PIONEIRO = IntegerProperty.create("pioneiro", 0, 14);

	public RetratoBlock(Properties p) {
		super(p, Block.box(1, 1, 15, 15, 15, 16));
		registerDefaultState(defaultBlockState().setValue(PIONEIRO, 0));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return simpleCodec(RetratoBlock::new);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(PIONEIRO);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level.isClientSide())
			return InteractionResult.SUCCESS;
		if (player.isShiftKeyDown()) {
			if (!player.mayBuild())
				return InteractionResult.PASS;
			BlockState novo = state.cycle(PIONEIRO);
			level.setBlockAndUpdate(pos, novo);
			player.sendOverlayMessage(Component.literal("Retrato: " + Pioneiros.get(novo.getValue(PIONEIRO)).nome()));
		} else if (Moralidade.pronto(player, "galeria", 20))
			contar(player, state.getValue(PIONEIRO));
		return InteractionResult.SUCCESS;
	}

	static void contar(Player p, int i) {
		Pioneiros.Pioneiro x = Pioneiros.get(i);
		p.sendSystemMessage(Component.literal("✦ " + x.nome()).withStyle(ChatFormatting.GOLD).append(Component.literal("  " + x.datas()).withStyle(ChatFormatting.GRAY)));
		p.sendSystemMessage(Component.literal(x.papel() + ". " + String.join(" ", x.fatos())).withStyle(ChatFormatting.WHITE));
		p.sendSystemMessage(Component.literal("Fonte: " + x.fonte() + ". Retrato ilustrativo.").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		if (DadosNarrativa.marcar(p, "galeria:" + x.textura()) && vistos(p) == 1)
			p.sendSystemMessage(Component.literal("Galeria dos Pioneiros: há " + Pioneiros.TODOS.size() + " retratos. Agache e clique para trocar o retrato de um quadro.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
	}

	/** Quantos retratos diferentes o jogador já conheceu. */
	public static int vistos(Player p) {
		int n = 0;
		for (int i = 0; i < Pioneiros.TODOS.size(); i++)
			if (Aparecimento.viuRetrato(p, i))
				n++;
		return n;
	}
}
