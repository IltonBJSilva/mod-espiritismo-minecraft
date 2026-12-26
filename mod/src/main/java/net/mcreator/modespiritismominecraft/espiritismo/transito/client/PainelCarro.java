package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.client.TeclasEspirituais;
import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ConfigTransito;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ModeloCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.PacotesCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Radio;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** Mostrador do veículo no canto da tela, teclas de farol, setas e rádio, e a música que sai do carro. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class PainelCarro {
	private static final String TECLA = "key.mod_espiritismo_minecraft.";
	public static final KeyMapping PAINEL = new KeyMapping(TECLA + "painel_veiculo", InputConstants.KEY_R, TeclasEspirituais.CATEGORIA), SETA_E = new KeyMapping(TECLA + "seta_esquerda", InputConstants.KEY_LEFT, TeclasEspirituais.CATEGORIA),
			SETA_D = new KeyMapping(TECLA + "seta_direita", InputConstants.KEY_RIGHT, TeclasEspirituais.CATEGORIA), FAROL = new KeyMapping(TECLA + "farol", InputConstants.KEY_UP, TeclasEspirituais.CATEGORIA),
			RADIO = new KeyMapping(TECLA + "radio", InputConstants.KEY_DOWN, TeclasEspirituais.CATEGORIA);

	private PainelCarro() {
	}

	@SubscribeEvent
	public static void teclas(RegisterKeyMappingsEvent e) {
		for (KeyMapping k : new KeyMapping[]{PAINEL, SETA_E, SETA_D, FAROL, RADIO})
			e.register(k);
	}

	/** O veículo que a pessoa dirige agora, ou null. */
	static @Nullable CarroEntity dirigindo() {
		Minecraft mc = Minecraft.getInstance();
		return mc.player != null && mc.player.getVehicle() instanceof CarroEntity c && c.getControllingPassenger() == mc.player ? c : null;
	}

	static void mandar(CarroEntity c, int op, int valor) {
		ClientPacketDistributor.sendToServer(new PacotesCarro.Comando(c.getId(), op, valor));
	}

	@SubscribeEvent
	public static void aoPassarTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			TOCANDO.clear();
			return;
		}
		CarroEntity c = dirigindo();
		while (PAINEL.consumeClick())
			if (c != null)
				mc.setScreen(new TelaVeiculo(c));
		while (SETA_E.consumeClick())
			if (c != null)
				mandar(c, PacotesCarro.SETA, CarroEntity.SETA_E);
		while (SETA_D.consumeClick())
			if (c != null)
				mandar(c, PacotesCarro.SETA, CarroEntity.SETA_D);
		while (FAROL.consumeClick())
			if (c != null)
				mandar(c, PacotesCarro.FAROL, 0);
		while (RADIO.consumeClick())
			if (c != null)
				mandar(c, PacotesCarro.RADIO, 1);
		if (mc.player != null && mc.player.tickCount % 10 == 0)
			for (CarroEntity x : mc.level.getEntitiesOfClass(CarroEntity.class, mc.player.getBoundingBox().inflate(24)))
				if (x.radio() > 0 && (TOCANDO.get(x.getId()) == null || TOCANDO.get(x.getId()).isStopped())) {
					Musica m = new Musica(x);
					TOCANDO.put(x.getId(), m);
					mc.getSoundManager().play(m);
				}
	}

	// ================================================================ Rádio

	private static final Map<Integer, Musica> TOCANDO = new HashMap<>();

	/** A música segue o carro; quem está dentro ouve melhor. */
	private static final class Musica extends AbstractTickableSoundInstance {
		private final CarroEntity carro;
		private final int estacao;

		Musica(CarroEntity c) {
			super(Radio.ESTACOES[c.radio()].musica().value(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
			carro = c;
			estacao = c.radio();
			volume = 0.3F;
			looping = true;
			delay = 0;
			tick();
		}

		@Override
		public void tick() {
			if (carro.isRemoved() || carro.radio() != estacao) {
				stop();
				return;
			}
			x = carro.getX();
			y = carro.getY() + 1;
			z = carro.getZ();
			var p = Minecraft.getInstance().player;
			volume = p != null && p.getVehicle() == carro ? 0.55F : 0.16F;
		}
	}

	// ================================================================ Mostrador

	@SubscribeEvent
	public static void camadas(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.HOTBAR, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "painel_carro"), PainelCarro::desenhar);
	}

	static boolean temTanque(CarroEntity c) {
		return c.modelo().temTanque() && ConfigTransito.combustivel();
	}

	private static void desenhar(GuiGraphicsExtractor g, DeltaTracker d) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui || mc.player == null || !(mc.player.getVehicle() instanceof CarroEntity c) || mc.screen instanceof TelaVeiculo)
			return;
		int w = 92, h = temTanque(c) ? 38 : 24, x = g.guiWidth() / 2 - 126 - w, y = g.guiHeight() - h - 3; // à esquerda da barra: à direita fica o minimapa
		if (x < 2) { // tela estreita: em cima da barra
			x = 3;
			y -= 24;
		}
		g.fillGradient(x, y, x + w, y + h, 0xD01A2440, 0xD00C1222);
		g.outline(x, y, w, h, 0x607FC0E8);
		String v = Math.round(Math.abs(c.velocidade()) * 72) + " km/h";
		g.text(mc.font, v, x + 6, y + 6, 0xFFF6F1E4, true);
		boolean pisca = c.tickCount % 14 < 8;
		if (!c.modelo().leve()) {
			g.text(mc.font, "◀", x + 52, y + 6, c.luz(CarroEntity.SETA_E) && pisca ? 0xFF7CF08A : 0xFF3A4562);
			g.text(mc.font, "☀", x + 64, y + 6, c.luz(CarroEntity.FAROL) ? 0xFFFFE9A0 : 0xFF3A4562);
			g.text(mc.font, "▶", x + 78, y + 6, c.luz(CarroEntity.SETA_D) && pisca ? 0xFF7CF08A : 0xFF3A4562);
		}
		if (temTanque(c)) {
			int t = c.tanque(), cor = t < 15 ? pisca ? 0xFFE8826B : 0xFF7A3A30 : t < 35 ? 0xFFE0A850 : 0xFF8FD98A;
			g.text(mc.font, c.modelo() == ModeloCarro.PATINETE ? "Bateria" : "Tanque", x + 6, y + 17, 0xFFAEB8CC);
			g.fill(x + 48, y + 18, x + w - 6, y + 24, 0xFF0A0F1C);
			g.fill(x + 49, y + 19, x + 49 + (w - 56) * t / 100, y + 23, cor);
		}
		String r = c.radio() > 0 ? "♪ " + Radio.ESTACOES[c.radio()].nome() : "[" + PAINEL.getTranslatedKeyMessage().getString() + "] painel";
		g.text(mc.font, mc.font.plainSubstrByWidth(r, w - 10), x + 6, y + h - 11, 0xFF7FC0E8);
	}
}
