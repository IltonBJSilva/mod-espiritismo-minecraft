package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.AcoesGente;

/** Botões da Ferramenta do Desenvolvedor para testar quem vê, ouve ou sente Espíritos. */
public final class AcoesPercepcao {
	private AcoesPercepcao() {
	}

	public static void todas(AcoesGente.Registro r) {
		r.a("perc:ver_todos", Acoes.JOGADOR, "Ver todos os Espíritos (teste)", "Liga ou desliga. Começa desligado: sem isto, até no criativo você só percebe o que a sua faculdade permite.", p -> {
			p.setData(RegistroMediunidade.VER_TODOS, !Mediunidade.verTodos(p));
			pronto(p, Mediunidade.verTodos(p) ? "Ver todos os Espíritos: LIGADO (só para teste)" : "Ver todos os Espíritos: DESLIGADO");
		});
		r.a("perc:nenhuma", Acoes.JOGADOR, "Percepção: nenhuma", "Tira todas as faculdades: não vê, não ouve e não sente Espíritos.", p -> trocar(p, 0));
		for (Faculdade f : Faculdade.values())
			r.a("perc:" + f.name().toLowerCase(java.util.Locale.ROOT), Acoes.JOGADOR, "Percepção: só " + f.nome.toLowerCase(java.util.Locale.ROOT), f.percebe + " " + f.naoPercebe, p -> trocar(p, f.bit()));
		r.a("perc:todas", Acoes.JOGADOR, "Percepção: todas", "Vê, ouve, sente, escreve e empresta a voz.", p -> trocar(p, (1 << Faculdade.values().length) - 1));
		r.a("perc:pensar", Acoes.JOGADOR, "Ter um pensamento agora", "O pensamento comum de quem está encarnado, na barra acima dos itens.", Pensamentos::pensar);
		for (Pensamentos.Rumo q : new Pensamentos.Rumo[]{Pensamentos.Rumo.BOM, Pensamentos.Rumo.MAU, Pensamentos.Rumo.BOBO})
			r.a("perc:influencia_" + q.name().toLowerCase(java.util.Locale.ROOT), Acoes.JOGADOR, "Influência de teste: " + (q == Pensamentos.Rumo.BOM ? "boa" : q == Pensamentos.Rumo.MAU ? "ruim" : "boba"),
					"Inclina o próximo pensamento. Nada aparece agora, e é assim que tem de ser.", p -> Pensamentos.influenciar(p, q));
		r.a("perc:tela", Acoes.TELAS, "O que cada pessoa percebe", "A tela do perfil de nascimento.", p -> net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, new RegistroMediunidade.AbrirPerfil()));
	}

	private static void trocar(ServerPlayer p, int mascara) {
		p.setData(RegistroMediunidade.FACULDADES, mascara);
		pronto(p, Mediunidade.resumo(p));
	}

	private static void pronto(ServerPlayer p, String texto) {
		EventosMediunidade.reverEspiritos(p);
		p.sendOverlayMessage(Component.literal(texto).withStyle(ChatFormatting.AQUA));
	}
}
