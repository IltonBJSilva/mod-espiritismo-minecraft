package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

/** O retrato dos produtos numa prateleira: só os nomes, para desenhar. Não é estoque e nada cai daqui. */
public class ExpositorEntity extends BlockEntity {
	private String nomes = "";
	private List<ItemStack> itens = List.of();

	public ExpositorEntity(BlockPos pos, BlockState estado) {
		super(RegistroLoja.EXPOSITOR.get(), pos, estado);
	}

	public int cabem() {
		return getBlockState().getBlock() instanceof ExpositorBlock b ? b.forma.lugares.length : 0;
	}

	public List<ItemStack> itens() {
		return itens;
	}

	void mostrar(List<Identifier> quais) {
		StringBuilder b = new StringBuilder();
		quais.forEach(i -> b.append(b.isEmpty() ? "" : " ").append(i));
		if (b.toString().equals(nomes))
			return;
		por(b.toString());
		setChanged();
		level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
	}

	private void por(String s) {
		nomes = s;
		List<ItemStack> l = new ArrayList<>();
		for (String i : s.isEmpty() ? new String[0] : s.split(" ")) {
			Identifier id = Identifier.tryParse(i);
			if (id != null && l.size() < 8)
				l.add(new ItemStack(BuiltInRegistries.ITEM.getValue(id)));
		}
		itens = List.copyOf(l);
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putString("mostra", nomes);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		por(in.getStringOr("mostra", ""));
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider r) {
		return saveCustomOnly(r);
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
