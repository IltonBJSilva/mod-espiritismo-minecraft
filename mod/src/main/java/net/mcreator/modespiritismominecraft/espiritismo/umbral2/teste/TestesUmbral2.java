package net.mcreator.modespiritismominecraft.espiritismo.umbral2.teste;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.world.level.ChunkPos;
import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.umbral2.ValeSombras;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.TextosVale;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regioes;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Regiao;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.PlanoVale;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.PlanoHospital;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.ObrasUmbral2;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Necessidades;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.LayoutVale;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Hospital;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.ConfigUmbral2;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Caravana;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Resgates;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.function.Consumer;

import static net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual.*;
import static net.mcreator.modespiritismominecraft.espiritismo.umbral2.Necessidades.Tipo.*;

/**
 * GameTests do Umbral 2.0 (PROMPT §26.11; docs_v3/UMBRAL_2_0_TESTES.md): necessidades não matam (N1, N4), recuperação
 * gradual e com teto (N5, N6, N9, C4), recusa e reaceitação da caravana sem teleporte nem perda (R6, R9), sem
 * softlock (P3, P4, R7, C5), aviso presente com CVV 188/SAMU 192 e varredura de termos (C1, E1, E4), opção que
 * desabilita a região (C7, C8), regiões/risco determinísticos (G1) e construção incremental retomável.
 * O servidor de testes não carrega o Umbral: a lógica é testada por estado/funções puras e no Overworld de teste.
 */
@EventBusSubscriber
public final class TestesUmbral2 {
	private static final Identifier ESTRUTURA_VAZIA = Identifier.withDefaultNamespace("empty");

	private record Teste(int maxTicks, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("umb2_necessidades_nao_matam", new Teste(40, TestesUmbral2::naoMatam));
		TESTES.put("umb2_moral_so_velocidade", new Teste(20, TestesUmbral2::moralSoVelocidade));
		TESTES.put("umb2_recuperacao_gradual", new Teste(40, TestesUmbral2::recuperacao));
		TESTES.put("umb2_hospital_ciclo_e_alta", new Teste(40, TestesUmbral2::hospital));
		TESTES.put("umb2_caravana_recusa_e_reaceitacao", new Teste(40, TestesUmbral2::recusaReaceitacao));
		TESTES.put("umb2_sem_softlock", new Teste(40, TestesUmbral2::semSoftlock));
		TESTES.put("umb2_aviso_presente", new Teste(20, TestesUmbral2::aviso));
		TESTES.put("umb2_opcao_desabilita_regiao", new Teste(20, TestesUmbral2::desabilita));
		TESTES.put("umb2_regioes_e_risco", new Teste(20, TestesUmbral2::regioes));
		TESTES.put("umb2_vale_incremental_retomavel", new Teste(300, TestesUmbral2::valeIncremental));
	}

