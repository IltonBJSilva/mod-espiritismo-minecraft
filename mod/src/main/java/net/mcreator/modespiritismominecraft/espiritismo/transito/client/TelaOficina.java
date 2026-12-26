package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Comercio;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.client.TelaLoja;
import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroItem;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ModeloCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Oficina;
import net.mcreator.modespiritismominecraft.espiritismo.transito.PacotesCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.RegistroTransito;
import net.mcreator.modespiritismominecraft.espiritismo.transito.VarianteCarro;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import org.jspecify.annotations.Nullable;

/** A Oficina: vitrine com o veículo em 3D girando, volta de teste, e os cuidados com o veículo estacionado por perto. */
public final class TelaOficina extends TelaRua {
	/** O balcão comum (vender peças, trocar dinheiro, entregas) foi pedido no lugar desta tela. */
	private static boolean balcao;

	private Comercio.Vitrine v;
	private int aba, escolhido, corEscolhida = -1;
	private @Nullable CarroEntity modelo;

	private TelaOficina(Comercio.Vitrine v) {
		super("Oficina", Loja.AUTOMOVEIS.cor, 440, 250);
		this.v = v;
		if (meu() != null && (meu().amassado() > 20 || meu().tanque() < 25 || meu().sujeira() > 60))
			aba = 1;
	}

	/** false se a vitrine é de outra loja ou se a pessoa está no balcão. */
	public static boolean receber(Comercio.Vitrine v) {
		Minecraft mc = Minecraft.getInstance();
		if (v.loja() != Loja.AUTOMOVEIS.ordinal() || mc.player == null)
			return false;
		if (mc.screen instanceof TelaLoja && balcao)
			return false;
		balcao = false;
		if (mc.screen instanceof TelaOficina t)
			t.v = v;
		else
			mc.setScreen(new TelaOficina(v));
		return true;
	}

	/** Para as gravações. */
	public static void demonstrar(int aba, int item) {
		if (Minecraft.getInstance().screen instanceof TelaOficina t) {
			t.aba = aba;
			t.escolhido = item;
		}
	}

	private @Nullable CarroEntity meu() {
		Minecraft mc = Minecraft.getInstance();
		CarroEntity melhor = null;
		for (CarroEntity c : mc.level.getEntitiesOfClass(CarroEntity.class, mc.player.getBoundingBox().inflate(Oficina.ALCANCE, 8, Oficina.ALCANCE)))
			if (!c.luz(CarroEntity.TESTE) && (melhor == null || c.distanceToSqr(mc.player) < melhor.distanceToSqr(mc.player)))
				melhor = c;
		return melhor;
	}

	private int saldo() {
		return Carteira.saldo(minecraft.player);
	}

	@Override
	protected String canto() {
		return Carteira.nome(saldo());
	}

	private static void pedir(int carro, int op, int valor) {
		ClientPacketDistributor.sendToServer(new PacotesCarro.Comando(carro, op, valor));
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g) {
		String[] abas = {"Vitrine", "Meu veículo", "Balcão"};
		int x = px + 8;
		for (int i = 0; i < 3; i++) {
			int w = font.width(abas[i]) + 14, k = i;
			botao(g, x, py + 30, w, 15, abas[i], aba == i ? tom(cor, 0.55F) : 0x202C4A, true, () -> {
				if (k == 2) {
					balcao = true;
					minecraft.setScreen(new TelaLoja(v));
				} else
					aba = k;
			});
			x += w + 3;
		}
		if (aba == 0)
			vitrine(g);
		else
			cuidados(g);
	}

	// ================================================================ Vitrine

