package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;

/**
 * Plano de operações do Vale dos Suicidas (geometria pura, determinística). Paisagem a partir do que a obra
 * descreve [B, Memórias I]: vale fundo, paredões escarpados, chão escuro e pastoso, cavernas nas encostas e uma
 * praça enlameada; o resto é adaptação [D] (refúgios numerados para navegação, Trilha dos Lírios, Mirante).
 * Sem nada que sugira método, ferimento, corpo ou decomposição (TESTES E2): só pedra, lama, névoa e luz azul.
 */
public final class PlanoVale {
	private static final BlockState AR = Blocks.AIR.defaultBlockState();
	private static final BlockState[] PAREDE = {Blocks.TUFF.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
			Blocks.BASALT.defaultBlockState(), Blocks.TUFF.defaultBlockState()};
	private static final BlockState[] CHAO = {Blocks.MUD.defaultBlockState(), Blocks.PACKED_MUD.defaultBlockState(), Blocks.SOUL_SOIL.defaultBlockState(), Blocks.MUD.defaultBlockState(),
			Blocks.COARSE_DIRT.defaultBlockState()};

	private PlanoVale() {
	}

	private static int ruido(int x, int z) {
		int h = x * 73856093 ^ z * 19349663;
		h ^= h >>> 13;
		return Math.abs(h * 0x5bd1e995 >>> 7);
	}

