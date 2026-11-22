package net.mcreator.modespiritismominecraft.espiritismo.npc.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.client.ConfigMediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.HashMap;

/**
 * Nomes visíveis sobre NPCs (PROMPT V3 §18), usados pelos renderizadores das áreas npc e populacao:
 * <ul>
 * <li>nome na 1ª linha e título/função discreto na 2ª (opcional);</li>
 * <li>some além da distância configurada (padrão 24 blocos) e sem linha de visão (não atravessa paredes);</li>
 * <li>cor discreta por categoria; NPCs comuns ocultáveis ({@code /espiritismo_visual nomes importantes|todos|nenhum});</li>
 * <li>só aparece se o jogador PERCEBE a entidade (Espíritos sem vidência não revelam o nome — §8);</li>
 * <li>nunca rotula quem sofre (sofredores/obsessores não têm placa: não se expõe a condição de ninguém — §6.1).</li>
 * </ul>
 * O texto vem de dados sincronizados (nome personalizado/perfil/tipo da entidade), então é igual para todos.
 */
public final class NomesNpc {
	/** Categoria visual (cor discreta). */
	public enum Categoria {
		HISTORICO(ChatFormatting.YELLOW), BENFEITOR(ChatFormatting.AQUA), TRABALHADOR(ChatFormatting.WHITE), COMUM(ChatFormatting.GRAY);

		public final ChatFormatting cor;

		Categoria(ChatFormatting cor) {
			this.cor = cor;
		}
	}

	private static final Map<Integer, long[]> VISAO = new HashMap<>();

	private NomesNpc() {
	}

	/** Regra pura de exibição (testável): modo da configuração, importância e distância. */
	public static boolean regra(ConfigMediunidade.Nomes modo, boolean importante, double distSq, int distanciaMax) {
		return ConfigMediunidade.mostrarNome(modo, importante, distSq, distanciaMax);
	}

	/** Mostrar o nome desta entidade agora? */
	public static boolean mostrar(Entity e, double distSq, boolean importante) {
		if (!regra(ConfigMediunidade.nomes(), importante, distSq, ConfigMediunidade.distanciaNomes()))
			return false;
		if (!Mediunidade.PERCEBIDO_LOCALMENTE.test(e))
			return false;
		return linhaDeVisao(e);
	}

	/** Linha de visão do jogador local até a entidade, recalculada no máximo a cada 10 ticks por entidade. */
	private static boolean linhaDeVisao(Entity e) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null)
			return false;
		long agora = mc.level.getGameTime();
		long[] c = VISAO.get(e.getId());
		if (c != null && agora - c[0] < 10 && agora >= c[0])
			return c[1] != 0;
		boolean ve = mc.player.hasLineOfSight(e);
		if (VISAO.size() > 512)
			VISAO.clear();
		VISAO.put(e.getId(), new long[]{agora, ve ? 1 : 0});
		return ve;
	}

	public static Component nome(String nome, Categoria cat) {
		return Component.literal(nome).withStyle(cat.cor);
	}

	/**
	 * Completa o estado de renderização depois do {@code super.extractRenderState}: função na 2ª linha e nome que não
	 * atravessa paredes ("discreto").
	 */
	public static void completar(EntityRenderState state, @Nullable String funcao) {
		if (state.nameTag == null) {
			state.scoreText = null;
			return;
		}
		state.isDiscrete = true;
		state.scoreText = funcao != null && !funcao.isEmpty() && ConfigMediunidade.funcao() ? Component.literal(funcao).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC) : null;
	}
}
