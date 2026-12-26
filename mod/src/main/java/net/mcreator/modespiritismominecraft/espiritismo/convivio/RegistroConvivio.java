package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import com.mojang.serialization.Codec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;
import java.util.function.Supplier;

/** Dados salvos da convivência nas cidades. */
public final class RegistroConvivio {
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModEspiritismoMinecraftMod.MODID);

	/** No jogador: o que cada morador guarda dele. */
	public static final Supplier<AttachmentType<Vinculo.Todos>> VINCULOS = DADOS.register("vinculos_moradores",
			() -> AttachmentType.builder(Vinculo.Todos::new).serialize(Vinculo.Todos.CODEC.fieldOf("valor")).copyOnDeath().build());
	/** No mundo: o que se comenta nas cidades. */
	static final Supplier<AttachmentType<List<Cidades.Noticia>>> NOTICIAS = DADOS.register("noticias_cidades",
			() -> AttachmentType.<List<Cidades.Noticia>>builder(() -> List.of()).serialize(Codec.list(Cidades.Noticia.CODEC).fieldOf("valor")).build());

	private RegistroConvivio() {
	}

	public static void registrar(IEventBus modBus) {
		DADOS.register(modBus);
	}
}
