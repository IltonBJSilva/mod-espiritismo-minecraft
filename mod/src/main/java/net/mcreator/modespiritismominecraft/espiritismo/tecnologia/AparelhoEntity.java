package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Só guarda o que se vê agora (em uso, tocando); nada disso vai para o disco. */
public class AparelhoEntity extends BlockEntity {
	static final int USO = 1, MUSICA = 2;
	public long usoAte, musicaAte;
	/** Música que toca agora (índice em {@link Musicas#TODAS}), ou -1. */
	public int faixa = -1;

	/** O último aparelho que começou a tocar: a música ambiente dá lugar a ele. */
	@org.jspecify.annotations.Nullable
	private static AparelhoEntity ultimo;

	public AparelhoEntity(BlockPos pos, BlockState state) {
		super(RegistroTecnologia.ENTIDADE.get(), pos, state);
	}

	public Aparelho tipo() {
		return getBlockState().getBlock() instanceof AparelhoBlock b ? b.tipo : Aparelho.GLOBO;
	}

	public boolean emUso() {
		return level != null && level.getGameTime() < usoAte;
	}

	public boolean tocando() {
		return level != null && faixa >= 0 && level.getGameTime() < musicaAte;
	}

	/** Há música de um aparelho ao alcance dos ouvidos? (cliente) */
	public static boolean tocaPerto(net.minecraft.world.entity.player.Player p) {
		AparelhoEntity e = ultimo;
		return e != null && e.level == p.level() && !e.isRemoved() && e.tocando() && e.worldPosition.closerToCenterThan(p.position(), 48);
	}

	@Override
	public boolean triggerEvent(int a, int b) {
		if (level == null)
			return false;
		if (a == USO) {
			usoAte = level.getGameTime() + b * 20L;
			return true;
		}
		if (a == MUSICA) {
			faixa = b - 1;
			musicaAte = b == 0 || b > Musicas.TODAS.size() ? 0 : level.getGameTime() + Musicas.TODAS.get(faixa).segundos() * 20L;
			if (level.isClientSide())
				ultimo = this;
			return true;
		}
		return super.triggerEvent(a, b);
	}
}
