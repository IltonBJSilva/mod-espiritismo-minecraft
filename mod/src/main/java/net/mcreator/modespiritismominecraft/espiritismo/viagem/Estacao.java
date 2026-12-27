package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroMoveis;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma estação de metrô: caixa fechada embaixo do asfalto, entre dois cruzamentos, com duas escadas na beira da calçada. Medidas:
 * {@code ao} ao longo do quarteirão (0 a 47), {@code a} atravessando a rua (0 = eixo; trilho em -4..-2, plataforma em -1..5) e
 * {@code r} para cima, a partir de onde se pisa na plataforma (a rua fica em 8). Tudo sai da planta: guarda-se só até onde a obra foi.
 */
public final class Estacao {
	static final int A0 = 5, A1 = 43;
	/** Meio da plataforma, onde o trem para, e o eixo do trilho. */
	static final double MEIO = 24.5, TRILHO = -2.5;
	/** Do meio até a boca do túnel. */
	public static final double BOCA = 18.5;

	record Obra(BlockPos pos, BlockState estado) {
	}

	public final Malha.Cidade cidade;
	public final int indice;
	public final String nome;
	/** A rua corre de norte a sul? */
	public final boolean vertical;
	private final int x0, z0;
	/** Altura em que se pisa na plataforma. */
	public final int y;
	private @Nullable List<Obra> obras;

	Estacao(Malha.Cidade c, Urbanismo u, int indice, String nome, boolean vertical, int i, int j, int chao) {
		cidade = c;
		this.indice = indice;
		this.nome = nome;
		this.vertical = vertical;
		x0 = u.mundoX(i * Urbanismo.QUADRA + (vertical ? 0 : Urbanismo.MEIA_RUA));
		z0 = u.mundoZ(j * Urbanismo.QUADRA + (vertical ? Urbanismo.MEIA_RUA : 0));
		y = chao - 8;
	}

	BlockPos bloco(int ao, int a, int r) {
		return vertical ? new BlockPos(x0 + a, y + r, z0 + ao) : new BlockPos(x0 + ao, y + r, z0 + a);
	}

	public Vec3 ponto(double ao, double a, double r) {
		return vertical ? new Vec3(x0 + a, y + r, z0 + ao) : new Vec3(x0 + ao, y + r, z0 + a);
	}

	/** Sentido em que o trem anda. */
	public Direction rumo() {
		return vertical ? Direction.SOUTH : Direction.EAST;
	}

	/** Do trilho para a plataforma. */
	Direction lado() {
		return vertical ? Direction.EAST : Direction.SOUTH;
	}

	/** Meio do trem parado, na altura dos trilhos. */
	public Vec3 parada() {
		return ponto(MEIO, TRILHO, -0.5);
	}

	/** Em pé na plataforma, diante das portas. */
	public BlockPos plataforma(int k) {
		return bloco(20 + Math.floorMod(k, 8), 1, 0);
	}

	/** Na calçada, junto do totem de uma das escadas (0 ou 1). */
	public BlockPos entrada(int n) {
		return bloco(n == 0 ? A0 : A1, 6, 8);
	}

	/** Coordenada ao longo do quarteirão de um ponto do mundo, a partir do meio. */
	double aoLongo(Vec3 p) {
		return (vertical ? p.z - z0 : p.x - x0) - MEIO;
	}

	double atraves(Vec3 p) {
		return vertical ? p.x - x0 : p.z - z0;
	}

	boolean dentro(BlockPos p) {
		int ao = vertical ? p.getZ() - z0 : p.getX() - x0, a = vertical ? p.getX() - x0 : p.getZ() - z0, r = p.getY() - y;
		if (ao < A0 || ao > A1 || a < -5 || a > 6)
			return false;
		return r >= -3 && r <= 4 || r > 4 && r <= 9 && a >= 3 && Math.min(ao, 48 - ao) <= 13;
	}

	/** Alguma das entradas ficaria na faixa por onde o ônibus entra ou sai da rodoviária? */
	boolean atrapalha(Terminal t) {
		for (Vec3[] v : new Vec3[][]{t.chegada, t.saida})
			for (Vec3 p : v) {
				double ao = aoLongo(p) + MEIO, a = atraves(p), k = Math.min(ao, 49 - ao);
				if (k > 3 && k < 14 && a > 1 && a < 9)
					return true;
			}
		return false;
	}

	/** Em algum lugar lá embaixo (plataforma, trilho ou escada). */
	boolean embaixo(Vec3 p) {
		return p.y < y + 5 && dentro(BlockPos.containing(p));
	}

	public double distancia(double x, double z) {
		Vec3 m = ponto(MEIO, 0, 0);
		return Math.hypot(m.x - x, m.z - z);
	}

