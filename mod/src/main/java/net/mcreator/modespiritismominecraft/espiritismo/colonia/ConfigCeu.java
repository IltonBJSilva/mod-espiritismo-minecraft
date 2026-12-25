package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModList;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Opções de cliente do céu de Nosso Lar (config/mod_espiritismo_minecraft-client.toml). */
public final class ConfigCeu {
	private static final ModConfigSpec SPEC;
	public static final ModConfigSpec.BooleanValue TERRA, FEIXE;
	static {
		ModConfigSpec.Builder b = new ModConfigSpec.Builder();
		b.comment("Céu de Nosso Lar. Também muda no jogo com /ceu_nosso_lar terra e /ceu_nosso_lar feixe.").push("ceuNossoLar");
		TERRA = b.comment("Mostrar a Terra (quadrada) no horizonte ao sul.").define("terra", true);
		FEIXE = b.comment("Mostrar de longe o feixe de luz da Governadoria.").define("feixe", true);
		b.pop();
		SPEC = b.build();
	}

	private ConfigCeu() {
	}

	static void registrar() {
		ModList.get().getModContainerById(ModEspiritismoMinecraftMod.MODID).ifPresent(c -> c.registerConfig(ModConfig.Type.CLIENT, SPEC));
	}

	public static boolean terra() {
		return !SPEC.isLoaded() || TERRA.get();
	}

	public static boolean feixe() {
		return !SPEC.isLoaded() || FEIXE.get();
	}
}
