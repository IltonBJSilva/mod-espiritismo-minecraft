package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Tipo;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.seguranca.TeleporteSeguro;

import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * O metrô das cidades grandes. Cada cidade tem uma linha circular; as estações nascem aos poucos quando alguém chega perto, só em
 * rocha intocada, e a obra continua de onde parou ao reabrir o mundo. Entre duas estações não há túnel cavado: a viagem acontece dentro
 * do trem, enquanto a estação seguinte é preparada.
 */
@EventBusSubscriber
public final class Metro {
	/** Um trem por estação a cada 30 segundos, enquanto há alguém por perto. */
	static final int INTERVALO = 600;
	private static final int POR_TICK = 160, PERTO = 100, PRONTA = Integer.MAX_VALUE, SEM_LUGAR = -2;

	/** O que fica gravado: qual lugar da lista está valendo e até onde a obra foi. */
	public record Registro(int rx, int rz, int indice, int lugar, int cursor, Marca marca) {
		public static final Codec<Registro> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("rx").forGetter(Registro::rx), Codec.INT.fieldOf("rz").forGetter(Registro::rz),
				Codec.INT.fieldOf("indice").forGetter(Registro::indice), Codec.INT.fieldOf("lugar").forGetter(Registro::lugar), Codec.INT.fieldOf("cursor").forGetter(Registro::cursor), Marca.CODEC.fieldOf("marca").forGetter(Registro::marca)).apply(i, Registro::new));
	}

	/** Uma estação da linha neste mundo, com a obra e quem está nela. */
	static final class Viva {
		final ResourceKey<Level> dimensao;
		final List<Estacao> lugares;
		int lugar, cursor;
		long proximoTrem, suspensaAte;
		String motivo = "";
		@Nullable
		TremEntity trem;
		final Map<FiguraEntity, Deque<Vec3>> gente = new HashMap<>();
		final Set<FiguraEntity> saindo = new HashSet<>();

		Viva(ServerLevel l, List<Estacao> lugares, int lugar, int cursor) {
			dimensao = l.dimension();
			this.lugares = lugares;
			this.lugar = lugar;
			this.cursor = cursor;
		}

		Estacao est() {
			return lugares.get(Math.min(lugar, lugares.size() - 1));
		}

		boolean pronta() {
			return cursor == PRONTA;
		}

		boolean semLugar() {
			return cursor == SEM_LUGAR;
		}
	}

	private record Lugar(Malha.Cidade cidade, int chao) {
	}

	private static final Map<Lugar, List<List<Estacao>>> PLANTAS = new ConcurrentHashMap<>();
	private static final Map<String, Viva> VIVAS = new HashMap<>();

	private Metro() {
	}

	// ================================================================ Planta da linha

	private static final Modelo[][] ANCORAS = {{Modelo.RODOVIARIA}, {Modelo.PREFEITURA, Modelo.PRACA, Modelo.PARQUE}, {Modelo.HOSPITAL_GERAL, Modelo.HOSPITAL}, {Modelo.PARQUE, Modelo.TEATRO}, {Modelo.BIBLIOTECA_CENTRAL, Modelo.ESCOLA_GRANDE}};

	/** As estações na ordem da linha; cada uma com os lugares possíveis, do melhor para o pior. {@code chao}: onde se pisa na rua. */
	static List<List<Estacao>> planta(Malha.Cidade c, int chao) {
		return PLANTAS.computeIfAbsent(new Lugar(c, chao), k -> planejar(c, chao));
	}

	private static List<List<Estacao>> planejar(Malha.Cidade c, int chao) {
		Urbanismo u = Urbanismo.de(c);
		record Ancora(String nome, double x, double z) {
		}
		List<Ancora> ancoras = new ArrayList<>();
		Set<Modelo> usados = new HashSet<>();
		for (int i = 0; i < (c.metropole() ? 5 : 3); i++)
			for (Modelo m : ANCORAS[i]) {
				int[] p = usados.contains(m) ? null : u.maisPerto(m, c.x(), c.z());
				if (p != null) {
					usados.add(m);
					ancoras.add(new Ancora(Tipo.nome(m), p[0], p[1]));
					break;
				}
			}
		ancoras.sort(Comparator.comparingDouble(a -> Mth.atan2(a.z - c.z(), a.x - c.x())));
		record Trecho(boolean v, int i, int j, double x, double z) {
		}
		List<List<Trecho>> de = new ArrayList<>();
		ancoras.forEach(a -> de.add(new ArrayList<>()));
		for (int i = 0; i <= u.n; i++)
			for (int j = 0; j <= u.n; j++)
				for (boolean v : new boolean[]{true, false}) {
					// Só onde há quarteirão dos dois lados.
					if (v ? !u.ativa(i - 1, j) || !u.ativa(i, j) : !u.ativa(i, j - 1) || !u.ativa(i, j))
						continue;
					double x = u.mundoX(i * Urbanismo.QUADRA + (v ? 0 : 32)), z = u.mundoZ(j * Urbanismo.QUADRA + (v ? 32 : 0));
					int melhor = 0;
					for (int k = 1; k < ancoras.size(); k++)
						if (Math.hypot(ancoras.get(k).x - x, ancoras.get(k).z - z) < Math.hypot(ancoras.get(melhor).x - x, ancoras.get(melhor).z - z))
							melhor = k;
					if (!ancoras.isEmpty())
						de.get(melhor).add(new Trecho(v, i, j, x, z));
				}
		Terminal rodoviaria = Terminal.de(c, chao);
		List<List<Estacao>> r = new ArrayList<>();
		for (int k = 0; k < ancoras.size(); k++) {
			Ancora a = ancoras.get(k);
			if (de.get(k).isEmpty())
				continue;
			int indice = r.size();
			r.add(de.get(k).stream().sorted(Comparator.comparingDouble(t -> Math.hypot(t.x - a.x, t.z - a.z))).map(t -> new Estacao(c, u, indice, a.nome, t.v, t.i, t.j, chao)).filter(e -> rodoviaria == null || !e.atrapalha(rodoviaria)).limit(10).toList());
		}
		return List.copyOf(r);
	}

	// ================================================================ Estado neste mundo

	private static String chave(ServerLevel l, Malha.Cidade c, int indice) {
		return l.dimension().identifier() + ":" + c.rx() + ":" + c.rz() + ":" + indice;
	}

	static Viva viva(ServerLevel l, Malha.Cidade c, int chao, int indice) {
		return VIVAS.computeIfAbsent(chave(l, c, indice), k -> {
			List<Estacao> e = planta(c, chao).get(indice);
			for (Registro r : l.getData(RegistroViagem.ESTACOES))
				if (r.rx == c.rx() && r.rz == c.rz() && r.indice == indice)
					return new Viva(l, e, Math.clamp(r.lugar, 0, e.size() - 1), r.cursor);
			return new Viva(l, e, 0, -1);
		});
	}

	static Viva viva(ServerLevel l, Estacao e) {
		return viva(l, e.cidade, e.y + 8, e.indice);
	}

	private static void gravar(ServerLevel l, Viva v) {
		Estacao e = v.est();
		List<Registro> n = new ArrayList<>(l.getData(RegistroViagem.ESTACOES));
		n.removeIf(r -> r.rx == e.cidade.rx() && r.rz == e.cidade.rz() && r.indice == e.indice);
		BlockPos b = e.entrada(0);
		n.add(new Registro(e.cidade.rx(), e.cidade.rz(), e.indice, v.lugar, v.cursor, new Marca(e.nome, e.cidade.nome(), b.getX(), b.getZ())));
		l.setData(RegistroViagem.ESTACOES, List.copyOf(n));
	}

	/** Confere o lugar ou avança a obra, sem nunca carregar chunk. */
	static void avancar(ServerLevel l, Viva v, int blocos) {
		if (v.pronta() || v.semLugar() || !v.est().carregada(l) || v.cursor < 0 && Ligacoes.emObra(l, v.est()))
			return;
		if (v.cursor < 0) {
			String m = v.est().impedimento(l);
			if (m.equals(Estacao.OCUPADA))
				return;
			if (m.isEmpty())
				v.cursor = 0;
			else {
				ModEspiritismoMinecraftMod.LOGGER.info("[Metrô] {}, estação {}: {}; lugar {} de {}", v.est().cidade.nome(), v.est().nome, m, v.lugar + 1, v.lugares.size());
				if (v.lugar + 1 >= v.lugares.size())
					v.cursor = SEM_LUGAR;
				else
					v.lugar++;
			}
		} else if ((v.cursor = v.est().construir(l, v.cursor, blocos)) >= v.est().obras().size()) {
			v.cursor = PRONTA;
			ModEspiritismoMinecraftMod.LOGGER.info("[Metrô] estação {} de {} pronta em {}", v.est().nome, v.est().cidade.nome(), v.est().plataforma(0).toShortString());
		}
		gravar(l, v);
		if (v.pronta())
			l.players().forEach(Metro::mandar);
	}

	/** A estação da cidade em que o ponto está, pronta ou em obra, mais próxima; null se não há. */
	static @Nullable Viva perto(ServerLevel l, double x, double z, boolean soPronta) {
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.em(x, z, 0);
		Integer chao = c == null ? null : chao(l, c);
		Viva melhor = null;
		if (chao != null)
			for (int i = 0; i < planta(c, chao).size(); i++) {
				Viva v = viva(l, c, chao, i);
				if (!v.semLugar() && (!soPronta || v.pronta()) && (melhor == null || v.est().distancia(x, z) < melhor.est().distancia(x, z)))
					melhor = v;
			}
		return melhor;
	}

	private static @Nullable Integer chao(ServerLevel l, Malha.Cidade c) {
		LinhaOnibus o = LinhaOnibus.de(c);
		return o == null ? null : o.chao(l);
	}

	/** Este bloco é de uma estação pronta? Ver {@code cidade/ProtecaoCidade}. */
	public static boolean protege(ServerLevel l, BlockPos p) {
		for (Viva v : VIVAS.values())
			if (v.pronta() && v.dimensao == l.dimension() && v.est().dentro(p))
				return true;
		return false;
	}

	/**
	 * Fecha uma estação por {@code ticks}: os trens não param nela. Para a linha toda, ver
	 * {@link Viagem#suspender(ServerLevel, int, int, Viagem.Servico, int, String)}.
	 */
	public static void suspender(ServerLevel l, Estacao e, int ticks, String motivo) {
		Viva v = viva(l, e);
		v.suspensaAte = l.getGameTime() + ticks;
		v.motivo = motivo;
	}

	/** Estações prontas da cidade em que o ponto está. */
	public static List<Estacao> prontas(ServerLevel l, double x, double z) {
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.em(x, z, 0);
		Integer chao = c == null ? null : chao(l, c);
		List<Estacao> r = new ArrayList<>();
		if (chao != null)
			for (int i = 0; i < planta(c, chao).size(); i++)
				if (viva(l, c, chao, i).pronta())
					r.add(viva(l, c, chao, i).est());
		return r;
	}

	static String suspensa(ServerLevel l, Viva v) {
		String s = Viagem.suspenso(l, v.est().cidade.rx(), v.est().cidade.rz(), Viagem.Servico.METRO);
		if (s.isEmpty() && l.getGameTime() < v.suspensaAte)
			s = v.motivo;
		return s.isEmpty() ? Ligacoes.semLuz(l, v.est()) : s;
	}

	/** A próxima parada depois de {@code e}, pulando as que não têm lugar ou estão fechadas. Pode ser uma que ainda será construída. */
	static Estacao proxima(ServerLevel l, Estacao e, Set<Integer> menos) {
		int n = planta(e.cidade, e.y + 8).size();
		for (int k = 1; k < n; k++) {
			int i = (e.indice + k) % n;
			Viva v = viva(l, e.cidade, e.y + 8, i);
			if (!menos.contains(i) && !v.semLugar() && suspensa(l, v).isEmpty())
				return v.est();
		}
		return viva(l, e).est();
	}

	// ================================================================ A cada tick

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.players().isEmpty())
			return;
		long agora = l.getGameTime();
		Set<Viva> perto = new HashSet<>();
		Malha m = Metropoles.malha(l);
		if (m == null)
			return;
		for (ServerPlayer p : l.players()) {
			Malha.Cidade c = m.em(p.getX(), p.getZ(), 0);
			Integer chao = c == null ? null : chao(l, c);
			if (chao == null)
				continue;
			int n = planta(c, chao).size();
			for (int i = 0; i < n; i++) {
				Viva v = viva(l, c, chao, i);
				double d = v.est().distancia(p.getX(), p.getZ());
				if (d < PERTO && !v.pronta() && !v.semLugar() && Math.abs(p.getY() - chao) < 60 && (v.cursor >= 0 || agora % 20 == i))
					perto.add(v);
				if (d < 56 && v.pronta() && Math.abs(p.getY() - chao) < 24)
					perto.add(v);
			}
		}
		for (Viva v : perto)
			if (v.pronta())
				viver(l, v);
			else
				avancar(l, v, POR_TICK);
	}

	/** Trens, passageiros e avisos de uma estação com alguém por perto. */
	static void viver(ServerLevel l, Viva v) {
		long agora = l.getGameTime();
		Estacao e = v.est();
		if (v.trem != null && (v.trem.isRemoved() || v.trem.estacao() != e))
			v.trem = null;
		String s = suspensa(l, v);
		if (v.trem == null && s.isEmpty()) {
			if (v.proximoTrem < agora - 40 || v.proximoTrem > agora + 2 * INTERVALO)
				v.proximoTrem = agora + 200;
			if (agora >= v.proximoTrem - TremEntity.CHEGADA)
				chamar(l, v);
		}
		if (agora % 10 == 0)
			for (ServerPlayer p : l.players())
				if (!p.isPassenger() && e.embaixo(p.position())) {
					if (!s.isEmpty())
						RodoviarioEntity.aviso(p, "Metrô parado: " + s);
					else if (v.trem == null)
						RodoviarioEntity.aviso(p, "Próximo trem em " + RodoviarioEntity.relogio(v.proximoTrem - agora));
					else if (v.trem.parado())
						RodoviarioEntity.aviso(p, "Clique no trem para entrar");
					if (v.trem != null && !v.trem.parado() && e.atraves(p.position()) < -0.9 && !p.isSpectator()) { // ninguém fica no trilho
						BlockPos b = e.plataforma(p.getId());
						p.teleportTo(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
						RodoviarioEntity.aviso(p, "Espere atrás da faixa amarela.");
					}
				}
		pessoas(l, v);
	}

	static @Nullable TremEntity chamar(ServerLevel l, Viva v) {
		if (v.trem != null && !v.trem.isRemoved())
			return v.trem;
		TremEntity t = new TremEntity(RegistroViagem.TREM.get(), l);
		t.preparar(v.est(), -TremEntity.LONGE);
		if (!l.isPositionEntityTicking(t.blockPosition()) || !l.addFreshEntity(t))
			return null;
		v.proximoTrem = l.getGameTime() + INTERVALO + TremEntity.CHEGADA;
		return v.trem = t;
	}

	// ================================================================ Moradores

	private static Vec3 espera(Estacao e, RandomSource r) {
		return e.ponto(15.5 + r.nextInt(18), 1.2 + r.nextInt(2), 0);
	}

	/** Caminho da calçada até o pé da escada {@code n}, seguindo a inclinação dos degraus. */
	private static List<Vec3> escada(Estacao e, int n, boolean desce) {
		List<Vec3> c = new ArrayList<>();
		for (double[] q : new double[][]{{5.5, 5, 8}, {6.2, 5, 8}, {14.2, 5, 0}, {15, 2.5, 0}})
			c.add(e.ponto(n == 0 ? q[0] : 49 - q[0], q[1], q[2]));
		return desce ? c : c.reversed();
	}

	private static void pessoas(ServerLevel l, Viva v) {
		Estacao e = v.est();
		RandomSource r = l.getRandom();
		v.gente.keySet().removeIf(FiguraEntity::isRemoved);
		v.saindo.removeIf(FiguraEntity::isRemoved);
		for (Map.Entry<FiguraEntity, Deque<Vec3>> x : List.copyOf(v.gente.entrySet())) {
			FiguraEntity f = x.getKey();
			f.manter(100);
			if (!f.parada())
				continue;
			if (!x.getValue().isEmpty())
				f.ir(x.getValue().poll(), 0.12);
			else if (v.saindo.contains(f))
				f.discard();
		}
		if (l.getGameTime() % 40 == 0 && v.gente.size() - v.saindo.size() < 5 && r.nextInt(3) == 0) {
			int n = r.nextInt(2);
			List<Vec3> c = escada(e, n, true);
			nascer(l, v, c.getFirst(), c.subList(1, c.size()), false).ifPresent(f -> v.gente.get(f).add(espera(e, r)));
		}
	}

	private static java.util.Optional<FiguraEntity> nascer(ServerLevel l, Viva v, Vec3 onde, List<Vec3> caminho, boolean sai) {
		Set<Long> ja = new HashSet<>();
		v.gente.keySet().forEach(f -> ja.add(f.pessoa().id()));
		FiguraEntity f = FiguraEntity.criar(l, onde, 0, Cidades.sortear(l, onde, l.getRandom(), ja::contains), FiguraEntity.Pose.EM_PE, false);
		if (f == null)
			return java.util.Optional.empty();
		v.gente.put(f, new ArrayDeque<>(caminho));
		if (sai)
			v.saindo.add(f);
		return java.util.Optional.of(f);
	}

	/** As portas abriram: uns descem e sobem a escada, outros entram. */
	static void portas(ServerLevel l, TremEntity t) {
		Viva v = viva(l, t.estacao());
		Estacao e = v.est();
		RandomSource r = l.getRandom();
		for (int k = r.nextInt(3); k > 0; k--) {
			Vec3 porta = e.ponto(Estacao.MEIO + TremEntity.PORTAS[r.nextInt(4)], -0.8, 0);
			List<Vec3> c = new ArrayList<>(escada(e, r.nextInt(2), false));
			c.addFirst(e.ponto(e.aoLongo(porta) + Estacao.MEIO, 2.2, 0));
			nascer(l, v, porta, c, true);
		}
		int entram = 0;
		for (Map.Entry<FiguraEntity, Deque<Vec3>> x : v.gente.entrySet())
			if (!v.saindo.contains(x.getKey()) && x.getValue().isEmpty() && x.getKey().parada() && entram++ < 3) {
				double ao = e.aoLongo(x.getKey().position()), porta = TremEntity.PORTAS[0];
				for (double q : TremEntity.PORTAS)
					if (Math.abs(q - ao) < Math.abs(porta - ao))
						porta = q;
				x.getValue().add(e.ponto(Estacao.MEIO + porta, 0.6, 0));
				x.getValue().add(e.ponto(Estacao.MEIO + porta, -1.6, 0));
				v.saindo.add(x.getKey());
			}
	}

	// ================================================================ Viagem do trem

	/** Prepara a estação de destino em segundo plano; true quando dá para chegar. */
	static boolean preparar(ServerLevel l, Estacao e, long passou) {
		if (passou % 40 == 1)
			l.getChunkSource().addTicketWithRadius(RegistroViagem.TICKET.get(), ChunkPos.containing(e.plataforma(4)), 4);
		Viva v = viva(l, e);
		if (!v.est().carregada(l) || !l.isPositionEntityTicking(BlockPos.containing(v.est().ponto(Estacao.MEIO - TremEntity.LONGE, Estacao.TRILHO, 0))))
			return false;
		avancar(l, v, 500);
		return v.pronta() && v.est() == e && (v.trem == null || v.trem.isRemoved() || v.trem.estacao() != e);
	}

	// ================================================================ Ferramenta do Desenvolvedor

	/** Leva à plataforma mais próxima; "" se deu, senão o motivo. */
	public static String irAoMetro(ServerPlayer p) {
		if (Metropoles.malha(p.level()) == null)
			Viagem.irAoTerminal(p);
		Viva v = perto(p.level(), p.getX(), p.getZ(), true);
		if (v == null) {
			String e = construirPerto(p);
			if (!e.isEmpty())
				return e;
			v = perto(p.level(), p.getX(), p.getZ(), true);
		}
		return v != null && TeleporteSeguro.teleportar(p, p.level(), v.est().plataforma(0), "Ferramenta do Desenvolvedor") ? "" : "Não deu para chegar à plataforma.";
	}

	public static String chamarTrem(ServerPlayer p) {
		Viva v = perto(p.level(), p.getX(), p.getZ(), true);
		if (v == null || v.est().distancia(p.getX(), p.getZ()) > 60)
			return "Nenhuma estação pronta por perto.";
		return chamar(p.level(), v) == null ? "O trem não coube na área ativa." : "";
	}

	/** Constrói de uma vez, ou reforma, a estação mais próxima (carrega os chunks dela: só para a ferramenta). */
	public static String construirPerto(ServerPlayer p) {
		ServerLevel l = p.level();
		Viva v = perto(l, p.getX(), p.getZ(), false);
		if (v == null)
			return "Vá a uma cidade grande com subsolo livre.";
		if (v.pronta()) // refaz o acabamento da que já existe
			v.est().construir(l, 0, Integer.MAX_VALUE / 2);
		for (int k = 0; k < 400 && !v.pronta() && !v.semLugar(); k++) {
			for (int ao = 0; ao <= 48; ao += 12)
				for (int a = -7; a <= 8; a += 15)
					l.getChunk(v.est().bloco(ao, a, 0));
			avancar(l, v, 4000);
			if (v.cursor == -1 && v.est().impedimento(l).equals(Estacao.OCUPADA))
				return "Saia de cima da obra e tente de novo.";
		}
		return v.pronta() ? "" : "Nenhum lugar serviu para a estação " + v.est().nome + ".";
	}

	// ================================================================ Mapa da linha e GPS

	static void abrirMapa(ServerPlayer p, BlockPos pos) {
		ServerLevel l = p.level();
		Viva aqui = null;
		for (Viva v : VIVAS.values())
			if (v.dimensao == l.dimension() && v.est().dentro(pos))
				aqui = v;
		if (aqui == null) {
			RodoviarioEntity.aviso(p, "Este mapa só funciona numa estação de metrô.");
			return;
		}
		Estacao e = aqui.est();
		List<Parada> n = new ArrayList<>();
		for (int i = 0; i < planta(e.cidade, e.y + 8).size(); i++) {
			Viva v = viva(l, e.cidade, e.y + 8, i);
			if (!v.semLugar())
				n.add(new Parada(v.est().nome, i == e.indice, !suspensa(l, v).isEmpty(), (int) v.est().distancia(p.getX(), p.getZ())));
		}
		Viagem.mandar(p, new Mapa(e.cidade.nome(), n, aqui.trem != null ? 0 : Math.max(1, aqui.proximoTrem), suspensa(l, aqui)));
	}

	public record Parada(String nome, boolean aqui, boolean fechada, int distancia) {
		static void escrever(FriendlyByteBuf b, Parada p) {
			b.writeUtf(p.nome).writeBoolean(p.aqui).writeBoolean(p.fechada).writeVarInt(p.distancia);
		}

		static Parada ler(FriendlyByteBuf b) {
			return new Parada(b.readUtf(), b.readBoolean(), b.readBoolean(), b.readVarInt());
		}
	}

	/** Servidor → cliente: o mapa da linha. {@code trem}: quando chega o próximo (tempo de jogo); 0 = já está aqui. */
	public record Mapa(String cidade, List<Parada> paradas, long trem, String suspenso) implements CustomPacketPayload {
		public static final Type<Mapa> TYPE = new Type<>(RegistroViagem.id("metro_mapa"));
		public static final StreamCodec<FriendlyByteBuf, Mapa> CODEC = StreamCodec.of((b, m) -> {
			b.writeUtf(m.cidade);
			b.writeCollection(m.paradas, Parada::escrever);
			b.writeLong(m.trem);
			b.writeUtf(m.suspenso);
		}, b -> new Mapa(b.readUtf(), b.readList(Parada::ler), b.readLong(), b.readUtf()));

		@Override
		public Type<Mapa> type() {
			return TYPE;
		}
	}

	public record Marca(String nome, String cidade, int x, int z) {
		static final Codec<Marca> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("nome").forGetter(Marca::nome), Codec.STRING.fieldOf("cidade").forGetter(Marca::cidade), Codec.INT.fieldOf("x").forGetter(Marca::x),
				Codec.INT.fieldOf("z").forGetter(Marca::z)).apply(i, Marca::new));

		static void escrever(FriendlyByteBuf b, Marca m) {
			b.writeUtf(m.nome).writeUtf(m.cidade).writeVarInt(m.x).writeVarInt(m.z);
		}

		static Marca ler(FriendlyByteBuf b) {
			return new Marca(b.readUtf(), b.readUtf(), b.readVarInt(), b.readVarInt());
		}
	}

	/** Servidor → cliente: estações prontas do mundo, para o GPS. */
	public record Marcas(List<Marca> todas) implements CustomPacketPayload {
		public static final Type<Marcas> TYPE = new Type<>(RegistroViagem.id("metro_estacoes"));
		public static final StreamCodec<FriendlyByteBuf, Marcas> CODEC = StreamCodec.of((b, m) -> b.writeCollection(m.todas, Marca::escrever), b -> new Marcas(b.readList(Marca::ler)));

		@Override
		public Type<Marcas> type() {
			return TYPE;
		}
	}

	/** O que o cliente sabe das estações (só para o GPS). */
	public static volatile List<Marca> noGps = List.of();

	static void mandar(ServerPlayer p) {
		List<Marca> r = new ArrayList<>();
		for (Registro g : p.level().getServer().overworld().getData(RegistroViagem.ESTACOES))
			if (g.cursor == PRONTA)
				r.add(g.marca);
		Viagem.mandar(p, new Marcas(r));
	}

	@SubscribeEvent
	public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			mandar(p);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		VIVAS.clear();
		PLANTAS.clear();
	}

	private static final class Cliente {
		static void mapa(Mapa m) {
			net.mcreator.modespiritismominecraft.espiritismo.viagem.client.TelaMetro.receber(m);
		}
	}

	@SubscribeEvent
	public static void pacotes(RegisterPayloadHandlersEvent event) {
		event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("metro-1") //
				.playToClient(Mapa.TYPE, Mapa.CODEC, (m, ctx) -> ctx.enqueueWork(() -> Cliente.mapa(m))) //
				.playToClient(Marcas.TYPE, Marcas.CODEC, (m, ctx) -> ctx.enqueueWork(() -> noGps = m.todas));
	}
}
