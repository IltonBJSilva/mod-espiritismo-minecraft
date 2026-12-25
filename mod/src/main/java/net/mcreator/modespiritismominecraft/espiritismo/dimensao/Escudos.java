package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Escudo dos postos do Umbral: uma cúpula em volta de cada posto concluído. Quem vem agredir (monstros, obsessores,
 * zombeteiros) não passa: é empurrado para fora, sem dano. Quem sofre pode entrar. Dentro, a perturbação baixa e as
 * necessidades param de subir.
 * <p>
 * Fontes: barreiras magnéticas e faixas da Casa Transitória (Obreiros da Vida Eterna, caps. 4 e 10) e defesas que
 * assustam sem ferir, "de socorro e não de extermínio" (Os Mensageiros, cap. 20). A cúpula visível é do jogo,
 * inspirada no visual do trailer de Nosso Lar 3.
 */
public final class Escudos {
	/** {@code centro}: centro do piso do posto. */
	public record Escudo(int indice, BlockPos centro, int raio, int tamanho) {
		double distancia(Vec3 p) {
			return Math.sqrt(centro.getCenter().distanceToSqr(p));
		}

		boolean contem(Vec3 p) {
			return distancia(p) <= raio;
		}
	}

	private static final int ALCANCE_JOGADOR = 96, RECARGA_PULSO = 12, RECARGA_SOM = 120;
	private static final Map<ResourceKey<Level>, List<Escudo>> CACHE = new HashMap<>();
	private static final Map<UUID, List<Escudo>> ENVIADOS = new HashMap<>();
	/** Índice do escudo em que cada jogador está (ausente = fora). */
	private static final Map<UUID, Integer> DENTRO = new HashMap<>();
	private static final Map<Integer, Long> ULTIMO_PULSO = new HashMap<>(), ULTIMO_SOM = new HashMap<>();

	private Escudos() {
	}

	/** Cúpulas ativas (postos do traçado novo já concluídos). */
	public static List<Escudo> lista(ServerLevel level) {
		return CACHE.computeIfAbsent(level.dimension(), k -> {
			List<Escudo> r = new ArrayList<>();
			for (int i = 0; i < 100; i++) {
				int[] g = ConstrucoesUmbral.registro(level, i);
				if (g != null && g[4] >= ConstrucoesUmbral.VERSAO && ConstrucoesUmbral.concluido(level, i))
					r.add(new Escudo(i, new BlockPos(g[0], g[1], g[2]), ConstrucoesUmbral.raioEscudo(g[3]), g[3]));
			}
			return List.copyOf(r);
		});
	}

	static void esquecer(ServerLevel level) {
		CACHE.remove(level.dimension());
	}

	static void esquecer(ServerPlayer p) {
		ENVIADOS.remove(p.getUUID());
		DENTRO.remove(p.getUUID());
	}

	static void aoPararServidor() {
		CACHE.clear();
		ENVIADOS.clear();
		DENTRO.clear();
		ULTIMO_PULSO.clear();
		ULTIMO_SOM.clear();
	}

	/** Escudo que cobre a posição, ou null. */
	public static Escudo em(ServerLevel level, Vec3 pos) {
		for (Escudo e : lista(level))
			if (e.contem(pos))
				return e;
		return null;
	}

	/** A posição está protegida por algum escudo? */
	public static boolean protegido(ServerLevel level, BlockPos pos) {
		return em(level, pos.getCenter()) != null;
	}

	/** Quem a defesa afasta: só quem vem agredir ou zombar. O Espírito sofredor pode entrar: é a ele que o posto serve. */
	public static boolean barrado(Entity e) {
		if (e instanceof EspiritoEntity s)
			return s.tipo() == EspiritoEntity.Tipo.OBSESSOR || s.tipo() == EspiritoEntity.Tipo.ZOMBETEIRO;
		return e instanceof Enemy;
	}

	// ---------------------------------------------------------------- Tick

	static void tick(ServerLevel level) {
		long t = level.getGameTime();
		if (t % 2 == 0)
			for (Escudo e : lista(level))
				if (level.players().stream().anyMatch(p -> e.distancia(p.position()) < e.raio() + ALCANCE_JOGADOR))
					afastar(level, e);
		if (t % 10 == 0)
			for (ServerPlayer p : level.players())
				jogador(level, p);
	}

	/** Empurra para fora tudo o que a defesa barra. Nunca causa dano. */
	public static void afastar(ServerLevel level, Escudo e) {
		Vec3 c = e.centro().getCenter();
		for (Entity x : level.getEntitiesOfClass(Entity.class, new AABB(e.centro()).inflate(e.raio() + 2), x -> barrado(x) || x instanceof Projectile pr && pr.getOwner() != null && barrado(pr.getOwner()))) {
			double d = e.distancia(x.position());
			if (d > e.raio() + 1)
				continue;
			Vec3 fora = x.position().subtract(c);
			fora = fora.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : fora.normalize();
			Vec3 toque = c.add(fora.scale(e.raio()));
			if (x instanceof Projectile) {
				x.setPos(c.add(fora.scale(e.raio() + 1.5)));
				x.setDeltaMovement(fora.scale(0.2));
			} else if (x instanceof EspiritoEntity) {
				// Flutua e atravessa paredes: é conduzido para fora aos poucos.
				Vec3 novo = c.add(fora.scale(Math.min(d + 1.5, e.raio() + 1.5)));
				x.setPos(novo.x, novo.y, novo.z);
				x.setDeltaMovement(Vec3.ZERO);
			} else {
				Vec3 h = new Vec3(fora.x, 0, fora.z);
				h = h.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : h.normalize();
				double nx = c.x + h.x * (e.raio() + 1.5), nz = c.z + h.z * (e.raio() + 1.5), ny = x.getY();
				if (!level.isLoaded(BlockPos.containing(nx, ny, nz)))
					continue;
				// Do lado de fora, sempre com os pés no chão e sem ficar dentro de um bloco.
				if (d < e.raio() - 3 || !level.noBlockCollision(x, x.getBoundingBox().move(nx - x.getX(), 0, nz - x.getZ())))
					ny = ConstrucoesUmbral.altura(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(nx), (int) Math.floor(nz));
				x.teleportTo(nx, ny, nz);
				x.setDeltaMovement(h.x * 0.2, 0.05, h.z * 0.2);
				x.fallDistance = 0;
			}
			if (x instanceof Mob m) {
				m.setTarget(null);
				m.getNavigation().stop();
			}
			pulso(level, e, toque, true);
		}
	}

