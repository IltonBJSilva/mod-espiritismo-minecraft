package net.mcreator.modespiritismominecraft.espiritismo.mediunidade.teste;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.npc.NpcApi;
import net.mcreator.modespiritismominecraft.espiritismo.npc.Espiritos;
import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.client.ConfigMediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.RegistroMediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.PerfilMediunico;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.EventosMediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Aparencia;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Natureza;
import net.mcreator.modespiritismominecraft.espiritismo.estado.FaixaCondicao;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.estado.CondicaoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.RegistroDimensao;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.EnumSet;
import java.util.function.Consumer;

import static net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual.*;

/** GameTests das áreas "estado" (V3 §4) e "mediunidade" (V3 §5, §6, §8, §9, §18). Só com o GameTest habilitado. */
@EventBusSubscriber
public final class TestesMediunidade {
	private static final Identifier ESTRUTURA_VAZIA = Identifier.withDefaultNamespace("empty");

	private record Teste(int maxTicks, Consumer<GameTestHelper> funcao) {
	}

	private static final Map<String, Teste> TESTES = new LinkedHashMap<>();

	static {
		TESTES.put("med_estados_por_faixa", new Teste(20, TestesMediunidade::faixas));
		TESTES.put("med_nosso_lar_exige_amparo", new Teste(40, TestesMediunidade::nossoLarAmparo));
		TESTES.put("med_natureza_sem_vazamento", new Teste(20, TestesMediunidade::natureza));
		TESTES.put("med_percepcao_por_faculdade", new Teste(20, TestesMediunidade::percepcaoPura));
		TESTES.put("med_percepcao_individual_entidade", new Teste(40, TestesMediunidade::percepcaoEntidade));
		TESTES.put("med_perfil_sem_reroll", new Teste(40, TestesMediunidade::perfil));
		TESTES.put("med_faculdade_sobrevive_estado", new Teste(40, TestesMediunidade::persiste));
		TESTES.put("med_sincroniza_so_com_dono", new Teste(40, TestesMediunidade::sincronia));
		TESTES.put("med_aparencia_por_estado", new Teste(40, TestesMediunidade::aparencia));
		TESTES.put("med_nomes_npc_regra", new Teste(20, TestesMediunidade::nomes));
		TESTES.put("med_socorrista_distancia_respeitosa", new Teste(500, TestesMediunidade::proximidade));
	}

