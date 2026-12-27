package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests do motor de cenas: caminho da câmera, proteção, volta e isolamento entre jogadores. */
@EventBusSubscriber
public final class TestesCutscene {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("cena_curva", TestesCutscene::curva);
		TESTES.put("cena_camera_desvia_da_parede", TestesCutscene::parede);
		TESTES.put("cena_camera_em_lugar_fechado", TestesCutscene::fechado);
		TESTES.put("cena_protege_so_quem_assiste", TestesCutscene::protecao);
		TESTES.put("cena_so_na_primeira_vez", TestesCutscene::primeiraVez);
		TESTES.put("cena_rever_devolve_o_lugar", TestesCutscene::volta);
		TESTES.put("cena_acaba_se_o_jogador_sai_dali", TestesCutscene::interrompe);
		TESTES.put("cena_ator_nao_fica_no_mundo", TestesCutscene::ator);
	}

	private TestesCutscene() {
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
		var amb = event.registerEnvironment(id("amb_cenas"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 200, 0, true))));
	}

	private static ServerPlayer jogador(GameTestHelper h, BlockPos onde) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.snapTo(h.absolutePos(onde).getBottomCenter());
		p.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket()); // sem isto o jogo o protege
		return p;
	}

	private static void sair(ServerPlayer p) {
		Cutscenes.saiu(p);
		p.level().getServer().getPlayerList().remove(p);
	}

	private static void curva(GameTestHelper h) {
		Vec3[] p = {new Vec3(0, 0, 0), new Vec3(4, 2, 0), new Vec3(6, 2, 5), new Vec3(0, 8, 9)};
		for (int i = 0; i < p.length; i++)
			h.assertTrue(Trajeto.curva(p, i / 3.0).distanceTo(p[i]) < 1e-6, "a curva passa pelo ponto " + i);
		for (int i = 1; i <= 300; i++)
			h.assertTrue(Trajeto.curva(p, i / 300.0).distanceTo(Trajeto.curva(p, (i - 1) / 300.0)) < 0.12, "sem salto em " + i);
		// Olhando para o sul (0): à frente é +Z, à direita é -X.
		h.assertTrue(Trajeto.em(Vec3.ZERO, 0, 1, 2, 3).distanceTo(new Vec3(-1, 2, 3)) < 1e-6 && Trajeto.em(Vec3.ZERO, 90, 1, 0, 3).distanceTo(new Vec3(-3, 0, -1)) < 1e-6, "direita, cima e frente");
		h.succeed();
	}

	private static void livre(GameTestHelper h, Trajeto.Achado a) {
		Vec3 antes = null;
		for (int i = 0; i <= 200; i++) {
			Vec3 v = Trajeto.curva(a.camera(), i / 200.0);
			h.assertTrue(h.getLevel().getBlockState(BlockPos.containing(v)).isAir(), "câmera dentro de bloco em " + v);
			h.assertTrue(antes == null || Trajeto.ve(h.getLevel(), antes, v, true), "câmera atravessa parede em " + v);
			antes = v;
		}
	}

	private static void parede(GameTestHelper h) {
		Vec3 o = h.absolutePos(new BlockPos(4, 1, 4)).getBottomCenter();
		Vec3[] alvo = {o.add(0, 1.5, 0)}, camera = {o.add(3, 1.6, -1), o.add(3, 1.6, 1)};
		h.assertTrue(Trajeto.achar(h.getLevel(), camera, alvo, alvo[0], true).desvio() == 0, "com o caminho livre, a câmera é a pedida");
		for (int y = 1; y <= 5; y++)
			for (int z = 0; z <= 8; z++)
				h.setBlock(new BlockPos(6, y, z), Blocks.STONE);
		var a = Trajeto.achar(h.getLevel(), camera, alvo, alvo[0], true);
		h.assertTrue(a.desvio() > 0, "com a parede na frente, acha outro caminho");
		livre(h, a);
		h.succeed();
	}

	private static void fechado(GameTestHelper h) {
		for (BlockPos b : BlockPos.betweenClosed(2, 0, 2, 6, 4, 6))
			h.setBlock(b, b.getX() == 2 || b.getX() == 6 || b.getY() == 0 || b.getY() == 4 || b.getZ() == 2 || b.getZ() == 6 ? Blocks.STONE : Blocks.AIR);
		Vec3 o = h.absolutePos(new BlockPos(4, 1, 4)).getBottomCenter();
		Vec3[] alvo = {o.add(0, 1.4, 0)};
		var a = Trajeto.achar(h.getLevel(), new Vec3[]{o.add(20, 24, 8), o.add(9, 9, 9)}, alvo, alvo[0], true);
		livre(h, a);
		h.assertTrue(a.camera()[0].distanceTo(alvo[0]) < 3, "a câmera fica dentro do quarto");
		h.succeed();
	}

	private static void protecao(GameTestHelper h) {
		ServerPlayer p = jogador(h, new BlockPos(2, 1, 2)), outro = jogador(h, new BlockPos(5, 1, 5));
		var zumbi = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 1, 2));
		try {
			var fonte = h.getLevel().damageSources().generic();
			int s = Cutscenes.abrirParaTeste(p, Cutscene.UMBRAL, false);
			h.assertFalse(Cutscenes.emCena(p), "só começa quando o cliente avisa");
			Cutscenes.aviso(p, s + 1, PacotesCutscene.COMECOU);
			h.assertFalse(Cutscenes.emCena(p), "aviso de outra sessão não vale");
			Cutscenes.aviso(p, s, PacotesCutscene.COMECOU);
			h.assertTrue(Cutscenes.emCena(p) && !Cutscenes.emCena(outro), "cada jogador tem a sua cena");
			h.assertTrue(p.isInvulnerableTo(h.getLevel(), fonte), "quem assiste não se machuca");
			h.assertFalse(outro.isInvulnerableTo(h.getLevel(), fonte), "quem não assiste segue o jogo");
			zumbi.setTarget(p);
			h.assertTrue(zumbi.getTarget() != p, "ninguém persegue quem assiste");
			Cutscenes.aviso(p, s, PacotesCutscene.PULOU);
			h.assertFalse(Cutscenes.emCena(p), "pular encerra");
			h.assertTrue(p.isInvulnerableTo(h.getLevel(), fonte), "há um respiro depois da cena");
		} catch (Throwable t) {
			zumbi.discard();
			sair(p);
			sair(outro);
			throw t;
		}
		h.runAfterDelay(50, () -> {
			try {
				h.assertFalse(p.isInvulnerableTo(h.getLevel(), h.getLevel().damageSources().generic()), "a proteção acaba");
			} finally {
				zumbi.discard();
				sair(p);
				sair(outro);
			}
			h.succeed();
		});
	}

	private static void primeiraVez(GameTestHelper h) {
		ServerPlayer p = jogador(h, new BlockPos(2, 1, 2));
		try {
			h.assertFalse(Cutscenes.tocar(p, "nao_existe"), "cena desconhecida");
			h.assertTrue(Cutscenes.tocar(p, "umbral") && !Cutscenes.tocar(p, "umbral"), "um pedido só na fila");
			h.assertFalse(Cutscenes.rever(p, "umbral"), "não se revê o que não se viu");
			int s = Cutscenes.abrirParaTeste(p, Cutscene.UMBRAL, false);
			Cutscenes.aviso(p, s, PacotesCutscene.COMECOU);
			Cutscenes.aviso(p, s, PacotesCutscene.FIM);
			h.assertTrue(Cutscenes.jaViu(p, Cutscene.UMBRAL) && !Cutscenes.tocar(p, "umbral"), "vista uma vez, não se repete");
			s = Cutscenes.abrirParaTeste(p, Cutscene.CHEGADA, false);
			Cutscenes.aviso(p, s, PacotesCutscene.DESLIGADA);
			h.assertTrue(Cutscenes.jaViu(p, Cutscene.CHEGADA) && !Cutscenes.emCena(p), "com as cenas desligadas, vai direto para o álbum");
			h.assertFalse(Ancoras.impede(p, Cutscene.UMBRAL).isEmpty(), "só se revê no plano da cena");
			Cutscenes.esquecer(p);
			h.assertFalse(Cutscenes.jaViu(p, Cutscene.UMBRAL), "esquecer");
			for (Cutscene c : Cutscene.values())
				h.assertTrue(Cutscene.de(c.id()) == c && c.quando.length() < 60, c.id());
		} finally {
			sair(p);
		}
		h.succeed();
	}

	private static void volta(GameTestHelper h) {
		ServerPlayer p = jogador(h, new BlockPos(2, 1, 2));
		try {
			Vec3 antes = p.position();
			p.setYRot(37);
			int s = Cutscenes.abrirParaTeste(p, Cutscene.UMBRAL, true);
			p.snapTo(antes.add(4, 0, 4));
			Cutscenes.aviso(p, s, PacotesCutscene.COMECOU);
			Cutscenes.aviso(p, s, PacotesCutscene.FIM);
			h.assertTrue(p.position().distanceTo(antes) < 0.01 && Math.abs(p.getYRot() - 37) < 0.1, "volta ao lugar e ao olhar de antes");
			s = Cutscenes.abrirParaTeste(p, Cutscene.UMBRAL, true);
			p.snapTo(antes.add(4, 0, 4));
			Cutscenes.aviso(p, s, PacotesCutscene.COMECOU);
			Cutscenes.saiu(p);
			h.assertTrue(p.position().distanceTo(antes) < 0.01 && !Cutscenes.emCena(p), "quem sai no meio fica salvo no lugar de antes");
		} finally {
			sair(p);
		}
		h.succeed();
	}

	private static void interrompe(GameTestHelper h) {
		ServerPlayer p = jogador(h, new BlockPos(2, 1, 2)), q = jogador(h, new BlockPos(6, 1, 6));
		Cutscenes.aviso(p, Cutscenes.abrirParaTeste(p, Cutscene.UMBRAL, false), PacotesCutscene.COMECOU);
		Cutscenes.aviso(q, Cutscenes.abrirParaTeste(q, Cutscene.UMBRAL, false), PacotesCutscene.COMECOU);
		p.snapTo(p.position().add(0, 0, 9));
		q.kill(h.getLevel());
		h.runAfterDelay(8, () -> {
			try {
				h.assertFalse(Cutscenes.emCena(p), "levado para longe, a cena acaba");
				h.assertFalse(Cutscenes.emCena(q), "a morte acaba com a cena");
			} finally {
				sair(p);
				sair(q);
			}
			h.succeed();
		});
	}

	private static void ator(GameTestHelper h) {
		AtorEntity a = h.spawn(RegistroCutscene.ATOR.get(), new BlockPos(3, 1, 3));
		h.assertFalse(a.shouldBeSaved(), "não se grava");
		h.succeedWhen(() -> h.assertTrue(a.isRemoved(), "no servidor, some sozinho")); // o chunk pode demorar a ficar ativo
	}
}
