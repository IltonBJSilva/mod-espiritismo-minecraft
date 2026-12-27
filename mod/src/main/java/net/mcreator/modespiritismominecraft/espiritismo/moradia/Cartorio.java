package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** O livro do mundo: quem é dono ou inquilino de quê. Fica salvo com a superfície. */
public final class Cartorio {
	public static final MapCodec<Cartorio> CODEC = CompoundTag.CODEC.xmap(Cartorio::ler, Cartorio::escrever).fieldOf("valor");

	public final Map<Long, Posse> posses = new LinkedHashMap<>();

	public static Cartorio de(MinecraftServer s) {
		return s.overworld().getData(RegistroMoradia.CARTORIO);
	}

	/** Um imóvel que tem dono ou inquilino. */
	public static final class Posse {
		public final long chave;
		public final UUID dono;
		public String nomeDono;
		public final boolean aluguel;
		/** Compra: o que foi pago. Aluguel: a soma do que já foi pago. */
		int pago;
		int semanal;
		/** Dia do jogo do próximo aluguel e fim do contrato. */
		int vence, fim;
		/** Aluguel atrasado, sem juros; {@code parcelas} > 0 quando foi dividido. */
		int devido, parcelas;
		/** Desconto já combinado neste contrato. */
		boolean conversou;
		boolean trancada = true;
		/** Quem pode entrar sem bater: jogadores. */
		final Map<UUID, String> convidados = new LinkedHashMap<>();
		int desde;
		/** O bolo dos vizinhos já veio? */
		boolean bolo;
		/** Sala cedida a um profissional (id da pessoa) ou 0. */
		public long cedida;
		int recebidoAte;
		Retrato retrato;
		private Imovel imovel;

		public Posse(long chave, UUID dono, String nome, boolean aluguel) {
			this.chave = chave;
			this.dono = dono;
			this.nomeDono = nome;
			this.aluguel = aluguel;
		}

		/** O imóvel na planta; null se a planta mudou e ele não existe mais. */
		public Imovel imovel(ServerLevel l) {
			if (imovel == null)
				imovel = Imoveis.porChave(l, chave);
			return imovel;
		}

		public boolean entra(UUID quem) {
			return dono.equals(quem) || convidados.containsKey(quem);
		}
	}

	/** Como o lugar era antes: devolvido assim quando a pessoa se muda. */
	record Retrato(List<BlockState> cores, byte[] pontos) {
		static Retrato tirar(ServerLevel l, Imovel i) {
			List<BlockState> cores = new ArrayList<>();
			Map<BlockState, Integer> n = new HashMap<>();
			java.io.ByteArrayOutputStream b = new java.io.ByteArrayOutputStream();
			percorrer(i, p -> {
				BlockState s = l.getBlockState(p);
				int k = n.computeIfAbsent(s, x -> {
					cores.add(x);
					return cores.size() - 1;
				});
				b.write(k >> 8);
				b.write(k);
			});
			return new Retrato(cores, b.toByteArray());
		}

		BlockState em(int k) {
			int c = (pontos[k * 2] & 255) << 8 | pontos[k * 2 + 1] & 255;
			return cores.get(Math.min(c, cores.size() - 1));
		}

		int tamanho() {
			return pontos.length / 2;
		}

		static void percorrer(Imovel i, java.util.function.Consumer<BlockPos> f) {
			for (BoundingBox b : i.dentro())
				for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()))
					f.accept(p.immutable());
		}
	}

	public Collection<Posse> todas() {
		return posses.values();
	}

	public List<Posse> de(UUID quem) {
		return posses.values().stream().filter(p -> p.dono.equals(quem)).toList();
	}

	// ================================================================ Gravação

	private CompoundTag escrever() {
		CompoundTag r = new CompoundTag();
		ListTag l = new ListTag();
		for (Posse p : posses.values()) {
			CompoundTag t = new CompoundTag();
			t.putLong("chave", p.chave);
			t.putString("dono", p.dono.toString());
			t.putString("nome", p.nomeDono);
			t.putBoolean("aluguel", p.aluguel);
			t.putIntArray("contas", new int[]{p.pago, p.semanal, p.vence, p.fim, p.devido, p.parcelas, p.desde, p.recebidoAte});
			t.putBoolean("conversou", p.conversou);
			t.putBoolean("trancada", p.trancada);
			t.putBoolean("bolo", p.bolo);
			t.putLong("cedida", p.cedida);
			CompoundTag c = new CompoundTag();
			p.convidados.forEach((k, v) -> c.putString(k.toString(), v));
			t.put("convidados", c);
			if (p.retrato != null) {
				ListTag cores = new ListTag();
				p.retrato.cores.forEach(s -> cores.add(NbtUtils.writeBlockState(s)));
				t.put("cores", cores);
				t.putByteArray("pontos", p.retrato.pontos);
			}
			l.add(t);
		}
		r.put("posses", l);
		return r;
	}

	private static Cartorio ler(CompoundTag r) {
		Cartorio c = new Cartorio();
		ListTag l = r.getListOrEmpty("posses");
		for (int i = 0; i < l.size(); i++) {
			CompoundTag t = l.getCompoundOrEmpty(i);
			UUID dono = uuid(t.getStringOr("dono", ""));
			if (dono == null)
				continue;
			Posse p = new Posse(t.getLongOr("chave", 0), dono, t.getStringOr("nome", "?"), t.getBooleanOr("aluguel", false));
			int[] n = java.util.Arrays.copyOf(t.getIntArray("contas").orElse(new int[0]), 8);
			p.pago = n[0];
			p.semanal = n[1];
			p.vence = n[2];
			p.fim = n[3];
			p.devido = n[4];
			p.parcelas = n[5];
			p.desde = n[6];
			p.recebidoAte = n[7];
			p.conversou = t.getBooleanOr("conversou", false);
			p.trancada = t.getBooleanOr("trancada", true);
			p.bolo = t.getBooleanOr("bolo", true);
			p.cedida = t.getLongOr("cedida", 0);
			CompoundTag g = t.getCompoundOrEmpty("convidados");
			for (String k : g.keySet())
				if (uuid(k) != null)
					p.convidados.put(uuid(k), g.getStringOr(k, "?"));
			ListTag cores = t.getListOrEmpty("cores");
			if (!cores.isEmpty()) {
				List<BlockState> s = new ArrayList<>();
				for (int k = 0; k < cores.size(); k++)
					s.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK, cores.getCompoundOrEmpty(k)));
				p.retrato = new Retrato(s, t.getByteArray("pontos").orElse(new byte[0]));
			}
			c.posses.put(p.chave, p);
		}
		return c;
	}

	private static UUID uuid(String s) {
		try {
			return UUID.fromString(s);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
