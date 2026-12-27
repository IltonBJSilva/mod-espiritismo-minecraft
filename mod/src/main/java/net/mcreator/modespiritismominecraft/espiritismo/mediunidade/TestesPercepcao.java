package net.mcreator.modespiritismominecraft.espiritismo.mediunidade;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.GameType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.teste.AreaTeste;
import net.mcreator.modespiritismominecraft.espiritismo.npc.Prece;
import net.mcreator.modespiritismominecraft.espiritismo.npc.NpcApi;
import net.mcreator.modespiritismominecraft.espiritismo.npc.Falas;
import net.mcreator.modespiritismominecraft.espiritismo.npc.Espiritos;
import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Mentoria;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.RegistroCidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.function.Consumer;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.EnumSet;
import java.util.ArrayList;

import static net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual.*;

/** GameTests de quem vê, ouve e sente Espíritos, e do que o servidor manda (ou não) a cada pessoa. */
@EventBusSubscriber
public final class TestesPercepcao {
	private static final Map<String, Consumer<GameTestHelper>> TESTES = new LinkedHashMap<>();
	static {
		TESTES.put("perc_cada_faculdade_em_cada_estado", TestesPercepcao::matriz);
		TESTES.put("perc_nada_chega_a_quem_nao_e_medium", TestesPercepcao::nada);
		TESTES.put("perc_um_tipo_nao_da_o_outro", TestesPercepcao::tipos);
		TESTES.put("perc_influencia_parece_ideia_propria", TestesPercepcao::influencia);
		TESTES.put("perc_prece_ajuda_sem_que_se_saiba", TestesPercepcao::prece);
		TESTES.put("perc_moradores_e_missoes", TestesPercepcao::moradores);
		TESTES.put("perc_escuta_em_silencio", TestesPercepcao::escuta);
	}

