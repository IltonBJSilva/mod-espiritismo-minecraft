package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.List;

/** Coisas que os moradores carregam e usam. A arte vem de arte_fonte/gente_3d.py. */
public final class RegistroGente {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);

	public static final DeferredItem<Item> BUQUE = item("buque_flores", 16);
	private RegistroGente() {
	}

	private static Item.Properties dica(Item.Properties p, String id) {
		return p.component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)))));
	}

	private static DeferredItem<Item> item(String id, int pilha) {
		return ITENS.registerItem(id, p -> new Item(dica(p, id).stacksTo(pilha)));
	}

	public static void registrar(IEventBus modBus) {
		ITENS.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
