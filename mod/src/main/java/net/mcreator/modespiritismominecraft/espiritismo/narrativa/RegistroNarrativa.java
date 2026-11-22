package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.mojang.serialization.Codec;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Registro da área "narrativa" (PROMPT V3 §17 e §19): itens, blocos, dados por jogador, campanha do servidor e pacotes.
 * Linha no mod init: {@code RegistroNarrativa.registrar(modEventBus);}
 */
public final class RegistroNarrativa {
	private RegistroNarrativa() {
	}

	public static final String MODID = ModEspiritismoMinecraftMod.MODID;
	public static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MODID);
	public static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MODID);
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);

	/** Dados de narrativa do jogador (histórias, agenda, mentor, mapa, reflexões): salvos e mantidos após a morte. */
	public static final Supplier<AttachmentType<DadosNarrativa>> DADOS = ATTACHMENTS.register("narrativa_dados",
			() -> AttachmentType.builder(DadosNarrativa::new).serialize(DadosNarrativa.CODEC.fieldOf("valor")).copyOnDeath().build());

	/** Campanha fraterna do servidor (no Overworld): "total", "numero" e "c:<uuid>" → doações de cada participante. */
	public static final Supplier<AttachmentType<Map<String, Long>>> CAMPANHA = ATTACHMENTS.register("narrativa_campanha",
			() -> AttachmentType.<Map<String, Long>>builder(() -> new HashMap<>())
					.serialize(Codec.unboundedMap(Codec.STRING, Codec.LONG).<Map<String, Long>>xmap(HashMap::new, m -> m).fieldOf("valor")).build());

	// ---------------------------------------------------------------- Blocos (formas para FACING = north)

	private static final VoxelShape FORMA_QUADRO = Shapes.or(Block.box(1, 0, 7, 3, 16, 9), Block.box(13, 0, 7, 15, 16, 9), Block.box(1, 5, 7.5, 15, 15, 8.5));
	private static final VoxelShape FORMA_CAIXA = Block.box(2, 0, 3, 14, 11, 13);

	public static final DeferredBlock<Block> QUADRO_AVISOS = BLOCOS.registerBlock("quadro_avisos",
			p -> new BlocosNarrativa.QuadroAvisosBlock(p.mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.WOOD).noOcclusion(), FORMA_QUADRO));
	public static final DeferredBlock<Block> CAIXA_DOACOES = BLOCOS.registerBlock("caixa_doacoes",
			p -> new BlocosNarrativa.CaixaDoacoesBlock(p.mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.WOOD).noOcclusion(), FORMA_CAIXA));

	// ---------------------------------------------------------------- Itens (ordem da aba criativa)

	public static final Map<String, DeferredItem<? extends Item>> TODOS = new LinkedHashMap<>();

	private static DeferredItem<Item> item(String id, Function<Item.Properties, Item> fabrica) {
		DeferredItem<Item> d = ITENS.registerItem(id, fabrica, () -> new Item.Properties().stacksTo(1));
		TODOS.put(id, d);
		return d;
	}

	public static final DeferredItem<Item> DIARIO = item("diario_jornada", p -> new ItensNarrativa.ItemDeAcao(p, sp -> Diario.abrir(sp, 0)));
	public static final DeferredItem<Item> MAPA = item("mapa_caminhos", p -> new ItensNarrativa.ItemDeAcao(p, Mapa::abrir));
	public static final DeferredItem<Item> FICHARIO = item("fichario_perguntas", p -> new ItensNarrativa.ItemDeAcao(p, ItensNarrativa::fichario));
	public static final DeferredItem<Item> MARCADOR = item("marcador_pagina", p -> new ItensNarrativa.ItemDeAcao(p, ItensNarrativa::marcador));
	public static final DeferredItem<Item> CARTAO = item("cartao_acolhimento", p -> new ItensNarrativa.ItemDeAcao(p, ItensNarrativa::cartao));
	public static final DeferredItem<Item> MANTA = item("manta_repouso", ItensNarrativa.MantaItem::new);
	public static final DeferredItem<Item> LIVRO_CONSOLO = item("livro_consolo", ItensNarrativa.LivroConsoloItem::new);
	public static final DeferredItem<Item> VIOLAO = item("violao", p -> new ItensNarrativa.ItemDeAcao(p, ItensNarrativa::violao));
	public static final DeferredItem<Item> SINALIZADOR = item("sinalizador_socorro", p -> new ItensNarrativa.ItemDeAcao(p, ItensNarrativa::sinalizar));
	public static final DeferredItem<?> QUADRO_AVISOS_ITEM = ITENS.registerSimpleBlockItem(QUADRO_AVISOS);
	public static final DeferredItem<?> CAIXA_DOACOES_ITEM = ITENS.registerSimpleBlockItem(CAIXA_DOACOES);

	public static void registrar(IEventBus modBus) {
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		ATTACHMENTS.register(modBus);
		modBus.addListener(PacotesNarrativa::registrar);
		modBus.addListener(RegistroNarrativa::aba);
		// Estados vividos (Diário) e marcos para o mentor.
		Estados.AO_MUDAR.add(Mentoria::aoMudarEstado);
	}

	private static void aba(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() != ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
			return;
		TODOS.values().forEach(i -> event.accept(i.get()));
		event.accept(QUADRO_AVISOS_ITEM.get());
		event.accept(CAIXA_DOACOES_ITEM.get());
	}
}
