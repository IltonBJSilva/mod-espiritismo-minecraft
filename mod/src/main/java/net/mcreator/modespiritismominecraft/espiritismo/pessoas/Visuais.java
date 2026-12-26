package net.mcreator.modespiritismominecraft.espiritismo.pessoas;

import java.util.Map;
import java.util.UUID;

/** Papel + nome + UUID → skin de textures/cidadaos/&lt;família&gt;_&lt;m|f&gt;_&lt;n&gt;.png (geradas por arte_fonte/pessoas.py). */
public final class Visuais {
	private Visuais() {
	}

	/** Quantas variantes de cada sexo existem por família (igual a VARIANTES em arte_fonte/pessoas.py). */
	public static final Map<String, Integer> VARIANTES = Map.ofEntries(Map.entry("agricultor", 3), Map.entry("comerciante", 3), Map.entry("professor", 3), Map.entry("saude", 3),
			Map.entry("bibliotecario", 3), Map.entry("hospedeiro", 3), Map.entry("artesao", 3), Map.entry("voluntario", 3), Map.entry("morador", 10), Map.entry("faminto", 2), Map.entry("policial", 2), Map.entry("bombeiro", 2), Map.entry("crianca", 5));

	public static String familia(String papel, String nome) {
		if (nome.contains("famint"))
			return "faminto";
		return switch (papel.substring(papel.indexOf(':') + 1)) {
			case "agricultor", "manutencao" -> "agricultor";
			case "professora", "escola", "creche", "coordenacao" -> "professor";
			case "agente_saude", "saude" -> "saude";
			case "bibliotecaria", "biblioteca" -> "bibliotecario";
			case "comerciante" -> "comerciante";
			case "hospedeiro", "refeitorio", "casa_lar" -> "hospedeiro";
			case "artesao", "oficinas" -> "artesao";
			case "voluntaria", "acolhimento", "deposito" -> "voluntario";
			default -> "morador";
		};
	}

	/** Função mostrada sob o nome e usada quando a pessoa não tem nome. */
	public static String rotulo(String papel) {
		if (papel.startsWith("mansao:"))
			return "Mansão do Caminho";
		return switch (papel) {
			case "cidade:agricultor" -> "Agricultura";
			case "cidade:professora" -> "Educação";
			case "cidade:agente_saude" -> "Saúde";
			case "cidade:bibliotecaria" -> "Biblioteca";
			case "cidade:comerciante" -> "Comércio";
			case "cidade:hospedeiro" -> "Hospedagem";
			case "cidade:artesao" -> "Ofícios";
			case "cidade:voluntaria" -> "Voluntariado";
			case "cidade:visitante" -> "Visitante";
			default -> "Morador";
		};
	}

	/** O gênero gramatical do nome decide ("Professora", "Zelador"); nomes neutros ("Comerciante") variam por pessoa. */
	static boolean feminino(String nome, UUID id) {
		String p = nome.split(" ")[0].toLowerCase(java.util.Locale.ROOT);
		if (p.endsWith("ã") || p.endsWith("a"))
			return true;
		if (p.endsWith("o") || p.endsWith("r"))
			return false;
		return (id.getLeastSignificantBits() & 1) == 0;
	}

	public static String escolher(String papel, String nome, UUID id) {
		String f = familia(papel, nome);
		int n = Math.floorMod((int) (id.getMostSignificantBits() >>> 7), VARIANTES.get(f));
		if (f.equals("morador") && papel.equals("mansao:convivencia"))
			n = 3 + 4 * (n % 2); // variantes idosas
		return f + (feminino(nome, id) ? "_f_" : "_m_") + n;
	}
}
