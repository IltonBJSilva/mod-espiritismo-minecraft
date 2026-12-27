package net.mcreator.modespiritismominecraft.espiritismo.reuniao.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.nbt.CompoundTag;

import net.mcreator.modespiritismominecraft.espiritismo.reuniao.Funcao;

/** Convite: as quatro funções à esquerda; à direita, o que a escolhida faz, o preparo que pede e o botão para se sentar. */
public class TelaConvite extends TelaCalma {
	private final CompoundTag t;
	private int escolhida;
	private boolean pediu;

	public TelaConvite(CompoundTag t) {
		super("Reunião mediúnica");
		this.t = t;
		for (int i = Funcao.values().length - 1; i > 0; i--) // já aponta a função mais preparada
			if (pode(i)) {
				escolhida = i;
				break;
			}
	}

	/** Para as gravações: mostra uma função. */
	public static void demonstrar(int funcao) {
		if (Minecraft.getInstance().screen instanceof TelaConvite c)
			c.escolhida = funcao;
	}

	private CompoundTag funcao(int i) {
		return t.getListOrEmpty("funcoes").getCompoundOrEmpty(i);
	}

	private boolean pode(int i) {
		var l = funcao(i).getListOrEmpty("requisitos");
		for (int k = 0; k < l.size(); k++)
			if (!l.getCompoundOrEmpty(k).getBooleanOr("feito", false))
				return false;
		return !funcao(i).getBooleanOr("ocupada", false);
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		int w = Math.min(width - 12, 430), h = Math.min(height - 12, 226), x = (width - w) / 2, y = (height - h) / 2;
		painel(g, x, y, w, h, OURO);
		g.fillGradient(x, y, x + w, y + 22, 0xFF4A3F66, 0xFF2C2748);
		g.fill(x, y + 22, x + w, y + 23, OURO);
		g.text(font, "Reunião mediúnica", x + 9, y + 7, 0xFFFFFFFF, true);
		int total = t.getIntOr("total", 0);
		String s = total == 0 ? "Sua primeira vez" : total == 1 ? "1 reunião" : total + " reuniões";
		g.text(font, s, x + w - 9 - font.width(s), y + 7, OURO, true);
		String impede = t.getStringOr("impede", "");
		paragrafo(g, impede.isEmpty() ? t.getStringOr("quando", "") : impede, x + 9, y + 29, w - 18, impede.isEmpty() ? SUAVE : LARANJA);

		int ly = y + 51, lw = Math.min(136, w / 3);
		for (int i = 0; i < Funcao.values().length; i++) {
			Funcao f = Funcao.values()[i];
			int k = i, fy = ly + i * 31;
			boolean em = dentro(x + 8, fy, lw, 28), sim = pode(i);
			g.fillGradient(x + 8, fy, x + 8 + lw, fy + 28, i == escolhida ? cor(f.cor, 0.5F) : em ? 0xFF2C3A5E : 0xFF202A46, i == escolhida ? cor(f.cor, 0.3F) : 0xFF161E36);
			g.fill(x + 8, fy, x + 11, fy + 28, 0xFF000000 | f.cor);
			g.text(font, f.nome, x + 17, fy + 5, CLARO, true);
			g.text(font, funcao(i).getBooleanOr("ocupada", false) ? "ocupada agora" : sim ? "pronta para você" : !funcao(i).getBooleanOr("faculdade", true) ? "pede a faculdade" : "pede preparo", x + 17, fy + 16, sim ? VERDE : SUAVE, false);
			area(x + 8, fy, lw, 28, () -> escolhida = k);
		}

		Funcao f = Funcao.values()[escolhida];
		int dx = x + lw + 16, dw = w - lw - 24, dy = ly, dh = 121;
		g.fillGradient(dx, dy, dx + dw, dy + dh, 0xFF2A3A5E, 0xFF141D34);
		g.outline(dx, dy, dw, dh, 0x60FFFFFF);
		int ty = paragrafo(g, f.resumo, dx + 8, dy + 7, dw - 16, CLARO) + 4;
		var rs = funcao(escolhida).getListOrEmpty("requisitos");
		if (rs.isEmpty())
			ty = paragrafo(g, "Não pede preparo: basta vir com respeito e boa vontade.", dx + 8, ty, dw - 16, VERDE);
		for (int i = 0; i < rs.size(); i++) {
			CompoundTag r = rs.getCompoundOrEmpty(i);
			boolean feito = r.getBooleanOr("feito", false);
			String m = r.getStringOr("modulo", ""), q = r.getStringOr("texto", "");
			boolean livro = !feito && !m.isEmpty(), em = livro && dentro(dx + 6, ty - 1, dw - 12, 10);
			g.text(font, feito ? "✔" : "•", dx + 8, ty, feito ? VERDE : LARANJA, false);
			String abre = livro ? " › abrir" : "";
			String cabe = font.plainSubstrByWidth(q, dw - 28 - font.width(abre));
			g.text(font, cabe + abre, dx + 20, ty, feito ? SUAVE : em ? 0xFFFFFFFF : livro ? OURO : CLARO, false);
			if (livro)
				area(dx + 6, ty - 1, dw - 12, 10, () -> pedir("estudar", 0, 0, m));
			ty += 11;
			if (f == Funcao.MEDIUM && !feito && q.contains("faculdade"))
				ty = paragrafo(g, "Ela não se ensina: o estudo só a educa. As outras funções ajudam do mesmo jeito.", dx + 20, ty, dw - 28, SUAVE);
		}
		boolean sim = pode(escolhida) && impede.isEmpty() && !pediu;
		botao(g, dx, y + h - 49, dw, 17, !impede.isEmpty() ? "Hoje, não" : pode(escolhida) ? "Sentar-se à mesa" : !funcao(escolhida).getBooleanOr("faculdade", true) ? "Escolha outra função" : "Falta um pouco de preparo", 0x2F6B45, sim, () -> {
			pediu = true;
			pedir("sentar", 0, escolhida, "");
		});
		int seguiram = t.getIntOr("seguiram", 0), voltam = t.getIntOr("voltam", 0);
		String p = seguiram + voltam == 0 ? "Nenhuma função vale mais que a outra. Tudo aqui é gratuito." : "Já acolhidos com você: " + seguiram + (voltam > 0 ? "   Ainda vão voltar: " + voltam : "") + "   Tudo gratuito.";
		g.text(font, p, x + (w - font.width(p)) / 2, y + h - 21, SUAVE, false);
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (minecraft.options.keyInventory.matches(e)) {
			onClose();
			return true;
		}
		return super.keyPressed(e);
	}
}
