package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import net.neoforged.fml.loading.FMLPaths;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;
import net.mcreator.modespiritismominecraft.espiritismo.som.client.ConfigSom;
import net.mcreator.modespiritismominecraft.espiritismo.som.client.Laco;

import org.jspecify.annotations.Nullable;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Sons baixos da cidade: pássaros de manhã, grilos à noite, conversa na feira, sino nas horas e galo ao amanhecer. */
public final class SomDaCidade {
	private static @Nullable Boolean ligado;
	private static boolean cidade;
	private static @Nullable Vec3 feira;
	private static @Nullable Laco ar, conversa;
	private static String tocando = "";
	private static int ultimaHora = -1;

	private SomDaCidade() {
	}

	private static Path arquivo() {
		return FMLPaths.CONFIGDIR.get().resolve("espiritismo_lazer.properties");
	}

	public static boolean ligado() {
		if (ligado == null) {
			ligado = true;
			if (Files.exists(arquivo()))
				try (Reader r = Files.newBufferedReader(arquivo())) {
					Properties p = new Properties();
					p.load(r);
					ligado = !"desligado".equals(p.getProperty("som_da_cidade", "").trim());
				} catch (Exception e) {
					ModEspiritismoMinecraftMod.LOGGER.warn("Lazer: configuração ilegível ({})", e.toString());
				}
		}
		return ligado;
	}

	public static void ligar(boolean v) {
		ligado = v;
		Properties p = new Properties();
		p.setProperty("som_da_cidade", v ? "ligado" : "desligado");
		try (Writer w = Files.newBufferedWriter(arquivo())) {
			p.store(w, "Mod Espiritismo - som_da_cidade: ligado | desligado");
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Lazer: não foi possível salvar a configuração ({})", e.toString());
		}
	}

	static void receber(CompoundTag t) {
		cidade = t.getBooleanOr("cidade", false);
		feira = t.contains("x") ? new Vec3(t.getDoubleOr("x", 0), t.getDoubleOr("y", 0), t.getDoubleOr("z", 0)) : null;
	}

	/** O que está tocando agora (para o robô de testes). */
	public static String tocando() {
		return tocando;
	}

	private static Laco tocar(Laco l) {
		Minecraft.getInstance().getSoundManager().play(l);
		return l;
	}

	/** A cada meio segundo. */
	static void passar(Minecraft mc, LocalPlayer p) {
		boolean vale = cidade && ligado() && ConfigSom.ambiente();
		int h = (int) Math.floorMod(mc.level.getOverworldClockTime(), 24000L);
		boolean rua = mc.level.getBrightness(LightLayer.SKY, p.blockPosition()) > 9;
		String quer = !vale || !rua || mc.level.isRaining() ? "" : h < 4000 || h > 23200 ? "cidade.passaros" : h > 13000 && h < 22600 ? "cidade.grilos" : "";
		if (!quer.equals(tocando) || !quer.isEmpty() && ar != null && (ar.isStopped() || !mc.getSoundManager().isActive(ar))) {
			if (ar != null)
				ar.sair();
			ar = quer.isEmpty() ? null : tocar(Laco.doAr(RegistroLazer.som(quer), 0.4F));
			tocando = quer;
		}
		Vec3 f = vale ? feira : null;
		if (f == null) {
			if (conversa != null)
				conversa.sair();
			conversa = null;
		} else if (conversa == null || conversa.isStopped())
			conversa = tocar(Laco.em(RegistroLazer.som("cidade.burburinho"), 0.5F, f));
		int hora = h / 1000;
		if (hora != ultimaHora && ultimaHora >= 0 && vale) {
			if (hora == 0 || hora == 6 || hora == 12)
				longe(mc, p, "cidade.sino", 26);
			else if (hora == 23)
				longe(mc, p, "cidade.galo", 14);
		}
		ultimaHora = hora;
		if (vale && rua && h > 1000 && h < 12000 && p.getRandom().nextInt(240) == 0)
			longe(mc, p, "cidade.campainha", 12);
	}

	private static void longe(Minecraft mc, LocalPlayer p, String som, double d) {
		float a = p.getRandom().nextFloat() * Mth.TWO_PI;
		mc.level.playLocalSound(p.getX() + Mth.cos(a) * d, p.getY() + 4, p.getZ() + Mth.sin(a) * d, RegistroLazer.som(som), SoundSource.AMBIENT, 0.6F, 1F, false);
	}

	static void esquecer() {
		cidade = false;
		feira = null;
		if (ar != null)
			ar.sair();
		if (conversa != null)
			conversa.sair();
		ar = conversa = null;
		tocando = "";
		ultimaHora = -1;
	}
}