	/** Clarão no ponto tocado; som leve só quando algo é afastado. No máximo um a cada {@link #RECARGA_PULSO} ticks por escudo. */
	private static void pulso(ServerLevel level, Escudo e, Vec3 toque, boolean som) {
		long agora = level.getGameTime();
		Long antes = ULTIMO_PULSO.get(e.indice());
		if (antes != null && agora >= antes && agora - antes < RECARGA_PULSO)
			return;
		ULTIMO_PULSO.put(e.indice(), agora);
		level.sendParticles(ParticleTypes.END_ROD, toque.x, toque.y, toque.z, 8, 0.4, 0.6, 0.4, 0.02);
		Long ultimo = ULTIMO_SOM.get(e.indice());
		if (som && (ultimo == null || agora < ultimo || agora - ultimo >= RECARGA_SOM)) {
			ULTIMO_SOM.put(e.indice(), agora);
			Sons.escudoPulso(level, BlockPos.containing(toque));
		}
		Vec3 dir = toque.subtract(e.centro().getCenter()).normalize();
		PacotesEscudo.Pulso msg = new PacotesEscudo.Pulso(e.indice(), (float) dir.x, (float) dir.y, (float) dir.z);
		for (ServerPlayer p : level.players())
			if (e.distancia(p.position()) < e.raio() + ALCANCE_JOGADOR)
				PacotesUmbral.enviar(p, msg);
	}

	private static void jogador(ServerLevel level, ServerPlayer p) {
		List<Escudo> atuais = lista(level);
		if (!atuais.equals(ENVIADOS.get(p.getUUID()))) {
			ENVIADOS.put(p.getUUID(), atuais);
			PacotesUmbral.enviar(p, PacotesEscudo.lista(atuais));
		}
		if (p.isSpectator())
			return;
		Escudo e = em(level, p.position());
		Integer antes = e == null ? DENTRO.remove(p.getUUID()) : DENTRO.put(p.getUUID(), e.indice());
		if (e != null && (antes == null || antes != e.indice())) {
			if (e.distancia(p.position()) > e.raio() - 6)
				pulso(level, e, p.position().add(0, 1, 0), false);
			orientar(p, e);
		} else if (e == null && antes != null)
			p.sendOverlayMessage(Component.literal("Você deixou o escudo do posto. A luz continua acesa: volte quando quiser.").withStyle(ChatFormatting.GRAY));
	}

	/** Ao chegar: o que é, o que fazer, como ir embora. Texto completo só na primeira vez em cada tipo de posto. */
	static void orientar(ServerPlayer p, Escudo e) {
		String nome = nome(e.indice(), e.tamanho());
		p.sendOverlayMessage(Component.literal(nome + " — aqui dentro você está protegido.").withStyle(ChatFormatting.AQUA));
		if (!DadosNarrativa.marcar(p, "escudo:" + (e.tamanho() < ConstrucoesUmbral.T_CASTELO ? "avancado" : e.tamanho() == ConstrucoesUmbral.T_CASTELO ? "castelo" : "transitoria")))
			return;
		linha(p, ChatFormatting.AQUA, nome + ". " + switch (e.tamanho()) {
			case ConstrucoesUmbral.T_CASTELO -> "Uma casa de socorro grande, com muralha, enfermaria, refeitório e pomar.";
			case ConstrucoesUmbral.T_TRANSITORIA -> "Um abrigo para quem está de passagem, com enfermaria e sala de prece.";
			default -> "Um refúgio pequeno no caminho, com leitos, água e caldo.";
		});
		linha(p, ChatFormatting.WHITE, "O escudo afasta quem vem agredir, sem ferir ninguém. Quem sofre pode entrar.");
		linha(p, ChatFormatting.WHITE, switch (e.tamanho()) {
			case ConstrucoesUmbral.T_CASTELO -> "O que fazer: clique num leito para repousar, sirva-se no caldeirão do refeitório, fale com um socorrista. As placas indicam cada sala.";
			case ConstrucoesUmbral.T_TRANSITORIA -> "O que fazer: repouse num leito, sirva-se do caldo, clique na agulha de aviso do átrio e nos geradores do pátio para conhecer a defesa.";
			default -> "O que fazer: repouse num leito e sirva-se de água e caldo nos caldeirões.";
		});
		linha(p, ChatFormatting.GRAY, "Para ir embora: saia quando quiser, a passagem fica sempre aberta. Sereno, use o atril do ponto de conversa para a saída acompanhada até Nosso Lar.");
	}

	public static String nome(int indice, int tamanho) {
		return tamanho == ConstrucoesUmbral.T_CASTELO ? "Posto de Socorro Central" : tamanho == ConstrucoesUmbral.T_TRANSITORIA ? "Casa Transitória" : "Posto avançado nº " + indice;
	}

	private static void linha(ServerPlayer p, ChatFormatting cor, String s) {
		p.sendSystemMessage(Component.literal(s).withStyle(cor));
	}
}
