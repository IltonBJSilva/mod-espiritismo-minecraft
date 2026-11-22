package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;

import java.util.List;
import java.util.ArrayList;

/**
 * Atendimento na Colônia de Recuperação (GAMEPLAY §4.3; inspirado em Memórias de um Suicida, 1ª parte, cap. III):
 * recepção sem julgamento ("como você se sente agora?", nunca causa ou meio), banho, caldo morno, lareira, leito
 * com sono reparador e conversas de convalescença. Recuperação GRADUAL. Alta depois de
 * {@link #DIAS_ALTA} "dias de convalescença" (cada dia = um sono + uma conversa), com três caminhos sempre
 * abertos — ficar como aprendiz e voltar acompanhado a um posto não exigem moralidade; Nosso Lar segue o critério
 * já existente da saída assistida.
 */
public final class Hospital {
	public static final int DIAS_ALTA = 3;
	public static final int RECEPCAO = 1, BANHO = 2, CALDO = 4, LAREIRA = 8, SONO = 16, CONVERSA = 32;
	static final String K_TRATAMENTO = "hosp_trat", K_ETAPAS = "hosp_etapas", K_DIAS = "hosp_dias", K_MEDICO = "hosp_medico";

	public enum Alta {
		APRENDIZ, POSTO, NOSSO_LAR
	}

	private Hospital() {
	}

	public static boolean emTratamento(ServerPlayer p) {
		return RegistroUmbral2.dado(p, K_TRATAMENTO) == 1;
	}

	public static int dias(ServerPlayer p) {
		return (int) RegistroUmbral2.dado(p, K_DIAS);
	}

	public static boolean fez(ServerPlayer p, int etapa) {
		return (RegistroUmbral2.dado(p, K_ETAPAS) & etapa) != 0;
	}

	private static void marcar(ServerPlayer p, int etapa) {
		RegistroUmbral2.dado(p, K_ETAPAS, RegistroUmbral2.dado(p, K_ETAPAS) | etapa);
	}

	/** Opções de alta: aprendiz e posto SEMPRE; Nosso Lar pelo critério da saída assistida. Regra pura. */
	public static List<Alta> opcoesAlta(int moral, int arrependimento, int perturbacao) {
		List<Alta> r = new ArrayList<>(List.of(Alta.APRENDIZ, Alta.POSTO));
		if (Planos.saidaAssistidaLiberada(moral, arrependimento, perturbacao))
			r.add(Alta.NOSSO_LAR);
		return r;
	}

	// ================================================================ Chegada

