package net.mcreator.modespiritismominecraft.espiritismo.teste;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.RegistroColonia;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Mantém carregadas (e com entidades ativas) as áreas que os GameTests constroem fora da própria caixa de teste.
 *
 * <p>NÃO usar {@code ServerLevel.setChunkForced} nos testes: o "forçado" do Minecraft não conta referências e o próprio
 * GameTestRunner o usa nas áreas dos testes. Um teste que soltava um chunk forçado que também era de outro teste em
 * execução descarregava as entidades do outro (era isso que fazia o Allan Kardec de {@code allan_kardec_nao_hostil}
 * "morrer/despawnar" de vez em quando).
 *
 * <p>Aqui o ticket é de um tipo próprio ({@link RegistroColonia#TICKET_TESTE}, sem expiração), então nunca mexe nos
 * chunks forçados do runner; e há contagem de referências por chunk, então dois testes que dividem um chunk não soltam
 * a área um do outro. Tudo roda na thread do servidor.
 */
public final class AreaTeste {
	/** Raio 2: o chunk do centro fica com entidades ativas (nível 31), como um chunk forçado. */
	private static final int RAIO = 2;
	private static final Map<ResourceKey<Level>, Map<Long, Integer>> USOS = new HashMap<>();

	private AreaTeste() {
	}

	/** Carrega já (síncrono) todos os chunks que cobrem o retângulo de blocos dado e os mantém ativos até {@link #soltar}. */
	public static List<ChunkPos> carregar(ServerLevel level, int x0, int z0, int x1, int z1) {
		Map<Long, Integer> usos = USOS.computeIfAbsent(level.dimension(), d -> new HashMap<>());
		List<ChunkPos> chunks = new ArrayList<>();
		for (int cx = Math.min(x0, x1) >> 4; cx <= Math.max(x0, x1) >> 4; cx++)
			for (int cz = Math.min(z0, z1) >> 4; cz <= Math.max(z0, z1) >> 4; cz++) {
				ChunkPos c = new ChunkPos(cx, cz);
				if (usos.merge(c.pack(), 1, Integer::sum) == 1)
					level.getChunkSource().addTicketWithRadius(RegistroColonia.TICKET_TESTE.get(), c, RAIO);
				level.getChunk(cx, cz);
				chunks.add(c);
			}
		return chunks;
	}

	/** Devolve os chunks de {@link #carregar}; o ticket só sai quando nenhum outro teste usa o chunk. */
	public static void soltar(ServerLevel level, List<ChunkPos> chunks) {
		Map<Long, Integer> usos = USOS.get(level.dimension());
		if (usos == null)
			return;
		for (ChunkPos c : chunks) {
			Integer n = usos.computeIfPresent(c.pack(), (k, v) -> v > 1 ? v - 1 : null);
			if (n == null)
				level.getChunkSource().removeTicketWithRadius(RegistroColonia.TICKET_TESTE.get(), c, RAIO);
		}
	}

	/** Divide a bateria em servidores paralelos: -Despiritismo.testes.parte=1, 2 ou 3 (sem a opção, registra tudo). */
	public static void registrar(net.neoforged.neoforge.event.RegisterGameTestsEvent event, net.minecraft.resources.Identifier nome, net.minecraft.gametest.framework.GameTestInstance teste) {
		int parte = Integer.getInteger("espiritismo.testes.parte", 0);
		if (parte == 0 || parte == parteDe(nome.getPath()))
			event.registerTest(nome, teste);
	}

	/** Partes com duração parecida; todo teste cai em exatamente uma. */
	private static int parteDe(String nome) {
		return switch (nome.split("_")[0]) {
			case "col", "seg", "transito" -> 1;
			case "povo", "aero", "metro" -> 2;
			default -> 3;
		};
	}
}
