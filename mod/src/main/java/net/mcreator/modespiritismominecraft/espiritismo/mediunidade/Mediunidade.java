package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.ClasseEspiritual;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import javax.annotation.Nullable;

import java.util.Set;
import java.util.Map;
import java.util.EnumSet;

/**
 * CONTRATO da área "mediunidade" (CONTRATO3): quem vê, ouve ou sente os Espíritos.
 * <p>
 * Regras (PROMPT V3 §8):
 * <ul>
 * <li>Mediunidade é FACULDADE, não prêmio moral nem prova de evolução: não depende da moralidade.</li>
 * <li>Classe ≠ faculdade: a classe "Médium" é uma função de trabalho (estudo e serviço na reunião mediúnica); ela
 * EDUCA a faculdade que o jogador já tem (+desenvolvimento efetivo), mas não cria vidência em quem não a tem
 * (LM, 2ª parte, cap. XVII).</li>
 * <li>No plano espiritual (desencarnado ou desdobrado no sono) todos percebem os Espíritos: são da mesma natureza.</li>
 * <li>Encarnado: só quem tem vidência VÊ (dentro do alcance); audiência OUVE; intuição/sensibilidade PRESSENTEM.</li>
 * <li>O servidor é a autoridade: interações com um Espírito exigem percebê-lo; o cliente só decide o que desenhar.</li>
 * </ul>
 * Estes métodos funcionam no servidor e no cliente do PRÓPRIO jogador (os dados são sincronizados só com o dono).
 */
public final class Mediunidade {
	private Mediunidade() {
	}

	/** O que um jogador percebe de um Espírito. Ordem crescente de detalhe. */
	public enum Percepcao {
		NENHUMA, PRESSENTE, OUVE, VE
	}

	/** Bônus de desenvolvimento efetivo da classe Médium (educação da faculdade pelo estudo e pela disciplina). */
	public static final int BONUS_CLASSE_MEDIUM = 20;
	/** Ganho máximo de desenvolvimento por dia de jogo (exercício lento e disciplinado). */
	public static final int TETO_DESENVOLVIMENTO_DIA = 3;

	// ================================================================ Dados

	public static Set<Faculdade> faculdades(Player player) {
		return Faculdade.deMascara(player.getData(RegistroMediunidade.FACULDADES));
	}

	public static boolean tem(Player player, Faculdade f) {
		return (player.getData(RegistroMediunidade.FACULDADES) & f.bit()) != 0;
	}

	/** Perfil de nascimento, ou null se ainda não foi definido. */
	@Nullable
	public static PerfilMediunico perfil(Player player) {
		return PerfilMediunico.porIndice(player.getData(RegistroMediunidade.PERFIL));
	}

	public static boolean perfilDefinido(Player player) {
		return perfil(player) != null;
	}

	public static int desenvolvimento(Player player) {
		return player.getData(RegistroMediunidade.DESENVOLVIMENTO);
	}

	/** Desenvolvimento considerado no alcance: o próprio + o da classe Médium (educação da faculdade). */
	public static int desenvolvimentoEfetivo(Player player) {
		int d = desenvolvimento(player);
		if (Moralidade.classe(player) == ClasseEspiritual.MEDIUM)
			d += BONUS_CLASSE_MEDIUM;
		return Math.clamp(d, 0, 100);
	}

	public static Aparencia aparencia(Entity e) {
		return Aparencia.porIndice(e.getData(RegistroMediunidade.APARENCIA));
	}

	// ================================================================ Percepção

	/**
	 * Gancho do cliente: o jogador LOCAL percebe a entidade? Definido por {@code mediunidade.client.ClienteMediunidade};
	 * no servidor dedicado fica sempre verdadeiro (e nunca é consultado).
	 */
	public static volatile java.util.function.Predicate<Entity> PERCEBIDO_LOCALMENTE = e -> true;

	/** Se a entidade é um Espírito desencarnado sujeito às regras de percepção. */
	public static boolean ehEspirito(@Nullable Entity e) {
		return e instanceof EspiritoEntity || e instanceof net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity f && f.espirito();
	}

