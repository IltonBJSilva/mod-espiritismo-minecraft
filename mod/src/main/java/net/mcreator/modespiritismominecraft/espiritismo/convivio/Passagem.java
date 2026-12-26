package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.Festas;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.npc.Prece;
import net.mcreator.modespiritismominecraft.espiritismo.transito.PedestreEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Transito;

import java.util.ArrayList;
import java.util.List;

/** O relógio da vida dos moradores: chama cada cena, com folga, só em volta dos jogadores. */
@EventBusSubscriber
public final class Passagem {
	static {
		Prece.AO_ORAR.add(Ambientes::aoOrar);
	}

	private Passagem() {
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD)
			return;
		long t = l.getGameTime();
		if (t % 20 == 7)
			EmCasa.passar(l, t);
		if (t % 40 == 17 && ConfigGente.espiritual())
			for (ServerPlayer p : l.players())
				if (Ambientes.percebe(p))
					Ambientes.enviar(p);
		if (t % 100 == 59)
			for (ServerPlayer p : l.players())
				if (l.getRandom().nextInt(3) == 0)
					pensar(l, p);
		if (t % 200 == 111 && ConfigGente.vida())
			for (ServerPlayer p : List.copyOf(l.players()))
				if (Metropoles.em(l, p.blockPosition()) != null) {
					Vida.virar(l, p.position(), l.getRandom());
					esperar(p);
				}
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		EmCasa.esquecer();
		Humor.esquecer();
	}

	/** Alguém que passa pensa em voz alta, conforme o humor ou o plano da semana. */
	private static void pensar(ServerLevel l, ServerPlayer p) {
		var v = l.getEntitiesOfClass(PedestreEntity.class, p.getBoundingBox().inflate(14, 4, 14), e -> e.livre() && e.pessoa() != null);
		if (v.isEmpty())
			return;
		PedestreEntity e = v.get(l.getRandom().nextInt(v.size()));
		Humor h = Humor.de(l, e.position(), e.pessoa()).humor();
		String s = Meta.de(e.pessoa(), Cidades.dia(l)).pensamento(l.getRandom());
		Rodas.balao(e, l.getRandom().nextInt(3) == 0 && !s.contains("{") ? s : h.pensamento(l.getRandom()), 80, h == Humor.IRRITADO ? 1 : h == Humor.ALEGRE || h == Humor.APAIXONADO ? 2 : 0);
	}

	/** No dia de uma promessa, a pessoa vai para perto de onde vocês conversaram e vem ao encontro do jogador. */
	private static void esperar(ServerPlayer p) {
		ServerLevel l = p.level();
		Caderno c = Caderno.de(p);
		for (var x : c.pendencias) {
			Caderno.Ficha f = c.fichas.get(x.quem());
			if (x.tipo() != Caderno.Tipo.PROMESSA || x.dia() != Cidades.dia(l) || f == null || !f.papel.isEmpty() || Math.hypot(p.getX() - f.x, p.getZ() - f.z) > 48 || presente(l, p.position(), x.quem()))
				continue;
			var e = Transito.trazer(p, f.pessoa());
			if (e != null)
				e.procurar(p, Motivo.PROMESSA);
			return;
		}
	}

	// ================================================================ Ajudantes das cenas

	static int hora(ServerLevel l) {
		return (int) Math.floorMod(l.getOverworldClockTime(), 24000L);
	}

	/** Vira cartão no canto da tela. */
	static void cartao(ServerPlayer p, String texto) {
		p.sendSystemMessage(Component.literal("✦ " + texto));
	}

	static boolean livre(ServerLevel l, Vec3 p) {
		return Festas.livre(l, p);
	}

	/** Dá para ir em linha reta de {@code a} a {@code b}, sem parede e com chão nos dois lados? */
	static boolean reto(ServerLevel l, Entity quem, Vec3 a, Vec3 b) {
		for (double h : new double[]{0.4, 1.4})
			if (l.clip(new ClipContext(a.add(0, h, 0), b.add(0, h, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, quem)).getType() != HitResult.Type.MISS)
				return false;
		return true;
	}

	/** Lugares na calçada em frente a uma casa, da porta para os lados. */
	static List<Vec3> calcada(ServerLevel l, Familia.Lar r) {
		List<Vec3> v = new ArrayList<>();
		Direction lado = r.frente().getClockWise();
		for (int d : new int[]{1, -1, 2, -2, 3, -3, 4, -4})
			for (int f = 0; f <= 1; f++) {
				Vec3 p = r.porta().add(lado.getStepX() * d + r.frente().getStepX() * f, 0, lado.getStepZ() * d + r.frente().getStepZ() * f);
				if (livre(l, p) && l.canSeeSky(BlockPos.containing(p)))
					v.add(p);
			}
		return v;
	}

	/** Esta pessoa já está à vista por perto (andando ou numa cena)? */
	static boolean presente(ServerLevel l, Vec3 onde, long id) {
		return !l.getEntities((Entity) null, net.minecraft.world.phys.AABB.ofSize(onde, 160, 24, 160), e -> e instanceof Falante f && f.pessoa() != null && f.pessoa().id() == id).isEmpty();
	}
}
