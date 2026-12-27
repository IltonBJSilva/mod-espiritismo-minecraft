package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.vidas.Laco;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** O que uma vida deixa entre as pessoas: os laços fortes que o Espírito leva consigo, e o recomeço na vida seguinte. */
public final class Recordacao {
	/** Confiança a partir da qual uma amizade (ou uma mágoa) é forte o bastante para continuar. */
	private static final int AMIGO = 45, MAGOA = -30, AMIZADES = 4;

	/** Um laço com alguém desta vida. {@code cidade}: mora por aqui (e não só na casa do jogador). */
	public record Elo(long id, Pessoa pessoa, String nome, Laco laco, String como, int forca, boolean cidade) {
	}

	private Recordacao() {
	}

	/** Os laços fortes da vida atual, um por pessoa, do mais marcante ao menos. */
	public static List<Elo> colher(ServerPlayer p) {
		Caderno c = Caderno.de(p);
		int hoje = Cidades.dia(p.level());
		Map<Long, Elo> v = new LinkedHashMap<>();
		if (c.etapa != Caderno.NADA)
			por(v, c, c.par, Laco.NAMORO, c.etapa == Caderno.CASADO ? "Vocês se casaram e dividiram a mesma casa." : "Vocês namoraram.", 90);
		for (Caderno.Filho f : c.filhos)
			v.putIfAbsent(f.id(), new Elo(f.id(), f.pessoa(hoje), f.nome() + " " + f.sobrenome(), Laco.FAMILIA, "Você cuidou de " + f.nome() + " desde pequen" + (f.pessoa(hoje).mulher() ? "a" : "o") + ".", 80 + f.carinho() / 10, false));
		for (Caderno.Pendencia x : c.pendencias)
			if (x.tipo() == Caderno.Tipo.PROMESSA && x.dia() < hoje)
				por(v, c, x.quem(), Laco.PROMESSA, "Você prometeu voltar e não voltou.", 60);
			else if (x.tipo() == Caderno.Tipo.SEGREDO && x.extra() >= 100)
				por(v, c, x.quem(), Laco.CONFLITO, "Você contou um segredo que tinha prometido guardar.", 70);
		Vinculo.Todos todos = p.getData(RegistroConvivio.VINCULOS);
		for (Caderno.Ficha f : c.fichas.values()) {
			int k = todos.confiancaCom(f.id);
			if (k <= MAGOA)
				por(v, c, f.id, Laco.CONFLITO, "Vocês brigaram, e a mágoa ficou.", -k);
		}
		c.fichas.values().stream().filter(f -> todos.confiancaCom(f.id) >= AMIGO).sorted((a, b) -> todos.confiancaCom(b.id) - todos.confiancaCom(a.id)).limit(AMIZADES)
				.forEach(f -> por(v, c, f.id, Laco.AMIZADE, "Vocês tiveram uma grande amizade.", todos.confiancaCom(f.id)));
		return new ArrayList<>(v.values());
	}

	private static void por(Map<Long, Elo> v, Caderno c, long id, Laco laco, String como, int forca) {
		Caderno.Ficha f = c.fichas.get(id);
		Pessoa p = f == null ? Pessoa.de(id) : f.pessoa();
		v.putIfAbsent(id, new Elo(id, p, f == null ? p.nomeCompleto() : f.comoSeChama(), laco, como, forca, true));
	}

	/** Quantas pessoas o jogador conheceu nesta vida. */
	public static int conhecidos(ServerPlayer p) {
		return Caderno.de(p).fichas.size();
	}

	/** O jogador renasce: ninguém o reconhece, e ele começa sem conhecer ninguém. */
	public static void esquecer(ServerPlayer p) {
		p.setData(RegistroConvivio.CADERNO, new Caderno());
		p.getData(RegistroConvivio.VINCULOS).esquecer();
		p.setData(RegistroConvivio.VINCULOS, p.getData(RegistroConvivio.VINCULOS));
		long eu = p.getUUID().getLeastSignificantBits();
		Vida.retirar(p.level().getServer().overworld(), f -> f.tipo() == Vida.Tipo.COM_JOGADOR && f.b() == eu);
	}

	/** Quem vai renascer já partiu da vida antiga. Se outro jogador presente gosta da pessoa, ela fica como está. */
	public static void partiu(ServerPlayer p, Elo e) {
		ServerLevel l = p.level().getServer().overworld();
		if (!e.cidade() || Vida.fora(l, e.id()))
			return;
		for (ServerPlayer o : l.getServer().getPlayerList().getPlayers())
			if (o != p && o.getData(RegistroConvivio.VINCULOS).confiancaCom(e.id()) != 0)
				return;
		Vida.registrar(l, new Vida.Fato(Vida.Tipo.DESPEDIDA, e.id(), 0, Cidades.dia(l), Vida.rx(p.position()), Vida.rz(p.position())));
	}
}
