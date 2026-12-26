package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** {@code config/espiritismo_cidades.properties}: liga ou desliga as cidades grandes (só vale para terreno novo). */
public final class ConfigMetropole {
	private static volatile Properties props;

	private ConfigMetropole() {
	}

	private static synchronized Properties ler() {
		if (props != null)
			return props;
		Properties p = new Properties();
		p.setProperty("cidades_grandes", "true");
		p.setProperty("ruas_sem_monstros", "true");
		try {
			Path arq = FMLPaths.CONFIGDIR.get().resolve("espiritismo_cidades.properties");
			if (Files.exists(arq))
				try (Reader r = Files.newBufferedReader(arq)) {
					p.load(r);
				}
			else {
				Files.createDirectories(arq.getParent());
				try (Writer w = Files.newBufferedWriter(arq)) {
					p.store(w, "Mod Espiritismo - cidades grandes e estradas. Reinicie o jogo apos editar.");
				}
			}
		} catch (Exception e) {
			LogUtils.getLogger().warn("[Cidades] configuração padrão: {}", e.toString());
		}
		return props = p;
	}

	private static boolean bool(String k) {
		Properties p = props;
		return Boolean.parseBoolean((p == null ? ler() : p).getProperty(k).trim());
	}

	public static boolean ligado() {
		return bool("cidades_grandes");
	}

	public static boolean semMonstros() {
		return bool("ruas_sem_monstros");
	}
}
