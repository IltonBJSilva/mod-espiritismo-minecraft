package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Blocos das tecnologias de Nosso Lar. A arte vem de arte_fonte/lar_3d.py. */
public final class RegistroTecnologia {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MOD);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	private static final DeferredRegister<BlockEntityType<?>> ENTIDADES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD);
	private static final Map<Aparelho, DeferredBlock<AparelhoBlock>> TODOS = new EnumMap<>(Aparelho.class);
	static {
		for (Aparelho a : Aparelho.values()) {
			DeferredBlock<AparelhoBlock> b = BLOCOS.registerBlock(a.id, p -> new AparelhoBlock(p.mapColor(MapColor.QUARTZ).strength(2F).sound(SoundType.AMETHYST).noOcclusion().lightLevel(s -> a.luz), a));
			TODOS.put(a, b);
			ITENS.registerSimpleBlockItem(b, () -> new Item.Properties().component(DataComponents.LORE,
					new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + a.id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))))));
		}
	}
	public static final Supplier<BlockEntityType<AparelhoEntity>> ENTIDADE = ENTIDADES.register("aparelho_nosso_lar",
			() -> new BlockEntityType<>(AparelhoEntity::new, TODOS.values().stream().map(b -> (Block) b.get()).collect(Collectors.toSet())));

	private RegistroTecnologia() {
	}

	public static AparelhoBlock bloco(Aparelho a) {
		return TODOS.get(a).get();
	}

	public static void registrar(IEventBus modBus) {
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		ENTIDADES.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
