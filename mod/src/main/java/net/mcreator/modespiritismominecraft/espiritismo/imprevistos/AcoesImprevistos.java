package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.AcoesGente;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;

import org.jspecify.annotations.Nullable;

/** Ações da Ferramenta do Desenvolvedor para as obras da rua. */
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

	public static void todas(AcoesGente.Registro r) {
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
