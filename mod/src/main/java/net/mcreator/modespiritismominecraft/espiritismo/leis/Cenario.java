package net.mcreator.modespiritismominecraft.espiritismo.leis;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.Festas;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.lazer.AderecoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Uma cena pequena armada perto de um jogador: alguém chega, chama e espera. No máximo uma por jogador, nada dela se salva,
 * e quem passa direto não perde nada: a pessoa espera um tempo e segue a vida.
 */
@EventBusSubscriber
public final class Cenario {
	/** Quanto a pessoa espera, em ticks. */
	private static final int ESPERA = 2400, DESPEDIDA = 160;
	private static final Map<UUID, Cenario> ATIVOS = new HashMap<>();

	private final ServerLevel l;
	private final UUID dono;
	private final Vec3 centro, frente, lado;
	private final float yaw;
	private final FiguraEntity principal;
	private final @Nullable FiguraEntity outro;
	private final List<AderecoEntity> pecas = new ArrayList<>();
	private final String chamado;
	private long fim, balao;
	private boolean feito, indo;

	private Cenario(ServerLevel l, UUID dono, Vec3 centro, float yaw, FiguraEntity principal, @Nullable FiguraEntity outro, String chamado) {
		this.l = l;
		this.dono = dono;
		this.centro = centro;
		this.yaw = yaw;
		this.frente = Vec3.directionFromRotation(0, yaw);
		this.lado = Vec3.directionFromRotation(0, yaw + 90);
		this.principal = principal;
		this.outro = outro;
		this.chamado = chamado;
		fim = l.getGameTime() + ESPERA;
		balao = l.getGameTime() + 20;
	}

	@Nullable
	public static Cenario de(ServerPlayer p) {
		return ATIVOS.get(p.getUUID());
	}

	public FiguraEntity principal() {
		return principal;
	}

	@Nullable
	public FiguraEntity outro() {
		return outro;
	}

	public List<String> modelos() {
		return pecas.stream().map(AderecoEntity::modelo).toList();
	}

	public boolean feito() {
		return feito;
	}

	/** Arma a cena; null se não há um bom lugar à vista. {@code longe}: aceita também lugar coberto (ferramenta e testes). */
	@Nullable
	public static Cenario montar(ServerPlayer p, Pessoa quem, @Nullable Pessoa outra, List<Situacao.Peca> pecas, String chamado, boolean longe, Consumer<ServerPlayer> falar) {
		ServerLevel l = p.level();
		Vec3 c = lugar(p, longe);
		if (c == null)
			return null;
		retirar(p);
		Vec3 d = p.position().subtract(c);
		float yaw = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
		Vec3 tras = Vec3.directionFromRotation(0, yaw).scale(-1), chega = c;
		for (int i = 1; i <= 5 && Festas.livre(l, c.add(tras.scale(i))); i++)
			chega = c.add(tras.scale(i));
		FiguraEntity f = FiguraEntity.criar(l, chega, yaw, quem, FiguraEntity.Pose.EM_PE, false);
		if (f == null)
			return null;
		f.manter(80);
		if (chega != c)
			f.ir(c, 0.11);
		FiguraEntity o = null;
		if (outra != null) {
			Vec3 x = c.add(Vec3.directionFromRotation(0, yaw + 90).scale(-1.5)).add(tras.scale(0.6));
			o = FiguraEntity.criar(l, Festas.livre(l, x) ? x : c.add(tras.scale(0.9)), yaw, outra, FiguraEntity.Pose.EM_PE, false);
			if (o == null) { // borda de terreno ainda parado: melhor tentar depois do que armar pela metade
				f.discard();
				return null;
			}
			o.manter(80);
		}
		Cenario s = new Cenario(l, p.getUUID(), c, yaw, f, o, chamado);
		Consumer<ServerPlayer> soDono = sp -> {
			if (sp.getUUID().equals(s.dono) && !s.indo)
				falar.accept(sp);
		};
		f.papel(soDono);
		if (o != null)
			o.papel(soDono);
		s.arrumar(pecas);
		if (s.pecas.size() < pecas.size()) {
			s.sumir();
			return null;
		}
		ATIVOS.put(p.getUUID(), s);
		return s;
	}

