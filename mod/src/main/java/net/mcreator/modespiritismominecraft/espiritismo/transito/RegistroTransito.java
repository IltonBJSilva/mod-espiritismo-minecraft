package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

/** Registro da área "trânsito": carros do jogador, carros e pedestres da cidade. */
public final class RegistroTransito {
	private static final String MODID = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MODID);

	/** Onde os carros correm: data/mod_espiritismo_minecraft/tags/block/asfalto.json. */
	public static final TagKey<Block> ASFALTO = TagKey.create(Registries.BLOCK, id("asfalto"));

	public static final Supplier<EntityType<CarroEntity>> CARRO = entidade("carro",
			EntityType.Builder.<CarroEntity>of(CarroEntity::new, MobCategory.MISC).sized(1.94F, 1.75F).setTrackingRange(10).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false));
	public static final Supplier<EntityType<CarroTransitoEntity>> CARRO_TRANSITO = entidade("carro_transito",
			EntityType.Builder.<CarroTransitoEntity>of(CarroTransitoEntity::new, MobCategory.MISC).sized(1.94F, 1.75F).fireImmune().setTrackingRange(8).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false));
	public static final Supplier<EntityType<PedestreEntity>> PEDESTRE = entidade("pedestre",
			EntityType.Builder.<PedestreEntity>of(PedestreEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).fireImmune().setTrackingRange(5).setUpdateInterval(2).setShouldReceiveVelocityUpdates(false));

	public static final Map<VarianteCarro, DeferredItem<CarroItem>> CARROS = new EnumMap<>(VarianteCarro.class);

	static {
		for (VarianteCarro v : VarianteCarro.values())
			CARROS.put(v, ITENS.registerItem(v.id(), p -> new CarroItem(v, p), () -> new Item.Properties().stacksTo(1).component(DataComponents.LORE, dica())));
	}

	private RegistroTransito() {
	}

	static Identifier id(String nome) {
		return Identifier.fromNamespaceAndPath(MODID, nome);
	}

	private static ItemLore dica() {
		return new ItemLore(Stream.of(1, 2, 3).<Component>map(i -> Component.translatable("tooltip." + MODID + ".carro." + i).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))).toList());
	}

	private static <T extends Entity> Supplier<EntityType<T>> entidade(String nome, EntityType.Builder<T> b) {
		return ENTIDADES.register(nome, () -> b.build(ResourceKey.create(Registries.ENTITY_TYPE, id(nome))));
	}

	public static void registrar(IEventBus modBus) {
		ENTIDADES.register(modBus);
		ITENS.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				List.copyOf(CARROS.values()).forEach(i -> e.accept(i.get()));
		});
	}
}
