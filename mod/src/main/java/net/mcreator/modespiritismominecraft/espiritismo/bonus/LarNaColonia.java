package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Censo;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Aparelho;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoBlock;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * O lar que o jogador recebe em Nosso Lar: uma casa que já existe na cidade, uma por pessoa, com o nome na entrada. O que se acrescenta
 * fica anotado e volta ao lugar se a cidade for refeita por uma versão nova.
 */
public final class LarNaColonia {
	/** @param enfeites um bit por {@link Enfeite} */
	record Lar(String edificio, String nome, int enfeites) {
		static final Codec<Lar> CODEC = RecordCodecBuilder.create(
				i -> i.group(Codec.STRING.fieldOf("edificio").forGetter(Lar::edificio), Codec.STRING.fieldOf("nome").forGetter(Lar::nome), Codec.INT.optionalFieldOf("enfeites", 0).forGetter(Lar::enfeites)).apply(i, Lar::new));
	}

	/** O que se pode pedir para a casa. */
	public enum Enfeite {
		TAPETE("Tapete azul", "blue_carpet"), LUZ("Luz de leitura", "lantern"), LIVROS("Mais uma estante", "bookshelf"), FLORES("Flores na entrada", "pink_tulip"), MUSICA("Aparelho de música", "mod_espiritismo_minecraft:aparelho_musica"),
		MEMORIAS("Arquivo das memórias", "mod_espiritismo_minecraft:arquivo_memorias");

		public final String nome, icone;

		Enfeite(String nome, String icone) {
			this.nome = nome;
			this.icone = icone;
		}
	}

	private LarNaColonia() {
	}

	private static Map<String, Lar> lares(ServerLevel l) {
		return l.getData(RegistroBonus.LARES);
	}

	@Nullable
	static Lar de(ServerPlayer p) {
		return lares(p.level()).get(p.getUUID().toString());
	}

	private static void guardar(ServerPlayer p, Lar lar) {
		Map<String, Lar> m = new HashMap<>(lares(p.level()));
		m.put(p.getUUID().toString(), lar);
		p.level().setData(RegistroBonus.LARES, m);
	}

	/** A casa livre mais próxima do bairro residencial; as variantes 0, 1 e 5 têm o mesmo térreo mobiliado. */
	static LayoutColonia.@Nullable Edificio livre(ServerLevel l) {
		Set<String> tomadas = new HashSet<>();
		lares(l).values().forEach(x -> tomadas.add(x.edificio));
		BlockPos c = ColoniaApi.local(l, "centro"), b = ColoniaApi.local(l, "residencias");
		int bx = c == null || b == null ? 0 : b.getX() - c.getX(), bz = c == null || b == null ? 0 : b.getZ() - c.getZ();
		LayoutColonia.Edificio melhor = null;
		long menor = Long.MAX_VALUE;
		for (LayoutColonia.Edificio e : Censo.moradias())
			if ((e.variante() == 0 || e.variante() == 1 || e.variante() == 5) && !tomadas.contains(e.id())) {
				long dx = e.cx() - bx, dz = e.cz() - bz, q = dx * dx + dz * dz;
				if (q < menor) {
					menor = q;
					melhor = e;
				}
			}
		return melhor;
	}

	static boolean receber(ServerPlayer p) {
		LayoutColonia.Edificio e = de(p) != null ? null : livre(p.level());
		if (e == null)
			return false;
		guardar(p, new Lar(e.id(), p.getGameProfile().name(), 0));
		return true;
	}

	static boolean tem(Lar l, Enfeite e) {
		return (l.enfeites >> e.ordinal() & 1) == 1;
	}

	static void enfeitar(ServerPlayer p, Enfeite e) {
		Lar l = de(p);
		if (l != null)
			guardar(p, new Lar(l.edificio, l.nome, l.enfeites | 1 << e.ordinal()));
	}

	/** Testes e Ferramenta do Desenvolvedor. */
	static void deixar(ServerPlayer p) {
		Lar lar = de(p);
		Map<String, Lar> m = new HashMap<>(lares(p.level()));
		m.remove(p.getUUID().toString());
		p.level().setData(RegistroBonus.LARES, m);
		BlockPos c = ColoniaApi.local(p.level(), "centro");
		if (lar == null || c == null)
			return;
		for (Peca a : pecas(c, new Lar(lar.edificio, lar.nome, -1)))
			if (p.level().isLoaded(a.pos) && p.level().getBlockState(a.pos).is(a.estado.getBlock()))
				p.level().setBlock(a.pos, Blocks.AIR.defaultBlockState(), 2 | 16);
	}

