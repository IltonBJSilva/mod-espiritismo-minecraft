package net.mcreator.modespiritismominecraft.espiritismo.lazer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.lazer.Calendario;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.RegistroLazer;

/** O mural do parque: o que tem hoje, o calendário de festas, o álbum e o som da cidade. */
public class TelaPrograma extends TelaBase {
	private final CompoundTag d;
	private int aba;

	TelaPrograma(CompoundTag d) {
		super("Mural do parque", 380, 232);
		this.d = d;
	}

	/** Para as gravações. */
	public void aba(int a) {
		aba = a;
	}

	private static String horas(int t) {
		int m = Math.floorMod(t + 6000, 24000);
		return m / 1000 + "h" + (m % 1000 >= 500 ? "30" : "");
	}

	@Override
	void desenhar(GuiGraphicsExtractor g) {
		moldura(g, "Mural do parque", 0xB8864A);
		String data = d.getStringOr("data", "");
		g.text(font, data, px + pw - 9 - font.width(data), py + 7, OURO, true);
		String[] abas = {"Hoje", "Festas do ano"};
		int x = px + 8;
		for (int i = 0; i < abas.length; i++) {
			int k = i, w = font.width(abas[i]) + 14;
			botao(g, x, py + 30, w, 15, abas[i], aba == i ? 0x7A5A30 : 0x202C4A, true, () -> aba = k);
			x += w + 4;
		}
		botao(g, x, py + 30, 60, 15, "Meu álbum", 0x2C4C7A, true, () -> minecraft.setScreen(new TelaAlbum()));
		String som = "Som da cidade: " + (SomDaCidade.ligado() ? "ligado" : "desligado");
		int w = font.width(som) + 12;
		botao(g, px + pw - 8 - w, py + 30, w, 15, som, SomDaCidade.ligado() ? 0x2F6B45 : 0x4A3A3A, true, () -> SomDaCidade.ligar(!SomDaCidade.ligado()));
		if (aba == 0)
			hoje(g);
		else
			festas(g);
	}

	private void hoje(GuiGraphicsExtractor g) {
		int y = py + 54, n = d.getIntOr("n", 0);
		for (int i = 0; i < n; i++) {
			int e = d.getIntOr("estado" + i, 0);
			g.fillGradient(px + 8, y, px + pw - 8, y + 24, e == 1 ? 0xFF2C4A3C : 0xFF25324F, e == 1 ? 0xFF1C3329 : 0xFF18223A);
			g.outline(px + 8, y, pw - 16, 24, e == 1 ? 0x908FD98A : 0x30FFFFFF);
			g.text(font, d.getStringOr("nome" + i, ""), px + 16, y + 8, e == 2 ? SUAVE : CLARO, true);
			String t = horas(d.getIntOr("de" + i, 0)) + " às " + horas(d.getIntOr("ate" + i, 0)), q = e == 0 ? "mais tarde" : e == 1 ? "agora" : "já foi";
			g.text(font, t, px + pw - 90 - font.width(t), y + 8, SUAVE, false);
			g.text(font, q, px + pw - 16 - font.width(q), y + 8, e == 1 ? VERDE : SUAVE, true);
			y += 27;
		}
		boolean tem = d.getBooleanOr("parque", false);
		botao(g, px + 8, py + ph - 24, pw - 16, 16, tem ? "Mostrar o caminho do parque mais próximo" : "Nenhuma cidade grande por perto", 0x2C4C7A, tem, () -> {
			pedir("parque", 0, "");
			onClose();
		});
	}

	private void festas(GuiGraphicsExtractor g) {
		int dia = d.getIntOr("dia", 0), y = py + 50, alto = (ph - 56) / 9;
		for (Calendario.Festa f : Calendario.Festa.values()) {
			if (f.dia < 0)
				continue;
			int falta = Calendario.faltam(f, dia);
			boolean em = dentro(px + 8, y, pw - 16, alto - 2);
			g.fill(px + 8, y, px + pw - 8, y + alto - 2, em ? 0xFF35486F : 0xFF1E2A46);
			g.fill(px + 8, y, px + 11, y + alto - 2, 0xFF000000 | f.cor);
			item(g, new ItemStack(RegistroLazer.COMIDAS.get(f.comida).get()), px + 22, y + (alto - 2) / 2, 0.8F);
			g.text(font, f.nome, px + 34, y + alto / 2 - 5, CLARO, true);
			String q = falta == 0 ? "é hoje!" : falta == 1 ? "amanhã" : "em " + falta + " dias";
			g.text(font, q, px + pw - 14 - font.width(q), y + alto / 2 - 5, falta == 0 ? VERDE : SUAVE, false);
			area(px + 8, y, pw - 16, alto - 2, () -> minecraft.setScreen(new TelaFesta(f, "", false, this)));
			y += alto;
		}
	}
}
