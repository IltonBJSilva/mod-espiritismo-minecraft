package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.neoforged.fml.loading.FMLPaths;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

import java.util.Properties;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.Writer;
import java.io.Reader;

/**
 * Configuração de servidor da área "mundo", em {@code config/espiritismo_mundo.properties} (criado com os valores
 * padrão na primeira leitura). Ajusta densidade de NPCs e atividades sem recompilar. A FREQUÊNCIA das estruturas é
 * ajustada por datapack (structure_set), ver docs/MUNDO_NORMAL_E_CIDADES.md.
 */
public final class ConfigMundo {
	private static final Logger LOG = LogUtils.getLogger();
	private static final String ARQUIVO = "espiritismo_mundo.properties";

	private static volatile Properties props;

	private ConfigMundo() {
	}

	private static Properties props() {
		Properties p = props;
		if (p != null)
			return p;
		synchronized (ConfigMundo.class) {
			if (props != null)
				return props;
			p = padrao();
			try {
				Path arq = FMLPaths.CONFIGDIR.get().resolve(ARQUIVO);
				if (Files.exists(arq)) {
					try (Reader r = Files.newBufferedReader(arq)) {
						p.load(r);
					}
				} else {
					Files.createDirectories(arq.getParent());
					try (Writer w = Files.newBufferedWriter(arq)) {
						padrao().store(w, "Mod Espiritismo - mundo normal (cidades e Mansao do Caminho). Reinicie o servidor apos editar.");
					}
				}
			} catch (Exception | LinkageError e) {
				LOG.warn("[Mundo] Não foi possível ler {}: {} (usando valores padrão)", ARQUIVO, e.toString());
			}
			props = p;
			return p;
		}
	}

	private static Properties padrao() {
		Properties p = new Properties();
		p.setProperty("npcs_nas_estruturas", "true");
		p.setProperty("moradores_max_povoado", "6");
		p.setProperty("moradores_max_cidade_pequena", "12");
		p.setProperty("moradores_max_cidade_media", "18");
		p.setProperty("caridade_nas_cidades", "true");
		p.setProperty("boas_vindas_nas_cidades", "true");
		p.setProperty("missoes_mansao", "true");
		p.setProperty("meta_mutirao_semanal", "128");
		return p;
	}

	private static boolean bool(String k) {
		return Boolean.parseBoolean(props().getProperty(k, padrao().getProperty(k)).trim());
	}

	private static int inteiro(String k, int min, int max) {
		try {
			return Math.max(min, Math.min(max, Integer.parseInt(props().getProperty(k, padrao().getProperty(k)).trim())));
		} catch (NumberFormatException e) {
			return Math.max(min, Math.min(max, Integer.parseInt(padrao().getProperty(k))));
		}
	}

	public static boolean npcsNasEstruturas() {
		return bool("npcs_nas_estruturas");
	}

	public static int moradoresMax(EstruturaCidade.Porte porte) {
		return switch (porte) {
			case POVOADO -> inteiro("moradores_max_povoado", 0, 64);
			case CIDADE_PEQUENA -> inteiro("moradores_max_cidade_pequena", 0, 64);
			case CIDADE_MEDIA -> inteiro("moradores_max_cidade_media", 0, 64);
		};
	}

	public static boolean caridadeNasCidades() {
		return bool("caridade_nas_cidades");
	}

	public static boolean boasVindas() {
		return bool("boas_vindas_nas_cidades");
	}

	public static boolean missoesMansao() {
		return bool("missoes_mansao");
	}

	public static int metaMutirao() {
		return inteiro("meta_mutirao_semanal", 8, 100000);
	}
}
