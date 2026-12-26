package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;

import org.jspecify.annotations.Nullable;

/** Pessoa nas cenas de lazer: além de ficar, sentar e andar, faz gestos, veste colete e segura coisas. */
public class FiguraLazer extends FiguraEntity {
	private static final EntityDataAccessor<Integer> GESTO = SynchedEntityData.defineId(FiguraLazer.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<String> COLETE = SynchedEntityData.defineId(FiguraLazer.class, EntityDataSerializers.STRING);

	public enum Gesto {
		NADA(""), PALMAS(""), TORCER(""), VIOLAO("mao_violao"), PANDEIRO("mao_pandeiro"), LER("mao_livro"), BEBER("mao_xicara"), ACENAR(""), ENTREGAR("mao_presente");

		/** Modelo que fica nas mãos. */
		public final String objeto;

		Gesto(String objeto) {
			this.objeto = objeto;
		}
	}

	private Pessoa quem;

	public FiguraLazer(EntityType<? extends FiguraLazer> t, Level l) {
		super(t, l);
	}

	@Nullable
	public static FiguraLazer criar(ServerLevel l, Vec3 onde, float yaw, Pessoa quem, Pose pose, Gesto g) {
		FiguraLazer f = new FiguraLazer(RegistroLazer.FIGURA.get(), l);
		f.quem = quem;
		f.visual(quem.visual());
		f.pose(pose);
		f.gesto(g);
		f.setPos(onde);
		f.setYRot(yaw);
		f.setOldPosAndRot();
		return l.addFreshEntity(f) ? f : null;
	}

	public void gesto(Gesto g) {
		entityData.set(GESTO, g.ordinal());
	}

	public Gesto gesto() {
		return Gesto.values()[Mth.clamp(entityData.get(GESTO), 0, Gesto.values().length - 1)];
	}

	public void colete(String modelo) {
		entityData.set(COLETE, modelo);
	}

	public String colete() {
		return entityData.get(COLETE);
	}

	@Override
	public Pessoa pessoa() {
		return quem;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b);
		b.define(GESTO, 0);
		b.define(COLETE, "");
	}
}
