package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Semaforos;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Trafego;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Moradia;
import net.mcreator.modespiritismominecraft.espiritismo.oficios.Canal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.jspecify.annotations.Nullable;

/**
 * Falta de luz num quarteirão ou bairro. As lâmpadas do mundo nunca mudam (ver {@link Falsos}): para as regras do jogo continua claro
 * e nenhum monstro nasce por isso. Os semáforos apagam de verdade, mas a cor deles sai sempre do relógio, então se acertam sozinhos.
 */
@EventBusSubscriber
public final class Apagoes {
	private static final double PERTO = 130;
	private static final int POR_TICK = 300;

	private static final List<Apagao> ATIVOS = new ArrayList<>();
	private static @Nullable ServerLevel nivel;
	private static long proximo = -1;

	private Apagoes() {
	}

	// ================================================================ Para as outras áreas

	/** O ponto está sem energia agora? Barato: pode ser chamado a qualquer hora. */
	public static boolean semLuz(Level l, double x, double z) {
		if (ATIVOS.isEmpty() || l != nivel)
			return false;
		for (Apagao a : ATIVOS)
			if (a.u != null && a.pontos != null && a.fase != Apagao.Fase.VOLTA && a.cobre(x, z))
				return true;
		return false;
	}

	public static List<Apagao> ativos() {
		return List.copyOf(ATIVOS);
	}

	// ================================================================ Relógio

	static void salvar(ServerLevel l) {
		l.setData(RegistroImprevistos.APAGOES, List.copyOf(ATIVOS));
	}

	private static void carregar(ServerLevel l) {
		nivel = l;
		ATIVOS.clear();
		ATIVOS.addAll(l.getData(RegistroImprevistos.APAGOES));
		proximo = -1;
	}

	/** Acha a cidade e pede a conta das luzes; false enquanto não está pronto, null se a cidade não existe mais. */
	private static @Nullable Boolean situar(ServerLevel l, Apagao a) {
		if (a.u == null) {
			Malha m = Metropoles.malha(l);
			Malha.Cidade c = m == null ? null : m.cidade(a.rx, a.rz);
			if (c == null || !Urbanismo.de(c).ativa(a.qi, a.qj))
				return null;
			Integer y = Metropoles.pisoOuPedir(l, c);
			if (y == null)
				return false;
			a.situar(Urbanismo.de(c), y + 1);
		}
		if (a.pontos == null) {
			if (a.conta == null) {
				Urbanismo u = a.u;
				int y = a.y - 1;
				var r = l.registryAccess();
				var h = net.minecraft.world.level.LevelHeightAccessor.create(l.getMinY(), l.getHeight());
				Vec3 de = a.armario();
				a.conta = CompletableFuture.supplyAsync(() -> {
					List<BlockPos> v = Luzes.pontos(u, y, a.i, a.j, a.n, r, h);
					v.sort(Comparator.comparingDouble(p -> p.getCenter().distanceToSqr(de)));
					return v;
				}, Util.backgroundExecutor());
			}
			if (!a.conta.isDone())
				return false;
			if (a.conta.isCompletedExceptionally()) {
				com.mojang.logging.LogUtils.getLogger().warn("[Imprevistos] luzes: {}", a.conta.exceptionNow().toString());
				return null;
			}
			a.pontos = a.conta.join();
			a.conta = null;
			sinais(l, a);
			if (a.fase == Apagao.Fase.ESCURO && a.t == 0)
				l.playSound(null, a.armario().x, a.armario().y, a.armario().z, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 3F, 0.7F);
		}
		return true;
	}

