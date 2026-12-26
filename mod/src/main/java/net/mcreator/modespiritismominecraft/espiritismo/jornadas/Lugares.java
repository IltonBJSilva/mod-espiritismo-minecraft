package net.mcreator.modespiritismominecraft.espiritismo.jornadas;

import com.mojang.datafixers.util.Pair;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.ConstrucoesUmbral;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Escudos;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.ConfigUmbral2;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regiao;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regioes;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.ValeSombras;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Catálogo dos lugares que o jogador pode encontrar (só os que JÁ existem no mundo) e como chegar a cada um.
 * A descoberta fica em {@link DadosNarrativa}: marca {@code lugar:<id>}; o local achado pela busca, em
 * {@code lugarpos:<id>}. Nada aqui teleporta: a central mostra o caminho e a seta do HUD aponta.
 */
public final class Lugares {
	private Lugares() {
	}

	public enum Plano {
		TERRA("Terra", "Volte à Terra: em Nosso Lar, use o atril do Ministério do Auxílio para reencarnar."),
		NOSSO_LAR("Nosso Lar", "Fica no plano espiritual. Chega-se depois do desencarne, com o acolhimento, ou em visita durante o sono. Não há pressa."),
		UMBRAL("Umbral", "Fica no plano espiritual. Não é um lugar para buscar o sofrimento: quem está estável em Nosso Lar pode sair acompanhado de um mensageiro.");

		public final String nome, comoChegar;

		Plano(String nome, String comoChegar) {
			this.nome = nome;
			this.comoChegar = comoChegar;
		}

		public static Plano de(Level l) {
			return l.dimension() == Planos.NOSSO_LAR ? NOSSO_LAR : l.dimension() == Planos.UMBRAL ? UMBRAL : TERRA;
		}
	}

	/** {@code alvo}: Terra = id da estrutura ou "#tag"; Nosso Lar = local da colônia; Umbral = "posto", "transitoria", "avancado" ou nome da {@link Regiao}. */
	public record Lugar(String id, String nome, Plano plano, String alvo, String comoChegar) {
		public String marca() {
			return "lugar:" + id;
		}
	}

	public static final Map<String, Lugar> TODOS = new LinkedHashMap<>();
	private static final int RAIO_BUSCA = 100, RECARGA_BUSCA = 100;

	private static void l(String id, String nome, Plano plano, String alvo, String comoChegar) {
		TODOS.put(id, new Lugar(id, nome, plano, alvo, comoChegar));
	}

