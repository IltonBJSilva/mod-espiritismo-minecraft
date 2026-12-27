package net.mcreator.modespiritismominecraft.espiritismo.viagem.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.RegistroCidade;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.transito.client.TelaRua;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.Papos;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.Viagem;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/** A viagem vista da janela do ônibus, com quem senta ao lado. O servidor decide a hora de chegar; daqui só sai o pedido de pular. */
public final class TelaViagem extends TelaRua {
	private static final int AZUL = 0x2F5D73, TEX = 512;
	private final Viagem.Cena c;
	private final Papos.Fala[] fala = new Papos.Fala[1];
	private final Pessoa vizinho;
	private FiguraEntity figura;
	private int idade, falaDesde, fecha = -1;
	private boolean pulou;
	private SoundInstance motor;

	private TelaViagem(Viagem.Cena c) {
		super("Viagem para " + c.destino(), AZUL, 4000, 4000);
		this.c = c;
		vizinho = Pessoa.de(c.vizinho());
		falaDesde = 70;
		fala[0] = Papos.com(vizinho, c.destino(), c.sorte());
	}

	public static void receber(Viagem.Cena c) {
		Minecraft.getInstance().setScreen(new TelaViagem(c));
	}

	public static void fechar() {
		if (Minecraft.getInstance().screen instanceof TelaViagem t && t.fecha < 0)
			t.fecha = t.idade;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return true;
	}

	/** Esc ou o botão: pede para pular; a janela só se fecha quando a chegada está pronta. */
	@Override
	public void onClose() {
		if (!pulou)
			ClientPacketDistributor.sendToServer(Viagem.Pular.AGORA);
		pulou = true;
	}

	@Override
	public void removed() {
		if (motor != null)
			minecraft.getSoundManager().stop(motor);
		motor = null;
	}

	@Override
	public void tick() {
		if (idade++ == 2) {
			motor = new SimpleSoundInstance(Sons.MOTOR_CARRO.get().location(), SoundSource.NEUTRAL, 0.22F, 1.15F, SoundInstance.createUnseededRandom(), true, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true);
			minecraft.getSoundManager().play(motor);
		}
		if (fecha >= 0 && idade - fecha > 12)
			minecraft.setScreen(null);
	}

	private float tempo() {
		return idade + parcial;
	}

	/** Blocos de paisagem já percorridos: sai devagar, corre e freia no fim. */
	private double andado(double t) {
		double d = c.duracao(), a = Math.min(t, 80), v = 1.0;
		double r = a * a / 160 * v;
		if (t > 80)
			r += (Math.min(t, d - 80) - 80) * v;
		if (t > d - 80) {
			double f = Math.min(t - (d - 80), 80);
			r += (f - f * f / 160) * v;
		}
		return r;
	}

