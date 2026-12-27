package net.mcreator.modespiritismominecraft.espiritismo.lazer;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.Festas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Falante;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/** O que acontece nos parques, a cada hora. Só há cena onde alguém está vendo, e nada fica no mundo depois. */
@EventBusSubscriber
public final class Programa {
	/** Atividades, com começo e fim em tiques do dia (0 = 6 h). */
	enum Atividade {
		FUTEBOL("Futebol na quadra", 1000, 11500, Futebol::new), RODA("Roda de violão", 8000, 12500, RodaDeViolao::new), CINEMA("Cinema ao ar livre", 13800, 18500, Cinema::new), FEIRA("Feira livre", 500, 8500, Feira::new),
		FESTA("Festa", 2000, 13500, e -> new FestaNoParque(e, Calendario.Festa.ANIVERSARIO)), MURAL("Mural do parque", 0, 24000, Mural::new);

		final String nome;
		final int de, ate;
		final Function<Lugar, Momento> criar;

		Atividade(String nome, int de, int ate, Function<Lugar, Momento> criar) {
			this.nome = nome;
			this.de = de;
			this.ate = ate;
			this.criar = criar;
		}

		boolean hoje(ServerLevel l) {
			return switch (this) {
				case FEIRA -> Calendario.fimDeSemana(Cidades.dia(l));
				case FESTA -> Calendario.festa(l) != null;
				default -> true;
			};
		}

		boolean agora(ServerLevel l) {
			int h = hora(l);
			return h >= de && h < ate && hoje(l) && (this != CINEMA || !l.isRaining());
		}
	}

	private record Ativa(Atividade a, Momento m) {
	}

	private static final double VER = 56, LARGAR = 80;
	private static final List<Ativa> ATIVAS = new ArrayList<>();
	/** Lugares onde não coube, para não tentar de novo a cada segundo. */
	private static final Set<String> SEM_LUGAR = new LinkedHashSet<>();

	private Programa() {
	}

	static int hora(ServerLevel l) {
		return (int) Math.floorMod(l.getOverworldClockTime(), 24000L);
	}

