package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import com.mojang.serialization.Codec;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.NoteBlockEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * O ambiente espiritual de cada casa, de −100 (pesado) a 100 (em paz). Sai do dia e da casa; prece, música, paz e briga o mudam por
 * alguns dias. Só vê quem está em Espírito ou tem vidência.
 */
@EventBusSubscriber
public final class Ambientes {
	/** {@code valor}: o quanto difere do que a casa teria; perde um quarto por dia. */
	record Mudanca(long casa, int valor, int dia) {
		static final Codec<Mudanca> CODEC = Codec.LONG.listOf().xmap(l -> new Mudanca(l.get(0), l.get(1).intValue(), l.get(2).intValue()), m -> List.of(m.casa, (long) m.valor, (long) m.dia));
	}

	private Ambientes() {
	}

	private static long chave(Familia.Lar r) {
		return BlockPos.asLong(r.x0(), 0, r.z0());
	}

	private static int resto(ServerLevel l, long casa) {
		for (Mudanca m : l.getData(RegistroConvivio.AMBIENTES))
			if (m.casa == casa)
				return (int) (m.valor * Math.pow(0.75, Math.max(0, Cidades.dia(l) - m.dia)));
		return 0;
	}

	/** O ambiente da casa agora, de −100 a 100. */
	public static int valor(ServerLevel l, Familia.Lar r) {
		long c = chave(r);
		int base = (int) Math.floorMod(Pessoa.mistura(c, 40), 71L) - 25 + (int) Math.floorMod(Pessoa.mistura(c, 300 + Cidades.dia(l) / 2), 31L) - 15;
		return Mth.clamp(base + resto(l, c), -100, 100);
	}

	public static void mudar(ServerLevel l, Familia.Lar r, int d) {
		long c = chave(r);
		int novo = Mth.clamp(resto(l, c) + d, -120, 120);
		List<Mudanca> v = new ArrayList<>(l.getData(RegistroConvivio.AMBIENTES));
		v.removeIf(m -> m.casa == c || Cidades.dia(l) - m.dia > 12);
		v.add(new Mudanca(c, novo, Cidades.dia(l)));
		while (v.size() > 200)
			v.removeFirst();
		l.setData(RegistroConvivio.AMBIENTES, List.copyOf(v));
	}

	static String nome(int v) {
		return v > 45 ? "casa em paz" : v > 10 ? "casa serena" : v > -15 ? "dia comum" : v > -45 ? "clima tenso" : "clima pesado";
	}

	static int cor(int v) {
		return v > 45 ? 0xFFE7A0 : v > 10 ? 0x9FE0C8 : v > -15 ? 0xA9C4E8 : v > -45 ? 0xC79AD6 : 0xB06A78;
	}

	public static boolean percebe(Player p) {
		return Mediunidade.emEspirito(p) || Mediunidade.verTodos(p) || Mediunidade.tem(p, Faculdade.VIDENCIA);
	}

	/** A casa em que {@code onde} está (ou na porta dela), ou null. */
	static Familia.@Nullable Lar casaEm(ServerLevel l, Vec3 onde) {
		for (Familia f : Familias.perto(l, onde, 40)) {
			Familia.Lar r = f.lar();
			if (onde.x > r.x0() - 4 && onde.x < r.x1() + 5 && onde.z > r.z0() - 4 && onde.z < r.z1() + 5 && onde.y > r.y() - 3 && onde.y < r.y1() + 6)
				return r;
		}
		return null;
	}

	/** Prece junto de uma casa: o ambiente dela clareia. */
	static void aoOrar(Player p) {
		if (!(p instanceof ServerPlayer sp))
			return;
		Familia.Lar r = casaEm(sp.level(), sp.position());
		if (r != null) {
			mudar(sp.level(), r, 30);
			enviar(sp);
		}
	}

	@SubscribeEvent
	public static void musica(NoteBlockEvent.Play e) {
		if (e.getLevel() instanceof ServerLevel l) {
			Familia.Lar r = casaEm(l, e.getPos().getCenter());
			if (r != null && resto(l, chave(r)) < 24)
				mudar(l, r, 2);
		}
	}

	/** Música tocada por um jogador ao lado de uma casa (para outras áreas: violão, rádio). */
	public static void musica(ServerLevel l, Vec3 onde) {
		Familia.Lar r = casaEm(l, onde);
		if (r != null && resto(l, chave(r)) < 24)
			mudar(l, r, 3);
	}

	/** Manda as casas de perto a quem percebe. */
	static void enviar(ServerPlayer sp) {
		List<PacotesGente.Casa> v = new ArrayList<>();
		List<Long> ja = new ArrayList<>();
		if (percebe(sp))
			for (Familia f : Familias.perto(sp.level(), sp.position(), 72)) {
				Familia.Lar r = f.lar();
				if (ja.contains(chave(r)) || v.size() >= 14)
					continue;
				ja.add(chave(r));
				int q = valor(sp.level(), r);
				v.add(new PacotesGente.Casa(r.x0(), r.y(), r.z0(), r.x1() + 1, Math.min(r.y1(), r.y() + 14), r.z1() + 1, cor(q), Math.abs(q), nome(q)));
			}
		PacotesGente.enviar(sp, new PacotesGente.Camada(v));
	}
}
