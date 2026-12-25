package net.mcreator.modespiritismominecraft.espiritismo.seguranca;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModList;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Supplier;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Collections;

/**
 * Configuração de SERVIDOR do Mod Espiritismo (NeoForge {@link ModConfigSpec}, tipo {@code SERVER}). O arquivo fica em
 * {@code <mundo>/serverconfig/mod_espiritismo_minecraft-server.toml} (para valer em mundos novos, copie-o para
 * {@code defaultconfigs/}). Pode ser editado sem recompilar; o NeoForge recarrega ao salvar o arquivo.
 * <p>
 * As outras áreas só LEEM pelos getters estáticos abaixo (seguros mesmo antes do arquivo carregar: devolvem o padrão).
 * Ganchos sugeridos para população/NPCs: {@link #podeSurgir(ServerLevel, EntityType, BlockPos)} antes de cada spawn
 * gradual e {@link #densidade(ResourceKey)} para escalar metas de população.
 */
public final class ConfigEspiritismo {
	public static final ModConfigSpec SPEC;

	// ---------------------------------------------------------------- Teleporte
	static final ModConfigSpec.IntValue RAIO_BUSCA;
	static final ModConfigSpec.IntValue CHUNKS_SINCRONOS;
	static final ModConfigSpec.BooleanValue CRIAR_PLATAFORMA;
	static final ModConfigSpec.BooleanValue PLATAFORMA_NA_TERRA;
	static final ModConfigSpec.BooleanValue RESGATAR_DO_VOID;
	static final ModConfigSpec.IntValue GUARDA_POS_TELEPORTE;
	// ---------------------------------------------------------------- População / spawn
	static final ModConfigSpec.ConfigValue<List<? extends String>> LIMITE_DIMENSAO;
	static final ModConfigSpec.ConfigValue<List<? extends String>> DENSIDADE_DIMENSAO;
	static final ModConfigSpec.ConfigValue<List<? extends String>> LIMITE_TIPO;
	static final ModConfigSpec.ConfigValue<List<? extends String>> DIMENSOES_DO_TIPO;
	static final ModConfigSpec.IntValue RAIO_REGIAO;
	static final ModConfigSpec.IntValue LIMITE_REGIAO;
	static final ModConfigSpec.IntValue DISTANCIA_ESPECIAIS;
	static final ModConfigSpec.IntValue VIDA_TEMPORARIOS;
	static final ModConfigSpec.IntValue DISTANCIA_SIMULACAO;
	static final ModConfigSpec.IntValue MORADORES_REGISTRADOS;
	static final ModConfigSpec.IntValue MORADORES_POR_REGIAO;
	// ---------------------------------------------------------------- Apresentação (lidas pelo servidor; o cliente pode ter as suas)
	static final ModConfigSpec.DoubleValue PARTICULAS;
	static final ModConfigSpec.BooleanValue NOMES_VISIVEIS;
	static final ModConfigSpec.DoubleValue FREQUENCIA_EVENTOS;

	/** Valores padrão (também usados pelos testes e antes do arquivo carregar). */
	public static final List<String> PADRAO_LIMITE_DIMENSAO = List.of("minecraft:overworld=60", "mod_espiritismo_minecraft:nosso_lar=260", "mod_espiritismo_minecraft:umbral=70");
	public static final List<String> PADRAO_DENSIDADE = List.of("minecraft:overworld=1.0", "mod_espiritismo_minecraft:nosso_lar=1.0", "mod_espiritismo_minecraft:umbral=1.0");
	public static final List<String> PADRAO_LIMITE_TIPO = List.of("socorrista=16", "espirito_sofredor=20", "obsessor=8", "zombeteiro=8", "mentor=6", "morador_nosso_lar=180",
			"personagem_nosso_lar=30", "dirigente=8", "medium_trabalhador=12", "orador=6", "passista=10", "evangelizadora=8");
	public static final List<String> PADRAO_DIMENSOES_DO_TIPO = List.of(
			// Exclusivos do plano espiritual: não aparecem em dimensões indevidas (PROMPT §11.3).
			"morador_nosso_lar=mod_espiritismo_minecraft:nosso_lar", "personagem_nosso_lar=mod_espiritismo_minecraft:nosso_lar",
			"amelie_boudet=mod_espiritismo_minecraft:nosso_lar",
			"espirito_sofredor=mod_espiritismo_minecraft:umbral|minecraft:overworld", "socorrista=mod_espiritismo_minecraft:umbral|mod_espiritismo_minecraft:nosso_lar|minecraft:overworld");

