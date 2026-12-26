package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.AerobusEntity;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.FrotaAerobus;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.ConstrucoesUmbral;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

/** Os lugares do mundo de que cada cena precisa. Só o servidor os conhece; o primeiro ponto é sempre onde está o jogador. */
final class Ancoras {
	/** {@code pontos} depois do jogador, na ordem que o roteiro espera. */
	record Dados(List<Vec3> pontos, int entidade, String a, String b) {
		static final Dados NENHUM = new Dados(List.of(), -1, "", "");
	}

	private static final int LONGE_DO_CARRO = 110;

	private Ancoras() {
	}

	private static @Nullable Vec3 ponto(ServerLevel l, String nome) {
		BlockPos b = l.dimension() == Planos.NOSSO_LAR ? ColoniaApi.local(l, nome) : Planos.ponto(l, nome);
		return b == null ? null : Vec3.atBottomCenterOf(b);
	}

	/** Do Posto de Socorro mais próximo: porta, pátio de chegada e centro. */
	private static List<Vec3> posto(ServerPlayer p) {
		List<Vec3> l = new ArrayList<>();
		int i = ConstrucoesUmbral.maisProximo(p.level(), p.blockPosition());
		if (i >= 0)
			for (String n : new String[]{"_porta", "_chegada", ""}) {
				Vec3 v = ponto(p.level(), "posto_" + i + n);
				if (v != null)
					l.add(v);
			}
		return l;
	}

	private static @Nullable AerobusEntity carro(ServerPlayer p) {
		if (p.getVehicle() instanceof AerobusEntity a)
			return a;
		AerobusEntity perto = null;
		for (AerobusEntity a : FrotaAerobus.veiculos(p.level()))
			if (a.estacao() == null && a.distanceTo(p) < LONGE_DO_CARRO && (perto == null || a.distanceTo(p) < perto.distanceTo(p)))
				perto = a;
		return perto;
	}

	/** Cruzamento mais próximo do jogador, no nível da rua. */
	private static Vec3 cruzamento(ServerPlayer p, Malha.Cidade c) {
		Urbanismo u = Urbanismo.de(c);
		double menor = Double.MAX_VALUE;
		Vec3 r = p.position();
		for (int i = 1; i < u.n; i++)
			for (int j = 1; j < u.n; j++) {
				double x = u.mundoX(i * Urbanismo.QUADRA) + 0.5, z = u.mundoZ(j * Urbanismo.QUADRA) + 0.5, d = p.distanceToSqr(x, p.getY(), z);
				if (d < menor) {
					menor = d;
					r = new Vec3(x, Metropoles.piso(p.level(), c) + 1, z);
				}
			}
		return r;
	}

	/** Reúne os dados da cena agora; null se falta o lugar de que ela precisa. */
	static @Nullable Dados reunir(ServerPlayer p, Cutscene c, Dados extra) {
		List<Vec3> l = new ArrayList<>(List.of(p.position()));
		l.addAll(extra.pontos());
		switch (c) {
			case CHEGADA, GABINETE -> {
				Vec3 centro = ponto(p.level(), "centro");
				if (centro == null)
					return null;
				l.add(centro);
			}
			case AEROBUS -> {
				AerobusEntity a = carro(p);
				return a == null ? null : new Dados(l, a.getId(), "", "");
			}
			case UMBRAL -> l.addAll(posto(p));
			case SOCORRO -> {
				List<Vec3> q = posto(p);
				if (q.size() < 3)
					return null;
				l.addAll(q);
			}
			case CIDADE -> {
				Malha.Cidade m = Metropoles.em(p.level(), p.blockPosition());
				if (m == null)
					return null;
				l.add(cruzamento(p, m));
				return new Dados(l, -1, m.nome(), "");
			}
			default -> {
			}
		}
		return new Dados(l, extra.entidade(), extra.a(), extra.b());
	}

	/** Para rever: aonde levar o jogador antes (no mesmo plano), ou null se a cena serve onde ele está. */
	static @Nullable Vec3 lugar(ServerPlayer p, Cutscene c) {
		Vec3 v = switch (c) {
			case DESPERTAR -> ponto(p.level(), "chegada");
			case CHEGADA -> ponto(p.level(), "governadoria");
			case GABINETE -> ponto(p.level(), "governadoria_gabinete");
			case SOCORRO -> {
				List<Vec3> q = posto(p);
				yield q.size() < 3 ? null : q.get(1);
			}
			default -> null;
		};
		return v == null || v.distanceTo(p.position()) < 10 ? null : v;
	}

	/** Por que não dá para rever agora; vazio se dá. */
	static String impede(ServerPlayer p, Cutscene c) {
		if (p.level().dimension() != c.plano)
			return "Para rever, esteja " + (c.plano == Planos.NOSSO_LAR ? "em Nosso Lar." : c.plano == Planos.UMBRAL ? "no Umbral." : "na Terra.");
		return switch (c) {
			case CIDADE -> Metropoles.em(p.level(), p.blockPosition()) == null ? "Para rever, esteja numa cidade grande." : "";
			case AEROBUS -> carro(p) == null ? "Para rever, espere um aeróbus passar por perto." : "";
			case CHEGADA, GABINETE -> ponto(p.level(), "centro") == null ? "A cidade ainda está em construção." : "";
			case SOCORRO -> posto(p).size() < 3 ? "O Posto de Socorro ainda está em construção." : "";
			default -> "";
		};
	}
}
