package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import com.mojang.serialization.Codec;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A vida que passa nas cidades. As famílias saem das fichas; aqui fica só o que mudou depois (namoro, casamento, bebê, mudança,
 * despedida, amizade e desavença), em poucos números por fato.
 */
public final class Vida {
	public enum Tipo {
		/** Último dia em que a região {@code rx, rz} andou. */
		DIA,
		/** {@code a} e {@code b}. */
		NAMORO, CASAMENTO,
		/** {@code a}: um dos pais; {@code b}: a criança. */
		BEBE,
		/** {@code a} foi morar em outra cidade (com a casa toda). */
		MUDANCA,
		/** {@code a} partiu para a pátria espiritual, com idade e em casa. */
		DESPEDIDA, PAZES, DESAVENCA,
		/** {@code a} casou com um jogador; {@code b}: parte do UUID dele. */
		COM_JOGADOR
	}

	public record Fato(Tipo tipo, long a, long b, int dia, int rx, int rz) {
		static final Codec<Fato> CODEC = Codec.LONG.listOf().xmap(l -> new Fato(Tipo.values()[Mth.clamp(l.get(0).intValue(), 0, Tipo.values().length - 1)], l.get(1), l.get(2), l.get(3).intValue(), l.get(4).intValue(),
				l.get(5).intValue()), f -> List.of((long) f.tipo.ordinal(), f.a, f.b, (long) f.dia, (long) f.rx, (long) f.rz));
	}

	private static final int TETO = 400;
	/** Muda quando algum fato muda: quem guarda famílias prontas confere aqui. */
	static int versao;

	private Vida() {
	}

	static List<Fato> fatos(ServerLevel l) {
		return l.getData(RegistroConvivio.VIDA);
	}

	public static void registrar(ServerLevel l, Fato f) {
		List<Fato> v = new ArrayList<>(fatos(l));
		if (f.tipo == Tipo.PAZES || f.tipo == Tipo.DESAVENCA)
			v.removeIf(x -> (x.tipo == Tipo.PAZES || x.tipo == Tipo.DESAVENCA) && par(x, f.a, f.b));
		v.add(f);
		for (int i = 0; v.size() > TETO && i < v.size();) // o que menos faz falta sai primeiro
			if (v.get(i).tipo == Tipo.PAZES || v.get(i).tipo == Tipo.DESAVENCA)
				v.remove(i);
			else
				i++;
		while (v.size() > TETO)
			v.removeFirst();
		l.setData(RegistroConvivio.VIDA, List.copyOf(v));
		versao++;
	}

	static void retirar(ServerLevel l, java.util.function.Predicate<Fato> quais) {
		List<Fato> v = new ArrayList<>(fatos(l));
		if (v.removeIf(quais)) {
			l.setData(RegistroConvivio.VIDA, List.copyOf(v));
			versao++;
		}
	}

	private static boolean par(Fato f, long a, long b) {
		return f.a == a && f.b == b || f.a == b && f.b == a;
	}

	static int rx(Vec3 p) {
		return Mth.floor(p.x / Cidades.REGIAO);
	}

	static int rz(Vec3 p) {
		return Mth.floor(p.z / Cidades.REGIAO);
	}

	/** Mudou de cidade ou partiu: não anda mais por estas ruas. */
	public static boolean fora(ServerLevel l, long id) {
		for (Fato f : fatos(l))
			if ((f.tipo == Tipo.MUDANCA || f.tipo == Tipo.DESPEDIDA) && f.a == id)
				return true;
		return false;
	}

	/** O fato mais recente deste tipo com a pessoa, ou null. */
	@Nullable
	public static Fato ultimo(ServerLevel l, Tipo t, long id) {
		Fato r = null;
		for (Fato f : fatos(l))
			if (f.tipo == t && (f.a == id || f.b == id))
				r = f;
		return r;
	}

	/** Quem namora esta pessoa, ou null. */
	@Nullable
	public static Pessoa namora(ServerLevel l, long id) {
		Fato f = ultimo(l, Tipo.NAMORO, id);
		return f == null || ultimo(l, Tipo.CASAMENTO, id) != null ? null : Pessoa.de(f.a == id ? f.b : f.a);
	}

