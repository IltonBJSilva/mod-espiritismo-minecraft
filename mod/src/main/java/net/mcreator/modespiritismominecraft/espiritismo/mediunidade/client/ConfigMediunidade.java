package net.mcreator.modespiritismominecraft.espiritismo.mediunidade.client;

import net.neoforged.fml.loading.FMLPaths;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Properties;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.Writer;
import java.io.Reader;

/**
 * Preferências visuais do cliente (arquivo {@code config/espiritismo_visual.properties}), PROMPT V3 §5.4, §18 e §21.5:
 * <pre>
 * aparencia=completo|reduzido|desligado   véu/brilho da aparência espiritual dos jogadores
 * particulas=true|false                   partículas leves da aparência elevada
 * nomes_npc=importantes|todos|nenhum      nomes sobre NPCs (importantes = nomeados, trabalhadores e benfeitores)
 * nomes_distancia=24                      distância máxima (blocos) para mostrar nomes
 * nomes_funcao=true|false                 segunda linha com o título/função
 * </pre>
 * Alterável pelos comandos de cliente {@code /espiritismo_visual ...} ou editando o arquivo.
 */
public final class ConfigMediunidade {
	public enum Modo {
		COMPLETO, REDUZIDO, DESLIGADO
	}

	public enum Nomes {
		IMPORTANTES, TODOS, NENHUM
	}

	private static boolean carregado = false;
	private static Modo aparencia = Modo.COMPLETO;
	private static boolean particulas = true;
	private static Nomes nomes = Nomes.IMPORTANTES;
	private static int distanciaNomes = 24;
	private static boolean funcao = true;

	private ConfigMediunidade() {
	}

	private static Path arquivo() {
		return FMLPaths.CONFIGDIR.get().resolve("espiritismo_visual.properties");
	}

	private static void carregar() {
		if (carregado)
			return;
		carregado = true;
		try {
			Path f = arquivo();
			if (!Files.exists(f))
				return;
			Properties p = new Properties();
			try (Reader r = Files.newBufferedReader(f)) {
				p.load(r);
			}
			aparencia = Modo.valueOf(p.getProperty("aparencia", "completo").trim().toUpperCase());
			particulas = Boolean.parseBoolean(p.getProperty("particulas", "true").trim());
			nomes = Nomes.valueOf(p.getProperty("nomes_npc", "importantes").trim().toUpperCase());
			distanciaNomes = Math.clamp(Integer.parseInt(p.getProperty("nomes_distancia", "24").trim()), 4, 64);
			funcao = Boolean.parseBoolean(p.getProperty("nomes_funcao", "true").trim());
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Visual: configuração inválida ({}); usando padrões", e.toString());
		}
	}

	private static void salvar() {
		try {
			Path f = arquivo();
			Files.createDirectories(f.getParent());
			Properties p = new Properties();
			p.setProperty("aparencia", aparencia.name().toLowerCase());
			p.setProperty("particulas", Boolean.toString(particulas));
			p.setProperty("nomes_npc", nomes.name().toLowerCase());
			p.setProperty("nomes_distancia", Integer.toString(distanciaNomes));
			p.setProperty("nomes_funcao", Boolean.toString(funcao));
			try (Writer w = Files.newBufferedWriter(f)) {
				p.store(w, "Mod Espiritismo - preferencias visuais (aparencia espiritual e nomes de NPCs)");
			}
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Visual: não foi possível salvar a configuração: {}", e.toString());
		}
	}

	public static Modo aparencia() {
		carregar();
		return aparencia;
	}

	public static boolean particulas() {
		carregar();
		return particulas && aparencia != Modo.DESLIGADO;
	}

	public static Nomes nomes() {
		carregar();
		return nomes;
	}

	public static int distanciaNomes() {
		carregar();
		return distanciaNomes;
	}

	public static boolean funcao() {
		carregar();
		return funcao;
	}

	/** Regra pura dos nomes sobre NPCs (§18): modo, importância e distância. Sem classes de cliente (testável no servidor). */
	public static boolean mostrarNome(Nomes modo, boolean importante, double distSq, int distanciaMax) {
		if (modo == Nomes.NENHUM || modo == Nomes.IMPORTANTES && !importante)
			return false;
		return distSq <= (double) distanciaMax * distanciaMax;
	}

	/** Fator aplicado ao véu/brilho: completo 1, reduzido 0,5, desligado 0. */
	public static float fator() {
		return switch (aparencia()) {
			case COMPLETO -> 1F;
			case REDUZIDO -> 0.5F;
			case DESLIGADO -> 0F;
		};
	}

	public static void definirAparencia(Modo m) {
		carregar();
		aparencia = m;
		salvar();
	}

	public static void definirParticulas(boolean v) {
		carregar();
		particulas = v;
		salvar();
	}

	public static void definirNomes(Nomes n) {
		carregar();
		nomes = n;
		salvar();
	}

	public static void definirDistancia(int d) {
		carregar();
		distanciaNomes = Math.clamp(d, 4, 64);
		salvar();
	}

	public static void definirFuncao(boolean v) {
		carregar();
		funcao = v;
		salvar();
	}
}
