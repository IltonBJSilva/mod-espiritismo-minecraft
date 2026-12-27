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
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.leis.CadernoLeis;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Lei;
import net.mcreator.modespiritismominecraft.espiritismo.leis.PacotesLeis;
import net.mcreator.modespiritismominecraft.espiritismo.vidas.Laco;
import net.mcreator.modespiritismominecraft.espiritismo.vidas.PacotesVidas;

import java.util.ArrayList;
import java.util.List;

/**
 * As dez leis morais (tecla I): o que cada uma diz e o que o jogador viveu nela, sem pontos nem medalhas. A segunda aba fala das vidas:
 * na Terra, só do que se sente; no plano espiritual, do que se viveu e dos laços.
 */
public class TelaLeis extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A, AZUL = 0xFF9FD3F0, CORAL = 0xFFF0A98A;
	private static final KeyMapping TECLA = new KeyMapping("key.espiritismo_leis.abrir", InputConstants.KEY_I, TeclasEspirituais.CATEGORIA);

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	/** O último envio do servidor: chega sempre junto com a tela. */
	private static PacotesVidas.Tela vidas = new PacotesVidas.Tela(false, 1, List.of(), List.of());
	private PacotesLeis.Tela d;
	private int aba, vida, lei, rolagem, sobra, px, py, pw, ph, mx, my;
	private final List<Area> areas = new ArrayList<>();

	private TelaLeis(PacotesLeis.Tela d) {
		super(Component.literal("As dez leis morais"));
		this.d = d;
		aba = d.aba();
		if (!d.vividas().isEmpty())
			lei = d.vividas().getFirst().lei(); // abre na mais recente
	}

	public static void receber(PacotesLeis.Tela d) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof TelaLeis t) {
			t.d = d;
			t.aba(d.aba());
		}
		else if (mc.player != null)
			mc.setScreen(new TelaLeis(d));
	}

	public static void vidas(PacotesVidas.Tela t) {
		vidas = t;
	}

	/** Troca de aba: 0 leis, 1 vidas. */
	public void aba(int i) {
		aba = i;
		rolagem = 0;
	}

	/** Mostra a vida número {@code i} da lista (0 = todas). */
	public void vida(int i) {
		vida = i;
		rolagem = 0;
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
		g.fillGradient(px, py, px + pw, py + 22, aba == 0 ? 0xFF7A6434 : 0xFF5A4488, aba == 0 ? 0xFF4A3A22 : 0xFF32265A);
		g.outline(px, py, pw, ph, aba == 0 ? 0xFFD8BC78 : 0xFFB8A4E8);
		g.text(font, aba == 0 ? "As dez leis morais" : "Vidas", px + 9, py + 7, 0xFFFFFFFF, true);
		String[] abas = {"Leis", "Vidas"};
		int x = px + pw - 6;
		for (int i = 1; i >= 0; i--) {
			int k = i, w = font.width(abas[i]) + 16;
			x -= w + 3;
			botao(g, x, py + 4, w, 14, abas[i], aba == i ? 0xFF6F86C0 : 0xFF202C4A, () -> aba(k));
		}
		if (aba == 0)
			leis(g, px + 7, py + 27, pw * 36 / 100, ph - 33);
		else if (vidas.lembra())
			lembrar(g, px + 7, py + 27, pw - 14, ph - 33);
		else
			sentir(g, px + 7, py + 27, pw - 14, ph - 33);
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
			icone(g, l.icone, x + 13, yy + alto / 2 - 1, alto >= 19 ? 0.95F : 0.8F);
			boolean viveu = d.vividas().stream().anyMatch(v -> v.lei() == i);
			g.text(font, l == Lei.JUSTICA && font.width(l.nome) > w - 34 ? "Justiça e caridade" : l.nome, x + 25, yy + (alto - 8) / 2, viveu ? CLARO : SUAVE);
			if (viveu)
				g.fill(x + w - 7, yy + alto / 2 - 2, x + w - 4, yy + alto / 2 + 1, 0xFF000000 | l.cor);
			areas.add(new Area(x, yy, w, alto - 1, () -> escolher(i)));
		}
		lei(g, todas[lei], x + w + 6, y, pw - w - 20, todas.length * alto - 1);
	}

	private static void icone(GuiGraphicsExtractor g, String modelo, int cx, int cy, float k) {
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(k, k);
		g.fakeItem(AderecoEntity.pilha("espiritismo_leis:" + modelo), -8, -8);
		g.pose().popMatrix();
	}

	private void lei(GuiGraphicsExtractor g, Lei l, int x, int y, int w, int h) {
		int cor = 0xFF000000 | l.cor;
		g.fillGradient(x, y, x + w, y + h, 0xFF2A3A5E, 0xFF141D34);
		g.outline(x, y, w, h, 0x60FFFFFF);
		g.fillGradient(x + 6, y + 6, x + 52, y + 52, 0xFF3B4E78, 0xFF1C2744);
		g.outline(x + 6, y + 6, 46, 46, cor);
		icone(g, l.icone, x + 29, y + 31, 2.4F);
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

	// ---------------------------------------------------------------- Vidas: o que se sente na Terra

	private void sentir(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fillGradient(x, y, x + w, y + 36, 0xFF3A3166, 0xFF241E44);
		g.outline(x, y, w, 36, 0x60FFFFFF);
		icone(g, "caixinha", x + 18, y + 18, 1.5F);
		int k = y + 5;
		for (var s : font.split(Component.literal("Na Terra, ninguém se lembra do que viveu antes. O esquecimento ajuda a recomeçar. O que fica são as sensações. (LE, 392)"), w - 46)) {
			g.text(font, s, x + 38, k, CLARO);
			k += 10;
		}
		int topo = y + 41, fim = y + h;
		if (vidas.gente().isEmpty()) {
			k = topo + 14;
			for (var s : font.split(Component.literal("Quando alguém despertar em você uma simpatia ou uma estranheza sem motivo, essa pessoa aparece aqui."), w - 40)) {
				g.text(font, s, x + 20, k, SUAVE);
				k += 10;
			}
			sobra = 0;
			return;
		}
		g.enableScissor(x, topo, x + w, fim);
		rolagem = Mth.clamp(rolagem, 0, sobra);
		int q = topo - rolagem;
		for (var o : vidas.gente()) {
			var r = o.rostos().getFirst();
			g.fillGradient(x, q, x + w, q + 46, 0xFF2A3A5E, 0xFF18223A);
			g.outline(x, q, w, 46, o.paz() ? 0xFF8FD98A : 0x50FFFFFF);
			rosto(g, r.visual(), x + 7, q + 7, 32);
			g.text(font, r.nome(), x + 48, q + 5, OURO);
			g.text(font, " · " + r.papel(), x + 48 + font.width(r.nome()), q + 5, SUAVE);
			g.text(font, o.texto(), x + 48, q + 18, 0xFFD9CCFA);
			g.text(font, o.estado() + (o.combinado() ? " (" + o.x() + ", " + o.z() + ")" : ""), x + 48, q + 31, o.combinado() ? OURO : o.paz() ? VERDE : SUAVE);
			if (o.combinado())
				botao(g, x + w - 92, q + 27, 86, 14, "Traçar caminho", 0xFF2C4C7A, () -> {
					ClientPacketDistributor.sendToServer(new Gps.Pedido(Gps.IR, o.x(), o.z()));
					onClose();
				});
			q += 50;
		}
		g.disableScissor();
		sobra = Math.max(0, q + rolagem - topo - (fim - topo));
	}

	// ---------------------------------------------------------------- Vidas: o que se lembra no plano espiritual

	private void lembrar(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		int lw = 104, n = vidas.vidas().size();
		vida = Mth.clamp(vida, 0, n);
		int cabem = Math.max(1, (h + 2) / 20 - 1), pula = Math.max(0, vida - cabem);
		for (int i = 0; i <= Math.min(n, cabem + pula); i++) {
			if (i > 0 && i <= pula)
				continue;
			int k = i, yy = y + (i == 0 ? 0 : i - pula) * 20;
			var v = i == 0 ? null : vidas.vidas().get(n - i); // a mais recente primeiro
			botao(g, x, yy, lw, 18, v == null ? "Todas as vidas" : "Vida " + v.numero() + (v.dias() < 0 ? "" : " · " + v.dias() + (v.dias() == 1 ? " dia" : " dias")), vida == i ? 0xFF6F5AA8 : 0xFF2A2450, () -> vida(k));
		}
		int px = x + lw + 6, pw = w - lw - 6, fim = y + h;
		var escolhida = vida == 0 ? null : vidas.vidas().get(n - vida);
		g.fillGradient(px, y, px + pw, fim, 0xFF2A2A5A, 0xFF161534);
		g.outline(px, y, pw, h, 0x60FFFFFF);
		g.enableScissor(px + 1, y + 1, px + pw - 1, fim - 1);
		rolagem = Mth.clamp(rolagem, 0, sobra);
		int q = y + 6 - rolagem;
		if (escolhida == null)
			q = paragrafo(g, "De volta à vida espiritual, a lembrança retorna: o que se viveu, com quem, e o que ficou por acertar. (LE, 393)", px + 8, q, pw - 20, CLARO) + 4;
		else {
			g.text(font, "O que ficou da vida " + escolhida.numero(), px + 8, q, OURO);
			q += 12;
			for (String s : escolhida.linhas())
				q = paragrafo(g, "• " + s, px + 8, q, pw - 20, CLARO);
			q += 4;
		}
		int achou = 0;
		for (var o : vidas.gente()) {
			if (escolhida != null && o.rostos().stream().noneMatch(r -> r.vida() == escolhida.numero()))
				continue;
			achou++;
			Laco l = Laco.porIndice(o.laco());
			int cor = 0xFF000000 | l.cor;
			g.fill(px + 6, q, px + pw - 10, q + 1, 0x30FFFFFF);
			q += 5;
			int rx = px + 8;
			var rostos = o.rostos().size() > 5 ? o.rostos().subList(o.rostos().size() - 5, o.rostos().size()) : o.rostos();
			for (int i = 0; i < rostos.size(); i++) { // o mesmo Espírito, um rosto por vida
				if (i > 0) {
					g.text(font, "→", rx, q + 9, cor);
					rx += 12;
				}
				rosto(g, rostos.get(i).visual(), rx + 1, q + 1, 24);
				if (mx >= rx && mx < rx + 26 && my >= q && my < q + 26)
					g.setTooltipForNextFrame(Component.literal(rostos.get(i).nome() + ", " + rostos.get(i).papel() + " (vida " + rostos.get(i).vida() + ")"), mx, my);
				rx += 30;
			}
			String nome = rostos.size() == 1 ? rostos.getFirst().nome() : rostos.getFirst().nome().split(" ")[0] + ", depois " + rostos.getLast().nome();
			boolean cabe = rostos.size() < 4;
			int tx = cabe ? rx + 3 : px + 8, ty = cabe ? q + 3 : q + 30;
			g.text(font, nome, tx, ty, CLARO);
			g.text(font, l.nome + (o.paz() ? " · em paz" : ""), tx, ty + 11, o.paz() ? VERDE : cor);
			q = Math.max(q + 30, ty + 24);
			q = paragrafo(g, o.texto() + " " + o.estado(), px + 8, q, pw - 20, CLARO);
			int antes = q;
			q = paragrafo(g, l.reflexao, px + 14, q + 1, pw - 28, 0xFF9FD3B0);
			g.fill(px + 8, antes, px + 10, q - 1, cor);
			q += 5;
		}
		if (achou == 0)
			q = paragrafo(g, "Nenhum laço forte nesta vida. Sempre há tempo para o próximo.", px + 8, q, pw - 20, SUAVE);
		g.disableScissor();
		sobra = Math.max(0, q + rolagem - y - h + 4);
		if (sobra > 0) {
			int ah = h - 4, bh = Math.max(12, ah * ah / (ah + sobra));
			g.fill(px + pw - 5, y + 2 + (ah - bh) * rolagem / sobra, px + pw - 3, y + 2 + (ah - bh) * rolagem / sobra + bh, 0xFFB8A4E8);
		}
	}

	private int paragrafo(GuiGraphicsExtractor g, String t, int x, int y, int w, int cor) {
		for (var s : font.split(Component.literal(t), w)) {
			g.text(font, s, x, y, cor);
			y += 10;
		}
		return y + 1;
	}

	private void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String texto, int cor, Runnable fazer) {
		boolean em = mx >= x && mx < x + w && my >= y && my < y + h;
		g.fill(x, y, x + w, y + h, cor);
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x50FFFFFF);
		g.text(font, texto, x + (w - font.width(texto)) / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF);
		areas.add(new Area(x, y, w, h, fazer));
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
