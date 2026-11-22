package net.mcreator.modespiritismominecraft.espiritismo.umbral2.client;

import net.neoforged.fml.loading.FMLPaths;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Properties;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.Reader;
import java.io.Writer;

/**
 * Opções de CLIENTE do Umbral 2.0 ({@code config/espiritismo_umbral2_cliente.properties}):
 * <pre>
 * hud_sempre_visivel=false   # true: ícones e números das necessidades sempre visíveis no Umbral
 * ocultar_vale=false         # true: oculta o conteúdo sensível (Vale dos Suicidas); o servidor respeita
 * </pre>
 * Os efeitos sensoriais seguem {@code efeitos_perturbacao} (completo/reduzido/desligado, tecla O).
 */
public final class ConfigUmbral2Cliente {
	private static boolean lido = false;
	private static boolean hudSempre = false;
	private static boolean ocultarVale = false;

	private ConfigUmbral2Cliente() {
	}

	private static Path arquivo() {
		return FMLPaths.CONFIGDIR.get().resolve("espiritismo_umbral2_cliente.properties");
	}

	private static void ler() {
		if (lido)
			return;
		lido = true;
		try {
			Path f = arquivo();
			if (Files.exists(f))
				try (Reader r = Files.newBufferedReader(f)) {
					Properties p = new Properties();
					p.load(r);
					hudSempre = Boolean.parseBoolean(p.getProperty("hud_sempre_visivel", "false").trim());
					ocultarVale = Boolean.parseBoolean(p.getProperty("ocultar_vale", "false").trim());
				}
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Umbral 2.0: configuração de cliente ilegível ({})", e.toString());
		}
	}

	private static void salvar() {
		try {
			Path f = arquivo();
			Files.createDirectories(f.getParent());
			Properties p = new Properties();
			p.setProperty("hud_sempre_visivel", String.valueOf(hudSempre));
			p.setProperty("ocultar_vale", String.valueOf(ocultarVale));
			try (Writer w = Files.newBufferedWriter(f)) {
				p.store(w, "Mod Espiritismo - Umbral 2.0 (cliente)");
			}
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Umbral 2.0: não foi possível salvar a configuração de cliente: {}", e.toString());
		}
	}

	public static boolean hudSempre() {
		ler();
		return hudSempre;
	}

	public static void hudSempre(boolean v) {
		ler();
		hudSempre = v;
		salvar();
	}

	public static boolean ocultarVale() {
		ler();
		return ocultarVale;
	}

	public static void ocultarVale(boolean v) {
		ler();
		ocultarVale = v;
		salvar();
	}
}