	static {
		String siga = "Clique em Seguir: a seta no canto da tela mostra a direção e a distância.";
		l("centro", "Centro Espírita", Plano.TERRA, "#centros_espiritas", siga + " A Bússola Espiritual também aponta o mais próximo.");
		l("casa_kardec", "Casa de Allan Kardec", Plano.TERRA, "casa_kardec", siga + " É uma casa imaginada, inspirada na Paris da época. O gabinete fica no andar de cima.");
		l("casa_chico", "Casa de Chico Xavier", Plano.TERRA, "casa_chico", siga);
		l("mansao", "Mansão do Caminho", Plano.TERRA, "mansao_do_caminho", siga);
		l("auditorio", "Auditório de palestras", Plano.TERRA, "auditorio_haroldo", siga);
		l("colegio", "Colégio Allan Kardec, de Sacramento", Plano.TERRA, "colegio_allan_kardec", siga + " Fica em campos e bosques.");
		l("pedro_leopoldo", "Casa simples de Pedro Leopoldo", Plano.TERRA, "casa_pedro_leopoldo", siga + " Fica em campos e savanas.");
		l("consultorio", "Consultório dos pobres", Plano.TERRA, "consultorio_dos_pobres", siga + " Fica em campos e bosques.");
		l("horta", "Horta comunitária", Plano.TERRA, "horta_comunitaria", siga + " Fica em campos abertos.");
		l("gruta", "Gruta da Prece", Plano.TERRA, "gruta_da_prece", siga + " Fica em bosques e campos.");
		l("cidade", "Cidade", Plano.TERRA, "#cidades", siga + " Terrenos planos têm mais cidades.");
		l("vila", "Vila grande", Plano.TERRA, "#vilas_grandes", siga);
		String met = siga + " Fica nas cidades grandes; as estradas asfaltadas ligam umas às outras.";
		// Primeiro os prédios, depois a cidade: quem está na porta de um deles está também na cidade.
		l("met_centro", "Centro Espírita da cidade grande", Plano.TERRA, "metro:CENTRO_URBANO", met);
		l("met_federacao", "Sede da federação espírita", Plano.TERRA, "metro:FEDERACAO", siga + " Só existe nas metrópoles, as maiores cidades.");
		l("met_livraria", "Livraria espírita", Plano.TERRA, "metro:LIVRARIA_ESPIRITA", met);
		l("met_sopa", "Casa da Sopa", Plano.TERRA, "metro:CASA_DA_SOPA", met);
		l("met_idosos", "Lar de Idosos", Plano.TERRA, "metro:LAR_DE_IDOSOS", met);
		l("met_creche", "Creche", Plano.TERRA, "metro:CRECHE", met);
		l("met_biblioteca", "Biblioteca central", Plano.TERRA, "metro:BIBLIOTECA_CENTRAL", met);
		l("met_hospital", "Hospital geral", Plano.TERRA, "metro:HOSPITAL_GERAL", met);
		l("met_rodoviaria", "Rodoviária", Plano.TERRA, "metro:RODOVIARIA", met);
		l("metropole", "Cidade grande", Plano.TERRA, "metro:", siga + " O comando /cidades lista as mais próximas.");

		String nl = "Em Nosso Lar, clique em Seguir ou vá de aeróbus (atril das estações).";
		l("nl_chegada", "Câmaras de Retificação", Plano.NOSSO_LAR, "camaras_retificacao", "É onde você desperta ao chegar a Nosso Lar.");
		l("nl_auxilio", "Ministério do Auxílio", Plano.NOSSO_LAR, "auxilio_entrada", nl);
		l("nl_hospital", "Hospital Central", Plano.NOSSO_LAR, "hospital", nl);
		l("nl_regeneracao", "Ministério da Regeneração", Plano.NOSSO_LAR, "regeneracao", nl);
		l("nl_comunicacao", "Ministério da Comunicação", Plano.NOSSO_LAR, "comunicacao", nl);
		l("nl_esclarecimento", "Ministério do Esclarecimento", Plano.NOSSO_LAR, "esclarecimento", nl);
		l("nl_elevacao", "Ministério da Elevação", Plano.NOSSO_LAR, "elevacao", nl);
		l("nl_uniao", "Ministério da União Divina", Plano.NOSSO_LAR, "uniao_divina", nl);
		l("nl_governadoria", "Governadoria", Plano.NOSSO_LAR, "governadoria", nl + " Fica no centro da praça.");
		l("nl_biblioteca", "Biblioteca de Nosso Lar", Plano.NOSSO_LAR, "biblioteca", nl);
		l("nl_musica", "Campo da Música", Plano.NOSSO_LAR, "campo_da_musica", nl);
		l("nl_bosque", "Bosque das Águas", Plano.NOSSO_LAR, "bosque", nl);
		l("nl_oficinas", "Oficinas", Plano.NOSSO_LAR, "oficinas", nl);
		l("nl_aerobus", "Estação do aeróbus", Plano.NOSSO_LAR, "estacao_aerobus", "Clique em Seguir. Há estações por toda a colônia: clique no atril para escolher o destino.");
		l("nl_residencias", "Residências", Plano.NOSSO_LAR, "residencias", nl);

		l("nl_mirante_terra", "Mirante da Terra", Plano.NOSSO_LAR, "mirante_terra", nl + " Desça na estação Mirante da Terra, perto do Portão Sul, e suba até o terraço: a Terra aparece ao sul.");

		l("umb_posto", "Posto de Socorro", Plano.UMBRAL, "posto", "No Umbral, siga o farol ou use a tecla de pedir ajuda.");
		l("umb_transitoria", "Casa Transitória", Plano.UMBRAL, "transitoria", "Abrigo redondo com faixas de luz no chão. No Umbral, clique em Seguir ou use o quadro de rotas do Posto de Socorro.");
		l("umb_avancado", "Posto avançado", Plano.UMBRAL, "avancado", "Refúgio pequeno, com farol. No Umbral, clique em Seguir ou siga os postes de lanterna que saem do Posto de Socorro.");
		l("umb_vale", "Trilha do Desfiladeiro", Plano.UMBRAL, "DESFILADEIRO", "No Umbral, siga a Trilha das Lanternas Azuis. O tema é sensível: ir é opcional.");
		l("umb_colonia", "Colônia de Recuperação", Plano.UMBRAL, "COLONIA", "Chega-se com a Caravana de socorro. É opcional.");
	}

