package net.mcreator.modespiritismominecraft.espiritismo.itens;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens.b;

/**
 * Móveis do Centro Espírita (banco, cadeiras, filtro de barro, luminária...) e itens novos de doação e gratidão.
 * Modelos, receitas, loot e traduções são gerados por {@code arte_fonte/moveis_3d.py}. Usa os registros de
 * {@link RegistroItens}. Também dá a dica curta ("para que serve") aos itens da área.
 */
public final class RegistroMoveis {
	private RegistroMoveis() {
	}

	/** Tudo o que esta classe acrescenta, na ordem da aba criativa. */
	public static final List<DeferredItem<? extends Item>> TODOS = new ArrayList<>();

	private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, RegistroItens.MODID);
	/** Entidade invisível que segura quem está sentado; some sozinha quando a pessoa levanta. */
	public static final DeferredHolder<EntityType<?>, EntityType<AssentoEntity>> ASSENTO = ENTIDADES.register("assento",
			() -> EntityType.Builder.<AssentoEntity>of(AssentoEntity::new, MobCategory.MISC).sized(0.01F, 0.01F).noSummon().fireImmune().setTrackingRange(10)
					.build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(RegistroItens.MODID, "assento"))));

	// ---------------------------------------------------------------- Formas (FACING = north; frente ao norte)

	private static final VoxelShape FORMA_BANCO = Shapes.or(b(0, 5.8, 2.4, 16, 8, 12.5), b(1, 0, 3, 2.6, 5.8, 13), b(13.4, 0, 3, 15, 5.8, 13), b(0, 8, 11.4, 16, 15.6, 13.2));
	private static final VoxelShape FORMA_CADEIRA = Shapes.or(b(2.7, 7, 2.7, 13.3, 9, 13), b(3, 0, 3, 4.4, 7, 13), b(11.6, 0, 3, 13, 7, 13), b(3, 9, 11.6, 13, 16, 13));
	private static final VoxelShape FORMA_PASSE = Shapes.or(b(3, 4.6, 2.8, 13, 9, 13.8), b(1.1, 0, 2.4, 3, 12.6, 14), b(13, 0, 2.4, 14.9, 12.6, 14), b(3, 9, 11.6, 13, 16, 14.2));
	private static final VoxelShape FORMA_FILTRO = Shapes.or(b(3, 0, 3, 13, 14.3, 13), b(6.8, 14.3, 6.8, 9.2, 15.6, 9.2), b(7, 2, 1.8, 9, 4.7, 3));
	private static final VoxelShape FORMA_LUMINARIA = Shapes.or(b(4.4, 0, 4.4, 11.6, 1.7, 11.6), b(7, 1.7, 7, 9, 8, 9), b(2.5, 8, 4.9, 13.5, 12.2, 11.1));
	private static final VoxelShape FORMA_VASO = Shapes.or(b(4.9, 0, 4.9, 11.1, 6.8, 11.1), b(4, 6.8, 4, 12, 15, 12));
	private static final VoxelShape FORMA_MAQUINA = Shapes.or(b(2, 0, 2.6, 14, 3.5, 8.4), b(1.4, 0, 8.4, 14.6, 8.2, 14), b(3.9, 8.2, 12, 12.1, 14.4, 12.6));
	private static final VoxelShape FORMA_GLOBO = Shapes.or(b(4.2, 0, 4.2, 11.8, 1.7, 11.8), b(7, 1.7, 7, 9, 4, 9), b(3, 4, 3.4, 13, 15, 12.6));
	private static final VoxelShape FORMA_MURAL = Shapes.or(b(0.5, 0.5, 14.2, 15.5, 15.5, 16), b(2.4, 1.7, 12.2, 13.6, 2.7, 14.2));

	// ---------------------------------------------------------------- Blocos

	private static DeferredBlock<Block> bloco(String id, Function<BlockBehaviour.Properties, Block> fabrica) {
		DeferredBlock<Block> d = RegistroItens.BLOCOS.registerBlock(id, p -> fabrica.apply(p.noOcclusion()));
		TODOS.add(RegistroItens.ITENS.registerSimpleBlockItem(d));
		return d;
	}

	private static BlockBehaviour.Properties madeira(BlockBehaviour.Properties p) {
		return p.mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.WOOD);
	}

	public static final DeferredBlock<Block> BANCO_CENTRO = bloco("banco_centro", p -> new AssentoBlock(madeira(p), FORMA_BANCO, 8,
			"Banco do salão: as palestras do Centro Espírita são abertas a todos e gratuitas. Quem chega senta, ouve e pode perguntar."));
	public static final DeferredBlock<Block> CADEIRA_ESTUDO = bloco("cadeira_estudo", p -> new AssentoBlock(madeira(p), FORMA_CADEIRA, 9,
			"Cadeira de estudo: Kardec pede estudo sério, com perseverança e sem ideias prontas (O Livro dos Espíritos, Introdução, item VIII)."));
	public static final DeferredBlock<Block> MACA_PASSE = bloco("maca_passe", p -> new AssentoBlock(madeira(p).sound(SoundType.WOOL), FORMA_PASSE, 9,
			"Cadeira de passe: quem recebe senta-se em silêncio, enquanto o passista ora com o desejo de ajudar. O passe é gratuito e não substitui o médico "
					+ "(sobre os fluidos: A Gênese, cap. XIV, itens 31 a 34)."));
	public static final DeferredBlock<Block> FILTRO_BARRO = bloco("filtro_barro",
			p -> new FiltroBarroBlock(p.mapColor(MapColor.TERRACOTTA_ORANGE).strength(1.0F).sound(SoundType.DECORATED_POT), FORMA_FILTRO));
	public static final DeferredBlock<Block> LUMINARIA_MESA = bloco("luminaria_mesa",
			p -> new BlocoOrientado(p.mapColor(MapColor.GOLD).strength(0.8F).sound(SoundType.LANTERN).lightLevel(s -> 14), FORMA_LUMINARIA,
					"Luminária de leitura. Jesus ensinou que não se acende uma candeia para escondê-la: o que se aprende de bom é para iluminar a todos "
							+ "(O Evangelho segundo o Espiritismo, cap. XXIV)."));
	public static final DeferredBlock<Block> VASO_FLORES = bloco("vaso_flores",
			p -> new BlocoOrientado(p.mapColor(MapColor.QUARTZ).strength(0.3F).sound(SoundType.DECORATED_POT), FORMA_VASO,
					"Flores para alegrar o ambiente. São só um enfeite: a adoração verdadeira é a do coração, e o gesto exterior só vale quando é sincero "
							+ "(O Livro dos Espíritos, questão 653)."));
	public static final DeferredBlock<Block> MAQUINA_ESCREVER = bloco("maquina_escrever",
			p -> new BlocoOrientado(p.mapColor(MapColor.COLOR_BLACK).strength(1.5F).sound(SoundType.METAL), FORMA_MAQUINA,
					"Máquina de escrever: antes de divulgar uma mensagem mediúnica, é preciso ler com calma, revisar e passar tudo pelo crivo da razão "
							+ "(O Livro dos Médiuns, cap. XX, item 230)."));
	public static final DeferredBlock<Block> GLOBO_ESTUDO = bloco("globo_estudo", p -> new BlocoOrientado(madeira(p), FORMA_GLOBO,
			"Globo de estudo: a Terra é um entre muitos mundos habitados (O Livro dos Espíritos, questão 55), e a Doutrina caminha junto com a ciência "
					+ "(A Gênese, cap. I, item 55)."));
	public static final DeferredBlock<Block> MURAL_EVANGELHO = bloco("mural_evangelho", p -> new BlocoOrientado(madeira(p), FORMA_MURAL,
			"\"Fora da caridade não há salvação\" (O Evangelho segundo o Espiritismo, cap. XV). No Evangelho no Lar, a família se reúne uma vez por semana "
					+ "para uma prece, uma leitura curta e uma conversa fraterna."));

	// ---------------------------------------------------------------- Itens

	private static DeferredItem<Item> item(DeferredItem<Item> d) {
		TODOS.add(d);
		return d;
	}

	public static final DeferredItem<Item> PAO_CASEIRO = item(RegistroItens.ITENS.registerItem("pao_caseiro", Item::new,
			() -> new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build())));
	public static final DeferredItem<Item> KIT_HIGIENE = item(RegistroItens.ITENS.registerItem("kit_higiene", Item::new, () -> new Item.Properties().stacksTo(16)));
	public static final DeferredItem<Item> FLOR_GRATIDAO = item(
			RegistroItens.ITENS.registerItem("flor_gratidao", FlorGratidaoItem::new, () -> new Item.Properties().stacksTo(16)));

	// ---------------------------------------------------------------- Dicas (tooltip)

	/** Itens que já existiam (também da área "narrativa") e ganham a dica "para que serve". */
	private static final List<String> DICAS_ANTIGAS = List.of("agasalho", "sopa_fraterna", "cesta_basica", "mesa_mediunica", "tribuna", "jarra_agua", "livro_1857_atril",
			"quadro_avisos", "caixa_doacoes");

	/** Chave de tradução da dica de um item. */
	public static String chaveDica(String id) {
		return "tooltip." + RegistroItens.MODID + "." + id;
	}

	private static void dica(ModifyDefaultComponentsEvent event, Item item, String id) {
		ItemLore dica = new ItemLore(List.of(Component.translatable(chaveDica(id)).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))));
		event.modify(item, (componentes, contexto, it) -> componentes.set(DataComponents.LORE, dica));
	}

	private static void dicas(ModifyDefaultComponentsEvent event) {
		TODOS.forEach(i -> dica(event, i.get(), i.getId().getPath()));
		for (String id : DICAS_ANTIGAS)
			BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(RegistroItens.MODID, id)).ifPresent(i -> dica(event, i, id));
	}

	static void registrar(IEventBus modBus) {
		ENTIDADES.register(modBus);
		modBus.addListener(RegistroMoveis::dicas);
	}
}