	/** Troca o que há em volta. */
	public void arrumar(List<Situacao.Peca> novas) {
		boolean troca = !pecas.isEmpty();
		pecas.forEach(a -> a.discard());
		pecas.clear();
		for (Situacao.Peca q : novas) {
			Vec3 x = centro.add(lado.scale(q.lado())).add(frente.scale(q.frente()));
			AderecoEntity a = AderecoEntity.criar(l, "espiritismo_leis:" + q.modelo(), x, yaw, q.escala());
			if (a == null)
				continue;
			a.manter(80);
			pecas.add(a);
			if (troca)
				l.sendParticles(ParticleTypes.HAPPY_VILLAGER, x.x, x.y + 0.6, x.z, 10, 0.5, 0.4, 0.5, 0);
		}
		if (troca)
			l.playSound(null, BlockPos.containing(centro), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.7F, 1.1F);
	}

	/** O principal já foi dito: a pessoa fica mais um pouco e vai embora. */
	public void concluir() {
		feito = true;
		fim = l.getGameTime() + DESPEDIDA;
	}

	/** Lugar plano, livre e à vista, a poucos passos; primeiro onde o jogador não está olhando. */
	@Nullable
	private static Vec3 lugar(ServerPlayer p, boolean longe) {
		ServerLevel l = p.level();
		RandomSource r = l.getRandom();
		Vec3 olhar = Vec3.directionFromRotation(0, p.getYRot());
		var cidade = Metropoles.em(l, p.blockPosition());
		Urbanismo u = cidade == null ? null : Urbanismo.de(cidade);
		for (int volta = 0; volta < 2; volta++)
			for (int i = 0; i < 28; i++) {
				Vec3 d = Vec3.directionFromRotation(0, r.nextFloat() * 360);
				if (volta == 0 && d.dot(olhar) > 0.35)
					continue;
				Vec3 a = p.position().add(d.scale(4.5 + r.nextDouble() * 3.5));
				for (int y = 2; y >= -3; y--) {
					Vec3 c = new Vec3(a.x, p.getBlockY() + y, a.z);
					if (!Festas.livre(l, c))
						continue;
					BlockPos b = BlockPos.containing(c);
					Vec3 s = new Vec3(-d.z, 0, d.x);
					boolean ok = (longe || l.canSeeSky(b)) && Festas.livre(l, c.add(s.scale(1.6))) && Festas.livre(l, c.add(s.scale(-1.6))) && Festas.livre(l, c.subtract(d.scale(1.2)))
							&& (u == null || u.chao(u.u(b.getX()), u.v(b.getZ())) <= 2 && u.chao(u.u(b.getX() + (int) Math.round(s.x * 2)), u.v(b.getZ() + (int) Math.round(s.z * 2))) <= 2)
							&& l.clip(new ClipContext(p.getEyePosition(), c.add(0, 1.3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS;
					if (ok)
						return c;
					break;
				}
			}
		return null;
	}

	private void sumir() {
		principal.discard();
		if (outro != null)
			outro.discard();
		pecas.forEach(a -> a.discard());
	}

	/** Desfaz a cena do jogador na hora. */
	public static void retirar(ServerPlayer p) {
		Cenario s = ATIVOS.remove(p.getUUID());
		if (s != null)
			s.sumir();
	}

	/** Devolve false quando a cena acabou. */
	private boolean seguir(@Nullable ServerPlayer p, long agora) {
		if (p == null || p.level() != l || principal.isRemoved() || p.distanceToSqr(centro) > 44 * 44)
			return false;
		boolean conversa = Conversas.ocupado(principal);
		if (conversa)
			fim = Math.max(fim, agora + 60);
		if (agora >= fim) {
			if (indo)
				return false;
			// Vai embora andando, se houver por onde.
			indo = true;
			Vec3 c = centro;
			for (int i = 1; i <= 7 && Festas.livre(l, centro.subtract(frente.scale(i))); i++)
				c = centro.subtract(frente.scale(i));
			if (c == centro)
				return false;
			principal.ir(c, 0.12);
			fim = agora + 60;
		}
		principal.manter(80);
		if (outro != null) {
			outro.manter(80);
			outro.olhar(p.position());
		}
		pecas.forEach(a -> a.manter(80));
		if (!indo && principal.parada())
			principal.olhar(p.position());
		if (!feito && !conversa && agora >= balao && p.distanceToSqr(principal) < 18 * 18) {
			Rodas.balao(principal, chamado, 90, 0);
			balao = agora + 200;
		}
		return true;
	}

	@SubscribeEvent
	public static void aoPassarTick(ServerTickEvent.Post event) {
		if (ATIVOS.isEmpty() || event.getServer().getTickCount() % 10 != 3)
			return;
		ATIVOS.values().removeIf(s -> {
			if (s.seguir(event.getServer().getPlayerList().getPlayer(s.dono), s.l.getGameTime()))
				return false;
			s.sumir();
			return true;
		});
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			retirar(p);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		ATIVOS.clear();
	}
}
