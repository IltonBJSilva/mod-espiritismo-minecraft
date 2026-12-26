package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;

/** Revelar a foto: filtro, moldura e legenda, com a imagem como ela vai ficar. */
public class TelaRevelar extends TelaBase {
	static final int W = 960, H = 540;
	private static final String[] FILTROS = {"Natural", "Quente", "Frio", "Antiga", "Preto e branco", "Sonho"}, MOLDURAS = {"Sem moldura", "Branca", "Madeira", "Cinema"};
	private static final Identifier PREVIA = Identifier.fromNamespaceAndPath(RegistroLazer.NS, "foto_previa");
	private static CompoundTag contexto = new CompoundTag();

	private final NativeImage original;
	private DynamicTexture previa;
	private int filtro, moldura;
	private EditBox legenda;
	private String escrita = "", aviso = "";
	private boolean mexeu;

	TelaRevelar(NativeImage original) {
		super("Revelar", 400, 236);
		this.original = original;
	}

	static void contexto(CompoundTag d) {
		contexto = d;
	}

	/** Recorta em 16:9 e reduz, com média dos pontos. */
	static NativeImage cortar(NativeImage im) {
		int w = im.getWidth(), h = im.getHeight(), cw = Math.min(w, h * W / H), ch = Math.min(h, w * H / W);
		NativeImage r = new NativeImage(W, H, false);
		im.resizeSubRectTo((w - cw) / 2, (h - ch) / 2, cw, ch, r);
		return r;
	}

	private static int tom(int c, int filtro, float x, float y) {
		float r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, l = r * 0.3F + g * 0.59F + b * 0.11F, v = 1F - 0.55F * Math.max(0F, x * x + y * y - 0.45F);
		switch (filtro) {
			case 1 -> {
				r = r * 1.08F + 10;
				g = g * 1.01F + 3;
				b *= 0.86F;
			}
			case 2 -> {
				r *= 0.88F;
				g *= 0.99F;
				b = b * 1.08F + 10;
			}
			case 3 -> {
				r = (l * 1.05F + 26) * v;
				g = (l * 0.92F + 14) * v;
				b = l * 0.7F * v;
			}
			case 4 -> r = g = b = (l - 128) * 1.15F + 130;
			case 5 -> {
				r = r * 0.72F + 82 * 0.9F;
				g = g * 0.74F + 68 * 0.9F;
				b = b * 0.76F + 84 * 0.9F;
			}
			default -> {
			}
		}
		return 0xFF000000 | Mth.clamp((int) r, 0, 255) << 16 | Mth.clamp((int) g, 0, 255) << 8 | Mth.clamp((int) b, 0, 255);
	}

	private int ponto(int x, int y) {
		int d = Math.min(Math.min(x, W - 1 - x), Math.min(y, H - 1 - y));
		if (moldura == 1 && (d < 22 || y > H - 64))
			return 0xFFF6F2E8;
		if (moldura == 2 && d < 26)
			return d > 22 ? 0xFFE8C878 : 0xFF000000 | escura(0x7A4E2C, 0.86F + 0.18F * Mth.sin((d < 26 && (y < 26 || y > H - 27) ? y : x) * 0.9F) + (d < 3 ? -0.3F : 0));
		if (moldura == 3 && (y < 62 || y > H - 63))
			return 0xFF0A0A0C;
		return tom(original.getPixel(x, y), filtro, x * 2F / W - 1, y * 2F / H - 1);
	}

	private void refazer() {
		if (previa == null) {
			previa = new DynamicTexture(() -> "foto do álbum", W, H, false);
			minecraft.getTextureManager().register(PREVIA, previa);
		}
		NativeImage p = previa.getPixels();
		for (int y = 0; y < H; y++)
			for (int x = 0; x < W; x++)
				p.setPixel(x, y, ponto(x, y));
		previa.upload();
	}

	/** Para o robô. */
	public void escolher(int filtro, int moldura) {
		this.filtro = filtro;
		this.moldura = moldura;
		refazer();
	}

	private String sugestao() {
		String gente = contexto.getStringOr("gente", ""), festa = contexto.getStringOr("festa", ""), lugar = contexto.getStringOr("lugar", "");
		String s = !festa.isEmpty() ? festa : !gente.isEmpty() ? "Com " + gente : !lugar.isEmpty() ? lugar : "Um dia bom";
		return s.length() > 60 ? s.substring(0, 60) : s;
	}

	@Override
	protected void init() {
		super.init();
		if (previa == null)
			refazer();
		legenda = new EditBox(font, px + 8, py + ph - 44, pw - 124, 16, Component.literal("Legenda"));
		legenda.setMaxLength(60);
		legenda.setValue(mexeu ? escrita : sugestao());
		addRenderableWidget(legenda);
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		if (!mexeu && legenda.getValue().equals("Um dia bom") && !contexto.isEmpty())
			legenda.setValue(sugestao()); // a resposta do servidor chegou depois
		if (!legenda.getValue().equals(sugestao()))
			mexeu = true;
		escrita = legenda.getValue();
		moldura(g, "Revelar a foto", 0x5A8AC0);
		int w = pw - 124, h = Math.min(w * H / W, ph - 82), lw = h * W / H, x = px + 8 + (w - lw) / 2, y = py + 30;
		g.blit(PREVIA, x, y, x + lw, y + h, 0F, 1F, 0F, 1F);
		g.outline(x - 1, y - 1, lw + 2, h + 2, 0x60FFFFFF);
		int cx = px + pw - 108, by = py + 30;
		for (int i = 0; i < FILTROS.length; i++) {
			int k = i;
			botao(g, cx, by, 100, 13, FILTROS[i], filtro == i ? 0x4A6A9A : 0x202C4A, true, () -> escolher(k, moldura));
			by += 15;
		}
		by += 5;
		for (int i = 0; i < MOLDURAS.length; i++) {
			int k = i;
			botao(g, cx, by, 100, 13, MOLDURAS[i], moldura == i ? 0x7A5A30 : 0x202C4A, true, () -> escolher(filtro, k));
			by += 15;
		}
		botao(g, cx, py + ph - 44, 100, 16, "Guardar no álbum", 0x2F6B45, true, this::guardar);
		botao(g, cx, py + ph - 24, 100, 16, "Descartar", 0x4A3A3A, true, this::onClose);
		g.text(font, aviso.isEmpty() ? contexto.getStringOr("data", "") : aviso, px + 8, py + ph - 20, SUAVE, false);
	}

	public void guardar() {
		Album.Foto f = new Album.Foto();
		f.legenda = legenda.getValue().strip();
		f.lugar = contexto.getStringOr("lugar", "");
		f.gente = contexto.getStringOr("gente", "");
		f.data = contexto.getStringOr("data", "");
		try {
			Album.guardar(previa.getPixels(), f);
			minecraft.setScreen(new TelaAlbum());
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Foto não guardada: {}", e.toString());
			aviso = "Não foi possível guardar no disco.";
		}
	}

	@Override
	public void removed() {
		if (previa != null)
			minecraft.getTextureManager().release(PREVIA);
		previa = null;
		original.close();
		contexto = new CompoundTag();
	}
}
