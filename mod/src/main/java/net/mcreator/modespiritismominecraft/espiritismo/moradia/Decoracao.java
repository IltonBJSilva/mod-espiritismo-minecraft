package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.itens.AssentoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** O que há mesmo dentro da casa: serve para as visitas comentarem, para a nota de conforto e para achar por onde andar e onde sentar. */
public final class Decoracao {
	int livros, plantas, camas, assentos, mesas, luzes, quadros, tapetes, fogoes, geladeiras, guardados, bercos, chuveiros, pias, flores, bagunca, claridade;
	/** Canal da televisão ligada, 0 se há uma desligada, −1 se não há. */
	int televisao = -1;
	/** 0 = não há; 1 = desligado; 2 = tocando. */
	int radio;
	boolean comida;
	final List<BlockPos> lugares = new ArrayList<>();
	final List<BlockPos> barulhentos = new ArrayList<>();

	static Decoracao ler(ServerLevel l, Imovel i) {
		Decoracao d = new Decoracao();
		int[] luz = {0, 0};
		int piso = i.chegada().getY();
		Cartorio.Retrato.percorrer(i, p -> {
			BlockState s = l.getBlockState(p);
			if (s.isAir()) {
				if (p.getY() == piso) {
					luz[0] += Math.max(l.getBrightness(LightLayer.BLOCK, p), l.getBrightness(LightLayer.SKY, p) / 2);
					luz[1]++;
				}
				return;
			}
			Block b = s.getBlock();
			if (s.is(Blocks.BOOKSHELF) || s.is(Blocks.CHISELED_BOOKSHELF) || s.is(RegistroMoradia.ESTANTE))
				d.livros++;
			else if (b instanceof FlowerPotBlock || s.is(BlockTags.LEAVES) || s.is(BlockTags.SAPLINGS))
				d.plantas++;
			else if (s.is(BlockTags.FLOWERS) || net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getPath().equals("vaso_flores"))
				d.flores++;
			else if (b instanceof BedBlock) {
				if (s.getValue(BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD)
					d.camas++;
			} else if (b instanceof AssentoBlock || b instanceof StairBlock && s.getValue(StairBlock.HALF) == Half.BOTTOM) {
				d.assentos++;
				if (p.getY() == piso)
					d.lugares.add(p);
			} else if (s.is(RegistroMoradia.MESA))
				d.mesas++;
			else if (s.is(RegistroMoradia.QUADRO))
				d.quadros++;
			else if (s.is(RegistroMoradia.TAPETE) || b instanceof CarpetBlock)
				d.tapetes++;
			else if (s.is(RegistroMoradia.FOGAO) || s.is(Blocks.SMOKER) || s.is(Blocks.FURNACE))
				d.fogoes++;
			else if (s.is(RegistroMoradia.BERCO))
				d.bercos++;
			else if (s.is(RegistroMoradia.CHUVEIRO))
				d.chuveiros++;
			else if (s.is(RegistroMoradia.PIA))
				d.pias++;
			else if (s.is(RegistroMoradia.TELEVISAO)) {
				d.televisao = Math.max(d.televisao, s.getValue(Moveis.CANAL));
				if (s.getValue(Moveis.CANAL) > 0)
					d.barulhentos.add(p);
			} else if (s.is(RegistroMoradia.RADIO)) {
				d.radio = Math.max(d.radio, s.getValue(Moveis.LIGADO) ? 2 : 1);
				if (s.getValue(Moveis.LIGADO))
					d.barulhentos.add(p);
			}
			if (s.getLightEmission(l, p) > 9)
				d.luzes++;
			if (l.getBlockEntity(p) instanceof Container c) {
				d.guardados++;
				if (s.is(RegistroMoradia.GELADEIRA)) {
					d.geladeiras++;
					for (int k = 0; k < c.getContainerSize(); k++)
						d.comida |= c.getItem(k).has(net.minecraft.core.component.DataComponents.FOOD);
				}
			}
		});
		for (BoundingBox b : i.dentro())
			d.bagunca += l.getEntitiesOfClass(ItemEntity.class, AABB.of(b)).size();
		d.claridade = luz[1] == 0 ? 0 : luz[0] / luz[1];
		return d;
	}

	/** De 0 a 100: conta variedade, não quantidade nem luxo. */
	int conforto() {
		int n = 8 + ate(assentos, 3) * 5 + ate(camas, 1) * 12 + ate(fogoes, 1) * 9 + ate(geladeiras, 1) * 6 + ate(plantas + flores, 3) * 4 + ate(livros, 3) * 3 + ate(luzes, 3) * 3 + ate(tapetes, 1) * 4 + ate(quadros, 1) * 4
				+ ate(mesas, 1) * 4 + ate(guardados, 2) * 2 + ate(chuveiros, 1) * 5 + ate(pias, 1) * 3 + (televisao >= 0 || radio > 0 ? 4 : 0) + (claridade >= 7 ? 5 : 0) - Math.min(15, bagunca * 3);
		return Math.clamp(n, 0, 100);
	}

	private static int ate(int n, int m) {
		return Math.min(n, m);
	}

	/** O que mais falta, para a tela: sugestão curta. */
	String sugestao() {
		return camas == 0 ? "Falta um lugar para dormir." : claridade < 6 ? "Está escuro: que tal uma luminária?" : assentos == 0 ? "Quem visita não tem onde sentar." : fogoes == 0 ? "Uma cozinha deixaria a casa com cheiro de comida."
				: plantas + flores == 0 ? "Uma planta alegraria a sala." : chuveiros == 0 ? "Ainda não há chuveiro." : geladeiras == 0 ? "Uma geladeira guardaria a comida da semana." : quadros == 0 ? "As paredes pedem um quadro."
						: bagunca > 0 ? "Há coisas espalhadas pelo chão." : "A casa está uma beleza.";
	}

	/** Comentários verdadeiros de {@code v} sobre esta casa, os mais próprios dela primeiro. */
	List<String> comentarios(Pessoa v, RandomSource r) {
		List<String> a = new ArrayList<>(), b = new ArrayList<>();
		if (livros > 0)
			a.add(livros >= 4 ? "Quanto livro! Você já leu todos?" : "Gosto de casa que tem livro. Me empresta um?");
		if (televisao > 0)
			a.add(switch (televisao) {
				case 1 -> "Não me conte o fim dessa novela, estou atrasad" + (v.mulher() ? "a" : "o") + "!";
				case 2 -> "Olha esse jogo! Aumenta um pouquinho?";
				case 3 -> "É sempre bom saber o que acontece na cidade.";
				case 4 -> "Esse gato Pimpão me faz rir até hoje.";
				default -> "Essa receita eu quero anotar.";
			});
		if (televisao == 0)
			b.add("A televisão está desligada… melhor, assim a gente conversa.");
		if (radio == 2)
			a.add("Adoro essa música. Meus avós ouviam no rádio.");
		if (plantas + flores > 2)
			a.add("Que casa verde! Dá para respirar melhor aqui.");
		else if (plantas + flores > 0)
			b.add("Essa plantinha está bem cuidada.");
		if (bercos > 0)
			a.add("Um berço! Tem gente nova chegando?");
		if (quadros > 0)
			a.add("Esse quadro da casinha me lembra a roça.");
		if (geladeiras > 0)
			b.add(comida ? "Geladeira cheia: aqui ninguém passa fome." : "Vi que a geladeira está vazia… Quer que eu traga uma sopa?");
		if (fogoes > 0)
			b.add("Cozinha arrumada! O que vai sair daí hoje?");
		if (camas > 1)
			b.add("Tem lugar até para hóspede dormir.");
		if (tapetes > 0)
			b.add("Tapete macio… quase tirei os sapatos.");
		if (mesas > 1)
			b.add("Mesa grande é para juntar gente. Chame a rua inteira!");
		if (assentos == 0)
			a.add("Eu fico em pé mesmo, não se preocupe.");
		else
			b.add("Que assento bom! Vou acabar ficando para o jantar.");
		if (claridade < 6)
			a.add("Está um pouco escuro aqui. Uma luminária ajudaria.");
		if (bagunca > 2)
			a.add("Mudança recente? Tem coisa espalhada pelo chão. Acontece lá em casa também.");
		if (conforto() < 30)
			b.add("Está simples, e simples é bom. O resto vem com o tempo.");
		Collections.shuffle(a, new java.util.Random(r.nextLong()));
		Collections.shuffle(b, new java.util.Random(r.nextLong()));
		a.addAll(b);
		return a;
	}

	// ================================================================ Andar dentro de casa

	private static boolean passa(ServerLevel l, BlockPos p) {
		BlockState s = l.getBlockState(p);
		if (s.getBlock() instanceof DoorBlock)
			return true;
		VoxelShape f = s.getCollisionShape(l, p);
		return f.isEmpty() || f.max(Direction.Axis.Y) < 0.2;
	}

	public static boolean livre(ServerLevel l, BlockPos p) {
		return passa(l, p) && passa(l, p.above()) && !l.getBlockState(p.below()).getCollisionShape(l, p.below()).isEmpty();
	}

	/** Caminho de {@code de} até {@code para} (ou até encostar nele) pelo chão do imóvel; vazio se não há. */
	public static List<BlockPos> caminho(ServerLevel l, Imovel i, BlockPos de, BlockPos para, boolean encostar) {
		Map<BlockPos, BlockPos> veio = new HashMap<>();
		ArrayDeque<BlockPos> fila = new ArrayDeque<>();
		fila.add(de);
		veio.put(de, de);
		while (!fila.isEmpty() && veio.size() < 900) {
			BlockPos p = fila.poll();
			if (p.equals(para) || encostar && p.distManhattan(para) == 1) {
				List<BlockPos> r = new ArrayList<>();
				for (BlockPos q = p; !q.equals(de); q = veio.get(q))
					r.add(0, q);
				r.add(0, de);
				return r;
			}
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos q = p.relative(d);
				if (!veio.containsKey(q) && (i.contem(q) || i.porta(q) || q.equals(para)) && livre(l, q)) {
					veio.put(q, p);
					fila.add(q);
				}
			}
		}
		return List.of();
	}

	/** O lado de fora da porta principal. */
	public static BlockPos fora(Imovel i) {
		BlockPos d = i.entrada().subtract(i.chegada());
		return i.entrada().offset(Integer.signum(d.getX()), 0, d.getX() != 0 ? 0 : Integer.signum(d.getZ()));
	}

	/** Direção para onde olha quem senta neste bloco. */
	static float rumo(BlockState s) {
		return s.getBlock() instanceof StairBlock ? s.getValue(StairBlock.FACING).getOpposite().toYRot() : s.hasProperty(BlocoOrientado.FACING) ? s.getValue(BlocoOrientado.FACING).toYRot() : 0;
	}

}
