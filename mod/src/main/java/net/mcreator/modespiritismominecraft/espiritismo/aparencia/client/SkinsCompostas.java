package net.mcreator.modespiritismominecraft.espiritismo.aparencia.client;

import com.mojang.blaze3d.platform.NativeImage;

import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Compositor;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Optional;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.io.InputStream;

/**
 * Skins compostas em tempo de execução a partir das camadas de {@code textures/pessoas/}. Cache LRU: ao passar de
 * {@value #MAXIMO} pessoas, a textura há mais tempo sem uso é liberada da placa de vídeo. Só na thread de renderização.
 */
@EventBusSubscriber(value = Dist.CLIENT)
public final class SkinsCompostas {
	public static final int MAXIMO = 256;
	private static final Identifier PADRAO = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/populacao/morador_padrao.png");

	private static final Map<String, Optional<int[]>> CAMADAS = new HashMap<>();
	private static final LinkedHashMap<Long, Identifier> PRONTAS = new LinkedHashMap<>(64, 0.75F, true);

	private SkinsCompostas() {
	}

	/** Textura 64x64 (skin clássica) desta aparência; compõe na primeira vez. Sem as camadas: a skin padrão dos moradores. */
	public static Identifier textura(Aparencia a) {
		if (a == null)
			return PADRAO;
		long chave = a.compacta();
		Identifier id = PRONTAS.get(chave);
		if (id != null)
			return id;
		int[] p = Compositor.compor(a, SkinsCompostas::camada);
		if (p == null)
			return PADRAO;
		NativeImage img = new NativeImage(Compositor.LADO, Compositor.LADO, false);
		for (int i = 0; i < p.length; i++)
			img.setPixel(i % Compositor.LADO, i / Compositor.LADO, p[i]);
		Identifier nova = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "pessoa/" + Long.toUnsignedString(chave, 36));
		Minecraft.getInstance().getTextureManager().register(nova, new DynamicTexture(nova::toString, img));
		PRONTAS.put(chave, nova);
		if (PRONTAS.size() > MAXIMO) {
			var it = PRONTAS.entrySet().iterator();
			Identifier velha = it.next().getValue();
			it.remove();
			Minecraft.getInstance().getTextureManager().release(velha);
		}
		return nova;
	}

	private static int[] camada(String arquivo) {
		return CAMADAS.computeIfAbsent(arquivo, k -> Optional.ofNullable(ler(k))).orElse(null);
	}

	private static int[] ler(String arquivo) {
		Identifier id = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "textures/pessoas/" + arquivo + ".png");
		var r = Minecraft.getInstance().getResourceManager().getResource(id);
		if (r.isEmpty())
			return null;
		try (InputStream in = r.get().open(); NativeImage img = NativeImage.read(in)) {
			if (img.getWidth() != Compositor.LADO || img.getHeight() != Compositor.LADO) {
				ModEspiritismoMinecraftMod.LOGGER.warn("Camada {} deveria ter 64x64 pixels; ignorada.", id);
				return null;
			}
			int[] p = new int[Compositor.LADO * Compositor.LADO];
			for (int i = 0; i < p.length; i++)
				p[i] = img.getPixel(i % Compositor.LADO, i / Compositor.LADO);
			return p;
		} catch (java.io.IOException e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Camada {} não pôde ser lida.", id, e);
			return null;
		}
	}

	/** Troca de pacote de recursos (ou F3+T): refaz tudo. */
	@SubscribeEvent
	public static void aoRecarregar(AddClientReloadListenersEvent event) {
		event.addListener(Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "pessoas"), (ResourceManagerReloadListener) m -> {
			PRONTAS.values().forEach(Minecraft.getInstance().getTextureManager()::release);
			PRONTAS.clear();
			CAMADAS.clear();
		});
	}
}
