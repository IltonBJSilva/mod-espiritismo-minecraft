package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.RegistroMetropole;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Trafego;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.oficios.Canal;
import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroTransitoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Veiculo;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

/**
 * Obras nas ruas das cidades grandes: uma por vez, em etapas que se veem, com uma faixa (ou a rua) interditada. O asfalto do mundo
 * nunca é trocado: o que aparece é mostrado por {@link Falsos} e por peças que não se salvam. Assim a rua volta sempre como era.
 */
@EventBusSubscriber
public final class Obras {
	private static final double PERTO = 120;

	/** Quem não quer obra numa rua (entrada de metrô, rodoviária...). */
	@FunctionalInterface
	public interface Reserva {
		/** A rua que sai do cruzamento (i, j) na direção {@code d} deve ficar livre de obras? */
		boolean ocupada(ServerLevel l, Urbanismo u, int i, int j, Direction d);
	}

	/** Outras áreas acrescentam aqui, ao iniciar o mod, as ruas em que não pode haver obra. */
	public static final List<Reserva> RESERVAS = new java.util.concurrent.CopyOnWriteArrayList<>();

	private static final List<Obra> ATIVAS = new ArrayList<>();
	private static @Nullable ServerLevel nivel;
	private static long proxima = -1;

	private Obras() {
	}

	// ================================================================ Para as outras áreas

	/** A obra da rua em que o ponto está, ou null. */
	public static @Nullable Obra em(ServerLevel l, double x, double z) {
		if (l != nivel)
			return null;
		for (Obra o : ATIVAS)
			if (o.u != null) {
				double a = (x - o.ponto(0, 0).x) * o.d.getStepX() + (z - o.ponto(0, 0).z) * o.d.getStepZ(), b = Math.abs((x - o.ponto(0, 0).x) * o.d.getStepZ()) + Math.abs((z - o.ponto(0, 0).z) * o.d.getStepX());
				if (a > 0 && a < Urbanismo.QUADRA && b < Urbanismo.MEIA_RUA)
					return o;
			}
		return null;
	}

	public static List<Obra> ativas() {
		return List.copyOf(ATIVAS);
	}

	// ================================================================ Relógio

	/** De dia e sem chuva forte a equipe está no canteiro. */
	static boolean trabalho(ServerLevel l) {
		return !l.isDarkOutside() && !l.isThundering();
	}

	static void salvar(ServerLevel l) {
		l.setData(RegistroImprevistos.OBRAS, List.copyOf(ATIVAS));
	}

	private static void carregar(ServerLevel l) {
		nivel = l;
		ATIVAS.clear();
		Interdicoes.limpar();
		ATIVAS.addAll(l.getData(RegistroImprevistos.OBRAS));
		proxima = -1;
	}

	/** Descobre a cidade da obra; false enquanto a altura dela não foi calculada. {@code null}: a cidade não existe mais. */
	private static @Nullable Boolean situar(ServerLevel l, Obra o) {
		if (o.u != null)
			return true;
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.cidade(o.rx, o.rz);
		if (c == null || o.i < 0 || o.j < 0 || o.i > c.quadras() || o.j > c.quadras() || !Trafego.rua(Urbanismo.de(c), o.i, o.j, o.d))
			return null;
		Integer y = Metropoles.pisoOuPedir(l, c);
		if (y == null)
			return false;
		o.situar(Urbanismo.de(c), y + 1);
		interditar(o);
		avisar(l);
		return true;
	}

	private static void interditar(Obra o) {
		Interdicoes.por(o.u, o.i, o.j, o.d, o.fechada);
	}

