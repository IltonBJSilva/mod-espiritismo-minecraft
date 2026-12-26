package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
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

/** Casa própria: móveis, chave, placa e o cartório do mundo. */
public final class RegistroMoradia {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MOD);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD);
	private static final DeferredRegister<BlockEntityType<?>> CORPOS = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD);

	/** No mundo da superfície: quem é dono de quê, condomínios, lojas de jogadores e contas do banco. */
	static final Supplier<AttachmentType<Cartorio>> CARTORIO = DADOS.register("cartorio", () -> AttachmentType.builder(() -> new Cartorio()).serialize(Cartorio.CODEC).build());

	public static final DeferredBlock<Block> FOGAO = bloco("fogao", false, p -> new Moveis.Fogao(p.lightLevel(s -> s.getValue(Moveis.Fogao.LIT) ? 11 : 0))),
			GELADEIRA = bloco("geladeira", false, p -> new Moveis.Guarda(p.lightLevel(s -> s.getValue(Moveis.ABERTO) ? 9 : 0), Block.box(1, 0, 1.6, 15, 30.8, 15))),
			ARMARIO = bloco("armario_roupa", true, p -> new Moveis.Guarda(p, Block.box(0, 0, 2, 16, 31, 15.6))),
			CRIADO_MUDO = bloco("criado_mudo", true, p -> new Moveis.Guarda(p, Block.box(1, 0, 2, 15, 12.4, 15))),
			ESTANTE = bloco("estante_sala", true, p -> new Moveis.Guarda(p, Block.box(0, 0, 8, 16, 31, 16))),
			PIA = bloco("pia_cozinha", false, Moveis.Pia::new),
			CHUVEIRO = bloco("chuveiro", false, Moveis.Chuveiro::new),
			TELEVISAO = bloco("televisao", false, p -> new Moveis.Televisao(p.lightLevel(s -> s.getValue(Moveis.CANAL) > 0 ? 9 : 0))),
			SOFA = bloco("sofa", true, Moveis.Sofa::new),
			POLTRONA = bloco("poltrona", true, p -> new Moveis.Poltrona(p, Shapes.or(Block.box(1, 3, 1.8, 15, 8.6, 14.8), Block.box(1, 8.6, 11.4, 15, 19, 14.8), Block.box(0.6, 8.6, 1.8, 3.2, 12, 13), Block.box(12.8, 8.6, 1.8, 15.4, 12, 13)))),
			CAMA = bloco("cama_casal", true, Moveis.Cama::new),
			MESA = bloco("mesa_jantar", true, Moveis.Mesa::new),
			LUMINARIA = bloco("luminaria_pe", false, p -> new Moveis.Ligavel(p.lightLevel(s -> s.getValue(Moveis.LIGADO) ? 14 : 0), Shapes.or(Block.box(4.4, 0, 4.4, 11.6, 1.5, 11.6), Block.box(7, 1.5, 7, 9, 19.6, 9), Block.box(3.3, 19.6, 3.3, 12.7, 28.4, 12.7)))),
			RADIO = bloco("radio_mesa", true, Moveis.Radio::new),
			BERCO = bloco("berco", true, Moveis.Berco::new),
			TAPETE = bloco("tapete_sala", true, p -> new BlocoOrientado(p.sound(SoundType.WOOL).strength(0.2F), Block.box(0, 0, 0, 16, 0.6, 16))),
			QUADRO = bloco("quadro_parede", true, p -> new BlocoOrientado(p.noCollision(), Block.box(1, 2, 14.4, 15, 14, 16)));
	/** Placa da imobiliária: não se quebra nem dá item. */
	public static final DeferredBlock<Block> PLACA = BLOCOS.registerBlock("placa_imovel", p -> new Moveis.Placa(p.mapColor(MapColor.EMERALD).strength(-1, 3600000).noLootTable().noOcclusion().sound(SoundType.WOOD)));
	public static final DeferredItem<ChaveItem> CHAVE = ITENS.registerItem("chave_casa", p -> new ChaveItem(dica(p.stacksTo(1), "chave_casa")));

	public static final Supplier<BlockEntityType<GuardaEntity>> GUARDA = CORPOS.register("movel_guarda",
			() -> new BlockEntityType<>(GuardaEntity::new, GELADEIRA.get(), ARMARIO.get(), CRIADO_MUDO.get(), ESTANTE.get()));

	private RegistroMoradia() {
	}

	private static Item.Properties dica(Item.Properties p, String id) {
		return p.component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)))));
	}

	private static DeferredBlock<Block> bloco(String id, boolean madeira, Function<BlockBehaviour.Properties, Block> f) {
		DeferredBlock<Block> b = BLOCOS.registerBlock(id, p -> f.apply(p.mapColor(madeira ? MapColor.WOOD : MapColor.METAL).strength(1.2F).sound(madeira ? SoundType.WOOD : SoundType.METAL).noOcclusion()));
		ITENS.registerSimpleBlockItem(b, () -> dica(new Item.Properties(), id));
		return b;
	}

	public static void registrar(IEventBus modBus) {
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		CORPOS.register(modBus);
		DADOS.register(modBus);
		modBus.addListener((BlockEntityTypeAddBlocksEvent e) -> e.modify(BlockEntityType.SMOKER, FOGAO.get()));
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
