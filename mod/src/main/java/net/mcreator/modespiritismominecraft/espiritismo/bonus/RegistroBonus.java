package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import com.mojang.serialization.Codec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Dados salvos do bônus-hora: a ficha no jogador e os lares na colônia. */
public final class RegistroBonus {
	private static final DeferredRegister<AttachmentType<?>> ANEXOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModEspiritismoMinecraftMod.MODID);

	public static final Supplier<AttachmentType<DadosBonus>> DADOS = ANEXOS.register("bonus_hora", () -> AttachmentType.builder(DadosBonus::new).serialize(DadosBonus.CODEC.fieldOf("valor")).copyOnDeath().build());
	/** Em Nosso Lar: quem mora em qual casa (chave: UUID do jogador). */
	static final Supplier<AttachmentType<Map<String, LarNaColonia.Lar>>> LARES = ANEXOS.register("bonus_lares", () -> AttachmentType.<Map<String, LarNaColonia.Lar>>builder(() -> new HashMap<>())
			.serialize(Codec.unboundedMap(Codec.STRING, LarNaColonia.Lar.CODEC).<Map<String, LarNaColonia.Lar>>xmap(HashMap::new, m -> m).fieldOf("valor")).build());

	private RegistroBonus() {
	}

	public static void registrar(IEventBus modBus) {
		ANEXOS.register(modBus);
		Estados.AO_MUDAR.add(Bonus::mudouDeEstado);
	}
}