	/** O laço entre duas pessoas hoje: família, o que aconteceu entre elas ou o que as fichas dizem. */
	public static Pessoa.Laco laco(ServerLevel l, Vec3 onde, Pessoa a, Pessoa b) {
		Familia f = Familias.de(l, onde, a);
		if (f.membro(b.id()) != null)
			return Pessoa.Laco.PARENTE;
		Pessoa.Laco r = a.laco(b);
		for (Fato x : fatos(l))
			if (par(x, a.id(), b.id()))
				r = switch (x.tipo) {
					case PAZES -> Pessoa.Laco.AMIGO;
					case DESAVENCA -> Pessoa.Laco.ESTREMECIDO;
					case NAMORO, CASAMENTO -> Pessoa.Laco.PARENTE;
					default -> r;
				};
		return r;
	}

	static void entender(ServerLevel l, Vec3 onde, Pessoa a, Pessoa b, boolean paz) {
		registrar(l, new Fato(paz ? Tipo.PAZES : Tipo.DESAVENCA, a.id(), b.id(), Cidades.dia(l), rx(onde), rz(onde)));
	}

	// ================================================================ O dia vira

	/** Faz andar a região em que o jogador está, no máximo três dias de cada vez. Devolve o que aconteceu. */
	static List<String> virar(ServerLevel l, Vec3 onde, RandomSource r) {
		int rx = rx(onde), rz = rz(onde), hoje = Cidades.dia(l), ultimo = Integer.MIN_VALUE;
		for (Fato f : fatos(l))
			if (f.tipo == Tipo.DIA && f.rx == rx && f.rz == rz)
				ultimo = f.dia;
		if (ultimo == hoje)
			return List.of();
		retirar(l, f -> f.tipo == Tipo.DIA && f.rx == rx && f.rz == rz);
		registrar(l, new Fato(Tipo.DIA, 0, 0, hoje, rx, rz));
		List<String> v = new ArrayList<>();
		if (ultimo != Integer.MIN_VALUE && ultimo < hoje)
			for (int k = 0; k < Math.min(3, hoje - ultimo); k++)
				if (r.nextInt(100) < 55) {
					String s = acontecer(l, onde, r, null);
					if (s != null)
						v.add(s);
				}
		return v;
	}

