package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import com.mojang.serialization.Codec;

import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * Lembrança dos moradores registrados sobre UM jogador (attachment, copiada na morte): um {@code long} por pessoa
 * conhecida — índice, encontros, último dia e quantas respostas já deu. Teto de {@value #TETO} pessoas; ao passar, a
 * que está há mais tempo sem conversa é esquecida.
 */
public final class MemoriaMoradores {
	public static final int TETO = 256;

	/** @param encontros dias diferentes em que conversaram; @param falas respostas já dadas (varia o texto) */
	public record Lembranca(int indice, int encontros, int dia, int falas) {
		long compacta() {
			return indice & 0x3FFFL | (long) Math.min(encontros, 255) << 14 | (dia & 0xFFFFFL) << 22 | (falas & 0xFFFL) << 42;
		}

		static Lembranca de(long v) {
			return new Lembranca((int) (v & 0x3FFF), (int) (v >> 14 & 255), (int) (v >> 22 & 0xFFFFF), (int) (v >> 42 & 0xFFF));
		}
	}

	private final LinkedHashMap<Integer, Lembranca> pessoas = new LinkedHashMap<>(16, 0.75F, true);

	public static final Codec<MemoriaMoradores> CODEC = Codec.LONG.listOf().xmap(l -> {
		MemoriaMoradores m = new MemoriaMoradores();
		l.forEach(v -> m.guardar(Lembranca.de(v)));
		return m;
	}, m -> {
		List<Long> l = new ArrayList<>();
		m.pessoas.values().forEach(x -> l.add(x.compacta()));
		return l;
	});

	private void guardar(Lembranca l) {
		pessoas.put(l.indice(), l);
		if (pessoas.size() > TETO) {
			var it = pessoas.keySet().iterator();
			it.next();
			it.remove();
		}
	}

	/** Sem mexer na ordem de uso. */
	public boolean conhece(int indice) {
		return pessoas.containsKey(indice);
	}

	public int quantas() {
		return pessoas.size();
	}

	/** Índices conhecidos, do mais antigo ao mais recente. */
	public Set<Integer> conhecidos() {
		return Set.copyOf(pessoas.keySet());
	}

	/** Índices na ordem de uso (o último é o mais recente). */
	public List<Integer> emOrdem() {
		return new ArrayList<>(pessoas.keySet());
	}

	public static MemoriaMoradores de(Player p) {
		return p.getData(RegistroPopulacao.MEMORIA_MORADORES);
	}

	/** Registra uma fala com a pessoa hoje e devolve a lembrança ANTES dela (encontros = 0: primeira vez). */
	public static Lembranca falar(Player p, int indice, long relogio) {
		MemoriaMoradores m = de(p);
		int dia = (int) (Math.floorDiv(relogio, 24000L) & 0xFFFFF);
		Lembranca antes = m.pessoas.getOrDefault(indice, new Lembranca(indice, 0, -1, 0));
		m.guardar(new Lembranca(indice, antes.encontros() + (antes.dia() != dia || antes.encontros() == 0 ? 1 : 0), dia, antes.falas() + 1));
		p.setData(RegistroPopulacao.MEMORIA_MORADORES, m);
		return antes;
	}
}