	@SubscribeEvent
	public static void aoPassar(LevelTickEvent.Post e) {
		if (!(e.getLevel() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD)
			return;
		if (nivel != l)
			carregar(l);
		for (Apagao a : List.copyOf(ATIVOS)) {
			Boolean ok = situar(l, a);
			if (ok == null)
				esquecer(l, a);
			else if (ok)
				andar(l, a);
		}
		long agora = l.getGameTime();
		int espera = ConfigImprevistos.apagoes();
		if (agora % 40 != 27 || espera == 0 || l.players().isEmpty() || !ATIVOS.isEmpty())
			return;
		if (proximo < 0 || proximo - agora > espera * 2L)
			proximo = agora + espera / 2 + l.getRandom().nextInt(espera / 2);
		long hora = Math.floorMod(l.getOverworldClockTime(), 24000L);
		if (agora < proximo || hora < 12800 || hora > 19000) // só vale a pena no começo da noite
			return;
		proximo = agora + 1200;
		for (ServerPlayer p : l.players())
			if (!p.isSpectator() && comecar(p, l.getRandom().nextInt(3) == 0) != null)
				return;
	}

	static void andar(ServerLevel l, Apagao a) {
		if (l.players().isEmpty())
			return;
		a.t++;
		if (a.t % 200 == 0)
			salvar(l);
		if (a.fase == Apagao.Fase.ESCURO && a.t >= Apagao.ESPERA || a.fase == Apagao.Fase.EQUIPE && a.t >= Apagao.SERVICO)
			avancar(l, a);
		if (a.fase == Apagao.Fase.VOLTA && a.t >= Apagao.FIM) {
			terminar(l, a);
			return;
		}
		luzes(l, a);
		boolean perto = l.isPositionEntityTicking(BlockPos.containing(a.rua.ponto(6, 0))) && l.isPositionEntityTicking(BlockPos.containing(a.rua.ponto(58, 0)));
		if (perto && l.getGameTime() % 10 == 0) {
			perto = false;
			for (ServerPlayer p : l.players())
				perto |= p.position().distanceToSqr(a.meio()) < PERTO * PERTO;
		} else if (perto)
			perto = a.cena != null;
		if (!perto) {
			if (a.cena != null) {
				a.cena.desmontar();
				a.cena = null;
				a.livre = false;
			}
			return;
		}
		if (a.fase != Apagao.Fase.ESCURO && l.getGameTime() % 20 == 0) {
			Interdicoes.por(a.u, a.rua.i, a.rua.j, a.rua.d, false);
			a.livre = a.livre || Obras.vazia(l, a.rua) && !Obras.construida(l, a.rua);
		}
		if (a.cena == null)
			a.cena = new Vizinhanca(l, a);
		a.cena.tick();
	}

	/** Apaga (ou volta a mostrar) as luzes, um tanto por vez. */
	static void luzes(ServerLevel l, Apagao a) {
		boolean volta = a.fase == Apagao.Fase.VOLTA;
		if (!volta && a.t > 20 && a.t % 20 != 0)
			return;
		int feitas = 0;
		for (BlockPos p : a.pontos) {
			boolean jaEsta = Falsos.visto(l, p) != null;
			if (!a.escuro(p)) {
				if (jaEsta) {
					Falsos.tirar(l, p);
					if (p.getY() == a.y + 4 && feitas++ < 6)
						l.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 0.4, p.getZ() + 0.5, 6, 0.4, 0.3, 0.4, 0.02);
				}
				continue;
			}
			if (volta)
				break; // estão em ordem de distância: daqui em diante continua escuro
			if (jaEsta || !l.isLoaded(p))
				continue;
			BlockState apagada = LuzApagadaBlock.de(l.getBlockState(p));
			// Nada do que o jogador colocou, nem da casa de alguém: vela e lampião próprios não dependem da rede.
			if (apagada == null || ProtecaoCidade.deJogador(l, p) || Moradia.posseEm(l, p) != null)
				continue;
			Falsos.por(l, p, apagada, a.dono());
			if (++feitas >= POR_TICK)
				break;
		}
	}

	private static void sinais(ServerLevel l, Apagao a) {
		for (int i = a.i; i <= a.i + a.n; i++)
			for (int j = a.j; j <= a.j + a.n; j++)
				if (Semaforos.tem(a.u, i, j))
					Semaforos.atualizar(l, new Semaforos.Esquina(a.u, i, j), a.y - 1);
	}

	// ================================================================ Começo e fim

