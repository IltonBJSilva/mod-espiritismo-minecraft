package net.mcreator.modespiritismominecraft.espiritismo.convivio.teste;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import com.mojang.serialization.JsonOps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Papo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Vinculo;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.CidadaoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.RegistroPessoas;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** GameTests da convivência: textos gerados, memória, efeito dos tons e moradores parando para conversar. */
@EventBusSubscriber
public final class TestesConvivio {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("convivio_dialogos_completos", TestesConvivio::dialogos);
		TESTES.put("convivio_papos_completos", TestesConvivio::papos);
		TESTES.put("convivio_conselho_e_memoria", TestesConvivio::conselho);
		TESTES.put("convivio_tom_importa", TestesConvivio::tom);
		TESTES.put("convivio_fichas_estaveis", TestesConvivio::fichas);
		TESTES.put("convivio_iniciativa", TestesConvivio::iniciativa);
		TESTES.put("cidade_hospital_e_alta", TestesConvivio::hospital);
		TESTES.put("convivio_moradores_conversam", TestesConvivio::roda);
	}

	private TestesConvivio() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (GameTestHooks.isGametestEnabled())
			event.register(Registries.TEST_FUNCTION, h -> TESTES.forEach((nome, f) -> h.register(id(nome), f)));
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		var ambiente = event.registerEnvironment(id("amb_convivio"));
		TESTES.keySet().forEach(nome -> AreaTeste.registrar(event, id(nome),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)), new TestData<>(ambiente, Identifier.withDefaultNamespace("empty"), 1200, 0, true))));
	}

	/** Conta o que a conversa provocou. */
	private static final class Conta implements Dialogo.Efeitos {
		final List<String> noticias = new ArrayList<>();
		int bons, asperos;

		@Override
		public void noticia(String texto) {
			noticias.add(texto);
		}

		@Override
		public void bomAto(String motivo) {
			bons++;
		}

		@Override
		public void aspereza() {
			asperos++;
		}
	}

	private static Dialogo.Momento momento(int dia, RandomSource r) {
		return new Dialogo.Momento(dia, "bom dia", r.nextBoolean(), r.nextBoolean(), r.nextBoolean(), r.nextInt(101), Pessoa.de(r.nextLong()), r.nextBoolean() ? "Fulana achou o gato." : null);
	}

	private static void texto(GameTestHelper h, String s) {
		h.assertTrue(!s.isBlank() && s.indexOf('{') < 0 && s.indexOf('}') < 0 && s.indexOf('|') < 0 && s.length() < 700, "texto mal montado: " + s);
	}

	/** Milhares de pessoas, vários dias, escolhas ao acaso: nada quebra, tudo termina e o "Até logo" está sempre à mão. */
	private static void dialogos(GameTestHelper h) {
		RandomSource r = RandomSource.create(7);
		Set<String> falas = new HashSet<>();
		for (int i = 0; i < 2500; i++) {
			Pessoa p = Pessoa.de(r.nextLong());
			Vinculo v = new Vinculo();
			for (int dia = 0; dia < 5; dia++) {
				Dialogo d = new Dialogo(p, v, momento(dia, r), new Conta(), r);
				Dialogo.Quadro q = d.abrir();
				for (int n = 0;; n++) {
					texto(h, q.fala());
					falas.add(q.fala());
					h.assertTrue(q.motivo().indexOf('{') < 0 && Math.abs(q.confianca()) <= 100, "motivo ou confiança: " + q.motivo());
					if (q.opcoes().isEmpty())
						break;
					h.assertTrue(q.opcoes().size() <= 8 && n < 200, "opções demais ou conversa sem fim");
					q.opcoes().forEach(o -> texto(h, o.texto()));
					int k = n > 14 && q.opcoes().getLast().atitude() == Atitude.SAIR ? q.opcoes().size() - 1 : r.nextInt(q.opcoes().size());
					q = q.opcoes().get(k).fazer().get();
				}
			}
		}
		h.assertTrue(falas.size() > 4000, "pouca variedade: " + falas.size());
		h.succeed();
	}

	/** Cada motivo de visita abre com assunto próprio, termina e aproxima. */
	private static void iniciativa(GameTestHelper h) {
		RandomSource r = RandomSource.create(5);
		for (int i = 0; i < 400; i++)
			for (var m : net.mcreator.modespiritismominecraft.espiritismo.convivio.Motivo.values()) {
				Pessoa p = Pessoa.de(r.nextLong());
				Vinculo v = new Vinculo();
				v.aproximar(30);
				h.assertTrue(v.confianca() == 30, "aproximar: " + v.confianca());
				Dialogo.Quadro q = new Dialogo(p, v, momento(3, r), new Conta(), r).comMotivo(m).abrir();
				for (int n = 0;; n++) {
					texto(h, q.fala());
					h.assertTrue(q.motivo().indexOf('{') < 0, "motivo: " + q.motivo());
					if (q.opcoes().isEmpty())
						break;
					h.assertTrue(q.opcoes().size() <= 8 && n < 200, "opções demais ou conversa sem fim");
					q.opcoes().forEach(o -> texto(h, o.texto()));
					q = q.opcoes().get(n > 14 ? q.opcoes().size() - 1 : r.nextInt(q.opcoes().size())).fazer().get();
				}
			}
		h.succeed();
	}

	/** Internar, ter alta, querer agradecer uma única vez e sobreviver a salvar. */
	private static void hospital(GameTestHelper h) {
		var l = h.getLevel();
		var j = h.makeMockServerPlayerInLevel();
		try {
			Pessoa p = Cidades.sortear(l, j.position(), RandomSource.create(3), id -> false);
			net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.internar(l, j.position(), p, Set.of(j.getUUID()));
			h.assertTrue(net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.internado(l, p.id()), "não internou");
			h.assertTrue(net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.querAgradecer(l, j) == null, "agradeceu antes da alta");
			net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.darAlta(l);
			h.assertTrue(!net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.internado(l, p.id()), "não teve alta");
			Pessoa q = net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.querAgradecer(l, j);
			h.assertTrue(q != null && q.id() == p.id(), "não quis agradecer");
			net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.agradeceu(l, p.id(), j.getUUID());
			h.assertTrue(net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.querAgradecer(l, j) == null, "agradeceu duas vezes");
		} finally {
			l.getServer().getPlayerList().remove(j);
		}
		h.succeed();
	}

	private static void papos(GameTestHelper h) {
		RandomSource r = RandomSource.create(11);
		Set<String> falas = new HashSet<>();
		int pazes = 0, brigas = 0;
		for (int i = 0; i < 6000; i++) {
			Papo.Roteiro t = Papo.gerar(Pessoa.de(r.nextLong()), Pessoa.de(r.nextLong()), r.nextBoolean(), r.nextBoolean(), r.nextBoolean() ? "Fulana achou o gato." : null, r);
			h.assertTrue(t.linhas().size() >= 6 && t.linhas().size() <= 9, "tamanho: " + t.linhas().size());
			boolean vez = true;
			for (Papo.Linha l : t.linhas()) {
				texto(h, l.texto());
				h.assertTrue(l.primeiro() == vez, "fora da vez");
				vez = !vez;
				falas.add(l.texto());
			}
			if (t.atrito()) {
				pazes += t.paz() ? 1 : 0;
				brigas += t.paz() ? 0 : 1;
			}
		}
		h.assertTrue(pazes > 100 && brigas > 50 && falas.size() > 400, "variedade: " + pazes + " / " + brigas + " / " + falas.size());
		h.succeed();
	}

	private static Dialogo.Opcao opcao(Dialogo.Quadro q, Atitude a) {
		return q.opcoes().stream().filter(o -> o.atitude() == a).findFirst().orElse(null);
	}

	/** Quem ouve antes de aconselhar vê o resultado em outro dia; a lembrança sobrevive a salvar e carregar. */
	private static void conselho(GameTestHelper h) {
		RandomSource r = RandomSource.create(3);
		int resolvidos = 0, tentados = 0, noticias = 0;
		for (int i = 0; i < 400; i++) {
			Pessoa p = Pessoa.de(r.nextLong());
			Vinculo.Todos todos = new Vinculo.Todos();
			Conta c = new Conta();
			for (int dia = 0; dia < 8 && c.noticias.isEmpty(); dia++) {
				Dialogo.Quadro q = new Dialogo(p, todos.de(p.id()), momento(dia, r), c, r).abrir();
				for (int n = 0; n < 12; n++) {
					Dialogo.Opcao o = opcao(q, Atitude.SILENCIO);
					for (Atitude a : new Atitude[]{Atitude.GENTIL, Atitude.PRATICA, Atitude.CURIOSA})
						o = o == null ? opcao(q, a) : o;
					if (o == null)
						o = q.opcoes().stream().filter(x -> x.atitude() == Atitude.NEUTRA).findFirst().orElse(opcao(q, Atitude.SAIR));
					q = o.fazer().get();
					if (q.opcoes().isEmpty())
						break;
				}
				var salvo = Vinculo.Todos.CODEC.encodeStart(JsonOps.INSTANCE, todos).getOrThrow();
				int antes = todos.de(p.id()).confianca();
				todos = Vinculo.Todos.CODEC.parse(JsonOps.INSTANCE, salvo).getOrThrow();
				h.assertTrue(todos.quantos() == 1 && todos.de(p.id()).confianca() == antes, "a lembrança se perdeu ao salvar");
			}
			tentados++;
			noticias += c.noticias.size();
			if (!c.noticias.isEmpty()) {
				resolvidos++;
				h.assertTrue(c.noticias.getFirst().contains(p.nomeCompleto()) && c.bons >= 2 && todos.de(p.id()).confianca() > 20, "resolver deveria aproximar: " + todos.de(p.id()).confianca());
			}
		}
		h.assertTrue(resolvidos > tentados * 0.6 && noticias == resolvidos, "poucos resolvidos: " + resolvidos + " de " + tentados);
		h.succeed();
	}

	/** Aspereza magoa e fecha portas; pedir desculpa ajuda. */
	private static void tom(GameTestHelper h) {
		RandomSource r = RandomSource.create(5);
		int magoados = 0, pedidos = 0;
		for (int i = 0; i < 300; i++) {
			Pessoa p = Pessoa.de(r.nextLong());
			Vinculo v = new Vinculo();
			Conta c = new Conta();
			for (int dia = 0; dia < 10; dia++) {
				Dialogo.Quadro q = new Dialogo(p, v, momento(dia, r), c, r).abrir();
				Dialogo.Opcao o = opcao(q, Atitude.DURA);
				if (o == null)
					continue;
				int antes = v.confianca();
				Dialogo gentil = new Dialogo(p, v, momento(dia, r), c, r);
				int chance = gentil.chance(Atitude.GENTIL);
				o.fazer().get();
				h.assertTrue(v.confianca() < antes || antes == -100, "aspereza não mudou nada");
				h.assertTrue(gentil.chance(Atitude.GENTIL) <= chance, "a mágoa deveria dificultar");
			}
			if (v.confianca() < 0) {
				magoados++;
				int antes = v.confianca();
				Dialogo.Opcao d = opcao(new Dialogo(p, v, momento(20, r), c, r).abrir(), Atitude.SINCERA);
				if (d != null) {
					d.fazer().get();
					h.assertTrue(v.confianca() > antes, "a desculpa não ajudou");
					pedidos++;
				}
			}
		}
		h.assertTrue(magoados > 150 && pedidos == magoados, "mágoas " + magoados + ", desculpas " + pedidos);
		h.succeed();
	}

	private static void fichas(GameTestHelper h) {
		RandomSource r = RandomSource.create(9);
		Set<Long> regiao = new HashSet<>();
		Vec3 onde = new Vec3(100, 70, 100);
		for (int i = 0; i < 3000; i++) {
			long k = r.nextLong();
			Pessoa a = Pessoa.de(k), b = Pessoa.de(r.nextLong());
			h.assertTrue(a.equals(Pessoa.de(k)), "a ficha mudou");
			h.assertTrue(a.laco(b) == b.laco(a), "o laço deveria ser o mesmo dos dois lados");
			for (int c = 0; c < 14; c++)
				h.assertTrue(a.tema(c) != null, "sem tema");
			regiao.add(Cidades.sortear(h.getLevel(), onde, r, x -> false).id());
		}
		h.assertTrue(regiao.size() <= Cidades.MORADORES && regiao.size() > Cidades.MORADORES * 0.9, "a região deveria ter sempre os mesmos moradores: " + regiao.size());
		Pessoa p = Cidades.sortear(h.getLevel(), onde, r, x -> false);
		h.assertTrue(regiao.contains(Cidades.conhecido(h.getLevel(), onde, p).id()) && Cidades.conhecido(h.getLevel(), onde, p).id() != p.id(), "o conhecido deveria morar ali");
		h.succeed();
	}

	/** Dois moradores param, conversam até o fim e voltam a ficar livres para andar. */
	private static void roda(GameTestHelper h) {
		for (int x = -2; x <= 6; x++)
			for (int z = -2; z <= 4; z++)
				h.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
		CidadaoEntity[] c = new CidadaoEntity[2];
		for (int i = 0; i < 2; i++) {
			c[i] = RegistroPessoas.CIDADAO.get().create(h.getLevel(), EntitySpawnReason.COMMAND);
			c[i].setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(1 + i * 2, 1, 1))));
			c[i].vestir();
			h.getLevel().addFreshEntity(c[i]);
		}
		h.runAfterDelay(5, () -> {
			h.assertTrue(Rodas.comecar(h.getLevel(), c[0], c[1]) && Rodas.conversando(c[0]) && !c[1].livre(), "não começaram a conversar");
			h.assertTrue(!Rodas.comecar(h.getLevel(), c[0], c[1]), "a mesma dupla não pode conversar duas vezes ao mesmo tempo");
		});
		h.runAfterDelay(60, () -> h.assertTrue(Rodas.conversando(c[0]) && c[0].distanceTo(c[1]) < 4, "a conversa acabou cedo ou se afastaram"));
		h.runAfterDelay(70, () -> h.succeedWhen(() -> {
			h.assertTrue(!Rodas.conversando(c[0]) && !Rodas.conversando(c[1]), "ainda conversando");
			c[0].discard();
			c[1].discard();
		}));
	}
}
