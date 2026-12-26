package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;

import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;

/** O álbum: duas fotos por abertura, com legenda que se pode reescrever. Só as fotos à vista ficam na memória. */
public class TelaAlbum extends TelaBase {
	private static final int TINTA = 0xFF4A3828, CLARA = 0xFF8A7458;
	private final List<Album.Foto> fotos = Album.ler();
	private final EditBox[] legendas = new EditBox[2];
	private final @Nullable Identifier[] imagens = new Identifier[2];
	private int pagina = Math.max(0, (fotos.size() - 1) / 2), apagar = -1;

	public TelaAlbum() {
		super("Meu álbum", 420, 226);
	}

	private Album.@Nullable Foto foto(int lado) {
		int i = pagina * 2 + lado;
		return i < fotos.size() ? fotos.get(i) : null;
	}

	private int x(int lado) {
		return px + 14 + lado * (pw / 2);
	}

	private int larg() {
		return pw / 2 - 28;
	}

	private int alt() {
		return Math.min(larg() * 9 / 16, ph - 100);
	}

	private void soltar() {
		for (int i = 0; i < 2; i++) {
			if (imagens[i] != null)
				minecraft.getTextureManager().release(imagens[i]);
			imagens[i] = null;
		}
	}

	private void guardar() {
		boolean mudou = false;
		for (int i = 0; i < 2; i++) {
			Album.Foto f = foto(i);
			if (f != null && legendas[i] != null && !legendas[i].getValue().equals(f.legenda)) {
				f.legenda = legendas[i].getValue();
				mudou = true;
			}
		}
		if (mudou)
			gravar();
	}

	private void gravar() {
		try {
			Album.gravar(fotos);
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Álbum não gravado: {}", e.toString());
		}
	}

	private void ir(int p) {
		guardar();
		pagina = p;
		apagar = -1;
		rebuildWidgets();
	}

	@Override
	protected void init() {
		super.init();
		soltar();
		for (int i = 0; i < 2; i++) {
			legendas[i] = null;
			Album.Foto f = foto(i);
			if (f == null)
				continue;
			try (InputStream in = Files.newInputStream(Album.pasta().resolve(f.arquivo))) {
				NativeImage im = NativeImage.read(in);
				imagens[i] = Identifier.fromNamespaceAndPath(RegistroLazer.NS, "album_" + i);
				minecraft.getTextureManager().register(imagens[i], new DynamicTexture(() -> "álbum", im));
			} catch (Exception e) {
				imagens[i] = null; // o arquivo foi tirado da pasta
			}
			legendas[i] = new EditBox(font, x(i), py + 36 + alt(), larg(), 14, Component.literal("Legenda"));
			legendas[i].setMaxLength(60);
			legendas[i].setValue(f.legenda);
			addRenderableWidget(legendas[i]);
		}
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		g.fill(px - 4, py - 4, px + pw + 4, py + ph + 4, 0xFF5A3424);
		g.outline(px - 4, py - 4, pw + 8, ph + 8, 0xFFD8B060);
		g.fillGradient(px, py, px + pw, py + ph, 0xFFF4EBD6, 0xFFE8DABC);
		g.fillGradient(px + pw / 2 - 7, py, px + pw / 2, py + ph, 0x00000000, 0x30000000);
		g.fill(px + pw / 2, py, px + pw / 2 + 1, py + ph, 0x50000000);
		g.text(font, "Meu álbum", px + 14, py + 10, TINTA, false);
		String n = fotos.size() + (fotos.size() == 1 ? " foto" : " fotos");
		g.text(font, n, px + pw - 14 - font.width(n), py + 10, CLARA, false);
		if (fotos.isEmpty()) {
			String t = "O álbum ainda está em branco. Aperte " + ClienteLazer.FOTO.getTranslatedKeyMessage().getString() + " para tirar a primeira foto.";
			paragrafo(g, t, px + 14, py + 40, pw / 2 - 28, TINTA);
		}
		for (int i = 0; i < 2; i++) {
			Album.Foto f = foto(i);
			if (f == null)
				continue;
			int x = x(i), w = larg(), h = alt(), y = py + 28, k = i;
			g.fill(x - 4, y - 4, x + w + 4, y + h + 24, 0x30000000);
			g.fill(x - 5, y - 5, x + w + 3, y + h + 23, 0xFFFDFBF4);
			if (imagens[i] != null)
				g.blit(imagens[i], x, y, x + w, y + h, 0F, 1F, 0F, 1F);
			else {
				g.fill(x, y, x + w, y + h, 0xFFD8D0C0);
				g.text(font, "Arquivo não encontrado", x + 6, y + 6, TINTA, false);
			}
			int ty = y + h + 29;
			g.text(font, font.plainSubstrByWidth(f.data, w), x, ty, CLARA, false);
			if (!f.lugar.isEmpty())
				g.text(font, font.plainSubstrByWidth(f.lugar, w), x, ty + 10, TINTA, false);
			if (!f.gente.isEmpty())
				g.text(font, font.plainSubstrByWidth("Na foto: " + f.gente, w), x, ty + 20, TINTA, false);
			botao(g, x + w - 60, py + ph - 22, 60, 14, apagar == i ? "Confirmar" : "Apagar", apagar == i ? 0xA03030 : 0x7A6248, true, () -> {
				if (apagar != k) {
					apagar = k;
					return;
				}
				try {
					Album.apagar(fotos, f);
				} catch (Exception e) {
					ModEspiritismoMinecraftMod.LOGGER.warn("Foto não apagada: {}", e.toString());
				}
				legendas[0] = legendas[1] = null;
				ir(Math.min(pagina, Math.max(0, (fotos.size() - 1) / 2)));
			});
		}
		int fim = Math.max(0, (fotos.size() - 1) / 2);
		botao(g, px + 14, py + ph - 22, 54, 14, "Anterior", 0x7A6248, pagina > 0, () -> ir(pagina - 1));
		botao(g, px + 72, py + ph - 22, 54, 14, "Próxima", 0x7A6248, pagina < fim, () -> ir(pagina + 1));
	}

	@Override
	public void removed() {
		guardar();
		soltar();
	}
}
