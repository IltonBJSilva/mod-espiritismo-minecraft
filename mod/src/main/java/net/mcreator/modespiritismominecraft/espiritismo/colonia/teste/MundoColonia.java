package net.mcreator.modespiritismominecraft.espiritismo.colonia.teste;

import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.RegistroColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Obra;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.GeracaoColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ConstrucaoColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Cidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Aerobus;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Set;
import java.util.Map;

/** A cidade no gerador de verdade da dimensão Nosso Lar e a troca de chunks de um mundo antigo. */
final class MundoColonia {
	private MundoColonia() {
	}

	private static ServerLevel nossoLar(GameTestHelper helper) {
		ServerLevel nl = helper.getLevel().getServer().getLevel(Planos.NOSSO_LAR);
		helper.assertTrue(nl != null, "a dimensão Nosso Lar precisa existir no servidor de testes");
		helper.assertTrue(GeracaoColonia.origem(nl) != null, "origem da cidade não definida na abertura da dimensão");
		return nl;
	}

	/** Compara o chunk do mundo com o desenho; devolve quantas células diferem (só a faixa da cidade). */
	private static int diferencas(ServerLevel nl, BlockPos o, int cx, int cz, StringBuilder rel) {
		LevelChunk c = nl.getChunk(cx, cz);
		Cidade.Quadra q = Cidade.quadra((cx << 4) - o.getX(), (cz << 4) - o.getZ());
		int n = 0;
		for (int lx = 0; lx < 16; lx++)
			for (int lz = 0; lz < 16; lz++) {
				int x = (cx << 4) + lx, z = (cz << 4) + lz;
				if (LayoutColonia.raio(x - o.getX(), z - o.getZ()) > LayoutColonia.R_PLANO)
					continue;
				for (int y = Cidade.Y0; y <= Cidade.Y1 && o.getY() + y <= nl.getMaxY(); y++) {
					BlockState a = c.getBlockState(new BlockPos(x, o.getY() + y, z)), b = q.ler(lx, y, lz);
					if (a != b && !(a.is(b.getBlock()) && !a.is(Blocks.WATER))) {
						n++;
						if (rel.length() < 300)
							rel.append(' ').append(x - o.getX()).append(',').append(y).append(',').append(z - o.getZ()).append(':').append(a.getBlock()).append("!=").append(b.getBlock());
					}
				}
			}
		return n;
	}

	/** Sem PLANOS=1 (ver testes/gametest.init.gradle) o mundo de teste só tem a Terra: não há o que conferir aqui. */
	private static boolean ausente(GameTestHelper helper) {
		if (helper.getLevel().getServer().getLevel(Planos.NOSSO_LAR) != null)
			return false;
		ModEspiritismoMinecraftMod.LOGGER.warn("[Colonia][teste] NÃO CONFERIDO: o mundo de teste não tem a dimensão Nosso Lar (use PLANOS=1)");
		helper.succeed();
		return true;
	}

