package net.mcreator.modespiritismominecraft.espiritismo.leis.client;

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
import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.leis.CadernoLeis;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Lei;
import net.mcreator.modespiritismominecraft.espiritismo.leis.PacotesLeis;

import java.util.ArrayList;
import java.util.List;

/** As dez leis morais (tecla I): o que cada uma diz e o que o jogador viveu nela. Sem pontos nem medalhas. */
public class TelaLeis extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A, AZUL = 0xFF9FD3F0, CORAL = 0xFFF0A98A;
	private static final KeyMapping TECLA = new KeyMapping("key.espiritismo_leis.abrir", InputConstants.KEY_I, TeclasEspirituais.CATEGORIA);

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private PacotesLeis.Tela d;
	private int lei, rolagem, sobra, px, py, pw, ph, mx, my;
	private final List<Area> areas = new ArrayList<>();

	private TelaLeis(PacotesLeis.Tela d) {
		super(Component.literal("As dez leis morais"));
		this.d = d;
		if (!d.vividas().isEmpty())
			lei = d.vividas().getFirst().lei(); // abre na mais recente
	}

	public static void receber(PacotesLeis.Tela d) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof TelaLeis t)
			t.d = d;
		else if (mc.player != null)
			mc.setScreen(new TelaLeis(d));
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
					ClientPacketDistributor.sendToServer(new PacotesLeis.Pedir());
		}
	}

	/** Mostra a lei número {@code i}. */
	public void escolher(int i) {
		lei = Mth.clamp(i, 0, Lei.values().length - 1);
		rolagem = 0;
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

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		this.mx = mx;
		this.my = my;
		areas.clear();
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF7A6434, 0xFF4A3A22);
		g.outline(px, py, pw, ph, 0xFFD8BC78);
		g.text(font, "As dez leis morais", px + 9, py + 7, 0xFFFFFFFF, true);
		String n = "O que você viveu em cada uma";
		g.text(font, n, px + pw - 10 - font.width(n), py + 7, OURO, true);
		leis(g, px + 7, py + 27, pw * 36 / 100, ph - 33);
	}

	// ---------------------------------------------------------------- As dez leis

	private void leis(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		Lei[] todas = Lei.values();
		int alto = h / todas.length;
		for (Lei l : todas) {
			int i = l.ordinal(), yy = y + i * alto;
			boolean em = mx >= x && mx < x + w && my >= yy && my < yy + alto - 1, sel = i == lei;
			g.fillGradient(x, yy, x + w, yy + alto - 1, em || sel ? 0xFF3A4A74 : 0xFF25324F, em || sel ? 0xFF263358 : 0xFF18223A);
			g.fill(x, yy, x + 2, yy + alto - 1, 0xFF000000 | l.cor);
			if (sel)
				g.outline(x, yy, w, alto - 1, 0xFF000000 | l.cor);
			icone(g, l, x + 13, yy + alto / 2 - 1, alto >= 19 ? 0.95F : 0.8F);
			boolean viveu = d.vividas().stream().anyMatch(v -> v.lei() == i);
			g.text(font, l == Lei.JUSTICA && font.width(l.nome) > w - 34 ? "Justiça e caridade" : l.nome, x + 25, yy + (alto - 8) / 2, viveu ? CLARO : SUAVE);
			if (viveu)
				g.fill(x + w - 7, yy + alto / 2 - 2, x + w - 4, yy + alto / 2 + 1, 0xFF000000 | l.cor);
			areas.add(new Area(x, yy, w, alto - 1, () -> escolher(i)));
		}
		lei(g, todas[lei], x + w + 6, y, pw - w - 20, todas.length * alto - 1);
	}

	private static void icone(GuiGraphicsExtractor g, Lei l, int cx, int cy, float k) {
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(k, k);
		g.fakeItem(AderecoEntity.pilha("espiritismo_leis:" + l.icone), -8, -8);
		g.pose().popMatrix();
	}

	private void lei(GuiGraphicsExtractor g, Lei l, int x, int y, int w, int h) {
		int cor = 0xFF000000 | l.cor;
		g.fillGradient(x, y, x + w, y + h, 0xFF2A3A5E, 0xFF141D34);
		g.outline(x, y, w, h, 0x60FFFFFF);
		g.fillGradient(x + 6, y + 6, x + 52, y + 52, 0xFF3B4E78, 0xFF1C2744);
		g.outline(x + 6, y + 6, 46, 46, cor);
		icone(g, l, x + 29, y + 31, 2.4F);
		int tx = x + 59, tw = w - 66;
		g.text(font, l.titulo(), tx, y + 7, cor);
		int k = y + 19;
		for (var s : font.split(Component.literal(l.essencia), tw)) {
			g.text(font, s, tx, k, CLARO);
			k += 10;
		}
		g.text(font, "O Livro dos Espíritos, " + l.de + " a " + l.ate, tx, Math.max(k + 1, y + 46), SUAVE);
		int topo = Math.max(k + 15, y + 60), fim = y + h - 5;
		g.fill(x + 6, topo - 3, x + w - 6, topo - 2, 0x40FFFFFF);
		List<PacotesLeis.Linha> v = d.vividas().stream().filter(o -> o.lei() == l.ordinal()).toList();
		if (v.isEmpty()) {
			int q = topo + 8;
			for (var s : font.split(Component.literal("Você ainda não viveu uma situação desta lei. Elas aparecem no dia a dia, quando alguém chama você na rua, na vila ou perto de casa."), w - 16)) {
				g.text(font, s, x + 8, q, SUAVE);
				q += 10;
			}
			sobra = 0;
			return;
		}
		g.enableScissor(x + 1, topo, x + w - 1, fim);
		rolagem = Mth.clamp(rolagem, 0, sobra);
		int q = topo + 2 - rolagem, comeco = q;
		for (var o : v) {
			rosto(g, o.visual(), x + 9, q + 1, 20);
			g.text(font, o.titulo(), x + 36, q + 1, OURO);
			String e = switch (o.estado()) {
				case CadernoLeis.ESPERA -> "ainda em andamento";
				case CadernoLeis.FERIDA -> "ainda dá para reparar";
				case CadernoLeis.REPARADO -> "você voltou e reparou";
				default -> "";
			};
			g.text(font, o.quando() + (e.isEmpty() ? "" : " · "), x + 36, q + 12, SUAVE);
			g.text(font, e, x + 36 + font.width(o.quando() + " · "), q + 12, o.estado() == CadernoLeis.FERIDA ? CORAL : o.estado() == CadernoLeis.REPARADO ? VERDE : AZUL);
			q += 26;
			for (String t : o.textos()) {
				for (var s : font.split(Component.literal(t), w - 20)) {
					g.text(font, s, x + 9, q, CLARO);
					q += 10;
				}
				q += 2;
			}
			if (!o.reflexao().isEmpty())
				for (var s : font.split(Component.literal(o.reflexao()), w - 26)) {
					g.fill(x + 9, q - 1, x + 11, q + 9, cor);
					g.text(font, s, x + 15, q, 0xFF9FD3B0);
					q += 10;
				}
			q += 8;
		}
		g.disableScissor();
		sobra = Math.max(0, q - comeco - (fim - topo));
		if (sobra > 0) {
			int ah = fim - topo, bh = Math.max(12, ah * ah / (ah + sobra));
			g.fill(x + w - 5, topo + (ah - bh) * rolagem / sobra, x + w - 3, topo + (ah - bh) * rolagem / sobra + bh, cor);
		}
	}

	/** O rosto da skin, com o cabelo por cima. */
	private static void rosto(GuiGraphicsExtractor g, String visual, int x, int y, int t) {
		int c = visual.indexOf(':');
		Identifier i = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/cidadaos/" + (c > 0 ? visual.substring(0, c) : visual) + ".png");
		g.fillGradient(x - 1, y - 1, x + t + 1, y + t + 1, 0xFF6F93B8, 0xFF2C4260);
		g.blit(RenderPipelines.GUI_TEXTURED, i, x, y, 8F, 8F, t, t, 8, 8, 64, 64);
		g.blit(RenderPipelines.GUI_TEXTURED, i, x, y, 40F, 8F, t, t, 8, 8, 64, 64);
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
		rolagem = Mth.clamp(rolagem - (int) Math.signum(dy) * 14, 0, sobra);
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
