package net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Pacotes;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia;

/** O marco da volitação: explica o treino em poucas palavras e começa o percurso. */
public class TelaVolitacao extends TelaAparelho {
	TelaVolitacao(Pacotes.Mostrar m) {
		super(m, 0x9FE6FF);
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		int th = 104;
		imagem(g, "cena_bosque", x, y, w, th, 0xFFFFFFFF);
		g.fillGradient(x, y, x + w, y + th, 0x20081020, 0xA0081020);
		for (int i = 0; i < 6; i++) { // anéis em perspectiva
			float f = (i + seg() * .35F % 1) / 6;
			int r = (int) (8 + f * f * 70), cx = x + w / 2 + (int) (Mth.sin(i * 1.1F) * (1 - f) * 90), cy = y + th / 2 - (int) ((1 - f) * 14);
			if (cy - r > y && cy + r < y + th + 20)
				imagem(g, "anel", cx - r, Math.max(y, cy - r), r * 2, r * 2, alfa(f > .75F ? 0xFFE08A : 0xCFF6FF, Mth.sin(f * Mth.PI)));
		}
		g.outline(x, y, w, th, OURO);
		long horas = d.getLongOr("horas", 0), melhor = d.getLongOr("melhor", 0);
		boolean pode = horas >= Horas.PARA_VOLITAR, voando = d.getBooleanOr("voando", false);
		int yy = centros(g, "Atravesse os anéis de luz sobre o lago. Olhe para onde quer ir, siga em frente, suba com o pulo e desça agachando.", x + w / 2, y + th + 8, w - 30, CLARO);
		centro(g, melhor > 0 ? "Sua volta mais leve: " + melhor / 20 + " segundos" : "Aqui se treina longe das ruas, por respeito a quem ainda caminha.", x + w / 2, yy + 3, SUAVE);
		botao(g, x + w / 2 - 85, yy + 18, 170, 20, voando ? "Você já está no percurso" : pode ? "Começar o treino" : "Pede " + Horas.PARA_VOLITAR + " horas de serviço (você tem " + horas + ")", pode && !voando, () -> pedir(Tecnologia.VOLITAR, "", 0));
	}
}
