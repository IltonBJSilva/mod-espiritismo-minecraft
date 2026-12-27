package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Loja própria: móveis de loja e o livro das lojas. A arte vem de arte_fonte/loja_3d.py. */
public final class RegistroLoja {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MOD);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD);
	private static final DeferredRegister<BlockEntityType<?>> CORPOS = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD);

	static final Supplier<AttachmentType<Livro>> LIVRO = DADOS.register("lojas_proprias", () -> AttachmentType.builder(() -> new Livro()).serialize(Livro.CODEC).build());

	public static final DeferredBlock<Block> PRATELEIRA = bloco("prateleira_loja", p -> new ExpositorBlock(p.lightLevel(s -> 7), Block.box(0, 0, 4, 16, 28, 16), ExpositorBlock.Forma.PRATELEIRA)),
			VITRINE = bloco("vitrine_loja", p -> new ExpositorBlock(p.lightLevel(s -> 9), Block.box(0, 0, 0.4, 16, 16, 16), ExpositorBlock.Forma.VITRINE)),
			BANCA = bloco("banca_loja", p -> new ExpositorBlock(p, Shapes.or(Block.box(0.4, 0, 1, 15.6, 9, 8), Block.box(0.4, 0, 8, 15.6, 14, 15), Block.box(0, 22, 0.4, 16, 25, 15.6)), ExpositorBlock.Forma.BANCA)),
			BALCAO = bloco("balcao_loja", p -> new BlocoOrientado(p, Shapes.or(Block.box(0, 0, 2, 16, 13.4, 15), Block.box(0, 13.4, 0.4, 16, 16, 16))));

	public static final Supplier<BlockEntityType<ExpositorEntity>> EXPOSITOR = CORPOS.register("expositor_loja", () -> new BlockEntityType<>(ExpositorEntity::new, PRATELEIRA.get(), VITRINE.get(), BANCA.get()));

	private RegistroLoja() {
	}

	private static DeferredBlock<Block> bloco(String id, Function<BlockBehaviour.Properties, Block> f) {
		DeferredBlock<Block> b = BLOCOS.registerBlock(id, p -> f.apply(p.mapColor(MapColor.WOOD).strength(1.2F).sound(SoundType.WOOD).noOcclusion()));
		ITENS.registerSimpleBlockItem(b, () -> new Item.Properties().component(DataComponents.LORE,
				new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))))));
		return b;
	}

	public static void registrar(IEventBus modBus) {
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		CORPOS.register(modBus);
		DADOS.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
