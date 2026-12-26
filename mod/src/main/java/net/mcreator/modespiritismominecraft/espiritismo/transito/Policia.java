package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

/**
 * Quebra-quebra na cidade: a viatura vem pela rua, alguém desce e conversa. Ninguém é preso nem apanha: o que se pede é consertar.
 * "Arrependimento, expiação e reparação" são os três passos (O Céu e o Inferno, 1ª parte, cap. VII, Código penal da vida futura, 16º).
 */
@EventBusSubscriber
public final class Policia {
	private enum Fase {
		VEM, ANDA, CONVERSA, VOLTA
	}

	private static final class Visita {
		final ServerLevel l;
		final UUID quem;
		final ProtecaoCidade.Dano dano;
		final Pessoa agente = Pessoa.de(7201 + System.nanoTime() % 50, new String[]{"policial_f_0", "policial_m_0", "policial_f_1", "policial_m_1"}[(int) (System.nanoTime() / 1000 % 4)]).naFuncao("policial do bairro");
		@Nullable CarroTransitoEntity viatura;
		@Nullable FiguraEntity figura;
		Fase fase = Fase.VEM;
		Vec3 desce;
		int t;
		boolean resolvido, abriu;

		Visita(ServerLevel l, UUID quem, ProtecaoCidade.Dano dano) {
			this.l = l;
			this.quem = quem;
			this.dano = dano;
		}

		void fase(Fase f) {
			fase = f;
			t = 0;
		}
	}

	private static final List<Visita> VISITAS = new ArrayList<>();

	private Policia() {
	}

	/** Etapa da visita a este jogador, ou "" (testes e robô). */
	public static String etapa(ServerPlayer p) {
		for (Visita v : VISITAS)
			if (v.quem.equals(p.getUUID()))
				return v.fase.name();
		return "";
	}

	@Nullable
	public static FiguraEntity agente(ServerPlayer p) {
		for (Visita v : VISITAS)
			if (v.quem.equals(p.getUUID()))
				return v.figura;
		return null;
	}

	public static void chamar(ServerPlayer p, ProtecaoCidade.Dano d) {
		if (!etapa(p).isEmpty())
			return;
		Visita v = new Visita(p.level(), p.getUUID(), d);
		if (Transito.gerente != null)
			v.viatura = Socorro.enviar(v.l, Transito.gerente, p.position(), ModeloCarro.POLICIA);
		VISITAS.add(v);
	}

	@SubscribeEvent
	public static void aoPassar(LevelTickEvent.Post e) {
		if (e.getLevel() instanceof ServerLevel l && !VISITAS.isEmpty())
			for (Visita v : List.copyOf(VISITAS))
				if (v.l == l && !andar(v)) {
					VISITAS.remove(v);
					if (v.figura != null)
						v.figura.discard();
					Socorro.embora(v.viatura);
					if (!v.resolvido)
						ProtecaoCidade.aRevelia(l.getServer().getPlayerList().getPlayer(v.quem), v.dano);
				}
	}

	private static boolean andar(Visita v) {
		v.t++;
		ServerPlayer p = v.l.getServer().getPlayerList().getPlayer(v.quem);
		if (p == null || !p.isAlive() || p.level() != v.l || Pessoas.plano(p.position(), v.desce == null ? p.position() : v.desce) > 90)
			return false;
		if (v.figura != null)
			v.figura.manter(60);
		switch (v.fase) {
			case VEM -> {
				if (Transito.gerente != null)
					Socorro.sirene(v.l, Transito.gerente, v.viatura, v.t, 1.18F);
				boolean carro = v.viatura != null && !v.viatura.isRemoved();
				if (carro && !v.viatura.chegou() && v.t < 1200 || !carro && v.t < 160)
					return true;
				if (carro && v.viatura.chegou()) {
					v.viatura.prender(true);
					v.desce = Socorro.porta(v.viatura, p.position());
				} else { // rua travada ou cidade pequena: vem a pé
					if (carro)
						v.viatura.discard();
					v.viatura = null;
					Vec3 r = p.getLookAngle().multiply(1, 0, 1);
					v.desce = p.position().add((r.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : r.normalize()).scale(16));
				}
				v.figura = FiguraEntity.criar(v.l, v.desce, 0, v.agente, FiguraEntity.Pose.EM_PE, false);
				if (v.figura == null)
					return false;
				v.figura.papel(q -> falar(v, q));
				v.fase(Fase.ANDA);
			}
			case ANDA -> {
				double d = Pessoas.plano(v.figura.position(), p.position()), dy = p.getY() - v.figura.getY();
				boolean alto = Math.abs(dy) > 3.5;
				if (d < 3 && !alto) {
					v.figura.ir(null, 0);
					v.figura.olhar(p.position());
					Rodas.balao(v.figura, "Olá. Podemos conversar um minuto?", 90, 0);
					v.fase(Fase.CONVERSA);
				} else if (v.t > 1200)
					return false;
				else if (v.t % 10 == 1) {
					Vec3 para = alto ? new Vec3(p.getX(), v.figura.getY(), p.getZ()) : p.position();
					Vec3 u = para.subtract(v.figura.position());
					double falta = u.horizontalDistance() - (alto ? 3 : 2.2);
					if (falta > 0.2)
						v.figura.ir(v.figura.position().add(u.normalize().scale(falta)), 0.17);
					else {
						v.figura.ir(null, 0);
						v.figura.olhar(p.position());
					}
					if (alto && v.t % 160 == 1)
						Rodas.balao(v.figura, "Ei! Vem até aqui, vamos conversar.", 100, 0);
				}
			}
			case CONVERSA -> {
				if (v.resolvido) {
					v.figura.ir(v.desce, 0.14);
					v.fase(Fase.VOLTA);
				} else if (v.t == 25 && !v.abriu && p.distanceTo(v.figura) < 6) {
					v.abriu = true;
					falar(v, p);
				} else if (v.t > 1400)
					return false;
				else if (p.distanceTo(v.figura) > 9 && v.t > 60)
					v.fase(Fase.ANDA);
			}
			case VOLTA -> {
				return !v.figura.parada() && v.t < 500 || v.t < 40;
			}
		}
		return true;
	}

