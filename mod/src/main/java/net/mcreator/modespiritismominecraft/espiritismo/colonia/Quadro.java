package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;

/**
 * Sistema de coordenadas local de um edifício: as peças são desenhadas uma vez só, com a FRENTE virada para o sul
 * local (+z), x para a direita de quem olha de dentro para o norte... e o Quadro gira posições e estados de bloco para o
 * lado real da porta. (x, z) = 0 no centro do edifício; y = 0 é o chão da cidade (em pé: y = 1).
 * {@code hw}/{@code hd}: meia-largura (ao longo da fachada) e meia-profundidade.
 */
final class Quadro {
	final Lote l;
	final BlockPos c;
	final Rotation rot;
	final int hw, hd;

	Quadro(Lote l, Edificio e) {
		this(l, l.origem().offset(e.cx(), 0, e.cz()), e.porta(), (e.porta().getAxis() == Direction.Axis.Z ? e.largX() : e.profZ()) / 2,
				(e.porta().getAxis() == Direction.Axis.Z ? e.profZ() : e.largX()) / 2);
	}

	Quadro(Lote l, BlockPos centro, Direction frente, int hw, int hd) {
		this.l = l;
		this.c = centro;
		this.rot = switch (frente) {
			case WEST -> Rotation.CLOCKWISE_90;
			case NORTH -> Rotation.CLOCKWISE_180;
			case EAST -> Rotation.COUNTERCLOCKWISE_90;
			default -> Rotation.NONE;
		};
		this.hw = hw;
		this.hd = hd;
	}

	BlockPos p(int x, int y, int z) {
		return switch (rot) {
			case CLOCKWISE_90 -> c.offset(-z, y, x);
			case CLOCKWISE_180 -> c.offset(-x, y, -z);
			case COUNTERCLOCKWISE_90 -> c.offset(z, y, -x);
			default -> c.offset(x, y, z);
		};
	}

	/** Direção local → direção real. */
	Direction d(Direction local) {
		return local.getAxis() == Direction.Axis.Y ? local : rot.rotate(local);
	}

	BlockState g(BlockState s) {
		return rot == Rotation.NONE ? s : s.rotate(rot);
	}

	void s(int x, int y, int z, BlockState st) {
		l.bloco(p(x, y, z), g(st));
	}

	void seLivre(int x, int y, int z, BlockState st) {
		l.seLivre(p(x, y, z), g(st));
	}

	void planta(int x, int y, int z, BlockState st) {
		l.planta(p(x, y, z), g(st));
	}

