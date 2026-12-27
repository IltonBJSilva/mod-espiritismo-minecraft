package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import com.mojang.serialization.Codec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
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
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Registro da área "viagem": rodoviária, ônibus entre cidades e metrô. */
public final class RegistroViagem {
	private static final String MODID = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MODID);
	private static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MODID);
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
	private static final DeferredRegister<TicketType> TICKETS = DeferredRegister.create(Registries.TICKET_TYPE, MODID);

	/** Prepara o lugar de chegada em segundo plano; expira sozinho. */
	static final Supplier<TicketType> TICKET = TICKETS.register("viagem_chegada", () -> new TicketType(200L, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION));

	public static final Supplier<EntityType<RodoviarioEntity>> RODOVIARIO = entidade("rodoviario",
			EntityType.Builder.<RodoviarioEntity>of(RodoviarioEntity::new, MobCategory.MISC).sized(1.94F, 1.75F).noSummon().fireImmune().setTrackingRange(8).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false));

	public static final Supplier<EntityType<TremEntity>> TREM = entidade("trem_metro",
			EntityType.Builder.<TremEntity>of(TremEntity::new, MobCategory.MISC).sized(2.62F, 2.85F).noSummon().fireImmune().setTrackingRange(8).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false));

	public static final DeferredBlock<Block> PAINEL_PARTIDAS = bloco("painel_partidas", 9, p -> new BlocoViagem(p, Shapes.or(Block.box(-5, 0, 5, 21, 1.5, 11), Block.box(-5, 8, 6, 21, 32, 10)), Viagem::abrirPainel));

	public static final DeferredBlock<Block> TOTEM_METRO = bloco("totem_metro", 13, p -> new BlocoViagem(p, Shapes.or(Block.box(5, 0, 5, 11, 1.2, 11), Block.box(7, 1.2, 7, 9, 21, 9), Block.box(-6, 21, 5.6, 22, 32, 10.4)), null));
	public static final DeferredBlock<Block> PAINEL_METRO = bloco("painel_metro", 9, p -> new BlocoViagem(p.noCollision(), Block.box(-8, 0, 14, 24, 16, 16), Metro::abrirMapa));
	public static final DeferredBlock<Block> TRILHO = bloco("trilho_metro", 0, p -> new BlocoViagem(p, Block.box(0, 0, 0, 16, 5, 16), null));
	public static final DeferredBlock<Block> GUARDA_CORPO = bloco("guarda_corpo_metro", 0, p -> new BlocoViagem(p, Block.box(0, 0, 14, 16, 17.6, 16), null));

	/** Passagem comprada e onde o jogador embarcou (vale também se o jogo fechar no meio da viagem). */
	static final Supplier<AttachmentType<Bilhete>> BILHETE = DADOS.register("bilhete_de_viagem", () -> AttachmentType.builder(() -> Bilhete.NENHUM).serialize(Bilhete.CODEC.fieldOf("valor")).copyOnDeath().build());
	/** No mundo: rodoviárias que já receberam o painel (uma vez só: o que o jogador tirar não volta). */
	static final Supplier<AttachmentType<List<Long>>> PAINEIS = DADOS.register("paineis_de_partidas", () -> AttachmentType.<List<Long>>builder(() -> List.of()).serialize(Codec.LONG.listOf().fieldOf("valor")).build());

	/** No mundo: em que pé está cada estação de metrô. */
	static final Supplier<AttachmentType<List<Metro.Registro>>> ESTACOES = DADOS.register("estacoes_de_metro", () -> AttachmentType.<List<Metro.Registro>>builder(() -> List.of()).serialize(Metro.Registro.CODEC.listOf().fieldOf("valor")).build());

	private RegistroViagem() {
	}

	static Identifier id(String nome) {
		return Identifier.fromNamespaceAndPath(MODID, nome);
	}

	private static DeferredBlock<Block> bloco(String nome, int luz, Function<BlockBehaviour.Properties, Block> f) {
		DeferredBlock<Block> b = BLOCOS.registerBlock(nome, p -> f.apply(p.mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL).noOcclusion().lightLevel(s -> luz)));
		ITENS.registerSimpleBlockItem(b, () -> new Item.Properties().component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("tooltip." + MODID + "." + nome).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))))));
		return b;
	}

	private static <T extends Entity> Supplier<EntityType<T>> entidade(String nome, EntityType.Builder<T> b) {
		return ENTIDADES.register(nome, () -> b.build(ResourceKey.create(Registries.ENTITY_TYPE, id(nome))));
	}

	public static void registrar(IEventBus modBus) {
		Ligacoes.registrar();
		ENTIDADES.register(modBus);
		BLOCOS.register(modBus);
		DADOS.register(modBus);
		TICKETS.register(modBus);
		ITENS.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
