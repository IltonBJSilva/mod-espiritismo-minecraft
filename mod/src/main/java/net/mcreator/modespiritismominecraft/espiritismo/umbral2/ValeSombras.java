package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.ConstrucoesUmbral;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Região-piloto "Vale dos Suicidas" (inspirada em Memórias de um Suicida; PROMPT §26.3 A) e o ciclo completo:
 * entrada (aviso obrigatório com CVV 188 / SAMU 192) → exploração → necessidade → perigo sem combate (frio,
 * labirinto, ecos, enxurrada rara, presenças que tentam desviar) → encontro com auxílio (caravana, assistidos,
 * Mirante; com consentimento, recusa respeitada) → atendimento (Colônia de Recuperação) → saída. Nada prende o
 * jogador: o Mirante é saída garantida e {@code /espiritismo_vale sair} funciona sempre.
 * <p>
 * Respeita {@code vale_habilitado} (servidor) e a preferência do jogador de ocultar o conteúdo sensível. O jogador
 * nunca é declarado suicida: entra como aprendiz da caravana ou chega à borda por desorientação.
 */
public final class ValeSombras {
	public static final String TAG_NPC = "umb2_npc", TAG_ASSISTIDO = "umb2_assistido", TAG_PRESENCA = "umb2_presenca", TAG_AGUARDA = "umb2_aguarda",
			TAG_BATEDOR = "umb2_batedor", TAG_VIGIA = "umb2_vigia", TAG_HOSP = "umb2_hosp";
	public static final int MAX_ASSISTIDOS = 8, MAX_PRESENCAS = 3;
	public static final int PRESENCA_TICKS = 20 * 20;

	public static final int MISSAO_NENHUMA = 0, MISSAO_DESCER = 1, MISSAO_PROCURAR = 2, MISSAO_PRACA = 3, MISSAO_EMBARCOU = 4, MISSAO_CONCLUIDA = 5;

	static final String K_AVISO = "vale_aviso", K_OCULTO = "vale_oculto", K_MISSAO = "vale_missao", K_PRES_ENT = "vale_presenca_ent", K_PRES_ATE = "vale_presenca_ate",
			K_CERCADO = "vale_cercado", K_PERDIDO = "vale_perdido_desde", K_ENXURRADA = "vale_enxurrada";

	/** Quem já viu a dica de painel nesta sessão (transiente). */
	private static final Map<UUID, Boolean> PAINEL_DICA = new ConcurrentHashMap<>();

	private ValeSombras() {
	}

	// ================================================================ Permissões (aviso, servidor, jogador)

	public static boolean oculto(ServerPlayer p) {
		return RegistroUmbral2.dado(p, K_OCULTO) == 1;
	}

	public static void ocultar(ServerPlayer p, boolean ocultar) {
		RegistroUmbral2.dado(p, K_OCULTO, ocultar ? 1 : 0);
	}

	public static boolean avisoVisto(ServerPlayer p) {
		return RegistroUmbral2.dado(p, K_AVISO) == 1;
	}

	/** Pode descer ao Vale: servidor habilitou, o jogador não ocultou e já leu o aviso ("Continuar"). */
	public static boolean podeDescer(ServerPlayer p) {
		return podeDescer(ConfigUmbral2.valeHabilitado(), oculto(p), avisoVisto(p));
	}

	/** Regra pura de {@link #podeDescer(ServerPlayer)}. */
	public static boolean podeDescer(boolean habilitado, boolean oculto, boolean avisoVisto) {
		return habilitado && !oculto && avisoVisto;
	}

	/** Resposta à tela de aviso: 0 continuar, 1 prefiro não ir (sem perda nenhuma), 2 ocultar a região. */
	public static void responderAviso(ServerPlayer p, int resposta) {
		switch (resposta) {
			case 0 -> {
				RegistroUmbral2.dado(p, K_AVISO, 1);
				msg(p, ChatFormatting.AQUA, "Obrigado por ler. Siga a trilha devagar; a luz azul do Mirante marca a saída. " + TextosVale.CVV_CURTO);
				if (missao(p) == MISSAO_DESCER) {
					missao(p, MISSAO_PROCURAR);
					LayoutVale.Refugio r = Regioes.layout((ServerLevel) p.level()).refugioMissao();
					msg(p, ChatFormatting.GREEN, "Batedor: — Procure o " + r.rotulo() + ". Há alguém lá que não ouve o chamado. Sente-se ao lado dele, sem pressa.");
					Objetivo.definir(p, new BlockPos(r.x(), Regioes.layout((ServerLevel) p.level()).fundo(), r.z()));
				}
			}
			case 2 -> {
				ocultar(p, true);
				msg(p, ChatFormatting.GRAY, "Região ocultada para você. Nada muda na sua jornada. Para mostrar de novo: /espiritismo_necessidades vale mostrar.");
			}
			default -> msg(p, ChatFormatting.GRAY, "Tudo bem. Você pode voltar quando quiser — ou nunca. Nada se perde por isso.");
		}
	}

