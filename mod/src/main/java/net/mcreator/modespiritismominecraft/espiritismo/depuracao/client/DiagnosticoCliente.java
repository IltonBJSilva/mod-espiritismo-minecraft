package net.mcreator.modespiritismominecraft.espiritismo.depuracao.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Diagnostico;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.PacotesDev;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Metade da conferência que só o cliente enxerga: nomes traduzidos, modelos dos itens, sons; mostra e grava o resultado. */
public final class DiagnosticoCliente {
	private static final int NO_CHAT = 12;

	private DiagnosticoCliente() {
	}

	public static void mostrar(PacotesDev.Relatorio servidor) {
		Minecraft mc = Minecraft.getInstance();
		List<String> l = new ArrayList<>(servidor.problemas());
		int n = servidor.conferidos();
		for (Item i : BuiltInRegistries.ITEM) {
			Identifier id = BuiltInRegistries.ITEM.getKey(i);
			if (!Diagnostico.doMod(id))
				continue;
			n++;
			if (!I18n.exists(i.getDescriptionId()))
				l.add("Item sem nome: " + id);
			Identifier modelo = i.components().get(DataComponents.ITEM_MODEL);
			if (modelo == null || mc.getResourceManager().getResource(modelo.withPath(s -> "items/" + s + ".json")).isEmpty())
				l.add("Item sem modelo: " + id);
		}
		for (var b : BuiltInRegistries.BLOCK) {
			Identifier id = BuiltInRegistries.BLOCK.getKey(b);
			if (!Diagnostico.doMod(id))
				continue;
			n++;
			if (!I18n.exists(b.getDescriptionId()))
				l.add("Bloco sem nome: " + id);
			if (mc.getResourceManager().getResource(id.withPath(s -> "blockstates/" + s + ".json")).isEmpty())
				l.add("Bloco sem modelo: " + id);
		}
		for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
			Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(t);
			if (!Diagnostico.doMod(id))
				continue;
			n++;
			if (!I18n.exists(t.getDescriptionId()))
				l.add("Entidade sem nome: " + id);
		}
		for (var s : BuiltInRegistries.SOUND_EVENT) {
			Identifier id = BuiltInRegistries.SOUND_EVENT.getKey(s);
			if (!Diagnostico.doMod(id))
				continue;
			n++;
			if (mc.getSoundManager().getSoundEvent(id) == null)
				l.add("Som sem arquivo: " + id);
		}
		Path arq = mc.gameDirectory.toPath().resolve("logs").resolve("espiritismo_diagnostico.txt");
		String onde;
		try {
			Files.createDirectories(arq.getParent());
			Files.writeString(arq, "Conferência do Mod Espiritismo, " + LocalDateTime.now().withNano(0) + "\n" + n + " coisas conferidas, " + l.size() + " problemas\n\n" + String.join("\n", l) + "\n");
			onde = "Relatório: " + arq.toAbsolutePath().normalize();
		} catch (IOException e) {
			onde = "Não foi possível gravar o relatório: " + e;
		}
		linha(n + " coisas conferidas: " + (l.isEmpty() ? "nenhum problema." : l.size() + " problema(s)."), l.isEmpty() ? ChatFormatting.GREEN : ChatFormatting.YELLOW);
		l.stream().limit(NO_CHAT).forEach(s -> linha("  " + s, ChatFormatting.RED));
		if (l.size() > NO_CHAT)
			linha("  … e mais " + (l.size() - NO_CHAT) + " no arquivo.", ChatFormatting.GRAY);
		linha(onde, ChatFormatting.GRAY);
	}

	private static void linha(String s, ChatFormatting cor) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null)
			mc.player.sendSystemMessage(Component.literal("⚙ " + s).withStyle(cor));
	}
}
