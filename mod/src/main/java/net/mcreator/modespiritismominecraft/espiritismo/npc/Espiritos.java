package net.mcreator.modespiritismominecraft.espiritismo.npc;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Pensamentos;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Sinais;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;

import javax.annotation.Nullable;

import java.util.List;

import static net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity.Tipo;

/**
 * Aparições de Espíritos (mentor, obsessor, zombeteiro) e o esclarecimento pela prece.
 * Nada aqui é spawn natural: tudo é controlado por jogador, com recargas longas.
 */
public final class Espiritos {
	/** Moralidade mínima para o mentor aparecer. */
	public static final int MORAL_MENTOR = 70;
	/** Moralidade máxima para atrair obsessores. */
	public static final int MORAL_OBSESSOR = 30;
	/** Moralidade a partir da qual zombeteiros já não se aproximam (afinidade). */
	public static final int MORAL_ZOMBETEIRO = 70;

	public static final int RECARGA_MENTOR = 24000; // 20 min
	public static final int RECARGA_OBSESSOR = 6000; // 5 min
	public static final int RECARGA_ZOMBETEIRO = 18000; // 15 min

	private Espiritos() {
	}

	/** Cria um Espírito na posição. {@code alvo} = jogador acompanhado (ou null); {@code vida} em ticks (-1 = permanente). */
	@Nullable
	public static EspiritoEntity criar(ServerLevel level, Tipo tipo, Vec3 pos, @Nullable Player alvo, int vida) {
		EspiritoEntity e = RegistroNpc.ESPIRITOS.get(tipo).get().create(level, EntitySpawnReason.EVENT);
		if (e == null)
			return null;
		e.snapTo(pos.x, pos.y, pos.z, alvo == null ? 0 : alvo.getYRot() + 180, 0);
		e.acompanhar(alvo, vida);
		level.addFreshEntity(e);
		return e;
	}

	/** Posição ao redor do jogador, a {@code dist} blocos. */
	private static Vec3 aoRedor(Player p, double dist) {
		double ang = p.getRandom().nextDouble() * Math.PI * 2;
		return new Vec3(p.getX() + Math.cos(ang) * dist, p.getY() + 0.3, p.getZ() + Math.sin(ang) * dist);
	}

	// ---------------------------------------------------------------- Esclarecimento

	/**
	 * Esclarece um Espírito (prece, Evangelização, doutrinação): o obsessor vira Espírito sofredor e um socorrista
	 * vem buscá-lo; o zombeteiro desiste e vai embora; o sofredor é amparado por um socorrista.
	 *
	 * @return true se havia algo a esclarecer
	 */
	public static boolean esclarecer(Entity espirito, @Nullable Player quem) {
		if (!(espirito instanceof EspiritoEntity e) || !e.isAlive() || !(e.level() instanceof ServerLevel level))
			return false;
		// "Paciente não ajuda paciente": amparar um sofredor exige estar bem.
		if (quem != null && e.tipo() == EspiritoEntity.Tipo.SOFREDOR && !net.mcreator.modespiritismominecraft.espiritismo.estado.Estados.podeSocorrer(quem)) {
			if (Falas.identifica(quem, e))
				quem.sendSystemMessage(net.minecraft.network.chat.Component.literal(net.mcreator.modespiritismominecraft.espiritismo.estado.Estados.MSG_PRECISA_CUIDADO).withStyle(net.minecraft.ChatFormatting.AQUA));
			return false;
		}
		switch (e.tipo()) {
			case OBSESSOR -> {
				EspiritoEntity sofredor = criar(level, Tipo.SOFREDOR, e.position(), null, -1);
				boolean sabe = quem != null && Falas.identifica(quem, e);
				Sinais.luz(e, ParticleTypes.LARGE_SMOKE, 15, 0.3, 0.6, 0.3, 0.02);
				e.discard();
				if (sofredor == null)
					return false;
				sofredor.iniciarResgate();
				if (sabe) {
					Falas.falarEspirito(quem, sofredor, Tipo.SOFREDOR, "Eu só lhe quis mal, e você ficou para me ouvir... Estou tão cansado.");
					Falas.narrar(quem, "Ouvido com paciência, ele reconhece o próprio sofrimento. Ele também é um irmão que precisa de ajuda, e um socorrista vem buscá-lo.");
				}
				bem(quem, sabe, 5, "Ajudou um obsessor a se esclarecer");
				return true;
			}
			case ZOMBETEIRO -> {
				boolean sabe = quem != null && Falas.identifica(quem, e);
				if (sabe)
					Falas.falarEspirito(quem, e, Tipo.ZOMBETEIRO, "Está bem, está bem! Já entendi... vou procurar algo útil para fazer.");
				bem(quem, sabe, 2, "Respondeu à zombaria com uma prece");
				e.sumir(level);
				return true;
			}
			case SOFREDOR -> {
				if (e.emResgate())
					return false;
				e.iniciarResgate();
				boolean sabe = quem != null && Falas.identifica(quem, e);
				if (sabe)
					Falas.falarEspirito(quem, e, Tipo.SOFREDOR, "Que alívio... sinto um calor bom. Obrigado...");
				bem(quem, sabe, 3, "Orou por um Espírito sofredor");
				return true;
			}
			default -> {
				return false;
			}
		}
	}

