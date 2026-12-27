package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Aparelho;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;

import java.util.ArrayList;
import java.util.List;

/** Moldura comum das telas dos aparelhos: vidro escuro, filete de ouro, botões e uma linha de resposta. */
public abstract class TelaAparelho extends Screen {
	protected static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF9BE8B4, AZUL = 0xFF9FE6FF;

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	protected final BlockPos pos;
	protected final Aparelho tipo;
	protected CompoundTag d;
	private final int cor;
	private final List<Area> areas = new ArrayList<>();
	protected int px, py, pw, ph, mx, my;
	private String aviso = "";
	private long avisoAte;

	protected TelaAparelho(Pacotes.Mostrar m, int cor) {
		super(Component.literal(Aparelho.values()[m.tipo()].nome));
		pos = m.pos();
		tipo = Aparelho.values()[m.tipo()];
		d = m.dados();
		this.cor = cor;
	}

	/** Para telas com a mesma moldura que não são de um aparelho. */
	protected TelaAparelho(String titulo, CompoundTag dados, int cor) {
		super(Component.literal(titulo));
		pos = BlockPos.ZERO;
		tipo = Aparelho.PAINEL;
		d = dados;
		this.cor = cor;
	}

	/** O que aparece no canto direito do título. */
	protected String cabeca() {
		return horas(d.getLongOr("horas", 0));
	}

	public static void receber(Pacotes.Mostrar m) {
		if (m.tipo() == Pacotes.VOO) {
			VooCliente.receber(m);
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || m.tipo() < 0 || m.tipo() >= Aparelho.values().length || m.tipo() == Aparelho.PAINEL.ordinal())
			return;
		if (mc.screen instanceof TelaAparelho t && t.pos.equals(m.pos()) && t.tipo.ordinal() == m.tipo()) {
			t.d = m.dados();
			t.avisar(t.d.getStringOr("aviso", ""));
			t.mudou();
			return;
		}
		mc.setScreen(switch (Aparelho.values()[m.tipo()]) {
			case GLOBO -> new TelaGlobo(m);
			case RECEPTOR -> new TelaReceptor(m);
			case PAINEL -> throw new IllegalStateException(); // a ficha de serviço é da área "bonus"
			case LEITO -> new TelaLeito(m);
			case MAGNETIZADOR -> new TelaAgua(m);
			case MUSICA -> new TelaMusica(m);
			case ARQUIVO -> new TelaArquivo(m);
			case VOLITACAO -> new TelaVolitacao(m);
		});
	}

	/** Chegaram dados novos com a tela aberta. */
	protected void mudou() {
	}

	protected void avisar(String s) {
		if (s.isEmpty())
			return;
		aviso = s;
		avisoAte = Util.getMillis() + 9000;
	}

	protected void pedir(int acao, String alvo, int n) {
		ClientPacketDistributor.sendToServer(new Pacotes.Pedido(pos, acao, alvo, n));
	}