	void caixa(int x0, int y0, int z0, int x1, int y1, int z1, BlockState st) {
		for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
			for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++)
				for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
					s(x, y, z, st);
	}

	/** Só as quatro paredes da caixa. */
	void paredes(int x0, int y0, int z0, int x1, int y1, int z1, BlockState st) {
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++)
				if (x == x0 || x == x1 || z == z0 || z == z1)
					for (int y = y0; y <= y1; y++)
						s(x, y, z, st);
	}

	void placa(int x, int y, int z, Direction local, ChatFormatting cor, String... linhas) {
		l.placa(p(x, y, z), d(local), cor, linhas);
	}

	/** Bloco de apoio + placa na face {@code local} dele. */
	void placaCom(int x, int y, int z, Direction local, BlockState apoio, ChatFormatting cor, String... linhas) {
		s(x, y, z, apoio);
		l.placa(p(x, y, z).relative(d(local)), d(local), cor, linhas);
	}

	void porta(int x, int y, int z, Direction localFrente, Block bloco) {
		l.porta(p(x, y, z), d(localFrente), bloco);
	}

	/** Cama com os pés em (x, y, z) e a cabeceira um bloco adiante em {@code localDir}. */
	void cama(int x, int y, int z, Direction localDir, Block bloco) {
		l.cama(p(x, y, z), d(localDir), bloco);
	}

	/** Banco de {@code n} assentos a partir de (x, y, z) ao longo de {@code aoLongo}; quem senta olha para {@code olhando}. */
	void banco(int x, int y, int z, Direction aoLongo, int n, Direction olhando) {
		for (int i = 0; i < n; i++)
			s(x + aoLongo.getStepX() * i, y, z + aoLongo.getStepZ() * i, Blocks.BIRCH_STAIRS.defaultBlockState().setValue(StairBlock.FACING, olhando.getOpposite()));
	}

	/** Atril; quem lê fica do lado {@code olhando} dele... isto é, o atril "olha" para {@code olhando}. */
	void atril(int x, int y, int z, Direction olhando) {
		s(x, y, z, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, olhando));
	}

	// ================================================================ Formas redondas (independem da rotação)

	static boolean dentro(int x, int z, double raio) {
		return x * x + z * z <= (raio + 0.3) * (raio + 0.3);
	}

	static boolean contorno(int x, int z, double raio) {
		return dentro(x, z, raio) && !(dentro(x + 1, z, raio) && dentro(x - 1, z, raio) && dentro(x, z + 1, raio) && dentro(x, z - 1, raio));
	}

	void disco(int cx, int y, int cz, double raio, BlockState st) {
		int r = (int) Math.ceil(raio);
		for (int x = -r; x <= r; x++)
			for (int z = -r; z <= r; z++)
				if (dentro(x, z, raio))
					s(cx + x, y, cz + z, st);
	}

	void anel(int cx, int y, int cz, double raio, BlockState st) {
		int r = (int) Math.ceil(raio);
		for (int x = -r; x <= r; x++)
			for (int z = -r; z <= r; z++)
				if (contorno(x, z, raio))
					s(cx + x, y, cz + z, st);
	}

	/** Parede cilíndrica de y0 a y1. */
	void tambor(int cx, int y0, int y1, int cz, double raio, BlockState st) {
		for (int y = y0; y <= y1; y++)
			anel(cx, y, cz, raio, st);
	}

	/**
	 * Parede cilíndrica com janelas verticais: {@code n} janelas igualmente espaçadas, das linhas {@code yj0} a
	 * {@code yj1}.
	 */
	void tamborJanelas(int cx, int y0, int y1, int cz, double raio, BlockState parede, BlockState vidro, int n, int yj0, int yj1) {
		int r = (int) Math.ceil(raio);
		for (int x = -r; x <= r; x++)
			for (int z = -r; z <= r; z++) {
				if (!contorno(x, z, raio))
					continue;
				double ang = (Math.toDegrees(Math.atan2(z, x)) + 360) % 360;
				double passo = 360.0 / n;
				double fase = (ang + passo / 4) % passo;
				boolean janela = fase < passo / 2;
				for (int y = y0; y <= y1; y++)
					s(cx + x, y, cz + z, janela && y >= yj0 && y <= yj1 ? vidro : parede);
			}
	}

	private static boolean dentro3(int x, int y, int z, double raio) {
		return x * x + y * y + z * z <= (raio + 0.3) * (raio + 0.3);
	}

	/** Cúpula (casca de meia esfera) apoiada em y0; {@code nervura} (ou null) marca os meridianos cardeais e diagonais. */
	void cupula(int cx, int y0, int cz, double raio, BlockState st, BlockState nervura) {
		int r = (int) Math.ceil(raio);
		for (int y = 0; y <= r; y++)
			for (int x = -r; x <= r; x++)
				for (int z = -r; z <= r; z++) {
					if (!dentro3(x, y, z, raio))
						continue;
					boolean casca = !(dentro3(x + 1, y, z, raio) && dentro3(x - 1, y, z, raio) && dentro3(x, y, z + 1, raio) && dentro3(x, y, z - 1, raio) && dentro3(x, y + 1, z, raio));
					if (!casca)
						continue;
					boolean n = nervura != null && (x == 0 || z == 0 || Math.abs(x) == Math.abs(z));
					s(cx + x, y0 + y, cz + z, n ? nervura : st);
				}
	}

	/** Cone (agulha) de anéis que encolhem até a ponta. */
	void cone(int cx, int y0, int cz, double raio, int altura, BlockState st) {
		for (int y = 0; y < altura; y++) {
			double r = raio * (1.0 - (double) y / altura);
			if (r < 0.6)
				s(cx, y0 + y, cz, st);
			else
				disco(cx, y0 + y, cz, r, st);
		}
	}
}