	private void vitrine(GuiGraphicsExtractor g) {
		var l = v.vende();
		escolhido = Mth.clamp(escolhido, 0, l.size() - 1);
		int lx = px + 8, ly = py + 50, cel = 27, col = 5, lin = (l.size() + col - 1) / col;
		if (lin * cel > ph - 56)
			cel = (ph - 56) / lin;
		for (int i = 0; i < l.size(); i++) {
			var o = l.get(i);
			int x = lx + i % col * cel, y = ly + i / col * cel, w = cel - 2, k = i;
			boolean em = em(x, y, w, w);
			g.fillGradient(x, y, x + w, y + w, em ? 0xFF35486F : 0xFF25324F, em ? 0xFF24345A : 0xFF18223A);
			g.outline(x, y, w, w, i == escolhido ? 0xFF000000 | cor : 0x30FFFFFF);
			item(g, o.item(), x + w / 2, y + w / 2, w / 18F);
			area(x, y, w, w, () -> escolhido = k);
		}
		if (l.isEmpty() || !(l.get(escolhido).item().getItem() instanceof CarroItem item))
			return;
		var o = l.get(escolhido);
		int x = lx + col * cel + 6, y = ly, w = px + pw - 8 - x, h = ph - 58;
		caixa(g, x, y, w, h);
		VarianteCarro var = item.variante();
		if (modelo == null || modelo.variante() != var) {
			modelo = new CarroEntity(RegistroTransito.CARRO.get(), minecraft.level);
			modelo.preparar(var, null);
		}
		carro(g, modelo, x + 2, y + 14, w - 4, h - 84);
		meio(g, o.item().getHoverName().getString(), x + w / 2, y + 6, CLARO);
		ModeloCarro m = var.modelo;
		int by = y + h - 66, bw = (w - 24) / 3;
		barra(g, x + 6, by, bw, "Agilidade", "", m.ritmo() / 1.2F, 0x7FC0E8);
		barra(g, x + 12 + bw, by, bw, "Lugares", "" + m.lugares(), m.lugares() / 8F, 0xF0C860);
		barra(g, x + 18 + 2 * bw, by, bw, "Carga", m.temPortaMalas() ? "27" : "0", m.temPortaMalas() ? 1 : 0, 0x8FD98A);
		String p = o.resta() == 0 ? "Chega outro amanhã" : Carteira.nome(o.preco()) + (o.promocao() ? " · oferta" : "");
		meio(g, p, x + w / 2, y + h - 42, o.resta() == 0 ? SUAVE : saldo() >= o.preco() ? OURO : VERMELHO);
		int i = escolhido, meia = (w - 18) / 2;
		botao(g, x + 6, y + h - 24, meia, 17, "Volta de teste", 0x2C4C7A, true, () -> pedir(0, PacotesCarro.TESTAR, var.ordinal()));
		botao(g, x + 12 + meia, y + h - 24, meia, 17, "Comprar", 0x2F6B45, o.resta() != 0 && saldo() >= o.preco(), () -> ClientPacketDistributor.sendToServer(new Comercio.Pedido(Comercio.COMPRAR, i, 1)));
	}

	/** O veículo de verdade, girando devagar; o mouse em cima para o giro e inclina. */
	private void carro(GuiGraphicsExtractor g, CarroEntity c, int x, int y, int w, int h) {
		EntityRenderState s = minecraft.getEntityRenderDispatcher().getRenderer(c).createRenderState(c, 1F);
		if (!(s instanceof CarroRenderer.Estado e))
			return;
		e.lightCoords = LightCoordsUtil.FULL_BRIGHT;
		e.shadowPieces.clear();
		e.outlineColor = 0;
		e.feixe = false;
		e.luzes = true;
		e.yaw = em(x, y, w, h) ? (mx - x) * 360F / w : (System.currentTimeMillis() % 14000L) * 360F / 14000F + 30;
		ModeloCarro m = e.modelo;
		float k = (float) Math.min(w / (2.15 * m.meioComprimento + 0.3), h / (m.altura + 1.1 * m.meiaLargura));
		Quaternionf r = new Quaternionf().rotateZ((float) Math.PI).rotateX(-0.32F);
		g.fillGradient(x + w / 8, y + h - 12, x + w - w / 8, y + h - 4, 0x00000000, 0x50000000);
		g.entity(e, k, new Vector3f(0F, (float) m.altura / 2F, 0F), r, null, x, y, x + w, y + h);
	}

	// ================================================================ Meu veículo