	// ================================================================ Missão "Aprendiz da caravana"

	public static int missao(ServerPlayer p) {
		return (int) RegistroUmbral2.dado(p, K_MISSAO);
	}

	public static void missao(ServerPlayer p, int etapa) {
		RegistroUmbral2.dado(p, K_MISSAO, etapa);
	}

	/** Convite do batedor (ou comando). Mostra o aviso se ainda não foi visto; "Prefiro não ir" é respeitado. */
	public static void convidar(ServerPlayer p) {
		if (!ConfigUmbral2.valeHabilitado() || oculto(p)) {
			msg(p, ChatFormatting.GRAY, "Batedor: — Hoje seguimos por outros caminhos. Os postos precisam de ajuda também.");
			return;
		}
		msg(p, ChatFormatting.GREEN, TextosVale.BATEDOR_CONVITE);
		if (!Estados.podeSocorrer(p))
			msg(p, ChatFormatting.GRAY, "(Você também precisa de cuidado agora: se for, irá como assistido, e a caravana cuidará de você.)");
		MutableComponent linha = Component.literal("Escolha: ").withStyle(ChatFormatting.GRAY);
		linha.append(Caravana.botao("[Descer como aprendiz]", "/espiritismo_vale missao aceitar", "Você verá antes um aviso de conteúdo sensível", ChatFormatting.GREEN)).append(" ");
		linha.append(Caravana.botao("[Prefiro não ir]", "/espiritismo_vale missao recusar", "Respeitado, sem perda nenhuma", ChatFormatting.YELLOW));
		p.sendSystemMessage(linha);
	}

