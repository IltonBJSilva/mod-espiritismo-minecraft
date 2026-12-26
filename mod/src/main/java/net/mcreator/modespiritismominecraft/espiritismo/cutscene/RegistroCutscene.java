package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Supplier;

public final class RegistroCutscene {
	private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, ModEspiritismoMinecraftMod.MODID);

	/** Só existe no cliente de quem assiste. */
	public static final Supplier<EntityType<AtorEntity>> ATOR = ENTIDADES.register("ator_de_cena", () -> EntityType.Builder.<AtorEntity>of(AtorEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F)
			.noSummon().noSave().fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "ator_de_cena"))));

	private RegistroCutscene() {
	}

	public static void registrar(IEventBus modBus) {
		ENTIDADES.register(modBus);
	}
}
