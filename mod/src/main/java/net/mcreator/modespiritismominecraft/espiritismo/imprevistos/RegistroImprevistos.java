package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;
import java.util.function.Supplier;

/** Imprevistos da cidade: as peças de rua, o chão das obras, o que se leva à equipe e o que o mundo guarda. Arte: arte_fonte/imprevistos_3d.py. */
public final class RegistroImprevistos {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MOD);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD);
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD);

	/** Só aparece na tela, por cima do asfalto (ver {@link Falsos}): não tem item nem lugar no mundo salvo. */
	public static final DeferredBlock<ObraChaoBlock> CHAO = BLOCOS.registerBlock("obra_chao", p -> new ObraChaoBlock(p.mapColor(MapColor.COLOR_GRAY).strength(-1F, 3600000F).sound(SoundType.GRAVEL).noOcclusion().noLootTable()
			.isRedstoneConductor((s, l, q) -> false).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q) -> false).pushReaction(PushReaction.BLOCK)));

	/** Também só na tela: a luminária do poste ou da casa quando falta energia. */
	public static final DeferredBlock<LuzApagadaBlock> LUZ_APAGADA = BLOCOS.registerBlock("luz_apagada", p -> new LuzApagadaBlock(p.mapColor(MapColor.STONE).strength(-1F, 3600000F).sound(SoundType.GLASS).noOcclusion().noLootTable()
			.isRedstoneConductor((s, l, q) -> false).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q) -> false).pushReaction(PushReaction.BLOCK)));

	public static final Supplier<EntityType<PecaRuaEntity>> PECA = ENTIDADES.register("peca_rua", () -> EntityType.Builder.<PecaRuaEntity>of(PecaRuaEntity::new, MobCategory.MISC).sized(0.5F, 0.75F).noSummon().fireImmune()
			.setTrackingRange(7).setUpdateInterval(20).setShouldReceiveVelocityUpdates(false).build(ResourceKey.create(Registries.ENTITY_TYPE, id("peca_rua"))));

	public static final DeferredItem<Item> CONES = item("cones_obra", 3), AGUA = item("agua_obra", 1), FERRAMENTAS = item("caixa_ferramentas", 1), VELAS = item("velas_vizinho", 3), TERMICA = item("caixa_termica", 1);

	/** No mundo: as obras em andamento. */
	static final Supplier<AttachmentType<List<Obra>>> OBRAS = DADOS.register("obras_na_rua", () -> AttachmentType.<List<Obra>>builder(() -> List.of()).serialize(Obra.CODEC.listOf().fieldOf("valor")).build());

	/** No mundo: as faltas de luz em andamento. */
	static final Supplier<AttachmentType<List<Apagao>>> APAGOES = DADOS.register("faltas_de_luz", () -> AttachmentType.<List<Apagao>>builder(() -> List.of()).serialize(Apagao.CODEC.listOf().fieldOf("valor")).build());

	private RegistroImprevistos() {
	}

	public static Identifier id(String p) {
		return Identifier.fromNamespaceAndPath(MOD, p);
	}

	private static DeferredItem<Item> item(String id, int pilha) {
		return ITENS.registerItem(id, p -> new Item(p.stacksTo(pilha).component(DataComponents.LORE,
				new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)))))));
	}

	public static void registrar(IEventBus modBus) {
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		ENTIDADES.register(modBus);
		DADOS.register(modBus);
	}
}
