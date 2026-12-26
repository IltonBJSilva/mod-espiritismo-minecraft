package net.mcreator.modespiritismominecraft.espiritismo.cutscene.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

import net.mcreator.modespiritismominecraft.espiritismo.cutscene.Cutscene;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.PacotesCutscene;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.client.TelaGuia;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.client.TelaJornadas;

import java.util.List;

/** Álbum das cenas: as vividas podem ser revistas; as outras mostram só quando acontecem. Aqui também se ligam e desligam. */
public final class TelaCenas extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, COLUNAS = 5;

	private final List<PacotesCutscene.Linha> linhas;
	private int px, py, pw, ph, cw, ch, foto;

	private TelaCenas(List<PacotesCutscene.Linha> linhas) {
		super(Component.literal("Cenas"));
		this.linhas = linhas;
	}

	public static void abrir(PacotesCutscene.Lista m) {
		Minecraft.getInstance().setScreen(new TelaCenas(m.linhas()));
	}

	private static void pedir(String cena) {
		ClientPacketDistributor.sendToServer(new PacotesCutscene.Pedir(cena));
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	public static final class Atalho {
		/** Botão no Livro de Missões. */
		@SubscribeEvent
		public static void aoAbrir(ScreenEvent.Init.Post event) {
			if (event.getScreen() instanceof TelaGuia || event.getScreen() instanceof TelaJornadas)
				event.addListener(Button.builder(Component.literal("Cenas"), b -> pedir("")).bounds(event.getScreen().width - 50, 2, 48, 16).build());
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 10, 452);
		cw = (pw - 14) / COLUNAS;
		foto = (cw - 8) * 9 / 16;
		ch = Math.min(foto + 36, (height - 60) / 2);
		ph = 24 + ch * 2 + 26;
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	private int cartao(double mx, double my) {
		int c = (int) Math.floor((mx - px - 7) / cw), l = (int) Math.floor((my - py - 24) / ch), i = l * COLUNAS + c;
		return c < 0 || c >= COLUNAS || l < 0 || l > 1 || i >= linhas.size() ? -1 : i;
	}

	private int xBotao() {
		return px + pw - 138;
	}

	private boolean noBotao(double mx, double my) {
		return mx >= xBotao() && mx < px + pw - 8 && my >= py + 4 && my < py + 19;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.outline(px, py, pw, ph, 0x80F0D48A);
		g.text(font, "Cenas vividas", px + 9, py + 8, OURO, true);
		boolean liga = ConfigCenas.ligadas(), noBotao = noBotao(mx, my);
		int bx = xBotao();
		g.fill(bx, py + 4, px + pw - 8, py + 19, liga ? noBotao ? 0xFF3C8256 : 0xFF2F6B45 : noBotao ? 0xFF56607A : 0xFF3A4254);
		g.outline(bx, py + 4, px + pw - 8 - bx, 15, noBotao ? 0xFFFFFFFF : 0x50FFFFFF);
		g.centeredText(font, liga ? "Cenas novas: ligadas" : "Cenas novas: desligadas", (bx + px + pw - 8) / 2, py + 8, 0xFFFFFFFF);
		int sobre = cartao(mx, my);
		for (int i = 0; i < linhas.size(); i++) {
			var l = linhas.get(i);
			Cutscene c = Cutscene.de(l.cena());
			if (c == null)
				continue;
			int x = px + 7 + i % COLUNAS * cw + 2, y = py + 24 + i / COLUNAS * ch + 2, w = cw - 4, h = ch - 4;
			boolean pode = l.vista() && l.porque().isEmpty(), em = i == sobre;
			g.fillGradient(x, y, x + w, y + h, em ? 0xFF35486F : 0xFF25324F, em ? 0xFF24345A : 0xFF18223A);
			int fw = w - 4, fh = Math.min(foto, h - 32);
			if (l.vista()) {
				int corte = fw * 9 / 16 - fh;
				g.enableScissor(x + 2, y + 2, x + 2 + fw, y + 2 + fh);
				g.blit(RenderPipelines.GUI_TEXTURED, Identifier.fromNamespaceAndPath("espiritismo_cenas", "textures/gui/" + c.id() + ".png"), x + 2, y + 2 - corte / 2, 0F, 0F, fw, fw * 9 / 16, fw, fw * 9 / 16, pode ? em ? 0xFFFFFFFF : 0xFFE4E4E4 : 0xFF8C94A8);
				g.disableScissor();
			} else {
				g.fillGradient(x + 2, y + 2, x + 2 + fw, y + 2 + fh, 0xFF101828, 0xFF0A101C);
				g.centeredText(font, "?", x + w / 2, y + fh / 2 - 2, 0xFF5A6884);
			}
			g.outline(x, y, w, h, em && pode ? OURO : 0x40FFFFFF);
			int ty = y + fh + 6;
			var nome = font.split(Component.literal(l.vista() ? c.titulo : "Por viver"), w - 4);
			for (int k = 0; k < Math.min(2, nome.size()); k++)
				g.text(font, nome.get(k), x + (w - font.width(nome.get(k))) / 2, ty + k * 10 + (nome.size() == 1 ? 5 : 0), l.vista() ? CLARO : 0xFF7A8294);
		}
		String s = "Clique numa cena para revê-la.";
		if (noBotao)
			s = liga ? "Desligar: as próximas cenas não tocam sozinhas, mas ficam aqui para rever." : "Ligar: as próximas cenas tocam na primeira vez.";
		else if (sobre >= 0 && Cutscene.de(linhas.get(sobre).cena()) != null) {
			Cutscene c = Cutscene.de(linhas.get(sobre).cena());
			s = !linhas.get(sobre).vista() ? c.quando : linhas.get(sobre).porque().isEmpty() ? c.resumo : linhas.get(sobre).porque();
		}
		g.centeredText(font, font.plainSubstrByWidth(s, pw - 10), px + pw / 2, py + ph - 17, SUAVE);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		if (noBotao(e.x(), e.y())) {
			som();
			ConfigCenas.definir(!ConfigCenas.ligadas());
			return true;
		}
		int i = cartao(e.x(), e.y());
		if (i >= 0 && linhas.get(i).vista() && linhas.get(i).porque().isEmpty()) {
			som();
			onClose();
			pedir(linhas.get(i).cena());
			return true;
		}
		return super.mouseClicked(e, duplo);
	}

	private void som() {
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.4F));
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (minecraft.options.keyInventory.matches(e)) {
			onClose();
			return true;
		}
		return super.keyPressed(e);
	}
}
