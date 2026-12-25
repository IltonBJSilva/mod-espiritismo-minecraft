package net.mcreator.modespiritismominecraft.espiritismo.pessoas;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;

/**
 * Troca os aldeões das construções do mod por moradores com aparência humana, inclusive em mundos já criados: quem tem
 * papel do mod e quem mora nas vilas grandes do mod. As vilas comuns do Minecraft não são alteradas.
 */
@EventBusSubscriber
public final class EventosPessoas {
	private EventosPessoas() {
	}

	@SubscribeEvent
	public static void aoEntrar(EntityJoinLevelEvent event) {
		if (event.getEntity() instanceof Villager v && v.getType() == EntityType.VILLAGER && event.getLevel() instanceof ServerLevel sl)
			sl.getServer().schedule(sl.getServer().wrapRunnable(() -> {
				if (v.isAlive() && !v.isRemoved() && deveSerPessoa(sl, v))
					converter(v);
			}));
	}

	static boolean deveSerPessoa(ServerLevel sl, Villager v) {
		if (!v.getData(RegistroMundo.PAPEL).isEmpty() || v.hasCustomName() && v.getCustomName().getString().startsWith("Irmão famint"))
			return true;
		return sl.isLoaded(v.blockPosition()) && sl.structureManager().getStructureWithPieceAt(v.blockPosition(), RegistroMundo.VILAS_GRANDES).isValid();
	}

	/** Troca o aldeão por um morador, mantendo lugar, nome, profissão, trocas, papel, posto e a prova de caridade. */
	public static CidadaoEntity converter(Villager v) {
		return v.convertTo(RegistroPessoas.CIDADAO.get(), ConversionParams.single(v, false, false), c -> {
			c.setVillagerData(v.getVillagerData());
			c.setVillagerXp(v.getVillagerXp());
			if (v.getVillagerXp() > 0)
				c.setOffers(v.getOffers().copy());
			c.setGossips(v.getGossips());
			String papel = v.getData(RegistroMundo.PAPEL);
			c.setData(RegistroMundo.PAPEL, papel.isEmpty() ? "vila:morador" : papel);
			if (v.getData(RegistroMundo.POSTO) != 0L)
				c.setData(RegistroMundo.POSTO, v.getData(RegistroMundo.POSTO));
			if (v.hasHome())
				c.setHomeTo(v.getHomePosition(), v.getHomeRadius());
			if (!v.getData(Moralidade.FAMINTO).isEmpty()) {
				c.setData(Moralidade.FAMINTO, v.getData(Moralidade.FAMINTO));
				c.setData(Moralidade.FAMINTO_ATE, v.getData(Moralidade.FAMINTO_ATE));
			}
			c.setPersistenceRequired();
			c.vestir();
		});
	}
}
