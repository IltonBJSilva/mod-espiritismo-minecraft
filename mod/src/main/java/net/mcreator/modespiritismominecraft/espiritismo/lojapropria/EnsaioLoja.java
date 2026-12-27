package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Moradia;

import java.util.List;

/** Atalhos da Ferramenta do Desenvolvedor para a loja própria. Cada um devolve o que aconteceu. */
public final class EnsaioLoja {
	private EnsaioLoja() {
	}

	/** Compra o ponto livre mais próximo, monta, abastece e abre. */
	public static String pronta(ServerPlayer p, Imovel.Tipo tipo, Ramo ramo) {
		ServerLevel l = Moradia.terra(p);
		List<Long> antes = List.copyOf(Cartorio.de(l.getServer()).posses.keySet());
		String r = Ensaio.morar(p, false, tipo);
		long chave = Cartorio.de(l.getServer()).posses.keySet().stream().filter(k -> !antes.contains(k)).findFirst().orElse(0L);
		if (chave == 0)
			return r;
		String erro = LojaPropria.criar(p, chave, switch (ramo) {
			case PADARIA -> "Pão de Cada Manhã";
			case FLORICULTURA -> "Jardim da Esquina";
			case PAPELARIA -> "Caderno Novo do Bairro";
			case ROUPAS -> "Linha e Carinho";
			default -> "Cantinho do Bairro";
		}, ramo, true);
		if (erro != null)
			return erro;
		encher(p);
		LojaDona o = LojaPropria.minha(p, chave);
		o.entra(100);
		return LojaPropria.abrirFechar(p, o);
	}

	/** A loja em que se está ou a primeira que a pessoa tem. */
	static LojaDona daqui(ServerPlayer p) {
		var x = Moradia.posseEm(p.level(), p.blockPosition());
		LojaDona o = x == null ? null : LojaPropria.minha(p, x.chave);
		List<LojaDona> l = Livro.de(p.level().getServer()).de(p.getUUID());
		return o != null ? o : l.isEmpty() ? null : l.get(0);
	}

	private static final String SEM = "Primeiro, ganhe uma loja (negocio:pronta).";

	public static String encher(ServerPlayer p) {
		LojaDona o = daqui(p);
		if (o == null)
			return SEM;
		for (Ramo.Artigo a : o.ramo.artigos)
			o.guardar(a.id(), Math.min(12 * a.porcao(), o.cabe(a.id())));
		return o.unidades() + " peças no estoque.";
	}

	static Fregueses.Freguesa chamar(ServerPlayer p, Fregueses.Quer quer) {
		LojaDona o = daqui(p);
		var c = o == null ? null : Fregueses.cena(p.level(), o.chave);
		return c == null || !o.aberta ? null : Fregueses.chamar(c, quer);
	}

	public static String fregueses(ServerPlayer p) {
		int n = 0;
		for (int k = 0; k < 6 && n < 3; k++)
			n += chamar(p, Fregueses.Quer.COMPRAR) == null ? 0 : 1;
		return n == 0 ? "Fique dentro da sua loja aberta, de dia, e tente de novo." : n + " pessoas chegando.";
	}

	/** Uma situação do balcão, pelo nome: PECHINCHA, FIADO, ESPECIAL ou um dos dilemas. */
	public static String situacao(ServerPlayer p, String qual) {
		LojaDona o = daqui(p);
		var c = o == null ? null : Fregueses.cena(p.level(), o.chave);
		if (c != null) { // o balcão fica livre para esta pessoa
			c.espera = 1600;
			c.gente.forEach(g -> Fregueses.sair(g, ""));
		}
		for (int k = 0; k < 6; k++) {
			Fregueses.Freguesa g = chamar(p, Fregueses.Quer.valueOf(qual));
			if (g != null)
				return g.quem.nomeCompleto() + " está chegando. Atenda no balcão.";
		}
		return "Fique dentro da sua loja aberta, de dia, e tente de novo.";
	}

	/** Fecha o dia do livro e começa outro, sem mexer no relógio do mundo. */
	public static String passarDia(ServerPlayer p) {
		LojaDona o = daqui(p);
		if (o == null)
			return SEM;
		int v = Conta.noite(o);
		Conta.manha(o);
		o.versao++;
		return "Um dia de movimento: +" + v + " vinténs.";
	}

	public static String equipe(ServerPlayer p) {
		LojaDona o = daqui(p);
		if (o == null)
			return SEM;
		var c = LojaPropria.candidatos(p, o);
		return c.isEmpty() ? "Ninguém procurando trabalho hoje." : LojaPropria.contratar(p, o, c.get(0).id());
	}

	/** Prateleira, vitrine, balcão e banca na mochila. */
	public static void moveis(ServerPlayer p) {
		for (var b : List.of(RegistroLoja.PRATELEIRA, RegistroLoja.VITRINE, RegistroLoja.BANCA, RegistroLoja.BALCAO))
			p.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(b.get(), 4));
	}
}
