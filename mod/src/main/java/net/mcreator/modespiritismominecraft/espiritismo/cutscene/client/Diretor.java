package net.mcreator.modespiritismominecraft.espiritismo.cutscene.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.Music;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.AtorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.Cutscene;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.PacotesCutscene;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.RegistroCutscene;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.Trajeto;
import net.mcreator.modespiritismominecraft.espiritismo.som.client.ConfigSom;

import java.util.Comparator;

import org.jspecify.annotations.Nullable;

/**
 * Toca as cenas no cliente. Troca só a entidade da câmera: o jogador continua onde estava, parado, e recebe a visão e os controles de
 * volta por {@link #terminar}, o único caminho de saída (fim, pular, morte, troca de mundo, tela aberta por cima ou erro).
 */
@EventBusSubscriber(value = Dist.CLIENT)
public final class Diretor {
	private enum Fase {
		NADA, ENTRANDO, CARREGANDO, RODANDO, SAINDO
	}

	private static final double ENTRADA = 0.4, SAIDA = 0.35, CLAREAR = 0.9, ESCURECER = 0.8, CORTE = 0.2, ENSAIO = 0.4, ESPERA_CENARIO = 9;
	/** Quanto se espera o jogador fechar a tela dele antes de desistir, em ticks. */
	private static final int PACIENCIA = 20 * 20;

	private static PacotesCutscene.@Nullable Tocar pendente;
	private static int espera;

	private static Fase fase = Fase.NADA;
	private static PacotesCutscene.Tocar atual;
	private static @Nullable Palco palco;
	private static @Nullable TelaCena tela;
	private static @Nullable AtorEntity camera;
	private static @Nullable Screen depois;
	private static LocalPlayer jogador;
	private static ClientLevel mundo;
	private static CameraType visao;
	private static boolean semGui, terminando;
	private static double t, naFase;
	private static int ensaio, proximo;
	private static long quadro;
	private static @Nullable Vec3 alvoSuave;
	private static float yawVeiculo;
	private static double folga = 1;
	private static int ultimaTomada = -1;
	private static double passo = 0.016;
	/** Cortina que ainda se abre depois que a cena acabou, já com o controle devolvido. */
	private static double cortinaFinal;
	private static int corFinal;

	private Diretor() {
	}

	// ================================================================ Rede

	public static void receber(PacotesCutscene.Tocar m) {
		if (!ConfigCenas.ligadas() && !m.revendo()) {
			avisar(m.sessao(), PacotesCutscene.DESLIGADA);
			return;
		}
		if (fase != Fase.NADA)
			terminar(PacotesCutscene.FIM);
		pendente = m;
		espera = 0;
	}

	public static void parar(int sessao) {
		if (pendente != null && pendente.sessao() == sessao)
			pendente = null;
		if (fase != Fase.NADA && atual.sessao() == sessao)
			terminar(-1);
	}

	private static void avisar(int sessao, int oQue) {
		var c = Minecraft.getInstance().getConnection();
		if (oQue >= 0 && c != null && c.hasChannel(PacotesCutscene.Aviso.TYPE))
			ClientPacketDistributor.sendToServer(new PacotesCutscene.Aviso(sessao, oQue));
	}

	// ================================================================ Consulta (tela, testes)

	public static boolean ativa() {
		return fase != Fase.NADA;
	}

	/** Segundos de cena já passados; -1 antes de a imagem abrir. */
	public static double tempo() {
		return fase == Fase.RODANDO || fase == Fase.SAINDO ? t : -1;
	}

	public static double duracao() {
		return palco == null ? 0 : palco.duracao;
	}

	/** Quais tomadas usaram um caminho diferente do pedido: 0 é o original, -1 a câmera de emergência. */
	public static String desvios() {
		return palco == null ? "" : palco.tomadas.stream().map(x -> x.veiculo != null ? "v" : "" + x.desvio).reduce((a, b) -> a + " " + b).orElse("");
	}

	static @Nullable Palco palco() {
		return fase == Fase.RODANDO || fase == Fase.SAINDO ? palco : null;
	}

	static double carregando() {
		return fase == Fase.CARREGANDO ? naFase : 0;
	}

	static boolean dePulo() {
		return fase == Fase.SAINDO;
	}