	static {
		ModConfigSpec.Builder b = new ModConfigSpec.Builder();
		b.comment("Teleporte seguro (comandos, morte/renascimento, sonho, resgate, reencarnação). Nunca deixa o jogador no void.").push("teleporte");
		RAIO_BUSCA = b.comment("Raio (blocos) da busca de chão firme em volta do ponto pedido, antes dos fallbacks.").defineInRange("raioBusca", 8, 0, 32);
		CHUNKS_SINCRONOS = b.comment("Máximo de chunks carregados/gerados de forma síncrona por teleporte (limita travadas do servidor).").defineInRange("chunksSincronosMax", 4, 1, 16);
		CRIAR_PLATAFORMA = b.comment("Nos planos espirituais, criar uma pequena área de chegada se nenhum ponto for seguro.").define("criarPlataforma", true);
		PLATAFORMA_NA_TERRA = b.comment("Permitir também na Terra (Overworld) a área de chegada de emergência (padrão: não, usa spawn/último ponto seguro).")
				.define("plataformaNaTerra", false);
		RESGATAR_DO_VOID = b.comment("Se um jogador cair abaixo do mundo em Nosso Lar/Umbral (ou logo após um teleporte), levá-lo ao último ponto seguro.")
				.define("resgatarDoVoid", true);
		GUARDA_POS_TELEPORTE = b.comment("Ticks de vigilância depois de cada teleporte (queda/void).").defineInRange("guardaPosTeleporteTicks", 100, 0, 1200);
		b.pop();

		b.comment("População: limites e densidades de NPCs e Espíritos (PROMPT §11). Valores no formato chave=valor.").push("populacao");
		LIMITE_DIMENSAO = b.comment("Limite de entidades do mod por dimensão (id=quantidade).").defineListAllowEmpty("limitePorDimensao", () -> PADRAO_LIMITE_DIMENSAO,
				() -> "minecraft:overworld=60", ConfigEspiritismo::parValido);
		DENSIDADE_DIMENSAO = b.comment("Multiplicador de densidade por dimensão (0.0 a 4.0). 0 desliga o spawn gradual naquela dimensão.")
				.defineListAllowEmpty("densidadePorDimensao", () -> PADRAO_DENSIDADE, () -> "minecraft:overworld=1.0", ConfigEspiritismo::parValido);
		LIMITE_TIPO = b.comment("Limite por tipo de entidade em cada dimensão (id curto do mod ou namespace:id = quantidade).").defineListAllowEmpty("limitePorTipo",
				() -> PADRAO_LIMITE_TIPO, () -> "socorrista=16", ConfigEspiritismo::parValido);
		DIMENSOES_DO_TIPO = b.comment("Dimensões permitidas por tipo (tipo=dim1|dim2). Tipos não listados podem surgir em qualquer dimensão.")
				.defineListAllowEmpty("dimensoesPermitidas", () -> PADRAO_DIMENSOES_DO_TIPO, () -> "socorrista=mod_espiritismo_minecraft:umbral", ConfigEspiritismo::parValido);
		RAIO_REGIAO = b.comment("Raio (blocos) da 'região' usada no limite regional.").defineInRange("raioRegiao", 32, 8, 128);
		LIMITE_REGIAO = b.comment("Máximo de entidades do mod numa região (evita centenas no mesmo chunk).").defineInRange("limitePorRegiao", 14, 1, 200);
		DISTANCIA_ESPECIAIS = b.comment("Distância mínima (blocos) entre duas entidades 'especiais' do mesmo tipo (mentores, personagens).")
				.defineInRange("distanciaMinimaEspeciais", 24, 0, 256);
		VIDA_TEMPORARIOS = b.comment("Ticks até uma entidade temporária sem dono ser considerada órfã (limpeza).").defineInRange("vidaTemporariosTicks", 6000, 200, 72000);
		DISTANCIA_SIMULACAO = b.comment("Distância (blocos) além da qual NPCs do mod reduzem a IA.").defineInRange("distanciaSimulacao", 64, 16, 256);
		MORADORES_REGISTRADOS = b.comment("Moradores registrados em Nosso Lar (cada um único e sempre o mesmo). Só os próximos do jogador ganham corpo. Se a cidade tiver casas para mais gente, vale o maior.")
				.defineInRange("moradoresRegistrados", 5000, 200, 10000);
		MORADORES_POR_REGIAO = b.comment("Máximo de moradores com corpo em volta de cada jogador em Nosso Lar (multiplicado pela densidade da dimensão; à noite são menos).")
				.defineInRange("moradoresPorRegiao", 60, 0, 120);
		b.pop();

		b.comment("Apresentação e ritmo (o servidor informa; efeitos visuais ficam no cliente).").push("geral");
		PARTICULAS = b.comment("Multiplicador de partículas geradas pelo servidor (0 = nenhuma).").defineInRange("particulas", 1.0, 0.0, 2.0);
		NOMES_VISIVEIS = b.comment("Mostrar nomes sobre NPCs importantes.").define("nomesVisiveis", true);
		FREQUENCIA_EVENTOS = b.comment("Multiplicador da frequência de eventos (sonhos, encontros). 0 desliga.").defineInRange("frequenciaEventos", 1.0, 0.0, 4.0);
		b.pop();
		SPEC = b.build();
	}

