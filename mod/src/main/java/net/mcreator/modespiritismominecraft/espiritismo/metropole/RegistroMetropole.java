package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Optional;
import java.util.function.Supplier;

/** Registro das cidades grandes: blocos de rua, passos da geração e a regra que afasta vilas e templos. */
public final class RegistroMetropole {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	public static final DeferredRegister.Blocks BLOCOS = DeferredRegister.createBlocks(MOD);
	public static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);
	public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MOD);
	public static final DeferredRegister<StructurePlacementType<?>> COLOCACOES = DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, MOD);

	private static BlockBehaviour.Properties asfalto(BlockBehaviour.Properties p) {
		return p.mapColor(MapColor.COLOR_GRAY).strength(1.8F, 6F).sound(SoundType.STONE).requiresCorrectToolForDrops();
	}

	public static final DeferredBlock<Block> ASFALTO = bloco("asfalto"), AMARELO = bloco("asfalto_faixa_amarela"), BRANCO = bloco("asfalto_faixa_branca");
	public static final DeferredBlock<SlabBlock> LAJE = BLOCOS.registerBlock("laje_asfalto", SlabBlock::new, () -> asfalto(BlockBehaviour.Properties.of()));

	static {
		ITENS.registerSimpleBlockItem(LAJE);
	}

	private static DeferredBlock<Block> bloco(String id) {
		DeferredBlock<Block> b = BLOCOS.registerBlock(id, Block::new, () -> asfalto(BlockBehaviour.Properties.of()));
		ITENS.registerSimpleBlockItem(b);
		return b;
	}

	// ================================================================ Geração

	/** {@code fim}: false = terreno e estradas, antes das plantas; true = ruas e prédios, por último. */
	public static final class Passo extends Feature<NoneFeatureConfiguration> {
		private final boolean fim;
		public static final java.util.concurrent.atomic.AtomicLong CHUNKS = new java.util.concurrent.atomic.AtomicLong(), NANOS = new java.util.concurrent.atomic.AtomicLong(),
				MAXIMO = new java.util.concurrent.atomic.AtomicLong();

		Passo(boolean fim) {
			super(NoneFeatureConfiguration.CODEC);
			this.fim = fim;
		}

		@Override
		public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
			var nivel = ctx.level().getLevel();
			Malha m = Metropoles.malha(nivel);
			if (m == null)
				return false;
			int cx = ctx.origin().getX() >> 4, cz = ctx.origin().getZ() >> 4;
			if (!Desenho.toca(m, cx, cz))
				return false;
			long t0 = System.nanoTime();
			var alturas = Metropoles.alturas(ctx.chunkGenerator(), ctx.level(), nivel.getChunkSource().randomState());
			if (fim)
				Desenho.terminar(ctx.level(), m, alturas, cx, cz);
			else
				Desenho.preparar(ctx.level(), m, alturas, cx, cz);
			long dt = System.nanoTime() - t0;
			NANOS.addAndGet(dt);
			MAXIMO.accumulateAndGet(dt, Math::max);
			if (fim)
				CHUNKS.incrementAndGet();
			return true;
		}
	}

	public static final Supplier<Feature<?>> TERRENO = FEATURES.register("cidade_terreno", () -> new Passo(false)), PREDIOS = FEATURES.register("cidade_predios", () -> new Passo(true));

	/** Igual ao {@code random_spread}, mas desiste das posições dentro (ou coladas) das cidades grandes e das estradas. */
	public static final class ForaDasCidades extends RandomSpreadStructurePlacement {
		/** Separado porque um grupo de codec aceita no máximo oito campos. */
		private record Espalhar(int spacing, int separation, RandomSpreadType tipo, int folga) {
			static final MapCodec<Espalhar> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.intRange(0, 4096).fieldOf("spacing").forGetter(Espalhar::spacing),
					Codec.intRange(0, 4096).fieldOf("separation").forGetter(Espalhar::separation), RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(Espalhar::tipo),
					Codec.intRange(0, 16).optionalFieldOf("folga", 3).forGetter(Espalhar::folga)).apply(i, Espalhar::new));
		}

		public static final MapCodec<ForaDasCidades> CODEC = RecordCodecBuilder.mapCodec(i -> placementCodec(i)
				.and(Espalhar.CODEC.forGetter((ForaDasCidades p) -> new Espalhar(p.spacing(), p.separation(), p.spreadType(), p.folga)))
				.apply(i, (desvio, metodo, frequencia, sal, exclusao, e) -> new ForaDasCidades(desvio, metodo, frequencia, sal, exclusao, e.spacing, e.separation, e.tipo, e.folga)));
		private final int folga;

		public ForaDasCidades(Vec3i desvio, StructurePlacement.FrequencyReductionMethod metodo, float frequencia, int sal, Optional<StructurePlacement.ExclusionZone> exclusao, int spacing, int separation,
				RandomSpreadType tipo, int folga) {
			super(desvio, metodo, frequencia, sal, exclusao, spacing, separation, tipo);
			this.folga = folga;
		}

		@Override
		protected boolean isPlacementChunk(ChunkGeneratorStructureState estado, int x, int z) {
			return super.isPlacementChunk(estado, x, z) && !(ConfigMetropole.ligado() && Malha.de(estado.randomState(), estado.getLevelSeed()).ocupado(x, z, folga));
		}

		@Override
		public StructurePlacementType<?> type() {
			return FORA_DAS_CIDADES.get();
		}
	}

	public static final Supplier<StructurePlacementType<ForaDasCidades>> FORA_DAS_CIDADES = COLOCACOES.register("fora_das_cidades", () -> () -> ForaDasCidades.CODEC);

	private RegistroMetropole() {
	}

	public static void registrar(IEventBus modBus) {
		BLOCOS.register(modBus);
		ITENS.register(modBus);
		FEATURES.register(modBus);
		COLOCACOES.register(modBus);
		net.mcreator.modespiritismominecraft.espiritismo.transito.Transito.definirVias(new Trafego());
		modBus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				ITENS.getEntries().forEach(i -> e.accept(i.get()));
		});
	}
}
