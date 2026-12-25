package net.mcreator.modespiritismominecraft.espiritismo.pessoas.teste;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.CidadaoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.EventosPessoas;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.RegistroPessoas;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.Visuais;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/** GameTests dos moradores com aparência humana. */
@EventBusSubscriber
public final class TestesPessoas {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("pes_skins_existem", TestesPessoas::skins);
		TESTES.put("pes_converte_aldeao_com_papel", TestesPessoas::converte);
		TESTES.put("pes_aldeao_comum_fica", TestesPessoas::comum);
	}

	private TestesPessoas() {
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
		Holder<TestEnvironmentDefinition<?>> amb = event.registerEnvironment(id("pessoas_padrao"));
		TESTES.forEach((n, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 60, 0, true))));
	}

	/** Toda combinação de papel e nome leva a uma textura que existe, e as pessoas variam. */
	private static void skins(GameTestHelper h) {
		Set<String> vistos = new HashSet<>();
		for (String papel : new String[]{"cidade:agricultor", "cidade:professora", "cidade:agente_saude", "cidade:bibliotecaria", "cidade:comerciante", "cidade:hospedeiro", "cidade:artesao",
				"cidade:voluntaria", "cidade:visitante", "cidade:morador", "vila:morador", "mansao:convivencia", "mansao:refeitorio", "mansao:oficinas", "mansao:coordenacao", ""})
			for (String nome : new String[]{"", "Professora", "Zelador", "Comerciante", "Irmão faminto", "Irmã faminta"})
				for (int i = 0; i < 40; i++) {
					String v = Visuais.escolher(papel, nome, new UUID(i * 0x9E3779B97F4A7C15L, i * 0xC2B2AE3D27D4EB4FL));
					vistos.add(v);
					h.assertTrue(TestesPessoas.class.getResource("/assets/" + ModEspiritismoMinecraftMod.MODID + "/textures/cidadaos/" + v + ".png") != null, "falta a skin " + v);
				}
		h.assertTrue(vistos.size() > 50, "pouca variedade: " + vistos.size());
		h.succeed();
	}

	private static void converte(GameTestHelper h) {
		Villager v = h.spawn(EntityType.VILLAGER, new BlockPos(1, 1, 1));
		v.setVillagerData(v.getVillagerData().withProfession(h.getLevel().registryAccess(), VillagerProfession.LIBRARIAN));
		v.setCustomName(Component.literal("Educadora"));
		v.setData(RegistroMundo.PAPEL, "mansao:escola");
		v.setData(RegistroMundo.POSTO, h.absolutePos(new BlockPos(1, 1, 1)).asLong());
		CidadaoEntity c = EventosPessoas.converter(v);
		h.assertTrue(v.isRemoved() && c != null && c.isAlive(), "troca um pelo outro");
		h.assertValueEqual(c.getData(RegistroMundo.PAPEL), "mansao:escola", "papel");
		h.assertValueEqual(c.getData(RegistroMundo.POSTO), h.absolutePos(new BlockPos(1, 1, 1)).asLong(), "posto");
		h.assertValueEqual(c.getName().getString(), "Educadora", "nome");
		h.assertTrue(c.getVillagerData().profession().is(VillagerProfession.LIBRARIAN), "profissão");
		h.assertTrue(c.visual().startsWith("professor_f_"), "aparência: " + c.visual());
		h.assertTrue(c.getType() == RegistroPessoas.CIDADAO.get(), "tipo novo");
		h.succeed();
	}

	private static void comum(GameTestHelper h) {
		Villager v = h.spawn(EntityType.VILLAGER, new BlockPos(1, 1, 1));
		h.runAfterDelay(20, () -> {
			h.assertTrue(v.isAlive() && !v.isRemoved(), "aldeão das vilas do Minecraft não é trocado");
			h.succeed();
		});
	}
}
