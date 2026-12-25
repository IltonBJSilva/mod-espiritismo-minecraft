package net.mcreator.modespiritismominecraft.espiritismo.populacao.teste;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.*;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Falario.Topico;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Compositor;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.regex.Pattern;
import java.util.function.Consumer;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.HashMap;
import java.util.ArrayList;

/** GameTests dos moradores registrados: identidade, laços, falas, aparência, corpos e custo. */
@EventBusSubscriber
public final class TestesMoradores {
	private static final long SEMENTE = 0x1234_5678_9ABCL;
	private static final int N = 5000;

	private record Teste(int maxTicks, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("povo_unicos_e_deterministas", new Teste(100, TestesMoradores::unicos));
		TESTES.put("povo_lacos_reciprocos", new Teste(100, TestesMoradores::lacos));
		TESTES.put("povo_falas_de_todos_os_graus", new Teste(200, TestesMoradores::falas));
		TESTES.put("povo_horarios", new Teste(100, TestesMoradores::horarios));
		TESTES.put("povo_aparencia", new Teste(100, TestesMoradores::aparencia));
		TESTES.put("povo_ruas", new Teste(100, TestesMoradores::ruas));
		TESTES.put("povo_um_corpo_por_indice", new Teste(40, TestesMoradores::corpos));
		TESTES.put("povo_memoria", new Teste(40, TestesMoradores::memoria));
		TESTES.put("povo_cidade_viva_limite_e_custo", new Teste(14000, TestesMoradores::cidadeViva));
	}

