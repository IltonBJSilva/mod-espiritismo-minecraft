package net.mcreator.modespiritismominecraft.espiritismo.leis;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Configuração de servidor em {@code config/espiritismo_leis.properties} (criado na primeira leitura). */
public final class ConfigLeis {
	private static final String ARQUIVO = "espiritismo_leis.properties";
	private static volatile Properties props;

	private ConfigLeis() {
	}

	private static synchronized String ler(String k, String padrao) {
		if (props == null) {
			Properties p = new Properties();
			p.setProperty("situacoes", "1");
			p.setProperty("minutos_entre", "12");
			p.setProperty("reencontros_de_vidas", "1");
			try {
				Path arq = FMLPaths.CONFIGDIR.get().resolve(ARQUIVO);
				if (Files.exists(arq))
					try (Reader r = Files.newBufferedReader(arq)) {
						p.load(r);
					}
				else {
					Files.createDirectories(arq.getParent());
					try (Writer w = Files.newBufferedWriter(arq)) {
						p.store(w, "Mod Espiritismo - leis morais e vidas passadas (0 desliga; minutos_entre vai de 2 a 240). Reinicie o servidor apos editar.");
					}
				}
			} catch (Exception | LinkageError e) {
				LogUtils.getLogger().warn("[Leis] Não foi possível ler {}: {} (usando valores padrão)", ARQUIVO, e.toString());
			}
			props = p;
		}
		return props.getProperty(k, padrao).trim();
	}

	/** As situações do dia a dia aparecem sozinhas. */
	public static boolean situacoes() {
		return !"0".equals(ler("situacoes", "1"));
	}

	/** Pessoas de vidas passadas voltam na vida nova. */
	public static boolean reencontros() {
		return !"0".equals(ler("reencontros_de_vidas", "1"));
	}

	/** Tempo médio entre uma cena e outra, em ticks. */
	public static int entre() {
		int m = 12;
		try {
			m = Integer.parseInt(ler("minutos_entre", "12"));
		} catch (NumberFormatException e) {
			// valor escrito errado: fica o padrão
		}
		return Math.clamp(m, 2, 240) * 1200;
	}
}
