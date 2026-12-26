package net.mcreator.modespiritismominecraft.espiritismo.comercio.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Comercio;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio;

import java.util.ArrayList;
import java.util.List;

/** A loja: prateleira com ícones e preços à esquerda, o item escolhido em destaque à direita, e abas para comprar, vender, trocar dinheiro e pegar serviço. */
public class TelaLoja extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A, VERMELHO = 0xFFE8826B;
	private static final int CELULA = 46;
	private static final String[] ABAS = {"Comprar", "Vender", "Dinheiro", "Serviço"};

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private Comercio.Vitrine v;
	private Loja loja;
	private int aba, escolhido, rolagem;
	private final List<Area> areas = new ArrayList<>();
	private int px, py, pw, ph, mx, my;

	public TelaLoja(Comercio.Vitrine v) {
		super(Component.literal(Loja.values()[v.loja()].nome()));
		por(v);
		aba = loja == Loja.BANCO ? 2 : 0;
	}

	private void por(Comercio.Vitrine n) {
		v = n;
		loja = Loja.values()[Mth.clamp(n.loja(), 0, Loja.values().length - 1)];
	}

	public static void receber(Comercio.Vitrine v) {
		Minecraft mc = Minecraft.getInstance();
		if (net.mcreator.modespiritismominecraft.espiritismo.transito.client.TelaOficina.receber(v))
			return;
		if (mc.screen instanceof TelaLoja t && t.v.loja() == v.loja())
			t.por(v);
		else if (mc.player != null)
			mc.setScreen(new TelaLoja(v));
	}

	/** Para as gravações: troca de aba e escolhe um item. */
	public static void demonstrar(int aba, int item) {
		if (Minecraft.getInstance().screen instanceof TelaLoja t) {
			t.aba = aba;
			t.escolhido = item;
			t.rolagem = Math.max(0, item / t.colunas() - 1);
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

	private int saldo() {
		return Carteira.saldo(minecraft.player);
	}

	private int tenho(Item i) {
		int n = 0;
		var inv = minecraft.player.getInventory();
		for (int k = 0; k < inv.getContainerSize(); k++)
			if (inv.getItem(k).is(i) && !inv.getItem(k).isDamaged())
				n += inv.getItem(k).getCount();
		return n;
	}

	private List<Comercio.Linha> linhas() {
		return aba == 0 ? v.vende() : aba == 1 ? v.compra() : List.of();
	}

	private int larguraDetalhe() {
		return Math.min(150, pw * 36 / 100);
	}

	private int colunas() {
		return Math.max(1, (pw - larguraDetalhe() - 24) / CELULA);
	}

	private int fileiras() {
		return Math.max(1, (ph - 60) / CELULA);
	}

	private static void pedir(int acao, int i, int n) {
		ClientPacketDistributor.sendToServer(new Comercio.Pedido(acao, i, n));
	}

	// ================================================================ Desenho

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		this.mx = mx;
		this.my = my;
		areas.clear();
		int cor = loja.cor;
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF000000 | escura(cor, 0.62F), 0xFF000000 | escura(cor, 0.38F));
		for (int x = 0; x < pw; x += 16) // toldo da loja
			g.fill(px + x, py + 22, px + Math.min(pw, x + 8), py + 26, 0xFF000000 | cor);
		g.outline(px, py, pw, ph, 0xFF000000 | escura(cor, 0.8F));
		g.text(font, loja.nome(), px + 9, py + 7, 0xFFFFFFFF, true);
		String s = Carteira.nome(saldo());
		int sx = px + pw - 10 - font.width(s);
		g.fakeItem(new ItemStack(RegistroComercio.VINTEM.get()), sx - 19, py + 3);
		g.text(font, s, sx, py + 7, OURO, true);

		int x = px + 8;
		for (int i = 0; i < ABAS.length; i++) {
			if (loja == Loja.BANCO && i != 2 || i == 1 && v.compra().isEmpty() || i == 3 && v.servico().isEmpty())
				continue;
			int w = font.width(ABAS[i]) + 14, k = i;
			botao(g, x, py + 31, w, 15, ABAS[i], aba == i ? 0xFF000000 | escura(cor, 0.55F) : 0xFF202C4A, true, () -> {
				aba = k;
				escolhido = rolagem = 0;
			});
			x += w + 3;
		}
		if (v.divida() > 0)
			g.text(font, "Falta pagar: " + v.divida(), px + pw - 10 - font.width("Falta pagar: " + v.divida()), py + 35, VERMELHO);
		switch (aba) {
			case 2 -> dinheiro(g);
			case 3 -> servico(g);
			default -> prateleira(g);
		}
	}

	private void prateleira(GuiGraphicsExtractor g) {
		List<Comercio.Linha> l = linhas();
		int col = colunas(), x0 = px + 8, y0 = py + 52, total = (l.size() + col - 1) / col;
		rolagem = Mth.clamp(rolagem, 0, Math.max(0, total - fileiras()));
		escolhido = Mth.clamp(escolhido, 0, Math.max(0, l.size() - 1));
		for (int i = rolagem * col; i < l.size() && i / col - rolagem < fileiras(); i++) {
			var o = l.get(i);
			int x = x0 + i % col * CELULA, y = y0 + (i / col - rolagem) * CELULA, w = CELULA - 3, k = i;
			boolean em = mx >= x && mx < x + w && my >= y && my < y + w, pode = aba == 0 ? o.resta() != 0 && saldo() >= o.preco() : tenho(o.item().getItem()) >= o.item().getCount();
			g.fillGradient(x, y, x + w, y + w, em ? 0xFF35486F : 0xFF25324F, em ? 0xFF24345A : 0xFF18223A);
			g.outline(x, y, w, w, i == escolhido ? 0xFF000000 | loja.cor : 0x40FFFFFF);
			item(g, o.item(), x + w / 2, y + 16, 1.5F);
			if (o.item().getCount() > 1)
				g.text(font, "×" + o.item().getCount(), x + w - 2 - font.width("×" + o.item().getCount()), y + 22, 0xFFFFFFFF, true);
			String p = o.resta() == 0 ? "acabou" : "" + o.preco();
			g.text(font, p, x + (w - font.width(p)) / 2, y + w - 11, o.resta() == 0 ? SUAVE : pode ? OURO : VERMELHO, true);
			if (o.promocao() && o.resta() != 0) {
				g.fill(x, y, x + 9, y + 10, 0xFFC8402F);
				g.text(font, "%", x + 2, y + 1, 0xFFFFFFFF);
			}
			areas.add(new Area(x, y, w, w, () -> escolhido = k));
		}
		if (total > fileiras()) {
			int bx = x0 + col * CELULA, bh = fileiras() * CELULA - 3, h = Math.max(12, bh * fileiras() / total);
			g.fill(bx, y0, bx + 3, y0 + bh, 0x50000000);
			g.fill(bx, y0 + (bh - h) * rolagem / Math.max(1, total - fileiras()), bx + 3, y0 + (bh - h) * rolagem / Math.max(1, total - fileiras()) + h, 0xFF000000 | loja.cor);
		}
		if (l.isEmpty())
			return;
		// Destaque
		var o = l.get(escolhido);
		int w = larguraDetalhe(), x = px + pw - w - 8, y = y0, h = ph - 60;
		g.fillGradient(x, y, x + w, y + h, 0xFF2A3A5E, 0xFF141D34);
		g.outline(x, y, w, h, 0x60FFFFFF);
		item(g, o.item(), x + w / 2, y + 34 , 3.4F);
		int ty = y + 68;
		for (var parte : font.split(o.item().getHoverName(), w - 10)) {
			g.text(font, parte, x + (w - font.width(parte)) / 2, ty, CLARO);
			ty += 10;
		}
		String q = (o.item().getCount() > 1 ? o.item().getCount() + " por " : "") + Carteira.nome(o.preco());
		g.text(font, q, x + (w - font.width(q)) / 2, ty + 2, OURO);
		int tem = tenho(o.item().getItem()), lotes = tem / o.item().getCount();
		String r = aba == 1 ? "Você tem " + tem : o.resta() == 0 ? "Volte amanhã" : o.promocao() ? "Oferta do dia" : o.resta() == 1 ? "Último de hoje" : "Restam " + o.resta() + " hoje";
		g.text(font, r, x + (w - font.width(r)) / 2, ty + 13, o.promocao() ? VERDE : SUAVE);
		int by = y + h - 19, bw = (w - 15) / 2, i = escolhido;
		if (aba == 0) {
			boolean pode = o.resta() != 0 && saldo() >= o.preco();
			botao(g, x + 5, by, o.resta() > 1 ? bw : w - 10, 14, "Comprar", 0xFF2F6B45, pode, () -> pedir(Comercio.COMPRAR, i, 1));
			if (o.resta() > 1)
				botao(g, x + 10 + bw, by, bw, 14, "Levar 4", 0xFF2F6B45, pode, () -> pedir(Comercio.COMPRAR, i, 4));
		} else {
			botao(g, x + 5, by, bw, 14, "Vender", 0xFF7A5A24, lotes > 0, () -> pedir(Comercio.VENDER, i, 1));
			botao(g, x + 10 + bw, by, bw, 14, "Tudo", 0xFF7A5A24, lotes > 0, () -> pedir(Comercio.VENDER, i, 64));
		}
		if (mx >= x && mx < x + w && my >= y && my < y + 66)
			g.setTooltipForNextFrame(font, o.item(), mx, my);
	}

	private void dinheiro(GuiGraphicsExtractor g) {
		int x = px + 12, y = py + 56, w = pw - 24, meio = x + w / 2 + 4, bw = w / 2 - 4;
		cartao(g, x, y, bw, 66, new ItemStack(Items.EMERALD), "Trocar esmeraldas", "Você tem " + tenho(Items.EMERALD));
		botao(g, x + 6, y + 46, bw / 2 - 8, 14, "1 → " + Carteira.COMPRA_ESMERALDA, 0xFF2F6B45, tenho(Items.EMERALD) > 0, () -> pedir(Comercio.TROCAR_ESMERALDA, 0, 1));
		botao(g, x + bw / 2 + 2, y + 46, bw / 2 - 8, 14, "Todas", 0xFF2F6B45, tenho(Items.EMERALD) > 0, () -> pedir(Comercio.TROCAR_ESMERALDA, 0, 64));
		cartao(g, meio, y, bw, 66, new ItemStack(Items.EMERALD), "Comprar esmeraldas", Carteira.VENDE_ESMERALDA + " vinténs cada");
		botao(g, meio + 6, y + 46, bw / 2 - 8, 14, "1", 0xFF7A5A24, saldo() >= Carteira.VENDE_ESMERALDA, () -> pedir(Comercio.PEDIR_ESMERALDA, 0, 1));
		botao(g, meio + bw / 2 + 2, y + 46, bw / 2 - 8, 14, "10", 0xFF7A5A24, saldo() >= Carteira.VENDE_ESMERALDA * 10, () -> pedir(Comercio.PEDIR_ESMERALDA, 0, 10));
		y += 72;
		cartao(g, x, y, bw, 66, new ItemStack(RegistroComercio.CEDULA_10.get()), "Sacar em dinheiro", "Para dar ou guardar");
		int[] valores = {10, 50, 200};
		for (int i = 0; i < 3; i++) {
			int q = valores[i], b = (bw - 16) / 3;
			botao(g, x + 6 + i * (b + 2), y + 46, b, 14, "" + q, 0xFF2C4C7A, saldo() >= q, () -> pedir(Comercio.SACAR, 0, q));
		}
		int mao = tenho(RegistroComercio.VINTEM.get()) + 10 * tenho(RegistroComercio.CEDULA_10.get()) + 50 * tenho(RegistroComercio.CEDULA_50.get());
		cartao(g, meio, y, bw, 66, new ItemStack(RegistroComercio.CEDULA_50.get()), "Guardar na carteira", "Na mochila: " + Carteira.nome(mao));
		botao(g, meio + 6, y + 46, bw - 12, 14, "Guardar tudo", 0xFF2C4C7A, mao > 0, () -> pedir(Comercio.GUARDAR, 0, 1));
		if (y + 88 < py + ph) {
			String t = "Passe, prece e atendimento espiritual são sempre de graça.";
			g.text(font, t, px + (pw - font.width(t)) / 2, py + ph - 14, SUAVE);
		}
	}

	private void servico(GuiGraphicsExtractor g) {
		int x = px + 12, y = py + 58, w = pw - 24;
		g.fillGradient(x, y, x + w, y + 104, 0xFF2A3A5E, 0xFF141D34);
		g.outline(x, y, w, 104, 0x60FFFFFF);
		item(g, new ItemStack(RegistroComercio.ENCOMENDA.get()), x + 44, y + 44, 3.6F);
		g.text(font, v.andamento() ? "Entrega em andamento" : "Precisamos de alguém para uma entrega", x + 88, y + 12, OURO);
		int ty = y + 28;
		for (var l : font.split(Component.literal("Destino: " + v.servico()), w - 98)) {
			g.text(font, l, x + 88, ty, CLARO);
			ty += 10;
		}
		g.text(font, "Pagamento: " + Carteira.nome(v.paga()), x + 88, ty + 4, CLARO);
		g.text(font, "No prazo, com gorjeta. Vale ir a pé, de bicicleta…", x + 88, ty + 16, SUAVE);
		if (v.andamento())
			botao(g, x + 88, y + 82, 110, 15, "Devolver a encomenda", 0xFF7A3A2C, true, () -> pedir(Comercio.DESISTIR, 0, 1));
		else
			botao(g, x + 88, y + 82, 110, 15, "Aceitar o serviço", 0xFF2F6B45, true, () -> {
				pedir(Comercio.SERVICO, 0, 1);
				onClose();
			});
	}

	private void cartao(GuiGraphicsExtractor g, int x, int y, int w, int h, ItemStack i, String nome, String sub) {
		g.fillGradient(x, y, x + w, y + h, 0xFF2A3A5E, 0xFF141D34);
		g.outline(x, y, w, h, 0x50FFFFFF);
		item(g, i, x + 22, y + 22, 1.8F);
		g.text(font, nome, x + 42, y + 11, CLARO);
		g.text(font, sub, x + 42, y + 24, SUAVE);
	}

	/** Ícone centrado em (cx, cy), ampliado. */
	private static void item(GuiGraphicsExtractor g, ItemStack i, int cx, int cy, float k) {
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().scale(k, k);
		g.fakeItem(i, -8, -8);
		g.pose().popMatrix();
	}

	private void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String texto, int cor, boolean ligado, Runnable fazer) {
		boolean em = ligado && mx >= x && mx < x + w && my >= y && my < y + h;
		g.fill(x, y, x + w, y + h, !ligado ? 0xFF262C3A : em ? 0xFF000000 | escura(cor, 1.35F) : cor);
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x50FFFFFF);
		g.text(font, texto, x + (w - font.width(texto)) / 2, y + (h - 8) / 2 + 1, ligado ? 0xFFFFFFFF : 0xFF7A8294);
		if (ligado)
			areas.add(new Area(x, y, w, h, fazer));
	}

	private static int escura(int c, float f) {
		return Math.min(255, (int) ((c >> 16 & 255) * f)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * f)) << 8 | Math.min(255, (int) ((c & 255) * f));
	}

	// ================================================================ Entrada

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
	public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
		if (minecraft.options.keyInventory.matches(e)) {
			onClose();
			return true;
		}
		return super.keyPressed(e);
	}
}
