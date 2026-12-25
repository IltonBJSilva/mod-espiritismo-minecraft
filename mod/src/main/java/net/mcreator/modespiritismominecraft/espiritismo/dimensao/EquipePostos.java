package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Equipe dos postos: socorristas fixos, assistidos nos leitos e a ronda — uma fila curta de socorristas de capa branca
 * com bastões de luz que sai pelo portão, contorna a defesa por dentro do escudo e volta (caminho da ronda: Os
 * Mensageiros, cap. 20; capas e bastões: visual inspirado no trailer de Nosso Lar 3). Só existe com jogador perto.
 */
final class EquipePostos {
	static final String TAG_RONDA = "espiritismo_ronda", TAG_PACIENTE = "posto_paciente";
	static final int TAMANHO_FILA = 4, INTERVALO = 4 * 60 * 20, PRIMEIRA = 20 * 20;
	private static final double PASSO = 0.12, ESPACO = 2.2;

	/** Fila em andamento. {@code s}: quanto a frente já andou ao longo do caminho (blocos). */
	private static final class Ronda {
		final List<double[]> caminho;
		final List<UUID> fila = new ArrayList<>();
		double s;

		Ronda(List<double[]> caminho) {
			this.caminho = caminho;
		}
	}

	private static final Map<ResourceKey<Level>, Map<Integer, Ronda>> RONDAS = new HashMap<>();
	private static final Map<ResourceKey<Level>, Map<Integer, Long>> PROXIMA = new HashMap<>();

	private EquipePostos() {
	}

	static void aoPararServidor() {
		RONDAS.clear();
		PROXIMA.clear();
	}

	// ---------------------------------------------------------------- Equipe fixa e assistidos

	static void povoar(ServerLevel level, int i) {
		int[] g = ConstrucoesUmbral.registro(level, i);
		fixo(level, i, "_triagem", 180F, "Socorrista — triagem e acolhimento");
		fixo(level, i, "_conversa", 90F, "Socorrista — orientação");
		fixo(level, i, g[3] < ConstrucoesUmbral.T_CASTELO ? "_leito" : "_enfermaria", 0F, "Socorrista — enfermagem");
		if (g[3] >= ConstrucoesUmbral.T_CASTELO)
			fixo(level, i, "_portaria", 180F, "Socorrista — portaria");
		if (g[3] == ConstrucoesUmbral.T_CASTELO) {
			fixo(level, i, "_refeitorio", 0F, "Socorrista — refeitório");
			fixo(level, i, "_repouso", 90F, "Socorrista — vigília dos que dormem");
		} else if (g[3] == ConstrucoesUmbral.T_TRANSITORIA)
			fixo(level, i, "_direcao", 0F, "Socorrista — direção da casa");
		for (int k = 0; k < 4; k++) {
			BlockPos leito = ConstrucoesUmbral.ponto(level, i, "_paciente_" + k);
			if (leito != null)
				paciente(level, leito);
		}
	}

	private static void fixo(ServerLevel level, int i, String nome, float yRot, String papel) {
		BlockPos p = ConstrucoesUmbral.ponto(level, i, nome);
		EntityType<?> tipo = ConstrucoesUmbral.tipo("socorrista");
		if (p == null || tipo == null)
			return;
		if (nome.equals("_conversa")) { // o ponto é o atril: o socorrista fica no primeiro vão livre ao lado
			BlockPos atril = p;
			p = java.util.stream.Stream.of(atril.east(), atril.west(), atril.south(), atril.north())
					.filter(q -> level.getBlockState(q).isAir() && level.getBlockState(q.above()).isAir()).findFirst().orElse(null);
		}
		// Procura pelo papel num raio largo: o socorrista passeia um pouco e não pode ser duplicado.
		if (p == null || !level.isPositionEntityTicking(p)
				|| !level.getEntities(tipo, new AABB(p).inflate(18), e -> e.hasCustomName() && e.getCustomName().getString().equals(papel)).isEmpty())
			return;
		Entity e = ConstrucoesUmbral.colocar(level, tipo, p, yRot);
		if (e != null) {
			e.addTag(ConstrucoesUmbral.TAG_POSTO);
			e.setCustomName(Component.literal(papel).withStyle(ChatFormatting.GREEN));
			e.setCustomNameVisible(true);
		}
	}

	/** Assistido em repouso no leito: não anda, não sofre dano; recebe caldo e companhia. */
	private static void paciente(ServerLevel level, BlockPos leito) {
		EntityType<?> tipo = ConstrucoesUmbral.tipo("espirito_sofredor");
		BlockState cama = level.getBlockState(leito);
		if (tipo == null || !(cama.getBlock() instanceof BedBlock) || !level.isPositionEntityTicking(leito)
				|| !level.getEntities(tipo, new AABB(leito).inflate(1.5), e -> e.entityTags().contains(TAG_PACIENTE)).isEmpty())
			return;
		if (ConstrucoesUmbral.colocar(level, tipo, leito, 0F) instanceof Mob m) {
			m.addTag(TAG_PACIENTE);
			m.setNoAi(true);
			m.startSleeping(leito);
		}
	}

	// ---------------------------------------------------------------- Ronda