	private TestesMoradores() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, helper -> TESTES.forEach((nome, t) -> helper.register(id(nome), t.funcao())));
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> ambiente = event.registerEnvironment(id("moradores_padrao"));
		TESTES.forEach((nome, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(ambiente, Identifier.withDefaultNamespace("empty"), t.maxTicks(), 0, true))));
	}

	// ================================================================ Identidade

	private static String ficha(Cidadao c) {
		return c.grau + "|" + c.mulher + "|" + c.idade + "|" + c.origem() + "|" + c.profissao().m() + "|" + c.meses + "|" + c.tarefa().papel() + c.tarefa().zona() + "|" + c.temperamento().jeito() + "|" + c.gosto().texto() + "|"
				+ c.aprendizado() + "|" + c.folga + "|" + c.bairro() + "|" + c.aparencia;
	}

	private static void unicos(GameTestHelper h) {
		Set<String> s1 = new HashSet<>(Tabelas.SOBRENOMES_1), s2 = new HashSet<>(Tabelas.SOBRENOMES_2), f = new HashSet<>(Tabelas.NOMES_F), m = new HashSet<>(Tabelas.NOMES_M);
		h.assertValueEqual(s1.size(), Tabelas.SOBRENOMES_1.size(), "sobrenomes 1 sem repetição");
		h.assertValueEqual(s2.size(), Tabelas.SOBRENOMES_2.size(), "sobrenomes 2 sem repetição");
		h.assertTrue(f.size() == Tabelas.NOMES_F.size() && m.size() == Tabelas.NOMES_M.size(), "prenomes sem repetição");
		s1.retainAll(s2);
		f.retainAll(m);
		h.assertTrue(s1.isEmpty() && f.isEmpty(), "listas de nomes se cruzam: " + s1 + f);
		h.assertTrue(Censo.MAXIMO >= 10000 && Censo.MAXIMO <= 16383, "teto da população: " + Censo.MAXIMO);
		Censo a = Censo.novo(SEMENTE), b = Censo.novo(SEMENTE), outro = Censo.novo(SEMENTE + 1);
		long t0 = System.nanoTime();
		for (int i = 0; i < N; i++)
			a.get(i);
		long ms = (System.nanoTime() - t0) / 1_000_000;
		ModEspiritismoMinecraftMod.LOGGER.info("[Povo] {} moradores gerados em {} ms", N, ms);
		Set<String> nomes = new HashSet<>(), fichas = new HashSet<>();
		int[] graus = new int[Grau.values().length];
		int diferentes = 0;
		for (int i = N - 1; i >= 0; i--) { // ordem inversa: a identidade não depende de quem foi visto antes
			Cidadao c = b.get(i), d = a.get(i);
			h.assertTrue(nomes.add(c.nome()), "nome repetido: " + c.nome());
			h.assertTrue(fichas.add(ficha(c)), "combinação repetida: " + ficha(c));
			h.assertTrue(c.nome().equals(d.nome()) && ficha(c).equals(ficha(d)) && c.laco == d.laco, "não é determinístico: " + i);
			h.assertTrue(c.idade >= 16 && c.idade <= 85, "idade " + c.idade);
			h.assertTrue(c.tarefa().graus().indexOf(c.grau.letra) >= 0, "tarefa de outro grau em " + i + ": " + c.papel());
			int anos = c.meses / 12;
			h.assertTrue(c.conhecido() || anos >= c.profissao().minAnos() && anos <= c.profissao().maxAnos(), "ofício fora de época: " + c.profissao().m() + " " + c.tempo());
			graus[c.grau.ordinal()]++;
			if (!outro.get(i).nome().equals(c.nome()))
				diferentes++;
			if (!c.conhecido()) {
				Perfil p = Perfis.get(c.perfil().id());
				h.assertTrue(p != null && p.nome().equals(c.nome()) && !p.nomeado(), "perfil do morador " + i + " não se resolve pelo id");
			}
		}
		h.assertTrue(diferentes > N * 0.95, "outra semente deveria dar outra gente");
		for (Grau g : Grau.values())
			h.assertTrue(Math.abs(graus[g.ordinal()] * 100.0 / N - g.parte) < 3 && graus[g.ordinal()] > 0, "proporção de " + g + ": " + graus[g.ordinal()]);
		h.assertValueEqual(Censo.total(5000, 60), 5000, "população padrão");
		h.assertTrue(Censo.total(5000, 700) == 8400 && Censo.total(5000, 99999) == Censo.MAXIMO, "a população cresce com as moradias, até o teto");
		h.succeed();
	}

	private static void lacos(GameTestHelper h) {
		Censo c = Censo.novo(SEMENTE);
		Map<Tabelas.Relacao, Integer> n = new HashMap<>();
		for (int i = 0; i < N; i++) {
			Cidadao a = c.get(i), b = a.outro();
			h.assertTrue(b.indice != i && b.indice >= 0 && b.indice < N, "laço inválido em " + i);
			h.assertValueEqual(b.laco, i, "laço recíproco");
			h.assertTrue(a.relacao == b.relacao, "a relação é a mesma dos dois lados");
			n.merge(a.relacao, 1, Integer::sum);
			if (a.relacao.terra)
				h.assertTrue(a.origem().equals(b.origem()) && Math.abs(a.meses - b.meses) <= 360, "vínculo da Terra sem época ou lugar em comum");
			if (a.relacao == Tabelas.Relacao.IRMAOS) {
				h.assertValueEqual(a.nome().substring(a.primeiro().length()), b.nome().substring(b.primeiro().length()), "irmãos com o mesmo sobrenome");
				h.assertValueEqual(a.aparencia().pele(), b.aparencia().pele(), "irmãos parecidos");
			}
			if (a.relacao == Tabelas.Relacao.COLEGAS)
				h.assertValueEqual(a.tarefa().setor(), b.tarefa().setor(), "colegas no mesmo setor");
		}
		h.assertValueEqual(n.size(), Tabelas.Relacao.values().length, "todas as relações aparecem");
		h.succeed();
	}

	// ================================================================ Falas

	private static final Pattern SO_HOMEM = Pattern.compile("(estaria perdido|Obrigado (por|pela)|(nada|tudo) sozinho|mais calmo|estiver errado|preocupado com|Eu mesmo|bem cuidado\\.|Um servidor como|sou (jardineiro|enfermeiro|instrutor|costureiro)\\b)");
	private static final Pattern SO_MULHER = Pattern.compile("(estaria perdida|Obrigada (por|pela)|(nada|tudo) sozinha|mais calma\\.|estiver errada|preocupada com|Eu mesma|bem cuidada\\.|Uma servidora como|sou (jardineira|enfermeira|instrutora|costureira)\\b)");
	private static final Pattern RUIM = Pattern.compile("[{}|]|  |\\.\\.\\.\\.|[^.]\\.\\.(?!\\.)| [.,;:!?]|null|[,;:]$|\\b(de o|de a|em o|em a|uma o)\\b");

	private static void falas(GameTestHelper h) {
		Set<String> ids = new HashSet<>();
		for (Ensinos.Ensino e : Ensinos.TODOS) {
			h.assertTrue(ids.add(e.id()), "ensino repetido: " + e.id());
			h.assertTrue(e.ref().matches(".*(q\\.|cap\\.).*\\d.*|.*cap\\. [IVX]+.*"), "ensino sem referência: " + e.id());
			h.assertTrue(net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Catalogo.get(e.obra()) != null, "obra fora do catálogo: " + e.obra());
		}
		h.assertTrue(Ensinos.TODOS.size() >= 55 && Ensinos.comBreve().size() >= 30, "poucos ensinos");
		StringBuilder poucas = new StringBuilder();
		for (Grau g : Grau.values())
			for (Topico t : Topico.values())
				if (t != Topico.ONDE_SABE && Falas.combinacoes(g, t) < 48)
					poucas.append(' ').append(g).append('/').append(t).append('=').append(Falas.combinacoes(g, t));
		h.assertTrue(poucas.isEmpty(), "poucas combinações:" + poucas);
		Censo censo = Censo.novo(SEMENTE);
		Map<Grau, Set<String>> ouvidas = new HashMap<>();
		Map<Grau, long[]> tamanho = new HashMap<>();
		int total = 0;
		for (int i = 0; i < N; i++) {
			Cidadao c = censo.get(i);
			for (Topico t : Topico.values())
				for (int vez = i % 3; vez < 9; vez += 4) {
					String s = Falas.montar(c, t, vez, i * 977L, Map.of("lugar", "a Biblioteca", "direcao", "a 40 blocos, ao norte"));
					total++;
					if (RUIM.matcher(s).find())
						h.fail("fala malformada (" + c.grau + "/" + t + "): " + s);
					if ((c.mulher ? SO_HOMEM : SO_MULHER).matcher(s).find())
						h.fail("concordância errada (" + (c.mulher ? "mulher" : "homem") + "): " + s);
					if (c.grau == Grau.RECEM_CHEGADO && (s.contains("q. ") || s.contains("cap. ")))
						h.fail("recém-chegado não cita questão: " + s);
					if (t == Topico.ENSINA && (c.grau == Grau.INSTRUTOR || c.grau == Grau.BENFEITOR))
						h.assertTrue(s.contains("q. ") || s.contains("cap. "), "instrutor sem referência: " + s);
					ouvidas.computeIfAbsent(c.grau, k -> new HashSet<>()).add(s);
					long[] m = tamanho.computeIfAbsent(c.grau, k -> new long[2]);
					m[0] += s.length();
					m[1]++;
				}
			h.assertFalse(RUIM.matcher(Falas.aceno(c, i * 31L) + Falas.entreouvida(c, i, 0)).find(), "aceno/conversa malformados em " + i);
		}
		for (Grau g : Grau.values())
			ModEspiritismoMinecraftMod.LOGGER.info("[Povo] {}: {} falas diferentes ouvidas, média de {} letras", g, ouvidas.get(g).size(), tamanho.get(g)[0] / tamanho.get(g)[1]);
		h.assertTrue(tamanho.get(Grau.BENFEITOR)[0] / tamanho.get(Grau.BENFEITOR)[1] < tamanho.get(Grau.INSTRUTOR)[0] / tamanho.get(Grau.INSTRUTOR)[1] / 2, "benfeitor fala pouco");
		h.assertTrue(ouvidas.get(Grau.TRABALHADOR).size() > 10000, "pouca variedade");
		// A mesma pessoa não repete a fala por muitas conversas.
		Cidadao c = censo.get(1234);
		Set<String> casuais = new HashSet<>();
		for (int v = 0; v < 12; v++)
			casuais.add(Falas.montar(c, Topico.CASUAL, v, 2000, Map.of()));
		h.assertValueEqual(casuais.size(), 12, "falas casuais seguidas sem repetir");
		ModEspiritismoMinecraftMod.LOGGER.info("[Povo] {} falas conferidas", total);
		if (System.getenv("ESPIRITISMO_AMOSTRA") != null)
			Amostra.gravar(System.getenv("ESPIRITISMO_AMOSTRA"), censo);
		h.succeed();
	}

	private static void horarios(GameTestHelper h) {
		Censo censo = Censo.novo(SEMENTE);
		Set<String> estacoes = new HashSet<>(Horario.estacoes());
		int[] andando = new int[24], esperando = new int[24], fora = new int[24];
		for (int hora = 0; hora < 24; hora++)
			for (int i = 0; i < N; i++) {
				Cidadao c = censo.get(i);
				Horario.Momento m = Horario.em(c, 24000L * 3 + hora * 1000L);
				h.assertTrue(m.zona().equals(Horario.CASA) || Zonas.COTA.containsKey(m.zona()) || estacoes.contains(m.zona()), "zona sem lugar: " + m.zona());
				if (m.afazer() == Horario.Afazer.CAMINHO)
					andando[hora]++;
				if (m.afazer() == Horario.Afazer.ESPERA)
					esperando[hora]++;
				if (m.afazer() != Horario.Afazer.DESCANSO)
					fora[hora]++;
				if (c.grau == Grau.RECEM_CHEGADO)
					h.assertTrue(m.afazer() != Horario.Afazer.CAMINHO && m.afazer() != Horario.Afazer.ESPERA, "recém-chegado fica por perto");
			}
		h.assertTrue(andando[0] > N / 6, "de manhã muita gente a caminho: " + andando[0]);
		h.assertTrue(esperando[0] > 100 && esperando[8] > 100, "gente nas estações na ida e na volta: " + esperando[0] + ", " + esperando[8]);
		h.assertTrue(fora[3] > N * 0.8 && fora[20] < N * 0.35 && fora[20] > 50, "dia cheio, noite calma: " + fora[3] + ", " + fora[20]);
		h.assertTrue(Horario.ritmo(20000) < Horario.ritmo(3000), "menos corpos à noite");
		h.succeed();
	}

	// ================================================================ Aparência

	private static int[] camada(String arquivo) {
		try (var in = TestesMoradores.class.getResourceAsStream("/assets/" + ModEspiritismoMinecraftMod.MODID + "/textures/pessoas/" + arquivo + ".png")) {
			if (in == null)
				return null;
			var img = javax.imageio.ImageIO.read(in);
			return img.getWidth() == 64 && img.getHeight() == 64 ? img.getRGB(0, 0, 64, 64, null, 0, 64) : null;
		} catch (java.io.IOException e) {
			return null;
		}
	}

	static final Map<String, int[]> CAMADAS = new HashMap<>();

	static int[] skin(Aparencia a) {
		return Compositor.compor(a, k -> CAMADAS.computeIfAbsent(k, TestesMoradores::camada));
	}

	private static void aparencia(GameTestHelper h) {
		for (String a : Compositor.arquivos())
			h.assertTrue(camada(a) != null, "camada ausente ou fora de 64x64: " + a);
		Censo censo = Censo.novo(SEMENTE);
		Set<Long> codigos = new HashSet<>();
		Set<Integer> pixels = new HashSet<>();
		for (int i = 0; i < N; i++) {
			Aparencia a = censo.get(i).aparencia();
			h.assertTrue(a.equals(Aparencia.ler(a.codigo())), "ida e volta do código: " + a);
			codigos.add(a.compacta());
			h.assertTrue(a.mulher() ? a.barba() == Aparencia.SEM_BARBA : !a.nomeEstilo().equals("vestido"), "barba/vestido trocados: " + a);
			if (i < 600) {
				int[] p = skin(a);
				h.assertTrue(p != null && p[8 * 64 + 8] >>> 24 == 255 && p[20 * 64 + 20] >>> 24 == 255, "skin sem rosto ou corpo");
				pixels.add(java.util.Arrays.hashCode(p));
			}
		}
		h.assertValueEqual(codigos.size(), N, "aparências diferentes");
		h.assertValueEqual(pixels.size(), 600, "skins compostas diferentes");
		h.assertTrue(Aparencia.ler("") == null && Aparencia.ler("%") == null && Aparencia.ler(Long.toString(Long.MAX_VALUE, 36)) != null, "leitura tolerante");
		h.assertValueEqual(Aparencia.de(7L, "vestido", false, 30).nomeEstilo(), "tunica", "vestido em homem vira túnica");
		h.succeed();
	}

	// ================================================================ Ruas

	private static void ruas(GameTestHelper h) {
		List<BlockPos> pontos = new ArrayList<>();
		for (LayoutColonia.Edificio e : LayoutColonia.edificios())
			pontos.add(new BlockPos(e.frente(2)[0], 0, e.frente(2)[1]));
		int feitas = 0, chegaram = 0;
		long t0 = System.nanoTime();
		for (int i = 0; i < pontos.size(); i++) {
			BlockPos a = pontos.get(i), b = pontos.get((i * 7 + 3) % pontos.size());
			if (a.distSqr(b) > 160 * 160 || a.equals(b))
				continue;
			feitas++;
			List<int[]> r = Ruas.rota(a.getX(), a.getZ(), b.getX(), b.getZ());
			if (r.isEmpty())
				continue;
			int[] fim = r.get(r.size() - 1);
			if (fim[0] == b.getX() && fim[1] == b.getZ())
				chegaram++;
			for (int k = 0; k < r.size() - 1; k++)
				h.assertTrue(LayoutColonia.chao(r.get(k)[0], r.get(k)[1]) != LayoutColonia.Chao.AGUA && LayoutColonia.distanciaEdificio(r.get(k)[0], r.get(k)[1]) > 0, "rota passa por água ou prédio");
		}
		ModEspiritismoMinecraftMod.LOGGER.info("[Povo] rotas: {} de {} chegaram, {} us em média", chegaram, feitas, feitas == 0 ? 0 : (System.nanoTime() - t0) / 1000 / feitas);
		h.assertTrue(feitas > 10 && chegaram >= feitas * 0.9, "rotas que chegam: " + chegaram + " de " + feitas);
		h.succeed();
	}

	// ================================================================ Corpos

	private static void corpos(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		BlockPos pos = h.absolutePos(new BlockPos(2, 1, 2));
		int i = 4321;
		MoradorEntity a = Povoamento.corporificar(l, i, "praca", pos);
		h.assertTrue(a != null && a.indice() == i && Povoamento.corpo(i) == a, "corpo do índice");
		h.assertTrue(Povoamento.corporificar(l, i, "praca", pos) == null, "segundo corpo recusado");
		// Uma cópia temporária feita por fora também é recusada; uma salva (ovo) fica no lugar da temporária.
		MoradorEntity copia = RegistroPopulacao.MORADOR.get().create(l, EntitySpawnReason.EVENT);
		copia.definirPerfil(a.perfil());
		copia.marcarTemporario();
		copia.snapTo(Vec3.atBottomCenterOf(pos));
		h.assertFalse(l.addFreshEntity(copia), "cópia temporária recusada");
		MoradorEntity salva = RegistroPopulacao.MORADOR.get().create(l, EntitySpawnReason.EVENT);
		salva.definirPerfil(a.perfil());
		salva.snapTo(Vec3.atBottomCenterOf(pos));
		h.assertTrue(l.addFreshEntity(salva) && a.isRemoved() && Povoamento.corpo(i) == salva, "o morador salvo tem preferência");
		MoradorEntity outra = RegistroPopulacao.MORADOR.get().create(l, EntitySpawnReason.EVENT);
		outra.definirPerfil(salva.perfil());
		outra.snapTo(Vec3.atBottomCenterOf(pos));
		h.assertTrue(l.addFreshEntity(outra) && outra.indice() != i && Povoamento.corpo(outra.indice()) == outra, "duas salvas: a segunda vira outra pessoa");
		outra.discard();
		salva.discard();
		h.assertTrue(Povoamento.corpo(i) == null, "corpo liberado");
		// Passageiro: some de cena, não ganha outro corpo e volta a mesma pessoa.
		PopulacaoApi.Passageiro v = PopulacaoApi.embarcar(l, pos, 200);
		h.assertTrue(Aparencia.ler(v.aparencia()) != null && !v.nome().isEmpty(), "passageiro com nome e aparência");
		h.assertTrue(Povoamento.corporificar(l, v.indice(), "praca", pos) == null, "quem viaja não tem corpo na cidade");
		PopulacaoApi.desembarcar(l, v.indice(), null);
		MoradorEntity volta = Povoamento.corporificar(l, v.indice(), "praca", pos);
		h.assertTrue(volta != null && volta.perfil().nome().equals(v.nome()), "desembarcou a mesma pessoa");
		volta.discard();
		h.succeed();
	}

	private static void memoria(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		h.assertValueEqual(MemoriaMoradores.falar(p, 40, 1000).encontros(), 0, "primeira vez");
		h.assertValueEqual(MemoriaMoradores.falar(p, 40, 2000).encontros(), 1, "mesmo dia não conta de novo");
		h.assertValueEqual(MemoriaMoradores.falar(p, 40, 30000).encontros(), 1, "voltou no outro dia");
		MemoriaMoradores.Lembranca x = MemoriaMoradores.falar(p, 40, 30100);
		h.assertTrue(x.encontros() == 2 && x.falas() == 3 && x.dia() == 1, "encontros e falas: " + x);
		for (int i = 100; i < 100 + MemoriaMoradores.TETO; i++)
			MemoriaMoradores.falar(p, i, 1000);
		MemoriaMoradores m = MemoriaMoradores.de(p);
		h.assertTrue(m.quantas() == MemoriaMoradores.TETO && !m.conhece(40) && m.conhece(100), "teto: esquece quem está há mais tempo sem conversa");
		var j = MemoriaMoradores.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, m).getOrThrow();
		MemoriaMoradores r = MemoriaMoradores.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, j).getOrThrow();
		h.assertTrue(r.emOrdem().equals(m.emOrdem()), "salva e lê na mesma ordem");
		h.succeed();
	}

	// ================================================================ Cidade viva: limite, unicidade em jogo, movimento e custo

	/** Imita o traçado (ruas, gramado, água, prédios maciços e bancos) em volta da praça, longe dos outros testes. */
	private static void cidadeViva(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		BlockPos o = new BlockPos(9000, 100, 9000);
		int raio = 104;
		List<ChunkPos> area = AreaTeste.carregar(l, o.getX() - raio, o.getZ() - raio, o.getX() + raio, o.getZ() + raio);
		BlockState banco = Blocks.BIRCH_STAIRS.defaultBlockState();
		for (int x = -raio; x <= raio; x++)
			for (int z = -raio; z <= raio; z++) {
				LayoutColonia.Chao c = LayoutColonia.chao(x, z);
				BlockPos p = o.offset(x, 0, z);
				boolean predio = LayoutColonia.distanciaEdificio(x, z) == 0;
				if (c == LayoutColonia.Chao.AGUA && !predio) {
					l.setBlock(p.below(2), Blocks.STONE.defaultBlockState(), 2);
					l.setBlock(p.below(), Blocks.WATER.defaultBlockState(), 2);
					continue;
				}
				l.setBlock(p, (c == LayoutColonia.Chao.GRAMA ? Blocks.GRASS_BLOCK : Blocks.SMOOTH_QUARTZ).defaultBlockState(), 2);
				if (predio)
					for (int y = 1; y < 4; y++)
						l.setBlock(p.above(y), Blocks.QUARTZ_BLOCK.defaultBlockState(), 2);
				else if (c == LayoutColonia.Chao.PRACA && Math.floorMod(x, 9) == 0 && Math.floorMod(z, 9) == 0)
					l.setBlock(p.above(), banco.setValue(StairBlock.FACING, Direction.NORTH), 2);
			}
		// Os pontos que ficam dentro de prédios maciços (salões) precisam de lugar de pé.
		for (BlockPos p : LayoutColonia.pontosRelativos().values())
			if (Math.abs(p.getX()) < raio - 6 && Math.abs(p.getZ()) < raio - 6 && LayoutColonia.distanciaEdificio(p.getX(), p.getZ()) == 0)
				for (BlockPos q : BlockPos.betweenClosed(o.offset(p.getX() - 4, 1, p.getZ() - 4), o.offset(p.getX() + 4, 3, p.getZ() + 4)))
					l.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
		// Bancos perto dos pontos de encontro, como na cidade de verdade.
		for (BlockPos p : LayoutColonia.pontosRelativos().values())
			for (int[] d : new int[][]{{4, 4}, {-4, 4}, {4, -4}, {-4, -4}}) {
				BlockPos q = o.offset(p.getX() + d[0], 1, p.getZ() + d[1]);
				if (Math.abs(p.getX()) < raio - 6 && Math.abs(p.getZ()) < raio - 6 && l.getBlockState(q).isAir() && l.getBlockState(q.below()).isSolidRender())
					l.setBlock(q, banco.setValue(StairBlock.FACING, Direction.NORTH), 2);
			}
		ServerPlayer jogador = h.makeMockServerPlayerInLevel();
		jogador.teleportTo(o.getX() + 0.5, o.getY() + 1, o.getZ() + 33.5);
		long[] horas = {300, 3000, 10500, 12500, 14500, 19000};
		String[] nomes = {"saída para o serviço", "manhã de trabalho", "tarde", "prece", "música", "noite"};
		int fase = 2000; // tempo de sobra para chegar ao novo lugar; a medida é da segunda metade
		StringBuilder rel = new StringBuilder();
		Map<Integer, Vec3> antes = new HashMap<>();
		int[] maior = {0}, sentados = {0}, rodas = {0}, molhados = {0};
		Set<Integer> vistos = new HashSet<>();
		long[] custo = {0, 0};
		int[] somaVivos = {0, 0, 0};
		Runnable fim = () -> {
			MoradorEntity.medir = false;
			Povoamento.corpos().stream().filter(m -> m.level() == l && m.blockPosition().distSqr(o) < 40000).forEach(MoradorEntity::discard);
			Locais.cenario(null, null, 0);
			l.getServer().getPlayerList().remove(jogador);
			AreaTeste.soltar(l, area);
		};
		for (int f = 0; f < horas.length; f++) {
			int ff = f;
			h.runAtTickTime(20 + f * fase, () -> {
				Locais.cenario(l, o, horas[ff]);
				MoradorEntity.medir = true;
				MoradorEntity.nanos = 0;
				custo[0] = custo[1] = 0;
				somaVivos[0] = somaVivos[1] = somaVivos[2] = 0;
				sentados[0] = rodas[0] = 0;
			});
			for (int t = 21; t < 20 + fase; t++) {
				int tt = t;
				h.runAtTickTime(f * fase + t, () -> {
					try {
						if (tt % Povoamento.INTERVALO == 0) {
							long n0 = System.nanoTime();
							Povoamento.povoar(l, jogador);
							custo[0] += System.nanoTime() - n0;
							custo[1]++;
						}
						if (tt % 20 != 0)
							return;
						List<MoradorEntity> v = Povoamento.corpos().stream().filter(m -> m.level() == l && m.blockPosition().distSqr(o) < 40000).toList();
						Set<Integer> indices = new HashSet<>();
						int movendo = 0;
						for (MoradorEntity m : v) {
							h.assertTrue(indices.add(m.indice()), "dois corpos do índice " + m.indice());
							vistos.add(m.indice());
							Vec3 a = antes.put(m.indice(), m.position());
							if (a != null && a.distanceToSqr(m.position()) > 0.2)
								movendo++;
							if (tt > fase / 2 && m.sentado())
								sentados[0]++;
							if (tt > fase / 2 && m.rotina().andando())
								rodas[0]++;
							if (m.isInWater())
								molhados[0]++;
						}
						maior[0] = Math.max(maior[0], v.size());
						h.assertTrue(v.size() <= 60, "limite de corpos: " + v.size());
						if (tt > fase / 2) {
							somaVivos[0] += v.size();
							somaVivos[1] += movendo;
							somaVivos[2]++;
						}
						if (tt == fase) {
							String s = String.format(java.util.Locale.ROOT, "%s: %.0f corpos (limite %d), %.0f em movimento (%.0f a caminho), %.1f sentados; IA+física %.3f ms por tick; povoar %.2f ms por chamada", nomes[ff],
									somaVivos[0] / (double) somaVivos[2], Povoamento.limite(l), somaVivos[1] / (double) somaVivos[2], rodas[0] / (double) somaVivos[2], sentados[0] / (double) somaVivos[2], MoradorEntity.nanos / 1e6 / (fase - 1),
									custo[0] / 1e6 / Math.max(1, custo[1]));
							rel.append("\n  ").append(s);
							v.stream().filter(m -> m.rotina().andando() && m.getDeltaMovement().horizontalDistanceSqr() < 1e-4).limit(8).forEach(m -> rel.append("\n      parado a caminho: ").append(m.rotina().estado()));
							h.assertTrue(somaVivos[0] / somaVivos[2] >= (ff == 5 ? 5 : 25), "cidade vazia: " + s);
							int parados = (int) v.stream().filter(m -> m.rotina().andando() && m.getDeltaMovement().horizontalDistanceSqr() < 1e-4).count();
							h.assertTrue(parados <= 12, "gente empacada no caminho: " + parados + rel);
							h.assertTrue(ff < 2 || ff > 4 || sentados[0] > 0, "ninguém sentado nos bancos: " + s);
							h.assertTrue(ff > 2 || somaVivos[1] / somaVivos[2] >= 3, "ninguém se move: " + s);
							h.assertTrue(MoradorEntity.nanos / 1e6 / (fase - 1) < 15, "custo alto: " + s);
						}
					} catch (RuntimeException e) {
						fim.run();
						throw e;
					}
				});
			}
		}
		h.runAtTickTime(30 + horas.length * fase, () -> {
			fim.run();
			ModEspiritismoMinecraftMod.LOGGER.info("[Povo] cidade viva: pico de {} corpos, {} pessoas diferentes, {} amostras na água{}", maior[0], vistos.size(), molhados[0], rel);
			h.assertTrue(molhados[0] < 10, "gente atravessando a água: " + molhados[0]);
			h.succeed();
		});
	}
}