	/** Escuridão (ou claridade) por cima da imagem: {cor, opacidade de 0 a 255}. */
	static int[] cortina() {
		return switch (fase) {
			case NADA -> new int[]{0, 0};
			case ENTRANDO -> new int[]{Palco.PRETO, (int) (255 * Mth.clamp(naFase / ENTRADA, 0, 1))};
			case CARREGANDO -> new int[]{Palco.PRETO, 255};
			case SAINDO -> new int[]{Palco.PRETO, (int) (255 * Mth.clamp(naFase / SAIDA, 0, 1))};
			case RODANDO -> {
				double fim = palco.duracao - t;
				if (t < CLAREAR)
					yield new int[]{palco.corInicio, (int) (255 * suave(1 - t / CLAREAR))};
				if (fim < ESCURECER)
					yield new int[]{palco.corFim, (int) (255 * suave(1 - fim / ESCURECER))};
				double a = 0;
				for (int i = 1; i < palco.tomadas.size(); i++)
					a = Math.max(a, 1 - Math.abs(t - palco.tomadas.get(i).inicio) / CORTE);
				yield new int[]{Palco.PRETO, (int) (255 * suave(a))};
			}
		};
	}

	private static double suave(double x) {
		x = Mth.clamp(x, 0, 1);
		return x * x * (3 - 2 * x);
	}

	// ================================================================ Começo e fim

	private static void comecar(Minecraft mc) {
		atual = pendente;
		pendente = null;
		jogador = mc.player;
		mundo = mc.level;
		visao = mc.options.getCameraType();
		semGui = mc.options.hideGui;
		depois = null;
		t = naFase = 0;
		ensaio = proximo = 0;
		cortinaFinal = 0;
		ultimaTomada = -1;
		fase = Fase.ENTRANDO;
		tela = new TelaCena();
		mc.setScreen(tela);
		InputConstants.grabOrReleaseMouse(mc.getWindow(), org.lwjgl.glfw.GLFW.GLFW_CURSOR_HIDDEN, mc.getWindow().getScreenWidth() / 2.0, mc.getWindow().getScreenHeight() / 2.0);
		mc.options.hideGui = true;
		avisar(atual.sessao(), PacotesCutscene.COMECOU);
	}

	private static void fase(Fase f) {
		fase = f;
		naFase = 0;
	}

	static void pular() {
		if (fase == Fase.RODANDO && palco.duracao - t > SAIDA)
			fase(Fase.SAINDO);
		else if (fase == Fase.ENTRANDO || fase == Fase.CARREGANDO)
			terminar(PacotesCutscene.PULOU);
	}

	/** Devolve tudo ao jogador. Pode ser chamado a qualquer momento, mais de uma vez. */
	private static void terminar(int aviso) {
		if (fase == Fase.NADA || terminando)
			return;
		terminando = true;
		Minecraft mc = Minecraft.getInstance();
		try {
			corFinal = cortina()[0];
			cortinaFinal = cortina()[1] / 255.0;
			fase = Fase.NADA;
			if (palco != null)
				palco.desmontar();
			palco = null;
			camera = null;
			mc.options.setCameraType(visao);
			mc.options.hideGui = semGui;
			if (mc.player != null)
				mc.setCameraEntity(mc.player);
			avisar(atual.sessao(), aviso);
			if (mc.screen == tela) {
				InputConstants.grabOrReleaseMouse(mc.getWindow(), org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL, mc.getWindow().getScreenWidth() / 2.0, mc.getWindow().getScreenHeight() / 2.0);
				mc.setScreen(depois);
			}
		} finally {
			tela = null;
			depois = null;
			terminando = false;
		}
	}

	// ================================================================ Relógio

