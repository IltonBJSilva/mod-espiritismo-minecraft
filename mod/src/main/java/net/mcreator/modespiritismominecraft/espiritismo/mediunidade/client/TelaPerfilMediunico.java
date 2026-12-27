package net.mcreator.modespiritismominecraft.espiritismo.mediunidade.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.RegistroMediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.PerfilMediunico;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;

import java.util.List;
import java.util.ArrayList;

/**
 * Tela de perfil de nascimento (PROMPT V3 §9). Duas formas, explicadas na própria tela:
 * <ul>
 * <li><b>Deixar a vida decidir</b> (recomendado): sorteio determinístico, sem reroll;</li>
 * <li><b>Escolher</b>: opção de acessibilidade/estilo de jogo.</li>
 * </ul>
 * A escolha vale uma vez (o servidor valida). Fechar a tela não decide nada: dá para escolher depois com
 * {@code /espiritismo_mediunidade perfil}. Explica que mediunidade é faculdade, não prêmio moral.
 */
public class TelaPerfilMediunico extends Screen {
	private static boolean pendente = false;
	private List<FormattedCharSequence> linhas = List.of();

	public TelaPerfilMediunico() {
		super(Component.literal("Como começa a sua jornada?"));
	}

	/** Pedido do servidor: abre já, ou assim que nenhuma outra tela estiver aberta. */
	public static void pedirAbertura() {
		pendente = true;
		tentarAbrirPendente();
	}

	static void tentarAbrirPendente() {
		Minecraft mc = Minecraft.getInstance();
		if (pendente && mc.screen == null && mc.player != null) {
			pendente = false;
			mc.setScreen(new TelaPerfilMediunico());
		}
	}

	@Override
	protected void init() {
		String texto = "Todos sentem, em algum grau, a influência dos Espíritos; chamam-se médiuns os que têm essa faculdade de forma ostensiva (LM, cap. XIV). "
				+ "Mediunidade não é prêmio nem prova de elevação: sem ela você faz tudo no jogo pelo estudo, pela caridade e pela prece. A escolha vale uma vez.";
		linhas = this.font.split(Component.literal(texto), Math.min(340, this.width - 40));
		int largura = 240;
		int x = (this.width - largura) / 2;
		int y = this.height / 2 - 46;
		this.addRenderableWidget(Button.builder(Component.literal("Deixar a vida decidir (recomendado)"), b -> escolher(-1)).bounds(x, y, largura, 20)
				.tooltip(Tooltip.create(Component.literal("Um sorteio fixo para você neste mundo: a maioria nasce sem mediunidade ostensiva. Não dá para sortear de novo."))).build());
		y += 28;
		for (PerfilMediunico p : PerfilMediunico.values()) {
			this.addRenderableWidget(Button.builder(Component.literal(p.nome), b -> escolher(p.ordinal())).bounds(x, y, largura, 18).tooltip(Tooltip.create(Component.literal(dica(p)))).build());
			y += 19;
		}
		this.addRenderableWidget(Button.builder(Component.literal("Decidir depois"), b -> this.onClose()).bounds(x + 70, y + 4, 100, 18).build());
	}

	private static String dica(PerfilMediunico p) {
		StringBuilder sb = new StringBuilder(p.descricao);
		List<String> nomes = new ArrayList<>();
		for (Faculdade f : p.faculdades())
			nomes.add(f.nome + " (" + f.referencia + ")");
		if (!nomes.isEmpty())
			sb.append("\nFaculdades: ").append(String.join("; ", nomes));
		sb.append("\nEscolha manual: opção de estilo de jogo/acessibilidade.");
		return sb.toString();
	}

	private void escolher(int opcao) {
		ClientPacketDistributor.sendToServer(new RegistroMediunidade.EscolherPerfil(opcao));
		this.onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		int y = this.height / 2 - 58 - linhas.size() * 10;
		g.centeredText(this.font, this.title, this.width / 2, y - 13, 0xFFFFD86B);
		for (FormattedCharSequence l : linhas) {
			g.text(this.font, l, (this.width - this.font.width(l)) / 2, y, 0xFFDDDDDD, true);
			y += 10;
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
