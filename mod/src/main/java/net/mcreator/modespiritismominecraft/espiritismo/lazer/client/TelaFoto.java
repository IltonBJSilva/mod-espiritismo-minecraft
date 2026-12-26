package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;

/** Modo foto: câmera livre, até {@value #ALCANCE} blocos do jogador e sem atravessar paredes. */
@EventBusSubscriber(value = Dist.CLIENT)
public class TelaFoto extends TelaBase {
	private static final double ALCANCE = 9;
	/** 0 = nada; 1 = esconder a tela; 2 = quadro limpo desenhado, pode capturar. */
	private static int captura;
	private final ArmorStand camera;
	private final boolean hud;
	private Vec3 olho;
	private float yaw, pitch;
	private long antes = Util.getMillis();

	private TelaFoto(LocalPlayer p) {
		super("Modo foto", 0, 0);
		camera = new ArmorStand(p.level(), p.getX(), p.getY(), p.getZ());
		olho = p.getEyePosition();
		yaw = p.getYRot();
		pitch = p.getXRot();
		hud = Minecraft.getInstance().options.hideGui;
	}

	public static void abrir() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && mc.screen == null) {
			TelaFoto t = new TelaFoto(mc.player);
			t.andar(mc.player.getLookAngle().horizontal().scale(-2.4).add(0, 0.3, 0));
			t.mirar();
			mc.setCameraEntity(t.camera);
			mc.setScreen(t);
		}
	}

	/** Para o robô: põe a câmera num ponto, olhando para outro. */
	public void posicionar(Vec3 de, Vec3 para) {
		olho = de;
		Vec3 d = para.subtract(de).normalize();
		yaw = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
		pitch = (float) (-Math.asin(d.y) * Mth.RAD_TO_DEG);
	}

	private void andar(Vec3 d) {
		LocalPlayer p = Minecraft.getInstance().player;
		if (d.lengthSqr() < 1e-8)
			return;
		Vec3 q = olho.add(d);
		if (q.distanceTo(p.getEyePosition()) > ALCANCE)
			return;
		Vec3 folga = d.normalize().scale(0.25);
		if (p.level().clip(new ClipContext(olho, q.add(folga), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS)
			olho = q;
	}

	private void mirar() {
		camera.setPos(olho.x, olho.y - camera.getEyeHeight(), olho.z);
		camera.setYRot(yaw);
		camera.setXRot(pitch);
		camera.yHeadRot = camera.yHeadRotO = camera.yBodyRot = camera.yBodyRotO = yaw;
		camera.setOldPosAndRot();
	}

	private static float eixo(int mais, int menos) {
		var w = Minecraft.getInstance().getWindow();
		return (InputConstants.isKeyDown(w, mais) ? 1 : 0) - (InputConstants.isKeyDown(w, menos) ? 1 : 0);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		minecraft.options.hideGui = true;
		long t = Util.getMillis();
		float s = Math.min(0.1F, (t - antes) / 1000F) * 4F;
		antes = t;
		Vec3 f = Vec3.directionFromRotation(0, yaw), l = new Vec3(f.z, 0, -f.x);
		andar(f.scale(eixo(InputConstants.KEY_W, InputConstants.KEY_S) * s).add(l.scale(eixo(InputConstants.KEY_A, InputConstants.KEY_D) * s)).add(0, eixo(InputConstants.KEY_SPACE, InputConstants.KEY_LSHIFT) * s, 0));
		mirar();
		if (captura > 0) {
			captura = 2;
			return;
		}
		// Visor
		int m = 14, c = 0xC0FFFFFF;
		for (int i = 0; i < 4; i++) {
			int x = i % 2 == 0 ? m : width - m, y = i < 2 ? m : height - m, dx = i % 2 == 0 ? 18 : -18, dy = i < 2 ? 18 : -18;
			g.fill(Math.min(x, x + dx), y, Math.max(x, x + dx), y + 1, c);
			g.fill(x, Math.min(y, y + dy), x + 1, Math.max(y, y + dy), c);
		}
		for (int i = 1; i < 3; i++) {
			g.fill(width * i / 3, m, width * i / 3 + 1, height - m, 0x22FFFFFF);
			g.fill(m, height * i / 3, width - m, height * i / 3 + 1, 0x22FFFFFF);
		}
		meio(g, "WASD, espaço e shift movem a câmera. Arraste para girar.", width / 2, 20, CLARO);
		botao(g, width / 2 - 104, height - 40, 100, 18, "Tirar a foto", 0x8A3A3A, true, this::tirar);
		botao(g, width / 2 + 4, height - 40, 60, 18, "Álbum", 0x2C4C7A, true, () -> minecraft.setScreen(new TelaAlbum()));
		botao(g, width / 2 + 68, height - 40, 36, 18, "Sair", 0x3A4258, true, this::onClose);
	}

	public void tirar() {
		if (captura > 0)
			return;
		StringBuilder ids = new StringBuilder();
		Vec3 frente = Vec3.directionFromRotation(pitch, yaw);
		for (Entity e : minecraft.level.entitiesForRendering()) {
			Vec3 d = e.getBoundingBox().getCenter().subtract(olho);
			if (e != camera && d.length() < 26 && d.normalize().dot(frente) > 0.66 && ids.length() < 230
					&& minecraft.level.clip(new ClipContext(olho, e.getEyePosition(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, minecraft.player)).getType() == HitResult.Type.MISS)
				ids.append(e.getId()).append(',');
		}
		pedir("foto", 0, ids.toString());
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(RegistroLazer.som("jogo.clique"), 1F, 0.8F));
		captura = 1;
	}

	@SubscribeEvent
	public static void aoDesenhar(RenderFrameEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (captura != 2)
			return;
		captura = 0;
		if (mc.screen instanceof TelaFoto)
			Screenshot.takeScreenshot(mc.getMainRenderTarget(), im -> mc.execute(() -> {
				NativeImage foto = TelaRevelar.cortar(im);
				im.close();
				mc.setScreen(new TelaRevelar(foto));
			}));
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
		yaw += (float) dx * 0.35F;
		pitch = Mth.clamp(pitch + (float) dy * 0.35F, -89F, 89F);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (e.key() == InputConstants.KEY_RETURN) {
			tirar();
			return true;
		}
		return super.keyPressed(e);
	}

	@Override
	public void removed() {
		captura = 0;
		minecraft.options.hideGui = hud;
		minecraft.setCameraEntity(minecraft.player);
	}
}
