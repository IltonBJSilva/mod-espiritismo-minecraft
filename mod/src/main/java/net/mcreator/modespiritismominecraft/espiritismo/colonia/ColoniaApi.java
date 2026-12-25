package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.protecao.ZonasProtegidas;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;

import java.util.Map;

/**
 * CONTRATO entre as áreas: consultas sobre a colônia Nosso Lar.
 * Assinaturas estáveis; a área "colonia" implementa (muralha, setores, locais nomeados).
 */
public final class ColoniaApi {
	private ColoniaApi() {
	}

	/**
	 * Bloco protegido contra modificação por jogador comum? Toda a dimensão Nosso Lar (a cidade, a muralha e a
	 * paisagem em volta), mais zonas extras registradas em {@link ZonasProtegidas} (usadas pelos testes).
	 * Consulta pura, sem efeitos colaterais.
	 */
	public static boolean protegido(Level level, BlockPos pos) {
		if (level == null)
			return false;
		return level.dimension() == Planos.NOSSO_LAR || ZonasProtegidas.contem(level, pos);
	}

	/** Está dentro da muralha da colônia? (antes de a colônia existir: toda a dimensão). */
	public static boolean dentroDaMuralha(Level level, BlockPos pos) {
		if (level == null || level.dimension() != Planos.NOSSO_LAR)
			return false;
		if (!(level instanceof ServerLevel sl))
			return true;
		Map<String, Long> p = sl.getData(RegistroDimensao.PONTOS);
		Long c = p.get("centro");
		if (c == null)
			return true;
		BlockPos centro = BlockPos.of(c);
		return LayoutColonia.raio(pos.getX() - centro.getX(), pos.getZ() - centro.getZ()) < LayoutColonia.R_MURO - 1.5;
	}

	/**
	 * Posição de um local nomeado da colônia, ou null. Nomes estáveis:
	 * "governadoria", "regeneracao", "auxilio", "comunicacao", "esclarecimento", "elevacao", "uniao_divina",
	 * "camaras_retificacao", "hospital", "biblioteca", "escola", "praca", "bosque", "residencias", "estacao_aerobus",
	 * "portao_norte", "portao_sul", "portao_leste", "portao_oeste", "chegada".
	 * <p>
	 * Extras: "centro" (chão no centro da praça), "mirante", "mirante_npc", "mirante_entrada", "auxilio_entrada",
	 * "reservatorio", "estacao_&lt;setor&gt;" e "estacao_bosque".
	 * <p>
	 * Traçado v3 (cidade monumental): "governadoria_salao" (dentro do salão), "hospital_alas" (corredor das alas),
	 * "biblioteca_atrio", "jardins_de_cura", "auditorio", "campo_da_musica", "campo_da_musica_palco",
	 * "torre_comunicacao", "oficinas", "lago", "ponte_rio_azul", "posto_norte|sul|leste|oeste" (Postos de Orientação
	 * junto aos portões — bom lugar para mensageiros) e as novas estações "estacao_biblioteca", "estacao_musica",
	 * "estacao_hospital", "estacao_residencias", "estacao_torre", "estacao_portao_norte|sul|leste|oeste". Atenção: "auxilio" e "mirante" são a posição dos
	 * ATRIS (blocos), não de chão livre — para pôr NPCs use "auxilio_entrada"/"mirante_npc". Os demais pontos são
	 * posições de pé (bloco de ar sobre o chão). A cidade nasce junto com o terreno: o ponto existe sempre, e o prédio
	 * está lá assim que o chunk carrega.
	 * <p>
	 * Traçado v4 (estrela): "mirante_terra" (no terraço, de pé) e "mirante_terra_entrada", "tunel_glicinias", "cascata",
	 * "pavilhao_saber|aguas|musica|cura|glicinias|oficinas" e 36 estações (ver {@link LayoutColonia#linhasAerobus()}).
	 */
	public static BlockPos local(ServerLevel level, String nome) {
		if (level.dimension() != Planos.NOSSO_LAR)
			return null;
		return Planos.ponto(level, nome);
	}

	/** Versão do traçado da colônia construída neste mundo (0 = ainda não construída). */
	public static int versaoDoTracado(ServerLevel level) {
		if (level.dimension() != Planos.NOSSO_LAR)
			return 0;
		return level.getData(RegistroColonia.OBRA).versao();
	}

	/** Tudo o que está carregado já mostra o traçado atual? (falso só enquanto um mundo antigo é atualizado) */
	public static boolean pronta(ServerLevel level) {
		if (level.dimension() != Planos.NOSSO_LAR)
			return false;
		return level.getData(RegistroColonia.OBRA).existe() && !ConstrucaoColonia.emObras(level);
	}

	/** Gera em segundo plano a área em volta de {@code pos} para quem vai chegar lá (aeróbus). Pode repetir à vontade. */
	public static void prepararArea(ServerLevel level, BlockPos pos, int raioEmChunks) {
		if (level.dimension() == Planos.NOSSO_LAR)
			ConstrucaoColonia.prepararArea(level, pos, raioEmChunks);
	}
}