	private TestesPercepcao() {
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
		var amb = event.registerEnvironment(id("amb_percepcao"));
		TESTES.keySet().forEach(n -> AreaTeste.registrar(event, id(n),
				new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id(n)), new TestData<>(amb, Identifier.withDefaultNamespace("empty"), 200, 0, true))));
	}

	// ================================================================ Ajudantes

	/** Guarda tudo o que o servidor manda ao jogador. */
	private static final class Correio extends ServerGamePacketListenerImpl {
		final List<Packet<?>> chegou = new ArrayList<>();

		Correio(ServerPlayer p) {
			super(p.level().getServer(), p.connection.getConnection(), p, CommonListenerCookie.createInitial(p.getGameProfile(), false));
		}

		@Override
		public void send(Packet<?> pacote, io.netty.channel.@org.jspecify.annotations.Nullable ChannelFutureListener depois) { // toda forma de envio passa por aqui
			chegou.add(pacote);
		}

		<T> List<T> de(Class<T> tipo) {
			List<T> l = new ArrayList<>();
			for (Packet<?> x : chegou)
				if (x instanceof ClientboundBundlePacket b)
					b.subPackets().forEach(y -> {
						if (tipo.isInstance(y))
							l.add(tipo.cast(y));
					});
				else if (tipo.isInstance(x))
					l.add(tipo.cast(x));
			return l;
		}

		List<String> textos() {
			return de(ClientboundSystemChatPacket.class).stream().map(x -> x.content().getString()).toList();
		}
	}

	private static ServerPlayer jogador(GameTestHelper h, Faculdade... fs) {
		ServerPlayer p = h.makeMockServerPlayerInLevel();
		p.snapTo(h.absolutePos(new BlockPos(1, 1, 1)).getBottomCenter());
		Estados.forcar(p, ENCARNADO_ESTAVEL, "teste");
		faculdades(p, fs);
		new Correio(p);
		return p;
	}

	private static Correio correio(ServerPlayer p) {
		return (Correio) p.connection;
	}

	private static void faculdades(Player p, Faculdade... fs) {
		p.setData(RegistroMediunidade.FACULDADES, Faculdade.mascara(Set.of(fs)));
	}

	private static void sair(ServerPlayer p) {
		p.level().getServer().getPlayerList().remove(p);
	}

	private static EspiritoEntity espirito(GameTestHelper h, EspiritoEntity.Tipo t, Player alvo) {
		return Espiritos.criar(h.getLevel(), t, h.absoluteVec(new Vec3(4.5, 1, 1.5)), alvo, alvo == null ? -1 : 4000);
	}

	// ================================================================ Testes

	/** Cada faculdade × (ver, ouvir, sentir) × estado × modo de jogo, para os dois tipos de Espírito do mod. */
	private static void matriz(GameTestHelper h) {
		EspiritoEntity e = espirito(h, EspiritoEntity.Tipo.SOFREDOR, null);
		FiguraEntity f = new FiguraEntity(RegistroCidade.FIGURA.get(), h.getLevel());
		var viva = new FiguraEntity(RegistroCidade.FIGURA.get(), h.getLevel());
		ServerPlayer criativo = jogador(h);
		Player sobrevivencia = h.makeMockPlayer(GameType.SURVIVAL);
		try {
			f.espirito(true);
			f.setPos(e.position());
			viva.setPos(e.position());
			sobrevivencia.setPos(criativo.position());
			h.assertTrue(criativo.isCreative() && !sobrevivencia.isCreative(), "um de cada modo");
			List<Set<Faculdade>> casos = new ArrayList<>(List.of(EnumSet.noneOf(Faculdade.class), EnumSet.allOf(Faculdade.class)));
			for (Faculdade x : Faculdade.values())
				casos.add(EnumSet.of(x));
			for (Set<Faculdade> fs : casos)
				for (Player p : List.of(criativo, sobrevivencia))
					for (EstadoEspiritual s : List.of(ENCARNADO_ESTAVEL, ENCARNADO_PERTURBADO, EM_NOSSO_LAR, EM_VISITA_ASSISTIDA)) {
						p.setData(RegistroMediunidade.FACULDADES, Faculdade.mascara(fs));
						Estados.forcar(p, s, "teste");
						boolean la = s == EM_NOSSO_LAR || s == EM_VISITA_ASSISTIDA;
						for (Entity alvo : List.of(e, f)) {
							String caso = fs + " " + s + " " + (p == criativo ? "criativo" : "sobrevivência") + " " + alvo.getClass().getSimpleName();
							h.assertTrue(Mediunidade.ve(p, alvo) == (la || fs.contains(Faculdade.VIDENCIA)), "ver: " + caso);
							h.assertTrue(Mediunidade.ouve(p, alvo) == (la || fs.contains(Faculdade.AUDIENCIA)), "ouvir: " + caso);
							h.assertTrue(Mediunidade.sente(p, alvo) == (la || fs.contains(Faculdade.SENSIBILIDADE)), "sentir: " + caso);
							h.assertTrue(Mediunidade.percebe(p, alvo) == Mediunidade.ve(p, alvo), "percebe é ver: " + caso);
							if (p instanceof ServerPlayer sp)
								h.assertTrue(alvo.broadcastToPlayer(sp) == (la || fs.contains(Faculdade.VIDENCIA)), "envio ao cliente: " + caso);
						}
						h.assertTrue(Mediunidade.ve(p, viva) && Mediunidade.ouve(p, viva), "gente encarnada todos veem e ouvem");
					}
			// O alcance também vale, e a chave de teste começa desligada.
			faculdades(criativo, Faculdade.VIDENCIA);
			Estados.forcar(criativo, ENCARNADO_ESTAVEL, "teste");
			e.setPos(criativo.position().add(60, 0, 0));
			h.assertTrue(!Mediunidade.ve(criativo, e), "longe demais para ver");
			faculdades(criativo);
			h.assertTrue(!Mediunidade.verTodos(criativo) && !Mediunidade.ve(criativo, e), "chave desligada");
			criativo.setData(RegistroMediunidade.VER_TODOS, true);
			h.assertTrue(Mediunidade.ve(criativo, e) && e.broadcastToPlayer(criativo), "chave ligada");
			// Um jogador desencarnado na Terra também é Espírito para os outros.
			criativo.setData(RegistroMediunidade.VER_TODOS, false);
			Estados.forcar(sobrevivencia, EM_NOSSO_LAR, "teste");
			h.assertTrue(!Mediunidade.ve(criativo, sobrevivencia) && Mediunidade.ve(sobrevivencia, criativo), "jogador em Espírito");
		} finally {
			e.discard();
			sair(criativo);
		}
		h.succeed();
	}

	/** Tudo o que um Espírito faz ao lado de quem não é médium. Nada pode chegar: nem entidade, nem som, nem luz, nem texto. */
	private static void nada(GameTestHelper h) {
		List<Entity> criados = new ArrayList<>();
		ServerPlayer p = jogador(h);
		Set<Integer> ids = new HashSet<>();
		try {
			for (Faculdade[] fs : new Faculdade[][]{{}, {Faculdade.INTUICAO}, {Faculdade.PSICOGRAFIA}, {Faculdade.PSICOFONIA}}) {
				faculdades(p, fs);
				Moralidade.set(p, 20);
				correio(p).chegou.clear();
				for (EspiritoEntity.Tipo t : EspiritoEntity.Tipo.values()) {
					EspiritoEntity e = espirito(h, t, p);
					criados.add(e);
					ids.add(e.getId());
					for (String s : List.of("Estou aqui.", "Você me ouve?"))
						Falas.falarEspirito(p, e, t, s);
					Falas.falarEspirito(p, null, t, "Sem corpo à vista.");
					for (int k = 0; k < 330 && !e.isRemoved(); k++)
						e.tick();
					e.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1F, 1F);
					e.hurtServer(h.getLevel(), h.getLevel().damageSources().playerAttack(p), 4F);
					h.assertTrue(!e.canBeHitByProjectile() && !e.isPushable() && e.isIgnoringBlockTriggers() && e.dampensVibrations() && !e.blocksBuilding, "nada na matéria o denuncia");
					net.mcreator.modespiritismominecraft.espiritismo.som.Sons.conversa(e);
					Espiritos.aproximar(e, p);
					e.sumir(h.getLevel());
				}
				EspiritoEntity m = Espiritos.mentor(h.getLevel(), p, 0);
				criados.add(m);
				ids.add(m.getId());
				h.assertTrue(p.getActiveEffects().isEmpty(), "nenhum ícone: " + p.getActiveEffects());
				h.assertTrue(correio(p).textos().isEmpty(), "nenhum texto: " + correio(p).textos());
				h.assertTrue(correio(p).de(ClientboundLevelParticlesPacket.class).isEmpty(), "nenhuma partícula");
				h.assertTrue(correio(p).de(ClientboundSoundPacket.class).isEmpty(), "nenhum som");
			}
		} catch (RuntimeException | Error x) {
			criados.forEach(Entity::discard);
			sair(p);
			throw x;
		}
		// Com o mundo andando, o Espírito ao lado também não é enviado; para o vidente, é.
		EspiritoEntity fica = espirito(h, EspiritoEntity.Tipo.SOFREDOR, null);
		criados.add(fica);
		h.runAfterDelay(30, () -> {
			h.getLevel().getChunkSource().move(p);
			boolean antes = correio(p).de(ClientboundAddEntityPacket.class).stream().anyMatch(x -> x.getId() == fica.getId() || ids.contains(x.getId()));
			faculdades(p, Faculdade.VIDENCIA);
			h.getLevel().getChunkSource().move(p);
			boolean depois = correio(p).de(ClientboundAddEntityPacket.class).stream().anyMatch(x -> x.getId() == fica.getId());
			criados.forEach(Entity::discard);
			sair(p);
			h.assertTrue(!antes, "nem os dados do Espírito chegam");
			h.assertTrue(depois, "ao vidente chegam");
			h.succeed();
		});
	}

	private static void tipos(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		EspiritoEntity e = espirito(h, EspiritoEntity.Tipo.OBSESSOR, null);
		try {
			Map<Faculdade, boolean[]> espera = Map.of(Faculdade.VIDENCIA, new boolean[]{true, false}, Faculdade.AUDIENCIA, new boolean[]{false, true}, Faculdade.SENSIBILIDADE, new boolean[]{false, false});
			espera.forEach((f, x) -> {
				faculdades(p, f);
				correio(p).chegou.clear();
				Sinais.luz(e, net.minecraft.core.particles.ParticleTypes.SMOKE, 1, 0, 0, 0, 0);
				Sinais.som(e, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1F, 1F);
				Falas.falarEspirito(p, e, e.tipo(), "Segredo dito em voz alta.");
				String t = String.join(" | ", correio(p).textos());
				h.assertTrue(correio(p).de(ClientboundLevelParticlesPacket.class).isEmpty() != x[0], f + ": luz");
				h.assertTrue(correio(p).de(ClientboundSoundPacket.class).isEmpty() != x[1], f + ": som");
				h.assertTrue(t.contains("Segredo") == x[1], f + ": palavras: " + t);
				h.assertTrue(!t.contains(e.tipo().nome), f + " não sabe quem é: " + t);
				h.assertTrue(t.isEmpty() == (f == Faculdade.SENSIBILIDADE), f + ": " + t);
			});
			// O sensitivo tem só a impressão, sem nome nem lugar.
			String s = EventosMediunidade.impressao(e);
			for (EspiritoEntity.Tipo t : EspiritoEntity.Tipo.values())
				h.assertTrue(!s.toLowerCase().contains(t.nome.toLowerCase()), "a impressão não identifica");
			for (PerfilMediunico m : PerfilMediunico.values())
				h.assertTrue(!m.percebe.isBlank() && !m.naoPercebe.isBlank() && !m.referencia.isBlank() && m.faculdades().contains(Faculdade.VIDENCIA) == (m == PerfilMediunico.VIDENCIA), "perfil explicado: " + m);
		} finally {
			e.discard();
			sair(p);
		}
		h.succeed();
	}

	private static void influencia(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		try {
			correio(p).chegou.clear();
			Pensamentos.influenciar(p, Pensamentos.Rumo.MAU);
			h.assertTrue(correio(p).textos().isEmpty() && Pensamentos.inclinacao(p) == Pensamentos.Rumo.MAU, "a influência não mostra nada");
			// Sem Espírito nenhum, todos os rumos aparecem; com influência, só muda a chance.
			Map<Pensamentos.Rumo, Integer> sem = new LinkedHashMap<>(), com = new LinkedHashMap<>();
			for (int i = 0; i < 100; i++)
				for (int j = 0; j < 100; j++) {
					sem.merge(Pensamentos.rumo(Pensamentos.Rumo.COMUM, 50, 0, i, j), 1, Integer::sum);
					com.merge(Pensamentos.rumo(Pensamentos.Rumo.MAU, 50, 0, i, j), 1, Integer::sum);
				}
			h.assertTrue(sem.size() == 4 && com.size() == 4 && sem.get(Pensamentos.Rumo.MAU) < com.get(Pensamentos.Rumo.MAU), "chances: " + sem + " / " + com);
			for (int i = 0; i < 40; i++) {
				if (i % 2 == 0)
					Pensamentos.influenciar(p, i % 4 == 0 ? Pensamentos.Rumo.MAU : Pensamentos.Rumo.BOBO);
				correio(p).chegou.clear();
				String s = Pensamentos.pensar(p);
				var l = correio(p).de(ClientboundSystemChatPacket.class);
				h.assertTrue(l.size() == 1 && l.getFirst().overlay() && l.getFirst().content().equals(net.minecraft.network.chat.Component.literal(s).withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC)),
						"sempre o mesmo formato");
				h.assertTrue(!s.toLowerCase().matches(".*(espírito|você|presença|voz|inspira|intui).*"), "em primeira pessoa e sem denunciar: " + s);
			}
			// A pessoa é livre, e a escolha pesa.
			ate(p, Pensamentos.Rumo.MAU);
			Moralidade.set(p, 50);
			Moralidade.alterarEnergia(p, -1000);
			Moralidade.alterarEnergia(p, 50);
			int habito = Pensamentos.habito(p);
			Moralidade.alterar(p, -1, "teste");
			h.assertTrue(Moralidade.energia(p) == 40 && Pensamentos.habito(p) == Math.max(-6, habito - 1), "seguir o impulso ruim cansa");
			Moralidade.alterar(p, -1, "teste");
			h.assertTrue(Moralidade.energia(p) == 40, "uma vez por pensamento");
			ate(p, Pensamentos.Rumo.MAU);
			Moralidade.alterar(p, 1, "teste");
			h.assertTrue(Moralidade.energia(p) == 48, "resistir fortalece");
			// O mentor também não aparece para o encarnado.
			correio(p).chegou.clear();
			Moralidade.limparRecarga(p, "mentoria_pedido");
			h.assertTrue(Mentoria.consultar(p), "parar e refletir");
			String t = String.join(" ", correio(p).textos());
			h.assertTrue(!t.isBlank() && !t.toLowerCase().contains("mentor") && !t.contains("você"), "reflexão própria: " + t);
		} finally {
			sair(p);
		}
		h.succeed();
	}

	/** Pensa até o último impulso ter este rumo. */
	private static void ate(Player p, Pensamentos.Rumo r) {
		List<String> l = r == Pensamentos.Rumo.MAU ? Pensamentos.MAUS : Pensamentos.BONS;
		for (int i = 0; i < 500; i++) {
			Pensamentos.influenciar(p, r);
			if (l.contains(Pensamentos.pensar(p)))
				return;
		}
		throw new IllegalStateException("não veio " + r);
	}

	private static void prece(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		EspiritoEntity o = espirito(h, EspiritoEntity.Tipo.OBSESSOR, null);
		List<EspiritoEntity> depois = List.of();
		try {
			Moralidade.set(p, 60);
			correio(p).chegou.clear();
			int oculta = p.getData(Moralidade.CARIDADE_OCULTA);
			for (int i = 0; i < 3; i++) {
				h.assertTrue(o.isAlive(), "ainda precisa de tempo: " + i);
				o.proximaConversa(0);
				Espiritos.aproximar(o, p);
			}
			depois = h.getLevel().getEntitiesOfClass(EspiritoEntity.class, p.getBoundingBox().inflate(8), x -> x.tipo() == EspiritoEntity.Tipo.SOFREDOR);
			h.assertTrue(!o.isAlive() && depois.size() == 1 && depois.getFirst().emResgate(), "a prece de quem não vê também esclarece");
			h.assertTrue(correio(p).textos().isEmpty(), "e a pessoa não fica sabendo: " + correio(p).textos());
			h.assertTrue(Moralidade.get(p) == 65 && p.getData(Moralidade.CARIDADE_OCULTA) > oculta, "o bem conta, em silêncio");
			depois.forEach(Entity::discard);
			// A prece diz o mesmo com e sem Espírito por perto.
			List<List<String>> vezes = new ArrayList<>();
			for (int i = -1; i < 2; i++) { // a primeira prece só gasta os avisos que aparecem uma vez
				Entity z = i < 1 ? null : h.spawn(NpcApi.ESPIRITO_SOFREDOR.get(), new Vec3(4.5, 1, 1.5));
				Moralidade.limparRecarga(p, Prece.CHAVE_RECARGA);
				Moralidade.alterarEnergia(p, 1000);
				p.getData(Moralidade.RECARGAS).remove("pens_ultimo_ate");
				p.removeAllEffects();
				p.getData(Moralidade.RECARGAS).remove("rotina_ganho"); // a cota do dia não pode atrapalhar a comparação
				correio(p).chegou.clear();
				h.assertTrue(Prece.orar(p), "orou");
				if (i >= 0)
					vezes.add(correio(p).textos());
				if (z != null)
					z.discard();
			}
			h.assertTrue(vezes.get(0).equals(vezes.get(1)), "mesmas palavras: " + vezes);
		} finally {
			o.discard();
			depois.forEach(Entity::discard);
			sair(p);
		}
		h.succeed();
	}

	private static void moradores(GameTestHelper h) {
		ServerPlayer p = jogador(h);
		var t = h.spawn(NpcApi.DIRIGENTE.get(), new Vec3(3.5, 1, 1.5));
		try {
			h.assertTrue(Mediunidade.notado(t, p), "quem está na carne é notado");
			var m = Missoes.TODAS.get("tl_medium");
			var e = Missoes.TODAS.get("tl_espirito");
			h.assertTrue(!Missoes.visivel(p, m) && !Missoes.visivel(p, e) && Missoes.visivel(p, Missoes.TODAS.get("tl_encarnado")), "a missão do outro lado não aparece, e há alternativa");
			faculdades(p, Faculdade.AUDIENCIA);
			h.assertTrue(Missoes.visivel(p, m), "aparece para quem ouve");
			faculdades(p);
			Estados.forcar(p, EM_NOSSO_LAR, "teste");
			h.assertTrue(!Mediunidade.notado(t, p) && Missoes.visivel(p, e), "em Espírito ninguém o nota");
		} finally {
			t.discard();
			sair(p);
		}
		h.succeed();
	}

	private static void escuta(GameTestHelper h) {
		ServerPlayer p = jogador(h, Faculdade.VIDENCIA);
		EspiritoEntity e = espirito(h, EspiritoEntity.Tipo.SOFREDOR, null);
		FiguraEntity f = new FiguraEntity(RegistroCidade.FIGURA.get(), h.getLevel());
		boolean[] falou = {false};
		try {
			h.assertTrue(!EventosMediunidade.escutarAgora(p), "quem só vê não escuta");
			faculdades(p, Faculdade.AUDIENCIA);
			correio(p).chegou.clear();
			h.assertTrue(EventosMediunidade.escutarAgora(p), "quem ouve conversa sem ver");
			h.assertTrue(correio(p).textos().getFirst().startsWith("<Uma voz> "), "é só uma voz: " + correio(p).textos());
			h.assertTrue(!EventosMediunidade.escutarAgora(p), "a voz descansa entre uma fala e outra");
			f.espirito(true);
			f.papel(x -> falou[0] = true);
			f.setPos(p.position().add(1, 0, 0));
			h.getLevel().addFreshEntity(f);
			Moralidade.limparRecarga(p, "med_escuta");
			h.assertTrue(EventosMediunidade.escutarAgora(p) && falou[0], "vale para as pessoas das cenas");
		} finally {
			e.discard();
			f.discard();
			sair(p);
		}
		h.succeed();
	}
}