	boolean carregada(ServerLevel l) {
		for (int ao = 0; ao <= 48; ao += 12)
			for (int a = -7; a <= 8; a += 15) {
				BlockPos b = bloco(ao, a, 0);
				if (l.getChunkSource().getChunkNow(b.getX() >> 4, b.getZ() >> 4) == null)
					return false;
			}
		return true;
	}

	// ================================================================ Planta

	private static BlockState b(Block b) {
		return b.defaultBlockState();
	}

	/** O que vai em cada lugar da caixa e das escadas; null = não mexe. */
	private @Nullable BlockState planta(int ao, int a, int r) {
		int k = Math.min(ao, 48 - ao);
		boolean volta = ao > 24;
		if ((a == 4 || a == 5) && k >= 6 && k <= 13) { // degraus: descem um por bloco, para o meio da estação
			int d = 13 - k;
			if (r == d)
				return b(Blocks.POLISHED_ANDESITE_STAIRS).setValue(StairBlock.FACING, volta ? rumo() : rumo().getOpposite());
			if (r >= 0 && r < d)
				return b(Blocks.POLISHED_ANDESITE);
			if (r > d && r <= d + 3 && r <= 7)
				return b(Blocks.AIR);
		}
		if (r > 4)
			return r < 7 && k <= 13 && a >= 3 ? b(k % 4 == 0 && a == 6 && r == 6 && k < 12 ? Blocks.SEA_LANTERN : Blocks.SMOOTH_QUARTZ) : null;
		boolean ponta = ao == A0 || ao == A1;
		if (r == -3)
			return b(Blocks.STONE_BRICKS);
		if (r == 4)
			return b(!ponta && a > -5 && a < 6 && ((a == 1 || a == 4) && ao % 3 == 0 || a == -3 && ao % 5 == 0) ? Blocks.SEA_LANTERN : Blocks.LIGHT_GRAY_CONCRETE);
		if (ponta || a == -5 || a == 6) {
			if (ponta && a >= -4 && a <= -2 && r < 3) // boca do túnel
				return b(Blocks.BLACK_CONCRETE);
			return b(r < 0 ? Blocks.STONE_BRICKS : r == 0 ? Blocks.POLISHED_ANDESITE : r == 2 ? Blocks.LIGHT_BLUE_CONCRETE : r == 3 && ao % 4 == 0 && !ponta ? Blocks.SEA_LANTERN : Blocks.SMOOTH_QUARTZ);
		}
		if (r >= 0)
			return b(Blocks.AIR);
		if (a <= -2)
			return r == -2 ? b(Blocks.TUFF) : a == -3 ? RegistroViagem.TRILHO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, rumo()) : b(Blocks.AIR);
		return b(r == -2 ? Blocks.STONE_BRICKS : a == -1 ? Blocks.SMOOTH_STONE : a == 0 ? Blocks.YELLOW_CONCRETE : ao % 6 == 0 ? Blocks.ANDESITE : Blocks.POLISHED_DIORITE);
	}

	/** A obra inteira, na ordem: casca, interior, acabamento e, só no fim, a abertura das escadas na rua. */
	List<Obra> obras() {
		if (obras != null)
			return obras;
		List<Obra> casca = new ArrayList<>(), meio = new ArrayList<>(), rua = new ArrayList<>(), fim = new ArrayList<>();
		for (int r = -3; r <= 7; r++)
			for (int ao = A0; ao <= A1; ao++)
				for (int a = -5; a <= 6; a++) {
					BlockState s = planta(ao, a, r);
					if (s == null)
						continue;
					boolean borda = r == -3 || r >= 4 || ao == A0 || ao == A1 || a == -5 || a == 6;
					(r == 7 ? rua : borda && !s.isAir() ? casca : meio).add(new Obra(bloco(ao, a, r), s));
				}
		Direction costas = lado().getOpposite();
		fim.add(new Obra(bloco(24, 5, 1), RegistroViagem.PAINEL_METRO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, costas)));
		for (int ao : new int[]{17, 19, 29, 31})
			fim.add(new Obra(bloco(ao, 5, 0), RegistroMoveis.BANCO_CENTRO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, costas)));
		for (int ao : new int[]{15, 21, 27, 33})
			fim.add(new Obra(bloco(ao, 5, 2), b(Blocks.DARK_OAK_WALL_SIGN).setValue(WallSignBlock.FACING, costas)));
		for (boolean volta : new boolean[]{false, true}) {
			Direction frente = volta ? rumo().getOpposite() : rumo();
			BlockState g = RegistroViagem.GUARDA_CORPO.get().defaultBlockState();
			for (int k = 6; k <= 9; k++) {
				int ao = volta ? 48 - k : k;
				fim.add(new Obra(bloco(ao, 3, 8), g.setValue(HorizontalDirectionalBlock.FACING, costas)));
				fim.add(new Obra(bloco(ao, 6, 8), g.setValue(HorizontalDirectionalBlock.FACING, lado())));
			}
			for (int a = 4; a <= 5; a++)
				fim.add(new Obra(bloco(volta ? 38 : 10, a, 8), g.setValue(HorizontalDirectionalBlock.FACING, frente)));
			fim.add(new Obra(bloco(volta ? 37 : 11, 5, 8), RegistroViagem.TOTEM_METRO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)));
		}
		casca.addAll(meio);
		casca.addAll(fim.subList(0, 9));
		casca.addAll(rua);
		casca.addAll(fim.subList(9, fim.size()));
		return obras = List.copyOf(casca);
	}

	// ================================================================ Pode ser aqui?

	private static boolean natural(BlockState s) {
		return s.isAir() || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.TERRACOTTA) || s.is(Tags.Blocks.ORES) || s.is(Tags.Blocks.GRAVELS) || s.is(Tags.Blocks.SANDSTONE_BLOCKS)
				|| s.is(Blocks.CLAY) || s.is(Blocks.CALCITE) || s.is(Blocks.SMOOTH_BASALT) || s.is(Blocks.DRIPSTONE_BLOCK) || s.is(Blocks.POINTED_DRIPSTONE) || s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.GLOW_LICHEN) || s.is(Blocks.RAW_COPPER_BLOCK)
				|| s.is(Blocks.RAW_IRON_BLOCK) || s.is(Blocks.INFESTED_STONE) || s.is(Blocks.INFESTED_DEEPSLATE);
	}

	/** Alguém está ali agora: tentar de novo depois. */
	static final String OCUPADA = "há alguém no caminho da obra";

	/** Motivo por que a estação não pode nascer aqui, ou "": só entra em rocha intocada, embaixo de uma calçada livre. */
	String impedimento(ServerLevel l) {
		int ar = 0;
		for (int ao = A0 - 1; ao <= A1 + 1; ao++)
			for (int a = -6; a <= 7; a++)
				for (int r = -4; r <= 6; r++) {
					if (r > 4 && (a < 2 || Math.min(ao, 48 - ao) > 14))
						continue;
					BlockPos p = bloco(ao, a, r);
					BlockState s = l.getBlockState(p);
					if (!s.getFluidState().isEmpty())
						return "há água ou lava no subsolo";
					if (s.hasBlockEntity() || !natural(s) || ProtecaoCidade.deJogador(l, p))
						return "já existe uma construção no subsolo";
					if (s.isAir())
						ar++;
				}
		if (ar > 700) // caverna grande, ou um salão de alguém
			return "o subsolo é oco";
		for (int n = 0; n < 2; n++)
			for (int k = A0; k <= 11; k++)
				for (int a = 3; a <= 6; a++) {
					BlockPos p = bloco(n == 0 ? k : 48 - k, a, 7);
					if (!l.getBlockState(p).isCollisionShapeFullBlock(l, p) || l.getBlockState(p).hasBlockEntity() || ProtecaoCidade.deJogador(l, p))
						return "a calçada não está inteira";
					for (int h = 1; h <= 3; h++)
						if (!l.getBlockState(p.above(h)).isAir() && !l.getBlockState(p.above(h)).is(BlockTags.LEAVES))
							return "a calçada está ocupada";
				}
		AABB caixa = AABB.encapsulatingFullBlocks(bloco(A0, -5, -3), bloco(A1, 6, 8));
		for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, caixa))
			if (!(e instanceof Mob m) || m.isPersistenceRequired())
				return OCUPADA;
		return "";
	}

	/** Põe até {@code quantos} blocos a partir do {@code cursor}; devolve o novo cursor. */
	int construir(ServerLevel l, int cursor, int quantos) {
		List<Obra> o = obras();
		int fim = Math.min(o.size(), cursor + quantos);
		for (; cursor < fim; cursor++) {
			Obra x = o.get(cursor);
			BlockState s = l.getBlockState(x.pos);
			if (s != x.estado) {
				if (s.hasBlockEntity() || ProtecaoCidade.deJogador(l, x.pos)) // apareceu algo de alguém durante a obra
					continue;
				l.setBlock(x.pos, x.estado, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
			}
			if (l.getBlockEntity(x.pos) instanceof SignBlockEntity p)
				PecaEspirita.escreverPlaca(p, PecaEspirita.texto("Estação", nome, "", "Linha Azul").setColor(DyeColor.WHITE).setHasGlowingText(true), l.registryAccess());
		}
		return cursor;
	}
}
