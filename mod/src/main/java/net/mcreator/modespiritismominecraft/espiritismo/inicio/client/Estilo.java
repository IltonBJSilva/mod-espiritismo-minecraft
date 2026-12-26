package net.mcreator.modespiritismominecraft.espiritismo.inicio.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import java.util.List;

/** Aparência comum das telas de entrada: luzes que seguem o mouse, painéis, títulos, botões animados e frases. */
final class Estilo {
	static final int OURO = 0xFFF0D48A, CLARO = 0xFFF4F0E4, SUAVE = 0xFFB9C4DA, AZUL = 0xFF7FD6E8;

	/** Citações conferidas nas obras; as dicas não têm fonte porque são do jogo. */
	record Frase(String texto, String fonte) {
	}

	static final List<Frase> CITACOES = List.of(
			new Frase("Fora da caridade não há salvação.", "O Evangelho segundo o Espiritismo, cap. XV"),
			new Frase("Espíritas! amai-vos, este o primeiro ensinamento; instruí-vos, este o segundo.", "O Evangelho segundo o Espiritismo, cap. VI, item 5"),
			new Frase("Reconhece-se o verdadeiro espírita pela sua transformação moral e pelos esforços que emprega para domar suas inclinações más.", "O Evangelho segundo o Espiritismo, cap. XVII, item 4"),
			new Frase("Que é Deus? — Deus é a inteligência suprema, causa primária de todas as coisas.", "O Livro dos Espíritos, questão 1"),
			new Frase("Onde está escrita a lei de Deus? — Na consciência.", "O Livro dos Espíritos, questão 621"),
			new Frase("Benevolência para com todos, indulgência para as imperfeições dos outros, perdão das ofensas.", "O Livro dos Espíritos, questão 886"));

	static final List<Frase> DICAS = List.of(
			new Frase("A tecla K abre o Livro de Missões: ele mostra o que fazer agora e para onde ir.", "Dica"),
			new Frase("A Bússola Espiritual aponta o Centro Espírita mais próximo.", "Dica"),
			new Frase("Espírito perturbador não se vence com espada: converse e faça uma prece (tecla B).", "Dica"),
			new Frase("Perdido no Umbral? Siga os faróis ou peça ajuda com a tecla H.", "Dica"),
			new Frase("Em Nosso Lar, clique no atril de uma estação para viajar de aeróbus.", "Dica"),
			new Frase("Nas cidades grandes há hospital, livraria, Casa da Sopa e Centro Espírita. O comando /cidades mostra as mais próximas.", "Dica"));

	private Estilo() {
	}

	static int alfa(int cor, float a) {
		return cor & 0xFFFFFF | Mth.clamp((int) (a * (cor >>> 24)), 0, 255) << 24;
	}

	private static double sorte(int i, int k) {
		double s = Math.sin(i * 127.1 + k * 311.7) * 43758.5453;
		return s - Math.floor(s);
	}

	/** Pontos de luz que sobem devagar e se afastam do mouse, brilhando mais perto dele. */
	static void luzes(GuiGraphicsExtractor g, int w, int h, int mx, int my) {
		double t = Util.getMillis() / 1000.0;
		for (int i = 0; i < 46; i++) {
			double vel = 4 + 9 * sorte(i, 1), y = h + 8 - (t * vel + sorte(i, 2) * (h + 16)) % (h + 16);
			double x = sorte(i, 3) * w + Math.sin(t * (0.3 + sorte(i, 4) * 0.5) + i) * 9;
			double dx = x - mx, dy = y - my, d = Math.sqrt(dx * dx + dy * dy) + 0.01, perto = Math.max(0, 1 - d / 70);
			x += dx / d * perto * 14;
			y += dy / d * perto * 14;
			float brilho = (float) (0.25 + 0.3 * Math.sin(t * (1 + sorte(i, 5)) + i * 2) * 0.5 + 0.5 * perto);
			int px = (int) x, py = (int) y;
			g.fill(px - 1, py - 1, px + 2, py + 2, alfa(0x60FFE9B0, brilho));
			g.fill(px, py, px + 1, py + 1, alfa(0xFFFFF6D8, Math.min(1, brilho * 1.6F)));
		}
	}

	static void painel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fillGradient(x, y, x + w, y + h, 0xB4142036, 0xC80B1224);
		g.outline(x, y, w, h, 0x60F0D48A);
	}

	static void titulo(GuiGraphicsExtractor g, Font f, String s, float x, float y, float escala, int cor) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(escala, escala);
		g.text(f, s, 0, 0, cor);
		g.pose().popMatrix();
	}

	/** Frase com a fonte embaixo; devolve a altura usada. */
	static int frase(GuiGraphicsExtractor g, Font f, Frase q, int x, int y, int w, float a) {
		int k = y;
		for (var l : f.split(Component.literal(q.texto()), w)) {
			g.text(f, l, x, k, alfa(CLARO, a));
			k += 10;
		}
		for (var l : f.split(Component.literal(q.fonte()), w)) {
			g.text(f, l, x, k + 3, alfa(OURO, a));
			k += 10;
		}
		return k + 3 - y;
	}

	static int altura(Font f, Frase q, int w) {
		return (f.split(Component.literal(q.texto()), w).size() + f.split(Component.literal(q.fonte()), w).size()) * 10 + 3;
	}

	/** Botão que acende e desliza quando o mouse passa; {@code marcado} mantém a escolha acesa. */
	static class Botao extends Button {
		private float brilho;
		private long antes = Util.getMillis();
		boolean marcado;
		private final boolean centro;

		Botao(int x, int y, int w, int h, String texto, boolean centro, OnPress p) {
			super(x, y, w, h, Component.literal(texto), p, DEFAULT_NARRATION);
			this.centro = centro;
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor g, int mx, int my, float parcial) {
			long t = Util.getMillis();
			float alvo = active && isHoveredOrFocused() ? 1 : 0;
			brilho += (alvo - brilho) * Math.min(1, (t - antes) / 90F);
			antes = t;
			int x = getX(), y = getY(), w = getWidth(), h = getHeight();
			float b = Math.max(brilho, marcado ? 0.75F : 0);
			g.fillGradient(x, y, x + w, y + h, 0xC01A2A48, 0xD0101A30);
			g.fillGradient(x, y, x + w, y + h, alfa(0x90C79A45, b), alfa(0x605A7FB8, b));
			g.outline(x, y, w, h, active ? alfa(0xFFF0D48A, 0.3F + 0.7F * b) : 0x30FFFFFF);
			int barra = Math.round(h * b);
			g.fill(x, y + (h - barra) / 2, x + 2, y + (h + barra) / 2, OURO);
			Font f = Minecraft.getInstance().font;
			String s = getMessage().getString();
			int livre = w - (centro ? 6 : 16);
			if (f.width(s) > livre)
				s = f.plainSubstrByWidth(s, livre - 6) + "…";
			int tx = centro ? x + (w - f.width(s)) / 2 : x + 9 + Math.round(4 * brilho);
			g.text(f, s, tx, y + (h - 8) / 2, active ? b > 0.4F ? 0xFFFFFFFF : CLARO : 0xFF7C869C);
		}
	}

	static void imagem(GuiGraphicsExtractor g, net.minecraft.resources.Identifier id, int x, int y, int lado) {
		g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0F, 0F, lado, lado, lado, lado);
	}
}
