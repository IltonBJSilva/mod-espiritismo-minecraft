package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.som.client.ClienteSom;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;

/** O arquivo das memórias: a jornada do jogador em quadros de luz, um de cada vez, com os vizinhos nas margens. */
public class TelaArquivo extends TelaAparelho {
	private int atual;
	private float mostra;
	private long antes = Util.getMillis();

	TelaArquivo(Pacotes.Mostrar m) {
		super(m, 0xB9A4EC);
	}

	/** Para as gravações. */
	public static void demonstrar(int i) {
		if (net.minecraft.client.Minecraft.getInstance().screen instanceof TelaArquivo t)
			t.ir(i);
	}

	private void ir(int i) {
		int n = d.getListOrEmpty("memorias").size(), novo = Mth.clamp(i, 0, Math.max(0, n - 1));
		if (novo != atual)
			ClienteSom.livroPagina();
		atual = novo;
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		var l = d.getListOrEmpty("memorias");
		long agora = Util.getMillis();
		mostra += (atual - mostra) * Math.min(1, (agora - antes) / 140F);
		antes = agora;
		int qw = Math.min(200, w * 52 / 100), qh = h - 26, passo = qw + 12;
		imagem(g, "halo", x + w / 2 - 170, y - 10, 340, h, alfa(0xB9A4EC, .3F));
		g.enableScissor(x, y, x + w, y + qh);
		for (int i = 0; i < l.size(); i++) {
			float desl = i - mostra;
			int qx = Math.round(x + w / 2F - qw / 2F + desl * passo);
			if (qx > x + w || qx + qw < x)
				continue;
			quadro(g, l.getCompoundOrEmpty(i), qx, y, qw, qh, Math.max(0, 1 - Math.abs(desl) * .65F));
			int k = i;
			if (i != atual)
				area(Math.max(x, qx), y, Math.min(x + w, qx + qw) - Math.max(x, qx), qh, () -> ir(k));
		}
		g.disableScissor();
		int by = y + h - 19;
		botao(g, x, by, 26, 18, "<", atual > 0, () -> ir(atual - 1));
		botao(g, x + w - 26, by, 26, 18, ">", atual < l.size() - 1, () -> ir(atual + 1));
		for (int i = 0; i < l.size(); i++) {
			int bx = x + w / 2 - l.size() * 7 + i * 14, k = i;
			g.fill(bx + 3, by + 6, bx + 10, by + 12, i == atual ? 0xFFE4D6FF : 0x60FFFFFF);
			area(bx, by, 14, 18, () -> ir(k));
		}
	}

	private void quadro(GuiGraphicsExtractor g, CompoundTag c, int x, int y, int w, int h, float a) {
		g.fillGradient(x, y, x + w, y + h, 0xFF2C2A54, 0xFF15142C);
		for (int i = 0; i < w / 12; i++) // furos de filme
			for (int yy : new int[]{y + 3, y + h - 8})
				g.fill(x + 4 + i * 12, yy, x + 9 + i * 12, yy + 5, 0x70B9A4EC);
		int ih = Math.min((w - 12) * 9 / 16, h - 74);
		imagem(g, "cena_" + c.getStringOr("cena", "nosso_lar"), x + 6, y + 12, w - 12, ih, 0xFFFFFFFF);
		ItemStack s = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(c.getStringOr("icone", "minecraft:paper"))));
		g.fill(x + 12, y + ih - 8, x + 36, y + ih + 16, 0xE01A1838);
		g.outline(x + 12, y + ih - 8, 24, 24, OURO);
		item(g, s, x + 24, y + ih + 4, 1.1F);
		g.text(font, c.getStringOr("titulo", ""), x + 42, y + ih + 16, OURO);
		texto(g, c.getStringOr("texto", ""), x + 10, y + ih + 29, w - 20, CLARO);
		g.outline(x, y, w, h, 0xA0B9A4EC);
		g.fill(x, y, x + w, y + h, alfa(0x0A1022, (1 - a) * .7F));
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		ir(atual - (int) Math.signum(dy));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (e.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT || e.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT) {
			ir(atual + (e.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT ? 1 : -1));
			return true;
		}
		return super.keyPressed(e);
	}
}
