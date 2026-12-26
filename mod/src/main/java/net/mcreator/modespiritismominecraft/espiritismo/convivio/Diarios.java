package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Caderno.Pendencia;

import java.util.ArrayList;
import java.util.List;

/** Monta o diário de pessoas a partir do {@link Caderno}. */
public final class Diarios {
	private Diarios() {
	}

	public static void abrir(ServerPlayer sp) {
		PacotesGente.enviar(sp, montar(sp));
	}

	static PacotesGente.Diario montar(ServerPlayer sp) {
		ServerLevel l = sp.level();
		Caderno c = Caderno.de(sp);
		Vinculo.Todos v = sp.getData(RegistroConvivio.VINCULOS);
		int hoje = Cidades.dia(l);
		List<PacotesGente.Linha> r = new ArrayList<>();
		for (Caderno.Filho f : c.filhos) {
			Pessoa p = f.pessoa(hoje);
			r.add(new PacotesGente.Linha(p.visual(), p.nomeCompleto(), f.anos(hoje) + " anos", f.carinho(), f.cuidado() == hoje ? "feliz" : "com saudade", f.cuidado() == hoje ? 0xF6D878 : 0xC9B2E6, "Em casa, com você",
					0, 0, 1, List.of("Chegou por adoção"), List.of(), f.cuidado() == hoje ? List.of() : List.of("Hoje ainda não recebeu a sua atenção")));
		}
		List<Caderno.Ficha> todas = new ArrayList<>(c.fichas.values());
		java.util.Collections.reverse(todas); // quem conversou por último vem primeiro
		for (Caderno.Ficha f : todas) {
			Pessoa p = f.pessoa();
			Vec3 onde = new Vec3(f.x, sp.getY(), f.z);
			boolean par = c.etapa != Caderno.NADA && c.par == f.id, partiu = Vida.fora(l, f.id);
			Familia fam = Familias.de(l, onde, p);
			Humor.Estado h = Humor.de(l, onde, p);
			List<String> familia = new ArrayList<>(), sabe = new ArrayList<>(), pende = new ArrayList<>();
			if ((f.sabe & Caderno.FAMILIA) != 0) {
				for (Pessoa x : fam.todos())
					if (x.id() != p.id())
						familia.add(x.nome() + " (" + Familia.curto(fam.parentesco(p, x)) + ")");
				if (familia.isEmpty())
					familia.add(p.mulher() ? "Mora sozinha" : "Mora sozinho");
			}
			if ((f.sabe & Caderno.SOBRE) != 0)
				sabe.add("Gosta de " + p.gosto() + " e sonha em " + p.sonho() + ".");
			if ((f.sabe & Caderno.META) != 0 && !p.crianca())
				sabe.add("Esta semana quer " + p.falar(Meta.de(p, hoje).quer, Cidades.conhecido(l, onde, p)) + ".");
			if ((f.sabe & Caderno.PROBLEMA) != 0)
				sabe.add("Contou a você sobre " + p.tema(v.cicloCom(f.id)).assunto + ".");
			Vida.Fato m = Vida.ultimo(l, Vida.Tipo.DESPEDIDA, f.id);
			if (m != null && m.a() == f.id)
				sabe.add("Partiu para a pátria espiritual, em paz.");
			else if (partiu)
				sabe.add("Foi morar em outra cidade.");
			Pessoa n = Vida.namora(l, f.id);
			if (n != null)
				sabe.add("Namora " + n.nomeCompleto() + ".");
			for (Pendencia x : c.pendencias)
				if (x.quem() == f.id)
					pende.add(texto(x, p, hoje));
			if (par && c.etapa == Caderno.NOIVADO)
				pende.add("O casamento espera por vocês");
			if (par && c.chega > 0)
				pende.add("Chega um filho em " + Math.max(0, c.chega - hoje) + " dia(s)");
			Familia.Lar casa = fam.lar();
			boolean conhece = casa != null && !familia.isEmpty() && !partiu;
			r.add(new PacotesGente.Linha(p.visual(), f.comoSeChama(), par ? c.etapa == Caderno.CASADO ? "seu amor, na vida a dois" : c.etapa == Caderno.NOIVADO ? "noivado com você" : "namoro com você" : p.crianca() ? p.idade() + " anos" : p.trabalho(),
					v.confiancaCom(f.id), partiu ? "" : h.humor().rotulo, h.humor().cor, conhece ? casa.endereco() : partiu ? "" : "Último encontro: " + f.x + ", " + f.z, conhece ? (int) casa.porta().x : f.x, conhece ? (int) casa.porta().z : f.z, par ? 1 : 0, familia,
					sabe, pende));
		}
		int sem = 0;
		for (long id : v.amigos(1))
			if (!c.fichas.containsKey(id))
				sem++;
		return new PacotesGente.Diario(r, sem);
	}

	private static String texto(Pendencia x, Pessoa p, int hoje) {
		return switch (x.tipo()) {
			case PROMESSA -> x.dia() > hoje ? "Você prometeu voltar amanhã" : x.dia() == hoje ? "Você prometeu voltar hoje" : "Você prometeu voltar, e o dia passou";
			case SEGREDO -> x.extra() >= 100 ? "Você contou o segredo de " + p.nome() : "Guarda um segredo: " + Segredo.porIndice(x.extra()).nome;
			case AJUDA -> "Você ajudou no plano da semana";
		};
	}
}
