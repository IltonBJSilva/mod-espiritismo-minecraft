package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Arrays;

/**
 * Quem espera o aeróbus numa estação: UMA entidade leve por estação perto de um jogador, que desenha até
 * {@link #LUGARES} pessoas. Não é salva, não tem corpo e não interfere em cliques.
 */
public class PontoAerobusEntity extends Entity {
	private static final EntityDataAccessor<String> ESPERA = SynchedEntityData.defineId(PontoAerobusEntity.class, EntityDataSerializers.STRING);
	/** Onde cada um espera: x, y, z relativos ao atril, giro e 1 se sentado. Quatro na plataforma, dois nos bancos dela e dois no círculo. */
	public static final double[][] VAGAS = {{-1.9, 2, -3.6, 0, 0}, {2.2, 2, -3.7, 15, 0}, {-3.4, 2, -4.4, -25, 0}, {3.6, 2, -4.6, 30, 0}, {-3, 1.88, -7, 0, 1}, {3, 1.88, -7, 0, 1},
			{-2.6, 0, 3.6, 150, 0}, {2.8, 0, 3.4, 215, 0}};
	public static final int LUGARES = VAGAS.length;

	private String estacao;

	/** Cliente: aparência atual e anterior de cada vaga e o tick da troca. */
	public final String[] agora = new String[LUGARES], antes = new String[LUGARES];
	public final int[] troca = new int[LUGARES];

	public PontoAerobusEntity(EntityType<? extends PontoAerobusEntity> tipo, Level level) {
		super(tipo, level);
		this.noPhysics = true;
		this.setNoGravity(true);
		Arrays.fill(agora, "");
		Arrays.fill(antes, "");
		Arrays.fill(troca, -1000);
	}

	void iniciar(ServerLevel level, String estacao) {
		this.estacao = estacao;
		int n = 3 + random.nextInt(3);
		for (int i = 0; i < n; i++)
			chegar(level);
	}

	public String estacao() {
		return estacao;
	}

	public String[] espera() {
		return PassageirosAerobus.separar(entityData.get(ESPERA), LUGARES);
	}

	public void espera(String[] l) {
		entityData.set(ESPERA, PassageirosAerobus.juntar(l));
	}

	/** Mais uma pessoa chega ao ponto (se houver vaga). */
	public boolean chegar(ServerLevel level) {
		String[] l = espera();
		int i = random.nextInt(LUGARES);
		for (int k = 0; k < LUGARES; k++, i = (i + 1) % LUGARES)
			if (l[i].isEmpty()) {
				l[i] = PassageirosAerobus.nova(level, estacao, random, l);
				espera(l);
				return true;
			}
		return false;
	}

	@Override
	public void tick() {
		if (level().isClientSide())
			return;
		if (estacao == null) {
			discard();
			return;
		}
		if (random.nextInt(260) == 0 && PassageirosAerobus.quantos(espera()) < LUGARES - 1)
			chegar((ServerLevel) level());
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
		super.onSyncedDataUpdated(chave);
		if (ESPERA.equals(chave) && level().isClientSide()) {
			String[] novo = espera();
			for (int i = 0; i < LUGARES; i++)
				if (!novo[i].equals(agora[i])) {
					antes[i] = agora[i];
					agora[i] = novo[i];
					troca[i] = tickCount < 5 ? -1000 : tickCount;
				}
		}
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(ESPERA, "");
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	@Override
	public boolean canBeHitByProjectile() {
		return false;
	}

	@Override
	public boolean isIgnoringBlockTriggers() {
		return true;
	}
}
