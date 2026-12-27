package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import com.mojang.serialization.MapCodec;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Todas as lojas de jogadores e o que ficou guardado para quem encerrou uma. Salvo com a superfície, como o cartório. */
public final class Livro {
	public static final MapCodec<Livro> CODEC = CompoundTag.CODEC.xmap(Livro::ler, Livro::escrever).fieldOf("valor");

	public final Map<Long, LojaDona> lojas = new LinkedHashMap<>();
	/** Mercadoria que não coube na mochila ao encerrar: vai sendo entregue conforme houver espaço. */
	final Map<UUID, Map<Identifier, Integer>> guardados = new HashMap<>();
	/** Pontos que já ganharam a mobília de abertura neste contrato. */
	final Set<Long> montadas = new HashSet<>();

	public static Livro de(MinecraftServer s) {
		return s.overworld().getData(RegistroLoja.LIVRO);
	}

	public List<LojaDona> de(UUID quem) {
		return lojas.values().stream().filter(o -> o.dono.equals(quem)).toList();
	}

	void guardar(UUID quem, Identifier item, int n) {
		if (n > 0)
			guardados.computeIfAbsent(quem, k -> new LinkedHashMap<>()).merge(item, n, Integer::sum);
	}

	private CompoundTag escrever() {
		CompoundTag r = new CompoundTag();
		ListTag l = new ListTag();
		lojas.values().forEach(o -> l.add(o.escrever()));
		r.put("lojas", l);
		CompoundTag g = new CompoundTag();
		guardados.forEach((u, m) -> {
			CompoundTag k = new CompoundTag();
			m.forEach((i, n) -> k.putInt(i.toString(), n));
			g.put(u.toString(), k);
		});
		r.put("guardados", g);
		r.putLongArray("montadas", montadas.stream().mapToLong(x -> x).toArray());
		return r;
	}

	private static Livro ler(CompoundTag r) {
		Livro v = new Livro();
		ListTag l = r.getListOrEmpty("lojas");
		for (int i = 0; i < l.size(); i++) {
			LojaDona o = LojaDona.ler(l.getCompoundOrEmpty(i));
			if (o != null)
				v.lojas.put(o.chave, o);
		}
		CompoundTag g = r.getCompoundOrEmpty("guardados");
		for (String u : g.keySet()) {
			CompoundTag k = g.getCompoundOrEmpty(u);
			for (String i : k.keySet())
				try {
					v.guardar(UUID.fromString(u), Identifier.parse(i), k.getIntOr(i, 0));
				} catch (RuntimeException e) {
					// anotação estragada: ignora só esta linha
				}
		}
		for (long c : r.getLongArray("montadas").orElse(new long[0]))
			v.montadas.add(c);
		return v;
	}
}
