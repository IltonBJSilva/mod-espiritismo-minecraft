package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Famílias em frente de casa, conversando entre si, e a família do próprio jogador junto da cama dele. */
public final class EmCasa {
	private static final class Cena {
		final Familia familia;
		final Map<Long, FiguraEntity> gente = new HashMap<>();
		final List<Vec3> lugares;
		final long ate;
		long fala;
		boolean chamou;

		Cena(Familia f, List<Vec3> lugares, long ate) {
			familia = f;
			this.lugares = lugares;
			this.ate = ate;
		}
	}

	/** A família do jogador, em volta da cama. */
	private static final class Lar {
		BlockPos cama;
		List<Vec3> lugares = List.of();
		final Map<Long, FiguraEntity> gente = new HashMap<>();
		long passeio;
	}

	private static final Map<UUID, Cena> CENAS = new HashMap<>();
	private static final Map<UUID, Long> PROXIMA = new HashMap<>();
	private static final Map<UUID, Lar> LARES = new HashMap<>();

	private EmCasa() {
	}

	static void passar(ServerLevel l, long t) {
		if (!ConfigGente.emCasa())
			return;
		CENAS.entrySet().removeIf(e -> !(l.getServer().getPlayerList().getPlayer(e.getKey()) instanceof ServerPlayer p && p.level() == l && seguir(l, p, e.getValue(), t)));
		for (ServerPlayer p : List.copyOf(l.players())) {
			if (p.isSpectator())
				continue;
			int h = Passagem.hora(l);
			if (!CENAS.containsKey(p.getUUID()) && t >= PROXIMA.getOrDefault(p.getUUID(), 0L) && h > 800 && h < 12400 && !l.isRaining()) {
				PROXIMA.put(p.getUUID(), t + 200);
				reunir(p, 34);
			}
			meuLar(l, p, t);
		}
		LARES.keySet().removeIf(u -> l.getServer().getPlayerList().getPlayer(u) == null);
	}

	// ================================================================ Famílias da rua

	/** Onde está a família posta na calçada para este jogador, ou null. */
	@org.jspecify.annotations.Nullable
	public static Vec3 onde(ServerPlayer p) {
		Cena c = CENAS.get(p.getUUID());
		return c == null || c.gente.isEmpty() ? null : c.gente.values().iterator().next().position();
	}

	/** Põe na calçada a família com casa mais perto; false se não há nenhuma que caiba. */
	public static boolean reunir(ServerPlayer p, double raio) {
		ServerLevel l = p.level();
		if (CENAS.containsKey(p.getUUID()))
			return true;
		var fichas = Caderno.de(p).fichas;
		List<Familia> perto = new ArrayList<>(Familias.perto(l, p.position(), raio));
		perto.sort(java.util.Comparator.comparing(f -> f.todos().stream().noneMatch(q -> fichas.containsKey(q.id())))); // primeiro, quem o jogador conhece
		for (Familia f : perto) {
			int minimo = f.todos().stream().anyMatch(q -> fichas.containsKey(q.id())) ? 1 : 2;
			if (f.todos().size() < minimo || f.lar().porta().distanceTo(p.position()) < 4 || !l.isPositionEntityTicking(BlockPos.containing(f.lar().porta())))
				continue;
			List<Vec3> v = Passagem.calcada(l, f.lar());
			if (v.size() < 2)
				continue;
			Cena c = new Cena(f, v, l.getGameTime() + 2600);
			for (Pessoa q : f.todos())
				if (c.gente.size() < 4 && c.gente.size() < v.size() && !Passagem.presente(l, p.position(), q.id()) && !net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.internado(l, q.id())) {
					FiguraEntity e = FiguraEntity.criar(l, v.get(c.gente.size()), 0, q, FiguraEntity.Pose.EM_PE, false);
					if (e == null)
						continue;
					e.olhar(f.lar().porta());
					e.papel(sp -> Conversas.abrir(sp, e));
					c.gente.put(q.id(), e);
				}
			if (c.gente.size() < minimo) {
				c.gente.values().forEach(FiguraEntity::discard);
				continue;
			}
			CENAS.put(p.getUUID(), c);
			return true;
		}
		return false;
	}

