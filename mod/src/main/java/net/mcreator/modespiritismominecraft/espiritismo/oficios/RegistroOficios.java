package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Profissões, celular, serviços e projetos do bairro: itens, blocos e dados salvos. A arte vem de arte_fonte/oficios_3d.py. */
public final class RegistroOficios {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MOD);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD);

	/** No jogador: profissão, experiência, turno, reputação por cidade e agenda. */
	static final Supplier<AttachmentType<Carreira>> CARREIRA = DADOS.register("carreira", () -> AttachmentType.builder(Carreira::new).serialize(Carreira.CODEC.fieldOf("valor")).copyOnDeath().build());
	/** No mundo: o bairro de cada cidade (clima, mantimentos, projeto). */
	static final Supplier<AttachmentType<Bairro.Todos>> BAIRROS = DADOS.register("bairros", () -> AttachmentType.builder(Bairro.Todos::new).serialize(Bairro.Todos.CODEC.fieldOf("valor")).build());

	public static final DeferredItem<FerramentaItem> CELULAR = item("celular", p -> new FerramentaItem(p.stacksTo(1))), JORNAL = item("jornal", p -> new FerramentaItem(p.stacksTo(16))),
			MALETA = item("maleta_socorro", p -> new FerramentaItem(p.stacksTo(1))), REGADOR = item("regador_jardim", p -> new FerramentaItem(p.stacksTo(1))), CAMERA = item("camera_reportagem", p -> new FerramentaItem(p.stacksTo(1))),
			PRANCHETA = item("prancheta", p -> new FerramentaItem(p.stacksTo(1))), DIARIO = item("livro_chamada", p -> new FerramentaItem(p.stacksTo(1))), COLHER = item("colher_pau", p -> new FerramentaItem(p.stacksTo(1))),
			CHAVE_TAXI = item("chave_taxi", p -> new FerramentaItem(p.stacksTo(1)));
	public static final DeferredItem<Item> MARMITA = item("marmita", p -> new Item(p.stacksTo(8))), SACOLA = item("sacola_compras", p -> new Item(p.stacksTo(1))), REMEDIOS = item("remedios", p -> new Item(p.stacksTo(8)));

	/** Só o balcão é sólido: dá para passar ao lado e ver quem atende. */
	private static final VoxelShape BALCAO = Shapes.or(Block.box(-15, 0, 1, 31, 14.4, 12));
	public static final DeferredBlock<Block> POSTO_EMPREGO = barraca("posto_emprego"), BANCA = barraca("banca_jornal");
	public static final DeferredBlock<Block> PLACA_PROJETO = bloco("placa_projeto", p -> new PostoBlock(p, Block.box(-8, 0, 5, 24, 31, 9.6))), CANTEIRO_SECO = bloco("canteiro_seco", p -> new PostoBlock(p.noCollision(), Block.box(1, 0, 1, 15, 8, 15))),
			LIXO = bloco("lixo_rua", p -> new PostoBlock(p.noCollision(), Block.box(1, 0, 2, 15, 4, 15))), MATERIAL = bloco("material_obra", p -> new PostoBlock(p, Block.box(0, 0, 0, 16, 13, 16)));

	private RegistroOficios() {
	}

	private static Item.Properties dica(Item.Properties p, String id) {
		return p.component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)))));
	}

	private static <T extends Item> DeferredItem<T> item(String id, Function<Item.Properties, T> f) {
		return ITENS.registerItem(id, p -> f.apply(dica(p, id)));
	}

	private static DeferredBlock<Block> barraca(String id) {
		return bloco(id, p -> new PostoBlock(p, BALCAO));
	}

	private static DeferredBlock<Block> bloco(String id, Function<BlockBehaviour.Properties, Block> f) {
		DeferredBlock<Block> b = BLOCOS.registerBlock(id, p -> f.apply(p.mapColor(MapColor.WOOD).strength(1F).sound(SoundType.WOOD).noOcclusion()));
		ITENS.registerSimpleBlockItem(b, () -> dica(new Item.Properties(), id));
		return b;
	}

	public static void registrar(IEventBus modBus) {
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		DADOS.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
