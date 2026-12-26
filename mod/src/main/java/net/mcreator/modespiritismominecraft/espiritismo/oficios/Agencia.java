package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;

/** Agência de empregos: escolher a profissão, começar e encerrar o turno, e o trabalho voluntário. */
final class Agencia {
	private Agencia() {
	}

	/** Salário de uma tarefa comum no nível atual. */
	static int salario(ServerPlayer p, Profissao o) {
		return (int) Math.round(o.base * (1 + 0.2 * Carreira.de(p).nivel(o)));
	}

	static void abrir(ServerPlayer p) {
		if (Servicos.contar(p, RegistroOficios.CELULAR.get()) == 0) {
			p.getInventory().placeItemBackInInventory(new ItemStack(RegistroOficios.CELULAR.get()));
			Canal.cartao(p, "celular", "Um celular para você", "É da cidade, sem custo. Abra com a tecla U.");
		}
		pagina(p, Folha.BALCAO);
	}

	static void pagina(ServerPlayer p, int estilo) {
		Carreira c = Carreira.de(p);
		Profissao meu = c.profissao();
		Folha f = new Folha(estilo, "Agência de empregos", meu == null ? "Escolha uma profissão" : meu.nome + " · " + Profissao.NIVEIS[c.nivel(meu)], 0x4F7FB8);
		if (meu != null) {
			int n = c.nivel(meu), feito = c.pratica(meu), de = Profissao.PRECISA[n], ate = n + 1 < Profissao.PRECISA.length ? Profissao.PRECISA[n + 1] : feito;
			f.cartao(Pauta.icone(Tarefa.de(meu).getFirst()), meu.nome, c.turno >= 0 ? "Em turno: tarefa " + (c.turno + 1) + " de " + Carreira.TURNO + ". " + meu.conselho : meu.conselho).barra(ate == de ? 100 : (feito - de) * 100 / Math.max(1, ate - de));
			if (c.turno >= 0 || !c.servico.vazio())
				f.botao(c.turno >= 0 ? "Encerrar turno" : "Largar tarefa", "largar", "", 0);
			else
				f.botao("Começar turno", "turno", "", 1);
		} else if (!c.servico.vazio())
			f.cartao(Pauta.icone(c.servico.tipo()), c.servico.tipo().nome, "Tarefa em andamento.").botao("Largar tarefa", "largar", "", 0);
		if (estilo == Folha.BALCAO) {
			for (Profissao o : Profissao.values())
				if (o != meu)
					f.cartao(Pauta.icone(Tarefa.de(o).getFirst()), o.nome, o.descricao + " " + Carteira.nome(salario(p, o)) + " por tarefa.").botao("Escolher", "profissao", o.name(), 0);
			f.cartao("sopa_fraterna", "Voluntariado: Casa da Sopa", "Servir quem tem fome. Não paga em dinheiro.").botao("Ajudar", "voluntario", "SOPA", 0);
			f.cartao("minecraft:red_dye", "Voluntariado: doação de sangue", "Conversar com quem passa e tirar dúvidas.").botao("Ajudar", "voluntario", "CONVITE", 0);
		}
		f.mandar(p);
	}

	static void escolher(ServerPlayer p, String qual) {
		Profissao o = Profissao.de(qual);
		Carreira c = Carreira.de(p);
		if (o == null || !perto(p))
			return;
		if (c.turno >= 0 || !c.servico.vazio()) {
			p.sendOverlayMessage(Component.literal("Termine ou largue a tarefa atual antes de mudar de profissão."));
			return;
		}
		definir(p, o);
		abrir(p);
	}

	/** Troca de profissão e entrega a ferramenta. */
	static void definir(ServerPlayer p, Profissao o) {
		Carreira c = Carreira.de(p);
		c.profissao = o.name();
		Carreira.salvar(p);
		if (Servicos.contar(p, o.ferramenta.get().get()) == 0)
			p.getInventory().placeItemBackInInventory(new ItemStack(o.ferramenta.get().get()));
		Canal.cartao(p, Pauta.icone(Tarefa.de(o).getFirst()), "Nova profissão: " + o.nome, "Você recebeu a ferramenta de trabalho. Comece o turno quando quiser.");
	}

	/** Só quem está no balcão escolhe profissão (o celular serve para o turno). */
	private static boolean perto(ServerPlayer p) {
		return net.minecraft.core.BlockPos.betweenClosedStream(p.getBoundingBox().inflate(7, 3, 7)).anyMatch(b -> p.level().getBlockState(b).is(RegistroOficios.POSTO_EMPREGO));
	}

	static void turno(ServerPlayer p, boolean comeca) {
		Carreira c = Carreira.de(p);
		Profissao o = c.profissao();
		if (o == null || c.turno >= 0 || !comeca)
			return;
		ServerLevel l = p.level();
		if (c.dia != Cidades.dia(l)) {
			c.dia = Cidades.dia(l);
			c.hoje = 0;
		}
		Malha.Cidade q = Enderecos.cidade(l, p.position());
		String nao = q == null ? "O trabalho é nas cidades grandes. Vá até uma delas." : !c.servico.vazio() ? "Termine primeiro a tarefa que está com você."
				: c.hoje >= Carreira.POR_DIA ? "Por hoje já foi trabalho demais. Descansar também é preciso." : !o.aberta(l.getOverworldClockTime()) ? "O expediente é das " + o.abre + "h às " + o.fecha + "h." : null;
		if (nao != null) {
			p.sendOverlayMessage(Component.literal(nao));
			return;
		}
		c.turno = 0;
		Carreira.salvar(p);
		Folha.fechar(p);
		Servicos.agendarProxima(p, 20);
		Servicos.hud(p);
		if (o == Profissao.TAXISTA)
			Taxi.trazer(p);
	}

	static void voluntario(ServerPlayer p, Tarefa t) {
		if (t == null || t.profissao != null)
			return;
		if (!Servicos.atual(p).vazio())
			p.sendOverlayMessage(Component.literal("Termine primeiro a tarefa que está com você."));
		else if (Servicos.oferecer(p, t))
			Folha.fechar(p);
		else
			p.sendOverlayMessage(Component.literal("Agora não há onde ajudar assim por aqui."));
	}
}