	/** O bem feito a um Espírito conta do mesmo jeito. Quem não o percebe não fica sabendo: vale como caridade discreta. */
	private static void bem(@Nullable Player quem, boolean sabe, int quanto, String motivo) {
		if (quem == null)
			return;
		if (sabe)
			Moralidade.ganhoRotina(quem, quanto, motivo);
		else
			Moralidade.caridadeOculta(quem, quanto);
	}

	/** Conversas necessárias depois que a prece abre a porta. */
	static final int CONFIANCA_PLENA = 3;
	/** Tempo para o obsessor pensar entre uma conversa e outra. */
	static final int PAUSA_CONVERSA = 160;

	/**
	 * A prece e a palavra amiga chegam até o Espírito. Com o obsessor elas só abrem a conversa: esclarecer pede também
	 * paciência, diálogo e mudança de quem sofre a influência (LM, cap. XXIII, itens 249 a 254). Para quem não o percebe, orar
	 * outras vezes e mudar a própria vida fazem o mesmo caminho, sem que a pessoa saiba.
	 *
	 * @return true se o Espírito foi tocado
	 */
	public static boolean aproximar(Entity espirito, Player quem) {
		if (!(espirito instanceof EspiritoEntity e) || e.tipo() != Tipo.OBSESSOR)
			return esclarecer(espirito, quem);
		if (!e.isAlive() || !(e.level() instanceof ServerLevel))
			return false;
		if (e.confianca() == 0) {
			e.confianca(1);
			e.expirarEm(12000);
			e.prolongar(12000);
			if (Falas.identifica(quem, e)) {
				Falas.falarEspirito(quem, e, Tipo.OBSESSOR, "Você... ora por mim? Ninguém faz isso. O que quer comigo?");
				Falas.narrar(quem, "A prece abriu uma porta, e ele parou de perturbar. " + (Mediunidade.ve(quem, e) ? "Agora chegue perto e converse (botão direito)" : "Agora chegue perto, agache e escute em silêncio")
						+ ": escutar com paciência também é caridade.");
			}
		} else if (Falas.identifica(quem, e))
			Falas.narrar(quem, "A prece o acalma. O que ele precisa agora é ser ouvido: " + (Mediunidade.ve(quem, e) ? "converse com ele (botão direito)." : "agache perto da voz e escute em silêncio."));
		else
			dialogar(quem, e);
		return true;
	}

