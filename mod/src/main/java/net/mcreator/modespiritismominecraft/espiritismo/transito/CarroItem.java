package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/** Coloca o carro no chão, virado para onde a pessoa olha. */
public class CarroItem extends Item {
	private final VarianteCarro variante;

	public CarroItem(VarianteCarro variante, Item.Properties p) {
		super(p);
		this.variante = variante;
	}

	public VarianteCarro variante() {
		return variante;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		BlockHitResult alvo = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (alvo.getType() == HitResult.Type.MISS)
			return InteractionResult.PASS;
		if (!(level instanceof ServerLevel sl))
			return InteractionResult.SUCCESS;
		ItemStack pilha = player.getItemInHand(hand);
		if (!level.getFluidState(alvo.getBlockPos()).isEmpty() || colocar(sl, alvo.getLocation(), player.getYRot(), player, pilha) == null) {
			player.sendOverlayMessage(Component.literal("Não há espaço para o carro aqui. Escolha um lugar aberto e plano.").withStyle(ChatFormatting.GRAY));
			return InteractionResult.FAIL;
		}
		pilha.consume(1, player);
		player.awardStat(Stats.ITEM_USED.get(this));
		return InteractionResult.SUCCESS_SERVER;
	}

	/** Põe o carro no lugar; null se não couber. */
	@Nullable
	public CarroEntity colocar(ServerLevel level, Vec3 onde, float yaw, @Nullable Player dono, ItemStack pilha) {
		CarroEntity c = new CarroEntity(RegistroTransito.CARRO.get(), level);
		c.preparar(variante, dono == null ? null : dono.getUUID());
		c.setCustomName(pilha.get(DataComponents.CUSTOM_NAME));
		c.recuperar(pilha);
		c.snapTo(onde.x, onde.y + 0.01, onde.z, yaw, 0F);
		if (!level.noCollision(c, c.getBoundingBox()) || !level.addFreshEntity(c))
			return null;
		level.gameEvent(dono, GameEvent.ENTITY_PLACE, onde);
		level.playSound(null, c.blockPosition(), SoundEvents.METAL_PLACE, SoundSource.NEUTRAL, 0.8F, 0.8F);
		return c;
	}
}
