package net.mcreator.modespiritismominecraft.espiritismo.depuracao;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.PopulacaoApi;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModTabs;

/**
 * Ferramenta do Desenvolvedor: clique abre o menu de testes ({@link Acoes}); clique numa entidade, ou agachado num bloco,
 * mostra a ficha técnica. Só funciona para operador ("trapaças" ligadas); não tem receita.
 */
@EventBusSubscriber
public final class Ferramenta {
	public static final DeferredRegister.Items ITENS = DeferredRegister.createItems(ModEspiritismoMinecraftMod.MODID);
	public static final DeferredItem<Item> ITEM = ITENS.registerItem("ferramenta_dev", ItemFerramenta::new, () -> new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));

	private Ferramenta() {
	}

	public static void registrar(IEventBus modBus) {
		ITENS.register(modBus);
		modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
			if (e.getTabKey() == ModEspiritismoMinecraftModTabs.MOD_ESPIRITISMO.getKey())
				e.accept(ITEM.get());
		});
	}

	public static boolean permitido(Player p) {
		return p.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	/** Como {@link #permitido}, mas explica ao jogador o que fazer. */
	static boolean conferir(ServerPlayer p) {
		if (permitido(p))
			return true;
		p.sendSystemMessage(Component.literal("A Ferramenta do Desenvolvedor precisa de trapaças ligadas. Crie o mundo com \"Permitir trapaças\" ou, neste mundo, aperte Esc, \"Abrir para LAN\", e ligue as trapaças.")
				.withStyle(ChatFormatting.YELLOW));
		return false;
	}

	private static final class ItemFerramenta extends Item {
		ItemFerramenta(Item.Properties p) {
			super(p);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (player instanceof ServerPlayer sp)
				Acoes.abrir(sp);
			return InteractionResult.SUCCESS;
		}

		@Override
		public InteractionResult useOn(UseOnContext c) {
			if (c.getPlayer() == null || !c.getPlayer().isShiftKeyDown())
				return InteractionResult.PASS;
			if (c.getPlayer() instanceof ServerPlayer sp && conferir(sp))
				bloco(sp, c.getClickedPos());
			return InteractionResult.SUCCESS;
		}

		@Override
		public boolean isFoil(ItemStack pilha) {
			return false;
		}
	}

	/** Antes dos outros ouvintes: com a ferramenta na mão o clique inspeciona, não conversa. */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void inspecionar(PlayerInteractEvent.EntityInteract e) {
		if (!e.getItemStack().is(ITEM.get()))
			return;
		e.setCanceled(true);
		e.setCancellationResult(InteractionResult.SUCCESS);
		if (e.getEntity() instanceof ServerPlayer sp && conferir(sp))
			entidade(sp, e.getTarget());
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("espiritismo_dev").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(c -> {
			ServerPlayer p = c.getSource().getPlayerOrException();
			if (!p.getInventory().hasAnyMatching(s -> s.is(ITEM.get())))
				p.getInventory().add(new ItemStack(ITEM.get()));
			Acoes.abrir(p);
			return 1;
		}).then(Commands.literal("conferir").executes(c -> {
			Diagnostico.rodar(c.getSource().getPlayerOrException());
			return 1;
		})));
	}

	// ================================================================ Fichas

	static void titulo(ServerPlayer p, String s) {
		p.sendSystemMessage(Component.literal("⚙ " + s).withStyle(ChatFormatting.AQUA));
	}

	static void linha(ServerPlayer p, String nome, Object valor) {
		p.sendSystemMessage(Component.literal("  " + nome + ": ").withStyle(ChatFormatting.GRAY).append(Component.literal(String.valueOf(valor)).withStyle(ChatFormatting.WHITE)));
	}

	private static void entidade(ServerPlayer p, Entity e) {
		titulo(p, e.getName().getString());
		linha(p, "Tipo", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()));
		linha(p, "Posição", e.blockPosition().toShortString());
		linha(p, "UUID", e.getUUID());
		if (e instanceof LivingEntity l)
			linha(p, "Vida", l.getHealth() + "/" + l.getMaxHealth());
		Perfil perfil = PopulacaoApi.perfil(e);
		if (perfil != null)
			linha(p, "Perfil", perfil.id() + " (" + perfil.tipo() + "), fonte: " + perfil.fonte());
		if (!e.entityTags().isEmpty())
			linha(p, "Etiquetas", e.entityTags());
	}

	private static void bloco(ServerPlayer p, BlockPos pos) {
		BlockState s = p.level().getBlockState(pos);
		titulo(p, s.getBlock().getName().getString());
		linha(p, "Bloco", s);
		linha(p, "Posição", pos.toShortString() + " em " + p.level().dimension().identifier());
		var be = p.level().getBlockEntity(pos);
		if (be != null)
			linha(p, "Dados", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()));
		linha(p, "Bioma", p.level().getBiome(pos).getRegisteredName());
		Lugares.Lugar l = Lugares.atual(p);
		linha(p, "Lugar do mod", l == null ? "nenhum" : l.nome() + " (" + l.id() + ")");
	}
}