	/** Um tick das rondas dos escudos deste Level. */
	static void tick(ServerLevel level) {
		Map<Integer, Ronda> ativas = RONDAS.computeIfAbsent(level.dimension(), k -> new HashMap<>());
		ativas.entrySet().removeIf(e -> !andar(level, e.getValue()));
		if (level.getGameTime() % 20 != 3)
			return;
		Map<Integer, Long> proxima = PROXIMA.computeIfAbsent(level.dimension(), k -> new HashMap<>());
		for (Escudos.Escudo e : Escudos.lista(level)) {
			if (e.tamanho() < ConstrucoesUmbral.T_CASTELO || ativas.containsKey(e.indice()) || !alguemPerto(level, e))
				continue;
			long quando = proxima.computeIfAbsent(e.indice(), k -> level.getGameTime() + PRIMEIRA);
			if (level.getGameTime() >= quando)
				sair(level, e);
		}
	}

	private static boolean alguemPerto(ServerLevel level, Escudos.Escudo e) {
		for (ServerPlayer p : level.players())
			if (!p.isSpectator() && e.distancia(p.position()) < e.raio() + 16)
				return true;
		return false;
	}

	/** Começa a ronda do escudo dado. Devolve quantos socorristas saíram. */
	static int sair(ServerLevel level, Escudos.Escudo e) {
		PROXIMA.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(e.indice(), level.getGameTime() + INTERVALO);
		EntityType<?> tipo = ConstrucoesUmbral.tipo("socorrista");
		List<double[]> caminho = caminho(e);
		double[] c0 = caminho.getFirst();
		BlockPos inicio = BlockPos.containing(c0[0], e.centro().getY() + 1, c0[1]);
		if (tipo == null || !level.isPositionEntityTicking(inicio))
			return 0;
		Ronda r = new Ronda(caminho);
		int duracao = (int) ((comprimento(caminho) + TAMANHO_FILA * ESPACO) / PASSO) + 200;
		for (int k = 0; k < TAMANHO_FILA; k++) {
			Entity x = ConstrucoesUmbral.colocar(level, tipo, inicio.north(k), 0F);
			if (!(x instanceof EspiritoEntity s))
				continue;
			s.clearHome();
			s.addTag(TAG_RONDA);
			s.expirarEm(duracao);
			s.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.END_ROD));
			s.setDropChance(EquipmentSlot.MAINHAND, 0F);
			s.setCustomName(Component.literal("Socorrista — ronda").withStyle(ChatFormatting.GREEN));
			r.fila.add(s.getUUID());
		}
		RONDAS.computeIfAbsent(level.dimension(), k -> new HashMap<>()).put(e.indice(), r);
		for (ServerPlayer p : level.players())
			if (e.distancia(p.position()) < e.raio() + 16)
				p.sendOverlayMessage(Component.literal("A equipe da ronda sai pelo portão para ver se há alguém precisando de ajuda.").withStyle(ChatFormatting.GREEN));
		return r.fila.size();
	}

	/** Caminho plano, todo dentro do escudo: do pátio ao portão, meia volta por fora da muralha e retorno. */
	static List<double[]> caminho(Escudos.Escudo e) {
		double cx = e.centro().getX() + 0.5, cz = e.centro().getZ() + 0.5;
		boolean castelo = e.tamanho() == ConstrucoesUmbral.T_CASTELO;
		double raio = castelo ? 37.5 : 23, porta = castelo ? 19 : 14;
		List<double[]> ida = new ArrayList<>();
		ida.add(new double[]{cx, cz + porta});
		int fim = castelo ? 80 : 360;
		for (int g = 0; g <= fim; g += castelo ? 5 : 8) {
			double a = Math.toRadians(90 - g);
			ida.add(new double[]{cx + Math.cos(a) * raio, cz + Math.sin(a) * raio});
		}
		if (castelo)
			for (int k = ida.size() - 2; k >= 0; k--)
				ida.add(ida.get(k));
		else {
			ida.add(new double[]{cx, cz + raio});
			ida.add(ida.getFirst());
		}
		return ida;
	}

	static double comprimento(List<double[]> c) {
		double t = 0;
		for (int k = 1; k < c.size(); k++)
			t += Math.hypot(c.get(k)[0] - c.get(k - 1)[0], c.get(k)[1] - c.get(k - 1)[1]);
		return t;
	}

	static double[] ponto(List<double[]> c, double s) {
		for (int k = 1; k < c.size(); k++) {
			double[] a = c.get(k - 1), b = c.get(k);
			double d = Math.hypot(b[0] - a[0], b[1] - a[1]);
			if (s <= d)
				return new double[]{a[0] + (b[0] - a[0]) * Math.max(0, s) / d, a[1] + (b[1] - a[1]) * Math.max(0, s) / d};
			s -= d;
		}
		return c.getLast();
	}

	/** Avança a fila; false = terminou (todos voltaram ou sumiram). */
	private static boolean andar(ServerLevel level, Ronda r) {
		r.s += PASSO;
		double total = comprimento(r.caminho);
		int vivos = 0;
		for (int k = 0; k < r.fila.size(); k++) {
			if (!(level.getEntity(r.fila.get(k)) instanceof EspiritoEntity e) || e.isRemoved())
				continue;
			double s = r.s - k * ESPACO;
			if (s >= total) {
				e.sumir(level); // de volta ao pátio
				continue;
			}
			vivos++;
			if ((level.getGameTime() + k) % 5 == 0) {
				double[] q = ponto(r.caminho, s + 1.5);
				double falta = Math.hypot(q[0] - e.getX(), q[1] - e.getZ());
				e.getNavigation().moveTo(q[0], e.getY(), q[1], falta > 5 ? 0.9 : 0.6);
			}
		}
		return vivos > 0;
	}
}
