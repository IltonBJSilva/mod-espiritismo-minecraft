package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.MensagensTerra;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

/** O globo de cristal: escolhe-se alguém da Terra, a pessoa aparece no vidro e recebe um pensamento bom. */
public class TelaGlobo extends TelaAparelho {
	/** Quem aparece no globo do mundo, só para este jogador, por algum tempo depois de fechar a tela. */
	@Nullable
	private static BlockPos ondeGlobo;
	@Nullable
	private static Identifier quemGlobo;
	private static long globoAte;

	private int escolha, frase, rolagem;
	private long desde = Util.getMillis();

	TelaGlobo(Pacotes.Mostrar m) {
		super(m, 0x7FC8F0);
	}

	@Nullable
	static Identifier noGlobo(BlockPos p) {
		return p.equals(ondeGlobo) && Util.getMillis() < globoAte ? quemGlobo : null;
	}

	private ListTag pessoas() {
		return d.getListOrEmpty("pessoas");
	}

	@Nullable
	private static Identifier skin(CompoundTag c) {
		String v = c.getStringOr("visual", "");
		if (!v.isEmpty())
			return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/cidadaos/" + v + ".png");
		String k = c.getStringOr("chave", "");
		if (!k.startsWith("jogador:") || Minecraft.getInstance().getConnection() == null)
			return null;
		PlayerInfo i = Minecraft.getInstance().getConnection().getPlayerInfo(UUID.fromString(k.substring(8)));
		return i == null ? null : i.getSkin().body().texturePath();
	}

	/** Para as gravações. */
	public static void demonstrar(int pessoa, int frase) {
		if (Minecraft.getInstance().screen instanceof TelaGlobo t) {
			t.escolher(pessoa);
			t.frase = frase;
		}
	}

	private void escolher(int i) {
		escolha = i;
		desde = Util.getMillis();
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		ListTag l = pessoas();
		escolha = Mth.clamp(escolha, 0, l.size());
		int lw = Math.min(118, w * 30 / 100), cabem = (h - 2) / 22;
		rolagem = Mth.clamp(rolagem, 0, Math.max(0, l.size() + 1 - cabem));
		for (int i = rolagem; i <= l.size() && i - rolagem < cabem; i++) {
			int yy = y + (i - rolagem) * 22, k = i;
			cartao(g, x, yy, lw, 20, i == escolha);
			String nome = i == l.size() ? "Quem sente saudade" : l.getCompoundOrEmpty(i).getStringOr("nome", "");
			g.text(font, font.plainSubstrByWidth(nome, lw - 10), x + 6, yy + 6, i == escolha ? CLARO : SUAVE);
			area(x, yy, lw, 20, () -> escolher(k));
		}
		CompoundTag c = escolha < l.size() ? l.getCompoundOrEmpty(escolha) : new CompoundTag();
		Identifier s = skin(c);
		ondeGlobo = pos;
		quemGlobo = s;
		globoAte = Util.getMillis() + 15000;
		// O globo, no meio.
		int gw = Math.min(118, h - 70), gx = x + lw + 12 + 8, gy = y + 6, cx = gx + gw / 2, cy = gy + gw / 2;
		float a = Math.min(1, (Util.getMillis() - desde) / 900F), t = seg();
		imagem(g, "halo", gx - 26, gy - 26, gw + 52, gw + 52, alfa(0x8FD8FF, .55F + .12F * Mth.sin(t * 1.4F)));
		esfera(g, cx, cy, gw / 2, t);
		if (s != null) {
			figura(g, s, cx, gy + gw * 14 / 100, gw * 74 / 100, a);
			for (int i = 0; i < 5; i++) { // a névoa se abre
				float f = (1 - a) * (gw / 2F);
				g.fill(cx - gw / 2 + 10, (int) (cy - f), cx + gw / 2 - 10, (int) (cy + f), alfa(0xBFE8FF, .1F));
			}
		}
		imagem(g, "anel", cx - gw * 62 / 100, cy - gw * 62 / 100, gw * 124 / 100, gw * 124 / 100, alfa(0xDFF6FF, .9F));
		centro(g, c.getStringOr("nome", "A Terra, de longe"), cx, gy + gw + 6, OURO);
		if (c.contains("sub"))
			centro(g, c.getStringOr("sub", ""), cx, gy + gw + 16, SUAVE);
		// À direita, o que se vê e o que se pode dizer.
		int dx = gx + gw + 18, dw = x + w - dx, yy = y + 2;
		yy = texto(g, c.getStringOr("fazendo", l.isEmpty() ? "Faça amizades nas cidades da Terra, e elas aparecem aqui. Enquanto isso, o seu carinho alcança quem sente a sua falta." : "Um carinho para quem sente a sua falta, sem dizer o nome."), dx, yy, dw, CLARO) + 6;
		boolean enviou = d.getBooleanOr("enviou", false), pode = d.getLongOr("horas", 0) >= Horas.PARA_O_GLOBO && !enviou;
		for (int i = 0; i < MensagensTerra.FRASES.length; i++) {
			int k = i, fh = font.split(net.minecraft.network.chat.Component.literal(MensagensTerra.FRASES[i]), dw - 12).size() * 10 + 5;
			cartao(g, dx, yy, dw, fh, i == frase);
			texto(g, MensagensTerra.FRASES[i], dx + 6, yy + 4, dw - 12, i == frase ? CLARO : SUAVE);
			area(dx, yy, dw, fh, () -> frase = k);
			yy += fh + 3;
		}
		botao(g, dx, yy + 2, dw, 17, enviou ? "Já seguiu hoje" : "Enviar o pensamento", pode, () -> pedir(Tecnologia.PENSAR, escolha < l.size() ? c.getStringOr("chave", "") : "saudade", frase));
		if (!enviou && !pode)
			texto(g, "Sirva 1 hora antes de pedir.", dx, yy + 23, dw, SUAVE);
	}