	/** Um acontecimento na vida de alguém da região ({@code forcado}: a ferramenta de testes escolhe). Null se não coube. */
	@Nullable
	public static String acontecer(ServerLevel l, Vec3 onde, RandomSource r, @Nullable Tipo forcado) {
		int hoje = Cidades.dia(l), rx = rx(onde), rz = rz(onde);
		// O que já começou segue o seu curso.
		if (forcado == null || forcado == Tipo.CASAMENTO)
			for (Fato f : fatos(l))
				if (f.tipo == Tipo.NAMORO && f.rx == rx && f.rz == rz && (hoje - f.dia >= 4 || forcado != null) && ultimo(l, Tipo.CASAMENTO, f.a) == null && !fora(l, f.a) && !fora(l, f.b)) {
					Pessoa a = Pessoa.de(f.a), b = Pessoa.de(f.b);
					registrar(l, new Fato(Tipo.CASAMENTO, f.a, f.b, hoje, rx, rz));
					return contar(l, onde, a.nomeCompleto() + " e " + b.nomeCompleto() + " se casaram! A festa foi simples e todo mundo chorou.");
				}
		List<Familia> fs = Familias.da(l, rx, rz);
		Tipo t = forcado != null ? forcado : new Tipo[]{Tipo.NAMORO, Tipo.NAMORO, Tipo.NAMORO, Tipo.BEBE, Tipo.BEBE, Tipo.MUDANCA, Tipo.DESPEDIDA}[r.nextInt(7)];
		if (t == Tipo.CASAMENTO && acontecer(l, onde, r, Tipo.NAMORO) != null)
			return acontecer(l, onde, r, Tipo.CASAMENTO);
		if (t == Tipo.NAMORO) {
			List<Pessoa> livres = new ArrayList<>();
			for (Familia f : fs)
				for (Pessoa p : f.b() == null ? List.of(f.a()) : List.of(f.a(), f.b()))
					if (!f.casal() && livre(l, p))
						livres.add(p);
			for (int i = 0; i < 24 && livres.size() > 1; i++) {
				Pessoa a = livres.get(r.nextInt(livres.size())), b = livres.get(r.nextInt(livres.size()));
				if (a.id() == b.id() || Math.abs(a.idade() - b.idade()) > 14 || laco(l, onde, a, b) == Pessoa.Laco.ESTREMECIDO || a.laco(b) == Pessoa.Laco.PARENTE)
					continue;
				registrar(l, new Fato(Tipo.NAMORO, a.id(), b.id(), hoje, rx, rz));
				return contar(l, onde, a.nomeCompleto() + " e " + b.nomeCompleto() + " estão namorando. Foram vistos dividindo um sorvete.");
			}
			return null;
		}
		for (int i = 0; i < 40; i++) {
			Familia f = fs.get(r.nextInt(fs.size()));
			switch (t) {
				case BEBE -> {
					if (!f.casal() || f.filhos().size() > 2 || f.a().idoso() || f.b().idoso() || recente(l, f, 5))
						continue;
					Pessoa n = Pessoa.de(Pessoa.parente(f.id() ^ hoje, 40 + f.filhos().size(), Pessoa.CRIANCA, r.nextBoolean(), f.b().sobrenome()));
					registrar(l, new Fato(Tipo.BEBE, f.a().id(), n.id(), hoje, rx, rz));
					return contar(l, onde, "Chegou " + n.nome() + ", " + (n.mulher() ? "filha" : "filho") + " de " + f.a().nomeCompleto() + " e " + f.b().nomeCompleto() + "! Saúde e festa na casa.");
				}
				case MUDANCA -> {
					if (f.todos().size() > 3 || recente(l, f, 8) || f.todos().stream().anyMatch(p -> !livreDeCompromisso(l, p)))
						continue;
					for (Pessoa p : f.todos())
						registrar(l, new Fato(Tipo.MUDANCA, p.id(), 0, hoje, rx, rz));
					return contar(l, onde, f.a().nomeCompleto() + (f.b() == null ? "" : " e " + f.b().nome()) + " foi morar em outra cidade".replace("foi", f.b() == null ? "foi" : "foram") + ". A rua inteira ajudou com as caixas.");
				}
				case DESPEDIDA -> {
					if (f.avos().isEmpty())
						continue;
					Pessoa p = f.avos().getFirst();
					registrar(l, new Fato(Tipo.DESPEDIDA, p.id(), f.a().id(), hoje, rx, rz));
					return contar(l, onde, p.nomeCompleto() + " partiu em paz, em casa, com a família por perto. " + f.a().nome() + " agradece cada abraço.");
				}
				default -> {
					return null;
				}
			}
		}
		return null;
	}

	private static String contar(ServerLevel l, Vec3 onde, String s) {
		Cidades.noticiar(l, onde, s);
		return s;
	}

	private static boolean livreDeCompromisso(ServerLevel l, Pessoa p) {
		return ultimo(l, Tipo.NAMORO, p.id()) == null && ultimo(l, Tipo.COM_JOGADOR, p.id()) == null;
	}

	/** Adulto sem par: nem casado, nem namorando, nem com um jogador. */
	static boolean livre(ServerLevel l, Pessoa p) {
		return !p.crianca() && livreDeCompromisso(l, p) && ultimo(l, Tipo.CASAMENTO, p.id()) == null && !fora(l, p.id());
	}

	private static boolean recente(ServerLevel l, Familia f, int dias) {
		for (Fato x : fatos(l))
			if (x.tipo != Tipo.DIA && Cidades.dia(l) - x.dia < dias && (f.membro(x.a) != null || f.membro(x.b) != null))
				return true;
		return false;
	}

	/** Conta, para testes, quantos fatos há de cada tipo. */
	static Map<Tipo, Integer> contagem(ServerLevel l) {
		Map<Tipo, Integer> m = new HashMap<>();
		fatos(l).forEach(f -> m.merge(f.tipo, 1, Integer::sum));
		return m;
	}
}