	@SubscribeEvent
	public static void aoPassar(LevelTickEvent.Post e) {
		if (!(e.getLevel() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD)
			return;
		if (nivel != l)
			carregar(l);
		for (Obra o : List.copyOf(ATIVAS)) {
			Boolean ok = situar(l, o);
			if (ok == null)
				esquecer(l, o);
			else if (ok)
				andar(l, o);
		}
		long agora = l.getGameTime();
		int espera = ConfigImprevistos.obras();
		if (agora % 40 != 13 || espera == 0 || l.players().isEmpty() || !ATIVAS.isEmpty())
			return;
		if (proxima < 0 || proxima - agora > espera * 2L)
			proxima = agora + espera / 3 + l.getRandom().nextInt(espera / 2);
		if (agora < proxima)
			return;
		proxima = agora + 1200;
		for (ServerPlayer p : l.players())
			if (!p.isSpectator() && procurar(p, 50, 170) != null)
				return;
	}

	/** Um instante de uma obra já situada. */
	static void andar(ServerLevel l, Obra o) {
		if (l.getGameTime() % 20 == 0 && trabalho(l) && !l.players().isEmpty()) {
			o.progresso += 20;
			if (o.progresso >= Obra.DURACAO && !avancar(l, o))
				return;
			if (l.getGameTime() % 200 == 0)
				salvar(l);
		}
		boolean perto = l.isPositionEntityTicking(BlockPos.containing(o.ponto(12, 0))) && l.isPositionEntityTicking(BlockPos.containing(o.ponto(52, 0)));
		if (perto && l.getGameTime() % 10 == 0) {
			perto = false;
			for (ServerPlayer p : l.players())
				perto |= p.position().distanceToSqr(o.meio()) < PERTO * PERTO;
		} else if (perto)
			perto = o.canteiro != null;
		if (!perto) {
			recolher(o);
			o.livre = false; // na volta, espera a rua esvaziar de novo
			o.espera = 0;
			return;
		}
		if (!o.livre && l.getGameTime() % 10 == 0) {
			if (construida(l, o)) { // alguém construiu na rua: a obra não acontece aqui
				terminar(l, o);
				return;
			}
			o.livre = vazia(l, o);
		}
		if (o.livre) {
			if (o.canteiro == null)
				o.canteiro = new Canteiro(l, o);
			o.canteiro.tick();
			if (o.canteiro.idoso == null && !o.ajudou(Obra.IDOSO) && trabalho(l) && l.getGameTime() % 1200 == 600 && l.getRandom().nextInt(3) == 0)
				o.canteiro.chamarIdoso();
		}
	}

	private static void recolher(Obra o) {
		if (o.canteiro != null)
			o.canteiro.desmontar();
		o.canteiro = null;
	}

	/** O bloco ainda é o asfalto da cidade, sem nada de jogador? */
	static boolean asfalto(ServerLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		return (s.is(RegistroMetropole.ASFALTO) || s.is(RegistroMetropole.AMARELO)) && !ProtecaoCidade.deJogador(l, p);
	}

	/** Há algo construído na faixa da obra ou no desvio, ou o chão não é mais rua? */
	private static boolean construida(ServerLevel l, Obra o) {
		int ruins = 0;
		for (int a = 18; a < 46; a++)
			for (int b = -4; b <= 4; b++) {
				BlockPos p = BlockPos.containing(o.ponto(a + 0.5, b + 0.5));
				if (!l.getBlockState(p).getCollisionShape(l, p).isEmpty() || !l.getBlockState(p.above()).getCollisionShape(l, p.above()).isEmpty())
					return true;
				ruins += asfalto(l, p.below()) ? 0 : 1;
			}
		return ruins > 40;
	}

	/** Ninguém com caminho traçado pelo lugar do canteiro. */
	private static boolean vazia(ServerLevel l, Obra o) {
		Vec3 a = o.ponto(12, -5), b = o.ponto(52, 5);
		if (!l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(a, b).inflate(0, 3, 0), e -> e instanceof Veiculo).isEmpty())
			return false;
		String x = Interdicoes.id(o.u, o.i, o.j, o.d), y = Interdicoes.contraria(o.u, o.i, o.j, o.d);
		return l.getEntitiesOfClass(CarroTransitoEntity.class, new AABB(o.meio(), o.meio()).inflate(110, 10, 110), c -> c.passaReto(x) || c.passaReto(y)).isEmpty();
	}

	// ================================================================ Começo, etapas e fim

	/** Começa uma obra numa rua a esta distância do jogador; null se não há rua que sirva. */
	public static @Nullable Obra procurar(ServerPlayer p, double min, double max) {
		ServerLevel l = p.level();
		Malha.Cidade c = l.dimension() != Level.OVERWORLD || !ATIVAS.isEmpty() ? null : Metropoles.em(l, p.blockPosition());
		if (c == null)
			return null;
		Urbanismo u = Urbanismo.de(c);
		int y = Metropoles.piso(l, c) + 1;
		LinhaOnibus linha = LinhaOnibus.de(c);
		RandomSource r = l.getRandom();
		List<Obra> v = new ArrayList<>();
		for (int i = 0; i <= u.n; i++)
			for (int j = 0; j <= u.n; j++)
				for (Direction d : Direction.Plane.HORIZONTAL) {
					int s = linha == null ? -1 : linha.naLinha(i, j, d);
					if (s == 0 || !serve(l, u, i, j, d))
						continue;
					Obra o = Obra.nova(u, y, i, j, d, s < 0 && r.nextInt(4) == 0, r.nextInt(3));
					double dist = Math.hypot(o.meio().x - p.getX(), o.meio().z - p.getZ());
					if (dist >= min && dist <= max && (!l.isLoaded(BlockPos.containing(o.meio())) || !construida(l, o)))
						v.add(o);
				}
		if (v.isEmpty())
			return null;
		if (min == 0) // pedida de propósito: a mais próxima
			v.sort(java.util.Comparator.comparingDouble(o -> o.meio().distanceToSqr(p.position())));
		Obra o = v.get(min == 0 ? 0 : r.nextInt(v.size()));
		comecar(l, o);
		return o;
	}