	static void geracao(GameTestHelper helper) {
		if (ausente(helper))
			return;
		ServerLevel nl = nossoLar(helper);
		long t0 = System.nanoTime();
		Planos.garantir(nl);
		long chegada = (System.nanoTime() - t0) / 1_000_000;
		BlockPos o = GeracaoColonia.origem(nl);
		Map<String, Long> pontos = Planos.pontos(nl);
		helper.assertValueEqual(ColoniaApi.versaoDoTracado(nl), LayoutColonia.VERSAO, "versão do traçado");
		// Área em volta da chegada, como se um jogador estivesse lá (raio de 5 chunks, em segundo plano).
		long n0 = GeracaoColonia.chunksGerados.get(), t1 = System.nanoTime(), g0 = GeracaoColonia.nanosGeracao.get();
		int R = 5;
		BlockPos cheg = BlockPos.of(pontos.get("chegada"));
		for (int dx = -R; dx <= R; dx++)
			for (int dz = -R; dz <= R; dz++)
				nl.getChunk((cheg.getX() >> 4) + dx, (cheg.getZ() >> 4) + dz);
		long area = (System.nanoTime() - t1) / 1_000_000, n = Math.max(1, GeracaoColonia.chunksGerados.get() - n0);
		ModEspiritismoMinecraftMod.LOGGER.info("[Colonia][teste] geração real: chegada em {} ms; 11x11 chunks em volta em {} ms ({} chunks novos); cidade por chunk: média {} µs, máx {} ms; origem {}", chegada, area, n,
				(GeracaoColonia.nanosGeracao.get() - g0) / n / 1000, GeracaoColonia.nanosMaximo.get() / 1_000_000, o);
		StringBuilder rel = new StringBuilder();
		int dif = 0;
		for (String nome : new String[]{"chegada", "praca", "auxilio", "lago", "portao_sul", "mirante_terra", "tunel_glicinias", "residencias", "estacao_bosque", "ponte_rio_azul"}) {
			BlockPos p = BlockPos.of(pontos.get(nome));
			dif += diferencas(nl, o, p.getX() >> 4, p.getZ() >> 4, rel);
			helper.assertValueEqual((int) nl.getChunk(p.getX() >> 4, p.getZ() >> 4).getData(RegistroColonia.VERSAO_CHUNK), LayoutColonia.VERSAO, "versão no chunk de " + nome);
		}
		helper.assertValueEqual(dif, 0, "o mundo não bate com o desenho:" + rel);
		// Conteúdo dos blocos especiais: placas com texto, atril e farol de verdade.
		BlockPos aux = BlockPos.of(pontos.get("auxilio"));
		helper.assertTrue(nl.getBlockState(aux).is(Blocks.LECTERN) && nl.getBlockEntity(aux) != null, "atril do Auxílio com conteúdo");
		int placas = 0;
		for (int x = -8; x <= 8; x++)
			for (int y = 0; y <= 3; y++)
				for (int z = -8; z <= 8; z++)
					if (nl.getBlockEntity(aux.offset(x, y, z)) instanceof SignBlockEntity s && !s.getFrontText().getMessage(0, false).getString().isEmpty() && s.isWaxed())
						placas++;
		helper.assertTrue(placas >= 2, "placas do Auxílio sem texto: " + placas);
		BlockPos farol = o.above(net.mcreator.modespiritismominecraft.espiritismo.colonia.Pecas.Y_FAROL);
		nl.getChunk(o.getX() >> 4, o.getZ() >> 4);
		helper.assertTrue(farol.getY() > nl.getMaxY() || nl.getBlockEntity(farol) instanceof BeaconBlockEntity, "farol da Governadoria");
		// Talude: sem paredões até o terreno natural.
		for (int a : new int[]{20, 140, 250})
			for (int r = LayoutColonia.R_PLANO - 2; r < LayoutColonia.R_TALUDE + 2; r++) {
				int[] p1 = LayoutColonia.polar(a, r), p2 = LayoutColonia.polar(a, r + 1);
				int h1 = altura(nl, o, p1), h2 = altura(nl, o, p2);
				helper.assertTrue(Math.abs(h1 - h2) <= 3, "degrau no talude em " + a + "°, r=" + r + ": " + h1 + " / " + h2);
			}
		// Aeróbus até uma estação longe, ainda não gerada.
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		try {
			BlockPos est = BlockPos.of(pontos.get("estacao_auxilio"));
			p.teleportTo(nl, est.getX() + 0.5, est.getY(), est.getZ() + 0.5, Set.of(), 0F, 0F, true);
			helper.assertValueEqual(Aerobus.embarcar(p, nl, pontos, "estacao_auxilio"), "Você já está nesta estação.", "mesma estação");
			String erro = Aerobus.embarcar(p, nl, pontos, "estacao_portao_norte");
			helper.assertTrue(erro == null, "embarque: " + erro);
			long t2 = System.nanoTime();
			Aerobus.chegarAgora(p);
			ModEspiritismoMinecraftMod.LOGGER.info("[Colonia][teste] aeróbus até estação nunca visitada, sem preparo: {} ms", (System.nanoTime() - t2) / 1_000_000);
			BlockPos destino = BlockPos.of(pontos.get("estacao_portao_norte"));
			helper.assertTrue(p.blockPosition().distManhattan(destino) <= 2, "aeróbus não chegou: " + p.blockPosition() + " / " + destino);
			helper.assertTrue(nl.getBlockState(Aerobus.atrilDe(destino)).is(Blocks.LECTERN), "atril da estação de destino");
		} finally {
			nl.getServer().getPlayerList().remove(p);
		}
		helper.succeed();
	}

