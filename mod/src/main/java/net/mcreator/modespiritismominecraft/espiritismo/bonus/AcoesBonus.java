package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.AcoesGente;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.depuracao.Acoes;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Aparelho;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoBlock;

import java.util.Set;

/** Ações da Ferramenta do Desenvolvedor para o bônus-hora: cada serviço, cada uso e cada estado da ficha. */
public final class AcoesBonus {
	private static int quadro, ponto;

	private AcoesBonus() {
	}

	private static void aviso(ServerPlayer p, String s) {
		p.sendOverlayMessage(Component.literal(s));
	}

	private static BlockPos cidade(ServerPlayer p) {
		BlockPos c = ColoniaApi.local(p.level(), "centro");
		if (c == null)
			aviso(p, "Vá primeiro para Nosso Lar.");
		return c;
	}

	private static void levar(ServerPlayer p, Vec3 o, float yaw) {
		p.teleportTo(p.level(), o.x, o.y, o.z, Set.of(), yaw, 5F, true);
	}

	/** Diante do próximo ponto do serviço em curso, a dois passos e olhando para ele. */
	private static void aoPonto(ServerPlayer p) {
		Turno t = Turno.de(p);
		if (t == null) {
			aviso(p, "Nenhum serviço em curso.");
			return;
		}
		var ativos = t.pontos.stream().filter(x -> x.ativo).toList();
		// Uma vez o primeiro, outra vez um dos demais: no estudo, isso leva cada livro a quem perguntou.
		int n = ponto++, outros = ativos.size() - 1;
		Turno.Ponto a = ativos.isEmpty() ? t.pontos.getFirst() : ativos.get(n % 2 == 0 || outros == 0 ? 0 : 1 + n / 2 % outros);
		Vec3 c = AparelhosColonia.ponto(t.centro, t.edificio, 0, 1, a.onde.y > 1.9 + t.centro.getY() ? -5.5 : 3), melhor = null;
		double menor = 1e9;
		// O lugar livre mais próximo do meio do salão, ao alcance do ponto.
		for (int x = -2; x <= 2; x++)
			for (int z = -2; z <= 2; z++) {
				BlockPos b = BlockPos.containing(a.onde.x + x, t.centro.getY() + 1.1, a.onde.z + z);
				Vec3 v = Vec3.atBottomCenterOf(b);
				double k = v.distanceTo(a.onde);
				if (k < 1.4 || k > 3.2 || !p.level().getBlockState(b).getCollisionShape(p.level(), b).isEmpty() || !p.level().getBlockState(b.above()).getCollisionShape(p.level(), b.above()).isEmpty()
						|| p.level().getBlockState(b.below()).getCollisionShape(p.level(), b.below()).isEmpty())
					continue;
				double q = v.distanceTo(c) + Math.abs(k - 2.2) * 3;
				if (q < menor) {
					menor = q;
					melhor = v;
				}
			}
		if (melhor == null)
			melhor = a.onde.add(0, .1, 0);
		Vec3 d = a.onde.subtract(melhor);
		levar(p, melhor, (float) Math.toDegrees(Math.atan2(-d.x, d.z)));
	}