	/** Só ruas entre quarteirões, fora dos portões e das ruas que outra área reservou. */
	private static boolean serve(ServerLevel l, Urbanismo u, int i, int j, Direction d) {
		if (!Trafego.rua(u, i, j, d))
			return false;
		for (Direction o : Direction.Plane.HORIZONTAL)
			if (Trafego.portao(u, i, j, o) || Trafego.portao(u, i + d.getStepX(), j + d.getStepZ(), o))
				return false;
		for (Reserva x : RESERVAS)
			if (x.ocupada(l, u, i, j, d) || x.ocupada(l, u, i + d.getStepX(), j + d.getStepZ(), d.getOpposite()))
				return false;
		return true;
	}

	static void comecar(ServerLevel l, Obra o) {
		if (nivel != l)
			carregar(l);
		ATIVAS.add(o);
		interditar(o);
		salvar(l);
		avisar(l);
		Cidades.noticiar(l, o.meio(), o.rua() + " entrou em obra para trocar " + o.motivo.nome + (o.fechada ? ". A rua está fechada para carros." : ". Os carros se revezam numa faixa."));
		for (ServerPlayer p : l.players())
			if (Metropoles.malha(l) != null && o.u.cidade.equals(Metropoles.em(l, p.blockPosition())))
				Canal.cartao(p, "cones_obra", "Obra em " + curto(o.rua()), o.fechada ? "Rua fechada. O GPS já mostra outro caminho." : "Uma faixa livre, com revezamento. O GPS já desvia.");
	}

	private static String curto(String rua) {
		return rua.startsWith("Rua ") ? "rua " + rua.substring(4) : rua;
	}

	/** Passa à etapa seguinte; false se a obra acabou. */
	public static boolean avancar(ServerLevel l, Obra o) {
		o.progresso = 0;
		if (o.etapa + 1 >= Obra.Etapa.values().length) {
			terminar(l, o);
			return false;
		}
		o.etapa++;
		salvar(l);
		return true;
	}

	/** Tira tudo e devolve a rua. */
	public static void terminar(ServerLevel l, Obra o) {
		boolean pronta = o.etapa() == Obra.Etapa.CURA;
		esquecer(l, o);
		if (pronta && o.u != null)
			Cidades.noticiar(l, o.meio(), "Acabou a obra em " + curto(o.rua()) + ": " + o.motivo.resultado + (o.ajudas != 0 ? ", e teve vizinho ajudando a equipe." : "."));
	}

	private static void esquecer(ServerLevel l, Obra o) {
		recolher(o);
		if (o.u != null)
			Interdicoes.tirar(o.u, o.i, o.j, o.d);
		ATIVAS.remove(o);
		salvar(l);
		avisar(l);
		proxima = -1;
	}

	// ================================================================ GPS

	static PacotesImprevistos.Vias vias() {
		List<PacotesImprevistos.Via> v = new ArrayList<>();
		for (Obra o : ATIVAS)
			if (o.u != null) {
				Vec3 a = o.ponto(0, 0), b = o.ponto(Urbanismo.QUADRA, 0);
				v.add(new PacotesImprevistos.Via((int) Math.round(a.x), (int) Math.round(a.z), (int) Math.round(b.x), (int) Math.round(b.z), o.fechada));
			}
		return new PacotesImprevistos.Vias(v);
	}

	private static void avisar(ServerLevel l) {
		for (ServerPlayer p : l.getServer().getPlayerList().getPlayers())
			PacotesImprevistos.mandar(p, vias());
	}

	@SubscribeEvent
	public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent e) {
		if (e.getEntity() instanceof ServerPlayer p)
			PacotesImprevistos.mandar(p, vias());
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		ATIVAS.clear();
		Interdicoes.limpar();
		nivel = null;
		proxima = -1;
	}

	/** Para os testes: como se o mundo tivesse sido fechado e aberto de novo. */
	static void reabrir(ServerLevel l) {
		for (Obra o : ATIVAS)
			recolher(o);
		carregar(l);
	}
}
