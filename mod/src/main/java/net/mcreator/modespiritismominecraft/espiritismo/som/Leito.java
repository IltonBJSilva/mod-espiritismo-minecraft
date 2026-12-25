package net.mcreator.modespiritismominecraft.espiritismo.som;

import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.sounds.SoundEvent;

/** Som contínuo do lugar, bem baixo, por baixo de tudo. A ORDEM viaja no pacote: só acrescente valores no fim. */
public enum Leito {
	NENHUM(null, 0F),
	CIDADE(Sons.AMBIENTE_CIDADE, 0.45F),
	ENFERMARIA(Sons.AMBIENTE_ENFERMARIA, 0.5F),
	VENTO_UMBRAL(Sons.AMBIENTE_VENTO_UMBRAL, 0.7F);

	public final DeferredHolder<SoundEvent, SoundEvent> som;
	public final float volume;

	Leito(DeferredHolder<SoundEvent, SoundEvent> som, float volume) {
		this.som = som;
		this.volume = volume;
	}

	public static Leito porIndice(int i) {
		Leito[] v = values();
		return i >= 0 && i < v.length ? v[i] : NENHUM;
	}
}
