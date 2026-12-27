package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.TagValueInput;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** O que a loja tem de concreto: a mobília de abertura, a placa com o nome e os produtos à mostra. */
final class Arrumacao {
	private Arrumacao() {
	}

	static void percorrer(Imovel i, Consumer<BlockPos> f) {
		for (BoundingBox b : i.dentro())
			for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()))
				f.accept(p.immutable());
	}

	static boolean carregado(ServerLevel l, Imovel i) {
		for (BoundingBox b : i.dentro())
			if (!l.hasChunksAt(b.minX() - 2, b.minZ() - 2, b.maxX() + 2, b.maxZ() + 2))
				return false;
		return true;
	}

	/** A caixa registradora desta loja, ou null. */
	static BlockPos caixa(ServerLevel l, Imovel i) {
		BlockPos[] r = {null};
		percorrer(i, p -> {
			if (r[0] == null && l.getBlockState(p).is(RegistroComercio.CAIXA_REGISTRADORA.get()))
				r[0] = p;
		});
		return r[0];
	}

	static List<BlockPos> expositores(ServerLevel l, Imovel i) {
		List<BlockPos> r = new ArrayList<>();
		percorrer(i, p -> {
			if (l.getBlockState(p).getBlock() instanceof ExpositorBlock)
				r.add(p);
		});
		return r;
	}

	// ================================================================ Mobília de abertura

	/** Do salão para dentro: {@code u} ao longo da fachada, {@code v} da porta para o fundo. */
	private record Salao(BlockPos canto, Direction lado, Direction fundo, int largura, int profundidade, int porta) {
		BlockPos em(int u, int v) {
			return canto.relative(lado, u).relative(fundo, v);
		}

		static Salao de(Imovel i) {
			BoundingBox b = i.dentro().get(0);
			BlockPos d = i.chegada().subtract(i.entrada());
			Direction fundo = Math.abs(d.getX()) > Math.abs(d.getZ()) ? d.getX() > 0 ? Direction.EAST : Direction.WEST : d.getZ() > 0 ? Direction.SOUTH : Direction.NORTH;
			Direction lado = fundo.getClockWise();
			int x = lado.getStepX() + fundo.getStepX() > 0 ? b.minX() : b.maxX(), z = lado.getStepZ() + fundo.getStepZ() > 0 ? b.minZ() : b.maxZ();
			BlockPos canto = new BlockPos(x, b.minY(), z), q = i.entrada().subtract(canto);
			boolean noX = lado.getAxis() == Direction.Axis.X;
			return new Salao(canto, lado, fundo, noX ? b.getXSpan() : b.getZSpan(), noX ? b.getZSpan() : b.getXSpan(), q.getX() * lado.getStepX() + q.getZ() * lado.getStepZ());
		}
	}

	/** Tira os móveis antigos do ponto (menos o que o jogador pôs) e monta balcão, caixa, prateleiras e bancas. */
	static boolean montar(ServerLevel l, Imovel i) {
		if (!carregado(l, i))
			return false;
		Salao s = Salao.de(i);
		int w = s.largura, d = s.profundidade;
		BoundingBox sala = i.dentro().get(0);
		for (BlockPos q : BlockPos.betweenClosed(sala.minX(), sala.minY(), sala.minZ(), sala.maxX(), sala.maxY(), sala.maxZ())) {
			BlockState b = l.getBlockState(q);
			boolean lustre = q.getY() > sala.minY() + 1 && (b.getLightEmission(l, q) > 0 || b.is(Blocks.IRON_CHAIN));
			if (!b.isAir() && !lustre && !(b.getBlock() instanceof DoorBlock) && !guardado(l, q))
				l.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
		}
		Direction frente = s.fundo.getOpposite();
		boolean direita = s.porta >= w / 2; // a passagem para trás do balcão fica do lado da porta
		boolean rasa = d < 7;
		int balcao = d - 3;
		int de = direita ? rasa ? 0 : 0 : rasa ? w - 4 : 1, ate = direita ? rasa ? 3 : w - 2 : w - 1;
		for (int u = de; u <= ate; u++)
			por(l, i, s.em(u, balcao), RegistroLoja.BALCAO.get(), frente);
		BlockPos meio = s.em((de + ate) / 2, balcao);
		if (l.getBlockState(meio).is(RegistroLoja.BALCAO.get()))
			por(l, i, meio.above(), RegistroComercio.CAIXA_REGISTRADORA.get(), frente);
		for (int u = 0; u < w; u++)
			por(l, i, s.em(u, d - 1), RegistroLoja.PRATELEIRA.get(), frente);
		if (!rasa)
			for (int v = 1; v < balcao; v++) {
				if (w >= 4 || direita)
					por(l, i, s.em(0, v), v == 1 ? RegistroLoja.VITRINE.get() : RegistroLoja.PRATELEIRA.get(), s.lado);
				if (w >= 4 || !direita)
					por(l, i, s.em(w - 1, v), v == 1 ? RegistroLoja.VITRINE.get() : RegistroLoja.PRATELEIRA.get(), s.lado.getOpposite());
			}
		if (rasa) // sala larga: ilhas do outro lado do balcão
			for (int k = 0; k < 4; k++)
				por(l, i, s.em(direita ? w - 1 - k : k, d - 3), k % 2 == 0 ? RegistroLoja.BANCA.get() : RegistroLoja.VITRINE.get(), frente);
		else if (w >= 6)
			for (int u = 2; u < w - 2; u++) {
				if (Math.abs(u - s.porta) < 1 && w > 6)
					continue;
				por(l, i, s.em(u, 2), RegistroLoja.BANCA.get(), frente);
			}
		return true;
	}

	private static boolean guardado(ServerLevel l, BlockPos q) {
		return ProtecaoCidade.deJogador(l, q) || l.getBlockEntity(q) instanceof Container c && !c.isEmpty();
	}

	private static void por(ServerLevel l, Imovel i, BlockPos q, Block b, Direction frente) {
		for (BlockPos p : i.portas()) // nunca na frente de uma porta
			if (p.distManhattan(q) <= 1)
				return;
		if (i.contem(q) && l.getBlockState(q).isAir())
			l.setBlock(q, b.defaultBlockState().setValue(BlocoOrientado.FACING, frente), 3);
	}

	// ================================================================ Placa

	/** Escreve o nome na placa da frente, guardando como ela era. */
	static void placa(ServerLevel l, LojaDona o, Imovel i) {
		BlockPos p = i.letreiro();
		if (p == null || !l.isLoaded(p))
			return;
		if (!(l.getBlockEntity(p) instanceof SignBlockEntity) && l.getBlockState(p).isAir()) {
			Direction fora = Direction.getApproximateNearest(i.entrada().subtract(i.chegada()).getCenter().subtract(0.5, 0.5, 0.5));
			BlockState s = Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, fora);
			if (!s.canSurvive(l, p))
				return;
			if (o.placaAntes == null)
				o.placaAntes = new CompoundTag();
			l.setBlock(p, s, 3);
		}
		if (!(l.getBlockEntity(p) instanceof SignBlockEntity b))
			return;
		if (o.placaAntes == null)
			o.placaAntes = b.saveCustomOnly(l.registryAccess());
		String[] n = linhas(o.nome);
		PecaEspirita.escreverPlaca(b, PecaEspirita.texto("✿", n[0], n[1], o.aberta ? "Aberta" : "Fechada"), l.registryAccess());
		b.setChanged();
	}

	/** Parte o nome em duas linhas de placa, de preferência num espaço. */
	static String[] linhas(String nome) {
		if (nome.length() <= 14)
			return new String[]{nome, ""};
		int c = nome.lastIndexOf(' ', 14);
		if (c < nome.length() - 15 || c <= 0)
			c = Math.min(14, nome.length());
		return new String[]{nome.substring(0, c).strip(), nome.substring(c).strip()};
	}

	static void placaDeAntes(ServerLevel l, LojaDona o, Imovel i) {
		if (o.placaAntes == null || i.letreiro() == null || !(l.getBlockEntity(i.letreiro()) instanceof SignBlockEntity b))
			return;
		if (o.placaAntes.isEmpty())
			l.setBlock(i.letreiro(), Blocks.AIR.defaultBlockState(), 3);
		else {
			b.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, l.registryAccess(), o.placaAntes));
			b.setChanged();
			l.sendBlockUpdated(i.letreiro(), b.getBlockState(), b.getBlockState(), 3);
		}
	}

	// ================================================================ Produtos à mostra

	/** Espalha os produtos pelos expositores: quanto mais estoque, mais lugares ocupados. */
	static void mostrar(ServerLevel l, Imovel i, List<LojaDona.Produto> produtos) {
		if (!carregado(l, i))
			return;
		List<BlockPos> onde = expositores(l, i);
		int vagas = 0;
		for (BlockPos p : onde)
			vagas += l.getBlockEntity(p) instanceof ExpositorEntity e ? e.cabem() : 0;
		List<Identifier> fila = new ArrayList<>();
		for (int volta = 0; fila.size() < vagas; volta++) {
			int antes = fila.size();
			for (LojaDona.Produto x : produtos)
				if (x.quantos > volta * 2 && fila.size() < vagas)
					fila.add(x.item);
			if (fila.size() == antes)
				break;
		}
		// Uma peça para cada móvel por vez: com pouco estoque, nenhum fica vazio ao lado de outro cheio.
		List<List<Identifier>> cada = new ArrayList<>();
		onde.forEach(p -> cada.add(new ArrayList<>()));
		for (int k = 0, volta = 0; k < fila.size() && volta < 8; volta++)
			for (int m = 0; m < onde.size() && k < fila.size(); m++)
				if (l.getBlockEntity(onde.get(m)) instanceof ExpositorEntity e && volta < e.cabem())
					cada.get(m).add(fila.get(k++));
		for (int m = 0; m < onde.size(); m++)
			if (l.getBlockEntity(onde.get(m)) instanceof ExpositorEntity e)
				e.mostrar(cada.get(m));
	}
}
