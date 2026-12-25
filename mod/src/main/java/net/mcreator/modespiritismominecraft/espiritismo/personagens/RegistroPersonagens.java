package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

import com.mojang.serialization.Codec;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.ItensPersonagens.ItemComDica;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Registro da área "personagens" (literários, Galeria dos Pioneiros e itens ligados aos livros). Chamado por npc.RegistroNpc. */
public final class RegistroPersonagens {
	private RegistroPersonagens() {
	}

	public static final String MODID = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MODID);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MODID);
	private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);

	public static final DeferredHolder<EntityType<?>, EntityType<PersonagemEntity>> PERSONAGEM = ENTIDADES.register("personagem_literario",
			() -> EntityType.Builder.<PersonagemEntity>of(PersonagemEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(10).setUpdateInterval(3)
					.sized(0.6F, 1.8F).fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "personagem_literario"))));

	/** Por nível: id do personagem → UUID do oficial. Também guarda a marca de que a galeria do Centro já foi pendurada. */
	public static final Supplier<AttachmentType<Map<String, String>>> OFICIAIS = ATTACHMENTS.register("personagens_literarios",
			() -> AttachmentType.<Map<String, String>>builder(() -> new HashMap<>())
					.serialize(Codec.unboundedMap(Codec.STRING, Codec.STRING).<Map<String, String>>xmap(HashMap::new, m -> m).fieldOf("valor")).build());

	// ---------------------------------------------------------------- Itens (ordem da aba criativa)

	public static final Map<String, DeferredItem<? extends Item>> TODOS = new LinkedHashMap<>();
	public static final Map<String, DeferredItem<Item>> VOLUMES = new LinkedHashMap<>();

	private static DeferredItem<Item> item(String id, Function<Item.Properties, Item> fabrica, Supplier<Item.Properties> props) {
		DeferredItem<Item> d = ITENS.registerItem(id, fabrica, props);
		TODOS.put(id, d);
		return d;
	}

	static {
		for (String id : Volumes.TODOS.keySet())
			VOLUMES.put(id, item(id, ItensPersonagens.VolumeItem::new, () -> new Item.Properties().stacksTo(16).component(DataComponents.WRITTEN_BOOK_CONTENT, Volumes.conteudo(id))));
	}

	private static Supplier<Item.Properties> pilha(int n) {
		return () -> new Item.Properties().stacksTo(n);
	}

	public static final DeferredItem<Item> CADERNETA = item("caderneta_livros", p -> new ItemComDica(p, ItensPersonagens::caderneta,
			"Mostra os livros, quem procurar em cada um e onde.", "O botão Apontar liga a seta no canto da tela."), pilha(1));
	public static final DeferredItem<Item> FICHA = item("ficha_estudo", ItensPersonagens.FichaItem::new, pilha(16));
	public static final DeferredItem<Item> PSICOSCOPIO = item("psicoscopio_estudo", p -> new ItemComDica(p, ItensPersonagens::psicoscopio,
			"Olhe para alguém e use: diz de que livro vem.", "Sem ninguém à vista, aponta quem falta visitar.", "Inspirado em Nos Domínios da Mediunidade, cap. 2. Não revela segredos de ninguém."), pilha(1));
	public static final DeferredItem<Item> CASA_MENTAL = item("casa_mental", p -> new ItemComDica(p, ItensPersonagens::casaMental,
			"Miniatura de três andares: hábito, esforço e ideal.", "Use para pensar o dia e rever a próxima missão.", "No Mundo Maior, cap. 3. Não é diagnóstico."), pilha(1));
	public static final DeferredItem<Item> MANUAL = item("manual_evangelico", p -> new ItemComDica(p, ItensPersonagens::manual,
			"Abre o Evangelho no Lar em qualquer lugar.", "Inspirado no manual do padre Hipólito (Obreiros da Vida Eterna)."), pilha(1));
	public static final DeferredItem<Item> REFRESCO = item("refresco_maca", p -> new ItemComDica(p, null,
			"Bebida simples: mata a fome e a saudade de casa.", "Inspirado em E a Vida Continua..., cap. 7. Não cura doenças."),
			() -> new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.5F).build(), Consumables.DEFAULT_DRINK).usingConvertsTo(Items.GLASS_BOTTLE));
	public static final DeferredItem<Item> EMBRULHO = item("embrulho_sem_nome", p -> new ItemComDica(p, null,
			"Use num morador da vila para ajudar em segredo.", "O bem conta, mas o jogo não mostra pontos.", "O Evangelho segundo o Espiritismo, cap. XIII, item 4."), pilha(16));

	public static final DeferredBlock<RetratoBlock> RETRATO = BLOCOS.registerBlock("retrato_pioneiro",
			p -> new RetratoBlock(p.mapColor(MapColor.WOOD).strength(0.8F).sound(SoundType.WOOD).noOcclusion()));
	public static final DeferredItem<Item> RETRATO_ITEM = item("retrato_pioneiro", p -> new BlockItem(RETRATO.get(), p) {
		@Override
		public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> b, TooltipFlag f) {
			b.accept(Component.literal("Galeria dos Pioneiros: clique para ler fatos com fonte.").withStyle(net.minecraft.ChatFormatting.GRAY));
			b.accept(Component.literal("Agache e clique para trocar o retrato.").withStyle(net.minecraft.ChatFormatting.GRAY));
		}
	}, () -> new Item.Properties().useBlockDescriptionPrefix());

	public static void registrar(IEventBus modBus) {
		ENTIDADES.register(modBus);
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		ATTACHMENTS.register(modBus);
		modBus.addListener((EntityAttributeCreationEvent e) -> e.put(PERSONAGEM.get(), PersonagemEntity.atributos().build()));
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				TODOS.values().forEach(i -> e.accept(i.get()));
		});
	}
}
