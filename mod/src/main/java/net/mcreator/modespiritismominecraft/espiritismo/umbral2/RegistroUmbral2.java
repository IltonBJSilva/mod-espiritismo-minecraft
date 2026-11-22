package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import com.mojang.serialization.Codec;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.bus.api.IEventBus;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.codec.ByteBufCodecs;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;

/**
 * Registro da área "umbral2" (Umbral 2.0, PROMPT §26–27): attachments das necessidades espirituais subjetivas, da
 * região atual e dos dados do Vale/caravana/hospital. Os payloads ficam em {@link PacotesUmbral2} (evento próprio).
 * Linha no mod init: {@code net.mcreator.modespiritismominecraft.espiritismo.umbral2.RegistroUmbral2.registrar(modEventBus);}
 */
public final class RegistroUmbral2 {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModEspiritismoMinecraftMod.MODID);

	/** Necessidades subjetivas (sede, fome, frio, exaustão) em décimos (0–1000). Persistem e são sincronizadas só com o dono (HUD). */
	public static final Supplier<AttachmentType<Necessidades.Valores>> NECESSIDADES = ATTACHMENTS.register("umb2_necessidades",
			() -> AttachmentType.builder(() -> Necessidades.Valores.ZERO).serialize(Necessidades.Valores.CODEC.fieldOf("valor")).sync(RegistroUmbral2::soDono, Necessidades.Valores.STREAM_CODEC)
					.copyOnDeath().build());

	/** Região atual do Umbral ({@link Regiao#ordinal()}, -1 = fora do Umbral). Sincronizada com o dono (HUD, menu de pausa). */
	public static final Supplier<AttachmentType<Integer>> REGIAO = ATTACHMENTS.register("umb2_regiao",
			() -> AttachmentType.builder(() -> -1).serialize(Codec.INT.fieldOf("valor")).sync(RegistroUmbral2::soDono, ByteBufCodecs.VAR_INT).build());

	/**
	 * Dados do jogador (chave → número): aviso visto, preferência de ocultar o Vale, recusas, recuperação gradual
	 * pendente, convalescença, embarque em curso etc. Ver as constantes de cada classe.
	 */
	public static final Supplier<AttachmentType<Map<String, Long>>> DADOS = ATTACHMENTS.register("umb2_dados",
			() -> AttachmentType.<Map<String, Long>>builder(() -> new HashMap<>()).serialize(Codec.unboundedMap(Codec.STRING, Codec.LONG).<Map<String, Long>>xmap(HashMap::new, m -> m).fieldOf("valor"))
					.copyOnDeath().build());

	/** No Level: progresso das obras do Vale/Hospital e estado da caravana (chave → número). */
	public static final Supplier<AttachmentType<Map<String, Long>>> MUNDO = ATTACHMENTS.register("umb2_mundo",
			() -> AttachmentType.<Map<String, Long>>builder(() -> new HashMap<>()).serialize(Codec.unboundedMap(Codec.STRING, Codec.LONG).<Map<String, Long>>xmap(HashMap::new, m -> m).fieldOf("valor"))
					.build());

	private RegistroUmbral2() {
	}

	private static boolean soDono(IAttachmentHolder holder, ServerPlayer para) {
		return holder == para;
	}

	public static void registrar(IEventBus modBus) {
		ATTACHMENTS.register(modBus);
	}

	// ---------------------------------------------------------------- Acesso simples aos mapas

	public static long dado(net.minecraft.world.entity.player.Player p, String chave) {
		return p.getData(DADOS).getOrDefault(chave, 0L);
	}

	public static void dado(net.minecraft.world.entity.player.Player p, String chave, long valor) {
		Map<String, Long> m = p.getData(DADOS);
		Long antes = m.get(chave);
		if (antes != null && antes == valor)
			return;
		if (valor == 0L)
			m.remove(chave);
		else
			m.put(chave, valor);
		p.setData(DADOS, m);
	}

	public static long mundo(net.minecraft.server.level.ServerLevel l, String chave) {
		return l.getData(MUNDO).getOrDefault(chave, 0L);
	}

	public static boolean temMundo(net.minecraft.server.level.ServerLevel l, String chave) {
		return l.getData(MUNDO).containsKey(chave);
	}

	public static void mundo(net.minecraft.server.level.ServerLevel l, String chave, long valor) {
		Map<String, Long> m = l.getData(MUNDO);
		Long antes = m.get(chave);
		if (antes != null && antes == valor)
			return;
		m.put(chave, valor);
		l.setData(MUNDO, m);
	}
}
