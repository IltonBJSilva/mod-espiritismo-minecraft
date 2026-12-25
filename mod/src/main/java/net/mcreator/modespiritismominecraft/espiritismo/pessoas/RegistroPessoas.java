package net.mcreator.modespiritismominecraft.espiritismo.pessoas;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.villager.Villager;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Registro dos moradores humanos que substituem os aldeões nas construções do mod. */
public final class RegistroPessoas {
	public static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, ModEspiritismoMinecraftMod.MODID);

	public static final DeferredHolder<EntityType<?>, EntityType<CidadaoEntity>> CIDADAO = ENTIDADES.register("cidadao",
			() -> EntityType.Builder.<CidadaoEntity>of(CidadaoEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(10)
					.build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "cidadao"))));

	private RegistroPessoas() {
	}

	public static void registrar(IEventBus modBus) {
		ENTIDADES.register(modBus);
		modBus.addListener((EntityAttributeCreationEvent e) -> e.put(CIDADAO.get(), Villager.createAttributes().build()));
	}
}
