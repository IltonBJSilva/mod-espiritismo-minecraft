package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ModeloCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.PacotesCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Radio;

/** Painel do veículo: estado, luzes, rádio, buzina e porta-malas. O carro continua andando enquanto ele está aberto. */
public final class TelaVeiculo extends TelaRua {
	private final CarroEntity c;

	public TelaVeiculo(CarroEntity c) {
		super(c.getDisplayName().getString(), 0x7FC0E8, 260, 150);
		this.c = c;
	}

	@Override
	public void tick() {
		if (c.isRemoved() || minecraft.player.getVehicle() != c)
			onClose();
	}

	@Override
	protected String canto() {
		return Math.round(Math.abs(c.velocidade()) * 72) + " km/h";
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g) {
		int x = px + 8, w = pw - 16, t = (w - 12) / 3, y = py + 32;
		if (PainelCarro.temTanque(c))
			barra(g, x, y, t, c.modelo() == ModeloCarro.PATINETE ? "Bateria" : "Tanque", c.tanque() + "%", c.tanque() / 100F, c.tanque() < 25 ? 0xE8826B : 0xF0C860);
		barra(g, x + t + 6, y, t, "Limpeza", 100 - c.sujeira() + "%", 1 - c.sujeira() / 100F, 0x7FC0E8);
		barra(g, x + 2 * t + 12, y, t, "Lataria", 100 - c.amassado() + "%", 1 - c.amassado() / 100F, 0x8FD98A);
		y += 24;
		boolean motor = !c.modelo().leve(), e = c.luz(CarroEntity.SETA_E), d = c.luz(CarroEntity.SETA_D);
		int q = (w - 18) / 4;
		botao(g, x, y, q, 18, "◀ Seta", e && !d ? 0x3F8F4A : 0x26365C, motor, () -> PainelCarro.mandar(c, PacotesCarro.SETA, CarroEntity.SETA_E));
		botao(g, x + q + 6, y, q, 18, "☀ Farol", c.luz(CarroEntity.FAROL) ? 0xA8842C : 0x26365C, true, () -> PainelCarro.mandar(c, PacotesCarro.FAROL, 0));
		botao(g, x + 2 * (q + 6), y, q, 18, "⚠ Alerta", e && d ? 0xB0562C : 0x26365C, motor, () -> PainelCarro.mandar(c, PacotesCarro.SETA, CarroEntity.SETA_E | CarroEntity.SETA_D));
		botao(g, x + 3 * (q + 6), y, q, 18, "Seta ▶", d && !e ? 0x3F8F4A : 0x26365C, motor, () -> PainelCarro.mandar(c, PacotesCarro.SETA, CarroEntity.SETA_D));
		y += 24;
		botao(g, x, y, 20, 18, "◀", 0x26365C, true, () -> PainelCarro.mandar(c, PacotesCarro.RADIO, -1));
		caixa(g, x + 22, y, w - 44, 18);
		meio(g, "♪ " + Radio.ESTACOES[c.radio()].nome(), px + pw / 2, y + 6, c.radio() > 0 ? OURO : SUAVE);
		botao(g, x + w - 20, y, 20, 18, "▶", 0x26365C, true, () -> PainelCarro.mandar(c, PacotesCarro.RADIO, 1));
		y += 24;
		int m = (w - 6) / 2;
		botao(g, x, y, m, 18, "Buzina", 0x7A3A2C, true, () -> PainelCarro.mandar(c, PacotesCarro.BUZINA, 0));
		botao(g, x + m + 6, y, m, 18, "Porta-malas", 0x7A5A24, c.modelo().temPortaMalas() && !c.luz(CarroEntity.TESTE), () -> PainelCarro.mandar(c, PacotesCarro.MALA, 0));
	}
}
