package net.mcreator.modespiritismominecraft.espiritismo.client;

import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.resources.Identifier;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.minecraft.core.BlockPos;
import net.mcreator.modespiritismominecraft.espiritismo.ClasseEspiritual;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

/** Desenha a Barra de Moralidade no canto superior esquerdo da tela. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class MoralidadeHud {
	private static final int LARGURA = 82;

	private MoralidadeHud() {
	}

	@SubscribeEvent
	public static void registrar(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.EFFECTS, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "moralidade"), MoralidadeHud::desenhar);
	}

	private static void desenhar(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.options.hideGui || player.isSpectator())
			return;

		int valor = Moralidade.get(player);
		int x = 6, y = 6;
		int preenchido = LARGURA * valor / Moralidade.MAX;

		g.text(mc.font, "Moralidade: " + Moralidade.descricao(valor), x, y, 0xFFFFFFFF, true);
		y += 11;
		g.fill(x - 1, y - 1, x + LARGURA + 1, y + 6, 0xA0000000);
		g.fill(x, y, x + preenchido, y + 5, cor(valor));

		y += 10;
		ClasseEspiritual classe = Moralidade.classe(player);
		if (classe != ClasseEspiritual.NENHUMA) {
			int energia = Moralidade.energia(player);
			g.text(mc.font, classe.nome + " · Energia " + energia, x, y, 0xFFFFE9A8, true);
			y += 11;
			g.fill(x - 1, y - 1, x + LARGURA + 1, y + 4, 0xA0000000);
			g.fill(x, y, x + LARGURA * energia / Moralidade.ENERGIA_MAX, y + 3, energia >= classe.custo ? 0xFFFFD24A : 0xFF8A7A4A);
			y += 8;
		}

		int vintens = net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira.saldo(player);
		if (vintens > 0) {
			g.pose().pushMatrix();
			g.pose().translate(x - 1, y - 1);
			g.pose().scale(0.6F, 0.6F);
			g.fakeItem(new net.minecraft.world.item.ItemStack(net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio.VINTEM.get()), 0, 0);
			g.pose().popMatrix();
			g.text(mc.font, net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira.nome(vintens), x + 11, y, 0xFFF0D48A, true);
			y += 11;
		}
		// Objetivo atual da Jornada Espiritual (tutorial)
		int etapa = Jornada.etapa(player);
		if (etapa < Jornada.CONCLUIDA) {
			g.text(mc.font, "✦ " + Jornada.objetivo(etapa), x, y, 0xFFFFF27A, true);
			y += 10;
		}
		// Missão escolhida na Central de Jornadas (tecla K)
		String seguindo = net.mcreator.modespiritismominecraft.espiritismo.jornadas.client.ClienteJornadas.seguindo;
		if (!seguindo.isEmpty() && etapa >= Jornada.CONCLUIDA) {
			g.text(mc.font, "✦ " + seguindo, x, y, 0xFFFFF27A, true);
			y += 10;
		}
		// "GPS": seta e distância até o objetivo (tutorial ou Bússola Espiritual)
		BlockPos alvo = Objetivo.get(player);
		if (alvo != null)
			// A seta oscila quando o jogador está perturbado (área umbral).
			g.text(mc.font, net.mcreator.modespiritismominecraft.espiritismo.dimensao.client.EfeitosPerturbacao.seta(player, alvo) + " "
					+ net.mcreator.modespiritismominecraft.espiritismo.dimensao.client.EfeitosPerturbacao.distancia(player, alvo) + " m", x, y, 0xFF7FE5FF, true);
	}

	/** Roxo (perturbada) → cinza (neutra) → azul-claro (elevada). */
	private static int cor(int valor) {
		if (valor >= Moralidade.ALTA)
			return 0xFF7FE5FF;
		if (valor >= 60)
			return 0xFF5FB4E8;
		if (valor > 40)
			return 0xFFC8C8C8;
		if (valor > Moralidade.BAIXA)
			return 0xFFB07AD6;
		return 0xFF6A2C91;
	}
}
