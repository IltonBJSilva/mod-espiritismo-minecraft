package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.PopulacaoApi;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Passageiros LEVES do aeróbus: não são entidades, e sim uma lista de aparências sincronizada pelo próprio veículo (e
 * pelo ponto de espera), desenhada no cliente. Nada é salvo; nenhum morador é tirado do lugar nem duplicado.
 * <p>
 * <b>Ponto de extensão</b>: {@link #definirFornecedor}. Uma aparência é um texto: o nome de uma skin de
 * {@code textures/populacao/<nome>.png}, ou o caminho completo {@code espaco:textures/...png} (64x64, modelo de jogador).
 */
public final class PassageirosAerobus {
	/** Escolhe a aparência de alguém que vai aparecer na estação (ou já embarcado). {@code usadas}: evite repetir. */
	@FunctionalInterface
	public interface Fornecedor {
		String aparencia(ServerLevel level, String estacao, RandomSource sorte, Set<String> usadas);
	}

	private static final Fornecedor PADRAO = (level, estacao, sorte, usadas) -> {
		List<Perfil> l = Perfis.genericos();
		String id = "";
		for (int i = 0; i < 12; i++) {
			id = l.get(sorte.nextInt(l.size())).id();
			if (!usadas.contains(id))
				break;
		}
		return id;
	};
	/** Prefixo de quem vem do Censo: o resto do texto é o código da aparência, montada em camadas no cliente. */
	public static final String CIDADAO = "cidadao/";
	/** Tempo de reserva: cobre a espera e a viagem mais longa, com folga. */
	private static final int RESERVA = 3600;
	private static final Fornecedor CIDADAOS = (level, estacao, sorte, usadas) -> CIDADAO + PopulacaoApi.passageiroLivre(level, sorte, RESERVA);
	private static Fornecedor fornecedor = CIDADAOS;

	private PassageirosAerobus() {
	}

	/** Troca quem fornece as aparências (null = volta ao padrão: moradores registrados no Censo). Chame no carregamento do mod. */
	public static void definirFornecedor(Fornecedor f) {
		fornecedor = f == null ? CIDADAOS : f;
	}

	public static String nova(ServerLevel level, String estacao, RandomSource sorte, String[]... jaUsadas) {
		Set<String> usadas = new HashSet<>();
		for (String[] l : jaUsadas)
			usadas.addAll(Arrays.asList(l));
		String s = fornecedor.aparencia(level, estacao, sorte, usadas);
		return valida(s) ? s : PADRAO.aparencia(level, estacao, sorte, usadas);
	}

	/** Só caracteres de caminho de recurso: o texto vai pela rede e vira um Identifier no cliente. */
	public static boolean valida(String s) {
		return s != null && s.length() <= 128 && s.matches("([a-z0-9_.-]+:)?[a-z0-9_./-]+");
	}

	public static String juntar(String[] l) {
		return String.join(";", l);
	}

	public static String[] separar(String s, int n) {
		String[] r = new String[n], p = s.split(";", -1);
		for (int i = 0; i < n; i++)
			r[i] = i < p.length ? p[i] : "";
		return r;
	}

	public static int quantos(String[] l) {
		int n = 0;
		for (String s : l)
			if (!s.isEmpty())
				n++;
		return n;
	}

	/** Nesta parada, alguns descem (ao menos um, se houver). Devolve quantos desceram. */
	public static int desembarcar(String[] assentos, RandomSource sorte) {
		int n = quantos(assentos), desceram = 0;
		if (n == 0)
			return 0;
		int certo = sorte.nextInt(n), k = 0;
		for (int i = 0; i < assentos.length; i++) {
			if (assentos[i].isEmpty())
				continue;
			if (k++ == certo || sorte.nextFloat() < 0.35F) {
				assentos[i] = "";
				desceram++;
			}
		}
		return desceram;
	}

	/** Quem espera ocupa os assentos livres, do fundo até {@code primeiro}. Devolve quantos subiram. */
	public static int embarcar(String[] assentos, String[] espera, int primeiro) {
		int subiram = 0;
		for (int e = 0; e < espera.length; e++) {
			if (espera[e].isEmpty())
				continue;
			for (int i = assentos.length - 1; i >= primeiro; i--)
				if (assentos[i].isEmpty()) {
					assentos[i] = espera[e];
					espera[e] = "";
					subiram++;
					break;
				}
		}
		return subiram;
	}
}
