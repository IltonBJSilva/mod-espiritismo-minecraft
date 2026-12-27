package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/** Peça de decoração ou de jogo: um modelo 3D de {@code espiritismo_lazer} (ou de outro pacote, em "pacote:modelo"), com tamanho e letreiro. Nunca vira bloco. */
public class AderecoEntity extends PecaSolta {
	private static final EntityDataAccessor<String> MODELO = SynchedEntityData.defineId(AderecoEntity.class, EntityDataSerializers.STRING), TEXTO = SynchedEntityData.defineId(AderecoEntity.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Float> ESCALA = SynchedEntityData.defineId(AderecoEntity.class, EntityDataSerializers.FLOAT);
	/** Tique do mundo em que o filme começou, ou -1. */
	private static final EntityDataAccessor<Long> FILME = SynchedEntityData.defineId(AderecoEntity.class, EntityDataSerializers.LONG);
	private @Nullable Consumer<ServerPlayer> uso;

	public AderecoEntity(EntityType<? extends AderecoEntity> t, Level l) {
		super(t, l);
		noPhysics = true;
		setNoGravity(true);
	}

	@Nullable
	public static AderecoEntity criar(ServerLevel l, String modelo, Vec3 onde, float yaw, float escala) {
		AderecoEntity a = new AderecoEntity(RegistroLazer.ADERECO.get(), l);
		a.entityData.set(MODELO, modelo);
		a.entityData.set(ESCALA, escala);
		a.setPos(onde);
		a.setYRot(yaw);
		a.setOldPosAndRot();
		return l.addFreshEntity(a) ? a : null;
	}

	/** Pilha que se desenha com um modelo de {@code espiritismo_lazer}, sem precisar de item registrado. */
	public static ItemStack pilha(String modelo) {
		ItemStack s = new ItemStack(Items.STICK);
		s.set(DataComponents.ITEM_MODEL, modelo.indexOf(':') > 0 ? Identifier.parse(modelo) : Identifier.fromNamespaceAndPath(RegistroLazer.NS, modelo));
		return s;
	}

	public AderecoEntity usar(Consumer<ServerPlayer> u) {
		uso = u;
		return this;
	}

	public void texto(String t) {
		entityData.set(TEXTO, t);
	}

	public String texto() {
		return entityData.get(TEXTO);
	}

	public String modelo() {
		return entityData.get(MODELO);
	}

	public float escala() {
		return entityData.get(ESCALA);
	}

	public void filme(long inicio) {
		entityData.set(FILME, inicio);
	}

	public long filme() {
		return entityData.get(FILME);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		b.define(MODELO, "");
		b.define(TEXTO, "");
		b.define(ESCALA, 1F);
		b.define(FILME, -1L);
	}

	/** Caixa do clique: larga no mural, no balcão e na mesa. */
	@Override
	protected AABB makeBoundingBox(Vec3 p) {
		return switch (entityData == null ? "" : modelo()) {
			case "mural", "mesa_festa" -> new AABB(p.x - 0.8, p.y, p.z - 0.8, p.x + 0.8, p.y + 1.7, p.z + 0.8);
			default -> super.makeBoundingBox(p);
		};
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double d) {
		return d < 96 * 96;
	}

	@Override
	public InteractionResult interact(Player p, InteractionHand mao, Vec3 onde) {
		if (mao != InteractionHand.MAIN_HAND || uso == null && !level().isClientSide())
			return InteractionResult.PASS;
		if (p instanceof ServerPlayer sp)
			uso.accept(sp);
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean isPickable() {
		return !isRemoved() && switch (modelo()) {
			case "mural", "cadeira_dobravel", "mesa_festa" -> true;
			default -> false;
		};
	}
}
