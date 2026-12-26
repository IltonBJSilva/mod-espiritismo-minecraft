package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.Posto;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Cidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.MoradorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Povoamento;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.UsoAparelhos;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** GameTests das tecnologias de Nosso Lar. */
@EventBusSubscriber
public final class TestesLar {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("lar_aparelhos_na_cidade", TestesLar::cidade);
		TESTES.put("lar_globo_e_horas", TestesLar::globo);
		TESTES.put("lar_leito_e_agua", TestesLar::leito);
		TESTES.put("lar_volitacao", TestesLar::volitacao);
		TESTES.put("lar_morador_usa", TestesLar::morador);
	}

	private TestesLar() {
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
		var amb = event.registerEnvironment(id("amb_lar"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 400, 0, true))));
	}

	/** Lê o desenho da cidade em memória, em coordenadas relativas ao centro. */
	private static final class Desenho {
		private final Map<Long, Cidade.Quadra> quadras = new HashMap<>();

		BlockState em(BlockPos p) {
			int ox = p.getX() >> 4 << 4, oz = p.getZ() >> 4 << 4;
			return quadras.computeIfAbsent(BlockPos.asLong(ox, 0, oz), k -> Cidade.quadra(ox, oz)).ler(p.getX() - ox, p.getY(), p.getZ() - oz);
		}

		boolean livre(BlockPos p) {
			BlockState s = em(p);
			return s.isAir() || s.getFluidState().isEmpty() && s.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
		}
	}

	/** Um aparelho e um jogador diante dele. */
	private static void com(GameTestHelper h, Aparelho a, BiConsumer<ServerPlayer, BlockPos> corpo) {
		BlockPos pos = h.absolutePos(new BlockPos(1, 1, 1));
		h.getLevel().setBlock(pos, AparelhoBlock.estado(a, Direction.SOUTH), 3);
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		try {
			p.setGameMode(GameType.SURVIVAL);
			p.snapTo(pos.south(2).getBottomCenter());
			corpo.accept(p, pos);
		} finally {
			Volitacao.terminar(p, "");
			p.level().getServer().getPlayerList().remove(p);
		}
		h.succeed();
	}

	/** Cada aparelho está no prédio certo, com apoio e espaço para quem usa; os anéis do treino não batem em nada. */
	private static void cidade(GameTestHelper h) {
		Desenho d = new Desenho();
		List<String> erros = new ArrayList<>();
		EnumSet<Aparelho> tipos = EnumSet.noneOf(Aparelho.class);
		Posto marco = null;
		for (Posto a : AparelhosColonia.em(BlockPos.ZERO)) {
			String nome = a.tipo() + " em " + a.edificio() + " " + a.pos().toShortString();
			tipos.add(a.tipo());
			if (a.tipo() == Aparelho.VOLITACAO)
				marco = a;
			BlockState s = d.em(a.pos());
			if (!(s.getBlock() instanceof AparelhoBlock b) || b.tipo != a.tipo() || s.getValue(AparelhoBlock.FACING) != a.frente())
				erros.add(nome + ": no lugar há " + s);
			if (d.livre(a.pos().below()))
				erros.add(nome + ": sem apoio");
			if (!d.livre(a.diante()) || !d.livre(a.diante().above()) || d.livre(a.diante().below()))
				erros.add(nome + ": quem usa não cabe na frente (" + d.em(a.diante()) + ")");
			if (!d.livre(a.pos().above()))
				erros.add(nome + ": falta espaço em cima");
			BlockPos tras = a.pos().relative(a.frente().getOpposite());
			if (a.tipo() == Aparelho.LEITO && !d.livre(tras))
				erros.add(nome + ": a cabeceira bate em " + d.em(tras));
		}
		h.assertTrue(erros.isEmpty(), erros.size() + " problemas: " + erros);
		h.assertTrue(tipos.size() == Aparelho.values().length, "tipos na cidade: " + tipos);
		List<double[]> vias = new ArrayList<>();
		LayoutColonia.corredoresAerobus(1).forEach(vias::addAll);
		Vec3 de = Vec3.atCenterOf(marco.pos().above());
		for (Vec3 ate : Volitacao.percurso(marco.pos(), marco.frente())) {
			int n = (int) Math.ceil(de.distanceTo(ate));
			for (int i = 0; i <= n; i++) {
				Vec3 c = de.lerp(ate, (double) i / n);
				for (int x = -1; x <= 1; x++)
					for (int y = -1; y <= 1; y++)
						for (int z = -1; z <= 1; z++) {
							BlockPos p = BlockPos.containing(c.x + x, c.y + y, c.z + z);
							if (p.getY() > 2 && !d.livre(p) && !p.equals(marco.pos()))
								erros.add(d.em(p).getBlock() + " em " + p.toShortString());
						}
				for (double[] a : vias)
					if (c.y > 3 && Math.hypot(a[0] - c.x, a[1] - c.z) < 7)
						erros.add("aeróbus perto de " + BlockPos.containing(c).toShortString());
			}
			de = ate;
		}
		h.assertTrue(erros.isEmpty(), "marco em " + marco.pos().toShortString() + ", choques: " + erros.stream().distinct().limit(14).toList());
		h.succeed();
	}

	private static void globo(GameTestHelper h) {
		com(h, Aparelho.GLOBO, (p, pos) -> {
			long quem = 4242;
			p.getData(RegistroConvivio.VINCULOS).de(quem).aproximar(30);
			h.assertTrue(!Tecnologia.pedir(p, pos, Tecnologia.PENSAR, "amigo:" + quem, 0), "sem serviço, o pedido espera");
			h.assertTrue(Horas.servir(p, Horas.Servico.LEITO) == 2 && Horas.servir(p, Horas.Servico.LEITO) == 2 && Horas.servir(p, Horas.Servico.LEITO) == 0 && Horas.total(p) == 4, "contam duas vezes por dia: " + Horas.total(p));
			for (String s : new String[]{"amigo:999", "amigo:x", "jogador:1", ""})
				h.assertTrue(!Tecnologia.pedir(p, pos, Tecnologia.PENSAR, s, 0), "alvo errado: " + s);
			h.assertTrue(Tecnologia.pedir(p, pos, Tecnologia.PENSAR, "amigo:" + quem, 1) && Horas.total(p) == 4, "com serviço segue, e as horas não se gastam");
			h.assertTrue(!Tecnologia.pedir(p, pos, Tecnologia.PENSAR, "saudade", 1), "um por dia");
		});
	}

	private static void leito(GameTestHelper h) {
		com(h, Aparelho.LEITO, (p, pos) -> {
			h.assertTrue((Tecnologia.paciente(p.level(), pos) == 0) != (Tecnologia.paciente(p.level(), pos.east()) == 0), "vizinhos se revezam");
			for (BlockPos q : new BlockPos[]{pos, pos.east()}) {
				p.level().setBlock(q, AparelhoBlock.estado(Aparelho.LEITO, Direction.SOUTH), 3);
				Tecnologia.adiantar(p);
				if (Tecnologia.paciente(p.level(), q) != 0)
					h.assertTrue(!Tecnologia.pedir(p, q, Tecnologia.REPOUSAR, "", 0) && Tecnologia.pedir(p, q, Tecnologia.CUIDAR, "", 0) && !Tecnologia.pedir(p, q, Tecnologia.CUIDAR, "", 0), "cuidar, no seu tempo");
				else {
					Moralidade.alterarEnergia(p, -200);
					p.setHealth(4);
					h.assertTrue(Tecnologia.pedir(p, q, Tecnologia.REPOUSAR, "", 0) && Moralidade.energia(p) > 0 && p.getHealth() > 4, "repouso refaz");
					Tecnologia.adiantar(p);
					h.assertTrue(!Tecnologia.pedir(p, q, Tecnologia.REPOUSAR, "", 0), "há um intervalo");
				}
			}
			p.level().setBlock(pos, AparelhoBlock.estado(Aparelho.MAGNETIZADOR, Direction.SOUTH), 3);
			Tecnologia.adiantar(p);
			h.assertTrue(Tecnologia.pedir(p, pos, Tecnologia.PREPARAR, "", 0) && Horas.total(p) == 3, "água: " + Horas.total(p) + " horas");
			Tecnologia.adiantar(p);
			h.assertTrue(!Tecnologia.pedir(p, pos, Tecnologia.PREPARAR, "", 0), "a água também descansa");
		});
	}

	private static void volitacao(GameTestHelper h) {
		com(h, Aparelho.VOLITACAO, (p, pos) -> {
			var voo = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
			h.assertTrue(!Tecnologia.pedir(p, pos, Tecnologia.VOLITAR, "", 0) && voo.getValue() == 0, "pede horas de serviço");
			DadosNarrativa.somar(p, "lar_horas:LEITO", 3);
			h.assertTrue(Tecnologia.pedir(p, pos, Tecnologia.VOLITAR, "", 0) && voo.getValue() > 0 && Volitacao.voando(p), "voa durante o treino");
			for (Vec3 a : Volitacao.percurso(pos, Direction.SOUTH)) {
				h.assertTrue(Volitacao.voando(p), "o treino vai até o último anel");
				p.setPos(a.x, a.y - p.getBbHeight() / 2, a.z);
				Volitacao.passo(p);
			}
			h.assertTrue(!Volitacao.voando(p) && voo.getValue() == 0 && DadosNarrativa.valor(p, "lar_voo_melhor", 0) > 0, "termina e guarda a volta");
			p.snapTo(pos.south(2).getBottomCenter());
			h.assertTrue(Tecnologia.pedir(p, pos, Tecnologia.VOLITAR, "", 0), "pode repetir");
			p.setPos(pos.getX() + 200, pos.getY() + 20, pos.getZ());
			Volitacao.passo(p);
			h.assertTrue(!Volitacao.voando(p) && voo.getValue() == 0, "longe demais encerra");
		});
	}

	/** Um morador livre caminha até o aparelho, fica de frente para ele e o acende. */
	private static void morador(GameTestHelper h) {
		BlockPos onde = new BlockPos(1, 1, 1), pos = h.absolutePos(onde);
		for (int x = 0; x <= 2; x++)
			for (int z = 1; z <= 9; z++) {
				h.getLevel().setBlock(h.absolutePos(new BlockPos(x, 0, z)), Blocks.QUARTZ_BLOCK.defaultBlockState(), 3);
				for (int y = 1; y <= 3; y++) // o corredor até o aparelho tem de estar livre
					h.getLevel().setBlock(h.absolutePos(new BlockPos(x, y, z)), Blocks.AIR.defaultBlockState(), 3);
			}
		h.getLevel().setBlock(pos, AparelhoBlock.estado(Aparelho.PAINEL, Direction.SOUTH), 3);
		var area = AreaTeste.carregar(h.getLevel(), pos.getX(), pos.getZ(), pos.getX(), pos.getZ() + 9);
		ServerPlayer p = h.makeMockServerPlayerInLevel(); // sem ninguém por perto o morador some
		p.snapTo(pos.offset(9, 0, 9).getBottomCenter());
		MoradorEntity m = Povoamento.criarGenerico(h.getLevel(), "praca", pos.south(6));
		if (m == null) {
			p.level().getServer().getPlayerList().remove(p);
			h.fail("morador");
			return;
		}
		UsoAparelhos.mandar(m, new Posto(Aparelho.PAINEL, "oficinas", pos, Direction.SOUTH));
		h.runAfterDelay(260, () -> {
			boolean la = m.blockPosition().equals(pos.south()), aceso = h.getLevel().getBlockEntity(pos) instanceof AparelhoEntity e && e.emUso(), dele = UsoAparelhos.usuario(pos) == m;
			String onde2 = m.blockPosition().subtract(pos).toShortString();
			String como = m.rotina().estado();
			m.discard();
			p.level().getServer().getPlayerList().remove(p);
			AreaTeste.soltar(h.getLevel(), area);
			h.assertTrue(la && aceso && dele, "diante " + la + " (" + onde2 + "), aceso " + aceso + ", dono " + dele + ": " + como);
			h.succeed();
		});
	}
}
