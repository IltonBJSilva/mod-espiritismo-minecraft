package net.mcreator.modespiritismominecraft.espiritismo.inicio.client;

import net.neoforged.fml.loading.FMLPaths;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Escolha entre o menu do mod e o menu comum do jogo ({@code config/espiritismo_inicio.properties}). */
final class ConfigInicio {
	private static Boolean menu;

	private ConfigInicio() {
	}

	private static Path arquivo() {
		return FMLPaths.CONFIGDIR.get().resolve("espiritismo_inicio.properties");
	}

	static boolean menu() {
		if (menu == null) {
			menu = true;
			if (Files.exists(arquivo()))
				try (Reader r = Files.newBufferedReader(arquivo())) {
					Properties p = new Properties();
					p.load(r);
					menu = !"classico".equals(p.getProperty("menu", "").trim());
				} catch (Exception e) {
					ModEspiritismoMinecraftMod.LOGGER.warn("Menu inicial: configuração ilegível ({}); usando o menu do mod", e.toString());
				}
		}
		return menu;
	}

	static void definir(boolean doMod) {
		menu = doMod;
		try {
			Files.createDirectories(arquivo().getParent());
			Properties p = new Properties();
			p.setProperty("menu", doMod ? "mod" : "classico");
			try (Writer w = Files.newBufferedWriter(arquivo())) {
				p.store(w, "Menu inicial do Mod Espiritismo: mod ou classico");
			}
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Menu inicial: não foi possível gravar a configuração: {}", e.toString());
		}
	}
}