	private static boolean seguir(ServerLevel l, ServerPlayer p, Cena c, long t) {
		c.gente.values().removeIf(FiguraEntity::isRemoved);
		if (t > c.ate || c.gente.isEmpty() || p.position().distanceTo(c.familia.lar().porta()) > 56 || l.isRaining()) {
			c.gente.values().forEach(FiguraEntity::discard);
			PROXIMA.put(p.getUUID(), t + 1800);
			return false;
		}
		List<FiguraEntity> v = new ArrayList<>(c.gente.values());
		v.forEach(e -> e.manter(60));
		int h = Passagem.hora(l);
		if (!c.chamou && h > 11200 && t > c.ate - 2200) { // hora do jantar: um adulto chama e todos entram
			c.chamou = true;
			for (FiguraEntity e : v)
				if (!e.pessoa().crianca()) {
					Rodas.balao(e, "O jantar está na mesa! Quem chegar por último lava a louça!", 90, 2);
					break;
				}
			c.fala = t + 100;
			return true;
		}
		if (c.chamou) {
			if (t > c.fala)
				for (FiguraEntity e : v) {
					Vec3 porta = c.familia.lar().porta().subtract(c.familia.lar().frente().getStepX() * 1.2, 0, c.familia.lar().frente().getStepZ() * 1.2);
					if (e.parada() && e.position().distanceTo(porta) < 0.3)
						e.discard();
					else
						e.ir(porta, e.pessoa().crianca() ? 0.2 : 0.12);
				}
			return true;
		}
		if (t < c.fala || p.position().distanceTo(c.familia.lar().porta()) > 24)
			return true;
		c.fala = t + 160;
		FiguraEntity a = v.get(l.getRandom().nextInt(v.size())), b = v.get(l.getRandom().nextInt(v.size()));
		if (a == b || Rodas.conversando(a) || Rodas.conversando(b) || Conversas.ocupado(a) || Conversas.ocupado(b))
			return true;
		if (a.pessoa().crianca() && l.getRandom().nextInt(3) == 0) { // criança não para quieta
			Vec3 x = c.lugares.get(l.getRandom().nextInt(c.lugares.size()));
			if (v.stream().noneMatch(e -> e.position().distanceTo(x) < 0.9) && Passagem.reto(l, a, a.position(), x))
				a.ir(x, 0.17);
			return true;
		}
		Rodas.comecar(l, a, b);
		return true;
	}

	/** Quem está na calçada com este jogador (robô e testes). */
	public static List<FiguraEntity> gente(ServerPlayer p) {
		Cena c = CENAS.get(p.getUUID());
		Lar m = LARES.get(p.getUUID());
		return c != null ? List.copyOf(c.gente.values()) : m != null ? List.copyOf(m.gente.values()) : List.of();
	}

	// ================================================================ A casa do jogador

	/** A cama em que o jogador acorda, se é neste mundo. */
	@Nullable
	static BlockPos cama(ServerPlayer p) {
		var r = p.getRespawnConfig();
		return r == null || r.respawnData().globalPos().dimension() != p.level().dimension() ? null : r.respawnData().globalPos().pos();
	}

