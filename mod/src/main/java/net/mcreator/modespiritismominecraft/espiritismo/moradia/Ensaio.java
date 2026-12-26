package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio.Posse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Atalhos da Ferramenta do Desenvolvedor para a moradia. Cada um devolve o que aconteceu. */
public final class Ensaio {
	private Ensaio() {
	}

	/** Compra ou aluga a moradia livre mais próxima e leva o jogador para dentro. */
	public static String morar(ServerPlayer p, boolean aluguel, Imovel.Tipo tipo) {
		ServerLevel l = Moradia.terra(p);
		Cartorio c = Cartorio.de(l.getServer());
		Imovel i = Imoveis.daCidade(l, p.blockPosition()).stream().filter(x -> x.tipo() == tipo && !c.posses.containsKey(x.chave())).min(Comparator.comparingDouble(x -> x.entrada().distSqr(p.blockPosition()))).orElse(null);
		if (i == null)
			return "Não há " + tipo.nome + " livre na cidade mais próxima.";
		Carteira.guardar(p, aluguel ? i.aluguel() : i.preco());
		p.teleportTo(l, i.chegada().getX() + 0.5, i.chegada().getY(), i.chegada().getZ() + 0.5, Set.of(), i.frente().getOpposite().toYRot(), 0, true);
		String erro = Moradia.fechar(p, i, aluguel);
		return erro == null ? i.titulo() : erro;
	}

	/** Põe os móveis novos encostados nas paredes livres da casa em que se está. */
	public static String mobiliar(ServerPlayer p) {
		Imovel i = Moradia.emCasa(p);
		if (i == null)
			return "Entre primeiro em um imóvel seu.";
		ServerLevel l = p.level();
		List<BlockState> quais = new ArrayList<>();
		for (var b : List.of(RegistroMoradia.SOFA, RegistroMoradia.SOFA, RegistroMoradia.TELEVISAO, RegistroMoradia.LUMINARIA, RegistroMoradia.GELADEIRA, RegistroMoradia.FOGAO, RegistroMoradia.PIA, RegistroMoradia.ESTANTE, RegistroMoradia.RADIO,
				RegistroMoradia.POLTRONA, RegistroMoradia.CHUVEIRO, RegistroMoradia.BERCO, RegistroMoradia.ARMARIO, RegistroMoradia.CRIADO_MUDO))
			quais.add(b.get().defaultBlockState());
		quais.set(2, quais.get(2).setValue(Moveis.CANAL, 4));
		quais.set(3, quais.get(3).setValue(Moveis.LIGADO, true));
		int y = i.chegada().getY();
		int[] n = {0};
		Cartorio.Retrato.percorrer(i, q -> {
			if (q.getY() != y || n[0] >= quais.size() || !l.getBlockState(q).isAir() || q.distManhattan(i.entrada()) < 3 || !l.getBlockState(q.above()).isAir() || l.canSeeSky(q.above(2)))
				return;
			for (Direction d : Direction.Plane.HORIZONTAL)
				if (l.getBlockState(q.relative(d)).isFaceSturdy(l, q.relative(d), d.getOpposite()) && l.getBlockState(q.relative(d.getOpposite())).isAir()) {
					l.setBlock(q, quais.get(n[0]++).setValue(BlocoOrientado.FACING, d.getOpposite()), 3);
					ProtecaoCidade.marcar(l, q);
					return;
				}
		});
		return n[0] + " móveis no lugar.";
	}

	/** Um piso claro no alto, acima dos prédios, com os móveis em fila: nada da cidade é trocado. */
	public static void mostruario(ServerPlayer p) {
		ServerLevel l = p.level();
		BlockPos a = p.blockPosition();
		int y = l.getMinY();
		for (BlockPos q : BlockPos.betweenClosed(a.offset(-12, 0, -4), a.offset(12, 0, 10)))
			y = Math.max(y, l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, q.getX(), q.getZ()));
		BlockPos b = a.atY(Math.min(y + 6, l.getMaxY() - 8));
		for (BlockPos q : BlockPos.betweenClosed(b.offset(-12, -1, -4), b.offset(12, -1, 10)))
			l.setBlock(q, net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
		p.teleportTo(l, b.getX() + 0.5, b.getY(), b.getZ() + 0.5, java.util.Set.of(), 0, 10, true);
		vitrine(p);
	}

	/** Todos os móveis em fila, em frente ao jogador, para olhar de perto. */
	public static void vitrine(ServerPlayer p) {
		ServerLevel l = p.level();
		Direction f = p.getDirection(), lado = f.getClockWise();
		BlockPos o = p.blockPosition().relative(f, 5);
		int k = 0;
		for (var b : List.of(RegistroMoradia.FOGAO, RegistroMoradia.GELADEIRA, RegistroMoradia.PIA, RegistroMoradia.MESA, RegistroMoradia.MESA, RegistroMoradia.SOFA, RegistroMoradia.SOFA, RegistroMoradia.SOFA, RegistroMoradia.POLTRONA,
				RegistroMoradia.TELEVISAO, RegistroMoradia.ESTANTE, RegistroMoradia.LUMINARIA, RegistroMoradia.RADIO, RegistroMoradia.BERCO, RegistroMoradia.ARMARIO, RegistroMoradia.CRIADO_MUDO, RegistroMoradia.CAMA, RegistroMoradia.CHUVEIRO)) {
			BlockPos q = o.relative(lado, k++ - 9);
			BlockState s = b.get().defaultBlockState();
			if (s.hasProperty(BlocoOrientado.FACING))
				s = s.setValue(BlocoOrientado.FACING, f.getOpposite());
			if (s.hasProperty(Moveis.CANAL))
				s = s.setValue(Moveis.CANAL, 4);
			if (s.hasProperty(Moveis.LIGADO))
				s = s.setValue(Moveis.LIGADO, true);
			if (s.getBlock() instanceof BedBlock) {
				l.setBlock(q, s.setValue(BedBlock.FACING, f), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				l.setBlock(q.relative(f), s.setValue(BedBlock.FACING, f).setValue(BedBlock.PART, BedPart.HEAD), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			} else
				l.setBlock(q, s, 3);
		}
	}

	/** Faz amizade com um morador da região e já o convida. */
	public static String visita(ServerPlayer p) {
		Pessoa q = Cidades.sortear(p.level(), p.position(), RandomSource.create(7), id -> false);
		var v = p.getData(RegistroConvivio.VINCULOS).de(q.id());
		v.aproximar(Math.max(0, 40 - v.confianca()));
		return Visitas.convidar(p, q.id());
	}

	public static String bolo(ServerPlayer p) {
		Imovel i = Moradia.emCasa(p);
		if (i == null)
			return "Entre primeiro em um imóvel seu.";
		Moradia.posse(p, i.chave()).bolo = false;
		return Visitas.bolo(p, i) ? "Alguém vem aí." : "Você já tem visita.";
	}

	/** Passa uma semana de aluguel. */
	public static String semana(ServerPlayer p) {
		for (Posse o : Cartorio.de(p.level().getServer()).de(p.getUUID()))
			if (o.aluguel) {
				o.vence = 0;
				Moradia.aluguel(p, o, Cidades.dia(Moradia.terra(p)));
				return "Devendo: " + o.devido;
			}
		return "Você não aluga nada.";
	}

	public static String devolver(ServerPlayer p) {
		Imovel i = Moradia.emCasa(p);
		if (i == null)
			return "Entre primeiro em um imóvel seu.";
		String erro = Moradia.devolver(p, Moradia.posse(p, i.chave()));
		return erro == null ? "Chaves entregues." : erro;
	}
}