	/** Apaga o quarteirão mais perto do jogador ({@code bairro}: quatro de uma vez); null se não há onde. */
	public static @Nullable Apagao comecar(ServerPlayer p, boolean bairro) {
		ServerLevel l = p.level();
		Malha.Cidade c = l.dimension() != Level.OVERWORLD || !ATIVOS.isEmpty() ? null : Metropoles.em(l, p.blockPosition());
		if (c == null)
			return null;
		Urbanismo u = Urbanismo.de(c);
		LinhaOnibus linha = LinhaOnibus.de(c);
		List<int[]> v = new ArrayList<>();
		for (int i = 0; i < u.n; i++)
			for (int j = 0; j < u.n; j++)
				if (u.ativa(i, j))
					v.add(new int[]{i, j});
		v.sort(Comparator.comparingDouble(q -> Math.hypot(u.mundoX(q[0] * 64 + 32) - p.getX(), u.mundoZ(q[1] * 64 + 32) - p.getZ())));
		for (int[] q : v.subList(0, Math.min(6, v.size())))
			for (int k0 = 0, r = l.getRandom().nextInt(4); k0 < 4; k0++) {
				int k = r + k0 & 3, i = q[0], j = q[1], n = 1;
				if (bairro) {
					n = 2;
					i = Math.clamp(i, 0, u.n - 2);
					j = Math.clamp(j, 0, u.n - 2);
				}
				Apagao a = new Apagao(c.rx(), c.rz(), i, j, n, q[0], q[1], k, 0, 0, 0, 0);
				a.situar(u, Metropoles.piso(l, c) + 1);
				Obra o = a.rua;
				if (linha != null && linha.naLinha(o.i, o.j, o.d) == 0 || !Obras.serve(l, u, o.i, o.j, o.d) || Interdicoes.tipo(Interdicoes.id(u, o.i, o.j, o.d)) != Interdicoes.LIVRE)
					continue;
				comecar(l, a);
				return a;
			}
		return null;
	}

	static void comecar(ServerLevel l, Apagao a) {
		if (nivel != l)
			carregar(l);
		ATIVOS.add(a);
		salvar(l);
		Cidades.noticiar(l, a.meio(), "Faltou luz perto da " + Obras.curto(a.rua.rua()) + ". O hospital segue atendendo com o gerador.");
		for (ServerPlayer p : l.players())
			if (Metropoles.malha(l) != null && a.u.cidade.equals(Metropoles.em(l, p.blockPosition())))
				Canal.cartao(p, "velas_vizinho", "Faltou luz", "Perto da " + Obras.curto(a.rua.rua()) + ". A equipe já foi chamada; os vizinhos estão na calçada.");
	}

	/** Chega a equipe; depois, a luz volta. */
	public static void avancar(ServerLevel l, Apagao a) {
		if (a.fase == Apagao.Fase.VOLTA) {
			terminar(l, a);
			return;
		}
		a.fase = Apagao.Fase.values()[a.fase.ordinal() + 1];
		a.t = 0;
		if (a.fase == Apagao.Fase.VOLTA && a.u != null) {
			Vec3 p = a.armario();
			l.playSound(null, p.x, p.y, p.z, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 3F, 1.1F);
			sinais(l, a);
		}
		salvar(l);
	}

	/** Tudo aceso, na hora. */
	public static void terminar(ServerLevel l, Apagao a) {
		esquecer(l, a);
		if (a.u != null)
			Cidades.noticiar(l, a.meio(), "A luz voltou perto da " + Obras.curto(a.rua.rua()) + (a.ajudas != 0 ? ". Os vizinhos contam que ninguém ficou sem ajuda." : "."));
	}

	private static void esquecer(ServerLevel l, Apagao a) {
		if (a.cena != null)
			a.cena.desmontar();
		a.cena = null;
		ATIVOS.remove(a);
		Falsos.tirarTodos(l, a.dono());
		if (a.u != null) {
			Interdicoes.tirar(a.u, a.rua.i, a.rua.j, a.rua.d);
			sinais(l, a);
		}
		salvar(l);
		proximo = -1;
	}

	// ================================================================ Conserto

	/** A resposta da tela dos fios. */
	static void consertar(ServerPlayer p, int semente, int[] ligados) {
		for (Apagao a : List.copyOf(ATIVOS))
			if (a.u != null && a.fase == Apagao.Fase.EQUIPE && a.cena != null && a.cena.semente == semente && p.level() == nivel && Estados.encarnado(p) && p.position().distanceTo(a.armario()) < 9 && Conserto.certo(semente, ligados)) {
				a.cena.ajudar(p, Apagao.CONSERTO, "Ajudou a religar a luz");
				a.cena.pronto();
				avancar(nivel, a);
			}
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		ATIVOS.clear();
		nivel = null;
		proximo = -1;
	}

	/** Para os testes: como se o mundo tivesse sido fechado e aberto de novo. */
	static void reabrir(ServerLevel l) {
		for (Apagao a : ATIVOS)
			if (a.cena != null)
				a.cena.desmontar();
		carregar(l);
	}
}
