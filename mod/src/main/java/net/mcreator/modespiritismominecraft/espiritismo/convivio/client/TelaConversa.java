package net.mcreator.modespiritismominecraft.espiritismo.convivio.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.PacotesConvivio;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Conversa com um morador: rosto, fala que vai sendo escrita e respostas por tom (mouse ou teclas 1 a 9). O jogo não pausa. */
public class TelaConversa extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC;
	private static final double LETRAS_POR_SEGUNDO = 55;

	private PacotesConvivio.Mostrar m;
	private long desde;
	private boolean inteira, respondeu;
	/** Topo e base de cada resposta, na ordem. */
	private final List<int[]> caixas = new ArrayList<>();
	private int foco = -1;

	private TelaConversa(PacotesConvivio.Mostrar m) {
		super(Component.literal(m.nome()));
		por(m);
	}

	private void por(PacotesConvivio.Mostrar m) {
		this.m = m;
		desde = Util.getMillis();
		inteira = respondeu = false;
		foco = -1;
	}

	public static void receber(PacotesConvivio.Mostrar m) {
		Minecraft mc = Minecraft.getInstance();
		if (m.fala().isEmpty()) { // o servidor encerrou
			if (mc.screen instanceof TelaConversa)
				mc.setScreen(null);
		} else if (mc.screen instanceof TelaConversa t)
			t.por(m);
		else if (mc.screen == null && mc.player != null)
			mc.setScreen(new TelaConversa(m));
	}

	private int letras() {
		return inteira ? m.fala().length() : Math.min(m.fala().length(), (int) ((Util.getMillis() - desde) / 1000.0 * LETRAS_POR_SEGUNDO));
	}

	private boolean completa() {
		return letras() >= m.fala().length();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
		// O mundo continua à vista; só a parte de baixo escurece.
		g.fillGradient(0, height / 3, width, height, 0x00060C1C, 0xB0060C1C);
	}

	@Override
	public void tick() {
		Entity e = minecraft.level == null ? null : minecraft.level.getEntity(m.entidade());
		boolean fim = m.escolhas().isEmpty() && Util.getMillis() - desde > 1400 + m.fala().length() * 45L;
		if (e == null && m.entidade() >= 0 || fim) // -1: só uma voz, sem ninguém à vista
			onClose();
	}

	// ================================================================ Desenho

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		int w = Math.min(width - 16, 430), x = (width - w) / 2, retrato = height < 300 ? 48 : 66, tx = x + retrato + 14, tw = w - retrato - 22;
		List<FormattedCharSequence> fala = font.split(Component.literal(m.fala()), tw), motivo = m.motivo().isEmpty() ? List.of() : font.split(Component.literal(m.motivo()), tw);
		int altoFala = Math.max(retrato + 14, 30 + fala.size() * 10 + (motivo.isEmpty() ? 0 : 4 + motivo.size() * 10));
		List<List<FormattedCharSequence>> ops = new ArrayList<>();
		int altoOps = 0;
		for (var o : m.escolhas()) {
			var l = font.split(Component.literal(o.texto()), w - (Atitude.values()[Mth.clamp(o.atitude(), 0, Atitude.values().length - 1)].rotulo.isEmpty() ? 34 : 118));
			ops.add(l);
			altoOps += l.size() * 10 + 7;
		}
		int y = Math.max(4, height - altoFala - altoOps - 12);

		painel(g, x, y, w, altoFala);
		rosto(g, minecraft.level == null ? null : minecraft.level.getEntity(m.entidade()), x + 6, y + 7, retrato, altoFala - 14, mx, !completa());
		g.text(font, m.nome(), tx, y + 8, OURO);
		g.text(font, m.papel(), tx + font.width(m.nome()) + 6, y + 8, SUAVE);
		confianca(g, x + w - 70, y + 9);
		if (!m.humor().isEmpty()) {
			int hw = font.width(m.humor()), hx = x + w - 78 - hw;
			if (hx > tx + font.width(m.nome()) + font.width(m.papel()) + 14) {
				g.fill(hx - 9, y + 9, hx - 4, y + 14, 0xFF000000 | m.cor());
				g.text(font, m.humor(), hx, y + 8, 0xFF000000 | m.cor());
			}
		}
		if (m.outro() >= 0 && minecraft.level != null) // conversa a três: quem ouve aparece em cima, menor
			rosto(g, minecraft.level.getEntity(m.outro()), x + 6, y - 40, 36, 38, mx, false);
		int faltam = letras(), k = y + 23;
		for (FormattedCharSequence l : fala) {
			int n = tamanho(l);
			if (faltam <= 0)
				break;
			g.text(font, faltam >= n ? l : cortar(l, faltam), tx, k, CLARO);
			faltam -= n + 1;
			k += 10;
		}
		if (completa())
			for (int i = 0; i < motivo.size(); i++)
				g.text(font, motivo.get(i), tx, y + 27 + fala.size() * 10 + i * 10, 0xFF9FD3B0);

		caixas.clear();
		foco = -1;
		y += altoFala + 4;
		for (int i = 0; i < ops.size(); i++) {
			var o = m.escolhas().get(i);
			Atitude at = Atitude.values()[Mth.clamp(o.atitude(), 0, Atitude.values().length - 1)];
			int h = ops.get(i).size() * 10 + 5;
			boolean em = completa() && !respondeu && mx >= x && mx < x + w && my >= y && my < y + h;
			if (em)
				foco = i;
			caixas.add(new int[]{y, y + h});
			int cor = 0xFF000000 | at.cor;
			g.fillGradient(x, y, x + w, y + h, em ? 0xF42A3C60 : 0xEC141E36, em ? 0xF41C2A48 : 0xEC0E1628);
			g.fill(x, y, x + (em ? 4 : 2), y + h, cor);
			if (em)
				g.outline(x, y, w, h, cor);
			int claro = completa() && !respondeu ? 0xFF : 0x70;
			g.text(font, (i + 1) + ".", x + 9, y + 3, claro << 24 | OURO & 0xFFFFFF);
			for (int j = 0; j < ops.get(i).size(); j++)
				g.text(font, ops.get(i).get(j), x + 23 + (em ? 2 : 0), y + 3 + j * 10, claro << 24 | CLARO & 0xFFFFFF);
			if (!at.rotulo.isEmpty()) {
				g.text(font, at.rotulo, x + w - 88, y + 3, claro << 24 | at.cor);
				if (o.chance() >= 0) {
					int b = x + w - 40;
					int c = o.chance() >= 70 ? 0x8FD98A : o.chance() >= 40 ? 0xF0D48A : 0xE8826B;
					for (int j = 0; j < 5; j++) // cinco pontos: quanto mais acesos, maior a chance
						g.fill(b + j * 6, y + 5, b + j * 6 + 4, y + 9, o.chance() > j * 20 ? claro << 24 | c : 0x40FFFFFF);
				}
			}
			y += h + 2;
		}
		if (foco >= 0 && m.escolhas().get(foco).chance() >= 0) {
			int c = m.escolhas().get(foco).chance();
			g.setTooltipForNextFrame(Component.literal(c >= 70 ? "Deve ser bem recebido" : c >= 40 ? "Pode dar certo ou não" : "Difícil de dar certo agora"), mx, my);
		}
	}

	private static int tamanho(FormattedCharSequence l) {
		int[] n = {0};
		l.accept((i, s, c) -> {
			n[0]++;
			return true;
		});
		return n[0];
	}

	private static FormattedCharSequence cortar(FormattedCharSequence l, int max) {
		return saida -> {
			int[] n = {0};
			l.accept((i, s, c) -> n[0]++ < max && saida.accept(i, s, c));
			return true;
		};
	}

	private static void painel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fillGradient(x, y, x + w, y + h, 0xE0182542, 0xE80C1428);
		g.outline(x, y, w, h, 0xA0F0D48A);
	}

	/** Barra que cresce para a direita com a confiança e para a esquerda com a mágoa. */
	private void confianca(GuiGraphicsExtractor g, int x, int y) {
		int meio = x + 31, v = Math.round(m.confianca() * 30 / 100F);
		g.fill(x, y, x + 62, y + 5, 0x60000000);
		if (v != 0)
			g.fill(Math.min(meio, meio + v), y + 1, Math.max(meio, meio + v), y + 4, v > 0 ? 0xFF8FD98A : 0xFFE8826B);
		g.fill(meio, y - 1, meio + 1, y + 6, 0xFFFFFFFF);
	}

	/** Busto de {@code e} numa moldura; {@code falando} mexe a cabeça. */
	public static void rosto(GuiGraphicsExtractor g, @org.jspecify.annotations.Nullable Entity e, int x, int y, int w, int h, int mx, boolean falando) {
		g.fillGradient(x, y, x + w, y + h, 0xFF6F93B8, 0xFF2C4260);
		if (e != null) {
			EntityRenderState s = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).createRenderState(e, 1F);
			net.mcreator.modespiritismominecraft.espiritismo.transito.client.FiguraRenderer.paraRetrato(s);
			s.shadowPieces.clear();
			s.outlineColor = 0;
			s.nameTag = null;
			s.scoreText = null;
			s.lightCoords = 0xF000F0;
			float gx = (float) Math.atan((x + w / 2F - mx) / 90F);
			if (s instanceof LivingEntityRenderState v) {
				v.bodyRot = 180F + gx * 14F + 12F;
				v.yRot = gx * 18F;
				v.xRot = falando ? Mth.sin(Util.getMillis() / 110F) * 5F : 0F; // mexe a cabeça enquanto fala
			}
			g.entity(s, h * 0.9F, new Vector3f(0F, e.getBbHeight() * 0.76F, 0F), new Quaternionf().rotateZ(Mth.PI), null, x, y, x + w, y + h);
		}
		g.outline(x, y, w, h, 0xC0F0D48A);
	}

	// ================================================================ Escolha

	private void escolher(int i) {
		if (!completa()) {
			inteira = true;
			return;
		}
		if (respondeu || i < 0 || i >= m.escolhas().size())
			return;
		respondeu = true;
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.4F));
		ClientPacketDistributor.sendToServer(new PacotesConvivio.Responder(m.passo(), i));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		escolher(foco);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		int n = e.key() - org.lwjgl.glfw.GLFW.GLFW_KEY_1, t = e.key() - org.lwjgl.glfw.GLFW.GLFW_KEY_KP_1;
		if (n >= 0 && n < 9 || t >= 0 && t < 9) {
			escolher(n >= 0 && n < 9 ? n : t);
			return true;
		}
		if (e.isConfirmation()) {
			inteira = true;
			return true;
		}
		return super.keyPressed(e);
	}

	@Override
	public void onClose() {
		if (!m.escolhas().isEmpty() && minecraft.getConnection() != null)
			ClientPacketDistributor.sendToServer(new PacotesConvivio.Responder(m.passo(), -1));
		super.onClose();
	}
}
