package net.mcreator.modespiritismominecraft.espiritismo.som.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Som contínuo que entra e sai devagar. Pode ser "do ar" (sem posição), de um ponto (a posição desliza se mudar) ou
 * preso a uma entidade, como o aeróbus em cruzeiro: {@code Laco.seguir(aerobus, Sons.AEROBUS_CRUZEIRO.get(), 0.7F)}.
 */
public final class Laco extends AbstractTickableSoundInstance {
	private static final float PASSO = 1F / 60;
	private final float cheio;
	private final Entity dono;
	private Vec3 alvo;
	private float nivel, andando = 0.15F;
	private boolean saindo;

	private Laco(SoundEvent som, SoundSource categoria, float volume, Entity dono, Vec3 onde) {
		super(som, categoria, SoundInstance.createUnseededRandom());
		this.looping = true;
		this.delay = 0;
		this.volume = 0F;
		this.cheio = volume;
		this.dono = dono;
		this.alvo = onde;
		this.relative = onde == null;
		if (onde == null)
			this.attenuation = SoundInstance.Attenuation.NONE;
		else {
			this.x = onde.x;
			this.y = onde.y;
			this.z = onde.z;
		}
	}

	public static Laco doAr(SoundEvent som, float volume) {
		return new Laco(som, SoundSource.AMBIENT, volume, null, null);
	}

	public static Laco em(SoundEvent som, float volume, Vec3 onde) {
		return new Laco(som, SoundSource.AMBIENT, volume, null, onde);
	}

	/** Cria o laço que acompanha a entidade e some com ela. Tocar com {@code Minecraft.getInstance().getSoundManager().play(...)}. */
	public static Laco seguir(Entity e, SoundEvent som, float volume) {
		return new Laco(som, SoundSource.NEUTRAL, volume, e, e.position());
	}

	public void mover(Vec3 onde) {
		alvo = onde;
	}

	public void sair() {
		saindo = true;
	}

	public void voltar() {
		saindo = false;
	}

	@Override
	public boolean canStartSilent() {
		return true;
	}

	@Override
	public void tick() {
		if (dono != null) {
			// Parado na estação, o zumbido baixa; em viagem, volta.
			saindo = dono.isRemoved();
			andando += ((dono.position().distanceToSqr(x, y, z) > 0.0004 ? 1F : 0.15F) - andando) * 0.05F;
			x = dono.getX();
			y = dono.getY();
			z = dono.getZ();
		} else if (alvo != null) {
			x += (alvo.x - x) * 0.08;
			y += (alvo.y - y) * 0.08;
			z += (alvo.z - z) * 0.08;
		}
		nivel = Math.clamp(nivel + (saindo ? -PASSO : PASSO), 0F, 1F);
		volume = cheio * nivel * (dono == null ? 1F : andando);
		if (saindo && nivel <= 0F)
			stop();
	}
}
