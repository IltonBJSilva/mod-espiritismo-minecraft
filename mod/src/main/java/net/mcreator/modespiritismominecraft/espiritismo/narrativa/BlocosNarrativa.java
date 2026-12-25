package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.itens.ItensApi;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Blocos da área "narrativa": quadro de avisos (agenda) e caixa de doações (campanha cooperativa). */
public final class BlocosNarrativa {
	private BlocosNarrativa() {
	}

	/** Quadro de avisos: clicar mostra a agenda comunitária (§17.1 "quadro de palestras", §19.5). */
	public static class QuadroAvisosBlock extends BlocoOrientado {
		public QuadroAvisosBlock(BlockBehaviour.Properties p, VoxelShape forma) {
			super(p, forma);
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (!level.isClientSide() && Moralidade.pronto(player, "quadro_avisos", 40))
				Agenda.mostrar(player);
			return InteractionResult.SUCCESS;
		}
	}

	/**
	 * Caixa de doações (§17.2) e campanha cooperativa (§19.9): qualquer jogador deixa itens de doação (sopa fraterna,
	 * agasalho, cesta básica). As doações de TODOS somam numa campanha do servidor; ao atingir {@link #META}, a campanha
	 * é concluída, todos os que contribuíram são avisados e uma nova começa. Não há nomes nem ranking: a caixa só mostra
	 * o total e quantas pessoas participaram.
	 */
	public static class CaixaDoacoesBlock extends BlocoOrientado {
		public static final int META = 12;

		public CaixaDoacoesBlock(BlockBehaviour.Properties p, VoxelShape forma) {
			super(p, forma);
		}

		private static ServerLevel base(ServerLevel l) {
			return l.getServer().overworld();
		}

		public static Map<String, Long> campanha(ServerLevel l) {
			return base(l).getData(RegistroNarrativa.CAMPANHA);
		}

		public static long total(ServerLevel l) {
			return campanha(l).getOrDefault("total", 0L);
		}

		public static int participantes(ServerLevel l) {
			int n = 0;
			for (String k : campanha(l).keySet())
				if (k.startsWith("c:"))
					n++;
			return n;
		}

		/**
		 * Registra uma doação do jogador. Devolve true se esta doação concluiu a campanha.
		 * A moralidade segue a regra discreta que já existe (caridade oculta, com recarga) — o que a caixa acrescenta
		 * é o resultado COLETIVO.
		 */
		public static boolean doar(ServerLevel l, Player p, int valor) {
			Map<String, Long> c = new HashMap<>(campanha(l));
			long total = c.getOrDefault("total", 0L) + 1;
			c.put("total", total);
			c.merge("c:" + p.getUUID(), 1L, Long::sum);
			DadosNarrativa.somar(p, "doacoes", 1);
			if (valor > 0 && Moralidade.pronto(p, "doacao_caixa", 600))
				Moralidade.caridadeOculta(p, Math.max(1, valor / 2));
			boolean concluiu = total >= META;
			if (concluiu) {
				int pessoas = 0;
				for (String k : c.keySet())
					if (k.startsWith("c:"))
						pessoas++;
				long numero = c.getOrDefault("numero", 0L) + 1;
				String texto = "✦ Campanha fraterna nº " + numero + " concluída: " + total + " doações de " + pessoas + (pessoas == 1 ? " pessoa" : " pessoas")
						+ " seguem para quem precisa. Ninguém saberá quem deu o quê, e é assim que deve ser.";
				premiar(p, texto);
				for (String k : c.keySet()) {
					if (!k.startsWith("c:"))
						continue;
					ServerPlayer sp = l.getServer().getPlayerList().getPlayer(UUID.fromString(k.substring(2)));
					if (sp != null && sp != p)
						premiar(sp, texto);
				}
				c = new HashMap<>();
				c.put("numero", numero);
			}
			base(l).setData(RegistroNarrativa.CAMPANHA, c);
			return concluiu;
		}

		private static void premiar(Player p, String texto) {
			DadosNarrativa.somar(p, "campanhas", 1);
			Jornada.conquista(p, "campanha_fraterna");
			p.sendSystemMessage(Component.literal(texto).withStyle(ChatFormatting.GOLD));
		}

		@Override
		protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
			if (!ItensApi.ehDoacao(stack))
				return InteractionResult.TRY_WITH_EMPTY_HAND;
			if (!(level instanceof ServerLevel l))
				return InteractionResult.SUCCESS;
			int valor = ItensApi.valorDoacao(stack);
			if (!player.isCreative())
				stack.shrink(1);
			l.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 1F, 1F);
			l.sendParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 2, 0.2, 0.1, 0.2, 0);
			if (!doar(l, player, valor))
				player.sendOverlayMessage(Component.literal("Doação recebida. Campanha: " + total(l) + " de " + META + ".").withStyle(ChatFormatting.GREEN));
			return InteractionResult.SUCCESS;
		}

		@Override
		protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
			if (level instanceof ServerLevel l && Moralidade.pronto(player, "caixa_doacoes", 40)) {
				player.sendSystemMessage(Component.literal("Caixa de doações — campanha fraterna: " + total(l) + " de " + META + " doações, de " + participantes(l)
						+ " pessoa(s). Deixe aqui sopa fraterna, pão caseiro, cesta básica, agasalho ou kit de higiene. A caixa não guarda nomes.").withStyle(ChatFormatting.YELLOW));
				if (Moralidade.pronto(player, "dica_caixa", 24000))
					player.sendSystemMessage(Component.literal("A caridade discreta não espera retorno (O Evangelho segundo o Espiritismo, cap. XIII). Aqui todos somam: o resultado é de todos.")
							.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			}
			return InteractionResult.SUCCESS;
		}
	}
}
