package net.mcreator.modespiritismominecraft.espiritismo.personagens.teste;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Catalogo;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.npc.NpcApi;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Aparecimento;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Conversa;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.ItensPersonagens;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.PersonagemEntity;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagens;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Pioneiros;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.RegistroPersonagens;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.RetratoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Volumes;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** GameTests da área "personagens". */
@EventBusSubscriber
public final class TestesPersonagens {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("livros_catalogo", TestesPersonagens::catalogo);
		TESTES.put("livros_um_de_cada", TestesPersonagens::umDeCada);
		TESTES.put("livros_conversa_e_escolha", TestesPersonagens::conversa);
		TESTES.put("livros_itens", TestesPersonagens::itens);
		TESTES.put("livros_galeria", TestesPersonagens::galeria);
		TESTES.put("livros_missoes", TestesPersonagens::missoes);
		TESTES.put("livros_embrulho_e_ficha", TestesPersonagens::embrulhoEFicha);
	}

	private TestesPersonagens() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void funcoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((n, t) -> h.register(id(n), t)));
	}

	@SubscribeEvent
	public static void testes(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> amb = event.registerEnvironment(id("livros_padrao"));
		TESTES.forEach((n, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 40, 0, true))));
	}

	private static boolean recurso(String caminho) {
		return TestesPersonagens.class.getResource("/assets/" + ModEspiritismoMinecraftMod.MODID + "/" + caminho) != null;
	}

	private static Player jogador(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		var v = h.absoluteVec(new net.minecraft.world.phys.Vec3(0.5, 1, 0.5));
		p.setPos(v.x, v.y, v.z);
		return p;
	}

	// ----------------------------------------------------------------

	private static void catalogo(GameTestHelper h) {
		List<Personagem> todos = Personagens.todos();
		h.assertTrue(todos.size() >= 25 && todos.size() <= 40, "entre 25 e 40 personagens: " + todos.size());
		Set<String> nomes = new HashSet<>(), falas = new HashSet<>(), existentes = new HashSet<>();
		for (Perfil p : Perfis.todos().values())
			if (p.categoria() != Perfil.Categoria.GENERICO)
				existentes.add(p.id());
		Map<String, Integer> porLugar = new LinkedHashMap<>();
		for (Personagem x : todos) {
			h.assertTrue(nomes.add(x.nome()), "nome repetido: " + x.nome());
			h.assertFalse(existentes.contains(x.id()), x.id() + " já existe na população");
			h.assertTrue(Catalogo.get(x.obra()) != null, x.id() + ": obra fora do catálogo: " + x.obra());
			h.assertTrue(x.falas().size() >= 4 && x.falas().size() <= 8, x.id() + ": de 4 a 8 falas");
			for (String f : x.falas()) {
				h.assertTrue(falas.add(f), x.id() + ": fala repetida");
				h.assertTrue(!f.isBlank() && f.length() <= 260, x.id() + ": fala vazia ou longa demais");
			}
			h.assertTrue(x.pergunta() != null && x.pergunta().opcoes().size() >= 3, x.id() + ": pergunta com escolhas");
			for (Personagem.Opcao o : x.pergunta().opcoes())
				h.assertFalse(o.texto().isBlank() || o.resposta().isBlank(), x.id() + ": opção sem retorno");
			for (String s : List.of(x.capitulos(), x.papel(), x.onde(), x.ensina(), x.referencia()))
				h.assertFalse(s.isBlank(), x.id() + ": campo vazio");
			h.assertTrue(Conversa.rotulo(x).contains(Personagens.titulo(x.obra())) && Conversa.rotulo(x).contains("fala adaptada para o jogo"), x.id() + ": sem rótulo");
			h.assertTrue(recurso("textures/personagens/" + x.id() + ".png"), x.id() + ": sem skin");
			if (x.plano() == Personagem.Plano.TERRA)
				h.assertTrue(Lugares.get(x.local()) != null, x.id() + ": lugar não existe");
			porLugar.merge(x.plano() + x.local(), 1, Integer::sum);
		}
		porLugar.forEach((l, n) -> h.assertTrue(n <= 3, "gente demais em " + l + ": " + n));
		for (String obra : List.of("nosso_lar", "os_mensageiros", "missionarios_da_luz", "obreiros_da_vida_eterna", "no_mundo_maior", "libertacao", "entre_a_terra_e_o_ceu", "nos_dominios_da_mediunidade", "acao_e_reacao",
				"sexo_e_destino", "e_a_vida_continua"))
			h.assertTrue(Personagens.daObra(obra).size() >= 2, "menos de 2 personagens em " + obra);
		// Nenhuma pessoa real da galeria fala no jogo como personagem de livro.
		for (Pioneiros.Pioneiro r : Pioneiros.TODOS)
			h.assertFalse(nomes.contains(r.nome()), r.nome() + " é pessoa real");
		h.succeed();
	}

	private static int contar(ServerLevel l, String id) {
		return l.getEntitiesOfClass(PersonagemEntity.class, new AABB(BlockPos.ZERO).inflate(30_000_000), e -> e.isAlive() && id.equals(e.personagemId())).size();
	}

	private static void umDeCada(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		BlockPos alvo = h.absolutePos(new BlockPos(1, 1, 1));
		Personagem x = Personagens.get("aniceto");
		PersonagemEntity a = Aparecimento.garantir(l, x, alvo);
		h.assertTrue(a != null && Aparecimento.garantir(l, x, alvo) == a, "garantir devolve sempre o mesmo");
		h.assertValueEqual(contar(l, "aniceto"), 1, "um Aniceto");
		PersonagemEntity copia = RegistroPersonagens.PERSONAGEM.get().create(l, EntitySpawnReason.EVENT);
		copia.definir(x);
		copia.snapTo(alvo.getX() + 0.5, alvo.getY(), alvo.getZ() + 0.5);
		h.assertFalse(l.addFreshEntity(copia), "a cópia é recusada");
		h.assertValueEqual(contar(l, "aniceto"), 1, "continua um só");
		h.assertFalse(a.hurtServer(l, l.damageSources().generic(), 50), "invulnerável");
		h.assertTrue(NpcApi.ehBenfeitorOuTrabalhador(a), "protegido como trabalhador do bem");
		// Ida e volta pelo disco: o id é salvo e o nome volta.
		var saida = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, l.registryAccess());
		a.saveWithoutId(saida);
		PersonagemEntity lido = RegistroPersonagens.PERSONAGEM.get().create(l, EntitySpawnReason.LOAD);
		lido.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, l.registryAccess(), saida.buildResult()));
		h.assertValueEqual(lido.personagemId(), "aniceto", "id salvo");
		h.assertValueEqual(lido.getUUID(), a.getUUID(), "mesmo UUID: ao recarregar é o próprio oficial");
		a.discard();
		h.assertFalse(Aparecimento.registro(l).containsKey("aniceto"), "remover libera a vaga");
		PersonagemEntity b = Aparecimento.garantir(l, x, alvo);
		h.assertTrue(b != null && b != a, "volta a aparecer");
		b.discard();
		h.succeed();
	}

	private static void conversa(GameTestHelper h) {
		Player p = jogador(h);
		Personagem x = Personagens.get("alexandre");
		h.assertTrue(Conversa.ultimo(p) == null, "ninguém ainda");
		h.assertValueEqual(Conversa.conversar(p, x), 0, "primeira fala");
		h.assertTrue(Conversa.conheceu(p, x) && !Conversa.respondeu(p, x), "conheceu, não respondeu");
		h.assertValueEqual(Conversa.conversar(p, x), 1, "segunda fala");
		for (int i = 2; i < x.falas().size(); i++)
			Conversa.conversar(p, x);
		h.assertValueEqual(Conversa.conversar(p, x), 0, "recomeça depois da última");
		h.assertTrue(Conversa.ultimo(p) == x, "último personagem");
		h.assertFalse(Conversa.responder(p, x, 9), "opção inválida é recusada");
		h.assertFalse(Conversa.respondeu(p, x), "recusada não conta");
		int antes = Moralidade.get(p);
		h.assertTrue(Conversa.responder(p, x, 0), "qualquer resposta serve");
		h.assertTrue(Conversa.respondeu(p, x) && Conversa.escolha(p, x) == 0, "escolha guardada");
		h.assertTrue(Moralidade.get(p) >= antes, "responder nunca tira moralidade");
		h.assertTrue(Conversa.responder(p, x, 1) && Conversa.escolha(p, x) == 1, "dá para repensar");
		ItemStack volume = Volumes.criar("missionarios_da_luz");
		h.assertValueEqual(p.getInventory().countItem(volume.getItem()), 1, "ganhou o volume uma vez");
		Conversa.responder(p, Personagens.get("anacleto"), 1);
		h.assertValueEqual(p.getInventory().countItem(volume.getItem()), 1, "outro personagem do mesmo livro não repete o volume");
		h.succeed();
	}

	private static void itens(GameTestHelper h) {
		var receitas = h.getLevel().getServer().getRecipeManager();
		h.assertTrue(RegistroPersonagens.TODOS.size() >= 10 && RegistroPersonagens.TODOS.size() <= 20, "de 10 a 20 itens: " + RegistroPersonagens.TODOS.size());
		for (String i : RegistroPersonagens.TODOS.keySet()) {
			h.assertTrue(BuiltInRegistries.ITEM.containsKey(id(i)), "item " + i);
			h.assertTrue(receitas.byKey(ResourceKey.create(Registries.RECIPE, id("personagens_" + i))).isPresent(), "receita de " + i);
			h.assertTrue(recurso("items/" + i + ".json"), "modelo de " + i);
		}
		for (String obra : Volumes.TODOS.keySet()) {
			ItemStack s = Volumes.criar(obra);
			var c = s.get(DataComponents.WRITTEN_BOOK_CONTENT);
			h.assertTrue(c != null && c.pages().size() >= 5, obra + ": páginas");
			c.pages().forEach(pg -> h.assertTrue(pg.raw().getString().length() <= 260, obra + ": página longa"));
			h.assertTrue(s.is(ItemTags.LECTERN_BOOKS), obra + " vai no atril");
			h.assertTrue(Catalogo.get(obra) != null, obra + " tem ficha na Biblioteca");
		}
		h.succeed();
	}

	private static void galeria(GameTestHelper h) {
		h.assertValueEqual(RetratoBlock.PIONEIRO.getPossibleValues().size(), Pioneiros.TODOS.size(), "um valor por retrato");
		for (Pioneiros.Pioneiro x : Pioneiros.TODOS) {
			h.assertTrue(recurso("textures/block/galeria/" + x.textura() + ".png"), "retrato de " + x.nome());
			h.assertTrue(x.fatos().size() >= 2 && !x.fonte().isBlank() && !x.datas().isBlank(), x.nome() + ": fatos com fonte");
			for (String f : x.fatos())
				h.assertFalse(f.contains("\"") || f.contains("“"), x.nome() + ": galeria não tem fala");
		}
		Player p = jogador(h);
		BlockPos pos = new BlockPos(1, 1, 1);
		h.setBlock(pos, RegistroPersonagens.RETRATO.get().defaultBlockState());
		h.useBlock(pos, p);
		h.assertValueEqual(RetratoBlock.vistos(p), 1, "clicar conta quem foi");
		p.setShiftKeyDown(true);
		h.useBlock(pos, p);
		h.assertValueEqual(h.getBlockState(pos).getValue(RetratoBlock.PIONEIRO), 1, "agachado troca o retrato");
		h.succeed();
	}

	private static void missoes(GameTestHelper h) {
		Player p = jogador(h);
		long n = Missoes.TODAS.values().stream().filter(m -> m.capitulo().equals(Missoes.LIVROS)).count();
		h.assertTrue(n >= 15, "capítulo Pelos livros: " + n);
		for (Missoes.Missao m : Missoes.TODAS.values())
			if (m.capitulo().equals(Missoes.LIVROS))
				h.assertFalse(m.lugar().startsWith("umb_"), m.id() + ": o capítulo não leva ao Umbral");
		h.assertValueEqual(Missoes.estado(p, Missoes.get("liv_cetico")), Missoes.DISPONIVEL, "aberta desde o começo");
		h.assertValueEqual(Missoes.estado(p, Missoes.get("liv_padre")), Missoes.BLOQUEADA, "espera a anterior");
		Conversa.responder(p, Personagens.get("cetico"), 2);
		h.assertValueEqual(Missoes.estado(p, Missoes.get("liv_cetico")), Missoes.CONCLUIDA, "responder conclui");
		h.assertValueEqual(Missoes.proxima(p, Missoes.get("liv_cetico")).id(), "liv_padre", "leva à próxima");
		h.succeed();
	}

	private static void embrulhoEFicha(GameTestHelper h) {
		Player p = jogador(h);
		var aldeao = h.spawn(EntityType.VILLAGER, new BlockPos(1, 1, 1));
		ItemStack e = new ItemStack(RegistroPersonagens.EMBRULHO.get(), 2);
		h.assertTrue(ItensPersonagens.entregar(p, aldeao, e), "entregou");
		h.assertValueEqual(e.getCount(), 1, "gasta um");
		h.assertFalse(ItensPersonagens.entregar(p, aldeao, e), "recarga evita clique duplo");
		h.assertTrue(DadosNarrativa.tem(p, "livro:embrulho"), "missão concluída");
		ItemStack f = new ItemStack(RegistroPersonagens.FICHA.get(), 3);
		h.assertFalse(ItensPersonagens.anotar(p, f), "sem conversa não há o que anotar");
		Conversa.conversar(p, Personagens.get("silas"));
		h.assertTrue(ItensPersonagens.anotar(p, f), "anota a lição");
		h.assertFalse(ItensPersonagens.anotar(p, f), "não repete a mesma lição");
		h.assertValueEqual(f.getCount(), 2, "gastou uma ficha");
		aldeao.discard();
		h.succeed();
	}
}
