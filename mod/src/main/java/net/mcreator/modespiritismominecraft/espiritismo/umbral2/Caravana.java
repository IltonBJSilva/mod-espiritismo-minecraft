package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.animal.equine.Variant;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Resgates;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.ConstrucoesUmbral;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;

import java.util.List;

/**
 * Caravana de socorro do Vale [D←B Memórias de um Suicida, 1ª parte, caps. I–II: a caravana chega periodicamente,
 * uma voz chama pelo nome, carros brancos puxados por cavalos brancos, cruz azul-celeste no peito]. Ciclo
 * (GAMEPLAY §4.2): chega a cada {@link #CICLO} de jogo com alguém no Vale, fica {@link #PERMANENCIA}; sino e voz
 * {@link #ANUNCIO} antes. O jogador é SEMPRE elegível se aceitar (a saída não depende de pontuação, §26.3); o
 * critério "vibratório" da obra aparece só nos NPCs ("ainda dorme; virão por ele"). Recusa respeitada, sem
 * teleporte; a caravana volta no ciclo seguinte e o Mirante fica marcado.
 */
public final class Caravana {
	public static final int CICLO = 12 * 60 * 20;
	public static final int PERMANENCIA = 3 * 60 * 20;
	public static final int ANUNCIO = 60 * 20;
	public static final int TRANSICAO = 3 * 20;
	public static final String TAG = "umb2_caravana";

	// Level (RegistroUmbral2.MUNDO)
	static final String K_RESTANTE = "car_restante", K_PRESENTE_ATE = "car_presente_ate", K_CICLO = "car_ciclo", K_PARTIU = "car_partiu";
	// Jogador (RegistroUmbral2.DADOS)
	static final String K_OFERTA = "car_oferta_ciclo", K_EMBARQUE_EM = "car_embarque_em", K_RECUSAS = "car_recusas", K_RECUSA_INICIO = "car_recusa_inicio";

	/** Só para GameTests: chegada num ponto do próprio nível de teste (sem construir a Colônia). */
	public static BlockPos DESTINO_TESTE = null;

	private Caravana() {
	}

	/** Testes/administração: põe a caravana presente por {@code ticks} (0 = ausente) sem criar entidades. */
	public static void definirPresenca(ServerLevel level, int ticks) {
		RegistroUmbral2.mundo(level, K_PRESENTE_ATE, ticks);
	}

	/** Testes: define quanto falta para a próxima chegada. */
	public static void definirRestante(ServerLevel level, long ticks) {
		RegistroUmbral2.mundo(level, K_RESTANTE, ticks);
	}

	/** Um segundo do ciclo (público para os testes). */
	public static void segundo(ServerLevel level, List<ServerPlayer> noVale) {
		tickSegundo(level, noVale);
	}

	public static boolean presente(ServerLevel level) {
		return RegistroUmbral2.mundo(level, K_PRESENTE_ATE) > 0;
	}

	public static long ciclo(ServerLevel level) {
		return RegistroUmbral2.mundo(level, K_CICLO);
	}

	/** Ticks até a próxima chegada (contados só enquanto há alguém no Vale). */
	public static long restante(ServerLevel level) {
		return RegistroUmbral2.temMundo(level, K_RESTANTE) ? RegistroUmbral2.mundo(level, K_RESTANTE) : CICLO;
	}

	/** Um segundo do ciclo. {@code alguemNoVale}: o relógio só anda com jogadores no Vale/Desfiladeiro. */
	static void tickSegundo(ServerLevel level, List<ServerPlayer> noVale) {
		if (presente(level)) {
			long ate = RegistroUmbral2.mundo(level, K_PRESENTE_ATE) - 20;
			if (ate <= 0)
				partir(level, noVale);
			else
				RegistroUmbral2.mundo(level, K_PRESENTE_ATE, ate);
			return;
		}
		if (noVale.isEmpty())
			return;
		long r = restante(level) - 20;
		if (r == ANUNCIO)
			anunciar(level, noVale);
		if (r <= 0) {
			chegar(level, noVale);
			return;
		}
		RegistroUmbral2.mundo(level, K_RESTANTE, r);
	}

	static void anunciar(ServerLevel level, List<ServerPlayer> noVale) {
		for (ServerPlayer p : noVale) {
			level.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.AMBIENT, 0.6F, 0.8F);
			p.sendSystemMessage(Component.literal("(sino ao longe)").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			p.sendSystemMessage(Component.literal(TextosVale.VOZ_ANUNCIO).withStyle(ChatFormatting.AQUA));
		}
	}