	@SubscribeEvent
	public static void aoTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (fase != Fase.NADA) {
			if (mc.player != jogador || mc.level != mundo || jogador.isDeadOrDying() || mc.screen != tela) {
				ModEspiritismoMinecraftMod.LOGGER.debug("Cena {} interrompida: tela {}, vivo {}", atual.cena(), mc.screen, !jogador.isDeadOrDying());
				terminar(PacotesCutscene.FIM);
			} else {
				mc.options.hideGui = true;
				if (!jogador.isPassenger())
					jogador.setDeltaMovement(0, Math.min(0, jogador.getDeltaMovement().y), 0);
			}
			return;
		}
		if (pendente == null || mc.player == null || mc.level == null)
			return;
		if (mc.screen == null && mc.getOverlay() == null && mc.player.isAlive())
			comecar(mc);
		else if (++espera > PACIENCIA) {
			ModEspiritismoMinecraftMod.LOGGER.debug("Cena {} desistiu de esperar: tela {}, carregando {}, vivo {}", pendente.cena(), mc.screen, mc.getOverlay(), mc.player.isAlive());
			avisar(pendente.sessao(), PacotesCutscene.OCUPADO);
			pendente = null;
		}
	}

	@SubscribeEvent
	public static void aoQuadro(RenderFrameEvent.Pre event) {
		long agora = System.nanoTime();
		double dt = Math.min(0.1, (agora - quadro) / 1e9);
		quadro = agora;
		if (cortinaFinal > 0 && fase == Fase.NADA)
			cortinaFinal -= dt / 0.7;
		Minecraft mc = Minecraft.getInstance();
		if (fase == Fase.NADA || mc.isPaused() || mc.level != mundo)
			return;
		naFase += dt;
		passo = dt;
		try {
			switch (fase) {
				case ENTRANDO -> {
					if (naFase >= ENTRADA)
						fase(Fase.CARREGANDO);
				}
				case CARREGANDO -> carregar(mc);
				case RODANDO -> {
					t += dt;
					while (proximo < palco.agenda.size() && palco.agenda.get(proximo).quando() <= t)
						palco.agenda.get(proximo++).fazer().run();
					if (t >= palco.duracao)
						terminar(PacotesCutscene.FIM);
				}
				case SAINDO -> {
					if (naFase >= SAIDA)
						terminar(PacotesCutscene.PULOU);
				}
				default -> {
				}
			}
		} catch (RuntimeException e) {
			// Uma cena com problema nunca pode prender o jogador.
			ModEspiritismoMinecraftMod.LOGGER.error("Cena {} interrompida por erro", atual.cena(), e);
			terminar(PacotesCutscene.FIM);
		}
	}

	/** Com a tela escura: espera o cenário chegar, monta o palco e passa a câmera por cada tomada, para o jogo já desenhar os lugares. */
	private static void carregar(Minecraft mc) {
		if (palco == null) {
			if (naFase < 0.1 || naFase < ESPERA_CENARIO && !cenarioPronto(mc))
				return;
			Cutscene c = Cutscene.de(atual.cena());
			if (c == null || atual.pontos().isEmpty())
				throw new IllegalStateException("cena desconhecida: " + atual.cena());
			var pontos = new java.util.ArrayList<>(atual.pontos());
			pontos.set(0, mc.player.position()); // o servidor pode ter corrigido a altura
			Palco p = new Palco(mundo, pontos, atual.entidade(), atual.a(), atual.b());
			palco = p;
			Roteiros.montar(c, p);
			p.conferir();
			p.agenda.sort(Comparator.comparingDouble(Palco.Momento::quando));
			ModEspiritismoMinecraftMod.LOGGER.debug("Cena {}: câmeras {}", atual.cena(), desvios());
			camera = new AtorEntity(RegistroCutscene.ATOR.get(), mundo);
			mc.options.setCameraType(CameraType.FIRST_PERSON);
			ensaio = 0;
			naFase = 0;
			posicionar(0, 0, 1);
			mc.setCameraEntity(camera);
			return;
		}
		if (naFase > ENSAIO || naFase > 0.15 && mc.levelRenderer.hasRenderedAllSections()) {
			naFase = 0;
			if (++ensaio >= palco.tomadas.size()) {
				t = 0;
				fase(Fase.RODANDO);
			}
		}
	}

	private static boolean cenarioPronto(Minecraft mc) {
		BlockPos b = mc.player.blockPosition();
		for (int i = -3; i <= 3; i++)
			for (int j = -3; j <= 3; j++)
				if (!mundo.getChunkSource().hasChunk((b.getX() >> 4) + i, (b.getZ() >> 4) + j))
					return false;
		return !atual.revendo() || naFase > 1.2;
	}

	// ================================================================ Câmera

	private static Palco.Tomada tomada(double quando) {
		Palco.Tomada r = palco.tomadas.getFirst();
		for (Palco.Tomada x : palco.tomadas)
			if (x.inicio <= quando)
				r = x;
		return r;
	}

	/** Põe a entidade da câmera no lugar certo e devolve {yaw, pitch}. */
	private static float[] posicionar(int qual, double quando, float parcial) {
		Palco.Tomada x = palco.tomadas.get(qual);
		boolean corte = qual != ultimaTomada;
		ultimaTomada = qual;
		double u = Mth.clamp((quando - x.inicio) / x.dura, 0, 1);
		u = 0.45 * u + 0.55 * suave(u); // nunca parada, mas sem tranco
		Vec3 c, a;
		if (x.veiculo != null) {
			Vec3 o = x.veiculo.getPosition(parcial).add(0, 1.2, 0);
			float y = x.veiculo.getYRot(parcial);
			yawVeiculo = corte ? y : yawVeiculo + Mth.wrapDegrees(y - yawVeiculo) * (float) (1 - Math.exp(-passo * 2.2));
			Vec3 l = Trajeto.curva(x.camera, u), m = Trajeto.curva(x.alvo, u);
			c = Trajeto.em(o, yawVeiculo, l.x, l.y, l.z);
			a = Trajeto.em(o, yawVeiculo, m.x, m.y, m.z);
			Vec3 d = c.subtract(o);
			double q = Trajeto.livre(mundo, o, d.normalize(), d.length() + 0.6) - 0.6, quer = Mth.clamp(q / d.length(), 0.25, 1);
			folga = corte || quer < folga ? quer : folga + (quer - folga) * (1 - Math.exp(-passo * 1.5));
			c = o.add(d.scale(folga));
			alvoSuave = a;
		} else {
			c = Trajeto.curva(x.camera, u);
			a = x.segue != null ? x.segue.getPosition(parcial).add(0, x.altura, 0) : Trajeto.curva(x.alvo, u);
			alvoSuave = corte || alvoSuave == null || x.segue == null ? a : alvoSuave.lerp(a, 1 - Math.exp(-passo * 4));
			a = alvoSuave;
		}
		// Respiração de câmera na mão, bem leve.
		double s = quando * 1.1;
		Vec3 d = a.subtract(c);
		float yaw = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG) + (float) (Math.sin(s) * 0.22 + Math.sin(s * 2.3) * 0.08);
		float pitch = (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG) + (float) (Math.sin(s * 1.3 + 1) * 0.16);
		camera.setPos(c.x, c.y - camera.getEyeHeight(), c.z);
		camera.setYRot(yaw);
		camera.setXRot(pitch);
		camera.setOldPosAndRot();
		return new float[]{yaw, pitch};
	}

	private static boolean filmando() {
		return fase != Fase.NADA && camera != null && palco != null && Minecraft.getInstance().getCameraEntity() == camera;
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void angulos(ViewportEvent.ComputeCameraAngles event) {
		if (!filmando())
			return;
		boolean ensaiando = fase == Fase.CARREGANDO;
		int i = ensaiando ? Math.min(ensaio, palco.tomadas.size() - 1) : palco.tomadas.indexOf(tomada(t));
		float[] r = posicionar(i, ensaiando ? palco.tomadas.get(i).inicio : t, (float) event.getPartialTick());
		event.setYaw(r[0]);
		event.setPitch(r[1]);
		event.setRoll(0);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void lente(ViewportEvent.ComputeFov event) {
		if (!filmando() || !event.usedConfiguredFov())
			return;
		Palco.Tomada x = tomada(t);
		event.setFOV((float) Mth.lerp(suave((t - x.inicio) / x.dura), x.fov0, x.fov1));
	}

	// ================================================================ O que some e o que toca durante a cena

	@SubscribeEvent
	public static void corpo(RenderPlayerEvent.Pre<?> event) {
		if (filmando() && palco.semJogador && event.getRenderState().id == jogador.getId())
			event.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void musica(SelectMusicEvent event) {
		if (palco != null && palco.musica != null && ConfigSom.musica() && fase == Fase.RODANDO)
			event.setMusic(new Music(palco.musica, 0, 0, true));
	}

	/** Uma tela do mod que chega no meio da cena espera ela acabar; qualquer outra encerra a cena na hora. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void outraTela(ScreenEvent.Opening event) {
		if (fase == Fase.NADA || terminando || event.getNewScreen() == tela)
			return;
		if (event.getNewScreen().getClass().getName().startsWith("net.mcreator.modespiritismominecraft") && jogador.isAlive()) {
			depois = event.getNewScreen();
			event.setCanceled(true);
		}
	}

	/** A cortina termina de abrir sobre o jogo, já com o jogador no controle. */
	@SubscribeEvent
	public static void abrirCortina(RenderGuiEvent.Post event) {
		if (fase != Fase.NADA || cortinaFinal <= 0)
			return;
		var g = event.getGuiGraphics();
		g.nextStratum();
		g.fill(0, 0, g.guiWidth(), g.guiHeight(), (int) (255 * suave(cortinaFinal)) << 24 | corFinal);
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
		pendente = null;
		if (fase != Fase.NADA)
			terminar(-1);
		cortinaFinal = 0;
	}
}
