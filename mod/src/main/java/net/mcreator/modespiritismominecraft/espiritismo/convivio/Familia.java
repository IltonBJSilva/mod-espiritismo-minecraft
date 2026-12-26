package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Quem mora junto. {@code a} e {@code b} são os adultos da casa (b pode faltar; {@code casal}: são um par). Os avós são pais de
 * {@code a}; os filhos, dos dois.
 */
public record Familia(long id, Pessoa a, @Nullable Pessoa b, boolean casal, List<Pessoa> avos, List<Pessoa> filhos, @Nullable Lar lar) {
	/** A casa: prédio ({@code x0..x1}, {@code z0..z1}, da calçada para cima), ponto na calçada em frente e endereço. */
	public record Lar(int x0, int y, int z0, int x1, int y1, int z1, Vec3 porta, Direction frente, String endereco) {
	}

	public List<Pessoa> todos() {
		List<Pessoa> l = new ArrayList<>();
		l.add(a);
		if (b != null)
			l.add(b);
		l.addAll(filhos);
		l.addAll(avos);
		return l;
	}

	@Nullable
	public Pessoa membro(long id) {
		for (Pessoa p : todos())
			if (p.id() == id)
				return p;
		return null;
	}

	private static boolean em(List<Pessoa> l, long id) {
		for (Pessoa p : l)
			if (p.id() == id)
				return true;
		return false;
	}

	/** O que {@code o} é de {@code p}, com o possessivo ("minha filha"); "" se não são da mesma casa. */
	public String parentesco(Pessoa p, Pessoa o) {
		if (p.id() == o.id() || membro(p.id()) == null || membro(o.id()) == null)
			return "";
		boolean m = o.mulher(), pf = em(filhos, p.id()), of = em(filhos, o.id()), pv = em(avos, p.id()), ov = em(avos, o.id());
		if (pf && of)
			return m ? "minha irmã" : "meu irmão";
		if (of)
			return pv ? m ? "minha neta" : "meu neto" : m ? "minha filha" : "meu filho";
		if (pf)
			return ov ? m ? "minha avó" : "meu avô" : m ? "minha mãe" : "meu pai";
		if (pv && ov)
			return m ? "minha companheira" : "meu companheiro";
		if (ov)
			return p.id() == a.id() ? m ? "minha mãe" : "meu pai" : m ? "minha sogra" : "meu sogro";
		if (pv)
			return o.id() == a.id() ? m ? "minha filha" : "meu filho" : m ? "minha nora" : "meu genro";
		return casal ? m ? "minha esposa" : "meu marido" : m ? "minha amiga, com quem divido a casa" : "meu amigo, com quem divido a casa";
	}

	/** Só o nome do parentesco, sem possessivo ("filha"). */
	public static String curto(String parentesco) {
		String s = parentesco.startsWith("minha ") ? parentesco.substring(6) : parentesco.startsWith("meu ") ? parentesco.substring(4) : parentesco;
		int v = s.indexOf(',');
		return v < 0 ? s : s.substring(0, v);
	}

	public String sobrenome() {
		return a.sobrenome();
	}
}