	private ConfigEspiritismo() {
	}

	/** Registra o arquivo de configuração de servidor. Chamado por {@link RegistroSeguranca#registrar}. */
	static void registrar() {
		ModList.get().getModContainerById(ModEspiritismoMinecraftMod.MODID).ifPresentOrElse(c -> c.registerConfig(ModConfig.Type.SERVER, SPEC),
				() -> ModEspiritismoMinecraftMod.LOGGER.warn("ConfigEspiritismo: contêiner do mod não encontrado; usando valores padrão."));
	}

	private static boolean parValido(Object o) {
		return o instanceof String s && s.indexOf('=') > 0 && s.indexOf('=') < s.length() - 1;
	}

	private static <T> T ler(Supplier<T> valor, T padrao) {
		try {
			return SPEC.isLoaded() ? valor.get() : padrao;
		} catch (RuntimeException e) {
			return padrao;
		}
	}

	// ================================================================ Teleporte

	public static int raioBuscaTeleporte() {
		return ler(RAIO_BUSCA, 8);
	}

	public static int chunksSincronosTeleporte() {
		return ler(CHUNKS_SINCRONOS, 4);
	}

	public static boolean criarPlataforma() {
		return ler(CRIAR_PLATAFORMA, true);
	}

	public static boolean plataformaNaTerra() {
		return ler(PLATAFORMA_NA_TERRA, false);
	}

	public static boolean resgatarDoVoid() {
		return ler(RESGATAR_DO_VOID, true);
	}

	public static int guardaPosTeleporte() {
		return ler(GUARDA_POS_TELEPORTE, 100);
	}

	// ================================================================ População

	/** Limite de entidades do mod na dimensão (padrão 60 para dimensões não listadas). */
	public static int limiteDimensao(ResourceKey<Level> dim) {
		Integer v = inteiros(ler(LIMITE_DIMENSAO, PADRAO_LIMITE_DIMENSAO)).get(dim.identifier().toString());
		return v != null ? v : 60;
	}

	/** Multiplicador de densidade da dimensão (1.0 se não listada). */
	public static double densidade(ResourceKey<Level> dim) {
		String v = pares(ler(DENSIDADE_DIMENSAO, PADRAO_DENSIDADE)).get(dim.identifier().toString());
		try {
			return v == null ? 1.0 : Math.clamp(Double.parseDouble(v), 0.0, 4.0);
		} catch (NumberFormatException e) {
			return 1.0;
		}
	}

	/** Limite do tipo (id curto do mod, ex. "socorrista", ou "ns:id") por dimensão; {@link Integer#MAX_VALUE} se não houver. */
	public static int limiteTipo(String tipo) {
		Map<String, Integer> m = inteiros(ler(LIMITE_TIPO, PADRAO_LIMITE_TIPO));
		Integer v = m.get(curto(tipo));
		if (v == null)
			v = m.get(tipo);
		return v != null ? v : Integer.MAX_VALUE;
	}

	/** O tipo pode existir nesta dimensão? (regra pura, PROMPT §11.3: nada de entidades exclusivas em dimensões indevidas) */
	public static boolean permitidoNaDimensao(String tipo, ResourceKey<Level> dim) {
		Map<String, String> m = pares(ler(DIMENSOES_DO_TIPO, PADRAO_DIMENSOES_DO_TIPO));
		String v = m.get(curto(tipo));
		if (v == null)
			v = m.get(tipo);
		if (v == null)
			return true;
		String alvo = dim.identifier().toString();
		for (String d : v.split("\\|"))
			if (d.trim().equals(alvo))
				return true;
		return false;
	}