	/** Onde ficar diante da porta (null: sem lar, ou fora de Nosso Lar). */
	@Nullable
	static Vec3 porta(ServerPlayer p) {
		Lar l = de(p);
		BlockPos c = ColoniaApi.local(p.level(), "centro");
		return l == null || c == null || LayoutColonia.edificio(l.edificio) == null ? null : AparelhosColonia.ponto(c, l.edificio, 0, 1, 5);
	}

	/** Está dentro da própria casa? */
	static boolean emCasa(ServerPlayer p) {
		Lar l = de(p);
		BlockPos c = ColoniaApi.local(p.level(), "centro");
		if (l == null || c == null || LayoutColonia.edificio(l.edificio) == null)
			return false;
		Vec3 d = p.position().subtract(AparelhosColonia.ponto(c, l.edificio, 0, 1, 0));
		return Math.abs(d.x) < 3.2 && Math.abs(d.z) < 3.2 && d.y > -.6 && d.y < 3.5;
	}

	// ================================================================ Peças

	record Peca(BlockPos pos, BlockState estado) {
	}

	/** Tudo o que a casa deste lar tem a mais, com a cidade centrada em {@code centro}. */
	static List<Peca> pecas(BlockPos centro, Lar lar) {
		List<Peca> v = new java.util.ArrayList<>();
		v.add(peca(centro, lar, 1, 2, 4, Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, AparelhosColonia.virar(lar.edificio, Direction.SOUTH))));
		if (tem(lar, Enfeite.TAPETE))
			for (int x = -1; x <= 1; x++)
				for (int z = -1; z <= 1; z++)
					v.add(peca(centro, lar, x, 1, z, (x == 0 && z == 0 ? Blocks.WHITE_CARPET : Blocks.LIGHT_BLUE_CARPET).defaultBlockState()));
		if (tem(lar, Enfeite.LUZ)) {
			v.add(peca(centro, lar, 2, 1, 1, Blocks.BIRCH_FENCE.defaultBlockState()));
			v.add(peca(centro, lar, 2, 2, 1, Blocks.LANTERN.defaultBlockState()));
		}
		if (tem(lar, Enfeite.LIVROS))
			for (int y = 1; y <= 2; y++)
				v.add(peca(centro, lar, -2, y, -1, Blocks.BOOKSHELF.defaultBlockState()));
		if (tem(lar, Enfeite.FLORES))
			for (int x = -1; x <= 1; x += 2)
				v.add(peca(centro, lar, x, 1, 4, (x < 0 ? Blocks.POTTED_PINK_TULIP : Blocks.POTTED_FLOWERING_AZALEA).defaultBlockState()));
		if (tem(lar, Enfeite.MUSICA))
			v.add(peca(centro, lar, 2, 1, 2, AparelhoBlock.estado(Aparelho.MUSICA, AparelhosColonia.virar(lar.edificio, Direction.WEST))));
		if (tem(lar, Enfeite.MEMORIAS))
			v.add(peca(centro, lar, 0, 1, -2, AparelhoBlock.estado(Aparelho.ARQUIVO, AparelhosColonia.virar(lar.edificio, Direction.SOUTH))));
		return v;
	}

	private static Peca peca(BlockPos centro, Lar lar, int x, int y, int z, BlockState s) {
		return new Peca(BlockPos.containing(AparelhosColonia.ponto(centro, lar.edificio, x, y, z)), s);
	}

	/** Põe no lugar o que faltar nas casas próximas. Só escreve onde está vago. */
	static void arrumar(ServerLevel l, BlockPos perto) {
		BlockPos c = ColoniaApi.local(l, "centro");
		if (c == null)
			return;
		for (Lar lar : lares(l).values()) {
			LayoutColonia.Edificio e = LayoutColonia.edificio(lar.edificio);
			if (e != null && c.offset(e.cx(), 1, e.cz()).closerThan(perto, 40))
				arrumar(l, c, lar);
		}
	}

	static void arrumar(ServerLevel l, BlockPos centro, Lar lar) {
		for (Peca a : pecas(centro, lar)) {
			if (!l.isLoaded(a.pos) || !l.getBlockState(a.pos).canBeReplaced())
				continue;
			l.setBlock(a.pos, a.estado, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			if (l.getBlockEntity(a.pos) instanceof SignBlockEntity s) {
				s.setText(s.getFrontText().setMessage(1, Component.literal("Lar de")).setMessage(2, Component.literal(lar.nome)), true);
				s.setWaxed(true);
				s.setChanged();
				l.sendBlockUpdated(a.pos, a.estado, a.estado, Block.UPDATE_CLIENTS);
			}
		}
	}
}
