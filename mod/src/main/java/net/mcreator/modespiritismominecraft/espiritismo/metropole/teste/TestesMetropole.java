package net.mcreator.modespiritismominecraft.espiritismo.metropole.teste;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.RegistroMetropole;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Trafego;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Trecho;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** GameTests das cidades grandes e das estradas. */
@EventBusSubscriber(modid = ModEspiritismoMinecraftMod.MODID)
public final class TestesMetropole {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("metro_mapa_das_cidades", TestesMetropole::mapa);
		TESTES.put("metro_planta", TestesMetropole::planta);
		TESTES.put("metro_mundo_plano_sem_cidades", h -> {
			h.assertTrue(Metropoles.malha(h.getLevel()) == null, "mundo plano não deve ter cidade grande");
			h.succeed();
		});
		TESTES.put("metro_geracao_real", TestesMetropole::geracao);
		TESTES.put("metro_trafego", TestesMetropole::trafego);
	}
	private static final ResourceKey<net.minecraft.world.level.Level> TERRA = ResourceKey.create(Registries.DIMENSION, id("terra_teste"));

	private TestesMetropole() {
	}

	private static Identifier id(String p) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, p);
	}

	@SubscribeEvent
	public static void funcoes(RegisterEvent e) {
		if (GameTestHooks.isGametestEnabled())
			e.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((n, t) -> h.register(id(n), t)));
	}

	@SubscribeEvent
	public static void testes(RegisterGameTestsEvent e) {
		Holder<TestEnvironmentDefinition<?>> amb = e.registerEnvironment(id("metro_padrao"));
		TESTES.forEach((n, t) -> AreaTeste.registrar(e, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 100, 0, true))));
	}

	// ================================================================ Mapa

	/** Em sementes de verdade: há cidades perto do começo, com estradas; e as posições não mudam de uma consulta para outra. */
	private static void mapa(GameTestHelper h) {
		var acesso = h.getLevel().getServer().registryAccess();
		int R = 3, total = 0, metro = 0, rotas = 0;
		for (long semente : new long[]{20261225L, 12345L, -4242L}) {
			RandomState e = RandomState.create(acesso, NoiseGeneratorSettings.OVERWORLD, semente);
			Malha m = Malha.de(e, semente);
			long t = System.nanoTime();
			int c = 0, g = 0, r = 0;
			double soma = 0;
			for (int i = -R; i < R; i++)
				for (int j = -R; j < R; j++) {
					Malha.Cidade a = m.cidade(i, j);
					if (a == null)
						continue;
					c++;
					if (a.metropole())
						g++;
					h.assertTrue(Math.floorDiv(a.x() - a.raio() - 56, Malha.REGIAO) == i && Math.floorDiv(a.x() + a.raio() + 56, Malha.REGIAO) == i, "cidade fora da própria região: " + a);
					h.assertValueEqual(Math.floorMod(a.x(), 16), 8, "centro alinhado");
					for (boolean leste : new boolean[]{true, false}) {
						Malha.Rota o = m.rota(i, j, leste);
						if (o != null) {
							r++;
							soma += o.tamanho();
							for (int k = 1; k < o.tamanho(); k++)
								h.assertTrue(Math.hypot(o.x[k] - o.x[k - 1], o.z[k] - o.z[k - 1]) < 1.2, "estrada quebrada em " + k);
						}
					}
				}
			long ms = (System.nanoTime() - t) / 1_000_000;
			Malha.Cidade perto = m.perto(0, 0, 2).stream().findFirst().orElse(null);
			ModEspiritismoMinecraftMod.LOGGER.info("[Metropole][teste] semente {}: {} regiões, {} cidades ({} metrópoles), {} estradas (média {} blocos), {} ms; mais perto do começo: {} a {}", semente, 4 * R * R, c, g, r,
					r == 0 ? 0 : (int) (soma / r), ms, perto, perto == null ? -1 : (int) perto.distancia(0, 0));
			h.assertTrue(perto != null && perto.distancia(0, 0) < 3500, "nenhuma cidade perto do começo na semente " + semente);
			total += c;
			metro += g;
			rotas += r;
			desenhar(m, R, "mapa_" + semente + ".png");
		}
		h.assertTrue(total >= 20 && metro >= 6 && rotas >= 10, "poucas cidades: " + total + ", metrópoles " + metro + ", estradas " + rotas);
		h.succeed();
	}

	private static void desenhar(Malha m, int R, String nome) {
		int s = 16, w = 2 * R * Malha.REGIAO / s;
		BufferedImage im = new BufferedImage(w, w, BufferedImage.TYPE_INT_RGB);
		for (int i = 0; i < w; i++)
			for (int j = 0; j < w; j++) {
				float v = m.relevoEm(i * s - R * Malha.REGIAO, j * s - R * Malha.REGIAO);
				int c = v < 0 ? 0x3355AA : (int) Mth.clamp(90 + (v - 62) * 1.5, 60, 240) << 8 | (int) Mth.clamp((v - 62) * 2, 30, 230) << 16 | 0x40;
				im.setRGB(i, j, c);
			}
		for (int i = -R; i < R; i++)
			for (int j = -R; j < R; j++) {
				for (boolean l : new boolean[]{true, false}) {
					Malha.Rota r = m.rota(i, j, l);
					if (r != null)
						for (int k = 0; k < r.tamanho(); k++)
							ponto(im, r.x[k], r.z[k], R, s, 0x202020);
				}
				Malha.Cidade c = m.cidade(i, j);
				if (c == null)
					continue;
				Urbanismo u = Urbanismo.de(c);
				for (int a = -8; a < 2 * c.raio() + 8; a += 6)
					for (int b = -8; b < 2 * c.raio() + 8; b += 6) {
						byte t = u.chao(a, b);
						if (t != Urbanismo.FORA)
							ponto(im, u.mundoX(a), u.mundoZ(b), R, s, t == Urbanismo.LOTE ? 0xF0C8A0 : 0x505050);
					}
			}
		try {
			javax.imageio.ImageIO.write(im, "png", new java.io.File(nome));
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("[Metropole][teste] mapa: {}", e.toString());
		}
	}

	private static void ponto(BufferedImage im, double x, double z, int R, int s, int cor) {
		int i = Mth.floor((x + R * Malha.REGIAO) / s), j = Mth.floor((z + R * Malha.REGIAO) / s);
		if (i >= 0 && j >= 0 && i < im.getWidth() && j < im.getHeight())
			im.setRGB(i, j, cor);
	}

	// ================================================================ Planta

	private static void planta(GameTestHelper h) {
		for (int quadras : new int[]{Urbanismo.METROPOLE, Urbanismo.CIDADE})
			for (long s = 1; s <= 12; s++) {
				Malha.Cidade c = new Malha.Cidade(0, 0, 776, 776, quadras, "Teste", s * 7919);
				Urbanismo u = Urbanismo.de(c);
				Map<Modelo, Integer> n = new EnumMap<>(Modelo.class);
				Set<Long> celulas = new HashSet<>();
				for (Urbanismo.Lote l : u.lotes) {
					n.merge(l.modelo(), 1, Integer::sum);
					boolean virado = l.frente().getAxis() == Direction.Axis.X;
					h.assertTrue(l.a() == (virado ? l.modelo().profundidade : l.modelo().largura) && l.b() == (virado ? l.modelo().largura : l.modelo().profundidade), "tamanho do lote " + l);
					h.assertTrue((u.mundoX(l.u()) & 15) == 0 && (u.mundoZ(l.v()) & 15) == 0, "lote desalinhado " + l);
					for (int a = l.u(); a < l.u() + l.a(); a += 16)
						for (int b = l.v(); b < l.v() + l.b(); b += 16) {
							h.assertTrue(celulas.add(BlockPos.asLong(a, 0, b)), "lotes sobrepostos " + l);
							h.assertTrue(u.chao(a, b) == Urbanismo.LOTE && u.chao(a + 15, b + 15) == Urbanismo.LOTE, "lote na rua " + l);
						}
				}
				Modelo[] obrigatorios = {Modelo.PARQUE, Modelo.PREFEITURA, Modelo.CENTRO_URBANO, Modelo.BIBLIOTECA_CENTRAL, Modelo.GALERIA, Modelo.HOSPITAL_GERAL, Modelo.ESCOLA_GRANDE, Modelo.LAR_DE_IDOSOS,
						Modelo.RODOVIARIA, Modelo.LIVRARIA_ESPIRITA, Modelo.CASA_DA_SOPA, Modelo.CENTRO_BAIRRO, Modelo.CRECHE, Modelo.PREDIO_ALTO, Modelo.PREDIO_MEDIO, Modelo.MERCADO};
				for (Modelo m : obrigatorios)
					h.assertTrue(n.containsKey(m), quadras + " quadras, semente " + s + ": falta " + m + " em " + n);
				if (c.metropole())
					h.assertTrue(n.containsKey(Modelo.FEDERACAO) && n.getOrDefault(Modelo.TORRE, 0) >= 4 && n.containsKey(Modelo.TEATRO), "metrópole incompleta: " + n);
				// Toda calçada e toda rua ligam à avenida.
				for (int i = 0; i < u.n; i++)
					h.assertTrue(u.ativa(i, u.n / 2) && u.ativa(u.n / 2, i), "avenida interrompida");
				if (s == 1)
					ModEspiritismoMinecraftMod.LOGGER.info("[Metropole][teste] {} quadras: {} lotes {}", quadras, u.lotes.size(), n);
			}
		h.succeed();
	}

	// ================================================================ Terreno de verdade

	private static void geracao(GameTestHelper h) {
		ServerLevel l = h.getLevel().getServer().getLevel(TERRA);
		if (l == null) {
			ModEspiritismoMinecraftMod.LOGGER.warn("[Metropole][teste] NÃO CONFERIDO: falta a dimensão de teste (use PLANOS=1)");
			h.succeed();
			return;
		}
		Malha m = Metropoles.malha(l);
		var real = Metropoles.alturas(l);
		double dif = 0, abs = 0;
		int amostras = 0, molhado = 0, seco = 0;
		for (int i = -12; i <= 12; i++)
			for (int j = -12; j <= 12; j++) {
				int x = i * 160, z = j * 160, a = real.chao(x, z);
				float v = m.relevoEm(x, z);
				if (v < 0 != real.agua(x, z)) {
					if (v < 0)
						seco++;
					else
						molhado++;
				} else if (v >= 0) {
					dif += v - a;
					abs += Math.abs(v - a);
					amostras++;
				}
			}
		ModEspiritismoMinecraftMod.LOGGER.info("[Metropole][teste] relevo rápido x real: {} amostras, viés {}, erro médio {}; de 625, água tomada por terra {}, terra tomada por água {}", amostras, dif / amostras,
				abs / amostras, molhado, seco);
		Malha.Cidade c = null;
		Malha.Rota r = null;
		busca : for (int d = 0; d < 5; d++)
			for (int i = -d; i <= d; i++)
				for (int j = -d; j <= d; j++)
					if ((r = m.rota(i, j, true)) != null) {
						c = r.a;
						break busca;
					}
		h.assertTrue(r != null, "nenhuma estrada em volta");
		Urbanismo u = Urbanismo.de(c);
		int y = Metropoles.piso(l, c);
		// Portão leste: trecho da avenida, quarteirão da rodoviária e começo da estrada.
		int[] p = c.portao(1);
		long t = System.nanoTime(), n0 = RegistroMetropole.Passo.CHUNKS.get(), g0 = RegistroMetropole.Passo.NANOS.get();
		int cx0 = (p[0] - 80) >> 4, cx1 = (p[0] + 64) >> 4, cz0 = (p[1] - 40) >> 4, cz1 = (p[1] + 40) >> 4;
		for (int x = cx0; x <= cx1; x++)
			for (int z = cz0; z <= cz1; z++)
				l.getChunk(x, z);
		long n = Math.max(1, RegistroMetropole.Passo.CHUNKS.get() - n0);
		ModEspiritismoMinecraftMod.LOGGER.info("[Metropole][teste] {} piso {}; {} chunks em {} ms; desenho por chunk: {} µs, máx {} ms", c, y, n, (System.nanoTime() - t) / 1_000_000,
				(RegistroMetropole.Passo.NANOS.get() - g0) / n / 1000, RegistroMetropole.Passo.MAXIMO.get() / 1_000_000);
		StringBuilder erros = new StringBuilder();
		int ruim = 0;
		for (int x = cx0 << 4; x < (cx1 + 1) << 4; x++)
			for (int z = cz0 << 4; z < (cz1 + 1) << 4; z++) {
				byte o = u.chao(u.u(x), u.v(z));
				if (o < Urbanismo.ASFALTO)
					continue;
				BlockState b = l.getBlockState(new BlockPos(x, y, z)), a1 = l.getBlockState(new BlockPos(x, y + 1, z)), a3 = l.getBlockState(new BlockPos(x, y + 3, z));
				boolean asf = b.is(RegistroMetropole.ASFALTO.get()) || b.is(RegistroMetropole.AMARELO.get()) || b.is(RegistroMetropole.BRANCO.get());
				if (!asf || !(a1.isAir() || a1.canBeReplaced()) || !(a3.isAir() || a3.is(BlockTags.LEAVES))) {
					ruim++;
					if (erros.length() < 400)
						erros.append(' ').append(x).append(',').append(z).append(':').append(b.getBlock()).append('/').append(a1.getBlock());
				}
			}
		h.assertValueEqual(ruim, 0, "rua com defeito:" + erros);
		// Estrada: contínua, com degraus de no máximo meio bloco e passagem livre.
		Perfil f = Metropoles.perfil(l, r);
		int[] obras = new int[3];
		for (int i = 0; i < r.tamanho(); i++) {
			obras[f.obra[i]]++;
			if (i > 0)
				h.assertTrue(Math.abs(f.meios[i] - f.meios[i - 1]) <= 1, "degrau na estrada em " + i);
		}
		h.assertTrue(Math.abs(f.meios[0] - (2 * y + 2)) <= 1, "estrada não encaixa na cidade: " + f.meios[0] + " / " + (2 * y + 2));
		// Anda pela estrada inteira, uma amostra a cada 40 blocos.
		for (int i = 4; i < r.tamanho(); i += 40) {
			int x = Mth.floor(r.x[i]), z = Mth.floor(r.z[i]), py = Math.floorDiv(f.meios[i], 2) - 1;
			BlockState b = l.getBlockState(new BlockPos(x, py, z));
			if (!b.is(RegistroMetropole.ASFALTO.get()) && !b.is(RegistroMetropole.LAJE.get()) && !b.is(RegistroMetropole.AMARELO.get()) || !l.getBlockState(new BlockPos(x, py + 2, z)).isAir() || !l.getBlockState(new BlockPos(x, py + 3, z)).isAir()) {
				ruim++;
				erros.append(" i=").append(i).append(" obra ").append(f.obra[i]).append(' ').append(x).append(' ').append(py).append(' ').append(z).append(':').append(b.getBlock()).append('/')
						.append(l.getBlockState(new BlockPos(x, py + 2, z)).getBlock());
			}
		}
		ModEspiritismoMinecraftMod.LOGGER.info("[Metropole][teste] estrada {} -> {}: {} blocos (terra {}, ponte {}, túnel {})", r.a.nome(), r.b.nome(), r.tamanho(), obras[0], obras[1], obras[2]);
		h.assertValueEqual(ruim, 0, "estrada com defeito:" + erros);
		BlockPos centro = Metropoles.predio(l, Modelo.CENTRO_URBANO, new BlockPos(c.x(), y, c.z()));
		h.assertTrue(centro != null && Metropoles.em(l, centro) == c, "centro espírita da cidade: " + centro);
		List<Malha.Rota> chunk = m.rotasNoChunk(p[0] + 20 >> 4, p[1] >> 4);
		h.assertTrue(chunk.contains(r), "estrada não encontrada no chunk do portão");
		h.assertTrue(!l.getBlockState(new BlockPos(c.x(), y, c.z())).is(Blocks.WATER), "centro alagado");
		h.succeed();
	}

	// ================================================================ Trânsito

	/** Segue milhares de trechos: tudo emendado, carro só no asfalto, gente só na calçada e na faixa, e a viagem chega a outra cidade. */
	private static void trafego(GameTestHelper h) {
		ServerLevel l = h.getLevel().getServer().getLevel(TERRA);
		if (l == null) {
			h.succeed();
			return;
		}
		Malha m = Metropoles.malha(l);
		Malha.Rota rota = null;
		for (int d = 0; d < 5 && rota == null; d++)
			for (int i = -d; i <= d && rota == null; i++)
				rota = m.rota(i, d, true);
		h.assertTrue(rota != null, "nenhuma estrada");
		Malha.Cidade c = rota.a;
		Metropoles.perfil(l, rota);
		int y = Metropoles.piso(l, c);
		Trafego v = new Trafego();
		RandomSource r = RandomSource.create(42);
		for (boolean calcada : new boolean[]{false, true}) {
			int trechos = 0, estrada = 0, cruz = 0, chegou = 0, nasceu = 0;
			for (int k = 0; k < 60; k++) {
				int[] g = c.portao(1);
				Vec3 perto = k % 3 == 0 ? new Vec3(g[0] - 20, y + 1, g[1]) : new Vec3(c.x() + r.nextInt(300) - 150, y + 1, c.z() + r.nextInt(300) - 150);
				Trecho t = v.sortear(l, perto, 30, 80, r, calcada);
				if (t == null)
					continue;
				nasceu++;
				double d0 = Math.hypot(t.pontos()[0].x - perto.x, t.pontos()[0].z - perto.z);
				h.assertTrue(d0 >= 30 && d0 <= 80, "nasceu a " + d0);
				for (int q = 0; q < 120 && t != null; q++) {
					trechos++;
					if (t.cruzamento())
						cruz++;
					if (t.id().startsWith("e:"))
						estrada++;
					Vec3 a = null;
					for (Vec3 p : t.pontos()) {
						h.assertTrue(a == null || a.distanceTo(p) < 1.6, "salto dentro de " + t.id());
						a = p;
						if (t.id().contains("e:"))
							continue;
						Malha.Cidade o = m.em(p.x, p.z, 1);
						h.assertTrue(o != null, "fora da cidade em " + t.id());
						if (Math.max(Math.abs(p.x - o.x()), Math.abs(p.z - o.z())) > o.raio() + Urbanismo.MEIA_RUA - 0.1)
							continue; // na linha do portão
						if (o != c)
							chegou++;
						Urbanismo u = Urbanismo.de(o);
						byte chao = u.chao(u.u(Mth.floor(p.x)), u.v(Mth.floor(p.z)));
						h.assertTrue(calcada ? chao == Urbanismo.CALCADA || t.cruzamento() && chao >= Urbanismo.ASFALTO : chao >= Urbanismo.ASFALTO, (calcada ? "pedestre" : "carro") + " fora do lugar (" + chao + ") em " + t.id());
					}
					Trecho n = v.seguinte(l, t, r, calcada);
					if (n != null)
						h.assertTrue(n.pontos()[0].distanceTo(a) < 0.05, "emenda aberta: " + t.id() + " -> " + n.id() + " " + a + " / " + n.pontos()[0]);
					t = n;
				}
			}
			ModEspiritismoMinecraftMod.LOGGER.info("[Metropole][teste] trânsito {}: {} partidas, {} trechos, {} travessias, {} de estrada, {} pontos em outra cidade", calcada ? "a pé" : "de carro", nasceu, trechos, cruz, estrada,
					chegou);
			h.assertTrue(nasceu > 40 && trechos > 3000 && cruz > 500, "movimento de menos: " + nasceu + "/" + trechos + "/" + cruz);
			h.assertTrue(calcada || estrada > 20 && chegou > 0, "ninguém pegou a estrada: " + estrada + ", " + chegou);
		}
		h.succeed();
	}
}
