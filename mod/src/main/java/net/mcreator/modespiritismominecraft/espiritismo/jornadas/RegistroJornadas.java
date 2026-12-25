package net.mcreator.modespiritismominecraft.espiritismo.jornadas;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.world.item.Item;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.ItensNarrativa;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

/** Item da área "jornadas": o Livro de Missões. */
public final class RegistroJornadas {
	public static final DeferredRegister.Items ITENS = DeferredRegister.createItems(ModEspiritismoMinecraftMod.MODID);
	public static final DeferredItem<Item> LIVRO_MISSOES = ITENS.registerItem("livro_missoes", p -> new ItensNarrativa.ItemDeAcao(p, Guia::abrir), () -> new Item.Properties().stacksTo(1));

	private RegistroJornadas() {
	}

	public static void registrar(IEventBus modBus) {
		ITENS.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				e.accept(LIVRO_MISSOES.get());
		});
	}
}
