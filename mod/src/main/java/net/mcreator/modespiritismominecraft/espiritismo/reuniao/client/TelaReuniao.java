package net.mcreator.modespiritismominecraft.espiritismo.reuniao.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.client.TelaConversa;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.reuniao.Fase;
import net.mcreator.modespiritismominecraft.espiritismo.reuniao.Funcao;
import net.mcreator.modespiritismominecraft.espiritismo.reuniao.Reuniao;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A reunião vista de dentro: a sala continua aparecendo atrás. Em cima, as cinco fases e o recolhimento; embaixo, quem fala e as escolhas. Cada voz tem
 * cor e etiqueta próprias. Na prece, um círculo de luz marca a respiração; no exame, cada trecho é julgado à parte.
 */
public class TelaReuniao extends TelaCalma {
	/** Cor e etiqueta por voz, na ordem de {@link Reuniao.Voz}. */
	private static final int[] CORES = {0xAEB8CC, 0xF0D48A, 0x8FD98A, 0xB9A6F2, 0x8CC4F0};
	private static final String[] ETIQUETAS = {"Na sala", "Direção", "Na mesa", "Psicofonia", "Dentro de você"};
	private static final long RESPIRO = 3200, FOLGA = 520;

	private CompoundTag t;
	private int numero = -1;
	private long desde, mudou, abriu;
	private boolean inteiro, respondeu, saindo, mostrou;
	private boolean escondeu, semGui;
	private String aviso = "";
	private int avisoCor;
	private float nivel = -1;
	// Prece
	private int acertos, tocado;
	private long brilho;
	// Exame: 0 sem marca, 1 serve, 2 não serve
	private int[] marcas = {};

	public TelaReuniao(CompoundTag t) {
		super("Reunião mediúnica");
		abriu = Util.getMillis();
		por(t);
	}

	/** O placar e as missões dão lugar à sala enquanto a reunião dura. */
	@Override
	protected void init() {
		if (!escondeu) {
			escondeu = true;
			semGui = minecraft.options.hideGui;
			minecraft.options.hideGui = true;
		}
	}

	@Override
	public void removed() {
		if (escondeu)
			minecraft.options.hideGui = semGui;
		escondeu = false;
	}

	void por(CompoundTag n) {
		boolean novo = n.getIntOr("numero", 0) != numero;
		t = n;
		int d = n.getIntOr("delta", 0);
		if (d != 0) {
			aviso = (d > 0 ? "+" : "") + d + "  " + n.getStringOr("motivo", "");
			avisoCor = d > 0 ? VERDE : LARANJA;
			mudou = Util.getMillis();
		}
		if (!novo)
			return;
		numero = n.getIntOr("numero", 0);
		desde = Util.getMillis();
		inteiro = respondeu = mostrou = false;
		acertos = tocado = 0;
		brilho = 0;
		marcas = new int[textos(n, "trechos").size()];
	}

	// ================================================================ Para as gravações

	/** Avança sozinha: completa o texto e responde {@code opcao}; na prece, conta tudo certo; no exame, marca como {@code opcao} pedir (-1 = certo). */
	public static void demonstrar(int opcao) {
		if (!(Minecraft.getInstance().screen instanceof TelaReuniao r) || r.respondeu)
			return;
		switch (r.tipo()) {
			case PRECE -> r.responder(r.t.getIntOr("pulsos", 0));
			case EXAME -> {
				if (r.mostrou)
					r.responder(r.mascara());
				else {
					for (int i = 0; i < r.marcas.length; i++)
						r.marcas[i] = opcao < 0 ? (r.t.getIntOr("certo", 0) >> i & 1) != 0 ? 1 : 2 : opcao == 0 ? 1 : 2;
					r.mostrou = true;
				}
			}
			default -> r.responder(Math.max(0, opcao));
		}
	}

