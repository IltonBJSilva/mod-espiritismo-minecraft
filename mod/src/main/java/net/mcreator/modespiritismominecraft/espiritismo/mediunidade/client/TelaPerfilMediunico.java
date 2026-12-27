package net.mcreator.modespiritismominecraft.espiritismo.mediunidade.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.RegistroMediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.PerfilMediunico;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

import java.util.List;
import java.util.ArrayList;

/**
 * Tela do perfil de nascimento: à esquerda, os perfis; à direita, em linguagem simples, o que cada um percebe e o que não
 * percebe. Duas formas de começar: deixar a vida decidir (sorteio fixo, sem repetir) ou escolher.
 * <p>
 * A escolha vale uma vez (o servidor valida). Fechar não decide nada: dá para voltar com
 * {@code /espiritismo_mediunidade perfil}. Depois da escolha, a mesma tela serve de ajuda.
 */
public class TelaPerfilMediunico extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A, VERMELHO = 0xFFE8A08B;
	private static boolean pendente = false;

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private final List<Area> areas = new ArrayList<>();
	private int px, py, pw, ph, mx, my, escolhido;

	public TelaPerfilMediunico() {
		super(Component.literal("Como começa a sua jornada?"));
	}

	/** Pedido do servidor: abre já, ou assim que nenhuma outra tela estiver aberta. */
	public static void pedirAbertura() {
		pendente = true;
		tentarAbrirPendente();
	}

	static void tentarAbrirPendente() {
		Minecraft mc = Minecraft.getInstance();
		if (pendente && mc.screen == null && mc.player != null) {
			pendente = false;
			mc.setScreen(new TelaPerfilMediunico());
		}
	}

	/** Para as gravações: mostra um perfil. */
	public static void demonstrar(int perfil) {
		if (Minecraft.getInstance().screen instanceof TelaPerfilMediunico t)
			t.escolhido = perfil;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 430);
		ph = Math.min(height - 12, 236);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		PerfilMediunico meu = Mediunidade.perfil(minecraft.player);
		if (meu != null)
			escolhido = meu.ordinal();
	}

	private void escolher(int opcao) {
		ClientPacketDistributor.sendToServer(new RegistroMediunidade.EscolherPerfil(opcao));
		this.onClose();
	}

	// ================================================================ Desenho

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float parcial) {
		super.extractRenderState(g, mx, my, parcial);
		this.mx = mx;
		this.my = my;
		areas.clear();
		PerfilMediunico meu = Mediunidade.perfil(minecraft.player);
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF3D5C8C, 0xFF263B60);
		g.outline(px, py, pw, ph, 0xFF6A86A8);
		g.text(font, meu == null ? getTitle().getString() : "O que você percebe do mundo espiritual", px + 9, py + 7, 0xFFFFFFFF, true);

		PerfilMediunico[] v = PerfilMediunico.values();
		int lw = Math.min(164, pw * 40 / 100), y = py + 30, passo = Math.min(24, (ph - 74) / v.length);
		for (int i = 0; i < v.length; i++) {
			int k = i;
			botao(g, px + 8, y, lw, passo - 3, v[i].nome, i == escolhido ? 0xFF44659A : 0xFF202C4A, v[i] == meu ? VERDE : CLARO, () -> escolhido = k);
			y += passo;
		}

		int x = px + lw + 16, w = pw - lw - 24, topo = py + 30, base = py + ph - 40;
		g.fill(x, topo, x + w, base - 4, 0x50000000);
		PerfilMediunico p = v[Math.min(escolhido, v.length - 1)];
		y = topo + 6;
		g.text(font, p.nome, x + 7, y, OURO, true);
		y = texto(g, p.descricao, x + 7, y + 13, w - 14, SUAVE) + 5;
		y = bloco(g, "Percebe", p.percebe, x + 7, y, w - 14, VERDE);
		y = bloco(g, "Não percebe", p.naoPercebe, x + 7, y, w - 14, VERMELHO);
		texto(g, "Para estudar: " + p.referencia, x + 7, y, w - 14, 0xFF8FA6C8);

		if (meu == null) {
			int bw = (pw - 28) / 3, by = py + ph - 38;
			botao(g, px + 8, by, bw, 17, "Deixar a vida decidir", 0xFF2F6B4A, CLARO, () -> escolher(-1));
			botao(g, px + 14 + bw, by, bw, 17, "Escolher este", 0xFF44659A, CLARO, () -> escolher(escolhido));
			botao(g, px + 20 + bw * 2, by, bw, 17, "Decidir depois", 0xFF202C4A, CLARO, this::onClose);
			g.centeredText(font, corta("A escolha vale uma vez. Mediunidade não é prêmio: sem ela você faz tudo no jogo.", pw - 14), px + pw / 2, py + ph - 14, SUAVE);
		} else {
			botao(g, px + pw / 2 - 45, py + ph - 38, 90, 17, "Fechar", 0xFF202C4A, CLARO, this::onClose);
			g.centeredText(font, corta("Faculdade não mede a moral de ninguém. Ela se educa com estudo, humildade e serviço.", pw - 14), px + pw / 2, py + ph - 14, SUAVE);
		}
	}

	private int bloco(GuiGraphicsExtractor g, String titulo, String s, int x, int y, int w, int cor) {
		g.text(font, titulo, x, y, cor);
		return texto(g, s, x, y + 10, w, CLARO) + 5;
	}

	private int texto(GuiGraphicsExtractor g, String s, int x, int y, int w, int cor) {
		for (FormattedCharSequence l : font.split(Component.literal(s), w)) {
			g.text(font, l, x, y, cor, false);
			y += 10;
		}
		return y;
	}

	private String corta(String s, int w) {
		return font.width(s) <= w ? s : font.plainSubstrByWidth(s, w - font.width("…")) + "…";
	}

	private void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String s, int fundo, int cor, Runnable fazer) {
		boolean em = mx >= x && mx < x + w && my >= y && my < y + h;
		g.fill(x, y, x + w, y + h, fundo);
		g.outline(x, y, w, h, em ? OURO : 0x40FFFFFF);
		g.centeredText(font, corta(s, w - 6), x + w / 2, y + (h - 8) / 2, cor);
		areas.add(new Area(x, y, w, h, fazer));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (Area a : List.copyOf(areas))
			if (e.x() >= a.x && e.x() < a.x + a.w && e.y() >= a.y && e.y() < a.y + a.h) {
				a.fazer.run();
				return true;
			}
		return super.mouseClicked(e, duplo);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
