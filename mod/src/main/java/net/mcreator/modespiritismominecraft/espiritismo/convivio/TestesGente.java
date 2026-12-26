package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** GameTests de famílias, assuntos da conversa, caderno e vida a dois. */
@EventBusSubscriber
public final class TestesGente {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("gente_familias", TestesGente::familias);
		TESTES.put("gente_assuntos", TestesGente::assuntos);
		TESTES.put("gente_caderno_salvo", TestesGente::caderno);
		TESTES.put("gente_vida_a_dois", TestesGente::vida);
	}

	private TestesGente() {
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
		var amb = event.registerEnvironment(id("amb_gente"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 400, 0, true))));
	}

	private static ServerPlayer jogador(GameTestHelper h) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.snapTo(h.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1)).getBottomCenter());
		return p;
	}

	private static void sair(ServerPlayer p) {
		p.level().getServer().getPlayerList().remove(p);
	}

	/** Cada pessoa mora numa casa só; criança tem quem cuide; o parentesco vale nos dois sentidos. */
	private static void familias(GameTestHelper h) {
		ServerLevel l = h.getLevel();
		int filhos = 0, casais = 0;
		for (int rx = 30; rx < 36; rx++) {
			Set<Long> ja = new HashSet<>();
			for (Familia f : Familias.da(l, rx, 7)) {
				casais += f.casal() ? 1 : 0;
				for (Pessoa p : f.todos()) {
					h.assertTrue(ja.add(p.id()), "pessoa em duas casas: " + p.nomeCompleto());
					h.assertTrue(Pessoa.de(p.id()).nomeCompleto().equals(p.nomeCompleto()), "o id basta para reconhecer");
					for (Pessoa o : f.todos())
						h.assertTrue(p.id() == o.id() || !f.parentesco(p, o).isEmpty(), "sem parentesco");
				}
				for (Pessoa c : f.filhos()) {
					filhos++;
					h.assertTrue(c.crianca() && c.idade() < 14 && !f.a().crianca() && f.a().idade() >= 18, "criança com adulto: " + c.idade());
				}
			}
			for (int n = 0; n < Cidades.MORADORES; n++)
				h.assertTrue(ja.contains(Cidades.id(l, rx, 7, n)), "morador sem casa");
		}
		h.assertTrue(casais > 60 && filhos > 60, casais + " casais, " + filhos + " filhos");
		h.succeed();
	}

	/** Passeia ao acaso por todas as opções, com muita gente e em vários dias: textos inteiros, sempre com saída. */
	private static void assuntos(GameTestHelper h) {
		ServerPlayer sp = jogador(h);
		try {
			RandomSource r = RandomSource.create(11);
			Vec3 onde = sp.position();
			Dialogo.Efeitos nada = new Dialogo.Efeitos() {
				@Override
				public void noticia(String texto) {
					h.assertTrue(texto.indexOf('{') < 0, texto);
				}

				@Override
				public void bomAto(String motivo) {
				}

				@Override
				public void aspereza() {
				}
			};
			for (int i = 0; i < 1500; i++) {
				Pessoa p = Pessoa.de(r.nextInt(200) * 7919L), o = Pessoa.de(r.nextInt(200) * 104729L);
				Vinculo v = new Vinculo();
				v.confianca = r.nextInt(140) - 40;
				v.encontros = r.nextInt(3);
				Caderno.de(sp).anotar(p, p.nomeCompleto(), onde, 1);
				Dialogo d = new Dialogo(p, v, new Dialogo.Momento(Cidades.dia(sp.level()) + r.nextInt(3), "bom dia", false, false, true, 60, o, null), nada, r).comExtras(new Assuntos(sp, onde, p, v));
				Dialogo.Quadro q = p.crianca() ? Criancas.abrir(sp, p, onde, v) : i % 5 == 0 ? Tres.abrir(sp, sp, p, o, r.nextBoolean()) : d.abrir();
				for (int k = 0; k < 14 && !q.opcoes().isEmpty(); k++) {
					texto(h, q.fala());
					texto(h, q.motivo() + ".");
					h.assertTrue(q.opcoes().size() <= 9, q.opcoes().size() + " opções");
					q.opcoes().forEach(x -> texto(h, x.texto()));
					q = q.opcoes().get(r.nextInt(q.opcoes().size())).fazer().get();
				}
			}
			for (var linha : Diarios.montar(sp).gente()) {
				linha.sabe().forEach(s -> texto(h, s));
				linha.familia().forEach(s -> texto(h, s));
			}
			h.succeed();
		} finally {
			Vida.retirar(sp.level(), f -> true);
			sair(sp);
		}
	}

	private static void texto(GameTestHelper h, String s) {
		h.assertTrue(!s.isBlank() && s.indexOf('{') < 0 && s.indexOf('}') < 0 && s.indexOf('|') < 0 && s.length() < 700, "texto mal montado: " + s);
	}

	/** Tudo que o jogador guarda volta igual depois de salvar, e um caderno vazio também. */
	private static void caderno(GameTestHelper h) {
		Caderno c = new Caderno();
		Pessoa p = Pessoa.de(12345L), k = Pessoa.de(Pessoa.parente(5, 1, Pessoa.CRIANCA, true, "Souza"));
		c.anotar(p, "Apelido", new Vec3(10, 64, -20), 3).sabe = Caderno.FAMILIA | Caderno.META;
		c.anotar(k, k.nomeCompleto(), Vec3.ZERO, 4);
		c.pendurar(new Caderno.Pendencia(Caderno.Tipo.SEGREDO, p.id(), 9, 3, 102));
		c.filhos.add(new Caderno.Filho(k.id(), "Lia", "Souza", 6, 3, 3, 50));
		c.naos.add(77L);
		c.par = p.id();
		c.etapa = Caderno.CASADO;
		c.desde = 2;
		c.chega = 9;
		var nbt = Caderno.CODEC.encodeStart(NbtOps.INSTANCE, c).getOrThrow();
		Caderno d = Caderno.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow();
		h.assertTrue(Caderno.CODEC.encodeStart(NbtOps.INSTANCE, d).getOrThrow().equals(nbt), "salvou e leu igual");
		h.assertTrue(d.fichas.get(p.id()).comoSeChama().equals("Apelido") && d.fichas.get(k.id()).pessoa().equals(k) && d.casado() && d.chega == 9 && d.pendencias.equals(c.pendencias) && d.filhos.equals(c.filhos), "conteúdo");
		h.assertTrue(Caderno.CODEC.parse(NbtOps.INSTANCE, new net.minecraft.nbt.CompoundTag()).getOrThrow().fichas.isEmpty(), "vazio");
		h.assertTrue(Vinculo.Todos.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, com.google.gson.JsonParser.parseString("[[5,40,2,1,0,0,0,0,0]]")).getOrThrow().confiancaCom(5) == 40, "vínculo antigo continua valendo");
		h.succeed();
	}

	/** Só adultos; o não é respeitado; casar tira a pessoa da lista de solteiros; o filho chega no dia certo. */
	private static void vida(GameTestHelper h) {
		ServerPlayer sp = jogador(h);
		ServerLevel l = sp.level();
		try {
			Caderno c = Caderno.de(sp);
			Vinculo v = new Vinculo();
			v.confianca = 90;
			Pessoa crianca = Pessoa.de(Pessoa.parente(5, 1, Pessoa.CRIANCA, true, "Souza")), par = null;
			h.assertTrue(!Romance.podeGostar(new Assuntos(sp, sp.position(), crianca, v)), "criança nunca");
			for (long i = 1; par == null; i++) {
				Pessoa x = Pessoa.de(i * 7919L);
				h.assertTrue(!Romance.podeGostar(new Assuntos(sp, sp.position(), x, v)) || x.idade() >= 21, "só adultos");
				if (Romance.podeGostar(new Assuntos(sp, sp.position(), x, v)))
					par = x;
			}
			c.naos.add(par.id());
			h.assertTrue(!Romance.podeGostar(new Assuntos(sp, sp.position(), par, v)), "não se insiste depois de um não");
			c.naos.clear();
			Romance.casar(sp, par);
			h.assertTrue(c.casado() && c.companhia().id() == par.id() && !Vida.livre(l, par), "casou");
			int hoje = Cidades.dia(l);
			c.chega = hoje + 1;
			h.assertTrue(Romance.chegou(sp, hoje) == null && Romance.chegou(sp, hoje + 1) != null && Romance.chegou(sp, hoje + 1) == null, "chega uma vez, no dia certo");
			h.assertTrue(c.filhos.size() == 1 && c.filhos.getFirst().pessoa(hoje + 1).crianca(), "filho");
			h.succeed();
		} finally {
			Vida.retirar(l, f -> f.b() == sp.getUUID().getLeastSignificantBits());
			sair(sp);
		}
	}
}
