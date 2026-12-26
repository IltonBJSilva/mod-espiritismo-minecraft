package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Fotos guardadas no computador do jogador, uma pasta por mundo: {@code espiritismo_album/<mundo>/}. Nada vai para o mundo salvo. */
public final class Album {
	/** Uma foto, como fica em album.json. */
	public static final class Foto {
		public String arquivo = "", legenda = "", lugar = "", gente = "", data = "";
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	private Album() {
	}

	public static Path pasta() {
		Minecraft mc = Minecraft.getInstance();
		String n = mc.getSingleplayerServer() != null ? mc.getSingleplayerServer().getWorldData().getLevelName() : mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "mundo";
		n = n.replaceAll("[^\\p{L}\\p{N} _-]", "_").strip();
		return mc.gameDirectory.toPath().resolve("espiritismo_album").resolve(n.isEmpty() ? "mundo" : n);
	}

	public static List<Foto> ler() {
		Path a = pasta().resolve("album.json");
		if (!Files.exists(a))
			return new ArrayList<>();
		try {
			List<Foto> l = GSON.fromJson(Files.readString(a), new TypeToken<List<Foto>>() {
			}.getType());
			return l == null ? new ArrayList<>() : l;
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Álbum ilegível ({}); as fotos continuam na pasta", e.toString());
			try { // não perde o que havia
				Files.copy(a, pasta().resolve("album_ilegivel.json"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException x) {
				ModEspiritismoMinecraftMod.LOGGER.warn("Álbum: cópia falhou ({})", x.toString());
			}
			return new ArrayList<>();
		}
	}

	public static void gravar(List<Foto> l) throws IOException {
		Files.createDirectories(pasta());
		Path t = pasta().resolve("album.json.tmp");
		Files.writeString(t, GSON.toJson(l));
		Files.move(t, pasta().resolve("album.json"), StandardCopyOption.REPLACE_EXISTING);
	}

	public static void guardar(NativeImage im, Foto f) throws IOException {
		Files.createDirectories(pasta());
		f.arquivo = "foto_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")) + ".png";
		im.writeToFile(pasta().resolve(f.arquivo));
		List<Foto> l = ler();
		l.add(f);
		gravar(l);
	}

	/** Tira do álbum e apaga o arquivo da foto. */
	public static void apagar(List<Foto> l, Foto f) throws IOException {
		l.remove(f);
		gravar(l);
		if (f.arquivo.matches("foto_[0-9_]+\\.png"))
			Files.deleteIfExists(pasta().resolve(f.arquivo));
	}
}
