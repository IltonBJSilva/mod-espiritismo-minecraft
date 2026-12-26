package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/** Tudo o que o lazer, os bichos e as festas registram. As decorações não são blocos: são entidades que somem sozinhas. */
public final class RegistroLazer {
	public static final String MOD = ModEspiritismoMinecraftMod.MODID, NS = "espiritismo_lazer";
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD);
	private static final DeferredRegister<SoundEvent> SONS = DeferredRegister.create(Registries.SOUND_EVENT, NS);
	private static final Map<String, Supplier<SoundEvent>> SOM = new LinkedHashMap<>();
	static {
		for (String s : ("cancao.ciranda cancao.alegria cancao.quintal cancao.noite_feliz filme.a_semente festa.junina festa.natal festa.pascoa festa.rosh festa.eid festa.diwali festa.vesak festa.iemanja festa.livro festa.aniversario festa.feira "
				+ "cidade.passaros cidade.grilos cidade.burburinho cidade.fabrica cidade.sino cidade.apito cidade.galo cidade.campainha cidade.gaivota bicho.ronronar bicho.latido bicho.ganido bicho.miado "
				+ "jogo.chute jogo.apito jogo.torcida jogo.aplauso jogo.clique").split(" "))
			SOM.put(s, SONS.register(s, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(NS, s))));
	}

	public static final Supplier<EntityType<AderecoEntity>> ADERECO = entidade("lazer_adereco", EntityType.Builder.<AderecoEntity>of(AderecoEntity::new, MobCategory.MISC).sized(0.9F, 0.9F).setTrackingRange(6).setUpdateInterval(10));
	public static final Supplier<EntityType<FiguraLazer>> FIGURA = entidade("lazer_figura", EntityType.Builder.<FiguraLazer>of(FiguraLazer::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).setTrackingRange(5).setUpdateInterval(1));
	public static final Supplier<EntityType<BolaEntity>> BOLA_NO_CHAO = entidade("bola", EntityType.Builder.<BolaEntity>of(BolaEntity::new, MobCategory.MISC).sized(0.42F, 0.42F).setTrackingRange(5).setUpdateInterval(1));
	public static final Supplier<EntityType<AssentoLazer>> ASSENTO = entidade("lazer_assento", EntityType.Builder.<AssentoLazer>of(AssentoLazer::new, MobCategory.MISC).sized(0.01F, 0.01F).setTrackingRange(5).setUpdateInterval(20));
	public static final Supplier<EntityType<BichoEntity>> BICHO = ENTIDADES.register("bicho",
			() -> EntityType.Builder.<BichoEntity>of(BichoEntity::new, MobCategory.CREATURE).sized(0.6F, 0.75F).eyeHeight(0.6F).fireImmune().clientTrackingRange(6).build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD, "bicho"))));

	public static final DeferredItem<Item> BOLA = item("bola", ItensLazer.Bola::new, 1), CAMERA = item("camera_fotografica", ItensLazer.Camera::new, 1), RACAO = item("racao", Item::new, 64);
	/** Comidas das festas, pelo nome. */
	public static final Map<String, DeferredItem<Item>> COMIDAS = new LinkedHashMap<>();
	static {
		for (String s : "canjica rabanada colomba maca_com_mel maamoul laddu arroz_de_leite manjar bolo_de_fuba bolo_de_aniversario".split(" "))
			COMIDAS.put(s, item(s, p -> new Item(p.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).alwaysEdible().build())), 16));
	}

	private RegistroLazer() {
	}

	private static <T extends Entity> Supplier<EntityType<T>> entidade(String nome, EntityType.Builder<T> b) {
		return ENTIDADES.register(nome, () -> b.noSummon().fireImmune().setShouldReceiveVelocityUpdates(false).build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD, nome))));
	}

	private static DeferredItem<Item> item(String id, Function<Item.Properties, Item> f, int pilha) {
		return ITENS.registerItem(id, p -> f.apply(
				p.stacksTo(pilha).component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)))))));
	}

	public static SoundEvent som(String nome) {
		return SOM.get(nome).get();
	}

	/** Som no mundo, ouvido por quem está perto. */
	public static void tocar(Level l, Vec3 p, String nome, SoundSource categoria, float volume, float tom) {
		l.playSound(null, p.x, p.y, p.z, som(nome), categoria, volume, tom);
	}

	public static void registrar(IEventBus modBus) {
		ITENS.register(modBus);
		ENTIDADES.register(modBus);
		SONS.register(modBus);
		modBus.addListener((EntityAttributeCreationEvent e) -> e.put(BICHO.get(), BichoEntity.atributos().build()));
		modBus.addListener(PacotesLazer::registrar);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
