package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Treino de volitação sobre o lago do Bosque, longe das ruas: no livro, quem já consegue volitar evita fazê-lo na cidade, por respeito a
 * quem ainda não pode (Nosso Lar, cap. 50). O treino e os anéis são do jogo. O voo existe só durante o percurso e nunca vai para o disco.
 */
@EventBusSubscriber
public final class Volitacao {
	private static final Identifier VOO = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "treino_volitacao");
	/** Anéis a partir do marco: {à direita de quem olha para a frente, altura, adiante}. Uma volta que termina onde começou. */
	private static final int[][] ANEIS = {{0, 5, 10}, {8, 8, 22}, {20, 11, 32}, {36, 13, 38}, {52, 14, 34}, {60, 12, 24}, {50, 9, 16}, {36, 8, 20}, {22, 7, 17}, {8, 5, 9}};
	public static final double RAIO = 2.6;
	static final int PRAZO = 20 * 90, LONGE = 34;

	private static final class Voo {
		BlockPos marco;
		List<Vec3> aneis;
		int proximo;
		long inicio;
	}

	private static final Map<UUID, Voo> VOANDO = new HashMap<>();

	private Volitacao() {
	}

	/** Centros dos anéis de um marco com a frente {@code frente}. */
	public static List<Vec3> percurso(BlockPos marco, Direction frente) {
		Direction lado = frente.getClockWise();
		List<Vec3> v = new ArrayList<>();
		for (int[] a : ANEIS)
			v.add(Vec3.atCenterOf(marco.relative(lado, a[0]).relative(frente, a[2]).above(a[1])));
		return v;
	}

	public static boolean voando(ServerPlayer p) {
		return VOANDO.containsKey(p.getUUID());
	}

	private static void contar(ServerPlayer p, BlockPos marco, int proximo, String aviso, boolean fim) {
		CompoundTag t = new CompoundTag();
		t.putInt("proximo", proximo);
		t.putInt("total", ANEIS.length);
		t.putString("aviso", aviso);
		t.putBoolean("fim", fim);
		Pacotes.enviar(p, marco, Pacotes.VOO, t);
	}

	static boolean comecar(ServerPlayer p, BlockPos marco) {
		if (Horas.total(p) < Horas.PARA_VOLITAR || voando(p) || p.isPassenger())
			return false;
		Voo v = new Voo();
		v.marco = marco.immutable();
		v.aneis = percurso(marco, p.level().getBlockState(marco).getValue(AparelhoBlock.FACING));
		v.inicio = p.level().getGameTime();
		VOANDO.put(p.getUUID(), v);
		var at = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
		if (at != null)
			at.addOrUpdateTransientModifier(new AttributeModifier(VOO, 1, AttributeModifier.Operation.ADD_VALUE));
		p.setDeltaMovement(p.getDeltaMovement().add(0, .8, 0));
		p.hurtMarked = true;
		Sons.passe(p);
		contar(p, v.marco, 0, "Pense no lugar aonde quer ir", false);
		return true;
	}

	/** Encerra com suavidade: quem está no alto desce devagar. */
	static void terminar(ServerPlayer p, String aviso) {
		Voo v = VOANDO.remove(p.getUUID());
		if (v == null)
			return;
		var at = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
		if (at != null)
			at.removeModifier(VOO);
		if (!p.isCreative() && !p.isSpectator()) {
			p.getAbilities().flying = false;
			p.onUpdateAbilities();
			p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0, true, false));
		}
		p.fallDistance = 0;
		contar(p, v.marco, v.proximo, aviso, true);
	}

	@SubscribeEvent
	public static void tick(PlayerTickEvent.Post event) {
		if (event.getEntity() instanceof ServerPlayer p)
			passo(p);
	}

	static void passo(ServerPlayer p) {
		Voo v = VOANDO.get(p.getUUID());
		if (v == null)
			return;
		long t = p.level().getGameTime() - v.inicio;
		if (!p.isAlive() || p.isSpectator() || AparelhoBlock.em(p.level(), v.marco) != Aparelho.VOLITACAO) {
			terminar(p, "O treino terminou");
			return;
		}
		p.fallDistance = 0;
		if (t == 8) {
			p.getAbilities().flying = true;
			p.onUpdateAbilities();
		}
		if (t > PRAZO) {
			terminar(p, "Por hoje basta. Tente de novo quando quiser");
			return;
		}
		Vec3 meio = p.position().add(0, p.getBbHeight() / 2, 0), alvo = v.aneis.get(v.proximo), antes = v.proximo == 0 ? Vec3.atCenterOf(v.marco) : v.aneis.get(v.proximo - 1);
		if (meio.distanceTo(alvo) < RAIO) {
			v.proximo++;
			p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1F, .8F + v.proximo * .08F);
			if (v.proximo < v.aneis.size())
				contar(p, v.marco, v.proximo, "", false);
			else {
				long melhor = DadosNarrativa.valor(p, "lar_voo_melhor", 0);
				if (melhor == 0 || t < melhor)
					DadosNarrativa.definir(p, "lar_voo_melhor", Math.max(1, t));
				Sons.missaoConcluida(p);
				terminar(p, melhor > 0 && t < melhor ? "Volta completa, a mais leve até aqui" : "Volta completa");
			}
		} else if (meio.distanceTo(alvo) > alvo.distanceTo(antes) + LONGE)
			terminar(p, "Longe demais do percurso: o treino terminou");
	}

	@SubscribeEvent
	public static void saiu(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			terminar(p, "");
	}

	@SubscribeEvent
	public static void mudouDePlano(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			terminar(p, "O treino terminou");
	}

	/** Cada mundo aberto começa sem ninguém voando. */
	@SubscribeEvent
	public static void parou(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
		VOANDO.clear();
	}
}
