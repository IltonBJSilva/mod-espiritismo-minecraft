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

	int LIVRE = 0, ABERTO = 1, AMARELO = 2, FECHADO = 3;
	/** Semáforo sem energia: todos param e entram um de cada vez. */
	int APAGADO = 4;

	/** O sinal no fim da rua {@code t}: {@link #LIVRE} se não há semáforo ali. */
	default int sinal(ServerLevel l, Trecho t) {
		return LIVRE;
	}

	/** Dá para atravessar a rua a pé de {@code de} até {@code ate}? {@link #LIVRE} se não há sinal de pedestre. */
	default int travessia(ServerLevel l, Vec3 de, Vec3 ate) {
		return LIVRE;
	}

	/** Uma ambulância vem por {@code t}: abre o sinal para ela. */
	default void abrir(ServerLevel l, Trecho t) {
	}

	/** A faixa contrária da mesma rua, ou null. */
	@Nullable
	default Trecho contraria(ServerLevel l, Trecho t) {
		return null;
	}

	/** Um caminho que termina em {@code destino}: a rua anterior, o cruzamento e o destino; vazio se não há. */
	default java.util.List<Trecho> chegada(ServerLevel l, Trecho destino, RandomSource r) {
		return java.util.List.of();
	}
}
