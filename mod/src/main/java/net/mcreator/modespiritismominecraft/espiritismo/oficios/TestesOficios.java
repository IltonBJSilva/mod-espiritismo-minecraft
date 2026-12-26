package net.mcreator.modespiritismominecraft.espiritismo.oficios;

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
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests de profissões, salário, dados salvos e projetos do bairro. */
@EventBusSubscriber
public final class TestesOficios {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("ofi_salva_e_le", TestesOficios::salva);
		TESTES.put("ofi_turno_paga_certo", TestesOficios::turno);
		TESTES.put("ofi_voluntario_nao_paga", TestesOficios::voluntario);
		TESTES.put("ofi_canteiro_precisa_de_agua", TestesOficios::canteiro);
	}

	private TestesOficios() {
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
		var amb = event.registerEnvironment(id("amb_oficios"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 200, 0, true))));
	}

	private static void sim(GameTestHelper h, boolean v, String m) {
		h.assertTrue(v, Component.literal(m));
	}

	private static ServerPlayer jogador(GameTestHelper h) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.snapTo(h.absolutePos(new BlockPos(1, 2, 1)).getBottomCenter());
		p.getInventory().clearContent();
		return p;
	}

	private static Servico tarefa(Tarefa t, int paga, List<Long> pontos) {
		return new Servico(t.name(), 0, List.of(5L), pontos, 0, 0, 0, "Casa", "", paga, 0, 7);
	}

	private static void salva(GameTestHelper h) {
		Carreira c = new Carreira();
		c.profissao = "DOCENTE";
		c.pratica.put("DOCENTE", 11);
		c.reputacao.put("0,0", 33);
		c.turno = 1;
		c.servico = tarefa(Tarefa.AULA, 9, List.of(1L, 2L)).fazer(1);
		Carreira d = Carreira.CODEC.parse(NbtOps.INSTANCE, Carreira.CODEC.encodeStart(NbtOps.INSTANCE, c).getOrThrow()).getOrThrow();
		sim(h, d.profissao() == Profissao.DOCENTE && d.nivel(Profissao.DOCENTE) == 2 && d.reputacao.get("0,0") == 33 && d.turno == 1 && d.servico.equals(c.servico), "carreira voltou diferente");
		Bairro.Todos t = new Bairro.Todos();
		Bairro b = new Bairro();
		b.fase = Bairro.OBRA;
		b.progresso = 42;
		b.postos.put("AGENCIA", 99L);
		t.de.put("0,0", b);
		Bairro e = Bairro.Todos.CODEC.parse(NbtOps.INSTANCE, Bairro.Todos.CODEC.encodeStart(NbtOps.INSTANCE, t).getOrThrow()).getOrThrow().de.get("0,0");
		sim(h, e.fase == Bairro.OBRA && e.progresso == 42 && e.postos.get("AGENCIA") == 99L, "bairro voltou diferente");
		sim(h, new Carreira().servico.vazio() && Tarefa.de("NAO_EXISTE") == null && Profissao.de("X") == null, "nome desconhecido não pode quebrar o mundo");
		h.succeed();
	}

	private static void turno(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			Agencia.definir(p, Profissao.DOCENTE);
			sim(h, Servicos.contar(p, RegistroOficios.DIARIO.get()) == 1, "faltou a ferramenta");
			Carreira c = Carreira.de(p);
			c.turno = 0;
			int soma = 0;
			for (int i = 0; i < Carreira.TURNO; i++) {
				c.servico = tarefa(Tarefa.REFORCO, 20, List.of(p.blockPosition().asLong()));
				Servicos.feito(p, 0);
				soma += 20;
				sim(h, c.servico.vazio(), "a tarefa devia ter acabado");
			}
			sim(h, Carteira.saldo(p) == soma + Profissao.DOCENTE.base, "pagou " + Carteira.saldo(p));
			sim(h, c.turno == -1 && c.pratica(Profissao.DOCENTE) == 3, "o turno devia encerrar com 3 de prática");
			Servicos.feito(p, 0);
			sim(h, Carteira.saldo(p) == soma + Profissao.DOCENTE.base, "não pode pagar duas vezes");
			c.servico = tarefa(Tarefa.REFORCO, 20, List.of(1L)).errar().errar();
			sim(h, Servicos.pagamento(c.servico, 0) == 14, "dois erros descontam 30%");
			h.succeed();
		} finally {
			h.getLevel().getServer().getPlayerList().remove(p);
		}
	}

	private static void voluntario(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			Carreira c = Carreira.de(p);
			c.servico = tarefa(Tarefa.SOPA, 0, List.of(p.blockPosition().asLong()));
			Servicos.feito(p, 0);
			sim(h, Carteira.saldo(p) == 0 && c.voluntario == 1 && c.servico.vazio(), "voluntariado conta, mas não paga");
			c.servico = tarefa(Tarefa.MARMITAS, 10, List.of(1L));
			p.getInventory().add(new ItemStack(RegistroOficios.MARMITA.get()));
			Servicos.desistir(p);
			sim(h, Servicos.contar(p, RegistroOficios.MARMITA.get()) == 0 && Carteira.saldo(p) == 0, "largar devolve a marmita e não paga");
			h.succeed();
		} finally {
			h.getLevel().getServer().getPlayerList().remove(p);
		}
	}

	private static void canteiro(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			BlockPos b = new BlockPos(2, 2, 2);
			h.setBlock(b.below(), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
			h.setBlock(b, RegistroOficios.CANTEIRO_SECO.get());
			BlockPos a = h.absolutePos(b);
			Servicos.cuidar(p, a);
			sim(h, h.getLevel().getBlockState(a).is(RegistroOficios.CANTEIRO_SECO), "sem água nada muda");
			p.getInventory().add(new ItemStack(Items.WATER_BUCKET));
			Servicos.cuidar(p, a);
			sim(h, h.getLevel().getBlockState(a).is(net.minecraft.tags.BlockTags.FLOWERS), "o canteiro devia florir");
			h.succeed();
		} finally {
			h.getLevel().getServer().getPlayerList().remove(p);
		}
	}
}