	/** Regra pura de percepção (testável sem mundo). */
	public static Percepcao percepcao(Set<Faculdade> fs, int desenvolvimento, boolean planoEspiritual, boolean manifesto, double distancia) {
		if (planoEspiritual || manifesto)
			return Percepcao.VE;
		if (fs.contains(Faculdade.VIDENCIA) && distancia <= Faculdade.VIDENCIA.alcance(desenvolvimento))
			return Percepcao.VE;
		if (fs.contains(Faculdade.AUDIENCIA) && distancia <= Faculdade.AUDIENCIA.alcance(desenvolvimento))
			return Percepcao.OUVE;
		if (fs.contains(Faculdade.INTUICAO) && distancia <= Faculdade.INTUICAO.alcance(desenvolvimento)
				|| fs.contains(Faculdade.SENSIBILIDADE) && distancia <= Faculdade.SENSIBILIDADE.alcance(desenvolvimento))
			return Percepcao.PRESSENTE;
		return Percepcao.NENHUMA;
	}

	/** O que {@code quem} percebe de {@code e}. Entidades que não são Espíritos são sempre vistas. */
	public static Percepcao percepcao(@Nullable Player quem, @Nullable Entity e) {
		if (quem == null || e == null)
			return Percepcao.NENHUMA;
		if (!ehEspirito(e) || e == quem || quem.isSpectator() || quem.isCreative())
			return Percepcao.VE;
		boolean manifesto = e instanceof EspiritoEntity esp && esp.manifesto();
		return percepcao(faculdades(quem), desenvolvimentoEfetivo(quem), Estados.noPlanoEspiritual(quem), manifesto, Math.sqrt(quem.distanceToSqr(e)));
	}

	/** CONTRATO: {@code quem} VÊ a entidade? (Usado na renderização, na mira e nas interações.) */
	public static boolean percebe(@Nullable Player quem, @Nullable Entity e) {
		return percepcao(quem, e) == Percepcao.VE;
	}

	/** Nitidez visual (0–1): 1 no plano espiritual; para o vidente encarnado, diminui na borda do alcance. */
	public static float nitidez(Player quem, Entity e) {
		if (!ehEspirito(e) || quem.isCreative() || quem.isSpectator() || Estados.noPlanoEspiritual(quem) || e instanceof EspiritoEntity esp && esp.manifesto())
			return 1F;
		int alcance = Faculdade.VIDENCIA.alcance(desenvolvimentoEfetivo(quem));
		if (alcance <= 0)
			return 0F;
		double d = Math.sqrt(quem.distanceToSqr(e));
		return (float) Math.clamp(1.0 - (d - alcance * 0.6) / (alcance * 0.4), 0.25, 1.0);
	}

	// ================================================================ Perfil (nascimento)

	/** Semente do sorteio: jogador + mundo. Determinística (sair e entrar não muda nada). */
	public static long semente(ServerPlayer p) {
		long mundo = p.level().getServer() == null ? 0L : p.level().getServer().overworld().getSeed();
		return p.getUUID().getMostSignificantBits() ^ Long.rotateLeft(p.getUUID().getLeastSignificantBits(), 17) ^ mundo;
	}

	/**
	 * Define o perfil e as faculdades correspondentes. Sem {@code forcar}, só funciona uma vez (sem reroll).
	 * Faculdades obtidas depois por desenvolvimento narrativo (ex.: psicofonia) são preservadas.
	 */
	public static boolean definirPerfil(Player p, PerfilMediunico perfil, String motivo, boolean forcar) {
		if (p.level().isClientSide() || perfil == null || !forcar && perfilDefinido(p))
			return false;
		PerfilMediunico antigo = perfil(p);
		int mascara = p.getData(RegistroMediunidade.FACULDADES);
		if (antigo != null)
			mascara &= ~Faculdade.mascara(antigo.faculdades());
		mascara |= Faculdade.mascara(perfil.faculdades());
		p.setData(RegistroMediunidade.PERFIL, perfil.ordinal());
		p.setData(RegistroMediunidade.FACULDADES, mascara);
		ModEspiritismoMinecraftMod.LOGGER.debug("Mediunidade: {} perfil {} ({})", p.getName().getString(), perfil, motivo);
		return true;
	}

