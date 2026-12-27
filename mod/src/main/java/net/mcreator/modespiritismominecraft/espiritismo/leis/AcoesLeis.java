package net.mcreator.modespiritismominecraft.espiritismo.leis;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.AcoesGente;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;

/** Ações da Ferramenta do Desenvolvedor para as leis morais. */
public final class AcoesLeis {
	private AcoesLeis() {
	}

	private static void aviso(ServerPlayer p, String s) {
		p.sendOverlayMessage(Component.literal(s));
	}

	public static void todas(AcoesGente.Registro r) {
		for (Situacao s : Situacoes.TODAS)
			r.a("leis:" + s.id, Acoes.EVENTOS, s.lei.nome + ": " + s.titulo, s.dica + " Clique na pessoa para conversar.", p -> {
				if (!Leis.comecar(p, s, true))
					aviso(p, "Falta espaço plano e livre por perto. Vá para um lugar mais aberto.");
			});
		r.a("leis:depois", Acoes.EVENTOS, "Leis: ver o depois da última escolha", "A pessoa da última situação volta agora, sem esperar os dias.", p -> {
			var v = CadernoLeis.de(p).vividas;
			for (int i = v.size() - 1; i >= 0; i--)
				if (v.get(i).estado() == CadernoLeis.ESPERA) {
					if (!Leis.voltar(p, i, true))
						aviso(p, "Falta espaço plano e livre por perto. Vá para um lugar mais aberto.");
					return;
				}
			aviso(p, "Primeiro viva uma das situações das leis.");
		});
		r.a("leis:tela", Acoes.TELAS, "As dez leis morais", "O mesmo da tecla I ou de /leis.", Leis::abrir);
		net.mcreator.modespiritismominecraft.espiritismo.vidas.AcoesVidas.todas(r);
	}
}
