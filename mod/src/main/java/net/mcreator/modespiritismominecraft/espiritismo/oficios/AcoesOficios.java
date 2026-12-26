package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;

import java.util.Set;

/** Atalhos da Ferramenta do Desenvolvedor (e do robô) para profissões, celular e bairro. Devolvem "" ou o motivo de não dar. */
public final class AcoesOficios {
	private AcoesOficios() {
	}

	/** Escolhe a profissão da tarefa e a começa já, perto do jogador. */
	public static String tarefa(ServerPlayer p, Tarefa t) {
		Servicos.desistir(p);
		if (t.profissao != null) {
			Agencia.definir(p, t.profissao);
			Carreira.de(p).turno = 0;
		}
		if (!Servicos.oferecer(p, t))
			return "Aqui não dá: é preciso estar numa cidade grande" + (t == Tarefa.MUTIRAO ? " com obra aberta." : ".");
		if (t.profissao == Profissao.TAXISTA)
			Taxi.trazer(p);
		return "";
	}

	/** Leva o jogador para perto do ponto da tarefa, ou do destino, se já é hora dele. */
	public static String irAoPonto(ServerPlayer p) {
		Servico s = Servicos.atual(p);
		if (s.vazio())
			return "Não há tarefa em andamento.";
		int i = s.proximo();
		Vec3 d = s.etapa() > 0 && s.destino() != 0 && s.tipo().jeito != Tarefa.Jeito.PONTOS || i < 0 ? net.minecraft.core.BlockPos.of(s.destino()).getCenter() : s.pe(i);
		p.teleportTo(p.level(), d.x + 2.2, d.y, d.z + 2.2, Set.of(), 135F, 10F, true);
		return "";
	}

	/** Dá a prática que falta para o próximo nível. */
	public static String nivel(ServerPlayer p) {
		Carreira c = Carreira.de(p);
		if (c.profissao() == null)
			Agencia.definir(p, Profissao.TAXISTA);
		Profissao o = c.profissao();
		int n = Math.min(c.nivel(o) + 1, Profissao.PRECISA.length - 1);
		c.pratica.put(o.name(), Math.max(c.pratica(o), Profissao.PRECISA[n]));
		Carreira.salvar(p);
		return o.nome + ": " + Profissao.NIVEIS[n] + ".";
	}

	/** Traz o táxi do turno para a rua mais próxima. */
	public static void taxi(ServerPlayer p) {
		Taxi.trazer(p);
	}

	public static void celular(ServerPlayer p, String app) {
		if (Servicos.contar(p, RegistroOficios.CELULAR.get()) == 0)
			p.getInventory().placeItemBackInInventory(new ItemStack(RegistroOficios.CELULAR.get()));
		Celular.abrir(p, app);
	}

	public static void agencia(ServerPlayer p) {
		Agencia.abrir(p);
	}

	public static void jornal(ServerPlayer p) {
		Jornal.ler(p);
	}

	/** Leva até um balcão da cidade. */
	public static String posto(ServerPlayer p, Posto t) {
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		var b = c == null ? null : t.onde(p.level(), c, p.position());
		if (b == null)
			return "É preciso estar numa cidade grande.";
		p.teleportTo(p.level(), b.getX() + 0.5, b.getY(), b.getZ() + 0.5, Set.of(), 0, 0F, true);
		return "";
	}

	/** Leva até a obra e a faz andar {@code v} por cento (abrindo a horta, se a votação ainda não acabou). */
	public static String obra(ServerPlayer p, int v) {
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		if (c == null)
			return "É preciso estar numa cidade grande.";
		Bairro b = Bairro.de(p.level(), c);
		Projetos.Terreno t = Projetos.terreno(p.level(), c, b);
		if (t == null)
			return "Não sobrou terreno nesta cidade.";
		Vec3 q = Vec3.atBottomCenterOf(t.placa().relative(t.lote().frente(), 4));
		p.teleportTo(p.level(), q.x, q.y, q.z, Set.of(), t.lote().frente().getOpposite().toYRot(), 8F, true);
		if (v > 0 && b.fase == Bairro.VOTACAO)
			Projetos.votar(p, 0);
		Projetos.avancar(p, c, v);
		return "";
	}
}