	protected static float seg() {
		return (Util.getMillis() % 3600000L) / 1000F;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 420);
		ph = Math.min(height - 12, 236);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		this.mx = mx;
		this.my = my;
		areas.clear();
		g.fillGradient(px, py, px + pw, py + ph, 0xF6182444, 0xF60A1022);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF000000 | tom(cor, .5F), 0xFF000000 | tom(cor, .22F));
		g.fill(px, py + 22, px + pw, py + 23, 0xFF000000 | cor);
		g.outline(px, py, pw, ph, 0xFF000000 | tom(cor, .75F));
		g.outline(px + 2, py + 2, pw - 4, ph - 4, 0x30FFFFFF);
		g.text(font, title, px + 9, py + 7, 0xFFFFFFFF, true);
		String h = cabeca();
		g.text(font, h, px + pw - 10 - font.width(h), py + 7, OURO, true);
		conteudo(g, px + 9, py + 29, pw - 18, ph - 38);
		if (Util.getMillis() < avisoAte) {
			var l = font.split(Component.literal(aviso), pw - 30);
			int ah = l.size() * 10 + 8, y = py + ph - ah - 5;
			g.fillGradient(px + 6, y, px + pw - 6, y + ah, 0xFA24405C, 0xFA182C46);
			g.outline(px + 6, y, pw - 12, ah, OURO);
			for (int i = 0; i < l.size(); i++)
				g.text(font, l.get(i), px + 14, y + 5 + i * 10, CLARO);
		}
	}

	protected abstract void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h);

	protected static String horas(long n) {
		return n + (n == 1 ? " hora de serviço" : " horas de serviço");
	}

	// ================================================================ Peças

	protected static int tom(int c, float f) {
		return Math.min(255, (int) ((c >> 16 & 255) * f)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * f)) << 8 | Math.min(255, (int) ((c & 255) * f));
	}

	protected static int alfa(int rgb, float a) {
		return Mth.clamp((int) (a * 255), 0, 255) << 24 | rgb & 0xFFFFFF;
	}

	/** Imagem de textures/lar esticada no retângulo, com cor e transparência. */
	protected static void imagem(GuiGraphicsExtractor g, String nome, int x, int y, int w, int h, int cor) {
		Identifier t = AparelhoRenderer.tex(nome);
		g.blit(RenderPipelines.GUI_TEXTURED, t, x, y, 0, 0, w, h, w, h, w, h, cor);
	}

	protected boolean sobre(int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	protected void area(int x, int y, int w, int h, Runnable fazer) {
		areas.add(new Area(x, y, w, h, fazer));
	}

	protected void cartao(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean destaque) {
		g.fillGradient(x, y, x + w, y + h, destaque ? 0xFF35508A : 0xFF24345A, destaque ? 0xFF22365F : 0xFF141D34);
		g.outline(x, y, w, h, destaque ? 0xFF000000 | cor : 0x50FFFFFF);
	}

	protected void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String texto, boolean ligado, Runnable fazer) {
		boolean em = ligado && sobre(x, y, w, h);
		int c = tom(cor, em ? .7F : .5F);
		g.fillGradient(x, y, x + w, y + h, ligado ? 0xFF000000 | c : 0xFF262C3A, ligado ? 0xFF000000 | tom(c, .7F) : 0xFF20242F);
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x60FFFFFF);
		g.text(font, texto, x + (w - font.width(texto)) / 2, y + (h - 8) / 2 + 1, ligado ? 0xFFFFFFFF : 0xFF7A8294);
		if (ligado)
			area(x, y, w, h, fazer);
	}

	/** Parágrafo; devolve o y depois dele. */
	protected int texto(GuiGraphicsExtractor g, String s, int x, int y, int w, int cor) {
		for (var l : font.split(Component.literal(s), w)) {
			g.text(font, l, x, y, cor);
			y += 10;
		}
		return y;
	}

	protected void centro(GuiGraphicsExtractor g, String s, int cx, int y, int cor) {
		g.text(font, s, cx - font.width(s) / 2, y, cor);
	}

	protected int centros(GuiGraphicsExtractor g, String s, int cx, int y, int w, int cor) {
		for (var l : font.split(Component.literal(s), w)) {
			g.text(font, l, cx - font.width(l) / 2, y, cor);
			y += 10;
		}
		return y;
	}

	protected static void item(GuiGraphicsExtractor g, ItemStack i, int cx, int cy, float k) {
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(k, k);
		g.fakeItem(i, -8, -8);
		g.pose().popMatrix();
	}

	static String tempo(int ticks) {
		int s = (ticks + 19) / 20;
		return s >= 60 ? s / 60 + " min " + s % 60 + " s" : s + " s";
	}

	protected void som(net.minecraft.sounds.SoundEvent s, float tom) {
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(s, tom, .5F));
	}

	// ================================================================ Entrada

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (int i = areas.size() - 1; i >= 0; i--) {
			Area a = areas.get(i);
			if (e.x() >= a.x && e.x() < a.x + a.w && e.y() >= a.y && e.y() < a.y + a.h) {
				som(SoundEvents.UI_BUTTON_CLICK.value(), 1.3F);
				a.fazer.run();
				return true;
			}
		}
		return super.mouseClicked(e, duplo);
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
