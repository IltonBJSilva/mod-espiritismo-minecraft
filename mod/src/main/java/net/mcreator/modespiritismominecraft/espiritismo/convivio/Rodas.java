package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

import org.jspecify.annotations.Nullable;

import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ConfigTransito;

import java.util.ArrayList;
import java.util.List;

/** Moradores que se encontram na rua e param para conversar, com balões. Só perto de jogadores e poucas por vez. */
@EventBusSubscriber
public final class Rodas {
	private static final int INTERVALO = 10, PROCURAR = 40;
	private static final double PERTO = 3.4, VISTA = 26;

	private static final class Roda {
		final ServerLevel level;
		final Entity a, b;
		final Papo.Roteiro roteiro;
		int linha;
		long proxima;

		Roda(ServerLevel level, Entity a, Entity b, Papo.Roteiro roteiro) {
			this.level = level;
			this.a = a;
			this.b = b;
			this.roteiro = roteiro;
		}
	}

	private static final List<Roda> RODAS = new ArrayList<>();

	private Rodas() {
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.getGameTime() % INTERVALO != 0)
			return;
		Conversas.manter(l);
		RODAS.removeIf(r -> r.level == l && !seguir(r));
		int max = ConfigTransito.conversasPorJogador();
		if (max == 0 || l.getGameTime() % PROCURAR != 0)
			return;
		for (ServerPlayer p : l.players())
			if (!p.isSpectator() && l.getRandom().nextInt(2) == 0 && perto(p) < max)
				juntar(l, p, false);
	}

	private static int perto(ServerPlayer p) {
		int n = 0;
		for (Roda r : RODAS)
			if (r.level == p.level() && r.a.distanceTo(p) < VISTA + 8)
				n++;
		return n;
	}

	/** Procura duas pessoas próximas e livres em volta do jogador e as põe para conversar. */
	public static boolean juntar(ServerLevel l, ServerPlayer p, boolean longe) {
		List<Entity> v = l.getEntities((Entity) null, p.getBoundingBox().inflate(VISTA, 6, VISTA), e -> e instanceof Falante f && f.livre() && !Conversas.ocupado(e));
		double max = longe ? 9 : PERTO;
		for (int i = 0; i < v.size(); i++)
			for (int j = i + 1; j < v.size(); j++) {
				Entity a = v.get(i), b = v.get(j);
				double d = a.distanceTo(b);
				if (d > 0.8 && d < max && Math.abs(a.getY() - b.getY()) < 1.2 && veem(l, a, b))
					return comecar(l, a, b);
			}
		return false;
	}

	/** Sem parede nem vitrine no meio. */
	private static boolean veem(ServerLevel l, Entity a, Entity b) {
		return l.clip(new ClipContext(a.getEyePosition(), b.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a)).getType() == HitResult.Type.MISS;
	}

	public static boolean comecar(ServerLevel l, Entity a, Entity b) {
		Pessoa pa = ((Falante) a).pessoa(), pb = ((Falante) b).pessoa();
		if (pa == null || pb == null || pa.id() == pb.id() || envolvida(a) != null || envolvida(b) != null)
			return false;
		RandomSource r = l.getRandom();
		Pessoa.Laco laco = Vida.laco(l, a.position(), pa, pb);
		Familia f = laco == Pessoa.Laco.PARENTE ? Familias.de(l, a.position(), pa) : null;
		String pb2 = f == null ? "" : f.parentesco(pa, pb), pa2 = f == null ? "" : f.parentesco(pb, pa);
		Roda n = new Roda(l, a, b, !pb2.isEmpty() ? Papo.emFamilia(pa, pb, pb2, pa2, r) : Papo.gerar(laco, pa, pb, l.isRainingAt(a.blockPosition().above()), l.isDarkOutside(), Cidades.noticia(l, a.position(), r, pa, pb), r));
		RODAS.add(n);
		return seguir(n);
	}

	/** Próxima fala, se já for hora. Devolve false quando a conversa terminou. */
	private static boolean seguir(Roda r) {
		if (!r.a.isAlive() || !r.b.isAlive() || r.a.isRemoved() || r.b.isRemoved() || r.a.distanceTo(r.b) > 12) {
			soltar(r);
			return false;
		}
		long agora = r.level.getGameTime();
		((Falante) r.a).parar(r.b.position(), 30);
		((Falante) r.b).parar(r.a.position(), 30);
		if (agora < r.proxima)
			return true;
		List<Papo.Linha> l = r.roteiro.linhas();
		if (r.linha >= l.size()) {
			if (r.roteiro.atrito()) {
				Pessoa a = ((Falante) r.a).pessoa(), b = ((Falante) r.b).pessoa();
				Vida.entender(r.level, r.a.position(), a, b, r.roteiro.paz());
				if (r.roteiro.paz()) {
					Cidades.noticiar(r.level, r.a.position(), a.nomeCompleto() + " e " + b.nomeCompleto() + " fizeram as pazes no meio da rua.");
					r.level.sendParticles(ParticleTypes.HEART, (r.a.getX() + r.b.getX()) / 2, r.a.getY() + 2, (r.a.getZ() + r.b.getZ()) / 2, 3, 0.3, 0.2, 0.3, 0);
				} else
					Cidades.noticiar(r.level, r.a.position(), a.nomeCompleto() + " e " + b.nomeCompleto() + " se desentenderam na rua. Tomara que se acertem.");
			}
			soltar(r);
			return false;
		}
		Papo.Linha x = l.get(r.linha++);
		int ticks = duracao(x.texto());
		r.proxima = agora + ticks;
		Entity quem = x.primeiro() ? r.a : r.b;
		balao(quem, x.texto(), ticks + 12, !r.roteiro.atrito() ? 0 : r.roteiro.paz() && r.linha > 4 ? 2 : 1);
		if (r.linha % 2 == 1)
			Sons.conversa(quem);
		return true;
	}

	static int duracao(String texto) {
		return Math.clamp(34 + texto.length() * 11 / 10, 45, 130);
	}

	public static void balao(Entity quem, String texto, int ticks, int tom) {
		if (!(quem.level() instanceof net.minecraft.server.level.ServerLevel l))
			return;
		var b = new PacotesConvivio.Balao(quem.getId(), texto, ticks, tom);
		for (var p : l.getChunkSource().chunkMap.getPlayersWatching(quem))
			if (p.connection != null && p.connection.hasChannel(b)) // quem não tem o mod (ou um jogador de teste) não recebe balões
				PacketDistributor.sendToPlayer(p, b);
	}

	private static void soltar(Roda r) {
		if (r.a instanceof Falante f && !r.a.isRemoved())
			f.parar(r.b.position(), 0);
		if (r.b instanceof Falante f && !r.b.isRemoved())
			f.parar(r.a.position(), 0);
	}

	@Nullable
	private static Roda envolvida(Entity e) {
		for (Roda r : RODAS)
			if (r.a == e || r.b == e)
				return r;
		return null;
	}

	public static boolean conversando(Entity e) {
		return envolvida(e) != null;
	}

	/** Com quem {@code e} está conversando na rua, ou null. */
	@Nullable
	static Entity outro(Entity e) {
		Roda r = envolvida(e);
		return r == null ? null : r.a == e ? r.b : r.a;
	}

	/** É uma conversa azeda? */
	static boolean atrito(Entity e) {
		Roda r = envolvida(e);
		return r != null && r.roteiro.atrito();
	}

	/** O jogador chamou um dos dois: a conversa deles para. */
	static void interromper(Entity e) {
		Roda r = envolvida(e);
		if (r != null) {
			RODAS.remove(r);
			soltar(r);
		}
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		RODAS.clear();
	}
}
