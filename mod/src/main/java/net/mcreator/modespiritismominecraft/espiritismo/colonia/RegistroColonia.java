package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.bus.api.IEventBus;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ColorParticleOption;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Supplier;

/** Registro da área "colonia": estado salvo de Nosso Lar, versão do traçado em cada chunk, geração do mundo e as folhas próprias. */
public final class RegistroColonia {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModEspiritismoMinecraftMod.MODID);

	/**
	 * Estado da cidade. {@code versao} = versão do traçado ({@link LayoutColonia#VERSAO}); {@code origem} = centro com y
	 * do chão (BlockPos.asLong). {@code indice} e {@code concluida} são do formato antigo (até a v3) e seguem no save.
	 */
	public record EstadoObra(int versao, long origem, int indice, boolean concluida) {
		public static final EstadoObra NENHUMA = new EstadoObra(0, 0L, 0, false);
		public static final Codec<EstadoObra> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("versao").forGetter(EstadoObra::versao),
				Codec.LONG.fieldOf("origem").forGetter(EstadoObra::origem), Codec.INT.fieldOf("indice").forGetter(EstadoObra::indice),
				Codec.BOOL.fieldOf("concluida").forGetter(EstadoObra::concluida)).apply(i, EstadoObra::new));

		public boolean existe() {
			return versao > 0;
		}
	}

	public static final DeferredRegister<net.minecraft.server.level.TicketType> TICKETS = DeferredRegister.create(net.minecraft.core.registries.Registries.TICKET_TYPE,
			ModEspiritismoMinecraftMod.MODID);
	/** Ticket de preparo: gera chunks em segundo plano para quem está chegando (aeróbus); expira sozinho em 20 s. */
	public static final Supplier<net.minecraft.server.level.TicketType> TICKET_PREPARO = TICKETS.register("colonia_preparo",
			() -> new net.minecraft.server.level.TicketType(400L, net.minecraft.server.level.TicketType.FLAG_LOADING));

	/**
	 * Ticket dos GameTests (ver {@code teste.AreaTeste}): carrega e simula (entidades ativas), sem expirar; separado do
	 * "forçado" do Minecraft, que o GameTestRunner usa e que um teste não pode soltar.
	 */
	public static final Supplier<net.minecraft.server.level.TicketType> TICKET_TESTE = TICKETS.register("teste_area",
			() -> new net.minecraft.server.level.TicketType(net.minecraft.server.level.TicketType.NO_TIMEOUT, net.minecraft.server.level.TicketType.FLAG_LOADING
					| net.minecraft.server.level.TicketType.FLAG_SIMULATION | net.minecraft.server.level.TicketType.FLAG_KEEP_DIMENSION_ACTIVE));

	public static final Supplier<AttachmentType<EstadoObra>> OBRA = ATTACHMENTS.register("colonia_obra",
			() -> AttachmentType.builder(() -> EstadoObra.NENHUMA).serialize(EstadoObra.CODEC.fieldOf("valor")).build());

	public static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, ModEspiritismoMinecraftMod.MODID);
	/** O aeróbus. Não usar noSave(): o Minecraft recusa montar em tipos assim; a entidade já diz que não é salva. */
	public static final Supplier<EntityType<AerobusEntity>> AEROBUS = entidade("aerobus",
			EntityType.Builder.<AerobusEntity>of(AerobusEntity::new, MobCategory.MISC).sized(3.5F, 3.1F).fireImmune().setTrackingRange(12).setUpdateInterval(1).setShouldReceiveVelocityUpdates(false));
	/** Quem espera na estação (só desenho). */
	public static final Supplier<EntityType<PontoAerobusEntity>> PONTO_AEROBUS = entidade("ponto_aerobus",
			EntityType.Builder.<PontoAerobusEntity>of(PontoAerobusEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).fireImmune().setTrackingRange(5).setUpdateInterval(40).setShouldReceiveVelocityUpdates(false));

	private static <T extends Entity> Supplier<EntityType<T>> entidade(String id, EntityType.Builder<T> b) {
		return ENTIDADES.register(id, () -> b.build(ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, id))));
	}

	/** Versão do traçado desenhado no chunk (0 = nenhum ou anterior à v4). */
	public static final Supplier<AttachmentType<Integer>> VERSAO_CHUNK = ATTACHMENTS.register("colonia_chunk", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("versao")).build());

	/** Centro da cidade (y = chão), enviado aos clientes para o feixe de luz no céu; (0,0,0) = desconhecido. */
	public static final Supplier<AttachmentType<net.minecraft.core.BlockPos>> CENTRO = ATTACHMENTS.register("colonia_centro",
			() -> AttachmentType.builder(() -> net.minecraft.core.BlockPos.ZERO).sync(net.minecraft.core.BlockPos.STREAM_CODEC).build());

	// ================================================================ Geração do mundo

	public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, ModEspiritismoMinecraftMod.MODID);
	public static final Supplier<Feature<?>> CIDADE = FEATURES.register("nosso_lar_cidade", GeracaoColonia.CidadeFeature::new);
	public static final DeferredRegister<PlacementModifierType<?>> COLOCACAO = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, ModEspiritismoMinecraftMod.MODID);
	public static final Supplier<PlacementModifierType<GeracaoColonia.ForaDaCidade>> FORA_DA_CIDADE = COLOCACAO.register("fora_da_cidade", () -> () -> GeracaoColonia.ForaDaCidade.CODEC);

	// ================================================================ Folhas lilases e alaranjadas

	public static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(ModEspiritismoMinecraftMod.MODID);
	public static final DeferredRegister.Items ITENS = DeferredRegister.createItems(ModEspiritismoMinecraftMod.MODID);
	public static final DeferredBlock<Block> FOLHAS_LILASES = folhas("folhas_lilases", 0xC9A2E8, MapColor.COLOR_PURPLE);
	public static final DeferredBlock<Block> FOLHAS_ALARANJADAS = folhas("folhas_alaranjadas", 0xF0A23C, MapColor.COLOR_ORANGE);

	private static DeferredBlock<Block> folhas(String id, int cor, MapColor mapa) {
		DeferredBlock<Block> b = BLOCOS.registerBlock(id, p -> new UntintedParticleLeavesBlock(0.02F, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFF000000 | cor), p),
				() -> BlockBehaviour.Properties.of().mapColor(mapa).strength(0.2F).sound(SoundType.CHERRY_LEAVES).noOcclusion().randomTicks().ignitedByLava().pushReaction(PushReaction.DESTROY)
						.isValidSpawn((s, l, p, t) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false).isRedstoneConductor((s, l, p) -> false));
		ITENS.registerSimpleBlockItem(b);
		return b;
	}

	private RegistroColonia() {
	}

	public static void registrar(IEventBus modBus) {
		ATTACHMENTS.register(modBus);
		TICKETS.register(modBus);
		ENTIDADES.register(modBus);
		ConfigCeu.registrar();
		FEATURES.register(modBus);
		COLOCACAO.register(modBus);
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		modBus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey()) {
				e.accept(FOLHAS_LILASES.get());
				e.accept(FOLHAS_ALARANJADAS.get());
			}
		});
	}
}