	/** Diálogo com o obsessor já tocado pela prece. Só se esclarece quem é ouvido, e o jogador também precisa mudar. */
	static void dialogar(Player p, EspiritoEntity e) {
		long agora = e.level().getGameTime();
		boolean sabe = Falas.identifica(p, e);
		if (agora < e.proximaConversa()) {
			if (sabe)
				Falas.narrar(p, "Ele está em silêncio, pensando no que ouviu. Dê um tempo a ele.");
			return;
		}
		e.proximaConversa(agora + PAUSA_CONVERSA);
		if (e.confianca() == 1) {
			e.confianca(2);
			if (sabe) {
				Falas.falarEspirito(p, e, Tipo.OBSESSOR, "Fui ferido há muito tempo. A raiva foi tudo o que me sobrou, e eu a joguei em você.");
				Falas.narrar(p, "Você escuta sem discutir e sem acusar. Espere um pouco e volte a conversar.");
			}
			return;
		}
		if (Moralidade.get(p) <= MORAL_OBSESSOR) {
			if (sabe) {
				Falas.falarEspirito(p, e, Tipo.OBSESSOR, "Você fala de paz, mas a sua vida ainda se parece com a minha...");
				Falas.narrar(p, "Ele só acredita no exemplo. Pratique o bem até sua moralidade passar de " + MORAL_OBSESSOR + " e volte a falar com ele.");
			}
			return;
		}
		e.confianca(CONFIANCA_PLENA);
		esclarecer(e, p);
	}

	// ---------------------------------------------------------------- Aparições (chamado a cada tick do jogador)

