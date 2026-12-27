package net.mcreator.modespiritismominecraft.espiritismo.gps.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.client.TeclasEspirituais;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Ruas;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Tipo;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.nio.file.Files;
import java.nio.file.Path;

/** GPS da Terra no cliente: guarda as ruas recebidas, calcula a rota até o objetivo e desenha o minimapa com a próxima curva. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteGps {
	public static final KeyMapping MAPA = new KeyMapping("key.mod_espiritismo_minecraft.gps", InputConstants.KEY_M, TeclasEspirituais.CATEGORIA);
	public static final KeyMapping MINIMAPA = new KeyMapping("key.mod_espiritismo_minecraft.minimapa", InputConstants.KEY_N, TeclasEspirituais.CATEGORIA);
	static final int CHAO = 0xFFD9E3CF, QUADRA = 0xFFE6E2D6, RUA = 0xFFFFFFFF, AVENIDA = 0xFFFFE394, ESTRADA = 0xFFF6C667, PREDIO = 0xFFCFC9BA, VERDE = 0xFFA9D69A, ROTA = 0xFF2F7DF6, ROTA_BORDA = 0xFF17499C;
	private static final int LADO = 92, DESVIO = 14;

	static Ruas ruas;
	static Ruas.Rota rota;
	/** Nome escolhido na tela; vale enquanto o objetivo for aquele ponto. */
	private static String nomeDestino = "";
	private static int nomeX, nomeZ;
	private static BlockPos alvo;
	private static int desde;
	private static boolean ligado = !Files.exists(arquivo());

	private ClienteGps() {
	}

	private static Path arquivo() {
		return FMLPaths.CONFIGDIR.get().resolve("espiritismo_sem_minimapa.txt");
	}

	public static void receber(Gps.Area a) {
		ruas = new Ruas(a.cidades(), a.estradas());
		obras(obras);
		rota = null;
		alvo = null;
	}

	private static java.util.List<net.mcreator.modespiritismominecraft.espiritismo.imprevistos.PacotesImprevistos.Via> obras = java.util.List.of();

	/** Ruas em obra: marca no mapa e procura outro caminho. */
	public static void obras(java.util.List<net.mcreator.modespiritismominecraft.espiritismo.imprevistos.PacotesImprevistos.Via> l) {
		if (ruas != null) {
			ruas.vias.forEach(v -> v.obra = 0);
			l.forEach(v -> ruas.obra(v.x0(), v.z0(), v.x1(), v.z1(), v.fechada() ? 2 : 1));
		}
		obras = l;
		alvo = null;
	}

	/** Trecho listrado de laranja no meio da rua em obra. */
	private static void emObra(GuiGraphicsExtractor g, Ruas.Via v, double cx, double cz, double escala) {
		float w = (float) Math.max(2, 8 * escala);
		for (int k = 0; k < 5; k++) {
			double a = 0.2 + k * 0.12, b = a + 0.12;
			linha(g, (v.x[0] + (v.x[1] - v.x[0]) * a - cx) * escala, (v.z[0] + (v.z[1] - v.z[0]) * a - cz) * escala, (v.x[0] + (v.x[1] - v.x[0]) * b - cx) * escala, (v.z[0] + (v.z[1] - v.z[0]) * b - cz) * escala, w,
					k % 2 == 0 ? 0xFFF07A28 : 0xFFFFF4E0);
		}
	}

	static void ir(String nome, int x, int z) {
		nomeDestino = nome;
		nomeX = x;
		nomeZ = z;
		ClientPacketDistributor.sendToServer(new Gps.Pedido(Gps.IR, x, z));
	}

	static void parar() {
		ClientPacketDistributor.sendToServer(new Gps.Pedido(Gps.PARAR, 0, 0));
	}

	public static boolean temRuas() {
		return ruas != null;
	}

	/** Há rota por ruas (não só a linha reta)? */
	public static boolean temRota() {
		return rota != null && rota.x().length > 2;
	}

	static boolean ligado() {
		return ligado;
	}

	static void alternar() {
		ligado = !ligado;
		try {
			if (ligado)
				Files.deleteIfExists(arquivo());
			else
				Files.writeString(arquivo(), "Minimapa do GPS desligado. Apague este arquivo ou aperte N no jogo para ligar de novo.\n");
		} catch (java.io.IOException e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("[GPS] não guardou a preferência do minimapa: {}", e.toString());
		}
	}

	static String destino() {
		BlockPos o = alvo;
		return o == null ? "" : o.getX() == nomeX && o.getZ() == nomeZ && !nomeDestino.isEmpty() ? nomeDestino : "Objetivo";
	}

	@SubscribeEvent
	public static void teclas(RegisterKeyMappingsEvent event) {
		event.register(MAPA);
		event.register(MINIMAPA);
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
		obras = java.util.List.of();
		ruas = null;
		rota = null;
		alvo = null;
	}

	@SubscribeEvent
	public static void aoPassar(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		while (MAPA.consumeClick())
			if (p != null)
				ClientPacketDistributor.sendToServer(new Gps.Pedido(Gps.ABRIR, 0, 0));
		while (MINIMAPA.consumeClick())
			if (p != null)
				alternar();
		if (p == null || ruas == null)
			return;
		BlockPos o = p.level().dimension() == Level.OVERWORLD ? Objetivo.get(p) : null;
		desde++;
		if (o == null) {
			alvo = null;
			rota = null;
		} else if (!o.equals(alvo) || rota == null || desde >= 20 && rota.onde(p.getX(), p.getZ())[1] > DESVIO) {
			alvo = o;
			desde = 0;
			rota = ruas.rota(p.getX(), p.getZ(), o.getX() + 0.5, o.getZ() + 0.5);
		}
	}

	@SubscribeEvent
	public static void camada(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.EFFECTS, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "minimapa"), ClienteGps::minimapa);
	}

	// ================================================================ Desenho comum à tela e ao minimapa

	/** Faixa reta de (ax, ay) a (bx, by), em pontos da tela. */
	static void linha(GuiGraphicsExtractor g, double ax, double ay, double bx, double by, float largura, int cor) {
		float c = (float) Math.hypot(bx - ax, by - ay), m = largura / 2;
		if (c < 0.01F)
			return;
		g.pose().pushMatrix();
		g.pose().translate((float) ax, (float) ay);
		g.pose().rotate((float) Math.atan2(by - ay, bx - ax));
		g.pose().scale(0.25F, 0.25F); // quartos de ponto, para as ruas finas não sumirem
		g.fill(Math.round(-m * 4), Math.round(-m * 4), Math.round((c + m) * 4), Math.max(Math.round(-m * 4) + 1, Math.round(m * 4)), cor);
		g.pose().popMatrix();
	}

	/**
	 * Cidades, estradas e rota com o ponto (cx, cz) na origem do desenho. {@code raio}: quanto do mundo aparece em volta;
	 * {@code foco}: só os prédios deste assunto ficam coloridos (null = todos).
	 */
	static void mundo(GuiGraphicsExtractor g, double cx, double cz, double escala, double raioX, double raioZ, Tipo foco) {
		if (ruas == null)
			return;
		boolean predios = escala > 0.11;
		for (Malha.Cidade c : ruas.cidades) {
			double r = c.raio() + 16;
			if (Math.abs(c.x() - cx) > r + raioX || Math.abs(c.z() - cz) > r + raioZ)
				continue;
			Urbanismo u = Urbanismo.de(c);
			for (int i = 0; i < u.n; i++)
				for (int j = 0; j < u.n; j++)
					if (u.ativa(i, j))
						ret(g, u.mundoX(i * 64 - 8) - cx, u.mundoZ(j * 64 - 8) - cz, 80, 80, escala, raioX, raioZ, QUADRA);
			if (predios)
				for (Urbanismo.Lote l : u.lotes) {
					Tipo t = Tipo.de(l.modelo());
					boolean verde = l.modelo() == Modelo.PARQUE || l.modelo() == Modelo.PRACINHA || l.modelo() == Modelo.HORTA || l.modelo() == Modelo.PRACA;
					int cor = foco != null ? t == foco ? foco.cor : verde ? VERDE : PREDIO : verde ? VERDE : t == null || l.modelo() == Modelo.SOBRADO_LOJA ? PREDIO : t.cor;
					ret(g, u.mundoX(l.u()) + 1 - cx, u.mundoZ(l.v()) + 1 - cz, l.a() - 2, l.b() - 2, escala, raioX, raioZ, cor);
				}
		}
		for (int passada = 0; passada < 2; passada++)
			for (Ruas.Via v : ruas.vias)
				if ((v.avenida || v.estrada ? 1 : 0) == passada)
					for (int i = 0; i + 1 < v.x.length; i++)
						if (visivel(v.x[i] - cx, v.z[i] - cz, v.x[i + 1] - cx, v.z[i + 1] - cz, raioX, raioZ))
							linha(g, (v.x[i] - cx) * escala, (v.z[i] - cz) * escala, (v.x[i + 1] - cx) * escala, (v.z[i + 1] - cz) * escala, (float) Math.max(v.estrada ? 1.5 : 0.75, 10 * escala),
									v.estrada ? ESTRADA : v.avenida ? AVENIDA : RUA);
		for (Ruas.Via v : ruas.vias)
			if (v.obra > 0 && visivel(v.x[0] - cx, v.z[0] - cz, v.x[1] - cx, v.z[1] - cz, raioX, raioZ))
				emObra(g, v, cx, cz, escala);
	}

	private static boolean visivel(double ax, double az, double bx, double bz, double rx, double rz) {
		return Math.min(ax, bx) < rx && Math.max(ax, bx) > -rx && Math.min(az, bz) < rz && Math.max(az, bz) > -rz;
	}

	private static void ret(GuiGraphicsExtractor g, double x, double z, int a, int b, double e, double rx, double rz, int cor) {
		if (visivel(x, z, x + a, z + b, rx, rz))
			g.fill((int) Math.round(x * e), (int) Math.round(z * e), (int) Math.round((x + a) * e), (int) Math.round((z + b) * e), cor);
	}

	static void desenharRota(GuiGraphicsExtractor g, double cx, double cz, double escala, double raioX, double raioZ, double px, double pz) {
		Ruas.Rota r = rota;
		if (r == null)
			return;
		double[] o = r.onde(px, pz);
		float w = (float) Math.max(2, 5 * escala);
		for (int camada = 0; camada < 2; camada++)
			for (int i = (int) o[0]; i + 1 < r.x().length; i++) {
				double ax = (i == (int) o[0] ? o[2] : r.x()[i]) - cx, az = (i == (int) o[0] ? o[3] : r.z()[i]) - cz, bx = r.x()[i + 1] - cx, bz = r.z()[i + 1] - cz;
				if (visivel(ax, az, bx, bz, raioX, raioZ))
					linha(g, ax * escala, az * escala, bx * escala, bz * escala, camada == 0 ? w + 1.5F : w, camada == 0 ? ROTA_BORDA : ROTA);
			}
	}

	/** Alfinete com a ponta em (x, y). */
	static void alfinete(GuiGraphicsExtractor g, int x, int y, int cor) {
		int[] w = {1, 2, 3, 3, 3, 2, 2, 1, 1, 0};
		for (int i = 0; i < w.length; i++) {
			g.fill(x - w[i] - 1, y - 10 + i, x + w[i] + 2, y - 9 + i, 0xFF2A2018);
			g.fill(x - w[i], y - 10 + i, x + w[i] + 1, y - 9 + i, cor);
		}
		g.fill(x - 1, y - 8, x + 2, y - 5, 0xFFFFFFFF);
	}

	/** Seta do jogador, apontando para cima, centrada na origem. */
	static void seta(GuiGraphicsExtractor g) {
		for (int i = 0; i < 10; i++)
			g.fill(-i / 2 - 1, i - 6, i / 2 + 2, i - 5, 0xFFFFFFFF);
		for (int i = 1; i < 9; i++)
			g.fill(-i / 2, i - 6, i / 2 + 1, i - 5, 0xFFD3342B);
	}

	static String metros(double d) {
		return d < 995 ? Math.max(5, Math.round(d / 5) * 5) + " m" : String.format(java.util.Locale.ROOT, "%.1f km", d / 1000).replace('.', ',');
	}

	// ================================================================ Minimapa

	private static boolean perto(LocalPlayer p) {
		if (rota != null || p.getVehicle() instanceof net.mcreator.modespiritismominecraft.espiritismo.transito.CarroEntity)
			return true;
		for (Malha.Cidade c : ruas.cidades)
			if (Math.max(Math.abs(c.x() - p.getX()), Math.abs(c.z() - p.getZ())) < c.raio() + 60)
				return true;
		return false;
	}

	private static void minimapa(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (!ligado || p == null || ruas == null || mc.options.hideGui || p.isSpectator() || mc.screen != null || p.level().dimension() != Level.OVERWORLD || g.guiWidth() < 380 || !perto(p))
			return;
		float parcial = delta.getGameTimeDeltaPartialTick(false);
		double px = p.getPosition(parcial).x, pz = p.getPosition(parcial).z;
		int x = g.guiWidth() - LADO - 8, y = g.guiHeight() - LADO - 20;
		double escala = p.isPassenger() ? 0.42 : 0.62, raio = LADO * 0.75 / escala;
		g.fill(x - 2, y - 2, x + LADO + 2, y + LADO + 2, 0xE00C1428);
		g.fill(x, y, x + LADO, y + LADO, CHAO);
		g.enableScissor(x, y, x + LADO, y + LADO);
		g.pose().pushMatrix();
		g.pose().translate(x + LADO / 2F, y + LADO * 0.62F);
		float giro = (float) -Math.toRadians(p.getYRot(parcial) + 180);
		g.pose().rotate(giro);
		mundo(g, px, pz, escala, raio, raio, null);
		desenharRota(g, px, pz, escala, raio, raio, px, pz);
		g.pose().popMatrix();
		if (alvo != null) {
			double dx = (alvo.getX() + 0.5 - px) * escala, dz = (alvo.getZ() + 0.5 - pz) * escala, c = Math.cos(giro), s = Math.sin(giro);
			double ax = dx * c - dz * s, ay = dx * s + dz * c;
			if (Math.abs(ax) < LADO / 2.0 && ay > -LADO * 0.62 && ay < LADO * 0.38)
				alfinete(g, x + LADO / 2 + (int) Math.round(ax), y + (int) Math.round(LADO * 0.62 + ay), 0xFFE0382E);
		}
		g.pose().pushMatrix();
		g.pose().translate(x + LADO / 2F, y + LADO * 0.62F);
		seta(g);
		g.pose().popMatrix();
		// Norte na borda.
		double ang = giro - Math.PI / 2, nx = Math.cos(ang), ny = Math.sin(ang), k = (LADO / 2.0 - 7) / Math.max(Math.abs(nx), Math.abs(ny));
		int bx = x + LADO / 2 + (int) Math.round(nx * k), by = y + LADO / 2 + (int) Math.round(ny * k);
		g.fill(bx - 5, by - 5, bx + 5, by + 5, 0xD0182542);
		g.text(mc.font, "N", bx - 2, by - 4, 0xFFF0D48A, false);
		g.disableScissor();
		g.outline(x - 2, y - 2, LADO + 4, LADO + 4, 0xC0F0D48A);
		// Onde você está.
		Ruas.Encaixe e = ruas.encaixar(px, pz);
		String rua = e != null && e.distancia() < 12 ? e.via().nome : "";
		faixa(g, x, y + LADO + 3, rua.isEmpty() ? "Fora das ruas" : rua, 0xFFF6F1E4);
		if (rota == null)
			return;
		double[] o = rota.onde(px, pz), cur = rota.curva(o);
		double falta = rota.falta(o);
		faixa(g, x, y - 15, (falta < 12 ? "Você chegou" : metros(falta) + " · " + destino()), 0xFFF0D48A);
		if (falta >= 12)
			faixa(g, x, y - 28, cur == null ? "Siga em frente" : (cur[1] > 0 ? "→ vire em " : "← vire em ") + metros(cur[0]), 0xFF9CC8FF);
	}

	private static void faixa(GuiGraphicsExtractor g, int x, int y, String s, int cor) {
		var f = Minecraft.getInstance().font;
		if (f.width(s) > LADO)
			s = f.plainSubstrByWidth(s, LADO - f.width("…")) + "…";
		g.fill(x - 2, y - 1, x + LADO + 2, y + 11, 0xD00C1428);
		g.text(f, s, x + 1, y + 1, cor, false);
	}
}
