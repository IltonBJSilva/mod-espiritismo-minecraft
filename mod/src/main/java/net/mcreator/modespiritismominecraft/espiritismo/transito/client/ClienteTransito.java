package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ModeloCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Veiculo;

/** Teclas de quem dirige, câmera mais afastada no carro e o som do motor. */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteTransito {
	private ClienteTransito() {
	}

	@SubscribeEvent
	public static void aoPassarTick(ClientTickEvent.Post event) {
		LocalPlayer p = Minecraft.getInstance().player;
		if (p != null && p.getVehicle() instanceof CarroEntity c && c.getControllingPassenger() == p) {
			Input i = p.input.keyPresses;
			c.dirigir(i.forward(), i.backward(), i.left(), i.right());
		}
	}

	@SubscribeEvent
	public static void camera(CalculateDetachedCameraDistanceEvent event) {
		LocalPlayer p = Minecraft.getInstance().player;
		if (p != null && p.getVehicle() instanceof Veiculo v)
			event.setDistance(Math.max(event.getDistance(), v.modelo().coletivo() || v.modelo() == ModeloCarro.CAMINHAO ? 10F : 6.5F));
	}

	@SubscribeEvent
	public static void aoSurgir(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide() && event.getEntity() instanceof Veiculo v)
			Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().play(new Motor((Entity) v, v)));
	}

	/** Ronco baixo que sobe de tom com a velocidade; o carro do jogador fica mudo sem motorista. */
	private static final class Motor extends AbstractTickableSoundInstance {
		private final Entity carro;
		private final Veiculo v;

		Motor(Entity carro, Veiculo v) {
			super(Sons.MOTOR_CARRO.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
			this.carro = carro;
			this.v = v;
			looping = true;
			delay = 0;
			volume = 0F;
			x = carro.getX();
			y = carro.getY();
			z = carro.getZ();
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}

		@Override
		public void tick() {
			if (carro.isRemoved()) {
				stop();
				return;
			}
			x = carro.getX();
			y = carro.getY() + 0.5;
			z = carro.getZ();
			float vel = Math.min(1F, v.rodagem().velocidade());
			boolean ligado = !v.modelo().leve() && (!(carro instanceof CarroEntity) || carro.isVehicle());
			volume += ((ligado ? 0.13F + 0.22F * vel : 0F) - volume) * 0.1F;
			pitch = (v.modelo().coletivo() || v.modelo() == ModeloCarro.CAMINHAO || v.modelo() == ModeloCarro.LIXO ? 0.6F : v.modelo() == ModeloCarro.MOTO ? 1.05F : v.modelo() == ModeloCarro.ANTIGO ? 0.9F : 0.75F) + 0.85F * vel;
		}
	}
}