	public static int raioRegiao() {
		return ler(RAIO_REGIAO, 32);
	}

	public static int limiteRegiao() {
		return ler(LIMITE_REGIAO, 14);
	}

	public static int distanciaMinimaEspeciais() {
		return ler(DISTANCIA_ESPECIAIS, 24);
	}

	public static int vidaTemporarios() {
		return ler(VIDA_TEMPORARIOS, 6000);
	}

	public static int distanciaSimulacao() {
		return ler(DISTANCIA_SIMULACAO, 64);
	}

	public static int moradoresRegistrados() {
		return ler(MORADORES_REGISTRADOS, 5000);
	}

	public static int moradoresPorRegiao() {
		return ler(MORADORES_POR_REGIAO, 60);
	}

	public static double particulas() {
		return ler(PARTICULAS, 1.0);
	}

	public static boolean nomesVisiveis() {
		return ler(NOMES_VISIVEIS, true);
	}

	public static double frequenciaEventos() {
		return ler(FREQUENCIA_EVENTOS, 1.0);
	}

	// ================================================================ Gancho único para quem faz spawn

	/** Motivo de recusa de um spawn (ou {@link #OK}). */
	public static final String OK = "ok";

	/**
	 * Decide se UMA entidade do tipo pode surgir em {@code pos} agora: dimensão permitida, densidade &gt; 0, limite da
	 * dimensão, do tipo e da região. Custo limitado: uma consulta por AABB (região) e uma contagem por dimensão
	 * (só entidades do mod). Devolve {@link #OK} ou o motivo (para log/depuração).
	 */
	public static String podeSurgir(ServerLevel level, EntityType<?> tipo, BlockPos pos) {
		Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(tipo);
		String nome = id.toString();
		ResourceKey<Level> dim = level.dimension();
		if (!permitidoNaDimensao(nome, dim))
			return "tipo não permitido nesta dimensão";
		if (densidade(dim) <= 0)
			return "densidade zero nesta dimensão";
		int raio = raioRegiao();
		List<Entity> regiao = level.getEntities((Entity) null, new AABB(pos).inflate(raio), ConfigEspiritismo::doMod);
		if (regiao.size() >= limiteRegiao())
			return "limite da região";
		int mesmoTipo = 0, total = 0;
		for (Entity e : level.getAllEntities()) {
			if (!doMod(e))
				continue;
			total++;
			if (e.getType() == tipo)
				mesmoTipo++;
		}
		if (total >= Math.round(limiteDimensao(dim) * Math.max(densidade(dim), 0.1)))
			return "limite da dimensão";
		if (mesmoTipo >= limiteTipo(nome))
			return "limite do tipo";
		return OK;
	}

	/** Atalho booleano de {@link #podeSurgir}. */
	public static boolean podeSurgirAgora(ServerLevel level, EntityType<?> tipo, BlockPos pos) {
		return OK.equals(podeSurgir(level, tipo, pos));
	}

	/** Entidade registrada pelo mod (namespace mod_espiritismo_minecraft)? */
	public static boolean doMod(Entity e) {
		return e.isAlive() && ModEspiritismoMinecraftMod.MODID.equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace());
	}

	// ================================================================ Utilidades de leitura

	static String curto(String tipo) {
		String pre = ModEspiritismoMinecraftMod.MODID + ":";
		return tipo.startsWith(pre) ? tipo.substring(pre.length()) : tipo;
	}

	static Map<String, String> pares(List<? extends String> lista) {
		if (lista == null || lista.isEmpty())
			return Collections.emptyMap();
		Map<String, String> m = new HashMap<>();
		for (String s : lista) {
			int i = s.indexOf('=');
			if (i > 0)
				m.put(s.substring(0, i).trim().toLowerCase(Locale.ROOT), s.substring(i + 1).trim());
		}
		return m;
	}

	static Map<String, Integer> inteiros(List<? extends String> lista) {
		Map<String, Integer> m = new HashMap<>();
		pares(lista).forEach((k, v) -> {
			try {
				m.put(k, Math.max(0, Integer.parseInt(v)));
			} catch (NumberFormatException ignorado) {
				// entrada inválida: ignorada (vale o padrão)
			}
		});
		return m;
	}
}