	public static Lugar get(String id) {
		return TODOS.get(id);
	}

	/** Lugares de tema sensível somem da central se o servidor os desligou ou se o jogador preferiu ocultá-los. */
	public static boolean visivel(Player p, Lugar l) {
		if (l == null || !l.id().equals("umb_vale") && !l.id().equals("umb_colonia"))
			return true;
		return ConfigUmbral2.valeHabilitado() && !(p instanceof ServerPlayer sp && ValeSombras.oculto(sp));
	}

	public static boolean descoberto(Player p, String id) {
		return DadosNarrativa.tem(p, "lugar:" + id);
	}

	// ---------------------------------------------------------------- Chegada

	/** Lugar do catálogo em que o jogador está agora, ou null. */
	public static Lugar atual(Player p) {
		if (!(p.level() instanceof ServerLevel level))
			return null;
		Plano plano = Plano.de(level);
		if (plano == Plano.TERRA) {
			if (level != level.getServer().overworld())
				return null;
			BlockPos tutorial = Jornada.centro(level);
			if (tutorial != null && perto(p, tutorial, 12))
				return get("centro");
			var metro = Metropoles.em(level, p.blockPosition());
			var lote = metro == null ? null : Urbanismo.de(metro).lotePerto(p.getBlockX(), p.getBlockZ());
			for (Lugar l : TODOS.values())
				if (l.alvo().startsWith("metro:")) {
					if (metro != null && (l.alvo().equals("metro:") || lote != null && lote.modelo().name().equals(l.alvo().substring(6))))
						return l;
				} else if (l.plano() == plano && level.structureManager().getStructureWithPieceAt(p.blockPosition(), h -> corresponde(h, l.alvo())).isValid())
					return l;
			return null;
		}
		for (Lugar l : TODOS.values()) {
			if (l.plano() != plano)
				continue;
			if (plano == Plano.UMBRAL && doPosto(l)) {
				var e = Escudos.em(level, p.position());
				if (e != null && (l.alvo().equals("avancado") ? e.tamanho() < ConstrucoesUmbral.T_CASTELO : e.indice() == (l.alvo().equals("posto") ? 0 : ConstrucoesUmbral.TRANSITORIA)))
					return l;
				if (!l.alvo().equals("posto"))
					continue;
			} else if (plano == Plano.UMBRAL) {
				Regiao r = Regioes.atual(p);
				if (r != null && r.name().equals(l.alvo()))
					return l;
				continue;
			}
			BlockPos b = plano == Plano.UMBRAL ? Planos.ponto(level, "posto_porta") : ColoniaApi.local(level, l.alvo());
			if (b != null && perto(p, b, plano == Plano.UMBRAL ? 20 : 14))
				return l;
		}
		return null;
	}

	/** Lugar do Umbral que é um posto de socorro (e não uma {@link Regiao}). */
	public static boolean doPosto(Lugar l) {
		return l.alvo().equals("posto") || l.alvo().equals("transitoria") || l.alvo().equals("avancado");
	}