	/** O parque mais perto, se estiver a menos de {@code max} blocos. */
	@Nullable
	static Lugar parque(ServerPlayer p, double max) {
		ServerLevel l = p.level();
		Malha.Cidade c = l.dimension() == Level.OVERWORLD ? Metropoles.em(l, p.blockPosition()) : null;
		if (c == null)
			return null;
		Lugar m = null;
		for (Urbanismo.Lote o : Urbanismo.de(c).lotes)
			if (o.modelo() == Modelo.PARQUE) {
				Lugar k = Lugar.de(l, c, o);
				double d = k.centro().subtract(p.position()).horizontalDistance();
				if (d < max) {
					max = d;
					m = k;
				}
			}
		return m;
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD)
			return;
		for (Iterator<Ativa> i = ATIVAS.iterator(); i.hasNext();) {
			Ativa a = i.next();
			if (l.getGameTime() % 20 == 3 && (!a.m.forcado && !a.a.agora(l) || a.m.perto(LARGAR).isEmpty())) {
				a.m.encerrar();
				i.remove();
			} else
				a.m.passar();
		}
		if (l.getGameTime() % 20 != 7)
			return;
		if (l.getGameTime() % 6000 == 7)
			SEM_LUGAR.clear();
		for (ServerPlayer p : l.players()) {
			if (p.isSpectator() && !p.isCreative() || p.connection == null)
				continue;
			Lugar e = parque(p, VER);
			if (e != null)
				for (Atividade a : Atividade.values())
					if (a.agora(l) && !(Festas.onde() != null && (a == Atividade.RODA || a == Atividade.FESTA)))
						comecar(a, e, false);
			perder(p);
			if (l.getGameTime() % 100 == 7)
				ambiente(p);
		}
	}

	/** Começa a atividade neste parque, se ainda não houver; devolve a cena, ou null se não coube. */
	@Nullable
	static Momento comecar(Atividade a, Lugar e, boolean forcado) {
		for (Ativa x : ATIVAS)
			if (x.a == a && x.m.em.equals(e))
				return x.m;
		String k = a + "@" + e.minX() + "," + e.minZ();
		if (!forcado && (SEM_LUGAR.contains(k) || !e.l().isPositionEntityTicking(BlockPos.containing(e.centro()))))
			return null;
		Calendario.Festa f = Calendario.festa(e.l());
		return por(a, a == Atividade.FESTA && f != null ? new FestaNoParque(e, f) : a.criar.apply(e), forcado) instanceof Momento m ? m : semLugar(k);
	}

	@Nullable
	private static Momento semLugar(String k) {
		SEM_LUGAR.add(k);
		return null;
	}

	@Nullable
	static Momento por(Atividade a, Momento m, boolean forcado) {
		m.forcado = forcado;
		if (!m.montar()) {
			m.encerrar();
			return null;
		}
		ATIVAS.add(new Ativa(a, m));
		return m;
	}

	static void tirar(Momento m) {
		m.encerrar();
		ATIVAS.removeIf(a -> a.m == m);
	}

	/** Ferramenta de testes: leva ao parque, acaba com o que houver nele e começa {@code qual} já. */
	public static boolean agora(ServerPlayer p, String qual, Calendario.@Nullable Festa festa) {
		Lugar e = parque(p, 4000);
		if (e == null)
			return false;
		Vec3 c = e.centro();
		if (c.subtract(p.position()).horizontalDistance() > 40) {
			Vec3 q = e.p(17, 0, 1);
			p.teleportTo(q.x, q.y, q.z);
			for (int x = e.minX() >> 4; x <= e.minX() + e.larg() >> 4; x++)
				for (int z = e.minZ() >> 4; z <= e.minZ() + e.fundo() >> 4; z++)
					e.l().getChunk(x, z);
		}
		Atividade a = Atividade.valueOf(qual);
		for (Ativa x : List.copyOf(ATIVAS))
			if (x.a == a || x.a != Atividade.MURAL && x.m.em.equals(e))
				tirar(x.m);
		return por(a, festa != null ? new FestaNoParque(e, festa) : a.criar.apply(e), true) != null;
	}

	/** Centro da cena que está acontecendo, para o robô de fotos. */
	@Nullable
	public static Vec3 onde(String qual) {
		for (Ativa a : ATIVAS)
			if (a.a.name().equals(qual))
				return a.m.meio();
		return null;
	}

	/** Lado da planta em coordenadas do mundo, para o robô de fotos. */
	@Nullable
	public static Vec3 lado(String qual, double dx, double dy, double dz) {
		for (Ativa a : ATIVAS)
			if (a.a.name().equals(qual))
				return a.m.meio().add(a.m.em.v(dx, dy, dz));
		return null;
	}

	// ================================================================ Bichos perdidos e sons

	/** Uma vez por dia, um bicho perdido na calçada, perto o bastante para ser ouvido. */
	private static void perder(ServerPlayer p) {
		int d = Cidades.dia(p.level());
		if (DadosNarrativa.valor(p, "bicho_dia", -1) >= d || !Estados.encarnado(p) || p.getRandom().nextInt(90) != 0)
			return;
		if (perderAgora(p) != null)
			DadosNarrativa.definir(p, "bicho_dia", d);
	}

	@Nullable
	public static BichoEntity perderAgora(ServerPlayer p) {
		ServerLevel l = p.level();
		Malha.Cidade c = Metropoles.em(l, p.blockPosition());
		if (c == null)
			return null;
		Urbanismo u = Urbanismo.de(c);
		int y = Metropoles.piso(l, c) + 1;
		for (int i = 0; i < 24; i++) {
			double a = p.getRandom().nextDouble() * Math.PI * 2, r = 9 + p.getRandom().nextInt(9);
			BlockPos b = BlockPos.containing(p.getX() + Math.cos(a) * r, y, p.getZ() + Math.sin(a) * r);
			if (u.chao(u.u(b.getX()), u.v(b.getZ())) != Urbanismo.CALCADA || !l.isLoaded(b) || !l.getBlockState(b).isAir() || !l.getBlockState(b.above()).isAir())
				continue;
			int[] q = p.getRandom().nextBoolean() ? u.maisPerto(Modelo.PARQUE, p.getX(), p.getZ()) : null;
			return BichoEntity.perdido(l, b.getBottomCenter(), p.getRandom().nextInt(BichoEntity.TIPOS.length), q == null ? null : new Vec3(q[0] + 0.5, y, q[1] + 0.5));
		}
		return null;
	}

	/** Conta ao cliente se ele está na cidade: é ele quem toca os sons. */
	private static void ambiente(ServerPlayer p) {
		CompoundTag t = new CompoundTag();
		Malha.Cidade c = Metropoles.em(p.level(), p.blockPosition());
		t.putBoolean("cidade", c != null);
		Vec3 f = onde("FEIRA");
		if (f != null) {
			t.putDouble("x", f.x);
			t.putDouble("y", f.y + 1);
			t.putDouble("z", f.z);
		}
		PacotesLazer.mandar(p, "som", t);
	}

	// ================================================================ Telas e pedidos

	static boolean podeProvar(ServerPlayer p) {
		return DadosNarrativa.valor(p, "festa_provou", -1) != Cidades.dia(p.level());
	}

	/** Abre o programa do dia. */
	public static void abrir(ServerPlayer p) {
		CompoundTag t = new CompoundTag();
		ServerLevel l = p.level();
		int d = Cidades.dia(l), h = hora(l), k = 0;
		t.putInt("dia", d);
		t.putString("data", Calendario.data(d));
		Lugar e = parque(p, 4000);
		t.putBoolean("parque", e != null);
		for (Atividade a : Atividade.values()) {
			if (a == Atividade.MURAL || !a.hoje(l))
				continue;
			Calendario.Festa f = a == Atividade.FESTA ? Calendario.festa(l) : null;
			t.putString("nome" + k, f == null ? a.nome : f.nome);
			t.putInt("de" + k, a.de);
			t.putInt("ate" + k, a.ate);
			t.putInt("estado" + k++, h < a.de ? 0 : h < a.ate ? 1 : 2);
		}
		t.putInt("n", k);
		PacotesLazer.mandar(p, "programa", t);
	}

	static void pedido(ServerPlayer p, PacotesLazer.Pedido m) {
		switch (m.acao()) {
			case "parque" -> {
				Lugar e = parque(p, 4000);
				if (e != null) {
					Vec3 q = e.p(17, 0, 1);
					Gps.ir(p, Mth.floor(q.x), Mth.floor(q.z));
				}
			}
			case "provar" -> {
				FestaNoParque f = null;
				for (Ativa a : ATIVAS)
					if (a.m instanceof FestaNoParque x && x.meio().distanceTo(p.position()) < 14)
						f = x;
				if (f == null || !podeProvar(p))
					return;
				DadosNarrativa.definir(p, "festa_provou", Cidades.dia(p.level()));
				ItemStack s = new ItemStack(RegistroLazer.COMIDAS.get(f.festa().comida).get());
				if (!p.getInventory().add(s))
					p.drop(s, false);
			}
			case "foto" -> foto(p, m.texto());
			default -> {
				if (m.acao().startsWith("bicho_") && p.level().getEntity(m.n()) instanceof BichoEntity b)
					b.pedido(p, m.acao().substring(6), m.texto());
			}
		}
	}

	/** Quem aparece na foto e onde ela foi tirada. O cliente manda os números das entidades que estão no quadro. */
	private static void foto(ServerPlayer p, String ids) {
		Set<String> nomes = new LinkedHashSet<>();
		for (String s : ids.split(",")) {
			if (nomes.size() >= 6 || s.isEmpty() || !s.chars().allMatch(Character::isDigit) || s.length() > 9)
				continue;
			Entity e = p.level().getEntity(Integer.parseInt(s));
			if (e == null || e.distanceTo(p) > 48 || net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade.ehEspirito(e))
				continue;
			if (e instanceof Falante f && f.pessoa() != null)
				nomes.add(f.pessoa().nomeCompleto());
			else if (e.hasCustomName() || e instanceof ServerPlayer)
				nomes.add(e.getName().getString());
		}
		CompoundTag t = new CompoundTag();
		Malha.Cidade c = p.level().dimension() == Level.OVERWORLD ? Metropoles.em(p.level(), p.blockPosition()) : null;
		Lugar e = parque(p, 34);
		t.putString("gente", String.join(", ", nomes));
		t.putString("lugar", c == null ? "" : (e != null ? "No parque de " : "Em ") + c.nome());
		Calendario.Festa f = Calendario.festa(p.level());
		t.putString("festa", f != null && onde("FESTA") != null && onde("FESTA").distanceTo(p.position()) < 24 ? f.nome : "");
		t.putString("data", Calendario.data(Cidades.dia(p.level())));
		PacotesLazer.mandar(p, "foto", t);
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("lazer").executes(c -> {
			ServerPlayer p = c.getSource().getPlayerOrException();
			if (p.level().dimension() != Level.OVERWORLD)
				p.sendOverlayMessage(Component.literal("O programa dos parques é da Terra."));
			else
				abrir(p);
			return 1;
		}));
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		ATIVAS.clear();
		SEM_LUGAR.clear();
	}

	/** O mural na entrada do parque: mostra o programa do dia. */
	private static final class Mural extends Momento {
		private Vec3 c = Vec3.ZERO;

		Mural(Lugar em) {
			super(em);
		}

		@Override
		boolean montar() {
			List<Vec3> v = em.vagas(20, 2, 2, 1, 2, 1, 14, new ArrayList<>());
			if (v.isEmpty())
				return false;
			c = v.getFirst();
			peca("mural", c, em.yaw(0, -1), 1F).usar(Programa::abrir);
			return true;
		}

		@Override
		void tick() {
		}

		@Override
		Vec3 meio() {
			return em.p(c.x, 0, c.z);
		}
	}
}
