package net.mcreator.modespiritismominecraft.espiritismo.bonus.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.client.SkinsCompostas;
import net.mcreator.modespiritismominecraft.espiritismo.bonus.PacotesBonus;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.AtorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.RegistroCutscene;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** O serviço em curso visto por quem serve: as pessoas nos seus lugares, a luz sobre o próximo ponto e um cartão pequeno no alto. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class TurnoCliente {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4;
	private static final double PERTO = 3.6;

	private static final class Ponto {
		int id;
		Vec3 onde;
		float yaw;
		String rotulo, estilo, pose, gesto;
		long quem;
		boolean ativo, feito, segue;
		@Nullable
		AtorEntity ator;
	}

	private static List<Ponto> pontos = new ArrayList<>();
	private static String nome = "", objetivo = "", cena = "";
	private static int feitos, total = 1, carga = -1;
	private static boolean servindo;
	@Nullable
	private static ClientLevel onde;
	private static int numero = -7_300_000;
	private static String titulo = "", texto = "";
	private static long cartaoAte, cartaoDesde;

	private TurnoCliente() {
	}

	static void pedir(int acao, String texto, int n) {
		ClientPacketDistributor.sendToServer(new PacotesBonus.Pedido(acao, texto, n));
	}

	public static void receber(PacotesBonus.Mostrar m) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null)
			return;
		CompoundTag d = m.dados();
		switch (m.tipo()) {
			case PacotesBonus.FICHA -> {
				if (mc.screen instanceof TelaFicha t)
					t.atualizar(d);
				else
					mc.setScreen(new TelaFicha(d));
			}
			case PacotesBonus.TURNO -> turno(d);
			case PacotesBonus.CONVERSA -> {
				if (d.getStringOr("modo", "").equals("fim")) {
					if (mc.screen instanceof TelaServico)
						mc.setScreen(null);
					cartao("", d.getStringOr("fala", ""));
				} else
					mc.setScreen(new TelaServico(d));
			}
			case PacotesBonus.CARTAO -> cartao(d.getStringOr("titulo", ""), d.getStringOr("texto", ""));
			default -> {
			}
		}
	}

	private static void cartao(String t, String s) {
		titulo = t;
		texto = s;
		cartaoDesde = Util.getMillis();
		cartaoAte = cartaoDesde + 3500 + s.length() * 55L;
	}

	private static void turno(CompoundTag d) {
		if (d.getBooleanOr("fim", false)) {
			servindo = false;
			for (Ponto a : pontos)
				if (a.ator != null)
					a.ator.alfa(0); // despedida suave; o corpo sai em seguida
			sairEm = 40;
			return;
		}
		if (!servindo) {
			tirar();
			if (Minecraft.getInstance().screen instanceof TelaFicha t)
				t.onClose();
		}
		if (Minecraft.getInstance().screen instanceof TelaServico t && t.respondida())
			Minecraft.getInstance().setScreen(null); // a resposta valeu e não há outra pergunta
		servindo = true;
		nome = d.getStringOr("nome", "");
		objetivo = d.getStringOr("objetivo", "");
		cena = d.getStringOr("cena", "");
		feitos = d.getIntOr("feitos", 0);
		total = Math.max(1, d.getIntOr("total", 1));
		carga = d.getIntOr("carga", -1);
		var l = d.getListOrEmpty("pontos");
		List<Ponto> v = new ArrayList<>();
		for (int i = 0; i < l.size(); i++) {
			CompoundTag c = l.getCompoundOrEmpty(i);
			Ponto a = new Ponto();
			a.id = i;
			a.onde = new Vec3(c.getDoubleOr("x", 0), c.getDoubleOr("y", 0), c.getDoubleOr("z", 0));
			a.yaw = c.getFloatOr("yaw", 0);
			a.rotulo = c.getStringOr("rotulo", "");
			a.estilo = c.getStringOr("estilo", "tunica");
			a.pose = c.getStringOr("pose", "EM_PE");
			a.gesto = c.getStringOr("gesto", "NENHUM");
			a.quem = c.getLongOr("quem", 0);
			a.ativo = c.getBooleanOr("ativo", false);
			a.feito = c.getBooleanOr("feito", false);
			a.segue = c.getBooleanOr("segue", false);
			if (i < pontos.size() && pontos.get(i).ator != null) {
				Ponto antes = pontos.get(i);
				a.ator = antes.ator;
				if (!antes.pose.equals(a.pose))
					a.ator.pose(AtorEntity.Pose.valueOf(a.pose));
				if (!antes.gesto.equals(a.gesto))
					a.ator.gesto(AtorEntity.Gesto.valueOf(a.gesto));
				if (!a.segue && antes.onde.distanceTo(a.onde) > .1) {
					a.ator.ir(a.ator.position(), 1);
					a.ator.setPos(a.onde);
					a.ator.setYRot(a.yaw);
					a.ator.setOldPosAndRot();
				}
			}
			v.add(a);
		}
		pontos = v;
	}

	private static int sairEm;

	private static void tirar() {
		for (Ponto a : pontos)
			if (a.ator != null)
				a.ator.discard();
		pontos = new ArrayList<>();
		sairEm = 0;
	}

	/** A mesma pessoa no lugar e no retrato da conversa. */
	static Identifier pele(long quem, String estilo) {
		return SkinsCompostas.textura(Aparencia.de(quem, estilo, (quem >> 7 & 1) == 0, 20 + (int) Math.floorMod(quem >> 9, 55L)));
	}

	private static void criar(ClientLevel l, Ponto a) {
		AtorEntity e = new AtorEntity(RegistroCutscene.ATOR.get(), l);
		e.setId(--numero); // negativo e longe dos números das cutscenes
		e.textura = pele(a.quem, a.estilo);
		e.setPos(a.onde);
		e.setYRot(a.yaw);
		e.setOldPosAndRot();
		e.poseInicial(AtorEntity.Pose.valueOf(a.pose));
		e.gesto(AtorEntity.Gesto.valueOf(a.gesto));
		e.alfaJa(0);
		e.alfa(1);
		l.addEntity(e);
		a.ator = e;
	}

	@SubscribeEvent
	public static void tick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != onde) {
			pontos = new ArrayList<>();
			servindo = false;
			onde = mc.level;
		}
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null || pontos.isEmpty() || mc.isPaused())
			return;
		if (!servindo) {
			if (--sairEm <= 0)
				tirar();
			return;
		}
		int fila = 0;
		for (Ponto a : pontos) {
			if (a.quem != 0 && (a.ator == null || a.ator.isRemoved()) && a.onde.distanceTo(p.position()) < 56 && mc.level.isLoaded(net.minecraft.core.BlockPos.containing(a.onde)))
				criar(mc.level, a);
			if (a.segue && a.ator != null) {
				double k = a.ator.distanceTo(p);
				Vec3 lado = Vec3.directionFromRotation(0, p.getYRot() + 140 + 40 * fila++).scale(1.6);
				if (k > 14) {
					a.ator.setPos(p.position().add(lado));
					a.ator.setOldPosAndRot();
				} else if (k > 2.6)
					a.ator.ir(p.position().add(lado), k > 6 ? 5.6 : 4.2);
				else
					a.ator.olhar(p.getEyePosition());
			}
			if (a.ativo && p.tickCount % 4 == 0 && a.onde.distanceTo(p.position()) < 40) {
				var r = mc.level.getRandom();
				double alto = a.quem == 0 ? .4 : a.pose.equals("EM_PE") ? 2.1 : 1.2;
				mc.level.addParticle(ParticleTypes.END_ROD, a.onde.x + (r.nextDouble() - .5) * .5, a.onde.y + alto + r.nextDouble() * .5, a.onde.z + (r.nextDouble() - .5) * .5, 0, .02, 0);
			}
		}
		if (cena.equals("concerto") && p.tickCount % 3 == 0)
			for (int i = 2; i <= 5 && i < pontos.size(); i++) {
				Vec3 o = pontos.get(i).onde;
				var r = mc.level.getRandom();
				mc.level.addParticle(ParticleTypes.NOTE, o.x + (r.nextDouble() - .5) * 2, o.y + 2.3 + r.nextDouble(), o.z + (r.nextDouble() - .5) * 2, r.nextInt(24) / 24.0, 0, 0);
				mc.level.addParticle(ParticleTypes.END_ROD, o.x + (r.nextDouble() - .5) * 9, o.y + 1 + r.nextDouble() * 5, o.z + (r.nextDouble() - .5) * 6, 0, .03, 0);
			}
	}

	/** O ponto ativo ao alcance e mais ou menos à frente dos olhos. */
	@Nullable
	private static Ponto alvo(LocalPlayer p) {
		Ponto melhor = null;
		double menor = 99;
		Vec3 olho = p.getEyePosition(), frente = p.getLookAngle();
		for (Ponto a : pontos)
			if (a.ativo) {
				double k = a.onde.distanceTo(p.position());
				Vec3 d = a.onde.add(0, a.quem != 0 && a.pose.equals("EM_PE") ? 1.3 : .6, 0).subtract(olho).multiply(1, .5, 1);
				double angulo = d.lengthSqr() < 1 ? 1 : d.normalize().dot(frente.multiply(1, .5, 1).normalize());
				if (k < PERTO && angulo > .5 && k - angulo < menor) {
					menor = k - angulo;
					melhor = a;
				}
			}
		return melhor;
	}

	@SubscribeEvent
	public static void clique(InputEvent.InteractionKeyMappingTriggered event) {
		LocalPlayer p = Minecraft.getInstance().player;
		if (!servindo || p == null || !event.isUseItem())
			return;
		Ponto a = alvo(p);
		if (a == null)
			return;
		event.setCanceled(true);
		event.setSwingHand(event.getHand() == InteractionHand.MAIN_HAND);
		if (event.getHand() == InteractionHand.MAIN_HAND)
			pedir(PacotesBonus.INTERAGIR, "", a.id);
	}

	@SubscribeEvent
	public static void saiu(ClientPlayerNetworkEvent.LoggingOut event) {
		pontos = new ArrayList<>();
		servindo = false;
		cartaoAte = 0;
	}

	// ================================================================ Para as gravações

	/** O próximo ponto ativo, de preferência o que está mais perto. */
	@Nullable
	public static Vec3 proximo() {
		Ponto a = maisPerto(Minecraft.getInstance().player);
		return a == null ? null : a.onde;
	}

	/** Usa o ponto ativo mais próximo, como o botão direito faria. */
	public static boolean usar() {
		Ponto a = maisPerto(Minecraft.getInstance().player);
		if (a != null)
			pedir(PacotesBonus.INTERAGIR, "", a.id);
		return a != null;
	}

	public static boolean servindo() {
		return servindo;
	}

	@Nullable
	private static Ponto maisPerto(@Nullable Entity p) {
		Ponto m = null;
		if (p != null)
			for (Ponto a : pontos)
				if (a.ativo && (m == null || a.onde.distanceTo(p.position()) < m.onde.distanceTo(p.position())))
					m = a;
		return m;
	}

	// ================================================================ Cartões na tela

	@EventBusSubscriber(value = Dist.CLIENT)
	public static final class Camadas {
		@SubscribeEvent
		public static void camadas(RegisterGuiLayersEvent event) {
			event.registerAbove(VanillaGuiLayers.HOTBAR, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "bonus_servico"), TurnoCliente::desenhar);
		}
	}

	private static void desenhar(GuiGraphicsExtractor g, DeltaTracker t) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (p == null || mc.options.hideGui)
			return;
		int y = 46; // abaixo da linha de objetivo do mod
		if (servindo && !(mc.screen instanceof TelaServico)) {
			Ponto perto = maisPerto(p);
			Vec3 o = perto != null ? perto.onde : pontos.isEmpty() ? null : pontos.getFirst().onde;
			String s = objetivo, dist = "";
			if (o != null && cena.isEmpty()) {
				var b = net.minecraft.core.BlockPos.containing(o);
				dist = net.mcreator.modespiritismominecraft.espiritismo.Objetivo.seta(p, b) + " " + (int) o.distanceTo(p.position()) + " m";
			}
			int w = Math.max(170, Math.max(mc.font.width(s), mc.font.width(nome) + mc.font.width(dist) + 14) + 20), x = (g.guiWidth() - w) / 2, h = carga >= 0 ? 43 : 35;
			g.fillGradient(x, y, x + w, y + h, 0xD81A2440, 0xD80C1222);
			g.outline(x, y, w, h, 0xA0F0D48A);
			g.text(mc.font, nome, x + 9, y + 5, OURO, true);
			g.text(mc.font, dist, x + w - 9 - mc.font.width(dist), y + 5, 0xFF9FE6FF, true);
			g.text(mc.font, s, x + (w - mc.font.width(s)) / 2, y + 16, CLARO, true);
			int cada = (w - 18) / total;
			if (cena.isEmpty())
				for (int i = 0; i < total; i++)
					g.fill(x + 9 + i * cada, y + 28, x + 9 + (i + 1) * cada - 2, y + 31, i < feitos ? 0xFFFFE08A : 0x50FFFFFF);
			if (carga >= 0) {
				g.fill(x + 9, y + 35, x + w - 11, y + 39, 0x60000000);
				g.fillGradient(x + 9, y + 35, x + 9 + (w - 20) * carga / 100, y + 39, 0xFF9FE6FF, 0xFF4A9CD8);
			}
			y += h + 5;
			Ponto a = mc.screen == null ? alvo(p) : null;
			if (a != null) {
				String r = mc.options.keyUse.getTranslatedKeyMessage().getString() + ": " + a.rotulo;
				int rw = mc.font.width(r) + 14, rx = (g.guiWidth() - rw) / 2, ry = g.guiHeight() / 2 + 16;
				g.fill(rx, ry, rx + rw, ry + 15, 0xC0101830);
				g.outline(rx, ry, rw, 15, 0x90F0D48A);
				g.text(mc.font, r, rx + 7, ry + 4, 0xFFFFFFFF, true);
			}
		}
		long agora = Util.getMillis();
		if (agora < cartaoAte && !texto.isEmpty() && !(mc.screen instanceof TelaFicha)) {
			var l = mc.font.split(Component.literal(texto), 230);
			int alto = l.size() * 10 + (titulo.isEmpty() ? 10 : 22), x = (g.guiWidth() - 250) / 2;
			y -= (int) (Math.max(0, 1 - (agora - cartaoDesde) / 250F) * 14);
			g.fillGradient(x, y, x + 250, y + alto, 0xE824405C, 0xE8182C46);
			g.outline(x, y, 250, alto, OURO);
			int ty = y + 6;
			if (!titulo.isEmpty()) {
				g.text(mc.font, titulo, x + 10, ty, OURO, true);
				ty += 12;
			}
			for (var s : l) {
				g.text(mc.font, s, x + 10, ty, CLARO);
				ty += 10;
			}
		}
	}
}
