package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;

/** O que está guardado na geladeira, no guarda-roupa, no criado-mudo ou na estante: 27 espaços. Enquanto alguém olha, o móvel fica aberto. */
public class GuardaEntity extends RandomizableContainerBlockEntity {
	private NonNullList<ItemStack> itens = NonNullList.withSize(27, ItemStack.EMPTY);
	private final ContainerOpenersCounter olhando = new ContainerOpenersCounter() {
		@Override
		protected void onOpen(Level l, BlockPos p, BlockState s) {
			mudar(s, true);
		}

		@Override
		protected void onClose(Level l, BlockPos p, BlockState s) {
			mudar(s, false);
		}

		@Override
		protected void openerCountChanged(Level l, BlockPos p, BlockState s, int antes, int agora) {
		}

		@Override
		public boolean isOwnContainer(Player p) {
			return p.containerMenu instanceof ChestMenu m && m.getContainer() == GuardaEntity.this;
		}
	};

	public GuardaEntity(BlockPos pos, BlockState estado) {
		super(RegistroMoradia.GUARDA.get(), pos, estado);
	}

	private void mudar(BlockState s, boolean aberto) {
		if (!s.hasProperty(Moveis.ABERTO))
			return;
		level.setBlock(worldPosition, s.setValue(Moveis.ABERTO, aberto), 3);
		boolean frio = s.is(RegistroMoradia.GELADEIRA);
		level.playSound(null, worldPosition, frio ? aberto ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE : aberto ? SoundEvents.BARREL_OPEN : SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, frio ? 0.25F : 0.45F,
				frio ? 0.7F : 1);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		if (!trySaveLootTable(out))
			ContainerHelper.saveAllItems(out, itens);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		itens = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		if (!tryLoadLootTable(in))
			ContainerHelper.loadAllItems(in, itens);
	}

	@Override
	public int getContainerSize() {
		return 27;
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return itens;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> novos) {
		itens = novos;
	}

	@Override
	protected Component getDefaultName() {
		return getBlockState().getBlock().getName();
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inv) {
		return ChestMenu.threeRows(id, inv, this);
	}

	@Override
	public void startOpen(ContainerUser u) {
		if (!remove && !u.getLivingEntity().isSpectator())
			olhando.incrementOpeners(u.getLivingEntity(), level, worldPosition, getBlockState(), u.getContainerInteractionRange());
	}

	@Override
	public void stopOpen(ContainerUser u) {
		if (!remove && !u.getLivingEntity().isSpectator())
			olhando.decrementOpeners(u.getLivingEntity(), level, worldPosition, getBlockState());
	}

	@Override
	public List<ContainerUser> getEntitiesWithContainerOpen() {
		return olhando.getEntitiesWithContainerOpen(level, worldPosition);
	}

	void conferir() {
		if (!remove)
			olhando.recheckOpeners(level, worldPosition, getBlockState());
	}

	/** Só para {@link Container}: há algo aqui? */
	boolean vazio() {
		return itens.stream().allMatch(ItemStack::isEmpty);
	}
}
