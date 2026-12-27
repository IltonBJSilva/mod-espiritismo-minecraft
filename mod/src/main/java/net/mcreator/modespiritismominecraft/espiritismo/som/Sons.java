package net.mcreator.modespiritismominecraft.espiritismo.som;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * Todos os sons do mod. Os arquivos, o sounds.json e as legendas saem de {@code arte_fonte/sons.py} e ficam em
 * {@code assets/espiritismo_som}: namespace próprio, para o MCreator não sobrescrever o sounds.json.
 * <p>
 * Uso em outras áreas (sempre no servidor): {@link #prece(Player)}, {@link #passe(Player)}, ... ou
 * {@link #em(Level, BlockPos, Supplier, SoundSource, float, float)} para um som num lugar.
 */
public final class Sons {
	public static final String NS = "espiritismo_som";
	public static final DeferredRegister<SoundEvent> SONS = DeferredRegister.create(Registries.SOUND_EVENT, NS);

	// Músicas (categoria Música). Tocadas pelo cliente conforme o lugar: ver Trilha.
	public static final DeferredHolder<SoundEvent, SoundEvent> MUSICA_NOSSO_LAR_DIA = som("musica.nosso_lar_dia"), MUSICA_NOSSO_LAR_NOITE = som("musica.nosso_lar_noite"),
			MUSICA_CAMPO_DA_MUSICA = som("musica.campo_da_musica"), MUSICA_UMBRAL = som("musica.umbral"), MUSICA_POSTO_DE_SOCORRO = som("musica.posto_de_socorro"),
			MUSICA_CENTRO_ESPIRITA = som("musica.centro_espirita"), MUSICA_CASA_DE_KARDEC = som("musica.casa_de_kardec"), MUSICA_ABERTURA = som("musica.abertura");

	// Ambientes em laço (categoria Ambiente).
	public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENTE_FONTE = som("ambiente.fonte"), AMBIENTE_JARDIM = som("ambiente.jardim"), AMBIENTE_VENTO_UMBRAL = som("ambiente.vento_umbral"),
			AMBIENTE_ENFERMARIA = som("ambiente.enfermaria"), AMBIENTE_CIDADE = som("ambiente.cidade");

	// Efeitos.
	public static final DeferredHolder<SoundEvent, SoundEvent> PRECE = som("efeito.prece"), PASSE = som("efeito.passe"), AGUA_FLUIDIFICADA = som("efeito.agua_fluidificada"),
			MISSAO_CONCLUIDA = som("efeito.missao_concluida"), LUGAR_DESCOBERTO = som("efeito.lugar_descoberto"), LIVRO_ABRIR = som("efeito.livro_abrir"), LIVRO_PAGINA = som("efeito.livro_pagina"),
			CONVERSA = som("efeito.conversa"), CHEGADA_NOSSO_LAR = som("efeito.chegada_nosso_lar"), ESCUDO_PULSO = som("efeito.escudo_pulso"), AEROBUS_PARTIDA = som("efeito.aerobus_partida"),
			AEROBUS_CRUZEIRO = som("efeito.aerobus_cruzeiro"), AEROBUS_PARADA = som("efeito.aerobus_parada"), AEROBUS_AVISO = som("efeito.aerobus_aviso"),
			MOTOR_CARRO = som("efeito.motor_carro"), BUZINA = som("efeito.buzina"), CARRO_PARTIDA = som("efeito.carro_partida"),
			SIRENE = som("efeito.sirene"), BATIDA = som("efeito.batida");

	private Sons() {
	}

	private static DeferredHolder<SoundEvent, SoundEvent> som(String nome) {
		return SONS.register(nome, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(NS, nome)));
	}

	public static void registrar(IEventBus modBus) {
		SONS.register(modBus);
	}

	// ---------------------------------------------------------------- Tocar

	/** Toca num lugar; todos por perto ouvem. No cliente não faz nada. */
	public static void em(Level level, BlockPos pos, Supplier<SoundEvent> som, SoundSource categoria, float volume, float tom) {
		if (level != null && !level.isClientSide())
			level.playSound(null, pos, som.get(), categoria, volume, tom);
	}

	/** Toca junto de uma entidade (quem estiver perto ouve). */
	public static void junto(Entity e, Supplier<SoundEvent> som, SoundSource categoria, float volume, float tom) {
		if (net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade.ehEspirito(e))
			net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Sinais.som(e, som.get(), categoria, volume, tom); // só para quem ouve Espíritos
		else if (e != null)
			em(e.level(), e.blockPosition(), som, categoria, volume, tom);
	}

	/** Toca só para este jogador. */
	public static void so(Player p, DeferredHolder<SoundEvent, SoundEvent> som, SoundSource categoria, float volume, float tom) {
		if (p instanceof ServerPlayer sp && sp.connection != null)
			sp.connection.send(new ClientboundSoundPacket(som, categoria, sp.getX(), sp.getEyeY(), sp.getZ(), volume, tom, sp.getRandom().nextLong()));
	}

	/** Instante até o qual um aviso musical ainda soa: evita dois acordes por cima um do outro. */
	private static final Map<Player, Long> AVISO_ATE = new WeakHashMap<>();

	/** Regra pura: um aviso novo só toca se o anterior já terminou. */
	public static boolean livre(Long ate, long agora) {
		return ate == null || agora >= ate || ate - agora > 1200; // a última condição cobre a troca de mundo
	}

	private static boolean aviso(Player p, int duracao) {
		if (p == null || p.level().isClientSide())
			return false;
		long agora = p.level().getGameTime();
		if (!livre(AVISO_ATE.get(p), agora))
			return false;
		AVISO_ATE.put(p, agora + duracao);
		return true;
	}

	public static void prece(Player p) {
		junto(p, PRECE, SoundSource.PLAYERS, 0.8F, 1F);
	}

	public static void passe(Player p) {
		junto(p, PASSE, SoundSource.PLAYERS, 0.8F, 1F);
	}

	public static void aguaFluidificada(Level level, BlockPos pos) {
		em(level, pos, AGUA_FLUIDIFICADA, SoundSource.BLOCKS, 0.8F, 1F);
	}

	public static void missaoConcluida(Player p) {
		if (aviso(p, 60))
			so(p, MISSAO_CONCLUIDA, SoundSource.PLAYERS, 0.8F, 1F);
	}

	public static void lugarDescoberto(Player p) {
		if (aviso(p, 80))
			so(p, LUGAR_DESCOBERTO, SoundSource.PLAYERS, 0.8F, 1F);
	}

	public static void chegadaNossoLar(Player p) {
		if (p == null || p.level().isClientSide())
			return;
		AVISO_ATE.put(p, p.level().getGameTime() + 180);
		so(p, CHEGADA_NOSSO_LAR, SoundSource.PLAYERS, 0.9F, 1F);
	}

	/** Alguém começa a conversar (tom levemente diferente a cada vez). */
	public static void conversa(Entity quem) {
		if (quem != null)
			junto(quem, CONVERSA, SoundSource.NEUTRAL, 0.45F, 0.9F + quem.getRandom().nextFloat() * 0.2F);
	}

	/** Pulso do escudo de um Posto de Socorro. Sugestão: um a cada 6 a 10 segundos, não mais. */
	public static void escudoPulso(Level level, BlockPos pos) {
		em(level, pos, ESCUDO_PULSO, SoundSource.AMBIENT, 0.6F, 1F);
	}

	public static void aerobusPartida(Entity aerobus) {
		junto(aerobus, AEROBUS_PARTIDA, SoundSource.NEUTRAL, 0.9F, 1F);
	}

	public static void aerobusParada(Entity aerobus) {
		junto(aerobus, AEROBUS_PARADA, SoundSource.NEUTRAL, 0.9F, 1F);
	}

	public static void aerobusAviso(Level level, BlockPos estacao) {
		em(level, estacao, AEROBUS_AVISO, SoundSource.NEUTRAL, 0.8F, 1F);
	}
}
