package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import java.util.Map;

/**
 * Montagem de falas com concordância de gênero. Marcas:
 * <ul>
 * <li>{@code {o|a}} — forma masculina|feminina de QUEM FALA (ex.: {@code cansad{o|a}}, {@code servidor{|a}});</li>
 * <li>{@code {L:meu|minha}} — forma conforme o LAÇO (a outra pessoa de quem se fala);</li>
 * <li>{@code {2:juntos|juntas}} — os dois (feminino só se ambas forem mulheres);</li>
 * <li>{@code {nome}} — valor do mapa; {@code {^nome}} — idem, com a primeira letra maiúscula. Os valores também podem ter marcas.</li>
 * </ul>
 * Marca desconhecida é erro (exceção): nunca chega um marcador vazio ao jogador.
 */
public final class Texto {
	private Texto() {
	}

	public static String montar(String modelo, boolean mulher, boolean lacoMulher, Map<String, String> valores) {
		return montar(modelo, mulher, lacoMulher, valores, 0);
	}

	private static String montar(String modelo, boolean mulher, boolean lacoMulher, Map<String, String> valores, int nivel) {
		if (nivel > 5)
			throw new IllegalArgumentException("marcas em ciclo: " + modelo);
		if (modelo.indexOf('{') < 0)
			return modelo;
		StringBuilder s = new StringBuilder(modelo.length() + 32);
		int i = 0;
		while (i < modelo.length()) {
			char c = modelo.charAt(i);
			if (c != '{') {
				s.append(c);
				i++;
				continue;
			}
			int f = modelo.indexOf('}', i);
			if (f < 0)
				throw new IllegalArgumentException("marca sem fim: " + modelo);
			String m = modelo.substring(i + 1, f);
			i = f + 1;
			int barra = m.indexOf('|');
			if (barra >= 0) {
				boolean laco = m.startsWith("L:"), dois = m.startsWith("2:");
				boolean fem = laco ? lacoMulher : dois ? mulher && lacoMulher : mulher;
				s.append(fem ? m.substring(barra + 1) : m.substring(laco || dois ? 2 : 0, barra));
				continue;
			}
			boolean maiuscula = m.startsWith("^");
			String v = valores.get(maiuscula ? m.substring(1) : m);
			if (v == null || v.isEmpty())
				throw new IllegalArgumentException("valor ausente para {" + m + "} em: " + modelo);
			v = montar(v, mulher, lacoMulher, valores, nivel + 1);
			s.append(maiuscula ? maiuscula(v) : v);
		}
		return s.toString();
	}

	public static String maiuscula(String v) {
		return v.isEmpty() ? v : Character.toUpperCase(v.charAt(0)) + v.substring(1);
	}
}
