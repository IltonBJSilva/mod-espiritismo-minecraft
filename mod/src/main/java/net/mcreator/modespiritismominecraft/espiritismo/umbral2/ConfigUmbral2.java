package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.neoforged.fml.loading.FMLPaths;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Properties;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.Reader;
import java.io.Writer;

/**
 * Configuração de SERVIDOR do Umbral 2.0, sem recompilar: arquivo {@code config/espiritismo_umbral2_servidor.properties}
 * <pre>
 * vale_habilitado=true            # false: o Vale dos Suicidas não é construído nem oferecido; a descida não leva a ele
 * multiplicador_necessidades=1.0  # 0 a 2 (0 = necessidades desligadas no servidor)
 * max_efeitos_simultaneos=2       # 0 a 4
 * </pre>
 * Alterável também pelo comando de administrador {@code /espiritismo_vale habilitado true|false}.
 */
public final class ConfigUmbral2 {
	private static Boolean valeHabilitado;
	private static double multiplicador = 1.0;
	private static int maxEfeitos = 2;
	private static boolean lido = false;

	private ConfigUmbral2() {
	}

	private static Path arquivo() {
		return FMLPaths.CONFIGDIR.get().resolve("espiritismo_umbral2_servidor.properties");
	}

	private static synchronized void ler() {
		if (lido)
			return;
		lido = true;
		valeHabilitado = true;
		try {
			Path f = arquivo();
			if (Files.exists(f)) {
				try (Reader r = Files.newBufferedReader(f)) {
					Properties p = new Properties();
					p.load(r);
					valeHabilitado = Boolean.parseBoolean(p.getProperty("vale_habilitado", "true").trim());
					multiplicador = Math.clamp(Double.parseDouble(p.getProperty("multiplicador_necessidades", "1.0").trim()), 0.0, 2.0);
					maxEfeitos = Math.clamp(Integer.parseInt(p.getProperty("max_efeitos_simultaneos", "2").trim()), 0, 4);
				}
			} else
				salvar();
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Umbral 2.0: configuração de servidor ilegível ({}); usando os padrões", e.toString());
		}
	}

	private static void salvar() {
		try {
			Path f = arquivo();
			Files.createDirectories(f.getParent());
			Properties p = new Properties();
			p.setProperty("vale_habilitado", String.valueOf(valeHabilitado));
			p.setProperty("multiplicador_necessidades", String.valueOf(multiplicador));
			p.setProperty("max_efeitos_simultaneos", String.valueOf(maxEfeitos));
			try (Writer w = Files.newBufferedWriter(f)) {
				p.store(w, "Mod Espiritismo - Umbral 2.0 (servidor)");
			}
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Umbral 2.0: não foi possível salvar a configuração: {}", e.toString());
		}
	}

	public static boolean valeHabilitado() {
		ler();
		return valeHabilitado;
	}

	/** Liga/desliga o Vale (comando de administrador e testes). {@code persistir}: grava no arquivo. */
	public static void valeHabilitado(boolean v, boolean persistir) {
		ler();
		valeHabilitado = v;
		if (persistir)
			salvar();
	}

	public static double multiplicadorNecessidades() {
		ler();
		return multiplicador;
	}

	public static int maxEfeitos() {
		ler();
		return maxEfeitos;
	}
}
