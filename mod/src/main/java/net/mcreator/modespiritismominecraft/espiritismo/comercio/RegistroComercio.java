package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import com.mojang.serialization.Codec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Dinheiro, lojas e socorro: itens, blocos e dados salvos. A arte vem de arte_fonte/comercio_3d.py. */
public final class RegistroComercio {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MOD);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD);

	/** No jogador: vinténs na carteira, também conhecidos pela tela do dono. */
	static final Supplier<AttachmentType<Integer>> SALDO = DADOS.register("carteira",
			() -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("valor")).sync(RegistroComercio::soDono, ByteBufCodecs.VAR_INT).copyOnDeath().build());
	/** No jogador: o que falta pagar do que quebrou. */
	static final Supplier<AttachmentType<Integer>> DIVIDA = DADOS.register("divida_vintens", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("valor")).copyOnDeath().build());
	/** No jogador: a entrega em andamento. */
	static final Supplier<AttachmentType<Entregas.Entrega>> ENTREGA = DADOS.register("entrega", () -> AttachmentType.builder(() -> Entregas.NENHUMA).serialize(Entregas.Entrega.CODEC.fieldOf("valor")).copyOnDeath().build());
	/** No chunk: blocos que jogadores puseram dentro de uma cidade, e que podem tirar à vontade. */
	public static final Supplier<AttachmentType<List<Long>>> DE_JOGADORES = DADOS.register("blocos_de_jogadores",
			() -> AttachmentType.<List<Long>>builder(() -> List.of()).serialize(Codec.LONG.listOf().fieldOf("valor")).build());

	public static final DeferredItem<MoedaItem> VINTEM = item("vintem", p -> new MoedaItem(p, 1)), CEDULA_10 = item("cedula_10", p -> new MoedaItem(p, 10)), CEDULA_50 = item("cedula_50", p -> new MoedaItem(p, 50));
	public static final DeferredItem<Item> ENCOMENDA = item("encomenda", p -> new Item(p.stacksTo(1)));
	public static final DeferredItem<ExtintorItem> EXTINTOR = item("extintor", p -> new ExtintorItem(p.durability(200)));

	public static final DeferredBlock<Block> CAIXA_REGISTRADORA = bloco("caixa_registradora", p -> new CaixaBlock(p, Shapes.or(Block.box(2, 0, 2.6, 14, 5, 14), Block.box(2.6, 5, 9, 13.4, 13, 13.4)), false)),
			CAIXA_ELETRONICO = bloco("caixa_eletronico", p -> new CaixaBlock(p.lightLevel(s -> 7), Shapes.or(Block.box(1, 0, 4, 15, 10, 15), Block.box(1, 10, 8, 15, 24, 15)), true)),
			HIDRANTE = bloco("hidrante", p -> new BlocoOrientado(p, Block.box(4, 0, 4, 12, 14, 12), "Hidrante: é dele que os bombeiros tiram água. Incêndio? Saia de perto e ligue 193."));
	/** Chama de um incêndio da cidade: não se espalha sozinha nem queima blocos. Sem item. */
	public static final DeferredBlock<ChamaBlock> CHAMA = BLOCOS.registerBlock("chama_predio",
			p -> new ChamaBlock(p.mapColor(MapColor.FIRE).noCollision().instabreak().noLootTable().replaceable().lightLevel(s -> 14).sound(SoundType.WOOL)));

	private RegistroComercio() {
	}

	private static boolean soDono(IAttachmentHolder h, ServerPlayer para) {
		return h == para;
	}

	private static Item.Properties dica(Item.Properties p, String id) {
		return p.component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)))));
	}

	private static <T extends Item> DeferredItem<T> item(String id, Function<Item.Properties, T> f) {
		return ITENS.registerItem(id, p -> f.apply(dica(p, id)));
	}

	private static DeferredBlock<Block> bloco(String id, Function<BlockBehaviour.Properties, Block> f) {
		DeferredBlock<Block> b = BLOCOS.registerBlock(id, p -> f.apply(p.mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL).noOcclusion()));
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
