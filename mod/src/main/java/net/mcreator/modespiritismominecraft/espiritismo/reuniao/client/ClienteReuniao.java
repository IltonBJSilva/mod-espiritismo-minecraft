package net.mcreator.modespiritismominecraft.espiritismo.reuniao.client;

import net.minecraft.client.Minecraft;

import net.mcreator.modespiritismominecraft.espiritismo.reuniao.PacotesReuniao;

/** Recebe do servidor o que mostrar. */
public final class ClienteReuniao {
	private ClienteReuniao() {
	}

	public static void receber(PacotesReuniao.Quadro q) {
		Minecraft mc = Minecraft.getInstance();
		switch (q.tela()) {
			case "convite" -> mc.setScreen(new TelaConvite(q.dados()));
			case "passo" -> {
				if (mc.screen instanceof TelaReuniao t)
					t.por(q.dados());
				else
					mc.setScreen(new TelaReuniao(q.dados()));
			}
			case "fechar" -> {
				if (mc.screen instanceof TelaReuniao)
					mc.setScreen(null);
			}
			default -> {
			}
		}
	}
}
