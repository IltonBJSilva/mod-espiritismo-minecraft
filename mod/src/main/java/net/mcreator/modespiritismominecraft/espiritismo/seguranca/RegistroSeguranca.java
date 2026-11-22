package net.mcreator.modespiritismominecraft.espiritismo.seguranca;

import com.mojang.serialization.Codec;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.bus.api.IEventBus;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;

/**
 * Registro da área "estabilidade" (pacote {@code seguranca}): attachments do teleporte seguro e a configuração de
 * servidor. Linha no mod init: {@code net.mcreator.modespiritismominecraft.espiritismo.seguranca.RegistroSeguranca.registrar(modEventBus);}
 */
public final class RegistroSeguranca {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModEspiritismoMinecraftMod.MODID);

	/** No jogador: último ponto seguro conhecido por dimensão (id da dimensão → BlockPos.asLong). Sobrevive à morte. */
	public static final Supplier<AttachmentType<Map<String, Long>>> ULTIMO_SEGURO = ATTACHMENTS.register("ultimo_ponto_seguro",
			() -> AttachmentType.<Map<String, Long>>builder(() -> new HashMap<>()).serialize(Codec.unboundedMap(Codec.STRING, Codec.LONG).<Map<String, Long>>xmap(HashMap::new, m -> m).fieldOf("valor"))
					.copyOnDeath().build());

	private RegistroSeguranca() {
	}

	public static void registrar(IEventBus modBus) {
		ATTACHMENTS.register(modBus);
		ConfigEspiritismo.registrar();
	}
}