	/** Entrada do posto se ele já existe; senão, o lugar planejado (a construção começa quando alguém se aproxima). */
	private static BlockPos posto(ServerLevel level, Lugar l, BlockPos de) {
		BlockPos melhor = null;
		for (var pl : ConstrucoesUmbral.planejar(level.getSeed())) {
			if (l.alvo().equals("transitoria") ? pl.indice() != ConstrucoesUmbral.TRANSITORIA : pl.tamanho() >= ConstrucoesUmbral.T_CASTELO)
				continue;
			BlockPos b = ConstrucoesUmbral.ponto(level, pl.indice(), "_porta");
			if (b == null)
				b = new BlockPos(pl.x(), level.getSeaLevel() + 2, pl.z());
			if (melhor == null || plana(b, de) < plana(melhor, de))
				melhor = b;
		}
		return melhor;
	}

	private static double plana(BlockPos a, BlockPos b) {
		return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
	}

	private static boolean perto(Player p, BlockPos b, int raio) {
		double dx = b.getX() + 0.5 - p.getX(), dz = b.getZ() + 0.5 - p.getZ();
		return dx * dx + dz * dz <= raio * raio && Math.abs(b.getY() - p.getY()) < 24;
	}

	private static Identifier mod(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	private static boolean corresponde(Holder<Structure> h, String alvo) {
		return alvo.startsWith("#") ? h.is(TagKey.create(Registries.STRUCTURE, mod(alvo.substring(1)))) : h.is(mod(alvo));
	}

	// ---------------------------------------------------------------- Caminho

	/**
	 * Posição do lugar, se o jogador estiver no mesmo plano. Na Terra usa o que já foi achado antes; senão procura
	 * (operação cara, por isso com recarga) e guarda. Devolve null se não achou.
	 */
	public static BlockPos localizar(ServerPlayer p, Lugar l) {
		ServerLevel level = p.level();
		if (Plano.de(level) != l.plano())
			return null;
		if (l.plano() == Plano.NOSSO_LAR)
			return ColoniaApi.local(level, l.alvo());
		if (l.plano() == Plano.UMBRAL) {
			if (l.alvo().equals("posto"))
				return Planos.ponto(level, "posto_porta");
			if (doPosto(l))
				return posto(level, l, p.blockPosition());
			return visivel(p, l) && Regioes.valeAtivo(level) ? Regioes.layout(level).entrada() : null;
		}
		if (level != level.getServer().overworld())
			return null;
		if (l.id().equals("centro") && Jornada.centro(level) != null)
			return Jornada.centro(level);
		if (l.alvo().equals("metro:")) {
			var c = Metropoles.perto(level, p.blockPosition());
			return c.isEmpty() ? null : Metropoles.entrada(level, c.get(0), p.blockPosition());
		}
		if (l.alvo().startsWith("metro:"))
			return Metropoles.predio(level, Modelo.valueOf(l.alvo().substring(6)), p.blockPosition());
		long guardado = DadosNarrativa.valor(p, "lugarpos:" + l.id(), Long.MIN_VALUE);
		if (guardado != Long.MIN_VALUE)
			return BlockPos.of(guardado);
		if (!Moralidade.pronto(p, "lugar_busca", RECARGA_BUSCA))
			return null;
		BlockPos achado = procurar(level, l.alvo(), p.blockPosition());
		if (achado != null)
			DadosNarrativa.definir(p, "lugarpos:" + l.id(), achado.asLong());
		return achado;
	}

	private static BlockPos procurar(ServerLevel level, String alvo, BlockPos de) {
		if (alvo.startsWith("#"))
			return level.findNearestMapStructure(TagKey.create(Registries.STRUCTURE, mod(alvo.substring(1))), de, RAIO_BUSCA, false);
		var h = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(ResourceKey.create(Registries.STRUCTURE, mod(alvo)));
		if (h.isEmpty() || !level.getServer().getWorldGenSettings().options().generateStructures())
			return null;
		Pair<BlockPos, Holder<Structure>> r = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(h.get()), de, RAIO_BUSCA, false);
		return r == null ? null : r.getFirst();
	}
}
