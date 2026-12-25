package net.mcreator.modespiritismominecraft.espiritismo.itens.teste;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.itens.AssentoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.itens.AssentoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.itens.Fluidificacao;
import net.mcreator.modespiritismominecraft.espiritismo.itens.ItensApi;
import net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroMoveis;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.BlocosNarrativa.CaixaDoacoesBlock;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.RegistroNarrativa;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** GameTests dos móveis e itens novos (registrados só com GameTest habilitado). */
@EventBusSubscriber
public final class TestesMoveis {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("moveis_registro_receita_dica", TestesMoveis::registro);
		TESTES.put("moveis_colocar_e_loot", TestesMoveis::colocar);
		TESTES.put("moveis_dica_ao_clicar", TestesMoveis::dica);
		TESTES.put("moveis_sentar_e_levantar", TestesMoveis::sentar);
		TESTES.put("moveis_filtro_barro", TestesMoveis::filtro);
		TESTES.put("moveis_doacoes_novas", TestesMoveis::doacoes);
		TESTES.put("moveis_flor_gratidao", TestesMoveis::flor);
	}

	private TestesMoveis() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, helper -> TESTES.forEach((nome, t) -> helper.register(id(nome), t)));
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> ambiente = event.registerEnvironment(id("moveis_padrao"));
		TESTES.keySet().forEach(nome -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(ambiente, Identifier.withDefaultNamespace("empty"), 60, 0, true))));
	}

	private static final String[] BLOCOS = {"banco_centro", "cadeira_estudo", "maca_passe", "filtro_barro", "luminaria_mesa", "vaso_flores", "maquina_escrever", "globo_estudo",
			"mural_evangelho"};
	private static final String[] ITENS = {"pao_caseiro", "kit_higiene", "flor_gratidao"};

	private static Block bloco(String nome) {
		return BuiltInRegistries.BLOCK.getValue(id(nome));
	}

	/** Lugar alto e isolado, com chão, para não esbarrar nos outros testes. */
	private static BlockPos lugar(GameTestHelper helper, int altura) {
		BlockPos p = helper.absolutePos(BlockPos.ZERO).offset(0, altura, 0);
		for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -1, -2), p.offset(2, -1, 2)))
			helper.getLevel().setBlockAndUpdate(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		return p;
	}

	private static void limpar(GameTestHelper helper, BlockPos p) {
		for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -1, -2), p.offset(2, 2, 2)))
			helper.getLevel().removeBlock(q, false);
	}

	private static BlockHitResult clique(BlockPos p) {
		return new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false);
	}

	private static void registro(GameTestHelper helper) {
		List<String> todos = new ArrayList<>(List.of(BLOCOS));
		todos.addAll(List.of(ITENS));
		helper.assertValueEqual(RegistroMoveis.TODOS.size(), todos.size(), "itens na aba criativa");
		var receitas = helper.getLevel().getServer().getRecipeManager();
		for (String n : todos) {
			helper.assertTrue(BuiltInRegistries.ITEM.containsKey(id(n)), "item " + n);
			helper.assertTrue(receitas.byKey(ResourceKey.create(Registries.RECIPE, id("itens_" + n))).isPresent(), "receita de " + n);
		}
		todos.addAll(List.of("agasalho", "sopa_fraterna", "cesta_basica", "mesa_mediunica", "tribuna", "jarra_agua", "livro_1857_atril", "quadro_avisos", "caixa_doacoes"));
		for (String n : todos) {
			var lore = new ItemStack(BuiltInRegistries.ITEM.getValue(id(n))).get(DataComponents.LORE);
			helper.assertTrue(lore != null && lore.lines().size() == 1, "dica de " + n);
			Component linha = lore.lines().get(0);
			helper.assertTrue(linha.getContents() instanceof TranslatableContents t && t.getKey().equals(RegistroMoveis.chaveDica(n)), "chave da dica de " + n);
			for (String lingua : new String[]{"pt_br", "en_us"})
				helper.assertTrue(traducoes(lingua).contains("\"" + RegistroMoveis.chaveDica(n) + "\""), "tradução " + lingua + " da dica de " + n);
		}
		helper.assertTrue(bloco("banco_centro").defaultBlockState().is(BlockTags.MINEABLE_WITH_AXE), "banco com machado");
		helper.assertTrue(bloco("filtro_barro").defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE), "filtro com picareta");
		helper.assertValueEqual(bloco("luminaria_mesa").defaultBlockState().getLightEmission(), 14, "luz da luminária");
		helper.succeed();
	}

	private static String traducoes(String lingua) {
		try (var in = TestesMoveis.class.getResourceAsStream("/assets/espiritismo_itens/lang/" + lingua + ".json")) {
			return in == null ? "" : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
		} catch (java.io.IOException e) {
			return "";
		}
	}

	private static void colocar(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos p = lugar(helper, 70);
		Player jogador = helper.makeMockPlayer(GameType.SURVIVAL);
		jogador.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 2.5);
		jogador.setYRot(180); // olhando para o norte: a frente do móvel deve ficar para o sul
		for (String n : BLOCOS) {
			ItemStack pilha = new ItemStack(bloco(n));
			jogador.setItemInHand(InteractionHand.MAIN_HAND, pilha);
			BlockHitResult chao = new BlockHitResult(Vec3.atBottomCenterOf(p), Direction.UP, p.below(), false);
			InteractionResult r = ((net.minecraft.world.item.BlockItem) pilha.getItem()).place(new BlockPlaceContext(jogador, InteractionHand.MAIN_HAND, pilha, chao));
			BlockState s = level.getBlockState(p);
			helper.assertTrue(r.consumesAction() && s.is(bloco(n)), "colocar " + n);
			helper.assertTrue(s.getValue(HorizontalDirectionalBlock.FACING) == Direction.SOUTH, "frente de " + n);
			helper.assertFalse(s.isCollisionShapeFullBlock(level, p), n + " não é bloco cheio");
			List<ItemStack> drops = Block.getDrops(s, level, p, null);
			helper.assertTrue(drops.size() == 1 && drops.get(0).is(bloco(n).asItem()), "loot de " + n + ": " + drops);
			level.removeBlock(p, false);
		}
		limpar(helper, p);
		helper.succeed();
	}

	private static void dica(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos p = lugar(helper, 76);
		for (String n : BLOCOS) {
			Player jogador = helper.makeMockPlayer(GameType.SURVIVAL);
			jogador.setShiftKeyDown(true); // agachado: só a dica, sem sentar
			level.setBlockAndUpdate(p, bloco(n).defaultBlockState());
			helper.assertTrue(level.getBlockState(p).useWithoutItem(level, jogador, clique(p)).consumesAction(), "clique em " + n);
			helper.assertTrue(Moralidade.restante(jogador, "dica_bloco") > 0, "dica de " + n + " não apareceu");
			helper.assertFalse(jogador.isPassenger(), "agachado não senta em " + n);
			level.removeBlock(p, false);
		}
		limpar(helper, p);
		helper.succeed();
	}

	private static void sentar(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos p = lugar(helper, 82);
		ServerPlayer jogador = helper.makeMockServerPlayerInLevel();
		jogador.getInventory().clearContent(); // ao entrar, o mod entrega itens; sentar pede a mão vazia
		jogador.setPos(p.getX() + 0.5, p.getY(), p.getZ() - 1);
		BlockState s = bloco("banco_centro").defaultBlockState();
		level.setBlockAndUpdate(p, s);
		s.useWithoutItem(level, jogador, clique(p));
		helper.assertTrue(jogador.getVehicle() instanceof AssentoEntity, "deveria estar sentado");
		helper.assertTrue(AssentoBlock.ocupado(level, p), "lugar ocupado");
		Player outro = helper.makeMockPlayer(GameType.SURVIVAL);
		helper.assertFalse(((AssentoBlock) s.getBlock()).sentar(level, p, s, outro), "dois no mesmo lugar");
		var assento = jogador.getVehicle();
		jogador.stopRiding();
		helper.assertTrue(level.noCollision(jogador), "levantou dentro de um bloco: " + jogador.position());
		assento.tick();
		helper.assertTrue(assento.isRemoved(), "o assento vazio deveria sumir");
		// Banco quebrado com alguém sentado: a pessoa levanta e o assento some.
		helper.assertTrue(((AssentoBlock) s.getBlock()).sentar(level, p, s, jogador), "sentar de novo");
		assento = jogador.getVehicle();
		level.removeBlock(p, false);
		assento.tick();
		helper.assertTrue(assento.isRemoved() && !jogador.isPassenger(), "banco quebrado");
		level.getServer().getPlayerList().remove(jogador);
		limpar(helper, p);
		helper.succeed();
	}

	private static void filtro(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos p = lugar(helper, 88);
		level.setBlockAndUpdate(p, bloco("filtro_barro").defaultBlockState());
		Fluidificacao.registrarPrece(level, p); // mesmo com prece por perto, o filtro só dá água comum
		Player jogador = helper.makeMockPlayer(GameType.SURVIVAL);
		jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
		level.getBlockState(p).useItemOn(jogador.getMainHandItem(), level, jogador, InteractionHand.MAIN_HAND, clique(p));
		ItemStack r = jogador.getMainHandItem();
		PotionContents pc = r.get(DataComponents.POTION_CONTENTS);
		helper.assertTrue(r.is(Items.POTION) && pc != null && pc.is(Potions.WATER), "água comum: " + r);
		limpar(helper, p);
		helper.succeed();
	}

	private static void doacoes(GameTestHelper helper) {
		ItemStack pao = new ItemStack(RegistroMoveis.PAO_CASEIRO.get()), kit = new ItemStack(RegistroMoveis.KIT_HIGIENE.get(), 2);
		helper.assertValueEqual(ItensApi.valorDoacao(pao), 2, "pão");
		helper.assertValueEqual(ItensApi.valorDoacao(kit), 3, "kit");
		helper.assertTrue(pao.has(DataComponents.FOOD), "pão é comida");
		helper.assertFalse(ItensApi.ehDoacao(new ItemStack(RegistroMoveis.FLOR_GRATIDAO.get())), "flor não é doação");
		ServerLevel level = helper.getLevel();
		BlockPos p = lugar(helper, 94);
		level.setBlockAndUpdate(p, RegistroNarrativa.CAIXA_DOACOES.get().defaultBlockState());
		Player jogador = helper.makeMockPlayer(GameType.SURVIVAL);
		jogador.setItemInHand(InteractionHand.MAIN_HAND, kit);
		var antes = new java.util.HashMap<>(CaixaDoacoesBlock.campanha(level));
		level.getBlockState(p).useItemOn(kit, level, jogador, InteractionHand.MAIN_HAND, clique(p));
		helper.assertValueEqual(jogador.getMainHandItem().getCount(), 1, "a caixa recebeu um kit");
		helper.getLevel().getServer().overworld().setData(RegistroNarrativa.CAMPANHA, antes); // não interfere nos testes da campanha
		limpar(helper, p);
		helper.succeed();
	}

	private static void flor(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos p = helper.absolutePos(BlockPos.ZERO).offset(0, 115, 0);
		Player jogador = helper.makeMockPlayer(GameType.SURVIVAL);
		jogador.setPos(Vec3.atBottomCenterOf(p));
		Moralidade.set(jogador, 60);
		jogador.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RegistroMoveis.FLOR_GRATIDAO.get(), 2));
		helper.assertFalse(Fluidificacao.precePerto(level, p), "pré-condição");
		jogador.getMainHandItem().use(level, jogador, InteractionHand.MAIN_HAND);
		helper.assertTrue(Fluidificacao.precePerto(level, p), "a gratidão conta como prece");
		helper.assertValueEqual(jogador.getMainHandItem().getCount(), 1, "gastou uma flor");
		jogador.getMainHandItem().use(level, jogador, InteractionHand.MAIN_HAND);
		helper.assertValueEqual(jogador.getMainHandItem().getCount(), 1, "na recarga não gasta outra");
		helper.succeed();
	}
}
