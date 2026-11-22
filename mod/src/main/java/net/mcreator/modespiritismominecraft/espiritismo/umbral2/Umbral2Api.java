package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;

/**
 * API pública do Umbral 2.0 para outras áreas (consultas sem efeitos colaterais, exceto onde indicado).
 * Ganchos sugeridos estão no INTEGRACAO.md.
 */
public final class Umbral2Api {
	private Umbral2Api() {
	}

	/** Região do Umbral 2.0 na posição ({@code null} fora do Umbral). */
	public static Regiao regiao(Level level, BlockPos pos) {
		return Regioes.regiaoEm(level, pos);
	}

	/** Zona de amparo do Umbral 2.0 (Mirante da Legião, Colônia de Recuperação): conta como "perto de um posto". */
	public static boolean emAmparo(Level level, BlockPos pos) {
		Regiao r = Regioes.regiaoEm(level, pos);
		return r != null && r.amparo();
	}

	/** O jogador está em tratamento na Colônia (socorristas comuns não devem abordá-lo). */
	public static boolean emTratamento(ServerPlayer p) {
		return Hospital.emTratamento(p);
	}

	/** Maior necessidade subjetiva (0–100) do jogador. */
	public static int maiorNecessidade(Player p) {
		return Necessidades.get(p).maior();
	}

	/** Convite da missão "Aprendiz da caravana" (para o orientador de um posto avançado). Respeita aviso e opções. */
	public static void convidarAprendiz(ServerPlayer p) {
		ValeSombras.convidar(p);
	}

	/** O Vale dos Suicidas está habilitado neste servidor? */
	public static boolean valeHabilitado() {
		return ConfigUmbral2.valeHabilitado();
	}
}
