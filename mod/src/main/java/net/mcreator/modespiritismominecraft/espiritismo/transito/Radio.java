package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import org.jspecify.annotations.Nullable;

/** As estações do rádio do carro, com músicas do próprio jogo. Todos a bordo ouvem a mesma. */
public final class Radio {
	public record Estacao(String nome, @Nullable Holder<SoundEvent> musica) {
	}

	public static final Estacao[] ESTACOES = {new Estacao("Desligado", null), new Estacao("Passeio", SoundEvents.MUSIC_DISC_CAT), new Estacao("Estrada", SoundEvents.MUSIC_DISC_BLOCKS),
			new Estacao("Manhã", SoundEvents.MUSIC_DISC_WAIT), new Estacao("Serenata", SoundEvents.MUSIC_DISC_MALL), new Estacao("Caixinha de música", SoundEvents.MUSIC_DISC_CREATOR_MUSIC_BOX),
			new Estacao("Aventura", SoundEvents.MUSIC_DISC_OTHERSIDE)};

	private Radio() {
	}
}
