package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.ConstrucoesUmbral;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem.Plano;

import javax.annotation.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Aparecimento controlado: um personagem de cada por nível, criado só quando um jogador chega perto do lugar dele e no
 * máximo UM por verificação. O UUID oficial fica num attachment do nível ({@link RegistroPersonagens#OFICIAIS}); qualquer
 * cópia que tente entrar com o oficial carregado é recusada. Se o oficial está descarregado (outra casa, traçado novo da
 * colônia), quem está perto do jogador passa a ser o oficial e o antigo é recusado quando o seu chunk voltar.
 */
public final class Aparecimento {
	private Aparecimento() {
	}

	public static final int INTERVALO = 60, RAIO = 56, RAIO_PERDIDO = 64;
	private static final String GALERIA = "#galeria_centro";

	public static void tick(Player p) {
		if (!(p.level() instanceof ServerLevel l) || p.isSpectator())
			return;
		if (l.dimension() == Planos.NOSSO_LAR)
			umDoPlano(l, p, Plano.NOSSO_LAR);
		else if (l.dimension() == Planos.UMBRAL)
			umDoPlano(l, p, Plano.UMBRAL);
		else if (l == l.getServer().overworld())
			terra(l, p);
	}

	private static void umDoPlano(ServerLevel l, Player p, Plano plano) {
		for (Personagem x : Personagens.doPlano(plano)) {
			BlockPos alvo = posicao(l, x);
			if (alvo == null || distH2(p, alvo) > RAIO * RAIO || !l.isPositionEntityTicking(alvo))
				continue;
			boolean havia = oficial(l, x.id()) != null;
			if (garantir(l, x, alvo) != null && !havia)
				return;
		}
	}

	private static void terra(ServerLevel l, Player p) {
		Lugares.Lugar lugar = Lugares.atual(p);
		if (lugar == null)
			return;
		BlockPos alvo = ancora(l, p, lugar.id());
		if (lugar.id().equals("centro") && Jornada.centro(l) != null && Jornada.centro(l).distSqr(p.blockPosition()) < 32 * 32)
			galeria(l, Jornada.centro(l));
		for (Personagem x : Personagens.doPlano(Plano.TERRA)) {
			if (!x.local().equals(lugar.id()))
				continue;
			boolean havia = oficial(l, x.id()) != null;
			if (garantir(l, x, alvo) != null && !havia)
				return;
		}
	}

	/** Na Terra: perto de quem já mora no lugar; no Centro do tutorial, no salão; senão, onde o jogador está. */
	private static BlockPos ancora(ServerLevel l, Player p, String lugar) {
		BlockPos porta = Jornada.centro(l);
		if (lugar.equals("centro") && porta != null && porta.distSqr(p.blockPosition()) < 32 * 32)
			return porta.south(5);
		String morador = switch (lugar) {
			case "casa_kardec" -> "allan_kardec";
			case "mansao" -> "divaldo_franco";
			default -> "dirigente";
		};
		var tipo = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath(RegistroPersonagens.MODID, morador)).orElse(null);
		if (tipo != null)
			for (Entity e : l.getEntities(tipo, p.getBoundingBox().inflate(48, 12, 48), e -> true))
				return e.blockPosition();
		return p.blockPosition();
	}

	/** Lugar do personagem em Nosso Lar ou no Umbral; null se ainda não foi construído (ou se ele é da Terra). */
	@Nullable
	public static BlockPos posicao(ServerLevel l, Personagem x) {
		if (x.plano() == Plano.NOSSO_LAR && l.dimension() == Planos.NOSSO_LAR) {
			BlockPos b = ColoniaApi.local(l, x.local());
			return b != null ? b : ColoniaApi.local(l, "praca");
		}
		if (x.plano() == Plano.UMBRAL && l.dimension() == Planos.UMBRAL) {
			int i = Integer.parseInt(x.local());
			return ConstrucoesUmbral.concluido(l, i) ? Planos.ponto(l, "posto_" + i) : null;
		}
		return null;
	}

	// ---------------------------------------------------------------- Um de cada

	public static Map<String, String> registro(ServerLevel l) {
		return l.getData(RegistroPersonagens.OFICIAIS);
	}

	private static void registrar(ServerLevel l, String id, @Nullable String uuid) {
		Map<String, String> m = new HashMap<>(registro(l));
		if (uuid == null)
			m.remove(id);
		else
			m.put(id, uuid);
		l.setData(RegistroPersonagens.OFICIAIS, m);
	}

	@Nullable
	public static PersonagemEntity oficial(ServerLevel l, String id) {
		String u = registro(l).get(id);
		if (u == null)
			return null;
		try {
			return l.getEntity(UUID.fromString(u)) instanceof PersonagemEntity e && e.isAlive() && id.equals(e.personagemId()) ? e : null;
		} catch (IllegalArgumentException ex) {
			return null;
		}
	}

	/** Garante UM personagem perto de {@code alvo}. Idempotente. Devolve null se não há onde pôr. */
	@Nullable
	public static PersonagemEntity garantir(ServerLevel l, Personagem x, BlockPos alvo) {
		PersonagemEntity e = oficial(l, x.id());
		if (e != null) {
			// O lugar mudou (ex.: novo traçado da colônia): volta quando ninguém está olhando.
			if (e.blockPosition().distSqr(alvo) > RAIO_PERDIDO * RAIO_PERDIDO && l.getNearestPlayer(e, 24) == null) {
				BlockPos pos = chao(l, alvo, l.getRandom(), 4);
				if (pos != null)
					e.morarEm(pos, e.getYRot());
			}
			return e;
		}
		for (PersonagemEntity o : l.getEntitiesOfClass(PersonagemEntity.class, new AABB(alvo).inflate(48), o -> o.isAlive() && x.id().equals(o.personagemId()))) {
			registrar(l, x.id(), o.getStringUUID());
			return o;
		}
		BlockPos pos = chao(l, alvo, l.getRandom(), 4);
		PersonagemEntity novo = pos == null ? null : RegistroPersonagens.PERSONAGEM.get().create(l, EntitySpawnReason.EVENT);
		if (novo == null)
			return null;
		novo.definir(x);
		novo.morarEm(pos, l.getRandom().nextFloat() * 360F);
		registrar(l, x.id(), novo.getStringUUID()); // antes de entrar: a checagem de duplicata aceita
		if (!l.addFreshEntity(novo)) {
			registrar(l, x.id(), null);
			return null;
		}
		return novo;
	}

	/** Esta entidade é uma cópia e não deve entrar no nível? */
	public static boolean duplicata(ServerLevel l, PersonagemEntity e) {
		String id = e.personagemId(), u = registro(l).get(id);
		if (id.isEmpty() || e.getStringUUID().equals(u))
			return false;
		if (u != null && oficial(l, id) != null)
			return true;
		registrar(l, id, e.getStringUUID());
		return false;
	}

	/** Morto ou removido de verdade (não só descarregado): libera a vaga. */
	public static void aoSair(ServerLevel l, PersonagemEntity e) {
		Entity.RemovalReason r = e.getRemovalReason();
		if (r != null && r.shouldDestroy() && e.getStringUUID().equals(registro(l).get(e.personagemId())))
			registrar(l, e.personagemId(), null);
	}

	/** Chão livre mais próximo da ALTURA de {@code base} (assim não cai no telhado nem no andar de baixo). */
	@Nullable
	static BlockPos chao(ServerLevel l, BlockPos base, RandomSource r, int raio) {
		for (int t = 0; t < 24; t++) {
			int x = base.getX() + r.nextInt(raio * 2 + 1) - raio, z = base.getZ() + r.nextInt(raio * 2 + 1) - raio;
			for (int dy : new int[]{0, 1, -1, 2, -2, 3, -3}) {
				BlockPos p = new BlockPos(x, base.getY() + dy, z);
				if (l.isLoaded(p) && cabe(l, p) && l.getEntitiesOfClass(PersonagemEntity.class, new AABB(p).inflate(1)).isEmpty())
					return p;
			}
		}
		return cabe(l, base) ? base : null;
	}

	private static boolean cabe(ServerLevel l, BlockPos p) {
		return l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP) && livre(l, p) && livre(l, p.above());
	}

	private static boolean livre(ServerLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		return s.getCollisionShape(l, p).isEmpty() && s.getFluidState().isEmpty();
	}

	private static double distH2(Player p, BlockPos c) {
		double dx = p.getX() - (c.getX() + 0.5), dz = p.getZ() - (c.getZ() + 0.5);
		return dx * dx + dz * dz;
	}

	// ---------------------------------------------------------------- Galeria do Centro

	/**
	 * Pendura UMA única vez os 12 primeiros retratos nas paredes laterais do salão do Centro do tutorial (só em bloco
	 * vazio com parede firme atrás). Quem os retirar ou trocar não os verá voltar.
	 */
	public static int galeria(ServerLevel l, BlockPos porta) {
		BlockPos o = porta.offset(-6, -1, 0);
		if (registro(l).containsKey(GALERIA) || !l.isPositionEntityTicking(o) || !l.isPositionEntityTicking(o.offset(12, 0, 10)))
			return 0;
		registrar(l, GALERIA, "1");
		return pendurar(l, o);
	}

	static int pendurar(ServerLevel l, BlockPos o) {
		int i = 0, postos = 0;
		for (Direction olha : List.of(Direction.EAST, Direction.WEST))
			for (int y : new int[]{3, 2})
				for (int z = 4; z <= 6; z++, i++) {
					BlockPos p = o.offset(olha == Direction.EAST ? 1 : 11, y, z), parede = p.relative(olha.getOpposite());
					if (!l.getBlockState(p).isAir() || !l.getBlockState(parede).isFaceSturdy(l, parede, olha))
						continue;
					l.setBlockAndUpdate(p, RegistroPersonagens.RETRATO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, olha).setValue(RetratoBlock.PIONEIRO, i));
					postos++;
				}
		return postos;
	}

	static boolean viuRetrato(Player p, int i) {
		return DadosNarrativa.tem(p, "galeria:" + Pioneiros.get(i).textura());
	}
}
