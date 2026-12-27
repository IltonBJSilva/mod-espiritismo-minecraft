package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.AcoesGente;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;

import java.util.List;

/** Ações da Ferramenta do Desenvolvedor para as vidas passadas. */
public final class AcoesVidas {
	private static final String[] COMO = {"Vocês tiveram uma grande amizade.", "Vocês se casaram e dividiram a mesma casa.", "Você cuidou dessa pessoa desde pequena.", "Vocês brigaram, e a mágoa ficou.", "Você ficou devendo 12 vinténs por um conserto.",
			"Você prometeu voltar e não voltou."};

	private AcoesVidas() {
	}

	private static void aviso(ServerPlayer p, String s) {
		p.sendOverlayMessage(Component.literal(s));
	}

	/** Como se o jogador tivesse vivido outra vida e renascido hoje, com um laço só. */
	static Alma simular(ServerPlayer p, Laco laco) {
		Vidas v = Vidas.de(p);
		int hoje = Cidades.dia(p.level());
		v.almas.forEach(a -> a.id = 0); // só esta pessoa volta, para o teste ser direto
		v.passadas.add(new Vidas.Passada(v.atual, 20, List.of("Vida simulada pela Ferramenta do Desenvolvedor.")));
		while (v.passadas.size() > Vidas.TETO_VIDAS)
			v.passadas.removeFirst();
		Alma a = new Alma(laco, COMO[laco.ordinal()], 90);
		Pessoa q = Pessoa.de(p.getRandom().nextLong() >>> 8, p.getRandom().nextBoolean() ? "morador_f_2" : "morador_m_2");
		a.rostos.add(new Alma.Rosto(v.atual, q.nomeCompleto(), q.trabalho(), q.visual()));
		v.almas.add(a);
		while (v.almas.size() > Vidas.TETO_ALMAS)
			v.almas.removeFirst();
		v.atual++;
		v.inicio = hoje;
		Renascimento.encarnar(v, a, p.getRandom());
		a.etapa = Alma.PRESSENTIR;
		a.quando = hoje;
		Vidas.guardar(p);
		return a;
	}

	public static void todas(AcoesGente.Registro r) {
		for (Laco l : Laco.values())
			r.a("vidas:" + l.name().toLowerCase(java.util.Locale.ROOT), Acoes.EVENTOS, "Vida passada com " + l.nome.toLowerCase(java.util.Locale.ROOT), "Simula uma vida anterior com esse laço e o renascimento. Depois use “Reencontro: próximo passo”.", p -> {
				Alma a = simular(p, l);
				aviso(p, a.pessoa().nomeCompleto() + " voltou nesta vida. Use “Reencontro: próximo passo”.");
			});
		r.a("vidas:reencontro", Acoes.EVENTOS, "Reencontro: próximo passo", "A pessoa que voltou aparece agora, sem esperar os dias. Repita para seguir a história.", p -> {
			List<Alma> v = Vidas.de(p).presentes();
			if (v.isEmpty()) {
				aviso(p, "Ninguém voltou ainda. Use antes um dos botões de vida passada.");
				return;
			}
			Alma a = v.stream().filter(x -> !x.paz).findFirst().orElse(v.getFirst());
			if (a.etapa == Alma.PRESSENTIR)
				a.etapa = Alma.CONHECER;
			if (!Reencontros.encontrar(p, a, true))
				aviso(p, "Falta espaço plano e livre por perto. Vá para um lugar mais aberto.");
		});
		r.a("vidas:faltar", Acoes.EVENTOS, "Reencontro: faltar ao combinado", "Depois de combinar com quem toca violão: o dia passa sem você ir.", p -> {
			for (Alma a : Vidas.de(p).presentes())
				if (a.etapa == Alma.COMBINADO) {
					Reencontros.faltou(p, a, Cidades.dia(p.level()));
					return;
				}
			aviso(p, "Não há nada combinado.");
		});
		r.a("vidas:sonho", Acoes.EVENTOS, "Sonho com alguém que vai chegar", "O sonho vago que vem antes do primeiro encontro.", p -> {
			if (!Reencontros.sonhar(p)) {
				List<Alma> v = Vidas.de(p).presentes();
				PacotesVidas.enviar(p, new PacotesVidas.Sonho(v.isEmpty() ? 0 : v.getFirst().laco().ordinal()));
			}
		});
		r.a("vidas:tela", Acoes.TELAS, "Vidas (como se vê agora)", "Na Terra: só sensações. No plano espiritual: as vidas e os laços. O mesmo de /vidas.",
				p -> net.mcreator.modespiritismominecraft.espiritismo.leis.Leis.abrir(p, 1));
		r.a("vidas:lembrar", Acoes.TELAS, "Vidas (como se vê em Nosso Lar)", "Mostra na Terra o que só se vê no plano espiritual. Só para testes.", p -> {
			net.mcreator.modespiritismominecraft.espiritismo.leis.Leis.abrir(p, 1);
			PacotesVidas.enviar(p, Reencontros.montar(p, true));
		});
	}
}