	/** Tipo do passo atual ("" se a tela não está aberta), para as gravações. */
	public static String passo() {
		return Minecraft.getInstance().screen instanceof TelaReuniao r ? r.tipo().name() + ":" + Reuniao.Voz.values()[r.voz()].name() + ":" + Fase.values()[r.t.getIntOr("fase", 0)].name() + ":" + r.t.getBooleanOr("vez", false) + ":" + r.numero : "";
	}

	// ================================================================ Dados

	private Reuniao.Tipo tipo() {
		return Reuniao.Tipo.values()[Mth.clamp(t.getIntOr("tipo", 0), 0, Reuniao.Tipo.values().length - 1)];
	}

	private int voz() {
		return Mth.clamp(t.getIntOr("voz", 0), 0, CORES.length - 1);
	}

	private boolean minhaVez() {
		return t.getBooleanOr("vez", true) && !respondeu;
	}

	private @Nullable Entity quem() {
		int id = t.getIntOr("quem", -1);
		return id < 0 || minecraft.level == null ? null : minecraft.level.getEntity(id);
	}

	private int letras() {
		return inteiro ? Integer.MAX_VALUE : (int) ((Util.getMillis() - desde) / 17);
	}

	private boolean completo() {
		return letras() >= t.getStringOr("texto", "").length();
	}

	private void responder(int valor) {
		if (respondeu || !t.getBooleanOr("vez", true))
			return;
		respondeu = true;
		pedir("responder", numero, valor, "");
	}

	private int mascara() {
		int m = 0;
		for (int i = 0; i < marcas.length; i++)
			if (marcas[i] == 1)
				m |= 1 << i;
		return m;
	}

	// ================================================================ Andamento

	@Override
	public void tick() {
		var p = minecraft.player;
		if (p == null)
			return;
		// O olhar vai devagar para quem está falando.
		Entity e = quem();
		if (e != null && e != p) {
			boolean sentada = e instanceof FiguraEntity f && f.pose() == FiguraEntity.Pose.SENTADA;
			Vec3 d = (sentada ? e.position().add(0, 0.8, 0) : e.getEyePosition()).subtract(p.getEyePosition());
			float y = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG), x = (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
			p.setYRot(p.getYRot() + Mth.wrapDegrees(y - p.getYRot()) * 0.14F);
			p.setXRot(Mth.lerp(0.14F, p.getXRot(), Mth.clamp(x + (textos(t, "opcoes").isEmpty() || !sentada ? 10F : 14F), -25F, 38F)));
		}
		if (tipo() == Reuniao.Tipo.PRECE && minhaVez() && Util.getMillis() - desde > RESPIRO * t.getIntOr("pulsos", 1) + 300)
			responder(acertos);
	}

	/** Onde está a respiração agora: 0 vazio, 1 cheio. */
	private float respiro() {
		return (float) (0.5 - 0.5 * Math.cos((Util.getMillis() - desde) % RESPIRO / (double) RESPIRO * Math.PI * 2));
	}

