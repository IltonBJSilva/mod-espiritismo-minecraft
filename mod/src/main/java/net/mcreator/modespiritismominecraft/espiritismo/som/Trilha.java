package net.mcreator.modespiritismominecraft.espiritismo.som;

import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.sounds.SoundEvent;

/** Música de fundo de cada lugar. A ORDEM viaja no pacote: só acrescente valores no fim. */
public enum Trilha {
	/** Sem trilha do mod: vale a música normal do Minecraft. */
	NENHUMA(null),
	NOSSO_LAR_DIA(Sons.MUSICA_NOSSO_LAR_DIA),
	NOSSO_LAR_NOITE(Sons.MUSICA_NOSSO_LAR_NOITE),
	CAMPO_DA_MUSICA(Sons.MUSICA_CAMPO_DA_MUSICA),
	UMBRAL(Sons.MUSICA_UMBRAL),
	/** Postos de Socorro, Casa Transitória, Colônia de Recuperação, Hospital e Câmaras de Retificação. */
	ACOLHIMENTO(Sons.MUSICA_POSTO_DE_SOCORRO),
	CENTRO_ESPIRITA(Sons.MUSICA_CENTRO_ESPIRITA),
	CASA_DE_KARDEC(Sons.MUSICA_CASA_DE_KARDEC),
	/** Tela inicial, uma vez por sessão. */
	ABERTURA(Sons.MUSICA_ABERTURA);

	public final DeferredHolder<SoundEvent, SoundEvent> som;

	Trilha(DeferredHolder<SoundEvent, SoundEvent> som) {
		this.som = som;
	}

	public static Trilha porIndice(int i) {
		Trilha[] v = values();
		return i >= 0 && i < v.length ? v[i] : NENHUMA;
	}
}
