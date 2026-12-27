package net.mcreator.modespiritismominecraft.espiritismo.leis;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Supplier;

/** Dados salvos das leis morais. */
public final class RegistroLeis {
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModEspiritismoMinecraftMod.MODID);

	/** No jogador: o que ele viveu em cada lei. */
	public static final Supplier<AttachmentType<CadernoLeis>> CADERNO = DADOS.register("leis_vividas", () -> AttachmentType.builder(() -> new CadernoLeis()).serialize(CadernoLeis.CODEC.fieldOf("valor")).copyOnDeath().build());

	private RegistroLeis() {
	}

	public static void registrar(IEventBus modBus) {
		DADOS.register(modBus);
		net.mcreator.modespiritismominecraft.espiritismo.vidas.RegistroVidas.registrar(modBus);
	}
}