	// ================================================================ Conversa

	private static void falar(Visita v, ServerPlayer p) {
		if (!p.getUUID().equals(v.quem) || v.resolvido) {
			Rodas.balao(v.figura, v.resolvido ? "Tudo certo por aqui. Bom dia!" : "Está tudo sob controle, pode seguir.", 70, 0);
			return;
		}
		Conversas.roteiro(p, v.figura, v.agente, v.agente.trabalho(), () -> quadro(v, p, false,
				v.dano.quantos() == 0 ? "Recebemos uma ligação: alguém mexendo com fogo ou explosivo no meio das casas. Foi você?" : "Os vizinhos ligaram: alguém quebrando o que não é seu. Foram " + v.dano.quantos() + " blocos. Foi você?",
				""));
	}

	private static Dialogo.Quadro fim(String fala, String motivo) {
		return new Dialogo.Quadro(fala, motivo, 0, List.of());
	}

	private static Dialogo.Quadro quadro(Visita v, ServerPlayer p, boolean negou, String fala, String motivo) {
		List<Dialogo.Opcao> o = new ArrayList<>();
		int custo = v.dano.custo(), saldo = Carteira.saldo(p);
		if (v.resolvido)
			return fim("Já está resolvido. Vá em paz.", "");
		o.add(new Dialogo.Opcao(Atitude.SINCERA, "Fui eu. Pago o conserto. (" + Carteira.nome(custo) + (saldo < custo ? "; você tem " + saldo + " e o resto fica para depois)" : ")"), -1, () -> {
			v.resolvido = true;
			ProtecaoCidade.acertar(p, v.dano);
			return fim("Assim é que se faz. Errar todo mundo erra. Consertar é que são elas.", "O arrependimento é o primeiro passo; falta reparar (O Céu e o Inferno, 1ª parte, cap. VII).");
		}));
		if (v.dano.quantos() > 0)
			o.add(new Dialogo.Opcao(Atitude.PRATICA, "Fui eu. Conserto com as minhas mãos, bloco por bloco.", -1, () -> {
				v.resolvido = true;
				v.dano.prometer();
				if (Moralidade.pronto(p, "assumiu_erro", 6000))
					Moralidade.ganhoRotina(p, 1, "Assumiu o que fez");
				return fim("Gostei. Você tem meio dia. Ponha os mesmos blocos no mesmo lugar, e está perdoado.", "Se faltar algum no fim do prazo, o bairro termina e cobra só o que faltou.");
			}));
		if (!negou)
			o.add(new Dialogo.Opcao(Atitude.DURA, "Não fui eu.", -1, () -> {
				if (Moralidade.pronto(p, "mentiu_policia", 6000))
					Moralidade.alterar(p, -1, "Faltou com a verdade");
				return quadro(v, p, true, "Duas pessoas viram da janela. Não vim brigar com você. Só quero a parede de pé de novo.", "Ninguém aqui quer castigo: quer conserto.");
			}));
		o.add(new Dialogo.Opcao(Atitude.CURIOSA, "O que acontece se eu não fizer nada?", -1,
				() -> quadro(v, p, negou, "O bairro faz um mutirão, conserta, e a conta vai para você. Mas aí quem ganha a amizade dos vizinhos são os outros.", "O conserto sai dos seus próximos ganhos.")));
		return new Dialogo.Quadro(fala, motivo, 0, o);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		VISITAS.clear();
	}
}
