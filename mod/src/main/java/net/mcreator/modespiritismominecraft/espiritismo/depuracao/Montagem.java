package net.mcreator.modespiritismominecraft.espiritismo.depuracao;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import net.mcreator.modespiritismominecraft.espiritismo.mundo.Estilo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.MundoApi;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Ergue uma construção à frente do desenvolvedor e guarda o terreno de antes, para poder desfazer a última. */
final class Montagem {
	/** Quanto abaixo do piso é guardado: os alicerces descem até o terreno. */
	private static final int FUNDO = 24, FOLGA = 3;
	private static final Map<UUID, Montagem> ULTIMA = new HashMap<>();

	private final ServerLevel level;
	private final BoundingBox caixa;
	private final BlockState[] blocos;
	private final Map<BlockPos, CompoundTag> dados = new HashMap<>();
	private final Set<UUID> antes = new HashSet<>();

	private Montagem(ServerLevel level, BoundingBox b) {
		this.level = level;
		this.caixa = b;
		blocos = new BlockState[b.getXSpan() * b.getYSpan() * b.getZSpan()];
		int i = 0;
		for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
			blocos[i++] = level.getBlockState(p);
			BlockEntity be = level.getBlockEntity(p);
			if (be != null)
				dados.put(p.immutable(), be.saveWithFullMetadata(level.registryAccess()));
		}
		for (Entity e : level.getEntities((Entity) null, AABB.of(b), e -> true))
			antes.add(e.getUUID());
	}

	/** Constrói ao norte do jogador, com a entrada virada para ele. */
	static void colocar(ServerPlayer p, Modelo m) {
		BlockPos pes = p.blockPosition(), o = new BlockPos(pes.getX() - m.largura / 2, pes.getY() - 1, pes.getZ() - 5 - m.profundidade);
		ServerLevel l = p.level();
		ULTIMA.put(p.getUUID(), new Montagem(l, new BoundingBox(o.getX() - FOLGA, Math.max(l.getMinY(), o.getY() - FUNDO), o.getZ() - FOLGA, o.getX() + m.largura + FOLGA,
				Math.min(l.getMaxY(), o.getY() + m.altura + 8), o.getZ() + m.profundidade + FOLGA)));
		MundoApi.colocar(l, o, m, m.estiloFixo == null ? Estilo.CARVALHO : m.estiloFixo, true);
		p.connection.teleport(p.getX(), p.getY(), p.getZ(), 180F, 0F);
	}

	/** Devolve o terreno de antes da última construção; false se não há o que desfazer. */
	static boolean desfazer(ServerPlayer p) {
		Montagem m = ULTIMA.remove(p.getUUID());
		if (m == null)
			return false;
		BoundingBox b = m.caixa;
		int i = 0;
		for (BlockPos q : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
			BlockState s = m.blocos[i++];
			CompoundTag t = m.dados.get(q);
			if (m.level.getBlockState(q) != s)
				m.level.setBlock(q, s, Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_ALL_SIDEEFFECTS);
			if (t != null) {
				BlockEntity be = BlockEntity.loadStatic(q.immutable(), s, t, m.level.registryAccess());
				if (be != null)
					m.level.setBlockEntity(be);
			}
		}
		for (Entity e : m.level.getEntities((Entity) null, AABB.of(b), e -> !(e instanceof Player) && !m.antes.contains(e.getUUID())))
			e.discard();
		return true;
	}

	static void esquecerTudo() {
		ULTIMA.clear();
	}
}