	public static void aceitarMissao(ServerPlayer p) {
		if (missao(p) == MISSAO_NENHUMA || missao(p) == MISSAO_CONCLUIDA)
			missao(p, MISSAO_DESCER);
		if (!avisoVisto(p))
			PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirAviso());
		else
			responderAviso(p, 0);
	}

	// ================================================================ Saídas (anti-softlock)

	/** Saída GARANTIDA ao Mirante (sempre funciona; no Vale desativado ou fora dele, ao Posto Central). */
	public static boolean sairGarantido(ServerPlayer p) {
		if (!(p.level() instanceof ServerLevel level))
			return false;
		RegistroUmbral2.dado(p, K_PRES_ATE, 0);
		if (level.dimension() == Planos.UMBRAL && ObrasUmbral2.iniciada(level, ObrasUmbral2.VALE) && ConfigUmbral2.valeHabilitado()) {
			LayoutVale l = Regioes.layout(level);
			msg(p, ChatFormatting.AQUA, "Uma equipe da caravana o encontra e o acompanha, sem pressa, até o Mirante da Legião.");
			Planos.teleportar(p, level, l.miranteChegada());
			Objetivo.limpar(p);
			return true;
		}
		return irAoPostoCentral(p);
	}

	/** Acompanhado ao Posto Central do Umbral. */
	public static boolean irAoPostoCentral(ServerPlayer p) {
		ServerLevel u = p.level().getServer().getLevel(Planos.UMBRAL);
		if (u == null)
			return false;
		Planos.garantir(u);
		BlockPos porta = Planos.ponto(u, "posto_porta");
		Planos.teleportar(p, u, porta != null ? porta : Planos.garantir(u));
		return true;
	}

	/** Cercado por blocos sólidos (sem passagem ao nível dos pés e da cabeça)? Regra para o anti-softlock. */
	public static boolean cercado(ServerLevel level, BlockPos pes) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos a = pes.relative(d);
			if (!level.getBlockState(a).isSolid() && !level.getBlockState(a.above()).isSolid())
				return false;
		}
		return true;
	}

	// ================================================================ Obras

	/** Inicia (persistente) as obras do Vale e da Colônia e garante os planos em memória. */
	public static void garantirObras(ServerLevel level) {
		if (!ConfigUmbral2.valeHabilitado())
			return;
		LayoutVale l = Regioes.layout(level);
		if (!ObrasUmbral2.emMemoria(level, ObrasUmbral2.VALE))
			ObrasUmbral2.iniciar(level, ObrasUmbral2.VALE, PlanoVale.plano(l));
		if (!ObrasUmbral2.emMemoria(level, ObrasUmbral2.HOSPITAL))
			ObrasUmbral2.iniciar(level, ObrasUmbral2.HOSPITAL, PlanoHospital.plano(l));
	}

	// ================================================================ Tick do servidor

	public static void tickServidor(MinecraftServer server) {
		ServerLevel u = server.getLevel(Planos.UMBRAL);
		if (u == null || !ConfigUmbral2.valeHabilitado())
			return;
		if (!u.players().isEmpty() || ObrasUmbral2.emMemoria(u, ObrasUmbral2.VALE)) {
			if (server.getTickCount() % 20 == 3 && !u.players().isEmpty())
				garantirObras(u);
			int resto = ObrasUmbral2.BLOCOS_POR_TICK;
			resto -= ObrasUmbral2.processar(u, ObrasUmbral2.HOSPITAL, resto);
			if (resto > 0)
				ObrasUmbral2.processar(u, ObrasUmbral2.VALE, resto);
		}
		if (server.getTickCount() % 20 != 11 || u.players().isEmpty())
			return;
		List<ServerPlayer> noVale = new ArrayList<>();
		for (ServerPlayer p : u.players()) {
			Regiao r = Regioes.atual(p);
			if (r != null && r.sensivel() && podeDescer(p))
				noVale.add(p);
		}
		Caravana.tickSegundo(u, noVale);
		if (server.getTickCount() % 200 == 11) {
			marcos(u);
			povoar(u);
		}
	}

	// ================================================================ Tick do jogador (a cada segundo)

	public static void tickJogador(ServerPlayer p) {
		Regiao antes = Regioes.atual(p);
		Regiao r = Regioes.regiaoEm(p.level(), p.blockPosition());
		int idx = r == null ? -1 : r.ordinal();
		if (p.getData(RegistroUmbral2.REGIAO) != idx)
			p.setData(RegistroUmbral2.REGIAO, idx);
		if (r != antes)
			aoMudarRegiao(p, antes, r);
		Necessidades.tickSegundo(p, r);
		Caravana.tickJogador(p);
		Hospital.tickSegundo(p, r);
		if (r == null)
			return;
		if (r.amparo() && Perturbacao.get(p) > 0)
			Perturbacao.aliviar(p, 1); // zona de amparo (Mirante/Colônia): a mente serena
		if (r.sensivel()) {
			if (!podeDescer(p)) {
				afastar(p, r);
				return;
			}
			tickNoVale(p, r);
		}
		presenca(p);
	}

	private static void aoMudarRegiao(ServerPlayer p, Regiao de, Regiao para) {
		if (para == null)
			return;
		if (para.sensivel() && (de == null || !de.sensivel())) {
			if (!ConfigUmbral2.valeHabilitado() || oculto(p))
				return; // afastar() cuida e explica
			if (!avisoVisto(p)) {
				PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirAviso());
				for (String s : TextosVale.AVISO)
					msg(p, ChatFormatting.YELLOW, s);
				MutableComponent linha = Component.literal("Escolha: ").withStyle(ChatFormatting.GRAY);
				linha.append(Caravana.botao("[Continuar]", "/espiritismo_vale aviso continuar", "Entrar no Vale", ChatFormatting.GREEN)).append(" ");
				linha.append(Caravana.botao("[Prefiro não ir]", "/espiritismo_vale aviso nao", "Respeitado, sem perda", ChatFormatting.YELLOW)).append(" ");
				linha.append(Caravana.botao("[Ocultar esta região]", "/espiritismo_vale aviso ocultar", "Não mostrar mais este conteúdo", ChatFormatting.GRAY));
				p.sendSystemMessage(linha);
				return;
			}
			p.sendOverlayMessage(Component.literal(para.nome + " · inspirado em uma obra espírita · " + TextosVale.CVV_CURTO).withStyle(ChatFormatting.GRAY));
			if (PAINEL_DICA.putIfAbsent(p.getUUID(), true) == null)
				msg(p, ChatFormatting.GRAY, "Painel de estudo no atril do topo do Desfiladeiro e no Mirante. Saída garantida: luz azul do Mirante ou /espiritismo_vale sair.");
		} else if (para == Regiao.MIRANTE)
			p.sendOverlayMessage(Component.literal(TextosVale.MIRANTE_PLACA).withStyle(ChatFormatting.AQUA));
		else if (para == Regiao.COLONIA)
			p.sendOverlayMessage(Component.literal("Colônia de Recuperação · área de amparo").withStyle(ChatFormatting.AQUA));
	}

	/** Sem permissão (aviso não lido, região oculta ou desativada): empurra gentilmente de volta, sem dano. */
	private static void afastar(ServerPlayer p, Regiao r) {
		LayoutVale l = Regioes.layout((ServerLevel) p.level());
		if (r == Regiao.VALE) {
			// já dentro (queda, outro caminho): leva ao topo do Desfiladeiro, chão firme
			Planos.teleportar(p, (ServerLevel) p.level(), l.entrada().relative(Direction.getApproximateNearest(-l.ux(), 0, -l.uz()), 3));
			msg(p, ChatFormatting.GRAY, oculto(p) ? "Você escolheu ocultar esta região: o caminho o leva de volta ao topo." : "Leia o aviso no topo do Desfiladeiro antes de descer.");
			return;
		}
		Vec3 fora = new Vec3(-l.ux(), 0.15, -l.uz()).scale(0.6);
		p.setDeltaMovement(fora);
		p.hurtMarked = true;
		if (Moralidade.pronto(p, "umb2_afastar_msg", 10 * 20))
			p.sendOverlayMessage(Component.literal(oculto(p) ? "Região ocultada por você. (/espiritismo_necessidades vale mostrar)" : "Leia o aviso antes de descer (atril ou chat).")
					.withStyle(ChatFormatting.GRAY));
	}

	private static void tickNoVale(ServerPlayer p, Regiao r) {
		ServerLevel level = (ServerLevel) p.level();
		LayoutVale l = Regioes.layout(level);
		long t = level.getGameTime() / 20;
		int pref = Perturbacao.preferencia(p);
		// Perturbação ambiental leve (a região pesa), com teto; nunca dano
		if (t % 30 == 0 && r.perturbacaoMin > 0 && Estados.get(p) != net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual.EM_RESGATE)
			Perturbacao.agravar(p, 1, 85);
		// Ecos (texto discreto; desligáveis)
		if (pref != 2 && p.getRandom().nextInt(pref == 1 ? 180 : 90) == 0)
			p.sendOverlayMessage(Component.literal(TextosVale.ECOS_VALE.get(p.getRandom().nextInt(TextosVale.ECOS_VALE.size()))).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		// Perdido: 8 min sem se aproximar do Mirante → lanterna azul na seta (recarga 4 min)
		double dm = l.distanciaMirante(p.getX(), p.getZ());
		if (dm < 20)
			RegistroUmbral2.dado(p, K_PERDIDO, level.getGameTime());
		else if (RegistroUmbral2.dado(p, K_PERDIDO) == 0)
			RegistroUmbral2.dado(p, K_PERDIDO, level.getGameTime());
		else if (level.getGameTime() - RegistroUmbral2.dado(p, K_PERDIDO) > 8 * 60 * 20 && Moralidade.pronto(p, "umb2_lanterna", 4 * 60 * 20)) {
			Objetivo.definir(p, l.mirante());
			p.sendOverlayMessage(Component.literal("Uma lanterna azul brilha ao longe, firme: o Mirante. Sua seta aponta para lá.").withStyle(ChatFormatting.AQUA));
		}
		// Risco efetivo → eventos raros com sinal prévio e contrajogo
		int risco = Regioes.risco(r, Perturbacao.get(p), Necessidades.get(p).maior(), dm, false);
		long enx = RegistroUmbral2.dado(p, K_ENXURRADA);
		if (enx > 0 && level.getGameTime() >= enx) {
			RegistroUmbral2.dado(p, K_ENXURRADA, 0);
			if (r == Regiao.VALE && l.dentroDoVale(p.getX(), p.getZ())) {
				Vec3 dir = new Vec3(p.getX() - l.cx(), 0, p.getZ() - l.cz()).normalize().scale(0.5);
				p.setDeltaMovement(dir.x, 0.1, dir.z);
				p.hurtMarked = true;
				msg(p, ChatFormatting.GRAY, "A enxurrada passa e o empurra para a encosta. Ninguém se afoga aqui; respire. As águas baixam.");
			}
		} else if (risco >= 4 && r == Regiao.VALE && !Caravana.presente(level) && p.getRandom().nextInt(900) == 0 && Moralidade.pronto(p, "umb2_enxurrada", 10 * 60 * 20)) {
			RegistroUmbral2.dado(p, K_ENXURRADA, level.getGameTime() + 6 * 20);
			msg(p, ChatFormatting.YELLOW, "Um rumor de água desce as encostas... Procure um refúgio ou a parede do vale.");
		}
		if (risco >= 5 && Moralidade.pronto(p, "umb2_oferta_reforcada", 6 * 60 * 20))
			msg(p, ChatFormatting.AQUA, "Você não está só: a caravana volta em breve, o Mirante tem abrigo, e pedir ajuda é sempre possível (tecla H ou /espiritismo_vale sair).");
		// Preso fisicamente: 30 s cercado → uma equipe o encontra e o leva ao Mirante
		if (cercado(level, p.blockPosition())) {
			long c = RegistroUmbral2.dado(p, K_CERCADO) + 1;
			RegistroUmbral2.dado(p, K_CERCADO, c);
			if (c >= 30) {
				RegistroUmbral2.dado(p, K_CERCADO, 0);
				sairGarantido(p);
			}
		} else
			RegistroUmbral2.dado(p, K_CERCADO, 0);
	}

	// ================================================================ "Sentar ao lado" (presença)

	public static boolean sentarAoLado(ServerPlayer p, Entity alvo) {
		if (alvo == null || !alvo.entityTags().contains(TAG_ASSISTIDO) || alvo.distanceToSqr(p) > 5 * 5)
			return false;
		RegistroUmbral2.dado(p, K_PRES_ENT, alvo.getId() + 1L);
		RegistroUmbral2.dado(p, K_PRES_ATE, p.level().getGameTime() + PRESENCA_TICKS);
		msg(p, ChatFormatting.GRAY, "Você se senta ao lado, em silêncio. Sem pressa. (Fique perto por uns 20 segundos; sair não tem problema.)");
		return true;
	}

	/** Progresso da presença (a cada segundo). */
	static void presenca(ServerPlayer p) {
		long ate = RegistroUmbral2.dado(p, K_PRES_ATE);
		if (ate == 0)
			return;
		Entity e = p.level().getEntity((int) (RegistroUmbral2.dado(p, K_PRES_ENT) - 1));
		if (e == null || e.isRemoved() || e.distanceToSqr(p) > 4 * 4) {
			RegistroUmbral2.dado(p, K_PRES_ATE, 0);
			p.sendOverlayMessage(Component.literal("Você se levantou. Pode voltar quando quiser.").withStyle(ChatFormatting.GRAY));
			return;
		}
		if (p.level().getGameTime() < ate)
			return;
		RegistroUmbral2.dado(p, K_PRES_ATE, 0);
		concluirPresenca(p, e);
	}

	public static void concluirPresenca(ServerPlayer p, Entity e) {
		e.addTag(TAG_AGUARDA);
		msg(p, ChatFormatting.WHITE, "Assistido: " + TextosVale.ASSISTIDO_RESPOSTA);
		Perturbacao.aliviar(p, 5);
		Planos.tentarConsolar(p); // moralidade só para quem pode socorrer, com recarga (sem farm)
		if (e.entityTags().contains("umb2_ref_" + LayoutVale.REFUGIO_MISSAO) && missao(p) == MISSAO_PROCURAR) {
			missao(p, MISSAO_PRACA);
			msg(p, ChatFormatting.GREEN, "Ele aceita esperar a caravana. Vá até a Praça do Embarque: quando ela chegar, vocês embarcam juntos.");
			Objetivo.definir(p, Regioes.layout((ServerLevel) p.level()).praca());
		}
	}

	// ================================================================ Interações

	/** Clique em bloco no Umbral. Devolve true se tratou (o evento deve ser cancelado). */
	public static boolean cliqueBloco(ServerPlayer p, BlockPos pos, BlockState s) {
		ServerLevel level = (ServerLevel) p.level();
		if (!ObrasUmbral2.iniciada(level, ObrasUmbral2.VALE) || !ConfigUmbral2.valeHabilitado())
			return false;
		LayoutVale l = Regioes.layout(level);
		if (pos.equals(PlanoVale.painelEntrada(l))) {
			if (oculto(p)) {
				msg(p, ChatFormatting.GRAY, "Região ocultada por você. Para mostrar: /espiritismo_necessidades vale mostrar.");
				return true;
			}
			PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirPainel(PacotesUmbral2.PAINEL_VALE));
			if (!avisoVisto(p))
				PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirAviso());
			return true;
		}
		if (pos.equals(PlanoVale.painelMirante(l))) {
			if (!oculto(p))
				PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirPainel(PacotesUmbral2.PAINEL_VALE));
			msg(p, ChatFormatting.AQUA, TextosVale.MIRANTE_PLACA);
			p.sendSystemMessage(Caravana.botao("[Voltar acompanhado ao Posto Central]", "/espiritismo_vale sair posto", "Um trabalhador o acompanha", ChatFormatting.GREEN));
			return true;
		}
		if (s.getBlock() instanceof BedBlock && Regioes.regiaoEm(level, pos) == Regiao.MIRANTE) {
			if (Moralidade.pronto(p, "umb2_mirante_leito", 2 * 60 * 20)) {
				Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.EXAUSTAO, 100, 60);
				Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.FRIO, 40, 30);
				Perturbacao.aliviar(p, 10);
				msg(p, ChatFormatting.AQUA, "Você se deita um pouco no Mirante. O cansaço cede devagar.");
			} else
				p.sendOverlayMessage(Component.literal("Você acabou de repousar. Fique à vontade.").withStyle(ChatFormatting.GRAY));
			return true;
		}
		if (s.is(Blocks.WATER_CAULDRON) && Regioes.regiaoEm(level, pos) == Regiao.MIRANTE) {
			if (Moralidade.pronto(p, "umb2_mirante_agua", 60 * 20)) {
				Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.SEDE, 40, 20);
				msg(p, ChatFormatting.AQUA, "Água fresca do Mirante. A sede cede aos poucos.");
			}
			return true;
		}
		if (pos.closerThan(l.fonteTurva(), 2.5) && Regioes.regiaoEm(level, pos) == Regiao.VALE) {
			beberFonteTurva(p);
			return true;
		}
		if (pos.closerThan(l.pedraPrece(), 2.5) && Regioes.regiaoEm(level, pos) == Regiao.VALE) {
			Planos.aoOrar(p);
			Necessidades.aoOrar(p);
			msg(p, ChatFormatting.AQUA, "Na Pedra da Prece, o pensamento se aquieta. A prece não o leva a lugar algum — ela o acompanha onde está.");
			return true;
		}
		// Colônia de Recuperação
		if (Regioes.regiaoEm(level, pos) != Regiao.COLONIA)
			return false;
		if (pos.equals(Hospital.ponto(level, "recepcao"))) {
			Hospital.recepcao(p);
			return true;
		}
		if (pos.equals(Hospital.ponto(level, "painel"))) {
			PacotesUmbral2.enviar(p, new PacotesUmbral2.AbrirPainel(PacotesUmbral2.PAINEL_COLONIA));
			return true;
		}
		if (pos.equals(Hospital.ponto(level, "conversa"))) {
			Hospital.conversa(p);
			return true;
		}
		if (pos.equals(Hospital.ponto(level, "banho"))) {
			Hospital.banho(p);
			return true;
		}
		if (pos.equals(Hospital.ponto(level, "caldo"))) {
			Hospital.caldo(p);
			return true;
		}
		if (pos.closerThan(Hospital.ponto(level, "lareira"), 1.8)) {
			Hospital.lareira(p);
			return true;
		}
		if (s.getBlock() instanceof BedBlock) {
			Hospital.leito(p);
			return true;
		}
		return false;
	}

	/** Fonte Turva: alívio pequeno e passageiro, nunca abaixo de 40 (recarga 3 min) [D←B Nosso Lar cap. 2]. */
	public static int beberFonteTurva(ServerPlayer p) {
		if (!Moralidade.pronto(p, "umb2_fonte_turva", 3 * 60 * 20)) {
			p.sendOverlayMessage(Component.literal("A água turva mal molha os lábios. Espere um pouco — ou procure o Mirante.").withStyle(ChatFormatting.GRAY));
			return 0;
		}
		int a = Necessidades.aliviar(p, Necessidades.Tipo.SEDE, 15, 40);
		msg(p, ChatFormatting.GRAY, a > 0 ? "A água turva alivia um pouco, por pouco tempo. O alívio verdadeiro está no acolhimento." : "A água turva não alivia mais do que isso.");
		return a;
	}

	/** Clique em entidade com as marcas desta área. Devolve true se tratou. */
	public static boolean cliqueEntidade(ServerPlayer p, Entity e) {
		var tags = e.entityTags();
		if (!tags.contains(TAG_NPC))
			return false;
		if (tags.contains(TAG_ASSISTIDO)) {
			String fala = TextosVale.ASSISTIDO_FALAS[Math.floorMod(e.getId(), TextosVale.ASSISTIDO_FALAS.length)];
			msg(p, ChatFormatting.WHITE, "Assistido: " + fala);
			MutableComponent linha = Component.literal("").withStyle(ChatFormatting.GRAY);
			linha.append(Caravana.botao("[Sentar ao lado]", "/espiritismo_vale sentar " + e.getId(), "Presença em silêncio por alguns segundos", ChatFormatting.GREEN)).append(" ");
			linha.append(Caravana.botao("[\"Você não está sozinho.\"]", "/espiritismo_vale consolar " + e.getId(), "Uma palavra de cuidado", ChatFormatting.AQUA)).append(" ");
			linha.append(Component.literal("[Seguir em frente]").withStyle(ChatFormatting.DARK_GRAY));
			p.sendSystemMessage(linha);
			return true;
		}
		if (tags.contains(TAG_PRESENCA)) {
			msg(p, ChatFormatting.DARK_PURPLE, TextosVale.PRESENCA_FALA);
			MutableComponent linha = Component.literal("").withStyle(ChatFormatting.GRAY);
			linha.append(Caravana.botao("[Fazer uma prece]", "/espiritismo_vale dispensar " + e.getId(), "A presença perde o interesse", ChatFormatting.AQUA)).append(" ");
			linha.append(Caravana.botao("[Não, obrigado]", "/espiritismo_vale dispensar " + e.getId(), "Seguir pela luz azul", ChatFormatting.GREEN));
			p.sendSystemMessage(linha);
			msg(p, ChatFormatting.GRAY, TextosVale.PRESENCA_CONTRA);
			return true;
		}
		if (tags.contains(Caravana.TAG)) {
			if (Caravana.podeEmbarcar(p))
				Caravana.oferecer(p);
			else
				msg(p, ChatFormatting.GREEN, "Legião: — Estamos aqui para quem quiser vir. Ninguém é levado à força.");
			return true;
		}
		if (tags.contains(TAG_BATEDOR)) {
			convidar(p);
			return true;
		}
		if (tags.contains(TAG_VIGIA)) {
			msg(p, ChatFormatting.GREEN, "Vigia do Mirante: — Daqui acompanhamos o Vale. Quando a caravana se aproxima, acendemos a luz. Quer descansar ou voltar ao Posto Central?");
			p.sendSystemMessage(Caravana.botao("[Voltar acompanhado ao Posto Central]", "/espiritismo_vale sair posto", "Um trabalhador o acompanha", ChatFormatting.GREEN));
			return true;
		}
		if (tags.contains(TAG_HOSP)) {
			if (tags.contains("umb2_medico"))
				Hospital.conversa(p);
			else if (tags.contains("umb2_recepcao"))
				Hospital.recepcao(p);
			else if (tags.contains("umb2_convalescente"))
				Hospital.conversa(p);
			else
				msg(p, ChatFormatting.GREEN, TextosVale.HOSP_BOAS_VINDAS);
			return true;
		}
		return false;
	}

	/** "Não, obrigado" / prece diante de uma presença: ela perde o interesse e se afasta (some). Nunca há combate. */
	public static void dispensar(ServerPlayer p, Entity e) {
		if (e == null || !e.entityTags().contains(TAG_PRESENCA))
			return;
		((ServerLevel) p.level()).sendParticles(ParticleTypes.SMOKE, e.getX(), e.getY() + 1, e.getZ(), 10, 0.3, 0.5, 0.3, 0.01);
		e.discard();
		Perturbacao.aliviar(p, 3);
		msg(p, ChatFormatting.AQUA, "A presença perde o interesse e se afasta na névoa. A luz azul continua lá.");
	}

	// ================================================================ População controlada (§11.3)

	static void removerPresencas(ServerLevel level) {
		LayoutVale l = Regioes.layout(level);
		for (Entity e : level.getEntitiesOfClass(Entity.class, caixa(l), e -> e.entityTags().contains(TAG_PRESENCA)))
			e.discard();
	}

	/** Na chegada da caravana: quem foi acompanhado embarca; os demais "ainda dormem" (virão por eles). */
	static void embarcarAssistidos(ServerLevel level, List<ServerPlayer> noVale) {
		LayoutVale l = Regioes.layout(level);
		int ficaram = 0;
		for (Entity e : level.getEntitiesOfClass(Entity.class, caixa(l), e -> e.entityTags().contains(TAG_ASSISTIDO))) {
			if (e.entityTags().contains(TAG_AGUARDA)) {
				level.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + 1, e.getZ(), 12, 0.3, 0.6, 0.3, 0.01);
				e.discard(); // embarcou; reaparece outro em repouso no próximo povoamento (contagem fixa)
			} else
				ficaram++;
		}
		if (ficaram > 0)
			for (ServerPlayer p : noVale)
				msg(p, ChatFormatting.GREEN, TextosVale.ASSISTIDO_DORME);
	}

	static AABB caixa(LayoutVale l) {
		int r = l.b() + l.corredor() + 16;
		return new AABB(l.cx() - r, l.fundo() - 4, l.cz() - r, l.cx() + r, l.borda() + 24, l.cz() + r);
	}

	private static final String[] NOMES_ASSISTIDO = {"Assistido", "Irmão em repouso", "Viajante confuso", "Assistida"};

	/** Assistidos nos refúgios, presenças afastadas, batedor no topo, vigia no Mirante e equipe da Colônia. Com limites. */
	static void povoar(ServerLevel level) {
		if (!ObrasUmbral2.concluida(level, ObrasUmbral2.VALE))
			return;
		LayoutVale l = Regioes.layout(level);
		EntityType<?> sofredor = ConstrucoesUmbral.tipo("espirito_sofredor"), soc = ConstrucoesUmbral.tipo("socorrista"), obs = ConstrucoesUmbral.tipo("obsessor");
		AABB cx = caixa(l);
		if (sofredor != null) {
			int n = level.getEntitiesOfClass(Entity.class, cx, e -> e.entityTags().contains(TAG_ASSISTIDO)).size();
			for (LayoutVale.Refugio f : l.refugios()) {
				if (n >= MAX_ASSISTIDOS)
					break;
				BlockPos pos = new BlockPos((int) Math.round(f.x() + f.dx() * 2), l.fundo(), (int) Math.round(f.z() + f.dz() * 2));
				if (!level.isPositionEntityTicking(pos) || !level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(4), e -> e.entityTags().contains(TAG_ASSISTIDO)).isEmpty())
					continue;
				Entity e = ConstrucoesUmbral.colocar(level, sofredor, pos, 0F);
				if (e != null) {
					e.addTag(TAG_NPC);
					e.addTag(TAG_ASSISTIDO);
					e.addTag("umb2_ref_" + f.numero());
					String nome = f.numero() == LayoutVale.REFUGIO_MISSAO ? "Companheiro de caverna" : NOMES_ASSISTIDO[Math.floorMod(f.numero(), NOMES_ASSISTIDO.length)];
					e.setCustomName(Component.literal(nome).withStyle(ChatFormatting.GRAY));
					e.setCustomNameVisible(true);
					n++;
				}
			}
		}
		long partiu = RegistroUmbral2.mundo(level, Caravana.K_PARTIU);
		if (obs != null && !Caravana.presente(level) && level.getGameTime() - partiu > 2 * 60 * 20) {
			int n = level.getEntitiesOfClass(Entity.class, cx, e -> e.entityTags().contains(TAG_PRESENCA)).size();
			double[][] lugares = {{0.55, -0.2}, {-0.15, 0.55}, {0.2, -0.6}};
			for (int k = 0; k < lugares.length && n < MAX_PRESENCAS; k++) {
				BlockPos pos = l.ponto(l.a() * lugares[k][0], l.b() * lugares[k][1], l.fundo());
				if (!level.isPositionEntityTicking(pos) || !level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(6), e -> e.entityTags().contains(TAG_PRESENCA)).isEmpty())
					continue;
				Entity e = ConstrucoesUmbral.colocar(level, obs, pos, 0F);
				if (e != null) {
					e.addTag(TAG_NPC);
					e.addTag(TAG_PRESENCA);
					e.setCustomName(Component.literal("Presença").withStyle(ChatFormatting.DARK_PURPLE));
					n++;
				}
			}
		}
		if (soc != null) {
			fixo(level, soc, l.entrada().relative(Direction.getApproximateNearest(-l.ux(), 0, -l.uz()), 2), "Batedor da caravana", TAG_BATEDOR);
			fixo(level, soc, l.miranteChegada(), "Vigia do Mirante", TAG_VIGIA);
		}
		if (ObrasUmbral2.concluida(level, ObrasUmbral2.HOSPITAL)) {
			if (soc != null) {
				fixo(level, soc, Hospital.ponto(level, "recepcao").east(), "Recepção — Vigilância", "umb2_recepcao");
				fixo(level, soc, Hospital.ponto(level, "conversa").south(), "Médico — equipe hospitalar", "umb2_medico");
				fixo(level, soc, Hospital.ponto(level, "lareira").north(2), "Enfermeiro — equipe de acolhimento", "umb2_enfermeiro");
			}
			if (sofredor != null) {
				fixo(level, sofredor, Hospital.ponto(level, "leito").east(2), "Convalescente", "umb2_convalescente");
				fixo(level, sofredor, Hospital.ponto(level, "leito").offset(22, 0, 6), "Convalescente", "umb2_convalescente2");
			}
		}
	}

	/** NPC de papel fixo (um só por papel, num raio de 6): equipe identificada, sem armas. */
	private static void fixo(ServerLevel level, EntityType<?> tipo, BlockPos pos, String nome, String papel) {
		if (pos == null || !level.isPositionEntityTicking(pos))
			return;
		if (!level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(6), e -> e.entityTags().contains(papel)).isEmpty())
			return;
		Entity e = ConstrucoesUmbral.colocar(level, tipo, pos, 180F);
		if (e == null)
			return;
		e.addTag(TAG_NPC);
		e.addTag(papel);
		if (papel.startsWith("umb2_") && !papel.equals(TAG_BATEDOR) && !papel.equals(TAG_VIGIA))
			e.addTag(TAG_HOSP);
		e.setCustomName(Component.literal(nome).withStyle(ChatFormatting.GREEN));
		e.setCustomNameVisible(true);
	}

	// ================================================================ Trilha das Lanternas Azuis (rota até o Desfiladeiro)

	/** Postes com lanterna azul a cada 48 blocos, da faixa 0 até o topo do Desfiladeiro (só chunks carregados). */
	static void marcos(ServerLevel level) {
		LayoutVale l = Regioes.layout(level);
		BlockPos ent = l.entrada();
		double dist = Math.sqrt((double) ent.getX() * ent.getX() + (double) ent.getZ() * ent.getZ());
		for (int k = 0; Regioes.RAIO_CAMPOS + k * 48 < dist - 20; k++) {
			String chave = "marco_" + k;
			if (RegistroUmbral2.temMundo(level, chave))
				continue;
			double f = (Regioes.RAIO_CAMPOS + k * 48) / dist;
			int x = (int) Math.round(ent.getX() * f) - 3, z = (int) Math.round(ent.getZ() * f);
			BlockPos base = new BlockPos(x, 0, z);
			if (!level.isLoaded(base))
				continue;
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
			BlockPos c = new BlockPos(x, Math.max(y, level.getSeaLevel()), z);
			ObrasUmbral2.set(level, c, Blocks.PACKED_MUD.defaultBlockState());
			ObrasUmbral2.set(level, c.above(), Blocks.DARK_OAK_FENCE.defaultBlockState());
			ObrasUmbral2.set(level, c.above(2), Blocks.DARK_OAK_FENCE.defaultBlockState());
			ObrasUmbral2.set(level, c.above(3), Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
			if (k == 0)
				ObrasUmbral2.executar(level, new ObrasUmbral2.Op(ObrasUmbral2.Tipo.PLACA, x + 1, c.getY() + 1, z, c.getY() + 1, PlanoVale.placaVirada(-ent.getX(), -ent.getZ()),
						new String[]{"Trilha das", "Lanternas Azuis", "→ Desfiladeiro", "(tema sensível)"}, ChatFormatting.AQUA));
			RegistroUmbral2.mundo(level, chave, 1L);
		}
	}

	static void esquecer(ServerPlayer p) {
		PAINEL_DICA.remove(p.getUUID());
		Necessidades.esquecer(p);
	}

	static void msg(ServerPlayer p, ChatFormatting cor, String texto) {
		p.sendSystemMessage(Component.literal(texto).withStyle(cor));
	}
}
