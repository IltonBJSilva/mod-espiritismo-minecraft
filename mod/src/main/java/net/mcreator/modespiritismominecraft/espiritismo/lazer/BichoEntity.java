package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;

import org.jspecify.annotations.Nullable;

/**
 * Cachorro ou gato. Perdido na rua, precisa de carinho e ração até confiar: com coleira, segue quem ajudou até a família; sem
 * coleira, pode ser adotado. Adotado, tem nome, afeto e fome, segue quem cuida dele e nunca morre.
 */
public class BichoEntity extends TamableAnimal {
	private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(BichoEntity.class, EntityDataSerializers.INT), AFETO = SynchedEntityData.defineId(BichoEntity.class, EntityDataSerializers.INT),
			BARRIGA = SynchedEntityData.defineId(BichoEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> COLEIRA = SynchedEntityData.defineId(BichoEntity.class, EntityDataSerializers.BOOLEAN);
	/** Três cães e três gatos; o nome faz parte dos modelos. */
	public static final String[] TIPOS = {"cao_caramelo", "cao_preto", "cao_cinza", "gato_tigrado", "gato_preto", "gato_siames"};
	private static final String[] NOMES = {"Pipoca", "Farofa", "Paçoca", "Bolota", "Amora", "Feijão", "Mel", "Tapioca", "Jujuba", "Cuscuz"};
	private static final int CONFIA = 3, SOME = 9600;

	private int confianca, espera, tempoPerdido;
	private @Nullable Pessoa familia;
	private @Nullable Vec3 casa;
	private @Nullable ServerPlayer amigo;
	private @Nullable FiguraLazer parente;
	private int reencontro;

	public BichoEntity(EntityType<? extends BichoEntity> t, Level l) {
		super(t, l);
	}

	public static AttributeSupplier.Builder atributos() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.TEMPT_RANGE, 10);
	}

	/** Um bicho perdido; {@code casa} é onde a família espera, ou null se não tem dono. */
	@Nullable
	public static BichoEntity perdido(ServerLevel l, Vec3 onde, int tipo, @Nullable Vec3 casa) {
		BichoEntity b = new BichoEntity(RegistroLazer.BICHO.get(), l);
		b.entityData.set(TIPO, tipo);
		b.entityData.set(BARRIGA, 25);
		b.setPos(onde);
		if (casa != null) {
			b.casa = casa;
			b.familia = Cidades.sortear(l, casa, l.getRandom(), id -> false);
			b.entityData.set(COLEIRA, true);
			b.nomear(NOMES[l.getRandom().nextInt(NOMES.length)]);
		}
		return l.addFreshEntity(b) ? b : null;
	}

	/** Já adotado por {@code p}, ao lado dele. */
	@Nullable
	public static BichoEntity adotado(ServerPlayer p, int tipo) {
		BichoEntity b = perdido(p.level(), p.position().add(p.getForward().multiply(1.5, 0, 1.5)), tipo, null);
		if (b != null)
			b.adotar(p);
		return b;
	}

	private void adotar(ServerPlayer p) {
		tame(p);
		setPersistenceRequired();
		nomear(NOMES[random.nextInt(NOMES.length)]);
		abrir(p);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
		goalSelector.addGoal(3, new TemptGoal(this, 1.1, s -> s.is(RegistroLazer.RACAO), false));
		goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.25, 5F, 2F));
		goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
		goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8F));
		goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	public String tipo() {
		return TIPOS[Mth.clamp(entityData.get(TIPO), 0, TIPOS.length - 1)];
	}

	public boolean gato() {
		return tipo().startsWith("gato");
	}

	public boolean coleira() {
		return entityData.get(COLEIRA) || isTame();
	}

	public int afeto() {
		return entityData.get(AFETO);
	}

	public int barriga() {
		return entityData.get(BARRIGA);
	}

	@Nullable
	public Pessoa familia() {
		return familia;
	}

	void nomear(String n) {
		String s = n.strip();
		if (!s.isEmpty())
			setCustomName(Component.literal(s.length() > 20 ? s.substring(0, 20) : s));
	}

	String nome() {
		return getCustomName() == null ? gato() ? "Gato" : "Cachorro" : getCustomName().getString();
	}

	private void falar(String som, float volume) {
		RegistroLazer.tocar(level(), position(), som, SoundSource.NEUTRAL, volume, 0.95F + random.nextFloat() * 0.1F);
	}

	private void coracoes() {
		level().broadcastEntityEvent(this, (byte) 7);
		falar(gato() ? "bicho.ronronar" : "bicho.latido", 0.6F);
	}

	// ================================================================ Cuidar

	@Override
	public InteractionResult mobInteract(Player p, InteractionHand mao) {
		if (mao != InteractionHand.MAIN_HAND)
			return InteractionResult.PASS;
		if (!(p instanceof ServerPlayer sp))
			return InteractionResult.SUCCESS;
		ItemStack s = p.getItemInHand(mao);
		if (isTame() && isOwnedBy(p) && !s.is(RegistroLazer.RACAO))
			abrir(sp);
		else
			cuidar(sp, s.is(RegistroLazer.RACAO));
		return InteractionResult.SUCCESS;
	}

	/** Carinho ou ração, tanto faz de quem: bicho nenhum recusa. */
	void cuidar(ServerPlayer p, boolean racao) {
		if (racao) {
			int k = p.getInventory().findSlotMatchingItem(new ItemStack(RegistroLazer.RACAO.get()));
			if (barriga() >= 95) {
				p.sendOverlayMessage(Component.literal(nome() + " está de barriga cheia."));
				return;
			}
			if (!p.getMainHandItem().is(RegistroLazer.RACAO) && k < 0)
				return;
			(p.getMainHandItem().is(RegistroLazer.RACAO) ? p.getMainHandItem() : p.getInventory().getItem(k)).consume(1, p);
			entityData.set(BARRIGA, Math.min(100, barriga() + 35));
			playEatingSound();
		} else if (espera > 0)
			return;
		espera = 20;
		entityData.set(AFETO, Math.min(100, afeto() + (racao ? 6 : 4)));
		coracoes();
		if (isTame() || reencontro > 0 || amigo != null)
			return;
		confianca += racao ? 2 : 1;
		if (confianca < CONFIA) {
			p.sendOverlayMessage(Component.literal(racao ? "Comeu tudo. Já está olhando diferente para você." : "Está com medo, mas gostou do carinho. Ração ajuda."));
			return;
		}
		if (familia == null) {
			adotar(p);
		} else {
			amigo = p;
			Gps.ir(p, Mth.floor(casa.x), Mth.floor(casa.z));
			CompoundTag t = new CompoundTag();
			t.putString("nome", nome());
			t.putString("familia", familia.nomeCompleto());
			t.putString("tipo", tipo());
			PacotesLazer.mandar(p, "coleira", t);
		}
	}

	void abrir(ServerPlayer p) {
		CompoundTag t = new CompoundTag();
		t.putInt("id", getId());
		t.putString("nome", nome()); // recém-adotado, o nome chegaria depois da tela
		PacotesLazer.mandar(p, "bicho", t);
	}

	/** Pedidos da tela do bicho. */
	void pedido(ServerPlayer p, String acao, String texto) {
		if (!isTame() || !isOwnedBy(p) || distanceTo(p) > 12)
			return;
		switch (acao) {
			case "nome" -> nomear(texto);
			case "carinho" -> cuidar(p, false);
			case "racao" -> cuidar(p, true);
			case "ficar" -> {
				setOrderedToSit(!isOrderedToSit());
				getNavigation().stop();
			}
			default -> {
			}
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(level() instanceof ServerLevel l))
			return;
		if (espera > 0)
			espera--;
		if (isTame()) {
			if (tickCount % 600 == 0) {
				entityData.set(BARRIGA, Math.max(5, barriga() - 1));
				entityData.set(AFETO, Math.max(10, afeto() - (barriga() < 20 ? 1 : 0)));
			}
			return;
		}
		if (reencontro > 0) {
			abraco(l);
			return;
		}
		if (++tempoPerdido > SOME && amigo == null || tempoPerdido > SOME * 3) {
			discard(); // alguém o achou primeiro
			return;
		}
		if (amigo == null) {
			if (tempoPerdido % 160 == 40)
				falar(gato() ? "bicho.miado" : "bicho.ganido", 0.8F);
			return;
		}
		if (amigo.isRemoved() || amigo.level() != l) {
			amigo = null;
			confianca = 1;
			return;
		}
		if (tickCount % 10 == 0) {
			double d = distanceTo(amigo);
			if (d > 20)
				snapTo(amigo.position());
			else if (d > 3)
				getNavigation().moveTo(amigo, 1.35);
		}
		if (casa != null && familia != null && parente == null && position().distanceTo(casa) < 32) {
			parente = FiguraLazer.criar(l, casa, 0, familia, FiguraEntity.Pose.EM_PE, FiguraLazer.Gesto.ACENAR);
			if (parente != null)
				Rodas.balao(parente, nome() + "! " + nome() + "! Cadê você?", 90, 0);
		}
		if (parente != null) {
			parente.manter(200);
			parente.olhar(position());
			if (distanceTo(parente) < 5) {
				reencontro = 1;
				parente.ir(position().add(parente.position().subtract(position()).normalize()), 0.2);
				getNavigation().stop();
			}
		}
	}

	private void abraco(ServerLevel l) {
		reencontro++;
		if (parente == null || parente.isRemoved()) {
			discard();
			return;
		}
		parente.manter(200);
		getNavigation().stop();
		getLookControl().setLookAt(parente);
		if (reencontro == 20) {
			parente.gesto(FiguraLazer.Gesto.NADA);
			parente.pose(FiguraEntity.Pose.AJOELHADA);
			coracoes();
			Rodas.balao(parente, nome() + "! Que saudade! Muito obrigad" + (familia.mulher() ? "a" : "o") + "!", 110, 2);
			if (amigo != null) {
				ItemStack bolo = new ItemStack(RegistroLazer.COMIDAS.get("bolo_de_fuba").get());
				if (!amigo.getInventory().add(bolo))
					amigo.drop(bolo, false);
				Moralidade.ganhoRotina(amigo, 1, "Devolveu um bicho perdido à família");
				Cidades.noticiar(l, position(), "Acharam " + nome() + ", o bichinho de " + familia.nomeCompleto() + ". Foi uma choradeira boa.");
			}
		} else if (reencontro % 40 == 0)
			coracoes();
		if (reencontro > 240) {
			parente.discard();
			discard();
		}
	}

	// ================================================================ Corpo

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b);
		b.define(TIPO, 0);
		b.define(AFETO, 10);
		b.define(BARRIGA, 60);
		b.define(COLEIRA, false);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput o) {
		super.addAdditionalSaveData(o);
		o.putInt("tipo", entityData.get(TIPO));
		o.putInt("afeto", afeto());
		o.putInt("barriga", barriga());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput i) {
		super.readAdditionalSaveData(i);
		entityData.set(TIPO, i.getIntOr("tipo", 0));
		entityData.set(AFETO, i.getIntOr("afeto", 10));
		entityData.set(BARRIGA, i.getIntOr("barriga", 60));
	}

	/** Só o adotado fica guardado no mundo; o perdido volta outro dia. */
	@Override
	public boolean shouldBeSaved() {
		return isTame() && super.shouldBeSaved();
	}

	@Override
	public boolean removeWhenFarAway(double d) {
		return !isTame() && amigo == null && d > 96 * 96;
	}

	@Override
	public boolean hurtServer(ServerLevel l, DamageSource s, float dano) {
		return s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(l, s, dano);
	}

	@Override
	public boolean isFood(ItemStack s) {
		return s.is(RegistroLazer.RACAO);
	}

	@Override
	public boolean canMate(net.minecraft.world.entity.animal.Animal o) {
		return false;
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel l, AgeableMob o) {
		return null;
	}

	@Nullable
	@Override
	protected SoundEvent getAmbientSound() {
		return isTame() ? RegistroLazer.som(gato() ? "bicho.miado" : "bicho.latido") : null;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 700;
	}

	@Override
	protected float getSoundVolume() {
		return 0.45F;
	}
}