	public static void todas(AcoesGente.Registro r) {
		r.a("bonus:quadro", Acoes.TELAS, "Quadro de serviço", "Em Nosso Lar: diante do próximo quadro, já com a ficha aberta. Repita para ir ao seguinte.", p -> {
			var l = AparelhosColonia.postos(p.level()).stream().filter(x -> x.tipo() == Aparelho.PAINEL).toList();
			if (cidade(p) == null || l.isEmpty())
				return;
			var x = l.get(quadro++ % l.size());
			levar(p, x.pos().relative(x.frente(), 2).getBottomCenter(), x.frente().getOpposite().toYRot());
			AparelhosColonia.repor(p.level(), p.blockPosition());
			Usos.abrir(p, "");
		});
		r.a("bonus:ficha", Acoes.TELAS, "Ficha de serviço aqui mesmo", "Abre a ficha onde você está. Os pedidos funcionam em Nosso Lar.", p -> Usos.abrir(p, ""));
		for (Tarefa t : Tarefa.values())
			r.a("bonus:tarefa_" + t.name().toLowerCase(java.util.Locale.ROOT), Acoes.EVENTOS, "Serviço: " + t.nome, "Em Nosso Lar: leva ao lugar e começa. " + t.resumo, p -> {
				BlockPos c = cidade(p);
				if (c == null)
					return;
				Turno.comecar(Tarefas.criar(p, c, t));
				aoPonto(p);
			});
		r.a("bonus:ponto", Acoes.EVENTOS, "Ir ao próximo ponto do serviço", "Durante um serviço: a dois passos do que falta fazer. Repita para ver as outras opções.", AcoesBonus::aoPonto);
		r.a("bonus:concerto", Acoes.EVENTOS, "Campo da Música com lugar reservado", "Em Nosso Lar: use o ponto de luz na plateia para começarem.", p -> {
			BlockPos c = cidade(p);
			if (c == null)
				return;
			DadosBonus d = DadosBonus.de(p);
			d.por("reserva", 1);
			d.salvar(p);
			Turno.comecar(new Tarefas.Concerto(p, c));
			aoPonto(p);
		});
		r.a("bonus:concerto_fim", Acoes.EVENTOS, "Terminar a apresentação", "Pula para o fim da música no Campo da Música.", p -> {
			if (Turno.de(p) instanceof Tarefas.Concerto c && c.tocando())
				c.adiantar();
			else
				aviso(p, "Nenhuma apresentação em curso.");
		});
		r.a("bonus:lar", Acoes.EVENTOS, "Lar em Nosso Lar", "Recebe a casa, se ainda não tem, e leva até a porta.", p -> {
			if (cidade(p) == null)
				return;
			LarNaColonia.receber(p);
			Vec3 o = LarNaColonia.porta(p);
			if (o == null)
				return;
			Vec3 d = AparelhosColonia.ponto(ColoniaApi.local(p.level(), "centro"), LarNaColonia.de(p).edificio(), 0, 1, 0).subtract(o);
			levar(p, o.subtract(d.normalize().scale(2)), (float) Math.toDegrees(Math.atan2(-d.x, d.z)));
			LarNaColonia.arrumar(p.level(), p.blockPosition());
		});
		r.a("bonus:enfeites", Acoes.EVENTOS, "Todos os enfeites do lar", "Põe os seis enfeites na casa e leva para dentro.", p -> {
			if (cidade(p) == null)
				return;
			LarNaColonia.receber(p);
			for (LarNaColonia.Enfeite e : LarNaColonia.Enfeite.values())
				LarNaColonia.enfeitar(p, e);
			BlockPos c = ColoniaApi.local(p.level(), "centro");
			Vec3 o = AparelhosColonia.ponto(c, LarNaColonia.de(p).edificio(), 0, 1.1, 2), d = AparelhosColonia.ponto(c, LarNaColonia.de(p).edificio(), 0, 1, -2).subtract(o);
			levar(p, o, (float) Math.toDegrees(Math.atan2(-d.x, d.z)));
			LarNaColonia.arrumar(p.level(), p.blockPosition());
		});
		r.a("bonus:sem_lar", Acoes.EVENTOS, "Devolver o lar", "Desfaz a casa em Nosso Lar, para pedir de novo.", p -> {
			if (cidade(p) != null)
				LarNaColonia.deixar(p);
		});
		r.a("bonus:amigo", Acoes.JOGADOR, "Alguém na Terra para escrever", "Cria uma amizade, para testar carta e pedido de auxílio.", p -> {
			p.getData(RegistroConvivio.VINCULOS).de(4242).aproximar(40);
			p.setData(RegistroConvivio.VINCULOS, p.getData(RegistroConvivio.VINCULOS));
			aviso(p, "Pronto. A pessoa aparece na lista da ficha.");
		});
		r.a("bonus:sonho", Acoes.CONFERIR, "O que a carta causou", "Mostra o que a pessoa criada acima contaria na próxima conversa.", p -> {
			String s = Usos.lembranca(p, 4242);
			PacotesBonus.cartao(p, "Na próxima conversa", s == null ? "Nada ainda: mande uma carta ou faça um pedido." : s);
		});
		r.a("bonus:zero", Acoes.JOGADOR, "Saldo de bônus: zero", "As horas servidas não mudam.", p -> {
			Bonus.saldoPara(p, 0);
			aviso(p, "Saldo: 0");
		});
		r.a("bonus:cheio", Acoes.JOGADOR, "Saldo de bônus: 100, com 16 horas", "Dá para testar todos os pedidos.", p -> {
			DadosBonus d = DadosBonus.de(p);
			d.somar("h:AGUAS", Math.max(0, 16 - Bonus.total(p)));
			d.salvar(p);
			Bonus.saldoPara(p, 100);
			aviso(p, "Saldo: 100. Horas servidas: " + Bonus.total(p));
		});
		r.a("bonus:cansaco", Acoes.JOGADOR, "Fim de turno: hora de descansar", "Oito horas feitas hoje. Fique no Bosque, nos jardins ou em casa por 40 segundos, ou use um leito de luz.", p -> Bonus.horasDeHoje(p, Bonus.TURNO, Bonus.TURNO));
		r.a("bonus:dia_cheio", Acoes.JOGADOR, "Doze horas feitas hoje", "Mais serviço hoje não entra na ficha.", p -> Bonus.horasDeHoje(p, Bonus.LIMITE, 0));
		r.a("bonus:descansar", Acoes.JOGADOR, "Descansar agora", "Abre as horas extras do dia.", p -> aviso(p, Bonus.descansar(p) ? "Descanso completo." : "Não havia cansaço."));
		r.a("bonus:novo_dia", Acoes.JOGADOR, "Novo dia de serviço", "Zera só as horas de hoje.", p -> {
			Bonus.novoDia(p);
			aviso(p, "Hoje: 0 hora.");
		});
		r.a("bonus:reencarnar", Acoes.JOGADOR, "O que a reencarnação faz com a ficha", "O saldo fica para a colônia; horas, histórico e lar continuam. Você não sai do lugar.", p -> {
			int s = Bonus.devolver(p);
			aviso(p, s + " bônus ficaram para a colônia. Horas servidas: " + Bonus.total(p));
		});
		r.a("bonus:conferir", Acoes.CONFERIR, "Bônus-hora", "Resumo da ficha, do turno, do lar e dos quadros por perto.", p -> {
			var lar = ColoniaApi.local(p.level(), "centro") == null ? null : LarNaColonia.de(p);
			var l = AparelhosColonia.postos(p.level()).stream().filter(x -> x.tipo() == Aparelho.PAINEL && p.level().isLoaded(x.pos())).toList();
			long certos = l.stream().filter(x -> AparelhoBlock.em(p.level(), x.pos()) == Aparelho.PAINEL).count();
			p.sendSystemMessage(Component.literal("Horas " + Bonus.total(p) + ", saldo " + Bonus.saldo(p) + ", hoje " + Bonus.hoje(p) + (Bonus.cansado(p) ? " (descansar)" : "") + ". Serviço: " + (Turno.de(p) == null ? "nenhum" : Turno.de(p).nome())
					+ ". Lar: " + (lar == null ? "nenhum" : lar.edificio()) + ". Quadros por perto: " + certos + " de " + l.size() + "."));
		});
	}
}
