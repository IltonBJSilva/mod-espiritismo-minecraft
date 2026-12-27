package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import com.mojang.serialization.Codec;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.bus.api.IEventBus;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Supplier;

/**
 * Registro da área "mediunidade": attachments (faculdades, perfil, desenvolvimento, aparência) e pacotes.
 * Chamado por {@code npc.RegistroNpc.registrar} (sem linha nova no mod init).
 */
public final class RegistroMediunidade {
	public static final String MODID = ModEspiritismoMinecraftMod.MODID;

	public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);

	/** Faculdades (máscara de bits de {@link Faculdade}). Salva, sobrevive à morte/reencarnação; sincronizada SÓ com o dono. */
	public static final Supplier<AttachmentType<Integer>> FACULDADES = ATTACHMENTS.register("mediunidade_faculdades",
			() -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("valor")).sync(RegistroMediunidade::soDono, ByteBufCodecs.VAR_INT).copyOnDeath().build());

	/** Perfil de nascimento (índice de {@link PerfilMediunico}); -1 = ainda não definido. Sincronizado só com o dono. */
	public static final Supplier<AttachmentType<Integer>> PERFIL = ATTACHMENTS.register("mediunidade_perfil",
			() -> AttachmentType.builder(() -> -1).serialize(Codec.INT.fieldOf("valor")).sync(RegistroMediunidade::soDono, ByteBufCodecs.VAR_INT).copyOnDeath().build());

	/** Desenvolvimento da faculdade (0–100) pelo exercício disciplinado. Sincronizado só com o dono. */
	public static final Supplier<AttachmentType<Integer>> DESENVOLVIMENTO = ATTACHMENTS.register("mediunidade_desenvolvimento",
			() -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("valor")).sync(RegistroMediunidade::soDono, ByteBufCodecs.VAR_INT).copyOnDeath().build());

	/** Chave de teste "Ver todos os Espíritos" (Ferramenta do Desenvolvedor). Não é salva: volta desligada. */
	public static final Supplier<AttachmentType<Boolean>> VER_TODOS = ATTACHMENTS.register("mediunidade_ver_todos",
			() -> AttachmentType.builder(() -> false).sync(RegistroMediunidade::soDono, ByteBufCodecs.BOOL).build());

	/**
	 * Aparência espiritual (índice de {@link Aparencia}). Calculada no servidor e sincronizada com TODOS que veem o
	 * jogador (§5.4) — é só o nível visual, nunca a moralidade em si. Não é salva (recalculada a cada segundo).
	 */
	public static final Supplier<AttachmentType<Integer>> APARENCIA = ATTACHMENTS.register("aparencia_espiritual",
			() -> AttachmentType.builder(() -> 0).sync(RegistroMediunidade::paraTodos, ByteBufCodecs.VAR_INT).build());

	private RegistroMediunidade() {
	}

	/** Regra de sincronização das faculdades/perfil: só o próprio jogador recebe (testada nos GameTests). */
	public static boolean soDono(IAttachmentHolder holder, ServerPlayer para) {
		return holder == para;
	}

	/** Regra de sincronização da aparência: todos que acompanham o jogador recebem (§5.4). */
	public static boolean paraTodos(IAttachmentHolder holder, ServerPlayer para) {
		return true;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MODID, path);
	}

	public static void registrar(IEventBus modBus) {
		ATTACHMENTS.register(modBus);
		modBus.addListener(RegistroMediunidade::pacotes);
	}

	// ---------------------------------------------------------------- Pacotes

	/** Servidor → cliente: abrir a tela de perfil de nascimento. */
	public record AbrirPerfil() implements CustomPacketPayload {
		public static final Type<AbrirPerfil> TYPE = new Type<>(id("abrir_perfil_mediunico"));
		public static final StreamCodec<RegistryFriendlyByteBuf, AbrirPerfil> CODEC = StreamCodec.unit(new AbrirPerfil());

		@Override
		public Type<AbrirPerfil> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: escolha do perfil (-1 = sorteio). O servidor valida (uma vez só). */
	public record EscolherPerfil(int opcao) implements CustomPacketPayload {
		public static final Type<EscolherPerfil> TYPE = new Type<>(id("escolher_perfil_mediunico"));
		public static final StreamCodec<RegistryFriendlyByteBuf, EscolherPerfil> CODEC = ByteBufCodecs.VAR_INT.map(EscolherPerfil::new, EscolherPerfil::opcao).cast();

		@Override
		public Type<EscolherPerfil> type() {
			return TYPE;
		}
	}

	private static void pacotes(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(MODID).versioned("1");
		r.playToClient(AbrirPerfil.TYPE, AbrirPerfil.CODEC, (msg, ctx) -> ctx.enqueueWork(Cliente::abrirPerfil));
		r.playToServer(EscolherPerfil.TYPE, EscolherPerfil.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer sp)
				Mediunidade.escolherPerfil(sp, msg.opcao());
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	static final class Cliente {
		static void abrirPerfil() {
			net.mcreator.modespiritismominecraft.espiritismo.mediunidade.client.TelaPerfilMediunico.pedirAbertura();
		}
	}
}
