package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * As famílias de cada região, montadas a partir das fichas e do que {@link Vida} guarda. Nada disto é salvo: a mesma região dá
 * sempre as mesmas casas. Para outras áreas: {@link #de}, {@link #lar} e {@link Humor#de}.
 */
@EventBusSubscriber
public final class Familias {
	private record Regiao(int versao, List<Familia> familias, Map<Long, Familia> porPessoa) {
	}

	private static final Map<Long, Regiao> PRONTAS = new HashMap<>();

	private Familias() {
	}

	/** A família de {@code p}, que foi vista em {@code onde}. Nunca é null; quem mora só tem uma família de uma pessoa. */
	public static Familia de(ServerLevel l, Vec3 onde, Pessoa p) {
		int rx = Vida.rx(onde), rz = Vida.rz(onde);
		for (int[] d : new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}}) {
			Familia f = regiao(l, rx + d[0], rz + d[1]).porPessoa.get(p.id());
			if (f != null)
				return f;
		}
		return deFora(p);
	}

	/** A casa de {@code p}, ou null (campo, vila ou mundo sem cidades). */
	public static Familia.@Nullable Lar lar(ServerLevel l, Vec3 onde, Pessoa p) {
		return de(l, onde, p).lar();
	}

	public static List<Familia> da(ServerLevel l, int rx, int rz) {
		return regiao(l, rx, rz).familias;
	}

	/** Famílias com a porta a até {@code raio} blocos, da mais perto para a mais longe. */
	public static List<Familia> perto(ServerLevel l, Vec3 onde, double raio) {
		List<Familia> r = new ArrayList<>();
		int rx = Vida.rx(onde), rz = Vida.rz(onde);
		for (int i = -1; i <= 1; i++)
			for (int j = -1; j <= 1; j++)
				if (i == 0 && j == 0 || Vida.rx(onde.add(i * raio, 0, 0)) == rx + i && Vida.rz(onde.add(0, 0, j * raio)) == rz + j)
					for (Familia f : da(l, rx + i, rz + j))
						if (f.lar() != null && Math.hypot(f.lar().porta().x - onde.x, f.lar().porta().z - onde.z) < raio)
							r.add(f);
		r.sort(Comparator.comparingDouble(f -> f.lar().porta().distanceToSqr(onde)));
		return r;
	}

	private static Regiao regiao(ServerLevel l, int rx, int rz) {
		long k = (long) rx << 32 ^ rz & 0xFFFFFFFFL ^ (long) l.dimension().identifier().hashCode() << 20;
		Regiao r = PRONTAS.get(k);
		if (r == null || r.versao != Vida.versao) {
			if (PRONTAS.size() > 64)
				PRONTAS.clear();
			PRONTAS.put(k, r = montar(l, rx, rz));
		}
		return r;
	}

	// ================================================================ Montagem

	/** Casa em construção. */
	private static final class Casa {
		final long id;
		Pessoa a, b;
		boolean casal;
		final List<Pessoa> avos = new ArrayList<>(), filhos = new ArrayList<>();

		Casa(Pessoa a) {
			id = a.id();
			this.a = a;
		}
	}

	private static Regiao montar(ServerLevel l, int rx, int rz) {
		List<Pessoa> adultos = new ArrayList<>(), idosos = new ArrayList<>();
		for (int n = 0; n < Cidades.MORADORES; n++) {
			Pessoa p = Pessoa.de(Cidades.id(l, rx, rz, n));
			(p.idoso() ? idosos : adultos).add(p);
		}
		List<Casa> casas = juntar(adultos, idosos);
		Map<Long, Casa> onde = new HashMap<>();
		casas.forEach(c -> por(onde, c));
		for (Vida.Fato f : Vida.fatos(l))
			if (f.rx() == rx && f.rz() == rz)
				aplicar(l, f, casas, onde);
		List<Urbanismo.Lote> lotes = new ArrayList<>();
		Malha.Cidade c = lotes(l, rx, rz, lotes);
		List<Familia> r = new ArrayList<>();
		Map<Long, Familia> por = new HashMap<>();
		for (Casa k : casas) {
			if (k.a == null)
				continue;
			Familia f = new Familia(k.id, k.a, k.b, k.casal, List.copyOf(k.avos), List.copyOf(k.filhos), lotes.isEmpty() ? null : lar(l, c, lotes.get(Pessoa.sorte(k.id, 60, lotes.size())), k.id));
			r.add(f);
			f.todos().forEach(p -> por.put(p.id(), f));
		}
		return new Regiao(Vida.versao, r, por);
	}

	/** Forma as casas: casais (de qualquer combinação), quem cria os filhos sozinho, quem divide a casa e quem mora só. */
	private static List<Casa> juntar(List<Pessoa> adultos, List<Pessoa> idosos) {
		adultos.sort(Comparator.comparingLong(p -> Pessoa.mistura(p.id(), 50)));
		List<Casa> r = new ArrayList<>();
		boolean[] usado = new boolean[adultos.size()];
		for (int i = 0; i < adultos.size(); i++) {
			if (usado[i])
				continue;
			usado[i] = true;
			Pessoa a = adultos.get(i);
			Casa c = new Casa(a);
			r.add(c);
			int s = Pessoa.sorte(a.id(), 51, 100);
			boolean estuda = a.oficio() == Oficio.ESTUDANTE;
			if (s < 60 && !estuda) {
				boolean igual = Pessoa.sorte(a.id(), 52, 100) < 9;
				for (int j = i + 1; j < adultos.size() && c.b == null; j++) {
					Pessoa b = adultos.get(j);
					if (!usado[j] && b.oficio() != Oficio.ESTUDANTE && (a.mulher() == b.mulher()) == igual && Math.abs(a.idade() - b.idade()) < 13 && !a.sobrenome().equals(b.sobrenome())) {
						usado[j] = true;
						c.b = b;
						c.casal = true;
					}
				}
			} else if (s < 74 || estuda)
				for (int j = i + 1; j < adultos.size() && c.b == null && s % 2 == 0; j++) // divide a casa
					if (!usado[j] && Math.abs(a.idade() - adultos.get(j).idade()) < 9 && a.laco(adultos.get(j)) == Pessoa.Laco.AMIGO) {
						usado[j] = true;
						c.b = adultos.get(j);
					}
			int filhos = c.casal ? new int[]{0, 1, 1, 2, 2, 3}[Pessoa.sorte(a.id(), 53, 6)] : c.b == null && !estuda && s % 3 == 0 ? 1 + Pessoa.sorte(a.id(), 53, 2) : 0;
			for (int k = 0; k < filhos; k++)
				c.filhos.add(Pessoa.de(Pessoa.parente(a.id(), k, Pessoa.CRIANCA, Pessoa.sorte(a.id(), 54 + k, 2) == 0, c.casal ? c.b.sobrenome() : a.sobrenome())));
			if (!c.filhos.isEmpty() && Pessoa.sorte(a.id(), 58, 100) < 42)
				c.avos.add(Pessoa.de(Pessoa.parente(a.id(), 9, Pessoa.IDOSO, Pessoa.sorte(a.id(), 59, 5) < 3, a.sobrenome())));
		}
		for (Pessoa v : idosos)
			r.add(new Casa(v));
		return r;
	}

	private static void por(Map<Long, Casa> onde, Casa c) {
		for (Pessoa p : new Pessoa[]{c.a, c.b})
			if (p != null)
				onde.put(p.id(), c);
		c.filhos.forEach(p -> onde.put(p.id(), c));
		c.avos.forEach(p -> onde.put(p.id(), c));
	}

	private static void aplicar(ServerLevel l, Vida.Fato f, List<Casa> casas, Map<Long, Casa> onde) {
		Casa x = onde.get(f.a()), y = onde.get(f.b());
		switch (f.tipo()) {
			case CASAMENTO -> {
				if (x == null || y == null || x == y)
					return;
				Casa n = new Casa(Pessoa.de(f.a()));
				n.b = Pessoa.de(f.b());
				n.casal = true;
				for (Casa c : new Casa[]{x, y}) { // os filhos vêm junto; quem dividia a casa fica
					if (c.casal)
						return;
					n.filhos.addAll(c.filhos);
					if (n.avos.isEmpty())
						n.avos.addAll(c.avos);
				}
				sair(x, f.a());
				sair(y, f.b());
				x.filhos.clear();
				x.avos.clear();
				y.filhos.clear();
				y.avos.clear();
				casas.add(n);
				por(onde, n);
			}
			case BEBE -> {
				if (x == null)
					return;
				Pessoa n = Pessoa.de(f.b()).comIdade(2 + (Cidades.dia(l) - f.dia()) / 10);
				x.filhos.add(n);
				onde.put(n.id(), x);
			}
			case MUDANCA, DESPEDIDA, COM_JOGADOR -> {
				if (x != null)
					sair(x, f.a());
			}
			default -> {
			}
		}
	}

	private static void sair(Casa c, long id) {
		c.filhos.removeIf(p -> p.id() == id);
		c.avos.removeIf(p -> p.id() == id);
		if (c.b != null && c.b.id() == id)
			c.b = null;
		else if (c.a != null && c.a.id() == id) {
			c.a = c.b;
			c.b = null;
		} else
			return;
		c.casal = false;
	}

	// ================================================================ Endereço

	/** Os prédios onde se mora, na cidade desta região. */
	private static Malha.@Nullable Cidade lotes(ServerLevel l, int rx, int rz, List<Urbanismo.Lote> saida) {
		int m = Cidades.REGIAO / 2;
		List<Malha.Cidade> v = Metropoles.perto(l, new BlockPos(rx * Cidades.REGIAO + m, 0, rz * Cidades.REGIAO + m));
		for (Malha.Cidade c : v) {
			Urbanismo u = Urbanismo.de(c);
			for (Urbanismo.Lote o : u.lotes) {
				int x = u.mundoX(o.u() + 8), z = u.mundoZ(o.v() + 8);
				if (residencia(o) && Math.floorDiv(x, Cidades.REGIAO) == rx && Math.floorDiv(z, Cidades.REGIAO) == rz)
					saida.add(o);
			}
			if (!saida.isEmpty())
				return c;
		}
		return null;
	}

	private static boolean residencia(Urbanismo.Lote o) {
		return switch (o.modelo()) {
			case CASA_TERREA, CASA_SOBRADO, CASA_VARANDA, SOBRADO_LOJA, PREDIO_BAIXO, PREDIO_MEDIO, PREDIO_ALTO -> true;
			default -> false;
		};
	}

	private static Familia.Lar lar(ServerLevel l, Malha.Cidade c, Urbanismo.Lote o, long id) {
		Urbanismo u = Urbanismo.de(c);
		int y = Metropoles.piso(l, c) + 1, dx = o.frente().getStepX(), dz = o.frente().getStepZ();
		int cu = o.u() + o.a() / 2 + dx * (o.a() / 2 + 1), cv = o.v() + o.b() / 2 + dz * (o.b() / 2 + 1);
		boolean vertical = dx != 0;
		int k = Math.round((vertical ? cu : cv) / (float) Urbanismo.QUADRA), numero = (vertical ? cv : cu) + 10 + (dx + dz > 0 ? 1 : 0);
		boolean predio = o.modelo().altura > 16;
		return new Familia.Lar(u.mundoX(o.u()), y, u.mundoZ(o.v()), u.mundoX(o.u()) + o.a() - 1, y + o.modelo().altura - 4, u.mundoZ(o.v()) + o.b() - 1, new Vec3(u.mundoX(cu) + 0.5, y, u.mundoZ(cv) + 0.5), o.frente(),
				u.nomeDaRua(vertical, k) + ", " + numero + (predio ? ", ap. " + (1 + Pessoa.sorte(id, 61, Math.max(2, o.modelo().altura / 5))) + "0" + (1 + Pessoa.sorte(id, 62, 4)) : ""));
	}

	/** Quem trabalha nos prédios e nas vilas mora em outro bairro: a família existe na conversa, sem endereço. */
	private static Familia deFora(Pessoa p) {
		if (p.crianca())
			return new Familia(p.id(), p, null, false, List.of(), List.of(), null);
		int s = Pessoa.sorte(p.id(), 51, 100);
		if (p.idoso() || s >= 78)
			return new Familia(p.id(), p, null, false, List.of(), List.of(), null);
		boolean igual = Pessoa.sorte(p.id(), 52, 100) < 9;
		Pessoa b = s < 60 ? Pessoa.de(Pessoa.parente(p.id(), 8, Pessoa.ADULTO, igual == p.mulher(), Pessoa.de(p.id() ^ 77).sobrenome())) : null;
		List<Pessoa> filhos = new ArrayList<>();
		for (int k = 0; k < (b == null ? 1 : Pessoa.sorte(p.id(), 53, 3)); k++)
			filhos.add(Pessoa.de(Pessoa.parente(p.id(), k, Pessoa.CRIANCA, Pessoa.sorte(p.id(), 54 + k, 2) == 0, p.sobrenome())));
		return new Familia(p.id(), p, b, b != null, List.of(), filhos, null);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		PRONTAS.clear();
	}
}
