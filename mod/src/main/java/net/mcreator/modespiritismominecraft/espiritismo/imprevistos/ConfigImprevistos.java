package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** {@code config/espiritismo_imprevistos.properties}: com que frequência a cidade tem obras na rua e falta de luz (0 desliga). */
public final class ConfigImprevistos {
	private static volatile Properties props;

	private ConfigImprevistos() {
	}

	private static synchronized Properties ler() {
		if (props != null)
			return props;
		Properties p = new Properties();
		p.setProperty("minutos_entre_obras", "40");
		p.setProperty("minutos_entre_apagoes", "80");
		try {
			Path arq = FMLPaths.CONFIGDIR.get().resolve("espiritismo_imprevistos.properties");
			if (Files.exists(arq))
				try (Reader r = Files.newBufferedReader(arq)) {
					p.load(r);
				}
			else {
				Files.createDirectories(arq.getParent());
				try (Writer w = Files.newBufferedWriter(arq)) {
					p.store(w, "Mod Espiritismo - minutos de jogo entre um imprevisto e outro nas cidades grandes (0 desliga). Reinicie o jogo apos editar.");
				}
			}
		} catch (Exception | LinkageError e) {
			LogUtils.getLogger().warn("[Imprevistos] configuração padrão: {}", e.toString());
		}
		return props = p;
	}

	private static int minutos(String k, int padrao) {
		Properties p = props == null ? ler() : props;
		try {
			return Math.clamp(Integer.parseInt(p.getProperty(k).trim()), 0, 1000);
		} catch (NumberFormatException e) {
			return padrao;
		}
	}

	/** Ticks entre uma falta de luz e a próxima (sempre no começo da noite); 0 = a luz nunca falta. */
	public static int apagoes() {
		return minutos("minutos_entre_apagoes", 80) * 1200;
	}

	/** Ticks entre uma obra e a próxima; 0 = sem obras. */
	public static int obras() {
		return minutos("minutos_entre_obras", 40) * 1200;
	}
}
