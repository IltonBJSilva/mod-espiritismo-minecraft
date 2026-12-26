package net.mcreator.modespiritismominecraft.espiritismo.transito;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Um carro chamado por alguém (táxi, polícia, ambulância, bombeiros), que vem pelas ruas: a parte de {@link Socorro} que outras áreas usam. */
public final class Viatura {
	private final ServerLevel l;
	private final CarroTransitoEntity carro;
	private int t;

	private Viatura(ServerLevel l, CarroTransitoEntity carro) {
		this.l = l;
		this.carro = carro;
	}

	/** Manda o carro até a rua mais próxima de {@code alvo}; null se aqui não há trânsito ou caminho. */
	@Nullable
	public static Viatura mandar(ServerLevel l, Vec3 alvo, ModeloCarro m, int cor, boolean taxi) {
		CarroTransitoEntity c = Transito.gerente == null ? null : Socorro.enviar(l, Transito.gerente, alvo, m, m.aparencia(cor, taxi));
		if (c != null && !m.servico())
			c.sinais(CarroTransitoEntity.SIRENE, false);
		return c == null ? null : new Viatura(l, c);
	}

	/** Chamar a cada tick enquanto o carro vem. */
	public void passar() {
		t++;
		if (carro.sirene() && Transito.gerente != null)
			Socorro.sirene(l, Transito.gerente, carro, t, carro.modelo() == ModeloCarro.POLICIA ? 1.18F : 1F);
	}

	public boolean chegou() {
		if (!carro.isRemoved() && carro.chegou()) {
			carro.prender(true);
			return true;
		}
		return false;
	}

	public boolean sumiu() {
		return carro.isRemoved();
	}

	public Entity entidade() {
		return carro;
	}

	/** Por onde se desce, do lado de {@code para}. */
	public Vec3 porta(Vec3 para) {
		return Socorro.porta(carro, para);
	}

	public void embora() {
		Socorro.embora(carro);
	}
}