	/** Esfera de névoa em faixas, com sombra nas bordas. */
	private static void esfera(GuiGraphicsExtractor g, int cx, int cy, int r, float t) {
		for (int k = -r; k < r; k += 2) {
			int m = (int) Math.sqrt(Math.max(0, r * r - k * k));
			float f = 1 - Math.abs(k + r * .25F) / r * .7F;
			g.fillGradient(cx - m, cy + k, cx + m, cy + k + 2, alfa(tom(0x4C86B4, .45F + f * .6F), .95F), alfa(tom(0x4C86B4, .45F + f * .6F), .95F));
		}
		for (int i = 0; i < 3; i++)
			imagem(g, "halo", (int) (cx - r * .8F + Mth.sin(t * .5F + i * 2) * r * .25F), (int) (cy - r * .8F + Mth.cos(t * .4F + i * 2) * r * .2F), (int) (r * 1.6F), (int) (r * 1.6F), alfa(0xBFE8FF, .22F));
	}

	/** A pessoa de frente, montada com as faces da skin (as duas camadas). */
	static void figura(GuiGraphicsExtractor g, Identifier s, int cx, int y, int alto, float a) {
		float k = alto / 32F;
		int c = alfa(0xFFFFFF, a);
		int[][] partes = {{-4, 0, 8, 8, 8, 8}, {-4, 8, 8, 12, 20, 20}, {-8, 8, 4, 12, 44, 20}, {4, 8, 4, 12, 36, 52}, {-4, 20, 4, 12, 4, 20}, {0, 20, 4, 12, 20, 52}, {-4, 0, 8, 8, 40, 8}, {-4, 8, 8, 12, 20, 36}, {-8, 8, 4, 12, 44, 36},
				{4, 8, 4, 12, 52, 52}, {-4, 20, 4, 12, 4, 36}, {0, 20, 4, 12, 4, 52}};
		for (int[] p : partes) {
			int x0 = Math.round(cx + p[0] * k), y0 = Math.round(y + p[1] * k), x1 = Math.round(cx + (p[0] + p[2]) * k), y1 = Math.round(y + (p[1] + p[3]) * k);
			g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, s, x0, y0, p[4], p[5], x1 - x0, y1 - y0, p[2], p[3], 64, 64, c);
		}
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		rolagem -= (int) Math.signum(dy);
		return true;
	}
}
