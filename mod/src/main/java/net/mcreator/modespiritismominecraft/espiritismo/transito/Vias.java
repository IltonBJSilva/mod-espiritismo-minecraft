package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/** Quem conhece as ruas. Tudo no servidor, barato, sem carregar chunk. O último ponto de um trecho é o primeiro do seguinte. */
public interface Vias {
	/** Um trecho entre {@code min} e {@code max} blocos de {@code perto}, ou null se não há rua (ou calçada) por ali. */
	@Nullable
	Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada);

	/** Por onde seguir depois de {@code t}; null = a rua acabou. */
	@Nullable
	Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada);
}