	private static void meuLar(ServerLevel l, ServerPlayer p, long t) {
		Caderno c = Caderno.de(p);
		if (c.etapa == Caderno.NADA && c.filhos.isEmpty())
			return;
		BlockPos cama = cama(p);
		Lar m = LARES.computeIfAbsent(p.getUUID(), u -> new Lar());
		m.gente.values().removeIf(FiguraEntity::isRemoved);
		if (cama == null || p.position().distanceTo(cama.getCenter()) > 26 || !Estados.encarnado(p))
			return; // sem quem cuide da cena, as figuras somem sozinhas
		if (!cama.equals(m.cama) || m.lugares.isEmpty()) {
			m.cama = cama;
			m.lugares = lugares(l, cama);
			if (m.lugares.isEmpty())
				return;
		}
		int dia = Cidades.dia(l), h = Passagem.hora(l);
		Caderno.Filho novo = Romance.chegou(p, dia);
		if (novo != null) {
			Passagem.cartao(p, "Chegou em casa: " + novo.nome() + "! A família cresceu.");
			l.sendParticles(ParticleTypes.HEART, cama.getX() + 0.5, cama.getY() + 1.5, cama.getZ() + 0.5, 12, 1.2, 0.6, 1.2, 0);
		}
		Pessoa par = c.companhia();
		if (par != null && (c.etapa == Caderno.CASADO || h > 2000 && h < 12000))
			por(l, m, par, FiguraEntity.Pose.EM_PE, e -> e.papel(sp -> Conversas.abrir(sp, e)));
		for (Caderno.Filho f : c.filhos) {
			FiguraEntity e = por(l, m, f.pessoa(dia), FiguraEntity.Pose.EM_PE, x -> x.papel(sp -> cuidar(sp, x, f.id())));
			if (e != null)
				e.visual(f.pessoa(dia).visual());
		}
		m.gente.values().forEach(e -> e.manter(60));
		if (t < m.passeio)
			return;
		m.passeio = t + 180 + l.getRandom().nextInt(200);
		for (FiguraEntity e : m.gente.values())
			if (!Conversas.ocupado(e) && l.getRandom().nextBoolean()) {
				Vec3 x = m.lugares.get(l.getRandom().nextInt(m.lugares.size()));
				if (vazio(m, x) && Passagem.reto(l, e, e.position(), x))
					e.ir(x, e.pessoa().crianca() ? 0.16 : 0.1);
				else if (l.getRandom().nextInt(3) == 0)
					Rodas.balao(e, e.pessoa().crianca() ? new String[]{"Olha o que eu sei fazer!", "Posso ficar acordad{o|a} até mais tarde?".replace("{o|a}", e.pessoa().mulher() ? "a" : "o"), "Tem biscoito?"}[l.getRandom().nextInt(3)]
							: new String[]{"Fiz café. Está quentinho.", "Que bom ter você em casa.", "♪ Hm, hm, hm... ♪"}[l.getRandom().nextInt(3)], 80, 2);
			}
	}

	@Nullable
	private static FiguraEntity por(ServerLevel l, Lar m, Pessoa q, FiguraEntity.Pose pose, java.util.function.Consumer<FiguraEntity> papel) {
		FiguraEntity e = m.gente.get(q.id());
		if (e != null)
			return e;
		for (var o : l.getEntities((net.minecraft.world.entity.Entity) null, net.minecraft.world.phys.AABB.ofSize(m.cama.getCenter(), 120, 24, 120), o -> (o instanceof FiguraEntity || o instanceof net.mcreator.modespiritismominecraft.espiritismo.transito.PedestreEntity)
				&& ((Falante) o).pessoa() != null && ((Falante) o).pessoa().id() == q.id() && !Conversas.ocupado(o)))
			o.discard(); // estava na rua: agora está em casa
		for (Vec3 x : m.lugares)
			if (vazio(m, x)) {
				e = FiguraEntity.criar(l, x, l.getRandom().nextInt(360), q, pose, false);
				if (e == null)
					return null;
				papel.accept(e);
				e.manter(60);
				m.gente.put(q.id(), e);
				return e;
			}
		return null;
	}

	private static boolean vazio(Lar m, Vec3 x) {
		for (FiguraEntity e : m.gente.values())
			if (e.position().distanceTo(x) < 1.2)
				return false;
		return true;
	}