	private TestesMediunidade() {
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
		Holder<TestEnvironmentDefinition<?>> ambiente = event.registerEnvironment(id("med_padrao"));
		TESTES.forEach((nome, t) -> net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.registrar(event, id(nome), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(nome)),
				new TestData<>(ambiente, ESTRUTURA_VAZIA, t.maxTicks(), 0, true))));
	}

	@SuppressWarnings("deprecation")
	private static ServerPlayer jogador(GameTestHelper helper, int x, int z) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		BlockPos b = helper.absolutePos(new BlockPos(x, 1, z));
		p.snapTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, 0F, 0F);
		return p;
	}

	private static Player sobrevivencia(GameTestHelper helper, int x, int z) {
		Player p = helper.makeMockPlayer(GameType.SURVIVAL);
		Vec3 abs = helper.absoluteVec(new Vec3(x + 0.5, 1, z + 0.5));
		p.setPos(abs.x, abs.y, abs.z);
		return p;
	}

	private static void remover(GameTestHelper helper, ServerPlayer p) {
		helper.getLevel().getServer().getPlayerList().remove(p);
	}

	// ---------------------------------------------------------------- §4 Estados

	private static void faixas(GameTestHelper helper) {
		helper.assertValueEqual(CondicaoEspiritual.faixa(EM_NOSSO_LAR, 85, 0), FaixaCondicao.AUTONOMIA, "moral alta, mente clara");
		helper.assertValueEqual(CondicaoEspiritual.faixa(EM_NOSSO_LAR, 45, 10), FaixaCondicao.AUTONOMIA_COM_CAUTELA, "moral intermediária");
		helper.assertValueEqual(CondicaoEspiritual.faixa(EM_NOSSO_LAR, 70, 35), FaixaCondicao.PERTURBACAO_PASSAGEIRA, "perturbação passageira");
		helper.assertValueEqual(CondicaoEspiritual.faixa(NO_UMBRAL_ORIENTADO, 25, 10), FaixaCondicao.DEMANDA_ACOLHIMENTO, "moral baixa pede acolhimento");
		helper.assertValueEqual(CondicaoEspiritual.faixa(EM_NOSSO_LAR, 70, 55), FaixaCondicao.DEMANDA_ACOLHIMENTO, "perturbação alta pede acolhimento");
		helper.assertValueEqual(CondicaoEspiritual.faixa(NO_UMBRAL_PERTURBADO, 10, 40), FaixaCondicao.FORTE_DESORIENTACAO, "forte desorientação");
		helper.assertValueEqual(CondicaoEspiritual.faixa(EM_NOSSO_LAR, 90, 80), FaixaCondicao.FORTE_DESORIENTACAO, "perturbação forte, mesmo com moral alta");
		// Saída de Nosso Lar por faixa (§4.4)
		helper.assertValueEqual(FaixaCondicao.AUTONOMIA.regraSaida(), FaixaCondicao.RegraSaida.LIVRE, "saída livre");
		helper.assertValueEqual(FaixaCondicao.AUTONOMIA_COM_CAUTELA.regraSaida(), FaixaCondicao.RegraSaida.AVISAR_E_OFERECER_ACOMPANHAMENTO, "intermediária: aviso e acompanhamento");
		helper.assertValueEqual(FaixaCondicao.FORTE_DESORIENTACAO.regraSaida(), FaixaCondicao.RegraSaida.SO_ACOMPANHADO, "desorientado: só acompanhado");
		// Entrada autônoma (§4.3)
		helper.assertFalse(CondicaoEspiritual.calcular(NO_UMBRAL_ORIENTADO, 10, 0, 0).entradaAutonomaNossoLar(), "moral baixa não entra sozinho");
		helper.assertTrue(CondicaoEspiritual.calcular(NO_UMBRAL_ORIENTADO, 70, 5, 0).entradaAutonomaNossoLar(), "autonomia entra");
		helper.assertFalse(CondicaoEspiritual.calcular(ENCARNADO_ESTAVEL, 95, 0, 0).entradaAutonomaNossoLar(), "encarnado não entra sozinho");
		// Amparo
		helper.assertValueEqual(CondicaoEspiritual.calcular(NO_UMBRAL_PERTURBADO, 20, 60, 2).amparo(), CondicaoEspiritual.Amparo.OFERECIDO, "oferta de resgate");
		helper.assertValueEqual(CondicaoEspiritual.calcular(EM_TRATAMENTO, 20, 10, 0).amparo(), CondicaoEspiritual.Amparo.EM_ATENDIMENTO, "em atendimento");
		// Nenhum estado sem saída; toda faixa tem orientação acolhedora
		for (EstadoEspiritual e : EstadoEspiritual.values())
			helper.assertFalse(Estados.proximos(e).isEmpty(), "estado sem saída: " + e);
		for (FaixaCondicao f : FaixaCondicao.values())
			helper.assertFalse(f.orientacao.isBlank(), "faixa sem orientação: " + f);
		helper.succeed();
	}

	private static void nossoLarAmparo(GameTestHelper helper) {
		ServerPlayer p = jogador(helper, 1, 1);
		try {
			Moralidade.set(p, 10);
			p.setData(RegistroDimensao.PERTURBACAO, 0);
			Estados.forcar(p, NO_UMBRAL_ORIENTADO, "teste");
			helper.assertFalse(Estados.transicionar(p, EM_NOSSO_LAR, "tentativa sozinho"), "moral baixa não pode entrar sozinho em Nosso Lar");
			helper.assertValueEqual(Estados.get(p), NO_UMBRAL_ORIENTADO, "estado não muda na recusa");
			helper.assertValueEqual(Estados.encaminharParaNossoLar(p, "teste"), EM_ACOLHIMENTO, "chega pelo acolhimento (sem beco sem saída)");
			// Recusa não elimina oportunidades futuras: do Umbral sempre há resgate/acolhimento.
			helper.assertTrue(Estados.proximos(NO_UMBRAL_PERTURBADO).contains(EM_RESGATE) && Estados.proximos(NO_UMBRAL_ORIENTADO).contains(EM_ACOLHIMENTO), "caminhos de amparo");
			Moralidade.set(p, 75);
			Estados.forcar(p, NO_UMBRAL_ORIENTADO, "teste");
			helper.assertTrue(Estados.transicionar(p, EM_NOSSO_LAR, "autonomia"), "com autonomia pode entrar");
			// Acolhimento → Nosso Lar continua livre (é o fluxo de amparo)
			Moralidade.set(p, 10);
			Estados.forcar(p, EM_ACOLHIMENTO, "teste");
			helper.assertTrue(Estados.transicionar(p, EM_NOSSO_LAR, "fim do acolhimento"), "fim do acolhimento leva a Nosso Lar");
		} finally {
			remover(helper, p);
		}
		helper.succeed();
	}

	private static void natureza(GameTestHelper helper) {
		helper.assertValueEqual(ENCARNADO_ESTAVEL.natureza(), Natureza.ENCARNADO, "encarnado");
		helper.assertValueEqual(ENCARNADO_PERTURBADO.natureza(), Natureza.ENCARNADO, "encarnado perturbado continua encarnado");
		helper.assertValueEqual(EM_VISITA_ASSISTIDA.natureza(), Natureza.DESDOBRADO, "sono = desdobramento");
		helper.assertValueEqual(DESENCARNANDO.natureza(), Natureza.EM_PASSAGEM, "passagem");
		helper.assertValueEqual(REENCARNANDO.natureza(), Natureza.EM_PASSAGEM, "passagem");
		helper.assertValueEqual(EM_TRATAMENTO.natureza(), Natureza.DESENCARNADO, "tratamento é desencarnado");
		helper.assertFalse(Natureza.ENCARNADO.noPlanoEspiritual() || Natureza.EM_PASSAGEM.noPlanoEspiritual(), "encarnado não vive o plano espiritual");
		// Desencarnado num lugar incoerente (Terra) não recebe efeitos do plano espiritual
		ServerPlayer p = jogador(helper, 1, 1);
		try {
			Estados.forcar(p, EM_NOSSO_LAR, "teste");
			helper.assertFalse(Estados.noPlanoEspiritual(p), "estado de Nosso Lar na Terra não vaza efeitos");
			Estados.forcar(p, EM_VISITA_ASSISTIDA, "teste");
			helper.assertTrue(Estados.noPlanoEspiritual(p), "desdobramento vive o plano espiritual");
		} finally {
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- §8 Percepção

	private static void percepcaoPura(GameTestHelper helper) {
		Set<Faculdade> nada = EnumSet.noneOf(Faculdade.class);
		helper.assertValueEqual(Mediunidade.percepcao(nada, 0, false, false, 3), Mediunidade.Percepcao.NENHUMA, "sem mediunidade não vê");
		helper.assertValueEqual(Mediunidade.percepcao(EnumSet.of(Faculdade.VIDENCIA), 0, false, false, 5), Mediunidade.Percepcao.VE, "vidência vê perto");
		helper.assertValueEqual(Mediunidade.percepcao(EnumSet.of(Faculdade.VIDENCIA), 0, false, false, 40), Mediunidade.Percepcao.NENHUMA, "vidência tem alcance");
		helper.assertTrue(Faculdade.VIDENCIA.alcance(100) > Faculdade.VIDENCIA.alcance(0), "desenvolvimento amplia o alcance");
		helper.assertValueEqual(Mediunidade.percepcao(EnumSet.of(Faculdade.AUDIENCIA), 0, false, false, 5), Mediunidade.Percepcao.OUVE, "audiência ouve, não vê");
		helper.assertValueEqual(Mediunidade.percepcao(EnumSet.of(Faculdade.INTUICAO), 0, false, false, 5), Mediunidade.Percepcao.PRESSENTE, "intuição pressente");
		helper.assertValueEqual(Mediunidade.percepcao(EnumSet.of(Faculdade.SENSIBILIDADE), 0, false, false, 5), Mediunidade.Percepcao.PRESSENTE, "sensibilidade pressente");
		helper.assertValueEqual(Mediunidade.percepcao(EnumSet.of(Faculdade.PSICOGRAFIA), 0, false, false, 5), Mediunidade.Percepcao.NENHUMA, "psicografia é contextual");
		helper.assertValueEqual(Mediunidade.percepcao(nada, 0, true, false, 5), Mediunidade.Percepcao.VE, "no plano espiritual todos veem");
		helper.assertValueEqual(Mediunidade.percepcao(nada, 0, false, true, 5), Mediunidade.Percepcao.VE, "manifestação ostensiva é vista por todos");
		helper.assertValueEqual(Mediunidade.percepcao(EnumSet.of(Faculdade.VIDENCIA, Faculdade.AUDIENCIA), 0, false, false, 14), Mediunidade.Percepcao.OUVE,
				"fora do alcance da vidência, a audiência ainda ouve");
		helper.succeed();
	}

	private static void percepcaoEntidade(GameTestHelper helper) {
		// makeMockPlayer = sobrevivência (o mock de ServerPlayer é sempre criativo, e o criativo vê tudo por conveniência)
		Player comum = sobrevivencia(helper, 1, 1);
		Player vidente = sobrevivencia(helper, 2, 1);
		{
			Estados.forcar(comum, ENCARNADO_ESTAVEL, "teste");
			Estados.forcar(vidente, ENCARNADO_ESTAVEL, "teste");
			Mediunidade.definirPerfil(vidente, PerfilMediunico.VIDENCIA, "teste", true);
			EspiritoEntity o = helper.spawn(NpcApi.OBSESSOR.get(), new Vec3(1.5, 2, 4.5));
			helper.assertFalse(Mediunidade.percebe(comum, o), "jogador sem mediunidade não vê o Espírito");
			helper.assertTrue(Mediunidade.percebe(vidente, o), "vidente vê o mesmo Espírito");
			helper.assertTrue(Mediunidade.percebe(comum, comum), "entidades comuns (o próprio jogador) são sempre vistas");
			var trabalhador = helper.spawn(NpcApi.DIRIGENTE.get(), new Vec3(3.5, 1, 1.5));
			helper.assertTrue(Mediunidade.percebe(comum, trabalhador), "encarnados (trabalhadores) são vistos por todos");
			o.definirManifesto(true);
			helper.assertTrue(Mediunidade.percebe(comum, o), "manifestação ostensiva");
			o.definirManifesto(false);
			// Desdobrado no sono: vive o plano espiritual e percebe
			Estados.forcar(comum, EM_VISITA_ASSISTIDA, "teste");
			helper.assertTrue(Mediunidade.percebe(comum, o), "no desdobramento, percebe");
			o.discard();
			trabalhador.discard();
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- §8.3 / §9 Perfil

	private static void perfil(GameTestHelper helper) {
		ServerPlayer p = jogador(helper, 1, 1);
		try {
			helper.assertFalse(Mediunidade.perfilDefinido(p), "começa sem perfil");
			helper.assertTrue(Mediunidade.faculdades(p).isEmpty(), "sem faculdades antes do perfil");
			Mediunidade.escolherPerfil(p, PerfilMediunico.AUDIENCIA.ordinal());
			helper.assertValueEqual(Mediunidade.perfil(p), PerfilMediunico.AUDIENCIA, "perfil escolhido");
			helper.assertTrue(Mediunidade.tem(p, Faculdade.AUDIENCIA), "faculdade do perfil");
			Mediunidade.escolherPerfil(p, PerfilMediunico.VIDENCIA.ordinal());
			helper.assertValueEqual(Mediunidade.perfil(p), PerfilMediunico.AUDIENCIA, "sem reroll: a segunda escolha é recusada");
			helper.assertFalse(Mediunidade.tem(p, Faculdade.VIDENCIA), "não ganhou vidência no reroll");
		} finally {
			remover(helper, p);
		}
		// Sorteio determinístico e distribuição (a maioria sem mediunidade ostensiva)
		helper.assertValueEqual(PerfilMediunico.sortear(1857L), PerfilMediunico.sortear(1857L), "sorteio determinístico");
		int sem = 0;
		for (long s = 0; s < 2000; s++)
			if (PerfilMediunico.sortear(s * 7919L) == PerfilMediunico.SEM_OSTENSIVA)
				sem++;
		helper.assertTrue(sem > 800 && sem < 1200, "≈50% sem mediunidade ostensiva (" + sem + "/2000)");
		int soma = 0;
		for (PerfilMediunico pm : PerfilMediunico.values())
			soma += pm.peso;
		helper.assertValueEqual(soma, 100, "pesos somam 100");
		helper.succeed();
	}

	private static void persiste(GameTestHelper helper) {
		ServerPlayer p = jogador(helper, 1, 1);
		try {
			Mediunidade.definirPerfil(p, PerfilMediunico.INTUITIVO, "teste", true);
			Estados.forcar(p, ENCARNADO_ESTAVEL, "teste");
			Estados.transicionar(p, DESENCARNANDO, "t");
			Estados.transicionar(p, RECEM_DESENCARNADO, "t");
			Estados.forcar(p, PRONTO_PARA_REENCARNAR, "t");
			Estados.transicionar(p, REENCARNANDO, "t");
			Estados.transicionar(p, ENCARNADO_ESTAVEL, "t");
			helper.assertTrue(Mediunidade.tem(p, Faculdade.INTUICAO) && Mediunidade.tem(p, Faculdade.SENSIBILIDADE), "faculdade sobrevive a morte/reencarnação");
			helper.assertValueEqual(Mediunidade.perfil(p), PerfilMediunico.INTUITIVO, "perfil sobrevive");
			// Mediunidade não depende da moral
			Moralidade.set(p, 5);
			helper.assertTrue(Mediunidade.tem(p, Faculdade.INTUICAO), "moral baixa não apaga a faculdade");
			// Desenvolvimento com teto diário
			int ganho = Mediunidade.desenvolver(p, 50);
			helper.assertValueEqual(ganho, Mediunidade.TETO_DESENVOLVIMENTO_DIA, "teto diário de desenvolvimento");
			// Faculdade concedida narrativamente sobrevive à troca administrativa de perfil
			Mediunidade.conceder(p, Faculdade.PSICOFONIA);
			Mediunidade.definirPerfil(p, PerfilMediunico.VIDENCIA, "admin", true);
			helper.assertTrue(Mediunidade.tem(p, Faculdade.PSICOFONIA) && Mediunidade.tem(p, Faculdade.VIDENCIA) && !Mediunidade.tem(p, Faculdade.INTUICAO), "troca de perfil preserva conquistas");
		} finally {
			remover(helper, p);
		}
		helper.succeed();
	}

	private static void sincronia(GameTestHelper helper) {
		ServerPlayer a = jogador(helper, 1, 1);
		ServerPlayer b = jogador(helper, 2, 1);
		try {
			helper.assertTrue(RegistroMediunidade.soDono(a, a), "faculdades vão para o dono");
			helper.assertFalse(RegistroMediunidade.soDono(a, b), "faculdades NÃO vão para outros jogadores");
			helper.assertTrue(RegistroMediunidade.paraTodos(a, b), "aparência vai para quem vê o jogador");
			helper.assertTrue(NetworkRegistry.getCodec(RegistroMediunidade.EscolherPerfil.TYPE.id(), ConnectionProtocol.PLAY, PacketFlow.SERVERBOUND) != null, "payload escolher perfil");
			helper.assertTrue(NetworkRegistry.getCodec(RegistroMediunidade.AbrirPerfil.TYPE.id(), ConnectionProtocol.PLAY, PacketFlow.CLIENTBOUND) != null, "payload abrir perfil");
		} finally {
			remover(helper, a);
			remover(helper, b);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- §5 Aparência

	private static void aparencia(GameTestHelper helper) {
		helper.assertValueEqual(Aparencia.de(ENCARNADO_ESTAVEL, 90, 0), Aparencia.NORMAL, "encarnado: normal");
		helper.assertValueEqual(Aparencia.de(ENCARNADO_PERTURBADO, 5, 80), Aparencia.NORMAL, "encarnado perturbado: ainda normal");
		helper.assertValueEqual(Aparencia.de(NO_UMBRAL_PERTURBADO, 20, 60), Aparencia.PERTURBADO, "desencarnado perturbado: acinzentado");
		helper.assertValueEqual(Aparencia.de(EM_TRATAMENTO, 20, 10), Aparencia.EM_TRATAMENTO, "tratamento");
		helper.assertValueEqual(Aparencia.de(NO_UMBRAL_ORIENTADO, 40, 10), Aparencia.EM_RECUPERACAO, "recuperação");
		helper.assertValueEqual(Aparencia.de(EM_NOSSO_LAR, 65, 5), Aparencia.SERENO, "sereno");
		helper.assertValueEqual(Aparencia.de(EM_NOSSO_LAR, 90, 0), Aparencia.ELEVADO, "elevado");
		helper.assertValueEqual(Aparencia.de(EM_NOSSO_LAR, 90, 60), Aparencia.PERTURBADO, "perturbação forte prevalece");
		helper.assertValueEqual(Aparencia.de(REENCARNANDO, 90, 0), Aparencia.NORMAL, "reencarnando volta ao normal");
		for (Aparencia a : Aparencia.values()) {
			helper.assertTrue(a.veu <= 0.5F && a.brilho <= 0.25F, "efeitos limitados: " + a);
			helper.assertFalse(a.veu > 0 && a.brilho > 0, "véu e brilho não se somam: " + a);
		}
		helper.assertTrue(Aparencia.PERTURBADO.veu > 0 && Aparencia.PERTURBADO.brilho == 0, "cinza só no estado de perturbação");
		helper.assertTrue(Aparencia.ELEVADO.brilho > 0 && Aparencia.ELEVADO.veu == 0, "luz só no estado elevado");
		// No jogador: calculado no servidor; volta ao normal sem resíduos
		ServerPlayer p = jogador(helper, 1, 1);
		try {
			Moralidade.set(p, 20);
			p.setData(RegistroDimensao.PERTURBACAO, 70);
			Estados.forcar(p, NO_UMBRAL_PERTURBADO, "teste");
			helper.assertValueEqual(EventosMediunidade.atualizarAparencia(p), Aparencia.PERTURBADO, "aparência perturbada aplicada");
			helper.assertValueEqual(Mediunidade.aparencia(p), Aparencia.PERTURBADO, "attachment sincronizável");
			p.setData(RegistroDimensao.PERTURBACAO, 0);
			Estados.forcar(p, ENCARNADO_ESTAVEL, "teste");
			EventosMediunidade.atualizarAparencia(p);
			helper.assertValueEqual(p.getData(RegistroMediunidade.APARENCIA), 0, "retorno ao normal sem resíduos");
		} finally {
			remover(helper, p);
		}
		helper.succeed();
	}

	// ---------------------------------------------------------------- §18 Nomes

	private static void nomes(GameTestHelper helper) {
		helper.assertTrue(ConfigMediunidade.mostrarNome(ConfigMediunidade.Nomes.IMPORTANTES, true, 10 * 10, 24), "importante perto: mostra");
		helper.assertFalse(ConfigMediunidade.mostrarNome(ConfigMediunidade.Nomes.IMPORTANTES, false, 10 * 10, 24), "comum oculto no modo importantes");
		helper.assertTrue(ConfigMediunidade.mostrarNome(ConfigMediunidade.Nomes.TODOS, false, 10 * 10, 24), "comum no modo todos");
		helper.assertFalse(ConfigMediunidade.mostrarNome(ConfigMediunidade.Nomes.TODOS, true, 30 * 30, 24), "longe: oculto");
		helper.assertFalse(ConfigMediunidade.mostrarNome(ConfigMediunidade.Nomes.NENHUM, true, 1, 24), "modo nenhum");
		helper.succeed();
	}

	// ---------------------------------------------------------------- §6 Proximidade respeitosa

	private static void proximidade(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		for (int x = -2; x <= 12; x++)
			for (int z = -2; z <= 4; z++)
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE.defaultBlockState());
		// A área do teste não fica com entidades ativas por padrão: sem isto o socorrista nunca chega a "viver" um tick.
		BlockPos a = helper.absolutePos(new BlockPos(-2, 0, -2)), b = helper.absolutePos(new BlockPos(12, 0, 4));
		var area = net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.carregar(level, a.getX(), a.getZ(), b.getX(), b.getZ());
		quandoAtiva(helper, level, area, 0, () -> proximidadeComAreaAtiva(helper, level, area));
	}

	private static void quandoAtiva(GameTestHelper helper, ServerLevel level, java.util.List<net.minecraft.world.level.ChunkPos> area, int tentativa, Runnable corpo) {
		if (area.stream().allMatch(c -> level.isPositionEntityTicking(c.getMiddleBlockPosition(level.getSeaLevel()))) || tentativa >= 200) {
			corpo.run();
			return;
		}
		helper.runAfterDelay(1, () -> quandoAtiva(helper, level, area, tentativa + 1, corpo));
	}

	private static void proximidadeComAreaAtiva(GameTestHelper helper, ServerLevel level, java.util.List<net.minecraft.world.level.ChunkPos> area) {
		ServerPlayer p = jogador(helper, 1, 1);
		Moralidade.set(p, 10);
		Estados.forcar(p, ENCARNADO_PERTURBADO, "teste"); // precisa de cuidado
		EspiritoEntity s = Espiritos.criar(level, EspiritoEntity.Tipo.SOCORRISTA, helper.absoluteVec(new Vec3(8.5, 1, 1.5)), null, -1);
		helper.assertTrue(s != null && !s.flutua(), "socorrista caminha (não flutua)");
		helper.runAfterDelay(140, () -> {
			try {
				double d = Math.sqrt(s.distanceToSqr(p));
				helper.assertTrue(d <= EspiritoEntity.DISTANCIA_RESPEITOSA + 2.0, "socorrista se aproximou de quem precisa (d=" + String.format("%.2f", d) + ", modo=" + s.modo() + ", ticks=" + s.tickCount
						+ ", ativo=" + level.isPositionEntityTicking(s.blockPosition()) + ")");
				helper.assertTrue(d >= EspiritoEntity.DISTANCIA_MINIMA - 0.4, "socorrista não gruda (d=" + String.format("%.2f", d) + ")");
				helper.assertTrue(s.getY() <= p.getY() + 1.0, "socorrista não paira acima da pessoa");
				helper.assertTrue(s.modo() == EspiritoEntity.Modo.ACOLHENDO || s.modo() == EspiritoEntity.Modo.OFERECENDO_AUXILIO || s.modo() == EspiritoEntity.Modo.CONVERSANDO,
						"modo de acolhimento: " + s.modo());
			} finally {
				s.discard();
				remover(helper, p);
				net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste.soltar(level, area);
			}
			helper.succeed();
		});
	}
}
