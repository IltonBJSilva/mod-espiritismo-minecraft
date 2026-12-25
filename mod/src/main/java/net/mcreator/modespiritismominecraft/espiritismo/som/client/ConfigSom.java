package net.mcreator.modespiritismominecraft.espiritismo.som.client;

import net.neoforged.fml.loading.FMLPaths;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Preferências de som do cliente ({@code config/espiritismo_som.properties}). O volume continua nas categorias do
 * jogo (Música, Ambiente, Jogadores, Neutras); aqui só se desliga o que é do mod.
 */
public final class ConfigSom {
	private static Boolean musica, ambiente;

	private ConfigSom() {
	}

	private static Path arquivo() {
		return FMLPaths.CONFIGDIR.get().resolve("espiritismo_som.properties");
	}

	private static void ler() {
		musica = ambiente = true;
		try {
			if (Files.exists(arquivo()))
				try (Reader r = Files.newBufferedReader(arquivo())) {
					Properties p = new Properties();
					p.load(r);
					musica = !"desligada".equals(p.getProperty("musica", "").trim());
					ambiente = !"desligado".equals(p.getProperty("ambiente", "").trim());
				}
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Som: não foi possível ler a configuração ({}); usando tudo ligado", e.toString());
		}
	}

	public static boolean musica() {
		if (musica == null)
			ler();
		return musica;
	}

	public static boolean ambiente() {
		if (ambiente == null)
			ler();
		return ambiente;
	}

	public static void definir(boolean novaMusica, boolean novoAmbiente) {
		musica = novaMusica;
		ambiente = novoAmbiente;
		try {
			Files.createDirectories(arquivo().getParent());
			Properties p = new Properties();
			p.setProperty("musica", novaMusica ? "ligada" : "desligada");
			p.setProperty("ambiente", novoAmbiente ? "ligado" : "desligado");
			try (Writer w = Files.newBufferedWriter(arquivo())) {
				p.store(w, "Mod Espiritismo - musica: ligada | desligada; ambiente: ligado | desligado");
			}
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Som: não foi possível salvar a configuração: {}", e.toString());
		}
	}
}