	/** Chegou pelo comboio. Paciente (precisa de cuidado) entra em tratamento; aprendiz entrega o assistido. */
	public static void chegou(ServerPlayer p) {
		EstadoEspiritual e = Estados.get(p);
		boolean paciente = e == EstadoEspiritual.EM_RESGATE || e.precisaDeCuidado() || !Estados.podeSocorrer(p);
		msg(p, ChatFormatting.AQUA, "As persianas se abrem: uma planície branca, como de neve, e um sol fraco que aquece. A névoa ficou para trás.");
		if (paciente) {
			RegistroUmbral2.dado(p, K_TRATAMENTO, 1);
			RegistroUmbral2.dado(p, K_ETAPAS, 0);
			garantirEstado(p);
			msg(p, ChatFormatting.GREEN, TextosVale.HOSP_BOAS_VINDAS);
			msg(p, ChatFormatting.GRAY, "Siga no seu ritmo: recepção, banho, caldo, lareira e um leito. Ninguém vai apressá-lo.");
		} else
			msg(p, ChatFormatting.GREEN, "Enfermeiro: — Obrigado por acompanhar a caravana. Os assistidos seguem para a enfermaria; fique à vontade para conhecer a Colônia.");
		if (ValeSombras.missao(p) == ValeSombras.MISSAO_EMBARCOU) {
			ValeSombras.missao(p, ValeSombras.MISSAO_CONCLUIDA);
			msg(p, ChatFormatting.GREEN, TextosVale.APRENDIZ_ENTREGA);
			msg(p, ChatFormatting.AQUA, TextosVale.REFLEXAO_FINAL);
			msg(p, ChatFormatting.GRAY, TextosVale.CVV_CURTO);
			Jornada.conquista(p, "resgate");
			PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirPainel(PacotesUmbral2.PAINEL_COLONIA));
		}
		Objetivo.definir(p, PlanoHospital.ponto(Regioes.layout((ServerLevel) p.level()), "recepcao"));
	}

	/** Mantém o paciente em EM_TRATAMENTO na Colônia (também após reconexão, que deduz um estado do Umbral). */
	static void garantirEstado(ServerPlayer p) {
		EstadoEspiritual e = Estados.get(p);
		if (e == EstadoEspiritual.EM_TRATAMENTO)
			return;
		if (e != EstadoEspiritual.EM_ACOLHIMENTO)
			Estados.transicionar(p, EstadoEspiritual.EM_ACOLHIMENTO, "chegada à Colônia de Recuperação");
		Estados.transicionar(p, EstadoEspiritual.EM_TRATAMENTO, "tratamento na Colônia de Recuperação");
	}

	// ================================================================ Cuidados

	public static void recepcao(ServerPlayer p) {
		msg(p, ChatFormatting.GREEN, TextosVale.HOSP_RECEPCAO);
		MutableComponent linha = Component.literal("Responda como quiser: ").withStyle(ChatFormatting.GRAY);
		for (String s : new String[]{"Cansado", "Com frio", "Confuso", "Um pouco melhor", "Prefiro não dizer"})
			linha.append(Caravana.botao("[" + s + "]", "/espiritismo_vale sentir " + s.replace(' ', '_'), "Nenhuma resposta é errada.", ChatFormatting.AQUA)).append(" ");
		p.sendSystemMessage(linha);
		marcar(p, RECEPCAO);
		Objetivo.definir(p, PlanoHospital.ponto(Regioes.layout((ServerLevel) p.level()), "banho"));
	}

	public static void sentir(ServerPlayer p, String resposta) {
		msg(p, ChatFormatting.GREEN, "Recepção: — Obrigado por dizer. Aqui, o que você sente importa. Siga até a enfermaria, no fundo do parque.");
	}

	public static void banho(ServerPlayer p) {
		if (!Moralidade.pronto(p, "umb2_hosp_banho", 30 * 20)) {
			p.sendOverlayMessage(Component.literal("Sem pressa. Descanse um pouco.").withStyle(ChatFormatting.GRAY));
			return;
		}
		msg(p, ChatFormatting.AQUA, TextosVale.HOSP_BANHO);
		Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.FRIO, 20, 20);
		Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.EXAUSTAO, 15, 20);
		marcar(p, BANHO);
	}

	public static void caldo(ServerPlayer p) {
		if (!Moralidade.pronto(p, "umb2_hosp_caldo", 30 * 20)) {
			p.sendOverlayMessage(Component.literal("O caldo ainda está fazendo efeito, devagar.").withStyle(ChatFormatting.GRAY));
			return;
		}
		msg(p, ChatFormatting.AQUA, TextosVale.HOSP_CALDO);
		Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.FOME, 40, 30);
		Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.SEDE, 40, 20);
		marcar(p, CALDO);
	}

	public static void lareira(ServerPlayer p) {
		if (!Moralidade.pronto(p, "umb2_hosp_lareira", 20 * 20))
			return;
		msg(p, ChatFormatting.AQUA, TextosVale.HOSP_LAREIRA);
		Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.FRIO, 100, 20);
		marcar(p, LAREIRA);
	}

	/** Leito: sono reparador (perturbação −30, frio a zero, cansaço recuperado). Conta para o "dia". */
	public static void leito(ServerPlayer p) {
		if (!Moralidade.pronto(p, "umb2_hosp_leito", 60 * 20)) {
			p.sendOverlayMessage(Component.literal("Você acabou de repousar. Converse um pouco, passeie pelo parque.").withStyle(ChatFormatting.GRAY));
			return;
		}
		msg(p, ChatFormatting.AQUA, TextosVale.HOSP_SONO);
		Perturbacao.aliviar(p, 30);
		Necessidades.set(p, Necessidades.get(p).com(Necessidades.Tipo.FRIO, 0));
		Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.EXAUSTAO, 100, 60);
		marcar(p, SONO);
		fecharDia(p);
	}

	/** Conversa com o médico (primeira vez) ou com outro convalescente. Conta para o "dia". */
	public static void conversa(ServerPlayer p) {
		if (!Moralidade.pronto(p, "umb2_hosp_conversa", 30 * 20))
			return;
		if (RegistroUmbral2.dado(p, K_MEDICO) == 0) {
			RegistroUmbral2.dado(p, K_MEDICO, 1);
			msg(p, ChatFormatting.GREEN, TextosVale.HOSP_MEDICO);
		} else
			msg(p, ChatFormatting.GREEN, TextosVale.HOSP_CONVERSA);
		Perturbacao.aliviar(p, 10);
		Necessidades.congelar(p, 2 * 60 * 20);
		marcar(p, CONVERSA);
		fecharDia(p);
	}

	private static void fecharDia(ServerPlayer p) {
		if (!emTratamento(p) || !fez(p, SONO) || !fez(p, CONVERSA))
			return;
		int d = dias(p) + 1;
		RegistroUmbral2.dado(p, K_DIAS, d);
		RegistroUmbral2.dado(p, K_ETAPAS, RegistroUmbral2.dado(p, K_ETAPAS) & ~(SONO | CONVERSA));
		if (d < DIAS_ALTA)
			msg(p, ChatFormatting.GRAY, "Um dia de convalescença (" + d + " de " + DIAS_ALTA + "). Repouso e conversa, um dia de cada vez.");
		else
			oferecerAlta(p);
	}

	public static void oferecerAlta(ServerPlayer p) {
		msg(p, ChatFormatting.GREEN, TextosVale.HOSP_ALTA);
		List<Alta> op = opcoesAlta(Moralidade.get(p), p.getData(RegistroDimensao.ARREPENDIMENTO), Perturbacao.get(p));
		MutableComponent linha = Component.literal("Escolha: ").withStyle(ChatFormatting.GRAY);
		linha.append(Caravana.botao("[Ficar e ajudar]", "/espiritismo_vale alta aprendiz", "Missões de cuidado na Colônia", ChatFormatting.AQUA)).append(" ");
		linha.append(Caravana.botao("[Voltar acompanhado a um posto]", "/espiritismo_vale alta posto", "Um trabalhador o acompanha até o Posto Central", ChatFormatting.GREEN)).append(" ");
		if (op.contains(Alta.NOSSO_LAR))
			linha.append(Caravana.botao("[Seguir para Nosso Lar]", "/espiritismo_vale alta nosso_lar", "Saída assistida às Câmaras de Retificação", ChatFormatting.GOLD));
		p.sendSystemMessage(linha);
	}

	/** Executa a alta escolhida. Devolve false se a opção não está disponível (só Nosso Lar pode não estar). */
	public static boolean alta(ServerPlayer p, Alta escolha) {
		if (dias(p) < DIAS_ALTA && emTratamento(p)) {
			msg(p, ChatFormatting.GRAY, "Ainda é cedo: repouse e converse mais um pouco (" + dias(p) + " de " + DIAS_ALTA + " dias). Se precisar sair já, use /espiritismo_vale sair.");
			return false;
		}
		List<Alta> op = opcoesAlta(Moralidade.get(p), p.getData(RegistroDimensao.ARREPENDIMENTO), Perturbacao.get(p));
		if (!op.contains(escolha)) {
			msg(p, ChatFormatting.GRAY, "Para Nosso Lar, ainda falta serenidade (ore, repouse, converse). Os outros dois caminhos estão sempre abertos.");
			return false;
		}
		encerrarTratamento(p);
		switch (escolha) {
			case APRENDIZ -> {
				msg(p, ChatFormatting.AQUA, "Você fica como aprendiz. Acompanhe a próxima caravana ao Vale, converse com os convalescentes: presença também é cuidado.");
				Jornada.conquista(p, "resgate");
			}
			case POSTO -> {
				msg(p, ChatFormatting.GREEN, "Um trabalhador o acompanha, sem pressa, até o Posto Central do Umbral.");
				ValeSombras.irAoPostoCentral(p);
			}
			case NOSSO_LAR -> Planos.resgatar(p);
		}
		return true;
	}

	/** Sai do tratamento para um estado de Umbral orientado (fim do cuidado intensivo). */
	static void encerrarTratamento(ServerPlayer p) {
		RegistroUmbral2.dado(p, K_TRATAMENTO, 0);
		RegistroUmbral2.dado(p, K_ETAPAS, 0);
		RegistroUmbral2.dado(p, K_DIAS, 0);
		if (Estados.get(p) == EstadoEspiritual.EM_TRATAMENTO || Estados.get(p) == EstadoEspiritual.EM_ACOLHIMENTO) {
			// EM_TRATAMENTO → NO_UMBRAL_ORIENTADO ainda não está na tabela do pacote estado (gancho no INTEGRACAO.md).
			if (!Estados.transicionar(p, EstadoEspiritual.NO_UMBRAL_ORIENTADO, "alta da Colônia de Recuperação"))
				Estados.forcar(p, EstadoEspiritual.NO_UMBRAL_ORIENTADO, "alta da Colônia de Recuperação");
		}
		Perturbacao.set(p, Math.min(Perturbacao.get(p), Perturbacao.LIMIAR_ORIENTADO));
	}

	/** A cada segundo, na Colônia. */
	static void tickSegundo(ServerPlayer p, Regiao r) {
		if (!emTratamento(p))
			return;
		if (r == Regiao.COLONIA)
			garantirEstado(p);
		else if (p.level().dimension() == Planos.UMBRAL && RegistroUmbral2.dado(p, Caravana.K_EMBARQUE_EM) == 0) {
			// saiu andando da Colônia: respeitado (sem prender), volta a ser Umbral orientado
			encerrarTratamento(p);
			msg(p, ChatFormatting.GRAY, "Você deixou a Colônia. Pode voltar com a caravana quando quiser; o Mirante e os postos continuam abertos.");
		}
	}

	static BlockPos ponto(ServerLevel level, String nome) {
		return PlanoHospital.ponto(Regioes.layout(level), nome);
	}

	static void msg(ServerPlayer p, ChatFormatting cor, String texto) {
		p.sendSystemMessage(Component.literal(texto).withStyle(cor));
	}
}
