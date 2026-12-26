package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;

import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Nosso Lar posta num lugar do mundo: a origem (centro e altura do chão), os pontos nomeados absolutos e qual peça desenha
 * cada edifício. (Até o traçado v3 esta classe era também a lista de etapas da obra; a cidade v4 não tem etapas: cada
 * chunk nasce pronto, ver {@link Cidade} e {@link GeracaoColonia}.)
 */
public final class PlanoColonia {
	private PlanoColonia() {
	}

	/** Pontos nomeados absolutos (BlockPos.asLong), mais "centro" e a versão do traçado. */
	public static Map<String, Long> pontos(BlockPos origem) {
		Map<String, Long> m = new LinkedHashMap<>();
		LayoutColonia.pontosRelativos().forEach((k, v) -> m.put(k, origem.offset(v).asLong()));
		m.put("colonia_versao", (long) LayoutColonia.VERSAO);
		return m;
	}

	/** Altura do chão da cidade: média do terreno natural (do gerador, sem árvores) numa grade sobre o disco. */
	public static int alturaDaCidade(ServerLevel level, int cx, int cz) {
		var fonte = level.getChunkSource();
		long soma = 0;
		int n = 0;
		int passo = LayoutColonia.R_PLANO / 4;
		for (int i = -4; i <= 4; i++)
			for (int k = -4; k <= 4; k++) {
				if (i * i + k * k > 16)
					continue;
				int x = cx + i * passo, z = cz + k * passo;
				soma += fonte.getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level, fonte.randomState()) - 1;
				n++;
			}
		int g = (int) Math.round((double) soma / Math.max(1, n));
		int minimo = Math.max(level.getMinY() + 10, level.getSeaLevel() + 2);
		return Math.clamp(g, minimo, Math.max(minimo, level.getMaxY() - Cidade.Y1 + 14));
	}

	/**
	 * Testes: constrói só o edifício {@code e} (com um chão de gramado por baixo, margem de 6) num lote cuja origem
	 * foi deslocada para ele cair onde se quer. Devolve o lote, pronto para {@link Lote#executarTudo}.
	 */
	public static Lote construirSolto(BlockPos onde, Edificio e, Set<Long> plantas) {
		Lote l = new Lote(onde.offset(-e.cx(), 0, -e.cz()), null);
		l.registrarPlantas(plantas);
		for (int x = e.x0() - 6; x <= e.x1() + 6; x++)
			for (int z = e.z0() - 6; z <= e.z1() + 6; z++)
				l.coluna(l.origem().getX() + x, l.origem().getZ() + z, l.origem().getY(), Pecas.GRAMA);
		construirEdificio(l, e);
		return l;
	}

	static void construirEdificio(Lote l, Edificio e) {
		switch (e.tipo()) {
			case GOVERNADORIA -> PecasCentro.governadoria(l, e);
			case CAMARAS, MINISTERIO -> PecasMinisterios.ministerio(l, e);
			case HOSPITAL -> PecasServicos.hospital(l, e);
			case BIBLIOTECA -> PecasServicos.biblioteca(l, e);
			case ESCOLA -> PecasServicos.escola(l, e);
			case AUDITORIO -> PecasServicos.auditorio(l, e);
			case JARDIM -> PecasServicos.jardins(l, e);
			case CAMPO_MUSICA -> PecasServicos.campoDaMusica(l, e);
			case TORRE -> PecasServicos.torre(l, e);
			case OFICINAS -> PecasServicos.oficinas(l, e);
			case POSTO -> PecasServicos.posto(l, e);
			case RESERVATORIO -> PecasServicos.reservatorio(l, e);
			case MIRANTE -> Pecas.mirante(l, l.origem().offset(e.cx() + 2, 0, e.cz()));
			case ESTACAO -> PecasBairros.estacao(l, e);
			case CASA -> PecasBairros.casa(l, e);
			case PREDIO -> PecasBairros.predio(l, e);
			case PRACINHA -> PecasBairros.pracinha(l, e);
			case PAVILHAO -> PecasParques.pavilhao(l, e);
			case GLICINIAS -> PecasParques.glicinias(l, e);
			case CASCATA -> PecasParques.cascata(l, e);
			case MIRANTE_TERRA -> PecasParques.miranteDaTerra(l, e);
		}
		AparelhosColonia.desenhar(l, e);
	}
}