	public static List<ObrasUmbral2.Op> plano(LayoutVale l) {
		List<ObrasUmbral2.Op> ops = new ArrayList<>();
		int raio = l.b() + l.corredor() + 16;
		int raioT = l.a() + l.anel() + 6;
		int r = Math.max(raio, raioT);
		int topoAr = l.borda() + (l.comHospital() ? 20 : 6);
		Set<Long> chunks = new HashSet<>();
		// 1. Terreno: interior escavado, paredões e corredores (Desfiladeiro e Trilha dos Lírios)
		for (int x = l.cx() - r; x <= l.cx() + r; x++)
			for (int z = l.cz() - r; z <= l.cz() + r; z++) {
				double px = x + 0.5, pz = z + 0.5;
				boolean c1 = l.noCorredor(px, pz, -1), c2 = l.noCorredor(px, pz, +1);
				int ru = ruido(x, z);
				if (c1 || c2) {
					double[] c = l.corredor(px, pz, c1 ? -1 : +1);
					double s = c[0], lat = Math.abs(c[1]);
					if (s < 0 && l.dentroDoVale(px, pz)) {
						interior(ops, l, x, z, ru, topoAr);
					} else {
						int h = l.pisoCorredor(s);
						if (lat <= 2.5) {
							ops.add(ObrasUmbral2.Op.coluna(x, h - 3, h - 1, z, lat > 1.5 && c2 ? Blocks.MOSS_BLOCK.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState()));
							ops.add(ObrasUmbral2.Op.coluna(x, h, topoAr, z, AR));
							if (lat <= 1.5 && l.pisoCorredor(s + 1) > h && s < l.corredor())
								ops.add(ObrasUmbral2.Op.set(x, h, z, Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM)));
							// Trilha dos Lírios: lírios brancos esparsos na faixa lateral (suporte antes da planta)
							if (c2 && lat > 1.5 && Math.floorMod((int) Math.floor(s), 3) == 0 && s >= 0)
								ops.add(ObrasUmbral2.Op.set(x, h, z, Blocks.LILY_OF_THE_VALLEY.defaultBlockState()));
						} else
							ops.add(ObrasUmbral2.Op.coluna(x, h - 3, Math.max(h + 4, l.borda() + 2), z, PAREDE[ru % PAREDE.length]));
					}
				} else if (l.dentroDoVale(px, pz))
					interior(ops, l, x, z, ru, topoAr);
				else if (l.noParedao(px, pz))
					ops.add(ObrasUmbral2.Op.coluna(x, l.fundo() - 3, l.borda() + 4 + ru % 3, z, PAREDE[ru % PAREDE.length]));
				else
					continue;
				chunks.add(((long) (x >> 4) << 32) | ((z >> 4) & 0xFFFFFFFFL));
			}
		// 2. Refúgios numerados (cavernas rasas nos paredões), com placa
		for (LayoutVale.Refugio f : l.refugios()) {
			int prof = Math.min(4, l.anel() - 1);
			for (int k = 0; k <= prof; k++)
				for (int lat = -1; lat <= 1; lat++) {
					int x = (int) Math.round(f.x() + f.dx() * k - f.dz() * lat), z = (int) Math.round(f.z() + f.dz() * k + f.dx() * lat);
					ops.add(ObrasUmbral2.Op.set(x, l.fundo() - 1, z, Blocks.PACKED_MUD.defaultBlockState()));
					ops.add(ObrasUmbral2.Op.coluna(x, l.fundo(), l.fundo() + 2, z, AR));
				}
			BlockPos placa = new BlockPos((int) Math.round(f.x() - f.dx() * 2), l.fundo(), (int) Math.round(f.z() - f.dz() * 2));
			ops.add(ObrasUmbral2.Op.set(placa.below(), Blocks.PACKED_MUD.defaultBlockState()));
			ops.add(ObrasUmbral2.Op.placa(placa, placaVirada(-f.dx(), -f.dz()), ChatFormatting.WHITE, "", f.rotulo(), "refúgio", ""));
		}
		// 3. Praça do Embarque (lamaçal plano onde a caravana para) [B Memórias II]
		BlockPos praca = l.praca();
		int rp = l.comHospital() ? 6 : 2;
		for (int dx = -rp; dx <= rp; dx++)
			for (int dz = -rp; dz <= rp; dz++)
				if (dx * dx + dz * dz <= rp * rp && l.dentroDoVale(praca.getX() + dx + 0.5, praca.getZ() + dz + 0.5))
					ops.add(ObrasUmbral2.Op.set(praca.getX() + dx, l.fundo() - 1, praca.getZ() + dz, Blocks.PACKED_MUD.defaultBlockState()));
		if (l.comHospital())
			for (int[] d : new int[][]{{-rp + 1, -rp + 1}, {rp - 1, -rp + 1}, {-rp + 1, rp - 1}, {rp - 1, rp - 1}})
				poste(ops, praca.offset(d[0], 0, d[1]));
		ops.add(ObrasUmbral2.Op.placa(praca.offset(0, 0, 0), Blocks.DARK_OAK_SIGN.defaultBlockState(), ChatFormatting.AQUA, "", "Praça do", "Embarque", ""));
		// 4. Fonte Turva e Pedra da Prece
		BlockPos fonte = l.fonteTurva();
		ops.add(ObrasUmbral2.Op.set(fonte.below(2), Blocks.PACKED_MUD.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(fonte.below(), Blocks.WATER.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.placa(fonte.east(), Blocks.DARK_OAK_SIGN.defaultBlockState(), ChatFormatting.GRAY, "", "Fonte Turva", "(alivia pouco)", ""));
		BlockPos pedra = l.pedraPrece();
		ops.add(ObrasUmbral2.Op.set(pedra, Blocks.SMOOTH_STONE.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(pedra.east(), Blocks.SMOOTH_STONE.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.placa(pedra.south(), Blocks.DARK_OAK_SIGN.defaultBlockState(), ChatFormatting.AQUA, "", "Pedra da Prece", "(clique)", ""));
		// 5. Topo do Desfiladeiro: painel educativo + placa de aviso
		BlockPos ent = l.entrada();
		Direction paraVale = Direction.getApproximateNearest(l.ux(), 0, l.uz());
		ops.add(ObrasUmbral2.Op.set(ent.below(), Blocks.POLISHED_TUFF.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(ent.relative(paraVale.getClockWise(), 2).below(), Blocks.POLISHED_TUFF.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(ent.relative(paraVale.getClockWise(), 2), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, paraVale.getOpposite())));
		ops.add(ObrasUmbral2.Op.placa(ent.relative(paraVale.getCounterClockWise(), 2), placaVirada(-l.ux(), -l.uz()), ChatFormatting.YELLOW, "Descida do", "Desfiladeiro",
				"tema sensível:", "leia o atril"));
		// 6. Mirante da Legião (posto de observação, farol azul, saída garantida)
		mirante(ops, l, paraVale.getOpposite());
		// 7. Identidade visual: bioma próprio nos chunks do Vale
		if (l.comHospital())
			for (long c : chunks)
				ops.add(ObrasUmbral2.Op.bioma((int) (c >> 32), (int) c, "umbral_vale"));
		return ops;
	}

	private static void interior(List<ObrasUmbral2.Op> ops, LayoutVale l, int x, int z, int ru, int topoAr) {
		ops.add(ObrasUmbral2.Op.coluna(x, l.fundo() - 3, l.fundo() - 2, z, Blocks.PACKED_MUD.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(x, l.fundo() - 1, z, CHAO[ru % CHAO.length]));
		ops.add(ObrasUmbral2.Op.coluna(x, l.fundo(), topoAr, z, AR));
	}

	private static void poste(List<ObrasUmbral2.Op> ops, BlockPos chao) {
		ops.add(ObrasUmbral2.Op.set(chao, Blocks.DARK_OAK_FENCE.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(chao.above(), Blocks.DARK_OAK_FENCE.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(chao.above(2), Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false)));
	}

	/** Placa em pé virada para a direção (dx, dz) (o texto fica legível para quem vem dessa direção). */
	static BlockState placaVirada(double dx, double dz) {
		double ang = Math.toDegrees(Math.atan2(-dx, dz));
		int rot = (int) Math.round(((ang % 360) + 360) % 360 / 22.5) & 15;
		return Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rot);
	}

	private static void mirante(List<ObrasUmbral2.Op> ops, LayoutVale l, Direction porta) {
		BlockPos m = l.mirante();
		int y = l.borda();
		BlockState calc = Blocks.CALCITE.defaultBlockState();
		for (int dx = -4; dx <= 4; dx++)
			for (int dz = -4; dz <= 4; dz++) {
				int x = m.getX() + dx, z = m.getZ() + dz;
				ops.add(ObrasUmbral2.Op.coluna(x, y - 6, y - 1, z, Math.abs(dx) <= 3 && Math.abs(dz) <= 3 ? calc : Blocks.COARSE_DIRT.defaultBlockState()));
				ops.add(ObrasUmbral2.Op.coluna(x, y, y + 10, z, AR));
				boolean borda = Math.abs(dx) == 3 && Math.abs(dz) <= 3 || Math.abs(dz) == 3 && Math.abs(dx) <= 3;
				if (borda)
					ops.add(ObrasUmbral2.Op.coluna(x, y, y + 5, z, (dx + dz) % 2 == 0 ? calc : Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState()));
				if (Math.abs(dx) <= 3 && Math.abs(dz) <= 3)
					ops.add(ObrasUmbral2.Op.set(x, y + 6, z, calc));
			}
		// porta voltada para o Vale
		BlockPos p = m.relative(porta, 3);
		ops.add(ObrasUmbral2.Op.coluna(p.getX(), y, y + 1, p.getZ(), AR));
		// farol azul constante (a luz verdadeira dos postos é azul e não tremula)
		ops.add(ObrasUmbral2.Op.set(m.above(6), Blocks.SEA_LANTERN.defaultBlockState()));
		for (Direction d : Direction.Plane.HORIZONTAL)
			ops.add(ObrasUmbral2.Op.set(m.above(7).relative(d), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(m.above(7), Blocks.SEA_LANTERN.defaultBlockState()));
		ops.add(ObrasUmbral2.Op.set(m.above(8), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState()));
		// interior: leito, água, atril do painel
		Direction fundo = porta.getOpposite(), lado = porta.getClockWise();
		BlockState cama = Blocks.WHITE_BED.defaultBlockState().setValue(BedBlock.FACING, fundo);
		ops.add(ObrasUmbral2.Op.set(m.relative(lado, 2).relative(fundo, 1), cama.setValue(BedBlock.PART, BedPart.FOOT)));
		ops.add(ObrasUmbral2.Op.set(m.relative(lado, 2).relative(fundo, 2), cama.setValue(BedBlock.PART, BedPart.HEAD)));
		ops.add(ObrasUmbral2.Op.set(m.relative(lado, -2).relative(fundo, 2), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3)));
		ops.add(ObrasUmbral2.Op.set(m.relative(lado, -2), Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, lado)));
		ops.add(ObrasUmbral2.Op.placa(m.relative(porta, 4).relative(lado, 1), placaVirada(porta.getStepX(), porta.getStepZ()), ChatFormatting.AQUA, "Mirante da", "Legião",
				"saída garantida", "abrigo e água"));
	}

	// ---------------------------------------------------------------- Pontos (derivados da geometria)

	public static BlockPos leitoMirante(LayoutVale l) {
		Direction porta = Direction.getApproximateNearest(l.ux(), 0, l.uz()).getOpposite();
		return l.mirante().relative(porta.getClockWise(), 2).relative(porta.getOpposite(), 1);
	}

	public static BlockPos aguaMirante(LayoutVale l) {
		Direction porta = Direction.getApproximateNearest(l.ux(), 0, l.uz()).getOpposite();
		return l.mirante().relative(porta.getClockWise(), -2).relative(porta.getOpposite(), 2);
	}

	public static BlockPos painelMirante(LayoutVale l) {
		Direction porta = Direction.getApproximateNearest(l.ux(), 0, l.uz()).getOpposite();
		return l.mirante().relative(porta.getClockWise(), -2);
	}

	public static BlockPos painelEntrada(LayoutVale l) {
		Direction paraVale = Direction.getApproximateNearest(l.ux(), 0, l.uz());
		return l.entrada().relative(paraVale.getClockWise(), 2);
	}
}