	/** Escolha vinda da tela (-1 = sorteio). Validada no servidor: uma vez só. */
	public static void escolherPerfil(ServerPlayer p, int opcao) {
		if (perfilDefinido(p)) {
			p.sendSystemMessage(Component.literal("Seu perfil de nascimento já foi definido. Faculdades não se trocam: elas se educam com estudo e disciplina.").withStyle(ChatFormatting.GRAY));
			return;
		}
		boolean sorteado = opcao < 0 || PerfilMediunico.porIndice(opcao) == null;
		PerfilMediunico perfil = sorteado ? PerfilMediunico.sortear(semente(p)) : PerfilMediunico.porIndice(opcao);
		if (!definirPerfil(p, perfil, sorteado ? "sorteio" : "escolha", false))
			return;
		explicar(p, perfil, sorteado);
	}

	static void explicar(Player p, PerfilMediunico perfil, boolean sorteado) {
		p.sendSystemMessage(Component.literal((sorteado ? "Sua jornada começa assim: " : "Você escolheu: ") + perfil.nome + ".").withStyle(ChatFormatting.AQUA));
		p.sendSystemMessage(Component.literal(perfil.descricao).withStyle(ChatFormatting.GRAY));
		p.sendSystemMessage(Component.literal("Mediunidade é faculdade, não certificado de superioridade: não mede a moral de ninguém e se educa com estudo, humildade e trabalho gratuito no bem (LM, 2ª parte, caps. XVII e XX).")
				.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
	}

	// ================================================================ Desenvolvimento

	/** Exercício disciplinado da faculdade (estudo, reunião séria). Teto diário. Devolve o ganho efetivo. */
	public static int desenvolver(Player p, int delta) {
		if (p.level().isClientSide() || delta <= 0 || faculdades(p).isEmpty())
			return 0;
		Map<String, Long> mapa = p.getData(Moralidade.RECARGAS);
		long dia = p.level().getGameTime() / 24000L;
		if (mapa.getOrDefault("med_dev_dia", -1L) != dia) {
			mapa.put("med_dev_dia", dia);
			mapa.put("med_dev_ganho", 0L);
		}
		long ganho = mapa.getOrDefault("med_dev_ganho", 0L);
		int efetivo = (int) Math.max(0, Math.min(delta, TETO_DESENVOLVIMENTO_DIA - ganho));
		int atual = desenvolvimento(p);
		efetivo = Math.min(efetivo, 100 - atual);
		if (efetivo <= 0)
			return 0;
		mapa.put("med_dev_ganho", ganho + efetivo);
		p.setData(RegistroMediunidade.DESENVOLVIMENTO, atual + efetivo);
		return efetivo;
	}

	/** Concede uma faculdade por desenvolvimento narrativo (ex.: psicofonia numa reunião séria). */
	public static void conceder(Player p, Faculdade f) {
		if (!p.level().isClientSide())
			p.setData(RegistroMediunidade.FACULDADES, p.getData(RegistroMediunidade.FACULDADES) | f.bit());
	}

	/** Texto de resumo para o comando/HUD. */
	public static String resumo(Player p) {
		PerfilMediunico perfil = perfil(p);
		Set<Faculdade> fs = faculdades(p);
		StringBuilder sb = new StringBuilder();
		sb.append("Perfil: ").append(perfil == null ? "ainda não definido" : perfil.nome);
		sb.append(" | Faculdades: ");
		if (fs.isEmpty())
			sb.append("nenhuma ostensiva");
		else {
			boolean primeira = true;
			for (Faculdade f : EnumSet.copyOf(fs)) {
				sb.append(primeira ? "" : ", ").append(f.nome);
				primeira = false;
			}
		}
		sb.append(" | Desenvolvimento: ").append(desenvolvimento(p));
		if (Moralidade.classe(p) == ClasseEspiritual.MEDIUM)
			sb.append(" (+").append(BONUS_CLASSE_MEDIUM).append(" pela classe Médium)");
		return sb.toString();
	}
}
