package net.mcreator.modespiritismominecraft.espiritismo.convivio.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.client.TeclasEspirituais;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.PacotesGente;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;

import java.util.ArrayList;
import java.util.List;

/** Diário de pessoas (tecla Z): quem você conheceu, como está hoje, a família, o que contou e o que está pendente. */
public class TelaPessoas extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A, ALTO = 27;
	private static final String[] ABAS = {"Todos", "Minha família", "Pendências"};
	private static final KeyMapping TECLA = new KeyMapping("key." + ModEspiritismoMinecraftMod.MODID + ".pessoas", InputConstants.KEY_Z, TeclasEspirituais.CATEGORIA);

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private PacotesGente.Diario d;
	private int aba, escolhido, rolagem, px, py, pw, ph, mx, my;
	private final List<Area> areas = new ArrayList<>();

	private TelaPessoas(PacotesGente.Diario d) {
		super(Component.literal("Diário de pessoas"));
		this.d = d;
	}

	public static void receber(PacotesGente.Diario d) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof TelaPessoas t)
			t.d = d;
		else if (mc.player != null)
			mc.setScreen(new TelaPessoas(d));
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	static final class Tecla {
		@SubscribeEvent
		static void registrar(RegisterKeyMappingsEvent event) {
			event.register(TECLA);
		}

		@SubscribeEvent
		static void aoTick(ClientTickEvent.Post event) {
			while (TECLA.consumeClick())
				if (Minecraft.getInstance().player != null)
					ClientPacketDistributor.sendToServer(new PacotesGente.PedirDiario());
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 440);
		ph = Math.min(height - 12, 244);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	private List<PacotesGente.Linha> lista() {
		return d.gente().stream().filter(l -> aba == 0 || aba == 1 && l.grupo() == 1 || aba == 2 && !l.pendente().isEmpty()).toList();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		this.mx = mx;
		this.my = my;
		areas.clear();
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF6B3F5C, 0xFF43284A);
		g.outline(px, py, pw, ph, 0xFFB98AA8);
		g.text(font, "Diário de pessoas", px + 9, py + 7, 0xFFFFFFFF, true);
		String n = d.gente().size() + (d.gente().size() == 1 ? " pessoa" : " pessoas");
		g.text(font, n, px + pw - 10 - font.width(n), py + 7, OURO, true);
		int x = px + 8;
		for (int i = 0; i < ABAS.length; i++) {
			int w = font.width(ABAS[i]) + 14, k = i;
			botao(g, x, py + 27, w, 15, ABAS[i], aba == i ? 0xFF7A4A6A : 0xFF202C4A, () -> {
				aba = k;
				escolhido = rolagem = 0;
			});
			x += w + 3;
		}
		List<PacotesGente.Linha> l = lista();
		int y0 = py + 48, h = ph - 56, cabem = h / ALTO, lw = pw * 40 / 100;
		if (l.isEmpty()) {
			String s = aba == 0 ? "Converse com alguém na rua: a pessoa aparece aqui." : aba == 1 ? "Quem formar família com você aparece aqui." : "Nada pendente. Tudo em dia com todo mundo.";
			g.text(font, s, px + (pw - font.width(s)) / 2, py + ph / 2, SUAVE);
			rodape(g);
			return;
		}
		rolagem = Mth.clamp(rolagem, 0, Math.max(0, l.size() - cabem));
		escolhido = Mth.clamp(escolhido, 0, l.size() - 1);
		for (int i = rolagem; i < Math.min(l.size(), rolagem + cabem); i++) {
			var o = l.get(i);
			int y = y0 + (i - rolagem) * ALTO, k = i;
			boolean em = mx >= px + 8 && mx < px + 8 + lw && my >= y && my < y + ALTO - 2;
			g.fillGradient(px + 8, y, px + 8 + lw, y + ALTO - 2, em || i == escolhido ? 0xFF3A4A74 : 0xFF25324F, em || i == escolhido ? 0xFF263358 : 0xFF18223A);
			if (i == escolhido)
				g.outline(px + 8, y, lw, ALTO - 2, 0xFFB98AA8);
			rosto(g, o.visual(), px + 11, y + 3, 19);
			g.text(font, cortar(o.nome(), lw - 40), px + 35, y + 4, CLARO);
			g.text(font, cortar(o.humor().isEmpty() ? o.papel() : o.humor(), lw - 40), px + 35, y + 14, o.humor().isEmpty() ? SUAVE : 0xFF000000 | o.cor());
			if (!o.pendente().isEmpty())
				g.fill(px + 8 + lw - 7, y + 4, px + 8 + lw - 3, y + 8, OURO);
			areas.add(new Area(px + 8, y, lw, ALTO - 2, () -> escolhido = k));
		}
		if (l.size() > cabem) {
			int bh = Math.max(12, h * cabem / l.size());
			g.fill(px + 9 + lw, y0 + (h - bh) * rolagem / Math.max(1, l.size() - cabem), px + 11 + lw, y0 + (h - bh) * rolagem / Math.max(1, l.size() - cabem) + bh, 0xFFB98AA8);
		}
		ficha(g, l.get(escolhido), px + lw + 15, y0, pw - lw - 23, h);
	}

	private void rodape(GuiGraphicsExtractor g) {
		if (d.semFicha() > 0) {
			String s = "Mais " + d.semFicha() + " pessoa(s) já confiam em você. Ao reencontrar, elas entram no diário.";
			g.text(font, s, px + (pw - font.width(s)) / 2, py + ph - 14, SUAVE);
		}
	}

	private void ficha(GuiGraphicsExtractor g, PacotesGente.Linha o, int x, int y, int w, int h) {
		g.fillGradient(x, y, x + w, y + h, 0xFF2A3A5E, 0xFF141D34);
		g.outline(x, y, w, h, 0x60FFFFFF);
		rosto(g, o.visual(), x + 7, y + 7, 42);
		int tx = x + 56, tw = w - 62;
		g.text(font, cortar(o.nome(), tw), tx, y + 8, OURO);
		g.text(font, cortar(o.papel(), tw), tx, y + 19, SUAVE);
		if (!o.humor().isEmpty())
			g.text(font, "Hoje: " + o.humor(), tx, y + 30, 0xFF000000 | o.cor());
		int meio = tx + 40, v = Math.round(o.confianca() * 39 / 100F);
		g.fill(tx, y + 43, tx + 80, y + 48, 0x60000000);
		g.fill(Math.min(meio, meio + v), y + 44, Math.max(meio, meio + v), y + 47, v > 0 ? VERDE : 0xFFE8826B);
		g.fill(meio, y + 42, meio + 1, y + 49, 0xFFFFFFFF);
		int k = y + 56, fim = y + h - (o.x() == 0 && o.z() == 0 ? 6 : 24);
		k = bloco(g, "Pendente", o.pendente(), x + 7, k, w - 14, fim, OURO);
		k = bloco(g, "Em casa", o.familia().isEmpty() ? List.of() : List.of(String.join(", ", o.familia())), x + 7, k, w - 14, fim, VERDE);
		k = bloco(g, "O que você sabe", o.sabe(), x + 7, k, w - 14, fim, 0xFF9FD3F0);
		bloco(g, "Onde", o.endereco().isEmpty() ? List.of() : List.of(o.endereco()), x + 7, k, w - 14, fim, SUAVE);
		if (o.x() != 0 || o.z() != 0)
			botao(g, x + 7, y + h - 19, w - 14, 14, "Traçar caminho até lá", 0xFF2C4C7A, () -> {
				ClientPacketDistributor.sendToServer(new Gps.Pedido(Gps.IR, o.x(), o.z()));
				onClose();
			});
	}

	private int bloco(GuiGraphicsExtractor g, String titulo, List<String> l, int x, int y, int w, int fim, int cor) {
		if (l.isEmpty() || y + 20 > fim)
			return y;
		g.text(font, titulo, x, y, cor);
		y += 10;
		for (String s : l)
			for (var p : font.split(Component.literal(s), w)) {
				if (y + 9 > fim)
					return y;
				g.text(font, p, x, y, CLARO);
				y += 10;
			}
		return y + 3;
	}

	private String cortar(String s, int w) {
		return font.width(s) <= w ? s : font.plainSubstrByWidth(s, w - 6) + "…";
	}

	/** O rosto da skin, com o cabelo por cima. */
	private static void rosto(GuiGraphicsExtractor g, String visual, int x, int y, int t) {
		int c = visual.indexOf(':');
		Identifier i = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/cidadaos/" + (c > 0 ? visual.substring(0, c) : visual) + ".png");
		g.fillGradient(x - 1, y - 1, x + t + 1, y + t + 1, 0xFF6F93B8, 0xFF2C4260);
		g.blit(RenderPipelines.GUI_TEXTURED, i, x, y, 8F, 8F, t, t, 8, 8, 64, 64);
		g.blit(RenderPipelines.GUI_TEXTURED, i, x, y, 40F, 8F, t, t, 8, 8, 64, 64);
	}

	private void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String texto, int cor, Runnable fazer) {
		boolean em = mx >= x && mx < x + w && my >= y && my < y + h;
		g.fill(x, y, x + w, y + h, cor);
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x50FFFFFF);
		g.text(font, texto, x + (w - font.width(texto)) / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF);
		areas.add(new Area(x, y, w, h, fazer));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (Area a : areas)
			if (e.x() >= a.x && e.x() < a.x + a.w && e.y() >= a.y && e.y() < a.y + a.h) {
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.4F));
				a.fazer.run();
				return true;
			}
		return super.mouseClicked(e, duplo);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		rolagem -= (int) Math.signum(dy);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (minecraft.options.keyInventory.matches(e) || TECLA.matches(e)) {
			onClose();
			return true;
		}
		return super.keyPressed(e);
	}
}
