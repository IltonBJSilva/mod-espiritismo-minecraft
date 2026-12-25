package net.mcreator.modespiritismominecraft.espiritismo.som;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Escudos;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regiao;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regioes;

import java.util.Map;

/**
 * O que se deve ouvir onde o jogador está: uma {@link Trilha} e um {@link Leito}. O servidor decide (só ele conhece
 * estruturas e pontos das cidades) e avisa o cliente quando muda. As regras {@code *Regra} são puras, para os testes.
 */
public record Cena(Trilha trilha, Leito leito) {
	public static final Cena VAZIA = new Cena(Trilha.NENHUMA, Leito.NENHUM);
	/** Folga para sair de um lugar: quem anda na beirada não fica trocando de música. */
	private static final int FOLGA = 10;

	// ---------------------------------------------------------------- Regras puras

	/** Noite pelo relógio da Terra, o mesmo que rege a Agenda de Nosso Lar. */
	public static boolean noite(long relogio) {
		long h = Math.floorMod(relogio, 24000L);
		return h >= 13000 && h < 23000;
	}

	public static Cena nossoLarRegra(boolean noCampo, boolean emTratamento, boolean naCidade, boolean noite) {
		Trilha t = noCampo ? Trilha.CAMPO_DA_MUSICA : emTratamento ? Trilha.ACOLHIMENTO : noite ? Trilha.NOSSO_LAR_NOITE : Trilha.NOSSO_LAR_DIA;
		return new Cena(t, emTratamento ? Leito.ENFERMARIA : naCidade ? Leito.CIDADE : Leito.NENHUM);
	}

	public static Cena umbralRegra(boolean noPosto, Regiao regiao) {
		boolean amparo = noPosto || regiao != null && regiao.amparo();
		return amparo ? new Cena(Trilha.ACOLHIMENTO, Leito.ENFERMARIA) : new Cena(Trilha.UMBRAL, Leito.VENTO_UMBRAL);
	}

	/** {@code lugar}: id em {@link Lugares}, ou null. Fora desses lugares, a Terra fica com a música do Minecraft. */
	public static Cena terraRegra(String lugar) {
		return switch (lugar == null ? "" : lugar) {
			case "centro" -> new Cena(Trilha.CENTRO_ESPIRITA, Leito.NENHUM);
			case "casa_kardec" -> new Cena(Trilha.CASA_DE_KARDEC, Leito.NENHUM);
			default -> VAZIA;
		};
	}

	// ---------------------------------------------------------------- Onde o jogador está

	public static Cena atual(ServerPlayer p, Cena antes) {
		ServerLevel level = p.level();
		BlockPos aqui = p.blockPosition();
		if (level.dimension() == Planos.NOSSO_LAR) {
			boolean campo = perto(level, aqui, 24, antes.trilha() == Trilha.CAMPO_DA_MUSICA, "campo_da_musica_palco", "campo_da_musica");
			boolean tratamento = perto(level, aqui, 14, antes.trilha() == Trilha.ACOLHIMENTO, "hospital", "hospital_alas", "camaras_retificacao");
			return nossoLarRegra(campo, tratamento, ColoniaApi.dentroDaMuralha(level, aqui), noite(level.getOverworldClockTime()));
		}
		if (level.dimension() == Planos.UMBRAL)
			return umbralRegra(noPosto(level, aqui, antes.trilha() == Trilha.ACOLHIMENTO), Regioes.atual(p));
		Lugares.Lugar l = Lugares.atual(p);
		return terraRegra(l == null ? null : l.id());
	}

	private static boolean noPosto(ServerLevel level, BlockPos aqui, boolean jaEstava) {
		// Todo o interior do escudo, inclusive a Casa Transitória, tem a música de acolhimento.
		if (Escudos.protegido(level, aqui))
			return true;
		for (Map.Entry<String, Long> e : Planos.pontos(level).entrySet())
			if (e.getKey().matches("posto(_\\d+)?") && dentro(aqui, BlockPos.of(e.getValue()), 14, jaEstava))
				return true;
		return false;
	}

	private static boolean perto(ServerLevel level, BlockPos aqui, int raio, boolean jaEstava, String... nomes) {
		for (String n : nomes) {
			BlockPos b = ColoniaApi.local(level, n);
			if (b != null && dentro(aqui, b, raio, jaEstava))
				return true;
		}
		return false;
	}

	public static boolean dentro(BlockPos a, BlockPos b, int raio, boolean jaEstava) {
		int r = raio + (jaEstava ? FOLGA : 0), dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
		return dx * dx + dz * dz <= r * r && Math.abs(a.getY() - b.getY()) < 24;
	}
}
