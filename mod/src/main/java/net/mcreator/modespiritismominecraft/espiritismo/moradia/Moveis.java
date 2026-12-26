package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.itens.AssentoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;

import org.jspecify.annotations.Nullable;

/** Os móveis que fazem alguma coisa. A arte e as traduções vêm de {@code arte_fonte/moradia_3d.py}. */
public final class Moveis {
	public static final BooleanProperty ABERTO = BooleanProperty.create("aberto"), LIGADO = BooleanProperty.create("ligado");
	/** 0 = desligada; 1 a 5 = novela, futebol, jornal, desenho, culinária. */
	public static final IntegerProperty CANAL = IntegerProperty.create("canal", 0, 5);
	public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);
	static final String[] CANAIS = {"", "Novela: “Janela para o Mar”", "Futebol: domingo no campo do bairro", "Jornal da cidade", "Desenho: as voltas do gato Pimpão", "Culinária: panela no fogo"};

	public enum Parte implements StringRepresentable {
		UNICO, ESQUERDA, DIREITA, MEIO;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	private Moveis() {
	}

	/** Geladeira, guarda-roupa, criado-mudo e estante. */
	public static class Guarda extends BlocoOrientado implements EntityBlock {
		private final VoxelShape forma;

		public Guarda(BlockBehaviour.Properties p, VoxelShape forma) {
			super(p, forma);
			this.forma = forma;
			registerDefaultState(defaultBlockState().setValue(ABERTO, false));
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(p -> new Guarda(p, forma));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b.add(ABERTO));
		}

		@Override
		public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
			return new GuardaEntity(pos, s);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
			if (!l.isClientSide() && l.getBlockEntity(pos) instanceof GuardaEntity g)
				p.openMenu(g);
			return InteractionResult.SUCCESS;
		}

		@Override
		protected void affectNeighborsAfterRemoval(BlockState s, ServerLevel l, BlockPos pos, boolean pistao) {
			Containers.updateNeighboursAfterDestroy(s, l, pos);
		}

		@Override
		protected void tick(BlockState s, ServerLevel l, BlockPos pos, RandomSource r) {
			if (l.getBlockEntity(pos) instanceof GuardaEntity g)
				g.conferir();
		}

		@Override
		protected boolean hasAnalogOutputSignal(BlockState s) {
			return true;
		}

		@Override
		protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos pos, Direction d) {
			return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(l.getBlockEntity(pos));
		}
	}

	/** Fogão: o forno rápido de comida do jogo, com a chama azul na boca. */
	public static class Fogao extends SmokerBlock {
		private static final VoxelShape FORMA = Shapes.or(Block.box(0.3, 0, 1.2, 15.7, 15.6, 15.6), Block.box(0.8, 14.8, 14.6, 15.2, 20, 15.4));
		private static final java.util.Map<Direction, VoxelShape> FORMAS = Shapes.rotateHorizontal(FORMA);

		public Fogao(BlockBehaviour.Properties p) {
			super(p);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
			return FORMAS.get(s.getValue(FACING));
		}

		@Override
		public void animateTick(BlockState s, Level l, BlockPos pos, RandomSource r) {
			if (!s.getValue(LIT))
				return;
			if (r.nextInt(3) == 0) // vapor da panela
				l.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.3 + r.nextDouble() * 0.4, pos.getY() + 1.25, pos.getZ() + 0.3 + r.nextDouble() * 0.4, 0, 0.03, 0);
			if (r.nextInt(8) == 0)
				l.playLocalSound(pos, SoundEvents.SMOKER_SMOKE, SoundSource.BLOCKS, 0.5F, 1.3F, false);
		}
	}

	public static class Televisao extends BlocoOrientado {
		private static final VoxelShape FORMA = Shapes.or(Block.box(0, 0, 3.6, 16, 7.8, 15.2), Block.box(0, 7.8, 8.8, 16, 20.6, 10.4));

		public Televisao(BlockBehaviour.Properties p) {
			super(p, FORMA);
			registerDefaultState(defaultBlockState().setValue(CANAL, 0));
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(Televisao::new);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b.add(CANAL));
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
			if (!l.isClientSide()) {
				int c = (s.getValue(CANAL) + 1) % 6;
				l.setBlock(pos, s.setValue(CANAL, c), 3);
				l.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.25F, c == 0 ? 0.8F : 1.4F);
				if (p instanceof ServerPlayer sp)
					sp.sendOverlayMessage(Component.literal(c == 0 ? "Televisão desligada" : CANAIS[c]).withStyle(ChatFormatting.AQUA));
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** Luminária de pé: liga e desliga. Base do chuveiro e do rádio. */
	public static class Ligavel extends BlocoOrientado {
		final VoxelShape forma;

		public Ligavel(BlockBehaviour.Properties p, VoxelShape forma) {
			super(p, forma);
			this.forma = forma;
			registerDefaultState(defaultBlockState().setValue(LIGADO, false));
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(p -> new Ligavel(p, forma));
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b.add(LIGADO));
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
			if (l instanceof ServerLevel sl)
				ligar(s, sl, pos, !s.getValue(LIGADO));
			return InteractionResult.SUCCESS;
		}

		void ligar(BlockState s, ServerLevel l, BlockPos pos, boolean liga) {
			l.setBlock(pos, s.setValue(LIGADO, liga), 3);
			l.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, liga ? 1.2F : 0.9F);
		}
	}

	public static class Chuveiro extends Ligavel {
		private static final VoxelShape FORMA = Shapes.or(Block.box(0, 0, 0, 16, 1, 16), Block.box(0, 1, 15.2, 16, 31, 16)), CLIQUE = Shapes.or(FORMA, Block.box(4, 11, 12, 15, 21, 16));

		public Chuveiro(BlockBehaviour.Properties p) {
			super(p, CLIQUE);
		}

		private static final java.util.Map<Direction, VoxelShape> CORPO = Shapes.rotateHorizontal(FORMA);

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(Chuveiro::new);
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
			return CORPO.get(s.getValue(FACING));
		}

		@Override
		void ligar(BlockState s, ServerLevel l, BlockPos pos, boolean liga) {
			super.ligar(s, l, pos, liga);
			if (liga)
				l.scheduleTick(pos, this, 10);
		}

		@Override
		protected void tick(BlockState s, ServerLevel l, BlockPos pos, RandomSource r) {
			if (!s.getValue(LIGADO))
				return;
			if (l.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 10, false) == null) {
				super.ligar(s, l, pos, false); // ninguém por perto: fecha para não gastar água
				return;
			}
			for (Player p : l.getEntitiesOfClass(Player.class, new AABB(pos).expandTowards(0, 1, 0)))
				banho(p);
			l.scheduleTick(pos, this, 10);
		}

		/** Apaga o fogo e, uma vez por dia, descansa o corpo. */
		static void banho(Player p) {
			p.clearFire();
			if (p instanceof ServerPlayer sp && Moralidade.pronto(sp, "banho", 24000)) {
				sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, false));
				sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 0, true, false));
				sp.sendOverlayMessage(Component.literal("Banho tomado: corpo leve, cabeça fresca").withStyle(ChatFormatting.AQUA));
			}
		}

		@Override
		public void animateTick(BlockState s, Level l, BlockPos pos, RandomSource r) {
			if (!s.getValue(LIGADO))
				return;
			for (int i = 0; i < 6; i++)
				l.addParticle(ParticleTypes.SPLASH, pos.getX() + 0.3 + r.nextDouble() * 0.4, pos.getY() + 0.1, pos.getZ() + 0.3 + r.nextDouble() * 0.4, 0, 0.05, 0);
			if (r.nextInt(3) == 0)
				l.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.2 + r.nextDouble() * 0.6, pos.getY() + 0.9 + r.nextDouble(), pos.getZ() + 0.2 + r.nextDouble() * 0.6, 0, 0.01, 0);
			if (r.nextInt(4) == 0)
				l.playLocalSound(pos, SoundEvents.WEATHER_RAIN, SoundSource.BLOCKS, 0.12F, 1.5F, false);
		}
	}

	/** Rádio: toca melodias antigas, de domínio público, enquanto houver alguém por perto. */
	public static class Radio extends Ligavel {
		public Radio(BlockBehaviour.Properties p) {
			super(p, Block.box(1.6, 0, 4.4, 14.4, 9.8, 12));
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(Radio::new);
		}

		@Override
		void ligar(BlockState s, ServerLevel l, BlockPos pos, boolean liga) {
			super.ligar(s, l, pos, liga);
			if (liga)
				l.scheduleTick(pos, this, 4);
		}

		@Override
		protected void tick(BlockState s, ServerLevel l, BlockPos pos, RandomSource r) {
			if (!s.getValue(LIGADO))
				return;
			boolean gente = l.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 28, false) != null;
			if (gente)
				Melodias.radio(l, pos);
			l.scheduleTick(pos, this, gente ? Melodias.TEMPO : 40);
		}
	}

	public static class Berco extends BlocoOrientado {
		public Berco(BlockBehaviour.Properties p) {
			super(p, Shapes.or(Block.box(0, 0, 2.2, 16, 7.4, 13.8), Block.box(0, 7.4, 2.2, 1, 14, 13.8), Block.box(15, 7.4, 2.2, 16, 14, 13.8), Block.box(1, 7.4, 2.2, 15, 12.6, 3.3), Block.box(1, 7.4, 12.7, 15, 12.6, 13.8)));
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(Berco::new);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
			if (l instanceof ServerLevel sl && Melodias.ninar(sl, pos) && p instanceof ServerPlayer sp)
				sp.sendOverlayMessage(Component.literal("♪ Brilha, brilha, estrelinha… ♪").withStyle(ChatFormatting.LIGHT_PURPLE));
			return InteractionResult.SUCCESS;
		}
	}

	/** Pia: água para baldes e garrafas; de mão vazia, lava as mãos. */
	public static class Pia extends BlocoOrientado {
		public Pia(BlockBehaviour.Properties p) {
			super(p, Shapes.or(Block.box(0, 0, 1.6, 16, 15, 16), Block.box(7, 15, 8.6, 9, 20, 14)));
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(Pia::new);
		}

		@Override
		protected InteractionResult useItemOn(ItemStack i, BlockState s, Level l, BlockPos pos, Player p, InteractionHand m, BlockHitResult hit) {
			ItemStack cheio = i.is(Items.BUCKET) ? new ItemStack(Items.WATER_BUCKET) : i.is(Items.GLASS_BOTTLE) ? PotionContents.createItemStack(Items.POTION, Potions.WATER) : null;
			if (cheio == null)
				return InteractionResult.TRY_WITH_EMPTY_HAND;
			if (!l.isClientSide()) {
				p.setItemInHand(m, ItemUtils.createFilledResult(i, p, cheio));
				l.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.7F, 1.1F);
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
			if (l instanceof ServerLevel sl) {
				Direction f = s.getValue(FACING);
				sl.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5 + f.getStepX() * 0.05, pos.getY() + 1, pos.getZ() + 0.5 + f.getStepZ() * 0.05, 12, 0.1, 0.02, 0.1, 0);
				l.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.2F, 1.6F);
				p.clearFire();
			}
			return InteractionResult.SUCCESS;
		}
	}

	/** Poltrona e sofá: clique e sente, sem texto no chat. */
	public static class Poltrona extends AssentoBlock {
		private final VoxelShape forma;

		public Poltrona(BlockBehaviour.Properties p, VoxelShape forma) {
			super(p, forma, 8.6, null);
			this.forma = forma;
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(p -> new Poltrona(p, forma));
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
			if (l instanceof ServerLevel sl)
				sentar(sl, pos, s, p);
			return InteractionResult.SUCCESS;
		}
	}

	/** Sofá: os vizinhos virados para o mesmo lado se juntam, e só as pontas têm braço. */
	public static class Sofa extends Poltrona {
		public static final VoxelShape FORMA = Shapes.or(Block.box(0, 2, 1.8, 16, 8.6, 15.4), Block.box(0, 8.6, 11.4, 16, 16, 15.4));

		public Sofa(BlockBehaviour.Properties p) {
			super(p, FORMA);
			registerDefaultState(defaultBlockState().setValue(PARTE, Parte.UNICO));
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(Sofa::new);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			super.createBlockStateDefinition(b.add(PARTE));
		}

		private BlockState juntar(BlockState s, LevelReader l, BlockPos pos) {
			Direction f = s.getValue(FACING);
			boolean o = igual(l.getBlockState(pos.relative(f.getCounterClockWise())), f), e = igual(l.getBlockState(pos.relative(f.getClockWise())), f);
			return s.setValue(PARTE, o && e ? Parte.MEIO : e ? Parte.ESQUERDA : o ? Parte.DIREITA : Parte.UNICO);
		}

		private boolean igual(BlockState s, Direction f) {
			return s.is(this) && s.getValue(FACING) == f;
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			return juntar(super.getStateForPlacement(c), c.getLevel(), c.getClickedPos());
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos vp, BlockState v, RandomSource r) {
			return d.getAxis().isHorizontal() ? juntar(s, l, pos) : s;
		}
	}

	/** Mesa: os tampos encostados formam uma mesa só, com pés apenas nos cantos de fora. */
	public static class Mesa extends Block {
		static final java.util.Map<Direction, BooleanProperty> LADOS = net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION;
		private static final VoxelShape FORMA = Shapes.or(Block.box(0, 12.6, 0, 16, 15.2, 16), Block.box(0.8, 0, 0.8, 3, 12.6, 3), Block.box(13, 0, 0.8, 15.2, 12.6, 3), Block.box(0.8, 0, 13, 3, 12.6, 15.2),
				Block.box(13, 0, 13, 15.2, 12.6, 15.2)), TAMPO = Block.box(0, 12.6, 0, 16, 15.2, 16);

		public Mesa(BlockBehaviour.Properties p) {
			super(p);
			BlockState s = stateDefinition.any();
			for (Direction d : Direction.Plane.HORIZONTAL)
				s = s.setValue(LADOS.get(d), false);
			registerDefaultState(s);
		}

		@Override
		protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
			for (Direction d : Direction.Plane.HORIZONTAL)
				b.add(LADOS.get(d));
		}

		@Override
		public BlockState getStateForPlacement(BlockPlaceContext c) {
			BlockState s = defaultBlockState();
			for (Direction d : Direction.Plane.HORIZONTAL)
				s = s.setValue(LADOS.get(d), c.getLevel().getBlockState(c.getClickedPos().relative(d)).is(this));
			return s;
		}

		@Override
		protected BlockState updateShape(BlockState s, LevelReader l, ScheduledTickAccess t, BlockPos pos, Direction d, BlockPos vp, BlockState v, RandomSource r) {
			return d.getAxis().isHorizontal() ? s.setValue(LADOS.get(d), v.is(this)) : s;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
			for (Direction d : Direction.Plane.HORIZONTAL)
				if (s.getValue(LADOS.get(d)))
					return TAMPO;
			return FORMA;
		}

		@Override
		protected boolean propagatesSkylightDown(BlockState s) {
			return true;
		}
	}

	/** Cama com modelo próprio: dorme-se nela como em qualquer cama. */
	public static class Cama extends BedBlock {
		private static final VoxelShape PE = Shapes.or(Block.box(0, 3, 0, 16, 9.2, 14), Block.box(0, 0, 14, 16, 10.4, 16)), CABECA = Shapes.or(Block.box(0, 3, 2, 16, 9.2, 16), Block.box(0, 0, 0, 16, 18.2, 2.4));
		private static final java.util.Map<Direction, VoxelShape> PES = Shapes.rotateHorizontal(PE), CABECAS = Shapes.rotateHorizontal(CABECA);

		public Cama(BlockBehaviour.Properties p) {
			super(DyeColor.WHITE, p);
		}

		@Override
		public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
			return null;
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
			return (s.getValue(PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD ? CABECAS : PES).get(s.getValue(FACING));
		}
	}

	/** Placa "à venda / aluga": abre a ficha do que há neste endereço. Só o mod a põe e tira. */
	public static class Placa extends BlocoOrientado {
		public Placa(BlockBehaviour.Properties p) {
			super(p, Block.box(0.6, 0, 6.4, 15.4, 21.6, 9.6));
		}

		@Override
		protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
			return simpleCodec(Placa::new);
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
			return Shapes.empty();
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
			if (p instanceof ServerPlayer sp)
				Rede.imobiliaria(sp, pos);
			return InteractionResult.SUCCESS;
		}
	}
}
