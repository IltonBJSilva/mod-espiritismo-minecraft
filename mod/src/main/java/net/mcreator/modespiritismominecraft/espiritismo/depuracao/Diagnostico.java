package net.mcreator.modespiritismominecraft.espiritismo.depuracao;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Conferência automática do conteúdo do mod. A parte do cliente (nomes, modelos, sons) está em {@code DiagnosticoCliente}. */
public final class Diagnostico {
	private Diagnostico() {
	}

	/** Tudo do mod, em qualquer namespace da casa. */
	public static boolean doMod(Identifier id) {
		return id.getNamespace().equals(ModEspiritismoMinecraftMod.MODID) || id.getNamespace().startsWith("espiritismo_");
	}

	public static void rodar(ServerPlayer p) {
		List<String> problemas = new ArrayList<>();
		int n = conferir(p.level().getServer(), problemas);
		PacketDistributor.sendToPlayer(p, new PacotesDev.Relatorio(n, problemas));
	}

	/** Confere o servidor; devolve quantas coisas olhou. */
	public static int conferir(MinecraftServer server, List<String> problemas) {
		int n = 0;
		for (var plano : List.of(Planos.NOSSO_LAR, Planos.UMBRAL)) {
			n++;
			if (server.getLevel(plano) == null)
				problemas.add("Dimensão não carregada: " + plano.identifier());
		}
		var estruturas = server.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		for (Modelo m : Modelo.values())
			if (!m.lote) {
				n++;
				if (estruturas.get(chave(m.id)).isEmpty())
					problemas.add("Estrutura sem arquivo de geração: " + m.id);
			}
		ServerLevel nl = server.getLevel(Planos.NOSSO_LAR);
		boolean construida = nl != null && !Planos.pontos(nl).isEmpty();
		for (Lugares.Lugar l : Lugares.TODOS.values()) {
			n++;
			String a = l.alvo();
			boolean ok = switch (l.plano()) {
				case TERRA -> a.startsWith("metro:") ? a.length() == 6 || existeModelo(a.substring(6))
						: a.startsWith("#") ? estruturas.get(TagKey.create(Registries.STRUCTURE, id(a.substring(1)))).filter(s -> s.size() > 0).isPresent() : estruturas.get(chave(a)).isPresent();
				case NOSSO_LAR -> construida ? ColoniaApi.local(nl, a) != null : LayoutColonia.pontosRelativos().containsKey(a);
				case UMBRAL -> true;
			};
			if (!ok)
				problemas.add("Lugar sem destino: " + l.id() + " → " + a);
		}
		for (Missoes.Missao m : Missoes.TODAS.values()) {
			n++;
			if (!m.lugar().isEmpty() && Lugares.get(m.lugar()) == null)
				problemas.add("Missão com lugar inexistente: " + m.id());
			if (m.requer() != null && !m.requer().isEmpty() && Missoes.get(m.requer()) == null)
				problemas.add("Missão com requisito inexistente: " + m.id());
		}
		for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
			Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(t);
			if (!doMod(id))
				continue;
			n++;
			try {
				Entity e = t.create(server.overworld(), EntitySpawnReason.COMMAND);
				if (e == null)
					problemas.add("Entidade não é criada: " + id);
			} catch (RuntimeException ex) {
				problemas.add("Entidade com erro ao criar: " + id + " (" + ex + ")");
			}
		}
		return n;
	}

	private static boolean existeModelo(String nome) {
		for (Modelo m : Modelo.values())
			if (m.name().equals(nome))
				return true;
		return false;
	}

	private static Identifier id(String s) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, s);
	}

	private static ResourceKey<net.minecraft.world.level.levelgen.structure.Structure> chave(String s) {
		return ResourceKey.create(Registries.STRUCTURE, id(s));
	}

	// ================================================================ Fichas rápidas

	static String resumo(ServerPlayer p) {
		return "Moral " + Moralidade.get(p) + " · energia " + Moralidade.energia(p) + " · perturbação " + Perturbacao.get(p) + " · " + Moralidade.classe(p).name().toLowerCase() + " · "
				+ Estados.get(p).name().toLowerCase();
	}

	static void desempenho(ServerPlayer p) {
		MinecraftServer s = p.level().getServer();
		Runtime r = Runtime.getRuntime();
		Ferramenta.titulo(p, "Desempenho");
		linhaTick(p, s);
		Ferramenta.linha(p, "Memória", (r.totalMemory() - r.freeMemory()) / 1048576 + " de " + r.maxMemory() / 1048576 + " MB");
		for (ServerLevel l : s.getAllLevels()) {
			int total = 0;
			Map<String, Integer> doMod = new TreeMap<>();
			for (Entity e : l.getAllEntities()) {
				total++;
				Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
				if (doMod(id))
					doMod.merge(id.getPath(), 1, Integer::sum);
			}
			if (total > 0)
				Ferramenta.linha(p, l.dimension().identifier().getPath(), total + " entidades, " + l.getChunkSource().getLoadedChunksCount() + " chunks; do mod: " + doMod);
		}
	}

	private static void linhaTick(ServerPlayer p, MinecraftServer s) {
		double ms = s.getAverageTickTimeNanos() / 1e6;
		Ferramenta.linha(p, "Tempo por tick", String.format("%.1f ms (%s)", ms, ms < 35 ? "bom" : ms < 50 ? "no limite" : "lento: passa de 50 ms"));
	}
}
