package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** As contas da loja, sem olhar o mundo: vontade de comprar, movimento e o fechamento de cada dia. */
public final class Conta {
	/** Dias de ausência que ainda contam movimento; o resto é recesso. */
	public static final int AUSENCIA = 7;
	/** Dias de salário que podem ficar para depois. */
	static final int ATRASO = 7;

	private Conta() {
	}

	/** Chance (0 a 0,97) de alguém comprar. {@code amizade}: confiança em quem é dono (−100 a 100); {@code humor}: −10 a 10. */
	public static double chance(int preco, int justo, int confianca, int amizade, int humor) {
		double r = preco / (double) Math.max(1, justo);
		if (r > 2.5)
			return 0;
		return Math.clamp(0.74 - 0.95 * (r - 1) + (confianca - 50) * 0.003 + amizade * 0.0015 + humor * 0.01, 0, 0.97);
	}

	/** Fregueses que entram num dia comum. */
	static int demanda(LojaDona o, int dia) {
		double sorteio = 0.85 + RandomSource.create(o.chave * 31 + dia).nextInt(31) / 100.0;
		return Math.max(1, (int) Math.round(o.ponto * (0.6 + o.confianca / 125.0) * sorteio));
	}

	/** Que parte do movimento a equipe dá conta sem ninguém por perto. Sem equipe, vale o "pegue e pague" na confiança. */
	static double equipe(LojaDona o, int dia) {
		double f = 0;
		for (LojaDona.Empregado e : o.equipe)
			if (!e.descansa(dia))
				f += (f == 0 ? 0.8 : 0.35) * (0.7 + e.animo / 250.0);
		return f == 0 ? 0.35 : f;
	}

	/** Quantas porções uma pessoa leva. */
	static int porcoes(int preco, int ha, RandomSource r) {
		int m = preco >= 25 ? 1 : preco >= 10 ? 1 + r.nextInt(2) : 1 + r.nextInt(3);
		return Math.max(1, Math.min(m, ha));
	}

	static String nome(Identifier item) {
		return BuiltInRegistries.ITEM.getValue(item).getDefaultInstance().getHoverName().getString();
	}

	/** Leva a loja do dia em que o livro parou até {@code hoje}. Devolve quanto vendeu nesse tempo. */
	static int passar(LojaDona o, int hoje) {
		int vendeu = 0;
		if (hoje < o.dia) { // o relógio voltou: segue daqui, sem repetir dias
			o.dia = hoje;
			return 0;
		}
		for (int n = 0; o.dia < hoje; n++) {
			if (n >= AUSENCIA) {
				o.dia = hoje;
				o.entraram = 0;
				o.recado("A loja ficou em recesso até a sua volta.");
				manha(o);
				break;
			}
			vendeu += noite(o);
			o.dia++;
			o.entraram = 0;
			manha(o);
		}
		return vendeu;
	}

	/** Fecha o dia aberto no livro: o resto do movimento, os salários e o ânimo da equipe. Devolve o que vendeu agora. */
	static int noite(LojaDona o) {
		int dia = o.dia, vendeu = 0;
		if (!o.aberta) {
			for (LojaDona.Empregado e : o.equipe)
				e.animo = Math.min(100, e.animo + 2);
			return 0;
		}
		RandomSource r = RandomSource.create(o.chave ^ dia * 0x9E3779B97F4A7C15L);
		int faltam = Math.max(0, (int) Math.round(demanda(o, dia) * equipe(o, dia)) - o.entraram);
		Map<Integer, Integer> levou = new HashMap<>();
		LojaDona.Pagina pagina = o.hoje();
		for (int i = 0; i < faltam; i++) {
			List<LojaDona.Produto> l = o.naPrateleira();
			pagina.fregueses++;
			if (l.isEmpty())
				continue;
			LojaDona.Produto p = l.get(r.nextInt(l.size()));
			Ramo.Artigo a = o.artigo(p);
			if (r.nextDouble() >= chance(p.preco, a.justo(), o.confianca, 0, r.nextInt(9) - 4))
				continue;
			int n = porcoes(p.preco, p.quantos / a.porcao(), r);
			if (o.vender(p.id, n, n * p.preco)) {
				vendeu += n * p.preco;
				levou.merge(p.id, n, Integer::sum);
			}
		}
		if (vendeu > 0) {
			int mais = levou.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
			o.recado("Sem você por perto: " + vendeu + " vinténs. O mais levado foi " + nome(o.produto(mais).item) + ".");
		} else if (o.naPrateleira().isEmpty())
			o.recado("As prateleiras estão vazias. Teve gente que olhou e foi embora.");
		boavontade(o);
		salarios(o);
		return vendeu;
	}

