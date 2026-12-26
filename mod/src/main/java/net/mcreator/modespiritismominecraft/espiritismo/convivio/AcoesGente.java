package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;

import java.util.function.Consumer;

/** Ações da Ferramenta do Desenvolvedor para a vida dos moradores. */
public final class AcoesGente {
	/** A mesma forma do registro de {@link Acoes}. */
	public interface Registro {
		void a(String id, String aba, String nome, String dica, Consumer<ServerPlayer> fazer);
	}

	private AcoesGente() {
	}

	private static void aviso(ServerPlayer p, String s) {
		p.sendOverlayMessage(Component.literal(s));
	}

	public static void todas(Registro r) {
		r.a("gente:familia", Acoes.NPCS, "Família em frente de casa", "Na cidade: a família com casa mais perto (até 60 blocos) sai para a calçada, e você vai até ela.", p -> {
			if (!EmCasa.reunir(p, 60) || EmCasa.onde(p) == null)
				aviso(p, "Não há casa de cidade com calçada livre por perto.");
			else
				Acoes.verDePerto(p, EmCasa.onde(p), 4);
		});
		r.a("gente:amizade", Acoes.NPCS, "Confiança 80 com quem você conheceu", "Vale para todas as pessoas do Diário (tecla Z). Libera segredos e namoro.", p -> {
			for (long id : Caderno.de(p).fichas.keySet())
				p.getData(RegistroConvivio.VINCULOS).de(id).confianca = 80;
			aviso(p, Caderno.de(p).fichas.size() + " pessoa(s) confiam em você.");
		});
		r.a("gente:casar", Acoes.NPCS, "Casar com a última pessoa da conversa", "Precisa ser adulta. Durma numa cama para definir a casa; a pessoa passa a viver lá.", p -> {
			Pessoa q = Caderno.de(p).fichas.values().stream().map(Caderno.Ficha::pessoa).filter(x -> !x.crianca()).reduce((a, b) -> b).orElse(null);
			if (q == null)
				aviso(p, "Converse antes com alguém.");
			else
				Romance.casar(p, q);
		});
		r.a("gente:adotar", Acoes.NPCS, "Chegada de um filho hoje", "Só para quem já casou. A criança aparece junto da cama.", p -> {
			Caderno c = Caderno.de(p);
			if (!c.casado()) {
				aviso(p, "Primeiro, o casamento.");
				return;
			}
			c.chega = Cidades.dia(p.level()) == 0 ? -1 : Cidades.dia(p.level()); // zero é "ninguém a caminho"
			Caderno.guardar(p);
		});
		r.a("gente:vida", Acoes.NPCS, "Acontecimento na cidade", "Namoro, casamento, bebê, mudança ou despedida entre moradores; vira assunto nas ruas.", p -> {
			String s = Vida.acontecer(p.level(), p.position(), p.getRandom(), null);
			aviso(p, s == null ? "Hoje nada mudou. Tente de novo." : s);
		});
		r.a("gente:ambiente", Acoes.NPCS, "Clarear o ambiente da casa ao lado", "Perto de uma casa. A cor só aparece para médium vidente ou em Espírito.", p -> {
			Familia.Lar l = Ambientes.casaEm(p.level(), p.position());
			if (l == null)
				aviso(p, "Chegue mais perto de uma casa da cidade.");
			else {
				Ambientes.mudar(p.level(), l, 40);
				Ambientes.enviar(p);
			}
		});
		r.a("gente:diario", Acoes.TELAS, "Diário de pessoas", "O mesmo da tecla Z.", Diarios::abrir);
	}
}