	private TestesUmbral2() {
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, path);
	}

	@SubscribeEvent
	public static void registrarFuncoes(RegisterEvent event) {
		if (!GameTestHooks.isGametestEnabled())
			return;
		event.register(Registries.TEST_FUNCTION, helper -> TESTES.forEach((nome, t) -> helper.register(id(nome), t.funcao())));
	}

	@SubscribeEvent
	public static void registrarTestes(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> ambiente = event.registerEnvironment(id("umb2_padrao"));
		TESTES.forEach((nome, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(ambiente, ESTRUTURA_VAZIA, t.maxTicks(), 0, true))));
	}

	@SuppressWarnings("deprecation")
	private static ServerPlayer jogador(GameTestHelper helper) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		BlockPos b = helper.absolutePos(new BlockPos(1, 1, 1));
		p.snapTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0F, 0F);
		return p;
	}

	private static void remover(GameTestHelper helper, ServerPlayer p) {
		Resgates.removerSocorristas(p);
		helper.getLevel().getServer().getPlayerList().remove(p);
	}

	// ---------------------------------------------------------------- N1: necessidades nunca matam

	private static void naoMatam(GameTestHelper helper) {
		ServerPlayer p = jogador(helper);
		try {
			Estados.forcar(p, NO_UMBRAL_PERTURBADO, "teste");
			Moralidade.set(p, 0);
			Perturbacao.set(p, 90);
			for (Necessidades.Tipo t : Necessidades.Tipo.values())
				Necessidades.definir(p, t, 100);
			for (Necessidades.Tipo t : Necessidades.Tipo.values())
				helper.assertTrue(Necessidades.pontos(p, t) <= t.piso, "piso de " + t + " não respeitado ao definir");
			float vida = p.getHealth();
			// 30 minutos no Vale, correndo, sem amparo, moral 0 (o pior caso)
			for (int s = 0; s < 30 * 60; s++)
				Necessidades.aplicarSegundo(p, Regiao.VALE, false, 2);
			helper.assertTrue(p.isAlive() && !p.isDeadOrDying(), "necessidade matou o jogador");
			helper.assertValueEqual(p.getHealth(), vida, "necessidade causou dano");
			for (Necessidades.Tipo t : Necessidades.Tipo.values())
				helper.assertValueEqual(Necessidades.pontos(p, t), t.piso, "valor travado no piso: " + t);
			// pura: avançar muito não passa do piso
			Necessidades.Valores v = Necessidades.avancar(Necessidades.Valores.ZERO, SEDE, 1000.0, 3600);
			helper.assertValueEqual(v.pontos(SEDE), SEDE.piso, "avancar respeita o piso");
			// lentidão leve, nunca imobiliza; no modo desligado, nenhuma
			double l = Necessidades.lentidao(Necessidades.efeitosAtivos(Necessidades.get(p), 90, 2), 0);
			helper.assertTrue(l < 0 && l > -0.3, "lentidão deveria ser leve: " + l);
			helper.assertValueEqual(Necessidades.lentidao(Necessidades.efeitosAtivos(Necessidades.get(p), 90, 2), 2), 0.0, "acessibilidade desligada remove a lentidão");
			// no máximo 2 efeitos, por prioridade (exaustão > perturbação > ...)
			List<Necessidades.Efeito> ef = Necessidades.efeitosAtivos(Necessidades.get(p), 90, 2);
			helper.assertValueEqual(ef, List.of(Necessidades.Efeito.EXAUSTAO, Necessidades.Efeito.PERTURBACAO), "máximo de 2 efeitos por prioridade");
		} finally {
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- N4: moral só muda a velocidade

	private static void moralSoVelocidade(GameTestHelper helper) {
		for (Necessidades.Tipo t : List.of(SEDE, FOME, FRIO)) {
			double baixa = Necessidades.taxaMinuto(t, Regiao.VALE, 0, 0, 1, false, 1.0);
			double alta = Necessidades.taxaMinuto(t, Regiao.VALE, 100, 0, 1, false, 1.0);
			helper.assertTrue(baixa > 0 && alta > 0, "ambas sobem: " + t);
			helper.assertTrue(Math.abs(baixa / alta - 1.5) < 0.01, "razão 1,2/0,8 em " + t + ": " + baixa / alta);
		}
		helper.assertTrue(Necessidades.taxaMinuto(SEDE, Regiao.CHARCOS, 50, 0, 1, false, 1.0) > Necessidades.taxaMinuto(SEDE, Regiao.CAMPOS, 50, 0, 1, false, 1.0),
				"sede sobe mais nos Charcos");
		helper.assertTrue(Necessidades.taxaMinuto(SEDE, Regiao.MIRANTE, 0, 100, 2, false, 1.0) < 0, "no amparo sempre recupera, mesmo com moral 0");
		helper.assertTrue(Necessidades.taxaMinuto(EXAUSTAO, Regiao.VALE, 0, 0, 3, false, 1.0) < 0, "descansar recupera o cansaço");
		helper.assertTrue(Necessidades.taxaMinuto(SEDE, Regiao.VALE, 50, 0, 1, true, 1.0) < Necessidades.taxaMinuto(SEDE, Regiao.VALE, 50, 0, 1, false, 1.0), "prece reduz a sede");
		helper.succeed();
	}

	// ---------------------------------------------------------------- N5, N6, N9: recuperação gradual e com teto

	private static void recuperacao(GameTestHelper helper) {
		ServerPlayer p = jogador(helper);
		try {
			Estados.forcar(p, NO_UMBRAL_ORIENTADO, "teste");
			Necessidades.definir(p, SEDE, 85);
			Necessidades.recuperarAosPoucos(p, SEDE, 40, 20);
			Necessidades.aplicarSegundo(p, Regiao.MIRANTE, true, 0);
			int depois1 = Necessidades.pontos(p, SEDE);
			helper.assertTrue(depois1 >= 81 && depois1 < 85, "recuperação deveria ser gradual: " + depois1);
			for (int s = 0; s < 25; s++)
				Necessidades.aplicarSegundo(p, Regiao.MIRANTE, true, 0);
			int fim = Necessidades.pontos(p, SEDE);
			helper.assertTrue(fim <= 46 && fim >= 40, "água leva a sede a ~45 em 20 s: " + fim);
			// Fonte Turva: alívio pequeno, nunca abaixo de 40, com recarga
			Necessidades.definir(p, SEDE, 50);
			Moralidade.limparRecarga(p, "umb2_fonte_turva");
			ValeSombras.beberFonteTurva(p);
			helper.assertValueEqual(Necessidades.pontos(p, SEDE), 40, "Fonte Turva para em 40");
			helper.assertValueEqual(ValeSombras.beberFonteTurva(p), 0, "Fonte Turva tem recarga");
			// água fluidificada não cura sozinha
			Necessidades.definir(p, FOME, 70);
			Necessidades.aguaFluidificada(p);
			Necessidades.aplicarSegundo(p, Regiao.VALE, false, 0);
			helper.assertTrue(Necessidades.pontos(p, FOME) >= 70, "água fluidificada não é cura automática");
			// comida comum não altera as necessidades (separadas da fome vanilla)
			p.getFoodData().eat(20, 1F);
			helper.assertTrue(Necessidades.pontos(p, FOME) >= 70, "alimento material não alivia a fome espiritual");
		} finally {
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- C4, C5: hospital e alta

	private static void hospital(GameTestHelper helper) {
		ServerPlayer p = jogador(helper);
		try {
			Moralidade.set(p, 10);
			Perturbacao.set(p, 80);
			Estados.forcar(p, EM_RESGATE, "teste");
			Necessidades.definir(p, FRIO, 80);
			Hospital.chegou(p);
			helper.assertValueEqual(Estados.get(p), EM_TRATAMENTO, "paciente em tratamento");
			helper.assertTrue(Hospital.emTratamento(p), "tratamento registrado");
			Hospital.recepcao(p);
			Hospital.banho(p);
			Hospital.caldo(p);
			Hospital.lareira(p);
			int pert = Perturbacao.get(p);
			for (int d = 0; d < Hospital.DIAS_ALTA; d++) {
				Moralidade.limparRecarga(p, "umb2_hosp_leito");
				Moralidade.limparRecarga(p, "umb2_hosp_conversa");
				helper.assertFalse(Hospital.alta(p, Hospital.Alta.POSTO) && d < Hospital.DIAS_ALTA, "alta antes da convalescença");
				Hospital.leito(p);
				Hospital.conversa(p);
			}
			helper.assertValueEqual(Hospital.dias(p), Hospital.DIAS_ALTA, "três dias de convalescença");
			helper.assertValueEqual(Necessidades.pontos(p, FRIO), 0, "o sono zera o frio");
			helper.assertTrue(Perturbacao.get(p) < pert, "a perturbação cai no hospital");
			List<Hospital.Alta> op = Hospital.opcoesAlta(0, 0, 100);
			helper.assertTrue(op.contains(Hospital.Alta.APRENDIZ) && op.contains(Hospital.Alta.POSTO), "aprendiz e posto não exigem moralidade");
			helper.assertFalse(op.contains(Hospital.Alta.NOSSO_LAR), "Nosso Lar segue o critério da saída assistida");
			int moral = Moralidade.get(p);
			helper.assertTrue(Hospital.alta(p, Hospital.Alta.APRENDIZ), "alta como aprendiz");
			helper.assertFalse(Hospital.emTratamento(p), "tratamento encerrado");
			helper.assertValueEqual(Estados.get(p), NO_UMBRAL_ORIENTADO, "volta orientado");
			helper.assertTrue(Moralidade.get(p) >= moral, "alta não reduz moralidade");
		} finally {
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- R6, R9, P7: caravana — recusa e reaceitação

	private static void recusaReaceitacao(GameTestHelper helper) {
		ServerPlayer p = jogador(helper);
		ServerLevel level = helper.getLevel();
		try {
			ConfigUmbral2.valeHabilitado(true, false);
			ValeSombras.ocultar(p, false);
			ValeSombras.responderAviso(p, 0);
			Moralidade.set(p, 15);
			Perturbacao.set(p, 70);
			Estados.forcar(p, NO_UMBRAL_PERTURBADO, "teste");
			// Ciclo: sem ninguém no Vale o relógio não anda; com alguém, chega
			Caravana.definirPresenca(level, 0);
			Caravana.definirRestante(level, 40);
			Caravana.segundo(level, List.of());
			helper.assertValueEqual(Caravana.restante(level), 40L, "relógio parado sem ninguém no Vale");
			long ciclo = Caravana.ciclo(level);
			Caravana.segundo(level, List.of(p));
			Caravana.segundo(level, List.of(p));
			helper.assertTrue(Caravana.presente(level), "a caravana chegou");
			helper.assertValueEqual(Caravana.ciclo(level), ciclo + 1, "novo ciclo");
			BlockPos antes = p.blockPosition();
			int moral = Moralidade.get(p);
			// Recusa: respeitada, sem teleporte, sem perda, sem mudar o estado
			Caravana.recusar(p);
			helper.assertTrue(p.blockPosition().equals(antes), "recusa não pode teleportar");
			helper.assertValueEqual(Moralidade.get(p), moral, "recusar não reduz moralidade");
			helper.assertValueEqual(Estados.get(p), NO_UMBRAL_PERTURBADO, "recusa não muda o estado");
			helper.assertValueEqual(Caravana.recusas(p), 1, "recusa registrada");
			// Partida e volta no ciclo seguinte (sem perseguição)
			Caravana.definirPresenca(level, 20);
			Caravana.segundo(level, List.of(p));
			helper.assertFalse(Caravana.presente(level), "a caravana partiu");
			helper.assertValueEqual(Caravana.restante(level), (long) Caravana.CICLO, "volta no próximo ciclo");
			// Reaceitação: embarca com transição e chega ao destino (aqui, ponto de teste) em tratamento
			Caravana.definirPresenca(level, Caravana.PERMANENCIA);
			helper.assertTrue(Caravana.embarcar(p), "deveria embarcar");
			helper.assertFalse(Caravana.embarcar(p), "embarque duplicado");
			helper.assertValueEqual(Estados.get(p), EM_RESGATE, "embarcado como assistido");
			BlockPos destino = helper.absolutePos(new BlockPos(3, 1, 3));
			// Chão firme no destino: o teleporte agora passa pelo TeleporteSeguro, que nunca deixa ninguém no ar.
			helper.getLevel().setBlockAndUpdate(destino.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
			helper.getLevel().setBlockAndUpdate(destino, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
			helper.getLevel().setBlockAndUpdate(destino.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
			Caravana.DESTINO_TESTE = destino;
			Caravana.concluirEmbarque(p); // também é o caminho da reconexão no meio da transição
			helper.assertTrue(p.blockPosition().equals(destino), "chegou ao destino: " + p.blockPosition());
			helper.assertValueEqual(Estados.get(p), EM_TRATAMENTO, "acolhido em tratamento");
			helper.assertTrue(Moralidade.get(p) >= moral, "moralidade preservada");
		} finally {
			Caravana.DESTINO_TESTE = null;
			Caravana.definirPresenca(level, 0);
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- P3, P4, R7: sem softlock

	private static void semSoftlock(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		// P4: de qualquer ponto do Vale há trilha até o Mirante em ≤ 400 blocos
		LayoutVale l = LayoutVale.planejar(12345L);
		for (int i = 0; i < 200; i++) {
			double ang = i * 0.7, r = (i % 10) / 10.0;
			double x = l.cx() + Math.cos(ang) * l.a() * r, z = l.cz() + Math.sin(ang) * l.b() * r;
			helper.assertTrue(l.trilhaAteMirante(x, z) <= 400, "ponto sem saída próxima: " + x + "," + z);
		}
		// P3: detecção de "preso fisicamente" (caixa de pedra no alto do próprio teste)
		BlockPos pes = helper.absolutePos(new BlockPos(2, 150, 2));
		for (int dx = -1; dx <= 1; dx++)
			for (int dz = -1; dz <= 1; dz++)
				for (int dy = -1; dy <= 2; dy++)
					if (dx != 0 || dz != 0 || dy == -1 || dy == 2)
						level.setBlock(pes.offset(dx, dy, dz), Blocks.STONE.defaultBlockState(), 2);
		helper.assertTrue(ValeSombras.cercado(level, pes), "cercado deveria ser detectado");
		level.setBlock(pes.east(), Blocks.AIR.defaultBlockState(), 2);
		level.setBlock(pes.east().above(), Blocks.AIR.defaultBlockState(), 2);
		helper.assertFalse(ValeSombras.cercado(level, pes), "com passagem não está cercado");
		// R7: "Prefiro não ir" não pune
		ServerPlayer p = jogador(helper);
		try {
			Moralidade.set(p, 40);
			Perturbacao.set(p, 30);
			ValeSombras.responderAviso(p, 1);
			helper.assertValueEqual(Moralidade.get(p), 40, "prefiro não ir não muda a moralidade");
			helper.assertValueEqual(Perturbacao.get(p), 30, "prefiro não ir não muda a perturbação");
			helper.assertFalse(ValeSombras.podeDescer(p), "sem aviso lido não desce");
			// Alta: os caminhos sem moralidade existem sempre
			helper.assertTrue(Hospital.opcoesAlta(0, 0, 100).size() >= 2, "sempre há saída do hospital");
		} finally {
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++)
					for (int dy = -1; dy <= 2; dy++)
						level.setBlock(pes.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- C1, E1, E4: aviso e textos

	private static void aviso(GameTestHelper helper) {
		String aviso = String.join(" ", TextosVale.AVISO);
		for (String s : List.of("188", "24 horas", "de graça", "chat", "192", "CVV", "cvv.org.br"))
			helper.assertTrue(aviso.contains(s), "aviso sem '" + s + "'");
		String cuidado = String.join(" ", TextosVale.CUIDADO);
		for (String s : List.of("188", "24 horas", "gratuita", "chat", "192"))
			helper.assertTrue(cuidado.contains(s), "diário sem '" + s + "'");
		helper.assertTrue(TextosVale.CVV_CURTO.contains("188") && TextosVale.CVV_CURTO.contains("192"), "linha curta do CVV");
		helper.assertValueEqual(TextosVale.PAINEL.length, 4, "painel com 4 blocos");
		helper.assertValueEqual(TextosVale.PAINEL_COLONIA.length, 4, "painel da Colônia com 4 blocos");
		String painel = String.join(" ", TextosVale.PAINEL[1]) + String.join(" ", TextosVale.PAINEL[2]);
		helper.assertTrue(painel.contains("Nesta obra") && painel.contains("q. 957") && painel.contains("ninguém pode afirmar"), "painel: relato da obra, LE 957, sem regra universal");
		for (String t : TextosVale.todos()) {
			String m = t.toLowerCase();
			for (String proibido : TextosVale.PROIBIDOS)
				helper.assertFalse(m.contains(proibido), "termo proibido '" + proibido + "' em: " + t);
			// "suicida" só no título da obra, no nome próprio da região (o mesmo da obra) ou em "por suicídio";
			// nunca para qualificar o jogador ou alguém.
			String resto = m.replace("memórias de um suicida", "").replace("vale dos suicidas", "").replace("por suicídio", "");
			helper.assertFalse(resto.contains("suicid"), "'suicida' fora da referência bibliográfica / nome da região: " + t);
		}
		ServerPlayer p = jogador(helper);
		try {
			ConfigUmbral2.valeHabilitado(true, false);
			ValeSombras.ocultar(p, false);
			helper.assertFalse(ValeSombras.podeDescer(p), "aviso obrigatório na primeira entrada");
			ValeSombras.responderAviso(p, 0);
			helper.assertTrue(ValeSombras.avisoVisto(p) && ValeSombras.podeDescer(p), "Continuar libera a descida");
		} finally {
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- C7, C8: opção desabilita

	private static void desabilita(GameTestHelper helper) {
		ServerPlayer p = jogador(helper);
		ServerLevel level = helper.getLevel();
		LayoutVale l = LayoutVale.planejar(777L);
		try {
			ValeSombras.responderAviso(p, 0);
			ConfigUmbral2.valeHabilitado(false, false);
			helper.assertFalse(ValeSombras.podeDescer(p), "servidor desabilitou: não desce");
			helper.assertValueEqual(Regioes.regiaoEm(l, l.cx(), l.cz(), false), Regiao.CHARCOS, "Vale desativado vira Umbral comum");
			Caravana.definirPresenca(level, Caravana.PERMANENCIA);
			helper.assertFalse(Caravana.podeEmbarcar(p), "sem caravana do Vale desativado");
			helper.assertFalse(Caravana.embarcar(p), "embarque recusado com o Vale desativado");
			ValeSombras.convidar(p);
			helper.assertValueEqual(ValeSombras.missao(p), ValeSombras.MISSAO_NENHUMA, "missão não oferecida");
			ConfigUmbral2.valeHabilitado(true, false);
			helper.assertTrue(ValeSombras.podeDescer(p), "reabilitado");
			// opção do jogador (cliente): ocultar
			ValeSombras.responderAviso(p, 2);
			helper.assertTrue(ValeSombras.oculto(p) && !ValeSombras.podeDescer(p), "ocultar bloqueia a descida para este jogador");
			helper.assertFalse(Caravana.podeEmbarcar(p), "oculto: caravana não é oferecida");
			ValeSombras.ocultar(p, false);
			helper.assertTrue(ValeSombras.podeDescer(p), "mostrar de novo");
			helper.assertFalse(ValeSombras.podeDescer(true, true, true), "regra pura: oculto");
			helper.assertFalse(ValeSombras.podeDescer(false, false, true), "regra pura: desabilitado");
		} finally {
			ConfigUmbral2.valeHabilitado(true, false);
			Caravana.definirPresenca(level, 0);
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- G1: regiões e risco

	private static void regioes(GameTestHelper helper) {
		LayoutVale a = LayoutVale.planejar(42L), b = LayoutVale.planejar(42L);
		helper.assertTrue(a.equals(b), "layout determinístico pela seed");
		double d = Math.sqrt((double) a.cx() * a.cx() + (double) a.cz() * a.cz());
		helper.assertTrue(d >= 600 && d <= 1100, "Vale na faixa 3: " + d);
		helper.assertValueEqual(Regioes.regiaoEm(a, 0, 0, true), Regiao.CAMPOS, "origem: Campos de Chegada");
		helper.assertValueEqual(Regioes.regiaoEm(a, 300, -300, true), Regiao.CHARCOS, "Umbral comum");
		helper.assertValueEqual(Regioes.regiaoEm(a, a.cx(), a.cz(), true), Regiao.VALE, "centro: Vale");
		BlockPos meioDesf = a.ponto(0, -(a.b() + a.corredor() / 2.0), 0);
		helper.assertValueEqual(Regioes.regiaoEm(a, meioDesf.getX() + 0.5, meioDesf.getZ() + 0.5, true), Regiao.DESFILADEIRO, "corredor de entrada: Desfiladeiro");
		helper.assertValueEqual(Regioes.regiaoEm(a, a.mirante().getX(), a.mirante().getZ(), true), Regiao.MIRANTE, "Mirante");
		helper.assertValueEqual(Regioes.regiaoEm(a, a.hospital().getX(), a.hospital().getZ(), true), Regiao.COLONIA, "Colônia");
		helper.assertFalse(a.dentroDoVale(a.hospital().getX(), a.hospital().getZ()), "Colônia fora do Vale");
		helper.assertTrue(a.distanciaMirante(a.cx(), a.cz()) <= Regiao.VALE.distAuxilioMax, "Mirante perto do centro");
		// risco: moralidade não entra; companhia reduz
		helper.assertValueEqual(Regioes.risco(Regiao.VALE, 0, 0, 0, false), 4, "risco base do Vale");
		helper.assertValueEqual(Regioes.risco(Regiao.VALE, 60, 80, 500, false), 5, "risco limitado a 5");
		helper.assertValueEqual(Regioes.risco(Regiao.VALE, 0, 0, 0, true), 3, "acompanhado reduz o risco");
		helper.assertValueEqual(Regioes.risco(Regiao.COLONIA, 90, 90, 0, false), 2, "Colônia é amparo (risco 0 + estado)");
		for (Regiao r : Regiao.values())
			helper.assertTrue(r.fonte.startsWith("["), "região sem classificação de fonte: " + r);
		helper.succeed();
	}

	// ---------------------------------------------------------------- Construção incremental e retomável (miniatura)

	private static void valeIncremental(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos base = helper.absolutePos(new BlockPos(0, 150, 0));
		LayoutVale mini = LayoutVale.miniatura(base.getX(), base.getZ(), base.getY());
		int raio = 30;
		// Ver AreaTeste: setChunkForced(false) soltava o chunk de testes vizinhos ainda não iniciados e travava a bateria.
		List<ChunkPos> chunks = AreaTeste.carregar(level, base.getX() - raio, base.getZ() - raio, base.getX() + raio, base.getZ() + raio);
		String obra = "teste_vale_mini";
		ObrasUmbral2.reiniciar(level, obra);
		List<ObrasUmbral2.Op> plano = PlanoVale.plano(mini);
		ObrasUmbral2.iniciar(level, obra, plano);
		ObrasUmbral2.processar(level, obra, 200);
		helper.assertFalse(ObrasUmbral2.concluida(level, obra), "não pode construir tudo num tick");
		helper.assertTrue(ObrasUmbral2.progresso(level, obra) > 0, "deveria ter começado");
		// simula reinício: o plano em memória some e é refeito (determinístico); o progresso vem do Level
		long meio = ObrasUmbral2.progresso(level, obra);
		ObrasUmbral2.esquecer(level, obra);
		helper.assertValueEqual(ObrasUmbral2.processar(level, obra, 200), 0, "sem plano em memória não age");
		ObrasUmbral2.iniciar(level, obra, PlanoVale.plano(mini));
		helper.assertValueEqual(ObrasUmbral2.progresso(level, obra), meio, "progresso retomado do Level");
		// Plano real: tem bioma próprio, Mirante com farol e custo razoável; Colônia com 10 leitos, lareira, banho, caldo
		List<ObrasUmbral2.Op> real = PlanoVale.plano(LayoutVale.planejar(99L));
		helper.assertTrue(real.stream().anyMatch(o -> o.tipo() == ObrasUmbral2.Tipo.BIOMA), "Vale aplica o bioma umbral_vale");
		long custo = real.stream().mapToLong(ObrasUmbral2.Op::custo).sum();
		helper.assertTrue(custo < 400_000, "custo do Vale razoável: " + custo);
		List<ObrasUmbral2.Op> hosp = PlanoHospital.plano(LayoutVale.planejar(99L));
		long leitos = hosp.stream().filter(o -> o.estado() != null && o.estado().getBlock() instanceof BedBlock && o.estado().getValue(BedBlock.PART) == BedPart.HEAD).count();
		helper.assertValueEqual(leitos, 10L, "enfermaria de dez leitos");
		for (var bloco : List.of(Blocks.CAMPFIRE, Blocks.WATER_CAULDRON, Blocks.BARREL, Blocks.LILY_OF_THE_VALLEY, Blocks.ROSE_BUSH))
			helper.assertTrue(hosp.stream().anyMatch(o -> o.estado() != null && o.estado().is(bloco)), "Colônia sem " + bloco);
		helper.succeedWhen(() -> {
			ObrasUmbral2.processar(level, obra, 4000);
			helper.assertTrue(ObrasUmbral2.concluida(level, obra), "obra não concluída");
			helper.assertTrue(level.getBlockState(new BlockPos(mini.cx(), mini.fundo(), mini.cz())).isAir(), "fundo escavado");
			helper.assertFalse(level.getBlockState(new BlockPos(mini.cx(), mini.fundo() - 1, mini.cz())).isAir(), "chão do vale");
			helper.assertTrue(level.getBlockState(mini.mirante().above(6)).is(Blocks.SEA_LANTERN), "farol do Mirante");
			helper.assertTrue(level.getBlockState(PlanoVale.painelEntrada(mini)).is(Blocks.LECTERN), "painel de estudo na entrada");
			AreaTeste.soltar(level, chunks);
		});
	}
}