	/** Preço honesto e prateleira cheia aproximam o bairro devagar; preço muito alto afasta. */
	private static void boavontade(LojaDona o) {
		List<LojaDona.Produto> l = o.naPrateleira();
		if (l.isEmpty())
			return;
		double soma = 0;
		for (LojaDona.Produto p : l)
			soma += p.preco / (double) o.artigo(p).justo();
		double media = soma / l.size();
		o.confiar(media <= 1.1 ? 1 : media > 1.6 ? -2 : 0);
	}

	private static void salarios(LojaDona o) {
		for (LojaDona.Empregado e : o.equipe) {
			if (e.descansa(o.dia)) {
				e.animo = Math.min(100, e.animo + 14);
				continue;
			}
			e.animo += (e.salario >= e.pede ? 1 : -4) + (e.folga ? 1 : -3);
			if (o.gasta(e.salario))
				o.hoje().salarios += e.salario;
			else {
				// Falta de dinheiro não vira castigo: a loja fecha, a dívida para em uma semana e se conversa.
				e.devido = Math.min(e.devido + e.salario, e.salario * ATRASO);
				e.animo -= 6;
				o.aberta = false;
				o.versao++;
				o.recado("Faltou dinheiro para pagar " + Pessoa.de(e.id).nome() + ". A loja fechou para vocês conversarem.");
			}
			e.animo = Math.clamp(e.animo, 0, 100);
			if (e.animo < 25)
				o.recado(Pessoa.de(e.id).nome() + " anda sem ânimo. Que tal perguntar como vão as coisas?");
		}
	}

	/** Começo do dia: chegam as encomendas, voltam os fiados e os pedidos especiais. */
	static void manha(LojaDona o) {
		for (LojaDona.Encomenda e : List.copyOf(o.encomendas)) {
			if (e.chega() > o.dia && e.chega() <= o.dia + 3)
				continue;
			o.encomendas.remove(e);
			int m = o.guardar(e.item(), e.quantos());
			if (m < e.quantos()) // não coube: espera na porta até haver lugar
				o.encomendas.add(new LojaDona.Encomenda(e.item(), e.quantos() - m, o.dia + 1));
			if (m > 0)
				o.recado("Chegou do fornecedor: " + m + " × " + nome(e.item()) + ".");
		}
		for (LojaDona.Fiado f : List.copyOf(o.fiados)) {
			if (f.volta() > o.dia && f.volta() <= o.dia + 14)
				continue;
			o.fiados.remove(f);
			Pessoa p = Pessoa.de(f.quem());
			if (!f.adiou() && RandomSource.create(f.quem() ^ f.volta()).nextInt(6) == 0) {
				o.fiados.add(new LojaDona.Fiado(f.quem(), f.valor(), o.dia + 3, true));
				o.recado(p.nomeCompleto() + " passou para avisar: a conta do fiado fica para daqui a três dias.");
				continue;
			}
			o.entra(f.valor());
			o.hoje().vendas += f.valor();
			o.confiar(1);
			o.recado(p.nomeCompleto() + " pagou o fiado: " + f.valor() + " vinténs.");
		}
		for (LojaDona.Especial e : List.copyOf(o.especiais)) {
			LojaDona.Produto p = o.produto(e.item());
			Ramo.Artigo a = o.ramo.artigo(e.item());
			String quem = Pessoa.de(e.quem()).nomeCompleto();
			if (p != null && a != null && o.vender(p.id, e.quantos() / a.porcao(), e.paga())) {
				o.especiais.remove(e);
				o.confiar(3);
				o.recado(quem + " veio buscar a encomenda e pagou " + e.paga() + " vinténs.");
			} else if (o.dia > e.ate()) {
				o.especiais.remove(e);
				o.confiar(-1);
				o.recado(quem + " precisou resolver em outro lugar, mas agradeceu a atenção.");
			}
		}
	}
}
