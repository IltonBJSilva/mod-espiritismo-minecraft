package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.bus.api.IEventBus;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Supplier;

/** Registro da área "colonia": o progresso salvo da construção incremental de Nosso Lar (no próprio Level). */
public final class RegistroColonia {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModEspiritismoMinecraftMod.MODID);

	/**
	 * Estado da obra. {@code versao} = versão do traçado ({@link LayoutColonia#VERSAO}); {@code origem} = centro com y
	 * do chão (BlockPos.asLong); {@code indice} = próxima peça incremental; {@code concluida}.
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
	/**
	 * Ticket de chunk da obra: carrega (gera) o chunk em segundo plano, sem expirar sozinho e sem ser salvo, mantendo a dimensão ativa mesmo sem jogadores; a obra
	 * remove os seus tickets quando termina cada peça.
	 */
	public static final Supplier<net.minecraft.server.level.TicketType> TICKET_OBRA = TICKETS.register("colonia_obra",
			() -> new net.minecraft.server.level.TicketType(net.minecraft.server.level.TicketType.NO_TIMEOUT, net.minecraft.server.level.TicketType.FLAG_LOADING | net.minecraft.server.level.TicketType.FLAG_KEEP_DIMENSION_ACTIVE));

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

	private RegistroColonia() {
	}

	public static void registrar(IEventBus modBus) {
		ATTACHMENTS.register(modBus);
		TICKETS.register(modBus);
		ENTIDADES.register(modBus);
	}
}
