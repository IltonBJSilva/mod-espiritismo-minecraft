package net.mcreator.modespiritismominecraft.espiritismo.depuracao.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.PacotesDev;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Menu da Ferramenta do Desenvolvedor: abas à esquerda, busca em tudo e a lista de ações. */
public class TelaDev extends Screen {
	private static final int ALT = 18, FUNDO = 0xF0101A24, PAINEL = 0xFF1A2836, CIANO = 0xFF6FE3E8, OURO = 0xFFE7C15A, TEXTO = 0xFFE8F1F5, FRACO = 0xFF8FA6B2;
	/** Abas em que faz sentido continuar clicando; nas outras o menu fecha para mostrar o resultado. */
	private static final List<String> FICA = List.of(Acoes.JOGADOR, Acoes.ITENS, Acoes.SONS);
	private static String aba = Acoes.NOVIDADES, busca = "";
	private static int rolagem;

	private final PacotesDev.Abrir dados;
	private final List<String> abas;
	private List<Pronta> visiveis = List.of();
	private int px, py, pw, ph, lw;

	private record Pronta(PacotesDev.Linha linha, String nome, ItemStack icone) {
	}

	private final List<Pronta> todas = new ArrayList<>();

	public TelaDev(PacotesDev.Abrir dados) {
		super(Component.literal("Ferramenta do Desenvolvedor"));
		this.dados = dados;
		this.abas = dados.linhas().stream().map(PacotesDev.Linha::aba).distinct().toList();
		for (PacotesDev.Linha l : dados.linhas()) {
			ItemStack i = l.id().startsWith("item:") ? new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(l.id().substring(5)))) : ItemStack.EMPTY;
			var npc = l.id().startsWith("npc:") ? BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.tryParse(l.id().substring(4))) : java.util.Optional.<net.minecraft.world.entity.EntityType<?>>empty();
			todas.add(new Pronta(l, !i.isEmpty() ? i.getHoverName().getString() : npc.isPresent() ? npc.get().getDescription().getString() : l.nome(), i));
		}
	}

	public static void abrir(PacotesDev.Abrir dados) {
		Minecraft.getInstance().setScreen(new TelaDev(dados));
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 460);
		ph = Math.min(height - 12, 270);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		lw = 78;
		int passo = Math.min(20, (ph - 62) / abas.size());
		for (int i = 0; i < abas.size(); i++) {
			String a = abas.get(i);
			Button b = addRenderableWidget(Button.builder(Component.literal(a), x -> {
				aba = a;
				busca = "";
				rolagem = 0;
				rebuildWidgets();
			}).bounds(px + 6, py + 40 + i * passo, lw, passo - 2).build());
			b.active = !a.equals(aba) || !busca.isEmpty();
		}
		EditBox caixa = new EditBox(font, x(), py + 20, pw - lw - 24, 16, Component.literal("Buscar"));
		caixa.setMaxLength(40);
		caixa.setHint(Component.literal("Buscar em todas as abas"));
		caixa.setValue(busca);
		caixa.setResponder(s -> {
			busca = s;
			rolagem = 0;
			filtrar();
		});
		addRenderableWidget(caixa);
		filtrar();
	}

	private static String simples(String s) {
		return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
	}

	private void filtrar() {
		String b = simples(busca.trim());
		visiveis = todas.stream().filter(q -> b.isEmpty() ? q.linha().aba().equals(aba) : simples(q.nome() + " " + q.linha().id()).contains(b)).toList();
		rolar(0);
	}

	private int x() {
		return px + lw + 14;
	}

	private int topo() {
		return py + 40;
	}

	private int altura() {
		return ph - 62;
	}

	private void rolar(int d) {
		rolagem = Math.clamp(rolagem + d, 0, Math.max(0, visiveis.size() * ALT - altura()));
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double dx, double dy) {
		rolar((int) (-dy * ALT * 2));
		return true;
	}

	private Pronta sob(double mx, double my) {
		if (mx < x() || mx > px + pw - 14 || my < topo() || my >= topo() + altura())
			return null;
		int i = (int) ((my - topo() + rolagem) / ALT);
		return i < visiveis.size() ? visiveis.get(i) : null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		if (super.mouseClicked(e, duplo))
			return true;
		Pronta q = sob(e.x(), e.y());
		if (q == null)
			return false;
		minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1F));
		// Fecha antes: várias ações abrem outra tela.
		if (!FICA.contains(q.linha().aba()))
			onClose();
		ClientPacketDistributor.sendToServer(new PacotesDev.Executar(q.linha().id()));
		return true;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractBackground(g, mx, my, a);
		g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, OURO);
		g.fill(px, py, px + pw, py + ph, FUNDO | 0xFF000000);
		g.fill(x() - 4, topo() - 1, px + pw - 6, topo() + altura() + 1, PAINEL);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float parcial) {
		super.extractRenderState(g, mx, my, parcial);
		g.text(font, title, px + 8, py + 7, OURO, false);
		g.text(font, font.plainSubstrByWidth(dados.estado(), pw - font.width(title) - 30), px + 18 + font.width(title), py + 7, FRACO, false);
		Pronta foco = sob(mx, my);
		g.enableScissor(x() - 4, topo(), px + pw - 6, topo() + altura());
		for (int i = rolagem / ALT; i < visiveis.size() && i * ALT - rolagem < altura(); i++) {
			Pronta q = visiveis.get(i);
			int y = topo() + i * ALT - rolagem, tx = x();
			if (q == foco)
				g.fill(x() - 4, y, px + pw - 14, y + ALT, 0x406FE3E8);
			if (!q.icone().isEmpty()) {
				g.item(q.icone(), x() - 1, y + 1);
				tx += 20;
			}
			String nome = busca.isBlank() ? q.nome() : q.linha().aba() + " › " + q.nome();
			g.text(font, font.plainSubstrByWidth(nome, px + pw - 18 - tx), tx, y + 5, q == foco ? CIANO : TEXTO, false);
		}
		g.disableScissor();
		int total = visiveis.size() * ALT;
		if (total > altura()) {
			int bh = Math.max(12, altura() * altura() / total), by = topo() + (altura() - bh) * rolagem / (total - altura());
			g.fill(px + pw - 11, topo(), px + pw - 8, topo() + altura(), 0x40000000);
			g.fill(px + pw - 11, by, px + pw - 8, by + bh, CIANO);
		}
		String rodape = foco != null ? foco.linha().dica() : visiveis.size() + " ações. Passe o mouse para ver o que cada uma faz.";
		g.text(font, font.width(rodape) > pw - 16 ? font.plainSubstrByWidth(rodape, pw - 24) + "…" : rodape, px + 8, py + ph - 14, FRACO, false);
		if (foco != null && font.width(rodape) > pw - 16)
			g.setTooltipForNextFrame(font, font.split(Component.literal(rodape), 220), mx, my);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
