package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.fml.loading.FMLPaths;

import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Configuração de servidor em {@code config/espiritismo_transito.properties} (criado na primeira leitura). 0 desliga. */
public final class ConfigTransito {
	private static final Logger LOG = LogUtils.getLogger();
	private static final String ARQUIVO = "espiritismo_transito.properties";

	private static volatile Properties props;

	private ConfigTransito() {
	}

	private static Properties props() {
		if (props == null)
			synchronized (ConfigTransito.class) {
				if (props == null)
					props = ler();
			}
		return props;
	}

	private static Properties ler() {
		Properties p = padrao();
		try {
			Path arq = FMLPaths.CONFIGDIR.get().resolve(ARQUIVO);
			if (Files.exists(arq)) {
				try (Reader r = Files.newBufferedReader(arq)) {
					p.load(r);
				}
			} else {
				Files.createDirectories(arq.getParent());
				try (Writer w = Files.newBufferedWriter(arq)) {
					p.store(w, "Mod Espiritismo - carros e pedestres das cidades (0 desliga). Reinicie o servidor apos editar.");
				}
			}
		} catch (Exception | LinkageError e) {
			LOG.warn("[Transito] Não foi possível ler {}: {} (usando valores padrão)", ARQUIVO, e.toString());
		}
		return p;
	}

	private static Properties padrao() {
		Properties p = new Properties();
		p.setProperty("carros_por_jogador", "10");
		p.setProperty("pedestres_por_jogador", "14");
		p.setProperty("conversas_por_jogador", "3");
		for (String k : new String[]{"semaforos", "batidas", "iniciativa", "incendios", "protecao", "onibus"})
			p.setProperty(k, "1");
		p.setProperty("combustivel", "0");
		return p;
	}

	private static int inteiro(String k, int max) {
		try {
			return Math.clamp(Integer.parseInt(props().getProperty(k).trim()), 0, max);
		} catch (NumberFormatException e) {
			return Integer.parseInt(padrao().getProperty(k));
		}
	}

	public static int carrosPorJogador() {
		return inteiro("carros_por_jogador", 40);
	}

	public static int pedestresPorJogador() {
		return inteiro("pedestres_por_jogador", 60);
	}

	/** Semáforos nas cidades: postes, carros e pedestres que os obedecem. */
	public static boolean semaforos() {
		return inteiro("semaforos", 1) > 0;
	}

	/** Batidas leves de vez em quando, com socorro e hospital (ninguém morre). */
	public static boolean batidas() {
		return inteiro("batidas", 1) > 0;
	}

	/** Quem confia no jogador vem falar com ele. */
	public static boolean iniciativa() {
		return inteiro("iniciativa", 1) > 0;
	}

	/** Incêndios de vez em quando, com bombeiros (ninguém se fere). */
	public static boolean incendios() {
		return inteiro("incendios", 1) > 0;
	}

	/** Os veículos gastam combustível ou bateria? Vem desligado: o tanque está sempre cheio. Quem liga abastece na Oficina. */
	public static boolean combustivel() {
		return inteiro("combustivel", 1) > 0;
	}

	/** Linhas de ônibus com ponto e horário. */
	public static boolean onibus() {
		return inteiro("onibus", 1) > 0;
	}

	/** Casas e ruas difíceis de quebrar; quem insiste recebe a visita da polícia. */
	public static boolean protecao() {
		return inteiro("protecao", 1) > 0;
	}

	/** Quantas conversas entre moradores acontecem ao mesmo tempo perto de cada jogador. */
	public static int conversasPorJogador() {
		return inteiro("conversas_por_jogador", 10);
	}
}
