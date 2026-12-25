package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;

/**
 * API pública da área "populacao" para as outras áreas e o integrador.
 * <ul>
 * <li>{@link #colocarAmelie} — põe Amélie Boudet (uma só por nível) na casa de Kardec.</li>
 * <li>{@link #garantirPersonagem} — garante um personagem nomeado de Nosso Lar num ponto.</li>
 * <li>{@link #registrarLeitura} — para a área "biblioteca" avisar que o jogador leu uma obra (se tiver fluxo próprio).</li>
 * <li>{@link #ehMorador}, {@link #perfil}.</li>
 * </ul>
 */
public final class PopulacaoApi {
	private PopulacaoApi() {
	}

	/**
	 * Coloca Amélie Gabrielle Boudet em {@code pos} (ex.: dentro da estrutura {@code casa_kardec}). Idempotente: se ela já
	 * existe e está carregada neste nível, devolve a existente (sem duplicar); se a oficial registrada está descarregada
	 * noutro lugar, a nova passa a ser a oficial (a antiga é recusada quando o chunk dela carregar).
	 *
	 * @return a Amélie oficial carregada (ou null se não foi possível criá-la)
	 */
	@Nullable
	public static MoradorEntity colocarAmelie(ServerLevel level, BlockPos pos) {
		MoradorEntity existente = Povoamento.nomeado(level, Perfis.AMELIE);
		if (existente != null)
			return existente;
		Perfil p = Perfis.get(Perfis.AMELIE);
		MoradorEntity m = Povoamento.garantir(level, p, pos, RegistroPopulacao.AMELIE.get());
		if (m != null)
			m.setHomeTo(m.blockPosition(), 6);
		return m;
	}

	/** Garante o personagem nomeado {@code perfilId} (ver {@link Perfis}) perto de {@code pos}. */
	@Nullable
	public static MoradorEntity garantirPersonagem(ServerLevel level, String perfilId, BlockPos pos) {
		Perfil p = Perfis.get(perfilId);
		return p == null || !p.nomeado() ? null : Povoamento.garantir(level, p, pos);
	}

	/** Registra que o jogador leu a obra {@code obraId} (id do item, ex.: "o_livro_dos_espiritos"). */
	public static void registrarLeitura(Player player, String obraId) {
		if (player.level().isClientSide() || obraId == null || obraId.isEmpty())
			return;
		Memoria.marcar(player, "leu:" + obraId);
		JornadaRecemChegado.aoLer(player);
	}

	public static boolean leu(Player player, String obraId) {
		return Memoria.leu(player, obraId);
	}

	// ---------------------------------------------------------------- Passageiros (aeróbus) e aparência

	/**
	 * Um morador real para viajar no veículo. @param aparencia código para {@code Aparencia.ler} (cliente:
	 * {@code SkinsCompostas.textura}) @param postura sugestão de postura
	 */
	public record Passageiro(int indice, String nome, String aparencia, net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura postura) {
	}

	/**
	 * Escolhe um morador para ser passageiro e o tira de cena por {@code ticks} (nunca há dois corpos da mesma pessoa).
	 * Se houver alguém esperando na estação perto de {@code estacao}, é ele quem embarca (o corpo some). Ao descer,
	 * chame {@link #desembarcar}. Não carrega chunks nem cria entidades.
	 */
	public static Passageiro embarcar(ServerLevel level, BlockPos estacao, int ticks) {
		int indice = -1;
		double melhor = 14 * 14;
		for (MoradorEntity m : Povoamento.corpos()) {
			double d = m.level() == level && m.temporario() && m.rotina() != null && m.rotina().afazer() == Horario.Afazer.ESPERA ? m.blockPosition().distSqr(estacao) : melhor;
			if (d < melhor) {
				melhor = d;
				indice = m.indice();
			}
		}
		if (indice < 0) {
			indice = level.getRandom().nextInt(Censo.total());
			while (!Povoamento.livre(level, indice) || Censo.de(level).get(indice).grau == Grau.RECEM_CHEGADO)
				indice = (indice + 1) % Censo.total();
		}
		Povoamento.reservar(level, indice, ticks);
		Cidadao c = Censo.de(level).get(indice);
		return new Passageiro(indice, c.nome(), c.aparencia().codigo(), net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura.SENTADO);
	}

	/**
	 * Aparência (código de {@code Aparencia}) de um morador que não está em cena, reservado por {@code ticks} para que não
	 * surja andando na rua enquanto viaja. A reserva vence sozinha.
	 */
	public static String passageiroLivre(ServerLevel level, net.minecraft.util.RandomSource sorte, int ticks) {
		int total = Censo.total(), indice = sorte.nextInt(total);
		for (int i = 0; i < total && (!Povoamento.livre(level, indice) || Censo.de(level).get(indice).grau == Grau.RECEM_CHEGADO); i++)
			indice = (indice + 1) % total;
		Povoamento.reservar(level, indice, ticks);
		return Censo.de(level).get(indice).aparencia().codigo();
	}

	/** O passageiro desceu: volta a existir em {@code pos} (ou só fica livre, se {@code pos} for null) e segue o seu dia. */
	@Nullable
	public static MoradorEntity desembarcar(ServerLevel level, int indice, @Nullable BlockPos pos) {
		Povoamento.liberar(indice);
		BlockPos chao = pos == null || !level.isPositionEntityTicking(pos) ? null : Zonas.chao(level, pos, level.getRandom(), 3);
		return chao == null ? null : Povoamento.corporificar(level, indice, "", chao);
	}

	/** Código da aparência de um morador registrado (sem tirá-lo de cena). */
	public static String aparencia(ServerLevel level, int indice) {
		return Censo.de(level).get(Math.floorMod(indice, Censo.total())).aparencia().codigo();
	}

	public static boolean ehMorador(Entity e) {
		return e instanceof MoradorEntity;
	}

	@Nullable
	public static Perfil perfil(Entity e) {
		return e instanceof MoradorEntity m ? m.perfil() : null;
	}

	/** Etapa da jornada do recém-chegado (0–7) e da cadeia de Amélie (0–4). */
	public static int etapaRecemChegado(Player p) {
		return JornadaRecemChegado.etapa(p);
	}

	public static int etapaAmelie(Player p) {
		return MissoesAmelie.etapa(p);
	}
}
