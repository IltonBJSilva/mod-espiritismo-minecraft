package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.fml.loading.FMLPaths;

import com.mojang.logging.LogUtils;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Configuração de servidor em {@code config/espiritismo_gente.properties} (criado na primeira leitura). 0 desliga. */
public final class ConfigGente {
	private static final String ARQUIVO = "espiritismo_gente.properties";
	private static volatile Properties props;

	private ConfigGente() {
	}

	private static synchronized boolean ligado(String k) {
		if (props == null) {
			Properties p = new Properties();
			for (String c : new String[]{"vida_que_passa", "familias_em_casa", "namoro_do_jogador", "camada_espiritual"})
				p.setProperty(c, "1");
			try {
				Path arq = FMLPaths.CONFIGDIR.get().resolve(ARQUIVO);
				if (Files.exists(arq))
					try (Reader r = Files.newBufferedReader(arq)) {
						p.load(r);
					}
				else {
					Files.createDirectories(arq.getParent());
					try (Writer w = Files.newBufferedWriter(arq)) {
						p.store(w, "Mod Espiritismo - vida dos moradores (0 desliga). Reinicie o servidor apos editar.");
					}
				}
			} catch (Exception | LinkageError e) {
				LogUtils.getLogger().warn("[Gente] Não foi possível ler {}: {} (usando valores padrão)", ARQUIVO, e.toString());
			}
			props = p;
		}
		return !"0".equals(props.getProperty(k, "1").trim());
	}

	/** Namoros, casamentos, bebês, mudanças e despedidas entre moradores. */
	public static boolean vida() {
		return ligado("vida_que_passa");
	}

	/** Famílias em frente de casa, e a do jogador junto da cama dele. */
	public static boolean emCasa() {
		return ligado("familias_em_casa");
	}

	/** O jogador pode namorar, casar e ter filhos. */
	public static boolean namoro() {
		return ligado("namoro_do_jogador");
	}

	/** Ambiente das casas visto por médiuns. */
	public static boolean espiritual() {
		return ligado("camada_espiritual");
	}
}
