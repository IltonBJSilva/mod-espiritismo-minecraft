package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.List;
import java.util.function.Supplier;

/** Dados salvos e o objeto das vidas passadas. */
public final class RegistroVidas {
	private static final String MOD = ModEspiritismoMinecraftMod.MODID;
	private static final DeferredRegister<AttachmentType<?>> DADOS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MOD);
	private static final DeferredRegister.Items ITENS = DeferredRegister.createItems(MOD);

	/** No jogador: as vidas que viveu e as pessoas ligadas a ele. */
	public static final Supplier<AttachmentType<Vidas>> VIDAS = DADOS.register("vidas_passadas", () -> AttachmentType.builder(() -> new Vidas()).serialize(Vidas.CODEC.fieldOf("valor")).copyOnDeath().build());

	/** Um objeto que ninguém sabe de quem foi. */
	public static final DeferredItem<Item> CAIXINHA = ITENS.registerItem("caixinha_musica", p -> new CaixinhaItem(
			p.stacksTo(1).component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("tooltip." + MOD + ".caixinha_musica").withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)))))));

	private RegistroVidas() {
	}

	public static void registrar(IEventBus modBus) {
		DADOS.register(modBus);
		ITENS.register(modBus);
	}
}
