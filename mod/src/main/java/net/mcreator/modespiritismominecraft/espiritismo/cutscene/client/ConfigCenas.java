package net.mcreator.modespiritismominecraft.espiritismo.cutscene.client;

import net.neoforged.fml.loading.FMLPaths;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Cenas ligadas ou desligadas neste computador ({@code config/espiritismo_cenas.properties}). Desligadas, ainda dá para revê-las na lista. */
public final class ConfigCenas {
	private static Boolean ligadas;

	private ConfigCenas() {
	}

	private static Path arquivo() {
		return FMLPaths.CONFIGDIR.get().resolve("espiritismo_cenas.properties");
	}

	public static boolean ligadas() {
		if (ligadas == null) {
			ligadas = true;
			if (Files.exists(arquivo()))
				try (Reader r = Files.newBufferedReader(arquivo())) {
					Properties p = new Properties();
					p.load(r);
					ligadas = !"desligadas".equals(p.getProperty("cenas", "").trim());
				} catch (Exception e) {
					ModEspiritismoMinecraftMod.LOGGER.warn("Cenas: configuração ilegível ({}); ficam ligadas", e.toString());
				}
		}
		return ligadas;
	}

	public static void definir(boolean sim) {
		ligadas = sim;
		try {
			Files.createDirectories(arquivo().getParent());
			Properties p = new Properties();
			p.setProperty("cenas", sim ? "ligadas" : "desligadas");
			try (Writer w = Files.newBufferedWriter(arquivo())) {
				p.store(w, "Mod Espiritismo - cenas: ligadas | desligadas");
			}
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Cenas: não foi possível salvar a configuração: {}", e.toString());
		}
	}
}
