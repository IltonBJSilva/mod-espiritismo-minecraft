package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import com.mojang.serialization.Codec;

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
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.itens.AssentoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Semaforos;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Coisas da cidade viva: sinais, hospital, figuras das cenas de rua e o que o mundo guarda delas. */
public final class RegistroCidade {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MOD);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD);
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD);

	public static final DeferredBlock<Block> POSTE = bloco("poste_semaforo", PosteBlock::new), SEMAFORO = bloco("semaforo", p -> new SemaforoBlock(p.lightLevel(s -> s.getValue(SemaforoBlock.LUZ) == Semaforos.Luz.DESLIGADO ? 0 : 6))),
			PEDESTRE = bloco("semaforo_pedestre", p -> new SinalPedestreBlock(p.lightLevel(s -> s.getValue(SinalPedestreBlock.SINAL) == net.mcreator.modespiritismominecraft.espiritismo.metropole.Semaforos.Sinal.APAGADO ? 0 : 5))),
			MACA = bloco("maca_hospitalar", p -> new AssentoBlock(p, Shapes.or(Block.box(2.2, 9, 0, 13.8, 12.2, 16), Block.box(3, 0, 0, 13, 4, 16)), 12.2, "Maca com rodas. Quem se feriu deve ser levado pela equipe de socorro: no Brasil, o SAMU atende pelo 192.")),
			SORO = bloco("suporte_soro", p -> new BlocoOrientado(p, Block.box(4.5, 0, 4.5, 11.5, 16, 11.5), "Soro: no hospital, a medicina cuida do corpo. A prece ampara, mas não substitui o tratamento.")),
			CADEIRA = bloco("cadeira_espera", p -> new AssentoBlock(p, Shapes.or(Block.box(0.5, 5, 2.6, 15.5, 7.6, 13), Block.box(0.5, 7.6, 11.6, 15.5, 16, 14)), 7.8, "Sala de espera. Fazer companhia a quem espera também é caridade."));

	public static final Supplier<EntityType<FiguraEntity>> FIGURA = ENTIDADES.register("figura", () -> EntityType.Builder.<FiguraEntity>of(FiguraEntity::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).noSummon()
			.fireImmune().setTrackingRange(5).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false).build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD, "figura"))));

	/** No mundo: cruzamentos que já receberam os postes (uma vez só: o que o jogador tirar não volta). */
	public static final Supplier<AttachmentType<List<Long>>> ESQUINAS = DADOS.register("esquinas_com_sinal",
			() -> AttachmentType.<List<Long>>builder(() -> List.of()).serialize(Codec.LONG.listOf().fieldOf("valor")).build());
	/** No mundo: quem está no hospital e quem já teve alta e ainda não agradeceu. */
	static final Supplier<AttachmentType<List<Hospital.Internado>>> INTERNADOS = DADOS.register("internados",
			() -> AttachmentType.<List<Hospital.Internado>>builder(() -> List.of()).serialize(Hospital.Internado.CODEC.listOf().fieldOf("valor")).build());

	private RegistroCidade() {
	}

	private static DeferredBlock<Block> bloco(String id, Function<BlockBehaviour.Properties, Block> f) {
		DeferredBlock<Block> b = BLOCOS.registerBlock(id, p -> f.apply(p.mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL).noOcclusion()));
		ITENS.registerSimpleBlockItem(b, () -> new Item.Properties().component(DataComponents.LORE,
				new ItemLore(List.of(Component.translatable("tooltip." + MOD + "." + id).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))))));
		return b;
	}

	public static void registrar(IEventBus modBus) {
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		ENTIDADES.register(modBus);
		DADOS.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
