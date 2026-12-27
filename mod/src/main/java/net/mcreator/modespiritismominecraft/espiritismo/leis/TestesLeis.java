package net.mcreator.modespiritismominecraft.espiritismo.leis;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/** Testes das dez leis: conteúdo completo, escolha com depois, reparo e salvamento. */
@EventBusSubscriber
public final class TestesLeis {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("leis_conteudo", TestesLeis::conteudo);
		TESTES.put("leis_escolha_e_depois", TestesLeis::escolha);
		TESTES.put("leis_salvas", TestesLeis::salvas);
		TESTES.put("leis_sorteio", TestesLeis::sorteio);
		TESTES.put("leis_cena", TestesLeis::cena);
	}

	private TestesLeis() {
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
		var amb = event.registerEnvironment(id("amb_leis"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 400, 0, true))));
	}

	static ServerPlayer jogador(GameTestHelper h) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.snapTo(h.absolutePos(new BlockPos(1, 1, 1)).getBottomCenter());
		return p;
	}

	static void sair(ServerPlayer p) {
		Cenario.retirar(p);
		p.level().getServer().getPlayerList().remove(p);
	}

	/** Texto pronto para o jogador: sem marca esquecida e sem passar do que a tela aceita. */
	static void texto(GameTestHelper h, String s) {
		h.assertTrue(s != null && !s.isBlank() && s.indexOf('{') < 0 && s.indexOf('}') < 0 && s.length() < 700 && !s.contains("  "), "texto: " + s);
	}

	/** As dez leis têm situação; as opções são variadas; quem machuca pode reparar; a questão citada é do capítulo certo. */
	private static void conteudo(GameTestHelper h) {
		Set<Lei> leis = new HashSet<>();
		Set<String> ids = new HashSet<>();
		Pattern questao = Pattern.compile("\\b(\\d{3})a?\\b");
		for (Situacao s : Situacoes.TODAS) {
			leis.add(s.lei);
			h.assertTrue(ids.add(s.id), "id repetido " + s.id);
			h.assertTrue(s.caminhos.size() >= 4 && s.caminhos.stream().filter(c -> c.moral > 0).count() >= 2, s.id + ": mais de uma boa saída");
			h.assertTrue(s.caminhos.stream().map(c -> c.id).distinct().count() == s.caminhos.size(), s.id);
			var m = questao.matcher(s.reflexao);
			int n = 0;
			while (m.find()) {
				int q = Integer.parseInt(m.group(1));
				n++;
				// A 582 (criar filhos é missão) fica fora do capítulo de propósito.
				h.assertTrue(q >= s.lei.de && q <= s.lei.ate || q == 582 && s.lei == Lei.REPRODUCAO, s.id + ": questão " + q);
			}
			h.assertTrue(n > 0, s.id + " sem questão");
			for (Situacao.Caminho c : s.caminhos) {
				h.assertTrue(!c.machuca() || c.temReparo(), s.id + "/" + c.id + " sem reparo");
				for (long k = 0; k < 40; k++) {
					var v = new CadernoLeis.Vivida(s.id, c.id, k * 104_729L, 1, 2, 0, 0);
					for (String t : c.textos())
						texto(h, Leis.texto(v, t));
					for (String t : new String[]{s.chamado, s.abertura, s.pergunta, s.detalhe, s.reflexao})
						texto(h, Leis.texto(v, t));
				}
			}
		}
		h.assertTrue(leis.size() == 10, "leis cobertas: " + leis);
		h.succeed();
	}

	private static Dialogo.Quadro responder(Dialogo.Quadro q, String parte) {
		return q.opcoes().stream().filter(o -> o.texto().contains(parte)).findFirst().orElseThrow(() -> new IllegalStateException("sem opção " + parte + ": " + q.opcoes())).fazer().get();
	}

	/** O peso só aparece no reencontro; quem machucou é procurado de novo e pode reparar; sem dinheiro não se compra. */
	private static void escolha(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			Moralidade.set(p, 50);
			Situacao s = Situacoes.de("varredor");
			var fim = responder(Leis.abertura(p, null, s, 77, false, ""), "Serviço é serviço");
			h.assertTrue(fim.opcoes().isEmpty() && Moralidade.get(p) == 50, "a escolha não mostra nota na hora");
			CadernoLeis c = CadernoLeis.de(p);
			int hoje = Cidades.dia(p.level());
			h.assertTrue(c.vividas.size() == 1 && c.vencida(hoje) < 0 && c.vencida(hoje + 1) == 0, "o depois tem dia marcado");
			responder(Leis.desfecho(p, null, c.vividas.getFirst()), "não sei o que dizer");
			h.assertTrue(Moralidade.get(p) == 49 && c.vividas.getFirst().estado() == CadernoLeis.ESPERA, "a pessoa ainda procura: " + c.vividas);
			responder(Leis.desfecho(p, null, c.vividas.getFirst()), "Falei com dureza");
			h.assertTrue(Moralidade.get(p) == 51 && c.vividas.getFirst().estado() == CadernoLeis.REPARADO, "reparar melhora: " + Moralidade.get(p) + " " + c.vividas);
			h.assertTrue(c.vencida(hoje + 50) < 0, "depois de reparado, está em paz");
			// Pão: paga, leva e não fica devendo
			Situacao pao = Situacoes.de("pao");
			Carteira.pagar(p, Carteira.saldo(p));
			var q = responder(Leis.abertura(p, null, pao, 5, false, ""), "Só um");
			h.assertTrue(c.vividas.size() == 1 && q.motivo().contains("Faltam"), "sem dinheiro volta às opções");
			Carteira.guardar(p, 3);
			responder(q, "Só um");
			h.assertTrue(c.vividas.size() == 2 && Carteira.saldo(p) == 2 && p.getInventory().countItem(Items.BREAD) == 1, "pagou e levou");
			for (var l : Leis.montar(p)) {
				l.textos().forEach(t -> texto(h, t));
				h.assertTrue(l.reflexao().isEmpty() == (l.estado() == CadernoLeis.ESPERA), "reflexão só depois");
			}
			h.succeed();
		} finally {
			sair(p);
		}
	}

	/** Vai e volta do salvamento; mundo antigo sem os dados abre vazio; situação que saiu do mod não derruba nada. */
	private static void salvas(GameTestHelper h) {
		ServerPlayer p = jogador(h), q = null;
		try {
			var ops = p.registryAccess().createSerializationContext(NbtOps.INSTANCE);
			h.assertTrue(CadernoLeis.CODEC.parse(ops, new CompoundTag()).getOrThrow().vividas.isEmpty(), "vazio");
			h.assertTrue(CadernoLeis.de(p).vividas.isEmpty(), "jogador antigo começa sem nada");
			CadernoLeis c = CadernoLeis.de(p);
			c.anotar(new CadernoLeis.Vivida("cafe", "roda", 9, 3, 5, 0, 0));
			c.anotar(new CadernoLeis.Vivida("situacao_antiga", "x", 9, 3, 3, 0, 0));
			CadernoLeis.guardar(p);
			h.assertTrue(c.vencida(4) < 0 && c.vencida(5) == 0 && Leis.montar(p).size() == 1, "situação desconhecida é ignorada");
			var saida = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, p.registryAccess());
			p.saveWithoutId(saida);
			CompoundTag tag = saida.buildResult();
			q = jogador(h);
			q.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, p.registryAccess(), tag));
			h.assertTrue(CadernoLeis.de(q).vividas.equals(c.vividas), "sair e entrar: " + CadernoLeis.de(q).vividas);
			ServerPlayer depois = new ServerPlayer(p.level().getServer(), p.level(), p.getGameProfile(), p.clientInformation());
			depois.restoreFrom(p, false);
			net.neoforged.neoforge.event.EventHooks.onPlayerClone(depois, p, true);
			h.assertTrue(CadernoLeis.de(depois).vividas.equals(c.vividas), "a morte não apaga: " + CadernoLeis.de(depois).vividas);
			h.succeed();
		} finally {
			sair(p);
			if (q != null)
				sair(q);
		}
	}

	/** Passa pelas dez leis antes de repetir, e não repete a mesma cena em poucos dias. */
	private static void sorteio(GameTestHelper h) {
		RandomSource r = RandomSource.create(3);
		CadernoLeis c = new CadernoLeis();
		Set<Lei> ja = new HashSet<>();
		for (int d = 0; d < 10; d++) {
			Situacao s = Leis.sortear(c, d, true, r);
			h.assertTrue(s != null && ja.add(s.lei), "repetiu cedo: " + ja);
			c.anotar(new CadernoLeis.Vivida(s.id, s.caminhos.getFirst().id, d, d, d + 1, CadernoLeis.VISTO, 1));
		}
		h.assertTrue(Leis.sortear(c, 10, true, r) == null && Leis.sortear(c, 40, true, r) != null, "descansa e depois volta");
		Situacao campo = Leis.sortear(new CadernoLeis(), 0, false, r);
		h.assertTrue(campo != null && campo.campo, "longe de gente, só cenas de campo");
		h.succeed();
	}

	/** Todas as cenas se armam com a pessoa e as peças, e não deixam nada para trás. */
	private static void cena(GameTestHelper h) {
		BlockPos o = h.absolutePos(BlockPos.ZERO);
		var area = AreaTeste.carregar(h.getLevel(), o.getX() - 16, o.getZ() - 16, o.getX() + 16, o.getZ() + 16);
		ServerPlayer p = jogador(h);
		p.snapTo(o.offset(9, 0, 9).getBottomCenter()); // fora da caixa de barreiras do teste
		h.runAfterDelay(40, () -> { // os chunks em volta precisam estar ativos
			try {
				for (Situacao s : Situacoes.TODAS) {
					boolean ok = false;
					for (int t = 0; t < 60 && !ok; t++) // o lugar é sorteado, e os testes vizinhos ocupam espaço
						ok = Leis.comecar(p, s, true);
					h.assertTrue(ok, "não armou " + s.id);
					Cenario c = Cenario.de(p);
					h.assertTrue(c.principal().isAlive() && c.modelos().size() == s.pecas.size() && (c.outro() != null) == (s.outros.length > 0), s.id + ": " + c.modelos());
					var antigo = c.principal();
					Cenario.retirar(p);
					h.assertTrue(antigo.isRemoved() && Cenario.de(p) == null, "não deixa rastro");
				}
				h.succeed();
			} finally {
				sair(p);
				AreaTeste.soltar(h.getLevel(), area);
			}
		});
	}
}
