package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Catalogo;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.ProgressoBiblioteca;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Trilhas;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Resgates;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Dialogos;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.MoradorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.TipoNpc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Itens da área "narrativa" (PROMPT V3 §17). Todos têm uso real e nenhum é amuleto: são papel, pano, madeira e
 * corda. Nada aqui "protege", "cura" ou dá poder — descanso, leitura e música aliviam um pouco a perturbação porque
 * acalmam quem os usa, e isso é dito ao jogador (§17.6).
 */
public final class ItensNarrativa {
	private ItensNarrativa() {
	}

	/** Item que executa uma ação no servidor ao ser usado. */
	public static class ItemDeAcao extends Item {
		private final Consumer<ServerPlayer> acao;

		public ItemDeAcao(Item.Properties p, Consumer<ServerPlayer> acao) {
			super(p);
			this.acao = acao;
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer sp)
				acao.accept(sp);
			return InteractionResult.SUCCESS;
		}
	}

	private static void msg(Player p, ChatFormatting cor, String texto) {
		p.sendSystemMessage(Component.literal(texto).withStyle(cor));
	}

	private static boolean precisaDeAconchego(MoradorEntity m) {
		Perfil perfil = m.perfil();
		return perfil != null && (perfil.tipo() == TipoNpc.PACIENTE || perfil.tipo() == TipoNpc.RECEM_CHEGADO);
	}

	// ================================================================ Fichário de perguntas (§17.1)

	/** Todas as perguntas de quiz (obras e trilhas), em ordem estável. */
	public static List<Catalogo.Pergunta> perguntas() {
		List<Catalogo.Pergunta> l = new ArrayList<>();
		for (Catalogo.Obra o : Catalogo.OBRAS.values())
			l.addAll(o.quiz());
		for (Trilhas.Modulo m : Trilhas.MODULOS.values())
			if (m.pergunta() != null)
				l.add(m.pergunta());
		return l;
	}

	/** Índice de uma pergunta ainda não acertada (sorteada), ou de qualquer uma se o jogador já acertou todas; -1 se não há perguntas. */
	public static int sortearPergunta(Player p) {
		List<Catalogo.Pergunta> todas = perguntas();
		if (todas.isEmpty())
			return -1;
		ProgressoBiblioteca prog = BibliotecaApi.progresso(p);
		List<Integer> pendentes = new ArrayList<>();
		for (int i = 0; i < todas.size(); i++)
			if (!prog.acertou(todas.get(i).id()))
				pendentes.add(i);
		return pendentes.isEmpty() ? p.getRandom().nextInt(todas.size()) : pendentes.get(p.getRandom().nextInt(pendentes.size()));
	}

	/** Usar o fichário: tira uma ficha e mostra a pergunta com as opções clicáveis. */
	public static void fichario(ServerPlayer p) {
		if (!Moralidade.pronto(p, "fichario", 40))
			return;
		int i = sortearPergunta(p);
		if (i < 0)
			return;
		Catalogo.Pergunta q = perguntas().get(i);
		p.level().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1F, 1.2F);
		msg(p, ChatFormatting.GOLD, "✦ Ficha de estudo: " + q.enunciado());
		for (int n = 0; n < q.opcoes().size(); n++) {
			String comando = "/fichario responder " + i + " " + n;
			p.sendSystemMessage(Component.literal("  [" + (char) ('a' + n) + "] ").withStyle(ChatFormatting.GOLD).append(Component.literal(q.opcoes().get(n))
					.withStyle(s -> s.withColor(ChatFormatting.YELLOW).withClickEvent(new ClickEvent.RunCommand(comando)).withHoverEvent(new HoverEvent.ShowText(Component.literal("Clique para responder"))))));
		}
		msg(p, ChatFormatting.GRAY, "  (Opcional: errar não tira nada. Acertos contam como conhecimento, uma vez cada.)");
	}

	/** Resposta a uma ficha. Devolve true se acertou. */
	public static boolean responderFicha(Player p, int indice, int opcao) {
		List<Catalogo.Pergunta> todas = perguntas();
		if (indice < 0 || indice >= todas.size())
			return false;
		Catalogo.Pergunta q = todas.get(indice);
		if (opcao < 0 || opcao >= q.opcoes().size())
			return false;
		boolean certa = BibliotecaApi.responder(p, q.id(), opcao);
		msg(p, certa ? ChatFormatting.GREEN : ChatFormatting.YELLOW, (certa ? "Isso mesmo. " : "Não é bem isso. ") + q.explicacao() + " (" + q.referencia() + ")");
		return certa;
	}

	// ================================================================ Marcador de página (§17.1)

	/** Obra em que o jogador parou (tem marcador e ainda há seções por ler), ou null. */
	public static String obraEmLeitura(Player p) {
		ProgressoBiblioteca prog = BibliotecaApi.progresso(p);
		String melhor = null;
		for (String id : prog.marcadores().keySet()) {
			Catalogo.Obra o = Catalogo.get(id);
			if (o == null)
				continue;
			if (prog.lidasDa(id) < o.secoes().size())
				return id;
			melhor = id;
		}
		return melhor;
	}

	public static void marcador(ServerPlayer p) {
		String obra = obraEmLeitura(p);
		if (obra == null) {
			msg(p, ChatFormatting.GRAY, "O marcador ainda não está em nenhum livro. Escolha uma obra no catálogo: ele guardará onde você parou.");
			BibliotecaApi.abrirCatalogo(p);
		} else
			BibliotecaApi.abrir(p, obra);
	}

	// ================================================================ Cartão de acolhimento (§17.3 e §19.1)

	/** Serviço da rede de acolhimento indicado para o estado do jogador: [nome, local da colônia, explicação]. Regra pura. */
	public static String[] servicoIndicado(EstadoEspiritual e, boolean podeSocorrer) {
		return switch (e) {
			case RECEM_DESENCARNADO, EM_ACOLHIMENTO -> new String[]{"Recepção", "chegada", "Você acabou de chegar: procure os orientadores da recepção. Primeiro o acolhimento, depois as explicações."};
			case EM_TRATAMENTO, EM_RESGATE, NO_UMBRAL_PERTURBADO, ENCARNADO_PERTURBADO ->
				new String[]{"Repouso e atendimento", "hospital", "Agora é tempo de receber cuidado. No hospital há enfermeiros e leitos; ninguém vai apressar você."};
			case PRONTO_PARA_REENCARNAR, REENCARNANDO -> new String[]{"Orientação", "auxilio_entrada", "Antes de uma nova existência, converse com os orientadores do Ministério do Auxílio."};
			default -> podeSocorrer
					? new String[]{"Trabalho voluntário", "regeneracao", "Você está firme: há serviço no Ministério da Regeneração para quem quer ajudar. Estudo também é bem-vindo, na Biblioteca."}
					: new String[]{"Estudo", "biblioteca", "Enquanto se fortalece, a Biblioteca e a Escola estão abertas. Ajudar os outros vem depois de estar firme."};
		};
	}

	public static void cartao(ServerPlayer p) {
		if (!Moralidade.pronto(p, "cartao_acolhimento", 40))
			return;
		String[] s = servicoIndicado(Estados.get(p), Estados.podeSocorrer(p));
		msg(p, ChatFormatting.GOLD, "✦ Cartão de acolhimento — rede de serviços de Nosso Lar");
		msg(p, ChatFormatting.WHITE, "Recepção · Orientação · Repouso · Estudo · Atendimento · Trabalho voluntário · Reintegração. Tudo gratuito; este cartão não é pagamento nem passe.");
		msg(p, ChatFormatting.YELLOW, "Indicado para você agora: " + s[0] + ". " + s[2]);
		ServerLevel l = p.level();
		BlockPos pos = l.dimension() == Planos.NOSSO_LAR ? ColoniaApi.local(l, s[1]) : null;
		if (pos != null) {
			Objetivo.definir(p, pos);
			msg(p, ChatFormatting.AQUA, "Caminho" + Jornada.direcao(p, pos.getCenter()) + ": siga a seta no canto da tela.");
		} else if (l.dimension() != Planos.NOSSO_LAR)
			msg(p, ChatFormatting.GRAY, "Fora da colônia, quem acolhe é o Centro Espírita mais próximo (use a Bússola Espiritual) ou, no Umbral, o Posto de Socorro.");
	}

	// ================================================================ Manta de repouso (§17.3)

	public static class MantaItem extends Item {
		public static final int DURACAO = 80, RECARGA = 1200, ALIVIO = 6;

		public MantaItem(Item.Properties p) {
			super(p);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}

		@Override
		public int getUseDuration(ItemStack stack, LivingEntity user) {
			return DURACAO;
		}

		@Override
		public ItemUseAnimation getUseAnimation(ItemStack stack) {
			return ItemUseAnimation.BLOCK;
		}

		@Override
		public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
			if (entity instanceof ServerPlayer p)
				repousar(p);
			return stack;
		}

		/** Descansar um pouco: alivia a perturbação (com recarga). Não é poder da manta: é o descanso. */
		public static boolean repousar(Player p) {
			if (!Moralidade.pronto(p, "manta_repouso", RECARGA)) {
				p.sendOverlayMessage(Component.literal("Você já descansou há pouco. O repouso também tem o seu ritmo.").withStyle(ChatFormatting.GRAY));
				return false;
			}
			int antes = Perturbacao.get(p);
			Perturbacao.aliviar(p, ALIVIO);
			p.sendOverlayMessage(Component.literal(antes > 0 ? "Você se cobre e respira devagar. A mente sossega um pouco." : "Você descansa um instante, em paz.").withStyle(ChatFormatting.AQUA));
			if (Moralidade.pronto(p, "dica_manta", 24000 * 3))
				msg(p, ChatFormatting.GRAY, "Repousar não é perder tempo: quem cuida dos outros também precisa ser cuidado. (A manta é só uma manta; o que acalma é o descanso.)");
			return true;
		}

		/** Cobrir um morador em recuperação: gesto de cuidado, vedado a quem ainda precisa de cuidado. */
		@Override
		public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity alvo, InteractionHand hand) {
			if (!(alvo instanceof MoradorEntity m) || Historias.doPerfil(m.perfilId()) != null || !precisaDeAconchego(m))
				return InteractionResult.PASS;
			if (player.level().isClientSide())
				return InteractionResult.SUCCESS;
			if (!Estados.podeSocorrer(player)) {
				Dialogos.narrar(player, Estados.MSG_PRECISA_CUIDADO);
				return InteractionResult.SUCCESS;
			}
			Perfil perfil = m.perfil();
			if (Moralidade.pronto(player, "manta_cobrir", 2400)) {
				Dialogos.falar(player, perfil, "Obrigado. Estava com frio e não queria incomodar ninguém.");
				Moralidade.ganhoRotina(player, 1, "Cuidou de quem estava em recuperação");
			} else
				Dialogos.falar(player, perfil, "Estou bem agasalhado, obrigado. Fique um pouco, se quiser.");
			return InteractionResult.SUCCESS;
		}
	}

	// ================================================================ Livro de mensagens de consolo (§17.3)

	/** Mensagens ORIGINAIS do jogo (paráfrases com referência; nenhuma é citação). */
	public static final List<String> CONSOLO = List.of(
			"A morte do corpo não apaga quem somos: seguimos com o que aprendemos e com quem amamos. (LE, q. 149 a 153)",
			"Quem partiu antes de nós não se perdeu: os que se amam tornam a se encontrar. (LE, q. 934 a 936)",
			"Nenhum sofrimento é eterno; toda dor tem fim, e pode ensinar enquanto dura. (ESE, cap. V)",
			"A prece sincera consola quem ora e alcança aqueles por quem se ora. (ESE, cap. XXVII)",
			"Errar não condena para sempre: o arrependimento abre a porta, e a reparação a atravessa. (CI, 1ª parte, cap. VII)",
			"Ninguém está sozinho: há sempre alguém que vela por nós, mesmo quando não percebemos. (LE, q. 489 a 495)",
			"Perdoar alivia primeiro quem perdoa. (ESE, cap. X)",
			"Há muitas moradas na casa do Pai: a vida não termina onde a vista alcança. (ESE, cap. III)");

	public static class LivroConsoloItem extends Item {
		public LivroConsoloItem(Item.Properties p) {
			super(p);
		}

		public static String proximaMensagem(Player p) {
			int i = (int) ((DadosNarrativa.valor(p, "consolo_pagina", -1) + 1) % CONSOLO.size());
			DadosNarrativa.definir(p, "consolo_pagina", i);
			return CONSOLO.get(i);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer p && Moralidade.pronto(p, "consolo_ler", 40)) {
				level.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1F, 1F);
				msg(p, ChatFormatting.AQUA, "“" + proximaMensagem(p) + "”");
				if (Moralidade.pronto(p, "consolo_alivio", 2400))
					Perturbacao.aliviar(p, 4);
				if (Moralidade.pronto(p, "dica_consolo", 24000 * 3))
					msg(p, ChatFormatting.GRAY, "Mensagens escritas para o jogo, com a indicação de onde o tema é estudado. Clique num morador em recuperação para ler para ele.");
			}
			return InteractionResult.SUCCESS;
		}

		@Override
		public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity alvo, InteractionHand hand) {
			if (!(alvo instanceof MoradorEntity m) || Historias.doPerfil(m.perfilId()) != null || !precisaDeAconchego(m))
				return InteractionResult.PASS;
			if (player.level().isClientSide())
				return InteractionResult.SUCCESS;
			if (!Estados.podeSocorrer(player)) {
				Dialogos.narrar(player, Estados.MSG_PRECISA_CUIDADO);
				return InteractionResult.SUCCESS;
			}
			Dialogos.narrar(player, "Você lê em voz baixa: “" + proximaMensagem(player) + "”");
			if (Moralidade.pronto(player, "consolo_ler_para", 2400)) {
				Dialogos.falar(player, m.perfil(), "Leia mais uma vez, por favor... Obrigado. Hoje vou dormir pensando nisso.");
				Moralidade.ganhoRotina(player, 1, "Leu uma mensagem de consolo a quem sofria");
			} else
				Dialogos.falar(player, m.perfil(), "Bonito. Vou guardar essa também.");
			return InteractionResult.SUCCESS;
		}
	}

	// ================================================================ Violão (§17.5)

	/** Tema da "Ode à Alegria" (Beethoven, 9ª Sinfonia, 1824 — domínio público), em notas de bloco musical (0 = fá sustenido). */
	public static final int[] MELODIA = {10, 10, 11, 13, 13, 11, 10, 8, 6, 6, 8, 10, 10, 8, 8};

	public static void violao(ServerPlayer p) {
		if (!Moralidade.pronto(p, "violao", MELODIA.length * 5 + 20)) {
			p.sendOverlayMessage(Component.literal("Deixe a última nota terminar de soar.").withStyle(ChatFormatting.GRAY));
			return;
		}
		ServerLevel l = p.level();
		for (int i = 0; i < MELODIA.length; i++) {
			float tom = (float) Math.pow(2, (MELODIA[i] - 12) / 12.0);
			ModEspiritismoMinecraftMod.queueServerWork(1 + i * 5, () -> {
				if (p.isAlive() && p.level() == l)
					l.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_GUITAR.value(), SoundSource.PLAYERS, 1.2F, tom);
			});
		}
		for (MoradorEntity m : l.getEntitiesOfClass(MoradorEntity.class, p.getBoundingBox().inflate(8))) {
			m.getNavigation().stop();
			m.getLookControl().setLookAt(p, 30F, 30F);
		}
		Agenda.Evento e = l.dimension() == Planos.NOSSO_LAR ? Agenda.atual(l.getOverworldClockTime()) : null;
		if (e != null && e.tipo() == Agenda.Tipo.MUSICA && DadosNarrativa.marcar(p, "agenda:tocou_musica")) {
			msg(p, ChatFormatting.GREEN, "O coro acompanha baixinho a sua melodia. Ninguém aplaude: ficam um momento em silêncio, e Noêmia agradece com um aceno.");
			Jornada.conquista(p, "musica_partilhada");
		} else
			p.sendOverlayMessage(Component.literal("♪ Ode à Alegria (Beethoven, 1824 — domínio público)").withStyle(ChatFormatting.AQUA));
		if (Moralidade.pronto(p, "violao_alivio", 2400))
			Perturbacao.aliviar(p, 3);
	}

	// ================================================================ Sinalizador de socorro (§17.3 e §19.9)

	/**
	 * Lanterna de sinalização para as equipes de socorro. No Umbral, pede ajuda pelo fluxo normal de resgate (com
	 * consentimento) e avisa os outros jogadores que estejam em condições de socorrer, com a direção.
	 *
	 * @return quantos jogadores foram avisados
	 */
	public static int sinalizar(ServerPlayer p) {
		ServerLevel l = p.level();
		if (l.dimension() != Planos.UMBRAL) {
			msg(p, ChatFormatting.GRAY, "A lanterna de sinalização serve nas regiões de sofrimento (Umbral), para as equipes de socorro acharem quem pede ajuda. Aqui não é preciso.");
			return 0;
		}
		if (!Moralidade.pronto(p, "sinalizador", 600)) {
			p.sendOverlayMessage(Component.literal("O sinal já foi visto. Aguarde.").withStyle(ChatFormatting.AQUA));
			return 0;
		}
		l.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.5F, 1.4F);
		l.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, p.getX(), p.getY() + 2.2, p.getZ(), 12, 0.2, 0.6, 0.2, 0.01);
		if (Resgates.precisaDeSocorro(p) && !Estados.podeSocorrer(p))
			Resgates.pedirAjuda(p);
		else
			msg(p, ChatFormatting.AQUA, "Você acende o sinal: quem estiver em serviço por perto saberá onde você está.");
		int avisados = 0;
		for (ServerPlayer o : l.players()) {
			if (o == p || o.distanceToSqr(p) > 256 * 256 || !Estados.podeSocorrer(o))
				continue;
			avisados++;
			o.sendSystemMessage(Component.literal("✦ Um sinal de socorro foi aceso" + Jornada.direcao(o, p.position()) + ". Quem puder, aproxime-se em paz: é pedido de ajuda, não alarme de combate.")
					.withStyle(ChatFormatting.GOLD));
		}
		if (avisados > 0)
			DadosNarrativa.marcar(p, "sinal:atendido");
		return avisados;
	}
}
