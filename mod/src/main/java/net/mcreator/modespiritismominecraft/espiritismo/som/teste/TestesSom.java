package net.mcreator.modespiritismominecraft.espiritismo.som.teste;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.som.Cena;
import net.mcreator.modespiritismominecraft.espiritismo.som.Leito;
import net.mcreator.modespiritismominecraft.espiritismo.som.Regente;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.som.Trilha;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regiao;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** GameTests da área de som. O que se OUVE é medido em arte_fonte/sons_verificar.py; aqui, ligação e regras. */
@EventBusSubscriber
public final class TestesSom {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("som_todo_evento_tem_arquivo_e_legenda", TestesSom::arquivos);
		TESTES.put("som_musica_por_lugar", TestesSom::musicaPorLugar);
		TESTES.put("som_troca_suave_e_pausas", TestesSom::regente);
		TESTES.put("som_avisos_nao_se_atropelam", TestesSom::avisos);
	}

	private TestesSom() {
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
		Holder<TestEnvironmentDefinition<?>> amb = event.registerEnvironment(id("som_padrao"));
		TESTES.forEach((n, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(n), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)),
				new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 20, 0, true))));
	}

	// ---------------------------------------------------------------- Recursos

	private static byte[] ler(String caminho) {
		try (InputStream in = TestesSom.class.getResourceAsStream("/assets/" + Sons.NS + "/" + caminho)) {
			return in == null ? null : in.readAllBytes();
		} catch (IOException e) {
			return null;
		}
	}

	private static JsonObject json(GameTestHelper h, String caminho) {
		byte[] b = ler(caminho);
		h.assertTrue(b != null, "falta " + caminho);
		return JsonParser.parseReader(new InputStreamReader(new java.io.ByteArrayInputStream(b), StandardCharsets.UTF_8)).getAsJsonObject();
	}

	private static void arquivos(GameTestHelper h) {
		JsonObject sons = json(h, "sounds.json"), pt = json(h, "lang/pt_br.json"), en = json(h, "lang/en_us.json");
		Set<String> registrados = new HashSet<>();
		long total = 0;
		for (var r : Sons.SONS.getEntries()) {
			String nome = r.getId().getPath();
			registrados.add(nome);
			h.assertTrue(BuiltInRegistries.SOUND_EVENT.containsKey(r.getId()), nome + ": não registrado");
			h.assertTrue(sons.has(nome), nome + ": fora do sounds.json");
			JsonObject s = sons.getAsJsonObject(nome);
			boolean musica = nome.startsWith("musica.");
			if (!musica) {
				h.assertTrue(s.has("subtitle"), nome + ": sem legenda");
				String chave = s.get("subtitle").getAsString();
				h.assertTrue(pt.has(chave) && !pt.get(chave).getAsString().isBlank(), nome + ": legenda sem texto em pt_br");
				h.assertTrue(en.has(chave) && !en.get(chave).getAsString().isBlank(), nome + ": legenda sem texto em en_us");
			}
			h.assertTrue(!s.getAsJsonArray("sounds").isEmpty(), nome + ": sem arquivo");
			for (JsonElement x : s.getAsJsonArray("sounds")) {
				JsonObject o = x.getAsJsonObject();
				Identifier f = Identifier.parse(o.get("name").getAsString());
				h.assertTrue(f.getNamespace().equals(Sons.NS), nome + ": arquivo de outro lugar");
				byte[] b = ler("sounds/" + f.getPath() + ".ogg");
				h.assertTrue(b != null && b.length > 1000, nome + ": falta " + f);
				// Cabeçalho Ogg + identificação Vorbis (canais no byte 39).
				h.assertTrue(b[0] == 'O' && b[1] == 'g' && b[2] == 'g' && b[3] == 'S' && b[29] == 'v' && b[30] == 'o', f + ": não é Ogg Vorbis");
				boolean fluxo = o.has("stream") && o.get("stream").getAsBoolean();
				// Só som mono fica mais fraco com a distância; os estéreos (música e leitos) tocam sem posição.
				h.assertTrue(b[39] == (fluxo ? 2 : 1), f + ": canais " + b[39]);
				h.assertTrue(!musica || fluxo, f + ": música precisa ser em fluxo");
				if (musica)
					h.assertTrue(pt.has(f.toShortLanguageKey().replace('/', '.')), f + ": sem título para o aviso 'tocando agora'");
				total += b.length;
			}
		}
		h.assertTrue(sons.keySet().equals(registrados), "sounds.json e registro diferem");
		h.assertTrue(pt.keySet().equals(en.keySet()), "pt_br e en_us com chaves diferentes");
		h.assertTrue(total < 25L * 1024 * 1024, "sons passam de 25 MB: " + total);
		for (Trilha t : Trilha.values())
			h.assertTrue(t == Trilha.NENHUMA || t.som != null, t + " sem som");
		for (Leito l : Leito.values())
			h.assertTrue(l == Leito.NENHUM || l.som != null && l.volume > 0 && l.volume <= 1, l + " inválido");
		h.succeed();
	}

	// ---------------------------------------------------------------- Regras

	private static void igual(GameTestHelper h, Trilha t, Leito l, Cena c, String onde) {
		h.assertTrue(c.trilha() == t && c.leito() == l, onde + ": " + c);
	}

	private static void musicaPorLugar(GameTestHelper h) {
		igual(h, Trilha.NOSSO_LAR_DIA, Leito.CIDADE, Cena.nossoLarRegra(false, false, true, false), "cidade de dia");
		igual(h, Trilha.NOSSO_LAR_NOITE, Leito.CIDADE, Cena.nossoLarRegra(false, false, true, true), "cidade à noite");
		igual(h, Trilha.CAMPO_DA_MUSICA, Leito.CIDADE, Cena.nossoLarRegra(true, false, true, true), "Campo da Música");
		igual(h, Trilha.ACOLHIMENTO, Leito.ENFERMARIA, Cena.nossoLarRegra(false, true, true, false), "hospital");
		igual(h, Trilha.NOSSO_LAR_DIA, Leito.NENHUM, Cena.nossoLarRegra(false, false, false, false), "fora da muralha");
		igual(h, Trilha.UMBRAL, Leito.VENTO_UMBRAL, Cena.umbralRegra(false, Regiao.CAMPOS), "Umbral");
		igual(h, Trilha.UMBRAL, Leito.VENTO_UMBRAL, Cena.umbralRegra(false, null), "Umbral sem região");
		igual(h, Trilha.ACOLHIMENTO, Leito.ENFERMARIA, Cena.umbralRegra(true, Regiao.CHARCOS), "Posto de Socorro");
		igual(h, Trilha.ACOLHIMENTO, Leito.ENFERMARIA, Cena.umbralRegra(false, Regiao.COLONIA), "Colônia de Recuperação");
		igual(h, Trilha.CENTRO_ESPIRITA, Leito.NENHUM, Cena.terraRegra("centro"), "Centro Espírita");
		igual(h, Trilha.CASA_DE_KARDEC, Leito.NENHUM, Cena.terraRegra("casa_kardec"), "casa de Kardec");
		igual(h, Trilha.NENHUMA, Leito.NENHUM, Cena.terraRegra(null), "Terra");
		igual(h, Trilha.NENHUMA, Leito.NENHUM, Cena.terraRegra("cidade"), "cidade da Terra");
		h.assertTrue(Lugares.get("centro") != null && Lugares.get("casa_kardec") != null, "ids de lugar mudaram");
		h.assertTrue(!Cena.noite(6000) && Cena.noite(18000) && Cena.noite(24000 * 7 + 13000) && !Cena.noite(23500), "dia e noite");
		BlockPos b = new BlockPos(100, 64, 100);
		h.assertTrue(Cena.dentro(b.east(14), b, 14, false) && !Cena.dentro(b.east(15), b, 14, false), "raio");
		h.assertTrue(Cena.dentro(b.east(20), b, 14, true) && !Cena.dentro(b.east(30), b, 14, true), "folga ao sair");
		for (Trilha t : Trilha.values())
			h.assertTrue(Trilha.porIndice(t.ordinal()) == t, "índice");
		h.assertTrue(Trilha.porIndice(99) == Trilha.NENHUMA && Leito.porIndice(-1) == Leito.NENHUM, "índice inválido");
		h.succeed();
	}

	/** Simula o MusicManager: uma vaga só, troca apenas quando o volume já chegou a zero. */
	private static void regente(GameTestHelper h) {
		Regente r = new Regente();
		for (int i = 0; i < 200; i++)
			h.assertTrue(r.tick(Trilha.NENHUMA, null, true) == Regente.Acao.MANTER, "na Terra a música do Minecraft fica em paz");
		// Entra em Nosso Lar com música do Minecraft tocando: espera firmar, abaixa sem saltos e só então troca.
		float antes = 1F;
		int t = 0;
		Regente.Acao a;
		while ((a = r.tick(Trilha.NOSSO_LAR_DIA, null, true)) != Regente.Acao.TROCAR) {
			h.assertTrue(r.ganho() <= antes && antes - r.ganho() < 0.05F, "salto de volume");
			antes = r.ganho();
			h.assertTrue(++t < 400, "nunca trocou");
		}
		h.assertTrue(antes < 0.01F && t >= Regente.FIRMEZA, "trocou cedo demais: " + t + " / " + antes);
		h.assertTrue(r.tick(Trilha.NOSSO_LAR_DIA, null, false) == Regente.Acao.COMECAR && r.ganho() == 1F, "volume volta antes da faixa nova");
		h.assertTrue(r.espera()[1] <= Regente.ENTRADA_MAX, "lugar novo começa logo");
		for (int i = 0; i < 100; i++)
			h.assertTrue(r.tick(Trilha.NOSSO_LAR_DIA, Trilha.NOSSO_LAR_DIA, true) == Regente.Acao.MANTER, "não interrompe a própria faixa");
		// Passada rápida por outro lugar não mexe na música.
		for (int i = 0; i < Regente.FIRMEZA - 1; i++)
			h.assertTrue(r.tick(Trilha.CAMPO_DA_MUSICA, Trilha.NOSSO_LAR_DIA, true) == Regente.Acao.MANTER, "trocou por uma passada");
		r.tick(Trilha.NOSSO_LAR_DIA, Trilha.NOSSO_LAR_DIA, true);
		// Fim da faixa: pausa longa.
		h.assertTrue(r.tick(Trilha.NOSSO_LAR_DIA, null, false) == Regente.Acao.COMECAR && r.espera()[0] == Regente.PAUSA_MIN, "pausa longa entre faixas");
		// Opção desligada (ou volta à Terra): a faixa do mod sai aos poucos e a vaga volta ao Minecraft.
		for (int i = 0; i < Regente.FIRMEZA + Regente.FADE; i++)
			a = r.tick(Trilha.NENHUMA, Trilha.NOSSO_LAR_DIA, true);
		h.assertTrue(a == Regente.Acao.TROCAR && r.desejada() == Trilha.NENHUMA, "devolve a vaga: " + a);
		h.assertTrue(r.tick(Trilha.NENHUMA, null, false) == Regente.Acao.MINECRAFT, "Minecraft de novo");
		// Voltar no meio do fade faz a música subir de novo, sem reiniciar.
		Regente v = new Regente();
		for (int i = 0; i < Regente.FIRMEZA; i++)
			v.tick(Trilha.UMBRAL, Trilha.UMBRAL, true);
		for (int i = 0; i < Regente.FIRMEZA + 30; i++)
			v.tick(Trilha.ACOLHIMENTO, Trilha.UMBRAL, true);
		h.assertTrue(v.ganho() < 0.6F, "devia estar abaixando");
		for (int i = 0; i < Regente.FIRMEZA + 40; i++)
			a = v.tick(Trilha.UMBRAL, Trilha.UMBRAL, true);
		h.assertTrue(a == Regente.Acao.MANTER || a == Regente.Acao.TROCAR, "estado final " + a);
		h.succeed();
	}

	private static void avisos(GameTestHelper h) {
		h.assertTrue(Sons.livre(null, 0) && Sons.livre(100L, 100) && !Sons.livre(100L, 50), "intervalo");
		h.assertTrue(Sons.livre(1_000_000L, 5), "mundo novo não herda o silêncio do antigo");
		h.succeed();
	}
}