	/** A caravana chega à Praça do Embarque. Público para os testes e para o comando de administrador. */
	public static void chegar(ServerLevel level, List<ServerPlayer> noVale) {
		long ciclo = ciclo(level) + 1;
		RegistroUmbral2.mundo(level, K_CICLO, ciclo);
		RegistroUmbral2.mundo(level, K_PRESENTE_ATE, PERMANENCIA);
		RegistroUmbral2.mundo(level, K_RESTANTE, CICLO);
		LayoutVale l = Regioes.layout(level);
		BlockPos praca = l.praca();
		if (level.isPositionEntityTicking(praca)) {
			ValeSombras.removerPresencas(level);
			criarComboio(level, praca);
			ValeSombras.embarcarAssistidos(level, noVale);
		}
		for (ServerPlayer p : noVale)
			oferecer(p);
	}

	private static void criarComboio(ServerLevel level, BlockPos praca) {
		removerComboio(level);
		EntityType<?> soc = ConstrucoesUmbral.tipo("socorrista");
		String[] nomes = {"Legião — enfermeira da caravana", "Legião — maqueiro"};
		for (int k = 0; k < 2 && soc != null; k++) {
			Entity e = ConstrucoesUmbral.colocar(level, soc, praca.offset(k * 2 - 1, 0, 2), 180F);
			if (e != null) {
				e.addTag(TAG);
				e.addTag(ValeSombras.TAG_NPC);
				e.setCustomName(Component.literal(nomes[k]).withStyle(ChatFormatting.GREEN));
				e.setCustomNameVisible(true);
			}
		}
		for (int k = 0; k < 2; k++) {
			Horse cavalo = EntityType.HORSE.create(level, EntitySpawnReason.EVENT);
			if (cavalo == null)
				continue;
			cavalo.snapTo(praca.getX() + 0.5 + (k * 2 - 1) * 1.5, praca.getY(), praca.getZ() - 2.5, 0F, 0F);
			cavalo.setComponent(DataComponents.HORSE_VARIANT, Variant.WHITE);
			cavalo.setNoAi(true);
			cavalo.setInvulnerable(true);
			cavalo.setSilent(true);
			cavalo.setPersistenceRequired();
			cavalo.addTag(TAG);
			cavalo.addTag(ValeSombras.TAG_NPC);
			level.addFreshEntity(cavalo);
		}
	}

	static void removerComboio(ServerLevel level) {
		LayoutVale l = Regioes.layout(level);
		BlockPos praca = l.praca();
		for (Entity e : level.getEntitiesOfClass(Entity.class, new AABB(praca).inflate(48), e -> e.entityTags().contains(TAG)))
			e.discard();
	}

	static void partir(ServerLevel level, List<ServerPlayer> noVale) {
		RegistroUmbral2.mundo(level, K_PRESENTE_ATE, 0);
		RegistroUmbral2.mundo(level, K_PARTIU, level.getGameTime());
		removerComboio(level);
		LayoutVale l = Regioes.layout(level);
		for (ServerPlayer p : noVale) {
			if (RegistroUmbral2.dado(p, K_EMBARQUE_EM) > 0)
				continue;
			p.sendSystemMessage(Component.literal(TextosVale.CARAVANA_PARTIU).withStyle(ChatFormatting.GRAY));
			Objetivo.definir(p, l.mirante());
		}
	}

	// ================================================================ Jogador

	/** Oferta (uma por ciclo; sem spam). Só a quem pode ver o conteúdo do Vale. */
	public static void oferecer(ServerPlayer p) {
		ServerLevel level = (ServerLevel) p.level();
		if (!ValeSombras.podeDescer(p) || RegistroUmbral2.dado(p, K_EMBARQUE_EM) > 0)
			return;
		RegistroUmbral2.dado(p, K_OFERTA, ciclo(level));
		p.sendSystemMessage(Component.literal(TextosVale.CARAVANA_CHEGOU).withStyle(ChatFormatting.WHITE));
		p.sendSystemMessage(Component.literal(TextosVale.CARAVANA_OFERTA).withStyle(ChatFormatting.GREEN));
		MutableComponent linha = Component.literal("Escolha: ").withStyle(ChatFormatting.GRAY);
		linha.append(botao("[Embarcar]", "/espiritismo_vale embarcar", "Seguir com a caravana até a Colônia de Recuperação", ChatFormatting.GREEN)).append(" ");
		linha.append(botao("[Ainda não]", "/espiritismo_vale recusar", "Sua escolha é respeitada. A caravana volta.", ChatFormatting.YELLOW));
		p.sendSystemMessage(linha);
	}