	public static void tickJogador(Player p) {
		if (!(p.level() instanceof ServerLevel level) || p.isSpectator() || !p.isAlive() || level.dimension() != Level.OVERWORLD)
			return;
		if ((p.tickCount + p.getId()) % 100 != 0)
			return;
		int moral = Moralidade.get(p);
		var r = p.getRandom();
		boolean escuro = level.isDarkOutside();

		if (moral >= MORAL_MENTOR) {
			boolean vidaBaixa = p.getHealth() <= p.getMaxHealth() * 0.4F;
			boolean sozinho = escuro && level.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(32), o -> o != p).isEmpty();
			if ((vidaBaixa && r.nextInt(2) == 0 || sozinho && r.nextInt(40) == 0) && semEspirito(level, p, Tipo.MENTOR) && Moralidade.pronto(p, "npc_mentor", RECARGA_MENTOR))
				mentor(level, p, vidaBaixa ? 0 : 3);
		}
		if (moral <= MORAL_OBSESSOR && escuro && r.nextInt(12) == 0 && semEspirito(level, p, Tipo.OBSESSOR) && Moralidade.pronto(p, "npc_obsessor", RECARGA_OBSESSOR)) {
			criar(level, Tipo.OBSESSOR, aoRedor(p, 8), p, 6000);
		}
		if (moral < MORAL_ZOMBETEIRO && r.nextInt(80) == 0 && semEspirito(level, p, Tipo.ZOMBETEIRO) && Moralidade.pronto(p, "npc_zombeteiro", RECARGA_ZOMBETEIRO)) {
			EspiritoEntity z = criar(level, Tipo.ZOMBETEIRO, aoRedor(p, 5), p, 2400);
			if (z != null)
				Falas.falarEspirito(p, z, Tipo.ZOMBETEIRO, "Hihihi! Olá, olá! Tenho tanta coisa para lhe contar...");
		}
	}

	/** Mentor ao ler uma obra (chamado pelo evento de usar item). Raro e com a mesma recarga longa. */
	public static void aoLer(Player p) {
		if (!(p.level() instanceof ServerLevel level) || Moralidade.get(p) < MORAL_MENTOR || p.getRandom().nextInt(6) != 0)
			return;
		if (semEspirito(level, p, Tipo.MENTOR) && Moralidade.pronto(p, "npc_mentor", RECARGA_MENTOR))
			mentor(level, p, 4);
	}

	private static boolean semEspirito(ServerLevel level, Player p, Tipo tipo) {
		return level.getEntitiesOfClass(EspiritoEntity.class, p.getBoundingBox().inflate(48), e -> e.tipo() == tipo && p.getUUID().equals(e.alvo())).isEmpty();
	}

	/**
	 * O Espírito protetor se aproxima por ~30 s, com uma orientação e um pouco de ânimo. Só o percebe quem tem a faculdade
	 * para isso: os outros, no máximo, terão um bom pensamento mais tarde.
	 */
	@Nullable
	public static EspiritoEntity mentor(ServerLevel level, Player p, int fala) {
		EspiritoEntity m = criar(level, Tipo.MENTOR, aoRedor(p, EspiritoEntity.DISTANCIA_RESPEITOSA + 0.5), p, 600);
		if (m == null)
			return null;
		Sinais.luz(m, ParticleTypes.END_ROD, 30, 0.3, 0.8, 0.3, 0.02);
		Sinais.som(m, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1F, 1.4F);
		String texto = fala >= 0 && fala < Falas.MENTOR.size() ? Falas.MENTOR.get(fala) : Falas.aleatorio(Falas.MENTOR, p.getRandom());
		Falas.falarEspirito(p, m, Tipo.MENTOR, texto);
		if (Mediunidade.emEspirito(p))
			p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
		else
			Moralidade.alterarEnergia(p, 5); // sem ícone nem brilho: só um pouco mais de ânimo
		return m;
	}

	// ---------------------------------------------------------------- Comportamentos

	/**
	 * Obsessor: tenta puxar os pensamentos para baixo e cansa um pouco; vai embora de dia ou se a pessoa elevar os
	 * pensamentos. Só quem ouve Espíritos escuta o que ele diz.
	 */
	static void tickObsessor(EspiritoEntity e, ServerLevel level, Player p) {
		if (e.confianca() > 0)
			return; // tocado pela prece: espera a conversa e já não perturba
		if (level.isBrightOutside() && level.dimension() == Level.OVERWORLD || Moralidade.get(p) > 50) {
			if (Falas.identifica(p, e))
				p.sendOverlayMessage(Component.literal("Ele se afasta, sem afinidade com seus pensamentos.").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
			e.sumir(level);
			return;
		}
		if ((e.tickCount + e.getId()) % 200 != 0)
			return;
		if (Mediunidade.ouve(p, e))
			p.sendOverlayMessage(Component.literal(Falas.aleatorio(Falas.OBSESSOR_SUSSURROS, e.getRandom())).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
		if (!Mediunidade.emEspirito(p)) {
			Pensamentos.influenciar(p, Pensamentos.Rumo.MAU);
			if (e.getRandom().nextInt(3) == 0) {
				Moralidade.alterarEnergia(p, -3);
				Perturbacao.agravar(p, 1, 15);
			}
		} else if (e.getRandom().nextInt(3) == 0)
			p.addEffect(e.getRandom().nextBoolean() ? new MobEffectInstance(MobEffects.SLOWNESS, 100, 0) : new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
	}

	private static final List<SoundEvent> SUSTOS = List.of(SoundEvents.CREEPER_PRIMED, SoundEvents.GHAST_AMBIENT, SoundEvents.VEX_AMBIENT, SoundEvents.WITCH_CELEBRATE);

	/** Zombeteiro: falsas dicas e sustos para quem o ouve. Nos outros, só ideias bobas que parecem próprias. */
	static void tickZombeteiro(EspiritoEntity e, ServerLevel level, Player p) {
		if ((e.tickCount + e.getId()) % 160 != 0)
			return;
		var r = e.getRandom();
		if (r.nextInt(3) == 0)
			Sinais.som(e, SUSTOS.get(r.nextInt(SUSTOS.size())), SoundSource.NEUTRAL, 0.8F, 1.0F);
		else
			Falas.falarEspirito(p, e, Tipo.ZOMBETEIRO, Falas.aleatorio(Falas.ZOMBETEIRO_DICAS, r));
	}
}