	private void tocar() {
		if (!minhaVez())
			return;
		long q = (Util.getMillis() - desde) % RESPIRO;
		int n = 1 + (int) ((Util.getMillis() - desde) / RESPIRO);
		if (tocado == n)
			return;
		tocado = n;
		if (Math.abs(q - RESPIRO / 2) <= FOLGA) {
			acertos++;
			brilho = Util.getMillis();
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F + acertos * 0.12F, 0.8F));
		}
	}

	// ================================================================ Desenho

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
		g.fillGradient(0, 0, width, 60, 0xB0060C1C, 0x00060C1C);
		g.fillGradient(0, height / 3, width, height, 0x00060C1C, 0xC0060C1C);
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		alto(g);
		switch (tipo()) {
			case EXAME -> exame(g);
			case FIM -> fim(g);
			case PRECE -> {
				circulo(g);
				fala(g);
			}
			default -> fala(g);
		}
		if (saindo)
			sair(g);
		long c = Util.getMillis() - abriu;
		if (c < 1100)
			g.fill(0, 0, width, height, Mth.clamp((int) (255 * (1 - c / 1100F)), 0, 255) << 24);
	}

	private void alto(GuiGraphicsExtractor g) {
		int n = Fase.values().length, fase = t.getIntOr("fase", 0), w = Math.min(width - 16, 400), cada = w / n, x = (width - w) / 2;
		for (int i = 0; i < n; i++) {
			int fx = x + i * cada;
			String s = Fase.values()[i].curto;
			int c = i == fase ? OURO : i < fase ? 0xFF9FB08A : 0xFF707A90;
			g.fill(fx + 2, 17, fx + cada - 2, 19, c);
			g.text(font, s, fx + (cada - font.width(s)) / 2, 6, c, true);
		}
		int alvo = t.getIntOr("recolhimento", 50);
		nivel = nivel < 0 ? alvo : Mth.lerp(0.06F, nivel, alvo);
		String r = "Recolhimento", nome = alvo < 35 ? "mesa dispersa" : alvo < 65 ? "mesa atenta" : "mesa serena";
		int cor = alvo < 35 ? 0xE8A06B : alvo < 65 ? 0xE8D48A : 0x8FD9C8, bw = 90, bx = x + 4 + font.width(r) + 6;
		g.text(font, r, x + 4, 25, CLARO, true);
		g.fill(bx, 26, bx + bw, 32, 0xA0000000);
		g.fillGradient(bx, 26, bx + Math.round(bw * nivel / 100F), 32, cor(cor, 1.15F), cor(cor, 0.8F));
		g.outline(bx - 1, 25, bw + 2, 8, 0x70FFFFFF);
		g.text(font, nome, bx + bw + 6, 25, 0xFF000000 | cor, true);
		Funcao f = Funcao.de(t.getIntOr("funcao", 0));
		String s = f.nome;
		g.text(font, s, x + w - 4 - font.width(s), 25, 0xFF000000 | f.cor, true);
		long passou = Util.getMillis() - mudou;
		if (passou < 4200 && !aviso.isEmpty()) {
			int a = (int) (255 * Mth.clamp((4200 - passou) / 700F, 0.05F, 1F));
			g.text(font, aviso, bx, 37, a << 24 | avisoCor & 0xFFFFFF, true);
		}
	}

	private void fala(GuiGraphicsExtractor g) {
		Entity e = quem();
		int w = Math.min(width - 16, 430), x = (width - w) / 2, retrato = e == null ? 0 : 50, tx = x + (e == null ? 11 : retrato + 15), tw = x + w - tx - 10, voz = voz(), cor = 0xFF000000 | CORES[voz];
		List<FormattedCharSequence> linhas = font.split(Component.literal(t.getStringOr("texto", "")), tw);
		String percebe = t.getStringOr("percebe", "");
		int altoPercebe = percebe.isEmpty() ? 0 : altura(percebe, tw) + 3;
		List<String> ops = textos(t, "opcoes");
		List<List<FormattedCharSequence>> os = new ArrayList<>();
		int altoOps = 0;
		for (int i = 0; i < ops.size(); i++) {
			var l = font.split(Component.literal(i + 1 + ". " + ops.get(i)), w - 18);
			os.add(l);
			altoOps += l.size() * 10 + 7;
		}
		boolean mostra = !ops.isEmpty() && completo();
		int altoFala = Math.max(retrato == 0 ? 0 : 66, 26 + linhas.size() * 10 + altoPercebe + (ops.isEmpty() ? 12 : 4)), y = height - 8 - altoFala - (ops.isEmpty() ? 0 : altoOps + 2);
		boolean espirito = voz == Reuniao.Voz.PSICOFONIA.ordinal();
		g.fillGradient(x, y, x + w, y + altoFala, espirito ? 0xEE2A2350 : 0xEA182542, espirito ? 0xF4161230 : 0xF00C1428);
		g.outline(x, y, w, altoFala, cor);
		if (espirito) // moldura dupla: quem fala empresta a voz
			g.outline(x + 2, y + 2, w - 4, altoFala - 4, 0x60B9A6F2);
		if (e != null) {
			TelaConversa.rosto(g, e, x + 7, y + 7, retrato, Math.min(altoFala - 14, 60), mx, !completo());
		}
		String et = ETIQUETAS[voz], nome = t.getStringOr("nome", "");
		int ew = font.width(et) + 8;
		g.fill(tx, y + 6, tx + ew, y + 17, cor(CORES[voz], 0.45F));
		g.fill(tx, y + 6, tx + 2, y + 17, cor);
		g.text(font, et, tx + 5, y + 8, 0xFFFFFFFF, false);
		g.text(font, font.plainSubstrByWidth(nome, tw - ew - 6), tx + ew + 5, y + 8, cor, true);
		int falta = letras(), ty = y + 22;
		for (FormattedCharSequence l : linhas) {
			int n = tamanho(l);
			if (falta <= 0)
				break;
			g.text(font, falta >= n ? l : cortar(l, falta), tx, ty, CLARO, false);
			falta -= n + 1;
			ty += 10;
		}
		if (!percebe.isEmpty())
			paragrafo(g, percebe, tx, y + 25 + linhas.size() * 10, tw, 0xFFC9BBFF);
		if (tipo() == Reuniao.Tipo.PRECE)
			return;
		if (!minhaVez()) {
			String s = respondeu ? "…" : t.getStringOr("espera", "");
			g.text(font, s, x + w - 8 - font.width(s), y + altoFala - 11, SUAVE, false);
		} else if (ops.isEmpty() && completo()) {
			String s = "Espaço ou clique ▸";
			g.text(font, s, x + w - 8 - font.width(s), y + altoFala - 11, Util.getMillis() / 500 % 2 == 0 ? OURO : SUAVE, false);
		}
		if (!mostra)
			return;
		y += altoFala + 2;
		boolean pode = minhaVez();
		for (int i = 0; i < os.size(); i++) {
			int h = os.get(i).size() * 10 + 5, k = i;
			boolean em = pode && !saindo && dentro(x, y, w, h);
			g.fillGradient(x, y, x + w, y + h, em ? 0xF42E4066 : 0xEC141E36, em ? 0xF41E2C4C : 0xEC0E1628);
			g.outline(x, y, w, h, em ? cor : 0x40FFFFFF);
			g.fill(x, y, x + (em ? 4 : 2), y + h, cor);
			for (int j = 0; j < os.get(i).size(); j++)
				g.text(font, os.get(i).get(j), x + 10, y + 3 + j * 10, pode ? em ? 0xFFFFFFFF : CLARO : 0xFF7A8294, false);
			if (pode)
				area(x, y, w, h, () -> responder(k));
			y += h + 2;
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

	private static FormattedCharSequence cortar(FormattedCharSequence l, int n) {
		return saida -> {
			int[] k = {0};
			return l.accept((i, s, c) -> k[0]++ < n && saida.accept(i, s, c));
		};
	}

	private static void disco(GuiGraphicsExtractor g, int cx, int cy, float r, int cor) {
		for (int dy = (int) -r; dy <= r; dy++) {
			int dx = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
			if (dx > 0)
				g.fill(cx - dx, cy + dy, cx + dx, cy + dy + 1, cor);
		}
	}

	private void circulo(GuiGraphicsExtractor g) {
		int cx = width / 2, cy = height / 2 - 14, cheio = 36;
		float k = respiro();
		boolean agora = Math.abs((Util.getMillis() - desde) % RESPIRO - RESPIRO / 2) <= FOLGA;
		disco(g, cx, cy, cheio + 3, 0x50102040);
		for (int a = 0; a < 90; a++) { // o aro
			double r = a * Math.PI / 45;
			int px = cx + (int) Math.round(Math.cos(r) * (cheio + 3)), py = cy + (int) Math.round(Math.sin(r) * (cheio + 3));
			g.fill(px, py, px + 1, py + 1, agora ? 0xFFFFFFFF : OURO);
		}
		disco(g, cx, cy, 4 + (cheio - 4) * k, 0x38F0D48A);
		disco(g, cx, cy, 3 + (cheio - 12) * k, 0x50F6E4B0);
		disco(g, cx, cy, 2 + (cheio - 22) * k, 0x90FFF6DC);
		long b = Util.getMillis() - brilho;
		if (b < 600)
			disco(g, cx, cy, cheio + b / 30F, (int) (90 * (1 - b / 600F)) << 24 | 0xFFF6DC);
		int n = t.getIntOr("pulsos", 1), x0 = cx - (n * 12 - 4) / 2;
		for (int i = 0; i < n; i++) {
			g.fill(x0 + i * 12, cy + cheio + 10, x0 + i * 12 + 8, cy + cheio + 14, i < acertos ? OURO : 0x80707A90);
			g.outline(x0 + i * 12 - 1, cy + cheio + 9, 10, 6, 0x60FFFFFF);
		}
		area(cx - cheio - 8, cy - cheio - 8, cheio * 2 + 16, cheio * 2 + 16, this::tocar);
	}

	private void exame(GuiGraphicsExtractor g) {
		List<String> tr = textos(t, "trechos"), pq = textos(t, "porques");
		int certo = t.getIntOr("certo", 0), w = Math.min(width - 16, 410), x = (width - w) / 2, tw = w - 92, h = 44;
		int[] alt = new int[tr.size()];
		for (int i = 0; i < tr.size(); i++) {
			alt[i] = Math.max(22, altura("“" + tr.get(i) + "”", tw) + 8 + (mostrou ? altura(pq.get(i), w - 34) + 2 : 0));
			h += alt[i] + 4;
		}
		h += 22;
		int y = Math.max(48, 48 + (height - 54 - h) / 2);
		painel(g, x, y, w, h, 0x8FD98A);
		g.text(font, "Exame em grupo", x + 9, y + 7, OURO, true);
		String as = "assina: " + t.getStringOr("assina", "");
		g.text(font, as, x + w - 9 - font.width(as), y + 7, SUAVE, false);
		g.text(font, mostrou ? "O que o grupo conversou:" : "Clique em cada trecho: serve ou não serve? O nome não conta.", x + 9, y + 20, CLARO, false);
		int cy = y + 33;
		for (int i = 0; i < tr.size(); i++) {
			boolean serve = (certo >> i & 1) != 0, acertou = marcas[i] == (serve ? 1 : 2), em = !mostrou && !saindo && dentro(x + 8, cy, w - 16, alt[i]);
			g.fillGradient(x + 8, cy, x + w - 8, cy + alt[i], em ? 0xFF34466E : 0xFF26334F, em ? 0xFF24345A : 0xFF18223A);
			int c = mostrou ? serve ? VERDE : LARANJA : marcas[i] == 0 ? 0xFF707A90 : marcas[i] == 1 ? VERDE : LARANJA;
			g.fill(x + 8, cy, x + 11, cy + alt[i], c);
			int ty = paragrafo(g, "“" + tr.get(i) + "”", x + 17, cy + 5, tw, CLARO);
			String s = mostrou ? serve ? "serve" : "não serve" : marcas[i] == 0 ? "?" : marcas[i] == 1 ? "serve" : "não serve";
			g.text(font, s, x + w - 14 - font.width(s), cy + 5, c, true);
			if (mostrou) {
				if (!acertou)
					g.text(font, "você pensou diferente", x + w - 14 - font.width("você pensou diferente"), cy + 15, SUAVE, false);
				paragrafo(g, pq.get(i), x + 17, ty + 1, w - 34, SUAVE);
			} else {
				int k = i;
				if (minhaVez())
					area(x + 8, cy, w - 16, alt[i], () -> marcas[k] = marcas[k] == 1 ? 2 : 1);
			}
			cy += alt[i] + 4;
		}
		boolean todas = true;
		for (int m : marcas)
			todas &= m != 0;
		if (respondeu || !t.getBooleanOr("vez", true))
			g.text(font, "Esperando as outras pessoas da mesa…", x + 9, cy + 6, SUAVE, false);
		else if (mostrou) {
			g.text(font, font.plainSubstrByWidth("Base: " + t.getStringOr("base", ""), w - 110), x + 9, cy + 6, SUAVE, false);
			botao(g, x + w - 92, cy + 1, 84, 16, "Continuar", 0x2F6B45, true, () -> responder(mascara()));
		} else
			botao(g, x + w - 132, cy + 1, 124, 16, "Ouvir o grupo", 0x2F6B45, todas, () -> mostrou = true);
	}

	private void fim(GuiGraphicsExtractor g) {
		List<String> l = textos(t, "ata");
		int w = Math.min(width - 16, 360), x = (width - w) / 2, h = 74;
		for (String s : l)
			h += altura(s, w - 34) + 4;
		int y = Math.max(46, 46 + (height - 52 - h) / 2), c = y + 25;
		painel(g, x, y, w, h, OURO);
		g.text(font, "O que fica desta reunião", x + 10, y + 8, OURO, true);
		for (String s : l) {
			g.fill(x + 12, c + 2, x + 15, c + 5, OURO);
			c = paragrafo(g, s, x + 22, c, w - 34, CLARO) + 4;
		}
		String s = "Todas as funções ajudaram igual. Leve a calma para casa.";
		g.text(font, s, x + (w - font.width(s)) / 2, c + 4, SUAVE, false);
		botao(g, x + w / 2 - 55, y + h - 24, 110, 17, "Levantar-se", 0x2F6B45, minhaVez(), () -> responder(0));
	}

	private void sair(GuiGraphicsExtractor g) {
		soMeusCliques();
		g.fill(0, 0, width, height, 0x90060C1C);
		int w = 230, h = 62, x = (width - w) / 2, y = (height - h) / 2;
		painel(g, x, y, w, h, OURO);
		String s = "Sair em silêncio da reunião?";
		g.text(font, s, x + (w - font.width(s)) / 2, y + 11, CLARO, true);
		botao(g, x + 12, y + 34, 100, 17, "Continuar aqui", 0x2F6B45, true, () -> saindo = false);
		botao(g, x + w - 112, y + 34, 100, 17, "Sair", 0x7A5A24, true, () -> {
			pedir("sair", 0, 0, "");
			minecraft.setScreen(null);
		});
	}

	// ================================================================ Entrada

	/** Texto pela metade: completa. Fala: continua. */
	private boolean adiante() {
		if (saindo)
			return true;
		if (tipo() == Reuniao.Tipo.PRECE) {
			tocar();
			return true;
		}
		if (tipo() == Reuniao.Tipo.EXAME || tipo() == Reuniao.Tipo.FIM)
			return false;
		if (!completo()) {
			inteiro = true;
			return true;
		}
		if (textos(t, "opcoes").isEmpty() && minhaVez()) {
			clique();
			responder(0);
		}
		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		return super.mouseClicked(e, duplo) || tipo() != Reuniao.Tipo.PRECE && adiante();
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		int k = e.key();
		if (k == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
			saindo = !saindo;
			return true;
		}
		if (k == org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE || k == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER)
			return adiante();
		int n = k - org.lwjgl.glfw.GLFW.GLFW_KEY_1, q = k - org.lwjgl.glfw.GLFW.GLFW_KEY_KP_1, o = n >= 0 && n < 9 ? n : q;
		if (!saindo && o >= 0 && o < textos(t, "opcoes").size() && tipo() == Reuniao.Tipo.ESCOLHA && minhaVez()) {
			if (completo()) {
				clique();
				responder(o);
			} else
				inteiro = true;
			return true;
		}
		return true;
	}

	/** Fechada por fora (outra tela, comando): a pessoa se levanta. */
	@Override
	public void onClose() {
		pedir("sair", 0, 0, "");
		super.onClose();
	}
}