	// ================================================================ Desenho

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g) {
		float t = tempo();
		g.nextStratum();
		// Parede do ônibus
		g.fill(0, 0, width, height, 0xFF2B3440);
		int painel = 96, wx = Math.max(10, width / 28), wy = 26, ww = width - 2 * wx, wh = Math.max(60, height - painel - wy - 22);
		g.fillGradient(0, 0, width, wy + wh + 16, 0xFFD9D3C4, 0xFFB9B2A2);
		g.fill(0, wy + wh + 16, width, wy + wh + 19, 0xFF6E7F8C);
		g.fillGradient(0, wy + wh + 19, width, height, 0xFF3A5A6C, 0xFF22323E);
		int bal = Math.round(Mth.sin(t * 0.9F) * 0.6F + Mth.sin(t * 0.37F) * 0.6F);
		moldura(g, wx - 5, wy - 5, ww + 10, wh + 10);
		g.enableScissor(wx, wy, wx + ww, wy + wh);
		paisagem(g, wx, wy + bal, ww, wh, t);
		g.disableScissor();
		// Vidro: reflexo e emenda entre as duas janelas
		g.fillGradient(wx, wy, wx + ww, wy + wh / 5, 0x28FFFFFF, 0x00FFFFFF);
		int mxj = wx + ww * 38 / 100;
		g.fill(mxj - 4, wy - 2, mxj + 5, wy + wh + 2, 0xFF2A2F36);
		g.fill(mxj - 2, wy - 2, mxj, wy + wh + 2, 0xFF525B66);
		cortina(g, wx, wy, Math.min(26, ww / 14), wh, t, false);
		cortina(g, wx + ww - Math.min(26, ww / 14), wy, Math.min(26, ww / 14), wh, t, true);
		topo(g, t);
		pessoa(g, wy + wh, t);
		conversa(g, height - painel, painel, t);
		// Começa e termina no escuro
		float escuro = Math.max(1 - t / 16F, fecha < 0 ? 0 : (idade - fecha + parcial) / 10F);
		if (escuro > 0) {
			g.nextStratum();
			g.fill(0, 0, width, height, (int) (Mth.clamp(escuro, 0F, 1F) * 255) << 24);
		}
	}

	private static void moldura(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fill(x + 2, y, x + w - 2, y + h, 0xFF23272E);
		g.fill(x, y + 2, x + w, y + h - 2, 0xFF23272E);
		g.fill(x + 2, y + 1, x + w - 2, y + 2, 0xFF525B66);
	}

	private void cortina(GuiGraphicsExtractor g, int x, int y, int w, int h, float t, boolean direita) {
		int faixas = Math.max(3, w / 4);
		for (int i = 0; i < faixas; i++) {
			int x0 = x + i * w / faixas, x1 = x + (i + 1) * w / faixas, balanco = Math.round(Mth.sin(t * 0.11F + i) * 1.5F);
			g.fill(x0, y, x1, y + h - 3 + balanco, i % 2 == 0 ? 0xFF3F7084 : 0xFF33596B);
		}
		int ax = direita ? x : x + w - 1;
		g.fill(ax, y, ax + 1, y + h - 4, 0x60000000);
	}

	private static Identifier camada(String n) {
		return Identifier.fromNamespaceAndPath("espiritismo_viagem", "textures/gui/" + n + ".png");
	}

	/** Uma camada que se repete para os lados; {@code de}/{@code ate} limitam em pixels da camada (para as cidades das pontas). */
	private void camada(GuiGraphicsExtractor g, String n, double anda, int y, int alto, int cor, double de, double ate, float larguraVista) {
		int i0 = (int) Math.floor(anda / TEX), i1 = (int) Math.floor((anda + larguraVista) / TEX);
		for (int i = i0; i <= i1; i++) {
			if (i * (double) TEX + TEX <= de || i * (double) TEX >= ate)
				continue;
			g.pose().pushMatrix();
			g.pose().translate((float) (i * (double) TEX - anda), y);
			g.blit(RenderPipelines.GUI_TEXTURED, camada(n), 0, 0, 0F, 0F, TEX, alto, TEX, alto, TEX, alto, cor);
			g.pose().popMatrix();
		}
	}

	private static int mistura(int a, int b, float k) {
		return ARGB.srgbLerp(Mth.clamp(k, 0F, 1F), a, b);
	}

	private void paisagem(GuiGraphicsExtractor g, int x, int y, int w, int h, float t) {
		var l = minecraft.level;
		float hora = Math.floorMod(l.getOverworldClockTime(), 24000L);
		// 1 = dia, 0 = noite; perto de 0 e 12500, o céu fica dourado
		float dia = hora < 12000 ? Math.min(1, 0.55F + hora / 1500F) : hora < 13800 ? 1 - (hora - 12000) / 1800F : hora > 22200 ? (hora - 22200) / 1800F * 0.55F : 0;
		float ouro = Math.max(0, 1 - Math.abs(hora - 12400) / 1500F) + Math.max(0, 1 - Math.min(Math.abs(hora - 23600), hora + 400) / 1300F);
		boolean chuva = l.isRaining();
		int alto = mistura(0xFF0B1230, 0xFF5B9EDC, dia), baixo = mistura(0xFF1B2748, 0xFFBFE0F2, dia);
		alto = mistura(alto, 0xFF6A6FA8, ouro * 0.5F);
		baixo = mistura(baixo, 0xFFF6B27A, ouro * 0.8F);
		if (chuva) {
			alto = mistura(alto, mistura(0xFF141A26, 0xFF7C8794, dia), 0.8F);
			baixo = mistura(baixo, mistura(0xFF1C2330, 0xFFA5AEB6, dia), 0.8F);
		}
		g.fillGradient(x, y - 2, x + w, y + h * 2 / 3, alto, baixo);
		if (dia < 0.5F && !chuva) {
			RandomSource r = RandomSource.create(7);
			for (int i = 0; i < 90; i++) {
				int sx = x + r.nextInt(w), sy = y + r.nextInt(Math.max(1, h / 2)), b = (int) ((0.5F - dia) * 2 * (150 + 80 * Mth.sin(t * 0.08F + i)));
				g.fill(sx, sy, sx + 1, sy + 1, Mth.clamp(b, 0, 255) << 24 | 0xFFFFFF);
			}
			disco(g, x + w * 3 / 4, y + h / 6, Math.max(5, h / 22), 0xFFE9EEF6);
		} else if (!chuva)
			disco(g, x + w / 4 + (int) (w * 0.4F * Math.min(1, hora / 12000F)), y + h / 8 + (int) (h * 0.25F * Math.abs(hora / 12000F - 0.4F)), Math.max(6, h / 18), mistura(0xFFFFF2B8, 0xFFFFC070, ouro));
		int luz = mistura(0xFF3B4668, 0xFFFFFFFF, dia), quente = mistura(luz, 0xFFFFC49A, ouro * 0.45F);
		if (chuva)
			quente = mistura(quente, 0xFF8A939C, 0.4F);
		float k = h / 236F;
		double d = andado(t), fim = andado(c.duracao());
		float vista = w / k;
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(k, k);
		camada(g, "nuvens", d * 0.05 + t * 0.02, 6, 72, ARGB.multiply(quente, chuva ? 0xA0B0B8C0 : 0xE0FFFFFF), -1e9, 1e9, vista);
		camada(g, "montanhas", d * 0.12, 62, 96, mistura(quente, baixo, 0.25F), -1e9, 1e9, vista);
		camada(g, "morros", d * 0.45, 90, 96, quente, -1e9, 1e9, vista);
		camada(g, "campo", d * 1.5, 114, 112, quente, -1e9, 1e9, vista);
		// A cidade de onde se sai fica para trás; a do destino vem chegando.
		double vc = 3.4, chega = fim * vc - (c.metropole() ? 300 : 120);
		int predios = mistura(mistura(0xFF565F86, 0xFFFFFFFF, dia), 0xFFFFC49A, ouro * 0.35F);
		camada(g, "cidade", d * vc + 220, 86, 128, predios, -1e9, TEX, vista);
		camada(g, "cidade", d * vc - (chega % TEX + TEX) % TEX, 86, 128, predios, chega - (chega % TEX + TEX) % TEX, 1e9, vista);
		camada(g, "beira", d * 7, 112, 128, quente, -1e9, 1e9, vista);
		g.pose().popMatrix();
		if (chuva) {
			RandomSource r = RandomSource.create(3);
			for (int i = 0; i < 110; i++) {
				float v = 7 + r.nextFloat() * 5;
				int rx = x + (int) Mth.positiveModulo(r.nextFloat() * w - t * v * 1.4F, w), ry = y + (int) Mth.positiveModulo(r.nextFloat() * h + t * v, h), n = 3 + r.nextInt(5);
				for (int j = 0; j < n; j++)
					g.fill(rx - j, ry + j, rx - j + 1, ry + j + 1, 0x80D6E6F2);
			}
		}
	}

	private static void disco(GuiGraphicsExtractor g, int cx, int cy, int r, int cor) {
		for (int j = -r; j <= r; j++) {
			int m = (int) Math.round(Math.sqrt(r * r - j * j));
			g.fill(cx - m, cy + j, cx + m, cy + j + 1, cor);
		}
	}

	/** Trajeto e botão de pular. */
	private void topo(GuiGraphicsExtractor g, float t) {
		int bw = 74, x0 = 12, x1 = width - bw - 22, y = 8;
		float f = Mth.clamp((float) (andado(t) / andado(c.duracao())), 0F, 1F);
		String a = caber(c.origem(), (x1 - x0) / 3), b = caber(c.destino(), (x1 - x0) / 3);
		g.text(font, a, x0, y, 0xFF33424E, false);
		g.text(font, b, x1 - font.width(b), y, 0xFF1E5C74, false);
		int l0 = x0 + font.width(a) + 8, l1 = x1 - font.width(b) - 8, lx = l0 + Math.round((l1 - l0) * f);
		g.fill(l0, y + 4, l1, y + 5, 0x60304050);
		g.fill(l0, y + 3, lx, y + 6, 0xFF2F6F8E);
		g.fill(lx - 6, y - 1, lx + 6, y + 7, 0xFF2F5D73); // o ônibus no mapa
		g.fill(lx - 5, y, lx + 5, y + 3, 0xFFCFE6EE);
		g.fill(lx - 4, y + 7, lx - 2, y + 9, 0xFF1B1F24);
		g.fill(lx + 2, y + 7, lx + 4, y + 9, 0xFF1B1F24);
		boolean espera = pulou || t >= c.duracao();
		botao(g, width - bw - 12, y - 4, bw, 15, espera ? "Chegando…" : "Pular (Esc)", AZUL, !espera && fecha < 0, this::onClose);
	}

	/** Quem viaja ao lado, no banco da frente à direita. */
	private void pessoa(GuiGraphicsExtractor g, int base, float t) {
		if (figura == null) {
			figura = new FiguraEntity(RegistroCidade.FIGURA.get(), minecraft.level);
			figura.visual(vizinho.visual());
		}
		int h = Math.min(150, Math.max(80, height * 2 / 5)), w = h, x = width - w - Math.max(18, width / 14), y = base + 24 - h;
		g.fill(x + w / 4 - 6, y + h * 3 / 10, x + w * 3 / 4 + 6, base + 24, 0xFF274B5C); // encosto
		g.fill(x + w / 4 - 3, y + h * 3 / 10 + 3, x + w * 3 / 4 + 3, base + 24, 0xFF2F5D73);
		g.fill(x + w * 3 / 8, y + h / 7, x + w * 5 / 8, y + h * 3 / 10, 0xFFE6E2D6); // apoio de cabeça
		EntityRenderState s = minecraft.getEntityRenderDispatcher().getRenderer(figura).createRenderState(figura, 1F);
		s.shadowPieces.clear();
		s.outlineColor = 0;
		s.nameTag = null;
		s.scoreText = null;
		s.lightCoords = 0xF000F0;
		s.ageInTicks = t;
		boolean falando = t > falaDesde && letras() < fala[0].texto().length();
		if (s instanceof LivingEntityRenderState v) {
			v.bodyRot = 180F + 24F;
			v.yRot = t < falaDesde - 15 ? -38F : 10F + Mth.sin(t * 0.03F) * 5F;
			v.xRot = falando ? Mth.sin(t * 0.45F) * 5F : 2F;
		}
		g.entity(s, h * 0.62F, new Vector3f(0F, figura.getBbHeight() * 0.62F, 0F), new Quaternionf().rotateZ(Mth.PI), null, x, y, x + w, y + h);
	}

	private int letras() {
		return Mth.clamp((int) ((tempo() - falaDesde) * 2.6F), 0, fala[0].texto().length());
	}

	private void conversa(GuiGraphicsExtractor g, int y, int h, float t) {
		int x = 10, w = width - 20;
		g.fillGradient(x, y - 2, x + w, y + h - 8, 0xF0182236, 0xF00C1222);
		g.outline(x, y - 2, w, h - 6, 0x50FFFFFF);
		if (t < falaDesde) {
			g.text(font, c.bichos() > 0 ? (c.bichos() == 1 ? "Seu bicho se ajeitou perto dos seus pés." : "Seus bichos se ajeitaram perto dos seus pés.") : "O ônibus ganha a estrada.", x + 10, y + 8, SUAVE);
			return;
		}
		g.text(font, vizinho.nome(), x + 10, y + 5, OURO);
		int n = letras(), total = n;
		int k = y + 17;
		for (FormattedCharSequence s : font.split(Component.literal(fala[0].texto()), w - 20)) {
			StringBuilder b = new StringBuilder();
			s.accept((i, e, cp) -> {
				b.appendCodePoint(cp);
				return true;
			});
			String u = b.toString();
			if (n <= 0)
				break;
			g.text(font, u.substring(0, Math.min(n, u.length())), x + 10, k, CLARO);
			n -= u.length() + 1;
			k += 10;
		}
		List<Papos.Resposta> r = fala[0].respostas();
		if (total < fala[0].texto().length() || r.isEmpty())
			return;
		int lado = (w - 20 - 6 * (r.size() - 1)) / r.size();
		// Lado a lado quando as frases cabem inteiras; senão, uma embaixo da outra.
		boolean linha = r.stream().allMatch(o -> font.width(o.texto()) <= lado - 10);
		int bw = linha ? lado : w - 20, by = y + h - (linha ? 27 : 11 + 15 * r.size());
		for (int i = 0; i < r.size(); i++) {
			Papos.Resposta o = r.get(i);
			botao(g, linha ? x + 10 + i * (bw + 6) : x + 10, linha ? by : by + i * 15, bw, linha ? 16 : 14, o.texto(), 0x2F5D73, true, () -> {
				fala[0] = o.depois();
				falaDesde = idade + 4;
			});
		}
	}
}
