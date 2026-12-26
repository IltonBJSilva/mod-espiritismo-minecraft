package net.mcreator.modespiritismominecraft.espiritismo.jornadas.teste;

import io.netty.buffer.Unpooled;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.ClasseEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Temas;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Central;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Guia;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.RegistroJornadas;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.PacotesJornadas;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.ConfigUmbral2;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regiao;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** GameTests da Central de Jornadas. */
@EventBusSubscriber
public final class TestesJornadas {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("jor_catalogo_ligado", TestesJornadas::catalogo);
		TESTES.put("jor_ordem_e_proxima", TestesJornadas::ordem);
		TESTES.put("jor_descoberta_liga_missoes", TestesJornadas::descoberta);
		TESTES.put("jor_seguir_validado", TestesJornadas::seguir);
		TESTES.put("jor_sensivel_oculto", TestesJornadas::sensivel);
		TESTES.put("jor_pacote_ida_e_volta", TestesJornadas::pacote);
		TESTES.put("jor_guia_paginas", TestesJornadas::guia);
		TESTES.put("jor_guia_muda_com_escolhas", TestesJornadas::escolhas);
		TESTES.put("jor_livro_entregue_uma_vez", TestesJornadas::livro);
	}

	private TestesJornadas() {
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
		Holder<TestEnvironmentDefinition<?>> amb = event.registerEnvironment(id("jornadas_padrao"));
		TESTES.forEach((n, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 20, 0, true))));
	}

	/** Toda missão aponta para lugar, pré-requisito e tema que existem; todo lugar tem missão; toda estrutura existe. */
	private static void catalogo(GameTestHelper h) {
		var estruturas = h.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);
		Set<String> usados = new HashSet<>(), semTema = new HashSet<>();
		for (Missoes.Missao m : Missoes.TODAS.values()) {
			h.assertTrue(m.lugar().isEmpty() || Lugares.get(m.lugar()) != null, m.id() + ": lugar desconhecido " + m.lugar());
			h.assertTrue(m.requer().isEmpty() || Missoes.get(m.requer()) != null, m.id() + ": requisito desconhecido " + m.requer());
			for (String s : List.of(m.titulo(), m.objetivo(), m.aprende(), m.referencia(), m.tema()))
				h.assertFalse(s.isBlank() || s.length() > 300, m.id() + ": texto vazio ou longo demais");
			h.assertTrue(m.id().length() <= 64, m.id() + ": id longo");
			if (Temas.buscar(m.tema()).vazio())
				semTema.add(m.tema());
			usados.add(m.lugar());
			// Sem ciclos de requisitos.
			Missoes.Missao a = m;
			for (int i = 0; !a.requer().isEmpty(); i++) {
				h.assertTrue(i < 50, m.id() + ": ciclo de requisitos");
				a = Missoes.get(a.requer());
			}
		}
		h.assertTrue(semTema.isEmpty(), "temas que não acham nada na Biblioteca: " + semTema);
		for (Lugares.Lugar l : Lugares.TODOS.values()) {
			h.assertTrue(usados.contains(l.id()), l.id() + ": lugar sem nenhuma missão");
			if (l.alvo().startsWith("metro:")) {
				String predio = l.alvo().substring(6);
				h.assertTrue(predio.isEmpty() || net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo.valueOf(predio).metropole(), l.id() + ": prédio não existe");
			} else if (l.plano() == Lugares.Plano.TERRA)
				h.assertTrue(l.alvo().startsWith("#") ? estruturas.get(TagKey.create(Registries.STRUCTURE, id(l.alvo().substring(1)))).isPresent()
						: estruturas.get(ResourceKey.create(Registries.STRUCTURE, id(l.alvo()))).isPresent(), l.id() + ": estrutura não existe");
			else if (l.plano() == Lugares.Plano.UMBRAL && !Lugares.doPosto(l))
				h.assertTrue(Regiao.valueOf(l.alvo()).implementada, l.id() + ": região ainda não existe no mundo");
		}
		h.succeed();
	}

	private static void ordem(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		Jornada.definir(p, Jornada.FALAR_KARDEC);
		h.assertValueEqual(Missoes.estado(p, Missoes.get("ini_centro")), Missoes.DISPONIVEL, "a primeira começa aberta");
		h.assertValueEqual(Missoes.estado(p, Missoes.get("ini_livro")), Missoes.BLOQUEADA, "a segunda espera a primeira");
		Jornada.definir(p, Jornada.LER_LIVRO);
		h.assertValueEqual(Missoes.estado(p, Missoes.get("ini_centro")), Missoes.CONCLUIDA, "falar com o Dirigente conclui");
		h.assertValueEqual(Missoes.proxima(p, Missoes.get("ini_centro")).id(), "ini_livro", "sugere a que foi liberada");
		for (Missoes.Missao m : Missoes.TODAS.values()) {
			Missoes.Missao x = Missoes.proxima(p, m);
			h.assertTrue(x == null || m.capitulo().equals(Missoes.UMBRAL) || !x.capitulo().equals(Missoes.UMBRAL), "o Umbral nunca é sugerido sozinho");
		}
		h.succeed();
	}

	private static void descoberta(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		h.assertTrue(Missoes.abertasEm(p, "nl_governadoria").isEmpty(), "antes de despertar, nada aberto em Nosso Lar");
		h.assertTrue(Central.chegou(p, Lugares.get("nl_chegada")), "primeira chegada é descoberta");
		h.assertFalse(Central.chegou(p, Lugares.get("nl_chegada")), "a segunda não repete o aviso");
		h.assertValueEqual(Missoes.estado(p, Missoes.get("nl_despertar")), Missoes.CONCLUIDA, "chegar conclui o despertar");
		h.assertTrue(Missoes.abertasEm(p, "nl_governadoria").stream().anyMatch(m -> m.id().equals("ver_nl_governadoria")), "a chegada abre os outros lugares");
		h.assertValueEqual(Central.lugares(p)[0], 1, "um lugar descoberto");
		h.succeed();
	}

	private static void seguir(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		Jornada.definir(p, Jornada.CONCLUIDA);
		h.assertFalse(Central.seguir(p, "nao_existe"), "id desconhecido é recusado");
		h.assertFalse(Central.seguir(p, "ame_papeis"), "bloqueada é recusada");
		h.assertFalse(Central.seguir(p, "ini_centro"), "concluída é recusada");
		h.assertTrue(Central.seguir(p, "ter_cidade"), "disponível é aceita");
		h.assertTrue(Central.seguir(p, "ter_vila"), "dá para trocar");
		h.assertValueEqual(Central.seguida(p).id(), "ter_vila", "só uma por vez");
		h.assertFalse(Central.conferir(p), "ainda não terminou");
		Central.chegou(p, Lugares.get("vila"));
		h.assertTrue(Central.conferir(p), "chegar conclui a missão seguida");
		h.assertTrue(Central.seguida(p) == null, "deixa de seguir ao concluir");
		h.succeed();
	}

	private static void sensivel(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		boolean antes = ConfigUmbral2.valeHabilitado();
		try {
			ConfigUmbral2.valeHabilitado(false, false);
			h.assertTrue(Central.montar(p).stream().noneMatch(i -> i.id().equals("umb_vale") || i.id().equals("umb_colonia")), "desligado no servidor: some da central");
			h.assertFalse(Central.chegou(p, Lugares.get("umb_vale")), "nem é anunciado");
			ConfigUmbral2.valeHabilitado(true, false);
			h.assertTrue(Central.montar(p).stream().anyMatch(i -> i.id().equals("umb_vale")), "ligado: aparece");
		} finally {
			ConfigUmbral2.valeHabilitado(antes, false);
		}
		h.succeed();
	}

	private static void pacote(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		var msg = new PacotesJornadas.Abrir("ini_centro", 1, 2, Central.montar(p));
		RegistryFriendlyByteBuf b = new RegistryFriendlyByteBuf(Unpooled.buffer(), h.getLevel().registryAccess(), ConnectionType.NEOFORGE);
		PacotesJornadas.Abrir.CODEC.encode(b, msg);
		h.assertTrue(b.readableBytes() < 200_000, "pacote grande demais");
		h.assertValueEqual(PacotesJornadas.Abrir.CODEC.decode(b), msg, "ida e volta");
		h.succeed();
	}

	/** Todas as páginas têm conteúdo, cabem no pacote, só citam teclas que existem e só ligam a missões abertas. */
	private static void guia(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		Set<String> teclas = Set.of("jornadas", "prece", "habilidade", "pedir_ajuda", "diario_umbral", "efeitos_perturbacao", "musica_do_mod");
		var msg = new PacotesJornadas.AbrirGuia(0, Guia.paginas(p));
		for (Guia.Pagina pg : msg.paginas()) {
			h.assertTrue(pg.linhas().size() >= 4, pg.titulo() + ": página vazia");
			for (Guia.Linha l : pg.linhas()) {
				h.assertFalse(l.texto().isBlank() || l.texto().length() > 500, pg.titulo() + ": linha vazia ou longa");
				var m = java.util.regex.Pattern.compile("\\{k:(\\w+)}").matcher(l.texto());
				while (m.find())
					h.assertTrue(teclas.contains(m.group(1)), "tecla desconhecida: " + m.group(1));
				if (!l.missao().isEmpty())
					h.assertValueEqual(Missoes.estado(p, Missoes.get(l.missao())), Missoes.DISPONIVEL, l.missao() + " clicável");
			}
		}
		RegistryFriendlyByteBuf b = new RegistryFriendlyByteBuf(Unpooled.buffer(), h.getLevel().registryAccess(), ConnectionType.NEOFORGE);
		PacotesJornadas.AbrirGuia.CODEC.encode(b, msg);
		h.assertTrue(b.readableBytes() < 200_000, "guia grande demais");
		h.assertValueEqual(PacotesJornadas.AbrirGuia.CODEC.decode(b), msg, "ida e volta");
		h.succeed();
	}

	private static void escolhas(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		Jornada.definir(p, Jornada.FALAR_KARDEC);
		h.assertValueEqual(Guia.sugestoes(p, 5).get(0).id(), "ini_centro", "começa pelo Centro");
		h.assertTrue(Missoes.TODAS.values().stream().noneMatch(m -> m.capitulo().equals(Missoes.CAMINHO) && Missoes.visivel(p, m)), "sem caminho escolhido, nada do capítulo");
		Jornada.definir(p, Jornada.CONCLUIDA);
		String antes = "";
		for (ClasseEspiritual c : List.of(ClasseEspiritual.MEDIUM, ClasseEspiritual.DOUTRINADOR, ClasseEspiritual.TRABALHADOR)) {
			Moralidade.definirClasse(p, c);
			String id = Guia.sugestoes(p, 5).get(0).id();
			h.assertTrue(id.startsWith("cam_" + c.name().toLowerCase(java.util.Locale.ROOT)), c + " recebeu " + id);
			h.assertFalse(id.equals(antes), "cada caminho propõe outra coisa");
			antes = id;
			h.assertTrue(Guia.sugestoes(p, 5).stream().noneMatch(m -> m.capitulo().equals(Missoes.UMBRAL)), "o Umbral não é sugerido na Terra");
		}
		h.succeed();
	}

	private static void livro(GameTestHelper h) {
		Player p = h.makeMockPlayer(GameType.SURVIVAL);
		Jornada.definir(p, Jornada.FALAR_KARDEC);
		Guia.aoEntrar(p);
		Guia.aoEntrar(p);
		h.assertValueEqual(p.getInventory().countItem(RegistroJornadas.LIVRO_MISSOES.get()), 1, "um livro só");
		h.assertValueEqual(Central.seguida(p).id(), "ini_centro", "já começa com um objetivo");
		h.succeed();
	}
}
