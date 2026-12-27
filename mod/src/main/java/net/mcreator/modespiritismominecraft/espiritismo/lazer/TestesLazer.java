package net.mcreator.modespiritismominecraft.espiritismo.lazer;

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
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

/** Testes do lazer: calendário, gol, festa que não deixa rastro, adoção e reencontro. */
@EventBusSubscriber
public final class TestesLazer {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("laz_calendario", TestesLazer::calendario);
		TESTES.put("laz_gol", TestesLazer::gol);
		TESTES.put("laz_festa_sem_rastro", TestesLazer::festa);
		TESTES.put("laz_adocao", TestesLazer::adocao);
		TESTES.put("laz_reencontro", TestesLazer::reencontro);
	}

	private TestesLazer() {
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
		var amb = event.registerEnvironment(id("amb_lazer"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 200, 0, true))));
	}

	private static ServerPlayer jogador(GameTestHelper h, BlockPos onde) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.snapTo(h.absolutePos(onde).getBottomCenter());
		p.getInventory().clearContent();
		return p;
	}

	private static void sair(ServerPlayer p) {
		p.level().getServer().getPlayerList().remove(p);
	}

	/** Cada festa cai num dia só, tem peça, comida e texto; e o ano dá a volta. */
	private static void calendario(GameTestHelper h) {
		for (Calendario.Festa f : Calendario.Festa.values()) {
			h.assertTrue(RegistroLazer.COMIDAS.containsKey(f.comida) && RegistroLazer.som("festa." + f.musica) != null && f.texto.length() < 160, f.nome);
			if (f.dia >= 0)
				h.assertTrue(Calendario.festa(f.dia) == f && Calendario.festa(f.dia + Calendario.ANO * 3) == f && Calendario.faltam(f, f.dia) == 0 && Calendario.faltam(f, f.dia + 1) == Calendario.ANO - 1, f.nome + " no dia certo");
		}
		h.assertTrue(Calendario.data(0).equals("segunda-feira, 1 de abril"), Calendario.data(0));
		for (String c : RodaDeViolao.CANCOES)
			h.assertTrue(RodaDeViolao.Cancao.ler(c).letra().size() >= 8, "letra de " + c);
		h.succeed();
	}

	/** Terreno plano de 48 x 48, longe dos outros testes e já carregado. */
	private static Lugar terreno(GameTestHelper h) {
		BlockPos o = h.absolutePos(BlockPos.ZERO).offset(3000, 0, 3000);
		for (int x = 0; x <= 48; x += 16)
			for (int z = 0; z <= 48; z += 16)
				h.getLevel().getChunk(o.offset(x, 0, z));
		return Lugar.solto(h.getLevel(), h.getLevel().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, o), 48);
	}

	private static void gol(GameTestHelper h) {
		Futebol f = new Futebol(terreno(h));
		try {
			h.assertTrue(f.montar(), "a quadra coube");
			f.bola.repor(f.em.p(Futebol.MX, 0.3, Futebol.Z1 + 0.3));
			f.passar();
			h.assertTrue(f.gols[0] == 1 && f.gols[1] == 0, "gol do azul: " + f.gols[0] + " x " + f.gols[1]);
			for (int i = 0; i < 70; i++)
				f.passar();
			Vec3 b = f.em.planta(f.bola.position());
			h.assertTrue(Math.abs(b.z - Futebol.MZ) < 1, "a bola voltou ao meio: " + b);
		} finally {
			f.encerrar();
		}
		h.assertTrue(f.vivos.isEmpty(), "sobrou gente em campo");
		h.succeed();
	}

	/** Todas as festas cabem e, quando acabam, não deixam bloco nem entidade. */
	private static void festa(GameTestHelper h) {
		Lugar e = terreno(h);
		for (Calendario.Festa f : Calendario.Festa.values()) {
			FestaNoParque m = new FestaNoParque(e, f);
			try {
				h.assertTrue(m.montar() && m.vivos.size() > 12, f.nome + " foi montada");
				for (Entity x : m.vivos)
					h.assertTrue(!x.shouldBeSaved() && h.getLevel().getBlockState(x.blockPosition()).isAir(), f.nome + " pôs algo no mundo");
			} finally {
				var v = java.util.List.copyOf(m.vivos);
				m.encerrar();
				h.assertTrue(v.stream().allMatch(Entity::isRemoved), f.nome + " deixou rastro");
			}
		}
		h.succeed();
	}

	private static void adocao(GameTestHelper h) {
		ServerPlayer p = jogador(h, new BlockPos(1, 1, 1));
		BichoEntity b = BichoEntity.perdido(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 1)).getBottomCenter(), 3, null);
		try {
			h.assertTrue(!b.shouldBeSaved() && b.gato(), "perdido não fica no mundo");
			p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RegistroLazer.RACAO.get(), 5));
			b.cuidar(p, true);
			b.cuidar(p, true);
			h.assertTrue(b.isTame() && b.isOwnedBy(p) && b.shouldBeSaved() && p.getMainHandItem().getCount() == 3, "adotado com duas porções");
			b.pedido(p, "nome", "  Paçoca do Bairro Inteiro e Mais ");
			h.assertValueEqual(b.nome(), "Paçoca do Bairro Int", "nome");
			b.pedido(p, "ficar", "");
			var o = TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess());
			b.saveWithoutId(o);
			BichoEntity c = new BichoEntity(RegistroLazer.BICHO.get(), h.getLevel());
			c.load(TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, h.getLevel().registryAccess(), o.buildResult()));
			h.assertTrue(c.gato() && c.isOrderedToSit() && c.isOwnedBy(p) && c.nome().equals(b.nome()) && c.barriga() == b.barriga(), "volta igual do disco");
		} finally {
			b.discard();
			sair(p);
		}
		h.succeed();
	}

	private static void reencontro(GameTestHelper h) {
		ServerPlayer p = jogador(h, new BlockPos(1, 1, 1));
		BichoEntity b = BichoEntity.perdido(h.getLevel(), h.absolutePos(new BlockPos(2, 1, 1)).getBottomCenter(), 0, h.absolutePos(new BlockPos(3, 1, 4)).getBottomCenter());
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RegistroLazer.RACAO.get(), 5));
		b.cuidar(p, true);
		b.cuidar(p, true);
		h.succeedWhen(() -> { // a área pode demorar a ficar ativa quando a bateria roda inteira
			h.assertTrue(!b.isTame(), "tem família, não é adotado");
			h.assertTrue(p.getInventory().contains(s -> s.is(RegistroLazer.COMIDAS.get("bolo_de_fuba").get())), "a família agradeceu");
			h.getLevel().getEntitiesOfClass(FiguraLazer.class, b.getBoundingBox().inflate(12)).forEach(Entity::discard);
			b.discard();
			sair(p);
		});
	}
}