	private void cuidados(GuiGraphicsExtractor g) {
		CarroEntity c = meu();
		int x = px + 8, y = py + 50, w = pw - 16, h = ph - 58;
		caixa(g, x, y, w, h);
		if (c == null) {
			meio(g, "Estacione seu veículo aqui perto", x + w / 2, y + h / 2 - 10, CLARO);
			meio(g, "para lavar, consertar, pintar e abastecer.", x + w / 2, y + h / 2 + 3, SUAVE);
			return;
		}
		int cw = w / 2 - 4, bx = x + cw + 6, bw = w - cw - 14;
		int antes = c.cor();
		if (corEscolhida >= 0)
			c.pintar(Oficina.CORES[corEscolhida]); // prévia só neste desenho
		carro(g, c, x + 2, y + 16, cw, h - 62);
		if (corEscolhida >= 0)
			c.pintar(antes);
		meio(g, c.getDisplayName().getString(), x + cw / 2, y + 6, CLARO);
		// Paleta
		int n = Oficina.CORES.length / 2, q = Math.min(17, (cw - 8) / n), px0 = x + (cw - n * q) / 2, py0 = y + h - 2 * q - 6;
		for (int i = 0; i < Oficina.CORES.length; i++) {
			int a = px0 + i % n * q, b = py0 + i / n * q, k = i, rgb = Oficina.CORES[i] < 0 ? ModeloCarro.cor(c.variante().aparencia) : Oficina.CORES[i];
			g.fill(a + 1, b + 1, a + q - 1, b + q - 1, 0xFF000000 | rgb);
			g.outline(a, b, q, q, corEscolhida == i ? 0xFFFFFFFF : em(a, b, q, q) ? 0xA0FFFFFF : 0x30FFFFFF);
			area(a, b, q, q, () -> corEscolhida = corEscolhida == k ? -1 : k);
		}
		int ty = y + 8, passo = (h - 14) / 4;
		if (PainelCarro.temTanque(c))
			linha(g, c, bx, ty, bw, c.modelo() == ModeloCarro.PATINETE ? "Bateria" : "Combustível", c.tanque(), c.tanque() < 25 ? 0xE8826B : 0xF0C860, "Encher", PacotesCarro.ABASTECER, 0);
		linha(g, c, bx, ty + passo, bw, "Limpeza", 100 - c.sujeira(), 0x7FC0E8, "Lavar", PacotesCarro.LAVAR, 0);
		linha(g, c, bx, ty + 2 * passo, bw, "Lataria", 100 - c.amassado(), 0x8FD98A, "Consertar", PacotesCarro.CONSERTAR, 0);
		int b = ty + 3 * passo;
		g.text(font, "Pintura", bx, b, CLARO);
		g.text(font, corEscolhida < 0 ? "escolha uma cor" : "ficou bom?", bx, b + 11, SUAVE);
		botao(g, bx + bw - 78, b + 1, 78, 16, "Pintar · " + Oficina.PINTURA, 0x7A4FA3, corEscolhida >= 0 && Oficina.CORES[corEscolhida] != c.cor() && saldo() >= Oficina.PINTURA, () -> {
			pedir(c.getId(), PacotesCarro.PINTAR, corEscolhida);
			corEscolhida = -1;
		});
	}

	private void linha(GuiGraphicsExtractor g, CarroEntity c, int x, int y, int w, String nome, int valor, int cor, String acao, int op, int arg) {
		int preco = Oficina.preco(c, op);
		barra(g, x, y, w - 84, nome, valor + "%", valor / 100F, cor);
		boolean cortesia = op == PacotesCarro.ABASTECER && c.tanque() < Oficina.CORTESIA && saldo() < preco;
		botao(g, x + w - 78, y + 1, 78, 16, preco == 0 ? "Em ordem" : cortesia ? "Cortesia" : acao + " · " + preco, 0x2F6B45, preco > 0 && (cortesia || saldo() >= preco), () -> pedir(c.getId(), op, arg));
	}

	@Override
	public void onClose() {
		balcao = false;
		super.onClose();
	}
}
