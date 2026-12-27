package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.AcoesGente;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

import java.util.Locale;
import java.util.function.Predicate;

/** Ações da Ferramenta do Desenvolvedor: a reunião em cada função, em cada fase, com cada comunicante e cada mensagem. */
public final class AcoesReuniao {
	private AcoesReuniao() {
	}

	/** @param aoCentro leva a um Centro com sala de reunião; false se não deu */
	public static void todas(AcoesGente.Registro r, Predicate<ServerPlayer> aoCentro) {
		for (Funcao f : Funcao.values())
			r.a("reuniao:" + f.name().toLowerCase(Locale.ROOT), Acoes.EVENTOS, "Reunião mediúnica: " + f.nome, (f == Funcao.MEDIUM ? "Dá a faculdade da psicofonia e começa. " : "Começa já, do início. ") + f.resumo, p -> comecar(p, aoCentro, f, Reuniao.Opcoes.COMUM));
		for (Fase x : Fase.values())
			if (x != Fase.ABERTURA)
				r.a("reuniao:fase_" + x.name().toLowerCase(Locale.ROOT), Acoes.EVENTOS, "Reunião, a partir de: " + x.nome, "Na função de esclarecimento.",
						p -> comecar(p, aoCentro, Funcao.ESCLARECIMENTO, new Reuniao.Opcoes(x, null, null, false)));
		r.a("reuniao:sem_medium", Acoes.EVENTOS, "Reunião sem médium", "Ninguém da mediunidade pôde vir: segue com estudo.", p -> comecar(p, aoCentro, Funcao.SUSTENTACAO, new Reuniao.Opcoes(Fase.COMUNICACOES, null, null, true)));
		r.a("reuniao:psicofonia", Acoes.EVENTOS, "Psicofonia: direto na aproximação", "Dá a faculdade e vai à hora de consentir ou recusar.", p -> comecar(p, aoCentro, Funcao.MEDIUM, new Reuniao.Opcoes(Fase.COMUNICACOES, null, null, false)));
		for (Comunicante c : Comunicante.TODOS.values())
			r.a("reuniao:caso_" + c.id(), Acoes.EVENTOS, "Comunicante: " + c.quem(), c.historia(), p -> comecar(p, aoCentro, Funcao.ESCLARECIMENTO, new Reuniao.Opcoes(Fase.COMUNICACOES, c.id(), null, false)));
		for (Mensagem m : Mensagem.TODAS.values())
			r.a("reuniao:mensagem_" + m.id(), Acoes.EVENTOS, "Exame: assina “" + m.assina() + "”", "Mensagem " + m.tipo().name().toLowerCase(Locale.ROOT) + ".",
					p -> comecar(p, aoCentro, Funcao.SUSTENTACAO, new Reuniao.Opcoes(Fase.EXAME, null, m.id(), false)));
		r.a("reuniao:convite", Acoes.TELAS, "Convite da reunião mediúnica", "O mesmo de conversar com o Dirigente ou clicar na mesa. Leva a um Centro, se preciso.", p -> {
			if (Reunioes.temMesa(p) || aoCentro.test(p))
				Reunioes.abrir(p);
		});
		r.a("reuniao:pronto", Acoes.JOGADOR, "Reunião: preparo completo", "Libera as quatro funções, com a faculdade da psicofonia, e permite outra reunião hoje.", p -> {
			Preparo.definir(p, true);
			Mediunidade.conceder(p, Faculdade.PSICOFONIA);
			p.sendOverlayMessage(Component.literal("As quatro funções da reunião estão liberadas."));
		});
		r.a("reuniao:zerar", Acoes.JOGADOR, "Reunião: como na primeira vez", "Esquece as reuniões. Os estudos e as faculdades ficam.", p -> {
			Preparo.definir(p, false);
			p.sendOverlayMessage(Component.literal("Histórico de reuniões apagado."));
		});
		r.a("reuniao:hora", Acoes.EVENTOS, "Adiantar até a hora da reunião", "Vai para as 19h da próxima terça ou quinta. O grupo aparece na mesa.", p -> {
			long t = p.level().getOverworldClockTime(), n = t;
			while (!Preparo.naHora(n) || n == t)
				n += Preparo.INICIO - Math.floorMod(n, 24000L) + (Math.floorMod(n, 24000L) >= Preparo.INICIO ? 24000 : 0);
			var s = p.level().getServer();
			s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), "time add " + (n - t));
		});
	}

	private static void comecar(ServerPlayer p, Predicate<ServerPlayer> aoCentro, Funcao f, Reuniao.Opcoes o) {
		if (!Reunioes.temMesa(p) && !aoCentro.test(p))
			return;
		if (f == Funcao.MEDIUM)
			Mediunidade.conceder(p, Faculdade.PSICOFONIA);
		if (!Reunioes.comecarJa(p, f, o))
			p.sendOverlayMessage(Component.literal("Não há mesa com cadeiras por perto. Use a aba Ir para: Centro Espírita da cidade grande."));
	}
}