	static Component botao(String texto, String comando, String dica, ChatFormatting cor) {
		return Component.literal(texto).withStyle(Style.EMPTY.withColor(cor).withClickEvent(new ClickEvent.RunCommand(comando)).withHoverEvent(new HoverEvent.ShowText(Component.literal(dica))));
	}

	/** Pode embarcar agora? (caravana presente, Vale permitido, sem embarque em curso). Regra para os testes. */
	public static boolean podeEmbarcar(ServerPlayer p) {
		return presente((ServerLevel) p.level()) && ValeSombras.podeDescer(p) && RegistroUmbral2.dado(p, K_EMBARQUE_EM) == 0;
	}

	/** Aceitou embarcar: transição de {@link #TRANSICAO} ticks (persianas fechadas) e chegada à Colônia. */
	public static boolean embarcar(ServerPlayer p) {
		if (!podeEmbarcar(p)) {
			if (!presente((ServerLevel) p.level()))
				p.sendSystemMessage(Component.literal("A caravana não está na praça agora. Ela volta — e o Mirante está sempre aberto.").withStyle(ChatFormatting.GRAY));
			return false;
		}
		LayoutVale l = Regioes.layout((ServerLevel) p.level());
		if (p.blockPosition().distSqr(l.praca()) > 14 * 14)
			p.sendSystemMessage(Component.literal(TextosVale.CARAVANA_BUSCA).withStyle(ChatFormatting.GREEN));
		Resgates.cancelar(p, 0);
		if (!Estados.podeSocorrer(p))
			Estados.transicionar(p, EstadoEspiritual.EM_RESGATE, "embarcou na caravana do Vale");
		RegistroUmbral2.dado(p, K_EMBARQUE_EM, p.level().getGameTime() + TRANSICAO);
		PacotesUmbral2.enviar(p, new PacotesUmbral2.Comboio());
		if (ValeSombras.missao(p) == ValeSombras.MISSAO_PRACA)
			ValeSombras.missao(p, ValeSombras.MISSAO_EMBARCOU);
		return true;
	}

	/** Recusou: respeitado, sem teleporte e sem perda de moralidade; o Mirante fica marcado. */
	public static void recusar(ServerPlayer p) {
		long agora = p.level().getGameTime();
		if (agora - RegistroUmbral2.dado(p, K_RECUSA_INICIO) > 30 * 60 * 20) {
			RegistroUmbral2.dado(p, K_RECUSA_INICIO, agora);
			RegistroUmbral2.dado(p, K_RECUSAS, 0);
		}
		RegistroUmbral2.dado(p, K_RECUSAS, RegistroUmbral2.dado(p, K_RECUSAS) + 1);
		p.sendSystemMessage(Component.literal(TextosVale.CARAVANA_RECUSA).withStyle(ChatFormatting.GREEN));
		Objetivo.definir(p, Regioes.layout((ServerLevel) p.level()).mirante());
	}

	/** Recusas na janela de 30 min (doc TESTES R3: sem perseguição; só registra). */
	public static int recusas(ServerPlayer p) {
		return (int) RegistroUmbral2.dado(p, K_RECUSAS);
	}

	/** Chamado a cada segundo: conclui o embarque quando a transição termina. */
	static void tickJogador(ServerPlayer p) {
		long em = RegistroUmbral2.dado(p, K_EMBARQUE_EM);
		if (em > 0 && p.level().getGameTime() >= em)
			concluirEmbarque(p);
	}

	/** Chegada à Colônia (também após reconexão no meio da transição: nunca no void, sempre chão firme). */
	public static void concluirEmbarque(ServerPlayer p) {
		RegistroUmbral2.dado(p, K_EMBARQUE_EM, 0);
		if (DESTINO_TESTE != null) {
			Planos.teleportar(p, (ServerLevel) p.level(), DESTINO_TESTE);
			Hospital.chegou(p);
			return;
		}
		ServerLevel destino = p.level().getServer().getLevel(Planos.UMBRAL);
		if (destino == null)
			destino = (ServerLevel) p.level(); // GameTests: o servidor de teste não carrega a dimensão
		LayoutVale l = Regioes.layout(destino);
		BlockPos chegada = l.hospitalChegada();
		destino.getChunk(chegada.getX() >> 4, chegada.getZ() >> 4); // um único chunk, para o chão firme imediato
		for (ObrasUmbral2.Op op : PlanoHospital.chegadaImediata(l))
			ObrasUmbral2.executar(destino, op);
		ValeSombras.garantirObras(destino);
		Planos.teleportar(p, destino, chegada);
		Hospital.chegou(p);
	}
}
