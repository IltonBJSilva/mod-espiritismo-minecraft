package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.client.TeclasEspirituais;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.BichoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.Calendario;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.PacotesLazer;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;

/** Ligações do lazer com o cliente: desenhos, tecla da câmera, telas e o placar no alto. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteLazer {
	public static final KeyMapping FOTO = new KeyMapping("key.espiritismo_lazer.foto", InputConstants.KEY_Y, TeclasEspirituais.CATEGORIA);
	private static CompoundTag placar = new CompoundTag();
	private static long placarAte;
	private static int relogio;

	private ClienteLazer() {
	}

	@SubscribeEvent
	public static void desenhos(EntityRenderersEvent.RegisterRenderers e) {
		e.registerEntityRenderer(RegistroLazer.ADERECO.get(), DesenhoAdereco::new);
		e.registerEntityRenderer(RegistroLazer.FIGURA.get(), DesenhoFigura::new);
		e.registerEntityRenderer(RegistroLazer.BOLA_NO_CHAO.get(), DesenhoBola::new);
		e.registerEntityRenderer(RegistroLazer.BICHO.get(), DesenhoBicho::new);
		e.registerEntityRenderer(RegistroLazer.ASSENTO.get(), NoopRenderer::new);
	}

	@SubscribeEvent
	public static void teclas(RegisterKeyMappingsEvent e) {
		e.register(FOTO);
	}

	@SubscribeEvent
	public static void camadas(RegisterGuiLayersEvent e) {
		e.registerAbove(VanillaGuiLayers.EFFECTS, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "placar"), ClienteLazer::desenharPlacar);
	}

	@SubscribeEvent
	public static void aoTick(ClientTickEvent.Post e) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null)
			return;
		while (FOTO.consumeClick())
			TelaFoto.abrir();
		if (++relogio % 10 == 0 && !mc.isPaused())
			SomDaCidade.passar(mc, mc.player);
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut e) {
		SomDaCidade.esquecer();
		placarAte = 0;
	}

	public static void receber(PacotesLazer.Quadro q) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null)
			return;
		CompoundTag d = q.dados();
		switch (q.tela()) {
			case "som" -> SomDaCidade.receber(d);
			case "placar" -> {
				placar = d;
				placarAte = Util.getMillis() + 2500;
			}
			case "programa" -> mc.setScreen(new TelaPrograma(d));
			case "festa" -> mc.setScreen(new TelaFesta(Calendario.Festa.values()[Math.floorMod(d.getIntOr("festa", 0), Calendario.Festa.values().length)], d.getStringOr("de", ""), d.getBooleanOr("comida", false), null));
			case "bicho" -> {
				if (mc.level.getEntity(d.getIntOr("id", -1)) instanceof BichoEntity b)
					mc.setScreen(new TelaBicho(b, d.getStringOr("nome", b.getName().getString())));
			}
			case "coleira" -> mc.setScreen(new TelaColeira(d));
			case "foto" -> TelaRevelar.contexto(d);
			case "modo_foto" -> TelaFoto.abrir();
			case "album" -> mc.setScreen(new TelaAlbum());
			default -> {
			}
		}
	}

	private static void desenharPlacar(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (Util.getMillis() > placarAte || mc.options.hideGui || mc.player == null)
			return;
		int cx = g.guiWidth() / 2, seg = placar.getIntOr("seg", 0), time = placar.getIntOr("time", -1);
		String a = "" + placar.getIntOr("a", 0), b = "" + placar.getIntOr("b", 0), t = seg / 60 + ":" + (seg % 60 < 10 ? "0" : "") + seg % 60;
		g.fill(cx - 62, 4, cx - 16, 18, 0xD03A7AD6);
		g.fill(cx + 16, 4, cx + 62, 18, 0xD0E27A28);
		g.fill(cx - 16, 4, cx + 16, 18, 0xD0141D34);
		g.text(mc.font, "Azul", cx - 58, 7, 0xFFFFFFFF, true);
		g.text(mc.font, a, cx - 20 - mc.font.width(a), 7, 0xFFFFFFFF, true);
		g.text(mc.font, b, cx + 20, 7, 0xFFFFFFFF, true);
		g.text(mc.font, "Lar.", cx + 58 - mc.font.width("Lar."), 7, 0xFFFFFFFF, true);
		g.text(mc.font, t, cx - mc.font.width(t) / 2, 7, TelaBase.OURO, true);
		if (time >= 0) {
			String s = "Você joga pelo " + (time == 0 ? "Azul" : "Laranja");
			g.text(mc.font, s, cx - mc.font.width(s) / 2, 21, 0xFFFFFFFF, true);
		}
	}
}
