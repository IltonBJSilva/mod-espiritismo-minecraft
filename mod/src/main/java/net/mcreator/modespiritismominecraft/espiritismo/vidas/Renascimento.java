package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Recordacao;
import net.mcreator.modespiritismominecraft.espiritismo.leis.CadernoLeis;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Leis;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** O que se guarda quando uma vida termina e quem volta na seguinte. */
public final class Renascimento {
	/** Laços novos guardados por vida; quantos voltam de cada vez; e quantos desses com algo por acertar. */
	private static final int POR_VIDA = 8, VOLTAM = 3, ERROS = 2;

	private Renascimento() {
	}

	/** Os laços da vida que está terminando, já somados os das situações das leis e as contas em aberto. */
	static List<Recordacao.Elo> colher(ServerPlayer p) {
		List<Recordacao.Elo> v = new ArrayList<>(Recordacao.colher(p));
		int d = Carteira.divida(p);
		if (d > 0) {
			Pessoa m = Pessoa.de(p.getUUID().getMostSignificantBits() >>> 9 ^ Vidas.de(p).atual, "artesao_m_1");
			v.add(new Recordacao.Elo(m.id(), m, m.nomeCompleto(), Laco.DIVIDA, "Você ficou devendo " + Carteira.nome(d) + " por um conserto.", 65, false));
		}
		v.addAll(Leis.marcas(p));
		Set<Long> ja = new HashSet<>();
		v.removeIf(e -> !ja.add(e.id()));
		v.sort(Comparator.comparingInt((Recordacao.Elo e) -> e.laco().erro() ? 0 : 1).thenComparingInt(e -> -e.forca()));
		return v.size() > POR_VIDA ? new ArrayList<>(v.subList(0, POR_VIDA)) : v;
	}

	/** Resumo da vida que está terminando. */
	static Vidas.Passada resumir(ServerPlayer p) {
		Vidas v = Vidas.de(p);
		int hoje = Cidades.dia(p.level().getServer().overworld());
		List<String> l = new ArrayList<>();
		int n = Recordacao.conhecidos(p);
		if (n > 0)
			l.add(n == 1 ? "Você conheceu uma pessoa." : "Você conheceu " + n + " pessoas.");
		l.addAll(Leis.lembrancas(p, 4));
		for (Alma a : v.almas)
			if (a.presente() && a.etapa >= Alma.PAZ && a.etapa != Alma.COMBINADO)
				l.add("Você reencontrou " + a.pessoa().nomeCompleto() + ", e os dois ficaram em paz.");
		if (l.isEmpty())
			l.add("Uma vida discreta, de poucos encontros.");
		return new Vidas.Passada(v.atual, v.inicio < 0 ? -1 : Math.max(0, hoje - v.inicio), l);
	}

	/** Chamado uma vez, quando o jogador nasce de novo na Terra. */
	public static void renascer(ServerPlayer p) {
		Vidas v = Vidas.de(p);
		var terra = p.level().getServer().overworld();
		int hoje = Cidades.dia(terra);
		List<Recordacao.Elo> elos = colher(p);
		v.passadas.add(resumir(p));
		while (v.passadas.size() > Vidas.TETO_VIDAS)
			v.passadas.removeFirst();
		// Quem já tinha voltado guarda o rosto desta vida e segue para a próxima.
		for (Alma a : v.almas)
			a.id = 0;
		for (Recordacao.Elo e : elos) {
			Alma a = new Alma(e.laco(), e.como(), e.forca());
			a.rostos.add(new Alma.Rosto(v.atual, e.nome(), e.pessoa().crianca() ? "criança" : e.pessoa().trabalho(), e.pessoa().visual()));
			v.almas.add(a);
			Recordacao.partiu(p, e);
		}
		while (v.almas.size() > Vidas.TETO_ALMAS) // sai primeiro quem já está em paz há mais tempo
			v.almas.remove(v.almas.stream().filter(a -> a.paz).findFirst().orElse(v.almas.getFirst()));
		Recordacao.esquecer(p);
		CadernoLeis.recomecar(p);
		Carteira.recomecar(p);
		v.atual++;
		v.inicio = hoje;
		escolher(v, hoje, p.getRandom());
		Vidas.guardar(p);
	}

	/** Quem volta desta vez: primeiro o que ficou por acertar, depois os afetos mais fortes. */
	static void escolher(Vidas v, int hoje, RandomSource r) {
		List<Alma> l = new ArrayList<>(v.almas);
		l.sort(Comparator.comparingInt((Alma a) -> a.laco.erro() && !a.paz ? 0 : a.paz ? 2 : 1).thenComparingInt(a -> -a.forca));
		int n = 0, erros = 0;
		for (Alma a : l) {
			boolean erro = a.laco.erro() && !a.paz;
			if (n >= VOLTAM || erro && erros >= ERROS)
				continue;
			encarnar(v, a, r);
			a.etapa = Alma.PRESSENTIR;
			a.quando = hoje + 1 + n * 2;
			a.recusas = 0;
			n++;
			erros += erro ? 1 : 0;
		}
	}

	/** Dá a este Espírito um corpo novo: outro nome, outra idade, outro papel. */
	static void encarnar(Vidas v, Alma a, RandomSource r) {
		Set<String> nomes = new HashSet<>();
		for (Alma o : v.almas) {
			o.rostos.forEach(k -> nomes.add(k.nome().split(" ")[0]));
			if (o.presente())
				nomes.add(o.pessoa().nome());
		}
		String antes = a.rostos.isEmpty() ? "" : a.rostos.getLast().visual();
		for (int i = 0; i < 60; i++) {
			long id = r.nextLong() >>> 8 | 1;
			String s = r.nextBoolean() ? "_f_" : "_m_";
			String visual = switch (a.laco) {
				case NAMORO -> r.nextInt(3) > 0 ? "crianca" + s + r.nextInt(5) + ":" + (44 + 3 * (6 + r.nextInt(5))) : "morador" + s + (r.nextBoolean() ? 3 : 7);
				case FAMILIA -> "morador" + s + (r.nextBoolean() ? 3 : 7);
				case DIVIDA -> "artesao" + s + r.nextInt(3);
				case CONFLITO -> (r.nextBoolean() ? "professor" : "agricultor") + s + r.nextInt(3);
				case PROMESSA, AMIZADE -> "morador" + s + new int[]{0, 1, 2, 4, 5, 6, 8, 9}[r.nextInt(8)];
			};
			a.id = id;
			a.visual = visual;
			if (!nomes.contains(a.pessoa().nome()) && !visual.equals(antes))
				break;
		}
		a.rostos.add(new Alma.Rosto(v.atual, a.pessoa().nomeCompleto(), a.papel(), a.visual));
	}
}