	private static int altura(ServerLevel nl, BlockPos o, int[] p) {
		nl.getChunk((o.getX() + p[0]) >> 4, (o.getZ() + p[1]) >> 4);
		return nl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, o.getX() + p[0], o.getZ() + p[1]);
	}

	/** Suja chunks como se fossem da cidade antiga (paredes, flores, vazio), apaga a versão e deixa a troca acontecer. */
	static void mundoAntigo(GameTestHelper helper) {
		if (ausente(helper))
			return;
		ServerLevel nl = nossoLar(helper);
		BlockPos o = GeracaoColonia.origem(nl);
		Planos.garantir(nl);
		int cx0 = (o.getX() + 330) >> 4, cz0 = (o.getZ() + 120) >> 4, L = 4;
		Obra obra = new Obra(nl, o);
		for (int i = 0; i < L; i++)
			for (int k = 0; k < L; k++) {
				LevelChunk c = nl.getChunk(cx0 + i, cz0 + k);
				int bx = c.getPos().getMinBlockX(), bz = c.getPos().getMinBlockZ();
				for (int x = 0; x < 16; x++)
					for (int z = 0; z < 16; z++) {
						boolean parede = (x & 7) == 0 || (z & 7) == 0;
						for (int y = 1; y <= 12; y++)
							nl.setBlock(new BlockPos(bx + x, o.getY() + y, bz + z), parede ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2 | 16 | 32 | 256);
						nl.setBlock(new BlockPos(bx + x, o.getY(), bz + z), Blocks.GRASS_BLOCK.defaultBlockState(), 2 | 16 | 32 | 256);
						if (!parede)
							nl.setBlock(new BlockPos(bx + x, o.getY() + 1, bz + z), Blocks.POPPY.defaultBlockState(), 2 | 16 | 32 | 256);
					}
				c.setData(RegistroColonia.VERSAO_CHUNK, 0);
				helper.assertTrue(obra.falta(c), "chunk antigo não reconhecido");
			}
		// 1. Quem chega já encontra o chunk e os vizinhos prontos.
		BlockPos centro = new BlockPos((cx0 + 1) * 16 + 8, o.getY() + 1, (cz0 + 1) * 16 + 8);
		long t0 = System.nanoTime();
		ConstrucaoColonia.garantirArea(nl, centro, 1);
		long ms9 = (System.nanoTime() - t0) / 1_000_000;
		StringBuilder rel = new StringBuilder();
		int dif = 0;
		for (int i = 0; i < 3; i++)
			for (int k = 0; k < 3; k++)
				dif += diferencas(nl, o, cx0 + i, cz0 + k, rel);
		helper.assertValueEqual(dif, 0, "sobrou cidade antiga na chegada:" + rel);
		// 2. O resto vai por tick, um chunk inteiro de cada vez.
		for (int i = 0; i < L; i++)
			for (int k = 0; k < L; k++)
				TestesColonia.anotar(obra, nl.getChunk(cx0 + i, cz0 + k));
		int faltam = obra.total();
		helper.assertValueEqual(faltam, L * L - 9, "chunks a trocar");
		passo(helper, obra, nl, centro, () -> {
			ModEspiritismoMinecraftMod.LOGGER.info("[Colonia][teste] mundo antigo: 9 chunks na chegada em {} ms; troca por tick: {} chunks, {} blocos, máx {} ms/tick", ms9, obra.indice(), obra.operacoes,
					obra.nanosMaxTick / 1_000_000.0);
			StringBuilder rel2 = new StringBuilder();
			int d2 = 0;
			for (int i = 0; i < L; i++)
				for (int k = 0; k < L; k++)
					d2 += diferencas(nl, o, cx0 + i, cz0 + k, rel2);
			helper.assertValueEqual(d2, 0, "sobrou cidade antiga:" + rel2);
			helper.assertTrue(obra.nanosMaxTick < 150_000_000L, "troca pesada demais: " + obra.nanosMaxTick / 1_000_000 + " ms num tick");
			int itens = nl.getEntitiesOfClass(ItemEntity.class, new AABB(centro).inflate(80)).size();
			helper.assertValueEqual(itens, 0, "itens soltos na troca");
			// 3. Os pontos de um save antigo passam ao traçado novo.
			helper.assertValueEqual(Planos.pontos(nl).get("colonia_versao"), (long) LayoutColonia.VERSAO, "versão nos pontos");
			helper.succeed();
		}, 0);
	}

	private static void passo(GameTestHelper helper, Obra obra, ServerLevel nl, BlockPos centro, Runnable fim, int n) {
		ConstrucaoColonia.prepararArea(nl, centro, 5); // como se houvesse um jogador ali
		obra.tick();
		if (obra.concluida())
			fim.run();
		else if (n > 1500)
			helper.fail("a troca não terminou: " + obra.indice() + "/" + obra.total());
		else
			helper.runAfterDelay(1, () -> passo(helper, obra, nl, centro, fim, n + 1));
	}
}
