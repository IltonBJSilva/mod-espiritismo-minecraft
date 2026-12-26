package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;

/** Zonas da colônia (nomes de {@link ColoniaApi#local}) e utilidades de posição para o povoamento e as rotinas. */
public final class Zonas {
	private Zonas() {
	}

	public static final List<String> MINISTERIOS = List.of("regeneracao", "auxilio", "comunicacao", "esclarecimento", "elevacao", "uniao_divina");

	/** Nome exibido de cada zona. */
	public static final Map<String, String> NOMES = new LinkedHashMap<>();

	/** Limite de moradores genéricos por zona (perto do ponto da zona). */
	public static final Map<String, Integer> COTA = new LinkedHashMap<>();

	static {
		zona("chegada", "Portão de Chegada", 5);
		zona("auxilio", "Ministério do Auxílio", 8);
		zona("hospital", "Hospital", 8);
		zona("regeneracao", "Ministério da Regeneração", 6);
		zona("camaras_retificacao", "Câmaras de Retificação", 5);
		zona("comunicacao", "Ministério da Comunicação", 6);
		zona("esclarecimento", "Ministério do Esclarecimento", 7);
		zona("escola", "Escola", 6);
		zona("biblioteca", "Biblioteca", 6);
		zona("elevacao", "Ministério da Elevação", 7);
		zona("uniao_divina", "Ministério da União Divina", 5);
		zona("governadoria", "Governadoria", 8);
		zona("praca", "Praça", 16);
		zona("bosque", "Bosque", 9);
		zona("residencias", "Residências", 6);
		zona("estacao_aerobus", "Estação", 6);
		// Demais locais públicos do traçado (só valem quando a colônia define o ponto: ver Locais.todos).
		zona("governadoria_salao", "Salão da Governadoria", 5);
		zona("governadoria_gabinete", "Gabinete do Governador", 2);
		zona("hospital_alas", "Alas do Hospital", 7);
		zona("biblioteca_atrio", "Átrio da Biblioteca", 6);
		zona("jardins_de_cura", "Jardins de Cura", 9);
		zona("auditorio", "Auditório", 8);
		zona("campo_da_musica", "Campo da Música", 12);
		zona("torre_comunicacao", "Torre de Comunicação", 5);
		zona("oficinas", "Oficinas", 7);
		zona("lago", "Lago do Bosque", 6);
		zona("ponte_rio_azul", "Ponte do Rio Azul", 3);
		zona("posto_norte", "Posto do Portão Norte", 3);
		zona("posto_sul", "Posto do Portão Sul", 3);
		zona("posto_leste", "Posto do Portão Leste", 3);
		zona("posto_oeste", "Posto do Portão Oeste", 3);
	}

	private static void zona(String id, String nome, int cota) {
		NOMES.put(id, nome);
		COTA.put(id, cota);
	}

	public static String nome(String zona) {
		return NOMES.getOrDefault(zona, zona);
	}

	/** Ponto REAL da zona definido pela área "colonia" (ou null se ainda não existe). */
	@Nullable
	public static BlockPos real(ServerLevel level, String zona) {
		if (zona == null || zona.isEmpty())
			return null;
		return Locais.ponto(level, zona);
	}

	/**
	 * Ponto da zona; se a colônia ainda não definiu essa zona, uma posição estimada num anel ao redor da praça
	 * (ou da chegada), para a cidade não ficar vazia enquanto cresce. Fora de Nosso Lar: null.
	 */
	@Nullable
	public static BlockPos posicao(ServerLevel level, String zona) {
		if (!Locais.colonia(level) || zona == null || zona.isEmpty())
			return null;
		BlockPos p = real(level, zona);
		if (p != null)
			return p;
		BlockPos base = real(level, "praca");
		if (base == null)
			base = real(level, "chegada");
		if (base == null)
			return null;
		int i = List.copyOf(NOMES.keySet()).indexOf(zona);
		if (i < 0)
			i = Math.floorMod(zona.hashCode(), 16);
		double ang = i * (Math.PI * 2 / 16);
		return base.offset((int) Math.round(Math.cos(ang) * 12), 0, (int) Math.round(Math.sin(ang) * 12));
	}

	/** Procura um lugar onde caiba uma pessoa em pé (chão firme, 2 blocos livres, sem líquido) perto de {@code base}. */
	@Nullable
	public static BlockPos chao(ServerLevel level, BlockPos base, RandomSource r, int raio) {
		for (int tentativa = 0; tentativa < 10; tentativa++) {
			int x = base.getX() + (tentativa == 0 ? 0 : r.nextInt(raio * 2 + 1) - raio);
			int z = base.getZ() + (tentativa == 0 ? 0 : r.nextInt(raio * 2 + 1) - raio);
			for (int dy = 4; dy >= -6; dy--) {
				BlockPos p = new BlockPos(x, base.getY() + dy, z);
				if (!level.isLoaded(p))
					break;
				if (cabe(level, p))
					return p;
			}
		}
		return null;
	}

	public static boolean cabe(ServerLevel level, BlockPos p) {
		BlockState chao = level.getBlockState(p.below());
		return chao.isFaceSturdy(level, p.below(), Direction.UP) && livre(level, p) && livre(level, p.above());
	}

	private static boolean livre(ServerLevel level, BlockPos p) {
		BlockState s = level.getBlockState(p);
		return s.getCollisionShape(level, p).isEmpty() && s.getFluidState().isEmpty();
	}
}