	/** Espaços livres perto da cama, no mesmo andar, com a vista desimpedida até ela. */
	private static List<Vec3> lugares(ServerLevel l, BlockPos cama) {
		List<Vec3> v = new ArrayList<>();
		for (int r = 1; r <= 5; r++)
			for (int i = -r; i <= r; i++)
				for (int j = -r; j <= r; j++)
					if (Math.max(Math.abs(i), Math.abs(j)) == r) {
						Vec3 x = Vec3.atBottomCenterOf(cama.offset(i, 0, j));
						if (Passagem.livre(l, x) && l.clip(new net.minecraft.world.level.ClipContext(x.add(0, 1.4, 0), cama.getCenter().add(0, 0.9, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE,
								net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == net.minecraft.world.phys.HitResult.Type.MISS)
							v.add(x);
					}
		return v;
	}

	// ================================================================ Cuidar de um filho

	private static void cuidar(ServerPlayer sp, FiguraEntity e, long id) {
		if (!Estados.encarnado(sp))
			return;
		Caderno.Filho f = filho(sp, id);
		if (f == null)
			return;
		int dia = Cidades.dia(sp.level());
		Conversas.roteiro(sp, e, f.pessoa(dia), "da sua família, " + f.anos(dia) + " anos", () -> colo(sp, e, id));
	}

	private static Caderno.@Nullable Filho filho(ServerPlayer sp, long id) {
		for (Caderno.Filho f : Caderno.de(sp).filhos)
			if (f.id() == id)
				return f;
		return null;
	}

	private static Quadro colo(ServerPlayer sp, FiguraEntity e, long id) {
		ServerLevel l = sp.level();
		int dia = Cidades.dia(l);
		Caderno.Filho f = filho(sp, id);
		List<Opcao> o = new ArrayList<>();
		boolean dono = LARES.get(sp.getUUID()) != null && LARES.get(sp.getUUID()).gente.containsValue(e);
		if (dono && f.cuidado() != dia) {
			o.add(Assuntos.op(Atitude.GENTIL, "Vamos brincar!", () -> cuidou(sp, e, id, "Eu sou o dragão! Você é a montanha! Montanha não corre!", 12)));
			o.add(Assuntos.op(Atitude.PRATICA, "Trouxe comida. Vamos comer?", () -> {
				if (!comida(sp))
					return new Quadro("Cadê? Eu só estou vendo os seus bolsos vazios!", "Traga um pão, uma fruta ou outra comida.", f.carinho(), List.of(Assuntos.op(Atitude.GENTIL, "Já volto!", () -> new Quadro("Traz com casquinha!", "", f.carinho(), List.of()))));
				return cuidou(sp, e, id, "Hmm! Posso ficar com a casquinha?", 12);
			}));
			o.add(Assuntos.op(Atitude.SILENCIO, "Conta como foi o seu dia.", () -> cuidou(sp, e, id, "Teve lagartixa na escola! Todo mundo gritou. Eu não. Quer dizer... gritei por último.", 10)));
		}
		o.add(new Opcao(Atitude.SAIR, "Daqui a pouco eu volto.", -1, () -> new Quadro("Tá! Eu vou contar até mil. Um, dois, sete...", "", f.carinho(), List.of())));
		return new Quadro(f.cuidado() < dia - 2 ? "Você sumiu! Eu guardei três desenhos para te mostrar." : f.cuidado() == dia ? "Hoje foi o melhor dia. Amanhã tem de novo?" : "Você chegou! Você chegou!",
				f.cuidado() == dia ? "Hoje já recebeu a sua atenção." : "", f.carinho(), o);
	}

	private static Quadro cuidou(ServerPlayer sp, FiguraEntity e, long id, String fala, int mais) {
		Caderno c = Caderno.de(sp);
		int dia = Cidades.dia(sp.level());
		for (int i = 0; i < c.filhos.size(); i++)
			if (c.filhos.get(i).id() == id)
				c.filhos.set(i, c.filhos.get(i).cuidado(dia, mais));
		Caderno.guardar(sp);
		sp.level().sendParticles(ParticleTypes.HEART, e.getX(), e.getY() + 1.4, e.getZ(), 4, 0.3, 0.2, 0.3, 0);
		if (Moralidade.pronto(sp, "gente_filho", 12000))
			Moralidade.ganhoRotina(sp, 1, "Cuidou da família");
		Caderno.Filho f = filho(sp, id);
		return new Quadro(fala, "Carinho " + f.carinho() + " de 100.", f.carinho(), List.of(new Opcao(Atitude.SAIR, "Fica bem.", -1, () -> new Quadro("Te amo daqui até a lua, ida e volta!", "", f.carinho(), List.of()))));
	}

	private static boolean comida(ServerPlayer sp) {
		var inv = sp.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++)
			if (inv.getItem(i).has(DataComponents.FOOD)) {
				inv.getItem(i).shrink(1);
				return true;
			}
		return false;
	}

	static void esquecer() {
		CENAS.clear();
		LARES.clear();
		PROXIMA.clear();
	}
}
