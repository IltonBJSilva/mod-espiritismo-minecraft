package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.AcoesGente;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;

import org.jspecify.annotations.Nullable;

/** Ações da Ferramenta do Desenvolvedor para as obras da rua e a falta de luz. */
public final class AcoesImprevistos {
	private AcoesImprevistos() {
	}

	private static void aviso(ServerPlayer p, String s) {
		p.sendOverlayMessage(Component.literal(s));
	}

	private static @Nullable Obra obra(ServerPlayer p) {
		if (Obras.ativas().isEmpty()) {
			aviso(p, "Não há obra agora. Use “Começar obra aqui perto”.");
			return null;
		}
		return Obras.ativas().getFirst();
	}

	/** O canteiro só existe perto de alguém e depois que os carros saem. */
	private static @Nullable Canteiro canteiro(ServerPlayer p) {
		Obra o = obra(p);
		if (o != null && o.canteiro == null)
			aviso(p, "O canteiro ainda não está montado: chegue perto e espere os carros saírem do trecho.");
		return o == null ? null : o.canteiro;
	}

	private static void ver(ServerPlayer p, Obra o) {
		Acoes.verDePerto(p, o.ponto(22, 6.8), 3);
		p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, o.ponto(32, 2).add(0, 1, 0));
	}

	private static @Nullable Apagao luz(ServerPlayer p) {
		if (Apagoes.ativos().isEmpty()) {
			aviso(p, "A luz está normal. Use “Apagar a luz do quarteirão”.");
			return null;
		}
		return Apagoes.ativos().getFirst();
	}

	private static void apagar(ServerPlayer p, boolean bairro) {
		if (!Apagoes.ativos().isEmpty())
			Apagoes.terminar(p.level(), Apagoes.ativos().getFirst());
		Apagao a = Apagoes.comecar(p, bairro);
		if (a == null) {
			aviso(p, "Não há quarteirão que sirva por perto. Vá a uma cidade grande.");
			return;
		}
		if (!p.level().isDarkOutside())
			aviso(p, "Está de dia: à noite se vê melhor.");
		olhar(p, a.rua.ponto(17, 4.4), a.rua.ponto(26, 6).add(0, 2, 0));
	}

	/** Leva o jogador até a cena; se ela ainda não apareceu, avisa. */
	private static @Nullable Vizinhanca vizinhos(ServerPlayer p) {
		Apagao a = luz(p);
		if (a != null && a.cena == null)
			aviso(p, "Os vizinhos ainda estão saindo para a calçada: tente de novo num instante, perto do quarteirão.");
		return a == null ? null : a.cena;
	}

	private static void olhar(ServerPlayer p, net.minecraft.world.phys.Vec3 de, net.minecraft.world.phys.Vec3 para) {
		p.teleportTo(p.level(), de.x, de.y, de.z, java.util.Set.of(), 0F, 0F, true);
		p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, para);
	}

	private static void falta(AcoesGente.Registro r) {
		r.a("luz:apagar", Acoes.EVENTOS, "Apagar a luz do quarteirão", "Postes, casas, lojas e semáforos perto de você. À noite se vê melhor.", p -> apagar(p, false));
		r.a("luz:bairro", Acoes.EVENTOS, "Apagar a luz do bairro", "Quatro quarteirões de uma vez.", p -> apagar(p, true));
		r.a("luz:equipe", Acoes.EVENTOS, "Falta de luz: chamar a equipe", "O caminhão encosta no armário de energia. Converse com a eletricista para ajudar com os fios.", p -> {
			Apagao a = luz(p);
			if (a == null)
				return;
			if (a.fase == Apagao.Fase.ESCURO)
				Apagoes.avancar(p.level(), a);
			olhar(p, a.rua.ponto(22, 6.6), a.armario().add(0, 1, 0));
		});
		r.a("luz:consertar", Acoes.EVENTOS, "Falta de luz: consertar", "A luz volta em ondas a partir do armário.", p -> {
			Apagao a = luz(p);
			while (a != null && a.fase != Apagao.Fase.VOLTA)
				Apagoes.avancar(p.level(), a);
		});
		r.a("luz:velas", Acoes.EVENTOS, "Falta de luz: velas para os vizinhos", "Vai até a vizinha das velas; três pessoas na calçada esperam uma.", p -> {
			Vizinhanca v = vizinhos(p);
			if (v != null && v.velas != null)
				olhar(p, luz(p).rua.ponto(14.5, 4.6), v.velas.getEyePosition());
		});
		r.a("luz:remedio", Acoes.EVENTOS, "Falta de luz: remédio gelado", "Vai até quem precisa de gelo. O vizinho do gerador, na mesma calçada, empresta a caixa térmica.", p -> {
			Vizinhanca v = vizinhos(p);
			if (v != null && v.doente != null)
				olhar(p, luz(p).rua(luz(p).lado + 1).ponto(25, 4.6), v.doente.getEyePosition());
		});
		r.a("luz:elevador", Acoes.EVENTOS, "Falta de luz: alguém no elevador", "Vai até a porta do elevador de um prédio do quarteirão. Clique nela e converse com calma.", p -> {
			Vizinhanca v = vizinhos(p);
			if (v != null && v.elevador != null)
				olhar(p, v.corredor(), v.elevador.position().add(0, 1.5, 0));
			else if (v != null)
				aviso(p, "Não há prédio com elevador neste quarteirão. Apague a luz perto de um prédio.");
		});
	}

	public static void todas(AcoesGente.Registro r) {
		falta(r);
		r.a("obra:comecar", Acoes.EVENTOS, "Começar obra aqui perto", "Na cidade: a rua mais próxima que sirva entra em obra, e você vai até lá. O canteiro aparece quando os carros saem.", p -> {
			Obra o = Obras.ativas().isEmpty() ? Obras.procurar(p, 0, 200) : Obras.ativas().getFirst();
			if (o == null || o.u == null)
				aviso(p, "Não há rua que sirva por perto. Vá a uma cidade grande.");
			else
				ver(p, o);
		});
		r.a("obra:avancar", Acoes.EVENTOS, "Obra: avançar uma etapa", "Sinalização, quebra, escavação, cano, brita, asfalto e retoques.", p -> {
			Obra o = obra(p);
			if (o != null)
				aviso(p, Obras.avancar(p.level(), o) ? "Etapa: " + o.etapa().nome : "Obra terminada: a rua voltou inteira.");
		});
		r.a("obra:meio", Acoes.EVENTOS, "Obra: metade da etapa", "Para ver o serviço pela metade.", p -> {
			Obra o = obra(p);
			if (o != null)
				o.progresso = Obra.DURACAO / 2;
		});
		r.a("obra:terminar", Acoes.EVENTOS, "Obra: terminar já", "Tira tudo e devolve a rua.", p -> {
			Obra o = obra(p);
			if (o != null)
				Obras.terminar(p.level(), o);
		});
		r.a("obra:cones", Acoes.EVENTOS, "Obra: pedido para sinalizar o desvio", "Volta à primeira etapa e entrega os cones. Clique nas marcas amarelas.", p -> {
			Obra o = obra(p);
			if (o == null)
				return;
			o.etapa = o.progresso = 0;
			o.ajudas &= ~Obra.DESVIO;
			Obras.salvar(p.level());
			p.getInventory().placeItemBackInInventory(RegistroImprevistos.CONES.toStack(3));
			ver(p, o);
		});
		r.a("obra:entrega", Acoes.EVENTOS, "Obra: levar água e ferramentas", "Entrega os dois itens. De dia, clique em alguém que trabalha.", p -> {
			Obra o = obra(p);
			if (o == null)
				return;
			o.ajudas &= ~(Obra.AGUA | Obra.FERRAMENTAS);
			p.getInventory().placeItemBackInInventory(RegistroImprevistos.AGUA.toStack());
			p.getInventory().placeItemBackInInventory(RegistroImprevistos.FERRAMENTAS.toStack());
			ver(p, o);
		});
		r.a("obra:idoso", Acoes.EVENTOS, "Obra: alguém pede companhia", "Uma pessoa de idade para na entrada do corredor. Converse e atravesse ao lado dela.", p -> {
			Canteiro c = canteiro(p);
			if (c != null) {
				Obras.ativas().getFirst().ajudas &= ~Obra.IDOSO;
				if (!c.chamarIdoso())
					aviso(p, "Já há alguém esperando, ou a obra está no fim.");
			}
		});
	}
}
